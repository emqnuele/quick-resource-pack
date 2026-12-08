package com.emqnuele.quickresourcepack.compat;

import com.mojang.blaze3d.Blaze3D;
import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.renderer.texture.ExternalTextureProvider;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.client.renderer.texture.TextureResources;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.PackMetadataResources;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.resources.IoSupplier;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

// minecraft 26.4: root files come from the lighter metadata view of a pack
public final class PackCompat {
    // external providers never free their texture, so whoever registers it must
    private static final Map<Identifier, TextureResources> OWNED = new HashMap<>();

    private PackCompat() {
    }

    public static NativeImage readRootImage(Pack pack, String name) throws IOException {
        try (PackMetadataResources resources = pack.openMetadata()) {
            IoSupplier<InputStream> resource = resources.getRootResource(name);
            if (resource == null) {
                return null;
            }
            try (InputStream stream = resource.get()) {
                return NativeImage.read(stream);
            }
        }
    }

    public static void openFolder(Path path) {
        Blaze3D.openPath(path);
    }

    /** Takes ownership of {@code image}. */
    public static void registerTexture(TextureManager textures, Identifier location, NativeImage image) {
        TextureResources resources;
        try (image) {
            resources = TextureResources.from2dImage(location::toString, image);
        }
        textures.registerProvider(location, new ExternalTextureProvider(resources));
        TextureResources previous = OWNED.put(location, resources);
        if (previous != null) {
            previous.close();
        }
    }

    public static void releaseTexture(TextureManager textures, Identifier location) {
        textures.release(location);
        TextureResources resources = OWNED.remove(location);
        if (resources != null) {
            resources.close();
        }
    }
}
