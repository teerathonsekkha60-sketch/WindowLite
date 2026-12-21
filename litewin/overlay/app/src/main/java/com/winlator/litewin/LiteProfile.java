package com.winlator.litewin;

import android.app.ActivityManager;
import android.content.Context;
import android.util.DisplayMetrics;

import com.winlator.core.GPUHelper;

/** Android glue: reads the real device, then delegates to the pure-Java ProfileResolver. */
public final class LiteProfile {
    private LiteProfile() {}

    public static ProfileResolver.Profile forThisDevice(Context context) {
        // GPUHelper caches GL_RENDERER in SharedPreferences, so this is cheap after the first call.
        GpuClassifier.GpuInfo gpu = GpuClassifier.classify(GPUHelper.glGetRenderer(context));

        ActivityManager.MemoryInfo mi = new ActivityManager.MemoryInfo();
        ActivityManager am = (ActivityManager) context.getSystemService(Context.ACTIVITY_SERVICE);
        if (am != null) am.getMemoryInfo(mi);
        int ramMb = (int) (mi.totalMem / (1024L * 1024L));

        DisplayMetrics dm = context.getResources().getDisplayMetrics();
        return ProfileResolver.resolve(gpu, ramMb,
                Math.max(dm.widthPixels, dm.heightPixels),
                Math.min(dm.widthPixels, dm.heightPixels));
    }
}
