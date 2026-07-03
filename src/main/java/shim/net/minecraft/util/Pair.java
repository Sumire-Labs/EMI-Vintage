package shim.net.minecraft.util;

/**
 * Backport shim for {@code net.minecraft.util.Pair} (absent in 1.12.2). EMI's
 * {@code EmiSearchWidget} stores a {@code List<Pair<Integer, Style>>} of syntax-highlight runs and reads
 * {@code getLeft()}/{@code getRight()}. Minimal immutable 2-tuple.
 */
public final class Pair<A, B> {
    private final A left;
    private final B right;

    public Pair(A left, B right) {
        this.left = left;
        this.right = right;
    }

    public static <A, B> Pair<A, B> of(A left, B right) {
        return new Pair<>(left, right);
    }

    public A getLeft() {
        return left;
    }

    public B getRight() {
        return right;
    }

    @Override
    public String toString() {
        return "Pair[" + left + ", " + right + "]";
    }
}
