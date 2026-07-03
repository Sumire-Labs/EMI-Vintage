package shim.net.minecraft.client.util;

import java.util.Objects;

import shim.net.minecraft.text.Text;

/**
 * Backport shim for {@code net.minecraft.client.util.InputUtil}. EMI uses GLFW-style key/mouse codes
 * for its keybind config ({@code Type.KEYSYM/MOUSE/SCANCODE.createFromCode(...)}, {@code UNKNOWN_KEY},
 * e.g. {@code EmiConfig.viewRecipes = GLFW.GLFW_KEY_R}).
 *
 * <p>BUT 1.12.2's {@code GuiScreen.keyTyped(char, int keyCode)} delivers LWJGL2
 * {@code org.lwjgl.input.Keyboard} codes (R = 19), NOT GLFW codes (R = 82). So the keycode that
 * reaches EMI's binds must be translated LWJGL2→GLFW once at the input boundary (see
 * {@link #lwjgl2ToGlfw(int)} — called from {@code EmiContainerMixin.emi$keyTyped}); otherwise
 * {@code EmiBind.matchesKey} compares 19 against 82 and no bind ever fires. Do NOT translate inside
 * {@link Type#createFromCode} — that path is shared by config (de)serialization and MOUSE/SCANCODE
 * keys and must stay in the GLFW namespace. Mouse buttons (0/1/2) already line up across LWJGL2/GLFW.
 * Actual key-press polling ({@link #isKeyPressed}) stays a conservative stub (EMI's modifier detection
 * routes through {@code GuiScreen} statics instead).
 */
public class InputUtil {

    // LWJGL2 org.lwjgl.input.Keyboard code -> GLFW keycode. Indexed by the LWJGL2 code; -1 = no mapping.
    private static final int[] LWJGL2_TO_GLFW = new int[256];
    // GLFW keycode -> LWJGL2 org.lwjgl.input.Keyboard code (reverse of LWJGL2_TO_GLFW). Indexed by the
    // GLFW code; -1 = no mapping. Sized to the largest GLFW code we map (GLFW_KEY_LAST is 348).
    private static final int[] GLFW_TO_LWJGL2 = new int[349];
    static {
        java.util.Arrays.fill(LWJGL2_TO_GLFW, -1);
        int[][] m = {
            {1, 256},                                                            // ESCAPE
            {2, 49}, {3, 50}, {4, 51}, {5, 52}, {6, 53}, {7, 54}, {8, 55}, {9, 56}, {10, 57}, {11, 48}, // 1..9 0
            {12, 45}, {13, 61}, {14, 259}, {15, 258},                            // MINUS EQUALS BACKSPACE TAB
            {16, 81}, {17, 87}, {18, 69}, {19, 82}, {20, 84}, {21, 89}, {22, 85}, {23, 73}, {24, 79}, {25, 80}, // Q W E R T Y U I O P
            {26, 91}, {27, 93}, {28, 257}, {29, 341},                            // LBRACKET RBRACKET ENTER LCONTROL
            {30, 65}, {31, 83}, {32, 68}, {33, 70}, {34, 71}, {35, 72}, {36, 74}, {37, 75}, {38, 76}, // A S D F G H J K L
            {39, 59}, {40, 39}, {41, 96}, {42, 340}, {43, 92},                   // SEMICOLON APOSTROPHE GRAVE LSHIFT BACKSLASH
            {44, 90}, {45, 88}, {46, 67}, {47, 86}, {48, 66}, {49, 78}, {50, 77}, // Z X C V B N M
            {51, 44}, {52, 46}, {53, 47}, {54, 344}, {55, 332}, {56, 342}, {57, 32}, {58, 280}, // COMMA PERIOD SLASH RSHIFT KP* LALT SPACE CAPS
            {59, 290}, {60, 291}, {61, 292}, {62, 293}, {63, 294}, {64, 295}, {65, 296}, {66, 297}, {67, 298}, {68, 299}, // F1..F10
            {69, 282}, {70, 281},                                                // NUMLOCK SCROLL
            {71, 327}, {72, 328}, {73, 329}, {74, 333}, {75, 324}, {76, 325}, {77, 326}, {78, 334}, {79, 321}, {80, 322}, {81, 323}, {82, 320}, {83, 330}, // numpad
            {87, 300}, {88, 301},                                                // F11 F12
            {156, 335}, {157, 345}, {181, 331}, {184, 346},                      // KP_ENTER RCONTROL KP_DIVIDE RALT
            {199, 268}, {200, 265}, {201, 266}, {203, 263}, {205, 262}, {207, 269}, {208, 264}, {209, 267}, {210, 260}, {211, 261}, // HOME UP PGUP LEFT RIGHT END DOWN PGDN INSERT DELETE
        };
        for (int[] p : m) {
            LWJGL2_TO_GLFW[p[0]] = p[1];
        }
        // Build the reverse map for the search field's navigation keys (see glfwToLwjgl2): the modern
        // TextFieldWidget API is GLFW, but 1.12.2's GuiTextField.textboxKeyTyped switches on LWJGL2 codes
        // (backspace=14, left=203, right=205, home=199, end=207, delete=211), so the keyCode must be
        // translated GLFW→LWJGL2 before it reaches the legacy field.
        java.util.Arrays.fill(GLFW_TO_LWJGL2, -1);
        for (int lwjgl2 = 0; lwjgl2 < LWJGL2_TO_GLFW.length; lwjgl2++) {
            int glfw = LWJGL2_TO_GLFW[lwjgl2];
            // "unset" sentinel here is -1 (the array was just filled with -1), NOT 0 — guarding on == 0
            // never fired after the fill, so the whole reverse map stayed -1 and EVERY navigation key
            // (backspace=259→14, delete=261→211, left/right/home/end) translated to -1 and hit the
            // textboxKeyTyped default branch as a no-op: typing worked (charTyped path) but nothing could
            // be deleted or navigated. Dedup against -1 so the first LWJGL2 code to claim a GLFW slot wins.
            if (glfw >= 0 && glfw < GLFW_TO_LWJGL2.length && GLFW_TO_LWJGL2[glfw] == -1) {
                GLFW_TO_LWJGL2[glfw] = lwjgl2;
            }
        }
    }

