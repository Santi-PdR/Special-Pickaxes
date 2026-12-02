package io.github.santipdr.specialpickaxes.artifact;

import net.minecraft.core.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import java.util.*;

/** Bounded, source-specific held cuts. Every inspected cell shares the existing queue budget. */
public final class SignatureExcavation implements WorkProgram {
    private static final boolean PROFILE=Boolean.getBoolean("specialpickaxes.profileMining");
    private long transactionNanos,maxTransactionNanos;
    private int inspected,harvested;
    private boolean reported;
    private static final Set<UUID> STARTING=new HashSet<>();
    private final List<BlockPos> cells;
    private int index,settled;
    private final ArrayDeque<BlockPos> cleared=new ArrayDeque<>();
    private long now,settleUntil=Long.MIN_VALUE;
    private final long deadline;
    private SignatureExcavation(List<BlockPos> cells,long now){this.cells=cells;this.now=now;deadline=now+160;}
    public static boolean handles(ArtifactKind kind){return switch(kind){
        case PALIMPSEST,CHOIR,EVENTIDE,CRUCIBLE,INTERREGNUM,WORLDLOOM,ICARUS,AXIOM,EXODIUM,HELLSPEC,WORLDBREAKER->true;
        default->false;
    };}
    private record ShapeKey(Direction facing,ArtifactKind kind,boolean alternate){}
    // Only 11 sources x 6 directions x 2 variants. No positions, worlds, players,
    // config or mutable cursor are retained; values are immutable relative cells.
    private static final Map<ShapeKey,List<BlockPos>> FOOTPRINTS=createFootprints();
    private static Map<ShapeKey,List<BlockPos>> createFootprints(){
        var shapes=new HashMap<ShapeKey,List<BlockPos>>();
        for(var kind:ArtifactKind.values())if(handles(kind))for(var facing:Direction.values())
            for(boolean alternate:new boolean[]{false,true})
                shapes.put(new ShapeKey(facing,kind,alternate),buildFootprint(BlockPos.ZERO,facing,kind,alternate));
        return Map.copyOf(shapes);
    }
    public static List<BlockPos> footprint(BlockPos seed,Direction facing,ArtifactKind kind,boolean alternate){
        var offsets=FOOTPRINTS.get(new ShapeKey(facing,kind,alternate));
        // Preserve the compatibility behavior for sources outside the redesign.
        if(offsets==null)return buildFootprint(seed,facing,kind,alternate);
        var result=new ArrayList<BlockPos>(offsets.size());
        for(var offset:offsets)result.add(seed.offset(offset).immutable());
        return List.copyOf(result);
    }
    private static List<BlockPos> buildFootprint(BlockPos seed,Direction facing,ArtifactKind kind,boolean alternate){
        var normal=facing;var side=normal.getAxis()==Direction.Axis.Y?Direction.EAST:normal.getClockWise();
        var up=normal.getAxis()==Direction.Axis.Y?Direction.SOUTH:Direction.UP;
        int width=switch(kind){case PALIMPSEST->4;case EVENTIDE,WORLDLOOM->5;case CHOIR->3;default->2;};
        int height=switch(kind){case HELLSPEC->4;case EXODIUM->5;case PALIMPSEST->3;default->2;};
        int depth=switch(kind){case AXIOM->8;case INTERREGNUM->12;case CRUCIBLE->4;case HELLSPEC->3;case WORLDBREAKER->4;default->2;};
        if(alternate){width++;depth++;}
        var result=new ArrayList<BlockPos>();result.add(seed.immutable());
        for(int d=0;d<depth;d++)for(int y=-height;y<=height;y++)for(int x=-width;x<=width;x++){
            boolean include=switch(kind){
                case PALIMPSEST->d==0; // Broad single surface.
                case CHOIR->(x==0||y==0)&&d<2; // Orthogonal fracture, never a remote ring.
                case EVENTIDE->Math.abs(x)+Math.abs(y)<=width-d; // Tapered fan.
                case CRUCIBLE->Math.abs(x)<=d+1&&Math.abs(y)<=d+1; // Expanding causal wedge.
                case INTERREGNUM->x==0&&y==0; // Surgical single line, no invisible field.
                case ICARUS->y==0&&(d==0||Math.abs(x)>=1); // Horizontal wing clearance.
                case WORLDLOOM->y<=0&&d<2; // Downward terrace.
                case AXIOM->Math.abs(x)+Math.abs(y)<=1; // Narrow deep core.
                case EXODIUM->y>=0&&Math.abs(x)<=2; // Roof dismantling.
                case HELLSPEC->Math.abs(x)<=1; // Tall compact hard-rock cut.
                case WORLDBREAKER->x*x+y*y+d*d<=16; // Compact breaching mass.
                default->false;
            };
            if(include&&(d!=0||x!=0||y!=0))result.add(seed.relative(normal,d).relative(side,x).relative(up,y));
        }
        Comparator<BlockPos> order=switch(kind){
            case EXODIUM->Comparator.comparingInt((BlockPos p)->p.getY()).reversed().thenComparingDouble(p->p.distSqr(seed));
            case WORLDLOOM->Comparator.comparingInt((BlockPos p)->p.getY()).thenComparingDouble(p->p.distSqr(seed));
            default->Comparator.comparingDouble(p->p.distSqr(seed));
        };
        result.subList(1,result.size()).sort(order);
        return List.copyOf(result.subList(0,Math.min(alternate?384:256,result.size())));
    }
    public static boolean start(ServerPlayer p,ItemStack tool,ArtifactKind kind,boolean alternate){
        if(!STARTING.add(p.getUUID()))return false;
        try{return startOnce(p,tool,kind,alternate);}finally{STARTING.remove(p.getUUID());}
    }
    private static boolean startOnce(ServerPlayer p,ItemStack tool,ArtifactKind kind,boolean alternate){
        if(!handles(kind)||WorkQueue.busy(p)||p.getMainHandItem()!=tool||tool.isEmpty()
                ||!(tool.getItem() instanceof ArtifactItem item)||ArtifactSkills.feedbackKind(tool,item.kind)!=kind)return false;
        var context=HeldUtilityContext.capture(p,tool);var aim=p.getLookAngle();var target=ConnectedExcavation.closeTarget(p);if(target.isEmpty())return false;var at=target.get();
        if(!WorldSafety.harvestable(p,tool,at)||!NaturalExcavationProgram.eligible(p.serverLevel().getBlockState(at))||PlayerPlacedBlocks.get(p.serverLevel()).contains(at))return false;
        if(!WorldSafety.allowed(p,kind,at)||!context.valid()||!p.getLookAngle().equals(aim)||!WorldSafety.harvestable(p,tool,at)
                ||!NaturalExcavationProgram.eligible(p.serverLevel().getBlockState(at))||PlayerPlacedBlocks.get(p.serverLevel()).contains(at))return false;
        var plan=footprint(at,Direction.getNearest(aim.x,aim.y,aim.z),kind,alternate);
        plan=plan.subList(0,Math.min(plan.size(),ArtifactConfig.JOB_LIMIT.get()));
        if(!WorkQueue.startRegion(p,tool,kind,new SignatureExcavation(List.copyOf(plan),ArtifactState.now(p))))return false;
        ArtifactInteraction.clear(p);tool.getOrCreateTag().putString("artifactStatus","idle");return true;
    }
    public int remaining(){return done()?0:Math.max(1,cells.size()-index);}
    public boolean done(){return now>=deadline||index>=cells.size()&&(cleared.isEmpty()||settled>=64||settleUntil!=Long.MIN_VALUE&&now>=settleUntil);}
    public boolean awaiting(){return false;}
    public boolean executing(){return true;}
    public void confirm(){}
    public boolean loaded(ServerPlayer p){return true;}
    public boolean reportPartial(){return false;}
    public int attemptsPerTick(ItemStack tool){
        // Never spend the unused tail of the initial-cut allowance rechecking the
        // freshly cleared cells. Settling begins on the next scheduler turn.
        return index<cells.size()?Math.min(16,cells.size()-index):Math.min(16,Math.max(1,cleared.size()));
    }
    public WorkStep next(ServerPlayer p){
        now=ArtifactState.now(p);boolean revisit=index>=cells.size();
        if(revisit&&settleUntil==Long.MIN_VALUE)settleUntil=Math.min(deadline,now+40);
        var at=revisit?cleared.removeFirst():cells.get(index++);
        if(revisit)cleared.addLast(at);
        return new WorkStep(){
            public BlockPos pos(){return at;}
            public boolean apply(ServerPlayer actor,ItemStack tool,ArtifactKind kind){
                now=ArtifactState.now(actor);
                if(now>=deadline||revisit&&now>=settleUntil||!actor.serverLevel().hasChunkAt(at))return false;
                var state=actor.serverLevel().getBlockState(at);
                long start=PROFILE?System.nanoTime():0;
                boolean mined;
                try{mined=NaturalExcavationProgram.eligible(state)&&WorldSafety.mineNaturalQueued(actor,tool,kind,at,state);}
                finally{if(PROFILE){long elapsed=System.nanoTime()-start;transactionNanos+=elapsed;maxTransactionNanos=Math.max(maxTransactionNanos,elapsed);inspected++;}}
                if(PROFILE&&mined)harvested++;
                if(mined){if(revisit)settled++;else cleared.addLast(at);}
                return mined;
            }
        };
    }
    @Override public void reportProgress(ServerPlayer player){
        if(PROFILE&&done()&&!reported){
            reported=true;
            com.mojang.logging.LogUtils.getLogger().info("SIGNATURE_PROFILE cells={} inspections={} harvested={} transaction_ms={} max_transaction_ms={} pouch={}",cells.size(),inspected,harvested,transactionNanos/1_000_000D,maxTransactionNanos/1_000_000D,player.getMainHandItem().hasTag()&&player.getMainHandItem().getTag().getBoolean("materialPouchEnabled"));
        }
    }

}
