package com.nta.swordback;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;

/** File cau hinh: .minecraft/config/swordback.json (sua xong khoi dong lai game). */
public class SwordBackConfig {
    public boolean enabled = true;

    // vi tri so voi than nguoi (don vi: khoi; y duong = di xuong, z duong = ra sau lung)
    public double offsetX = 0.0;
    public double offsetY = 0.32;
    public double offsetZ = 0.19;
    // xoay (do), ap dung theo thu tu X, Y, Z
    public double rotX = 0.0;
    public double rotY = 0.0;
    public double rotZ = 0.0;
    public double scale = 0.85;

    // hieu ung tay ra sau lay/cat kiem
    public int animationTicks = 8;
    public double armPitch = -3.4;   // radian
    public double armYaw = 0.0;
    public double armRoll = 0.25;

    private static SwordBackConfig instance;

    public static SwordBackConfig get() {
        if (instance == null) instance = load();
        return instance;
    }

    private static SwordBackConfig load() {
        Gson gson = new GsonBuilder().setPrettyPrinting().create();
        Path path = FabricLoader.getInstance().getConfigDir().resolve("swordback.json");
        try {
            if (Files.exists(path)) {
                try (Reader reader = Files.newBufferedReader(path)) {
                    SwordBackConfig loaded = gson.fromJson(reader, SwordBackConfig.class);
                    if (loaded != null) return loaded;
                }
            }
            SwordBackConfig fresh = new SwordBackConfig();
            Files.writeString(path, gson.toJson(fresh));
            return fresh;
        } catch (Exception e) {
            return new SwordBackConfig();
        }
    }
}
