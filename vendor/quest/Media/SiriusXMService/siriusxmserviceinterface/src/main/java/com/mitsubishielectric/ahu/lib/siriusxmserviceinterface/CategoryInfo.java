/**
 * @file      CategoryInfo.java
 * @brief     This is the class for super category info
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Haleem
 */
package com.mitsubishielectric.ahu.lib.siriusxmserviceinterface;

import android.os.Parcel;
import android.os.Parcelable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * @brief Siriusxm CategoryInfo class.
 */
public class CategoryInfo implements Parcelable {

    /**
     * Member variable for keeping the super category or category name.
     */
    private String mName;

    /**
     * Member variable for keeping the category short name.
     */
    private String mShortName;

    /**
     * Member variable for keeping the channel list size
     */
    private long mChannelSize;

    /**
     * Member variable for keeping the category list size
     */
    private long mCategorySize;

    /**
     * Member variable for keeping the category list
     */
    private List<CategoryInfo> mCategoryList = new ArrayList<>();

    /**
     * Member variable for keeping the uri of super category or category icon.
     */
    private String mIconUri;

    /**
     * @brief The default constructor.
     */
    public CategoryInfo() {}

    /**
     * @brief Constructor for parcel class.
     * @param in : parcel object.
     */
    public CategoryInfo(Parcel in) {
        mName = in.readString();
        mShortName = in.readString();
        mIconUri = in.readString();
        mChannelSize = in.readLong();
        mCategorySize = in.readLong();
        in.readList(mCategoryList, CategoryInfo.class.getClassLoader());
    }

    /**
     * @brief This is the parametrized constructor for MetaInfo.
     * @param categoryName : super category or category title name.
     */
    public CategoryInfo(String categoryName) {
        mName = Utils.getString(categoryName);
    }

    /**
     * @brief  This method is called for getting super category name.
     * @return String : return super category or category name.
     */
    public String getName() {
        return mName;
    }

    /**
     * @brief  This method is called for getting category short name.
     * @return String : return category short name.
     */
    public String getShortName() {
        return mShortName;
    }

    /**
     * @brief This method is to set the category short name.
     * @param shortName : Category short name
     */
    public void setShortName(String shortName) {
        mShortName = Utils.getString(shortName);
    }

    /**
     * @brief This method is to get the category list..
     * @return : CategoryList
     */
    public List<CategoryInfo> getCategoryList() {
        //SonarQube bug fix.
        return mCategoryList != null
                ? new ArrayList<>(mCategoryList) : Collections.<CategoryInfo>emptyList();
    }

    /**
     * @brief This method is to set the category list..
     * @param categoryList : CategoryList
     */
    public void setCategoryList(List<CategoryInfo> categoryList) {
        //SonarQube bug fix.
        mCategoryList = (categoryList != null ? new ArrayList<>(categoryList)
                : Collections.<CategoryInfo>emptyList());
    }

    /**
     * @brief This method is called for set the super category or category name.
     * @param name : super category name.
     */
    public void setName(String name) {
        mName = Utils.getString(name);
    }

    /**
     * @brief  This method is called for getting channel list size of particular category.
     * @return mChannelSize : The size of channel list.
     */
    public long getChannelSize() {
        return mChannelSize;
    }

    /**
     * @brief This method is called for set the channel list size.
     * @param channelSize  : The channel list size of the category list
     */
    public void setChannelSize(long channelSize) {
        mChannelSize = channelSize;
    }

    /**
     * @brief  This method is called for getting category list size of particular Super category.
     * @return mChannelSize : The size of category list.
     */
    public long getCategorySize() {
        return mCategorySize;
    }

    /**
     * @brief This method is called for set the category list size.
     * @param categorySize  : The category list size of the Super category list
     */
    public void setCategorySize(long categorySize) {
        mCategorySize = categorySize;
    }

    /**
     * @brief This method is called for get the uri of super category icon or category icon.
     * @return mIconUri : The string containing the uri of icon.
     */
    public String getIconUri() {
        return mIconUri;
    }

    /**
     * @brief This method is called to set the uri of super category icon or category icon.
     * @param iconUri : The string containing the uri of icon.
     */
    public void setIconUri(String iconUri) {
        mIconUri = Utils.getString(iconUri);
    }

    /**
     * @brief  Describe the kinds of special objects contained in this Parcelable
     *         instance's marshaled representation. For example, if the object will
     *         include a file descriptor in the output of {@link #writeToParcel(Parcel, int)},
     *         the return value of this method must include the
     *         @link #CONTENTS_FILE_DESCRIPTOR} bit.
     * @return int: a bitmask indicating the set of special object types marshaled
     *         by this Parcelable object instance.
     */
    @Override
    public int describeContents() {
        return 0;
    }

    /**
     * @brief Flatten this object in to a Parcel.
     * @param dest : The Parcel in which the object should be written.
     * @param flags : Additional flags about how the object should be written.
     *        May be 0 or {@link #PARCELABLE_WRITE_RETURN_VALUE}.
     */
    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeString(mName);
        dest.writeString(mShortName);
        dest.writeString(mIconUri);
        dest.writeLong(mChannelSize);
        dest.writeLong(mCategorySize);
        dest.writeList(mCategoryList);
    }

    /**
     * @brief This method will print the field in readable format.
     * @return String : ChannelInfo object in human readable format.
     */
    @Override
    public String toString() {
        return "CategoryInfo{" +
                "mName='" + mName + '\'' +
                ",mShortName='" + mShortName + '\'' +
                ", mChannelSize=" + mChannelSize +
                ", mCategorySize=" + mCategorySize +
                ", mCategoryList=" + mCategoryList +
                ", mIconUri='" + mIconUri + '\'' +
                '}';
    }

    /**
     * @brief Interface that must be implemented and provided as a public CREATOR
     *        field that generates instances of Parcelable class from a Parcel.
     */
    public static final Creator<CategoryInfo> CREATOR = new Creator<CategoryInfo>() {
        /**
         * @brief  create instances of CategoryInfo Parcelable class.
         * @param  in : parcel object.
         * @return CategoryInfo : return the instance of CategoryInfo Parcelable class.
         */
        @Override
        public CategoryInfo createFromParcel(Parcel in) {
            return new CategoryInfo(in);
        }

        /**
         * @brief  create instances of CategoryInfo Parcelable class.
         * @param  size : size of array.
         * @return CategoryInfo[] : return new array of CategoryInfo Parcelable class.
         */
        @Override
        public CategoryInfo[] newArray(int size) {
            return new CategoryInfo[size];
        }
    };
}
