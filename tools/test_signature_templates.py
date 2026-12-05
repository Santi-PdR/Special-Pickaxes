"""Structural guards; ordered geometry equivalence is executed by Forge, not Python."""
from pathlib import Path
import unittest

ROOT=Path(__file__).resolve().parent.parent

class SignatureTemplatesTest(unittest.TestCase):
    def test_live_drop_pause_skips_queries_but_keeps_write_checks(self):
        base=ROOT/'src/main/java/io/github/santipdr/specialpickaxes/artifact'
        wing=(base/'IcarianWingcut.java').read_text()
        self.assertNotIn('boolean backpressured(',wing)
        fault=(base/'ResonantFault.java').read_text()
        method=fault[fault.index('public boolean backpressured('):fault.index('public WorkStep next(')]
        self.assertLess(method.index('if(source==null&&form==Form.FAN)return false;'),method.index('var level=p.serverLevel()'))
        for source in (wing,fault):
            apply=source[source.index('public WorkStep next('):]
            for check in ('level.hasChunkAt(at)','PlayerPlacedBlocks.get(level).contains(at)',
                          'NaturalExcavationProgram.eligible(state)','WorldSafety.mineNaturalQueued('):
                self.assertIn(check,apply)
        safety=(base/'WorldSafety.java').read_text()
        method=safety[safety.index('static boolean backpressuredMine('):safety.index('private static boolean breakPermission(')]
        self.assertIn('return false;',method)

    def test_authored_live_templates_are_fixed_relative_tables_without_world_state(self):
        base=ROOT/'src/main/java/io/github/santipdr/specialpickaxes/artifact'
        for file,table,factory in (('IcarianWingcut.java','WINGS','makeWings'),('ResonantFault.java','FANS','makeFans')):
            source=(base/file).read_text()
            start=source.index('private static Map<',source.index(' '+table+'='))
            method=source[start:source.index('public static List<BlockPos> geometry(',start)]
            self.assertIn('buildGeometry(BlockPos.ZERO,forward,',method)
            self.assertIn('Map.copyOf(shapes)',method)
            self.assertNotIn('ServerPlayer',method)
            self.assertNotIn('ServerLevel',method)
            self.assertNotIn('computeIfAbsent',source)
            self.assertIn('origin.offset(offset).immutable()',source)
        fault=(base/'ResonantFault.java').read_text()
        self.assertIn('if(form!=Form.FAN)return buildGeometry(origin,forward,form);',fault)

    def test_templates_are_bounded_relative_and_detached_on_output(self):
        source=(ROOT/'src/main/java/io/github/santipdr/specialpickaxes/artifact/SignatureExcavation.java').read_text()
        factory=source[source.index('private static Map<ShapeKey,List<BlockPos>> createFootprints()'):source.index('public static List<BlockPos> footprint(')]
        self.assertIn('if(handles(kind))',factory)
        self.assertIn('Direction.values()',factory)
        self.assertIn('buildFootprint(BlockPos.ZERO,facing,kind,alternate)',factory)
        self.assertIn('return Map.copyOf(shapes);',factory)
        method=source[source.index('public static List<BlockPos> footprint('):source.index('private static List<BlockPos> buildFootprint(')]
        self.assertIn('seed.offset(offset).immutable()',method)
        self.assertIn('return List.copyOf(result);',method)
        self.assertNotIn('.sort(',method)
        self.assertNotIn('computeIfAbsent',source)
        oracle=(ROOT/'src/main/java/io/github/santipdr/specialpickaxes/test/SignatureTemplateGameTests.java').read_text()
        self.assertIn('actual.equals(expected)',oracle)
        self.assertIn('previousFootprint(seed,facing,kind,alternate)',oracle)
        self.assertIn('new BlockPos(-137,-60,219)',oracle)

if __name__=='__main__':unittest.main()
