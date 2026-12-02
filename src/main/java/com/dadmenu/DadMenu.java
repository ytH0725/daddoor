package com.dadmenu;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.loading.FMLEnvironment;
import org.slf4j.Logger;
import com.mojang.logging.LogUtils;

@Mod(DadMenu.MODID)
public class DadMenu {
    public static final String MODID = "dadmenu";
    public static final Logger LOG = LogUtils.getLogger();

    public DadMenu() {
        if (FMLEnvironment.dist == Dist.CLIENT) {
            ClientEvents.register();
        }
    }
}
