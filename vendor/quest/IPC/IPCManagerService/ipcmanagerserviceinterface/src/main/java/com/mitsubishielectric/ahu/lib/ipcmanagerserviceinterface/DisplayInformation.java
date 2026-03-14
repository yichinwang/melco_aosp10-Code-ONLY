/**
 * @file      DisplayInformation.aidl
 * @brief     This class is the structure for display information.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED.
 * @author    Shilpy Samaddar
 */

package com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface;

import android.os.Parcel;
import android.os.Parcelable;

/**
 * @brief This class is the structure for display information.
 */
public class DisplayInformation implements Parcelable {

    public static final Creator<DisplayInformation> CREATOR = new Creator<DisplayInformation>() {
        @Override
        public DisplayInformation createFromParcel(Parcel in) {
            return new DisplayInformation(in);
        }

        @Override
        public DisplayInformation[] newArray(int size) {
            return new DisplayInformation[size];
        }
    };

    /**
     * Variable to store the value of Focus
     */
    private int mFocus;

    /**
     * Variable to store the value of list type
     */
    private int mList;

    /**
     * Variable to store the value of selected phone id
     */
    private int  mSelectedPhoneId;

    /**
     * Variable to store the value of status_ok
     */
    private int  mStatusOk;

    /**
     * @brief Parameterized constructor.
     */
    protected DisplayInformation(Parcel in) {
        mFocus = in.readInt();
        mList = in.readInt();
        mSelectedPhoneId = in.readInt();
        mStatusOk = in.readInt();
    }

    /**
     * @brief Default constructor.
     *
     */
    public DisplayInformation() {}

    /**
     * @brief Getter method to get the value of focus.
     * @return int : Value of focus.
     */
    public int getFocus() {
        return mFocus;
    }

    /**
     * @brief Setter method to set the value of focus.
     * @param  mFocus : Value of focus.
     */
    public void setFocus(int mFocus) {
        this.mFocus = mFocus;
    }

    /**
     * @brief Getter method to get the value of list type.
     * @return int : Value of list.
     */
    public int getList() {
        return mList;
    }

    /**
     * @brief Setter method to set the value of list type.
     * @param  mList : Value of list.
     */
    public void setList(int mList) {
        this.mList = mList;
    }

    /**
     * @brief Getter method to get the value of selected phone id.
     * @return int : Value of selected phone id.
     */
    public int getSelectedPhoneId() {
        return mSelectedPhoneId;
    }

    /**
     * @brief Setter method to set the value of selected phone id.
     * @param  mSelectedPhoneId : Value of selected phone id.
     */
    public void setSelectedPhoneId(int mSelectedPhoneId) {
        this.mSelectedPhoneId = mSelectedPhoneId;
    }

    /**
     * @brief Getter method to get the value of status_ok.
     * @return int : Value of status_ok.
     */
    public int getStatusOk() {
        return mStatusOk;
    }

    /**
     * @brief Setter method to set the value of status_ok.
     * @param  mStatusOk : Value of status_ok.
     */
    public void setStatusOk(int mStatusOk) {
        this.mStatusOk = mStatusOk;
    }


    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeInt(mFocus);
        dest.writeInt(mList);
        dest.writeInt(mSelectedPhoneId);
        dest.writeInt(mStatusOk);
    }
}
