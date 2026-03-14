/**
 * @file      TelematicSettingRequest.java
 * @brief     This class is the structure for telematic vehicle setting request.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED.
 * @author    Devaraju B S
 */

package com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface;

import android.os.Parcel;
import android.os.Parcelable;

/**
 * @brief This class is the structure for telematic vehicle setting request.
 */
public class TelematicSettingRequest implements Parcelable {

    public static final Creator<TelematicSettingRequest> CREATOR = new Creator<TelematicSettingRequest>() {
        @Override
        public TelematicSettingRequest createFromParcel(Parcel in) {
            return new TelematicSettingRequest(in);
        }

        @Override
        public TelematicSettingRequest[] newArray(int size) {
            return new TelematicSettingRequest[size];
        }
    };

    /**
     * Variable to store the value of Telematic Request Type
     */
    private int  mRequestType;

    /**
     * Variable to store the value of Request result
     */
    private int  mRequestResult;


    /**
     * Variable to store the value of Telematic data
     */
    private byte [] mTelematicData;

    /**
     * @brief Parameterized constructor.
     */
    protected TelematicSettingRequest(Parcel in) {
        mRequestType = in.readInt();
        mTelematicData = in.createByteArray();
        mRequestResult = in.readInt();
    }

    /**
     * @brief Default constructor.
     *
     */
    public TelematicSettingRequest() {}

    /**
     * @brief Getter method to get the value of Telematic Request Type.
     * @return int : Value of  Telematic Request Type.
     */
    public int getRequestType() {
        return mRequestType;
    }

    /**
     * @brief Setter method to set the value of Telematic Request Type.
     * @param  requestType : Value of Telematic Request Type.
     */
    public void setRequestType(int requestType) {
        this.mRequestType = requestType;
    }

    /**
     * @brief Getter method to get the value of Telematic data.
     * @return byte[] : Value of  Telematic data.
     */
    public byte[] getTelematicData() {
        byte[] temp = mTelematicData;
        return temp;
    }

    /**
     * @brief Setter method to set the value of Telematic data.
     * @param  telematicData : Value of  Telematic data.
     */
    public void setTelematicData(byte[] telematicData) {
        byte[] temp = null;
        if (telematicData != null) {
            temp = telematicData.clone();
        }
        this.mTelematicData = temp;
    }

    /**
     * @brief Getter method to get the value of Telematic Request Result.
     * @return int : Value of  TTelematic Request Result
     */
    public int getRequestResult() {
        return mRequestResult;
    }

    /**
     * @brief Setter method to set the value of Telematic Request Result.
     * @param  requestResult : Value of Telematic Request Result.
     */
    public void setRequestResult(int requestResult) {
        this.mRequestResult = requestResult;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeInt(mRequestType);
        dest.writeByteArray(mTelematicData);
        dest.writeInt(mRequestResult);
    }

    @Override
    public int describeContents() {
        return 0;
    }

}
