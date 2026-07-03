package jp.s12kuma01.emivintage.proxy;

import dev.emi.emi.registry.EmiStackList;
import dev.emi.emi.runtime.EmiReloadManager;
import jp.s12kuma01.emivintage.EmiVintage;
import net.minecraft.client.Minecraft;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

public class ClientProxy implements IProxy {

	@Override
	public void preInit(FMLPreInitializationEvent event) {
		EmiVintage.LOGGER.info("[EMI Vintage] ClientProxy active");
	}

	@Override
	public void init(FMLInitializationEvent event) {
		MinecraftForge.EVENT_BUS.register(this);
	}

	/**
	 * Build EMI's item index once the client has entered a world. Deferred to here (not load-complete)
	 * because the search bake reads item tooltips via {@code ItemStack.getTooltip(player, ...)}, which
	 * needs a non-null client player. Runs exactly once (guarded by {@link EmiReloadManager#built}).
	 */
	@SubscribeEvent
	public void onClientTick(TickEvent.ClientTickEvent event) {
		if (event.phase != TickEvent.Phase.END || EmiReloadManager.built) {
			return;
		}
		Minecraft mc = Minecraft.getMinecraft();
		if (mc.world == null || mc.player == null) {
			return;
		}
		try {
			EmiReloadManager.reload();
			EmiVintage.LOGGER.info("[EMI Vintage] Item index built: {} stacks ({} after filter)",
				EmiStackList.stacks.size(), EmiStackList.filteredStacks.size());
		} catch (Throwable t) {
			EmiReloadManager.built = true; // don't spin on failure
			EmiVintage.LOGGER.error("[EMI Vintage] Failed to build item index", t);
		}
	}
}
