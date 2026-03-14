/**
 * @file        BrowseContext.java
 * @brief       Class for browse context
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Austin Renitz C
 */

package com.mitsubishielectric.ahu.lib.mediacommoninterface.browse;

import android.os.Parcel;
import android.os.Parcelable;
import android.util.Log;

import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief Class for holding browse context
 */
public class BrowseContext implements Parcelable {

    /**
     * @brief Interface that must be implemented and provided as a public CREATOR
     *       field that generates instances of your Parcelable class from a Parcel.
     */
    public static final Creator<BrowseContext> CREATOR = new Creator<BrowseContext>() {
        @Override
        public BrowseContext createFromParcel(Parcel in) {
            return new BrowseContext(in);
        }

        @Override
        public BrowseContext[] newArray(int size) {
            return new BrowseContext[size];
        }
    };

    /**
     * Variable to store category type.
     */
    private int mCategoryType;

    /**
     * Variable to store song id.
     */
    private String mItemId;

    /**
     * Variable to store browse list type.
     */
    private int mListType;

    /**
     * Variable to store is browse or currently playing context.
     */
    private boolean mIsTrackList;

    /**
     * Variable to keep item position
     */
    private int mMediaItemPosition;

    /**
     * Variable to store browsing type.
     */
    private int mBrowsingType;

    /**
     * @brief Default constructor for this class
     */
    public BrowseContext() {
        mCategoryType = Constants.BrowseCategory.BROWSE_FOLDER_SONG;
        mItemId = Constants.DEFAULT_INVALID_VALUE;
        mListType = Constants.BrowseListType.BROWSE_ORDER_NOT_SORTED;
        mBrowsingType = Constants.INVALID_VALUE;
        mMediaItemPosition = Constants.INVALID_VALUE;
    }

    /**
     * @brief Constructor for this class
     * @param categoryType : browse category type
     * @param songId : browse song id
     * @param listType : Value of list type
     */
    public BrowseContext(int categoryType, String songId, int listType) {
        mCategoryType = categoryType;
        mItemId = songId;
        mListType = listType;
        mIsTrackList = Constants.CONST_FALSE;
        mBrowsingType = Constants.INVALID_VALUE;
        mMediaItemPosition = Constants.INVALID_VALUE;
    }

    /**
     * @brief Constructor for parcel class
     * @param in : parcel object
     */
    public BrowseContext(Parcel in) {
        readFromParcel(in);
    }

    /**
     * @brief Method to flatten this object in to a Parcel.
     * @param dest : The Parcel in which the object should be written.
     * @param flags : Additional flags about how the object should be written.
     *              May be 0 or {@link #PARCELABLE_WRITE_RETURN_VALUE}.
     */
    @Override
    public void writeToParcel(Parcel dest, int flags) {
        if (dest != null) {
            dest.writeInt(mCategoryType);
            dest.writeString(mItemId);
            dest.writeInt(mListType);
            dest.writeByte((byte) (mIsTrackList ? 1 : 0));
            dest.writeInt(mBrowsingType);
            dest.writeInt(mMediaItemPosition);
        } else {
            TraceLog.log(Log.WARN, Constants.TAG, "Parcel object in is null");
        }
    }

    /**
     * @brief Describe the kinds of special objects contained in this Parcelable
     *         instance's marshaled representation.
     * @return int : A bitmask indicating the set of special object types marshaled
     *         by this Parcelable object instance.
     */
    @Override
    public int describeContents() {
        return 0;
    }

    /**
     * @brief Method for read from parcel class.
     * @param in : parcel object.
     */
    public void readFromParcel(Parcel in) {
        if (in != null) {
            mCategoryType = in.readInt();
            mItemId = in.readString();
            mListType = in.readInt();
            mIsTrackList = in.readByte() != 0;
            mBrowsingType = in.readInt();
            mMediaItemPosition = in.readInt();
        } else {
            TraceLog.log(Log.WARN, Constants.TAG, "Parcel object in is null");
        }
    }

    /**
     * @brief Method to get category type
     * @return int : value of category type
     */
    public int getCategoryType() {
        return mCategoryType;
    }

    /**
     * @brief Method to set category type
     * @param categoryType : parent category type
     */
    public void setCategoryType(int categoryType) {
        mCategoryType = categoryType;
    }

    /**
     * @brief Method to get item id
     * @return String : item id
     */
    public String getItemId() {
        return mItemId;
    }

    /**
     * @brief Method to set item id
     * @param itemId : item id
     */
    public void setItemId(String itemId) {
        mItemId = itemId;
    }

    /** @brief Method to get list type
     * @return int : Value of list type
     */
    public int getListType() {
        return mListType;
    }

    /**
     * @brief Method to set list type
     * @param listType : Value of list type
     */
    public void setListType(int listType) {
        mListType = listType;
    }

    /**
     * @brief Method to set list type
     * @return mIsTrackList :  Value of is Track list or not
     */
    public boolean getIsTrackList() {
        return mIsTrackList;
    }

    /**
     * @brief Method to set list type
     * @param trackList : Value of is Track list or not
     */
    public void setTrackList(boolean trackList) {
        mIsTrackList = trackList;
    }

    /**
     * @brief Method to get browsing type
     * @return int : browsing type
     */
    public int getBrowsingType() {
        return mBrowsingType;
    }

    /**
     * @brief Method to set browse type
     * @param mBrowsingType : browsing type
     */
    public void setBrowsingType(int mBrowsingType) {
        this.mBrowsingType = mBrowsingType;
    }

    /**
     * @brief Method to get MediaItemPosition
     * @return int : media item position
     */
    public int getMediaItemPosition() {
        return mMediaItemPosition;
    }

    /**
     * @brief Method to set MediaItemPosition
     * @param mediaItemPosition : media item position
     */
    public void setMediaItemPosition(int mediaItemPosition) {
        this.mMediaItemPosition = mediaItemPosition;
    }

    /**
     * @brief Method to return BrowseContext class values as string
     * @return String : BrowseContext values
     */
    @Override
    public String toString() {
        return "BrowseContext{"
                + "mCategoryType=" + mCategoryType
                + ", mItemId=" + mItemId
                + ", mListType=" + mListType
                + ", mMediaItemPosition=" + mMediaItemPosition
                + ", mBrowsingType=" + mBrowsingType
                + '}';
    }

    /**
     * @brief Method to compare the objects
     * @param obj : object
     * @return boolean : status
     */
    @Override
    public boolean equals(Object obj) {
        boolean status = false;
        if (obj != null) {
            if (obj.getClass() == this.getClass()) {
                BrowseContext browseContext = (BrowseContext) obj;
                if (mCategoryType == browseContext.mCategoryType
                        && mItemId.equals(browseContext.mItemId)) {
                    status = true;
                }
            }
        }
        return status;
    }

    /**
     * @brief Method to get the hashcode.
     * @return int : hashcode.
     */
    @Override
    public int hashCode() {
        int result = 0;
        result = mCategoryType + mListType;
        return result;
    }
}