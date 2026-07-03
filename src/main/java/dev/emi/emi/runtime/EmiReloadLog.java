package dev.emi.emi.runtime;

import java.util.List;

/**
 * v1 STUB. EMI's real EmiReloadLog accumulates reload warnings shown in a toast/log. v1 needs only the
 * fields/method the search bake references; warnings are dropped (no-op) until the reload backend lands.
 *
 * <p>Hand-written stub — do NOT let port-imports.ps1 overwrite it ($PROTECTED).
 */
public class EmiReloadLog {
	public static List<String> warnings = List.of();
	public static int warningCount = 0;

	public static void warn(String s) {
	}
}
