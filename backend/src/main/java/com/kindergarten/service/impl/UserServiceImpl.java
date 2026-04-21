package com.kindergarten.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.kindergarten.domain.SysUser;
import com.kindergarten.mapper.UserMapper;
import com.kindergarten.service.IUserService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, SysUser> implements IUserService {

    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Override
    public SysUser selectUserByUsername(String username) {
        return getOne(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getUsername, username)
                .eq(SysUser::getDelFlag, 0)
                .last("LIMIT 1"));
    }

    @Override
    public SysUser selectUserByPhone(String phone) {
        return getOne(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getPhone, phone)
                .eq(SysUser::getDelFlag, 0)
                .last("LIMIT 1"));
    }

    @Override
    public SysUser selectUserByEmail(String email) {
        return getOne(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getEmail, email)
                .eq(SysUser::getDelFlag, 0)
                .last("LIMIT 1"));
    }

    @Override
    public boolean register(SysUser user) {
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setStatus(1);
        user.setDelFlag(0);
        return save(user);
    }
}
