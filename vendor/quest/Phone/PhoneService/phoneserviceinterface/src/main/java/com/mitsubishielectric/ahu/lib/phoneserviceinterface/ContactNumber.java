/**
 * @file        ContactNumber.java
 * @brief       This class is used to exchange contact information to HMI via AIDL.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Karthika K S
 */

package com.mitsubishielectric.ahu.lib.phoneserviceinterface;

import android.os.Parcel;
import android.os.Parcelable;

/**
 * @brief This class is used get the contact number information.
 */
public class ContactNumber implements Parcelable {

    /**
     * it is a creator anonymous class
     */
    public static final Creator<ContactNumber> CREATOR = new Creator<ContactNumber>() {
        @Override
        public ContactNumber createFromParcel(Parcel in) {
            return new ContactNumber(in);
        }

        @Override
        public ContactNumber[] newArray(int size) {
            return new ContactNumber[size];
        }
    };

    /**
     * Instance represents number type
     */
    private int mNumberType;

    /**
     * Instance represents contact number
     */
    private String mNumber;

    /**
     * Variable used to store whether the phone number is marked favorite or not.
     */
    private boolean mIsFavorite;

    /**
     * Variable used to store whether the phone number is marked shortcut or not.
     */
    private boolean mIsShortcut;

    /**
     * Variable used to store favorited position.
     */
    private int mFavoritePosition;

    ////CACDF-145387: To store the shortcut id
    /**
     * Variable used to store shortcut id
     */
    private String mShortcutId;

    /**
     * @brief Used to parse Contact entry
     * @param in Parcel : Object of Parcel
     */
    private ContactNumber(Parcel in) {
        readFromParcel(in);
    }

    /**
     * @brief Used to parse Contact entry.
     */
    public ContactNumber() {
    }

    /**
     * @brief Reading from the parcel
     * @param in : in Parcel object
     */
    private void readFromParcel(Parcel in) {
        mNumberType = in.readInt();
        mNumber = in.readString();
        mIsFavorite = in.readInt() != PhoneConstants.DEFAULT_INDEX_ZERO;
        mIsShortcut = in.readInt() != PhoneConstants.DEFAULT_INDEX_ZERO;
    }

    /**
     * @brief Function used to get number type
     * @return int: Returns the contact number type.
     */
    public int getType() {
        return mNumberType;
    }

    /**
     * @brief Function used to set number type
     * @param type : Represents the contact number type.
     */
    public void setType(int type) {
        mNumberType = type;
    }

    /**
     * @brief Function used to get number
     * @return String: Returns the contact number.
     */
    public String getNumber() {
        return mNumber;
    }

    /**
     * @brief Method used to get a phone number is shortcut or not
     * @return boolean: True : if marked shortcut else False.
     */
    public boolean isShortcut() {
        return mIsShortcut;
    }

    /**
     * @brief Method to set a number is shortcut or not.
     * @param isShortcut : True : if marked shortcut else False.
     */
    public void setShortcut(boolean isShortcut) {
        this.mIsShortcut = isShortcut;
    }

    /**
     * @brief Function used to set number
     * @param number : Represents the contact number.
     */
    public void setNumber(String number) {
        mNumber = number.replaceAll(PhoneConstants.SINGLE_HYPHEN,
                PhoneConstants.EMPTY_CONTACT_NAME);
    }

    /**
     * @brief Method used to get a phone number is favorite or not
     * @return int: True : if marked favorite else False.
     */
    public boolean isFavorite() {
        return mIsFavorite;
    }

    /**
     * @brief Method to set a number is favorite or not.
     * @param isFavorite : True : if marked favorite else False.
     */
    public void setFavorite(boolean isFavorite) {
        this.mIsFavorite = isFavorite;
    }

    /**
     * @brief Method to getFavorited position
     * @return Integer : Favorited position
     */
    public int getFavoritePosition() {
        return mFavoritePosition;
    }

    /**
     * @brief Method to set favorite postion
     * @param favoritePosition favorite position
     */
    public void setFavoritePosition(int favoritePosition) {
        this.mFavoritePosition = favoritePosition;
    }

    /**
     * @brief Method to get shortcut id
     * @return String: Shortcut Id
     */
    public String getShortcutId() {
        //CACDF-145387: To return shortcut id
        return mShortcutId;
    }

    /**
     * @brief Method to set shortcut id
     * @param shortcutId: Shortcut Id
     */
    public void setShortcutId(String shortcutId) {
        ////CACDF-145387: To store shortcut id
        this.mShortcutId = shortcutId;
    }

    /**
     * @brief Method used compare with another ContactNumber object
     * @param object : Object which is required for comparison
     * @return boolean: Returns TRUE if both the objects are same else FALSE
     */
    @Override
    public boolean equals(Object object) {
        if (object == null) {
            return false;
        }
        if (this.getClass() != object.getClass()) {
            return false;
        }
        ContactNumber number = (ContactNumber) object;
        return (mNumber == number.mNumber || (mNumber != null && mNumber.equals(number.mNumber)))
                && mNumberType == number.mNumberType;
    }

    /**
     * @brief Function used to generate hash code of ContactNumber object
     * @return int: Represents contact hashcode
     */
    @Override
    public int hashCode() {
        return (PhoneConstants.HASHCODE_CONSTANT * mNumberType) + mNumber.hashCode();
    }

    /**
     * @brief Function converts ContactEntry to a string
     * @return String: Returns the number and type.
     */
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append(" Phone: { Number: ");
        sb.append(mNumber);
        sb.append(" Type: " + mNumberType);
        sb.append(" }");
        return sb.toString();
    }


    /**
     * @brief Method to describe contents
     * @return a bitmask indicating the set of special object types marshaled by this Parcelable object instance.
     */
    @Override
    public int describeContents() {
        return PhoneConstants.DEFAULT_INDEX_ZERO;
    }

    /**
     * @brief Method for using write to parcel.
     * @param dest :  Parcel object.
     * @param flags : Represents flags.
     */
    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeInt(mNumberType);
        dest.writeString(mNumber);
        dest.writeInt(mIsFavorite ? PhoneConstants.DEFAULT_VALUE_ONE : PhoneConstants.DEFAULT_INDEX_ZERO);
        dest.writeInt(mIsShortcut ? PhoneConstants.DEFAULT_VALUE_ONE : PhoneConstants.DEFAULT_INDEX_ZERO);
    }
}
