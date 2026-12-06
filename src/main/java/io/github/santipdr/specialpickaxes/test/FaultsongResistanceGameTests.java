package io.github.santipdr.specialpickaxes.test;

import io.github.santipdr.specialpickaxes.artifact.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.gametest.*;

@GameTestHolder("specialpickaxes")
@PrefixGameTestTemplate(false)
public final class FaultsongResistanceGameTests {
    private static void verify(GameTestHelper h,boolean changeInCallback){
        int cases=0;
        for(boolean copy:new boolean[]{false,true})for(double resistance:new double[]{0,.5,1}){
            var held=copy?ArtifactKind.WORLDBREAKER:ArtifactKind.CHOIR;var p=SeismicReworkGameTests.player(h,held);SeismicReworkGameTests.target(h,p);var tool=p.getMainHandItem();
            if(copy)tool.getOrCreateTag().putString("copiedSkill",ArtifactKind.CHOIR.id);
            var mob=EntityType.ZOMBIE.create(h.getLevel());mob.setNoAi(true);mob.setNoGravity(true);mob.setPos(p.position().add(3,0,0));
            mob.getAttribute(Attributes.MAX_HEALTH).setBaseValue(100);mob.setHealth(100);mob.setDeltaMovement(new Vec3(.2,.1,-.3));mob.getAttribute(Attributes.KNOCKBACK_RESISTANCE).setBaseValue(changeInCallback?0:resistance);
            h.assertTrue(h.getLevel().addFreshEntity(mob),"native indexed hostile");
            Vec3[] before={null};int[] callbacks={0};
            java.util.function.Consumer<net.minecraftforge.event.entity.living.MobEffectEvent.Added> capture=e->{
                if(e.getEntity()==mob&&e.getEffectInstance().getEffect()==MobEffects.MOVEMENT_SLOWDOWN){
                    before[0]=mob.getDeltaMovement();callbacks[0]++;
                    if(changeInCallback)mob.getAttribute(Attributes.KNOCKBACK_RESISTANCE).setBaseValue(resistance);
                }
            };
            net.minecraftforge.common.MinecraftForge.EVENT_BUS.addListener(net.minecraftforge.eventbus.api.EventPriority.HIGHEST,false,net.minecraftforge.event.entity.living.MobEffectEvent.Added.class,capture);
            try{
                h.assertTrue(ArtifactSkills.use(p,tool,held)&&callbacks[0]==1&&before[0]!=null,"actual quake commits damage and native slow before launch");
                var expected=before[0].add(.9*(1-resistance),.65*(1-resistance),0);
                h.assertTrue(mob.getDeltaMovement().distanceToSqr(expected)<1e-12,"extra quake impulse respects live native resistance: "+resistance+" copy="+copy+" actual="+mob.getDeltaMovement()+" expected="+expected);
                h.assertTrue(mob.getHealth()<100&&mob.hasEffect(MobEffects.MOVEMENT_SLOWDOWN)&&!WorkQueue.busy(p),"resistance alters extra motion, not damage/slow or terrain");
                h.assertTrue(!ArtifactSkills.use(p,tool,held)&&callbacks[0]==1,"cooldown still blocks repeated launch/damage");cases++;
            }finally{net.minecraftforge.common.MinecraftForge.EVENT_BUS.unregister(capture);mob.discard();MiningObservations.forget(p);}
        }
        h.assertTrue(cases==6,"native/copy × zero/half/full resistance");h.succeed();
    }
    @GameTest(template="empty",batch="quake_native_resistance")
    public static void quakeAdditionalImpulseRespectsZeroHalfAndFullNativeResistance(GameTestHelper h){verify(h,false);}
    @GameTest(template="empty",batch="quake_live_resistance_hook")
    public static void slowCallbackCanChangeResistanceBeforeAdditionalImpulse(GameTestHelper h){verify(h,true);}
    @GameTest(template="empty",batch="quake_extra_impulse_hooks")
    public static void extraNativeKnockbackEventCanVetoReduceOrRedirectWithoutUndoingDamage(GameTestHelper h){
        int cases=0;
        for(boolean copy:new boolean[]{false,true})for(int policy=0;policy<4;policy++){
            var held=copy?ArtifactKind.WORLDBREAKER:ArtifactKind.CHOIR;var p=SeismicReworkGameTests.player(h,held);SeismicReworkGameTests.target(h,p);var tool=p.getMainHandItem();
            if(copy)tool.getOrCreateTag().putString("copiedSkill",ArtifactKind.CHOIR.id);
            var mob=EntityType.ZOMBIE.create(h.getLevel());mob.setNoAi(true);mob.setNoGravity(true);mob.setPos(p.position().add(3,0,0));mob.getAttribute(Attributes.MAX_HEALTH).setBaseValue(100);mob.setHealth(100);mob.getAttribute(Attributes.KNOCKBACK_RESISTANCE).setBaseValue(0);
            h.assertTrue(h.getLevel().addFreshEntity(mob),"native indexed threat");Vec3[] before={null};int[] calls={0};int selected=policy;
            java.util.function.Consumer<net.minecraftforge.event.entity.living.LivingKnockBackEvent> edit=e->{if(e.getEntity()==mob&&mob.hasEffect(MobEffects.MOVEMENT_SLOWDOWN)){
                calls[0]++;before[0]=mob.getDeltaMovement();
                if(selected==0)e.setCanceled(true);
                else if(selected==1){e.setStrength(e.getStrength()/2);e.setRatioX(0);e.setRatioZ(1);}
                else if(selected==2)e.setStrength(Float.NaN);
                else e.setStrength(e.getStrength()*10);
            }};
            net.minecraftforge.common.MinecraftForge.EVENT_BUS.addListener(net.minecraftforge.eventbus.api.EventPriority.HIGHEST,false,net.minecraftforge.event.entity.living.LivingKnockBackEvent.class,edit);
            try{
                h.assertTrue(ArtifactSkills.use(p,tool,held)&&calls[0]==1&&before[0]!=null,"one extra native knockback event after slow");
                var extra=policy==1?new Vec3(0,.325,-.45):policy==3?new Vec3(.9,.65,0):Vec3.ZERO;
                h.assertTrue(mob.getDeltaMovement().distanceToSqr(before[0].add(extra))<1e-12,"native veto/redirect/reduce/invalid/cap controls only extra impulse");
                h.assertTrue(mob.getHealth()<100&&mob.hasEffect(MobEffects.MOVEMENT_SLOWDOWN)&&!ArtifactSkills.use(p,tool,held),"damage/slow remain committed and cooldown paid even when launch vetoed");cases++;
            }finally{net.minecraftforge.common.MinecraftForge.EVENT_BUS.unregister(edit);mob.discard();MiningObservations.forget(p);}
        }
        h.assertTrue(cases==8,"native/copy × four extra-impulse listener policies");h.succeed();
    }

