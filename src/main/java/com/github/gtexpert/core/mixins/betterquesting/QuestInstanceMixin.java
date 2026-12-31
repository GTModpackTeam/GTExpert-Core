package com.github.gtexpert.core.mixins.betterquesting;

import java.util.UUID;

import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.server.MinecraftServer;
import net.minecraftforge.fml.common.FMLCommonHandler;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import betterquesting.api.questing.IQuest;
import betterquesting.api.questing.party.IParty;
import betterquesting.api.questing.tasks.ITask;
import betterquesting.api2.cache.CapabilityProviderQuestCache;
import betterquesting.api2.cache.QuestCache;
import betterquesting.api2.storage.DBEntry;
import betterquesting.questing.QuestDatabase;
import betterquesting.questing.QuestInstance;
import betterquesting.questing.party.PartyManager;

/**
 * Completes a quest for the whole party, online or not, as soon as one member completes it.
 * Without this, quests with per-player tasks (checkbox, consume, XP, ...) are only completed for that member.
 */
@Mixin(value = QuestInstance.class, remap = false)
public class QuestInstanceMixin {

    @Inject(method = "setComplete", at = @At("TAIL"))
    private void gtexpert$completeForParty(UUID uuid, long timestamp, CallbackInfo ci) {
        // Timestamp 0 is an admin edit of a single player, and would recurse forever here
        if (timestamp <= 0) return;
        DBEntry<IParty> partyEntry = PartyManager.INSTANCE.getParty(uuid);
        if (partyEntry == null) return;

        IQuest quest = (IQuest) this;
        for (UUID memberID : partyEntry.getValue().getMembers()) {
            NBTTagCompound info = quest.getCompletionInfo(memberID);
            // Already completed. This also ends the recursion through setComplete.
            // An admin completion can be claimed with timestamp 0, which must not become claimable again
            if (info != null && (info.getBoolean("claimed") || info.getLong("timestamp") > 0)) continue;

            for (DBEntry<ITask> task : quest.getTasks().getEntries()) {
                if (task.getValue().isComplete(uuid)) task.getValue().setComplete(memberID);
            }
            quest.setComplete(memberID, timestamp);
            gtexpert$markDirty(memberID, quest);
        }
    }

    /** Sends the new progress to an online member, which setComplete alone does not. */
    @Unique
    private static void gtexpert$markDirty(UUID memberID, IQuest quest) {
        MinecraftServer server = FMLCommonHandler.instance().getMinecraftServerInstance();
        if (server == null) return;
        EntityPlayerMP player = server.getPlayerList().getPlayerByUUID(memberID);
        if (player == null) return;
        QuestCache cache = player.getCapability(CapabilityProviderQuestCache.CAP_QUEST_CACHE, null);
        if (cache != null) cache.markQuestDirty(QuestDatabase.INSTANCE.getID(quest));
    }
}
