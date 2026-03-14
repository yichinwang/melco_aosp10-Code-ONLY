/////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
/////////////////////////////////////////////////////////////////
/// @file    VideoPlayer.java
/// @brief    VideoPlayer.
/// @details  Video player.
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

import android.graphics.Rect;
import android.media.MediaCodec;
import android.media.MediaCodec.CodecException;
import android.media.MediaCodec.CryptoException;
import android.media.MediaCodec.BufferInfo;
import android.media.MediaFormat;
import android.os.Trace;
import android.os.SystemProperties;
import android.view.MotionEvent;
import android.view.Surface;
import android.view.SurfaceHolder;
import android.view.SurfaceView;
import android.view.ViewGroup;
import android.widget.TextView;

import com.google.android.projection.common.BufferPool;
import com.google.android.projection.protocol.VideoFrame;

import java.nio.ByteBuffer;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.Semaphore;
import java.util.concurrent.CountDownLatch;
import java.math.BigDecimal;
import java.math.RoundingMode;

import com.mitsubishielectric.ahu.appservice.smartprojection.common.LogUtil;
import com.mitsubishielectric.ahu.appservice.smartprojection.aap.common.AapConfig;

/**
 * Takes encoded H.264 video and renders it to a SurfaceView.
 */
public final class VideoPlayer {
    /**
     * Listener to be told about the state of the surface to which the
     * projection is being rendered.
     */
    public interface Listener {
        void onFrameRendered(int sessionId);

        void onMediaCodecReleased();

        void onMediaCodecError();
    }

    private static final String TAG = VideoPlayer.class.getSimpleName();
    private static final boolean ENABLE_DEBUG_LOG = false;
    private static final boolean DBG_TRACE = false;
    private static final int RENDERER_STATE_NOT_STARTED = 1;
    private static final int RENDERER_STATE_RUNNING = 2;
    private static final int RENDERER_STATE_STOPPED = 3;
    private static final int MEDIA_CODEC_RELEASE_TIMEOUT_MS = 1000;
    private static final int DECIMAL_LENGTH = 14;
    private static final RoundingMode DECIMAL_MODE = RoundingMode.DOWN;

    private ByteBuffer[] mInputBuffers;

    private MediaCodec mCodec;
    private DecodeInputThread mInputThread;
    private DecodeOutputThread mOutputThread;

    private final Listener mListener;

    private int mVideoSize480P = AapConfig.VIDEO_SIZE_480P;
    private int mVideoSize720P = AapConfig.VIDEO_SIZE_720P;
    private int mVideoMarginX480P = 0;
    private int mVideoMarginY480P = 0;
    private int mVideoMarginX720P = 0;
    private int mVideoMarginY720P = 0;
    private int mVideoMarginX1080P = 0;
    private int mVideoMarginY1080P = 0;
    private int mResolutionHeight480P = 0;
    private int mResolutionWidth480P = 0;
    private int mResolutionHeight720P = 0;
    private int mResolutionWidth720P = 0;
    private int mResolutionHeight1080P = 0;
    private int mResolutionWidth1080P = 0;
    private int mRealHeight480P = 0;
    private int mRealWidth480P = 0;
    private int mRealHeight720P = 0;
    private int mRealWidth720P = 0;
    private int mRealHeight1080P = 0;
    private int mRealWidth1080P = 0;

    // The media codec is started iff all of these are true.
    private volatile int mState = RENDERER_STATE_NOT_STARTED;
    private Surface mSurface;
    private final Rect mSurfaceFrame = new Rect();
    private Rect mVideoSize = new Rect();
    private float mTouchXScale = 1.0f;
    private float mTouchYScale = 1.0f;
    private int mMarginX = 0;
    private int mMarginY = 0;
    private int mResolutionHeight = 0;
    private int mResolutionWidth = 0;
    private int mRealHeight = 0;
    private int mRealWidth = 0;

    // Make sure we don't drop any packets, even when the codec hasn't been
    // started yet.
    // This is because the first few packets contain important configuration
    // information.
    private final LinkedBlockingQueue<VideoFrame> mPendingInputBuffers =
            new LinkedBlockingQueue<VideoFrame>();

    /**
     *  buffer to store frames which were queued for decoding.
     */
    private final LinkedBlockingQueue<VideoFrame> mQueuedInputBuffers =
            new LinkedBlockingQueue<VideoFrame>();

