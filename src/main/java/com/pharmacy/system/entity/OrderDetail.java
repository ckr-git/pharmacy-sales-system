package com.pharmacy.system.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;

@Data
@TableName("order_detail")
public class OrderDetail {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long orderId;

    private Long medicineId;

    private String medicineName;

    private String medicineImage;

    private BigDecimal price;

    private Integer quantity;

    private BigDecimal totalPrice;
}
