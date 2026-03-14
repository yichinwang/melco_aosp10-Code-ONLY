/**
 * @file       TestData.java
 * @brief      TestData will be used to store test data read from test_data_api.xml
 *             and test_data_operations.xml.
 * @copyright  COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Vivek Mampilly
 */

package com.mitsubishielectric.ahu.app.alexaadaptertestapplication.common;

public class TestData {
    /**
     * Variable to store item id.
     */
    private int mItemId;

    /**
     * Variable to store parent id.
     */
    private int mParentItemId;

    /**
     * Variable to store item view type.
     */
    private int mItemViewType;

    /**
     * Variable to store item name.
     */
    private String mItemName;

    /**
     * Variable to store value set by user.
     */
    private String mSetValue;

    /**
     * Variable to store item api type.
     */
    private String mApiType;

    /**
     * @brief Constructor with parameter.
     * @param itemId Item id.
     * @param parentId Parent id.
     * @param itemName Item name.
     * @param itemViewType Item type.
     */
    public TestData(int itemId, int parentId, String itemName, int itemViewType, String apiType) {
        mItemId = itemId;
        mItemName = itemName;
        mItemViewType = itemViewType;
        mParentItemId = parentId;
        mApiType = apiType;
        mSetValue = "";
    }

    /**
     * @brief  Method to convert object to string.
     * @return return string created from object.
     */
    @Override
    public String toString() {
        return "TestData{"
                + "mItemId=" + mItemId
                + ", mParentItemId=" + mParentItemId
                + ", mItemType=" + mItemViewType
                + ", mItemName='" + mItemName + '\'' + '}';
    }

    /**
     * @brief  Method to get item id.
     * @return returns item id.
     */
    public int getItemId() {
        return mItemId;
    }

    /**
     * @brief  Method to get view type.
     * @return returns view type.
     */
    public int getItemViewType() {
        return mItemViewType;
    }

    /**
     * @brief  Method to get parent id.
     * @return returns parent id.
     */
    public int getParentItemId() {
        return mParentItemId;
    }

    /**
     * @brief  Method to get item name.
     * @return returns item name.
     */
    public String getItemName() {
        return mItemName;
    }

    /**
     * @brief  Method to get user provided value.
     * @return returns user set value.
     */
    public String getSetValue() {
        return mSetValue;
    }

    /**
     * @brief  Method to get api type.
     * @return Api type.
     */
    public String getApiType() {
        return mApiType;
    }

    /**
     * @brief Method to set user provide value.
     * @param setValue : user provided value.
     */
    public void setSetValue(String setValue) {
        mSetValue = setValue;
    }
}
