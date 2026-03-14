/**
 * @file       VenderInfo.java
 * @brief      This class is for storing Vendor Info
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Vivek Mampilly
 */

package com.mitsubishielectric.ahu.lib.radioserviceinterface;

import android.os.Parcel;
import android.os.Parcelable;

/**
 * @brief This class is for storing vendor information.
 */
public class VenderInfo implements Parcelable {

    /**
     * @brief Interface that must be implemented and provided as a public CREATOR
     *         field that generates instances of Parcelable class from a Parcel.
     */
    public static final Creator<VenderInfo> CREATOR = new Creator<VenderInfo>() {
        // Return the instances of  PresetInfo Parcelable class.
        @Override
        public VenderInfo createFromParcel(Parcel in) {
            return new VenderInfo(in);
        }

        // Return the the size of PresetInfo
        @Override
        public VenderInfo[] newArray(int size) {
            return new VenderInfo[size];
        }
    };

    /**
     * Variable to represent maker.
     */
    private String 	mMaker;

    /**
     * Variable to represent product.
     */
    private String 	mProduct;

    /**
     * Variable to represent version.
     */
    private String 	mVersion;

    /**
     * Variable to represent serial.
     */
    private String 	mSerial;

    /**
     * @brief Constructor for VenderInfo class.
     */
    public VenderInfo() {

    }

    /**
     * @brief Constructor for parcel class.
     * @param in : parcel object.
     */
    protected VenderInfo(Parcel in) {
        mMaker = in.readString();
        mProduct = in.readString();
        mVersion = in.readString();
        mSerial = in.readString();
    }

    /**
     * @brief  Method to get maker.
     * @return String : Maker name.
     */
    public String getMaker() {
        return mMaker;
    }

    /**
     * @brief Method to set maker.
     * @param maker : Maker name.
     */
    public void setMaker(String maker) {
        mMaker = maker;
    }

    /**
     * @brief  Method to get product.
     * @return String : Product name.
     */
    public String getProduct() {
        return mProduct;
    }

    /**
     * @brief Method to set product.
     * @param product : Product name.
     */
    public void setProduct(String product) {
        mProduct = product;
    }

    /**
     * @brief  Method to get version.
     * @return String : return version.
     */
    public String getVersion() {
        return mVersion;
    }

    /**
     * @brief Method to set version.
     * @param version : Version.
     */
    public void setVersion(String version) {
        mVersion = version;
    }

    /**
     * @brief  Method to get serial.
     * @return String : Serial.
     */
    public String getSerial() {
        return mSerial;
    }

    /**
     * @brief Method to set serial.
     * @param serial :  serial.
     */
    public void setSerial(String serial) {
        mSerial = serial;
    }

    /**
     * @brief  Describe the kinds of special objects contained in this
     *         Parcelable instance's marshaled representation.
     * @return int : Value zero.
     */
    @Override
    public int describeContents() {
        return 0;
    }

    /**
     * @brief Flatten this object in to a Parcel.
     * @param dest :  The Parcel in which the object should be written.
     * @param flags : Additional flags about how the object should be written.
     *               May be 0 or {@link #PARCELABLE_WRITE_RETURN_VALUE}.
     */
    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeString(mMaker);
        dest.writeString(mProduct);
        dest.writeString(mVersion);
        dest.writeString(mSerial);
    }

    /**
     * @Brief  Method to convert object to string.
     * @return String : VenderInfo in string.
     */
    @Override
    public String toString() {
        return "VenderInfo{" +
                "mMaker='" + mMaker + '\'' +
                ", mProduct='" + mProduct + '\'' +
                ", mVersion='" + mVersion + '\'' +
                ", mSerial='" + mSerial + '\'' +
                '}';
    }
}
