package com.judiraal.iwcompat;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.Set;
import javax.imageio.ImageIO;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.FieldInsnNode;
import org.objectweb.asm.tree.MethodNode;

public final class Contracts {
    private static final String ASSETS = "/assets/immersivewilderness/";
    private static final String LIT = "zinc_retort_bank_front_lit";

    public static void main(String[] args) throws IOException {
        checkAlexsMobsSpawnPlacements();
        var sprites = new HashSet<String>();
        for (var entry : json("/assets/minecraft/atlases/blocks.json").getAsJsonArray("sources")) {
            var source = entry.getAsJsonObject();
            if (!source.get("type").getAsString().equals("iwcompat:block_detail")) continue;
            String id = source.get("sprite").getAsString();
            String name = id.substring(id.lastIndexOf('/') + 1);
            check(id.equals("immersivewilderness:block/" + name) && sprites.add(name), id);
            check(source.get("base").getAsString().equals("ytech:block/bricks"), id);
            checkDetail(name);
        }
        check(sprites.equals(Set.of("zinc_retort_bank_front", LIT)), "Retort sprites");
    }

    private static void check(boolean ok, String message) {
        if (!ok) throw new AssertionError(message);
    }

    private static void checkAlexsMobsSpawnPlacements() {
        ClassNode registry = readClass("com/github/alexthe666/alexsmobs/entity/AMEntityRegistry");
        MethodNode registration = registry.methods.stream()
                .filter(method -> method.name.equals("registerSpawnPlacements")
                        && method.desc.equals("(Lnet/neoforged/neoforge/event/entity/RegisterSpawnPlacementsEvent;)V"))
                .findFirst().orElseThrow(() -> new AssertionError("Recheck Alex's Mobs spawn registration"));
        Set<String> nativeTypes = new HashSet<>();
        for (AbstractInsnNode instruction : registration.instructions) {
            if (instruction instanceof FieldInsnNode field && field.getOpcode() == Opcodes.GETSTATIC
                    && field.owner.equals(registry.name)) {
                nativeTypes.add(field.name);
            }
        }
        check(nativeTypes.containsAll(Set.of("CROW", "COSMAW")),
                "Alex's Mobs changed its registration path. Recheck the missing placements");
        for (String name : Set.of("BLUE_JAY", "CAPUCHIN_MONKEY", "POTOO", "SUGAR_GLIDER", "TOUCAN", "SPECTRE", "COSMIC_COD")) {
            check(!nativeTypes.contains(name), "Remove the IWCompat placement for " + name);
        }
    }

    private static ClassNode readClass(String internalName) {
        String resource = internalName + ".class";
        try (InputStream input = Contracts.class.getClassLoader().getResourceAsStream(resource)) {
            check(input != null, "missing optional-mod class " + internalName);
            ClassNode node = new ClassNode();
            new ClassReader(input).accept(node, 0);
            return node;
        } catch (IOException e) {
            throw new IllegalStateException("Unable to inspect optional-mod class " + internalName, e);
        }
    }

    private static void checkDetail(String name) throws IOException {
        String file = "block/" + name + ".png";
        check(Contracts.class.getResource(ASSETS + "textures/" + file) == null,
                "A complete texture would override the compositor for " + name);
        String detail = ASSETS + "sprite_details/" + file;
        int frames = name.equals(LIT) ? 2 : 1;
        try (var stream = open(detail)) {
            var image = ImageIO.read(stream);
            check(image != null && image.getWidth() == 16 && image.getHeight() == 16 * frames, detail);
            for (int frame = 0; frame < frames; frame++) {
                int marks = 0;
                for (int y = 0; y < 16; y++) {
                    for (int x = 0; x < 16; x++) {
                        int pixel = image.getRGB(x, 16 * frame + y);
                        if (pixel == 0) continue;
                        check((pixel >>> 24) == 255, "Partial alpha or hidden colour in " + detail);
                        marks++;
                    }
                }
                check(marks > 0 && marks < 256, "Expected both details and exposed base in " + detail);
            }
        }
        if (frames == 2) {
            var animation = json(detail + ".mcmeta").getAsJsonObject("animation");
            check(animation.get("frametime").getAsInt() == 10 && animation.get("interpolate").getAsBoolean(),
                    "Retort heat must interpolate every ten ticks");
        }
    }

    private static JsonObject json(String path) throws IOException {
        try (var reader = new InputStreamReader(open(path), StandardCharsets.UTF_8)) {
            return JsonParser.parseReader(reader).getAsJsonObject();
        }
    }

    private static InputStream open(String path) {
        InputStream input = Contracts.class.getResourceAsStream(path);
        check(input != null, "Missing " + path);
        return input;
    }
}
