package com.cumt.foodreview.mapper;

import com.cumt.foodreview.dto.AdminCommentVO;
import com.cumt.foodreview.dto.CommentVO;
import com.cumt.foodreview.dto.MyCommentVO;
import com.cumt.foodreview.entity.Comment;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface CommentMapper {

    int insert(Comment comment);

    Comment findById(@Param("cid") Long cid);

    CommentVO selectVOById(@Param("cid") Long cid);

    List<CommentVO> selectByPid(@Param("pid") Long pid);

    List<MyCommentVO> selectMine(@Param("uid") Long uid);

    List<CommentVO> selectByUid(@Param("uid") Long uid);

    List<AdminCommentVO> selectAdminPage(@Param("keyword") String keyword, @Param("pid") Long pid);

    List<AdminCommentVO> selectAllForExport(@Param("keyword") String keyword, @Param("pid") Long pid);

    int softDeleteOwn(@Param("cid") Long cid, @Param("uid") Long uid);

    int softDeleteAdmin(@Param("cid") Long cid);

    int softDeleteByPid(@Param("pid") Long pid);

    long countAll();

    long countByUid(@Param("uid") Long uid);
}
