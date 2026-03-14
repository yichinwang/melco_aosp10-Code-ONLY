/* COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.efw.lib.keymasterwrapperservice;

import android.os.Parcel;
import android.os.Parcelable;
import java.util.Arrays;

/*
 * Result of Key Master Wrapper crypto operations begin/update/finish/abort
 */
public final class KeyMasterWrapperState implements Parcelable {

    /*
     * operation handle
     */
    private long mHandle;

    /*
     * Key Master Wrapper return code
     */
    private KeyMasterWrapperReturnCode mReturnCode;

    /*
     * Return data of Key Master Wrapper operations begin/update/finish/abort
     */
    private byte[] mData;

    public long getHandle() {
        return mHandle;
    }

    public KeyMasterWrapperReturnCode getReturnCode() {
        return mReturnCode;
    }

    public byte[] getData() {
        return mData;
    }

    public static final Parcelable.Creator<KeyMasterWrapperState> CREATOR =
            new Parcelable.Creator<KeyMasterWrapperState>() {
                public KeyMasterWrapperState createFromParcel(Parcel in) {
                    return new KeyMasterWrapperState(in);
                }

                public KeyMasterWrapperState[] newArray(int size) {
                    return new KeyMasterWrapperState[size];
                }
            };

    public KeyMasterWrapperState() {}

    public KeyMasterWrapperState(
            long handle, KeyMasterWrapperReturnCode keyMasterWrapperReturnCode, byte[] data) {
        mHandle = handle;
        mReturnCode = keyMasterWrapperReturnCode;
        if (data == null) {
            mData = null;
        } else {
            mData = Arrays.copyOf(data, data.length);
        }
    }

    private KeyMasterWrapperState(Parcel in) {
        mHandle = in.readLong();
        mReturnCode = KeyMasterWrapperReturnCode.valueOf(in.readString());
        int length = in.readInt();
        if (length > 0) {
            mData = new byte[length];
            in.readByteArray(mData);
        }
    }

    @Override
    public void writeToParcel(Parcel out, int flags) {
        out.writeLong(mHandle);
        out.writeString(mReturnCode.name());
        if (mData != null) {
            out.writeInt(mData.length);
            out.writeByteArray(mData);
        } else {
            out.writeInt(0);
        }
    }

    @Override
    public int describeContents() {
        return 0;
    }
}
