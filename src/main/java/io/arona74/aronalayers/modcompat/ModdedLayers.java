package io.arona74.aronalayers.modcompat;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.function.Supplier;

import io.arona74.aronalayers.AronaLayers;
import io.arona74.aronalayers.block.LayerBlock;
import io.arona74.aronalayers.block.ModBlocks;
import io.arona74.aronalayers.compat.Compat;
import io.arona74.aronalayers.custom_blocks.FallingLayerBlock;
import io.arona74.aronalayers.gen.platform.Platform;
import io.arona74.aronalayers.util.Textures;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;

/**
 * Layers of other mods' terrain blocks. Each one is registered only when its mod is loaded, so
 * worlds and servers without that mod don't get blocks whose textures are missing. Its generated
 * recipes and loot tables carry load conditions, and its tag entries are optional.
 *
 * <p>Only blocks those mods use as terrain surface (surface rules and surface features) have a
 * layer: they are what terrain generation covers with layers (al_block_mappings.json).
 */
public final class ModdedLayers {
	public static final String NATURES_SPIRIT = "natures_spirit";
	public static final String REGIONS_UNEXPLORED = "regions_unexplored";

	private static final List<TagKey<Block>> PICKAXE = List.of(BlockTags.MINEABLE_WITH_PICKAXE);
	private static final List<TagKey<Block>> SHOVEL = List.of(BlockTags.MINEABLE_WITH_SHOVEL);
	private static final List<TagKey<Block>> HOE = List.of(BlockTags.MINEABLE_WITH_HOE);

	private static final String[] COLORS = {"white", "light_gray", "gray", "black", "brown", "red", "orange", "yellow",
			"lime", "green", "cyan", "light_blue", "blue", "purple", "magenta", "pink"};

	/** Every known modded layer, registered or not, in creative tab order. */
	public static final List<ModdedLayer> ALL = new ArrayList<>();

	private static final Map<ModdedLayer, Block> REGISTERED = new LinkedHashMap<>();

