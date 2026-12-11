package com.thirdwick.blockoverlay.config;

import cc.polyfrost.oneconfig.config.core.OneColor;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;

import java.io.File;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;

public class BlockOverlaySettingsStore {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private final File file;

    public BlockOverlaySettingsStore(File file) {
        this.file = file;
    }

    public Settings load() throws IOException {
        if (!file.isFile()) {
            return new Settings();
        }

        try (Reader reader = Files.newBufferedReader(file.toPath(), StandardCharsets.UTF_8)) {
            Settings settings = GSON.fromJson(reader, Settings.class);
            if (settings == null) {
                throw new IOException("Block overlay settings file is empty.");
            }
            settings.normalize();
            return settings;
        } catch (JsonParseException | IllegalStateException exception) {
            throw new IOException("Could not parse block overlay settings.", exception);
        }
    }

    public void save(Settings settings) throws IOException {
        File parent = file.getParentFile();
        if (parent != null && !parent.isDirectory() && !parent.mkdirs() && !parent.isDirectory()) {
            throw new IOException("Could not create settings directory: " + parent);
        }

        File temporaryFile = new File(parent, file.getName() + ".tmp");
        try {
            try (Writer writer = Files.newBufferedWriter(temporaryFile.toPath(), StandardCharsets.UTF_8)) {
                GSON.toJson(settings, writer);
            }
            try {
                Files.move(temporaryFile.toPath(), file.toPath(), StandardCopyOption.REPLACE_EXISTING,
                        StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException exception) {
                Files.move(temporaryFile.toPath(), file.toPath(), StandardCopyOption.REPLACE_EXISTING);
            }
        } finally {
            Files.deleteIfExists(temporaryFile.toPath());
        }
    }

    public static final class Settings {
        public boolean enabled = true;
        public int outlineColorSource;
        public int color;
        public OneColor customOutlineColor = new OneColor(0, 255, 255);
        public float thickness = 2f;
        public int shape;
        public boolean fillEnabled;
        public OneColor fillColor = new OneColor(0, 255, 255, 64);

        private void normalize() {
            outlineColorSource = clamp(outlineColorSource, 0, 1);
            color = clamp(color, 0, 4);
            if (customOutlineColor == null) {
                customOutlineColor = new OneColor(0, 255, 255);
            }
            if (Float.isNaN(thickness) || Float.isInfinite(thickness)) {
                thickness = 2f;
            }
            thickness = Math.max(1f, Math.min(5f, thickness));
            shape = clamp(shape, 0, 2);
            if (fillColor == null) {
                fillColor = new OneColor(0, 255, 255, 64);
            }
        }

        private static int clamp(int value, int min, int max) {
            return Math.max(min, Math.min(max, value));
        }
    }
}
