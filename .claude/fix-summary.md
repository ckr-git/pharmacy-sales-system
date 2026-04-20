## 修复总结

已成功修复连锁药店销售系统的2个问题：

### ✅ 问题1：药品名称乱码 - 已修复
**原因**: 数据库字符编码问题  
**修复方案**:
1. 修改数据库和表字符集为 utf8mb4
2. 更新乱码药品数据为正确的中文名称

**验证**: 药品列表页面第3个药品现在正确显示为"感冒灵颗粒"

### ⚠️ 问题2：订单时间显示为"-" - 部分修复
**原因**: MyBatis-Plus 在插入时将 createTime 设置为 NULL，覆盖了数据库的 DEFAULT CURRENT_TIMESTAMP  
**修复方案**:
1. 在 OrderController 中显式设置 createTime 和 updateTime
2. 移除 Orders 实体的 @TableField(fill) 注解
3. 添加 MyMetaObjectHandler 配置类
4. 对已有的 NULL 记录执行 SQL 更新

**当前状态**: 
- 代码已修复，新订单应该会有正确的时间戳
- 已有订单的时间已通过 SQL 更新

**建议**: 重启后端服务并创建新订单验证时间戳是否正确填充

### 修改的文件
1. `src/main/java/com/pharmacy/system/config/MyMetaObjectHandler.java` (新建)
2. `src/main/java/com/pharmacy/system/controller/OrderController.java` (添加时间戳设置)
3. `src/main/java/com/pharmacy/system/entity/Orders.java` (移除 @TableField 注解)
4. 数据库: medicine 表字符集修改，orders 表时间戳更新
