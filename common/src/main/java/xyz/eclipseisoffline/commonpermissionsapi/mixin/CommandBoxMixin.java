package xyz.eclipseisoffline.commonpermissionsapi.mixin;

import com.mojang.brigadier.tree.CommandNode;
import net.minecraft.commands.CommandBox;
import net.minecraft.server.permissions.PermissionSetSupplier;
import org.jetbrains.annotations.ApiStatus;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import xyz.eclipseisoffline.commonpermissionsapi.impl.CommonPermissionPredicate;

import java.util.function.Predicate;

@ApiStatus.Internal
@Mixin(CommandBox.class)
public abstract class CommandBoxMixin {

    @Inject(method = "canNodeRun", at = @At(value = "INVOKE", target = "Ljava/lang/UnsupportedOperationException;<init>(Ljava/lang/String;)V"), cancellable = true)
    private static void handleFabricPermissionCheck(CommandNode<? extends PermissionSetSupplier> node, PermissionSetSupplier context, CallbackInfoReturnable<Boolean> cir) {
        if (node.getRequirement() instanceof CommonPermissionPredicate<?> predicate) {
            cir.setReturnValue(predicate.test(context));
        }
    }

    @Inject(method = "convertNodePermissionCheck", at = @At(value = "INVOKE", target = "Ljava/lang/UnsupportedOperationException;<init>(Ljava/lang/String;)V"), cancellable = true)
    private static void convertFabricPermissionCheck(Predicate<? extends PermissionSetSupplier> original, CallbackInfoReturnable<Predicate<PermissionSetSupplier>> cir) {
        if (original instanceof CommonPermissionPredicate<?> predicate) {
            cir.setReturnValue(predicate.cast());
        }
    }
}
