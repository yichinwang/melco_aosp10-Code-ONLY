/******************************************************************************/
/*                Copyright (c) Sirius XM Satellite Radio, Inc.               */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Satellite Radio, Inc.      */
/******************************************************************************/
/***************************************************************************//**
*
* \file sxm_config.c
* \author Alexander Pylchagin
* \date 6/26/2018
*
* Implementation file for SDK configuration items.
*******************************************************************************/
#define DEBUG_TAG "config"
#include <sxm_build.h>
#include <sxm_common.h>
#include <sxm_stdtrace.h>
#if (!SXM_USE_GEN8)
#   include <sxm_link.h>
#endif

#if (SXM_USE_GEN8)
/** Keeps default SDK configuration */
static const SXMSdkConfig gDefaultConfig = {
    /* At this point all components make sense for the user, so set all */
    /* flags = */           SXM_SDK_CONFIG_I2S |
                            SXM_SDK_CONFIG_PLAY_SECONDS |
                            SXM_SDK_CONFIG_LANGUAGE |
                            SXM_SDK_CONFIG_UNIT |
                            SXM_SDK_CONFIG_IOMAN_PROFILE |
                            SXM_SDK_CONFIG_DEBUG_FILTER |
                            SXM_SDK_CONFIG_SL_DECODE_MODE |
                            SXM_SDK_CONFIG_WBMD_STARTUP_DELAY |
                            SXM_SDK_CONFIG_WBMD_IP_TABLE_MODE |
                            SXM_SDK_CONFIG_SXI8_ENG_MSG_MODE |
                            SXM_SDK_CONFIG_COLD_START_CB_MODE |
                            SXM_SDK_CONFIG_RECEIVER_CLASS |
                            SXM_SDK_CONFIG_FAKE_SPLICE,
    /* playSeconds = */     SCAN_ITEM_PLAY_SEC_DFLT,
    /* I2SControl = */      SXM_SDK_I2S_MASTER,
    /* LBTODControl = */    SXM_SDK_USE_LOW_BAND_LBTOD_WHEN_PRESENT,
    /* ENGControl = */      SXM_SDK_ENG_DISABLED,
    /* SXMSdkCbControl = */ SXM_SDK_CALLBACK_DISABLED,
    /* lang = */            SXM_SDK_LANG_ENGLISH,
    /* unit = */            SXM_SDK_UNIT_IMPERIAL,
    /* ioman_profile = */   { SXM_IOMANAGER_POWER_DOWN_PROFILE, 0U, 0U, 0U },
    /* Enable all except LLI and UTIL Debug Areas as well as DUMP Debug type */
    /* audioStartDebugFilter = */ SXM_DEBUG_ALL_LOGS_BITMASK & \
                                  (~(SXM_DEBUG_AREA_BIT(SXM_DBG_AREA_LLI) | \
                                     SXM_DEBUG_AREA_BIT(SXM_DBG_AREA_UTL) | \
                                     SXM_DEBUG_TYPE_BIT(SXM_DBG_TYPE_DUMP))),
    /* wbmdDelayTime = */ 0,
    /* SatIpDecodeControl = */   SXM_SDK_DECODE_SAT_AND_IP_TABLES,
    /* ReceiverClassControl = */ SXM_SDK_RECEIVER_CLASS_A,
    /* fakeSpliceControl = */ SXM_SDK_USE_NAV_CUT_MREF,
};

