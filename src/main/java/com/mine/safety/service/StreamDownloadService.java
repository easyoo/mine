package com.mine.safety.service;

import java.io.File;

public interface StreamDownloadService {
    /**
     * Download stream from URL to file for specified duration
     * @param streamUrl The stream URL to download from
     * @param outputPath The output file path
     * @param durationSeconds The duration to download in seconds
     * @return The download process/task
     */
    Object startDownload(String streamUrl, String outputPath, int durationSeconds);
    
    /**
     * Stop the download
     * @param downloadTask The download task to stop
     */
    void stopDownload(Object downloadTask);
    
    /**
     * Check if the service is available
     * @return true if service is available
     */
    boolean isAvailable();
}
