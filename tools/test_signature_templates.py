"""Structural guards; ordered geometry equivalence is executed by Forge, not Python."""
from pathlib import Path
import unittest

ROOT=Path(__file__).resolve().parent.parent

class SignatureTemplatesTest(unittest.TestCase):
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
