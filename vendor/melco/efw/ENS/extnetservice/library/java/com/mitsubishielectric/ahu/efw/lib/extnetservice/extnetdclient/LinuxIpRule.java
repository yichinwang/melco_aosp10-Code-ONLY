/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.efw.lib.extnetservice.extnetdclient;

import android.annotation.NonNull;
import android.os.Parcel;
import android.os.Parcelable;
import android.text.TextUtils;

public final class LinuxIpRule implements Parcelable {

    private final String mOutInterface;
    private final String mIpPrefix;
    private final String mTable;

    public LinuxIpRule(
            @NonNull String outInterface, @NonNull String ipPrefix, @NonNull String table) {
        mOutInterface = outInterface;
        mIpPrefix = NetUtils.validateIpAddress(ipPrefix);
        mTable = NetUtils.validateRoutingTableName(table);
        validateInputParameters();
    }

    public String getOutputInterface() {
        return mOutInterface;
    }

    public String getDestinationIpPrefix() {
        return mIpPrefix;
    }

    public String getLookupTable() {
        return mTable;
    }

    public String toCommand(boolean add) {
        StringBuilder s = new StringBuilder();
        s.append(ToolId.TOOL_IP)
                .append(NetUtils.isIpv6(mIpPrefix) ? " -6" : "")
                .append(" rule ")
                .append(add ? "add" : "delete");

        if (!TextUtils.isEmpty(mOutInterface)) {
            s.append(" oif ").append(mOutInterface);
        }

        if (!TextUtils.isEmpty(mIpPrefix)) {
            s.append(" to ").append(mIpPrefix);
        }

        if (!TextUtils.isEmpty(mTable)) {
            s.append(" table ").append(mTable);
        }

        return s.toString();
    }

    public String toString() {
        return toCommand(true);
    }

    private void validateInputParameters() {
        if (mIpPrefix.isEmpty() && mOutInterface.isEmpty()) {
            throw new IllegalArgumentException(
                    "At least output interface name or IP destination prefix shall be supplied");
        }
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeString(mOutInterface);
        dest.writeString(mIpPrefix);
        dest.writeString(mTable);
    }

    private LinuxIpRule(Parcel in) {
        mOutInterface = in.readString();
        mIpPrefix = in.readString();
        mTable = in.readString();
    }

    public static final Parcelable.Creator<LinuxIpRule> CREATOR =
            new Parcelable.Creator<LinuxIpRule>() {
                public LinuxIpRule createFromParcel(Parcel in) {
                    return new LinuxIpRule(in);
                }

                public LinuxIpRule[] newArray(int size) {
                    return new LinuxIpRule[size];
                }
            };
}
