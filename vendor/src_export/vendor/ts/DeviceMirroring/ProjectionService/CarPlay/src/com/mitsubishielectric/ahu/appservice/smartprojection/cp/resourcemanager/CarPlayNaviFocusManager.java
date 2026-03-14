/////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
/////////////////////////////////////////////////////////////////
/// @file    CarPlayNaviFocusManager.java
/// @brief    CarPlayNaviFocusManager.
/// @details  CarPlayNaviFocusManager.
/// @version 1.0
/// @author  Yanghanyu
/// @date    2018-06-13
/////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                     NAME          DESCRIPTION
/// 2020-02-28               Yanghanyu         Create.
/////////////////////////////////////////////////////////////////

package com.mitsubishielectric.ahu.appservice.smartprojection.cp.resourcemanager;

import android.os.Bundle;
import android.os.Message;
import android.os.Looper;
import android.os.HandlerThread;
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

import com.android.internal.util.State;
import com.android.internal.util.StateMachine;
import com.android.internal.util.IState;

import com.mitsubishielectric.ahu.appservice.smartprojection.cp.ts.CarPlayStack;
import com.mitsubishielectric.ahu.appservice.smartprojection.cp.ts.CpStackConst;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.LogUtil;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.vehicle.VehicleDataProvider;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.vehicle.VehicleConst;

/**
 * Navigation focus Manager module between CarPlay navi and native nav.
 */

public class CarPlayNaviFocusManager {

    private static final String TAG = "CarPlayNaviFocusManager";
    private static CarPlayNaviFocusManager mCarPlayNaviFocusManager;
    private AudioResourceManager mAudioResourceManager = null;
    private boolean mHasNativeNavi = false;
    private boolean mTbtActivity = false;
    private Context mContext = null;
    private Car mCar;
    private CarAppFocusManager mCarAppFocusManager;
    private NaviFocusStateMachine mNaviFocusStateMachine;

    private static final int CARPLAY_NAVI_START      = 1;
    private static final int CARPLAY_NAVI_STOP       = 2;
    private static final int TOMTOM_NAVI_START       = 3;
    private static final int TOMTOM_NAVI_STOP        = 4;
    private static final int REQUEST_SUCCESS         = 5;
    private static final int RESUEST_FAIL            = 6;

    /**
     * Construct of the class.
     */
    public CarPlayNaviFocusManager(AudioResourceManager audiomanager) {
        mAudioResourceManager = audiomanager;

        mCarPlayNaviFocusManager = this;

        HandlerThread naviFocusManagerThread = new HandlerThread("naviFocusManagerThread");
        naviFocusManagerThread.start();
        mNaviFocusStateMachine = new NaviFocusStateMachine(TAG, naviFocusManagerThread.getLooper());
        mNaviFocusStateMachine.start();
    }

    /**
     * Using to start Carapi.
     */
    public void initNaviFocus(Context context) {
        mContext = context;
        mHasNativeNavi = isHasNativeNavi();
        initCarNavi();
    }

    public void initHasNativeNavi() {
        mHasNativeNavi = isHasNativeNavi();
    }

    /**
     *  Obtain an instance of the CarPlayNaviFocusManager class.
     *  This is the generic method to get an instance of the class. The first instance should be
     *  retrieved using the getInstanceWithContext method.
     */
    public static CarPlayNaviFocusManager getInstance() {
        if (mCarPlayNaviFocusManager == null) {
            throw new IllegalStateException(
                    "Attempted to retrieve a handler before constructor was called.");
        }
        return mCarPlayNaviFocusManager;
    }

    private class NaviFocusStateMachine extends StateMachine {

        public NaviFocusStateMachine(String name, Looper looper) {
            super(name, looper);

            addState(mIdleState);
            addState(mRequiringFocusState);
            addState(mCarPlayNaviState);
            addState(mNativeNaviState);

            setInitialState(mIdleState);
        }

        private IdleState            mIdleState = new IdleState();
        private RequiringFocusState  mRequiringFocusState = new RequiringFocusState();
        private CarPlayNaviState     mCarPlayNaviState = new CarPlayNaviState();
        private NativeNaviState      mNativeNaviState = new NativeNaviState();

        private IState mCurState = mIdleState;

        class IdleState extends State {
            @Override
            public void enter() {
                mCurState = mIdleState;
                LogUtil.info(TAG, "IdleState enter");
            }

