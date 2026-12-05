"""Native mode transitions must revalidate after effect-removal callbacks."""
from pathlib import Path
import unittest


class NativeModeReleaseTests(unittest.TestCase):
    def test_mode_revalidates_after_teardown_before_state_and_tool_writes(self):
        source = Path('src/main/java/io/github/santipdr/specialpickaxes/artifact/RelicControl.java').read_text()
        mode = source[source.index('            case MODE:'):source.index('            case ACTIVATE:')]
        capture = mode.index('HeldUtilityContext.capture(p,tool)')
        release = mode.index('DomainFields.stop(p)')
        validate = mode.index('if(!modeContext.valid()||ArtifactState.mode(p,k)!=previousMode)return false;')
        commit = mode.index('ArtifactState.rotate(p,k)')
        self.assertLess(capture, release)
        self.assertLess(release, validate)
        self.assertLess(validate, commit)
        self.assertLess(validate, mode.index('putInt("artifactMode"'))
        self.assertIn('IcarianFlight.stop(p)', mode)
        self.assertNotIn('IcarianFlight.forget(p)', mode)


if __name__ == '__main__':
    unittest.main()
