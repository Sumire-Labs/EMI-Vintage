package shim.net.minecraft.fluid;

/**
 * Backport shim for {@code net.minecraft.fluid.FlowableFluid}. Placeholder (see {@link Fluid}). EMI
 * checks {@code instanceof FlowableFluid} and reads {@code getStill()} when normalizing fluid stacks.
 */
public class FlowableFluid extends Fluid {
    public Fluid getStill() {
        return this;
    }
}
