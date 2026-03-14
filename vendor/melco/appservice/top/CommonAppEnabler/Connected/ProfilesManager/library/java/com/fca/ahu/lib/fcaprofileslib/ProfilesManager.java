/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.fca.ahu.lib.fcaprofileslib;

import android.os.RemoteException;
import com.mitsubishielectric.ahu.appservice.fcaprofileserviceinterface.IFcaFailCallback;
import com.mitsubishielectric.ahu.appservice.fcaprofileserviceinterface.IFcaProfileChangeCallback;
import com.mitsubishielectric.ahu.appservice.fcaprofileserviceinterface.IFcaProfileService;
import com.mitsubishielectric.ahu.appservice.fcaprofileserviceinterface.IFcaSyncTypeCallback;
import com.mitsubishielectric.ahu.appservice.fcaprofileserviceinterface.ParselFCAProfile;

import com.fca.uconnect.managers.IProfilesManager;
import com.fca.uconnect.InvalidID;
import com.fca.uconnect.PropertyNotSupported;
import com.fca.uconnect.ProfileDataNotAvailableException;

import java.util.Arrays;
import java.util.HashSet;
import java.util.HashMap;
import java.util.Set;

public final class ProfilesManager implements IProfilesManager {

    private final IFcaProfileService mService;

    private final Set<FcaProfileChangeCallback> mFcaProfileChangeCallbackList = new HashSet<>();
    private final Set<FcaSyncTypeCallback> mFcaSyncTypeCallbackList = new HashSet<>();
    private final Set<FcaFailCallback> mFcaFailCallbackList = new HashSet<>();

    private final IFcaProfileChangeCallback mFcaProfileChangeCallback =
            new IFcaProfileChangeCallback.Stub() {

                @Override
                public void onCurrentProfileChange(ParselFCAProfile currentProfile) {
                    for (FcaProfileChangeCallback cb : mFcaProfileChangeCallbackList) {
                        cb.onCurrentProfileChange(currentProfile);
                    }
                }

                @Override
                public void onProfileListChange(ParselFCAProfile[] updatedProfiles) {
                    for (FcaProfileChangeCallback cb : mFcaProfileChangeCallbackList) {
                        cb.onProfileListChange(updatedProfiles);
                    }
                }

                @Override
                public void onProfileDataChange() {
                    for (FcaProfileChangeCallback cb : mFcaProfileChangeCallbackList) {
                        cb.onProfileDataChange();
                    }
                }
            };

    private final IFcaSyncTypeCallback mFcaSyncTypeCallback =
            new IFcaSyncTypeCallback.Stub() {

                @Override
                public void onUploadSyncTypeChange(int newSyncType) {
                    for (FcaSyncTypeCallback cb : mFcaSyncTypeCallbackList) {
                        cb.onUploadSyncTypeChange(newSyncType);
                    }
                }

                @Override
                public void onDownloadSyncTypeChange(int newSyncType) {
                    for (FcaSyncTypeCallback cb : mFcaSyncTypeCallbackList) {
                        cb.onDownloadSyncTypeChange(newSyncType);
                    }
                }
            };

    private final IFcaFailCallback mFcaFailCallback =
            new IFcaFailCallback.Stub() {

                @Override
                public void onUploadSyncTypeFailed() {
                    for (FcaFailCallback cb : mFcaFailCallbackList) {
                        cb.onUploadSyncTypeFailed();
                    }
                }

                @Override
                public void onDownloadSyncTypeFail() {
                    for (FcaFailCallback cb : mFcaFailCallbackList) {
                        cb.onDownloadSyncTypeFail();
                    }
                }

                @Override
                public void onSetConnectedProfileDataFailed() {
                    for (FcaFailCallback cb : mFcaFailCallbackList) {
                        cb.onSetConnectedProfileDataFailed();
                    }
                }
            };

    /**
     * ProfilesManager constructor
     */
    public ProfilesManager(IFcaProfileService serviceConnection) {
        mService = serviceConnection;
    }

    /**
     * Gets manager version
     *
     * @return an Version
     */
    @Override
    public String getManagerVersion() {
        return version;
    }

    /**
     * Gets the current profile
     *
     * @return an FCAProfile
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_PROFILE_READ_HIGH)
     */
    @Override
    public FCAProfile getCurrentProfile()
            throws PropertyNotSupported, ProfileDataNotAvailableException {
        try {
            return mService.getCurrentProfile();
        } catch (RemoteException e) {
            return null;
        } catch (IllegalStateException e) {
            throw new ProfileDataNotAvailableException();
        }
    }

