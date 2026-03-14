/**
 * @file       CompassDetailsItem.java
 * @brief      CompassDetailsItem class holds the Settings list parameter.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Mounika
 */

package com.mitsubishielectric.ahu.lib.compassserviceinterface;

import android.os.Parcel;
import android.os.Parcelable;

public class CompassDetailsItem implements Parcelable {

    public static final Creator<CompassDetailsItem> CREATOR = new Creator<CompassDetailsItem>() {
        @Override
        public CompassDetailsItem createFromParcel(Parcel in) {
            return new CompassDetailsItem(in);
        }

        @Override
        public CompassDetailsItem[] newArray(int size) {
            return new CompassDetailsItem[size];
        }
    };

    /**
     * Variable to hold direction.
     */
    private String mDirection;

    /**
     * Variable to hold degree.
     */
    private int mDegree;

    /**
     * Variable to hold Latitude value.
     */
    private double mLatitude;

    /**
     * Variable to hold Longitude value.
     */
    private double mLongitude;

    /**
     * Variable to hold Day value.
     */
    private String mDay;

    /**
     * Variable to hold Date value.
     */
    private String mDate;

    /**
     * @brief Parameterized constructor
     * @param direction : string type
     * @param degree : int type
     * @param latitude : double type
     * @param longitude : double type
     * @param day : string type
     * @param date :string type
     */
    public CompassDetailsItem(String direction, int degree, double latitude,
                              double longitude, String day, String date) {
        this.mDirection = direction;
        this.mDegree = degree;
        this.mLatitude = latitude;
        this.mLongitude = longitude;
        this.mDay = day;
        this.mDate = date;
    }

    protected CompassDetailsItem(Parcel in) {
        mDirection = in.readString();
        mDegree = in.readInt();
        mLatitude = in.readDouble();
        mLongitude = in.readDouble();
        mDay = in.readString();
        mDate = in.readString();

    }


    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeString(mDirection);
        dest.writeInt(mDegree);
        dest.writeDouble(mLatitude);
        dest.writeDouble(mLongitude);
        dest.writeString(mDay);
        dest.writeString(mDate);
    }

    /**
     * @brief Getter method for direction.
     * @return  direction value : String type.
     */
    public String getDirection() {
        return mDirection;
    }

    /**
     * @brief Setter method for direction variable.
     * @param direction : int type.
     */
    public void setDirection(String direction) {
        this.mDirection = direction;
    }

    /**
     * @brief Getter method for degree.
     * @return  mDegree value : int type.
     */
    public int getDegree() {
        return mDegree;
    }

    /**
     * @brief Setter method for degree variable.
     * @param degree : int type.
     */
    public void setDegree(int degree) {
        this.mDegree = degree;
    }

    /**
     * @brief Getter method for Latitude value variable.
     * @return mLatitude : double type.
     */
    public double getLatitude() {
        return mLatitude;
    }

    /**
     * @brief Setter method for Latitude variable.
     * @param latitude : double type.
     */
    public void setLatitude(double latitude) {
        this.mLatitude = latitude;
    }

    /**
     * @brief Getter method for Longitude value variable.
     * @return mLongitude : double type.
     */
    public double getLongitude() {
        return mLongitude;
    }

    /**
     * @brief Setter method for mLongitude variable.
     * @param longitude : double type.
     */
    public void setLongitude(double longitude) {
        this.mLongitude = longitude;
    }

    /**
     * @brief Getter method for Day variable.
     * @return mDay value : String type.
     */
    public String getDay() {
        return mDay;
    }

    /**
     * @brief Setter method for day variable.
     * @param day : String type.
     */
    public void setDay(String day) {
        mDay = day;
    }

    /**
     * @brief Getter method for Date variable.
     * @return mDate value : String type.
     */
    public String getDate() {
        return mDate;
    }

    /**
     * @brief Setter method for Date variable.
     * @param date : String type.
     */
    public void setDate(String date) {
        mDate = date;
    }
}
