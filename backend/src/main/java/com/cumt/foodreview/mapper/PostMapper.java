package com.cumt.foodreview.mapper;

import com.cumt.foodreview.dto.DailyCount;
import com.cumt.foodreview.dto.PostVO;
import com.cumt.foodreview.dto.RatingCount;
import com.cumt.foodreview.entity.Post;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface PostMapper {

    List<PostVO> selectFeed(@Param("sid") Long sid,
                            @Param("uid") Long uid,
                            @Param("keyword") String keyword,
                            @Param("sort") String sort,
                            @Param("includeDeleted") boolean includeDeleted,
                            @Param("featured") Boolean featured);

    PostVO selectByPid(@Param("pid") Long pid);

    Post findEntityById(@Param("pid") Long pid);

    int insert(Post post);

    int updateOwn(Post post);

    int updateFeatured(@Param("pid") Long pid, @Param("featured") Integer featured);

    int softDelete(@Param("pid") Long pid);

    int softDeleteOwn(@Param("pid") Long pid, @Param("uid") Long uid);

    int unlinkMerchant(@Param("pid") Long pid);

    int updateMerchant(@Param("pid") Long pid, @Param("sid") Long sid);

    long countActive();

    long countToday();

    long countByUid(@Param("uid") Long uid);

    List<PostVO> selectRecent(@Param("limit") int limit);

    List<PostVO> selectAllForExport(@Param("keyword") String keyword);

    List<DailyCount> selectPostTrend(@Param("days") int days);

    List<RatingCount> selectRatingDistribution();
}
