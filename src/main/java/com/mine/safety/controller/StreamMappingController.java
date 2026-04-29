package com.mine.safety.controller;

import com.mine.safety.common.ApiResponse;
import com.mine.safety.service.StreamMappingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/stream-mapping")
public class StreamMappingController {

    @Autowired
    private StreamMappingService streamMappingService;

    /**
     * Write or update RTSP to proxy URL mapping
     * POST /api/stream-mapping
     * Body: { "rtspUrl": "rtsp://...", "proxyUrl": "http://..." }
     */
    @PostMapping
    public ApiResponse<?> putMapping(@RequestBody Map<String, String> request) {
        String rtspUrl = request.get("rtspUrl");
        String proxyUrl = request.get("proxyUrl");

        if (rtspUrl == null || rtspUrl.isBlank()) {
            return ApiResponse.error(400, "RTSP URL is required");
        }
        if (proxyUrl == null || proxyUrl.isBlank()) {
            return ApiResponse.error(400, "Proxy URL is required");
        }

        streamMappingService.putMapping(rtspUrl, proxyUrl);
        return ApiResponse.ok("Mapping saved successfully");
    }

    /**
     * Get proxy URL by RTSP URL
     * GET /api/stream-mapping?rtspUrl=rtsp://...
     */
    @GetMapping
    public ApiResponse<?> getMapping(@RequestParam String rtspUrl) {
        if (rtspUrl == null || rtspUrl.isBlank()) {
            return ApiResponse.error(400, "RTSP URL is required");
        }

        String proxyUrl = streamMappingService.getMapping(rtspUrl);
        if (proxyUrl != null) {
            return ApiResponse.ok(Map.of("proxyUrl", proxyUrl));
        } else {
            // Return 200 with null proxyUrl instead of 404 to avoid frontend error handling
            return ApiResponse.ok(Map.of("proxyUrl", (String) null));
        }
    }

    /**
     * Delete mapping by RTSP URL
     * DELETE /api/stream-mapping?rtspUrl=rtsp://...
     */
    @DeleteMapping
    public ApiResponse<?> deleteMapping(@RequestParam String rtspUrl) {
        if (rtspUrl == null || rtspUrl.isBlank()) {
            return ApiResponse.error(400, "RTSP URL is required");
        }

        String removed = streamMappingService.removeMapping(rtspUrl);
        if (removed != null) {
            return ApiResponse.ok("Mapping deleted successfully");
        } else {
            return ApiResponse.error(404, "Mapping not found");
        }
    }

    /**
     * Get all mappings
     * GET /api/stream-mapping/all
     */
    @GetMapping("/all")
    public ApiResponse<Map<String, String>> getAllMappings() {
        return ApiResponse.ok(streamMappingService.getAllMappings());
    }
}
