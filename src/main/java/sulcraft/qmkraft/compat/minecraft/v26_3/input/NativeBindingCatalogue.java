package sulcraft.qmkraft.compat.minecraft.v26_3.input;

import net.minecraft.client.Minecraft;
import net.minecraft.client.KeyMapping;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Comparator;

public final class NativeBindingCatalogue {

    private NativeBindingCatalogue() {}

    public static int export(Path destination)
            throws IOException {

        var mc = Minecraft.getInstance();

        if (mc.options == null)
            throw new IllegalStateException(
                "Minecraft options are not available."
            );

        var bindings = Arrays.stream(mc.options.keyMappings)
            .sorted(Comparator.comparing(KeyMapping::getName))
            .toList();

        var text = new StringBuilder();

        for (var binding : bindings) {
            text.append("keybinding:")
                .append(binding.getName())
                .append(" | ")
                .append(binding.getName())
                .append('\n');
        }

        Files.createDirectories(destination.getParent());
        Files.writeString(destination, text.toString());

        return bindings.size();
    }
}
