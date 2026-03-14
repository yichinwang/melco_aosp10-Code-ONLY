/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.cms;

import android.os.Parcel;
import android.os.Parcelable;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.util.ArrayMap;
import android.util.ArraySet;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentSkipListSet;

/** Implementation of DeviceInformation.aidl */
public class DeviceInformation implements Parcelable {

    /** Supported capabilities */
    public static final class DeviceCapability {

        /** Invalid capability */
        public static final String CAP_INVALID = "invalid_flag";

        /** The device can be used CarPlay */
        public static final String CAP_CARPLAY = "carplay";

        /** The device can be used Android Auto */
        public static final String CAP_ANDROIDAUTO = "android_auto";

        /** The device can be used CarLife */
        public static final String CAP_CARLIFE = "carlife";

        /** The device is Apple iPod */
        public static final String CAP_USB_IPOD = "usb_ipod";

        /** The device can be used CarPlay over wifi */
        public static final String CAP_WIFI_CARPLAY = "wifi_CP";

        /** The device can be used Android auto over wifi */
        public static final String CAP_WIFI_ANDROIDAUTO = "wifi_AA";

        /** The device can be used CarLife over wifi */
        public static final String CAP_WIFI_CARLIFE = "wifi_CL";

        /** The device can be DND */
        public static final String CAP_BT_PHONE_DND = "bt_phone_dnd";

        /** The device can be connected by HFP profile */
        public static final String CAP_BT_PHONE = "bt_phone";

        /** The device can be connected by A2DP profile */
        public static final String CAP_BT_AUDIO = "bt_audio";

        /** The device can be provided WiFi AccesPoint */
        public static final String CAP_WIFI_AP = "wifi_ap";

        /** The device can run MTP connection */
        public static final String CAP_MTP = "mtp";

        /** Get the full list signatures of projection capabilities */
        @NonNull
        public static List<String> getProjectionCapabilities() {
            return Arrays.asList(
                    DeviceCapability.CAP_CARPLAY,
                    DeviceCapability.CAP_WIFI_CARPLAY,
                    DeviceCapability.CAP_ANDROIDAUTO,
                    DeviceCapability.CAP_WIFI_ANDROIDAUTO,
                    DeviceCapability.CAP_USB_IPOD,
                    DeviceCapability.CAP_CARLIFE,
                    DeviceCapability.CAP_WIFI_CARLIFE);
        }

        /** Get the full list signatures of wireless projection capabilities */
        @NonNull
        public static List<String> getWirelessProjectionCapabilities() {
            return Arrays.asList(
                    DeviceCapability.CAP_WIFI_CARPLAY,
                    DeviceCapability.CAP_WIFI_ANDROIDAUTO,
                    DeviceCapability.CAP_WIFI_CARLIFE);
        }

        /** Get the USB projection capabilities */
        @NonNull
        public static List<String> getUsbProjectionCapabilities() {
            return Arrays.asList(
                    DeviceCapability.CAP_CARPLAY,
                    DeviceCapability.CAP_ANDROIDAUTO,
                    DeviceCapability.CAP_USB_IPOD,
                    DeviceCapability.CAP_MTP,
                    DeviceCapability.CAP_CARLIFE);
        }

        /** The full list signatures of capability */
        @NonNull
        public static final Collection<String> ALL_CAPABILITIES =
                Collections.unmodifiableCollection(
                        Arrays.asList(
                                CAP_INVALID,
                                CAP_CARPLAY,
                                CAP_ANDROIDAUTO,
                                CAP_CARLIFE,
                                CAP_WIFI_CARPLAY,
                                CAP_WIFI_ANDROIDAUTO,
                                CAP_WIFI_CARLIFE,
                                CAP_BT_PHONE_DND,
                                CAP_BT_PHONE,
                                CAP_BT_AUDIO,
                                CAP_WIFI_AP,
                                CAP_USB_IPOD,
                                CAP_MTP));

        private DeviceCapability() {}
    }

    /** Capability States */
    public static final class DeviceCapabilityState {

        /**
         * Device capability state - absent mapping for dmm link status need a value not
         * intersecting with other states
         */
        public static final int INVALID_LINKSTATUS = -1;

        /** Device capability state DISACTIVE */
        public static final int DISACTIVE = 0x0;

        /** Device capability state STANDBY */
        public static final int STANDBY = 0x1;

        /** Device capability state ACTIVE */
        public static final int ACTIVE = 0x2;

        /** Device capability state DISPOSING */
        public static final int DISPOSING = 0x4;

        /** Device capability states mask */
        public static final int ALL_AVAILABLE_STATES = STANDBY | ACTIVE | DISPOSING;

