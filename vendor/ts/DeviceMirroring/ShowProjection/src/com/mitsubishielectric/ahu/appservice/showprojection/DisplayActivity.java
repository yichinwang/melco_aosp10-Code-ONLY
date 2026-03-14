/////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
/////////////////////////////////////////////////////////////////
/// @file    DisplayActivity.java
/// @brief   DisplayActivity.
/// @details DisplayActivity.
/// @version 1.0
/// @author  fengdening
/// @date    2018-06-08
/////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                     NAME          DESCRIPTION
/// 2018-06-08               fengdening         Create.
/////////////////////////////////////////////////////////////////

package com.mitsubishielectric.ahu.appservice.showprojection;

import android.app.Activity;
import androidx.fragment.app.Fragment;

import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.BroadcastReceiver;
import android.graphics.drawable.Drawable;
import android.graphics.Rect;
import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.os.SystemProperties;
import android.view.MotionEvent;
import android.view.Surface;
import android.view.SurfaceHolder;
import android.view.SurfaceView;
import android.view.View;
import android.view.View.OnTouchListener;
import android.view.Window;
import android.widget.FrameLayout;
import android.widget.ScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.HorizontalScrollView;

import com.mitsubishielectric.ahu.appservice.smartprojection.common.DeviceMirrorConst;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.data.DeviceMirrorDevice;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.LogUtil;
import com.mitsubishielectric.ahu.appservice.showprojection.DisplayContract;
import com.mitsubishielectric.ahu.appservice.showprojection.DisplayContract.Presenter;
import com.mitsubishielectric.ahu.appservice.showprojection.presenter.DisplayPresenter;
import com.mitsubishielectric.ahu.hmi.support.systemui.StatusBarSupport;

import static com.mitsubishielectric.ahu.hmi.support.systemui.FullscreenSupport.MEAA_BARS_LOCK_FULLSCREEN;
// import com.mea.meaa.hmi.common.fragment.MeaaFragmentWrapper;
import com.mitsubishielectric.ahu.hmi.common.fragment.MeaaFragmentActivity;
import com.mitsubishielectric.ahu.hmi.common.fragment.MeaaFragmentWrapper;

public class DisplayActivity extends MeaaFragmentActivity implements DisplayContract.DisplayView {
    private static final String TAG = DisplayActivity.class.getSimpleName();

    private static final String SCREEN_WIDTH_KEY = "width";
    private static final String SCREEN_HEIGHT_KEY = "height";

    /**
     * Broadcast receiver action name.
     */
    private static final String RECEIVER_FINISH_ACTION
            = "com.mitsubishielectric.ahu.appservice.showprojection.displayactivity.RECEIVER_FINISH_ACTION";

    private static final int AAP_DISPLAY_MODE_480P = 0;
    private static final int AAP_DISPLAY_MODE_720P = 1;
    private static final int AAP_DISPLAY_MODE_1080P = 2;
    private static final int MSG_ENABLE_PROJECTION_MODE = 3;
    private static final int MSG_DISABLE_PROJECTION_MODE = 4;
    private static final int AAP_DELAY_REMOVE_COVER_MESSAGE = 5;
    private static final int MESSAGE_HIDE_VIDEOCOVER_SHOW_SURFACEVIEW = 6;
    private static final int MSG_DELAY_SHOW_CARLIFE_LUNCHPAGE = 7;
    private static final int MSG_DELAY_HIDE_CARLIFE_LUNCHPAGE = 8;

    private static final int AAP_DELAY_REMOVE_COVER_TIME = 500;

    private static final int CL_DELAY_SHOW_LUNCHPAGE_TIME = 1000;
    private static final int CL_DELAY_HIDE_LUNCHPAGE_TIME = 2000;

    private SurfaceView mSurfaceProjection;
    private Surface mDisplaySurface = null;

    private int mScreenWidth = -1;
    private int mScreenHeight = -1;
    private int mScrollVerticalLength = 0;
    private int mScrollHorizontalLength = 0;
    private int mAaDisplayMode = -1;

    private int mAaSurfaceWidth480P = -1;
    private int mAaSurfaceHeight480P = -1;
    private int mAaScrollVertical480P = 0;
    private int mAaScrollHorizontal480P = 0;
    private int mAaSurfaceWidth720P = -1;
    private int mAaSurfaceHeight720P = -1;
    private int mAaScrollVertical720P = 0;
    private int mAaScrollHorizontal720P = 0;
    private int mAaSurfaceWidth1080P = -1;
    private int mAaSurfaceHeight1080P = -1;
    private int mAaScrollVertical1080P = 0;
    private int mAaScrollHorizontal1080P = 0;
    private String mHuConfiguration = null;

    private Presenter mDisplayPresenter;
    private DeviceMirrorDevice mDeviceMirrorDevice = null;

    private Context mContext = null;
    private boolean isRelease = false;
    private boolean isHideSurface = false;
    private boolean isAlreadyShow = false;

    private ScrollView mScrollView;
    private ImageView mCoverView;
    private ImageView mLunchPageView;
    private Drawable mLaunchPageDrawable;
    private HorizontalScrollView mHorizontalScrollView;

    private Object mLock = new Object();
    private boolean mIsCarPlayInitSurface = false;
    private boolean mIsRegisterReceiver = false;
    private boolean mIsenableProjectionMode = false;
    private boolean mIsAlreadyInit = false;
    private boolean mIsActivityProjection = false;
    private boolean mIsHideLunchPage = false;
    private boolean mIsShowClSurface = false;
    private int mCurrentConnectMode;

    private LinearLayout mCarlifeLogoLayout = null;
    private LinearLayout mDisplayArea = null;
    private LinearLayout mHvacArea = null;
    private Fragment mFragment = null;

