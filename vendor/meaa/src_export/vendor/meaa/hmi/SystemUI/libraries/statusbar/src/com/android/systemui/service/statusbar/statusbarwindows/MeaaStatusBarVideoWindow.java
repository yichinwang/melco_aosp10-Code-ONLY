/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.android.systemui.service.statusbar.statusbarwindows;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.res.AssetFileDescriptor;
import android.graphics.SurfaceTexture;
import android.media.MediaDataSource;
import android.media.MediaPlayer;
import android.os.AsyncTask;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Looper;
import androidx.annotation.IntDef;
import androidx.annotation.NonNull;
import android.view.Surface;
import android.view.TextureView;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;

import java.io.FileInputStream;
import java.io.IOException;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Created by artur.menchenko@globallogic.com on 3/4/19.
 */
public abstract class MeaaStatusBarVideoWindow implements MeaaStatusBarWindow {

    private static final int FAIL_SAFE_TERMINATION_TIME = 5000; //ms
    private static final int MEDIA_PLAYER_TIMEOUT_MS = 100;
    private static final int MEDIA_PLAYER_START_DELAY_MS = 100;
    private static final int MEDIA_PLAYER_PAUSE_MS = 1000;
    private static final String MEDIA_PLAYER_START_TOKEN = "media_player_start";

    protected Context mContext;
    protected TextureView mView;
    protected MediaPlayer mMediaPlayer;
    protected OnCompleteCallback mOnCompleteCallback;
    protected Handler mUiHandler = new Handler(Looper.getMainLooper());
    protected Handler mHandler;
    private HandlerThread mHT;
    protected boolean mShouldComplete = false;
    protected Runnable mFailSafeTaskComplete = () -> {
        GLog.w(getTag(), "Fail safe termination");
        complete();
    };

    private final AtomicInteger mVideoPlayerState = new AtomicInteger(State.NOT_READY);
    private PrepareVideoPlayerTask mPrepareVideoPlayerTask;
    private final Object mMediaPlayerLock = new Object();
    private int mTryCount;

