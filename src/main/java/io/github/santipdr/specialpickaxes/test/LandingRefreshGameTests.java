package io.github.santipdr.specialpickaxes.test;

import io.github.santipdr.specialpickaxes.artifact.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.world.effect.*;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.core.BlockPos;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.living.MobEffectEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.gametest.*;
import java.util.function.Consumer;
import static io.github.santipdr.specialpickaxes.test.SeismicReworkGameTests.player;

@GameTestHolder("specialpickaxes")
@PrefixGameTestTemplate(false)
public final class LandingRefreshGameTests {
    private static net.minecraft.server.level.ServerPlayer airborne(GameTestHelper h){
        var p=player(h,ArtifactKind.ICARUS);p.setPos(p.getX()+12288,h.getLevel().getMaxBuildHeight()-16,p.getZ()+12288);p.setOnGround(false);
        for(var at:BlockPos.betweenClosed(p.blockPosition().offset(-1,-1,-1),p.blockPosition().offset(1,5,1)))h.getLevel().setBlock(at,Blocks.AIR.defaultBlockState(),2);
        return p;
    }
    @GameTest(template="empty",batch="landing_refresh_flight")
    public static void stoppedFlightKeepsContinuousGuardWithoutPerTickEffectCallbacks(GameTestHelper h){
        var p=airborne(h);long time=h.getLevel().getGameTime();int[] calls={0};
        Consumer<MobEffectEvent.Added> count=e->{if(e.getEntity()==p&&e.getEffectInstance().getEffect()==MobEffects.SLOW_FALLING)calls[0]++;};
        MinecraftForge.EVENT_BUS.addListener(EventPriority.NORMAL,false,MobEffectEvent.Added.class,count);
        try{
            h.assertTrue(IcarianFlight.start(p,p.getMainHandItem()),"real flight starts to establish independent landing guard");IcarianFlight.tick();IcarianFlight.stop(p);
            for(int tick=1;tick<=60;tick++){
                h.getLevel().getServer().getWorldData().overworldData().setGameTime(time+tick);IcarianFlight.tick();
                var effect=p.getEffect(MobEffects.SLOW_FALLING);
                h.assertTrue(IcarianFlight.protectsFall(p)&&effect!=null&&effect.getDuration()>0,"landing safety and slow falling never lapse after cancelling thrust");
                effect.tick(p,()->{});
            }
            h.assertTrue(calls[0]>=3&&calls[0]<=4,"sixty guarded ticks use only bounded renewal callbacks, observed="+calls[0]);
            p.setOnGround(true);IcarianFlight.tick();h.assertTrue(!IcarianFlight.protectsFall(p),"landing still consumes guard normally");
        }finally{MinecraftForge.EVENT_BUS.unregister(count);IcarianFlight.forget(p);MiningObservations.forget(p);h.getLevel().getServer().getWorldData().overworldData().setGameTime(time);}
        h.succeed();
    }
    @GameTest(template="empty",batch="landing_refresh_queue")
    public static void aerialQueueSharesTheBufferedRefreshAndStillAllowsEmergencyCancellation(GameTestHelper h){
        var p=airborne(h);int[] calls={0};
        Consumer<MobEffectEvent.Added> count=e->{if(e.getEntity()==p&&e.getEffectInstance().getEffect()==MobEffects.SLOW_FALLING)calls[0]++;};
        MinecraftForge.EVENT_BUS.addListener(EventPriority.NORMAL,false,MobEffectEvent.Added.class,count);
        var noWorldWrite=new WorkStep(){public BlockPos pos(){return p.blockPosition();}public boolean apply(net.minecraft.server.level.ServerPlayer actor,net.minecraft.world.item.ItemStack tool,ArtifactKind kind){return false;}};
        try{
            h.assertTrue(WorkQueue.start(p,p.getMainHandItem(),ArtifactKind.ICARUS,java.util.Collections.nCopies(8192,noWorldWrite)),"queued aerial work starts");
            for(int tick=0;tick<60;tick++){
                WorkQueue.tick();var effect=p.getEffect(MobEffects.SLOW_FALLING);
                h.assertTrue(WorkQueue.busy(p)&&WorkQueue.protectsFall(p)&&effect!=null&&effect.getDuration()>0,"queue support remains continuous");effect.tick(p,()->{});
            }
            h.assertTrue(calls[0]>=3&&calls[0]<=4,"queue shares bounded renewal callbacks, observed="+calls[0]);
            WorkQueue.cancel(p);h.assertTrue(!WorkQueue.busy(p),"renewal does not block emergency queue cancellation");
        }finally{MinecraftForge.EVENT_BUS.unregister(count);WorkQueue.cancel(p);MiningObservations.forget(p);}
        h.succeed();
    }
    @GameTest(template="empty",batch="landing_refresh_foreign")
    public static void foreignStrongerLongerAndInfiniteSlowFallingStayUntouchedByLandingSupport(GameTestHelper h){
        for(var external:java.util.List.of(new MobEffectInstance(MobEffects.SLOW_FALLING,1200,0),new MobEffectInstance(MobEffects.SLOW_FALLING,10,2),new MobEffectInstance(MobEffects.SLOW_FALLING,-1,0))){
            var p=airborne(h);p.addEffect(external);var before=p.getEffect(MobEffects.SLOW_FALLING);int duration=before.getDuration(),amplifier=before.getAmplifier();int[] calls={0};
            Consumer<MobEffectEvent.Added> count=e->{if(e.getEntity()==p&&e.getEffectInstance().getEffect()==MobEffects.SLOW_FALLING)calls[0]++;};
            MinecraftForge.EVENT_BUS.addListener(EventPriority.NORMAL,false,MobEffectEvent.Added.class,count);
            try{
                h.assertTrue(IcarianFlight.start(p,p.getMainHandItem()),"flight starts with external falling support");IcarianFlight.tick();IcarianFlight.stop(p);
                for(int tick=0;tick<10;tick++)IcarianFlight.tick();
                h.assertTrue(calls[0]==0&&p.getEffect(MobEffects.SLOW_FALLING)==before&&before.getDuration()==duration&&before.getAmplifier()==amplifier,"guard never refreshes/replaces a stronger, long or infinite foreign effect");
            }finally{MinecraftForge.EVENT_BUS.unregister(count);IcarianFlight.forget(p);MiningObservations.forget(p);}
        }h.succeed();
    }
}
