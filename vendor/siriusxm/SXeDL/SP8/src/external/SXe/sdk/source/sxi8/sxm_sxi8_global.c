/******************************************************************************/
/*                Copyright (c) Sirius XM Satellite Radio, Inc.               */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Satellite Radio, Inc.      */
/******************************************************************************/
/*******************************************************************************
*
*   $Workfile:      sxm_sxi8_global.c $
*   $Author(s):     Leslie French (refactoring by Victor Abreu, rewrite for gen8 Eugene Lopatukhin)$
*   $Creation Date: 01/22/2014 $
*
*   DESCRIPTION
*
*
*
*
********************************************************************************/

#define DEBUG_VAR sxm_sxi8_debug_level


/*==========================> INCLUDES <=======================================*/

#include "sxm_build.h"

#if (SXM_USE_GEN8)

#define DEBUG_TAG "sxi"

#include <sxm_sdk.h>
#include <util/sxm_common_internal.h>
#include "sxm_gmd.h"

#if SXM_USE_SUBNOTIFICATION
#include "sxm_sn_defs.h"
#endif

#ifndef WIN32
#include <unistd.h>
#endif

#include <util/sxm_noname_internal.h>
#include "sxm_sxi8_internal.h"
#include "sxm_sxi8.h"

/*==========================> DEFINITION <====================================*/

/*************************/
/* DMI LIST              */
/*************************/
static SXMDMIList *dmis[SXI_SP_MAX_DSI_CNT];

/*****************************/
/* NORMAL REPORT OBJECTS     */
/*****************************/
static uint dvalid = 0;
static SXMDisplay display;                      //  BIT(1)
static SXMEvent event;                          //  BIT(2)
static SXM8Package package;                     //  BIT(6)
static SXMRadio radio;                          //  BIT(7)
static SXMSignal sxm_signal;                    //  BIT(9)
static SXMTime sxmtime;                         //  BIT(11)         
static SXMModTempStatus mod_temp_status;        //  BIT(12)
static SXMAuthStatus auth_status;               //  BIT(17) 
static SXMAuthDetailedStatus auth_status_dtl;   //  BIT(18) 
static SXMModCapFwOpStatus cap_fwop_status;     //  BIT(19)

/*************************/
/* SXI GLOBAL STATUS     */
/*************************/
/* used to report the state of the SXI thread to
the higher layer. Is it running or stopped ?  */
static SXMStatus status = { SXM_SERVICE_STOPPED, SXM_SUBS_UNKNOWN };

/*==========================> STATIC PARAMETERS <==============================*/

/* flags which track valid responses to host dispatches */
ModuleDataValidFlags modResponseFlags;
ModuleDataValidFlags modDispatchFlags;

/*************************************************************************/
/**************** RESPONSES FROM MODULE TO HOST DISPATCHES ***************/
/*************************************************************************/
SXMModuleConfigResponse moduleConfigResponse;
SXMModuleGenericResponse moduleGenericResponse;
SXMModulePowerDownResponse modulePowerDownResponse;
SXMModulePackageResponse modulePackageResponse;
SXMModulePackageErrorResponse modulePackageErrorResponse;
SXMModuleIpDeviceAuthResponse moduleIpDeviceAuthResponse;
SXMModuleIpDeviceAuthErrorResponse moduleIpDeviceAuthErrorResponse;
SXMModuleAuthPelletResponse moduleAuthPelletResponse;
SXMModuleAuthPelletErrorResponse moduleAuthPelletErrorResponse;
SXMModuleCaContainerErrorResponse moduleCaContainerErrorResponse;
SXMModuleStatusMonitorErrorResponse moduleStatusMonitorErrorResponse;
SXMModuleAudioSelectErrorResponse moduleAudioSelectErrorResponse;
SXMModulePlaybackControlErrorResponse modulePlaybackControlErrorResponse;
SXMModuleAlertPacketErrrorResponse moduleAlertPacketErrrorResponse;
SXMModuleAudioVolumeErrorResponse moduleAudioVolumeErrorResponse;
SXMModuleAudioMuteErrorResponse moduleAudioMuteErrorResponse;
SXMModuleAudioToneErrorResponse moduleAudioToneErrorResponse;
SXMModuleAudioEqualizerErrorResponse moduleAudioEqualizerErrorResponse;
SXMModuleFwuStartResponse moduleFwuStartResponse;
SXMModuleFwuStartErrorResponse moduleFwuStartErrorResponse;
SXMModuleFwuPacketResponse moduleFwuPacketResponse;
SXMModuleFwuPacketErrorResponse moduleFwuPacketErrorResponse;
SXMModuleDataServiceMonitorErrorResponse moduleDataServiceMonitorErrorResponse;
SXMModuleAuthorizationDiagPelletResponse moduleAuthorizationDiagPelletResponse;
SXMModuleAuthorizationDiagPelletErrorResponse moduleAuthorizationDiagPelletErrorResponse;
SXMModuleCaDiagnosticModeErrorResponse moduleCaDiagnosticModeErrorResponse;
SXMModuleSportsFlashConfigureErrorResponse moduleSportsFlashConfigureErrorResponse;
SXMModuleSmartFavConfigureErrorResponse moduleSmartFavConfigureErrorResponse;
SXMModuleSetProductionDataErrorResponse moduleSetProductionDataErrorResponse;
SXMModuleSetServiceDataErrorResponse moduleSetServiceDataErrorResponse;
SXMModuleGetServiceDataResponse moduleGetServiceDataResponse;
SXMModuleWriteMemoryErrorResponse moduleWriteMemoryErrorResponse;
SXMModuleWriteSerialFlashErrorResponse moduleWriteSerialFlashErrorResponse;
SXMModuleReadMemoryResponse moduleReadMemoryResponse;
SXMModuleReadSerialFlashResponse moduleReadSerialFlashResponse;
SXMModuleWriteTunerDataErrorResponse moduleWriteTunerDataErrorResponse;
SXMModuleReadAdiTunerDataResponse moduleReadAdiTunerDataResponse;
SXMModuleReadNxpTunerDataResponse moduleReadNxpTunerDataResponse;
SXMModuleReadBroadcomTunerDataResponse  moduleReadBroadcomTunerDataResponse;
SXMModuleTunerCommandResponse moduleTunerCommandResponse;
SXMModuleTunnelResponse moduleTunnelResponse;
SXMModuleAdiTunerCalibrationResponse moduleAdiTunerCalibrationResponse;
SXMModuleNxpTunerCalibrationResponse moduleNxpTunerCalibrationResponse;
SXMModuleBroadcomTunerCalibrationResponse moduleBroadcomTunerCalibrationResponse;
SXMModuleGpioControlResponse moduleGpioControlResponse;
SXMModuleSetOperatingModeResponse moduleSetOperatingModeResponse;
SXMModuleUart1ControlResponse moduleUart1ControlResponse;
SXMModuleDdr3TestControlResponse moduleDdr3TestControlResponse;
SXMModuleShadowRamResponse moduleShadowRamResponse;
SXMModuleShadowRamErrorResponse moduleShadowRamErrorResponse;
SXMModuleMaintenanceStatusResponse moduleMaintenanceStatusResponse;
SXMModuleDebugCommandResponse moduleDebugCommandResponse;
SXMModuleAdControlErrorResponse moduleAdControlErrorResponse;

/*************************************************************************/
/************************** MODULE DISPATCHES ****************************/
/*************************************************************************/
SXMModuleBicDataPacketDispatch moduleBicDataPacketDispatch[SXM_ARCH_NUM_LAYER];
SXMModuleSpiStatusDispatch moduleSpiStatusDispatch;
SXMModuleTunnelDispatch moduleTunnelDispatch;
SXMModuleTimeDispatch moduleTimeDispatch;
SXMModuleSystemStatusDispatch moduleSystemStatusDispatch;
SXMModuleSubscriptionStatusDispatch moduleSubscriptionStatusDispatch;
SXMModuleEventReportDispatch moduleEventReportDispatch;
SXMModuleMessagingStatusDispatch moduleMessagingStatusDispatch;
SXMModuleAntennaAimingDispatch moduleAntennaAimingDispatch;
SXMModuleSignalStatusSummaryDispatch moduleSignalStatusSummaryDispatch;
SXMModuleHighBandSignalQualityDispatch moduleHighBandSignalQualityDispatch;
SXMModuleLowBandSignalQualityDispatch moduleLowBandSignalQualityDispatch;
SXMModuleAudioDecoderStatusDispatch moduleAudioDecoderStatusDispatch;
SXMModuleAudioDecoderDetailedStatusDispatch moduleAudioDecoderDetailedStatusDispatch;
SXMModuleDmaStatusDispatch moduleDmaStatusDispatch;
SXMModuleServiceLayerStatusDispatch moduleServiceLayerStatusDispatch;
SXMModuleHighBandFFTDispatch moduleHighBandFFTDispatch;
SXMModuleHighBandOverlayPipeStatusDispatch moduleHighBandOverlayPipeStatusDispatch;
SXMModuleLowBandOverlayPipeStatusDispatch moduleLowBandOverlayPipeStatusDispatch;
SXMModuleMasterFramecountDispatch moduleMasterFramecountDispatch;
SXMModuleAuthorizationStatusDispatch moduleAuthorizationStatusDispatch;
SXMModuleAuthorizationDetailedStatusDispatch moduleAuthorizationDetailedStatusDispatch;
SXMModuleCAErrorIndicationDispatch moduleCAErrorIndicationDispatch;
SXMModuleCADebugIndicationDispatch moduleCADebugIndicationDispatch;
SXMModuleCADiagnosticIndicationDispatch moduleCADiagnosticIndicationDispatch;
SXMModuleNowPlayingDispatch moduleNowPlayingDispatch;
SXMModuleChannelStatusDispatch moduleChannelStatusDispatch;
SXMModuleSequentialContentDispatch moduleSequentialContentDispatch;
SXMModuleSportsFlashEventDispatch moduleSportsFlashEventDispatch;
SXMModuleTuneMixSummaryStatusDispatch moduleTuneMixSummaryStatusDispatch;
SXMModuleTuneMixContentDispatch moduleTuneMixContentDispatch;
SXMModuleMetadataReferenceDispatch moduleMetadataReferenceDispatch;
SXMModuleLaMetadataReferenceDispatch moduleLaMetadataReferenceDispatch;
SXMModuleFWUStatusDispatch moduleFWUStatusDispatch;
SXMModuleAdiTunerStatusDispatch moduleAdiTunerStatusDispatch;
SXMModuleNxpTunerStatusDispatch moduleNxpTunerStatusDispatch;
SXMModuleBdcmTunerStatusDispatch moduleBdcmTunerStatusDispatch;
SXMModuleDataServiceStatusDispatch moduleDataServiceStatusDispatch;
SXMModuleSDTPDataPacketDispatch moduleSDTPDataPacketDispatch;
SXMModuleXMAppDataPacketDispatch moduleXMAppDataPacketDispatch;
SXMModulePrintfDispatch modulePrintfDispatch;
SXMModuleRawPDataPacketDispatch moduleRawDataPacketDispatch;
SXMModuleQueueStatusDispatch moduleQueueStatusDispatch;
SXMModuleHighBandMfcDispatch moduleHighBandMfcDispatch;
SXMModuleLowBandMfcDispatch moduleLowBandMfcDispatch;
SXMModuleAppPayloadElementDispatch moduleAppPayloadElementDispatch;
SXMModuleHighBandAteDispatch moduleHighBandAteDispatch;
SXMModuleLowBandAteDispatch moduleLowBandAteDispatch;
SXMModuleDsmtDataPacketDispatch moduleDsmtDataPacketDispatch;
SXMModuleScadsDataPacketDispatch moduleScadsDataPacketDispatch;
SXMModuleChannelInfoDispatch moduleChannelInfoDispatch[NUM_OF_CHANNEL_GROUPS];
SXMModuleBicStatusDispatch moduleBicStatusDispatch;
SXMModuleCapStatusDispatch moduleCapStatusDispatch;
SXMModuleTuneMixTrackEvaluationDispatch moduleTuneMixTrackEvaluationDispatch;
SXMModuleCnStatusDispatch moduleCnStatusDispatch;
SXMModuleAvsStatusDispatch moduleAvsStatusDispatch;
/******************************/
/* UPDATE MUTEX               */
/******************************/
/* The update lock must be held by any thread that wants to
read or update a global SXi data structure.  This ensures that a
thread extracting the data will see a consistent structure */
static SXMMutex_t update = SXM_PAL_MUTEX_INITIALIZER;


static void sxm_sxi8_from_mod_response_init(void);
static void sxm_sxi8_from_mod_dispatch_init(void);

static BOOL is_response_info_valid(UINT32 bit);
static BOOL is_dispatch_info_valid(UINT32 bit);

static void set_valid_flag(ModuleDataValidFlags *pValidFlags, UINT32 bit);
void clear_valid_flag(ModuleDataValidFlags *pValidFlags, UINT32 bit);

static void sxm_update_radio_object_with_mod_cfg_data(void);
static void sxm_parse_adi_tuner_response_data(SXMModuleReadAdiTunerDataResponse *pData, SXMByteBuff *bp);
static void sxm_parse_nxp_tuner_response_data(SXMModuleReadNxpTunerDataResponse *pData, SXMByteBuff *bp);

/*******************************************************************************/
/*                         EXTERNAL INTERFACE API FUNCTIONS                    */
/*******************************************************************************/

/*************************/
/* HELPER MACROS         */
/*************************/

/* Macro to perform safe assignment using *update* lock eliminating unsafe
usage of plain memory manipulation functions like memcpy */
#define ASSIGN_SAFE(_dst, _src) { LOCK(update); (_dst) = (_src); UNLOCK(update); }

/* Macro to return if arg is NULL */
#define IF_NULL_RETURN(_ret, _rc) if (_ret == NULL) { return _rc;}

#define IF_SERVICE_NOT_OK_RETURN(_rc) if(status.service != SXM_SERVICE_OK)	{return _rc;}

/* Macro to read byte array from byte buffer for max buff size */
#define GET_BYTE_ARRAY(_a, _t) \
    {size_t _i;\
    for(_i = 0; _i < sizeof(_a); _i++) { \
        *((_a)+_i) = (_t)b1(); \
    }}


/* Macro to read byte array from byte buffer for specified s_ize */
#define GET_BYTE_ARRAY_1(_a, _b, _t) \
    {size_t _i;\
    for(_i = 0; _i < (size_t)(_b); _i++) { \
        *((_a)+_i) = (_t)b1(); \
    }}



/* Macro to read word array from byte buffer */
#define GET_WORD_ARRAY(_a, _b, _t) \
    {size_t _i;\
    for(_i = 0; _i < (size_t)(_b); _i++) { \
        *((_a)+_i) = (_t)b2(); \
    }}

/* Macro to read int array from byte buffer */
#define GET_INT_ARRAY(_a, _b, _t) \
    {size_t _i;\
    for(_i = 0; _i < (size_t)(_b); _i++) { \
        *((_a)+_i) = (_t)b4(); \
    }}


static uint sxm_sxi8_get_dvalid(void) {
    uint ret_dvalid;
    LOCK(update);
    ret_dvalid = dvalid;
    UNLOCK(update);
    return ret_dvalid;
}

static UINT32 validFlagsForChannelInfoGroup[] = {
    MOD_CHANNEL_INFO_DISPATCH_SIDS_0_127_VALID,
    MOD_CHANNEL_INFO_DISPATCH_SIDS_128_255_VALID,
    MOD_CHANNEL_INFO_DISPATCH_SIDS_256_383_VALID,
    MOD_CHANNEL_INFO_DISPATCH_SIDS_383_511_VALID,
    MOD_CHANNEL_INFO_DISPATCH_SIDS_512_639_VALID,
    MOD_CHANNEL_INFO_DISPATCH_SIDS_640_767_VALID,
    MOD_CHANNEL_INFO_DISPATCH_SIDS_768_895_VALID,
    MOD_CHANNEL_INFO_DISPATCH_SIDS_896_1023_VALID,
};

extern BOOL sxm_module_powered_up;
/*******************************************************************************
*
* Function    : sxm_sxi8_global_init
*
* Description : This function initializes the sxi global mask which indicates
*               when a reporting object like AudioPad (artist name, song title,
*               content,..) is available or valid for the higher thread (application layer)
*               to receive the reporting object
*
* Parameters  : None.
*
*
* Returns     : None.
*
*******************************************************************************/
static void sxm_sxi8_global_init(void) {
    int i;

    /* get the update mutex. This prevents conflicts when purging Cfiles
    and higher thread accessing the same Cfiles */
    LOCK(update);
    sxm_sxi8_from_mod_response_init();
    sxm_sxi8_from_mod_dispatch_init();

    /*************************/
    /* DMI LIST              */
    /*************************/
    /* since the SXM module is powered down, the DMI for each given data service (DSI)
    is no longer valid */
    for (i = 0; i < SXI_SP_MAX_DSI_CNT; i++) {
        if (dmis[i] != NULL) {
            sxe_free(dmis[i]);
            dmis[i] = NULL;
        }
    }

    /* intialize the hi temp warning and cap status */
    mod_temp_status.modTempStatus = MOD_TEMP_BELOW_WARNING_TRESHOLD;
    cap_fwop_status.modCapFwOpStatus = MOD_CAPFW_OPERABLE;
    

    /* done and allow higher thread access to Cycle file */
    UNLOCK(update);
}

static void sxm_sxi8_from_mod_response_init(void) {
    /* no valid module response data on startup */
    memset(&modResponseFlags, 0, sizeof(modResponseFlags));
}

static void sxm_sxi8_from_mod_dispatch_init(void) {
    /* no valid module dispatch data on startup */
    memset(&modDispatchFlags, 0, sizeof(modDispatchFlags));
    dvalid = 0;
}

/*******************************************************************************
*
* Function    : sxm_sxi8_update_dmilist
*
* Description : This function updated DMI list
*
*
* Parameters  : none
*
*
* Returns     : None.
*
*******************************************************************************/
void sxm_sxi8_update_dmilist(void) {

    int dmic;

    LOCK(update);

    do {
        /* Is there memory space allocated to store the DMI for this given DSI ? */
        if (dmis[moduleDataServiceStatusDispatch.dsi] == NULL) {
            /* NO memory space allocated, lets allocate it now */
            if ((dmis[moduleDataServiceStatusDispatch.dsi] = (SXMDMIList*)sxe_calloc(1, sizeof(SXMDMIList))) == NULL) {
                break;
            }
        }

        /* Save the data service status, Is it subscribed or not ? */
        dmis[moduleDataServiceStatusDispatch.dsi]->status = moduleDataServiceStatusDispatch.status;

        /* Save the number of DMI (Data Multiplex Indices) for this DSI */
        dmis[moduleDataServiceStatusDispatch.dsi]->dmic = moduleDataServiceStatusDispatch.numDmi;

        /* Save the DMIs for the given DSI */
        for (dmic = 0; dmic < dmis[moduleDataServiceStatusDispatch.dsi]->dmic; dmic++) {
            dmis[moduleDataServiceStatusDispatch.dsi]->dmis[dmic] = moduleDataServiceStatusDispatch.dmi[dmic];
        }
    } while (0);

    UNLOCK(update);
}

/*******************************************************************************
* Description : This function extracts the DMI for a given DSI (data service
*               identifier)
*
* Parameters  : dsi -                   data service identifier
*               ret -                   reports a list of DMI for a given DSI. It also
*                                       reports whether data service is subscribed or not
*
*
* Returns     : status -                SXM_E_OK for success, else requested data
*                                       not available.
*
*******************************************************************************/
int sxm_sxi8_extract_dmis(int dsi, SXMDMIList *ret) {

    /* Is the SXI service started ? */
    IF_SERVICE_NOT_OK_RETURN(SXM_E_STATE);

    /* Is it valid DSI ? */
    /* Is the DSI available ? */
    if (dsi < 0 || dsi >= SXI_SP_MAX_DSI_CNT || dmis[dsi] == NULL)
        /* FAILURE - invalid DSI or DSI not available */
        return SXM_E_NOENT;

    /* extract the DMI for the given DSI */
    ASSIGN_SAFE(*ret, *dmis[dsi]);
    return SXM_E_OK;
}


/**************************************************************************/
/************* MODULE RESPONSE PROCESSING TO HOST DISPATCHES **************/
/**************************************************************************/
void sxm_sxi8_update_mod_cfg_response(byte *b, int pl) {
    SXMByteBuff bparse, *bp;
    UINT8 aa, bb, cc;

    /* lets skip over header to start with msg payload */
    bp = sxm_bytebuff_init(&bparse, b, pl, SXI8_MSG_PAYLOAD_START_OFFSET);

    LOCK(update);
    moduleConfigResponse.status = b1();
    GET_BYTE_ARRAY(moduleConfigResponse.radioId, UINT8);
    GET_BYTE_ARRAY(moduleConfigResponse.ivsmId, UINT8);
    moduleConfigResponse.moduleId = b4();
    moduleConfigResponse.tunerId = b1();
    moduleConfigResponse.moduleHwVersion = b1();
    moduleConfigResponse.tunerHwVersion = b1();
    moduleConfigResponse.COPFWVersionA = b1();
    moduleConfigResponse.COPFWVersionB = b1();
    moduleConfigResponse.COPFWVersionC = b1();

    /* encode as UINT32 */
    aa = b1();
    bb = b1();
    cc = b1();
    moduleConfigResponse.CAPFWVersion = ((UINT32)aa << 16) | ((UINT32)bb << 8) | ((UINT32)cc << 0);

    moduleConfigResponse.SXi8VersionA = b1();
    moduleConfigResponse.SXi8VersionB = b1();
    moduleConfigResponse.capabilities = b4();
    GET_BYTE_ARRAY(moduleConfigResponse.productionData, UINT8);
    moduleConfigResponse.tunerFWVersionA = b1();
    moduleConfigResponse.tunerFWVersionB = b1();
    moduleConfigResponse.tunerFWVersionC = b1();
    set_valid_flag(&modResponseFlags, MOD_CONFIG_RESPONSE_VALID);

    sxm_update_radio_object_with_mod_cfg_data();

    UNLOCK(update);
}

static void sxm_update_radio_object_with_mod_cfg_data(void) {
    /* make sure valid response */
    if (moduleConfigResponse.status == MODULE_CONFIGURE_DISPATCH_PROCESSED) {
        /* make into string */
        memcpy(radio.radioIdString, moduleConfigResponse.radioId, sizeof(moduleConfigResponse.radioId));
        radio.radioIdString[sizeof(moduleConfigResponse.radioId)] = 0;

        memcpy(radio.ivsmId, moduleConfigResponse.ivsmId, sizeof(moduleConfigResponse.ivsmId));

        radio.moduleId = moduleConfigResponse.moduleId;
        radio.tunerId = moduleConfigResponse.tunerId;
        radio.moduleHwVersion = moduleConfigResponse.moduleHwVersion;
        radio.tunerHwVersion = moduleConfigResponse.tunerHwVersion;
        radio.COPFWVersionA = moduleConfigResponse.COPFWVersionA;
        radio.COPFWVersionB = moduleConfigResponse.COPFWVersionB;
        radio.COPFWVersionC = moduleConfigResponse.COPFWVersionC;
        radio.CAPFWVersion = moduleConfigResponse.CAPFWVersion;
        radio.SXi8VersionA = moduleConfigResponse.SXi8VersionA;
        radio.SXi8VersionB = moduleConfigResponse.SXi8VersionB;
        radio.capabilities = moduleConfigResponse.capabilities;
        memcpy(radio.productionData, moduleConfigResponse.productionData, sizeof(moduleConfigResponse.productionData));
        radio.tunerFWVersionA = moduleConfigResponse.tunerFWVersionA;
        radio.tunerFWVersionB = moduleConfigResponse.tunerFWVersionB;
        radio.tunerFWVersionC = moduleConfigResponse.tunerFWVersionC;
        /* radio object is valid*/
        dvalid |= BIT(7);
    }
}

void sxm_sxi8_update_module_generic_response(byte *b, int pl) {
    SXMByteBuff bparse, *bp;

    /* lets skip over header to start with msg payload */
    bp = sxm_bytebuff_init(&bparse, b, pl, SXI8_MSG_PAYLOAD_START_OFFSET);

    LOCK(update);
    moduleGenericResponse.status = b1();
    moduleGenericResponse.dispatchmsgid = b1();

    set_valid_flag(&modResponseFlags, MOD_GENERIC_RESPONSE_VALID);
    UNLOCK(update);
}

void sxm_sxi8_update_power_down_response(byte *b, int pl) {
    SXMByteBuff bparse, *bp;

    /* lets skip over header to start with msg payload */
    bp = sxm_bytebuff_init(&bparse, b, pl, SXI8_MSG_PAYLOAD_START_OFFSET);

    LOCK(update);
    modulePowerDownResponse.status = b1();
    modulePowerDownResponse.CAPPowerDownStatus = b1();
    sxm_module_powered_up = FALSE;
    set_valid_flag(&modResponseFlags, MOD_POWER_DOWN_RESPONSE_VALID);
    UNLOCK(update);
}

void sxm_sxi8_update_package_response(byte *b, int pl) {
    SXMByteBuff bparse, *bp;

    /* lets skip over header to start with msg payload */
    bp = sxm_bytebuff_init(&bparse, b, pl, SXI8_MSG_PAYLOAD_START_OFFSET);

    LOCK(update);
    GET_BYTE_ARRAY(modulePackageResponse.selectionPellet, UINT8);
    modulePackageResponse.asid1 = b2();
    modulePackageResponse.asid2 = b2();

    /* update the legacy package object */
    memcpy(package.selectionPellet, modulePackageResponse.selectionPellet, SELECTION_PELLET_LEN);
    package.asid1 = modulePackageResponse.asid1;
    package.asid2 = modulePackageResponse.asid2;
    dvalid |= BIT(6);

    set_valid_flag(&modResponseFlags, MOD_PACKAGE_RESPONSE_VALID);
    UNLOCK(update);
}

void sxm_sxi8_update_package_error_response(byte *b, int pl) {
    SXMByteBuff bparse, *bp;

    /* lets skip over header to start with msg payload */
    bp = sxm_bytebuff_init(&bparse, b, pl, SXI8_MSG_PAYLOAD_START_OFFSET);

    LOCK(update);
    modulePackageErrorResponse.errorCode = b1();
    GET_BYTE_ARRAY(modulePackageErrorResponse.errortext, UINT8);
    modulePackageErrorResponse.capErrorCode = b4();

    set_valid_flag(&modResponseFlags, MOD_PACKAGE_ERROR_RESPONSE_VALID);
    UNLOCK(update);
}

void sxm_sxi8_update_ip_device_auth_response(byte *b, int pl) {
    SXMByteBuff bparse, *bp;

    /* lets skip over header to start with msg payload */
    bp = sxm_bytebuff_init(&bparse, b, pl, SXI8_MSG_PAYLOAD_START_OFFSET);

    LOCK(update);
    GET_BYTE_ARRAY(moduleIpDeviceAuthResponse.challengeResponse, UINT8);

    set_valid_flag(&modResponseFlags, MOD_IP_DEVICE_AUTH_RESPONSE_VALID);
    UNLOCK(update);
}

void sxm_sxi8_update_ip_device_auth_error_response(byte *b, int pl) {
    SXMByteBuff bparse, *bp;

    /* lets skip over header to start with msg payload */
    bp = sxm_bytebuff_init(&bparse, b, pl, SXI8_MSG_PAYLOAD_START_OFFSET);

    LOCK(update);
    moduleIpDeviceAuthErrorResponse.errorCode = b1();
    GET_BYTE_ARRAY(moduleIpDeviceAuthErrorResponse.errortext, UINT8);
    moduleIpDeviceAuthErrorResponse.capErrorCode = b4();     

    set_valid_flag(&modResponseFlags, MOD_IP_DEVICE_AUTH_ERROR_RESPONSE_VALID);
    UNLOCK(update);
}

void sxm_sxi8_update_auth_pellet_response(byte *b, int pl) {
    SXMByteBuff bparse, *bp;

    /* lets skip over header to start with msg payload */
    bp = sxm_bytebuff_init(&bparse, b, pl, SXI8_MSG_PAYLOAD_START_OFFSET);

    LOCK(update);
    GET_BYTE_ARRAY(moduleAuthPelletResponse.authStatePellet, UINT8);

    set_valid_flag(&modResponseFlags, MOD_AUTH_PELLET_RESPONSE_VALID);
    UNLOCK(update);
}

void sxm_sxi8_update_auth_pellet_error_response(byte *b, int pl) {
    SXMByteBuff bparse, *bp;

    /* lets skip over header to start with msg payload */
    bp = sxm_bytebuff_init(&bparse, b, pl, SXI8_MSG_PAYLOAD_START_OFFSET);

    LOCK(update);
    moduleAuthPelletErrorResponse.errorCode = b1();
    GET_BYTE_ARRAY(moduleAuthPelletErrorResponse.errortext, UINT8);
    moduleAuthPelletErrorResponse.capErrorCode = b4();    

    set_valid_flag(&modResponseFlags, MOD_AUTH_PELLET_ERROR_RESPONSE_VALID);
    UNLOCK(update);
}

void sxm_sxi8_update_ca_container_error_response(byte *b, int pl) {
    SXMByteBuff bparse, *bp;

    /* lets skip over header to start with msg payload */
    bp = sxm_bytebuff_init(&bparse, b, pl, SXI8_MSG_PAYLOAD_START_OFFSET);

    LOCK(update);
    moduleCaContainerErrorResponse.errorCode = b1();
    GET_BYTE_ARRAY(moduleCaContainerErrorResponse.errortext, UINT8);
    moduleCaContainerErrorResponse.capErrorCode = b4();  

    set_valid_flag(&modResponseFlags, MOD_CA_CONTAINER_ERROR_RESPONSE_VALID);
    UNLOCK(update);
}

