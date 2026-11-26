package com.cumt.foodreview.service;

import com.cumt.foodreview.dto.DailyCount;
import com.cumt.foodreview.dto.MerchantVO;
import com.cumt.foodreview.dto.PostVO;
import com.cumt.foodreview.dto.RatingCount;
import com.cumt.foodreview.dto.StatsVO;
import com.cumt.foodreview.mapper.CommentMapper;
import com.cumt.foodreview.mapper.MerchantMapper;
import com.cumt.foodreview.mapper.PostMapper;
import com.cumt.foodreview.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class StatsService {

    private static final DateTimeFormatter DAY = DateTimeFormatter.ofPattern("MM-dd");

    private final UserMapper userMapper;
    private final MerchantMapper merchantMapper;
    private final PostMapper postMapper;
    private final CommentMapper commentMapper;
    private final PostService postService;

    @Cacheable(cacheNames = CacheService.DASHBOARD, key = "'overview'")
    public StatsVO overview() {
        List<DailyCount> rawTrend = postMapper.selectPostTrend(6);
        Map<String, Long> countMap = new HashMap<>();
        for (DailyCount row : rawTrend) {
            countMap.put(row.getDate(), row.getCount());
        }
        List<StatsVO.TrendPoint> trend = new ArrayList<>();
        LocalDate today = LocalDate.now();
        for (int i = 6; i >= 0; i--) {
            LocalDate date = today.minusDays(i);
            String key = date.toString();
            trend.add(new StatsVO.TrendPoint(
                    date.format(DAY),
                    countMap.getOrDefault(key, 0L)
            ));
        }

        Map<Integer, Long> ratingMap = new HashMap<>();
        for (RatingCount row : postMapper.selectRatingDistribution()) {
            ratingMap.put(row.getRating(), row.getCount());
        }
        List<StatsVO.RatingPoint> distribution = new ArrayList<>();
        for (int star = 1; star <= 5; star++) {
            distribution.add(new StatsVO.RatingPoint(star, ratingMap.getOrDefault(star, 0L)));
        }

        List<StatsVO.MerchantRankVO> topMerchants = merchantMapper.selectTopRated(5).stream()
                .map(m -> new StatsVO.MerchantRankVO(
                        m.getSid(), m.getName(), m.getImage(),
                        m.getAvgRating() == null ? 0 : m.getAvgRating().doubleValue(),
                        m.getPostCount() == null ? 0 : m.getPostCount()))
                .toList();

        List<PostVO> recentPosts = postMapper.selectRecent(6);
        recentPosts.forEach(postService::parseImages);

        return new StatsVO(
                userMapper.countUsers(),
                merchantMapper.countAll(),
                postMapper.countActive(),
                commentMapper.countAll(),
                postMapper.countToday(),
                trend,
                distribution,
                topMerchants,
                recentPosts
        );
    }

    public List<MerchantVO> hotMerchants(int limit) {
        return merchantMapper.selectTopRated(limit);
    }
}
