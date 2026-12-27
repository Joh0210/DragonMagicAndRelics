package de.joh.dmnr.capabilities.dragonmagic;

import de.joh.dmnr.DragonMagicAndRelics;
import de.joh.dmnr.common.spell.component.AlternativeRecallComponent;
import de.joh.dmnr.common.spell.component.MarkComponent;
import de.joh.dmnr.common.spell.shape.AtMarkShape;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.attachment.IAttachmentHolder;
import net.neoforged.neoforge.attachment.IAttachmentSerializer;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import org.jetbrains.annotations.NotNull;

/**
 * Registers the data attachment that stores the {@link PlayerDragonMagic} of a player:
 * {@code player.getData(PlayerDragonMagicProvider.PLAYER_DRAGON_MAGIC)}. It is saved with the player and kept on death.
 * @see PlayerDragonMagic
 * @see MarkComponent
 * @see AlternativeRecallComponent
 * @see AtMarkShape
 * @author Joh0210
 */
public final class PlayerDragonMagicProvider {
    public static final DeferredRegister<AttachmentType<?>> ATTACHMENT_TYPES =
            DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, DragonMagicAndRelics.MOD_ID);

    public static final DeferredHolder<AttachmentType<?>, AttachmentType<PlayerDragonMagic>> PLAYER_DRAGON_MAGIC =
            ATTACHMENT_TYPES.register("dragon_magic", () -> AttachmentType.builder(() -> new PlayerDragonMagic())
                    .serialize(new Serializer())
                    .copyOnDeath()
                    .build());

    private PlayerDragonMagicProvider() {
    }

    public static void register(IEventBus eventBus) {
        ATTACHMENT_TYPES.register(eventBus);
    }

    private static class Serializer implements IAttachmentSerializer<CompoundTag, PlayerDragonMagic> {
        @Override
        public @NotNull PlayerDragonMagic read(@NotNull IAttachmentHolder holder, @NotNull CompoundTag tag, HolderLookup.@NotNull Provider provider) {
            PlayerDragonMagic dragonMagic = new PlayerDragonMagic();
            dragonMagic.loadNBT(tag);
            return dragonMagic;
        }

        @Override
        public CompoundTag write(@NotNull PlayerDragonMagic dragonMagic, HolderLookup.@NotNull Provider provider) {
            CompoundTag nbt = new CompoundTag();
            dragonMagic.saveNBT(nbt);
            return nbt;
        }
    }
}
