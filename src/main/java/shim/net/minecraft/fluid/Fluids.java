package shim.net.minecraft.fluid;

/**
 * Backport shim for {@code net.minecraft.fluid.Fluids}. Placeholder constants so EMI's
 * {@code EmiStack.of(Fluid)} (which compares against {@link #EMPTY} and normalizes via
 * {@link FlowableFluid#getStill()}) compiles. Real fluids are bridged from Forge later.
 */
public final class Fluids {
    public static final Fluid EMPTY = new Fluid();
    public static final Fluid WATER = new FlowableFluid();
    public static final Fluid LAVA = new FlowableFluid();

    private Fluids() {}
}
