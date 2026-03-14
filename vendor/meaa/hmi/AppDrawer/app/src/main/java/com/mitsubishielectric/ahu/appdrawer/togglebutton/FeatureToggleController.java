/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.appdrawer.togglebutton;

import android.annotation.SuppressLint;
import android.content.Context;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.appdrawer.utils.BackgroundHandler;
import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.lib.comfortseatserviceinterface.ControlItem;
import com.mitsubishielectric.ahu.lib.comfortseatserviceinterface.IComfortControlInterface;
import com.mitsubishielectric.ahu.lib.comfortseatserviceinterface.IComfortControlListener;
import com.mitsubishielectric.ahu.lib.commonappdrawer.controllers.FeatureStatus;

import java.util.Collections;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

import static com.mitsubishielectric.ahu.appdrawer.togglebutton.FeatureType.UNDEFINED;

/**
 * Created by dmytro.s.morozov@globallogic.com on 14.07.20.
 */
public final class FeatureToggleController implements FeatureToggle, FeatureStatus {

    private static final String TAG = FeatureToggleController.class.getSimpleName();

    private static final int STATE_RELEASED = 0;
    private static final int STATE_PRESSED = 1;

    public interface StatusListener {
        void onFeatureLevelChanged(FeatureType featureType);
    }

    private FeatureType[] mFeatureTypes;
    private final Set<StatusListener> mStatusListeners = Collections.synchronizedSet(new HashSet<>());

    private IComfortControlInterface mComfortControl;
    private ComfortControlServiceProvider mComfortControlServiceProvider;

    private FeatureToggleController() {
    }

    public static FeatureToggleController getInstance() {
        return InstanceHolder.sInstance;
    }

    public void init(Context context) {
        mFeatureTypes = FeatureType.values();
        mComfortControlServiceProvider = new ComfortControlServiceProvider(context,
                comfortSeatServiceInterface -> {
                    GLog.d(TAG, "setComfortControl() " + comfortSeatServiceInterface);
                    try {
                        if (comfortSeatServiceInterface.getComfortControlInterfcae() != null) {
                            mComfortControl =
                                    comfortSeatServiceInterface.getComfortControlInterfcae();
                            BackgroundHandler.getInstance().post(() -> {
                                initControlLevels();
                                subscribeControlLevelChanges();
                            });
                        } else {
                            GLog.w(TAG, "mInterface.getComfortControlInterfcae() is null");
                        }
                    } catch (RemoteException remoteException) {
                        GLog.d(TAG, remoteException.getMessage());
                    }

                });
    }

    public void tearDown() {
        mComfortControlServiceProvider.destroy();
        mComfortControlServiceProvider = null;
        mStatusListeners.clear();
        unsubscribeControlLevelChanges();
    }

    public void subscribeStatusListener(StatusListener listener) {
        GLog.d(TAG, "subscribeStatusListener() listener: " + listener);
        mStatusListeners.add(listener);
    }

    public void unsubscribeStatusListener(StatusListener listener) {
        GLog.d(TAG, "unsubscribeStatusListener() listener: " + listener);
        mStatusListeners.remove(listener);
    }

    private void initControlLevels() {
        GLog.d(TAG, "initControlLevels()");
        for (int i = 1; i < mFeatureTypes.length; i++) {
            FeatureType feature = mFeatureTypes[i];
            String logFeature = String.format(Locale.US,
                    "initControlLevels(). FeatureEmpty = %s", feature);
            GLog.d(TAG, logFeature);

            try {
                ControlItem controlItem = mComfortControl.getControlItemStatus(feature.getId());
                if (controlItem != null) {
                    feature.setCurrentLevel(controlItem.getCurrentStatus());
                    String logFeatureInit = String.format(Locale.US,
                            "initControlLevels(). FeatureInit = %s", feature);
                    GLog.d(TAG, logFeatureInit);
                    mStatusListeners.forEach(statusListener ->
                            statusListener.onFeatureLevelChanged(feature));
                }
            } catch (RemoteException e) {
                String logString = String.format(Locale.US,
                        "getControlItemStatus(%d) failed. Error: %s",
                        feature.getId(), e.getMessage());
                GLog.d(TAG, logString);
            }
        }
    }

