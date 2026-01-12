package com.pharmacy.system.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("points_record")
public class PointsRecord {
    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;
    private Integer type;  // 1-获得 2-消费
    private Integer points;
    private Integer balance;
    private Integer source; // 1-购物获得 2-积分抵扣
    private Long orderId;
    private String remark;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
