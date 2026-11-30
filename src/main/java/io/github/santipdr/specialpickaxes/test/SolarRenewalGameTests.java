package io.github.santipdr.specialpickaxes.test;

import io.github.santipdr.specialpickaxes.artifact.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.world.effect.*;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.gametest.*;

@GameTestHolder("specialpickaxes")
@PrefixGameTestTemplate(false)
public final class SolarRenewalGameTests {
    private static net.minecraft.server.level.ServerPlayer named(GameTestHelper h,String name){
        var p=new net.minecraftforge.common.util.FakePlayer(h.getLevel(),new com.mojang.authlib.GameProfile(java.util.UUID.randomUUID(),name));
        p.connection=new net.minecraft.server.network.ServerGamePacketListenerImpl(h.getLevel().getServer(),new net.minecraft.network.Connection(net.minecraft.network.protocol.PacketFlow.SERVERBOUND),p);return p;
    }
    @GameTest(template="empty",batch="solar_renewal_heal_veto")
    public static void nativeHealEventMayVetoRestorationWithoutDirectHealthAssignment(GameTestHelper h){
        var p=SeismicReworkGameTests.player(h,ArtifactKind.PALIMPSEST);p.setHealth(3);int[] calls={0};
        java.util.function.Consumer<net.minecraftforge.event.entity.living.LivingHealEvent> deny=event->{if(event.getEntity()==p){calls[0]++;event.setCanceled(true);}};
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.addListener(net.minecraftforge.eventbus.api.EventPriority.HIGHEST,false,net.minecraftforge.event.entity.living.LivingHealEvent.class,deny);
        try{h.assertTrue(ArtifactSkills.use(p,p.getMainHandItem(),ArtifactKind.PALIMPSEST)&&calls[0]==1&&p.getHealth()==3,"native modded heal veto respected, no setHealth bypass");}
        finally{net.minecraftforge.common.MinecraftForge.EVENT_BUS.unregister(deny);MiningObservations.forget(p);}
        h.succeed();
    }
    @GameTest(template="empty",batch="solar_renewal_team")
    public static void renewalSupportsTeammateButNeverUnrelatedPlayer(GameTestHelper h){
        var p=SeismicReworkGameTests.player(h,ArtifactKind.PALIMPSEST);var ally=named(h,"SolarAlly");var stranger=named(h,"SolarStranger");
        ally.setPos(p.position().add(2,0,0));stranger.setPos(p.position().add(-2,0,0));ally.setHealth(3);stranger.setHealth(3);
        var scoreboard=h.getLevel().getScoreboard();var team=scoreboard.addPlayerTeam("solar"+java.util.UUID.randomUUID().toString().substring(0,8));
        scoreboard.addPlayerToTeam(p.getScoreboardName(),team);scoreboard.addPlayerToTeam(ally.getScoreboardName(),team);
        try{
            h.assertTrue(h.getLevel().addFreshEntity(ally)&&h.getLevel().addFreshEntity(stranger),"native player candidates join entity index");
            h.assertTrue(ArtifactSkills.use(p,p.getMainHandItem(),ArtifactKind.PALIMPSEST),"team rescue executes");
            h.assertTrue(ally.getHealth()==ally.getMaxHealth()&&ally.hasEffect(MobEffects.ABSORPTION),"allied player healed and protected");
            h.assertTrue(stranger.getHealth()==3&&!stranger.hasEffect(MobEffects.ABSORPTION),"unrelated player receives no effect");
        }finally{scoreboard.removePlayerTeam(team);ally.discard();stranger.discard();MiningObservations.forget(p);}
        h.succeed();
    }
    @GameTest(template="empty",batch="solar_renewal_rescue")
    public static void heldRenewalHealsCleansesAndProtectsWithoutExcavation(GameTestHelper h){
        var p=SeismicReworkGameTests.player(h,ArtifactKind.PALIMPSEST);var at=SeismicReworkGameTests.target(h,p);
        p.setHealth(3);p.setSecondsOnFire(12);p.addEffect(new MobEffectInstance(MobEffects.POISON,300,1));p.addEffect(new MobEffectInstance(MobEffects.WITHER,300,0));
        h.assertTrue(ArtifactSkills.use(p,p.getMainHandItem(),ArtifactKind.PALIMPSEST),"real secondary restores without selection or queued mining");
        h.assertTrue(p.getHealth()==p.getMaxHealth()&&!p.isOnFire()&&!p.hasEffect(MobEffects.POISON)&&!p.hasEffect(MobEffects.WITHER),"native full heal and explicit ailments cleansed");
        h.assertTrue(p.getEffect(MobEffects.ABSORPTION).getAmplifier()==3&&p.getEffect(MobEffects.ABSORPTION).getDuration()==600&&p.hasEffect(MobEffects.REGENERATION)&&p.hasEffect(MobEffects.FIRE_RESISTANCE),"rescue leaves strong temporary protection");
        h.assertTrue(!WorkQueue.busy(p)&&h.getLevel().getBlockState(at).is(Blocks.STONE),"no mining job or terrain mutation");
        h.assertTrue(!ArtifactSkills.use(p,p.getMainHandItem(),ArtifactKind.PALIMPSEST),"ordinary cooldown blocks immediate replay");
        MiningObservations.forget(p);h.succeed();
    }
    @GameTest(template="empty",batch="solar_renewal_claim")
    public static void originClaimCanDenyRenewalWithoutSpendingCooldown(GameTestHelper h){
        var p=SeismicReworkGameTests.player(h,ArtifactKind.PALIMPSEST);p.setHealth(3);
        java.util.function.Consumer<io.github.santipdr.specialpickaxes.ability.AbilityUseEvent> deny=event->{if(event.player==p)event.setCanceled(true);};
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.addListener(net.minecraftforge.eventbus.api.EventPriority.HIGHEST,false,io.github.santipdr.specialpickaxes.ability.AbilityUseEvent.class,deny);
        try{h.assertTrue(!ArtifactSkills.use(p,p.getMainHandItem(),ArtifactKind.PALIMPSEST)&&p.getHealth()==3&&!p.hasEffect(MobEffects.ABSORPTION)&&!ArtifactState.of(p,ArtifactKind.PALIMPSEST).contains("alternateReady"),"denied rescue has no heal, buff or spent cooldown");}
        finally{net.minecraftforge.common.MinecraftForge.EVENT_BUS.unregister(deny);MiningObservations.forget(p);}
        h.succeed();
    }
    @GameTest(template="empty",batch="solar_partial_heal_callback")
    public static void healCallbackMovingCasterCannotGrantFreeRepeat(GameTestHelper h){
        var p=SeismicReworkGameTests.player(h,ArtifactKind.PALIMPSEST);var tool=p.getMainHandItem();var origin=p.position();p.setHealth(3);int[] calls={0};
        java.util.function.Consumer<net.minecraftforge.event.entity.living.LivingHealEvent> move=e->{if(e.getEntity()==p){calls[0]++;h.assertTrue(!SolarRenewal.start(p,tool),"recursive native heal cannot reenter renewal");p.setPos(p.position().add(1,0,0));}};
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.addListener(net.minecraftforge.eventbus.api.EventPriority.HIGHEST,false,net.minecraftforge.event.entity.living.LivingHealEvent.class,move);
        try{
            h.assertTrue(ArtifactSkills.use(p,tool,ArtifactKind.PALIMPSEST)&&calls[0]==1&&p.getHealth()==p.getMaxHealth(),"native heal granted before callback interruption remains paid");
            h.assertTrue(!p.hasEffect(MobEffects.ABSORPTION)&&!p.hasEffect(MobEffects.REGENERATION)&&!p.hasEffect(MobEffects.FIRE_RESISTANCE),"invalidated context gets no later protection");
            p.setPos(origin);p.setHealth(3);
            h.assertTrue(!ArtifactSkills.use(p,tool,ArtifactKind.PALIMPSEST)&&calls[0]==1&&p.getHealth()==3,"restoring position cannot repeat partial restoration before cooldown");
        }finally{net.minecraftforge.common.MinecraftForge.EVENT_BUS.unregister(move);MiningObservations.forget(p);}h.succeed();
    }
    @GameTest(template="empty",batch="solar_partial_source_callback")
    public static void healCallbackDisarmingCasterCannotGrantFreeRepeat(GameTestHelper h){
        var p=SeismicReworkGameTests.player(h,ArtifactKind.PALIMPSEST);var tool=p.getMainHandItem();p.setHealth(3);
        java.util.function.Consumer<net.minecraftforge.event.entity.living.LivingHealEvent> disarm=e->{if(e.getEntity()==p)p.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND,net.minecraft.world.item.ItemStack.EMPTY);};
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.addListener(net.minecraftforge.eventbus.api.EventPriority.HIGHEST,false,net.minecraftforge.event.entity.living.LivingHealEvent.class,disarm);
        try{
            h.assertTrue(ArtifactSkills.use(p,tool,ArtifactKind.PALIMPSEST)&&p.getHealth()==p.getMaxHealth()&&!p.hasEffect(MobEffects.ABSORPTION),"disarmed partial native heal is paid, later buffs stopped");
            p.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND,tool);p.setHealth(3);
            h.assertTrue(!ArtifactSkills.use(p,tool,ArtifactKind.PALIMPSEST)&&p.getHealth()==3,"re-equipping original stack cannot replay granted heal");
        }finally{net.minecraftforge.common.MinecraftForge.EVENT_BUS.unregister(disarm);MiningObservations.forget(p);}h.succeed();
    }
}
