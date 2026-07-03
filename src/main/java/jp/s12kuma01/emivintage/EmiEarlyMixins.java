package jp.s12kuma01.emivintage;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

import net.minecraftforge.fml.relauncher.IFMLLoadingPlugin;
import zone.rong.mixinbooter.IEarlyMixinLoader;

/**
 * Early-mixin coremod, modelled on retroEMI-Forge's {@code dev.emi.emi.mixin.REMIEarlyMixins}.
 *
 * <p>Registering our mixin configs through MixinBooter's {@link IEarlyMixinLoader} during the
 * coremod phase applies them BEFORE {@code Minecraft.<init>} runs item registration on the client
 * thread. The previous approach (Cleanroom's {@code crl.dev.mixin} system property in dev / the
 * {@code MixinConfigs} jar-manifest attribute in production) registered the configs late, so mixin
 * processing on the {@code [main]} thread overlapped item/{@code ItemStack} loading on the
 * {@code [Client thread]} and interfered with FML's {@code ItemStackTransformer}. That produced an
 * infinite {@code ItemStack.getItem} recursion (StackOverflowError) at boot. Early registration via
 * this coremod removes the overlap.
 *
 * <p>IMPORTANT: a coremod's {@link IFMLLoadingPlugin} is loaded by the base class loader very early,
 * before the transforming class loader is ready. This class must therefore reference ONLY FML,
 * MixinBooter and {@code java.*} types — never {@code net.minecraft.*} or any heavy mod class.
 */
@IFMLLoadingPlugin.Name("EMI Vintage Early Mixins")
@IFMLLoadingPlugin.MCVersion("1.12.2")
public class EmiEarlyMixins implements IFMLLoadingPlugin, IEarlyMixinLoader {

    @Override
    public List<String> getMixinConfigs() {
        return Arrays.asList(
                "emi-vintage.default.mixin.json",
                "emi-vintage.mod.mixin.json",
                "emi-vintage.emi.mixin.json"
        );
    }

    @Override
    public String[] getASMTransformerClass() {
        // Runs before FMLDeobfTweaker's FieldRedirectTransformers, injecting the getter that the
        // Cleanroom dev jar's ItemBlockSpecial lacks (see FieldRedirectFixTransformer). A mixin
        // cannot do this — the FieldRedirectTransformer throws on ItemBlockSpecial before mixins apply.
        return new String[] {
                "jp.s12kuma01.emivintage.coremod.FieldRedirectFixTransformer"
        };
    }

    @Override
    public String getModContainerClass() {
        return null;
    }

    @Override
    public String getSetupClass() {
        return null;
    }

    @Override
    public void injectData(Map<String, Object> data) {
    }

    @Override
    public String getAccessTransformerClass() {
        return null;
    }
}
