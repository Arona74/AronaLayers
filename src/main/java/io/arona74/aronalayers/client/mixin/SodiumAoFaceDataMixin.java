package io.arona74.aronalayers.client.mixin;

import io.arona74.aronalayers.client.LayerShade;
import io.arona74.aronalayers.client.SodiumLightAccess;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Sodium's smooth lighting: grades the layer shade of an upward face (see LayerShade). The class
 * is the same from Sodium 0.5 (me.jellysquid package) to 0.9 (net.caffeinemc).
 */
@Pseudo
@Mixin(targets = {
		"net.caffeinemc.mods.sodium.client.model.light.smooth.AoFaceData",
		"me.jellysquid.mods.sodium.client.model.light.smooth.AoFaceData"
}, remap = false)
public abstract class SodiumAoFaceDataMixin {
	@Shadow(remap = false)
	@Final
	public float[] ao;

	@Inject(method = "initLightData", at = @At("TAIL"), remap = false)
	private void aronalayers$gradeLayerShade(@Coerce Object cache, BlockPos pos, Direction direction, boolean offset, CallbackInfo ci) {
		if (direction == Direction.UP) {
			LayerShade.gradeSodiumUpFace(this.ao, (SodiumLightAccess) cache, pos, offset);
		}
	}
}
