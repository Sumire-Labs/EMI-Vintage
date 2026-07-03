package jp.s12kuma01.emivintage.mixin;

import net.minecraft.block.Block;
import net.minecraft.item.ItemBlock;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;

/**
 * Companion to {@link ItemStackMixin} for {@code ItemBlockTransformer} (a
 * {@code FieldRedirectTransformer} on {@code ItemBlock}, field type {@code Block},
 * bypass {@code getBlockRaw}). The Cleanroom dev jar is missing {@code getBlockRaw()},
 * so the transformer would redirect {@code getBlock()}'s own field read into a
 * {@code getBlock()} call. Re-introduce the raw accessor and route the getter through it.
 */
@Mixin(ItemBlock.class)
public abstract class ItemBlockMixin {
    @Shadow
    @Final
    protected Block block;

    public Block getBlockRaw() {
        return this.block;
    }

    @Overwrite
    public Block getBlock() {
        return this.getBlockRaw();
    }
}
