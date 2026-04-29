package com.mine.safety.service;

import java.io.File;

public interface FFmpegService {
    /**
     * Start recording from a stream URL to a file
     * @param streamUrl The stream URL to record from
     * @param outputPath The output file path
     * @param durationSeconds The duration to record in seconds
     * @return The FFmpeg process
     */
    Process startRecording(String streamUrl, String outputPath, int durationSeconds);
    
    /**
     * Stop a recording process
     * @param process The FFmpeg process to stop
     */
    void stopRecording(Process process);
    
    /**
     * Check if FFmpeg is available
     * @return true if FFmpeg is available
     */
    boolean isAvailable();
}
