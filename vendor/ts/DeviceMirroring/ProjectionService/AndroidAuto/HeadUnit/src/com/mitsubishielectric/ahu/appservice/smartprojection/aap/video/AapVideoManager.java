/////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
/////////////////////////////////////////////////////////////////
/// @file    AapVideoManager.java
/// @brief    AapVideoManager.
/// @details  Manage aap video.
/// @version 1.0
/// @author  guoxin
/// @date    2018-06-08
/////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                     NAME          DESCRIPTION
/// 2018-06-08               guoxin         Create.
/////////////////////////////////////////////////////////////////


package com.mitsubishielectric.ahu.appservice.smartprojection.aap.video;

import com.google.android.projection.protocol.VideoFrame;
import com.google.android.projection.protocol.VideoSink;
import com.google.android.projection.proto.Protos.KeyCode;
import com.google.android.projection.proto.Protos.MediaCodecType;
import com.google.android.projection.proto.Protos.VideoConfiguration;

import com.mitsubishielectric.ahu.appservice.smartprojection.aap.AapController;
import com.mitsubishielectric.ahu.appservice.smartprojection.aap.input.HandleInputEvent;
import com.mitsubishielectric.ahu.appservice.smartprojection.aap.sink.GalIntegration;
import com.mitsubishielectric.ahu.appservice.smartprojection.aap.common.AapConfig;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.LogUtil;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.resource.ResourceManager;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.resource.ResourceConst;
import com.mitsubishielectric.ahu.appservice.smartprojection.aap.audiofocus.StateManager;

import android.content.Context;
import android.graphics.Rect;
import android.util.DisplayMetrics;
import android.util.Log;
import android.os.SystemClock;
import android.view.Surface;
import android.content.Intent;
import android.os.Looper;
import android.os.Handler;
import android.os.Message;
import android.os.SystemProperties;
import java.util.concurrent.Semaphore;
import java.util.concurrent.TimeUnit;
import java.io.RandomAccessFile;
import java.nio.ByteBuffer;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;

public class AapVideoManager {
    private static final String TAG = AapVideoManager.class.getSimpleName();
    private static final boolean ENABLE_DEBUG_LOG = false;
    private static final int DECODER_ADDITIONAL_DEPTH = 1;
    private static final int FPS_60 = 60;
    private static final String FINISH_SHOW_ACTIVITY_ACTION
            = "com.mitsubishielectric.ahu.appservice.showprojection.displayactivity.RECEIVER_FINISH_ACTION";
    public static final String DUMP_VIDEO_PATH = "/sdcard/dumpAapVideo/AapVideo.h264";
    private RandomAccessFile mRandomFile = null;
    private static AapVideoManager mAapVideoManager;
    private static VideoPlayThread mVideoPlayThread = null;
    private final Object mLock = new Object();
    private Object syncObject = new Object();
    private Object releaseObject = new Object();
    private Surface mAlreadyShowSurface = null;

    // private Rect mVideoSize;
    private Context mContext;
    private GalIntegration mGal;
    private VideoPlayer mVideoPlayer;
    private int mRenderHeight = 0;
    private int mRenderWidth = 0;
    private int mHeight;
    private int mWidth;
    private int mCurrVideoFocus;
    private int mWaitShowHeight;
    private int mWaitShowWidth;
    private Surface mWaitShowSurface = null;
    private boolean mIsVideoDataAvaiable = false;
    private boolean mIsVideoSetup = false;
    private boolean mIsVideoShowing = false;
    private boolean mIsMdRequest = false;
    private boolean mIsShowInShowing = false;
    private boolean mIsDumpVideo = false;
    private boolean mIsNewSemaphore = false;
    private VideoDataListener mVideoDataListener;
    private ResourceManager mResourceManager;
    private Semaphore mCodecReleaseSemaphore = new Semaphore(0);

    private String mHuConfiguration = null;
    private int mResolutionWidth480P = 0;
    private int mResolutionHeight480P = 0;
    private int mResolutionWidth720P = 0;
    private int mResolutionHeight720P = 0;
    private int mResolutionWidth1080P = 0;
    private int mResolutionHeight1080P = 0;
    private int mRealDpi480P = 0;
    private int mRealDpi720P = 0;
    private int mRealDpi1080P = 0;
    private int mReportDpi480P = 0;
    private int mReportDpi720P = 0;
    private int mReportDpi1080P = 0;
    private float mPixelAspect480P = 1.0f;
    private float mPixelAspect720P = 1.0f;
    private float mPixelAspect1080P = 1.0f;
    private int mVideoHeight480P = AapConfig.VIDEO_SIZE_480P;
    private int mVideoHeight720P = AapConfig.VIDEO_SIZE_720P;
    private int mSurfaceWidth = 0;
    private int mSurfaceHeght480P = 0;
    private int mSurfaceHeght720P = 0;
    private int mSurfaceHeght1080P = 0;

    private static final int REQUEST_WAIT_CODEC_TIME_MS = 500;

    public interface VideoDataListener {
        public void receiveVideoData();

        public void videoHasSetup();
    }

