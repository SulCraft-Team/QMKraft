package sulcraft.sultouchbuttons.compat.enhanced.v3_5_3.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import sulcraft.sultouchbuttons.compat.enhanced.v3_5_3.NativeGeometry;

@Mixin(
    targets = "dev.isxander.controlify.touch.TouchButtons",
    remap = false
)
public abstract class NativeGeometryMixin {

    @Inject(
        method = "box(Ldev/isxander/controlify/touch/TouchButtons$Button;Ldev/isxander/controlify/touch/TouchPad$View;)Ldev/isxander/controlify/touch/TouchButtons$Box;",
        at = @At("RETURN"),
        cancellable = true
    )
    private static void sulbuttons$position(
        @Coerce Object button,
        @Coerce Object view,
        CallbackInfoReturnable<Object> cir
    ) {
        if (!Boolean.getBoolean(
            "sultouchbuttons.test.nativeGeometry"
        )) {
            return;
        }

        var b = (NativeButtonAccessor) button;

        if (!b.sulbuttons$name().equals("attack")) {
            return;
        }

        var v = (NativeViewAccessor) view;

        int width = v.sulbuttons$width();
        int height = v.sulbuttons$height();

        int unit = Math.max(
            1, Math.round(height * 0.11f / 20)
        );

        int x = Math.round(width * 0.70f);
        int y = Math.round(height * 0.035f);

        cir.setReturnValue(
            NativeGeometry.createBox(
                cir.getReturnValue(), x, y, unit
            )
        );
    }
}
