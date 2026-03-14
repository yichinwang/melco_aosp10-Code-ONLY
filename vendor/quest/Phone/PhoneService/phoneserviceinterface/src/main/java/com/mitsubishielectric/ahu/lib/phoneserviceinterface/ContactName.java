/**
 * @file        ContactName.java
 * @brief       This class is used to exchange contact information to HMI via AIDL.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Karthika K S
 */

package com.mitsubishielectric.ahu.lib.phoneserviceinterface;

import android.os.Parcel;
import android.os.Parcelable;

import java.util.Objects;

/**
 * @brief This class is used get the contact name information.
 */
public class ContactName implements Parcelable {
    /**
     * it is a creator anonymous class
     */
    public static final Creator<ContactName> CREATOR = new Creator<ContactName>() {
        @Override
        public ContactName createFromParcel(Parcel in) {
            return new ContactName(in);
        }

        @Override
        public ContactName[] newArray(int size) {
            return new ContactName[size];
        }
    };

    /**
     * Variable used to save Display Name data
     */
    private String mDisplayName;

    /**
     * Variable used to save Given Name data
     */
    private String mGivenName;

    /**
     * Variable used to save Family Name data
     */
    private String mFamilyName;

    /**
     * Variable used to save Middle Name data
     */
    private String mMiddleName;

    /**
     * Variable used to save Phonetic Given Name data
     */
    private String mPhoneticGivenName;

    /**
     * Variable used to save Phonetic Family Name data
     */
    private String mPhoneticFamilyName;

    /**
     * Variable used to save Phonetic Middle Name data
     */
    private String mPhoneticMiddleName;

    /**
     * Variable used to save Phonetic Display Name data
     */
    private String mPhoneticDisplayName;

    /**
     * Variable used to save Pinyin Name data
     */
    private String mPinyinName;

    /**
     * Variable used to save secondary Name data
     */
    private String mSecondaryName;

    /**
     * Variable used to store language type.
     */
    private int mLanguageType;

    /**
     * Variable used to save Phonetic Name style data.
     */
    private int mPhoneticNameStyle = PhoneConstants.INVALID_TYPE;

    /**
     * @brief Used to parse Contact entry
     * @param in Parcel: Object of Parcel
     */
    private ContactName(Parcel in) {
        readFromParcel(in);
    }

    /**
     * @brief Default Constructor
     */
    public ContactName() {

    }

    /**
     * @brief Reading from the parcel
     * @param in Parcel object
     */
    private void readFromParcel(Parcel in) {
        mDisplayName = in.readString();
        mGivenName = in.readString();
        mFamilyName = in.readString();
        mMiddleName = in.readString();
        mPhoneticGivenName = in.readString();
        mPhoneticFamilyName = in.readString();
        mPhoneticMiddleName = in.readString();
        mPhoneticNameStyle = in.readInt();
        mPhoneticDisplayName = in.readString();
        mPinyinName = in.readString();
        mSecondaryName = in.readString();
        mLanguageType = in.readInt();
    }

    /**
     * @brief Function used to get Display name
     * @return String : Returns the display name
     */
    public String getDisplayName() {
        return mDisplayName;
    }

    /**
     * @brief Function used to set Given name
     * @param displayName : displayName of contact.
     */
    public void setDisplayName(String displayName) {
        mDisplayName = displayName;
    }

    /**
     * @brief Function used to get Given name
     * @return String : Returns the given name
     */
    public String getGivenName() {
        if (mGivenName == null) {
            mGivenName = PhoneConstants.EMPTY_CONTACT_NAME;
        } else {
            //do nothing.
        }
        return mGivenName;
    }

    /**
     * @brief Function used to set Given name
     * @param givenName : set givenName.
     */
    public void setGivenName(String givenName) {
        mGivenName = givenName;
    }

    /**
     * @brief Function used to get Family name
     * @return String : Returns the family name
     */
    public String getFamilyName() {
        if (mFamilyName == null) {
            mFamilyName = PhoneConstants.EMPTY_CONTACT_NAME;
        } else {
            //do nothing.
        }
        return mFamilyName;
    }

    /**
     * @brief Function used to set Given name
     * @param familyName : family Name of contact.
     */
    public void setFamilyName(String familyName) {
        mFamilyName = familyName;
    }

    /**
     * @brief Function used to get Middle name
     * @return String : Returns the middle name
     */
    public String getMiddleName() {
        return mMiddleName;
    }

    /**
     * @brief Function used to set Given name
     * @param middleName : Middle Name of contact.
     */
    public void setMiddleName(String middleName) {
        mMiddleName = middleName;
    }


    /**
     * @brief Function used to get Phonetic Given name
     * @return String : Returns the middle name
     */
    public String getPhoneticGivenName() {
        if (mPhoneticGivenName == null) {
            mPhoneticGivenName = PhoneConstants.EMPTY_CONTACT_NAME;
        } else {
            //do nothing.
        }
        return mPhoneticGivenName;
    }

    /**
     * @brief Function used to set Phonetic Given name
     * @param phoneticGivenName : Given Name of contact.
     */
    public void setPhoneticGivenName(String phoneticGivenName) {
        this.mPhoneticGivenName = phoneticGivenName;
    }

    /**
     * @brief Function used to get Phonetic Family name
     * @return String : Returns the Family name
     */
    public String getPhoneticFamilyName() {
        if (mPhoneticFamilyName == null) {
            mPhoneticFamilyName = PhoneConstants.EMPTY_CONTACT_NAME;
        } else {
            //do nothing.
        }
        return mPhoneticFamilyName;
    }

