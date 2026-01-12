package com.pharmacy.system.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.pharmacy.system.annotation.RequireRole;
import com.pharmacy.system.common.JwtUtil;
import com.pharmacy.system.common.Result;
import com.pharmacy.system.entity.Address;
import com.pharmacy.system.mapper.AddressMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/address")
@RequireRole(1)
public class AddressController {

    @Autowired
    private AddressMapper addressMapper;

    @Autowired
    private JwtUtil jwtUtil;

    @GetMapping("/list")
    public Result<List<Address>> list(@RequestHeader("Authorization") String token) {
        Long userId = jwtUtil.getUserIdFromToken(token.replace("Bearer ", ""));
        QueryWrapper<Address> qw = new QueryWrapper<>();
        qw.eq("user_id", userId).orderByDesc("is_default", "create_time");
        return Result.success(addressMapper.selectList(qw));
    }

    @PostMapping
    public Result<String> add(@RequestHeader("Authorization") String token,
                              @RequestBody Address address) {
        Long userId = jwtUtil.getUserIdFromToken(token.replace("Bearer ", ""));

        if (address.getReceiverName() == null || address.getReceiverName().trim().isEmpty()) {
            return Result.error(400, "收货人姓名不能为空");
        }
        if (address.getReceiverPhone() == null || address.getReceiverPhone().trim().isEmpty()) {
            return Result.error(400, "收货人电话不能为空");
        }

        address.setUserId(userId);
        if (address.getIsDefault() == null) {
            address.setIsDefault(0);
        }

        // 如果设为默认，取消其他默认地址
        if (address.getIsDefault() == 1) {
            clearDefaultAddress(userId);
        }

        addressMapper.insert(address);
        return Result.success("添加成功");
    }

    @PutMapping("/{id}")
    public Result<String> update(@RequestHeader("Authorization") String token,
                                 @PathVariable Long id,
                                 @RequestBody Address address) {
        Long userId = jwtUtil.getUserIdFromToken(token.replace("Bearer ", ""));
        Address exist = addressMapper.selectById(id);

        if (exist == null || !exist.getUserId().equals(userId)) {
            return Result.error(403, "无权操作此地址");
        }

        address.setId(id);
        address.setUserId(userId);
        addressMapper.updateById(address);
        return Result.success("更新成功");
    }

    @DeleteMapping("/{id}")
    public Result<String> delete(@RequestHeader("Authorization") String token,
                                 @PathVariable Long id) {
        Long userId = jwtUtil.getUserIdFromToken(token.replace("Bearer ", ""));
        Address exist = addressMapper.selectById(id);

        if (exist == null || !exist.getUserId().equals(userId)) {
            return Result.error(403, "无权操作此地址");
        }

        addressMapper.deleteById(id);
        return Result.success("删除成功");
    }

    @PutMapping("/{id}/default")
    public Result<String> setDefault(@RequestHeader("Authorization") String token,
                                     @PathVariable Long id) {
        Long userId = jwtUtil.getUserIdFromToken(token.replace("Bearer ", ""));
        Address exist = addressMapper.selectById(id);

        if (exist == null || !exist.getUserId().equals(userId)) {
            return Result.error(403, "无权操作此地址");
        }

        clearDefaultAddress(userId);
        exist.setIsDefault(1);
        addressMapper.updateById(exist);
        return Result.success("设置成功");
    }

    private void clearDefaultAddress(Long userId) {
        QueryWrapper<Address> qw = new QueryWrapper<>();
        qw.eq("user_id", userId).eq("is_default", 1);
        List<Address> defaults = addressMapper.selectList(qw);
        for (Address addr : defaults) {
            addr.setIsDefault(0);
            addressMapper.updateById(addr);
        }
    }
}
