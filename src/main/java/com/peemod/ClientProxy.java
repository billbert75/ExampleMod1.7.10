package com.peemod;

import cpw.mods.fml.client.registry.ClientRegistry;
import cpw.mods.fml.client.registry.RenderingRegistry;
import cpw.mods.fml.common.FMLCommonHandler;
import net.minecraft.client.settings.KeyBinding;
import org.lwjgl.input.Keyboard;

public class ClientProxy extends CommonProxy {
    public static KeyBinding peeKey;

    @Override
    public void preInit() {
        peeKey = new KeyBinding("key.pee", Keyboard.KEY_P, "key.categories.peemod");
        ClientRegistry.registerKeyBinding(peeKey);

        RenderingRegistry.registerEntityRenderingHandler(EntityPeeDrop.class, new RenderPeeDrop());

        FMLCommonHandler.instance().bus().register(new KeyHandler());
    }
}
