/******************************************************************************/
/*                Copyright (c) Sirius XM Satellite Radio, Inc.               */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Satellite Radio, Inc.      */
/******************************************************************************/
/***************************************************************************//**
*
*   \file sxm_sxi8.c
*   \author Leslie French (refactoring by Victor Abreu, Gen8 rewrite by Eugene Lopatukhin)
*   \date 12/03/2013
*
*   Implementation of the SiriusXM Interface. This code is expected
*   to be multi-threaded, hence the mutexes. Write_mutex simply ensures
*   that all the data for a packet goes out in a single operation.
*   The 'mutex' ensures that only one operation is ever active
*   at a time. This is a module restriction. The way it works is The SXI8
*   thread is spawned from a main thread, with a semaphore. The thread
*   locks the mutex, open up the X65 Radio driver, starts the configuration,
*   and posts the semaphore. The main thread is waiting on the semaphore.
*   By the time the  main thread wakes up, the SXI8 thread holds the mutex.
*   Once the SXI8 thread completes initialization, it releases the mutex lock,
*   and starts to read SXi8 responses. When a thread wants to send an SXI8 dispatch
*   it first locks the mutex, the prepares the dispatch buffer, and sends it to the
*   device, setting the 'expected_sxi8' response code and waits on a semaphore.
*   The SXI8 thread is reading responses from the device. When it sees one that
*   matches the last dispatch it posts the semaphore. If it doesn't see one
*   after a few seconds, it flags the dispatch as timed-out and posts the semaphore.
*   Note this is happening with the mutex lock still held.
*   The sending thread wakes up on the semaphore, checks for timeout,
*   and unlocks the mutex, allowing the next thread to send.
*
********************************************************************************/


/*==========================> INCLUDE FILES <==================================*/
#include <sxm_build.h>

#if (SXM_USE_GEN8)

#define DEBUG_TAG "sxi8"
#define DEBUG_VAR sxm_sxi8_debug_level

#include <stdarg.h>

#include <util/sxm_common_internal.h>
#include <util/sxm_noname_internal.h>
#include "sxm_sxi8.h"
#include "sxm_sxi8_internal.h"
#include "sxm_link8.h"
#include <util/sxm_timers_incl.h>


#if SXM_USE_PIX
#include <pix/sxm_pix_internal.h>
#endif

#include <wbmd/sxm_wbmd_internal.h>
#include <fwu8/sxm_fwu8_internal.h>

#include <audio8/sxm_hla_audio8_incl.h>
#include <util/sxm_msg_queue_incl.h>

#include <sxm_hal.h>
/*==========================> DEFINITION <====================================*/

/** SXI service thread message queue size */
#define SXI8_MSG_QUEUE_SIZE  (64)
/** SXi thread associated queue name */
#define SXI8_QUEUE_NAME      "sxi8_queue"
/** SXi working thread name */
#define SXI8_THREAD_NAME     "sxi8_thread"

/*******************************************************/
/******** internal sxi8 tread control messages *********/
/*******************************************************/
typedef enum {
    SXI8_TRANSACTION_RESPONSE_TIMER_EXPIRED_MSG_TYPE = 0xFFF0,          /** SXi8 transaction response timer expired message */
    SXI8_STOP_MSG_TYPE,                                                 /** Dedicated SXi thread stop message */
} INTERNAL_SXI8_CONTROL_THREAD_MSG;

/***********************************************/

/*==========================> PRIVATE HELPER FUNCTIONS <======================*/
/* Module response handlers to host dispatches */
static void sxm_sxi8_module_cfg_response(byte *b, int pl);
static void sxm_sxi8_module_generic_response(byte *b, int pl);
static void sxm_sxi8_power_down_response(byte *b, int pl);
static void sxm_sxi8_package_response(byte *b, int pl);
static void sxm_sxi8_package_error_response(byte *b, int pl);
static void sxm_sxi8_status_monitor_error_response(byte *b, int pl);
static void sxm_sxi8_audio_select_error_response(byte *b, int pl);
static void sxm_sxi8_audio_volume_error_response(byte *b, int pl);
static void sxm_sxi8_audio_mute_error_response(byte *b, int pl);
static void sxm_sxi8_audio_tone_error_response(byte *b, int pl);
static void sxm_sxi8_audio_equalizer_error_response(byte *b, int pl);
static void sxm_sxi8_fwu_start_response(byte *b, int pl);
static void sxm_sxi8_fwu_start_error_response(byte *b, int pl);
static void sxm_sxi8_fwu_packet_response(byte *b, int pl);
static void sxm_sxi8_fwu_packet_error_response(byte *b, int pl);
static void sxm_sxi8_alert_packet_error_response(byte *b, int pl);
static void sxm_sxi8_data_service_monitor_error_response(byte *b, int pl);
static void sxm_sxi8_playback_control_error_response(byte *b, int pl);
static void sxm_sxi8_ip_device_auth_response(byte *b, int pl);
static void sxm_sxi8_ip_device_auth_error_response(byte *b, int pl);
static void sxm_sxi8_auth_pellet_response(byte *b, int pl);
static void sxm_sxi8_auth_pellet_error_response(byte *b, int pl);
static void sxm_sxi8_auth_diag_pellet_response(byte *b, int pl);
static void sxm_sxi8_auth_diag_pellet_error_response(byte *b, int pl);
static void sxm_sxi8_diagnostic_mode_error_response(byte *b, int pl);
static void sxm_sxi8_set_production_data_error_response(byte *b, int pl);
static void sxm_sxi8_set_service_data_error_response(byte *b, int pl);
static void sxm_sxi8_ca_container_error_response(byte *b, int pl);
static void sxm_sxi8_sports_flash_configure_error_response(byte *b, int pl);
static void sxm_sxi8_smart_fav_configure_error_response(byte *b, int pl);
static void sxm_sxi8_get_service_data_response(byte *b, int pl);
static void sxm_sxi8_write_memory_error_response(byte *b, int pl);
static void sxm_sxi8_write_serial_flash_error_response(byte *b, int pl);
static void sxm_sxi8_read_memory_response(byte *b, int pl);
static void sxm_sxi8_read_serial_flash_response(byte *b, int pl);
static void sxm_sxi8_read_adi_tuner_data_response(byte *b, int pl);
static void sxm_sxi8_read_nxp_tuner_data_response(byte *b, int pl);
static void sxm_sxi8_read_bdcm_tuner_data_response(byte *b, int pl);
static void sxm_sxi8_write_tuner_data_error_response(byte *b, int pl);
static void sxm_sxi8_tuner_command_response(byte *b, int pl);
static void sxm_sxi8_tunnel_response(byte *b, int pl);
static void sxm_sxi8_adi_tuner_calibration_response(byte *b, int pl);
static void sxm_sxi8_broadcom_tuner_calibration_response(byte *b, int pl);
static void sxm_sxi8_nxp_tuner_calibration_response(byte *b, int pl);
static void sxm_sxi8_gpio_control_response(byte *b, int pl);
static void sxm_sxi8_set_operating_mode_response(byte *b, int pl);
static void sxm_sxi8_uart1_control_response(byte *b, int pl);
static void sxm_sxi8_ddr3_test_control_response(byte *b, int pl);
static void sxm_sxi8_shadow_ram_response(byte *b, int pl);
static void sxm_sxi8_shadow_ram_error_response(byte *b, int pl);
static void sxm_sxi8_maintenance_status_response(byte *b, int pl);
static void sxm_sxi8_debug_command_response(byte *b, int pl);
static void sxm_sxi8_ad_control_error_response(byte *b, int pl);

/* Host dispatch handlers for module dispatches */
static void sxm_sxi8_bic_data_packet_dispatch(byte *b, int pl);
static void sxm_sxi8_spi_status_dispatch(byte *b, int pl);
static void sxm_sxi8_tunnel_from_other_dev_dispatch(byte *b, int pl);
static void sxm_sxi8_time_dispatch(byte *b, int pl);
static void sxm_sxi8_system_status_dispatch(byte *b, int pl);
static void sxm_sxi8_subscription_status_dispatch(byte *b, int pl);
static void sxm_sxi8_event_report_dispatch(byte *b, int pl);
static void sxm_sxi8_messaging_status_dispatch(byte *b, int pl);
static void sxm_sxi8_antenna_aiming_dispatch(byte *b, int pl);
static void sxm_sxi8_signal_status_summary_dispatch(byte *b, int pl);
static void sxm_sxi8_hb_signal_quality_dispatch(byte *b, int pl);
static void sxm_sxi8_lb_signal_quality_dispatch(byte *b, int pl);
static void sxm_sxi8_audio_decoder_status_dispatch(byte *b, int pl);
static void sxm_sxi8_audio_decoder_dtl_status_dispatch(byte *b, int pl);
static void sxm_sxi8_dma_status_dispatch(byte *b, int pl);
static void sxm_sxi8_service_layer_status_dispatch(byte *b, int pl);
static void sxm_sxi8_auth_status_dispatch(byte *b, int pl);
static void sxm_sxi8_hb_fft_dispatch(byte *b, int pl);
static void sxm_sxi8_hb_overlay_pipe_status_dispatch(byte *b, int pl);
static void sxm_sxi8_lb_overlay_pipe_status_dispatch(byte *b, int pl);
static void sxm_sxi8_fwu_status_dispatch(byte *b, int pl);
static void sxm_sxi8_adi_tuner_status_dispatch(byte *b, int pl);
static void sxm_sxi8_nxp_tuner_status_dispatch(byte *b, int pl);
static void sxm_sxi8_bdcm_tuner_status_dispatch(byte *b, int pl);
static void sxm_sxi8_printf_from_mod_dispatch(byte *b, int pl);
static void sxm_sxi8_now_playing_dispatch(byte *b, int pl);
static void sxm_sxi8_metadata_reference_dispatch(byte *b, int pl);
static void sxm_sxi8_la_metadata_reference_dispatch(byte *b, int pl);
static void sxm_sxi8_data_service_status_dispatch(byte *b, int pl);
static void sxm_sxi8_raw_data_packet_dispatch(byte *b, int pl);
static void sxm_sxi8_queue_status_dispatch(byte *b, int pl);
static void sxm_sxi8_hb_ate_dispatch(byte *b, int pl);
static void sxm_sxi8_lb_ate_dispatch(byte *b, int pl);
static void sxm_sxi8_dsmt_data_packet_dispatch(byte *b, int pl);
static void sxm_sxi8_scads_data_packet_dispatch(byte *b, int pl);
static void sxm_sxi8_channel_info_dispatch(byte *b, int pl);
static void sxm_sxi8_bic_status_dispatch(byte *b, int pl);
static void sxm_sxi8_cap_status_dispatch(byte*b, int pl);
static void sxm_sxi8_tune_mix_track_evaluation_dispatch(byte*b, int pl);
static void sxm_sxi8_sportsflash_event_dispatch(byte *b, int pl);
static void sxm_sxi8_auth_detailed_status_dispatch(byte *b, int pl);
static void sxm_sxi8_ca_error_indication_dispatch(byte *b, int pl);
static void sxm_sxi8_ca_debug_indication_dispatch(byte *b, int pl);
static void sxm_sxi8_channel_status_dispatch(byte *b, int pl);
static void sxm_sxi8_sequential_content_dispatch(byte *b, int pl);
static void sxm_sxi8_ca_diagnostic_indication_dispatch(byte *b, int pl);
static void sxm_sxi8_tunemix_content_dispatch(byte *b, int pl);
static void sxm_sxi8_hb_mfc_dispatch(byte *b, int pl);
static void sxm_sxi8_lb_mfc_dispatch(byte *b, int pl);
static void sxm_sxi8_app_payload_element_dispatch(byte *b, int pl);
static void sxm_build_adi_audio_tuner_data_dispatch_buff(Sxi8WriteAdiTunerDataDispatch *pDispatchData, UINT8 *pBuff, UINT8 *pByteCount);
static void sxm_build_nxp_audio_tuner_data_dispatch_buff(Sxi8WriteNxpTunerDataDispatch *pDispatchData, UINT8 *pBuff, UINT8 *pByteCount);
static void sxm_build_bdcm_audio_tuner_data_dispatch_buff(Sxi8WriteBdcmTunerDataDispatch *pDispatchData, UINT8 *pBuff, UINT8 *pByteCount);
static void sxm_sxi8_process_tunnel_message(void);
static void sxm_sxi8_cn_status_dispatch(byte *b, int pl);
static void sxm_sxi8_avs_status_dispatch(byte *b, int pl);

/*==========================> SXI8 PROTOCOL MESSAGE TYPES <===================*/
typedef enum {
    HOST_TO_MODULE_DISPATCH = 0,
    MODULE_TO_HOST_DISPATCH,
    MODULE_TO_HOST_RESPONSE,
    HOST_TO_MODULE_RESPONSE,
    HOST_TO_MOD_OR_MOD_TO_HOST_RESPONSE,
    HOST_TO_MOD_OR_MOD_TO_HOST_DISPATCH,
    UNSUPPORTED_MSG_TYPE
} SXI8_MSG_TYPE;

typedef struct {
    UINT8 msgId;
    SXI8_MSG_TYPE msgType;
} SXI8_MSG_INFO;

/*============================================================================*/


/* information qualifying each message from SXi8 protocol */
const SXI8_MSG_INFO sxi8MsgInfo[] = {
    {SXI8_MODULE_CFG_DISPATCH,                      HOST_TO_MODULE_DISPATCH},
    {SXI8_MODULE_CFG_RESPONSE,                      MODULE_TO_HOST_RESPONSE},
    {SXI8_BIC_DATA_PACKET_DISPATCH,                 MODULE_TO_HOST_DISPATCH},
    {SXI8_GENERIC_RESPONSE,                         HOST_TO_MOD_OR_MOD_TO_HOST_RESPONSE},
    {SXI8_POWER_DOWN_DISPATCH,                      HOST_TO_MODULE_DISPATCH},
    {SXI8_POWER_DOWN_RESPONSE,                      MODULE_TO_HOST_RESPONSE},
    {SXI8_SPI_STATUS_DISPATCH,                      HOST_TO_MODULE_DISPATCH},
    {SXI8_PACKAGE_DISPATCH,                         HOST_TO_MODULE_DISPATCH},
    {SXI8_PACKAGE_RESPONSE,                         MODULE_TO_HOST_RESPONSE},
    {SXI8_PACKAGE_ERROR_RESPONSE,                   MODULE_TO_HOST_RESPONSE},
    {SXI8_TUNNEL_DISPATCH,                          HOST_TO_MOD_OR_MOD_TO_HOST_DISPATCH},
    {SXI8_IP_DEVICE_AUTH_DISPATCH,                  HOST_TO_MODULE_DISPATCH},
    {SXI8_IP_DEVICE_AUTH_RESPONSE,                  MODULE_TO_HOST_RESPONSE},
    {SXI8_IP_DEVICE_AUTH_ERROR_RESPONSE,            MODULE_TO_HOST_RESPONSE},
    {SXI8_AUTH_PELLET_DISPATCH,                     HOST_TO_MODULE_DISPATCH},
    {SXI8_AUTH_PELLET_RESPONSE,                     MODULE_TO_HOST_RESPONSE},
    {SXI8_AUTH_PELLET_ERROR_RESPONSE,               MODULE_TO_HOST_RESPONSE},
    {SXI8_CA_CONTAINER_DISPATCH,                    HOST_TO_MODULE_DISPATCH},
    {SXI8_CA_CONTAINER_ERROR_RESPONSE,              MODULE_TO_HOST_RESPONSE},
    {SXI8_TIME_DISPATCH,                            MODULE_TO_HOST_DISPATCH},
    {SXI8_SYSTEM_STATUS_DISPATCH,                   MODULE_TO_HOST_DISPATCH},
    {SXI8_SUBSCRIPTION_STATUS_DISPATCH,             MODULE_TO_HOST_DISPATCH},
    {SXI8_EVENT_REPORT_DISPATCH,                    MODULE_TO_HOST_DISPATCH},
    {SXI8_STATUS_MONITOR_DISPATCH,                  HOST_TO_MODULE_DISPATCH},
    {SXI8_STATUS_MONITOR_ERROR_RESPONSE,            MODULE_TO_HOST_RESPONSE},
    {SXI8_MESSAGING_STATUS_DISPATCH,                MODULE_TO_HOST_DISPATCH},
    {SXI8_ANTENNA_AIMING_DISPATCH,                  MODULE_TO_HOST_DISPATCH},
    {SXI8_SIGNAL_STATUS_SUMMARY_DISPATCH,           MODULE_TO_HOST_DISPATCH},
    {SXI8_HB_SIGNAL_QUALITY_DISPATCH,               MODULE_TO_HOST_DISPATCH},
    {SXI8_LB_SIGNAL_QUALITY_DISPATCH,               MODULE_TO_HOST_DISPATCH},
    {SXI8_AUDIO_DEC_STATUS_DISPATCH,                MODULE_TO_HOST_DISPATCH},
    {SXI8_AUDIO_DEC_DTL_STATUS_DISPATCH,            MODULE_TO_HOST_DISPATCH},
    {SXI8_DMA_STATUS_DISPATCH,                      MODULE_TO_HOST_DISPATCH},
    {SXI8_SERVICE_LAYER_STATUS_DISPATCH,            MODULE_TO_HOST_DISPATCH},
    {SXI8_READ_TUNER_DATA_DISPATCH,                 HOST_TO_MODULE_DISPATCH},
    {SXI8_HB_FFT_DISPATCH,                          MODULE_TO_HOST_DISPATCH},
    {SXI8_HB_OVERLAY_PIPE_STATUS_DISPATCH,          MODULE_TO_HOST_DISPATCH},
    {SXI8_LB_OVERLAY_PIPE_STATUS_DISPATCH,          MODULE_TO_HOST_DISPATCH},
    {SXI8_AUTH_STATUS_DISPATCH,                     MODULE_TO_HOST_DISPATCH},
    {SXI8_AUTH_DETAILED_STATUS_DISPATCH,            MODULE_TO_HOST_DISPATCH},
    {SXI8_CA_ERROR_INDICATION_DISPATCH,             MODULE_TO_HOST_DISPATCH},
    {SXI8_CA_DEBUG_INDICATION_DISPATCH,             MODULE_TO_HOST_DISPATCH},
    {SXI8_AUDIO_SELECT_DISPATCH,                    HOST_TO_MODULE_DISPATCH},
    {SXI8_AUDIO_SELECT_ERROR_RESPONSE,              MODULE_TO_HOST_RESPONSE},
    {SXI8_NOW_PLAYING_DISPATCH,                     MODULE_TO_HOST_DISPATCH},
    {SXI8_CA_DIAGNOSTIC_MODE_ERROR_RESPONSE,        MODULE_TO_HOST_RESPONSE},
    {SXI8_PLAYBACK_CONTROL_DISPATCH,                HOST_TO_MODULE_DISPATCH},
    {SXI8_PLAYBACK_CONTROL_ERROR_RESPONSE,          MODULE_TO_HOST_RESPONSE},
    {SXI8_CHANNEL_STATUS_DISPATCH,                  MODULE_TO_HOST_DISPATCH},
    {SXI8_SMART_FAV_CONFIGURE_DISPATCH,             HOST_TO_MODULE_DISPATCH},
    {SXI8_SEQUENTIAL_CONTENT_DISPATCH,              MODULE_TO_HOST_DISPATCH},
    {SXI8_CA_DIGNOSTIC_INDICATION_DISPATCH,         MODULE_TO_HOST_DISPATCH},
    {SXI8_SPORTSFLASH_CONFIGURE_DISPATCH,           HOST_TO_MODULE_DISPATCH},
    {SXI8_SPORTSFLASH_EVENT_DISPATCH,               MODULE_TO_HOST_DISPATCH},
    {SXI8_CA_DIAGNOSTIC_MODE_DISPATCH,              HOST_TO_MODULE_DISPATCH },
    {SXI8_TUNEMIX_CONTENT_DISPATCH,                 MODULE_TO_HOST_DISPATCH},
    {SXI8_ALERT_PACKET_DISPATCH,                    HOST_TO_MODULE_DISPATCH},
    {SXI8_ALERT_PACKET_ERROR_RESPONSE,              MODULE_TO_HOST_RESPONSE},
    {SXI8_METADATA_REFERENCE_DISPATCH,              MODULE_TO_HOST_DISPATCH},
    {SXI8_LA_METADATA_REFERENCE_DISPATCH,           MODULE_TO_HOST_DISPATCH},
    {SXI8_AUDIO_VOLUME_DISPATCH,                    HOST_TO_MODULE_DISPATCH},
    {SXI8_AUDIO_VOLUME_ERROR_RESPONSE,              MODULE_TO_HOST_RESPONSE},
    {SXI8_AUDIO_MUTE_DISPATCH,                      HOST_TO_MODULE_DISPATCH},
    {SXI8_AUDIO_MUTE_ERROR_RESPONSE,                MODULE_TO_HOST_RESPONSE},
    {SXI8_AUDIO_TONE_DISPATCH,                      HOST_TO_MODULE_DISPATCH},
    {SXI8_AUDIO_TONE_ERROR_RESPONSE,                MODULE_TO_HOST_RESPONSE},
    {SXI8_AUDIO_EQUALIZER_DISPATCH,                 HOST_TO_MODULE_DISPATCH},
    {SXI8_AUDIO_EQUALIZER_ERROR_RESPONSE,           MODULE_TO_HOST_RESPONSE},
    {SXI8_FWU_START_DISPATCH,                       HOST_TO_MODULE_DISPATCH},
    {SXI8_FWU_START_RESPONSE,                       MODULE_TO_HOST_RESPONSE},
    {SXI8_FWU_START_ERROR_RESPONSE,                 MODULE_TO_HOST_RESPONSE},
    {SXI8_FWU_PACKET_DISPATCH,                      HOST_TO_MODULE_DISPATCH},
    {SXI8_FWU_PACKET_RESPONSE,                      MODULE_TO_HOST_RESPONSE},
    {SXI8_FWU_PACKET_ERROR_RESPONSE,                MODULE_TO_HOST_RESPONSE},
    {SXI8_FWU_STATUS_DISPATCH,                      MODULE_TO_HOST_DISPATCH},
    {SXI8_ADI_TUNER_STATUS_DISPATCH,                MODULE_TO_HOST_DISPATCH},
    {SXI8_NXP_TUNER_STATUS_DISPATCH,                MODULE_TO_HOST_DISPATCH},
    {SXI8_BDCM_TUNER_STATUS_DISPATCH,               MODULE_TO_HOST_DISPATCH},
    {SXI8_DATA_SERVICE_MONITOR_DISPATCH,            HOST_TO_MODULE_DISPATCH},
    {SXI8_DATA_SERVICE_MONITOR_ERROR_RESPONSE,      MODULE_TO_HOST_RESPONSE},
    {SXI8_DATA_SERVICE_STATUS_DISPATCH,             MODULE_TO_HOST_DISPATCH},
    {SXI8_SDTP_DATA_PACKET_DISPATCH,                MODULE_TO_HOST_DISPATCH},
    {SXI8_SXAPP_DATA_PACKET_DISPATCH,               MODULE_TO_HOST_DISPATCH},
    {SXI8_RAW_DATA_PACKET_DISPATCH,                 MODULE_TO_HOST_DISPATCH},
    {SXI8_PRINTF_DISPATCH,                          HOST_TO_MOD_OR_MOD_TO_HOST_DISPATCH},
    {SXI8_AUTH_DIAG_PELLET_DISPATCH,                HOST_TO_MODULE_DISPATCH},
    {SXI8_AUTH_DIAG_PELLET_RESPONSE,                MODULE_TO_HOST_RESPONSE},
    {SXI8_AUTH_DIAG_PELLET_ERROR_RESPONSE,          MODULE_TO_HOST_RESPONSE},
    {SXI8_SPORTS_FLASH_CONFIGURE_ERROR_RESPONSE,    MODULE_TO_HOST_RESPONSE},
    {SXI8_SMART_FAV_CONFIGURE_ERROR_RESPONSE,       MODULE_TO_HOST_RESPONSE},
    {SXI8_SET_PRODUCTION_DATA_DISPATCH,             HOST_TO_MODULE_DISPATCH},
    {SXI8_SET_SERVICE_DATA_DISPATCH,                HOST_TO_MODULE_DISPATCH},
    {SXI8_GET_SERVICE_DATA_DISPATCH,                HOST_TO_MODULE_DISPATCH},
    {SXI8_GET_SERVICE_DATA_RESPONSE,                MODULE_TO_HOST_RESPONSE},
    {SXI8_SET_PRODUCTON_DATA_ERROR_RESPONSE,        MODULE_TO_HOST_RESPONSE},
    {SXI8_SET_SERVICE_DATA_ERROR_RESPONSE,          MODULE_TO_HOST_RESPONSE},
    {SXI8_QUEUE_STATUS_DISPATCH,                    MODULE_TO_HOST_DISPATCH},
    {SXI8_HB_ATE_DISPATCH,                          MODULE_TO_HOST_DISPATCH},
    {SXI8_LB_ATE_DISPATCH,                          MODULE_TO_HOST_DISPATCH},
    {SXI8_DSMT_DATA_PACKET_DISPATCH,                MODULE_TO_HOST_DISPATCH},
    {SXI8_SCADS_DATA_PACKET_DISPATCH,               MODULE_TO_HOST_DISPATCH},
    {SXI8_CHANNEL_INFO_DISPATCH,                    MODULE_TO_HOST_DISPATCH},
    {SXI8_BIC_STATUS_DISPATCH,                      MODULE_TO_HOST_DISPATCH},
    {SXI8_WRITE_MEMORY_DISPATCH,                    HOST_TO_MODULE_DISPATCH},
    {SXI8_WRITE_MEMORY_ERROR_RESPONSE,              MODULE_TO_HOST_RESPONSE},
    {SXI8_WRITE_SERIAL_FLASH_DISPATCH,              HOST_TO_MODULE_DISPATCH},
    {SXI8_WRITE_SERIAL_FLASH_ERROR_RESPONSE,        MODULE_TO_HOST_RESPONSE},
    {SXI8_READ_MEMORY_DISPATCH,                     HOST_TO_MODULE_DISPATCH},
    {SXI8_READ_MEMORY_RESPONSE,                     MODULE_TO_HOST_RESPONSE},
    {SXI8_READ_SERIAL_FLASH_DISPATCH,               HOST_TO_MODULE_DISPATCH},
    {SXI8_READ_SERIAL_FLASH_RESPONSE,               MODULE_TO_HOST_RESPONSE},
    {SXI8_CAP_STATUS_DISPATCH,                      MODULE_TO_HOST_DISPATCH},
    {SXI8_READ_ADI_TUNER_DATA_RESPONSE,             MODULE_TO_HOST_RESPONSE},
    {SXI8_READ_NXP_TUNER_DATA_RESPONSE,             MODULE_TO_HOST_RESPONSE},
    {SXI8_READ_BDCM_TUNER_DATA_RESPONSE,            MODULE_TO_HOST_RESPONSE},
    {SXI8_WRITE_ADI_TUNER_DATA_DISPATCH,            HOST_TO_MODULE_DISPATCH},
    {SXI8_WRITE_NXP_TUNER_DATA_DISPATCH,            HOST_TO_MODULE_DISPATCH},
    {SXI8_WRITE_BDCM_TUNER_DATA_DISPATCH,           HOST_TO_MODULE_DISPATCH},
    {SXI8_WRITE_TUNER_DATA_ERROR_RESPONSE,          MODULE_TO_HOST_RESPONSE},
    {SXI8_TUNER_COMMAND_DISPATCH,                   HOST_TO_MODULE_DISPATCH},
    {SXI8_TUNER_COMMAND_RESPONSE,                   MODULE_TO_HOST_RESPONSE},
    {SXI8_TUNNEL_RESPONSE,                          HOST_TO_MOD_OR_MOD_TO_HOST_RESPONSE},
    {SXI8_TUNER_CALIBRATION_DISPATCH,               HOST_TO_MODULE_DISPATCH},
    {SXI8_NXP_TUNER_CALIBRATION_RESPONSE,           MODULE_TO_HOST_RESPONSE},
    {SXI8_GPIO_CONTROL_DISPATCH,                    HOST_TO_MODULE_DISPATCH},
    {SXI8_GPIO_CONTROL_RESPONSE,                    MODULE_TO_HOST_RESPONSE},
    {SXI8_SET_OPERATING_MODE_DISPATCH,              HOST_TO_MODULE_DISPATCH},
    {SXI8_SET_OPERATING_MODE_RESPONSE,              MODULE_TO_HOST_RESPONSE},
    {SXI8_UART1_CONTROL_DISPATCH,                   HOST_TO_MODULE_DISPATCH},
    {SXI8_UART1_CONTROL_RESPONSE,                   MODULE_TO_HOST_RESPONSE},
    {SXI8_DDR3_TEST_CONTROL_DISPATCH,               HOST_TO_MODULE_DISPATCH},
    {SXI8_DDR3_TEST_CONTROL_RESPONSE,               MODULE_TO_HOST_RESPONSE},
    {SXI8_SHADOW_RAM_DISPATCH,                      HOST_TO_MODULE_DISPATCH},
    {SXI8_SHADOW_RAM_RESPONSE,                      MODULE_TO_HOST_RESPONSE},
    {SXI8_SHADOW_RAM_ERROR_RESPONSE,                MODULE_TO_HOST_RESPONSE},
    {SXI8_ADI_TUNER_CALIBRATION_RESPONSE,           MODULE_TO_HOST_RESPONSE},
    {SXI8_BROADCOM_TUNER_CALIBRATION_RESPONSE,      MODULE_TO_HOST_RESPONSE},
    {SXI8_TUNEMIX_TRACK_EVALUATION_DISPATCH,        MODULE_TO_HOST_DISPATCH},
    {SXI8_MAINTENANCE_STATUS_DISPATCH,              HOST_TO_MODULE_DISPATCH},
    {SXI8_MAINTENANCE_STATUS_RESPONSE,              MODULE_TO_HOST_RESPONSE},
    {SXI8_CN_STATUS_DISPATCH,                       MODULE_TO_HOST_DISPATCH},
    {SXI8_DEBUG_COMMAND_DISPATCH,                   HOST_TO_MODULE_DISPATCH},
    {SXI8_DEBUG_COMMAND_RESPONSE,                   MODULE_TO_HOST_RESPONSE},
    {SXI8_AVS_STATUS_DISPATCH,                      MODULE_TO_HOST_DISPATCH},
    {SXI8_AD_CONTROL_DISPATCH,                      HOST_TO_MODULE_DISPATCH},
    {SXI8_AD_CONTROL_ERROR_RESPONSE,                MODULE_TO_HOST_RESPONSE}
};
/*============================================================================*/

/*============================================================================*/
/*==========================> SXI8 MODULE TO HOST MESSAGE HANDLERS <==========*/
/*============================================================================*/

/* SXI8 Module Response Message Handlers  (m -> h) */
typedef struct {
    /**  response message id */
    byte msgid;
    /** response handler */
    void(*hrsp)(byte *, int);
} RspHandler;

/* SXI8 Module Dispatch Message Handlers (m -> h) */
typedef struct {
    /**  dispatch message id */
    byte msgid;
    /** dispatch handler */
    void(*hdispatch)(byte *, int);
} DispatchHandler;
/*============================================================================*/

