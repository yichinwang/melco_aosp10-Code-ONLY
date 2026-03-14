/*
 * @file      AppSettings.java
 * @brief     This is singleton class for emma initialization application settings..
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Sreekanth
 */

package com.mitsubishielectric.ahu.appservice.siriusxmservice.data.fwinterface;

import static com.mitsubishielectric.ahu.appservice.siriusxmservice.data.fwinterface.FwInitialization.valueToConfigs;
import static com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SxmConstants.APP_REGION;
import static com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SxmConstants.DEVICE_ID;
import static com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SxmConstants.EFFECTIVE_CLIENT_DEVICE_ID;
import static com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SxmConstants.ON_DEMAND_CONTINUOUS_PLAY;
import static com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SxmConstants.SAT_SERVICE_LOG_CONFIG_STRING;
import static com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SxmConstants.SHOULD_LOGIN_USING_DEVICE_ID;
import static com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SxmConstants.SXE_DL_SERVER;
import static com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SxmConstants.USE_ANTENNA_STATUS_PAL;

import android.content.Context;

import com.siriusxm.emma.generated.IClientInformation;
import com.siriusxm.emma.platform.clientinfo.ClientInfoImpl;


/**
 * @brief his class is used to categorize the apis used for Alerts.
 */
enum AppSettings {

    /**
     * Singleton instanse variable for class.
     */
    INSTANCE;

    /**
     * @brief  This method is used to create the client info for Emma initialization.
     * @param  context : Context of the application.
     * @param  oemId : OEMID received from personal account.
     * @return ClientInfoImpl : Client info object for Emma initialization.
     */
    public ClientInfoImpl buildClientInfo(Context context, String oemId) {
        IClientInformation.ClientCapabilities[] clientCapabilities = {
            IClientInformation.ClientCapabilities.ProfilesV2};
        ClientInfoImpl.Builder builder = new ClientInfoImpl.Builder(context);
        builder = builder
                .deviceId(DEVICE_ID) // ""
                .appRegion(APP_REGION) // "US"
                .clientDeviceId(EFFECTIVE_CLIENT_DEVICE_ID) // ""
                .sxeDlServer(SXE_DL_SERVER) // "@svccsxe"
                .satServiceLogConfig(valueToConfigs(SAT_SERVICE_LOG_CONFIG_STRING)) // ""
                .loginUsingDeviceId(SHOULD_LOGIN_USING_DEVICE_ID) // true
                .onDemandContinuousPlay(ON_DEMAND_CONTINUOUS_PLAY) // true
                .useAntennaStatusPal(USE_ANTENNA_STATUS_PAL) // false
                .smartFavoritesSource(IClientInformation.SmartFavoritesSource.Presets)
                .transmissionType(IClientInformation.TransmissionType.SAT)
                .clientCapabilities(clientCapabilities)
                .oemiId(oemId)
                .vehicleProfileType(IClientInformation.VehicleProfileType.Local);
        return builder.build();
    }
}