        /**
         * Check does value contain available bits for capability state. Unknown bits are ignored.
         */
        public static boolean isAvailableState(int state) {
            return (state & ALL_AVAILABLE_STATES) != 0 || state == 0;
        }

        private DeviceCapabilityState() {}
    }

    /** Device ID */
    private int mId;

    /** Device type */
    private int mType;

    /** Device name */
    private String mName;

    /** Current state in state transition table. */
    private String mState = "";

    /** Device available capabilities (class DeviceCapability) */
    private final Set<String> mCapabilities = new ConcurrentSkipListSet<>();

    /** Map DeviceCapability to DeviceCapabilityState */
    private final Map<String, Integer> mCapState = new ConcurrentHashMap<>();

    /** Extra data storage */
    private final Map<String, String> mExtraData = new ConcurrentHashMap<>();

    /** Connected devices storage */
    private final Set<String> mConnected = new ConcurrentSkipListSet<>();

    /** Last active capability */
    private String mLastActiveCapability = DeviceCapability.CAP_INVALID;

    public DeviceInformation() {}

    public DeviceInformation(int id) {
        mId = id;
    }

    /** Partial copy of DeviceInformation */
    public DeviceInformation(@NonNull DeviceInformation di) {
        mId = di.mId;
        mState = di.mState;
        mCapabilities.addAll(di.mCapabilities);
        mCapState.putAll(di.mCapState);
        mExtraData.putAll(di.mExtraData);
        mConnected.addAll(di.mConnected);
    }

    private DeviceInformation(@NonNull Parcel in) {
        this(in.readInt());
        mType = in.readInt();
        mName = in.readString();
        mLastActiveCapability = in.readString();
        readSet(mCapabilities, in);
        in.readMap(mCapState, Thread.currentThread().getContextClassLoader());
        in.readMap(mExtraData, Thread.currentThread().getContextClassLoader());
        readSet(mConnected, in);
    }

    @NonNull
    public String toString() {
        String str =
                "id="
                        + mId
                        + ",s="
                        + getShortState()
                        + ",n="
                        + mName
                        + ",c="
                        + mCapabilities
                        + ",st="
                        + mCapState
                        + ",conn="
                        + mConnected;
        return "Dev[" + str + "]";
    }

    @NonNull
    private String getShortState() {
        StringBuilder result = new StringBuilder();
        if (mState != null) {
            String[] words = mState.split("_");
            for (String w : words) {
                if (w.length() > 0) {
                    result.append(w.charAt(0));
                }
            }
        }

        return result.toString();
    }

    private void readSet(@NonNull Set<String> set, @NonNull Parcel in) {
        int size = in.readInt();
        set.clear();
        for (int i = 0; i < size; ++i) {
            set.add(in.readString());
        }
    }

    private void writeSet(@NonNull Set<String> set, @NonNull Parcel dest) {
        Set<String> copy = new ArraySet<>();
        copy.addAll(set);

        dest.writeInt(copy.size());
        for (String cap : copy) {
            dest.writeString(cap);
        }
    }

    private <K, V> void writeMap(@NonNull Map<K, V> map, @NonNull Parcel dest) {
        Map<K, V> copy = new ArrayMap<>();
        copy.putAll(map);

        dest.writeMap(copy);
    }

    /**
     * Get Device ID
     *
     * @return device id value
     */
    public int getId() {
        return mId;
    }

    /**
     * Get device type
     *
     * @return int descriptor of device type
     */
    public int getType() {
        return mType;
    }

    /**
     * Get device symbolic name
     *
     * @return device name
     */
    @NonNull
    public String getName() {
        return mName != null ? mName : "";
    }

    /**
     * Get device available capabilities
     *
     * @return Set with string capabilities
     */
    @NonNull
    public Set<String> getCapabilities() {
        return Collections.unmodifiableSet(mCapabilities);
    }

    /**
     * Get device capabilities states map
     *
     * @return Map DeviceCapability to DeviceCapabilityState
     */
    @NonNull
    public Map<String, Integer> getCapabilityStatus() {
        return mCapState;
    }

    /**
     * Get DeviceCapabilityState for DeviceCapability
     *
     * @return State
     */
    public int getCapabilityState(@Nullable String cap) {
        return mCapState.getOrDefault(cap, DeviceCapabilityState.DISACTIVE);
    }

    @NonNull
    private Set<String> getCurrentCapabilitiesByState(int state) {
        ArraySet<String> result = new ArraySet<>();
        for (Map.Entry<String, Integer> entry : mCapState.entrySet()) {
            if (entry.getValue() == state) {
                result.add(entry.getKey());
            }
        }
        return result;
    }

