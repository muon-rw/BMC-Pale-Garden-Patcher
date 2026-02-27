package dev.muon.bmcpalegardenpatcher.mixin;

import dev.muon.bmcpalegardenpatcher.BMCPaleGardenPatcher;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;

import static dev.muon.bmcpalegardenpatcher.BMCPaleGardenPatcher.ACTIVE_NAMESPACES;

/**
 * Intercepts ResourceLocation creation in 1.21.1 to remap identifiers (e.g. dtkupd → palegarden).
 * In 1.21.1 all string parsing flows through createUntrusted(namespace, path).
 */
@Mixin(ResourceLocation.class)
public class ResourceLocationMixin {

    @ModifyArgs(
        method = "createUntrusted",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/resources/ResourceLocation;<init>(Ljava/lang/String;Ljava/lang/String;)V")
    )
    private static void remapConstructorArgs(Args args) {
        String namespace = args.get(0);
        String path = args.get(1);
        if (!ACTIVE_NAMESPACES.contains(namespace)) return;

        String fullId = namespace + ":" + path;
        String newId = BMCPaleGardenPatcher.remapIdentifier(fullId);
        if (newId.equals(fullId)) return;

        int colon = newId.indexOf(':');
        if (colon >= 0) {
            args.set(0, newId.substring(0, colon));
            args.set(1, newId.substring(colon + 1));
        }
    }
}
