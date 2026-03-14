/**
 * COPYRIGHT (C) 2018-2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
/**
 * Copyright (C) 2018 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.mitsubishielectric.ahu.appservice.broadcastradioservice.hal;

import android.annotation.NonNull;
import android.annotation.Nullable;
import android.os.IBinder;
import android.os.RemoteException;
import android.os.DeadObjectException;
import android.os.DeadSystemException;

import com.android.internal.annotations.GuardedBy;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;

import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.*;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.proxy.logdog.*;
import com.mitsubishielectric.ahu.appservice.broadcastradioservice.hal.proxy.logdog.*;

/**
 * IRadioCloseHandleの実装部
 * <p>
 * HALから割り込みを受信してFWに割り込みを通知するためのクラス<BR>
 * 上位より渡されたリスナーはこのクラスのメソッドに渡される
 */
public class RadioAnnouncementTransporter extends IRadioCloseHandle.Stub {

    /**
     * 排他オブジェクト
     */
    private final Object mLock = new Object();

    /**
     * 通知を行うlistener
     */
    @NonNull private final IRadioAnnouncementListener mListener;
    private final IBinder.DeathRecipient mDeathRecipient = new DeathRecipient();

    @GuardedBy("mLock")
    private final Collection<AnnouncementWatcher> mAnnouncementWatchers = new ArrayList<>();

    @GuardedBy("mLock")
    private boolean mIsClosed = false;

    /**
     * コンストラクタ
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-RadioAnnouncementTransporter-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-RadioAnnouncementTransporter-RadioAnnouncementTransporter-V01#
     * @param listener  [in] 通知を行うlistener
     * @todo VerificationRequiredFrameworkApi<BR>
     * Hide APIであるRemoteExceptionクラスのrethrowFromSystemServerの処理を移植しています。<BR>
     * そのためAndroidのOSバージョンアップ時に該当APIの処理が更新されている場合は同等の処理をこのAPIでも実装するか検証が必要です。
     */
    public RadioAnnouncementTransporter(@NonNull IRadioAnnouncementListener listener) {
        mListener = Objects.requireNonNull(listener);
        try {
            listener.asBinder().linkToDeath(mDeathRecipient, 0);
        } catch (RemoteException ex) {
            CyclicLogCommon.extendedFrameworkApiErrorRoute(LogConstId.LOGID_FUNC_HAL_RADIOANNOUNCEMENTTRANSPORTER_CONSTRUCTOR, 0);
            if (ex instanceof DeadObjectException) {
                throw new RuntimeException(new DeadSystemException());
            } else {
                throw new RuntimeException(ex);
            }
        }
    }

    /**
     * HALから割り込みを受け取り、AnnouncementAggregatorに通知するためのクラス
     */
    private class AnnouncementWatcher extends IRadioAnnouncementListener.Stub {
        private @Nullable IRadioCloseHandle mCloseHandle;
        public @NonNull List<RadioAnnouncement> currentList = new ArrayList<>();

        /**
         * Announcementの更新通知
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioAnnouncementTransporter-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioAnnouncementTransporter-Stub-onAnnouncementUpdated-V01#
         * @param active    [in] 有効なAnnouncement
         */
        public void onAnnouncementUpdated(List<RadioAnnouncement> active) {
            currentList = Objects.requireNonNull(active);
            CyclicLogRadioAnnouncementTransporter.onAnnouncementUpdatedForWatcher(active);
            RadioAnnouncementTransporter.this.onAnnouncementUpdated();
        }

        /**
         * ハンドルのクローズ
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioAnnouncementTransporter-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioAnnouncementTransporter-Stub-setCloseHandle-V01#
         * @param closeHandle   [in] クローズするハンドル
         */
        public void setCloseHandle(@NonNull IRadioCloseHandle closeHandle) {
            CyclicLogRadioAnnouncementTransporter.setCloseHandleForWatcher();
            mCloseHandle = Objects.requireNonNull(closeHandle);
        }

