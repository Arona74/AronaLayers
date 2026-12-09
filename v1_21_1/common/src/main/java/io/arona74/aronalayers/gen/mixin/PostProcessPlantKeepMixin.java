package io.arona74.aronalayers.gen.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import io.arona74.aronalayers.gen.injection.LayerPlacementHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Keeps a plant standing on a layer through chunk post-processing, whole, as worldgen left it.
 *
 * <p>Post-processing re-checks the positions worldgen features marked (a gravel or clay disk marks
 * the two blocks above what it placed) and writes the result without notifying the neighbours.
 * When a layer went under a plant, the plant moved up one block but the marks did not: the
 * position now holding a tall plant's lower half is re-checked, its upper half is not. A plant a
 * feature set on soil it cannot grow on as decoration (Nature's Spirit tall frigid grass on
 * gravel) then lost its lower half and left the upper one floating.
 *
 * <p>So a removal is refused for a block without collision (a plant) whose column (the blocks of
 * the same kind below it) stands on one of this mod's layers. The plant stays as placed, like any
 * decoration worldgen leaves; a later block update by a player goes through vanilla's usual
 * removal, which takes both halves.
 */
@Mixin(LevelChunk.class)
public abstract class PostProcessPlantKeepMixin {
    private static final int MAX_COLUMN = 32;

    @WrapOperation(
        method = "postProcessGeneration",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/Block;updateFromNeighbourShapes(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/LevelAccessor;Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/block/state/BlockState;")
    )
    private BlockState aronalayers$keepPlantOnLayer(BlockState state, LevelAccessor level, BlockPos pos, Operation<BlockState> original) {
        BlockState updated = original.call(state, level, pos);
        if (updated == state || !updated.isAir() || state.isAir()) return updated;
        if (!state.getCollisionShape(level, pos).isEmpty()) return updated;

        // Down through the plant's own column (a tall plant's halves, a stack) to what it stands on.
        Block block = state.getBlock();
        BlockPos.MutableBlockPos below = pos.mutable().move(0, -1, 0);
        for (int i = 0; i < MAX_COLUMN && level.getBlockState(below).is(block); i++) {
            below.move(0, -1, 0);
        }
        BlockState ground = level.getBlockState(below);
        if (LayerPlacementHelper.isFloorLayer(ground) && !ground.is(Blocks.SNOW)) {
            return state;
        }
        return updated;
    }
}
