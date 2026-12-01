package io.arona74.aronalayers.gen;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import io.arona74.aronalayers.gen.config.ConfigFiles;

import com.google.gson.JsonArray;
import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Utility class for loading mapping configurations from JSON files
 */
public class ConfigLoader {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path CONFIG_DIR = ConfigFiles.DIR;

    /**
     * Load mappings from a JSON config file.
     * First tries to load from the config directory, then falls back to resources.
     * @param configFileName The name of the config file (e.g., "al_block_mappings.json")
     * @return Map of vanilla block IDs to layer block IDs
     */
    public static Map<String, String> loadMappings(String configFileName) {
        Map<String, String> mappings = new HashMap<>();

        // First try to load from external config directory
        Path externalConfigPath = CONFIG_DIR.resolve(configFileName);
        if (Files.exists(externalConfigPath)) {
            try {
                addModdedDefaults(externalConfigPath, configFileName, "mappings");
                mappings = loadMappingsFromFile(externalConfigPath);
                AronaLayersGen.LOGGER.info("Loaded mappings from external config: {}", externalConfigPath);
                return mappings;
            } catch (IOException e) {
                AronaLayersGen.LOGGER.error("Failed to load external config file: {}", externalConfigPath, e);
            }
        }

        // Fall back to resource file
        try {
            mappings = loadMappingsFromResource(configFileName);
            AronaLayersGen.LOGGER.info("Loaded mappings from resource: {}", configFileName);

            // Create external config file for user customization
            createExternalConfig(configFileName, mappings);
        } catch (IOException e) {
            AronaLayersGen.LOGGER.error("Failed to load resource config file: {}", configFileName, e);
        }

        return mappings;
    }

    /** Key of the list, in a config file, of the other mods' default entries already added to it. */
    private static final String ADDED_KEY = "_added_mod_defaults";

    /**
     * Adds to an existing config file the default entries for other mods' blocks (ids outside
     * minecraft:) that a newer version of this mod ships and the file lacks, so that support for
     * a new mod reaches players who already have the file. Each one is added once: the ids added
     * (present or added) are listed in the file, and an entry the player deletes afterwards stays deleted.
     *
     * @param section "mappings" (an object of id to layer id) or "plants" (an array of ids)
     */
    public static void addModdedDefaults(String configFileName, String section) {
        Path file = CONFIG_DIR.resolve(configFileName);
        if (Files.exists(file)) {
            addModdedDefaults(file, configFileName, section);
        }
    }

    private static void addModdedDefaults(Path file, String resourceName, String section) {
        try {
            JsonObject defaults;
            InputStream inputStream = ConfigLoader.class.getClassLoader().getResourceAsStream(resourceName);
            if (inputStream == null) {
                return;
            }
            try (Reader reader = new InputStreamReader(inputStream)) {
                defaults = GSON.fromJson(reader, JsonObject.class);
            }

            JsonObject root;
            try (Reader reader = Files.newBufferedReader(file)) {
                root = GSON.fromJson(reader, JsonObject.class);
            }
            if (root == null || defaults == null || !defaults.has(section)) {
                return;
            }

            JsonArray added = root.has(ADDED_KEY) && root.get(ADDED_KEY).isJsonArray() ? root.getAsJsonArray(ADDED_KEY) : new JsonArray();
            java.util.Set<String> alreadyAdded = new java.util.HashSet<>();
            added.forEach(element -> alreadyAdded.add(element.getAsString()));
            // Other mods' default ids this file had not seen yet, and those of them it lacked.
            List<String> seenIds = new ArrayList<>();
            List<String> newIds = new ArrayList<>();

            if (section.equals("mappings")) {
                // Files written by older versions may lack the object: then they had no mappings to keep.
                JsonObject mappings = root.has("mappings") && root.get("mappings").isJsonObject() ? root.getAsJsonObject("mappings") : null;
                if (mappings == null) {
                    return;
                }
                for (Map.Entry<String, com.google.gson.JsonElement> entry : defaults.getAsJsonObject("mappings").entrySet()) {
                    String id = entry.getKey();
                    if (!id.startsWith("minecraft:") && !alreadyAdded.contains(id)) {
                        seenIds.add(id);
                        if (!mappings.has(id)) {
                            mappings.add(id, entry.getValue());
                            newIds.add(id);
                        }
                    }
                }
            } else {
                // A plant file written by an older version holds a "mappings" object whose keys are
                // the plants (see PlantMappingRegistry): new plants go in as keys there.
                JsonArray plants = root.has("plants") && root.get("plants").isJsonArray() ? root.getAsJsonArray("plants") : null;
                JsonObject oldFormat = plants == null && root.has("mappings") && root.get("mappings").isJsonObject() ? root.getAsJsonObject("mappings") : null;
                if (plants == null && oldFormat == null) {
                    return;
                }
                java.util.Set<String> present = new java.util.HashSet<>();
                if (plants != null) {
                    plants.forEach(element -> present.add(element.getAsString()));
                } else {
                    present.addAll(oldFormat.keySet());
                }
                for (com.google.gson.JsonElement element : defaults.getAsJsonArray("plants")) {
                    String id = element.getAsString();
                    if (!id.startsWith("minecraft:") && !alreadyAdded.contains(id)) {
                        seenIds.add(id);
                        if (!present.contains(id)) {
                            if (plants != null) {
                                plants.add(id);
                            } else {
                                oldFormat.addProperty(id, id);
                            }
                            newIds.add(id);
                        }
                    }
                }
            }

            if (seenIds.isEmpty()) {
                return;
            }

            seenIds.forEach(added::add);
            root.add(ADDED_KEY, added);
            try (Writer writer = Files.newBufferedWriter(file)) {
                GSON.toJson(root, writer);
            }
            if (!newIds.isEmpty()) {
                AronaLayersGen.LOGGER.info("Added {} new default entries for other mods' blocks to {}", newIds.size(), file);
            }
        } catch (IOException | RuntimeException e) {
            AronaLayersGen.LOGGER.error("Could not add the new default entries to {}", file, e);
        }
    }

