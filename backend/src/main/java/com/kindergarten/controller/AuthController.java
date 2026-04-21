package com.kindergarten.controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.kindergarten.common.core.domain.AjaxResult;
import com.kindergarten.common.utils.CaptchaUtils;
import com.kindergarten.domain.SysUser;
import com.kindergarten.service.IUserService;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private IUserService userService;

    @Autowired
    private CaptchaUtils captchaUtils;

    @Autowired
    private RedisTemplate<String, String> redisTemplate;

    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
    private final ObjectMapper objectMapper = new ObjectMapper();

    private static final String JWT_SECRET = "kindicare-secret-key-2024";
    private static final long JWT_EXPIRATION = 86400000L;
    private static final String TOKEN_PREFIX = "login:token:";
    private static final long TOKEN_EXPIRE_HOURS = 24;

    @GetMapping("/captcha")
    public AjaxResult getCaptcha() {
        CaptchaUtils.CaptchaResult result = captchaUtils.generateCaptcha();
        Map<String, String> data = new HashMap<>();
        data.put("captchaKey", result.getCaptchaKey());
        data.put("captchaImage", result.getCaptchaImageBase64());
        data.put("captchaCode", result.getCaptchaCode());
        return AjaxResult.success(data);
    }

    @PostMapping("/login")
    public AjaxResult login(@RequestBody Map<String, String> params, HttpServletRequest request) {
        String username = params.get("username");
        String password = params.get("password");
        String captchaKey = params.get("captchaKey");
        String captchaCode = params.get("captchaCode");

        if (username == null || username.trim().isEmpty()) {
            return AjaxResult.error("用户名不能为空");
        }
        if (password == null || password.trim().isEmpty()) {
            return AjaxResult.error("密码不能为空");
        }

        boolean captchaVerified = captchaUtils.verifyCaptcha(captchaKey, captchaCode);
        if (!captchaVerified) {
            return AjaxResult.error("验证码错误或已过期");
        }

        SysUser user = userService.selectUserByUsername(username.trim());
        if (user == null) {
            return AjaxResult.error("用户不存在");
        }
        if (user.getStatus() == 0) {
            return AjaxResult.error("账号已被禁用，请联系管理员");
        }
        if (!passwordEncoder.matches(password, user.getPassword())) {
            return AjaxResult.error("用户名或密码错误");
        }

        user.setLastLoginIp(getClientIp(request));
        user.setLastLoginTime(LocalDateTime.now());
        userService.updateById(user);

        String token = generateToken(user);
        Map<String, Object> userInfo = buildUserInfo(user);

        try {
            redisTemplate.opsForValue().set(
                TOKEN_PREFIX + token,
                objectMapper.writeValueAsString(userInfo),
                TOKEN_EXPIRE_HOURS,
                TimeUnit.HOURS
            );
        } catch (JsonProcessingException e) {
            System.err.println("存储登录信息到Redis失败: " + e.getMessage());
        }

        userInfo.put("token", token);
        return AjaxResult.success("登录成功", userInfo);
    }

    @PostMapping("/register")
    public AjaxResult register(@RequestBody SysUser registerUser) {
        String username = registerUser.getUsername();
        String email = registerUser.getEmail();
        String phone = registerUser.getPhone();
        String password = registerUser.getPassword();
        String confirmPassword = registerUser.getConfirmPassword();
        String role = registerUser.getRole();

        if (username == null || username.trim().isEmpty() || username.length() < 3 || username.length() > 20) {
            return AjaxResult.error("用户名长度必须在3-20个字符之间");
        }
        if (!username.matches("^[a-zA-Z0-9_]+$")) {
            return AjaxResult.error("用户名只能包含字母、数字和下划线");
        }
        if (userService.selectUserByUsername(username) != null) {
            return AjaxResult.error("该用户名已被注册");
        }
        if (email != null && !email.isEmpty() && !email.matches("^[\\w.-]+@[\\w.-]+\\.\\w+$")) {
            return AjaxResult.error("邮箱格式不正确");
        }
        if (email != null && !email.isEmpty() && userService.selectUserByEmail(email) != null) {
            return AjaxResult.error("该邮箱已被注册");
        }
        if (phone == null || phone.isEmpty() || !phone.matches("^1[3-9]\\d{9}$")) {
            return AjaxResult.error("请输入正确的手机号码");
        }
        if (userService.selectUserByPhone(phone) != null) {
            return AjaxResult.error("该手机号已被注册");
        }
        if (password == null || password.length() < 6 || password.length() > 30) {
            return AjaxResult.error("密码长度必须在6-30个字符之间");
        }
        if (!password.equals(confirmPassword)) {
            return AjaxResult.error("两次输入的密码不一致");
        }
        if (role == null || role.isEmpty()) {
            role = "parent";
        } else if (!role.matches("^(admin|teacher|parent)$")) {
            return AjaxResult.error("无效的角色类型");
        }

        SysUser user = new SysUser();
        user.setUsername(username.trim());
        user.setPassword(password);
        user.setEmail(email);
        user.setPhone(phone);
        user.setNickname(registerUser.getNickname() != null ? registerUser.getNickname() : username);
        user.setGender(registerUser.getGender() != null ? registerUser.getGender() : "0");
        user.setRole(role);
        user.setRemark(registerUser.getRemark());

        boolean success = userService.register(user);
        if (success) {
            return AjaxResult.success("注册成功", null);
        } else {
            return AjaxResult.error("注册失败，请稍后重试");
        }
    }

    @PostMapping("/verify-token")
    public AjaxResult verifyToken(@RequestHeader(value = "Authorization", required = false) String token) {
        if (token == null || token.isEmpty()) {
            return AjaxResult.error("未登录或登录已过期");
        }
        token = token.replace("Bearer ", "");

        try {
            Jwts.parser()
                    .setSigningKey(JWT_SECRET)
                    .parseClaimsJws(token);

            String userInfoJson = redisTemplate.opsForValue().get(TOKEN_PREFIX + token);
            if (userInfoJson == null) {
                return AjaxResult.error("登录已过期，请重新登录");
            }
            return AjaxResult.success("Token有效");
        } catch (Exception e) {
            return AjaxResult.error("Token无效或已过期");
        }
    }

    @PostMapping("/logout")
    public AjaxResult logout(@RequestHeader(value = "Authorization", required = false) String token) {
        if (token != null && !token.isEmpty()) {
            token = token.replace("Bearer ", "");
            redisTemplate.delete(TOKEN_PREFIX + token);
        }
        return AjaxResult.success("退出成功");
    }

    @PostMapping("/reset-password")
    public AjaxResult resetPassword() {
        String newHash = passwordEncoder.encode("admin123");
        System.out.println("[Reset Password] 新的密码哈希: " + newHash);

        SysUser admin = userService.selectUserByUsername("admin");
        if (admin != null) {
            admin.setPassword(newHash);
            userService.updateById(admin);
            System.out.println("[Reset Password] admin密码已重置为: admin123");
            return AjaxResult.success("密码已重置为: admin123", null);
        }
        return AjaxResult.error("未找到admin用户");
    }

    private String generateToken(SysUser user) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("userId", user.getUserId());
        claims.put("username", user.getUsername());
        claims.put("role", user.getRole());

        return Jwts.builder()
                .setClaims(claims)
                .setSubject(String.valueOf(user.getUserId()))
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + JWT_EXPIRATION))
                .signWith(SignatureAlgorithm.HS256, JWT_SECRET)
                .compact();
    }

    private Map<String, Object> buildUserInfo(SysUser user) {
        Map<String, Object> userInfo = new HashMap<>();
        userInfo.put("id", user.getUserId());
        userInfo.put("username", user.getUsername());
        userInfo.put("nickname", user.getNickname());
        userInfo.put("avatar", user.getAvatar() != null ? user.getAvatar() : "");
        userInfo.put("email", user.getEmail());
        userInfo.put("phone", user.getPhone());
        userInfo.put("gender", user.getGender());
        userInfo.put("role", user.getRole());

        String[] permissions;
        switch (user.getRole()) {
            case "admin":
                permissions = new String[]{"*:*:*"};
                break;
            case "teacher":
                permissions = new String[]{"student:list", "student:add", "student:edit",
                        "message:list", "message:send", "moment:view", "moment:add"};
                break;
            default:
                permissions = new String[]{"student:view", "message:view", "message:send", "moment:view"};
                break;
        }
        userInfo.put("permissions", permissions);
        return userInfo;
    }

    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        return ip;
    }
}