/*============================================================================*/
/* IMPORTANT: table must be sorted by message id */
static const RspHandler resph[] = {
    {SXI8_MODULE_CFG_RESPONSE,                      &sxm_sxi8_module_cfg_response                   },
    {SXI8_GENERIC_RESPONSE,                         &sxm_sxi8_module_generic_response               },
    {SXI8_POWER_DOWN_RESPONSE,                      &sxm_sxi8_power_down_response                   },
    {SXI8_PACKAGE_RESPONSE,                         &sxm_sxi8_package_response                      },
    {SXI8_PACKAGE_ERROR_RESPONSE,                   &sxm_sxi8_package_error_response                },
    {SXI8_STATUS_MONITOR_ERROR_RESPONSE,            &sxm_sxi8_status_monitor_error_response         },
    {SXI8_AUDIO_SELECT_ERROR_RESPONSE,              &sxm_sxi8_audio_select_error_response           },
    {SXI8_AUDIO_VOLUME_ERROR_RESPONSE,              &sxm_sxi8_audio_volume_error_response           },
    {SXI8_AUDIO_MUTE_ERROR_RESPONSE,                &sxm_sxi8_audio_mute_error_response             },
    {SXI8_AUDIO_TONE_ERROR_RESPONSE,                &sxm_sxi8_audio_tone_error_response             },
    {SXI8_AUDIO_EQUALIZER_ERROR_RESPONSE,           &sxm_sxi8_audio_equalizer_error_response        },
    {SXI8_FWU_START_RESPONSE,                       &sxm_sxi8_fwu_start_response                    },
    {SXI8_FWU_START_ERROR_RESPONSE,                 &sxm_sxi8_fwu_start_error_response              },
    {SXI8_FWU_PACKET_RESPONSE,                      &sxm_sxi8_fwu_packet_response                   },
    {SXI8_FWU_PACKET_ERROR_RESPONSE,                &sxm_sxi8_fwu_packet_error_response             },
    {SXI8_ALERT_PACKET_ERROR_RESPONSE,              &sxm_sxi8_alert_packet_error_response           },
    {SXI8_DATA_SERVICE_MONITOR_ERROR_RESPONSE,      &sxm_sxi8_data_service_monitor_error_response   },
    {SXI8_CA_DIAGNOSTIC_MODE_ERROR_RESPONSE,        &sxm_sxi8_diagnostic_mode_error_response        },
    {SXI8_PLAYBACK_CONTROL_ERROR_RESPONSE,          &sxm_sxi8_playback_control_error_response       },
    {SXI8_IP_DEVICE_AUTH_RESPONSE,                  &sxm_sxi8_ip_device_auth_response               },
    {SXI8_IP_DEVICE_AUTH_ERROR_RESPONSE,            &sxm_sxi8_ip_device_auth_error_response         },
    {SXI8_AUTH_PELLET_RESPONSE,                     &sxm_sxi8_auth_pellet_response                  },
    {SXI8_AUTH_PELLET_ERROR_RESPONSE,               &sxm_sxi8_auth_pellet_error_response            },
    {SXI8_AUTH_DIAG_PELLET_RESPONSE,                &sxm_sxi8_auth_diag_pellet_response             },
    {SXI8_AUTH_DIAG_PELLET_ERROR_RESPONSE,          &sxm_sxi8_auth_diag_pellet_error_response       },
    {SXI8_CA_CONTAINER_ERROR_RESPONSE,              &sxm_sxi8_ca_container_error_response           },
    {SXI8_SPORTS_FLASH_CONFIGURE_ERROR_RESPONSE,    &sxm_sxi8_sports_flash_configure_error_response },
    {SXI8_SMART_FAV_CONFIGURE_ERROR_RESPONSE,       &sxm_sxi8_smart_fav_configure_error_response    },
    {SXI8_GET_SERVICE_DATA_RESPONSE,                &sxm_sxi8_get_service_data_response             },
    {SXI8_SET_PRODUCTON_DATA_ERROR_RESPONSE,        &sxm_sxi8_set_production_data_error_response    },
    {SXI8_SET_SERVICE_DATA_ERROR_RESPONSE,          &sxm_sxi8_set_service_data_error_response       },
    {SXI8_WRITE_MEMORY_ERROR_RESPONSE,              &sxm_sxi8_write_memory_error_response           },
    {SXI8_WRITE_SERIAL_FLASH_ERROR_RESPONSE,        &sxm_sxi8_write_serial_flash_error_response     },
    {SXI8_READ_MEMORY_RESPONSE,                     &sxm_sxi8_read_memory_response                  },
    {SXI8_READ_SERIAL_FLASH_RESPONSE,               &sxm_sxi8_read_serial_flash_response            },
    {SXI8_READ_ADI_TUNER_DATA_RESPONSE,             &sxm_sxi8_read_adi_tuner_data_response          },
    {SXI8_READ_NXP_TUNER_DATA_RESPONSE,             &sxm_sxi8_read_nxp_tuner_data_response          },
    {SXI8_READ_BDCM_TUNER_DATA_RESPONSE,            &sxm_sxi8_read_bdcm_tuner_data_response         },
    {SXI8_WRITE_TUNER_DATA_ERROR_RESPONSE,          &sxm_sxi8_write_tuner_data_error_response       },
    {SXI8_TUNER_COMMAND_RESPONSE,                   &sxm_sxi8_tuner_command_response                },
    {SXI8_TUNNEL_RESPONSE,                          &sxm_sxi8_tunnel_response                       },
    {SXI8_NXP_TUNER_CALIBRATION_RESPONSE,           &sxm_sxi8_nxp_tuner_calibration_response        },
    {SXI8_GPIO_CONTROL_RESPONSE,                    &sxm_sxi8_gpio_control_response                 },
    {SXI8_SET_OPERATING_MODE_RESPONSE,              &sxm_sxi8_set_operating_mode_response           },
    {SXI8_UART1_CONTROL_RESPONSE,                   &sxm_sxi8_uart1_control_response                },
    {SXI8_DDR3_TEST_CONTROL_RESPONSE,               &sxm_sxi8_ddr3_test_control_response            },
    {SXI8_SHADOW_RAM_RESPONSE,                      &sxm_sxi8_shadow_ram_response                   },
    {SXI8_SHADOW_RAM_ERROR_RESPONSE,                &sxm_sxi8_shadow_ram_error_response             },
    {SXI8_ADI_TUNER_CALIBRATION_RESPONSE,           &sxm_sxi8_adi_tuner_calibration_response        },
    {SXI8_BROADCOM_TUNER_CALIBRATION_RESPONSE,      &sxm_sxi8_broadcom_tuner_calibration_response   },
    {SXI8_MAINTENANCE_STATUS_RESPONSE,              &sxm_sxi8_maintenance_status_response           },
    {SXI8_DEBUG_COMMAND_RESPONSE,                   &sxm_sxi8_debug_command_response                },
    {SXI8_AD_CONTROL_ERROR_RESPONSE,                &sxm_sxi8_ad_control_error_response             }
};
/*============================================================================*/

/*============================================================================*/
/* IMPORTANT: table must be sorted by message id */
static const DispatchHandler dispatchh[] = {
    {SXI8_BIC_DATA_PACKET_DISPATCH,                 &sxm_sxi8_bic_data_packet_dispatch              },
    {SXI8_SPI_STATUS_DISPATCH,                      &sxm_sxi8_spi_status_dispatch                   },
    {SXI8_TUNNEL_DISPATCH,                          &sxm_sxi8_tunnel_from_other_dev_dispatch        },
    {SXI8_TIME_DISPATCH,                            &sxm_sxi8_time_dispatch                         },
    {SXI8_SYSTEM_STATUS_DISPATCH,                   &sxm_sxi8_system_status_dispatch                },
    {SXI8_SUBSCRIPTION_STATUS_DISPATCH,             &sxm_sxi8_subscription_status_dispatch          },
    {SXI8_EVENT_REPORT_DISPATCH,                    &sxm_sxi8_event_report_dispatch                 },
    {SXI8_MESSAGING_STATUS_DISPATCH,                &sxm_sxi8_messaging_status_dispatch             },
    {SXI8_ANTENNA_AIMING_DISPATCH,                  &sxm_sxi8_antenna_aiming_dispatch               },
    {SXI8_SIGNAL_STATUS_SUMMARY_DISPATCH,           &sxm_sxi8_signal_status_summary_dispatch        },
    {SXI8_HB_SIGNAL_QUALITY_DISPATCH,               &sxm_sxi8_hb_signal_quality_dispatch            },
    {SXI8_LB_SIGNAL_QUALITY_DISPATCH,               &sxm_sxi8_lb_signal_quality_dispatch            },
    {SXI8_AUDIO_DEC_STATUS_DISPATCH,                &sxm_sxi8_audio_decoder_status_dispatch         },
    {SXI8_AUDIO_DEC_DTL_STATUS_DISPATCH,            &sxm_sxi8_audio_decoder_dtl_status_dispatch     },
    {SXI8_DMA_STATUS_DISPATCH,                      &sxm_sxi8_dma_status_dispatch                   },
    {SXI8_SERVICE_LAYER_STATUS_DISPATCH,            &sxm_sxi8_service_layer_status_dispatch         },
    {SXI8_AUTH_STATUS_DISPATCH,                     &sxm_sxi8_auth_status_dispatch                  },
    {SXI8_HB_FFT_DISPATCH,                          &sxm_sxi8_hb_fft_dispatch                       },
    {SXI8_HB_OVERLAY_PIPE_STATUS_DISPATCH,          &sxm_sxi8_hb_overlay_pipe_status_dispatch       },
    {SXI8_LB_OVERLAY_PIPE_STATUS_DISPATCH,          &sxm_sxi8_lb_overlay_pipe_status_dispatch       },
    {SXI8_HB_MFC_DISPATCH,                          &sxm_sxi8_hb_mfc_dispatch                       },
    {SXI8_FWU_STATUS_DISPATCH,                      &sxm_sxi8_fwu_status_dispatch                   },
    {SXI8_ADI_TUNER_STATUS_DISPATCH,                &sxm_sxi8_adi_tuner_status_dispatch             },
    {SXI8_NXP_TUNER_STATUS_DISPATCH,                &sxm_sxi8_nxp_tuner_status_dispatch             },
    {SXI8_BDCM_TUNER_STATUS_DISPATCH,               &sxm_sxi8_bdcm_tuner_status_dispatch            },
    {SXI8_PRINTF_DISPATCH,                          &sxm_sxi8_printf_from_mod_dispatch              },
    {SXI8_NOW_PLAYING_DISPATCH,                     &sxm_sxi8_now_playing_dispatch                  },
    {SXI8_SCADS_DATA_PACKET_DISPATCH,               &sxm_sxi8_scads_data_packet_dispatch            },
    {SXI8_METADATA_REFERENCE_DISPATCH,              &sxm_sxi8_metadata_reference_dispatch           },
    {SXI8_LA_METADATA_REFERENCE_DISPATCH,           &sxm_sxi8_la_metadata_reference_dispatch        },
    {SXI8_DATA_SERVICE_STATUS_DISPATCH,             &sxm_sxi8_data_service_status_dispatch          },
    {SXI8_RAW_DATA_PACKET_DISPATCH,                 &sxm_sxi8_raw_data_packet_dispatch              },
    {SXI8_SPORTSFLASH_EVENT_DISPATCH,               &sxm_sxi8_sportsflash_event_dispatch            },
    {SXI8_AUTH_DETAILED_STATUS_DISPATCH,            &sxm_sxi8_auth_detailed_status_dispatch         },
    {SXI8_CA_ERROR_INDICATION_DISPATCH,             &sxm_sxi8_ca_error_indication_dispatch          },
    {SXI8_CA_DEBUG_INDICATION_DISPATCH,             &sxm_sxi8_ca_debug_indication_dispatch          },
    {SXI8_CHANNEL_STATUS_DISPATCH,                  &sxm_sxi8_channel_status_dispatch               },
    {SXI8_SEQUENTIAL_CONTENT_DISPATCH,              &sxm_sxi8_sequential_content_dispatch           },
    {SXI8_CA_DIGNOSTIC_INDICATION_DISPATCH,         &sxm_sxi8_ca_diagnostic_indication_dispatch     },
    {SXI8_TUNEMIX_CONTENT_DISPATCH,                 &sxm_sxi8_tunemix_content_dispatch              },
    {SXI8_LB_MFC_DISPATCH,                          &sxm_sxi8_lb_mfc_dispatch                       },
    {SXI8_APP_PAYLOAD_ELEMENT_DISPATCH,             &sxm_sxi8_app_payload_element_dispatch          },
    {SXI8_QUEUE_STATUS_DISPATCH,                    &sxm_sxi8_queue_status_dispatch                 },
    {SXI8_HB_ATE_DISPATCH,                          &sxm_sxi8_hb_ate_dispatch                       },
    {SXI8_LB_ATE_DISPATCH,                          &sxm_sxi8_lb_ate_dispatch                       },
    {SXI8_DSMT_DATA_PACKET_DISPATCH,                &sxm_sxi8_dsmt_data_packet_dispatch             },
    {SXI8_CHANNEL_INFO_DISPATCH,                    &sxm_sxi8_channel_info_dispatch                 },
    {SXI8_BIC_STATUS_DISPATCH,                      &sxm_sxi8_bic_status_dispatch                   },
    {SXI8_CAP_STATUS_DISPATCH,                      &sxm_sxi8_cap_status_dispatch                   },
    {SXI8_TUNEMIX_TRACK_EVALUATION_DISPATCH,        &sxm_sxi8_tune_mix_track_evaluation_dispatch    },
    {SXI8_CN_STATUS_DISPATCH,                       &sxm_sxi8_cn_status_dispatch                    },
    {SXI8_AVS_STATUS_DISPATCH,                      &sxm_sxi8_avs_status_dispatch                   },

};

/*============================================================================*/

/*============================================================================*/
/* Host to module dispatch messages packing format */
#define SXI8_MODULE_CFG             SXI8_MODULE_CFG_DISPATCH,                   "bi"
#define SXI8_POWER_DOWN             SXI8_POWER_DOWN_DISPATCH,                   "b"
#define SXI8_PACKAGE                SXI8_PACKAGE_DISPATCH,                      "bb"
#define SXI8_IP_DEVICE_AUTH         SXI8_IP_DEVICE_AUTH_DISPATCH,               "zB"
#define SXI8_AUTH_PELLET            SXI8_AUTH_PELLET_DISPATCH,                  ""
#define SXI8_CA_CONTAINER           SXI8_CA_CONTAINER_DISPATCH,                 "hzB"
#define SXI8_STATUS_MONITOR         SXI8_STATUS_MONITOR_DISPATCH,               "bb"
#define SXI8_READ_TUNER_DATA        SXI8_READ_TUNER_DATA_DISPATCH,               ""
#define SXI8_AUDIO_SELECT           SXI8_AUDIO_SELECT_DISPATCH,                 "bhbbhbbhb"
#define SXI8_PLAYBACK_CONTROL       SXI8_PLAYBACK_CONTROL_DISPATCH,             "bh"
#define SXI8_SMART_FAV_CONFIGURE    SXI8_SMART_FAV_CONFIGURE_DISPATCH,          "zSb"
#define SXI8_SPORTSFLASH_CONFIGURE  SXI8_SPORTSFLASH_CONFIGURE_DISPATCH,        "zS"
#define SXI8_CA_DIAGNOSTIC_MODE     SXI8_CA_DIAGNOSTIC_MODE_DISPATCH,           "izB"
#define SXI8_ALERT_PACKET           SXI8_ALERT_PACKET_DISPATCH,                 "bbb0hzBi"
#define SXI8_AUDIO_VOLUME           SXI8_AUDIO_VOLUME_DISPATCH,                 "b"
#define SXI8_AUDIO_MUTE             SXI8_AUDIO_MUTE_DISPATCH,                   "b"
#define SXI8_AUDIO_TONE             SXI8_AUDIO_TONE_DISPATCH,                   "bb"
#define SXI8_AUDIO_EQUALIZER        SXI8_AUDIO_EQUALIZER_DISPATCH,              "zB"
#define SXI8_FWU_START              SXI8_FWU_START_DISPATCH,                    "ib"
#define SXI8_FWU_PACKET             SXI8_FWU_PACKET_DISPATCH,                   "izB"
#define SXI8_DATA_SERVICE_MONITOR   SXI8_DATA_SERVICE_MONITOR_DISPATCH,         "hbzS"
#define SXI8_PRINTF                 SXI8_PRINTF_DISPATCH,                       "zB"
#define SXI8_AUTH_DIAG_PELLET       SXI8_AUTH_DIAG_PELLET_DISPATCH,             "zB"
#define SXI8_SET_PRODUCTION_DATA    SXI8_SET_PRODUCTION_DATA_DISPATCH,          "zBzB"
#define SXI8_SET_SERVICE_DATA       SXI8_SET_SERVICE_DATA_DISPATCH,             "zBzB"
#define SXI8_GET_SERVICE_DATA       SXI8_GET_SERVICE_DATA_DISPATCH,             ""
#define SXI8_TUNNEL_DATA            SXI8_TUNNEL_DISPATCH,                       "zB"
#define SXI8_WRITE_MEMORY_DATA      SXI8_WRITE_MEMORY_DISPATCH,                 "zBii"
#define SXI8_WRITE_SERIAL_FLASH_DATA SXI8_WRITE_SERIAL_FLASH_DISPATCH,          "zBbibzB"
#define SXI8_READ_MEMORY_DATA       SXI8_READ_MEMORY_DISPATCH,                  "i"
#define SXI8_READ_SERIAL_FLASH_DATA SXI8_READ_SERIAL_FLASH_DISPATCH,            "ib"
#define SXI8_WRITE_ADI_TUNER        SXI8_WRITE_ADI_TUNER_DATA_DISPATCH,         "zB"
#define SXI8_WRITE_NXP_TUNER        SXI8_WRITE_NXP_TUNER_DATA_DISPATCH,         "zB"
#define SXI8_WRITE_BDCM_TUNER       SXI8_WRITE_BDCM_TUNER_DATA_DISPATCH,        "zB"
#define SXI8_TUNER_COMMAND          SXI8_TUNER_COMMAND_DISPATCH,                "bib"
#define SXI8_TUNER_CALIBRATION      SXI8_TUNER_CALIBRATION_DISPATCH,            "b"
#define SXI8_GPIO_CONTROL           SXI8_GPIO_CONTROL_DISPATCH,                 "b"
#define SXI8_SET_OPERATING_MODE     SXI8_SET_OPERATING_MODE_DISPATCH,           "bbbb"
#define SXI8_UART1_CONTROL          SXI8_UART1_CONTROL_DISPATCH,                "b"
#define SXI8_DDR3_TEST_CONTROL      SXI8_DDR3_TEST_CONTROL_DISPATCH,            "bb"
#define SXI8_SHADOW_RAM             SXI8_SHADOW_RAM_DISPATCH,                   "bb"
#define SXI8_MAINTENANCE_STATUS     SXI8_MAINTENANCE_STATUS_DISPATCH,           ""
#define SXI8_DEBUG_COMMAND          SXI8_DEBUG_COMMAND_DISPATCH,                "bii"
#define SXI8_AD_CONTROL             SXI8_AD_CONTROL_DISPATCH,                   "bzBzB"
/*============================================================================*/

/*============================================================================*/
/* dispatches from module for which generic response is not required */
UINT8 modDispatchGenericRspNotNeeded[] = {
    SXI8_BIC_DATA_PACKET_DISPATCH,
    SXI8_SPI_STATUS_DISPATCH,
    SXI8_MESSAGING_STATUS_DISPATCH,
    SXI8_QUEUE_STATUS_DISPATCH,
    SXI8_HB_ATE_DISPATCH,
    SXI8_LB_ATE_DISPATCH,
    SXI8_DSMT_DATA_PACKET_DISPATCH,
    SXI8_SCADS_DATA_PACKET_DISPATCH,
    SXI8_ANTENNA_AIMING_DISPATCH,
    SXI8_SIGNAL_STATUS_SUMMARY_DISPATCH,
    SXI8_HB_SIGNAL_QUALITY_DISPATCH,
    SXI8_LB_SIGNAL_QUALITY_DISPATCH,
    SXI8_AUDIO_DEC_DTL_STATUS_DISPATCH,
    SXI8_DMA_STATUS_DISPATCH,
    SXI8_SERVICE_LAYER_STATUS_DISPATCH,
    SXI8_HB_FFT_DISPATCH,
    SXI8_RAW_DATA_PACKET_DISPATCH,
    SXI8_PRINTF_DISPATCH,
    SXI8_TUNNEL_DISPATCH,
    SXI8_BIC_STATUS_DISPATCH,
    SXI8_CAP_STATUS_DISPATCH,
    SXI8_ADI_TUNER_STATUS_DISPATCH,
    SXI8_NXP_TUNER_STATUS_DISPATCH,
    SXI8_BDCM_TUNER_STATUS_DISPATCH,
    SXI8_CN_STATUS_DISPATCH,
    SXI8_AVS_STATUS_DISPATCH
};

/*============================================================================*/
/* responses from module which complete transaction                           */
UINT8 modRespMsgIdForCompleteTrasaction[] = {
    SXI8_READ_ADI_TUNER_DATA_RESPONSE,
    SXI8_READ_NXP_TUNER_DATA_RESPONSE,
    SXI8_READ_BDCM_TUNER_DATA_RESPONSE,
    SXI8_ADI_TUNER_CALIBRATION_RESPONSE,
    SXI8_BROADCOM_TUNER_CALIBRATION_RESPONSE,
    SXI8_NXP_TUNER_CALIBRATION_RESPONSE,
};

/*============================================================================*/

/*============================================================================*/
/*==========================> Internal initialization status info <===========*/
typedef enum {
    SXI_THREAD_INIT_SUCCESS = 0,
    SXI_THREAD_INIT_FAIL_TIMEOUT,
    SXI_THREAD_INIT_FAIL_TIMER_CREATE_FAIL,
    SXI_THREAD_INIT_FAIL_THREAD_STOP_REQ,
    SXI_THREAD_INIT_FAIL_MODULE_ALREADY_POWERED_UP,
    SXI_THREAD_INIT_FAIL_IO_ERROR,
    SXI_THREAD_INIT_INVALID_MOD_RESPONSE,
    SXI_THREAD_INIT_UNKNOWN
} THREAD_INIT_STATUS;

typedef enum {
    SXI_THREAD_EXIT_IO_ERROR = 0,
    SXI_THREAD_EXIT_STOP_REQ,
    SXI_THREAD_EXIT_UNKNOWN
} THREAD_EXIT_STATUS;
/*============================================================================*/

/*============================================================================*/
extern SXMModuleTimeDispatch moduleTimeDispatch;
extern SXMModuleSystemStatusDispatch moduleSystemStatusDispatch;
extern SXMModuleSubscriptionStatusDispatch moduleSubscriptionStatusDispatch;
extern SXMModuleEventReportDispatch moduleEventReportDispatch;
extern SXMModuleMessagingStatusDispatch moduleMessagingStatusDispatch;
extern SXMModuleAntennaAimingDispatch moduleAntennaAimingDispatch;
extern SXMModuleSignalStatusSummaryDispatch moduleSignalStatusSummaryDispatch;
extern SXMModuleHighBandSignalQualityDispatch moduleHighBandSignalQualityDispatch;
extern SXMModuleLowBandSignalQualityDispatch moduleLowBandSignalQualityDispatch;
extern SXMModuleAudioDecoderStatusDispatch moduleAudioDecoderStatusDispatch;
extern SXMModuleAudioDecoderDetailedStatusDispatch moduleAudioDecoderDetailedStatusDispatch;
extern SXMModuleServiceLayerStatusDispatch moduleServiceLayerStatusDispatch;
extern SXMModuleHighBandFFTDispatch moduleHighBandFFTDispatch;
extern SXMModuleHighBandOverlayPipeStatusDispatch moduleHighBandOverlayPipeStatusDispatch;
extern SXMModuleLowBandOverlayPipeStatusDispatch moduleLowBandOverlayPipeStatusDispatch;
extern SXMModuleMasterFramecountDispatch moduleMasterFramecountDispatch;
extern SXMModuleAuthorizationStatusDispatch moduleAuthorizationStatusDispatch;
extern SXMModuleAuthorizationDetailedStatusDispatch moduleAuthorizationDetailedStatusDispatch;
extern SXMModuleNowPlayingDispatch moduleNowPlayingDispatch;
extern SXMModuleChannelStatusDispatch moduleChannelStatusDispatch;
extern SXMModuleSequentialContentDispatch moduleSequentialContentDispatch;
extern SXMModulePrintfDispatch modulePrintfDispatch;
extern SXMModuleSportsFlashEventDispatch moduleSportsFlashEventDispatch;
extern SXMModuleTuneMixSummaryStatusDispatch moduleTuneMixSummaryStatusDispatch;
extern SXMModuleTuneMixContentDispatch moduleTuneMixContentDispatch;
extern SXMModuleMetadataReferenceDispatch moduleMetadataReferenceDispatch;
extern SXMModuleLaMetadataReferenceDispatch moduleLaMetadataReferenceDispatch;
extern SXMModuleFWUStatusDispatch moduleFWUStatusDispatch;
extern SXMModuleAdiTunerStatusDispatch moduleAdiTunerStatusDispatch;
extern SXMModuleNxpTunerStatusDispatch moduleNxpTunerStatusDispatch;
extern SXMModuleBdcmTunerStatusDispatch moduleBdcmTunerStatusDispatch;
extern SXMModuleDataServiceStatusDispatch moduleDataServiceStatusDispatch;
extern SXMModuleSDTPDataPacketDispatch moduleSDTPDataPacketDispatch;
extern SXMModuleXMAppDataPacketDispatch moduleXMAppDataPacketDispatch;
extern SXMModuleRawPDataPacketDispatch moduleRawDataPacketDispatch;
extern SXMModuleQueueStatusDispatch moduleQueueStatusDispatch;
extern SXMModuleHighBandMfcDispatch moduleHighBandMfcDispatch;
extern SXMModuleLowBandMfcDispatch moduleLowBandMfcDispatch;
extern SXMModuleAppPayloadElementDispatch moduleAppPayloadElementDispatch;

extern SXMModuleConfigResponse moduleConfigResponse;
extern SXMModuleGenericResponse moduleGenericResponse;
extern SXMModulePowerDownResponse modulePowerDownResponse;
extern SXMModulePackageResponse modulePackageResponse;
extern SXMModulePackageErrorResponse modulePackageErrorResponse;
extern SXMModuleIpDeviceAuthResponse moduleIpDeviceAuthResponse;
extern SXMModuleIpDeviceAuthErrorResponse moduleIpDeviceAuthErrorResponse;
extern SXMModuleAuthPelletResponse moduleAuthPelletResponse;
extern SXMModuleAuthPelletErrorResponse moduleAuthPelletErrorResponse;
extern SXMModuleCaContainerErrorResponse moduleCaContainerErrorResponse;
extern SXMModuleStatusMonitorErrorResponse moduleStatusMonitorErrorResponse;
extern SXMModuleAudioSelectErrorResponse moduleAudioSelectErrorResponse;
extern SXMModulePlaybackControlErrorResponse modulePlaybackControlErrorResponse;
extern SXMModuleAlertPacketErrrorResponse moduleAlertPacketErrrorResponse;
extern SXMModuleAudioVolumeErrorResponse moduleAudioVolumeErrorResponse;
extern SXMModuleAudioMuteErrorResponse moduleAudioMuteErrorResponse;
extern SXMModuleAudioToneErrorResponse moduleAudioToneErrorResponse;
extern SXMModuleAudioEqualizerErrorResponse moduleAudioEqualizerErrorResponse;
extern SXMModuleFwuStartResponse moduleFwuStartResponse;
extern SXMModuleFwuStartErrorResponse moduleFwuStartErrorResponse;
extern SXMModuleFwuPacketResponse moduleFwuPacketResponse;
extern SXMModuleFwuPacketErrorResponse moduleFwuPacketErrorResponse;
extern SXMModuleDataServiceMonitorErrorResponse moduleDataServiceMonitorErrorResponse;
extern SXMModuleAuthorizationDiagPelletResponse moduleAuthorizationDiagPelletResponse;
extern SXMModuleAuthorizationDiagPelletErrorResponse moduleAuthorizationDiagPelletErrorResponse;
extern SXMModuleCaDiagnosticModeErrorResponse moduleCaDiagnosticModeErrorResponse;
extern SXMModuleSportsFlashConfigureErrorResponse moduleSportsFlashConfigureErrorResponse;
extern SXMModuleSmartFavConfigureErrorResponse moduleSmartFavConfigureErrorResponse;
extern SXMModuleSetProductionDataErrorResponse moduleSetProductionDataErrorResponse;
extern SXMModuleSetServiceDataErrorResponse moduleSetServiceDataErrorResponse;
extern SXMModuleGetServiceDataResponse moduleGetServiceDataResponse;
/*============================================================================*/

extern void clear_valid_flag(ModuleDataValidFlags *pValidFlags, UINT32 bit);

/*==========================> STATIC PARAMETERS <=============================*/
/******************************/
/*  X65 RADIO DRIVER HANDLER  */
/******************************/
static unsigned int radio = 0U;

/******************************/
/*  SXI THREAD CONTROL        */
/******************************/
/* used to report the state of the SXI8 thread to the higher layer.  Is it running or stopped ? */
static SXMStatus status = { SXM_SERVICE_STOPPED, SXM_SUBS_UNKNOWN };

/* Semaphore to inform higher thread when SXI8 transaction has completed.
 * A transaction is completed when Host sends SXI8 Dispatch and SXM Module
 * replies back with SXI8 Response or timeout occurs */
static SXMSem_t semvar;

/* Used to enforce assembling and transmitting only one SXI8 dispatch/response pair at a time from a higher thread */
static SXMMutex_t mutex = SXM_PAL_MUTEX_INITIALIZER;

/** Since a higher thread can transmit SXI8 dispatch or response to module dispatch, this mutex enforces
 * one SXI8 transmission at one time. It is possible when waiting for a response to dispatch from module to
 * receive a dispatch message from module which need to respond to. This mutex addresses this specific case.
 */
static SXMMutex_t write_mutex = SXM_PAL_MUTEX_INITIALIZER;

/** SXI8 thread pid */
static SXMThread_t pid;

/** Thread attributes */
static const SXMThreadAttrs_t gThreadAttrs = { SXI8_THREAD_NAME, 0U, 0U};

/** SXI8 queue */
static MSG_QUEUE_STRUCT mq;

/** Queue associated mutex */
static SXMMutex_t qmutex = SXM_PAL_MUTEX_INITIALIZER;

/* protects shared data */
static SXMMutex_t data_mutex = SXM_PAL_MUTEX_INITIALIZER;

/******************************/
/*  SXI8 MESSAGE PARAMETERS    */
/******************************/
/* transaction ID of the current transmitted SXI8 message */
static UINT8 curTid = 0;

/* the expected transaction ID from SXM Module in the SXI8 response message */
static UINT8 expTid = 0;

/* manage possible race condition with getting a response to dispatch and transaction timer firing at the same exact time */
#define TIMER_TID_MAX  (4)
static int timerTidOffset = 0;
static byte timerTid[TIMER_TID_MAX];

/* the SXI8 response message opcode which the SXM Module is expected to transmit
back to the Host to acknowledge the previously transmitted SXI8 dispatch from the
host */
static UINT8 expected_sxi8[] = { SXI8_MSG_ID_INVALID, SXI8_MSG_ID_INVALID, SXI8_MSG_ID_INVALID, SXI8_MSG_ID_INVALID };

/* used for quick lookup of message type information by msg id information */
static UINT8 sxi8MsgLookup[SXI8_MSG_ID_MAX_COUNT];

/* Keeps current timeout for waiting on a dispatch response in milliseconds */
static uint dispatchResponseTimeout = 0;

/* status outcome of host to module dispatch */
static SXMResultCode hostToModDispatchTransactionStatus;

/* Timer for host to module dispatch response */
static uint dispatchResponseTimerHandle = INVALID_TIMER_HANDLE;

/* parameters used in assembling the SXI8 dispatch from the higher layer */
static int vector_size = 0;



/* If the SXM does not transmit a SXI8 response to the previously transmitted dispatch,
then SXI layer will retry transmitting the dispatch. This is a running count for dispatch/response transaction */
static uint sxi8_dispatch_retry_count = 0U;

/* determine the whether the SXM Module is powered up or powered down */
BOOL sxm_module_powered_up = FALSE;

/* during wait for module to power down ignore all incomming messages except power down response */
static BOOL moduleInProcessOfPoweringDown = FALSE;
static SXMMutex_t datamutex = SXM_PAL_MUTEX_INITIALIZER;
#define SET_MODULE_POWERING_DOWN(_s) {LOCK(datamutex); moduleInProcessOfPoweringDown = _s; UNLOCK(datamutex);}
BOOL IS_MODULE_POWERING_DOWN(void) { BOOL rc; LOCK(datamutex); rc = (moduleInProcessOfPoweringDown == TRUE); UNLOCK(datamutex); return rc; }

/***************************************/
/* SXI8 communications link monitoring */
/***************************************/
#define SXI8_COMM_LINK_MONITOR_INTERVAL         (1000)
#define SXI8_COMM_LINK_DEBOUNCE_INTERVAL        (6000)
#define SXI8_COMM_LINK_DEBOUNCE_COUNT           (SXI8_COMM_LINK_DEBOUNCE_INTERVAL/SXI8_COMM_LINK_MONITOR_INTERVAL)

/* link loss monitor state machine */
typedef enum {
    MONITOR = 0,
    DEBOUNCE
} SXM_LINK_LOSS_MONITOR_STATE;

SXM_LINK_LOSS_MONITOR_STATE linkLossMonitorState = MONITOR;

/* running count of messsages received from module (includes dispatch and responses) */
static UINT32 lastFromModRunningMsgCount = 0;
static UINT32 curFromModRunningMsgCount = 0;
static UINT32 curLinkLossMonitorCount = 0;
static UINT32 curToModDispatchResponseTimoutCount = 0;

/* timer used to monitor health of SXi8 link */
static uint sxi8CommHealthTimerHandle = INVALID_TIMER_HANDLE;
/* set true when higher level determined communcation link loss condition */
static BOOL commLinkLossDetected = FALSE;
/***************************************/

