package com.aizistral.enigmaticlegacy.api.generic;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.Target;

import static java.lang.annotation.RetentionPolicy.RUNTIME;

/**
 * 标注接收 OmniconfigWrapper 的静态配置回调方法。
 */
@Retention(RUNTIME)
@Target(value = ElementType.METHOD)
public @interface SubscribeConfig {
    boolean defaultReceiveClient = false;

    /**
     * 是否同时接收客户端侧配置文件包装器。
     */
    boolean receiveClient() default defaultReceiveClient;
}
