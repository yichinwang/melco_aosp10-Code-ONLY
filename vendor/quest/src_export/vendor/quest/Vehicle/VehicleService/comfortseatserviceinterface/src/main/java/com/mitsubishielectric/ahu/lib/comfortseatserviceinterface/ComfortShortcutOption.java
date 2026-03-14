/**
 * @file       ComfortShortcutOption.java
 * @brief      ComfortShortcutOption class holds the values of Comfort options availability.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Rosmy Mohan
 */

package com.mitsubishielectric.ahu.lib.comfortseatserviceinterface;

import android.os.Parcel;

public class ComfortShortcutOption implements android.os.Parcelable {


    public static final Creator<ComfortShortcutOption> CREATOR = new Creator<ComfortShortcutOption>() {
        @Override
        public ComfortShortcutOption createFromParcel(Parcel in) {
            return new ComfortShortcutOption(in);
        }

        @Override
        public ComfortShortcutOption[] newArray(int size) {
            return new ComfortShortcutOption[size];
        }
    };

    /**
     * Variable to hold Function id.
     */
    private int mComfortId;

    /**
     * Variable to hold function availability status.
     */
    private boolean mAvailability;

    /**
     * Variable to hold widget Id.
     */
    private int mWidgetId = ComfortSeatInterfaceConstants.INVALID_VALUE;

    /**
     * Variable to hold Comfort status.
     */
    private int mComfortStatus;

    /**
     * Variable to hold function working condition status.
     */
    private int mWorkingConditionStatus;

    /**
     * Variable to hold seat Level.
     */
    private int mMaxLevel;

    /**
     * @brief Parameterized constructor
     * @param in : parcel
     */
    protected ComfortShortcutOption(Parcel in) {
        mComfortId = in.readInt();
        mWidgetId = in.readInt();
        mAvailability = in.readByte() != 0;
        mComfortStatus = in.readInt();
        mWorkingConditionStatus = in.readInt();
        mMaxLevel = in.readInt();

    }

    /**
     * @brief Parameterized constructor
     * @param comfortId : feature type
     * @param availabilityStatus : available status
     */
    public ComfortShortcutOption(int comfortId, boolean availabilityStatus, int widgetId, int comfortStatus,
                                        int workingConditionStatus, int maxLevel) {
        this.mComfortId = comfortId;
        this.mWidgetId = widgetId;
        this.mAvailability = availabilityStatus;
        this.mComfortStatus = comfortStatus;
        this.mWorkingConditionStatus = workingConditionStatus;
        this.mMaxLevel = maxLevel;
    }

    /**
     * @brief Method to describe contents
     * @return : int
     */
    @Override
    public int describeContents() {
        return 0;
    }

    /**
     * @brief Method to write parcel
     * @param dest : parcel
     * @param flags : flag
     */
    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeInt(mComfortId);
        dest.writeInt(mWidgetId);
        dest.writeByte((byte) (mAvailability ? 1 : 0));
        dest.writeInt(mComfortStatus);
        dest.writeInt(mWorkingConditionStatus);
        dest.writeInt(mMaxLevel);
    }

    /**
     * @brief Method to get Comfort Id
     * @return : int Comfort Id
     */
    public int getComfortId() {
        return mComfortId;
    }

    /**
     * @brief Method to set Comfort widget Id
     * @param widgetId : Comfort widget id
     */
    public void setWidgetId(int widgetId) {
        this.mWidgetId = widgetId;
    }

    /**
     * @brief Method to get widget Id
     * @return : int widget Id
     */
    public int getWidgetId() {
        return mWidgetId;
    }

    /**
     * @brief Method to get Comfort Id
     * @return : int Comfort Id
     */
    public boolean isAvailable() {
        return mAvailability;
    }

    /**
     * @brief Method to get Comfort Id
     * @return : int Comfort Id
     */
    public int getWorkingConditionStatus() {
        return mWorkingConditionStatus;
    }

    /**
     * @brief Method to get Comfort Status
     * @return : int Comfort status
     */
    public int getComfortStatus() {
        return mComfortStatus;
    }

    /**
     * @brief Method to set Comfort Status
     * @param comfortStatus : Comfort Status
     */
    public void setComfortStatus(int comfortStatus) {
        this.mComfortStatus = comfortStatus;
    }

    /**
     * @brief Method to set MaxLevel
     * @param maxLevel : Seat Level
     */
    public void setMaxLevel(int maxLevel) {
        this.mMaxLevel = maxLevel;
    }

    /**
     * @brief Method to get MaxLevel
     * @return : int seat level
     */
    public int getMaxLevel() {
        return mMaxLevel;
    }
}