            @Override
            public boolean processMessage(Message message) {
                boolean retVal;
                switch (message.what) {
                    case CARPLAY_NAVI_START: {
                        LogUtil.info(TAG, "IdleState CarPlay navi start and send request to accessory");
                        transitionTo(mRequiringFocusState);
                        retVal = HANDLED;
                        break;
                    }
                    case TOMTOM_NAVI_START: {
                        LogUtil.info(TAG, "IdleState Nativr navi start and send request to phone");
                        CarPlayStack.getInstance().requestNavigationFocus();
                        transitionTo(mNativeNaviState);
                        retVal = HANDLED;
                        break;
                    }
                    default:
                        retVal = NOT_HANDLED;
                        break;
                }
                return retVal;
            }
        }

        class RequiringFocusState extends State {
            @Override
            public void enter() {
                mCurState = mRequiringFocusState;
                requestCpNaviFocus();
                LogUtil.info(TAG, "RequiringFocusState enter");
            }

            @Override
            public boolean processMessage(Message message) {
                boolean retVal;

                switch (message.what) {
                    case REQUEST_SUCCESS: {
                        LogUtil.info(TAG, "RequiringFocusState requset success");
                        transitionTo(mCarPlayNaviState);
                        retVal = HANDLED;
                        break;
                    }
                    case RESUEST_FAIL: {
                        LogUtil.info(TAG, "RequiringFocusState requset fail and send request to phone");
                        CarPlayStack.getInstance().requestNavigationFocus();
                        transitionTo(mIdleState);
                        retVal = HANDLED;
                        break;
                    }
                    case TOMTOM_NAVI_START: {
                        LogUtil.info(TAG, "RequiringFocusState tomtom navi start and send request to phone");
                        CarPlayStack.getInstance().requestNavigationFocus();
                        transitionTo(mNativeNaviState);
                        retVal = HANDLED;
                        break;
                    }
                    default:
                        retVal = NOT_HANDLED;
                        break;
                }
                return retVal;
            }
        }

        class CarPlayNaviState extends State {
            @Override
            public void enter() {
                mCurState = mCarPlayNaviState;
                LogUtil.info(TAG, "CarPlayNaviState enter");
            }

            @Override
            public boolean processMessage(Message message) {
                boolean retVal;
                switch (message.what) {
                    case CARPLAY_NAVI_STOP: {
                        LogUtil.info(TAG, "CarPlayNaviState CarPlay navi stop");
                        releaseCpNaviFocus();
                        transitionTo(mIdleState);
                        retVal = HANDLED;
                        break;
                    }
                    case TOMTOM_NAVI_START: {
                        LogUtil.info(TAG, "CarPlayNaviState tomtom navi start and send request to phone");
                        CarPlayStack.getInstance().requestNavigationFocus();
                        transitionTo(mNativeNaviState);
                        retVal = HANDLED;
                        break;
                    }
                    default:
                        retVal = NOT_HANDLED;
                        break;
                }
                return retVal;
            }
        }

        class NativeNaviState extends State {
            @Override
            public void enter() {
                mCurState = mNativeNaviState;
                LogUtil.info(TAG, "NativeNaviState enter");
            }

            @Override
            public boolean processMessage(Message message) {
                boolean retVal;
                switch (message.what) {
                    case CARPLAY_NAVI_START: {
                        LogUtil.info(TAG, "NativeNaviState carplay navi start and send request to accessory");
                        transitionTo(mRequiringFocusState);
                        retVal = HANDLED;
                        break;
                    }
                    case TOMTOM_NAVI_STOP: {
                        LogUtil.info(TAG, "NativeNaviState native navi stop and send relese to phone");
                        CarPlayStack.getInstance().releaseNavigationFocus();
                        transitionTo(mIdleState);
                        retVal = HANDLED;
                        break;
                    }
                    default:
                        retVal = NOT_HANDLED;
                        break;
                }
                return retVal;
            }
        }

        /**
         * If the CarPlay navi start ,this API will be called.
         */
        public void requestCpNaviFocus() {
            if (mHasNativeNavi) {
                if (isOwningFocus()) {
                    // do nothing
                } else {
                    boolean res = requestNaviFocus();
                    if (!res) {
                        this.sendMessage(RESUEST_FAIL);
                        LogUtil.info(TAG, "request navi focus failed");
                    } else {
                        LogUtil.info(TAG, "request navi focus success");
                        this.sendMessage(REQUEST_SUCCESS);
                    }
                }
            } else {
                // do nothing
            }
        }