    private static Map<String, String> loadMappingsFromFile(Path filePath) throws IOException {
        try (Reader reader = Files.newBufferedReader(filePath)) {
            return parseMappingsJson(reader);
        }
    }

    private static Map<String, String> loadMappingsFromResource(String resourceName) throws IOException {
        InputStream inputStream = ConfigLoader.class.getClassLoader().getResourceAsStream(resourceName);
        if (inputStream == null) {
            throw new IOException("Resource not found: " + resourceName);
        }

        try (Reader reader = new InputStreamReader(inputStream)) {
            return parseMappingsJson(reader);
        }
    }

    private static Map<String, String> parseMappingsJson(Reader reader) {
        Map<String, String> mappings = new HashMap<>();

        JsonObject root = GSON.fromJson(reader, JsonObject.class);
        if (root.has("mappings")) {
            JsonObject mappingsObj = root.getAsJsonObject("mappings");
            for (String key : mappingsObj.keySet()) {
                var val = mappingsObj.get(key);
                mappings.put(key, val.isJsonNull() ? null : currentId(val.getAsString()));
            }
        }

        return mappings;
    }

    /**
     * The three layer blocks of the former generator mod are now this mod's; a mappings file
     * imported from its config folder still names them by their old ids.
     */
    private static String currentId(String id) {
        return id.startsWith(ConfigFiles.OLD_NAMESPACE) ? "aronalayers:" + id.substring(ConfigFiles.OLD_NAMESPACE.length()) : id;
    }

    private static void createExternalConfig(String configFileName, Map<String, String> defaultMappings) {
        try {
            if (!Files.exists(CONFIG_DIR)) {
                Files.createDirectories(CONFIG_DIR);
                AronaLayersGen.LOGGER.info("Created config directory: {}", CONFIG_DIR);
            }

            Path configPath = CONFIG_DIR.resolve(configFileName);

            if (!Files.exists(configPath)) {
                JsonObject root = new JsonObject();
                root.addProperty("_comment",
                    "This file can be edited to customize mappings. Changes will be loaded on next startup.");

                JsonObject mappingsObj = new JsonObject();
                for (Map.Entry<String, String> entry : defaultMappings.entrySet()) {
                    mappingsObj.addProperty(entry.getKey(), entry.getValue());
                }
                root.add("mappings", mappingsObj);

                try (Writer writer = Files.newBufferedWriter(configPath)) {
                    GSON.toJson(root, writer);
                }

                AronaLayersGen.LOGGER.info("Created default config file: {}", configPath);
            }
        } catch (IOException e) {
            AronaLayersGen.LOGGER.error("Failed to create external config file", e);
        }
    }

