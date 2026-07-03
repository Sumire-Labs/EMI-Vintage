package dev.emi.emi.runtime;

import java.util.List;
import java.util.function.Predicate;

import com.google.common.collect.Lists;

import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.inventory.GuiContainer;

import dev.emi.emi.api.EmiApi;
import shim.net.minecraft.client.MinecraftClient;

/**
 * Ported from EMI 1.21. Back/forward navigation stack of recipe/BoM screens.
 *
 * <p>R2 dual-Screen: stores the REAL {@code net.minecraft.client.gui.GuiScreen} (the type of
 * {@code client.currentScreen}), not the shim {@code Screen}. R1: the "is a vanilla container screen"
 * test is {@code instanceof GuiContainer} (the 1.12.2 HandledScreen). {@code MinecraftClient.setScreen}
 * is the shim's {@code displayGuiScreen} bridge.
 *
 * <p>Hand-written port — do NOT let port-imports.ps1 overwrite it ($PROTECTED).
 */
public class EmiHistory {
	private static final List<GuiScreen> HISTORIES = Lists.newArrayList();
	private static final List<GuiScreen> FORWARD_HISTORIES = Lists.newArrayList();

	public static boolean isEmpty() {
		return HISTORIES.isEmpty();
	}

	public static boolean isForwardEmpty() {
		return FORWARD_HISTORIES.isEmpty();
	}

	public static void push(GuiScreen history) {
		HISTORIES.add(history);
		FORWARD_HISTORIES.clear();
	}

	public static void pop() {
		MinecraftClient client = MinecraftClient.getInstance();
		if (client.currentScreen instanceof GuiContainer) {
			clear();
			return;
		}
		int i = HISTORIES.size() - 1;
		GuiContainer screen = EmiApi.getHandledScreen();
		if (i >= 0) {
			GuiScreen popped = HISTORIES.remove(i);
			FORWARD_HISTORIES.add(client.currentScreen);
			client.setScreen(popped);
		} else if (screen != null) {
			client.setScreen(screen);
		}
	}

	public static void popUntil(Predicate<GuiScreen> predicate, GuiScreen otherwise) {
		MinecraftClient client = MinecraftClient.getInstance();
		while (!EmiHistory.isEmpty()) {
			EmiHistory.pop();
			if (predicate.test(MinecraftClient.getInstance().currentScreen)) {
				return;
			}
		}
		MinecraftClient.getInstance().setScreen(otherwise);
	}

	public static void forward() {
		MinecraftClient client = MinecraftClient.getInstance();
		int i = FORWARD_HISTORIES.size() - 1;
		if (i >= 0 && client.currentScreen != null) {
			GuiScreen popped = FORWARD_HISTORIES.remove(i);
			HISTORIES.add(client.currentScreen);
			client.setScreen(popped);
		}
	}

	public static void clear() {
		HISTORIES.clear();
		FORWARD_HISTORIES.clear();
	}
}