void sxm_sxi8_update_status_monitor_error_response(byte *b, int pl) {
    SXMByteBuff bparse, *bp;

    /* lets skip over header to start with msg payload */
    bp = sxm_bytebuff_init(&bparse, b, pl, SXI8_MSG_PAYLOAD_START_OFFSET);

    LOCK(update);
    moduleStatusMonitorErrorResponse.errorCode = b1();
    bstring(moduleStatusMonitorErrorResponse.errortext);

    set_valid_flag(&modResponseFlags, MOD_STATUS_MONITOR_ERROR_RESPONSE_VALID);
    UNLOCK(update);
}

void sxm_sxi8_update_audio_select_error_response(byte *b, int pl) {
    SXMByteBuff bparse, *bp;

    /* lets skip over header to start with msg payload */
    bp = sxm_bytebuff_init(&bparse, b, pl, SXI8_MSG_PAYLOAD_START_OFFSET);

    LOCK(update);
    moduleAudioSelectErrorResponse.errorCode = b1();
    bstring(moduleAudioSelectErrorResponse.errortext);

    set_valid_flag(&modResponseFlags, MOD_AUDIO_SELECT_ERROR_RESPONSE_VALID);

    ERROR_PKT("AUDIO SELECT ERROR RESPONSE:"
              " ErrorCode: %u, ErrorText: %s",
              moduleAudioSelectErrorResponse.errorCode,
              moduleAudioSelectErrorResponse.errortext);
    UNLOCK(update);
}

void sxm_sxi8_update_playback_control_error_response(byte *b, int pl) {
    SXMByteBuff bparse, *bp;

    /* lets skip over header to start with msg payload */
    bp = sxm_bytebuff_init(&bparse, b, pl, SXI8_MSG_PAYLOAD_START_OFFSET);

    LOCK(update);
    modulePlaybackControlErrorResponse.errorCode = b1();
    bstring(modulePlaybackControlErrorResponse.errortext);

    set_valid_flag(&modResponseFlags, MOD_PLAYBACK_CONTROL_ERROR_RESPONSE_VALID);

    ERROR_PKT("PLAYBACK CONTROL ERROR RESPONSE:"
              " ErrorCode: %u, ErrorText: %s",
              modulePlaybackControlErrorResponse.errorCode,
              modulePlaybackControlErrorResponse.errortext);
    UNLOCK(update);
}

void sxm_sxi8_update_alert_packet_error_response(byte *b, int pl) {
    SXMByteBuff bparse, *bp;

    /* lets skip over header to start with msg payload */
    bp = sxm_bytebuff_init(&bparse, b, pl, SXI8_MSG_PAYLOAD_START_OFFSET);

    LOCK(update);
    moduleAlertPacketErrrorResponse.errorCode = b1();
    moduleAlertPacketErrrorResponse.packetId = b1();
    bstring(moduleAlertPacketErrrorResponse.errortext);

    set_valid_flag(&modResponseFlags, MOD_ALERT_PACKET_ERROR_RESPONSE_VALID);

    ERROR_PKT("ALERT PACKET ERROR RESPONSE: "
              "PacketID: %u, ErrorCode: %u, ErrorText: %s",
              moduleAlertPacketErrrorResponse.errorCode,
              moduleAlertPacketErrrorResponse.packetId,
              moduleAlertPacketErrrorResponse.errortext);
    UNLOCK(update);
}

void sxm_sxi8_update_audio_volume_error_response(byte *b, int pl) {
    SXMByteBuff bparse, *bp;

    /* lets skip over header to start with msg payload */
    bp = sxm_bytebuff_init(&bparse, b, pl, SXI8_MSG_PAYLOAD_START_OFFSET);

    LOCK(update);
    moduleAudioVolumeErrorResponse.errorCode = b1();
    bstring(moduleAudioVolumeErrorResponse.errortext);

    set_valid_flag(&modResponseFlags, MOD_AUDIO_VOLUME_ERROR_RESPONSE_VALID);
    UNLOCK(update);
}

void sxm_sxi8_update_audio_mute_error_response(byte *b, int pl) {
    SXMByteBuff bparse, *bp;

    /* lets skip over header to start with msg payload */
    bp = sxm_bytebuff_init(&bparse, b, pl, SXI8_MSG_PAYLOAD_START_OFFSET);

    LOCK(update);
    moduleAudioMuteErrorResponse.errorCode = b1();
    bstring(moduleAudioMuteErrorResponse.errortext);

    set_valid_flag(&modResponseFlags, MOD_AUDIO_MUTE_ERROR_RESPONSE_VALID);
    UNLOCK(update);
}

void sxm_sxi8_update_audio_tone_error_response(byte *b, int pl) {
    SXMByteBuff bparse, *bp;

    /* lets skip over header to start with msg payload */
    bp = sxm_bytebuff_init(&bparse, b, pl, SXI8_MSG_PAYLOAD_START_OFFSET);

    LOCK(update);
    moduleAudioToneErrorResponse.errorCode = b1();
    bstring(moduleAudioToneErrorResponse.errortext);

    set_valid_flag(&modResponseFlags, MOD_AUDIO_TONE_ERROR_RESPONSE_VALID);
    UNLOCK(update);
}

void sxm_sxi8_update_audio_equalizer_error_response(byte *b, int pl) {
    SXMByteBuff bparse, *bp;

    /* lets skip over header to start with msg payload */
    bp = sxm_bytebuff_init(&bparse, b, pl, SXI8_MSG_PAYLOAD_START_OFFSET);

    LOCK(update);
    moduleAudioEqualizerErrorResponse.errorCode = b1();
    bstring(moduleAudioEqualizerErrorResponse.errortext);

    set_valid_flag(&modResponseFlags, MOD_AUDIO_EQUALIZER_ERROR_RESPONSE_VALID);
    UNLOCK(update);
}

void sxm_sxi8_update_fwu_start_response(byte *b, int pl) {
    SXMByteBuff bparse, *bp;

    /* lets skip over header to start with msg payload */
    bp = sxm_bytebuff_init(&bparse, b, pl, SXI8_MSG_PAYLOAD_START_OFFSET);

    LOCK(update);
    moduleFwuStartResponse.status = b1();

    set_valid_flag(&modResponseFlags, MOD_FWU_START_RESPONSE_VALID);
    UNLOCK(update);
}

void sxm_sxi8_update_fwu_start_error_response(byte *b, int pl) {
    SXMByteBuff bparse, *bp;

    /* lets skip over header to start with msg payload */
    bp = sxm_bytebuff_init(&bparse, b, pl, SXI8_MSG_PAYLOAD_START_OFFSET);

    LOCK(update);
    moduleFwuStartErrorResponse.errorCode = b1();
    bstring(moduleFwuStartErrorResponse.errortext);

    set_valid_flag(&modResponseFlags, MOD_FWU_START_ERROR_RESPONSE_VALID);
    UNLOCK(update);
}

void sxm_sxi8_update_fwu_packet_response(byte *b, int pl) {
    SXMByteBuff bparse, *bp;

    /* lets skip over header to start with msg payload */
    bp = sxm_bytebuff_init(&bparse, b, pl, SXI8_MSG_PAYLOAD_START_OFFSET);

    LOCK(update);
    moduleFwuPacketResponse.status = b1();
    moduleFwuPacketResponse.packetId = b4();

    set_valid_flag(&modResponseFlags, MOD_FWU_PACKET_RESPONSE_VALID);
    UNLOCK(update);
}

void sxm_sxi8_update_fwu_packet_error_response(byte *b, int pl) {
    SXMByteBuff bparse, *bp;

    /* lets skip over header to start with msg payload */
    bp = sxm_bytebuff_init(&bparse, b, pl, SXI8_MSG_PAYLOAD_START_OFFSET);

    LOCK(update);
    moduleFwuPacketErrorResponse.errorCode = b1();
    moduleFwuPacketErrorResponse.packetId = b4();
    bstring(moduleFwuPacketErrorResponse.errortext);

    set_valid_flag(&modResponseFlags, MOD_FWU_PACKET_ERROR_RESPONSE_VALID);
    UNLOCK(update);
}

void sxm_sxi8_update_data_service_monitor_error_response(byte *b, int pl) {
    SXMByteBuff bparse, *bp;

    /* lets skip over header to start with msg payload */
    bp = sxm_bytebuff_init(&bparse, b, pl, SXI8_MSG_PAYLOAD_START_OFFSET);

    LOCK(update);
    moduleDataServiceMonitorErrorResponse.errorCode = b1();
    bstring(moduleDataServiceMonitorErrorResponse.errortext);

    set_valid_flag(&modResponseFlags, MOD_DATA_SERVICE_MONITOR_ERROR_RESPONSE_VALID);
    UNLOCK(update);
}

void sxm_sxi8_update_auth_diag_pellet_response(byte *b, int pl) {
    SXMByteBuff bparse, *bp;

    /* lets skip over header to start with msg payload */
    bp = sxm_bytebuff_init(&bparse, b, pl, SXI8_MSG_PAYLOAD_START_OFFSET);

    LOCK(update);
    moduleAuthorizationDiagPelletResponse.numBytes = b2();
    GET_BYTE_ARRAY(moduleAuthorizationDiagPelletResponse.authStatePellet, UINT8);

    set_valid_flag(&modResponseFlags, MOD_AUTHORIZATON_DIAG_PELLET_RESPONSE_VALID);
    UNLOCK(update);
}

void sxm_sxi8_update_auth_diag_pellet_error_response(byte *b, int pl) {
    SXMByteBuff bparse, *bp;

    /* lets skip over header to start with msg payload */
    bp = sxm_bytebuff_init(&bparse, b, pl, SXI8_MSG_PAYLOAD_START_OFFSET);

    LOCK(update);
    moduleAuthorizationDiagPelletErrorResponse.errorCode = b1();
    bstring(moduleAuthorizationDiagPelletErrorResponse.errortext);

    set_valid_flag(&modResponseFlags, MOD_AUTHORIZATON_DIAG_PELLET_ERROR_RESPONSE_VALID);
    UNLOCK(update);
}

void sxm_sxi8_update_ca_diagnostic_mode_error_response(byte *b, int pl) {
    SXMByteBuff bparse, *bp;

    /* lets skip over header to start with msg payload */
    bp = sxm_bytebuff_init(&bparse, b, pl, SXI8_MSG_PAYLOAD_START_OFFSET);

    LOCK(update);
    moduleCaDiagnosticModeErrorResponse.errorCode = b1();
    bstring(moduleCaDiagnosticModeErrorResponse.errortext);

    set_valid_flag(&modResponseFlags, MOD_CA_DIAGNOSTIC_MODE_ERROR_RESPONSE_VALID);
    UNLOCK(update);
}



void sxm_sxi8_update_sports_flash_configure_error_response(byte *b, int pl) {
    SXMByteBuff bparse, *bp;

    /* lets skip over header to start with msg payload */
    bp = sxm_bytebuff_init(&bparse, b, pl, SXI8_MSG_PAYLOAD_START_OFFSET);

    LOCK(update);
    moduleSportsFlashConfigureErrorResponse.errorCode = b1();
    bstring(moduleSportsFlashConfigureErrorResponse.errortext);

    set_valid_flag(&modResponseFlags, MOD_SPORTS_FLASH_CONFIGURE_ERROR_RESPONSE_VALID);
    UNLOCK(update);
}

void sxm_sxi8_update_smart_fav_configure_error_response(byte *b, int pl) {
    SXMByteBuff bparse, *bp;

    /* lets skip over header to start with msg payload */
    bp = sxm_bytebuff_init(&bparse, b, pl, SXI8_MSG_PAYLOAD_START_OFFSET);

    LOCK(update);
    moduleSmartFavConfigureErrorResponse.errorCode = b1();
    bstring(moduleSmartFavConfigureErrorResponse.errortext);

    set_valid_flag(&modResponseFlags, MOD_SMART_FAV_CONFIGURE_ERROR_RESPONSE_VALID);
    UNLOCK(update);
}

void sxm_sxi8_update_set_production_data_error_response(byte *b, int pl) {
    SXMByteBuff bparse, *bp;

    /* lets skip over header to start with msg payload */
    bp = sxm_bytebuff_init(&bparse, b, pl, SXI8_MSG_PAYLOAD_START_OFFSET);

    LOCK(update);
    moduleSetProductionDataErrorResponse.errorCode = b1();
    bstring(moduleSetProductionDataErrorResponse.errortext);

    set_valid_flag(&modResponseFlags, MOD_SET_PRODUCTION_DATA_ERROR_RESPONSE_VALID);
    UNLOCK(update);
}

void sxm_sxi8_update_set_service_data_error_response(byte *b, int pl) {
    SXMByteBuff bparse, *bp;

    /* lets skip over header to start with msg payload */
    bp = sxm_bytebuff_init(&bparse, b, pl, SXI8_MSG_PAYLOAD_START_OFFSET);

    LOCK(update);
    moduleSetServiceDataErrorResponse.errorCode = b1();
    bstring(moduleSetServiceDataErrorResponse.errortext);

    set_valid_flag(&modResponseFlags, MOD_SET_SERVICE_DATA_ERROR_RESPONSE_VALID);
    UNLOCK(update);
}

void sxm_sxi8_update_get_service_data_response(byte *b, int pl) {
    SXMByteBuff bparse, *bp;

    /* lets skip over header to start with msg payload */
    bp = sxm_bytebuff_init(&bparse, b, pl, SXI8_MSG_PAYLOAD_START_OFFSET);

    LOCK(update);
    GET_BYTE_ARRAY(moduleGetServiceDataResponse.serviceData, UINT8);

    set_valid_flag(&modResponseFlags, MOD_GET_SERVICE_DATA_RESPONSE_VALID);
    UNLOCK(update);
}

void sxm_sxi8_update_write_memory_error_response(byte *b, int pl) {
    SXMByteBuff bparse, *bp;

    /* lets skip over header to start with msg payload */
    bp = sxm_bytebuff_init(&bparse, b, pl, SXI8_MSG_PAYLOAD_START_OFFSET);

    LOCK(update);
    moduleWriteMemoryErrorResponse.errorCode = b1();
    bstring(moduleWriteMemoryErrorResponse.errortext);

    set_valid_flag(&modResponseFlags, MOD_WRITE_MEMORY_ERROR_RESPONSE_VALID);
    UNLOCK(update);
}

void sxm_sxi8_update_write_serial_flash_error_response(byte *b, int pl) {
    SXMByteBuff bparse, *bp;

    /* lets skip over header to start with msg payload */
    bp = sxm_bytebuff_init(&bparse, b, pl, SXI8_MSG_PAYLOAD_START_OFFSET);

    LOCK(update);
    moduleWriteSerialFlashErrorResponse.errorCode = b1();
    bstring(moduleWriteSerialFlashErrorResponse.errortext);

    set_valid_flag(&modResponseFlags, MOD_WRITE_SERIAL_FLASH_ERROR_RESPONSE_VALID);
    UNLOCK(update);
}

void sxm_sxi8_update_read_memory_response(byte *b, int pl) {
    SXMByteBuff bparse, *bp;

    /* lets skip over header to start with msg payload */
    bp = sxm_bytebuff_init(&bparse, b, pl, SXI8_MSG_PAYLOAD_START_OFFSET);

    LOCK(update);
    moduleReadMemoryResponse.status = b1();
    moduleReadMemoryResponse.data = b4();

    set_valid_flag(&modResponseFlags, MOD_READ_MEMORY_RESPONSE_VALID);
    UNLOCK(update);
}

void sxm_sxi8_update_read_serial_flash_response(byte *b, int pl) {
    SXMByteBuff bparse, *bp;

    /* lets skip over header to start with msg payload */
    bp = sxm_bytebuff_init(&bparse, b, pl, SXI8_MSG_PAYLOAD_START_OFFSET);

    LOCK(update);
    moduleReadSerialFlashResponse.status = b1();
    GET_BYTE_ARRAY(moduleReadSerialFlashResponse.data, UINT8);
    set_valid_flag(&modResponseFlags, MOD_READ_SERIAL_FLASH_RESPONSE_VALID);
    UNLOCK(update);
}

void sxm_sxi8_update_read_adi_tuner_data_response(byte *b, int pl) {
    SXMByteBuff bparse, *bp;

    /* lets skip over header to start with msg payload */
    bp = sxm_bytebuff_init(&bparse, b, pl, SXI8_MSG_PAYLOAD_START_OFFSET);

    LOCK(update);

    sxm_parse_adi_tuner_response_data(&moduleReadAdiTunerDataResponse, bp);

    set_valid_flag(&modResponseFlags, MOD_READ_ADI_TUNER_DATA_RESPONSE_VALID);
    UNLOCK(update);
}

void sxm_sxi8_update_read_nxp_tuner_data_response(byte *b, int pl) {
    SXMByteBuff bparse, *bp;

    /* lets skip over header to start with msg payload */
    bp = sxm_bytebuff_init(&bparse, b, pl, SXI8_MSG_PAYLOAD_START_OFFSET);

    LOCK(update);

    sxm_parse_nxp_tuner_response_data(&moduleReadNxpTunerDataResponse, bp);

    set_valid_flag(&modResponseFlags, MOD_READ_NXP_TUNER_DATA_RESPONSE_VALID);
    UNLOCK(update);
}

static void sxm_parse_adi_tuner_response_data(SXMModuleReadAdiTunerDataResponse *pRespData, SXMByteBuff *bp) {
    UINT8 i;
    pRespData->status = b1();
    pRespData->gainMode = b1();
    pRespData->enableFreeze = b1();
    pRespData->forceGainIndex = b1();
    pRespData->forceGainLpfIndex = b1();
    pRespData->maxGainIndex = b1();
    pRespData->EULThld = b2();
    pRespData->ULThld = b2();
    pRespData->LLThld = b2();
    pRespData->ELLThld = b2();
    pRespData->decayGainStep = b1();
    pRespData->attackGainStep = b1();
    pRespData->speedupDecayGainStep = b1();
    pRespData->speedupAttackGainStep = b1();
    pRespData->overloadGainStep = b1();
    pRespData->underloadGainStep = b1();
    pRespData->ADCResetGainStep = b1();
    pRespData->attackInterval = b2();
    pRespData->decayIntervalCount = b1();
    pRespData->speedupAttackInterval = b2();
    pRespData->speedupDecayInterval = b2();
    pRespData->satSignalGainIndex = b1();
    pRespData->blockerInPowerThreshold = b2();
    pRespData->enableBlockerInPowerThreshold = b1();
    pRespData->blockerInRatioThreshold = b4();
    pRespData->blockerOutRatioThreshold = b4();
    pRespData->blockerOutPowerThreshold = b2();
    pRespData->blockerAGCOverloadThreshold = b2();
    pRespData->enableBlockerAGCOverloadThreshold = b1();
    pRespData->blockerAGCUnderloadThreshold = b2();
    pRespData->blockerOutFIFORatioThreshold = b2();
    pRespData->blockerOutLowSignalThreshold = b2();
    pRespData->dec1OverloadThreshold = b1();
    pRespData->analogPeakDetUpperLimit = b1();
    pRespData->analogPeakDetLowLimit = b1();
    pRespData->enableBlockerOutGainChange = b1();
    pRespData->enableBlockerAGCUnderload = b1();
    pRespData->blockerInternal = b1();
    pRespData->blockerTimer = b1();
    pRespData->slewInterval = b1();
    pRespData->slewAdjustControl = b1();
    pRespData->slewMinGainIndex = b1();
    pRespData->enableAnalogPeakDetector = b1();
    pRespData->enableDec1Overload = b1();
    pRespData->enableLNATempGainCorrection = b1();
    pRespData->serializerLanesEnabled = b1();
    pRespData->framerEnabled = b1();
    pRespData->JTXEnabled = b1();
    pRespData->scramblerEnabled = b1();
    pRespData->serializerAmplitude = b1();
    pRespData->serializerEmphasis = b1();
    pRespData->invertLanePolarity = b1();
    pRespData->enable14Bit = b1();
    pRespData->bypass8b10b = b1();
    pRespData->invertData = b1();
    pRespData->PRBSSelect = b1();
    GET_INT_ARRAY(pRespData->chipUsrPat, CHIP_USR_PAT_CNT, UINT32);
    GET_BYTE_ARRAY(pRespData->testUsrPat, UINT8);
    pRespData->coefAdjPowerMin = b1();
    pRespData->loadCorrectionOnOverload = b1();
    pRespData->loadCorrectionOnRSSIDone = b1();
    pRespData->loadCorrectionOnGainChange = b1();
    for (i = 0; i < TRAINING_ENTRY_COUNT; i++) {
        pRespData->trainingEntry[i].loopGainExp = b1();
        pRespData->trainingEntry[i].numSamplesToAverage = b1();
        pRespData->trainingEntry[i].goFasterLoopGainStep = b1();
        pRespData->trainingEntry[i].goSlowerLoopGainStep = b1();
        pRespData->trainingEntry[i].settlingTime = b2();
        pRespData->trainingEntry[i].allowTableSave = b1();
    }
    pRespData->trkOnAGCMaxGain = b1();
    pRespData->trkOnAGCNoiseLimitedThreshold = b1();
    pRespData->trkOnAGCDecayIntervalCount = b1();
    pRespData->trkOnAGCUnderloadGainStep = b1();
    pRespData->trkOnAGCThresholdEUL = b2();
    pRespData->trkOnAGCThresholdUL = b2();
    pRespData->trkOnAGCThresholdLL = b2();
    pRespData->trkOnAGCThresholdELL = b2();
    pRespData->trkOnEnableAGCFreeze = b1();
    pRespData->trkOnEnableAGCBlockerOutGainChange = b1();
    pRespData->enableAntenna = b1();
    pRespData->currentLimit = b1();
    pRespData->detectionThreshold = b1();
    pRespData->enableFoldback = b1();
    pRespData->enableFoldbackHalfThreshold = b1();
    pRespData->LDOEnableWord = b2();
    pRespData->RFPLLFrequency = b4();
}

static void sxm_parse_nxp_tuner_response_data(SXMModuleReadNxpTunerDataResponse *pRespData, SXMByteBuff *bp) {

    pRespData->status = b1();
    pRespData->freezeAGCAll = b1();
    pRespData->freezeRFAGC = b1();
    pRespData->rFAGCForceGain = b1();
    pRespData->rFAGCMaxGain = b1();
    pRespData->rFAGCFastThreshold = b1();
    pRespData->rFAGCHighThreshold = b1();
    pRespData->rFAGCLowThreshold = b1();
    pRespData->rFAGCDecULWindow = b4();
    pRespData->rFAGCAttOLWindow = b4();
    pRespData->rFAGCFastAttOLWindow = b4();
    pRespData->rFAGCDecULEventRef = b4();
    pRespData->rFAGCAttOLEventRef = b4();
    GET_INT_ARRAY(pRespData->RFAGCFastAttOLEventRef, sizeof(pRespData->RFAGCFastAttOLEventRef) / sizeof(pRespData->RFAGCFastAttOLEventRef[0]), UINT32);
    pRespData->rFAGCAttWinMode = b1();
    pRespData->rFAGCFastAttWinMode = b1();
    pRespData->sBand_rs_rf_point = b1();
    GET_BYTE_ARRAY_1(pRespData->rFAGCFastAttStepSize, sizeof(pRespData->rFAGCFastAttStepSize) / sizeof(pRespData->rFAGCFastAttStepSize[0]), UINT8);
    pRespData->rFAGCFastAttIgnoreFirst = b1();
    pRespData->rFAGCFastAttIgnoreLow = b1();
    pRespData->freezeIFAGC = b1();
    pRespData->iFAGCForceGain = b1();
    pRespData->iFAGCMaxGain = b1();
    pRespData->iFAGCFastThreshold = b1();
    pRespData->iFAGCHighThreshold = b1();
    pRespData->iFAGCLowThreshold = b1();
    pRespData->iFAGCDecULWindow = b4();
    pRespData->iFAGCAttOLWindow = b4();
    pRespData->iFAGCFastAttOLWindow = b4();
    pRespData->iFAGCDecULEventRef = b4();
    pRespData->iFAGCAttOLEventRef = b4();
    GET_INT_ARRAY(pRespData->iFAGCFastAttOLEventRef, sizeof(pRespData->iFAGCFastAttOLEventRef) / sizeof(pRespData->iFAGCFastAttOLEventRef[0]), UINT32);
    pRespData->iFAGCAttWinMode = b1();
    pRespData->iFAGCFastAttWinMode = b1();
    pRespData->sBand_rfb_if_point = b1();
    GET_BYTE_ARRAY_1(pRespData->iFAGCFastAttStepSize, sizeof(pRespData->iFAGCFastAttStepSize) / sizeof(pRespData->iFAGCFastAttStepSize[0]), UINT8);
    pRespData->iFAGCFastAttIgnoreFirst = b1();
    pRespData->iFAGCFastAttIgnoreLow = b1();
    pRespData->if_agc_1dB_comp_off = b1();
    pRespData->fastDecayEnable = b1();
    pRespData->aGCFastThresh = b2();
    pRespData->aGCFastDecULWindow = b4();
    GET_INT_ARRAY(pRespData->aGCFastDecULEventRef, sizeof(pRespData->aGCFastDecULEventRef) / sizeof(pRespData->aGCFastDecULEventRef[0]), UINT32);
    pRespData->aGCFastDecULWinMode = b1();
    pRespData->aGCFastAttStep = b4();
    pRespData->aGCFastAttIgnoreFirst = b1();
    pRespData->aGCFastAttIgnoreLow = b1();
    pRespData->gsc_enable = b1();
    pRespData->gsc_timer = b2();
    pRespData->gsc_step_size = b2();
    pRespData->gsc_50fs_delay = b1();
    pRespData->gsc_2fs_delay = b1();
    pRespData->gsc_1fs_delay = b1();
    pRespData->antEnable = b1();
    pRespData->antOLMode = b1();
    pRespData->antDetMode = b1();
    pRespData->dCXOf1 = b1();
    pRespData->dCXOf2 = b1();
    pRespData->cordic = b4();
    pRespData->iQReset = b1();
}

void sxm_sxi8_update_read_bdcm_tuner_data_response(byte *b, int pl) {
    SXMByteBuff bparse, *bp;

    /* lets skip over header to start with msg payload */
    bp = sxm_bytebuff_init(&bparse, b, pl, SXI8_MSG_PAYLOAD_START_OFFSET);

    LOCK(update);
    moduleReadBroadcomTunerDataResponse.status = b1();
    moduleReadBroadcomTunerDataResponse.RFAGCAttackTime = b2();
    moduleReadBroadcomTunerDataResponse.RFAGCAttackThd = b2();
    moduleReadBroadcomTunerDataResponse.RFAGCAttackStep = b2();
    moduleReadBroadcomTunerDataResponse.RFAGCDecayTime = b2();
    moduleReadBroadcomTunerDataResponse.RFAGCDecayThd = b2();
    moduleReadBroadcomTunerDataResponse.RFAGCDecayStep = b2();
    moduleReadBroadcomTunerDataResponse.RFAGCFastDecayTime = b2();
    moduleReadBroadcomTunerDataResponse.RFAGCFastDecayThd = b2();
    moduleReadBroadcomTunerDataResponse.RFAGCFastDecayStep = b2();
    moduleReadBroadcomTunerDataResponse.RFAGCClipWndTime = b2();
    moduleReadBroadcomTunerDataResponse.RFAGCClipWndThd = b2();
    moduleReadBroadcomTunerDataResponse.RFAGCClipWndStep = b2();
    moduleReadBroadcomTunerDataResponse.RFAGCSlewRate = b2();
    moduleReadBroadcomTunerDataResponse.RFAGCPwrMeasureBW = b2();
    moduleReadBroadcomTunerDataResponse.RFGain = b1();
    moduleReadBroadcomTunerDataResponse.AntModeAoc = b1();
    moduleReadBroadcomTunerDataResponse.AntModeAd = b1();
    moduleReadBroadcomTunerDataResponse.AntOverCurrent = b1();
    moduleReadBroadcomTunerDataResponse.AntDetected = b1();
    moduleReadBroadcomTunerDataResponse.TunerTemperature = b2();
    moduleReadBroadcomTunerDataResponse.ClipCount = b4();

    set_valid_flag(&modResponseFlags, MOD_READ_BDCM_TUNER_DATA_RESPONSE_VALID);
    UNLOCK(update);
}

void sxm_sxi8_update_write_tuner_data_error_response(byte *b, int pl) {
    SXMByteBuff bparse, *bp;

    /* lets skip over header to start with msg payload */
    bp = sxm_bytebuff_init(&bparse, b, pl, SXI8_MSG_PAYLOAD_START_OFFSET);

    LOCK(update);
    moduleWriteTunerDataErrorResponse.errorCode = b1();
    bstring(moduleWriteTunerDataErrorResponse.errortext);

    set_valid_flag(&modResponseFlags, MOD_WRITE_TUNER_DATA_ERROR_RESPONSE_VALID);
    UNLOCK(update);
}

void sxm_sxi8_update_tuner_command_response(byte *b, int pl) {
    SXMByteBuff bparse, *bp;

    /* lets skip over header to start with msg payload */
    bp = sxm_bytebuff_init(&bparse, b, pl, SXI8_MSG_PAYLOAD_START_OFFSET);

    LOCK(update);

    moduleTunerCommandResponse.status = b1();
    moduleTunerCommandResponse.commandStatus = b1();
    moduleTunerCommandResponse.data = b1();

    set_valid_flag(&modResponseFlags, MOD_TUNER_COMMAND_RESPONSE_VALID);
    UNLOCK(update);
}

void sxm_sxi8_update_tunnel_response(byte *b, int pl) {
    SXMByteBuff bparse, *bp;

    /* lets skip over header to start with msg payload */
    bp = sxm_bytebuff_init(&bparse, b, pl, SXI8_MSG_PAYLOAD_START_OFFSET);

    LOCK(update);

    moduleTunnelResponse.responseStatus = b1();

    set_valid_flag(&modResponseFlags, MOD_TUNNEL_RESPONSE_VALID);
    UNLOCK(update);
}

void sxm_sxi8_update_adi_tuner_calibration_response(byte *b, int pl) {
    SXMByteBuff bparse, *bp;

    /* lets skip over header to start with msg payload */
    bp = sxm_bytebuff_init(&bparse, b, pl, SXI8_MSG_PAYLOAD_START_OFFSET);

    LOCK(update);

    moduleAdiTunerCalibrationResponse.responseStatus = b1();

    set_valid_flag(&modResponseFlags, MOD_ADI_TUNER_CALIBRATION_RESPONSE_VALID);
    UNLOCK(update);
}

