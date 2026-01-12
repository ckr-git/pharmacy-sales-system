package com.pharmacy.system.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.pharmacy.system.common.JwtUtil;
import com.pharmacy.system.common.Result;
import com.pharmacy.system.entity.Cart;
import com.pharmacy.system.entity.Medicine;
import com.pharmacy.system.mapper.CartMapper;
import com.pharmacy.system.mapper.MedicineMapper;
import lombok.Data;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/cart")
public class CartController {

    @Autowired
    private CartMapper cartMapper;

    @Autowired
    private MedicineMapper medicineMapper;

    @Autowired
    private JwtUtil jwtUtil;

    /**
     * 获取购物车列表
     */
    @GetMapping("/list")
    public Result<List<Cart>> list(@RequestHeader("Authorization") String token) {
        Long userId = jwtUtil.getUserIdFromToken(token.replace("Bearer ", ""));
        QueryWrapper<Cart> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId);

        List<Cart> cartList = cartMapper.selectList(queryWrapper);
        for (Cart cart : cartList) {
            Medicine medicine = medicineMapper.selectById(cart.getMedicineId());
            cart.setMedicine(medicine);
        }
        return Result.success(cartList);
    }

    /**
     * 添加到购物车
     */
    @PostMapping("/add")
    public Result<String> add(@RequestHeader("Authorization") String token,
                              @RequestBody CartAddRequest request) {
        if (request.getQuantity() == null || request.getQuantity() < 1) {
            return Result.error(400, "数量必须大于0");
        }
        Long userId = jwtUtil.getUserIdFromToken(token.replace("Bearer ", ""));

        QueryWrapper<Cart> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId).eq("medicine_id", request.getMedicineId());
        Cart existCart = cartMapper.selectOne(queryWrapper);

        if (existCart != null) {
            existCart.setQuantity(existCart.getQuantity() + request.getQuantity());
            cartMapper.updateById(existCart);
        } else {
            Cart cart = new Cart();
            cart.setUserId(userId);
            cart.setMedicineId(request.getMedicineId());
            cart.setQuantity(request.getQuantity());
            cartMapper.insert(cart);
        }
        return Result.success("添加成功");
    }

    /**
     * 更新购物车数量
     */
    @PutMapping("/{id}")
    public Result<String> update(@RequestHeader("Authorization") String token,
                                 @PathVariable Long id, @RequestBody Cart cart) {
        if (cart.getQuantity() == null || cart.getQuantity() < 1) {
            return Result.error(400, "数量必须大于0");
        }
        Long userId = jwtUtil.getUserIdFromToken(token.replace("Bearer ", ""));
        Cart existCart = cartMapper.selectById(id);
        if (existCart == null || !existCart.getUserId().equals(userId)) {
            return Result.error(403, "无权操作此购物车项");
        }
        cart.setId(id);
        cart.setUserId(userId);
        cartMapper.updateById(cart);
        return Result.success("更新成功");
    }

    /**
     * 删除购物车商品
     */
    @DeleteMapping("/{id}")
    public Result<String> delete(@RequestHeader("Authorization") String token,
                                 @PathVariable Long id) {
        Long userId = jwtUtil.getUserIdFromToken(token.replace("Bearer ", ""));
        Cart existCart = cartMapper.selectById(id);
        if (existCart == null || !existCart.getUserId().equals(userId)) {
            return Result.error(403, "无权操作此购物车项");
        }
        cartMapper.deleteById(id);
        return Result.success("删除成功");
    }

    /**
     * 清空购物车
     */
    @DeleteMapping("/clear")
    public Result<String> clear(@RequestHeader("Authorization") String token) {
        Long userId = jwtUtil.getUserIdFromToken(token.replace("Bearer ", ""));
        QueryWrapper<Cart> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId);
        cartMapper.delete(queryWrapper);
        return Result.success("清空成功");
    }
}

@Data
class CartAddRequest {
    private Long medicineId;
    private Integer quantity = 1;
}
