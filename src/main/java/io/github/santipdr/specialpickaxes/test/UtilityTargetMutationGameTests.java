package io.github.santipdr.specialpickaxes.test;

import io.github.santipdr.specialpickaxes.artifact.*;
import io.github.santipdr.specialpickaxes.ability.AbilityUseEvent;
import net.minecraft.gametest.framework.*;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.effect.*;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.living.*;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.gametest.*;
import java.util.function.Consumer;

@GameTestHolder("specialpickaxes")
@PrefixGameTestTemplate(false)
public final class UtilityTargetMutationGameTests {
    @GameTest(template="empty",batch="utility_quake_target_mutation")
    public static void movedQuakeTargetCannotCarryPermissionOrLaterEffects(GameTestHelper h){
        int checked=0;
        for(boolean copy:new boolean[]{false,true})for(int stage=0;stage<3;stage++){
            var kind=copy?ArtifactKind.WORLDBREAKER:ArtifactKind.CHOIR;
            var p=SeismicReworkGameTests.player(h,kind);var tool=p.getMainHandItem();
            if(copy)tool.getOrCreateTag().putString("copiedSkill",ArtifactKind.CHOIR.id);
            var mob=EntityType.ZOMBIE.create(h.getLevel());mob.setNoAi(true);mob.setPos(p.position().add(3,0,0));
            mob.getAttribute(Attributes.MAX_HEALTH).setBaseValue(100);mob.setHealth(100);
            // Isolate the authored push from native hurt knockback, which remains Forge-owned.
            mob.getAttribute(Attributes.KNOCKBACK_RESISTANCE).setBaseValue(1);mob.setDeltaMovement(Vec3.ZERO);
            h.assertTrue(h.getLevel().addFreshEntity(mob),"indexed native hostile");
            var origin=mob.position();var block=mob.blockPosition();int selected=stage;int[] calls={0};
            Runnable move=()->{calls[0]++;mob.setPos(origin.add(1,0,0));};
            Consumer<AbilityUseEvent> claim=e->{if(selected==0&&e.player==p&&e.target.equals(block))move.run();};
            Consumer<LivingHurtEvent> hurt=e->{if(selected==1&&e.getEntity()==mob)move.run();};
            Consumer<MobEffectEvent.Added> slow=e->{if(selected==2&&e.getEntity()==mob&&e.getEffectInstance().getEffect()==MobEffects.MOVEMENT_SLOWDOWN)move.run();};
            MinecraftForge.EVENT_BUS.addListener(EventPriority.HIGHEST,false,AbilityUseEvent.class,claim);
            MinecraftForge.EVENT_BUS.addListener(EventPriority.HIGHEST,false,LivingHurtEvent.class,hurt);
            MinecraftForge.EVENT_BUS.addListener(EventPriority.HIGHEST,false,MobEffectEvent.Added.class,slow);
            try{
                h.assertTrue(ArtifactSkills.use(p,tool,kind)&&calls[0]==1,"one callback mutation, stage="+stage+" copy="+copy);
                h.assertTrue(stage==0?mob.getHealth()==100:mob.getHealth()<100,"only already committed damage survives");
                h.assertTrue(mob.hasEffect(MobEffects.MOVEMENT_SLOWDOWN)==(stage==2),"no later slow after target moved");
                h.assertTrue(mob.getDeltaMovement().equals(Vec3.ZERO),"no stale launch at unauthorized new position");
                mob.setPos(origin);float health=mob.getHealth();
                h.assertTrue(!ArtifactSkills.use(p,tool,kind)&&mob.getHealth()==health&&calls[0]==1,"no free cooldown retry after interruption");
                checked++;
            }finally{
                MinecraftForge.EVENT_BUS.unregister(claim);MinecraftForge.EVENT_BUS.unregister(hurt);MinecraftForge.EVENT_BUS.unregister(slow);
                mob.discard();MiningObservations.forget(p);
            }
        }
        h.assertTrue(checked==6,"native and copied, all three callback stages");h.succeed();
    }

