package io.github.santipdr.specialpickaxes.artifact;

/** Shared timing for execution, persisted overlays and guide text. */
public final class AbilityCooldowns {
    private AbilityCooldowns(){}
    /** Long math also handles untrusted display NBT without integer overflow. */
    public static long alternateTicks(int base){return Math.max(40L,Math.max(0L,base)*4L);}
    /** The validated server configuration caps the base at 12000 ticks. */
    public static int alternateTicks(){return Math.toIntExact(alternateTicks(ArtifactConfig.COOLDOWN.get()));}
}
