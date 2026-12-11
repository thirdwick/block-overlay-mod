package com.thirdwick.blockoverlay.config;

import cc.polyfrost.oneconfig.config.Config;
import cc.polyfrost.oneconfig.config.annotations.Color;
import cc.polyfrost.oneconfig.config.annotations.Dropdown;
import cc.polyfrost.oneconfig.config.annotations.Slider;
import cc.polyfrost.oneconfig.config.annotations.Switch;
import cc.polyfrost.oneconfig.config.core.OneColor;
import cc.polyfrost.oneconfig.config.data.Mod;
import cc.polyfrost.oneconfig.config.data.ModType;
import com.thirdwick.blockoverlay.BlockOverlayMod;

import java.io.IOException;

public class BlockOverlayConfig extends Config {
    @Switch(name = "Enabled")
    public transient boolean enabled = true;

    @Dropdown(name = "Outline color source", options = { "Preset", "Custom" })
    public transient int outlineColorSource;

    @Dropdown(name = "Preset outline color", options = { "Cyan", "Yellow", "Green", "Red", "White" })
    public transient int color;

    @Color(name = "Custom outline color", allowAlpha = false)
    public transient OneColor customOutlineColor = new OneColor(0, 255, 255);

    @Slider(name = "Outline thickness", min = 1f, max = 5f, step = 1)
    public transient float thickness = 2f;

    @Dropdown(name = "Block shape", options = { "Vanilla selection", "Collision shape (stairs)", "Full block" })
    public transient int shape;

    @Switch(name = "Fill block")
    public transient boolean fillEnabled;

    @Color(name = "Fill color", allowAlpha = true)
    public transient OneColor fillColor = new OneColor(0, 255, 255, 64);

    private final transient BlockOverlaySettingsStore settingsStore;

    public BlockOverlayConfig(BlockOverlaySettingsStore settingsStore, BlockOverlaySettingsStore.Settings settings) {
        super(new Mod(BlockOverlayMod.NAME, ModType.UTIL_QOL), BlockOverlayMod.MOD_ID + ".json");
        this.settingsStore = settingsStore;
        enabled = settings.enabled;
        outlineColorSource = settings.outlineColorSource;
        color = settings.color;
        customOutlineColor = settings.customOutlineColor;
        thickness = settings.thickness;
        shape = settings.shape;
        fillEnabled = settings.fillEnabled;
        fillColor = settings.fillColor;
        initialize();
        addSaveListener("enabled");
        addSaveListener("outlineColorSource");
        addSaveListener("color");
        addSaveListener("customOutlineColor");
        addSaveListener("thickness");
        addSaveListener("shape");
        addSaveListener("fillEnabled");
        addSaveListener("fillColor");
        saveSettings();
    }

    private void addSaveListener(String optionName) {
        addListener(optionName, new Runnable() {
            @Override
            public void run() {
                saveSettings();
            }
        });
    }

    private void saveSettings() {
        BlockOverlaySettingsStore.Settings settings = new BlockOverlaySettingsStore.Settings();
        settings.enabled = enabled;
        settings.outlineColorSource = outlineColorSource;
        settings.color = color;
        settings.customOutlineColor = customOutlineColor;
        settings.thickness = thickness;
        settings.shape = shape;
        settings.fillEnabled = fillEnabled;
        settings.fillColor = fillColor;
        try {
            settingsStore.save(settings);
        } catch (IOException exception) {
            BlockOverlayMod.LOGGER.error("Could not save block overlay settings.", exception);
        }
    }
}
