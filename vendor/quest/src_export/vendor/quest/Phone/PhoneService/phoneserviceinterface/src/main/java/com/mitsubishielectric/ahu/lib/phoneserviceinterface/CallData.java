/**
 * @file        CallData.java
 * @brief       This class is used to exchange call information to HMI via AIDL
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Tony
 */

package com.mitsubishielectric.ahu.lib.phoneserviceinterface;

import android.os.Parcel;
import android.os.Parcelable;

import java.util.Objects;

/**
 * @brief This class is used to exchange call information to HMI via AIDL.
 */
public class CallData implements Parcelable {

    /**
     * it is a creator anonymous class
     */
    public static final Creator<CallData> CREATOR = new Creator<CallData>() {
        public CallData createFromParcel(Parcel in) {
            return new CallData(in);
        }

        public CallData[] newArray(int size) {
            return new CallData[size];
        }
    };

    /**
     * Call is active.
     */
    public static final int CALL_STATE_ACTIVE = 0;

    /**
     * Outgoing call that is being dialed right now.
     */
    public static final int CALL_STATE_DIALING = 2;

    /**
     * Incoming call that can be accepted or rejected.
     */
    public static final int CALL_STATE_INCOMING = 4;

    /**
     * Call that has been already terminated and should not be referenced as a valid call.
     */
    public static final int CALL_STATE_TERMINATED = 7;

    /**
     * Call is in Hold
     */
    public static final int CALL_STATE_HOLD = 8;

    /**
     * Variable to store call status.
     */
    private int mCallStatus;

    /**
     * Variable to store call number.
     */
    private String mCallNumber = "";

    /**
     * Variable to store call name.
     */
    private String mCallName = "";

    /**
     * Variable to store call index.
     */
    private int mCallId = -1;

    /**
     * Variable to store device address.
     */
    private String mDeviceId;

    /**
     * Variable to store the Call Id from Telecom
     */
    private String mTelecomCallId;

    /**
     * Variable to determine this call can be part of a conference call
     */
    private boolean mCanConference;

    /**
     * Variable to determine this call can be part of a CarPlay
     */
    private boolean mIsCarPlayCall = false;

    /**
     * Variable to determine this call is a conference call
     */
    private boolean mIsConference;

    /**
     * Variable to determine this call has any parent call
     */
    private boolean mHasParent;

    /**
     * Variable to determine this call has any child calls
     */
    private boolean mHasChildren;

    /**
     * Variable used to store ContactName information
     */
    private String mContactName;

    /**
     * Instance to store Contact Id
     */
    private int mContactId;

    /**
     * Variable to determine call duration
     */
    private long mCallDuration = PhoneConstants.INVALID_TYPE;

    /**
     * Variable to determine call disconnection cause.
     */
    private int mDisconnectCause = PhoneConstants.INVALID_TYPE;

    /**
     * @breif Getter for call duration
     * @return long : call duration
     */
    public long getCallDuration() {
        return mCallDuration;
    }

    /**
     * @breif Setter for call duration
     * @param duration : call duration
     * @param callStatus : status of the call
     */
    public void setCallDuration(long duration, int callStatus) {
        if (mCallDuration == PhoneConstants.INVALID_TYPE && (callStatus == CallData.CALL_STATE_ACTIVE
                || callStatus == CallData.CALL_STATE_HOLD)) {
            this.mCallDuration = duration;
        }
    }

    /**
     * @brief Default Constructor
     */
    public CallData() {
    }

    /**
     * @brief Constructor.
     * @param callStatus: status of the call
     * @param callNumber: called number
     * @param callId: call index
     * @param deviceId: device address
     * @param telecomCallId: telecom call id from Call
     * @param canConference: has capability to conference
     * @param isConference: is a conference
     * @param hasParent: has parent Call
     * @param hasChildren: has child calls
     */
    public CallData(int callStatus, String callNumber, int callId,
                    String deviceId, String telecomCallId, boolean canConference,
                    boolean isConference, boolean hasParent, boolean hasChildren) {
        mCallStatus = callStatus;
        mCallNumber = callNumber;
        mCallId = callId;
        mDeviceId = deviceId;
        mTelecomCallId = telecomCallId;
        mCanConference = canConference;
        mIsConference = isConference;
        mHasParent = hasParent;
        mHasChildren = hasChildren;
    }

    /**
     * @brief Constructor for parcelable.
     * @param in: values in Parcel.
     */
    private CallData(Parcel in) {
        mCallStatus = in.readInt();
        mCallId = in.readInt();
        mCallNumber = in.readString();
        mDeviceId = in.readString();
        mTelecomCallId = in.readString();
        mCanConference = in.readInt() != PhoneConstants.FALSE_EXPRESSION;
        mIsConference = in.readInt() != PhoneConstants.FALSE_EXPRESSION;
        mHasParent = in.readInt() != PhoneConstants.FALSE_EXPRESSION;
        mHasChildren = in.readInt() != PhoneConstants.FALSE_EXPRESSION;
        mCallName = in.readString();
        mIsCarPlayCall = in.readInt() != PhoneConstants.FALSE_EXPRESSION;
        mDisconnectCause = in.readInt();
        mContactName = in.readString();
        mContactId = in.readInt();
    }

