package com.directionalsens.mixin;

import com.directionalsens.config.DirectionalSensConfig;
import net.minecraft.client.Mouse;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;

@Mixin(Mouse.class)
public class MouseMixin {
    @ModifyArgs(
            method = "updateMouse",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/network/ClientPlayerEntity;changeLookDirection(DD)V"
            )
    )
    private void directionalsens$scaleDirectionalSensitivity(Args args) {
        double dx = args.get(0);
        double dy = args.get(1);
        double[] scaled = DirectionalSensConfig.get().apply(dx, dy);
        args.set(0, scaled[0]);
        args.set(1, scaled[1]);
    }
}