    /**
     * Load a list of block IDs from a JSON file with a top-level "blocks" array.
     * First tries the external config directory, then falls back to resources.
     * @param configFileName The name of the config file (e.g., "structure_elevation_blocks.json")
     * @return List of block ID strings (e.g., "minecraft:grass_block")
     */
    public static List<String> loadBlockList(String configFileName) {
        // Try external config directory first
        Path externalConfigPath = CONFIG_DIR.resolve(configFileName);
        if (Files.exists(externalConfigPath)) {
            try (Reader reader = Files.newBufferedReader(externalConfigPath)) {
                List<String> result = parseBlockListJson(reader);
                AronaLayersGen.LOGGER.info("Loaded block list from external config: {}", externalConfigPath);
                return result;
            } catch (IOException e) {
                AronaLayersGen.LOGGER.error("Failed to load external config file: {}", externalConfigPath, e);
            }
        }

        // Fall back to resource
        try {
            InputStream inputStream = ConfigLoader.class.getClassLoader().getResourceAsStream(configFileName);
            if (inputStream == null) {
                AronaLayersGen.LOGGER.warn("Block list resource not found: {}", configFileName);
                return new ArrayList<>();
            }
            try (Reader reader = new InputStreamReader(inputStream)) {
                List<String> result = parseBlockListJson(reader);
                AronaLayersGen.LOGGER.info("Loaded block list from resource: {}", configFileName);
                // Copy to external config for user customization
                copyResourceToExternalConfig(configFileName);
                return result;
            }
        } catch (IOException e) {
            AronaLayersGen.LOGGER.error("Failed to load block list resource: {}", configFileName, e);
        }
        return new ArrayList<>();
    }

    private static List<String> parseBlockListJson(Reader reader) {
        List<String> list = new ArrayList<>();
        JsonObject root = GSON.fromJson(reader, JsonObject.class);
        if (root != null && root.has("blocks")) {
            JsonArray arr = root.getAsJsonArray("blocks");
            for (var elem : arr) {
                if (!elem.isJsonNull()) {
                    list.add(elem.getAsString());
                }
            }
        }
        return list;
    }

    private static void copyResourceToExternalConfig(String configFileName) {
        try {
            if (!Files.exists(CONFIG_DIR)) {
                Files.createDirectories(CONFIG_DIR);
            }
            Path configPath = CONFIG_DIR.resolve(configFileName);
            if (!Files.exists(configPath)) {
                InputStream inputStream = ConfigLoader.class.getClassLoader().getResourceAsStream(configFileName);
                if (inputStream != null) {
                    Files.copy(inputStream, configPath);
                    AronaLayersGen.LOGGER.info("Created default config file: {}", configPath);
                }
            }
        } catch (IOException e) {
            AronaLayersGen.LOGGER.error("Failed to copy resource config to external: {}", configFileName, e);
        }
    }

    /**
     * Load a raw JsonObject from a config file.
     * First tries the external config directory, then falls back to resources.
     */
    public static JsonObject loadJsonObject(String configFileName) {
        Path externalConfigPath = CONFIG_DIR.resolve(configFileName);
        if (Files.exists(externalConfigPath)) {
            try (Reader reader = Files.newBufferedReader(externalConfigPath)) {
                AronaLayersGen.LOGGER.info("Loaded JSON from external config: {}", externalConfigPath);
                return GSON.fromJson(reader, JsonObject.class);
            } catch (IOException e) {
                AronaLayersGen.LOGGER.error("Failed to load external config file: {}", externalConfigPath, e);
            }
        }

        try {
            InputStream inputStream = ConfigLoader.class.getClassLoader().getResourceAsStream(configFileName);
            if (inputStream == null) {
                AronaLayersGen.LOGGER.warn("JSON resource not found: {}", configFileName);
                return new JsonObject();
            }
            try (Reader reader = new InputStreamReader(inputStream)) {
                AronaLayersGen.LOGGER.info("Loaded JSON from resource: {}", configFileName);
                copyResourceToExternalConfig(configFileName);
                return GSON.fromJson(reader, JsonObject.class);
            }
        } catch (IOException e) {
            AronaLayersGen.LOGGER.error("Failed to load JSON resource: {}", configFileName, e);
        }
        return new JsonObject();
    }

    public static void saveMappings(String configFileName, Map<String, String> mappings) throws IOException {
        if (!Files.exists(CONFIG_DIR)) {
            Files.createDirectories(CONFIG_DIR);
        }

        Path configPath = CONFIG_DIR.resolve(configFileName);

        JsonObject root = new JsonObject();
        root.addProperty("_comment",
            "This file can be edited to customize mappings. Changes will be loaded on next startup.");

        JsonObject mappingsObj = new JsonObject();
        for (Map.Entry<String, String> entry : mappings.entrySet()) {
            mappingsObj.addProperty(entry.getKey(), entry.getValue());
        }
        root.add("mappings", mappingsObj);

        try (Writer writer = Files.newBufferedWriter(configPath)) {
            GSON.toJson(root, writer);
        }

        AronaLayersGen.LOGGER.info("Saved mappings to config file: {}", configPath);
    }
}
