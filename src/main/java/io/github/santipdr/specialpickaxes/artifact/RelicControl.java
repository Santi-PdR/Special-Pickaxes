package io.github.santipdr.specialpickaxes.artifact;

import net.minecraft.server.level.ServerPlayer;

/** Semantic intents shared by keyboard input, packets and tests. No client coordinates are trusted. */
public final class RelicControl {
    public enum Action { ACTIVATE, MODE, SELECT, CONFIRM, CANCEL, PAUSE, ALT_SKILL, CURIO_ACTIVATE }
    private RelicControl(){}
    public static boolean execute(ServerPlayer p,ArtifactKind expected,Action action){
        if(!expected.playable()||p.isRemoved()||!p.isAlive()||p.isSpectator()||!(p.getMainHandItem().getItem() instanceof ArtifactItem item)||item.kind!=expected)return false;
        WorkQueue.discardStale(p);
        var k=item.kind;var tool=p.getMainHandItem();
        boolean copiedWorldbreaker=k==ArtifactKind.WORLDBREAKER&&tool.hasTag()&&tool.getTag().contains("copiedSkill");
        if(action==Action.CANCEL)return cancel(p,k);
        // Inapplicable legacy inputs must not starve a real key pressed in the same tick.
        // Keep the protected originals' existing ordering and throttle behavior.
        if(SignatureExcavation.handles(k)){
            if(action==Action.SELECT||action==Action.CURIO_ACTIVATE)return false;
            if(action==Action.MODE&&!ArtifactInteraction.hasLiveModes(k))return false;
            if(action==Action.CONFIRM&&!WorkQueue.status(p).equals("ready"))return false;
            if(action==Action.PAUSE&&(!WorkQueue.busy(p)||WorkQueue.status(p).equals("ready")))return false;
        }
        // Bound packet spam without preventing an emergency cancellation.
        var data=ArtifactState.of(p,k);long now=ArtifactState.now(p);
        if(data.contains("inputTick")&&InputThrottle.recent(now,data.getLong("inputTick"),2))return false;data.putLong("inputTick",now);
        switch(action){
            case PAUSE:
                if(!WorkQueue.busy(p)||WorkQueue.status(p).equals("ready"))return false;
                if(!WorkQueue.togglePause(p))return false;p.displayClientMessage(net.minecraft.network.chat.Component.translatable("status.specialpickaxes."+WorkQueue.status(p)),true);ArtifactFeedback.cue(p,"select");return true;
            case CONFIRM:
                return confirm(p);
            case SELECT:
                if(SignatureExcavation.handles(ArtifactSkills.feedbackKind(tool,k)))return false;
                if(copiedWorldbreaker){
                    try{var copied=ArtifactKind.byId(tool.getTag().getString("copiedSkill"));if(ArtifactInteraction.regional(copied,ArtifactTooltips.abilityMode(tool,k)))return ArtifactInteraction.use(p,tool,copied,false);}
                    catch(IllegalArgumentException invalid){return false;}
                }
                if(!ArtifactInteraction.regional(k,ArtifactState.mode(p,k))||WorkQueue.busy(p))return false;
                if(ArtifactInteraction.selecting(p)){ArtifactInteraction.clear(p);ArtifactFeedback.message(p,"cancelled");ArtifactFeedback.cue(p,"cancel");return true;}
                return ArtifactInteraction.use(p,tool,k,false);
            case MODE:
                if(copiedWorldbreaker)return false;
                if(!ArtifactInteraction.hasLiveModes(k))return false;
                var modeContext=HeldUtilityContext.capture(p,tool);int previousMode=ArtifactState.mode(p,k);
                IcarianFlight.stop(p);ExodiumJudgment.stop(p);WorkQueue.cancel(p);ArtifactInteraction.clear(p);DomainFields.stop(p);
                // Native effect-removal hooks may move/disarm the caster or choose
                // another mode. Never write a stale transition after releasing Stasis.
                if(!modeContext.valid()||ArtifactState.mode(p,k)!=previousMode)return false;
                ArtifactState.rotate(p,k);tool.getOrCreateTag().putInt("artifactMode",ArtifactState.mode(p,k));ArtifactInteraction.display(p,tool,k);ArtifactFeedback.message(p,"named_mode",net.minecraft.network.chat.Component.translatable("mode.specialpickaxes."+ArtifactInteraction.modeKey(k,ArtifactState.mode(p,k))));ArtifactFeedback.cue(p,"select");return true;
            case ACTIVATE:
                if(WorkQueue.busy(p)){
                    var status=WorkQueue.status(p);
                    if(status.equals("paused")){
                        if(!WorkQueue.togglePause(p))return false;
                        ArtifactFeedback.message(p,"resumed");ArtifactFeedback.cue(p,"select");return true;
                    }
                    if(status.equals("ready"))return confirm(p);
                    if(!WorkQueue.togglePause(p))return false;
                    p.displayClientMessage(net.minecraft.network.chat.Component.translatable("status.specialpickaxes."+WorkQueue.status(p)),true);ArtifactFeedback.cue(p,"select");return true;
                }
                if(IcarianFlight.active(p)||ExodiumJudgment.active(p)||DomainFields.active(p)||CompanionActions.active(p))return cancel(p,k);
                if(!SignatureExcavation.handles(k)&&!copiedWorldbreaker&&ArtifactInteraction.regional(k,ArtifactState.mode(p,k)))return ArtifactInteraction.use(p,tool,k,false);
                return ArtifactActions.use(p,tool,k,false);
            case ALT_SKILL:
                if(IcarianFlight.active(p)||ExodiumJudgment.active(p)||WorkQueue.busy(p)||ArtifactInteraction.selecting(p))return cancel(p,k);
                return ArtifactActions.useAlternate(p,tool,k);
            default:return false;
        }
    }
    private static boolean confirm(ServerPlayer p){
        if(!WorkQueue.status(p).equals("ready")||!WorkQueue.togglePause(p))return false;
        ArtifactFeedback.cue(p,"confirm");AbilityVfx.cast(p,ArtifactSkills.feedbackKind(p.getMainHandItem(),((ArtifactItem)p.getMainHandItem().getItem()).kind));return true;
    }
    private static boolean cancel(ServerPlayer p,ArtifactKind kind){
        boolean active=IcarianFlight.active(p)||ExodiumJudgment.active(p)||WorkQueue.busy(p)||DomainFields.active(p)||CompanionActions.active(p)||ArtifactInteraction.selecting(p)||DropRecall.active(p);
        if(kind==ArtifactKind.MERIDIAN||kind==ArtifactKind.LODESTAR){active|=ArtifactState.anchor(p,kind,"a").isPresent();ArtifactState.clearAnchors(p,kind);ArtifactState.of(p,kind).remove("trail");}
        IcarianFlight.stop(p);ExodiumJudgment.stop(p);WorkQueue.cancel(p);DomainFields.stop(p);DropRecall.stop(p);SolarRupture.clearLegacyGuide(p.getMainHandItem());CompanionActions.stop(p);ArtifactInteraction.clear(p);
        if(!active)return true;
        ArtifactFeedback.cue(p,"cancel");ArtifactFeedback.message(p,"cancelled");return true;
    }
    public static boolean corner(ServerPlayer p,net.minecraft.core.BlockPos pos){
        if(!ArtifactInteraction.left(p,pos,false))return false;
        ArtifactInteraction.analyzeComplete(p);return true;
    }
}
