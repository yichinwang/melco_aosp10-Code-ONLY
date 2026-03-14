/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager;

import androidx.annotation.NonNull;

import java.io.Serializable;
import java.util.Objects;

/**
 * Provide information on a Storage.
 */
public class StorageVolumeInfo {
    private final Id mId;
    private final int mMediaKind;
    private final String mName;
    private final String mMountPath;
    private final String mPortNo;
    private final String mSerialNo;

    /**
     * Constructor.
     *
     * @param volumeId   ID of the volume.
     * @param mediaKind  Media kind of the volume.
     * @param volumeName Name of the volume.
     * @param mountPath  Mount path of the volume.
     * @param portNo     Port Number of the volume.
     * @param serialNo   Serial Number of the volume.
     */
    StorageVolumeInfo(
        @NonNull StorageVolumeInfo.Id volumeId,
        @MediaKind int mediaKind,
        @NonNull String volumeName,
        @NonNull String mountPath,
        @NonNull String portNo,
        @NonNull String serialNo) {
        mId = volumeId;
        mMediaKind = mediaKind;
        mName = volumeName;
        mMountPath = mountPath;
        mPortNo = portNo;
        mSerialNo = serialNo;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        StorageVolumeInfo that = (StorageVolumeInfo) o;
        return Objects.equals(mId, that.mId);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public int hashCode() {
        return Objects.hash(mId);
    }

    /**
     * Return ID.
     *
     * <p class="japanese">IDを返却する。
     *
     * @return ID. Not {@code null}. <span class="japanese">(ID。非{@code null}。)</span>
     */
    public @NonNull Id getId() {
        return mId;
    }

    /**
     * Return media class.
     *
     * <p class="japanese">メディア種別を返却する。
     *
     * @return media class. <span class="japanese">(メディア種別)。</span>
     *     <table border="1" cellspacing="0" cellpadding="5" bordercolor="#000000" style="border-collapse: collapse">
     *     <tr><th>{@link MediaKind}<th>Explanation  <span class="japanese">(説明)</span></th></tr>
     *     <tr><td>{@link MediaKind#USB}</td><td>USB  <span class="japanese">(USB)</span></td></tr>
     *     </table>
     */
    public @MediaKind int getMediaKind() {
        return mMediaKind;
    }

    /**
     * Return Volume name.
     *
     * <p class="japanese">Volume名称を返却する。
     *
     * @return Volume name. Not {@code null}. <span class="japanese">(Volume名称。非{@code null}。)</span>
     */
    public @NonNull String getName() {
        return mName;
    }

    /**
     * Return mount path.
     *
     * @return mount path
     */
    @NonNull String getMountPath() {
        return mMountPath;
    }

    /**
     * Return the port number of the device.
     *
     * @return port number of the device
     */
    public String getPortNo() {
        return mPortNo;
    }

    /**
     * Return the serial number of the device.
     *
     * @return serial number of the device
     */
    public String getSerialNo() {
        return mSerialNo;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String toString() {
        return "StorageVolumeInfo{"
            + "mId=" + mId
            + ", mMediaKind=" + mMediaKind
            + ", mName='" + mName + '\''
            + ", mMountPath='" + mMountPath + '\''
            + ", mPortNo='" + mPortNo + '\''
            + ", mSerialNo='" + mSerialNo + '\''
            + '}';
    }

    /**
     * ID that uniquely identifies the StorageVolume.
     *
     * <p class="japanese">StorageVolumeを一意に識別するID。
     */
    public static class Id implements Serializable {
        /**
         * Serial version UID.
         *
         * <p class="japanese">シリアルバージョンUID
         */
        private static final long serialVersionUID = 1L;
        private String mUuid;

        /**
         * Constructor.<br>
         *
         * <p>コンストラクタ<br></p>
         *
         * @param uuid UUID
         */
        Id(String uuid) {
            mUuid = uuid;
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public String toString() {
            return "Id{"
                + "mUuid='" + mUuid + '\''
                + '}';
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public boolean equals(Object o) {
            if (this == o) {
                return true;
            }
            if (o == null || getClass() != o.getClass()) {
                return false;
            }

            Id id = (Id) o;

            return mUuid.equals(id.mUuid);
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public int hashCode() {
            return mUuid.hashCode();
        }

        /**
         * Aquire UUID.<br>
         *
         * <p>UUIDを取得する<br></p>
         *
         * @return uuid
         */
        public String getUuid() {
            return mUuid;
        }
    }
}
