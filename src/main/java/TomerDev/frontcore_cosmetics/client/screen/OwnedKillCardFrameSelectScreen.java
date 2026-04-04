package TomerDev.frontcore_cosmetics.client.screen;

import dev.tomerdev.mercfrontcore.addon.FrontCoreCosmeticProvider;
import dev.tomerdev.mercfrontcore.addon.FrontCoreCosmeticRegistry;
import dev.tomerdev.mercfrontcore.client.api.FrontCoreCosmeticsClientApi;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceLocation;

public final class OwnedKillCardFrameSelectScreen extends FrontCoreAddonScreen {
    private static final int TAB_GAP = 10;
    private static final int SKINS_TAB_WIDTH = 84;
    private static final int PATTERNS_TAB_WIDTH = 96;
    private static final int NAMETAG_TAB_WIDTH = 96;
    private static final int FRAMES_TAB_WIDTH = 96;
    private static final int TAB_HEIGHT = 20;
    private static final int HEADER_TITLE_Y = 12;
    private static final int TAB_Y = 30;
    private static final int SECTION_LABEL_Y = 64;
    private static final String DEFAULT_FRAME = "default";

    private final Screen parent;
    private final List<FrameEntry> visibleEntries = new ArrayList<>();
    private int page;
    private String pendingSelectedFrameId;
    private String selectedFrameId = DEFAULT_FRAME;
    private String previewFrameId = DEFAULT_FRAME;

    public OwnedKillCardFrameSelectScreen(Object parent) {
        super(Component.literal("Kill Card Cosmetics"));
        this.parent = parent instanceof Screen screen ? screen : null;
    }

    @Override
    protected int minimumGuiWidth() {
        return 460;
    }

    @Override
    protected int minimumGuiHeight() {
        return 240;
    }

    @Override
    protected void init() {
        visibleEntries.clear();
        selectedFrameId = pendingSelectedFrameId == null || pendingSelectedFrameId.isBlank()
            ? selectedFrame()
            : pendingSelectedFrameId;
        previewFrameId = selectedFrameId;

        int totalTabWidth = SKINS_TAB_WIDTH + TAB_GAP + PATTERNS_TAB_WIDTH + TAB_GAP + NAMETAG_TAB_WIDTH + TAB_GAP + FRAMES_TAB_WIDTH;
        int tabsLeft = width / 2 - totalTabWidth / 2;
        addRenderableWidget(Button.builder(Component.literal("Skins"), button -> closeToParent())
            .bounds(tabsLeft, TAB_Y, SKINS_TAB_WIDTH, TAB_HEIGHT).build());
        addRenderableWidget(Button.builder(Component.literal("Patterns"), button -> closeToParent())
            .bounds(tabsLeft + SKINS_TAB_WIDTH + TAB_GAP, TAB_Y, PATTERNS_TAB_WIDTH, TAB_HEIGHT).build());
        addRenderableWidget(Button.builder(Component.literal("Name Tags"), button -> Minecraft.getInstance().setScreen(new OwnedGunNameTagScreen(parent)))
            .bounds(tabsLeft + SKINS_TAB_WIDTH + TAB_GAP + PATTERNS_TAB_WIDTH + TAB_GAP, TAB_Y, NAMETAG_TAB_WIDTH, TAB_HEIGHT).build());
        Button framesTab = addRenderableWidget(Button.builder(Component.literal("Kill Cards"), button -> {})
            .bounds(tabsLeft + SKINS_TAB_WIDTH + TAB_GAP + PATTERNS_TAB_WIDTH + TAB_GAP + NAMETAG_TAB_WIDTH + TAB_GAP, TAB_Y, FRAMES_TAB_WIDTH, TAB_HEIGHT).build());
        framesTab.active = false;

        List<String> frames = sortedFrames();
        int pageSize = Math.max(1, (listEndY() - listStartY()) / 24);
        int pageCount = Math.max(1, (int) Math.ceil(frames.size() / (double) pageSize));
        page = Math.max(0, Math.min(page, pageCount - 1));

        int start = page * pageSize;
        int end = Math.min(frames.size(), start + pageSize);
        int y = listStartY();
        for (int i = start; i < end; i++) {
            String frameId = frames.get(i);
            boolean selected = frameId.equalsIgnoreCase(selectedFrameId);
            Button button = addRenderableWidget(Button.builder(
                Component.empty()
                    .append(Component.literal(selected ? "> " : "").withStyle(ChatFormatting.GOLD))
                    .append(Component.literal(displayName(frameId)).withStyle(getFrameStyle(frameId))),
                pressed -> {
                    FrontCoreCosmeticsClientApi.selectKillCardFrame(frameId);
                    pendingSelectedFrameId = frameId;
                    selectedFrameId = frameId;
                    previewFrameId = frameId;
                    rebuildWidgets();
                }
            ).bounds(listX(), y, listWidth(), 20).build());
            visibleEntries.add(new FrameEntry(frameId, button));
            y += 24;
        }

        int footerY = height - 28;
        int backX = width / 2 - 40;
        int leftX = backX - 32;
        int rightX = backX + 92;

        Button left = addRenderableWidget(Button.builder(Component.literal("<"), button -> {
            page = Math.max(0, page - 1);
            rebuildWidgets();
        }).bounds(leftX, footerY, 20, 20).build());
        left.active = page > 0;

        Button right = addRenderableWidget(Button.builder(Component.literal(">"), button -> {
            page = Math.min(pageCount - 1, page + 1);
            rebuildWidgets();
        }).bounds(rightX, footerY, 20, 20).build());
        right.active = page + 1 < pageCount;

        addRenderableWidget(Button.builder(Component.translatable("gui.back"), button -> closeToParent())
            .bounds(backX, footerY, 80, 20).build());
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        updatePreview(mouseX, mouseY);
        renderBackground(guiGraphics, mouseX, mouseY, partialTick);
        super.render(guiGraphics, mouseX, mouseY, partialTick);

        guiGraphics.drawCenteredString(font, title, width / 2, HEADER_TITLE_Y, 0xFFFFFF);
        guiGraphics.drawString(font, Component.literal("Owned Frames").withStyle(ChatFormatting.GOLD), listX(), listStartY() - 18, 0xFFFFFFFF);
        guiGraphics.drawString(font, Component.literal("Preview").withStyle(ChatFormatting.GOLD), previewPanelLeft() + 8, previewPanelTop() - 18, 0xFFFFFFFF);
        renderPreview(guiGraphics);

        if (FrontCoreCosmeticsClientApi.getOwnedKillCardFrames().stream().noneMatch(frame -> !DEFAULT_FRAME.equalsIgnoreCase(frame))) {
            guiGraphics.drawCenteredString(font, Component.literal("You do not own any granted kill-card frames yet."), width / 2, height / 2 + 26, 0xFFFFFF);
        }
    }

