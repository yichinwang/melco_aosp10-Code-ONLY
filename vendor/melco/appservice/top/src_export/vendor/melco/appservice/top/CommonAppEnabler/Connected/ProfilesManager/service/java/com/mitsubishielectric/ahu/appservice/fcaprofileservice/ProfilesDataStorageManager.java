/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.fcaprofileservice;

import android.annotation.NonNull;

import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.lib.utillib.Utils;
import com.fca.uconnectservice.AppManagerConstants;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * The Profiles Data Storage operational requirements:
 * 1) It must not be affected by Android multi-user according to specifications. So, it must
 *    be located in /data/vendor, not in /data/data (SharedPreferences, App Scope Storage).
 * 2) It must contain only physical (HU) data sets.
 *
 * Notes:
 * 1) The "data/vendor/profile_data_storage/" is created on the first boot by profile_data_storage.rc
 * 2) All the file operations are performed using Files.write() and Files.readBytes() methods since
 *    there is no need to use complex file streams/buffers to work with relatively small files.
 *    All the content of a cache file represents a JSON-encoded string that is meant to be passed
 *    over AIDL interfaces. So, the most simplified Files I/O API has been opted for.
 */
public class ProfilesDataStorageManager {
    private static final ProfilesDataStorageManager INSTANCE = new ProfilesDataStorageManager();
    // this folder is pre-created by profile_data_storage.rc
    private static final String mFolderName = "data/vendor/profile_data_storage/";

    // it is an Early Loading Singleton
    private ProfilesDataStorageManager() {}

    public static ProfilesDataStorageManager getInstance() {
        return INSTANCE;
    }

    /** returns an empty map if the cache for the specified profile is empty */
    @NonNull
    public Map<String,String> readCachedProfileData(@NonNull String profile) {
        Map<String,String> res = new HashMap<>();

        if (profile.isEmpty()) {
            return res;
        }

        Path profileCachePath = Paths.get(mFolderName + profile);

        try {
            if (profileCachePath.toFile().exists()) {
                String dataStr = new String(Files.readAllBytes(profileCachePath), StandardCharsets.UTF_8);
                JSONObject dataJson = new JSONObject(dataStr);
                res = ProfileDataConverter.convertJsonObjectToStringMap(dataJson);
            }
        } catch (IOException e) {
            MLog.i(FcaProfileServiceLog.FUNC_ID,
                    FcaProfileServiceLog.LOG_ID_RTN_IO_EXCEPTION,
                    Utils.getLastMethodFromThrowable(e));
        } catch (JSONException e) {
            MLog.i(FcaProfileServiceLog.FUNC_ID,
                    FcaProfileServiceLog.LOG_ID_JSON_EXCEPTION,
                    Utils.getLastMethodFromThrowable(e));
        }

        return res;
    }

    public void writeCachedProfileData(@NonNull String profile,
            @NonNull Map<String,String> updatedDataSets) {
        if (profile.isEmpty() || updatedDataSets.isEmpty()) {
            return;
        }

        Map<String,String> cachedData = readCachedProfileData(profile);
        // update the existing data sets or add new ones (no removal is performed)
        cachedData.putAll(updatedDataSets);

        String mergedDataStr = ProfileDataConverter
                .convertStringMapToJsonObject(cachedData).toString();

        try {
            Files.write(Paths.get(mFolderName + profile), mergedDataStr.getBytes(),
                    StandardOpenOption.WRITE,
                    StandardOpenOption.CREATE,
                    StandardOpenOption.TRUNCATE_EXISTING);
        } catch (IOException e) {
            MLog.i(FcaProfileServiceLog.FUNC_ID,
                    FcaProfileServiceLog.LOG_ID_RTN_IO_EXCEPTION,
                    Utils.getLastMethodFromThrowable(e));
        }
    }

    public void removeCachedProfileData(@NonNull String profile) {
        if (profile.isEmpty()) {
            return;
        }
        Path profileCachePath = Paths.get(mFolderName + profile);

        try {
            Files.delete(profileCachePath);
        } catch (IOException e) {
            MLog.i(FcaProfileServiceLog.FUNC_ID,
                    FcaProfileServiceLog.LOG_ID_RTN_IO_EXCEPTION,
                    Utils.getLastMethodFromThrowable(e));
        }
    }

    public void removeAllCachedData() {
        for (File file : new File(mFolderName).listFiles()) {
            try {
                Files.delete(file.toPath());
            } catch (IOException e) {
                MLog.i(FcaProfileServiceLog.FUNC_ID,
                        FcaProfileServiceLog.LOG_ID_RTN_IO_EXCEPTION,
                        Utils.getLastMethodFromThrowable(e));
            }
        }
    }

    /**
     * PAS notifies that the list of profiles has been updated, in which case the ProfilesManager
     * compares the currentProfilesList with the list of files stored in the ProfileDataStorage
     * to detect the removal of the profiles.
     */
    public void updateCurrentProfilesList(List<String> currentProfilesList) {
        // fetch the list of currently existing profiles of profile data storage
        // and remove caches of deleted profiles
        Arrays.stream(new File(mFolderName).listFiles())
                .map(File::getName)
                .filter(profileId -> !currentProfilesList.contains(profileId))
                .forEach(profileId -> removeCachedProfileData(profileId));
    }
}
