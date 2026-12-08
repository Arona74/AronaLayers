package io.arona74.aronalayers.client.mixin;

import com.mojang.blaze3d.vertex.QuadInstance;
import io.arona74.aronalayers.client.LayerShade;
import io.arona74.aronalayers.client.LayerShadeContext;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.BlockModelLighter;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Marks the upward face vanilla's ambient occlusion is computing, for AoCacheMixin to grade the
 * shade of its samples (see LayerShade). Right after prepareQuadShape, {@code faceShape} holds
 * the quad's bounds: its UP entry is the face's height in the block.
 */
@Mixin(BlockModelLighter.class)
public abstract class AoFaceMixin {
	@Shadow
	@Final
	private float[] faceShape;

	@Inject(method = "prepareQuadAmbientOcclusion", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/block/BlockModelLighter;prepareQuadShape(Lnet/minecraft/client/renderer/block/BlockAndTintGetter;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/BlockPos;Lnet/minecraft/client/resources/model/geometry/BakedQuad;Z)V", shift = At.Shift.AFTER))
	private void aronalayers$beginFace(BlockAndTintGetter level, BlockState state, BlockPos pos, BakedQuad quad, QuadInstance instance, CallbackInfo ci) {
		if (quad.direction() != Direction.UP) return;
		LayerShadeContext context = LayerShadeContext.get();
		context.active = true;
		context.faceTop = pos.getY() + this.faceShape[Direction.UP.get3DDataValue()];
		context.layerFace = LayerShade.isPartialFloorLayer(state);
	}

	@Inject(method = "prepareQuadAmbientOcclusion", at = @At("RETURN"))
	private void aronalayers$endFace(BlockAndTintGetter level, BlockState state, BlockPos pos, BakedQuad quad, QuadInstance instance, CallbackInfo ci) {
		LayerShadeContext.get().active = false;
	}
}
