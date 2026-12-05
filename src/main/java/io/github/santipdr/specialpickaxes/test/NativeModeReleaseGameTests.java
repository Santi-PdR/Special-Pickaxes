package io.github.santipdr.specialpickaxes.test;

import io.github.santipdr.specialpickaxes.artifact.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.world.InteractionHand;
import net.minecraftforge.gametest.*;

@GameTestHolder("specialpickaxes")
@PrefixGameTestTemplate(false)
public final class NativeModeReleaseGameTests {
    @GameTest(template="empty",batch="native_mode_release_callbacks")
    public static void nativeStasisModeDoesNotOverwriteReleaseCallbackChanges(GameTestHelper h){
        for(int mutation=0;mutation<5;mutation++){
            var p=SeismicReworkGameTests.player(h,ArtifactKind.INTERREGNUM);var tool=p.getMainHandItem();var origin=p.position();
            ArtifactState.of(p,ArtifactKind.INTERREGNUM).putInt("mode",0);tool.getOrCreateTag().putInt("artifactMode",0);
            h.assertTrue(DomainFields.start(p,tool,ArtifactKind.INTERREGNUM,p.blockPosition(),16,200),"native field starts");
            h.assertTrue(ArtifactPassives.grantCombatEffect(p,io.github.santipdr.specialpickaxes.SpecialPickaxes.DOMINION.get(),0,12),"native lease triggers real removal hook");
            int selected=mutation;int[] calls={0};
            java.util.function.Consumer<net.minecraftforge.event.entity.living.MobEffectEvent.Remove> change=e->{
                if(e.getEntity()!=p)return;calls[0]++;
                if(selected==0)p.setPos(origin.add(1,0,0));
                else if(selected==1)p.setItemInHand(InteractionHand.MAIN_HAND,tool.copy());
                else if(selected==2)ArtifactState.of(p,ArtifactKind.INTERREGNUM).putInt("mode",1);
                else if(selected==3)p.getAbilities().mayBuild=false;
            };
            net.minecraftforge.common.MinecraftForge.EVENT_BUS.addListener(net.minecraftforge.eventbus.api.EventPriority.HIGHEST,false,net.minecraftforge.event.entity.living.MobEffectEvent.Remove.class,change);
            try{
                boolean accepted=RelicControl.execute(p,ArtifactKind.INTERREGNUM,RelicControl.Action.MODE);
                h.assertTrue(calls[0]==1&&accepted==(mutation==4)&&!DomainFields.active(p),"one callback, mode commits only with unchanged native context");
                h.assertTrue(ArtifactState.mode(p,ArtifactKind.INTERREGNUM)==(mutation==2||mutation==4?1:0),"external mode is never overwritten or stale mode committed");
                h.assertTrue(tool.getTag().getInt("artifactMode")== (mutation==4?1:0),"detached/cancelled tool receives no stale display write");
                if(mutation==0)h.assertTrue(p.position().equals(origin.add(1,0,0)),"external movement retained");
                if(mutation==1)h.assertTrue(p.getMainHandItem()!=tool&&p.getMainHandItem().getTag().getInt("artifactMode")==0,"equal replacement remains untouched");
            }finally{net.minecraftforge.common.MinecraftForge.EVENT_BUS.unregister(change);DomainFields.stop(p);MiningObservations.forget(p);}
        }
        h.succeed();
    }
}
