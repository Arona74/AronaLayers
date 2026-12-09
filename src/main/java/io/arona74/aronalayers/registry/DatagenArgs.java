package io.arona74.aronalayers.registry;

import java.util.ArrayList;
import java.util.Arrays;

import io.arona74.aronalayers.compat.Compat;
import io.arona74.aronalayers.util.Textures;

import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;

/** Datagen description of one layer. Vanilla blocks are given by id, so the table is the same for every Minecraft version. */
public class DatagenArgs {
	public ArrayList<TagKey<Block>> blockTags = new ArrayList<>();
	public Block parentBlock;
	public Textures textureMap;
	public Block fullTextureBlock;
	public Boolean y15 = false;
	public Boolean needsSilkTouch = false;
	// Item model tint, for versions whose item models carry one (1.21.4+): a fixed ARGB color, or the grass color.
	public Integer itemTint;
	public Boolean grassItemTint = false;
	// The side texture has its edge at the top (podzol, alpha grass): the layer's sides show the
	// texture's top rows (blockmodels/top_side) instead of its bottom ones.
	public Boolean sideFromTop = false;
	public ArrayList<Block> stonecuttingInput = new ArrayList<>();
	// The mod a layer of another mod's block needs: its recipes and loot table only load with it,
	// and its tag entries are optional. Null for vanilla blocks.
	public String requiredMod;

	public DatagenArgs() {
	}

	@SafeVarargs
	public final DatagenArgs blockTags(TagKey<Block>... blockTags) {
		this.blockTags.addAll(Arrays.asList(blockTags));
		return this;
	}

	public DatagenArgs needsSilkTouch() {
		this.needsSilkTouch = true;
		return this;
	}

	@SafeVarargs
	public final DatagenArgs removeBlockTag(TagKey<Block>... blockTags) {
		for (TagKey<Block> tagKey : blockTags) {
			this.blockTags.remove(tagKey);
		}

		return this;
	}

	public DatagenArgs stonecutting(String... stonecuttingInput) {
		this.stonecuttingInput.add(this.parentBlock);

		for (String input : stonecuttingInput) {
			this.stonecuttingInput.add(Compat.vanillaBlock(input));
		}

		return this;
	}

	public DatagenArgs stonecutting() {
		this.stonecuttingInput.add(this.parentBlock);
		return this;
	}

	public DatagenArgs parentBlock(String fullBlock) {
		this.parentBlock = Compat.vanillaBlock(fullBlock);
		this.fullTextureBlock = this.parentBlock;
		return this;
	}

	public DatagenArgs parentBlock(String parentBlock, String fullTextureBlock) {
		this.parentBlock = Compat.vanillaBlock(parentBlock);
		this.fullTextureBlock = Compat.vanillaBlock(fullTextureBlock);
		return this;
	}

	/** The parent is another mod's block, given by full id: data for this layer only loads with that mod. */
	public DatagenArgs moddedParentBlock(String modId, String fullBlockId) {
		this.requiredMod = modId;
		this.parentBlock = io.arona74.aronalayers.gen.Compat.blockFromId(fullBlockId);

		if (this.parentBlock == net.minecraft.world.level.block.Blocks.AIR) {
			throw new IllegalStateException("No block " + fullBlockId + " although " + modId + " is loaded");
		}

		this.fullTextureBlock = this.parentBlock;
		return this;
	}

	public DatagenArgs textureMap(Textures textureMap) {
		this.textureMap = textureMap;
		return this;
	}

	public DatagenArgs y15() {
		this.y15 = true;
		return this;
	}

	public DatagenArgs itemTint(int argb) {
		this.itemTint = argb;
		return this;
	}

	public DatagenArgs grassItemTint() {
		this.grassItemTint = true;
		return this;
	}

	public DatagenArgs sideFromTop() {
		this.sideFromTop = true;
		return this;
	}
}
