package io.github.santipdr.specialpickaxes.artifact;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class AbilityCooldownsTest {
    @Test void allConfiguredValuesRetainExistingRuntimeTiming(){
        for(int base=0;base<=12000;base++)assertEquals(Math.max(40,base*4),AbilityCooldowns.alternateTicks(base));
    }
    @Test void displayInputsCannotOverflowOrProduceNegativeTime(){
        assertEquals(40L,AbilityCooldowns.alternateTicks(-1));
        assertEquals(40L,AbilityCooldowns.alternateTicks(Integer.MIN_VALUE));
        assertEquals(8589934588L,AbilityCooldowns.alternateTicks(Integer.MAX_VALUE));
    }
}
