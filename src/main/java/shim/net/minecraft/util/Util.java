package shim.net.minecraft.util;

import java.util.Locale;

/**
 * Backport shim for {@code net.minecraft.util.Util}. EMI uses {@code getOperatingSystem()} to pick how
 * to open the config file location. (1.12.2 has {@code Util.getOSType()} with a different enum; we
 * provide the modern shape EMI expects.)
 */
public final class Util {
    public enum OperatingSystem {
        LINUX,
        SOLARIS,
        WINDOWS,
        OSX,
        UNKNOWN
    }

    private Util() {}

    public static OperatingSystem getOperatingSystem() {
        String os = System.getProperty("os.name", "").toLowerCase(Locale.ROOT);
        if (os.contains("win")) {
            return OperatingSystem.WINDOWS;
        }
        if (os.contains("mac")) {
            return OperatingSystem.OSX;
        }
        if (os.contains("solaris") || os.contains("sunos")) {
            return OperatingSystem.SOLARIS;
        }
        if (os.contains("linux") || os.contains("unix")) {
            return OperatingSystem.LINUX;
        }
        return OperatingSystem.UNKNOWN;
    }
}
