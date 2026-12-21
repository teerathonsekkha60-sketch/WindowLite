import com.winlator.litewin.GpuClassifier;
import com.winlator.litewin.ProfileResolver;

/** Plain-JVM sanity check (no JUnit needed). Exits 1 on any failure. Run by the GitHub workflow. */
public class ProfileResolverCheck {
    static int failures = 0;

    static void chk(String renderer, int ramMb, String driver, String dx, int h) {
        GpuClassifier.GpuInfo g = GpuClassifier.classify(renderer);
        ProfileResolver.Profile p = ProfileResolver.resolve(g, ramMb, 2400, 1080);
        boolean ok = p.graphicsDriver.equals(driver) && p.dxWrapper.equals(dx) && p.height == h && p.width % 2 == 0;
        if (!ok) failures++;
        System.out.println((ok ? "OK   " : "FAIL ") + "'" + renderer + "' -> " + p);
    }

    public static void main(String[] a) {
        chk("Adreno (TM) 740", 12000, "turnip,gladio", "dxvk", 720);
        chk("Adreno (TM) 830", 16000, "turnip,gladio", "dxvk", 720);
        chk("Adreno (TM) 509", 4000, "vortek,gladio", "wined3d", 540);
        chk("Mali-G610 MC4", 8000, "vortek,gladio", "dxvk", 720);
        chk("Mali-G610 MC4", 4000, "vortek,gladio", "dxvk", 540);
        chk("Immortalis-G715 MC11", 12000, "vortek,gladio", "dxvk", 720);
        chk("Mali-G57 MC2", 6000, "vortek,gladio", "dxvk", 720);
        chk("Mali-G52 MC2", 6000, "vortek,gladio", "wined3d", 540);
        chk("Mali-G72 MP3", 6000, "vortek,gladio", "wined3d", 540);
        chk("Mali-T880", 4000, "vortek,gladio", "wined3d", 540);
        chk("Samsung Xclipse 920", 12000, "vortek,gladio", "dxvk", 720);
        chk("PowerVR Rogue GE8320", 3000, "vortek,gladio", "wined3d", 540);
        chk("", 6000, "vortek,gladio", "wined3d", 540);
        chk(null, 6000, "vortek,gladio", "wined3d", 540);
        if (failures > 0) { System.out.println(failures + " failure(s)"); System.exit(1); }
        System.out.println("all passed");
    }
}
