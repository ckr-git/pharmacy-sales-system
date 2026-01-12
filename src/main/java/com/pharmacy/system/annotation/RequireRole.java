package com.pharmacy.system.annotation;

import java.lang.annotation.*;

/**
 * 权限校验注解
 * role: 1-顾客, 2-员工, 3-管理员
 * 数值越大权限越高，高权限包含低权限
 */
@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface RequireRole {
    /**
     * 最低角色要求
     * 1-顾客(登录即可), 2-员工, 3-管理员
     */
    int value() default 1;

    /**
     * 是否需要验证资源归属(如订单归属用户)
     */
    boolean checkOwner() default false;
}
