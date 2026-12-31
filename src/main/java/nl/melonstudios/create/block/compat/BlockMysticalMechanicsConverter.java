package nl.melonstudios.create.block.compat;

import net.minecraft.block.Block;
import net.minecraft.block.ITileEntityProvider;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyEnum;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.IStringSerializable;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.tileentity.TileEntity;
import nl.melonstudios.create.init.ItemInit;
import nl.melonstudios.create.util.BlockProperties;
import nl.melonstudios.create.tileentity.compat.TileEntityMysticalMechanicsConverter;
import nl.melonstudios.create.block.BlockKineticDirectionalBase;
import nl.melonstudios.create.util.Utils;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

public class BlockMysticalMechanicsConverter extends BlockKineticDirectionalBase implements ITileEntityProvider {
    public enum Direction
            implements
            IStringSerializable {
        CREATE_TO_MM(
                "c2mm"),
        MM_TO_CREATE(
                "mm2c");

        private final String name;

        Direction(
                String name) {
            this.name = name;
        }

        @Override
        public String getName() {
            return this.name;
        }
    };

    // state.getValue(FACING) is create's side
    // state.getValue(FACING).getOpposite() is Mystical Mechanics' side
    // On a real block create's side would be to the east when you stand on top
    // of the block.

    public static final PropertyEnum<Direction> DIRECTION = PropertyEnum.create("direction", Direction.class);

    public BlockMysticalMechanicsConverter(
            Material blockMaterialIn,
            MapColor blockMapColorIn) {
        // This is just a shaft after all.
        super(blockMaterialIn,
                blockMapColorIn);

        this.setRegistryName("mystical_mechanics_converter");
        this.setUnlocalizedName("create.mystical_mechanics_converter");

        this.setResistance(BlockProperties.STONE_RESISTANCE);
        this.setHardness(BlockProperties.STONE_HARDNESS);

        this.setHarvestLevel("pickaxe", 0);

        this.setCreativeTab(ItemInit.TAB_CREATE);

        this.setDefaultState(this.getDefaultState().withProperty(FACING, EnumFacing.NORTH).withProperty(DIRECTION, Direction.CREATE_TO_MM));
    }

    @Override
    protected BlockStateContainer createBlockState() {
        return new BlockStateContainer(this, FACING, DIRECTION);
    }

    @Override
    public int getMetaFromState(IBlockState state) {
        return (state.getValue(FACING).getIndex() & 0b0111) | (state.getValue(DIRECTION) == Direction.MM_TO_CREATE ? 0b1000 : 0b0000);
    }

    @Override
    public IBlockState getStateFromMeta(int meta) {
        return this.getDefaultState().withProperty(FACING, EnumFacing.VALUES[meta & 0b0111]).withProperty(DIRECTION, (meta & 0b1000) == 0 ? Direction.CREATE_TO_MM : Direction.MM_TO_CREATE);
    }

    @Nullable
    @Override
    public TileEntity createNewTileEntity(World worldIn, int meta) {
        return new TileEntityMysticalMechanicsConverter();
    }

    @Override
    public boolean onWrenched(World world, BlockPos pos, IBlockState state, EnumFacing side, float hitX, float hitY, float hitZ) {
        Utils.setBlockTESafe(world, pos, state.cycleProperty(DIRECTION), 3);
        return true;
    }

    @Override
    public boolean hasShaftTowards(World world, BlockPos pos, IBlockState state, EnumFacing side) {
        // Create shaft only on create side
        return side == state.getValue(FACING);
    }

    @Override
    public EnumFacing.Axis getRotationAxis(IBlockState state) {
        // Rotate over axis going trough both interesting sides
        return state.getValue(FACING).getAxis();
    }

    // public void neighborChanged(IBlockState state, World world, BlockPos pos, Block blockIn, BlockPos fromPos) {
    //     // TODO: This is probably not necessary. `tick` scans on MM changes on its own.
    //     // If neighbor changed, then mystical mechanics has some movement
    //     super.neighborChanged(state, world, pos, blockIn, fromPos);
    //     // Push that movement into TE
    //     TileEntityMysticalMechanicsConverter te = (TileEntityMysticalMechanicsConverter) world.getTileEntity(pos);
    //     te.updateMMOutput(false);
    // }

    // Notify TE in case block is broken before removing it
    @Override
    public void breakBlock(World world, @Nonnull BlockPos pos, @Nonnull IBlockState state) {
        TileEntityMysticalMechanicsConverter te = (TileEntityMysticalMechanicsConverter) world.getTileEntity(pos);
        te.breakBlock();
        super.breakBlock(world, pos, state);
    }

    // Fix broken placement. Maybe bug is somewhere it my code, and maybe I use
    // wrong face everywhere else, but it is easier to just add this override ;)
    @Nullable
    @Override
    public EnumFacing getPreferredFacing(World world, BlockPos pos) {
        EnumFacing f = super.getPreferredFacing(world, pos);
        if (f == null)
            return null;
        return f.getOpposite();
    }
}
