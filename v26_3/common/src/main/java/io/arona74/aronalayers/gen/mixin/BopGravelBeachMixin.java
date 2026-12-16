package io.arona74.aronalayers.gen.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.material.MaterialRules;
import net.minecraft.world.level.levelgen.material.rule.MaterialRule;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Keeps the top block of Biomes O' Plenty's gravel beaches on TerraForged terrain. Its surface rule
 * turns that block into air from Y 63 up and into water at Y 62, which flattens a vanilla coast, but
 * TerraForged already shapes its beaches: there the gravel lies one block under the sand beside it
 * and under the height the layers are made from. Both become gravel, the block the rule gives
 * everywhere else.
 *
 * <p>AIR is read only by that rule; WATER also by a later one, hence ordinal 0. No descriptor in the
 * targets: it would hold a Minecraft class, named differently on Fabric. Listed by GenMixinPlugin
 * only when both mods are installed; require = 0 so a version that changes the rule costs this, not
 * the game.
 */
@Pseudo
@Mixin(targets = "biomesoplenty.worldgen.BOPMaterialRuleData", remap = false)
public class BopGravelBeachMixin {

    @ModifyExpressionValue(
        method = "makeBOPOverworldRules",
        at = {
            @At(value = "FIELD", target = "Lbiomesoplenty/worldgen/BOPMaterialRuleData;AIR", remap = false),
            @At(value = "FIELD", target = "Lbiomesoplenty/worldgen/BOPMaterialRuleData;WATER", ordinal = 0, remap = false)
        },
        remap = false,
        require = 0
    )
    private static MaterialRule aronalayers$keepBeachTop(MaterialRule carved) {
        return MaterialRules.state(Blocks.GRAVEL.defaultBlockState());
    }
}
