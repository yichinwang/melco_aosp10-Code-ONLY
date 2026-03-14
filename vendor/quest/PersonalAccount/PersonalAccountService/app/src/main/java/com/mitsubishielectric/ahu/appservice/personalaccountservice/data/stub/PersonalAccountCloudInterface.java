/**
 * @file        PersonalAccountCloudInterface.java
 * @brief       This class is used to handle interface events for cloud api
 * @copyright   COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED.
 * @author      Jesto Paul
 */


package com.mitsubishielectric.ahu.appservice.personalaccountservice.data.stub;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.personalaccountservice.data.personalaccount.PersonalAccountManager;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.FCAProfile;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.IPersonalAccountCloudInterface;

import java.util.List;

/**
 * @brief This class is used to handle interface events between cloud and PA.
 */
public class PersonalAccountCloudInterface extends IPersonalAccountCloudInterface.Stub {


    /**
     * instance of PersonalAccountManager
     */
    private final PersonalAccountManager mPersonalAccountManagerInstance =
            PersonalAccountManager.getAccountManagerInstance();

    /**
     * @brief This method is used to get the auto load status.
     * @return int return the auto load status.
     * @throws RemoteException exception throwing
     */
    @Override
    public int getDownloadSyncType() throws RemoteException {
        return mPersonalAccountManagerInstance.getDownloadSyncType();
    }

    /**
     * @brief This method is used to set the auto load status.
     * @param type Variable to indicate the auto load status
     * @return boolean status of  auto load.
     * @throws RemoteException exception throwing
     */
    @Override
    public boolean setDownloadSyncType(int type) throws RemoteException {
        return mPersonalAccountManagerInstance.setDownloadSyncType(type);
    }

    /**
     * @brief This method is used to get the auto-sync status.
     * @return int return the auto-sync status.
     * @throws RemoteException exception throwing
     */
    @Override
    public int getUploadSyncType() throws RemoteException {
        return mPersonalAccountManagerInstance.getUploadSyncType();
    }

    /**
     * @brief This method is used to set the auto-sync status.
     * @param type Variable to indicate the auto-sync status.
     * @return boolean status of  auto-sync
     * @throws RemoteException exception throwing
     */
    @Override
    public boolean setUploadSyncType(int type) throws RemoteException {
        return mPersonalAccountManagerInstance.setUploadSyncType(type);
    }

    /**
     * brief This method is used to sets all profile
     * @param profileData Variable to indicate all profile data including settings data in Json
     * @throws RemoteException exception throwing
     */
    @Override
    public void setAllProfileData(String profileData) throws RemoteException {
        mPersonalAccountManagerInstance.setAllProfileData(profileData);
    }

    /**
     * @brief This method is used to get the all profile data
     * @return String return the all profile data
     * @throws RemoteException exception throwing
     */
    @Override
    public String getAllProfileData() throws RemoteException {
        return mPersonalAccountManagerInstance.getAllSecondPartyAppProfileData();
    }

    /**
     * @brief This method is used to getCurrentProfile
     * @return FcaProfile return currentProfile.
     * @throws RemoteException exception throwing
     */
    @Override
    public FCAProfile getCurrentProfile() throws RemoteException {
        return mPersonalAccountManagerInstance.getCurrentFcaProfile();
    }

    /**
     * @brief This method is used to return the list of profiles, with profile data
     * @return FcaProfile list return the list of FcaProfile.
     * @throws RemoteException exception throwing
     */
    @Override
    public List<FCAProfile> getProfileList() throws RemoteException {
        return mPersonalAccountManagerInstance.getFcaProfileList();
    }
}
