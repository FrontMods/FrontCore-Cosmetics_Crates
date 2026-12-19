package TomerDev.frontcore_cosmetics.cosmetic;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.logging.LogUtils;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.contents.PlainTextContents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import org.slf4j.Logger;

public final class CustomGunSkinDisplayNames {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final String SKINS_RESOURCE = "/frontcorecosmetics/custom_gun_skins.json";
    private static volatile Map<String, Map<String, String>> displayNames;

    private CustomGunSkinDisplayNames() {
    }

    public static String get(Item item, String skinId) {
        if (item == null || skinId == null || skinId.isBlank()) {
            return skinId;
        }
        ResourceLocation gunId = BuiltInRegistries.ITEM.getKey(item);
        return get(gunId, skinId);
    }

    public static String get(ResourceLocation gunId, String skinId) {
        if (gunId == null || skinId == null || skinId.isBlank()) {
            return skinId;
        }
        Map<String, String> gunNames = loadDisplayNames().get(gunId.toString());
        if (gunNames == null) {
            return skinId;
        }
        return gunNames.getOrDefault(skinId, skinId);
    }

    public static String getAnyGun(String skinId) {
        if (skinId == null || skinId.isBlank()) {
            return skinId;
        }
        for (Map<String, String> gunNames : loadDisplayNames().values()) {
            String displayName = gunNames.get(skinId);
            if (displayName != null) {
                return displayName;
            }
        }
        return skinId;
    }

    public static Component replaceLiteral(Component component, String target, String replacement) {
        if (component == null || target == null || target.isEmpty() || replacement == null || target.equals(replacement)) {
            return component;
        }
        return replaceInComponent(component, target, replacement);
    }

    private static MutableComponent replaceInComponent(Component component, String target, String replacement) {
        MutableComponent copy;
        if (component.getContents() instanceof PlainTextContents.LiteralContents literal && literal.text().contains(target)) {
            copy = Component.literal(literal.text().replace(target, replacement));
            copy.setStyle(component.getStyle());
        } else {
            copy = component.copy();
        }

        List<Component> siblings = copy.getSiblings();
        for (int i = 0; i < siblings.size(); i++) {
            siblings.set(i, replaceInComponent(siblings.get(i), target, replacement));
        }
        return copy;
    }

    private static Map<String, Map<String, String>> loadDisplayNames() {
        Map<String, Map<String, String>> loaded = displayNames;
        if (loaded != null) {
            return loaded;
        }
        synchronized (CustomGunSkinDisplayNames.class) {
            if (displayNames == null) {
                displayNames = readDisplayNames();
            }
            return displayNames;
        }
    }

    private static Map<String, Map<String, String>> readDisplayNames() {
        Map<String, Map<String, String>> result = new HashMap<>();
        try (InputStream input = CustomGunSkinDisplayNames.class.getResourceAsStream(SKINS_RESOURCE)) {
            if (input == null) {
                return Map.of();
            }
            JsonObject root = JsonParser.parseReader(new InputStreamReader(input, StandardCharsets.UTF_8)).getAsJsonObject();
            for (Map.Entry<String, JsonElement> gunEntry : root.entrySet()) {
                if (!gunEntry.getValue().isJsonObject()) {
                    continue;
                }
                Map<String, String> gunNames = new HashMap<>();
                for (Map.Entry<String, JsonElement> skinEntry : gunEntry.getValue().getAsJsonObject().entrySet()) {
                    if (!skinEntry.getValue().isJsonObject()) {
                        continue;
                    }
                    JsonObject skinObject = skinEntry.getValue().getAsJsonObject();
                    JsonElement displayName = skinObject.get("displayName");
                    if (displayName != null && displayName.isJsonPrimitive() && !displayName.getAsString().isBlank()) {
                        gunNames.put(skinEntry.getKey(), displayName.getAsString());
                    }
                }
                if (!gunNames.isEmpty()) {
                    result.put(gunEntry.getKey(), gunNames);
                }
            }
        } catch (RuntimeException | java.io.IOException exception) {
            LOGGER.warn("Could not read custom gun skin display names", exception);
        }
        return result;
    }
}
