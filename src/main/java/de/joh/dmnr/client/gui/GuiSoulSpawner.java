package de.joh.dmnr.client.gui;

import com.mna.gui.GuiTextures;
import com.mna.items.ItemInit;
import com.mojang.blaze3d.systems.RenderSystem;
import de.joh.dmnr.common.block.entity.SoulSpawnerBlockEntity;
import de.joh.dmnr.common.block.entity.SoulSpawnerStatus;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FastColor;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Locale;

/**
 * GUI of the Soul Spawner, in the style of the {@link GuiTransposer}: the slot for the sword with the interval and the
 * wear (or the bonus of a relic), the slot for the Crystal Phylactery with the monster, the progress, the storage
 * and the status.
 * @see ContainerSoulSpawner
 * @author Joh0210
 */
public class GuiSoulSpawner extends AbstractContainerScreen<ContainerSoulSpawner> {
    private static final int TEXT_COLOR = FastColor.ARGB32.color(255, 49, 49, 49);
    private static final int INFO_COLOR = FastColor.ARGB32.color(255, 98, 70, 34);
    private static final int BONUS_COLOR = FastColor.ARGB32.color(255, 112, 40, 150);
    private static final int FRAME_COLOR = FastColor.ARGB32.color(255, 98, 70, 34);
    private static final int SLOT_COLOR = FastColor.ARGB32.color(255, 226, 199, 145);
    private static final int FADE_COLOR = FastColor.ARGB32.color(170, 226, 199, 145);
    private static final int READY_COLOR = FastColor.ARGB32.color(255, 38, 110, 42);
    private static final int WARNING_COLOR = FastColor.ARGB32.color(255, 150, 95, 0);
    private static final int ERROR_COLOR = FastColor.ARGB32.color(255, 150, 30, 30);

    private static final int VELLUM_WIDTH = 213;
    private static final int VELLUM_HEIGHT = 256;
    private static final int GUI_WIDTH = 176;
    private static final int VELLUM_GUI_HEIGHT = 133;
    private static final int INVENTORY_HEIGHT = 90;

    private static final int TITLE_Y = 8;
    private static final int SLOT_SIZE = 18;
    private static final int TEXT_X = 40;
    private static final int BONUS_GAP = 6;
    private static final int PROGRESS_X = 8;
    private static final int PROGRESS_Y = 63;
    private static final int PROGRESS_WIDTH = 160;
    private static final int PROGRESS_HEIGHT = 5;
    private static final int STATUS_Y = 111;
    private static final int STATUS_WIDTH = 156;
    private static final int TOOLTIP_WIDTH = 160;

    private final ItemStack weaponIcon = new ItemStack(Items.IRON_SWORD);
    private final ItemStack phylacteryIcon = new ItemStack(ItemInit.CRYSTAL_PHYLACTERY.get());

    public GuiSoulSpawner(ContainerSoulSpawner container, Inventory inventory, Component title) {
        super(container, inventory, title);
        this.imageWidth = GUI_WIDTH;
        this.imageHeight = ContainerSoulSpawner.INVENTORY_Y + INVENTORY_HEIGHT;
    }

    @Override
    public void render(@NotNull GuiGraphics pGuiGraphics, int pMouseX, int pMouseY, float pPartialTick) {
        super.render(pGuiGraphics, pMouseX, pMouseY, pPartialTick);
        renderTooltip(pGuiGraphics, pMouseX, pMouseY);
    }

    @Override
    protected void renderBg(@NotNull GuiGraphics pGuiGraphics, float pPartialTick, int pMouseX, int pMouseY) {
        RenderSystem.enableBlend();
        pGuiGraphics.blit(GuiTextures.Items.SPELL_RECIPE, leftPos, topPos, GUI_WIDTH, VELLUM_GUI_HEIGHT, 0, 0, VELLUM_WIDTH, VELLUM_HEIGHT, 256, 256);
        RenderSystem.disableBlend();
        pGuiGraphics.blit(GuiTextures.Widgets.STANDALONE_INVENTORY_TEXTURE, leftPos, topPos + ContainerSoulSpawner.INVENTORY_Y,
                0, 0, GUI_WIDTH, INVENTORY_HEIGHT, GUI_WIDTH, INVENTORY_HEIGHT);

        for (int i = 0; i < SoulSpawnerBlockEntity.EQUIPMENT_SLOTS + SoulSpawnerBlockEntity.STORAGE_SLOTS; i++) {
            renderSlotFrame(pGuiGraphics, menu.getSlot(i));
        }
        renderIcon(pGuiGraphics, menu.getSlot(SoulSpawnerBlockEntity.SLOT_WEAPON), weaponIcon);
        renderIcon(pGuiGraphics, menu.getSlot(SoulSpawnerBlockEntity.SLOT_PHYLACTERY), phylacteryIcon);

        int x = leftPos + PROGRESS_X;
        int y = topPos + PROGRESS_Y;
        pGuiGraphics.fill(x - 1, y, x + PROGRESS_WIDTH + 1, y + PROGRESS_HEIGHT, FRAME_COLOR);
        pGuiGraphics.fill(x, y + 1, x + PROGRESS_WIDTH, y + PROGRESS_HEIGHT - 1, SLOT_COLOR);
        pGuiGraphics.fill(x, y + 1, x + Math.round(PROGRESS_WIDTH * menu.getProgress()), y + PROGRESS_HEIGHT - 1, BONUS_COLOR);
    }

