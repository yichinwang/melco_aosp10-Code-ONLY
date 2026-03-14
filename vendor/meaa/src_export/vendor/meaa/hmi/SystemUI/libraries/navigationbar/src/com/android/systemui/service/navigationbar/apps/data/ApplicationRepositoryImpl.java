/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.android.systemui.service.navigationbar.apps.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.drawable.Icon;
import android.net.Uri;
import android.os.RemoteException;
import androidx.annotation.Nullable;

import com.android.systemui.service.navigationbar.apps.model.ApplicationRepository;
import com.android.systemui.service.navigationbar.apps.model.NavBarItem;
import com.android.systemui.service.navigationbar.utils.CarMenuBarIconProvider;
import com.android.systemui.service.navigationbar.utils.GraphicUtils;
import com.android.systemui.service.navigationbar.utils.NavBarItemsParser;
import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.hmi.common.vehicleconfig.VehicleConfig;
import com.mitsubishielectric.ahu.lib.featuresetserviceinterface.FeatureSet;
import com.mitsubishielectric.ahu.lib.featuresetserviceinterface.IFeatureSetService;
import com.mitsubishielectric.ahu.lib.personalaccountservicecallback.PersonalAccountListenerConstants;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.json.JSONStringer;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;

/**
 * Created by Viacheslav Simenenko (viacheslav.simenenko@globallogic.com)
 */

public final class ApplicationRepositoryImpl implements ApplicationRepository {

    private static final String TAG = ApplicationRepositoryImpl.class.getSimpleName();

    private final static String DYNAMIC_ICON = "_dynamic_icon_";
    private final static String DYNAMIC_LABEL = "_dynamic_label_";
    private final static String DYNAMIC_PACKAGE = "_dynamic_package_";
    private final static String DYNAMIC_ICON_RES = "_dynamic_icon_res_";
    private final static String KEY_NAME = "_key_name_";
    private final static String KEY_VEHICLE_LINE = "_key_vehicle_line_";
    private final static String KEY_FEATURE_ID = "_key_feature_id_";

    private static final int DEFAULT_NAVBAR_COMFORT_POSITION = 2;
    private static final int DEFAULT_NAVBAR_NAVI_POSITION = 3;

    private static final String NAVIGATION_BAR_APPLICATIONS_SETTING_KEY =
            "navigation_bar_applications_setting_key";
    private static final Uri NAVIGATION_BAR_URI = Uri.parse("content://" +
            PersonalAccountListenerConstants.PA_PROVIDER_NAME + "/" +
            PersonalAccountListenerConstants.PATH_MENU_BAR);
    private final Context mContext;
    private IFeatureSetService mFeatureSetService;
    private final List<NavBarItem> mAllNavBarItems;
    private int mCurrentVehicleLine = Integer.MIN_VALUE;
    private @Nullable String mCurrentVehicleModel = "NOT_SPECIFIED";

    public ApplicationRepositoryImpl(Context context) {
        mContext = context;
        int resId = hmi.common.resources.R.xml.navbar_item_array;
        mAllNavBarItems = NavBarItemsParser.parseNavBarItems(mContext, resId);
    }

    public void setFeatureSetService(IFeatureSetService featureSetService) {
        mFeatureSetService = featureSetService;
    }

    @Override
    public List<NavBarItem> getApplications(final int lineConfiguration,@Nullable String vehicleModel) {
        updateCarDependentIconsIfNeeded(lineConfiguration, vehicleModel);

        Cursor cursor = null;
        // data can be not available for some time after reboot
        List<NavBarItem> navBarItems = Collections.emptyList();
        while (cursor == null) {
            cursor = mContext.getContentResolver().query(NAVIGATION_BAR_URI, null,
                    null, new String[]{NAVIGATION_BAR_APPLICATIONS_SETTING_KEY}, null);

            if (cursor != null && cursor.moveToFirst()) {
                GLog.w(TAG, "getApplications " + lineConfiguration);
                try {
                    String navBarItemAppNameJsonString = cursor.getString(
                            cursor.getColumnIndex(PersonalAccountListenerConstants.COLUMN_DATA_VALUE));
                    navBarItems = parseStringPresentation(NAVIGATION_BAR_APPLICATIONS_SETTING_KEY, navBarItemAppNameJsonString, mAllNavBarItems, lineConfiguration);
                } finally {
                    cursor.close();
                }
            }
        }
        if (navBarItems.isEmpty()) {
            GLog.w(TAG, "getApplications navBarItems is empty, return default");
            navBarItems = mAllNavBarItems;
        }
        List<NavBarItem> result = filterFeatures(navBarItems);

        String logString = String.format(Locale.US, "getApplications(%d) => %s",
                lineConfiguration, result);
        GLog.d(TAG, logString);
        return result;
    }

    @Override
    public List<NavBarItem> getDefaultApplications(int lineConfiguration,@Nullable String vehicleModel) {
        updateCarDependentIconsIfNeeded(lineConfiguration, vehicleModel);
        List<NavBarItem> result = filterFeatures(mAllNavBarItems);
        String logString = String.format(Locale.US, "getDefaultApplications(%d) => %s",
                lineConfiguration, result);
        GLog.d(TAG, logString);
        return result;
    }

