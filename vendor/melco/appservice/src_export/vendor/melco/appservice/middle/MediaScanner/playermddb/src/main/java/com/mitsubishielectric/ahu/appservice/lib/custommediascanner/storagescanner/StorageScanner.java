/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.lib.custommediascanner.storagescanner;

import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager.StorageVolumeInfo;

/**
 * Scan execution module.
 *
 * <p class="japanese">スキャン実施モジュール
 */
public interface StorageScanner {

    /**
     * Set current viewing StorageVolume.
     *
     * <p class="japanese">現在視聴中のStorageVolumeを設定する。
     *
     * <p>This information is used by Scan priority.
     *
     * <p class="japanese">この情報はScanの優先順位に利用される。
     *
     * @param volumeId Viewing StorageVolume ID. Not {@code null}.
     *                 <font color="#aaaaaa">(視聴中のStorageVolumeのID。非{@code null}。)</font>
     */
    void setCurrentPlayingStorageVolume(StorageVolumeInfo.Id volumeId);
}
