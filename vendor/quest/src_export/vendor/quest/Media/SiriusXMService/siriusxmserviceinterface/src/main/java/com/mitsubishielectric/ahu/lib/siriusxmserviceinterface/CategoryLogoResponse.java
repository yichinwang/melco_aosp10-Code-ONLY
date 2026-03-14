/*
 * @file      CategoryLogoResponse.java
 * @brief     This is the data model class used for the response of category logo request.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Sreekanth T S
 */

package com.mitsubishielectric.ahu.lib.siriusxmserviceinterface;

import android.os.Parcel;
import android.os.Parcelable;
import android.util.SparseArray;

/**
 * @brief The class used for the response of category logo request.
 */
public class CategoryLogoResponse implements Parcelable {



    /**
     * Member variable for keeping the page number.
     */
    private int mPageNumber;

    /**
     * Member variable for keeping the page size.
     */
    private int mPageSize;

    /**
     * Member variable for keeping the response count.
     */
    private int mCount;

    /**
     * Member variable for keeping the uri string list.
     */
    private SparseArray<String> mUriSparseArray;

    /**
     * @brief Parametrized constructor for the class
     * @param pageNumber : Integer page number of the response.
     * @param pageSize   : Integer page size of the response.
     */
    public CategoryLogoResponse(int pageNumber, int pageSize) {
        mPageNumber = pageNumber;
        mPageSize = pageSize;
        mCount = 0;
    }

    /**
     * @brief  This method is called to get the page number.
     * @return mPageNumber : Integer page number of the response.
     */
    public int getPageNumber() {
        return mPageNumber;
    }

    /**
     * @brief This method is called to increment the response counter.
     */
    public void incrementCount() {
        mCount++;
    }

    /**
     * @brief This method is called for set the page number.
     * @param pageNumber : Integer page number of the response.
     */
    public void setPageNumber(int pageNumber) {
        mPageNumber = pageNumber;
    }

    /**
     * @brief This method is called to get the page size.
     * @return mPageSize : Integer page size of the response.
     */
    public int getPageSize() {
        return mPageSize;
    }

    /**
     * @brief This method is called for set the page size.
     * @param pageSize : Integer page size of the response.
     */
    public void setPageSize(int pageSize) {
        mPageSize = pageSize;
    }

    /**
     * @brief  This method is called for getting the response counter.
     * @return mCount : The integer containing the response counter.
     */
    public int getCount() {
        return mCount;
    }

    /**
     * @brief This method is called for set the response counter.
     * @param count : The integer containing the response counter.
     */
    public void setCount(int count) {
        mCount = count;
    }

    /**
     * @brief This method is called for get map uri string list.
     * @return SparseArray : The string SparseArray containing the uri string.
     */
    public SparseArray<String> getSparseArray() {
        return mUriSparseArray;
    }

    /**
     * @brief This method is called for set is alert available.
     * @param mMapUri : The boolean value containing is alert available.
     */
    public void setSparseArray(SparseArray<String> mMapUri) {
        mUriSparseArray = mMapUri;
    }

    /**
     * @brief This method is called to set an item string to the given key.
     * @param i : Key for the map.
     * @param fileUri : Sting uri file path.
     */
    public void putUriStringItem(int i, String fileUri) {
        if (mUriSparseArray == null) {
            mUriSparseArray = new SparseArray<>();
        }
        mUriSparseArray.put(i, fileUri);
    }

    /**
     * @brief This method is called to clear the map uri.
     */
    public void clearSparseArrayUri() {
        mUriSparseArray = null;
    }

    /**
     * @brief  Describe the kinds of special objects contained in this Parcelable
     *         instance's marshaled representation. For example, if the object will
     *         include a file descriptor in the output of {@link #writeToParcel(Parcel, int)},
     *         the return value of this method must include the
     *         @link #CONTENTS_FILE_DESCRIPTOR} bit.
     * @return int : A bitmask indicating the set of special object types marshaled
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
        dest.writeInt(mPageNumber);
        dest.writeInt(mPageSize);
        dest.writeInt(mCount);
        dest.writeSparseArray((SparseArray) mUriSparseArray);
    }

    /**
     * @brief Constructor for parcel class.
     * @param in : parcel object.
     */
    private CategoryLogoResponse(Parcel in) {
        mPageNumber = in.readInt();
        mPageSize = in.readInt();
        mCount = in.readInt();
        mUriSparseArray = in.readSparseArray(String.class.getClassLoader());
    }

    /**
     * @brief Interface that must be implemented and provided as a public CREATOR
     *        field that generates instances of Parcelable class from a Parcel.
     */
    public static final Creator<CategoryLogoResponse> CREATOR = new Creator<CategoryLogoResponse>() {
        @Override
        public CategoryLogoResponse createFromParcel(Parcel source) {
            return new CategoryLogoResponse(source);
        }

        @Override
        public CategoryLogoResponse[] newArray(int size) {
            return new CategoryLogoResponse[size];
        }
    };

}