    private void updatePreview(int mouseX, int mouseY) {
        previewFrameId = selectedFrameId;
        for (FrameEntry entry : visibleEntries) {
            if (entry.button.isMouseOver(mouseX, mouseY)) {
                previewFrameId = entry.frameId;
                return;
            }
        }
    }

    private void renderPreview(GuiGraphics guiGraphics) {
        int previewX = previewX();
        int previewY = previewCardY();
        int previewPanelLeft = previewPanelLeft();
        int previewPanelTop = previewPanelTop();
        int panelWidth = previewPanelWidth();
        int panelHeight = previewPanelHeight();
        guiGraphics.fill(previewPanelLeft, previewPanelTop, previewPanelLeft + panelWidth, previewPanelTop + panelHeight, 0x78000000);
        guiGraphics.renderOutline(previewPanelLeft, previewPanelTop, panelWidth, panelHeight, 0x775F5F5F);
        guiGraphics.fill(previewX, previewY, previewX + 200, previewY + 43, 0xD01A1A1A);
        guiGraphics.renderOutline(previewX, previewY, 200, 43, 0xFF6A6A6A);
        guiGraphics.drawString(font, Component.literal("Killed By: [merc] TIDIpc"), previewX + 6, previewY + 6, 0xFFFFFFFF);
        guiGraphics.drawString(font, Component.literal("HP: 20.00").withStyle(Style.EMPTY.withColor(0x33FF66)), previewX + 6, previewY + 18, 0xFFFFFFFF);
        guiGraphics.drawString(font, Component.literal("Using: TIDIpc's Kbk wz.29"), previewX + 6, previewY + 30, 0xFFFFFFFF);

        if (DEFAULT_FRAME.equalsIgnoreCase(previewFrameId)) {
            return;
        }
        FrontCoreCosmeticsClientApi.KillCardFrameView frame = FrontCoreCosmeticsClientApi.getKillCardFrame(previewFrameId);
        if (frame == null || frame.textureId() == null || frame.textureId().isBlank()) {
            return;
        }
        ResourceLocation texture = ResourceLocation.parse(frame.textureId());
        guiGraphics.blit(texture, previewX, previewY, 200, 43, 0.0f, 0.0f, frame.width(), frame.height(), frame.width(), frame.height());
        guiGraphics.drawString(
            font,
            Component.literal(frame.displayName()).withStyle(getFrameStyle(previewFrameId)),
            previewPanelLeft + 8,
            previewY + 49,
            0xFFFFFFFF
        );
    }

