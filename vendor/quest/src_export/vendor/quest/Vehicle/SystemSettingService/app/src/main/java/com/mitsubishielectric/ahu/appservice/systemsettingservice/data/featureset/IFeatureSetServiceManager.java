/**
 * @file       IFeatureSetServiceManager.java
 * @brief      IFeatureSetServiceManager is the interface to notify the feature availability.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Nagarjuna Sudi
 */

package com.mitsubishielectric.ahu.appservice.systemsettingservice.data.featureset;

/**
 * @brief IFeatureSetServiceManager is the interface to notify feature availability.
 */
public interface IFeatureSetServiceManager {

    /**
    * @param featureId : feature id
    * @return boolean : true if feature available else false
    * @brief Boolean method to verify the availability of feature based on
     */
    int getVsmIntFeature(int featureId);

    /**
     * @brief Boolean method to verify the availability of vsm features based on
     *        option Id
     * @param controlId : control option id
     * @return boolean : true if feature available else false
     */
    boolean isVsmFeatureAvailable(int controlId);

    /**
     * @brief Interface to check if Geo Location is initialized
     * @return boolean : true
     */
    boolean isFeatureSetInitialized();
}
