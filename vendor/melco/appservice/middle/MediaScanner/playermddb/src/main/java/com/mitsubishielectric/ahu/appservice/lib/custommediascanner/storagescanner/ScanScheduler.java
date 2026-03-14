/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.lib.custommediascanner.storagescanner;

import static com.mitsubishielectric.ahu.appservice.lib.custommediascanner.MLogger.LOG_KIND_PDB_MAIN;
import static com.mitsubishielectric.ahu.appservice.lib.custommediascanner.MLogger.log;

import android.content.Context;
import android.os.Handler;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.MLogger;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager.ContentRegister;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager.MediaKind;

import java.nio.charset.Charset;
import java.util.LinkedList;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.RejectedExecutionException;

/**
 * スキャン優先順に応じてワーカスレッドでスキャン制御を行う.
 */
class ScanScheduler {
    private static final String MEDIA_SCANNER_DUMMY_UUID = "__MediaScannerDummy__";
    @NonNull
    private final BackgroundScanner mBackgroundScanner;
    @NonNull
    private final LinkedList<ScanItem> mScanQueue = new LinkedList<>();
    @NonNull
    private ScanExecutor mExecutor = new ScanExecutor() {
        @NonNull
        private ExecutorService mExecutorService = Executors.newSingleThreadExecutor();

        @Override
        public Future<?> submit(@NonNull Runnable task) {
            return mExecutorService.submit(task);
        }

        @Override
        public void stop() {
            mExecutorService.shutdownNow();
        }
    };
    @Nullable
    private ScanItem mRunningScanItem;
    @Nullable
    private String mCurrentVolumeUuid;
    private CountDownLatch mScanStopWait;
    private boolean mIsValidLastScanningVolume;
    private String mLastScanningVolumeUuid;
    private Handler mHandler;

    /**
     * コンストラクタ.
     */
    ScanScheduler(@NonNull ContentRegister contentRegister) {
        mBackgroundScanner = new BackgroundScanner(contentRegister);
        mLastScanningVolumeUuid = null;

        mHandler = null;
    }

    /**
     * テスト用. テスト時にExecutorを置き換えることで同期的に試験を行うことを目的としている.
     */
    void setExecutor(@NonNull ScanExecutor executor) {
        mExecutor = executor;
    }

    /**
     * 開始する.<br>
     *
     * @param context コンテキスト
     * @param charset playlistファイルの解析に利用するcharset
     */
    public void start(@NonNull Context context, @NonNull Charset charset) {
        mIsValidLastScanningVolume = true;
        mBackgroundScanner.setCharset(charset);
        mBackgroundScanner.setContext(context);

        MLogger.info(log(LOG_KIND_PDB_MAIN, "[ScanScheduler][INFO] start submit."));
        mExecutor.submit(new Runnable() {
            @Override
            public void run() {
                mBackgroundScanner.adjustThreadPriority();
            }
        });

        if (null == mHandler) {
            mHandler = new Handler();
        }
        mHandler.removeCallbacksAndMessages(null);
        mHandler.postDelayed(new Runnable() {
            @Override
            public void run() {
                // 起動後10秒後に、前回シャットダウン時にスキャン中のVolumeを
                // 優先してスキャンする処理を解除する
                mIsValidLastScanningVolume = false;
                mLastScanningVolumeUuid = null;
            }
        }, 10000);
    }

