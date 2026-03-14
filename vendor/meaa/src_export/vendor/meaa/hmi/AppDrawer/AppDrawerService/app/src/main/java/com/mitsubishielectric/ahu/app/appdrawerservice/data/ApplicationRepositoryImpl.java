/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.app.appdrawerservice.data;

import android.annotation.SuppressLint;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.preference.PreferenceManager;
import android.util.Pair;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.app.appdrawerservice.utils.FirstPartyApplicationsParser;
import com.mitsubishielectric.ahu.lib.commonappdrawer.R1LApplication;
import com.mitsubishielectric.ahu.lib.commonappdrawer.Constants;
import com.mitsubishielectric.ahu.lib.commonappdrawer.utils.ApplicationRepositoryUtils;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static com.mitsubishielectric.ahu.lib.commonappdrawer.Constants.APP_DRAWER_URI;
import static com.mitsubishielectric.ahu.lib.commonappdrawer.utils.ApplicationRepositoryUtils.FAVOURITE_APPLICATIONS_KEY;
import static com.mitsubishielectric.ahu.lib.commonappdrawer.utils.ApplicationRepositoryUtils.IDS_ARRAY_FIELD_NAME;
import static com.mitsubishielectric.ahu.lib.commonappdrawer.utils.ApplicationRepositoryUtils.IS_FAVORITED_FIELD_NAME;
import static com.mitsubishielectric.ahu.lib.commonappdrawer.utils.ApplicationRepositoryUtils.IS_FIRST_LAUNCH_FIELD_NAME;
import static com.mitsubishielectric.ahu.lib.commonappdrawer.utils.ApplicationRepositoryUtils.PACKAGE_FIELD_NAME;
import static com.mitsubishielectric.ahu.lib.personalaccountservicecallback.PersonalAccountListenerConstants.COLUMN_DATA_KEY;
import static com.mitsubishielectric.ahu.lib.personalaccountservicecallback.PersonalAccountListenerConstants.COLUMN_DATA_VALUE;

/**
 * Created by Viacheslav Simenenko (viacheslav.simenenko@globallogic.com)
 */
public final class ApplicationRepositoryImpl {
    private static final String TAG = ApplicationRepositoryImpl.class.getSimpleName();

    private static final String APPLICATIONS_IMAGES_KEY = "applications_images";
    private static final String RECENT_APPLICATIONS_KEY = "recent_applications";
    private static final String ALLOWED_BY_ANTITHEFT_APPLICATIONS_KEY = "allowed_by_antitheft_applications";
    private static final String ALLOWED_BY_OTA_APPLICATIONS_KEY = "allowed_by_ota_applications";
    private static final String DISABLED_BY_TBM_APPLICATIONS_KEY = "disabled_by_tbm_applications";
    private static final String DISABLED_BY_APP_MANAGER_APPLICATIONS_KEY =
            "disabled_by_app_manager_applications";
    private static final String PACKAGES_TO_ICON_RES_NAMES = "packages_to_icon_res_names";
    private static final String PACKAGES_NOTIFICATIONS_TO_ICON_RES_NAMES = "packages_notifications_to_icon_res_names";
    private static final String CUSTOM_ENABLE_DISABLE = "custom_avail_unavail";
    private static final String CUSTOM_SHORTCUT_ENABLE_DISABLE = "custom_shortcut_avail_unavail";
    private static final String CUSTOM_AVAILABLE_UNAVAILABLE = "custom_enabled_disabled";
    private final Context mContext;

    public ApplicationRepositoryImpl(Context context) {
        mContext = context;
    }

    public List<R1LApplication> getFirstPartyApplications() {
        //Parse json and load initial set
        List<R1LApplication> parsedApps = FirstPartyApplicationsParser.parseItems(
                mContext, hmi.common.resources.R.xml.appdrawer_default_applications);
        GLog.d(TAG, "Parsed applications from xml" + parsedApps.toString());
        return parsedApps;
    }

    public List<String> getRecentApplicationsPackageNames() {
        return getStringListByKeyFromPA(RECENT_APPLICATIONS_KEY);
    }

    public List<String> getFavouriteApplicationsPackageNames() {
        GLog.d(TAG, "getFavouriteApplicationsPackageNames()");
        Pair<List<String>, Boolean> favoritesPackagesFromPAResult =
                ApplicationRepositoryUtils.readFavoritesPackagesFromPA(mContext);
        List<String> favoritesPackages = favoritesPackagesFromPAResult.first;
        boolean shouldAddDefaultFavouriteApps = favoritesPackagesFromPAResult.second;
        if (shouldAddDefaultFavouriteApps) {
            favoritesPackages = ApplicationRepositoryUtils
                    .getPredefinedFavoriteAppsPackageNames(mContext);
            int saveOperationStatus = ApplicationRepositoryUtils.saveDefaultFavorites(mContext);
            GLog.d(TAG, "Save operation status: " + saveOperationStatus);
        }
        return favoritesPackages;
    }

    public Map<String, String> getApplicationsImages() {
        return getStringMapByKeyFromSP(APPLICATIONS_IMAGES_KEY);
    }

