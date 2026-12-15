package pl.asie.computronics.integration.gregtech.gregtech5;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.IChatComponent;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import gregtech.api.interfaces.tileentity.IGregTechDeviceInformation;
import li.cil.oc.api.machine.Arguments;
import li.cil.oc.api.machine.Callback;
import li.cil.oc.api.machine.Context;
import li.cil.oc.api.network.ManagedEnvironment;
import li.cil.oc.api.prefab.DriverSidedTileEntity;
import pl.asie.computronics.integration.ManagedEnvironmentOCTile;

public class DriverDeviceInformation extends DriverSidedTileEntity {

    public static class ManagedEnvironmentInfo extends ManagedEnvironmentOCTile<IGregTechDeviceInformation> {

        public ManagedEnvironmentInfo(IGregTechDeviceInformation tile, String name) {
            super(tile, name);
        }

        @Callback(doc = "function():table; Returns sensor information about this block", direct = false)
        public Object[] getSensorInformation(Context c, Arguments a) {
            List<IChatComponent> info = new ArrayList<>();
            tile.getInfoData(info);
            tile.getExtraInfoData(info);
            return new Object[] { IGregTechDeviceInformation.toPlainText(info).toArray(new String[0]) };
        }
    }

    @Override
    public Class<?> getTileEntityClass() {
        return IGregTechDeviceInformation.class;
    }

    @Override
    public boolean worksWith(World world, int x, int y, int z, ForgeDirection side) {
        TileEntity tileEntity = world.getTileEntity(x, y, z);
        return tileEntity != null && tileEntity instanceof IGregTechDeviceInformation
                && ((IGregTechDeviceInformation) tileEntity).isGivingInformation();
    }

    @Override
    public ManagedEnvironment createEnvironment(World world, int x, int y, int z, ForgeDirection side) {
        return new ManagedEnvironmentInfo((IGregTechDeviceInformation) world.getTileEntity(x, y, z), "gt_machine");
    }
}