    /**
     * Scan対象のStorage情報を追加する.
     *
     * @param uuid           StorageVolumeのID
     * @param kind           独自スキャン対象かを判断する情報
     * @param mountPath      マウントパス
     * @param isLastScanning 前回シャットダウン時にスキャン中のVolume
     */
    synchronized void addStorage(
        @NonNull final String uuid,
        @MediaKind final int kind,
        @NonNull final String mountPath,
        boolean isLastScanning) {
        if (kind != MediaKind.USB) {
            if (mRunningScanItem == null) {
                // MediaScannerのスキャンは自動で開始しないため、インテントを投げる
                requestMediaScannerScan();
                scheduleNext();
            }
            return;
        }

        // 起動後10秒以内のマウント通知で
        if (mIsValidLastScanningVolume) {
            // 前回シャットダウン時にスキャン中のVolumeなら
            if (isLastScanning) {
                // 優先スキャン対象に設定する
                mLastScanningVolumeUuid = uuid;
            }
        }

        // MediaScannerのスキャンが一番最後になるように、一旦取り除いて最後に追加する
        removeMediaScannerScan();

        // Storage情報追加
        MLogger.debug(log(LOG_KIND_PDB_MAIN, "[ScanScheduler][DEBUG] addStorage.").s10(uuid).s10(mountPath));
        mScanQueue.addLast(new ScanItem(uuid, mountPath, new Runnable() {
            @Override
            public void run() {
                try {
                    MLogger.error(log(LOG_KIND_PDB_MAIN, "[ScanScheduler][ERROR] mBackgroundScanner."));
                    mBackgroundScanner.scan(uuid, mountPath);
                } catch (Throwable e) {
                    MLogger.error(log(LOG_KIND_PDB_MAIN,
                        "[ScanScheduler][ERROR] Exception happened.").s64(e.getMessage()));
                } finally {
                    if (null != mScanStopWait) {
                        if (mScanStopWait.getCount() > 0) {
                            mScanStopWait.countDown();
                        }
                    }
                    MLogger.error(log(LOG_KIND_PDB_MAIN, "[ScanScheduler][ERROR] scheduleNext."));
                    //次のスキャンを開始（現在実行中のスキャン処理のUUID判定あり）
                    scheduleNextIsRunningScanItemIf(uuid);
                }
            }
        }));

        // スキャン順を調整
        reschedule();
        requestMediaScannerScan();

        // 現在スキャン中でなければスキャン開始
        if (mRunningScanItem == null) {
            scheduleNext();
        }
    }

    /**
     * 指定IDのデバイスをScan対象から取り除く.
     * 指定IDのデバイスがスキャン中であればスキャン停止を要求する。
     *
     * @param uuid StorageVolumeのID
     * @param kind 独自スキャン対象かを判断する情報
     */
    synchronized void removeStorage(@NonNull String uuid, @MediaKind int kind) {
        if (kind != MediaKind.USB) {
            // TODO: 非USBデバイスの取扱 <period6>
            return;
        }
        MLogger.debug(log(LOG_KIND_PDB_MAIN, "[ScanScheduler][DEBUG] removeStorage.").s10(uuid));
        removeFromScanQueue(uuid);
        // 実行中デバイスの抜去のため、キャンセルする。
        if (isRunningScanItemIf(uuid)) {
            MLogger.debug(log(LOG_KIND_PDB_MAIN, "[ScanScheduler][DEBUG] removeStorage cancel scan."));
            cancelRunningScan();

            // addStorageにて追加したScanItemがExecutorのキューに格納されサブスレッドでScanが実行される前に
            // デバイスを抜去するとサブスレッドにてScan後に行っているscheduleNext()が実行されない.
            // これにより、次回デバイス挿入時にmRunningScanItemがnullとならずScanが実行されなくなる.
            // これを回避するために、Scan実行中のデバイスが抜去された場合はscheduleNext()を行う.
            // 仮にサブスレッドにてScan実行中であった場合、addStorage側ではmRunningScanItemが指定した
            // デバイスであるかどうかを判定しているため、不要なscheduleNextは実行されない.
            scheduleNext();
        }
    }

    /**
     * ScanQueueからデバイス削除.
     *
     * @param uuid 削除するデバイスのUUID
     * @return 削除アイテム(nullの場合 、 削除なし)
     */
    @Nullable
    private synchronized ScanItem removeFromScanQueue(String uuid) {
        for (ScanItem item : mScanQueue) {
            if (item.getUuid().equals(uuid)) {
                mScanQueue.remove(item);
                return item;
            }
        }
        return null;
    }

    /**
     * 再生中ストレージ設定.
     *
     * @param uuid 再生中のストレージ
     */
    synchronized void setCurrentPlayingStorageVolume(@NonNull String uuid) {
        mCurrentVolumeUuid = uuid;
        reschedule();
    }

    /**
     * テスト用. それ以外の目的で使用しないこと.
     *
     * @return スキャン情報管理キュー
     */
    @NonNull
    synchronized LinkedList<ScanItem> getScanQueue() {
        return mScanQueue;
    }

