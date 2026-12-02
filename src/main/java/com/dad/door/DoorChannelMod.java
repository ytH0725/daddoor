package com.dad.door;

import com.mojang.logging.LogUtils;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.api.distmarker.Dist;
import org.slf4j.Logger;

/**
 * Hold-to-open doors: right-click a door, hold still for 3 seconds while a ring fills
 * at the centre of the screen, then the door swings open.
 */
@Mod(DoorChannelMod.MODID)
public class DoorChannelMod {
    public static final String MODID = "dad_door";
    public static final Logger LOG = LogUtils.getLogger();

    public DoorChannelMod() {
        Net.register();
        ModSounds.SOUNDS.register(FMLJavaModLoadingContext.get().getModEventBus());
        if (FMLEnvironment.dist == Dist.CLIENT) {
            MinecraftForge.EVENT_BUS.register(new ClientHandler());
            MinecraftForge.EVENT_BUS.register(new TooltipHandler());
        }
        LOG.info("[dad_door] door channel ready");
    }
}
