/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.cms;

import android.os.Parcel;
import android.os.Parcelable;
import android.support.annotation.NonNull;

public class WifiModeInfo implements Parcelable {

    public static final Creator<WifiModeInfo> CREATOR = new SwitchWirelessInfoCreator();

    public static final int ALL_FLAGS = 0xFF00;
    public static final int FLAG_WIFI_AP = 0x0100;
    public static final int FLAG_WIFI_STA = 0x0200;
    public static final int FLAG_BT = 0x8000;

    private int mPermMask;
    private int mPermStates;
    private int mAdapterMask;
    private int mAdapterStates;

    /**
     * Initializes info with mask of required wireless permissions and states of adapters.
     *
     * <p>Possible permissions: {@link #FLAG_WIFI_AP}, {@link #FLAG_WIFI_STA}, {@link #FLAG_BT},
     * {@link #ALL_FLAGS}
     *
     * <p>Possible states: {@link #FLAG_WIFI_AP}, {@link #FLAG_WIFI_STA}, {@link #FLAG_BT}, {@link
     * #ALL_FLAGS}
     *
     * <pre>
     *   // permissionsMask is a mask of permissions which shall to be changed: BT, Wi-Fi AP and
     *   // Wi-Fi STA shall be ignored.
     *   int permissionsMask = WifiModeInfo.FLAG_BT | WifiModeInfo.FLAG_WIFI_AP;
     *
     *   // permissionsStates is a bitmask with required states of permissions:
     *   // 1) BT shall be allowed
     *   // 2) Wi-Fi AP shall not be allowed
     *   // 3) Wi-Fi STA will be ignored
     *   int permissionsStates = WifiModeInfo.FLAG_BT;
     *
     *   // adaptersMask is a mask of related adapters for current info:
     *   // 1) BT shall be applicable
     *   // 2) Wi-Fi AP shall be applicable
     *   // 3) Wi-Fi SAP shall be ignored
     *   int adaptersMask = WifiModeInfo.FLAG_BT | WifiModeInfo.FLAG_WIFI_AP;
     *
     *   // adaptersStates is a bitmask with required states of wireless adapters:
     *   // 1) BT shall be enabled
     *   // 2) Wi-Fi AP shall be disabled
     *   // 3) Wi-Fi STA shall not be changed
     *   int adaptersStates = WifiModeInfo.FLAG_BT | WifiModeInfo.FLAG_WIFI_AP;
     *
     *   WifiModeInfo info = new WifiModeInfo()
     *       .replacePermissions(permissionMask, permissionStates)
     *       .replaceAdapters(adaptersMask, adaptersStates);
     *
     *   cms.switchWireless(info); // as result CMS shall:
     *   // 1) set permission for BT
     *   // 2) unset permission for Wi-Fi AP
     *   // 3) enable BT adapter
     *   // 4) disable Wi-Fi AP
     * </pre>
     *
     * @param permMask is a mask of applicable permissions which ConnectionManagementService shall
     *     change.
     * @param permStates is a required states of permissions.
     * @param adapterMask is a mask of applicable states of wireless adapters which
     *     ConnectionManagementService shall change.
     * @param adapterStates is a required states of wireless adapters.
     */
    public WifiModeInfo(int permMask, int permStates, int adapterMask, int adapterStates) {
        mPermMask = permMask;
        mPermStates = permStates;
        mAdapterMask = adapterMask;
        mAdapterStates = adapterStates;
    }

    /** Replaces current state of permissions mask and flag. */
    @NonNull
    public WifiModeInfo replacePermissions(int permMask, int permStates) {
        mPermMask = permMask;
        mPermStates = permStates;
        return this;
    }

    /** Replaces current state of adapters states mask and flag. */
    @NonNull
    public WifiModeInfo replaceAdapters(int adaptersMask, int adaptersStates) {
        mAdapterMask = adaptersMask;
        mAdapterStates = adaptersStates;
        return this;
    }

    /** Returns permissions flags which represents states of permissions. */
    public int getPermissionsStates() {
        return mPermStates;
    }

    /** Returns permissions mask with states which are available in current info. */
    public int getPermissionsMask() {
        return mPermMask;
    }

    /** Returns states flags which represents states of wireless adapters. */
    public int getAdaptersStates() {
        return mAdapterStates;
    }

    /** Returns states mask which states which are available in current info. */
    public int getAdaptersMask() {
        return mAdapterMask;
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(@NonNull Parcel out, int flags) {
        out.writeInt(mPermMask);
        out.writeInt(mPermStates);
        out.writeInt(mAdapterMask);
        out.writeInt(mAdapterStates);
    }

    public static class SwitchWirelessInfoCreator implements Creator<WifiModeInfo> {
        @Override
        @NonNull
        public WifiModeInfo createFromParcel(@NonNull Parcel in) {
            return new WifiModeInfo(in.readInt(), in.readInt(), in.readInt(), in.readInt());
        }

        @Override
        @NonNull
        public WifiModeInfo[] newArray(int size) {
            return new WifiModeInfo[size];
        }
    }

    @Override
    @NonNull
    public String toString() {
        return "[pm: "
                + mPermMask
                + ", ps: "
                + mPermStates
                + ", am: "
                + mAdapterMask
                + ", as: "
                + mAdapterStates
                + "]";
    }
}
