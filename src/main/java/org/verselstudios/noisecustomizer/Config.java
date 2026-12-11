package org.verselstudios.noisecustomizer;

import net.neoforged.neoforge.common.ModConfigSpec;

public class Config {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    public static final ModConfigSpec.BooleanValue FIX_SECTIONS = BUILDER
            .comment("Fix the section limit to allow entities, light, and block interactions to work past 2^25. Note changing this will break lighting in existing chunks.")
            .define("fixSections", false);


    public static final ModConfigSpec.BooleanValue ENABLE_FARLANDS = BUILDER
            .comment("Enable the 32bit version of the farlands")
            .define("enableFarlands", false);

    public static final ModConfigSpec.BooleanValue OLD_CHUNK_WRAPPING = BUILDER
            .comment("Enables old chunk wrapping")
            .define("enableOldChunkWrapping", false);

    public static final ModConfigSpec.BooleanValue GENERATE_FLUIDS = BUILDER
            .comment("Enables fluid generation. This can be laggy in the farlands when a lot of lava and water touch.")
            .define("generateFluids", true);

    public static final ModConfigSpec.BooleanValue FLOAT_PHYSICS = BUILDER
            .comment("Use float in physics calculation.")
            .define("floatPhysics", false);

    public static final ModConfigSpec.BooleanValue WORLD_SPACE_RENDERING = BUILDER
            .comment("Render terrain in world space using floats.")
            .define("worldSpaceRendering", false);


    public static final ModConfigSpec.BooleanValue ENABLE_FRINGELANDS = BUILDER
            .comment("Enable the fringelands by using float in smoothstep and lerp.")
            .define("enableFringelands", false);

    public static final ModConfigSpec.BooleanValue GENERATE_FAR_CHUNKS = BUILDER
            .comment("Attempt to generate chunks right next to the border. This can cause many problems. This works best in worlds with no structures and no features, like a superflat world.")
            .define("generateFarChunks", false);

    public static final ModConfigSpec.IntValue GEN_OFFSET = BUILDER
            .comment("Amount in chunks to offset generation by")
            .defineInRange("genOffset", 0, Integer.MIN_VALUE, Integer.MAX_VALUE);

    public static final ModConfigSpec.DoubleValue X_NOISE_OFFSET = BUILDER
            .comment("Amount to offset X coord noise by")
            .defineInRange("noiseXOffset", 0, -Double.MAX_VALUE, Double.MAX_VALUE);
    public static final ModConfigSpec.DoubleValue Y_NOISE_OFFSET = BUILDER
            .comment("Amount to offset Y coord noise by")
            .defineInRange("noiseYOffset", 0, -Double.MAX_VALUE, Double.MAX_VALUE);
    public static final ModConfigSpec.DoubleValue Z_NOISE_OFFSET = BUILDER
            .comment("Amount to offset Z coord noise by")
            .defineInRange("noiseZOffset", 0, -Double.MAX_VALUE, Double.MAX_VALUE);

    public static final ModConfigSpec.DoubleValue XZ_COORDINATE_SCALE = BUILDER
            .comment("The xz noise coordinate scale")
            .defineInRange("xzCoordinateScale", 171.103, -Double.MAX_VALUE, Double.MAX_VALUE);

    public static final ModConfigSpec.DoubleValue Y_COORDINATE_SCALE = BUILDER
            .comment("The y noise coordinate scale")
            .defineInRange("yCoordinateScale", 85.5515, -Double.MAX_VALUE, Double.MAX_VALUE);

    public static final ModConfigSpec.DoubleValue XZ_COORDINATE_FACTOR = BUILDER
            .comment("The xz selector noise coordinate factor. Use 0 for MC default")
            .defineInRange("xzCoordinateFactor", 0, -Double.MAX_VALUE, Double.MAX_VALUE);

    public static final ModConfigSpec.DoubleValue Y_COORDINATE_FACTOR = BUILDER
            .comment("The y selector noise coordinate factor. Use 0 for MC default")
            .defineInRange("yCoordinateFactor", 0, -Double.MAX_VALUE, Double.MAX_VALUE);

    public static final ModConfigSpec.DoubleValue LOW_NOISE_SCALE = BUILDER
            .comment("Scale applied to the low noise")
            .defineInRange("lowNoiseScale", 1, -Double.MAX_VALUE, Double.MAX_VALUE);

    public static final ModConfigSpec.DoubleValue HIGH_NOISE_SCALE = BUILDER
            .comment("Scale applied to the high noise")
            .defineInRange("highNoiseScale", 1, -Double.MAX_VALUE, Double.MAX_VALUE);

    public static final ModConfigSpec.DoubleValue SELECTOR_NOISE_SCALE = BUILDER
            .comment("Scale applied to the selector noise")
            .defineInRange("selectorNoiseScale", 1, -Double.MAX_VALUE, Double.MAX_VALUE);

    public static final ModConfigSpec.IntValue NOISE_OCTAVES = BUILDER
            .comment("The amount of octaves to use for low and high noise")
            .defineInRange("noiseOctaves", 16, 0, 16);

    public static final ModConfigSpec.IntValue SELECTOR_NOISE_OCTAVES = BUILDER
            .comment("The amount of octaves to use for selector noise")
            .defineInRange("selectorNoiseOctaves", 8, 0, 8);

    public static final ModConfigSpec.DoubleValue NORMAL_NOISE_FIRST_INPUT_FACTOR = BUILDER
            .comment("The input factor for the first noise of new normal noise")
            .defineInRange("normalNoiseFirstInputFactor", 1, -Double.MAX_VALUE, Double.MAX_VALUE);

    public static final ModConfigSpec.DoubleValue NORMAL_NOISE_SECOND_INPUT_FACTOR = BUILDER
            .comment("The input factor for the second noise of new normal noise")
            .defineInRange("normalNoiseSecondInputFactor", 1.0181268882175227, -Double.MAX_VALUE, Double.MAX_VALUE);

    public static final ModConfigSpec.DoubleValue NORMAL_NOISE_CLAMP = BUILDER
            .comment("The coordinate to clamp normal noise values at")
            .defineInRange("normalNoiseClamp", Double.MAX_VALUE, 0, Double.MAX_VALUE);

    public static final ModConfigSpec.EnumValue<GeneratorType> OLD_NOISE_TYPE = BUILDER
            .comment("The generator to use for old blended noise")
            .defineEnum("oldNoiseType", GeneratorType.DEFAULT);

    public static final ModConfigSpec.EnumValue<GeneratorType> NEW_NOISE_TYPE = BUILDER
            .comment("The generator to use for new normal noise")
            .defineEnum("newNoiseType", GeneratorType.DEFAULT);

    public static final ModConfigSpec.DoubleValue WRAP_PERIOD = BUILDER
            .comment("The period provided to the wrap function (assuming it is not disabled with enable farlands)")
            .defineInRange("wrapPeriod", 3.3554432E7, Double.MIN_VALUE, Double.MAX_VALUE);

    static final ModConfigSpec SPEC = BUILDER.build();

    public static int getChunkX(int x) {
        int x1 = x + GEN_OFFSET.get();
        if (OLD_CHUNK_WRAPPING.get()) {
            x1 &= 0x0000FFFF;
        }
        return x1;
    }

    public static int getChunkZ(int z) {
        int z1 = z + GEN_OFFSET.get();
        if (OLD_CHUNK_WRAPPING.get()) {
            z1 &= 0x0000FFFF;
        }
        return z1;
    }
}
