package net.yezon.theabyss.station;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.world.Container;
import net.minecraft.world.Containers;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.Ingredient;
import net.yezon.theabyss.TheabyssMod;
import net.yezon.theabyss.platform.services.ServerHooks;
import org.jspecify.annotations.Nullable;

public final class StationEnergy {
    public static final TagKey<Item> ENERGY_TAG = TagKey.create(
        Registries.ITEM, Identifier.fromNamespaceAndPath(TheabyssMod.MODID, "is_loran_energy")
    );

    private StationEnergy() {
    }

    public static boolean isDefaultEnergy(ItemStack stack) {
        return !stack.isEmpty() && stack.is(ENERGY_TAG);
    }

    public static boolean isEnergy(ItemStack stack) {
        return isDefaultEnergy(stack);
    }

    public static boolean matches(ItemStack stack, @Nullable Ingredient required) {
        if (stack.isEmpty()) {
            return false;
        }
        return required != null ? required.test(stack) : isDefaultEnergy(stack);
    }

    public static boolean available(ItemStack energy) {
        return available(energy, null);
    }

    public static boolean available(ItemStack energy, @Nullable Ingredient required) {
        return isAvailable(matches(energy, required), energy.isDamageableItem(), energy.getCount(), energy.getDamageValue(), energy.getMaxDamage());
    }

    static boolean isAvailable(boolean matches, boolean damageable, int count, int damageValue, int maxDamage) {
        if (!matches) {
            return false;
        }
        if (damageable) {
            return count == 1 && maxDamage > 0 && damageValue < maxDamage;
        }
        return count >= 1;
    }

    public static int maxStackSize(ItemStack stack) {
        return maxStackSize(stack.isDamageableItem(), stack.getMaxStackSize());
    }

    static int maxStackSize(boolean damageable, int itemMaxStack) {
        return damageable ? 1 : itemMaxStack;
    }

    public static boolean canInsert(ItemStack existing, ItemStack incoming, boolean accepted) {
        return canInsert(
            existing.isEmpty(),
            existing.isDamageableItem(),
            existing.getCount(),
            existing.getMaxStackSize(),
            incoming.isEmpty(),
            incoming.isDamageableItem(),
            !existing.isEmpty() && !incoming.isEmpty() && ItemStack.isSameItemSameComponents(existing, incoming),
            accepted
        );
    }

    static boolean canInsert(
        boolean existingEmpty,
        boolean existingDamageable,
        int existingCount,
        int existingMaxStack,
        boolean incomingEmpty,
        boolean incomingDamageable,
        boolean sameItem,
        boolean accepted
    ) {
        if (!accepted || incomingEmpty) {
            return false;
        }
        if (existingEmpty) {
            return true;
        }
        if (existingDamageable || incomingDamageable) {
            return false;
        }
        return sameItem && existingCount < existingMaxStack;
    }

    public record ConsumptionPlan(int remainingCount, boolean placeRemainderInSlot, boolean dropRemainder) {
    }

    static ConsumptionPlan planConsumption(int currentCount, boolean hasRemainder) {
        if (currentCount <= 0) {
            return new ConsumptionPlan(0, false, false);
        }
        if (currentCount == 1) {
            return new ConsumptionPlan(0, hasRemainder, false);
        }
        return new ConsumptionPlan(currentCount - 1, false, hasRemainder);
    }

    public static boolean normalizeDamageableStack(ServerLevel level, BlockPos pos, Container container, int slot) {
        ItemStack energy = container.getItem(slot);
        if (energy.isDamageableItem() && energy.getCount() > 1) {
            ItemStack extra = energy.split(energy.getCount() - 1);
            Containers.dropItemStack(level, pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5, extra);
            return true;
        }
        return false;
    }

    public static ItemStack consumeOneStack(Container container, int slot, ItemStack remainder) {
        ItemStack stack = container.getItem(slot);
        ConsumptionPlan plan = planConsumption(stack.getCount(), !remainder.isEmpty());
        if (stack.isEmpty()) {
            return ItemStack.EMPTY;
        }
        if (plan.remainingCount() == 0) {
            container.setItem(slot, plan.placeRemainderInSlot() ? remainder : ItemStack.EMPTY);
        } else {
            stack.setCount(plan.remainingCount());
        }
        return plan.dropRemainder() ? remainder : ItemStack.EMPTY;
    }

    public static void consumeOne(ServerLevel level, @Nullable BlockPos pos, Container container, int slot) {
        ItemStack stack = container.getItem(slot);
        if (stack.isEmpty()) {
            return;
        }
        ItemStack remainder = craftingRemainder(stack);
        ItemStack leftover = consumeOneStack(container, slot, remainder);
        if (!leftover.isEmpty() && pos != null) {
            Containers.dropItemStack(level, pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5, leftover);
        }
    }

    public static void pay(ServerLevel level, Container container, int slot) {
        pay(level, null, container, slot, null);
    }

    public static void pay(ServerLevel level, @Nullable BlockPos pos, Container container, int slot, @Nullable Ingredient required) {
        ItemStack energy = container.getItem(slot);
        if (!available(energy, required)) {
            return;
        }
        if (energy.isDamageableItem()) {
            ItemStack remainder = craftingRemainder(energy);
            energy.hurtAndBreak(1, level, (ServerPlayer)null, broken -> {
            });
            container.setItem(slot, energy.isEmpty() ? remainder : energy);
        } else {
            consumeOne(level, pos, container, slot);
        }
    }

    private static ItemStack craftingRemainder(ItemStack stack) {
        ItemStackTemplate template = ServerHooks.get().getCraftingRemainder(stack);
        return template == null ? ItemStack.EMPTY : template.create();
    }

    public static float left(ItemStack energy) {
        return left(energy, isDefaultEnergy(energy));
    }

    public static float left(ItemStack energy, boolean accepted) {
        return leftFraction(
            accepted, energy.isEmpty(), energy.isDamageableItem(), energy.getDamageValue(), energy.getMaxDamage(), energy.getCount(), energy.getMaxStackSize()
        );
    }

    static float leftFraction(boolean accepted, boolean empty, boolean damageable, int damageValue, int maxDamage, int count, int maxStackSize) {
        if (!accepted || empty) {
            return 0.0F;
        }
        if (damageable) {
            return maxDamage <= 0 ? 0.0F : 1.0F - damageValue / (float)maxDamage;
        }
        return Mth.clamp(count / (float)Math.max(1, maxStackSize), 0.0F, 1.0F);
    }

    public static int usesLeft(ItemStack energy) {
        return usesLeft(energy, isDefaultEnergy(energy));
    }

    public static int usesLeft(ItemStack energy, boolean accepted) {
        return usesLeftCount(accepted, energy.isEmpty(), energy.isDamageableItem(), energy.getDamageValue(), energy.getMaxDamage(), energy.getCount());
    }

    static int usesLeftCount(boolean accepted, boolean empty, boolean damageable, int damageValue, int maxDamage, int count) {
        if (!accepted || empty) {
            return 0;
        }
        if (damageable) {
            return Math.max(0, maxDamage - damageValue);
        }
        return count;
    }
}
