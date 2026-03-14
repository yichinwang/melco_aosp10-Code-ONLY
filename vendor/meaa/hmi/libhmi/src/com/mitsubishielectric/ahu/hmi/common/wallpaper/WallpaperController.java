package com.mitsubishielectric.ahu.hmi.common.wallpaper;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Handler;
import android.os.Looper;
import android.os.Process;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.StringDef;
import android.text.TextUtils;
import android.util.Log;
import android.util.Size;

import com.mitsubishielectric.ahu.hmi.common.utils.Utils;

import java.io.File;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.ref.WeakReference;
import java.util.HashMap;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.Future;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

/**
 * Created by Oleksandr Strelchuk on 23.11.17.
 * <p>
 * Wallpaper controller manages and stores wallpapers in
 * the system for cluster, passenger and head unit displays.
 */
public final class WallpaperController {
    private static final String TAG = WallpaperController.class.getSimpleName();
    private static final String PREFS_FILE = "wallpaper_prefs";

    private static final int CPU_COUNT = Runtime.getRuntime().availableProcessors();
    private static final int CORE_POOL_SIZE = Math.min(2, CPU_COUNT);
    private static final int MAXIMUM_POOL_SIZE = CORE_POOL_SIZE * 2;
    private static final int KEEP_ALIVE_SECONDS = 3;

    public static final String EXTRA_WALLPAPER_PATH = "wallpaper_path";
    public static final String EXTRA_DISPLAY = "wallpaper_display";
    public static final String ACTION_CHANGE_WALLPAPER = "meaa.intent.action.CHANGE_WALLPAPER";

    private static WallpaperController sInstance;

    private final Context mContext;
    private final Handler mHandler;
    private final Object mLock = new Object();
    private final ThreadPoolExecutor mWallpaperThreadPool;
    private final HashMap<String, Future> mTaskFuture;

    private WallpaperMonitor mWallpaperMonitor;
    private WallpaperChangeListener mWallpaperChangeListener;

    public static WallpaperController getInstance(@NonNull Context context) {
        WallpaperController localInstance = sInstance;
        if (localInstance == null) {
            synchronized (WallpaperController.class) {
                localInstance = sInstance;
                if (localInstance == null) {
                    sInstance = localInstance = new WallpaperController(context);
                }
            }
        }
        return localInstance;
    }

    private WallpaperController(Context context) {
        if (context == null) {
            throw new NullPointerException("Context should be not null");
        }

        mContext = context.getApplicationContext();


        mWallpaperThreadPool = new ThreadPoolExecutor(CORE_POOL_SIZE, MAXIMUM_POOL_SIZE,
                KEEP_ALIVE_SECONDS, TimeUnit.SECONDS, new ArrayBlockingQueue<Runnable>(3),
                new BackgroundThreadFactory());

        mHandler = new Handler(Looper.getMainLooper());
        mTaskFuture = new HashMap<>();

        mWallpaperMonitor = new WallpaperMonitor();
        mContext.registerReceiver(mWallpaperMonitor, new IntentFilter(ACTION_CHANGE_WALLPAPER));
    }

    public interface WallpaperCallback {
        void onWallpaperRetrieved(@Display String display, @Nullable Bitmap bitmap);
    }

    public interface WallpaperChangeListener {
        void onWallpaperChanged(@Display String display);
    }

    @StringDef({Display.HU, Display.CLUSTER, Display.PASSENGER})
    @Retention(RetentionPolicy.SOURCE)
    public @interface Display {
        String HU = "HU";
        String CLUSTER = "CLUSTER";
        String PASSENGER = "PASSENGER";
    }

    public void setWallpaperChangeListener(WallpaperChangeListener wallpaperChangeListener) {
        mWallpaperChangeListener = wallpaperChangeListener;
    }

    /**
     * Call it when you stop working with WallpaperManager
     */
    public void onDetach() {
        if (mWallpaperMonitor != null) {
            mContext.unregisterReceiver(mWallpaperMonitor);
            mWallpaperMonitor = null;
            mWallpaperChangeListener = null;
            mWallpaperThreadPool.shutdown();
        }
    }

    /**
     * Retrieves wallpaper bitmap from display if exists. Method works asynchronous.
     *
     * @param display  desired display to retrieve from. Accepted values : {@link Display#HU},
     *                 {@link Display#PASSENGER} and {@link Display#CLUSTER}.
     * @param size     desired size of Bitmap.
     * @param callback invokes when the bitmap is loaded.
     */
    public void asyncGetWallpaper(@Display final String display, @Nullable Size size, final WallpaperCallback callback) {
        final long start = System.currentTimeMillis();
        final String wallPaperPath = getPathToWallpaper(display);
        final boolean isValid = isWallpaperValid(wallPaperPath);

        if (isValid) {
            asyncLoadWallpaper(display, wallPaperPath, size, callback);
        } else {
            if (wallPaperPath != null) {
                clearWallpaperPath(display);
                mHandler.post(new Runnable() {
                    @Override
                    public void run() {
                        callback.onWallpaperRetrieved(display, null);
                    }
                });

            }
        }
        final long end = System.currentTimeMillis();
        Log.d(TAG, "asyncGetWallpaper TIME " + (end - start));
    }

    private final class WallpaperMonitor extends BroadcastReceiver {

