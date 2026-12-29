package net.yezon.theabyss.devtest;

import net.minecraft.client.Minecraft;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterClientCommandsEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.yezon.theabyss.client.debug.BiomeColors;
import net.yezon.theabyss.client.debug.DebugClientCommands;
import net.yezon.theabyss.client.debug.OreHighlighter;
import net.yezon.theabyss.client.fx.ScreenFx;

final class DebugClientEvents {
    private DebugClientEvents() {
    }

    static void install() {
        // The main mod has already selected its event bridge listeners by this point.
        ScreenFx.setFogSuppression(OreHighlighter::active);
        NeoForge.EVENT_BUS.addListener(RegisterClientCommandsEvent.class, event -> DebugClientCommands.register(event.getDispatcher()));
        NeoForge.EVENT_BUS.addListener(ClientPlayerNetworkEvent.LoggingIn.class, event -> BiomeColors.applySaved(Minecraft.getInstance()));
        NeoForge.EVENT_BUS.addListener(ClientPlayerNetworkEvent.LoggingOut.class, event -> OreHighlighter.reset());
        NeoForge.EVENT_BUS.addListener(ClientTickEvent.Post.class, event -> OreHighlighter.tick());
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, true, ViewportEvent.RenderFog.class, event -> {
            if (OreHighlighter.active()) {
                event.setNearPlaneDistance(OreHighlighter.FOG_NEAR);
                event.setFarPlaneDistance(OreHighlighter.FOG_FAR);
            }
        });
    }
}
