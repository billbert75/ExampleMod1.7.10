package com.peemod;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.Mod;
import cpw.mods.fml.common.Mod.EventHandler;
import cpw.mods.fml.common.SidedProxy;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.network.NetworkRegistry;
import cpw.mods.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import cpw.mods.fml.common.registry.EntityRegistry;
import cpw.mods.fml.relauncher.Side;
import net.minecraftforge.common.MinecraftForge;

@Mod(modid = PeeMod.MODID, name = "Pee Mod", version = "1.0")
public class PeeMod {
    public static final String MODID = "peemod";

    @Mod.Instance(MODID)
    public static PeeMod instance;

    @SidedProxy(clientSide = "com.peemod.ClientProxy", serverSide = "com.peemod.CommonProxy")
    public static CommonProxy proxy;

    public static SimpleNetworkWrapper network;

    @EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        network = NetworkRegistry.INSTANCE.newSimpleChannel(MODID);
        network.registerMessage(PeePacket.Handler.class, PeePacket.class, 0, Side.SERVER);

        // tiny yellow cube projectile
        EntityRegistry.registerModEntity(EntityPeeDrop.class, "PeeDrop", 0, this, 64, 1, true);

        // mob reactions (Forge bus) and the per-tick stream spawner (FML bus)
        MinecraftForge.EVENT_BUS.register(new PeeEvents());
        FMLCommonHandler.instance().bus().register(new PeeTicker());

        proxy.preInit();
    }
}
