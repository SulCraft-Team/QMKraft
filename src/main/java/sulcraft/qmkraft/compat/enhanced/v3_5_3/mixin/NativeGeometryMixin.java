package sulcraft.qmkraft.compat.enhanced.v3_5_3.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import sulcraft.qmkraft.core.WidgetRuntime;
import sulcraft.qmkraft.compat.enhanced.v3_5_3.NativeGeometry;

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
        String id = ((NativeButtonAccessor) button)
            .sulbuttons$name();

        var control = WidgetRuntime.nativeControl(id);

        if (control == null || control.size() == null) {
            return;
        }

        var v = (NativeViewAccessor) view;

        int width = v.sulbuttons$width();
        int height = v.sulbuttons$height();

        int unit = Math.max(
            1, Math.round(height * control.size() / 20)
        );

        int side = unit * 20;

        int x = Math.round(width * control.x());
        int y = Math.round(height * control.y());

        x = Math.max(0, Math.min(x, width - side));
        y = Math.max(0, Math.min(y, height - side));

        cir.setReturnValue(
            NativeGeometry.createBox(
                cir.getReturnValue(), x, y, unit
            )
        );
    }

    @Inject(
        method = "shown",
        at = @At("RETURN"),
        cancellable = true
    )
    private static void sulbuttons$visibility(
        @Coerce Object button,
        @Coerce Object mode,
        CallbackInfoReturnable<Boolean> cir
    ) {
        if (!cir.getReturnValue()) {
            return;
        }

        String id = ((NativeButtonAccessor) button)
            .sulbuttons$name();

        if (!WidgetRuntime.hudVisibility().gameplayEnabled()
                && !"close".equals(id)) {
            cir.setReturnValue(false);
            return;
        }

        // QMKraft owns jump rendering and touch handling.
        if ("jump".equals(id)
                || "chat".equals(id)
                || "pause".equals(id)
                || "sneak".equals(id)) {
            cir.setReturnValue(false);
            return;
        }

        var control = WidgetRuntime.nativeControl(id);

        if (control != null && !control.isVisible()) {
            cir.setReturnValue(false);
        }
    }

    @Inject(
        method = "box(Ldev/isxander/controlify/touch/TouchButtons$Button;II)Ldev/isxander/controlify/touch/TouchButtons$Box;",
        at = @At("RETURN"),
        cancellable = true
    )
    private static void sulbuttons$closeGeometry(
        @Coerce Object button,
        int width,
        int height,
        CallbackInfoReturnable<Object> cir
    ) {
        String id = ((NativeButtonAccessor) button)
            .sulbuttons$name();

        if (!"close".equals(id))
            return;

        var control = WidgetRuntime.nativeControl(id);

        if (control == null || control.size() == null)
            return;

        int unit = Math.max(
            1, Math.round(height * control.size() / 20)
        );

        int side = unit * 20;

        int x = Math.round(width * control.x());
        int y = Math.round(height * control.y());

        x = Math.max(0, Math.min(x, width - side));
        y = Math.max(0, Math.min(y, height - side));

        cir.setReturnValue(
            NativeGeometry.createBox(
                cir.getReturnValue(), x, y, unit
            )
        );
    }
}
