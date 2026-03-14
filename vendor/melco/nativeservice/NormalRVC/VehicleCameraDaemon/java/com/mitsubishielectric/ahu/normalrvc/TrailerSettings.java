/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.normalrvc;

import android.os.Parcel;
import android.os.Parcelable;

public class TrailerSettings implements Parcelable {
    private int mHeight;
    private int mLength;
    private byte mType;
    private int mWidth;
    public TrailerSettings(){}
    protected TrailerSettings(Parcel in) {
        mHeight = in.readInt();
        mLength = in.readInt();
        mType = in.readByte();
        mWidth = in.readInt();
    }
    public int getHeight () { return mHeight; }
    public int getLength () { return mLength; }
    public byte getType () { return mType; }
    public int getWidth () { return mWidth; }
    public void setHeight(int height) {
        this.mHeight = height;
    }
    public void setLength(int length) {
        this.mLength = length;
    }
    public void setType(byte type) {
        this.mType = type;
    }
    public void setWidth(int width) {
        this.mWidth = width;
    }
    public static final Creator<TrailerSettings> CREATOR = new Creator<TrailerSettings>() {
        @Override
        public TrailerSettings createFromParcel(Parcel in) {
            return new TrailerSettings(in);
        }
        @Override
        public TrailerSettings[] newArray(int size) {
            return new TrailerSettings[size];
        }
    };
    @Override
    public int describeContents() {
        return 0;
    }
    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeInt(mHeight);
        dest.writeInt(mLength);
        dest.writeByte(mType);
        dest.writeInt(mWidth);
    }
    public void readFromParcel(Parcel in) {
        mHeight = in.readInt();
        mLength = in.readInt();
        mType = in.readByte();
        mWidth = in.readInt();
    }
}