    /**
     * Get device active capabilities
     *
     * @return Set with active Device Capabilities
     */
    @NonNull
    public Set<String> getActiveCapabilities() {
        return getCurrentCapabilitiesByState(DeviceCapabilityState.ACTIVE);
    }

    /**
     * Get device disposing capabilities
     *
     * @return Set with disposing Device Capabilities
     */
    @NonNull
    public Set<String> getDisposingCapabilities() {
        return getCurrentCapabilitiesByState(DeviceCapabilityState.DISPOSING);
    }

    /**
     * @param cap is a Capability name to set. See {@link DeviceCapability}
     * @param state is a state value for capability. See {@link DeviceCapabilityState}
     */
    public void setCapabilityState(@Nullable String cap, int state) {
        if (state == DeviceCapabilityState.DISACTIVE) {
            mCapState.remove(cap);
        } else {
            mCapState.put(cap, state);
        }
    }

    public boolean setCapability(@NonNull String key) {
        return mCapabilities.add(key);
    }

    public boolean unsetCapability(@NonNull String key) {
        return mCapabilities.remove(key);
    }

    /** Returns device extra information */
    @Nullable
    public String getExtraData(@NonNull String key) {
        return mExtraData.get(key);
    }

    public boolean getFlag(@NonNull String key) {
        return Boolean.parseBoolean(mExtraData.get(key));
    }

    public void setExtraData(@NonNull String key, @Nullable String value) {
        if (value == null) {
            mExtraData.remove(key);
        } else {
            mExtraData.put(key, value);
        }
    }

    /** Returns last active capability */
    @NonNull
    public String getLastActiveCapability() {
        return mLastActiveCapability;
    }

    /** Set last active capability */
    public void setLastActiveCapability(@Nullable String lastActiveCap) {
        mLastActiveCapability =
                lastActiveCap == null ? DeviceCapability.CAP_INVALID : lastActiveCap;
    }

    public void merge(@NonNull DeviceInformation info) {
        mConnected.addAll(info.mConnected);
        mCapabilities.addAll(info.mCapabilities);
        for (Map.Entry<String, Integer> capSt : info.mCapState.entrySet()) {
            Integer stateToMerge = capSt.getValue();
            if (DeviceCapabilityState.isAvailableState(stateToMerge)) {
                Integer currentState = mCapState.getOrDefault(capSt.getKey(), stateToMerge);
                mCapState.put(capSt.getKey(), Math.max(currentState, stateToMerge));
            }
        }
        mExtraData.putAll(info.mExtraData);
    }

    public void setId(int id) {
        mId = id;
    }

    public void setType(int type) {
        mType = type;
    }

    public void setName(@NonNull String name) {
        mName = name;
    }

    /** Returns current state in transition table. */
    @NonNull
    public String getState() {
        return mState;
    }

    /** Sets new state in transition table. */
    public void setState(@NonNull String newState) {
        mState = newState;
    }

    /** Returns active connection types for device */
    @NonNull
    public Set<String> getConnected() {
        return Collections.unmodifiableSet(mConnected);
    }

    /** Sets (change state to connected) specific connection */
    public void setConnected(@NonNull String connectionMethod) {
        mConnected.add(connectionMethod);
    }

    /** Drops (change state to disconnected) specific connection */
    public void unsetConnected(@NonNull String connectionMethod) {
        mConnected.remove(connectionMethod);
    }

    @NonNull
    public Map<String, String> getExtraData() {
        return Collections.unmodifiableMap(mExtraData);
    }

    /** @see Parcelable#describeContents() */
    @Override
    public int describeContents() {
        return 0;
    }

    /** @see Parcelable#writeToParcel(Parcel, int) */
    @Override
    public void writeToParcel(@NonNull Parcel dest, int flags) {
        dest.writeInt(getId());
        dest.writeInt(getType());
        dest.writeString(getName());
        dest.writeString(getLastActiveCapability());
        writeSet(mCapabilities, dest);
        writeMap(mCapState, dest);
        writeMap(mExtraData, dest);
        writeSet(mConnected, dest);
    }

    /**
     * Creator used as factory for restoring DeviceInformation from Parcel
     *
     * <p>This field must be override if class is an implementation of parcelable and used in aidl
     * interfaces
     */
    public static final Parcelable.Creator<DeviceInformation> CREATOR =
            new Parcelable.Creator<DeviceInformation>() {
                @NonNull
                public DeviceInformation createFromParcel(@NonNull Parcel in) {
                    return new DeviceInformation(in);
                }

                @NonNull
                public DeviceInformation[] newArray(int size) {
                    return new DeviceInformation[size];
                }
            };
}
