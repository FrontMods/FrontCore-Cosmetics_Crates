package TomerDev.frontcore_cosmetics.client.screen;

import dev.tomerdev.mercfrontcore.client.api.FrontCoreGunNameTagsClientApi;
import dev.tomerdev.mercfrontcore.client.screen.FrontCoreCosmeticsTabRegistry;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class OwnedGunNameTagScreen extends FrontCoreAddonScreen {
    private static final int TAB_GAP = 10;
    private static final int SKINS_TAB_WIDTH = 84;
    private static final int PATTERNS_TAB_WIDTH = 96;
    private static final int NAMETAG_TAB_WIDTH = 96;
    private static final int KILLCARD_TAB_WIDTH = 96;
    private static final int TAB_HEIGHT = 20;
    private static final int HEADER_TITLE_Y = 12;
    private static final int TAB_Y = 30;
    private static final int SECTION_LABEL_Y = 64;
    private static final int PREVIEW_PANEL_WIDTH = 252;
    private static final int PREVIEW_PANEL_HEIGHT = 176;

    private final Screen parent;
    private final List<GunEntry> visibleEntries = new ArrayList<>();
    private int page;
    private String selectedGunId = "";
    private EditBox nameField;
    private String statusMessage = "";
    private int statusColor = 0xFFFFFFFF;

    public OwnedGunNameTagScreen(Object parent) {
        super(Component.literal("Gun Name Tags"));
        this.parent = parent instanceof Screen screen ? screen : null;
    }

    @Override
    protected int minimumGuiWidth() {
        return 460;
    }

    @Override
    protected int minimumGuiHeight() {
        return 260;
    }

    @Override
    protected void init() {
        visibleEntries.clear();
        List<FrontCoreGunNameTagsClientApi.GunRenameView> guns = FrontCoreGunNameTagsClientApi.getRenameableGuns();
        if (!guns.isEmpty() && guns.stream().noneMatch(gun -> gun.gunId().equals(selectedGunId))) {
            selectedGunId = guns.get(0).gunId();
        }

        int totalTabWidth = SKINS_TAB_WIDTH + TAB_GAP + PATTERNS_TAB_WIDTH + TAB_GAP + NAMETAG_TAB_WIDTH + TAB_GAP + KILLCARD_TAB_WIDTH;
        int tabsLeft = width / 2 - totalTabWidth / 2;
        addRenderableWidget(Button.builder(Component.literal("Skins"), button -> closeToParent())
            .bounds(tabsLeft, TAB_Y, SKINS_TAB_WIDTH, TAB_HEIGHT).build());
        addRenderableWidget(Button.builder(Component.literal("Patterns"), button -> closeToParent())
            .bounds(tabsLeft + SKINS_TAB_WIDTH + TAB_GAP, TAB_Y, PATTERNS_TAB_WIDTH, TAB_HEIGHT).build());
        Button nameTagsTab = addRenderableWidget(Button.builder(Component.literal("Name Tags"), button -> {})
            .bounds(tabsLeft + SKINS_TAB_WIDTH + TAB_GAP + PATTERNS_TAB_WIDTH + TAB_GAP, TAB_Y, NAMETAG_TAB_WIDTH, TAB_HEIGHT).build());
        nameTagsTab.active = false;
        addRenderableWidget(Button.builder(Component.literal("Kill Cards"), button ->
            Minecraft.getInstance().setScreen(new OwnedKillCardFrameSelectScreen(parent)))
            .bounds(tabsLeft + SKINS_TAB_WIDTH + TAB_GAP + PATTERNS_TAB_WIDTH + TAB_GAP + NAMETAG_TAB_WIDTH + TAB_GAP, TAB_Y, KILLCARD_TAB_WIDTH, TAB_HEIGHT).build());

        int pageSize = Math.max(1, (listEndY() - listStartY()) / 24);
        int pageCount = Math.max(1, (int) Math.ceil(guns.size() / (double) pageSize));
        page = Math.max(0, Math.min(page, pageCount - 1));

        int start = page * pageSize;
        int end = Math.min(guns.size(), start + pageSize);
        int y = listStartY();
        for (int i = start; i < end; i++) {
            FrontCoreGunNameTagsClientApi.GunRenameView gun = guns.get(i);
            boolean selected = gun.gunId().equals(selectedGunId);
            Button button = addRenderableWidget(Button.builder(
                Component.empty()
                    .append(Component.literal(selected ? "> " : "").withStyle(ChatFormatting.GOLD))
                    .append(Component.literal(gun.displayName()).withStyle(ChatFormatting.WHITE)),
                pressed -> {
                    selectedGunId = gun.gunId();
                    syncFieldFromSelection();
                    rebuildWidgets();
                }
            ).bounds(listX(), y, listWidth(), 20).build());
            visibleEntries.add(new GunEntry(gun.gunId(), button));
            y += 24;
        }

        nameField = addRenderableWidget(new EditBox(font, previewPanelLeft() + 10, inputY(), previewPanelWidth() - 20, 20, Component.empty()));
        nameField.setMaxLength(32);
        nameField.setTextColor(0xFFFFFFFF);
        nameField.setTextColorUneditable(0xFFFFFFFF);
        nameField.setBordered(true);
        nameField.setHint(Component.literal("Enter new gun name").withStyle(ChatFormatting.DARK_GRAY));
        syncFieldFromSelection();

        addRenderableWidget(Button.builder(Component.literal("Apply Name Tag"), button -> applyNameTag())
            .bounds(previewPanelLeft() + 10, applyButtonY(), previewPanelWidth() - 20, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Clear Name"), button -> clearNameTag())
            .bounds(previewPanelLeft() + 10, clearButtonY(), previewPanelWidth() - 20, 20).build());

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
        renderBackground(guiGraphics, mouseX, mouseY, partialTick);
        super.render(guiGraphics, mouseX, mouseY, partialTick);

        guiGraphics.drawCenteredString(font, title, width / 2, HEADER_TITLE_Y, 0xFFFFFF);
        guiGraphics.drawString(font, Component.literal("Owned Guns").withStyle(ChatFormatting.GOLD), listX(), listStartY() - 18, 0xFFFFFFFF);
        guiGraphics.drawString(font, Component.literal("Preview").withStyle(ChatFormatting.GOLD), previewPanelLeft() + 8, 62, 0xFFFFFFFF);
        guiGraphics.drawString(
            font,
            Component.literal("Available Tags: " + FrontCoreGunNameTagsClientApi.getAvailableNameTags()).withStyle(ChatFormatting.GOLD),
            previewPanelLeft() + previewPanelWidth() - 8 - font.width("Available Tags: " + FrontCoreGunNameTagsClientApi.getAvailableNameTags()),
            62,
            0xFFFFFFFF
        );
        renderPreview(guiGraphics);

        if (FrontCoreGunNameTagsClientApi.getRenameableGuns().isEmpty()) {
            guiGraphics.drawCenteredString(font, Component.literal("You do not own any permanent gun skins to rename yet."), width / 2, height / 2 + 22, 0xFFFFFF);
        }
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (nameField != null && nameField.isFocused() && (keyCode == 257 || keyCode == 335)) {
            applyNameTag();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    private void renderPreview(GuiGraphics guiGraphics) {
        FrontCoreGunNameTagsClientApi.GunRenameView selected = selectedGun();
        int panelLeft = previewPanelLeft();
        int panelTop = previewPanelTop();
        int panelWidth = previewPanelWidth();
        int panelHeight = previewPanelHeight();
        guiGraphics.fill(panelLeft, panelTop, panelLeft + panelWidth, panelTop + panelHeight, 0x78000000);
        guiGraphics.renderOutline(panelLeft, panelTop, panelWidth, panelHeight, 0x775F5F5F);

        if (selected == null) {
            guiGraphics.drawString(font, Component.literal("Select a gun to rename."), panelLeft + 8, panelTop + 12, 0xFFFFFFFF);
            return;
        }

        guiGraphics.drawString(font, Component.literal(selected.displayName()), panelLeft + 8, panelTop + 10, 0xFFFFFFFF);
        guiGraphics.drawString(
            font,
            Component.empty()
                .append(Component.literal("Skin: " + readableSkin(selected.selectedSkin())).withStyle(ChatFormatting.GRAY))
                .append(Component.literal("  "))
                .append(Component.literal("Current Name: ").withStyle(ChatFormatting.GRAY))
                .append(Component.literal(selected.customName().isBlank() ? "Default" : selected.customName())
                    .withStyle(selected.customName().isBlank() ? ChatFormatting.DARK_GRAY : ChatFormatting.AQUA)),
            panelLeft + 8,
            panelTop + 28,
            0xFFFFFFFF
        );
        guiGraphics.drawString(
            font,
            Component.literal(buildPreviewName(selected)),
            panelLeft + 8,
            panelTop + 52,
            FrontCoreGunNameTagsClientApi.getPreviewColor(selected.gunId(), selected.selectedSkin())
        );
        if (!statusMessage.isBlank()) {
            guiGraphics.drawString(font, Component.literal(statusMessage), panelLeft + 10, tagsY(), statusColor);
        }
    }

    private void applyNameTag() {
        FrontCoreGunNameTagsClientApi.GunRenameView selected = selectedGun();
        if (selected == null || nameField == null) {
            return;
        }

        String normalized = FrontCoreGunNameTagsClientApi.normalizeCustomName(nameField.getValue());
        if (normalized.isBlank()) {
            setStatus("Enter a name or use Clear Name.", 0xFFFF8080);
            return;
        }
        if (normalized.equals(selected.customName())) {
            setStatus("That gun already has this name.", 0xFFFFD070);
            return;
        }
        if (!FrontCoreGunNameTagsClientApi.applyNameTag(selected.gunId(), normalized)) {
            setStatus("You do not have any gun name tags left.", 0xFFFF8080);
            return;
        }
        setStatus("Name tag applied.", 0xFF80FF80);
        rebuildWidgets();
    }

    private void clearNameTag() {
        FrontCoreGunNameTagsClientApi.GunRenameView selected = selectedGun();
        if (selected == null) {
            return;
        }
        if (selected.customName().isBlank()) {
            setStatus("That gun is already using its default name.", 0xFFFFD070);
            return;
        }
        FrontCoreGunNameTagsClientApi.applyNameTag(selected.gunId(), "");
        setStatus("Custom gun name cleared.", 0xFF80FF80);
        rebuildWidgets();
    }

    private void syncFieldFromSelection() {
        if (nameField == null) {
            return;
        }
        FrontCoreGunNameTagsClientApi.GunRenameView selected = selectedGun();
        nameField.setValue(selected == null ? "" : selected.customName());
        nameField.setCursorPosition(nameField.getValue().length());
    }

    private FrontCoreGunNameTagsClientApi.GunRenameView selectedGun() {
        for (FrontCoreGunNameTagsClientApi.GunRenameView gun : FrontCoreGunNameTagsClientApi.getRenameableGuns()) {
            if (gun.gunId().equals(selectedGunId)) {
                return gun;
            }
        }
        return null;
    }

    private void closeToParent() {
        Minecraft.getInstance().setScreen(parent);
    }

    private void setStatus(String message, int color) {
        statusMessage = message == null ? "" : message;
        statusColor = color;
    }

    private static String readableSkin(String skinId) {
        return skinId == null || skinId.isBlank() ? "default" : skinId;
    }

    private String buildPreviewName(FrontCoreGunNameTagsClientApi.GunRenameView selected) {
        if (selected == null) {
            return "";
        }
        String typedName = nameField == null ? "" : FrontCoreGunNameTagsClientApi.normalizeCustomName(nameField.getValue());
        String effectiveName = typedName.isBlank() ? selected.customName() : typedName;
        return effectiveName.isBlank() ? selected.displayName() : selected.displayName() + " | " + effectiveName;
    }

    private int listX() {
        return contentLeft();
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

    private int listStartY() {
        return 82;
    }

    private int listEndY() {
        return height - 50;
    }

    private int previewPanelLeft() {
        return listX() + listWidth() + columnGap();
    }

    private int previewPanelTop() {
        return 74;
    }

    private int previewPanelWidth() {
        int remaining = availableContentWidth() - listWidth() - columnGap();
        return Math.max(previewMinWidth(), Math.min(preferredPreviewPanelWidth(), remaining));
    }

    private int previewPanelHeight() {
        int maxAllowed = footerY() - previewPanelTop() - 8;
        return Math.max(120, Math.min(PREVIEW_PANEL_HEIGHT, maxAllowed));
    }

    private int footerY() {
        return height - 28;
    }

    private int panelBottom() {
        return previewPanelTop() + previewPanelHeight();
    }

    private int inputY() {
        return panelBottom() - 78;
    }

    private int applyButtonY() {
        return panelBottom() - 54;
    }

    private int clearButtonY() {
        return panelBottom() - 30;
    }

    private int tagsY() {
        return inputY() - 14;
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
        return 220;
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

    private record GunEntry(String gunId, Button button) {
    }
}
