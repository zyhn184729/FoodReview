package com.cumt.foodreview.mapper;

import com.cumt.foodreview.dto.UserVO;
import com.cumt.foodreview.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface UserMapper {

    User findByUsername(@Param("username") String username);

    User findById(@Param("uid") Long uid);

    int insert(User user);

    int updateProfile(@Param("uid") Long uid,
                      @Param("nickname") String nickname,
                      @Param("avatar") String avatar);

    int updatePassword(@Param("uid") Long uid, @Param("password") String password);

    int anonymize(@Param("uid") Long uid,
                  @Param("username") String username,
                  @Param("password") String password);

    int deleteById(@Param("uid") Long uid);

    List<UserVO> selectUserPage(@Param("keyword") String keyword, @Param("sort") String sort);

    List<UserVO> selectAllForExport(@Param("keyword") String keyword);

    long countUsers();

    long countByUsername(@Param("username") String username);
}
