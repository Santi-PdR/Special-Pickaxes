package io.github.santipdr.specialpickaxes.test;

import io.github.santipdr.specialpickaxes.artifact.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.effect.*;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.gametest.*;

@GameTestHolder("specialpickaxes")
@PrefixGameTestTemplate(false)
public final class EventideVeilGameTests {
    @GameTest(template="empty",batch="eventide_veil_claim")
    public static void initialDisengagementDoesNotForceClearDeniedMob(GameTestHelper h){
        var p=SeismicReworkGameTests.player(h,ArtifactKind.EVENTIDE);var mob=EntityType.ZOMBIE.create(h.getLevel());mob.setPos(p.position().add(3,0,0));h.getLevel().addFreshEntity(mob);mob.setTarget(p);int[] calls={0};
        java.util.function.Consumer<io.github.santipdr.specialpickaxes.ability.AbilityUseEvent> deny=event->{if(event.player==p&&event.target.equals(mob.blockPosition())){calls[0]++;event.setCanceled(true);}};
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.addListener(net.minecraftforge.eventbus.api.EventPriority.HIGHEST,false,io.github.santipdr.specialpickaxes.ability.AbilityUseEvent.class,deny);
        try{h.assertTrue(EventideVeil.start(p,p.getMainHandItem())&&calls[0]==1&&mob.getTarget()==p&&EventideVeil.active(p),"self cloak may activate but denied mob's existing pursuit is not force-cleared");}
        finally{net.minecraftforge.common.MinecraftForge.EVENT_BUS.unregister(deny);mob.discard();MiningObservations.forget(p);}h.succeed();
    }
    @GameTest(template="empty",batch="eventide_veil_native_ai")
    public static void actualSecondaryDisengagesAndNativeTargetHookPreventsReacquisitionUntilExpiry(GameTestHelper h){
        var p=SeismicReworkGameTests.player(h,ArtifactKind.EVENTIDE);var at=SeismicReworkGameTests.target(h,p);
        var mob=EntityType.ZOMBIE.create(h.getLevel());mob.setPos(p.position().add(3,0,0));h.getLevel().addFreshEntity(mob);mob.setTarget(p);float health=mob.getHealth();
        try{
            h.assertTrue(mob.getTarget()==p,"native target starts on caster");
            h.assertTrue(ArtifactSkills.use(p,p.getMainHandItem(),ArtifactKind.EVENTIDE)&&EventideVeil.active(p)&&mob.getTarget()==null,"real secondary cloaks and breaks existing pursuit");
            mob.setTarget(p);h.assertTrue(mob.getTarget()==null,"native Forge target event, not a synthetic event object, prevents reacquisition");
            h.assertTrue(p.hasEffect(MobEffects.NIGHT_VISION)&&mob.getHealth()==health&&!WorkQueue.busy(p)&&!DomainFields.active(p)&&h.getLevel().getBlockState(at).is(Blocks.STONE),"no damage, domain or excavation");
            var hit=new net.minecraftforge.event.entity.living.LivingAttackEvent(p,p.damageSources().generic(),2);
            h.assertTrue(!net.minecraftforge.common.MinecraftForge.EVENT_BUS.post(hit),"veil never cancels native incoming attack event or grants invulnerability");
            p.removeEffect(MobEffects.INVISIBILITY);mob.setTarget(p);h.assertTrue(!EventideVeil.active(p)&&mob.getTarget()==p,"no AI immunity after invisibility removed");
            p.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY,1200));var state=ArtifactState.of(p,ArtifactKind.EVENTIDE);
            for(long deadline:new long[]{ArtifactState.now(p),Long.MAX_VALUE}){state.putLong("veilUntil",deadline);mob.setTarget(p);h.assertTrue(!EventideVeil.active(p)&&mob.getTarget()==p,"expired or corrupt deadline never protects indefinitely");}
        }finally{mob.discard();MiningObservations.forget(p);}h.succeed();
    }
    @GameTest(template="empty",batch="eventide_veil_dense")
    public static void initialDisengagementCapsAtThirtyTwoWithoutFreezingOrDamagingMobs(GameTestHelper h){
        var p=SeismicReworkGameTests.player(h,ArtifactKind.EVENTIDE);var mobs=new java.util.ArrayList<net.minecraft.world.entity.monster.Zombie>();
        try{
            for(int i=0;i<40;i++){var mob=EntityType.ZOMBIE.create(h.getLevel());mob.setPos(p.position().add(3+(i%4)*.2,0,(i/4)*.2));h.getLevel().addFreshEntity(mob);mob.setTarget(p);mobs.add(mob);}
            h.assertTrue(EventideVeil.start(p,p.getMainHandItem()),"dense pursuit cloak starts");
            long disengaged=mobs.stream().filter(mob->mob.getTarget()==null).count();
            h.assertTrue(disengaged==32&&mobs.stream().allMatch(mob->mob.getHealth()==mob.getMaxHealth()&&!mob.isNoAi()),"initial32 cap, native AI not disabled or damaged, actual="+disengaged);
        }finally{mobs.forEach(net.minecraft.world.entity.Entity::discard);MiningObservations.forget(p);}h.succeed();
    }
    @GameTest(template="empty",batch="eventide_veil_callback")
    public static void originPermissionCannotReenterOrRelocateAndGrantStaleVeil(GameTestHelper h){
        var p=SeismicReworkGameTests.player(h,ArtifactKind.EVENTIDE);int[] calls={0};
        java.util.function.Consumer<io.github.santipdr.specialpickaxes.ability.AbilityUseEvent> move=event->{if(event.player==p){calls[0]++;h.assertTrue(!EventideVeil.start(p,p.getMainHandItem()),"recursive cloak rejected");p.setPos(p.position().add(1,0,0));}};
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.addListener(net.minecraftforge.eventbus.api.EventPriority.NORMAL,false,io.github.santipdr.specialpickaxes.ability.AbilityUseEvent.class,move);
        try{h.assertTrue(!ArtifactSkills.use(p,p.getMainHandItem(),ArtifactKind.EVENTIDE)&&calls[0]==1&&!EventideVeil.active(p)&&!p.hasEffect(MobEffects.INVISIBILITY)&&!ArtifactState.of(p,ArtifactKind.EVENTIDE).contains("alternateReady"),"moved origin has no cloak or charge");}
        finally{net.minecraftforge.common.MinecraftForge.EVENT_BUS.unregister(move);MiningObservations.forget(p);}h.succeed();
    }
    @GameTest(template="empty",batch="eventide_veil_native_effect")
    public static void copyPreservesExistingStrongerInvisibilityAndDoesNotInterceptOtherPlayersTargets(GameTestHelper h){
        var p=SeismicReworkGameTests.player(h,ArtifactKind.WORLDBREAKER);p.getMainHandItem().getOrCreateTag().putString("copiedSkill",ArtifactKind.EVENTIDE.id);p.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY,1200));
        var other=new net.minecraftforge.common.util.FakePlayer(h.getLevel(),new com.mojang.authlib.GameProfile(java.util.UUID.randomUUID(),"OtherTarget"));var mob=EntityType.ZOMBIE.create(h.getLevel());mob.setPos(p.position().add(3,0,0));h.getLevel().addFreshEntity(mob);
        try{
            h.assertTrue(ArtifactSkills.use(p,p.getMainHandItem(),ArtifactKind.WORLDBREAKER)&&EventideVeil.active(p)&&p.getEffect(MobEffects.INVISIBILITY).getDuration()>=1200,"copy grants bounded cloak without shortening external invisibility");
            mob.setTarget(other);h.assertTrue(mob.getTarget()==other,"other player's target remains allowed");mob.setTarget(p);h.assertTrue(mob.getTarget()==other,"failed reacquisition preserves old target of another player");
        }finally{mob.discard();MiningObservations.forget(p);}h.succeed();
    }
}
