package net.yezon.theabyss.devtest;

import com.mojang.serialization.Codec;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.StringTag;
import net.yezon.theabyss.TheabyssMod;
import net.yezon.theabyss.init.TheabyssModBlocks;
import net.yezon.theabyss.init.TheabyssModEntities;
import net.yezon.theabyss.init.TheabyssModItems;
import net.yezon.theabyss.platform.registries.DeferredRegister;

public final class RegistryAliasCheck {
    private RegistryAliasCheck() {
    }

    public static void verify() {
        verify(BuiltInRegistries.BLOCK, TheabyssModBlocks.REGISTRY, 25);
        verify(BuiltInRegistries.ITEM, TheabyssModItems.REGISTRY, 29);
        verify(BuiltInRegistries.ENTITY_TYPE, TheabyssModEntities.REGISTRY, 2);
        TheabyssMod.LOGGER.info("[ABYSS-CHECK] registry alias round trips passed");
    }

    private static <T> void verify(Registry<T> registry, DeferredRegister<T> declarations, int expected) {
        var aliases = declarations.getAliases();
        if (aliases.size() != expected) {
            throw new IllegalStateException(registry.key() + " expected " + expected + " aliases, found " + aliases.size());
        }
        Codec<T> codec = registry.byNameCodec();
        aliases.forEach((oldId, target) -> {
            T value = codec.parse(NbtOps.INSTANCE, StringTag.valueOf(oldId.toString())).getOrThrow();
            var encoded = codec.encodeStart(NbtOps.INSTANCE, value).getOrThrow();
            if (value != registry.getValue(oldId) || value != registry.getValue(target)
                || !encoded.equals(StringTag.valueOf(target.toString()))) {
                throw new IllegalStateException(registry.key() + " failed alias " + oldId + " -> " + target + ", wrote " + encoded);
            }
        });
    }
}
