/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.fca.uconnectservice.manifestreceiverdeclaration;

import com.fca.uconnectservice.ManifestReceiverEntry;

import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Singleton that holds manifest declaration entries
 * of the all installed 2ndPartyApps.
 */
final class ManifestReceiverEntryHolder {

    /**
     * Map that holds manifest declaration entries.
     * Key is the 2ndPartyApp's packageName in form of String.
     * Value is the set of the manifest declaration entries
     * that belongs to the 2ndPartyApp.
     */
    private final Map<String, Set<ManifestReceiverEntry>> mData = new ConcurrentHashMap<>();

    /**
     * Instance of this singleton. (Early Loading Singleton)
     */
    private static final ManifestReceiverEntryHolder INSTANCE = new ManifestReceiverEntryHolder();

    /**
     * Disabled constructor. Use {@link #getInstance()} instead.
     */
    private ManifestReceiverEntryHolder() { }

    /**
     * Returns instance of this singleton.
     * @return Instance of this singleton
     */
    static ManifestReceiverEntryHolder getInstance() {
        return INSTANCE;
    }

    /**
     * Adds the manifest declaration entry to the storage.
     * @param packageName Name of the package to which the entry is bound.
     * @param entry Manifest declaration entry to add.
     */
    void addEntry(String packageName, ManifestReceiverEntry entry) {
        mData.computeIfAbsent(packageName, k -> new HashSet<>()).add(entry);
    }

    /**
     * Removes from storage all entries that
     * are bound to the given package name.
     * @param packageName Package name for which all entries
     * must be removed.
     * @return Result of the removal. true if ok, false otherwise.
     */
    boolean removeEntry(String packageName) {
        return mData.remove(packageName) != null;
    }

    /**
     * Returns all entries that are held by this class.
     * @return All entries that are held by this class.
     */
    Map<String, Set<ManifestReceiverEntry>> getAll() {
        return new HashMap<>(mData);
    }

    /**
     * Counts storage size.
     * @return Storage size.
     */
    int size() {
        return (int)mData.values().stream().flatMap(Collection::stream).count();
    }

    /**
     * Determines whether or not storage is empty.
     * @return true if storage is empty, false otherwise.
     */
    boolean isEmpty() {
        return mData.isEmpty();
    }

}
