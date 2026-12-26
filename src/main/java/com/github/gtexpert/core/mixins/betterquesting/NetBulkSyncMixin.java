package com.github.gtexpert.core.mixins.betterquesting;

import java.util.UUID;

import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.nbt.NBTTagCompound;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import betterquesting.api.api.QuestingAPI;
import betterquesting.api.questing.IQuest;
import betterquesting.api.questing.party.IParty;
import betterquesting.api2.storage.DBEntry;
import betterquesting.network.handlers.NetBulkSync;
import betterquesting.questing.QuestDatabase;
import betterquesting.questing.party.PartyManager;

/**
 * Mixin to reconcile party quest progress before a full quest sync is sent to a player.
 * <p>
 * Better Questing shares task progress with every party member (online or not), but quest completion is only
 * propagated to members that are online at the time. A member who was offline while the party completed a quest
 * chain therefore keeps the chain locked for themselves, and their active quest cache never picks it up.
 * Merging the party's completion info into the player before the bulk sync lets the normal passive quest check
 * complete the remaining chain on their next cache refresh.
 */
@Mixin(value = NetBulkSync.class, remap = false)
public class NetBulkSyncMixin {

    /**
     * Merges the completion state of all party members into the syncing player at the head of
     * {@link NetBulkSync#sendSync(EntityPlayerMP)}, so the full sync already carries the reconciled progress.
     */
    @Inject(method = "sendSync", at = @At("HEAD"))
    private static void gtexpert$mergePartyProgress(EntityPlayerMP player, CallbackInfo ci) {
        UUID playerID = QuestingAPI.getQuestingUUID(player);
        DBEntry<IParty> partyEntry = PartyManager.INSTANCE.getParty(playerID);
        if (partyEntry == null) return;

        for (DBEntry<IQuest> questEntry : QuestDatabase.INSTANCE.getEntries()) {
            IQuest quest = questEntry.getValue();
            if (quest.isComplete(playerID)) continue;

            long completionTime = -1;
            for (UUID memberID : partyEntry.getValue().getMembers()) {
                if (memberID.equals(playerID)) continue;
                NBTTagCompound info = quest.getCompletionInfo(memberID);
                if (info == null) continue;
                long timestamp = info.getLong("timestamp");
                if (timestamp > completionTime) completionTime = timestamp;
            }

            // Ignore entries that were reset for a repeat (timestamp 0) instead of actually completed
            if (completionTime > 0) {
                quest.setComplete(playerID, completionTime);
            }
        }

        QuestDatabase.INSTANCE.invalidateBulkCache(playerID);
    }
}