void sxm_sxi8_update_broadcom_tuner_calibration_response(byte *b, int pl) {
    SXMByteBuff bparse, *bp;

    /* lets skip over header to start with msg payload */
    bp = sxm_bytebuff_init(&bparse, b, pl, SXI8_MSG_PAYLOAD_START_OFFSET);

    LOCK(update);

    moduleBroadcomTunerCalibrationResponse.responseStatus = b1();

    set_valid_flag(&modResponseFlags, MOD_BROADCOM_TUNER_CALIBRATION_RESPONSE_VALID);
    UNLOCK(update);
}

void sxm_sxi8_update_nxp_tuner_calibration_response(byte *b, int pl) {
    SXMByteBuff bparse, *bp;

    /* lets skip over header to start with msg payload */
    bp = sxm_bytebuff_init(&bparse, b, pl, SXI8_MSG_PAYLOAD_START_OFFSET);

    LOCK(update);

    moduleNxpTunerCalibrationResponse.responseStatus = b1();
    moduleNxpTunerCalibrationResponse.temperature = (INT16)b2();
    moduleNxpTunerCalibrationResponse.initialFreqOffset = (INT16)b2();
    moduleNxpTunerCalibrationResponse.initialDCXOOffset = (INT16)b2();
    moduleNxpTunerCalibrationResponse.initialCordicOffset = (INT16)b2();
    moduleNxpTunerCalibrationResponse.DCXOCtrlCalInit = (UINT16)b2();
    GET_INT_ARRAY(moduleNxpTunerCalibrationResponse.polynomialParam, NXP_PLYNOMIAL_PARAM_SIZE, INT32);
    GET_WORD_ARRAY(moduleNxpTunerCalibrationResponse.figureOfMerit, NXP_FIGURE_OF_MERIT_SIZE, UINT16);
    GET_WORD_ARRAY(moduleNxpTunerCalibrationResponse.cordicError, NXP_CORDIC_ERROR_SIZE, INT16);
    GET_INT_ARRAY(moduleNxpTunerCalibrationResponse.frequencyOffset, NXP_FREQ_OFFSET_SIZE, INT32);
    moduleNxpTunerCalibrationResponse.cordicSweepStatus = b1();

    set_valid_flag(&modResponseFlags, MOD_NXP_TUNER_CALIBRATION_RESPONSE_VALID);
    UNLOCK(update);
}

void sxm_sxi8_update_gpio_control_response(byte *b, int pl) {
    SXMByteBuff bparse, *bp;

    /* lets skip over header to start with msg payload */
    bp = sxm_bytebuff_init(&bparse, b, pl, SXI8_MSG_PAYLOAD_START_OFFSET);

    LOCK(update);

    moduleGpioControlResponse.status = b1();

    set_valid_flag(&modResponseFlags, MOD_GPIO_CONTROL_RESPONSE_VALID);
    UNLOCK(update);
}

void sxm_sxi8_update_set_operating_mode_response(byte *b, int pl) {
    SXMByteBuff bparse, *bp;

    /* lets skip over header to start with msg payload */
    bp = sxm_bytebuff_init(&bparse, b, pl, SXI8_MSG_PAYLOAD_START_OFFSET);

    LOCK(update);

    moduleSetOperatingModeResponse.status = b1();

    set_valid_flag(&modResponseFlags, MOD_SET_OPERATING_MODE_RESPONSE_VALID);
    UNLOCK(update);
}

void sxm_sxi8_update_uart1_control_response(byte *b, int pl) {
    SXMByteBuff bparse, *bp;

    /* lets skip over header to start with msg payload */
    bp = sxm_bytebuff_init(&bparse, b, pl, SXI8_MSG_PAYLOAD_START_OFFSET);

    LOCK(update);

    moduleUart1ControlResponse.status = b1();

    set_valid_flag(&modResponseFlags, MOD_UART1_CONTROL_RESPONSE_VALID);
    UNLOCK(update);
}

void sxm_sxi8_update_ddr3_test_control_response(byte *b, int pl) {
    SXMByteBuff bparse, *bp;

    /* lets skip over header to start with msg payload */
    bp = sxm_bytebuff_init(&bparse, b, pl, SXI8_MSG_PAYLOAD_START_OFFSET);

    LOCK(update);

    moduleDdr3TestControlResponse.status = b1();
    moduleDdr3TestControlResponse.numLoops = b1();
    GET_WORD_ARRAY(moduleDdr3TestControlResponse.errors, (sizeof(moduleDdr3TestControlResponse.errors) / sizeof(moduleDdr3TestControlResponse.errors[0])), UINT16);

    set_valid_flag(&modResponseFlags, MOD_DDR3_TEST_CONTROL_RESPONSE_VALID);
    UNLOCK(update);
}

void sxm_sxi8_update_shadow_ram_response(byte *b, int pl) {
    SXMByteBuff bparse, *bp;

    /* lets skip over header to start with msg payload */
    bp = sxm_bytebuff_init(&bparse, b, pl, SXI8_MSG_PAYLOAD_START_OFFSET);

    LOCK(update);
    GET_BYTE_ARRAY_1(moduleShadowRamResponse.shadowRamData, (sizeof(moduleShadowRamResponse.shadowRamData) / sizeof(moduleShadowRamResponse.shadowRamData[0])), UINT8);
    set_valid_flag(&modResponseFlags, MOD_SHADOW_RAM_RESPONSE_VALID);
    UNLOCK(update);
}

void sxm_sxi8_update_shadow_ram_error_response(byte *b, int pl) {
    SXMByteBuff bparse, *bp;

    /* lets skip over header to start with msg payload */
    bp = sxm_bytebuff_init(&bparse, b, pl, SXI8_MSG_PAYLOAD_START_OFFSET);

    LOCK(update);
    moduleShadowRamErrorResponse.errorCode = b1();
    bstring(moduleShadowRamErrorResponse.errortext);

    set_valid_flag(&modResponseFlags, MOD_SHADOW_RAM_ERROR_RESPONSE_VALID);
    UNLOCK(update);
}

void sxm_sxi8_update_maintenance_status_response(byte *b, int pl) {
    SXMByteBuff bparse, *bp;

    /* lets skip over header to start with msg payload */
    bp = sxm_bytebuff_init(&bparse, b, pl, SXI8_MSG_PAYLOAD_START_OFFSET);

    LOCK(update);
    moduleMaintenanceStatusResponse.maxTemp = b1();
    moduleMaintenanceStatusResponse.numOverTemps = b4();
    moduleMaintenanceStatusResponse.YearOfLastOverTemp = b1();
    moduleMaintenanceStatusResponse.MonthOfLastOverTemp = b1();
    moduleMaintenanceStatusResponse.DayOfLastOverTemp = b1();
    moduleMaintenanceStatusResponse.HourOfLastOverTemp = b1();
    moduleMaintenanceStatusResponse.MinuteOfLastOverTemp = b1();
    moduleMaintenanceStatusResponse.NVMRewrites = b4();
    GET_INT_ARRAY(moduleMaintenanceStatusResponse.NVMRewriteTrigger, MAX_NVM_REWRITE_TRIGGERS, UINT32);
    moduleMaintenanceStatusResponse.SerialFlashProductID = b4();
    GET_INT_ARRAY(moduleMaintenanceStatusResponse.SFDPHeader, SFDP_HEADER_SIZE, UINT32);
    GET_INT_ARRAY(moduleMaintenanceStatusResponse.SFDPParamHeader, SFDP_PARAM_HEADER_SIZE, UINT32);
    GET_INT_ARRAY(moduleMaintenanceStatusResponse.SFDPParamTable, SFDP_PARAM_TABLE_SIZE, UINT32);
    set_valid_flag(&modResponseFlags, MOD_MAINTENANCE_STATUS_RESPONSE_VALID);
    UNLOCK(update);
}

void sxm_sxi8_update_debug_command_response(byte *b, int pl) {

    SXMByteBuff bparse, *bp;

    /* lets skip over header to start with msg payload */
    bp = sxm_bytebuff_init(&bparse, b, pl, SXI8_MSG_PAYLOAD_START_OFFSET);

    LOCK(update);
    moduleDebugCommandResponse.status = b1();
    moduleDebugCommandResponse.commandStatus = b1();
    set_valid_flag(&modResponseFlags, MOD_DEBUG_COMMAND_RESPONSE_VALID);
    UNLOCK(update);
}


void sxm_sxi8_update_ad_control_error_response(byte *b, int pl) {
    SXMByteBuff bparse, *bp;

    /* lets skip over header to start with msg payload */
    bp = sxm_bytebuff_init(&bparse, b, pl, SXI8_MSG_PAYLOAD_START_OFFSET);

    LOCK(update);
    moduleAdControlErrorResponse.errorCode = b1();
    bstring(moduleAdControlErrorResponse.errortext);

    set_valid_flag(&modResponseFlags, MOD_AD_CONTROL_ERROR_RESPONSE_VALID);
    UNLOCK(update);
}

/**************************************************************************/
/***************** FROM MODULE DISPATCH MESSAGE PROCESSING  ***************/
/**************************************************************************/

void sxm_sxi8_update_bic_data_packet_dispatch(byte *b, int pl) {
    SXMByteBuff bparse, *bp;
    UINT8 layer_i;
    UINT16 NumBytes, data_i;
    UINT32 mfc;

    /* lets skip over header to start with msg payload */
    bp = sxm_bytebuff_init(&bparse, b, pl, SXI8_MSG_PAYLOAD_START_OFFSET);

    LOCK(update);
    /* the layer  could be highband base or highband overlay or lowband base or lowband over layer */
    layer_i = b1();
    mfc = b4();
    NumBytes = b2();

    /* safety check on the layer  */
    if ((layer_i < SXM_ARCH_NUM_LAYER) && (NumBytes <= BIC_DATA_PACKET_CNT)) {

        moduleBicDataPacketDispatch[layer_i].layer = layer_i;
        moduleBicDataPacketDispatch[layer_i].mfc = mfc;
        moduleBicDataPacketDispatch[layer_i].NumBytes = NumBytes;

        /* get the data  */
        for (data_i = 0; data_i < NumBytes; data_i++) {
            moduleBicDataPacketDispatch[layer_i].data[data_i] = b1();
        }

        /* set the vaild flag */
        if (layer_i == HIGH_BAND_BASE_LAYER) {
            set_valid_flag(&modDispatchFlags, MOD_BIC_DATA_PACKET_DISPATCH_HB_BASE_VALID);
        } else if (layer_i == HIGH_BAND_OVERLAY) {
            set_valid_flag(&modDispatchFlags, MOD_BIC_DATA_PACKET_DISPATCH_HB_OVERLAY_VALID);
        } else if (layer_i == LOW_BAND_BASE_LAYER) {
            set_valid_flag(&modDispatchFlags, MOD_BIC_DATA_PACKET_DISPATCH_LB_BASE_VALID);
        } else {
            set_valid_flag(&modDispatchFlags, MOD_BIC_DATA_PACKET_DISPATCH_LB_OVERLAY_VALID);
        }
    }

    UNLOCK(update);
}

void sxm_sxi8_update_spi_status_dispatch(byte *b, int pl) {
    SXMByteBuff bparse, *bp;

    /* lets skip over header to start with msg payload */
    bp = sxm_bytebuff_init(&bparse, b, pl, SXI8_MSG_PAYLOAD_START_OFFSET);

    LOCK(update);
    moduleSpiStatusDispatch.configStatus = b1();
    moduleSpiStatusDispatch.attemptedWrites = b4();
    moduleSpiStatusDispatch.successfulWrites = b4();
    moduleSpiStatusDispatch.failedWrites = b4();
    moduleSpiStatusDispatch.attemptedReads = b4();
    moduleSpiStatusDispatch.successfulReads = b4();
    moduleSpiStatusDispatch.failedReads = b4();
    moduleSpiStatusDispatch.inProgressErrors = b4();
    moduleSpiStatusDispatch.maxWriteTime = b4();
    moduleSpiStatusDispatch.maxReadTime = b4();

    set_valid_flag(&modDispatchFlags, MOD_SPI_STATUS_DISPATCH_VALID);

    UNLOCK(update);
}

void sxm_sxi8_update_tunnel_from_other_dev_dispatch(byte *b, int pl) {

    SXMByteBuff bparse, *bp;
    UINT16 payloadNum, payload_i;

    /* lets skip over header to start with msg payload */
    bp = sxm_bytebuff_init(&bparse, b, pl, SXI8_MSG_PAYLOAD_START_OFFSET);

    LOCK(update);

    /* get the payload size */
    payloadNum = (UINT16)(pl - SXI8_MSG_PAYLOAD_START_OFFSET);

    /* safety check on the data size */
    if ((payloadNum > 0) && (payloadNum <= TUNNEL_PAYLOAD_CNT)) {

        for (payload_i = 0; payload_i < payloadNum; payload_i++) {
            moduleTunnelDispatch.payload[payload_i] = b1();
        }

        set_valid_flag(&modDispatchFlags, MOD_TUNNEL_DISPATCH_VALID);
    }

    UNLOCK(update);
}

void sxm_sxi8_update_time_dispatch(byte *b, int pl) {
    SXMByteBuff bparse, *bp;

    /* lets skip over header to start with msg payload */
    bp = sxm_bytebuff_init(&bparse, b, pl, SXI8_MSG_PAYLOAD_START_OFFSET);

    LOCK(update);

    /* update local SXi8 time object */
    moduleTimeDispatch.minute = b1();
    moduleTimeDispatch.hour = b1();
    moduleTimeDispatch.day = b1();
    moduleTimeDispatch.month = b1();
    moduleTimeDispatch.year = b1();

    /* update report object */
    sxmtime.year = (ushort)(2000U + moduleTimeDispatch.year);
    sxmtime.mon = moduleTimeDispatch.month;
    sxmtime.day = moduleTimeDispatch.day;
    sxmtime.hour = moduleTimeDispatch.hour;
    sxmtime.min = moduleTimeDispatch.minute;
    sxmtime.sec = 0;

    dvalid |= BIT(11);

    set_valid_flag(&modDispatchFlags, MOD_TIME_DISPATCH_VALID);
    UNLOCK(update);

    sxm_lli_time_update(&sxmtime);
}

void sxm_sxi8_update_system_status_dispatch(byte *b, int pl) {
    SXMByteBuff bparse, *bp;
    MOD_TEMPERATURE_STATUS prevModTempStatus = mod_temp_status.modTempStatus;

    /* lets skip over header to start with msg payload */
    bp = sxm_bytebuff_init(&bparse, b, pl, SXI8_MSG_PAYLOAD_START_OFFSET);

    LOCK(update);
    moduleSystemStatusDispatch.summaryStatus = b1();
    moduleSystemStatusDispatch.scannableUnplayedTracks = b2();
    moduleSystemStatusDispatch.tuneMixStatus = b2();
    set_valid_flag(&modDispatchFlags, MOD_SYSTEM_STATUS_DISPATCH_VALID);

    /* signal update report object */
    /* update the signal quality audio present bit, antenna status, and number of bars */
    sxm_signal.bars = ((moduleSystemStatusDispatch.summaryStatus & (UINT8)(NUM_BARS_BIT_MASK)) >> NUM_BARS_BIT_SHIFT);
    sxm_signal.antenna = ((moduleSystemStatusDispatch.summaryStatus & ANTENNA_STATUS_BIT_MASK) >> ANTENNA_STATUS_BIT_SHIFT);
    sxm_signal.audio_presence = ((moduleSystemStatusDispatch.summaryStatus & AUDIO_PRESENT_BIT_MASK) >> AUDIO_PRESENT_BIT_SHIFT);
    sxm_signal.valid |= BIT(SIGNAL_STATUS_BARS_ANTENNA_VALID_BIT);
    sxm_signal.valid |= BIT(AUDIO_PRESENCE_VALID_BIT);
    dvalid |= BIT(9);


    /* update module temperature status object */
    if (ISBITSET(moduleSystemStatusDispatch.summaryStatus, HI_TEMP_BIT)) {
        mod_temp_status.modTempStatus = MOD_TEMP_ABOVE_WARNING_TRESHOLD;
    } else {
        mod_temp_status.modTempStatus = MOD_TEMP_BELOW_WARNING_TRESHOLD;
    }
    
    /* did temperature reading change? */
    if (prevModTempStatus != mod_temp_status.modTempStatus) {
        mod_temp_status.tempReadingChanged = TRUE;
    } else {
        mod_temp_status.tempReadingChanged = FALSE;
    }

    dvalid |= BIT(12);

    UNLOCK(update);
}

void sxm_sxi8_update_subscription_status_dispatch(byte *b, int pl) {
    SXMByteBuff bparse, *bp;
    MOD_CAPFWOP_STATUS prevModCapFwOpStatus = cap_fwop_status.modCapFwOpStatus;

    /* lets skip over header to start with msg payload */
    bp = sxm_bytebuff_init(&bparse, b, pl, SXI8_MSG_PAYLOAD_START_OFFSET);

    LOCK(update);
    moduleSubscriptionStatusDispatch.status = b1();
    moduleSubscriptionStatusDispatch.subscriptionStatus = b1();
    moduleSubscriptionStatusDispatch.FCADSVersion = b4();

    set_valid_flag(&modDispatchFlags, MOD_SUBSCRIPTION_STATUS_DISPATCH_VALID);


    /* update cap fw operation object */
    if (ISBITSET(moduleSubscriptionStatusDispatch.subscriptionStatus, CAPFW_OP_BIT)) {
        cap_fwop_status.modCapFwOpStatus = MOD_CAPFW_INOPERABLE;
    } else {
        cap_fwop_status.modCapFwOpStatus = MOD_CAPFW_OPERABLE;
    }
    
    /* did the module CAP FW Operation status changed ? */
    if (prevModCapFwOpStatus != cap_fwop_status.modCapFwOpStatus) {
        cap_fwop_status.capFwOpStatusChanged = TRUE;
    } else {
        cap_fwop_status.capFwOpStatusChanged = FALSE;
    }

    dvalid |= BIT(19);

    UNLOCK(update);
    
}

void sxm_sxi8_update_event_report_dispatch(byte *b, int pl) {
    SXMByteBuff bparse, *bp;

    /* lets skip over header to start with msg payload */
    bp = sxm_bytebuff_init(&bparse, b, pl, SXI8_MSG_PAYLOAD_START_OFFSET);

    LOCK(update);
    moduleEventReportDispatch.eventType = b1();
    moduleEventReportDispatch.eventTime = b4();
    bstring(moduleEventReportDispatch.eventText);
    set_valid_flag(&modDispatchFlags, MOD_EVENT_REPORT_DISPATCH_VALID);

    event.eventType = moduleEventReportDispatch.eventType;
    event.eventTime = moduleEventReportDispatch.eventTime;
    memcpy(event.eventText, moduleEventReportDispatch.eventText, EVENT_TEXT_SIZE_BYTES);
    dvalid |= BIT(2);

    UNLOCK(update);
}

void sxm_sxi8_update_messaging_status_dispatch(byte *b, int pl) {
    SXMByteBuff bparse, *bp;

    /* lets skip over header to start with msg payload */
    bp = sxm_bytebuff_init(&bparse, b, pl, SXI8_MSG_PAYLOAD_START_OFFSET);

    LOCK(update);
    moduleMessagingStatusDispatch.numBytesRcvd = b4();
    moduleMessagingStatusDispatch.numBytesTxtd = b4();
    moduleMessagingStatusDispatch.numMsgRcvd = b4();
    moduleMessagingStatusDispatch.numMsgTxtd = b4();
    moduleMessagingStatusDispatch.dispatchTimeouts = b4();
    moduleMessagingStatusDispatch.dataPacketsDropped = b4();
    moduleMessagingStatusDispatch.numStrayBytes = b4();
    moduleMessagingStatusDispatch.numNonsequentrialTransctionsID = b4();
    moduleMessagingStatusDispatch.mumIgnoredMsgs = b4();
    moduleMessagingStatusDispatch.dataPacketsProcessed = b4();
    moduleMessagingStatusDispatch.corruptedDataPackets = b4();
    moduleMessagingStatusDispatch.dataPacketsLost = b4();
    moduleMessagingStatusDispatch.lowPriorityBumps = b4();
    moduleMessagingStatusDispatch.dataPacketTimeouts = b4();
    moduleMessagingStatusDispatch.invalidDSMTs = b4();
    moduleMessagingStatusDispatch.mRefEntriesNotFound = b4();
    moduleMessagingStatusDispatch.dsmtVersion = b2();
    set_valid_flag(&modDispatchFlags, MOD_MESSAGING_STATUS_DISPATCH_VALID);
    UNLOCK(update);
}

void sxm_sxi8_update_antenna_aiming_dispatch(byte *b, int pl) {
    SXMByteBuff bparse, *bp;

    /* lets skip over header to start with msg payload */
    bp = sxm_bytebuff_init(&bparse, b, pl, SXI8_MSG_PAYLOAD_START_OFFSET);

    LOCK(update);
    moduleAntennaAimingDispatch.HbSignalStrength = b1();
    moduleAntennaAimingDispatch.Reserved0 = b1();
    moduleAntennaAimingDispatch.LbSignalStrength = b1();
    moduleAntennaAimingDispatch.Reserved1 = b1();

    set_valid_flag(&modDispatchFlags, MOD_ANTENNA_AIMING_DISPATCH_VALID);

    /* signal update report object */
    sxm_signal.HbAim1 = moduleAntennaAimingDispatch.HbSignalStrength;
    sxm_signal.LbAim1 = moduleAntennaAimingDispatch.LbSignalStrength;


    sxm_signal.valid |= BIT(ANTENNA_AIMING_VALID_BIT);
    dvalid |= BIT(9);

    UNLOCK(update);
}

void sxm_sxi8_update_signal_status_summary_dispatch(byte *b, int pl) {
    SXMByteBuff bparse, *bp;

    /* lets skip over header to start with msg payload */
    bp = sxm_bytebuff_init(&bparse, b, pl, SXI8_MSG_PAYLOAD_START_OFFSET);

    LOCK(update);

    moduleSignalStatusSummaryDispatch.tunerStatus = b1();
    moduleSignalStatusSummaryDispatch.referenceFreqOffset = (INT16)b2();
    moduleSignalStatusSummaryDispatch.rSSI = (INT16)b2();
    moduleSignalStatusSummaryDispatch.hBSignalStrength = b1();
    moduleSignalStatusSummaryDispatch.hBLockStatusA = b1();
    moduleSignalStatusSummaryDispatch.hBLockStatusB = b1();
    moduleSignalStatusSummaryDispatch.hBOLockStatus = b1();
    moduleSignalStatusSummaryDispatch.hBbERSat1A = b2();
    moduleSignalStatusSummaryDispatch.hBbERSat2A = b2();
    moduleSignalStatusSummaryDispatch.hBbERTerrA = b2();
    moduleSignalStatusSummaryDispatch.hBbERSat1B = b2();
    moduleSignalStatusSummaryDispatch.hBbERSat2B = b2();
    moduleSignalStatusSummaryDispatch.hBbERTerrB = b2();
    moduleSignalStatusSummaryDispatch.hBOBERSat1A = b2();
    moduleSignalStatusSummaryDispatch.hBOBERSat2A = b2();
    moduleSignalStatusSummaryDispatch.hBOBERTerrA = b2();
    moduleSignalStatusSummaryDispatch.hBOBERSat1B = b2();
    moduleSignalStatusSummaryDispatch.hBOBERSat2B = b2();
    moduleSignalStatusSummaryDispatch.hBOBERTerrB = b2();
    moduleSignalStatusSummaryDispatch.hBCNSat1A = b1();
    moduleSignalStatusSummaryDispatch.hBCNSat2A = b1();
    moduleSignalStatusSummaryDispatch.hBCNTerrA = b1();
    moduleSignalStatusSummaryDispatch.hBCNSat1B = b1();
    moduleSignalStatusSummaryDispatch.hBCNSat2B = b1();
    moduleSignalStatusSummaryDispatch.hBCNTerrB = b1();
    moduleSignalStatusSummaryDispatch.hBRSWordErrorRate = b2();
    moduleSignalStatusSummaryDispatch.hBRSWordErrorRateA = b2();
    moduleSignalStatusSummaryDispatch.hBRSWordErrorRateSatA = b2();
    moduleSignalStatusSummaryDispatch.hBRSWordErrorRateTerrA = b2();
    moduleSignalStatusSummaryDispatch.hBRSWordErrorRateB = b2();
    moduleSignalStatusSummaryDispatch.hBRSWordErrorRateSatB = b2();
    moduleSignalStatusSummaryDispatch.hBRSWordErrorRateTerrB = b2();
    moduleSignalStatusSummaryDispatch.hBTurboWordErrorRatePipe0A = b2();
    moduleSignalStatusSummaryDispatch.hBTurboWordErrorRatePipe1A = b2();
    moduleSignalStatusSummaryDispatch.hBTurboWordErrorRatePipe2A = b2();
    moduleSignalStatusSummaryDispatch.hBTurboWordErrorRatePipe3A = b2();
    moduleSignalStatusSummaryDispatch.hBTurboWordErrorRatePipe0B = b2();
    moduleSignalStatusSummaryDispatch.hBTurboWordErrorRatePipe1B = b2();
    moduleSignalStatusSummaryDispatch.hBTurboWordErrorRatePipe2B = b2();
    moduleSignalStatusSummaryDispatch.hBTurboWordErrorRatePipe3B = b2();
    moduleSignalStatusSummaryDispatch.lBSignalStrength = b1();
    moduleSignalStatusSummaryDispatch.lBLockStatus = b1();
    moduleSignalStatusSummaryDispatch.lBOLockStatus = b1();
    moduleSignalStatusSummaryDispatch.lBBERSat1 = b2();
    moduleSignalStatusSummaryDispatch.lBBERSat2 = b2();
    moduleSignalStatusSummaryDispatch.lBBERTerr = b2();
    moduleSignalStatusSummaryDispatch.lBOBERPipe = b2();
    moduleSignalStatusSummaryDispatch.lBCNSat1 = b1();
    moduleSignalStatusSummaryDispatch.lBCNSat2 = b1();
    moduleSignalStatusSummaryDispatch.lBCNTerr = b1();
    moduleSignalStatusSummaryDispatch.lBRSWordErrorRate = b2();
    moduleSignalStatusSummaryDispatch.lBTurboWordErrorRatePipe0 = b2();
    moduleSignalStatusSummaryDispatch.lBTurboWordErrorRatePipe1 = b2();
    moduleSignalStatusSummaryDispatch.lBTurboWordErrorRatePipe2 = b2();
    moduleSignalStatusSummaryDispatch.lBTurboWordErrorRatePipe3 = b2();

    set_valid_flag(&modDispatchFlags, MOD_SIGNAL_STATUS_SUMMARY_DISPATCH_VALID);
    UNLOCK(update);
}

