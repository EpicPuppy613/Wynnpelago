package dev.epicpuppy.wynnpelago.client.render;

import com.wynntils.core.text.StyledText;
import com.wynntils.services.map.pois.TerritoryPoi;
import com.wynntils.utils.colors.CommonColors;
import com.wynntils.utils.render.FontRenderer;
import com.wynntils.utils.render.RenderUtils;
import com.wynntils.utils.render.Texture;
import com.wynntils.utils.render.type.HorizontalAlignment;
import com.wynntils.utils.render.type.TextShadow;
import com.wynntils.utils.render.type.VerticalAlignment;
import dev.epicpuppy.wynnpelago.client.archipelago.ArchipelagoOptions;
import dev.epicpuppy.wynnpelago.client.services.ContentService;
import dev.epicpuppy.wynnpelago.client.services.content.Location;
import dev.epicpuppy.wynnpelago.client.services.content.Region;
import dev.epicpuppy.wynnpelago.client.services.content.RegionState;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

public class GuildMapRenderer {
    public static void render(
            GuiGraphics guiGraphics, float renderX, float renderY, float xBorderOffset, float yBorderOffset) {
        float renderXOffset = renderX + xBorderOffset + 8;
        float renderYOffset = renderY + yBorderOffset + 8;

        Component gameStatus = Component.literal(String.format("Available: %s", ContentService.getAvailableChecks()))
                .withColor(RegionState.HAS_AVAILABLE.getColor().asInt())
                .append(Component.literal(" | ").withStyle(ChatFormatting.GRAY))
                .append(Component.literal(String.format("In Logic: %s", ContentService.getInLogicChecks()))
                        .withColor(RegionState.HAS_IN_LOGIC.getColor().asInt()))
                .append(Component.literal(" | ").withStyle(ChatFormatting.GRAY))
                .append(Component.literal(String.format("Remaining: %s", ContentService.getRemainingChecks()))
                        .withColor(RegionState.ACCESSIBLE.getColor().asInt()));
        FontRenderer.getInstance()
                .renderText(
                        guiGraphics,
                        StyledText.fromComponent(gameStatus),
                        renderXOffset,
                        renderYOffset,
                        CommonColors.WHITE,
                        HorizontalAlignment.LEFT,
                        VerticalAlignment.TOP,
                        TextShadow.OUTLINE);

        Component levelStatus = Component.literal(
                        String.format("In Logic Level: %s", ContentService.getEffectiveMaxLevel()))
                .withStyle(ChatFormatting.AQUA)
                .append(Component.literal(" | ").withStyle(ChatFormatting.GRAY))
                .append(Component.literal(
                                String.format("Region Access Level: %s", ContentService.getRegionAccessLevel()))
                        .withStyle(ChatFormatting.DARK_AQUA));
        FontRenderer.getInstance()
                .renderText(
                        guiGraphics,
                        StyledText.fromComponent(levelStatus),
                        renderXOffset,
                        renderYOffset + 10,
                        CommonColors.WHITE,
                        HorizontalAlignment.LEFT,
                        VerticalAlignment.TOP,
                        TextShadow.OUTLINE);

        if (ContentService.isCappedByGear()) {
            Component gearCap = Component.literal("Limited by your gear availability")
                    .withColor(RegionState.KEY.getColor().asInt());
            FontRenderer.getInstance()
                    .renderText(
                            guiGraphics,
                            StyledText.fromComponent(gearCap),
                            renderXOffset,
                            renderYOffset + 20,
                            CommonColors.WHITE,
                            HorizontalAlignment.LEFT,
                            VerticalAlignment.TOP,
                            TextShadow.OUTLINE);
        } else if (ContentService.isCappedByAccess()) {
            Component accessCap = Component.literal("Limited by your access to key regions")
                    .withColor(RegionState.KEY.getColor().asInt());
            FontRenderer.getInstance()
                    .renderText(
                            guiGraphics,
                            StyledText.fromComponent(accessCap),
                            renderXOffset,
                            renderYOffset + 20,
                            CommonColors.WHITE,
                            HorizontalAlignment.LEFT,
                            VerticalAlignment.TOP,
                            TextShadow.OUTLINE);
        }

        List<Location> additionalLocations = ContentService.getRegionless().stream()
                .filter(l -> !l.isCollected() && l.isAccessible())
                .toList();

        if (!additionalLocations.isEmpty()) {
            int yOffset = 35;

            FontRenderer.getInstance()
                    .renderText(
                            guiGraphics,
                            StyledText.fromComponent(Component.literal(
                                            String.format("Additional Checks: (%s)", additionalLocations.size()))
                                    .withStyle(ChatFormatting.DARK_GREEN)),
                            renderXOffset,
                            renderYOffset + yOffset,
                            CommonColors.WHITE,
                            HorizontalAlignment.LEFT,
                            VerticalAlignment.TOP,
                            TextShadow.OUTLINE);

            yOffset += 10;

            for (Location location : additionalLocations) {
                Component line = Component.literal("- ")
                        .withStyle(ChatFormatting.DARK_GREEN)
                        .append(Component.literal(location.getName()).withStyle(ChatFormatting.GRAY));

                FontRenderer.getInstance()
                        .renderText(
                                guiGraphics,
                                StyledText.fromComponent(line),
                                renderXOffset,
                                renderYOffset + yOffset,
                                CommonColors.WHITE,
                                HorizontalAlignment.LEFT,
                                VerticalAlignment.TOP,
                                TextShadow.OUTLINE);

                yOffset += 10;
            }
        }
    }

