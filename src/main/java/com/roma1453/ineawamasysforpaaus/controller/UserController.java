package com.roma1453.ineawamasysforpaaus.controller;

import com.roma1453.ineawamasysforpaaus.common.result.Result;
import com.roma1453.ineawamasysforpaaus.common.utils.JwtUtils;
import com.roma1453.ineawamasysforpaaus.dto.req.ChangePasswordReq;
import com.roma1453.ineawamasysforpaaus.entity.SysUser;
import com.roma1453.ineawamasysforpaaus.serviceface.UserService;
import jakarta.servlet.http.HttpServletRequest;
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
    public Result<SysUser> me(HttpServletRequest request) {
        // 从请求头提取 Token 并解析 userId
        String token = jwtUtils.getTokenFromRequest(request);
        Long userId = jwtUtils.getUserId(token);
        SysUser user = userService.getById(userId);
        // 抹去密码，防止泄露
        user.setPassword(null);
        return Result.success(user);
    }

    /**
     * 修改密码
     */
    @PutMapping("/me/password")
    public Result<Void> changeMyPassword(@RequestBody @Valid ChangePasswordReq req,
                                         HttpServletRequest request) {
        String token = jwtUtils.getTokenFromRequest(request);
        Long userId = jwtUtils.getUserId(token);

        // 防止有人恶意传别人的 userId，强制使用当前登录人 ID
        req.setUserId(userId);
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

}
