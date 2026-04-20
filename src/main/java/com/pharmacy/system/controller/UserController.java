package com.pharmacy.system.controller;

import cn.hutool.crypto.digest.DigestUtil;
import cn.hutool.core.util.EscapeUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.pharmacy.system.annotation.RequireRole;
import com.pharmacy.system.common.JwtUtil;
import com.pharmacy.system.common.Result;
import com.pharmacy.system.entity.User;
import com.pharmacy.system.mapper.UserMapper;
import lombok.Data;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/user")
public class UserController {
    
    @Autowired
    private UserMapper userMapper;
    
    @Autowired
    private JwtUtil jwtUtil;
    
    /**
     * 用户注册
     */
    @PostMapping("/register")
    public Result<String> register(@RequestBody RegisterRequest request) {
        // 验证用户名和密码不能为空
        if (request.getUsername() == null || request.getUsername().trim().isEmpty()) {
            return Result.error(400, "用户名不能为空");
        }
        if (request.getPassword() == null || request.getPassword().trim().isEmpty()) {
            return Result.error(400, "密码不能为空");
        }

        // 检查用户名是否存在
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("username", request.getUsername());
        User existUser = userMapper.selectOne(queryWrapper);
        if (existUser != null) {
            return Result.error("用户名已存在");
        }

        // 创建新用户
        User user = new User();
        user.setUsername(EscapeUtil.escapeHtml4(request.getUsername()));
        user.setPassword(DigestUtil.md5Hex(request.getPassword())); // MD5加密
        user.setNickname(request.getNickname());
        user.setPhone(request.getPhone());
        user.setRole(1); // 默认顾客角色
        user.setStatus(1);
        user.setPoints(0);

        userMapper.insert(user);

        return Result.success("注册成功");
    }

    /**
     * 用户登录
     */
    @PostMapping("/login")
    public Result<LoginResponse> login(@RequestBody LoginRequest request) {
        // 查询用户
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("username", request.getUsername());
        User user = userMapper.selectOne(queryWrapper);
        
        if (user == null) {
            return Result.error("用户不存在");
        }
        
        // 验证密码
        if (!DigestUtil.md5Hex(request.getPassword()).equals(user.getPassword())) {
            return Result.error("密码错误");
        }
        
        if (user.getStatus() == 0) {
            return Result.error("账号已被禁用");
        }
        
        // 生成Token
        String token = jwtUtil.generateToken(user.getId(), user.getUsername(), user.getRole());
        
        LoginResponse response = new LoginResponse();
        response.setToken(token);
        response.setUserId(user.getId());
        response.setUsername(user.getUsername());
        response.setNickname(user.getNickname());
        response.setRole(user.getRole());
        response.setPoints(user.getPoints());
        
        return Result.success(response);
    }
    
    /**
     * 获取用户信息
     */
    @GetMapping("/info")
    public Result<User> getUserInfo(@RequestHeader("Authorization") String token) {
        Long userId = jwtUtil.getUserIdFromToken(token.replace("Bearer ", ""));
        User user = userMapper.selectById(userId);
        if (user != null) {
            user.setPassword(null); // 不返回密码
        }
        return Result.success(user);
    }
    
    /**
     * 更新用户信息
     */
    @PutMapping("/update")
    public Result<String> updateUser(@RequestHeader("Authorization") String token, @RequestBody User user) {
        Long userId = jwtUtil.getUserIdFromToken(token.replace("Bearer ", ""));
        user.setId(userId);
        user.setPassword(null); // 防止修改密码
        userMapper.updateById(user);
        return Result.success("更新成功");
    }

    /**
     * 管理员获取用户列表
     */
    @RequireRole(3)
    @GetMapping("/list")
    public Result<com.baomidou.mybatisplus.extension.plugins.pagination.Page<User>> list(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String keyword) {
        com.baomidou.mybatisplus.extension.plugins.pagination.Page<User> pageParam =
            new com.baomidou.mybatisplus.extension.plugins.pagination.Page<>(page, size);
        QueryWrapper<User> qw = new QueryWrapper<>();
        if (keyword != null && !keyword.isEmpty()) {
            qw.like("username", keyword).or().like("nickname", keyword);
        }
        qw.orderByDesc("create_time");
        com.baomidou.mybatisplus.extension.plugins.pagination.Page<User> result = userMapper.selectPage(pageParam, qw);
        for (User u : result.getRecords()) {
            u.setPassword(null);
        }
        return Result.success(result);
    }

    @RequireRole(3)
    @PutMapping("/{id}")
    public Result<String> adminUpdateUser(@PathVariable Long id, @RequestBody AdminUpdateUserRequest request) {
        User user = userMapper.selectById(id);
        if (user == null) {
            return Result.error("用户不存在");
        }
        if (request.getUsername() != null) {
            user.setUsername(request.getUsername());
        }
        if (request.getNickname() != null) {
            user.setNickname(request.getNickname());
        }
        if (request.getPhone() != null) {
            user.setPhone(request.getPhone());
        }
        userMapper.updateById(user);
        return Result.success("更新成功");
    }

    /**
     * 管理员更新用户状态
     */
    @RequireRole(3)
    @PutMapping("/{id}/status")
    public Result<String> updateStatus(@RequestHeader("Authorization") String token,
                                       @PathVariable Long id,
                                       @RequestParam Integer status) {
        Long currentUserId = jwtUtil.getUserIdFromToken(token.replace("Bearer ", ""));
        if (currentUserId.equals(id) && status == 0) {
            return Result.error(400, "不能禁用当前管理员账号");
        }
        User user = userMapper.selectById(id);
        if (user == null) {
            return Result.error("用户不存在");
        }
        user.setStatus(status);
        userMapper.updateById(user);
        return Result.success(status == 1 ? "已启用" : "已禁用");
    }
}

@Data
class AdminUpdateUserRequest {
    private String username;
    private String nickname;
    private String phone;
}

@Data
class RegisterRequest {
    private String username;
    private String password;
    private String nickname;
    private String phone;
}

@Data
class LoginRequest {
    private String username;
    private String password;
}

@Data
class LoginResponse {
    private String token;
    private Long userId;
    private String username;
    private String nickname;
    private Integer role;
    private Integer points;
}
