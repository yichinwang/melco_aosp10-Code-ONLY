/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.normalrvc;

import android.os.Parcel;
import android.os.Parcelable;

public class Point implements Parcelable {
    private int mX;
    private int mY;

    public Point(){}

    protected Point(Parcel in) {
        mX = in.readInt();
        mY = in.readInt();
    }

    public int getX () { return mX; }

    public int getY () { return mY; }

    public void set(int x, int y) {
        this.mX = x;
        this.mY = y;
    }

    public static final Creator<Point> CREATOR = new Creator<Point>() {
        @Override
        public Point createFromParcel(Parcel in) {
            return new Point(in);
        }

        @Override
        public Point[] newArray(int size) {
            return new Point[size];
        }
    };

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeInt(mX);
        dest.writeInt(mY);
    }

    public void readFromParcel(Parcel in) {
        mX = in.readInt();
        mY = in.readInt();
    }
}
