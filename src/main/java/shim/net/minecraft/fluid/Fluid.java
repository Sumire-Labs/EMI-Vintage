package shim.net.minecraft.fluid;

/**
 * Backport shim for {@code net.minecraft.fluid.Fluid}. Vanilla 1.12.2 has NO fluid registry — only
 * Forge's {@code net.minecraftforge.fluids.Fluid}/{@code FluidStack}. This is a placeholder type so
 * EMI's fluid ingredient code compiles; a Forge-fluid bridge is wired in a later phase (fluid support
 * is deferred for v1).
 */
public class Fluid {
}
