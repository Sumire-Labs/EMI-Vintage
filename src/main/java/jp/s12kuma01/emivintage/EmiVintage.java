package jp.s12kuma01.emivintage;

import jp.s12kuma01.emivintage.proxy.IProxy;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.SidedProxy;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPostInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * EMI Vintage — backport of EMI (MC 1.21) to 1.12.2 / CleanroomLoader.
 *
 * <p>This {@code @Mod} class is only the thin Forge entry shell (under
 * {@code jp.s12kuma01.emivintage}); the actual EMI engine lives verbatim under
 * {@code dev.emi.emi.*} and will be booted from here in later phases.
 */
@Mod(modid = Reference.MOD_ID, name = Reference.MOD_NAME, version = Reference.VERSION,
        acceptedMinecraftVersions = "[1.12.2]", clientSideOnly = true)
public class EmiVintage {

    public static final Logger LOGGER = LogManager.getLogger(Reference.MOD_NAME);

    @SidedProxy(modId = Reference.MOD_ID,
            clientSide = "jp.s12kuma01.emivintage.proxy.ClientProxy",
            serverSide = "jp.s12kuma01.emivintage.proxy.CommonProxy")
    public static IProxy proxy;

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        LOGGER.info("[{}] preInit — EMI Vintage {} loading on CleanroomLoader 1.12.2", Reference.MOD_NAME, Reference.VERSION);
        proxy.preInit(event);
    }

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        proxy.init(event);
    }

    @Mod.EventHandler
    public void postInit(FMLPostInitializationEvent event) {
        proxy.postInit(event);
    }
}
