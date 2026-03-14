/**
 * @file        EmCameraConfigListInterface.java
 * @brief       Stub class for Engineering mode camera configuration list interfaces.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Revathy S Surendran
 */

package com.mitsubishielectric.ahu.appservice.normalrvcappservice.data.stubs.engineeringmode;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.engineeringmode.IEMCameraConfigInterface;
import com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.engineeringmode.IEMCameraConfigListInterface;

import com.mitsubishielectric.ahu.normalrvc.IEMCameraConfig;
import com.mitsubishielectric.ahu.normalrvc.IEMCameraConfigList;

/**
 * @brief Stub class for Engineering mode camera configuration list interfaces.
 */
public class EmCameraConfigListInterface extends IEMCameraConfigListInterface.Stub {

    /**
     * Member variable to store {@link IEMCameraConfigList} object.
     */
    private IEMCameraConfigList mEmCameraConfigList;

    /**
     * @brief Constructor for this class
     * @param cameraConfigList : object of IEMCameraConfigList
     */
    public EmCameraConfigListInterface(IEMCameraConfigList cameraConfigList) {
        mEmCameraConfigList = cameraConfigList;
    }

    /**
     * @brief Api to get size of the list
     * @return int : size of the list
     * @throws RemoteException : remote exception
     * @throws IllegalStateException : illegal state exception
     * @throws NullPointerException : Null pointer exception
     */
    @Override
    public int getSize() throws RemoteException, IllegalStateException,
            NullPointerException {
        return mEmCameraConfigList.getSize();
    }

    /**
     * @brief Api to get an item from list
     * @param index : To store corresponding position of list
     * @return IEMCameraConfigInterface : object with Engineering mode camera config interfaces
     * @throws RemoteException : remote exception
     * @throws IllegalStateException : illegal state exception
     * @throws NullPointerException : Null pointer exception
     */
    @Override
    public IEMCameraConfigInterface getItem(int index) throws RemoteException, IllegalStateException,
            NullPointerException {
        IEMCameraConfig emCameraConfig = mEmCameraConfigList.getItem(index);
        EmCameraConfigInterface emCameraConfigInterface = null;
        if (emCameraConfig != null) {
            emCameraConfigInterface = new EmCameraConfigInterface(emCameraConfig);
        }
        return emCameraConfigInterface;
    }
}