    public static void renderTooltip(GuiGraphics guiGraphics, int xOffset, int yOffset, TerritoryPoi territoryPoi) {
        Region region = ContentService.getRegion(territoryPoi.getName());
        List<Component> lines = new ArrayList<>();
        if (region == null) {
            lines.add(Component.literal("Not included in randomizer").withStyle(ChatFormatting.GRAY));
        } else {
            RegionState state = region.getState();
            lines.add(Component.literal("Access Level " + region.getLevel()).withStyle(ChatFormatting.GRAY));

            if (ArchipelagoOptions.getRegionLockMode() == ArchipelagoOptions.RegionLockMode.ZONES
                    && ContentService.getRegionZones().containsKey(region.getName())) {
                lines.add(Component.literal(ContentService.getRegionZones().get(region.getName()))
                        .withStyle(ChatFormatting.GRAY));
            } else if (ArchipelagoOptions.getRegionLockMode() == ArchipelagoOptions.RegionLockMode.AREAS
                    && ContentService.getRegionAreas().containsKey(region.getName())) {
                lines.add(Component.literal(ContentService.getRegionAreas().get(region.getName()))
                        .withStyle(ChatFormatting.GRAY));
            }
            lines.add(Component.literal(""));

            if (state == RegionState.DISABLED) {
                lines.add(Component.literal("Not included in randomizer").withStyle(ChatFormatting.GRAY));
            } else if (state == RegionState.COMPLETE) {
                lines.add(Component.literal("All checks collected")
                        .withColor(RegionState.COMPLETE.getColor().asInt()));
            } else {
                switch (state) {
                    case LOCKED ->
                        lines.add(Component.literal("Locked")
                                .withColor(RegionState.INACCESSIBLE.getColor().asInt()));
                    case GATED, INACCESSIBLE ->
                        lines.add(Component.literal("Unlocked, Inaccessible")
                                .withColor(RegionState.HAS_IN_LOGIC.getColor().asInt()));
                    case ACCESSIBLE, HAS_IN_LOGIC, HAS_AVAILABLE ->
                        lines.add(Component.literal("Unlocked, Accessible")
                                .withColor(RegionState.HAS_AVAILABLE.getColor().asInt()));
                }

                if (!region.isAccessible()) {
                    if (region.containsKey()) {
                        lines.add(Component.literal("Contains Key Check")
                                .withColor(RegionState.KEY.getColor().asInt()));
                        lines.add(Component.literal("The key check might increase the in logic level")
                                .withStyle(ChatFormatting.GRAY));
                    } else if (region.isKey()) {
                        lines.add(Component.literal("Key Region")
                                .withColor(RegionState.KEY.getColor().asInt()));
                        lines.add(Component.literal("Access might increase the in logic level")
                                .withStyle(ChatFormatting.GRAY));
                    } else if (state == RegionState.GATED) {
                        lines.add(Component.literal("Level Gated")
                                .withColor(RegionState.GATED.getColor().asInt()));
                        lines.add(Component.literal("Your region access level is too low for this region")
                                .withStyle(ChatFormatting.GRAY));
                    }
                }

                lines.add(Component.literal(""));

                List<Location> inaccessible = new ArrayList<>();
                List<Location> accessible = new ArrayList<>();
                List<Location> available = new ArrayList<>();

                for (Location location : region.getLocations()) {
                    if (!location.isCollected()) {
                        if (location.isAccessible()) {
                            if (location.isAvailable()) {
                                available.add(location);
                            } else {
                                accessible.add(location);
                            }
                        } else {
                            inaccessible.add(location);
                        }
                    }
                }

                if (!available.isEmpty()) {
                    lines.add(Component.literal(String.format("Available Checks: (%s)", available.size()))
                            .withColor(RegionState.HAS_AVAILABLE.getColor().asInt()));
                    for (Location location : available) {
                        MutableComponent line = Component.literal("- ")
                                .withColor(RegionState.HAS_AVAILABLE.getColor().asInt())
                                .append(buildLocationName(location));
                        lines.add(line);
                    }
                    if (!accessible.isEmpty() || !inaccessible.isEmpty()) {
                        lines.add(Component.literal(""));
                    }
                }

                if (!accessible.isEmpty()) {
                    lines.add(Component.literal(String.format("In Logic Checks: (%s)", accessible.size()))
                            .withColor(RegionState.HAS_IN_LOGIC.getColor().asInt()));
                    for (Location location : accessible) {
                        MutableComponent line = Component.literal("- ")
                                .withColor(RegionState.HAS_IN_LOGIC.getColor().asInt())
                                .append(buildLocationName(location));
                        lines.add(line);
                    }
                    if (!inaccessible.isEmpty()) {
                        lines.add(Component.literal(""));
                    }
                }

                if (!inaccessible.isEmpty()) {
                    lines.add(Component.literal(String.format("Inaccessible Checks: (%s)", inaccessible.size()))
                            .withColor(RegionState.ACCESSIBLE.getColor().asInt()));
                    for (Location location : inaccessible) {
                        MutableComponent line = Component.literal("- ")
                                .withColor(RegionState.ACCESSIBLE.getColor().asInt())
                                .append(buildLocationName(location));
                        lines.add(line);
                    }
                }
            }
        }

        int textureWidth = Texture.MAP_INFO_TOOLTIP_CENTER.width();
        float centerHeight = (float) (lines.size() * 10 + 5);
        RenderUtils.drawTexturedRect(guiGraphics, Texture.MAP_INFO_TOOLTIP_TOP, (float) xOffset, (float) yOffset);
        RenderUtils.drawScalingTexturedRect(
                guiGraphics,
                Texture.MAP_INFO_TOOLTIP_CENTER.identifier(),
                (float) xOffset,
                (float) (Texture.MAP_INFO_TOOLTIP_TOP.height() + yOffset),
                (float) textureWidth,
                centerHeight,
                textureWidth,
                Texture.MAP_INFO_TOOLTIP_CENTER.height());
        RenderUtils.drawTexturedRect(
                guiGraphics,
                Texture.MAP_INFO_NAME_BOX,
                (float) xOffset,
                (float) Texture.MAP_INFO_TOOLTIP_TOP.height() + centerHeight + (float) yOffset);
        float renderYOffset = (float) (10 + yOffset);

        RenderUtils.enableScissor(guiGraphics, 10 + xOffset, 0, textureWidth - 20, guiGraphics.guiHeight());

        for (Component line : lines) {
            FontRenderer.getInstance()
                    .renderScrollingText(
                            guiGraphics,
                            StyledText.fromComponent(line),
                            10.0F + (float) xOffset,
                            renderYOffset,
                            textureWidth - 20,
                            CommonColors.WHITE,
                            HorizontalAlignment.LEFT,
                            VerticalAlignment.TOP,
                            TextShadow.OUTLINE,
                            1.0F);
            renderYOffset += 10.0F;
        }

        RenderUtils.disableScissor(guiGraphics);

        FontRenderer.getInstance()
                .renderAlignedTextInBox(
                        guiGraphics,
                        StyledText.fromString(territoryPoi.getName()),
                        (float) (7 + xOffset),
                        (float) (textureWidth + xOffset),
                        (float) Texture.MAP_INFO_TOOLTIP_TOP.height() + centerHeight + (float) yOffset,
                        (float) Texture.MAP_INFO_TOOLTIP_TOP.height()
                                + centerHeight
                                + (float) Texture.MAP_INFO_NAME_BOX.height()
                                + (float) yOffset,
                        0.0F,
                        CommonColors.WHITE,
                        HorizontalAlignment.LEFT,
                        VerticalAlignment.MIDDLE,
                        TextShadow.OUTLINE);
    }

    private static Component buildLocationName(Location location) {
        boolean isGoal = Objects.equals(location.getName(), ContentService.getGoalObjective());
        boolean isKey = ContentService.getKeyLocations().contains(location);

        int color = Objects.requireNonNull(ChatFormatting.GRAY.getColor());

        if (isKey) {
            color = RegionState.KEY.getColor().asInt();
        } else if (isGoal) {
            color = RegionState.HAS_GOAL.getColor().asInt();
        }

        MutableComponent name = Component.literal(location.getName()).withColor(color);

        if (isKey) {
            name.append(Component.literal(" (Key)").withColor(color));
        } else if (isGoal) {
            name.append(Component.literal(" (Goal)").withColor(color));
        }

        return name;
    }
}
