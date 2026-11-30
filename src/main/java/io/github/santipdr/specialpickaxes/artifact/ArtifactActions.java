package io.github.santipdr.specialpickaxes.artifact;

import net.minecraft.core.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.*;
import java.util.*;

/** Artifact orchestration; mutation is exclusively delegated to scheduled, revalidated steps. */
public final class ArtifactActions {
    private ArtifactActions() {}
    private static final Set<UUID> ACTIVATING=new HashSet<>();
    /** Freeze the redesigned activation intent before the outer permission callback.
     * Native Iridium/Strata keep their protected original entry behavior. */
    private record ActivationIntent(HeldUtilityContext context,ArtifactKind kind,int mode,Vec3 look){
        static ActivationIntent capture(ServerPlayer p,ItemStack tool,ArtifactKind kind){
            return SignatureExcavation.handles(kind)?new ActivationIntent(HeldUtilityContext.capture(p,tool),kind,ArtifactState.mode(p,kind),p.getLookAngle()):null;
        }
        boolean valid(){return context.valid()&&ArtifactState.mode(context.player(),kind)==mode&&context.player().getLookAngle().equals(look);}
    }
    public static Optional<BlockPos> target(ServerPlayer p) {
        return targetHit(p).map(hit->hit.getBlockPos().immutable());
    }
    /** Share the exact loaded collider face with face-mining; never perform a second unbounded raycast. */
    static Optional<BlockHitResult> targetHit(ServerPlayer p){
        var level=p.serverLevel();Vec3 from=p.getEyePosition(),to=from.add(p.getLookAngle().scale(32));
        var loadedEnd=loadedRayEnd(level,from,to);
        if(loadedEnd.distanceToSqr(from)<1.0E-10)return Optional.empty();
        var hit=level.clip(new net.minecraft.world.level.ClipContext(from,loadedEnd,
                net.minecraft.world.level.ClipContext.Block.COLLIDER,net.minecraft.world.level.ClipContext.Fluid.NONE,p));
        return hit.getType()==net.minecraft.world.phys.HitResult.Type.MISS?Optional.empty():Optional.of(hit);
    }
    /** Clip the ray at the first unloaded voxel; a nearer loaded target remains usable. */
    static Vec3 loadedRayEnd(net.minecraft.server.level.ServerLevel level,Vec3 from,Vec3 to){
        double dx=to.x-from.x,dy=to.y-from.y,dz=to.z-from.z;
        int stepX=dx>0?1:dx<0?-1:0,stepY=dy>0?1:dy<0?-1:0,stepZ=dz>0?1:dz<0?-1:0;
        int x=net.minecraft.core.BlockPos.containing(from).getX(),y=net.minecraft.core.BlockPos.containing(from).getY(),z=net.minecraft.core.BlockPos.containing(from).getZ();
        var end=net.minecraft.core.BlockPos.containing(to);
        double deltaX=stepX==0?Double.POSITIVE_INFINITY:Math.abs(1/dx),deltaY=stepY==0?Double.POSITIVE_INFINITY:Math.abs(1/dy),deltaZ=stepZ==0?Double.POSITIVE_INFINITY:Math.abs(1/dz);
        double maxX=stepX>0?(x+1-from.x)/dx:stepX<0?(from.x-x)/-dx:Double.POSITIVE_INFINITY;
        double maxY=stepY>0?(y+1-from.y)/dy:stepY<0?(from.y-y)/-dy:Double.POSITIVE_INFINITY;
        double maxZ=stepZ>0?(z+1-from.z)/dz:stepZ<0?(from.z-z)/-dz:Double.POSITIVE_INFINITY;
        for(int visited=0;visited<512;visited++){
            var pos=new BlockPos(x,y,z);
            if(level.isOutsideBuildHeight(pos)||!level.hasChunkAt(pos))return from;
            if(x==end.getX()&&y==end.getY()&&z==end.getZ())return to;
            double next=Math.min(maxX,Math.min(maxY,maxZ));
            if(next>1)return to;
            if(maxX<=maxY&&maxX<=maxZ){x+=stepX;maxX+=deltaX;}
            else if(maxY<=maxZ){y+=stepY;maxY+=deltaY;}
            else {z+=stepZ;maxZ+=deltaZ;}
            var entered=new net.minecraft.core.BlockPos(x,y,z);
            if(level.isOutsideBuildHeight(entered)||!level.hasChunkAt(entered))return from.add(dx*Math.max(0,next-1.0E-7),dy*Math.max(0,next-1.0E-7),dz*Math.max(0,next-1.0E-7));
        }
        return to;
    }
    public static boolean use(ServerPlayer p,ItemStack tool,ArtifactKind kind,boolean secondary) {
        if(!ACTIVATING.add(p.getUUID()))return false;
        try{boolean success=activate(p,tool,kind,secondary);if(success&&!secondary)AbilityVfx.cast(p,ArtifactSkills.feedbackKind(tool,kind));return success;}finally{ACTIVATING.remove(p.getUUID());}
    }
    public static boolean useAlternate(ServerPlayer p,ItemStack tool,ArtifactKind kind) {
        if(!ACTIVATING.add(p.getUUID()))return false;
        try{boolean success=activateAlternate(p,tool,kind);if(success)AbilityVfx.cast(p,ArtifactSkills.feedbackKind(tool,kind),true);return success;}finally{ACTIVATING.remove(p.getUUID());}
    }
    private static boolean activateAlternate(ServerPlayer p,ItemStack tool,ArtifactKind kind){
        if(!kind.playable()||p.getMainHandItem()!=tool||tool.isEmpty()
                ||!(tool.getItem() instanceof ArtifactItem item)||item.kind!=kind)return false;
        var intent=ActivationIntent.capture(p,tool,kind);
        if(intent!=null&&!intent.valid())return false;
        if(!WorldSafety.allowed(p,kind,p.blockPosition())||p.getMainHandItem()!=tool||tool.isEmpty()||intent!=null&&!intent.valid())return false;
        var data=ArtifactState.of(p,kind);long now=ArtifactState.now(p),ready=data.getLong("alternateReady");
        int cooldown=Math.max(40,ArtifactConfig.COOLDOWN.get()*4);
        if(PersistedCooldown.active(now,ready,cooldown)){ArtifactFeedback.message(p,"alternate_cooldown",Math.max(1,(ready-now+19)/20));return false;}
        int cost=EnchantmentScaling.activationCost(tool,kind);
        if(!canSpendDurability(p,tool,cost))return false;
        if(!ArtifactSkills.use(p,tool,kind))return false;
        if(!p.isCreative())tool.hurtAndBreak(cost,p,who->who.broadcastBreakEvent(InteractionHand.MAIN_HAND));
        data.putLong("alternateReady",now+cooldown);p.getCooldowns().addCooldown(tool.getItem(),cooldown);
        return true;
    }
    private static boolean activate(ServerPlayer p,ItemStack tool,ArtifactKind kind,boolean secondary){
        if(!kind.playable()||p.getMainHandItem()!=tool||tool.isEmpty())return false;
        if(SignatureExcavation.handles(kind)&&(!(tool.getItem() instanceof ArtifactItem item)||item.kind!=kind))return false;
        if(secondary && WorkQueue.busy(p)) { WorkQueue.cancel(p);ArtifactFeedback.message(p,"cancelled");return true; }
        var intent=ActivationIntent.capture(p,tool,kind);
        if(intent!=null&&!intent.valid())return false;
        if(!WorldSafety.allowed(p,kind,p.blockPosition())||tool.isEmpty()||p.getMainHandItem()!=tool||intent!=null&&!intent.valid())return false;
        var data=ArtifactState.of(p,kind);
        long now=ArtifactState.now(p),ready=data.getLong("ready");
        if(PersistedCooldown.active(now,ready,Math.max(10,ArtifactConfig.COOLDOWN.get()))){ArtifactFeedback.message(p,"primary_cooldown",Math.max(1,(ready-now+19)/20));ArtifactFeedback.cue(p,"error");return false;}
        int cost=secondary?0:EnchantmentScaling.activationCost(tool,kind);
        if(!canSpendDurability(p,tool,cost))return false;
        boolean done=secondary?secondary(p,kind):primary(p,tool,kind);
        if(!done) { ArtifactFeedback.message(p,"no_target");return false; }
        int cooldown=secondary?10:ArtifactConfig.COOLDOWN.get();
        data.putLong("ready",ArtifactState.now(p)+cooldown);p.getCooldowns().addCooldown(tool.getItem(),cooldown);
        tool.hurtAndBreak(cost,p,who -> who.broadcastBreakEvent(InteractionHand.MAIN_HAND));
        ArtifactFeedback.sound(p,ArtifactSkills.feedbackKind(tool,kind));
        if(!secondary)MiningSignature.emit(p,ArtifactSkills.feedbackKind(tool,kind));return true;
    }
    /** Keep one durability point so an activation cannot destroy the pick before its scheduled job runs. */
    public static boolean canSpendDurability(ServerPlayer player,ItemStack tool,int cost){
        if(cost<0)throw new IllegalArgumentException("Negative activation cost");
        int remaining=Math.max(0,tool.getMaxDamage()-tool.getDamageValue());
        if(player.isCreative()||remaining>cost)return true;
        ArtifactFeedback.message(player,"insufficient_durability",cost+1,remaining);return false;
    }
    private static boolean secondary(ServerPlayer p,ArtifactKind kind) {
        switch(kind) {
            case PALIMPSEST -> ArtifactState.rotate(p,kind);
            case MERIDIAN, ATLAS -> ArtifactState.clearAnchors(p,kind);
            case INTERREGNUM -> DomainFields.stop(p);
            default -> ArtifactState.rotate(p,kind);
        }
        ArtifactFeedback.message(p,"mode",ArtifactState.mode(p,kind)+1);return true;
    }
    private static boolean stasisBarrier(ServerPlayer p,ItemStack tool){
        var context=HeldUtilityContext.capture(p,tool);
        int mode=tool.getItem() instanceof ArtifactItem item&&item.kind==ArtifactKind.WORLDBREAKER
                ?Math.floorMod(tool.getOrCreateTag().getInt("copiedMode"),2):ArtifactState.mode(p,ArtifactKind.INTERREGNUM);
        var aimed=mode==1?Optional.of(p.blockPosition()):target(p);
        if(aimed.isEmpty()||!WorldSafety.allowed(p,ArtifactKind.INTERREGNUM,aimed.get())||!context.valid())return false;
        int radius=mode==1?2:16;
        if(!DomainFields.start(p,tool,ArtifactKind.INTERREGNUM,aimed.get(),radius))return false;
        ArtifactFeedback.domain(p,ArtifactKind.INTERREGNUM,aimed.get(),radius,mode==1?2:radius/2);return true;
    }
    public static int radius(ServerPlayer p,ArtifactKind kind) { return ArtifactConfig.MAX_RADIUS.get(); }
    public static boolean primary(ServerPlayer p,ItemStack tool,ArtifactKind kind) {
        if(WorkQueue.busy(p)) return false;
        if(!kind.playable())return false;
        if(kind==ArtifactKind.SEAM_RIPPER)return DirectAbilities.activate(p,tool,kind);

        if(kind==ArtifactKind.WORLDBREAKER&&tool.hasTag()&&tool.getTag().contains("copiedSkill")){
            try{
                var copied=ArtifactKind.byId(tool.getTag().getString("copiedSkill"));
                if(copied==ArtifactKind.WORLDBREAKER)return false;
                if(!SignatureExcavation.handles(copied)&&ArtifactInteraction.regional(copied,ArtifactState.mode(p,copied)))
                    return ArtifactInteraction.use(p,tool,copied,false);
                return primary(p,tool,copied);
            }
            catch(IllegalArgumentException invalid){ArtifactFeedback.message(p,"copy_pick_first");return false;}
        }
        if(kind==ArtifactKind.ICARUS){
            var aimed=target(p);if(aimed.isEmpty())return false;
            var context=HeldUtilityContext.capture(p,tool);var at=aimed.get();
            if(!WorldSafety.allowed(p,kind,at)||!context.valid()||!p.serverLevel().hasChunkAt(at)
                    ||!NaturalExcavationProgram.eligible(p.serverLevel().getBlockState(at))||PlayerPlacedBlocks.get(p.serverLevel()).contains(at))return false;
            int wingMode=tool.getItem() instanceof ArtifactItem nativeTool&&nativeTool.kind==ArtifactKind.WORLDBREAKER
                    ?tool.getOrCreateTag().getInt("copiedMode"):ArtifactState.mode(p,kind);
            return WorkQueue.startRegion(p,tool,kind,new IcarianWingcut(at,p.getDirection(),wingMode==1));
        }
        // Stasis keeps its authored barrier/domain, not the generic line cut.
        if(kind==ArtifactKind.INTERREGNUM)return stasisBarrier(p,tool);
        if(kind==ArtifactKind.CHOIR)return ResonantFault.start(p,tool,ResonantFault.Form.FAN);
        if(SignatureExcavation.handles(kind))return SignatureExcavation.start(p,tool,kind,false);
        if(ConnectedExcavation.handles(kind))return ConnectedExcavation.start(p,tool,kind,false);
        if(kind==ArtifactKind.EXODIUM)return ExodiumMeteorShower.start(p,tool);
        if(kind==ArtifactKind.WORLDBREAKER&&ArtifactState.mode(p,kind)==0)return WorldbreakerCataclysm.start(p,tool);
        if(kind==ArtifactKind.WORLDBREAKER&&ArtifactState.mode(p,kind)==1)return WorldbreakerFaultCrown.start(p,tool);
        if(kind==ArtifactKind.WORLDBREAKER&&ArtifactState.mode(p,kind)==2)return WorldbreakerWorldSplit.start(p,tool);
        if(kind==ArtifactKind.WORLDBREAKER&&ArtifactState.mode(p,kind)==3)return WorldbreakerMantleDescent.start(p,tool);
        if(kind==ArtifactKind.WORLDBREAKER) {
            boolean started=MiningDesigns.drill(p,tool,kind);
            if(started&&(kind==ArtifactKind.ICARUS||ArtifactState.mode(p,kind)==3))p.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.SLOW_FALLING,40,0,false,false,true));
            return started;
        }
        if(kind==ArtifactKind.IRIDIUM) {
            var aimed=target(p);if(aimed.isEmpty())return false;
            var program=new OrefallProgram(aimed.get());if(!WorkQueue.startRegion(p,tool,kind,program))return false;
            ArtifactFeedback.message(p,"ore_harvest_started");return true;
        }
        if(kind==ArtifactKind.PALIMPSEST)return SolarRupture.start(p,tool,SolarRupture.Form.RAYS);
        if(kind==ArtifactKind.CHOIR)return ResonantFault.start(p,tool,ResonantFault.Form.FAN);
        if(kind==ArtifactKind.EVENTIDE){
            int mode=tool.getItem() instanceof ArtifactItem item&&item.kind==ArtifactKind.WORLDBREAKER?tool.getOrCreateTag().getInt("copiedMode"):ArtifactState.mode(p,kind);
            return EventideRupture.start(p,tool,mode==1?EventideRupture.Form.CRESCENT:EventideRupture.Form.ECLIPSE);
        }

        int stasisMode=kind==ArtifactKind.INTERREGNUM&&tool.getItem() instanceof ArtifactItem item&&item.kind==ArtifactKind.WORLDBREAKER
                ?Math.floorMod(tool.getOrCreateTag().getInt("copiedMode"),2):ArtifactState.mode(p,kind);
        var target=kind==ArtifactKind.INTERREGNUM&&stasisMode==1?Optional.of(p.blockPosition()):target(p);
        if(target.isEmpty() || !WorldSafety.allowed(p,kind,target.get())) return false;
        BlockPos center=target.get();
        int r=kind==ArtifactKind.WORLDLOOM?8:radius(p,kind);
        if(kind==ArtifactKind.INTERREGNUM) {
            int fieldRadius=stasisMode==1?2:16;
            if(!DomainFields.start(p,tool,kind,center,fieldRadius))return false;
            ArtifactFeedback.domain(p,kind,center,fieldRadius,stasisMode==1?2:fieldRadius/2);
            return true;
        }
        if(kind==ArtifactKind.AXIOM)return AxiomNullChamber.start(p,tool);
        if(kind==ArtifactKind.WORLDLOOM)return WorldloomQuarry.start(p,tool);
        if(kind==ArtifactKind.HELLSPEC)return HellspecInfernalRifts.start(p,tool);


        List<WorkStep> steps=List.of();
        boolean started=WorkQueue.start(p,tool,kind,steps);
        if(started) { if(kind!=ArtifactKind.AXIOM)ArtifactFeedback.preview(p,kind,steps);ArtifactFeedback.ring(p,kind,center,r);ArtifactFeedback.message(p,"queued",steps.size()); }
        return started;
    }
    public static List<WorkStep> echo(ServerPlayer p,BlockPos center) {
        var memories=ArtifactState.memories(p,ArtifactKind.CHOIR);var steps=new ArrayList<WorkStep>();
        if(memories.isEmpty()) return steps;
        BlockPos origin=memories.get(0).pos();
        int recordedHeading=Math.floorMod(ArtifactState.of(p,ArtifactKind.CHOIR).getInt("heading"),4);
        int turns=Math.floorMod(p.getDirection().get2DDataValue()-recordedHeading,4);
        for(var memory:memories) {
            BlockPos raw=memory.pos().subtract(origin);
            BlockPos offset=Geometry.rotate(raw,turns);
            if(offset.distSqr(BlockPos.ZERO)<=48*48) steps.add(new WorkStep.Mine(center.offset(offset),memory.state()));
        }
        return steps;
    }
    public static BlockState geologyMaterial(ServerPlayer p,int mode){
        return switch(Math.floorMod(mode,ArtifactInteraction.modeCount(ArtifactKind.CRUCIBLE))) {
            case 1 -> Blocks.DEEPSLATE.defaultBlockState();case 2 -> Blocks.GRANITE.defaultBlockState();case 3 -> Blocks.DIORITE.defaultBlockState();
            case 4 -> Blocks.ANDESITE.defaultBlockState();case 5 -> Blocks.DIRT.defaultBlockState();case 6 -> Blocks.BASALT.defaultBlockState();case 7 -> Blocks.OBSIDIAN.defaultBlockState();
            case 8 -> Blocks.CALCITE.defaultBlockState();case 9 -> Blocks.TUFF.defaultBlockState();case 10 -> Blocks.DRIPSTONE_BLOCK.defaultBlockState();case 11 -> Blocks.GRAVEL.defaultBlockState();
            default -> Blocks.STONE.defaultBlockState();
        };
    }
    private static boolean link(ServerPlayer p,ItemStack tool,ArtifactKind kind,BlockPos center) {
        var first=ArtifactState.anchor(p,kind,"a");
        if(first.isEmpty()) {
            ArtifactState.of(p,kind).putInt("heading",p.getDirection().get2DDataValue());ArtifactState.anchor(p,kind,"a",center);ArtifactFeedback.burst(p,kind,center,8);ArtifactFeedback.message(p,"anchor_a");return true;
        }
        if(kind==ArtifactKind.MERIDIAN) {
            if(first.get().equals(center)) return false;
            ArtifactState.of(p,kind).putInt("rotation",Math.floorMod(p.getDirection().get2DDataValue()-ArtifactState.of(p,kind).getInt("heading"),4));ArtifactState.anchor(p,kind,"b",center);ArtifactFeedback.trace(p,kind,first.get(),center);ArtifactFeedback.message(p,"linked");return true;
        }
        var delta=center.subtract(first.get());int r=4;
        if(Math.abs(delta.getX())<=2*r && Math.abs(delta.getY())<=2*r && Math.abs(delta.getZ())<=2*r) return false;
        var steps=new ArrayList<WorkStep>();
        for(var pos:Geometry.cube(first.get(),r,ArtifactConfig.JOB_LIMIT.get())) {
            var other=pos.offset(delta);
            if(!WorldSafety.allowed(p,kind,pos) || !WorldSafety.allowed(p,kind,other)) continue;
            var a=p.serverLevel().getBlockState(pos);var b=p.serverLevel().getBlockState(other);
            if((WorldSafety.inert(a) || WorldSafety.vacant(a)) && (WorldSafety.inert(b) || WorldSafety.vacant(b)) && a!=b) steps.add(new WorkStep.Exchange(pos,other,a,b));
        }
        boolean result=WorkQueue.start(p,tool,kind,steps);
        if(result) { ArtifactFeedback.trace(p,kind,first.get(),center);ArtifactState.clearAnchors(p,kind); }
        return result;
    }
    public static void mined(ServerPlayer p,ItemStack tool,ArtifactKind kind,BlockPos pos,BlockState state) {
        if(WorkQueue.running() || !p.serverLevel().getBlockState(pos).isAir()) return;
        DomainFields.feed(p,tool,pos,state);if(p.tickCount%3==0)ArtifactFeedback.burst(p,kind,pos,2);
        if(kind==ArtifactKind.MERIDIAN) {
            var a=ArtifactState.anchor(p,kind,"a");var b=ArtifactState.anchor(p,kind,"b");
            if(a.isPresent() && b.isPresent() && pos.distSqr(a.get())<=8*8) {
                var destination=b.get().offset(Geometry.rotate(pos.subtract(a.get()),ArtifactState.of(p,kind).getInt("rotation")));
                if(WorkQueue.append(p,tool,kind,new WorkStep.Mine(destination,state))) ArtifactFeedback.trace(p,kind,pos,destination);
            }
        }
    }
}
