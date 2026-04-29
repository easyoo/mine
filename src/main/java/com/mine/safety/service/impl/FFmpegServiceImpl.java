package com.mine.safety.service.impl;

import com.mine.safety.service.FFmpegService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;

@Service
public class FFmpegServiceImpl implements FFmpegService {
    
    private static final Logger logger = LoggerFactory.getLogger(FFmpegServiceImpl.class);
    
    @Value("${ffmpeg.path:ffmpeg}")
    private String ffmpegPath;
    
    @Value("${ffmpeg.enabled:true}")
    private boolean ffmpegEnabled;
    
    @Override
    public Process startRecording(String streamUrl, String outputPath, int durationSeconds) {
        try {
            // Ensure output directory exists
            File outputFile = new File(outputPath);
            File outputDir = outputFile.getParentFile();
            if (outputDir != null && !outputDir.exists()) {
                outputDir.mkdirs();
            }
            
            // Build FFmpeg command
            // Using HLS or segment recording for better reliability
            ProcessBuilder processBuilder = new ProcessBuilder(
                ffmpegPath,
                "-i", streamUrl,
                "-c", "copy",
                "-f", "segment",
                "-segment_time", String.valueOf(durationSeconds),
                "-segment_format", "mp4",
                "-reset_timestamps", "1",
                "-y", // Overwrite output file if exists
                outputPath
            );
            
            // Redirect error stream to output stream
            processBuilder.redirectErrorStream(true);
            
            logger.info("Starting FFmpeg recording: {} -> {}", streamUrl, outputPath);
            
            Process process = processBuilder.start();
            
            // Start a thread to log FFmpeg output
            new Thread(() -> {
                try (BufferedReader reader = new BufferedReader(
                        new InputStreamReader(process.getInputStream()))) {
                    String line;
                    while ((line = reader.readLine()) != null) {
                        logger.debug("FFmpeg: {}", line);
                    }
                } catch (IOException e) {
                    logger.error("Error reading FFmpeg output", e);
                }
            }).start();
            
            return process;
            
        } catch (IOException e) {
            logger.error("Failed to start FFmpeg recording", e);
            throw new RuntimeException("Failed to start FFmpeg recording", e);
        }
    }
    
    @Override
    public void stopRecording(Process process) {
        if (process != null && process.isAlive()) {
            logger.info("Stopping FFmpeg recording process");
            process.destroy();
            
            // Wait for process to terminate
            try {
                process.waitFor(5, java.util.concurrent.TimeUnit.SECONDS);
            } catch (InterruptedException e) {
                logger.error("Interrupted while waiting for FFmpeg to stop", e);
                Thread.currentThread().interrupt();
            }
            
            // Force destroy if still alive
            if (process.isAlive()) {
                logger.warn("Force destroying FFmpeg process");
                process.destroyForcibly();
            }
        }
    }
    
    @Override
    public boolean isAvailable() {
        if (!ffmpegEnabled) {
            return false;
        }
        
        try {
            ProcessBuilder processBuilder = new ProcessBuilder(ffmpegPath, "-version");
            Process process = processBuilder.start();
            int exitCode = process.waitFor();
            return exitCode == 0;
        } catch (IOException | InterruptedException e) {
            logger.error("FFmpeg not available: {}", e.getMessage());
            return false;
        }
    }
}
