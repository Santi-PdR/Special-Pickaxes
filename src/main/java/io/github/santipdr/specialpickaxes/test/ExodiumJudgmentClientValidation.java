package io.github.santipdr.specialpickaxes.test;

import io.github.santipdr.specialpickaxes.SpecialPickaxes;
import io.github.santipdr.specialpickaxes.artifact.*;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;

/** Physical X key through the network, followed by a native delayed combat hit. */
final class ExodiumJudgmentClientValidation {
    private ExodiumJudgmentClientValidation(){}
    static boolean tick(ServerPlayer p){
        var data=p.getPersistentData();long now=ArtifactState.now(p);var level=p.serverLevel();
        if(data.getBoolean("judgmentVerified"))return true;
        if(!data.contains("judgmentStart")){
            WorkQueue.cancel(p);
            for(var at:BlockPos.betweenClosed(new BlockPos(98,139,12),new BlockPos(109,144,18)))
                level.setBlock(at,(at.getY()==139?Blocks.BEDROCK:Blocks.AIR).defaultBlockState(),2);
            level.setBlock(new BlockPos(103,140,12),Blocks.TERRACOTTA.defaultBlockState(),2);
            p.connection.teleport(100.5,140,14.5,-90,0);p.setDeltaMovement(net.minecraft.world.phys.Vec3.ZERO);p.gameMode.changeGameModeForPlayer(GameType.SURVIVAL);
            p.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(SpecialPickaxes.PICKS.get(ArtifactKind.EXODIUM).get()));
            ArtifactState.of(p,ArtifactKind.EXODIUM).remove("alternateReady");ArtifactState.of(p,ArtifactKind.EXODIUM).remove("inputTick");
            var mob=EntityType.ZOMBIE.create(level);mob.setItemSlot(net.minecraft.world.entity.EquipmentSlot.HEAD,new ItemStack(net.minecraft.world.item.Items.NETHERITE_HELMET));mob.setNoAi(true);mob.setNoGravity(true);mob.setPersistenceRequired();mob.setPos(106.5,140,14.5);
            mob.getAttribute(Attributes.MAX_HEALTH).setBaseValue(200);mob.setHealth(200);
            if(!level.addFreshEntity(mob))throw new IllegalStateException("Judgment fixture failed to join");
            data.putUUID("judgmentMob",mob.getUUID());data.putLong("judgmentStart",now);return false;
        }
        if(now-data.getLong("judgmentStart")>240)throw new IllegalStateException("Real stellar judgment input timed out");
        if(now-data.getLong("judgmentStart")<20)return false;
        if(!data.getBoolean("judgmentReady")){data.putBoolean("judgmentReady",true);p.sendSystemMessage(Component.literal("EXODIUM_JUDGMENT_READY"));return false;}
        if(ArtifactState.of(p,ArtifactKind.EXODIUM).getLong("alternateReady")<=0)return false;
        var entity=level.getEntity(data.getUUID("judgmentMob"));
        if(!(entity instanceof net.minecraft.world.entity.Mob mob))throw new IllegalStateException("Judgment mob missing");
        if(ExodiumJudgment.active(p)){data.putBoolean("judgmentWindupSeen",true);return false;}
        if(!data.getBoolean("judgmentWindupSeen")||mob.getHealth()>=200||mob.getHealth()<136||WorkQueue.busy(p)||!level.getBlockState(new BlockPos(103,140,12)).is(Blocks.TERRACOTTA))
            throw new IllegalStateException("Judgment failed delayed native damage/no terrain contract: "+mob.getHealth());
        p.sendSystemMessage(Component.literal("EXODIUM_JUDGMENT_OK windupObserved=true nativeHealth="+mob.getHealth()+" terrain=intact"));
        mob.discard();data.putBoolean("judgmentVerified",true);p.gameMode.changeGameModeForPlayer(GameType.CREATIVE);return true;
    }
}
