package com.pharmacy.system.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.pharmacy.system.annotation.RequireRole;
import com.pharmacy.system.common.Result;
import com.pharmacy.system.entity.MedicineCategory;
import com.pharmacy.system.mapper.MedicineCategoryMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/category")
public class CategoryController {

    @Autowired
    private MedicineCategoryMapper categoryMapper;

    @GetMapping("/list")
    public Result<List<MedicineCategory>> list() {
        QueryWrapper<MedicineCategory> qw = new QueryWrapper<>();
        qw.orderByAsc("sort_order");
        return Result.success(categoryMapper.selectList(qw));
    }

    @GetMapping("/tree")
    public Result<List<MedicineCategory>> tree() {
        QueryWrapper<MedicineCategory> qw = new QueryWrapper<>();
        qw.eq("parent_id", 0).orderByAsc("sort_order");
        return Result.success(categoryMapper.selectList(qw));
    }

    @RequireRole(3)
    @PostMapping
    public Result<String> add(@RequestBody MedicineCategory cat) {
        if (cat.getName() == null || cat.getName().trim().isEmpty()) {
            return Result.error(400, "分类名称不能为空");
        }
        categoryMapper.insert(cat);
        return Result.success("添加成功");
    }

    @RequireRole(3)
    @PutMapping("/{id}")
    public Result<String> update(@PathVariable Long id,
                                 @RequestBody MedicineCategory cat) {
        cat.setId(id);
        categoryMapper.updateById(cat);
        return Result.success("更新成功");
    }

    @RequireRole(3)
    @DeleteMapping("/{id}")
    public Result<String> delete(@PathVariable Long id) {
        categoryMapper.deleteById(id);
        return Result.success("删除成功");
    }
}
