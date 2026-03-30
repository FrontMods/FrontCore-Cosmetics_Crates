package TomerDev.frontcore_cosmetics;

import com.mojang.logging.LogUtils;
import java.lang.reflect.Method;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import org.slf4j.Logger;

@Mod(Frontcore_cosmetics.MODID)
public class Frontcore_cosmetics {
    public static final String MODID = "frontcorecosmetics";
    private static final Logger LOGGER = LogUtils.getLogger();

    public Frontcore_cosmetics(IEventBus modEventBus) {
        registerFrontCoreCosmetics();
    }

    public static boolean isFrontCoreLoaded() {
        try {
            Class<?> registryClass = Class.forName("dev.tomerdev.mercfrontcore.addon.FrontCoreAddonRegistry");
            Method isModLoadedMethod = registryClass.getMethod("isModLoaded", String.class);
            return Boolean.TRUE.equals(isModLoadedMethod.invoke(null, "mercfrontcore"));
        } catch (ReflectiveOperationException exception) {
            return false;
        }
    }

    private static void registerFrontCoreCosmetics() {
        try {
            Class<?> providerClass = Class.forName("dev.tomerdev.mercfrontcore.addon.JsonFrontCoreCosmeticProvider");
            Class<?> providerInterface = Class.forName("dev.tomerdev.mercfrontcore.addon.FrontCoreCosmeticProvider");
            Class<?> registryClass = Class.forName("dev.tomerdev.mercfrontcore.addon.FrontCoreCosmeticRegistry");
            Object provider = providerClass
                    .getConstructor(String.class, String.class, String.class, Class.class, String.class, String.class)
                    .newInstance(
                            "frontcorecosmetics",
                            "FrontCore Cosmetics",
                            "1.0.0",
                            Frontcore_cosmetics.class,
                            "frontcorecosmetics/custom_gun_skins.json",
                            "frontcorecosmetics/gun_patterns.json"
                    );

            Method registerMethod = registryClass.getMethod("register", providerInterface);
            registerMethod.invoke(null, provider);
        } catch (ReflectiveOperationException exception) {
            LOGGER.warn("FrontCore cosmetics registration skipped: FrontCore cosmetics API is not available", exception);
        }
    }
}