void sxm_sxi8_update_hb_signal_quality_dispatch(byte *b, int pl) {
    SXMByteBuff bparse, *bp;

    /* lets skip over header to start with msg payload */
    bp = sxm_bytebuff_init(&bparse, b, pl, SXI8_MSG_PAYLOAD_START_OFFSET);

    LOCK(update);
    moduleHighBandSignalQualityDispatch.mfc = b4();
    moduleHighBandSignalQualityDispatch.signalStrength = b1();
    moduleHighBandSignalQualityDispatch.tunerStatus = b1();
    moduleHighBandSignalQualityDispatch.rFAGCBackoff = b1();
    moduleHighBandSignalQualityDispatch.iFAGCBackoff = b1();
    moduleHighBandSignalQualityDispatch.lockStatusA = b1();
    moduleHighBandSignalQualityDispatch.lockStatusB = b1();
    moduleHighBandSignalQualityDispatch.oLockStatus = b1();
    moduleHighBandSignalQualityDispatch.berSat1A = b2();
    moduleHighBandSignalQualityDispatch.berSat2A = b2();
    moduleHighBandSignalQualityDispatch.berTerrA = b2();
    moduleHighBandSignalQualityDispatch.berSat1B = b2();
    moduleHighBandSignalQualityDispatch.berSat2B = b2();
    moduleHighBandSignalQualityDispatch.berTerrB = b2();
    moduleHighBandSignalQualityDispatch.oberSat1A = b2();
    moduleHighBandSignalQualityDispatch.oberSat2A = b2();
    moduleHighBandSignalQualityDispatch.oberTerrA = b2();
    moduleHighBandSignalQualityDispatch.oberSat1B = b2();
    moduleHighBandSignalQualityDispatch.oberSat2B = b2();
    moduleHighBandSignalQualityDispatch.oberTerrB = b2();
    moduleHighBandSignalQualityDispatch.cnSat1A = b1();
    moduleHighBandSignalQualityDispatch.cnSat2A = b1();
    moduleHighBandSignalQualityDispatch.cnTerrA = b1();
    moduleHighBandSignalQualityDispatch.cnSat1B = b1();
    moduleHighBandSignalQualityDispatch.cnSat2B = b1();
    moduleHighBandSignalQualityDispatch.cnTerrB = b1();
    moduleHighBandSignalQualityDispatch.rSWordErrorRate = b2();
    moduleHighBandSignalQualityDispatch.rSWordErrorRateA = b2();
    moduleHighBandSignalQualityDispatch.rSWordErrorRateSatA = b2();
    moduleHighBandSignalQualityDispatch.rSWordErrorRateTerrA = b2();
    moduleHighBandSignalQualityDispatch.rSCorrWordRateSatA = b2();
    moduleHighBandSignalQualityDispatch.rSCorrWordRateTerrA = b2();
    moduleHighBandSignalQualityDispatch.rSWordErrorRateB = b2();
    moduleHighBandSignalQualityDispatch.rSWordErrorRateSatB = b2();
    moduleHighBandSignalQualityDispatch.rSWordErrorRateTerrB = b2();
    moduleHighBandSignalQualityDispatch.rSCorrWordRateSatB = b2();
    moduleHighBandSignalQualityDispatch.rSCorrWordRateTerrB = b2();
    moduleHighBandSignalQualityDispatch.turboWordErrorRatePipe0A = b2();
    moduleHighBandSignalQualityDispatch.turboWordErrorRatePipe1A = b2();
    moduleHighBandSignalQualityDispatch.turboWordErrorRatePipe2A = b2();
    moduleHighBandSignalQualityDispatch.turboWordErrorRatePipe3A = b2();
    moduleHighBandSignalQualityDispatch.turboWordErrorRatePipe0B = b2();
    moduleHighBandSignalQualityDispatch.turboWordErrorRatePipe1B = b2();
    moduleHighBandSignalQualityDispatch.turboWordErrorRatePipe2B = b2();
    moduleHighBandSignalQualityDispatch.turboWordErrorRatePipe3B = b2();
    moduleHighBandSignalQualityDispatch.referenceFreqOffset = (INT16)b2();
    moduleHighBandSignalQualityDispatch.rssi = (INT16)b2();
    moduleHighBandSignalQualityDispatch.demodFreqSat1A = (INT16)b2();
    moduleHighBandSignalQualityDispatch.demodFreqSat2A = (INT16)b2();
    moduleHighBandSignalQualityDispatch.demodFreqTerrA = (INT16)b2();
    moduleHighBandSignalQualityDispatch.demodFreqSat1B = (INT16)b2();
    moduleHighBandSignalQualityDispatch.demodFreqSat2B = (INT16)b2();
    moduleHighBandSignalQualityDispatch.demodFreqTerrB = (INT16)b2();
    moduleHighBandSignalQualityDispatch.activeDemod = b1();
    set_valid_flag(&modDispatchFlags, MOD_HB_SIGNAL_QUALITY_DISPATCH_VALID);

    /* signal update report object */
    /* For phase I: the signal reporting object will report all parameters present in the
    high band signal quality dispatch. This may change.  Therefore, the decision is to have a
    SXMModuleLowBandSignalQualityDispatch structure and SXMSignal structure which are identical simultaneous in
    memory for now.  Later the number of parameters reported in SXMSignal can be reduced or increased */
    sxm_signal.highband_quality.mfc = moduleHighBandSignalQualityDispatch.mfc;
    sxm_signal.highband_quality.signalStrength = moduleHighBandSignalQualityDispatch.signalStrength;
    sxm_signal.highband_quality.tunerStatus = moduleHighBandSignalQualityDispatch.tunerStatus;
    sxm_signal.highband_quality.rFAGCBackoff = moduleHighBandSignalQualityDispatch.rFAGCBackoff;
    sxm_signal.highband_quality.iFAGCBackoff = moduleHighBandSignalQualityDispatch.iFAGCBackoff;
    sxm_signal.highband_quality.lockStatusA = moduleHighBandSignalQualityDispatch.lockStatusA;
    sxm_signal.highband_quality.lockStatusB = moduleHighBandSignalQualityDispatch.lockStatusB;
    sxm_signal.highband_quality.oLockStatus = moduleHighBandSignalQualityDispatch.oLockStatus;
    sxm_signal.highband_quality.berSat1A = moduleHighBandSignalQualityDispatch.berSat1A;
    sxm_signal.highband_quality.berSat2A = moduleHighBandSignalQualityDispatch.berSat2A;
    sxm_signal.highband_quality.berTerrA = moduleHighBandSignalQualityDispatch.berTerrA;
    sxm_signal.highband_quality.berSat1B = moduleHighBandSignalQualityDispatch.berSat1B;
    sxm_signal.highband_quality.berSat2B = moduleHighBandSignalQualityDispatch.berSat2B;
    sxm_signal.highband_quality.berTerrB = moduleHighBandSignalQualityDispatch.berTerrB;
    sxm_signal.highband_quality.oberSat1A = moduleHighBandSignalQualityDispatch.oberSat1A;
    sxm_signal.highband_quality.oberSat2A = moduleHighBandSignalQualityDispatch.oberSat2A;
    sxm_signal.highband_quality.oberTerrA = moduleHighBandSignalQualityDispatch.oberTerrA;
    sxm_signal.highband_quality.oberSat1B = moduleHighBandSignalQualityDispatch.oberSat1B;
    sxm_signal.highband_quality.oberSat2B = moduleHighBandSignalQualityDispatch.oberSat2B;
    sxm_signal.highband_quality.oberTerrB = moduleHighBandSignalQualityDispatch.oberTerrB;
    sxm_signal.highband_quality.cnSat1A = moduleHighBandSignalQualityDispatch.cnSat1A;
    sxm_signal.highband_quality.cnSat2A = moduleHighBandSignalQualityDispatch.cnSat2A;
    sxm_signal.highband_quality.cnTerrA = moduleHighBandSignalQualityDispatch.cnTerrA;
    sxm_signal.highband_quality.cnSat1B = moduleHighBandSignalQualityDispatch.cnSat1B;
    sxm_signal.highband_quality.cnSat2B = moduleHighBandSignalQualityDispatch.cnSat2B;
    sxm_signal.highband_quality.cnTerrB = moduleHighBandSignalQualityDispatch.cnTerrB;
    sxm_signal.highband_quality.rSWordErrorRate = moduleHighBandSignalQualityDispatch.rSWordErrorRate;
    sxm_signal.highband_quality.rSWordErrorRateA = moduleHighBandSignalQualityDispatch.rSWordErrorRateA;
    sxm_signal.highband_quality.rSWordErrorRateSatA = moduleHighBandSignalQualityDispatch.rSWordErrorRateSatA;
    sxm_signal.highband_quality.rSWordErrorRateTerrA = moduleHighBandSignalQualityDispatch.rSWordErrorRateTerrA;
    sxm_signal.highband_quality.rSCorrWordRateSatA = moduleHighBandSignalQualityDispatch.rSCorrWordRateSatA;
    sxm_signal.highband_quality.rSCorrWordRateTerrA = moduleHighBandSignalQualityDispatch.rSCorrWordRateTerrA;
    sxm_signal.highband_quality.rSWordErrorRateB = moduleHighBandSignalQualityDispatch.rSWordErrorRateB;
    sxm_signal.highband_quality.rSWordErrorRateSatB = moduleHighBandSignalQualityDispatch.rSWordErrorRateSatB;
    sxm_signal.highband_quality.rSWordErrorRateTerrB = moduleHighBandSignalQualityDispatch.rSWordErrorRateTerrB;
    sxm_signal.highband_quality.rSCorrWordRateSatB = moduleHighBandSignalQualityDispatch.rSCorrWordRateSatB;
    sxm_signal.highband_quality.rSCorrWordRateTerrB = moduleHighBandSignalQualityDispatch.rSCorrWordRateTerrB;
    sxm_signal.highband_quality.turboWordErrorRatePipe0A = moduleHighBandSignalQualityDispatch.turboWordErrorRatePipe0A;
    sxm_signal.highband_quality.turboWordErrorRatePipe1A = moduleHighBandSignalQualityDispatch.turboWordErrorRatePipe1A;
    sxm_signal.highband_quality.turboWordErrorRatePipe2A = moduleHighBandSignalQualityDispatch.turboWordErrorRatePipe2A;
    sxm_signal.highband_quality.turboWordErrorRatePipe3A = moduleHighBandSignalQualityDispatch.turboWordErrorRatePipe3A;
    sxm_signal.highband_quality.turboWordErrorRatePipe0B = moduleHighBandSignalQualityDispatch.turboWordErrorRatePipe0B;
    sxm_signal.highband_quality.turboWordErrorRatePipe1B = moduleHighBandSignalQualityDispatch.turboWordErrorRatePipe1B;
    sxm_signal.highband_quality.turboWordErrorRatePipe2B = moduleHighBandSignalQualityDispatch.turboWordErrorRatePipe2B;
    sxm_signal.highband_quality.turboWordErrorRatePipe3B = moduleHighBandSignalQualityDispatch.turboWordErrorRatePipe3B;
    sxm_signal.highband_quality.referenceFreqOffset = moduleHighBandSignalQualityDispatch.referenceFreqOffset;
    sxm_signal.highband_quality.rssi = moduleHighBandSignalQualityDispatch.rssi;
    sxm_signal.highband_quality.demodFreqSat1A = moduleHighBandSignalQualityDispatch.demodFreqSat1A;
    sxm_signal.highband_quality.demodFreqSat2A = moduleHighBandSignalQualityDispatch.demodFreqSat2A;
    sxm_signal.highband_quality.demodFreqTerrA = moduleHighBandSignalQualityDispatch.demodFreqTerrA;
    sxm_signal.highband_quality.demodFreqSat1B = moduleHighBandSignalQualityDispatch.demodFreqSat1B;
    sxm_signal.highband_quality.demodFreqSat2B = moduleHighBandSignalQualityDispatch.demodFreqSat2B;
    sxm_signal.highband_quality.demodFreqTerrB = moduleHighBandSignalQualityDispatch.demodFreqTerrB;
    sxm_signal.highband_quality.activeDemod = moduleHighBandSignalQualityDispatch.activeDemod;
    sxm_signal.valid |= BIT(HIGHBAND_SIGNAL_QUALITY_VALID_BIT);

    /* DEPRECIATION IN FUTURE RELEASE */
    /* HIGHBAND SIGNAL QUALITY */
    /* GEN 7 fields, the plan is to depreciate these fields in the future. But to allow for easier porting from
    GEN7 to GEN8, the plan is to keep them around for a couple of releases */
    sxm_signal.quality.signal_strength = moduleHighBandSignalQualityDispatch.signalStrength;
    sxm_signal.quality.tuner_status = moduleHighBandSignalQualityDispatch.tunerStatus;
    sxm_signal.quality.ensa_lock_status = moduleHighBandSignalQualityDispatch.lockStatusA;
    sxm_signal.quality.ensb_lock_status = moduleHighBandSignalQualityDispatch.lockStatusB;
    sxm_signal.quality.ber_s1 = moduleHighBandSignalQualityDispatch.berSat1A;
    sxm_signal.quality.ber_s2 = moduleHighBandSignalQualityDispatch.berSat2A;
    sxm_signal.quality.ber_t = moduleHighBandSignalQualityDispatch.berTerrA;
    sxm_signal.quality.cn_s1a = moduleHighBandSignalQualityDispatch.cnSat1A;
    sxm_signal.quality.cn_s1b = moduleHighBandSignalQualityDispatch.cnSat1B;
    sxm_signal.quality.cn_s2a = moduleHighBandSignalQualityDispatch.cnSat2A;
    sxm_signal.quality.cn_s2b = moduleHighBandSignalQualityDispatch.cnSat2B;
    sxm_signal.quality.rse_words = moduleHighBandSignalQualityDispatch.rSWordErrorRate;
    sxm_signal.quality.rse_sat_symb = moduleHighBandSignalQualityDispatch.rSWordErrorRateSatA;
    sxm_signal.quality.rse_terr_symb = moduleHighBandSignalQualityDispatch.rSWordErrorRateTerrA;
    sxm_signal.quality.rssi = moduleHighBandSignalQualityDispatch.rssi;
    sxm_signal.valid |= BIT(SIGNAL_QUALITY_VALID_BIT);

    /* DEPRECIATION IN FUTURE RELEASE */
    /* LOWBAND SIGNAL QUALITY */
    /* GEN 7 fields, the plan is to depreciate these fields in the future. But to allow for easier porting from
    GEN7 to GEN8, the plan is to keep them around for a couple of releases */
    sxm_signal.overlay_quality.receiver_state = moduleHighBandSignalQualityDispatch.oLockStatus;
    sxm_signal.overlay_quality.ober_s1a = moduleHighBandSignalQualityDispatch.oberSat1A;
    sxm_signal.overlay_quality.ober_s2a = moduleHighBandSignalQualityDispatch.oberSat2A;
    sxm_signal.overlay_quality.ober_ta = moduleHighBandSignalQualityDispatch.oberTerrA;
    sxm_signal.overlay_quality.ober_s1b = moduleHighBandSignalQualityDispatch.oberSat1B;
    sxm_signal.overlay_quality.ober_s2b = moduleHighBandSignalQualityDispatch.oberSat2B;
    sxm_signal.overlay_quality.ober_tb = moduleHighBandSignalQualityDispatch.oberTerrB;
    sxm_signal.overlay_quality.pipe_0a = moduleHighBandSignalQualityDispatch.turboWordErrorRatePipe0A;
    sxm_signal.overlay_quality.pipe_1a = moduleHighBandSignalQualityDispatch.turboWordErrorRatePipe1A;
    sxm_signal.overlay_quality.pipe_2a = moduleHighBandSignalQualityDispatch.turboWordErrorRatePipe2A;
    sxm_signal.overlay_quality.pipe_0b = moduleHighBandSignalQualityDispatch.turboWordErrorRatePipe0B;
    sxm_signal.overlay_quality.pipe_1b = moduleHighBandSignalQualityDispatch.turboWordErrorRatePipe1B;
    sxm_signal.overlay_quality.pipe_2b = moduleHighBandSignalQualityDispatch.turboWordErrorRatePipe2B;
    sxm_signal.valid |= BIT(OVERLAY_SIGNAL_QUALITY_VALID_BIT);
    dvalid |= BIT(9);

    UNLOCK(update);
}

void sxm_sxi8_update_lb_signal_quality_dispatch(byte *b, int pl) {
    SXMByteBuff bparse, *bp;
    UINT8 pipe_i;

    /* lets skip over header to start with msg payload */
    bp = sxm_bytebuff_init(&bparse, b, pl, SXI8_MSG_PAYLOAD_START_OFFSET);

    LOCK(update);
    moduleLowBandSignalQualityDispatch.mfc = b4();
    moduleLowBandSignalQualityDispatch.signalStrength = b1();
    moduleLowBandSignalQualityDispatch.tunerStatus = b1();
    moduleLowBandSignalQualityDispatch.rFAGCBackoff = b1();
    moduleLowBandSignalQualityDispatch.iFAGCBackoff = b1();
    moduleLowBandSignalQualityDispatch.lockStatus = b1();
    moduleLowBandSignalQualityDispatch.oLockStatus = b1();
    moduleLowBandSignalQualityDispatch.berSat1 = b2();
    moduleLowBandSignalQualityDispatch.berSat2 = b2();
    moduleLowBandSignalQualityDispatch.berTerr = b2();
    GET_WORD_ARRAY(moduleLowBandSignalQualityDispatch.oberPipe, sizeof(moduleLowBandSignalQualityDispatch.oberPipe) / sizeof(moduleLowBandSignalQualityDispatch.oberPipe[0]), UINT16);
    moduleLowBandSignalQualityDispatch.cnSat1 = b1();
    moduleLowBandSignalQualityDispatch.cnSat2 = b1();
    moduleLowBandSignalQualityDispatch.cnTerr = b1();
    moduleLowBandSignalQualityDispatch.rSWordErrorRate = b2();
    moduleLowBandSignalQualityDispatch.rsCorrWordRate = b2();
    moduleLowBandSignalQualityDispatch.turboWordErrorRatePipe0 = b2();
    moduleLowBandSignalQualityDispatch.turboWordErrorRatePipe1 = b2();
    moduleLowBandSignalQualityDispatch.turboWordErrorRatePipe2 = b2();
    moduleLowBandSignalQualityDispatch.turboWordErrorRatePipe3 = b2();
    moduleLowBandSignalQualityDispatch.referenceFreqOffset = (INT16)b2();
    moduleLowBandSignalQualityDispatch.rssi = (INT16)b2();
    moduleLowBandSignalQualityDispatch.demodFreqSat1 = (INT16)b2();
    moduleLowBandSignalQualityDispatch.demodFreqSat2 = (INT16)b2();
    moduleLowBandSignalQualityDispatch.demodFreqTerr = (INT16)b2();
    moduleLowBandSignalQualityDispatch.activeDemod = b1();
    set_valid_flag(&modDispatchFlags, MOD_LB_SIGNAL_QUALITY_DISPATCH_VALID);

    /* signal update report object */
    /* For phase I: the signal reporting object will report all parameters present in the
    low band signal quality dispatch. This may change.  Therefore, the decision is to have a
    SXMModuleLowBandSignalQualityDispatch structure and SXMSignal structure which are identical
    simultaneous in memory for now.  Later the number of parameters reported in SXMSignal can be reduced */
    sxm_signal.lowband_quality.mfc = moduleLowBandSignalQualityDispatch.mfc;
    sxm_signal.lowband_quality.signalStrength = moduleLowBandSignalQualityDispatch.signalStrength;
    sxm_signal.lowband_quality.tunerStatus = moduleLowBandSignalQualityDispatch.tunerStatus;
    sxm_signal.lowband_quality.rFAGCBackoff = moduleLowBandSignalQualityDispatch.rFAGCBackoff;
    sxm_signal.lowband_quality.iFAGCBackoff = moduleLowBandSignalQualityDispatch.iFAGCBackoff;
    sxm_signal.lowband_quality.lockStatus = moduleLowBandSignalQualityDispatch.lockStatus;
    sxm_signal.lowband_quality.oLockStatus = moduleLowBandSignalQualityDispatch.oLockStatus;
    sxm_signal.lowband_quality.berSat1 = moduleLowBandSignalQualityDispatch.berSat1;
    sxm_signal.lowband_quality.berSat2 = moduleLowBandSignalQualityDispatch.berSat2;
    sxm_signal.lowband_quality.berTerr = moduleLowBandSignalQualityDispatch.berTerr;

    for (pipe_i = 0; pipe_i < sizeof(sxm_signal.lowband_quality.oberPipe) / sizeof(sxm_signal.lowband_quality.oberPipe[0]); pipe_i++) {
        sxm_signal.lowband_quality.oberPipe[pipe_i] = moduleLowBandSignalQualityDispatch.oberPipe[pipe_i];
    }

    sxm_signal.lowband_quality.cnSat1 = moduleLowBandSignalQualityDispatch.cnSat1;
    sxm_signal.lowband_quality.cnSat2 = moduleLowBandSignalQualityDispatch.cnSat2;
    sxm_signal.lowband_quality.cnTerr = moduleLowBandSignalQualityDispatch.cnTerr;
    sxm_signal.lowband_quality.rSWordErrorRate = moduleLowBandSignalQualityDispatch.rSWordErrorRate;
    sxm_signal.lowband_quality.rsCorrWordRate = moduleLowBandSignalQualityDispatch.rsCorrWordRate;
    sxm_signal.lowband_quality.turboWordErrorRatePipe0 = moduleLowBandSignalQualityDispatch.turboWordErrorRatePipe0;
    sxm_signal.lowband_quality.turboWordErrorRatePipe1 = moduleLowBandSignalQualityDispatch.turboWordErrorRatePipe1;
    sxm_signal.lowband_quality.turboWordErrorRatePipe2 = moduleLowBandSignalQualityDispatch.turboWordErrorRatePipe2;
    sxm_signal.lowband_quality.turboWordErrorRatePipe3 = moduleLowBandSignalQualityDispatch.turboWordErrorRatePipe3;
    sxm_signal.lowband_quality.referenceFreqOffset = moduleLowBandSignalQualityDispatch.referenceFreqOffset;
    sxm_signal.lowband_quality.rssi = moduleLowBandSignalQualityDispatch.rssi;
    sxm_signal.lowband_quality.demodFreqSat1 = moduleLowBandSignalQualityDispatch.demodFreqSat1;
    sxm_signal.lowband_quality.demodFreqSat2 = moduleLowBandSignalQualityDispatch.demodFreqSat2;
    sxm_signal.lowband_quality.demodFreqTerr = moduleLowBandSignalQualityDispatch.demodFreqTerr;
    sxm_signal.lowband_quality.activeDemod = moduleLowBandSignalQualityDispatch.activeDemod;
    sxm_signal.valid |= BIT(LOWBAND_SIGNAL_QUALITY_VALID_BIT);
    dvalid |= BIT(9);

    UNLOCK(update);
}

void sxm_sxi8_update_audio_decoder_status_dispatch(byte *b, int pl) {
    SXMByteBuff bparse, *bp;
    UINT8 audioStreamI;

    /* lets skip over header to start with msg payload */
    bp = sxm_bytebuff_init(&bparse, b, pl, SXI8_MSG_PAYLOAD_START_OFFSET);

    LOCK(update);
    GET_BYTE_ARRAY(moduleAudioDecoderStatusDispatch.status, UINT8);
    GET_BYTE_ARRAY(moduleAudioDecoderStatusDispatch.configBitrate, UINT8);
    GET_WORD_ARRAY(moduleAudioDecoderStatusDispatch.errors, sizeof(moduleAudioDecoderStatusDispatch.errors) / sizeof(moduleAudioDecoderStatusDispatch.errors[0]), UINT16);
    set_valid_flag(&modDispatchFlags, MOD_AUDIO_DEC_STATUS_DISPATCH_VALID);

    /* signal update report object */
    for (audioStreamI = 0; audioStreamI < MAX_STREAMS; audioStreamI++) {
        sxm_signal.decoderType[audioStreamI] = ((moduleAudioDecoderStatusDispatch.status[audioStreamI] & AUDIO_DECODER_TYPE_MASK) >> AUDIO_DECODER_TYPE_SHIFT);
        sxm_signal.decoderMonoStereo[audioStreamI] = ((moduleAudioDecoderStatusDispatch.status[audioStreamI] & AUDIO_DECODER_MONO_STEREO_MASK) >> AUDIO_DECODER_MONO_STEREO_SHIFT);
        sxm_signal.decoderConfigBitRate[audioStreamI] = moduleAudioDecoderStatusDispatch.configBitrate[audioStreamI];
        sxm_signal.decoderError[audioStreamI] = moduleAudioDecoderStatusDispatch.errors[audioStreamI];
    }

    /* DEPRECIATION IN FUTURE RELEASE */
    /* GEN 7 fields, the plan is to depreciate these fields in the future. But to allow for easlier porting from
    GEN7 to GEN8, the plan is to keep them around for a couple of releases */
    sxm_signal.bitrate = sxm_signal.decoderConfigBitRate[0];

    sxm_signal.valid |= BIT(DECODER_BITRATE_VALID_BIT);
    dvalid |= BIT(9);

    UNLOCK(update);
}

void sxm_sxi8_update_audio_decoder_dtl_status_dispatch(byte *b, int pl) {
    SXMByteBuff bparse, *bp;

    /* lets skip over header to start with msg payload */
    bp = sxm_bytebuff_init(&bparse, b, pl, SXI8_MSG_PAYLOAD_START_OFFSET);

    LOCK(update);
    moduleAudioDecoderDetailedStatusDispatch.timeTagBD = b4();
    moduleAudioDecoderDetailedStatusDispatch.decoderSRC = b1();
    moduleAudioDecoderDetailedStatusDispatch.decoderResets = b1();
    moduleAudioDecoderDetailedStatusDispatch.configBitrate = b1();
    moduleAudioDecoderDetailedStatusDispatch.measuredBitrate = b2();
    moduleAudioDecoderDetailedStatusDispatch.packetsInput = b4();
    moduleAudioDecoderDetailedStatusDispatch.bytesInput = b4();
    moduleAudioDecoderDetailedStatusDispatch.inputUnderflows = b1();
    moduleAudioDecoderDetailedStatusDispatch.availableBytes = b2();
    moduleAudioDecoderDetailedStatusDispatch.decoderRequests = b4();
    moduleAudioDecoderDetailedStatusDispatch.decoderBytes = b4();
    moduleAudioDecoderDetailedStatusDispatch.decoderBytesDiscarded = b2();
    moduleAudioDecoderDetailedStatusDispatch.accessUnits = b4();
    moduleAudioDecoderDetailedStatusDispatch.accessUnitsErr = b2();
    moduleAudioDecoderDetailedStatusDispatch.accessUnitsMissing = b2();
    moduleAudioDecoderDetailedStatusDispatch.concealedFrames = b2();
    moduleAudioDecoderDetailedStatusDispatch.silencedFrames = b2();
    moduleAudioDecoderDetailedStatusDispatch.maxDecodeTime = b2();
    moduleAudioDecoderDetailedStatusDispatch.holdoffCount = b1();
    moduleAudioDecoderDetailedStatusDispatch.decodeTime = b2();
    moduleAudioDecoderDetailedStatusDispatch.bytesConsumed = b2();
    moduleAudioDecoderDetailedStatusDispatch.statusFlags = b4();
    moduleAudioDecoderDetailedStatusDispatch.outputStatus = b1();
    moduleAudioDecoderDetailedStatusDispatch.outputBytes = b2();
    moduleAudioDecoderDetailedStatusDispatch.sampleRate = b2();
    moduleAudioDecoderDetailedStatusDispatch.coreSampleRate = b2();
    moduleAudioDecoderDetailedStatusDispatch.outputScaling = b2();

    set_valid_flag(&modDispatchFlags, MOD_AUDIO_DEC_DTL_STATUS_DISPATCH_VALID);
    UNLOCK(update);
}

void sxm_sxi8_update_dma_status_dispatch(byte *b, int pl) {
    SXMByteBuff bparse, *bp;

    /* lets skip over header to start with msg payload */
    bp = sxm_bytebuff_init(&bparse, b, pl, SXI8_MSG_PAYLOAD_START_OFFSET);

    LOCK(update);

    moduleDmaStatusDispatch.TotalXfersStarted = b4();
    moduleDmaStatusDispatch.TotalInterruptsHandled = b4();
    moduleDmaStatusDispatch.ErrorInterrupts = b1();
    moduleDmaStatusDispatch.NoChannelsDone = b1();
    GET_INT_ARRAY(moduleDmaStatusDispatch.Started, DMA_CHANNEL_CNT, UINT32);

    GET_INT_ARRAY(moduleDmaStatusDispatch.Done, DMA_CHANNEL_CNT, UINT32);
    GET_INT_ARRAY(moduleDmaStatusDispatch.TimedOut, DMA_CHANNEL_CNT, UINT32);
    GET_WORD_ARRAY(moduleDmaStatusDispatch.Terminated, DMA_CHANNEL_CNT, UINT16);
    GET_BYTE_ARRAY(moduleDmaStatusDispatch.XferError, UINT8);
    GET_BYTE_ARRAY(moduleDmaStatusDispatch.InProgressError, UINT8);
    GET_BYTE_ARRAY(moduleDmaStatusDispatch.NotInProgressError, UINT8);
    GET_BYTE_ARRAY(moduleDmaStatusDispatch.NotInitializedError, UINT8);
    set_valid_flag(&modDispatchFlags, MOD_DMA_STATUS_DISPATCH_VALID);

    UNLOCK(update);
}

void sxm_sxi8_update_service_layer_status_dispatch(byte *b, int pl) {
    SXMByteBuff bparse, *bp;
    int i;

    /* lets skip over header to start with msg payload */
    bp = sxm_bytebuff_init(&bparse, b, pl, SXI8_MSG_PAYLOAD_START_OFFSET);

    LOCK(update);

    moduleServiceLayerStatusDispatch.hBCHDECDataErr = b1();
    moduleServiceLayerStatusDispatch.hBInvalidEventErr = b1();
    moduleServiceLayerStatusDispatch.invalidMFCOrTimeErr = b1();
    moduleServiceLayerStatusDispatch.pRCBandwidthErr = b1();
    moduleServiceLayerStatusDispatch.invalidTSCC1Err = b1();
    moduleServiceLayerStatusDispatch.invalidTSCC2Err = b1();
    moduleServiceLayerStatusDispatch.invalidBICMsgLenErr = b1();
    moduleServiceLayerStatusDispatch.invalidTotalBICLenErr = b1();
    moduleServiceLayerStatusDispatch.invalidDateGenErr = b1();
    moduleServiceLayerStatusDispatch.nSCNotFoundErr = b1();
    moduleServiceLayerStatusDispatch.serviceNotFoundErr = b1();
    moduleServiceLayerStatusDispatch.aDFNotFoundErr = b1();
    moduleServiceLayerStatusDispatch.bDCBuffOverrunErr = b1();
    moduleServiceLayerStatusDispatch.bDCHIncorrectErr = b1();
    moduleServiceLayerStatusDispatch.invalidDPSizeErr = b1();
    moduleServiceLayerStatusDispatch.pCIDNotFoundErr = b1();
    moduleServiceLayerStatusDispatch.invalidLBOFragLenErr = b1();
    moduleServiceLayerStatusDispatch.invalidCHDECHdrErr = b1();
    moduleServiceLayerStatusDispatch.invalidPipeTypeErr = b1();
    moduleServiceLayerStatusDispatch.cAJobAreaFullErr = b1();
    moduleServiceLayerStatusDispatch.cADecryptAreaFullErr = b1();
    moduleServiceLayerStatusDispatch.cAStatustAreaFullErr = b1();
    moduleServiceLayerStatusDispatch.cAContainerFullErr = b1();
    moduleServiceLayerStatusDispatch.cARSAreaFullErr = b1();
    moduleServiceLayerStatusDispatch.eBICFragOverflowErr = b1();
    moduleServiceLayerStatusDispatch.invalidSCSizeErr = b1();
    moduleServiceLayerStatusDispatch.bDCPCIDNotFoundErr = b1();
    moduleServiceLayerStatusDispatch.invalidHBOBDCCHDECHdrErr = b1();
    moduleServiceLayerStatusDispatch.payloadPCIDNotFoundErr = b1();
    moduleServiceLayerStatusDispatch.payloadContPCIDNotFoundErr = b1();
    moduleServiceLayerStatusDispatch.lBOInvalidDPSizeErr = b1();
    moduleServiceLayerStatusDispatch.invalidDPSizeUPDErr = b1();
    moduleServiceLayerStatusDispatch.invalidDPSizeNPErr = b1();
    moduleServiceLayerStatusDispatch.oLBDCHIncorrectErr = b1();
    moduleServiceLayerStatusDispatch.bDCNSCNotFoundErr = b1();
    moduleServiceLayerStatusDispatch.cAInitDecryptAreaFullErr = b1();
    moduleServiceLayerStatusDispatch.cAResDecryptAreaFullErr = b1();
    moduleServiceLayerStatusDispatch.cAJobInitAreaFullErr = b1();
    moduleServiceLayerStatusDispatch.cAJobHdrAreaFullErr = b1();
    moduleServiceLayerStatusDispatch.cAStatusHdrAreaFullErr = b1();
    moduleServiceLayerStatusDispatch.invalidCHDECDataSourceErr = b1();
    moduleServiceLayerStatusDispatch.cHDECDataNullPointerErr = b1();
    moduleServiceLayerStatusDispatch.bICBufferPotentialOverflowErr = b1();
    moduleServiceLayerStatusDispatch.lBEBBNotSyncErr = b1();
    moduleServiceLayerStatusDispatch.lBEBBLCHDisagreeErr = b1();
    moduleServiceLayerStatusDispatch.lBEBBClusterNoDisagreeErr = b1();
    moduleServiceLayerStatusDispatch.lBEBBRSErrorIndErr = b1();
    moduleServiceLayerStatusDispatch.lBEBBCtrlInvalidErr = b1();
    moduleServiceLayerStatusDispatch.lBEBBSZInvalidErr = b1();
    moduleServiceLayerStatusDispatch.hBBaseLayerOverruns = b1();
    moduleServiceLayerStatusDispatch.hBOverlayOverruns = b1();
    moduleServiceLayerStatusDispatch.lBBaseLayerOverruns = b1();
    moduleServiceLayerStatusDispatch.lBOverlayOverruns = b1();
    moduleServiceLayerStatusDispatch.sMBufferOverruns = b1();

    for (i = 0; i < sizeof(moduleServiceLayerStatusDispatch.audioPacketTooBig) / sizeof(moduleServiceLayerStatusDispatch.audioPacketTooBig[0]); i++) {
        moduleServiceLayerStatusDispatch.audioPacketTooBig[i] = b1();
    }
    
    set_valid_flag(&modDispatchFlags, MOD_SERVICE_LAYER_STATUS_DISPATCH_VALID);
    UNLOCK(update);
}

