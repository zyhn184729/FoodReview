package com.cumt.foodreview.dto;

import java.io.Serializable;
import java.util.List;

public record StatsVO(
        long userCount,
        long merchantCount,
        long postCount,
        long commentCount,
        long todayPostCount,
        List<TrendPoint> postTrend,
        List<RatingPoint> ratingDistribution,
        List<MerchantRankVO> topMerchants,
        List<PostVO> recentPosts
) implements Serializable {
    public record TrendPoint(String date, long count) implements Serializable {
    }

    public record RatingPoint(int rating, long count) implements Serializable {
    }

    public record MerchantRankVO(Long sid, String name, String image, double avgRating, long postCount) implements Serializable {
    }
}
