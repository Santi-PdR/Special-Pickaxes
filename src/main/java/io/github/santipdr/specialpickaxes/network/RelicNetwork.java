package io.github.santipdr.specialpickaxes.network;

import io.github.santipdr.specialpickaxes.artifact.*;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.network.*;

/** One bounded intent packet; all authority stays on the server thread. */
public final class RelicNetwork {
    private static final String VERSION="12";
    public static final net.minecraftforge.network.simple.SimpleChannel CHANNEL=NetworkRegistry.newSimpleChannel(new ResourceLocation("specialpickaxes","controls"),()->VERSION,VERSION::equals,VERSION::equals);
    public record Intent(ArtifactKind kind,RelicControl.Action action,long sequence,java.util.UUID toolIdentity){}
    public record CopyChoice(ArtifactKind source,long sequence,java.util.UUID toolIdentity){}
    private static final java.util.Map<java.util.UUID,Long> SEEN=new java.util.HashMap<>();
    public static boolean accept(net.minecraft.server.level.ServerPlayer p,Intent intent){
        boolean smoke=Boolean.getBoolean("specialpickaxes.clientSmoke");
        if(intent.sequence()<=0||intent.sequence()<=SEEN.getOrDefault(p.getUUID(),0L)){
            if(smoke)com.mojang.logging.LogUtils.getLogger().info("CLIENT_INPUT_SERVER_REJECT_SEQUENCE_{} seq={}",intent.action(),intent.sequence());
            return false;
        }
        SEEN.put(p.getUUID(),intent.sequence());
        if(intent.action()==RelicControl.Action.CURIO_ACTIVATE){
            var equipped=CuriosCompat.findFresh(p);if(equipped==null)return false;
            var stack=equipped.stack();
            if(!(stack.getItem() instanceof ArtifactItem item)||item.kind!=intent.kind()
                    ||!stack.hasTag()||!stack.getTag().hasUUID("controlIdentity")||!stack.getTag().getUUID("controlIdentity").equals(intent.toolIdentity()))return false;
            return CuriosEffectActive.activate(p,stack,()->CuriosCompat.pickInSlotFresh(p,equipped.slot()));
        }
        var tool=p.getMainHandItem();
        boolean identity=tool.hasTag()&&tool.getTag().hasUUID("controlIdentity")&&tool.getTag().getUUID("controlIdentity").equals(intent.toolIdentity());
        if(!identity){
            if(smoke)com.mojang.logging.LogUtils.getLogger().info("CLIENT_INPUT_SERVER_REJECT_IDENTITY_{} item={}",intent.action(),tool.getItem());
            return false;
        }
        boolean accepted=RelicControl.execute(p,intent.kind(),intent.action());
        if(smoke)com.mojang.logging.LogUtils.getLogger().info("CLIENT_INPUT_SERVER_RESULT_{} accepted={}",intent.action(),accepted);
        return accepted;
    }
    private static final java.util.Set<java.util.UUID> CHOOSING_COPY=new java.util.HashSet<>();
    public static boolean acceptCopy(net.minecraft.server.level.ServerPlayer p,CopyChoice choice){
        if(!CHOOSING_COPY.add(p.getUUID()))return false;
        try{return acceptCopyOnce(p,choice);}finally{CHOOSING_COPY.remove(p.getUUID());}
    }
    private static boolean acceptCopyOnce(net.minecraft.server.level.ServerPlayer p,CopyChoice choice){
        if(p.isRemoved()||!p.isAlive()||p.isSpectator())return false;
        if(choice.sequence()<=0||choice.sequence()<=SEEN.getOrDefault(p.getUUID(),0L))return false;
        SEEN.put(p.getUUID(),choice.sequence());var tool=p.getMainHandItem();
        if(!(tool.getItem() instanceof ArtifactItem item)||item.kind!=ArtifactKind.WORLDBREAKER)return false;
        if(!tool.hasTag()||!tool.getTag().hasUUID("controlIdentity")||!tool.getTag().getUUID("controlIdentity").equals(choice.toolIdentity()))return false;
        if(WorkQueue.busy(p)||ArtifactInteraction.selecting(p)){ArtifactFeedback.message(p,"copy_busy");return false;}
        // Selecting a new Worldbreaker source must release persistent copied work.
        // Flight stop deliberately keeps the independent landing guard. Validate first: an
        // invalid choice must not cancel an otherwise legitimate active spell.
        if(!choice.source().playable())return false;
        var level=p.serverLevel();var origin=p.position();
        boolean hadCopy=tool.getTag().contains("copiedSkill");String oldCopy=tool.getTag().getString("copiedSkill");int oldMode=tool.getTag().getInt("copiedMode");
        DropRecall.stop(p);IcarianFlight.stop(p);ExodiumJudgment.stop(p);DomainFields.stop(p);
        // Releasing Stasis may invoke native effect-removal callbacks. Never
        // overwrite equipment/source or external movement changed by those hooks.
        if(!p.isAlive()||p.isRemoved()||p.isSpectator()||p.serverLevel()!=level||!p.position().equals(origin)
                ||p.getMainHandItem()!=tool||tool.isEmpty()||!tool.hasTag()
                ||!tool.getTag().hasUUID("controlIdentity")||!tool.getTag().getUUID("controlIdentity").equals(choice.toolIdentity())
                ||hadCopy!=tool.getTag().contains("copiedSkill")||!oldCopy.equals(tool.getTag().getString("copiedSkill"))||oldMode!=tool.getTag().getInt("copiedMode"))return false;
        if(choice.source()==ArtifactKind.WORLDBREAKER){
            tool.getOrCreateTag().remove("copiedSkill");tool.getOrCreateTag().remove("copiedMode");
            ArtifactFeedback.message(p,"copy_native");return true;
        }
        tool.getOrCreateTag().putString("copiedSkill",choice.source().id);
        tool.getOrCreateTag().putInt("copiedMode",ArtifactState.mode(p,choice.source()));
        ArtifactFeedback.message(p,"copied_skill",net.minecraft.network.chat.Component.translatable("item.specialpickaxes."+choice.source().id));return true;
    }
    public static void chooseCopy(ArtifactKind source,long sequence,java.util.UUID identity){CHANNEL.sendToServer(new CopyChoice(source,sequence,identity));}
    public static void showStasisBoundary(ServerPlayer owner,BlockPos center,int radius,int halfHeight){
        sendStasisBoundary(owner,center,radius,halfHeight,true);
    }
    public static void clearStasisBoundary(ServerPlayer owner,BlockPos center,int radius,int halfHeight,net.minecraft.resources.ResourceKey<net.minecraft.world.level.Level> dimension){
        sendStasisBoundary(owner,center,radius,halfHeight,dimension,false);
    }
    private static void sendStasisBoundary(ServerPlayer owner,BlockPos center,int radius,int halfHeight,boolean visible){
        sendStasisBoundary(owner,center,radius,halfHeight,owner.serverLevel().dimension(),visible);
    }
    private static void sendStasisBoundary(ServerPlayer owner,BlockPos center,int radius,int halfHeight,
                                           net.minecraft.resources.ResourceKey<net.minecraft.world.level.Level> dimension,boolean visible){
        int remaining=visible?DomainFields.remainingStasisTicks(owner):0;
        if(visible&&remaining<=0)return;
        var message=new StasisBoundaryMessage(owner.getUUID(),dimension.location().toString(),center.asLong(),radius,halfHeight,
                visible,remaining,Math.max(remaining,ArtifactConfig.FIELD_TIME.get()));
        for(var viewer:owner.serverLevel().players()){
            if(viewer==owner||viewer.distanceToSqr(net.minecraft.world.phys.Vec3.atCenterOf(center))<=(48D+radius)*(48D+radius))
                CHANNEL.send(PacketDistributor.PLAYER.with(()->viewer),message);
        }
    }
    public static void forget(net.minecraft.server.level.ServerPlayer p){SEEN.remove(p.getUUID());AbilityVfx.forget(p);}
    public static void clear(){SEEN.clear();AbilityVfx.clear();}
    public static void register(){
        CHANNEL.messageBuilder(Intent.class,0,NetworkDirection.PLAY_TO_SERVER)
            .encoder((m,b)->{b.writeEnum(m.kind());b.writeEnum(m.action());b.writeVarLong(m.sequence());b.writeUUID(m.toolIdentity());})
            .decoder(b->new Intent(b.readEnum(ArtifactKind.class),b.readEnum(RelicControl.Action.class),b.readVarLong(),b.readUUID()))
            .consumerMainThread((m,c)->{var p=c.get().getSender();if(p!=null)accept(p,m);c.get().setPacketHandled(true);}).add();
        CHANNEL.messageBuilder(CopyChoice.class,1,NetworkDirection.PLAY_TO_SERVER)
            .encoder((m,b)->{b.writeEnum(m.source());b.writeVarLong(m.sequence());b.writeUUID(m.toolIdentity());})
            .decoder(b->new CopyChoice(b.readEnum(ArtifactKind.class),b.readVarLong(),b.readUUID()))
            .consumerMainThread((m,c)->{var p=c.get().getSender();if(p!=null)acceptCopy(p,m);c.get().setPacketHandled(true);}).add();
        CHANNEL.messageBuilder(StasisBoundaryMessage.class,2,NetworkDirection.PLAY_TO_CLIENT)
            .encoder(StasisBoundaryCodec::encode)
            .decoder(StasisBoundaryCodec::decode)
            .consumerMainThread((m,c)->{net.minecraftforge.fml.DistExecutor.unsafeRunWhenOn(Dist.CLIENT,()->()->io.github.santipdr.specialpickaxes.client.StasisBoundaryClient.receive(m));c.get().setPacketHandled(true);}).add();
    }
}
