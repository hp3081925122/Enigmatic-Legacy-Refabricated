package com.aizistral.enigmaticlegacy.objects;

import net.minecraft.world.phys.Vec3;

import java.util.Optional;

/**
 * 末地锚点检索结果记录。
 */
public record AnchorSearchResult(Optional<Vec3> location, boolean found, boolean spentCharge) {
}
