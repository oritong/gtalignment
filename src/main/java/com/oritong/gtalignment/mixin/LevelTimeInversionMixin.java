package com.oritong.gtalignment.mixin;

import com.oritong.gtalignment.time.SanFranciscoTimeState;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelTimeAccess;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(Level.class)
public abstract class LevelTimeInversionMixin implements LevelTimeAccess {
    @Override
    public float getTimeOfDay(float partialTick) {
        Level self = (Level) (Object) this;
        long dayTime = self.getDayTime();
        if (SanFranciscoTimeState.shouldInvert(self)) {
            dayTime += 12000L;
        }
        return self.dimensionType().timeOfDay(dayTime);
    }
}
