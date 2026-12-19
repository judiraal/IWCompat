package com.judiraal.iwcompat.client;

import com.mojang.logging.LogUtils;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.serialization.MapCodec;
import java.io.IOException;
import net.minecraft.client.renderer.texture.SpriteContents;
import net.minecraft.client.renderer.texture.atlas.SpriteSource;
import net.minecraft.client.renderer.texture.atlas.SpriteSourceType;
import net.minecraft.client.resources.metadata.animation.FrameSize;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.ResourceMetadata;
import net.minecraft.util.FastColor.ABGR32;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterSpriteSourceTypesEvent;

/** Generate the cold bloom in the atlas. Never write modified textures back to a pack. */
@EventBusSubscriber(modid = "iwcompat", value = Dist.CLIENT)
public final class ColdBloomSprite implements SpriteSource {
    private static final SpriteSourceType TYPE = new SpriteSourceType(MapCodec.unit(new ColdBloomSprite()));

    private ColdBloomSprite() {}

    @SubscribeEvent
    public static void register(RegisterSpriteSourceTypesEvent event) {
        event.register(ResourceLocation.fromNamespaceAndPath("iwcompat", "cold_bloom"), TYPE);
    }

    @Override
    public SpriteSourceType type() {
        return TYPE;
    }

    @Override
    public void run(ResourceManager resources, Output output) {
        var id = ResourceLocation.parse("immersivewilderness:item/cold_iron_bloom");
        if (resources.getResource(TEXTURE_ID_CONVERTER.idToFile(id)).isPresent()) return;
        var hot = resources.getResource(TEXTURE_ID_CONVERTER.idToFile(ResourceLocation.parse("ytech:item/iron_bloom")));
        hot.ifPresent(resource -> output.add(id, loader -> {
            try (var stream = resource.open(); var image = NativeImage.read(stream)) {
                if (image.getWidth() != image.getHeight()) throw new IOException("Expected a square bloom");
                var size = new FrameSize(image.getWidth(), image.getHeight());
                return new SpriteContents(id, size, image.mappedCopy(ColdBloomSprite::cool), ResourceMetadata.EMPTY);
            } catch (IOException | IllegalArgumentException error) {
                LogUtils.getLogger().warn("Using the original bloom material", error);
                return loader.loadSprite(id, resource);
            }
        }));
    }

    // NativeImage pixels are ABGR. Swap red and blue on both sides of the artist's RGB palette.
    static int cool(int pixel) {
        int rgb = ABGR32.fromArgb32(pixel) & 0xFFFFFF;
        int cold = switch (rgb) {
            case 0x251B1A -> 0x272D31;
            case 0x372728 -> 0x394146;
            case 0x4C1B21 -> 0x354149;
            case 0x6A242E -> 0x45545B;
            case 0x84393E -> 0x56676F;
            case 0xB35555 -> 0x72848D;
            case 0xC54427 -> 0x667983;
            case 0xF9FF9F -> 0xB4C3C9;
            case 0xFECD40 -> 0x879CA7;
            default -> brightness(pixel) * 0x010101;
        };
        return ABGR32.color(ABGR32.alpha(pixel), ABGR32.fromArgb32(cold));
    }

    private static int brightness(int pixel) {
        return (3 * ABGR32.red(pixel) + 4 * ABGR32.green(pixel) + ABGR32.blue(pixel)) / 8;
    }

}