    private final VideoPlayer.Listener mVideoPlayerListener
        = new VideoPlayer.Listener() {
            @Override
        public void onFrameRendered(int sessionId) {
                synchronized (mLock) {
                    if (mGal != null) {
                        mGal.mainDisplayVideoSink.ackFrames(sessionId, 1);
                    }
                }
            }

            @Override
        public void onMediaCodecReleased() {
                if (mCodecReleaseSemaphore != null) {
                    LogUtil.info(TAG, "onMediaCodecReleased relese semaphore");
                    mCodecReleaseSemaphore.release();
                }
            }

            @Override
        public void onMediaCodecError() {
                LogUtil.info(TAG, "onMediaCodecError return to native");
                Intent finishShowActivityIntent = new Intent();
                finishShowActivityIntent.setAction(FINISH_SHOW_ACTIVITY_ACTION);
                if (mContext != null) {
                    mContext.sendBroadcast(finishShowActivityIntent);
                }
            }
        };

    private final VideoSink.ProjectionListener mProjectionListener
        = new VideoSink.ProjectionListener() {

            @Override
        public void onProjectionUpdate(VideoFrame frame) {
                // LogUtil.info(TAG, "onProjectionUpdate frame start");
                if (frame == null || frame.data == null) {
                    LogUtil.warning(TAG, "Invalid frame, skip it");
                    return;
                }
                setVideoDataAvaiable(true);
                if (mCurrVideoFocus == VideoSink.VIDEO_FOCUS_NATIVE
                    || mCurrVideoFocus == VideoSink.VIDEO_FOCUS_NATIVE_TRANSIENT) {
                    LogUtil.info(TAG, "onProjectionUpdate video is hide, do not handle");
                    return;
                }
                synchronized (releaseObject) {
                    if (mVideoPlayer != null) {
                        mVideoPlayer.decodeBuffer(frame);
                    }
                }
                if (mIsDumpVideo) {
                    ByteBuffer buffer = frame.data;
                    byte[] bufferArray = buffer.array();
                    saveVideoData(bufferArray);
                }
                // LogUtil.info(TAG, "onProjectionUpdate frame end");
            }

            @Override
        public void onSourceVideoConfigChanged(int width, int height, VideoConfiguration config) {
                LogUtil.debug(TAG, "onSourceVideoConfigChanged start mVideoPlayer:"
                    + (mVideoPlayer == null) + " height:" + height + " mWidth:" + width);
                mHeight = height;
                mWidth = width;
                synchronized (syncObject) {
                    prepareVideo(width, height);
                }
                if (height <= mVideoHeight480P) {
                    if (mVideoPlayer != null) {
                        mVideoPlayer.updateSurfaceSize(mSurfaceWidth, mSurfaceHeght480P);
                    }
                    mResourceManager.requestVideoFocus(ResourceConst.VideoFocusRequest
                        .VIDEOFOCUS_REQUEST_AA_480P);
                } else if (height <= mVideoHeight720P) {
                    if (mVideoPlayer != null) {
                        mVideoPlayer.updateSurfaceSize(mSurfaceWidth, mSurfaceHeght720P);
                    }
                    mResourceManager.requestVideoFocus(ResourceConst.VideoFocusRequest
                        .VIDEOFOCUS_REQUEST_AA_720P);
                } else {
                    if (mVideoPlayer != null) {
                        mVideoPlayer.updateSurfaceSize(mSurfaceWidth, mSurfaceHeght1080P);
                    }
                    mResourceManager.requestVideoFocus(ResourceConst.VideoFocusRequest
                        .VIDEOFOCUS_REQUEST_AA_1080P);
                }
                LogUtil.debug(TAG, "onSourceVideoConfigChanged end");
            }

            @Override
        public void onCodecConfig(byte[] data) {
                if (data == null) {
                    LogUtil.warning(TAG, "Skip null codec config data");
                    return;
                }
                LogUtil.debug(TAG, "onCodecConfig start data: " + data.length
                    + " mCurrVideoFocus:" + mCurrVideoFocus);
                if (mIsDumpVideo) {
                    saveVideoData(data);
                }
                /*
                if (mCurrVideoFocus == VideoSink.VIDEO_FOCUS_NATIVE) {
                    setVideoFocusThread();
                }
                */
                synchronized (releaseObject) {
                    if (mVideoPlayer != null) {
                        mVideoPlayer.handleCodecConfig(data);
                    }
                }
                LogUtil.debug(TAG, "onCodecConfig end");
            }

            @Override
        public void onCodecSetup(int mediaCodecType) {
                LogUtil.debug(TAG, "onCodecSetup start MD codec is OK.");
                if (mVideoDataListener != null) {
                    mVideoDataListener.videoHasSetup();
                }
                // set setup flag.
                setVideoSetUp(true);
                LogUtil.debug(TAG, "onCodecSetup end.");
            }

            @Override
        public void onVideoFocusRequest(final int focus, final int reason) {
                LogUtil.debug(TAG, "onVideoFocusRequest start focus is " + focus
                    + " mCurrVideoFocus:" + mCurrVideoFocus);
                if (mResourceManager != null) {
                    if (mCurrVideoFocus != focus) {
                        mIsMdRequest = true;
                        if (focus == VideoSink.VIDEO_FOCUS_PROJECTED) {
                            ResourceConst.VideoFocusReqResult result = mResourceManager
                                .requestVideoFocus(
                                ResourceConst.VideoFocusRequest
                                .VIDEOFOCUS_REQUEST_PROJECTED);
                            LogUtil.info(TAG, "onVideoFocusRequest focus result is "
                                + result);
                            if (result == ResourceConst.VideoFocusReqResult
                                .VIDEOFOCUS_REQUEST_FAILED) {
                                setVidoeFocus(false);
                            }
                        } else {
                            mResourceManager.requestVideoFocus(
                                ResourceConst.VideoFocusRequest
                                .VIDEOFOCUS_REQUEST_NATIVE);
                        }
                    } else {
                        mGal.mainDisplayVideoSink.setVideoFocus(focus, reason, false);
                    }
                }
                LogUtil.debug(TAG, "onVideoFocusRequest end");
            }

            @Override
        public void onVideoFocusModeChange(final int focusMode, final int reason) {
                LogUtil.info(TAG, "MD focus  has changed to be  " + focusMode);
            }
        };