void sxm_sxi8_update_high_band_fft_dispatch(byte *b, int pl) {
    SXMByteBuff bparse, *bp;

    /* lets skip over header to start with msg payload */
    bp = sxm_bytebuff_init(&bparse, b, pl, SXI8_MSG_PAYLOAD_START_OFFSET);

    LOCK(update);
    GET_BYTE_ARRAY(moduleHighBandFFTDispatch.fft, INT8);

    set_valid_flag(&modDispatchFlags, MOD_HB_FFT_DISPATCH_VALID);
    UNLOCK(update);
}

void sxm_sxi8_update_hb_overlay_pipe_status_dispatch(byte *b, int pl) {
    SXMByteBuff bparse, *bp;

    /* lets skip over header to start with msg payload */
    bp = sxm_bytebuff_init(&bparse, b, pl, SXI8_MSG_PAYLOAD_START_OFFSET);

    LOCK(update);
    GET_BYTE_ARRAY(moduleHighBandOverlayPipeStatusDispatch.pipe0EnsambeAConfiguration, UINT8);
    GET_BYTE_ARRAY(moduleHighBandOverlayPipeStatusDispatch.pipe1EnsambeAConfiguration, UINT8);
    GET_BYTE_ARRAY(moduleHighBandOverlayPipeStatusDispatch.pipe2EnsambeAConfiguration, UINT8);
    GET_BYTE_ARRAY(moduleHighBandOverlayPipeStatusDispatch.pipe3EnsambeAConfiguration, UINT8);
    GET_BYTE_ARRAY(moduleHighBandOverlayPipeStatusDispatch.pipe0EnsambeBConfiguration, UINT8);
    GET_BYTE_ARRAY(moduleHighBandOverlayPipeStatusDispatch.pipe1EnsambeBConfiguration, UINT8);
    GET_BYTE_ARRAY(moduleHighBandOverlayPipeStatusDispatch.pipe2EnsambeBConfiguration, UINT8);
    GET_BYTE_ARRAY(moduleHighBandOverlayPipeStatusDispatch.pipe3EnsambeBConfiguration, UINT8);

    set_valid_flag(&modDispatchFlags, MOD_HB_OVERLAY_PIPE_STATUS_DISPATCH_VALID);
    UNLOCK(update);
}

void sxm_sxi8_update_lb_overlay_pipe_status_dispatch(byte *b, int pl) {
    SXMByteBuff bparse, *bp;

    /* lets skip over header to start with msg payload */
    bp = sxm_bytebuff_init(&bparse, b, pl, SXI8_MSG_PAYLOAD_START_OFFSET);

    LOCK(update);
    GET_BYTE_ARRAY(moduleLowBandOverlayPipeStatusDispatch.pipe0Configuration, UINT8);
    GET_BYTE_ARRAY(moduleLowBandOverlayPipeStatusDispatch.pipe1Configuration, UINT8);
    GET_BYTE_ARRAY(moduleLowBandOverlayPipeStatusDispatch.pipe2Configuration, UINT8);
    GET_BYTE_ARRAY(moduleLowBandOverlayPipeStatusDispatch.pipe3Configuration, UINT8);
    GET_BYTE_ARRAY(moduleLowBandOverlayPipeStatusDispatch.globalConfiguration, UINT8);

    moduleLowBandOverlayPipeStatusDispatch.lowBandOpMode = b1();

    set_valid_flag(&modDispatchFlags, MOD_LB_OVERLAY_PIPE_STATUS_DISPATCH_VALID);
    UNLOCK(update);
}


void sxm_sxi8_update_auth_status_dispatch(byte *b, int pl) {
    SXMByteBuff bparse, *bp;

    /* lets skip over header to start with msg payload */
    bp = sxm_bytebuff_init(&bparse, b, pl, SXI8_MSG_PAYLOAD_START_OFFSET);

    LOCK(update);
    moduleAuthorizationStatusDispatch.aSID1 = b2();
    moduleAuthorizationStatusDispatch.aSID1SlotStatus = b1();
    moduleAuthorizationStatusDispatch.aSID2 = b2();
    moduleAuthorizationStatusDispatch.aSID2SlotStatus = b1();

    /* update report object */
    auth_status.aSID1 = moduleAuthorizationStatusDispatch.aSID1;
    auth_status.aSID1SlotStatus = moduleAuthorizationStatusDispatch.aSID1SlotStatus;
    auth_status.aSID2 = moduleAuthorizationStatusDispatch.aSID2;
    auth_status.aSID2SlotStatus = moduleAuthorizationStatusDispatch.aSID2SlotStatus;
    dvalid |= BIT(17);

    set_valid_flag(&modDispatchFlags, MOD_AUTH_STATUS_DISPATCH_VALID);
    UNLOCK(update);
}

void sxm_sxi8_update_auth_detailed_status_dispatch(byte *b, int pl) {
    SXMByteBuff bparse, *bp;

    /* lets skip over header to start with msg payload */
    bp = sxm_bytebuff_init(&bparse, b, pl, SXI8_MSG_PAYLOAD_START_OFFSET);

    LOCK(update);
    moduleAuthorizationDetailedStatusDispatch.globalStatus = b4();
    GET_BYTE_ARRAY(moduleAuthorizationDetailedStatusDispatch.defaultSidVector, UINT8);
    GET_BYTE_ARRAY(moduleAuthorizationDetailedStatusDispatch.defaultDmiVector, UINT8);
    moduleAuthorizationDetailedStatusDispatch.aSid1 = b2();
    moduleAuthorizationDetailedStatusDispatch.aSid1SlotStatus = b4();
    GET_BYTE_ARRAY(moduleAuthorizationDetailedStatusDispatch.aSid1SidVector, UINT8);
    GET_BYTE_ARRAY(moduleAuthorizationDetailedStatusDispatch.aSid1DmiVector, UINT8);
    moduleAuthorizationDetailedStatusDispatch.aSid2 = b2();
    moduleAuthorizationDetailedStatusDispatch.aSid2SlotStatus = b4();
    GET_BYTE_ARRAY(moduleAuthorizationDetailedStatusDispatch.aSid2SidVector, UINT8);
    GET_BYTE_ARRAY(moduleAuthorizationDetailedStatusDispatch.aSid2DmiVector, UINT8);

    /* update report object */
    auth_status_dtl.globalStatus = moduleAuthorizationDetailedStatusDispatch.globalStatus;
    memcpy(auth_status_dtl.defaultSidVector, moduleAuthorizationDetailedStatusDispatch.defaultSidVector, sizeof(auth_status_dtl.defaultSidVector));
    memcpy(auth_status_dtl.defaultDmiVector, moduleAuthorizationDetailedStatusDispatch.defaultDmiVector, sizeof(auth_status_dtl.defaultDmiVector));
    auth_status_dtl.aSid1 = moduleAuthorizationDetailedStatusDispatch.aSid1;
    auth_status_dtl.aSid1SlotStatus = moduleAuthorizationDetailedStatusDispatch.aSid1SlotStatus;
    memcpy(auth_status_dtl.aSid1SidVector, moduleAuthorizationDetailedStatusDispatch.aSid1SidVector, sizeof(auth_status_dtl.aSid1SidVector));
    memcpy(auth_status_dtl.aSid1DmiVector, moduleAuthorizationDetailedStatusDispatch.aSid1DmiVector, sizeof(auth_status_dtl.aSid1DmiVector));
    auth_status_dtl.aSid2 = moduleAuthorizationDetailedStatusDispatch.aSid2;
    auth_status_dtl.aSid2SlotStatus = moduleAuthorizationDetailedStatusDispatch.aSid2SlotStatus;
    memcpy(auth_status_dtl.aSid2SidVector, moduleAuthorizationDetailedStatusDispatch.aSid2SidVector, sizeof(auth_status_dtl.aSid2SidVector));
    memcpy(auth_status_dtl.aSid2DmiVector, moduleAuthorizationDetailedStatusDispatch.aSid2DmiVector, sizeof(auth_status_dtl.aSid2DmiVector));
    dvalid |= BIT(18);

    set_valid_flag(&modDispatchFlags, MOD_AUTH_DETAILED_STATUS_DISPATCH_VALID);
    UNLOCK(update);
}

void sxm_sxi8_update_ca_error_indication_dispatch(byte *b, int pl) {
    SXMByteBuff bparse, *bp;

    /* lets skip over header to start with msg payload */
    bp = sxm_bytebuff_init(&bparse, b, pl, SXI8_MSG_PAYLOAD_START_OFFSET);

    LOCK(update);
    GET_BYTE_ARRAY(moduleCAErrorIndicationDispatch.payload, UINT8);

    set_valid_flag(&modDispatchFlags, MOD_CA_ERROR_INDICATION_DISPATCH_VALID);
    UNLOCK(update);
}

void sxm_sxi8_update_ca_debug_indication_dispatch(byte *b, int pl) {
    SXMByteBuff bparse, *bp;

    /* lets skip over header to start with msg payload */
    bp = sxm_bytebuff_init(&bparse, b, pl, SXI8_MSG_PAYLOAD_START_OFFSET);

    LOCK(update);
    GET_BYTE_ARRAY(moduleCADebugIndicationDispatch.payload, UINT8);

    set_valid_flag(&modDispatchFlags, MOD_CA_DEBUG_INDICATION_DISPATCH_VALID);
    UNLOCK(update);
}

void sxm_sxi8_update_ca_diagnostic_indication_dispatch(byte *b, int pl) {
    SXMByteBuff bparse, *bp;

    /* lets skip over header to start with msg payload */
    bp = sxm_bytebuff_init(&bparse, b, pl, SXI8_MSG_PAYLOAD_START_OFFSET);

    LOCK(update);
    GET_BYTE_ARRAY(moduleCADiagnosticIndicationDispatch.payload, UINT8);

    set_valid_flag(&modDispatchFlags, MOD_CA_DIAGNOSTIC_INDICATION_DISPATCH_VALID);
    UNLOCK(update);
}

void sxm_sxi8_update_now_playing_dispatch(byte *b, int pl) {
    SXMByteBuff bparse, *bp;

    /* lets skip over header to start with msg payload */
    bp = sxm_bytebuff_init(&bparse, b, pl, SXI8_MSG_PAYLOAD_START_OFFSET);

    LOCK(update);
    moduleNowPlayingDispatch.serviceState = b1();
    moduleNowPlayingDispatch.sid = b2();
    moduleNowPlayingDispatch.cutMref = b2();
    moduleNowPlayingDispatch.segMref = b2();
    moduleNowPlayingDispatch.prgMref = b2();
    moduleNowPlayingDispatch.durationOfTrack = b2();
    moduleNowPlayingDispatch.timeFromStartOfTrack = b2();
    moduleNowPlayingDispatch.tracksRemaining = b1();
    moduleNowPlayingDispatch.timeRemaining = b2();
    moduleNowPlayingDispatch.timeBefore = b2();
    moduleNowPlayingDispatch.actMref = b2();
    moduleNowPlayingDispatch.adId = b4();

    set_valid_flag(&modDispatchFlags, MOD_NOW_PLAYING_DISPATCH_VALID);
    UNLOCK(update);
}

void sxm_sxi8_update_channel_status_dispatch(byte *b, int pl) {
    SXMByteBuff bparse, *bp;

    /* lets skip over header to start with msg payload */
    bp = sxm_bytebuff_init(&bparse, b, pl, SXI8_MSG_PAYLOAD_START_OFFSET);

    LOCK(update);
    GET_BYTE_ARRAY(moduleChannelStatusDispatch.chAvailMap, UINT8);
    GET_BYTE_ARRAY(moduleChannelStatusDispatch.chNotSubscribedMap, UINT8);
    GET_BYTE_ARRAY(moduleChannelStatusDispatch.chFTAMap, UINT8);

    set_valid_flag(&modDispatchFlags, MOD_CHANNEL_STATUS_DISPATCH_VALID);
    UNLOCK(update);
}

void sxm_sxi8_update_sequential_content_dispatch(byte *b, int pl) {
    SXMByteBuff bparse, *bp;

    /* lets skip over header to start with msg payload */
    bp = sxm_bytebuff_init(&bparse, b, pl, SXI8_MSG_PAYLOAD_START_OFFSET);

    LOCK(update);
    moduleSequentialContentDispatch.sid = b2();
    moduleSequentialContentDispatch.numCuts = b1();

    if (moduleSequentialContentDispatch.numCuts > NUMBER_OF_CUTS_MAX) {
        moduleSequentialContentDispatch.numCuts = NUMBER_OF_CUTS_MAX;
    }
    GET_WORD_ARRAY(moduleSequentialContentDispatch.cutInfo, moduleSequentialContentDispatch.numCuts, UINT16);

    set_valid_flag(&modDispatchFlags, MOD_SEQUENTIAL_CONTENT_DISPATCH_VALID);
    UNLOCK(update);
}

void sxm_sxi8_update_printf_from_mod_dispatch(byte *b, int pl) {
    SXMByteBuff bparse, *bp;

    /* lets skip over header to start with msg payload */
    bp = sxm_bytebuff_init(&bparse, b, pl, SXI8_MSG_PAYLOAD_START_OFFSET);

    LOCK(update);
    bstring(modulePrintfDispatch.debugText);

    set_valid_flag(&modDispatchFlags, MOD_PRINTF_DISPATCH_VALID);
    UNLOCK(update);
}

void sxm_sxi8_update_sportsflash_event_dispatch(byte *b, int pl) {
    SXMByteBuff bparse, *bp;

    /* lets skip over header to start with msg payload */
    bp = sxm_bytebuff_init(&bparse, b, pl, SXI8_MSG_PAYLOAD_START_OFFSET);

    LOCK(update);
    moduleSportsFlashEventDispatch.sid = b2();
    moduleSportsFlashEventDispatch.cutMref = b2();
    moduleSportsFlashEventDispatch.status = b1();
    moduleSportsFlashEventDispatch.sportsFlashEventId = b2();
    moduleSportsFlashEventDispatch.eventData = b4();

    set_valid_flag(&modDispatchFlags, MOD_SPORTSFLASH_EVENT_DISPATCH_VALID);
    UNLOCK(update);
}

void sxm_sxi8_update_hb_mfc_dispatch(byte *b, int pl) {

    SXMByteBuff bparse, *bp;

    /* lets skip over header to start with msg payload */
    bp = sxm_bytebuff_init(&bparse, b, pl, SXI8_MSG_PAYLOAD_START_OFFSET);

    LOCK(update);
    moduleHighBandMfcDispatch.status = b1();
    moduleHighBandMfcDispatch.SecondsSinceReset = b4();
    moduleHighBandMfcDispatch.mfc = b4();

    set_valid_flag(&modDispatchFlags, MOD_HB_MFC_DISPATCH_VALID);
    UNLOCK(update);
}

void sxm_sxi8_update_lb_mfc_dispatch(byte *b, int pl) {

    SXMByteBuff bparse, *bp;

    /* lets skip over header to start with msg payload */
    bp = sxm_bytebuff_init(&bparse, b, pl, SXI8_MSG_PAYLOAD_START_OFFSET);

    LOCK(update);
    moduleLowBandMfcDispatch.status = b1();
    moduleLowBandMfcDispatch.secondsSinceReset = b4();
    moduleLowBandMfcDispatch.mfc = b4();
    moduleLowBandMfcDispatch.LbtodDayCount = b2();
    moduleLowBandMfcDispatch.LbtodDayFrac = b4();

    set_valid_flag(&modDispatchFlags, MOD_LB_MFC_DISPATCH_VALID);
    UNLOCK(update);
}

void sxm_sxi8_update_app_payload_element_dispatch(byte *b, int pl) {
    SXMByteBuff bparse, *bp;

    /* lets skip over header to start with msg payload */
    bp = sxm_bytebuff_init(&bparse, b, pl, SXI8_MSG_PAYLOAD_START_OFFSET);

    LOCK(update);
    moduleAppPayloadElementDispatch.numBytes = b2();
    if (moduleAppPayloadElementDispatch.numBytes > APP_PAYLOAD_ELEMENT_CNT) {
        moduleAppPayloadElementDispatch.numBytes = APP_PAYLOAD_ELEMENT_CNT;
    }
    GET_BYTE_ARRAY(moduleAppPayloadElementDispatch.appPayloadElement, UINT8);

    set_valid_flag(&modDispatchFlags, MOD_APP_PAYLOAD_ELEMENT_DISPATCH_VALID);
    UNLOCK(update);
}

void sxm_sxi8_update_tunemix_content_dispatch(byte *b, int pl) {
    SXMByteBuff bparse, *bp;
    int i;
    /* lets skip over header to start with msg payload */
    bp = sxm_bytebuff_init(&bparse, b, pl, SXI8_MSG_PAYLOAD_START_OFFSET);

    LOCK(update);
    moduleTuneMixContentDispatch.reserved = b1();
    moduleTuneMixContentDispatch.numCuts = b1();
    if (moduleTuneMixContentDispatch.numCuts > TM_NUM_OF_CUTS_MAX) {
        moduleTuneMixContentDispatch.numCuts = TM_NUM_OF_CUTS_MAX;
    }
    for (i = 0; i < moduleTuneMixContentDispatch.numCuts; i++) {
        moduleTuneMixContentDispatch.tmCutInfo[i].sid = b2();
        moduleTuneMixContentDispatch.tmCutInfo[i].cutData = b2();
    }

    set_valid_flag(&modDispatchFlags, MOD_TUNEMIX_CONTENT_DISPATCH_VALID);
    UNLOCK(update);
}

BOOL sxm_sxi8_update_metadata_reference_dispatch(byte *b, int pl) {
    SXMByteBuff bparse, *bp;
    UINT16 sid;
    BOOL rc = TRUE;
    /* lets skip over header to start with msg payload */
    bp = sxm_bytebuff_init(&bparse, b, pl, SXI8_MSG_PAYLOAD_START_OFFSET);

    sid = b2();

    if ((sid >= SXI8_SID_MIN) && (sid <= SXI8_SID_MAX)) {
        LOCK(update);
        moduleMetadataReferenceDispatch.sid = sid;
        moduleMetadataReferenceDispatch.cutMref = b2();
        moduleMetadataReferenceDispatch.segMref = b2();
        moduleMetadataReferenceDispatch.prgMref = b2();
        moduleMetadataReferenceDispatch.actMref = b2();

        set_valid_flag(&modDispatchFlags, MOD_METADATA_REFERENCE_DISPATCH_VALID);
        UNLOCK(update);
    } else {
        rc = FALSE;
    }
    return rc;
}

BOOL sxm_sxi8_update_la_metadata_reference_dispatch(byte *b, int pl) {
    SXMByteBuff bparse, *bp;
    UINT16 sid;
    UINT16 laMref;
    UINT8 offset;
    BOOL rc = TRUE;

    /* lets skip over header to start with msg payload */
    bp = sxm_bytebuff_init(&bparse, b, pl, SXI8_MSG_PAYLOAD_START_OFFSET);

    sid = b2();
    laMref = b2();
    offset = b1();

    if (((sid >= SXI8_SID_MIN) && (sid <= SXI8_SID_MAX)) &&
        ((offset >= SXI8_LAMREF_OFFSET_MIN) && (offset <= SXI8_LAMREF_OFFSET_MAX))) {
        LOCK(update);
        moduleLaMetadataReferenceDispatch.sid = sid;
        moduleLaMetadataReferenceDispatch.laMref = laMref;
        moduleLaMetadataReferenceDispatch.offset = offset;

        set_valid_flag(&modDispatchFlags, MOD_LA_METADATA_REFERENCE_DISPATCH_VALID);
        UNLOCK(update);
    } else {
        rc = FALSE;
    }

    return rc;
}

void sxm_sxi8_update_fwu_status_dispatch(byte *b, int pl) {
    SXMByteBuff bparse, *bp;

    /* lets skip over header to start with msg payload */
    bp = sxm_bytebuff_init(&bparse, b, pl, SXI8_MSG_PAYLOAD_START_OFFSET);

    LOCK(update);
    moduleFWUStatusDispatch.state = b1();
    moduleFWUStatusDispatch.numBytesRcvd = b4();
    moduleFWUStatusDispatch.numBytesProcessed = b4();
    moduleFWUStatusDispatch.estSecondsRemaining = b2();
    moduleFWUStatusDispatch.numNVMEraseFailures = b2();
    moduleFWUStatusDispatch.numNVMWriteFailures = b2();
    moduleFWUStatusDispatch.numNVMReadFailures = b2();
    moduleFWUStatusDispatch.numReadbackBytesMismatch = b2();
    moduleFWUStatusDispatch.numOutOfOrderPackets = b2();

    set_valid_flag(&modDispatchFlags, MOD_FWU_STATUS_DISPATCH_VALID);
    UNLOCK(update);
}

void sxm_sxi8_update_adi_tuner_status_dispatch(byte *b, int pl) {
    SXMByteBuff bparse, *bp;

    /* lets skip over header to start with msg payload */
    bp = sxm_bytebuff_init(&bparse, b, pl, SXI8_MSG_PAYLOAD_START_OFFSET);

    LOCK(update);
    moduleAdiTunerStatusDispatch.temperature = b2();
    moduleAdiTunerStatusDispatch.antennaDetect = b1();
    moduleAdiTunerStatusDispatch.antennaMode = b1();
    moduleAdiTunerStatusDispatch.antennaOverCurrent = b1();
    moduleAdiTunerStatusDispatch.antennaVddDetect = b1();
    moduleAdiTunerStatusDispatch.gainIndex = b1();
    moduleAdiTunerStatusDispatch.gainLpfIndex = b1();
    moduleAdiTunerStatusDispatch.gainLNAIndex = b1();
    moduleAdiTunerStatusDispatch.gainRegion = b1();
    moduleAdiTunerStatusDispatch.sysMinGainIndex = b1();
    moduleAdiTunerStatusDispatch.adcResetCount = b4();
    moduleAdiTunerStatusDispatch.agcOverloadCount = b4();
    moduleAdiTunerStatusDispatch.agcUnderloadCount = b4();
    moduleAdiTunerStatusDispatch.blockerInCount = b2();
    moduleAdiTunerStatusDispatch.blockerOutCount = b2();
    moduleAdiTunerStatusDispatch.absRSSIdB = b2();
    moduleAdiTunerStatusDispatch.relRSSIdB = b2();
    moduleAdiTunerStatusDispatch.blkTotalPwrRSSIdB = b2();
    moduleAdiTunerStatusDispatch.blkInBandPwrRSSIdB = b2();
    moduleAdiTunerStatusDispatch.unfilteredRSSIdB = b2();
    moduleAdiTunerStatusDispatch.dcoffsetI = b2();
    moduleAdiTunerStatusDispatch.dcoffsetQ = b2();
    moduleAdiTunerStatusDispatch.interrupts = b2();
    moduleAdiTunerStatusDispatch.initCalStatusRun = b2();
    moduleAdiTunerStatusDispatch.initCalStatusLife = b2();
    moduleAdiTunerStatusDispatch.radioState = b1();
    moduleAdiTunerStatusDispatch.armChecksum = b1();
    moduleAdiTunerStatusDispatch.jtxFIFOEmpty = b1();
    moduleAdiTunerStatusDispatch.jtxFIFOFull = b1();
    moduleAdiTunerStatusDispatch.rfPLLFreq = b4();
    moduleAdiTunerStatusDispatch.basebandTemperature = b2();
    set_valid_flag(&modDispatchFlags, MOD_ADI_TUNER_STATUS_DISPATCH_VALID);
    UNLOCK(update);
}

void sxm_sxi8_update_nxp_tuner_status_dispatch(byte *b, int pl) {
    SXMByteBuff bparse, *bp;

    /* lets skip over header to start with msg payload */
    bp = sxm_bytebuff_init(&bparse, b, pl, SXI8_MSG_PAYLOAD_START_OFFSET);

    LOCK(update);
    moduleNxpTunerStatusDispatch.temperature = b2();
    moduleNxpTunerStatusDispatch.antennaDetected = b1();
    moduleNxpTunerStatusDispatch.antennaOverload = b1();
    moduleNxpTunerStatusDispatch.totalGain = b2();
    moduleNxpTunerStatusDispatch.rfGain = b1();
    moduleNxpTunerStatusDispatch.agcClipDet = b1();
    moduleNxpTunerStatusDispatch.ifGain = b1();
    GET_BYTE_ARRAY(moduleNxpTunerStatusDispatch.moduleID, UINT8);

    moduleNxpTunerStatusDispatch.majorVersion = b1();
    moduleNxpTunerStatusDispatch.minorVersion = b1();
    moduleNxpTunerStatusDispatch.adpllLock = b1();
    moduleNxpTunerStatusDispatch.adpllSettled = b1();
    moduleNxpTunerStatusDispatch.lockDetLevel = b1();
    moduleNxpTunerStatusDispatch.rfAgcFastattackOvlCounter = b4();
    moduleNxpTunerStatusDispatch.rfAgcAttackOvlCounter = b4();
    moduleNxpTunerStatusDispatch.rfAgcDecayUlCounter = b4();
    moduleNxpTunerStatusDispatch.agcFastDecayUnderloadCounter = b4();
    moduleNxpTunerStatusDispatch.ifAgcFastattackOvlCounter = b4();
    moduleNxpTunerStatusDispatch.ifAgcAttackOvlCounter = b4();
    moduleNxpTunerStatusDispatch.ifAgcDecayUlCounter = b4();
    moduleNxpTunerStatusDispatch.pdcDcIStatus = b2();
    moduleNxpTunerStatusDispatch.pdcDcQStatus = b2();
    moduleNxpTunerStatusDispatch.userDataFlag = b1();
    moduleNxpTunerStatusDispatch.syncMode = b1();
    moduleNxpTunerStatusDispatch.syncN = b1();
    moduleNxpTunerStatusDispatch.syncGood = b1();
    moduleNxpTunerStatusDispatch.rxerrFlag = b1();
    moduleNxpTunerStatusDispatch.iqcAgcVal = b1();
    moduleNxpTunerStatusDispatch.iqcGn0 = b1();
    moduleNxpTunerStatusDispatch.iqcGn1 = b1();
    moduleNxpTunerStatusDispatch.iiqcGn2 = b1();
    moduleNxpTunerStatusDispatch.iqcGn3 = b1();
    moduleNxpTunerStatusDispatch.iqcGn4 = b1();
    moduleNxpTunerStatusDispatch.iqcGn5 = b1();
    moduleNxpTunerStatusDispatch.iqcGn6 = b1();
    moduleNxpTunerStatusDispatch.iqcGn7 = b1();
    moduleNxpTunerStatusDispatch.iqcPh0 = b1();
    moduleNxpTunerStatusDispatch.iqcPh1 = b1();
    moduleNxpTunerStatusDispatch.iqcPh2 = b1();
    moduleNxpTunerStatusDispatch.iqcPh3 = b1();
    moduleNxpTunerStatusDispatch.iqcPh4 = b1();
    moduleNxpTunerStatusDispatch.iqcPh5 = b1();
    moduleNxpTunerStatusDispatch.iqcPh6 = b1();
    moduleNxpTunerStatusDispatch.iqcPh7 = b1();
    moduleNxpTunerStatusDispatch.basebandTemperature = b2();
    set_valid_flag(&modDispatchFlags, MOD_NXP_TUNER_STATUS_DISPATCH_VALID);
    UNLOCK(update);
}

void sxm_sxi8_update_bdcm_tuner_status_dispatch(byte *b, int pl) {
    SXMByteBuff bparse, *bp;

    /* lets skip over header to start with msg payload */
    bp = sxm_bytebuff_init(&bparse, b, pl, SXI8_MSG_PAYLOAD_START_OFFSET);

    LOCK(update);
    moduleBdcmTunerStatusDispatch.temperature = b2();
    moduleBdcmTunerStatusDispatch.antennaDetect = b1();
    moduleBdcmTunerStatusDispatch.antennaMode = b1();
    moduleBdcmTunerStatusDispatch.antennaOverCurrent = b1();
    moduleBdcmTunerStatusDispatch.antennaVddDetect = b1();
    moduleBdcmTunerStatusDispatch.rFAGCAttackTime = b2();
    moduleBdcmTunerStatusDispatch.rFAGCAttackThd = b2();
    moduleBdcmTunerStatusDispatch.rFAGCAttackStep = b2();
    moduleBdcmTunerStatusDispatch.rFAGCDecayTime = b2();
    moduleBdcmTunerStatusDispatch.rFAGCDecayThd = b2();
    moduleBdcmTunerStatusDispatch.rFAGCDecayStep = b2();
    moduleBdcmTunerStatusDispatch.rFAGCFastDecayTime = b2();
    moduleBdcmTunerStatusDispatch.rFAGCFastDecayThd = b2();
    moduleBdcmTunerStatusDispatch.rFAGCFastDecayStep = b2();
    moduleBdcmTunerStatusDispatch.rFAGCClipWndTime = b2();
    moduleBdcmTunerStatusDispatch.rFAGCClipWndThd = b2();
    moduleBdcmTunerStatusDispatch.rFAGCClipWndStep = b2();
    moduleBdcmTunerStatusDispatch.rFAGCSlewRate = b2();
    moduleBdcmTunerStatusDispatch.rFAGCPwrMeasureBW = b2();
    moduleBdcmTunerStatusDispatch.rFGain = b1();
    moduleBdcmTunerStatusDispatch.clipCount = b4();
    set_valid_flag(&modDispatchFlags, MOD_BDCM_TUNER_STATUS_DISPATCH_VALID);
    UNLOCK(update);
}

