/**
 * @file       SettingListItem.java
 * @brief      SettingListItem class holds the Settings list parameter.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Praveen
 */

package com.mitsubishielectric.ahu.lib.vsmserviceinterface;

import android.os.Parcel;
import android.os.Parcelable;

import java.util.Arrays;


/**
 * @brief SettingListItem class holds the Settings list parameter. This class contains the
 *        definition of members which is the part of each Setting list item.
 */

public class SettingsListItem implements Parcelable {

    public static final Creator<SettingsListItem> CREATOR = new Creator<SettingsListItem>() {
        @Override
        public SettingsListItem createFromParcel(Parcel in) {
            return new SettingsListItem(in);
        }

        @Override
        public SettingsListItem[] newArray(int size) {
            return new SettingsListItem[size];
        }
    };

    /**
     * Variable to hold Setting ID.
     */
    private int mSettingId;

    /**
     * Variable to hold Setting Type.
     */
    private int mSettingType;

    /**
     * Variable to hold Setting value.
     */
    private int mSettingValue;

    /**
     * Variable to hold Setting's unit corresponding to possible value.
     */
    private int[] mSettingPossibleUnits;

    /**
     * Variable to hold Setting's possible values.
     */
    private int[] mSettingPossibleValues;

    /**
     * Variable to hold Setting's is restricted.
     */
    private int mRestrictionStatus = 0;

    /**
     * Variable to enable or disable status.
     */
    private boolean mIsEnable = true;

    /**
     * Variable to hold setting index.
     */
    private int mSettingIndex;

    /**
     * Variable to hold setting name.
     */
    private String mSettingName;

    /**
     * Variable to hold setting sub text.
     */
    private String mSettingSubText;

    /**
     * @brief Parameterized constructor
     * @param settingId : int type
     * @param settingType : int type
     * @param settingValue : int type
     * @param settingPossibleValues : int array type
     */
    public SettingsListItem(int settingId, int settingType, int settingValue,
                            int[] settingPossibleValues, boolean isEnable) {

        this.mSettingId = settingId;
        this.mSettingType = settingType;
        this.mSettingValue = settingValue;
        if (settingPossibleValues != null) {
            this.mSettingPossibleValues = settingPossibleValues.clone();
        }
        this.mIsEnable = isEnable;
    }

    /**
     * @brief Parameterized constructor
     * @param settingId : int type
     * @param settingType : int type
     * @param settingValue : int type
     * @param settingPossibleValues : int array type
     * @param index : setting position in list
     */
    public SettingsListItem(int settingId, int settingType, int settingValue,
                            int[] settingPossibleValues, boolean isEnable, int index) {

        this.mSettingId = settingId;
        this.mSettingType = settingType;
        this.mSettingValue = settingValue;
        if (settingPossibleValues !=  null) {
            this.mSettingPossibleValues = settingPossibleValues.clone();
        }
        this.mIsEnable = isEnable;
        this.mSettingIndex = index;
    }

    protected SettingsListItem(Parcel in) {
        mSettingId = in.readInt();
        mSettingType = in.readInt();
        mSettingValue = in.readInt();
        mSettingPossibleUnits = in.createIntArray();
        mSettingPossibleValues = in.createIntArray();
        mRestrictionStatus = in.readInt();
        mIsEnable = in.readByte() != 0;
        mSettingIndex = in.readInt();
        mSettingName = in.readString();
        mSettingSubText = in.readString();
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeInt(mSettingId);
        dest.writeInt(mSettingType);
        dest.writeInt(mSettingValue);
        dest.writeIntArray(mSettingPossibleUnits);
        dest.writeIntArray(mSettingPossibleValues);
        dest.writeInt(mRestrictionStatus);
        dest.writeByte((byte) (mIsEnable ? 1 : 0));
        dest.writeInt(mSettingIndex);
        dest.writeString(mSettingName);
        dest.writeString(mSettingSubText);
    }

    @Override
    public int describeContents() {
        return 0;
    }

    /**
     * @brief Getter method for Setting ID variable.
     * @return Setting ID : int type.
     */
    public int getSettingId() {
        return mSettingId;
    }

    /**
     * @brief Setter method for Setting ID variable.
     * @param settingId : int type.
     */
    public void setSettingId(int settingId) {
        mSettingId = settingId;
    }

    /**
     * @brief Getter method for Setting type variable.
     * @return Setting Type : int type.
     */
    public int getSettingType() {
        return mSettingType;
    }

    /**
     * @brief Getter method for Setting index variable.
     * @return Setting index : int type.
     */
    public int getSettingIndex() {
        return mSettingIndex;
    }

    /**
     * @brief Setter method for Setting index variable.
     * @param settingIndex : int type.
     */
    public void setSettingIndex(int settingIndex) {
        this.mSettingIndex = settingIndex;
    }

