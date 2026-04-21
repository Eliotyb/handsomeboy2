package com.kindergarten.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.kindergarten.domain.SysUser;

public interface IUserService extends IService<SysUser> {

    /**
     * 根据用户名查询用户
     */
    SysUser selectUserByUsername(String username);

    /**
     * 根据手机号查询用户
     */
    SysUser selectUserByPhone(String phone);

    /**
     * 根据邮箱查询用户
     */
    SysUser selectUserByEmail(String email);

    /**
     * 注册新用户
     */
    boolean register(SysUser user);
}
