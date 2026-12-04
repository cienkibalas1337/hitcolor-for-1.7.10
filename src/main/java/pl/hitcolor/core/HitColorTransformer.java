package pl.hitcolor.core;

import net.minecraft.launchwrapper.IClassTransformer;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;

import java.util.List;

/**
 * W RendererLivingEntity.doRender(EntityLivingBase, DDDFF) podmienia kazde
 * GL11.glColor4f(FFFF) na HitColorHook.color4f(FFFF).
 */
public class HitColorTransformer implements IClassTransformer {

    private static final String TARGET = "net.minecraft.client.renderer.entity.RendererLivingEntity";
    private static final String DESC = "(Lnet/minecraft/entity/EntityLivingBase;DDDFF)V";

    @Override
    @SuppressWarnings("unchecked")
    public byte[] transform(String name, String transformedName, byte[] bytes) {
        if (bytes == null || !TARGET.equals(transformedName)) return bytes;

        ClassNode cn = new ClassNode();
        new ClassReader(bytes).accept(cn, 0);

        int replaced = 0;
        for (MethodNode m : (List<MethodNode>) cn.methods) {
            if (!DESC.equals(m.desc)) continue;
            if (!"doRender".equals(m.name) && !"func_76986_a".equals(m.name)) continue;

            for (AbstractInsnNode insn : m.instructions.toArray()) {
                if (insn.getOpcode() != Opcodes.INVOKESTATIC) continue;
                MethodInsnNode mi = (MethodInsnNode) insn;
                if ("org/lwjgl/opengl/GL11".equals(mi.owner)
                        && "glColor4f".equals(mi.name)
                        && "(FFFF)V".equals(mi.desc)) {
                    mi.owner = "pl/hitcolor/core/HitColorHook";
                    mi.name = "color4f";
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