    /**
     * Gets the current profile lists.
     *
     * @return a list of FCAProfiles.
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_PROFILE_READ_HIGH)
     */
    @Override
    public FCAProfile[] getProfileList()
            throws PropertyNotSupported, ProfileDataNotAvailableException {
       try {
            return mService.getProfileList();
        } catch (RemoteException e) {
            return null;
        } catch (IllegalStateException e) {
            throw new ProfileDataNotAvailableException();
        }
    }

    /**
     * Gets the current profile Data
     *
     * @param type of profile data. Differential or full.
     * @return key value pairs for profile data.
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_PROFILE_READ_HIGH)
     */
    @Override
    public HashMap<String,String> getConnectedProfileData(int type)
            throws PropertyNotSupported, ProfileDataNotAvailableException {
        try {
            return new HashMap<String,String> (mService.getConnectedProfileData(type));
        } catch (RemoteException e) {
            return null;
        } catch (IllegalStateException e) {
            throw new ProfileDataNotAvailableException();
        }
    }

    /**
     * Sets the current profile data.
     *
     * The profile will become active when the vehicle is stopped (not driving).
     * @param key value pairs for profile data.
     * @param type of profile data. Differential or full.
     * @return true if method executed successfully
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     * @triggers onSetConnectedProfileDataFailed()
     * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_PROFILE_WRITE_HIGH)
     */
    @Override
    public boolean setConnectedProfileData(HashMap<String,String> data, int type)
            throws PropertyNotSupported, ProfileDataNotAvailableException {
        try {
            if (data == null) {
                return false;
            }
            return mService.setConnectedProfileData(
                new HashMap<String, String>(data), type);
        } catch (RemoteException e) {
            return false;
        } catch (IllegalStateException e) {
            throw new ProfileDataNotAvailableException();
        }
    }

    /**
     * Get the upload sync type.
     *
     * @return manual or auto integer indicators
     * @see VALUE_UPLOAD_SYNC_TYPE_AUTO or VALUE_UPLOAD_SYNC_TYPE_MANUAL
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_PROFILE_READ_HIGH)
     */
    @Override
    public int getUploadSyncType() throws PropertyNotSupported {
        try {
            return mService.getUploadSyncType();
        } catch (RemoteException e) {
            return IProfilesManager.VALUE_UPLOAD_SYNC_TYPE_AUTO;
        }
    }

    /**
     * Set the upload sync type.
     *
     * @param sync type for uploads
     * @see VALUE_UPLOAD_SYNC_TYPE_AUTO or VALUE_UPLOAD_SYNC_TYPE_MANUAL
     * @return manual or auto integer indicators
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     * @triggers onUploadSyncTypeChange
     * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_PROFILE_WRITE_HIGH)
     */
    @Override
    public boolean setUploadSyncType(int type) throws PropertyNotSupported {
        try {
            return mService.setUploadSyncType(type);
        } catch (RemoteException e) {
            return false;
        }
    }

    /**
     * Get the download sync type.
     *
     * @return manual or auto integer indicators
     * @see VALUE_DOWNLOAD_SYNC_TYPE_AUTO or VALUE_DOWNLOAD_SYNC_TYPE_MANUAL
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_PROFILE_READ_HIGH)
     */
    @Override
    public int getDownloadSyncType() throws PropertyNotSupported {
         try {
            return mService.getDownloadSyncType();
        } catch (RemoteException e) {
            return IProfilesManager.VALUE_DOWNLOAD_SYNC_TYPE_AUTO;
        }
    }

    /**
     * Set the download sync type.
     *
     * @param sync type for uploads
     * @see VALUE_DOWNLOAD_SYNC_TYPE_AUTO or VALUE_DOWNLOAD_SYNC_TYPE_MANUAL
     * @return manual or auto integer indicators
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     * @triggers onDownloadSyncTypeChange
     * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_PROFILE_WRITE_HIGH)
     */
    @Override
    public boolean setDownloadSyncType(int type) throws PropertyNotSupported {
        try {
            return mService.setDownloadSyncType(type);
        } catch (RemoteException e) {
            return false;
        }
    }

    /**
     * Registers callback for changes to sync type.
     *
     * @param callback
     * @return boolean value to determine success
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_PROFILE_READ_HIGH)
     */
    @Override
    public boolean registerSyncTypeChange(FcaSyncTypeCallback callback)
        throws PropertyNotSupported {
        try {
            boolean isRegister = true;

            if (callback == null) {
                return false;
            }

            // Register this callback if list is empty
            if (mFcaSyncTypeCallbackList.isEmpty()) {
                isRegister = mService.registerSyncTypeChange(mFcaSyncTypeCallback);
            }

            boolean isAdd = mFcaSyncTypeCallbackList.add(callback);
            return isRegister && isAdd;

        } catch (RemoteException e) {
            return false;
        }
    }

