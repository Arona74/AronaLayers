package io.arona74.aronalayers.datagen;

import io.arona74.aronalayers.AronaLayers;
import io.arona74.aronalayers.block.Layer3DBlock;
import io.arona74.aronalayers.block.LayerBlock;
import io.arona74.aronalayers.block.ModBlocks;
import io.arona74.aronalayers.item.ModItems;
import io.arona74.aronalayers.registry.Args;
import io.arona74.aronalayers.registry.DatagenArgs;
import io.arona74.aronalayers.util.ModModels;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.models.BlockModelGenerators;
import net.minecraft.data.models.ItemModelGenerators;
import net.minecraft.data.models.model.ModelLocationUtils;
import net.minecraft.data.models.model.ModelTemplate;
import net.minecraft.data.models.model.ModelTemplates;
import net.minecraft.data.models.model.TextureMapping;
import io.arona74.aronalayers.util.Textures;
import net.minecraft.data.models.model.TextureSlot;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricModelProvider;

import java.util.Optional;

import static io.arona74.aronalayers.util.ModBlockStateModelGenerator.registerGrassLayerBlock;
import static io.arona74.aronalayers.util.ModBlockStateModelGenerator.registerLayer3DBlock;
import static io.arona74.aronalayers.util.ModBlockStateModelGenerator.registerLayer3DTemplates;
import static io.arona74.aronalayers.util.ModBlockStateModelGenerator.registerLayerBlock;
import static io.arona74.aronalayers.util.ModBlockStateModelGenerator.registerLayerBlockY15;
import static io.arona74.aronalayers.util.ModBlockStateModelGenerator.registerTopSideLayerBlock;

public class ModModelProvider extends FabricModelProvider {
	public ModModelProvider(FabricDataOutput output) {
		super(output);
	}

	@Override
	public void generateBlockStateModels(BlockModelGenerators bsmg) {
		registerLayerBlock(ModBlocks.BROWN_MUSHROOM_LAYER, ResourceLocation.fromNamespaceAndPath(AronaLayers.MOD_ID, "block/brown_mushroom_block"), bsmg, TextureMapping.cube(Blocks.BROWN_MUSHROOM_BLOCK));
		registerLayerBlock(ModBlocks.RED_MUSHROOM_LAYER, ResourceLocation.fromNamespaceAndPath(AronaLayers.MOD_ID, "block/red_mushroom_block"), bsmg, TextureMapping.cube(Blocks.RED_MUSHROOM_BLOCK));

		BuiltInRegistries.BLOCK.stream().filter(AronaLayers::isNamespaced).forEach(block -> {
			if (Args.DATAGEN_ARGS.containsKey(block)) {
				DatagenArgs args = Args.DATAGEN_ARGS.get(block);

				if (args.textureMap != null) {
					if (block instanceof LayerBlock && args.sideFromTop && (args.fullTextureBlock != null || args.parentBlock != null)) {
						registerTopSideLayerBlock(block, args.fullTextureBlock != null ? args.fullTextureBlock : args.parentBlock, bsmg, textures(args.textureMap));
					} else if (block instanceof LayerBlock && args.textureMap.slots().containsKey("overlay")) {
						registerGrassLayerBlock(block, args.fullTextureBlock, bsmg, textures(args.textureMap));
					} else if (block instanceof LayerBlock && args.y15 && args.fullTextureBlock != null) {
						registerLayerBlockY15(block, args.fullTextureBlock, bsmg, textures(args.textureMap));
					} else if (block instanceof LayerBlock && args.y15 && args.parentBlock != null) {
						registerLayerBlockY15(block, args.parentBlock, bsmg, textures(args.textureMap));
					} else if (block instanceof LayerBlock && args.fullTextureBlock != null) {
						registerLayerBlock(block, args.fullTextureBlock, bsmg, textures(args.textureMap));
					} else if (block instanceof LayerBlock && args.parentBlock != null) {
						registerLayerBlock(block, args.parentBlock, bsmg, textures(args.textureMap));
					}
				}
			}
		});

		registerLayer3DTemplates(bsmg);
		BuiltInRegistries.BLOCK.stream().filter(block -> block instanceof Layer3DBlock).forEach(block -> {
			Layer3DBlock layer3D = (Layer3DBlock) block;
			DatagenArgs args = Args.DATAGEN_ARGS.get(layer3D.getBaseLayer());
			Block fullBlock = args.fullTextureBlock != null ? args.fullTextureBlock : args.parentBlock;
			registerLayer3DBlock(layer3D, ModelLocationUtils.getModelLocation(fullBlock), bsmg, textures(args.textureMap));
		});
	}

	// Shared datagen args describe textures version-neutrally; this version's models take a TextureMapping.
	private static TextureMapping textures(Textures textures) {
		TextureMapping mapping = new TextureMapping();
		textures.slots().forEach((slot, id) -> mapping.put(switch (slot) {
			case "all" -> TextureSlot.ALL;
			case "top" -> TextureSlot.TOP;
			case "side" -> TextureSlot.SIDE;
			case "bottom" -> TextureSlot.BOTTOM;
			case "overlay" -> ModModels.OVERLAY;
			default -> throw new IllegalArgumentException("Unknown texture slot " + slot);
		}, ResourceLocation.parse(id)));
		return mapping;
	}

	@Override
	public void generateItemModels(ItemModelGenerators img) {
		img.generateFlatItem(ModItems.TAB_ICON, ModelTemplates.FLAT_ITEM);

		smallOre(img, ModItems.SMALL_COAL, Items.COAL);
		smallOre(img, ModItems.SMALL_RAW_IRON, Items.RAW_IRON);
		smallOre(img, ModItems.SMALL_RAW_COPPER, Items.RAW_COPPER);
		smallOre(img, ModItems.SMALL_RAW_GOLD, Items.RAW_GOLD);
		smallOre(img, ModItems.SMALL_DIAMOND, Items.DIAMOND);
		smallOre(img, ModItems.SMALL_EMERALD, Items.EMERALD);
	}

	// A small ore is drawn as three small pieces of the item it crafts into: the hand-made
	// parent model item/small_ore (root resources) with that item's texture.
	private static final TextureSlot CHUNK = TextureSlot.create("chunk");
	private static final ModelTemplate SMALL_ORE = new ModelTemplate(
			Optional.of(ResourceLocation.fromNamespaceAndPath(AronaLayers.MOD_ID, "item/small_ore")), Optional.empty(), CHUNK, TextureSlot.PARTICLE);

	private static void smallOre(ItemModelGenerators img, Item smallOre, Item whole) {
		ResourceLocation texture = TextureMapping.getItemTexture(whole);
		SMALL_ORE.create(ModelLocationUtils.getModelLocation(smallOre), new TextureMapping().put(CHUNK, texture).put(TextureSlot.PARTICLE, texture), img.output);
	}
}
