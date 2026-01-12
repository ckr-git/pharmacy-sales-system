package com.pharmacy.system.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.pharmacy.system.annotation.RequireRole;
import com.pharmacy.system.common.JwtUtil;
import com.pharmacy.system.common.Result;
import com.pharmacy.system.entity.Favorite;
import com.pharmacy.system.entity.Medicine;
import com.pharmacy.system.mapper.FavoriteMapper;
import com.pharmacy.system.mapper.MedicineMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/favorite")
@RequireRole(1)
public class FavoriteController {

    @Autowired
    private FavoriteMapper favoriteMapper;

    @Autowired
    private MedicineMapper medicineMapper;

    @Autowired
    private JwtUtil jwtUtil;

    @GetMapping("/list")
    public Result<List<Favorite>> list(@RequestHeader("Authorization") String token) {
        Long userId = jwtUtil.getUserIdFromToken(token.replace("Bearer ", ""));
        QueryWrapper<Favorite> qw = new QueryWrapper<>();
        qw.eq("user_id", userId).orderByDesc("create_time");
        List<Favorite> list = favoriteMapper.selectList(qw);
        for (Favorite fav : list) {
            Medicine med = medicineMapper.selectById(fav.getMedicineId());
            fav.setMedicine(med);
        }
        return Result.success(list);
    }

    @PostMapping("/add")
    public Result<String> add(@RequestHeader("Authorization") String token,
                              @RequestParam Long medicineId) {
        Long userId = jwtUtil.getUserIdFromToken(token.replace("Bearer ", ""));

        QueryWrapper<Favorite> qw = new QueryWrapper<>();
        qw.eq("user_id", userId).eq("medicine_id", medicineId);
        if (favoriteMapper.selectOne(qw) != null) {
            return Result.error("已收藏该药品");
        }

        Favorite fav = new Favorite();
        fav.setUserId(userId);
        fav.setMedicineId(medicineId);
        favoriteMapper.insert(fav);
        return Result.success("收藏成功");
    }

    @DeleteMapping("/{id}")
    public Result<String> delete(@RequestHeader("Authorization") String token,
                                 @PathVariable Long id) {
        Long userId = jwtUtil.getUserIdFromToken(token.replace("Bearer ", ""));
        Favorite fav = favoriteMapper.selectById(id);
        if (fav == null || !fav.getUserId().equals(userId)) {
            return Result.error(403, "无权操作");
        }
        favoriteMapper.deleteById(id);
        return Result.success("取消收藏成功");
    }

    @GetMapping("/check")
    public Result<Boolean> check(@RequestHeader("Authorization") String token,
                                 @RequestParam Long medicineId) {
        Long userId = jwtUtil.getUserIdFromToken(token.replace("Bearer ", ""));
        QueryWrapper<Favorite> qw = new QueryWrapper<>();
        qw.eq("user_id", userId).eq("medicine_id", medicineId);
        return Result.success(favoriteMapper.selectOne(qw) != null);
    }
}