    /**
     * @brief Setter method for Setting type variable.
     * @param settingType : int type.
     */
    public void setSettingType(int settingType) {
        mSettingType = settingType;
    }

    /**
     * @brief Getter method for Setting value variable.
     * @return Setting value : int type.
     */
    public int getSettingValue() {
        return mSettingValue;
    }

    /**
     * @brief Setter method for Setting value variable.
     * @param settingValue : int type.
     */
    public void setSettingValue(int settingValue) {
        this.mSettingValue = settingValue;
    }

    /**
     * @brief Getter method for Setting's unit corresponding to possible value.
     * @return Setting unit : String array type.
     */
    public int[] getSettingUnit() {
        int[] possibleUnits;
        if (mSettingPossibleUnits != null) {
            possibleUnits = mSettingPossibleUnits.clone();
        } else {
            possibleUnits = null;
        }
        return possibleUnits;
    }

    /**
     * @brief Setter method for Setting's unit corresponding to possible value.
     * @param settingUnit : String array type.
     */
    public void setSettingUnit(int[] settingUnit) {
        if (settingUnit != null) {
            this.mSettingPossibleUnits = settingUnit.clone();
        }
    }

    /**
     * @brief Getter method for Setting possible value.
     * @return Setting possible value : int array type.
     */
    public int[] getSettingPossibleValues() {
        int[] possibleValues;
        if (mSettingPossibleValues != null) {
            possibleValues = mSettingPossibleValues.clone();
        } else {
            possibleValues = null;
        }
        return possibleValues;
    }

    /**
     * @brief Setter method for Setting possible value variable.
     * @param settingPossibleValues : int array type.
     */
    public void setSettingPossibleValues(int [] settingPossibleValues) {
        if (settingPossibleValues != null) {
            this.mSettingPossibleValues = settingPossibleValues.clone();
        }
    }

    /**
     * @brief Getter method for Setting restriction value.
     * @return Setting possible value : int type.
     */
    public int getRestrictionStatus() {
        return mRestrictionStatus;
    }

    /**
     * @brief Setter method for Setting restriction value.
     * @param restrictionStatus : int type.
     */
    public void setRestrictionStatus(int restrictionStatus) {
        this.mRestrictionStatus = restrictionStatus;
    }

    /**
     * @brief Getter method for Setting enable status.
     * @return boolean : Enable Status.
     */
    public boolean getIsEnable() {
        return mIsEnable;
    }

    /**
     * @brief Setter method for enable status.
     * @param isEnable : Enable Status.
     */
    public void setIsEnable(boolean isEnable) {
        this.mIsEnable = isEnable;
    }

    /**
     * @brief Getter method for Setting name.
     * @return String : Setting name.
     */
    public String getSettingName() {
        return mSettingName;
    }

    /**
     * @brief Setter method for Setting name.
     * @param settingName : Setting name.
     */
    public void setSettingName(String settingName) {
        this.mSettingName = settingName;
    }

    /**
     * @brief Getter method for Setting name.
     * @return String : Setting sub text
     */
    public String getSettingSubText() {
        return mSettingSubText;
    }

    /**
     * @brief Setter method for Setting name.
     * @param settingSubText : Setting sub text.
     */
    public void setSettingSubText(String settingSubText) {
        this.mSettingSubText = settingSubText;
    }

    /**
     * @brief Method to retrieve data as string.
     * @return Setting data : String.
     */
    @Override
    public String toString() {
        StringBuffer settingListItem = new StringBuffer("SettingsListItem{");
        settingListItem.append("mSettingId=" + mSettingId);
        settingListItem.append(", mSettingType=" + mSettingType);
        settingListItem.append(", mSettingValue=" + mSettingValue);
        settingListItem.append(", mSettingPossibleValues=" + Arrays.toString(mSettingPossibleValues));
        settingListItem.append(", mRestrictionStatus=" + mRestrictionStatus);
        settingListItem.append(", mIsEnable=" + mIsEnable);
        settingListItem.append(", mSettingIndex=" + mSettingIndex);
        settingListItem.append(", mSettingName=" + mSettingName);
        settingListItem.append(", mSettingSubText=" + mSettingSubText);
        settingListItem.append("}");
        return settingListItem.toString();
    }

    /**
     * @brief Method to compare compare this SettingsListItem object with the passed object.
     * @param obj : Instance of SettingsListItem object.
     * @return boolean : Returns true if the passed object is not null and similar to this object.
     */
    @Override
    public boolean equals(Object obj) {
        if (obj != null) {
            if (this.getClass() == obj.getClass()) {
                SettingsListItem settingItem = (SettingsListItem) obj;
                return getSettingId() == settingItem.getSettingId();
            }
        }
        return false;
    }

    /**
     * @brief Method to return hashCode
     * @return Setting ID : int type.
     */
    @Override
    public int hashCode() {
        return mSettingId;
    }


}
