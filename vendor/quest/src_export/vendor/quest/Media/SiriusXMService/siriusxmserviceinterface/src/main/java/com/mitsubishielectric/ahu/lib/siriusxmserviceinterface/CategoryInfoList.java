/**
 * @file      CategoryInfoList.java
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

public class CategoryInfoList implements Parcelable {

    /**
     * Member variable for keeping the super category name.
     */
    private String mSuperCategoryName;

    /**
     * Member variable for keeping the category list.
     */
    private List<CategoryInfo> mCategoryList = new ArrayList<>();

    /**
     * Member variable for keeping the super category list.
     */
    private List<CategoryInfo> mSuperCategoryList = new ArrayList<>();

    /**
     * @brief The default constructor.
     */
    public CategoryInfoList() {
    }

    /**
     * @brief This method is called to set the super category name.
     * @param superCategoryName : super category name.
     */
    public void setSuperCategoryName(String superCategoryName) {
        mSuperCategoryName = Utils.getString(superCategoryName);
    }

    /**
     * @brief  This method is called to get the super category name.
     * @return String : return super category name.
     */
    public String getSuperCategoryName() {
        return mSuperCategoryName;
    }

    /**
     * @brief This method is called to set the category list.
     * @param categoryList : To hold category list.
     */
    public void setCategoryList(List<CategoryInfo> categoryList) {
        //SonarQube bug fix.
        mCategoryList = (categoryList != null ? new ArrayList<>(categoryList)
                : Collections.<CategoryInfo>emptyList());
    }

    /**
     * @brief  This method is called to get the category list.
     * @return String : return category list.
     */
    public List<CategoryInfo> getCategoryList() {
        //SonarQube bug fix.
        return mCategoryList != null
                ? new ArrayList<>(mCategoryList) : Collections.<CategoryInfo>emptyList();
    }

    /**
     * @brief This method is called to set the super category list.
     * @param superCategoryList : To hold super category list.
     */
    public void setSuperCategoryList(List<CategoryInfo> superCategoryList) {
        //SonarQube bug fix.
        mSuperCategoryList = (superCategoryList != null ? new ArrayList<>(superCategoryList)
                : Collections.<CategoryInfo>emptyList());
    }

    /**
     * @brief  This method is called to get super category list.
     * @return String : return super category list.
     */
    public List<CategoryInfo> getSuperCategoryList() {
        //SonarQube bug fix.
        return mSuperCategoryList != null
                ? new ArrayList<>(mSuperCategoryList) : Collections.<CategoryInfo>emptyList();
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
     * @brief Constructor for parcel class.
     * @param in : parcel object.
     */
    protected CategoryInfoList(Parcel in) {
        mSuperCategoryName = in.readString();
        in.readList(mCategoryList, CategoryInfo.class.getClassLoader());
        in.readList(mSuperCategoryList, CategoryInfo.class.getClassLoader());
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
        dest.writeList(mCategoryList);
        dest.writeList(mSuperCategoryList);
    }
    /**
     * @brief Interface that must be implemented and provided as a public CREATOR
     *        field that generates instances of Parcelable class from a Parcel.
     */
    public static final Creator<CategoryInfoList> CREATOR = new Creator<CategoryInfoList>() {
        /**
         * @brief  create instances of CategoryInfoList Parcelable class.
         * @param  in : parcel object.
         * @return CategoryInfoList : return the instance of CategoryInfoList Parcelable class.
         */
        @Override
        public CategoryInfoList createFromParcel(Parcel in) {
            return new CategoryInfoList(in);
        }
        /**
         * @brief  create instances of CategoryInfoList Parcelable class.
         * @param  size : size of array.
         * @return CategoryInfoList[] : return new array of CategoryInfoList Parcelable class.
         */
        @Override
        public CategoryInfoList[] newArray(int size) {
            return new CategoryInfoList[size];
        }
    };

    /**
     * @return String : ChannelData object in human readable form
     * @brief This method will print the field in readable format.at.
     */
    @Override
    public String toString() {
        return "CategoryInfoList{" +
                "mSuperCategoryName='" + mSuperCategoryName + '\'' +
                ", mCategoryList=" + mCategoryList +
                ", mSuperCategoryList=" + mSuperCategoryList +
                '}';
    }
}
