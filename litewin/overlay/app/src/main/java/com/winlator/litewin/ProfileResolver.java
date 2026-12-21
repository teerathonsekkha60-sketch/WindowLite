package com.winlator.litewin;

import com.winlator.litewin.GpuClassifier.GpuInfo;

/**
 * Pure Java (no Android deps, unit-testable on a plain JVM).
 * Maps GPU + RAM + screen shape to the defaults of a NEW container.
 *
 * Identifiers match com.winlator.container.GraphicsDrivers / DXWrappers in Winlator 11.x:
 * graphicsDriver is "<vulkan>,<opengl>", e.g. "vortek,gladio".
 */
public final class ProfileResolver {

    public static final class Profile {
        public final String graphicsDriver;
        public final String dxWrapper;
        public final int width, height;
        public final String note;

        Profile(String graphicsDriver, String dxWrapper, int width, int height, String note) {
            this.graphicsDriver = graphicsDriver;
            this.dxWrapper = dxWrapper;
            this.width = width;
            this.height = height;
            this.note = note;
        }

        public String screenSize() { return width + "x" + height; }

        @Override public String toString() { return graphicsDriver + " + " + dxWrapper + " @ " + screenSize() + " (" + note + ")"; }
    }

    // Mali Bifrost (G31/G51/G52/G71/G72/G76) and the old Mali-T series use WineD3D (OpenGL via Gladio).
    // Valhall and newer (G57/G68/G77/G78/G310/G510/G610/G710/G715/G720/G925, Immortalis) use DXVK via Vortek.
    // Community notes (ar37-rs/winlator_mali README) put the floor at G52 with driver r49+, or G57 and up;
    // we start DXVK at Valhall to stay conservative. Model numbers are NOT monotonic, so list Bifrost explicitly.
    private static final int[] MALI_BIFROST = {31, 51, 52, 71, 72, 76};

    private static boolean isMaliDxvkCapable(int model) {
        if (model == 0) return false; // Mali-T or unknown
        for (int b : MALI_BIFROST) if (b == model) return false;
        return true;
    }

    private ProfileResolver() {}

    public static Profile resolve(GpuInfo gpu, int ramMb, int screenLongPx, int screenShortPx) {
        String driver, dx, note;
        boolean strong;

        switch (gpu.family) {
            case ADRENO:
                if (gpu.model >= 600) {
                    driver = "turnip,gladio"; dx = "dxvk"; strong = true;
                    note = "Adreno 6xx+: Turnip + DXVK";
                } else {
                    driver = "vortek,gladio"; dx = "wined3d"; strong = false;
                    note = "Old Adreno: WineD3D";
                }
                break;
            case MALI:
                if (isMaliDxvkCapable(gpu.model)) {
                    driver = "vortek,gladio"; dx = "dxvk"; strong = true;
                    note = "Mali Valhall+: Vortek + DXVK";
                } else {
                    driver = "vortek,gladio"; dx = "wined3d"; strong = false;
                    note = "Older Mali: WineD3D (Gladio)";
                }
                break;
            case XCLIPSE:
                driver = "vortek,gladio"; dx = "dxvk"; strong = true;
                note = "Exynos Xclipse: Vortek + DXVK";
                break;
            default: // PowerVR / unknown
                driver = "vortek,gladio"; dx = "wined3d"; strong = false;
                note = "Unknown GPU: WineD3D (safest)";
                break;
        }

        int h = (ramMb < 4500 || !strong) ? 540 : 720;
        double aspect = screenShortPx > 0 ? (double) screenLongPx / screenShortPx : 16.0 / 9.0;
        if (aspect < 1.2 || aspect > 2.6) aspect = 16.0 / 9.0; // guard against odd/foldable reports
        int w = (int) (Math.round(h * aspect / 2.0) * 2);
        return new Profile(driver, dx, w, h, note);
    }
}
