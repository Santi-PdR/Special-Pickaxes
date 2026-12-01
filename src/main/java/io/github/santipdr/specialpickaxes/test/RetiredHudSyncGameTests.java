package io.github.santipdr.specialpickaxes.test;

import io.github.santipdr.specialpickaxes.SpecialPickaxes;
import io.github.santipdr.specialpickaxes.artifact.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.world.item.*;
import net.minecraftforge.gametest.*;
import java.util.List;
import static io.github.santipdr.specialpickaxes.test.SeismicReworkGameTests.player;

@GameTestHolder("specialpickaxes")
@PrefixGameTestTemplate(false)
public final class RetiredHudSyncGameTests {
    private static final List<String> KEYS=List.of("hudPrimary","hudAlternate","hudAlternateMax","hudStatus","hudPauseReason","hudCompleted","hudRecall","hudDomain","artifactWork","artifactMemory");
    private static void tick(net.minecraft.server.level.ServerPlayer p,ItemStack tool,int tick){p.tickCount=tick;((ArtifactItem)tool.getItem()).inventoryTick(tool,p.level(),p,0,true);}
    @GameTest(template="empty",batch="retired_hud_all_native")
    public static void elevenNativePicksRemoveOnlyObsoleteDisplayDataAndKeepStableToolSnapshots(GameTestHelper h){
        int checked=0;long time=h.getLevel().getGameTime();
        try{
            for(var kind:ArtifactKind.playableValues()){
                if(!SignatureExcavation.handles(kind))continue;
                var p=player(h,kind);var tool=p.getMainHandItem();var tag=tool.getOrCreateTag();for(var key:KEYS)tag.putString(key,"old HUD state");
                tag.putString("thirdPartyDisplay","preserve");tag.putBoolean("materialPouchEnabled",true);
                PickaxePouch.insert(tool,new ItemStack(Items.DIAMOND,53));var contents=tool.getTag().get("materialPouchV1").copy();
                var state=ArtifactState.of(p,kind);state.putLong("ready",time+10);state.putLong("alternateReady",time+40);
                tick(p,tool,20);var stable=tool.serializeNBT();
                h.getLevel().getServer().getWorldData().overworldData().setGameTime(time+10);tick(p,tool,30);
                h.assertTrue(tool.serializeNBT().equals(stable),"countdown alone no longer changes synchronized tool NBT "+kind);
                for(var key:KEYS)h.assertTrue(!tool.getTag().contains(key),"retired display field removed "+kind+" "+key);
                h.assertTrue(tool.getTag().getString("thirdPartyDisplay").equals("preserve")&&tool.getTag().get("materialPouchV1").equals(contents)&&PickaxePouch.amount(tool,0)==53,"foreign data and exact pouch contents retained "+kind);
                h.assertTrue(state.getLong("ready")==time+10&&state.getLong("alternateReady")==time+40,"cleanup never rewrites real cooldowns "+kind);
                MiningObservations.forget(p);checked++;
                h.getLevel().getServer().getWorldData().overworldData().setGameTime(time);
            }
        }finally{h.getLevel().getServer().getWorldData().overworldData().setGameTime(time);}
        h.assertTrue(checked==11,"all eleven redesigned native tools covered");h.succeed();
    }
    @GameTest(template="empty",batch="retired_hud_all_copies")
    public static void allWorldbreakerCopyChoicesSurviveRetiredDisplayCleanup(GameTestHelper h){
        int checked=0;
        for(var source:ArtifactKind.playableValues()){
            if(source==ArtifactKind.WORLDBREAKER)continue;
            var p=player(h,ArtifactKind.WORLDBREAKER);var tool=p.getMainHandItem();tool.getOrCreateTag().putString("copiedSkill",source.id);tool.getOrCreateTag().putInt("copiedMode",1);
            tool.getOrCreateTag().putInt("hudAlternate",99);tick(p,tool,20);
            h.assertTrue(!tool.getTag().contains("hudAlternate")&&tool.getTag().getString("copiedSkill").equals(source.id)&&tool.getTag().getInt("copiedMode")==1%ArtifactInteraction.modeCount(source),"display cleanup preserves chosen copy source and its normalized mode "+source);
            h.assertTrue(ArtifactTooltips.abilityKind(tool,ArtifactKind.WORLDBREAKER)==source,"manual still resolves live copy after cleanup "+source);
            MiningObservations.forget(p);checked++;
        }
        h.assertTrue(checked==12,"all nonrecursive copy choices covered");h.succeed();
    }
    @GameTest(template="empty",batch="retired_hud_original_telemetry")
    public static void protectedIridiumAndStrataKeepTheirExistingTelemetryAndCooldowns(GameTestHelper h){
        for(var kind:new ArtifactKind[]{ArtifactKind.IRIDIUM,ArtifactKind.SEAM_RIPPER}){
            var p=player(h,kind);var tool=p.getMainHandItem();var state=ArtifactState.of(p,kind);long now=ArtifactState.now(p);
            state.putLong("ready",now+8);state.putLong("alternateReady",now+35);tick(p,tool,20);
            h.assertTrue(tool.getTag().getInt("hudPrimary")==8&&tool.getTag().getInt("hudAlternate")==35&&tool.getTag().getString("hudStatus").equals("idle"),"protected native telemetry retains its existing behavior "+kind);
            MiningObservations.forget(p);
        }h.succeed();
    }
}
