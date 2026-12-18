package com.dragonheir.data;

import com.dragonheir.DragonHeirMod;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.function.Supplier;

public class ModAttachments {
    public static final DeferredRegister<AttachmentType<?>> ATTACHMENTS =
            DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, DragonHeirMod.MODID);

    public static final Supplier<AttachmentType<DragonData>> DRAGON_DATA = ATTACHMENTS.register(
            "dragon_data",
            () -> AttachmentType.builder(() -> DragonData.DEFAULT)
                    .serialize(DragonData.CODEC)
                    .copyOnDeath()
                    .build());
}
