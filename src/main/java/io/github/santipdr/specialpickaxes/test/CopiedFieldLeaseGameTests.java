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
    @GameTest(template="empty",batch="copied_field_pin_retag")
    public static void claimRetagCannotRepinPreviouslyFrozenThreatOnEitherScanPath(GameTestHelper h){
        int checked=0;
        for(int parity=0;parity<2;parity++)for(int mutation=0;mutation<3;mutation++){
            var p=SeismicReworkGameTests.player(h,ArtifactKind.WORLDBREAKER);SeismicReworkGameTests.target(h,p);var tool=p.getMainHandItem();
            tool.getOrCreateTag().putString("copiedSkill",ArtifactKind.INTERREGNUM.id);tool.getOrCreateTag().putInt("copiedMode",0);p.tickCount=2;
            var mob=net.minecraft.world.entity.EntityType.ZOMBIE.create(h.getLevel());mob.setNoAi(true);mob.setNoGravity(true);mob.setPos(p.position().add(0,0,3));
            var captured=new net.minecraft.world.phys.Vec3(.4,0,0);mob.setDeltaMovement(captured);h.assertTrue(h.getLevel().addFreshEntity(mob),"indexed real hostile");
            try{
                h.assertTrue(DomainFields.start(p,tool,ArtifactKind.INTERREGNUM,p.blockPosition(),16,200),"copied domain starts");DomainFields.tick();
                h.assertTrue(DomainFields.frozen(mob),"baseline threat is really frozen before retag");
                var displaced=mob.position().add(1,0,0);mob.setPos(displaced);mob.setDeltaMovement(new net.minecraft.world.phys.Vec3(.7,.1,0));p.tickCount=4+parity;
                int selected=mutation;int[] calls={0};
                java.util.function.Consumer<io.github.santipdr.specialpickaxes.ability.AbilityUseEvent> change=e->{if(e.player==p&&e.target.equals(mob.blockPosition())){calls[0]++;mutate(tool,selected);}};
                net.minecraftforge.common.MinecraftForge.EVENT_BUS.addListener(net.minecraftforge.eventbus.api.EventPriority.HIGHEST,false,io.github.santipdr.specialpickaxes.ability.AbilityUseEvent.class,change);
                try{
                    DomainFields.tick();
                    h.assertTrue(calls[0]==1&&mob.position().equals(displaced),"claim retag cannot teleport threat to old pin on path "+parity);
                    DomainFields.tick();
                    h.assertTrue(!DomainFields.active(p)&&!DomainFields.frozen(mob)&&mob.position().equals(displaced)&&mob.getDeltaMovement().equals(captured),"invalidated pin releases membership and captured momentum without teleport");checked++;
                }finally{net.minecraftforge.common.MinecraftForge.EVENT_BUS.unregister(change);}
            }finally{DomainFields.stop(p);mob.discard();MiningObservations.forget(p);}
        }
        h.assertTrue(checked==6,"three mutations across full scan and odd-tick held-pin paths");h.succeed();
    }

    @GameTest(template="empty",batch="copied_field_nonsemantic_nbt")
    public static void storageWearAndForeignNbtDoNotInvalidateAnyCopiedField(GameTestHelper h){
        int checked=0;
        for(var source:java.util.List.of(ArtifactKind.INTERREGNUM,ArtifactKind.EVENTIDE,ArtifactKind.CRUCIBLE)){
            var p=SeismicReworkGameTests.player(h,ArtifactKind.WORLDBREAKER);var tool=p.getMainHandItem();
            tool.getOrCreateTag().putString("copiedSkill",source.id);tool.getOrCreateTag().putInt("copiedMode",0);
            try{
                h.assertTrue(DomainFields.start(p,tool,source,p.blockPosition(),16,200),"copied field starts before unrelated stack mutations");
                tool.setDamageValue(tool.getDamageValue()+1);tool.getOrCreateTag().putString("othermod:state","must survive");
                h.assertTrue(PickaxePouch.insert(tool,new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.DIAMOND,7)).isEmpty(),"native material inserted into same live casting stack");
                var before=tool.save(new net.minecraft.nbt.CompoundTag());DomainFields.tick();
                h.assertTrue(DomainFields.active(p)&&tool.save(new net.minecraft.nbt.CompoundTag()).equals(before),"semantic lease ignores pouch/wear/foreign fields without rewriting them");
                h.assertTrue(PickaxePouch.extract(tool,0,64).getCount()==7,"live field does not consume stored materials");DomainFields.tick();
                h.assertTrue(DomainFields.active(p)&&PickaxePouch.types(tool)==0,"withdrawing materials does not invalidate field");
                if(source==ArtifactKind.INTERREGNUM)h.assertTrue(DomainFields.contains(p,p.blockPosition())&&DomainFields.remainingStasisTicks(p)>0,"unchanged source/mode preserves actual boundary");checked++;
            }finally{DomainFields.stop(p);MiningObservations.forget(p);}
        }
        h.assertTrue(checked==3,"all persistent copied field sources");h.succeed();
    }

}