    /**
     * Unregisters callback for changes to sync type.
     *
     * @param callback
     * @return boolean value to determine success
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_PROFILE_READ_HIGH)
     */
    @Override
    public boolean unregisterSyncTypeChange(FcaSyncTypeCallback callback)
        throws PropertyNotSupported {
        try {
            if (callback == null) {
                return false;
            }

            boolean isRemove = mFcaSyncTypeCallbackList.remove(callback);
            boolean isEmpty = mFcaSyncTypeCallbackList.isEmpty();

            // Unregister this callback if list is now empty
            if (isRemove && isEmpty) {
                return mService.unregisterSyncTypeChange(mFcaSyncTypeCallback);
            }

            return false;

        } catch (RemoteException e) {
            return false;
        }
    }

    /**
     * Registers callback for profile changes.
     *
     * @param callback
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     * @return boolean value to determine success
     * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_PROFILE_READ_HIGH)
     */
    @Override
    public boolean registerProfileChange(FcaProfileChangeCallback callback)
        throws PropertyNotSupported {
        try {
            boolean isRegister = true;

            if (callback == null) {
                return false;
            }

            // Register this callback if list is empty
            if (mFcaProfileChangeCallbackList.isEmpty()) {
                isRegister = mService.registerProfileChange(mFcaProfileChangeCallback);
            }

            boolean isAdd = mFcaProfileChangeCallbackList.add(callback);
            return isRegister && isAdd;

        } catch (RemoteException e) {
            return false;
        }
    }

    /**
     * Unregisters callback for profile changes.
     *
     * @param callback
     * @return boolean value to determine success
     * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_PROFILE_READ_HIGH)
     */
    @Override
    public boolean unregisterProfileChange(FcaProfileChangeCallback callback)
        throws PropertyNotSupported {
        try {
            if (callback == null) {
                return false;
            }

            boolean isRemove = mFcaProfileChangeCallbackList.remove(callback);
            boolean isEmpty = mFcaProfileChangeCallbackList.isEmpty();

            // Unregister this callback if list is now empty
            if (isRemove && isEmpty) {
                return mService.unregisterProfileChange(mFcaProfileChangeCallback);
            }

            return false;

        } catch (RemoteException e) {
            return false;
        }
    }

    /**
     * Registers listening to changes to profile list
     *
     * @param callback
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     * @return true if method executed successfully
     * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_PROFILE_READ_HIGH)
     */
    @Override
    public boolean registerProfileListChange(FcaProfileChangeCallback callback)
        throws PropertyNotSupported {
        throw new PropertyNotSupported();
    }

    /**
     * Unregisters listening to changes to profile list
     *
     * @param callback
     * @return boolean value to determine success
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_PROFILE_READ_HIGH)
     */
    @Override
    public boolean unregisterProfileListChange(FcaProfileChangeCallback callback)
        throws PropertyNotSupported {
        throw new PropertyNotSupported();
    }

    /**
     * Registers listening fail profile
     *
     * @param callback
     * @return boolean value to determine success
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_PROFILE_READ_HIGH)
     */
    @Override
    public boolean registerFailCallback(FcaFailCallback callback) throws PropertyNotSupported {
        try {
            boolean isRegister = true;

            if (callback == null) {
                return false;
            }

            // Register this callback if list is empty
            if (mFcaFailCallbackList.isEmpty()) {
                isRegister = mService.registerFailCallback(mFcaFailCallback);
            }

            boolean isAdd = mFcaFailCallbackList.add(callback);
            return isRegister && isAdd;

        } catch (RemoteException e) {
            return false;
        }
    }

    /**
     * Unregisters listening fail profile.
     *
     * @param callback
     * @return boolean value to determine success
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     * @RequiresPermission(com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_PROFILE_READ_HIGH)
     */
    @Override
    public boolean unregisterFailCallback(FcaFailCallback callback) throws PropertyNotSupported {
        try {
            if (callback == null) {
                return false;
            }

            boolean isRemove = mFcaFailCallbackList.remove(callback);
            boolean isEmpty = mFcaFailCallbackList.isEmpty();

            // Unregister this callback if list is now empty
            if (isRemove && isEmpty) {
                return mService.unregisterFailCallback(mFcaFailCallback);
            }

            return false;

        } catch (RemoteException e) {
            return false;
        }
    }
}
