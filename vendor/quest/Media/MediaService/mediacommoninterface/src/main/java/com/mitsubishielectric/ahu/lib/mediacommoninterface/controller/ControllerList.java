/**
 * @file        ControllerList.java
 * @brief       Class for controller list
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Aravind C V
 */

package com.mitsubishielectric.ahu.lib.mediacommoninterface.controller;

import android.os.Parcel;
import android.os.Parcelable;
import android.util.Log;

import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.List;

/**
 * @brief This class represents controller list
 */
public class ControllerList implements Parcelable {

    /**
     * @brief Interface that must be implemented and provided as a public CREATOR
     *        field that generates instances of your Parcelable class from a Parcel.
     */
    public static final Creator<ControllerList> CREATOR = new Creator<ControllerList>() {
        @Override
        public ControllerList createFromParcel(Parcel in) {
            return new ControllerList(in);
        }

        @Override
        public ControllerList[] newArray(int size) {
            return new ControllerList[size];
        }
    };

    /**
     * Variable to store list of controller.
     */
    private List<ControllerItem> mControllerItemList;

    /**
     * @brief Constructor for parcel class
     * @param in : Object of parcel class
     */
    public ControllerList(Parcel in) {
        readFromParcel(in);
    }

    /**
     * @brief Constructor for ControllerList class
     * @param controllerItemList : List of controller
     */
    public ControllerList(List<ControllerItem> controllerItemList) {
        mControllerItemList =  new ArrayList<>(controllerItemList);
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
        dest.writeTypedList(mControllerItemList);
    }

    /**
     * @brief Method for read from parcel class.
     * @param in : Object of parcel class
     */
    public void readFromParcel(Parcel in) {
        if (in != null) {
            mControllerItemList = in.createTypedArrayList(ControllerItem.CREATOR);
        } else {
            TraceLog.log(Log.WARN, Constants.TAG, "Parcel object in is null");
        }
    }

    /**
     * @brief Method to get controller list
     * @return List : Object of ControllerList list
     */
    public List<ControllerItem> getControllerItemList() {
        return  new ArrayList<>(mControllerItemList);
    }

    /**
     * @brief Method to set controller list
     * @param controllerItemList : Object of ControllerList list
     */
    public void setControllerItemList(List<ControllerItem> controllerItemList) {
        mControllerItemList =  new ArrayList<>(controllerItemList);
    }

    /**
     * @brief Method to return ControllerList class values as string
     * @return String : ControllerList values
     */
    @Override
    public String toString() {
        return "ControllerList{"
                + ", mControllerList=" + mControllerItemList
                + '}';
    }
}
