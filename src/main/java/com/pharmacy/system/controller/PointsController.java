package com.pharmacy.system.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.pharmacy.system.annotation.RequireRole;
import com.pharmacy.system.common.JwtUtil;
import com.pharmacy.system.common.Result;
import com.pharmacy.system.entity.PointsRecord;
import com.pharmacy.system.mapper.PointsRecordMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/points")
@RequireRole(1)
public class PointsController {

    @Autowired
    private PointsRecordMapper pointsRecordMapper;

    @Autowired
    private JwtUtil jwtUtil;

    @GetMapping("/records")
    public Result<Page<PointsRecord>> records(
            @RequestHeader("Authorization") String token,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        Long userId = jwtUtil.getUserIdFromToken(token.replace("Bearer ", ""));
        Page<PointsRecord> pageParam = new Page<>(page, size);
        QueryWrapper<PointsRecord> qw = new QueryWrapper<>();
        qw.eq("user_id", userId).orderByDesc("create_time");
        return Result.success(pointsRecordMapper.selectPage(pageParam, qw));
    }
}
