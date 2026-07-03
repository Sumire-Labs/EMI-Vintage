package jp.s12kuma01.emivintage.coremod;

import net.minecraft.launchwrapper.IClassTransformer;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.FieldInsnNode;
import org.objectweb.asm.tree.FieldNode;
import org.objectweb.asm.tree.InsnNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;
import org.objectweb.asm.tree.VarInsnNode;

/**
 * Coremod transformer that repairs classes whose Forge field-redirect "raw accessor" AND
 * public getter are BOTH missing from the Cleanroom 0.5.14-alpha dev jar.
 *
 * <p>{@link net.minecraftforge.fml.common.launcher.FMLDeobfTweaker} unconditionally registers
 * a {@code FieldRedirectTransformer} for {@code ItemBlockSpecial} (field type {@code Block},
 * bypass {@code getBlockRaw}). That transformer needs at least one method matching the redirect
 * descriptor {@code ()Lnet/minecraft/block/Block;}; the dev jar's {@code ItemBlockSpecial} has
 * none, so it throws {@code "no get method found"} and the class fails to load (NoClassDefFoundError
 * during item bootstrap).
 *
 * <p>A mixin cannot fix this because the FieldRedirectTransformer runs and throws BEFORE mixins are
 * applied. A coremod ASM transformer (registered via {@code getASMTransformerClass()} during coremod
 * load) runs earlier, so it can inject the missing methods first:
 * <ul>
 *   <li>{@code getBlockRaw()} – the bypass accessor that returns the field directly;</li>
 *   <li>{@code getBlock()} – a redirect target that simply calls {@code getBlockRaw()}.</li>
 * </ul>
 * The sibling classes that DO keep a getter (ItemStack/ItemBlock/PotionEffect) are repaired by
 * cheaper {@code @Overwrite} mixins instead.
 *
 * <p>This class must reference only LaunchWrapper + ASM (never {@code net.minecraft.*}) because a
 * coremod transformer is constructed very early, before the transforming class loader is ready.
 */
public class FieldRedirectFixTransformer implements IClassTransformer {
    private static final String ITEM_BLOCK_SPECIAL = "net.minecraft.item.ItemBlockSpecial";
    private static final String BLOCK_DESC = "Lnet/minecraft/block/Block;";
    private static final String GETTER_DESC = "()" + BLOCK_DESC;

    @Override
    public byte[] transform(String name, String transformedName, byte[] basicClass) {
        if (basicClass == null || !ITEM_BLOCK_SPECIAL.equals(transformedName)) {
            return basicClass;
        }

        ClassNode node = new ClassNode();
        new ClassReader(basicClass).accept(node, 0);

        // Already has a Block-returning getter? Then nothing to do.
        for (MethodNode m : node.methods) {
            if (GETTER_DESC.equals(m.desc) && !"getBlockRaw".equals(m.name)) {
                return basicClass;
            }
        }

        String fieldName = null;
        for (FieldNode f : node.fields) {
            if (BLOCK_DESC.equals(f.desc)) {
                fieldName = f.name;
                break;
            }
        }
        if (fieldName == null) {
            return basicClass;
        }

        // public Block getBlockRaw() { return this.<field>; }
        MethodNode raw = new MethodNode(Opcodes.ACC_PUBLIC, "getBlockRaw", GETTER_DESC, null, null);
        raw.instructions.add(new VarInsnNode(Opcodes.ALOAD, 0));
        raw.instructions.add(new FieldInsnNode(Opcodes.GETFIELD, node.name, fieldName, BLOCK_DESC));
        raw.instructions.add(new InsnNode(Opcodes.ARETURN));
        node.methods.add(raw);

        // public Block getBlock() { return this.getBlockRaw(); }
        MethodNode get = new MethodNode(Opcodes.ACC_PUBLIC, "getBlock", GETTER_DESC, null, null);
        get.instructions.add(new VarInsnNode(Opcodes.ALOAD, 0));
        get.instructions.add(new MethodInsnNode(Opcodes.INVOKEVIRTUAL, node.name, "getBlockRaw", GETTER_DESC, false));
        get.instructions.add(new InsnNode(Opcodes.ARETURN));
        node.methods.add(get);

        ClassWriter writer = new ClassWriter(ClassWriter.COMPUTE_MAXS);
        node.accept(writer);
        return writer.toByteArray();
    }
}