    /**
     * Get instance of video manager.
     */
    public static synchronized AapVideoManager getInstance() {
        if (mAapVideoManager == null) {
            mAapVideoManager = new AapVideoManager();
        }
        return mAapVideoManager;
    }

    /**
     * register VideoData Listener.
     */
    public void registerVideoDataListener(VideoDataListener listener) {
        mVideoDataListener = listener;
    }

    /**
     * unregister VideoData Listener.
     */
    public void unregisterVideoDataListener() {
        mVideoDataListener = null;
    }

    /**
     * Init video manager.
     */
    public void initVideoManager(Context context, GalIntegration gal,
        ResourceManager rm) {
        LogUtil.info(TAG, "Init video manager.");
        mVideoPlayThread = new VideoPlayThread();
        mVideoPlayThread.init();
        mContext = context;
        mGal = gal;
        mResourceManager = rm;
        mCurrVideoFocus = VideoSink.VIDEO_FOCUS_NATIVE;
        initConfiguration();
        addSupportConfiguration();
        mIsVideoShowing = false;
        mIsMdRequest = false;
        mWidth = 0;
        mHeight = 0;
        initDumpFile();
    }

    /**
     * Init dump video file.
     */
    private void initDumpFile() {
        File audioFile = new File("/sdcard/dumpvideo");
        if (audioFile.exists()) {
            LogUtil.debug(TAG, "Enable dumping video sink data");
            mIsDumpVideo = true;
            File fileDir = new File("/sdcard/dumpAapVideo");
            if (!fileDir.exists()) {
                fileDir.mkdir();
            }
        }
    }

    /**
     * Prepare video.
     */
    public void prepareVideo(int width, int height) {
        LogUtil.info(TAG, "prepare Video is invoke!");
        if (mVideoPlayThread != null) {
            mVideoPlayThread.startVideo(width, height);
        }
    }

    /**
     * This method record if alexa display card status.
     */
    public void alexaDisplayCardStatusChangedTo(boolean displayCardStatus) {
        LogUtil.info(TAG, "mIsVideoShowing" + mIsVideoShowing
            + "isAlexaShow: " + displayCardStatus);
        if (mIsVideoShowing && displayCardStatus) {
            LogUtil.info(TAG, "Hide video NATIVE TRANSIENT");
            mCurrVideoFocus = VideoSink.VIDEO_FOCUS_NATIVE_TRANSIENT;
            mGal.mainDisplayVideoSink.setVideoFocus(
                VideoSink.VIDEO_FOCUS_NATIVE_TRANSIENT,
                -1 /* reason = not set */, !mIsMdRequest /* unsolicited */);
        } else {
            setVidoeFocus(true);
        }
    }

    /**
     * set video focus to md.
     */
    private void setVidoeFocus(boolean isShow) {
        LogUtil.info(TAG, "set Video focus isShow:" + isShow
            + " mCurrVideoFocus:" + mCurrVideoFocus);
        if (isShow) {
            if ((mVideoPlayer != null
                && (mCurrVideoFocus == VideoSink.VIDEO_FOCUS_NATIVE
                || mCurrVideoFocus == VideoSink.VIDEO_FOCUS_NATIVE_TRANSIENT))
                || mIsMdRequest) {
                LogUtil.info(TAG, "Show video PROJECTED");
                mCurrVideoFocus = VideoSink.VIDEO_FOCUS_PROJECTED;
                mGal.mainDisplayVideoSink.setVideoFocus(VideoSink.VIDEO_FOCUS_PROJECTED,
                        -1 /* reason = not set */, !mIsMdRequest /* unsolicited */);
            }
        } else {
            if ((mVideoPlayer != null
                && (mCurrVideoFocus == VideoSink.VIDEO_FOCUS_PROJECTED
                || mCurrVideoFocus == VideoSink.VIDEO_FOCUS_NATIVE_TRANSIENT))
                || mIsMdRequest) {
                LogUtil.info(TAG, "Hide video NATIVE");
                mCurrVideoFocus = VideoSink.VIDEO_FOCUS_NATIVE;
                mGal.mainDisplayVideoSink.setVideoFocus(VideoSink.VIDEO_FOCUS_NATIVE,
                        -1 /* reason = not set */, !mIsMdRequest /* unsolicited */);
            }
        }
        mIsMdRequest = false;
    }

