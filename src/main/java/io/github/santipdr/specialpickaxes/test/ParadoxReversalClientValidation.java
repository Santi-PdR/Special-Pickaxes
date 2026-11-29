package io.github.santipdr.specialpickaxes.test;

import io.github.santipdr.specialpickaxes.SpecialPickaxes;
import io.github.santipdr.specialpickaxes.artifact.*;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;

/** Real incoming native arrows, reversed only by X-key -> network -> held skill. */
final class ParadoxReversalClientValidation {
    private ParadoxReversalClientValidation(){}
    static boolean tick(ServerPlayer p){
        var data=p.getPersistentData();var level=p.serverLevel();long now=ArtifactState.now(p);
        if(data.getBoolean("paradoxClientVerified"))return true;
        if(!data.contains("paradoxClientStart")){
            WorkQueue.cancel(p);
            for(var at:BlockPos.betweenClosed(new BlockPos(10,118,12),new BlockPos(20,122,16)))level.setBlock(at,Blocks.AIR.defaultBlockState(),2);
            level.setBlock(new BlockPos(12,117,14),Blocks.BEDROCK.defaultBlockState(),2);level.setBlock(new BlockPos(18,117,14),Blocks.BEDROCK.defaultBlockState(),2);
            level.setBlock(new BlockPos(12,119,12),Blocks.TERRACOTTA.defaultBlockState(),2);
            p.connection.teleport(12.5,118,14.5,-90,0);p.setDeltaMovement(net.minecraft.world.phys.Vec3.ZERO);p.gameMode.changeGameModeForPlayer(GameType.SURVIVAL);
            p.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(SpecialPickaxes.PICKS.get(ArtifactKind.CRUCIBLE).get()));
            ArtifactState.of(p,ArtifactKind.CRUCIBLE).remove("alternateReady");ArtifactState.of(p,ArtifactKind.CRUCIBLE).remove("inputTick");
            var shooter=EntityType.SKELETON.create(level);shooter.setNoAi(true);shooter.setPersistenceRequired();shooter.setItemSlot(EquipmentSlot.HEAD,new ItemStack(Items.NETHERITE_HELMET));shooter.setPos(18.5,118,14.5);
            if(!level.addFreshEntity(shooter))throw new IllegalStateException("Paradox client native shooter did not join");
            data.putUUID("paradoxClientShooter",shooter.getUUID());data.putFloat("paradoxClientShooterHealth",shooter.getHealth());data.putLong("paradoxClientStart",now);return false;
        }
        long age=now-data.getLong("paradoxClientStart");
        if(age>240)throw new IllegalStateException("Real Paradox keyboard reversal timed out");
        if(age<20)return false;
        var shooter=level.getEntity(data.getUUID("paradoxClientShooter"));
        if(shooter==null)throw new IllegalStateException("Paradox client shooter missing");
        if(!data.getBoolean("paradoxClientReady")){
            data.putBoolean("paradoxClientReady",true);p.sendSystemMessage(Component.literal("PARADOX_REVERSAL_READY"));
        }
        if(ArtifactState.of(p,ArtifactKind.CRUCIBLE).getLong("alternateReady")<=0){
            if(age%4==0){
                var arrow=new Arrow(level,(net.minecraft.world.entity.LivingEntity)shooter);arrow.setPos(shooter.getEyePosition());
                arrow.setDeltaMovement(p.getEyePosition().subtract(arrow.position()).normalize().scale(.7));arrow.setBaseDamage(1);
                arrow.getPersistentData().putBoolean("paradoxClientShot",true);level.addFreshEntity(arrow);
            }
            return false;
        }
        var shots=level.getEntitiesOfClass(Arrow.class,p.getBoundingBox().inflate(32),shot->shot.getPersistentData().getBoolean("paradoxClientShot"));
        long reversed=shots.stream().filter(shot->shot.getOwner()==p&&shot.getDeltaMovement().dot(shooter.getEyePosition().subtract(shot.position()))>0).count();
        if(reversed>0)data.putBoolean("paradoxClientReturnObserved",true);
        if(WorkQueue.busy(p)||DomainFields.active(p)||!level.getBlockState(new BlockPos(12,119,12)).is(Blocks.TERRACOTTA)
                ||p.getMainHandItem().getDestroySpeed(Blocks.STONE.defaultBlockState())<72)
            throw new IllegalStateException("Real X-key reversal failed native return/no-mining/no-speed-lock invariants: reversed="+reversed);
        // Do not certify setters alone: let ordinary projectile physics hit the original shooter.
        var victim=(net.minecraft.world.entity.LivingEntity)shooter;
        if(victim.getHealth()>=data.getFloat("paradoxClientShooterHealth")||victim.getLastHurtByMob()!=p)return false;
        p.sendSystemMessage(Component.literal("PARADOX_REVERSAL_OK returnObserved="+data.getBoolean("paradoxClientReturnObserved")+" nativeHit=true enemyHealth="+victim.getHealth()+" terrain=intact miningSpeed="+p.getMainHandItem().getDestroySpeed(Blocks.STONE.defaultBlockState())));
        shots.forEach(net.minecraft.world.entity.Entity::discard);shooter.discard();data.putBoolean("paradoxClientVerified",true);p.gameMode.changeGameModeForPlayer(GameType.CREATIVE);return true;
    }
}