    private final List<NavBarItem> filterFeatures(List<NavBarItem> items) {
        if (mFeatureSetService == null) {
            GLog.d(TAG, "filterFeatures featureSetService null");
        }

        final List<NavBarItem> result = new ArrayList<>();

        synchronized (this) {
            GLog.d(TAG, "filterFeatures featureSetService " + mFeatureSetService + " items " + items);

            for (NavBarItem navBarItem : items) {
                if (mFeatureSetService == null) {
                    if (navBarItem.getFeatureId() == NavBarItem.NO_FEATURE) {
                        GLog.d(TAG, "featureSetService = null filterFeatures navBarItem " + navBarItem.getFeatureId());
                        result.add(navBarItem);
                    }
                } else {
                    try {
                        GLog.d(TAG, "filterFeatures navBarItem " + navBarItem.getFeatureId());
                        if (navBarItem.getFeatureId() == NavBarItem.NO_FEATURE) {
                            result.add(navBarItem);
                        } else if (mFeatureSetService.isAvailable(navBarItem.getFeatureId())) {
                            GLog.w(TAG, "navBarItem add" + navBarItem.getFeatureId());
                            result.add(navBarItem);
                        }
                    } catch (RemoteException e) {
                        GLog.w(TAG, "error to get status for feature");
                    }
                }
            }
        }

        boolean comfortAvailability = VehicleConfig.isComfortAvailable(mFeatureSetService);
        if (comfortAvailability) {
            NavBarItem item = findItemByFeatureId(result, FeatureSet.FEATURE_VEHICLE_COMFORT.getFeatureId());
            if (item == null) {
                item = findItemByFeatureId(mAllNavBarItems, FeatureSet.FEATURE_VEHICLE_COMFORT.getFeatureId());
                GLog.w(TAG, "filterFeatures comfort present, add to default position " + item);
                result.add(DEFAULT_NAVBAR_COMFORT_POSITION, item);
            }
        }

        boolean naviAvailability = VehicleConfig.isNaviAvailable(mFeatureSetService);
        if (naviAvailability) {
            NavBarItem item = findItemByFeatureId(result, FeatureSet.FEATURE_NAVI_NAV.getFeatureId());
            if (item == null) {
                item = findItemByFeatureId(mAllNavBarItems, FeatureSet.FEATURE_NAVI_NAV.getFeatureId());
                GLog.w(TAG, "filterFeatures navi present, add to default position " + item);
                result.add(DEFAULT_NAVBAR_NAVI_POSITION, item);
            }
        }

        String logString = String.format(Locale.US, "filterFeatures(%s) => %s",
                items, result);
        GLog.d(TAG, logString);
        GLog.d(TAG, "filterFeatures(). result.size() = " + result.size());
        return result;
    }

    @Override
    public void saveApplications(List<NavBarItem> navBarItems, final int lineConfiguration) {
        String logString = String.format(Locale.US, "saveApplications(%s, %d)",
                navBarItems, lineConfiguration);
        GLog.d(TAG, logString);

        ContentValues contentValues = new ContentValues();
        contentValues.put(PersonalAccountListenerConstants.COLUMN_DATA_KEY,
                NAVIGATION_BAR_APPLICATIONS_SETTING_KEY);
        contentValues.put(PersonalAccountListenerConstants.COLUMN_DATA_VALUE,
                convertNavBarItemsToString(NAVIGATION_BAR_APPLICATIONS_SETTING_KEY, navBarItems, lineConfiguration));

        int saveOperationStatus = mContext.getContentResolver().update(NAVIGATION_BAR_URI,
                contentValues, null, null);
        GLog.w(TAG, "Save operation status: " + saveOperationStatus);
    }

    private void updateCarDependentIconsIfNeeded(int lineConfiguration,@Nullable String vehicleModel) {
        if (lineConfiguration != mCurrentVehicleLine || !Objects.equals(mCurrentVehicleModel, vehicleModel)) {
            mCurrentVehicleLine = lineConfiguration;
            mCurrentVehicleModel = vehicleModel;

            final Map<String, Integer> icons = CarMenuBarIconProvider
                    .getMenuBarDefaultIcons(lineConfiguration, vehicleModel);

            mAllNavBarItems.forEach(item -> {
                final Integer resId = icons.get(item.getId());
                if (resId != null) {
                    item.setImageResId(resId);
                }
            });
        }
    }

