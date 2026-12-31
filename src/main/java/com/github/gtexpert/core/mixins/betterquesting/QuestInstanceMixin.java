package com.github.gtexpert.core.mixins.betterquesting;

import java.util.UUID;

import net.minecraft.nbt.NBTTagCompound;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import betterquesting.api.questing.IQuest;
import betterquesting.api.questing.party.IParty;
import betterquesting.api.questing.tasks.ITask;
import betterquesting.api2.storage.DBEntry;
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
            // Already completed. This also ends the recursion through setComplete
            if (info != null && info.getLong("timestamp") > 0) continue;

            for (DBEntry<ITask> task : quest.getTasks().getEntries()) {
                if (task.getValue().isComplete(uuid)) task.getValue().setComplete(memberID);
            }
            quest.setComplete(memberID, timestamp);
        }
    }
}