    public List<String> getAllowedByAntiTheftApplications() {
        return getStringListByKeyFromSP(ALLOWED_BY_ANTITHEFT_APPLICATIONS_KEY);
    }

    public Map<String, String> getDisabledByAppManagerApplications() {
        return getStringMapByKeyFromSP(DISABLED_BY_APP_MANAGER_APPLICATIONS_KEY);
    }

    public Map<String, String> getDisabledByTBMApplications() {
        return getStringMapByKeyFromSP(DISABLED_BY_TBM_APPLICATIONS_KEY);
    }

    public Map<String, String> getPackagesToIconResourceNames() {
        return getStringMapByKeyFromSP(PACKAGES_TO_ICON_RES_NAMES);
    }

    public Map<String, String> getPackagesNotificationsToIconResourceNames() {
        return getStringMapByKeyFromSP(PACKAGES_NOTIFICATIONS_TO_ICON_RES_NAMES);
    }

    public Map<String, String> getTemporaryAvailableUnAvailableApp() {
        return getStringMapByKeyFromSP(CUSTOM_AVAILABLE_UNAVAILABLE);
    }

    public Map<String, String> getTemporaryEnabledDisabledApp() {
        return getStringMapByKeyFromSP(CUSTOM_ENABLE_DISABLE);
    }

    public Map<String, String> getTemporaryEnabledDisabledAppShortcut() {
        return getStringMapByKeyFromSP(CUSTOM_SHORTCUT_ENABLE_DISABLE);
    }

    public void saveFavoriteApplications(List<String> favorites, List<String> allAppPackages) {
        saveApplicationsPackageNamesByKeyToPersonalAccount(favorites, allAppPackages);
    }

    public void saveRecentApplications(List<String> list) {
        putStringListByKeyToPA(RECENT_APPLICATIONS_KEY, list);
    }

    public void saveAllowedByAntiTheftApplications(List<String> list) {
        putStringListByKeyToSP(ALLOWED_BY_ANTITHEFT_APPLICATIONS_KEY, list);
    }

    public void saveAllowedByOtaApplications(List<String> list) {
        putStringListByKeyToSP(ALLOWED_BY_OTA_APPLICATIONS_KEY, list);
    }

    public void saveApplicationsIconsResNames(Map<String, String> packageNameToImageResName) {
        putStringMapByKeyToSP(PACKAGES_TO_ICON_RES_NAMES, packageNameToImageResName);
    }

    public void saveApplicationsNotificationIconsResNames(Map<String, String> packageNameToImageResName) {
        putStringMapByKeyToSP(PACKAGES_NOTIFICATIONS_TO_ICON_RES_NAMES, packageNameToImageResName);
    }

    public void saveApplicationsImages(Map<String, String> packageNameToImageData) {
        putStringMapByKeyToSP(APPLICATIONS_IMAGES_KEY, packageNameToImageData);
    }

    public void saveTemporaryAvailableUnAvailableApp(Map<String, String> map) {
        putStringMapByKeyToSP(CUSTOM_AVAILABLE_UNAVAILABLE, map);
    }

    public void saveTemporaryEnabledDisabledApp(Map<String, String> map) {
        putStringMapByKeyToSP(CUSTOM_ENABLE_DISABLE, map);
    }

    public void saveTemporaryEnabledDisabledAppShortcut(Map<String, String> map) {
        putStringMapByKeyToSP(CUSTOM_SHORTCUT_ENABLE_DISABLE, map);
    }

    private void saveApplicationsPackageNamesByKeyToPersonalAccount(
            List<String> favoriteAppPackages, List<String> allAppPackages) {
        int saveOperationStatus = ApplicationRepositoryUtils.saveFavoritesToPA(
                mContext, favoriteAppPackages, allAppPackages, false);
        GLog.d(TAG, "Save operation status: " + saveOperationStatus);
    }

    public void saveDisabledByAppManagerApplications(Map<String, String> list) {
        putStringMapByKeyToSP(DISABLED_BY_APP_MANAGER_APPLICATIONS_KEY, list);
    }

    public void saveDisabledByTBMApplications(Map<String, String> list) {
        putStringMapByKeyToSP(DISABLED_BY_TBM_APPLICATIONS_KEY, list);
    }

    public Map<String, String[]> getApplicationsByCategories() {
        HashMap<String, String[]> result = new HashMap<>();
        String[] allCategories = mContext.getResources().getStringArray(
                hmi.common.resources.R.array.appdrawer_categories);
        for (String category : allCategories) {
            if (category.equals(Constants.CATEGORY_OTHER)) {
                continue;
            }
            int resId = mContext.getResources()
                    .getIdentifier(category, "array", "hmi.common.resources");
            result.put(category, mContext.getResources().getStringArray(resId));
        }
        return result;
    }

