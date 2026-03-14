/**
 * @file        RvcAppServiceBaseInterface.java
 * @brief       Rvc app service base interface class which will act as a gateway for Rvc app
 *              service and other apps.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Zubair KK
 */

package com.mitsubishielectric.ahu.appservice.normalrvcappservice.data.stubs;

import com.mitsubishielectric.ahu.appservice.normalrvcappservice.NormalRvcAppServiceManager;
import com.mitsubishielectric.ahu.appservice.normalrvcappservice.data.settings.CameraSettingsManager;
import com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.ICameraSettingsAidl;
import com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.ICameraSettingsNotificationAidl;
import com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.ICameraSvcSettingsNotificationAidl;
import com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.IRvcAppServiceBaseAidl;
import com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.IRvcAppServiceCameraInterface;
import com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.IRvcAppServiceListener;

/**
 * @brief Base interface class which will act as a gateway for Rvc app service and other apps.
 */
public class RvcAppServiceBaseInterface extends IRvcAppServiceBaseAidl.Stub {

    /**
     * Member variable to store {@link NormalRvcAppServiceManager} object.
     */
    private final NormalRvcAppServiceManager mNormalRvcAppServiceManager
            = NormalRvcAppServiceManager.getNormalRvcAppServiceManager();

    /**
     * @brief Api to register sync connection
     * @return IRvcAppServiceCameraInterface: Rvc app service camera interfaces object
     */
    @Override
    public IRvcAppServiceCameraInterface getSyncConnection() {
        return new RvcAppServiceInterface();
    }

    /**
     * @brief Api to register async connection
     * @param rvcAppServiceListener : rvc app service listener object
     */
    @Override
    public void registerAsyncConnection(IRvcAppServiceListener rvcAppServiceListener) {
        mNormalRvcAppServiceManager.registerAsyncConnection(rvcAppServiceListener);
    }

    /**
     * @brief Api to unregister async connection
     * @param rvcAppServiceListener : rvc app service listener object
     */
    @Override
    public void unregisterAsyncConnection(IRvcAppServiceListener rvcAppServiceListener) {
        mNormalRvcAppServiceManager.unregisterAsyncConnection(rvcAppServiceListener);
    }


    /**
     * @brief Api to register settings sync connection
     * @return ICameraSettingsAidl: Rvc app service camera interfaces object
     */
    @Override
    public ICameraSettingsAidl getSettingsSyncConnection() {
        return new CameraSettingsInterface();
    }

    /**
     * @brief Api to register settings async connection
     * @param cameraSettingsNotificationAidl : rvc app service listener object
     */
    @Override
    public void registerSettingsAsyncConnection(
            ICameraSettingsNotificationAidl cameraSettingsNotificationAidl) {
        CameraSettingsManager cameraSettingsManager =
                mNormalRvcAppServiceManager.getCameraSettingsManager();
        if (cameraSettingsManager != null) {
            cameraSettingsManager
                    .registerSettingsAsyncConnection(cameraSettingsNotificationAidl);
        }
    }

    /**
     * @brief Api to register settings async connection
     * @param cameraSvcSettingsNotificationAidl : rvc app service listener object
     */
    @Override
    public void registerSvcSettingsAsyncConnection(
            ICameraSvcSettingsNotificationAidl cameraSvcSettingsNotificationAidl) {
        CameraSettingsManager cameraSettingsManager =
                mNormalRvcAppServiceManager.getCameraSettingsManager();
        if (cameraSettingsManager != null) {
            cameraSettingsManager
                    .registerSvcSettingsAsyncConnection(cameraSvcSettingsNotificationAidl);
        }
    }

    /**
     * @brief Api to un-register settings async connection
     * @param cameraSettingsNotificationAidl : rvc app service listener object
     */
    @Override
    public void unregisterSettingsAsyncConnection(
            ICameraSettingsNotificationAidl cameraSettingsNotificationAidl) {
        mNormalRvcAppServiceManager.getCameraSettingsManager()
                .unregisterSettingsAsyncConnection(cameraSettingsNotificationAidl);
    }

    /**
     * @brief Api to un-register settings async connection
     * @param cameraSvcSettingsNotificationAidl : rvc app service listener object
     */
    @Override
    public void unregisterSvcSettingsAsyncConnection(
            ICameraSvcSettingsNotificationAidl cameraSvcSettingsNotificationAidl) {
        mNormalRvcAppServiceManager.getCameraSettingsManager()
                .unregisterSvcSettingsAsyncConnection(cameraSvcSettingsNotificationAidl);
    }
}
