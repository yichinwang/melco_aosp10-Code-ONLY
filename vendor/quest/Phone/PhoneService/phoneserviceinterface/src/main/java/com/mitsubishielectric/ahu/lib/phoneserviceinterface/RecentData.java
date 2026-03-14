/**
 * @file      RecentData.java
 * @brief     This class is used to exchange recent contact information to HMI via AIDL.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Reshma C R
 */

package com.mitsubishielectric.ahu.lib.phoneserviceinterface;

import android.os.Parcel;
import android.os.Parcelable;

import java.util.ArrayList;
import java.util.List;

/**
 * @brief Class used for handling the recents call details.
 */
public final class RecentData implements Parcelable {

    /**
     * it is a creator anonymous class
     */
    public static final Creator<RecentData> CREATOR = new Creator<RecentData>() {
        @Override
        public RecentData createFromParcel(Parcel in) {
            return new RecentData(in);
        }

        @Override
        public RecentData[] newArray(int size) {
            return new RecentData[size];
        }
    };

    /**
     * Variable used for storing recent call contact name.
     */
    private String mRecentContactName;

    /**
     * Variable used for storing recent call type.
     */
    private String mRecentCallType;

    /**
     * Variable used for storing recent call date.
     */
    private String mRecentCallDate;

    /**
     * Variable used for storing recent call date along with timestamp.
     */
    private String mRecentCallDateTime;

    /**
     * Variable used for storing recent call contact number.
     */
    private String mRecentContactNumber;

    /**
     * Variable used for storing recent call contact id.
     */
    private String mRecentContactId;

    /**
     * Variable used for storing particular recent call log count.
     */
    private String mRecentCallLogCount;

    /**
     * Variable used for setting number favorite or not.
     */
    private boolean mIsFavorite;

    /**
     * Instance to store Contact Id
     */
    private int mContactId;

    /**
     * Variable used to check if an item is enabled or not.
     */
    private boolean mIsItemEnabled;

    /**
     * Variable used for storing device id.
     */
    private String mDeviceId;

    /**
     * Variable for keeping phone number and type list.
     */
    private List<ContactNumber> mContactNumbers = new ArrayList<>();

    /**
     * @brief Default Constructor
     */
    public RecentData() {

    }

    /**
     * @brief Used to parse device data
     * @param in: Parcel Object.
     */
    private RecentData(Parcel in) {
        readFromParcel(in);
    }
    
    /**
     * @brief Method to describe contents
     * @return int: bitmask indicating the set of special object types marshaled
     * by this Parcelable object instance.
     */
    @Override
    public int describeContents() {
        return PhoneConstants.DEFAULT_DESCRIPTOR_VALUE;
    }