    protected TextureView.SurfaceTextureListener mListener = new TextureView.SurfaceTextureListener() {
        SurfaceTexture mSurface = null;

        @Override
        public void onSurfaceTextureAvailable(SurfaceTexture surface, int width, int height) {
            GLog.d(getTag(), "onSurfaceTextureAvailable()");
            mSurface = surface;

            if (mVideoPlayerState.get() == State.READY) {
                startMediaPlayerDelayed();
            } else if (isMediaPlayerPreparing()) {
                mTryCount = 0;
                mHandler.postDelayed(this::tryStartMediaPlayer, MEDIA_PLAYER_START_TOKEN,
                        MEDIA_PLAYER_TIMEOUT_MS);
            } else {
                prepareVideoPlayerAsync(success -> startMediaPlayerDelayed());
            }
        }

        private boolean isMediaPlayerPreparing() {
            final PrepareVideoPlayerTask currentTask = mPrepareVideoPlayerTask;
            final int state = mVideoPlayerState.get();

            GLog.d(getTag(), "isMediaPlayerPreparing() + currentTask: " + currentTask +
                    " player state: " + state);
            return currentTask != null && currentTask.getStatus() != AsyncTask.Status.FINISHED;
        }

        private void tryStartMediaPlayer() {
            mTryCount++;
            if (mTryCount * MEDIA_PLAYER_TIMEOUT_MS > FAIL_SAFE_TERMINATION_TIME) {
                GLog.d(getTag(), "startMediaPlayerPostponed(): Player in preparing state " +
                        "longer than " + mTryCount * MEDIA_PLAYER_TIMEOUT_MS + "ms");
                return;
            }
            GLog.d(getTag(), "startMediaPlayerPostponed(): Count " + mTryCount +
                    "mIsVideoPlayerReady=" + (mVideoPlayerState.get() == State.READY));
            if (mVideoPlayerState.get() == State.READY) {
                startMediaPlayerDelayed();
            } else {
                mHandler.postDelayed(this::tryStartMediaPlayer, MEDIA_PLAYER_START_TOKEN,
                        MEDIA_PLAYER_TIMEOUT_MS);
            }
        }

        private void startMediaPlayerDelayed() {
            //This required to make sure mSurface is stale since it could be changed sometimes
            //right after becoming available
            if (!mShouldComplete) {
                GLog.d(getTag(), "startMediaPlayerDelayed() mShouldComplete == false. Skip.");
                mHandler.removeCallbacks(mFailSafeTaskComplete);
                return;
            }
            mUiHandler.postDelayed(this::startMediaPlayer, MEDIA_PLAYER_START_TOKEN,
                    MEDIA_PLAYER_START_DELAY_MS);
        }

        private void startMediaPlayer() {
            GLog.d(getTag(), "startMediaPlayer: " + mVideoPlayerState.get() + " Surface " + mSurface);
            if (mSurface == null) {
                return;
            }
            synchronized (mMediaPlayerLock) {
                mMediaPlayer.setSurface(new Surface(mSurface));
                mMediaPlayer.setOnCompletionListener(mp -> {
                    mHandler.removeCallbacks(mFailSafeTaskComplete);
                    complete();
                });
                GLog.d(getTag(), "Start the media player.");
                mView.setVisibility(View.INVISIBLE);
                mMediaPlayer.start();
                mMediaPlayer.pause();
                mUiHandler.postDelayed(() -> {
                    mView.setVisibility(View.VISIBLE);
                    //delay fail-safe
                    mHandler.removeCallbacks(mFailSafeTaskComplete);
                    mHandler.postDelayed(mFailSafeTaskComplete, FAIL_SAFE_TERMINATION_TIME);
                    synchronized (mMediaPlayerLock) {
                        if (mMediaPlayer != null) {
                            GLog.d(getTag(), "Start the media player. Post");
                            mMediaPlayer.start();
                        } else {
                            GLog.d(getTag(), "Couldn't start mMediaPlayer, it is null");
                        }
                    }
                }, MEDIA_PLAYER_START_TOKEN, MEDIA_PLAYER_PAUSE_MS);
            }
        }

        @Override
        public void onSurfaceTextureSizeChanged(SurfaceTexture surface, int width, int height) {
            GLog.i(getTag(), "onSurfaceTextureSizeChanged() " + width + " " + height);
            mSurface = surface;
        }

        @Override
        public boolean onSurfaceTextureDestroyed(SurfaceTexture surface) {
            GLog.i(getTag(), "onSurfaceTextureDestroyed " + surface.toString());
            mSurface = null;
            return false;
        }

        @Override
        public void onSurfaceTextureUpdated(SurfaceTexture surface) {
            GLog.i(getTag(), "onSurfaceTextureUpdated " + surface.toString());
            mSurface  = surface;
        }
    };

    private MediaPlayer.OnErrorListener mMediaPlayerErrorListener = (mediaPlayer, what, extra) -> {
        GLog.w(getTag(), "Animation error what=" + what + " extra=" + extra);
        if (what == MediaPlayer.MEDIA_ERROR_SERVER_DIED) {
            handleMediaErrorServerDied();
            return true;
        }
        return false;
    };

    private void handleMediaErrorServerDied() {
        release();
        invalidateAssets();
    }

    /**
     * Initializing contextual themes from a configuration file
     *
     * @param context {@link Context}
     */
    public void init(@NonNull Context context) {
        mContext = context;
        mHT = new HandlerThread("HT");
        mHT.start();
        mHandler = new Handler(mHT.getLooper());
        mView = new TextureView(mContext);
        mView.setSurfaceTextureListener(mListener);
        prepareVideoPlayerAsync(success -> GLog.d(getTag(), "init: MediaPlayer is prepared. " +
                "Success " + success));
    }

