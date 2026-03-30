package TomerDev.frontcore_cosmetics;

import com.mojang.logging.LogUtils;
import dev.tomerdev.mercfrontcore.addon.FrontCoreCosmeticRegistry;
import dev.tomerdev.mercfrontcore.addon.JsonFrontCoreCosmeticProvider;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.ModList;
import org.slf4j.Logger;

@Mod(Frontcore_cosmetics.MODID)
public class Frontcore_cosmetics {
    public static final String MODID = "frontcorecosmetics";
    private static final Logger LOGGER = LogUtils.getLogger();

    public Frontcore_cosmetics(IEventBus modEventBus) {
        if (isFrontCoreLoaded()) {
            registerFrontCoreCosmetics();
        } else {
            LOGGER.warn("FrontCore Cosmetics loaded without mercfrontcore present. Cosmetic provider registration was skipped.");
        }
    }

    public static boolean isFrontCoreLoaded() {
        return ModList.get().isLoaded("mercfrontcore");
    }

    private static void registerFrontCoreCosmetics() {
        FrontCoreCosmeticRegistry.register(new JsonFrontCoreCosmeticProvider(
            MODID,
            "FrontCore Cosmetics",
            "1.0.0",
            Frontcore_cosmetics.class,
            "frontcorecosmetics/custom_gun_skins.json",
            "frontcorecosmetics/gun_patterns.json"
        ));
    }
}
