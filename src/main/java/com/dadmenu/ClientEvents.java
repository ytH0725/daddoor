package com.dadmenu;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.SubscribeEvent;

/** 只在客户端加载，避免服务端加载客户端类 */
public final class ClientEvents {
    public static void register() {
        MinecraftForge.EVENT_BUS.register(new ClientEvents());
    }

    @SubscribeEvent
    public void onScreenOpening(ScreenEvent.Opening event) {
        if (event.getScreen() instanceof TitleScreen && !(event.getScreen() instanceof DadTitleScreen)) {
            event.setNewScreen(new DadTitleScreen());
        }
    }

    public static Minecraft mc() {
        return Minecraft.getInstance();
    }
}
