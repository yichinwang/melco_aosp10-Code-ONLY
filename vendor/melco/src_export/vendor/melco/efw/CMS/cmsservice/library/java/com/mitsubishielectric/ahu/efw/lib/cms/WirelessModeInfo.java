/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.cms;

import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.WirelessSwitcherEvent.BT_ACTION_ERROR;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.WirelessSwitcherEvent.BT_ADAPTER_DISABLED;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.WirelessSwitcherEvent.BT_ADAPTER_ENABLED;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.WirelessSwitcherEvent.WIFI_ACTION_ERROR;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.WirelessSwitcherEvent.WIFI_ADAPTER_DISABLED;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.WirelessSwitcherEvent.WIFI_ADAPTER_ENABLED;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.WirelessSwitcherEvent.WIFI_AP_ACTION_ERROR;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.WirelessSwitcherEvent.WIFI_AP_DISABLED;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.WirelessSwitcherEvent.WIFI_AP_ENABLED;

import android.os.Parcel;
import android.os.Parcelable;
import android.support.annotation.NonNull;
import java.util.ArrayList;
import java.util.List;

/** Descriptor of wireless adapters' states. */
public class WirelessModeInfo implements Parcelable {

    /** Creator is required by Parcel for IPC. */
    public static final Parcelable.Creator<WirelessModeInfo> CREATOR = new Creator();

    private int mEnabled = WirelessMode.MODE_NONE.getMask();

    private int mPermissions = WirelessMode.MODE_NONE.getMask();

    /** Returns mask of enabled wireless adapters. */
    public int getEnabled() {
        return mEnabled;
    }

    /**
     * Sets bit set of enabled wireless adapters. Description of bits are stored in {@link
     * WirelessMode}.
     */
    public void setEnabled(int enabled) {
        mEnabled = enabled;
    }

    /** Returns bit set of WirelessMode with permitted to enable wireless adapters. */
    public int getPermissions() {
        return mPermissions;
    }

    /** Returns bit set of WirelessMode. */
    public void setPermissions(int permissions) {
        mPermissions = permissions;
    }

    /** @see Parcelable#describeContents() */
    @Override
    public int describeContents() {
        return 0;
    }

    /** @see Parcelable#writeToParcel(Parcel, int) */
    @Override
    public void writeToParcel(@NonNull Parcel p, int flags) {
        p.writeInt(mEnabled);
        p.writeInt(mPermissions);
    }

    /** Replace enable flags related to BT */
    public void replaceBtInfo(@NonNull WirelessModeInfo bt) {
        mEnabled &= ~WirelessMode.MODE_MASK_BT.getMask();
        mEnabled |= bt.getEnabled();

        mPermissions &= ~WirelessMode.MODE_MASK_BT.getMask();
        mPermissions |= bt.getPermissions();
    }

    public void replaceWifiInfo(@NonNull WirelessModeInfo wifi) {
        mEnabled &= ~WirelessMode.MODE_WIFI_ALL.getMask();
        mEnabled |= wifi.getEnabled();

        mPermissions &= ~WirelessMode.MODE_WIFI_ALL.getMask();
        mPermissions |= wifi.getPermissions();
    }

    @Override
    @NonNull
    public String toString() {
        return "WMI[e:" + mEnabled + ",p:" + mPermissions + "]";
    }

    /** Creator for WirelessModeInfo is required for IPC via Binder. */
    public static final class Creator implements Parcelable.Creator<WirelessModeInfo> {

        @Override
        @NonNull
        public WirelessModeInfo createFromParcel(@NonNull Parcel p) {
            WirelessModeInfo result = new WirelessModeInfo();
            result.setEnabled(p.readInt());
            result.setPermissions(p.readInt());
            return result;
        }

        @Override
        @NonNull
        public WirelessModeInfo[] newArray(int size) {
            return new WirelessModeInfo[size];
        }
    }

    /** Descriptors of wireless modes */
    public enum WirelessMode {
        MODE_NONE(0x0000, -1, -1, -1),
        MODE_WIFI_AP(0x0001, WIFI_AP_ENABLED, WIFI_AP_DISABLED, WIFI_AP_ACTION_ERROR),
        MODE_WIFI_STA(0x0002, WIFI_ADAPTER_ENABLED, WIFI_ADAPTER_DISABLED, WIFI_ACTION_ERROR),
        MODE_WIFI_DIRECT(0x0004),
        MODE_WIFI_ALL(MODE_WIFI_AP.mMask | MODE_WIFI_STA.mMask | MODE_WIFI_DIRECT.mMask),
        MODE_BT_ALL(0x8000, BT_ADAPTER_ENABLED, BT_ADAPTER_DISABLED, BT_ACTION_ERROR),
        MODE_MASK_BT(0xFF00),
        MODE_ALL(MODE_BT_ALL.mMask | MODE_WIFI_ALL.mMask);

        private final int mMask;
        private final int mEnabled;
        private final int mDisabled;
        private final int mFailed;

        WirelessMode(int mask) {
            this(mask, -1, -1, -1);
        }

        WirelessMode(int mask, int enabled, int disabled, int failed) {
            mMask = mask;
            mEnabled = enabled;
            mDisabled = disabled;
            mFailed = failed;
        }

        /** Returns integer bit mask representation of WirelessMode */
        public int getMask() {
            return mMask;
        }

        /** Returns {@link Constants.WirelessSwitcherEvent} representation for enabled event */
        public int getEnabled() {
            return mEnabled;
        }

        /** Returns {@link Constants.WirelessSwitcherEvent} representation for disabled event */
        public int getDisabled() {
            return mDisabled;
        }

        /** Returns {@link Constants.WirelessSwitcherEvent} representation for failed event */
        public int getFailed() {
            return mFailed;
        }

        /** Transforms integer bit mask to WirelessMode list */
        @NonNull
        public static List<WirelessMode> getModes(int mask) {
            List<WirelessMode> result = new ArrayList<>();

            WirelessMode[] modes = {
                MODE_WIFI_AP,
                MODE_WIFI_STA,
                // wi-fi direct will be added in the next release
                // MODE_WIFI_DIRECT,
                MODE_BT_ALL
            };
            for (WirelessMode mode : modes) {
                if ((mode.getMask() & mask) != 0) {
                    result.add(mode);
                }
            }
            return result;
        }
    }
}
