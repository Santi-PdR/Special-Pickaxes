package io.github.santipdr.specialpickaxes.test;

import io.github.santipdr.specialpickaxes.artifact.*;
import io.github.santipdr.specialpickaxes.ability.AbilityUseEvent;
import net.minecraft.gametest.framework.*;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.gametest.*;

/** Real outer orchestration, not just the per-ability helper guarded farther downstream. */
@GameTestHolder("specialpickaxes")
@PrefixGameTestTemplate(false)
public final class ActivationIntentGameTests {
    private enum Mutation { MOVE, TURN, MODE, COPY }
    private static void exercise(GameTestHelper h,Mutation mutation){
        int checked=0;
        for(var source:ArtifactKind.playableValues()){
            if(!SignatureExcavation.handles(source)||mutation==Mutation.MODE&&ArtifactInteraction.modeCount(source)<2)continue;
            for(boolean alternate:new boolean[]{false,true}){
                var kind=mutation==Mutation.COPY?ArtifactKind.WORLDBREAKER:source;
                var p=SeismicReworkGameTests.player(h,kind);var at=SeismicReworkGameTests.target(h,p);var tool=p.getMainHandItem();
                if(mutation==Mutation.COPY)tool.getOrCreateTag().putString("copiedSkill",source.id);
                p.setItemInHand(InteractionHand.OFF_HAND,new ItemStack(Items.RAW_IRON,8));int damage=tool.getDamageValue();int[] calls={0};
                java.util.function.Consumer<AbilityUseEvent> change=e->{
                    if(e.player!=p)return;
                    calls[0]++;
                    h.assertTrue(!(alternate?ArtifactActions.useAlternate(p,tool,kind):ArtifactActions.use(p,tool,kind,false)),"outer entry recursion rejected");
                    if(calls[0]!=1)return;
                    switch(mutation){
                        case MOVE->p.setPos(p.position().add(1,0,0));
                        case TURN->p.setYRot(p.getYRot()+90);
                        case MODE->ArtifactState.rotate(p,kind);
                        case COPY->tool.getOrCreateTag().putString("copiedSkill",source==ArtifactKind.PALIMPSEST?ArtifactKind.CHOIR.id:ArtifactKind.PALIMPSEST.id);
                    }
                };
                MinecraftForge.EVENT_BUS.addListener(EventPriority.HIGHEST,false,AbilityUseEvent.class,change);
                try{
                    h.assertTrue(!(alternate?ArtifactActions.useAlternate(p,tool,kind):ArtifactActions.use(p,tool,kind,false)),source+" changed "+mutation+" cannot activate "+(alternate?"secondary":"primary"));
                    h.assertTrue(calls[0]==1,"must reject at the outer claim, before downstream helpers capture a changed intent: "+source+" calls="+calls[0]);
                    var state=ArtifactState.of(p,kind);
                    h.assertTrue(!state.contains("ready")&&!state.contains("alternateReady")&&tool.getDamageValue()==damage,"no cooldown/durability charged for uncommitted changed intent "+source);
                    h.assertTrue(!WorkQueue.busy(p)&&!DomainFields.active(p)&&!IcarianFlight.active(p)&&!ExodiumJudgment.active(p)&&!EventideVeil.active(p),"no queued, flight, marked-target, cloak or domain work "+source);
                    h.assertTrue(h.getLevel().getBlockState(at).is(Blocks.STONE)&&p.getOffhandItem().is(Items.RAW_IRON)&&p.getOffhandItem().getCount()==8,"terrain and offhand untouched "+source);
                }finally{
                    MinecraftForge.EVENT_BUS.unregister(change);WorkQueue.cancel(p);DomainFields.stop(p);IcarianFlight.stop(p);ExodiumJudgment.stop(p);MiningObservations.forget(p);
                }
                checked++;
            }
        }
        h.assertTrue(checked>0&&(mutation==Mutation.MODE||checked==22),"both controls covered for every redesigned source, checks="+checked);h.succeed();
    }
    @GameTest(template="empty",batch="activation_intent_move")
    public static void allRedesignedPrimariesAndSecondariesRejectMovedOuterOrigin(GameTestHelper h){exercise(h,Mutation.MOVE);}
    @GameTest(template="empty",batch="activation_intent_turn")
    public static void allRedesignedPrimariesAndSecondariesRejectTurnedOuterAim(GameTestHelper h){exercise(h,Mutation.TURN);}
    @GameTest(template="empty",batch="activation_intent_mode")
    public static void allSelectableModesRejectOuterModeReplacement(GameTestHelper h){exercise(h,Mutation.MODE);}
    @GameTest(template="empty",batch="activation_intent_copy")
    public static void everyRedesignedWorldbreakerCopyRejectsOuterSourceRetag(GameTestHelper h){exercise(h,Mutation.COPY);}
    @GameTest(template="empty",batch="activation_intent_wrong_tool")
    public static void everyRedesignedKindRejectsVanillaToolBeforePermission(GameTestHelper h){
        int checked=0;
        for(var kind:ArtifactKind.playableValues()){
            if(!SignatureExcavation.handles(kind))continue;
            var p=SeismicReworkGameTests.player(h,kind);var tool=new ItemStack(Items.DIAMOND_PICKAXE);p.setItemInHand(InteractionHand.MAIN_HAND,tool);int[] calls={0};
            java.util.function.Consumer<AbilityUseEvent> count=e->{if(e.player==p)calls[0]++;};MinecraftForge.EVENT_BUS.addListener(EventPriority.HIGHEST,false,AbilityUseEvent.class,count);
            try{h.assertTrue(!ArtifactActions.use(p,tool,kind,false)&&!ArtifactActions.useAlternate(p,tool,kind)&&calls[0]==0&&!WorkQueue.busy(p),"wrong held item rejected before claims for "+kind);}
            finally{MinecraftForge.EVENT_BUS.unregister(count);MiningObservations.forget(p);}checked++;
        }
        h.assertTrue(checked==11,"every redesigned kind checked");h.succeed();
    }
}
