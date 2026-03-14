/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.fca.uconnectservice.connections.fcacarservice;

import static com.fca.uconnectservice.log.Const.DELIMITER_TWO_COLONS;

import android.annotation.NonNull;
import android.annotation.Nullable;
import android.content.Context;
import android.os.RemoteException;

import com.fca.uconnectservice.AppManagerConstants;
import com.fca.uconnectservice.AppManagerService;
import com.fca.uconnectservice.log.AppManagerServiceLog;
import com.fca.uconnectservice.saver.ConfigurationSaver;
import com.fca.uconnectservice.saver.FirstBootSaver;
import com.mitsubishielectric.ahu.appservice.liddataproviderinterface.CanConfig;
import com.mitsubishielectric.ahu.appservice.liddataproviderinterface.ILidDataProvider;
import com.mitsubishielectric.ahu.appservice.liddataproviderinterface.LidValue;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.ProxiConstants.ECanArchi;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.ListIterator;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * This class is API to FcaCarService in AppManager project
 */
public final class FcaCarServiceManager {

    private static ILidDataProvider sFcaCarService;

    void setFcaCarService(ILidDataProvider service) {
        sFcaCarService = service;
    }

    public boolean isConnected(){
        return sFcaCarService != null;
    }

    /**
     * Method returns lid, classified by name
     * in LidValue format
     * @param lidName
     * @return LidValue or null if some error occured
     */
    @Nullable
    public LidValue getLid(final String lidName) {
        LidValue lidValue = null;
        if(isConnected()) {
            try {
                lidValue = sFcaCarService.getLidValue(lidName);
                if (lidValue.isError()) {
                    MLog.w(AppManagerServiceLog.FUNC_ID,
                            AppManagerServiceLog.LOG_ID_FCS_GET_LID_ERROR,
                            lidValue.getName() +
                            DELIMITER_TWO_COLONS +
                            lidValue.getError().toString());
                    lidValue = null;
                } else {
                    saveLids(Arrays.asList(lidValue));
                }
            } catch (RemoteException e) {
                MLog.w(AppManagerServiceLog.FUNC_ID,
                        AppManagerServiceLog.LOG_ID_FCS_GET_LID_REMOTE_EXCEPTION,
                        lidName + DELIMITER_TWO_COLONS + Objects.toString(e.getMessage()));
            }
        } else {
            MLog.w(AppManagerServiceLog.FUNC_ID,
                    AppManagerServiceLog.LOG_ID_FCS_GET_LID_NOT_CONNECTED);
        }
        return lidValue;
    }

    /**
     * Returns a list of LidValues obtained from FcaCarService(CAN).
     * @param lidNames An array of names to obtain LidValues for.
     * @return A list of LidValues. Can be empty in some error occured.
     */
    @NonNull
    public List<LidValue> getLidAsList(final String[] lidNames) {
        ArrayList<LidValue> result = new ArrayList<>();
        if (isConnected()) {
            try {
                List<LidValue> obtained = sFcaCarService.getLidValueList(Arrays.asList(lidNames));
                List<LidValue> obtainedWithError = obtained.stream()
                        .filter(LidValue::isError)
                        .collect(Collectors.toList());
                if (obtainedWithError.size() != 0) {
                    for (LidValue lid : obtainedWithError) {
                        MLog.w(AppManagerServiceLog.FUNC_ID,
                                AppManagerServiceLog.LOG_ID_FCS_GET_LID_LIST_ERROR,
                                lid.getName() + DELIMITER_TWO_COLONS + lid.getError().toString());
                    }
                } else {
                    result.addAll(obtained);
                    saveLids(result);
                }
            } catch (RemoteException e) {
                MLog.w(AppManagerServiceLog.FUNC_ID,
                        AppManagerServiceLog.LOG_ID_FCS_GET_LID_LIST_REMOTE_EXCEPTION,
                        Objects.toString(e.getMessage()));
                for (String name : lidNames) {
                    MLog.w(AppManagerServiceLog.FUNC_ID,
                            AppManagerServiceLog.LOG_ID_FCS_GET_LID_LIST_REMOTE_EXCEPTION_LID,
                            name);
                }
            }
        } else {
            MLog.w(AppManagerServiceLog.FUNC_ID,
                    AppManagerServiceLog.LOG_ID_FCS_GET_LID_LIST_NOT_CONNECTED);
        }
        return result;
    }

    private void saveLids(List<LidValue> lids) {
        Context context = AppManagerService.getContext();
        if (new FirstBootSaver(context).isFirstBoot()) {
            new ConfigurationSaver(context).saveLidValues(lids);
        }
    }

    @Nullable
    private CanConfig getCanConfig() {
        CanConfig res = null;
        try {
            if (isConnected()) {
                res = sFcaCarService.getCanConfig();
            }
        } catch (RemoteException e) {
            MLog.w(AppManagerServiceLog.FUNC_ID,
                    AppManagerServiceLog.LOG_ID_FCS_GET_CAN_CONFIG_REMOTE_EXCEPTION,
                    Objects.toString(e.getMessage()));
        }

        return res;
    }

    @Nullable
    public ECanArchi getCanArchi() {
        final CanConfig canConfig = getCanConfig();

        return canConfig == null ? null : canConfig.getCanArchiValue();
    }
}
