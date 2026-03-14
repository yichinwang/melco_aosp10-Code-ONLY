/////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
/////////////////////////////////////////////////////////////////
/// @file    CpWindowManager.java
/// @brief    CpWindowManager.
/// @details  CpWindowManager.
/// @version 1.0
/// @author  shichuangkai
/// @date    2018-10-20
/////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                     NAME          DESCRIPTION
/// 2020-03-15            shichuangkai         Create.
/////////////////////////////////////////////////////////////////

package com.mitsubishielectric.ahu.appservice.smartprojection.cp.resourcemanager;


import android.app.Activity;
import android.view.WindowManager;
import android.view.MotionEvent;
import android.view.SurfaceView;
import android.view.Surface;
import android.os.IBinder;
import android.os.SystemProperties;
import android.os.Build;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Looper;
import android.os.Message;

import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.content.ComponentName;
import android.graphics.PixelFormat;

import com.mitsubishielectric.ahu.appservice.smartprojection.cp.CarPlayManager;
import com.mitsubishielectric.ahu.appservice.smartprojection.cp.common.CpDisplayConst;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.LogUtil;


/**
 * Activtiy Window Manager module of CarPlay.
 */
public class CpWindowManager {
    private static final String TAG = "CpWindowManager";
    private static CpWindowManager sCpWindowManager = null;
    private Context mContext = null;
    WindowManager.LayoutParams mParams = null;
    private CarPlaySurfaceWindow mCarPlaySurfaceWindow = null;
    private CarPlayManager mCarPlayManager;
    public SurfaceViewHandler mSurfaceViewHandler;

    private static final int PARAMS_FLAGS = WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL
                    | WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                    | WindowManager.LayoutParams.FLAG_LAYOUT_INSET_DECOR;

    public static final int SHOW_SURFACEVIEW        = 0;
    public static final int HIDE_SURFACEVIEW        = 1;
    public static final int DESTORY_SURFACEVIEW     = 2;
    private boolean mIsShowSurface = false;
    private boolean mIsSupprotViewArea = false;
    private HandlerThread mHandlerThread;

    /**
     * Construct of the class.
     */
    private CpWindowManager(Context context, CarPlayManager manager) {

        mContext = context;
        sCpWindowManager = this;
        mCarPlayManager = manager;
        mCarPlaySurfaceWindow = CarPlaySurfaceWindow.getCarPlaySurfaceWindow(mContext, this);

        createSurfaceViewHandler();
    }

    /**
     * Obtain an instance of the CpWindowManager class.
     * This is the generic method to get an instance of the class. The first instance should be
     * retrieved using the getInstanceWithContext method.
     */
    public static synchronized CpWindowManager
        getInstance(Context context, CarPlayManager manager) {
        if (sCpWindowManager == null) {
            LogUtil.info(TAG, "getInstance new class");
            sCpWindowManager = new CpWindowManager(context, manager);
        }
        LogUtil.info(TAG, "getInstance is exit");
        return sCpWindowManager;
    }

    /**
     * CpWindowManager init.
     * init window manager and init surface window.
     */
    public void init() {

        initWindowManager(mContext);
        mCarPlaySurfaceWindow.init();
    }

    /**
     * Init surface.
     */
    public void initSurface(Surface surface) {
        if (surface == null) {
            LogUtil.info(TAG, "initSurface surface is null");
        } else {
            mCarPlayManager.carPlayInitSurface(surface);
        }
    }

    /**
     * Trigger is onSurfaceChanged.
     */
    public void surfaceWinMgrShown(Surface surface, int width, int height) {
        LogUtil.info(TAG, "surfaceWinMgrShown");
        if (surface == null) {
            LogUtil.info(TAG, "surfaceWinMgrShown surface is null");
        } else {
            // to avoid overlap calling.
            mCarPlayManager.surfaceWinMgrShown(surface, width, height);
        }
    }

    /**
     * Get surface.
     */
    public Surface getSurface() {
        LogUtil.info(TAG, "getSurface");
        return mCarPlaySurfaceWindow.getSurface();
    }

