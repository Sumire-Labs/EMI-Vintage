package shim.net.fabricmc.api;

/**
 * Backport shim for Fabric's {@code net.fabricmc.api.EnvType}. EMI annotates client-only members with
 * {@code @Environment(EnvType.CLIENT)}; harmless on Forge (this mod is client-only anyway).
 */
public enum EnvType {
    CLIENT,
    SERVER
}
