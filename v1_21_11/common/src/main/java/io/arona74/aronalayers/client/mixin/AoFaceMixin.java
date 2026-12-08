package io.arona74.aronalayers.client.mixin;

import io.arona74.aronalayers.client.LayerShade;
import io.arona74.aronalayers.client.LayerShadeContext;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Marks the upward face vanilla's ambient occlusion is computing, for AoCacheMixin to grade the
 * shade of its samples (see LayerShade). {@code faceShape} holds the quad's bounds, filled just
 * before: its UP entry is the face's height in the block.
 */
@Mixin(targets = "net.minecraft.client.renderer.block.ModelBlockRenderer$AmbientOcclusionRenderStorage")
public abstract class AoFaceMixin {
	@Shadow
	@Final
	float[] faceShape;

	@Inject(method = "calculate", at = @At("HEAD"))
	private void aronalayers$beginFace(BlockAndTintGetter level, BlockState state, BlockPos pos, Direction direction, boolean shade, CallbackInfo ci) {
		if (direction != Direction.UP) return;
		LayerShadeContext context = LayerShadeContext.get();
		context.active = true;
		context.faceTop = pos.getY() + this.faceShape[Direction.UP.get3DDataValue()];
		context.layerFace = LayerShade.isPartialFloorLayer(state);
	}

	@Inject(method = "calculate", at = @At("RETURN"))
	private void aronalayers$endFace(BlockAndTintGetter level, BlockState state, BlockPos pos, Direction direction, boolean shade, CallbackInfo ci) {
		if (direction == Direction.UP) LayerShadeContext.get().active = false;
	}
}
