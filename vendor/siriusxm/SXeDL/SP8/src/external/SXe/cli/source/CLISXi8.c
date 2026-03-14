/************************************************************************
 *
 *            CLI SXI
 *            =======
 *
 *                                 Copyright 2013 Sirius XM Radio, Inc.
 *                                                 All Rights Reserved.
 *               Licensed Materials - Property of Sirius XM Radio, Inc.
 *
 *    Low-level debugging interface to SXi commands
 *
 ************************************************************************/
#include <sxm_build.h>

#if (SXM_USE_GEN8)


#if SXM_USE_SXI
#include <sxi8/sxm_sxi8_internal.h>
#include <sxm_sdk_cli.h>

/*************************************************************************/
/**************** RESPONSES FROM MODULE TO HOST DISPATCHES ***************/
/*************************************************************************/
static SXMModuleGenericResponse moduleGenericResponse;
static SXMModuleAudioSelectErrorResponse moduleAudioSelectErrorResponse;
static SXMModuleAudioVolumeErrorResponse moduleAudioVolumeErrorResponse;
static SXMModuleAudioMuteErrorResponse moduleAudioMuteErrorResponse;
static SXMModuleAudioToneErrorResponse moduleAudioToneErrorResponse;
static SXMModuleAudioEqualizerErrorResponse moduleAudioEqualizerErrorResponse;

#if 0
static SXMModuleConfigResponse moduleConfigResponse;
static SXMModulePowerDownResponse modulePowerDownResponse;
static SXMModulePackageResponse modulePackageResponse;
static SXMModulePackageErrorResponse modulePackageErrorResponse;
static SXMModuleIpDeviceAuthResponse moduleIpDeviceAuthResponse;
static SXMModuleIpDeviceAuthErrorResponse moduleIpDeviceAuthErrorResponse;
static SXMModuleAuthPelletResponse moduleAuthPelletResponse;
static SXMModuleAuthPelletErrorResponse moduleAuthPelletErrorResponse;
static SXMModuleCaContainerErrorResponse moduleCaContainerErrorResponse;
static SXMModuleStatusMonitorErrorResponse moduleStatusMonitorErrorResponse;
static SXMModulePlaybackControlErrorResponse modulePlaybackControlErrorResponse;
static SXMModuleAlertPacketErrrorResponse moduleAlertPacketErrrorResponse;
static SXMModuleFwuStartResponse moduleFwuStartResponse;
static SXMModuleFwuStartErrorResponse moduleFwuStartErrorResponse;
static SXMModuleFwuPacketResponse moduleFwuPacketResponse;
static SXMModuleFwuPacketErrorResponse moduleFwuPacketErrorResponse;
static SXMModuleDataServiceMonitorErrorResponse moduleDataServiceMonitorErrorResponse;
static SXMModuleAuthorizationDiagPelletResponse moduleAuthorizationDiagPelletResponse;
static SXMModuleAuthorizationDiagPelletErrorResponse moduleAuthorizationDiagPelletErrorResponse;
static SXMModuleSetProductionDataErrorResponse moduleSetProductionDataErrorResponse;
static SXMModuleSetServiceDataErrorResponse moduleSetServiceDataErrorResponse;
static SXMModuleGetServiceDataResponse moduleGetServiceDataResponse;
#endif

static Value *help_dispatch(CliParserDesc parserDesc, int si);

/* needed to get WBMD data to the CLI WBMD callback */
extern int gTunedSID;


static void Sxi8Callback(int type, int param) {
    cli_printf("  Sxi8Callback -   Type = %d, Param = %d", type, param);
}

static Value *power_down_dispatch(CliParserDesc parserDesc, int si) {
    int rc = SXM_E_OK;
    int cmd;

    ARG_INT(0, power_down, cmd);

    if ((rc = sxm_sxi8_power_down_dispatch((UINT8)cmd)) != SXM_E_OK){
        cli_sdk_error("power_down_dispatch", rc);
    }

    CLI_RET_INT(rc);        
}

