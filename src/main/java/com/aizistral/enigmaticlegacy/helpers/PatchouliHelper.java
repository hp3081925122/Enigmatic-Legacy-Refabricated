package com.aizistral.enigmaticlegacy.helpers;

import com.aizistral.enigmaticlegacy.EnigmaticLegacy;
import com.aizistral.enigmaticlegacy.fabric.EnigmaticRuntimeHooks;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import vazkii.patchouli.client.base.PersistentData;
import vazkii.patchouli.client.base.PersistentData.BookData;
import vazkii.patchouli.client.book.BookEntry;
import vazkii.patchouli.common.book.Book;
import vazkii.patchouli.common.book.BookRegistry;

/**
 * Patchouli 指南书（《The Acknowledgment》）条目已读状态同步与管理辅助工具。
 */
@Environment(EnvType.CLIENT)
public class PatchouliHelper {

    protected static Book getBook(ResourceLocation location) {
        return BookRegistry.INSTANCE.books.get(location);
    }

    public static Book getAknowledgment() {
        Item item = EnigmaticRuntimeHooks.getAcknowledgmentItem.get();
        ResourceLocation id = item != null ? BuiltInRegistries.ITEM.getKey(item) : EnigmaticLegacy.id("the_acknowledgment");
        return PatchouliHelper.getBook(id);
    }

    private static void setEntryState(ResourceLocation entryLocation, boolean read) {
        Book theBook = PatchouliHelper.getAknowledgment();
        if (theBook == null || theBook.getContents() == null) {
            return;
        }
        BookEntry entry = theBook.getContents().entries.get(entryLocation);
        BookData data = PersistentData.data == null ? null : PersistentData.data.getBookData(theBook);

        if (data == null || data.viewedEntries == null || entry == null || entry.getId() == null) {
            return;
        }

        if (read && !data.viewedEntries.contains(entry.getId())) {
            data.viewedEntries.add(entry.getId());
            entry.markReadStateDirty();
        } else if (!read && data.viewedEntries.contains(entry.getId())) {
            data.viewedEntries.remove(entry.getId());
            entry.markReadStateDirty();
        }
    }

    public static void markEntryUnread(ResourceLocation entryLocation) {
        PatchouliHelper.setEntryState(entryLocation, false);
    }

    public static void markEntryRead(ResourceLocation entryLocation) {
        PatchouliHelper.setEntryState(entryLocation, true);
    }

    public static void markEverythingRead() {
        Book theBook = PatchouliHelper.getAknowledgment();
        if (theBook == null || theBook.getContents() == null) {
            return;
        }
        for (ResourceLocation location : theBook.getContents().entries.keySet()) {
            PatchouliHelper.markEntryRead(location);
        }
    }

    public static void markEverythingUnread() {
        Book theBook = PatchouliHelper.getAknowledgment();
        if (theBook == null || theBook.getContents() == null) {
            return;
        }
        for (ResourceLocation location : theBook.getContents().entries.keySet()) {
            PatchouliHelper.markEntryUnread(location);
        }
    }
}
