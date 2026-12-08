package io.arona74.aronalayers.client.mixin;

import io.arona74.aronalayers.client.SodiumLightAccess;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.world.level.BlockGetter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;

/** Opens up Sodium's light cache for SodiumAoFaceDataMixin: its level and packed light words. */
@Pseudo
@Mixin(targets = "net.caffeinemc.mods.sodium.client.model.light.data.LightDataAccess", remap = false)
public abstract class SodiumLightDataAccessMixin implements SodiumLightAccess {
	@Shadow(remap = false)
	protected BlockAndTintGetter level;

	@Shadow(remap = false)
	public abstract int get(int x, int y, int z);

	@Override
	public BlockGetter aronalayers$level() {
		return this.level;
	}

	@Override
	public int aronalayers$word(int x, int y, int z) {
		return this.get(x, y, z);
	}
}
