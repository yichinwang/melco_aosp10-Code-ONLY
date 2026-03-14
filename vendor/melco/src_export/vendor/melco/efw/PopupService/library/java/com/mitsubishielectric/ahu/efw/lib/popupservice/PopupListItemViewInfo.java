/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.popupservice;

import android.annotation.NonNull;
import android.annotation.Nullable;
import android.content.Context;
import android.os.Parcel;
import android.os.Parcelable;
import android.widget.RemoteViews;

public class PopupListItemViewInfo implements Parcelable {

    static final String TAG = "PopupListItemViewInfo";

    private RemoteViews mView;

    private Context mContext;

    /**
     * Constructor.
     *
     * @param views      view
     * @param context    context
     * @param imageInfos info
     */
    public PopupListItemViewInfo(@NonNull RemoteViews views, @Nullable Context context) {
        mView = views;
        mContext = context;
    }

    /**
     * Constructor.
     *
     * @param in Input parcel.
     */
    private PopupListItemViewInfo(Parcel in) {
        readFromParcel(in);
    }

    /**
     * DescribeContents.
     *
     * @return 0
     */
    @Override
    public int describeContents() {
        return 0;
    }

    /**
     * Write to parcel.
     *
     * @param out   Output parcel.
     * @param flags Flags.
     */
    @Override
    public void writeToParcel(Parcel out, int flags) {
        mView.writeToParcel(out, 0);
    }

    /**
     * Read from parcel.
     *
     * @param in Input parcel.
     */
    public void readFromParcel(Parcel in) {
        mView = RemoteViews.CREATOR.createFromParcel(in);
    }

    /**
     * Parcelable Creator.
     */
    public static final Parcelable.Creator<PopupListItemViewInfo> CREATOR =
        new Parcelable.Creator<PopupListItemViewInfo>() {
            @Override
            public PopupListItemViewInfo createFromParcel(Parcel in) {
                return new PopupListItemViewInfo(in);
            }

            @Override
            public PopupListItemViewInfo[] newArray(int size) {
                return new PopupListItemViewInfo[size];
            }
        };

    public RemoteViews getView() {
        return mView;
    }

    Context getContext() {
        return mContext;
    }
}
