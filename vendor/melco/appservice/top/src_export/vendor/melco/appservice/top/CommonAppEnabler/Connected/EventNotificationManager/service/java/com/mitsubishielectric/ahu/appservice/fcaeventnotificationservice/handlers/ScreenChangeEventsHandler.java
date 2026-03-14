/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.fcaeventnotificationservice.handlers;

import static com.fca.uconnect.managers.IEventNotificationManager.EXTRA_LAYER_NAME;
import static com.fca.uconnect.managers.IEventNotificationManager.EXTRA_SCREEN_NAME;
import static com.fca.uconnect.managers.IEventNotificationManager.EXTRA_STATE;
import static com.fca.uconnect.managers.IEventNotificationManager.EXTRA_TIMESTAMP;

import android.graphics.Rect;
import android.os.Bundle;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.fcaeventnotificationservice.EventsDispatcher;
import com.mitsubishielectric.ahu.appservice.fcaeventnotificationservice.EventNotificationLog;
import com.mitsubishielectric.ahu.appservice.fcaeventnotificationservice.FcaEventNotificationServiceLog;
import com.mitsubishielectric.ahu.appservice.fcaeventnotificationservice.FirmwareEventsManager;
import com.mitsubishielectric.ahu.appservice.fcaeventnotificationservice.adapters.AospAdapter;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.efw.lib.popupservice.IPopupObserver;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupManager;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupStatus;
import com.mitsubishielectric.ahu.lib.utillib.Utils;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

/**
 * This unit is responsible for monitoring ScreenChange events using PopupService
 * and ActivityManager (over AospAdapter unit).
 */
public final class ScreenChangeEventsHandler {
    private static final String EMPTY_STRING = "";
    // if the current display size is less than this value,
    // show projection activity will occupy the whole display.
    private static double SHOW_PROJECTION_LIMIT_DISPLAY_SIZE = 8.0d;
    private static String SHOW_PROJECTION_ACTIVITY_NAME =
            "com.mitsubishielectric.ahu.appservice.showprojection";

    // Early Loading Singletone
    private final static ScreenChangeEventsHandler INSTANCE = new ScreenChangeEventsHandler();

    private String mPrevNotifiedTopActivity = EMPTY_STRING;
    private LayerType mPrevNotifiedLayerType;

    private final Lock mScreenChangeLock = new ReentrantLock();

    private PopupManager mPopupManager = null;

    private final AospAdapter.ITopActivityChangeListener mTopActivityChangeListener =
            new AospAdapter.ITopActivityChangeListener() {
        @Override
        public void onTopActivityChanged(String topActivityPkgName) {
            mScreenChangeLock.lock();
            try {
                handleTopActivityChange(topActivityPkgName);
            } finally {
                mScreenChangeLock.unlock();
            }
        }
    };

    private final IPopupObserver mPopupObserver = new IPopupObserver.Stub() {
        @Override
        public void onChange(PopupStatus popupStatus) {
            mScreenChangeLock.lock();
            try {
                sendEvent(LayerType.POPUPS,
                        AospAdapter.getInstance().getTopActivityPackageName(),
                        !isPopupHidden(popupStatus));
            } finally {
                mScreenChangeLock.unlock();
            }
        }
    };

    private ScreenChangeEventsHandler() { }

    public static ScreenChangeEventsHandler getInstance() {
        return INSTANCE;
    }

    private boolean isPopupHidden(PopupStatus popupStatus) {
        boolean isHidden = true;

        if (popupStatus != null) {
            Rect rect = popupStatus.getRect();
            if (rect != null && rect.height() > 0 && rect.width() > 0) {
                isHidden = false;
            }
        }

        return isHidden;
    }

    public void initialize(PopupManager popupManager) {
        mPopupManager = popupManager;
        startMonitoring();
    }

    public void terminate() {
        stopMonitoring();
        mPopupManager = null;
    }

    public void startMonitoring() {
        AospAdapter.getInstance().startActivityStackListener(mTopActivityChangeListener);

        if (mPopupManager != null) {
            try {
                mPopupManager.addObserver(mPopupObserver);
            } catch (RemoteException e) {
                MLog.e(FcaEventNotificationServiceLog.FUNC_ID,
                        FcaEventNotificationServiceLog.LOG_ID_ON_REMOTE_EXCEPTION,
                        Utils.getLastMethodFromThrowable(e));
            }
        }
    }

    public void stopMonitoring() {
        AospAdapter.getInstance().stopActivityStackListener(mTopActivityChangeListener);

        if (mPopupManager != null) {
            try {
                mPopupManager.removeObserver(mPopupObserver);
            } catch (RemoteException e) {
                MLog.w(FcaEventNotificationServiceLog.FUNC_ID,
                        FcaEventNotificationServiceLog.LOG_ID_ON_REMOTE_EXCEPTION,
                        Utils.getLastMethodFromThrowable(e));
            }
        }
    }

