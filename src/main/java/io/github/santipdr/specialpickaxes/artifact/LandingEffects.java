package io.github.santipdr.specialpickaxes.artifact;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;

/** Renew fall-guard support with a buffer, rather than invoking effect hooks every tick. */
final class LandingEffects {
    private LandingEffects(){}
    static void maintain(ServerPlayer player){
        var current=player.getEffect(MobEffects.SLOW_FALLING);
        // Negative duration is vanilla's infinite sentinel. Do not touch an external
        // stronger/longer effect or continually rebuild its hidden-effect chain.
        if(current!=null&&(current.getDuration()<0||current.getAmplifier()>0||current.getDuration()>20))return;
        player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING,40,0,false,false,true));
    }
}
