package com.pharmacy.system.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.pharmacy.system.annotation.RequireRole;
import com.pharmacy.system.common.Result;
import com.pharmacy.system.entity.Store;
import com.pharmacy.system.mapper.StoreMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/store")
public class StoreController {

    @Autowired
    private StoreMapper storeMapper;

    @GetMapping("/list")
    public Result<Page<Store>> list(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        Page<Store> pageParam = new Page<>(page, size);
        return Result.success(storeMapper.selectPage(pageParam, null));
    }

    @GetMapping("/all")
    public Result<List<Store>> all() {
        QueryWrapper<Store> qw = new QueryWrapper<>();
        qw.eq("status", 1);
        return Result.success(storeMapper.selectList(qw));
    }

    @GetMapping("/{id}")
    public Result<Store> detail(@PathVariable Long id) {
        return Result.success(storeMapper.selectById(id));
    }

    @RequireRole(3)
    @PostMapping
    public Result<String> add(@RequestBody Store store) {
        if (store.getName() == null || store.getName().trim().isEmpty()) {
            return Result.error(400, "门店名称不能为空");
        }
        store.setStatus(1);
        storeMapper.insert(store);
        return Result.success("添加成功");
    }

    @RequireRole(3)
    @PutMapping("/{id}")
    public Result<String> update(@PathVariable Long id, @RequestBody Store store) {
        Store exist = storeMapper.selectById(id);
        if (exist == null) {
            return Result.error(404, "门店不存在");
        }
        store.setId(id);
        storeMapper.updateById(store);
        return Result.success("更新成功");
    }

    @RequireRole(3)
    @DeleteMapping("/{id}")
    public Result<String> delete(@PathVariable Long id) {
        Store exist = storeMapper.selectById(id);
        if (exist == null) {
            return Result.error(404, "门店不存在");
        }
        storeMapper.deleteById(id);
        return Result.success("删除成功");
    }
}
