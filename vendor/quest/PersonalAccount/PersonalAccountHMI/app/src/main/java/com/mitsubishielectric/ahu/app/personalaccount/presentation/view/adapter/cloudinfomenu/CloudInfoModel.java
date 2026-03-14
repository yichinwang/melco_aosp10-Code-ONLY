/**
 * @file CloudInfoModel.java
 * @brief cloud info object class
 * @copyright COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED.
 * @author Ashil.
 */

package com.mitsubishielectric.ahu.app.personalaccount.presentation.view.adapter.cloudinfomenu;

public class CloudInfoModel {

    /**
     * variable to denote View type heading
     */
    public static final int VIEW_TYPE_HEADING = 0;

    /**
     * variable to denote View type content with image
     */
    public static final int VIEW_TYPE_CONTENT_WITH_IMAGE = 1;

    /**
     * variable to denote View type heading with content
     */
    public static final int VIEW_TYPE_HEADING_WITH_CONTENT = 2;

    /**
     * variable to hold heading
     */
    private String mHeading;

    /**
     * variable to hold content
     */
    private String mContent;

    /**
     *  variable to hold to show cloud icon in heading
     */
    private boolean mIsShowCloudIcon = false;

    /**
     * view is enabled or not
     */
    private boolean mIsViewEnabled = true;

    /**
     *  type of view
     */
    private int mViewType = VIEW_TYPE_HEADING;

    /**
     * @brief Method to get heading
     * @return heading
     */
    public String getHeading() {
        return mHeading;
    }

    /**
     * @brief Method to set heading
     * @param mHeading heading
     */
    public void setHeading(String mHeading) {
        this.mHeading = mHeading;
    }

    /**
     * @brief Method to get content
     * @return content
     */
    public String getContent() {
        return mContent;
    }

    /**
     * @brief Method to set content
     * @param mContent content
     */
    public void setContent(String mContent) {
        this.mContent = mContent;
    }

    /**
     * @brief Method to get show cloud icon
     * @return true or false
     */
    public boolean isShowCloudIcon() {
        return mIsShowCloudIcon;
    }

    /**
     * @brief Method to set cloud icon visibility
     * @param showCloudIcon visibile or not
     */
    public void setShowCloudIcon(boolean showCloudIcon) {
        mIsShowCloudIcon = showCloudIcon;
    }

    /**
     * @brief Method to get view is enable or not
     * @return boolean true or false
     */
    public boolean isViewEnabled() {
        return mIsViewEnabled;
    }

    /**
     * @brief Method to set view enable or not
     * @param viewEnabled true or false
     */
    public void setViewEnabled(boolean viewEnabled) {
        mIsViewEnabled = viewEnabled;
    }

    /**
     * @brief Method to get view type
     * @return int view type
     */
    public int getViewType() {
        return mViewType;
    }

    /**
     * @brief Method to set view type
     * @param viewType type of view
     */
    public void setViewType(int viewType) {
        this.mViewType = viewType;
    }
}
