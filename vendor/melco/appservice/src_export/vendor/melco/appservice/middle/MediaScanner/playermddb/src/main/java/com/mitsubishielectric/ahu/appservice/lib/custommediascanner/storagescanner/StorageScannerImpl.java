/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.lib.custommediascanner.storagescanner;

import static com.mitsubishielectric.ahu.appservice.lib.custommediascanner.MLogger.LOG_KIND_PDB_MAIN;
import static com.mitsubishielectric.ahu.appservice.lib.custommediascanner.MLogger.LOG_KIND_PDB_SYNC;
import static com.mitsubishielectric.ahu.appservice.lib.custommediascanner.MLogger.log;

import android.content.Context;
import android.os.Handler;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.MLogger;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager.AddVolumeResult;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager.ContentRegister;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager.MediaKind;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager.StorageVolumeInfo;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.storagedevicereceiver.StorageDeviceReceiverInnerInterface;

import java.nio.charset.Charset;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Implementation for StorageScanner.
 *
 * <p class="japanese">StorageScannerの要求受付クラス.
 * このクラスには任意のスレッドから呼び出されることを前提とし、配下のクラスへはメインスレッドからアクセスする.
 *
 * <p><b>Do not call this from others than MDDBPlayer.</b>
 *
 * <p class="japanese">MDDBPlayer以外からの呼び出しを禁じる。
 */
public class StorageScannerImpl implements StorageScanner, StorageDeviceReceiverInnerInterface.MountListener {
    private final ContentRegister mContentManager;
    private final StorageDeviceReceiverInnerInterface mReceiver;
    private final ScanScheduler mScanScheduler;
    @Nullable private Handler mMddbMainThreadHandler;
    private Map<String, ScanVolume> mScanVolumeMap;
    private boolean mIsStart;
    private Context mContext;

    /**
     * コンストラクタ.
     *
     * @param manager  the ContentManager
     * @param receiver the StorageDeviceReceiver
     */
    public StorageScannerImpl(ContentRegister manager, StorageDeviceReceiverInnerInterface receiver) {
        mContentManager = manager;
        mReceiver = receiver;
        mScanScheduler = new ScanScheduler(manager);
        mScanVolumeMap = new ConcurrentHashMap<>();
        mIsStart = false;
        mContext = null;
    }

    /**
     * 開始する.<br>
     *
     * @param context コンテキスト
     * @param charset playlistファイルの解析に利用するcharset
     */
    public void start(@NonNull final Context context, @NonNull final Charset charset) {
        MLogger.info(log(LOG_KIND_PDB_MAIN, "[StorageScanner][IF:IN] start"));

        if (!mIsStart) {
            mIsStart = true;
            mContext = context;
            if (mReceiver != null) {
                mReceiver.subscribeMountListener(this);
            }
        }

        doMainThread(new Runnable() {
            @Override
            public void run() {
                mScanScheduler.start(context, charset);
            }
        });
    }

    /**
     * 停止する.
     */
    public void stop() {
        doMainThread(new Runnable() {
            @Override
            public void run() {
                MLogger.info(log(LOG_KIND_PDB_MAIN, "[StorageScanner][IF:IN] stop"));
                mScanScheduler.systemStop();
            }
        });
    }

    /**
     * システムリセット.
     * スキャンを停止する.
     * MDDBを初期化する.
     * 再スキャンを開始する.
     */
    public void systemReset() {
        MLogger.info(log(LOG_KIND_PDB_MAIN, "[StorageScanner][IF:IN] systemReset"));
        doMainThread(new Runnable() {
            @Override
            public void run() {
                MLogger.debug(log(LOG_KIND_PDB_MAIN,
                    "[StorageScanner][DEBUG] systemReset scanScheduler#systemReset @MainThread."));
                // スキャンを停止する
                mScanScheduler.systemReset();

                MLogger.debug(log(LOG_KIND_PDB_MAIN,
                    "[StorageScanner][DEBUG] systemReset ContentManager#systemReset @MainThread."));
                // MDDBを初期化する
                mContentManager.systemReset();

                // 再スキャンを開始する
                for (Map.Entry<String, ScanVolume> scanVolumeMap : mScanVolumeMap.entrySet()) {
                    ScanVolume scanVolume = scanVolumeMap.getValue();
                    mScanScheduler.addStorage(
                        scanVolume.getUuid(),
                        scanVolume.getKind(),
                        scanVolume.getMountPath(),
                        false);
                }
            }
        });
    }

    /**
     * MainThreadのHandlerを登録する.
     *
     * @param handler MainThreadHandler
     */
    public void setMainThreadHandler(@NonNull Handler handler) {
        mMddbMainThreadHandler = handler;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void onMounted(
        final String uuid,
        final String name,
        final @MediaKind int kind,
        final String mountPath,
        final String portNo,
        final String serialNo
    ) {
        MLogger.info(log(LOG_KIND_PDB_MAIN,
            "[StorageScanner][IF:IN] onMounted")
            .s10(uuid)
            .s10(name)
            .i1((byte) kind)
            .s10(mountPath)
            .s10(portNo)
            .s10(serialNo));
        final @AddVolumeResult int addVolumeResult =
            mContentManager.addVolume(uuid, name, kind, mountPath, portNo, serialNo);

        MLogger.info(log(LOG_KIND_PDB_MAIN,
            "[StorageScanner][IF:IN] addVolume Result").i4(addVolumeResult));

        final boolean isLastScanning;
        switch (addVolumeResult) {
            case AddVolumeResult.SUCCESS: {
                isLastScanning = false;
                break;
            }
            case AddVolumeResult.LAST_SCANNING: {
                isLastScanning = true;
                break;
            }
            case AddVolumeResult.UNKNOWN:
            case AddVolumeResult.FAILED:
            case AddVolumeResult.SAME_PORT:
            default: {
                return;
            }
        }

        mScanVolumeMap.put(uuid, new ScanVolume(uuid, name, kind, mountPath));

        doMainThread(new Runnable() {
            @Override
            public void run() {
                mScanScheduler.addStorage(uuid, kind, mountPath, isLastScanning);
            }
        });
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void onUnmounted(final String uuid, final @MediaKind int kind) {
        MLogger.info(log(LOG_KIND_PDB_MAIN,
            "[StorageScanner][IF:IN] onUnmounted @MainThread").s10(uuid).i1((byte) kind));
        mScanVolumeMap.remove(uuid);
        mContentManager.removeVolume(uuid);
        doMainThread(new Runnable() {
            @Override
            public void run() {
                mScanScheduler.removeStorage(uuid, kind);
            }
        });
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void setCurrentPlayingStorageVolume(final StorageVolumeInfo.Id volumeId) {
        MLogger.info(log(LOG_KIND_PDB_SYNC,
            "[StorageScanner][IF:IN] setCurrentPlayingStorageVolume").s10(volumeId.getUuid()));
        doMainThread(new Runnable() {
            @Override
            public void run() {
                mScanScheduler.setCurrentPlayingStorageVolume(volumeId.getUuid());
            }
        });
    }

    /**
     * Do task at main thread.
     *
     * @param task the task
     */
    private void doMainThread(Runnable task) {
        if (null == mMddbMainThreadHandler) {
            MLogger.error(log(LOG_KIND_PDB_MAIN,
                "[StorageScanner][Error] MainThreadExecutor#execute mMddbMainThreadHandler is null"));
            return;
        }
        mMddbMainThreadHandler.post(task);
    }

    /**
     * 試験用.試験以外で使用しないこと.
     *
     * @return ScanScheduler
     */
    ScanScheduler getScheduler() {
        return mScanScheduler;
    }
}