BOOL sxm_sxi8_update_data_service_status_dispatch(byte *b, int pl) {
    SXMByteBuff bparse, *bp;
    UINT16 dsi;
    BOOL rc = TRUE;

    /* lets skip over header to start with msg payload */
    bp = sxm_bytebuff_init(&bparse, b, pl, SXI8_MSG_PAYLOAD_START_OFFSET);

    LOCK(update);
    dsi = b2();
    /* range check on the DSI */
    if (dsi <= SXI8_DSI_CALLBACK_MAX_NUM) {
        moduleDataServiceStatusDispatch.dsi = dsi;
        moduleDataServiceStatusDispatch.status = b1();
        moduleDataServiceStatusDispatch.numDmi = b1();
        /* safety check on the count */
        if (moduleDataServiceStatusDispatch.numDmi > NUM_OF_DMI_MAX) {
            moduleDataServiceStatusDispatch.numDmi = NUM_OF_DMI_MAX;
        }

        GET_WORD_ARRAY(moduleDataServiceStatusDispatch.dmi, moduleDataServiceStatusDispatch.numDmi, UINT16);

        set_valid_flag(&modDispatchFlags, MOD_DATA_SERVICE_STATUS_DISPATCH_VALID);
    } else {
        rc = FALSE;
    }
    UNLOCK(update);

    return rc;
}

void sxm_sxi8_update_raw_data_packet_dispatch(byte *b, int pl) {
    SXMByteBuff bparse, *bp;

    /* lets skip over header to start with msg payload */
    bp = sxm_bytebuff_init(&bparse, b, pl, SXI8_MSG_PAYLOAD_START_OFFSET);

    LOCK(update);
    moduleRawDataPacketDispatch.dmi = b2();
    moduleRawDataPacketDispatch.numBytes = b2();

    if (moduleRawDataPacketDispatch.numBytes > MAX_RAW_DATA_PACKET_BYTES) {
        moduleRawDataPacketDispatch.numBytes = MAX_RAW_DATA_PACKET_BYTES;
    }
    GET_BYTE_ARRAY_1(moduleRawDataPacketDispatch.data, moduleRawDataPacketDispatch.numBytes, UINT8);

    set_valid_flag(&modDispatchFlags, MOD_RAW_DATA_PACKET_DISPATCH_VALID);
    UNLOCK(update);
}

void sxm_sxi8_update_queue_status_dispatch(byte *b, int pl) {
    SXMByteBuff bparse, *bp;

    /* lets skip over header to start with msg payload */
    bp = sxm_bytebuff_init(&bparse, b, pl, SXI8_MSG_PAYLOAD_START_OFFSET);

    LOCK(update);
    GET_WORD_ARRAY(moduleQueueStatusDispatch.msgsPut, MSGS_PUT_ENRIES_CNT, UINT16);
    GET_WORD_ARRAY(moduleQueueStatusDispatch.msgsDropped, MSGS_DROPPED_ENRIES_CNT, UINT16);

    set_valid_flag(&modDispatchFlags, MOD_QUEUE_STATUS_DISPATCH_VALID);
    UNLOCK(update);
}


void sxm_sxi8_update_hb_ate_dispatch(byte *b, int pl) {
    SXMByteBuff bparse, *bp;

    /* lets skip over header to start with msg payload */
    bp = sxm_bytebuff_init(&bparse, b, pl, SXI8_MSG_PAYLOAD_START_OFFSET);

    LOCK(update);
    moduleHighBandAteDispatch.mfc = b4();
    moduleHighBandAteDispatch.tunerStatus = b1();
    moduleHighBandAteDispatch.rFAGCBackoff = b1();
    moduleHighBandAteDispatch.iFAGCBackoff = b1();
    moduleHighBandAteDispatch.referenceFreqOffset = (INT16)b2();
    moduleHighBandAteDispatch.lockStatusA = b1();
    moduleHighBandAteDispatch.lockStatusB = b1();
    moduleHighBandAteDispatch.oLockStatus = b1();
    moduleHighBandAteDispatch.cnSat1A = b1();
    moduleHighBandAteDispatch.cnSat2A = b1();
    moduleHighBandAteDispatch.cnTerrA = b1();
    moduleHighBandAteDispatch.cnSat1B = b1();
    moduleHighBandAteDispatch.cnSat2B = b1();
    moduleHighBandAteDispatch.cnTerrB = b1();
    moduleHighBandAteDispatch.rSCodeWordsSatA = b4();
    moduleHighBandAteDispatch.rSUncorrWordsSatA = b4();
    moduleHighBandAteDispatch.rSCodeWordsTerrA = b4();
    moduleHighBandAteDispatch.rSUncorrWordsTerrA = b4();
    moduleHighBandAteDispatch.rSCodeWordsA = b4();
    moduleHighBandAteDispatch.rSUncorrWordsA = b4();
    moduleHighBandAteDispatch.rSCodeWordsSatB = b4();
    moduleHighBandAteDispatch.rSUncorrWordsSatB = b4();
    moduleHighBandAteDispatch.rSCodeWordsTerrB = b4();
    moduleHighBandAteDispatch.rSUncorrWordsTerrB = b4();
    moduleHighBandAteDispatch.rSCodeWordsB = b4();
    moduleHighBandAteDispatch.rSUncorrWordsB = b4();

    GET_INT_ARRAY(moduleHighBandAteDispatch.turboCodeWordA, SXM_ARCH_PIPE_CNT, UINT32);
    GET_INT_ARRAY(moduleHighBandAteDispatch.uncorrTurboCodeWordsA, SXM_ARCH_PIPE_CNT, UINT32);
    GET_INT_ARRAY(moduleHighBandAteDispatch.turboCodeWordB, SXM_ARCH_PIPE_CNT, UINT32);
    GET_INT_ARRAY(moduleHighBandAteDispatch.uncorrTurboCodeWordsB, SXM_ARCH_PIPE_CNT, UINT32);

    moduleHighBandAteDispatch.activeDemod = b1();

    set_valid_flag(&modDispatchFlags, MOD_HB_ATE_DISPATCH_VALID);
    UNLOCK(update);
}

void sxm_sxi8_update_lb_ate_dispatch(byte *b, int pl) {
    SXMByteBuff bparse, *bp;

    /* lets skip over header to start with msg payload */
    bp = sxm_bytebuff_init(&bparse, b, pl, SXI8_MSG_PAYLOAD_START_OFFSET);

    LOCK(update);
    moduleLowBandAteDispatch.mfc = b4();
    moduleLowBandAteDispatch.tunerStatus = b1();
    moduleLowBandAteDispatch.rFAGCBackoff = b1();
    moduleLowBandAteDispatch.iFAGCBackoff = b1();
    moduleLowBandAteDispatch.referenceFreqOffset = (INT16)b2();
    moduleLowBandAteDispatch.lockStatus = b1();
    moduleLowBandAteDispatch.oLockStatus = b1();
    moduleLowBandAteDispatch.cnSat1 = b1();
    moduleLowBandAteDispatch.cnSat2 = b1();
    moduleLowBandAteDispatch.cnTerr = b1();
    GET_INT_ARRAY(moduleLowBandAteDispatch.rSCodeWordsCluster, SXM_ARCH_CLUSTER_CNT, UINT32);
    GET_INT_ARRAY(moduleLowBandAteDispatch.rSUncorrWordsCluster, SXM_ARCH_CLUSTER_CNT, UINT32);
    moduleLowBandAteDispatch.rSCodeWords = b4();
    moduleLowBandAteDispatch.rSUncorrWords = b4();
    GET_INT_ARRAY(moduleLowBandAteDispatch.turboCodeWord, SXM_ARCH_PIPE_CNT, UINT32);
    GET_INT_ARRAY(moduleLowBandAteDispatch.uncorrTurboCodeWords, SXM_ARCH_PIPE_CNT, UINT32);
    moduleLowBandAteDispatch.activeDemod = b1();

    set_valid_flag(&modDispatchFlags, MOD_LB_ATE_DISPATCH_VALID);
    UNLOCK(update);
}

void sxm_sxi8_update_dsmt_data_packet_dispatch(byte *b, int pl) {
    SXMByteBuff bparse, *bp;
    UINT16 NumBytes_i;

    /* lets skip over header to start with msg payload */
    bp = sxm_bytebuff_init(&bparse, b, pl, SXI8_MSG_PAYLOAD_START_OFFSET);

    LOCK(update);

    /* get the number of bytes */
    NumBytes_i = b2();

    /* safety on number of bytes range */
    if ((NumBytes_i >= 1) && (NumBytes_i <= DSMT_DATA_PACKET_CNT)) {

        moduleDsmtDataPacketDispatch.NumBytes = NumBytes_i;
        GET_BYTE_ARRAY_1(moduleDsmtDataPacketDispatch.data, NumBytes_i, UINT8);

        set_valid_flag(&modDispatchFlags, MOD_DSMT_DATA_PACKET_DISPATCH_VALID);
    }

    UNLOCK(update);
}

void sxm_sxi8_update_scads_data_packet_dispatch(byte *b, int pl) {
    SXMByteBuff bparse, *bp;
    UINT16 NumBytes_i;

    /* lets skip over header to start with msg payload */
    bp = sxm_bytebuff_init(&bparse, b, pl, SXI8_MSG_PAYLOAD_START_OFFSET);

    LOCK(update);
    moduleScadsDataPacketDispatch.layer = b1();
    moduleScadsDataPacketDispatch.mfc = b4();

    /* get the number of bytes */
    NumBytes_i = b2();

    /* safety on number of bytes range */
    if ((NumBytes_i >= 1) && (NumBytes_i <= SCADS_DATA_PACKET_CNT)) {
        moduleScadsDataPacketDispatch.NumBytes = NumBytes_i;

        GET_BYTE_ARRAY_1(moduleScadsDataPacketDispatch.data, NumBytes_i, UINT8);

        set_valid_flag(&modDispatchFlags, MOD_SCADS_DATA_PACKET_DISPATCH_VALID);
    }

    UNLOCK(update);
}

void sxm_sxi8_update_channel_info_dispatch(byte *b, int pl) {
    SXMByteBuff bparse, *bp;
    UINT8 channelGroup_i, sidIdata_i;
    UINT16 sid_i;

    /* lets skip over header to start with msg payload */
    bp = sxm_bytebuff_init(&bparse, b, pl, SXI8_MSG_PAYLOAD_START_OFFSET);

    LOCK(update);

    channelGroup_i = b1();

    /* safety check on the channelGroup  */
    if (channelGroup_i < NUM_OF_CHANNEL_GROUPS) {
        moduleChannelInfoDispatch[channelGroup_i].channelGroup = channelGroup_i;

        /* get the SID information */
        for (sid_i = 0; sid_i < SIDS_PER_CH_INFO_GROUP; sid_i++) {
            for (sidIdata_i = 0; sidIdata_i < SID_INFO_DATA_CNT; sidIdata_i++) {
                moduleChannelInfoDispatch[channelGroup_i].sidIData[sid_i][sidIdata_i] = b1();
            }
        }
        /* set the vaild flag */
        set_valid_flag(&modDispatchFlags, validFlagsForChannelInfoGroup[channelGroup_i]);
    }
    UNLOCK(update);
}

void sxm_sxi8_update_bic_status_dispatch(byte *b, int pl) {
    SXMByteBuff bparse, *bp;

    /* lets skip over header to start with msg payload */
    bp = sxm_bytebuff_init(&bparse, b, pl, SXI8_MSG_PAYLOAD_START_OFFSET);

    LOCK(update);

    moduleBicStatusDispatch.invalidLayer = b1();
    GET_BYTE_ARRAY(moduleBicStatusDispatch.nullDataPtr, UINT8);
    GET_BYTE_ARRAY(moduleBicStatusDispatch.invalidNBytes, UINT8);
    GET_INT_ARRAY(moduleBicStatusDispatch.packetsRcvd, SXM_ARCH_NUM_LAYER, UINT32);
    GET_BYTE_ARRAY(moduleBicStatusDispatch.packetsErred, UINT8);
    GET_INT_ARRAY(moduleBicStatusDispatch.msgRcvd0, BIC_STATUS_MSG_RCVT_CNT, UINT32);
    GET_INT_ARRAY(moduleBicStatusDispatch.msgRcvd1, BIC_STATUS_MSG_RCVT_CNT, UINT32);
    GET_INT_ARRAY(moduleBicStatusDispatch.msgRcvd2, BIC_STATUS_MSG_RCVT_CNT, UINT32);
    GET_INT_ARRAY(moduleBicStatusDispatch.msgRcvd3, BIC_STATUS_MSG_RCVT_CNT, UINT32);
    GET_BYTE_ARRAY(moduleBicStatusDispatch.msgErred0, UINT8);
    GET_BYTE_ARRAY(moduleBicStatusDispatch.msgErred1, UINT8);
    GET_BYTE_ARRAY(moduleBicStatusDispatch.msgErred2, UINT8);
    GET_BYTE_ARRAY(moduleBicStatusDispatch.msgErred3, UINT8);
    moduleBicStatusDispatch.maxBicProcessingTime = b2();

    set_valid_flag(&modDispatchFlags, MOD_BIC_STATUS_DISPATCH_VALID);
    UNLOCK(update);
}

void sxm_sxi8_update_cap_status_dispatch(byte *b, int pl) {
    SXMByteBuff bparse, *bp;

    /* lets skip over header to start with msg payload */
    bp = sxm_bytebuff_init(&bparse, b, pl, SXI8_MSG_PAYLOAD_START_OFFSET);

    LOCK(update);

    moduleCapStatusDispatch.summaryStatus = b1();
    moduleCapStatusDispatch.bootStatus = b2();
    moduleCapStatusDispatch.iRQsServiced = b4();
    moduleCapStatusDispatch.indicationIRQs = b4();
    moduleCapStatusDispatch.stateChangeInd = b1();
    moduleCapStatusDispatch.userStateChanges = b1();
    moduleCapStatusDispatch.powerUpRequests = b2();
    moduleCapStatusDispatch.powerUpResponses = b2();
    moduleCapStatusDispatch.powerUpRejects = b1();
    moduleCapStatusDispatch.powerUpTimeouts = b1();
    moduleCapStatusDispatch.powerUpMaxTime = b2();
    moduleCapStatusDispatch.powerDownRequests = b2();
    moduleCapStatusDispatch.powerDownResponses = b2();
    moduleCapStatusDispatch.powerDownRejects = b1();
    moduleCapStatusDispatch.powerDownTimeouts = b1();
    moduleCapStatusDispatch.powerDownMaxTime = b2();
    moduleCapStatusDispatch.pingRequests = b2();
    moduleCapStatusDispatch.pingResponses = b2();
    moduleCapStatusDispatch.pingRejects = b1();
    moduleCapStatusDispatch.pingTimeouts = b1();
    moduleCapStatusDispatch.pingMaxTime = b2();
    moduleCapStatusDispatch.identityRequests = b2();
    moduleCapStatusDispatch.identityResponses = b2();
    moduleCapStatusDispatch.identityRejects = b1();
    moduleCapStatusDispatch.identityTimeouts = b1();
    moduleCapStatusDispatch.identityMaxTime = b2();
    moduleCapStatusDispatch.userStateRequests = b2();
    moduleCapStatusDispatch.userStateResponses = b2();
    moduleCapStatusDispatch.userStateRejects = b1();
    moduleCapStatusDispatch.userStateTimeouts = b1();
    moduleCapStatusDispatch.userStateMaxTime = b2();
    moduleCapStatusDispatch.lBTODRequests = b2();
    moduleCapStatusDispatch.lBTODResponses = b2();
    moduleCapStatusDispatch.lBTODRejects = b1();
    moduleCapStatusDispatch.iBTODTimeouts = b1();
    moduleCapStatusDispatch.lBTODMaxTime = b2();
    moduleCapStatusDispatch.containerRequests = b2();
    moduleCapStatusDispatch.containerResponses = b2();
    moduleCapStatusDispatch.containerRejects = b1();
    moduleCapStatusDispatch.containerTimeouts = b1();
    moduleCapStatusDispatch.containerMaxTime = b2();
    moduleCapStatusDispatch.factoryActivationRequests = b2();
    moduleCapStatusDispatch.factoryActivationResponses = b2();
    moduleCapStatusDispatch.factoryActivationRejects = b1();
    moduleCapStatusDispatch.factoryActivationTimeouts = b1();
    moduleCapStatusDispatch.factoryActivationMaxTime = b2();
    moduleCapStatusDispatch.challengeRequests = b2();
    moduleCapStatusDispatch.challengeResponses = b2();
    moduleCapStatusDispatch.challengeRejects = b1();
    moduleCapStatusDispatch.challengeTimeouts = b1();
    moduleCapStatusDispatch.challengeMaxTime = b2();
    moduleCapStatusDispatch.clusterMapRequests = b2();
    moduleCapStatusDispatch.clusterMapResponses = b2();
    moduleCapStatusDispatch.clusterMapRejects = b1();
    moduleCapStatusDispatch.clusterMapTimeouts = b1();
    moduleCapStatusDispatch.clusterMapMaxTime = b2();
    moduleCapStatusDispatch.signedRequests = b2();
    moduleCapStatusDispatch.signedResponses = b2();
    moduleCapStatusDispatch.signedRejects = b1();
    moduleCapStatusDispatch.signedTimeouts = b1();
    moduleCapStatusDispatch.signedMaxTime = b2();
    moduleCapStatusDispatch.diagRequests = b2();
    moduleCapStatusDispatch.diagResponses = b2();
    moduleCapStatusDispatch.diagRejects = b1();
    moduleCapStatusDispatch.diagTimeouts = b1();
    moduleCapStatusDispatch.diagMaxTime = b2();
    moduleCapStatusDispatch.hBDecryptRequests = b2();
    moduleCapStatusDispatch.hBDecryptResponses = b2();
    moduleCapStatusDispatch.hBDecryptRejects = b1();
    moduleCapStatusDispatch.hBDecryptTimeouts = b1();
    moduleCapStatusDispatch.hBDecryptMaxTime = b2();
    moduleCapStatusDispatch.lBDecryptRequests = b2();
    moduleCapStatusDispatch.lBDecryptResponses = b2();
    moduleCapStatusDispatch.lBDecryptRejects = b1();
    moduleCapStatusDispatch.LBDecryptTimeouts = b1();
    moduleCapStatusDispatch.LBDecryptMaxTime = b2();
    moduleCapStatusDispatch.cmdRspMismatches = b1();
    moduleCapStatusDispatch.imageABI = b4();
    moduleCapStatusDispatch.imageVersion = b4();
    moduleCapStatusDispatch.imageDate = b4();
    moduleCapStatusDispatch.imageType = b4();
    moduleCapStatusDispatch.rOMABI = b4();
    moduleCapStatusDispatch.rOMVersion = b4();
    moduleCapStatusDispatch.rOMDate = b4();
    moduleCapStatusDispatch.hLSDecryptRequests = b2();
    moduleCapStatusDispatch.hLSDecryptResponses = b2();
    moduleCapStatusDispatch.hLSDecryptRejects = b1();
    moduleCapStatusDispatch.hLSDecryptTimeouts = b1();
    moduleCapStatusDispatch.hLSDecryptMaxTime = b2();
    set_valid_flag(&modDispatchFlags, MOD_CAP_STATUS_DISPATCH_VALID);
    UNLOCK(update);
}

void sxm_sxi8_update_tune_mix_track_evaluation_dispatch(byte *b, int pl) {
    SXMByteBuff bparse, *bp;
    UINT8 i, j;

    /* lets skip over header to start with msg payload */
    bp = sxm_bytebuff_init(&bparse, b, pl, SXI8_MSG_PAYLOAD_START_OFFSET);

    LOCK(update);

    moduleTuneMixTrackEvaluationDispatch.numCuts = b1();
    for (i = 0; i < moduleTuneMixTrackEvaluationDispatch.numCuts; i++) {
        moduleTuneMixTrackEvaluationDispatch.cutInfo[i].sid = b2();
        moduleTuneMixTrackEvaluationDispatch.cutInfo[i].cutData = b2();
        moduleTuneMixTrackEvaluationDispatch.cutInfo[i].cutRestrict = b1();
        for (j = 0; j < (sizeof(moduleTuneMixTrackEvaluationDispatch.cutInfo[0].cutScore) / sizeof(moduleTuneMixTrackEvaluationDispatch.cutInfo[0].cutScore[0])); j++) {
            moduleTuneMixTrackEvaluationDispatch.cutInfo[i].cutScore[j] = b1();
        }
    }

    set_valid_flag(&modDispatchFlags, MOD_TUNE_MIX_TRACK_EVALUATION_DISPATCH_VALID);
    UNLOCK(update);
}

void sxm_sxi8_update_cn_status_dispatch(byte *b, int pl) {
    SXMByteBuff bparse, *bp;

    /* lets skip over header to start with msg payload */
    bp = sxm_bytebuff_init(&bparse, b, pl, SXI8_MSG_PAYLOAD_START_OFFSET);

    LOCK(update);

    moduleCnStatusDispatch.hBCNSat1A = b2();
    moduleCnStatusDispatch.hBCNSat2A = b2();
    moduleCnStatusDispatch.hBCNTerrA = b2();
    moduleCnStatusDispatch.hBCNSat1B = b2();
    moduleCnStatusDispatch.hBCNSat2B = b2();
    moduleCnStatusDispatch.hBCNTerrB = b2();
    moduleCnStatusDispatch.lBCNSat1 = b2();
    moduleCnStatusDispatch.lBCNSat2 = b2();
    moduleCnStatusDispatch.lBCNTerr = b2();

    set_valid_flag(&modDispatchFlags, MOD_CN_STATUS_DISPATCH_VALID);

    UNLOCK(update);

}

void sxm_sxi8_update_avs_status_dispatch(byte *b, int pl) {
    SXMByteBuff bparse, *bp;

    /* lets skip over header to start with msg payload */
    bp = sxm_bytebuff_init(&bparse, b, pl, SXI8_MSG_PAYLOAD_START_OFFSET);

    LOCK(update);

    moduleAvsStatusDispatch.controlReg = b2();
    moduleAvsStatusDispatch.iOControlReg = b2();
    moduleAvsStatusDispatch.voltageReg = b2();
    moduleAvsStatusDispatch.temperatureReg = b2();
    moduleAvsStatusDispatch.resetReg = b2();
    moduleAvsStatusDispatch.aVSVoltage = b2();
    moduleAvsStatusDispatch.binVoltage = b2();
    moduleAvsStatusDispatch.pWMFrequency = b2();
    moduleAvsStatusDispatch.pWMDutyCycle = b2();
    moduleAvsStatusDispatch.ActiveBin = b1();
    moduleAvsStatusDispatch.DeviceID = b4();

    set_valid_flag(&modDispatchFlags, MOD_AVS_STATUS_DISPATCH_VALID);

    UNLOCK(update);

}
/*******************************************************************************
*
* Function    : sxm_sxi8_global_start
*
* Description : This function initializes the global data structures which are used
*               to store data received from the SXM module (channel names, artist name,
*               song title,...) and initializes the SXI cycle file which used to store
*               SXI Sports League table, Sports Team table, Traffic/Weather City table,
*               and featured favorite table.
*
*
* Parameters  : None
*
*
* Returns     : status -    SXM_E_NOENT for failure or SXM_E_OK for successful
*                           initialization which is reading and loading Cfile.
*
*******************************************************************************/
int sxm_sxi8_global_start(void) {

    int rc = SXM_E_OK;

    /* Is the the service stopped ? */
    if (status.service != SXM_SERVICE_OK) {

        /* initialize the data structure valid mask which is used to determine if
        the data is received from the SXM module */
        sxm_sxi8_global_init();

        /* service is now started */
        status.service = SXM_SERVICE_OK;

    } else
        rc = SXM_E_STATE;

    return rc;
}

/*******************************************************************************
*
* Function    : sxm_sxi8_global_stop
*
* Description : This function stops the collection of SXM module global data
*
*
* Parameters  : None
*
*
* Returns     : rc -            SXM_E_OK for successful, else failure
*
*******************************************************************************/
int sxm_sxi8_global_stop(void) {

    int rc = SXM_E_OK;

    /* Is the the service stopped ? */
    if (status.service == SXM_SERVICE_OK) {

        /* initialize the data structure valid mask which is used to determine if
        the data is received from the SXM module */
        sxm_sxi8_global_init();

        /* service is now stopped */
        status.service = SXM_SERVICE_STOPPED;

    } else
        rc = SXM_E_STATE;

    return rc;
}

/**************************************************************************/
/******* SXI8 RESPONSES TO HOST INITIATED DISPATCHES EXTRACTION API *******/
/**************************************************************************/

int sxm_sxi8_config_response_extract(SXMModuleConfigResponse *ret) {
    IF_SERVICE_NOT_OK_RETURN(SXM_E_STATE);
    IF_NULL_RETURN(ret, SXM_E_FAULT);
    if (!is_response_info_valid(MOD_CONFIG_RESPONSE_VALID)) { return SXM_E_NOENT; }
    ASSIGN_SAFE(*ret, moduleConfigResponse);
    return SXM_E_OK;
}

int sxm_sxi8_generic_response_extract(SXMModuleGenericResponse *ret) {
    IF_SERVICE_NOT_OK_RETURN(SXM_E_STATE);
    IF_NULL_RETURN(ret, SXM_E_FAULT);
    if (!is_response_info_valid(MOD_GENERIC_RESPONSE_VALID)) { return SXM_E_NOENT; }
    ASSIGN_SAFE(*ret, moduleGenericResponse);
    return SXM_E_OK;
}

int sxm_sxi8_power_down_response_extract(SXMModulePowerDownResponse *ret) {
    IF_SERVICE_NOT_OK_RETURN(SXM_E_STATE);
    IF_NULL_RETURN(ret, SXM_E_FAULT);
    if (!is_response_info_valid(MOD_POWER_DOWN_RESPONSE_VALID)) { return SXM_E_NOENT; }
    ASSIGN_SAFE(*ret, modulePowerDownResponse);
    return SXM_E_OK;
}

int sxm_sxi8_package_response_extract(SXMModulePackageResponse *ret) {
    IF_SERVICE_NOT_OK_RETURN(SXM_E_STATE);
    IF_NULL_RETURN(ret, SXM_E_FAULT);
    if (!is_response_info_valid(MOD_PACKAGE_RESPONSE_VALID)) { return SXM_E_NOENT; }
    ASSIGN_SAFE(*ret, modulePackageResponse);
    return SXM_E_OK;
}

int sxm_sxi8_package_error_response_extract(SXMModulePackageErrorResponse *ret) {
    IF_SERVICE_NOT_OK_RETURN(SXM_E_STATE);
    IF_NULL_RETURN(ret, SXM_E_FAULT);
    if (!is_response_info_valid(MOD_PACKAGE_ERROR_RESPONSE_VALID)) { return SXM_E_NOENT; }
    ASSIGN_SAFE(*ret, modulePackageErrorResponse);
    return SXM_E_OK;
}

int sxm_sxi8_ip_device_auth_response_extract(SXMModuleIpDeviceAuthResponse *ret) {
    IF_SERVICE_NOT_OK_RETURN(SXM_E_STATE);
    IF_NULL_RETURN(ret, SXM_E_FAULT);
    if (!is_response_info_valid(MOD_IP_DEVICE_AUTH_RESPONSE_VALID)) { return SXM_E_NOENT; }
    ASSIGN_SAFE(*ret, moduleIpDeviceAuthResponse);
    return SXM_E_OK;
}

int sxm_sxi8_ip_device_auth_error_response_extract(SXMModuleIpDeviceAuthErrorResponse *ret) {
    IF_SERVICE_NOT_OK_RETURN(SXM_E_STATE);
    IF_NULL_RETURN(ret, SXM_E_FAULT);
    if (!is_response_info_valid(MOD_IP_DEVICE_AUTH_ERROR_RESPONSE_VALID)) { return SXM_E_NOENT; }
    ASSIGN_SAFE(*ret, moduleIpDeviceAuthErrorResponse);
    return SXM_E_OK;
}

int sxm_sxi8_auth_pellet_response_extract(SXMModuleAuthPelletResponse *ret) {
    IF_SERVICE_NOT_OK_RETURN(SXM_E_STATE);
    IF_NULL_RETURN(ret, SXM_E_FAULT);
    if (!is_response_info_valid(MOD_AUTH_PELLET_RESPONSE_VALID)) { return SXM_E_NOENT; }
    ASSIGN_SAFE(*ret, moduleAuthPelletResponse);
    return SXM_E_OK;
}

int sxm_sxi8_auth_pellet_error_response_extract(SXMModuleAuthPelletErrorResponse *ret) {
    IF_SERVICE_NOT_OK_RETURN(SXM_E_STATE);
    IF_NULL_RETURN(ret, SXM_E_FAULT);
    if (!is_response_info_valid(MOD_AUTH_PELLET_ERROR_RESPONSE_VALID)) { return SXM_E_NOENT; }
    ASSIGN_SAFE(*ret, moduleAuthPelletErrorResponse);
    return SXM_E_OK;
}

