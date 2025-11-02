package com.app.load3r;

import java.lang.instrument.ClassFileTransformer;
import java.lang.instrument.Instrumentation;
import java.security.ProtectionDomain;
import java.util.Arrays;
import java.util.Base64;
import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import jdk.internal.org.objectweb.asm.ClassReader;
import jdk.internal.org.objectweb.asm.ClassWriter;
import jdk.internal.org.objectweb.asm.tree.*;

public class AgentLoader implements ClassFileTransformer {

   public static void premain(String agentArgs, Instrumentation inst) {
      inst.addTransformer(new AgentLoader());
   }

   @Override
   public byte[] transform(ClassLoader loader, String className, Class<?> classBeingRedefined, ProtectionDomain protectionDomain, byte[] classfileBuffer) {
      if (className == null || classfileBuffer == null) return null;

      byte[] result = patchBigInteger(className, classfileBuffer);
      if (result != null) return result;

      result = applyPatchOne(className, classfileBuffer);
      if (result != null) return result;

      result = applyPatchTwo(className, classfileBuffer);
      if (result != null) return result;

      return null;
   }

   private byte[] applyPatchOne(String className, byte[] classBytes) {
      if (className.startsWith("burp/") && classBytes.length > 110000) {
         ClassReader classReader = new ClassReader(classBytes);
         ClassNode classNode = new ClassNode();
         classReader.accept(classNode, 0);
         boolean modified = false;

         for (MethodNode methodNode : classNode.methods) {
            if (methodNode.desc.equals("([Ljava/lang/Object;Ljava/lang/Object;)V") && methodNode.instructions.size() > 20000) {
               InsnList instructions = methodNode.instructions;
               instructions.clear();
               instructions.add(new VarInsnNode(25, 0));
               instructions.add(new MethodInsnNode(184, "com/app/load3r/AgentLoader", "processData", "([Ljava/lang/Object;)V", false));
               instructions.add(new InsnNode(177));
               methodNode.exceptions.clear();
               methodNode.tryCatchBlocks.clear();
               modified = true;
               break;
            }
         }

         if (modified) {
             try {
                 ClassWriter writer = new ClassWriter(ClassWriter.COMPUTE_MAXS | ClassWriter.COMPUTE_FRAMES);
                 classNode.accept(writer);
                 return writer.toByteArray();
             } catch (Exception e) {
                 System.err.println("Error writing bytecode for patch one on class " + className + ": " + e.getMessage());
                 e.printStackTrace();
             }
         }
      }
      return null;
   }

   private byte[] applyPatchTwo(String className, byte[] classBytes) {
      if (className.startsWith("burp/") && classBytes.length >= 110000) {
         ClassReader classReader = new ClassReader(classBytes);
         ClassNode classNode = new ClassNode();
         classReader.accept(classNode, 0);
         boolean modified = false;

         for (MethodNode methodNode : classNode.methods) {
            if (methodNode.desc.equals("([Ljava/lang/Object;Ljava/lang/Object;)V") && methodNode.instructions.size() > 20000) {
               InsnList instructions = methodNode.instructions;
               int exceptionNodeCount = 0;
               boolean methodPatched = false;

               for (int i = instructions.size() - 1; i >= 0; --i) {
                  AbstractInsnNode insn = instructions.get(i);
                  if (insn instanceof TypeInsnNode) {
                     TypeInsnNode typeInsn = (TypeInsnNode) insn;
                     if (typeInsn.getOpcode() == 187 && "java/lang/Exception".equals(typeInsn.desc)) {
                        exceptionNodeCount++;
                        if (exceptionNodeCount == 2) {
                           for (int k = 1; k < 7 && (i - k) >= 0; ++k) {
                              AbstractInsnNode prevInsn = instructions.get(i - k);
                              if (prevInsn instanceof JumpInsnNode) {
                                 JumpInsnNode jumpInsn = (JumpInsnNode) prevInsn;
                                 instructions.insert(prevInsn, new JumpInsnNode(167, jumpInsn.label));
                                 modified = true;
                                 methodPatched = true;
                                 break;
                              }
                           }
                           if (methodPatched) break;
                        }
                     }
                  }
               }
               if (methodPatched) break;
            }
         }

         if (modified) {
            try {
                 ClassWriter writer = new ClassWriter(ClassWriter.COMPUTE_MAXS | ClassWriter.COMPUTE_FRAMES);
                 classNode.accept(writer);
                 return writer.toByteArray();
             } catch (Exception e) {
                 System.err.println("Error writing bytecode for patch two on class " + className + ": " + e.getMessage());
                 e.printStackTrace();
             }
         }
      }
      return null;
   }

