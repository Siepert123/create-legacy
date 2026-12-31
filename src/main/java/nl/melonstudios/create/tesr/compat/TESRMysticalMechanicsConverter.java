package nl.melonstudios.create.tesr.compat;

import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import nl.melonstudios.create.tileentity.compat.TileEntityMysticalMechanicsConverter;
import nl.melonstudios.create.tesr.TESRKineticBase;

@SideOnly(Side.CLIENT)
public class TESRMysticalMechanicsConverter extends TESRKineticBase<TileEntityMysticalMechanicsConverter> {
    @Override
    protected void render(TileEntityMysticalMechanicsConverter te, float pt, float alpha) {
        this.spinHalfShaft(te, te.getSpeed(), te.getRenderFacing(), pt);
    }
}