static THREAD_INIT_STATUS threadInitStatus = SXI_THREAD_INIT_UNKNOWN;
static THREAD_EXIT_STATUS threadExitStatus = SXI_THREAD_EXIT_UNKNOWN;

/* initialization done */
#define INIT_DONE(_a) {initDone = TRUE; initStatus = _a; \
                       sxm_timers_stop_timer(dispatchResponseTimerHandle);}
/* thread loop done */
#define THREAD_DONE(_a) {threadDone = TRUE; threadExitStatus = _a; \
                         sxm_timers_stop_timer(dispatchResponseTimerHandle); \
                         sxm_timers_stop_timer(sxi8CommHealthTimerHandle);}

/******************************/
/*  SXI8 MESSAGE BUFFERS      */
/******************************/

/* The buffer used to assembly SXI8 dispatches. The SXI8 dispatch assembling and transmission to the SXM Module
are requested by a higher level thread. This buffer is used for dispatch which needs response. It is held do that
dispatch message can be resend if no response comes back from the module */
static int dispatch_resp_needed_msg_size = 0;
static byte dispatch_resp_needed_buff[SXI8_DISPATCH_BUFFER_SIZE];

/* the buffer used to assembly SXM dispatch which requires no response from the SXM Module. Ex: Printf Dispatch */
static byte dispatch_no_resp_needed_buff[SXI8_DISPATCH_BUFFER_SIZE];

/* The buffer used by the SXI8 thread to basically transmit SXI8 dispatch response messages to the SXM Module */
static byte mod_dispatch_resp_buff[SXI8_RESPONSE_BUFFER_SIZE];

/* The buffer temporarily used by Alert Message Dispatch */
static byte alertMsgDataBuf[SXI8_ALERT_PACKET_NUM_OF_BYTES_MAX];

/* Defines number of retries for the dispatch if response not received back */
#define SXI8_DISPATCH_RETRY_COUNT (3U)

/* Defines number of retries for module config which should be done */
#define SXI8_TIME_TO_KEEP_TRYING_MOD_CFG_SEC                (10)
#define SXI8_DISPATCH_RETRY_COUNT_FOR_MOD_CFG               ((SXI8_TIME_TO_KEEP_TRYING_MOD_CFG_SEC * 1000) / SXI8_MODULE_CFG_DISPATCH_TIMEOUT)
#define SXI8_MOD_CONFIG_ATTEMPTS_COUNT_MAX                  (3)

/******************************/
/*  CALLBACK FUNCTION         */
/******************************/
/* a function pointer passed into the SXI8 thread by a higher level
thread. The SXI8 thread uses the function pointer to report back
status or error conditions to the higher thread */
static void(*sxi8_callback)(int, int);

/* defines DSI callback */
typedef void(*SXMSxiDsiCallback)(int type, int dsi, void *arg);
/* defines DSI callback structure */

typedef struct {
    SXMSxiDsiCallback cb; //!< Callback
    void *arg; //!< Callback argument
} SXMSxiDsiCallbackStruct;

/* protection for the list of callbacks */
static SXMMutex_t dsi_callback_mutex = SXM_PAL_MUTEX_INITIALIZER;

/* Keeps the max DSI which has been registered prior the SXi start */
static int dsi_callback_max = 0;

/* callback function to process the SXI Data Service Status Dispatch
message from the SXM module for a given DSI */
static SXMSxiDsiCallbackStruct dsi_callback[SXI8_DSI_CALLBACK_CNT];

/******************************/
/*  SXI THREAD DEBUG LEVEL    */
/******************************/
/** SXI thread debugging level */
uint sxm_sxi8_debug_level = 0U;

extern ModuleDataValidFlags modResponseFlags;
extern ModuleDataValidFlags modDispatchFlags;

static BOOL sxi8_is_generic_response_needed(UINT8 msgId);

/* For from module tunnel dispatch handling (special message) from module to the host. */
/* This will be set as part of tunnel message processing once processing is done */
static UINT8 tunnelResponseStatus = 0;

/* helper macro used to add supported types to buffer */

#define ADD_TO_BUFF_8(_pBuff, _pByteCount, _data) { \
    _pBuff[(*_pByteCount)++] = _data; \
}

#define ADD_TO_BUFF_16(_pBuff, _pByteCount, _data) { \
            _pBuff[(*_pByteCount)++] = (byte)((_data >> 8U) & 0xFF); \
            _pBuff[(*_pByteCount)++] = (byte)((_data) & 0xFF); \
}

#define ADD_TO_BUFF_32(_pBuff, _pByteCount, _data) { \
            _pBuff[(*_pByteCount)++] = (byte)((_data >> 24U) & 0xFF); \
            _pBuff[(*_pByteCount)++] = (byte)((_data >> 16U) & 0xFF); \
            _pBuff[(*_pByteCount)++] = (byte)((_data >> 8U) & 0xFF); \
            _pBuff[(*_pByteCount)++] = (byte)(_data & 0xFF); \
}

#define ADD_ARRAY_TO_BUFF_8(_pBuff, _pByteCount, _data) { \
    size_t i; \
    for (i = 0; i < sizeof(_data)/sizeof(_data[0]); i++) { \
        ADD_TO_BUFF_8(_pBuff, _pByteCount, _data[i]); \
    } \
}

#define ADD_ARRAY_TO_BUFF_16(_pBuff, _pByteCount, _data) { \
    size_t i; \
    for (i = 0; i < sizeof(_data)/sizeof(_data[0]); i++) { \
        ADD_TO_BUFF_16(_pBuff, _pByteCount, _data[i]); \
    } \
}

#define ADD_ARRAY_TO_BUFF_32(_pBuff, _pByteCount, _data) { \
    size_t i; \
    for (i = 0; i < sizeof(_data)/sizeof(_data[0]); i++) { \
        ADD_TO_BUFF_32(_pBuff, _pByteCount, _data[i]); \
    } \
}

UINT8 validStatusForCmdOneShot[] = {
    TIME_DISPATCH,
    SYSTEM_STATUS_DISPATCH,
    SUBSCRIPTION_STATUS_DISPATCH,
    AUTHORIZATION_STATUS_DISPATCH,
    CHANNEL_STATUS_DISPATCH,
    EVENT_REPORT_DISPATCH,
    ANTENNA_AIMING_DISPATCH,
    SIGNAL_STATUS_SUMMARY_DISPATCH,
    MESSAGING_STATUS_DISPATCH,
    QUEUE_STATUS_DISPATCH,
    AUDIO_DECODER_STATUS_DISPATCH,
    AUDIO_DECODER_DETAILED_STATUS_DISPATCH,
    SPI_STATUS_DISPATCH,
    AUTHORIZATION_DETAILED_STATUS_DISPATCH,
    APPLICATION_PAYLOAD_ELEMENT_DISPATCH,
    CHANNEL_INFO_DISPATCH,
    BIC_STATUS_DISPATCH,
    CAP_STATUS_DISPATCH,
    DMA_STATUS_DISPATCH,
    CA_DEBUG_DISPATCH,
    AVS_STATUS_DISPATCH,
    ADI_NXP_BRDCM_TUNEST_STATUS_DISPATCH,
    CN_STATUS_DISPATCH,
    HIGH_BAND_MFC_DISPATCH,
    HIGH_BAND_SIGNAL_QUALITY_DISPATCH,
    HIGH_BAND_SIGNAL_ATE_DISPATCH,
    SERVICE_LAYER_STATUS_DISPATCH,
    HIGH_BAND_FFT_DISPATCH,
    HIGH_BAND_OVERLAY_PIPE_STATUS_DISPATCH,
    LOW_BAND_MFC_DISPATCH,
    LOW_BAND_SIGNAL_QUALITY_DISPATCH,
    LOW_BAND_SIGNAL_ATE_DISPATCH,
    LOW_BAND_OVERLAY_PIPE_STATUS_DISPATCH,
};

UINT8 validStatusForCmdDisableEnable[] = {
    ANTENNA_AIMING_DISPATCH,
    SIGNAL_STATUS_SUMMARY_DISPATCH,
    MESSAGING_STATUS_DISPATCH,
    QUEUE_STATUS_DISPATCH,
    AUDIO_DECODER_STATUS_DISPATCH,
    AUDIO_DECODER_DETAILED_STATUS_DISPATCH,
    SPI_STATUS_DISPATCH,
    AUTHORIZATION_DETAILED_STATUS_DISPATCH,
    APPLICATION_PAYLOAD_ELEMENT_DISPATCH,
    CHANNEL_INFO_DISPATCH,
    BIC_STATUS_DISPATCH,
    CAP_STATUS_DISPATCH,
    DMA_STATUS_DISPATCH,
    CA_DEBUG_DISPATCH,
    AVS_STATUS_DISPATCH,
    ADI_NXP_BRDCM_TUNEST_STATUS_DISPATCH,
    CN_STATUS_DISPATCH,
    HIGH_BAND_MFC_DISPATCH,
    HIGH_BAND_SIGNAL_QUALITY_DISPATCH,
    HIGH_BAND_SIGNAL_ATE_DISPATCH,
    SERVICE_LAYER_STATUS_DISPATCH,
    HIGH_BAND_FFT_DISPATCH,
    HIGH_BAND_OVERLAY_PIPE_STATUS_DISPATCH,
    LOW_BAND_MFC_DISPATCH,
    LOW_BAND_SIGNAL_QUALITY_DISPATCH,
    LOW_BAND_SIGNAL_ATE_DISPATCH,
    LOW_BAND_OVERLAY_PIPE_STATUS_DISPATCH,
    TUNEMIX_TRACK_EVALUATION_DISPATCH,
};

UINT8 validStatusForCmdReset[] = {
    MESSAGING_STATUS_DISPATCH,
    QUEUE_STATUS_DISPATCH,
    AUDIO_DECODER_STATUS_DISPATCH,
    AUDIO_DECODER_DETAILED_STATUS_DISPATCH,
    SPI_STATUS_DISPATCH,
    AUTHORIZATION_DETAILED_STATUS_DISPATCH,
    APPLICATION_PAYLOAD_ELEMENT_DISPATCH,
    CHANNEL_INFO_DISPATCH,
    BIC_STATUS_DISPATCH,
    CAP_STATUS_DISPATCH,
    DMA_STATUS_DISPATCH,
    CA_DEBUG_DISPATCH,
    AVS_STATUS_DISPATCH,
    ADI_NXP_BRDCM_TUNEST_STATUS_DISPATCH,
    CN_STATUS_DISPATCH,
    HIGH_BAND_MFC_DISPATCH,
    HIGH_BAND_SIGNAL_QUALITY_DISPATCH,
    HIGH_BAND_SIGNAL_ATE_DISPATCH,
    SERVICE_LAYER_STATUS_DISPATCH,
    HIGH_BAND_FFT_DISPATCH,
    HIGH_BAND_OVERLAY_PIPE_STATUS_DISPATCH,
    LOW_BAND_MFC_DISPATCH,
    LOW_BAND_SIGNAL_QUALITY_DISPATCH,
    LOW_BAND_SIGNAL_ATE_DISPATCH,
    LOW_BAND_OVERLAY_PIPE_STATUS_DISPATCH,
};

/***********************************************************************************/
/****   MACROS with mutex protection when setting/getting service status data   ****/
/***********************************************************************************/
#define GET_STATUS(_s) { LOCK(data_mutex); _s = status; UNLOCK(data_mutex); }
#define SET_STATUS(_s, _b) { LOCK(data_mutex); status.service = _s; status.substate = _b; UNLOCK(data_mutex); }
#define SET_STATUS_1(_s) { LOCK(data_mutex); status = _s; UNLOCK(data_mutex); }
#define GET_SERVICE(_s) { LOCK(data_mutex); _s = status.service; UNLOCK(data_mutex); }
#define SET_SERVICE(_s) { LOCK(data_mutex); status.service = _s; UNLOCK(data_mutex); }
#define GET_SUBSTATE(_s) { LOCK(data_mutex); _s = status.substate; UNLOCK(data_mutex); }
#define SET_SUBSTATE(_s) { LOCK(data_mutex); status.substate = _s; UNLOCK(data_mutex); }

extern void set_last_tune_sid(UINT16 sid);

/***********************************************************************************/
/**** Functions with mutex protection when setting/getting service status data *****/
/***********************************************************************************/
static int sxm_sxi8_get_service(void) { int service; GET_SERVICE(service); return service; }
static void sxm_sxi8_get_status(SXMStatus *pStatus) { GET_STATUS(*pStatus);}
/*******************************************************************************/

static void sxm_sxi8_advance_from_mod_running_count(void) {
    LOCK(data_mutex);
    curFromModRunningMsgCount++;
    UNLOCK(data_mutex);
}

static UINT32 sxm_sxi8_get_from_mod_running_count(void) {
    UINT32 retCurFromModRunningMsgCount;
    LOCK(data_mutex);
    retCurFromModRunningMsgCount = curFromModRunningMsgCount;
    UNLOCK(data_mutex);
    return retCurFromModRunningMsgCount;
}

/***************************************************************************//**
* This function provided unique holder for transaction id for dispatch message
* from ring buffer to insure unique id holder for transaction. This is used to
* address possible race conditions.
*
* \return pointer to transaction id holder.
*******************************************************************************/
static UINT8 *sxi8_get_new_tid_holder(void) {
    if (++timerTidOffset >= TIMER_TID_MAX) {
        timerTidOffset = 0;
    }
    return &timerTid[timerTidOffset];
}

/***************************************************************************//**
* This function initializes fast lookup table for message id information.
*
* \return none
*******************************************************************************/
static void sxi8_msg_id_info_lookup_init(void) {
    UINT8 i;

    memset(sxi8MsgLookup, SXI8_MSG_ID_INVALID, sizeof(sxi8MsgLookup) / sizeof(sxi8MsgLookup[0]));

    for (i = 0; i < sizeof(sxi8MsgInfo) / sizeof(sxi8MsgInfo[0]); i++) {
        sxi8MsgLookup[sxi8MsgInfo[i].msgId] = i;
    }
}

/***************************************************************************//**
* This function provided message type from provided message id.
*
* \param[in] msgId for which message type is enquired.
*
* \return message type for specified message id.
*******************************************************************************/
static SXI8_MSG_TYPE sxi8_get_msg_type(UINT8 msgId) {
    SXI8_MSG_TYPE msgType;

    if (sxi8MsgLookup[msgId] == SXI8_MSG_ID_OFFSET_INVALID) {
        msgType = UNSUPPORTED_MSG_TYPE;
    } else {
        msgType = sxi8MsgInfo[sxi8MsgLookup[msgId]].msgType;
    }
    return msgType;
}

/***************************************************************************//**
* This function returns TRUE if message id is a module response and FALSe otherwise.
*
* \param[in] msgId for which message type is enquired.
*
* \return TRUE - message id is module response, FALSE otherwise.
*******************************************************************************/
static BOOL sxi8_is_msg_id_from_mod_response(UINT8 msgId) {
    BOOL rc = FALSE;
    SXI8_MSG_TYPE msgType;

    msgType = sxi8_get_msg_type(msgId);
    if ((msgType == MODULE_TO_HOST_RESPONSE) ||
        (msgType == HOST_TO_MOD_OR_MOD_TO_HOST_RESPONSE)) {
        rc = TRUE;
    }
    return rc;
}

/***************************************************************************//**
* This function returns TRUE if module response message id completes the transaction.
*
* \param[in] fromModMsgId module message id for which transaction completion is checked.
*
* \return TRUE - transaction complete, FALSE otherwise.
*******************************************************************************/
static BOOL does_response_complete_transaction(UINT8 fromModMsgId) {
    BOOL rc = FALSE;
    UINT8 i;

    for (i = 0; i < sizeof(modRespMsgIdForCompleteTrasaction) / sizeof(modRespMsgIdForCompleteTrasaction[0]); i++) {
        if (modRespMsgIdForCompleteTrasaction[i] == fromModMsgId) {
            rc = TRUE;
            break;
        }
    }
    
    return rc;
}

/***************************************************************************//**
* This function builds the SXI8 dispatch/response and transmit it to the SXM Module via
* the HAL.
*
* The format string is the sequence of the following symbols:
* |  Symbol    | Descriptions                                |
* |:----------:|---------------------------------------------|
* |    \0      | end of the format                           |
* |     b      | byte data type (8 bits)                     |
* |     h      | short integer data type (16 bits)           |
* |     i      | integer data type (32 bits)                 |
* |     s      | nil-terminated string                       |
* |     0      | reserved (set to field to 0) (8 bits)       |
* |     :      | array with size equal to the value before it|
* |     B      | byte array data type (8 bits)               |
* |     S      | short integer array data type (16 bits)     |
* |     I      | integer array data type (32 bits)           |
* |     z      | array length for the next format specifier  |
*
* \param[in] b buffer where to build the SXI message.
* \param[in] tid message transaction id
* \param[in] id message id
* \param[in] fmt format of the SXI8 message. Format could be bytes, short integer,...,etc.
* \param[in] ap a variable list of the SXI8 parameters
*
* \return the size of the built SXI8 message.
*******************************************************************************/
static int sxi8_build_message(byte *b, byte tid, byte id, const char *fmt, va_list ap) {
    int j = 0, k;

    /* set up common message fields */
    b[j++] = tid;
    b[j++] = id;

    /* using the format, build the SXI8 message. */
    for (; *fmt != '\0'; ++fmt) {

        switch (*fmt) {
            /************************/
            /* FORMAT: 0            */
            /************************/
            /* FORMAT: 0 - Is the format to add zero (aka reserved field)
            to the SXI message build buffer ? */
            case '0':
            {
                b[j++] = 0;
                break;
            }

            /************************/
            /* FORMAT: BYTE         */
            /************************/
            /* FORMAT: BYTE - Is the format  to add a byte (8 bits)
            to the SXI message build buffer ? */
            case 'b':
            {
                /* get the byte and add it to the build buffer */
                const byte bv = (byte)va_arg((ap), int);
                b[j++] = bv;

                /* Is the byte the size of the next format ? */
                /* For example,  the next format could be an array of characters */
                if (fmt[1] == ':') {
                    /* next format is collection or array data type and the current byte is the size */
                    vector_size = bv;
                    ++fmt;
                }
                break;
            }

            /*************************/
            /* FORMAT: SHORT INTEGER */
            /*************************/
            /* FORMAT: SHORT INTEGER - Is the format to add a short integer (16 bits)
            to the  SXI message build buffer ? */
            case 'h':
            {
                /* get the short integer and add it to the build buffer */
                const int hv = va_arg((ap), int);
                b[j++] = (byte)((hv >> 8U) & 0xFF);
                b[j++] = (byte)(hv & 0xFF);

                /* Is the integer the size of the next format ? */
                if (fmt[1] == ':') {
                    /* next format is collection or array data type and
                     * the current short integer is the size */
                    vector_size = hv;
                    ++fmt;
                }
                break;
            }

            /************************/
            /* FORMAT: INTEGER      */
            /************************/
            /* FORMAT: INTEGER - Is the format to add an integer (32 bits)
            to the  SXI message build buffer ? */
            case 'i':
            {
                const int iv = va_arg((ap), int);
                b[j++] = (byte)((iv >> 24U) & 0xFF);
                b[j++] = (byte)((iv >> 16U) & 0xFF);
                b[j++] = (byte)((iv >> 8U) & 0xFF);
                b[j++] = (byte)(iv & 0xFF);
                if (fmt[1] == ':') {
                    vector_size = iv;
                    ++fmt;
                }
                break;
            }

            /************************/
            /* FORMAT: STRING       */
            /************************/
            /* FORMAT: STRING - Is the format to add a string
            to the SXI message build buffer ? */
            case 's':
            {
                /* get a pointer to the string and copy it to build buffer */
                const char *s = va_arg((ap), char *);
                const size_t len = strlen(s) + 1;
                memcpy(b + j, s, len);
                j += (int)len;
                break;
            }

            /************************/
            /* FORMAT: BYTE ARRAY   */
            /************************/
            /* FORMAT: BYTE ARRAY - Is the format to add  a byte array (8 bits data type)
            to the SXI message build buffer ? */
            case 'B':
            {
                /* get a pointer to the start of the byte array and copy it to build buffer */
                const byte *bv = va_arg((ap), byte *);
                memcpy(b + j, bv, (size_t)vector_size);
                j += vector_size;
                break;
            }

            /*************************/
            /* FORMAT: INTEGER ARRAY */
            /*************************/
            /* FORMAT: INTEGER ARRAY - Is the format to add an integer array (32 bits data type)
            to the SXI message build buffer ? */
            case 'I':
            {
                /* get a pointer to the start of the integer array and copy it to build buffer */
                uint *bv = va_arg((ap), uint *);

                for (k = 0; k < vector_size; k++) {
                    b[j++] = (byte)((bv[k] >> 24) & 0xFF);
                    b[j++] = (byte)((bv[k] >> 16) & 0xFF);
                    b[j++] = (byte)((bv[k] >> 8) & 0xFF);
                    b[j++] = (byte)(bv[k] & 0xFF);
                }
                break;
            }

            /*************************/
            /* FORMAT: SHORT INTEGER */
            /* ARRAY                 */
            /*************************/
            /* FORMAT SHORT INTEGER ARRAY - Is the format to add a short integer array (16 bits data type)
            to the SXI message build buffer ? */
            case 'S':
            {
                /* get a pointer to the start of the short integer array and copy it to build buffer */
                ushort *bv = va_arg((ap), ushort*);

                for (k = 0; k < vector_size; k++) {
                    b[j++] = (byte)(bv[k] >> 8U);
                    b[j++] = (byte)(bv[k] & 0xFF);
                }
                break;
            }

            /*************************/
            /* FORMAT: ARRAY LENGTH  */
            /*************************/
            /* FORMAT ARRAY LENGTH - Is the format to set up array length for
            the SXI message array ? */
            case 'z':
            {
                vector_size = va_arg((ap), int);
                break;
            }
        }
    }
    /* return the size of the SXI message */
    return j;
}

/***************************************************************************//**
* This function transmit the SXI8 message in the buffer
*
* \param[in] b buffer where the SXI8 message to transmit is stored
* \param[in] pl size of the SXI8 message to transmit.
*
* \retval SXM_E_OK for successful communication with the Module
* \retval SXM_E_PIPE for failure in communication with the Module
*******************************************************************************/
static SXMResultCode sxi8_send_message(const byte *b, int pl) {
    SXMResultCode rc;

    /* No other application is allowed to write to the buffer which SXI8 layer is transmitting the SXI8 message from buffer */
    LOCK(write_mutex);

    DEBUG_PKT("Send %02x, tid %d", (int)b[1], (int)b[0]);
    DUMPB_PKT(b, (uint)pl);

    if (sxm_link8_write((UINT8 *)b, (UINT16)pl) == SXM_E_OK) {
        rc = SXM_E_OK;
    } else {
        rc = SXM_E_PIPE;
    }

    /* DONE with transmission of the SXI8 message in the buffer */
    UNLOCK(write_mutex);

    return rc;
}

/***************************************************************************//**
* This function builds the SXI8 response and transmit it to the SXM Module via
* the HAL.
*
* \param[in] tid transaction id.
* \param[in] id message id.
* \param[in] fmt format of the SXI8 message.
* \param[in] ... variable list of the SXI8 message parameters.
*
* \retval SXM_E_OK for successful communication with the Module
* \retval SXM_E_PIPE for failure in communication with the Module
*******************************************************************************/
static SXMResultCode sxi8_send_dispatch_response(byte tid, byte id, const char *fmt, ...) {
    va_list ap;
    int pl;

    va_start(ap, fmt);
    pl = sxi8_build_message(mod_dispatch_resp_buff, tid, id, fmt, ap);
    va_end(ap);

    return sxi8_send_message(mod_dispatch_resp_buff, pl);
}

/***************************************************************************//**
* This function builds the SXI8 dispatch and transmit it to the SXM Module via
* the HAL.
*
* \param[in] tid transaction id.
* \param[in] id message id.
* \param[in] fmt format of the SXI8 message.
* \param[in] ... variable list of the SXI8 message parameters.
*
* \retval SXM_E_OK for successful communication with the Module
* \retval SXM_E_PIPE for failure in communication with the Module
*******************************************************************************/
static SXMResultCode sxi8_send_dispatch(byte tid, byte id, const char *fmt, ...) {
    va_list ap;
    int pl;

    va_start(ap, fmt);
    pl = sxi8_build_message(dispatch_resp_needed_buff, tid, id, fmt, ap);
    va_end(ap);

    return sxi8_send_message(dispatch_resp_needed_buff, pl);
}

/***************************************************************************//**
* This function initializes the variable list and builds the SXI8 dispatch
* with the passed in format. The SXI8 dispatch is build in the locked_dispatch
* buffer.
*
* \param[in] fmt format of the SXI8 dispatch.
* \param[in] ... variable list of the SXI8 dispatch parameters.
*
* \return size of the SXI dispatch.
*******************************************************************************/
static int sxi8_prepare_dispatch(byte tid, byte id, const char *fmt, ...) {
    va_list ap;
    int pl;

    /* initialize the variable list */
    va_start(ap, fmt);

    /* build the SXI8 dispatch and get the size of the SXI8 dispatch */
    pl = sxi8_build_message(dispatch_resp_needed_buff, tid, id, fmt, ap);

    /* done with the variable list */
    va_end(ap);

    return pl;
}

/***************************************************************************//**
* This function initializes the variable list and builds the SXI8 dispatch
* with the passed in format. The SXI8 dispatch is build in the locked_dispatch
* buffer.
*
* \param[in] fmt format of the SXI8 dispatch.
* \param[in] ... variable list of the SXI8 dispatch parameters.
*
* \return size of the SXI dispatch.
*******************************************************************************/
static int sxi8_prepare_dispatch_no_resp(byte tid, byte id, const char *fmt, ...) {
    va_list ap;
    int pl;

    /* initialize the variable list */
    va_start(ap, fmt);

    /* build the SXI8 dispatch and get the size of the SXI8 dispatch */
    pl = sxi8_build_message(dispatch_no_resp_needed_buff, tid, id, fmt, ap);

    /* done with the variable list */
    va_end(ap);

    return pl;
}
/***************************************************************************//**
* Initialization for the transmission of the SXI8 dispatch by loading the
* expected SXI8 response from SXM Module to the SXI8 dispatch transmission.
* In the SXI8 protocol, every dispatch from host receives a response
* from the SXM Module
*
* \param[in] sxi8_response_msg_id_1 expected SXI8 response from SXM Module to
*                                   soon to tx SXI8 dispatch.
* \param[in] sxi8_response_msg_id_2 expected SXI8 response from SXM Module to
*                                   soon to tx SXI8 dispatch.
* \param[in] sxi8_response_msg_id_3 expected SXI8 response from SXM Module to
*                                   soon to tx SXI8 dispatch.
* \param[in] sxi8_response_msg_id_4 expected SXI8 response from SXM Module to
*                                   soon to tx SXI8 dispatch.
* \param[in] sxi_response_timeout response timeout in milliseconds
*******************************************************************************/
static void sxi8_external_init(UINT8 sxi8_response_msg_id_1, UINT8 sxi8_response_msg_id_2, UINT8 sxi8_response_msg_id_3, UINT8 sxi8_response_msg_id_4, uint sxi8_response_timeout) {

    /* Lock mutex to complete SXI8 message sequence of SXI8 dispatch (from host)/SXI8 response (from SXM Module) */
    LOCK(mutex);

    /* save the expected SXI8 response from SXM Module to soon to be transmitted SXI8 dispatch */
    LOCK(data_mutex);
    expected_sxi8[0] = sxi8_response_msg_id_1;         
    expected_sxi8[1] = sxi8_response_msg_id_2;
    expected_sxi8[2] = sxi8_response_msg_id_3;
    expected_sxi8[3] = sxi8_response_msg_id_4;
    UNLOCK(data_mutex);

    /* initialize transaction status to ok*/
    hostToModDispatchTransactionStatus = SXM_E_OK;

    /* Initialize the response timeouts */
    dispatchResponseTimeout = sxi8_response_timeout;

    /* initialize the SXI8 dispatch retransmission counter. If the SDAR Module
    does not response to a SXI8 dispatch, then SXI8 layer will retry the
    transmission */
    sxi8_dispatch_retry_count = 0U;
}

/***************************************************************************//**
* Transmit the SXI8 dispatch in the locked_dispatch buffer and wait for
* a SXI8 response from the SXM Module that indicates successful reception of the
* SXI8 dispatch.
*
* \param[in] pl  length of the SXI8 dispatch to transmit
*
* \retval SXM_E_OK for successful transmission of the SXI8 message.
* \retval SXM_E_TIMEOUT for failure in receiving a reply from SXM Module
* \retval SXM_E_PIPE for failure in communication with the module.
*******************************************************************************/
static SXMResultCode sxi8_external_execNeedResp(int pl) {
    SXMResultCode rc;

    /* Is the SXI8 layer communication with the X65 Radio Driver open ? */
    if (radio == 0 || commLinkLossDetected) {
        /* NO - communication with the X65 Radio Driver NOT open */
        return SXM_E_PIPE;
    }

    /* get the transaction identifier of the current SXI8 dispatch to transmit */
    expTid = dispatch_resp_needed_buff[SXI8_TRANSACTION_ID_OFFSET];

    /* Just in case retransmission of the SXI8 dispatch is needed, lets save the size
    of the SXI8 dispatch */
    dispatch_resp_needed_msg_size = pl;

    /* lets send or transmit the SXI dispatch stored in the locked_dispatch buffer */
    /* Was the transmission SUCCESSFUL ? */
    rc = sxi8_send_message(dispatch_resp_needed_buff, dispatch_resp_needed_msg_size);
    if (rc == SXM_E_OK) {

        /* set up expected transaction id for current dispatch */
        byte *tid = sxi8_get_new_tid_holder();
        *tid = expTid;

        /* set up interval for new transaction */
        sxm_timers_set_new_interval(dispatchResponseTimerHandle, dispatchResponseTimeout, tid);

        /* start dispatch transaction timer */
        sxm_timers_start_timer(dispatchResponseTimerHandle);

        /*  wait for transaction to complete */
        sxm_sem_timedwait(&semvar, ((uint)-1));

        /* Was the SXI8 response received or a timeout occurred while waiting for the
        SXI8 response from SXM Module ? */
        rc = hostToModDispatchTransactionStatus;
    }

    return rc;
}

/***************************************************************************//**
* Transmit the SXI8 dispatch in the locked_dispatch buffer and dont wait for
* a SXI8 response from the SXM Module that indicates successful reception of the
* SXI8 dispatch.
*
* \param[in] pl  length of the SXI8 dispatch to transmit
*
* \retval SXM_E_OK for successful transmission of the SXI8 message.
* \retval SXM_E_PIPE for failure in communication with the module.
*******************************************************************************/
static SXMResultCode sxi8_external_execDontNeedResp(int pl) {
    SXMResultCode rc;

    /* Is the SXI8 layer communication with the X65 Radio Driver open ? */
    if (radio == 0 || commLinkLossDetected) {
        /* NO - communication with the X65 Radio Driver NOT open */
        return SXM_E_PIPE;
    }

    /* lets send or transmit the SXI dispatch stored in the locked_dispatch buffer */
    /* Was the transmission SUCCESSFUL ? */
    rc = sxi8_send_message(dispatch_no_resp_needed_buff, pl);

    return rc;
}

/***************************************************************************//**
* Transmit the SXI8 dispatch in the locked_dispatch buffer and do not wait for
* a SXI8 response from the SXM Module.
*
* \param[in] pl  length of the SXI8 dispatch to transmit
*
* \retval SXM_E_OK for successful transmission of the SXI8 message.
* \retval SXM_E_PIPE for failure in communication with the module.
*******************************************************************************/
static SXMResultCode sxi8_external_exec_no_resp(int pl) {

    /* transmit the SXI8 dispatch and wait for a SXI8 response from the SXM Module */
    SXMResultCode rc;
    rc = sxi8_external_execDontNeedResp(pl);

    /* let other thread use the SXI interface */
    UNLOCK(mutex);

    return rc;
}

static SXMResultCode sxi8_external_exec(int pl) {

    /* transmit the SXI8 dispatch and wait for a SXI8 response from the SXM Module */
    SXMResultCode rc;
    rc = sxi8_external_execNeedResp(pl);

    /* let other thread use the SXI interface */
    UNLOCK(mutex);

    return rc;
}

/****************************************************************************************************************/
/************************************ SXM SXI8 FROM MODULE RESPONSE MSG HANDLERS ********************************/
/****************************************************************************************************************/
static void sxm_sxi8_module_cfg_response(byte *b, int pl) {                             // SXI8_MODULE_CFG_RESPONSE
    sxm_sxi8_update_mod_cfg_response(b, pl);
}

static void sxm_sxi8_module_generic_response(byte *b, int pl) {                         // SXI8_GENERIC_RESPONSE
    sxm_sxi8_update_module_generic_response(b, pl);
}

