package io.arona74.aronalayers.registry;

import io.arona74.aronalayers.AronaLayers;
import net.minecraft.client.renderer.BiomeColors;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.FoliageColor;
import net.minecraft.world.level.GrassColor;
import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.fabricmc.fabric.api.client.rendering.v1.ColorProviderRegistry;

/**
 * Client-only registrations. Kept out of {@link ModRegistries} so that class can run
 * from the common initializer on a dedicated server, where client classes are absent.
 */
public class ModClientRegistries {
	public static void registerTransparentBlocks() {
		BuiltInRegistries.BLOCK.forEach(block -> {
			if (ModRegistryArgs.REGISTRY_ARGS.containsKey(block)) {
				RegistryArgs registryArgs = ModRegistryArgs.REGISTRY_ARGS.get(block);

				if (BuiltInRegistries.BLOCK.getKey(block).getNamespace().equals(AronaLayers.MOD_ID) && registryArgs.transparent) {
					BlockRenderLayerMap.INSTANCE.putBlock(block, RenderType.cutout());
				}
			}
		});
	}

	public static void registerTranslucentBlocks() {
		BuiltInRegistries.BLOCK.forEach(block -> {
			if (ModRegistryArgs.REGISTRY_ARGS.containsKey(block)) {
				RegistryArgs registryArgs = ModRegistryArgs.REGISTRY_ARGS.get(block);

				if (BuiltInRegistries.BLOCK.getKey(block).getNamespace().equals(AronaLayers.MOD_ID) && registryArgs.translucent) {
					BlockRenderLayerMap.INSTANCE.putBlock(block, RenderType.translucent());
				}
			}
		});
	}

	public static void registerFoliage() {
		BuiltInRegistries.BLOCK.forEach(block -> {
			if (ModRegistryArgs.REGISTRY_ARGS.containsKey(block)) {
				ResourceLocation identifier = BuiltInRegistries.BLOCK.getKey(block);
				RegistryArgs args = ModRegistryArgs.REGISTRY_ARGS.get(block);

				if (identifier.getNamespace().equals(AronaLayers.MOD_ID)) {
					if (args.grassTinted) {
						ColorProviderRegistry.BLOCK.register(((state, world, pos, tintIndex) -> {
							if (world == null || pos == null) {
								return GrassColor.getDefaultColor();
							}

							return BiomeColors.getAverageGrassColor(world, pos);
						}), block);
						ColorProviderRegistry.ITEM.register((stack, tintIndex) -> grassItemColor(), block);
					}

					if (args.foliageTinted) {
						ColorProviderRegistry.BLOCK.register(((state, world, pos, tintIndex) -> {
							if (world == null || pos == null) {
								return FoliageColor.getDefaultColor();
							}

							return BiomeColors.getAverageFoliageColor(world, pos);
						}), block);
						int itemColor = foliageItemColor(identifier.getPath());
						ColorProviderRegistry.ITEM.register((stack, tintIndex) -> itemColor, block);
					}
				}
			}
		});
	}

	// Item models carry no tint before 1.21.4: a tinted layer's item is grey without an item color.
	// These are vanilla's grass block and leaves item colors.
	// Read when drawn: the grass colormap is loaded after registration (black until then).
	public static int grassItemColor() {
		return 0xFF000000 | GrassColor.getDefaultColor();
	}

	public static int foliageItemColor(String path) {
		int color;
		if (path.startsWith("spruce_")) {
			color = FoliageColor.getEvergreenColor();
		} else if (path.startsWith("birch_")) {
			color = FoliageColor.getBirchColor();
		} else if (path.startsWith("mangrove_")) {
			color = FoliageColor.getMangroveColor();
		} else {
			color = FoliageColor.getDefaultColor();
		}

		return 0xFF000000 | color;
	}
}
