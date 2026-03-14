/**
 * @file        EmCameraConfigInterface.java
 * @brief       Stub class for Engineering mode camera configuration interfaces.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Revathy S Surendran
 */

package com.mitsubishielectric.ahu.appservice.normalrvcappservice.data.stubs.engineeringmode;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.engineeringmode.IEMCameraConfigInterface;
import com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.engineeringmode.IEMDisplayInfoListInterface;
import com.mitsubishielectric.ahu.normalrvc.IEMCameraConfig;
import com.mitsubishielectric.ahu.normalrvc.IEMDisplayInfoList;

/**
 * @brief Stub class for Engineering mode camera configuration interfaces.
 */
public class EmCameraConfigInterface extends IEMCameraConfigInterface.Stub {

    /**
     * Member variable to store {@link IEMCameraConfig} object.
     */
    private IEMCameraConfig mIEmCameraConfig;

    /**
     * @brief Constructor for this class
     * @param cameraConfig : To store IEMCameraConfig object
     */
    public EmCameraConfigInterface(IEMCameraConfig cameraConfig) {
        mIEmCameraConfig = cameraConfig;
    }

    /**
     * @brief Api to get camera resolution width
     * @return int : camera resolution width
     * @throws RemoteException : remote exception
     * @throws IllegalStateException : illegal state exception
     * @throws NullPointerException : Null pointer exception
     */
    @Override
    public int getCameraResolutionWidth() throws RemoteException, IllegalStateException,
            NullPointerException {
        return mIEmCameraConfig.getCameraResolutionWidth();
    }

    /**
     * @brief Api to get camera resolution height
     * @return int : camera resolution height
     * @throws RemoteException : remote exception
     * @throws IllegalStateException : illegal state exception
     * @throws NullPointerException : Null pointer exception
     */
    @Override
    public int getCameraResolutionHeight() throws RemoteException, IllegalStateException,
            NullPointerException {
        return mIEmCameraConfig.getCameraResolutionHeight();
    }

    /**
     * @brief Api to get name
     * @return String : name
     * @throws RemoteException : remote exception
     */
    @Override
    public String getName() throws RemoteException, IllegalStateException, NullPointerException {
        return mIEmCameraConfig.getName();
    }

    /**
     * @brief Api to select an item from list
     * @return IEMDisplayInfoListInterface : object with Engineering mode display info list interfaces
     * @throws RemoteException : remote exception
     * @throws IllegalStateException : illegal state exception
     * @throws NullPointerException : Null pointer exception
     */
    @Override
    public IEMDisplayInfoListInterface select() throws RemoteException, IllegalStateException,
            NullPointerException {
        IEMDisplayInfoList displayInfoList = mIEmCameraConfig.select();
        EmDisplayInfoListInterface emDisplayInfoListInterface = null;
        if (displayInfoList != null) {
            emDisplayInfoListInterface = new EmDisplayInfoListInterface(displayInfoList);
        }
        return emDisplayInfoListInterface;
    }
}