    /**
     * Show video.
     */
    public void showVideo(Surface surface, int width, int height) {
        LogUtil.info(TAG, "show Video,do not release mCurrVideoFocus:" + mCurrVideoFocus
             + " mIsVideoShowing:" + mIsVideoShowing);
        synchronized (syncObject) {
            /*
            if (mIsVideoShowing) {
                LogUtil.warning(TAG, "showVideo: video player should be released at first start");
                setVidoeFocus(false);
                mIsVideoShowing = false;
                mIsShowInShowing = true;
                mWaitShowSurface = surface;
                mWaitShowHeight = height;
                mWaitShowWidth = width;
                releaseVideo();
                LogUtil.warning(TAG, "showVideo: video player should be released at first end");
                return;
            }
            */
            if (mIsVideoShowing) {
                /*
                if (mAlreadyShowSurface != null && surface != null
                    && !mAlreadyShowSurface.equals(surface)) {
                    LogUtil.info(TAG, "showVideo: Show :" + mAlreadyShowSurface
                        + " curr:" + surface);
                    mIsVideoShowing = false;
                    mIsShowInShowing = true;
                    mWaitShowHeight = height;
                    mWaitShowWidth = width;
                    mWaitShowSurface = surface;
                    mHeight = 0;
                    mWidth = 0;
                    setVidoeFocus(false);
                    releaseVideo();
                    LogUtil.warning(TAG, "showVideo: video player should be released at first end");
                    return;
                }
                */
                LogUtil.info(TAG, "showVideo: the video is already showing, skip it");
            }
            if (!mIsVideoShowing) {
                mAlreadyShowSurface = surface;
                createVideo(surface, width, height);
                mIsVideoShowing = true;
                StateManager.getInstance().setVideoShowing(true);
            }
        }
    }

    /**
     * Hide video.
     */
    public void hideVideo() {
        LogUtil.info(TAG, "Hide video mCurrVideoFocus:" + mCurrVideoFocus
            + " mIsVideoShowing:" + mIsVideoShowing);
        synchronized (syncObject) {
            // If we are projecting, take away video focus
            if (mIsVideoShowing) {
                mIsVideoShowing = false;
                setVidoeFocus(false);
                releaseVideo();
                StateManager.getInstance().setVideoShowing(false);
            }
        }
    }

    private void tryAcquireCodecRelease() {
        try {
            if (mCodecReleaseSemaphore.tryAcquire(
                REQUEST_WAIT_CODEC_TIME_MS, TimeUnit.MILLISECONDS)) {
                LogUtil.debug(TAG, "Codec released return");
            } else {
                LogUtil.debug(TAG, "Codec release tryAcquire timeout");
            }
            mIsNewSemaphore = false;
        } catch (InterruptedException exception) {
            LogUtil.error(TAG, "Codec release exception:" + exception.toString());
            Thread.currentThread().interrupt();
        }
        mHeight = 0;
        mWidth = 0;
    }

    /**
     * Check whether video is showing.
     */
    public boolean isVideoShowing() {
        LogUtil.info(TAG, "isVideoShowing: " + mIsVideoShowing);
        synchronized (syncObject) {
            return mIsVideoShowing;
        }
    }

    /**
     * Set the video focus of headunit.
     */
    public void setHuVideoFocus(boolean isNative) {
        LogUtil.info(TAG, "setHuVideoFocus: " + isNative);
        boolean isConnected = AapController.getInstance().isAapConnected();
        LogUtil.info(TAG, "setHuVideoFocus: isConnected? " + isConnected
            + "isVideoShowing? " + mIsVideoShowing);
        if (isConnected && mIsVideoShowing) {
            setVidoeFocus(!isNative);
        }
    }

    /**
     * if not receive video focus request.
     * set focus native.
     */
    /*
    private void setVideoFocusThread() {
        LogUtil.info(TAG, "setVideoFocusThread is inoke mCurrVideoFocus:"
            + mCurrVideoFocus);
        SystemClock.sleep(AapConfig.SLEEP_10);
        new Thread() {
            @Override
            public void run() {
                if (mCurrVideoFocus == VideoSink.VIDEO_FOCUS_NATIVE) {
                    LogUtil.info(TAG, "setVideoFocusThread setVideoFocus is NATIVE");
                    mGal.mainDisplayVideoSink.setVideoFocus(
                        VideoSink.VIDEO_FOCUS_NATIVE, -1, true);
                }

            }
        }.start();
    }
    */

