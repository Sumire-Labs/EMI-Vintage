package shim.net.minecraft.client.util.math;

/**
 * Backport shim for {@code net.minecraft.client.util.math.Rect2i} — a small mutable rectangle used
 * by EMI exclusion areas / JEI bridge. No 1.12.2 analogue; pure value type.
 */
public class Rect2i {
    private int x;
    private int y;
    private int width;
    private int height;

    public Rect2i(int x, int y, int width, int height) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }

    public void setX(int x) {
        this.x = x;
    }

    public void setY(int y) {
        this.y = y;
    }

    public void setWidth(int width) {
        this.width = width;
    }

    public void setHeight(int height) {
        this.height = height;
    }

    public boolean contains(int px, int py) {
        return px >= x && px < x + width && py >= y && py < y + height;
    }

    @Override
    public String toString() {
        return "Rect2i[" + x + "," + y + " " + width + "x" + height + "]";
    }
}
