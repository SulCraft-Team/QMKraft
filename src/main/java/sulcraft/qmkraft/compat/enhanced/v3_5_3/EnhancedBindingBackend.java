package sulcraft.qmkraft.compat.enhanced.v3_5_3;

import dev.isxander.controlify.api.ControlifyApi;
import dev.isxander.controlify.api.bind.InputBinding;
import net.minecraft.resources.Identifier;
import sulcraft.qmkraft.core.input.BindingBackend;
import sulcraft.qmkraft.compat.enhanced.v3_5_3.mixin.TouchPadAccessor;

public final class EnhancedBindingBackend
        implements BindingBackend {

    private static final
        sulcraft.qmkraft.compat.minecraft.v26_3.input.NativeBindingBackend NATIVE =
            new sulcraft.qmkraft.compat.minecraft.v26_3.input.NativeBindingBackend();

    private static boolean useNative(String action) {
        return switch (action) {
            case "controlify:change_perspective",
                 "controlify:inventory",
                 "controlify:swap_hands",
                 "controlify:pick_block" -> true;

            default -> action.startsWith("keybinding:");
        };
    }


    @Override
    public boolean ready() {
        var controller = TouchPadAccessor.sulbuttons$entity();
        return controller != null && controller.input().isPresent();
    }

    private InputBinding binding(String action) {
        var controller = TouchPadAccessor.sulbuttons$entity();

        if (controller == null) return null;

        var input = controller.input().orElse(null);

        return input == null ? null :
            input.getBinding(Identifier.parse(action));
    }

    @Override
    public boolean supports(String action) {
        if (useNative(action))
            return NATIVE.supports(action);

        return binding(action) != null;
    }

    @Override
    public boolean tap(String action) {
        if (useNative(action)) {
            boolean success = NATIVE.tap(action);

            sulcraft.qmkraft.core.diagnostics.Diagnostics.debug(sulcraft.qmkraft.core.diagnostics.DiagnosticProvider.Category.INPUT, "[QMKraft/Native] " + action
                + " dispatched=" + success
            );

            return success;
        }

        var binding = binding(action);

        if (binding == null) return false;

        binding.fakePress();
        return true;
    }

    @Override
    public boolean gestureTap(String action) {
        var controller = TouchPadAccessor.sulbuttons$entity();

        if (controller == null) return false;

        if (ControlifyApi.get()
                .getCurrentController().orElse(null) != controller)
            return false;

        return tap(action);
    }
}
