package com.geel.hunterrumours;

import com.geel.hunterrumours.enums.Trap;
import net.runelite.api.Client;
import net.runelite.api.ItemContainer;
import net.runelite.api.gameval.InventoryID;
import net.runelite.api.gameval.ItemID;
import org.junit.Test;

import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class HuntingEquipmentTest {
    private final Client client = mock(Client.class);

    @Test
    public void leavesAlternativeHuntingMethodsUnrestricted() {
        for (Trap trap : List.of(Trap.BUTTERFLY, Trap.NOOSE_HERBIBOAR, Trap.GOAT_PIT)) {
            assertTrue(HuntingEquipment.requiredFor(trap, client).isEmpty());
        }
    }

    @Test
    public void requires500CoinsUnlessFalconIsAlreadyRented() {
        assertEquals(List.of(Map.of(ItemID.COINS, 500)), HuntingEquipment.requiredFor(Trap.FALCONRY, client));

        ItemContainer equipment = mock(ItemContainer.class);
        when(client.getItemContainer(InventoryID.WORN)).thenReturn(equipment);
        when(equipment.contains(ItemID.FALCON_ON_GLOVES)).thenReturn(true);
        assertTrue(HuntingEquipment.requiredFor(Trap.FALCONRY, client).isEmpty());

        when(equipment.contains(ItemID.FALCON_ON_GLOVES)).thenReturn(false);
        when(equipment.contains(ItemID.FALCON_GLOVES)).thenReturn(true);
        assertTrue(HuntingEquipment.requiredFor(Trap.FALCONRY, client).isEmpty());
    }

    @Test
    public void acceptsANetTrapOrBothPartsAndCountsEquipmentInACarriedKit() {
        assertEquals(List.of(Set.of(ItemID.NET, ItemID.NET_TRAP), Set.of(ItemID.ROPE, ItemID.NET_TRAP)),
                HuntingEquipment.requiredFor(Trap.NET_TRAP, client));

        ItemContainer inventory = mock(ItemContainer.class);
        ItemContainer kit = mock(ItemContainer.class);
        when(client.getItemContainer(InventoryID.INV)).thenReturn(inventory);
        when(client.getItemContainer(InventoryID.HUNTSMANS_KIT)).thenReturn(kit);
        when(inventory.contains(ItemID.HUNTSMANS_KIT)).thenReturn(true);
        when(kit.contains(ItemID.NET)).thenReturn(true);

        assertEquals(List.of(Set.of(ItemID.ROPE, ItemID.NET_TRAP)), HuntingEquipment.requiredFor(Trap.NET_TRAP, client));

        when(kit.contains(ItemID.NET)).thenReturn(false);
        when(kit.contains(ItemID.NET_TRAP)).thenReturn(true);
        assertTrue(HuntingEquipment.requiredFor(Trap.NET_TRAP, client).isEmpty());
    }
}
