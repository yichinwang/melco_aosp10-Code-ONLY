/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.ecucertmgr;

import android.os.Parcel;
import android.os.Parcelable;
import java.util.ArrayList;
import java.util.List;

public class CertificateChain implements Parcelable {

    private List<byte[]> mData;

    public List<byte[]> getData() {
        return new ArrayList<>(mData);
    }

    public boolean addCerificate(byte[] crt) {
        return mData.add(crt);
    }

    public CertificateChain() {
        mData = new ArrayList<>();
    }

    public CertificateChain(List<byte[]> data) {
        mData = new ArrayList<>(data);
    }

    private CertificateChain(Parcel in) {
        List<byte[]> myList = new ArrayList<>();
        in.readList(myList, List.class.getClassLoader());
        mData = myList;
    }

    public static final Parcelable.Creator<CertificateChain> CREATOR =
            new Parcelable.Creator<CertificateChain>() {
                public CertificateChain createFromParcel(Parcel in) {
                    return new CertificateChain(in);
                }

                public CertificateChain[] newArray(int size) {
                    return new CertificateChain[size];
                }
            };

    public int describeContents() {
        return 0;
    }

    public void writeToParcel(Parcel out, int flags) {
        out.writeList(mData);
    }
}