static Value *package_dispatch(CliParserDesc parserDesc, int si) {
    int rc = SXM_E_OK;
    int cmd, index;

    ARG_INT(0, packaged, cmd);
    ARG_INT(1, packaged, index);


    if ((rc = sxm_sxi8_package_dispatch((UINT8)cmd, (UINT8)index)) != SXM_E_OK){
        cli_sdk_error("package_dispatch", rc);
    }

    CLI_RET_INT(rc);        
}

static Value *ip_device_authentication_dispatch(CliParserDesc parserDesc, int si) {
    int rc = SXM_E_OK;
    Array *challengeReq;

    ARG_ARRAY(0, ip_dev, challengeReq);

    if ((challengeReq->size != 1) || (challengeReq->count != SXI8_CHALLENGE_REQUEST_LEN)) {
        cli_parser_error("equal: invalid array");
        CLI_RET_ERROR(PARSE_E_ARG);
    }

    if ((rc = sxm_sxi8_ip_device_authentication_dispatch(challengeReq->array.b)) != SXM_E_OK) {
        cli_sdk_error("ip_device_authentication_dispatch", rc);
    }
    CLI_RET_INT(rc);        
}

static Value *authorization_pellet_dispatch(CliParserDesc parserDesc, int si) {
    int rc = SXM_E_OK;
    
    UNUSED_VAR(si);

    if ((rc = sxm_sxi8_authorization_pellet_dispatch()) != SXM_E_OK) {
        cli_sdk_error("authorization_pellet_dispatch", rc);
    }

    CLI_RET_INT(rc);         
}

static Value *ca_container_dispatch(CliParserDesc parserDesc, int si) {
    int rc = SXM_E_OK;
    int bCount;
    Array *data;
        
    ARG_INT(0, ca_container, bCount);
    ARG_ARRAY(1, ca_container, data);
   
    if ((data->size != 1) || (data->count > SXI8_CA_CONTAINER_DATA_LEN_MAX)) {
        cli_parser_error("equal: invalid array");
        CLI_RET_ERROR(PARSE_E_ARG);
    }

    if ((rc = sxm_sxi8_ca_container_dispatch((UINT16)bCount, data->array.b)) != SXM_E_OK) {
        cli_sdk_error("authorization_pellet_dispatch", rc);
    }

    CLI_RET_INT(rc);        
}

static Value *status_monitor_dispatch(CliParserDesc parserDesc, int si) {
    int rc = SXM_E_OK;
    int cmd, statusMsg;

    ARG_INT(0, status_monitor, cmd);
    ARG_INT(1, status_monitor, statusMsg);

    if ((rc = sxm_sxi8_status_monitor_dispatch((UINT8)cmd, (UINT8)statusMsg)) != SXM_E_OK) {
        cli_sdk_error("status_monitor_dispatch", rc);
    }

    CLI_RET_INT(rc);        
}

