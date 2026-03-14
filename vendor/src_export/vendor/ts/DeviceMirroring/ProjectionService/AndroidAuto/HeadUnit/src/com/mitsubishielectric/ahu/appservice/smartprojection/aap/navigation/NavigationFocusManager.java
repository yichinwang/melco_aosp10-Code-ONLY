/////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
/////////////////////////////////////////////////////////////////
/// @file    NavigationFocusManager.java
/// @brief    NavigationFocusManager.
/// @details  Navigation status
/// @version 1.0
/// @author  zhangshuo
/// @date    2018-06-08
/////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                     NAME          DESCRIPTION
/// 2018-06-08               zhangshuo         Create.
/////////////////////////////////////////////////////////////////

package com.mitsubishielectric.ahu.appservice.smartprojection.aap.navigation;

import com.google.android.projection.protocol.GalReceiver;
import com.mitsubishielectric.ahu.appservice.smartprojection.aap.sink.GalIntegration;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.LogUtil;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.vehicle.VehicleDataProvider;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.vehicle.VehicleConst;
import com.mitsubishielectric.ahu.appservice.smartprojection.aap.AapController;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import android.content.Context;
import android.car.Car;
import android.car.CarAppFocusManager;
import android.car.CarAppFocusManager.OnAppFocusChangedListener;
import android.car.CarAppFocusManager.OnAppFocusOwnershipCallback;
import android.car.CarNotConnectedException;
import android.content.pm.PackageManager;
import android.content.ServiceConnection;
import android.content.ComponentName;
import android.os.IBinder;

/**
 * An example of how to manage navigation focus transitions between native nav and phone nav.
 */
public class NavigationFocusManager {

    public interface NavigationFocusListener {
        void onNavigationFocusChanged(boolean useNativeNavigation);
    }

    private static final String TAG = NavigationFocusManager.class.getSimpleName();
    private final List<NavigationFocusListener> mListeners = new CopyOnWriteArrayList<>();
    private final GalIntegration mGal;
    private static NavigationFocusManager mNavigationFocusManager;
    private boolean mUseNativeNavigation = true;
    private boolean mHasNativeNavi = false;
    private boolean mAbandonFocus = false;
    private Context mContext = null;
    private Car mCarApi;
    private CarAppFocusManager mCarAppFocusManager;

    /**
     * Get instance of navigation manager.
     */
    public static synchronized NavigationFocusManager getInstance(
        GalIntegration gal, Context context) {
        if (mNavigationFocusManager == null) {
            mNavigationFocusManager = new NavigationFocusManager(gal, context);
        }
        return mNavigationFocusManager;
    }

    /**
     * NavigationFocusManager.
     * @param gal GalIntegration.
     */
    private NavigationFocusManager(GalIntegration gal, Context context) {
        mContext = context;
        mGal = gal;
        mHasNativeNavi = isHasNativeNavi();
        initCarApi();
    }

    /**
     * Handle the phone navigationfocus request.
     * @param focusType focusType:Projected or Native.
     */
    public void handleNavigationFocusRequest(int focusType) {
        LogUtil.info(TAG, "MD sends request focusType:" + focusType
            + " mHasNativeNavi:" + mHasNativeNavi);
        // mGal.galReceiver.sendNavigationFocusState(focusType);
        if (mHasNativeNavi) {
            if (focusType == GalReceiver.NAVIGATION_FOCUS_STATE_PROJECTED) {
                if (isOwningFocus()) {
                    enforceNavigationFocus(false);
                } else {
                    boolean ret = requestNaviFocus();
                    if (!ret) {
                        LogUtil.info(TAG, "request navi focus failed");
                        enforceNavigationFocus(false);
                    }
                }
            } else {
                if (isOwningFocus()) {
                    boolean ret = abandonNaviFocus();
                    if (!ret) {
                        LogUtil.info(TAG, "abandon navi focus failed");
                        enforceNavigationFocus(true);
                    }
                } else {
                    enforceNavigationFocus(true);
                }
            }
        } else {
            mGal.galReceiver.sendNavigationFocusState(GalReceiver.NAVIGATION_FOCUS_STATE_PROJECTED);
        }
    }

    /**
     * Is Has Native Navi.
     */
    private boolean isHasNativeNavi() {
        boolean isHasNativeNavi = false;
        VehicleDataProvider vehicleDataProvider = VehicleDataProvider.getInstance(mContext);
        if (vehicleDataProvider != null) {
            isHasNativeNavi = vehicleDataProvider.isNativeNaviPresent();
        }
        return isHasNativeNavi;
    }

    /**
     * Native  request focus and enforce it.
     * @param useNativeNavigation true or false.
     */
    public void enforceNavigationFocus(boolean useNativeNavigation) {
        LogUtil.info(TAG, "enforceNavigationFocus useNativeNavigation:" + useNativeNavigation);
        if (isAapConnected() && mGal != null) {
            mGal.galReceiver.sendNavigationFocusState(useNativeNavigation
                    ? GalReceiver.NAVIGATION_FOCUS_STATE_NATIVE
                    : GalReceiver.NAVIGATION_FOCUS_STATE_PROJECTED);
            dispatchNavigationFocus(useNativeNavigation);
        }
    }

    /**
     * RegisterListener NavigationFocusListener.
     * @param listener NavigationFocusListener.
     */
    public synchronized void registerListener(NavigationFocusListener listener) {
        if (mListeners.add(listener)) {
            // Send the last value to the new listener.
            listener.onNavigationFocusChanged(mUseNativeNavigation);
        }
    }

