package org.example.mgnrega.service;

import org.example.mgnrega.model.DistrictMetrics;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.List;

@Service
public class CacheService {
    private final RedisTemplate<String, Object> redis;

    public CacheService(RedisTemplate<String, Object> redis) {
        this.redis = redis;
    }

    public void cacheDistrictLatest(String districtCode, DistrictMetrics metrics) {
        String key = "district:latest:" + districtCode;
        redis.opsForValue().set(key, metrics, Duration.ofHours(12));
    }

    public void cacheStateMonth(String monthKey, List<DistrictMetrics> metrics) {
        String key = "state:month:" + monthKey;
        redis.opsForValue().set(key, metrics, Duration.ofHours(24));
    }
}
