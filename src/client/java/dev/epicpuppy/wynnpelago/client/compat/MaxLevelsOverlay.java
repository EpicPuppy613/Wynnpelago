package dev.epicpuppy.wynnpelago.client.compat;

import com.mojang.blaze3d.platform.Window;
import com.wynntils.core.consumers.overlays.OverlayPosition;
import com.wynntils.core.consumers.overlays.OverlaySize;
import com.wynntils.core.consumers.overlays.TextOverlay;
import com.wynntils.core.text.fonts.WynnFont;
import com.wynntils.utils.colors.CommonColors;
import com.wynntils.utils.colors.CustomColor;
import com.wynntils.utils.render.type.HorizontalAlignment;
import com.wynntils.utils.render.type.VerticalAlignment;
import dev.epicpuppy.wynnpelago.client.WynnpelagoClient;
import dev.epicpuppy.wynnpelago.client.archipelago.ArchipelagoOptions;
import dev.epicpuppy.wynnpelago.client.unlock.GearUnlock;
import dev.epicpuppy.wynnpelago.client.unlock.LevelUnlock;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphics;

public class MaxLevelsOverlay extends TextOverlay {
    public MaxLevelsOverlay() {
        super(
                new OverlayPosition(
                        0,
                        6,
                        VerticalAlignment.MIDDLE,
                        HorizontalAlignment.LEFT,
                        OverlayPosition.AnchorSection.MIDDLE_LEFT),
                new OverlaySize(120, 45),
                HorizontalAlignment.LEFT,
                VerticalAlignment.MIDDLE);
    }

    @Override
    public void render(GuiGraphics guiGraphics, DeltaTracker deltaTracker, Window window) {
        if (!WynnpelagoClient.enabled) {
            return;
        }
        super.render(guiGraphics, deltaTracker, window);
    }

    @Override
    protected String getTemplate() {
        StringBuilder builder = new StringBuilder();
        builder.append(WynnFont.asBackgroundFont(
                "Max Levels", CommonColors.WHITE, CustomColor.fromInt(0x009900), "PILL", "PILL"));
        builder.append("\n");
        colorFancyText(builder, "2", "Combat ");
        colorFancyText(builder, "a", String.valueOf(LevelUnlock.getMaxLevel()));
        if (ArchipelagoOptions.getGearLockMode() == ArchipelagoOptions.GearLockMode.UNIFIED) {
            gearEntry(builder, "Gear", GearUnlock.Type.GEAR);
        } else if (ArchipelagoOptions.getGearLockMode() == ArchipelagoOptions.GearLockMode.FULL) {
            builder.append(
                    "\n{to_background_text(\"Gear\";from_hex(\"#FFFFFF\");from_hex(\"#009900\");\"PILL\";\"PILL\")}");
            if (ArchipelagoOptions.getGearRarityMode() == ArchipelagoOptions.GearRarityMode.SEPARATE) {
                colorFancyText(builder, "e", " U");
                colorFancyText(builder, "7", " |");
                colorFancyText(builder, "d", " R");
                colorFancyText(builder, "7", " |");
                colorFancyText(builder, "b", " L+");
            }
            gearEntry(builder, "Armor", GearUnlock.Type.ARMOR);
            gearEntry(builder, "Weapons", GearUnlock.Type.WEAPON);
            gearEntry(builder, "Accessories", GearUnlock.Type.ACCESSORY);
        }
        return builder.toString();
    }

    @Override
    protected String getPreviewTemplate() {
        return """
                {to_background_text("Max Levels";from_hex("#FFFFFF");from_hex("#00AA00");"PILL";"PILL")}
                {concat("&2";to_fancy_text("Combat ");"&a";to_fancy_text("42"))}
                {concat("&a";to_fancy_text("Gear");" &e";to_fancy_text("10");" &d";to_fancy_text("20");" &b";to_fancy_text("30"))}
                """;
    }

    private void gearEntry(StringBuilder builder, String display, GearUnlock.Type type) {
        builder.append("\n");
        colorFancyText(builder, "a", display);
        if (ArchipelagoOptions.getGearRarityMode() == ArchipelagoOptions.GearRarityMode.SINGLE) {
            colorFancyText(builder, "6", " " + GearUnlock.getMaxLevel(type, GearUnlock.Rarity.ALL));
        } else if (ArchipelagoOptions.getGearRarityMode() == ArchipelagoOptions.GearRarityMode.SEPARATE) {
            colorFancyText(builder, "e", " " + GearUnlock.getMaxLevel(type, GearUnlock.Rarity.UNIQUE));
            colorFancyText(builder, "7", " |");
            colorFancyText(builder, "d", " " + GearUnlock.getMaxLevel(type, GearUnlock.Rarity.RARE));
            colorFancyText(builder, "7", " |");
            colorFancyText(builder, "b", " " + GearUnlock.getMaxLevel(type, GearUnlock.Rarity.LEGENDARY));
        } else {
            int index =
                    switch (type) {
                                case GEAR -> GearUnlock.maxGearRarity;
                                case ARMOR -> GearUnlock.maxArmorRarity;
                                case WEAPON -> GearUnlock.maxWeaponRarity;
                                case ACCESSORY -> GearUnlock.maxAccessoryRarity;
                            }
                            - 1;
            if (index < 0) {
                colorFancyText(builder, "7", " " + GearUnlock.getMaxLevel(type, GearUnlock.Rarity.ALL));
            } else {
                GearUnlock.Rarity rarity = GearUnlock.RARITY_ORDER.get(index);
                colorFancyText(builder, rarity.getCode(), " " + GearUnlock.getMaxLevel(type, GearUnlock.Rarity.ALL));
                colorFancyText(builder, "7", " (");
                colorFancyText(builder, rarity.getCode(), rarity.getShortName());
                colorFancyText(builder, "7", ")");
            }
        }
    }

    private void colorFancyText(StringBuilder builder, String code, String content) {
        builder.append("&");
        builder.append(code);
        builder.append(WynnFont.asFancyFont(content));
    }
}
