package dev.epicpuppy.wynnpelago.client.archipelago;

import dev.epicpuppy.wynnpelago.client.WynnpelagoClient;
import dev.epicpuppy.wynnpelago.client.check.TerritoryCheck;
import dev.epicpuppy.wynnpelago.client.services.ContentService;
import dev.epicpuppy.wynnpelago.client.services.TrapService;
import dev.epicpuppy.wynnpelago.client.unlock.GearUnlock;
import dev.epicpuppy.wynnpelago.client.unlock.LevelUnlock;
import dev.epicpuppy.wynnpelago.client.unlock.TerritoryUnlock;
import io.github.archipelagomw.events.ArchipelagoEventListener;
import io.github.archipelagomw.events.ConnectionResultEvent;
import io.github.archipelagomw.network.ConnectionResult;
import java.util.Set;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

public class ConnectionHandler {
    public static final Set<String> VALID_APWORLD_VERSIONS = Set.of("0.4.7", "0.5.0", "0.5.1", "0.5.2");

    @ArchipelagoEventListener
    public static void onConnected(ConnectionResultEvent event) {
        if (event.getResult() == ConnectionResult.Success) {
            ArchipelagoOptions.loadSlotOptions(event.getSlotData(SlotData.class));

            if (!VALID_APWORLD_VERSIONS.contains(ArchipelagoOptions.getWorldVersion())) {
                WynnpelagoClient.sendClientMessage(WynnpelagoClient.getWPPrefix()
                        .append(Component.literal(
                                        "APWorld version is outdated. Please downgrade your Wynnpelago version.")
                                .withStyle(ChatFormatting.RED)));
                WynnpelagoClient.client.disconnect();
                return;
            }

            ContentService.fullReloadData(Minecraft.getInstance().getResourceManager());
            WynnpelagoClient.connect();
            LevelUnlock.resetMaxLevel(ArchipelagoOptions.getStartingMaxLevel());
            GearUnlock.resetMaxLevels(ArchipelagoOptions.getStartingGearLevel());
            TerritoryUnlock.resetUnlocked();
            TerritoryCheck.resetVisited();
            WynnpelagoClient.sendClientMessage(WynnpelagoClient.getWPPrefix()
                    .append(Component.literal("Connected to " + WynnpelagoClient.client.getConnectedAddress())
                            .withStyle(ChatFormatting.GREEN)));
            TrapService.resetInitialCooldown();

            if (ArchipelagoOptions.isDeathLink()) {
                WynnpelagoClient.client.setDeathLinkEnabled(true);
            }

            if (ArchipelagoOptions.getRegionLockMode() == ArchipelagoOptions.RegionLockMode.OFF) {
                for (String zone : ContentService.getZones().keySet()) {
                    WynnpelagoClient.unlockZone(zone);
                }
            }
        } else {
            String message =
                    switch (event.getResult()) {
                        case InvalidGame -> "Invalid game for slot";
                        case InvalidSlot -> "Invalid slot";
                        case InvalidPassword -> "Invalid password";
                        case SlotAlreadyTaken -> "Slot already taken";
                        case IncompatibleVersion -> "Incompatible archipelago version";
                        case null, default -> "Unknown error";
                    };
            WynnpelagoClient.sendClientMessage(WynnpelagoClient.getWPPrefix()
                    .append(Component.literal("Connection failed: " + message).withStyle(ChatFormatting.RED)));
            WynnpelagoClient.client.disconnect();
        }
    }
}
