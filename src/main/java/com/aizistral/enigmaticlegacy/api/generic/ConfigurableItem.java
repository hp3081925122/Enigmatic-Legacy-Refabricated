package com.aizistral.enigmaticlegacy.api.generic;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.Target;

import static java.lang.annotation.RetentionPolicy.RUNTIME;

/**
 * 标注静态物品/附魔字段以自动生成无障碍开关配置项。
 */
@Retention(RUNTIME)
@Target(value = ElementType.FIELD)
public @interface ConfigurableItem {
    /**
     * 配置注释中展示的可读名称，留空则不生成独立开关项。
     */
    String value() default "";
}
