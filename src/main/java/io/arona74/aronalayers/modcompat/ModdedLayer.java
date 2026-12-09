package io.arona74.aronalayers.modcompat;

import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;

import io.arona74.aronalayers.util.Textures;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;

/**
 * A layer of another mod's full block, registered only when that mod is loaded (see
 * {@link ModdedLayers}).
 *
 * <p>Its block properties come from a vanilla block of the same kind, not from the other mod's
 * block: that block may be registered after this one.
 *
 * @param modId       the other mod
 * @param name        this mod's block id path, like "sandy_soil_layer"
 * @param fullBlockId the other mod's full block, like "natures_spirit:sandy_soil"
 * @param factory     the layer block class
 * @param properties  block properties, built when the layer is registered
 * @param textures    model textures, as texture ids
 * @param toolTags    mining tool tags (mineable/...)
 * @param grass       a grass block layer: tinted top and a tinted side overlay ("overlay" slot)
 * @param stonecutting whether the full block cuts into 8 layers in a stonecutter, like stone
 * @param dropsLike    an ore layer: the vanilla ore layer whose small ore drops it shares
 *                     (gameplay.ore.OreLayerDrops), or null
 * @param sideFromTop  the side texture has its edge at the top (a podzol, alpha grass): the sides
 *                     show its top rows, like the podzol layer
 */
public record ModdedLayer(String modId, String name, String fullBlockId,
		Function<BlockBehaviour.Properties, Block> factory, Supplier<BlockBehaviour.Properties> properties,
		Textures textures, List<TagKey<Block>> toolTags, boolean grass, boolean stonecutting, Supplier<Block> dropsLike,
		boolean sideFromTop) {
}
