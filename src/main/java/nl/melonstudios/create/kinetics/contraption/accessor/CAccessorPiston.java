package nl.melonstudios.create.kinetics.contraption.accessor;

import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import nl.melonstudios.create.entity.EntityContraptionPiston;
import nl.melonstudios.create.kinetics.contraption.ContraptionInventory;
import nl.melonstudios.create.util.BlockRotationHelper;
import org.joml.Vector3f;
import org.joml.Vector3fc;

public class CAccessorPiston implements IContraptionAccessor {
    private final EntityContraptionPiston entity;

    public CAccessorPiston(EntityContraptionPiston entity) {
        this.entity = entity;
    }

    @Override
    public BlockPos getWorldPos(BlockPos localPos) {
        Vector3f vec = new Vector3f();
        this.getWorldPos(localPos, vec);
        return new BlockPos(vec.x, vec.y, vec.z);
    }

    @Override
    public BlockPos getWorldPos(Vector3fc localPos) {
        Vector3f vec = new Vector3f();
        this.getWorldPos(localPos, vec);
        return new BlockPos(vec.x, vec.y, vec.z);
    }

    @Override
    public void getWorldPos(Vector3fc localPos, Vector3f store) {
        BlockRotationHelper.rotateNormal(localPos, this.entity.cachedFacing.getAxis(), this.entity.cachedFacing.getOpposite().getHorizontalAngle(), store);
        int extension = Math.round(entity.cachedExtension);
        store.add((float) this.entity.posX + (this.entity.cachedFacing.getFrontOffsetX() * extension)
                , (float) this.entity.posY + (this.entity.cachedFacing.getFrontOffsetY() * extension)
                , (float) this.entity.posZ + (this.entity.cachedFacing.getFrontOffsetZ() * extension)
        );
    }

    @Override
    public void getWorldPos(BlockPos localPos, Vector3f store) {
        BlockRotationHelper.rotateNormal(localPos, this.entity.cachedFacing.getAxis(), this.entity.cachedFacing.getOpposite().getHorizontalAngle(), store);
        int extension = Math.round(entity.cachedExtension);
        store.add((float) this.entity.posX + (this.entity.cachedFacing.getFrontOffsetX() * extension)
                , (float) this.entity.posY + (this.entity.cachedFacing.getFrontOffsetY() * extension)
                , (float) this.entity.posZ + (this.entity.cachedFacing.getFrontOffsetZ() * extension)
        );
    }

    @Override
    public void getNormal(EnumFacing facing, Vector3f store) {
        BlockRotationHelper.rotateNormal(facing.getDirectionVec(), this.entity.cachedFacing.getAxis(), this.entity.cachedFacing.getOpposite().getHorizontalAngle(), store);
    }
    @Override
    public void pauseContraption() {
        this.entity.pauseContraption();
    }

    @Override
    public ContraptionInventory getInventory() {
        return this.entity.contraption != null ? this.entity.contraption.inventory : ContraptionInventory.empty();
    }
}
