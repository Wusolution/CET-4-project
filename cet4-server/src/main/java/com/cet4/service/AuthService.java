package com.cet4.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.cet4.common.BizException;
import com.cet4.common.PasswordUtil;
import com.cet4.dto.LoginRequest;
import com.cet4.dto.LoginResponse;
import com.cet4.entity.User;
import com.cet4.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserMapper userMapper;
    private final TokenService tokenService;

    /** 注册并自动登录 */
    public LoginResponse register(LoginRequest req) {
        String username = req.username().trim();
        Long exists = userMapper.selectCount(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, username));
        if (exists != null && exists > 0) {
            throw new BizException("用户名已存在，请直接登录");
        }
        User user = new User();
        user.setUsername(username);
        user.setPassword(PasswordUtil.hash(req.password(), username));
        user.setDailyTarget(15);
        userMapper.insert(user);
        return buildLoginResponse(user);
    }

    public LoginResponse login(LoginRequest req) {
        String username = req.username().trim();
        User user = userMapper.selectOne(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, username));
        if (user == null || !PasswordUtil.matches(req.password(), username, user.getPassword())) {
            throw new BizException("用户名或密码错误");
        }
        return buildLoginResponse(user);
    }

    private LoginResponse buildLoginResponse(User user) {
        String token = tokenService.create(user.getId());
        return new LoginResponse(token, user.getId(), user.getUsername(), user.getDailyTarget());
    }
}