    /**
     * @brief Method for using write to parcel
     * @param dest:  Parcel object
     * @param flags: type int
     */
    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeString(mRecentContactName);
        dest.writeString(mRecentCallType);
        dest.writeString(mRecentCallDate);
        dest.writeString(mRecentCallDateTime);
        dest.writeString(mRecentContactNumber);
        dest.writeString(mRecentContactId);
        dest.writeString(mRecentCallLogCount);
        dest.writeInt(mIsFavorite ? PhoneConstants.DEFAULT_VALUE_ONE : PhoneConstants.DEFAULT_INDEX_ZERO);
        dest.writeInt(mContactId);
        dest.writeList(mContactNumbers);
        dest.writeString(mDeviceId);
    }

    /**
     * @brief Method used for getting the recent contact name.     *
     * @return String: Returns the contact name.
     */
    public String getRecentContactName() {
        return mRecentContactName;
    }

    /**
     * @brief Method used for setting the recent contact name.
     * @param recentContactName: Represents the recent contact name/number.
     */
    public void setRecentContactName(String recentContactName) {
        mRecentContactName = recentContactName;
    }

    /**
     * @brief Method used for getting the recent call type.
     * @return String: Returns the call type.
     */
    public String getRecentCallType() {
        return mRecentCallType;
    }

    /**
     * @brief Method used for setting the recent call type.
     * @param recentCallType: Returns the call type.
     */
    public void setRecentCallType(String recentCallType) {
        mRecentCallType = recentCallType;
    }

    /**
     * @brief Method used for getting the recent call date.
     * @return String: Returns the call date
     */
    public String getRecentCallDate() {
        return mRecentCallDate;
    }

    /**
     * @brief Method used for setting the recent call date.
     * @param recentCallDate: Represents the recent call date.
     */
    public void setRecentCallDate(String recentCallDate) {
        mRecentCallDate = recentCallDate;
    }

    /**
     * @brief Method used for getting the recent call date along with time stamp.
     * @return String: Returns the call date with time.
     */
    public String getRecentCallDateTime() {
        return mRecentCallDateTime;
    }

    /**
     * @brief Method used for setting the recent call date along with time stamp.
     * @param recentCallDateTime: Represents the recent call date with time.
     */
    public void setRecentCallDateTime(String recentCallDateTime) {
        mRecentCallDateTime = recentCallDateTime;
    }

    /**
     * @brief Method used for getting the recent call contact number.
     * @return String: Returns the call contact number.
     */
    public String getRecentContactNumber() {
        return mRecentContactNumber;
    }

    /**
     * @brief Method used for setting the recent call contact number.
     * @param recentContactNumber: Represents the recent call contact number.
     */
    public void setRecentContactNumber(String recentContactNumber) {
        mRecentContactNumber = recentContactNumber;
    }
    /**
     * @brief Method to get contact id of the related contact.
     * @return int: Id of contact.
     */
    public int getContactId() {
        return mContactId;
    }

    /**
     * @brief Method to set id of the related contact.
     * @param contactId: Contact id.
     */
    public void setContactId(int contactId) {
        this.mContactId = contactId;
    }

    /**
     * @brief Method used for getting the recent call contact id.
     * @return String: Returns the recent call contact id.
     */
    public String getRecentContactId() {
        return mRecentContactId;
    }

    /**
     * @brief Method used for setting the recent call contact id.
     * @param recentContactId: Represents the recent call contact id.
     */
    public void setRecentContactId(String recentContactId) {
        mRecentContactId = recentContactId;
    }

    /**
     * @brief Method is used to get the phone number and type of phone number.
     * @return List<ContactNumDetails>: List of objects of ContactNumDetails class
     */
    public List<ContactNumber> getContactNumbers() {
        return new ArrayList<>(mContactNumbers);
    }

    /**
     * @brief Method is used to set the phone number and type of phone number.
     * @param contactNumbers : Number and type of a phone contact.
     */
    public void setContactNumDetails(List<ContactNumber> contactNumbers) {
        if (contactNumbers != null) {
            mContactNumbers = new ArrayList<>(contactNumbers);
        }
    }

    /**
     * @brief Method used for getting the recent call log count for particular item.
     * @return String: Returns the recent call log count.
     */
    public String getRecentCallLogCount() {
        return mRecentCallLogCount;
    }

    /**
     * @brief Method used for setting the recent call log count for particular item.
     * @param recentCallLogCount: Represents the recent call log count.
     */
    public void setRecentCallLogCount(String recentCallLogCount) {
        mRecentCallLogCount = recentCallLogCount;
    }

    /**
     * @brief Method used to get a recent contact is favorite or not
     * @return int: True : if marked favorite else False.
     */
    public boolean isFavorite() {
        return mIsFavorite;
    }

    /**
     * @brief Method to set a number is favorite or not.
     * @param isFavorite : True : if marked favorite else False.
     */
    public void setIsFavorite(boolean isFavorite) {
        this.mIsFavorite = isFavorite;
    }

    /**
     * @brief Method to get status of a list item.
     * @return boolean : List item enabled status, True:enabled; False:disabled.
     */
    public boolean isItemEnabled() {
        return mIsItemEnabled;
    }

    /**
     * @brief Method to set whether the list item is enabled or not.
     * @param isItemEnabled : List item enabled status.
     */
    public void setItemEnabled(boolean isItemEnabled) {
        this.mIsItemEnabled = isItemEnabled;
    }

    /**
     * @brief Method used to get device id of recent data
     * @return String: device id.
     */
    public String getDeviceId() {
        return mDeviceId;
    }

    /**
     * @brief Method to set device id.
     * @param deviceId : device address.
     */
    public void setDeviceId(String deviceId) {
        this.mDeviceId = deviceId;
    }

    /**
     * @brief Reading from the parcel
     * @param in: Parcel object
     */
    void readFromParcel(Parcel in) {
        mRecentContactName = in.readString();
        mRecentCallType = in.readString();
        mRecentCallDate = in.readString();
        mRecentCallDateTime = in.readString();
        mRecentContactNumber = in.readString();
        mRecentContactId = in.readString();
        mRecentCallLogCount = in.readString();
        mIsFavorite = in.readInt() == PhoneConstants.DEFAULT_VALUE_ONE;
        mContactId = in.readInt();
        mContactNumbers = in.readArrayList(ContactNumber.class.getClassLoader());
        mDeviceId = in.readString();
    }
}