int sxm_sxi8_ca_container_error_response_extract(SXMModuleCaContainerErrorResponse *ret) {
    IF_SERVICE_NOT_OK_RETURN(SXM_E_STATE);
    IF_NULL_RETURN(ret, SXM_E_FAULT);
    if (!is_response_info_valid(MOD_CA_CONTAINER_ERROR_RESPONSE_VALID)) { return SXM_E_NOENT; }
    ASSIGN_SAFE(*ret, moduleCaContainerErrorResponse);
    return SXM_E_OK;
}

int sxm_sxi8_status_monitor_error_response_extract(SXMModuleStatusMonitorErrorResponse *ret) {
    IF_SERVICE_NOT_OK_RETURN(SXM_E_STATE);
    IF_NULL_RETURN(ret, SXM_E_FAULT);
    if (!is_response_info_valid(MOD_STATUS_MONITOR_ERROR_RESPONSE_VALID)) { return SXM_E_NOENT; }
    ASSIGN_SAFE(*ret, moduleStatusMonitorErrorResponse);
    return SXM_E_OK;
}

int sxm_sxi8_audio_select_error_response_extract(SXMModuleAudioSelectErrorResponse *ret) {
    IF_SERVICE_NOT_OK_RETURN(SXM_E_STATE);
    IF_NULL_RETURN(ret, SXM_E_FAULT);
    if (!is_response_info_valid(MOD_AUDIO_SELECT_ERROR_RESPONSE_VALID)) { return SXM_E_NOENT; }
    ASSIGN_SAFE(*ret, moduleAudioSelectErrorResponse);
    return SXM_E_OK;
}

int sxm_sxi8_playback_control_error_response_extract(SXMModulePlaybackControlErrorResponse *ret) {
    IF_SERVICE_NOT_OK_RETURN(SXM_E_STATE);
    IF_NULL_RETURN(ret, SXM_E_FAULT);
    if (!is_response_info_valid(MOD_PLAYBACK_CONTROL_ERROR_RESPONSE_VALID)) { return SXM_E_NOENT; }
    ASSIGN_SAFE(*ret, modulePlaybackControlErrorResponse);
    return SXM_E_OK;
}

int sxm_sxi8_alert_packet_error_response_extract(SXMModuleAlertPacketErrrorResponse *ret) {
    IF_SERVICE_NOT_OK_RETURN(SXM_E_STATE);
    IF_NULL_RETURN(ret, SXM_E_FAULT);
    if (!is_response_info_valid(MOD_ALERT_PACKET_ERROR_RESPONSE_VALID)) { return SXM_E_NOENT; }
    ASSIGN_SAFE(*ret, moduleAlertPacketErrrorResponse);
    return SXM_E_OK;
}

int sxm_sxi8_audio_volume_error_response_extract(SXMModuleAudioVolumeErrorResponse *ret) {
    IF_SERVICE_NOT_OK_RETURN(SXM_E_STATE);
    IF_NULL_RETURN(ret, SXM_E_FAULT);
    if (!is_response_info_valid(MOD_AUDIO_VOLUME_ERROR_RESPONSE_VALID)) { return SXM_E_NOENT; }
    ASSIGN_SAFE(*ret, moduleAudioVolumeErrorResponse);
    return SXM_E_OK;
}

int sxm_sxi8_audio_mute_error_response_extract(SXMModuleAudioMuteErrorResponse *ret) {
    IF_SERVICE_NOT_OK_RETURN(SXM_E_STATE);
    IF_NULL_RETURN(ret, SXM_E_FAULT);
    if (!is_response_info_valid(MOD_AUDIO_MUTE_ERROR_RESPONSE_VALID)) { return SXM_E_NOENT; }
    ASSIGN_SAFE(*ret, moduleAudioMuteErrorResponse);
    return SXM_E_OK;
}

int sxm_sxi8_audio_tone_error_response_extract(SXMModuleAudioToneErrorResponse *ret) {
    IF_SERVICE_NOT_OK_RETURN(SXM_E_STATE);
    IF_NULL_RETURN(ret, SXM_E_FAULT);
    if (!is_response_info_valid(MOD_AUDIO_TONE_ERROR_RESPONSE_VALID)) { return SXM_E_NOENT; }
    ASSIGN_SAFE(*ret, moduleAudioToneErrorResponse);
    return SXM_E_OK;
}

int sxm_sxi8_audio_equalizer_error_response_extract(SXMModuleAudioEqualizerErrorResponse *ret) {
    IF_SERVICE_NOT_OK_RETURN(SXM_E_STATE);
    IF_NULL_RETURN(ret, SXM_E_FAULT);
    if (!is_response_info_valid(MOD_AUDIO_EQUALIZER_ERROR_RESPONSE_VALID)) { return SXM_E_NOENT; }
    ASSIGN_SAFE(*ret, moduleAudioEqualizerErrorResponse);
    return SXM_E_OK;
}

int sxm_sxi8_fwu_start_response_extract(SXMModuleFwuStartResponse *ret) {
    IF_SERVICE_NOT_OK_RETURN(SXM_E_STATE);
    IF_NULL_RETURN(ret, SXM_E_FAULT);
    if (!is_response_info_valid(MOD_FWU_START_RESPONSE_VALID)) { return SXM_E_NOENT; }
    ASSIGN_SAFE(*ret, moduleFwuStartResponse);
    return SXM_E_OK;
}

int sxm_sxi8_fwu_start_error_response_extract(SXMModuleFwuStartErrorResponse *ret) {
    IF_SERVICE_NOT_OK_RETURN(SXM_E_STATE);
    IF_NULL_RETURN(ret, SXM_E_FAULT);
    if (!is_response_info_valid(MOD_FWU_START_ERROR_RESPONSE_VALID)) { return SXM_E_NOENT; }
    ASSIGN_SAFE(*ret, moduleFwuStartErrorResponse);
    return SXM_E_OK;
}

int sxm_sxi8_fwu_packet_response_extract(SXMModuleFwuPacketResponse *ret) {
    IF_SERVICE_NOT_OK_RETURN(SXM_E_STATE);
    IF_NULL_RETURN(ret, SXM_E_FAULT);
    if (!is_response_info_valid(MOD_FWU_PACKET_RESPONSE_VALID)) { return SXM_E_NOENT; }
    ASSIGN_SAFE(*ret, moduleFwuPacketResponse);
    return SXM_E_OK;
}

int sxm_sxi8_fwu_packet_error_response_extract(SXMModuleFwuPacketErrorResponse *ret) {
    IF_SERVICE_NOT_OK_RETURN(SXM_E_STATE);
    IF_NULL_RETURN(ret, SXM_E_FAULT);
    if (!is_response_info_valid(MOD_FWU_PACKET_ERROR_RESPONSE_VALID)) { return SXM_E_NOENT; }
    ASSIGN_SAFE(*ret, moduleFwuPacketErrorResponse);
    return SXM_E_OK;
}

int sxm_sxi8_data_service_monitor_error_response_extract(SXMModuleDataServiceMonitorErrorResponse *ret) {
    IF_SERVICE_NOT_OK_RETURN(SXM_E_STATE);
    IF_NULL_RETURN(ret, SXM_E_FAULT);
    if (!is_response_info_valid(MOD_DATA_SERVICE_MONITOR_ERROR_RESPONSE_VALID)) { return SXM_E_NOENT; }
    ASSIGN_SAFE(*ret, moduleDataServiceMonitorErrorResponse);
    return SXM_E_OK;
}

int sxm_sxi8_sports_flash_configure_error_response_extract(SXMModuleSportsFlashConfigureErrorResponse *ret) {
    IF_SERVICE_NOT_OK_RETURN(SXM_E_STATE);
    IF_NULL_RETURN(ret, SXM_E_FAULT);
    if (!is_response_info_valid(MOD_SPORTS_FLASH_CONFIGURE_ERROR_RESPONSE_VALID)) { return SXM_E_NOENT; }
    ASSIGN_SAFE(*ret, moduleSportsFlashConfigureErrorResponse);
    return SXM_E_OK;
}

int sxm_sxi8_smart_fav_configure_error_response_extract(SXMModuleSmartFavConfigureErrorResponse *ret) {
    IF_SERVICE_NOT_OK_RETURN(SXM_E_STATE);
    IF_NULL_RETURN(ret, SXM_E_FAULT);
    if (!is_response_info_valid(MOD_SMART_FAV_CONFIGURE_ERROR_RESPONSE_VALID)) { return SXM_E_NOENT; }
    ASSIGN_SAFE(*ret, moduleSmartFavConfigureErrorResponse);
    return SXM_E_OK;
}

int sxm_sxi8_authorization_diag_pellet_response_extract(SXMModuleAuthorizationDiagPelletResponse *ret) {
    IF_SERVICE_NOT_OK_RETURN(SXM_E_STATE);
    IF_NULL_RETURN(ret, SXM_E_FAULT);
    if (!is_response_info_valid(MOD_AUTHORIZATON_DIAG_PELLET_RESPONSE_VALID)) { return SXM_E_NOENT; }
    ASSIGN_SAFE(*ret, moduleAuthorizationDiagPelletResponse);
    return SXM_E_OK;
}

int sxm_sxi8_authorization_diag_pellet_error_response_extract(SXMModuleAuthorizationDiagPelletErrorResponse *ret) {
    IF_SERVICE_NOT_OK_RETURN(SXM_E_STATE);
    IF_NULL_RETURN(ret, SXM_E_FAULT);
    if (!is_response_info_valid(MOD_AUTHORIZATON_DIAG_PELLET_ERROR_RESPONSE_VALID)) { return SXM_E_NOENT; }
    ASSIGN_SAFE(*ret, moduleAuthorizationDiagPelletErrorResponse);
    return SXM_E_OK;
}

int sxm_sxi8_ca_diagnostic_mode_error_response_extract(SXMModuleCaDiagnosticModeErrorResponse *ret) {
    IF_SERVICE_NOT_OK_RETURN(SXM_E_STATE);
    IF_NULL_RETURN(ret, SXM_E_FAULT);
    if (!is_response_info_valid(MOD_CA_DIAGNOSTIC_MODE_ERROR_RESPONSE_VALID)) { return SXM_E_NOENT; }
    ASSIGN_SAFE(*ret, moduleCaDiagnosticModeErrorResponse);
    return SXM_E_OK;
}

int sxm_sxi8_set_production_data_error_response_extract(SXMModuleSetProductionDataErrorResponse *ret) {
    IF_SERVICE_NOT_OK_RETURN(SXM_E_STATE);
    IF_NULL_RETURN(ret, SXM_E_FAULT);
    if (!is_response_info_valid(MOD_SET_PRODUCTION_DATA_ERROR_RESPONSE_VALID)) { return SXM_E_NOENT; }
    ASSIGN_SAFE(*ret, moduleSetProductionDataErrorResponse);
    return SXM_E_OK;
}

int sxm_sxi8_set_service_data_error_response_extract(SXMModuleSetServiceDataErrorResponse *ret) {
    IF_SERVICE_NOT_OK_RETURN(SXM_E_STATE);
    IF_NULL_RETURN(ret, SXM_E_FAULT);
    if (!is_response_info_valid(MOD_SET_SERVICE_DATA_ERROR_RESPONSE_VALID)) { return SXM_E_NOENT; }
    ASSIGN_SAFE(*ret, moduleSetServiceDataErrorResponse);
    return SXM_E_OK;
}

int sxm_sxi8_get_service_data_response_extract(SXMModuleGetServiceDataResponse *ret) {
    IF_SERVICE_NOT_OK_RETURN(SXM_E_STATE);
    IF_NULL_RETURN(ret, SXM_E_FAULT);
    if (!is_response_info_valid(MOD_GET_SERVICE_DATA_RESPONSE_VALID)) { return SXM_E_NOENT; }
    ASSIGN_SAFE(*ret, moduleGetServiceDataResponse);
    return SXM_E_OK;
}

int sxm_sxi8_write_memory_error_response_extract(SXMModuleWriteMemoryErrorResponse *ret) {
    IF_SERVICE_NOT_OK_RETURN(SXM_E_STATE);
    IF_NULL_RETURN(ret, SXM_E_FAULT);
    if (!is_response_info_valid(MOD_WRITE_MEMORY_ERROR_RESPONSE_VALID)) { return SXM_E_NOENT; }
    ASSIGN_SAFE(*ret, moduleWriteMemoryErrorResponse);
    return SXM_E_OK;
}

int sxm_sxi8_write_serial_flash_error_response_extract(SXMModuleWriteSerialFlashErrorResponse *ret) {
    IF_SERVICE_NOT_OK_RETURN(SXM_E_STATE);
    IF_NULL_RETURN(ret, SXM_E_FAULT);
    if (!is_response_info_valid(MOD_WRITE_SERIAL_FLASH_ERROR_RESPONSE_VALID)) { return SXM_E_NOENT; }
    ASSIGN_SAFE(*ret, moduleWriteSerialFlashErrorResponse);
    return SXM_E_OK;
}

int sxm_sxi8_read_memory_response_extract(SXMModuleReadMemoryResponse *ret) {
    IF_SERVICE_NOT_OK_RETURN(SXM_E_STATE);
    IF_NULL_RETURN(ret, SXM_E_FAULT);
    if (!is_response_info_valid(MOD_READ_MEMORY_RESPONSE_VALID)) { return SXM_E_NOENT; }
    ASSIGN_SAFE(*ret, moduleReadMemoryResponse);
    return SXM_E_OK;
}

int sxm_sxi8_read_serial_flash_response_extract(SXMModuleReadSerialFlashResponse *ret) {
    IF_SERVICE_NOT_OK_RETURN(SXM_E_STATE);
    IF_NULL_RETURN(ret, SXM_E_FAULT);
    if (!is_response_info_valid(MOD_READ_SERIAL_FLASH_RESPONSE_VALID)) { return SXM_E_NOENT; }
    ASSIGN_SAFE(*ret, moduleReadSerialFlashResponse);
    return SXM_E_OK;
}

int sxm_sxi8_write_tuner_data_error_response_extract(SXMModuleWriteTunerDataErrorResponse *ret) {
    IF_SERVICE_NOT_OK_RETURN(SXM_E_STATE);
    IF_NULL_RETURN(ret, SXM_E_FAULT);
    if (!is_response_info_valid(MOD_WRITE_TUNER_DATA_ERROR_RESPONSE_VALID)) { return SXM_E_NOENT; }
    ASSIGN_SAFE(*ret, moduleWriteTunerDataErrorResponse);
    return SXM_E_OK;
}

int sxm_sxi8_read_adi_tuner_data_response_extract(SXMModuleReadAdiTunerDataResponse *ret) {
    IF_SERVICE_NOT_OK_RETURN(SXM_E_STATE);
    IF_NULL_RETURN(ret, SXM_E_FAULT);
    if (!is_response_info_valid(MOD_READ_ADI_TUNER_DATA_RESPONSE_VALID)) { return SXM_E_NOENT; }
    ASSIGN_SAFE(*ret, moduleReadAdiTunerDataResponse);
    return SXM_E_OK;
}

int sxm_sxi8_read_nxp_tuner_data_response_extract(SXMModuleReadNxpTunerDataResponse *ret) {
    IF_SERVICE_NOT_OK_RETURN(SXM_E_STATE);
    IF_NULL_RETURN(ret, SXM_E_FAULT);
    if (!is_response_info_valid(MOD_READ_NXP_TUNER_DATA_RESPONSE_VALID)) { return SXM_E_NOENT; }
    ASSIGN_SAFE(*ret, moduleReadNxpTunerDataResponse);
    return SXM_E_OK;
}

int sxm_sxi8_read_broadcom_tuner_data_response_extract(SXMModuleReadBroadcomTunerDataResponse *ret) {
    IF_SERVICE_NOT_OK_RETURN(SXM_E_STATE);
    IF_NULL_RETURN(ret, SXM_E_FAULT);
    if (!is_response_info_valid(MOD_READ_BDCM_TUNER_DATA_RESPONSE_VALID)) { return SXM_E_NOENT; }
    ASSIGN_SAFE(*ret, moduleReadBroadcomTunerDataResponse);
    return SXM_E_OK;
}

int sxm_sxi8_tuner_command_response_extract(SXMModuleTunerCommandResponse *ret) {
    IF_SERVICE_NOT_OK_RETURN(SXM_E_STATE);
    IF_NULL_RETURN(ret, SXM_E_FAULT);
    if (!is_response_info_valid(MOD_TUNER_COMMAND_RESPONSE_VALID)) { return SXM_E_NOENT; }
    ASSIGN_SAFE(*ret, moduleTunerCommandResponse);
    return SXM_E_OK;
}

int sxm_sxi8_tunnel_response_extract(SXMModuleTunnelResponse *ret) {
    IF_SERVICE_NOT_OK_RETURN(SXM_E_STATE);
    IF_NULL_RETURN(ret, SXM_E_FAULT);
    if (!is_response_info_valid(MOD_TUNNEL_RESPONSE_VALID)) { return SXM_E_NOENT; }
    ASSIGN_SAFE(*ret, moduleTunnelResponse);
    return SXM_E_OK;
}

int sxm_sxi8_adi_tuner_calibration_response_extract(SXMModuleAdiTunerCalibrationResponse *ret) {
    IF_SERVICE_NOT_OK_RETURN(SXM_E_STATE);
    IF_NULL_RETURN(ret, SXM_E_FAULT);
    if (!is_response_info_valid(MOD_ADI_TUNER_CALIBRATION_RESPONSE_VALID)) { return SXM_E_NOENT; }
    ASSIGN_SAFE(*ret, moduleAdiTunerCalibrationResponse);
    return SXM_E_OK;
}

int sxm_sxi8_broadcom_tuner_calibration_response_extract(SXMModuleBroadcomTunerCalibrationResponse *ret) {
    IF_SERVICE_NOT_OK_RETURN(SXM_E_STATE);
    IF_NULL_RETURN(ret, SXM_E_FAULT);
    if (!is_response_info_valid(MOD_BROADCOM_TUNER_CALIBRATION_RESPONSE_VALID)) { return SXM_E_NOENT; }
    ASSIGN_SAFE(*ret, moduleBroadcomTunerCalibrationResponse);
    return SXM_E_OK;
}

int sxm_sxi8_nxp_tuner_calibration_response_extract(SXMModuleNxpTunerCalibrationResponse *ret) {
    IF_SERVICE_NOT_OK_RETURN(SXM_E_STATE);
    IF_NULL_RETURN(ret, SXM_E_FAULT);
    if (!is_response_info_valid(MOD_NXP_TUNER_CALIBRATION_RESPONSE_VALID)) { return SXM_E_NOENT; }
    ASSIGN_SAFE(*ret, moduleNxpTunerCalibrationResponse);
    return SXM_E_OK;
}

int sxm_sxi8_gpio_control_response_extract(SXMModuleGpioControlResponse *ret) {
    IF_SERVICE_NOT_OK_RETURN(SXM_E_STATE);
    IF_NULL_RETURN(ret, SXM_E_FAULT);
    if (!is_response_info_valid(MOD_GPIO_CONTROL_RESPONSE_VALID)) { return SXM_E_NOENT; }
    ASSIGN_SAFE(*ret, moduleGpioControlResponse);
    return SXM_E_OK;
}

int sxm_sxi8_set_operating_mode_response_extract(SXMModuleSetOperatingModeResponse *ret) {
    IF_SERVICE_NOT_OK_RETURN(SXM_E_STATE);
    IF_NULL_RETURN(ret, SXM_E_FAULT);
    if (!is_response_info_valid(MOD_SET_OPERATING_MODE_RESPONSE_VALID)) { return SXM_E_NOENT; }
    ASSIGN_SAFE(*ret, moduleSetOperatingModeResponse);
    return SXM_E_OK;
}

int sxm_sxi8_uart1_control_response_extract(SXMModuleUart1ControlResponse *ret) {
    IF_SERVICE_NOT_OK_RETURN(SXM_E_STATE);
    IF_NULL_RETURN(ret, SXM_E_FAULT);
    if (!is_response_info_valid(MOD_UART1_CONTROL_RESPONSE_VALID)) { return SXM_E_NOENT; }
    ASSIGN_SAFE(*ret, moduleUart1ControlResponse);
    return SXM_E_OK;
}

int sxm_sxi8_ddr3_test_control_response_extract(SXMModuleDdr3TestControlResponse *ret) {
    IF_SERVICE_NOT_OK_RETURN(SXM_E_STATE);
    IF_NULL_RETURN(ret, SXM_E_FAULT);
    if (!is_response_info_valid(MOD_DDR3_TEST_CONTROL_RESPONSE_VALID)) { return SXM_E_NOENT; }
    ASSIGN_SAFE(*ret, moduleDdr3TestControlResponse);
    return SXM_E_OK;
}

int sxm_sxi8_shadow_ram_response_extract(SXMModuleShadowRamResponse *ret) {
    IF_SERVICE_NOT_OK_RETURN(SXM_E_STATE);
    IF_NULL_RETURN(ret, SXM_E_FAULT);
    if (!is_response_info_valid(MOD_SHADOW_RAM_RESPONSE_VALID)) { return SXM_E_NOENT; }
    ASSIGN_SAFE(*ret, moduleShadowRamResponse);
    return SXM_E_OK;
}

int sxm_sxi8_shadow_ram_error_response_extract(SXMModuleShadowRamErrorResponse *ret) {
    IF_SERVICE_NOT_OK_RETURN(SXM_E_STATE);
    IF_NULL_RETURN(ret, SXM_E_FAULT);
    if (!is_response_info_valid(MOD_SHADOW_RAM_ERROR_RESPONSE_VALID)) { return SXM_E_NOENT; }
    ASSIGN_SAFE(*ret, moduleShadowRamErrorResponse);
    return SXM_E_OK;
}

int sxm_sxi8_maintenance_status_response_extract(SXMModuleMaintenanceStatusResponse *ret) {
    IF_SERVICE_NOT_OK_RETURN(SXM_E_STATE);
    IF_NULL_RETURN(ret, SXM_E_FAULT);
    if (!is_response_info_valid(MOD_MAINTENANCE_STATUS_RESPONSE_VALID)) { return SXM_E_NOENT; }
    ASSIGN_SAFE(*ret, moduleMaintenanceStatusResponse);
    return SXM_E_OK;
}

int sxm_sxi8_debug_command_response_extract(SXMModuleDebugCommandResponse *ret) {
    IF_SERVICE_NOT_OK_RETURN(SXM_E_STATE);
    IF_NULL_RETURN(ret, SXM_E_FAULT);
    if (!is_response_info_valid(MOD_DEBUG_COMMAND_RESPONSE_VALID)) { return SXM_E_NOENT; }
    ASSIGN_SAFE(*ret, moduleDebugCommandResponse);
    return SXM_E_OK;
}

int sxm_sxi8_ad_control_error_response_extract(SXMModuleAdControlErrorResponse *ret) {
    IF_SERVICE_NOT_OK_RETURN(SXM_E_STATE);
    IF_NULL_RETURN(ret, SXM_E_FAULT);
    if (!is_response_info_valid(MOD_AD_CONTROL_ERROR_RESPONSE_VALID)) { return SXM_E_NOENT; }
    ASSIGN_SAFE(*ret, moduleAdControlErrorResponse);
    return SXM_E_OK;
}

static BOOL is_response_info_valid(UINT32 bit) {
    BOOL rc = TRUE;

    LOCK(update);
    if (bit < 32) {
        if (!ISBITSET(modResponseFlags.flags[0], bit)) {
            rc = FALSE;
        }
    } else {
        if (!ISBITSET(modResponseFlags.flags[1], (bit - 32))) {
            rc = FALSE;
        }
    }
    UNLOCK(update);
    return rc;
}

static BOOL is_dispatch_info_valid(UINT32 bit) {
    BOOL rc = TRUE;

    LOCK(update);
    if (bit < 32) {
        if (!ISBITSET(modDispatchFlags.flags[0], bit)) {
            rc = FALSE;
        }
    } else {
        if (!ISBITSET(modDispatchFlags.flags[1], (bit - 32))) {
            rc = FALSE;
        }
    }
    UNLOCK(update);
    return rc;
}

/**************************************************************************/
/*************** SXI8 DISPATCH FROM MOUDULE EXTRACTION API ****************/
/**************************************************************************/

int sxm_sxi8_bic_data_packet_dispatch_extract(UINT8 layer, SXMModuleBicDataPacketDispatch *ret) {
    UINT32 validFlag;

    IF_SERVICE_NOT_OK_RETURN(SXM_E_STATE);
    IF_NULL_RETURN(ret, SXM_E_FAULT);

    switch (layer) {
        case HIGH_BAND_BASE_LAYER:
            validFlag = MOD_BIC_DATA_PACKET_DISPATCH_HB_BASE_VALID;
            break;
        case HIGH_BAND_OVERLAY:
            validFlag = MOD_BIC_DATA_PACKET_DISPATCH_HB_OVERLAY_VALID;
            break;
        case LOW_BAND_BASE_LAYER:
            validFlag = MOD_BIC_DATA_PACKET_DISPATCH_LB_BASE_VALID;
            break;
        case LOW_BAND_OVERLAY:
            validFlag = MOD_BIC_DATA_PACKET_DISPATCH_LB_OVERLAY_VALID;
            break;
        default:
            return SXM_E_INVAL;
            break;
    }

    if (!is_dispatch_info_valid(validFlag)) { return SXM_E_NOENT; }
    ASSIGN_SAFE(*ret, (moduleBicDataPacketDispatch[layer]));
    return SXM_E_OK;
}

int sxm_sxi8_tunnel_dispatch_extract(SXMModuleTunnelDispatch *ret) {
    IF_SERVICE_NOT_OK_RETURN(SXM_E_STATE);
    IF_NULL_RETURN(ret, SXM_E_FAULT);
    if (!is_dispatch_info_valid(MOD_TUNNEL_DISPATCH_VALID)) { return SXM_E_NOENT; }
    ASSIGN_SAFE(*ret, moduleTunnelDispatch);
    return SXM_E_OK;
}

int sxm_sxi8_time_dispatch_extract(SXMModuleTimeDispatch *ret) {
    IF_SERVICE_NOT_OK_RETURN(SXM_E_STATE);
    IF_NULL_RETURN(ret, SXM_E_FAULT);
    if (!is_dispatch_info_valid(MOD_TIME_DISPATCH_VALID)) { return SXM_E_NOENT; }
    ASSIGN_SAFE(*ret, moduleTimeDispatch);
    return SXM_E_OK;
}

int sxm_sxi8_system_status_dispatch_extract(SXMModuleSystemStatusDispatch *ret) {
    IF_SERVICE_NOT_OK_RETURN(SXM_E_STATE);
    IF_NULL_RETURN(ret, SXM_E_FAULT);
    if (!is_dispatch_info_valid(MOD_SYSTEM_STATUS_DISPATCH_VALID)) { return SXM_E_NOENT; }
    ASSIGN_SAFE(*ret, moduleSystemStatusDispatch);
    return SXM_E_OK;
}

int sxm_sxi8_subscription_status_dispatch_extract(SXMModuleSubscriptionStatusDispatch *ret) {
    IF_SERVICE_NOT_OK_RETURN(SXM_E_STATE);
    IF_NULL_RETURN(ret, SXM_E_FAULT);
    if (!is_dispatch_info_valid(MOD_SUBSCRIPTION_STATUS_DISPATCH_VALID)) { return SXM_E_NOENT; }
    ASSIGN_SAFE(*ret, moduleSubscriptionStatusDispatch);
    return SXM_E_OK;
}

int sxm_sxi8_event_report_dispatch_extract(SXMModuleEventReportDispatch *ret) {
    IF_SERVICE_NOT_OK_RETURN(SXM_E_STATE);
    IF_NULL_RETURN(ret, SXM_E_FAULT);
    if (!is_dispatch_info_valid(MOD_EVENT_REPORT_DISPATCH_VALID)) { return SXM_E_NOENT; }
    ASSIGN_SAFE(*ret, moduleEventReportDispatch);
    return SXM_E_OK;
}

int sxm_sxi8_messaging_status_dispatch_extract(SXMModuleMessagingStatusDispatch *ret) {
    IF_SERVICE_NOT_OK_RETURN(SXM_E_STATE);
    IF_NULL_RETURN(ret, SXM_E_FAULT);
    if (!is_dispatch_info_valid(MOD_MESSAGING_STATUS_DISPATCH_VALID)) { return SXM_E_NOENT; }
    ASSIGN_SAFE(*ret, moduleMessagingStatusDispatch);
    return SXM_E_OK;
}

int sxm_sxi8_antenna_aiming_dispatch_extract(SXMModuleAntennaAimingDispatch *ret) {
    IF_SERVICE_NOT_OK_RETURN(SXM_E_STATE);
    IF_NULL_RETURN(ret, SXM_E_FAULT);
    if (!is_dispatch_info_valid(MOD_ANTENNA_AIMING_DISPATCH_VALID)) { return SXM_E_NOENT; }
    ASSIGN_SAFE(*ret, moduleAntennaAimingDispatch);
    return SXM_E_OK;
}

int sxm_sxi8_signal_status_summary_dispatch_extract(SXMModuleSignalStatusSummaryDispatch *ret) {
    IF_SERVICE_NOT_OK_RETURN(SXM_E_STATE);
    IF_NULL_RETURN(ret, SXM_E_FAULT);
    if (!is_dispatch_info_valid(MOD_SIGNAL_STATUS_SUMMARY_DISPATCH_VALID)) { return SXM_E_NOENT; }
    ASSIGN_SAFE(*ret, moduleSignalStatusSummaryDispatch);
    return SXM_E_OK;
}

int sxm_sxi8_hb_signal_quality_dispatch_extract(SXMModuleHighBandSignalQualityDispatch *ret) {
    IF_SERVICE_NOT_OK_RETURN(SXM_E_STATE);
    IF_NULL_RETURN(ret, SXM_E_FAULT);
    if (!is_dispatch_info_valid(MOD_HB_SIGNAL_QUALITY_DISPATCH_VALID)) { return SXM_E_NOENT; }
    ASSIGN_SAFE(*ret, moduleHighBandSignalQualityDispatch);
    return SXM_E_OK;
}