static Value *audio_select_dispatch(CliParserDesc parserDesc, int si) {
    int rc = SXM_E_OK;
    int cmd, sid, alrtId, sfEvId, tFreq, tOpt, mref, vAdj, extCmd;

    ARG_INT(0, audio_select, cmd);
    ARG_INT(1, audio_select, sid);
    ARG_INT(2, audio_select, extCmd);
    ARG_INT(3, audio_select, alrtId);
    ARG_INT(4, audio_select, sfEvId);
    ARG_INT(5, audio_select, tFreq);
    ARG_INT(6, audio_select, tOpt);
    ARG_INT(7, audio_select, mref);
    ARG_INT(8, audio_select, vAdj);

    rc = sxm_sxi8_audio_select_dispatch((UINT8)cmd,
        (UINT16)sid,(UINT8)extCmd,(UINT8)alrtId,(UINT16)sfEvId,(UINT8)tFreq,(UINT8)tOpt,(UINT16)mref,(INT8)vAdj);
   
    switch(rc) {
        case SXM_E_OK:
            cli_printf("audio_select_dispatch transaction good");
            if (sxm_sxi8_generic_response_extract(&moduleGenericResponse) == SXM_E_OK) {
                cli_printf("audio_select_dispatch response extract good");
            } else {
                cli_sdk_error("audio_select_dispatch unable to extract response", rc);
            }
            break;
        case SXM_E_ERROR:
            cli_printf("audio_select_dispatch transaction error response");
            if (sxm_sxi8_audio_select_error_response_extract(&moduleAudioSelectErrorResponse) == SXM_E_OK){
                cli_printf("audio_select_dispatch error response extract good");
            } else {
                cli_sdk_error("audio_select_dispatch unable to extract error response", rc);
            }
            break;
        case SXM_E_TIMEOUT:
            cli_sdk_error("audio_select_dispatch timeout", rc);
            break;
        default:
            cli_sdk_error("audio_select_dispatch failed to execute rc ", rc);
            break;
    }

    if (rc == SXM_E_OK) {
        gTunedSID = sid;
    }

    CLI_RET_INT(rc);        
}

static Value *playback_control_dispatch(CliParserDesc parserDesc, int si) {
    int rc = SXM_E_OK;
    int ctrl, tOffset;

    ARG_INT(0, playback_control, ctrl);
    ARG_INT(1, playback_control, tOffset);

    if ((rc = sxm_sxi8_playback_control_dispatch((UINT8)ctrl, (INT16)tOffset)) != SXM_E_OK) {
        cli_sdk_error("playback_control_dispatch", rc);
    }

    CLI_RET_INT(rc);        
}

static Value *smart_favorite_configure_dispatch(CliParserDesc parserDesc, int si) {
    int rc = SXM_E_OK;
    Array *sidList;

    ARG_ARRAY(0, smart_favorite, sidList);

    if ((sidList->size != 1) || (sidList->count != SXI8_SMART_FAV_SID_LIST_LEN)) {
        cli_parser_error("equal: invalid array");
        CLI_RET_ERROR(PARSE_E_ARG);
    }

    if ((rc = sxm_sxi8_smart_favorite_configure_dispatch(sidList->array.s, 0)) != SXM_E_OK) {
        cli_sdk_error("smart_favorite_configure_dispatch", rc);
    }
    CLI_RET_INT(rc);        
}

static Value *sportsflash_configure_dispatch(CliParserDesc parserDesc, int si) {    
    int rc = SXM_E_OK;
    Array *sidList;

    ARG_ARRAY(0, sportsflash_configure, sidList);

    if  ((sidList->size != 1) || (sidList->count != SXI8_SPORTS_FLASH_SID_LIST_LEN)) {
        cli_parser_error("equal: invalid array");
        CLI_RET_ERROR(PARSE_E_ARG);
    }

    if ((rc = sxm_sxi8_sportsflash_configure_dispatch(sidList->array.s)) != SXM_E_OK) {
        cli_sdk_error("sportsflash_configure_dispatch", rc);
    }
    CLI_RET_INT(rc);        
}


static Value *alert_packet_dispatch(CliParserDesc parserDesc, int si) {
    int rc = SXM_E_OK;
    int alrtId, status, pktId, bCount, adid;
    Array *audio;

    ARG_INT(0, alert_packet, alrtId);
    ARG_INT(1, alert_packet, status);
    ARG_INT(2, alert_packet, pktId);
    ARG_INT(3, alert_packet, bCount);
    ARG_ARRAY(4, alert_packet, audio);
    ARG_INT(5, alert_packet, adid);


    if  ((audio->size != 1) || (audio->count != SXI8_ALERT_PACKET_NUM_OF_BYTES_MAX)) {
        cli_parser_error("equal: invalid array");
        CLI_RET_ERROR(PARSE_E_ARG);
    }

    rc = sxm_sxi8_alert_packet_dispatch((UINT8)alrtId, 
        (UINT8)status,(UINT8)pktId, (UINT16)bCount, audio->array.b, (UINT32)adid);
    
    if ( rc != SXM_E_OK) {
        cli_sdk_error("alert_packet_dispatch", rc);
    }

    CLI_RET_INT(rc);        
} 