static void sxm_sxi8_power_down_response(byte *b, int pl) {                             // SXI8_POWER_DOWN_RESPONSE
    sxm_sxi8_update_power_down_response(b, pl);
}

static void sxm_sxi8_package_response(byte *b, int pl) {                                // SXI8_PACKAGE_RESPONSE
    sxm_sxi8_update_package_response(b, pl);
}

static void sxm_sxi8_package_error_response(byte *b, int pl) {                          // SXI8_PACKAGE_ERROR_RESPONSE              
    sxm_sxi8_update_package_error_response(b, pl);
}

static void sxm_sxi8_ip_device_auth_response(byte *b, int pl) {                         // SXI8_IP_DEVICE_AUTH_RESPONSE
    sxm_sxi8_update_ip_device_auth_response(b, pl);
    /* Notified the audio layer of a ip auth response message  */
    (*sxi8_callback)(SXM_SXI8_CALLBACK_IPDEVAUTH, 0);
}

static void sxm_sxi8_ip_device_auth_error_response(byte *b, int pl) {                   // SXI8_IP_DEVICE_AUTH_ERROR_RESPONSE
    sxm_sxi8_update_ip_device_auth_error_response(b, pl);
}

static void sxm_sxi8_auth_pellet_response(byte *b, int pl) {                            // SXI8_AUTH_PELLET_RESPONSE
    sxm_sxi8_update_auth_pellet_response(b, pl);
    /* Notified the audio layer of a ip auth response message  */
    (*sxi8_callback)(SXM_SXI8_CALLBACK_AUTH_STATE, 0);
}

static void sxm_sxi8_auth_pellet_error_response(byte *b, int pl) {                      // SXI8_AUTH_PELLET_ERROR_RESPONSE
    sxm_sxi8_update_auth_pellet_error_response(b, pl);
}

static void sxm_sxi8_ca_container_error_response(byte *b, int pl) {                     // SXI8_CA_CONTAINER_ERROR_RESPONSE
    sxm_sxi8_update_ca_container_error_response(b, pl);
}

static void sxm_sxi8_status_monitor_error_response(byte *b, int pl) {                   // SXI8_STATUS_MONITOR_ERROR_RESPONSE
    sxm_sxi8_update_status_monitor_error_response(b, pl);
}

static void sxm_sxi8_audio_select_error_response(byte *b, int pl) {                     // SXI8_AUDIO_SELECT_ERROR_RESPONSE 
    sxm_sxi8_update_audio_select_error_response(b, pl);

    /* notify HLA error may refer to some HLA service */
    sxm_hla_audio_send_hla_message(HLA_AUDIO_SELECT_ERROR_RESPONSE,
        (const SXMModuleAudioSelectErrorResponse *)&moduleAudioSelectErrorResponse,
                                   sizeof(SXMModuleAudioSelectErrorResponse));
}

static void sxm_sxi8_playback_control_error_response(byte *b, int pl) {                 // SXI8_PLAYBACK_CONTROL_ERROR_RESPONSE      
    sxm_sxi8_update_playback_control_error_response(b, pl);
}

static void sxm_sxi8_alert_packet_error_response(byte *b, int pl) {                     // SXI8_ALERT_PACKET_ERROR_RESPONSE
    sxm_sxi8_update_alert_packet_error_response(b, pl);
}

static void sxm_sxi8_audio_volume_error_response(byte *b, int pl) {                     // SXI8_AUDIO_VOLUME_ERROR_RESPONSE  
    sxm_sxi8_update_audio_volume_error_response(b, pl);
}

static void sxm_sxi8_audio_mute_error_response(byte *b, int pl) {                       // SXI8_AUDIO_MUTE_ERROR_RESPONSE           
    sxm_sxi8_update_audio_mute_error_response(b, pl);
}

static void sxm_sxi8_audio_tone_error_response(byte *b, int pl) {                       // SXI8_AUDIO_TONE_ERROR_RESPONSE           
    sxm_sxi8_update_audio_tone_error_response(b, pl);
}

static void sxm_sxi8_audio_equalizer_error_response(byte *b, int pl) {                  // SXI8_AUDIO_EQUALIZER_ERROR_RESPONSE  
    sxm_sxi8_update_audio_equalizer_error_response(b, pl);
}

static void sxm_sxi8_fwu_start_response(byte *b, int pl) {                              // SXI8_FWU_START_RESPONSE
    sxm_sxi8_update_fwu_start_response(b, pl);
}

static void sxm_sxi8_fwu_start_error_response(byte *b, int pl) {                        // SXI8_FWU_START_ERROR_RESPONSE
    sxm_sxi8_update_fwu_start_error_response(b, pl);
}

static void sxm_sxi8_fwu_packet_response(byte *b, int pl) {                             // SXI8_FWU_PACKET_RESPONSE
    sxm_sxi8_update_fwu_packet_response(b, pl);
}

static void sxm_sxi8_fwu_packet_error_response(byte *b, int pl) {                       // SXI8_FWU_PACKET_ERROR_RESPONSE 
    sxm_sxi8_update_fwu_packet_error_response(b, pl);
}

static void sxm_sxi8_data_service_monitor_error_response(byte *b, int pl) {             // SXI8_DATA_SERVICE_MONITOR_ERROR_RESPONSE 
    sxm_sxi8_update_data_service_monitor_error_response(b, pl);
}

static void sxm_sxi8_auth_diag_pellet_response(byte *b, int pl) {                       // SXI8_AUTH_DIAG_PELLET_RESPONSE
    sxm_sxi8_update_auth_diag_pellet_response(b, pl);
}

static void sxm_sxi8_auth_diag_pellet_error_response(byte *b, int pl) {                 // SXI8_AUTH_DIAG_PELLET_ERROR_RESPONSE     
    sxm_sxi8_update_auth_diag_pellet_error_response(b, pl);
}

static void sxm_sxi8_diagnostic_mode_error_response(byte *b, int pl) {                  // SXI8_CA_DIAGNOSTIC_MODE_ERROR_RESPONSE     
    sxm_sxi8_update_ca_diagnostic_mode_error_response(b, pl);
}

static void sxm_sxi8_sports_flash_configure_error_response(byte *b, int pl) {           // SXI8_SPORTS_FLASH_CONFIGURE_ERROR_RESPONSE
    sxm_sxi8_update_sports_flash_configure_error_response(b, pl);
}

static void sxm_sxi8_smart_fav_configure_error_response(byte *b, int pl) {              // SXI8_SMART_FAV_CONFIGURE_ERROR_RESPONSE
    sxm_sxi8_update_smart_fav_configure_error_response(b, pl);
}

static void sxm_sxi8_set_production_data_error_response(byte *b, int pl) {              // SXI8_SET_PRODUCTION_DATA_ERROR_RESPONSE
    sxm_sxi8_update_set_production_data_error_response(b, pl);
}

static void sxm_sxi8_set_service_data_error_response(byte *b, int pl) {                 // SXI8_SET_SERVICE_DATA_ERROR_RESPONSE
    sxm_sxi8_update_set_service_data_error_response(b, pl);
}

static void sxm_sxi8_get_service_data_response(byte *b, int pl) {                       // SXI8_GET_SERVICE_DATA_RESPONSE
    sxm_sxi8_update_get_service_data_response(b, pl);
}

static void sxm_sxi8_write_memory_error_response(byte *b, int pl) {                     // SXI8_WRITE_MEMORY_ERROR_RESPONSE
    sxm_sxi8_update_write_memory_error_response(b, pl);
}

static void sxm_sxi8_write_serial_flash_error_response(byte *b, int pl) {               // SXI8_WRITE_SERIAL_FLASH_ERROR_RESPONSE
    sxm_sxi8_update_write_serial_flash_error_response(b, pl);
}

static void sxm_sxi8_read_memory_response(byte *b, int pl) {                            // SXI8_READ_MEMORY_RESPONSE
    sxm_sxi8_update_read_memory_response(b, pl);
}

static void sxm_sxi8_read_serial_flash_response(byte *b, int pl) {                      // SXI8_READ_SERIAL_FLASH_RESPONSE
    sxm_sxi8_update_read_serial_flash_response(b, pl);
}

static void sxm_sxi8_read_adi_tuner_data_response(byte *b, int pl) {                    // SXI8_READ_ADI_TUNER_DATA_RESPONSE
    sxm_sxi8_update_read_adi_tuner_data_response(b, pl);
}

static void sxm_sxi8_read_nxp_tuner_data_response(byte *b, int pl) {                    // SXI8_READ_NXP_TUNER_DATA_RESPONSE
    sxm_sxi8_update_read_nxp_tuner_data_response(b, pl);
}

static void sxm_sxi8_read_bdcm_tuner_data_response(byte *b, int pl) {                   // SXI8_READ_BDCM_TUNER_DATA_RESPONSE
    sxm_sxi8_update_read_bdcm_tuner_data_response(b, pl);
}

static void sxm_sxi8_write_tuner_data_error_response(byte *b, int pl) {                 // SXI8_WRITE_TUNER_DATA_ERROR_RESPONSE
    sxm_sxi8_update_write_tuner_data_error_response(b, pl);
}

static void sxm_sxi8_tuner_command_response(byte *b, int pl) {                          // SXI8_TUNER_COMMAND_RESPONSE
    sxm_sxi8_update_tuner_command_response(b, pl);
}

static void sxm_sxi8_tunnel_response(byte *b, int pl) {                                 // SXI8_TUNNEL_RESPONSE
    sxm_sxi8_update_tunnel_response(b, pl);
}

static void sxm_sxi8_adi_tuner_calibration_response(byte *b, int pl) {                  // SXI8_ADI_TUNER_CALIBRATION_RESPONSE
    sxm_sxi8_update_adi_tuner_calibration_response(b, pl);
}

static void sxm_sxi8_broadcom_tuner_calibration_response(byte *b, int pl) {             // SXI8_BROADCOM_TUNER_CALIBRATION_RESPONSE
    sxm_sxi8_update_broadcom_tuner_calibration_response(b, pl);
}

static void sxm_sxi8_nxp_tuner_calibration_response(byte *b, int pl) {                  // SXI8_NXP_TUNER_CALIBRATION_RESPONSE
    sxm_sxi8_update_nxp_tuner_calibration_response(b, pl);
}

static void sxm_sxi8_gpio_control_response(byte *b, int pl) {                           // SXI8_GPIO_CONTROl_RESPONSE
    sxm_sxi8_update_gpio_control_response(b, pl);
}

static void sxm_sxi8_set_operating_mode_response(byte *b, int pl) {                     // SXI8_SET_OPERATING_MODE_RESPONSE
    sxm_sxi8_update_set_operating_mode_response(b, pl);
}

static void sxm_sxi8_uart1_control_response(byte *b, int pl) {                          // SXI8_UART1_CONTROL_RESPONSE
    sxm_sxi8_update_uart1_control_response(b, pl);
}

static void sxm_sxi8_ddr3_test_control_response(byte *b, int pl) {                      // SXI8_DDR3_TEST_CONTROL_RESPONSE
    sxm_sxi8_update_ddr3_test_control_response(b, pl);
}

static void sxm_sxi8_shadow_ram_response(byte *b, int pl) {                             // SXI8_SHADOW_RAM_RESPONSE
    sxm_sxi8_update_shadow_ram_response(b, pl);
}

static void sxm_sxi8_shadow_ram_error_response(byte *b, int pl) {                       // SXI8_SHADOW_RAM_ERROR_RESPONSE
    sxm_sxi8_update_shadow_ram_error_response(b, pl);
}

static void sxm_sxi8_maintenance_status_response(byte *b, int pl) {                     // SXI8_MAINTENANCE_STATUS_RESPONSE
    sxm_sxi8_update_maintenance_status_response(b, pl);
}

static void sxm_sxi8_debug_command_response(byte *b, int pl) {                          // SXI8_DEBUG_COMMAND_RESPONSE
    sxm_sxi8_update_debug_command_response(b, pl);
}

static void sxm_sxi8_ad_control_error_response(byte *b, int pl) {                       // SXI8_AD_CONTROL_ERROR_RESPONSE
    sxm_sxi8_update_ad_control_error_response(b, pl);
}
/****************************************************************************************************************/
/************************************ SXI8 FROM MODULE DISPATCH MSG HANDLERS ************************************/
/****************************************************************************************************************/

static void sxm_sxi8_bic_data_packet_dispatch(byte *b, int pl) {                        // SXI8_BIC_DATA_PACKET_DISPATCH
    sxm_sxi8_update_bic_data_packet_dispatch(b, pl);
}

static void sxm_sxi8_spi_status_dispatch(byte *b, int pl) {                             // SXI8_SPI_STATUS_DISPATCH
    sxm_sxi8_update_spi_status_dispatch(b, pl);
}

static void sxm_sxi8_tunnel_from_other_dev_dispatch(byte *b, int pl) {                  // SXI8_TUNNEL_DISPATCH
    sxm_sxi8_update_tunnel_from_other_dev_dispatch(b, pl);

    sxm_sxi8_process_tunnel_message();
}

static void sxm_sxi8_process_tunnel_message(void) {
    /* special code has to go here once tunnel messages are defined for specific application */
    /* Important: tunnelResponseStatus needs to be populated as part of this processing.     */
}

static void sxm_sxi8_time_dispatch(byte *b, int pl) {                                   // SXI8_TIME_DISPATCH
    sxm_sxi8_update_time_dispatch(b, pl);

    /* Notified the higher layer reception of the SXI8 dispatch message */
    (*sxi8_callback)(SXM_SXI8_CALLBACK_TIME, 0);
}

static void sxm_sxi8_system_status_dispatch(byte *b, int pl) {                          // SXI8_SYSTEM_STATUS_DISPATCH
    sxm_sxi8_update_system_status_dispatch(b, pl);

    /* Notified the higher layer reception of the SXI8 dispatch message */
    (*sxi8_callback)(SXM_SXI8_CALLBACK_SMON, SYSTEM_STATUS_DISPATCH);

    /* send to HLA thread for processing */
    sxm_hla_audio_send_hla_message(HLA_SYSTEM_STATUS_DISPATCH,
        (const SXMModuleSystemStatusDispatch *)&moduleSystemStatusDispatch, sizeof(SXMModuleSystemStatusDispatch));
}

static void sxm_sxi8_subscription_status_dispatch(byte *b, int pl) {                    // SXI8_SUBSCRIPTION_STATUS_DISPATCH

    int rc;

    sxm_sxi8_update_subscription_status_dispatch(b, pl);
    sxm_sxi8_update_subscription_state();
    (*sxi8_callback)(SXM_SXI8_CALLBACK_SUBS, 0);

    rc = sxm_wbmd_send_message(NULL, 0, WBMD_SUBS_UPDATED);
    if (rc != SXM_E_OK) {
        DEBUG_PKT("Couldn't send the message to WBMD, rc = %d", rc);
    }

    /* send to HLA thread for processing */
    sxm_hla_audio_send_hla_message(HLA_SUBSCRIPTION_STATUS_DISPATCH,
        (const SXMModuleSystemStatusDispatch *)&moduleSubscriptionStatusDispatch, sizeof(SXMModuleSubscriptionStatusDispatch));
}

static void sxm_sxi8_event_report_dispatch(byte *b, int pl) {                           // SXI8_EVENT_REPORT_DISPATCH
    sxm_sxi8_update_event_report_dispatch(b, pl);

    /* is module reporting fatal event where it needs to be reset */
    switch (moduleEventReportDispatch.eventType) {
        case EVENT_TYPE_FATAL:
            (*sxi8_callback)(SXM_SXI8_CALLBACK_ERROR, SXM_E_PIPE);
            break;
        case EVENT_TYPE_OVERTEMP:
            /* force module reset */
            (*sxi8_callback)(SXM_SXI8_CALLBACK_ERROR, SXM_E_MOD_TEMP_CRITICAL);
            break;      
        case EVENT_TYPE_RECONFIGURATION:
            (*sxi8_callback)(SXM_SXI8_CALLBACK_ERROR, SXM_E_MOD_RECONFIGURAION);
            break;
        default:
            /* if no reset, then inform the audio of the event */
            (*sxi8_callback)(SXM_SXI8_CALLBACK_EVENT, 0);
            break;
    }
}

static void sxm_sxi8_messaging_status_dispatch(byte *b, int pl) {                       // SXI8_MESSAGING_STATUS_DISPATCH
    sxm_sxi8_update_messaging_status_dispatch(b, pl);
}

static void sxm_sxi8_antenna_aiming_dispatch(byte *b, int pl) {                         // SXI8_ANTENNA_AIMING_DISPATCH
    sxm_sxi8_update_antenna_aiming_dispatch(b, pl);

    /* Notified the higher layer reception of the SXI8 dispatch message */
    (*sxi8_callback)(SXM_SXI8_CALLBACK_SMON, ANTENNA_AIMING_DISPATCH);

}

static void sxm_sxi8_signal_status_summary_dispatch(byte *b, int pl) {                  // SXI8_SIGNAL_STATUS_SUMMARY_DISPATCH
    sxm_sxi8_update_signal_status_summary_dispatch(b, pl);
}

static void sxm_sxi8_hb_signal_quality_dispatch(byte *b, int pl) {                      // SXI8_HB_SIGNAL_QUALITY_DISPATCH
    sxm_sxi8_update_hb_signal_quality_dispatch(b, pl);

    /* Notified the higher layer reception of the SXI8 dispatch message */
    (*sxi8_callback)(SXM_SXI8_CALLBACK_SMON, HIGH_BAND_SIGNAL_QUALITY_DISPATCH);

}
static void sxm_sxi8_lb_signal_quality_dispatch(byte *b, int pl) {                      // SXI8_LB_SIGNAL_QUALITY_DISPATCH
    sxm_sxi8_update_lb_signal_quality_dispatch(b, pl);

    /* Notified the higher layer reception of the SXI8 dispatch message */
    (*sxi8_callback)(SXM_SXI8_CALLBACK_SMON, LOW_BAND_SIGNAL_QUALITY_DISPATCH);

}

static void sxm_sxi8_audio_decoder_status_dispatch(byte *b, int pl) {                   // SXI8_AUDIO_DEC_STATUS_DISPATCH
    sxm_sxi8_update_audio_decoder_status_dispatch(b, pl);

    /* Notified the higher layer reception of the SXI8 dispatch message */
    (*sxi8_callback)(SXM_SXI8_CALLBACK_SMON, AUDIO_DECODER_STATUS_DISPATCH);

}

static void sxm_sxi8_audio_decoder_dtl_status_dispatch(byte *b, int pl) {               // SXI8_AUDIO_DEC_DTL_STATUS_DISPATCH
    sxm_sxi8_update_audio_decoder_dtl_status_dispatch(b, pl);
}

static void sxm_sxi8_dma_status_dispatch(byte *b, int pl) {                             // SXI8_DMA_STATUS_DISPATCH
    sxm_sxi8_update_dma_status_dispatch(b, pl);
}

static void sxm_sxi8_service_layer_status_dispatch(byte *b, int pl) {                   // SXI8_HB_SERVICE_LAYER_STATUS_DISPATCH
    sxm_sxi8_update_service_layer_status_dispatch(b, pl);
}

static void sxm_sxi8_hb_fft_dispatch(byte *b, int pl) {                                 // SXI8_HB_FFT_DISPATCH
    sxm_sxi8_update_high_band_fft_dispatch(b, pl);
}

static void sxm_sxi8_hb_overlay_pipe_status_dispatch(byte *b, int pl) {                 // SXI8_HB_OVERLAY_PIPE_STATUS_DISPATCH
    sxm_sxi8_update_hb_overlay_pipe_status_dispatch(b, pl);
}

static void sxm_sxi8_lb_overlay_pipe_status_dispatch(byte *b, int pl) {                 // SXI8_LB_OVERLAY_PIPE_STATUS_DISPATCH
    sxm_sxi8_update_lb_overlay_pipe_status_dispatch(b, pl);
}

static void sxm_sxi8_hb_mfc_dispatch(byte *b, int pl) {                                 // SXI8_HB_MFC_DISPATCH
    sxm_sxi8_update_hb_mfc_dispatch(b, pl);
}

static void sxm_sxi8_auth_status_dispatch(byte *b, int pl) {                            // SXI8_AUTH_STATUS_DISPATCH
    sxm_sxi8_update_auth_status_dispatch(b, pl);

    /* Notified the higher layer reception of the SXI8 dispatch message */
    (*sxi8_callback)(SXM_SXI8_CALLBACK_AUTH_STATUS, 0);
}

static void sxm_sxi8_auth_detailed_status_dispatch(byte *b, int pl) {                   // SXI8_AUTH_DETAILED_STATUS_DISPATCH
    sxm_sxi8_update_auth_detailed_status_dispatch(b, pl);

    /* Notified the higher layer reception of the SXI8 dispatch message */
    (*sxi8_callback)(SXM_SXI8_CALLBACK_AUTH_DETAILED_STATUS, 0);
}

static void sxm_sxi8_ca_error_indication_dispatch(byte *b, int pl) {                    // SXI8_CA_ERROR_INDICATION_DISPATCH
    sxm_sxi8_update_ca_error_indication_dispatch(b, pl);
}

static void sxm_sxi8_ca_debug_indication_dispatch(byte *b, int pl) {                    // SXI8_CA_DEBUG_INDICATION_DISPATCH
    sxm_sxi8_update_ca_debug_indication_dispatch(b, pl);
}

static void sxm_sxi8_now_playing_dispatch(byte *b, int pl) {                            // SXI8_NOW_PLAYING_DISPATCH
    sxm_sxi8_update_now_playing_dispatch(b, pl);

    /* send to HLA thread for processing */
    sxm_hla_audio_send_hla_message(HLA_NOW_PLAYING_DISPATCH,
        (const SXMModuleNowPlayingDispatch *)&moduleNowPlayingDispatch, sizeof(SXMModuleNowPlayingDispatch));

    /* send to WBMD thread for processing */
//    sxm_wbmd_send_message(&moduleNowPlayingDispatch, 
//        sizeof(moduleNowPlayingDispatch), WBMD_PLAYING_NOW_MSG);
}

static void sxm_sxi8_channel_status_dispatch(byte *b, int pl) {                         // SXI8_CHANNEL_STATUS_DISPATCH
    sxm_sxi8_update_channel_status_dispatch(b, pl);

    /* Notified the higher layer reception of the SXI8 dispatch message */
    (*sxi8_callback)(SXM_SXI8_CALLACK_CH_STATUS, 0);

    /* send to HLA thread for processing */
    sxm_hla_audio_send_hla_message(HLA_CHANNEL_STATUS_DISPATCH,
        (const SXMModuleChannelStatusDispatch *)&moduleChannelStatusDispatch, sizeof(SXMModuleChannelStatusDispatch));
}

static void sxm_sxi8_sequential_content_dispatch(byte *b, int pl) {                     // SXI8_SEQUENTIAL_CONTENT_DISPATCH
    sxm_sxi8_update_sequential_content_dispatch(b, pl);

    /* send to WBMD service to determine stored content to save */
    sxm_wbmd_send_message(&moduleSequentialContentDispatch,
                          sizeof(SXMModuleSequentialContentDispatch), WBMD_CONTENT_MSG);

    /* send to HLA thread for processing */
    sxm_hla_audio_send_hla_message(HLA_SEQUENTIAL_CONTENT_DISPATCH,
        (const SXMModuleSequentialContentDispatch *)&moduleSequentialContentDispatch, sizeof(SXMModuleSequentialContentDispatch));
#if SXM_USE_PIX
    /* notify instant pix service */
    sxm_pix_send_message(&moduleSequentialContentDispatch,
                         offsetof(SXMModuleSequentialContentDispatch,
                                  cutInfo[moduleSequentialContentDispatch.numCuts]),
                         PIX_STORED_CONTENT_CHANGED);
#endif
}

static void sxm_sxi8_ca_diagnostic_indication_dispatch(byte *b, int pl) {               // SXI8_CA_DIAGNOSTIC_INDICATION_DISPATCH
    sxm_sxi8_update_ca_diagnostic_indication_dispatch(b, pl);
}

static void sxm_sxi8_printf_from_mod_dispatch(byte *b, int pl) {                        // SXI8_PRNTF_DISPATCH
    sxm_sxi8_update_printf_from_mod_dispatch(b, pl);

    /* Notified the audio layer of a debugging printf message  */
    (*sxi8_callback)(SXM_SXI8_CALLBACK_DEBUG, 0);
}

static void sxm_sxi8_sportsflash_event_dispatch(byte *b, int pl) {                      // SXI8_SPORTSFLASH_EVENT_DISPATCH
    sxm_sxi8_update_sportsflash_event_dispatch(b, pl);

    /* send to HLA thread for processing */
    sxm_hla_audio_send_hla_message(HLA_SPORTSFLASH_EVENT_DISPATCH,
        (const SXMModuleSportsFlashEventDispatch *)&moduleSportsFlashEventDispatch, sizeof(SXMModuleSportsFlashEventDispatch));
}


static void sxm_sxi8_tunemix_content_dispatch(byte *b, int pl) {                        // SXI8_TUNEMIX_CONTENT_DISPATCH
    sxm_sxi8_update_tunemix_content_dispatch(b, pl);

    /* send to HLA thread for processing */
    sxm_hla_audio_send_hla_message(HLA_TUNEMIX_CONTENT_DISPATCH,
        (const SXMModuleTuneMixContentDispatch *)&moduleTuneMixContentDispatch, sizeof(SXMModuleTuneMixContentDispatch));
}

static void sxm_sxi8_lb_mfc_dispatch(byte *b, int pl) {                                 // SXI8_LB_MFC_DISPATCH
    sxm_sxi8_update_lb_mfc_dispatch(b, pl);
}

static void sxm_sxi8_app_payload_element_dispatch(byte *b, int pl) {                    // SXI8_APP_PAYLOAD_ELEMENT_DISPATCH
    sxm_sxi8_update_app_payload_element_dispatch(b, pl);
}

static void sxm_sxi8_metadata_reference_dispatch(byte *b, int pl) {                     // SXI8_METADATA_REFERENCE_DISPATCH
    if (sxm_sxi8_update_metadata_reference_dispatch(b, pl)) {

        /* send to WBMD thread for processing */
        sxm_wbmd_send_message(&moduleMetadataReferenceDispatch,
                              sizeof(moduleMetadataReferenceDispatch), WBMD_TRIGGER_MSG);
    }
}

static void sxm_sxi8_la_metadata_reference_dispatch(byte *b, int pl) {                  // SXI8_LA_METADATA_REFERENCE_DISPATCH
    if (sxm_sxi8_update_la_metadata_reference_dispatch(b, pl)) {

        /* send to WBMD thread for processing */
        sxm_wbmd_send_message(&moduleLaMetadataReferenceDispatch,
                              sizeof(moduleLaMetadataReferenceDispatch), WBMD_ARM_MSG);
    }
}

static void sxm_sxi8_fwu_status_dispatch(byte *b, int pl) {                             // SXI8_FWU_STATUS_DISPATCH
    sxm_sxi8_update_fwu_status_dispatch(b, pl);

#if SXM_USE_FWU8
    sxm_fwu8_send_message(&moduleFWUStatusDispatch,
                          sizeof(moduleFWUStatusDispatch), FWU8_MSG_STATUS);
#endif
}

static void sxm_sxi8_adi_tuner_status_dispatch(byte *b, int pl) {                       // SXI8_ADI_TUNER_STATUS_DISPATCH
    sxm_sxi8_update_adi_tuner_status_dispatch(b, pl);
}

static void sxm_sxi8_nxp_tuner_status_dispatch(byte *b, int pl) {                       // SXI8_NXP_TUNER_STATUS_DISPATCH
    sxm_sxi8_update_nxp_tuner_status_dispatch(b, pl);
}

static void sxm_sxi8_bdcm_tuner_status_dispatch(byte *b, int pl) {                      // SXI8_BDCM_TUNER_STATUS_DISPATCH
    sxm_sxi8_update_bdcm_tuner_status_dispatch(b, pl);
}

static void sxm_sxi8_data_service_status_dispatch(byte *b, int pl) {                    // SXI8_DATA_SERVICE_STATUS_DISPATCH

    if (sxm_sxi8_update_data_service_status_dispatch(b, pl)) {

        /* update the dmi list (exception is the DSI for BIC and the DSI for DSMT which by definition do not have DMIs) */
        if (moduleDataServiceStatusDispatch.dsi <= SXI8_DSI_MAX_NUM)
            sxm_sxi8_update_dmilist();

        /* Notified the higher layer reception of the SXI indication message */
        if (moduleDataServiceStatusDispatch.dsi <= SXI8_DSI_CALLBACK_MAX_NUM) {
            SXMSxiDsiCallbackStruct *pCbStr = &dsi_callback[moduleDataServiceStatusDispatch.dsi];
            LOCK(dsi_callback_mutex);
            /* Notified the higher layer reception of the SXI indication message */
            if (pCbStr->cb != NULL) {
                pCbStr->cb(SXM_CALLBACK_SUBS, moduleDataServiceStatusDispatch.dsi, pCbStr->arg);
            }
            UNLOCK(dsi_callback_mutex);
        }
    }
}

static void sxm_sxi8_raw_data_packet_dispatch(byte *b, int pl) {                        // SXI8_RAW_DATA_PACKET_DISPATCH
    sxm_sxi8_update_raw_data_packet_dispatch(b, pl);
}

static void sxm_sxi8_queue_status_dispatch(byte *b, int pl) {                           // SXI8_QUEUE_STATUS_DISPATCH
    sxm_sxi8_update_queue_status_dispatch(b, pl);
}

static void sxm_sxi8_hb_ate_dispatch(byte *b, int pl) {                                 // SXI8_HB_ATE_DISPATCH
    sxm_sxi8_update_hb_ate_dispatch(b, pl);
}

static void sxm_sxi8_lb_ate_dispatch(byte *b, int pl) {                                 // SXI8_LB_ATE_DISPATCH
    sxm_sxi8_update_lb_ate_dispatch(b, pl);
}

static void sxm_sxi8_dsmt_data_packet_dispatch(byte *b, int pl) {                       // SXI8_DSMT_DATA_PACKET_DISPATCH
    sxm_sxi8_update_dsmt_data_packet_dispatch(b, pl);
}

static void sxm_sxi8_scads_data_packet_dispatch(byte *b, int pl) {                      // SXI8_SCADS_DATA_PACKET_DISPATCH
    sxm_sxi8_update_scads_data_packet_dispatch(b, pl);
}

static void sxm_sxi8_channel_info_dispatch(byte *b, int pl) {                           // SXI8_CHANNEL_INFO_DISPATCH
    sxm_sxi8_update_channel_info_dispatch(b, pl);
}

static void sxm_sxi8_bic_status_dispatch(byte *b, int pl) {                             // SXI8_BIC_STATUS_DISPATCH
    sxm_sxi8_update_bic_status_dispatch(b, pl);
}

static void sxm_sxi8_cap_status_dispatch(byte *b, int pl) {                             // SXI8_CAP_STATUS_DISPATCH
    sxm_sxi8_update_cap_status_dispatch(b, pl);
}

static void sxm_sxi8_tune_mix_track_evaluation_dispatch(byte *b, int pl) {              // SXI8_TUNEMIX_TRACK_EVALUATION_DISPATCH
    sxm_sxi8_update_tune_mix_track_evaluation_dispatch(b, pl);
}

static void sxm_sxi8_cn_status_dispatch(byte *b, int pl) {                              // SXI8_CN_STATUS_DISPATCH
    sxm_sxi8_update_cn_status_dispatch(b, pl);
}

static void sxm_sxi8_avs_status_dispatch(byte *b, int pl) {                             // SXI8_AVS_STATUS_DISPATCH
    sxm_sxi8_update_avs_status_dispatch(b, pl);
}

/****************************************************************************************************************/
/************************************ SXI8 FROM MODULE DISPATCH RESPONSE HANDLERS *******************************/
/****************************************************************************************************************/
static void sxi8_generic_response(byte tid, byte sstatus, byte dispatchMsgId) {
    sxi8_send_dispatch_response(tid, SXI8_GENERIC_RESPONSE, "bb", sstatus, dispatchMsgId);
}

static void sxi8_tunnel_response(byte tid, byte tunnelRespStatus) {
    sxi8_send_dispatch_response(tid, SXI8_TUNNEL_RESPONSE, "b", tunnelRespStatus);
}

/*******************************************************************************
*
* Function    :  sxi_sxi_layer_callback
*
* Description : This callback receives the sxi messages from Link Layer.
*               Separate callback is used to make less message type checks.
*
* Parameters  : type - message type
*               payload - message payload
*               size - size of the payload
*               user - pointer to the user defined data, message queue
*
* Returns     : void -       not used
*
*******************************************************************************/
static void sxi_sxi_layer_callback(int type, const byte * payload, uint size, void * user) {
    sxm_queue_put((MSG_QUEUE_STRUCT *)user, payload, (uint)type, size, MSG_PRIO_NORMAL);
}

