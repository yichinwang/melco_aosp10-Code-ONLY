package com.mitsubishielectric.ahu.app.engmode.domain.model.siriusxm;

import android.content.Context;

import com.mitsubishielectric.ahu.app.engmode.domain.model.EngModeDetailModel;


public interface ISiriusxmServiceManager {

    void bindSiriusxmService(Context context);

    void sendIvsmResetRequest(EngModeDetailModel engModeDetailModel);

    void sendBaselineResetRequest(EngModeDetailModel engModeDetailModel);

    void setUartConnectionStatus(boolean isEnabled);

    void getUartConnectionStatusFromService();
}