	static {
		// Nature's Spirit
		String ns = NATURES_SPIRIT;
		add(ns, "sandy_soil", LayerBlock::new, copyOf("sand"), all(ns, "sandy_soil"), SHOVEL);
		add(ns, "pink_sand", FallingLayerBlock::new, copyOf("sand"), all(ns, "pink_sand"), SHOVEL);
		stone(ns, "pink_sandstone", copyOf("sandstone"), new Textures()
				.put("top", tex(ns, "pink_sandstone_top")).put("side", tex(ns, "pink_sandstone")).put("bottom", tex(ns, "pink_sandstone_bottom")));
		add(ns, "red_moss_block", "red_moss_layer", LayerBlock::new, copyOf("moss_block"), all(ns, "red_moss_block"), HOE, false);
		stone(ns, "chert", copyOf("stone"), new Textures()
				.put("top", tex(ns, "chert_top")).put("side", tex(ns, "chert")).put("bottom", tex(ns, "chert_top")));
		ore(ns, "chert_coal_ore", "coal_ore", () -> ModBlocks.COAL_ORE_LAYER);
		ore(ns, "chert_iron_ore", "iron_ore", () -> ModBlocks.IRON_ORE_LAYER);
		ore(ns, "chert_copper_ore", "copper_ore", () -> ModBlocks.COPPER_ORE_LAYER);
		ore(ns, "chert_gold_ore", "gold_ore", () -> ModBlocks.GOLD_ORE_LAYER);
		ore(ns, "chert_redstone_ore", "redstone_ore", () -> ModBlocks.REDSTONE_ORE_LAYER);
		ore(ns, "chert_emerald_ore", "emerald_ore", () -> ModBlocks.EMERALD_ORE_LAYER);
		ore(ns, "chert_lapis_ore", "lapis_ore", () -> ModBlocks.LAPIS_ORE_LAYER);
		ore(ns, "chert_diamond_ore", "diamond_ore", () -> ModBlocks.DIAMOND_ORE_LAYER);
		stone(ns, "travertine", copyOf("calcite"), all(ns, "travertine"));
		add(ns, "white_chalk", LayerBlock::new, copyOf("calcite"), all(ns, "white_chalk"), PICKAXE);
		add(ns, "kaolin", LayerBlock::new, copyOf("terracotta"), all(ns, "kaolin"), PICKAXE);
		for (String color : COLORS) {
			add(ns, color + "_kaolin", LayerBlock::new, copyOf(color + "_terracotta"), all(ns, color + "_kaolin"), PICKAXE);
		}

		// Regions Unexplored. Its grass blocks are layers in look only: they don't spread or
		// turn into dirt like the vanilla grass layer.
		String ru = REGIONS_UNEXPLORED;
		// Alpha grass has its colours painted in (no tint) and its grass edge in the side texture:
		// the sides show that texture's top rows, so a one-layer piece shows the edge, not dirt.
		ALL.add(new ModdedLayer(ru, "alpha_grass_layer", ru + ":alpha_grass_block", LayerBlock::new, grassSettings(), new Textures()
				.put("top", tex(ru, "alpha_grass_block_top")).put("side", tex(ru, "alpha_grass_side")).put("bottom", Textures.vanilla("dirt", "")),
				SHOVEL, false, false, null, true));
		grass(ru, "peat_grass_block", "peat_grass_layer", grassSettings(), "peat_grass_block_side", tex(ru, "peat_dirt"), "ru_grass_block_side_overlay", SHOVEL);
		grass(ru, "silt_grass_block", "silt_grass_layer", grassSettings(), "silt_grass_block_side", tex(ru, "silt_dirt"), "ru_grass_block_side_overlay_medium", SHOVEL);
		grass(ru, "chalk_grass_block", "chalk_grass_layer", copyOf("calcite"), "chalk_grass_side", tex(ru, "chalk"), "ru_grass_block_side_overlay", PICKAXE);
		grass(ru, "argillite_grass_block", "argillite_grass_layer", copyOf("stone"), "argillite_grass_block_side", tex(ru, "argillite"), "ru_grass_block_side_overlay_short", PICKAXE);
		grass(ru, "stone_grass_block", "stone_grass_layer", copyOf("stone"), "stone_grass_block_side", Textures.vanilla("stone", ""), "ru_grass_block_side_overlay_short", PICKAXE);
		grass(ru, "deepslate_grass_block", "deepslate_grass_layer", copyOf("deepslate"), "deepslate_grass_block_side", Textures.vanilla("deepslate", ""), "ru_grass_block_side_overlay_short", PICKAXE);
		add(ru, "peat_dirt", LayerBlock::new, copyOf("dirt"), all(ru, "peat_dirt"), SHOVEL);
		add(ru, "peat_coarse_dirt", LayerBlock::new, copyOf("coarse_dirt"), all(ru, "peat_coarse_dirt"), SHOVEL);
		podzol(ru, "peat_podzol", "peat_dirt");
		add(ru, "peat_mud", LayerBlock::new, copyOf("mud"), all(ru, "peat_mud"), SHOVEL);
		add(ru, "silt_dirt", LayerBlock::new, copyOf("dirt"), all(ru, "silt_dirt"), SHOVEL);
		add(ru, "silt_coarse_dirt", LayerBlock::new, copyOf("coarse_dirt"), all(ru, "silt_coarse_dirt"), SHOVEL);
		podzol(ru, "silt_podzol", "silt_dirt");
		add(ru, "ashen_dirt", LayerBlock::new, copyOf("dirt"), all(ru, "ashen_dirt"), SHOVEL);
		add(ru, "ash", FallingLayerBlock::new, copyOf("sand"), all(ru, "ash"), SHOVEL);
		add(ru, "chalk", LayerBlock::new, copyOf("calcite"), all(ru, "chalk"), PICKAXE);
		stone(ru, "argillite", copyOf("stone"), all(ru, "argillite"));
		stone(ru, "mossy_stone", copyOf("stone"), all(ru, "mossy_stone"));
	}

	private ModdedLayers() {
	}

	/** Registers the layers of the mods that are loaded. Called once, with the other blocks. */
	public static void register() {
		for (ModdedLayer layer : ALL) {
			if (Platform.isModLoaded(layer.modId())) {
				REGISTERED.put(layer, Compat.registerBlock(layer.name(), layer.factory(), layer.properties().get()));
			}
		}

		if (!REGISTERED.isEmpty()) {
			AronaLayers.LOGGER.info("Registered {} layers of other mods' blocks", REGISTERED.size());
		}
	}

