package com.cumt.foodreview.service;

import com.cumt.foodreview.common.BusinessException;
import com.cumt.foodreview.common.PageResult;
import com.cumt.foodreview.dto.CommentVO;
import com.cumt.foodreview.dto.PostVO;
import com.cumt.foodreview.dto.UserDetailVO;
import com.cumt.foodreview.dto.UserVO;
import com.cumt.foodreview.entity.User;
import com.cumt.foodreview.mapper.CommentMapper;
import com.cumt.foodreview.mapper.PostMapper;
import com.cumt.foodreview.mapper.UserMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AdminUserService {

    private static final Set<String> SORTS = Set.of("uid", "name");
    private static final int MAX_PAGE_SIZE = 50;

    private final UserMapper userMapper;
    private final PostMapper postMapper;
    private final CommentMapper commentMapper;
    private final PostService postService;
    private final CacheService cacheService;
    private final BCryptPasswordEncoder passwordEncoder;

    public PageResult<UserVO> list(int page, int size, String keyword, String sort) {
        int safePage = Math.max(page, 1);
        int safeSize = Math.min(Math.max(size, 1), MAX_PAGE_SIZE);
        String safeSort = SORTS.contains(sort) ? sort : "uid";
        PageHelper.startPage(safePage, safeSize);
        List<UserVO> users = userMapper.selectUserPage(
                keyword == null ? null : keyword.trim(), safeSort);
        PageInfo<UserVO> info = new PageInfo<>(users);
        return PageResult.of(info, safePage, safeSize);
    }

    public UserDetailVO detail(Long uid) {
        User user = userMapper.findById(uid);
        if (user == null || !"USER".equals(user.getRole())) {
            throw BusinessException.notFound("用户不存在");
        }
        UserVO vo = UserVO.from(user);
        List<PostVO> posts = postMapper.selectFeed(null, uid, null, "newest", false, null);
        posts.forEach(postService::parseImages);
        List<CommentVO> comments = commentMapper.selectByUid(uid);
        vo.setPostCount((long) posts.size());
        vo.setCommentCount((long) comments.size());
        return new UserDetailVO(vo, posts, comments);
    }

    @Transactional
    public void delete(Long uid, String mode) {
        User user = userMapper.findById(uid);
        if (user == null || !"USER".equals(user.getRole())) {
            throw BusinessException.notFound("用户不存在");
        }
        if (!"cascade".equals(mode) && !"anonymize".equals(mode)) {
            throw new BusinessException("删除方式不合法");
        }
        if ("cascade".equals(mode)) {
            int changed = userMapper.deleteById(uid);
            if (changed == 0) {
                throw new BusinessException("删除失败，请刷新后重试");
            }
        } else {
            if ("ANONYMIZED".equals(user.getStatus())) {
                throw new BusinessException("该用户已经是匿名状态");
            }
            String username = "deleted_" + uid + "_" + System.currentTimeMillis() / 1000;
            String randomPassword = passwordEncoder.encode(UUID.randomUUID().toString());
            userMapper.anonymize(uid, username, randomPassword);
        }
        cacheService.evictContentCaches();
    }
}