    private List<NavBarItem> parseStringPresentation(String key, String jsonString, List<NavBarItem> defaultItems, int currentVehicleLineConfiguration) {
        JSONObject obj;
        JSONArray array = null;
        List<NavBarItem> navBarItems = new ArrayList<>();
        int vehicleLineConfig;
        try {
            obj = new JSONObject(jsonString);
            vehicleLineConfig = obj.getInt(KEY_VEHICLE_LINE);
            GLog.w(TAG, " currentVehicleLineConfiguration " + currentVehicleLineConfiguration +
                    "vehicleLineConfig " + vehicleLineConfig);
            if (currentVehicleLineConfiguration == vehicleLineConfig) {
                array = obj.getJSONArray(key);
            }
        } catch (JSONException e) {
            GLog.w(TAG, "Error occurs during JSON object parsing... ");
        }
        if (array != null && array.length() > 0) {
            JSONObject object;
            for (int i = 0; i < array.length(); i++) {
                try {
                    object = array.getJSONObject(i);

                    String keyName = object.getString(KEY_NAME);
                    int keyFeatureId = object.getInt(KEY_FEATURE_ID);
                    NavBarItem navBarItem = findItemById(defaultItems, keyName, keyFeatureId);

                    if (navBarItem != null) {
                        if (object.has(DYNAMIC_ICON)) {
                            String bitmapFromString = object.getString(DYNAMIC_ICON);
                            Bitmap bitmap = GraphicUtils.stringToBitmap(bitmapFromString);
                            if (bitmap != null) {
                                Icon dynamicIcon = Icon.createWithBitmap(bitmap);
                                navBarItem.setDynamicIcon(dynamicIcon);
                            }
                        }

                        if (object.has(DYNAMIC_LABEL)) {
                            String dynamicLabel = object.getString(DYNAMIC_LABEL);
                            navBarItem.setDynamicLabel(dynamicLabel);
                        }

                        if (object.has(DYNAMIC_PACKAGE)) {
                            String dynamicPackage = object.getString(DYNAMIC_PACKAGE);
                            navBarItem.setDynamicPackageName(dynamicPackage);
                        }

                        if (object.has(DYNAMIC_ICON_RES)) {
                            String dynamicIconResName = object.getString(DYNAMIC_ICON_RES);
                            navBarItem.setDynamicIconResName(dynamicIconResName);
                        }
                        navBarItems.add(navBarItem);
                    }
                } catch (JSONException e) {
                    GLog.w(TAG, "Error occurs during attempt to create FavoriteItem from string...");
                }
            }
        } else {
            GLog.w(TAG, "no JSONArray data, return default");
            navBarItems = defaultItems;
        }
        if (navBarItems.isEmpty()) {
            GLog.w(TAG, "no items, return default");
            navBarItems = defaultItems;
        }

        String logString = String.format(Locale.US, "parseStringPresentation(%s, %s, %s, %d) => %s",
                key, jsonString, defaultItems, currentVehicleLineConfiguration, navBarItems);
        GLog.d(TAG, logString);
        return navBarItems;
    }

    private NavBarItem findItemById(List<NavBarItem> defaultItems, final String id, final int featureId) {
        NavBarItem result = null;
        for (NavBarItem navBarItem : defaultItems) {
            if (navBarItem.getId() != null && navBarItem.getId().equals(id) && navBarItem.getFeatureId() == featureId) {
                result = navBarItem;
            }
        }

        String logString = String.format(Locale.US, "findItemById(%s, %s, %d) => %s",
                defaultItems, id, featureId, result);
        GLog.d(TAG, logString);
        return result;
    }

    private NavBarItem findItemByFeatureId(List<NavBarItem> defaultItems, final int featureId) {
        NavBarItem result = null;
        for (NavBarItem navBarItem : defaultItems) {
            if (navBarItem.getFeatureId() == featureId) {
                result = navBarItem;
            }
        }

        String logString = String.format(Locale.US, "findItemById(%s, %d) => %s",
                defaultItems, featureId, result);
        GLog.d(TAG, logString);
        return result;
    }

    private String convertNavBarItemsToString(String key, List<NavBarItem> items, int vehicleLineConfiguration) {
        List<NavBarItem> itemsToBeSaved = items;
        JSONStringer stringer = new JSONStringer();
        try {
            stringer.object();
            stringer.key(key).array();
            for (int i = 0; i < itemsToBeSaved.size(); i++) {
                NavBarItem navBarItem = itemsToBeSaved.get(i);
                String id = navBarItem.getId();
                int featureId = navBarItem.getFeatureId();

                String dynamicBmpString = null;
                if (navBarItem.getDynamicIcon() != null) {
                    dynamicBmpString = GraphicUtils.drawableToString(navBarItem.getDynamicIcon().loadDrawable(mContext));
                }

                stringer.object().key(KEY_NAME).value(id).key(KEY_FEATURE_ID).value(featureId).key(DYNAMIC_ICON).value(dynamicBmpString).
                        key(DYNAMIC_LABEL).value(navBarItem.getDynamicLabel()).
                        key(DYNAMIC_PACKAGE).value(navBarItem.getDynamicPackageName()).
                        key(DYNAMIC_ICON_RES).value(navBarItem.getDynamicIconResName()).
                        endObject();
            }
            stringer.endArray().key(KEY_VEHICLE_LINE).value(vehicleLineConfiguration).endObject();
        } catch (JSONException e) {
            GLog.w(TAG, "Error occurs during attempt to convert Favorites to string presentation...");
        }

        String result = stringer.toString();

        String logString = String.format(Locale.US, "convertNavBarItemsToString(%s, %s, %d) => %s",
                key, items, vehicleLineConfiguration, result);
        GLog.d(TAG, logString);
        return result;
    }
}
