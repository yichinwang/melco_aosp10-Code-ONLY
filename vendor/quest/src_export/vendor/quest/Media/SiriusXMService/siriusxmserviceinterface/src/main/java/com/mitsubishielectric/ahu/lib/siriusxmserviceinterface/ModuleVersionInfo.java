/*
 * @file      ModuleVersionInfo.java
 * @brief     This is the class for Module version
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Sandra
 */

package com.mitsubishielectric.ahu.lib.siriusxmserviceinterface;

import android.os.Parcel;
import android.os.Parcelable;

/**
 * @brief This class is get module version details.
 */
public class ModuleVersionInfo implements Parcelable{

    /**
     * @brief Interface that must be implemented and provided as a public CREATOR
     *        field that generates instances of Parcelable class from a Parcel.
     */
    public static final Creator<ModuleVersionInfo> CREATOR = new Creator<ModuleVersionInfo>() {
        @Override
        public ModuleVersionInfo createFromParcel(Parcel in) {
            return new ModuleVersionInfo(in);
        }

        @Override
        public ModuleVersionInfo[] newArray(int size) {
            return new ModuleVersionInfo[size];
        }
    };

    /**
     * Member to store module type Id.
     */
    private String mModeTypeId;

    /**
     * Member to store ModHwRev.
     */
    private String mModHwRev;

    /**
     * Member to store ModSwRev.
     */
    private String mModSwRev;

    /**
     * Member to store SxiRev.
     */
    private String mSxiRev;

    /**
     * Member to store bbRev.
     */
    private String mBbRev;

    /**
     * Member to store hdecRev.
     */
    private String mHdecRev;

    /**
     * Member to store rfRev.
     */
    private String mRfRev;

    /**
     * Member to store capabilities.
     */
    private CapabilityInfo mCapability;

    /**
     * @brief  Empty constructor for ModuleVersionInfo
     */
    public ModuleVersionInfo() {

    }

    /**
     * @brief Constructor for parcel class
     * @param in: parcel object
     */
    protected ModuleVersionInfo(Parcel in) {
        mModeTypeId = in.readString();
        mModHwRev = in.readString();
        mModSwRev = in.readString();
        mSxiRev = in.readString();
        mBbRev = in.readString();
        mHdecRev = in.readString();
        mRfRev = in.readString();
        mCapability = in.readParcelable(CapabilityInfo.class.getClassLoader());
    }

    /**
     * @brief  Describe the kinds of special objects contained in this Parcelable
     *         instance's marshaled representation. For example, if the object will
     *         include a file descriptor in the output of {@link #writeToParcel(Parcel, int)},
     *         the return value of this method must include the
     *         @link #CONTENTS_FILE_DESCRIPTOR} bit.
     * @return int : a bitmask indicating the set of special object types marshaled
     *         by this Parcelable object instance.
     */
    @Override
    public int describeContents() {
        return 0;
    }

    /**
     * @brief Flatten this object in to a Parcel.
     * @param parcel : The Parcel in which the object should be written.
     * @param flags : Additional flags about how the object should be written.
     *        May be 0 or {@link #PARCELABLE_WRITE_RETURN_VALUE}.
     */
    @Override
    public void writeToParcel(Parcel parcel, int flags) {
        parcel.writeString(mModeTypeId);
        parcel.writeString(mModHwRev);
        parcel.writeString(mModSwRev);
        parcel.writeString(mSxiRev);
        parcel.writeString(mBbRev);
        parcel.writeString(mHdecRev);
        parcel.writeString(mRfRev);
        parcel.writeParcelable(mCapability, flags);
    }

    /**
     * @brief Method to get mode type id.
     * @return String : Returns mode type id.
     */
    public String getModTypeId() {
        return mModeTypeId;
    }

    /**
     * @brief Method to set mode type id.
     * @param modeTypeId String : Mode type id.
     */
    public void setModeTypeId(String modeTypeId) {
        mModeTypeId = Utils.getString(modeTypeId);
    }

    /**
     * @brief Method to get mode hw rev.
     * @return String : Returns modhwrev.
     */
    public String getModHwRev() {
        return mModHwRev;
    }

    /**
     * @brief Method to set modHwRev.
     * @param modHwRev String : ModHwRev.
     */
    public void setModHwRev(String modHwRev) {
        mModHwRev = Utils.getString(modHwRev);
    }

    /**
     * @brief Method to get ModSwRev.
     * @return String : Returns ModSwRev.
     */
    public String getModSwRev() {
        return mModSwRev;
    }

    /**
     * @brief Method to set modSwRev.
     * @param modSwRev String : ModSwRev.
     */
    public void setModSwRev(String modSwRev) {
        mModSwRev = Utils.getString(modSwRev);
    }

    /**
     * @brief Method to get SxiRev.
     * @return String : Returns SxiRev.
     */
    public String getSxiRev() {
        return mSxiRev;
    }

    /**
     * @brief Method to set SxiRev.
     * @param sxiRev String : SxiRev.
     */
    public void setSxiRev(String sxiRev) {
        mSxiRev = Utils.getString(sxiRev);
    }

    /**
     * @brief Method to get bbRev.
     * @return String : Returns bbRev.
     */
    public String getBbRev() {
        return mBbRev;
    }

    /**
     * @brief Method to set bbRev.
     * @param bbRev String : bbRecv.
     */
    public void setBbRev(String bbRev) {
        mBbRev = Utils.getString(bbRev);
    }

    /**
     * @brief Method to get HdecRev.
     * @return String : Returns HdecRev.
     */
    public String getHdecRev() {
        return mHdecRev;
    }

    /**
     * @brief Method to set hdecRev.
     * @param hdecRev String : HdecRev.
     */
    public void setHdecRev(String hdecRev) {
        mHdecRev = Utils.getString(hdecRev);
    }

    /**
     * @brief Method to get rfRev.
     * @return String : Returns rfRev.
     */
    public String getRfRev() {
        return mRfRev;
    }

    /**
     * @brief Method to set rfRev.
     * @param rfRev String : rfRev.
     */
    public void setRfRev(String rfRev) {
        mRfRev = Utils.getString(rfRev);
    }

    /**
     * @brief Method to get radio capabilities.
     * @return CapabilityInfo : Return capabilities.
     */
    public CapabilityInfo getCapability() {
        return mCapability;
    }

    /**
     * @brief Method to set radio capabilities.
     * @param capability CapabilityInfo : Capability.
     */
    public void setCapability(CapabilityInfo capability) {
        mCapability = capability;
    }
}