    /**
     * UnregisterListener NavigationFocusListener.
     * @param listener NavigationFocusListener.
     */
    public synchronized void unregisterListener(NavigationFocusListener listener) {
        mListeners.remove(listener);
    }

    /**
     * Dispatch the navigation focus.
     * @param useNativeNavigation true or false.
     */
    private synchronized void dispatchNavigationFocus(boolean useNativeNavigation) {
        LogUtil.info(TAG, "dispatchNavigationFocus useNativeNavigation:" + useNativeNavigation);
        if (mUseNativeNavigation != useNativeNavigation) {
            mUseNativeNavigation = useNativeNavigation;
            for (NavigationFocusListener listener : mListeners) {
                listener.onNavigationFocusChanged(mUseNativeNavigation);
            }
        }
    }

    /**
     * Init car api.
     */
    private void initCarApi() {
        if (mContext != null && mContext.getPackageManager() != null) {
            if (mContext.getPackageManager().hasSystemFeature(PackageManager.FEATURE_AUTOMOTIVE)) {
                mCarApi = Car.createCar(mContext, mServiceConnection);
                mCarApi.connect();
            }
        }
    }

    private final ServiceConnection mServiceConnection = new ServiceConnection() {
        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            LogUtil.debug(TAG, "Navi Connected to Car Service");

            try {
                mCarAppFocusManager =
                        (CarAppFocusManager) mCarApi.getCarManager(Car.APP_FOCUS_SERVICE);
            } catch (CarNotConnectedException exception) {
                throw new RuntimeException("Failed to create CarAppFocusManager" + exception);
            }

            try {
                mCarAppFocusManager.addFocusListener(mListenerNav,
                        CarAppFocusManager.APP_FOCUS_TYPE_NAVIGATION);
            } catch (CarNotConnectedException exception) {
                LogUtil.error(TAG, "Failed to register focus listener" +  exception);
            }
        }

        @Override
        public void onServiceDisconnected(ComponentName name) {
            LogUtil.debug(TAG, "Navi Disconnect from Car Service");
        }
    };

    private final CarAppFocusManager.OnAppFocusOwnershipCallback
        mOwnershipNavCallbacks = new OnAppFocusOwnershipCallback() {
            @Override
        public void onAppFocusOwnershipLost(int focus) {
                LogUtil.debug(TAG, "onAppFocusOwnershipLost():" + focus
                    + " mUseNativeNavigation:" + mUseNativeNavigation);
                if (!mUseNativeNavigation) {
                    enforceNavigationFocus(true);
                }
            }

            @Override
        public void onAppFocusOwnershipGranted(int focus) {
                LogUtil.debug(TAG, "onAppFocusOwnershipGranted():" + focus);
                    enforceNavigationFocus(false);
            }
        };

    private final OnAppFocusChangedListener mListenerNav = new OnAppFocusChangedListener() {
        @Override
        public void onAppFocusChanged(int appType, boolean active) {
            LogUtil.debug(TAG, "onAppFocusChanged():" + appType + " " + active
                + " mAbandonFocus:" + mAbandonFocus);
            if (appType == CarAppFocusManager.APP_FOCUS_TYPE_NAVIGATION) {
                if (mAbandonFocus) {
                    mAbandonFocus = false;
                    enforceNavigationFocus(true);
                }
            }
        }
    };

    /**
     * Request navi focus.
     */
    private boolean requestNaviFocus() {
        if (mCarAppFocusManager == null) {
            return false;
        }

        int ret = CarAppFocusManager.APP_FOCUS_REQUEST_FAILED;
        try {
            ret = mCarAppFocusManager.requestAppFocus(CarAppFocusManager.APP_FOCUS_TYPE_NAVIGATION,
                    mOwnershipNavCallbacks);
        } catch (CarNotConnectedException exception) {
            LogUtil.error(TAG, "Failed to set active focus " + exception);
        }
        if (ret == CarAppFocusManager.APP_FOCUS_REQUEST_SUCCEEDED) {
            return true;
        } else {
            return false;
        }
    }

    /**
     * Abandon navi focus.
     */
    private boolean abandonNaviFocus() {
        LogUtil.debug(TAG, "abandonNaviFocus");
        boolean ret = false;
        if (mCarAppFocusManager == null) {
            return ret;
        }

        try {
            mAbandonFocus = true;
            mCarAppFocusManager.abandonAppFocus(mOwnershipNavCallbacks,
                    CarAppFocusManager.APP_FOCUS_TYPE_NAVIGATION);
            ret = true;
        } catch (IllegalArgumentException exception) {
            LogUtil.error(TAG, "Failed to abandon focus " + exception);
        }
        return ret;
    }

    /**
     * Is own focus.
     */
    private boolean isOwningFocus() {
        boolean focus = false;
        if (mCarAppFocusManager == null) {
            return focus;
        }

        try {
            focus = mCarAppFocusManager.isOwningFocus(mOwnershipNavCallbacks,
                    CarAppFocusManager.APP_FOCUS_TYPE_NAVIGATION);
            LogUtil.debug(TAG, "isOwningFocus=" + focus);
        } catch (CarNotConnectedException exception) {
            LogUtil.error(TAG, "isOwningFocus failed " + exception);
        }
        return focus;
    }

    /**
     * Check aap connected or not.
     */
    private boolean isAapConnected() {
        return AapController.getInstance().isAapConnected();
    }
}
