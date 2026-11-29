package io.github.santipdr.specialpickaxes.test;

import io.github.santipdr.specialpickaxes.SpecialPickaxes;
import io.github.santipdr.specialpickaxes.artifact.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.*;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;

/** Disposable survival rescue fixture. Only the actual keyboard/network may activate it. */
final class SolarRenewalClientValidation {
    private SolarRenewalClientValidation(){}
    static boolean tick(ServerPlayer p){
        var data=p.getPersistentData();long now=ArtifactState.now(p);
        if(data.getBoolean("solarClientVerified"))return true;
        if(!data.contains("solarClientStart")){
            WorkQueue.cancel(p);p.gameMode.changeGameModeForPlayer(GameType.SURVIVAL);
            p.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(SpecialPickaxes.PICKS.get(ArtifactKind.PALIMPSEST).get()));
            p.removeEffect(MobEffects.REGENERATION);p.removeEffect(MobEffects.ABSORPTION);p.removeEffect(MobEffects.FIRE_RESISTANCE);
            p.getFoodData().setFoodLevel(10);p.setHealth(10);p.setSecondsOnFire(5);
            p.addEffect(new MobEffectInstance(MobEffects.POISON,200,0));
            ArtifactState.of(p,ArtifactKind.PALIMPSEST).remove("alternateReady");ArtifactState.of(p,ArtifactKind.PALIMPSEST).remove("inputTick");
            p.serverLevel().setBlock(new BlockPos(12,101,10),Blocks.TERRACOTTA.defaultBlockState(),2);
            data.putLong("solarClientStart",now);return false;
        }
        if(now-data.getLong("solarClientStart")>200)throw new IllegalStateException("Solar rescue real keyboard input timed out");
        if(now-data.getLong("solarClientStart")<20)return false;
        if(!data.getBoolean("solarClientReady")){
            data.putBoolean("solarClientReady",true);p.sendSystemMessage(Component.literal("SOLAR_RENEWAL_READY"));return false;
        }
        if(ArtifactState.of(p,ArtifactKind.PALIMPSEST).getLong("alternateReady")<=0)return false;
        if(p.getHealth()!=p.getMaxHealth()||p.isOnFire()||p.hasEffect(MobEffects.POISON)
                ||!p.hasEffect(MobEffects.ABSORPTION)||!p.hasEffect(MobEffects.REGENERATION)||!p.hasEffect(MobEffects.FIRE_RESISTANCE)
                ||WorkQueue.busy(p)||!p.serverLevel().getBlockState(new BlockPos(12,101,10)).is(Blocks.TERRACOTTA))
            throw new IllegalStateException("Solar rescue did not restore/cleanse/protect without mining through real X-key");
        p.sendSystemMessage(Component.literal("SOLAR_RENEWAL_OK health="+p.getHealth()+" cleansed=true protected=true terrain=intact"));
        data.putBoolean("solarClientVerified",true);p.gameMode.changeGameModeForPlayer(GameType.CREATIVE);return true;
    }
}
