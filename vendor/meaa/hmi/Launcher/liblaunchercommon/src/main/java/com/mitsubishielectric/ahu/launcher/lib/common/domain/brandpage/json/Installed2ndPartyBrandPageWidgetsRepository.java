/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.launcher.lib.common.domain.brandpage.json;

import android.appwidget.AppWidgetProviderInfo;
import android.text.TextUtils;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.launcher.lib.common.data.common.ProviderCommon;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.common.json.CanArch;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static com.mitsubishielectric.ahu.launcher.lib.common.domain.brandpage.json.HomePageAppWidgetPlacementsItem.KEY_HOME_PAGE_APP_WIDGET_NAME;
import static com.mitsubishielectric.ahu.launcher.lib.common.domain.brandpage.json.HomePageAppWidgetPlacementsItem.KEY_HOME_PAGE_NUMBER;
import static com.mitsubishielectric.ahu.launcher.lib.common.domain.brandpage.json.HomePageAppWidgetPlacementsItem.KEY_PAGE_SIDE;
import static com.mitsubishielectric.ahu.launcher.lib.common.domain.brandpage.json.HomePageAppWidgetPlacementsItem.KEY_WIDGET_SIZE;
import static com.mitsubishielectric.ahu.launcher.lib.common.domain.brandpage.json.VehicleLine.KEY_CAN_ARCHITECTURE_ALT_H;
import static com.mitsubishielectric.ahu.launcher.lib.common.domain.brandpage.json.VehicleLine.KEY_CAN_ARCHITECTURE_ALT_M;
import static com.mitsubishielectric.ahu.launcher.lib.common.domain.brandpage.json.VehicleLine.KEY_CAN_ARCHITECTURE_PNET;
import static com.mitsubishielectric.ahu.launcher.lib.common.domain.brandpage.json.VehicleLine.KEY_CAN_ARCHITECTURE_PNET2;
import static com.mitsubishielectric.ahu.launcher.lib.common.domain.brandpage.json.VehicleLine.KEY_VEHICLE_LINE;

/**
 * Created by Dmytro Morozov (dmytro.s.morozov@globallogic.com)
 */
public class Installed2ndPartyBrandPageWidgetsRepository {

    private static final String TAG = Installed2ndPartyBrandPageWidgetsRepository.class.getSimpleName();

    private static final String PROVIDER_CONTENT_TYPE_WIDGET_VALUE = "widget";
    private static final String KEY_HOME_PAGE_APP_WIDGET = "HomePageAppWidget";

    private final ProviderCommon mProviderCommon;

    public Installed2ndPartyBrandPageWidgetsRepository(final ProviderCommon providerCommon) {
        mProviderCommon = providerCommon;
    }

    public List<HomePageAppWidget> getBrandPageWidgets() {
        GLog.d(TAG, "getBrandPageWidgets()");
        List<HomePageAppWidget> result = new ArrayList<>();

        List<String> metaData = getAllBrandPageWidgetProviderInfo(mProviderCommon)
                .filter(appWidgetProviderInfo -> {
                    String manifestMetaData = mProviderCommon.getMetaDataValueByKey(appWidgetProviderInfo, KEY_HOME_PAGE_APP_WIDGET);
                    return !TextUtils.isEmpty(manifestMetaData);
                })
                .map(appWidgetProviderInfo ->
                        mProviderCommon.getMetaDataValueByKey(appWidgetProviderInfo, KEY_HOME_PAGE_APP_WIDGET))
                .collect(Collectors.toList());

        for (String metaDataWidget : metaData) {
            try {
                JSONObject rootJson = new JSONObject(metaDataWidget);
                getHomePageAppWidget(rootJson).ifPresent(result::add);
            } catch (JSONException exception) {
                GLog.d(TAG, "getBrandPageWidgetMetaData()" + exception.getMessage());
            }
        }

        return result;
    }

    private Optional<HomePageAppWidget> getHomePageAppWidget(JSONObject rootJson) {
        GLog.d(TAG, "getHomePageAppWidget(): " + rootJson);
        try {
            JSONArray placementsJsonArray = rootJson.getJSONArray(HomePageAppWidget.KEY_HOME_PAGE_APP_WIDGET_PLACEMENTS);
            List<HomePageAppWidgetPlacementsItem> placementsList = getPlacements(placementsJsonArray);
            HomePageAppWidget homePageAppWidget = new HomePageAppWidget(placementsList);
            return Optional.of(homePageAppWidget);
        } catch (JSONException e) {
            GLog.d(TAG, "getHomePageAppWidget()" + e.getMessage());
            return Optional.empty();
        }
    }