/*******************************************************************************
*
* Function    : sxi8_release
*
* Description : This function stops global metadata collecting, terminates the
*               link layer and destroys the message queue and mutexes used by
*               sxi thread
*
* Parameters  : None
*
* Returns     : SXM_E_OK if successful or result of sxm_link_term() if it has failed.
*
*******************************************************************************/
static int sxi8_release(void) {
    int rc = SXM_E_OK;

    /* service is now stopping */
    SET_STATUS(SXM_SERVICE_STOPPING, SXM_SUBS_UNKNOWN);

    if (0 != radio) {
        sxm_link8_unsubscribe_all(radio);
        radio = 0;
    }

    if (dispatchResponseTimerHandle != INVALID_TIMER_HANDLE) {
        /* delete timer */
        sxm_timers_delete_timer(dispatchResponseTimerHandle);
        dispatchResponseTimerHandle = INVALID_TIMER_HANDLE;
    }

    if (sxi8CommHealthTimerHandle != INVALID_TIMER_HANDLE) {
        /* delete timer */
        sxm_timers_delete_timer(sxi8CommHealthTimerHandle);
        sxi8CommHealthTimerHandle = INVALID_TIMER_HANDLE;
    }

    /* stop collecting the Global Metadata from the SXM Module */
    sxm_sxi8_global_stop();

    /* destroy the message queue */
    sxm_queue_destroy(&mq);

    /* terminate the link layer */
    rc = sxm_link8_stop();

    /* SXI thread semaphore no loner needed */
    sxm_sem_destroy(&semvar);

    /* SXI thread mutex no longer needed */
    sxm_mutex_destroy(&mutex);
    sxm_mutex_destroy(&write_mutex);

    SET_SERVICE(SXM_SERVICE_STOPPED);

    return rc;
}

/*******************************************************************************
*
* Function    : sxi8_mod_cfg
*
* Description : This function transmit the module configuration dispatch to
*               power up the SXM Module.
*
* Parameters  : mod_cfg_tid - Module Configuration Transaction identifier
*
* Returns     : none
*
*******************************************************************************/
static void sxi8_mod_cfg(UINT8 mod_cfg_tid) {
    SXMSdkConfig config;
    UINT32 config1Param = 0;

    sxm_sdk_get_config(&config);

    if (config.I2SControl == SXM_SDK_I2S_MASTER) {
        config1Param |= SXI8_MOD_CFG_CONFIG1_I2S_MASTER;
    }

    if (config.LBTODControl == SXM_SDK_ALWAYS_ESTIMATE_LBTOD) {
        config1Param |= SXI8_MOD_CFG_CONFIG1_EST_LBTOD_FROM_HB;
    }

    if (config.fakeSpliceControl == SXM_SDK_USE_NAV_CUT_MREF) {
        config1Param |= SXI8_MOD_CFG_CONFIG1_FAKE_SPLICE_USE_CUT_MREF;
    }

    /* for retransmission during start up need to remember size */
    dispatch_resp_needed_msg_size = SXI8_MOD_CONFIG_MSG_PAYLOAD_SIZE;

    /* Power up the SXM Module by sending the SXI8 Module Configuration dispatch */
    sxi8_send_dispatch(mod_cfg_tid,       /* transaction id */
                       SXI8_MODULE_CFG,                  /* module configuration */
                       config.playSeconds,               /* Scan Item Play Seconds */
                       config1Param);                    /* config1 */
}

/*******************************************************************************
*
* Function    :  sxi8_get_mod_dispatch_handler
*
* Description : This function fetches dispatch handler for specific message id.
*
* Parameters  : msgId - message id
*
* Returns     : DispatchHandler * - pointer to dispatch handler, NULL if handler not found
*
*******************************************************************************/
static const DispatchHandler *sxi8_get_mod_dispatch_handler(UINT8 msgId) {

    const DispatchHandler  *pmin = &dispatchh[0],
        *pmax = &dispatchh[ARRAY_SIZE(dispatchh) - 1],
        *pmid,
        *pfound = NULL;

    /* Search the SXI8 dispatch handing table for the correct callback function that processes the SXI8 */
    while ((pmin <= pmax) && !pfound) {
        pmid = pmin + (pmax - pmin) / 2;
        if (pmid->msgid == msgId) {
            pfound = pmid;
        } else if (msgId < pmid->msgid) {
            pmax = pmid - 1;
        } else {
            pmin = pmid + 1;
        }
    }
    return pfound;
}

/*******************************************************************************
*
* Function    :  sxi8_get_mod_response_handler
*
* Description : This function fetches response handler for specific message id.
*
* Parameters  : msgId - message id
*
* Returns     : RspHandler * - pointer to response handler, NULL if handler not found
*
*******************************************************************************/
static const RspHandler *sxi8_get_mod_response_handler(UINT8 msgId) {

    const RspHandler  *pmin = &resph[0],
        *pmax = &resph[ARRAY_SIZE(resph) - 1],
        *pmid,
        *pfound = NULL;

    /* Search the SXI8 response handing table for the correct callback function that processes the SXI8 */
    while ((pmin <= pmax) && !pfound) {
        pmid = pmin + (pmax - pmin) / 2;
        if (pmid->msgid == msgId) {
            pfound = pmid;
        } else if (msgId < pmid->msgid) {
            pmax = pmid - 1;
        } else {
            pmin = pmid + 1;
        }
    }
    return pfound;
}

/*******************************************************************************
*
* Function    : sxi8_dispatch_trasaction_done_timeout
*
* Description : This function marks that dispatch transaction has timed out.
*
* Parameters  : none
*
* Returns     : none
*
*******************************************************************************/
static void sxi8_dispatch_trasaction_done_timeout(void) {
    memset(expected_sxi8, SXI8_MSG_ID_INVALID, sizeof(expected_sxi8));
    hostToModDispatchTransactionStatus = SXM_E_TIMEOUT;
    LOCK(data_mutex);
    curToModDispatchResponseTimoutCount++;
    UNLOCK(data_mutex);
    sxm_sem_post(&semvar);

    /* In accordance with SXi processing recommendation after
    * failed retries the module communication should be reset */
    (*sxi8_callback)(SXM_SXI8_CALLBACK_DISPATCH_TIMEOUT, SXM_E_TIMEOUT);
}

/*******************************************************************************
*
* Function    : sxi8_dipatch_trasaction_done_response_good
*
* Description : This function marks that dispatch transaction has completed successfully.
*
* Parameters  : none
*
* Returns     : none
*
*******************************************************************************/
static void sxi8_dipatch_trasaction_done_response_good(void) {
    sxm_timers_stop_timer(dispatchResponseTimerHandle);
    hostToModDispatchTransactionStatus = SXM_E_OK;
    LOCK(data_mutex);
    curToModDispatchResponseTimoutCount = 0;
    UNLOCK(data_mutex);
    memset(expected_sxi8, SXI8_MSG_ID_INVALID, sizeof(expected_sxi8));
    sxm_sem_post(&semvar);
}

/*******************************************************************************
*
* Function    : sxi8_dipatch_trasaction_done_response_error
*
* Description : This function marks that dispatch transaction has completed successfully.
*
* Parameters  : none
*
* Returns     : none
*
*******************************************************************************/
static void sxi8_dipatch_trasaction_done_response_error(void) {
    sxm_timers_stop_timer(dispatchResponseTimerHandle);
    hostToModDispatchTransactionStatus = SXM_E_ERROR;
    memset(expected_sxi8, SXI8_MSG_ID_INVALID, sizeof(expected_sxi8));
    sxm_sem_post(&semvar);
}

/*******************************************************************************
*
* Function    : sxi8_dipatch_trasaction_done_response_unsupported
*
* Description : This function marks that dispatch transaction has completed and dispatch is not supported by the module.
*
* Parameters  : none
*
* Returns     : none
*
*******************************************************************************/
static void sxi8_dipatch_trasaction_done_response_unupported(void) {
    sxm_timers_stop_timer(dispatchResponseTimerHandle);
    hostToModDispatchTransactionStatus = SXM_E_UNSUPPORTED;
    memset(expected_sxi8, SXI8_MSG_ID_INVALID, sizeof(expected_sxi8));
    sxm_sem_post(&semvar);
}


/*******************************************************************************
*
* Function    : sxm_sxi8_dispatch_response_timer_expired
*
* Description : This is callback function which is called when host to module dispatch
*               transaction timer has expired.
*
* Parameters  : pArg pointer to the \p tid holder for which the timer was started
*                    or \p NULL if there is no need in tid holder
*
* Returns     : none
*
*******************************************************************************/
static void sxm_sxi8_dispatch_response_timer_expired(void *pArg) {
    int rc;
    rc = sxm_queue_put(&mq, pArg, SXI8_TRANSACTION_RESPONSE_TIMER_EXPIRED_MSG_TYPE,
        ((pArg != NULL) ? sizeof(byte) : 0U), MSG_PRIO_NORMAL);
    if (rc != SXM_E_OK) {
        PLOG_API("Unable to send message SXI8_TRANSACTION_RESPONSE_TIMER_EXPIRED_MSG_TYPE, pArg=%p, rc=%s",
                 pArg, sxm_sdk_format_result(rc));
    }
}

/*******************************************************************************
*
* Function    : sxm_sxi8_health_monitor_timer_expired
*
* Description : This is callback function which is called every SXi8 link monitor interval
*
* Parameters  : pArg pointer to the \p tid holder for which the timer was started
*                    or \p NULL if there is no need in tid holder
*
* Returns     : none
*
*******************************************************************************/
static void sxm_sxi8_health_monitor_timer_expired(void *pArg) {
    UNUSED_VAR(pArg);

    /* Perform monitoring check only if initial communication with module has been established and SXi8 is running */
    if (sxm_sxi8_get_service() == SXM_SERVICE_OK) {
        switch (linkLossMonitorState) {
            case MONITOR:
                if (lastFromModRunningMsgCount == sxm_sxi8_get_from_mod_running_count()) {
                    linkLossMonitorState = DEBOUNCE;
                    curLinkLossMonitorCount = 0;
                } else {
                    lastFromModRunningMsgCount = sxm_sxi8_get_from_mod_running_count();
                }
                break;
            case DEBOUNCE:
                if (lastFromModRunningMsgCount == sxm_sxi8_get_from_mod_running_count()) {
                    if (++curLinkLossMonitorCount == SXI8_COMM_LINK_DEBOUNCE_COUNT) {
                        /* inform the layer that started the SXI8 layer that communication with SXM Module failed */
                        (*sxi8_callback)(SXM_SXI8_CALLBACK_ERROR, SXM_E_RESET);
                        linkLossMonitorState = MONITOR;

                    }
                } else {
                    linkLossMonitorState = MONITOR;
                    lastFromModRunningMsgCount = sxm_sxi8_get_from_mod_running_count();
                }
                break;
            default:
                break;
        }
    }
}

/*******************************************************************************
*
* Function    : sxm_sxi8_notify_link_loss_condition
*
* Description : Link loss condition in progress.
*
* Parameters  :
*
* Returns     : none
*
*******************************************************************************/
void sxm_sxi8_notify_link_loss_condition(void) {
    commLinkLossDetected = TRUE;
}

/*******************************************************************************
*
* Function    : sxi8_thread_init
*
* Description : This function handles initialization of SXI8 thread.
*
* Parameters  : none
*
* Returns     : THREAD_INIT_STATUS - initialization completion status when SXI_THREAD_INIT_SUCCESS if
*                                    everything went will and error code otherwise.
*
*******************************************************************************/
static THREAD_INIT_STATUS sxi8_thread_init(void) {
    BOOL initDone = FALSE;
    UINT8 msgId, msgStatus;
    uint modCfgRetryCount = 0;
    uint modInitAttempCount = 0;
    SXMQueueMsg msg = { 0, 0, NULL };
    THREAD_INIT_STATUS initStatus = SXI_THREAD_INIT_UNKNOWN;
    int rc;
    byte* data = NULL;

    /* starting the sxi8 service */
    sxm_module_powered_up = FALSE;

    if (!sxm_timers_create_timer_ms(SXI8_MODULE_CFG_DISPATCH_TIMEOUT, &dispatchResponseTimerHandle, ONESHOT,
                                    &sxm_sxi8_dispatch_response_timer_expired, NULL)) {
        return SXI_THREAD_INIT_FAIL_TIMER_CREATE_FAIL;
    }

    if (!sxm_timers_create_timer_ms(SXI8_COMM_LINK_MONITOR_INTERVAL, &sxi8CommHealthTimerHandle, REARMING,
                                    &sxm_sxi8_health_monitor_timer_expired, NULL)) {
        return SXI_THREAD_INIT_FAIL_TIMER_CREATE_FAIL;
    }

    /* used to speed up msg info lookup */
    sxi8_msg_id_info_lookup_init();

    /* initialize the signaling semaphore used to inform upper thread that transaction has been completed */
    sxm_sem_init(&semvar, 0);

    /* per spec always start module configuration with tid of 0 */
    curTid = 0;
    /* transmit module config dispatch */
    sxi8_mod_cfg(curTid++);

    /* start dispatch response timer */
    sxm_timers_start_timer(dispatchResponseTimerHandle);

    /* wait for response to module config dispatch */
    while (!initDone) {
        /* Wait for response from SXI8 module configuration dispatch */
        if ((rc = sxm_queue_get_ms(&mq, &msg, SXM_QUEUE_INFINITE_TIMEOUT)) == SXM_E_OK) {
            switch (msg.msgType) {
                case SXI8_TRANSACTION_RESPONSE_TIMER_EXPIRED_MSG_TYPE:
                    /* Is there more retries available ? */
                    if (++modCfgRetryCount > SXI8_DISPATCH_RETRY_COUNT_FOR_MOD_CFG) {
                        if (++modInitAttempCount >= SXI8_MOD_CONFIG_ATTEMPTS_COUNT_MAX) {
                            INIT_DONE(SXI_THREAD_INIT_FAIL_TIMEOUT);
                        } else {
                            /* reset module by powering down-> waiting 1 sec-> powering up */
                            sxm_hal_hw_powerdown();
                            sxm_sleep(1);
                            sxm_hal_hw_powerup();

                            /* Retry sending SXI8 Module Configuration dispatch to SXM Module */
                            if (sxi8_send_message(dispatch_resp_needed_buff, dispatch_resp_needed_msg_size) != SXM_E_OK) {
                                /* Stop the further execution something is wrong */
                                INIT_DONE(SXI_THREAD_INIT_FAIL_IO_ERROR);
                            } else {
                                /* restart transaction timer */
                                sxm_timers_restart_timer(dispatchResponseTimerHandle);
                                modCfgRetryCount = 0;
                            }
                        }
                    } else {
                        /* Retry sending SXI8 Module Configuration dispatch to SXM Module */
                        if (sxi8_send_message(dispatch_resp_needed_buff, dispatch_resp_needed_msg_size) == SXM_E_OK) {
                            sxm_timers_start_timer(dispatchResponseTimerHandle);
                        } else {
                            /* Stop the further execution something is wrong */
                            INIT_DONE(SXI_THREAD_INIT_FAIL_IO_ERROR);
                        }
                    }
                    break;
                case SXE8_CONTROL_MSG_TYPE:
                    if ((data = (byte *)sxm_queue_msg_data(&msg)) != NULL) {

                        msgId = data[SXI8_MESSAGE_ID_OFFSET];
                        msgStatus = data[SXI8_STATUS_OFFSET];
                        /*  check response message id */
                        if (msgId == SXI8_MODULE_CFG_RESPONSE) {
                            /* Got expected response. Is the status code configuration dispatch processed ? */
                            if (msgStatus == MODULE_CONFIGURE_DISPATCH_PROCESSED) {
                                /* Got expected response and status. Module Cfg Dispatch handled successfully by module */
                                sxm_sxi8_module_cfg_response(data, (int)msg.msgSize);

                                SET_SERVICE(SXM_SERVICE_OK);

                                sxm_module_powered_up = TRUE;
                                INIT_DONE(SXI_THREAD_INIT_SUCCESS);
                            } else if (msgStatus == MODULE_CONFIGURE_DISPATCH_IGNORED) {
                                INIT_DONE(SXI_THREAD_INIT_FAIL_MODULE_ALREADY_POWERED_UP);
                            } else {
                                INIT_DONE(SXI_THREAD_INIT_FAIL_MODULE_ALREADY_POWERED_UP);
                            }
                        } else {
                            /* allow printf  from module to go throuh (possible in engineering builds) */
                            if (msgId != SXI8_PRINTF_DISPATCH) {
                                INIT_DONE(SXI_THREAD_INIT_INVALID_MOD_RESPONSE);
                            }
                        }
                    }
                    break;
                case SXI8_STOP_MSG_TYPE:
                    /* got stop thread message in the middle of initialization (possible case). Treat as failed initialization */
                    INIT_DONE(SXI_THREAD_INIT_FAIL_THREAD_STOP_REQ);
                    break;
                default:
                    /* unsupported message type keep going */
                    break;
            }
        } else {
            INIT_DONE(SXI_THREAD_INIT_FAIL_IO_ERROR);
        }

        /* done wait for next message */
        sxm_queue_msg_release(&msg);
    }

    return initStatus;
}

/*******************************************************************************
*
* Function    : sxi8_tread_execute
*
* Description : This function handles SXI8 thread execution loop.
*
* Parameters  : none
*
* Returns     : THREAD_EXIT_STATUS - thread exit status reporting why thread completed.
*
*******************************************************************************/
static THREAD_EXIT_STATUS sxi8_tread_execute(void) {
    int rc;
    SXMQueueMsg msg = { 0, 0, NULL };
    UINT8 fromModMsgId, fromModMsgTid, expiredRspTid;
    BOOL threadDone = FALSE;
    byte *data;
    const DispatchHandler *pModDispatchHandler;
    const RspHandler *pModRespHanlder;
    BOOL expCompareStatus;

    while (!threadDone) {
        /* wait for message from the module (dispatch or response from host dispatch) */
        if ((rc = sxm_queue_get_ms(&mq, &msg, SXM_QUEUE_INFINITE_TIMEOUT)) == SXM_E_OK) {
            switch (msg.msgType) {
                case SXI8_TRANSACTION_RESPONSE_TIMER_EXPIRED_MSG_TYPE:
                    /* get transaction id info for the expired timer dispatch message */
                    if ((data = (byte *)sxm_queue_msg_data(&msg)) != NULL) {
                        expiredRspTid = *data;
                        /* Are we waiting for a SXI8 response to previous dispatch and the tid match ? Checking tid to eliminate */
                        /* possible race condition with timer firing and response received at the same time */
                        if ((expected_sxi8[0] != SXI8_MSG_ID_INVALID) && (expiredRspTid == expTid)) {
                            if (sxi8_dispatch_retry_count >= SXI8_DISPATCH_RETRY_COUNT) {
                                sxi8_dispatch_trasaction_done_timeout();
                            } else {
                                /* no response was received, lets re-transmit the SXI8 dispatch. */
                                sxi8_dispatch_retry_count++;

                                /* retransmit dispatch */
                                if (sxi8_send_message(dispatch_resp_needed_buff, dispatch_resp_needed_msg_size) == SXM_E_OK) {
                                    sxm_timers_start_timer(dispatchResponseTimerHandle);
                                } else {
                                    sxi8_dispatch_trasaction_done_timeout();
                                }
                            }
                        }
                    }
                    break;
                case SXE8_CONTROL_MSG_TYPE:
                    /* message received. initialize the message data */
                    if ((data = (byte *)sxm_queue_msg_data(&msg)) != NULL) {

                        /* advance running message count */
                        sxm_sxi8_advance_from_mod_running_count();

                        /* SXI8 message was received from SXM Module, get the message id and transaction id */
                        fromModMsgId = data[SXI8_MESSAGE_ID_OFFSET];
                        fromModMsgTid = data[SXI8_TRANSACTION_ID_OFFSET];

                        /* Make a determination on type of message received. Is the SXI8 dispatch from SXM Module a SXI8 response ? */
                        if (sxi8_is_msg_id_from_mod_response(fromModMsgId)) {
                            /* Does received response message id is the expected message id for the previous transmitted SXI8 dispatch ? */
                            /* Does the transaction number from the received response matches the transaction number transmitted in the */
                            /* previous SXI8 dispatch ? */
                            LOCK(data_mutex);
                            expCompareStatus = ((expected_sxi8[0] == fromModMsgId) ||
                                                (expected_sxi8[1] == fromModMsgId) ||
                                                (expected_sxi8[2] == fromModMsgId) ||
                                                (expected_sxi8[3] == fromModMsgId));
                            UNLOCK(data_mutex);
                            if (expCompareStatus &&
                                (expTid == data[SXI8_TRANSACTION_ID_OFFSET])) {
                                
                                /* get response handler corresponding to module response message id */
                                if ((pModRespHanlder = sxi8_get_mod_response_handler(fromModMsgId)) != NULL) {
                                    /* found response handler for response message id - call the callback function to process the SXI8 response from the SXM Module */
                                    (pModRespHanlder->hrsp)(data, (int)msg.msgSize);
                                }

                                /* certain response message id's complete transaction (generic response to host dispatch always completes transaction) */
                                if (does_response_complete_transaction(fromModMsgId)) {
                                    sxi8_dipatch_trasaction_done_response_good();
                                } else if (expected_sxi8[0] == fromModMsgId) {
                                    sxi8_dipatch_trasaction_done_response_good();
                                } else if (expected_sxi8[1] == fromModMsgId) {
                                    sxi8_dipatch_trasaction_done_response_error();
                                } else if (SXI8_GENERIC_RESPONSE == fromModMsgId) { 
                                    /* module does not support dispatch sent from host so it responded with generic response */
                                    /* dispatch was ignored by the module and communication keeps going.                     */
                                    sxi8_dipatch_trasaction_done_response_unupported();
                                }

                            }
                        } else {
                            /* get dispatch handler corresponding to module dispatch message id */
                            if ((pModDispatchHandler = sxi8_get_mod_dispatch_handler(fromModMsgId)) != NULL) {

                                /* if powering down ignore proecessing dispatch but keep sxi communication going */
                                if (IS_MODULE_POWERING_DOWN() == FALSE) {
                                    /* found dispatch handler for dispatch message id - call the callback function to process the SXI8 dispatch from the SXM Module */
                                    (pModDispatchHandler->hdispatch)(data, (int)msg.msgSize);
                                }

                                /* send generic response to dispatch if needed */
                                if (sxi8_is_generic_response_needed(fromModMsgId)) {
                                    sxi8_generic_response(fromModMsgTid, DISPATCH_RECEIVED_AND_PROCESSED, fromModMsgId);
                                } else if (fromModMsgId == SXI8_TUNNEL_DISPATCH) {
                                    /* special hanling for from module tunnel dispatch */
                                    sxi8_tunnel_response(fromModMsgTid, tunnelResponseStatus);
                                }
                            } else {
                                /* no dispatch handler send generic response */
                                sxi8_generic_response(fromModMsgTid, UNKNOWN_DISPATCH_NOT_PROCESSED, fromModMsgId);
                            }
                        }

                    }
                    break;
                case SXI8_STOP_MSG_TYPE:
                    THREAD_DONE(SXI_THREAD_EXIT_STOP_REQ);
                    break;
                default:
                    /* unsupported message type keep going */
                    break;
            }

            /* done wait for next message */
            sxm_queue_msg_release(&msg);

        } else {
            THREAD_DONE(SXI_THREAD_EXIT_IO_ERROR);
        }
    }

    return threadExitStatus;
}

static BOOL sxi8_is_generic_response_needed(UINT8 msgId) {

    size_t i;
    BOOL rc = TRUE;

    for (i = 0; i < (sizeof(modDispatchGenericRspNotNeeded) / sizeof(modDispatchGenericRspNotNeeded[0])); i++) {
        if (modDispatchGenericRspNotNeeded[i] == msgId) {
            rc = FALSE;
            break;
        }
    }

    return rc;
}

/*******************************************************************************
*
* Function    :  sxi8_thread
*
* Description : SXM Module SXI8 Messaging Processing Thread
*
* Parameters  : ptr     - the pointer to the initialization semaphore which is used
*                         to indicate the SXM Module has completed the power up sequence. The first SXI
*                         message is Module Configuration dispatch(SXI_CFG). Once the SXM Module
*                         response with Module Configuration Indication message then the
*                         SXM Module is powered up.
*
* Returns     :
*
*******************************************************************************/
static void sxi8_thread(ptr sv) {
    SXMSem_t *init_var = (SXMSem_t *)sv;
#ifndef SXM_DEBUG_PRODUCTION
    SXMSxeVerNum sxe_ver = { 0, 0, 0, 0, 0, 0 };
#endif
    threadInitStatus = SXI_THREAD_INIT_UNKNOWN;
    threadExitStatus = SXI_THREAD_EXIT_UNKNOWN;


    /* lock out any other caller from transmitting SXI8 dispatch to the SXM module until initialization */
    /* is complete and module is powered up */
    LOCK(mutex);

#ifndef SXM_DEBUG_PRODUCTION
    sxm_sdk_get_version(&sxe_ver);
    ENTER_API("SXe version %u.%u.%u, Date %u/%u/%u",
              sxe_ver.major_ver, sxe_ver.minor_ver, sxe_ver.inc_ver,
              sxe_ver.month, sxe_ver.day, sxe_ver.year);
    ENTER_API("SXe FP: %s", sxm_sdk_get_fingerprint());
#endif

    /* perform sxi8 thread initialization sequence */
    threadInitStatus = sxi8_thread_init();

    if (threadInitStatus == SXI_THREAD_INIT_SUCCESS) {
        SXMSxiDsiCallbackStruct *pDsiCb;

        /* clean up expecting message id's until new dispatch is issued */
        memset(expected_sxi8, SXI8_MSG_ID_INVALID, sizeof(expected_sxi8));

        /* inform calling tread that SXI8 initialization has completed */
        sxm_sem_post(init_var);

        /* now able to receive additional messages */
        DEBUG_API("(unlocking mutex)");
        UNLOCK(mutex);

        /* At this moment some of data services already
         * registered, thus, let them start
         */
        LOCK(dsi_callback_mutex);
        if ((size_t)dsi_callback_max > ARRAY_SIZE(dsi_callback)) {    
            dsi_callback_max = (int)ARRAY_SIZE(dsi_callback);
        }
        for (pDsiCb = &dsi_callback[0]; pDsiCb < &dsi_callback[dsi_callback_max]; ++pDsiCb) {
            if (pDsiCb->cb != NULL) {
                const int dsi = (int)(pDsiCb - &dsi_callback[0]);
                DEBUG_API("Issuing callback type %d to DSI %d listener",
                          SXM_CALLBACK_CONN_READY, dsi);
                pDsiCb->cb(SXM_CALLBACK_CONN_READY, dsi, pDsiCb->arg);
            }
        }
        dsi_callback_max = 0; /* not needed since this line */
        UNLOCK(dsi_callback_mutex);

        /* start SXi8 communicatin health monitoring timer */
        sxm_timers_start_timer(sxi8CommHealthTimerHandle);

        /* go into execute SXI8 thread loop */
        threadExitStatus = sxi8_tread_execute();
    }

    /* Is SXI8 Layer still running (io exit from initialization or thread loop)? */
    if ((threadInitStatus == SXI_THREAD_INIT_FAIL_IO_ERROR) ||
        (threadExitStatus == SXI_THREAD_EXIT_IO_ERROR)) {

        /* SXI8 layer still running. since it is out of the while loop for processing  SXI8 messages from SXM Module, then there is ERROR */
        (*sxi8_callback)(SXM_SXI8_CALLBACK_ERROR, SXM_E_RESET);

        /* was the higher layer expecting response (host dispatch- module response transaction in process) ? */
        if (expected_sxi8[0] != SXI8_MSG_ID_INVALID) {
            sxi8_dispatch_trasaction_done_timeout();
        }


    }

    /* releaseing resource call below destroys mutex so need to make sure it is unlocked before  */ 
    /* destroying it. Can't destroy mutex in locked state which results in undefined behavior */
    if ((threadInitStatus == SXI_THREAD_INIT_FAIL_IO_ERROR) ||
        (threadExitStatus == SXI_THREAD_EXIT_IO_ERROR) ||
        (threadInitStatus == SXI_THREAD_INIT_FAIL_TIMEOUT)) {

        UNLOCK(mutex);
    }

    /* release associated resources */
    sxi8_release();

    /* case of failing to establish initial communication with module on startup */
    if (threadInitStatus == SXI_THREAD_INIT_FAIL_TIMEOUT) {
        /* inform the layer that started the SXI8 layer that communication with SXM Module failed */
        (*sxi8_callback)(SXM_SXI8_CALLBACK_ERROR, SXM_E_PIPE);
    }

    if (threadInitStatus != SXI_THREAD_INIT_SUCCESS) {
        /* done with initialization -- initialization failed signal upper thread waiting for initializatio to complete */
        sxm_sem_post(init_var);
    }

    /* exit the SXI8 thread */
    return;
}

/***************************************************************************//**
* Performs required actions rights after the SXi8 is stared
* \param[in] startParam initial start param if needed. \p NULL means no actions
*                       needed during the start
* \return SXM_E_OK for successful, else failure code
*
*******************************************************************************/
static int sxi8_prerequisites(const SXi8StartParam *startParam) {

    int rc;
    const INT8 *pE = startParam->equ;
    SXMModuleAudioSelectErrorResponse error;

    do {
        if ((rc = sxm_sxi8_audio_volume_dispatch(startParam->volume)) != SXM_E_OK) {
            ERROR_PKT("Failed to set volume %d, rc=%d", (int)startParam->volume, rc);
            break;
        }

        if ((rc = sxm_sxi8_audio_tone_dispatch(startParam->bass, startParam->treble)) != SXM_E_OK) {
            ERROR_PKT("Failed to set tone bass=%d treble=%d, rc=%d", (int)startParam->bass, (int)startParam->treble, rc);
            break;
        }

        if ((rc = sxm_sxi8_equalizer_dispatch((INT8 *)&startParam->equ[0])) != SXM_E_OK) {
            ERROR_PKT("Failed to set equalizer %d %d %d %d %d %d %d %d %d %d, rc=%d",
                (int)pE[0], (int)pE[1], (int)pE[2], (int)pE[3], (int)pE[4], (int)pE[5],
                      (int)pE[6], (int)pE[7], (int)pE[8], (int)pE[9], rc);
            break;
        }

        if ((rc = sxm_sxi8_audio_select_dispatch(SXI8_BEGIN_SEQUENTIAL_PLAYBACK_TUNE_START, startParam->sid, RETUNE_TYPE_DEFAULT, 0, 0, 0, 0, 0, 0)) != SXM_E_OK) {
            sxm_sxi8_audio_select_error_response_extract(&error);
            /* if there is a problem with the SID then try again with SID 1 */
            if ((error.errorCode == SID_OUT_OF_RANGE) || (error.errorCode == SID_UNAVAILBLE)) {
                ERROR_PKT("Failed to perform initial tune to sid=%d, trying SID 1", startParam->sid);
                rc = sxm_sxi8_audio_select_dispatch(SXI8_BEGIN_SEQUENTIAL_PLAYBACK_TUNE_START, 1, RETUNE_TYPE_DEFAULT, 0, 0, 0, 0, 0, 0);
            }

            if (rc == SXM_E_OK) {
                set_last_tune_sid(1);
            } else {
                ERROR_PKT("Failed to perform initial tune to sid=%d setting last tuned sid to 0", startParam->sid);
                /* set tuned sid to 0 and continue. Module does not have channel map (fresh out of the box or fw update) */
                set_last_tune_sid(0);
                rc = SXM_E_OK;
            }
        } else {
            set_last_tune_sid(startParam->sid);
        }

        if ((rc = sxm_sxi8_audio_mute_dispatch(startParam->mute)) != SXM_E_OK) {
            ERROR_PKT("Failed to (un)mute by value %d, rc=%d", (int)startParam->mute, rc);
        }

    } while (0);

    return rc;
}