    /**
     * Init video configuration.
     */
    private void initConfiguration() {
        String huConfiguration = SystemProperties.get(AapConfig.DEBUG_HU_CONFIGURATION, "MP_1024");
        LogUtil.info(TAG, "init configuration:" + huConfiguration);
        mHuConfiguration = huConfiguration;
        if (huConfiguration.equals("MP_1024")) {
            mResolutionWidth480P = AapConfig.MP_RESOLUTION_800;
            mResolutionHeight480P = AapConfig.MP_RESOLUTION_443;
            mResolutionWidth720P = AapConfig.MP_RESOLUTION_1024;
            mResolutionHeight720P = AapConfig.MP_RESOLUTION_567;
            mRealDpi480P = AapConfig.MP_REAL_DPI_480P;
            mRealDpi720P = AapConfig.MP_REAL_DPI_720P;
            mReportDpi480P = AapConfig.MP_REPORT_DPI_480P;
            mReportDpi720P = AapConfig.MP_REPORT_DPI_720P;
            mPixelAspect480P = AapConfig.MP_PIXEL_ASPECT_RATIO_480P;
            mPixelAspect720P = AapConfig.MP_PIXEL_ASPECT_RATIO_720P;
            mSurfaceWidth = AapConfig.MP_SURFACE_WIDTH;
            mSurfaceHeght480P = AapConfig.MP_SURFACE_HEIGHT_480P;
            mSurfaceHeght720P = AapConfig.MP_SURFACE_HEIGHT_720P;
        } else if (huConfiguration.equals("TORO_1280")) {
            mResolutionWidth480P = AapConfig.TORO_RESOLUTION_800;
            mResolutionHeight480P = AapConfig.TORO_RESOLUTION_430;
            mResolutionWidth720P = AapConfig.TORO_RESOLUTION_1280;
            mResolutionHeight720P = AapConfig.TORO_RESOLUTION_688;
            mRealDpi480P = AapConfig.TORO_REAL_DPI_480P;
            mRealDpi720P = AapConfig.TORO_REAL_DPI_720P;
            mReportDpi480P = AapConfig.TORO_REPORT_DPI_480P;
            mReportDpi720P = AapConfig.TORO_REPORT_DPI_720P;
            mPixelAspect480P = AapConfig.TORO_PIXEL_ASPECT_RATIO_480P;
            mPixelAspect720P = AapConfig.TORO_PIXEL_ASPECT_RATIO_720P;
            mSurfaceWidth = AapConfig.TORO_SURFACE_WIDTH;
            mSurfaceHeght480P = AapConfig.TORO_SURFACE_HEIGHT_480P;
            mSurfaceHeght720P = AapConfig.TORO_SURFACE_HEIGHT_720P;
        } else if (huConfiguration.equals("500BEV_1920")) {
            mResolutionWidth480P = AapConfig.BEV_RESOLUTION_800;
            mResolutionHeight480P = AapConfig.BEV_RESOLUTION_293;
            mResolutionWidth720P = AapConfig.BEV_RESOLUTION_1280;
            mResolutionHeight720P = AapConfig.BEV_RESOLUTION_468;
            mResolutionWidth1080P = AapConfig.BEV_RESOLUTION_1724;
            mResolutionHeight1080P = AapConfig.BEV_RESOLUTION_630;
            mRealDpi480P = AapConfig.BEV_REAL_DPI_480P;
            mRealDpi720P = AapConfig.BEV_REAL_DPI_720P;
            mRealDpi1080P  = AapConfig.BEV_REAL_DPI_1080P ;
            mReportDpi480P = AapConfig.BEV_REPORT_DPI_480P;
            mReportDpi720P = AapConfig.BEV_REPORT_DPI_720P;
            mReportDpi1080P  = AapConfig.BEV_REPORT_DPI_1080P ;
            mPixelAspect480P = AapConfig.BEV_PIXEL_ASPECT_RATIO_480P;
            mPixelAspect720P = AapConfig.BEV_PIXEL_ASPECT_RATIO_720P;
            mPixelAspect1080P = AapConfig.BEV_PIXEL_ASPECT_RATIO_1080P;
            mSurfaceWidth = AapConfig.BEV_SURFACE_WIDTH;
            mSurfaceHeght480P = AapConfig.BEV_SURFACE_HEIGHT_480P;
            mSurfaceHeght720P = AapConfig.BEV_SURFACE_HEIGHT_720P;
            mSurfaceHeght1080P = AapConfig.BEV_SURFACE_HEIGHT_1080P;
        } else if (huConfiguration.equals("TORO_1200")) {
            mResolutionWidth480P = AapConfig.TORO_1200P_RESOLUTION_800;
            mResolutionHeight480P = AapConfig.TORO_1200P_RESOLUTION_480;
            mResolutionWidth720P = AapConfig.TORO_1200P_RESOLUTION_1200;
            mResolutionHeight720P = AapConfig.TORO_1200P_RESOLUTION_720;
            mResolutionWidth1080P = AapConfig.TORO_1200P_RESOLUTION_789;
            mResolutionHeight1080P = AapConfig.TORO_1200P_RESOLUTION_1080;
            mRealDpi480P = AapConfig.TORO_1200P_REAL_DPI_480P;
            mRealDpi720P = AapConfig.TORO_1200P_REAL_DPI_720P;
            mRealDpi1080P = AapConfig.TORO_1200P_REAL_DPI_1080P;
            mReportDpi480P = AapConfig.TORO_1200P_REPORT_DPI_480P;
            mReportDpi720P = AapConfig.TORO_1200P_REPORT_DPI_720P;
            mReportDpi1080P = AapConfig.TORO_1200P_REPORT_DPI_1080P;
            mPixelAspect480P = AapConfig.TORO_1200P_PIXEL_ASPECT_RATIO_480P;
            mPixelAspect720P = AapConfig.TORO_1200P_PIXEL_ASPECT_RATIO_720P;
            mPixelAspect1080P = AapConfig.TORO_1200P_PIXEL_ASPECT_RATIO_1080P;
            mSurfaceWidth = AapConfig.TORO_1200P_SURFACE_WIDTH;
            mSurfaceHeght480P = AapConfig.TORO_1200P_SURFACE_HEIGHT_480P;
            mSurfaceHeght720P = AapConfig.TORO_1200P_SURFACE_HEIGHT_720P;
            mSurfaceHeght1080P = AapConfig.TORO_1200P_SURFACE_HEIGHT_1080P;
        } else if (huConfiguration.equals("MP_1920")) {
            mResolutionWidth480P = AapConfig.MP_1920P_RESOLUTION_800;
            mResolutionHeight480P = AapConfig.MP_1920P_RESOLUTION_373;
            mResolutionWidth720P = AapConfig.MP_1920P_RESOLUTION_1280;
            mResolutionHeight720P = AapConfig.MP_1920P_RESOLUTION_596;
            mResolutionWidth1080P = AapConfig.MP_1920P_RESOLUTION_1920;
            mResolutionHeight1080P = AapConfig.MP_1920P_RESOLUTION_894;
            mRealDpi480P = AapConfig.MP_1920P_REAL_DPI_480P;
            mRealDpi720P = AapConfig.MP_1920P_REAL_DPI_720P;
            mRealDpi1080P  = AapConfig.MP_1920P_REAL_DPI_1080P ;
            mReportDpi480P = AapConfig.MP_1920P_REPORT_DPI_480P;
            mReportDpi720P = AapConfig.MP_1920P_REPORT_DPI_720P;
            mReportDpi1080P  = AapConfig.MP_1920P_REPORT_DPI_1080P ;
            mPixelAspect480P = AapConfig.MP_1920P_PIXEL_ASPECT_RATIO_480P;
            mPixelAspect720P = AapConfig.MP_1920P_PIXEL_ASPECT_RATIO_720P;
            mPixelAspect1080P = AapConfig.MP_1920P_PIXEL_ASPECT_RATIO_1080P;
            mSurfaceWidth = AapConfig.MP_1920P_SURFACE_WIDTH;
            mSurfaceHeght480P = AapConfig.MP_1920P_SURFACE_HEIGHT_480P;
            mSurfaceHeght720P = AapConfig.MP_1920P_SURFACE_HEIGHT_720P;
            mSurfaceHeght1080P = AapConfig.MP_1920P_SURFACE_HEIGHT_1080P;
        }
    }

