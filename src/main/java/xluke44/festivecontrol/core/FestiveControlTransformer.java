package xluke44.festivecontrol.core;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.launchwrapper.IClassTransformer;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.FieldInsnNode;
import org.objectweb.asm.tree.InsnList;
import org.objectweb.asm.tree.InsnNode;
import org.objectweb.asm.tree.JumpInsnNode;
import org.objectweb.asm.tree.LdcInsnNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;
import org.objectweb.asm.tree.VarInsnNode;

public final class FestiveControlTransformer implements IClassTransformer, Opcodes {
    private static final String ZOMBIE = "net.minecraft.entity.monster.EntityZombie";
    private static final String SKELETON = "net.minecraft.entity.monster.AbstractSkeleton";
    private static final String BAT = "net.minecraft.entity.passive.EntityBat";
    private static final String CHEST_RENDERER =
        "net.minecraft.client.renderer.tileentity.TileEntityChestRenderer";
    private static final String MAIN_MENU = "net.minecraft.client.gui.GuiMainMenu";

    private static final String ITEM_STACK = "net/minecraft/item/ItemStack";
    private static final String CALENDAR = "java/util/Calendar";
    private static final String CORE_HOOKS =
        "xluke44/festivecontrol/core/FestiveControlCoreHooks";
    private static final String CLIENT_HOOKS =
        "xluke44/festivecontrol/client/FestiveControlClientHooks";

    private static final String SPAWN_DATA_DESC =
        "(Lnet/minecraft/world/DifficultyInstance;"
        + "Lnet/minecraft/entity/IEntityLivingData;)"
        + "Lnet/minecraft/entity/IEntityLivingData;";

    private static final String GET_HEAD_STACK_DESC =
        "(Lnet/minecraft/inventory/EntityEquipmentSlot;)Lnet/minecraft/item/ItemStack;";

    private static final String CALENDAR_PREDICATE_DESC =
        "(Ljava/util/Calendar;)Z";

    @Override
    public byte[] transform(String name, String transformedName, byte[] basicClass) {
        if (basicClass == null) {
            return null;
        }

        String targetName = transformedName == null ? name : transformedName;
        if (!isTarget(targetName)) {
            return basicClass;
        }

        try {
            ClassReader reader = new ClassReader(basicClass);
            ClassNode classNode = new ClassNode();
            reader.accept(classNode, 0);

            boolean changed;
            if (ZOMBIE.equals(targetName)) {
                changed = gatePumpkinEquipment(classNode, "isZombiePumpkinsEnabled");
            } else if (SKELETON.equals(targetName)) {
                changed = gatePumpkinEquipment(classNode, "isSkeletonPumpkinsEnabled");
            } else if (BAT.equals(targetName)) {
                changed = gateBatDatePredicate(classNode);
            } else if (CHEST_RENDERER.equals(targetName)) {
                changed = gateChristmasChestTextures(classNode);
            } else {
                changed = gateHolidaySplashText(classNode);
            }

            if (!changed) {
                System.err.println("[Festive Control] No expected 1.12.2 seasonal hook found in "
                    + targetName + "; leaving the class unchanged.");
                return basicClass;
            }

            ClassWriter writer = new ClassWriter(reader, ClassWriter.COMPUTE_MAXS);
            classNode.accept(writer);
            return writer.toByteArray();
        } catch (Throwable throwable) {
            System.err.println("[Festive Control] Failed to transform " + targetName
                + "; leaving vanilla bytecode unchanged.");
            throwable.printStackTrace();
            return basicClass;
        }
    }

    private static boolean isTarget(String name) {
        return ZOMBIE.equals(name)
            || SKELETON.equals(name)
            || BAT.equals(name)
            || CHEST_RENDERER.equals(name)
            || MAIN_MENU.equals(name);
    }

    private static boolean gatePumpkinEquipment(ClassNode classNode, String hookName) {
        for (MethodNode method : classNode.methods) {
            if (!SPAWN_DATA_DESC.equals(method.desc)) {
                continue;
            }

            for (AbstractInsnNode instruction = method.instructions.getFirst();
                 instruction != null; instruction = instruction.getNext()) {
                if (!(instruction instanceof MethodInsnNode)) {
                    continue;
                }

                MethodInsnNode headStackCall = (MethodInsnNode) instruction;
                if (!GET_HEAD_STACK_DESC.equals(headStackCall.desc)) {
                    continue;
                }

                AbstractInsnNode next = nextOpcode(headStackCall);
                while (next != null) {
                    if (next instanceof MethodInsnNode) {
                        MethodInsnNode emptyCheck = (MethodInsnNode) next;
                        if (ITEM_STACK.equals(emptyCheck.owner)
                            && "()Z".equals(emptyCheck.desc)) {
                            AbstractInsnNode branch = nextOpcode(emptyCheck);
                            if (branch instanceof JumpInsnNode
                                && branch.getOpcode() == IFEQ) {
                                InsnList gate = new InsnList();
                                gate.add(new MethodInsnNode(INVOKESTATIC, CORE_HOOKS,
                                    hookName, "()Z", false));
                                gate.add(new InsnNode(IAND));
                                method.instructions.insert(emptyCheck, gate);
                                return true;
                            }
                            break;
                        }
                    }
                    if (next instanceof JumpInsnNode
                        || next.getOpcode() == IRETURN
                        || next.getOpcode() == RETURN) {
                        break;
                    }
                    next = next.getNext();
                }
            }
        }
        return false;
    }

