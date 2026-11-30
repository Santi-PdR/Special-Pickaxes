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
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;

/** Actual X-key -> network -> server quake, with native mobs; no direct skill invocation. */
final class FaultsongClientValidation {
    private FaultsongClientValidation(){}
    static boolean tick(ServerPlayer p){
        var data=p.getPersistentData();var level=p.serverLevel();long now=ArtifactState.now(p);
        if(data.getBoolean("quakeClientVerified"))return true;
        if(!data.contains("quakeClientStart")){
            WorkQueue.cancel(p);DomainFields.stop(p);IcarianFlight.forget(p);
            for(var at:BlockPos.betweenClosed(new BlockPos(7,99,10),new BlockPos(17,105,20)))
                level.setBlock(at,(at.getY()==99?Blocks.BEDROCK:Blocks.AIR).defaultBlockState(),2);
            level.setBlock(new BlockPos(12,101,10),Blocks.TERRACOTTA.defaultBlockState(),2);
            p.connection.teleport(12.5,100,14.5,180,0);p.setDeltaMovement(net.minecraft.world.phys.Vec3.ZERO);
            p.gameMode.changeGameModeForPlayer(GameType.SURVIVAL);
            p.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(SpecialPickaxes.PICKS.get(ArtifactKind.CHOIR).get()));
            ArtifactState.of(p,ArtifactKind.CHOIR).remove("alternateReady");ArtifactState.of(p,ArtifactKind.CHOIR).remove("inputTick");
            var zombie=EntityType.ZOMBIE.create(level);zombie.setNoAi(true);zombie.setPersistenceRequired();
            zombie.getAttribute(Attributes.MAX_HEALTH).setBaseValue(100);zombie.setHealth(100);
            zombie.setItemSlot(EquipmentSlot.HEAD,new ItemStack(Items.NETHERITE_HELMET));// Both actors are in the real north-facing camera frustum, not off-screen east/west.
            zombie.setPos(14.5,100,11.5);
            var cow=EntityType.COW.create(level);cow.setNoAi(true);cow.setPos(10.5,100,11.5);
            if(!level.addFreshEntity(zombie)||!level.addFreshEntity(cow))throw new IllegalStateException("Quake client native entities did not join");
            data.putUUID("quakeClientZombie",zombie.getUUID());data.putUUID("quakeClientCow",cow.getUUID());
            data.putFloat("quakeClientCowHealth",cow.getHealth());data.putLong("quakeClientStart",now);return false;
        }
        if(now-data.getLong("quakeClientStart")>240)throw new IllegalStateException("Real quake keyboard/network activation timed out");
        if(now-data.getLong("quakeClientStart")<30)return false;
        if(!data.getBoolean("quakeClientReady")){
            data.putBoolean("quakeClientReady",true);p.sendSystemMessage(Component.literal("FAULTSONG_QUAKE_READY"));return false;
        }
        if(ArtifactState.of(p,ArtifactKind.CHOIR).getLong("alternateReady")<=0)return false;
        var zombie=level.getEntity(data.getUUID("quakeClientZombie"));var cow=level.getEntity(data.getUUID("quakeClientCow"));
        if(!(zombie instanceof net.minecraft.world.entity.LivingEntity victim)||!(cow instanceof net.minecraft.world.entity.LivingEntity animal))
            throw new IllegalStateException("Quake client entities missing before observation");
        if(!data.contains("quakeClientObserved")){
            if(victim.getHealth()>=100||!victim.hasEffect(MobEffects.MOVEMENT_SLOWDOWN)
                    ||victim.getDeltaMovement().y<=0&&victim.getY()<=100.05)
                throw new IllegalStateException("Real X-key quake did not damage, slow and launch hostile: health="+victim.getHealth()+" motion="+victim.getDeltaMovement()+" y="+victim.getY());
            if(animal.getHealth()!=data.getFloat("quakeClientCowHealth")||animal.hasEffect(MobEffects.MOVEMENT_SLOWDOWN)
                    ||WorkQueue.busy(p)||!level.getBlockState(new BlockPos(12,101,10)).is(Blocks.TERRACOTTA))
                throw new IllegalStateException("Real quake harmed animal or mined sentinel terrain");
            data.putLong("quakeClientObserved",now);
            p.sendSystemMessage(Component.literal("FAULTSONG_QUAKE_OK health="+victim.getHealth()+" y="+victim.getY()+" slow=true terrain=intact animal=intact"));return false;
        }
        if(now-data.getLong("quakeClientObserved")<20)return false;
        zombie.discard();cow.discard();data.putBoolean("quakeClientVerified",true);
        p.gameMode.changeGameModeForPlayer(GameType.CREATIVE);return true;
    }
}
