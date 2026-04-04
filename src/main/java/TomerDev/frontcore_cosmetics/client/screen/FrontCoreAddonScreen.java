package TomerDev.frontcore_cosmetics.client.screen;

import com.mojang.blaze3d.platform.Window;
import net.minecraft.client.Minecraft;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public abstract class FrontCoreAddonScreen extends Screen {
    private static Integer savedGuiScale;
    private static int activeAddonScreens;
    private boolean frontcorecosmetics$registered;

    protected FrontCoreAddonScreen(Component title) {
        super(title);
    }

    protected int minimumGuiWidth() {
        return 0;
    }

    protected int minimumGuiHeight() {
        return 0;
    }

    public static void reconcileGuiScale(Minecraft client) {
        if (client == null) {
            return;
        }
        if (client.screen instanceof FrontCoreAddonScreen addonScreen) {
            addonScreen.frontcorecosmetics$registerIfNeeded();
            addonScreen.frontcorecosmetics$ensureGuiScaleFits();
            return;
        }
        restoreGuiScale(client);
    }

    @Override
    protected void init() {
        super.init();
    }

    @Override
    public void removed() {
        super.removed();
        if (!frontcorecosmetics$registered) {
            return;
        }
        frontcorecosmetics$registered = false;
        if (activeAddonScreens > 0) {
            activeAddonScreens--;
        }
        Minecraft client = Minecraft.getInstance();
        client.execute(() -> {
            if (activeAddonScreens <= 0 && !(client.screen instanceof FrontCoreAddonScreen)) {
                restoreGuiScale(client);
            }
        });
    }

    private void frontcorecosmetics$registerIfNeeded() {
        if (frontcorecosmetics$registered) {
            return;
        }
        frontcorecosmetics$registered = true;
        activeAddonScreens++;
    }

    private void frontcorecosmetics$ensureGuiScaleFits() {
        Minecraft client = Minecraft.getInstance();
        int requiredWidth = minimumGuiWidth();
        int requiredHeight = minimumGuiHeight();
        if (requiredWidth <= 0 || requiredHeight <= 0) {
            if (savedGuiScale == null) {
                savedGuiScale = currentGuiScale(client);
            }
            return;
        }

        int currentScale = currentGuiScale(client);
        if (savedGuiScale == null) {
            savedGuiScale = currentScale;
        }

        int preferredScale = savedGuiScale == null ? currentScale : savedGuiScale;
        int targetScale = bestFittingGuiScale(client.getWindow(), preferredScale, requiredWidth, requiredHeight);
        if (targetScale == currentScale) {
            return;
        }
        client.options.guiScale().set(targetScale);
        client.resizeDisplay();
    }

    private static int bestFittingGuiScale(Window window, int preferredScale, int requiredWidth, int requiredHeight) {
        if (preferredScale <= 0) {
            return preferredScale;
        }
        int framebufferWidth = Math.max(1, window.getWidth());
        int framebufferHeight = Math.max(1, window.getHeight());
        try {
            framebufferWidth = Math.max(1, (int) Window.class.getMethod("getScreenWidth").invoke(window));
            framebufferHeight = Math.max(1, (int) Window.class.getMethod("getScreenHeight").invoke(window));
        } catch (ReflectiveOperationException ignored) {
            try {
                framebufferWidth = Math.max(1, (int) Window.class.getMethod("getFramebufferWidth").invoke(window));
                framebufferHeight = Math.max(1, (int) Window.class.getMethod("getFramebufferHeight").invoke(window));
            } catch (ReflectiveOperationException ignoredAgain) {
                // Fall back to the raw window dimensions if no framebuffer-style accessors exist.
            }
        }
        int maxScaleByWidth = Math.max(1, framebufferWidth / Math.max(1, requiredWidth));
        int maxScaleByHeight = Math.max(1, framebufferHeight / Math.max(1, requiredHeight));
        int maxSafeScale = Math.max(1, Math.min(maxScaleByWidth, maxScaleByHeight));
        return Math.max(1, Math.min(preferredScale, maxSafeScale));
    }

    private static int currentGuiScale(Minecraft client) {
        OptionInstance<Integer> guiScale = client.options.guiScale();
        Integer value = guiScale.get();
        return value == null ? 1 : value;
    }

    private static void restoreGuiScale(Minecraft client) {
        if (client == null || savedGuiScale == null) {
            return;
        }
        int restoreScale = savedGuiScale;
        savedGuiScale = null;
        if (currentGuiScale(client) == restoreScale) {
            return;
        }
        client.options.guiScale().set(restoreScale);
        client.resizeDisplay();
    }
}
