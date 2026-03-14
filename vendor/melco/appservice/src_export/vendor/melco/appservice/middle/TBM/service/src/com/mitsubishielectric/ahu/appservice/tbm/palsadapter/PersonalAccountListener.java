/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.palsadapter;

import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.PALS_LISTENER_CLEAR_DATA_EVENT_RECEIVED;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBM_FUNCTION_ID;

import com.mitsubishielectric.ahu.appservice.tbm.wifipassword.IWiFiPasswordHandler;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.lib.personalaccountservicecallback.IPersonalAccountListener;
import com.mitsubishielectric.ahu.lib.personalaccountservicecallback.PersonalAccountListenerConstants;

public final class PersonalAccountListener extends IPersonalAccountListener.Stub {

    private static final int CLEAR_PERSONAL_DATA =
            PersonalAccountListenerConstants.OperationStatus.ACCOUNT_CHANGED_VIA_DELETE_ALL;
    private final IWiFiPasswordHandler mWiFiPasswordHandler;

    public PersonalAccountListener(IWiFiPasswordHandler wiFiPasswordHandler) {
        mWiFiPasswordHandler = wiFiPasswordHandler;
    }

    @Override
    public void notifyPersonalAccountChange(int updateStatus) {
        if (updateStatus == CLEAR_PERSONAL_DATA) {
            MLog.i(TBM_FUNCTION_ID, PALS_LISTENER_CLEAR_DATA_EVENT_RECEIVED);
            mWiFiPasswordHandler.resetPassword();
        }
    }
}