    public void invalidateAssets() {
        GLog.d(getTag(), "invalidateAssets()");
        if (isPlaying()) {
            GLog.d(getTag(), "Playback is in progress, asset invalidation would be delayed");
            mHandler.postDelayed(() -> prepareVideoPlayerAsync(success -> GLog.d(getTag(),
                    "invalidateAssets: MediaPlayer is prepared. Success " + success)),
                    FAIL_SAFE_TERMINATION_TIME);
        } else {
            mVideoPlayerState.set(State.NOT_READY);
            prepareVideoPlayerAsync(success -> GLog.d(getTag(),
                    "invalidateAssets: MediaPlayer is prepared. Success " + success));
        }
    }

    public void prepareSync() {
        GLog.d(getTag(), "prepareSync()" + mVideoPlayerState.get());
        if (mVideoPlayerState.get() == State.DATA_PREPARED) {
            GLog.d(getTag(), "prepareSync() async prepare in progress, waiting for complete");
            boolean isReady = ensurePlayerReady();
            if (isReady) {
                GLog.d(getTag(), "ensurePlayerReady() succeed");
            } else {
                GLog.d(getTag(), "ensurePlayerReady() failed");
            }
            return;
        }

        if (mVideoPlayerState.get() == State.NOT_READY) {
            final byte[] rawBytes = prepareVideoAssetsSync();
            mVideoPlayerState.set(State.DATA_PREPARED);
            initMediaPlayerSync(rawBytes, null);
        } else {
            GLog.d(getTag(), "Called prepareSync() while mMediaPlayer != null");
        }
    }

    public void release() {
        GLog.d(getTag(), "release() " + mVideoPlayerState.get());
        if (mVideoPlayerState.get() == State.READY) {
            synchronized (mMediaPlayerLock) {
                try {
                    if (mMediaPlayer != null) {
                        mMediaPlayer.release();
                    }
                } catch (Exception e) {
                    GLog.d(getTag(), "mMediaPlayer.release() failed");
                }
                mMediaPlayer = null;
                mVideoPlayerState.set(State.NOT_READY);
            }
        } else {
            GLog.d(getTag(), "Called release() while mMediaPlayer == null.");
        }
    }

    public void prepareVideoPlayerAsync(OnVideoPlayerPreparedCallback c) {
        mHandler.post(() -> {
            GLog.w(getTag(), "prepareVideoAssetsAsync()");
            if (mPrepareVideoPlayerTask != null) {
                GLog.w(getTag(), "prepareVideoAssetsAsync() cancel previous task");
                mPrepareVideoPlayerTask.cancel(false);
            }
            mPrepareVideoPlayerTask = new PrepareVideoPlayerTask();
            mPrepareVideoPlayerTask.executeOnExecutor(AsyncTask.THREAD_POOL_EXECUTOR, c);
        });
    }

    protected byte[] prepareVideoAssetsSync() {
        GLog.w(getTag(), "prepareVideoAssetsSync()");
        byte[] result = null;
        try {
            result = getVideoBytesFromAssetDescriptor(getVideoFileAssetFileDescriptor());
            GLog.d(getTag(), "prepareVideoAssetsSync() complete");
        } catch (IOException e) {
            GLog.d(getTag(), "prepareVideoAssetsSync() failed " + e.getLocalizedMessage());
        }
        return result;
    }

    @Override
    public void onStart(ViewGroup newParent, OnCompleteCallback c) {
        GLog.d(getTag(), "onStart()");
        mOnCompleteCallback = c;
        mShouldComplete = true;

        if (mView != null) {
            mView.setVisibility(View.VISIBLE);
            if (newParent.indexOfChild(mView) == -1) {
                ViewParent currentParent = mView.getParent();
                if (currentParent != null) {
                    ((ViewGroup) currentParent).removeView(mView);
                }
                newParent.addView(mView);
            }
        }
    }

