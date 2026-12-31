package nl.melonstudios.create.tileentity;

import com.melonstudios.melonlib.misc.BlockStateProperties;
import net.minecraft.util.EnumFacing;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import mysticalmechanics.api.DefaultMechCapability;
import mysticalmechanics.api.IMechCapability;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import static mysticalmechanics.api.MysticalMechanicsAPI.MECH_CAPABILITY;

public class TileEntityMysticalMechanicsConverter extends TileEntityKinetic {
    private IMechCapability mechCapability;
    // Constructor
    public TileEntityMysticalMechanicsConverter() {
        super();
        this.mechCapability = new OutputMechCapability();
    }
    // Render
    @SideOnly(Side.CLIENT)
    public EnumFacing getRenderFacing() {
        return this.getState().getValue(BlockStateProperties.FACING);
    }
    // Create IO
    @SideOnly(Side.CLIENT)
    public EnumFacing.Axis getRenderAxis() {
        return this.getState().getValue(BlockStateProperties.AXIS);
    }
    @Override
    public void tick() {
        this.markDirty();
        super.tick();
        // Here we want create facing
        EnumFacing c_facing = this.getState().getValue(BlockStateProperties.FACING);
        this.mechCapability.setPower(this.getSpeed(), c_facing);
    }
    // MM IO
    public void updateMMOutput() {
        // Block's facing is create's "side" and opposite to it is a mystical mechanics one
        EnumFacing mm_facing = this.getState().getValue(BlockStateProperties.FACING).getOpposite();
        // So, we take TE in the direction opposite to stored one.
        TileEntity te = world.getTileEntity(pos.offset(mm_facing));
        // Something updated us, but no IMechCapability holder - nothing to do
        if(te == null || !te.hasCapability(MECH_CAPABILITY, mm_facing)) return;
        // Update IMechCapability if possible
        IMechCapability mech = te.getCapability(MECH_CAPABILITY, mm_facing);
        if(!mech.isInput(mm_facing)) return;
        mech.setPower(this.mechCapability.getPower(null), mm_facing);
    }
    public void breakBlock() {
        this.mechCapability.setPower(0, null);
    }
    // MM capabilities and their NBT serialization
    @Override
    public boolean hasCapability(@Nonnull Capability<?> capability, @Nullable EnumFacing facing) {
        // Block's facing is create's "side" and opposite to it is a mystical mechanics one
        EnumFacing sfacing = this.getState().getValue(BlockStateProperties.FACING);
        if (capability == MECH_CAPABILITY && facing.getOpposite() == sfacing) {
            return true;
        }
        return super.hasCapability(capability, facing);
    }
    @Nullable
    @Override
    public <T> T getCapability(@Nonnull Capability<T> capability, @Nullable EnumFacing facing) {
        // Block's facing is create's "side" and opposite to it is a mystical mechanics one
        EnumFacing sfacing = this.getState().getValue(BlockStateProperties.FACING);
        if (capability == MECH_CAPABILITY && facing.getOpposite() == sfacing) {
            return (T) this.mechCapability;
        }
        return super.getCapability(capability, facing);
    }
    // Our "capabilities" as seen by Mystical Mechanics
    class OutputMechCapability extends DefaultMechCapability {
        // One-side bridge for now
        @Override
        public boolean isInput(EnumFacing from) {
            return false;
        }

        @Override
        public boolean isOutput(EnumFacing from) {
            return true;
        }

        @Override
        public void onPowerChange() {
            updateMMOutput();
        }
    }
    @Nonnull
    @Override
    public NBTTagCompound writeToNBT(NBTTagCompound compound) {
        super.writeToNBT(compound);
        this.mechCapability.writeToNBT(compound);
        return compound;
    }
    @Override
    public void readFromNBT(NBTTagCompound compound) {
        super.readFromNBT(compound);
        this.mechCapability.readFromNBT(compound);
    }
}
