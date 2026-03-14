/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.popupservice;

import android.graphics.Rect;
import android.os.Parcel;
import android.os.Parcelable;

import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupConstants;

/**
 * The class holding popup display information.
 */
public class PopupStatus implements Parcelable {

    /**
     * Priority of showing.
     */
    private int mShowPriority;
    /**
     * Popup rectangle information.
     */
    private Rect mRect;
    /**
     * Popup rectangle information about the total area including background region.
     */
    private Rect mTotalRect;
    /**
     * Type of Popup background region (None, Shade or Transparent).
     */
    private int mWindowBackground;
    /**
     * User operation or not.
     */
    private boolean mIsUserOperation;

    /**
     * Constructor.
     *
     * @param showPriority    Priority of showing.
     * @param rect            Popup rectangle information.
     * @param isUserOperation User operation or not.
     */
    public PopupStatus(int showPriority, Rect rect, Rect totalRect, int windowBackground,
                       boolean isUserOperation) {
        mShowPriority = showPriority;
        mRect = rect;
        mTotalRect = totalRect;
        mWindowBackground = windowBackground;
        mIsUserOperation = isUserOperation;
    }

    /**
     * Constructor.
     *
     * @param in Input parcel.
     */
    private PopupStatus(Parcel in) {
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
        out.writeInt(mShowPriority);
        out.writeByte((byte)(mIsUserOperation ? 1 : 0));
        out.writeParcelable(mRect, 0);
        out.writeParcelable(mTotalRect, 0);
        out.writeInt(mWindowBackground);
    }

    /**
     * Read from parcel.
     *
     * @param in Input parcel.
     */
    public void readFromParcel(Parcel in) {
        mShowPriority = in.readInt();
        mIsUserOperation = in.readByte() != 0;
        mRect = in.readParcelable(Rect.class.getClassLoader());
        mTotalRect = in.readParcelable(Rect.class.getClassLoader());
        mWindowBackground = in.readInt();
    }

    /**
     * Parcelable Creator.
     */
    public static final Parcelable.Creator<PopupStatus> CREATOR = new Parcelable.Creator<PopupStatus>() {
        @Override
        public PopupStatus createFromParcel(Parcel in) {
            return new PopupStatus(in);
        }

        @Override
        public PopupStatus[] newArray(int size) {
            return new PopupStatus[size];
        }
    };

    /**
     * Get the display priority of the Popup.
     * Value 1 is the lowest priority, while 40 is the highest.
     * Used for the priority comparison with the other popups.
     *
     * @return Priority of showing.
     */
    public int getShowPriority() {
        return mShowPriority;
    }

    /**
     * Get popup rectangle information.
     *
     * Acquires the rectangle information regarding a width, a height,
     * the coordinates of its 4 edges (left, top, right, bottom).
     *
     * @return Popup rectangle information.
     */
    public Rect getRect() {
        return mRect;
    }

    /**
     * Get user operation or not. Get whether the popup is operable.
     *
     * @return User operation or not.
     *         true: User operation may be possible.
     *         false: User operation may be impossible.
     */
    public boolean isUserOperation() {
        return mIsUserOperation;
    }

    /**
     * Gets rectangle information about the total area including background region.
     *
     * @return Popup total rectangle information.
     */
    public Rect getTotalRect() {
        return mTotalRect;
    }

    /**
     * Get background is shaded or not.
     *
     * @return background is shaded or not.
     */
    public boolean isBackgroundShaded() {
        return mWindowBackground == PopupConstants.WINDOW_BACKGROUND_SHADE;
    }
}
