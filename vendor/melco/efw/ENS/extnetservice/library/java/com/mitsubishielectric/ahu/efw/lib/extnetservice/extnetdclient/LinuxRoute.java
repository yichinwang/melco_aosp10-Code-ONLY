/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.efw.lib.extnetservice.extnetdclient;

import android.annotation.NonNull;
import android.os.Parcel;
import android.os.Parcelable;
import android.text.TextUtils;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.Logger;
import java.util.ArrayList;
import java.util.List;

public final class LinuxRoute implements Parcelable {

    private static final Logger mLog =
            new Logger(LinuxRoute.class.getSimpleName(), Constants.PumlTags.TAG_CLIENT);
    private static final String DEFAULT_IPPREFIX = "default";
    private static final String TABLE_LOCAL = "local";
    private static final String SCOPE_GLOBAL = "global";

    private String mIpPrefix;
    private String mGateway;
    private String mDevice;
    private String mProto;
    private String mScope;
    private String mTable;
    private String mSrc;

    public LinuxRoute(
            @NonNull String ipPrefix,
            @NonNull String gateway,
            @NonNull String iface,
            @NonNull String proto,
            @NonNull String scope,
            @NonNull String table,
            @NonNull String src) {

        mIpPrefix = NetUtils.validateIpAddress(ipPrefix);
        mGateway = NetUtils.validateIpAddress(gateway);
        mDevice = iface;
        mProto = proto;
        mScope = scope;
        mTable = table;
        mSrc = NetUtils.validateIpAddress(src);
        logStart();
    }

    public void setIface(String iface) {
        mDevice = iface;
    }

    public String getIpPrefix() {
        return mIpPrefix;
    }

    public String getGateway() {
        return mGateway;
    }

    public String getDevice() {
        return mDevice;
    }

    public String getProto() {
        return mProto;
    }

    public String getScope() {
        return mScope;
    }

    public String getTable() {
        return mTable;
    }

    public String getSrc() {
        return mSrc;
    }

    private void logStart() {
        String err = "";

        if (!TextUtils.isEmpty(mGateway)
                && !TextUtils.isEmpty(mScope)
                && !mScope.equals(SCOPE_GLOBAL)) {
            err += "Use either gateway or scope, not both";
        }

        if (err.length() > 0) {
            mLog.e("LinuxRoute constructor dissatisfaction error: " + err);
            throw new IllegalArgumentException(err);
        }
    }

    public String toString() {
        return toCommand(true);
    }

    public String toCommand(boolean add) {
        List<String> args = new ArrayList<>();
        args.add(String.valueOf(ToolId.TOOL_IP));

        if (NetUtils.isIpv6(mIpPrefix) || NetUtils.isIpv6(mGateway) || NetUtils.isIpv6(mSrc)) {
            args.add("-6");
        }

        args.add("route");
        args.add(add ? "add" : "delete");

        if (!TextUtils.isEmpty(mTable)) {
            args.add("table");
            args.add(mTable);
        }

        args.add(!TextUtils.isEmpty(mIpPrefix) ? mIpPrefix : DEFAULT_IPPREFIX);

        if (!TextUtils.isEmpty(mDevice)) {
            args.add("dev");
            args.add(mDevice);
        }
        if (!TextUtils.isEmpty(mProto)) {
            args.add("proto");
            args.add(mProto);
        }
        if (!TextUtils.isEmpty(mScope)) {
            args.add("scope");
            args.add(mScope);
        }
        if (!TextUtils.isEmpty(mGateway)) {
            args.add("via");
            args.add(mGateway);
        }
        if (!TextUtils.isEmpty(mSrc)) {
            args.add("src");
            args.add(mSrc);
        }

        return String.join(" ", args);
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        mLog.d("writeToParcel: " + this);
        dest.writeString(mIpPrefix);
        dest.writeString(mGateway);
        dest.writeString(mDevice);
        dest.writeString(mProto);
        dest.writeString(mScope);
        dest.writeString(mTable);
        dest.writeString(mSrc);
    }

    private LinuxRoute(Parcel in) {
        mLog.d("new from parcel: " + this);
        mIpPrefix = in.readString();
        mGateway = in.readString();
        mDevice = in.readString();
        mProto = in.readString();
        mScope = in.readString();
        mTable = in.readString();
        mSrc = in.readString();
    }

    public static final Parcelable.Creator<LinuxRoute> CREATOR =
            new Parcelable.Creator<LinuxRoute>() {
                public LinuxRoute createFromParcel(Parcel in) {
                    return new LinuxRoute(in);
                }

                public LinuxRoute[] newArray(int size) {
                    return new LinuxRoute[size];
                }
            };
}
