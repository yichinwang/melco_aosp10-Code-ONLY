/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.lib.custommediascanner.storagedevicereceiver;

import static com.mitsubishielectric.ahu.appservice.lib.custommediascanner.MLogger.LOG_KIND_PDB_MAIN;
import static com.mitsubishielectric.ahu.appservice.lib.custommediascanner.MLogger.log;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.net.Uri;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.os.UserHandle;
import android.os.storage.StorageManager;
import android.os.storage.StorageVolume;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.VisibleForTesting;
import android.util.Pair;

//import com.mitsubishielectric.ahu.efw.lib.common.annotation.NonRecommendedHideApi;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.MLogger;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager.MediaKind;

import java.io.File;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Executor;

/**
 * Implementation for StorageDeviceReceiver.
 *
 * <p><b>Do not call this from others than MDDBPlayer.</b>
 *
 * <p class="japanese">MDDBPlayer以外からの呼び出しを禁じる。
 */
public class StorageDeviceReceiverImpl implements StorageDeviceReceiver, StorageDeviceReceiverInnerInterface {
    private static final int AMOUNT_OF_PARTITION = 10; // サポート対象パーティション数 [06-01.DM03-01】にて定義]
    private final android.os.Handler mHandler = new android.os.Handler(Looper.getMainLooper());
    private List<MountListener> mListeners = new ArrayList<>(2); // subscribeしたリスナーの一覧
    private Map<String, MountedDeviceInfo> mUsbDevices = new HashMap<>(); // MountされたUSBバイスの一覧
    private Map<String, MountedDeviceInfo> mOtherDevices = new HashMap<>(); // Mountされた非USBデバイスの一覧
    private boolean mIsStart = false; // StorageManagerの開始状態
    private boolean mIsStop = false; // StorageManagerの停止状態
    private Executor mMainThreadExecutor = new MainThreadExecutor();
    private String mUsbMountPath = "/storage";
    private StorageManagerWrapper mStorageManager = new StorageManagerWrapper();
    @Nullable private Handler mMddbMainThreadHandler;
    /**
     * Intent受信レシーバ.
     */
    private final BroadcastReceiver mReceiver = new BroadcastReceiver() {
        /**
         * Intent受信処理.
         * @param context Intent受信コンテキスト
         * @param intent Intent(ACTION_MEDIA_MOUNTED/ACTION_MEDIA_UNMOUNTED/ACTION_MEDIA_EJECT)※registerIntentFilterで登録
         */
        @Override
        public void onReceive(final Context context, final Intent intent) {
            doMainThread(new Runnable() {
                @Override
                public void run() {
                    final String action = intent.getAction();
                    MLogger.info(log(LOG_KIND_PDB_MAIN, "[Receiver][IF:IN] BroadcastReceiver::onReceive").s64(action));

                    StorageVolume storageVolume = intent.getParcelableExtra(StorageVolume.EXTRA_STORAGE_VOLUME);
                    if (storageVolume == null) {
                        MLogger.error(log(LOG_KIND_PDB_MAIN,
                            "[Receiver][ERROR] BroadcastReceiver::onReceive storage volume is null"));
                        return;
                    }

                    MountedDeviceInfo info = calcMountedDeviceInfo(context, storageVolume);
                    if (info == null) {
                        return;
                    }

                    MLogger.debug(log(LOG_KIND_PDB_MAIN, "[Receiver][DEBUG] BroadcastReceiver::onReceive debug info")
                        .s10(info.mUuid).s10(info.mName).i1((byte) info.mMediaKind).s10(info.mMountPath));

                    if (Intent.ACTION_MEDIA_MOUNTED.equals(intent.getAction())) {
                        if (mIsStop) {
                            MLogger.info(log(LOG_KIND_PDB_MAIN,
                                "[Receiver][IF:IN] BroadcastReceiver::onReceive already stopped"));
                            return;
                        }
                        // protected mounted notification if same mUuid device is mounted
                        if (!containsMountedDeviceInfo(info.mUuid)) {
                            putMountedDeviceInfo(info);
                            notifyMountedForAllListener(info.mUuid);
                        }
                    } else if (Intent.ACTION_MEDIA_UNMOUNTED.equals(intent.getAction())
                        || Intent.ACTION_MEDIA_EJECT.equals(intent.getAction())) {
                        notifyUnmountedForAllListener(info.mUuid);
                        removeMountDeviceInfo(info.mMediaKind, info.mUuid);
                    }  // elseは通らない(他のIntentは通知されない)
                }
            });
        }
    };
    private Context mContext;
    private Object mStopLock = new Object();

