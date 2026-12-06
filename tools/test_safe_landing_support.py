"""Shared dry footing guards for blink and physical aerial exit."""
from pathlib import Path
import unittest

ROOT = Path('src/main/java/io/github/santipdr/specialpickaxes/artifact')

class SafeLandingSupportTests(unittest.TestCase):
    def test_shared_support_checks_full_footprint_and_exact_height(self):
        source=(ROOT/'SafeLandingSupport.java').read_text()
        for term in ('hasChunkAt', 'isOutsideBuildHeight', 'SlabType.BOTTOM', 'SlabBlock.TYPE',
                     'box.minX', 'box.maxX', 'getFluidState().isEmpty()', 'instanceof FallingBlock',
                     'Math.abs(feet.y-top)', 'isFaceSturdy'):
            self.assertIn(term,source)
        self.assertNotIn('setBlock',source)

    def test_launch_and_headroom_exempt_only_dry_slab_below_feet(self):
        support=(ROOT/'SafeLandingSupport.java').read_text()
        slab=support[support.index('public static boolean belowBody'):support.index('public static int floorY')]
        for check in ('SlabType.BOTTOM','getFluidState().isEmpty()','at.getY()+.5<=feetY'):
            self.assertIn(check,slab)
        flight=(ROOT/'IcarianFlight.java').read_text()
        self.assertEqual(2,flight.count('SafeLandingSupport.belowBody(state,at,p.getY())'))

    def test_both_routes_reject_noncolliding_damage_and_dimension_triggers(self):
        support=(ROOT/'SafeLandingSupport.java').read_text()
        for block in ('WITHER_ROSE','NETHER_PORTAL','END_PORTAL','END_GATEWAY'):
            self.assertIn('Blocks.'+block,support)
        for name in ('AxiomVoidstride.java','IcarianFlight.java'):
            self.assertIn('SafeLandingSupport.hazardousBody(', (ROOT/name).read_text())

    def test_both_movement_skills_use_existing_footing_without_losing_route_checks(self):
        axiom=(ROOT/'AxiomVoidstride.java').read_text()
        flight=(ROOT/'IcarianFlight.java').read_text()
        self.assertIn('clear(p,feet)&&SafeLandingSupport.supported(p,feet)',axiom)
        self.assertIn('dryExitBody(p,feet)&&SafeLandingSupport.supported(p,feet)',flight)
        self.assertIn('SafeLandingSupport.floorY(target)',axiom)
        self.assertIn('if(!supported(p,target))return false;',axiom)
        self.assertIn('feet.y<=p.getY()&&stableEdge(p,feet)&&exitCorridor(p,feet)',flight)

if __name__ == '__main__':
    unittest.main()
