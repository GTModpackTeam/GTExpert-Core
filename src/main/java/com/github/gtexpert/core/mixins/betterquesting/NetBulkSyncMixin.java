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
import betterquesting.api.questing.tasks.ITask;
import betterquesting.api2.storage.DBEntry;
import betterquesting.network.handlers.NetBulkSync;
import betterquesting.questing.QuestDatabase;
import betterquesting.questing.party.PartyManager;

/**
 * Reconciles party quest progress before a full sync is sent to a player (login, /bq_user refresh), for progress that
 * already differs, e.g. from older saves or players who joined the party later.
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

            long completionTime = 0;
            UUID source = null;
            for (UUID memberID : partyEntry.getValue().getMembers()) {
                if (memberID.equals(playerID)) continue;
                NBTTagCompound info = quest.getCompletionInfo(memberID);
                // Timestamp 0 is a repeatable quest that has been reset
                if (info != null && info.getLong("timestamp") > completionTime) {
                    completionTime = info.getLong("timestamp");
                    source = memberID;
                }
            }
            if (source == null) continue;

            for (DBEntry<ITask> task : quest.getTasks().getEntries()) {
                if (task.getValue().isComplete(source)) task.getValue().setComplete(playerID);
            }
            quest.setComplete(playerID, completionTime);
        }

        QuestDatabase.INSTANCE.invalidateBulkCache(playerID);
    }
}