    /**
     * Translate a 1.12.2 LWJGL2 {@code Keyboard} keycode to its GLFW equivalent (EMI's binds are GLFW).
     * Unmapped codes return {@code -1} (GLFW UNKNOWN) so they never falsely match a real bind.
     */
    public static int lwjgl2ToGlfw(int lwjgl2Code) {
        if (lwjgl2Code >= 0 && lwjgl2Code < LWJGL2_TO_GLFW.length) {
            return LWJGL2_TO_GLFW[lwjgl2Code];
        }
        return -1;
    }

    /**
     * Translate a GLFW keycode back to its 1.12.2 LWJGL2 {@code Keyboard} equivalent. The modern
     * {@code TextFieldWidget} API is GLFW, but 1.12.2's {@code GuiTextField.textboxKeyTyped} switches on
     * LWJGL2 codes (backspace=14, left=203, right=205, home=199, end=207, delete=211), so the search
     * field must translate at that boundary or its navigation keys silently do nothing. Unmapped codes
     * return {@code -1} (no legacy key).
     */
    public static int glfwToLwjgl2(int glfwCode) {
        if (glfwCode >= 0 && glfwCode < GLFW_TO_LWJGL2.length) {
            return GLFW_TO_LWJGL2[glfwCode];
        }
        return -1;
    }

    public enum Type {
        KEYSYM,
        SCANCODE,
        MOUSE;

        public Key createFromCode(int code) {
            return new Key(this, code);
        }
    }

    public static final class Key {
        public final Type type;
        public final int code;

        public Key(Type type, int code) {
            this.type = type;
            this.code = code;
        }

        public int getCode() {
            return code;
        }

        /** In Yarn, a key's "category" is its input {@link Type} (KEYSYM / SCANCODE / MOUSE). */
        public Type getCategory() {
            return type;
        }

        public String getTranslationKey() {
            return switch (type) {
                case MOUSE -> "key.mouse." + code;
                default -> "key.keyboard." + code;
            };
        }

        public Text getLocalizedText() {
            return Text.literal(getTranslationKey());
        }

        @Override
        public boolean equals(Object o) {
            return o instanceof Key k && k.type == type && k.code == code;
        }

        @Override
        public int hashCode() {
            return Objects.hash(type, code);
        }
    }

    public static final Key UNKNOWN_KEY = Type.KEYSYM.createFromCode(-1);

    public static Key fromKeyCode(int keyCode) {
        return Type.KEYSYM.createFromCode(keyCode);
    }

    public static Key fromTranslationKey(String translationKey) {
        return UNKNOWN_KEY;
    }

    public static boolean isKeyPressed(long window, int code) {
        // Wired up in the input phase; conservative default until then.
        return false;
    }
}