    /**
     * The renderer may behave in a broken fashion if the SurfaceView is already
     * initialised (ie. SurfaceHolder.Callback.surfaceChanged has already been
     * called).
     *
     * @param surface The view to which to render output. Not null.
     * @param width The surface wide to display.
     * @param height The surface height to display.
     * @param listener The listener to be told when the surface is created and
     *            destroyed.
     * @param emulatedScreen Parameters required to resize video according to
     *            emulated hardware.
     */
    public VideoPlayer(Surface surface, int width, int height, Listener listener) {
        this.mListener = listener;
        if (surface != null) {
            /*
             * This is ugly, but, we must do it this way. Connecting via WiFi direct, the
             * ProjectionRenderer is created sometime after the MainActivity is created.
             * In that case, the surfaceChanged callback is never invoked [the callback is
             * added long after the callback would have been invoked].
             */
            initVideoSolution();
            updateSurface(surface, width, height);
        }
    }

    private void initVideoSolution() {
        String huConfiguration = SystemProperties.get(AapConfig.DEBUG_HU_CONFIGURATION, "MP_1024");
        LogUtil.info(TAG, "init video solution:" + huConfiguration);
        if (huConfiguration.equals("MP_1024")) {
            mVideoMarginX480P = AapConfig.MP_VIDEO_MARGIN_X_480P;
            mVideoMarginY480P = AapConfig.MP_VIDEO_MARGIN_Y_480P;
            mVideoMarginX720P = AapConfig.MP_VIDEO_MARGIN_X_720P;
            mVideoMarginY720P = AapConfig.MP_VIDEO_MARGIN_Y_720P;
            mResolutionWidth480P = AapConfig.MP_VIDEO_RESOLUTION_WIDTH_480P;
            mResolutionHeight480P = AapConfig.MP_VIDEO_RESOLUTION_HIGHT_480P;
            mResolutionWidth720P = AapConfig.MP_VIDEO_RESOLUTION_WIDTH_720P;
            mResolutionHeight720P = AapConfig.MP_VIDEO_RESOLUTION_HIGHT_720P;
            mRealHeight480P = AapConfig.MP_VIDEO_REAL_HIGHT_480P;
            mRealWidth480P = AapConfig.MP_VIDEO_REAL_WIDTH_480P;
            mRealHeight720P = AapConfig.MP_VIDEO_REAL_HIGHT_720P;
            mRealWidth720P = AapConfig.MP_VIDEO_REAL_WIDTH_720P;
        } else if (huConfiguration.equals("TORO_1280")) {
            mVideoMarginX480P = AapConfig.TORO_VIDEO_MARGIN_X_480P;
            mVideoMarginY480P = AapConfig.TORO_VIDEO_MARGIN_Y_480P;
            mVideoMarginX720P = AapConfig.TORO_VIDEO_MARGIN_X_720P;
            mVideoMarginY720P = AapConfig.TORO_VIDEO_MARGIN_Y_720P;
            mResolutionWidth480P = AapConfig.TORO_VIDEO_RESOLUTION_WIDTH_480P;
            mResolutionHeight480P = AapConfig.TORO_VIDEO_RESOLUTION_HIGHT_480P;
            mResolutionWidth720P = AapConfig.TORO_VIDEO_RESOLUTION_WIDTH_720P;
            mResolutionHeight720P = AapConfig.TORO_VIDEO_RESOLUTION_HIGHT_720P;
            mRealHeight480P = AapConfig.TORO_VIDEO_REAL_HIGHT_480P;
            mRealWidth480P = AapConfig.TORO_VIDEO_REAL_WIDTH_480P;
            mRealHeight720P = AapConfig.TORO_VIDEO_REAL_HIGHT_720P;
            mRealWidth720P = AapConfig.TORO_VIDEO_REAL_WIDTH_720P;
        } else if (huConfiguration.equals("500BEV_1920")) {
            mVideoMarginX480P = AapConfig.BEV_VIDEO_MARGIN_X_480P;
            mVideoMarginY480P = AapConfig.BEV_VIDEO_MARGIN_Y_480P;
            mVideoMarginX720P = AapConfig.BEV_VIDEO_MARGIN_X_720P;
            mVideoMarginY720P = AapConfig.BEV_VIDEO_MARGIN_Y_720P;
            mVideoMarginX1080P = AapConfig.BEV_VIDEO_MARGIN_X_1080P;
            mVideoMarginY1080P = AapConfig.BEV_VIDEO_MARGIN_Y_1080P;
            mResolutionWidth480P = AapConfig.BEV_VIDEO_RESOLUTION_WIDTH_480P;
            mResolutionHeight480P = AapConfig.BEV_VIDEO_RESOLUTION_HIGHT_480P;
            mResolutionWidth720P = AapConfig.BEV_VIDEO_RESOLUTION_WIDTH_720P;
            mResolutionHeight720P = AapConfig.BEV_VIDEO_RESOLUTION_HIGHT_720P;
            mResolutionWidth1080P = AapConfig.BEV_VIDEO_RESOLUTION_WIDTH_1080P;
            mResolutionHeight1080P = AapConfig.BEV_VIDEO_RESOLUTION_HIGHT_1080P;
            mRealHeight480P = AapConfig.BEV_VIDEO_REAL_HIGHT_480P;
            mRealWidth480P = AapConfig.BEV_VIDEO_REAL_WIDTH_480P;
            mRealHeight720P = AapConfig.BEV_VIDEO_REAL_HIGHT_720P;
            mRealWidth720P = AapConfig.BEV_VIDEO_REAL_WIDTH_720P;
            mRealHeight1080P = AapConfig.BEV_VIDEO_REAL_HIGHT_1080P;
            mRealWidth1080P = AapConfig.BEV_VIDEO_REAL_WIDTH_1080P;
        } else if (huConfiguration.equals("TORO_1200")) {
            mVideoMarginX480P = AapConfig.TORO_1200P_VIDEO_MARGIN_X_480P;
            mVideoMarginY480P = AapConfig.TORO_1200P_VIDEO_MARGIN_Y_480P;
            mVideoMarginX720P = AapConfig.TORO_1200P_VIDEO_MARGIN_X_720P;
            mVideoMarginY720P = AapConfig.TORO_1200P_VIDEO_MARGIN_Y_720P;
            mVideoMarginX1080P = AapConfig.TORO_1200P_VIDEO_MARGIN_X_1080P;
            mVideoMarginY1080P = AapConfig.TORO_1200P_VIDEO_MARGIN_Y_1080P;
            mResolutionWidth480P = AapConfig.TORO_1200P_VIDEO_RESOLUTION_WIDTH_480P;
            mResolutionHeight480P = AapConfig.TORO_1200P_VIDEO_RESOLUTION_HIGHT_480P;
            mResolutionWidth720P = AapConfig.TORO_1200P_VIDEO_RESOLUTION_WIDTH_720P;
            mResolutionHeight720P = AapConfig.TORO_1200P_VIDEO_RESOLUTION_HIGHT_720P;
            mResolutionWidth1080P = AapConfig.TORO_1200P_VIDEO_RESOLUTION_WIDTH_1080P;
            mResolutionHeight1080P = AapConfig.TORO_1200P_VIDEO_RESOLUTION_HIGHT_1080P;
            mRealHeight480P = AapConfig.TORO_1200P_VIDEO_REAL_HIGHT_480P;
            mRealWidth480P = AapConfig.TORO_1200P_VIDEO_REAL_WIDTH_480P;
            mRealHeight720P = AapConfig.TORO_1200P_VIDEO_REAL_HIGHT_720P;
            mRealWidth720P = AapConfig.TORO_1200P_VIDEO_REAL_WIDTH_720P;
            mRealHeight1080P = AapConfig.TORO_1200P_VIDEO_REAL_HIGHT_1080P;
            mRealWidth1080P = AapConfig.TORO_1200P_VIDEO_REAL_WIDTH_1080P;
        } else if (huConfiguration.equals("MP_1920")) {
            mVideoMarginX480P = AapConfig.MP_1920P_VIDEO_MARGIN_X_480P;
            mVideoMarginY480P = AapConfig.MP_1920P_VIDEO_MARGIN_Y_480P;
            mVideoMarginX720P = AapConfig.MP_1920P_VIDEO_MARGIN_X_720P;
            mVideoMarginY720P = AapConfig.MP_1920P_VIDEO_MARGIN_Y_720P;
            mVideoMarginX1080P = AapConfig.MP_1920P_VIDEO_MARGIN_X_1080P;
            mVideoMarginY1080P = AapConfig.MP_1920P_VIDEO_MARGIN_Y_1080P;
            mResolutionWidth480P = AapConfig.MP_1920P_VIDEO_RESOLUTION_WIDTH_480P;
            mResolutionHeight480P = AapConfig.MP_1920P_VIDEO_RESOLUTION_HIGHT_480P;
            mResolutionWidth720P = AapConfig.MP_1920P_VIDEO_RESOLUTION_WIDTH_720P;
            mResolutionHeight720P = AapConfig.MP_1920P_VIDEO_RESOLUTION_HIGHT_720P;
            mResolutionWidth1080P = AapConfig.MP_1920P_VIDEO_RESOLUTION_WIDTH_1080P;
            mResolutionHeight1080P = AapConfig.MP_1920P_VIDEO_RESOLUTION_HIGHT_1080P;
            mRealHeight480P = AapConfig.MP_1920P_VIDEO_REAL_HIGHT_480P;
            mRealWidth480P = AapConfig.MP_1920P_VIDEO_REAL_WIDTH_480P;
            mRealHeight720P = AapConfig.MP_1920P_VIDEO_REAL_HIGHT_720P;
            mRealWidth720P = AapConfig.MP_1920P_VIDEO_REAL_WIDTH_720P;
            mRealHeight1080P = AapConfig.MP_1920P_VIDEO_REAL_HIGHT_1080P;
            mRealWidth1080P = AapConfig.MP_1920P_VIDEO_REAL_WIDTH_1080P;
        }
    }

