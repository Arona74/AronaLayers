package io.arona74.aronalayers.gameplay.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.SpreadingSnowyDirtBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

/** Vanilla's grass survival check, for grass blocks of other mods that copy it (RuGrassDecayMixin). */
@Mixin(SpreadingSnowyDirtBlock.class)
public interface SpreadingSnowyDirtBlockInvoker {
    @Invoker("canBeGrass")
    static boolean aronalayers$canBeGrass(BlockState state, LevelReader level, BlockPos pos) {
        throw new AssertionError();
    }
}
