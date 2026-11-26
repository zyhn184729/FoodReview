package com.cumt.foodreview.dto;

import java.util.List;

public record UserDetailVO(UserVO user, List<PostVO> posts, List<CommentVO> comments) {
}
