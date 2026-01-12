package com.pharmacy.system.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("inventory")
public class Inventory {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long medicineId;

    private Long storeId;

    private Integer quantity;

    private Integer alertQuantity;

    private String batchNumber;

    private LocalDate productionDate;

    private LocalDate expiryDate;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableField(exist = false)
    private Medicine medicine;

    @TableField(exist = false)
    private Store store;
}