static Value *audio_volume_dispatch(CliParserDesc parserDesc, int si) {
    int rc = SXM_E_OK;
    int volAdj;

    ARG_INT(0, audio_volume, volAdj);

    rc = sxm_sxi8_audio_volume_dispatch((INT8)volAdj);

    switch(rc) {
        case SXM_E_OK:
            cli_printf("audio_volume_dispatch transaction good");
            if (sxm_sxi8_generic_response_extract(&moduleGenericResponse) == SXM_E_OK) {
                cli_printf("audio_volume_dispatch response extract good");
            } else {
                cli_sdk_error("audio_volume_dispatch unable to extract response", rc);
            }
            break;
        case SXM_E_ERROR:
            cli_printf("audio_volume_dispatch transaction error response");
            if (sxm_sxi8_audio_volume_error_response_extract(&moduleAudioVolumeErrorResponse) == SXM_E_OK){
                cli_printf("audio_volume_dispatch error response extract good");
            } else {
                cli_sdk_error("audio_volume_dispatch unable to extract error response", rc);
            }
            break;
        case SXM_E_TIMEOUT:
            cli_sdk_error("audio_volume_dispatch timeout", rc);
            break;
        default:
            cli_sdk_error("audio_volume_dispatch failed to execute rc ", rc);
            break;
    }

    CLI_RET_INT(rc);        
}

static Value *audio_mute_dispatch(CliParserDesc parserDesc, int si) {
    int rc = SXM_E_OK;
    int mute;

    ARG_INT(0, audio_mute, mute);

    rc = sxm_sxi8_audio_mute_dispatch((UINT8)mute);

    switch(rc) {
        case SXM_E_OK:
            cli_printf("audio_mute_dispatch transaction good");
            if (sxm_sxi8_generic_response_extract(&moduleGenericResponse) == SXM_E_OK) {
                cli_printf("audio_mute_dispatch response extract good");
            } else {
                cli_sdk_error("audio_mute_dispatch unable to extract response", rc);
            }
            break;
        case SXM_E_ERROR:
            cli_printf("audio_mute_dispatch transaction error response");
            if (sxm_sxi8_audio_mute_error_response_extract(&moduleAudioMuteErrorResponse) == SXM_E_OK){
                cli_printf("audio_mute_dispatch error response extract good");
            } else {
                cli_sdk_error("audio_mute_dispatch unable to extract error response", rc);
            }
            break;
        case SXM_E_TIMEOUT:
            cli_sdk_error("audio_mute_dispatch timeout", rc);
            break;
        default:
            cli_sdk_error("audio_mute_dispatch failed to execute rc ", rc);
            break;
    }

    CLI_RET_INT(rc);        
}

static Value *audio_tone_dispatch(CliParserDesc parserDesc, int si) {
    int rc = SXM_E_OK;
    int bassAdj, trebleAdj;

    ARG_INT(0, audio_tone, bassAdj);
    ARG_INT(1, audio_tone, trebleAdj);

    rc = sxm_sxi8_audio_tone_dispatch((INT8)bassAdj, (INT8)trebleAdj);

    switch(rc) {
        case SXM_E_OK:
            cli_printf("audio_tone_dispatch transaction good");
            if (sxm_sxi8_generic_response_extract(&moduleGenericResponse) == SXM_E_OK) {
                cli_printf("audio_tone_dispatch response extract good");
            } else {
                cli_sdk_error("audio_tone_dispatch unable to extract response", rc);
            }
            break;
        case SXM_E_ERROR:
            cli_printf("audio_tone_dispatch transaction error response");
            if (sxm_sxi8_audio_tone_error_response_extract(&moduleAudioToneErrorResponse) == SXM_E_OK){
                cli_printf("audio_tone_dispatch error response extract good");
            } else {
                cli_sdk_error("audio_tone_dispatch unable to extract error response", rc);
            }
            break;
        case SXM_E_TIMEOUT:
            cli_sdk_error("audio_tone_dispatch timeout", rc);
            break;
        default:
            cli_sdk_error("audio_tone_dispatch failed to execute rc ", rc);
            break;
    }

    CLI_RET_INT(rc);                                                              
}

