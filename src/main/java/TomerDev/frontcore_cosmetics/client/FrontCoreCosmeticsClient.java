package TomerDev.frontcore_cosmetics.client;

import TomerDev.frontcore_cosmetics.client.screen.OwnedKillCardFrameSelectScreen;
import TomerDev.frontcore_cosmetics.client.screen.OwnedGunNameTagScreen;
import dev.tomerdev.mercfrontcore.client.screen.FrontCoreCosmeticsTabRegistry;

public final class FrontCoreCosmeticsClient {
    private FrontCoreCosmeticsClient() {
    }

    public static void registerClientTabs() {
        FrontCoreCosmeticsTabRegistry.register(
            new FrontCoreCosmeticsTabRegistry.CosmeticsTab(
                "frontcorecosmetics:name_tags",
                "Name Tags",
                250,
                OwnedGunNameTagScreen::new
            )
        );
        FrontCoreCosmeticsTabRegistry.register(
            new FrontCoreCosmeticsTabRegistry.CosmeticsTab(
                "frontcorecosmetics:kill_cards",
                "Kill Cards",
                300,
                OwnedKillCardFrameSelectScreen::new
            )
        );
    }
}
