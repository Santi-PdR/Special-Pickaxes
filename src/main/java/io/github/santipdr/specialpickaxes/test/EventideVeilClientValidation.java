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
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.*;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;

/** Real X-key cloak, native Mob target changes and effect-removal recovery. */
final class EventideVeilClientValidation {
    private EventideVeilClientValidation(){}
    static boolean tick(ServerPlayer p){
        var data=p.getPersistentData();long now=ArtifactState.now(p);var level=p.serverLevel();
        if(data.getBoolean("veilClientVerified"))return true;
        if(!data.contains("veilClientStart")){
            WorkQueue.cancel(p);p.removeEffect(MobEffects.INVISIBILITY);
            for(var at:BlockPos.betweenClosed(new BlockPos(78,139,12),new BlockPos(86,143,18)))
                level.setBlock(at,(at.getY()==139?Blocks.BEDROCK:Blocks.AIR).defaultBlockState(),2);
            level.setBlock(new BlockPos(82,140,12),Blocks.TERRACOTTA.defaultBlockState(),2);
            p.connection.teleport(80.5,140,14.5,-90,0);p.setDeltaMovement(net.minecraft.world.phys.Vec3.ZERO);p.gameMode.changeGameModeForPlayer(GameType.SURVIVAL);
            p.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(SpecialPickaxes.PICKS.get(ArtifactKind.EVENTIDE).get()));
            ArtifactState.of(p,ArtifactKind.EVENTIDE).remove("alternateReady");ArtifactState.of(p,ArtifactKind.EVENTIDE).remove("inputTick");
            var mob=EntityType.ZOMBIE.create(level);mob.setPersistenceRequired();mob.setItemSlot(EquipmentSlot.HEAD,new ItemStack(Items.NETHERITE_HELMET));
            // Keep the fixture out of melee range while retaining native AI and target-event behavior.
            mob.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0);mob.setPos(84.5,140,14.5);
            if(!level.addFreshEntity(mob))throw new IllegalStateException("Veil native pursuer failed to join");mob.setTarget(p);
            if(mob.getTarget()!=p)throw new IllegalStateException("Veil fixture must start with real pursuit");
            var drop=new ItemEntity(level,80.5,140.5,17.5,new ItemStack(Items.DIAMOND));drop.setNoGravity(true);drop.setDeltaMovement(net.minecraft.world.phys.Vec3.ZERO);level.addFreshEntity(drop);
            data.putUUID("veilClientMob",mob.getUUID());data.putUUID("veilClientDrop",drop.getUUID());data.putLong("veilClientStart",now);return false;
        }
        if(now-data.getLong("veilClientStart")>240)throw new IllegalStateException("Real Eventide cloak input or native AI observation timed out");
        if(now-data.getLong("veilClientStart")<20)return false;
        if(!data.getBoolean("veilClientReady")){
            data.putBoolean("veilClientReady",true);p.sendSystemMessage(Component.literal("EVENTIDE_VEIL_READY"));return false;
        }
        if(ArtifactState.of(p,ArtifactKind.EVENTIDE).getLong("alternateReady")<=0)return false;
        var entity=level.getEntity(data.getUUID("veilClientMob"));var drop=level.getEntity(data.getUUID("veilClientDrop"));
        if(!(entity instanceof net.minecraft.world.entity.Mob mob)||!(drop instanceof ItemEntity item))throw new IllegalStateException("Veil fixture entities missing");
        if(!EventideVeil.active(p)||mob.getTarget()!=null||mob.isNoAi()||mob.getHealth()!=mob.getMaxHealth()
                ||WorkQueue.busy(p)||DomainFields.active(p)||item.position().distanceToSqr(new net.minecraft.world.phys.Vec3(80.5,140.5,17.5))>.0001
                ||!level.getBlockState(new BlockPos(82,140,12)).is(Blocks.TERRACOTTA))
            throw new IllegalStateException("Real cloak failed: active="+EventideVeil.active(p)+" target="+mob.getTarget()+" noAI="+mob.isNoAi()+" health="+mob.getHealth()+" work="+WorkQueue.busy(p)+" domain="+DomainFields.active(p)+" drop="+item.position()+" terrain="+level.getBlockState(new BlockPos(82,140,12)));
        mob.setTarget(p);if(mob.getTarget()!=null)throw new IllegalStateException("Native Mob.setTarget reacquired cloaked player");
        int attempts=data.getInt("veilClientAttempts")+1;data.putInt("veilClientAttempts",attempts);
        if(attempts<40)return false;
        p.removeEffect(MobEffects.INVISIBILITY);mob.setTarget(p);
        if(EventideVeil.active(p)||mob.getTarget()!=p)throw new IllegalStateException("Cloak immunity incorrectly survives invisibility removal");
        p.sendSystemMessage(Component.literal("EVENTIDE_VEIL_OK nativeTargetAttempts="+attempts+" removalAllowsTarget=true damage=none terrain=intact drops=unmoved"));
        mob.discard();item.discard();data.putBoolean("veilClientVerified",true);p.gameMode.changeGameModeForPlayer(GameType.CREATIVE);return true;
    }
}
