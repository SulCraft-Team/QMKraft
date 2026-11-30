package sulcraft.sultouchbuttons.compat.enhanced.v3_5_3;

import dev.isxander.controlify.api.bind.InputBinding;
import sulcraft.sultouchbuttons.compat.enhanced.v3_5_3.mixin.TouchPadAccessor;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;

public final class BindingCatalogue {
    private BindingCatalogue() {}

    public static int export(Path destination)
        throws IOException {

        var controller = TouchPadAccessor.sulbuttons$entity();

        if (controller == null) {
            throw new IllegalStateException(
                "Activate touchscreen controls first."
            );
        }

        var input = controller.input().orElseThrow();

        var bindings = input.getAllBindings()
            .stream()
            .sorted(Comparator.comparing(
                (InputBinding b) -> b.category().getString()
            ).thenComparing(
                b -> b.name().getString()
            ))
            .toList();

        var text = new StringBuilder();

        for (var binding : bindings) {
            text.append(binding.id())
                .append(" | ")
                .append(binding.category().getString())
                .append(" | ")
                .append(binding.name().getString())
                .append('\n');
        }

        Files.createDirectories(destination.getParent());
        Files.writeString(destination, text.toString());

        return bindings.size();
    }
}
