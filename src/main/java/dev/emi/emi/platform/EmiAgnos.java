package dev.emi.emi.platform;

import java.util.List;

import net.minecraft.item.ItemStack;

import shim.net.minecraft.client.gui.tooltip.TooltipComponent;

/**
 * v1 partial reimplementation of EMI's platform facade. EMI's upstream EmiAgnos is an abstract
 * delegate resolved per loader; here we collapse it to a single concrete Cleanroom impl and grow the
 * method set as subsystems need it (decision: hybrid package, single delegate). Methods are filled in
 * compile-error-driven; this is the stack-model slice.
 */
public class EmiAgnos {

	public static boolean isForge() {
		return true;
	}

	public static boolean isDevelopmentEnvironment() {
		return false;
	}

	public static java.nio.file.Path getConfigDirectory() {
		return net.minecraftforge.fml.common.Loader.instance().getConfigDir().toPath();
	}

	public static boolean canBatch(ItemStack stack) {
		// Non-batched immediate-mode rendering on 1.12.2; batching disabled for v1.
		return true;
	}

	public static List<TooltipComponent> getItemTooltip(ItemStack stack) {
		// Wrap the legacy 1.12.2 item tooltip lines into modern TooltipComponents. This is the component
		// source EMI's hover path (ItemEmiStack.getTooltip → renderCurrentTooltip) draws; without it the
		// overlay shows no item tooltip text. Mirrors the proven ItemEmiStack.getTooltipText() logic.
		net.minecraft.client.Minecraft mc = net.minecraft.client.Minecraft.getMinecraft();
		net.minecraft.client.util.ITooltipFlag flag = mc.gameSettings.advancedItemTooltips
			? net.minecraft.client.util.ITooltipFlag.TooltipFlags.ADVANCED
			: net.minecraft.client.util.ITooltipFlag.TooltipFlags.NORMAL;
		List<TooltipComponent> list = new java.util.ArrayList<>();
		for (String line : stack.getTooltip(mc.player, flag)) {
			list.add(TooltipComponent.of(dev.emi.emi.EmiPort.literal(line)));
		}
		return list;
	}

	public static String getModName(String namespace) {
		if (namespace.equals("minecraft")) {
			return "Minecraft";
		}
		net.minecraftforge.fml.common.ModContainer mod =
			net.minecraftforge.fml.common.Loader.instance().getIndexedModList().get(namespace);
		if (mod != null) {
			return mod.getName();
		}
		// Fallback: capitalize the namespace (mirrors EMI's behavior for unknown mod ids).
		if (namespace.isEmpty()) {
			return namespace;
		}
		return Character.toUpperCase(namespace.charAt(0)) + namespace.substring(1);
	}
}