    @GameTest(template="empty",batch="quake_extra_hook_context")
    public static void extraKnockbackCallbackCannotFollowMovedCasterOrTarget(GameTestHelper h){
        for(boolean copy:new boolean[]{false,true})for(boolean moveCaster:new boolean[]{false,true}){
            var held=copy?ArtifactKind.WORLDBREAKER:ArtifactKind.CHOIR;var p=SeismicReworkGameTests.player(h,held);SeismicReworkGameTests.target(h,p);var tool=p.getMainHandItem();if(copy)tool.getOrCreateTag().putString("copiedSkill",ArtifactKind.CHOIR.id);
            var mob=EntityType.ZOMBIE.create(h.getLevel());mob.setNoAi(true);mob.setNoGravity(true);mob.setPos(p.position().add(3,0,0));mob.getAttribute(Attributes.MAX_HEALTH).setBaseValue(100);mob.setHealth(100);h.assertTrue(h.getLevel().addFreshEntity(mob),"indexed real target");
            var origin=p.position();var at=mob.position();Vec3[] before={null};int[] calls={0};
            java.util.function.Consumer<net.minecraftforge.event.entity.living.LivingKnockBackEvent> move=e->{if(e.getEntity()==mob&&mob.hasEffect(MobEffects.MOVEMENT_SLOWDOWN)){
                calls[0]++;before[0]=mob.getDeltaMovement();h.assertTrue(!FaultsongQuake.start(p,tool),"extra native impulse hook cannot recursively quake");
                if(moveCaster)p.setPos(origin.add(1,0,0));else mob.setPos(at.add(0,0,1));
            }};
            net.minecraftforge.common.MinecraftForge.EVENT_BUS.addListener(net.minecraftforge.eventbus.api.EventPriority.HIGHEST,false,net.minecraftforge.event.entity.living.LivingKnockBackEvent.class,move);
            try{
                h.assertTrue(ArtifactSkills.use(p,tool,held)&&calls[0]==1&&before[0]!=null,"native damage committed before impulse context changes");
                h.assertTrue(mob.getDeltaMovement().equals(before[0])&&mob.getHealth()<100&&mob.hasEffect(MobEffects.MOVEMENT_SLOWDOWN),"no stale extra motion, native committed damage/slow retained");
                h.assertTrue(moveCaster?p.position().equals(origin.add(1,0,0)):mob.position().equals(at.add(0,0,1)),"external movement never overwritten");
                h.assertTrue(!ArtifactSkills.use(p,tool,held)&&calls[0]==1,"partial activation still paid; no free retry");
            }finally{net.minecraftforge.common.MinecraftForge.EVENT_BUS.unregister(move);mob.discard();MiningObservations.forget(p);}
        }
        h.succeed();
    }

}
