package dev.emi.emi;

import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.registry.RegistryNamespaced;
import net.minecraft.util.text.TextFormatting;

import shim.net.minecraft.component.ComponentChanges;
import shim.net.minecraft.fluid.Fluid;
import shim.net.minecraft.recipe.RecipeEntry;
import shim.net.minecraft.registry.Registry;
import shim.net.minecraft.text.MutableText;
import shim.net.minecraft.text.OrderedText;
import shim.net.minecraft.text.Style;
import shim.net.minecraft.text.Text;
import shim.net.minecraft.util.Identifier;

/**
 * Multiversion quarantine, reimplemented for MC 1.12.2 (Cleanroom). Same method signatures as EMI's
 * upstream {@code EmiPort} (so EMI source calls it unchanged), with 1.12.2 bodies. The
 * stack-comparison / recipe / rendering methods are filled in alongside the subsystems that need
 * them; this is the text/identifier/registry/component core.
 */
public final class EmiPort {
    private static final RegistryNamespaced<ResourceLocation, Fluid> FLUID_REGISTRY = new RegistryNamespaced<>();

    private EmiPort() {}

    public static MutableText literal(String s) {
        return Text.literal(s);
    }

    public static MutableText literal(String s, TextFormatting formatting) {
        return Text.literal(s).formatted(formatting);
    }

    public static MutableText literal(String s, TextFormatting... formatting) {
        return Text.literal(s).formatted(formatting);
    }

    public static MutableText literal(String s, Style style) {
        return Text.literal(s).setStyle(style);
    }

    public static MutableText translatable(String s) {
        return Text.translatable(s);
    }

    public static MutableText translatable(String s, TextFormatting formatting) {
        return Text.translatable(s).formatted(formatting);
    }

    public static MutableText translatable(String s, Object... objects) {
        return Text.translatable(s, objects);
    }

    public static MutableText append(MutableText text, Text appended) {
        return text.append(appended);
    }

    public static OrderedText ordered(Text text) {
        return text.asOrderedText();
    }

    public static Identifier id(String id) {
        return Identifier.of(id);
    }

    public static Identifier id(String namespace, String path) {
        return Identifier.of(namespace, path);
    }

    public static ComponentChanges emptyExtraData() {
        return ComponentChanges.EMPTY;
    }

    // Recipe lookup by id. v1 has no client-side recipe-manager seam yet, so the backing
    // RecipeEntry is unavailable; EmiRecipe.getBackingRecipe() therefore returns null.
    public static RecipeEntry<?> getRecipe(Identifier id) {
        return null;
    }

    /**
     * Modern EMI gets a recipe's id from the recipe manager; on 1.12.2 the crafting recipe
     * registry maps each {@code IRecipe} to its {@code ResourceLocation}, which we wrap into the
     * shim {@code Identifier} via the existing {@link Identifier#of(ResourceLocation)} path.
     * Returns {@code null} for recipes not present in the registry (e.g. synthesized smelting).
     */
    public static Identifier getId(net.minecraft.item.crafting.IRecipe recipe) {
        ResourceLocation rl = net.minecraft.item.crafting.CraftingManager.REGISTRY.getNameForObject(recipe);
        return rl == null ? null : Identifier.of(rl);
    }

    public static net.minecraft.item.ItemStack getOutput(net.minecraft.item.crafting.IRecipe recipe) {
        return recipe.getRecipeOutput();
    }

    public static dev.emi.emi.api.stack.Comparison compareStrict() {
        return dev.emi.emi.api.stack.Comparison.compareComponents();
    }

    public static Registry<Item> getItemRegistry() {
        return new Registry<>(Item.REGISTRY);
    }

    public static Registry<Block> getBlockRegistry() {
        return new Registry<>(Block.REGISTRY);
    }

    public static Registry<Fluid> getFluidRegistry() {
        // Vanilla 1.12.2 has no fluid registry; placeholder (see shim.net.minecraft.fluid.*).
        return new Registry<>(FLUID_REGISTRY);
    }

    /**
     * Modern EMI also clears the screen's current focus-element when toggling a text field; on 1.12.2
     * {@code client.currentScreen} is a raw {@code GuiScreen} with no focus-element model, so this
     * reduces to toggling the widget's own focus flag.
     */
    public static void focus(shim.net.minecraft.client.gui.widget.TextFieldWidget widget, boolean focused) {
        widget.setFocused(focused);
    }

    // Fixed-function 1.12.2 needs no shader setup; these are no-ops on the legacy pipeline.
    public static void setPositionTexShader() {
    }

    public static void setPositionColorTexShader() {
    }

    public static void applyModelViewMatrix() {
    }
}
