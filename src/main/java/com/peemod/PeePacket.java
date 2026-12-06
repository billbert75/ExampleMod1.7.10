package com.peemod;

import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayerMP;

/** Empty packet: "this player is holding the pee key right now". */
public class PeePacket implements IMessage {

    @Override
    public void fromBytes(ByteBuf buf) {
    }

    @Override
    public void toBytes(ByteBuf buf) {
    }

    public static class Handler implements IMessageHandler<PeePacket, IMessage> {
        @Override
        public IMessage onMessage(PeePacket message, MessageContext ctx) {
            // Runs on the network thread, so only record the request here.
            // The actual spawning happens on the server thread in PeeTicker.
            EntityPlayerMP player = ctx.getServerHandler().playerEntity;
            PeeTicker.PEEING.put(player.getUniqueID(), player.ticksExisted);
            return null;
        }
    }
}
