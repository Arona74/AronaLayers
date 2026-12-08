package io.arona74.aronalayers.client;

import net.minecraft.world.level.BlockGetter;

/**
 * Sodium's LightDataAccess, opened up by a per-version mixin: the level it reads and its packed
 * per-block light words (see LayerShade.gradeSodiumUpFace).
 */
public interface SodiumLightAccess {
	BlockGetter aronalayers$level();

	int aronalayers$word(int x, int y, int z);
}
