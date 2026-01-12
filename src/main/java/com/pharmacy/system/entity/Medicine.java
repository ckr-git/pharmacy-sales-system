package com.pharmacy.system.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("medicine")
public class Medicine {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private String name;
    
    private String code;
    
    private Long categoryId;
    
    private String image;
    
    private String specification;
    
    private String unit;
    
    private String manufacturer;
    
    private String approvalNumber;
    
    private BigDecimal price;
    
    private BigDecimal costPrice;
    
    private Integer prescriptionType; // 0-非处方 1-处方药
    
    private String description;

    @TableField("`usage`")
    private String usage;
    
    private Integer status; // 0-下架 1-上架
    
    @TableLogic
    private Integer deleted;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