    /**
     * Must be called when you are no longer using the renderer. Normally, you
     * will create a ProjectionRenderer in Activity.onCreate(Bundle) and call
     * release() in Activity.onDestroy().
     */
    public synchronized void release() {
        if (mSurface != null) {
            LogUtil.debug(TAG, "release set mSurface is null and release.");
            mSurface.release();
            mSurface = null;
        }
        mState = RENDERER_STATE_STOPPED;
        mPendingInputBuffers.clear();
        mQueuedInputBuffers.clear();
        updateCodec();
    }

    /**
     * Tells renderer that encoding should start soon.
     * Actual starting should be done in start as it will be called in main thread context.
     */
    public synchronized void prepareStart(int width, int height) {
        LogUtil.info(TAG, "prepareStart is invoke");
        mState = RENDERER_STATE_RUNNING;
        mVideoSize = new Rect(0, 0, width, height);
    }

    /**
     * Tells the renderer that we want it running. This doesn't necessarily
     * actually begin rendering; it might need to wait for the surface to be
     * ready. If the renderer is already started, this method has no effect.
     */
    public synchronized void start() {
        if (mSurfaceFrame.width() > 0 && mSurfaceFrame.height() > 0) {
            updateCodec();
        }
    }

    /**
     * @return True iff the renderer is currently started (ie. we are in a
     *         start()/stop() pair).
     */
    public boolean isStarted() {
        return mState == RENDERER_STATE_RUNNING;
    }

