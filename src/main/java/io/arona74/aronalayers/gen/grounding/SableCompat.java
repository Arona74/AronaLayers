package io.arona74.aronalayers.gen.grounding;

import io.arona74.aronalayers.gen.AronaLayersGen;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

/**
 * Finds the level behind Sable's {@code LevelAccelerator}, the view its physics reads blocks
 * through.
 *
 * <p>It is a plain BlockGetter, so nothing shows that it reads a server level, and on a chunk that
 * is not loaded it waits for that chunk to be generated. Sable also asks each state for its
 * collision once at BlockPos.ZERO, so the chunk waited for can be the one at the world's origin,
 * however far away the players are (seen as a 54 s freeze of the server thread).
 *
 * <p>By reflection: Sable is optional and has no API for this.
 */
final class SableCompat {
    private SableCompat() {}

    private static final String ACCELERATOR = "dev.ryanhcode.sable.util.LevelAccelerator";

    /** Per BlockGetter class, the field holding the level; {@link Lookup#NONE} for all but Sable's. */
    private static final ClassValue<Lookup> LOOKUPS = new ClassValue<>() {
        @Override
        protected Lookup computeValue(Class<?> type) {
            for (Class<?> c = type; c != null; c = c.getSuperclass()) {
                if (c.getName().equals(ACCELERATOR)) return new Lookup(true, levelField(c));
            }
            return Lookup.NONE;
        }
    };

    private record Lookup(boolean accelerator, Field level) {
        static final Lookup NONE = new Lookup(false, null);
    }

    /** By type, not by name: the class has one Level. */
    private static Field levelField(Class<?> accelerator) {
        try {
            for (Field field : accelerator.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers()) || !Level.class.isAssignableFrom(field.getType())) continue;
                field.setAccessible(true);
                return field;
            }
            AronaLayersGen.LOGGER.warn("[Sable] No level in {}: plants and trunks on layers keep their plain shapes in its physics", ACCELERATOR);
        } catch (RuntimeException | LinkageError e) {
            AronaLayersGen.LOGGER.warn("[Sable] Cannot read the level of {}: plants and trunks on layers keep their plain shapes in its physics", ACCELERATOR, e);
        }
        return null;
    }

    static boolean isAccelerator(BlockGetter view) {
        return LOOKUPS.get(view.getClass()).accelerator();
    }

    /** The level an accelerator reads, or null when it cannot be told. */
    static Level level(BlockGetter accelerator) {
        Field field = LOOKUPS.get(accelerator.getClass()).level();
        if (field == null) return null;
        try {
            return (Level) field.get(accelerator);
        } catch (IllegalAccessException e) {
            return null;
        }
    }
}
