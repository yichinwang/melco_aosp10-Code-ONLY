/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.cms.usbmanager;

import android.os.Parcel;
import android.os.Parcelable;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.util.ArrayMap;
import java.util.Map;

/**
 * Descriptor of the MediaHub. Store the following data: 1) USB location<br>
 * 2) USB group<br>
 * 3) USB group mode<br>
 * 4) USB port<br>
 * <code>
 * MediaHubDescriptor descriptor = getSupportedMediaHubDescriptor();
 * String path = getMediaHubPathInSysFs();
 * if (descriptor.checkPath(path)) {
 *     // descriptor is applicable and stored data can be used
 * }
 *
 * </code>
 */
public class MediaHubDescriptor implements Parcelable {

    private final String mPathEntryMatcher;

    private final int mVid;

    private final int mPid;

    private final Usb mUsb;

    private final Location mLocation;

    private int mPort = -1;

    private GroupMode mGroupMode;

    public MediaHubDescriptor(
            @Nullable String pathEntryMatcher,
            @NonNull Usb usb,
            @NonNull Location location,
            @NonNull GroupMode groupMode,
            int vid,
            int pid,
            int port) {
        mPathEntryMatcher = pathEntryMatcher == null ? "" : pathEntryMatcher;
        mUsb = usb;
        mLocation = location;
        mVid = vid;
        mPid = pid;
        mPort = port;
        mGroupMode = groupMode;
    }

    /**
     * Returns path entry matcher for sysfs entry. e.g. for 3-1.3. If path entry matcher is not
     * specified then empty non null string will be returned.
     */
    @NonNull
    public String getPathEntryMatcher() {
        return mPathEntryMatcher;
    }

    /** Returns group of USB which MediaHub belongs */
    @NonNull
    public Usb getUsb() {
        return mUsb;
    }

    /** Returns port number of MediaHub */
    public int getPort() {
        return mPort;
    }

    /** Returns devices vendor id */
    public int getVid() {
        return mVid;
    }

    /** Returns devices product id */
    public int getPid() {
        return mPid;
    }

    /** Returns location of MediaHub */
    @NonNull
    public Location getLocation() {
        return mLocation;
    }

    /** Returns group mode of MediaHub port group */
    public int getGroupMode() {
        return mGroupMode.getGroupMode();
    }

    /** Returns String value for group mode of MediaHub port group */
    @NonNull
    public String getStringGroupMode() {
        return mGroupMode.toString();
    }

    /**
     * Sets group mode for media hub descriptor
     *
     * @param groupMode - media hub group mode
     */
    public void setGroupMode(int groupMode) {
        mGroupMode = GroupMode.valueOf(groupMode);
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(@NonNull Parcel p, int flags) {
        p.writeString(mPathEntryMatcher);
        p.writeInt(mVid);
        p.writeInt(mPid);
        p.writeInt(getPort());
        p.writeInt(getGroupMode());
        p.writeInt(getLocation().ordinal());
        p.writeInt(getUsb().ordinal());
    }

    @Override
    @NonNull
    public String toString() {
        return "MHD["
                + getPort()
                + ","
                + getUsb().getGroup()
                + ","
                + mGroupMode.toString().substring(0, 1)
                + ","
                + getLocation().toString().substring(0, 1)
                + "]";
    }

    public static final Creator<MediaHubDescriptor> CREATOR =
            new Creator<MediaHubDescriptor>() {
                @Override
                @NonNull
                public MediaHubDescriptor createFromParcel(@NonNull Parcel p) {
                    String pathEntry = p.readString();
                    int vid = p.readInt();
                    int pid = p.readInt();
                    int port = p.readInt();
                    GroupMode groupMode = GroupMode.valueOf(p.readInt());
                    Location location = Location.values()[p.readInt()];
                    Usb usb = Usb.values()[p.readInt()];
                    return new MediaHubDescriptor(
                            pathEntry, usb, location, groupMode, vid, pid, port);
                }

                @Override
                @NonNull
                public MediaHubDescriptor[] newArray(int size) {
                    return new MediaHubDescriptor[size];
                }
            };

    /** Group of the USB port */
    public enum Usb {
        UNKNOWN(-1),
        USB1(1),
        USB2(2);
        private final int mGroup;

        Usb(int group) {
            mGroup = group;
        }

        /** Returns group string representation */
        @NonNull
        public String getGroup() {
            return "" + getGroupId();
        }

        /** Returns group ID representation */
        public int getGroupId() {
            return mGroup;
        }
    }

    /** Location of the USB port */
    public enum Location {
        UNKNOWN,
        FRONT,
        REAR
    }

    /** USB group mode */
    public enum GroupMode {
        UNKNOWN(-1),
        NORMAL(0),
        RESET_WHEN_PROJ_FINISHED(1);

        private static Map<Integer, GroupMode> map = new ArrayMap<>();

        static {
            for (GroupMode pageType : GroupMode.values()) {
                map.put(pageType.mGroupMode, pageType);
            }
        }

        GroupMode(int gMode) {
            mGroupMode = gMode;
        }

        private final int mGroupMode;

        public int getGroupMode() {
            return mGroupMode;
        }

        @NonNull
        public static GroupMode valueOf(int pageType) {
            return map.get(pageType);
        }
    }
}
