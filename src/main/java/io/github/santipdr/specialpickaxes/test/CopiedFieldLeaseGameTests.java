package io.github.santipdr.specialpickaxes.test;

import io.github.santipdr.specialpickaxes.artifact.*;
import net.minecraft.gametest.framework.*;
import net.minecraftforge.gametest.*;

@GameTestHolder("specialpickaxes")
@PrefixGameTestTemplate(false)
public final class CopiedFieldLeaseGameTests {
    private static void mutate(net.minecraft.world.item.ItemStack tool,int mutation){
        if(mutation==0)tool.getOrCreateTag().putString("copiedSkill",ArtifactKind.PALIMPSEST.id);
        else if(mutation==1)tool.getOrCreateTag().putInt("copiedMode",1);
        else tool.getOrCreateTag().remove("copiedSkill");
    }
    @GameTest(template="empty",batch="copied_field_semantic_lease")
    public static void everyCopiedFieldRejectsDirectSourceOrModeMutationBeforeNextTick(GameTestHelper h){
        int checked=0;
        for(var source:java.util.List.of(ArtifactKind.INTERREGNUM,ArtifactKind.EVENTIDE,ArtifactKind.CRUCIBLE))for(int mutation=0;mutation<3;mutation++){
            var p=SeismicReworkGameTests.player(h,ArtifactKind.WORLDBREAKER);var tool=p.getMainHandItem();
            tool.getOrCreateTag().putString("copiedSkill",source.id);tool.getOrCreateTag().putInt("copiedMode",0);
            try{
                h.assertTrue(DomainFields.start(p,tool,source,p.blockPosition(),16,200),"copied source field starts");
                if(source==ArtifactKind.INTERREGNUM)h.assertTrue(DomainFields.remainingStasisTicks(p)==200,"live copied boundary reports duration");
                mutate(tool,mutation);var after=tool.save(new net.minecraft.nbt.CompoundTag());
                h.assertTrue(!DomainFields.contains(p,p.blockPosition())&&DomainFields.remainingStasisTicks(p)==0,"invalidated semantic lease immediately hides containment and boundary");
                h.assertTrue(!DomainFields.relocate(p,p.blockPosition().east()),"old copied boundary cannot be relocated");
                DomainFields.tick();
                h.assertTrue(!DomainFields.active(p)&&tool.save(new net.minecraft.nbt.CompoundTag()).equals(after),"next tick tears down without rewriting external source/mode");checked++;
            }finally{DomainFields.stop(p);MiningObservations.forget(p);}
        }
        h.assertTrue(checked==9,"three persistent field sources, three semantic mutations");h.succeed();
    }
    @GameTest(template="empty",batch="copied_field_effect_retag")
    public static void retagInsideFirstStasisEffectStopsRemainingBuffsInSameTick(GameTestHelper h){
        for(int mutation=0;mutation<3;mutation++){
            var p=SeismicReworkGameTests.player(h,ArtifactKind.WORLDBREAKER);var tool=p.getMainHandItem();
            tool.getOrCreateTag().putString("copiedSkill",ArtifactKind.INTERREGNUM.id);tool.getOrCreateTag().putInt("copiedMode",0);
            int selected=mutation;int[] calls={0};
            java.util.function.Consumer<net.minecraftforge.event.entity.living.MobEffectEvent.Added> change=e->{if(e.getEntity()==p){calls[0]++;mutate(tool,selected);}};
            net.minecraftforge.common.MinecraftForge.EVENT_BUS.addListener(net.minecraftforge.eventbus.api.EventPriority.HIGHEST,false,net.minecraftforge.event.entity.living.MobEffectEvent.Added.class,change);
            try{
                h.assertTrue(DomainFields.start(p,tool,ArtifactKind.INTERREGNUM,p.blockPosition(),16,200),"copied field starts before effect callback");DomainFields.tick();
                h.assertTrue(calls[0]==1&&!p.hasEffect(net.minecraft.world.effect.MobEffects.NIGHT_VISION)&&!p.hasEffect(net.minecraft.world.effect.MobEffects.REGENERATION),"first native callback invalidates old lease before subsequent field effects");
                h.assertTrue(DomainFields.remainingStasisTicks(p)==0&&!DomainFields.contains(p,p.blockPosition()),"no stale semantic boundary between ticks");
                DomainFields.tick();h.assertTrue(!DomainFields.active(p),"next tick releases old field");
            }finally{net.minecraftforge.common.MinecraftForge.EVENT_BUS.unregister(change);DomainFields.stop(p);MiningObservations.forget(p);}
        }
        h.succeed();
    }
}
