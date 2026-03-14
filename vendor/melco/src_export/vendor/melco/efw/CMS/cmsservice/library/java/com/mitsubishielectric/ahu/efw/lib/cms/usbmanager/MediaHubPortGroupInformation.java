/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.cms.usbmanager;

import android.os.Parcel;
import android.os.Parcelable;
import android.support.annotation.NonNull;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Diagnostic information of media hub port group. Store the following data: 1) Group number<br>
 * 2) List of ports<br>
 */
public class MediaHubPortGroupInformation implements Parcelable {

    private final List<MediaHubPortInformation> mPorts = new ArrayList<>();

    private final int mGroupNumber;

    public MediaHubPortGroupInformation(int group) {
        mGroupNumber = group;
    }

    public MediaHubPortGroupInformation(int group, @NonNull List<MediaHubPortInformation> ports) {
        mGroupNumber = group;
        mPorts.addAll(ports);
    }

    /** Returns Number of group */
    public int getGroupNumber() {
        return mGroupNumber;
    }

    /** Returns list of diag information regarding the group of ports */
    @NonNull
    public List<MediaHubPortInformation> getPorts() {
        List<MediaHubPortInformation> ports;
        synchronized (mPorts) {
            ports = new ArrayList<>(mPorts);
        }
        return ports;
    }

    /**
     * Add diag information regarding port to the list
     *
     * @param portInfo
     * @see MediaHubPortInformation
     */
    public void addPort(@NonNull MediaHubPortInformation portInfo) {
        synchronized (mPorts) {
            mPorts.add(portInfo);
        }
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(@NonNull Parcel p, int flags) {
        p.writeInt(mGroupNumber);
        synchronized (mPorts) {
            writePorts(mPorts, p, flags);
        }
    }

    private void writePorts(
            @NonNull List<MediaHubPortInformation> list, @NonNull Parcel out, int flags) {
        List<MediaHubPortInformation> toParcel = Collections.unmodifiableList(list);
        out.writeInt(list.size());
        for (MediaHubPortInformation info : toParcel) {
            out.writeParcelable(info, flags);
        }
    }

    public static final Creator<MediaHubPortGroupInformation> CREATOR =
            new Creator<MediaHubPortGroupInformation>() {
                @Override
                @NonNull
                public MediaHubPortGroupInformation createFromParcel(@NonNull Parcel p) {
                    int group = p.readInt();
                    List<MediaHubPortInformation> ports = readPorts(p);
                    return new MediaHubPortGroupInformation(group, ports);
                }

                @Override
                @NonNull
                public MediaHubPortGroupInformation[] newArray(int size) {
                    return new MediaHubPortGroupInformation[size];
                }

                @NonNull
                private List<MediaHubPortInformation> readPorts(@NonNull Parcel in) {
                    int size = in.readInt();
                    List<MediaHubPortInformation> list = new ArrayList<>();
                    for (int cnt = 0; cnt < size; cnt++) {
                        MediaHubPortInformation item =
                                in.readParcelable(Thread.currentThread().getContextClassLoader());
                        list.add(item);
                    }
                    return list;
                }
            };
}
