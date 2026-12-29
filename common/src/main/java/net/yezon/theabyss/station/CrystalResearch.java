package net.yezon.theabyss.station;

import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Function;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.yezon.theabyss.TheabyssMod;
import net.yezon.theabyss.network.TheabyssModVariables.PlayerVariables;

public final class CrystalResearch {
    public static final TagKey<Item> CRYSTAL_ORES_TAG = TagKey.create(
        Registries.ITEM, Identifier.fromNamespaceAndPath(TheabyssMod.MODID, "crystal_ores")
    );

    public record Crystal(String id, TagKey<Item> tag, Function<PlayerVariables, Boolean> known, BiConsumer<PlayerVariables, Boolean> set) {
        public boolean is(ItemStack stack) {
            return !stack.isEmpty() && stack.is(this.tag);
        }
    }

    private static TagKey<Item> researchTag(String id) {
        return TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(TheabyssMod.MODID, "crystal_research/" + id));
    }

    public static final List<Crystal> ALL = List.of(
        new Crystal("crimson", researchTag("crimson"), v -> v.CrimsonCrystalResearch, (v, b) -> v.CrimsonCrystalResearch = b),
        new Crystal("warped", researchTag("warped"), v -> v.WarpedCrystalResearch, (v, b) -> v.WarpedCrystalResearch = b),
        new Crystal("frost", researchTag("frost"), v -> v.FrostCrystalResearch, (v, b) -> v.FrostCrystalResearch = b),
        new Crystal("abyss", researchTag("abyss"), v -> v.AbyssCrystalResearch, (v, b) -> v.AbyssCrystalResearch = b),
        new Crystal("hollow", researchTag("hollow"), v -> v.HollowCrystalResearch, (v, b) -> v.HollowCrystalResearch = b),
        new Crystal("ender", researchTag("ender"), v -> v.EnderCrystalResearch, (v, b) -> v.EnderCrystalResearch = b),
        new Crystal("caverna", researchTag("caverna"), v -> v.CavernaCrystalResearch, (v, b) -> v.CavernaCrystalResearch = b),
        new Crystal("aurel", researchTag("aurel"), v -> v.AurelCrystalResearch, (v, b) -> v.AurelCrystalResearch = b)
    );

    private CrystalResearch() {
    }

    public static Crystal of(ItemStack stack) {
        for (Crystal c : ALL) {
            if (c.is(stack)) {
                return c;
            }
        }
        return null;
    }
}
