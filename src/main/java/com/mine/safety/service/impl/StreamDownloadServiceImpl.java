package com.mine.safety.service.impl;

import com.mine.safety.service.StreamDownloadService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicBoolean;

@Service
public class StreamDownloadServiceImpl implements StreamDownloadService {
    
    private static final Logger logger = LoggerFactory.getLogger(StreamDownloadServiceImpl.class);
    
    private final ExecutorService downloadExecutor = Executors.newCachedThreadPool();
    
    @Override
    public Object startDownload(String streamUrl, String outputPath, int durationSeconds) {
        // Ensure output directory exists
        File outputFile = new File(outputPath);
        File outputDir = outputFile.getParentFile();
        if (outputDir != null && !outputDir.exists()) {
            outputDir.mkdirs();
        }
        
        // Cancellation flag
        AtomicBoolean cancelled = new AtomicBoolean(false);
        
        // Create a future to track the download task
        CompletableFuture<Void> downloadFuture = CompletableFuture.runAsync(() -> {
            try {
                downloadStream(streamUrl, outputPath, durationSeconds, cancelled);
            } catch (Exception e) {
                if (!cancelled.get()) {
                    logger.error("Download failed for stream: {}", streamUrl, e);
                    throw new RuntimeException("Download failed", e);
                }
            }
        }, downloadExecutor);
        
        return new DownloadTask(downloadFuture, cancelled);
    }
    
    @Override
    public void stopDownload(Object downloadTask) {
        if (downloadTask instanceof DownloadTask) {
            DownloadTask task = (DownloadTask) downloadTask;
            task.cancelled.set(true);
            task.future.cancel(true);
            logger.info("Download stop requested");
        } else if (downloadTask instanceof CompletableFuture<?>) {
            CompletableFuture<?> future = (CompletableFuture<?>) downloadTask;
            future.cancel(true);
        }
    }
    
    @Override
    public boolean isAvailable() {
        return true;
    }
    
    private void downloadStream(String streamUrl, String outputPath, int durationSeconds, AtomicBoolean cancelled) throws IOException, InterruptedException {
        HttpClient httpClient = HttpClient.newBuilder()
                .connectTimeout(java.time.Duration.ofSeconds(10))
                .build();
        
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(streamUrl))
                .timeout(java.time.Duration.ofSeconds(durationSeconds + 30))
                .GET()
                .build();
        
        HttpResponse<InputStream> response = httpClient.send(
                request,
                HttpResponse.BodyHandlers.ofInputStream()
        );
        
        if (response.statusCode() != 200) {
            throw new IOException("HTTP request failed with status: " + response.statusCode());
        }
        
        try (InputStream inputStream = response.body();
             FileOutputStream outputStream = new FileOutputStream(outputPath)) {
            
            byte[] buffer = new byte[8192];
            int bytesRead;
            long totalBytes = 0;
            
            long startTime = System.currentTimeMillis();
            long timeoutMs = durationSeconds * 1000L;
            
            while (!cancelled.get() && (bytesRead = inputStream.read(buffer)) != -1) {
                outputStream.write(buffer, 0, bytesRead);
                totalBytes += bytesRead;
                
                // Check timeout
                if (System.currentTimeMillis() - startTime > timeoutMs) {
                    logger.info("Download duration reached ({}s), saving segment: {}", durationSeconds, outputPath);
                    break;
                }
            }
            
            logger.info("Downloaded {} bytes to {} (cancelled={})", totalBytes, outputPath, cancelled.get());
        }
    }
    
    public static class DownloadTask {
        final CompletableFuture<Void> future;
        final AtomicBoolean cancelled;
        
        DownloadTask(CompletableFuture<Void> future, AtomicBoolean cancelled) {
            this.future = future;
            this.cancelled = cancelled;
        }
    }
}