    /**
     * Trigger is onSurfaceChanged.
     */
    public void surfaceWinMgrHided() {
        LogUtil.info(TAG, "surfaceWinMgrHided");
        // sufaceWinMgrHided when surface destory.
        mIsShowSurface = false;
        mCarPlayManager.surfaceWinMgrHided();
    }

    public boolean isSurfaceShown() {
        LogUtil.info(TAG, "isSurfaceShown mIsShowSurface = " + mIsShowSurface);
        return mIsShowSurface;
    }

    /**
     * Show SurfaceView.
     * When carplay starting showing, for user touch cp icon or siri started or power on.
     */
    public void showWinMgrSurfaceView() {
        LogUtil.info(TAG, "showWinMgrSurfaceView mIsShowSurface = " + mIsShowSurface);

        // if surface is show already, ignore the event.
        if (mIsShowSurface) {
            return;
        } else {
            mIsShowSurface = true;
        }

        // Send message to show surface.
        Message msg = mSurfaceViewHandler.obtainMessage(SHOW_SURFACEVIEW);
        mSurfaceViewHandler.sendMessage(msg);
    }

    /**
     * CP support features update.
     */
    public void onSupportFeaturesUpdate(int supportFeatures) {
        LogUtil.info(TAG, "onSupportFeaturesUpdate");
        mIsSupprotViewArea = isFeatureSupported(supportFeatures, CpDisplayConst.Feature.VIEWAREAS);
        mCarPlaySurfaceWindow.setViewAreaCapa(mIsSupprotViewArea);
    }

    private boolean isFeatureSupported(int setFeature, int feature) {
        return (feature & setFeature) == feature;
    }

    /**
     * Hide SurfaceView.
     * Trigger is screen tear down.
     */
    public void hideWinMgrSurfaceView() {
        LogUtil.info(TAG, "hideWinMgrSurfaceView mIsShowSurface = " + mIsShowSurface);

        // if surface is show already, ignore the event.
        if (!mIsShowSurface) {
            return;
        } else {
            mIsShowSurface = false;
        }

        // switch to main thread.
        Message msg = mSurfaceViewHandler.obtainMessage(HIDE_SURFACEVIEW);
        mSurfaceViewHandler.sendMessage(msg);
    }

    /**
     * Create surface view handler.
     */
    private void createSurfaceViewHandler() {
        mHandlerThread = new HandlerThread(TAG);
        mHandlerThread.start();
        mSurfaceViewHandler = new SurfaceViewHandler(this, mHandlerThread.getLooper());
    }

    /**
     * Do show surface view.
     */
    private void doShowSurfaceView() {
        LogUtil.info(TAG, "doShowSurfaceView");

        mCarPlaySurfaceWindow.showSurfaceSize();
        setDisplayParams(true);

        SurfaceView sv = mCarPlaySurfaceWindow.getSurfaceView();
        WindowManager windowManager = (WindowManager)
             mContext.getApplicationContext().getSystemService(Context.WINDOW_SERVICE);
        try {
            if (windowManager != null) {
                LogUtil.info(TAG, "doShowSurfaceView updateViewLayout");
                windowManager.updateViewLayout(sv, mParams);
            }
        } catch (IllegalArgumentException exception) {
            if (windowManager != null) {
                LogUtil.info(TAG, "doShowSurfaceView addView");
                windowManager.addView(sv, mParams);
            }
        }

        LogUtil.info(TAG, "doShowSurfaceView width : " + mParams.width + "  height = " + mParams.height);
    }

    /**
     * Do hide surface view.
     */
    private void doHideSurfaceView() {
        LogUtil.info(TAG, "doHideSurfaceView");

        mCarPlaySurfaceWindow.hideSurfaceSize();
        setDisplayParams(false);

        SurfaceView sv = mCarPlaySurfaceWindow.getSurfaceView();
        WindowManager windowManager = (WindowManager)
             mContext.getApplicationContext().getSystemService(Context.WINDOW_SERVICE);
        if (sv != null) {
            if (windowManager != null) {
                LogUtil.info(TAG, "doHideSurfaceView updateViewLayout");
                windowManager.updateViewLayout(sv, mParams);
            }
        } else if (sv == null) {
            LogUtil.info(TAG, "sv is null");
        }
    }

