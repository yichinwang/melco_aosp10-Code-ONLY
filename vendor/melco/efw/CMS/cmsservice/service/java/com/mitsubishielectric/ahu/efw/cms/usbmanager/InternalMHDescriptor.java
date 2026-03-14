/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.usbmanager;

import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import com.mitsubishielectric.ahu.efw.cms.service.VehicleLine;
import com.mitsubishielectric.ahu.efw.lib.cms.usbmanager.MediaHubDescriptor;

/** Wrap MediaHub descriptor and match it to sysfs path */
public class InternalMHDescriptor {

    private final VehicleLine mVehicleLine;
    private final MediaHubDescriptor mDescriptor;
    private final String mPathSuffix;

    public InternalMHDescriptor(
            @NonNull VehicleLine line,
            @NonNull String path,
            @NonNull MediaHubDescriptor descriptor) {
        mVehicleLine = line;
        mPathSuffix = path;
        mDescriptor = descriptor;
    }

    @NonNull
    public MediaHubDescriptor getDescriptor() {
        return mDescriptor;
    }

    @NonNull
    public VehicleLine getVehicleLine() {
        return mVehicleLine;
    }

    /** Tests if device with passed path is path of described MediaHub */
    public boolean checkPath(@Nullable String path) {
        if (path == null) {
            path = "";
        }
        int suffix = path.lastIndexOf("/");
        if (suffix > 0) {
            path = path.substring(suffix + 1);
        }
        return path.matches(mPathSuffix);
    }

    /** Returns devices vendor id */
    public int getVid() {
        return mDescriptor.getVid();
    }

    /** Returns devices product id */
    public int getPid() {
        return mDescriptor.getPid();
    }

    @Override
    @NonNull
    public String toString() {
        return "IMHD[" + mPathSuffix + "," + mDescriptor + "]";
    }
}
