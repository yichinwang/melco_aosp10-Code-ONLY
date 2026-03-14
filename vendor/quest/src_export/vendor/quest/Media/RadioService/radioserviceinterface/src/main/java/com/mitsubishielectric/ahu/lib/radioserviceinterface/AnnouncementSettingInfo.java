/**
 * @file      AnnouncementSettingInfo.java
 * @brief     This is the class for the announcement setting info.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Rahul H
 */

package com.mitsubishielectric.ahu.lib.radioserviceinterface;

import android.os.Parcel;
import android.os.Parcelable;
import androidx.annotation.NonNull;

/**
 * @brief Announcement setting info class.
 */
public class AnnouncementSettingInfo implements Parcelable {

    /**
     * Member variable for keeping the announcement type.
     */
    private int mType;

    /**
     * Member variable for keeping the announcement priority.
     */
    private int mPriority;

    /**
     * Member variable for keeping announcement auto interrupt.
     */
    private boolean mAutoInterrupt;

    /**
     * @brief Constructor for parcel class.
     * @param in: parcel object.
     */
    private AnnouncementSettingInfo(@NonNull Parcel in) {
        mType = in.readInt();
        mPriority = in.readInt();
        mAutoInterrupt = in.readInt() == 1;
    }

    /**
     * @brief Interface that must be implemented and provided as a public CREATOR
     *        field that generates instances of Parcelable class from a Parcel.
     */
    public static final Creator<AnnouncementSettingInfo> CREATOR = new Creator<AnnouncementSettingInfo>() {
        @Override
        public AnnouncementSettingInfo createFromParcel(Parcel in) {
            return new AnnouncementSettingInfo(in);
        }

        @Override
        public AnnouncementSettingInfo[] newArray(int size) {
            return new AnnouncementSettingInfo[size];
        }
    };

    /**
     * @brief  Describe the kinds of special objects contained in this Parcelable
     *         instance's marshaled representation. For example, if the object will
     *         include a file descriptor in the output of {@link #writeToParcel(Parcel, int)},
     *         the return value of this method must include the
     *         @link #CONTENTS_FILE_DESCRIPTOR} bit.
     * @return int: a bitmask indicating the set of special object types marshaled
     *         by this Parcelable object instance.
     */
    @Override
    public int describeContents() {
        return 0;
    }

    /**
     * @brief Flatten this object in to a Parcel.
     * @param dest: The Parcel in which the object should be written.
     * @param flags: Additional flags about how the object should be written.
     *        May be 0 or {@link #PARCELABLE_WRITE_RETURN_VALUE}.
     */
    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeInt(mType);
        dest.writeInt(mPriority);
        dest.writeInt(mAutoInterrupt ? 1 : 0);
    }

    /**
     * @brief This is the default constructor for DiagAmSignalQuality.
     */
    public AnnouncementSettingInfo() {
    }

    /**
     * @brief  This method is called for getting the type of announcement.
     * @return int: returns type.
     */
    public int getType () {
        return mType;
    }

    /**
     * @brief This method is called for setting the announcement type.
     * @param type: type of announcement.
     */
    public void setType (int type) {
        mType = type;
    }

    /**
     * @brief  This method is called for getting the priority.
     * @return int: returns priority.
     */
    public int getPriority () {
        return mPriority;
    }

    /**
     * @brief This method is called for setting the announcement priority.
     * @param priority: priority of announcement.
     */
    public void setPriority (int priority) {
        mPriority = priority;
    }

    /**
     * @brief  This method is called for getting auto interrupt.
     * @return boolean: returns auto interrupt.
     */
    public boolean getAutoInterrupt () {
        return mAutoInterrupt;
    }

    /**
     * @brief This method is called for setting the auto interrupt.
     * @param autoInterrupt: auto interrupt.
     */
    public void setAutoInterrupt(boolean autoInterrupt) {
        mAutoInterrupt = autoInterrupt;
    }

    /**
     * @brief  This method is called for getting the values of member variables.
     * @return String: Returns the values of the member variables.
     */
    @Override
    public String toString() {
        final StringBuilder strBuffer = new StringBuilder();
        strBuffer.append(", mType : " + mType);
        strBuffer.append(", mPriority : " + mPriority);
        strBuffer.append(", mAutoInterrupt : " + mAutoInterrupt);
        return strBuffer.toString();
    }
}