/***************************************************************************//**
* This function starts the SXI thread
* \param[in] callback the callback to report events from the SXI layer.
*                     the callback function will be invoked with two parameters
*                     which are the callback type (first parameter) and the
*                     callback parameter (second parameter).This parameters
*                     report status of the SXI layer.
* \param[in] startParam initial start param if needed. \p NULL means no actions
*                       needed during the start
* \param[in] debugLevel level of debugging
*
* \return SXM_E_OK for successful, else failure code
*
*******************************************************************************/
int sxm_sxi8_start(void(*callback)(int, int), const SXi8StartParam *startParam, int debugLevel) {

    SXMSem_t init_var;
    int rc;
    SXMStatus sxmstatus;
    BOOL bStopRequired = FALSE;


    /* It is mandatory two other services or modules are started before SXI layer.
        1. SDK must be started
        2. Link layer must be started
   */

   /* lets check if the SDK has been started */
    if ((sxm_sdk_status(&sxmstatus) != SXM_E_OK) || (sxmstatus.service != SXM_SERVICE_OK))
        return SXM_E_STATE;

    /* callback function pointer verification */
    if (callback == NULL)
        return SXM_E_FAULT;


    /* Is the SXI layer started or in the progress starting ? */
    if (sxm_sxi8_get_service() == SXM_SERVICE_OK) {
        /* NO - SXI layer previously started, cannot restart */
        ERROR_API("Called in state %d", sxm_sxi8_get_service());
        return SXM_E_STATE;
    }

    if ((rc = sxm_sxi8_global_start()) != SXM_E_OK) {
        return rc;
    }

    if ((rc = sxm_link8_start(sxm_sdk_get_device_path(), debugLevel)) != SXM_E_OK) {
        sxm_sxi8_global_stop();
        return rc;
    }

    /* save the debugging level information */
    sxm_sxi8_debug_level = (uint)debugLevel;
    ENTER_API("(callback: %p, debugLevel: %d)", callback, debugLevel);

    /* initialize the mutex which enforces the SXI protocol requirement of waiting
    for a SXI response from the SXM Module to the current transmitted SXI dispatch before
    transmitting another SXI dispatch */
    sxm_mutex_init(&mutex, SXM_MUTEX_TYPE_REGULAR);

    /* initialize the write mutex which allows transmission one whole SXI dispatch or response
    to the X65 Radio Driver without interruption */
    sxm_mutex_init(&write_mutex, SXM_MUTEX_TYPE_REGULAR);

    /* initialize SXI8 layer callback function pointer */
    sxi8_callback = callback;

    /* no link loss detected */
    commLinkLossDetected = FALSE;

    /* SXM Module initialization or power up semaphore. Need to wait
    for SXM Module to complete power up or start up sequence */
    sxm_sem_init(&init_var, 0);

    if (SXM_E_OK == rc) {
        if (SXM_E_OK != sxm_queue_create(&mq, SXI8_MSG_QUEUE_SIZE, &qmutex, SXM_QUEUE_RESERVE_ADAPTIVE, SXI8_QUEUE_NAME, &sxm_sxi8_debug_level))
            rc = SXM_E_RESOURCE;
    }

    if (SXM_E_OK == rc) {
        rc = sxm_link8_subscribe(SXE8_CONTROL_MSG_TYPE, &radio, sxi_sxi_layer_callback, &mq);
        if (rc != 0) {
            rc = SXM_E_PIPE;
        }
    }

    if (SXM_E_OK == rc) {
        rc = sxm_result_from_pal_result(sxm_thread_create(&pid, &gThreadAttrs, &sxi8_thread, &init_var));
        if (SXM_E_OK == rc) {
            /* waiting to complete the SXM Module start up sequence */
            sxm_sem_wait(&init_var);

            /* Did module failed to respond and there is no communication with the module*/
            if (threadInitStatus == SXI_THREAD_INIT_FAIL_TIMEOUT) {
                rc = SXM_E_PIPE;
                /* Was the service stopped before it was started by the abort API ? */
            } else if (sxm_sxi8_get_service() != SXM_SERVICE_OK) {
                /* need to reset SXe due to failure to establish SXM link with SXM Module */
                rc = SXM_E_RESET;
            } else if (startParam != NULL) {
                if ((rc = sxi8_prerequisites(startParam)) != SXM_E_OK) {
                    bStopRequired = TRUE;
                    ERROR_API("Failed to meet prerequisites, rc=%d", rc);
                }
            }
        }
    }

    if (rc != SXM_E_OK) {
        if (bStopRequired == TRUE) {
            /* do the abort as requested */
            sxm_sxi8_stop();
        } else if ((rc == SXM_E_RESET) || (threadInitStatus != SXI_THREAD_INIT_SUCCESS)) {
            /* wait for the SXI thread to finish */
            sxm_thread_join(pid);
        }
    }

    /* init FWU8 */
    sxm_fwu8_init();

    sxm_sem_destroy(&init_var);

    LEAVE_API("sxm_sxi8_start (rc=%d", rc);

    return rc;
}

/*******************************************************************************
*
* Function    :  sxm_sxi8_status
*
* Description : This function reports the status of the SXI Thread.
*
*
* Parameters  : None
*
*
* Returns     : sxi_state :     whether SXI thread is running or not (1 for running)
*
*******************************************************************************/
int sxm_sxi8_status(SXMStatus *ret) {

    /* ret parameter verification */
    if (ret == NULL)
        return SXM_E_FAULT;

    sxm_sxi8_get_status(ret);

    /* report back if the audio thread is running or not */
    return SXM_E_OK;
}

/*******************************************************************************
*
* Function    :  sxm_sxi8_stop
*
* Description : This function stops the SXI Thread
*
*
* Parameters  : None
*
*
* Returns     : rc  -       0 for successful, else failure code
*
*******************************************************************************/
int sxm_sxi8_stop(void) {

    int rc = SXM_E_OK;
    int st = 0;

    ENTER_API("sxm_sxi8_stop()");

    st = sxm_sxi8_get_service();
    /* Is the SXI layer in the RUNNING state ? */
    if (st != SXM_SERVICE_OK) {
        if (st == SXM_SERVICE_STOPPING) {
            /* NO - SXI layer is stopping, wait for the SXI thread to finish and exit */
            sxm_thread_join(pid);
            LEAVE_API("sxm_sxi8_stop()");
            return SXM_E_OK;
        } else {
            /* NO - SXI layer has been previously stopped, do not re-stop */
            ERROR_API("Called in state %d", st);
            return SXM_E_STATE;
        }
    }

    /* Is the SXM Module powered up ? */
    /* Is the connection open to the radio driver ? */
    if ((sxm_module_powered_up) && (radio != 0)) {
        sxm_sxi8_power_down_dispatch(SXI8_POWER_DOWN_NORMAL_SHUTDOWN);
    }

    /* stop the SXI thread from receiving data from the SXM Module */
    sxm_queue_put(&mq, NULL, SXI8_STOP_MSG_TYPE, 0, MSG_PRIO_HIGH);

    /* wait for the SXI thread to finish */
    sxm_thread_join(pid);

    LEAVE_API("sxm_sxi8_stop()");

    /* successfully stopped the SXI thread and it is no longer running */
    return rc;
}

/*******************************************************************************
*
* Function    :  sxm_sxi8_abort
*
* Description : This function stops the SXI thread with minimum delays
*
*
* Parameters  : None
*
*
* Returns     : rc  -       0 for successful, else failure code
*
*******************************************************************************/
int sxm_sxi8_abort(void) {

    int rc = SXM_E_OK;
    int st = 0;

    ENTER_API("()");

    st = sxm_sxi8_get_service();
    /* Is the SXI layer running? */
    if (st != SXM_SERVICE_OK) {
        /* NO - SXI layer previously stop */
        if (st == SXM_SERVICE_STOPPING) {
            /* NO - SXI layer is stopping, wait for the SXI thread to finish and exit */
            sxm_thread_join(pid);
            LEAVE_API("sxm_sxi8_abort()");
            return SXM_E_OK;
        } else {
            ERROR_API("Called in state %d", st);
            return SXM_E_STATE;
        }
    }

    /* stop the SXI thread from receiving data from the SXM Module */
    sxm_queue_put(&mq, NULL, SXI8_STOP_MSG_TYPE, 0, MSG_PRIO_HIGH);

    /* wait for the SXI thread to finish */
    sxm_thread_join(pid);

    LEAVE_API("sxm_sxi8_abort()");

    /* successfully stopped the SXI thread and it is no longer running */
    return rc;
}

/*******************************************************************************
*
* Function    :  sxm_sxi8_is_to_module_dispatch_timeout_detected
*
* Description : This function returns timeout status of the last to module dispatch transaction
*
*
* Parameters  : None
*
*
* Returns     : TRUE if last dispatch transactio timed out, FALSE otherwise
*
*******************************************************************************/
BOOL sxm_sxi8_is_to_module_dispatch_timeout_detected(void) {
    BOOL rc = FALSE;
    LOCK(data_mutex);
    if (curToModDispatchResponseTimoutCount) {
        rc = TRUE;
    } 
    UNLOCK(data_mutex);
    return rc;
}

/**********************************************************************************************************************/
/******************************** SXI8 Host to Module Dispatch Functions **********************************************/
/**********************************************************************************************************************/
#if SXM_SXI8_DEBUG
int sxm_sxi8_module_configure_dispatch(UINT8 playSec, UINT32 config1) {

    /* Is the SXI8 service started ? */
    if (sxm_sxi8_get_service() != SXM_SERVICE_OK) {
        return SXM_E_STATE;
    }
    /* check for valid play sec */
    if ((playSec < SXI8_MOD_CFG_PLAY_SECONDS_MIN) || (playSec > SXI8_MOD_CFG_PLAY_SECONDS_MAX)) {
        return SXM_E_INVAL;
    }
    /* check for valid config1 */
    if ((config1 != SXI8_MOD_CFG_CONFIG1_I2S_SLAVE) && (config1 != SXI8_MOD_CFG_CONFIG1_I2S_MASTER)) {
        return SXM_E_INVAL;
    }

    /* initialize with the expected SXI8 response to the dispatch */
    sxi8_external_init(SXI8_MODULE_CFG_RESPONSE, SXI8_GENERIC_RESPONSE, SXI8_MSG_ID_INVALID, SXI8_MSG_ID_INVALID, SXI8_MODULE_CFG_DISPATCH_TIMEOUT);

    /* response data invalid until get module response to host dispatch */
    clear_valid_flag(&modResponseFlags, MOD_CONFIG_RESPONSE_VALID);

    /* transmit the dispatch (tid must be 0 for this command per SXi8 spec) */
    curTid = 0;
    return sxi8_external_exec(sxi8_prepare_dispatch(curTid, SXI8_MODULE_CFG, playSec, config1));
}
#endif

int sxm_sxi8_power_down_dispatch(UINT8 command) {
    int rc;
    /* Is the SXI8 service started ? */
    if (sxm_sxi8_get_service() != SXM_SERVICE_OK) {
        return SXM_E_STATE;
    }
    /* check for valid command */
    if ((command != SXI8_POWER_DOWN_NORMAL_SHUTDOWN) &&
        (command != SXI8_POWER_DOWN_FACTORY_DEFAULT_SHUTDOWN)) {
        return SXM_E_INVAL;
    }

    /* initialize with the expected SXI8 response to the dispatch */
    sxi8_external_init(SXI8_POWER_DOWN_RESPONSE, SXI8_GENERIC_RESPONSE, SXI8_MSG_ID_INVALID, SXI8_MSG_ID_INVALID, SXI8_POWER_DOWN_DISPATCH_TIMEOUT);

    /* response data invalid until get module response to host dispatch */
    clear_valid_flag(&modResponseFlags, MOD_POWER_DOWN_RESPONSE_VALID);
    /* in the process of powering down the module */
    SET_MODULE_POWERING_DOWN(TRUE);
    /* transmit the dispatch */
    rc = sxi8_external_exec(sxi8_prepare_dispatch(++curTid, SXI8_POWER_DOWN, command));
    /* power down completed  */
    SET_MODULE_POWERING_DOWN(FALSE);
    return rc;
}

int sxm_sxi8_package_dispatch(UINT8 command, UINT8 index) {
    /* Is the SXI8 service started ? */
    if (sxm_sxi8_get_service() != SXM_SERVICE_OK) {
        return SXM_E_STATE;
    }
    /* check for valid command */
    if ((command != SXI8_PACKAGE_PELLET) &&
        (command != SXI8_PACKAGE_SELECT)) {
        return SXM_E_INVAL;
    }
    /* check for valid index */
    if ((command == SXI8_PACKAGE_SELECT) &&
        (index > SXI8_PACKAGE_INDEX_MAX)) {
        return SXM_E_INVAL;
    }

    /* initialize with the expected SXI8 response to the dispatch */
    sxi8_external_init(SXI8_PACKAGE_RESPONSE, SXI8_PACKAGE_ERROR_RESPONSE, SXI8_GENERIC_RESPONSE, SXI8_MSG_ID_INVALID, SXI8_DISPATCH_DEFAULT_TIMEOUT);

    /* response data invalid until get module response to host dispatch */
    clear_valid_flag(&modResponseFlags, MOD_PACKAGE_RESPONSE_VALID);
    clear_valid_flag(&modResponseFlags, MOD_PACKAGE_ERROR_RESPONSE_VALID);

    /* transmit the dispatch */
    return sxi8_external_exec(sxi8_prepare_dispatch(++curTid, SXI8_PACKAGE, command, index));
}

int sxm_sxi8_ip_device_authentication_dispatch(UINT8 *challengeRequest) {
    /* Is the SXI8 service started ? */
    if (sxm_sxi8_get_service() != SXM_SERVICE_OK) {
        return SXM_E_STATE;
    }
    /* check for valid pointer */
    if (challengeRequest == NULL) {
        return SXM_E_FAULT;
    }

    /* initialize with the expected SXI8 response to the dispatch */
    sxi8_external_init(SXI8_IP_DEVICE_AUTH_RESPONSE, SXI8_IP_DEVICE_AUTH_ERROR_RESPONSE, SXI8_GENERIC_RESPONSE, SXI8_MSG_ID_INVALID, SXI8_DISPATCH_DEFAULT_TIMEOUT);

    /* response data invalid until get module response to host dispatch */
    clear_valid_flag(&modResponseFlags, MOD_PACKAGE_RESPONSE_VALID);
    clear_valid_flag(&modResponseFlags, MOD_PACKAGE_ERROR_RESPONSE_VALID);

    /* transmit the dispatch */
    return sxi8_external_exec(sxi8_prepare_dispatch(++curTid, SXI8_IP_DEVICE_AUTH, SXI8_CHALLENGE_REQUEST_LEN, challengeRequest));
}

int sxm_sxi8_authorization_pellet_dispatch(void) {
    /* Is the SXI8 service started ? */
    if (sxm_sxi8_get_service() != SXM_SERVICE_OK) {
        return SXM_E_STATE;
    }

    /* initialize with the expected SXI8 response to the dispatch */
    sxi8_external_init(SXI8_AUTH_PELLET_RESPONSE, SXI8_AUTH_PELLET_ERROR_RESPONSE, SXI8_GENERIC_RESPONSE, SXI8_MSG_ID_INVALID, SXI8_DISPATCH_DEFAULT_TIMEOUT);

    /* response data invalid until get module response to host dispatch */
    clear_valid_flag(&modResponseFlags, MOD_AUTH_PELLET_RESPONSE_VALID);
    clear_valid_flag(&modResponseFlags, MOD_AUTH_PELLET_ERROR_RESPONSE_VALID);

    /* transmit the dispatch */
    return sxi8_external_exec(sxi8_prepare_dispatch(++curTid, SXI8_AUTH_PELLET));
}

int sxm_sxi8_ca_container_dispatch(UINT16 numBytes, UINT8 *pData) {

    /* Is the SXI8 service started ? */
    if (sxm_sxi8_get_service() != SXM_SERVICE_OK) {
        return SXM_E_STATE;
    }
    /* check for valid pointer */
    if (pData == NULL) {
        return SXM_E_FAULT;
    }
    /* check for valid number of bytes */
    if ((numBytes < SXI8_CA_CONTAINER_DATA_LEN_MIN) || (numBytes > SXI8_CA_CONTAINER_DATA_LEN_MAX)) {
        return SXM_E_INVAL;
    }

    /* initialize with the expected SXI8 response to the dispatch */
    sxi8_external_init(SXI8_GENERIC_RESPONSE, SXI8_CA_CONTAINER_ERROR_RESPONSE, SXI8_MSG_ID_INVALID, SXI8_MSG_ID_INVALID, SXI8_CA_CONTAINER_DISPATCH_TIMEOUT);

    /* response data invalid until get module response to host dispatch */
    clear_valid_flag(&modResponseFlags, MOD_GENERIC_RESPONSE_VALID);
    clear_valid_flag(&modResponseFlags, MOD_CA_CONTAINER_ERROR_RESPONSE_VALID);

    /* transmit the dispatch */
    return sxi8_external_exec(sxi8_prepare_dispatch(++curTid, SXI8_CA_CONTAINER, numBytes, numBytes, pData));
}

int sxm_sxi8_tunnel_dispatch(UINT16 numBytes, UINT8 *pData, UINT32 timeout) {

    /* Is the SXI8 service started ? */
    if (sxm_sxi8_get_service() != SXM_SERVICE_OK) {
        return SXM_E_STATE;
    }
    /* check for valid pointer */
    if (pData == NULL) {
        return SXM_E_FAULT;
    }
    /* check for valid number of bytes */
    if ((numBytes < SXI8_TUNNEL_DATA_LEN_MIN) || (numBytes > SXI8_TUNNEL_DATA_LEN_MAX)) {
        return SXM_E_INVAL;
    }

    /* initialize with the expected SXI8 response to the dispatch */
    sxi8_external_init(SXI8_TUNNEL_RESPONSE, SXI8_GENERIC_RESPONSE, SXI8_MSG_ID_INVALID, SXI8_MSG_ID_INVALID, timeout);

    /* response data invalid until get module response to host dispatch */
    clear_valid_flag(&modResponseFlags, MOD_TUNNEL_RESPONSE_VALID);

    /* transmit the dispatch */
    return sxi8_external_exec(sxi8_prepare_dispatch(++curTid, SXI8_TUNNEL_DATA, numBytes, pData));
}


static BOOL is_in_list(UINT8 val, UINT8 *pList, UINT32 listLen) {
    BOOL rc = FALSE;
    UINT32 i;

    for (i = 0; i < listLen; i++) {
        if (pList[i] == val) {
            rc = TRUE;
            break;
        }
    }

    return rc;
}

int sxm_sxi8_status_monitor_dispatch(UINT8 command, UINT8 statusMessage) {

    /* Is the SXI8 service started ? */
    if (sxm_sxi8_get_service() != SXM_SERVICE_OK) {
        return SXM_E_STATE;
    }

    /* check for valid command and statusMessage */
    switch (command) {
        case SXI8_STATUS_MONITOR_DISABLE:
        case SXI8_STATUS_MONITOR_ENABLE:
            if (!is_in_list(statusMessage, validStatusForCmdDisableEnable, sizeof(validStatusForCmdDisableEnable))) { return SXM_E_INVAL; }
            break;
        case SXI8_STATUS_ONE_SHOT:
            if (!is_in_list(statusMessage, validStatusForCmdOneShot, sizeof(validStatusForCmdOneShot))) { return SXM_E_INVAL; }
            break;
        case SXI8_STATUS_RESET_LATCHED:
            if (!is_in_list(statusMessage, validStatusForCmdReset, sizeof(validStatusForCmdReset))) { return SXM_E_INVAL; }
            break;
        default:
            return SXM_E_INVAL;
            break;
    }

    /* initialize with the expected SXI8 response to the dispatch */
    sxi8_external_init(SXI8_GENERIC_RESPONSE, SXI8_STATUS_MONITOR_ERROR_RESPONSE, SXI8_MSG_ID_INVALID, SXI8_MSG_ID_INVALID, SXI8_DISPATCH_DEFAULT_TIMEOUT);

    /* response data invalid until get module response to host dispatch */
    clear_valid_flag(&modResponseFlags, MOD_GENERIC_RESPONSE_VALID);
    clear_valid_flag(&modResponseFlags, MOD_STATUS_MONITOR_ERROR_RESPONSE_VALID);

    /* transmit the dispatch */
    return sxi8_external_exec(sxi8_prepare_dispatch(++curTid, SXI8_STATUS_MONITOR, command, statusMessage));
}

int sxm_sxi8_read_tuner_dispatch(void) {
    /* Is the SXI8 service started ? */
    if (sxm_sxi8_get_service() != SXM_SERVICE_OK) {
        return SXM_E_STATE;
    }

    /* initialize with the expected SXI8 response to the dispatch */
    sxi8_external_init(SXI8_READ_ADI_TUNER_DATA_RESPONSE, SXI8_READ_NXP_TUNER_DATA_RESPONSE, SXI8_READ_BDCM_TUNER_DATA_RESPONSE, SXI8_GENERIC_RESPONSE, SXI8_DISPATCH_DEFAULT_TIMEOUT);

    /* response data invalid until get module response to host dispatch */
    clear_valid_flag(&modResponseFlags, MOD_READ_ADI_TUNER_DATA_RESPONSE_VALID);
    clear_valid_flag(&modResponseFlags, MOD_READ_NXP_TUNER_DATA_RESPONSE_VALID);
    clear_valid_flag(&modResponseFlags, MOD_READ_BDCM_TUNER_DATA_RESPONSE_VALID);

    /* transmit the dispatch */
    return sxi8_external_exec(sxi8_prepare_dispatch(++curTid, SXI8_READ_TUNER_DATA, 0));
}

int sxm_sxi8_audio_select_dispatch(UINT8 cmd, UINT16 sid, UINT8 extCmd, UINT8 alrtId, UINT16 sfEvId, UINT8 tFreq, UINT8 tOpt, UINT16 mref, INT8 vAdj) {

    /* Is the SXI8 service started ? */
    if (sxm_sxi8_get_service() != SXM_SERVICE_OK) {
        return SXM_E_STATE;
    }
    /* check for valid command */
    if ((cmd > SXI8_AUDIO_SELECT_CMD_MAX) || (cmd == SXI8_AUDIO_SELECT_RESERVED2) || (cmd == SXI8_AUDIO_SELECT_CMD_RESERVED1) || (cmd == SXI8_AUDIO_SELECT_CMD_RESERVED0)) {
        return SXM_E_INVAL;
    }

    /* check for valid alert id */
    if ((cmd == SXI8_BEGIN_ALERT_PLAYBACK) && ((alrtId < SXI8_AUDSEL_ALERT_ID_MIN) || (alrtId > SXI8_AUDSEL_ALERT_ID_MAX))) {
        return SXM_E_INVAL;
    }
    /* check for valid tone freq */
    if ((cmd == SXI8_BEGIN_OR_CONTINUE_TONE_PLAYBACK) && ((tFreq < SXI8_TONE_FREQ_MIN) || (tFreq > SXI8_TONE_FREQ_MAX) || (tOpt > SXI8_TONE_OPTIONS_MAX))) {
        return SXM_E_INVAL;
    }
    /* check for valid volume adjust */
    if (((cmd == SXI8_BEGIN_ALERT_PLAYBACK) || (cmd == SXI8_BEGIN_OR_CONTINUE_TONE_PLAYBACK)) &&
        ((vAdj < SXI8_VOLUME_ADJ_MIN) || (vAdj > SXI8_VOLUME_ADJ_MAX))) {
        return SXM_E_INVAL;
    }
    /* check for valid sid */
    if (((sid < SXI8_SID_MIN) || (sid > SXI8_SID_MAX)) &&
        ((cmd == SXI8_BEGIN_SEQUENTIAL_PLAYBACK_TUNE_START) || (cmd == SXI8_BEGIN_SEQUENTIAL_PLAYBACK) || (cmd == SXI8_BEGIN_PLAYBACK_EXPOSED_TRACK))) {
        return SXM_E_INVAL;
    }

    /* initialize with the expected SXI8 response to the dispatch */
    sxi8_external_init(SXI8_GENERIC_RESPONSE, SXI8_AUDIO_SELECT_ERROR_RESPONSE, SXI8_MSG_ID_INVALID, SXI8_MSG_ID_INVALID, SXI8_DISPATCH_DEFAULT_TIMEOUT);

    /* response data invalid until get module response to host dispatch */
    clear_valid_flag(&modResponseFlags, MOD_GENERIC_RESPONSE_VALID);
    clear_valid_flag(&modResponseFlags, MOD_AUDIO_SELECT_ERROR_RESPONSE_VALID);

    /* transmit the dispatch */
    return sxi8_external_exec(sxi8_prepare_dispatch(++curTid, SXI8_AUDIO_SELECT, cmd, sid, extCmd, alrtId, sfEvId, tFreq, tOpt, mref, vAdj));
}

int sxm_sxi8_playback_control_dispatch(UINT8 control, INT16 timeOffset) {
/* Is the SXI8 service started ? */
    if (sxm_sxi8_get_service() != SXM_SERVICE_OK) {
        return SXM_E_STATE;
    }
    /* check for valid control */
    if (control > SXI8_PLAYBACK_CONTROL_MAX) {
        return SXM_E_INVAL;
    }

    /* initialize with the expected SXI8 response to the dispatch */
    sxi8_external_init(SXI8_GENERIC_RESPONSE, SXI8_PLAYBACK_CONTROL_ERROR_RESPONSE, SXI8_MSG_ID_INVALID, SXI8_MSG_ID_INVALID, SXI8_DISPATCH_DEFAULT_TIMEOUT);

    /* response data invalid until get module response to host dispatch */
    clear_valid_flag(&modResponseFlags, MOD_GENERIC_RESPONSE_VALID);
    clear_valid_flag(&modResponseFlags, MOD_PLAYBACK_CONTROL_ERROR_RESPONSE_VALID);

    /* transmit the dispatch */
    return sxi8_external_exec(sxi8_prepare_dispatch(++curTid, SXI8_PLAYBACK_CONTROL, control, timeOffset));
}

int sxm_sxi8_smart_favorite_configure_dispatch(UINT16 *sidList, UINT8 options) {
    /* Is the SXI8 service started ? */
    if (sxm_sxi8_get_service() != SXM_SERVICE_OK) {
        return SXM_E_STATE;
    }
    /* check for valid pointer */
    if (sidList == NULL) {
        return SXM_E_FAULT;
    }
    /* check reserved bits to make sure they are cleared */
    if ((options & OPTIONS_RESERVED_MASK) != 0) {
        return SXM_E_INVAL;
    }

    /* initialize with the expected SXI8 response to the dispatch */
    sxi8_external_init(SXI8_GENERIC_RESPONSE, SXI8_SMART_FAV_CONFIGURE_ERROR_RESPONSE, SXI8_MSG_ID_INVALID, SXI8_MSG_ID_INVALID, SXI8_DISPATCH_DEFAULT_TIMEOUT);

    /* response data invalid until get module response to host dispatch */
    clear_valid_flag(&modResponseFlags, MOD_GENERIC_RESPONSE_VALID);
    clear_valid_flag(&modResponseFlags, MOD_SMART_FAV_CONFIGURE_ERROR_RESPONSE_VALID);

    /* transmit the dispatch */
    return sxi8_external_exec(sxi8_prepare_dispatch(++curTid, SXI8_SMART_FAV_CONFIGURE, SXI8_SMART_FAV_SID_LIST_LEN, sidList, options));
}

int sxm_sxi8_sportsflash_configure_dispatch(UINT16 *sidList) {
    /* Is the SXI8 service started ? */
    if (sxm_sxi8_get_service() != SXM_SERVICE_OK) {
        return SXM_E_STATE;
    }
    /* check for valid pointer */
    if (sidList == NULL) {
        return SXM_E_FAULT;
    }

    /* initialize with the expected SXI8 response to the dispatch */
    sxi8_external_init(SXI8_GENERIC_RESPONSE, SXI8_SPORTS_FLASH_CONFIGURE_ERROR_RESPONSE, SXI8_MSG_ID_INVALID, SXI8_MSG_ID_INVALID, SXI8_DISPATCH_DEFAULT_TIMEOUT);

    /* response data invalid until get module response to host dispatch */
    clear_valid_flag(&modResponseFlags, MOD_GENERIC_RESPONSE_VALID);
    clear_valid_flag(&modResponseFlags, MOD_SMART_FAV_CONFIGURE_ERROR_RESPONSE_VALID);

    /* transmit the dispatch */
    return sxi8_external_exec(sxi8_prepare_dispatch(++curTid, SXI8_SPORTSFLASH_CONFIGURE, SXI8_SPORTS_FLASH_SID_LIST_LEN, sidList));
}


int sxm_sxi8_ca_diagnostic_mode_dispatch(UINT32 mode, UINT8 *diagAuthString) {
    /* Is the SXI8 service started ? */
    if (sxm_sxi8_get_service() != SXM_SERVICE_OK) {
        return SXM_E_STATE;
    }
    /* check for valid pointer */
    if (diagAuthString == NULL) {
        return SXM_E_FAULT;
    }
    /* mode values are kept secret so no validation */

    /* initialize with the expected SXI8 response to the dispatch */
    sxi8_external_init(SXI8_GENERIC_RESPONSE, SXI8_CA_DIAGNOSTIC_MODE_ERROR_RESPONSE, SXI8_MSG_ID_INVALID, SXI8_MSG_ID_INVALID, SXI8_DISPATCH_DEFAULT_TIMEOUT);

    /* response data invalid until get module response to host dispatch */
    clear_valid_flag(&modResponseFlags, MOD_GENERIC_RESPONSE_VALID);
    clear_valid_flag(&modResponseFlags, MOD_CA_DIAGNOSTIC_MODE_ERROR_RESPONSE_VALID);

    /* transmit the dispatch */
    return sxi8_external_exec(sxi8_prepare_dispatch(++curTid, SXI8_CA_DIAGNOSTIC_MODE, mode, SXI8_CA_DIAG_AUTH_STRING_LEN, diagAuthString));
}

int sxm_sxi8_alert_packet_dispatch(UINT8 alertId, UINT8 astatus, UINT8 packetId, UINT16 numOfBytes, UINT8 *pData, UINT32 adId) {
    UINT8 encoder;
    /* Is the SXI8 service started ? */
    if (sxm_sxi8_get_service() != SXM_SERVICE_OK) {
        return SXM_E_STATE;
    }
    /* check valid data pointer */
    if (pData == NULL) {
        return SXM_E_FAULT;
    }
    /* check tune mix channel */
    if ((alertId < SXI8_ALERTPACKET_ALERT_ID_MIN) || (alertId > SXI8_ALERTPACKET_ALERT_ID_MAX)) {
        return SXM_E_INVAL;
    }
    /* reserved should not be set */
    if (astatus & SXI8_ALERT_RESERVED_BIT_MASK) {
        return SXM_E_INVAL;
    }
    /* reserved should not be used */
    if ((adId == RESERVED_MOD_DEFINED_ADID1) ||
        (adId == RESERVED_MOD_DEFINED_ADID2)) {
        return SXM_E_INVAL;
    }

    /* valid encoded selected */
    encoder = (astatus & SXI8_ALERT_ENCODER_BIT_MASK) >> SXI8_ALERT_ENCODER_SHIFT;

    if ((encoder != SXI8_ALERT_ENCODER_HAWAII) && (encoder != SXI8_ALERT_ENCODER_AAC) && 
        (encoder != SXI8_ALERT_ENCODER_PAC) && (encoder != SXI8_ALERT_ENCODER_MPEG4)) {
        return SXM_E_INVAL;
    }
    /* valid encoded packet id */
    if ((astatus & SXI8_ALERT_FIRST_PACKET_BIT_MASK) && (packetId != 0)) {
        return SXM_E_INVAL;
    }
    /* validate byte count */
    if ((numOfBytes == 0) || (numOfBytes > SXI8_ALERT_PACKET_NUM_OF_BYTES_MAX)) {
        return SXM_E_INVAL;
    }
    /* valid number of bytes (first packet) */
    if ((astatus & SXI8_ALERT_FIRST_PACKET_BIT_MASK) && (numOfBytes < SXI8_ALERT_NUM_OF_BYTES_MIN)) {
        return SXM_E_INVAL;
    }
    /* valid number of bytes (not first or not last)*/
    if (!((astatus & SXI8_ALERT_FIRST_PACKET_BIT_MASK) || (astatus & SXI8_ALERT_LAST_PACKET_BIT_MASK)) &&
        (numOfBytes != SXI8_ALERT_PACKET_NUM_OF_BYTES_MAX)) {
        return SXM_E_INVAL;
    }
    /* initialize with the expected SXI8 response to the dispatch */
    sxi8_external_init(SXI8_GENERIC_RESPONSE, SXI8_ALERT_PACKET_ERROR_RESPONSE, SXI8_MSG_ID_INVALID, SXI8_MSG_ID_INVALID, SXI8_DISPATCH_DEFAULT_TIMEOUT);

    /* response data invalid until get module response to host dispatch */
    clear_valid_flag(&modResponseFlags, MOD_GENERIC_RESPONSE_VALID);
    clear_valid_flag(&modResponseFlags, MOD_ALERT_PACKET_ERROR_RESPONSE_VALID);

    /* Transmit the dispatch.
       1024 bytes must be always sent. */
    if (numOfBytes < SXI8_ALERT_PACKET_NUM_OF_BYTES_MAX) {

        memcpy(&alertMsgDataBuf[0], pData, numOfBytes);

        return sxi8_external_exec(sxi8_prepare_dispatch(++curTid, SXI8_ALERT_PACKET,
                                                        alertId, astatus, packetId,
                                                        numOfBytes,
                                                        SXI8_ALERT_PACKET_NUM_OF_BYTES_MAX,
                                                        &alertMsgDataBuf[0],
                                                        adId));
    }
    else {
        return sxi8_external_exec(sxi8_prepare_dispatch(++curTid, SXI8_ALERT_PACKET,
                                                        alertId, astatus, packetId,
                                                        numOfBytes,
                                                        SXI8_ALERT_PACKET_NUM_OF_BYTES_MAX,
                                                        pData,
                                                        adId));
    }
}