    /**
     * Add support configuration.
     */
    private void addSupportConfiguration() {
        LogUtil.info(TAG, "Add supported configuration start.");
        DisplayMetrics metrics = mContext.getResources().getDisplayMetrics();
        int realDpi = (int)(metrics.xdpi + metrics.ydpi) / 2;
        int fps = FPS_60;
        VideoConfiguration videoConfiguration;
        if (mHuConfiguration != null
            && (mHuConfiguration.equals("500BEV_1920")
            || mHuConfiguration.equals("MP_1920")
            || mHuConfiguration.equals("TORO_1200"))) {
            videoConfiguration = mGal.mainDisplayVideoSink.nearestVideoConfiguration(
                    mResolutionWidth1080P,
                    mResolutionHeight1080P,
                    mReportDpi1080P,
                    mRealDpi1080P, fps,
                    DECODER_ADDITIONAL_DEPTH,
                    mPixelAspect1080P);
            // add two more configs as the first one may not be supported.
            LogUtil.info(TAG, "Add supported display 1080P.");
            if (videoConfiguration != null) {
                mGal.mainDisplayVideoSink.addSupportedConfiguration(videoConfiguration);
            }
        }
        videoConfiguration = mGal.mainDisplayVideoSink.nearestVideoConfiguration(
                mResolutionWidth720P,
                mResolutionHeight720P,
                mReportDpi720P,
                mRealDpi720P, fps,
                DECODER_ADDITIONAL_DEPTH,
                mPixelAspect720P);
        LogUtil.info(TAG, "Add supported display 720P.");
        if (videoConfiguration != null) {
            mGal.mainDisplayVideoSink.addSupportedConfiguration(videoConfiguration);
        }
        videoConfiguration = mGal.mainDisplayVideoSink.nearestVideoConfiguration(
                mResolutionWidth480P,
                mResolutionHeight480P,
                mReportDpi480P,
                mRealDpi480P, fps,
                DECODER_ADDITIONAL_DEPTH,
                mPixelAspect480P);
        // add two more configs as the first one may not be supported.
        LogUtil.info(TAG, "Add supported display 480P.");
        if (videoConfiguration != null) {
            mGal.mainDisplayVideoSink.addSupportedConfiguration(videoConfiguration);
        }
        //mGal.mainDisplayVideoSink.setCodecType(MediaCodecType.MEDIA_CODEC_VIDEO_H264_BP);
        mGal.mainDisplay.setUpVideoSinkProperties();
    }

    /**
     * Create video renderer.
     */
    private void createVideo(Surface surface, int width, int height) {
        LogUtil.info(TAG, "create new video player width:" + width
            + " height:" + height);
        if (mVideoPlayThread != null) {
            mVideoPlayThread.createVideo(surface, width, height);
        }
        LogUtil.info(TAG, "createVideo end");
    }

    /**
     * Release projection renderer.
     */
    public void releaseVideo() {
        LogUtil.info(TAG, "releaseVideo is invoke mIsNewSemaphore:" + mIsNewSemaphore);
        mCurrVideoFocus = VideoSink.VIDEO_FOCUS_NATIVE;
        if (mVideoPlayThread != null) {
            LogUtil.info(TAG, "release the video player");
            mVideoPlayThread.stopVideo();
        }
        mIsVideoSetup = false;
        if (!mIsNewSemaphore) {
            mIsNewSemaphore = true;
            mCodecReleaseSemaphore = new Semaphore(0);
            tryAcquireCodecRelease();
        }
        LogUtil.info(TAG, "releaseVideo end");
    }

