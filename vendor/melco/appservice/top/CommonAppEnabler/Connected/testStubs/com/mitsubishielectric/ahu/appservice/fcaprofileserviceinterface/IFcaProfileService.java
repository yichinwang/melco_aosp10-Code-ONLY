/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

// IFcaProfileService.aidl
package com.mitsubishielectric.ahu.appservice.fcaprofileserviceinterface;

import android.os.Binder;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.fcaprofileserviceinterface.IFcaFailCallback;
import com.mitsubishielectric.ahu.appservice.fcaprofileserviceinterface.IFcaProfileChangeCallback;
import com.mitsubishielectric.ahu.appservice.fcaprofileserviceinterface.IFcaSyncTypeCallback;
import com.mitsubishielectric.ahu.appservice.fcaprofileserviceinterface.ParselFCAProfile;

import java.util.Map;

public interface IFcaProfileService {

        /**
         * Gets the current profile
         *
         * @return an FCAProfile
         * @RequiresPermission(
         *      com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_PROFILE_READ_HIGH)
         */
        ParselFCAProfile getCurrentProfile() throws RemoteException;

        /**
         * Gets the current profile lists.
         *
         * @return a list of FCAProfiles.
         * @RequiresPermission(
         *      com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_PROFILE_READ_HIGH)
         */
        ParselFCAProfile[] getProfileList() throws RemoteException;

        /**
         * Gets the current profile Data
         *
         * @param type of profile data. Differential or full.
         * @return
         * @RequiresPermission(
         *      com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_PROFILE_READ_HIGH)
         */
        Map getConnectedProfileData(int type) throws RemoteException;

        /**
         * Sets the current profile data.
         *
         * The profile will become active when the vehicle is stopped (not driving).
         * @param key value pairs for profile data.
         * @param type of profile data. Differential or full.
         * @return true if method executed successfully
         * @triggers onSetConnectedProfileDataFailed()
         * @RequiresPermission(
         *      com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_PROFILE_WRITE_HIGH)
         */
        boolean setConnectedProfileData(Map data, int type) throws RemoteException;

        /**
         * Get the upload sync type.
         *
         * @return manual or auto integer indicators
         * @see VALUE_UPLOAD_SYNC_TYPE_AUTO or VALUE_UPLOAD_SYNC_TYPE_MANUAL
         * @RequiresPermission(
         *      com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_PROFILE_READ_HIGH)
         */
        int getUploadSyncType() throws RemoteException;

        /**
         * Set the upload sync type.
         *
         * @param sync type for uploads
         * @see VALUE_UPLOAD_SYNC_TYPE_AUTO or VALUE_UPLOAD_SYNC_TYPE_MANUAL
         * @return manual or auto integer indicators
         * @triggers onUploadSyncTypeChange
         * @RequiresPermission(
         *      com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_PROFILE_WRITE_HIGH)
         */
        boolean setUploadSyncType(int type) throws RemoteException;

        /**
         * Get the download sync type.
         *
         * @return manual or auto integer indicators
         * @see VALUE_DOWNLOAD_SYNC_TYPE_AUTO or VALUE_DOWNLOAD_SYNC_TYPE_MANUAL
         * @RequiresPermission(
         *      com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_PROFILE_READ_HIGH)
         */
        int getDownloadSyncType() throws RemoteException;

        /**
         * Set the download sync type.
         *
         * @param sync type for uploads
         * @see VALUE_DOWNLOAD_SYNC_TYPE_AUTO or VALUE_DOWNLOAD_SYNC_TYPE_MANUAL
         * @return manual or auto integer indicators
         * @triggers onDownloadSyncTypeChange
         * @RequiresPermission(
         *      com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_PROFILE_WRITE_HIGH)
         */
        boolean setDownloadSyncType(int type) throws RemoteException;

        /**
         * Registers callback for changes to sync type.
         *
         * @param callback
         * @return boolean value to determine success
         * @RequiresPermission(
         *      com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_PROFILE_READ_HIGH)
         */
        boolean registerSyncTypeChange(IFcaSyncTypeCallback callback) throws RemoteException;

        /**
         * Unregisters callback for changes to sync type.
         *
         * @param callback
         * @return boolean value to determine success
         * @RequiresPermission(
         *      com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_PROFILE_READ_HIGH)
         */
        boolean unregisterSyncTypeChange(IFcaSyncTypeCallback callback) throws RemoteException;

        /**
         * Registers callback for profile changes.
         *
         * @param callback
         * @return boolean value to determine success
         * @RequiresPermission(
         *      com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_PROFILE_READ_HIGH)
         */
        boolean registerProfileChange(IFcaProfileChangeCallback callback) throws RemoteException;

        /**
         * Unregisters callback for profile changes.
         *
         * @param callback
         * @return boolean value to determine success
         * @RequiresPermission(
         *      com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_PROFILE_READ_HIGH)
         */
        boolean unregisterProfileChange(IFcaProfileChangeCallback callback) throws RemoteException;

        /**
         * Registers listening fail profile
         *
         * @param callback
         * @return boolean value to determine success
         * @RequiresPermission(
         *      com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_PROFILE_READ_HIGH)
         */
        boolean registerFailCallback(IFcaFailCallback callback) throws RemoteException;

        /**
         * Unregisters listening fail profile.
         *
         * @param callback
         * @return boolean value to determine success
         * @RequiresPermission(
         *      com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_PROFILE_READ_HIGH)
         */
        boolean unregisterFailCallback(IFcaFailCallback callback) throws RemoteException;

        public static abstract class Stub extends Binder implements IFcaProfileService {

        }
}
