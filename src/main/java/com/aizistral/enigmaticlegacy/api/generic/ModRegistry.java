package com.aizistral.enigmaticlegacy.api.generic;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.Target;

import static java.lang.annotation.RetentionPolicy.RUNTIME;

/**
 * 模组注册类标记注解。
 */
@Retention(RUNTIME)
@Target(value = ElementType.TYPE)
public @interface ModRegistry {
    // 空标记注解
}
