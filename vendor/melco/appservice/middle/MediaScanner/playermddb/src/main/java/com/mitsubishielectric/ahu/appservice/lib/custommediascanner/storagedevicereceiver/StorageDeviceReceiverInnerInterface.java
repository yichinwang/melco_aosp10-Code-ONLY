/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.lib.custommediascanner.storagedevicereceiver;

import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager.MediaKind;

/**
 * StorageDeviceReceiver Interface for ONLY MDDBPlayer.
 *
 * <p class="japanese">MDDBPlayerのみが利用するStorageDeviceReceiverのインタフェース。
 */
public interface StorageDeviceReceiverInnerInterface {
    /**
     * 配信登録を行う. <br>
     * このメソッドを呼出時、マウント済みのデバイスの通知を行う. <br>
     *
     * @param listener 配信先.非{@code null}.
     * @throws NullPointerException {@code listener}が{@code null}の場合
     */
    void subscribeMountListener(MountListener listener);

    /**
     * 配信停止を行う. <br>
     *
     * @param listener 配信先.非{@code null}.
     * @throws NullPointerException {@code listener}が{@code null}の場合
     */
    void unsubscribeMountListener(MountListener listener);

    /**
     * Interface to notify a new volume is mounted.
     *
     * <p><b>Do not call this from others than MDDBPlayer.</b>
     *
     * <p class="japanese">MDDBPlayer以外からの呼び出しを禁じる。
     */
    interface MountListener {
        /**
         * 指定Volumeがマウントしたことを通知する.<br>
         * Intent(ACTION_MEDIA_MOUNTED)により通知されるVolumeが対象.<br>
         * uuidの取得に失敗した場合は通知しない.<br>
         *
         * @param uuid      VolumeのUUID.非{@code null}.
         * @param name      Volumeの名称.非{@code null}.
         * @param kind      Volumeの種別.非{@code null}.
         * @param mountPath Volumeのマウントパス.非{@code null}.
         * @param portNo     Volumeのポート番号.非{@code null}.
         * @param serialNo  Volumeのシリアル番号.非{@code null}.
         */
        void onMounted(
                String uuid,
                String name,
                @MediaKind int kind,
                String mountPath,
                String portNo,
                String serialNo
        );

        /**
         * 指定Volumeがアンマウントしたことを通知する.<br>
         * Intent(ACTION_MEDIA_EJECTED)により通知されるVolumeが対象.<br>
         * uuidの取得に失敗した場合は通知しない.<br>
         *
         * @param uuid アンマウントVolumeのID.非{@code null}.
         * @param kind Volumeの種別.非{@code null}.
         */
        void onUnmounted(String uuid, @MediaKind int kind);
    }
}
