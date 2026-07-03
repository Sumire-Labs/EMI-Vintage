package dev.emi.emi.screen;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.google.common.collect.Lists;

import dev.emi.emi.api.EmiScreenBoundsProvider;
import dev.emi.emi.api.widget.Bounds;
import dev.emi.emi.mixin.accessor.HandledScreenAccessor;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.inventory.GuiContainer;
import shim.net.minecraft.client.MinecraftClient;
import shim.net.minecraft.screen.ScreenHandler;

/**
 * 1.12.2 dual-Screen rule applied: "any screen" usages here are {@code GuiScreen} (the 1.12.2 base /
 * type of {@code currentScreen}), NOT the shim {@code Screen} that EMI's own screens extend. The
 * recipe-book offset + EMI's own RecipeScreen bounds branch are deferred for v1.
 *
 * <p>Hand-edited — do NOT let port-imports.ps1 overwrite it ($PROTECTED).
 */
public class EmiScreenBase {

	private static final Map<Class<?>, List<EmiScreenBoundsProvider<?>>> PROVIDERS_BY_CLASS = new HashMap<>();
	private static final List<EmiScreenBoundsProvider<GuiScreen>> GENERIC_PROVIDERS = new ArrayList<>();

	private final GuiScreen screen;
	private final Bounds bounds;

	private static final EmiScreenBase EMPTY = new EmiScreenBase(null, Bounds.EMPTY);

	private EmiScreenBase(GuiScreen screen, Bounds bounds) {
		this.screen = screen;
		this.bounds = bounds;
	}

	public GuiScreen screen() {
		return screen;
	}

	public Bounds bounds() {
		return bounds;
	}

	public boolean isEmpty() {
		return screen == null;
	}

	public static EmiScreenBase getCurrent() {
		MinecraftClient client = MinecraftClient.getInstance();
		return of(client.currentScreen);
	}

	public static <T extends GuiScreen> void addScreenBoundsProvider(Class<T> clazz, EmiScreenBoundsProvider<T> provider) {
		PROVIDERS_BY_CLASS.computeIfAbsent(clazz, k -> Lists.newArrayList()).add(provider);
	}

	public static void addGenericScreenBoundsProvider(EmiScreenBoundsProvider<GuiScreen> provider) {
		GENERIC_PROVIDERS.add(provider);
	}

	public static void clearScreenBoundsProviders() {
		PROVIDERS_BY_CLASS.clear();
		GENERIC_PROVIDERS.clear();
	}

	public static EmiScreenBase of(GuiScreen screen) {
		if (screen == null) {
			return EMPTY;
		}

		Class<?> screenClass = screen.getClass();
		List<EmiScreenBoundsProvider<?>> classProviders = PROVIDERS_BY_CLASS.get(screenClass);
		if (classProviders != null) {
			for (EmiScreenBoundsProvider<?> provider : classProviders) {
				@SuppressWarnings("unchecked")
				Bounds bounds = ((EmiScreenBoundsProvider<GuiScreen>) provider).getBounds(screen);
				if (bounds != null && !bounds.empty()) {
					return new EmiScreenBase(screen, bounds);
				}
			}
		}
		for (EmiScreenBoundsProvider<GuiScreen> provider : GENERIC_PROVIDERS) {
			Bounds bounds = provider.getBounds(screen);
			if (bounds != null && !bounds.empty()) {
				return new EmiScreenBase(screen, bounds);
			}
		}
		if (screen instanceof GuiContainer hs) {
			HandledScreenAccessor hsa = (HandledScreenAccessor) hs;
			ScreenHandler sh = new ScreenHandler(hs.inventorySlots);
			if (sh.slots != null && !sh.slots.isEmpty()) {
				// v1: recipe-book offset dropped (no RecipeBookProvider on 1.12.2 GuiContainer).
				Bounds bounds = new Bounds(hsa.getX(), hsa.getY(), hsa.getBackgroundWidth(), hsa.getBackgroundHeight());
				return new EmiScreenBase(screen, bounds);
			}
		}
		// v1: EMI's own RecipeScreen bounds branch deferred until the recipe screen is ported.
		return EMPTY;
	}
}
