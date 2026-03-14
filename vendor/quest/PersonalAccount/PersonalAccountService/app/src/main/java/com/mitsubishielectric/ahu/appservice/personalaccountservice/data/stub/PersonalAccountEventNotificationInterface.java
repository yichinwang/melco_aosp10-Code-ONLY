/**
 * @file        PersonalAccountEventNotificationInterface.java
 * @brief       This class is used to handle vehicle module interface events.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED.
 * @author      Binil S
 */

package com.mitsubishielectric.ahu.appservice.personalaccountservice.data.stub;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.personalaccountservice.data.personalaccount.PersonalAccountManager;
import com.mitsubishielectric.ahu.lib.personalaccountservicecallback.IPersonalAccountEventNotificationInterface;

/**
 * @brief This class is used to handle vehicle module interface events.
 */
public class PersonalAccountEventNotificationInterface extends IPersonalAccountEventNotificationInterface.Stub {

    /**
     * Member variable for keeping the instance of PersonalAccountManager.
     */
    private final PersonalAccountManager mPersonalAccountManagerInstance = PersonalAccountManager
            .getAccountManagerInstance();

    /**
     * @brief This method is used to set event.
     */
    @Override
    public int setEvent(int event) throws RemoteException {
        return mPersonalAccountManagerInstance.setEvent(event);
    }

    @Override
    public int[] getEvents() throws RemoteException {
        return mPersonalAccountManagerInstance.getEvent();
    }

    /**
     * @brief This method is used to remove event.
     */
    @Override
    public int removeEvent(int event) throws RemoteException {
        return mPersonalAccountManagerInstance.removeEvent(event);

    }

    /**
     * @brief This method is used get notification from App Event Manager.
     */
    @Override
    public void notifyAppEventManager(String event) throws RemoteException {
        mPersonalAccountManagerInstance.notifyAppEventManager(event);
    }
}


