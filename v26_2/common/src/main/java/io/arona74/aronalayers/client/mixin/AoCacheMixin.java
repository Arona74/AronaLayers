package io.arona74.aronalayers.client.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import io.arona74.aronalayers.client.LayerShade;
import io.arona74.aronalayers.client.LayerShadeContext;
import net.minecraft.core.BlockPos;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Grades the shade of each ambient occlusion sample of the upward face AoFaceMixin marked. The
 * cache keeps the vanilla value per position; the graded one depends on the face, so it is
 * applied on the way out.
 */
@Mixin(targets = "net.minecraft.client.renderer.block.BlockModelLighter$Cache")
public abstract class AoCacheMixin {

	@ModifyReturnValue(method = "getShadeBrightness", at = @At("RETURN"))
	private float aronalayers$gradeShade(float shade, BlockState state, BlockAndTintGetter level, BlockPos pos) {
		LayerShadeContext context = LayerShadeContext.get();
		if (!context.active) return shade;
		return LayerShade.shade(state, pos, shade, context.faceTop, context.layerFace);
	}
}
