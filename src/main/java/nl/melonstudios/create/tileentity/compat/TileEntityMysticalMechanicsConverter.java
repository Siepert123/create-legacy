package nl.melonstudios.create.tileentity.compat;

import com.melonstudios.melonlib.misc.BlockStateProperties;
import net.minecraft.util.EnumFacing;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import nl.melonstudios.create.block.compat.BlockMysticalMechanicsConverter;
import nl.melonstudios.create.tileentity.TileEntityKineticGeneratorBase;
import mysticalmechanics.api.DefaultMechCapability;
import mysticalmechanics.api.IMechCapability;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import static mysticalmechanics.api.MysticalMechanicsAPI.MECH_CAPABILITY;

public class TileEntityMysticalMechanicsConverter extends TileEntityKineticGeneratorBase {
    private IMechCapability mechCapability;
    private boolean hasPoweredMM = false;
    private BlockMysticalMechanicsConverter.Direction old_dir = BlockMysticalMechanicsConverter.Direction.CREATE_TO_MM;

    // Constructor
    public TileEntityMysticalMechanicsConverter() {
        super();
        this.mechCapability = new OutputMechCapability();
    }

    // Helpers
    @SideOnly(Side.CLIENT)
    public EnumFacing getRenderFacing() {
        return this.getCreateSide();
    }

    protected EnumFacing getCreateSide() {
        return this.getState().getValue(BlockStateProperties.FACING);
    }

    protected EnumFacing getMMSide() {
        return this.getState().getValue(BlockStateProperties.FACING).getOpposite();
    }

    // Create IO
    @SideOnly(Side.CLIENT)
    public EnumFacing.Axis getRenderAxis() {
        return this.getCreateSide().getAxis();
    }

    @Override
    public void tick() {
        if (!(this.world.getBlockState(this.getPos()).getBlock() instanceof BlockMysticalMechanicsConverter)) {
            // We are broken, but not yet removed.
            return;
        }
        super.tick();
        if (this.world == null || this.world.isRemote) return;
        if (this.old_dir != this.world.getBlockState(this.getPos()).getValue(BlockMysticalMechanicsConverter.DIRECTION)) {
            this.updateGeneratedRotation();
            // It seems like updateGeneratedRotation could run for enough time,
            // to make make block broken in-between of these two calls.
            if (!(this.world.getBlockState(this.getPos()).getBlock() instanceof BlockMysticalMechanicsConverter)) {
                // We are broken, but not yet removed.
                return;
            }
            if (this.old_dir == BlockMysticalMechanicsConverter.Direction.CREATE_TO_MM) {
                this.reactivateSource = true;
            }
            this.old_dir = this.world.getBlockState(this.getPos()).getValue(BlockMysticalMechanicsConverter.DIRECTION);
        }
        if (this.world.getBlockState(this.getPos()).getValue(BlockMysticalMechanicsConverter.DIRECTION) == BlockMysticalMechanicsConverter.Direction.CREATE_TO_MM) {
            this.hasPoweredMM = this.getSpeed() != 0;
            // Here we want create facing.
            // NOTE: Create operate on rotation direction and its speed.
            // Mystical Mechanics operates on power, and somehow calculates speed from it.
            float new_power = Math.abs(this.getSpeed());
            this.mechCapability.setPower(new_power, this.getCreateSide());
            // System.out.println("Adding power to MM side (" + new_power + ")");
        } else if (this.world.getBlockState(this.getPos()).getValue(BlockMysticalMechanicsConverter.DIRECTION) == BlockMysticalMechanicsConverter.Direction.MM_TO_CREATE) {
            if (this.hasPoweredMM) {
                this.updateMMOutput(true);
                this.hasPoweredMM = false;
            }
            // System.out.println("Apply generator tick.");
        }
    }

    @Override
    public float getGeneratedSpeed() {
        if (!(this.world.getBlockState(this.getPos()).getBlock() instanceof BlockMysticalMechanicsConverter)) {
            // We are broken, but not yet removed.
            return 0.0F;
        }
        if (this.world.getBlockState(this.getPos()).getValue(BlockMysticalMechanicsConverter.DIRECTION) == BlockMysticalMechanicsConverter.Direction.MM_TO_CREATE) {
            // System.out.println("Generating from MM power "+this.mechCapability.getPower(this.getMMSide()));
            return (float) this.mechCapability.getPower(this.getMMSide());
        } else {
            return 0.0F;
        }
    }

