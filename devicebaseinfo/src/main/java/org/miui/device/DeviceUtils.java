package org.miui.device;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;

/**
 * Lightweight standalone implementation of MIUI DeviceUtils required by Folme.
 */
public final class DeviceUtils {

    public static final int DEVICE_UNKNOWN = -1;
    public static final int DEVICE_PRIMARY = 0;
    public static final int DEVICE_MIDDLE = 1;
    public static final int DEVICE_HIGHEND = 2;

    private static volatile int sTotalRamGb = -1;

    private DeviceUtils() {
    }

    /**
     * Returns total device RAM in GB (best effort via /proc/meminfo, fallback 8 GB).
     */
    public static int getTotalRam() {
        if (sTotalRamGb > 0) {
            return sTotalRamGb;
        }
        int ramGb = 8;
        try (BufferedReader reader = new BufferedReader(new FileReader("/proc/meminfo"))) {
            String line = reader.readLine();
            if (line != null && line.startsWith("MemTotal:")) {
                String[] parts = line.trim().split("\\s+");
                if (parts.length >= 2) {
                    long kb = Long.parseLong(parts[1]);
                    ramGb = (int) Math.max(1, Math.round(kb / (1024.0 * 1024.0)));
                }
            }
        } catch (IOException | NumberFormatException ignored) {
            // Fallback to default 8 GB
        }
        sTotalRamGb = ramGb;
        return ramGb;
    }

    /**
     * Returns device performance tier.
     */
    public static int getDeviceLevel() {
        int ram = getTotalRam();
        if (ram >= 8) {
            return DEVICE_HIGHEND;
        } else if (ram >= 4) {
            return DEVICE_MIDDLE;
        }
        return DEVICE_PRIMARY;
    }

    public static boolean isMiuiLiteV2() {
        return false;
    }

    public static boolean isLiteV1StockPlus() {
        return false;
    }

    public static boolean isMiuiMiddle() {
        return false;
    }
}
