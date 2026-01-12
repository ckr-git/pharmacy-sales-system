package com.pharmacy.system.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.pharmacy.system.annotation.RequireRole;
import com.pharmacy.system.common.Result;
import com.pharmacy.system.entity.Medicine;
import com.pharmacy.system.mapper.MedicineMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/medicine")
public class MedicineController {

    @Autowired
    private MedicineMapper medicineMapper;

    /**
     * 分页查询药品列表
     */
    @GetMapping("/list")
    public Result<Page<Medicine>> list(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long categoryId) {

        Page<Medicine> pageParam = new Page<>(page, size);
        QueryWrapper<Medicine> queryWrapper = new QueryWrapper<>();

        if (keyword != null && !keyword.isEmpty()) {
            queryWrapper.like("name", keyword);
        }
        if (categoryId != null) {
            queryWrapper.eq("category_id", categoryId);
        }
        queryWrapper.eq("status", 1);
        queryWrapper.orderByDesc("create_time");

        Page<Medicine> result = medicineMapper.selectPage(pageParam, queryWrapper);
        return Result.success(result);
    }

    /**
     * 获取药品详情
     */
    @GetMapping("/{id}")
    public Result<Medicine> detail(@PathVariable Long id) {
        Medicine medicine = medicineMapper.selectById(id);
        if (medicine == null) {
            return Result.error("药品不存在");
        }
        return Result.success(medicine);
    }

    /**
     * 搜索药品
     */
    @GetMapping("/search")
    public Result<List<Medicine>> search(@RequestParam String q) {
        QueryWrapper<Medicine> queryWrapper = new QueryWrapper<>();
        queryWrapper.like("name", q).eq("status", 1);
        List<Medicine> list = medicineMapper.selectList(queryWrapper);
        return Result.success(list);
    }

    /**
     * 添加药品（管理员）
     */
    @RequireRole(3)
    @PostMapping
    public Result<String> add(@RequestBody Medicine medicine) {
        if (medicine.getName() == null || medicine.getName().trim().isEmpty()) {
            return Result.error(400, "药品名称不能为空");
        }
        if (medicine.getPrice() == null || medicine.getPrice().doubleValue() < 0) {
            return Result.error(400, "价格不能为负数");
        }
        medicine.setStatus(1);
        medicineMapper.insert(medicine);
        return Result.success("添加成功");
    }

    /**
     * 更新药品（管理员）
     */
    @RequireRole(3)
    @PutMapping("/{id}")
    public Result<String> update(@PathVariable Long id, @RequestBody Medicine medicine) {
        Medicine exist = medicineMapper.selectById(id);
        if (exist == null) {
            return Result.error(404, "药品不存在");
        }
        if (medicine.getPrice() != null && medicine.getPrice().doubleValue() < 0) {
            return Result.error(400, "价格不能为负数");
        }
        medicine.setId(id);
        medicineMapper.updateById(medicine);
        return Result.success("更新成功");
    }

    /**
     * 删除药品（管理员）
     */
    @RequireRole(3)
    @DeleteMapping("/{id}")
    public Result<String> delete(@PathVariable Long id) {
        Medicine exist = medicineMapper.selectById(id);
        if (exist == null) {
            return Result.error(404, "药品不存在");
        }
        medicineMapper.deleteById(id);
        return Result.success("删除成功");
    }
}
