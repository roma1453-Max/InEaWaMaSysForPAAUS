package com.roma1453.ineawamasysforpaaus.controller;

import com.roma1453.ineawamasysforpaaus.common.result.Result;
import com.roma1453.ineawamasysforpaaus.common.utils.JwtUtils;
import com.roma1453.ineawamasysforpaaus.entity.SysUser;
import com.roma1453.ineawamasysforpaaus.serviceface.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 用户登录 / 管理员接口
 */
@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;
    private final JwtUtils jwtUtils;

    /**
     * 登录，返回 token
     */
    @PostMapping("/login")
    public Result<Map<String, Object>> login(@RequestBody @Valid LoginReq req) {
        SysUser user = userService.login(req.getUsername(), req.getPassword());

        String token = jwtUtils.generateToken(user.getId(), user.getUsername(), user.getRole());

        Map<String, Object> data = new HashMap<>();
        data.put("token", token);
        data.put("expire", jwtUtils.getExpireSeconds());
        data.put("user", user);
        return Result.success(data);
    }

    /**
     * 退出登录（前端清除 token 即可，后端可留空或加入黑名单）
     */
    @PostMapping("/logout")
    public Result<Void> logout() {
        return Result.success();
    }

    /**
     * 获取当前登录用户信息
     */
    @GetMapping("/me")
    public Result<SysUser> me(@RequestHeader(value = "Authorization", required = false) String authorization) {
        String token = authorization != null && authorization.startsWith("Bearer ")
                ? authorization.substring(7) : null;
        Long userId = jwtUtils.getUserId(token);
        return Result.success(userService.getById(userId));
    }

    /**
     * 修改密码
     */
    @PutMapping("/password")
    public Result<Void> changePassword(@RequestBody @Valid ChangePasswordReq req) {
        userService.changePassword(req);
        return Result.success();
    }

    /* ========== 管理员：用户管理 ========== */

    @GetMapping
    public Result<Page<SysUser>> page(
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        return Result.success(userService.page(keyword, pageNum, pageSize));
    }

    @GetMapping("/{id}")
    public Result<SysUser> getById(@PathVariable Long id) {
        return Result.success(userService.getById(id));
    }

    @PostMapping
    public Result<Void> create(@RequestBody @Valid SysUser user) {
        userService.create(user);
        return Result.success();
    }

    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody @Valid SysUser user) {
        userService.update(id, user);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        userService.delete(id);
        return Result.success();
    }

    /* ========== 内部请求体类 ========== */

    @lombok.Data
    public static class LoginReq {
        @jakarta.validation.constraints.NotBlank(message = "用户名不能为空")
        private String username;
        @jakarta.validation.constraints.NotBlank(message = "密码不能为空")
        private String password;
    }

    @lombok.Data
    public static class ChangePasswordReq {
        @jakarta.validation.constraints.NotNull(message = "用户ID不能为空")
        private Long userId;
        @jakarta.validation.constraints.NotBlank(message = "旧密码不能为空")
        private String oldPassword;
        @jakarta.validation.constraints.NotBlank(message = "新密码不能为空")
        @jakarta.validation.constraints.Size(min = 6, message = "新密码长度至少6位")
        private String newPassword;
    }
}