    private Map<String, String> getStringMapByKeyFromPA(String key) {
        GLog.d(TAG, "getStringMapByKey: " + key);
        HashMap<String, String> resultMap = new HashMap<>();
        String[] args = new String[]{key};
        Cursor cursor = mContext.getContentResolver()
                .query(APP_DRAWER_URI, null, null, args, null);
        if (cursor == null) {
            GLog.d(TAG, "Data has not been found");
        } else if (cursor.moveToFirst()) {
            String resultString = cursor.getString(cursor.getColumnIndex(COLUMN_DATA_VALUE));
            GLog.d(TAG, "String: " + resultString);
            cursor.close();
            try {
                JSONObject resultJsonObject = new JSONObject(resultString);

                Iterator<String> nameItr = resultJsonObject.keys();
                while (nameItr.hasNext()) {
                    String name = nameItr.next();
                    resultMap.put(name, resultJsonObject.getString(name));
                }
            } catch (JSONException e) {
                GLog.w(TAG, "Error while parsing JSON " + e.getLocalizedMessage());
            }
            GLog.d(TAG, "Loaded data: " + resultMap);
        }
        return resultMap;
    }

    @SuppressLint("ApplySharedPref")
    private void putStringMapByKeyToSP(String key, Map<String, String> map) {
        GLog.d(TAG, "putStringMapByKeyToSP: " + "key " + key + " map " + map.toString());
        PreferenceManager.getDefaultSharedPreferences(mContext)
                .edit().putString(key, new JSONObject(map).toString()).commit();
    }

    private Map<String, String> getStringMapByKeyFromSP(String key) {
        GLog.d(TAG, "getStringMapByKeyFromSP: " + key);
        HashMap<String, String> resultMap = new HashMap<>();

        String resultString = PreferenceManager.getDefaultSharedPreferences(mContext).getString(key, "");
        GLog.d(TAG, "String: " + resultString);
        if (resultString.equals("")) {
            GLog.w(TAG, "empty");
            return resultMap;
        }
        try {
            JSONObject resultJsonObject = new JSONObject(resultString);
            Iterator<String> nameItr = resultJsonObject.keys();
            while (nameItr.hasNext()) {
                String name = nameItr.next();
                resultMap.put(name, resultJsonObject.getString(name));
            }
        } catch (JSONException e) {
            GLog.w(TAG, "Error while parsing JSON " + e.getLocalizedMessage());
        }
        GLog.d(TAG, "Loaded data: " + resultMap);
        return resultMap;
    }

    private List<String> getStringListByKeyFromPA(String key) {
        GLog.d(TAG, "getStringListByKey: " + key);
        List<String> resultList = new ArrayList<>();
        String[] args = new String[]{key};
        Cursor cursor = mContext.getContentResolver()
                .query(APP_DRAWER_URI, null, null, args, null);
        if (cursor == null) {
            GLog.d(TAG, "Data has not been found");
        } else if (cursor.moveToFirst()) {
            String resultString = cursor.getString(cursor.getColumnIndex(COLUMN_DATA_VALUE));
            GLog.d(TAG, "String: " + resultString);
            JSONArray resultStringsJsonArray = null;
            try {
                resultStringsJsonArray = new JSONArray(resultString);
            } catch (JSONException e) {
                GLog.w(TAG, "Error while parsing JSON");
            }
            if (resultStringsJsonArray != null) {
                for (int i = 0; i < resultStringsJsonArray.length(); i++) {
                    String string = null;
                    try {
                        string = resultStringsJsonArray.getString(i);
                    } catch (JSONException e) {
                        GLog.w(TAG, "Error while parsing JSON array");
                    }
                    if (string != null) {
                        resultList.add(string);
                    }
                }
            }
            cursor.close();
            GLog.d(TAG, "Loaded data: " + resultList);
        }
        return resultList;
    }

    private void putStringListByKeyToPA(String key, List<String> list) {
        GLog.d(TAG, "putStringListByKeyToPA: " + key);
        JSONArray j = new JSONArray(list);
        ContentValues contentValues = new ContentValues();
        contentValues.put(COLUMN_DATA_KEY, key);
        contentValues.put(COLUMN_DATA_VALUE, j.toString());
        int saveOperationStatus = mContext.getContentResolver()
                .update(APP_DRAWER_URI, contentValues, null, null);
        GLog.d(TAG, "Save operation status: " + saveOperationStatus);
    }

    private List<String> getStringListByKeyFromSP(String key) {
        GLog.d(TAG, "getStringListByKeyFromSP: " + key);
        List<String> resultList = new ArrayList<>();
        String str = PreferenceManager.getDefaultSharedPreferences(mContext).getString(key, "");
        try {
            JSONArray resArr = new JSONArray(str);
            for (int i = 0; i < resArr.length(); i++) {
                String string = resArr.getString(i);
                if (string != null) {
                    resultList.add(string);
                }
            }
        } catch (JSONException e) {
            GLog.w(TAG, "Error while parsing JSON " + e.getLocalizedMessage());
        }
        return resultList;
    }

    @SuppressLint("ApplySharedPref")
    private void putStringListByKeyToSP(String key, List<String> list) {
        JSONArray j = new JSONArray(list);
        PreferenceManager.getDefaultSharedPreferences(mContext)
                .edit().putString(key, j.toString()).commit();
    }
}