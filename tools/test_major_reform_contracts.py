"""User-directed invariants of the major reform, not claims of completed ability work."""
import hashlib
import json
from pathlib import Path
import unittest

ROOT = Path(__file__).resolve().parents[1]
LANG = ROOT / 'src/main/resources/assets/specialpickaxes/lang'

class MajorReformContracts(unittest.TestCase):
    def test_manual_break_continuity_ignores_only_owned_non_gameplay_metadata(self):
        source = (ROOT/'src/main/java/io/github/santipdr/specialpickaxes/artifact/ArtifactItem.java').read_text()
        fields = source[source.index('NON_MINING_FIELDS='):source.index('/** Ability loot/progress sync')]
        for expected in ('"materialPouchV1"', '"artifactProgress"', '"artifactStatus"'):
            self.assertIn(expected, fields)
        for protected in ('"Enchantments"', '"controlIdentity"', '"copiedSkill"', '"copiedMode"', '"artifactMode"'):
            self.assertNotIn(protected, fields)
        method = source[source.index('boolean shouldCauseBlockBreakReset'):source.index('@Override public boolean isFoil')]
        self.assertIn('!SignatureExcavation.handles(kind)', method)
        self.assertIn('super.shouldCauseBlockBreakReset(oldStack,newStack)', method)
        self.assertNotIn('.copy()', method)
        self.assertNotIn('serializeNBT', method)
        self.assertNotIn('PickaxePouch.', method)

    def test_retired_hud_fields_are_not_rewritten_for_redesigned_tools(self):
        item = (ROOT/'src/main/java/io/github/santipdr/specialpickaxes/artifact/ArtifactItem.java').read_text()
        start = item.index('if(SignatureExcavation.handles(kind)){', item.index('void inventoryTick'))
        end = item.index('}else{', start)
        self.assertIn('RETIRED_HUD_FIELDS.forEach(tag::remove)', item[start:end])
        self.assertNotIn('putInt("hud', item[start:end])
        self.assertIn('tag.putInt("hudPrimary"', item[end:])
        self.assertIn('tag.putInt("artifactActivationCost"', item)
        self.assertIn('tag.putInt("artifactCooldown"', item)
        self.assertIn('ArtifactInteraction.display(p,tool,kind)', item)

    def test_approved_item_art_and_protected_mechanics_are_byte_identical(self):
        frozen = json.loads((ROOT/'docs/mining-rework/REFORM-6-FROZEN.json').read_text())
        for name, digest in frozen['sha256'].items():
            with self.subTest(path=name):
                self.assertEqual(hashlib.sha256((ROOT/name).read_bytes()).hexdigest(), digest)

    def test_uruguay_has_a_complete_spanish_translation_and_all_locales_match_keys(self):
        es = json.loads((LANG/'es_es.json').read_text())
        uy = json.loads((LANG/'es_uy.json').read_text())
        en = json.loads((LANG/'en_us.json').read_text())
        self.assertEqual(es, uy)
        self.assertEqual(set(es), set(en))

    def test_failure_feedback_is_short_in_all_supported_locales(self):
        for locale in ('en_us','es_es','es_uy'):
            data = json.loads((LANG/(locale+'.json')).read_text())
            for key in ('cancelled','no_target','alternate_no_target','selection_invalid','chunk_pause','drop_pause','region_memory_limit','crucible_no_change'):
                with self.subTest(locale=locale,key=key):
                    self.assertLessEqual(len(data['message.specialpickaxes.'+key]), 42)

    def test_no_world_hud_renderer_is_registered(self):
        source = (ROOT/'src/main/java/io/github/santipdr/specialpickaxes/client/ArtifactHud.java').read_text()
        self.assertNotIn('void overlay(', source)
        self.assertNotIn('void bar(', source)
        self.assertNotIn('RenderGuiOverlayEvent.Post event', source)

    def test_manual_has_explicit_curios_content_and_real_item_render(self):
        source = (ROOT/'src/main/java/io/github/santipdr/specialpickaxes/client/ArtifactManualScreen.java').read_text()
        self.assertIn('"curios.detail.specialpickaxes."+kind.id', source)
        self.assertIn('g.renderItem(shownIcon,0,0)', source)
        self.assertIn('case "screen.specialpickaxes.curios"->"03"', source)
        self.assertIn('default->"04"', source)

    def test_new_icarus_entrypoints_never_reference_legacy_lift_or_relocation(self):
        base = ROOT/'src/main/java/io/github/santipdr/specialpickaxes/artifact'
        for filename in ('IcarianFlight.java','IcarianWingcut.java'):
            source=(base/filename).read_text()
            for forbidden in ('.teleport(','.setPos(', 'WorldSafety.move(', 'new WorkStep.Move('):
                self.assertNotIn(forbidden,source)
        techniques=(base/'ArtifactTechniques.java').read_text()
        self.assertIn('case ICARUS -> IcarianFlight.start(player,tool)',techniques)
        self.assertNotIn('new IcarianLiftProgram',techniques)

    def test_icarus_persists_same_stack_copy_lease_for_the_whole_flight(self):
        source=(ROOT/'src/main/java/io/github/santipdr/specialpickaxes/artifact/IcarianFlight.java').read_text()
        self.assertIn('final HeldSkillLease skill',source)
        self.assertIn('skill=HeldSkillLease.capture(tool)',source)
        self.assertIn('skill.valid()&&caster',source)
        advance=source[source.index('private static void advance(Flight job)'):]
        self.assertLess(advance.index('if(!job.valid())'),advance.index('if(job.lastTick==now)'))
