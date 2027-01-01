package xyz.eclipseisoffline.commonpermissionsapi.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.ParseContext;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import xyz.eclipseisoffline.commonpermissionsapi.impl.ParseContextPlayerHolder;

@Mixin(ParseContext.class)
public interface ParseContextMixin {

    @ModifyReturnValue(method = "of(Lnet/minecraft/commands/CommandSourceStack;)Lnet/minecraft/commands/ParseContext;", at = @At("RETURN"), order = 2000)
    private static ParseContext of(ParseContext original, @Local(argsOnly = true, name = "sender") CommandSourceStack sender) {
        ParseContextPlayerHolder.common_permissions_api$setPlayer(original, sender.getPlayer());
        return original;
    }

    @ModifyReturnValue(method = "of(Lnet/minecraft/server/level/ServerPlayer;)Lnet/minecraft/commands/ParseContext;", at = @At("RETURN"), order = 2000)
    private static ParseContext of(ParseContext original, @Local(argsOnly = true, name = "sender") ServerPlayer sender) {
        ParseContextPlayerHolder.common_permissions_api$setPlayer(original, sender);
        return original;
    }
}
