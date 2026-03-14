/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.launcher.lib.common.data.widget.widgettype.systemwidgettype;

import android.appwidget.AppWidgetProviderInfo;
import android.content.Context;
import android.content.pm.PackageManager;
import android.content.res.Resources;
import android.graphics.drawable.Drawable;
import android.os.Bundle;

import com.mitsubishielectric.ahu.appservice.liddataproviderinterface.LidMatchCheckResult;
import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.launcher.lib.common.data.common.ProviderCommon;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.common.json.CanArch;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.config.ConfigManager;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.config.LidDataManager;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.widget.model.WidgetSize;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.widget.widgettype.SystemWidgetType;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Created by Viacheslav Simenenko (viacheslav.simenenko@globallogic.com)
 */

public class SystemWidgetTypeRepository {
    private static final String TAG = SystemWidgetTypeRepository.class.getSimpleName();
    private static final String KEY_DYNAMIC_WIDGET_ICON = "WidgetIcon";
    private static final String KEY_DYNAMIC_WIDGET_LABEL = "WidgetText";
    private static final String KEY_DYNAMIC_WIDGET_USE = "WidgetUse";
    private static final String EXCLUSIONARY_CONDITION_PREFIX = "!";
    private static final String WIDGET_PROVIDER_CONTENT_TYPE_VALUE = "widget";
    private static final String SUPPORTS_SIZES = "supports-sizes";
    private static final String SUPPORTED_2ND_PARTY_PACKAGES = "com.fca.uconnect";
    private final ProviderCommon mProviderCommon;
    private final ConfigManager mConfigManager;
    private final LidDataManager mLidDataManager;
    private final Context mContext;

    public SystemWidgetTypeRepository(ProviderCommon providerCommon, ConfigManager configManager,
                                      LidDataManager lidDataManager, Context context) {
        mProviderCommon = providerCommon;
        mConfigManager  = configManager;
        mLidDataManager = lidDataManager;
        mContext = context;
    }

    public List<SystemWidgetType> getSystemWidgetTypes() {
        GLog.d(TAG, "getSystemWidgetTypes()");
        List<AppWidgetProviderInfo> appWidgetProviderInfos =
                mProviderCommon.getProvidersByFilter(appWidgetProviderInfo -> {
                    boolean result = false;
                    String value = appWidgetProviderInfo.provider.getPackageName();
                    if (value.startsWith(SUPPORTED_2ND_PARTY_PACKAGES)) {
                        result = true;
                    }
                    return result;
                });
        return appWidgetProviderInfos.stream()
                .map(this::mapToShortcutCategory)
                .collect(Collectors.toList());
    }

    private SystemWidgetType mapToShortcutCategory(AppWidgetProviderInfo providerInfo) {
        GLog.d(TAG, "mapToShortcutCategory(): "+providerInfo);
        String providerPackageName = providerInfo.provider.getPackageName();

        if (isDynamicWidget(providerInfo)) {
            return getDynamicSystemWidgetType(providerInfo);
        } else if (providerPackageName.equals("com.fca.uconnect.phev") ||
                providerPackageName.equals("com.fca.uconnect.batteryvehicle")) {
            return getCustomSystemWidgetType(providerInfo);
        } else {
            return getRegularSystemWidgetType(providerInfo);
        }
    }

    private SystemWidgetType getSystemWidgetType(Drawable icon, String label, AppWidgetProviderInfo providerInfo) {
        String name = providerInfo.provider.toString();
        List<WidgetSize> widgetSizes = getSizes(providerInfo);
        return new SystemWidgetType(icon, label, name, providerInfo.provider, widgetSizes);
    }

    private SystemWidgetType getRegularSystemWidgetType(AppWidgetProviderInfo providerInfo) {
        Drawable icon = providerInfo.loadIcon(mContext, mContext.getResources().getDisplayMetrics().densityDpi);
        String label = providerInfo.loadLabel(mContext.getPackageManager());
        return getSystemWidgetType(icon, label, providerInfo);
    }

    private SystemWidgetType getCustomSystemWidgetType(AppWidgetProviderInfo providerInfo) {
        Drawable icon = null;
        String label = null;
        String providerClassName = providerInfo.provider.getClassName();

        if (providerClassName.endsWith(".widgets.BatteryChargeWidget") ||
                providerClassName.endsWith(".widget.BatteryLevelWidget")) {
            icon = mContext.getResources()
                    .getDrawable(hmi.common.resources.R.drawable.ic_charge_schedule, mContext.getTheme());
            label = mContext.getResources()
                    .getString(hmi.common.resources.R.string.home_widget_charge_schedule);
        } else {
            if (providerClassName.endsWith(".widgets.PowerFlowWidget") ||
                    providerClassName.endsWith(".widget.PowerFlowWidget")) {
                icon = mContext.getResources()
                        .getDrawable(hmi.common.resources.R.drawable.ic_powerflow, mContext.getTheme());
                label = mContext.getResources()
                        .getString(hmi.common.resources.R.string.home_widget_battery_usage);
            }
        }

        return getSystemWidgetType(icon, label, providerInfo);
    }

