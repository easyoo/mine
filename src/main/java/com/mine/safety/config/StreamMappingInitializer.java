package com.mine.safety.config;

import com.mine.safety.config.ZLMediaConfig;
import com.mine.safety.entity.Camera;
import com.mine.safety.service.CameraService;
import com.mine.safety.service.StreamMappingService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.stream.Collectors;

@Component
public class StreamMappingInitializer implements ApplicationRunner {

    private static final Logger logger = LoggerFactory.getLogger(StreamMappingInitializer.class);

    private final CameraService cameraService;
    private final StreamMappingService streamMappingService;
    private final ZLMediaConfig zlMediaConfig;
    private final ZLMediaApiClient zlMediaApiClient;
    private final ExecutorService registrationExecutor = Executors.newFixedThreadPool(10);

    public StreamMappingInitializer(CameraService cameraService,
                                     StreamMappingService streamMappingService,
                                     ZLMediaConfig zlMediaConfig,
                                     ZLMediaApiClient zlMediaApiClient) {
        this.cameraService = cameraService;
        this.streamMappingService = streamMappingService;
        this.zlMediaConfig = zlMediaConfig;
        this.zlMediaApiClient = zlMediaApiClient;
    }

    @Override
    public void run(ApplicationArguments args) {
        logger.info("Starting stream mapping initialization...");

        try {
            List<Camera> cameras = cameraService.list();
            List<Camera> camerasWithRtsp = cameras.stream()
                    .filter(camera -> camera.getRtspUrl() != null && !camera.getRtspUrl().isBlank())
                    .collect(Collectors.toList());

            logger.info("Found {} cameras with RTSP URLs, starting parallel registration...", camerasWithRtsp.size());

            // Parallel registration using CompletableFuture
            List<CompletableFuture<Void>> futures = camerasWithRtsp.stream()
                    .map(camera -> CompletableFuture.runAsync(() -> {
                        logger.info("Registering stream proxy for camera: {}", camera.getRtspUrl());
                        registerStreamProxy(camera);
                    }, registrationExecutor))
                    .collect(Collectors.toList());

            // Wait for all registrations to complete
            CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).join();

            logger.info("Stream mapping initialization completed. Registered {} cameras.", camerasWithRtsp.size());
        } catch (Exception e) {
            logger.error("Failed to initialize stream mappings", e);
        } finally {
            registrationExecutor.shutdown();
        }
    }

    private void registerStreamProxy(Camera camera) {
        try {
            // Generate unique stream name
            String streamName = System.currentTimeMillis() + "_" + UUID.randomUUID().toString().substring(0, 8);

            // Call ZLM API to add stream proxy
            String response = zlMediaApiClient.addStreamProxy(
                camera.getRtspUrl(),
                streamName
            );
            logger.info("ZLM addStreamProxy response: {}", response);

            // Build HTTP-FLV URL (config url already includes http://)
            String httpFlvUrl = String.format(
                "%s:%s/%s/%s.live.mp4",
                zlMediaApiClient.getConfig().getUrl(),
                zlMediaApiClient.getConfig().getPort(),
                zlMediaApiClient.getConfig().getApp(),
                streamName
            );

            // Add mapping to StreamMappingService
            streamMappingService.putMapping(camera.getRtspUrl(), httpFlvUrl);
            logger.info("Added mapping: {} -> {}", camera.getRtspUrl(), httpFlvUrl);

        } catch (Exception e) {
            logger.error("Failed to register stream proxy for camera: {}", camera.getRtspUrl(), e);
        }
    }
}
