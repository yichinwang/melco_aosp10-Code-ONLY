/**
 * @file        PointValues.java
 * @brief       Class for camera point touch values
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Revathy S
 */

package com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface;

import android.os.Parcel;
import android.os.Parcelable;
import android.util.Log;

import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants.TAG;

/**
 * @brief Class for holding camera touch point values.
 */
public class PointValues implements Parcelable{

    /**
     * @brief Interface that must be implemented and provided as a public CREATOR
     *        field that generates instances of your Parcelable class from a Parcel.
     */
    public static final Creator<PointValues> CREATOR = new Creator<PointValues>() {
        @Override
        public PointValues createFromParcel(Parcel in) {
            return new PointValues(in);
        }

        @Override
        public PointValues[] newArray(int size) {
            return new PointValues[size];
        }
    };

    /**
     * Variable for x coordinate value
     */
    private int mX;
    /**
     * Variable for y coordinate value
     */
    private int mY;

    /**
     * @brief Empty constructor for this class.
     */
    public PointValues() {
        //Empty constructor
    }

    /**
     * @brief Parameterized constructor for this class.
     * @param in : Parcel instance
     */
    protected PointValues(Parcel in) {
        mX = in.readInt();
        mY = in.readInt();
    }

    /**
     * @brief Describe the kinds of special objects contained in this Parcelable
     *         instance's marshaled representation.
     * @return int : A bitmask indicating the set of special object types marshaled
     *         by this Parcelable object instance.
     */
    @Override
    public int describeContents() {
        return 0;
    }

    /**
     * @brief Method to flatten this object in to a Parcel.
     * @param dest : The Parcel in which the object should be written.
     * @param flags : Additional flags about how the object should be written.
     *              May be 0 or {@link #PARCELABLE_WRITE_RETURN_VALUE}.
     */
    @Override
    public void writeToParcel(Parcel dest, int flags) {
        if (dest != null) {
            dest.writeInt(mX);
            dest.writeInt(mY);
        } else {
            TraceLog.log(Log.WARN, TAG, "Parcel object dest is null");
        }
    }

    /**
     * @brief Method for read from parcel class.
     * @param dest : parcel object.
     */
    public void readFromParcel(Parcel dest) {
	    mX = dest.readInt();
	    mY = dest.readInt();
    }

    /**
     * @brief Method to set x coordinate
     * @param x : x value to be set
     * @param y : y value to be set
     */
    public void set(int x, int y) {
        this.mX = x;
        this.mY = y;

    }
    /**
     * @brief Method to get x coordinate
     * @return xValue : x value
     */
    public int getX() {
        return mX;
    }

    /**
     * @brief Method to get y coordinate
     * @return yValue : y value
     */
    public int getY() {
        return mY;
    }
}