/** Keeps current SDK configuration */
static SXMSdkConfig gCurrentConfig = {
    /* At this point all components make sense for the user, so set all */
    /* flags = */   SXM_SDK_CONFIG_I2S |
                    SXM_SDK_CONFIG_PLAY_SECONDS |
                    SXM_SDK_CONFIG_LANGUAGE |
                    SXM_SDK_CONFIG_UNIT |
                    SXM_SDK_CONFIG_IOMAN_PROFILE |
                    SXM_SDK_CONFIG_DEBUG_FILTER |
                    SXM_SDK_CONFIG_SL_DECODE_MODE |
                    SXM_SDK_CONFIG_WBMD_STARTUP_DELAY |
                    SXM_SDK_CONFIG_WBMD_IP_TABLE_MODE |
                    SXM_SDK_CONFIG_SXI8_ENG_MSG_MODE |
                    SXM_SDK_CONFIG_COLD_START_CB_MODE |
                    SXM_SDK_CONFIG_RECEIVER_CLASS |
                    SXM_SDK_CONFIG_FAKE_SPLICE,
    /* playSeconds = */ SCAN_ITEM_PLAY_SEC_DFLT,
    /* I2SControl = */  SXM_SDK_I2S_MASTER,
    /* LBTODControl = */ SXM_SDK_USE_LOW_BAND_LBTOD_WHEN_PRESENT,
    /* ENGControl = */   SXM_SDK_ENG_DISABLED,
    /* SXMSdkCbControl = */ SXM_SDK_CALLBACK_DISABLED,
    /* lang = */        SXM_SDK_LANG_ENGLISH,
    /* unit = */        SXM_SDK_UNIT_IMPERIAL,
    /* ioman_profile = */{ SXM_IOMANAGER_POWER_DOWN_PROFILE, 0U, 0U, 0U },
    /* Enable all except LLI and UTIL Debug Areas as well as DUMP Debug type */
    /* audioStartDebugFilter = */ SXM_DEBUG_ALL_LOGS_BITMASK & \
                                  (~(SXM_DEBUG_AREA_BIT(SXM_DBG_AREA_LLI) | \
                                     SXM_DEBUG_AREA_BIT(SXM_DBG_AREA_UTL) | \
                                     SXM_DEBUG_TYPE_BIT(SXM_DBG_TYPE_DUMP))),

    /* wbmdDelayTime = */ 0,
    /* SatIpDecodeControl   = */ SXM_SDK_DECODE_SAT_AND_IP_TABLES,
    /* ReceiverClassControl = */ SXM_SDK_RECEIVER_CLASS_A,
    /* fakeSpliceControl = */ SXM_SDK_USE_NAV_CUT_MREF,
};
#else
/** Keeps default SDK configuration */
static const SXMSdkConfig gDefaultConfig = {
    /* At this point all components make sense for the user, so set all */
    /* flags = */ SXM_SDK_CONFIG_I2S |
                  SXM_SDK_CONFIG_LANGUAGE |
                  SXM_SDK_CONFIG_UNIT |
                  SXM_SDK_CONFIG_CFM_WAIT |
                  SXM_SDK_CONFIG_IOMAN_PROFILE |
                  SXM_SDK_CONFIG_DEBUG_FILTER |
                  SXM_SDK_CONFIG_UART_SPEED |
                  SXM_SDK_CONFIG_WBMD_STARTUP_DELAY |
                  SXM_SDK_CONFIG_WBMD_IP_TABLE_MODE |
                  SXM_SDK_CONFIG_RECEIVER_CLASS,
    /* ConfirmationWaitTime = */ 4U /* 400ms */,
    /* I2SControl = */ SXM_SDK_I2S_MASTER,
    /* UARTBaudRate = */ SXM_LNK_BAUD_INDEX,
    /* lang = */ SXM_SDK_LANG_ENGLISH,
    /* unit = */ SXM_SDK_UNIT_IMPERIAL,
    /* ioman_profile = */{ SXM_IOMANAGER_POWER_DOWN_PROFILE, 0U, 0U, 0U },
    /* Enable all except LLI and UTIL Debug Areas as well as DUMP Debug type */
    /* audioStartDebugFilter = */ SXM_DEBUG_ALL_LOGS_BITMASK & \
                                  (~(SXM_DEBUG_AREA_BIT(SXM_DBG_AREA_LLI) | \
                                     SXM_DEBUG_AREA_BIT(SXM_DBG_AREA_UTL) | \
                                     SXM_DEBUG_TYPE_BIT(SXM_DBG_TYPE_DUMP))),
    /* wbmdDelayTime = */ 0,
   /* SatIpDecodeControl   = */  SXM_SDK_DECODE_SAT_AND_IP_TABLES,
   /* ReceiverClassControl = */  SXM_SDK_RECEIVER_CLASS_A
};

/** Keeps current SDK configuration */
static SXMSdkConfig gCurrentConfig = {
    /* At this point all components make sense for the user, so set all */
    /* flags = */ SXM_SDK_CONFIG_I2S |
                  SXM_SDK_CONFIG_LANGUAGE |
                  SXM_SDK_CONFIG_UNIT |
                  SXM_SDK_CONFIG_CFM_WAIT |
                  SXM_SDK_CONFIG_IOMAN_PROFILE |
                  SXM_SDK_CONFIG_DEBUG_FILTER |
                  SXM_SDK_CONFIG_UART_SPEED |
                  SXM_SDK_CONFIG_WBMD_STARTUP_DELAY |
                  SXM_SDK_CONFIG_WBMD_IP_TABLE_MODE |
                  SXM_SDK_CONFIG_RECEIVER_CLASS,
    /* ConfirmationWaitTime = */ 4U /* 400ms */,
    /* I2SControl = */ SXM_SDK_I2S_MASTER,
    /* UARTBaudRate = */ SXM_LNK_BAUD_INDEX,
    /* lang = */ SXM_SDK_LANG_ENGLISH,
    /* unit = */ SXM_SDK_UNIT_IMPERIAL,
    /* ioman_profile = */ {SXM_IOMANAGER_POWER_DOWN_PROFILE, 0U, 0U, 0U},
    /* Enable all except LLI and UTIL Debug Areas as well as DUMP Debug type */
    /* audioStartDebugFilter = */ SXM_DEBUG_ALL_LOGS_BITMASK & \
                                  (~(SXM_DEBUG_AREA_BIT(SXM_DBG_AREA_LLI) | \
                                     SXM_DEBUG_AREA_BIT(SXM_DBG_AREA_UTL) | \
                                     SXM_DEBUG_TYPE_BIT(SXM_DBG_TYPE_DUMP))),
    /* wbmdDelayTime = */ 0,
   /* SatIpDecodeControl   = */  SXM_SDK_DECODE_SAT_AND_IP_TABLES,
   /* ReceiverClassControl = */  SXM_SDK_RECEIVER_CLASS_A
};

