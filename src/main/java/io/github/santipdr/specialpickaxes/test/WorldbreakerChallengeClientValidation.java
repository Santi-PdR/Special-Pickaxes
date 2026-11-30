package io.github.santipdr.specialpickaxes.test;

import io.github.santipdr.specialpickaxes.SpecialPickaxes;
import io.github.santipdr.specialpickaxes.artifact.*;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.*;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;

/** Native AI target acquisition from a physical secondary key, without synthetic target events. */
final class WorldbreakerChallengeClientValidation {
    private WorldbreakerChallengeClientValidation(){}
    static boolean tick(ServerPlayer p){
        var data=p.getPersistentData();long now=ArtifactState.now(p);var level=p.serverLevel();
        if(data.getBoolean("titanVerified"))return true;
        if(!data.contains("titanStart")){
            WorkQueue.cancel(p);p.removeEffect(MobEffects.DAMAGE_RESISTANCE);p.removeEffect(MobEffects.ABSORPTION);
            for(var at:BlockPos.betweenClosed(new BlockPos(118,139,12),new BlockPos(130,144,18)))
                level.setBlock(at,(at.getY()==139?Blocks.BEDROCK:Blocks.AIR).defaultBlockState(),2);
            level.setBlock(new BlockPos(123,140,12),Blocks.TERRACOTTA.defaultBlockState(),2);
            p.connection.teleport(120.5,140,14.5,-90,0);p.setDeltaMovement(net.minecraft.world.phys.Vec3.ZERO);p.gameMode.changeGameModeForPlayer(GameType.SURVIVAL);
            p.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(SpecialPickaxes.PICKS.get(ArtifactKind.WORLDBREAKER).get()));
            ArtifactState.of(p,ArtifactKind.WORLDBREAKER).remove("alternateReady");ArtifactState.of(p,ArtifactKind.WORLDBREAKER).remove("inputTick");
            var mob=EntityType.ZOMBIE.create(level);mob.setPersistenceRequired();mob.setItemSlot(EquipmentSlot.HEAD,new ItemStack(Items.NETHERITE_HELMET));mob.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0);mob.setPos(128.5,140,14.5);
            if(!level.addFreshEntity(mob))throw new IllegalStateException("Titan fixture failed to join");
            data.putUUID("titanMob",mob.getUUID());data.putLong("titanStart",now);return false;
        }
        if(now-data.getLong("titanStart")>240)throw new IllegalStateException("Real Titan challenge input timed out");
        if(now-data.getLong("titanStart")<20)return false;
        if(!data.getBoolean("titanReady")){data.putBoolean("titanReady",true);p.sendSystemMessage(Component.literal("WORLDBREAKER_CHALLENGE_READY"));return false;}
        if(ArtifactState.of(p,ArtifactKind.WORLDBREAKER).getLong("alternateReady")<=0)return false;
        var entity=level.getEntity(data.getUUID("titanMob"));
        if(!(entity instanceof net.minecraft.world.entity.Mob mob))throw new IllegalStateException("Titan target missing");
        if(mob.getTarget()!=p||mob.isNoAi()||mob.getHealth()!=20||!mob.hasEffect(MobEffects.WEAKNESS)
                ||!p.hasEffect(MobEffects.DAMAGE_RESISTANCE)||p.getEffect(MobEffects.DAMAGE_RESISTANCE).getAmplifier()!=3
                ||p.getAbsorptionAmount()!=40||WorkQueue.busy(p)||DomainFields.active(p)||!level.getBlockState(new BlockPos(123,140,12)).is(Blocks.TERRACOTTA))
            throw new IllegalStateException("Titan real native aggro/protection/no terrain contract failed");
        p.sendSystemMessage(Component.literal("WORLDBREAKER_CHALLENGE_OK nativeTarget=true weakness=true absorption=40 resistance=4 damage=none terrain=intact"));
        mob.discard();p.removeEffect(MobEffects.DAMAGE_RESISTANCE);p.removeEffect(MobEffects.ABSORPTION);data.putBoolean("titanVerified",true);p.gameMode.changeGameModeForPlayer(GameType.CREATIVE);return true;
    }
}
