package com.cumt.foodreview.service;

import com.cumt.foodreview.common.BusinessException;
import com.cumt.foodreview.config.JwtUtil;
import com.cumt.foodreview.dto.AuthResponse;
import com.cumt.foodreview.dto.ForgotPasswordVerifyRequest;
import com.cumt.foodreview.dto.LoginRequest;
import com.cumt.foodreview.dto.PasswordChangeRequest;
import com.cumt.foodreview.dto.ProfileUpdateRequest;
import com.cumt.foodreview.dto.RegisterRequest;
import com.cumt.foodreview.dto.ResetPasswordRequest;
import com.cumt.foodreview.dto.ResetTokenResponse;
import com.cumt.foodreview.dto.UserVO;
import com.cumt.foodreview.entity.User;
import com.cumt.foodreview.mapper.UserMapper;
import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
public class AuthService {

    private static final String SECURITY_STUDENT_ID = "STUDENT_ID";
    private static final String SECURITY_CUSTOM = "CUSTOM";

    private final UserMapper userMapper;
    private final BCryptPasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    /**
     * 密保验证通过后发放的短期一次性重置凭证。
     * 不落库、10 分钟过期，重置成功后立即移除。
     */
    private final Cache<String, Long> resetTokens = Caffeine.newBuilder()
            .expireAfterWrite(10, TimeUnit.MINUTES)
            .maximumSize(10000)
            .build();

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        String username = request.getUsername().trim();
        if (userMapper.countByUsername(username) > 0) {
            throw new BusinessException("该用户名已被注册");
        }
        String securityQuestion = normalizeSecurityQuestion(request.getSecurityQuestion());
        String securityCode = request.getSecurityCode().trim();
        validateNewSecurityCode(securityQuestion, securityCode);

        User user = new User();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        String nickname = request.getNickname() == null ? "" : request.getNickname().trim();
        user.setNickname(nickname.isBlank() ? username : nickname);
        user.setRole("USER");
        user.setStatus("NORMAL");
        user.setSecurityQuestion(securityQuestion);
        user.setSecurityCodeHash(passwordEncoder.encode(securityCode));
        userMapper.insert(user);

        User saved = userMapper.findById(user.getUid());
        return new AuthResponse(
                jwtUtil.generate(saved.getUid(), saved.getRole()),
                jwtUtil.getExpireHours() * 3600,
                UserVO.from(saved)
        );
    }

    public AuthResponse login(LoginRequest request, boolean adminOnly) {
        User user = userMapper.findByUsername(request.getUsername().trim());
        if (user == null || !passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw BusinessException.unauthorized("用户名或密码错误");
        }
        if (!"NORMAL".equals(user.getStatus())) {
            throw new BusinessException(HttpStatus.FORBIDDEN, "该账号已注销，无法登录");
        }
        if (adminOnly && !"ADMIN".equals(user.getRole())) {
            throw new BusinessException(HttpStatus.FORBIDDEN, "该账号没有管理员权限");
        }
        if (!adminOnly && "ADMIN".equals(user.getRole())) {
            throw new BusinessException(HttpStatus.FORBIDDEN, "管理员请从管理端入口登录");
        }
        return new AuthResponse(
                jwtUtil.generate(user.getUid(), user.getRole()),
                jwtUtil.getExpireHours() * 3600,
                UserVO.from(user)
        );
    }

    public UserVO me(Long uid) {
        User user = userMapper.findById(uid);
        if (user == null || !"NORMAL".equals(user.getStatus())) {
            throw BusinessException.unauthorized("账号不可用，请重新登录");
        }
        return UserVO.from(user);
    }

    @Transactional
    public UserVO updateProfile(Long uid, ProfileUpdateRequest request) {
        String nickname = request.getNickname().trim();
        if (nickname.isEmpty()) {
            throw new BusinessException("昵称不能为空");
        }
        String avatar = request.getAvatar() == null || request.getAvatar().isBlank()
                ? null : request.getAvatar().trim();
        int changed = userMapper.updateProfile(uid, nickname, avatar);
        if (changed == 0) {
            throw BusinessException.unauthorized("账号不可用，请重新登录");
        }
        return UserVO.from(userMapper.findById(uid));
    }

    @Transactional
    public void changePassword(Long uid, PasswordChangeRequest request) {
        User user = userMapper.findById(uid);
        if (user == null) {
            throw BusinessException.unauthorized("账号不可用，请重新登录");
        }
        if (!passwordEncoder.matches(request.getOldPassword(), user.getPassword())) {
            throw new BusinessException("原密码不正确");
        }
        if (passwordEncoder.matches(request.getNewPassword(), user.getPassword())) {
            throw new BusinessException("新密码不能与原密码相同");
        }
        userMapper.updatePassword(uid, passwordEncoder.encode(request.getNewPassword()));
    }

    /**
     * 忘记密码第一步：校验用户名 + 密保问题 + 密保码。
     * 无论用户名是否存在、密保是否匹配，统一返回相同错误，避免泄露账号信息。
     */
    public ResetTokenResponse verifySecurity(ForgotPasswordVerifyRequest request) {
        String question = normalizeSecurityQuestion(request.getSecurityQuestion());
        String code = request.getSecurityCode().trim();
        User user = userMapper.findByUsername(request.getUsername().trim());

        boolean valid = user != null
                && "USER".equals(user.getRole())
                && "NORMAL".equals(user.getStatus())
                && question.equals(user.getSecurityQuestion())
                && user.getSecurityCodeHash() != null
                && passwordEncoder.matches(code, user.getSecurityCodeHash());
        if (!valid) {
            throw new BusinessException("用户名或密保码错误");
        }

        String token = UUID.randomUUID().toString().replace("-", "");
        resetTokens.put(token, user.getUid());
        return new ResetTokenResponse(token, 600);
    }

    /**
     * 忘记密码第二步：使用一次性重置凭证设置新密码。
     */
    @Transactional
    public void resetPassword(ResetPasswordRequest request) {
        Long uid = resetTokens.getIfPresent(request.getResetToken());
        if (uid == null) {
            throw new BusinessException("重置凭证已失效，请重新验证密保");
        }
        resetTokens.invalidate(request.getResetToken());

        User user = userMapper.findById(uid);
        if (user == null || !"NORMAL".equals(user.getStatus())) {
            throw new BusinessException("账号不可用，请联系管理员");
        }
        if (passwordEncoder.matches(request.getNewPassword(), user.getPassword())) {
            throw new BusinessException("新密码不能与原密码相同");
        }
        userMapper.updatePassword(uid, passwordEncoder.encode(request.getNewPassword()));
    }

    private String normalizeSecurityQuestion(String question) {
        String value = question == null ? "" : question.trim().toUpperCase(Locale.ROOT);
        if (!SECURITY_STUDENT_ID.equals(value) && !SECURITY_CUSTOM.equals(value)) {
            throw new BusinessException("密保问题类型不正确");
        }
        return value;
    }

    private void validateNewSecurityCode(String question, String code) {
        if (code.length() < 4 || code.length() > 32) {
            throw new BusinessException("密保码长度需为 4-32 位");
        }
        if (SECURITY_STUDENT_ID.equals(question) && !code.matches("^\\d{4,20}$")) {
            throw new BusinessException("学号需为 4-20 位数字");
        }
        if (SECURITY_CUSTOM.equals(question) && code.indexOf(' ') >= 0) {
            throw new BusinessException("自定义密保码不能包含空格");
        }
    }
}
