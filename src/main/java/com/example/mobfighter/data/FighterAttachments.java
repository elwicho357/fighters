package com.example.mobfighter.data;

import com.example.mobfighter.MobFighterMod;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.entity.Entity;
import net.minecraft.util.Identifier;

public class FighterAttachments {
    public static final AttachmentType<FighterData> FIGHTER_DATA = AttachmentRegistry.<FighterData>builder()
            .initializer(FighterData::new)
            .persistent(FighterData.CODEC)
            .buildAndRegister(Identifier.of(MobFighterMod.MOD_ID, "fighter_data"));

    public static void register() {
        // Trigger static initialization
    }

    public static FighterData get(Entity entity) {
        return entity.getAttachedOrCreate(FIGHTER_DATA);
    }
}
