package jp.s12kuma01.emivintage.mixin;

import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;

/**
 * Works around a Cleanroom 0.5.14-alpha dev-jar defect.
 *
 * <p>The Cleanroom dev {@code minecraft} jar ships an {@code ItemStack} whose {@code getItem()}
 * reads the {@code item} field directly and which is MISSING Forge's isEmpty-optimization raw
 * accessor {@code getItemRaw()}. Yet {@link net.minecraftforge.fml.common.launcher.FMLDeobfTweaker}
 * still unconditionally registers {@code net.minecraftforge.fml.common.asm.transformers.ItemStackTransformer}
 * (a {@code FieldRedirectTransformer} whose bypass method name is {@code getItemRaw}).
 *
 * <p>With {@code getItemRaw()} absent, the transformer picks {@code getItem()} as the only method
 * matching the redirect descriptor {@code ()Lnet/minecraft/item/Item;} and rewrites EVERY read of
 * the {@code item} field — including the one inside {@code getItem()} itself — into a call to
 * {@code getItem()}. That makes {@code getItem()} call itself forever, so {@code ItemStack.<clinit>}
 * (which constructs {@code ItemStack.EMPTY}) blows the stack with a {@code StackOverflowError} at boot.
 *
 * <p>Re-introducing {@code getItemRaw()} and routing {@code getItem()} through it removes the direct
 * field read from {@code getItem()}. Whatever order the mixin and the transformer run in, the result
 * is correct: {@code getItemRaw()} (the bypass) keeps the real field read, and {@code getItem()} no
 * longer contains a redirectable field access, so the recursion cannot form.
 */
@Mixin(ItemStack.class)
public abstract class ItemStackMixin {
    @Shadow
    private Item item;
    @Shadow
    private boolean isEmpty;

    /**
     * Forge's raw accessor, absent from the Cleanroom dev jar. Matches the
     * {@code ItemStackTransformer} bypass name {@code getItemRaw} exactly.
     */
    public Item getItemRaw() {
        return this.item;
    }

    @Overwrite
    public Item getItem() {
        return this.isEmpty ? Items.AIR : this.getItemRaw();
    }
}
