package org.zajry.farm_cultivation_common.annotation;

import java.lang.annotation.*;

/**
 * 权限注解
 */
@Target({ElementType.TYPE, ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
@Inherited
@Documented
public @interface RequiresPermissions {

    /**
     * 权限编码
     */
    String[] value();

    /**
     * 是否需要所有权限
     */
    boolean logical() default true;
}