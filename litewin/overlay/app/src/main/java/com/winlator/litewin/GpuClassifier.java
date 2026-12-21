package com.winlator.litewin;

import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Pure Java (no Android deps): turns a GL_RENDERER string into a GpuInfo. */
public final class GpuClassifier {
    public enum Family { ADRENO, MALI, XCLIPSE, POWERVR, OTHER }

    public static final class GpuInfo {
        public final Family family;
        /** Adreno 740 -> 740, Mali-G610 -> 610, 0 if unknown or legacy (Mali-T). */
        public final int model;
        public final String raw;

        GpuInfo(Family family, int model, String raw) {
            this.family = family;
            this.model = model;
            this.raw = raw;
        }

        @Override public String toString() { return family + " " + model + " (" + raw + ")"; }
    }

    private static final Pattern ADRENO = Pattern.compile("adreno\\D*(\\d{3})");
    private static final Pattern MALI_G = Pattern.compile("(?:mali|immortalis)[- ]?g(\\d{2,3})");

    private GpuClassifier() {}

    public static GpuInfo classify(String renderer) {
        String raw = renderer == null ? "" : renderer.trim();
        String s = raw.toLowerCase(Locale.ROOT);

        Matcher m = ADRENO.matcher(s);
        if (m.find()) return new GpuInfo(Family.ADRENO, Integer.parseInt(m.group(1)), raw);
        if (s.contains("adreno")) return new GpuInfo(Family.ADRENO, 0, raw);

        m = MALI_G.matcher(s);
        if (m.find()) return new GpuInfo(Family.MALI, Integer.parseInt(m.group(1)), raw);
        if (s.contains("mali") || s.contains("immortalis")) return new GpuInfo(Family.MALI, 0, raw); // Mali-T / unknown

        if (s.contains("xclipse")) return new GpuInfo(Family.XCLIPSE, 0, raw);
        if (s.contains("powervr")) return new GpuInfo(Family.POWERVR, 0, raw);
        return new GpuInfo(Family.OTHER, 0, raw);
    }
}
