/**
 * @file        FavoriteContactData.java
 * @brief       This class contains details of favorite contacts.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Praseeda .T
 */
package com.mitsubishielectric.ahu.lib.phoneserviceinterface;

import android.os.Parcel;
import android.os.Parcelable;


import java.io.Serializable;

/**
 * @brief This class contains details of favorite contacts.
 */
public class FavoriteContactData implements Serializable, Parcelable {
    /**
     * it is a creator anonymous class
     */
    public static final Creator<FavoriteContactData> CREATOR = new Creator<FavoriteContactData>() {
        @Override
        public FavoriteContactData createFromParcel(Parcel in) {
            return new FavoriteContactData(in);
        }

        @Override
        public FavoriteContactData[] newArray(int size) {
            return new FavoriteContactData[size];
        }
    };

    /**
     * Tag shortcut.
     */
    private static final String TAG_SHORTCUT = "SHORTCUT";

    /**
     * Variable used to store display name.
     */
    private String mDisplayName;
    /**
     * Variable used to store contact type.
     */
    private int mContactType;
    /**
     * Variable used to store contact number.
     */
    private String mContactNumber;
    /**
     * Variable used to store PBAP device id.
     */
    private String mDeviceId;

    /**
     * Variable used to store user profile device id.
     */
    private String mProfileId;

    /**
     * Instance to store Contact Id
     */
    private int mContactId;
    /**
     * Variable used to store list position.
     */
    private int mPosition;

    /**
     * Variable used to store contact position in list.
     */
    private int mContactPosition;

    /**
     * Variable to store whether this a shortcut or not.
     */
    private boolean mIsShortCut;

    /**
     * Variable used to store shortcut id if is shortcut object.
     */
    private String mShortcutId;

    /**
     * Variable used to store display first name.
     */
    private String mFirstName;

    /**
     * Variable used to store display last name.
     */
    private String mLastName;

    /**
     * @brief Default Constructor
     */
    public FavoriteContactData() {
    }

    /**
     * @brief Used to parse FavoriteContactData.
     * @param in: Parcel object.
     */
    protected FavoriteContactData(Parcel in) {
        mDisplayName = in.readString();
        mContactType = in.readInt();
        mContactNumber = in.readString();
        mDeviceId = in.readString();
        mProfileId = in.readString();
        mContactId = in.readInt();
        mPosition = in.readInt();
        mContactPosition = in.readInt();
        mIsShortCut = in.readInt() != PhoneConstants.DEFAULT_INDEX_ZERO;
        mShortcutId = in.readString();
        mFirstName = in.readString();
        mLastName = in.readString();
    }

    /**
     * @brief Overridden Method to compare between two FavoriteContactData objects
     * @param obj: Object to compare.
     * @return boolean: Return True if both objects have same values else False.
     */
    @Override
    public boolean equals(Object obj) {
       boolean isEqual = false;
       if ((obj != null) && (this.getClass() == obj.getClass())) {
           FavoriteContactData favoriteContactData = (FavoriteContactData) obj;
           if (favoriteContactData.getDisplayName()!= null && favoriteContactData.getDisplayName()
                   .equals(getDisplayName()) && favoriteContactData.getContactNumber() != null &&
                   favoriteContactData.getContactNumber().equals(getContactNumber()) &&
                   favoriteContactData.getContactType() == getContactType() &&
                   favoriteContactData.getDeviceId() != null && favoriteContactData.getDeviceId()
                   .equals(getDeviceId()) && favoriteContactData.getProfileId() != null &&
                   favoriteContactData.getProfileId().equals(getProfileId())) {
               isEqual = true;
           }
       }

       return isEqual;
    }

    /**
     * @brief Method to describe contents.
     * @return int: bitmask indicating the set of special object types marshaled
     * by this Parcelable object instance.
     */
    @Override
    public int describeContents() {
        return PhoneConstants.DEFAULT_DESCRIPTOR_VALUE;
    }

    /**
     * @brief Method used to get the first name.
     * @return String: First name of the contact.
     */
    public String getFirstName() {
        return mFirstName;
    }

    /**
     * @brief Method is used to set the first name.
     * @param firstName: display name in one contact.
     */
    public void setFirstName(String firstName) {
        this.mFirstName = firstName;
    }

    /**
     * @brief Method used to get a last name.
     * @return String: last name of the contact.
     */
    public String getLastName() {
        return mLastName;
    }

    /**
     * @brief Method is used to set the last name.
     * @param lastName: last name in one contact.
     */
    public void setLastName(String lastName) {
        this.mLastName = lastName;
    }

    /**
     * @brief Method used to get the Display name.
     * @return String: Display name of the contact.
     */
    public String getDisplayName() {
        return mDisplayName;
    }

    /**
     * @brief Method is used to set the display name.
     * @param displayName: display name in one contact.
     */
    public void setDisplayName(String displayName) {
        this.mDisplayName = displayName;
    }

    /**
     * @brief Method used to get a phone number type.
     * @return int: Phone number type of a contact(HOME/MOBILE/WORK/OTHERS).
     */
    public int getContactType() {
        return mContactType;
    }