    /**
     * MainThreadのHandlerを登録する.
     *
     * @param handler MainThreadHandler
     */
    public void setMainThreadHandler(@NonNull Handler handler) {
        mMddbMainThreadHandler = handler;
    }

    @VisibleForTesting
    public void setStorageManagerWrapper(StorageManagerWrapper storageManager) {
        mStorageManager = storageManager;
    }

    /**
     * 配信を開始する. <br>
     * このメソッドが呼ばれたとき、StorageManagerServiceからマウントされたデバイス一覧を取得し、通知する. <br>
     */
    public void start(final Context context) {
        MLogger.info(log(LOG_KIND_PDB_MAIN, "[Receiver][IF:IN] start"));
        if (!mIsStart) {
            mIsStart = true;
            mContext = context;
            registerIntentFilter(context);
        }
        doMainThread(new Runnable() {
            @Override
            public void run() {
                synchronized (mStopLock) {
                    MLogger.info(log(LOG_KIND_PDB_MAIN, "[Receiver][IF:IN] start @MainThread"));
                    mIsStop = false; // シャットダウン後にマウントを検知しないようにするフラグを解除する
                    getAndNotifyAllStorageVolumes(context);
                }
            }
        });
    }

    /**
     * IntentFilterの登録を行う.
     *
     * @param context 上位から与えられる実行コンテキスト
     */
    private void registerIntentFilter(Context context) {
        IntentFilter filter = new IntentFilter();
        filter.addAction(Intent.ACTION_MEDIA_MOUNTED);
        filter.addAction(Intent.ACTION_MEDIA_UNMOUNTED);
        filter.addAction(Intent.ACTION_MEDIA_EJECT);
        filter.addDataScheme("file");
        context.registerReceiver(mReceiver, filter);
    }

    /**
     * Mount済みデバイスの一覧を取得し、MOUNT通知を行う.
     *
     * @param context 上位から与えられる実行コンテキスト
     */
    private void getAndNotifyAllStorageVolumes(Context context) {
        MLogger.info(log(LOG_KIND_PDB_MAIN, "[StorageDeviceReceiverImpl][IF:IN] getAndNotifyAllStorageVolumes"));
        List<StorageVolume> volumes = mStorageManager.getStorageVolumes(context);
        MLogger.info(log(LOG_KIND_PDB_MAIN, "[StorageDeviceReceiverImpl] getStorageVolumes size").i4(volumes.size()));
        for (StorageVolume volume : volumes) {
            String state = volume.getState();
            if (!state.equals(Environment.MEDIA_MOUNTED)) {
                MLogger.error(log(LOG_KIND_PDB_MAIN, "[StorageDeviceReceiverImpl][ERROR] State not mounted")
                        .s32(state));
                continue;
            }
            MountedDeviceInfo info = calcMountedDeviceInfo(context, volume);
            if (info != null) {
                // protected mounted notification if same mUuid device is mounted
                if (!containsMountedDeviceInfo(info.mUuid)) {
                    putMountedDeviceInfo(info);
                    notifyMountedForAllListener(info.mUuid);
                } else {
                    MLogger.info(log(LOG_KIND_PDB_MAIN, "[StorageDeviceReceiverImpl] same uuid device is mounted"));
                }
            }
        }
    }

