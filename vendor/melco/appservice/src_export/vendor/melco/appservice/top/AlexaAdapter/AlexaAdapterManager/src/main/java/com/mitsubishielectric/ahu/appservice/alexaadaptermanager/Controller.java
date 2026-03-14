/***
 * @file        Controller.java.java
 * File which is used to check play control states.
 * @copyright   COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Jinu J
 */

package com.mitsubishielectric.ahu.appservice.alexaadaptermanager;

import android.os.Parcel;
import android.os.Parcelable;


/**
 * Class which contains the information of the controller type.
 */
public class Controller implements Parcelable {

    /**
     * Variable to store the parcelable object creation.
     */
    public static final Creator<Controller> CREATOR = new Creator<Controller>() {
        @Override
        public Controller createFromParcel(Parcel in) {
            return new Controller(in);
        }

        @Override
        public Controller[] newArray(int size) {
            return new Controller[size];
        }
    };

    /**
     * Play control type.
     */
    private final ControlType mControlType;
    /**
     * Whether the control is enabled or disabled.
     */
    private final boolean mEnabled;
    /**
     * Whether the control is selected or not.
     */
    private final boolean mSelected;

    /**
     *  Constructor for controller.
     *
     * @param controlType Control type.
     * @param enabled     Whether the play control is enabled or disabled (grayed out).
     * @param selected    Whether the play control is selected or not.
     *                    This is meaningful only when controlType is either SHUFFLE, LOOP, THUMB_UP, or THUMB_DOWN.
     */
    public Controller(ControlType controlType, boolean enabled, boolean selected) {
        mControlType = controlType;
        mEnabled = enabled;
        mSelected = selected;
    }

    /**
     * Constructor for storing the controller information.
     * @param in : parcel value to convert the item.
     */
    protected Controller(Parcel in) {
        mControlType = in.readParcelable(ControlType.class.getClassLoader());
        mEnabled = in.readByte() != 0;
        mSelected = in.readByte() != 0;
    }

    /**
     * Method to return control type.
     *
     * @return control type.
     */
    public ControlType getControlType() {
        return mControlType;
    }

    /**
     * Method to chek the if the controller is enabled or not.
     *
     * @return whether control is enabled or disabled. true: enabled、false: disabled.
     */
    public boolean isEnabled() {
        return mEnabled;
    }

    /**
     * Method returns whether control is selected or deselected.
     *
     * @return whether control is selected or deselected. true: selected、false: deselected.
     */
    public boolean isSelected() {
        return mSelected;
    }

    /**
     * Method to flatten this object in to a Parcel.
     * @param dest : The Parcel in which the object should be written.
     * @param flags : Additional flags about how the object should be written.
     *              May be 0 or {@link #PARCELABLE_WRITE_RETURN_VALUE}.
     */
    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeParcelable(mControlType, flags);
        dest.writeByte((byte) (mEnabled ? 1 : 0));
        dest.writeByte((byte) (mSelected ? 1 : 0));
    }

    /**
     * Describe the kinds of special objects contained in this Parcelable
     *         instance's marshaled representation.
     * @return int : A bitmask indicating the set of special object types marshaled
     *         by this Parcelable object instance.
     */
    @Override
    public int describeContents() {
        return 0;
    }
}
