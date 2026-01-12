package com.pharmacy.system.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.pharmacy.system.annotation.RequireRole;
import com.pharmacy.system.common.JwtUtil;
import com.pharmacy.system.common.Result;
import com.pharmacy.system.entity.*;
import com.pharmacy.system.mapper.*;
import lombok.Data;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Random;

@RestController
@RequestMapping("/order")
public class OrderController {

    @Autowired
    private OrdersMapper ordersMapper;

    @Autowired
    private OrderDetailMapper orderDetailMapper;

    @Autowired
    private CartMapper cartMapper;

    @Autowired
    private MedicineMapper medicineMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private InventoryMapper inventoryMapper;

    @Autowired
    private JwtUtil jwtUtil;

    /**
     * 创建订单
     */
    @RequireRole(1)
    @PostMapping("/create")
    public Result<Orders> create(
            @RequestHeader("Authorization") String token,
            @RequestBody CreateOrderRequest request) {

        Long userId = jwtUtil.getUserIdFromToken(token.replace("Bearer ", ""));

        // 验证订单项不能为空
        if (request.getItems() == null || request.getItems().isEmpty()) {
            return Result.error(400, "订单项不能为空");
        }

        // 验证每个订单项
        for (OrderItemRequest item : request.getItems()) {
            if (item.getQuantity() == null || item.getQuantity() < 1) {
                return Result.error(400, "商品数量必须大于0");
            }
            Medicine medicine = medicineMapper.selectById(item.getMedicineId());
            if (medicine == null) {
                return Result.error(400, "药品ID " + item.getMedicineId() + " 不存在");
            }
            // 检查库存
            QueryWrapper<Inventory> invQuery = new QueryWrapper<>();
            invQuery.eq("medicine_id", item.getMedicineId());
            List<Inventory> inventories = inventoryMapper.selectList(invQuery);
            int totalStock = inventories.stream().mapToInt(Inventory::getQuantity).sum();
            if (totalStock < item.getQuantity()) {
                return Result.error(400, "药品「" + medicine.getName() + "」库存不足，当前库存: " + totalStock);
            }
        }

        // 生成订单号
        String orderNo = generateOrderNo();

        // 计算总金额
        BigDecimal totalAmount = BigDecimal.ZERO;
        for (OrderItemRequest item : request.getItems()) {
            Medicine medicine = medicineMapper.selectById(item.getMedicineId());
            totalAmount = totalAmount.add(
                medicine.getPrice().multiply(new BigDecimal(item.getQuantity()))
            );
        }

        // 创建订单
        Orders order = new Orders();
        order.setOrderNo(orderNo);
        order.setUserId(userId);
        order.setTotalAmount(totalAmount);
        order.setDiscountAmount(BigDecimal.ZERO);
        order.setPointsDeduction(BigDecimal.ZERO);
        order.setActualAmount(totalAmount);
        order.setStatus(0); // 待支付
        order.setReceiverName(request.getReceiverName());
        order.setReceiverPhone(request.getReceiverPhone());
        order.setReceiverAddress(request.getReceiverAddress());
        order.setRemark(request.getRemark());

        ordersMapper.insert(order);

        // 创建订单明细并扣减库存
        for (OrderItemRequest item : request.getItems()) {
            Medicine medicine = medicineMapper.selectById(item.getMedicineId());
            if (medicine != null) {
                OrderDetail detail = new OrderDetail();
                detail.setOrderId(order.getId());
                detail.setMedicineId(medicine.getId());
                detail.setMedicineName(medicine.getName());
                detail.setMedicineImage(medicine.getImage());
                detail.setPrice(medicine.getPrice());
                detail.setQuantity(item.getQuantity());
                detail.setTotalPrice(
                    medicine.getPrice().multiply(new BigDecimal(item.getQuantity()))
                );
                orderDetailMapper.insert(detail);

                // 扣减库存
                QueryWrapper<Inventory> invQuery = new QueryWrapper<>();
                invQuery.eq("medicine_id", item.getMedicineId()).orderByDesc("quantity");
                List<Inventory> invList = inventoryMapper.selectList(invQuery);
                if (!invList.isEmpty()) {
                    Inventory inventory = invList.get(0);
                    inventory.setQuantity(inventory.getQuantity() - item.getQuantity());
                    inventoryMapper.updateById(inventory);
                }
            }
        }

        return Result.success(order);
    }

