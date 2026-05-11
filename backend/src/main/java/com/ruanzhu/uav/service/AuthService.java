package com.ruanzhu.uav.service;

import com.ruanzhu.uav.dto.LoginResponse;
import com.ruanzhu.uav.dto.UserInfo;
import com.ruanzhu.uav.entity.User;
import com.ruanzhu.uav.mapper.UserMapper;
import com.ruanzhu.uav.security.JwtService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {
    private final UserMapper userMapper;
    private final JwtService jwtService;
    private final PasswordEncoder passwordEncoder;

    public AuthService(UserMapper userMapper, JwtService jwtService, PasswordEncoder passwordEncoder) {
        this.userMapper = userMapper;
        this.jwtService = jwtService;
        this.passwordEncoder = passwordEncoder;
    }

    public LoginResponse login(String username, String password) {
        User user = userMapper.findByUsername(username);
        if (user == null || !passwordEncoder.matches(password, user.getPassword())) {
            throw new IllegalArgumentException("用户名或密码错误");
        }
        return new LoginResponse(jwtService.generateToken(user.getUsername()), toUserInfo(user));
    }

    public UserInfo currentUser(String username) {
        User user = userMapper.findByUsername(username);
        if (user == null) {
            throw new IllegalArgumentException("用户不存在");
        }
        return toUserInfo(user);
    }

    private UserInfo toUserInfo(User user) {
        return new UserInfo(user.getId(), user.getUsername(), user.getRole(), user.getCreatedAt());
    }
}
