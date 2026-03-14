/////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
/////////////////////////////////////////////////////////////////
/// @file    CarPlaySurfaceWindow.java
/// @brief    CarPlaySurfaceWindow.
/// @details  CarPlaySurfaceWindow.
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

import android.content.Context;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.Build;
import android.os.Handler;
import android.os.SystemProperties;
import android.view.View;
import android.view.Gravity;
import android.content.Intent;
import android.view.SurfaceView;
import android.view.Surface;
import android.view.SurfaceHolder;
import android.view.View.OnTouchListener;
import android.view.MotionEvent;

import com.mitsubishielectric.ahu.appservice.smartprojection.cp.common.CpDisplayConst;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.LogUtil;

/**
 * Surface window module of CarPlay.
 */
public class CarPlaySurfaceWindow {
    private static final String TAG = CarPlaySurfaceWindow.class.getSimpleName();

    private static CarPlaySurfaceWindow mCarPlaySurfaceWindow;
    private SurfaceView mSurfaceView = null;
    private Surface mSurface = null;
    private Context mContext;
    private CpWindowManager mCpWindowManager;
    private boolean mIsViewArea = false;

    /**
     * CarPlaySurfaceWindow construct.
     */
    public CarPlaySurfaceWindow(Context context, CpWindowManager windomanager) {
        mContext = context;
        mCpWindowManager = windomanager;
    }

    /**
     * Get CarPlaySurfaceWindow instance.
     */
    public static synchronized CarPlaySurfaceWindow
        getCarPlaySurfaceWindow(Context context, CpWindowManager windomanager) {
        if (mCarPlaySurfaceWindow == null) {
            LogUtil.info(TAG, "getCarPlaySurfaceWindow new class");
            mCarPlaySurfaceWindow = new CarPlaySurfaceWindow(context, windomanager);
        }
        LogUtil.info(TAG, "getCarPlaySurfaceWindow is exit");
        return mCarPlaySurfaceWindow;
    }

    /**
     * Class init.
     */
    public void init() {
        LogUtil.info(TAG, "init");
        initSurfaceView();
    }

    private final SurfaceHolder.Callback mSurfaceHolderCallback = new SurfaceHolder.Callback() {
        @Override
        public void surfaceCreated(SurfaceHolder holder) {
            LogUtil.info(TAG, "mSurfaceHolderCallback---surfaceCreated");
            if (mSurface == null) {
                mSurface = holder.getSurface();
            }
            mCpWindowManager.initSurface(mSurface);
        }

        @Override
        public void surfaceChanged(SurfaceHolder holder, int format, int width, int height) {
            LogUtil.info(TAG, "mSurfaceHolderCallback---surfaceChanged width: "
                + width + ", height: " + height);

            // if width == 1 height == 1, meaning surface be hided.
            if (width == CpDisplayConst.HIDE_SURFACE_WIDTH
                 && height == CpDisplayConst.HIDE_SURFACE_HEIGHT) {
                mCpWindowManager.surfaceWinMgrHided();
                return;
            }

            // surface is ready.
            if (mSurface == null) {
                LogUtil.info(TAG, "surfaceChanged changed Surface");
                mSurface = holder.getSurface();
            }
            mCpWindowManager.surfaceWinMgrShown(mSurface, width, height);
        }

        @Override
        public void surfaceDestroyed(SurfaceHolder holder) {
            LogUtil.info(TAG, "mSurfaceHolderCallback---surfaceDestroyed");

            // The method will never be called, as our surface is stay all the time.
            mCpWindowManager.surfaceWinMgrHided();

            if (mSurface != null) {
                mSurface.release();
                mSurface = null;
            }
        }
    };

    private final OnTouchListener mOnTouchListener = new OnTouchListener() {
            @Override
            public boolean onTouch(View view, MotionEvent event) {
                mCpWindowManager.screenTouchEvent(event);
                return true;
            }

    };

    /**
     * init surface view.
     */
    private void initSurfaceView() {
        LogUtil.info(TAG, "initSurfaceView");
        if (mSurfaceView == null) {
            mSurfaceView = new SurfaceView(mContext);
            mSurfaceView.setOnTouchListener(mOnTouchListener);
            setFixedSize(true);
            mSurfaceView.getHolder().addCallback(mSurfaceHolderCallback);
        }
    }

