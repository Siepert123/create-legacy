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
        int extension = Math.round(entity.cachedExtension);
        final int offsetX, offsetY, offsetZ;
        if (entity.cachedFacing != null && extension != 0) {
            offsetX = entity.cachedFacing.getFrontOffsetX() * extension;
            offsetY = entity.cachedFacing.getFrontOffsetY() * extension;
            offsetZ = entity.cachedFacing.getFrontOffsetZ() * extension;
        } else {
            offsetX = 0;
            offsetY = 0;
            offsetZ = 0;
        }
        return new BlockPos(vec.x + offsetX, vec.y + offsetY, vec.z + offsetZ);
    }

    @Override
    public BlockPos getWorldPos(Vector3fc localPos) {
        Vector3f vec = new Vector3f();
        this.getWorldPos(localPos, vec);
        int extension = Math.round(entity.cachedExtension);
        final int offsetX, offsetY, offsetZ;
        if (entity.cachedFacing != null && extension != 0) {
            offsetX = entity.cachedFacing.getFrontOffsetX() * extension;
            offsetY = entity.cachedFacing.getFrontOffsetY() * extension;
            offsetZ = entity.cachedFacing.getFrontOffsetZ() * extension;
        } else {
            offsetX = 0;
            offsetY = 0;
            offsetZ = 0;
        }
        return new BlockPos(vec.x + offsetX, vec.y + offsetY, vec.z + offsetZ);
    }

    @Override
    public void getWorldPos(Vector3fc localPos, Vector3f store) {
        BlockRotationHelper.rotateNormal(localPos, this.entity.cachedFacing.getAxis(), this.entity.cachedFacing.getOpposite().getHorizontalAngle(), store);
        int extension = Math.round(entity.cachedExtension);
        final int offsetX, offsetY, offsetZ;
        if (entity.cachedFacing != null && extension != 0) {
            offsetX = entity.cachedFacing.getFrontOffsetX() * extension;
            offsetY = entity.cachedFacing.getFrontOffsetY() * extension;
            offsetZ = entity.cachedFacing.getFrontOffsetZ() * extension;
        } else {
            offsetX = 0;
            offsetY = 0;
            offsetZ = 0;
        }
        store.add((float) this.entity.posX + offsetX, (float) this.entity.posY + offsetY, (float) this.entity.posZ + offsetZ);
    }

    @Override
    public void getWorldPos(BlockPos localPos, Vector3f store) {
        BlockRotationHelper.rotateNormal(localPos, this.entity.cachedFacing.getAxis(), this.entity.cachedFacing.getOpposite().getHorizontalAngle(), store);
        int extension = Math.round(entity.cachedExtension);
        final int offsetX, offsetY, offsetZ;
        if (entity.cachedFacing != null && extension != 0) {
            offsetX = entity.cachedFacing.getFrontOffsetX() * extension;
            offsetY = entity.cachedFacing.getFrontOffsetY() * extension;
            offsetZ = entity.cachedFacing.getFrontOffsetZ() * extension;
        } else {
            offsetX = 0;
            offsetY = 0;
            offsetZ = 0;
        }
        store.add((float) this.entity.posX + offsetX, (float) this.entity.posY + offsetY, (float) this.entity.posZ + offsetZ);
    }
    @Override
    public void getNormal(EnumFacing facing, Vector3f store) {
        BlockRotationHelper.rotateNormal(facing.getDirectionVec(), this.entity.cachedFacing.getAxis(), this.entity.cachedFacing.getHorizontalAngle(), store);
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
