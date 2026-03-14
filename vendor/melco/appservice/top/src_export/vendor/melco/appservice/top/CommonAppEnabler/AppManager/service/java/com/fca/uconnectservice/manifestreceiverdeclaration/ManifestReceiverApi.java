/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.fca.uconnectservice.manifestreceiverdeclaration;

import com.fca.uconnectservice.ManifestReceiverEntry;
import com.fca.uconnectservice.log.AppManagerServiceLog;
import com.fca.uconnectservice.packagemanagerapi.PackageManagerApi;

import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

import android.annotation.Nullable;
import android.os.Bundle;

import java.io.File;
import java.util.Iterator;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;

/**
 * A class that provides basic functionality for collecting the
 * manifest receiver declaration entries
 * from the 2ndParty app's manifest.
 */
public class ManifestReceiverApi {

    /**
     * Part of the package tag int the manifest receiver declaration.
     */
    private static final String TAG_PART_PACKAGE = "com.fca.uconnect.CAE.package.";

    /**
     * Part of the class (activity) tag in
     * the manifest receiver declaration.
     */
    private static final String TAG_PART_CLASS = "com.fca.uconnect.CAE.class.";

    /**
     * Instance of the
     * holder {@link com.fca.uconnectservice.manifestreceiverdeclaration.ManifestReceiverEntryHolder}
     */
    private ManifestReceiverEntryHolder mHolder;

    /**
     * Instance of the
     * callbacks {@link com.fca.uconnectservice.manifestreceiverdeclaration.ManifestReceiverCallbacks}
     */
    private ManifestReceiverCallbacks mCallbacks;

    /**
     * Constructor
     */
    public ManifestReceiverApi() {
        mHolder = ManifestReceiverEntryHolder.getInstance();
        mCallbacks = ManifestReceiverCallbacks.getInstance();
    }

    /**
     * Parses the manifest of the app to find
     * the manifest receiver declaration entries.
     * Found entries will be added to
     * the holder {@link com.fca.uconnectservice.manifestreceiverdeclaration.ManifestReceiverEntryHolder}
     * and notifications will be sent to
     * the subscribers {@link com.fca.uconnectservice.manifestreceiverdeclaration.ManifestReceiverCallbacks}
     * @param apkFile
     * @param packageName
     */
    public void addFromManifest(File apkFile, String packageName) {
        Bundle metaBundle = new PackageManagerApi().
                getMetaDataFromApkFile(apkFile);
        if (metaBundle == null) {
            MLog.i(AppManagerServiceLog.FUNC_ID,
                    AppManagerServiceLog.LOG_ID_MRD_NO_METADATA_IN_APK,
                    packageName);
            return;
        }
        Set<String> eventNamesSet = getEventNames(metaBundle);
        if (eventNamesSet == null) {
            MLog.i(AppManagerServiceLog.FUNC_ID,
                    AppManagerServiceLog.LOG_ID_MRD_NO_EVENT_NAMES,
                    packageName);
            return;
        }
        ArrayList<ManifestReceiverEntry> entries =
                getEntries(eventNamesSet, metaBundle);
        if (entries.isEmpty()) {
            MLog.i(AppManagerServiceLog.FUNC_ID,
                    AppManagerServiceLog.LOG_ID_MRD_NO_ENTRIES,
                    packageName);
            return;
        }
        ManifestReceiverEntryHolder holder =
                ManifestReceiverEntryHolder.getInstance();
        for (ManifestReceiverEntry entry : entries) {
            holder.addEntry(packageName, entry);
            mCallbacks.notifyEntryAdd(packageName);
        }
        MLog.i(AppManagerServiceLog.FUNC_ID,
                AppManagerServiceLog.LOG_ID_MRD_NOTIFICATION_SENT,
                mHolder.size());
    }

    /**
     * Removes from the holder {@link com.fca.uconnectservice.manifestreceiverdeclaration.ManifestReceiverEntryHolder}
     * all entries that are bound to given packageName.
     * @param packageName Name of the package for what all
     * entries will be deleted.
     */
    public void removeEntry(String packageName) {
        if (mHolder.removeEntry(packageName)) {
            mCallbacks.noitifyEntryRemove(packageName);
        }
    }