int sxm_sxi8_ad_control_dispatch(UINT8 addControl, UINT8 *pAlertList, UINT8 *pVolAdj) {
    UINT8 i;

    /* Is the SXI8 service started ? */
    if (sxm_sxi8_get_service() != SXM_SERVICE_OK) {
        return SXM_E_STATE;
    }
    /* check valid alert list and volume adjust pointers */
    if ((pAlertList == NULL) || (pVolAdj == NULL)) {
        return SXM_E_FAULT;
    }
    /* check valid addControl value */
    if ((addControl & AD_CONTROL_COMMAND_MASK) > AD_CONTROL_CMD_VALUE_MAX) {
        return SXM_E_INVAL;
    }
    /* check for valide pAlertList values */
    for (i = 0; i < ALERT_LIST_SIZE_MAX; i++) {
        if (((pAlertList[i] & ALERT_LIST_ENTRY_ALERT_ID_MASK) > ALERT_LIST_ALERT_ID_MAX) ||
            ((pAlertList[i] & ALERT_LIST_ENTRY_RESERVED_MASK) != 0)) {
            return SXM_E_INVAL;
        }
    }
    /* check for valide pVolAdj values */
    for (i = 0; i < VOL_ADJ_SIZE_MAX; i++) {
        if ((pVolAdj[i] > VOL_ADJ_MAX) ||
            (pVolAdj[i] < VOL_ADJ_MIN)) {
            return SXM_E_INVAL;
        }
    }
    /* initialize with the expected SXI8 response to the dispatch */
    sxi8_external_init(SXI8_GENERIC_RESPONSE, SXI8_AD_CONTROL_ERROR_RESPONSE, SXI8_MSG_ID_INVALID, SXI8_MSG_ID_INVALID, SXI8_DISPATCH_DEFAULT_TIMEOUT);

    /* response data invalid until get module response to host dispatch */
    clear_valid_flag(&modResponseFlags, MOD_GENERIC_RESPONSE_VALID);
    clear_valid_flag(&modResponseFlags, MOD_AD_CONTROL_ERROR_RESPONSE_VALID);

    /* transmit the dispatch */
    return sxi8_external_exec(sxi8_prepare_dispatch(++curTid, SXI8_AD_CONTROL, addControl, ALERT_LIST_SIZE_MAX, pAlertList, VOL_ADJ_SIZE_MAX, pVolAdj));
}


int sxm_sxi8_audio_volume_dispatch(INT8 volumeAdj) {
    /* Is the SXI8 service started ? */
    if (sxm_sxi8_get_service() != SXM_SERVICE_OK) {
        return SXM_E_STATE;
    }
    /* check volume adjust */
    if ((volumeAdj < SXI8_VOLUME_ADJUST_MIN) || (volumeAdj > SXI8_VOLUME_ADJUST_MAX)) {
        return SXM_E_INVAL;
    }

    /* initialize with the expected SXI8 response to the dispatch */
    sxi8_external_init(SXI8_GENERIC_RESPONSE, SXI8_AUDIO_VOLUME_ERROR_RESPONSE, SXI8_MSG_ID_INVALID, SXI8_MSG_ID_INVALID, SXI8_DISPATCH_DEFAULT_TIMEOUT);

    /* response data invalid until get module response to host dispatch */
    clear_valid_flag(&modResponseFlags, MOD_GENERIC_RESPONSE_VALID);
    clear_valid_flag(&modResponseFlags, MOD_AUDIO_VOLUME_ERROR_RESPONSE_VALID);

    /* transmit the dispatch */
    return sxi8_external_exec(sxi8_prepare_dispatch(++curTid, SXI8_AUDIO_VOLUME, volumeAdj));
}

int sxm_sxi8_audio_mute_dispatch(UINT8 mute) {
    /* Is the SXI8 service started ? */
    if (sxm_sxi8_get_service() != SXM_SERVICE_OK) {
        return SXM_E_STATE;
    }
    /* check volume adjust */
    if (mute > SXI8_MUTE_MAX) {
        return SXM_E_INVAL;
    }

    /* initialize with the expected SXI8 response to the dispatch */
    sxi8_external_init(SXI8_GENERIC_RESPONSE, SXI8_AUDIO_MUTE_ERROR_RESPONSE, SXI8_MSG_ID_INVALID, SXI8_MSG_ID_INVALID, SXI8_DISPATCH_DEFAULT_TIMEOUT);

    /* response data invalid until get module response to host dispatch */
    clear_valid_flag(&modResponseFlags, MOD_GENERIC_RESPONSE_VALID);
    clear_valid_flag(&modResponseFlags, MOD_AUDIO_MUTE_ERROR_RESPONSE_VALID);

    /* transmit the dispatch */
    return sxi8_external_exec(sxi8_prepare_dispatch(++curTid, SXI8_AUDIO_MUTE, mute));
}

int sxm_sxi8_audio_tone_dispatch(INT8 bassAdj, INT8 trebleAdj) {
    /* Is the SXI8 service started ? */
    if (sxm_sxi8_get_service() != SXM_SERVICE_OK) {
        return SXM_E_STATE;
    }
    /* check bass adjust */
    if ((bassAdj < SXI8_BASS_ADJ_MIN) || (bassAdj > SXI8_BASS_ADJ_MAX)) {
        return SXM_E_INVAL;
    }
    /* check treble adjust */
    if ((trebleAdj < SXI8_TREBLE_ADJ_MIN) || (trebleAdj > SXI8_TREBLE_ADJ_MAX)) {
        return SXM_E_INVAL;
    }

    /* initialize with the expected SXI8 response to the dispatch */
    sxi8_external_init(SXI8_GENERIC_RESPONSE, SXI8_AUDIO_TONE_ERROR_RESPONSE, SXI8_MSG_ID_INVALID, SXI8_MSG_ID_INVALID, SXI8_DISPATCH_DEFAULT_TIMEOUT);

    /* response data invalid until get module response to host dispatch */
    clear_valid_flag(&modResponseFlags, MOD_GENERIC_RESPONSE_VALID);
    clear_valid_flag(&modResponseFlags, MOD_AUDIO_TONE_ERROR_RESPONSE_VALID);

    /* transmit the dispatch */
    return sxi8_external_exec(sxi8_prepare_dispatch(++curTid, SXI8_AUDIO_TONE, bassAdj, trebleAdj));
}

int sxm_sxi8_equalizer_dispatch(INT8 *bandAdj) {
    int i;

    /* Is the SXI8 service started ? */
    if (sxm_sxi8_get_service() != SXM_SERVICE_OK) {
        return SXM_E_STATE;
    }
    /* check for valid pointer */
    if (bandAdj == NULL) {
        return SXM_E_FAULT;
    }
    /* check ranges for band adjustment */
    for (i = 0; i < SXI8_BAND_ADJUST_LEN; i++) {
        if ((bandAdj[i] < SXI8_BAND_ADJ_MIN) || (bandAdj[i] > SXI8_BAND_ADJ_MAX)) {
            return SXM_E_INVAL;
        }
    }

    /* initialize with the expected SXI8 response to the dispatch */
    sxi8_external_init(SXI8_GENERIC_RESPONSE, SXI8_AUDIO_EQUALIZER_ERROR_RESPONSE, SXI8_MSG_ID_INVALID, SXI8_MSG_ID_INVALID, SXI8_DISPATCH_DEFAULT_TIMEOUT);

    /* response data invalid until get module response to host dispatch */
    clear_valid_flag(&modResponseFlags, MOD_GENERIC_RESPONSE_VALID);
    clear_valid_flag(&modResponseFlags, MOD_AUDIO_EQUALIZER_ERROR_RESPONSE_VALID);

    /* transmit the dispatch */
    return sxi8_external_exec(sxi8_prepare_dispatch(++curTid, SXI8_AUDIO_EQUALIZER, SXI8_BAND_ADJUST_LEN, bandAdj));
}

int sxm_sxi8_fwu_start_dispatch(UINT32 numBinaryBytes, UINT8 control) {
    /* Is the SXI8 service started ? */
    if (sxm_sxi8_get_service() != SXM_SERVICE_OK) {
        return SXM_E_STATE;
    }

    if ((numBinaryBytes < FWU_BINARY_BYTES_MIN) || 
        (numBinaryBytes > FWU_BINARY_BYTES_MAX)) {
        return SXM_E_INVAL;
    }

    /* initialize with the expected SXI8 response to the dispatch */
    sxi8_external_init(SXI8_FWU_START_RESPONSE, SXI8_FWU_START_ERROR_RESPONSE, SXI8_GENERIC_RESPONSE, SXI8_MSG_ID_INVALID, SXI8_DISPATCH_DEFAULT_TIMEOUT);

    /* response data invalid until get module response to host dispatch */
    clear_valid_flag(&modResponseFlags, MOD_FWU_START_RESPONSE_VALID);
    clear_valid_flag(&modResponseFlags, MOD_FWU_START_ERROR_RESPONSE_VALID);

    /* transmit the dispatch */
    return sxi8_external_exec(sxi8_prepare_dispatch(++curTid, SXI8_FWU_START, numBinaryBytes, control));
}

int sxm_sxi8_fwu_packet_dispatch(UINT32 packetId, UINT8 *packetData) {
    /* Is the SXI8 service started ? */
    if (sxm_sxi8_get_service() != SXM_SERVICE_OK) {
        return SXM_E_STATE;
    }
    /* check for valid pointer */
    if (packetData == NULL) {
        return SXM_E_FAULT;
    }

    /* initialize with the expected SXI8 response to the dispatch */
    sxi8_external_init(SXI8_FWU_PACKET_RESPONSE, SXI8_FWU_PACKET_ERROR_RESPONSE, SXI8_GENERIC_RESPONSE, SXI8_MSG_ID_INVALID, SXI8_DISPATCH_DEFAULT_TIMEOUT);

    /* response data invalid until get module response to host dispatch */
    clear_valid_flag(&modResponseFlags, MOD_FWU_PACKET_RESPONSE_VALID);
    clear_valid_flag(&modResponseFlags, MOD_FWU_PACKET_ERROR_RESPONSE_VALID);

    /* transmit the dispatch */
    return sxi8_external_exec(sxi8_prepare_dispatch(++curTid, SXI8_FWU_PACKET, packetId, SXI8_FWU_PACKET_DATA_LEN, packetData));
}

int sxm_sxi8_data_service_monitor_dispatch(UINT16 dsi, UINT8 filterCtrl, UINT16 *dmi) {

    /* Is the SXI8 service started ? */
    if (sxm_sxi8_get_service() != SXM_SERVICE_OK) {
        return SXM_E_STATE;
    }

    /* check the DSI range */
    if (dsi > SXI8_DSI_CALLBACK_MAX_NUM)
        return SXM_E_INVAL;

    /* BIC data packets and DSMT data packets do not have filters DMI */
    if (((dsi == SXI8_DSI_BIC_DATA_PACKET_ENG_USE) || (dsi == SXI8_DSI_DSMT_DATA_PACKET_ENG_USE)) && (filterCtrl != 0))
        return SXM_E_INVAL;

    /* check filter control */
    if (filterCtrl & SXI8_FILTER_CONTROL_ENABLE_MASK) {
        /* enabled */
        if ((filterCtrl & (~SXI8_FILTER_CONTROL_ENABLE_MASK)) > SXI8_NUM_OF_DMI_MAX) {
            return SXM_E_INVAL;
        }
    } else {
        if (filterCtrl != 0) {
            return SXM_E_INVAL;
        }
    }

    /* check for valid pointer, empty list is valid if number of DMI = 0 */
    if (((filterCtrl & (~SXI8_FILTER_CONTROL_ENABLE_MASK)) != 0) && (dmi == NULL)) {
        return SXM_E_FAULT;
    }

    /* initialize with the expected SXI8 response to the dispatch */
    sxi8_external_init(SXI8_GENERIC_RESPONSE, SXI8_DATA_SERVICE_MONITOR_ERROR_RESPONSE, SXI8_MSG_ID_INVALID, SXI8_MSG_ID_INVALID, SXI8_DISPATCH_DEFAULT_TIMEOUT);

    /* response data invalid until get module response to host dispatch */
    clear_valid_flag(&modResponseFlags, MOD_GENERIC_RESPONSE_VALID);
    clear_valid_flag(&modResponseFlags, MOD_DATA_SERVICE_MONITOR_ERROR_RESPONSE_VALID);

    /* transmit the dispatch */
    return sxi8_external_exec(sxi8_prepare_dispatch(++curTid, SXI8_DATA_SERVICE_MONITOR, dsi, filterCtrl, (filterCtrl & (~SXI8_FILTER_CONTROL_ENABLE_MASK)), dmi));
}

int sxm_sxi8_printf_dispatch(UINT8 *debugText) {
    /* Is the SXI8 service started ? */
    if (sxm_sxi8_get_service() != SXM_SERVICE_OK) {
        return SXM_E_STATE;
    }
    /* check for valid pointer */
    if (debugText == NULL) {
        return SXM_E_FAULT;
    }
    /* initialize with the expected SXI8 response to the dispatch */
    sxi8_external_init(SXI8_GENERIC_RESPONSE, SXI8_MSG_ID_INVALID, SXI8_MSG_ID_INVALID, SXI8_MSG_ID_INVALID, SXI8_PRINTF_TIMEOUT);

    /* transmit the dispatch */
    return sxi8_external_exec_no_resp(sxi8_prepare_dispatch_no_resp(++curTid, SXI8_PRINTF, SXI8_DEBUG_TXT_LEN, debugText));
}

int sxm_sxi8_authorization_diag_pellet_dispatch(UINT8 *authString) {
    /* Is the SXI8 service started ? */
    if (sxm_sxi8_get_service() != SXM_SERVICE_OK) {
        return SXM_E_STATE;
    }
    /* check for valid pointer */
    if (authString == NULL) {
        return SXM_E_FAULT;
    }
    /* initialize with the expected SXI8 response to the dispatch */
    sxi8_external_init(SXI8_AUTH_DIAG_PELLET_RESPONSE, SXI8_AUTH_DIAG_PELLET_ERROR_RESPONSE, SXI8_GENERIC_RESPONSE, SXI8_MSG_ID_INVALID, SXI8_DISPATCH_DEFAULT_TIMEOUT);


    /* response data invalid until get module response to host dispatch */
    clear_valid_flag(&modResponseFlags, MOD_AUTHORIZATON_DIAG_PELLET_RESPONSE_VALID);
    clear_valid_flag(&modResponseFlags, MOD_AUTHORIZATON_DIAG_PELLET_ERROR_RESPONSE_VALID);

    /* transmit the dispatch */
    return sxi8_external_exec(sxi8_prepare_dispatch(++curTid, SXI8_AUTH_DIAG_PELLET, SXI8_AUTH_STRING_LEN, authString));
}

int sxm_sxi8_set_production_data_dispatch(UINT8 *ivsmid, UINT8 *productionData) {
    /* Is the SXI8 service started ? */
    if (sxm_sxi8_get_service() != SXM_SERVICE_OK) {
        return SXM_E_STATE;
    }
    /* check for valid pointer */
    if ((ivsmid == NULL) || (productionData == NULL)) {
        return SXM_E_FAULT;
    }

    /* initialize with the expected SXI8 response to the dispatch */
    sxi8_external_init(SXI8_GENERIC_RESPONSE, SXI8_SET_PRODUCTON_DATA_ERROR_RESPONSE, SXI8_MSG_ID_INVALID, SXI8_MSG_ID_INVALID, SXI8_SET_PRODUCTION_DATA_DISPATCH_TIMEOUT);

    /* response data invalid until get module response to host dispatch */
    clear_valid_flag(&modResponseFlags, MOD_GENERIC_RESPONSE_VALID);
    clear_valid_flag(&modResponseFlags, MOD_SET_PRODUCTION_DATA_ERROR_RESPONSE_VALID);

    /* transmit the dispatch */
    return sxi8_external_exec(sxi8_prepare_dispatch(++curTid, SXI8_SET_PRODUCTION_DATA, SXI8_IVSMID_PRODUCTION_LEN, ivsmid, SXI8_PRODUCTION_DATA_LEN, productionData));
}

int sxm_sxi8_set_service_data_dispatch(UINT8 *ivsmid, UINT8 *serviceData) {
    /* Is the SXI8 service started ? */
    if (sxm_sxi8_get_service() != SXM_SERVICE_OK) {
        return SXM_E_STATE;
    }
    /* check for valid pointer */
    if ((ivsmid == NULL) || (serviceData == NULL)) {
        return SXM_E_FAULT;
    }

    /* initialize with the expected SXI8 response to the dispatch */
    sxi8_external_init(SXI8_GENERIC_RESPONSE, SXI8_SET_SERVICE_DATA_ERROR_RESPONSE, SXI8_MSG_ID_INVALID, SXI8_MSG_ID_INVALID, SXI8_SET_SERVICE_DATA_DISPATCH_TIMEOUT);

    /* response data invalid until get module response to host dispatch */
    clear_valid_flag(&modResponseFlags, MOD_GENERIC_RESPONSE_VALID);
    clear_valid_flag(&modResponseFlags, MOD_SET_SERVICE_DATA_ERROR_RESPONSE_VALID);

    /* transmit the dispatch */
    return sxi8_external_exec(sxi8_prepare_dispatch(++curTid, SXI8_SET_SERVICE_DATA, SXI8_IVSMID_SERVICE_LEN, ivsmid, SXI8_SERVICE_DATA_LEN, serviceData));
}

int sxm_sxi8_get_service_data_dispatch(void) {
    /* Is the SXI8 service started ? */
    if (sxm_sxi8_get_service() != SXM_SERVICE_OK) {
        return SXM_E_STATE;
    }

    /* initialize with the expected SXI8 response to the dispatch */
    sxi8_external_init(SXI8_GET_SERVICE_DATA_RESPONSE, SXI8_MSG_ID_INVALID, SXI8_GENERIC_RESPONSE,  SXI8_MSG_ID_INVALID, SXI8_DISPATCH_DEFAULT_TIMEOUT);

    /* response data invalid until get module response to host dispatch */
    clear_valid_flag(&modResponseFlags, MOD_GET_SERVICE_DATA_RESPONSE_VALID);

    /* transmit the dispatch */
    return sxi8_external_exec(sxi8_prepare_dispatch(++curTid, SXI8_GET_SERVICE_DATA));
}

int sxm_sxi8_write_memory_dispatch(UINT8 *ivsmid, UINT32 address, UINT32 data) {

    /* Is the SXI8 service started ? */
    if (sxm_sxi8_get_service() != SXM_SERVICE_OK) {
        return SXM_E_STATE;
    }
    /* check for valid pointer */
    if (ivsmid == NULL) {
        return SXM_E_FAULT;
    }

    /* check for valid address */
    if ((address < SXI8_WRITE_MEM_ADDRESS_MIN) || (address > SXI8_WRITE_MEM_ADDRESS_MAX))
        return SXM_E_INVAL;

    /* initialize with the expected SXI8 response to the dispatch */
    sxi8_external_init(SXI8_GENERIC_RESPONSE, SXI8_WRITE_MEMORY_ERROR_RESPONSE, SXI8_MSG_ID_INVALID, SXI8_MSG_ID_INVALID, SXI8_DISPATCH_DEFAULT_TIMEOUT);

    /* response data invalid until get module response to host dispatch */
    clear_valid_flag(&modResponseFlags, MOD_GENERIC_RESPONSE_VALID);
    clear_valid_flag(&modResponseFlags, MOD_WRITE_MEMORY_ERROR_RESPONSE_VALID);

    /* transmit the dispatch */
    return sxi8_external_exec(sxi8_prepare_dispatch(++curTid, SXI8_WRITE_MEMORY_DATA, SXI8_IVSMID_SERVICE_LEN, ivsmid, address, data));

}

int sxm_sxi8_write_serial_flash_dispatch(UINT8 *ivsmid, UINT8 cmd, UINT32 address, UINT8 nData, UINT8 *pData) {

    UINT8 flashWriteData[SXI8_WRITE_SERIAL_FLASH_MAX_DATA];
    int i;
    /* Is the SXI8 service started ? */
    if (sxm_sxi8_get_service() != SXM_SERVICE_OK) {
        return SXM_E_STATE;
    }

    /* check for valid pointer */
    if (ivsmid == NULL) {
        return SXM_E_FAULT;
    }

    if (pData == NULL) {
        return SXM_E_FAULT;
    }

    /* check for valid command */
    if ((cmd != SXI8_WRITE_SERIAL_FLASH_NO_ERASE_CMD) && (cmd != SXI8_WRITE_SERIAL_FLASE_ERASE_CMD)) {
        return SXM_E_INVAL;
    }

    /* check for valid number of data  */
    if ((nData < SXI8_WRITE_SERIAL_FLASH_MIN_DATA) || (nData > SXI8_WRITE_SERIAL_FLASH_MAX_DATA)) {
        return SXM_E_INVAL;
    }

    /* set up write data */
    for (i = 0; i < nData; i++) {
        flashWriteData[i] = pData[i];
    }
    /* zero out unused bytes */
    while (i < SXI8_WRITE_SERIAL_FLASH_MAX_DATA) {
        flashWriteData[i++] = 0;
    }

    /* initialize with the expected SXI8 response to the dispatch */
    sxi8_external_init(SXI8_GENERIC_RESPONSE, SXI8_WRITE_SERIAL_FLASH_ERROR_RESPONSE, SXI8_MSG_ID_INVALID, SXI8_MSG_ID_INVALID, SXI8_DISPATCH_DEFAULT_TIMEOUT);

    /* response data invalid until get module response to host dispatch */
    clear_valid_flag(&modResponseFlags, MOD_GENERIC_RESPONSE_VALID);
    clear_valid_flag(&modResponseFlags, MOD_WRITE_SERIAL_FLASH_ERROR_RESPONSE_VALID);

    /* transmit the dispatch */
    return sxi8_external_exec(sxi8_prepare_dispatch(++curTid, SXI8_WRITE_SERIAL_FLASH_DATA, SXI8_IVSMID_SERVICE_LEN, ivsmid, cmd, address, nData, SXI8_WRITE_SERIAL_FLASH_MAX_DATA, flashWriteData));
}

int sxm_sxi8_read_memory_dispatch(UINT32 address) {

    /* Is the SXI8 service started ? */
    if (sxm_sxi8_get_service() != SXM_SERVICE_OK) {
        return SXM_E_STATE;
    }

    /* check for valid address */
    if (address > SXI8_READ_MEM_ADDRESS_MAX)
        return SXM_E_INVAL;

    /* initialize with the expected SXI8 response to the dispatch */
    sxi8_external_init(SXI8_READ_MEMORY_RESPONSE, SXI8_MSG_ID_INVALID, SXI8_GENERIC_RESPONSE, SXI8_MSG_ID_INVALID, SXI8_DISPATCH_DEFAULT_TIMEOUT);

    /* response data invalid until get module response to host dispatch */
    clear_valid_flag(&modResponseFlags, MOD_READ_MEMORY_RESPONSE_VALID);

    /* transmit the dispatch */
    return sxi8_external_exec(sxi8_prepare_dispatch(++curTid, SXI8_READ_MEMORY_DATA, address));
}

int sxm_sxi8_read_serial_flash_dispatch(UINT32 address, UINT8 nData) {

    /* Is the SXI8 service started ? */
    if (sxm_sxi8_get_service() != SXM_SERVICE_OK) {
        return SXM_E_STATE;
    }

    /* check for valid address */
    if ((nData < SXI8_READ_SERIAL_FLASH_MIN_DATA) || (nData > SXI8_READ_SERIAL_FLASH_MAX_DATA)) {
        return SXM_E_INVAL;
    }

    /* initialize with the expected SXI8 response to the dispatch */
    sxi8_external_init(SXI8_READ_SERIAL_FLASH_RESPONSE, SXI8_MSG_ID_INVALID, SXI8_GENERIC_RESPONSE, SXI8_MSG_ID_INVALID, SXI8_DISPATCH_DEFAULT_TIMEOUT);

    /* response data invalid until get module response to host dispatch */
    clear_valid_flag(&modResponseFlags, MOD_READ_SERIAL_FLASH_RESPONSE_VALID);

    /* transmit the dispatch */
    return sxi8_external_exec(sxi8_prepare_dispatch(++curTid, SXI8_READ_SERIAL_FLASH_DATA, address, nData));
}

int sxm_sxi8_write_adi_tuner_data_dispatch(Sxi8WriteAdiTunerDataDispatch *pDispatchData) {
    UINT8 *pByteBuff;
    UINT8 byteCnt = 0;
    SXMResultCode rc;

    /* Is the SXI8 service started ? */
    if (sxm_sxi8_get_service() != SXM_SERVICE_OK) {
        return SXM_E_STATE;
    }

    if (pDispatchData == NULL) {
        return SXM_E_FAULT;
    }

    if ((pDispatchData->trackingOnOff != TURN_TRACKING_OFF) &&
        (pDispatchData->trackingOnOff != TURN_TRACKING_ON)) {
        return SXM_E_INVAL;
    }

    /* create temp buffer */
    if ((pByteBuff = (UINT8 *)sxe_malloc(sizeof(Sxi8WriteAdiTunerDataDispatch))) == NULL) {
        return SXM_E_NOMEM;
    }

    /* build byte buffer */
    sxm_build_adi_audio_tuner_data_dispatch_buff(pDispatchData, pByteBuff, &byteCnt);

    /* initialize with the expected SXI8 response to the dispatch */
    sxi8_external_init(SXI8_GENERIC_RESPONSE, SXI8_WRITE_TUNER_DATA_ERROR_RESPONSE, SXI8_MSG_ID_INVALID, SXI8_MSG_ID_INVALID, SXI8_DISPATCH_DEFAULT_TIMEOUT);

    /* response data invalid until get module response to host dispatch */
    clear_valid_flag(&modResponseFlags, MOD_GENERIC_RESPONSE_VALID);
    clear_valid_flag(&modResponseFlags, MOD_WRITE_TUNER_DATA_ERROR_RESPONSE_VALID);

    /* transmit the dispatch */
    rc = sxi8_external_exec(sxi8_prepare_dispatch(++curTid, SXI8_WRITE_ADI_TUNER, byteCnt, pByteBuff));

    /* free temp buffer */
    sxe_free(pByteBuff);

    return rc;
}

int sxm_sxi8_write_nxp_tuner_data_dispatch(Sxi8WriteNxpTunerDataDispatch *pDispatchData) {
    UINT8 *pByteBuff;
    UINT8 byteCnt = 0;
    SXMResultCode rc;

    /* Is the SXI8 service started ? */
    if (sxm_sxi8_get_service() != SXM_SERVICE_OK) {
        return SXM_E_STATE;
    }

    if (pDispatchData == NULL) {
        return SXM_E_FAULT;
    }

    /* create temp buffer */
    if ((pByteBuff = (UINT8 *)sxe_malloc(sizeof(Sxi8WriteNxpTunerDataDispatch))) == NULL) {
        return SXM_E_NOMEM;
    }

    /* build byte buffer */
    sxm_build_nxp_audio_tuner_data_dispatch_buff(pDispatchData, pByteBuff, &byteCnt);

    /* initialize with the expected SXI8 response to the dispatch */
    sxi8_external_init(SXI8_GENERIC_RESPONSE, SXI8_WRITE_TUNER_DATA_ERROR_RESPONSE, SXI8_MSG_ID_INVALID, SXI8_MSG_ID_INVALID, SXI8_DISPATCH_DEFAULT_TIMEOUT);

    /* response data invalid until get module response to host dispatch */
    clear_valid_flag(&modResponseFlags, MOD_GENERIC_RESPONSE_VALID);
    clear_valid_flag(&modResponseFlags, MOD_WRITE_TUNER_DATA_ERROR_RESPONSE_VALID);

    /* transmit the dispatch */
    rc = sxi8_external_exec(sxi8_prepare_dispatch(++curTid, SXI8_WRITE_NXP_TUNER, byteCnt, pByteBuff));

    /* free temp buffer */
    sxe_free(pByteBuff);

    return rc;
}

int sxm_sxi8_write_bdcm_tuner_data_dispatch(Sxi8WriteBdcmTunerDataDispatch *pDispatchData) {
    UINT8 *pByteBuff;
    UINT8 byteCnt = 0;
    SXMResultCode rc;

    /* Is the SXI8 service started ? */
    if (sxm_sxi8_get_service() != SXM_SERVICE_OK) {
        return SXM_E_STATE;
    }

    if (pDispatchData == NULL) {
        return SXM_E_FAULT;
    }

    /* create temp buffer */
    if ((pByteBuff = (UINT8 *)sxe_malloc(sizeof(Sxi8WriteBdcmTunerDataDispatch))) == NULL) {
        return SXM_E_NOMEM;
    }

    /* build byte buffer */
    sxm_build_bdcm_audio_tuner_data_dispatch_buff(pDispatchData, pByteBuff, &byteCnt);

    /* initialize with the expected SXI8 response to the dispatch */
    sxi8_external_init(SXI8_GENERIC_RESPONSE, SXI8_WRITE_TUNER_DATA_ERROR_RESPONSE, SXI8_MSG_ID_INVALID, SXI8_MSG_ID_INVALID, SXI8_DISPATCH_DEFAULT_TIMEOUT);

    /* response data invalid until get module response to host dispatch */
    clear_valid_flag(&modResponseFlags, MOD_GENERIC_RESPONSE_VALID);
    clear_valid_flag(&modResponseFlags, MOD_WRITE_TUNER_DATA_ERROR_RESPONSE_VALID);

    /* transmit the dispatch */
    rc = sxi8_external_exec(sxi8_prepare_dispatch(++curTid, SXI8_WRITE_BDCM_TUNER, byteCnt, pByteBuff));

    /* free temp buffer */
    sxe_free(pByteBuff);

    return rc;
}



