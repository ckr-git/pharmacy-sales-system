package com.pharmacy.system.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.pharmacy.system.annotation.RequireRole;
import com.pharmacy.system.common.JwtUtil;
import com.pharmacy.system.common.Result;
import com.pharmacy.system.entity.Review;
import com.pharmacy.system.mapper.ReviewMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/review")
public class ReviewController {

    @Autowired
    private ReviewMapper reviewMapper;

    @Autowired
    private JwtUtil jwtUtil;

    @RequireRole(1)
    @PostMapping("/add")
    public Result<String> add(@RequestHeader("Authorization") String token,
                              @RequestBody Review review) {
        Long userId = jwtUtil.getUserIdFromToken(token.replace("Bearer ", ""));
        if (review.getRating() == null || review.getRating() < 1 || review.getRating() > 5) {
            return Result.error(400, "评分必须在1-5之间");
        }
        review.setUserId(userId);
        review.setStatus(1);
        reviewMapper.insert(review);
        return Result.success("评价成功");
    }

    @GetMapping("/medicine/{medicineId}")
    public Result<List<Review>> byMedicine(@PathVariable Long medicineId) {
        QueryWrapper<Review> qw = new QueryWrapper<>();
        qw.eq("medicine_id", medicineId).eq("status", 1).orderByDesc("create_time");
        return Result.success(reviewMapper.selectList(qw));
    }

    @RequireRole(3)
    @GetMapping("/list")
    public Result<Page<Review>> list(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Integer status) {
        Page<Review> pageParam = new Page<>(page, size);
        QueryWrapper<Review> qw = new QueryWrapper<>();
        if (status != null) qw.eq("status", status);
        qw.orderByDesc("create_time");
        return Result.success(reviewMapper.selectPage(pageParam, qw));
    }

    @RequireRole(3)
    @PutMapping("/{id}/approve")
    public Result<String> approve(@PathVariable Long id, @RequestParam Integer status) {
        Review review = reviewMapper.selectById(id);
        if (review == null) return Result.error(404, "评价不存在");
        review.setStatus(status);
        reviewMapper.updateById(review);
        return Result.success(status == 1 ? "已通过" : "已拒绝");
    }
}
