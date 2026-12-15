package com.aizistral.enigmaticlegacy.config;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * 外部模组或内部模块向主配置注册回调的钩子列表。
 */
public class OmniconfigHooks {
    static final List<Consumer<Object>> HOOKS = new ArrayList<>();

    public static void addHook(Consumer<Object> hook) {
        HOOKS.add(hook);
    }
}
