package com.thirdwick.blockoverlay;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraft.client.Minecraft;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import com.thirdwick.blockoverlay.config.BlockOverlayConfig;
import com.thirdwick.blockoverlay.config.BlockOverlaySettingsStore;
import com.thirdwick.blockoverlay.render.BlockOverlayRenderer;

import java.io.File;
import java.io.IOException;

@Mod(modid = BlockOverlayMod.MOD_ID, name = BlockOverlayMod.NAME, version = BlockOverlayMod.VERSION, clientSideOnly = true)
public class BlockOverlayMod {
    public static final String MOD_ID = "@ID@";
    public static final String NAME = "@NAME@";
    public static final String VERSION = "@VER@";

    public static final Logger LOGGER = LogManager.getLogger(NAME);

    public static BlockOverlayConfig config;

    @Mod.EventHandler
    public void onInitialize(FMLInitializationEvent event) {
        BlockOverlaySettingsStore settingsStore = new BlockOverlaySettingsStore(
                new File(Minecraft.getMinecraft().mcDataDir, "config/blockoverlay-settings.json"));
        BlockOverlaySettingsStore.Settings settings;
        try {
            settings = settingsStore.load();
        } catch (IOException exception) {
            LOGGER.error("Could not load block overlay settings; using defaults.", exception);
            settings = new BlockOverlaySettingsStore.Settings();
        }

        config = new BlockOverlayConfig(settingsStore, settings);
        MinecraftForge.EVENT_BUS.register(new BlockOverlayRenderer());
    }
}
