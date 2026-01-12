package com.pharmacy.system.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.pharmacy.system.annotation.RequireRole;
import com.pharmacy.system.common.Result;
import com.pharmacy.system.entity.Inventory;
import com.pharmacy.system.entity.Medicine;
import com.pharmacy.system.mapper.InventoryMapper;
import com.pharmacy.system.mapper.MedicineMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/inventory")
@RequireRole(2)
public class InventoryController {

    @Autowired
    private InventoryMapper inventoryMapper;

    @Autowired
    private MedicineMapper medicineMapper;

    @GetMapping("/list")
    public Result<Page<Inventory>> list(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Long storeId) {
        Page<Inventory> pageParam = new Page<>(page, size);
        QueryWrapper<Inventory> qw = new QueryWrapper<>();
        if (storeId != null) {
            qw.eq("store_id", storeId);
        }
        Page<Inventory> result = inventoryMapper.selectPage(pageParam, qw);
        for (Inventory inv : result.getRecords()) {
            Medicine med = medicineMapper.selectById(inv.getMedicineId());
            inv.setMedicine(med);
        }
        return Result.success(result);
    }

    @PostMapping
    public Result<String> add(@RequestBody Inventory inventory) {
        if (inventory.getQuantity() == null || inventory.getQuantity() < 0) {
            return Result.error(400, "库存数量不能为负数");
        }
        inventoryMapper.insert(inventory);
        return Result.success("添加成功");
    }

    @PutMapping("/{id}")
    public Result<String> update(@PathVariable Long id, @RequestBody Inventory inv) {
        Inventory exist = inventoryMapper.selectById(id);
        if (exist == null) {
            return Result.error(404, "库存记录不存在");
        }
        if (inv.getQuantity() != null && inv.getQuantity() < 0) {
            return Result.error(400, "库存数量不能为负数");
        }
        inv.setId(id);
        inventoryMapper.updateById(inv);
        return Result.success("更新成功");
    }

    @DeleteMapping("/{id}")
    public Result<String> delete(@PathVariable Long id) {
        Inventory exist = inventoryMapper.selectById(id);
        if (exist == null) {
            return Result.error(404, "库存记录不存在");
        }
        inventoryMapper.deleteById(id);
        return Result.success("删除成功");
    }

    @GetMapping("/alert")
    public Result<?> alertList() {
        QueryWrapper<Inventory> qw = new QueryWrapper<>();
        qw.apply("quantity <= alert_quantity");
        return Result.success(inventoryMapper.selectList(qw));
    }
}