    /**
     * @brief Method used to set a phone number type.
     * @param contactType: Phone number type of a contact(HOME/MOBILE/WORK/OTHERS).
     */
    public void setContactType(int contactType) {
        this.mContactType = contactType;
    }

    /**
     * @brief Method used to get a phone number.
     * @return String: Phone number of a contact.
     */
    public String getContactNumber() {
        return mContactNumber;
    }

    /**
     * @brief Method used to set  phone number.
     * @param contactNumber: Phone number of the contact.
     */
    public void setContactNumber(String contactNumber) {
        this.mContactNumber = contactNumber;
    }

    /**
     * @brief Method used to get a device id.
     * @return String: Device id of the contact.
     */
    public String getDeviceId() {
        return mDeviceId;
    }

    /**
     * @brief Method used to set device id.
     * @param deviceId: Active device id.
     */
    public void setDeviceId(String deviceId) {
        this.mDeviceId = deviceId;
    }

    /**
     * @brief Method to get a profile id.
     * @return String: Profile id of the user.
     */
    public String getProfileId() {
        return mProfileId;
    }

    /**
     * @brief Method to set profile id.
     * @param profileId: User profile id.
     */
    public void setProfileId(String profileId) {
        this.mProfileId = profileId;
    }

    /**
     * @brief Method  to get position of the contact.
     * @return int: Position of contact.
     */
    public int getPosition() {
        return mPosition;
    }

    /**
     * @brief Method  to set position of contact in list.
     * @param position: Position of this contact.
     */
    public void setPosition(int position) {
        this.mPosition = position;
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
     * @brief Method to get contact position of the related contact.
     * @return int: Position of contact in list.
     */
    public int getContactPosition() {
        return mContactPosition;
    }

    /**
     * @brief Method to set position of the related contact.
     * @param contactPosition: Position of contact in list.
     */
    public void setContactPosition(int contactPosition) {
        this.mContactPosition = contactPosition;
    }

    /**
     * @brief Method to get whether the contact is shortcut.
     * @return isShortCut: boolean flag.
     */
    public boolean isShortCut() {
        return mIsShortCut;
    }

    /**
     * @brief Method to set whether the contact is shortcut.
     * @param isShortCut: boolean flag.
     */
    public void setIsShortCut(boolean isShortCut) {
        this.mIsShortCut = isShortCut;
    }

    /**
     * @brief Method to get a shortcut Id.
     * @return String: Shortcut Id generated when adding shortcut.
     */
    public String getShortcutId() {
        return mShortcutId;
    }

    /**
     * @brief Method to set shortcut Id.
     * @param shortcutId: Shortcut Id.
     */
    public void setShortcutId(String shortcutId) {
        this.mShortcutId = shortcutId;
    }


    /**
     * @brief Method for using write to parcel
     * @param parcel:  Parcel object
     * @param i: Represents flags.
     */
    @Override
    public void writeToParcel(Parcel parcel, int i) {
        parcel.writeString(mDisplayName);
        parcel.writeInt(mContactType);
        parcel.writeString(mContactNumber);
        parcel.writeString(mDeviceId);
        parcel.writeString(mProfileId);
        parcel.writeInt(mContactId);
        parcel.writeInt(mPosition);
        parcel.writeInt(mContactPosition);
        parcel.writeInt(mIsShortCut ? PhoneConstants.DEFAULT_VALUE_ONE : PhoneConstants.DEFAULT_INDEX_ZERO);
        parcel.writeString(mShortcutId);
        parcel.writeString(mFirstName);
        parcel.writeString(mLastName);
    }

    /**
     * @brief Method to generate unique hashcode of the contact.
     * @return int: Unique hashcode of the contact.
     */
    @Override
    public int hashCode() {
        String hashString = getDisplayName() + getContactNumber() + getContactType()
                + getProfileId() + getDeviceId();
        if (isShortCut()) {
            hashString = hashString + TAG_SHORTCUT;
        }
        return hashString.hashCode();
    }

    /**
     * @brief Method to generate string from the field values of the contact.
     * @return String: String format of FavoriteContactData.
     */
    @Override
    public String toString() {
        return "\n"
                +  "Type "   + getContactType()   + "\n"
                +  "Device " + getDeviceId()      + "\n"
                +  "Profile" + getProfileId()     + "\n"
                +  "Index"   + getPosition()      + "\n"
                +  "Short"   + isShortCut()       + "\n"
                +  "ShortCutId"   + getShortcutId()       + "\n"
                +  "listPos"   + getContactPosition()       + "\n"
                +  "Contact Id"   + getContactId()       + "\n";

    }

    /**
     * @brief Function to get the values of name and number in a String
     * @return String: String which contains the values
     */
    public String favPersonalData() {
        return "\n" + "FavContactData{" + '\''
                +  "FirstName "   + getFirstName() + '\''
                + ", Name =" + getDisplayName() + '\''
                + ", Number='" + getContactNumber()
                + '}';
    }
}