    /**
     * @return The frame that will be rendered. Callers must NOT modify the returned structure.
     */
    public Rect getRenderFrame() {
        return mSurfaceFrame;
    }

    /**
     * The renderer must be started to call this method.
     *
     * @param frame A frame containing an input buffer for the decoder. Not null.
     */
    public synchronized void decodeBuffer(VideoFrame frame) {
        if (frame == null) {
            LogUtil.debug(TAG, "Received frame is null.");
            return;
        }
        if (mState == RENDERER_STATE_NOT_STARTED) {
            LogUtil.debug(TAG, "Received frame , add data to buffer.");
            // return;
        }
        if (mState == RENDERER_STATE_STOPPED) {
            LogUtil.info(TAG, "Received frame when shutting down, ignoring.");
            return;
        }

        // LogUtil.debug(TAG, "decodeBuffer start frame.sessionId:" + frame.sessionId);
        ackFrame(frame);
        mPendingInputBuffers.add(frame);
        if (ENABLE_DEBUG_LOG) {
            LogUtil.info(TAG, "pending frames " + mPendingInputBuffers.size());
        }
        // LogUtil.debug(TAG, "decodeBuffer end frame.sessionId:" + frame.sessionId);
    }

    /**
     * Handle the codec config when changed.
     */
    public synchronized void handleCodecConfig(byte[] data) {
        if (mState == RENDERER_STATE_NOT_STARTED) {
            LogUtil.debug(TAG, "Received codec config, add data to buffer.");
            // return;
        }
        if (mState == RENDERER_STATE_STOPPED) {
            LogUtil.info(TAG, "Received codec config while shutting down. Ignoring.");
            return;
        }
        ByteBuffer buffer = ByteBuffer.allocate(data.length);
        buffer.put(data);
        VideoFrame frame = new VideoFrame(0, 0, buffer);
        ackFrame(frame);
        mPendingInputBuffers.add(frame);
    }