    /**
     * Do destory surface view.
     */
    private void doDestorySurfaceView() {
        LogUtil.info(TAG, "doDestorySurfaceView");

        // mCarPlaySurfaceWindow.hideSurfaceSize();
        // setDisplayParams(false);

        SurfaceView sv = mCarPlaySurfaceWindow.getSurfaceView();
        WindowManager windowManager = (WindowManager)
             mContext.getApplicationContext().getSystemService(Context.WINDOW_SERVICE);
        if (sv != null) {
            if (windowManager != null) {
                LogUtil.info(TAG, "doDestorySurfaceView removeView");
                windowManager.removeView(sv);
            }
        } else if (sv == null) {
            LogUtil.info(TAG, "sv is null");
        }

        // to avoid overlap calling.
        mIsShowSurface = false;
    }

    /**
     * Screen touch event.
     */
    public synchronized void screenTouchEvent(MotionEvent event) {
        if (mCarPlayManager != null) {
            mCarPlayManager.screenTouchEvent(event);
        }
        if (event != null && event.getAction() == MotionEvent.ACTION_UP) {
            int pointerCount = event.getPointerCount();
            LogUtil.info(TAG, "screenTouchEvent UP pointer count: " + pointerCount);
            if (pointerCount > 0) {
                LogUtil.info(TAG, "screenTouchEvent (" + event.getX(0) + "," + event.getY(0) + ")");
            }
        }
    }

    /**
     * Init WindowManager.
     */
    private void initWindowManager(Context context) {
        LogUtil.info(TAG, "initWindowManager");
        mParams = new WindowManager.LayoutParams();
        mParams.packageName = context.getPackageName();

        setDisplayParams(true);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            LogUtil.info(TAG, "initWindowManager TYPE_APPLICATION_OVERLAY");
            mParams.type = WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY;
        } else {
            LogUtil.info(TAG, "initWindowManager TYPE_PHONE");
            mParams.type = WindowManager.LayoutParams.TYPE_PHONE;
        }
        //mParams.format = PixelFormat.RGBA_8888;

