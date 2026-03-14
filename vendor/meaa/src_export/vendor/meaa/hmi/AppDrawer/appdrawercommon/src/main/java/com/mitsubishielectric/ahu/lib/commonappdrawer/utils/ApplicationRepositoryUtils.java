/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.lib.commonappdrawer.utils;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.util.Pair;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static com.mitsubishielectric.ahu.lib.commonappdrawer.Constants.APP_DRAWER_URI;
import static com.mitsubishielectric.ahu.lib.personalaccountservicecallback.PersonalAccountListenerConstants.COLUMN_DATA_KEY;
import static com.mitsubishielectric.ahu.lib.personalaccountservicecallback.PersonalAccountListenerConstants.COLUMN_DATA_VALUE;

/**
 * Created by Vladyslav Naminas (vladyslav.naminas@globallogic.com)
 */
public class ApplicationRepositoryUtils {
    private static final String TAG = ApplicationRepositoryUtils.class.getSimpleName();

    public static final String FAVOURITE_APPLICATIONS_KEY = "favourite_applications";
    public static final String IDS_ARRAY_FIELD_NAME = "idsArray";
    public static final String IS_FIRST_LAUNCH_FIELD_NAME = "isFirstLaunch";
    public static final String PACKAGE_FIELD_NAME = "package";
    public static final String IS_FAVORITED_FIELD_NAME = "isFavorited";
    public static final int MODULE_APP_DRAWER_SERVICE_ID = 32;
    public static final int UPDATE_STATUS_NO_CHANGE = 1;
    public static final int UPDATE_STATUS_CHANGED_SUCCESSFULLY = 2;

    /**
     * Returns all favorited by default applications packages
     *
     * @param context {@link Context}
     * @return all predefined favorited applications packages
     */
    public static List<String> getPredefinedFavoriteAppsPackageNames(Context context) {
        return Arrays.asList(context.getResources().getStringArray(
                hmi.common.resources.R.array.appdrawer_predefined_favourite_applications));
    }

    /**
     * Returns all predefined applications packages that might be favorited
     *
     * @param context {@link Context}
     * @return all predefined applications packages that might be favorited
     */
    public static List<String> getPredefinedAllAppsPackageNames(Context context) {
        return Arrays.asList(context.getResources().getStringArray(
                hmi.common.resources.R.array.appdrawer_predefined_all_applications));
    }

    /**
     * Packs favorited apps data to {@link JSONArray} suitable to save to PA DB Json
     * by {@link ApplicationRepositoryUtils#IDS_ARRAY_FIELD_NAME} field name
     *
     * @param favoriteApps list with favorited apps' packages
     * @param allApps list with all apps' packages
     * @return {@link JSONArray} suitable to save to PA DB Json
     *         by {@link ApplicationRepositoryUtils#IDS_ARRAY_FIELD_NAME} field name
     */
    public static JSONArray convertFavoritesToPAIdsJson(
            List<String> favoriteApps, List<String> allApps) {
        Set<String> favoriteAppPackagesSet = new HashSet<>(favoriteApps);

        final JSONArray applicationPackageStatusPairsJsonArray = new JSONArray();

        favoriteApps.forEach(appPackage -> getFavoriteAppStatusJson(appPackage, true)
                .ifPresent(applicationPackageStatusPairsJsonArray::put));
        allApps.forEach((appPackage) -> {
            if (!favoriteAppPackagesSet.contains(appPackage)) {
                getFavoriteAppStatusJson(appPackage, false)
                        .ifPresent(applicationPackageStatusPairsJsonArray::put);
            }
        });
        return applicationPackageStatusPairsJsonArray;
    }

    private static Optional<JSONObject> getFavoriteAppStatusJson(String appPackage,
                                                                 boolean isFavorite) {
        JSONObject favoriteAppStatusJson = new JSONObject();
        try {
            favoriteAppStatusJson.put(PACKAGE_FIELD_NAME, appPackage);
            favoriteAppStatusJson.put(IS_FAVORITED_FIELD_NAME, isFavorite);
        } catch (JSONException e) {
            GLog.d(TAG, "convertFavoritesToPAIdsJson: error writing to JSONObject: " +
                    e.getMessage());
            return Optional.empty();
        }
        return Optional.of(favoriteAppStatusJson);
    }

    /**
     * Packs favorited apps data to {@link JSONArray} suitable to save to PA DB
     * by {@link ApplicationRepositoryUtils#FAVOURITE_APPLICATIONS_KEY} field name
     *
     * @param favoriteApps list with favorited apps' packages
     * @param allApps list with all apps' packages
     * @param isFirstLaunch
     * @return {@link JSONArray} suitable to save to PA DB
     *         by {@link ApplicationRepositoryUtils#FAVOURITE_APPLICATIONS_KEY} field name
     * @throws JSONException if exception happens on creating new {@link JSONObject}
     */
    public static JSONObject convertFavoritesToPAJsonFormat(
            List<String> favoriteApps, List<String> allApps, boolean isFirstLaunch
    ) throws JSONException {
        JSONArray applicationPackageStatusPairs =
                convertFavoritesToPAIdsJson(favoriteApps, allApps);

        JSONObject resultJson = new JSONObject();
        resultJson.put(IDS_ARRAY_FIELD_NAME, applicationPackageStatusPairs);
        resultJson.put(IS_FIRST_LAUNCH_FIELD_NAME, isFirstLaunch);
        return resultJson;
    }