        /**
         * If the CarPlay navi stop ,this API will be called.
         */
        public void releaseCpNaviFocus() {
            if (mHasNativeNavi) {
                if (isOwningFocus()) {
                    boolean res = abandonNaviFocus();
                    if (!res) {
                        LogUtil.info(TAG, "release navi focus failed");
                        CarPlayStack.getInstance().releaseNavigationFocus();
                    }
                }
            } else {
                // do nothing
            }
        }

        private final CarAppFocusManager.OnAppFocusOwnershipCallback
            mOwnershipNavCallbacks = new OnAppFocusOwnershipCallback() {
                @Override
            public void onAppFocusOwnershipLost(int focus) {
                    LogUtil.info(TAG, "onAppFocusOwnershipLost():" + focus);
                    // TomTom start ,send request navi to phone.
                    mNaviFocusStateMachine.sendMessage(TOMTOM_NAVI_START);
                }

                @Override
            public void onAppFocusOwnershipGranted(int focus) {
                    LogUtil.info(TAG, "onAppFocusOwnershipGranted():" + focus);
                    mNaviFocusStateMachine.sendMessage(REQUEST_SUCCESS);
                    // CarPlay is on navi focus
                    // do nothing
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
            LogUtil.info(TAG, "abandonNaviFocus");
            boolean ret = false;
            if (mCarAppFocusManager == null) {
                return ret;
            }

            try {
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
                LogUtil.info(TAG, "isOwningFocus=" + focus);
            } catch (CarNotConnectedException exception) {
                LogUtil.error(TAG, "isOwningFocus failed " + exception);
            }
            return focus;
        }

        public IState getCurState() {
            return mCurState;
        }
    }

    /**
     * When CarPlay navi start , the api will be called.
     */
    public void carPlayNaviStart() {
        if (mHasNativeNavi) {
            mNaviFocusStateMachine.sendMessage(CARPLAY_NAVI_START);
        }
    }

    /**
     * When CarPlay navi stop , the api will be called.
     */
    public void carPlayNaviStop() {
        if (mHasNativeNavi) {
            mNaviFocusStateMachine.sendMessage(CARPLAY_NAVI_STOP);
        }
    }

    /**
     * Init car api.
     */
    private void initCarNavi() {
        if (mContext != null && mContext.getPackageManager() != null) {
            if (mContext.getPackageManager().hasSystemFeature(PackageManager.FEATURE_AUTOMOTIVE)) {
                mCar = Car.createCar(mContext, mServiceConnection);
                mCar.connect();
            }
        }
    }

    private final ServiceConnection mServiceConnection = new ServiceConnection() {
        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            LogUtil.info(TAG, "CarPlayNaviFocusManager Connected to Car Service");

            try {
                mCarAppFocusManager =
                        (CarAppFocusManager) mCar.getCarManager(Car.APP_FOCUS_SERVICE);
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

    private final OnAppFocusChangedListener mListenerNav = new OnAppFocusChangedListener() {
        @Override
        public void onAppFocusChanged(int appType, boolean active) {
            LogUtil.debug(TAG, "onAppFocusChanged():" + appType + " " + active);
            if (appType == CarAppFocusManager.APP_FOCUS_TYPE_NAVIGATION) {
                mTbtActivity = active;
                if (!active) {
                    if (mNaviFocusStateMachine.mNativeNaviState
                            == mNaviFocusStateMachine.getCurState()) {
                        mNaviFocusStateMachine.sendMessage(TOMTOM_NAVI_STOP);
                    }
                } else {
                    if (mNaviFocusStateMachine.mIdleState
                            == mNaviFocusStateMachine.getCurState()) {
                        mNaviFocusStateMachine.sendMessage(TOMTOM_NAVI_START);
                    }
                }
            }
        }
    };

    /**
     * Is Has Native Navi.
     */
    private boolean isHasNativeNavi() {
        // CACDF-90831 for whether the device supports native navi vr, we only judge
        // the value of "PROXI:NAVI_Presence"
        boolean isHasNativeNavi = false;
        VehicleDataProvider vehicleDataProvider = VehicleDataProvider.getInstance(mContext);
        if (vehicleDataProvider != null) {
            // CACDF-76152 add check for the presence of VR,
            // if PROXI:NAVI_Presence is "1=Present", then the native VR is effective.
            isHasNativeNavi = vehicleDataProvider.isNativeNaviPresent();
            LogUtil.info(TAG, "isHasNativeNavi isHasNativeNaviPresent:" + isHasNativeNavi);
        }
        return isHasNativeNavi;
    }

    /**
     * Get current navi focus activity.
     */
    public boolean getNativeNaviStatus() {
        return mTbtActivity;
    }
}