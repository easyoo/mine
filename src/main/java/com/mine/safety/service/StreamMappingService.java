package com.mine.safety.service;

import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class StreamMappingService {

    private final Map<String, String> rtspToWebRtcMap = new ConcurrentHashMap<>();

    /**
     * Write or update RTSP to WebRTC mapping
     * @param rtspUrl RTSP URL as key
     * @param webrtcUrl WebRTC push stream address as value
     */
    public void putMapping(String rtspUrl, String webrtcUrl) {
        if (rtspUrl == null || rtspUrl.isBlank()) {
            throw new IllegalArgumentException("RTSP URL cannot be null or blank");
        }
        if (webrtcUrl == null || webrtcUrl.isBlank()) {
            throw new IllegalArgumentException("WebRTC URL cannot be null or blank");
        }
        rtspToWebRtcMap.put(rtspUrl, webrtcUrl);
    }

    /**
     * Get WebRTC URL by RTSP URL
     * @param rtspUrl RTSP URL as key
     * @return WebRTC URL if exists, null otherwise
     */
    public String getMapping(String rtspUrl) {
        return rtspToWebRtcMap.get(rtspUrl);
    }

    /**
     * Remove mapping by RTSP URL
     * @param rtspUrl RTSP URL as key
     * @return removed WebRTC URL if exists, null otherwise
     */
    public String removeMapping(String rtspUrl) {
        return rtspToWebRtcMap.remove(rtspUrl);
    }

    /**
     * Get all mappings
     * @return copy of all mappings
     */
    public Map<String, String> getAllMappings() {
        return new ConcurrentHashMap<>(rtspToWebRtcMap);
    }
}