    private boolean codecShouldBeRunning() {
        if (ENABLE_DEBUG_LOG) {
            LogUtil.info(TAG, "codecShouldBeRunning mState " + mState
                + " mSurface :" + mSurface);
        }
        return mState == RENDERER_STATE_RUNNING && mSurface != null;
    }

    /**
     * Updates the surface used to draw the projection. This may be called multiple times
     * if.
     */
    public synchronized void updateSurface(Surface surface, int width, int height) {
        if (surface != null
            && width > 0 && height > 0) {
            mSurface = surface;
            mSurfaceFrame.set(0, 0, width, height);
            if (width > 0 && height > 0) {
                updateCodec();
            }
        }
    }

    private void caulateTouchScale() {
        LogUtil.debug(TAG, "caulateTouchScale is invoke ");
        if (mVideoSize.bottom <= mVideoSize480P) {
            mMarginX = mVideoMarginX480P;
            mMarginY = mVideoMarginY480P;
            mResolutionWidth = mResolutionWidth480P;
            mResolutionHeight = mResolutionHeight480P;
            mRealWidth = mRealWidth480P;
            mRealHeight = mRealHeight480P;
        } else if (mVideoSize.bottom <= mVideoSize720P) {
            mMarginX = mVideoMarginX720P;
            mMarginY = mVideoMarginY720P;
            mResolutionWidth = mResolutionWidth720P;
            mResolutionHeight = mResolutionHeight720P;
            mRealWidth = mRealWidth720P;
            mRealHeight = mRealHeight720P;
        } else {
            mMarginX = mVideoMarginX1080P;
            mMarginY = mVideoMarginY1080P;
            mResolutionWidth = mResolutionWidth1080P;
            mResolutionHeight = mResolutionHeight1080P;
            mRealWidth = mRealWidth1080P;
            mRealHeight = mRealHeight1080P;
        }
        int tmpAbsMarginX = Math.abs(mRealWidth - mMarginX);
        int tmpAbsMarginY = Math.abs(mRealHeight - mMarginY);
        mTouchXScale = BigDecimal.valueOf(mResolutionWidth).divide(
            BigDecimal.valueOf(tmpAbsMarginX), DECIMAL_LENGTH, DECIMAL_MODE).floatValue();
        mTouchYScale = BigDecimal.valueOf(mResolutionHeight).divide(
            BigDecimal.valueOf(tmpAbsMarginY), DECIMAL_LENGTH, DECIMAL_MODE).floatValue();
        LogUtil.debug(TAG, "updateSurfaceSize xScale: " + mTouchXScale
            + ", yScale: " + mTouchYScale);
    }

    /**
     * Update Surface size and scaling values.
     */
    public void updateSurfaceSize(int width, int height) {
        LogUtil.debug(TAG, "updateSurfaceSize width: " + width + " height: " + height
            + " video size: " + mVideoSize);
        mSurfaceFrame.set(0, 0, width, height);
        if (mVideoSize != null && mVideoSize.right > 0 && mVideoSize.bottom > 0
            && mSurfaceFrame.right > 0 && mSurfaceFrame.bottom > 0) {
            caulateTouchScale();
        }
    }

