package cn.edu.lntu.childsys.common;

import java.lang.annotation.*;

/**
 * 需要角色注解
 * 标注在Controller方法或类上，表示需要指定角色才能访问
 */
@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface RequireRole {
    String[] value() default {};
}
