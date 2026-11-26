package com.cumt.foodreview.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class ScheduledTaskService {

    private final CacheService cacheService;

    /**
     * 定时刷新评分/商家聚合缓存。Spring Task 在应用内调度，无需额外中间件。
     */
    @Scheduled(cron = "0 */10 * * * *")
    public void refreshAggregationCache() {
        cacheService.evictContentCaches();
        log.info("[Spring Task] 商家评分与首页聚合缓存已刷新");
    }
}