    @Override
    public void onTerminate() {
        GLog.d(getTag(), "onTerminate()");
        //interrupted by any other animation
        mShouldComplete = false;
        mHandler.removeCallbacksAndMessages(MEDIA_PLAYER_START_TOKEN);
        mUiHandler.removeCallbacksAndMessages(MEDIA_PLAYER_START_TOKEN);
        if (mVideoPlayerState.get() == State.READY) {
            synchronized (mMediaPlayerLock) {
                try {
                    if (isPlaying()) {
                        mMediaPlayer.pause();
                        mMediaPlayer.seekTo(0);
                    }
                } catch (Exception e) {
                    GLog.d(getTag(), "Error " + e.getLocalizedMessage());
                }
                mHandler.removeCallbacks(mFailSafeTaskComplete);
            }
        }
    }

    private boolean isPlaying() {
        return mVideoPlayerState.get() == State.READY
                && mMediaPlayer != null && mMediaPlayer.isPlaying();
    }

    protected abstract String getTag();

    protected abstract AssetFileDescriptor getVideoFileAssetFileDescriptor();

    protected void complete() {
        GLog.d(getTag(), "complete()");
        if (mShouldComplete) {
            mHandler.removeCallbacks(mFailSafeTaskComplete);
            mShouldComplete = false;
            if (mOnCompleteCallback != null) {
                mOnCompleteCallback.complete();
            }
        }
    }

    protected void initMediaPlayerSync(byte[] rawBytes, OnVideoPlayerPreparedCallback onVideoPlayerPreparedCallback) {
        GLog.d(getTag(), "initMediaPlayerSync: mVideoPlayerState:" + mVideoPlayerState.get());
        if (rawBytes == null) {
            GLog.d(getTag(), "initMediaPlayerSync: rawBytes == null");
            if (onVideoPlayerPreparedCallback != null) {
                onVideoPlayerPreparedCallback.onPrepared(false);
            }
            mVideoPlayerState.set(State.NOT_READY);
        }

        if (mVideoPlayerState.get() == State.DATA_PREPARED) {
            mVideoPlayerState.set(State.INIT_MEDIA);
            GLog.d(getTag(), "Prepare the media player sync");
            MediaPlayer media = new MediaPlayer();
            media.reset();
            media.setOnPreparedListener(mediaPlayer -> {
                setMediaPlayer(mediaPlayer, onVideoPlayerPreparedCallback);
                mediaPlayer.setOnPreparedListener(null);
            });
            try {
                media.setDataSource(getDataSource(rawBytes));
                media.setOnErrorListener(mMediaPlayerErrorListener);
                media.prepare();
                GLog.d(getTag(), "The media player preparation started.");
            } catch (Exception e) {
                GLog.d(getTag(), "Failed to prepare MediaPlayer - retrying");
                mVideoPlayerState.set(State.NOT_READY);
                initMediaPlayerSync(rawBytes, onVideoPlayerPreparedCallback);
            }
        }
    }

    private void setMediaPlayer(MediaPlayer mediaPlayer,
                                OnVideoPlayerPreparedCallback onVideoPlayerPreparedCallback) {
        GLog.d(getTag(), "setMediaPlayer: " + mVideoPlayerState.get());
        if (mVideoPlayerState.get() == State.INIT_MEDIA) {
            synchronized (mMediaPlayerLock) {
                if (mMediaPlayer != null) {
                    mMediaPlayer.release();
                }
                mMediaPlayer = mediaPlayer;
                mVideoPlayerState.set(State.READY);
                if (onVideoPlayerPreparedCallback != null) {
                    onVideoPlayerPreparedCallback.onPrepared(true);
                }
            }
        }
    }

    protected boolean ensurePlayerReady() {
        final int TIMEOUT = 100;

        if (mVideoPlayerState.get() != State.READY) {
            GLog.d(getTag(), "Video Player is initializing");
            int tryCount = 50;
            while (tryCount > 0) {
                tryCount--;
                try {
                    TimeUnit.MILLISECONDS.sleep(TIMEOUT);
                } catch (InterruptedException e) {
                    GLog.d(getTag(), "Interrupt", e);
                    Thread.currentThread().interrupt();
                }
                GLog.d(getTag(), "Count " + tryCount +
                        "mIsVideoPlayerReady=" + (mVideoPlayerState.get() == State.READY));
                if (mVideoPlayerState.get() == State.READY) {
                    break;
                }
            }
            if (mVideoPlayerState.get() != State.READY) {
                GLog.d(getTag(), "Player in preparing state longer than" +
                        " " + tryCount * TIMEOUT + "ms");
                return false;
            }
        }
        return true;
    }

