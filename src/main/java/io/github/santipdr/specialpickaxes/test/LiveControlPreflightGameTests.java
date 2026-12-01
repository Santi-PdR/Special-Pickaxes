package io.github.santipdr.specialpickaxes.test;

import io.github.santipdr.specialpickaxes.artifact.*;
import net.minecraft.gametest.framework.*;
import net.minecraftforge.gametest.*;
import static io.github.santipdr.specialpickaxes.test.SeismicReworkGameTests.*;

@GameTestHolder("specialpickaxes")
@PrefixGameTestTemplate(false)
public final class LiveControlPreflightGameTests {
    private static void cleanup(net.minecraft.server.level.ServerPlayer p){WorkQueue.cancel(p);DomainFields.stop(p);IcarianFlight.forget(p);MiningObservations.forget(p);io.github.santipdr.specialpickaxes.network.RelicNetwork.forget(p);}
    @GameTest(template="empty",batch="controls_preflight_native_idle")
    public static void invalidIdleInputsCannotStarveAnyOfTheElevenRealNativePrimaries(GameTestHelper h){
        int checked=0;
        for(var kind:ArtifactKind.playableValues()){
            if(!SignatureExcavation.handles(kind))continue;
            var p=player(h,kind);target(h,p);var state=ArtifactState.of(p,kind);long previous=ArtifactState.now(p)-3;state.putLong("inputTick",previous);
            try{
                for(var action:new RelicControl.Action[]{RelicControl.Action.SELECT,RelicControl.Action.CONFIRM,RelicControl.Action.PAUSE,RelicControl.Action.CURIO_ACTIVATE}){
                    h.assertTrue(!RelicControl.execute(p,kind,action)&&state.getLong("inputTick")==previous,"inapplicable held input does not rewrite inputTick "+kind+" "+action);
                    h.assertTrue(!WorkQueue.busy(p)&&!DomainFields.active(p)&&!IcarianFlight.active(p),"no phantom work from rejected input "+kind);
                }
                h.assertTrue(RelicControl.execute(p,kind,RelicControl.Action.ACTIVATE),"real primary accepted in exact same tick after rejected legacy inputs "+kind);
                h.assertTrue(!RelicControl.execute(p,kind,RelicControl.Action.ACTIVATE),"real accepted commands still share normal repeat throttle "+kind);
            }finally{cleanup(p);}checked++;
        }
        h.assertTrue(checked==11,"all redesigned native primaries covered");h.succeed();
    }
    @GameTest(template="empty",batch="controls_preflight_running")
    public static void rejectedLegacyCommandsCannotPauseOrThrottleRunningJobsButRealPauseStillWorks(GameTestHelper h){
        int checked=0;
        for(var kind:ArtifactKind.playableValues()){
            if(!SignatureExcavation.handles(kind)||kind==ArtifactKind.INTERREGNUM)continue;
            var p=player(h,kind);target(h,p);
            try{
                h.assertTrue(ArtifactActions.use(p,p.getMainHandItem(),kind,false)&&WorkQueue.busy(p),"real native excavation starts "+kind);
                for(var action:new RelicControl.Action[]{RelicControl.Action.SELECT,RelicControl.Action.CONFIRM,RelicControl.Action.CURIO_ACTIVATE})
                    h.assertTrue(!RelicControl.execute(p,kind,action)&&!ArtifactState.of(p,kind).contains("inputTick")&&WorkQueue.status(p).equals("executing"),"rejected command preserves running job and throttle "+kind+" "+action);
                h.assertTrue(RelicControl.execute(p,kind,RelicControl.Action.PAUSE)&&WorkQueue.status(p).equals("paused"),"a real pause remains immediately available "+kind);
                h.assertTrue(RelicControl.execute(p,kind,RelicControl.Action.CANCEL)&&!WorkQueue.busy(p),"emergency cancellation bypasses throttle "+kind);
            }finally{cleanup(p);}checked++;
        }
        h.assertTrue(checked==10,"all redesigned native excavation jobs covered; Stasis is a field");h.succeed();
    }
    @GameTest(template="empty",batch="controls_preflight_copies")
    public static void obsoleteSelectionDoesNotStarveRealCopiedPrimaryOrOverwriteThePickedSource(GameTestHelper h){
        int checked=0;
        for(var source:ArtifactKind.playableValues()){
            if(!SignatureExcavation.handles(source)||source==ArtifactKind.WORLDBREAKER)continue;
            var p=player(h,ArtifactKind.WORLDBREAKER);target(h,p);var tool=p.getMainHandItem();tool.getOrCreateTag().putString("copiedSkill",source.id);tool.getOrCreateTag().putInt("copiedMode",0);
            try{
                h.assertTrue(!RelicControl.execute(p,ArtifactKind.WORLDBREAKER,RelicControl.Action.SELECT)&&!RelicControl.execute(p,ArtifactKind.WORLDBREAKER,RelicControl.Action.CONFIRM)&&!ArtifactState.of(p,ArtifactKind.WORLDBREAKER).contains("inputTick"),"obsolete copy commands do not consume throttle "+source);
                h.assertTrue(RelicControl.execute(p,ArtifactKind.WORLDBREAKER,RelicControl.Action.ACTIVATE)&&tool.getTag().getString("copiedSkill").equals(source.id),"real copied primary is accepted immediately without changing selection "+source);
            }finally{cleanup(p);}checked++;
        }
        h.assertTrue(checked==10,"all redesigned nonrecursive copy sources covered");h.succeed();
    }
}
