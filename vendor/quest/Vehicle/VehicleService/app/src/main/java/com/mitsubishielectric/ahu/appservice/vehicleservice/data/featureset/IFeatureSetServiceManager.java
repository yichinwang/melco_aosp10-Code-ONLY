/**
 * @file       IFeatureSetServiceManager.java
 * @brief      IFeatureSetServiceManager is the interface to notify the feature availability.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Nagarjuna Sudi
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.data.featureset;

/**
 * @brief IFeatureSetServiceManager is the interface to notify feature availability.
 */
public interface IFeatureSetServiceManager {

    /**
     * @brief Boolean method to verify the availability of feature based on
     *        feature Id
     * @param featureId : feature id
     * @return boolean : true if feature available else false
     */
    boolean isHvacFeatureAvailable(int featureId);

    /**
     * @brief Boolean method to verify the availability of feature based on
     *        feature Id
     * @param featureId : feature id
     * @return boolean : true if feature available else false
     */
    boolean isFeatureAvailable(int featureId);

    /**
     * @brief Boolean method to verify the availability of control option based on
     *        option Id
     * @param controlId : control option id
     * @return boolean : true if feature available else false
     */
    boolean isControlFunctionAvailable(int controlId);

    /**
     * @brief Boolean method to verify the availability of vsm features based on
     *        option Id
     * @param controlId : control option id
     * @return boolean : true if feature available else false
     */
    boolean isVsmFeatureAvailable(int controlId);

    /**
     * @brief Boolean method to verify the availability of Trip features based on
     *        option Id
     * @param controlId : control option id
     * @return int : feature value.
     */
    int getTripIntFeature(int controlId);

    /**
     * @brief Method to get the value of Comfort feature.
     * @param featureId : feature id
     * @return int : feature value.
     */
    int getComfortIntFeature(int featureId);

    /**
     * @brief Method to get the value of AuxSwitch feature.
     * @return int : feature value.
     */
    int getAuxFeatureValue();

    /**
     * @brief Method to get the value of Vsm feature.
     * @param featureId : feature id
     * @return int : feature value.
     */
    int getVsmIntFeature(int featureId);

    /**
     * @brief This method is used get camera tab availability based on the feature id.
     * @param featureId : feature id.
     * @return boolean : true if camera tab is present else false will return.
     */
    boolean isCameraTabFunctionalityAvailable(int featureId);
}
