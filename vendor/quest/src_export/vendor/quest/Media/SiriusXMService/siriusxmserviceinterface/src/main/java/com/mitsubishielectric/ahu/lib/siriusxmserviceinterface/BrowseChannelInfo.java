/*
 * @file      BrowseChannelInfo.java
 * @brief     This is the class for Browse Channel Info.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Sreekanth T S
 */

package com.mitsubishielectric.ahu.lib.siriusxmserviceinterface;

import android.os.Parcel;
import android.os.Parcelable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class BrowseChannelInfo implements Parcelable {

    /**
     * Member variable for keeping the super category name.
     */
    private String mSuperCategoryName;

    /**
     * Member variable for keeping the category name.
     */
    private String mCategoryName;

    /**
     * Member variable for keeping the filtered channel list.
     */
    private List<ChannelInfo> mFilteredChannelList = new ArrayList<>();

    /**
     * @brief The default constructor.
     */
    public BrowseChannelInfo() {
    }

    /**
     * @brief Constructor for parcel class.
     * @param in : parcel object.
     */
    protected BrowseChannelInfo(Parcel in) {
        mSuperCategoryName = in.readString();
        mCategoryName = in.readString();
        in.readList(mFilteredChannelList, BrowseChannelInfo.class.getClassLoader());
    }

    /**
     * @brief This method is called for set the super category name.
     * @param superCategoryName : Super category name.
     */
    public void setSuperCategoryName(String superCategoryName) {
        this.mSuperCategoryName = Utils.getString(superCategoryName);
    }

    /**
     * @brief  This method is called for getting super category name.
     * @return String : Return super category name.
     */
    public String getSuperCategoryName() {
        return mSuperCategoryName;
    }

    /**
     * @brief This method is called for set the  category name.
     * @param categoryName : Category name.
     */
    public void setCategoryName(String categoryName) {
        mCategoryName = Utils.getString(categoryName);
    }

    /**
     * @brief  This method is called for getting  category name.
     * @return String : Return category name.
     */
    public String getCategoryName() {
        return mCategoryName;
    }

    /**
     * @brief  This method is called for getting the filtered channel list.
     * @return String : Return the filtered channel list.
     */
    public List<ChannelInfo> getFilteredChannelList() {
        //SonarQube bug fix.
        return mFilteredChannelList != null
                ? new ArrayList<>(mFilteredChannelList) : Collections.<ChannelInfo>emptyList();
    }

    /**
     * @brief This method is called for set the super category name.
     * @param filteredChannelList : Filtered channel list.
     */
    public void setFilteredChannelList(List<ChannelInfo> filteredChannelList) {
        //SonarQube bug fix.
        mFilteredChannelList = (filteredChannelList != null ? new ArrayList<>(filteredChannelList)
                : Collections.<ChannelInfo>emptyList());
    }

    /**
     * @brief Flatten this object in to a Parcel.
     * @param dest : The Parcel in which the object should be written.
     * @param flags : Additional flags about how the object should be written.
     *        May be 0 or {@link #PARCELABLE_WRITE_RETURN_VALUE}.
     */
    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeString(mSuperCategoryName);
        dest.writeString(mCategoryName);
        dest.writeList(mFilteredChannelList);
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
     * @brief Interface that must be implemented and provided as a public CREATOR
     *        field that generates instances of Parcelable class from a Parcel.
     */
    public static final Creator<BrowseChannelInfo> CREATOR = new Creator<BrowseChannelInfo>() {
        /**
         * @brief  create instances of BrowseChannelInfo Parcelable class.
         * @param  in : parcel object.
         * @return BrowseChannelInfo : return the instance of BrowseChannelInfo Parcelable class.
         */
        @Override
        public BrowseChannelInfo createFromParcel(Parcel in) {
            return new BrowseChannelInfo(in);
        }
        /**
         * @brief  create instances of BrowseChannelInfo Parcelable class.
         * @param  size : size of array.
         * @return BrowseChannelInfo[] : return new array of BrowseChannelInfo Parcelable class.
         */
        @Override
        public BrowseChannelInfo[] newArray(int size) {
            return new BrowseChannelInfo[size];
        }
    };

    /**
     * @return String : ChannelData object in human readable form
     * @brief This method will print the field in readable format.at.
     */
    @Override
    public String toString() {
        return "BrowseChannelInfo{" +
                "mSuperCategoryName='" + mSuperCategoryName + '\'' +
                ", mCategoryName='" + mCategoryName + '\'' +
                ", mFilteredChannelList=" + mFilteredChannelList +
                '}';
    }
}
