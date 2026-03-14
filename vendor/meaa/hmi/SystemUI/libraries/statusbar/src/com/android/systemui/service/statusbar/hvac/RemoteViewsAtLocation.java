/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.android.systemui.service.statusbar.hvac;

import android.os.Parcel;
import android.os.Parcelable;
import android.widget.RemoteViews;

/**
 * Created by Dmytro Morozov (dmytro.s.morozov@globallogic.com)
 */
class RemoteViewsAtLocation implements Parcelable {

    private final int mWidth;
    private final int mHeight;
    private final int mX;
    private final int mY;
    private final RemoteViews mRemoteViews;

    public RemoteViewsAtLocation(int width, int height, int x, int y, RemoteViews remoteViews) {
        mWidth = width;
        mHeight = height;
        mX = x;
        mY = y;
        mRemoteViews = remoteViews;
    }

    public int getWidth() {
        return mWidth;
    }

    public int getHeight() {
        return mHeight;
    }

    public int getX() {
        return mX;
    }

    public int getY() {
        return mY;
    }

    public RemoteViews getRemoteViews() {
        return mRemoteViews;
    }


    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeInt(mWidth);
        dest.writeInt(mHeight);
        dest.writeInt(mX);
        dest.writeInt(mY);
        dest.writeParcelable(mRemoteViews, flags);
    }

    protected RemoteViewsAtLocation(Parcel in) {
        mWidth = in.readInt();
        mHeight = in.readInt();
        mX = in.readInt();
        mY = in.readInt();
        mRemoteViews = in.readParcelable(RemoteViews.class.getClassLoader());
    }

    public static final Creator<RemoteViewsAtLocation> CREATOR = new Creator<RemoteViewsAtLocation>() {
        @Override
        public RemoteViewsAtLocation createFromParcel(Parcel source) {
            return new RemoteViewsAtLocation(source);
        }

        @Override
        public RemoteViewsAtLocation[] newArray(int size) {
            return new RemoteViewsAtLocation[size];
        }
    };
}