static Value *equalizer_dispatch(CliParserDesc parserDesc, int si) {
    int rc = SXM_E_OK;
    Array *bandAdj;

    ARG_ARRAY(0, equalizer, bandAdj);

    if  ((bandAdj->size != 1) || (bandAdj->count != SXI8_BAND_ADJUST_LEN)) {
        cli_parser_error("equal: invalid array");
        CLI_RET_ERROR(PARSE_E_ARG);
    }

    rc = sxm_sxi8_equalizer_dispatch((INT8 *)bandAdj->array.b);

    switch(rc) {
        case SXM_E_OK:
            cli_printf("equalizer_dispatch transaction good");
            if (sxm_sxi8_generic_response_extract(&moduleGenericResponse) == SXM_E_OK) {
                cli_printf("equalizer_dispatch response extract good");
            } else {
                cli_sdk_error("equalizer_dispatch unable to extract response", rc);
            }
            break;
        case SXM_E_ERROR:
            cli_printf("equalizer_dispatch transaction error response");
            if (sxm_sxi8_audio_equalizer_error_response_extract(&moduleAudioEqualizerErrorResponse) == SXM_E_OK){
                cli_printf("equalizer_dispatch error response extract good");
            } else {
                cli_sdk_error("equalizer_dispatch unable to extract error response", rc);
            }
            break;
        case SXM_E_TIMEOUT:
            cli_sdk_error("equalizer_dispatch timeout", rc);
            break;
        default:
            cli_sdk_error("equalizer_dispatch failed to execute rc ", rc);
            break;
    }

    CLI_RET_INT(rc);        
}


static Value *fwu_start_dispatch(CliParserDesc parserDesc, int si) {
    int rc = SXM_E_OK;
    int nBytes, control;

    ARG_INT(0, fwu_start, nBytes);
    ARG_INT(1, fwu_start, control);
    if ((rc = sxm_sxi8_fwu_start_dispatch((UINT32)nBytes, (UINT8)control)) != SXM_E_OK){
        cli_sdk_error("fwu_start_dispatch", rc);
    }

    CLI_RET_INT(rc);        
}

static Value *fwu_packet_dispatch(CliParserDesc parserDesc, int si) {
    int rc = SXM_E_OK;
    int packetId;
    Array *packetData;

    ARG_INT(0, fwu_packet, packetId);
    ARG_ARRAY(1, fwu_packet, packetData);

    if  ((packetData->size != 1) || (packetData->count != SXI8_FWU_PACKET_DATA_LEN)) {
        cli_parser_error("equal: invalid array");
        CLI_RET_ERROR(PARSE_E_ARG);
    }

    if ((rc = sxm_sxi8_fwu_packet_dispatch((UINT32)packetId, packetData->array.b)) != SXM_E_OK) {
        cli_sdk_error("fwu_packet_dispatch", rc);
    }
    CLI_RET_INT(rc);        
}

static Value *data_service_monitor_dispatch(CliParserDesc parserDesc, int si) {
    int rc = SXM_E_OK;
    int dsi, filterCtrl;
    Array *dmi;

    ARG_INT(0, service_monitor, dsi);
    ARG_INT(1, service_monitor, filterCtrl);
    ARG_ARRAY(2, service_monitor, dmi);

    if ((dmi->size != 1) || (dmi->count != SXI8_NUM_OF_DMI_LEN)) {
        cli_parser_error("equal: invalid array");
        CLI_RET_ERROR(PARSE_E_ARG);
    }

    if ((rc = sxm_sxi8_data_service_monitor_dispatch((UINT16)dsi, (UINT8)filterCtrl, dmi->array.s)) != SXM_E_OK) {
        cli_sdk_error("data_service_monitor_dispatch", rc);
    }

    CLI_RET_INT(rc);        
}

