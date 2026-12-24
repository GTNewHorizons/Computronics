package pl.asie.computronics.network;

import java.io.IOException;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.network.INetHandler;
import net.minecraftforge.common.ForgeHooks;

import pl.asie.computronics.Computronics;
import pl.asie.computronics.gui.container.ContainerTapeReader;
import pl.asie.computronics.item.ItemPortableTapeDrive;
import pl.asie.computronics.reference.Mods;
import pl.asie.computronics.tape.PortableDriveManager;
import pl.asie.computronics.tape.PortableTapeDrive;
import pl.asie.computronics.tile.TapeDriveState.State;
import pl.asie.computronics.tile.TileTapeDrive;
import pl.asie.lib.network.MessageHandlerBase;
import pl.asie.lib.network.Packet;

public class NetworkHandlerServer extends MessageHandlerBase {

    @Override
    public void onMessage(Packet packet, INetHandler handler, EntityPlayer player, int command) throws IOException {
        PacketType type = PacketType.of(command);
        if (type == null) {
            return;
        }
        switch (type) {
            case TAPE_GUI_STATE: {
                State state = State.VALUES[packet.readUnsignedByte()];
                if (player.openContainer instanceof ContainerTapeReader container
                        && container.getEntity() instanceof TileTapeDrive tile
                        && tile.getWorldObj() == player.worldObj
                        && ForgeHooks.canInteractWith(player, container)) {
                    tile.switchState(state);
                }
            }
                break;
            case TICKET_SYNC: {
                if (Mods.isLoaded(Mods.Railcraft)) {
                    Computronics.railcraft.onMessageRailcraft(packet, player, true);
                }
            }
                break;
            case TICKET_PRINT: {
                if (Mods.isLoaded(Mods.Railcraft)) {
                    Computronics.railcraft.printTicket(player);
                }
            }
                break;
            case PORTABLE_TAPE_STATE: {
                String id = packet.readString();
                PortableTapeDrive tapeDrive = PortableDriveManager.INSTANCE.getTapeDrive(id, false);
                State state = State.VALUES[packet.readUnsignedByte()];
                if (tapeDrive != null && isCarrying(player, id)) {
                    tapeDrive.switchState(state);
                }
            }
                break;
            default:
                break;
        }
    }

    private static boolean isCarrying(EntityPlayer player, String id) {
        for (ItemStack stack : player.inventory.mainInventory) {
            if (stack != null && stack.getItem() instanceof ItemPortableTapeDrive
                    && stack.hasTagCompound()
                    && id.equals(stack.getTagCompound().getString("tid"))) {
                return true;
            }
        }
        return false;
    }
}