    /**
     * Collects all correct manifest receiver declaration event names
     * from app's metadata.
     * @param metaBundle App's metadata in form of android Bundle.
     * @return The set of event names or null if there are no correct ones.
     */
    @Nullable
    private Set<String> getEventNames(Bundle metaBundle) {
        Set<String> metadataKeys = metaBundle.keySet();
        Set<String> eventNames = new HashSet<>();
        int packageTagsCount = 0;
        int classTagsCount = 0;
        for (String key : metadataKeys) {
            String eventName = null;
            if (key.contains(TAG_PART_PACKAGE)) {
                packageTagsCount++;
                eventName = substructString(key, TAG_PART_PACKAGE);
            } else if (key.contains(TAG_PART_CLASS)) {
                classTagsCount++;
                eventName = substructString(key, TAG_PART_CLASS);
            }
            if (eventName != null) {
                eventNames.add(eventName);
                eventName = null;
            }
        }
        // Check that we have found event name(s)
        if (eventNames.size() == 0) {
            MLog.i(AppManagerServiceLog.FUNC_ID,
                    AppManagerServiceLog.LOG_ID_MRD_INVALID_TAGS_COUNT,
                    packageTagsCount, classTagsCount);
            return null;
        }
        // Check tags count
        // There is must be the same count of each tag type
        if (packageTagsCount != classTagsCount) {
            MLog.w(AppManagerServiceLog.FUNC_ID,
                    AppManagerServiceLog.LOG_ID_MRD_INVALID_TAGS_COUNT,
                    packageTagsCount, classTagsCount);
            return null;
        }
        // Check event names count
        // Its value must be equal to half of the overall tags count
        if (eventNames.size() != packageTagsCount) {
            MLog.w(AppManagerServiceLog.FUNC_ID,
                    AppManagerServiceLog.LOG_ID_MRD_INVALID_EVENTS_COUNT,
                    eventNames.size(), packageTagsCount);
            return null;
        }
        return eventNames;
    }

    /**
     * Parses app's metadata to find all correct manifest
     * receiver declaration entries.
     * @param eventNames Set of the manifest declaration event names
     * that will be used to collect entries.
     * @param metaBundle App's metadata in form of android Bundle.
     * @return List of collected entries. May be empty.
     */
    private ArrayList<ManifestReceiverEntry> getEntries(Set<String> eventNames,
                                                        Bundle metaBundle) {
        ArrayList<ManifestReceiverEntry> entries = new ArrayList<>();
        for (String event : eventNames) {
            String fullTag = TAG_PART_PACKAGE + event;
            String metaPackageName = metaBundle.getString(fullTag);
            if (metaPackageName == null) {
                MLog.w(AppManagerServiceLog.FUNC_ID,
                        AppManagerServiceLog.LOG_ID_MRD_FAILED_TO_GET_VALUE,
                        fullTag);
                continue;
            }
            fullTag = TAG_PART_CLASS + event;
            String metaClassName = metaBundle.getString(fullTag);
            if (metaClassName == null) {
                MLog.w(AppManagerServiceLog.FUNC_ID,
                        AppManagerServiceLog.LOG_ID_MRD_FAILED_TO_GET_VALUE,
                        fullTag);
                continue;
            }
            if (!metaClassName.contains(metaPackageName)) {
                MLog.w(AppManagerServiceLog.FUNC_ID,
                        AppManagerServiceLog.LOG_ID_MRD_NO_PACKAGE_NAME_IN_CLASS_NAME);
                continue;
            }
            if (metaClassName.length() == metaPackageName.length()) {
                MLog.w(AppManagerServiceLog.FUNC_ID,
                        AppManagerServiceLog.LOG_ID_MRD_NO_CLASS_NAME_IN_CLASS_NAME);
                continue;
            }
            ManifestReceiverEntry entry = new ManifestReceiverEntry(event, metaClassName);
            entries.add(entry);
            MLog.i(AppManagerServiceLog.FUNC_ID,
                    AppManagerServiceLog.LOG_ID_MRD_ENTRY_ADDED,
                    entry.toString());
        }
        return entries;
    }

    /**
     * Substracts strings.
     * @param lhs String from wich the other will be substracted.
     * @param rhs String that will be substracted.
     * @return Substruction result, or null if substruction is impossible.
     */
    @Nullable
    private String substructString(String lhs, String rhs) {
        if (lhs.length() > rhs.length()) {
            return lhs.substring(rhs.length());
        }
        return null;
    }

}