    /**
     * Get surface view.
     */
    public SurfaceView getSurfaceView() {
        LogUtil.info(TAG, "getSurfaceView");
        return mSurfaceView;
    }

    /**
     * Get surface.
     */
    public Surface getSurface() {
        LogUtil.info(TAG, "getSurface");
        return mSurface;
    }

    /**
     * Change surface size to normal.
     */
    public void showSurfaceSize() {
        LogUtil.info(TAG, "showSurfaceSize");
        if (mSurfaceView != null) {
            setFixedSize(true);
        } else {
            LogUtil.info(TAG, "showSurfaceSize mSurfaceView is null");
        }
    }

    public void setViewAreaCapa(boolean isViewArea) {
        mIsViewArea = isViewArea;
    }

    /**
     * Change surface size to 1pix.
     * for hide surface.
     */
    public void hideSurfaceSize() {
        LogUtil.info(TAG, "hideSurfaceSize");
        if (mSurfaceView != null) {
            setFixedSize(false);
        } else {
            LogUtil.info(TAG, "hideSurfaceSize mSurfaceView is null");
        }
    }

    /**
     * Set fixed size.
     * isShowSurface = true set surface size to normal.
     * isShowSurface = false set surface size to 1 pix.
     */
    private void setFixedSize(boolean isShowSurface) {
        String huConfiguration = SystemProperties.get(CpDisplayConst.DEBUG_HU_CONFIGURATION, "MP_1024");
        String huGen3ScreenConfiguration = SystemProperties.get(CpDisplayConst.GEN3_CP_8_4_INCH_CONFIG, "");
        LogUtil.debug(TAG, "setFixedSize huConfiguration: " + huConfiguration
            + " " + huGen3ScreenConfiguration);

        if (isShowSurface) {
            LogUtil.debug(TAG, "setFixedSize to normal size");

            if (huGen3ScreenConfiguration.equals(CpDisplayConst.GEN3_CP_8_4_INCH_ENABLE)) {
                if (mIsViewArea) {
                    mSurfaceView.getHolder().setFixedSize(CpDisplayConst.GEN3_SURFACE_WIDTH,
                            CpDisplayConst.GEN3_VIEW_AREA_SURFACE_MAXHEIGHT);
                } else {
                    mSurfaceView.getHolder().setFixedSize(CpDisplayConst.GEN3_SURFACE_WIDTH,
                            CpDisplayConst.GEN3_SURFACE_HEIGHT);
                }
                return;
            }
            if (huConfiguration.equals(CpDisplayConst.MP_1024)) {
                mSurfaceView.getHolder().setFixedSize(CpDisplayConst.MP_SURFACE_WIDTH,
                     CpDisplayConst.MP_SURFACE_HEIGHT);
            } else if (huConfiguration.equals(CpDisplayConst.TORO_1280)) {
                if (mIsViewArea) {
                    mSurfaceView.getHolder().setFixedSize(CpDisplayConst.TORO_SURFACE_WIDTH,
                            CpDisplayConst.TORO_VIEW_AREA_SURFACE_HEIGHT);
                } else {
                    mSurfaceView.getHolder().setFixedSize(CpDisplayConst.TORO_SURFACE_WIDTH,
                            CpDisplayConst.TORO_SURFACE_HEIGHT);
                }
            } else if (huConfiguration.equals(CpDisplayConst.BEV_1920)) {
                mSurfaceView.getHolder().setFixedSize(CpDisplayConst.BEV_SURFACE_WIDTH,
                     CpDisplayConst.BEV_SURFACE_HEIGHT);
            } else if (huConfiguration.equals(CpDisplayConst.TORO_1200)) {
                mSurfaceView.getHolder().setFixedSize(CpDisplayConst.TORO_1200P_SURFACE_WIDTH,
                     CpDisplayConst.TORO_1200P_SURFACE_HEIGHT);
            } else if (huConfiguration.equals(CpDisplayConst.MP_1920)) {
                mSurfaceView.getHolder().setFixedSize(CpDisplayConst.MP_1920P_SURFACE_WIDTH,
                     CpDisplayConst.MP_1920P_SURFACE_HEIGHT);
            }
        } else {
            LogUtil.debug(TAG, "setFixedSize to 1 pix");
            mSurfaceView.getHolder().setFixedSize(CpDisplayConst.HIDE_SURFACE_WIDTH,
                 CpDisplayConst.HIDE_SURFACE_HEIGHT);
        }
    }
}