    private void subscribeControlLevelChanges() {
        GLog.d(TAG, "subscribeControlLevelChanges()");

        if (mComfortControl == null) {
            GLog.d(TAG, "subscribeControlLevelChanges failed, mComfortControl is null");
            return;
        }

        try {
            mComfortControl.setComfortControlListener(new IComfortControlListener.Stub() {
                @Override
                public void notifyControlItemStatus(final ControlItem item) throws RemoteException {
                    int controlItemId = item.getControlItemId();
                    int level = item.getCurrentStatus();

                    String logStatusChanged = String.format(Locale.US,
                            "notifyControlItemStatus(%s). Id = %d. Level = %d",
                            item, controlItemId, level);
                    GLog.d(TAG, logStatusChanged);

                    if (controlItemId < mFeatureTypes.length) {
                        FeatureType feature = mFeatureTypes[controlItemId];
                        feature.setCurrentLevel(level);
                        mStatusListeners.forEach(statusListener ->
                                statusListener.onFeatureLevelChanged(feature));
                    }
                }
            });
        } catch (RemoteException e) {
            String logError = String.format(Locale.US,
                    "setComfortControlListener() failed. Error: %s", e.getMessage());
            GLog.d(TAG, logError);
        }
    }

    private void unsubscribeControlLevelChanges() {
        GLog.d(TAG, "unsubscribeControlLevelChanges()");

        if (mComfortControl == null) {
            GLog.d(TAG, "unsubscribeControlLevelChanges failed, mComfortControl is null");
            return;
        }

        try {
            mComfortControl.setComfortControlListener(new IComfortControlListener.Stub() {
                @Override
                public void notifyControlItemStatus(final ControlItem item) throws RemoteException {
                }
            });
        } catch (RemoteException e) {
            String logError = String.format(Locale.US,
                    "setComfortControlListener() failed. Error: %s", e.getMessage());
            GLog.d(TAG, logError);
        }
    }

    @Override
    public void switchFeatureLevel(String appName) {
        String logString = String.format(Locale.US, "switchFeatureLevel(%s)", appName);
        GLog.d(TAG, logString);
        if (mComfortControl == null) {
            String logError = String.format(Locale.US,
                    "switchFeatureLevel(%s) FAILED. mComfortControl is NULL",
                    appName);
            GLog.d(TAG, logError);
            return;
        }
        for (int i = 0; i < mFeatureTypes.length; i++) {
            FeatureType feature = mFeatureTypes[i];
            if (appName.equals(feature.getPackageName())) {
                try {
                    mComfortControl.setControlItemStatus(feature.getId(), STATE_PRESSED);

                    GLog.d(TAG, logString + " SUCCESS");
                } catch (RemoteException e) {
                    String logError = String.format(Locale.US,
                            "setControlItemStatus(%d) failed. Error: %s",
                            feature.getId(), e.getMessage());
                    GLog.d(TAG, logError);
                }
                return;
            }
        }
    }

    public final FeatureType getFeatureType(final String packageName) {
        String logString = String.format(Locale.US, "getFeatureType(%s)", packageName);
        GLog.d(TAG, logString);

        for (int i = 0; i < mFeatureTypes.length; i++) {
            FeatureType feature = mFeatureTypes[i];
            if (packageName.equals(feature.getPackageName())) {
                String logResult = String.format(Locale.US,
                        "getFeatureType(%s) => %s", packageName, feature.toString());
                GLog.d(TAG, logResult);

                return feature;
            }
        }
        FeatureType result = UNDEFINED;
        String logUndefined = String.format(Locale.US,
                "getFeatureType(%s) => %s", packageName, result);
        GLog.d(TAG, logUndefined);

        return result;
    }

    @Override
    public boolean isFeatureEnabled(final String packageName) {
        FeatureType feature = getFeatureType(packageName);
        boolean result = feature.getCurrentLevel() != FeatureLevel.INACTIVE &&
                !isDisabledToggleButtonForCurrentLevel(feature);
        String logResult = String.format(Locale.US,
                "isFeatureEnabled(%s): %b", packageName, result);
        GLog.d(TAG, logResult);
        return result;
    }

    public boolean isFeatureEnabled(final FeatureType feature) {
        boolean result = feature.getCurrentLevel() != FeatureLevel.INACTIVE &&
                !isDisabledToggleButtonForCurrentLevel(feature);
        String logResult = String.format(Locale.US,
                "isFeatureEnabled(%s): %b", feature.getPackageName(), result);
        GLog.d(TAG, logResult);
        return result;
    }

    private boolean isDisabledToggleButtonForCurrentLevel(FeatureType featureType) {
        boolean result = false;
        if (featureType.equals(FeatureType.MIRROR_DIMMER)
                && featureType.getCurrentLevel() == FeatureLevel.TWO) {
            result = true;
        }
        String logResult = String.format(Locale.US, "isDisabledToggleButton(%s) => %s",
                featureType.getPackageName(), result);
        GLog.d(TAG, logResult);
        return result;
    }

    private static class InstanceHolder {
        @SuppressLint("StaticFieldLeak")
        static final FeatureToggleController sInstance = new FeatureToggleController();
    }
}