        LogUtil.info(TAG, "initWindowManager width : " + mParams.width
                   + "  height = " + mParams.height);
    }

    /**
     * Set display params.
     * isShowSurface = true set window manager size to normal.
     * isShowSurface = false set window manager size to 1 pix.
     */
    private void setDisplayParams(boolean isShowSurface) {
        String huConfiguration = SystemProperties.get(CpDisplayConst.DEBUG_HU_CONFIGURATION, "MP_1024");
        String huGen3ScreenConfiguration = SystemProperties.get(CpDisplayConst.GEN3_CP_8_4_INCH_CONFIG, "");
        LogUtil.debug(TAG, "setDisplayParams huConfiguration: " + huConfiguration
            + " " + huGen3ScreenConfiguration);

        if (isShowSurface) {
            if (huConfiguration.equals(CpDisplayConst.MP_1024)) {
                mParams.width = CpDisplayConst.MP_SURFACE_WIDTH;
                mParams.height = CpDisplayConst.MP_SURFACE_HEIGHT;
            } else if (huConfiguration.equals(CpDisplayConst.TORO_1280)) {
                mParams.width = CpDisplayConst.TORO_SURFACE_WIDTH;
                if (mIsSupprotViewArea) {
                    mParams.height = CpDisplayConst.TORO_VIEW_AREA_SURFACE_HEIGHT;
                    mParams.flags = PARAMS_FLAGS
                            | WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS
                            | WindowManager.LayoutParams.FLAG_TRANSLUCENT_NAVIGATION;
                } else {
                    mParams.height = CpDisplayConst.TORO_SURFACE_HEIGHT;
                    mParams.flags = PARAMS_FLAGS;
                }
            } else if (huConfiguration.equals(CpDisplayConst.BEV_1920)) {
                mParams.width = CpDisplayConst.BEV_SURFACE_WIDTH;
                mParams.height = CpDisplayConst.BEV_SURFACE_HEIGHT;
            } else if (huConfiguration.equals(CpDisplayConst.TORO_1200)) {
                mParams.width = CpDisplayConst.TORO_1200P_SURFACE_WIDTH;
                mParams.height = CpDisplayConst.TORO_1200P_SURFACE_HEIGHT;
            } else if (huConfiguration.equals(CpDisplayConst.MP_1920)) {
                mParams.width = CpDisplayConst.MP_1920P_SURFACE_WIDTH;
                mParams.height = CpDisplayConst.MP_1920P_SURFACE_HEIGHT;
            }

            if (huGen3ScreenConfiguration.equals(CpDisplayConst.GEN3_CP_8_4_INCH_ENABLE)) {
                mParams.width = CpDisplayConst.GEN3_SURFACE_WIDTH;
                if (mIsSupprotViewArea) {
                    mParams.height = CpDisplayConst.GEN3_VIEW_AREA_SURFACE_HEIGHT;
                    mParams.flags = PARAMS_FLAGS
                            | WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS
                            | WindowManager.LayoutParams.FLAG_TRANSLUCENT_NAVIGATION;
                } else {
                    mParams.height = CpDisplayConst.GEN3_SURFACE_HEIGHT;
                    mParams.flags = PARAMS_FLAGS;
                }
            }
        } else {
            if (huConfiguration.equals(CpDisplayConst.MP_1024)) {
                mParams.width = CpDisplayConst.HIDE_SURFACE_WIDTH;
                mParams.height = CpDisplayConst.HIDE_SURFACE_HEIGHT;
            } else if (huConfiguration.equals(CpDisplayConst.TORO_1280)) {
                mParams.width = CpDisplayConst.HIDE_SURFACE_WIDTH;
                mParams.height = CpDisplayConst.HIDE_SURFACE_HEIGHT;
            } else if (huConfiguration.equals(CpDisplayConst.BEV_1920)) {
                mParams.width = CpDisplayConst.HIDE_SURFACE_WIDTH;
                mParams.height = CpDisplayConst.HIDE_SURFACE_HEIGHT;
            } else if (huConfiguration.equals(CpDisplayConst.TORO_1200)) {
                mParams.width = CpDisplayConst.HIDE_SURFACE_WIDTH;
                mParams.height = CpDisplayConst.HIDE_SURFACE_HEIGHT;
            } else if (huConfiguration.equals(CpDisplayConst.MP_1920)) {
                mParams.width = CpDisplayConst.HIDE_SURFACE_WIDTH;
                mParams.height = CpDisplayConst.HIDE_SURFACE_HEIGHT;
            }

            if (huGen3ScreenConfiguration.equals(CpDisplayConst.GEN3_CP_8_4_INCH_ENABLE)) {
                mParams.width = CpDisplayConst.HIDE_SURFACE_WIDTH;
                mParams.height = CpDisplayConst.HIDE_SURFACE_HEIGHT;
            }
        }

    }

    public class SurfaceViewHandler extends Handler {
        private CpWindowManager mCpWindowManager;

        public SurfaceViewHandler(CpWindowManager cn, Looper looper) {
            super(looper);
            mCpWindowManager = cn;
        }

        @Override
        public void handleMessage(Message msg) {
            if (mCpWindowManager == null) {
                return;
            }

            switch (msg.what) {
                case SHOW_SURFACEVIEW: {
                    doShowSurfaceView();
                    break;
                }
                case HIDE_SURFACEVIEW: {
                    doHideSurfaceView();
                    break;
                }
                case DESTORY_SURFACEVIEW: {
                    doDestorySurfaceView();
                    break;
                }
                default:
                    LogUtil.error(TAG, "handleMessage() Unknown event type: " + msg.what);
                    break;
            }
        }
    }
}

