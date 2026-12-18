package pl.asie.computronics.integration.gregtech.gregtech5;

import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import gregtech.api.metatileentity.BaseMetaTileEntity;
import gregtech.common.tileentities.machines.multi.purification.MTEPurificationUnitBase;
import li.cil.oc.api.machine.Arguments;
import li.cil.oc.api.machine.Callback;
import li.cil.oc.api.machine.Context;
import li.cil.oc.api.network.ManagedEnvironment;
import li.cil.oc.api.prefab.DriverSidedTileEntity;
import pl.asie.computronics.integration.ManagedEnvironmentOCTile;

public class DriverPurificationUnit extends DriverSidedTileEntity {

    public static class ManagedEnvironmentPurificationUnit extends ManagedEnvironmentOCTile<BaseMetaTileEntity> {

        public ManagedEnvironmentPurificationUnit(BaseMetaTileEntity tile) {
            super(tile, "gt_machine");
        }

        @Callback(
                doc = "function():number or (nil, string); Returns the parallel limit of a purification unit",
                direct = true)
        public Object[] getParallelLimit(Context c, Arguments a) {
            if (!(tile.getMetaTileEntity() instanceof MTEPurificationUnitBase<?>unit)) {
                return new Object[] { null, "Machine is not a purification unit." };
            }
            return new Object[] { unit.getMaxParallel() };
        }

        @Callback(
                doc = "function(limit:number):boolean or (nil, string); Sets the parallel limit of a purification unit for the next cycle. Must be between 1 and 2147483647. Returns true on success.")
        public Object[] setParallelLimit(Context c, Arguments a) {
            if (!(tile.getMetaTileEntity() instanceof MTEPurificationUnitBase<?>unit)) {
                return new Object[] { null, "Machine is not a purification unit." };
            }
            int limit = a.checkInteger(0);
            if (limit < 1) {
                return new Object[] { null, "Parallel limit must be at least 1." };
            }
            unit.setMaxParallel(limit);
            unit.markDirty();
            return new Object[] { true };
        }
    }

    @Override
    public Class<?> getTileEntityClass() {
        return BaseMetaTileEntity.class;
    }

    @Override
    public boolean worksWith(World world, int x, int y, int z, ForgeDirection side) {
        return world.getTileEntity(x, y, z) instanceof BaseMetaTileEntity tile
                && tile.getMetaTileEntity() instanceof MTEPurificationUnitBase<?>;
    }

    @Override
    public ManagedEnvironment createEnvironment(World world, int x, int y, int z, ForgeDirection side) {
        return new ManagedEnvironmentPurificationUnit((BaseMetaTileEntity) world.getTileEntity(x, y, z));
    }
}
