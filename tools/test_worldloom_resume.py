"""Resuming an exact road must preserve row atomic planning and native placement payment."""
from pathlib import Path
import unittest

ROOT = Path('src/main/java/io/github/santipdr/specialpickaxes/artifact')

class WorldloomResumeTests(unittest.TestCase):
    def test_reused_cells_require_exact_state_permission_and_post_callback_validation(self):
        source=(ROOT/'WorldloomCauseway.java').read_text()
        for text in ('existing!=material', 'WorldSafety.allowed(player,ArtifactKind.WORLDLOOM,at)',
                     '!context.valid()||player.getDirection()!=forward', 'level.getBlockState(at)!=existing',
                     'BridgeDesign.clearance(level,at)'):
            self.assertIn(text,source)
        self.assertLess(source.index('if(!clear)break;'),source.index('steps.addAll(missing)'))
        self.assertNotIn('setBlock(',source)
        self.assertNotIn('.shrink(',source)

    def test_design_intent_is_revalidated_after_both_permission_paths(self):
        source=(ROOT/'WorldloomCauseway.java').read_text()
        for guard in ('player.getDirection()!=forward','player.isShiftKeyDown()!=wide','BridgeDesign.slope(player.getXRot(),stairs)!=slope'):
            self.assertEqual(2,source.count(guard))

    def test_only_air_cells_enqueue_paid_steps_and_limit_stays_bounded(self):
        source=(ROOT/'WorldloomCauseway.java').read_text()
        self.assertIn('if(existing.isAir()){missing.add(new WorkStep.BridgePlace(at,material));continue;}',source)
        self.assertIn('depth<=64',source)
        work=(ROOT/'WorkStep.java').read_text()
        self.assertIn('WorldSafety.placePaidBridge(p,t,k,pos,state)',work)

if __name__ == '__main__':
    unittest.main()
