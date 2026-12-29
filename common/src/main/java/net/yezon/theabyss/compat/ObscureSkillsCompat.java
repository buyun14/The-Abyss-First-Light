package net.yezon.theabyss.compat;

import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.BiPredicate;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.yezon.theabyss.TheabyssMod;
import net.yezon.theabyss.platform.Platform;
import net.yezon.theabyss.platform.event.EventBusSubscriber;
import net.yezon.theabyss.platform.event.SubscribeEvent;
import net.yezon.theabyss.platform.event.entity.player.PlayerEvent;
import net.yezon.theabyss.util.RingMode;
import org.jspecify.annotations.Nullable;

@EventBusSubscriber(modid = TheabyssMod.MODID)
public final class ObscureSkillsCompat {
    public enum CastResult {
        NOT_SELECTED,
        CAST_SUCCEEDED,
        CAST_FAILED
    }

    public static final String MODID = "obscureskills";
    public static final int SLOTS = 2;
    private static final String API = "com.shinyflvres.obscureskills.api.ObscureSkillsApi";
    private static final Map<UUID, Integer> SELECTED = new HashMap<>();
    private static final Set<UUID> CAST_FAIL_WARNED = ConcurrentHashMap.newKeySet();
    private static @Nullable Boolean present;
    private static @Nullable Method castSpell;
    private static @Nullable Method cast;
    private static @Nullable Method addTargetFilter;
    private static boolean filtered;
    private static boolean filterWarned;

    private ObscureSkillsCompat() {
    }

    public static boolean present() {
        if (present == null) {
            boolean ok = false;
            try {
                if (Platform.get().isModLoaded(MODID)) {
                    Class<?> api = Class.forName(API);
                    castSpell = api.getMethod("castSpell", ServerPlayer.class, int.class);
                    cast = api.getMethod("cast", ServerPlayer.class, int.class);
                    addTargetFilter = api.getMethod("addTargetFilter", BiPredicate.class);
                    ok = true;
                }
            } catch (ReflectiveOperationException | LinkageError | RuntimeException e) {
                TheabyssMod.LOGGER.warn("Obscure Skills is installed, but its magic interface was not found", e);
            }
            present = ok;
        }
        return present;
    }

    private static void install() {
        if (filtered || !present()) {
            return;
        }
        BiPredicate<ServerPlayer, Entity> filter = (caster, target) -> !RingMode.spares(caster, target);
        try {
            addTargetFilter.invoke(null, filter);
            filtered = true;
        } catch (ReflectiveOperationException | RuntimeException e) {
            if (!filterWarned) {
                filterWarned = true;
                TheabyssMod.LOGGER.warn("Could not hand the ring mode to Obscure Skills", e);
            }
        }
    }

    static boolean installFilter(FilterState state, ThrowingRunnable registerAction, Runnable onFirstFailure) {
        if (state.filtered) {
            return true;
        }
        try {
            registerAction.run();
            state.filtered = true;
            return true;
        } catch (Exception e) {
            if (!state.warned) {
                state.warned = true;
                onFirstFailure.run();
            }
            return false;
        }
    }

    static final class FilterState {
        boolean filtered;
        boolean warned;
    }

    @FunctionalInterface
    interface ThrowingRunnable {
        void run() throws Exception;
    }

    public static @Nullable String spell(ServerPlayer player, int slot) {
        if (!present() || slot < 0 || slot >= SLOTS) {
            return null;
        }
        try {
            Object id = castSpell.invoke(null, player, slot);
            return id instanceof String text && !text.isBlank() ? text : null;
        } catch (ReflectiveOperationException | RuntimeException e) {
            TheabyssMod.LOGGER.warn("Could not read the Obscure Skills spell slot", e);
            return null;
        }
    }

    public static void select(ServerPlayer player, int slot) {
        if (slot < 0 || slot >= SLOTS || !present()) {
            SELECTED.remove(player.getUUID());
        } else {
            SELECTED.put(player.getUUID(), slot);
        }
    }

    public static int selected(ServerPlayer player) {
        if (!present()) {
            return -1;
        }
        Integer slot = SELECTED.get(player.getUUID());
        return slot == null || spell(player, slot) == null ? -1 : slot;
    }

    public static CastResult tryCastSelected(Player player) {
        if (!(player instanceof ServerPlayer caster)) {
            return CastResult.NOT_SELECTED;
        }
        int slot = selected(caster);
        if (slot < 0) {
            return CastResult.NOT_SELECTED;
        }
        install();
        UUID id = caster.getUUID();
        CastResult result = invokeCast(
            slot,
            () -> cast.invoke(null, caster, slot),
            () -> CAST_FAIL_WARNED.remove(id),
            e -> {
                TheabyssMod.LOGGER.warn("Casting Obscure Skills spell in slot {} failed", slot, e);
                if (CAST_FAIL_WARNED.add(id)) {
                    caster.sendOverlayMessage(Component.translatable("note.theabyss.obscure_skills_cast_failed"));
                }
            }
        );
        return result;
    }

    static CastResult invokeCast(int slot, ThrowingRunnable castAction, Runnable onSuccess, java.util.function.Consumer<Exception> onFailure) {
        if (slot < 0) {
            return CastResult.NOT_SELECTED;
        }
        try {
            castAction.run();
            onSuccess.run();
            return CastResult.CAST_SUCCEEDED;
        } catch (Exception e) {
            onFailure.accept(e);
            return CastResult.CAST_FAILED;
        }
    }

    public static boolean castSelected(Player player) {
        return tryCastSelected(player) == CastResult.CAST_SUCCEEDED;
    }

    public static boolean secondaryBlocked(ServerPlayer player) {
        if (selected(player) < 0) {
            return false;
        }
        player.sendOverlayMessage(Component.translatable("gauntlet.theabyss.no_second_spell"));
        return true;
    }

    @SubscribeEvent
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        install();
    }

    @SubscribeEvent
    public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        UUID id = event.getEntity().getUUID();
        SELECTED.remove(id);
        CAST_FAIL_WARNED.remove(id);
    }
}
