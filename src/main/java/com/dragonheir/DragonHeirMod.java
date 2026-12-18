package com.dragonheir;

import com.dragonheir.data.ModAttachments;
import com.dragonheir.item.ModItems;
import com.dragonheir.logic.DragonLogic;
import com.dragonheir.net.ActionPayload;
import com.dragonheir.net.ClientDragonState;
import com.dragonheir.net.SyncPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.CreativeModeTabs;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

@Mod(DragonHeirMod.MODID)
public class DragonHeirMod {
    public static final String MODID = "dragonheir";

    public DragonHeirMod(IEventBus modBus) {
        ModItems.ITEMS.register(modBus);
        ModAttachments.ATTACHMENTS.register(modBus);
        modBus.addListener(this::registerPayloads);
        modBus.addListener(this::addCreative);
    }

    private void addCreative(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
            event.accept(ModItems.DRAGON_TALISMAN);
        }
    }

    private void registerPayloads(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar reg = event.registrar("1");
        reg.playToServer(ActionPayload.TYPE, ActionPayload.CODEC, (payload, ctx) -> {
            if (ctx.player() instanceof ServerPlayer sp) {
                switch (payload.action()) {
                    case ActionPayload.TOGGLE -> DragonLogic.toggle(sp);
                    case ActionPayload.BREATH -> DragonLogic.breathe(sp);
                    default -> { }
                }
            }
        });
        reg.playToClient(SyncPayload.TYPE, SyncPayload.CODEC,
                (payload, ctx) -> ClientDragonState.set(payload.active(), payload.chi()));
    }
}