    /**
     * 支付订单
     */
    @RequireRole(1)
    @PostMapping("/pay")
    public Result<String> pay(@RequestHeader("Authorization") String token,
                              @RequestBody PayRequest request) {
        Long userId = jwtUtil.getUserIdFromToken(token.replace("Bearer ", ""));
        Orders order = ordersMapper.selectById(request.getOrderId());
        if (order == null) {
            return Result.error("订单不存在");
        }
        // 校验订单归属
        if (!order.getUserId().equals(userId)) {
            return Result.error(403, "无权操作此订单");
        }
        if (order.getStatus() != 0) {
            return Result.error("订单状态不正确");
        }

        order.setStatus(1); // 已支付
        order.setPaymentMethod(request.getPaymentMethod());
        order.setPaymentTime(LocalDateTime.now());

        // 计算积分
        int pointsEarned = order.getActualAmount().intValue();
        order.setPointsEarned(pointsEarned);

        ordersMapper.updateById(order);

        // 更新用户积分
        User user = userMapper.selectById(order.getUserId());
        if (user != null) {
            user.setPoints(user.getPoints() + pointsEarned);
            userMapper.updateById(user);
        }

        return Result.success("支付成功");
    }

    /**
     * 获取订单列表
     */
    @RequireRole(1)
    @GetMapping("/list")
    public Result<Page<Orders>> list(
            @RequestHeader("Authorization") String token,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Integer status) {

        Long userId = jwtUtil.getUserIdFromToken(token.replace("Bearer ", ""));

        Page<Orders> pageParam = new Page<>(page, size);
        QueryWrapper<Orders> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId);
        if (status != null) {
            queryWrapper.eq("status", status);
        }
        queryWrapper.orderByDesc("create_time");

