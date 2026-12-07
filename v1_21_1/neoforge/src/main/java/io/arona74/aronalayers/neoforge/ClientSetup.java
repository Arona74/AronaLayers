package io.arona74.aronalayers.neoforge;

import io.arona74.aronalayers.AronaLayers;
import io.arona74.aronalayers.registry.ModRegistryArgs;

import net.minecraft.client.renderer.BiomeColors;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.FoliageColor;
import net.minecraft.world.level.GrassColor;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;

/**
 * NeoForge, Minecraft 1.21.1: client-only registrations, as Fabric's ModClientRegistries does
 * them. Only loaded on the client.
 */
public final class ClientSetup {
	private ClientSetup() {
	}

	public static void addListeners(IEventBus modBus) {
		modBus.addListener(FMLClientSetupEvent.class, event -> event.enqueueWork(() -> ModRegistryArgs.REGISTRY_ARGS.forEach((block, args) -> {
			if (AronaLayers.isNamespaced(block)) {
				if (args.transparent) {
					ItemBlockRenderTypes.setRenderLayer(block, RenderType.cutout());
				}

				if (args.translucent) {
					ItemBlockRenderTypes.setRenderLayer(block, RenderType.translucent());
				}
			}
		})));

		modBus.addListener(RegisterColorHandlersEvent.Block.class, event -> ModRegistryArgs.REGISTRY_ARGS.forEach((block, args) -> {
			if (!AronaLayers.isNamespaced(block)) {
				return;
			}

			if (args.grassTinted) {
				event.register((state, level, pos, tintIndex) -> level == null || pos == null
						? GrassColor.getDefaultColor() : BiomeColors.getAverageGrassColor(level, pos), block);
			}

			if (args.foliageTinted) {
				event.register((state, level, pos, tintIndex) -> level == null || pos == null
						? FoliageColor.getDefaultColor() : BiomeColors.getAverageFoliageColor(level, pos), block);
			}
		}));

		// Item models carry no tint before 1.21.4: a tinted layer's item is grey without an item
		// color. These are vanilla's grass block and leaves item colors.
		modBus.addListener(RegisterColorHandlersEvent.Item.class, event -> ModRegistryArgs.REGISTRY_ARGS.forEach((block, args) -> {
			if (!AronaLayers.isNamespaced(block)) {
				return;
			}

			// Read when drawn: the grass colormap is only loaded after this event (black until then).
			if (args.grassTinted) {
				event.register((stack, tintIndex) -> 0xFF000000 | GrassColor.getDefaultColor(), block);
			}

			if (args.foliageTinted) {
				int color = 0xFF000000 | foliageItemColor(BuiltInRegistries.BLOCK.getKey(block).getPath());
				event.register((stack, tintIndex) -> color, block);
			}
		}));
	}

	private static int foliageItemColor(String path) {
		if (path.startsWith("spruce_")) {
			return FoliageColor.getEvergreenColor();
		}

		if (path.startsWith("birch_")) {
			return FoliageColor.getBirchColor();
		}

		if (path.startsWith("mangrove_")) {
			return FoliageColor.getMangroveColor();
		}

		return FoliageColor.getDefaultColor();
	}
}