    /**
     * Saves favorites apps data to PA DB.
     *
     * @param context {@link Context}
     * @param favoriteAppPackages list with favorited apps' packages
     * @param allAppPackages list with all apps' packages
     * @param isFirstLaunch parameter that
     * @return the number of rows updated.
     */
    public static int saveFavoritesToPA(Context context, List<String> favoriteAppPackages,
            List<String> allAppPackages, boolean isFirstLaunch) {
        JSONObject favoriteAppsResultJson = new JSONObject();
        try {
            favoriteAppsResultJson = ApplicationRepositoryUtils.convertFavoritesToPAJsonFormat(
                    favoriteAppPackages, allAppPackages, isFirstLaunch);
        } catch (JSONException e) {
            GLog.d(TAG, "Exception trying to create Json: " + e.getMessage());
        }
        ContentValues contentValues = new ContentValues();
        contentValues.put(COLUMN_DATA_KEY, FAVOURITE_APPLICATIONS_KEY);
        contentValues.put(COLUMN_DATA_VALUE, favoriteAppsResultJson.toString());
        return context.getContentResolver()
                      .update(APP_DRAWER_URI, contentValues, null, null);
    }

    /**
     * Save default favorites data to PA DB
     *
     * @param context {@link Context}
     * @return the number of rows updated.
     */
    public static int saveDefaultFavorites(Context context) {
        List<String> predefinedFavoriteApps =
                ApplicationRepositoryUtils.getPredefinedFavoriteAppsPackageNames(context);
        List<String> predefinedAllApps =
                ApplicationRepositoryUtils.getPredefinedAllAppsPackageNames(context);

        return saveFavoritesToPA(context, predefinedFavoriteApps,
                predefinedAllApps, false);
    }

    /**
     * Unpacks favorite apps data {@link JSONObject} stored in PA DB by
     * {@link ApplicationRepositoryUtils#FAVOURITE_APPLICATIONS_KEY} key in pair of
     * favorited and unfavorited applications lists
     *
     * @param favoriteAppsData
     * @return pair of favorited and unfavorited applications lists
     * @throws JSONException if favoriteAppsData JSON has unexpected format
     */
    public static Pair<List<String>, List<String>> convertPAFavoritesToSplitLists(
            JSONObject favoriteAppsData) throws JSONException {
        JSONArray applicationPackageStatusPairsJsonArray =
                new JSONArray(favoriteAppsData.getString(IDS_ARRAY_FIELD_NAME));
        List<String> favoritesPackages = new ArrayList<>();
        List<String> unfavoritedPackages = new ArrayList<>();
        for (int i = 0; i < applicationPackageStatusPairsJsonArray.length(); i++) {
            JSONObject appPackageStatusJson =
                    applicationPackageStatusPairsJsonArray.getJSONObject(i);
            if (appPackageStatusJson == null ||
                    !appPackageStatusJson.has(IS_FAVORITED_FIELD_NAME) ||
                    !appPackageStatusJson.has(PACKAGE_FIELD_NAME)) {
                continue;
            }
            if (appPackageStatusJson.getBoolean(IS_FAVORITED_FIELD_NAME)) {
                favoritesPackages.add(appPackageStatusJson.getString(PACKAGE_FIELD_NAME));
            } else {
                unfavoritedPackages.add(appPackageStatusJson.getString(PACKAGE_FIELD_NAME));
            }
        }

        Pair<List<String>, List<String>> resultData =
                new Pair<>(favoritesPackages, unfavoritedPackages);
        return resultData;
    }

    /**
     * Unpacks favorite apps data {@link JSONObject} stored in PA DB by
     * {@link ApplicationRepositoryUtils#FAVOURITE_APPLICATIONS_KEY} key in list of favorited
     * apps' packages
     *
     * @param favoriteAppsData
     * @return list of favorited apps' packages
     * @throws JSONException if favoriteAppsData JSON has unexpected format
     */
    public static List<String> convertPAFavoritesToList(JSONObject favoriteAppsData) throws JSONException {
        return convertPAFavoritesToSplitLists(favoriteAppsData).first;
    }

    /**
     * Reads favorited apps' packages from PA DB. Returns pair of list of favorited apps' packages
     * and boolean value that states if default favourite apps should be added.
     *
     * @param context {@link Context}
     * @return pair of list of favorited apps' packages
     *         and boolean value that states if default favourite apps should be added.
     */
    public static Pair<List<String>, Boolean> readFavoritesPackagesFromPA(Context context) {
        boolean shouldAddDefaultFavouriteApps = true;
        List<String> favoritesPackages = new ArrayList<>();
        Cursor cursor = context.getContentResolver().query(APP_DRAWER_URI, null, null,
                        new String[]{FAVOURITE_APPLICATIONS_KEY}, null);
        if (cursor == null) {
            GLog.d(TAG, "readFavoritesPackagesFromPA: data has not been found");
            shouldAddDefaultFavouriteApps = false;
        } else {
            try {
                if (cursor.moveToFirst()) {
                    String applicationPackageStatusPairsJsonString =
                            cursor.getString(cursor.getColumnIndex(COLUMN_DATA_VALUE));
                    try {
                        JSONObject jsonData = new JSONObject(applicationPackageStatusPairsJsonString);
                        if (jsonData.has(IS_FIRST_LAUNCH_FIELD_NAME)) {
                            shouldAddDefaultFavouriteApps = false;
                            favoritesPackages = convertPAFavoritesToList(jsonData);
                        }
                    } catch (JSONException e) {
                        GLog.d(TAG, "readFavoritesPackagesFromPA: failed to read json: " +
                                e.getMessage());
                    }
                } else {
                //no-op
            	}
            } finally {
                cursor.close();
            }
        }

        return new Pair<>(favoritesPackages, shouldAddDefaultFavouriteApps);
    }
}