        return Result.success(ordersMapper.selectPage(pageParam, queryWrapper));
    }

    /**
     * 管理员获取所有订单列表
     */
    @RequireRole(2)
    @GetMapping("/listAll")
    public Result<Page<Orders>> listAll(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String orderNo) {

        Page<Orders> pageParam = new Page<>(page, size);
        QueryWrapper<Orders> queryWrapper = new QueryWrapper<>();
        if (status != null) {
            queryWrapper.eq("status", status);
        }
        if (orderNo != null && !orderNo.isEmpty()) {
            queryWrapper.like("order_no", orderNo);
        }
        queryWrapper.orderByDesc("create_time");

        return Result.success(ordersMapper.selectPage(pageParam, queryWrapper));
    }

    /**
     * 管理员发货
     */
    @RequireRole(2)
    @PutMapping("/{id}/ship")
    public Result<String> ship(@PathVariable Long id) {
        Orders order = ordersMapper.selectById(id);
        if (order == null) {
            return Result.error("订单不存在");
        }
        if (order.getStatus() != 1) {
            return Result.error("只能对已支付订单发货");
        }
        order.setStatus(2); // 配送中
        ordersMapper.updateById(order);
        return Result.success("发货成功");
    }

    /**
     * 获取订单详情
     */
    @RequireRole(1)
    @GetMapping("/{id}")
    public Result<Orders> detail(@RequestHeader("Authorization") String token,
                                 @PathVariable Long id) {
        Long userId = jwtUtil.getUserIdFromToken(token.replace("Bearer ", ""));
        Integer role = jwtUtil.parseToken(token.replace("Bearer ", "")).get("role", Integer.class);
        Orders order = ordersMapper.selectById(id);
        if (order == null) {
            return Result.error("订单不存在");
        }
        // 非管理员只能查看自己的订单
        if (role < 2 && !order.getUserId().equals(userId)) {
            return Result.error(403, "无权查看此订单");
        }
        return Result.success(order);
    }

    /**
     * 获取订单明细
     */
    @RequireRole(1)
    @GetMapping("/{id}/details")
    public Result<List<OrderDetail>> getOrderDetails(
            @RequestHeader("Authorization") String token,
            @PathVariable Long id) {
        Long userId = jwtUtil.getUserIdFromToken(token.replace("Bearer ", ""));
        Integer role = jwtUtil.parseToken(token.replace("Bearer ", "")).get("role", Integer.class);
        Orders order = ordersMapper.selectById(id);
        if (order == null) {
            return Result.error("订单不存在");
        }
        // 非管理员只能查看自己的订单明细
        if (role < 2 && !order.getUserId().equals(userId)) {
            return Result.error(403, "无权查看此订单明细");
        }
        QueryWrapper<OrderDetail> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("order_id", id);
        return Result.success(orderDetailMapper.selectList(queryWrapper));
    }

    /**
     * 确认收货
     */
    @RequireRole(1)
    @PutMapping("/{id}/confirm")
    public Result<String> confirm(@RequestHeader("Authorization") String token,
                                  @PathVariable Long id) {
        Long userId = jwtUtil.getUserIdFromToken(token.replace("Bearer ", ""));
        Orders order = ordersMapper.selectById(id);
        if (order == null) {
            return Result.error("订单不存在");
        }
        if (!order.getUserId().equals(userId)) {
            return Result.error(403, "无权操作此订单");
        }
        if (order.getStatus() != 2) {
            return Result.error("只能确认配送中的订单");
        }
        order.setStatus(3);
        ordersMapper.updateById(order);
        return Result.success("确认收货成功");
    }

    /**
     * 取消订单
     */
    @RequireRole(1)
    @PutMapping("/{id}/cancel")
    public Result<String> cancel(@RequestHeader("Authorization") String token,
                                 @PathVariable Long id) {
        Long userId = jwtUtil.getUserIdFromToken(token.replace("Bearer ", ""));
        Orders order = ordersMapper.selectById(id);
        if (order == null) {
            return Result.error("订单不存在");
        }
        if (!order.getUserId().equals(userId)) {
            return Result.error(403, "无权操作此订单");
        }
        if (order.getStatus() != 0) {
            return Result.error("只能取消待支付订单");
        }

        // 恢复库存
        QueryWrapper<OrderDetail> detailQuery = new QueryWrapper<>();
        detailQuery.eq("order_id", id);
        List<OrderDetail> details = orderDetailMapper.selectList(detailQuery);
        for (OrderDetail detail : details) {
            QueryWrapper<Inventory> invQuery = new QueryWrapper<>();
            invQuery.eq("medicine_id", detail.getMedicineId()).orderByDesc("quantity");
            List<Inventory> invList = inventoryMapper.selectList(invQuery);
            if (!invList.isEmpty()) {
                Inventory inventory = invList.get(0);
                inventory.setQuantity(inventory.getQuantity() + detail.getQuantity());
                inventoryMapper.updateById(inventory);
            }
        }

        order.setStatus(4);
        ordersMapper.updateById(order);
        return Result.success("取消成功");
    }

    private String generateOrderNo() {
        String timestamp = LocalDateTime.now()
            .format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        int random = new Random().nextInt(9000) + 1000;
        return "ORD" + timestamp + random;
    }
}

@Data
class CreateOrderRequest {
    private List<OrderItemRequest> items;
    private String receiverName;
    private String receiverPhone;
    private String receiverAddress;
    private String remark;
}

@Data
class OrderItemRequest {
    private Long medicineId;
    private Integer quantity;
}

@Data
class PayRequest {
    private Long orderId;
    private Integer paymentMethod;
}
