/**
 * @file        FeatureSetServiceCallBack.java
 * @brief       This class is a stub implementation for
 *              {@link com.mitsubishielectric.ahu.lib.featuresetserviceinterface.IFeatureSetService}.
 *              bind AIDL.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Unnikrishnan SR
 */

package com.mitsubishielectric.ahu.appservice.featuresetservice.stub;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.featuresetservice.data.FeatureSetServiceManager;
import com.mitsubishielectric.ahu.lib.featuresetserviceinterface.IFeatureSetService;

/**
 * @brief This class is a stub implementation for
 *        {@link com.mitsubishielectric.ahu.lib.featuresetserviceinterface.IFeatureSetService}.
 *        bind AIDL.
 *
 */
public class FeatureSetServiceCallBack extends IFeatureSetService.Stub {

    /**
     * Member variable for keeping the instance of FeatureSetServiceManager.
     */
    private final FeatureSetServiceManager mFeatureSetServiceManager =
            FeatureSetServiceManager.getFeatureSetServiceManager();

    /**
     * @brief Boolean function to verify feature availability.
     * @param featureId : Feature Id
     * @returns boolean: true/false based on feature availability.
     */
    @Override
    public boolean isAvailable(int featureId) throws RemoteException {
        return mFeatureSetServiceManager.isAvailable(featureId);
    }

    /**
     * @brief Integer method to get the value of  feature based on
     *        feature Id
     * @param featureId : Feature Id
     * @return integer : integer value based on feature.
     */
    @Override
    public int getIntFeature(int featureId) throws RemoteException {
        return mFeatureSetServiceManager.getIntFeature(featureId);
    }

    /**
     * @brief : Float method to get the value of  feature based on
     *          feature Id
     * @param featureId : Feature Id
     * @return Float : integer value based on feature.
     */
    @Override
    public float getFloatFeature(int featureId) throws RemoteException {
        return mFeatureSetServiceManager.getFloatFeature(featureId);
    }
}
