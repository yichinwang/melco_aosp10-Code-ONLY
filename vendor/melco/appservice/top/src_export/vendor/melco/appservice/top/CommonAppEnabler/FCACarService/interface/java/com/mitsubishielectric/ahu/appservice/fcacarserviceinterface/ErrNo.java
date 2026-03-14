/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.fcacarserviceinterface;

import android.os.Parcel;
import android.os.Parcelable;

/// INFO: please sync with ErrNo.h
public final class ErrNo implements Parcelable {
    public static final int ERR_OK  = 0;
    public static final int ERR_NOSUPPORT = 1;
    public static final int ERR_INVALID = 2;

    /// INFO: use this value if the others are not suitable
    public static final int ERR_GENERIC = -1;

    public int code = ERR_OK;

    public static final Parcelable.Creator<ErrNo> CREATOR = new Parcelable.Creator<ErrNo>() {
        public ErrNo createFromParcel(Parcel in) {
            return new ErrNo(in);
        }

        public ErrNo[] newArray(int size) {
            return new ErrNo[size];
        }
    };

    public ErrNo() {
    }

    private ErrNo(Parcel in) {
        readFromParcel(in);
    }

    public void writeToParcel(Parcel out, int flags) {
        out.writeInt(code);
    }

    public void readFromParcel(Parcel in) {
        code = in.readInt();
    }

    public int describeContents() {
        return 0;
    }
}
