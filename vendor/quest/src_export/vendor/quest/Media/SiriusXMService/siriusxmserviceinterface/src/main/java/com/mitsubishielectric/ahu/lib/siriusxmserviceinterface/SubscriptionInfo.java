/*
 * @file      SubscriptionInfo.java
 * @brief     This is the class for Subscription information
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Sandra
 */

package com.mitsubishielectric.ahu.lib.siriusxmserviceinterface;

import android.os.Parcel;
import android.os.Parcelable;

public class SubscriptionInfo implements Parcelable{

    /**
     * @brief Interface that must be implemented and provided as a public CREATOR
     *        field that generates instances of Parcelable class from a Parcel.
     */
    public static final Creator<SubscriptionInfo> CREATOR = new Creator<SubscriptionInfo>() {
        @Override
        public SubscriptionInfo createFromParcel(Parcel in) {
            return new SubscriptionInfo(in);
        }

        @Override
        public SubscriptionInfo[] newArray(int size) {
            return new SubscriptionInfo[size];
        }
    };

    /**
     * Member to store subscription status.
     */
    private String mSubscriptionStatus;

    /**
     * Member to store reason code.
     */
    private int mReasonCode;

    /**
     * Member to store suspend date.
     */
    private String mSuspendDate;

    /**
     * Member to store phone.
     */
    private String mPhone;

    /**
     * Member to store satellite subscription id.
     */
    private String mSatelliteSubscriptionId;

    /**
     * Member to store reason text.
     */
    private String mReasonText;

    /**
     * @brief  Empty constructor for SubscriptionInfo
     */
    public SubscriptionInfo() {

    }

    /**
     * @brief Constructor for parcel class
     * @param in: parcel object
     */
    protected SubscriptionInfo(Parcel in) {
        mSubscriptionStatus = in.readString();
        mReasonCode = in.readInt();
        mSuspendDate = in.readString();
        mPhone = in.readString();
        mSatelliteSubscriptionId = in.readString();
        mReasonText = in.readString();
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
        parcel.writeString(mSubscriptionStatus);
        parcel.writeInt(mReasonCode);
        parcel.writeString(mSuspendDate);
        parcel.writeString(mPhone);
        parcel.writeString(mSatelliteSubscriptionId);
        parcel.writeString(mReasonText);
    }

    /**
     * @brief Method to get subscription status.
     * @return String : Subscription Status.
     */
    public String getSubscriptionStatus() {
        return mSubscriptionStatus;
    }

    /**
     * @brief Method to set subscription status.
     * @param subscriptionStatus String : Subscription Status.
     */
    public void setSubscriptionStatus(String subscriptionStatus) {
        mSubscriptionStatus = Utils.getString(subscriptionStatus);
    }

    /**
     * @brief Method to get reason code.
     * @return int : Reason code.
     */
    public int getReasonCode() {
        return mReasonCode;
    }

    /**
     * @brief Method to set reason code.
     * @param reasonCode int : Reason code.
     */
    public void setReasonCode(int reasonCode) {
        mReasonCode = reasonCode;
    }

    /**
     * @brief Method to get suspend date.
     * @return String : Returns suspend date.
     */
    public String getSuspendDate() {
        return mSuspendDate;
    }

    /**
     * @brief Method to set suspend date.
     * @param suspendDate String : Suspend date.
     */
    public void setSuspendDate(String suspendDate) {
        mSuspendDate = Utils.getString(suspendDate);
    }

    /**
     * @brief Method to get phone details.
     * @return String : Returns phone details.
     */
    public String getPhoneNum() {
        return mPhone;
    }

    /**
     * @brief Method to set phone details.
     * @param phone String : Phone details.
     */
    public void setPhone(String phone) {
        mPhone = Utils.getString(phone);
    }

    /**
     * @brief Method to get Satellite Subscription Id.
     * @return String : Returns Satellite Subscription Id.
     */
    public String getSatelliteSubscriptionId() {
        return mSatelliteSubscriptionId;
    }

    /**
     * @brief Method to set Satellite Subscription Id.
     * @param satelliteSubscriptionId String : Satellite Subscription Id.
     */
    public void setSatelliteSubscriptionId(String satelliteSubscriptionId) {
        mSatelliteSubscriptionId = Utils.getString(satelliteSubscriptionId);
    }

    /**
     * @brief Method to get Reason Text.
     * @return String : Returns ReasoText.
     */
    public String getReasonText() {
        return mReasonText;
    }

    /**
     * @brief Method to set Reason Text.
     * @param reasonText String : Reason Text.
     */
    public void setReasonText(String reasonText) {
        mReasonText = Utils.getString(reasonText);
    }
}