    /**
     * Starts or stops the media codec as appropriate.
     */
    private synchronized void updateCodec() {
        if (mVideoSize != null && mSurfaceFrame != null
            && mVideoSize.right > 0 && mSurfaceFrame.right > 0
            && mVideoSize.bottom > 0 && mSurfaceFrame.bottom > 0) {
            caulateTouchScale();
            LogUtil.debug(TAG, "start mResolutionWidth " + mResolutionWidth
                + " mResolutionHeight: " + mResolutionHeight + ", mRealWidth: " + mRealWidth
                + " mRealHeight: " + mRealHeight);
            LogUtil.debug(TAG, "start updateCodec " + mCodec
                + " xScale: " + mTouchXScale + ", yScale: " + mTouchYScale
                + " mMarginX: " + mMarginX + " mMarginY: " + mMarginY);
        } else if (mCodec == null) {
            LogUtil.debug(TAG, "No enough info to config MediaCodec, skip it");
            return;
        }
        if (mCodec == null) {
            if (codecShouldBeRunning()) {
                LogUtil.info(TAG, "mCodec is create. ");
                try {
                    mCodec = MediaCodec.createDecoderByType("video/avc");
                } catch (Exception exception) {
                    LogUtil.info(TAG, "Create decode failed. " + exception);
                }
                if (mCodec == null) {
                    LogUtil.info(TAG, "Create decode failed ,so do noting. ");
                    return;
                }
                MediaFormat format = MediaFormat.createVideoFormat("video/avc",
                        mVideoSize.width(), mVideoSize.height());
                format.setInteger("vendor.qti-ext-dec-picture-order.enable", 1);
                format.setInteger(MediaFormat.KEY_PUSH_BLANK_BUFFERS_ON_STOP, 1);
                try {
                    mCodec.configure(format, mSurface, null, 0);
                    mCodec.setVideoScalingMode(
                            MediaCodec.VIDEO_SCALING_MODE_SCALE_TO_FIT_WITH_CROPPING);
                    mCodec.start();

                    mInputBuffers = mCodec.getInputBuffers();

                    mOutputThread = new DecodeOutputThread();
                    mOutputThread.start();

                    mInputThread = new DecodeInputThread();
                    mInputThread.start();
                } catch (CodecException codecEx) {
                    LogUtil.error(TAG, "CodecException codecEx: "
                        + codecEx.toString());
                    mCodec.release();
                    mCodec = null;
                } catch (IllegalStateException illegalEx) {
                    LogUtil.error(TAG, "IllegalStateException illegalEx: "
                        + illegalEx.toString());
                    mCodec.release();
                    mCodec = null;
                } catch (IllegalArgumentException illegalArgEx) {
                    LogUtil.error(TAG, "IllegalArgumentException illegalArgEx: "
                        + illegalArgEx.toString());
                    mCodec.release();
                    mCodec = null;
                } catch (CryptoException cryptoEx) {
                    LogUtil.error(TAG, "CryptoException cryptoEx: "
                        + cryptoEx.toString());
                    mCodec.release();
                    mCodec = null;
                }
            }
        } else {
            if (!codecShouldBeRunning()) {
                mInputThread.shutdown();
                mInputThread = null;

                mOutputThread.shutdown();
                mOutputThread = null;

                mInputBuffers = null;
                releaseMediaCodec();
            }
        }
        LogUtil.debug(TAG, "end updateCodec " + mCodec);
    }

    private void releaseMediaCodec() {
        final CountDownLatch releaseDone = new CountDownLatch(1);
        Runnable runMediaCodecRelease = new Runnable() {
            @Override
            public void run() {
                try {
                    LogUtil.info(TAG, "mCodec is flushed. ");
                    mCodec.flush();
                    LogUtil.info(TAG, "mCodec is Stop. ");
                    mCodec.stop();
                    mCodec.release();
                    LogUtil.info(TAG, "mCodec is release end");
                } catch (Exception exception) {
                    LogUtil.info(TAG, "Stop codec failed. " + exception);
                }
                releaseDone.countDown();
            }
        };
        new Thread(runMediaCodecRelease).start();

        try {
            boolean result = releaseDone.await(MEDIA_CODEC_RELEASE_TIMEOUT_MS, TimeUnit.MILLISECONDS);
            LogUtil.info(TAG, "mCodec releaseDone result:" + result);
            if (!result) {
                LogUtil.info(TAG, "mCodec is release timeout");
            }
            mCodec = null;
            if (mListener != null) {
                mListener.onMediaCodecReleased();
            }
        } catch (InterruptedException interruptEx) {
            LogUtil.info(TAG, "releaseDone.await interruptEx:" + interruptEx.toString());
            Thread.currentThread().interrupt();
        }
    }

    private void ackFrame(VideoFrame frame) {
        // VideoFrame frame = mQueuedInputBuffers.poll();
        if (frame != null) {
            // LogUtil.debug(TAG, "ackFrame frame.sessionId:" + frame.sessionId);
            mListener.onFrameRendered(frame.sessionId);
        }
    }