int sxm_sxi8_lb_signal_quality_dispatch_extract(SXMModuleLowBandSignalQualityDispatch *ret) {
    IF_SERVICE_NOT_OK_RETURN(SXM_E_STATE);
    IF_NULL_RETURN(ret, SXM_E_FAULT);
    if (!is_dispatch_info_valid(MOD_LB_SIGNAL_QUALITY_DISPATCH_VALID)) { return SXM_E_NOENT; }
    ASSIGN_SAFE(*ret, moduleLowBandSignalQualityDispatch);
    return SXM_E_OK;
}

int sxm_sxi8_audio_decoder_status_dispatch_extract(SXMModuleAudioDecoderStatusDispatch *ret) {
    IF_SERVICE_NOT_OK_RETURN(SXM_E_STATE);
    IF_NULL_RETURN(ret, SXM_E_FAULT);
    if (!is_dispatch_info_valid(MOD_AUDIO_DEC_STATUS_DISPATCH_VALID)) { return SXM_E_NOENT; }
    ASSIGN_SAFE(*ret, moduleAudioDecoderStatusDispatch);
    return SXM_E_OK;
}

int sxm_sxi8_audio_decoder_dtl_status_dispatch_extract(SXMModuleAudioDecoderDetailedStatusDispatch *ret) {
    IF_SERVICE_NOT_OK_RETURN(SXM_E_STATE);
    IF_NULL_RETURN(ret, SXM_E_FAULT);
    if (!is_dispatch_info_valid(MOD_AUDIO_DEC_DTL_STATUS_DISPATCH_VALID)) { return SXM_E_NOENT; }
    ASSIGN_SAFE(*ret, moduleAudioDecoderDetailedStatusDispatch);
    return SXM_E_OK;
}

int sxm_sxi8_dma_status_dispatch_extract(SXMModuleDmaStatusDispatch *ret) {
    IF_SERVICE_NOT_OK_RETURN(SXM_E_STATE);
    IF_NULL_RETURN(ret, SXM_E_FAULT);
    if (!is_dispatch_info_valid(MOD_DMA_STATUS_DISPATCH_VALID)) { return SXM_E_NOENT; }
    ASSIGN_SAFE(*ret, moduleDmaStatusDispatch);
    return SXM_E_OK;
}

int sxm_sxi8_service_layer_status_dispatch_extract(SXMModuleServiceLayerStatusDispatch *ret) {
    IF_SERVICE_NOT_OK_RETURN(SXM_E_STATE);
    IF_NULL_RETURN(ret, SXM_E_FAULT);
    if (!is_dispatch_info_valid(MOD_SERVICE_LAYER_STATUS_DISPATCH_VALID)) { return SXM_E_NOENT; }
    ASSIGN_SAFE(*ret, moduleServiceLayerStatusDispatch);
    return SXM_E_OK;
}

int sxm_sxi8_high_band_fft_dispatch_extract(SXMModuleHighBandFFTDispatch *ret) {
    IF_SERVICE_NOT_OK_RETURN(SXM_E_STATE);
    IF_NULL_RETURN(ret, SXM_E_FAULT);
    if (!is_dispatch_info_valid(MOD_HB_FFT_DISPATCH_VALID)) { return SXM_E_NOENT; }
    ASSIGN_SAFE(*ret, moduleHighBandFFTDispatch);
    return SXM_E_OK;
}

int sxm_sxi8_hb_overlay_pipe_status_dispatch_extract(SXMModuleHighBandOverlayPipeStatusDispatch *ret) {
    IF_SERVICE_NOT_OK_RETURN(SXM_E_STATE);
    IF_NULL_RETURN(ret, SXM_E_FAULT);
    if (!is_dispatch_info_valid(MOD_HB_OVERLAY_PIPE_STATUS_DISPATCH_VALID)) { return SXM_E_NOENT; }
    ASSIGN_SAFE(*ret, moduleHighBandOverlayPipeStatusDispatch);
    return SXM_E_OK;
}

int sxm_sxi8_lb_overlay_pipe_status_dispatch_extract(SXMModuleLowBandOverlayPipeStatusDispatch *ret) {
    IF_SERVICE_NOT_OK_RETURN(SXM_E_STATE);
    IF_NULL_RETURN(ret, SXM_E_FAULT);
    if (!is_dispatch_info_valid(MOD_LB_OVERLAY_PIPE_STATUS_DISPATCH_VALID)) { return SXM_E_NOENT; }
    ASSIGN_SAFE(*ret, moduleLowBandOverlayPipeStatusDispatch);
    return SXM_E_OK;
}

int sxm_sxi8_auth_status_dispatch_extract(SXMModuleAuthorizationStatusDispatch *ret) {
    IF_SERVICE_NOT_OK_RETURN(SXM_E_STATE);
    IF_NULL_RETURN(ret, SXM_E_FAULT);
    if (!is_dispatch_info_valid(MOD_AUTH_STATUS_DISPATCH_VALID)) { return SXM_E_NOENT; }
    ASSIGN_SAFE(*ret, moduleAuthorizationStatusDispatch);
    return SXM_E_OK;
}

int sxm_sxi8_auth_detailed_status_dispatch_extract(SXMModuleAuthorizationDetailedStatusDispatch *ret) {
    IF_SERVICE_NOT_OK_RETURN(SXM_E_STATE);
    IF_NULL_RETURN(ret, SXM_E_FAULT);
    if (!is_dispatch_info_valid(MOD_AUTH_DETAILED_STATUS_DISPATCH_VALID)) { return SXM_E_NOENT; }
    ASSIGN_SAFE(*ret, moduleAuthorizationDetailedStatusDispatch);
    return SXM_E_OK;
}

int sxm_sxi8_ca_error_indication_dispatch_extract(SXMModuleCAErrorIndicationDispatch *ret) {
    IF_SERVICE_NOT_OK_RETURN(SXM_E_STATE);
    IF_NULL_RETURN(ret, SXM_E_FAULT);
    if (!is_dispatch_info_valid(MOD_CA_ERROR_INDICATION_DISPATCH_VALID)) { return SXM_E_NOENT; }
    ASSIGN_SAFE(*ret, moduleCAErrorIndicationDispatch);
    return SXM_E_OK;
}

int sxm_sxi8_ca_debug_indication_dispatch_extract(SXMModuleCADebugIndicationDispatch *ret) {
    IF_SERVICE_NOT_OK_RETURN(SXM_E_STATE);
    IF_NULL_RETURN(ret, SXM_E_FAULT);
    if (!is_dispatch_info_valid(MOD_CA_DEBUG_INDICATION_DISPATCH_VALID)) { return SXM_E_NOENT; }
    ASSIGN_SAFE(*ret, moduleCADebugIndicationDispatch);
    return SXM_E_OK;
}

int sxm_sxi8_ca_diagnostic_indication_dispatch_extract(SXMModuleCADiagnosticIndicationDispatch *ret) {
    IF_SERVICE_NOT_OK_RETURN(SXM_E_STATE);
    IF_NULL_RETURN(ret, SXM_E_FAULT);
    if (!is_dispatch_info_valid(MOD_CA_DIAGNOSTIC_INDICATION_DISPATCH_VALID)) { return SXM_E_NOENT; }
    ASSIGN_SAFE(*ret, moduleCADiagnosticIndicationDispatch);
    return SXM_E_OK;
}

int sxm_sxi8_now_playing_dispatch_extract(SXMModuleNowPlayingDispatch *ret) {
    IF_SERVICE_NOT_OK_RETURN(SXM_E_STATE);
    IF_NULL_RETURN(ret, SXM_E_FAULT);
    if (!is_dispatch_info_valid(MOD_NOW_PLAYING_DISPATCH_VALID)) { return SXM_E_NOENT; }
    ASSIGN_SAFE(*ret, moduleNowPlayingDispatch);
    return SXM_E_OK;
}

int sxm_sxi8_channel_status_dispatch_extract(SXMModuleChannelStatusDispatch *ret) {
    IF_SERVICE_NOT_OK_RETURN(SXM_E_STATE);
    IF_NULL_RETURN(ret, SXM_E_FAULT);
    if (!is_dispatch_info_valid(MOD_CHANNEL_STATUS_DISPATCH_VALID)) { return SXM_E_NOENT; }
    ASSIGN_SAFE(*ret, moduleChannelStatusDispatch);
    return SXM_E_OK;
}

int sxm_sxi8_sequential_content_dispatch_extract(SXMModuleSequentialContentDispatch *ret) {
    IF_SERVICE_NOT_OK_RETURN(SXM_E_STATE);
    IF_NULL_RETURN(ret, SXM_E_FAULT);
    if (!is_dispatch_info_valid(MOD_SEQUENTIAL_CONTENT_DISPATCH_VALID)) { return SXM_E_NOENT; }
    ASSIGN_SAFE(*ret, moduleSequentialContentDispatch);
    return SXM_E_OK;
}

int sxm_sxi8_sportsflash_event_dispatch_extract(SXMModuleSportsFlashEventDispatch *ret) {
    IF_SERVICE_NOT_OK_RETURN(SXM_E_STATE);
    IF_NULL_RETURN(ret, SXM_E_FAULT);
    if (!is_dispatch_info_valid(MOD_SPORTSFLASH_EVENT_DISPATCH_VALID)) { return SXM_E_NOENT; }
    ASSIGN_SAFE(*ret, moduleSportsFlashEventDispatch);
    return SXM_E_OK;
}

int sxm_sxi8_tunemix_content_dispatch_extract(SXMModuleTuneMixContentDispatch *ret) {
    IF_SERVICE_NOT_OK_RETURN(SXM_E_STATE);
    IF_NULL_RETURN(ret, SXM_E_FAULT);
    if (!is_dispatch_info_valid(MOD_TUNEMIX_CONTENT_DISPATCH_VALID)) { return SXM_E_NOENT; }
    ASSIGN_SAFE(*ret, moduleTuneMixContentDispatch);
    return SXM_E_OK;
}

int sxm_sxi8_metadata_reference_dispatch_extract(SXMModuleMetadataReferenceDispatch *ret) {
    IF_SERVICE_NOT_OK_RETURN(SXM_E_STATE);
    IF_NULL_RETURN(ret, SXM_E_FAULT);
    if (!is_dispatch_info_valid(MOD_METADATA_REFERENCE_DISPATCH_VALID)) { return SXM_E_NOENT; }
    ASSIGN_SAFE(*ret, moduleMetadataReferenceDispatch);
    return SXM_E_OK;
}

int sxm_sxi8_la_metadata_reference_dispatch_extract(SXMModuleLaMetadataReferenceDispatch *ret) {
    IF_SERVICE_NOT_OK_RETURN(SXM_E_STATE);
    IF_NULL_RETURN(ret, SXM_E_FAULT);
    if (!is_dispatch_info_valid(MOD_LA_METADATA_REFERENCE_DISPATCH_VALID)) { return SXM_E_NOENT; }
    ASSIGN_SAFE(*ret, moduleLaMetadataReferenceDispatch);
    return SXM_E_OK;
}

int sxm_sxi8_fwu_status_dispatch_extract(SXMModuleFWUStatusDispatch *ret) {
    IF_SERVICE_NOT_OK_RETURN(SXM_E_STATE);
    IF_NULL_RETURN(ret, SXM_E_FAULT);
    if (!is_dispatch_info_valid(MOD_FWU_STATUS_DISPATCH_VALID)) { return SXM_E_NOENT; }
    ASSIGN_SAFE(*ret, moduleFWUStatusDispatch);
    return SXM_E_OK;
}

int sxm_sxi8_adi_tuner_status_dispatch_extract(SXMModuleAdiTunerStatusDispatch *ret) {
    IF_SERVICE_NOT_OK_RETURN(SXM_E_STATE);
    IF_NULL_RETURN(ret, SXM_E_FAULT);
    if (!is_dispatch_info_valid(MOD_ADI_TUNER_STATUS_DISPATCH_VALID)) { return SXM_E_NOENT; }
    ASSIGN_SAFE(*ret, moduleAdiTunerStatusDispatch);
    return SXM_E_OK;
}

int sxm_sxi8_nxp_tuner_status_dispatch_extract(SXMModuleNxpTunerStatusDispatch *ret) {
    IF_SERVICE_NOT_OK_RETURN(SXM_E_STATE);
    IF_NULL_RETURN(ret, SXM_E_FAULT);
    if (!is_dispatch_info_valid(MOD_NXP_TUNER_STATUS_DISPATCH_VALID)) { return SXM_E_NOENT; }
    ASSIGN_SAFE(*ret, moduleNxpTunerStatusDispatch);
    return SXM_E_OK;
}

int sxm_sxi8_bdcm_tuner_status_dispatch_extract(SXMModuleBdcmTunerStatusDispatch *ret) {
    IF_SERVICE_NOT_OK_RETURN(SXM_E_STATE);
    IF_NULL_RETURN(ret, SXM_E_FAULT);
    if (!is_dispatch_info_valid(MOD_BDCM_TUNER_STATUS_DISPATCH_VALID)) { return SXM_E_NOENT; }
    ASSIGN_SAFE(*ret, moduleBdcmTunerStatusDispatch);
    return SXM_E_OK;
}

int sxm_sxi8_data_service_status_dispatch_extract(SXMModuleDataServiceStatusDispatch *ret) {
    IF_SERVICE_NOT_OK_RETURN(SXM_E_STATE);
    IF_NULL_RETURN(ret, SXM_E_FAULT);
    if (!is_dispatch_info_valid(MOD_DATA_SERVICE_STATUS_DISPATCH_VALID)) { return SXM_E_NOENT; }
    ASSIGN_SAFE(*ret, moduleDataServiceStatusDispatch);
    return SXM_E_OK;
}

int sxm_sxi8_raw_data_packet_dispatch_extract(SXMModuleRawPDataPacketDispatch *ret) {
    IF_SERVICE_NOT_OK_RETURN(SXM_E_STATE);
    IF_NULL_RETURN(ret, SXM_E_FAULT);
    if (!is_dispatch_info_valid(MOD_RAW_DATA_PACKET_DISPATCH_VALID)) { return SXM_E_NOENT; }
    ASSIGN_SAFE(*ret, moduleRawDataPacketDispatch);
    return SXM_E_OK;
}

int sxm_sxi8_queue_status_dispatch_extract(SXMModuleQueueStatusDispatch *ret) {
    IF_SERVICE_NOT_OK_RETURN(SXM_E_STATE);
    IF_NULL_RETURN(ret, SXM_E_FAULT);
    if (!is_dispatch_info_valid(MOD_QUEUE_STATUS_DISPATCH_VALID)) { return SXM_E_NOENT; }
    ASSIGN_SAFE(*ret, moduleQueueStatusDispatch);
    return SXM_E_OK;
}

int sxm_sxi8_hb_ate_dispatch_extract(SXMModuleHighBandAteDispatch *ret) {
    IF_SERVICE_NOT_OK_RETURN(SXM_E_STATE);
    IF_NULL_RETURN(ret, SXM_E_FAULT);
    if (!is_dispatch_info_valid(MOD_HB_ATE_DISPATCH_VALID)) { return SXM_E_NOENT; }
    ASSIGN_SAFE(*ret, moduleHighBandAteDispatch);
    return SXM_E_OK;
}

int sxm_sxi8_lb_ate_dispatch_extract(SXMModuleLowBandAteDispatch *ret) {
    IF_SERVICE_NOT_OK_RETURN(SXM_E_STATE);
    IF_NULL_RETURN(ret, SXM_E_FAULT);
    if (!is_dispatch_info_valid(MOD_LB_ATE_DISPATCH_VALID)) { return SXM_E_NOENT; }
    ASSIGN_SAFE(*ret, moduleLowBandAteDispatch);
    return SXM_E_OK;
}

int sxm_sxi8_spi_status_dispatch_extract(SXMModuleSpiStatusDispatch *ret) {
    IF_SERVICE_NOT_OK_RETURN(SXM_E_STATE);
    IF_NULL_RETURN(ret, SXM_E_FAULT);
    if (!is_dispatch_info_valid(MOD_SPI_STATUS_DISPATCH_VALID)) { return SXM_E_NOENT; }
    ASSIGN_SAFE(*ret, moduleSpiStatusDispatch);
    return SXM_E_OK;
}

int sxm_sxi8_dsmt_data_packet_dispatch_extract(SXMModuleDsmtDataPacketDispatch *ret) {
    IF_SERVICE_NOT_OK_RETURN(SXM_E_STATE);
    IF_NULL_RETURN(ret, SXM_E_FAULT);
    if (!is_dispatch_info_valid(MOD_DSMT_DATA_PACKET_DISPATCH_VALID)) { return SXM_E_NOENT; }
    ASSIGN_SAFE(*ret, moduleDsmtDataPacketDispatch);
    return SXM_E_OK;
}

int sxm_sxi8_scads_data_packet_dispatch_extract(SXMModuleScadsDataPacketDispatch *ret) {
    IF_SERVICE_NOT_OK_RETURN(SXM_E_STATE);
    IF_NULL_RETURN(ret, SXM_E_FAULT);
    if (!is_dispatch_info_valid(MOD_SCADS_DATA_PACKET_DISPATCH_VALID)) { return SXM_E_NOENT; }
    ASSIGN_SAFE(*ret, moduleScadsDataPacketDispatch);
    return SXM_E_OK;
}
int sxm_sxi8_channel_info_dispatch_extract(UINT8 channelGroup, SXMModuleChannelInfoDispatch *ret) {
    IF_SERVICE_NOT_OK_RETURN(SXM_E_STATE);
    IF_NULL_RETURN(ret, SXM_E_FAULT);
    if (channelGroup > CHANNEL_INFO_DISPATCH_CH_GROUP_MAX) { return SXM_E_INVAL; }
    if (!is_dispatch_info_valid(validFlagsForChannelInfoGroup[channelGroup])) { return SXM_E_NOENT; }
    ASSIGN_SAFE(*ret, (moduleChannelInfoDispatch[channelGroup]));
    return SXM_E_OK;
}

int sxm_sxi8_bic_status_dispatch_extract(SXMModuleBicStatusDispatch *ret) {
    IF_SERVICE_NOT_OK_RETURN(SXM_E_STATE);
    IF_NULL_RETURN(ret, SXM_E_FAULT);
    if (!is_dispatch_info_valid(MOD_BIC_STATUS_DISPATCH_VALID)) { return SXM_E_NOENT; }
    ASSIGN_SAFE(*ret, moduleBicStatusDispatch);
    return SXM_E_OK;
}

int sxm_sxi8_cap_status_dispatch_extract(SXMModuleCapStatusDispatch *ret) {
    IF_SERVICE_NOT_OK_RETURN(SXM_E_STATE);
    IF_NULL_RETURN(ret, SXM_E_FAULT);
    if (!is_dispatch_info_valid(MOD_CAP_STATUS_DISPATCH_VALID)) { return SXM_E_NOENT; }
    ASSIGN_SAFE(*ret, moduleCapStatusDispatch);
    return SXM_E_OK;
}

int sxm_sxi8_tune_mix_track_evaluation_dispatch_extract(SXMModuleTuneMixTrackEvaluationDispatch *ret) {
    IF_SERVICE_NOT_OK_RETURN(SXM_E_STATE);
    IF_NULL_RETURN(ret, SXM_E_FAULT);
    if (!is_dispatch_info_valid(MOD_TUNE_MIX_TRACK_EVALUATION_DISPATCH_VALID)) { return SXM_E_NOENT; }
    ASSIGN_SAFE(*ret, moduleTuneMixTrackEvaluationDispatch);
    return SXM_E_OK;
}

int sxm_sxi8_printf_dispatch_extract(SXMModulePrintfDispatch *ret) {
    IF_SERVICE_NOT_OK_RETURN(SXM_E_STATE);
    IF_NULL_RETURN(ret, SXM_E_FAULT);
    if (!is_dispatch_info_valid(MOD_PRINTF_DISPATCH_VALID)) { return SXM_E_NOENT; }
    ASSIGN_SAFE(*ret, modulePrintfDispatch);
    return SXM_E_OK;
}

int sxm_sxi8_high_band_mfc_dispatch_extract(SXMModuleHighBandMfcDispatch *ret) {
    IF_SERVICE_NOT_OK_RETURN(SXM_E_STATE);
    IF_NULL_RETURN(ret, SXM_E_FAULT);
    if (!is_dispatch_info_valid(MOD_HB_MFC_DISPATCH_VALID)) { return SXM_E_NOENT; }
    ASSIGN_SAFE(*ret, moduleHighBandMfcDispatch);
    return SXM_E_OK;
}

int sxm_sxi8_low_band_mfc_dispatch_extract(SXMModuleLowBandMfcDispatch *ret) {
    IF_SERVICE_NOT_OK_RETURN(SXM_E_STATE);
    IF_NULL_RETURN(ret, SXM_E_FAULT);
    if (!is_dispatch_info_valid(MOD_LB_MFC_DISPATCH_VALID)) { return SXM_E_NOENT; }
    ASSIGN_SAFE(*ret, moduleLowBandMfcDispatch);
    return SXM_E_OK;
}

int sxm_sxi8_app_payload_element_dispatch_extract(SXMModuleAppPayloadElementDispatch *ret) {
    IF_SERVICE_NOT_OK_RETURN(SXM_E_STATE);
    IF_NULL_RETURN(ret, SXM_E_FAULT);
    if (!is_dispatch_info_valid(MOD_APP_PAYLOAD_ELEMENT_DISPATCH_VALID)) { return SXM_E_NOENT; }
    ASSIGN_SAFE(*ret, moduleAppPayloadElementDispatch);
    return SXM_E_OK;
}

int sxm_sxi8_cn_status_dispatch_extract(SXMModuleCnStatusDispatch *ret) {
    IF_SERVICE_NOT_OK_RETURN(SXM_E_STATE);
    IF_NULL_RETURN(ret, SXM_E_FAULT);
    if (!is_dispatch_info_valid(MOD_CN_STATUS_DISPATCH_VALID)) { return SXM_E_NOENT; }
    ASSIGN_SAFE(*ret, moduleCnStatusDispatch);
    return SXM_E_OK;
}

int sxm_sxi8_avs_status_dispatch_extract(SXMModuleAvsStatusDispatch *ret) {
    IF_SERVICE_NOT_OK_RETURN(SXM_E_STATE);
    IF_NULL_RETURN(ret, SXM_E_FAULT);
    if (!is_dispatch_info_valid(MOD_AVS_STATUS_DISPATCH_VALID)) { return SXM_E_NOENT; }
    ASSIGN_SAFE(*ret, moduleAvsStatusDispatch);
    return SXM_E_OK;
}

/********************************************************************************/


// must take update mutex before calling this function.
void set_valid_flag(ModuleDataValidFlags *pValidFlags, UINT32 bit) {

    if (bit < 32) {
        BITSET(pValidFlags->flags[0], bit);
    } else {
        BITSET(pValidFlags->flags[1], (bit - 32));
    }
}

void clear_valid_flag(ModuleDataValidFlags *pValidFlags, UINT32 bit) {
    LOCK(update);
    if (bit < 32) {
        BITCLR(pValidFlags->flags[0], bit);
    } else {
        BITCLR(pValidFlags->flags[1], (bit - 32));
    }
    UNLOCK(update);
}

/**************************************************************************/
/***** FUNCIONS WHICH EXPOSE LEGACY OBJECTS POPULATED WITH SXI8 DATA ******/
/**************************************************************************/

int sxm_sxi_extract_display(SXMDisplay *ret) {
    int rc = SXM_E_OK;

    do {
        if (!ret) {
            rc = SXM_E_FAULT;
            break;
        }
        if (!(sxm_sxi8_get_dvalid() & BIT(1))) {
            rc = SXM_E_NOENT;
            break;
        }
        if (status.service != SXM_SERVICE_OK) {
            rc = SXM_E_STATE;
            break;
        }
        /* Do protected data copy as-is */
        ASSIGN_SAFE(*ret, display);
    } while (0);

    return rc;
}

int sxm_sxi_extract_event(SXMEvent *ret) {
    int rc = SXM_E_OK;

    do {
        if (!ret) {
            rc = SXM_E_FAULT;
            break;
        }
        if (!(sxm_sxi8_get_dvalid() & BIT(2))) {
            rc = SXM_E_NOENT;
            break;
        }
        if (status.service != SXM_SERVICE_OK) {
            rc = SXM_E_STATE;
            break;
        }
        /* Do protected data copy as-is */
        ASSIGN_SAFE(*ret, event);
    } while (0);

    return rc;
}

int sxm_sxi_extract_time(SXMTime *ret) {
    int rc = SXM_E_OK;

    do {
        if (!ret) {
            rc = SXM_E_FAULT;
            break;
        }
        if (!(sxm_sxi8_get_dvalid() & BIT(11))) {
            rc = SXM_E_NOENT;
            break;
        }
        if (status.service != SXM_SERVICE_OK) {
            rc = SXM_E_STATE;
            break;
        }
        /* Do protected data copy as-is */
        ASSIGN_SAFE(*ret, sxmtime);
    } while (0);

    return rc;
}

int sxm_sxi_extract_radio(SXMRadio *ret) {
    int rc = SXM_E_OK;

    do {
        if (!ret) {
            rc = SXM_E_FAULT;
            break;
        }
        if (!(sxm_sxi8_get_dvalid() & BIT(7))) {
            rc = SXM_E_NOENT;
            break;
        }
        if (status.service != SXM_SERVICE_OK) {
            rc = SXM_E_STATE;
            break;
        }
        /* Do protected data copy as-is */
        ASSIGN_SAFE(*ret, radio);
    } while (0);

    return rc;
}

int sxm_sxi_extract_package(SXM8Package *ret) {
    int rc = SXM_E_OK;

    do {
        if (!ret) {
            rc = SXM_E_FAULT;
            break;
        }
        if (!(sxm_sxi8_get_dvalid() & BIT(6))) {
            rc = SXM_E_NOENT;
            break;
        }
        if (status.service != SXM_SERVICE_OK) {
            rc = SXM_E_STATE;
            break;
        }
        /* Do protected data copy as-is */
        ASSIGN_SAFE(*ret, package);
    } while (0);

    return rc;
}

int sxm_sxi_extract_signal(SXMSignal *ret) {
    int rc = SXM_E_OK;

    do {
        if (!ret) {
            rc = SXM_E_FAULT;
            break;
        }
        if (!(sxm_sxi8_get_dvalid() & BIT(9))) {
            rc = SXM_E_NOENT;
            break;
        }
        if (status.service != SXM_SERVICE_OK) {
            rc = SXM_E_STATE;
            break;
        }
        /* Do protected data copy as-is */
        ASSIGN_SAFE(*ret, sxm_signal);
    } while (0);

    return rc;
}

int sxm_sxi_extract_auth_status(SXMAuthStatus *ret) {
    int rc = SXM_E_OK;

    do {
        if (!ret) {
            rc = SXM_E_FAULT;
            break;
        }
        if (!(sxm_sxi8_get_dvalid() & BIT(17))) {
            rc = SXM_E_NOENT;
            break;
        }
        if (status.service != SXM_SERVICE_OK) {
            rc = SXM_E_STATE;
            break;
        }
        /* Do protected data copy as-is */
        ASSIGN_SAFE(*ret, auth_status);
    } while (0);

    return rc;
}

int sxm_sxi_extract_auth_detailed_status(SXMAuthDetailedStatus *ret) {
    int rc = SXM_E_OK;

    do {
        if (!ret) {
            rc = SXM_E_FAULT;
            break;
        }
        if (!(sxm_sxi8_get_dvalid() & BIT(18))) {
            rc = SXM_E_NOENT;
            break;
        }
        if (status.service != SXM_SERVICE_OK) {
            rc = SXM_E_STATE;
            break;
        }
        /* Do protected data copy as-is */
        ASSIGN_SAFE(*ret, auth_status_dtl);
    } while (0);

    return rc;
}

int sxm_sxi_extract_mod_temp_status(SXMModTempStatus *ret) {
    int rc = SXM_E_OK;

    do {
        if (!ret) {
            rc = SXM_E_FAULT;
            break;
        }
        if (!(sxm_sxi8_get_dvalid() & BIT(12))) {
            rc = SXM_E_NOENT;
            break;
        }
        if (status.service != SXM_SERVICE_OK) {
            rc = SXM_E_STATE;
            break;
        }
        /* Do protected data copy as-is */
        ASSIGN_SAFE(*ret, mod_temp_status);
    } while (0);

    return rc;
}


int sxm_sxi_extract_mod_capfwop_status(SXMModCapFwOpStatus *ret) {
    int rc = SXM_E_OK;

    do {
        if (!ret) {
            rc = SXM_E_FAULT;
            break;
        }
        if (!(sxm_sxi8_get_dvalid() & BIT(19))) {
            rc = SXM_E_NOENT;
            break;
        }
        if (status.service != SXM_SERVICE_OK) {
            rc = SXM_E_STATE;
            break;
        }
        /* Do protected data copy as-is */
        ASSIGN_SAFE(*ret, cap_fwop_status);
    } while (0);

    return rc;
}



/********************************************************************/
/** FUNCIONS WHICH POPULATE LEGACY OBJECTS WITH LEGACY SXI DATA   ***/
/********************************************************************/
void sxm_sxi_update_display_from(const SXMDisplay * from) {

    /* get the update mutex. This prevents conflicts when updating
    the channel information and higher thread accessing the same channel
    information */
    LOCK(update);

    display = *from;
    dvalid |= BIT(1);

    /* done with updating. release the mutex so higher thread can access
    the channel information */
    UNLOCK(update);
}

BOOL sxm_sxi_verify_audio_packet_params(byte audioBitRate, byte audioEncoderType) {

    BOOL rc = TRUE;
    UNUSED_VAR(audioBitRate);

#if 0
    switch (audioBitRate) {
        // TODO: define valid bit rates
        break;
        default:
            rc = FALSE;
            break;
    }
#endif

    switch (audioEncoderType) {
        case SXI8_ALERT_ENCODER_HAWAII:
        case SXI8_ALERT_ENCODER_AAC:
        case SXI8_ALERT_ENCODER_PAC:
        case SXI8_ALERT_ENCODER_MPEG4:
            break;
        default:
            rc = FALSE;
            break;
    }

    return rc;
}

#endif
