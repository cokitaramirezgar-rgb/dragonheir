package com.dragonheir.client;

import com.dragonheir.DragonHeirMod;
import com.dragonheir.data.DragonData;
import com.dragonheir.net.ActionPayload;
import com.dragonheir.net.ClientDragonState;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

public class ClientModEvents {
    public static final String CATEGORY = "key.categories.dragonheir";
    public static final KeyMapping TOGGLE_KEY = new KeyMapping("key.dragonheir.toggle",
            InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_R, CATEGORY);
    public static final KeyMapping BREATH_KEY = new KeyMapping("key.dragonheir.breath",
            InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_G, CATEGORY);

    @EventBusSubscriber(modid = DragonHeirMod.MODID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    public static class ModBus {
        @SubscribeEvent
        public static void registerKeys(RegisterKeyMappingsEvent event) {
            event.register(TOGGLE_KEY);
            event.register(BREATH_KEY);
        }

        @SubscribeEvent
        public static void registerGui(RegisterGuiLayersEvent event) {
            event.registerAboveAll(
                    ResourceLocation.fromNamespaceAndPath(DragonHeirMod.MODID, "chi_bar"),
                    ClientModEvents::renderChi);
        }
    }

    @EventBusSubscriber(modid = DragonHeirMod.MODID, value = Dist.CLIENT)
    public static class GameBus {
        @SubscribeEvent
        public static void onClientTick(ClientTickEvent.Post event) {
            while (TOGGLE_KEY.consumeClick()) {
                PacketDistributor.sendToServer(new ActionPayload(ActionPayload.TOGGLE));
            }
            while (BREATH_KEY.consumeClick()) {
                PacketDistributor.sendToServer(new ActionPayload(ActionPayload.BREATH));
            }
        }
    }

    private static void renderChi(GuiGraphics g, DeltaTracker dt) {
        if (!ClientDragonState.active()) return;
        int w = g.guiWidth();
        int h = g.guiHeight();
        int barW = 80;
        int x = w / 2 - barW / 2;
        int y = h - 62;
        int fill = barW * ClientDragonState.chi() / DragonData.MAX_CHI;
        g.fill(x - 1, y - 1, x + barW + 1, y + 5, 0xFF000000);
        g.fill(x, y, x + fill, y + 4, 0xFFE8742A);
    }
}
