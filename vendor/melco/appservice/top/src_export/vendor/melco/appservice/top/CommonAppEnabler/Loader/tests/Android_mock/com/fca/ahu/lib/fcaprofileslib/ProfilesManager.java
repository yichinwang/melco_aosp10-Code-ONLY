package com.fca.ahu.lib.fcaprofileslib;

import com.mitsubishielectric.ahu.appservice.fcaprofileserviceinterface.IFcaProfileService;

import com.fca.uconnect.managers.IProfilesManager;

import java.util.HashMap;

public final class ProfilesManager implements IProfilesManager {

    private final String mVersion = "0.1";

    private final IFcaProfileService mService;

    public ProfilesManager(IFcaProfileService serviceConnection) {
        mService = serviceConnection;
    }

    @Override
    public String getManagerVersion() {
        return mVersion;
    }

    public FCAProfile getCurrentProfile() {
    	return null;
    }

    public FCAProfile[] getProfileList() {
    	return null;
    }

    public HashMap<String,String> getConnectedProfileData(int type) {
    	return null;
    }

    public boolean setConnectedProfileData(HashMap<String,String> data, int type) {
    	return false;
    }

    public String getToken() {
    	return null;
    }

    public boolean setNewToken(String token) {
    	return false;
    }

    public boolean deleteToken() {
    	return false;
    }

    public boolean clearCloudPersonalData() {
    	return false;
    }

    public boolean deleteLocalProfile() {
    	return false;
    }

    public int getUploadSyncType() {
    	return -1;
    }

    public boolean setUploadSyncType(int type) {
    	return false;
    }

    public int getDownloadSyncType() {
    	return -1;
    }

    public boolean setDownloadSyncType(int type) {
    	return false;
    }

    public boolean registerSyncTypeChange(FcaSyncTypeCallback callback) {
    	return false;
    }

    public boolean unregisterSyncTypeChange(FcaSyncTypeCallback callback) {
    	return false;
    }

    public boolean registerProfileChange(FcaProfileChangeCallback callback) {
    	return false;
    }

    public boolean unregisterProfileChange(FcaProfileChangeCallback callback) {
    	return false;
    }

    public boolean registerProfileListChange(FcaProfileChangeCallback callback) {
    	return false;
    }

    public boolean unregisterProfileListChange(FcaProfileChangeCallback callback) {
    	return false;
    }

    public boolean registerFailCallback(FcaFailCallback callback) {
    	return false;
    }

    public boolean unregisterFailCallback(FcaFailCallback callback) {
		return false;
    }
}