    // MM IO
    public void updateMMOutput(boolean depower) {
        // Depower actually run when Mystical Mechanics to Create mode is used.
        if (!depower) {
            if (!(this.world.getBlockState(this.getPos()).getBlock() instanceof BlockMysticalMechanicsConverter)) {
                // We are broken, but not yet removed.
                return;
            }
            // Wrong mode. But we may as well try to update motor power
            if (this.world.getBlockState(this.getPos()).getValue(BlockMysticalMechanicsConverter.DIRECTION) == BlockMysticalMechanicsConverter.Direction.MM_TO_CREATE) {
                this.updateGeneratedRotation();
                return;
            }
        }
        System.out.println("Propagating MM energy");
        EnumFacing mm_facing = this.getMMSide();
        // So, we take TE in the MM side's direction
        TileEntity te = world.getTileEntity(pos.offset(mm_facing));
        // Something updated us, but no IMechCapability holder - nothing to do
        if (te == null || !te.hasCapability(MECH_CAPABILITY, mm_facing)) {
            System.out.println("Oops, wront TE.");
            return;
        }
        IMechCapability mech = te.getCapability(MECH_CAPABILITY, mm_facing);
        if (mech.isInput(mm_facing)) {
            if (depower) {
                // No more power, converter direction changed.
                // this.mechCapability.setPower(0.0F, this.getCreateSide());
                System.out.println("Depowering MM inputs.");
                mech.setPower(0.0F, mm_facing);
            } else {
                if (mech.getPower(mm_facing) < this.mechCapability.getPower(this.getCreateSide()) ) {
                    // Probably create updates us, as we are connected to input - power it.
                    // Also, skip this if it would lead to less power.
                    mech.setPower(this.mechCapability.getPower(this.getCreateSide()), mm_facing);
                }
            }
        }
    }

    public void breakBlock() {
        this.mechCapability.setPower(0, null);
        if (this.hasPoweredMM) {
            this.updateMMOutput(true);
        }
    }

    // MM capabilities and their NBT serialization
    @Override
    public boolean hasCapability(@Nonnull Capability<?> capability, @Nullable EnumFacing facing) {
        EnumFacing mm_facing = this.getMMSide();
        if (capability == MECH_CAPABILITY && facing == mm_facing) {
            return true;
        }
        return super.hasCapability(capability, facing);
    }

    @Nullable
    @Override
    public <T> T getCapability(@Nonnull Capability<T> capability, @Nullable EnumFacing facing) {
        EnumFacing mm_facing = this.getMMSide();
        if (capability == MECH_CAPABILITY && facing == mm_facing) {
            return (T) this.mechCapability;
        }
        return super.getCapability(capability, facing);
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

    // Our "capabilities" as seen by Mystical Mechanics
    class OutputMechCapability extends DefaultMechCapability {

        // Input and output on the same side
        @Override
        public boolean isInput(EnumFacing from) {
            if (!(world.getBlockState(getPos()).getBlock() instanceof BlockMysticalMechanicsConverter)) {
                // We are broken, but not yet removed.
                return false;
            }
            if (world.getBlockState(getPos()).getValue(BlockMysticalMechanicsConverter.DIRECTION) == BlockMysticalMechanicsConverter.Direction.MM_TO_CREATE && from == getMMSide()) {
                return true;
            }
            return false;
        }

        @Override
        public boolean isOutput(EnumFacing from) {
            if (!(world.getBlockState(getPos()).getBlock() instanceof BlockMysticalMechanicsConverter)) {
                // We are broken, but not yet removed.
                return false;
            }
            if (world.getBlockState(getPos()).getValue(BlockMysticalMechanicsConverter.DIRECTION) == BlockMysticalMechanicsConverter.Direction.CREATE_TO_MM && from == getMMSide()) {
                return true;
            }
            return false;
        }

        // Some glue
        @Override
        public void onPowerChange() {
            updateMMOutput(false);
        }
    }
}