    /**
     * @brief Describe the kinds of special objects contained in this Parcelable.
     * @return int: a bitmask indicating the set of special object types marshaled
     * by this Parcelable object instance.
     */
    @Override
    public int describeContents() {
        return PhoneConstants.DEFAULT_INDEX_ZERO;
    }

    /**
     * @brief Flatten this object in to a Parcel.
     * @param dest: The Parcel in which the object should be written.
     * @param flags: Additional flags about how the object should be written.
     */
    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeInt(mCallStatus);
        dest.writeInt(mCallId);
        dest.writeString(mCallNumber);
        dest.writeString(mDeviceId);
        dest.writeString(mTelecomCallId);
        dest.writeInt(mCanConference ? PhoneConstants.TRUE_EXPRESSION : PhoneConstants.FALSE_EXPRESSION);
        dest.writeInt(mIsConference ? PhoneConstants.TRUE_EXPRESSION : PhoneConstants.FALSE_EXPRESSION);
        dest.writeInt(mHasParent ? PhoneConstants.TRUE_EXPRESSION : PhoneConstants.FALSE_EXPRESSION);
        dest.writeInt(mHasChildren ? PhoneConstants.TRUE_EXPRESSION : PhoneConstants.FALSE_EXPRESSION);
        dest.writeString(mCallName);
        dest.writeInt(mIsCarPlayCall ? PhoneConstants.TRUE_EXPRESSION : PhoneConstants.FALSE_EXPRESSION);
        dest.writeInt(mDisconnectCause);
        dest.writeString(mContactName);
        dest.writeInt(mContactId);
    }

    /**
     * @brief Returns a hash code value for the object.
     * @return int: a hash code value for this object.
     */
    @Override
    public int hashCode() {
        return Objects.hash(mCallStatus,
                mCallId,
                mCallNumber,
                mDeviceId,
                mTelecomCallId,
                mCanConference,
                mIsConference,
                mHasParent,
                mHasChildren,
                mCallName,
                mIsCarPlayCall,
                mContactName,
                mContactId);
    }

    /**
     * @brief Indicates whether some other object is "equal to" this one.
     * @param obj: the reference object with which to compare.
     * @return boolean: true if this object is the same as the obj argument, false otherwise.
     */
    @Override
    public boolean equals(Object obj) {
        if (obj == null) {
            return false;
        }

        if (this.getClass() != obj.getClass()) {
            return false;
        }

        if (getCallStatus() != ((CallData) obj).getCallStatus()
                || (!getCallNumber().equals(((CallData) obj).getCallNumber()))
                || (!getDeviceId().equals(((CallData) obj).getDeviceId()))
                || getCallId() != ((CallData) obj).getCallId()
                || (!getTelecomCallId().equals(((CallData) obj).getTelecomCallId()))
                || getIsConference() != ((CallData) obj).getIsConference()
                || getHasChildren() != ((CallData) obj).getHasChildren()
                || getHasParent() != ((CallData) obj).getHasParent()
                || getCanConference() != ((CallData) obj).getCanConference()
                || (!getCallName().equals(((CallData) obj).getCallName()))
                || getIsCarPlayCall() != ((CallData) obj).getIsCarPlayCall()
                || (!getContactName().equals(((CallData) obj).getContactName()))
                || getContactId() != ((CallData) obj).getContactId()) {
            return false;
        }


        return true;
    }

    /**
     * @breif Function to get the valuse of member varibales in a String
     * @return String: String value of calldata {CallStatus,
     * CallId,CallNumber,DeviceId,TelecomCallId,CanConferance,IsConferance,
     * HasParent,HasChild,CallName,IsCarPlayCall}
     */
    @Override
    public String toString() {
        return "CallData{" +
                " st=" + mCallStatus +
                ", id=" + mCallId +
                ", DId='" + mDeviceId + '\'' +
                ", TId='" + mTelecomCallId + '\'' +
                ", canConf:" + (mCanConference ? PhoneConstants.TRUE_EXPRESSION
                : PhoneConstants.FALSE_EXPRESSION) +
                ", isConf:" + (mIsConference ? PhoneConstants.TRUE_EXPRESSION
                : PhoneConstants.FALSE_EXPRESSION) +
                ", hasP:" + (mHasParent ? PhoneConstants.TRUE_EXPRESSION
                : PhoneConstants.FALSE_EXPRESSION) +
                ", hasC:" + (mHasChildren ? PhoneConstants.TRUE_EXPRESSION
                : PhoneConstants.FALSE_EXPRESSION) +
                ", isCp:" + (mIsCarPlayCall ? PhoneConstants.TRUE_EXPRESSION
                : PhoneConstants.FALSE_EXPRESSION) +
                "disRsn:" + mDisconnectCause +
                "conID:" + mContactId +
                '}';
    }

    /**
     * @breif Function to get the values of name and number in a String
     * @return String: String which contains the values
     */
    public String callDataValues() {
        return "\n" + "CallData{" + '\''
                + ", conName:" + mContactName + '\''
                + ", mCallName=" + mCallName + '\''
                + ", mCallNumber='" + mCallNumber
                + '}';
    }

    /**
     * @brief Function to get the call has any parent call
     * @return boolean: true if has parent otherwise false
     */
    public boolean getHasParent() {
        return mHasParent;
    }

    /**
     * @brief Function to set the call has any parent call
     * @param hasParent: True if has parent, otherwise false
     */
    public void setHasParent(boolean hasParent) {
        mHasParent = hasParent;
    }

    /**
     * @brief Function to get the call has any child calls
     * @return boolean: true if has child otherwise false
     */
    public boolean getHasChildren() {
        return mHasChildren;
    }

    /**
     * @brief Function to set the call has any child calls
     * @param hasChildren: True if has child, otherwise false
     */
    public void setHasChildren(boolean hasChildren) {
        mHasChildren = hasChildren;
    }

    /**
     * @brief Get function to know if the call can initiate a conference
     * @return boolean: true if possible otherwise false
     */
    public boolean getCanConference() {
        return mCanConference;
    }

    /**
     * @brief Set the status if the call can initiate a conference
     * @param canConference: True if possible, otherwise false
     */
    public void setCanConference(boolean canConference) {
        mCanConference = canConference;
    }

    /**
     * @brief Function to know whether this call is a conference call
     * @return boolean: true if conference otherwise false
     */
    public boolean getIsConference() {
        return mIsConference;
    }

    /**
     * @brief Function to set the status of call is a conference
     * @param isConference: True if conference, otherwise false
     */
    public void setIsConference(boolean isConference) {
        mIsConference = isConference;
    }

    /**
     * @brief Function to get The Telecom call id
     * @return boolean: TelecomId of the call
     */
    public String getTelecomCallId() {
        return mTelecomCallId;
    }

    /**
     * @brief Function to set the Telecom Call id
     * @param telecomCallId: Telecom call id from call
     */
    public void setTelecomCallId(String telecomCallId) {
        mTelecomCallId = telecomCallId;
    }

    /**
     * @brief get function for call status
     * @return int: call status
     */
    public int getCallStatus() {
        return mCallStatus;
    }

    /**
     * @brief set function for call status
     */
    public void setCallStatus(int mCallStatus) {
        this.mCallStatus = mCallStatus;
    }

    /**
     * @brief get function for call number
     * @return String: called number
     */
    public String getCallNumber() {
        return mCallNumber;
    }

    /**
     * @brief set function for call number
     */
    public void setCallNumber(String mCallNumber) {
        this.mCallNumber = mCallNumber;
    }

    /**
     * @brief set function for call number
     * @param callerName: Contains the caller name.
     */
    public void setCallName(String callerName) {
        this.mCallName = callerName;
    }

    /**
     * @brief get function for caller name
     * @return String: caller name
     */
    public String getCallName() {
        return mCallName;
    }

    /**
     * @brief Set the carPlay call status
     * @param isCarPlayCall: True if CarPlay call, otherwise false
     */
    public void setCarPlayStatus(boolean isCarPlayCall) {
        mIsCarPlayCall = isCarPlayCall;
    }

    /**
     * @brief Function to know whether this call is CarPlay call or not
     * @return boolean: true if CarPlay call otherwise false
     */
    public boolean getIsCarPlayCall() {
        return mIsCarPlayCall;
    }

    /**
     * @brief get function for call index
     * @return int: call index
     */
    public int getCallId() {
        return mCallId;
    }

    /**
     * @brief set function for call index
     */
    public void setCallId(int mCallId) {
        this.mCallId = mCallId;
    }

    /**
     * @brief get function for device address
     * @return String: device address
     */
    public String getDeviceId() {
        return mDeviceId;
    }

    /**
     * @brief set function for device address
     */
    public void setDeviceId(String mDeviceId) {
        this.mDeviceId = mDeviceId;
    }

    /**
     * @brief to set call disconnection cause.
     * @param disconnectCause : integer value for the same.
     */
    public void setCallDisconnectionCause(int disconnectCause) {
        this.mDisconnectCause = disconnectCause;
    }

    /**
     * @brief Method used to get call disconnect cause.
     * @return int : cause.
     */
    public int getCallDisconnectionCause() {
        return mDisconnectCause;
    }

    /**
     * @brief Function used to get ContactName data
     * @return string : ContactName
     */
    public String getContactName() {
        return mContactName;
    }

    /**
     * @brief Function used to set Contact Name information
     * @param contactName : Instance represents contact name data
     */
    public void setContactName(String contactName) {
        this.mContactName =  contactName;
    }

    /**
     * @brief Function used to get ContactID
     * @return int : Represents ContactID
     */
    public int getContactId() {
        return mContactId;
    }

    /**
     * @brief Function used to set ContactId
     * @param contactId : Contact ID available in DB
     */
    public void setContactId(int contactId) {
        this.mContactId = contactId;
    }
}