    @GameTest(template="empty",batch="utility_solar_target_mutation")
    public static void movedSolarAllyCannotCarryPermissionOrLaterEffects(GameTestHelper h){
        int checked=0;
        for(boolean copy:new boolean[]{false,true})for(int stage=0;stage<3;stage++){
            var kind=copy?ArtifactKind.WORLDBREAKER:ArtifactKind.PALIMPSEST;
            var p=SeismicReworkGameTests.player(h,kind);var tool=p.getMainHandItem();
            if(copy)tool.getOrCreateTag().putString("copiedSkill",ArtifactKind.PALIMPSEST.id);
            var ally=new net.minecraftforge.common.util.FakePlayer(h.getLevel(),new com.mojang.authlib.GameProfile(java.util.UUID.randomUUID(),"MovedSolarAlly"));
            ally.connection=new net.minecraft.server.network.ServerGamePacketListenerImpl(h.getLevel().getServer(),new net.minecraft.network.Connection(net.minecraft.network.protocol.PacketFlow.SERVERBOUND),ally);
            ally.setPos(p.position().add(3,0,0));ally.setHealth(3);ally.setSecondsOnFire(10);ally.addEffect(new MobEffectInstance(MobEffects.POISON,300));
            var scoreboard=h.getLevel().getScoreboard();var team=scoreboard.addPlayerTeam("move"+java.util.UUID.randomUUID().toString().substring(0,8));
            scoreboard.addPlayerToTeam(p.getScoreboardName(),team);scoreboard.addPlayerToTeam(ally.getScoreboardName(),team);
            h.assertTrue(h.getLevel().addFreshEntity(ally),"indexed native teammate");
            var origin=ally.position();var block=ally.blockPosition();int selected=stage;int[] calls={0};
            Runnable move=()->{calls[0]++;ally.setPos(origin.add(1,0,0));};
            Consumer<AbilityUseEvent> claim=e->{if(selected==0&&e.player==p&&e.target.equals(block))move.run();};
            Consumer<LivingHealEvent> heal=e->{if(selected==1&&e.getEntity()==ally)move.run();};
            Consumer<MobEffectEvent.Added> protect=e->{if(selected==2&&e.getEntity()==ally&&e.getEffectInstance().getEffect()==MobEffects.ABSORPTION)move.run();};
            MinecraftForge.EVENT_BUS.addListener(EventPriority.HIGHEST,false,AbilityUseEvent.class,claim);
            MinecraftForge.EVENT_BUS.addListener(EventPriority.HIGHEST,false,LivingHealEvent.class,heal);
            MinecraftForge.EVENT_BUS.addListener(EventPriority.HIGHEST,false,MobEffectEvent.Added.class,protect);
            try{
                h.assertTrue(ArtifactSkills.use(p,tool,kind)&&calls[0]==1,"one teammate mutation, stage="+stage+" copy="+copy);
                h.assertTrue(stage==0?ally.getHealth()==3:ally.getHealth()==ally.getMaxHealth(),"only already committed healing survives");
                h.assertTrue(ally.hasEffect(MobEffects.POISON)==(stage<2)&&ally.isOnFire()==(stage<2),"no later cleanse after target moved");
                h.assertTrue(ally.hasEffect(MobEffects.ABSORPTION)==(stage==2)&&!ally.hasEffect(MobEffects.REGENERATION)&&!ally.hasEffect(MobEffects.FIRE_RESISTANCE),"no later protection at moved target");
                ally.setPos(origin);ally.setHealth(3);
                h.assertTrue(!ArtifactSkills.use(p,tool,kind)&&ally.getHealth()==3&&calls[0]==1,"partial rescue still consumes cooldown");
                checked++;
            }finally{
                MinecraftForge.EVENT_BUS.unregister(claim);MinecraftForge.EVENT_BUS.unregister(heal);MinecraftForge.EVENT_BUS.unregister(protect);
                scoreboard.removePlayerTeam(team);ally.discard();MiningObservations.forget(p);
            }
        }
        h.assertTrue(checked==6,"native and copied, all three callback stages");h.succeed();
    }
}