    private void renderSlotFrame(GuiGraphics pGuiGraphics, Slot slot) {
        int x = leftPos + slot.x - 1;
        int y = topPos + slot.y - 1;
        pGuiGraphics.fill(x, y, x + SLOT_SIZE, y + SLOT_SIZE, FRAME_COLOR);
        pGuiGraphics.fill(x + 1, y + 1, x + SLOT_SIZE - 1, y + SLOT_SIZE - 1, SLOT_COLOR);
    }

    private void renderIcon(GuiGraphics pGuiGraphics, Slot slot, ItemStack icon) {
        if (slot.hasItem()) {
            return;
        }
        int x = leftPos + slot.x;
        int y = topPos + slot.y;
        pGuiGraphics.renderFakeItem(icon, x, y);
        pGuiGraphics.pose().pushPose();
        pGuiGraphics.pose().translate(0, 0, 200);
        pGuiGraphics.fill(x, y, x + SLOT_SIZE - 2, y + SLOT_SIZE - 2, FADE_COLOR);
        pGuiGraphics.pose().popPose();
    }

    @Override
    protected void renderLabels(@NotNull GuiGraphics pGuiGraphics, int pMouseX, int pMouseY) {
        pGuiGraphics.drawString(font, title, (imageWidth - font.width(title)) / 2, TITLE_Y, TEXT_COLOR, false);

        boolean hasWear = menu.getWear() > 0;
        int intervalY = ContainerSoulSpawner.WEAPON_SLOT_Y + (hasWear ? 0 : font.lineHeight / 2);
        Component interval = getIntervalText();
        pGuiGraphics.drawString(font, interval, TEXT_X, intervalY, TEXT_COLOR, false);
        Component bonus = getBonusText();
        if (bonus != null) {
            pGuiGraphics.drawString(font, bonus, TEXT_X + font.width(interval) + BONUS_GAP, intervalY, BONUS_COLOR, false);
        }
        if (hasWear) {
            pGuiGraphics.drawString(font, Component.translatable("gui.dmnr.soul_spawner.wear", menu.getWear()), TEXT_X, intervalY + font.lineHeight, INFO_COLOR, false);
        }

        EntityType<?> mob = menu.getMob();
        pGuiGraphics.drawString(font, Component.translatable("gui.dmnr.soul_spawner.mob"), TEXT_X, ContainerSoulSpawner.PHYLACTERY_SLOT_Y, TEXT_COLOR, false);
        pGuiGraphics.drawString(font, mob == null ? Component.translatable("gui.dmnr.soul_spawner.mob.none") : mob.getDescription(),
                TEXT_X, ContainerSoulSpawner.PHYLACTERY_SLOT_Y + font.lineHeight, INFO_COLOR, false);

        SoulSpawnerStatus status = menu.getStatus();
        int color = switch (status) {
            case WORKING -> READY_COLOR;
            case POWERED -> WARNING_COLOR;
            default -> ERROR_COLOR;
        };
        List<FormattedCharSequence> lines = font.split(status.getText(), STATUS_WIDTH);
        for (int i = 0; i < lines.size(); i++) {
            FormattedCharSequence line = lines.get(i);
            pGuiGraphics.drawString(font, line, (imageWidth - font.width(line)) / 2, STATUS_Y + i * font.lineHeight, color, false);
        }
    }

    private @Nullable Component getBonusText() {
        if (menu.getTimeReduction() > 0) {
            return Component.translatable("gui.dmnr.soul_spawner.time_reduction", menu.getTimeReduction());
        }
        return menu.getLootingBonus() > 0 ? Component.translatable("gui.dmnr.soul_spawner.looting", menu.getLootingBonus()) : null;
    }

    private Component getIntervalText() {
        float interval = menu.getInterval();
        return interval <= 0
                ? Component.translatable("gui.dmnr.soul_spawner.interval.none")
                : Component.translatable("gui.dmnr.soul_spawner.interval", String.format(Locale.ROOT, "%.1f", interval));
    }

    @Override
    protected void renderTooltip(@NotNull GuiGraphics pGuiGraphics, int pX, int pY) {
        super.renderTooltip(pGuiGraphics, pX, pY);

        if (!menu.getCarried().isEmpty() || hoveredSlot == null || hoveredSlot.hasItem()) {
            return;
        }
        String key = switch (hoveredSlot.index) {
            case SoulSpawnerBlockEntity.SLOT_WEAPON -> "gui.dmnr.soul_spawner.weapon.tooltip";
            case SoulSpawnerBlockEntity.SLOT_PHYLACTERY -> "gui.dmnr.soul_spawner.phylactery.tooltip";
            default -> null;
        };
        if (key != null) {
            pGuiGraphics.renderTooltip(font, font.split(Component.translatable(key), TOOLTIP_WIDTH), pX, pY);
        }
    }
}
