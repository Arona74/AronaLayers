package io.arona74.aronalayers.client;

import io.arona74.aronalayers.block.Layer3DBlock;
import io.arona74.aronalayers.block.LayerBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Smooth-lighting shade of layers, graded by how far they rise above the face being lit.
 *
 * <p>Vanilla ambient occlusion gives each neighbour of a face one shade value: 0.2 for a full
 * block, 1.0 for anything else. So a 7-layer snow pile casts no shade at all and the full block
 * next to it casts a whole block's worth, which draws hard, irregular shadows along every level
 * change of layer terrain. Here a floor layer shades a face in proportion to how many layers it
 * rises above it, and a full block next to a layer's top only as much as it rises above that top.
 *
 * <p>The value depends on the face, not only on the neighbour's position, so this cannot live in
 * {@code getShadeBrightness}: a layer would shade its own top face too (the renderers read the
 * face's own block as the middle sample). The renderer hooks call {@link #shade} per sample
 * instead. Only upward faces are graded; every other face keeps vanilla shading.
 */
public final class LayerShade {
	/** Shade of a full vanilla block (and of a full snow layer). */
	private static final float FULL_BLOCK = 0.2f;
	/** Shade of a full layer of this mod (see LayerBlock.getShadeBrightness). */
	private static final float FULL_LAYER = 0.35f;

	private LayerShade() {}

	/** Height of a floor layer in layers (1-8), or 0 if the state is not one. */
	public static int floorLayers(BlockState state) {
		if (state.getBlock() instanceof LayerBlock) {
			return state.getValue(LayerBlock.FACING) == Direction.DOWN ? state.getValue(LayerBlock.LAYERS) : 0;
		}
		if (state.getBlock() instanceof SnowLayerBlock) {
			return state.getValue(SnowLayerBlock.LAYERS);
		}
		if (state.getBlock() instanceof Layer3DBlock) {
			return Layer3DBlock.isFull(state) ? 8 : state.getValue(Layer3DBlock.VERTICAL_LAYERS);
		}
		return 0;
	}

	/** Whether the state is a floor layer lower than a full block: its top face is inset. */
	public static boolean isPartialFloorLayer(BlockState state) {
		int layers = floorLayers(state);
		return layers > 0 && layers < 8;
	}

	/**
	 * World Y of the top face of the block at {@code pos}: its layer height for a partial floor
	 * layer, otherwise the top of the block.
	 */
	public static double topOf(BlockState state, BlockPos pos) {
		int layers = floorLayers(state);
		return pos.getY() + (layers > 0 ? layers / 8.0 : 1.0);
	}

	/**
	 * Shade an upward face at world height {@code faceTop} takes from the block {@code state} at
	 * {@code pos}, one of its ambient occlusion samples.
	 *
	 * @param vanilla   the sample's vanilla shade
	 * @param layerFace whether the face is the top of a partial floor layer
	 */
	public static float shade(BlockState state, BlockPos pos, float vanilla, double faceTop, boolean layerFace) {
		int layers = floorLayers(state);
		if (layers > 0) {
			float full = state.getBlock() instanceof SnowLayerBlock ? FULL_BLOCK : FULL_LAYER;
			return graded(full, pos.getY() + layers / 8.0 - faceTop);
		}
		if (layerFace && vanilla < 1.0f) {
			return graded(vanilla, pos.getY() + 1.0 - faceTop);
		}
		return vanilla;
	}

	/**
	 * Sodium's smooth lighting (0.5 to 0.9): recomputes the four corner shades of an upward face's
	 * sample plane with graded layer shade, the way AoFaceData.initLightData builds them. The
	 * vanilla value and the "hides the corner" flag of each sample come from Sodium's own packed
	 * light word, so its per-version rules (emissive blocks, light dampening) are kept. Sodium
	 * reads a plane once per block and blends the inner one (the block's own level) and the outer
	 * one (above it) by the depth of each quad, so the face height is taken from the block itself.
	 *
	 * @param ao     AoFaceData's corner shades, overwritten
	 * @param offset whether this is the outer plane
	 */
	public static void gradeSodiumUpFace(float[] ao, SodiumLightAccess cache, BlockPos pos, boolean offset) {
		BlockGetter level = cache.aronalayers$level();
		BlockState own = level.getBlockState(pos);
		boolean layerFace = isPartialFloorLayer(own);
		double faceTop = topOf(own, pos);

		int x = pos.getX();
		int y = offset ? pos.getY() + 1 : pos.getY();
		int z = pos.getZ();
		BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();

		// Sodium's neighbour order for UP: east, west, north, south.
		float ca = sodiumSample(cache, level, p.set(x, y, z), faceTop, layerFace);
		float e0 = sodiumSample(cache, level, p.set(x + 1, y, z), faceTop, layerFace);
		boolean e0op = sodiumOpaque(cache.aronalayers$word(x + 1, y, z));
		float e1 = sodiumSample(cache, level, p.set(x - 1, y, z), faceTop, layerFace);
		boolean e1op = sodiumOpaque(cache.aronalayers$word(x - 1, y, z));
		float e2 = sodiumSample(cache, level, p.set(x, y, z - 1), faceTop, layerFace);
		boolean e2op = sodiumOpaque(cache.aronalayers$word(x, y, z - 1));
		float e3 = sodiumSample(cache, level, p.set(x, y, z + 1), faceTop, layerFace);
		boolean e3op = sodiumOpaque(cache.aronalayers$word(x, y, z + 1));

		// A corner hidden behind both of its edges takes the first edge's value, as in Sodium.
		float c0 = e2op && e0op ? e0 : sodiumSample(cache, level, p.set(x + 1, y, z - 1), faceTop, layerFace);
		float c1 = e3op && e0op ? e0 : sodiumSample(cache, level, p.set(x + 1, y, z + 1), faceTop, layerFace);
		float c2 = e2op && e1op ? e1 : sodiumSample(cache, level, p.set(x - 1, y, z - 1), faceTop, layerFace);
		float c3 = e3op && e1op ? e1 : sodiumSample(cache, level, p.set(x - 1, y, z + 1), faceTop, layerFace);

		ao[0] = (e3 + e0 + c1 + ca) * 0.25f;
		ao[1] = (e2 + e0 + c0 + ca) * 0.25f;
		ao[2] = (e2 + e1 + c2 + ca) * 0.25f;
		ao[3] = (e3 + e1 + c3 + ca) * 0.25f;
	}

	private static float sodiumSample(SodiumLightAccess cache, BlockGetter level, BlockPos pos, double faceTop, boolean layerFace) {
		// Sodium's packing: shade * 4096 in bits 12-27.
		float vanilla = (cache.aronalayers$word(pos.getX(), pos.getY(), pos.getZ()) >>> 12 & 0xFFFF) * (1.0f / 4096.0f);
		return shade(level.getBlockState(pos), pos, vanilla, faceTop, layerFace);
	}

	/** Sodium's "OP" bit (29): the block hides the corner behind it. */
	private static boolean sodiumOpaque(int word) {
		return (word >>> 29 & 1) != 0;
	}

	/** Shade of an occluder of shade {@code full} rising {@code rise} blocks above the face. */
	private static float graded(float full, double rise) {
		if (rise <= 0.0) return 1.0f;
		if (rise >= 1.0) return full;
		return (float) (1.0 - (1.0 - full) * rise);
	}
}