    /**
     * テスト用. それ以外の目的で使用しないこと.
     *
     * @return スキャン実施中のスキャン情報
     */
    @Nullable
    synchronized ScanItem getRunningScanItem() {
        return mRunningScanItem;
    }

    synchronized void systemStop() {
        MLogger.debug(log(LOG_KIND_PDB_MAIN, "[ScanScheduler][DEBUG] systemStop."));

        if (mRunningScanItem != null) {
            // スキャン終了後にDoScanを発行しないよう、スケジューラから取り除く
            removeMediaScannerScan();
        }

        cancelMediaScannerScan();
        if (mRunningScanItem == null) {
            // スキャン中でない場合のみ、CancelScan発行タスクを強制的に実行する。
            // スキャン中のタスクがあれば、その中断後に自動的にCancelScan発行タスクが処理されるため、
            // 強制的に処理させる必要はない。
            scheduleNext();
        }
    }

    synchronized void systemReset() {
        MLogger.debug(log(LOG_KIND_PDB_MAIN, "[ScanScheduler][DEBUG] systemReset START."));
        mScanQueue.clear();
        boolean isCancelled = cancelRunningScan();
        if (isCancelled) {
            try {
                mScanStopWait = new CountDownLatch(1);
                mScanStopWait.await();
            } catch (InterruptedException e) {
                MLogger.debug(log(LOG_KIND_PDB_MAIN, "[ScanScheduler][DEBUG] systemReset InterruptedException."));
            }
        }
        MLogger.debug(log(LOG_KIND_PDB_MAIN, "[ScanScheduler][DEBUG] systemReset END."));
    }

    /**
     * 次のスキャンを開始する.
     */
    private synchronized void scheduleNext() {
        if ((mRunningScanItem = mScanQueue.poll()) != null) {
            try {
                MLogger.info(log(LOG_KIND_PDB_MAIN,
                    "[ScanScheduler][INFO] scheduleNext submit.").s10(mRunningScanItem.getUuid()));
                Future future = mExecutor.submit(mRunningScanItem.getTask());
                mRunningScanItem.setCancelSignal(future);
            } catch (RejectedExecutionException e) {
                MLogger.error(log(LOG_KIND_PDB_MAIN,
                    "[ScanScheduler][ERROR] scheduleNext RejectedExecutionException occur.")
                    .s10(e.getMessage()));
            }
        }
    }

    /**
     * 優先スキャン順に応じてスキャン順を変更する.
     * <p>
     * カレントデバイスがキュー内に存在する場合、
     * 現在実行中のスキャン処理を停止させ、キューの先頭に戻した後、
     * カレントデバイスをキューの先頭に移動する。
     * </p>
     */
    private synchronized void reschedule() {
        // 優先デバイスをキューから引き抜く。
        // (最終的に優先デバイスがキューの先頭にあることを保証するため、
        //  キューの先頭が優先デバイスの場合でも一旦引き抜いておく。)
        ScanItem item = removeFromScanQueue(mCurrentVolumeUuid);
        if (item == null) {
            if (mIsValidLastScanningVolume) {
                item = removeFromScanQueue(mLastScanningVolumeUuid);
                if (item == null) {
                    // 優先スキャン対象無し
                    return;
                }
                mLastScanningVolumeUuid = null;
            } else {
                // 優先スキャン対象無し
                return;
            }
        }

        //  現在実行中のスキャン処理を停止させ、キューの先頭に戻す。
        boolean canceled = cancelRunningScan();
        if (canceled && mRunningScanItem != null) {
            MLogger.info(log(LOG_KIND_PDB_MAIN,
                "[ScanScheduler][INFO] reschedule cancel running.").s10(mRunningScanItem.getUuid()));
            mScanQueue.addFirst(mRunningScanItem);
        }

        // カレントデバイスのScanItemをキューの先頭に移動する。
        MLogger.info(log(LOG_KIND_PDB_MAIN, "[ScanScheduler][INFO] reschedule done.").s10(item.getUuid()));
        mScanQueue.addFirst(item);

        // Executorのキューに格納された状態で上記キャンセルした場合、
        // ScanItemが実行すらされないため、scheduleNext()が呼ばれない。
        // 上記対策として、スキャン順変更する場合は次のScanItemを
        // Executorのキューにプッシュしておく。
        scheduleNext();
    }

