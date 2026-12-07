package com.directionalsens.config;

import com.directionalsens.DirectionalSensMod;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class DirectionalSensConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path CONFIG_PATH = FabricLoader.getInstance()
            .getConfigDir()
            .resolve("directionalsens.json");

    public static final double MIN_SENS = 0.10;
    public static final double MAX_SENS = 3.00;

    private static DirectionalSensConfig instance = new DirectionalSensConfig();

    public boolean enabled = true;
    public double horizontalSens = 1.00;
    public double diagonalSens = 1.00;
    public double verticalSens = 1.00;

    public static DirectionalSensConfig get() {
        return instance;
    }

    public static void load() {
        if (Files.exists(CONFIG_PATH)) {
            try {
                String json = Files.readString(CONFIG_PATH);
                DirectionalSensConfig loaded = GSON.fromJson(json, DirectionalSensConfig.class);
                if (loaded != null) {
                    loaded.clampAll();
                    instance = loaded;
                    return;
                }
            } catch (IOException e) {
                DirectionalSensMod.LOGGER.error("Failed to read config, using defaults", e);
            }
        }
        save();
    }

    public static void save() {
        instance.clampAll();
        try {
            Files.createDirectories(CONFIG_PATH.getParent());
            Files.writeString(CONFIG_PATH, GSON.toJson(instance));
        } catch (IOException e) {
            DirectionalSensMod.LOGGER.error("Failed to save config", e);
        }
    }

    public void clampAll() {
        horizontalSens = clamp(horizontalSens);
        diagonalSens = clamp(diagonalSens);
        verticalSens = clamp(verticalSens);
    }

    public void resetDefaults() {
        enabled = true;
        horizontalSens = 1.00;
        diagonalSens = 1.00;
        verticalSens = 1.00;
    }

    private static double clamp(double v) {
        return Math.max(MIN_SENS, Math.min(MAX_SENS, Math.round(v * 100.0) / 100.0));
    }

    /**
     * Smoothly interpolates sensitivity multiplier based on movement angle:
     * 0 deg = horizontalSens, 45 deg = diagonalSens, 90 deg = verticalSens.
     * Uses piecewise C1-smooth Hermite (smoothstep) interpolation so there are
     * no sudden jumps when crossing 45 degrees.
     */
    public double getMultiplierForAngle(double angleRadians) {
        if (!enabled) {
            return 1.0;
        }
        // Normalize angle in [0, pi/2] to u in [0, 1]
        double u = Math.max(0.0, Math.min(1.0, angleRadians / (Math.PI * 0.5)));
        if (u <= 0.5) {
            double t = u * 2.0;
            double s = t * t * (3.0 - 2.0 * t);
            return horizontalSens + (diagonalSens - horizontalSens) * s;
        } else {
            double t = (u - 0.5) * 2.0;
            double s = t * t * (3.0 - 2.0 * t);
            return diagonalSens + (verticalSens - diagonalSens) * s;
        }
    }

    public double[] apply(double dx, double dy) {
        if (!enabled || (dx == 0.0 && dy == 0.0)) {
            return new double[]{dx, dy};
        }
        double angle = Math.atan2(Math.abs(dy), Math.abs(dx));
        double mult = getMultiplierForAngle(angle);
        return new double[]{dx * mult, dy * mult};
    }
}
