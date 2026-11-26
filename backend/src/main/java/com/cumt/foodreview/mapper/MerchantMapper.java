package com.cumt.foodreview.mapper;

import com.cumt.foodreview.dto.MerchantVO;
import com.cumt.foodreview.entity.Merchant;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface MerchantMapper {

    List<MerchantVO> selectList(@Param("keyword") String keyword, @Param("sort") String sort);

    MerchantVO selectVOById(@Param("sid") Long sid);

    Merchant findById(@Param("sid") Long sid);

    List<MerchantVO> selectOptions(@Param("keyword") String keyword, @Param("limit") int limit);

    List<MerchantVO> selectTopRated(@Param("limit") int limit);

    int insert(Merchant merchant);

    int update(Merchant merchant);

    int deleteById(@Param("sid") Long sid);

    long countAll();

    long countByName(@Param("name") String name, @Param("excludeSid") Long excludeSid);
}
