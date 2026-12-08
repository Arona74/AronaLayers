package io.arona74.aronalayers.client.mixin;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import io.arona74.aronalayers.gen.platform.Platform;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

/**
 * Adds the mixins aimed at Sodium's classes only when Sodium is installed, so Mixin does not look
 * for them (and warn) when it is not.
 */
public class ClientMixinPlugin implements IMixinConfigPlugin {

	@Override
	public List<String> getMixins() {
		List<String> mixins = new ArrayList<>();
		if (Platform.isModLoaded("sodium")) {
			mixins.add("SodiumLightDataAccessMixin");
			mixins.add("SodiumAoFaceDataMixin");
		}
		return mixins;
	}

	@Override public void onLoad(String mixinPackage) {}
	@Override public String getRefMapperConfig() { return null; }
	@Override public boolean shouldApplyMixin(String targetClassName, String mixinClassName) { return true; }
	@Override public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {}
	@Override public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {}
	@Override public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {}
}
