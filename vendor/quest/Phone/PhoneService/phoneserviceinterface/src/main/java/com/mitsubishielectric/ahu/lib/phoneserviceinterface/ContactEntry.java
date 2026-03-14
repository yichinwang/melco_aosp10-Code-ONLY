/**
 * @file        ContactEntry.java
 * @brief       This class is used to exchange contact information to HMI via AIDL.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Karthika K S
 */

package com.mitsubishielectric.ahu.lib.phoneserviceinterface;

import android.os.Parcel;
import android.os.Parcelable;
import android.provider.ContactsContract;
import android.util.Log;

import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;

import static com.mitsubishielectric.ahu.lib.phoneserviceinterface.PhoneConstants.TAG;

/**
 * @brief This class is used get the contact information.
 */
public class ContactEntry implements Parcelable {
    /**
     * it is a creator anonymous class
     */
    public static final Creator<ContactEntry> CREATOR = new Creator<ContactEntry>() {
        @Override
        public ContactEntry createFromParcel(Parcel in) {
            return new ContactEntry(in);
        }

        @Override
        public ContactEntry[] newArray(int size) {
            return new ContactEntry[size];
        }
    };

    /**
     * Variable used to store ContactName information
     */
    private ContactName mContactName;

    /**
     * ArrayList used to save ContactNumbers
     */
    private ArrayList<ContactNumber> mContactNumbers;

    /**
     * Instance to store Contact Id
     */
    private int mContactId;

    /**
     * Instance of byte array to store photo information
     */
    private byte[] mContactImage;

    /**
     * Represents the list position.
     */
    private int mListPosition;

    /**
     * Stores the start occurrence of search text.
     */
    private int mStartOccurrenceIndex;

    /**
     * Stores the end occurrence of search text.
     */
    private int mEndOccurrenceIndex;

    /**
     * Variable used to store unique hashcode for this contact.
     */
    private int mContactHashCode;

    /**
     * Variable used to store index name for this contact.
     */
    private String mIndexName;
    /**
     * @brief Default Constructor
     */
    public ContactEntry() {
        mContactNumbers = new ArrayList<>();
        mContactName = new ContactName();
    }

    /**
     * @brief Used to parse Contact entry
     * @param in Parcel : Object of Parcel
     */
    private ContactEntry(Parcel in) {
        readFromParcel(in);
    }

    /**
     * @brief Reading from the parcel
     * @param in : in Parcel object
     */
    private void readFromParcel(Parcel in) {
        mContactName = in.readParcelable(ContactName.class.getClassLoader());
        mContactNumbers = in.readArrayList(ContactNumber.class.getClassLoader());
        mContactId = in.readInt();
        mListPosition = in.readInt();
        mStartOccurrenceIndex = in.readInt();
        mEndOccurrenceIndex = in.readInt();
    }

    /**
     * @brief Function used to get ContactName data
     * @return ContactName
     */
    public ContactName getContactName() {
        return mContactName;
    }

    /**
     * @brief Function used to set Contact Name information
     * @param contactName : Instance represents contact name data
     */
    public void setContactName(ContactName contactName) {
        mContactName = contactName;
    }

    /**
     * @brief Function used to add ContactNumber to the list
     * @param contactNumber : Represent a ContactNumber of this contact
     */
    public void addContactNumber(ContactNumber contactNumber) {
        if (null != contactNumber) {
            if (mContactNumbers.contains(contactNumber)) {
                return;
            }
            int contactType = contactNumber.getType();
            if (contactType == ContactsContract.CommonDataKinds.Phone.TYPE_MOBILE) {
                mContactNumbers.add(PhoneConstants.DEFAULT_INDEX_ZERO, contactNumber);
            } else {
                mContactNumbers.add(contactNumber);
            }
        }
    }

    /**
     * @brief Function used to get ContactNumber list
     * @return List&lt;ContactNumber&gt;
     */
    public List<ContactNumber> getContactNumbers() {
        return new ArrayList<>(mContactNumbers);
    }

    /**
     * @brief Method used to set contact numbers
     * @param contactNumbers : contact numbers
     */
    public void setContactNumbers(List<ContactNumber> contactNumbers) {
        if (contactNumbers != null) {
            this.mContactNumbers.clear();
            this.mContactNumbers = (ArrayList<ContactNumber>) contactNumbers;
        }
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
        mContactId = contactId;
    }

