package com.mine.safety.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

@Component
public class ZLMediaApiClient {

    private static final Logger logger = LoggerFactory.getLogger(ZLMediaApiClient.class);

    private final ZLMediaConfig zlMediaConfig;
    private final RestTemplate restTemplate;

    public ZLMediaApiClient(ZLMediaConfig zlMediaConfig) {
        this.zlMediaConfig = zlMediaConfig;
        this.restTemplate = new RestTemplate();
    }

    public String addStreamProxy(String rtspUrl, String streamName) {
        String apiUrl = String.format(
            "%s/index/api/addStreamProxy?secret=%s&vhost=%s&app=%s&stream=%s&url=%s&rtp_type=0&enable_fmp4=1",
            zlMediaConfig.getFullUrl(),
            zlMediaConfig.getSecret(),
            zlMediaConfig.getVhost(),
            zlMediaConfig.getApp(),
            streamName,
            rtspUrl
        );

        logger.info("Calling ZLM API: {}", apiUrl);
        String response = restTemplate.getForObject(apiUrl, String.class);
        logger.info("ZLM API response: {}", response);
        return response;
    }

    public boolean isMediaOnline(String streamName) {
        String apiUrl = String.format(
            "%s/index/api/isMediaOnline?secret=%s&schema=rtmp&vhost=%s&app=%s&stream=%s",
            zlMediaConfig.getFullUrl(),
            zlMediaConfig.getSecret(),
            zlMediaConfig.getVhost(),
            zlMediaConfig.getApp(),
            streamName
        );

        logger.info("Checking if stream is online: {}", apiUrl);
        try {
            @SuppressWarnings("unchecked")
            Map<String, Object> response = restTemplate.getForObject(apiUrl, Map.class);
            if (response != null) {
                Integer code = (Integer) response.get("code");
                Boolean online = (Boolean) response.get("online");
                logger.info("Stream online check - code: {}, online: {}", code, online);
                return code == 0 && Boolean.TRUE.equals(online);
            }
        } catch (Exception e) {
            logger.error("Failed to check stream online status", e);
        }
        return false;
    }

    public ZLMediaConfig getConfig() {
        return zlMediaConfig;
    }
}