    private static boolean gateBatDatePredicate(ClassNode classNode) {
        for (MethodNode method : classNode.methods) {
            if (!CALENDAR_PREDICATE_DESC.equals(method.desc)
                || !containsCalendarGet(method)) {
                continue;
            }

            boolean patchedReturn = false;
            for (AbstractInsnNode instruction = method.instructions.getFirst();
                 instruction != null; instruction = instruction.getNext()) {
                if (instruction.getOpcode() == IRETURN) {
                    InsnList gate = new InsnList();
                    gate.add(new MethodInsnNode(INVOKESTATIC, CORE_HOOKS,
                        "areBatSpawnChangesEnabled", "()Z", false));
                    gate.add(new InsnNode(IAND));
                    method.instructions.insertBefore(instruction, gate);
                    patchedReturn = true;
                }
            }
            if (patchedReturn) {
                return true;
            }
        }
        return false;
    }

    private static boolean gateChristmasChestTextures(ClassNode classNode) {

        final String chestRendererOwner = classNode.name;
        List<MethodNode> methodsWithChristmasFlagReads = new ArrayList<MethodNode>();
        List<FieldInsnNode> christmasFlagReads = new ArrayList<FieldInsnNode>(2);

        for (MethodNode method : classNode.methods) {
            List<FieldInsnNode> readsInMethod = new ArrayList<FieldInsnNode>(2);
            for (AbstractInsnNode instruction = method.instructions.getFirst();
                 instruction != null; instruction = instruction.getNext()) {
                if (instruction instanceof FieldInsnNode) {
                    FieldInsnNode field = (FieldInsnNode) instruction;
                    if (field.getOpcode() == GETFIELD
                        && "Z".equals(field.desc)
                        && chestRendererOwner.equals(field.owner)) {
                        readsInMethod.add(field);
                    }
                }
            }

            if (!readsInMethod.isEmpty()) {
                methodsWithChristmasFlagReads.add(method);
                christmasFlagReads.addAll(readsInMethod);
            }
        }

        if (christmasFlagReads.size() != 2) {
            System.err.println("[Festive Control] Expected 2 vanilla Christmas chest flag reads "
                + "(single and double), found " + christmasFlagReads.size()
                + "; chest renderer was left unchanged.");
            return false;
        }

        for (MethodNode method : methodsWithChristmasFlagReads) {
            List<FieldInsnNode> readsInMethod = new ArrayList<FieldInsnNode>(2);
            for (AbstractInsnNode instruction = method.instructions.getFirst();
                 instruction != null; instruction = instruction.getNext()) {
                if (instruction instanceof FieldInsnNode) {
                    FieldInsnNode field = (FieldInsnNode) instruction;
                    if (field.getOpcode() == GETFIELD
                        && "Z".equals(field.desc)
                        && chestRendererOwner.equals(field.owner)) {
                        readsInMethod.add(field);
                    }
                }
            }

            for (FieldInsnNode field : readsInMethod) {
                InsnList gate = new InsnList();
                gate.add(new MethodInsnNode(INVOKESTATIC, CORE_HOOKS,
                    "areChristmasChestTexturesEnabled", "()Z", false));
                gate.add(new InsnNode(IAND));
                method.instructions.insert(field, gate);
            }
        }

        System.out.println("[Festive Control] Patched both vanilla Christmas chest texture branches.");
        return true;
    }

    private static boolean gateHolidaySplashText(ClassNode classNode) {
        for (MethodNode method : classNode.methods) {
            if (!"()V".equals(method.desc)
                || !containsCalendarGet(method)
                || !containsHolidaySplashLiteral(method)) {
                continue;
            }

            InsnList capture = new InsnList();
            capture.add(new VarInsnNode(ALOAD, 0));
            capture.add(new MethodInsnNode(INVOKESTATIC, CLIENT_HOOKS,
                "captureDefaultSplash", "(Ljava/lang/Object;)V", false));
            method.instructions.insert(capture);

            for (AbstractInsnNode instruction = method.instructions.getFirst();
                 instruction != null; instruction = instruction.getNext()) {
                if (instruction.getOpcode() == RETURN) {
                    InsnList apply = new InsnList();
                    apply.add(new VarInsnNode(ALOAD, 0));
                    apply.add(new MethodInsnNode(INVOKESTATIC, CLIENT_HOOKS,
                        "applyHolidaySplashControls", "(Ljava/lang/Object;)V", false));
                    method.instructions.insertBefore(instruction, apply);
                }
            }
            return true;
        }
        return false;
    }

    private static boolean containsCalendarGet(MethodNode method) {
        for (AbstractInsnNode instruction = method.instructions.getFirst();
             instruction != null; instruction = instruction.getNext()) {
            if (instruction instanceof MethodInsnNode) {
                MethodInsnNode call = (MethodInsnNode) instruction;
                if (CALENDAR.equals(call.owner) && "get".equals(call.name)
                    && "(I)I".equals(call.desc)) {
                    return true;
                }
            }
        }
        return false;
    }

    private static boolean containsHolidaySplashLiteral(MethodNode method) {
        for (AbstractInsnNode instruction = method.instructions.getFirst();
             instruction != null; instruction = instruction.getNext()) {
            if (instruction instanceof LdcInsnNode) {
                Object value = ((LdcInsnNode) instruction).cst;
                if ("Merry X-mas!".equals(value)
                    || "Happy new year!".equals(value)
                    || "OOoooOOOoooo! Spooky!".equals(value)) {
                    return true;
                }
            }
        }
        return false;
    }

    private static AbstractInsnNode nextOpcode(AbstractInsnNode instruction) {
        AbstractInsnNode next = instruction.getNext();
        while (next != null && next.getOpcode() < 0) {
            next = next.getNext();
        }
        return next;
    }

}
