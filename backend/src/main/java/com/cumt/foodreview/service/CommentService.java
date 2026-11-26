package com.cumt.foodreview.service;

import com.cumt.foodreview.common.BusinessException;
import com.cumt.foodreview.common.PageResult;
import com.cumt.foodreview.dto.AdminCommentVO;
import com.cumt.foodreview.dto.CommentVO;
import com.cumt.foodreview.dto.MyCommentVO;
import com.cumt.foodreview.entity.Comment;
import com.cumt.foodreview.entity.Post;
import com.cumt.foodreview.mapper.CommentMapper;
import com.cumt.foodreview.mapper.PostMapper;
import com.cumt.foodreview.websocket.NotifyWebSocketHandler;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CommentService {

    private final CommentMapper commentMapper;
    private final PostMapper postMapper;
    private final CacheService cacheService;
    private final NotifyWebSocketHandler webSocketHandler;

    public List<CommentVO> listByPost(Long pid) {
        Post post = postMapper.findEntityById(pid);
        if (post == null || Integer.valueOf(1).equals(post.getDeleted())) {
            throw BusinessException.notFound("帖子不存在或已被删除");
        }
        return commentMapper.selectByPid(pid);
    }

    @Transactional
    public CommentVO create(Long uid, Long pid, String content) {
        Post post = postMapper.findEntityById(pid);
        if (post == null || Integer.valueOf(1).equals(post.getDeleted())) {
            throw BusinessException.notFound("帖子不存在或已被删除");
        }
        String trimmed = content == null ? "" : content.trim();
        if (trimmed.isEmpty()) {
            throw new BusinessException("评论内容不能为空");
        }
        if (trimmed.length() > 500) {
            throw new BusinessException("评论最多 500 个字符");
        }
        Comment comment = new Comment();
        comment.setPid(pid);
        comment.setUid(uid);
        comment.setContent(trimmed);
        comment.setDeleted(0);
        commentMapper.insert(comment);

        CommentVO vo = commentMapper.selectVOById(comment.getCid());
        cacheService.evictContentCaches();
        webSocketHandler.broadcastNewComment(vo);
        return vo;
    }

    @Transactional
    public void deleteOwn(Long uid, Long cid) {
        Comment comment = commentMapper.findById(cid);
        if (comment == null || Integer.valueOf(1).equals(comment.getDeleted())) {
            throw BusinessException.notFound("评论不存在或已被删除");
        }
        if (!comment.getUid().equals(uid)) {
            throw BusinessException.forbidden("只能删除自己的评论");
        }
        commentMapper.softDeleteOwn(cid, uid);
        cacheService.evictContentCaches();
        webSocketHandler.broadcastCommentDeleted(comment.getPid(), cid);
    }

    public List<MyCommentVO> mine(Long uid) {
        return commentMapper.selectMine(uid);
    }

    public List<CommentVO> byUser(Long uid) {
        return commentMapper.selectByUid(uid);
    }

    public long countByUser(Long uid) {
        return commentMapper.countByUid(uid);
    }

    public PageResult<AdminCommentVO> adminList(int page, int size, String keyword, Long pid) {
        int safePage = Math.max(page, 1);
        int safeSize = Math.min(Math.max(size, 1), 50);
        String safeKeyword = keyword == null ? null : keyword.trim();
        Long safePid = pid != null && pid > 0 ? pid : null;

        PageHelper.startPage(safePage, safeSize);
        List<AdminCommentVO> comments = commentMapper.selectAdminPage(safeKeyword, safePid);
        PageInfo<AdminCommentVO> info = new PageInfo<>(comments);
        return PageResult.of(info, safePage, safeSize);
    }

    @Transactional
    public void adminDelete(Long cid) {
        Comment comment = commentMapper.findById(cid);
        if (comment == null || Integer.valueOf(1).equals(comment.getDeleted())) {
            throw BusinessException.notFound("评论不存在或已被删除");
        }
        commentMapper.softDeleteAdmin(cid);
        cacheService.evictContentCaches();
        webSocketHandler.broadcastCommentDeleted(comment.getPid(), cid);
    }
}
