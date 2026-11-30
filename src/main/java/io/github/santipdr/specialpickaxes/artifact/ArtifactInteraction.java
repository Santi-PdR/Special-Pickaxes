package io.github.santipdr.specialpickaxes.artifact;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import java.util.*;

/** Region selections are owned by one exact stack and mode. */
public final class ArtifactInteraction {
    private static final class Selection {
        final ItemStack tool;final ArtifactKind kind;final String dimension;final int mode;final long started;final long expires;
        final List<BlockPos> points=new ArrayList<>(2);boolean submitted;
        Selection(ServerPlayer p,ItemStack t,ArtifactKind k){tool=t;kind=k;mode=selectedMode(p,t,k);dimension=ArtifactState.dimension(p);started=ArtifactState.now(p);expires=started+12000;}
    }
    private static final Map<UUID,Selection> SELECTED=new HashMap<>();
    private ArtifactInteraction(){}
    public static boolean regional(ArtifactKind k){return k==ArtifactKind.CRUCIBLE;}
    public static boolean regional(ArtifactKind k,int mode){return k==ArtifactKind.CRUCIBLE||k==ArtifactKind.WORLDBREAKER&&mode==5;}
    /** Compatibility API returns a defensive copy; callers cannot edit the shared catalog. */
    public static String[] modes(ArtifactKind k){return ArtifactModeCatalog.keys(k).toArray(String[]::new);}
    /** Only authored variants remain live; old material/cut catalogs are data compatibility, not controls. */
    public static boolean hasLiveModes(ArtifactKind kind){
        return kind==ArtifactKind.ICARUS||kind==ArtifactKind.INTERREGNUM
                ||!SignatureExcavation.handles(kind)&&modeCount(kind)>1;
    }
    public static int modeCount(ArtifactKind k){return ArtifactModeCatalog.keys(k).size();}
    public static String modeKey(ArtifactKind k,int mode){
        var keys=ArtifactModeCatalog.keys(k);return keys.get(Math.floorMod(mode,keys.size()));
    }
    private static void resetDisplay(Selection selection){if(selection!=null&&!selection.tool.isEmpty())selection.tool.getOrCreateTag().putString("artifactStatus","idle");}
    public static void clear(ServerPlayer p){resetDisplay(SELECTED.remove(p.getUUID()));}
    public static void clear(){SELECTED.values().forEach(ArtifactInteraction::resetDisplay);SELECTED.clear();}
    private static int selectedMode(ServerPlayer p,ItemStack tool,ArtifactKind kind){
        if(tool.getItem() instanceof ArtifactItem item&&item.kind==ArtifactKind.WORLDBREAKER&&tool.hasTag()
                &&tool.getTag().getString("copiedSkill").equals(kind.id))return Math.floorMod(tool.getTag().getInt("copiedMode"),modeCount(kind));
        return ArtifactState.mode(p,kind);
    }
    private static boolean valid(ServerPlayer p,Selection s){return p.isAlive()&&!p.isRemoved()&&p.getMainHandItem()==s.tool&&selectedMode(p,s.tool,s.kind)==s.mode&&ArtifactState.dimension(p).equals(s.dimension)&&ArtifactState.now(p)>=s.started&&(ArtifactState.now(p)<=s.expires||WorkQueue.busy(p));}
    private static Selection selection(ServerPlayer p){var s=SELECTED.get(p.getUUID());if(s!=null&&!valid(p,s)){clear(p);return null;}return s;}
    public static boolean selecting(ServerPlayer p){return selection(p)!=null;}
    public static int cornerCount(ServerPlayer p){var s=selection(p);return s==null?0:s.points.size();}
    public static boolean left(ServerPlayer p,BlockPos pos,boolean ignoredShift){
        var s=selection(p);if(s==null)return false;
        // Consume even invalid/duplicate clicks: never fall through to normal mining while selecting.
        if(s.submitted||s.points.size()==2)return true;
        if(s.points.contains(pos)){ArtifactFeedback.message(p,"duplicate_corner");return true;}
        if(!WorldSafety.allowed(p,s.kind,pos)||selection(p)!=s||p.distanceToSqr(net.minecraft.world.phys.Vec3.atCenterOf(pos))>32*32){ArtifactFeedback.message(p,"selection_invalid");return true;}
        s.points.add(pos.immutable());ArtifactFeedback.cue(p,"select");ArtifactFeedback.message(p,"corner",s.points.size());display(p,s.tool,s.kind);return true;
    }
    public static void analyzeComplete(ServerPlayer p){
        var s=selection(p);if(s==null||s.submitted||s.points.size()!=2||WorkQueue.busy(p))return;
        try{
            var volume=new SelectionVolume(s.points.get(0),s.points.get(1));
            long snapshotBytes=RegionWork.snapshotMemoryBytesFor((int)volume.size(),net.minecraft.world.level.block.Block.BLOCK_STATE_REGISTRY.size(),false);
            if(!WorkQueue.regionSnapshotBudgetAllows(p,snapshotBytes))return;
            var material=net.minecraft.world.level.block.Blocks.STONE.defaultBlockState();
            var program=new RegionWork(volume,null,SelectionVolume.Transform.IDENTITY,s.kind,s.mode,material);
            if(WorkQueue.startRegion(p,s.tool,s.kind,program)){s.submitted=true;ArtifactFeedback.message(p,"selection_ready");}
        }catch(IllegalArgumentException invalid){ArtifactFeedback.message(p,"selection_invalid");}
    }
    public static boolean use(ServerPlayer p,ItemStack tool,ArtifactKind kind,boolean secondary){
        if(!kind.playable()||p.getMainHandItem()!=tool||tool.isEmpty()
                ||!WorldSafety.allowed(p,kind,p.blockPosition())||p.getMainHandItem()!=tool||tool.isEmpty())return false;
        if(secondary){WorkQueue.cancel(p);DomainFields.stop(p);clear(p);return true;}
        if(!regional(kind,ArtifactState.mode(p,kind)))return ArtifactActions.use(p,tool,kind,false);
        if(WorkQueue.busy(p))return false;
        var selected=selection(p);
        if(selected==null){SELECTED.put(p.getUUID(),new Selection(p,tool,kind));ArtifactFeedback.message(p,"armed");display(p,tool,kind);return true;}
        if(selected.points.size()<2){ArtifactFeedback.message(p,"need_corners",selected.points.size(),2);return true;}
        analyzeComplete(p);display(p,tool,kind);return true;
    }
    public static void display(ServerPlayer p,ItemStack tool,ArtifactKind kind){
        var s=selection(p);String status=WorkQueue.busy(p)?WorkQueue.status(p):s!=null?"selecting":DomainFields.active(p)?"domain":"idle";
        var tag=tool.getOrCreateTag();if(!status.equals(tag.getString("artifactStatus"))&&status.equals("ready")){p.displayClientMessage(Component.translatable("status.specialpickaxes.ready"),true);ArtifactFeedback.cue(p,"select");}
        ArtifactKind shownKind=kind;int shownMode=ArtifactState.mode(p,kind);
        if(kind==ArtifactKind.WORLDBREAKER&&tag.contains("copiedSkill"))try{
            var copied=ArtifactKind.byId(tag.getString("copiedSkill"));
            if(copied!=ArtifactKind.WORLDBREAKER){shownKind=copied;shownMode=selectedMode(p,tool,copied);tag.putInt("copiedMode",shownMode);}
        }catch(IllegalArgumentException invalid){tag.remove("copiedSkill");tag.remove("copiedMode");}
        tag.putString("artifactStatus",status);tag.putInt("artifactProgress",WorkQueue.completed(p));tag.putString("artifactModeName",modeKey(shownKind,shownMode));
        for(int i=0;i<4;i++)tag.remove("selection"+i);tag.remove("selectionDimension");tag.remove("artifactSource");tag.remove("artifactTarget");tag.remove("artifactTransform");
        if(s!=null){tag.putString("selectionDimension",s.dimension);for(int i=0;i<s.points.size();i++)tag.putLong("selection"+i,s.points.get(i).asLong());
            if(s.points.size()==2)ArtifactFeedback.box(p,kind,new SelectionVolume(s.points.get(0),s.points.get(1)),false);
        }
    }
}