    /**
     * 配信を停止する. <br>
     */
    public void stop() {
        MLogger.info(log(LOG_KIND_PDB_MAIN, "[StorageDeviceReceiverImpl][IF:IN] stop"));
        doMainThread(new Runnable() {
            @Override
            public void run() {
                synchronized (mStopLock) {
                    MLogger.info(log(LOG_KIND_PDB_MAIN, "[StorageDeviceReceiverImpl][IF:IN] stop @MainThread"));
                    // 接続済みUSBデバイスのダミーアンマウント通知
                    for (MountedDeviceInfo mountedDeviceInfo : mUsbDevices.values()) {
                        MLogger.info(log(LOG_KIND_PDB_MAIN,
                            "[StorageDeviceReceiverImpl] stop() Dummy Unmount USB")
                            .s16(mountedDeviceInfo.mUuid));
                        notifyUnmountedForAllListener(mountedDeviceInfo.mUuid);
                    }
                    mUsbDevices.clear();

                    // 接続済みその他デバイスのダミーアンマウント通知
                    for (MountedDeviceInfo mountedDeviceInfo : mOtherDevices.values()) {
                        MLogger.info(log(LOG_KIND_PDB_MAIN,
                            "[StorageDeviceReceiverImpl] stop() Dummy Unmount other device")
                            .s16(mountedDeviceInfo.mUuid));
                        notifyUnmountedForAllListener(mountedDeviceInfo.mUuid);
                    }
                    mOtherDevices.clear();

                    mIsStop = true; // シャットダウン後にマウントを検知しないようフラグを立てる
                    MLogger.info(log(LOG_KIND_PDB_MAIN,
                        "[StorageDeviceReceiverImpl][IF:IN] stop finished @MainThread"));
                }
            }
        });
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void subscribeMountListener(@NonNull final MountListener listener) {
        doMainThread(new Runnable() {
            @Override
            public void run() {
                mListeners.add(listener);
                notifyAllMountedDevice(listener);
            }
        });
    }

    /**
     * 全マウント済みデバイスの通知.
     *
     * @param listener 登録リスナ
     */
    private void notifyAllMountedDevice(MountListener listener) {
        if (!mIsStart) {
            return;
        }
        for (Map.Entry<String, MountedDeviceInfo> e : mUsbDevices.entrySet()) {
            Pair<String, String> portAndSerialNo = getPortAndSerialNo(e.getKey());
            listener.onMounted(e.getKey(), e.getValue().mName, e.getValue().mMediaKind,
                e.getValue().mMountPath, portAndSerialNo.first, portAndSerialNo.second);
        }
        for (Map.Entry<String, MountedDeviceInfo> e : mOtherDevices.entrySet()) {
            Pair<String, String> portAndSerialNo = getPortAndSerialNo(e.getKey());
            listener.onMounted(e.getKey(), e.getValue().mName, e.getValue().mMediaKind,
                e.getValue().mMountPath, portAndSerialNo.first, portAndSerialNo.second);
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void unsubscribeMountListener(@NonNull final MountListener listener) {
        doMainThread(new Runnable() {
            @Override
            public void run() {
                mListeners.remove(listener);
            }
        });
    }

    /**
     * 全リスナへのデバイスマウント通知(メンバに格納後呼び出すごと).
     *
     * @param uuid 通知対象のUUID
     */
    private void notifyMountedForAllListener(String uuid) {
        if (!mIsStart) {
            return;
        }

        MountedDeviceInfo info = null;
        if (mUsbDevices.containsKey(uuid)) {
            info = mUsbDevices.get(uuid);
        } else if (mOtherDevices.containsKey(uuid)) {
            info = mOtherDevices.get(uuid);
        }
        if (info == null) {
            return;
        }

        Pair<String, String> portAndSerialNo = getPortAndSerialNo(uuid);

        for (MountListener listener : mListeners) {
            listener.onMounted(uuid, info.mName, info.mMediaKind, info.mMountPath,
                portAndSerialNo.first, portAndSerialNo.second);
        }
    }

    /**
     * 全リスナへのデバイスアンマウント通知(メンバから削除前に呼び出すごと).
     *
     * @param uuid 通知対象のUUID
     */
    private void notifyUnmountedForAllListener(String uuid) {
        if (!mIsStart) {
            return;
        }

        MountedDeviceInfo info = null;
        if (mUsbDevices.containsKey(uuid)) {
            info = mUsbDevices.get(uuid);
        } else if (mOtherDevices.containsKey(uuid)) {
            info = mOtherDevices.get(uuid);
        }
        if (info == null) {
            return;
        }

        for (MountListener listener : mListeners) {
            listener.onUnmounted(uuid, info.mMediaKind);
        }
    }

    /**
     * StorageVolume情報から、通知情報を取得する.
     *
     * @param context       上位から与えられる実行コンテキスト
     * @param storageVolume 通知対象のStorageVolume情報
     * @return 通知情報
     */
    @Nullable
    private MountedDeviceInfo calcMountedDeviceInfo(@NonNull Context context, @NonNull StorageVolume storageVolume) {
        String uuid = storageVolume.getUuid();
        if (uuid == null) {
            MLogger.info(log(LOG_KIND_PDB_MAIN, "[Receiver][ERROR] calcMountedDeviceInfo mUuid is null"));
            return null;
        }

        String path = getMountPath(storageVolume);
        if (path == null) {
            MLogger.error(log(LOG_KIND_PDB_MAIN, "[Receiver][ERROR] calcMountedDeviceInfo path is null"));
            return null;
        }

        int mediaKind = calcMediaKind(path);
        String name = mStorageManager.findVolumeDescriptionByUuid(context, uuid);

        return new MountedDeviceInfo(uuid, name, mediaKind, path);
    }

    /**
     * マウントパス取得.
     *
     * @param storageVolume StorageVolume
     * @return マウントパス
     */
    // @NonRecommendedHideApi
    // @Nullable
    private String getMountPath(StorageVolume storageVolume) {
        String path;
        try {
            Method getPathMethod = storageVolume.getClass().getDeclaredMethod("getPath");
            Object pathObj = getPathMethod.invoke(storageVolume);
            if (pathObj == null) {
                MLogger.debug(log(LOG_KIND_PDB_MAIN, "[Receiver][DEBUG] getMountPath path is null"));
                return null;
            }
            path = (String) pathObj;
        } catch (NoSuchMethodException e) {
            MLogger.debug(log(LOG_KIND_PDB_MAIN,
                "[Receiver][DEBUG] getMountPath <reflection path> NoSuchMethodException"));
            return null;
        } catch (IllegalAccessException e) {
            MLogger.debug(log(LOG_KIND_PDB_MAIN,
                "[Receiver][DEBUG] getMountPath <reflection path> IllegalAccessException"));
            return null;
        } catch (InvocationTargetException e) {
            MLogger.debug(log(LOG_KIND_PDB_MAIN,
                "[Receiver][DEBUG] getMountPath <reflection path> InvocationTargetException"));
            return null;
        }
        return path;
    }

    /**
     * メディア種別の判定.
     *
     * @param path マウントパス
     * @return メディア種別
     */
    @MediaKind
    private int calcMediaKind(String path) {
        // TODO:【01-01.DM04-02】USBデバイス判定 - 正式決定後の修正
        if (path.startsWith(mUsbMountPath)) {
            return MediaKind.USB;
        }
        return MediaKind.UNKNOWN;
    }

    /**
     * whether map has mUuid of the device.
     *
     * @param uuid the device
     * @return map has the device
     */
    private boolean containsMountedDeviceInfo(@NonNull String uuid) {
        return mUsbDevices.containsKey(uuid) || mOtherDevices.containsKey(uuid);
    }

    /**
     * マウントデバイス情報のキャッシュ.
     *
     * @param device マウントデバイス情報
     */
    private void putMountedDeviceInfo(@NonNull MountedDeviceInfo device) {
        if (device.mMediaKind == MediaKind.USB
            &&
            (!mUsbDevices.containsKey(device.mUuid) && mUsbDevices.size() < AMOUNT_OF_PARTITION)) {
            mUsbDevices.put(device.mUuid, device);
        } else if (device.mMediaKind == MediaKind.UNKNOWN) {
            mOtherDevices.put(device.mUuid, device);
        } else {
            MLogger.error(log(LOG_KIND_PDB_MAIN, "[Receiver][ERROR] putMountedDeviceInfo cannot added")
                .i1((byte) device.mMediaKind)
                .b1(mUsbDevices.containsKey(device.mUuid))
                .i1((byte) mUsbDevices.size()));
        }
    }

    /**
     * マウントデバイス情報の削除.
     *
     * @param mediaKind 対象デバイス種別
     * @param uuid      対象デバイス
     */
    private void removeMountDeviceInfo(@MediaKind int mediaKind, String uuid) {
        if (mediaKind == MediaKind.USB) {
            mUsbDevices.remove(uuid);
        } else {
            mOtherDevices.remove(uuid);
        }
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
     * テスト用にUSBのマウントパスを書き換える.
     *
     * @param usbMountPath テスト用のUSBマウントパス
     */
    @VisibleForTesting
    void setUsbMountPath(String usbMountPath) {
        this.mUsbMountPath = usbMountPath;
    }

    /**
     * テスト用にReceiverを返す.
     */
    @VisibleForTesting
    BroadcastReceiver getReceiver() {
        return mReceiver;
    }

    /**
     * マウントしたドライブから、USBポート番号とシリアル番号を取得.
     */
    private Pair<String, String> getPortAndSerialNo(@NonNull String uuid) {

        File dir = new File(mUsbMountPath);        //listFilesメソッドを使用して一覧を取得する
        File[] fileList = null;
        if (dir.exists()) {
            fileList = dir.listFiles();
        }
        if (fileList == null) {
            return new Pair<>("", "");
        }

        // マウントした指定のドライブを検索
        for (File item : fileList) {
            MLogger.debug(log(LOG_KIND_PDB_MAIN,
                "[StorageDeviceReceiver][Debug]getPortAndSerialNo Path Info").s48(item.getPath()));

            // 指定のUUIDと一致するシンボリックリンク(usbpath_serial_uuid)か判定
            String pathWithoutMountPath = item.getPath().replace(mUsbMountPath + "/", "");

            if (!pathWithoutMountPath.matches("usb.*" + uuid)) {
                continue;
            }

            String[] splitDrive = pathWithoutMountPath.split("\\_");
            final int driveSplitNumMax = 3;
            if (splitDrive.length < driveSplitNumMax) {
                continue;
            }
            String portNo = splitDrive[0];      // ポート番号
            String serialNo = splitDrive[1];    // シリアル番号
            //String uuid = splitDrive[2];      // UUID

            return new Pair<>(portNo, serialNo);
        }

        return new Pair<>("", "");
    }

    public static class StorageManagerWrapper {

        /**
         * ストレージボリューム一覧取得.
         *
         * @param context 上位から与えられる実行コンテキスト
         * @return ストレージボリューム一覧
         */
        @NonNull
        public List<StorageVolume> getStorageVolumes(Context context) {
            StorageManager storageManager = (StorageManager) context.getSystemService(Context.STORAGE_SERVICE);
            if (storageManager != null) {
                return storageManager.getStorageVolumes();
            } else {
                MLogger.error(log(LOG_KIND_PDB_MAIN, "[Receiver][ERROR] getSystemService(StorageManager) is null"));
                return Collections.emptyList();
            }
        }

        /**
         * デバイス名取得.
         *
         * @param context 上位から与えられる実行コンテキスト
         * @param uuid    取得対象のUUID
         * @return デバイス名
         */
        // @NonRecommendedHideApi
        // @VisibleForTesting
        // @NonNull
        public String findVolumeDescriptionByUuid(Context context, @NonNull String uuid) {
            String name = "";
            StorageManager storageManager = (StorageManager) context.getSystemService(Context.STORAGE_SERVICE);
            if (storageManager != null) {
                try {
                    Method findVolumeByUuidMethod =
                        storageManager.getClass()
                            .getDeclaredMethod("findVolumeByUuid", String.class);
                    Method getDescriptionMethod =
                        Class.forName("android.os.storage.VolumeInfo")
                            .getMethod("getDescription");
                    Object volumeInfoObj = findVolumeByUuidMethod.invoke(storageManager, uuid);
                    if (volumeInfoObj != null) {
                        Object nameObj = getDescriptionMethod.invoke(volumeInfoObj);
                        name = (String) nameObj;
                    } else {
                        MLogger.debug(log(LOG_KIND_PDB_MAIN, "[Receiver][DEBUG] volumeInfoObj null"));
                    }
                } catch (NoSuchMethodException e) {
                    MLogger.debug(log(LOG_KIND_PDB_MAIN,
                        "[Receiver][DEBUG] getName <reflection mName> NoSuchMethodException"));
                } catch (IllegalAccessException e) {
                    MLogger.debug(log(LOG_KIND_PDB_MAIN,
                        "[Receiver][DEBUG] getName <reflection mName> IllegalAccessException"));
                } catch (InvocationTargetException e) {
                    MLogger.debug(log(LOG_KIND_PDB_MAIN,
                        "[Receiver][DEBUG] getName <reflection mName> InvocationTargetException"));
                } catch (ClassNotFoundException e) {
                    MLogger.debug(log(LOG_KIND_PDB_MAIN,
                        "[Receiver][DEBUG] getName <reflection mName> ClassNotFoundException"));
                }
            }
            return name;
        }
    }

    private class MountedDeviceInfo {
        final String mUuid;
        final String mName;
        @MediaKind final int mMediaKind;
        final String mMountPath;

        MountedDeviceInfo(String uuid, String name, @MediaKind int mediaKind, String mountPath) {
            this.mUuid = uuid;
            this.mName = name;
            this.mMediaKind = mediaKind;
            this.mMountPath = mountPath;
        }
    }

    class MainThreadExecutor implements Executor {
        @Override
        public void execute(@NonNull Runnable task) {
            if (Thread.currentThread() == Looper.getMainLooper().getThread()) {
                task.run();
            } else {
                mHandler.post(task);
            }
        }
    }
}
