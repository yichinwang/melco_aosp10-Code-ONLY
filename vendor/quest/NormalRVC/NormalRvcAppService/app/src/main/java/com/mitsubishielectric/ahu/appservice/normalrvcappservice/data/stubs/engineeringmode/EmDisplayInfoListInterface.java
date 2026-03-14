/**
 * @file        EmDisplayInfoListInterface.java
 * @brief       Stub class for Engineering mode display info list interfaces.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Revathy S Surendran
 */

package com.mitsubishielectric.ahu.appservice.normalrvcappservice.data.stubs.engineeringmode;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.engineeringmode.IEMDisplayConfigInterface;
import com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.engineeringmode.IEMDisplayInfoListInterface;

import com.mitsubishielectric.ahu.normalrvc.IEMDisplayConfig;
import com.mitsubishielectric.ahu.normalrvc.IEMDisplayInfoList;

/**
 * @brief Stub class for Engineering mode display info list interfaces.
 */

public class EmDisplayInfoListInterface extends IEMDisplayInfoListInterface.Stub {

    /**
     * Member variable to store {@link IEMDisplayInfoList} object.
     */
    private IEMDisplayInfoList mIEmDisplayInfoList;

    /**
     * @brief Constructor for this class
     * @param displayInfoList : object of IEMDisplayInfoList
     */
    public EmDisplayInfoListInterface(IEMDisplayInfoList displayInfoList) {
        mIEmDisplayInfoList = displayInfoList;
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
        return mIEmDisplayInfoList.getSize();
    }

    /**
     * @brief Api to get an item from the list
     * @param index : To store corresponding position of list
     * @return IEMDisplayConfigInterface : object with Engineering mode display config interfaces
     * @throws RemoteException : remote exception
     * @throws IllegalStateException : illegal state exception
     * @throws NullPointerException : Null pointer exception
     */
    @Override
    public IEMDisplayConfigInterface getItem(int index) throws RemoteException, IllegalStateException,
            NullPointerException {
        IEMDisplayConfig emDisplayConfig = mIEmDisplayInfoList.getItem(index);
        EmDisplayConfigInterface emDisplayConfigInterface = null;
        if (emDisplayConfig != null) {
            emDisplayConfigInterface = new EmDisplayConfigInterface(emDisplayConfig);
        }
        return emDisplayConfigInterface;
    }
}