        @Override
        public void onReceive(Context context, Intent intent) {
            final long start = System.currentTimeMillis();
            final String display = intent.getStringExtra(EXTRA_DISPLAY);
            final String wallpaperPath = intent.getStringExtra(EXTRA_WALLPAPER_PATH);

            if (isDisplayValid(display) && isWallpaperValid(wallpaperPath)) {
                savePathToWallpaper(display, wallpaperPath);
                notifyWallpaperChanged(display);
            }

            final long end = System.currentTimeMillis();
            Log.d(TAG, "WallpaperMonitor RECEIVE TIME " + (end - start));
        }
    }

    private void notifyWallpaperChanged(@Display String display) {
        if (mWallpaperChangeListener != null) {
            mWallpaperChangeListener.onWallpaperChanged(display);
        }
    }

    private boolean isWallpaperValid(String wallpaperPath) {
        if (TextUtils.isEmpty(wallpaperPath)) {
            return false;
        }

        final File wallpaper = new File(wallpaperPath);
        final boolean isFileValid = wallpaper.exists() && wallpaper.isFile();

        if (isFileValid) {
            final BitmapFactory.Options bmOptions = new BitmapFactory.Options();
            bmOptions.inJustDecodeBounds = true;
            BitmapFactory.decodeFile(wallpaper.getAbsolutePath(), bmOptions);
            final String mimeType = bmOptions.outMimeType;

            return mimeType != null && mimeType.startsWith("image");
        }

        return false;
    }

    private boolean isDisplayValid(String display) {
        if (TextUtils.isEmpty(display)) {
            return false;
        }

        switch (display) {
            case Display.CLUSTER:
            case Display.PASSENGER:
            case Display.HU:
                return true;
            default:
                return false;
        }
    }

    private String getPathToWallpaper(@Display String display) {
        final SharedPreferences sharedPreferences = mContext.getSharedPreferences(
                PREFS_FILE, Context.MODE_PRIVATE);
        return sharedPreferences.getString(display, null);
    }

    private void savePathToWallpaper(@Display String display, String wallpaperPath) {
        final SharedPreferences sharedPreferences = mContext.getSharedPreferences(
                PREFS_FILE, Context.MODE_PRIVATE);
        sharedPreferences.edit().putString(display, wallpaperPath).apply();
    }

    private void clearWallpaperPath(@Display String display) {
        final SharedPreferences sharedPreferences = mContext.getSharedPreferences(
                PREFS_FILE, Context.MODE_PRIVATE);
        sharedPreferences.edit().remove(display).apply();
    }

    private void asyncLoadWallpaper(@Display String display, String pathToFile, Size size, WallpaperCallback callback) {
        synchronized (mLock) {
            Future future = mTaskFuture.get(display);
            if (future != null) {
                mTaskFuture.remove(display);
                future.cancel(true);
            }

            final WallpaperData wallpaperData = new WallpaperData();
            wallpaperData.pathToFile = pathToFile;
            wallpaperData.size = size;
            wallpaperData.weakWallpaperCallback = new WeakReference<>(callback);
            wallpaperData.display = display;

            future = mWallpaperThreadPool.submit(new LoadWallpaperRunnable(wallpaperData));
            mTaskFuture.put(display, future);
        }
    }

    private final class LoadWallpaperRunnable implements Runnable {
        private WallpaperData mWallpaperData;

        LoadWallpaperRunnable(WallpaperData wallpaperData) {
            mWallpaperData = wallpaperData;
        }

        @Override
        public void run() {
            if (!Thread.currentThread().isInterrupted()) {
                final long start = System.currentTimeMillis();
                mWallpaperData.bitmap = loadWallpaperInternal(
                        mWallpaperData.pathToFile, mWallpaperData.size);
                final long end = System.currentTimeMillis();
                Log.d(TAG, "LoadWallpaperTask TIME " + (end - start));
            }

            synchronized (mLock) {
                mTaskFuture.remove(mWallpaperData.display);
            }

            if (!Thread.currentThread().isInterrupted()) {
                final WallpaperCallback callback = mWallpaperData.weakWallpaperCallback.get();
                if (callback != null) {
                    WallpaperController.this.mHandler.post(new Runnable() {
                        @Override
                        public void run() {
                            callback.onWallpaperRetrieved(mWallpaperData.display, mWallpaperData.bitmap);
                        }
                    });
                }
            }
        }
    }

    private static final class BackgroundThreadFactory implements ThreadFactory {
        private static int mId;

        @Override
        public Thread newThread(@NonNull Runnable runnable) {
            final Thread thread = new Thread(runnable);
            mId++;
            thread.setName("Wallpaper worker #" + mId);
            thread.setPriority(Process.THREAD_PRIORITY_BACKGROUND);
            return thread;
        }
    }

    private class WallpaperData {
        private WeakReference<WallpaperCallback> weakWallpaperCallback;
        private String pathToFile;
        private String display;
        private Bitmap bitmap;
        private Size size;
    }

    private static Bitmap loadWallpaperInternal(String pathToFile, Size reqSize) {
        final File wallpaper = new File(pathToFile);
        final BitmapFactory.Options bmOptions = new BitmapFactory.Options();

        if (reqSize != null) {
            bmOptions.inJustDecodeBounds = true;
            BitmapFactory.decodeFile(wallpaper.getAbsolutePath(), bmOptions);
            bmOptions.inSampleSize = Utils.calculateInSampleSize(bmOptions, reqSize.getWidth(), reqSize.getHeight());
            bmOptions.inJustDecodeBounds = false;
        }

        return BitmapFactory.decodeFile(wallpaper.getAbsolutePath(), bmOptions);
    }
}
