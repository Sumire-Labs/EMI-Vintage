package shim.net.minecraft.client.render.model.json;

import net.minecraft.client.renderer.block.model.ItemCameraTransforms;

/**
 * Backport shim for {@code net.minecraft.client.render.model.json.ModelTransformationMode}. The enum
 * constants match 1.12.2's {@code ItemCameraTransforms.TransformType} one-for-one (same names), so
 * {@link #toLegacy()} maps by name. EMI passes {@link #GUI} when rendering item icons.
 */
public enum ModelTransformationMode {
    NONE,
    THIRD_PERSON_LEFT_HAND,
    THIRD_PERSON_RIGHT_HAND,
    FIRST_PERSON_LEFT_HAND,
    FIRST_PERSON_RIGHT_HAND,
    HEAD,
    GUI,
    GROUND,
    FIXED;

    public ItemCameraTransforms.TransformType toLegacy() {
        return ItemCameraTransforms.TransformType.valueOf(name());
    }
}
