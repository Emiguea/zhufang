package com.zhufang.controller;

import com.zhufang.common.LoginUser;
import com.zhufang.common.Result;
import com.zhufang.common.UserContext;
import com.zhufang.dto.LoginDTO;
import com.zhufang.dto.RegisterDTO;
import com.zhufang.entity.SysUser;
import com.zhufang.service.SysUserService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

@Api(tags = "认证管理")
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class AuthController {

    private final SysUserService sysUserService;

    @ApiOperation("用户登录")
    @PostMapping("/login")
    public Result<LoginUser> login(@Valid @RequestBody LoginDTO loginDTO) {
        LoginUser loginUser = sysUserService.login(loginDTO);
        return Result.success(loginUser);
    }

    @ApiOperation("用户注册")
    @PostMapping("/register")
    public Result<Boolean> register(@Valid @RequestBody RegisterDTO registerDTO) {
        Boolean result = sysUserService.register(registerDTO);
        return Result.success(result);
    }

    @ApiOperation("获取当前用户信息")
    @GetMapping("/user/info")
    public Result<SysUser> getUserInfo() {
        Long userId = UserContext.getUserId();
        SysUser user = sysUserService.getById(userId);
        user.setPassword(null);
        return Result.success(user);
    }

    @ApiOperation("修改密码")
    @PostMapping("/user/password")
    public Result<Boolean> updatePassword(
            @RequestParam String oldPassword,
            @RequestParam String newPassword) {
        Long userId = UserContext.getUserId();
        Boolean result = sysUserService.updatePassword(userId, oldPassword, newPassword);
        return Result.success(result);
    }

    @ApiOperation("退出登录")
    @PostMapping("/logout")
    public Result<Void> logout() {
        UserContext.clear();
        return Result.success();
    }
}