    /**
     * @brief Function used to set Phonetic Family name
     * @param phoneticFamilyName : Phonetic family Name of contact.
     */
    public void setPhoneticFamilyName(String phoneticFamilyName) {
        this.mPhoneticFamilyName = phoneticFamilyName;
    }

    /**
     * @brief Function used to get Phonetic Middle name
     * @return String : Returns the middle name
     */
    public String getPhoneticMiddleName() {
        if (mPhoneticMiddleName == null) {
            mPhoneticMiddleName = PhoneConstants.EMPTY_CONTACT_NAME;
        } else {
            //do nothing.
        }
        return mPhoneticMiddleName;
    }

    /**
     * @brief Function used to set Phonetic Display name
     * @param phoneticDisplayName : Phonetic Display Name of contact.
     */
    public void setPhoneticDisplayName(String phoneticDisplayName) {
        this.mPhoneticDisplayName = phoneticDisplayName;
    }

    /**
     * @brief Function used to get Phonetic Display name
     * @return String : Returns the phonetic Display name
     */
    public String getPhoneticDisplayName() {
        return mPhoneticDisplayName;
    }

    /**
     * @brief Function used to set Pinyin name
     * @param pinyinName : Pinyin Name of contact.
     */
    public void setPinyinName(String pinyinName) {
        this.mPinyinName = pinyinName;
    }

    /**
     * @brief Function used to get Pinyin name
     * @return String : Returns the Pinyin name
     */
    public String getPinyinName() {
        return mPinyinName;
    }

    /**
     * @brief Function used to set LanguageType
     * @param languageType : LanguageType of contact.
     */
    public void setLanguageType(int languageType) {
        this.mLanguageType = languageType;
    }

    /**
     * @brief Function used to get LanguageType
     * @return String : Returns the LanguageType
     */
    public int getLanguageTYpe() {
        return mLanguageType;
    }

    /**
     * @brief Function used to set SecondaryName
     * @param formattedName : SecondaryName of contact.
     */
    public void setSecondaryName(String formattedName) {
        this.mSecondaryName = formattedName;
    }

    /**
     * @brief Function used to get SecondaryName
     * @return String : Returns the SecondaryName
     */
    public String getSecondaryName() {
        return mSecondaryName;
    }

    /**
     * @brief Function used to get Phonetic name style.
     * @return String : Returns the phonetic name style
     */
    public int getPhoneticNameStyle() {
        return mPhoneticNameStyle;
    }

    /**
     * @brief Function used to set Phonetic name style.
     * @param phoneticNameStyle : Phonetic name style of contact.
     */
    public void setPhoneticNameStyle(int phoneticNameStyle) {
        this.mPhoneticNameStyle = phoneticNameStyle;
    }

    /**
     * @brief Function used to set Phonetic Given name
     * @param phoneticMiddleName : Middle Name of contact.
     */
    public void setPhoneticMiddleName(String phoneticMiddleName) {
        this.mPhoneticMiddleName = phoneticMiddleName;
    }

    /**
     * @brief Method used compare with another ContactName object
     * @param object : Object which is required for comparison
     * @return boolean : Returns TRUE if both the objects are same else FALSE
     */
    @Override
    public boolean equals(Object object) {
        if (object == null) {
            return false;
        }
        if (this.getClass() != object.getClass()) {
            return false;
        }
        ContactName name = ((ContactName) object);

        return (Objects.equals(mDisplayName, name.mDisplayName)
                && Objects.equals(mGivenName, name.mGivenName)
                && Objects.equals(mFamilyName, name.mFamilyName)
                && Objects.equals(mMiddleName, name.mMiddleName));
    }

    /**
     * @brief Function used to generate hash code of ContactName object
     * @return int : Represents contact name hashcode
     */
    @Override
    public int hashCode() {
        // fix for CACDF -30142
        // hash value of display name is not considered to check duplicates
        int result = PhoneConstants.HASHCODE_CONSTANT
                * (mGivenName == null ? PhoneConstants.DEFAULT_INDEX_ZERO : mGivenName.hashCode());
        result = PhoneConstants.HASHCODE_CONSTANT
                * result + (mFamilyName == null ? PhoneConstants.DEFAULT_INDEX_ZERO : mFamilyName.hashCode());
        result = PhoneConstants.HASHCODE_CONSTANT
                * result + (mMiddleName == null ? PhoneConstants.DEFAULT_INDEX_ZERO : mMiddleName.hashCode());
        return result;
    }

    /**
     * @brief Function converts ContactName to a string
     * @return String : Returns the converted name.
     */
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("Name: { DisplayName: ");
        sb.append(mDisplayName);
        sb.append(" GivenName: ");
        sb.append(mGivenName);
        sb.append(" FamilyName: ");
        sb.append(mFamilyName);
        sb.append(" MiddleName: ");
        sb.append(mMiddleName);
        sb.append(" }");
        return sb.toString();
    }

    /**
     * @brief Method to describe contents
     * @return int : bitmask indicating the set of special object types marshaled
     *               by this Parcelable object instance.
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
        dest.writeString(mDisplayName);
        dest.writeString(mGivenName);
        dest.writeString(mFamilyName);
        dest.writeString(mMiddleName);
        dest.writeString(mPhoneticGivenName);
        dest.writeString(mPhoneticFamilyName);
        dest.writeString(mPhoneticMiddleName);
        dest.writeInt(mPhoneticNameStyle);
        dest.writeString(mPhoneticDisplayName);
        dest.writeString(mPinyinName);
        dest.writeString(mSecondaryName);
        dest.writeInt(mLanguageType);
    }
}
