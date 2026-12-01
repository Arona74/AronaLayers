package io.arona74.aronalayers.datagen;

import io.arona74.aronalayers.AronaLayers;
import io.arona74.aronalayers.block.LayerBlock;
import io.arona74.aronalayers.item.ModItems;
import io.arona74.aronalayers.registry.Args;
import io.arona74.aronalayers.registry.DatagenArgs;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.CachedOutput;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.recipes.RecipeBuilder;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.data.recipes.SingleItemRecipeBuilder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;
import java.util.concurrent.CompletableFuture;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricRecipeProvider;
import net.fabricmc.fabric.api.resource.conditions.v1.ResourceConditions;

public class ModRecipeProvider extends FabricRecipeProvider {
	public ModRecipeProvider(FabricDataOutput output, CompletableFuture<HolderLookup.Provider> registriesFuture) {
		super(output, registriesFuture);
	}

	private RecipeBuilder layerBlockRecipe(ItemLike output, ItemLike input) {
		return ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, output, 16)
				.define('W', input)
				.pattern(" W")
				.pattern("W ")
				.unlockedBy(getHasName(input), has(input))
				.showNotification(true);
	}

	// Recipes of other mods' layers carry NeoForge load conditions too (see NeoForgeConditionsOutput).
	@Override
	public CompletableFuture<?> run(CachedOutput writer, HolderLookup.Provider registries) {
		return super.run(NeoForgeConditionsOutput.wrap(writer), registries);
	}

	@Override
	public void buildRecipes(RecipeOutput allExporter) {
		BuiltInRegistries.BLOCK.stream().filter(AronaLayers::isNamespaced).forEach(block -> {
			if (Args.DATAGEN_ARGS.containsKey(block)) {
				DatagenArgs args = Args.DATAGEN_ARGS.get(block);
				// A layer of another mod's block: its recipes only load with that mod.
				RecipeOutput exporter = args.requiredMod == null ? allExporter
						: withConditions(allExporter, ResourceConditions.allModsLoaded(args.requiredMod));

				if (args.parentBlock != null) {
					if (block instanceof LayerBlock) {
						layerBlockRecipe(block, args.parentBlock).save(exporter);
					}

					if (block instanceof LayerBlock && args.stonecuttingInput != null) {
						for (ItemLike itemConvertible : args.stonecuttingInput) {
							// offerStonecuttingRecipe names the recipe with a bare string, which
							// resolves to the minecraft namespace, so the generated unlock
							// advancement pointed at a recipe that does not exist and the recipe
							// never showed up in the recipe book. Build it with our own id instead.
							SingleItemRecipeBuilder.stonecutting(Ingredient.of(itemConvertible), RecipeCategory.BUILDING_BLOCKS, block, 8)
									.unlockedBy(getHasName(itemConvertible), has(itemConvertible))
									.save(exporter, ResourceLocation.fromNamespaceAndPath(AronaLayers.MOD_ID, getConversionRecipeName(block, itemConvertible) + "_stonecutting"));
						}
					}
				}
			}
		});

		smallOreRecipe(allExporter, ModItems.SMALL_COAL, Items.COAL);
		smallOreRecipe(allExporter, ModItems.SMALL_RAW_IRON, Items.RAW_IRON);
		smallOreRecipe(allExporter, ModItems.SMALL_RAW_COPPER, Items.RAW_COPPER);
		smallOreRecipe(allExporter, ModItems.SMALL_RAW_GOLD, Items.RAW_GOLD);
		smallOreRecipe(allExporter, ModItems.SMALL_DIAMOND, Items.DIAMOND);
		smallOreRecipe(allExporter, ModItems.SMALL_EMERALD, Items.EMERALD);
	}

	// Eight small ores, one per layer of an ore layer, make the ore's normal drop.
	private void smallOreRecipe(RecipeOutput exporter, ItemLike smallOre, ItemLike whole) {
		ShapedRecipeBuilder.shaped(RecipeCategory.MISC, whole)
				.define('#', smallOre)
				.pattern("###")
				.pattern("# #")
				.pattern("###")
				.unlockedBy(getHasName(smallOre), has(smallOre))
				.save(exporter, ResourceLocation.fromNamespaceAndPath(AronaLayers.MOD_ID, getItemName(whole) + "_from_" + getItemName(smallOre)));
	}

	@Override
	public String getName() {
		return "Recipes";
	}
}
