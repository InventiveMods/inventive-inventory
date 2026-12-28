package net.inventive_mods.client.features.locked_slots.mixins;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.inventive_mods.client.InventiveInventoryClient;
import net.inventive_mods.client.config.ConfigManager;
import net.inventive_mods.client.config.enums.locked_slots.Style;
import net.inventive_mods.client.features.locked_slots.LockedSlotsHandler;
import net.inventive_mods.client.keys.handler.AdvancedOperationHandler;
import net.inventive_mods.client.util.Drawer;
import net.inventive_mods.client.util.Textures;
import net.inventive_mods.client.util.slots.PlayerSlots;
import net.inventive_mods.client.util.slots.SlotTypes;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(SlotWidget.class)
public abstract class MixinLockedSlotsDrawer {

    @Shadow
    @Final
    protected static Identifier SLOT_HIGHLIGHT_BACK_SPRITE;

    // The back highlight is drawn before the item and the front highlight after it.
    @WrapOperation(method = "extractWidgetRenderState", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/components/inventory/SlotWidget;extractSlotHighlight(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lnet/minecraft/resources/Identifier;)V"))
    private void drawLockedSlot(SlotWidget instance, GuiGraphicsExtractor graphics, Identifier highlightSprite, Operation<Void> original) {
        if (InventiveInventoryClient.getPlayer().isCreative()) {
            original.call(instance, graphics, highlightSprite);
            return;
        }

        int slot = instance.slot().index;
        int x = instance.getX() + 1;
        int y = instance.getY() + 1;
        boolean isLocked = LockedSlotsHandler.getLockedSlots().contains(slot);
        boolean isToggleable = instance.isHovered() && AdvancedOperationHandler.isPressed()
                && (isLocked || PlayerSlots.get().append(SlotTypes.HOTBAR).exclude(SlotTypes.LOCKED_SLOT).contains(slot));

        if (highlightSprite.equals(SLOT_HIGHLIGHT_BACK_SPRITE)) {
            original.call(instance, graphics, highlightSprite);
            if (isToggleable) {
                Drawer.drawSlotBackground(graphics, x, y, isLocked ? LockedSlotsHandler.LOCKED_HOVER_COLOR : LockedSlotsHandler.HOVER_COLOR, false);
            } else if (isLocked) {
                Drawer.drawSlotBackground(graphics, x, y, ConfigManager.LOCKED_SLOTS_COLOR.getValue(), ConfigManager.LOCKED_SLOT_STYLE.is(Style.OUTLINED));
            }
        } else {
            if (!isToggleable) original.call(instance, graphics, highlightSprite);
            if (isLocked && ConfigManager.SHOW_LOCK.is(true)) Drawer.drawTexture(graphics, Textures.LOCK, x + 11, y - 2, 8);
        }
    }
}
