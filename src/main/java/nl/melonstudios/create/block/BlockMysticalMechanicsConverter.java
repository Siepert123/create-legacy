package nl.melonstudios.create.block;

import net.minecraft.block.Block;
import net.minecraft.block.ITileEntityProvider;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.tileentity.TileEntity;
import nl.melonstudios.create.init.ItemInit;
import nl.melonstudios.create.util.BlockProperties;
import nl.melonstudios.create.tileentity.TileEntityMysticalMechanicsConverter;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

public class BlockMysticalMechanicsConverter extends BlockKineticDirectionalBase implements ITileEntityProvider {
    // state.getValue(FACING)               is create side
    // state.getValue(FACING).getOpposite() is Mystical Mechanics side
    public BlockMysticalMechanicsConverter(Material blockMaterialIn, MapColor blockMapColorIn) {
        // This is just a shaft after all.
        super(blockMaterialIn, blockMapColorIn);

        this.setRegistryName("mystical_mechanics_converter");
        this.setUnlocalizedName("create.mystical_mechanics_converter");

        this.setResistance(BlockProperties.STONE_RESISTANCE);
        this.setHardness(BlockProperties.STONE_HARDNESS);

        this.setHarvestLevel("pickaxe", 0);

        this.setCreativeTab(ItemInit.TAB_CREATE);
    }
    @Nullable
    @Override
    public TileEntity createNewTileEntity(World worldIn, int meta) {
        return new TileEntityMysticalMechanicsConverter();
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
    public void neighborChanged(IBlockState state, World world, BlockPos pos, Block blockIn, BlockPos fromPos) {
        // If neighbor changed, then mystical mechanics has some movement
        super.neighborChanged(state, world, pos, blockIn, fromPos);
        // Push that movement into TE
        TileEntityMysticalMechanicsConverter te = (TileEntityMysticalMechanicsConverter) world.getTileEntity(pos);
        te.updateMMOutput();
    }
    // Notify TE in case block is broken before removing it
    @Override
    public void breakBlock(World world, @Nonnull BlockPos pos, @Nonnull IBlockState state) {
        TileEntityMysticalMechanicsConverter te = (TileEntityMysticalMechanicsConverter) world.getTileEntity(pos);
        te.breakBlock();
        super.breakBlock(world, pos, state);
    }

}