    private SystemWidgetType getDynamicSystemWidgetType(AppWidgetProviderInfo providerInfo) {
        Bundle metaData = mProviderCommon.getMetaData(providerInfo);
        int index = 0;
        String jsonString;

        while ((jsonString = metaData.getString(KEY_DYNAMIC_WIDGET_USE + index)) != null) {
            if (areConditionsMet(getUseConditions(jsonString))) {
                Drawable icon = null;
                String label = null;
                int iconResId = metaData.getInt(KEY_DYNAMIC_WIDGET_ICON + index);
                int labelResId = metaData.getInt(KEY_DYNAMIC_WIDGET_LABEL + index);

                try {
                    String packageName = providerInfo.provider.getPackageName();
                    Resources resources = mContext.getPackageManager()
                            .getResourcesForApplication(packageName);
                    icon = resources.getDrawable(iconResId, mContext.getTheme());
                    label = resources.getString(labelResId);
                } catch (PackageManager.NameNotFoundException e) {
                    GLog.d(TAG, "getDynamicSystemWidgetType(): " + e.getMessage());
                }

                GLog.d(TAG, "getDynamicSystemWidgetType(): icon = " + icon + ", label = " + label);
                if (icon != null && label != null) {
                    return getSystemWidgetType(icon, label, providerInfo);
                }
            }
            index++;
        }
        return getRegularSystemWidgetType(providerInfo);
    }

    private Map<String, String> getUseConditions(String jsonString) {
        CanArch currentCanArch = CanArch.create(mConfigManager.getCanArch());
        Map<String, String> useConditions = new HashMap<>();

        try {
            JSONObject rootJson = new JSONObject(jsonString);
            JSONArray conditionsJson = rootJson.optJSONArray(currentCanArch.getName());

            if (conditionsJson != null) {
                for (int i = 0; i < conditionsJson.length(); i++) {
                    JSONObject installConditionJson = conditionsJson.getJSONObject(i);
                    String logicalId = installConditionJson.keys().next();
                    String canValue = installConditionJson.getString(logicalId);
                    useConditions.put(logicalId, canValue);
                }
            }
        } catch (JSONException e) {
            GLog.d(TAG, "getUseConditions()" + e.getMessage());
        }
        return useConditions;
    }

    private boolean areConditionsMet(Map<String, String> useConditions) {
        Map<String, String> exclusionaryConditions = new HashMap<>();

        useConditions.forEach((logicalId, canValue) -> {
            if (canValue.startsWith(EXCLUSIONARY_CONDITION_PREFIX)) {
                exclusionaryConditions.put(logicalId, canValue.substring(1));
            }
        });
        useConditions.keySet().removeIf(exclusionaryConditions::containsKey);

        boolean result = false;
        List<LidMatchCheckResult> resultList =
                mLidDataManager.checkLidValueMap(useConditions);
        if (resultList != null) {
            result = resultList.stream().anyMatch(LidMatchCheckResult::getResult);
        }

        if (!result) {
            List<LidMatchCheckResult> exclusionaryResultList =
                    mLidDataManager.checkLidValueMap(exclusionaryConditions);
            if (exclusionaryResultList != null && !exclusionaryResultList.isEmpty()) {
                result = exclusionaryResultList.stream().noneMatch(LidMatchCheckResult::getResult);
            }
        }

        return result;
    }

    private boolean isDynamicWidget(AppWidgetProviderInfo providerInfo) {
        return mProviderCommon.
                getMetaDataValueByKey(providerInfo, KEY_DYNAMIC_WIDGET_USE + 0) != null;
    }

    private List<WidgetSize> getSizes(AppWidgetProviderInfo providerInfo) {
        GLog.d(TAG, "getSizes() " + providerInfo);
        //supported all sizes if 2nd party app is present in the system
        List<WidgetSize> widgetSizes = new ArrayList<>();
        widgetSizes.add(WidgetSize.H50_W50);
        widgetSizes.add(WidgetSize.H50_W100);
        widgetSizes.add(WidgetSize.H100_W33);
        widgetSizes.add(WidgetSize.H100_W50);
        return widgetSizes;
    }
}
