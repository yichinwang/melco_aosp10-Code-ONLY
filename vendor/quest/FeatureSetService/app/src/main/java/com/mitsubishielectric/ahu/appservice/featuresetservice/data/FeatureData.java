/**
 * @file FeatureData.java
 * @brief POJO class for defining feature data
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Unnikrishnan SR
 */

package com.mitsubishielectric.ahu.appservice.featuresetservice.data;


/**
 * @brief POJO class for defining feature data
 */
public class FeatureData {

    /**
     * Integer variable to store feature Id
     */
    private int mFeatureId;

    /**
     * String variable to store proxi name
     */
    private String mProxi;

    /**
     * Integer variable to store default value
     */
    private int mDefaultValue;

    /**
     * Boolean variable to store feature status
     */
    private boolean mStatus;

    /**
     * integer value for data-type
     */
    private int mDataType;

    /**
     * Integer value as featureset return-value
     */
    private int mIntegerReturnValue;

    /**
     * Float value as featureset return-value
     */
    private float mFloatReturnValue;

    /**
     * @brief Default Constructor
     */
    public FeatureData() {

    }

    /**
     * @param featureId    : feature Id value
     * @param proxi        : predefined proxi key
     * @param defaultValue : value from VCS
     * @param status       : current status
     * @brief Constructor for adding parameters for feature
     */
    public FeatureData(int featureId, String proxi, int defaultValue, boolean status, int
            dataType) {
        this.mFeatureId = featureId;
        this.mProxi = proxi;
        this.mDefaultValue = defaultValue;
        this.mStatus = status;
        this.mDataType = dataType;
    }

    /**
     * @return int : feature Id
     * @brief Method to get feature Id
     */
    public int getId() {
        return mFeatureId;
    }

    /**
     * @param featureId : feature Id
     * @brief Method to set feature Id
     */
    public void setId(int featureId) {
        this.mFeatureId = featureId;
    }


    /**
     * @return String : proxi value
     * @brief Method to get proxi value
     */
    public String getProxi() {
        return mProxi;
    }


    /**
     * @param proxi : proxi value
     * @brief Method to set proxi value
     */
    public void setProxi(String proxi) {
        this.mProxi = proxi;
    }

    /**
     * @return int : defaultValue
     * @brief Method to return default value
     */
    public int getDefaultValue() {
        return mDefaultValue;
    }

    /**
     * @param defaultValue : default value
     * @brief Method to set default value
     */
    public void setDefaultValue(int defaultValue) {
        this.mDefaultValue = defaultValue;
    }

    /**
     * @return boolean : status
     * @brief Method to get status
     */
    public boolean getStatus() {
        return mStatus;
    }

    /**
     * @param status : status
     * @brief Method to set status
     */
    public void setStatus(boolean status) {
        this.mStatus = status;
    }

    public int getDataType() {
        return mDataType;
    }

    public void setDataType(int mDataType) {
        this.mDataType = mDataType;
    }

    public int getIntegerReturnValue() {
        return mIntegerReturnValue;
    }

    public void setIntegerReturnValue(int mIntegerReturnValue) {
        this.mIntegerReturnValue = mIntegerReturnValue;
    }

    public float getFloatReturnValue() {
        return mFloatReturnValue;
    }

    public void setFloatReturnValue(float mFloatReturnValue) {
        this.mFloatReturnValue = mFloatReturnValue;
    }
}
