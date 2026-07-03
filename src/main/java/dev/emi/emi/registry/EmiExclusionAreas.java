package dev.emi.emi.registry;

import java.util.List;

import dev.emi.emi.api.widget.Bounds;
import dev.emi.emi.screen.EmiScreenBase;

/**
 * v1 STUB. The real version queries registered exclusion-area providers (other mods' GUIs reserving
 * screen space). v1 returns an empty list so EMI's panels use the whole screen.
 */
public class EmiExclusionAreas {

	public static List<Bounds> getExclusion(EmiScreenBase base) {
		return List.of();
	}
}
