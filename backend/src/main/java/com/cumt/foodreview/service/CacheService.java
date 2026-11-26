package com.cumt.foodreview.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class CacheService {

    public static final String MERCHANT_LIST = "merchantList";
    public static final String MERCHANT_DETAIL = "merchantDetail";
    public static final String MERCHANT_OPTIONS = "merchantOptions";
    public static final String DASHBOARD = "dashboard";

    private static final String[] CACHE_NAMES = {
            MERCHANT_LIST, MERCHANT_DETAIL, MERCHANT_OPTIONS, DASHBOARD
    };

    private final CacheManager cacheManager;

    public void evictContentCaches() {
        for (String name : CACHE_NAMES) {
            Cache cache = cacheManager.getCache(name);
            if (cache != null) {
                cache.clear();
            }
        }
        log.debug("Content caches cleared");
    }
}
