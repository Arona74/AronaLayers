package io.arona74.aronalayers.datagen;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;

import com.google.common.hash.HashCode;
import com.google.common.hash.Hashing;
import com.google.common.hash.HashingOutputStream;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.stream.JsonWriter;

import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.util.GsonHelper;

/**
 * Wraps a datagen output so that every JSON file written with Fabric load conditions gets the
 * same conditions for NeoForge. The generated data is shared by both loaders, and each one only
 * reads its own key: {@code fabric:load_conditions} or {@code neoforge:conditions}.
 *
 * <p>Only the condition this mod uses is translated: {@code fabric:all_mods_loaded} becomes one
 * {@code neoforge:mod_loaded} per mod (NeoForge requires all of its conditions).
 */
final class NeoForgeConditionsOutput implements CachedOutput {
	private static final String FABRIC_KEY = "fabric:load_conditions";
	private static final String NEOFORGE_KEY = "neoforge:conditions";

	private final CachedOutput delegate;

	private NeoForgeConditionsOutput(CachedOutput delegate) {
		this.delegate = delegate;
	}

	static CachedOutput wrap(CachedOutput output) {
		return new NeoForgeConditionsOutput(output);
	}

	@Override
	public void writeIfNeeded(Path path, byte[] bytes, HashCode hash) throws IOException {
		if (!path.toString().endsWith(".json")) {
			delegate.writeIfNeeded(path, bytes, hash);
			return;
		}

		JsonElement json = JsonParser.parseReader(new InputStreamReader(new ByteArrayInputStream(bytes), StandardCharsets.UTF_8));

		if (!json.isJsonObject() || !json.getAsJsonObject().has(FABRIC_KEY)) {
			delegate.writeIfNeeded(path, bytes, hash);
			return;
		}

		JsonObject object = json.getAsJsonObject();
		JsonArray neoForgeConditions = new JsonArray();

		for (JsonElement element : object.getAsJsonArray(FABRIC_KEY)) {
			JsonObject condition = element.getAsJsonObject();
			String type = condition.get("condition").getAsString();

			if (!type.equals("fabric:all_mods_loaded")) {
				throw new IllegalStateException("No NeoForge equivalent for condition " + type + " in " + path);
			}

			for (JsonElement modId : condition.getAsJsonArray("values")) {
				JsonObject modLoaded = new JsonObject();
				modLoaded.addProperty("type", "neoforge:mod_loaded");
				modLoaded.add("modid", modId);
				neoForgeConditions.add(modLoaded);
			}
		}

		object.add(NEOFORGE_KEY, neoForgeConditions);

		// Written as DataProvider.saveStable writes JSON, so the files look like the others.
		ByteArrayOutputStream out = new ByteArrayOutputStream();
		HashingOutputStream hashing = new HashingOutputStream(Hashing.sha1(), out);

		try (JsonWriter writer = new JsonWriter(new OutputStreamWriter(hashing, StandardCharsets.UTF_8))) {
			writer.setSerializeNulls(false);
			writer.setIndent("  ");
			GsonHelper.writeValue(writer, object, DataProvider.KEY_COMPARATOR);
		}

		delegate.writeIfNeeded(path, out.toByteArray(), hashing.hash());
	}
}