    private static final int DEQUEUE_BUFFER_WAIT_TIME_US = 100000;
    private static final int DEQUEUE_BUFFER_FAIL_MAX_RETRY = 10;
    private static final int NUMBER_1000 = 1000;
    private static final int NUMBER_100 = 100;

    private final class DecodeInputThread extends Thread {
        private boolean mShutdownThread;

        public DecodeInputThread() {
            super("ProjectionRenderer.DecodeInputThread");
        }

        @Override
        public void run() {
            VideoFrame frame = null;
            boolean codecConfigPassed = false;
            LogUtil.debug(TAG, "InputThread start run");
            while (true) {
                synchronized (this) {
                    if (mShutdownThread) {
                        LogUtil.debug(TAG, "InputThread 1 end run");
                        return;
                    }
                }
                if (frame == null) {
                    try {
                        frame = mPendingInputBuffers.poll(NUMBER_100, TimeUnit.MILLISECONDS);
                    } catch (InterruptedException exception) {
                        synchronized (this) {
                            if (mShutdownThread) {
                                LogUtil.debug(TAG, "InputThread 2 end run");
                                return;
                            }
                        }
                        LogUtil.info(TAG, "Get frame failed.");
                        Thread.currentThread().interrupt();
                    }
                    if (frame == null) {
                        continue;
                    }
                }

                ByteBuffer buffer = frame.data;
                int writeOffset = buffer.arrayOffset();
                int totalToWrite = buffer.limit();
                byte[] bufferArray = buffer.array();
                long presentationTimeUs = System.nanoTime() / NUMBER_1000;
                while (totalToWrite > 0) {
                    int dequeFails = 0;
                    boolean dequeFailed = false;
                    int inputBufferIndex;
                    if (DBG_TRACE) {
                        Trace.beginSection("dequeueInputBuffer");
                    }
                    while (true) {
                        try {
                            inputBufferIndex =
                                mCodec.dequeueInputBuffer(DEQUEUE_BUFFER_WAIT_TIME_US);
                        } catch (IllegalStateException exception) {
                            exception.printStackTrace();
                            inputBufferIndex = -1;
                        }
                        if (inputBufferIndex == -1) {
                            dequeFails++;
                            if (dequeFails > DEQUEUE_BUFFER_FAIL_MAX_RETRY) {
                                LogUtil.info(TAG, "dequeueInputBuffer failed, lost a frame.");
                                if (mListener != null) {
                                    mListener.onMediaCodecError();
                                }
                                dequeFailed = true;
                                // ackFrame();
                                break;
                            }
                        } else {
                            break;
                        }
                    }
                    if (DBG_TRACE) {
                        Trace.endSection();
                    }
                    if (dequeFailed) {
                        LogUtil.debug(TAG, "InputThread 3 end run");
                        return;
                    }
                    synchronized (this) {
                        if (mShutdownThread) {
                            LogUtil.debug(TAG, "InputThread 4 end run");
                            return;
                        }
                    }
                    ByteBuffer inputBuffer = mInputBuffers[inputBufferIndex];
                    int toWrite = Math.min(inputBuffer.capacity(), totalToWrite);
                    inputBuffer.rewind();
                    inputBuffer.put(bufferArray, writeOffset, toWrite);

                    if (DBG_TRACE) {
                        Trace.beginSection("queueInputBuffer");
                    }
                    try {
                        mCodec.queueInputBuffer(inputBufferIndex, 0, inputBuffer.position(),
                                presentationTimeUs,
                                codecConfigPassed ? 0 : MediaCodec.BUFFER_FLAG_CODEC_CONFIG);
                    } catch (IllegalStateException exception) {
                        LogUtil.info(TAG, "video input exception " + exception.toString());
                        exception.printStackTrace();
                        continue;
                    }
                    if (DBG_TRACE) {
                        Trace.endSection();
                    }
                    if (!codecConfigPassed) {
                        // codec config does not generate output frame
                        // ackFrame();
                        codecConfigPassed = true;
                    }
                    totalToWrite -= toWrite;
                    writeOffset += toWrite;
                }
                if (totalToWrite == 0) { // can reach here after dequesInputBuffer fail
                    if (ENABLE_DEBUG_LOG) {
                        LogUtil.info(TAG, "queued input buffer pending "
                                + mQueuedInputBuffers.size() + " timestamp " + presentationTimeUs);
                    }
                    // mQueuedInputBuffers.add(frame);
                }
                BufferPool.returnBuffer(frame.data);
                frame.data = null;
                frame = null;
            }
        }

