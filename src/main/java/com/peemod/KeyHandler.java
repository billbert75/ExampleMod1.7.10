package com.peemod;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import net.minecraft.client.Minecraft;

/** Client side: while the key is held, tell the server every tick. */
public class KeyHandler {
    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;

        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null || mc.currentScreen != null) return;

        if (ClientProxy.peeKey.getIsKeyPressed()) {
            PeeMod.network.sendToServer(new PeePacket());
        }
    }
}