    /**
     * Release video handler and video.
     */
    public void releaseVideoAndHandler() {
        LogUtil.info(TAG, "releaseVideoHandler is invoke mIsNewSemaphore:" + mIsNewSemaphore);
        mCurrVideoFocus = VideoSink.VIDEO_FOCUS_NATIVE;
        mAlreadyShowSurface = null;
        synchronized (releaseObject) {
            if (mVideoPlayer != null) {
                LogUtil.info(TAG, "release video player:" + mIsVideoShowing
                    + "mIsNewSemaphore:" + mIsNewSemaphore);
                mVideoPlayer.release();
                mVideoPlayer = null;
                if (mIsVideoShowing && !mIsNewSemaphore) {
                    mIsNewSemaphore = true;
                    mCodecReleaseSemaphore = new Semaphore(0);
                    tryAcquireCodecRelease();
                }
            }
        }
        mIsVideoSetup = false;
        if (mVideoPlayThread != null) {
            LogUtil.info(TAG, "release video handler");
            mVideoPlayThread.release();
            mVideoPlayThread = null;
        }
        if (mIsDumpVideo) {
            closeVideoFile();
        }
    }

    /**
     * Get projection listener.
     */
    public VideoSink.ProjectionListener getProjectionListener() {
        return mProjectionListener;
    }

    /**
     * Get projection renderer listener.
     */
    public VideoPlayer.Listener getVideoPlayerListener() {
        return mVideoPlayerListener;
    }

    /**
     * Get projection renderer listener.
     */
    public VideoPlayer getVideoPlayer() {
        return mVideoPlayer;
    }

    /**
     * Check whether receive video data.
     */
    public boolean isVideoDataAvaiable() {
        return mIsVideoDataAvaiable;
    }

    /**
     * Set video data avaiable.
     */
    public void setVideoDataAvaiable(boolean avaiable) {
        mIsVideoDataAvaiable = avaiable;
    }

    /**
     * Check whether SetUp finish.
     */
    public boolean isVideoSetUp() {
        return mIsVideoSetup;
    }

    /**
     * set SetUp finish.
     */
    public void setVideoSetUp(boolean setup) {
        mIsVideoSetup = setup;
    }

    private class VideoPlayThread {
        private static final long INIT_WAIT_TIME_MS = 5000;
        private static final long STOP_WAIT_TIME_MS = 2000;
        private final Semaphore mInitSemaphore = new Semaphore(0);
        private final Semaphore mWaitStopSemaphore = new Semaphore(0);
        private Looper mLooper;
        private VideoHandler mVideoHandler;
        private int mPacketsReceivedSinceStart = 0;
        private volatile boolean mReleased = false;

        private final Thread mThread = new Thread() {
            @Override
            public void run() {
                Looper.prepare();
                mLooper = Looper.myLooper();
                mVideoHandler = new VideoHandler();
                mInitSemaphore.release();
                mWaitStopSemaphore.release();
                Looper.loop();
            }
        };

        public void init() {
            mThread.start();
            try {
                mInitSemaphore.tryAcquire(INIT_WAIT_TIME_MS, TimeUnit.MILLISECONDS);
            } catch (InterruptedException exception) {
                LogUtil.error(TAG, "init exception:" + exception.toString());
                Thread.currentThread().interrupt();
            }
        }

        public void release() {
            if (ENABLE_DEBUG_LOG) {
                LogUtil.info(TAG, "release  mReleased" + mReleased);
            }
            mReleased = true;
            if (mLooper != null) {
                mLooper.quit();
            }
        }

        public void startVideo(int width, int height) {
            if (ENABLE_DEBUG_LOG) {
                LogUtil.info(TAG, "startVideo  mReleased:" + mReleased);
            }
            if (mReleased) {
                return;
            }
            if (mVideoHandler != null) {
                mVideoHandler.sendMessage(
                        mVideoHandler.obtainMessage(VideoHandler.DO_START,
                        width, height));
            }
        }

        public void stopVideo() {
            if (ENABLE_DEBUG_LOG) {
                LogUtil.info(TAG, "stopVideo  mReleased: " + mReleased);
            }
            if (mReleased) {
                return;
            }
            if (mVideoHandler != null) {
                mVideoHandler.sendMessage(
                        mVideoHandler.obtainMessage(VideoHandler.DO_STOP));
            }
        }

        public void createVideo(Surface surface, int width, int height) {
            if (ENABLE_DEBUG_LOG) {
                LogUtil.info(TAG, "createVideo  mReleased: " + mReleased);
            }
            if (mReleased) {
                return;
            }
            if (mVideoHandler != null) {
                mVideoHandler.sendMessage(
                        mVideoHandler.obtainMessage(VideoHandler.DO_CREATE,
                        width, height,surface));
            }
        }

        public boolean checkVideoPlayer() {
            //CACDF-166910 Add this function only for modify SonarQube check.
            return ((mVideoPlayer != null) ? true : false);
        }