    private void handleTopActivityChange(String pkgName) {
        if (sPackageNameToLayerNameMap.containsKey(pkgName)) {
            LayerType layerType = sPackageNameToLayerNameMap.get(pkgName);
            if (layerType == LayerType.VOLATILE) {
                processShowScreenChangeWithVolatileLayerType(pkgName);
            } else {
                processShowScreenChange(pkgName, layerType);
            }
        } else {
            if (!mPrevNotifiedTopActivity.isEmpty()) {
                processHideScreenChange();
            } else {
                MLog.w(EventNotificationLog.FUNC_ID,
                        EventNotificationLog.LOG_ID_SCREEN_EVENT_UNKNOWN_PACKAGENAME,
                        pkgName);
            }
        }
    }

    private void processShowScreenChangeWithVolatileLayerType(String pkgName) {
        if (SHOW_PROJECTION_ACTIVITY_NAME.equals(pkgName)) {
            if (AospAdapter.getInstance().getPhysicalDisplaySize() <
                    SHOW_PROJECTION_LIMIT_DISPLAY_SIZE) {
                processShowScreenChange(pkgName, LayerType.GLOBAL);
            } else {
                processShowScreenChange(pkgName, LayerType.MIDDLE);
            }
        } else {
            MLog.w(EventNotificationLog.FUNC_ID,
                    EventNotificationLog.LOG_ID_SCREEN_EVENT_UNKNOWN_VOLATILE, pkgName);
        }
    }

    private void processShowScreenChange(String pkgName, LayerType layerType) {
        sendEvent(layerType, pkgName, true);

        mPrevNotifiedTopActivity = pkgName;
        mPrevNotifiedLayerType = layerType;
    }

    private void processHideScreenChange() {
        sendEvent(mPrevNotifiedLayerType, mPrevNotifiedTopActivity, false);

        mPrevNotifiedTopActivity = EMPTY_STRING;
    }

    private void sendEvent(LayerType layerType, String screenName, boolean isShown) {
        Bundle bundle = new Bundle();
        bundle.putLong(EXTRA_TIMESTAMP,
                AospAdapter.getInstance().getTimestamp());

        if (layerType != LayerType.GLOBAL) {
            bundle.putString(EXTRA_SCREEN_NAME,
                    // according to requirements, null must be returned if pkgName wasn't determined
                    screenName.isEmpty() ? null : screenName);
        }

        bundle.putString(EXTRA_LAYER_NAME,
                layerType.name());
        bundle.putString(EXTRA_STATE,
                isShown ? "ON" : "OFF");

        MLog.i(EventNotificationLog.FUNC_ID,
                EventNotificationLog.LOG_ID_SCREEN_EVENT_SENT,
                bundle.hashCode(), bundle.toString());

        EventsDispatcher.getInstance().sendBroadcast(
                FirmwareEventsManager.SCREEN_EVENT, bundle);
    }

    // this enum is used to categorize screen changes (that can be caused either by
    // changes in the current tasks stack (activities) or popup occurrence)
    public static enum LayerType {
        GLOBAL,    // attributed to activities that occupy all available screen space
        MIDDLE,    // attributed to activities that occupy only part of available screen space
                   // (status bars, etc)
        POPUPS,    // attributed to popups that are shown over other activities
        VOLATILE   // attributed to activities that have either GLOBAL or MIDDLE layer type
                   // depending on the current system's configuration
    }

    // this map represents the correspondence table between package names of activities
    // and their layer type when they are put at the top of the tasks stack.
    private static final Map<String, LayerType> sPackageNameToLayerNameMap = new HashMap<>();

