package com.dragonheir.data;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.Mth;

public record DragonData(boolean active, int chi) {
    public static final int MAX_CHI = 400;
    public static final DragonData DEFAULT = new DragonData(false, MAX_CHI);

    public static final Codec<DragonData> CODEC = RecordCodecBuilder.create(i -> i.group(
            Codec.BOOL.fieldOf("active").forGetter(DragonData::active),
            Codec.INT.fieldOf("chi").forGetter(DragonData::chi)
    ).apply(i, DragonData::new));

    public DragonData withActive(boolean a) {
        return new DragonData(a, chi);
    }

    public DragonData withChi(int c) {
        return new DragonData(active, Mth.clamp(c, 0, MAX_CHI));
    }
}
