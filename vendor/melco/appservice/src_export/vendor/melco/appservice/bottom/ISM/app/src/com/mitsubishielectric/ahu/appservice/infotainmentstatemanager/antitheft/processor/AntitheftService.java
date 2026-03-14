/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.antitheft.processor;

import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ATSERV_CANNOT_START_SERV;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ATSERV_SERV_STARTED;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ATSERV_SERV_STARTING;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ATSERV_SERV_START_FAILED;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISM_FUNCTION_ID;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.logException;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.util.Objects;

/** This class sends intent to AntiTheftService. */
public final class AntitheftService implements IAntitheftHMI {
    private final Context mContext;
    private final String mAntitheftServicePackage = "com.mitsubishielectric.ahu.app.antitheft";
    private final String mAntitheftServiceClass = mAntitheftServicePackage + ".AntiTheftService";

    public AntitheftService(Context inContext) {
        mContext = Objects.requireNonNull(inContext, "ISM: AntitheftService: Context is null");
    }

    @Override
    public void showAntitheftHMI() {
        ComponentName startedServiceName = null;
        ComponentName componentName =
                new ComponentName(mAntitheftServicePackage, mAntitheftServiceClass);
        Intent antitheftServiceIntent = new Intent();
        antitheftServiceIntent.setComponent(componentName);
        MLog.i(ISM_FUNCTION_ID, ATSERV_SERV_STARTING);
        try {
            startedServiceName = mContext.startService(antitheftServiceIntent);
            MLog.i(ISM_FUNCTION_ID, ATSERV_SERV_STARTED);
        } catch (Exception e) {
            logException(ATSERV_SERV_START_FAILED, e);
        }
        if (startedServiceName == null) {
            MLog.w(ISM_FUNCTION_ID, ATSERV_CANNOT_START_SERV);
        }
    }
}
