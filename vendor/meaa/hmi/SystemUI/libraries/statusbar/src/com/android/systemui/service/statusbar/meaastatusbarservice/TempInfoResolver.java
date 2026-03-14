/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.android.systemui.service.statusbar.meaastatusbarservice;

import android.content.Context;
import android.content.res.Configuration;
import android.graphics.drawable.Icon;
import android.os.RemoteException;
import android.text.BidiFormatter;
import android.text.TextUtils;
import android.view.View;

import com.android.systemui.R;
import com.android.systemui.service.statusbar.model.StatusBarShortcut;
import com.android.systemui.service.statusbar.utils.GraphicUtils;
import com.android.systemui.service.statusbar.utils.Utils;
import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.hmi.common.platformservices.PlatformServicesManager;
import com.mitsubishielectric.ahu.hmi.common.vehicleconfig.VehicleConfig;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;
import com.mitsubishielectric.ahu.hmi.support.systemui.StatusBarSupport;

import static com.android.systemui.service.statusbar.Constants.DISPLAY_TYPE_7_INCH;

/**
 * Created by Oleksandr Stetsko (oleksandr.stetsko@globallogic.com)
 */
public final class TempInfoResolver {
    private static final String LOG_TAG = TempInfoResolver.class.getSimpleName();
    private static final String BLANK_SPACE = " ";
    private static final String DEGREE = "°";
    private static final String INVALID_EXT_TEMP_VALUE = String.valueOf(-1000);
    // used to display the invalid temperature value
    private static final String DASHES = "--";

    private final Context mContext;
    private final StatusBarShortcutsController mStatusBarShortcutsController;
    private final InfoAreaDynamicContentController mInfoAreaDynamicContentController;
    private String mTemperatureValue = null;
    private StatusBarShortcut mStatusBarTemperatureShortcut = null;
    private boolean mExtTemperatureAvailable;

    private PlatformServicesManager mPlatformServicesManager;
    private PlatformServicesManager.ServiceStateChangedCallback mVehicleConfigCallback;

    TempInfoResolver(Context context, StatusBarShortcutsController statusBarShortcutsController,
                     InfoAreaDynamicContentController infoAreaDynamicContentController,
                     PlatformServicesManager platformServicesManager) {
        mContext = context;
        mPlatformServicesManager = platformServicesManager;
        mStatusBarShortcutsController = statusBarShortcutsController;
        mInfoAreaDynamicContentController = infoAreaDynamicContentController;
        subscribeVehicleConfigService(mPlatformServicesManager);
        statusBarShortcutsController.subscribeShortcutsCallbacks(new IShortcutsCallbacks.Stub() {
            @Override
            public void favoritesChanged(String[] favoritesIds) throws RemoteException {

            }

            @Override
            public void shortcutsCleared() throws RemoteException {

            }

            @Override
            public void shortcutAdded(StatusBarShortcut s) throws RemoteException {
                if (Utils.isTempShortcutPackage(s.getPackageName(), mContext)) {
                    mStatusBarTemperatureShortcut = s;
                    GLog.d(LOG_TAG, "Temperature shortcut added");
                    String value = mTemperatureValue;
                    if (TextUtils.isEmpty(mTemperatureValue)) {
                        value = INVALID_EXT_TEMP_VALUE;
                        GLog.d(LOG_TAG, "No temperature value has been provided yet");
                    }
                    updateTemperature(value);
                }
            }

            @Override
            public void shortcutUpdated(StatusBarShortcut s) throws RemoteException {

            }

            @Override
            public void shortcutRemoved(StatusBarShortcut s) throws RemoteException {
                if (Utils.isTempShortcutPackage(s.getPackageName(), mContext)) {
                    mStatusBarTemperatureShortcut = null;
                    GLog.d(LOG_TAG, "Temperature shortcut removed");
                    updateTemperature(mTemperatureValue);
                    if (TextUtils.isEmpty(mTemperatureValue)) {
                        GLog.d(LOG_TAG, "No temperature value has been provided yet");
                    }
                }
            }

            @Override
            public void shortcutClicked(StatusBarShortcut s) throws RemoteException {

            }
        });
    }

    private void subscribeVehicleConfigService(PlatformServicesManager platformServicesManager) {
        platformServicesManager.subscribeVehicleConfigService(mVehicleConfigCallback = binder -> {
            if (binder != null) {
                VehicleConfigManager.setReaderBinder(binder);
                final VehicleConfigManager vehicleConfigManager = VehicleConfigManager.getInstance();
                mExtTemperatureAvailable = VehicleConfig.isExtTempAvailable(vehicleConfigManager);
                GLog.d(LOG_TAG, "mExtTemperatureAvailable = " + mExtTemperatureAvailable);
            }
        });
    }

    void updateTemperature(String value) {
        if (value == null) {
            GLog.d(LOG_TAG, "Can not update temperature, value is null");
            return;
        }
        mTemperatureValue = value;

        String textValue = getTempText(value);
        GLog.d(LOG_TAG, "Setting temperature value " + textValue);
        if (mStatusBarTemperatureShortcut != null) {
            GLog.d(LOG_TAG, "Updating shortcut");
            boolean drawTempUnit = !textValue.equals(DASHES);
            Icon icon = GraphicUtils.drawExtTempToIcon(mContext, textValue, false,
                    drawTempUnit);
            Icon favoritesIcon = GraphicUtils.drawExtTempToIcon(mContext, textValue, true,
                    drawTempUnit);
            mStatusBarShortcutsController.setShortcutIcon(StatusBarSupport.STATUS_BAR_SHORTCUT_TEMP,
                    icon, favoritesIcon, true);
            mInfoAreaDynamicContentController.updateTemperature(null);
        } else {
            String displayType = mContext.getResources().getString(R.string.display_type);
            GLog.d(LOG_TAG, "Updating info area, displayType=" + displayType
                    + ",mExtTemperatureAvailable=" + mExtTemperatureAvailable);
            if (TextUtils.equals(displayType, DISPLAY_TYPE_7_INCH)) {
                mInfoAreaDynamicContentController.updateTemperature(mExtTemperatureAvailable ? textValue : null);
            }
        }
    }

    private String getTempText(String value) {
        Configuration config = mContext.getResources().getConfiguration();
        boolean isLocaleRtl = config.getLayoutDirection() == View.LAYOUT_DIRECTION_RTL;
        String result;
        if (value.equals(INVALID_EXT_TEMP_VALUE)) {
             return DASHES;
        } else {
            result = value + DEGREE;
        }
        if (mStatusBarTemperatureShortcut == null) {
            String extTempSuffix = mContext
                    .getString(hmi.common.resources.R.string.vf_service_ext_text);
            if (isLocaleRtl) {
                result = BidiFormatter.getInstance().unicodeWrap(result);
            }
            result += BLANK_SPACE + extTempSuffix;
        }
        return result;
    }

    public static String getDefaultTempText() {
        return DASHES;
    }

    void onConfigChanged() {
        updateTemperature(mTemperatureValue);
    }

    public final void tearDown() {
        GLog.d(LOG_TAG, "tearDown: ");
        if (mVehicleConfigCallback != null) {
            mPlatformServicesManager.unsubscribe(mVehicleConfigCallback);
        }
        mPlatformServicesManager = null;
    }
}
