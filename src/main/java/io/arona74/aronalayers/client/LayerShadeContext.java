package io.arona74.aronalayers.client;

/**
 * The upward face vanilla's ambient occlusion is computing on this thread, if any. Set around
 * the face calculation and read where it looks up each sample's shade (see LayerShade).
 * Chunk meshes are built on several threads, hence the thread local.
 */
public final class LayerShadeContext {
	private static final ThreadLocal<LayerShadeContext> CURRENT = ThreadLocal.withInitial(LayerShadeContext::new);

	public boolean active;
	public double faceTop;
	public boolean layerFace;

	public static LayerShadeContext get() {
		return CURRENT.get();
	}
}
