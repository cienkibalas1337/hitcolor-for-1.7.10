package pl.hitcolor.core;

import net.minecraft.launchwrapper.IClassTransformer;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.Type;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.LdcInsnNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;

import java.util.List;

/**
 * W RendererLivingEntity podmienia kazde statyczne wywolanie glColor4f(FFFF)V
 * (niezaleznie od wlasciciela: GL11, GLStateManager z Angelicy itp.) na
 * HitColorHook.color4f(FFFF, String owner), a hook wola oryginalnego wlasciciela.
 */
public class HitColorTransformer implements IClassTransformer {

    private static final String TARGET = "net.minecraft.client.renderer.entity.RendererLivingEntity";

    @Override
    @SuppressWarnings("unchecked")
    public byte[] transform(String name, String transformedName, byte[] bytes) {
        if (bytes == null || !TARGET.equals(transformedName)) return bytes;

        ClassNode cn = new ClassNode();
        new ClassReader(bytes).accept(cn, 0);

        int replaced = 0;
        for (MethodNode m : (List<MethodNode>) cn.methods) {
            if (m.instructions == null) continue;
            for (AbstractInsnNode insn : m.instructions.toArray()) {
                if (insn.getOpcode() != Opcodes.INVOKESTATIC) continue;
                MethodInsnNode mi = (MethodInsnNode) insn;
                if ("(FFFF)V".equals(mi.desc) && mi.name.toLowerCase().contains("glcolor4f")) {
                    System.out.println("[HitColor] Podmiana w " + m.name + m.desc + " : " + mi.owner + "." + mi.name);
                    m.instructions.insertBefore(mi, new LdcInsnNode(mi.owner + "." + mi.name));
                    mi.owner = "pl/hitcolor/core/HitColorHook";
                    mi.name = "color4f";
                    mi.desc = "(FFFFLjava/lang/String;)V";
                    replaced++;
                }
            }
        }
        System.out.println("[HitColor] Podmieniono wywolan glColor4f: " + replaced);

        ClassWriter cw = new ClassWriter(ClassWriter.COMPUTE_MAXS);
        cn.accept(cw);
        return cw.toByteArray();
    }
}
