/**
 * @file        BrowseCategoryInfo.java
 * @brief       This file contains the category browse info class implementation
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Syamlal
 */

package com.mitsubishielectric.ahu.app.media.domain.hmidata.media;

import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.BrowseContext;

/**
 * @brief This class contains the category browse details
 */
public class BrowseCategoryInfo {

    /**
     * Variable to keep the browse category context.
     */
    private BrowseContext mBrowseContext;

    /**
     * Variable to keep browse level
     */
    private int mBrowseLevel;

    /**
     * Variable to keep last scroll position
     */
    private int mLastScrollPosition;

    /**
     * Variable to keep browse title
     */
    private String mBrowseTitle;

    /**
     * Variable to keep search string
     */
    private String mSearchText;

    /**
     * Variable to keep back track information.
     */
    private boolean mIsBackTrackNeeded = true;

    /**
     * @brief Empty constructor for initialization process.
     */
    public BrowseCategoryInfo() {
        // Empty Constructor
    }

    /**
     * @brief Constructor for BrowseCategoryInfo
     * @param browseContext : browse context
     */
    public BrowseCategoryInfo(BrowseContext browseContext) {
        mBrowseContext = browseContext;
    }

    /**
     * @brief Copy Constructor for BrowseCategoryInfo
     * @param browseCategoryInfo : browse category info
     */
    public BrowseCategoryInfo(BrowseCategoryInfo browseCategoryInfo) {
        if (browseCategoryInfo != null) {
            BrowseContext browseContext = browseCategoryInfo.getBrowseContext();
            mBrowseContext = new BrowseContext();
            mBrowseContext.setCategoryType(browseContext.getCategoryType());
            mBrowseContext.setItemId(browseContext.getItemId());
            mBrowseContext.setListType(browseContext.getListType());
            mBrowseLevel = browseCategoryInfo.mBrowseLevel;
            mLastScrollPosition = browseCategoryInfo.mLastScrollPosition;
            mBrowseTitle = browseCategoryInfo.mBrowseTitle;
            mSearchText = browseCategoryInfo.mSearchText;
            mIsBackTrackNeeded = true;
        }
    }

    /**
     * @brief Method to get browse context
     * @return BrowseContext : browse context
     */
    public BrowseContext getBrowseContext() {
        return mBrowseContext;
    }

    /**
     * @brief Method to get browse level
     * @return int : browse level
     */
    public int getBrowseLevel() {
        return mBrowseLevel;
    }

    /**
     * @brief Method to get browse title
     * @return int : browse title
     */
    public String getBrowseTitle() {
        return mBrowseTitle;
    }

    /**
     * @brief Method to get Search String
     * @return String : search string
     */
    public String getSearchString() {
        return mSearchText;
    }

    /**
     * @brief Method to set Search String
     * @param searchString : Search String
     */
    public void setSearchString(String searchString) {
        mSearchText = searchString;
    }

    /**
     * @brief Method to get last scroll position
     * @return int : last scroll position
     */
    public int getLastScrollPosition() {
        return mLastScrollPosition;
    }

    /**
     * @brief Method to get back Track info
     * @return boolean : back Track info
     */
    public boolean isBackTrackNeeded() {
        return mIsBackTrackNeeded;
    }

    /**
     * @brief Method to set browse context
     * @param browseContext : browse context
     */
    public void setBrowseContext(BrowseContext browseContext) {
        mBrowseContext = browseContext;
    }

    /**
     * @brief Method to set browse level
     * @param browseLevel : browse level
     */
    public void setBrowseLevel(int browseLevel) {
        mBrowseLevel = browseLevel;
    }

    /**
     * @brief Method to set last scroll position
     * @param lastScrollPosition : last scroll position
     */
    public void setLastScrollPosition(int lastScrollPosition) {
        mLastScrollPosition = lastScrollPosition;
    }

    /**
     * @brief Method to set browse title
     * @param browseTitle : browse title
     */
    public void setBrowseTitle(String browseTitle) {
        mBrowseTitle = browseTitle;
    }

    /**
     * @brief Method to added print the browse category info values
     * @return String : browse category info value
     */
    @Override
    public String toString() {
        return "BrowseCategoryInfo{"
                + "mBrowseContext=" + mBrowseContext
                + ", mBrowseLevel=" + mBrowseLevel
                + ", mLastScrollPosition=" + mLastScrollPosition
                + ", mSearchText=" + mSearchText
                + ", mBrowseTitle='" + mBrowseTitle + '\''
                + '}';
    }

    /**
     * @brief Method to set back track info
     * @param isNeeded : back track info
     */
    public void setIsBackTrackNeeded(boolean isNeeded) {
        mIsBackTrackNeeded = isNeeded;
    }
}