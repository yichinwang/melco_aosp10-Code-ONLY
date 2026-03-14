/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.fca.uconnectservice.connections.personalaccount;

import android.net.Uri;

import com.fca.uconnectservice.applicationmanager.ApplicationManager;
import com.fca.uconnectservice.log.AppManagerServiceLog;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.FCAProfile;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.IPersonalAccountCloudListener;

import java.util.ArrayList;
import java.util.List;

/**
 * The implementation of the IPersonalAccountListener callback
 */
public final class PersonalAccountCallback {

    private static List<String> sValetModeIdentificators = new ArrayList<>();

    private static final String VALUE_PROFILE_ID_VALET_MODE = "FCAValetModeProfile";
    private static final String VALET_MODE_ID = "6";

    static {
        sValetModeIdentificators.add(VALUE_PROFILE_ID_VALET_MODE);
        sValetModeIdentificators.add(VALET_MODE_ID);
    }

    public static IPersonalAccountCloudListener getCallback() {
        return sPersonalAccountCallback;
    }

    public static void determineCurrentValetMode(String accountId) {
        if (sValetModeIdentificators.contains(accountId)) {
            MLog.i(AppManagerServiceLog.FUNC_ID,
                        AppManagerServiceLog.LOG_ID_PAS_VALETMODE_ON);
            valetModeOn();
        } else {
            MLog.i(AppManagerServiceLog.FUNC_ID,
                        AppManagerServiceLog.LOG_ID_PAS_VALETMODE_OFF);
            valetModeOff();
        }
    }

    private static final IPersonalAccountCloudListener sPersonalAccountCallback =
            new IPersonalAccountCloudListener.Stub() {
        @Override
        public void notifySettingsChange() {}

        @Override
        public void notifyErrorStatus(int errorType) {}

        @Override
        public void notifyProfileChange(String accountId, String username, Uri avatarUri) {
            determineCurrentValetMode(accountId);
        }

        @Override
        public void notifyProfileList(List<FCAProfile> fcaProfileList) {}

        @Override
        public void onUploadSyncTypeChange(int newSyncType) {}

        @Override
        public void onDownloadSyncTypeChange(int newSyncType) {}

        @Override
        public void notifyProfilePropertyChangeNotificationCount(int count) {}

        @Override
        public void notifyProfilePropertyChangeToCloud(int moduleId, int status) {}
    };

    private static void valetModeOn() {
        ApplicationManager.getInstance().setValetMode(true);
    }

    private static void valetModeOff() {
        ApplicationManager.getInstance().setValetMode(false);
    }

}
