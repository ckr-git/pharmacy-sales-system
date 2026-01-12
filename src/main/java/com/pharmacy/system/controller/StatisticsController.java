package com.pharmacy.system.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.pharmacy.system.annotation.RequireRole;
import com.pharmacy.system.common.Result;
import com.pharmacy.system.entity.Orders;
import com.pharmacy.system.mapper.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/statistics")
@RequireRole(3)
public class StatisticsController {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private MedicineMapper medicineMapper;

    @Autowired
    private OrdersMapper ordersMapper;

    /**
     * 获取统计数据
     */
    @GetMapping("/dashboard")
    public Result<Map<String, Object>> dashboard() {
        Map<String, Object> stats = new HashMap<>();

        stats.put("totalUsers", userMapper.selectCount(null));
        stats.put("totalMedicines", medicineMapper.selectCount(null));
        stats.put("totalOrders", ordersMapper.selectCount(null));

        // 计算总营收（已支付和已完成的订单）
        QueryWrapper<Orders> qw = new QueryWrapper<>();
        qw.in("status", 1, 2, 3); // 已支付、配送中、已完成
        List<Orders> paidOrders = ordersMapper.selectList(qw);
        BigDecimal totalRevenue = paidOrders.stream()
            .map(Orders::getActualAmount)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        stats.put("totalRevenue", totalRevenue);

        return Result.success(stats);
    }
}
