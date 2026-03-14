/**
 * @file        EmDisplayConfigInterface.java
 * @brief       Stub class for Engineering mode display configuration interfaces.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Revathy S Surendran
 */

package com.mitsubishielectric.ahu.appservice.normalrvcappservice.data.stubs.engineeringmode;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.engineeringmode.IEMDisplayConfigInterface;
import com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.engineeringmode.IEMDisplayControlInterface;

import com.mitsubishielectric.ahu.normalrvc.IEMDisplayConfig;
import com.mitsubishielectric.ahu.normalrvc.IEMDisplayControl;

/**
 * @brief Stub class for Engineering mode display configuration interfaces.
 */
public class EmDisplayConfigInterface extends IEMDisplayConfigInterface.Stub {

    /**
     * Member variable to store {@link IEMDisplayConfig} object.
     */
    private IEMDisplayConfig mIEmDisplayConfig;

    /**
     * @brief Constructor for this class
     * @param displayConfig : To store IEMDisplayConfig object
     */
    public EmDisplayConfigInterface(IEMDisplayConfig displayConfig) {
        mIEmDisplayConfig = displayConfig;
    }

    /**
     * @brief Api to get display resolution width
     * @return int : display resolution width
     * @throws RemoteException : remote exception
     * @throws IllegalStateException : illegal state exception
     * @throws NullPointerException : Null pointer exception
     */
    @Override
    public int getDisplayResolutionWidth() throws RemoteException, IllegalStateException,
            NullPointerException {
        return mIEmDisplayConfig.getDisplayResolutionWidth();
    }

    /**
     * @brief Api to get display resolution height
     * @return int : display resolution height
     * @throws RemoteException : remote exception
     * @throws IllegalStateException : illegal state exception
     * @throws NullPointerException : Null pointer exception
     */
    @Override
    public int getDisplayResolutionHeight() throws RemoteException, IllegalStateException,
            NullPointerException {
        return mIEmDisplayConfig.getDisplayResolutionHeight();
    }

    /**
     * @brief Api to select an item from list
     * @return IEMDisplayControlInterface : object with Engineering mode display control interfaces
     * @throws RemoteException : remote exception
     * @throws IllegalStateException : illegal state exception
     * @throws NullPointerException : Null pointer exception
     */
    @Override
    public IEMDisplayControlInterface select() throws RemoteException, IllegalStateException,
            NullPointerException {
        IEMDisplayControl emDisplayControl = mIEmDisplayConfig.select();
        IEMDisplayControlInterface emDisplayControlInterface = null;
        if (emDisplayControl != null) {
            emDisplayControlInterface = new EmDisplayControlInterface(emDisplayControl);
        }
        return emDisplayControlInterface;
    }
}