    private MediaDataSource getDataSource(byte[] rawData) {
        return new MediaDataSource() {
            @Override
            public int readAt(long position, byte[] buffer, int offset, int size) {
                if (rawData == null) {
                    GLog.d(getTag(), "mVideoFileBytes == null");
                    return 0;
                }
                int length = rawData.length;
                if (position >= length) {
                    return -1;// -1 indicates EOF
                }
                if (position + size > length) {
                    size -= (position + size) - length;
                }
                System.arraycopy(rawData, (int) position, buffer, offset, size);
                return size;
            }

            @Override
            public long getSize() {
                return rawData == null ? 0 : rawData.length;
            }

            @Override
            public void close() {
            }
        };
    }

    private byte[] getVideoBytesFromAssetDescriptor(AssetFileDescriptor assetFileDescriptor)
            throws IOException {
        if (assetFileDescriptor == null) {
            GLog.w(getTag(), "assetFileDescriptor == null)");
            return null;
        }
        byte[] b;
        try (FileInputStream fileInputStream = assetFileDescriptor.createInputStream()) {

            b = new byte[fileInputStream.available()];
            int bytesRead = fileInputStream.read(b);
            if (bytesRead == 0) {
                throw new IOException("Zero bytes read");
            }
        }
        return b;
    }

    @SuppressLint("StaticFieldLeak")
    private class PrepareVideoPlayerTask extends AsyncTask
            <OnVideoPlayerPreparedCallback, Void, Void> {

        @Override
        protected Void doInBackground(OnVideoPlayerPreparedCallback... callbacks) {
            final String taskName = "Task# " + hashCode();
            byte[] rawBytes = null;
            OnVideoPlayerPreparedCallback onVideoPlayerPreparedCallback = callbacks[0];

            int previousState = State.NOT_READY;
            try {
                // pre-check
                if (!isCancelled()) {
                    GLog.d(getTag(), taskName + ": prepareVideoAssetsAsync() start loading data");
                    rawBytes = getVideoBytesFromAssetDescriptor(
                            getVideoFileAssetFileDescriptor());
                    previousState = mVideoPlayerState.getAndSet(State.DATA_PREPARED);
                } else {
                    GLog.d(getTag(), taskName + ": prepareVideoAssetsAsync() loading " +
                            "has been canceled");
                }
                GLog.d(getTag(), taskName + ": prepareVideoAssetsAsync() complete");
            } catch (Exception e) {
                GLog.d(getTag(), taskName + ": prepareVideoAssetsAsync() failed "
                        + e.getLocalizedMessage());
            }
            // Post check.
            // The task has been canceled by another one, the data is not actual
            if (isCancelled()) {
                GLog.d(getTag(), taskName + ": prepareVideoAssetsAsync() data was loaded, " +
                        "but is not actual");
            } else {
                final int previousStateFinal = previousState;
                initMediaPlayerSync(rawBytes, success -> {
                    if (!success) {
                        mVideoPlayerState.set(previousStateFinal);
                    }
                    if (onVideoPlayerPreparedCallback != null) {
                        onVideoPlayerPreparedCallback.onPrepared(success);
                    }
                });
            }
            return null;
        }

        @Override
        public String toString() {
            return super.toString() + " [status = " + getStatus() + " cancelled = " + isCancelled() + "]";
        }
    }

    /**
     * MediaPLayer states
     */
    @IntDef({State.NOT_READY, State.DATA_PREPARED, State.INIT_MEDIA, State.READY})
    @Retention(RetentionPolicy.SOURCE)
    private @interface State {
        int NOT_READY = 1;
        int DATA_PREPARED = 2;
        int INIT_MEDIA = 3;
        int READY = 4;
    }

    public interface OnVideoPlayerPreparedCallback {
        void onPrepared(boolean success);
    }
}