   private byte[] patchBigInteger(String className, byte[] classBytes) {
      if (!"java/math/BigInteger".equals(className)) return null;

      try {
         ClassReader reader = new ClassReader(classBytes);
         ClassNode node = new ClassNode();
         reader.accept(node, 0);
         boolean modified = false;

         for (MethodNode mn : node.methods) {
            if ("oddModPow".equals(mn.name) && "(Ljava/math/BigInteger;Ljava/math/BigInteger;)Ljava/math/BigInteger;".equals(mn.desc)) {
               InsnList instructions = new InsnList();
               LabelNode label = new LabelNode();
               instructions.add(new LdcInsnNode("78449455065062940257831881203887324610306242939276590086367969240151591748328844455136039699389124358132377603117410471652061819651705407539918115280506216786339999339778810852606257444295739738027694700911081483762018773230091317463387183872134569931097947510622845554066293155417684842816155938221366459094958502919154294308595782326550330433674276606762462573673525435439894504600631124470735341713744986893896873022677159124662586594789359562211450354710837300947296059944414706011197135041988368666746529337997661900876435596558046550428043268315116007855656654008344771582270272766717702211143181434737442310723148276899455829723150180747031821334854562361632368304393353671659276135202620058798350868867580814076179123589089442134516826894427200376651172386350924890190770658341264758630491916921311946316898865477246692597055962761072308849885609800595933145787848694515001962350948858089538639926256984097131075786500942530443065538693113151751368621487717116172049865065084334155464496258411943450302953590604940950912787049251686884076034812543594664806687830000981320979025230888404872529342183959392375396232582878580953197200612251616917416861184388805361800660771481139764435258505831114252491932487115517415875364419"));
               instructions.add(new VarInsnNode(25, 2));
               instructions.add(new MethodInsnNode(182, "java/math/BigInteger", "toString", "()Ljava/lang/String;", false));
               instructions.add(new MethodInsnNode(182, "java/lang/String", "equals", "(Ljava/lang/Object;)Z", false));
               instructions.add(new JumpInsnNode(153, label));
               instructions.add(new TypeInsnNode(187, "java/math/BigInteger"));
               instructions.add(new InsnNode(89));
               instructions.add(new LdcInsnNode("7724664859935326162656020047875939905719983547627695175568249474623647338469888967647917864182840483084080358981238000883851455999144828669821213372422671119967305898330089655869046196242106001438150345551076262813067906902473802774012236582136868362600517405133695252299451465457462322886448340110822723739238406741838411527212829348961476366596851961101931708590362306139424730573505586960797813297247235386120654512711179466531718914637012060051324742491433772809566372748120177229669620381776588266829281774199671206157234127152806271403526665137618876556838811279410625216086221500573753027738171280433415511043359253075243624631585320143459204015291316899725117111453663843133573312199180079021622729478100924344014210744362971305434208576C79173250879221703239461167245128718027210585470097741338476167664231386224393829173753597329684981549442031004886309176804274536524421269896699613148427017011648805968328213879561704D464823249805341430850708344955922886822191380206543393525391519722222586339612770531074577303349625790208047047035933996137831086461496793235410445769659982355567180073509405077094784975713575937671560399734544873967339281900443458904052345698752817504449813508664835247206727493828740500751727305948870197"));
               instructions.add(new MethodInsnNode(183, "java/math/BigInteger", "<init>", "(Ljava/lang/String;)V", false));
               instructions.add(new VarInsnNode(58, 2));
               instructions.add(label);
               mn.instructions.insert(instructions);
               modified = true;
               break;
            }
         }

         if (modified) {
             try {
                 ClassWriter writer = new ClassWriter(ClassWriter.COMPUTE_MAXS | ClassWriter.COMPUTE_FRAMES);
                 node.accept(writer);
                 return writer.toByteArray();
             } catch (Exception e) {
                 System.err.println("Error writing bytecode for BigInteger patch: " + e.getMessage());
                 e.printStackTrace();
             }
         }
      } catch (Exception e) {
         System.err.println("Error patching BigInteger: " + e.getMessage());
         e.printStackTrace();
      }
      return null;
   }

   private static final byte[] DES_KEY = "burpr0x!".getBytes();

   private static byte[] decryptDES(byte[] data) {
      try {
         SecretKeySpec spec = new SecretKeySpec(DES_KEY, "DES");
         Cipher cipher = Cipher.getInstance("DES");
         cipher.init(Cipher.DECRYPT_MODE, spec);
         return cipher.doFinal(data);
      } catch (Exception e) {
         System.err.println("DES Decryption failed in Agent: " + e.getMessage());
         e.printStackTrace();
         return null;
      }
   }

   public static void processData(Object[] dataArray) {
      if (dataArray == null || dataArray.length == 0 || !(dataArray[0] instanceof byte[])) {
         System.err.println("Agent Warning: processData received invalid input.");
         return;
      }

      try {
         byte[] base64Data = (byte[]) dataArray[0];
         byte[] decodedBytes = Base64.getDecoder().decode(base64Data);
         byte[] decryptedBytes = decryptDES(decodedBytes);
         if (decryptedBytes == null) return;

         String decryptedString = new String(decryptedBytes);
         String[] splitStrings = decryptedString.split("\u0000");

         if (splitStrings.length >= 2) {
             dataArray[0] = Arrays.copyOfRange(splitStrings, 0, splitStrings.length - 2);
         } else {
             System.err.println("Agent Warning: Not enough elements after splitting decrypted data.");
             dataArray[0] = new String[0];
         }
      } catch (IllegalArgumentException e) {
          System.err.println("Agent Error: Base64 decoding failed. " + e.getMessage());
          e.printStackTrace();
          dataArray[0] = new String[0];
      } catch (Exception e) {
         System.err.println("Agent Error processing data: " + e.getMessage());
         e.printStackTrace();
         dataArray[0] = new String[0];
      }
   }
}