static Value *printf_dispatch(CliParserDesc parserDesc, int si) {
    int rc = SXM_E_OK;
    char *debugText;

    ARG_QSTRING(0, printf, debugText);

    if ((rc = sxm_sxi8_printf_dispatch((UINT8 *)debugText)) != SXM_E_OK) {
        cli_sdk_error("printf_dispatch", rc);
    }
    CLI_RET_INT(rc);        
}

static Value *authorization_diag_pellet_dispatch(CliParserDesc parserDesc, int si) {
    int rc = SXM_E_OK;
    Array *authString;

    ARG_ARRAY(0, authorization_diag, authString);

    if  ((authString->size != 1) || (authString->count != SXI8_AUTH_STRING_LEN)) {
        cli_parser_error("equal: invalid array");
        CLI_RET_ERROR(PARSE_E_ARG);
    }

    if ((rc = sxm_sxi8_authorization_diag_pellet_dispatch((UINT8 *)authString->array.b)) != SXM_E_OK) {
        cli_sdk_error("authorization_diag_pellet_dispatch", rc);
    }
    CLI_RET_INT(rc);        
}


static Value *set_production_data_dispatch(CliParserDesc parserDesc, int si) {
    int rc = SXM_E_OK;
    Array *ivsmid, *productionData;

    ARG_ARRAY(0, ivsmid_data, ivsmid);
    ARG_ARRAY(1, production_data, productionData);

    if  ((ivsmid->size != 1) || (ivsmid->count != SXI8_IVSMID_PRODUCTION_LEN)) {
        cli_parser_error("equal: invalid array");
        CLI_RET_ERROR(PARSE_E_ARG);
    }
    if  ((productionData->size != 1) || (productionData->count != SXI8_PRODUCTION_DATA_LEN)) {
        cli_parser_error("equal: invalid array");
        CLI_RET_ERROR(PARSE_E_ARG);
    }

    if ((rc = sxm_sxi8_set_production_data_dispatch((UINT8 *)ivsmid->array.b, (UINT8 *)productionData->array.b)) != SXM_E_OK) {
        cli_sdk_error("set_production_data_dispatch", rc);
    }

    CLI_RET_INT(rc);        
}

static Value *set_service_data_dispatch(CliParserDesc parserDesc, int si) {
    int rc = SXM_E_OK;
    Array *ivsmid, *serviceData;

    ARG_ARRAY(0, ivsmid_data, ivsmid);
    ARG_ARRAY(1, service_data, serviceData);

    if  ((ivsmid->size != 1) || (ivsmid->count != SXI8_IVSMID_SERVICE_LEN)) {
        cli_parser_error("equal: invalid array");
        CLI_RET_ERROR(PARSE_E_ARG);
    }
    if  ((serviceData->size != 1) || (serviceData->count != SXI8_SERVICE_DATA_LEN)) {
        cli_parser_error("equal: invalid array");
        CLI_RET_ERROR(PARSE_E_ARG);
    }

    if ((rc = sxm_sxi8_set_service_data_dispatch((UINT8 *)ivsmid->array.b, (UINT8 *)serviceData->array.b)) != SXM_E_OK) {
        cli_sdk_error("set_service_data_dispatch", rc);
    }

    CLI_RET_INT(rc);        
}

static Value *get_service_data_dispatch(CliParserDesc parserDesc, int si) {
    int rc = SXM_E_OK;

    UNUSED_VAR(si);

    if ((rc = sxm_sxi8_get_service_data_dispatch()) != SXM_E_OK) {
        cli_sdk_error("get_service_data_dispatch", rc);
    }

    CLI_RET_INT(rc);        
}


