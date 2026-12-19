package com.judiraal.iwcompat.client;

import com.mojang.logging.LogUtils;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.io.IOException;
import java.util.List;
import net.minecraft.client.renderer.texture.SpriteContents;
import net.minecraft.client.renderer.texture.atlas.SpriteSource;
import net.minecraft.client.renderer.texture.atlas.SpriteSourceType;
import net.minecraft.client.resources.metadata.animation.AnimationMetadataSection;
import net.minecraft.client.resources.metadata.animation.FrameSize;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.FastColor.ABGR32;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterSpriteSourceTypesEvent;

/** Place the IW marks over the installed material once per atlas reload. */
@EventBusSubscriber(modid = "iwcompat", value = Dist.CLIENT)
public record BlockDetailSprite(ResourceLocation sprite, ResourceLocation base) implements SpriteSource {
    private static final FileToIdConverter DETAILS = new FileToIdConverter("sprite_details", ".png");
    private static final MapCodec<BlockDetailSprite> CODEC = RecordCodecBuilder.mapCodec(instance ->
            instance.group(
                    ResourceLocation.CODEC.fieldOf("sprite").forGetter(BlockDetailSprite::sprite),
                    ResourceLocation.CODEC.fieldOf("base").forGetter(BlockDetailSprite::base)
            ).apply(instance, BlockDetailSprite::new));
    private static final SpriteSourceType TYPE = new SpriteSourceType(CODEC);

    @SubscribeEvent
    public static void register(RegisterSpriteSourceTypesEvent event) {
        event.register(ResourceLocation.fromNamespaceAndPath("iwcompat", "block_detail"), TYPE);
    }

    @Override
    public SpriteSourceType type() {
        return TYPE;
    }

    @Override
    public void run(ResourceManager resources, Output output) {
        // The normal block directory source already handles explicit pack replacements.
        if (resources.getResource(TEXTURE_ID_CONVERTER.idToFile(sprite)).isPresent()) return;
        output.add(sprite, loader -> {
            try {
                var material = resources.getResourceOrThrow(TEXTURE_ID_CONVERTER.idToFile(base));
                var marks = resources.getResourceOrThrow(DETAILS.idToFile(sprite));
                return compose(material, marks);
            } catch (IOException | IllegalArgumentException error) {
                LogUtils.getLogger().error("Could not assemble {} from {} and its IW details", sprite, base, error);
                return null;
            }
        });
    }

    private SpriteContents compose(Resource material, Resource marks) throws IOException {
        var metadata = marks.metadata().copySections(List.of(AnimationMetadataSection.SERIALIZER));
        try (var background = read(material); var details = read(marks)) {
            int width = details.getWidth();
            int height = details.getHeight();
            if (background.getWidth() != background.getHeight() || height % width != 0
                    || (height > width && metadata.getSection(AnimationMetadataSection.SERIALIZER).isEmpty())) {
                throw new IOException("Expected a square base and a vertical strip of square detail frames");
            }
            // Repeat the material under every frame. Preserve the finer grid of a higher resolution pack.
            int size = Math.max(width, background.getWidth());
            int frames = height / width;
            var result = new NativeImage(size, size * frames, false);
            try {
                for (int y = 0; y < size * frames; y++) {
                    for (int x = 0; x < size; x++) {
                        int mark = details.getPixelRGBA(x * width / size, y * width / size);
                        int color = ABGR32.alpha(mark) == 0
                                ? background.getPixelRGBA(x * background.getWidth() / size,
                                        (y % size) * background.getHeight() / size)
                                : mark;
                        result.setPixelRGBA(x, y, color);
                    }
                }
                return new SpriteContents(sprite, new FrameSize(size, size), result, metadata);
            } catch (RuntimeException | Error failure) {
                result.close();
                throw failure;
            }
        }
    }

    private static NativeImage read(Resource resource) throws IOException {
        try (var stream = resource.open()) {
            return NativeImage.read(stream);
        }
    }
}