static void sxm_build_adi_audio_tuner_data_dispatch_buff(Sxi8WriteAdiTunerDataDispatch *pDispatchData, UINT8 *pBuff, UINT8 *pByteCount) {
    int j;
    ADD_TO_BUFF_8(pBuff, pByteCount, pDispatchData->gainMode);
    ADD_TO_BUFF_8(pBuff, pByteCount, pDispatchData->enableFreeze);
    ADD_TO_BUFF_8(pBuff, pByteCount, pDispatchData->forceGainIndex);
    ADD_TO_BUFF_8(pBuff, pByteCount, pDispatchData->forceGainLpfIndex);
    ADD_TO_BUFF_8(pBuff, pByteCount, pDispatchData->maxGainIndex);
    ADD_TO_BUFF_16(pBuff, pByteCount, pDispatchData->EULThld);
    ADD_TO_BUFF_16(pBuff, pByteCount, pDispatchData->ULThld);
    ADD_TO_BUFF_16(pBuff, pByteCount, pDispatchData->LLThld);
    ADD_TO_BUFF_16(pBuff, pByteCount, pDispatchData->ELLThld);
    ADD_TO_BUFF_8(pBuff, pByteCount, pDispatchData->decayGainStep);
    ADD_TO_BUFF_8(pBuff, pByteCount, pDispatchData->attackGainStep);
    ADD_TO_BUFF_8(pBuff, pByteCount, pDispatchData->speedupDecayGainStep);
    ADD_TO_BUFF_8(pBuff, pByteCount, pDispatchData->speedupAttackGainStep);
    ADD_TO_BUFF_8(pBuff, pByteCount, pDispatchData->overloadGainStep);
    ADD_TO_BUFF_8(pBuff, pByteCount, pDispatchData->underloadGainStep);
    ADD_TO_BUFF_8(pBuff, pByteCount, pDispatchData->ADCResetGainStep);
    ADD_TO_BUFF_16(pBuff, pByteCount, pDispatchData->attackInterval);
    ADD_TO_BUFF_8(pBuff, pByteCount, pDispatchData->decayIntervalCount);
    ADD_TO_BUFF_16(pBuff, pByteCount, pDispatchData->speedupAttackInterval);
    ADD_TO_BUFF_16(pBuff, pByteCount, pDispatchData->speedupDecayInterval);
    ADD_TO_BUFF_8(pBuff, pByteCount, pDispatchData->satSignalGainIndex);
    ADD_TO_BUFF_16(pBuff, pByteCount, pDispatchData->blockerInPowerThreshold);
    ADD_TO_BUFF_8(pBuff, pByteCount, pDispatchData->enableBlockerInPowerThreshold);
    ADD_TO_BUFF_32(pBuff, pByteCount, pDispatchData->blockerInRatioThreshold);
    ADD_TO_BUFF_32(pBuff, pByteCount, pDispatchData->blockerOutRatioThreshold);
    ADD_TO_BUFF_16(pBuff, pByteCount, pDispatchData->lockerOutPowerThreshold);
    ADD_TO_BUFF_16(pBuff, pByteCount, pDispatchData->blockerAGCOverloadThreshold);
    ADD_TO_BUFF_8(pBuff, pByteCount, pDispatchData->enableBlockerAGCOverloadThreshold);
    ADD_TO_BUFF_16(pBuff, pByteCount, pDispatchData->blockerAGCUnderloadThreshold);
    ADD_TO_BUFF_16(pBuff, pByteCount, pDispatchData->blockerOutFIFORatioThreshold);
    ADD_TO_BUFF_16(pBuff, pByteCount, pDispatchData->blockerOutLowSignalThreshold);
    ADD_TO_BUFF_8(pBuff, pByteCount, pDispatchData->dec1OverloadThreshold);
    ADD_TO_BUFF_8(pBuff, pByteCount, pDispatchData->analogPeakDetUpperLimit);
    ADD_TO_BUFF_8(pBuff, pByteCount, pDispatchData->analogPeakDetLowLimit);
    ADD_TO_BUFF_8(pBuff, pByteCount, pDispatchData->enableBlockerOutGainChange);
    ADD_TO_BUFF_8(pBuff, pByteCount, pDispatchData->enableBlockerAGCUnderload);
    ADD_TO_BUFF_8(pBuff, pByteCount, pDispatchData->blockerInternal);
    ADD_TO_BUFF_8(pBuff, pByteCount, pDispatchData->blockerTimer);
    ADD_TO_BUFF_8(pBuff, pByteCount, pDispatchData->slewInterval);
    ADD_TO_BUFF_8(pBuff, pByteCount, pDispatchData->slewAdjustControl);
    ADD_TO_BUFF_8(pBuff, pByteCount, pDispatchData->slewMinGainIndex);
    ADD_TO_BUFF_8(pBuff, pByteCount, pDispatchData->enableAnalogPeakDetector);
    ADD_TO_BUFF_8(pBuff, pByteCount, pDispatchData->enableDec1Overload);
    ADD_TO_BUFF_8(pBuff, pByteCount, pDispatchData->enableLNATempGainCorrection);
    ADD_TO_BUFF_8(pBuff, pByteCount, pDispatchData->serializerLanesEnabled);
    ADD_TO_BUFF_8(pBuff, pByteCount, pDispatchData->framerEnabled);
    ADD_TO_BUFF_8(pBuff, pByteCount, pDispatchData->JTXEnabled);
    ADD_TO_BUFF_8(pBuff, pByteCount, pDispatchData->scramblerEnabled);
    ADD_TO_BUFF_8(pBuff, pByteCount, pDispatchData->serializerAmplitude);
    ADD_TO_BUFF_8(pBuff, pByteCount, pDispatchData->serializerEmphasis);
    ADD_TO_BUFF_8(pBuff, pByteCount, pDispatchData->invertLanePolarity);
    ADD_TO_BUFF_8(pBuff, pByteCount, pDispatchData->enable14Bit);
    ADD_TO_BUFF_8(pBuff, pByteCount, pDispatchData->bypass8b10b);
    ADD_TO_BUFF_8(pBuff, pByteCount, pDispatchData->invertData);
    ADD_TO_BUFF_8(pBuff, pByteCount, pDispatchData->PRBSSelect);
    ADD_ARRAY_TO_BUFF_32(pBuff, pByteCount, pDispatchData->chipUsrPat);
    ADD_ARRAY_TO_BUFF_8(pBuff, pByteCount, pDispatchData->testUsrPat);
    ADD_TO_BUFF_8(pBuff, pByteCount, pDispatchData->coefAdjPowerMin);
    ADD_TO_BUFF_8(pBuff, pByteCount, pDispatchData->loadCorrectionOnOverload);
    ADD_TO_BUFF_8(pBuff, pByteCount, pDispatchData->loadCorrectionOnRSSIDone);
    ADD_TO_BUFF_8(pBuff, pByteCount, pDispatchData->loadCorrectionOnGainChange);
    for (j = 0; j < TRAINING_ENTRY_COUNT; j++) {
        ADD_TO_BUFF_8(pBuff, pByteCount, pDispatchData->TrainingEntry[j].loopGainExp);
        ADD_TO_BUFF_8(pBuff, pByteCount, pDispatchData->TrainingEntry[j].numSamplesToAverage);
        ADD_TO_BUFF_8(pBuff, pByteCount, pDispatchData->TrainingEntry[j].goFasterLoopGainStep);
        ADD_TO_BUFF_8(pBuff, pByteCount, pDispatchData->TrainingEntry[j].goSlowerLoopGainStep);
        ADD_TO_BUFF_16(pBuff, pByteCount, pDispatchData->TrainingEntry[j].settlingTime);
        ADD_TO_BUFF_8(pBuff, pByteCount, pDispatchData->TrainingEntry[j].allowTableSave);
    }
    ADD_TO_BUFF_8(pBuff, pByteCount, pDispatchData->trkOnAGCMaxGain);
    ADD_TO_BUFF_8(pBuff, pByteCount, pDispatchData->trkOnAGCNoiseLimitedThreshold);
    ADD_TO_BUFF_8(pBuff, pByteCount, pDispatchData->trkOnAGCDecayIntervalCount);
    ADD_TO_BUFF_8(pBuff, pByteCount, pDispatchData->trkOnAGCUnderloadGainStep);
    ADD_TO_BUFF_16(pBuff, pByteCount, pDispatchData->trkOnAGCThresholdEUL);
    ADD_TO_BUFF_16(pBuff, pByteCount, pDispatchData->trkOnAGCThresholdUL);
    ADD_TO_BUFF_16(pBuff, pByteCount, pDispatchData->trkOnAGCThresholdLL);
    ADD_TO_BUFF_16(pBuff, pByteCount, pDispatchData->trkOnAGCThresholdELL);
    ADD_TO_BUFF_8(pBuff, pByteCount, pDispatchData->trkOnEnableAGCFreeze);
    ADD_TO_BUFF_8(pBuff, pByteCount, pDispatchData->trkOnEnableAGCBlockerOutGainChange);
    ADD_TO_BUFF_8(pBuff, pByteCount, pDispatchData->enableAntenna);
    ADD_TO_BUFF_8(pBuff, pByteCount, pDispatchData->currentLimit);
    ADD_TO_BUFF_8(pBuff, pByteCount, pDispatchData->detectionThreshold);
    ADD_TO_BUFF_8(pBuff, pByteCount, pDispatchData->enableFoldback);
    ADD_TO_BUFF_8(pBuff, pByteCount, pDispatchData->enableFoldbackHalfThreshold);
    ADD_TO_BUFF_16(pBuff, pByteCount, pDispatchData->LDOEnableWord);
    ADD_TO_BUFF_32(pBuff, pByteCount, pDispatchData->RFPLLFrequency);
    ADD_TO_BUFF_8(pBuff, pByteCount, pDispatchData->AGCTrackGainMode);
    ADD_TO_BUFF_8(pBuff, pByteCount, pDispatchData->chipTestMode);
    ADD_TO_BUFF_8(pBuff, pByteCount, pDispatchData->trackingOnOff);
    ADD_TO_BUFF_8(pBuff, pByteCount, pDispatchData->SXMJTXMode);
}

static void sxm_build_nxp_audio_tuner_data_dispatch_buff(Sxi8WriteNxpTunerDataDispatch *pDispatchData, UINT8 *pBuff, UINT8 *pByteCount) {
    ADD_TO_BUFF_8(pBuff, pByteCount, pDispatchData->FreezeAGCAll);
    ADD_TO_BUFF_8(pBuff, pByteCount, pDispatchData->FreezeRFAGC);
    ADD_TO_BUFF_8(pBuff, pByteCount, pDispatchData->RFAGCForceGain);
    ADD_TO_BUFF_8(pBuff, pByteCount, pDispatchData->RFAGCMaxGain);
    ADD_TO_BUFF_8(pBuff, pByteCount, pDispatchData->RFAGCFastThreshold);
    ADD_TO_BUFF_8(pBuff, pByteCount, pDispatchData->RFAGCHighThreshold);
    ADD_TO_BUFF_8(pBuff, pByteCount, pDispatchData->RFAGCLowThreshold);
    ADD_TO_BUFF_32(pBuff, pByteCount, pDispatchData->RFAGCDecULWindow);
    ADD_TO_BUFF_32(pBuff, pByteCount, pDispatchData->RFAGCAttOLWindow);
    ADD_TO_BUFF_32(pBuff, pByteCount, pDispatchData->RFAGCFastAttOLWindow);
    ADD_TO_BUFF_32(pBuff, pByteCount, pDispatchData->RFAGCDecULEventRef);
    ADD_TO_BUFF_32(pBuff, pByteCount, pDispatchData->RFAGCAttOLEventRef);
    ADD_ARRAY_TO_BUFF_32(pBuff, pByteCount, pDispatchData->RFAGCFastAttOLEventRef);
    ADD_TO_BUFF_8(pBuff, pByteCount, pDispatchData->RFAGCAttWinMode);
    ADD_TO_BUFF_8(pBuff, pByteCount, pDispatchData->RFAGCFastAttWinMode);
    ADD_TO_BUFF_8(pBuff, pByteCount, pDispatchData->SBand_rs_rf_point);
    ADD_ARRAY_TO_BUFF_8(pBuff, pByteCount, pDispatchData->RFAGCFastAttStepSize);
    ADD_TO_BUFF_8(pBuff, pByteCount, pDispatchData->RFAGCFastAttIgnoreFirst);
    ADD_TO_BUFF_8(pBuff, pByteCount, pDispatchData->RFAGCFastAttIgnoreLow);
    ADD_TO_BUFF_8(pBuff, pByteCount, pDispatchData->FreezeIFAGC);
    ADD_TO_BUFF_8(pBuff, pByteCount, pDispatchData->IFAGCForceGain);
    ADD_TO_BUFF_8(pBuff, pByteCount, pDispatchData->IFAGCMaxGain);
    ADD_TO_BUFF_8(pBuff, pByteCount, pDispatchData->IFAGCFastThreshold);
    ADD_TO_BUFF_8(pBuff, pByteCount, pDispatchData->IFAGCHighThreshold);
    ADD_TO_BUFF_8(pBuff, pByteCount, pDispatchData->IFAGCLowThreshold);
    ADD_TO_BUFF_32(pBuff, pByteCount, pDispatchData->IFAGCDecULWindow);
    ADD_TO_BUFF_32(pBuff, pByteCount, pDispatchData->IFAGCAttOLWindow);
    ADD_TO_BUFF_32(pBuff, pByteCount, pDispatchData->IFAGCFastAttOLWindow);
    ADD_TO_BUFF_32(pBuff, pByteCount, pDispatchData->IFAGCDecULEventRef);
    ADD_TO_BUFF_32(pBuff, pByteCount, pDispatchData->IFAGCAttOLEventRef);
    ADD_ARRAY_TO_BUFF_32(pBuff, pByteCount, pDispatchData->IFAGCFastAttOLEventRef);
    ADD_TO_BUFF_8(pBuff, pByteCount, pDispatchData->IFAGCAttWinMode);
    ADD_TO_BUFF_8(pBuff, pByteCount, pDispatchData->IFAGCFastAttWinMode);
    ADD_TO_BUFF_8(pBuff, pByteCount, pDispatchData->SBand_rfb_f_point);
    ADD_ARRAY_TO_BUFF_8(pBuff, pByteCount, pDispatchData->IFAGCFastAttStepSize);
    ADD_TO_BUFF_8(pBuff, pByteCount, pDispatchData->IFAGCFastAttIgnoreFirst);
    ADD_TO_BUFF_8(pBuff, pByteCount, pDispatchData->FAGCFastAttIgnoreLow);
    ADD_TO_BUFF_8(pBuff, pByteCount, pDispatchData->if_agc_1dB_comp_off);
    ADD_TO_BUFF_8(pBuff, pByteCount, pDispatchData->FastDecayEnable);
    ADD_TO_BUFF_16(pBuff, pByteCount, pDispatchData->AGCFastThresh);
    ADD_TO_BUFF_32(pBuff, pByteCount, pDispatchData->AGCFastDecULWindow);
    ADD_ARRAY_TO_BUFF_32(pBuff, pByteCount, pDispatchData->AGCFastDecULEventRef);
    ADD_TO_BUFF_8(pBuff, pByteCount, pDispatchData->AGCFastDecULWinMode);
    ADD_TO_BUFF_32(pBuff, pByteCount, pDispatchData->AGCFastAttStep);
    ADD_TO_BUFF_8(pBuff, pByteCount, pDispatchData->AGCFastAttIgnoreFirst);
    ADD_TO_BUFF_8(pBuff, pByteCount, pDispatchData->AGCFastAttIgnoreLow);
    ADD_TO_BUFF_8(pBuff, pByteCount, pDispatchData->gsc_enable);
    ADD_TO_BUFF_16(pBuff, pByteCount, pDispatchData->gsc_timer);
    ADD_TO_BUFF_16(pBuff, pByteCount, pDispatchData->gsc_step_size);
    ADD_TO_BUFF_8(pBuff, pByteCount, pDispatchData->gsc_50fs_delay);
    ADD_TO_BUFF_8(pBuff, pByteCount, pDispatchData->gsc_2fs_delay);
    ADD_TO_BUFF_8(pBuff, pByteCount, pDispatchData->gsc_1fs_delay);
    ADD_TO_BUFF_8(pBuff, pByteCount, pDispatchData->AntEnable);
    ADD_TO_BUFF_8(pBuff, pByteCount, pDispatchData->AntOLMode);
    ADD_TO_BUFF_8(pBuff, pByteCount, pDispatchData->AntDetMode);
    ADD_TO_BUFF_8(pBuff, pByteCount, pDispatchData->DCXOf1);
    ADD_TO_BUFF_8(pBuff, pByteCount, pDispatchData->DCXOf2);
    ADD_TO_BUFF_32(pBuff, pByteCount, pDispatchData->Cordic);
    ADD_TO_BUFF_8(pBuff, pByteCount, pDispatchData->IQReset);
}

static void sxm_build_bdcm_audio_tuner_data_dispatch_buff(Sxi8WriteBdcmTunerDataDispatch *pDispatchData, UINT8 *pBuff, UINT8 *pByteCount) {
    ADD_TO_BUFF_16(pBuff, pByteCount, pDispatchData->RFAGCAttackTime);
    ADD_TO_BUFF_16(pBuff, pByteCount, pDispatchData->RFAGCAttackThd);
    ADD_TO_BUFF_16(pBuff, pByteCount, pDispatchData->RFAGCAttackStep);
    ADD_TO_BUFF_16(pBuff, pByteCount, pDispatchData->RFAGCDecayTime);
    ADD_TO_BUFF_16(pBuff, pByteCount, pDispatchData->RFAGCDecayThd);
    ADD_TO_BUFF_16(pBuff, pByteCount, pDispatchData->RFAGCDecayStep);
    ADD_TO_BUFF_16(pBuff, pByteCount, pDispatchData->RFAGCFastDecayTime);
    ADD_TO_BUFF_16(pBuff, pByteCount, pDispatchData->RFAGCFastDecayThd);
    ADD_TO_BUFF_16(pBuff, pByteCount, pDispatchData->RFAGCFastDecayStep);
    ADD_TO_BUFF_16(pBuff, pByteCount, pDispatchData->RFAGCClipWndTime);
    ADD_TO_BUFF_16(pBuff, pByteCount, pDispatchData->RFAGCClipWndThd);
    ADD_TO_BUFF_16(pBuff, pByteCount, pDispatchData->RFAGCClipWndStep);
    ADD_TO_BUFF_16(pBuff, pByteCount, pDispatchData->RFAGCSlewRate);
    ADD_TO_BUFF_16(pBuff, pByteCount, pDispatchData->RFAGCPwrMeasureBW);
    ADD_TO_BUFF_8(pBuff, pByteCount, pDispatchData->RFGain);
    ADD_TO_BUFF_8(pBuff, pByteCount, pDispatchData->FreezeRFAGC);
    ADD_TO_BUFF_16(pBuff, pByteCount, pDispatchData->CenterFrequency);
    ADD_TO_BUFF_8(pBuff, pByteCount, pDispatchData->ResetClipCount);
}

int sxm_sxi8_write_tuner_command_dispatch(UINT8 cmd, UINT32 address, UINT8 data) {
    /* Is the SXI8 service started ? */
    if (sxm_sxi8_get_service() != SXM_SERVICE_OK) {
        return SXM_E_STATE;
    }

    /* check for valid command */
    if ((TUNER_CMD_MAX < cmd)) {
        return SXM_E_INVAL;
    }

    /* initialize with the expected SXI8 response to the dispatch */
    sxi8_external_init(SXI8_TUNER_COMMAND_RESPONSE, SXI8_MSG_ID_INVALID, SXI8_GENERIC_RESPONSE, SXI8_MSG_ID_INVALID, SXI8_DISPATCH_DEFAULT_TIMEOUT);

    /* response data invalid until get module response to host dispatch */
    clear_valid_flag(&modResponseFlags, MOD_TUNER_COMMAND_RESPONSE_VALID);

    /* transmit the dispatch */
    return sxi8_external_exec(sxi8_prepare_dispatch(++curTid, SXI8_TUNER_COMMAND, cmd, address, data));
}

int sxm_sxi8_tuner_calibration_dispatch(UINT8 cmd) {
    /* Is the SXI8 service started ? */
    if (sxm_sxi8_get_service() != SXM_SERVICE_OK) {
        return SXM_E_STATE;
    }
    
    if (cmd > TUNER_CALIBRATION_CMD_MAX_VAL) {
        return SXM_E_INVAL;
    }

    /* initialize with the expected SXI8 response to the dispatch */
    sxi8_external_init(SXI8_NXP_TUNER_CALIBRATION_RESPONSE, SXI8_ADI_TUNER_CALIBRATION_RESPONSE, SXI8_BROADCOM_TUNER_CALIBRATION_RESPONSE, SXI8_GENERIC_RESPONSE, SXI8_DISPATCH_DEFAULT_TIMEOUT);

    /* response data invalid until get module response to host dispatch */
    clear_valid_flag(&modResponseFlags, MOD_ADI_TUNER_CALIBRATION_RESPONSE_VALID);  
    clear_valid_flag(&modResponseFlags, MOD_NXP_TUNER_CALIBRATION_RESPONSE_VALID);
    clear_valid_flag(&modResponseFlags, MOD_BROADCOM_TUNER_CALIBRATION_RESPONSE_VALID);

    /* transmit the dispatch */
    return sxi8_external_exec(sxi8_prepare_dispatch(++curTid, SXI8_TUNER_CALIBRATION, cmd));
}

int sxm_sxi8_gpio_control_dispatch(UINT8 cmd) {
    /* Is the SXI8 service started ? */
    if (sxm_sxi8_get_service() != SXM_SERVICE_OK) {
        return SXM_E_STATE;
    }

    if ((cmd != TURN_GPIO_OFF) && (cmd != TURN_GPIO_ON)) {
        return SXM_E_INVAL;
    }

    /* initialize with the expected SXI8 response to the dispatch */
    sxi8_external_init(SXI8_GPIO_CONTROL_RESPONSE, SXI8_MSG_ID_INVALID, SXI8_GENERIC_RESPONSE, SXI8_MSG_ID_INVALID, SXI8_DISPATCH_DEFAULT_TIMEOUT);

    /* response data invalid until get module response to host dispatch */
    clear_valid_flag(&modResponseFlags, MOD_GPIO_CONTROL_RESPONSE_VALID);

    /* transmit the dispatch */
    return sxi8_external_exec(sxi8_prepare_dispatch(++curTid, SXI8_GPIO_CONTROL, cmd));
}

int sxm_sxi8_set_operating_mode_dispatch(UINT8 cmd, UINT8 hbDemodControl, UINT8 lbDemodControl, UINT8 cnNumReads) {
    /* Is the SXI8 service started ? */
    if (sxm_sxi8_get_service() != SXM_SERVICE_OK) {
        return SXM_E_STATE;
    }

    if ((cmd != NORMAL_OPERATING_MODE) && (cmd != HIGH_CURRENT_MODE)) {
        return SXM_E_INVAL;
    }
    
    /* defensive programming not to mess with reserved bits */
    hbDemodControl = hbDemodControl & ~((UINT8)HB_DEMOD_CONTROL_RESERVED_MASK);
    lbDemodControl = lbDemodControl & ~((UINT8)LB_DEMOD_CONTROL_RESERVED_MASK);

    /* initialize with the expected SXI8 response to the dispatch */
    sxi8_external_init(SXI8_SET_OPERATING_MODE_RESPONSE, SXI8_MSG_ID_INVALID, SXI8_GENERIC_RESPONSE, SXI8_MSG_ID_INVALID, SXI8_DISPATCH_DEFAULT_TIMEOUT);

    /* response data invalid until get module response to host dispatch */
    clear_valid_flag(&modResponseFlags, MOD_SET_OPERATING_MODE_RESPONSE_VALID);

    /* transmit the dispatch */
    return sxi8_external_exec(sxi8_prepare_dispatch(++curTid, SXI8_SET_OPERATING_MODE, cmd, hbDemodControl, lbDemodControl, cnNumReads));
}

int sxm_sxi8_uart1_control_dispatch(UINT8 cmd) {
    /* Is the SXI8 service started ? */
    if (sxm_sxi8_get_service() != SXM_SERVICE_OK) {
        return SXM_E_STATE;
    }

    if ((cmd != UART1_DISABLE) && (cmd != UART1_LOOPBACK_ENABLE)) {
        return SXM_E_INVAL;
    }


    /* initialize with the expected SXI8 response to the dispatch */
    sxi8_external_init(SXI8_UART1_CONTROL_RESPONSE, SXI8_MSG_ID_INVALID, SXI8_GENERIC_RESPONSE, SXI8_MSG_ID_INVALID, SXI8_DISPATCH_DEFAULT_TIMEOUT);

    /* response data invalid until get module response to host dispatch */
    clear_valid_flag(&modResponseFlags, MOD_UART1_CONTROL_RESPONSE_VALID);

    /* transmit the dispatch */
    return sxi8_external_exec(sxi8_prepare_dispatch(++curTid, SXI8_UART1_CONTROL, cmd));
}

int sxm_sxi8_ddr3_test_control_dispatch(UINT8 testControl, UINT8 numLoops) {
    /* Is the SXI8 service started ? */
    if (sxm_sxi8_get_service() != SXM_SERVICE_OK) {
        return SXM_E_STATE;
    }

    if ((testControl != DDR3_RUN_ALL_LOOOPS) && (testControl != DDR3_RUN_STOP_ON_FAIL)) {
        return SXM_E_INVAL;
    }

    if ((numLoops < DDR3_NUM_LOOPS_MIN) || (numLoops > DDR3_NUM_LOOPS_MAX)) {
        return SXM_E_INVAL;
    }

    /* initialize with the expected SXI8 response to the dispatch */
    sxi8_external_init(SXI8_DDR3_TEST_CONTROL_RESPONSE, SXI8_MSG_ID_INVALID, SXI8_GENERIC_RESPONSE, SXI8_MSG_ID_INVALID, SXI8_DISPATCH_DEFAULT_TIMEOUT);

    /* response data invalid until get module response to host dispatch */
    clear_valid_flag(&modResponseFlags, MOD_DDR3_TEST_CONTROL_RESPONSE_VALID);

    /* transmit the dispatch */
    return sxi8_external_exec(sxi8_prepare_dispatch(++curTid, SXI8_DDR3_TEST_CONTROL, testControl, numLoops));
}


int sxm_sxi8_shadow_ram_dispatch(UINT8 stage, UINT8 channel) {
    /* Is the SXI8 service started ? */
    if (sxm_sxi8_get_service() != SXM_SERVICE_OK) {
        return SXM_E_STATE;
    }

    if (stage > SHADOW_RAM_DISPATCH_STAGE_VAL_MAX) {
        return SXM_E_INVAL;
    }

    if ((channel > SHADOW_RAM_DISPATCH_CHAN_VAL_MAX)) {
        return SXM_E_INVAL;
    }

    /* initialize with the expected SXI8 response to the dispatch */
    sxi8_external_init(SXI8_SHADOW_RAM_RESPONSE, SXI8_SHADOW_RAM_ERROR_RESPONSE, SXI8_GENERIC_RESPONSE, SXI8_MSG_ID_INVALID, SXI8_DISPATCH_DEFAULT_TIMEOUT);

    /* response data invalid until get module response to host dispatch */
    clear_valid_flag(&modResponseFlags, MOD_SHADOW_RAM_RESPONSE_VALID);
    clear_valid_flag(&modResponseFlags, MOD_SHADOW_RAM_ERROR_RESPONSE_VALID);

    /* transmit the dispatch */
    return sxi8_external_exec(sxi8_prepare_dispatch(++curTid, SXI8_SHADOW_RAM, stage, channel));
}

int sxm_sxi8_maintenance_status_dispatch(void) {
    /* Is the SXI8 service started ? */
    if (sxm_sxi8_get_service() != SXM_SERVICE_OK) {
        return SXM_E_STATE;
    }

    /* initialize with the expected SXI8 response to the dispatch */
    sxi8_external_init(SXI8_MAINTENANCE_STATUS_RESPONSE, SXI8_MSG_ID_INVALID, SXI8_GENERIC_RESPONSE, SXI8_MSG_ID_INVALID, SXI8_DISPATCH_DEFAULT_TIMEOUT);

    /* response data invalid until get module response to host dispatch */
    clear_valid_flag(&modResponseFlags, MOD_MAINTENANCE_STATUS_RESPONSE_VALID);

    /* transmit the dispatch */
    return sxi8_external_exec(sxi8_prepare_dispatch(++curTid, SXI8_MAINTENANCE_STATUS));
}


int sxm_sxi8_debug_command_dispatch(UINT8 cmd, UINT32 param1, UINT32 param2) {
    /* Is the SXI8 service started ? */
    if (sxm_sxi8_get_service() != SXM_SERVICE_OK) {
        return SXM_E_STATE;
    }

    if (cmd > DEBUG_CTRL_DISPATCH_CMD_MAX) {
        return SXM_E_INVAL;
    }

    if ((cmd == SET_AVS_PWM_FREQUENCY_TO_PARAM1) && ((param1 < SET_AVS_PWM_FREQUENCY_TO_PARAM1_VAL_MIN) || (param1 > SET_AVS_PWM_FREQUENCY_TO_PARAM1_VAL_MAX))) {
        return SXM_E_INVAL;
    }

    if ((cmd == SET_AVS_DUTY_CYCLE_TO_PARAM1) && (param1 > SET_AVS_DUTY_CYCLE_TO_PARAM1_VAL_MAX)) {
        return SXM_E_INVAL;
    }

    /* initialize with the expected SXI8 response to the dispatch */
    sxi8_external_init(SXI8_DEBUG_COMMAND_RESPONSE,  SXI8_MSG_ID_INVALID, SXI8_GENERIC_RESPONSE, SXI8_MSG_ID_INVALID, SXI8_DISPATCH_DEFAULT_TIMEOUT);

    /* response data invalid until get module response to host dispatch */
    clear_valid_flag(&modResponseFlags, MOD_DEBUG_COMMAND_RESPONSE_VALID);

    /* transmit the dispatch */
    return sxi8_external_exec(sxi8_prepare_dispatch(++curTid, SXI8_DEBUG_COMMAND, cmd, param1, param2));
}

/*******************************************************************************
*
* Function    :  sxm_sxi8_set_dsi_callback
*
* Description : This function stores a callback DSI function pointer. When a DSI
*               SXI command is received, then the SXI thread calls the callback
*               function which will process the DSI SXI command.
*
*
* Parameters  : DSI -           data service identifier
*               cb -            callback function.
*               arg -           callback function argument
*
* Returns     : rc -           SXM_E_OK for successful, else failure code
*
*******************************************************************************/
int sxm_sxi8_set_dsi_callback(int dsi, void(*cb)(int, int, void*), void *arg) {
    SXMResultCode rc = SXM_E_OK;
    /* DSI parameter verification */
    if ((dsi < SXI8_DSI_CALLBACK_MIN_NUM) || (dsi > SXI8_DSI_CALLBACK_MAX_NUM)) {
        rc = SXM_E_INVAL;
    } else {
        SXMSxiDsiCallbackStruct *pDsiCb = &dsi_callback[dsi];
        LOCK(dsi_callback_mutex);
        pDsiCb->cb = cb;
        pDsiCb->arg = arg;
        if (dsi_callback_max < dsi) {
            dsi_callback_max = dsi;
        }
        /* If at this moment the SXi is up and running the service
        * has the connection to proceed
        */
        if ((cb != NULL) && (sxm_sxi8_get_service() == SXM_SERVICE_OK)) {
            cb(SXM_CALLBACK_CONN_READY, dsi, arg);
        }
        UNLOCK(dsi_callback_mutex);
    }

    return rc;
}

/*******************************************************************************
*
* Function    :  sxm_sxi8_update_subscription_state
*
* Description : This updates the subscription state
*
*
* Parameters  none
*
* Returns     : none
*
*******************************************************************************/
void sxm_sxi8_update_subscription_state(void) {
    INT32 substate;

    /* default the subscription status */
    substate = SXM_SUBS_UNKNOWN;

    /* QUESTION #1: Is the subscription status vaild ? */
    if (moduleSubscriptionStatusDispatch.status == STATUS_VALID) {

        /* default to not subscribed */
        substate = SXM_SUBS_NONE;

        /* YES -- subscription status is valid */
        /* QUESTION #2: Is it subscribed  ? */
        if ((moduleSubscriptionStatusDispatch.subscriptionStatus & SUB_STATUS_MASK) == SUB_STATUS_SUBSCRIBED) {

            /* There is some type of subscription */
            substate = SXM_SUBS_PARTIAL;

            /* QUESTION #3: Is at least one non-FTA audio channel subscripted ? */
            if ((moduleSubscriptionStatusDispatch.subscriptionStatus & AUDIO_SUB_MASK) == AUDIO_SUB_SUBSCRIBED_TO_ONE_OR_MORE) {

                /* YES -- at least one non-FTA audio channel is subscripted */
                substate = SXM_SUBS_FULL;
            }
        }
    }

    /* change the audio substatus */
    SET_SUBSTATE(substate);
}

/*******************************************************************************
*
* Function    : sxm_sxi8_set_debug (ENGINEERING ONLY)
*
* Description : Not an SXI command to the Module. This function is used
*               to set the debugging level for the SXI thread.
*
* Parameters  : debugLevel - debugging level
*
* Returns     :
*             : SXM_E_OK    on success
*             : SXM_E_STATE if service is not running
*
*******************************************************************************/
int sxm_sxi8_set_debug(int debugLevel) {
    int rc;

    if (sxm_sxi8_get_service() != SXM_SERVICE_OK) {
        rc = SXM_E_STATE;
    } else {
        sxm_sxi8_debug_level = (uint)debugLevel;
        DEBUG_API("debugLevel=%d", debugLevel);
        sxm_link8_set_debug(debugLevel);
        rc = SXM_E_OK;
    }

    return rc;
}

/*******************************************************************************
*
* Function    : sxm_sxi8_get_debug (ENGINEERING ONLY)
*
* Description : Used to get the debugging level for the SXI thread.
*
* Parameters  : pDebugLevel - returned debugging level
*
* Returns     : SXM_E_OK    on success
*             : SXM_E_STATE if service is not running
*             : SXM_E_FAULT if pDebugLevel is NULL
*
*******************************************************************************/
int sxm_sxi8_get_debug(int *pDebugLevel) {
    int rc;

    ENTER_API("(pDebugLevel: %p)", pDebugLevel);

    if (SXM_SERVICE_OK != sxm_sxi8_get_service()) {
        rc = SXM_E_STATE;
    } else if (NULL == pDebugLevel) {
        rc = SXM_E_FAULT;
    } else {
        *pDebugLevel = (int)sxm_sxi8_debug_level;
        DEBUG_API("debugLevel: %d", *pDebugLevel);
        rc = SXM_E_OK;
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    return rc;
}

// wrapper to work for both SXI and SXI8
int sxm_sxi_status(SXMStatus *ret) {
    int rc;

    rc = sxm_sxi8_status(ret);

    return rc;
}

// wrapper to work for both SXI and SXI8
int sxm_sxi_set_debug(int debugLevel) {
    int rc;

    if (sxm_sxi8_get_service() != SXM_SERVICE_OK) {
        rc = SXM_E_STATE;
    } else {
        sxm_sxi8_debug_level = (uint)debugLevel;
        sxm_link8_set_debug(debugLevel);
        rc = SXM_E_OK;
    }

    return rc;
}

#endif /* SXM_USE_GEN8 */
