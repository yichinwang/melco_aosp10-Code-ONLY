/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.app.appdrawerservice.data.shortcuts;

import android.annotation.SuppressLint;
import android.content.Context;
import android.os.SystemClock;

import com.mitsubishielectric.ahu.app.appdrawerservice.ShortcutUpdateHandler;
import com.mitsubishielectric.ahu.app.appdrawerservice.utils.OperationsQueue;
import com.mitsubishielectric.ahu.hmi.common.utils.GLog;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

/*
 * Created by Viacheslav Simenenko (viacheslav.simenenko@globallogic.com)
 */

public class ShortcutRepository {
    private static final String TAG = ShortcutRepository.class.getSimpleName();
    private static final long CACHED_SHORTCUTS_TIMEOUT = TimeUnit.SECONDS.toMillis(1);
    private ShortcutDataManager mShortcutDataManager;
    private OperationsQueue mOperationsQueue;
    private final Map<Integer, String> mCachedShortcuts = Collections.synchronizedMap(new HashMap<>());
    private long mLastShortcutRequestTime = -1;

    private ShortcutRepository() {
    }

    public static ShortcutRepository getInstance() {
        return InstanceHolder.sInstance;
    }

    public void init(Context context) {
        mOperationsQueue = OperationsQueue.getInstance();
        mShortcutDataManager = ShortcutDataManager.getInstance();
        mShortcutDataManager.init(context);
    }

    public CompletableFuture<Map<Integer, String>> getSavedShortcutData() {
        return CompletableFuture.supplyAsync(() -> {
            synchronized (mCachedShortcuts) {
                if (SystemClock.elapsedRealtime() - mLastShortcutRequestTime < CACHED_SHORTCUTS_TIMEOUT) {
                    GLog.i(TAG, "getSavedShortcutData() return cached shortcuts");
                    return mCachedShortcuts;
                }
                return getSavedShortcutInternal();
            }
        });
    }

    public CompletableFuture<Void> saveShortcutData(int shortcutId, String appName) {
        GLog.i(TAG, "saveShortcutData(); shortcutId = " + shortcutId +
                ", appUniqueName = " + appName);

        return CompletableFuture.runAsync(() -> {
            synchronized (mCachedShortcuts) {
                final Map<Integer, String> map = getSavedShortcutInternal();
                mLastShortcutRequestTime = -1;
                GLog.d(TAG, "saveShortcutData(); search duplicate shortcut");
                map.keySet().stream()
                        .filter(id -> map.get(id).equals(appName))
                        .findFirst()
                        .ifPresent(id -> {
                            GLog.i(TAG, "found duplicate unique name -> remove id " + id);
                            map.remove(id);
                        });

                GLog.d(TAG, "saveShortcutData(); updateShortcutData id = " + shortcutId);
                map.put(shortcutId, appName);
                save(map);
            }
        }, mOperationsQueue.getQueueExecutor());
    }

    public CompletableFuture<Void> removeShortcutData(int[] shortcutIds) {
        return CompletableFuture.runAsync(() -> {
            synchronized (mCachedShortcuts) {
                Map<Integer, String> map = getSavedShortcutInternal();
                for (int id : shortcutIds) {
                    map.remove(id);
                }
                save(map);
            }
        }, mOperationsQueue.getQueueExecutor());
    }

    public CompletableFuture<Void> clearCache() {
        return CompletableFuture.runAsync(() -> {
            GLog.d(TAG, "clearCache()");
            mLastShortcutRequestTime = -1;
            mCachedShortcuts.clear();
        }, mOperationsQueue.getQueueExecutor());
    }

    private synchronized Map<Integer, String> getSavedShortcutInternal() {
        GLog.d(TAG, "getSavedShortcutInternal()");
        if (!ShortcutUpdateHandler.getInstance().isPAReady()) {
            GLog.d(TAG, "getSavedShortcutInternal(). App is stopped or PA is not ready");
            return new HashMap<>();
        }
        mCachedShortcuts.clear();
        mCachedShortcuts.putAll(mShortcutDataManager.load());
        mLastShortcutRequestTime = SystemClock.elapsedRealtime();
        return mCachedShortcuts;
    }

    private synchronized void save(Map<Integer, String> map) {
        GLog.d(TAG, "save(); map = " + map.toString());
        mShortcutDataManager.save(map);
        mLastShortcutRequestTime = -1;
    }

    private static class InstanceHolder {
        @SuppressLint("StaticFieldLeak")
        static final ShortcutRepository sInstance = new ShortcutRepository();
    }
}