    private List<HomePageAppWidgetPlacementsItem> getPlacements(final JSONArray placementsJsonArray) {
        GLog.d(TAG, "getPlacements(): " + placementsJsonArray);

        List<HomePageAppWidgetPlacementsItem> result = new ArrayList<>();

        for (int i = 0; i < placementsJsonArray.length(); i++) {
            try {
                JSONObject placementItemJson = placementsJsonArray.getJSONObject(i);
                int pageNumber = placementItemJson.getInt(KEY_HOME_PAGE_NUMBER);
                String pageSideName = placementItemJson.getString(KEY_PAGE_SIDE);
                String widgetName = placementItemJson.getString(KEY_HOME_PAGE_APP_WIDGET_NAME);
                String widgetSize = placementItemJson.getString(KEY_WIDGET_SIZE);
                VehicleLine vehicleLine = getVehicleLine(placementItemJson);

                HomePageAppWidgetPlacementsItem placementItem = new HomePageAppWidgetPlacementsItem(
                        pageNumber, PageSide.create(pageSideName), widgetName, widgetSize, vehicleLine);
                result.add(placementItem);
            } catch (JSONException e) {
                GLog.d(TAG, "getPlacements()" + e.getMessage());
            }
        }
        return result;
    }

    private VehicleLine getVehicleLine(final JSONObject placementItemJson) {
        GLog.d(TAG, "getVehicleLine(): " + placementItemJson);

        JSONObject canArchitecturePnetJson = placementItemJson.optJSONObject(KEY_CAN_ARCHITECTURE_PNET);
        JSONObject canArchitecturePnet2Json = placementItemJson.optJSONObject(KEY_CAN_ARCHITECTURE_PNET2);
        JSONObject canArchitectureAltMJson = placementItemJson.optJSONObject(KEY_CAN_ARCHITECTURE_ALT_M);
        JSONObject canArchitectureAltHJson = placementItemJson.optJSONObject(KEY_CAN_ARCHITECTURE_ALT_H);

        VehicleLine vehicleLine = new VehicleLine();
        vehicleLine.addVehicleLines(CanArch.CAN_ARCH_PNET, getSupportedVehicleLines(canArchitecturePnetJson));
        vehicleLine.addVehicleLines(CanArch.CAN_ARCH_CUSW, getSupportedVehicleLines(canArchitecturePnet2Json));
        vehicleLine.addVehicleLines(CanArch.CAN_ARCH_ALT_MI, getSupportedVehicleLines(canArchitectureAltMJson));
        vehicleLine.addVehicleLines(CanArch.CAN_ARCH_ALT_HI, getSupportedVehicleLines(canArchitectureAltHJson));

        return vehicleLine;
    }

    private List<Integer> getSupportedVehicleLines(final JSONObject canArchitectureJson) {
        List<Integer> result = new ArrayList<>();
        if (canArchitectureJson == null) {
            return result;
        }
        GLog.d(TAG, "getSupportedVehicleLines(): " + canArchitectureJson);

        try {
            JSONArray vehicleLineJsonArray = canArchitectureJson.optJSONArray(KEY_VEHICLE_LINE);
            if (vehicleLineJsonArray != null) {
                for (int i = 0; i < vehicleLineJsonArray.length(); i++) {
                    int vehicleLine = vehicleLineJsonArray.getInt(i);
                    result.add(vehicleLine);
                }
            }
        } catch (JSONException e) {
            GLog.d(TAG, "getCanArchitecture()" + e.getMessage());
        }

        return result;
    }

    private Stream<AppWidgetProviderInfo> getAllBrandPageWidgetProviderInfo(ProviderCommon providerCommon) {
        GLog.d(TAG, "getAllBrandPageWidgetProviderInfo()");

        return providerCommon
                .getProvidersByContentType(PROVIDER_CONTENT_TYPE_WIDGET_VALUE)
                .stream()
                .filter(appWidgetProviderInfo -> {
                    String metaData = providerCommon.getMetaDataValueByKey(appWidgetProviderInfo, KEY_HOME_PAGE_APP_WIDGET);
                    return !metaData.isEmpty();
                });
    }
}