    /**
     * MediaScannerのスキャン開始を要求する.
     */
    private synchronized void requestMediaScannerScan() {
        MLogger.debug(log(LOG_KIND_PDB_MAIN, "[ScanScheduler][DEBUG] requsetMediaScannerScan"));
        mScanQueue.addLast(new ScanItem(MEDIA_SCANNER_DUMMY_UUID, "", new Runnable() {
            @Override
            public void run() {
                try {
                    mBackgroundScanner.requestMediaScannerScan();
                } finally {
                    scheduleNext();
                }
            }
        }));
    }

    /**
     * MediaScannerのスキャン開始要求を削除する.
     */
    private synchronized void removeMediaScannerScan() {
        MLogger.debug(log(LOG_KIND_PDB_MAIN, "[ScanScheduler][DEBUG] removeMediaScannerScan"));

        if (mRunningScanItem != null) {
            if (mRunningScanItem.getUuid().equals(MEDIA_SCANNER_DUMMY_UUID)) {
                cancelRunningScan();
                mRunningScanItem = null;
            }
        }

        // requestMediaScannerScanはせいぜい一個であり、そのScanItemを取り除く
        // cancelMediaScannerScanのScanItemはSystemStopで足されるので、それを取り除くことは無い。
        removeFromScanQueue(MEDIA_SCANNER_DUMMY_UUID);
    }

    /**
     * MediaScannerのスキャン停止を要求する.
     */
    private synchronized void cancelMediaScannerScan() {
        MLogger.debug(log(LOG_KIND_PDB_MAIN, "[ScanScheduler][DEBUG] cancelMediaScannerScan"));
        mScanQueue.addLast(new ScanItem(MEDIA_SCANNER_DUMMY_UUID, "", new Runnable() {
            @Override
            public void run() {
                try {
                    mBackgroundScanner.cancelMediaScannerScan();
                } finally {
                    scheduleNext();
                }
            }
        }));
    }

    /**
     * 現在実行中のスキャン処理の停止を要求する.
     * <p>
     * ワーカスレッドにスキャン停止を要求するのみで、スキャン処理停止するまで待たない。
     * </p>
     *
     * @return スキャン処理の停止要求に成功したかどうか。<br>
     *     スキャン未実施/スキャン実行中のタスクにCancel要求した場合、trueを返す。<br>
     *     スキャン処理完了済み/Cancel要求済みのタスクにCancel要求した場合、falseを返す。<br>
     */
    private synchronized boolean cancelRunningScan() {
        MLogger.debug(log(LOG_KIND_PDB_MAIN, "[ScanScheduler][DEBUG] cancelRunningScan start."));
        if (mRunningScanItem == null) {
            return false;
        }
        Future signal = mRunningScanItem.getCancelSignal();
        if (signal == null) {
            MLogger.error(log(LOG_KIND_PDB_MAIN, "[ScanScheduler][ERROR] cancelRunningScan signal is null.")
                .s10(mRunningScanItem.getUuid()));
            return false;
        }
        boolean ret = signal.cancel(true);
        MLogger.debug(log(LOG_KIND_PDB_MAIN, "[ScanScheduler][DEBUG] cancelRunningScan end.").b1(ret));
        return ret;
    }

    /**
     * 現在実行中のスキャン処理のUUID判定.
     *
     * @param uuid ストレージのUUID
     * @return UUID判定結果（true：一致/false：不一致）。<br>
     */
    private synchronized boolean isRunningScanItemIf(@NonNull String uuid) {
        boolean ret = false;
        if ((mRunningScanItem != null) && (mRunningScanItem.getUuid().equals(uuid))) {
            ret = true;
        }
        return ret;
    }

    /**
     * 次のスキャンを開始（現在実行中のスキャン処理のUUID判定あり）.
     *
     * @param uuid ストレージのUUID
     */
    private synchronized void scheduleNextIsRunningScanItemIf(@NonNull String uuid) {
        if ((mRunningScanItem != null) && (mRunningScanItem.getUuid().equals(uuid))) {
            scheduleNext();
        }
    }
}

