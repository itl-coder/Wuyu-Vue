package com.wuyu.system.controller;

import com.wuyu.common.annotation.Log;
import com.wuyu.common.base.LoginUser;
import com.wuyu.common.result.R;
import com.wuyu.common.utils.SecurityUtils;
import com.wuyu.framework.security.TokenService;
import com.wuyu.system.dto.LoginRequest;
import com.wuyu.system.dto.LoginResponse;
import com.wuyu.system.dto.UserInfoResponse;
import com.wuyu.system.entity.SysUser;
import com.wuyu.system.service.SysMenuService;
import com.wuyu.system.service.SysUserService;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

/**
 * 认证控制器 — JWT + Redis 架构
 *
 * <h3>登录流程</h3>
 * <ol>
 *   <li>接收用户名密码</li>
 *   <li>AuthenticationManager 认证（调用 UserDetailsServiceImpl 查 DB）</li>
 *   <li>获取完整 LoginUser（含角色/权限）</li>
 *   <li>TokenService.createToken() → Redis 缓存 + 签发最小 JWT</li>
 *   <li>返回 JWT 给前端</li>
 * </ol>
 *
 * <h3>登出流程</h3>
 * <ol>
 *   <li>从 SecurityContext 获取 loginUserKey</li>
 *   <li>TokenService.logout() → 删除 Redis 会话</li>
 *   <li>前端清除 JWT</li>
 * </ol>
 */
@Slf4j
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final TokenService tokenService;
    private final SysUserService userService;
    private final SysMenuService menuService;

    public AuthController(AuthenticationManager authenticationManager,
                          TokenService tokenService,
                          SysUserService userService,
                          SysMenuService menuService) {
        this.authenticationManager = authenticationManager;
        this.tokenService = tokenService;
        this.userService = userService;
        this.menuService = menuService;
    }

    /**
     * 用户登录
     */
    @Log(title = "用户登录", businessType = "LOGIN")
    @PostMapping("/login")
    public R<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        // 1. Spring Security 认证（调用 UserDetailsServiceImpl.loadUserByUsername 查 DB）
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword()));

        // 2. 获取完整的 LoginUser（含角色/权限，由 UserDetailsServiceImpl 构建）
        LoginUser loginUser = (LoginUser) authentication.getPrincipal();

        // 3. TokenService: Redis 缓存 LoginUser + 签发最小 JWT
        String token = tokenService.createToken(loginUser);

        // 4. 返回 Token
        LoginResponse response = new LoginResponse(token, 24 * 60 * 60L);
        log.info("用户 {} 登录成功, loginUserKey={}", loginUser.getUsername(), loginUser.getLoginUserKey());
        return R.ok("登录成功", response);
    }

    /**
     * 获取当前登录用户信息（用户详情 + 角色 + 权限）
     * <p>
     * LoginUser 从 Redis 加载，含完整角色/权限。
     * 用户详情从数据库查询（仅查 sys_user 表）。
     */
    @GetMapping("/info")
    public R<UserInfoResponse> getUserInfo() {
        LoginUser loginUser = SecurityUtils.getLoginUser();
        if (loginUser == null) {
            return R.unauthorized("请先登录");
        }

        SysUser user = userService.getUserById(loginUser.getUserId());

        UserInfoResponse info = new UserInfoResponse();
        info.setUser(user);
        info.setRoles(loginUser.getRoles());
        info.setPermissions(loginUser.getPermissions());

        return R.ok(info);
    }

    /**
     * 获取当前用户的动态路由（菜单树）
     * <p>
     * 菜单树每次从数据库查询，不缓存在 Redis 中。
     * 这样菜单修改后前端刷新即可看到效果。
     */
    @GetMapping("/routers")
    public R<?> getRouters() {
        LoginUser loginUser = SecurityUtils.getLoginUser();
        if (loginUser == null) {
            return R.unauthorized("请先登录");
        }
        return R.ok(menuService.getUserMenuTree(loginUser.getUserId()));
    }

    /**
     * 用户登出 — 删除 Redis 会话，JWT 自动失效
     */
    @PostMapping("/logout")
    public R<Void> logout() {
        LoginUser loginUser = SecurityUtils.getLoginUser();
        if (loginUser != null && loginUser.getLoginUserKey() != null) {
            tokenService.logout(loginUser.getLoginUserKey());
            log.info("用户 {} 登出", loginUser.getUsername());
        }
        return R.ok();
    }
}