    private Handler mHandler = new Handler() {

        @Override
        public void handleMessage(Message msg) {
            super.handleMessage(msg);
            FrameLayout.LayoutParams params = (FrameLayout.LayoutParams)
                     mSurfaceProjection.getLayoutParams();
            LinearLayout.LayoutParams hvacParams = (LinearLayout.LayoutParams)
                mHvacArea.getLayoutParams();
            switch (msg.what) {
                case AAP_DISPLAY_MODE_480P:
                    mScrollVerticalLength = mAaScrollVertical480P;
                    mScrollHorizontalLength = mAaScrollHorizontal480P;
                    mAaDisplayMode = AAP_DISPLAY_MODE_480P;
                    params.width = mAaSurfaceWidth480P;
                    params.height = mAaSurfaceHeight480P;
                    hvacParams.width = DisplayConst.TORO_1200P_HVAC_WIDTH_924P;
                    hvacParams.height = DisplayConst.TORO_1200P_HVAC_HEIGHT_924P;
                    if (mSurfaceProjection != null) {
                        LogUtil.debug(TAG, "SurfaceView setClipBounds "
                            + " width:" + mAaSurfaceWidth480P
                            + " height:" + mAaSurfaceHeight480P
                            + " mHuConfiguration:" + mHuConfiguration);
                        if (mHuConfiguration != null) {
                            if (mHuConfiguration.equals(DisplayConst.TORO_1280)) {
                                mSurfaceProjection.setClipBounds(
                                    new Rect(0, DisplayConst.TORO_AAP_CLIP_BOUNDS_BY_480P,
                                        mAaSurfaceWidth480P, mAaSurfaceHeight480P));
                            } else if (mHuConfiguration.equals(DisplayConst.MP_1024)) {
                                mSurfaceProjection.setClipBounds(
                                    new Rect(0, DisplayConst.MP_AAP_CLIP_BOUNDS_BY_480P,
                                        mAaSurfaceWidth480P, mAaSurfaceHeight480P));
                            }
                        }
                        mSurfaceProjection.setLayoutParams(params);
                    }
                    if (mCoverView != null) {
                        mCoverView.setLayoutParams(params);
                    }
                    if (mHuConfiguration != null
                        && mHuConfiguration.equals(DisplayConst.TORO_1200)) {
                        if (mHvacArea != null) {
                            mHvacArea.setVisibility(View.VISIBLE);
                            mHvacArea.setLayoutParams(hvacParams);
                            onAddFragment();
                        }
                    }
                    if (mScrollView != null) {
                        LogUtil.debug(TAG, "Scroll up " + mScrollVerticalLength + " pixels");
                        //mScrollView.smoothScrollBy(0, SCROLL_BY_480P);
                        mScrollView.post(new Runnable() {
                                @Override
                                public void run() {
                                    // TODO Auto-generated method stub
                                    mScrollView.smoothScrollTo(0, mScrollVerticalLength);
                                }
                        });
                    }
                    if (mHorizontalScrollView != null && mScrollView != null) {
                        LogUtil.debug(TAG, "Horizontal Scroll up " + mScrollHorizontalLength + " pixels");
                        //mScrollView.smoothScrollBy(0, SCROLL_BY_480P);
                        mScrollView.post(new Runnable() {
                                @Override
                                public void run() {
                                    // TODO Auto-generated method stub
                                    mHorizontalScrollView.smoothScrollTo(mScrollHorizontalLength, 0);
                                }
                        });
                    }
                    break;
                case AAP_DISPLAY_MODE_720P:
                    mScrollVerticalLength = mAaScrollVertical720P;
                    mScrollHorizontalLength = mAaScrollHorizontal720P;
                    mAaDisplayMode = AAP_DISPLAY_MODE_720P;
                    params.width = mAaSurfaceWidth720P;
                    params.height = mAaSurfaceHeight720P;
                    hvacParams.width = DisplayConst.TORO_1200P_HVAC_WIDTH_924P;
                    hvacParams.height = DisplayConst.TORO_1200P_HVAC_HEIGHT_924P;
                    if (mSurfaceProjection != null) {
                        mSurfaceProjection.setLayoutParams(params);
                    }
                    if (mCoverView != null) {
                        mCoverView.setLayoutParams(params);
                    }
                    if (mHuConfiguration != null
                        && mHuConfiguration.equals(DisplayConst.TORO_1200)) {
                        if (mHvacArea != null) {
                            mHvacArea.setVisibility(View.VISIBLE);
                            mHvacArea.setLayoutParams(hvacParams);
                            onAddFragment();
                        }
                    }
                    if (mScrollView != null) {
                        LogUtil.debug(TAG, "Scroll up " + mScrollVerticalLength + " pixels");
                        // mScrollView.smoothScrollBy(0, SCROLL_BY_720P);
                        mScrollView.post(new Runnable() {
                                @Override
                                public void run() {
                                    // TODO Auto-generated method stub
                                    mScrollView.smoothScrollTo(0, mScrollVerticalLength);
                                }
                        });
                    }
                    if (mHorizontalScrollView != null && mScrollView != null) {
                        LogUtil.debug(TAG, "Horizontal Scroll up " + mScrollHorizontalLength + " pixels");
                        //mScrollView.smoothScrollBy(0, SCROLL_BY_480P);
                        mScrollView.post(new Runnable() {
                                @Override
                                public void run() {
                                    // TODO Auto-generated method stub
                                    mHorizontalScrollView.smoothScrollTo(mScrollHorizontalLength, 0);
                                }
                        });
                    }
                    break;
                case AAP_DISPLAY_MODE_1080P:
                    mScrollVerticalLength = mAaScrollVertical1080P;
                    mScrollHorizontalLength = mAaScrollHorizontal1080P;
                    mAaDisplayMode = AAP_DISPLAY_MODE_1080P;
                    params.width = mAaSurfaceWidth1080P;
                    params.height = mAaSurfaceHeight1080P;
                    if (mSurfaceProjection != null) {
                        mSurfaceProjection.setLayoutParams(params);
                    }
                    if (mCoverView != null) {
                        mCoverView.setLayoutParams(params);
                    }
                    if (mScrollView != null) {
                        LogUtil.debug(TAG, "1080P Scroll up " + mScrollVerticalLength + " pixels");
                        mScrollView.post(new Runnable() {
                                @Override
                                public void run() {
                                    // TODO Auto-generated method stub
                                    mScrollView.smoothScrollTo(0, mScrollVerticalLength);
                                }
                        });
                    }
                    if (mHorizontalScrollView != null && mScrollView != null) {
                        LogUtil.debug(TAG, "Horizontal 1080P Scroll up " + mScrollHorizontalLength + " pixels");
                        mScrollView.post(new Runnable() {
                                @Override
                                public void run() {
                                    // TODO Auto-generated method stub
                                    mHorizontalScrollView.smoothScrollTo(mScrollHorizontalLength, 0);
                                }
                        });
                    }
                    break;
                case MSG_ENABLE_PROJECTION_MODE:
                    if (mDeviceMirrorDevice != null && mDeviceMirrorDevice
                            .getCurrentMode() == DeviceMirrorConst.DeviceMirrorMode
                            .DEVICE_MIRROR_MODE_ANDROIDAUTO.toNumber()) {
                        synchronized (mLock) {
                            if (!mIsenableProjectionMode && mIsActivityProjection) {
                                LogUtil.debug(TAG,"mHandler --- Enable AndroidAuto Mode true");
                                StatusBarSupport.getInstance(mContext).enableAndroidAutoMode(true);
                                mIsenableProjectionMode = true;
                            }
                        }
                    } else if (mDeviceMirrorDevice != null && mDeviceMirrorDevice
                            .getCurrentMode() == DeviceMirrorConst.DeviceMirrorMode
                            .DEVICE_MIRROR_MODE_CARPLAY.toNumber()) {
                        synchronized (mLock) {
                            if (!mIsenableProjectionMode && mIsActivityProjection) {
                                LogUtil.debug(TAG,"mHandler --- Enable CarPlay Mode true");
                                StatusBarSupport.getInstance(mContext).enableCarPlayMode(true);
                                mIsenableProjectionMode = true;
                            }
                        }
                    } else if (mDeviceMirrorDevice != null && mDeviceMirrorDevice
                            .getCurrentMode() == DeviceMirrorConst.DeviceMirrorMode
                            .DEVICE_MIRROR_MODE_CARLIFE.toNumber()) {
                        synchronized (mLock) {
                            if (!mIsenableProjectionMode && mIsActivityProjection) {
                                LogUtil.debug(TAG,"mHandler --- Enable CarLife Mode true");
                                StatusBarSupport.getInstance(mContext).enableCarLifeMode(true);
                                mIsenableProjectionMode = true;
                            }
                        }
                    }
                    break;
                case MSG_DISABLE_PROJECTION_MODE:
                    synchronized (mLock) {
                        if (mDeviceMirrorDevice != null && mIsenableProjectionMode) {
                            if (mDeviceMirrorDevice.getCurrentMode() == DeviceMirrorConst.DeviceMirrorMode
                                    .DEVICE_MIRROR_MODE_ANDROIDAUTO.toNumber()) {
                                LogUtil.debug(TAG, "Enable AndroidAuto Mode false");
                                StatusBarSupport.getInstance(mContext).enableAndroidAutoMode(false);
                            } else if (mDeviceMirrorDevice.getCurrentMode() == DeviceMirrorConst.DeviceMirrorMode
                                    .DEVICE_MIRROR_MODE_CARPLAY.toNumber()) {
                                LogUtil.debug(TAG,"Enable CarPlay Mode false");
                                StatusBarSupport.getInstance(mContext).enableCarPlayMode(false);
                            } else if (mDeviceMirrorDevice.getCurrentMode() == DeviceMirrorConst.DeviceMirrorMode
                                    .DEVICE_MIRROR_MODE_CARLIFE.toNumber()) {
                                LogUtil.debug(TAG,"Enable CarLife Mode false");
                                StatusBarSupport.getInstance(mContext).enableCarLifeMode(false);
                            }
                            mIsenableProjectionMode = false;
                        }
                    }
                    break;
                case AAP_DELAY_REMOVE_COVER_MESSAGE:
                    LogUtil.debug(TAG,"Delay remove cover view");
                    setShowVisibility(DisplayConst.TYPE_ANDROIDAUTO_COVER, false);
                    break;
                case MESSAGE_HIDE_VIDEOCOVER_SHOW_SURFACEVIEW:
                    LogUtil.debug(TAG, "Hide lunchpage to show video mIsHideLunchPage:" + mIsHideLunchPage);
                    mIsShowClSurface = true;
                    if (mIsHideLunchPage) {
                        mHandler.removeMessages(MSG_DELAY_SHOW_CARLIFE_LUNCHPAGE);
                        mHandler.removeMessages(MESSAGE_HIDE_VIDEOCOVER_SHOW_SURFACEVIEW);
                        setShowVisibility(DisplayConst.TYPE_CARLIFE_LOGO, false);
                        setShowVisibility(DisplayConst.TYPE_CARLIFE_LUNCHPAGR, false);
                    }
                    break;
                case MSG_DELAY_SHOW_CARLIFE_LUNCHPAGE:
                    LogUtil.debug(TAG, "Hide the carlife logo to show lunchpage!");
                    setShowVisibility(DisplayConst.TYPE_CARLIFE_LUNCHPAGR, true);
                    setShowVisibility(DisplayConst.TYPE_CARLIFE_LOGO, false);
                    break;
                case MSG_DELAY_HIDE_CARLIFE_LUNCHPAGE:
                    LogUtil.debug(TAG, "Hide carlife lunchpage mIsShowClSurface:" + mIsShowClSurface);
                    mIsHideLunchPage = true;
                    if (mIsShowClSurface) {
                        setShowVisibility(DisplayConst.TYPE_CARLIFE_LOGO, false);
                        setShowVisibility(DisplayConst.TYPE_CARLIFE_LUNCHPAGR, false);
                    }
                    break;
                default:
                    break;
            }
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        super.onCreate(savedInstanceState);
        LogUtil.init(LogUtil.FUNC_ID_SHOW_PROJECTION);
        LogUtil.debug(TAG,"Lifecycle --- onCreate: " + this);
        LogUtil.debug(TAG,"Lifecycle --- onCreate isRelease: " + isRelease);
        LogUtil.debug(TAG,"Lifecycle --- onCreate mIsRegisterReceiver: " + mIsRegisterReceiver);
        setContentView(R.layout.activity_display);
        mContext = this;
        mCarlifeLogoLayout = (LinearLayout)findViewById(R.id.layout_video_cover);
        mDisplayArea = (LinearLayout)findViewById(R.id.layout_display_area);
        mHvacArea = (LinearLayout)findViewById(R.id.layout_hvac_area);
        mDisplayPresenter = new DisplayPresenter(mContext, this);

        mHorizontalScrollView = (HorizontalScrollView) findViewById(R.id.horizontal_scrollView);
        mHorizontalScrollView.setOnTouchListener(new View.OnTouchListener() {
                @Override
                public boolean onTouch(View arg0, MotionEvent arg1) {
                    return true;
                }
        });

        mScrollView = (ScrollView)findViewById(R.id.scroll_view);
        mScrollView.setOnTouchListener(new View.OnTouchListener() {
                @Override
                public boolean onTouch(View arg0, MotionEvent arg1) {
                    return true;
                }
        });
        mCoverView = (ImageView)findViewById(R.id.cover_projection);
        mLunchPageView = (ImageView)findViewById(R.id.lunch_page);

        mLaunchPageDrawable = getResources().getDrawable(
            hmi.common.resources.R.drawable.graphics_baidu_carlife_launch_page, getTheme());
        LogUtil.debug(TAG, "Lifecycle --- onCreate mLaunchPageDrawable: " + mLaunchPageDrawable);
        isAlreadyShow = false;
        mDeviceMirrorDevice = null;
        getCurrentConnectMode();
        init();
        LogUtil.debug(TAG,"Lifecycle --- onCreate end: ");
    }

    /**
     *  Broadcast receiver.
     */
    private final BroadcastReceiver mBroadcastReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            LogUtil.debug(TAG, "onReceive --- intent: " + intent);
            if (RECEIVER_FINISH_ACTION.equals(intent.getAction())) {
                LogUtil.debug(TAG, "onReceive --- isRelease: " + isRelease);
                releaseSurface();
                finish();
            }
        }
    };

    @Override
    protected void onNewIntent(Intent intent) {
        LogUtil.debug(TAG,"Lifecycle --- onNewIntent: " + this);
        LogUtil.debug(TAG,"Lifecycle --- mIsRegisterReceiver: " + mIsRegisterReceiver);
        LogUtil.debug(TAG,"Lifecycle --- mIsAlreadyInit: " + mIsAlreadyInit);
        setIntent(intent);
        super.onNewIntent(intent);
        /**
         * [CACDF-16273]
         * Backcar and CarPlay Projection screen switch to
         * each other quickly, will not call releaseSurface()
         * function, so need set mIsAlreadyInit 'false' when
         * onNewIntent or onRestart called.
         */
        synchronized (mLock) {
            mIsAlreadyInit = false;
        }
        /**
         * If the top activity is current activity, the Lifecycle
         * function 'onRestart' and 'onStart' will not be called.
         * At this time call function 'reinit' to rebind service.
         */
        init();
    }

    private final SurfaceHolder.Callback mSurfaceHolderCallback = new SurfaceHolder.Callback() {
        @Override
        public void surfaceCreated(SurfaceHolder holder) {
            LogUtil.debug(TAG, "mSurfaceHolderCallback---surfaceCreated");
            isRelease = false;

            if (mDisplaySurface != null) {
                mDisplaySurface.release();
            }
            // init carplay surface
            mDisplaySurface = holder.getSurface();
            synchronized (mLock) {
                mScreenWidth = -1;
                mScreenHeight = -1;
                isAlreadyShow = false;
                if (mDeviceMirrorDevice != null && mDeviceMirrorDevice
                    .getCurrentMode() == DeviceMirrorConst.DeviceMirrorMode
                    .DEVICE_MIRROR_MODE_CARPLAY.toNumber()
                    && !mIsCarPlayInitSurface) {
                    LogUtil.debug(TAG, "carPlayInitSurface mDisplayPresenter:"
                        + mDisplayPresenter);
                    if (mDisplayPresenter != null) {
                        mDisplayPresenter.carPlayInitSurface(mDisplaySurface);
                    }
                    mIsCarPlayInitSurface = true;
                }
            }

        }

        @Override
        public void surfaceChanged(SurfaceHolder holder, int format, int width, int height) {
            LogUtil.debug(TAG, "mSurfaceHolderCallback---surfaceChanged width: "
                + width + ", height: " + height);
            if (mDisplaySurface == null) {
                /**
                 * PCTS random test may not call surfaceCreated
                 * and will send null surface to Mobile, so create
                 * surface again.
                 */
                LogUtil.debug(TAG, "surfaceChanged create Surface");
                mDisplaySurface = holder.getSurface();
            }

            synchronized (mLock) {
                mScreenWidth = width;
                mScreenHeight = height;
                if (mDeviceMirrorDevice != null
                    && mDisplayPresenter != null && !isAlreadyShow) {
                    isAlreadyShow = mDisplayPresenter.show(mDisplaySurface, width, height);
                }
            }
        }

        @Override
        public void surfaceDestroyed(SurfaceHolder holder) {
            LogUtil.debug(TAG, "mSurfaceHolderCallback---surfaceDestroyed");

            synchronized (mLock) {
                isAlreadyShow = false;
                mIsCarPlayInitSurface = false;
                mIsAlreadyInit = false;
            }
            // mSurfaceProjection.getHolder().removeCallback(this);

            synchronized (mLock) {
                if (mDisplayPresenter != null) {
                    mDisplayPresenter.notifySurfaceDestoryed();
                }
            }
            if (mDisplaySurface != null) {
                mDisplaySurface.release();
                mDisplaySurface = null;
            }
        }
    };

    @Override
    protected void onStart() {
        super.onStart();
        LogUtil.debug(TAG,"Lifecycle --- onStart: " + this);
        LogUtil.debug(TAG,"Lifecycle --- mIsRegisterReceiver: " + mIsRegisterReceiver);
    }

    @Override
    protected void onRestart() {
        super.onRestart();
        LogUtil.debug(TAG,"Lifecycle --- onRestart: " + this);
        /**
         * [CACDF-16273]
         * Backcar and CarPlay Projection screen switch to
         * each other quickly, will not call releaseSurface()
         * function, so need set mIsAlreadyInit 'false' when
         * onNewIntent or onRestart called.
         */
        synchronized (mLock) {
            mIsAlreadyInit = false;
        }
        init();
    }

    @Override
    protected void onResume() {
        super.onResume();
        LogUtil.debug(TAG,"Lifecycle --- onResume: " + this);
        LogUtil.debug(TAG,"Lifecycle --- onResume mIsenableProjectionMode: " + mIsenableProjectionMode
            + "mHuConfig:" + mHuConfiguration);
        if (mDeviceMirrorDevice != null) {
            LogUtil.debug(TAG,"Lifecycle --- onResume mDeviceMirrorDevice mode: "
                + mDeviceMirrorDevice.getCurrentMode());
        } else {
            LogUtil.debug(TAG,"Lifecycle --- onResume mDeviceMirrorDevice is null");
        }
        sendEmptyMessageDelayed(AAP_DELAY_REMOVE_COVER_MESSAGE,
                AAP_DELAY_REMOVE_COVER_TIME);
        init();
        if (mDisplayPresenter != null) {
            mDisplayPresenter.subscribeHmiKeys();
        }
        synchronized (mLock) {
            mIsActivityProjection = true;
        }
        if (mHuConfiguration != null) {
            if (mHuConfiguration.equals(DisplayConst.MP_1024)
                || mHuConfiguration.equals(DisplayConst.TORO_1200)
                || mHuConfiguration.equals(DisplayConst.MP_1920)
                || mHuConfiguration.equals(DisplayConst.BEV_1920)) {
                getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_IMMERSIVE);
            } else {
                getWindow().getDecorView().setSystemUiVisibility(
                    MEAA_BARS_LOCK_FULLSCREEN
                    | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                    | View.SYSTEM_UI_FLAG_IMMERSIVE);
            }
        }
        onResumeSetVisibility();
        if (mDeviceMirrorDevice != null && mDeviceMirrorDevice
            .getCurrentMode() == DeviceMirrorConst.DeviceMirrorMode
            .DEVICE_MIRROR_MODE_CARPLAY.toNumber()) {
            LogUtil.debug(TAG, "Lifecycle --- onResume cp mDisplayPresenter "
                + mDisplayPresenter + "mDisplaySurface" + mDisplaySurface);
            synchronized (mLock) {
                if (!mIsenableProjectionMode) {
                    LogUtil.debug(TAG,"onResume --- Enable CarPlay Mode true");
                    StatusBarSupport.getInstance(mContext).enableCarPlayMode(true);
                    mIsenableProjectionMode = true;
                }
            }
            LogUtil.debug(TAG,"onResume --- isAlreadyShow: " + isAlreadyShow);
            if (mDisplayPresenter != null && mDisplaySurface != null
                    && !isAlreadyShow) {
                isAlreadyShow = mDisplayPresenter.show(mDisplaySurface, mScreenWidth, mScreenHeight);
            }
        } else if (mDeviceMirrorDevice != null && mDeviceMirrorDevice
            .getCurrentMode() == DeviceMirrorConst.DeviceMirrorMode
            .DEVICE_MIRROR_MODE_ANDROIDAUTO.toNumber()) {
            LogUtil.debug(TAG, "Lifecycle --- onResume aa mDisplayPresenter "
                + mDisplayPresenter + "mDisplaySurface" + mDisplaySurface);
            synchronized (mLock) {
                if (!mIsenableProjectionMode) {
                    LogUtil.debug(TAG,"onResume ---Enable AndroidAuto Mode true");
                    StatusBarSupport.getInstance(mContext).enableAndroidAutoMode(true);
                    LogUtil.debug(TAG,"onResume ---Update AA display mode: " + mAaDisplayMode);
                    if (mAaDisplayMode >= AAP_DISPLAY_MODE_480P
                        && mAaDisplayMode <= AAP_DISPLAY_MODE_1080P) {
                        Message message = Message.obtain();
                        message.what = mAaDisplayMode;
                        mHandler.sendMessage(message);
                    }
                    mIsenableProjectionMode = true;
                }
            }
        } else if (mDeviceMirrorDevice != null && mDeviceMirrorDevice
            .getCurrentMode() == DeviceMirrorConst.DeviceMirrorMode
            .DEVICE_MIRROR_MODE_CARLIFE.toNumber()) {
            LogUtil.debug(TAG, "Lifecycle --- onResume cl mDisplayPresenter "
                + mDisplayPresenter + "mDisplaySurface" + mDisplaySurface);
            LogUtil.debug(TAG,"onResume --- isAlreadyShow: " + isAlreadyShow);
            synchronized (mLock) {
                if (!mIsenableProjectionMode) {
                    LogUtil.debug(TAG,"onResume --- Enable CarLife Mode true");
                    StatusBarSupport.getInstance(mContext).enableCarLifeMode(true);
                    mIsenableProjectionMode = true;
                }
            }
            if (mDisplayPresenter != null && mDisplaySurface != null
                    && !isAlreadyShow) {
                isAlreadyShow = mDisplayPresenter.show(mDisplaySurface, mScreenWidth, mScreenHeight);
            }
        }
        LogUtil.debug(TAG,"Lifecycle --- onResume end");
    }

    @Override
    protected void onPause() {
        super.onPause();
        LogUtil.debug(TAG,"Lifecycle --- onPause: " + this);
        synchronized (mLock) {
            mIsActivityProjection = false;
        }
        onPauseSetVisibility();
        if (mDisplayPresenter != null) {
            mDisplayPresenter.unsubscribeHmiKeys();
        }
        synchronized (mLock) {
            if (mDeviceMirrorDevice != null && (mDeviceMirrorDevice
                .getCurrentMode() == DeviceMirrorConst.DeviceMirrorMode
                .DEVICE_MIRROR_MODE_CARPLAY.toNumber() || mDeviceMirrorDevice
                .getCurrentMode() == DeviceMirrorConst.DeviceMirrorMode
                .DEVICE_MIRROR_MODE_CARLIFE.toNumber())) {
                if (mDisplayPresenter != null) {
                    mDisplayPresenter.hide();
                    isAlreadyShow = false;
                }
            }
        }
        synchronized (mLock) {
            if (mDeviceMirrorDevice != null && mIsenableProjectionMode) {
                if (mDeviceMirrorDevice.getCurrentMode() == DeviceMirrorConst.DeviceMirrorMode
                        .DEVICE_MIRROR_MODE_ANDROIDAUTO.toNumber()) {
                    LogUtil.debug(TAG,"Enable AndroidAuto Mode false");
                    StatusBarSupport.getInstance(mContext).enableAndroidAutoMode(false);
                } else if (mDeviceMirrorDevice.getCurrentMode() == DeviceMirrorConst.DeviceMirrorMode
                        .DEVICE_MIRROR_MODE_CARPLAY.toNumber()) {
                    LogUtil.debug(TAG,"Enable CarPlay Mode false start");
                    StatusBarSupport.getInstance(mContext).enableCarPlayMode(false);
                    LogUtil.debug(TAG,"Enable CarPlay Mode false end");
                } else if (mDeviceMirrorDevice.getCurrentMode() == DeviceMirrorConst.DeviceMirrorMode
                        .DEVICE_MIRROR_MODE_CARLIFE.toNumber()) {
                    LogUtil.debug(TAG,"Enable CarLife Mode false");
                    StatusBarSupport.getInstance(mContext).enableCarLifeMode(false);
                }
                mIsenableProjectionMode = false;
                LogUtil.debug(TAG,"onPause end");
            }
        }
    }

    @Override
    protected void onStop() {
        super.onStop();
        LogUtil.debug(TAG,"Lifecycle --- onStop: " + this);
        LogUtil.debug(TAG,"Lifecycle --- onStop isRelease: " + isRelease);
        LogUtil.debug(TAG,"Lifecycle --- onStop mIsRegisterReceiver: " + mIsRegisterReceiver);
        LogUtil.debug(TAG,"Lifecycle --- onStop mIsenableProjectionMode: " + mIsenableProjectionMode);
        synchronized (mLock) {
            mIsActivityProjection = false;
        }
        releaseSurface();
        // Start add for CACDF-27786 by liliaanghua at 2019/10/15
        synchronized (mLock) {
            if (mDeviceMirrorDevice != null && mIsenableProjectionMode) {
                if (mDeviceMirrorDevice.getCurrentMode() == DeviceMirrorConst.DeviceMirrorMode
                        .DEVICE_MIRROR_MODE_ANDROIDAUTO.toNumber()) {
                    LogUtil.debug(TAG,"Enable AndroidAuto Mode false");
                    StatusBarSupport.getInstance(mContext).enableAndroidAutoMode(false);
                } else if (mDeviceMirrorDevice.getCurrentMode() == DeviceMirrorConst.DeviceMirrorMode
                        .DEVICE_MIRROR_MODE_CARPLAY.toNumber()) {
                    LogUtil.debug(TAG,"Enable CarPlay Mode false");
                    StatusBarSupport.getInstance(mContext).enableCarPlayMode(false);
                } else if (mDeviceMirrorDevice.getCurrentMode() == DeviceMirrorConst.DeviceMirrorMode
                        .DEVICE_MIRROR_MODE_CARLIFE.toNumber()) {
                    LogUtil.debug(TAG,"Enable CarLife Mode false");
                    StatusBarSupport.getInstance(mContext).enableCarLifeMode(false);
                }
                mIsenableProjectionMode = false;
            }
        }
        // End add for CACDF-27786 by liliaanghua at 2019/10/15

        // CACDF-73185 finish the activity to release SurfaceView
        // CACDF-154848 cancel finish,release SurfaceView by releaseSurface method
        // CACDF-166425 cp need finish the activity.
        if (mDeviceMirrorDevice != null && (mDeviceMirrorDevice
            .getCurrentMode() == DeviceMirrorConst.DeviceMirrorMode
            .DEVICE_MIRROR_MODE_CARPLAY.toNumber())) {
            finish();
        }
        LogUtil.debug(TAG,"onStop end");
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        LogUtil.debug(TAG,"Lifecycle --- onDestroy " + isRelease
            + ", instance: " + this);
        LogUtil.debug(TAG,"Lifecycle --- mIsenableProjectionMode " + mIsenableProjectionMode);
        if (mDisplayPresenter != null) {
            mDisplayPresenter.unsubscribeHmiKeys();
        }
        synchronized (mLock) {
            if (mIsRegisterReceiver) {
                if (mContext != null) {
                    LogUtil.debug(TAG,"onDestroy unregisterReceiver Broadcast");
                    mContext.unregisterReceiver(mBroadcastReceiver);
                    mIsRegisterReceiver = false;
                }
            }
            if (mDisplaySurface != null) {
                mDisplaySurface.release();
            }
            if (mContext != null && mDeviceMirrorDevice != null && mIsenableProjectionMode) {
                if (mDeviceMirrorDevice.getCurrentMode() == DeviceMirrorConst.DeviceMirrorMode
                        .DEVICE_MIRROR_MODE_ANDROIDAUTO.toNumber()) {
                    LogUtil.debug(TAG,"Enable AndroidAuto Mode false");
                    StatusBarSupport.getInstance(mContext).enableAndroidAutoMode(false);
                } else if (mDeviceMirrorDevice.getCurrentMode() == DeviceMirrorConst.DeviceMirrorMode
                        .DEVICE_MIRROR_MODE_CARPLAY.toNumber()) {
                    LogUtil.debug(TAG,"Enable CarPlay Mode false");
                    StatusBarSupport.getInstance(mContext).enableCarPlayMode(false);
                } else if (mDeviceMirrorDevice.getCurrentMode() == DeviceMirrorConst.DeviceMirrorMode
                        .DEVICE_MIRROR_MODE_CARLIFE.toNumber()) {
                    LogUtil.debug(TAG,"Enable CarLife Mode false");
                    StatusBarSupport.getInstance(mContext).enableCarLifeMode(false);
                }
                mIsenableProjectionMode = false;
            }
            if (mDisplayPresenter != null) {
                LogUtil.debug(TAG, "Display Presenter is release!");
                mDisplayPresenter.release();
            }
            isAlreadyShow = false;
            mIsCarPlayInitSurface = false;
            mDeviceMirrorDevice = null;
            LogUtil.debug(TAG,"onDestroy end");
        }
    }

    @Override
    public void setPresenter(Presenter presenter) {
    }

    @Override
    public void showProjectionScreen(DeviceMirrorDevice linkDevice) {
        if (linkDevice == null) {
            LogUtil.info(TAG, "showProjectionScreen linkDevice is null do noting");
            return;
        }
        LogUtil.debug(TAG, "showProjectionScreen --- isRelease: " + isRelease
            + "--linkStatus:" + linkDevice.getStatus());
        LogUtil.debug(TAG, "showProjectionScreen --- isAlreadyShow: " + isAlreadyShow);
        int linkStatus = linkDevice.getStatus();
        int linkMode = linkDevice.getCurrentMode();
        if (mDeviceMirrorDevice != null
            && mDeviceMirrorDevice.getCurrentMode() != linkMode
            && linkStatus == DeviceMirrorConst.DeviceMirrorStatus
                .LINK_STATUS_ACTIVATED.ordinal()) {
            synchronized (mLock) {
                if (linkDevice.isAapMode()) {
                    LogUtil.debug(TAG,"showProjectionScreen Enable AndroidAuto Mode true");
                    StatusBarSupport.getInstance(mContext).enableAndroidAutoMode(true);
                    mIsenableProjectionMode = true;
                } else if (linkDevice.isCarPlayMode()) {
                    LogUtil.debug(TAG,"showProjectionScreen Enable Carplay Mode true");
                    StatusBarSupport.getInstance(mContext).enableCarPlayMode(true);
                    mIsenableProjectionMode = true;
                } else if (linkDevice.isCarLifeMode()) {
                    LogUtil.debug(TAG,"showProjectionScreen Enable CarLife Mode true");
                    StatusBarSupport.getInstance(mContext).enableCarLifeMode(true);
                    mIsenableProjectionMode = true;
                }
            }
        } else if (mDeviceMirrorDevice == null
                && (linkStatus == DeviceMirrorConst.DeviceMirrorStatus.LINK_STATUS_ACTIVATED.ordinal()
                || linkStatus == DeviceMirrorConst.DeviceMirrorStatus.LINK_STATUS_ACTIVATING.ordinal())) {
            if (linkDevice.isCarPlayMode() && !mIsenableProjectionMode) {
                synchronized (mLock) {
                    LogUtil.debug(TAG,"showProjectionScreen Enable Carplay Mode true");
                    StatusBarSupport.getInstance(mContext).enableCarPlayMode(true);
                    mIsenableProjectionMode = true;
                }
            }
        }
        mDeviceMirrorDevice = linkDevice;
        if (linkStatus == DeviceMirrorConst.DeviceMirrorStatus.LINK_STATUS_ACTIVATED
                .ordinal() || (linkDevice.isCarPlayMode()
                && linkStatus == DeviceMirrorConst.DeviceMirrorStatus.LINK_STATUS_ACTIVATING
                .ordinal()) || linkStatus == DeviceMirrorConst.DeviceMirrorStatus
                .LINK_STATUS_SHOW_VIDEO.ordinal()) {
            LogUtil.debug(TAG, "mIsCarPlayInitSurface: " + mIsCarPlayInitSurface);

            /**
             * Fix [CACDF-14159]
             * mDeviceMirrorDevice may be null in onResume function, so call
             * enableAndroidAutoMode(true) or enableCarPlayMode(true) here.
             */
            Message message = Message.obtain();
            message.what = MSG_ENABLE_PROJECTION_MODE;
            mHandler.sendMessage(message);

            synchronized (mLock) {
                if (mDeviceMirrorDevice != null && mDeviceMirrorDevice
                    .getCurrentMode() == DeviceMirrorConst.DeviceMirrorMode
                    .DEVICE_MIRROR_MODE_CARPLAY.toNumber()
                    && !mIsCarPlayInitSurface && mDisplaySurface != null) {
                    LogUtil.debug(TAG, "carPlayInitSurface mDisplayPresenter:"
                        + mDisplayPresenter);
                    if (mDisplayPresenter != null) {
                        mDisplayPresenter.carPlayInitSurface(mDisplaySurface);
                    }
                    mIsCarPlayInitSurface = true;
                }

                if (mDisplayPresenter != null && !isAlreadyShow
                            && mDisplaySurface != null
                            && mScreenWidth > 0 && mScreenHeight > 0) {
                    isAlreadyShow = mDisplayPresenter.show(mDisplaySurface, mScreenWidth, mScreenHeight);
                }
            }
        } else if (linkStatus == DeviceMirrorConst.DeviceMirrorStatus
                .LINK_STATUS_DEACTIVATED.ordinal()
                || linkStatus == DeviceMirrorConst.DeviceMirrorStatus
                .LINK_STATUS_CONNECT_FAILED.ordinal()
                || linkStatus == DeviceMirrorConst.DeviceMirrorStatus
                .LINK_STATUS_CONNECT_ERROR.ordinal()) {
            releaseSurface();
            finish();
        }

    }

    @Override
    public void requestVideoFocus(int requestType) {
        LogUtil.debug(TAG, "requestVideoFocus type: " + requestType
            + " isRelease:" + isRelease);

        if (requestType == DeviceMirrorConst.VideoFocusRequest
                .VIDEOFOCUS_REQUEST_NATIVE.ordinal()) {
            LogUtil.debug(TAG, "requestVideoFocus finish the activity");
            /**
             * [CACDF-2564] [DVM HMI Test] "Return to Uconnect" button
             * in Android Auto is not worked.
             * So remove the follow code.
             */
            /*
            if (mDisplayPresenter != null && mDisplayPresenter
                    .getLinkMode() == DeviceMirrorConst.DeviceMirrorMode
                    .DEVICE_MIRROR_MODE_ANDROIDAUTO.toNumber()) {
                Intent homeIntent = new Intent(Intent.ACTION_MAIN);
                homeIntent.addCategory(Intent.CATEGORY_HOME);
                homeIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(homeIntent);
            }
            */
            releaseSurface();
            finish();
        } else if (requestType == DeviceMirrorConst.VideoFocusRequest
                .VIDEOFOCUS_REQUEST_AA_480P.ordinal()) {
            Message message = Message.obtain();
            message.what = AAP_DISPLAY_MODE_480P;
            mHandler.sendMessage(message);
        } else if (requestType == DeviceMirrorConst.VideoFocusRequest
                .VIDEOFOCUS_REQUEST_AA_720P.ordinal()) {
            Message message = Message.obtain();
            message.what = AAP_DISPLAY_MODE_720P;
            mHandler.sendMessage(message);
        }  else if (requestType == DeviceMirrorConst.VideoFocusRequest
                .VIDEOFOCUS_REQUEST_AA_1080P.ordinal()) {
            Message message = Message.obtain();
            message.what = AAP_DISPLAY_MODE_1080P;
            mHandler.sendMessage(message);
        } else if (requestType == DeviceMirrorConst.VideoFocusRequest
                .VIDEOFOCUS_REQUEST_VIDEO_DATA.ordinal()) {
            mHandler.sendEmptyMessage(MESSAGE_HIDE_VIDEOCOVER_SHOW_SURFACEVIEW);
        }
    }

    private final OnTouchListener mOnTouchListener = new OnTouchListener() {

            @Override
            public boolean onTouch(View view, MotionEvent event) {
                mSurfaceProjection.getParent().requestDisallowInterceptTouchEvent(true);
                if (mDisplayPresenter != null) {
                    mDisplayPresenter.screenTouchEvent(event);
                }
                return true;
            }

    };

    /**
     * Release surface.
     */
    private void releaseSurface() {
        if (!isRelease) {
            LogUtil.debug(TAG, "releaseSurface  isReleas:" + isRelease);
            if (mDisplaySurface != null) {
                LogUtil.debug(TAG, "Surface is release!");
                mDisplaySurface.release();
                mDisplaySurface = null;
            }
            LogUtil.debug(TAG, "releaseSurface  isHideSurface:" + isHideSurface);
            if (!isHideSurface) {
                if (mDisplayPresenter != null) {
                    mDisplayPresenter.hide();
                    /**
                     * Fix [CACDF-14159]
                     * Start current activity again when current activity is on top,
                     * enableAndroidAutoMode(false) or enableCarPlayMode(false) in
                     * life cycle onStop function will be called after new projection
                     * screen showing, there will be issue that projection screen is
                     * showing with menu bar, so disable mode after hide function.
                     */
                    Message message = Message.obtain();
                    message.what = MSG_DISABLE_PROJECTION_MODE;
                    mHandler.sendMessage(message);
                    isAlreadyShow = false;
                }
                isHideSurface = true;
            }
            isRelease = true;
            mIsAlreadyInit = false;
            onRemoveFragment();
        }
    }

    /**
     * Init flags, DisplayPresenter and register receiver, etc.
     */
    private void init() {
        LogUtil.debug(TAG, "init --- mIsAlreadyInit: " + mIsAlreadyInit);
        LogUtil.debug(TAG, "init --- mIsRegisterReceiver: " + mIsRegisterReceiver);
        if (!mIsAlreadyInit) {
            synchronized (mLock) {
                isAlreadyShow = false;
                mDisplayPresenter.init();
                mIsCarPlayInitSurface = false;
                mIsenableProjectionMode = false;

                if (!mIsRegisterReceiver) {
                    IntentFilter onFinishIntentFilter = new IntentFilter(RECEIVER_FINISH_ACTION);
                    mContext.registerReceiver(mBroadcastReceiver, onFinishIntentFilter);
                    mIsRegisterReceiver = true;
                }
            }

            isHideSurface = false;
            isRelease = false;
            mIsAlreadyInit = true;
            mIsHideLunchPage = false;
            mIsShowClSurface = false;
            mSurfaceProjection = (SurfaceView)findViewById(R.id.surface_projection);
            if (mCurrentConnectMode != DeviceMirrorConst.DeviceMirrorMode
                .DEVICE_MIRROR_MODE_CARPLAY.toNumber()) {
                // CarPlay show method will use WindowManager Surface, will not use surface from DisplayActivity.
                // So disable the touch listener.
                mSurfaceProjection.setOnTouchListener(mOnTouchListener);
            }
            mSurfaceProjection.getHolder().addCallback(mSurfaceHolderCallback);
            setDisplayParams();
        }
    }

    private void setDisplayParams() {
        String huConfiguration = SystemProperties.get(DisplayConst.DEBUG_HU_CONFIGURATION, "MP_1024");
        String huGen3ScreenConfiguration = SystemProperties.get(DisplayConst.GEN3_CP_8_4_INCH_CONFIG, "");
        LogUtil.debug(TAG, "setDisplayParams huConfiguration: " + huConfiguration
            + " " + huGen3ScreenConfiguration + " " + mCurrentConnectMode);
        FrameLayout.LayoutParams displayParams = null;
        if (mDisplayArea != null) {
            displayParams = (FrameLayout.LayoutParams)mDisplayArea.getLayoutParams();
        }
        FrameLayout.LayoutParams surfaceParams = null;
        if (mSurfaceProjection != null) {
            surfaceParams = (FrameLayout.LayoutParams)mSurfaceProjection.getLayoutParams();
        }
        mHuConfiguration = huConfiguration;
        if (huConfiguration.equals(DisplayConst.MP_1024)) {
            if (displayParams != null) {
                displayParams.width = DisplayConst.MP_WIDTH;
                displayParams.height = DisplayConst.MP_HEIGHT;
            }
            if (surfaceParams != null) {
                surfaceParams.width = DisplayConst.MP_SURFACE_WIDTH;
                surfaceParams.height = DisplayConst.MP_SURFACE_HEIGHT;
            }
            if (mDisplayArea != null) {
                mDisplayArea.setLayoutParams(displayParams);
            }
            if (mSurfaceProjection != null) {
                mSurfaceProjection.setLayoutParams(surfaceParams);
            }
            if (mCoverView != null) {
                mCoverView.setLayoutParams(surfaceParams);
            }
            mAaSurfaceWidth480P = DisplayConst.MP_AAP_WIDTH_480P;
            mAaSurfaceHeight480P = DisplayConst.MP_AAP_HEIGHT_480P;
            mAaScrollVertical480P = DisplayConst.MP_AAP_SCROLL_Y_BY_480P;
            mAaScrollHorizontal480P = DisplayConst.MP_AAP_SCROLL_X_BY_480P;
            mAaSurfaceWidth720P = DisplayConst.MP_AAP_WIDTH_720P;
            mAaSurfaceHeight720P = DisplayConst.MP_AAP_HEIGHT_720P;
            mAaScrollVertical720P = DisplayConst.MP_AAP_SCROLL_Y_BY_720P;
            mAaScrollHorizontal720P = DisplayConst.MP_AAP_SCROLL_X_BY_720P;
        } else if (huConfiguration.equals(DisplayConst.TORO_1280)) {
            if (displayParams != null) {
                displayParams.width = DisplayConst.TORO_WIDTH;
                displayParams.height = DisplayConst.TORO_HEIGHT;
            }
            if (surfaceParams != null) {
                surfaceParams.width = DisplayConst.TORO_SURFACE_WIDTH;
                surfaceParams.height = DisplayConst.TORO_SURFACE_HEIGHT;
            }
            if (mDisplayArea != null) {
                mDisplayArea.setLayoutParams(displayParams);
            }
            if (mSurfaceProjection != null) {
                mSurfaceProjection.setLayoutParams(surfaceParams);
            }
            if (mCoverView != null) {
                mCoverView.setLayoutParams(surfaceParams);
            }
            mAaSurfaceWidth480P = DisplayConst.TORO_AAP_WIDTH_480P;
            mAaSurfaceHeight480P = DisplayConst.TORO_AAP_HEIGHT_480P;
            mAaScrollVertical480P = DisplayConst.TORO_AAP_SCROLL_Y_BY_480P;
            mAaScrollHorizontal480P = DisplayConst.TORO_AAP_SCROLL_X_BY_480P;
            mAaSurfaceWidth720P = DisplayConst.TORO_AAP_WIDTH_720P;
            mAaSurfaceHeight720P = DisplayConst.TORO_AAP_HEIGHT_720P;
            mAaScrollVertical720P = DisplayConst.TORO_AAP_SCROLL_Y_BY_720P;
            mAaScrollHorizontal720P = DisplayConst.TORO_AAP_SCROLL_X_BY_720P;
        } else if (huConfiguration.equals(DisplayConst.BEV_1920)) {
            if (displayParams != null) {
                displayParams.width = DisplayConst.BEV_WIDTH;
                displayParams.height = DisplayConst.BEV_HEIGHT;
            }
            if (surfaceParams != null) {
                surfaceParams.width = DisplayConst.BEV_SURFACE_WIDTH;
                surfaceParams.height = DisplayConst.BEV_SURFACE_HEIGHT;
            }
            if (mDisplayArea != null) {
                mDisplayArea.setLayoutParams(displayParams);
            }
            if (mSurfaceProjection != null) {
                mSurfaceProjection.setLayoutParams(surfaceParams);
            }
            if (mCoverView != null) {
                mCoverView.setLayoutParams(surfaceParams);
            }
            mAaSurfaceWidth480P = DisplayConst.BEV_AAP_WIDTH_480P;
            mAaSurfaceHeight480P = DisplayConst.BEV_AAP_HEIGHT_480P;
            mAaScrollVertical480P = DisplayConst.BEV_AAP_SCROLL_Y_BY_480P;
            mAaScrollHorizontal480P = DisplayConst.BEV_AAP_SCROLL_X_BY_480P;
            mAaSurfaceWidth720P = DisplayConst.BEV_AAP_WIDTH_720P;
            mAaSurfaceHeight720P = DisplayConst.BEV_AAP_HEIGHT_720P;
            mAaScrollVertical720P = DisplayConst.BEV_AAP_SCROLL_Y_BY_720P;
            mAaScrollHorizontal720P = DisplayConst.BEV_AAP_SCROLL_X_BY_720P;
            mAaSurfaceWidth1080P = DisplayConst.BEV_AAP_WIDTH_1080P;
            mAaSurfaceHeight1080P = DisplayConst.BEV_AAP_HEIGHT_1080P;
            mAaScrollVertical1080P = DisplayConst.BEV_AAP_SCROLL_Y_BY_1080P;
            mAaScrollHorizontal1080P = DisplayConst.BEV_AAP_SCROLL_X_BY_1080P;
        } else if (huConfiguration.equals(DisplayConst.TORO_1200)) {
            if (displayParams != null) {
                displayParams.width = DisplayConst.TORO_1200P_WIDTH;
                displayParams.height = DisplayConst.TORO_1200P_HEIGHT;
            }
            if (surfaceParams != null) {
                surfaceParams.width = DisplayConst.TORO_1200P_SURFACE_WIDTH;
                surfaceParams.height = DisplayConst.TORO_1200P_SURFACE_HEIGHT;
            }
            if (mDisplayArea != null) {
                mDisplayArea.setLayoutParams(displayParams);
            }
            if (mSurfaceProjection != null) {
                mSurfaceProjection.setLayoutParams(surfaceParams);
            }
            if (mCoverView != null) {
                mCoverView.setLayoutParams(surfaceParams);
            }
            mAaSurfaceWidth480P = DisplayConst.TORO_1200P_AAP_WIDTH_480P;
            mAaSurfaceHeight480P = DisplayConst.TORO_1200P_AAP_HEIGHT_480P;
            mAaScrollVertical480P = DisplayConst.TORO_1200P_AAP_SCROLL_Y_BY_480P;
            mAaScrollHorizontal480P = DisplayConst.TORO_1200P_AAP_SCROLL_X_BY_480P;
            mAaSurfaceWidth720P = DisplayConst.TORO_1200P_AAP_WIDTH_720P;
            mAaSurfaceHeight720P = DisplayConst.TORO_1200P_AAP_HEIGHT_720P;
            mAaScrollVertical720P = DisplayConst.TORO_1200P_AAP_SCROLL_Y_BY_720P;
            mAaScrollHorizontal720P = DisplayConst.TORO_1200P_AAP_SCROLL_X_BY_720P;
            mAaSurfaceWidth1080P = DisplayConst.TORO_1200P_AAP_WIDTH_1080P;
            mAaSurfaceHeight1080P = DisplayConst.TORO_1200P_AAP_HEIGHT_1080P;
            mAaScrollVertical1080P = DisplayConst.TORO_1200P_AAP_SCROLL_Y_BY_1080P;
            mAaScrollHorizontal1080P = DisplayConst.TORO_1200P_AAP_SCROLL_X_BY_1080P;
        } else if (huConfiguration.equals(DisplayConst.MP_1920)) {
            if (displayParams != null) {
                displayParams.width = DisplayConst.MP_1920P_WIDTH;
                displayParams.height = DisplayConst.MP_1920P_HEIGHT;
            }
            if (surfaceParams != null) {
                surfaceParams.width = DisplayConst.MP_1920P_SURFACE_WIDTH;
                surfaceParams.height = DisplayConst.MP_1920P_SURFACE_HEIGHT;
            }
            if (mDisplayArea != null) {
                mDisplayArea.setLayoutParams(displayParams);
            }
            if (mSurfaceProjection != null) {
                mSurfaceProjection.setLayoutParams(surfaceParams);
            }
            if (mCoverView != null) {
                mCoverView.setLayoutParams(surfaceParams);
            }
            mAaSurfaceWidth480P = DisplayConst.MP_1920P_AAP_WIDTH_480P;
            mAaSurfaceHeight480P = DisplayConst.MP_1920P_AAP_HEIGHT_480P;
            mAaScrollVertical480P = DisplayConst.MP_1920P_AAP_SCROLL_Y_BY_480P;
            mAaScrollHorizontal480P = DisplayConst.MP_1920P_AAP_SCROLL_X_BY_480P;
            mAaSurfaceWidth720P = DisplayConst.MP_1920P_AAP_WIDTH_720P;
            mAaSurfaceHeight720P = DisplayConst.MP_1920P_AAP_HEIGHT_720P;
            mAaScrollVertical720P = DisplayConst.MP_1920P_AAP_SCROLL_Y_BY_720P;
            mAaScrollHorizontal720P = DisplayConst.MP_1920P_AAP_SCROLL_X_BY_720P;
            mAaSurfaceWidth1080P = DisplayConst.MP_1920P_AAP_WIDTH_1080P;
            mAaSurfaceHeight1080P = DisplayConst.MP_1920P_AAP_HEIGHT_1080P;
            mAaScrollVertical1080P = DisplayConst.MP_1920P_AAP_SCROLL_Y_BY_1080P;
            mAaScrollHorizontal1080P = DisplayConst.MP_1920P_AAP_SCROLL_X_BY_1080P;
        }

        if (huGen3ScreenConfiguration.equals(DisplayConst.GEN3_CP_8_4_INCH_ENABLE)
            && mCurrentConnectMode == DeviceMirrorConst.DeviceMirrorMode
                .DEVICE_MIRROR_MODE_CARPLAY.toNumber()) {
            if (displayParams != null) {
                displayParams.width = DisplayConst.GEN3_WIDTH;
                displayParams.height = DisplayConst.GEN3_HEIGHT;
            }
            if (surfaceParams != null) {
                surfaceParams.width = DisplayConst.GEN3_SURFACE_WIDTH;
                surfaceParams.height = DisplayConst.GEN3_SURFACE_HEIGHT;
            }
            if (mDisplayArea != null) {
                mDisplayArea.setLayoutParams(displayParams);
            }
            if (mSurfaceProjection != null) {
                mSurfaceProjection.setLayoutParams(surfaceParams);
            }
            if (mCoverView != null) {
                mCoverView.setLayoutParams(surfaceParams);
            }
        }
    }

    /**
     * Send empty messag delay.
     */
    private void sendEmptyMessageDelayed(int what, long delayTime) {
        if (mHandler != null) {
            LogUtil.info(TAG, "sendEmptyMessageDelayed what:" + what);
            mHandler.sendEmptyMessageDelayed(what, delayTime);
        }
    }

    /**
     * Remove message.
     */
    private void removeMessage(int what) {
        if (mHandler != null) {
            if (mHandler.hasMessages(what)) {
                LogUtil.info(TAG, "removeMessage what:" + what);
                mHandler.removeMessages(what);
            }
        }
    }

    /**
     * Set show Visibility .
     */
    private void setShowVisibility(int type, boolean visible) {
        LogUtil.debug(TAG,"setShowVisibility type " + type + " visible " + visible);
        switch (type) {
            case DisplayConst.TYPE_CARLIFE_LOGO:
                if (mCarlifeLogoLayout != null) {
                    if (visible) {
                        mCarlifeLogoLayout.setVisibility(View.VISIBLE);
                    }  else {
                        mCarlifeLogoLayout.setVisibility(View.INVISIBLE);
                    }
                }
                break;
            case DisplayConst.TYPE_SURFACE:
                if (mSurfaceProjection != null) {
                    if (visible) {
                        mSurfaceProjection.setVisibility(View.VISIBLE);
                    }  else {
                        mSurfaceProjection.setVisibility(View.INVISIBLE);
                    }
                }
                break;
            case DisplayConst.TYPE_ANDROIDAUTO_COVER:
                if (mCoverView != null) {
                    if (visible) {
                        mCoverView.setVisibility(View.VISIBLE);
                    }  else {
                        mCoverView.setVisibility(View.INVISIBLE);
                    }
                }
                break;
            case DisplayConst.TYPE_CARLIFE_LUNCHPAGR:
                if (mLunchPageView != null) {
                    if (visible) {
                        mLunchPageView.setImageDrawable(mLaunchPageDrawable);
                        mLunchPageView.setVisibility(View.VISIBLE);
                    }  else {
                        mLunchPageView.setVisibility(View.INVISIBLE);
                        mLunchPageView.setImageDrawable(null);
                    }
                }
                break;
            default:
                break;
        }
    }

    /**
     * Get connect mode.
     */
    private void getCurrentConnectMode() {
        String currentMode = SystemProperties.get(
            DeviceMirrorConst.DEBUG_CONNECT_TYPE, DeviceMirrorConst.INVALID_MODE);
        if (currentMode.equals(DeviceMirrorConst.CARPLAY_MODE)) {
            mCurrentConnectMode = DeviceMirrorConst.DeviceMirrorMode
                .DEVICE_MIRROR_MODE_CARPLAY.toNumber();
        } else if (currentMode.equals(DeviceMirrorConst.ANDROIDAUTO_MODE)) {
            mCurrentConnectMode = DeviceMirrorConst.DeviceMirrorMode
                .DEVICE_MIRROR_MODE_ANDROIDAUTO.toNumber();
        } else if (currentMode.equals(DeviceMirrorConst.CARLIFE_MODE)) {
            mCurrentConnectMode = DeviceMirrorConst.DeviceMirrorMode
                .DEVICE_MIRROR_MODE_CARLIFE.toNumber();
        } else {
            mCurrentConnectMode = DeviceMirrorConst.DeviceMirrorMode
                .DEVICE_MIRROR_MODE_NULL.toNumber();
        }
        LogUtil.debug(TAG,"getCurrentConnectMode mCurrentConnectMode is " + mCurrentConnectMode);
    }

    /**
     * onResume set visiblity.
     */
    private void onResumeSetVisibility() {
        LogUtil.debug(TAG,"onResumeSetVisibility mCurrentConnectMode is " + mCurrentConnectMode);
        if (mCurrentConnectMode
            == DeviceMirrorConst.DeviceMirrorMode.DEVICE_MIRROR_MODE_CARPLAY.toNumber()) {
            setShowVisibility(DisplayConst.TYPE_CARLIFE_LOGO, false);
            setShowVisibility(DisplayConst.TYPE_CARLIFE_LUNCHPAGR, false);
            removeMessage(AAP_DELAY_REMOVE_COVER_MESSAGE);
            setShowVisibility(DisplayConst.TYPE_ANDROIDAUTO_COVER, false);
        } else if (mCurrentConnectMode
            == DeviceMirrorConst.DeviceMirrorMode.DEVICE_MIRROR_MODE_ANDROIDAUTO.toNumber()) {
            setShowVisibility(DisplayConst.TYPE_ANDROIDAUTO_COVER, true);
            setShowVisibility(DisplayConst.TYPE_CARLIFE_LOGO, false);
            setShowVisibility(DisplayConst.TYPE_CARLIFE_LUNCHPAGR, false);
        } else if (mCurrentConnectMode
            == DeviceMirrorConst.DeviceMirrorMode.DEVICE_MIRROR_MODE_CARLIFE.toNumber()) {
            setShowVisibility(DisplayConst.TYPE_CARLIFE_LOGO, true);
            removeMessage(AAP_DELAY_REMOVE_COVER_MESSAGE);
            setShowVisibility(DisplayConst.TYPE_ANDROIDAUTO_COVER, false);
            setShowVisibility(DisplayConst.TYPE_SURFACE, true);

            String currentStatus = SystemProperties.get(DeviceMirrorConst.DEBUG_LAUNCH_PAGE_STATUS,
                DeviceMirrorConst.LAUNCH_PAGE_SHOW);
            LogUtil.debug(TAG,"onResumeSetVisibility currentStatus is " + currentStatus);
            if (currentStatus.equals(DeviceMirrorConst.LAUNCH_PAGE_SHOW)) {
                SystemProperties.set(DeviceMirrorConst.DEBUG_LAUNCH_PAGE_STATUS, DeviceMirrorConst.LAUNCH_PAGE_HIDE);
                sendEmptyMessageDelayed(MSG_DELAY_SHOW_CARLIFE_LUNCHPAGE,
                        CL_DELAY_SHOW_LUNCHPAGE_TIME);
                sendEmptyMessageDelayed(MSG_DELAY_HIDE_CARLIFE_LUNCHPAGE,
                        CL_DELAY_HIDE_LUNCHPAGE_TIME);
            } else {
                mIsHideLunchPage = true;
            }
        } else {
            setShowVisibility(DisplayConst.TYPE_CARLIFE_LOGO, false);
            setShowVisibility(DisplayConst.TYPE_CARLIFE_LUNCHPAGR, false);
        }
    }

    /**
     * onResume set visiblity.
     */
    private void onPauseSetVisibility() {
        LogUtil.debug(TAG,"onPauseSetVisibility mCurrentConnectMode is " + mCurrentConnectMode);
        if (mCurrentConnectMode
            == DeviceMirrorConst.DeviceMirrorMode.DEVICE_MIRROR_MODE_CARPLAY.toNumber()
            || mCurrentConnectMode
            == DeviceMirrorConst.DeviceMirrorMode.DEVICE_MIRROR_MODE_ANDROIDAUTO.toNumber()) {
            removeMessage(AAP_DELAY_REMOVE_COVER_MESSAGE);
            // setShowVisibility(DisplayConst.TYPE_ANDROIDAUTO_COVER, true);
        } else if (mCurrentConnectMode
            == DeviceMirrorConst.DeviceMirrorMode.DEVICE_MIRROR_MODE_CARLIFE.toNumber()) {
            setShowVisibility(DisplayConst.TYPE_CARLIFE_LOGO, false);
            setShowVisibility(DisplayConst.TYPE_CARLIFE_LUNCHPAGR, false);
            removeMessage(AAP_DELAY_REMOVE_COVER_MESSAGE);
            setShowVisibility(DisplayConst.TYPE_ANDROIDAUTO_COVER, false);
            setShowVisibility(DisplayConst.TYPE_SURFACE, false);
        }
        LogUtil.debug(TAG,"onPauseSetVisibility end");
    }

    /**
     * Add HVAC fragment.
     */
    public final void onAddFragment() {
        LogUtil.debug(TAG,"onAddFragment is invoke");
        if (getFragmentManager() != null) {
            if (mFragment == null) {
                try {
                    mFragment = MeaaFragmentWrapper.newInstance(
                        "com.mitsubishielectric.ahu.app.climate.HVACAAFiller924Fragment",
                        "com.mitsubishielectric.ahu.app.climate", null);
                } catch (Exception ex) {
                    LogUtil.warning(TAG, "Failed to load climate fragment: " + ex.getMessage());
                }
            }
            if (mFragment != null) {
                LogUtil.debug(TAG,"onAddFragment  beginTransaction");
                LogUtil.debug(TAG, "mFragmeng: " + mFragment);
                try {
                    getSupportFragmentManager().beginTransaction()
                        .replace(R.id.layout_hvac_area, mFragment).commit();
                } catch (IllegalStateException ex) {
                    LogUtil.error(TAG, "onAddFragment IllegalStateException: " + ex.getMessage());
                }
            }
        }
    }

    /**
     * Remove HVAC fragment.
     */
    public final void onRemoveFragment() {
        LogUtil.debug(TAG,"onRemoveFragment is invoke");
        LogUtil.debug(TAG, "Fragment:" + mFragment);
        if (mFragment != null) {
            try {
                LogUtil.debug(TAG, "onRemoveFragment will remove fragment and commit");
                getSupportFragmentManager().beginTransaction().remove(mFragment).commit();
            } catch (IllegalStateException ex) {
                LogUtil.error(TAG, "onRemoveFragment IllegalStateException: " + ex.getMessage());
            }

            mFragment = null;
        }
    }
}