#endif

/****************************************************************************//**
 * Sets SDK configuration items which are used by the SDK and it's components.
 * The function should be called right before sxm_sdk_start function 
 * to guarantee that configuration items will be picked up.
 * 
 * \param[in] config   structure with set of items the application wishes to set
 *                     explicitely. The field \ref SXMSdkConfig::flags allows to
 *                     choose only needed components to configure and use un-set 
 *                     ones by default. In order to reset configuration to default
 *                     the application can call this function with \p NULL or simply
 *                     with SXMSdkConfig::flags equals to #SXM_SDK_CONFIG_NONE.
 * \retval SXM_E_OK    Configuration has been set
 * \retval SXM_E_INVAL Invalid configuration parameter provided
 *******************************************************************************/
int sxm_sdk_set_config(const SXMSdkConfig *config) {
    int rc = SXM_E_OK;

    if ((NULL == config) || (config->flags == SXM_SDK_CONFIG_NONE)) {
        gCurrentConfig = gDefaultConfig;
    }
    else { 
        if (config->flags & SXM_SDK_CONFIG_I2S) {
            gCurrentConfig.I2SControl = config->I2SControl;
        }
#if (SXM_USE_GEN8)
        if (config->flags & SXM_SDK_CONFIG_PLAY_SECONDS) {
            gCurrentConfig.playSeconds = config->playSeconds;
        }
        if (config->flags & SXM_SDK_CONFIG_SL_DECODE_MODE) {
            gCurrentConfig.LBTODControl = config->LBTODControl;
        }
        if (config->flags & SXM_SDK_CONFIG_SXI8_ENG_MSG_MODE) {      
            gCurrentConfig.ENGControl = config->ENGControl;
        }
        if (config->flags & SXM_SDK_CONFIG_COLD_START_CB_MODE) {
            gCurrentConfig.cbControl = config->cbControl;
        }
#else
        if (config->flags & SXM_SDK_CONFIG_CFM_WAIT) {
            gCurrentConfig.ConfirmationWaitTime = config->ConfirmationWaitTime;
        }
        if (config->flags & SXM_SDK_CONFIG_UART_SPEED) {
            gCurrentConfig.UARTBaudRate = config->UARTBaudRate;
        }
#endif
        if (config->flags & SXM_SDK_CONFIG_LANGUAGE) {
            gCurrentConfig.lang = config->lang;
        }
        if (config->flags & SXM_SDK_CONFIG_UNIT) {
            gCurrentConfig.unit = config->unit;
        }
        if (config->flags & SXM_SDK_CONFIG_IOMAN_PROFILE) {
            gCurrentConfig.ioman_profile = config->ioman_profile;
        }
        if (config->flags & SXM_SDK_CONFIG_DEBUG_FILTER) {
            gCurrentConfig.audioStartDebugFilter = config->audioStartDebugFilter;
        }
#if (SXM_USE_WBMD)
        if (config->flags & SXM_SDK_CONFIG_WBMD_STARTUP_DELAY) {
            if (config->wbmdDelayTime == ((config->wbmdDelayTime * 1000) / 1000)) {
                gCurrentConfig.wbmdDelayTime = config->wbmdDelayTime;
            }
            else {
                rc = SXM_E_INVAL;
            }
        }

        if (config->flags & SXM_SDK_CONFIG_RECEIVER_CLASS) {
            gCurrentConfig.ReceiverClassControl = config->ReceiverClassControl;
        }

#endif
#if (SXM_USE_WBMD_EXT_IP)
        if (config->flags & SXM_SDK_CONFIG_WBMD_IP_TABLE_MODE) {
                gCurrentConfig.SatIpWbmdTableControl = config->SatIpWbmdTableControl;
        }
#endif

#if (SXM_USE_GEN8)
        if (config->flags & SXM_SDK_CONFIG_FAKE_SPLICE) {
                gCurrentConfig.fakeSpliceControl = config->fakeSpliceControl;
        }
#endif

    }
    return rc;
}

/****************************************************************************//**
 * Provides current SDK configuration.
 * 
 * \param[out] config provides full set of currently used configurable items
 * \retval SXM_E_OK Configuration provided
 * \retval SXM_E_FAULT NULL Parameter
 *******************************************************************************/
int sxm_sdk_get_config(SXMSdkConfig *config) {
    int rc;
    if (NULL != config) {
        *config = gCurrentConfig;
        rc = SXM_E_OK;
    }
    else {
        rc = SXM_E_FAULT;
    }
    return rc;
}