static Value *sxi8_start_command(CliParserDesc parserDesc, int si) {
    int rc, sid;
    SXi8StartParam startParam;

    memset(&startParam, 0, sizeof(startParam));

    ARG_INT(0, start_command, sid);
	startParam.sid = (UINT16) sid; 

    /* if SDK not yet started, start it */
    if (!sdk_started()) {
        rc = sxm_sdk_start(port_path, cli_makepath, cli_sxe_log, NULL);
    }

    /* start sxi8 */
    rc = sxm_sxi8_start(&Sxi8Callback, &startParam, 0);

    if (rc != SXM_E_OK) {
        cli_sdk_error("sxm_sxi8_start", rc);
    }

    CLI_RET_INT(rc);
}

/*********************************************************************************************************************************/
/* Please note that CLI for SXi8 does not implement a complete set of SXi8 dispatches. Dispatches implemented were the only ones */
/* Needed for internal SXi8 testing. If additioal dispatches are need for internal testing feel free to add. (el)                */
/*********************************************************************************************************************************/

static Prefix dispatchs[] = {
    {"pdown", power_down_dispatch, "cmd [0-normal shutdown, 1- factory default]"},
    {"package", package_dispatch, "cmd [0- pellet, 1- select], index [0-127]"},
    {"ipauth", ip_device_authentication_dispatch, "type $vec [challenge request]"},
    {"authpell", authorization_pellet_dispatch, "no parameters"},
    {"cacont", ca_container_dispatch, "numBytes [1-8183], $vec"},
    {"statmon", status_monitor_dispatch, "cmd [0-1], statusMessage [0-16]"},
    {"audsel", audio_select_dispatch, "cmd, sid, tmCh, alrtId, sfEvId, tFreq, tOpt, mref, vAdj;"},
    {"pbctrl", playback_control_dispatch, "ctrl [0-6], timeOffset"},
    {"sfavconfig", smart_favorite_configure_dispatch, "$vec [list of sids (0-48) 0 clears smart fav]"},
    {"sflashconfig", sportsflash_configure_dispatch, "$vec [list of sids (0-48)"},
    {"alert", alert_packet_dispatch, "alertId [3-7], status, pktId, numOfBytes, $vec data"},
    {"volume", audio_volume_dispatch, "volAdj [(-96)-24]"},
    {"mute", audio_mute_dispatch, "mute [0-unmute, 1-mute audio, 2-mute audio and I2S]"},
    {"tone", audio_tone_dispatch, "bassAdj[(-12) - 12], trebleAdj[(-12) - 12]"},
    {"eq", equalizer_dispatch, "[band adjust array of 10 with range for each (-12) - 12]"},
    {"fwustart", fwu_start_dispatch, "numBinaryBytes [total byte count of fwu image]"},
    {"fwupacket", fwu_packet_dispatch, "packet id, data [max packet size 1024 bytes]"},
    {"dsmon", data_service_monitor_dispatch, "dsi, filterCtrl, DMI [0-96]"},
    {"printf", printf_dispatch, "debugText [48 byte array]"},
    {"authdiag", authorization_diag_pellet_dispatch, "authString [8 byte array of chars]"},
    {"setpdata", set_production_data_dispatch, "ivsmid [5 byte array of chars], productionData[8 byte array of chars] "},
    {"setsdata", set_service_data_dispatch, "ivsmid [5 byte array of chars], serviceData[256 byte array of chars] "},
    {"getsdata", get_service_data_dispatch, ""},
    {"start", sxi8_start_command, "SXI8 Layer Start: [sid]" },
    {"help", help_dispatch, "print this text"},
    {NULL, NULL, NULL}
};

static Value *help_dispatch(CliParserDesc parserDesc, int si) {

    UNUSED_VAR(parserDesc);
    UNUSED_VAR(si);

    cli_print_help(dispatchs);
    return NULL;
}


Value *cli_sxi8_dispatch(CliParserDesc parserDesc, int si) {
    return cli_parser_dispatch(parserDesc, "sxi8", si, dispatchs);
}

#endif
#endif