    static {
        sPackageNameToLayerNameMap.put("com.mitsubishielectric.ahu.app.normalrvc", LayerType.GLOBAL);
        sPackageNameToLayerNameMap.put("com.mitsubishielectric.ahu.appservice.normalrvcappservice", LayerType.GLOBAL);
        sPackageNameToLayerNameMap.put("com.mitsubishielectric.ahu.appservice.normalrvcappservice.action.CAMERA_NOT_IN_POSITION_POPUP", LayerType.GLOBAL);
        sPackageNameToLayerNameMap.put("com.mitsubishielectric.ahu.appservice.normalrvcappservice.action.CAMERA_REMOVE_POPUP", LayerType.GLOBAL);
        sPackageNameToLayerNameMap.put("com.mitsubishielectric.ahu.appservice.normalrvcappservice.action.SHOW_TRAILER_SVC_POPUP", LayerType.GLOBAL);
        sPackageNameToLayerNameMap.put("com.mitsubishielectric.ahu.appservice.showprojection", LayerType.VOLATILE);
        sPackageNameToLayerNameMap.put("com.mitsubishielectric.ahu.appservice.diagservice", LayerType.GLOBAL);
        sPackageNameToLayerNameMap.put("com.mitsubishielectric.ahu.app.dealermode", LayerType.GLOBAL);
        sPackageNameToLayerNameMap.put("com.mitsubishielectric.ahu.app.engmode", LayerType.GLOBAL);
        sPackageNameToLayerNameMap.put("com.mitsubishielectric.ahu.app.fotahmi.presentation.view.TimePickerActivity", LayerType.MIDDLE);
        sPackageNameToLayerNameMap.put("com.mitsubishielectric.ahu.app.wificlientsettings.WifiClientSettingsActivity", LayerType.MIDDLE);
        sPackageNameToLayerNameMap.put("com.mitsubishielectric.ahu.app.rovfotahmi.presentation.view.TimePickerActivity", LayerType.MIDDLE);
        sPackageNameToLayerNameMap.put("com.mitsubishielectric.ahu.app.media.MediaMainActivity", LayerType.MIDDLE);
        sPackageNameToLayerNameMap.put("com.mitsubishielectric.ahu.app.media.MediaShortcutActivity", LayerType.MIDDLE);
        sPackageNameToLayerNameMap.put("com.mitsubishielectric.ahu.app.antitheft", LayerType.MIDDLE);
        sPackageNameToLayerNameMap.put("com.mitsubishielectric.ahu.app.compass", LayerType.MIDDLE);
        sPackageNameToLayerNameMap.put("com.mitsubishielectric.ahu.app.personalaccount", LayerType.MIDDLE);
        sPackageNameToLayerNameMap.put("jp.co.omronsoft.openwnncn.OpenWnnControlPanelZHCN", LayerType.MIDDLE);
        sPackageNameToLayerNameMap.put("jp.co.omronsoft.openwnncn.settings.SettingsKeyboardActivity", LayerType.MIDDLE);
        sPackageNameToLayerNameMap.put("jp.co.omronsoft.openwnnja.OpenWnnControlPanelJAJP", LayerType.MIDDLE);
        sPackageNameToLayerNameMap.put("com.android.inputmethod.latin.setup.SetupActivity", LayerType.MIDDLE);
        sPackageNameToLayerNameMap.put("com.android.inputmethod.latin.permissions.PermissionsActivity", LayerType.MIDDLE);
        sPackageNameToLayerNameMap.put("com.android.inputmethod.latin.setup.SetupWizardActivity", LayerType.MIDDLE);
        sPackageNameToLayerNameMap.put("com.android.inputmethod.latin.settings.SettingsActivity", LayerType.MIDDLE);
        sPackageNameToLayerNameMap.put("com.android.inputmethod.latin.spellcheck.SpellCheckerSettingsActivity", LayerType.MIDDLE);
        sPackageNameToLayerNameMap.put("com.android.inputmethod.dictionarypack.DictionarySettingsActivity", LayerType.MIDDLE);
        sPackageNameToLayerNameMap.put("com.android.inputmethod.dictionarypack.DownloadOverMeteredDialog", LayerType.MIDDLE);
        sPackageNameToLayerNameMap.put("com.android.inputmethod.latin.settings.keyboard.KeyboardSettingsActivity", LayerType.MIDDLE);
        sPackageNameToLayerNameMap.put("jp.co.omronsoft.openwnnko.OpenWnnControlPanelKO", LayerType.MIDDLE);
        sPackageNameToLayerNameMap.put("com.mitsubishielectric.ahu.launcher.presentation.view.driverdistractionpopup.DriverDistractionActivity", LayerType.MIDDLE);
        sPackageNameToLayerNameMap.put("com.mitsubishielectric.ahu.launcher.presentation.view.pageslist.Launcher", LayerType.MIDDLE);
        sPackageNameToLayerNameMap.put("com.mitsubishielectric.ahu.launcher.presentation.view.pageslist.ActivityViewer", LayerType.MIDDLE);
        sPackageNameToLayerNameMap.put("com.mitsubishielectric.ahu.launcher.presentation.view.androidshortcuts.pinned.PinnedShortcutVerifyActivity", LayerType.MIDDLE);
        sPackageNameToLayerNameMap.put("com.android.systemui.service.statusbar.distraction.DriverDistractionActivity", LayerType.MIDDLE);
        sPackageNameToLayerNameMap.put("com.android.systemui.service.statusbar.view.notificationlist.MeaaNotificationActivity", LayerType.MIDDLE);
        sPackageNameToLayerNameMap.put("com.mitsubishielectric.ahu.hmi.meaafragment.MainActivity", LayerType.MIDDLE);
        sPackageNameToLayerNameMap.put("com.mitsubishielectric.ahu.lib.commonappdrawer.DriverDistractionActivity", LayerType.MIDDLE);
        sPackageNameToLayerNameMap.put("com.mitsubishielectric.ahu.appdrawer.MainActivity", LayerType.MIDDLE);
        sPackageNameToLayerNameMap.put("com.mitsubishielectric.ahu.app.appdrawerservice.ShortcutPickerActivity", LayerType.MIDDLE);
        sPackageNameToLayerNameMap.put("com.mitsubishielectric.ahu.app.phone", LayerType.GLOBAL);
        sPackageNameToLayerNameMap.put("com.mitsubishielectric.ahu.app.media.presentation.view.radio.widgets.WidgetPopupPresetContainerActivity", LayerType.MIDDLE);
        sPackageNameToLayerNameMap.put("com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm.widget.SiriusxmWidgetPopupActivity", LayerType.MIDDLE);
        sPackageNameToLayerNameMap.put("com.mitsubishielectric.ahu.app.vehicle", LayerType.MIDDLE);
    }
}
