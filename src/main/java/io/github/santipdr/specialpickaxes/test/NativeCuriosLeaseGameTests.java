package io.github.santipdr.specialpickaxes.test;

import io.github.santipdr.specialpickaxes.SpecialPickaxes;
import io.github.santipdr.specialpickaxes.artifact.*;
import io.github.santipdr.specialpickaxes.ability.AbilityUseEvent;
import net.minecraft.gametest.framework.*;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.*;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.effect.MobEffects;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.living.*;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.gametest.*;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Consumer;
import static io.github.santipdr.specialpickaxes.test.SeismicReworkGameTests.*;

@GameTestHolder("specialpickaxes")
@PrefixGameTestTemplate(false)
public final class NativeCuriosLeaseGameTests {
    private static void cleanup(net.minecraft.server.level.ServerPlayer p){WorkQueue.cancel(p);MiningObservations.forget(p);io.github.santipdr.specialpickaxes.network.RelicNetwork.forget(p);}
    @GameTest(template="empty",batch="native_curios_tick_lease")
    public static void allElevenNativePassivesStopWhenFirstEffectCallbackUnequipsTheirSource(GameTestHelper h){
        int checked=0;
        for(var kind:ArtifactKind.playableValues()){
            if(!SignatureExcavation.handles(kind))continue;
            var p=player(h,kind);var source=p.getMainHandItem();var slot=new AtomicReference<ItemStack>(source);
            p.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(Items.STICK));int[] calls={0};
            Consumer<MobEffectEvent.Added> revoke=e->{if(e.getEntity()==p){calls[0]++;slot.set(ItemStack.EMPTY);}};
            MinecraftForge.EVENT_BUS.addListener(EventPriority.NORMAL,false,MobEffectEvent.Added.class,revoke);
            try{
                CuriosPassiveDispatch.tick(p,source,slot::get);
                h.assertTrue(calls[0]==1,"no second passive effect after native equipment revocation "+kind);
                h.assertTrue(!p.hasEffect(MobEffects.NIGHT_VISION),"revoked native first night-vision lease is cleaned "+kind);
                h.assertTrue(p.getActiveEffects().isEmpty()&&!WorkQueue.busy(p)&&!IcarianFlight.active(p)&&source.getDamageValue()==0,"no stale profile effects, mining, flight or source wear "+kind);
            }finally{MinecraftForge.EVENT_BUS.unregister(revoke);cleanup(p);}checked++;
        }
        h.assertTrue(checked==11,"all redesigned native sources covered");h.succeed();
    }
    @GameTest(template="empty",batch="native_curios_combat_lease")
    public static void nativeHostileCountersDoNotRetaliateOrChargeAfterClaimCallbackUnequipsSource(GameTestHelper h){
        int checked=0;
        for(var kind:new ArtifactKind[]{ArtifactKind.CHOIR,ArtifactKind.EVENTIDE,ArtifactKind.CRUCIBLE,ArtifactKind.WORLDLOOM,ArtifactKind.ICARUS,ArtifactKind.AXIOM,ArtifactKind.EXODIUM,ArtifactKind.HELLSPEC}){
            var p=player(h,kind);var source=p.getMainHandItem();var slot=new AtomicReference<ItemStack>(source);p.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(Items.STICK));
            var enemy=EntityType.ZOMBIE.create(h.getLevel());enemy.setPos(p.position().add(2,0,0));h.getLevel().addFreshEntity(enemy);var motion=enemy.getDeltaMovement();
            var event=new LivingHurtEvent(p,h.getLevel().damageSources().mobAttack(enemy),10F);int[] calls={0};
            Consumer<AbilityUseEvent> revoke=e->{if(e.player==p){calls[0]++;slot.set(ItemStack.EMPTY);}};
            MinecraftForge.EVENT_BUS.addListener(EventPriority.NORMAL,false,AbilityUseEvent.class,revoke);
            try{
                CuriosPassiveDispatch.hurt(p,source,slot::get,event,false);
                h.assertTrue(calls[0]>0&&event.getAmount()==10F,"revoked native counter does not alter damage "+kind);
                h.assertTrue(enemy.getActiveEffects().isEmpty()&&!enemy.isOnFire()&&enemy.getDeltaMovement().equals(motion),"no stale native retaliation "+kind);
                h.assertTrue(!ArtifactState.of(p,kind).contains("curiosPassiveReady")&&source.getDamageValue()==0,"rejected reaction costs nothing "+kind);
            }finally{MinecraftForge.EVENT_BUS.unregister(revoke);enemy.discard();cleanup(p);}checked++;
        }
        h.assertTrue(checked==8,"all permission-checked redesigned hostile counters covered");h.succeed();
    }
    @GameTest(template="empty",batch="native_curios_live_lease")
    public static void liveNativeProfilesStillGrantTheirOwnEffectsAndAValidInfernalCounter(GameTestHelper h){
        int checked=0;
        for(var kind:ArtifactKind.playableValues()){
            if(!SignatureExcavation.handles(kind))continue;
            var p=player(h,kind);p.setOnGround(false);var source=p.getMainHandItem();p.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(Items.STICK));
            try{CuriosPassiveDispatch.tick(p,source,()->source);h.assertTrue(p.hasEffect(MobEffects.NIGHT_VISION)&&p.getActiveEffects().size()>1,"live native profile remains functional "+kind);}
            finally{cleanup(p);}checked++;
        }
        var p=player(h,ArtifactKind.HELLSPEC);var source=p.getMainHandItem();var enemy=EntityType.ZOMBIE.create(h.getLevel());enemy.setPos(p.position().add(2,0,0));h.getLevel().addFreshEntity(enemy);
        var event=new LivingHurtEvent(p,h.getLevel().damageSources().mobAttack(enemy),10F);
        try{CuriosPassiveDispatch.hurt(p,source,()->source,event,false);h.assertTrue(event.getAmount()==8F&&enemy.isOnFire(),"live native Hellspec reaction is not disabled by the lease");}
        finally{enemy.discard();cleanup(p);}
        h.assertTrue(checked==11,"all native redesigned passive profiles remain live");h.succeed();
    }
}