        public class VideoHandler extends Handler {
            private static final int DO_START = 1;
            private static final int DO_STOP = 2;
            private static final int DO_UPDATE = 3;
            private static final int DO_CREATE = 4;
            private boolean isStopEnd = false;
            private boolean isWaitStopTimeout = false;
            private boolean isStart = false;

            @Override
            public void handleMessage(Message msg) {
                Surface surface = (Surface)msg.obj;
                int width = msg.arg1;
                int height = msg.arg2;
                switch (msg.what) {
                    case DO_STOP: {
                        if (ENABLE_DEBUG_LOG) {
                            LogUtil.info(TAG, "DO_STOP  isStart: " + isStart
                                + " isWaitStopTimeout:" + isWaitStopTimeout
                                + " mIsShowInShowing:" + mIsShowInShowing);
                        }
                        isStart = false;
                        synchronized (releaseObject) {
                            if (mVideoPlayer != null) {
                                mVideoPlayer.release();
                                mVideoPlayer = null;
                            }
                        }
                        mWaitStopSemaphore.release();
                        if (mIsShowInShowing) {
                            LogUtil.info(TAG, "DO_STOP setVidoeFocus project to MD and show");
                            mIsShowInShowing = false;
                            createVideo(mWaitShowSurface, mWaitShowWidth, mWaitShowHeight);
                            setVidoeFocus(true);
                            mAlreadyShowSurface = mWaitShowSurface;
                            mIsVideoShowing = true;
                            StateManager.getInstance().setVideoShowing(true);
                            break;
                        }
                        if (isWaitStopTimeout) {
                            LogUtil.info(TAG, "DO_STOP end need start");
                            isWaitStopTimeout = false;
                            if (checkVideoPlayer()) {
                                isStart = true;
                                mVideoPlayer.prepareStart(width, height);
                                mVideoPlayer.start();
                            }
                        }
                        break;
                    }
                    case DO_START: {
                        if (ENABLE_DEBUG_LOG) {
                            LogUtil.info(TAG, "DO_START  isStart: " + isStart);
                        }
                        if (!isStart) {
                            try {
                                isStopEnd = mWaitStopSemaphore.tryAcquire(
                                    STOP_WAIT_TIME_MS, TimeUnit.MILLISECONDS);
                                if (ENABLE_DEBUG_LOG) {
                                    LogUtil.info(TAG, "DO_START WaitStopSemaphore"
                                        + " isStopEnd: " + isStopEnd
                                        + " mIsStart: " + isStart
                                        + " width:" + width
                                        + " height:" + height);
                                }
                                if (isStopEnd) {
                                    if (mVideoPlayer != null) {
                                        isStart = true;
                                        mVideoPlayer.prepareStart(width, height);
                                        mVideoPlayer.start();
                                    }
                                } else {
                                    LogUtil.info(TAG, "DO_START WaitStopSemaphore timeout"
                                        + " isWaitStopTimeout: " + isWaitStopTimeout);
                                    isWaitStopTimeout = true;
                                }
                            } catch (InterruptedException exception) {
                                LogUtil.error(TAG, "DO_START exception" + exception.toString());
                                Thread.currentThread().interrupt();
                            }
                        }
                        break;
                    }
                    case DO_CREATE:
                        mRenderHeight = height;
                        mRenderWidth = width;
                        synchronized (releaseObject) {
                            if (mVideoPlayer == null) {
                                LogUtil.info(TAG, "handler mVideoPlayer is null, create new player");
                                mWaitStopSemaphore.release();
                                mVideoPlayer = new VideoPlayer(surface, mRenderWidth, mRenderHeight,
                                    mVideoPlayerListener);
                            }
                        }
                        if (mWidth != 0 && mHeight != 0) {
                            LogUtil.info(TAG, "handler createVideo prepare video");
                            prepareVideo(mWidth, mHeight);
                        }
                        setVidoeFocus(true);
                        LogUtil.info(TAG, "handler create video end");
                        break;
                    default:
                        break;
                }
            }
        }
    }

    /**
     * Save video data file.
     */
    public void saveVideoData(byte[] data) {
        LogUtil.info(TAG, "Test: saveVideoData  start");
        try {
            if (mRandomFile == null) {
                mRandomFile = new RandomAccessFile(DUMP_VIDEO_PATH, "rw");
            }
            mRandomFile.write(data, 0, data.length);
        } catch (FileNotFoundException exception) {
            LogUtil.warning(TAG, "Test: Save video File FileNotFoundException:"
                    + exception.getMessage());
        } catch (IOException exception) {
            LogUtil.warning(TAG, "Test: Save video File IOException:" + exception.getMessage());
        } catch (Exception exception) {
            LogUtil.warning(TAG, "Test: Save video File Exception:" + exception.getMessage());
        }
    }

    /**
     * Close video data file.
     */
    public void closeVideoFile() {
        try {
            if (mRandomFile != null) {
                mRandomFile.close();
                LogUtil.info(TAG, "closeVideoFile mRandomFile");
                mRandomFile = null;
            }
        } catch (IOException exception) {
            LogUtil.warning(TAG, "closeVideoFile IOException:"
                + exception.getMessage());
            exception.printStackTrace();
        } catch (Exception exception) {
            LogUtil.warning(TAG, "closeVideoFile Exception:"
                + exception.getMessage());
            exception.printStackTrace();
        }
    }
}