    private void closeToParent() {
        Minecraft.getInstance().setScreen(parent);
    }

    private List<String> sortedFrames() {
        List<String> frames = new ArrayList<>(FrontCoreCosmeticsClientApi.getOwnedKillCardFrames());
        frames.sort(Comparator
            .comparingInt((String frameId) -> rarityIndex(FrontCoreCosmeticRegistry.getKillCardFrameRarity(frameId))).reversed()
            .thenComparing(String::toString, String.CASE_INSENSITIVE_ORDER));
        frames.removeIf(frameId -> DEFAULT_FRAME.equalsIgnoreCase(frameId));
        frames.add(0, DEFAULT_FRAME);
        return frames;
    }

    private String selectedFrame() {
        String selected = FrontCoreCosmeticsClientApi.getSelectedKillCardFrame();
        return selected == null || selected.isBlank() ? DEFAULT_FRAME : selected;
    }

    private int listX() {
        return contentLeft();
    }

    private int listStartY() {
        return 82;
    }

    private int listEndY() {
        return height - 50;
    }

    private int previewX() {
        return previewPanelLeft() + Math.max(8, (previewPanelWidth() - 200) / 2);
    }

    private int previewCardY() {
        return previewPanelTop() + 8;
    }

    private int previewPanelLeft() {
        return listX() + listWidth() + columnGap();
    }

    private int previewPanelTop() {
        return 74;
    }

    private int listWidth() {
        int available = availableContentWidth();
        int idealTotal = preferredListWidth() + columnGap() + preferredPreviewPanelWidth();
        if (available >= idealTotal) {
            return preferredListWidth();
        }
        int maxAllowed = available - previewMinWidth() - columnGap();
        return Math.max(listMinWidth(), Math.min(preferredListWidth(), maxAllowed));
    }

    private int previewPanelWidth() {
        int remaining = availableContentWidth() - listWidth() - columnGap();
        return Math.max(previewMinWidth(), Math.min(preferredPreviewPanelWidth(), remaining));
    }

    private int previewPanelHeight() {
        return 76;
    }

    private int footerY() {
        return height - 28;
    }

    private int availableContentWidth() {
        return Math.max(listMinWidth() + columnGap() + previewMinWidth(), width - 40);
    }

    private int preferredPreviewPanelWidth() {
        return 300;
    }

    private int preferredListWidth() {
        return 300;
    }

    private int listMinWidth() {
        return 180;
    }

    private int previewMinWidth() {
        return 216;
    }

    private int contentLeft() {
        return Math.max(20, width / 2 - actualContentWidth() / 2);
    }

    private int actualContentWidth() {
        return listWidth() + columnGap() + previewPanelWidth();
    }

    private int columnGap() {
        return 20;
    }

    private String displayName(String frameId) {
        if (DEFAULT_FRAME.equalsIgnoreCase(frameId)) {
            return "Default";
        }
        return FrontCoreCosmeticsClientApi.getKillCardFrameDisplayName(frameId);
    }

    private static Style getFrameStyle(String frameId) {
        if (frameId == null || frameId.isBlank() || DEFAULT_FRAME.equalsIgnoreCase(frameId)) {
            return Style.EMPTY.withColor(0xFFFFFFFF);
        }
        return Style.EMPTY.withColor(rarityColor(FrontCoreCosmeticRegistry.getKillCardFrameRarity(frameId)));
    }

    private static int rarityIndex(String rarity) {
        return switch (rarity.toUpperCase(Locale.ROOT)) {
            case "COAL" -> 1;
            case "IRON" -> 2;
            case "LAPIS" -> 3;
            case "GOLD" -> 4;
            case "DIAMOND" -> 5;
            case "OBSIDIAN" -> 6;
            default -> 0;
        };
    }

    private static int rarityColor(String rarity) {
        return switch (rarity.toUpperCase(Locale.ROOT)) {
            case "IRON" -> 0xFF3C94F2;
            case "LAPIS" -> 0xFF5F51CC;
            case "GOLD" -> 0xFFD86CCD;
            case "DIAMOND" -> 0xFFE84558;
            case "OBSIDIAN" -> 0xFFFFC438;
            default -> 0xFF7AAACC;
        };
    }

    private record FrameEntry(String frameId, Button button) {
    }
}
