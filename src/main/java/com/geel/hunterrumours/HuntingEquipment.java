package com.geel.hunterrumours;

import com.geel.hunterrumours.enums.Trap;
import net.runelite.api.Client;
import net.runelite.api.ItemContainer;
import net.runelite.api.gameval.InventoryID;
import net.runelite.api.gameval.ItemID;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

final class HuntingEquipment {
    private static final Set<Integer> KNIVES = Set.of(ItemID.KNIFE, ItemID.FLETCHING_KNIFE);

    private HuntingEquipment() {
    }

    static List<?> requiredFor(Trap trap, Client client) {
        if (trap == Trap.FALCONRY) {
            ItemContainer equipment = client.getItemContainer(InventoryID.WORN);
            if (equipment != null && (equipment.contains(ItemID.FALCON_GLOVES)
                    || equipment.contains(ItemID.FALCON_ON_GLOVES))) {
                return List.of();
            }
            // shortcut: assumes a paid rental until the permanent unlock can be read from the client.
            return List.of(Map.of(ItemID.COINS, 500));
        }

        List<Set<Integer>> requirements = requiredFor(trap);
        ItemContainer inventory = client.getItemContainer(InventoryID.INV);
        if (requirements.isEmpty() || inventory == null || !inventory.contains(ItemID.HUNTSMANS_KIT)) {
            return requirements;
        }

        ItemContainer kit = client.getItemContainer(InventoryID.HUNTSMANS_KIT);
        if (kit == null) {
            return requirements;
        }
        return requirements.stream()
                .filter(group -> group.stream().noneMatch(kit::contains))
                .collect(Collectors.toList());
    }

    private static List<Set<Integer>> requiredFor(Trap trap) {
        switch (trap) {
            case SNARE:
                return List.of(Set.of(trap.getItemId(), ItemID.PACK_OJIBWAY_BIRD_SNARE, net.runelite.api.ItemID.HUNTER_KIT));
            case BOX_TRAP:
                return List.of(Set.of(trap.getItemId(), ItemID.PACK_BOX_TRAP, net.runelite.api.ItemID.HUNTER_KIT));
            case NET_TRAP:
                return List.of(Set.of(trap.getItemId(), ItemID.NET_TRAP), Set.of(ItemID.ROPE, ItemID.NET_TRAP));
            case NOOSE:
                return List.of(Set.of(trap.getItemId(), net.runelite.api.ItemID.HUNTER_KIT));
            case PIT:
                return List.of(KNIVES, Set.of(trap.getItemId(), ItemID.HG_HUNTER_SPEAR, net.runelite.api.ItemID.HUNTER_KIT));
            case DEADFALL:
                // Logs can be gathered at the hunting site.
                return List.of(KNIVES);
            default:
                // Includes barehanded catching, Herbiboar and Telekinetic Grab for goats.
                return List.of();
        }
    }
}