	/** The registered modded layers and their blocks, in creative tab order. */
	public static Map<ModdedLayer, Block> registered() {
		return Collections.unmodifiableMap(REGISTERED);
	}

	/** The registered modded layer of this block, or null. */
	public static ModdedLayer of(Block block) {
		for (Map.Entry<ModdedLayer, Block> entry : REGISTERED.entrySet()) {
			if (entry.getValue() == block) {
				return entry.getKey();
			}
		}

		return null;
	}

	private static void add(String modId, String block, Function<BlockBehaviour.Properties, Block> factory,
			Supplier<BlockBehaviour.Properties> properties, Textures textures, List<TagKey<Block>> toolTags) {
		add(modId, block, block + "_layer", factory, properties, textures, toolTags, false);
	}

	// A stone: mined with a pickaxe, and cut into layers in a stonecutter like vanilla stones.
	private static void stone(String modId, String block, Supplier<BlockBehaviour.Properties> properties, Textures textures) {
		ALL.add(new ModdedLayer(modId, block + "_layer", modId + ":" + block, LayerBlock::new, properties, textures, PICKAXE, false, true, null, false));
	}

	// An ore: drops the small ores of the vanilla ore layer it stands for (without Silk Touch).
	// Its tool tier comes from the full block's needs_*_tool tags, like every layer's. Its
	// properties are the vanilla ore's, but redstone's would read a "lit" state these layers
	// don't have: lapis's are the same without it.
	private static void ore(String modId, String block, String vanillaOre, Supplier<Block> dropsLike) {
		ALL.add(new ModdedLayer(modId, block + "_layer", modId + ":" + block, LayerBlock::new,
				copyOf(vanillaOre.equals("redstone_ore") ? "lapis_ore" : vanillaOre), all(modId, block), PICKAXE, false, false, dropsLike, false));
	}

	private static void add(String modId, String block, String name, Function<BlockBehaviour.Properties, Block> factory,
			Supplier<BlockBehaviour.Properties> properties, Textures textures, List<TagKey<Block>> toolTags, boolean grass) {
		ALL.add(new ModdedLayer(modId, name, modId + ":" + block, factory, properties, textures, toolTags, grass, false, null, false));
	}

	// A Regions Unexplored grass block: its own side texture under the shared tinted top and
	// a tinted side overlay, like vanilla grass.
	private static void grass(String modId, String block, String name, Supplier<BlockBehaviour.Properties> properties,
			String side, String bottom, String overlay, List<TagKey<Block>> toolTags) {
		add(modId, block, name, LayerBlock::new, properties, new Textures()
				.put("top", tex(modId, "ru_grass_block_top")).put("side", tex(modId, side))
				.put("bottom", bottom).put("overlay", tex(modId, overlay)), toolTags, true);
	}

	// The vanilla grass layer's settings, without its random ticks (these grass layers don't spread).
	private static Supplier<BlockBehaviour.Properties> grassSettings() {
		return () -> BlockBehaviour.Properties.of().strength(0.6F).sound(SoundType.GRASS).mapColor(MapColor.GRASS);
	}

	private static Supplier<BlockBehaviour.Properties> copyOf(String vanillaBlock) {
		return () -> Compat.copyOf(vanillaBlock);
	}

	private static String tex(String modId, String texture) {
		return modId + ":block/" + texture;
	}

	private static Textures all(String modId, String texture) {
		return Textures.allTexture(tex(modId, texture));
	}

	// A podzol: its side texture has the podzol edge at the top, so the sides show its top rows,
	// like the vanilla podzol layer.
	private static void podzol(String modId, String block, String dirt) {
		Textures textures = new Textures().put("top", tex(modId, block + "_top")).put("side", tex(modId, block + "_side")).put("bottom", tex(modId, dirt));
		ALL.add(new ModdedLayer(modId, block + "_layer", modId + ":" + block, LayerBlock::new, copyOf("podzol"), textures, SHOVEL, false, false, null, true));
	}
}
