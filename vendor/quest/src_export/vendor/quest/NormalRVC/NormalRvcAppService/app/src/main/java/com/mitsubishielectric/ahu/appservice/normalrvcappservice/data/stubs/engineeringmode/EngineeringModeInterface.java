/**
 * @file        EngineeringModeInterface.java
 * @brief       Stub class for Engineering mode interfaces.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Revathy S Surendran
 */

package com.mitsubishielectric.ahu.appservice.normalrvcappservice.data.stubs.engineeringmode;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.normalrvcappservice.NormalRvcAppServiceManager;
import com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.engineeringmode.IEMCameraConfigListInterface;
import com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.engineeringmode.IEngineeringModeInterface;

import com.mitsubishielectric.ahu.normalrvc.IEMCameraConfigList;
import com.mitsubishielectric.ahu.normalrvc.IEngineeringMode;

/**
 * @brief Stub class for Engineering mode interfaces.
 */
public class EngineeringModeInterface extends IEngineeringModeInterface.Stub {

    /**
     * Member variable to store {@link IEngineeringMode} object.
     */
    private IEngineeringMode mEngineeringMode;

    /**
     * @brief Constructor for this class
     * @param engineeringMode : object of IEngineeringMode
     */
    public EngineeringModeInterface(IEngineeringMode engineeringMode) {
        mEngineeringMode = engineeringMode;
    }

    /**
     * @brief Api to export config
     * @return boolean : true/false
     * @throws RemoteException : remote exception
     * @throws IllegalStateException : illegal state exception
     * @throws NullPointerException : Null pointer exception
     */
    @Override
    public boolean exportConfig() throws RemoteException, IllegalStateException,
            NullPointerException {
        return mEngineeringMode.exportConfig();
    }

    /**
     * @brief Api to end config
     * @param whetherToSaveConfig : true/false value whether to save config or not
     * @throws RemoteException : remote exception
     * @throws IllegalStateException : illegal state exception
     * @throws NullPointerException : Null pointer exception
     */
    @Override
    public void endConfig(boolean whetherToSaveConfig) throws RemoteException, IllegalStateException,
            NullPointerException {
        mEngineeringMode.endConfig(whetherToSaveConfig);
    }

    /**
     * @brief Api to get camera config list
     * @param isExternal : true for import from external storage otherwise false
     * @return IEMCameraConfigListInterface : object with Engineering mode camera config list interfaces
     * @throws RemoteException : remote exception
     * @throws IllegalStateException : illegal state exception
     * @throws NullPointerException : Null pointer exception
     */
    @Override
    public IEMCameraConfigListInterface getCameraConfigList(boolean isExternal) throws RemoteException,
            IllegalStateException, NullPointerException {
        IEMCameraConfigList cameraConfigList = NormalRvcAppServiceManager
                .getNormalRvcAppServiceManager().getEngineeringModeManager().getEngineeringMode()
                .getCameraConfigList(isExternal);
        EmCameraConfigListInterface emCameraConfigListInterface = null;
        if (cameraConfigList != null) {
            emCameraConfigListInterface = new EmCameraConfigListInterface(cameraConfigList);
        }
        return emCameraConfigListInterface;
    }
}