        /**
         * AnnouncementWatcherのクローズ
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioAnnouncementTransporter-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioAnnouncementTransporter-Stub-close-V01#
         */
        public void close() throws RemoteException {
            if (mCloseHandle != null) {
                CyclicLogRadioAnnouncementTransporter.closeForWatcher();
                mCloseHandle.close();
            }
        }
    }

    /**
     * 上位より渡されたlistenerとの関連を断ち切るためのクラス
     */
    private class DeathRecipient implements IBinder.DeathRecipient {
        /**
         * Binderの破棄
         * <p>
         * Local Trace tag #SWUD-IF-RAD-FW-RadioAnnouncementTransporter-V01#
         * <p>
         * Trace tag #SRC-IF-RAD-RadioAnnouncementTransporter-Stub-binderDied-V01#
         */
        public void binderDied() {
            try {
                CyclicLogRadioAnnouncementTransporter.binderDied();
                close();
            } catch (RemoteException ex) {
                // NOP
            }
        }
    }

    /**
     * 割り込み通知
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-RadioAnnouncementTransporter-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-RadioAnnouncementTransporter-onAnnouncementUpdated-V01#
     * <p>
     * 登録されているlistenerに割り込みを通知する
     */
    private void onAnnouncementUpdated() {
        synchronized (mLock) {
            if (mIsClosed) {
                LogUtil.HwLog.e(LogUtil.RADIO_LOG_ID_HAL_RADIO_ANNOUNCEMENT, "Announcement aggregator is closed, it shouldn't receive callbacks");
                CyclicLogCommon.extendedFrameworkApiErrorRoute(LogConstId.LOGID_FUNC_HAL_RADIOANNOUNCEMENTTRANSPORTER_WATCHER_ONANNOUNCEMENTUPDATED, 0);
                return;
            }
            List<RadioAnnouncement> combined = new ArrayList<>();
            for (AnnouncementWatcher watcher : mAnnouncementWatchers) {
                combined.addAll(watcher.currentList);
            }
            CyclicLogRadioAnnouncementTransporter.onAnnouncementUpdated();
            TunerCallback.dispatch(() -> mListener.onAnnouncementUpdated(combined));
        }
    }

    /**
     * 許可する割り込み種別を設定
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-RadioAnnouncementTransporter-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-RadioAnnouncementTransporter-watchRadioTunerModule-V01#
     * @param module        [in] 登録を行うRadioTunerModule
     * @param enabledTypes  [in] 有効にする種別
     */
    public void watchRadioTunerModule(@NonNull RadioTunerModule module, @NonNull int[] enabledTypes) {
        synchronized (mLock) {
            if (mIsClosed) {
                throw new IllegalStateException();
            }

            AnnouncementWatcher watcher = new AnnouncementWatcher();
            IRadioCloseHandle closeHandle;
            try {
                RadioManager.ModuleProperties properties = module.getProperties();
                if(properties != null) {
                    CyclicLogRadioAnnouncementTransporter.watchRadioTunerModule(properties, enabledTypes);
                }
                closeHandle = module.setAnnouncementListener(enabledTypes, watcher);
            } catch (RemoteException ex) {
                LogUtil.HwLog.e(LogUtil.RADIO_LOG_ID_HAL_RADIO_ANNOUNCEMENT, "Failed to add announcement listener:" + ex);
                CyclicLogCommon.extendedFrameworkApiErrorRoute(LogConstId.LOGID_FUNC_HAL_RADIOANNOUNCEMENTTRANSPORTER_WATCHRADIOTUNERMODULE, 0);
                return;
            }
            watcher.setCloseHandle(closeHandle);
            mAnnouncementWatchers.add(watcher);
        }
    }

    /**
     * 割り込み許可の終了
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-RadioAnnouncementTransporter-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-RadioAnnouncementTransporter-close-V01#
     */
    @Override
    public void close() throws RemoteException {
        synchronized (mLock) {
            if (mIsClosed) {
                return;
            }
            CyclicLogRadioAnnouncementTransporter.close();
            mIsClosed = true;

            mListener.asBinder().unlinkToDeath(mDeathRecipient, 0);

            for (AnnouncementWatcher watcher : mAnnouncementWatchers) {
                watcher.close();
            }
            mAnnouncementWatchers.clear();
        }
    }
}
