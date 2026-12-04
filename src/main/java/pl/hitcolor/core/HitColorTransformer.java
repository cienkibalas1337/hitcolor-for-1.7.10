package pl.hitcolor.core;

import net.minecraft.launchwrapper.IClassTransformer;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.InsnList;
import org.objectweb.asm.tree.LdcInsnNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;

import java.util.List;

/**
 * W RendererLivingEntity:
 *  1) podmienia kazde statyczne glColor4f(FFFF)V na HitColorHook.color4f(FFFF, owner),
 *  2) na koncu doRender(..., DDDFF) przywraca kolor na bialy (1,1,1,1), zeby
 *     kolor nakladki nie "wyciekal" na ogien, cienie itp.
 */
public class HitColorTransformer implements IClassTransformer {

    private static final String TARGET = "net.minecraft.client.renderer.entity.RendererLivingEntity";
    private static final String HOOK = "pl/hitcolor/core/HitColorHook";
    private static final String HOOK_DESC = "(FFFFLjava/lang/String;)V";

    @Override
    @SuppressWarnings("unchecked")
    public byte[] transform(String name, String transformedName, byte[] bytes) {
        if (bytes == null || !TARGET.equals(transformedName)) return bytes;

        ClassNode cn = new ClassNode();
        new ClassReader(bytes).accept(cn, 0);

        int replaced = 0;
        int resets = 0;
        for (MethodNode m : (List<MethodNode>) cn.methods) {
            if (m.instructions == null) continue;
            String firstOwner = null;

            for (AbstractInsnNode insn : m.instructions.toArray()) {
                if (insn.getOpcode() != Opcodes.INVOKESTATIC) continue;
                MethodInsnNode mi = (MethodInsnNode) insn;
                if ("(FFFF)V".equals(mi.desc) && mi.name.toLowerCase().contains("glcolor4f")) {
                    String ownerRef = mi.owner + "." + mi.name;
                    if (firstOwner == null) firstOwner = ownerRef;
                    System.out.println("[HitColor] Podmiana w " + m.name + m.desc + " : " + ownerRef);
                    m.instructions.insertBefore(mi, new LdcInsnNode(ownerRef));
                    mi.owner = HOOK;
                    mi.name = "color4f";
                    mi.desc = HOOK_DESC;
                    replaced++;
                }
            }

            // reset koloru na koncu doRender(EntityLivingBase, DDDFF)
            if (firstOwner != null && m.desc.endsWith("DDDFF)V")) {
                for (AbstractInsnNode insn : m.instructions.toArray()) {
                    if (insn.getOpcode() != Opcodes.RETURN) continue;
                    InsnList reset = new InsnList();
                    reset.add(new LdcInsnNode(Float.valueOf(1.0F)));
                    reset.add(new LdcInsnNode(Float.valueOf(1.0F)));
                    reset.add(new LdcInsnNode(Float.valueOf(1.0F)));
                    reset.add(new LdcInsnNode(Float.valueOf(1.0F)));
                    reset.add(new LdcInsnNode(firstOwner));
                    reset.add(new MethodInsnNode(Opcodes.INVOKESTATIC, HOOK, "color4f", HOOK_DESC, false));
                    m.instructions.insertBefore(insn, reset);
                    resets++;
                }
            }
        }
        System.out.println("[HitColor] Podmieniono wywolan glColor4f: " + replaced + ", resetow koloru: " + resets);

        ClassWriter cw = new ClassWriter(ClassWriter.COMPUTE_MAXS);
        cn.accept(cw);
        return cw.toByteArray();
    }
}
