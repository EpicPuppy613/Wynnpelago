package dev.epicpuppy.wynnpelago.client.services.content;

import dev.epicpuppy.wynnpelago.client.unlock.GearUnlock;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;

@RequiredArgsConstructor
@Getter
public class Location {
    private final String name;
    private final long id;
    private final int level;
    private final DataType type;
    private final List<Region> regions;
    private final List<Region> altRegions;
    private final List<Location> prereqs = new ArrayList<>();
    private final List<Location> dependents = new ArrayList<>();
    private final List<GearRequirement> gearreqs = new ArrayList<>();

    @Setter
    private boolean available = false;

    @Setter
    private boolean accessible = false;

    @Setter
    private boolean collected = true;

    public record GearRequirement(int level, GearUnlock.Rarity rarity, GearUnlock.Type type) {
        public boolean fulfilled() {
            return GearUnlock.getMaxLevel(type, rarity) >= level;
        }
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, id);
    }
}
