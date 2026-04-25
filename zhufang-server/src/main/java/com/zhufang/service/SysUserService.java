package com.zhufang.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.zhufang.common.LoginUser;
import com.zhufang.dto.LoginDTO;
import com.zhufang.dto.RegisterDTO;
import com.zhufang.entity.SysUser;

public interface SysUserService extends IService<SysUser> {

    LoginUser login(LoginDTO loginDTO);

    Boolean register(RegisterDTO registerDTO);

    SysUser getByUsername(String username);

    SysUser getByPhone(String phone);

    Boolean updatePassword(Long userId, String oldPassword, String newPassword);
}