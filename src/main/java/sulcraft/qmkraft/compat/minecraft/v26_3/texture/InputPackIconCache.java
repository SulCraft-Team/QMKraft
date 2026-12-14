package sulcraft.qmkraft.compat.minecraft.v26_3.texture;

import sulcraft.qmkraft.core.diagnostics.Diagnostics;
import sulcraft.qmkraft.core.diagnostics.DiagnosticProvider.Category;

import com.mojang.blaze3d.platform.NativeImage;

import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.resources.Identifier;

import sulcraft.qmkraft.core.inputpack.InputPackRepository;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public final class InputPackIconCache implements AutoCloseable {

    public static final Identifier FALLBACK =
        Identifier.withDefaultNamespace(
            "textures/misc/unknown_pack.png"
        );

    private static final int MAX_DIMENSION = 1024;
    private static final int MAX_TEXTURES = 128;

    private final TextureManager textures;
    private final InputPackRepository repository;

    private final Map<Path, Identifier> cached =
        new HashMap<>();

    private final Set<Identifier> owned =
        new HashSet<>();

    public InputPackIconCache(
        TextureManager textures,
        InputPackRepository repository
    ) {
        this.textures = textures;
        this.repository = repository;
    }

    public Identifier get(InputPackRepository.Entry entry) {
        Path key = entry.source().path()
            .toAbsolutePath().normalize();

        var existing = cached.get(key);

        if (existing != null) {
            return existing;
        }

        if (cached.size() >= MAX_TEXTURES) {
            return FALLBACK;
        }

        var icon = load(entry);

        cached.put(key, icon);

        return icon;
    }

    private Identifier load(
        InputPackRepository.Entry entry
    ) {
        NativeImage image = null;
        DynamicTexture texture = null;

        try {
            byte[] bytes = repository.readIcon(entry);

            if (bytes == null) {
                return FALLBACK;
            }

            validatePng(bytes);

            try (var input =
                    new ByteArrayInputStream(bytes)) {
                image = NativeImage.read(input);
            }

            Identifier id = Identifier.withDefaultNamespace(
                "qmkraft/inputpack_icons/"
                    + UUID.randomUUID()
            );

            texture = new DynamicTexture(
                id::toString, image
            );

            // DynamicTexture now owns the image.
            image = null;

            textures.register(id, texture);
            owned.add(id);

            // TextureManager now owns the texture.
            texture = null;

            return id;

        } catch (IOException | RuntimeException e) {
            Diagnostics.error(Category.INPUTPACKS, "[QMKraft] Cannot load icon for "
                    + entry.name() + ": " + e.getMessage());

            return FALLBACK;

        } finally {
            if (texture != null) texture.close();
            if (image != null) image.close();
        }
    }

    private static void validatePng(byte[] bytes)
        throws IOException {

        if (bytes.length < 33) {
            throw new IOException("Incomplete PNG");
        }

        ByteBuffer header = ByteBuffer.wrap(bytes);

        if (header.getLong() != 0x89504E470D0A1A0AL
            || header.getInt() != 13
            || header.getInt() != 0x49484452) {
            throw new IOException("Invalid PNG header");
        }

        int width = header.getInt();
        int height = header.getInt();

        if (width <= 0 || height <= 0
            || width > MAX_DIMENSION
            || height > MAX_DIMENSION) {
            throw new IOException(
                "Unsupported icon dimensions: "
                    + width + "x" + height
            );
        }
    }

    public void invalidate() {
        for (Identifier id : owned) {
            textures.release(id);
        }

        owned.clear();
        cached.clear();
    }

    @Override
    public void close() {
        invalidate();
    }
}
