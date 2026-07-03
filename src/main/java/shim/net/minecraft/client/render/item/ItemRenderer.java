package shim.net.minecraft.client.render.item;

import net.minecraft.client.renderer.RenderItem;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

import shim.net.minecraft.client.render.VertexConsumerProvider;
import shim.net.minecraft.client.render.model.BakedModel;
import shim.net.minecraft.client.render.model.json.ModelTransformationMode;
import shim.net.minecraft.client.util.math.MatrixStack;

/**
 * Backport shim for {@code net.minecraft.client.render.item.ItemRenderer}, wrapping 1.12.2's
 * {@code RenderItem}. Reached via {@code MinecraftClient.getItemRenderer()}.
 *
 * <p>The non-batched item-icon path goes through {@code DrawContext.drawItemWithoutEntity}. This
 * shim's modern {@code renderItem(...,MatrixStack,VertexConsumerProvider,...)} batch overload exists
 * for compile-compatibility with EMI's StackBatcher path (deferred / off by default); the caller is
 * responsible for the GL transform.
 */
public class ItemRenderer {
    private final RenderItem raw;

    public ItemRenderer(RenderItem raw) {
        this.raw = raw;
    }

    public RenderItem raw() {
        return raw;
    }

    public BakedModel getModel(ItemStack stack, World world, EntityLivingBase entity, int seed) {
        return new BakedModel(raw.getItemModelWithOverrides(stack, world, entity));
    }

    public void renderItem(ItemStack stack, ModelTransformationMode mode, boolean leftHanded,
                           MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light,
                           int overlay, BakedModel model) {
        raw.renderItem(stack, mode.toLegacy());
    }
}