        public void shutdown() {
            LogUtil.debug(TAG, "Start shutdown DecodeInputThread");
            synchronized (this) {
                mShutdownThread = true;
            }

            try {
                join();
            } catch (InterruptedException exception) {
                LogUtil.info(TAG, "Blocks the current Thread failed.");
                Thread.currentThread().interrupt();
            }
            LogUtil.debug(TAG, "End shutdown DecodeInputThread");
        }
    }

    private final class DecodeOutputThread extends Thread {
        private boolean mShutdownThread;

        public DecodeOutputThread() {
            super("ProjectionRenderer.DecodeOutputThread");
        }

        @Override
        public void run() {
            BufferInfo info = new BufferInfo();
            LogUtil.debug(TAG, "OutputThread start run");
            while (true) {
                synchronized (this) {
                    if (mShutdownThread) {
                        LogUtil.debug(TAG, "OutputThread end run");
                        return;
                    }
                }
                int outputBufferIndex = -1;
                try {
                    outputBufferIndex = mCodec.dequeueOutputBuffer(info, NUMBER_1000);
                } catch (IllegalStateException exception) {
                    LogUtil.info(TAG, "video output exception " + exception.toString());
                    exception.printStackTrace();
                    continue;
                }
                if (outputBufferIndex == MediaCodec.INFO_OUTPUT_BUFFERS_CHANGED) {
                    // LogUtil.debug(TAG, "OutputThread Codec buffer change continue");
                    continue;
                } else if (outputBufferIndex < 0) {
                    // LogUtil.debug(TAG, "OutputThread Codec buffer index < 0 continue");
                    continue;
                } else {
                    // ackFrame();
                    if (ENABLE_DEBUG_LOG) {
                        LogUtil.info(TAG, String.format("Frame decoded timestamp: %d",
                                info.presentationTimeUs));
                    }
                    mCodec.releaseOutputBuffer(outputBufferIndex, true);
                }
            }
        }

        public void shutdown() {
            LogUtil.debug(TAG, "Start shutdown DecodeOutputThread");
            synchronized (this) {
                mShutdownThread = true;
            }

            try {
                join();
            } catch (InterruptedException exception) {
                LogUtil.info(TAG, "Blocks the current Thread.");
                Thread.currentThread().interrupt();
            }
            LogUtil.debug(TAG, "End shutdown DecodeOutputThread");
        }
    }

    /**
     * Transforms event coordinates to 'video'-relative.
     */
    @SuppressWarnings("unused")
    public MotionEvent transformMotion(MotionEvent event) {
        int pointerCount = event.getPointerCount();
        MotionEvent.PointerProperties[] pp = new MotionEvent.PointerProperties[pointerCount];
        MotionEvent.PointerCoords[] pc = new MotionEvent.PointerCoords[pointerCount];

        for (int i = 0; i < pointerCount; ++i) {
            pp[i] = new MotionEvent.PointerProperties();
            event.getPointerProperties(i, pp[i]);
            pc[i] = new MotionEvent.PointerCoords();
            event.getPointerCoords(i, pc[i]);
            //pc[i].x *= mTouchXScale;
            pc[i].x = (pc[i].x - (mMarginX / 2)) * mTouchXScale;
            // pc[i].y *= mTouchYScale;
            // pc[i].y = pc[i].y * mTouchYScale - (mMargin / 2);
            pc[i].y = (pc[i].y - (mMarginY / 2)) * mTouchYScale;
            pc[i].x = Math.min(mVideoSize.right, Math.max(pc[i].x, 0.0f));
            pc[i].y = Math.min(mVideoSize.bottom, Math.max(pc[i].y, 0.0f));
            if (ENABLE_DEBUG_LOG && (i == 0)) {
                LogUtil.info(TAG, "send touch " + pc[i].x + "," + pc[i].y + "scale "
                    + mTouchXScale + "," + mTouchYScale);
            }
        }
        return MotionEvent.obtain(
                event.getDownTime(),
                event.getEventTime(),
                event.getAction(),
                pointerCount, pp, pc,
                event.getMetaState(),
                event.getButtonState(),
                event.getXPrecision(),
                event.getYPrecision(),
                event.getDeviceId(),
                event.getEdgeFlags(),
                event.getSource(),
                event.getFlags());
    }
}
