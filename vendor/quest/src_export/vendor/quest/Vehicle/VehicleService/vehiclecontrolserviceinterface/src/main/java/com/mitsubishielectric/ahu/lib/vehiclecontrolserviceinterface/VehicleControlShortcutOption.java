/**
 * @file       VehicleControlShortcutOption.java
 * @brief      VehicleControlOption class holds the values of Control o[ptions availability.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Merlin Thomas
 */

package com.mitsubishielectric.ahu.lib.vehiclecontrolserviceinterface;

import android.os.Parcel;
import android.os.Parcelable;

/**
 * @brief VehicleControlShortcutOption class will hold the Control shortcut item.
 */

public class VehicleControlShortcutOption implements Parcelable {

    public static final Creator<VehicleControlShortcutOption> CREATOR = new Creator<VehicleControlShortcutOption>() {
        @Override
        public VehicleControlShortcutOption createFromParcel(Parcel in) {
            return new VehicleControlShortcutOption(in);
        }

        @Override
        public VehicleControlShortcutOption[] newArray(int size) {
            return new VehicleControlShortcutOption[size];
        }
    };

    /**
     * Variable to hold Function id.
     */
    private int mControlId;

    /**
     * Variable to hold function availability status.
     */
    private boolean mAvailability;

    /**
     * Variable to hold widget Id.
     */
    private int mWidgetId = VehicleControlServiceInterfaceConstants.INVALID_VALUE;

    /**
     * Variable to hold function working condition status.
     */
    private int mWorkingConditionStatus;

    /**
     * @brief Parameterized constructor
     * @param in : parcel
     */
    protected VehicleControlShortcutOption(Parcel in) {
        mControlId = in.readInt();
        mWidgetId = in.readInt();
        mAvailability = in.readByte() != 0;
        mWorkingConditionStatus = in.readInt();
    }

    /**
     * @brief Parameterized constructor
     * @param controlId : feature type
     * @param availabilityStatus : available status
     */
    public VehicleControlShortcutOption(int controlId, boolean availabilityStatus, int widgetId,
                                        int workingConditionStatus) {
        this.mControlId = controlId;
        this.mWidgetId = widgetId;
        this.mAvailability = availabilityStatus;
        this.mWorkingConditionStatus = workingConditionStatus;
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
        dest.writeInt(mControlId);
        dest.writeInt(mWidgetId);
        dest.writeByte((byte) (mAvailability ? 1 : 0));
        dest.writeInt(mWorkingConditionStatus);
    }

    /**
     * @brief Method to get the function type.
     * @return mControlId : Control option type id.
     */
    public int getControlId() {
        return mControlId;
    }

    /**
     * @brief Method to set the Widget Id.
     */
    public void setWidgetId(int widgetId) {
        this.mWidgetId = widgetId;
    }

    /**
     * @brief Method to get the Widget Id.
     * @return mWidgetId : Widget id.
     */
    public int getWidgetId() {
        return mWidgetId;
    }

    /**
     * @brief Method to get the availability status
     * @return mAvailability : availability status.
     */
    public boolean isAvailable() {
        return mAvailability;
    }

    /**
     * @brief Method to set the Working condition status.
     */
    public void setWorkingConditionStatus(int workingConditionStatus) {
        this.mWorkingConditionStatus = workingConditionStatus;
    }

    /**
     * @brief Method to get the working condition.
     * @return mWorkingConditionStatus : Control option working condition status.
     */
    public int getWorkingConditionStatus() {
        return mWorkingConditionStatus;
    }
}