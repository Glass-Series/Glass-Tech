package net.glasslauncher.mods.glasstech.blocks.transformer;

import net.glasslauncher.mods.glasstech.VoltageTier;
import net.glasslauncher.mods.glasstech.blocks.machine.PowerStorageBlockEntityTemplate;
import net.modificationstation.stationapi.api.block.BlockState;
import net.modificationstation.stationapi.api.state.property.Properties;
import net.modificationstation.stationapi.api.util.math.Direction;
import org.jetbrains.annotations.Nullable;

import static net.modificationstation.stationapi.api.state.property.Properties.FACING;

public abstract class TransformerBlockEntity extends PowerStorageBlockEntityTemplate {
    public VoltageTier stepDown;
    public VoltageTier stepUp;
    public boolean steppingUp = false;

    public TransformerBlockEntity() {
        super(VoltageTier.LV, VoltageTier.LV.maxVoltage * 2);
        VoltageTier voltageTier = getTier();
        stepDown = voltageTier;
        stepUp = voltageTier.stepUp();
        setCapacity(voltageTier.maxVoltage * 2);
        setAmps(getAmps()); // Voltage tier might have changed and setAmps updates maxEnergyTransfer.
    }

    protected abstract VoltageTier getTier();

    @Override
    public void tick() {
        super.tick();
        if (world.isRemote) {
            return;
        }
        steppingUp = world.getPowerLevel(x, y, z) > 0;
    }

    @Override
    public int getMaxEnergyOutput(@Nullable Direction direction) {
        if (direction == null || direction == world.getBlockState(x, y, z).get(FACING)) {
            return stepUp.maxVoltage;
        }
        return stepDown.maxVoltage;
    }

    @Override
    public int getMaxOutputVoltage(@Nullable Direction direction) {
        if (direction == null || direction == world.getBlockState(x, y, z).get(FACING)) {
            return stepUp.maxVoltage;
        }
        return stepDown.maxVoltage;
    }

    @Override
    public int getMaxEnergyInput(@Nullable Direction direction) {
        if (direction != null && direction == world.getBlockState(x, y, z).get(FACING)) {
            return stepUp.maxVoltage;
        }
        return stepDown.maxVoltage;
    }

    @Override
    public int getMaxInputVoltage(@Nullable Direction direction) {
        if (direction == null || direction == world.getBlockState(x, y, z).get(FACING)) {
            return stepUp.maxVoltage;
        }
        return stepDown.maxVoltage;
    }

    @Override
    public boolean canReceiveEnergy(@Nullable Direction direction) {
        BlockState state = world.getBlockState(x, y, z);
        if (!state.contains(Properties.FACING)) {
            return false; // Ruh roh stapi broke again
        }
        return direction == null || (steppingUp == (direction != state.get(Properties.FACING)));
    }

    @Override
    public boolean canExtractEnergy(@Nullable Direction direction) {
        BlockState state = world.getBlockState(x, y, z);
        if (!state.contains(Properties.FACING)) {
            return false; // Ruh roh stapi broke again
        }
        return direction == null || (steppingUp == (direction == state.get(Properties.FACING)));
    }

    @Override
    public String getName() {
        return stepDown.name() + " Transformer";
    }
}
