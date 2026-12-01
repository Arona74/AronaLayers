package io.arona74.aronalayers.datagen;

import io.arona74.aronalayers.AronaLayers;
import io.arona74.aronalayers.block.LayerBlock;
import io.arona74.aronalayers.registry.Args;
import io.arona74.aronalayers.registry.DatagenArgs;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.CachedOutput;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import java.util.concurrent.CompletableFuture;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricRecipeProvider;
import net.fabricmc.fabric.api.resource.conditions.v1.ResourceConditions;

/**
 * Generates the "8 layers -> 1 full block" recipes into the built-in
 * {@code reverse_recipes} datapack, so players can toggle them per world.
 */
public class ModReverseRecipeProvider extends FabricRecipeProvider {
	public ModReverseRecipeProvider(FabricDataOutput output, CompletableFuture<HolderLookup.Provider> registriesFuture) {
		super(output, registriesFuture);
	}

	private void offerReverseRecipe(RecipeOutput exporter, Block layer, Block fullBlock) {
		String layerName = BuiltInRegistries.BLOCK.getKey(layer).getPath();
		String fullBlockName = BuiltInRegistries.BLOCK.getKey(fullBlock).getPath();

		ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, fullBlock, 1)
				.define('L', layer)
				.pattern("LLL")
				.pattern("L L")
				.pattern("LLL")
				.unlockedBy(getHasName(layer), has(layer))
				.save(exporter, ResourceLocation.fromNamespaceAndPath(AronaLayers.MOD_ID, fullBlockName + "_from_" + layerName));
	}

	// Recipes of other mods' layers carry NeoForge load conditions too (see NeoForgeConditionsOutput).
	@Override
	public CompletableFuture<?> run(CachedOutput writer, HolderLookup.Provider registries) {
		return super.run(NeoForgeConditionsOutput.wrap(writer), registries);
	}

	@Override
	public void buildRecipes(RecipeOutput exporter) {
		BuiltInRegistries.BLOCK.stream().filter(AronaLayers::isNamespaced).forEach(block -> {
			DatagenArgs args = Args.DATAGEN_ARGS.get(block);

			if (block instanceof LayerBlock && args != null && args.parentBlock != null) {
				// A layer of another mod's block: its recipe only loads with that mod.
				offerReverseRecipe(args.requiredMod == null ? exporter
						: withConditions(exporter, ResourceConditions.allModsLoaded(args.requiredMod)), block, args.parentBlock);
			}
		});
	}

	@Override
	public String getName() {
		return "Reverse Layer Recipes";
	}
}
