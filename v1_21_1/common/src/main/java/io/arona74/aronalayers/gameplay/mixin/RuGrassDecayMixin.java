package io.arona74.aronalayers.gameplay.mixin;

import io.arona74.aronalayers.gen.LayerConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.SnowyDirtBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * A covered Regions Unexplored grass block stays grass (option prevent_grass_decay), as
 * SpreadableBlockMixin does for vanilla grass.
 *
 * <p>Regions Unexplored's grass blocks (alpha, peat, silt, chalk, argillite, stone, deepslate)
 * extend SnowyDirtBlock, not SpreadingSnowyDirtBlock: their random tick is the mod's own copy of
 * vanilla's, and turns a block that cannot stay grass into its base block (dirt, stone,
 * deepslate...). Hooked here, on the vanilla state that calls it, rather than on the mod's class,
 * so nothing has to be resolved in the mod's mappings. Only the tick that would turn the block
 * is cancelled: the mod's survival check is vanilla's canBeGrass, and a block that passes it
 * ticks (and spreads) as usual.
 */
@Mixin(BlockBehaviour.BlockStateBase.class)
public abstract class RuGrassDecayMixin {
    private static final String RU_GRASS = "net.regions_unexplored.block.type.dirt.RUGrassBlock";

    @Inject(method = "randomTick", at = @At("HEAD"), cancellable = true)
    private void aronalayers$preventRuGrassDecay(ServerLevel level, BlockPos pos, RandomSource random, CallbackInfo ci) {
        if (!LayerConfig.PREVENT_GRASS_DECAY) return;
        BlockState self = (BlockState) (Object) this;
        if (!(self.getBlock() instanceof SnowyDirtBlock block) || !block.getClass().getName().equals(RU_GRASS)) return;
        if (!SpreadingSnowyDirtBlockInvoker.aronalayers$canBeGrass(self, level, pos)) {
            ci.cancel();
        }
    }
}
