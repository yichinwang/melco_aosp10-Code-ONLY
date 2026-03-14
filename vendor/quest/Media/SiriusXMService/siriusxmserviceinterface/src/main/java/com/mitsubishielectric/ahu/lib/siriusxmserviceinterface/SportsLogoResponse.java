/*
 * @file      CategoryLogoResponse.java
 * @brief     This is the data model class used for the response of Sports team logo request.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Sreekanth T S
 */

package com.mitsubishielectric.ahu.lib.siriusxmserviceinterface;

import android.os.Parcel;
import android.os.Parcelable;
import android.util.SparseArray;

/**
 * @brief This is the data model class used for the response of Sports team logo request.
 */
public class SportsLogoResponse implements Parcelable {

    /**
     * Member variable for keeping the page number.
     */
    private int mPageNumber;

    /**
     * Member variable for keeping the page size.
     */
    private int mPageSize;

    /**
     * Member variable for keeping the home response count.
     */
    private int mHomeCount;

    /**
     * Member variable for keeping the visitor response count.
     */
    private int mVisitorCount;

    /**
     * Member variable for keeping the uri string list of home logo.
     */
    private SparseArray<String> mHomeLogoSparseArray;

    /**
     * Member variable for keeping the uri string list of visitor logo.
     */
    private SparseArray<String> mVisitorLogoSparseArray;

    /**
     * @brief Parametrized constructor for the class
     * @param pageNumber : Integer page number of the response.
     * @param pageSize   : Integer page size of the response.
     */
    public SportsLogoResponse(int pageNumber, int pageSize) {
        mPageNumber = pageNumber;
        mPageSize = pageSize;
        mHomeCount = 0;
    }

    /**
     * @brief  This method is called to get the page number.
     * @return mPageNumber : Integer page number of the response.
     */
    public int getPageNumber() {
        return mPageNumber;
    }

    /**
     * @brief This method is called to increment the response counter of home team.
     */
    public void incrementHomeCount() {
        mHomeCount++;
    }

    /**
     * @brief This method is called to increment the response counter of visitor team.
     */
    public void incrementVisitorCount() {
        mVisitorCount++;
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
     * @brief  This method is called for getting the response counter of home team.
     * @return mCount : The integer containing the response counter of home team.
     */
    public int getHomeCount() {
        return mHomeCount;
    }

    /**
     * @brief  This method is called for getting the response counter of home team.
     * @return mCount : The integer containing the response counter of home team.
     */
    public int getVisitorCount() {
        return mVisitorCount;
    }


    /**
     * @brief This method is called for set the response counter of home team.
     * @param homeCount : The integer containing the response counter of home team.
     */
    public void setHomeCount(int homeCount) {
        mHomeCount = homeCount;
    }

    /**
     * @brief This method is called for get map uri string list of home logo.
     * @return SparseArray : The string SparseArray containing the uri string of home logo.
     */
    public SparseArray<String> getHomeLogoSparseArray() {
        return mHomeLogoSparseArray;
    }

    /**
     * @brief This method is called for get map uri string list of visitor logo.
     * @return SparseArray : The string SparseArray containing the uri string of visitor logo.
     */
    public SparseArray<String> getVisitorLogoSparseArray() {
        return mVisitorLogoSparseArray;
    }

    /**
     * @brief This method is called for set map uri string list of home logo.
     * @param sparseArray : The string SparseArray containing the uri string of home logo.
     */
    public void setHomeLogoSparseArray(SparseArray<String> sparseArray) {
        mHomeLogoSparseArray = sparseArray;
    }

    /**
     * @brief This method is called for get map uri string list.
     * @return SparseArray : The string SparseArray containing the uri string.
     */
    public void setVisitorLogoSparseArray(SparseArray<String> sparseArray) {
        mVisitorLogoSparseArray = sparseArray;
    }

    /**
     * @brief This method is called to set an item string to the given key of home logo.
     * @param i : Key for the map.
     * @param fileUri : Sting uri file path.
     */
    public void putHomeLogoString(int i, String fileUri) {
        if (mHomeLogoSparseArray ==null){
            mHomeLogoSparseArray = new SparseArray<>();
        }
        mHomeLogoSparseArray.put(i, fileUri);
    }

    /**
     * @brief This method is called to set an item string to the given key of visitor logo.
     * @param i : Key for the map.
     * @param fileUri : Sting uri file path.
     */
    public void putVisitorLogoString(int i, String fileUri) {
        if (mVisitorLogoSparseArray ==null){
            mVisitorLogoSparseArray = new SparseArray<>();
        }
        mVisitorLogoSparseArray.put(i, fileUri);
    }

    /**
     * @brief This method is called to clear the array of uri string of home team.
     */
    public void clearHomeSparseArrayUri() {
        mHomeLogoSparseArray = null;
    }

    /**
     * @brief This method is called to clear the array of uri string of visitor team.
     */
    public void clearVisitorSparseArrayUri() {
        mVisitorLogoSparseArray = null;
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
        dest.writeInt(mHomeCount);
        dest.writeInt(mVisitorCount);
        dest.writeSparseArray((SparseArray) mHomeLogoSparseArray);
        dest.writeSparseArray((SparseArray) mVisitorLogoSparseArray);
    }

    /**
     * @brief Constructor for parcel class.
     * @param in : parcel object.
     */
    private SportsLogoResponse(Parcel in) {
        mPageNumber = in.readInt();
        mPageSize = in.readInt();
        mHomeCount = in.readInt();
        mVisitorCount = in.readInt();
        mHomeLogoSparseArray = in.readSparseArray(String.class.getClassLoader());
        mVisitorLogoSparseArray = in.readSparseArray(String.class.getClassLoader());
    }

    /**
     * @brief Interface that must be implemented and provided as a public CREATOR
     *        field that generates instances of Parcelable class from a Parcel.
     */
    public static final Creator<SportsLogoResponse> CREATOR = new Creator<SportsLogoResponse>() {
        @Override
        public SportsLogoResponse createFromParcel(Parcel source) {
            return new SportsLogoResponse(source);
        }

        @Override
        public SportsLogoResponse[] newArray(int size) {
            return new SportsLogoResponse[size];
        }
    };
}
