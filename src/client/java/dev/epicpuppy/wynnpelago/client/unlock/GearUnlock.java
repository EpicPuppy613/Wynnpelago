package dev.epicpuppy.wynnpelago.client.unlock;

import com.wynntils.core.components.Models;
import com.wynntils.models.gear.type.GearTier;
import com.wynntils.models.gear.type.GearType;
import com.wynntils.models.items.items.game.GearItem;
import dev.epicpuppy.wynnpelago.client.WynnpelagoClient;
import dev.epicpuppy.wynnpelago.client.archipelago.ArchipelagoOptions;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.event.client.player.ClientPreAttackCallback;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class GearUnlock {
    public static final List<Rarity> RARITY_ORDER = List.of(Rarity.UNIQUE, Rarity.RARE, Rarity.LEGENDARY);
    public static final Map<Rarity, Integer> RARITY_ITEMS_REQUIRED =
            Map.of(Rarity.UNIQUE, 1, Rarity.RARE, 2, Rarity.LEGENDARY, 3);

    public static GearLevel maxGearLevel = new GearLevel(0);
    public static GearLevel maxArmorLevel = new GearLevel(0);
    public static GearLevel maxAccessoryLevel = new GearLevel(0);
    public static GearLevel maxWeaponLevel = new GearLevel(0);

    public static int maxGearRarity = 0;
    public static int maxArmorRarity = 0;
    public static int maxAccessoryRarity = 0;
    public static int maxWeaponRarity = 0;

    private static int messageCooldown = 0;

    public static int getMaxLevel(Type type, Rarity rarity) {
        if (ArchipelagoOptions.getGearLockMode() == ArchipelagoOptions.GearLockMode.OFF) {
            return Integer.MAX_VALUE;
        }
        if (ArchipelagoOptions.getGearLockMode() == ArchipelagoOptions.GearLockMode.UNIFIED) {
            return maxGearLevel.getMax(rarity);
        }
        return switch (type) {
            case ARMOR -> maxArmorLevel.getMax(rarity);
            case ACCESSORY -> maxAccessoryLevel.getMax(rarity);
            case WEAPON -> maxWeaponLevel.getMax(rarity);
            case null, default -> Integer.MAX_VALUE;
        };
    }

    public static synchronized void resetMaxLevels(int level) {
        maxGearLevel = new GearLevel(level);
        maxArmorLevel = new GearLevel(level);
        maxAccessoryLevel = new GearLevel(level);
        maxWeaponLevel = new GearLevel(level);
        maxGearRarity = 0;
        maxArmorRarity = 0;
        maxAccessoryRarity = 0;
        maxWeaponRarity = 0;
    }

    public static void processIncrease(String item) {
        List<String> parts = List.of(item.split(" "));
        Rarity rarity;
        if (parts.size() == 2) {
            rarity = Rarity.ALL;
        } else if (Objects.equals(parts.get(2), "Rarity")) {
            if (Objects.equals(parts.get(1), "Gear")) {
                if (maxGearRarity < RARITY_ORDER.size()) {
                    WynnpelagoClient.sendClientFeedback(Component.literal("You can now use ")
                            .append(RARITY_ORDER.get(maxGearRarity).getDisplay())
                            .append(Component.literal(" gear")));
                    maxGearRarity++;
                }
            } else {
                switch (parts.get(1)) {
                    case "Armor" -> {
                        if (maxArmorRarity < RARITY_ORDER.size()) {
                            WynnpelagoClient.sendClientFeedback(Component.literal("You can now use ")
                                    .append(RARITY_ORDER.get(maxArmorRarity).getDisplay())
                                    .append(Component.literal(" armor")));
                            maxArmorRarity++;
                        }
                    }
                    case "Weapons" -> {
                        if (maxWeaponRarity < RARITY_ORDER.size()) {
                            WynnpelagoClient.sendClientFeedback(Component.literal("You can now use ")
                                    .append(RARITY_ORDER.get(maxWeaponRarity).getDisplay())
                                    .append(Component.literal(" weapons")));
                            maxWeaponRarity++;
                        }
                    }
                    case "Accessories" -> {
                        if (maxAccessoryRarity < RARITY_ORDER.size()) {
                            WynnpelagoClient.sendClientFeedback(Component.literal("You can now use ")
                                    .append(RARITY_ORDER.get(maxAccessoryRarity).getDisplay())
                                    .append(Component.literal(" accessories")));
                            maxAccessoryRarity++;
                        }
                    }
                }
            }
            return;
        } else {
            rarity = switch (parts.get(1)) {
                case "Rare" -> Rarity.RARE;
                case "Legendary+" -> Rarity.LEGENDARY;
                default -> Rarity.UNIQUE;
            };
        }
        Type type =
                switch (parts.getLast()) {
                    case "Armor" -> Type.ARMOR;
                    case "Accessories" -> Type.ACCESSORY;
                    case "Weapons" -> Type.WEAPON;
                    default -> Type.GEAR;
                };
        increaseMaxLevel(type, rarity);
    }

    public static synchronized void increaseMaxLevel(Type type, Rarity rarity) {
        int increment = ArchipelagoOptions.getGearLevelIncrement();
        boolean progressiveRarity =
                ArchipelagoOptions.getGearRarityMode() == ArchipelagoOptions.GearRarityMode.PROGRESSIVE;
        switch (type) {
            case GEAR:
                maxGearLevel.modify(rarity, increment);
                WynnpelagoClient.sendClientFeedback(Component.literal("You can now use ")
                        .append(
                                progressiveRarity
                                        ? Component.literal("unlocked").withStyle(ChatFormatting.GOLD)
                                        : rarity.getDisplay())
                        .append(" gear up to level ")
                        .append(Component.literal(String.valueOf(maxGearLevel.getMax(rarity)))
                                .withStyle(ChatFormatting.BLUE)));
                break;
            case ARMOR:
                maxArmorLevel.modify(rarity, increment);
                WynnpelagoClient.sendClientFeedback(Component.literal("You can now use ")
                        .append(
                                progressiveRarity
                                        ? Component.literal("unlocked").withStyle(ChatFormatting.GOLD)
                                        : rarity.getDisplay())
                        .append(" armor up to level ")
                        .append(Component.literal(String.valueOf(maxArmorLevel.getMax(rarity)))
                                .withStyle(ChatFormatting.BLUE)));
                break;
            case ACCESSORY:
                maxAccessoryLevel.modify(rarity, increment);
                WynnpelagoClient.sendClientFeedback(Component.literal("You can now use ")
                        .append(
                                progressiveRarity
                                        ? Component.literal("unlocked").withStyle(ChatFormatting.GOLD)
                                        : rarity.getDisplay())
                        .append(" accessories up to level ")
                        .append(Component.literal(String.valueOf(maxAccessoryLevel.getMax(rarity)))
                                .withStyle(ChatFormatting.BLUE)));
                break;
            case WEAPON:
                maxWeaponLevel.modify(rarity, increment);
                WynnpelagoClient.sendClientFeedback(Component.literal("You can now use ")
                        .append(
                                progressiveRarity
                                        ? Component.literal("unlocked").withStyle(ChatFormatting.GOLD)
                                        : rarity.getDisplay())
                        .append(" weapons up to level ")
                        .append(Component.literal(String.valueOf(maxWeaponLevel.getMax(rarity)))
                                .withStyle(ChatFormatting.BLUE)));
                break;
        }
    }

    public static boolean canUseItem(ItemStack item) {
        if (!WynnpelagoClient.enabled || ArchipelagoOptions.getGearLockMode() == ArchipelagoOptions.GearLockMode.OFF) {
            return true;
        }

        GearItem gearItem = Models.Item.asWynnItem(item, GearItem.class).orElse(null);
        if (gearItem == null) {
            return true;
        }

        if (Objects.equals(gearItem.getName(), "Tosach")) {
            return true;
        }

        Type type = Type.fromType(gearItem.getGearType());
        if (type == null) {
            return true;
        }

        Rarity rarity = Rarity.fromTier(gearItem.getGearTier());
        if (rarity == null) {
            return true;
        }

        int maxLevel = getMaxLevel(type, rarity);
        if (ArchipelagoOptions.getGearRarityMode() == ArchipelagoOptions.GearRarityMode.PROGRESSIVE) {
            if (ArchipelagoOptions.getGearLockMode() == ArchipelagoOptions.GearLockMode.UNIFIED) {
                if (RARITY_ITEMS_REQUIRED.get(rarity) > maxGearRarity) {
                    maxLevel = 0;
                }
            } else {
                int rarityUnlocked =
                        switch (type) {
                            case ARMOR -> maxArmorRarity;
                            case WEAPON -> maxWeaponRarity;
                            case ACCESSORY -> maxAccessoryRarity;
                            default -> 0;
                        };
                if (RARITY_ITEMS_REQUIRED.get(rarity) > rarityUnlocked) {
                    maxLevel = 0;
                }
            }
        }
        if (gearItem.getLevel() > maxLevel) {
            if (messageCooldown <= 0) {
                WynnpelagoClient.sendClientMessage(WynnpelagoClient.getWPPrefix()
                        .append(Component.literal("You have not unlocked using this item yet")
                                .withStyle(ChatFormatting.RED)));
                messageCooldown = 20;
            }
            return false;
        }
        return true;
    }

    public void init() {
        ClientTickEvents.END_CLIENT_TICK.register(this::onTick);
        UseItemCallback.EVENT.register(this::onUse);
        ClientPreAttackCallback.EVENT.register(this::onAttack);
    }

    private void onTick(Minecraft client) {
        if (messageCooldown > 0) {
            messageCooldown--;
        }
    }

    private InteractionResult onUse(Player player, Level world, InteractionHand hand) {
        return canUseItem(player.getMainHandItem()) ? InteractionResult.PASS : InteractionResult.FAIL;
    }

    private boolean onAttack(Minecraft client, LocalPlayer player, int clickCount) {
        if (!canUseItem(player.getMainHandItem())) {
            if (messageCooldown <= 0) {
                WynnpelagoClient.sendClientMessage(WynnpelagoClient.getWPPrefix()
                        .append(Component.literal("You have not unlocked using this weapon")
                                .withStyle(ChatFormatting.RED)));
                messageCooldown = 40;
            }
            return true;
        }

        return false;
    }

    @Getter
    @Setter
    public static class GearLevel {
        private int unique;
        private int rare;
        private int legendary;

        public GearLevel(int level) {
            unique = level;
            rare = level;
            legendary = level;
        }

        int getMax(Rarity rarity) {
            if (rarity == null) {
                return Integer.MAX_VALUE;
            }
            if (ArchipelagoOptions.getGearRarityMode() != ArchipelagoOptions.GearRarityMode.SEPARATE) {
                return unique;
            }
            return switch (rarity) {
                case ALL, UNIQUE -> unique;
                case RARE -> rare;
                case LEGENDARY -> legendary;
            };
        }

        void modify(Rarity rarity, int amount) {
            if (ArchipelagoOptions.getGearRarityMode() != ArchipelagoOptions.GearRarityMode.SEPARATE) {
                unique += amount;
                return;
            }
            switch (rarity) {
                case UNIQUE -> unique += amount;
                case RARE -> rare += amount;
                case LEGENDARY -> legendary += amount;
            }
        }
    }

    @RequiredArgsConstructor
    @Getter
    public enum Type {
        GEAR("gear", ""),
        ARMOR("armor", "Armor"),
        ACCESSORY("accessories", "Accessory"),
        WEAPON("weapons", "Weapon");

        private final String key;
        private final String dataName;

        public static Type fromType(GearType type) {
            return switch (type) {
                case GearType.HELMET, GearType.CHESTPLATE, GearType.LEGGINGS, GearType.BOOTS -> ARMOR;
                case GearType.BOW, GearType.WAND, GearType.RELIK, GearType.SPEAR, GearType.DAGGER -> WEAPON;
                case GearType.ACCESSORY, GearType.RING, GearType.BRACELET, GearType.NECKLACE -> ACCESSORY;
                default -> null;
            };
        }

        public static Type fromKey(String key) {
            for (Type type : Type.values()) {
                if (Objects.equals(type.getKey(), key)) {
                    return type;
                }
            }
            return null;
        }

        public static Type fromDataName(String name) {
            for (Type type : Type.values()) {
                if (Objects.equals(type.getDataName(), name)) {
                    return type;
                }
            }
            return null;
        }
    }

    @RequiredArgsConstructor
    @Getter
    public enum Rarity {
        ALL(Component.literal("Unique+").withStyle(ChatFormatting.GOLD), "all", "", "6", ""),
        UNIQUE(Component.literal("Unique").withStyle(ChatFormatting.YELLOW), "unique", "Unique", "e", "U"),
        RARE(Component.literal("Rare").withStyle(ChatFormatting.LIGHT_PURPLE), "rare", "Rare", "d", "R"),
        LEGENDARY(Component.literal("Legendary+").withStyle(ChatFormatting.AQUA), "legendary", "Legendary+", "b", "L+");

        private final Component display;
        private final String key;
        private final String dataName;
        private final String code;
        private final String shortName;

        public static Rarity fromTier(GearTier tier) {
            return switch (tier) {
                case GearTier.UNIQUE -> UNIQUE;
                case GearTier.RARE -> RARE;
                case GearTier.LEGENDARY, GearTier.FABLED, GearTier.MYTHIC -> LEGENDARY;
                default -> null;
            };
        }

        public static Rarity fromKey(String key) {
            for (Rarity rarity : values()) {
                if (Objects.equals(rarity.getKey(), key)) {
                    return rarity;
                }
            }
            return null;
        }

        public static Rarity fromDataName(String name) {
            for (Rarity rarity : values()) {
                if (Objects.equals(rarity.getDataName(), name)) {
                    return rarity;
                }
            }
            return null;
        }
    }
}