    /**
     * @brief Function used to set contact image information
     * @param contactImage : byte[] to indicate contact image details
     */
    public void setContactImage(byte[] contactImage) {
        if (contactImage != null) {
            mContactImage = contactImage.clone();
        } else {
            mContactImage = null;
        }
    }

    /**
     * @brief Function used to get contact image byte array
     * @return byte[] : contact image byte array
     */
    public byte[] getContactImage() {
        if (mContactImage != null) {
            return mContactImage.clone();
        } else {
            return new byte[PhoneConstants.DEFAULT_INDEX_ZERO];
        }
    }

    /**
     * @brief Method used for getting list position.
     * @return int : Returns the position.
     */
    public int getListPosition() {
        return mListPosition;
    }

    /**
     * @brief Method used for setting list position.
     * @param listPosition : Represents the position.
     */
    public void setListPosition(int listPosition) {
        this.mListPosition = listPosition;
    }

    /**
     * @brief Method used for getting the start occurrence index.
     * @return int : Returns the start occurrence index.
     */
    public int getStartOccurrenceIndex() {
        return mStartOccurrenceIndex;
    }

    /**
     * @brief Method used for setting the start occurrence index.
     * @param startOccurrenceIndex : Represents the start occurrence index.
     */
    public void setStartOccurrenceIndex(int startOccurrenceIndex) {
        this.mStartOccurrenceIndex = startOccurrenceIndex;
    }

    /**
     * @brief Method used for getting the end occurrence index.
     * @return int : Returns the end occurrence index.
     */
    public int getEndOccurrenceIndex() {
        return mEndOccurrenceIndex;
    }

    /**
     * @brief Method used for setting the end occurrence index.
     * @param endOccurrenceIndex : Represents the end occurrence index.
     */
    public void setEndOccurrenceIndex(int endOccurrenceIndex) {
        this.mEndOccurrenceIndex = endOccurrenceIndex;
    }

    /**
     * @brief Method to get the Unique hashcode for the contact.
     * @return int: Unique HashCode for the contact.
     */
    public int getContactHashCode() {
        return mContactHashCode;
    }

    /**
     * @brief Method is used to set the contactHashCode.
     * @param contactHashCode: Unique hashcode for the contact.
     */
    public void setContactHashCode(int contactHashCode) {
        this.mContactHashCode = contactHashCode;
    }

    /**
     * @brief Method to get the index name for the contact.
     * @return int: index name for the contact.
     */
    public String getIndexName() {
        return mIndexName;
    }

    /**
     * @brief Method is used to set the index name.
     * @param indexName: index name for the contact.
     */
    public void setIndexName(String indexName) {
        this.mIndexName = indexName;
    }

    /**
     * @brief Method used compare with another ContactEntry object
     * @param object : Object which is required for comparison
     * @return boolean : Returns TRUE if both the objects are same else FALSE
     */
    @Override
    public boolean equals(Object object) {
        if (object != null && this.getClass() == object.getClass()) {
            ContactEntry entry = (ContactEntry) object;
            return mContactName.equals(entry.mContactName)
                    && mContactNumbers.equals(entry.mContactNumbers);
        }
        return false;
    }

    /**
     * @brief Function used to generate hash code of ContactEntry object
     * @return int : Represents contact hashcode
     */
    @Override
    public int hashCode() {
        int result = mContactName.hashCode();
        for (ContactNumber number : mContactNumbers) {
            result = result + PhoneConstants.HASHCODE_CONSTANT * number.hashCode();
        }
        result += PhoneConstants.HASHCODE_CONSTANT * Arrays.hashCode(mContactImage);
        return result;
    }

    /**
     * @brief Function converts ContactEntry to a string
     * @return String
     */
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("ContactEntry { Contact: ");
        sb.append(mContactName.toString());
        sb.append(" ");
        sb.append(mContactNumbers.toString());
        sb.append(" ");
        sb.append(" IndexName: " + mIndexName);
        sb.append(" }");
        return sb.toString();
    }

    /**
     * @brief Method to describe contents
     * @return int: bitmask indicating the set of special object types marshaled
     *     by this Parcelable object instance.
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
        dest.writeParcelable(mContactName, PhoneConstants.DEFAULT_INDEX_ZERO);
        dest.writeList(mContactNumbers);
        dest.writeInt(mContactId);
        dest.writeInt(mListPosition);
        dest.writeInt(mStartOccurrenceIndex);
        dest.writeInt(mEndOccurrenceIndex);
    }
}