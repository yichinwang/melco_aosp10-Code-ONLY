/**********************************************************************************
 Copyright (c) 2018-2020 Qualcomm Technologies, Inc.
 All Rights Reserved.
 Confidential and Proprietary - Qualcomm Technologies, Inc.
 **********************************************************************************/
#define _GNU_SOURCE
#include <sched.h>
#include <pthread.h>
#include <string.h>
#include <stdlib.h>
#include <stdio.h>
#include <gio/gio.h>
#include <dbus/dbus.h>
#include <dbus/dbus-glib-lowlevel.h>
#include "loop_back_app.h"

GST_DEBUG_CATEGORY ( loopback_debug);
#define GST_CAT_DEFAULT loopback_debug
#define GST_DEVICE_NAMELEN (2048)

/* Default values for static params */
#define GST_DOLBY_SPKR_MASK 1039
#define GST_DOLBY_VIRT_FRONT_ANGLE 15
#define GST_DOLBY_VIRT_SURR_ANGLE 30
#define GST_DOLBY_VIRT_HIEGHT_ANGLE 15
#define GST_DTS_SPKR_MASK 47
#define GST_DTS_SETT1CCMODE 1
#define GST_DTS_EXTPP_BASSLEVEL 0.334
#define GST_DTS_EXTPP_DYNAMICS 0.3
#define GST_DTS_EXTPP_SPEAKERSIZE 3
#define GST_DTS_TBHDX_SMALL_SPKR_MASK 7
#define GST_DTS_DISABLE_IMAX 0
#define GST_DTS_ENABLE_PRO 0
#define GST_DOLBY_VIRT_REAR_SURR_ANGLE 0
#define GST_DTSX_PRO_ENABLEDIRECTMODE 1
#define GST_DTSX_PRO_NODIALNORM 0
#define GST_DTSX_PRO_ENABLEBLINDPARMA 1
/* D-Bus session file path */
#define DBUS_SESSION_FILE_PATH "/tmp/dbus-session"

/* Global D - Bus interface definition */
#define STREAM_CONFIG_BUS_NAME_WIDTH 100
#define STREAM_CONFIG_BUS_NAME_PREFIX "com.qti.loopback.stream"
#define STREAM_CONFIG_INTERFACE "com.qti.loopback.stream.config"

#define STREAM_CONFIG_FORMAT_SIGNAL "DetectedFormat"
#define PAUSE_BURST_SIGNAL "PauseBurst"

/* Decoder specific D - Bus interface definition */
#define PCM_STREAM_CONFIG_INTERFACE "com.qti.loopback.stream.PCM.config"
#define DDP_STREAM_CONFIG_INTERFACE "com.qti.loopback.stream.DDP.config"
#define MAT_STREAM_CONFIG_INTERFACE "com.qti.loopback.stream.MAT.config"
#define DTSX_STREAM_CONFIG_INTERFACE "com.qti.loopback.stream.DTSX.config"
#define DTSX_PRO_STREAM_CONFIG_INTERFACE "com.qti.loopback.stream.DTSX_Pro.config"
#define AAC_STREAM_CONFIG_INTERFACE "com.qti.loopback.stream.AAC.config"
#define DAP_STREAM_CONFIG_INTERFACE "com.qti.loopback.stream.DAP.config"
#define DSD_STREAM_CONFIG_INTERFACE "com.qti.loopback.stream.DSD.config"
#define STREAM_CONFIG_DUAL_MONO_DETECT_SIGNAL "AacDualMono"
#define DUAL_MONO_CHANNEL_MODE "AacDualMonoChannelMode"

/* loop-back-app dbus path and interface */
#define LOOP_BACK_APP_INTERFACE   "com.qti.loopback.app.properties"
#define LOOP_BACK_APP_OBJECT_PATH "/com/qti/loopback/app/properties"
/* ADK D - Bus interface */
#define ADK_PULSECLIENT_BUS_NAME "com.qualcomm.qti.adk.audiomanager"
#define ADK_PULSECLIENT_INTERFACE "com.qualcomm.qti.adk.audiomanager.device_controller"
#define ADK_PULSECLIENT_OBJ_PATH "/com/qualcomm/qti/adk/audiomanager/device_controller"

#define DSD_PATH_NATIVE 1
#define DSD_PATH_NON_NATIVE 2

/* Specifies the maximum number of frames that can be buffered in the
 * Multiqueue element */
#define GST_MAX_BUFFERS_SET_ON_MULTI_QUEUE 5
/* Specifies the number of channels of output for a Dual Mono Stream */
#define GST_DUAL_MONO_CHANNEL_OUTPUT 2
#define GST_DUAL_MONO_WAIT_TIME (2 * GST_SECOND)
/* Specifies the channel count for which the Dual Mono Feature is supported */
#define DUAL_MONO_CHANNEL_CONF_SUPPORT 2

#define PULSE_SINK_PREBUF 10
#define SILENCE_BYTES 8

/* Specifies tlength for DSD Native sink */
#define GST_DSD_NATIVE_SINK_BUFFERSIZE 64 * 1024

static GstElement *create_decoder_bin (sd_test_cxt_t *app_ctx);

static gboolean pipeline_bus_call (GstBus *bus, GstMessage *msg, gpointer data);

static gboolean device_monitor_bus_call (GstBus * bus, GstMessage * message, gpointer user_data);

static GstPadProbeReturn sd_pad_probe_event_cb_caps (GstPad * pad, GstPadProbeInfo * info, gpointer user_data);

static GstPadProbeReturn sd_pad_probe_event_cb_pcm_detect (GstPad * pad, GstPadProbeInfo * info, gpointer user_data);

static GstPadProbeReturn sd_pad_probe_buffer_cb_pulsesrc (GstPad * pad, GstPadProbeInfo * info, gpointer user_data);

static GstPadProbeReturn sd_pad_probe_event_cb_pulsesink (GstPad * pad, GstPadProbeInfo * info, gpointer user_data);

static GstPadProbeReturn sd_pad_probe_buffer_cb_pulsesink (GstPad * pad, GstPadProbeInfo * info, gpointer user_data);

static GstPadProbeReturn sd_pad_probe_flush_cb_pulsesink (GstPad * pad, GstPadProbeInfo * info, gpointer user_data);

static GstBuffer* create_silence_buffer (guint64 size);

static void flush_downstream(GstPad* pad);

static void swap_decoders_in_decoder_bin ( sd_test_cxt_t *app_ctx);

static void set_dbus_env_variables();

static gint get_channel_position_from_string(gchar *str);

static guint64 get_channel_mask_from_channel_map(guint8 channels, GVariant *channel_map);

static GstCaps* get_caps_from_sample_spec(GVariant *device_info);

static GstCaps* get_src_caps_from_adk_manager (gchar *device_name, sd_test_cxt_t *app_ctx);

static gboolean device_added (GstDevice * device, gchar *name, sd_test_cxt_t *app_ctx);

static void device_removed (sd_test_cxt_t *app_ctx);

static gboolean is_preferred_device (gchar *device_name, gst_device_type_t type);

GstDeviceMonitor *setup_audio_source_device_monitor (sd_test_cxt_t *app_ctx);

static gchar *get_device_name (GstDevice * device);

void *print_available_audio_sink_device_names (char *self_name, sd_test_cxt_t *app_ctx);

void cleanup (sd_test_cxt_t *app_ctx);

static void handle_error_from_pipeline(sd_test_cxt_t *app_ctx);

static gst_stream_config_property_type stream_config_get_interface_owner(const char *interface);

DBusHandlerResult dlb_dbus_message_handler_cb (DBusConnection *conn, DBusMessage *message, void *data);

DBusHandlerResult stream_config_dbus_message_handler_cb (DBusConnection *conn, DBusMessage *message, void *data);

DBusHandlerResult loop_back_dbus_message_handler_cb (DBusConnection *conn, DBusMessage *message, void *data);

uint64_t dlb_dap_update_static (struct dap_dbus_handle *u, decoder_bin_t *comp_holder, gst_dolby_graph_type_t dolby_graph );

gst_dolby_graph_type_t get_dolby_graph_type( uint64_t speaker_mask );

int validate_extended_graph_spkr_mask ( uint64_t speaker_mask );

uint64_t set_oar_speaker_bitfield ( gst_dolby_graph_type_t  graph_type , uint64_t speaker_bitfield , int virt_mode  );

void dlb_dap_update_dynamic (struct dap_dbus_handle *u, decoder_bin_t *comp_holder);

static void create_extended_or_regular_graph( sd_test_cxt_t *app_ctx , gboolean is_extended_graph ,char *dec);

static GstElement *create_dolby_postproc_bin (decoder_bin_t *comp_holder);

static gboolean is_non_dolby_codec(gst_codec_type_t codec_type);

static gboolean is_dts_codec (gst_codec_type_t codec_type);

static void raise_pause_burst_signal(sd_test_cxt_t *app_ctx);

static GstElement *create_virtualx_postproc_bin (decoder_bin_t *comp_holder);

static void new_dec_pad_cb(GstElement *decodebin, GstPad *pad, gpointer data);

static gboolean low_latency_arg_parser(const gchar *name, const gchar *value, gpointer data, GError **error);

/* Dbus functions for loopback app */
DBusHandlerResult loop_back_app_set_property (DBusConnection *conn, DBusMessage *msg, void *userdata);
DBusHandlerResult loop_back_app_get_property (DBusConnection *conn, DBusMessage *msg);
DBusHandlerResult loop_back_app_get_all_properties (DBusConnection *conn, DBusMessage *msg);
static gboolean probe_audio_source_devices(sd_test_cxt_t *app_ctx);

static gchar* get_supported_encoding_formats(GVariant *encoding_formats);

gboolean create_dual_mono_bin (decoder_bin_t *comp_holder);

static void cb_deinter_pad_added (GstElement *element, GstPad *pad, gpointer user_data);

static void cb_deinter_no_more_pads (GstElement *element, gpointer user_data);

void gst_activate_input_selector (decoder_bin_t *comp_holder);

static GstPadProbeReturn cb_ignore_eos (GstPad *pad, GstPadProbeInfo *info,
        gpointer user_data);

static GstPadProbeReturn cb_play_both_channel_data (GstPad *pad,
        GstPadProbeInfo *info, gpointer user_data);

static GstPadProbeReturn cb_single_channel_playback (GstPad *pad,
        GstPadProbeInfo *info, gpointer user_data);

static void gst_set_both_channel_playback (sd_test_cxt_t *app_ctx);

static void gst_set_single_channel_playback (sd_test_cxt_t *app_ctx);

static DBusHandlerResult aac_set_property (DBusConnection *conn,
        DBusMessage *msg, void *userdata);

DBusHandlerResult aac_get_property (DBusConnection *conn,
        DBusMessage *msg, void *userdata);

static gint source = GST_DEVICE_SOURCE_HDMI;
static gint format = GST_SOURCE_FORMAT_ALL;
static gchar *sink_name = NULL;
static guint blocksize = 1920;
static gint tlength = 40;
static gboolean print_available_sink_devices_and_exit = 0;
static gint64 spkr_mask = GST_DOLBY_SPKR_MASK;
static gboolean disable_ddp_force_timeslice_decoding = 0;
static gint dts_spkr_mask = GST_DTS_SPKR_MASK;
static gint sett1ccmode = GST_DTS_SETT1CCMODE;
static gint dts_disable_imax = GST_DTS_DISABLE_IMAX;
static gint dts_enable_pro = GST_DTS_ENABLE_PRO;
static gint tbhdx_small_spkr_mask = GST_DTS_TBHDX_SMALL_SPKR_MASK;
static gdouble extpp_basslevel = GST_DTS_EXTPP_BASSLEVEL;
static gdouble extpp_dynamics = GST_DTS_EXTPP_DYNAMICS;
static gint extpp_speakersize = GST_DTS_EXTPP_SPEAKERSIZE;
static gboolean module_init_error = FALSE;
static gst_dolby_graph_type_t dolby_graph = GST_GRAPH_TYPE_IIDK;
static gst_dts_graph_type_t dts_graph = GST_GRAPH_TYPE_DTSX_ONLY;
static gint pcm_postproc_path = PCM_NO_POSTPROC;
static gchar *global_bus_name[STREAM_CONFIG_BUS_NAME_WIDTH];
static gboolean pause_frames = FALSE;
static gboolean stream_type_unknown = FALSE;
static gboolean stream_type_encoded = FALSE;
static gchar *cur_device_name = NULL;
static gboolean ttp_enabled = TRUE;
static enum { LATENCY_UNSET, LATENCY_NORMAL, LATENCY_LOW } latency = LATENCY_UNSET;
static gboolean dsd_path = DSD_PATH_NATIVE;
static gboolean chosen_dsd_path = DSD_PATH_NATIVE;
static gboolean is_extended_graph= false;
static gboolean is_graph_updated = false;
static int32_t dsd_in_channels = 2; /* Use this to set blocksize for DSD non native usecase */
static GstCaps *cur_caps = NULL;
static GMutex mutex;
static gboolean disable_flush_on_discont = 0;
static guint64 capture_interval = 0;
static gboolean directmode = GST_DTSX_PRO_ENABLEDIRECTMODE;
static gboolean blindparma = GST_DTSX_PRO_ENABLEBLINDPARMA;
static gint nodialnorm = GST_DTSX_PRO_NODIALNORM;

typedef enum property_list {
    STREAM_CONFIG_PROP_SAMPLING_RATE,
    STREAM_CONFIG_PROP_CHANNEL_CONFIG,
    STREAM_CONFIG_PROP_ENFORCE_PCM,
    STREAM_CONFIG_PROP_OUT_SAMPLE_FREQ,
    STREAM_CONFIG_PROP_SAMPLE_CNT_UNKNOWN_PCM,
    STREAM_CONFIG_PROP_MAX_COUNT,
};

/* struct for DBus prop handler */
typedef struct {
    const char *property_name;
    const char *type;
} stream_config_dbus_property_handler;

/* Stream config list and types */
static stream_config_dbus_property_handler stream_config_property_handlers[STREAM_CONFIG_PROP_MAX_COUNT] = {
    [STREAM_CONFIG_PROP_SAMPLING_RATE] = { .property_name = "DecSamplFreq", .type = "u" },
    [STREAM_CONFIG_PROP_CHANNEL_CONFIG] = { .property_name = "DecChConfig", .type = "i" },
    [STREAM_CONFIG_PROP_ENFORCE_PCM] = { .property_name = "EnforcePCM", .type = "b" },
    [STREAM_CONFIG_PROP_OUT_SAMPLE_FREQ] = { .property_name = "OutputSamplingFrequency", .type = "u" },
    [STREAM_CONFIG_PROP_SAMPLE_CNT_UNKNOWN_PCM] = { .property_name = "UnknownPCMSampleCount", .type = "u" },
};

/*DAP virtual modes changed to disable,speaker,headphone */
enum virtual_modes {
GST_DOLBY_VIRT_MODE_DISABLE,
GST_DOLBY_VIRT_MODE_SPEAKER,
GST_DOLBY_VIRT_MODE_HEADPHONES,
};

typedef struct dap_vir_params {
    enum virtual_modes virt_mode;
    int front_angle;
    int surr_angle;
    int rear_surr_angle;
    int height_angle;
    int system_gain;
} dap_vir_params_t;

/** LOOP-BACK_APP DBUS interface property list */
enum propertyList {
    LOOP_BACK_PROP_SOURCE,
    /* Add more properties to send via DBUS to loop-back-app*/
    LOOP_BACK_PROP_COUNT,
};

/* struct for DBus prop handler */
typedef struct dbus_property_handler {
    const char *property_name;
    const char *type;
} dbus_property_handler;

static dbus_property_handler loop_back_property_handlers[LOOP_BACK_PROP_COUNT] = {
/* Add more properties to send via DBUS to loop-back-app*/
[LOOP_BACK_PROP_SOURCE]   =  { .property_name = "source", .type = "i" },
};

static dap_vir_params_t virt_params = { GST_DOLBY_VIRT_MODE_SPEAKER, GST_DOLBY_VIRT_FRONT_ANGLE, GST_DOLBY_VIRT_SURR_ANGLE,
                                        GST_DOLBY_VIRT_REAR_SURR_ANGLE, GST_DOLBY_VIRT_HIEGHT_ANGLE };
static GOptionEntry options[] =
        {
        { "source", 0, 0, G_OPTION_ARG_INT, &source, "0 - Only HDMI\t1 - Only SPDIF\t\t2 - Only LINEIN\tDefault : 0", "[0/1/2]" },
        { "format", 0, 0, G_OPTION_ARG_INT, &format, "0 - Only PCM\t1 - Only IEC61937\t2 - Both\tDefault : 2", "[0/1/2]" },
        { "dolby-graph", 0, 0, G_OPTION_ARG_INT, &dolby_graph, "0 - complete-dolby-graph \t1 - dec->dap\t\t2 - dec\t\tDefault : 0 \
                                                           \n\t\t\t\t\t\t\t\t complete-dolby-graph can be \
                                                           \n\t\t\t\t\t\t\t\t dec->oar->dap (regular) \
                                                           \n\t\t\t\t\t\t\t\t dec->dap->oar (extended) \
                                                           \n\t\t\t\t\t\t\t\t graph will be selected on basis of speaker-mask for complete-graph \n", "[0/1/2]" },
        { "dts-graph", 0, 0, G_OPTION_ARG_INT, &dts_graph, "0 - dtsdec\t\t1 - dtsdec->soundx->mcdyn\t\tDefault : 0", "[0/1]" },
        { "virt-mode", 0, 0, G_OPTION_ARG_INT, &virt_params.virt_mode,
          "0 - virt disable\t1 - Speaker\t2 - Headphone\t\t\tDefault : 1", "[0/1/2]" },
        { "front-angle", 0, 0, G_OPTION_ARG_INT, &virt_params.front_angle, "Set front angle\t\t\t\t\t\tDefault : 15",
          "[0-30]" },
        { "surr-angle", 0, 0, G_OPTION_ARG_INT, &virt_params.surr_angle, "Set surround angle\t\t\t\t\t\tDefault : 30",
          "[0-30]" },
        { "rear-surr-angle", 0, 0, G_OPTION_ARG_INT, &virt_params.rear_surr_angle,
          "Set rear surround angle\t\t\t\t\tDefault : 0", "[0-30]" },
        { "height-angle", 0, 0, G_OPTION_ARG_INT, &virt_params.height_angle, "Set height angle\t\t\t\t\t\tDefault : 15",
          "[0-30]" },
        { "system-gain", 0, 0, G_OPTION_ARG_INT, &virt_params.system_gain,
          "Set system gain\t\t\t\t\tDefault : 0", "[-2080 to 480]" },
        { "spkr-mask", 0, 0, G_OPTION_ARG_INT, &spkr_mask,
        "select speaker mask for (dec->oar->dap) regular graph\t\t\tDefault : 1039 \
                                                           \n\t\t\t\t\t\t\t 2.0 channel - 1 \
                                                           \n\t\t\t\t\t\t\t 2.1 channel - 5 \
                                                           \n\t\t\t\t\t\t\t 3.0 channel - 3 \
                                                           \n\t\t\t\t\t\t\t 3.1 channel - 7 \
                                                           \n\t\t\t\t\t\t\t 4.0 channel - 9 \
                                                           \n\t\t\t\t\t\t\t 4.1 channel - 13 \
                                                           \n\t\t\t\t\t\t\t 5.0 channel - 11 \
                                                           \n\t\t\t\t\t\t\t 5.1 channel - 15 \
                                                           \n\t\t\t\t\t\t\t 6.0 channel - 25 \
                                                           \n\t\t\t\t\t\t\t 6.1 channel - 29  \
                                                           \n\t\t\t\t\t\t\t 7.0 channel - 27 \
                                                           \n\t\t\t\t\t\t\t 7.1 channel - 31 \
                                                           \n\t\t\t\t\t\t\t 2.0.1 channel - 524289 \
                                                           \n\t\t\t\t\t\t\t 2.0.2 channel - 1025 \
                                                           \n\t\t\t\t\t\t\t 2.1.1 channel - 524293 \
                                                           \n\t\t\t\t\t\t\t 2.1.2 channel - 1029 \
                                                           \n\t\t\t\t\t\t\t 3.0.2 channel - 1027 \
                                                           \n\t\t\t\t\t\t\t 3.1.2 channel - 1031 \
                                                           \n\t\t\t\t\t\t\t 3.0.1 channel - 524291 \
                                                           \n\t\t\t\t\t\t\t 3.1.1 channel - 524295 \
                                                           \n\t\t\t\t\t\t\t 4.1.2 channel - 1037 \
                                                           \n\t\t\t\t\t\t\t 4.0.2 channel - 1033 \
                                                           \n\t\t\t\t\t\t\t 4.1.4 channel - 2573  \
                                                           \n\t\t\t\t\t\t\t 4.0.4 channel - 2569  \
                                                           \n\t\t\t\t\t\t\t 4.1.1 channel - 524301  \
                                                           \n\t\t\t\t\t\t\t 4.0.1 channel - 524297 \
                                                           \n\t\t\t\t\t\t\t 5.1.2 channel -  1039 \
                                                           \n\t\t\t\t\t\t\t 5.1.4 channel -  2575 \
                                                           \n\t\t\t\t\t\t\t 5.0.4 channel - 2571 \
                                                           \n\t\t\t\t\t\t\t 5.1.1 channel - 524303 \
                                                           \n\t\t\t\t\t\t\t 5.0.1 channel - 524299 \
                                                           \n\t\t\t\t\t\t\t 5.0.2 channel - 1035 \
                                                           \n\t\t\t\t\t\t\t 6.1.2 channel -  1053 \
                                                           \n\t\t\t\t\t\t\t 6.0.2 channel - 1049 \
                                                           \n\t\t\t\t\t\t\t 6.1.4 channel - 2589 \
                                                           \n\t\t\t\t\t\t\t 6.0.4 channel - 2585 \
                                                           \n\t\t\t\t\t\t\t 7.1.2 channel - 1055 \
                                                           \n\t\t\t\t\t\t\t 7.0.2 channel - 1051 \
                                                           \n\t\t\t\t\t\t\t 7.1.4 channel - 2591 \
                                                           \n\t\t\t\t\t\t\t 7.0.4 channel - 2587 \
          \n\t\t\t\t\t speaker-mask for (dec->dap->oar) extended graph \t\t\t \
                                                           \n\t\t\t\t\t\t\t 9.1.6 channel - 3743 \
                                                           \n\t\t\t\t\t\t\t 7.1.4 channel - 4383 ",NULL },

          { "dts-spkr-mask", 0, 0, G_OPTION_ARG_INT, &dts_spkr_mask,
          "select speaker mask for dts decoder\t\t\t\tDefault : 47 \
                                                           \n\t\t\t\t\t\t\t 2.0 channel - 2\
                                                           \n\t\t\t\t\t\t\t 3 channel - 10 \
                                                           \n\t\t\t\t\t\t\t 5 channel - 7 \
                                                           \n\t\t\t\t\t\t\t 5.1 channel - 15 \
                                                           \n\t\t\t\t\t\t\t 7 channel - 2115 \
                                                           \n\t\t\t\t\t\t\t 7.1 channel - 2123 \
                                                           \n\t\t\t\t\t\t\t 5.1.2 channel - 47 \
                                                           \n\t\t\t\t\t\t\t 5.1.4 channel - 32815 \
                                                           \n\t\t\t\t\t\t\t 7.1.2 channel - 2155 \
                                                           \n\t\t\t\t\t\t\t 7.1.4 channel - 34923", NULL },
        { "disable-dts-imax", 0, 0, G_OPTION_ARG_INT, &dts_disable_imax,
          "Disables DTSX-iMax feature\t\t\t\t\tDefault : enabled", "[1/0]" },
        { "enable-dts-pro", 0, 0, G_OPTION_ARG_INT, &dts_enable_pro,
          "Enable DTSX-PRO feature\t\t\t\t\tDefault:Dtsx_pro is disabled\t\t\t\tDefault : 0\
                                                   \n\t\t\t\t\t\t\t 1 Enable DTSX_Pro decoder \
                                                   \n\t\t\t\t\t\t\t 0 Disable DTSX_pro decoder",
                                                   NULL },
        { "directmode", 0, 0, G_OPTION_ARG_INT, &directmode,
          "Enable/Disable direct mode, by default directmode is enabled\t\t\t\tDefault : 1 \
                                                   \n\t\t\t\t\t\t\t 1 Enable direct mode \
                                                   \n\t\t\t\t\t\t\t 0 Disable direct mode",
                                                   NULL },
        { "blindparma", 0, 0, G_OPTION_ARG_INT, &blindparma,
          "Enable/Disable blind parma of direct mode, by default blindparma is enabled\t\t\t\tDefault : 1 \
                                                   \n\t\t\t\t\t\t\t 1 Enabled blind parma \
                                                   \n\t\t\t\t\t\t\t 0 Disabled blind parma",
                                                   NULL },
        { "nodialnorm", 0, 0, G_OPTION_ARG_INT, &nodialnorm,
          "Instructs the decoder to not apply dialoge normalization\t\t\t\tDefault : 0 \
                                                   \n\t\t\t\t\t\t\t \
                                                   \n\t\t\t\t\t\t\t 0 Enable dialog normalization \
                                                   \n\t\t\t\t\t\t\t 1 Disable dialog normalization",
                                                   NULL },
        { "sett1ccmode", 0, 0, G_OPTION_ARG_INT, &sett1ccmode,
          "Set T1-CC(Type1-Certified Content) processing mode\t\t\t\tDefault : 1 \
                                                           \n\t\t\t\t\t\t\t \
                                                           \n\t\t\t\t\t\t\t 0 - to select T1-CC 'OFF' mode \
                                                           \n\t\t\t\t\t\t\t 1 - to select T1-CC 'Auto' mode \
                                                           \n\t\t\t\t\t\t\t 2 - to select T1-CC 'On' mode \
                                                           \n\t\t\t\t\t\t\t In 'auto' mode, processing will be controlled by T1-CC flag in bitstream ",
                                                            NULL },
        { "tbhdx-small-spkr-mask", 0, 0, G_OPTION_ARG_INT, &tbhdx_small_spkr_mask,
          "Small speakers can be selected by performing bit wise OR of following values\t\t\t\tDefault : 0 \
                                                           \n\t\t\t\t\t\t\t \
                                                           \n\t\t\t\t\t\t\t C - 0x1 \
                                                           \n\t\t\t\t\t\t\t L - 0x2 \
                                                           \n\t\t\t\t\t\t\t R - 0x4 \
                                                           \n\t\t\t\t\t\t\t Ls - 0x8 \
                                                           \n\t\t\t\t\t\t\t Rs - 0x10 \
                                                           \n\t\t\t\t\t\t\t Lsr - 0x80 \
                                                           \n\t\t\t\t\t\t\t Rsr - 0x100 ", NULL },
        { "extpp_basslevel", 0, 0, G_OPTION_ARG_DOUBLE, &extpp_basslevel,
          "Selects the TruBass HDX Bass Level. The control sets the amount of bass added to the input audio. \
                                                           \t\t\t\tDefault : 0  Range:0.001 -1 ", NULL },
        { "extpp_dynamics", 0, 0, G_OPTION_ARG_DOUBLE, &extpp_dynamics,
          "Sets the maximum ratio of volume boost in the internal compressor mode\t\t\t\tDefault : 0  Range:0.001 -1 ", NULL },
        { "extpp_speakersize", 0, 0, G_OPTION_ARG_INT, &extpp_speakersize,
          "Selects the TruBass HDX Speaker size.This control is normally set to a value near the cutoff frequency of the speaker\t\t\t\tDefault : 0 \
                                                           \n\t\t\t\t\t\t\t \
                                                           \n\t\t\t\t\t\t\t 0:40Hz \
                                                           \n\t\t\t\t\t\t\t 1:60Hz \
                                                           \n\t\t\t\t\t\t\t 2:80Hz \
                                                           \n\t\t\t\t\t\t\t 3:100Hz [default] \
                                                           \n\t\t\t\t\t\t\t 4:120Hz \
                                                           \n\t\t\t\t\t\t\t 5:150Hz \
                                                           \n\t\t\t\t\t\t\t 6:200Hz  \
                                                           \n\t\t\t\t\t\t\t 7:250Hz  \
                                                           \n\t\t\t\t\t\t\t 8:300Hz \
                                                           \n\t\t\t\t\t\t\t 9:400Hz  \
                                                           \n\t\t\t\t\t\t\t 10:500Hz  \
                                                           \n\t\t\t\t\t\t\t 11:600Hz  \
                                                           \n\t\t\t\t\t\t\t 12:Custom  ",NULL },
        { "sink-name", 0, 0, G_OPTION_ARG_STRING, &sink_name,
          "Pulsesink device. See \"--print\" option for available devices. Default : \"offload0\"", NULL },
        { "enable-ttp", 0, 0, G_OPTION_ARG_INT, &ttp_enabled, "0 - ttp disabled\t\t1 - ttp enabled\t\tDefault : 1", "[0/1]" },
        { "tlength", 0, 0, G_OPTION_ARG_INT, &tlength, "set pulseaudio tlength in milliseconds"},
        { "print", 'p', 0, G_OPTION_ARG_NONE, &print_available_sink_devices_and_exit,
          "Print available sink devices and exit", NULL },
        { "dsd-path", 'd', 0, G_OPTION_ARG_INT, &dsd_path, "[1: Native DSD, 2: Non Native DSD]", NULL },
        { "disable-ddp-force-timeslice-decoding", 'd', 0, G_OPTION_ARG_NONE, &disable_ddp_force_timeslice_decoding,
          "Disable ddpdec force timeslice decoding", NULL },
        { "disable-flush-on-discont", 'k', 0, G_OPTION_ARG_NONE, &disable_flush_on_discont,
          "Disable flushing pipeline on discont", NULL },
        {"pcm-postproc-path",0,0, G_OPTION_ARG_INT, &pcm_postproc_path, "Choose the postprocessing path for pcm \
                                                                                        \n\t\t\t\t\t\t\t 0 - No post processing required \
                                                                                        \n\t\t\t\t\t\t\t 1 - Dolby-based-dap post processing \
                                                                                        \n\t\t\t\t\t\t\t 2 - Dts-based-virtualx post processing","[0/1/2]"},
        { "low-latency", 0, G_OPTION_FLAG_OPTIONAL_ARG, G_OPTION_ARG_CALLBACK, &low_latency_arg_parser,
          "Enable low-latency mode. Default: \"yes\" if there is no value for the parameter, or if the parameter is not set and the sink is \"offload-low-latency\", otherwise defaults to \"no\".", "[yes/no]"},
        { NULL }
};

static const char *source_type[] = { "HDMI", "SPDIF", "LINEIN" };

const char *server_introspection_xml = "<node>\n"

                                       "  <interface name='org.freedesktop.DBus.Introspectable'>\n"
                                       "    <method name='Introspect'>\n"
                                       "      <arg name='data' type='s' direction='out' />\n"
                                       "    </method>\n"
                                       "  </interface>\n"

                                       "  <interface name='com.qcom.dolby.harmonious.properties.DAP'>\n"
                                       "     <method name='Set'>\n"
                                       "       <arg name=\"interface_name\" type=\"s\" direction=\"in\"/>\n"
                                       "       <arg name=\"property_name\" type=\"s\" direction=\"in\"/>\n"
                                       "       <arg name=\"value\" type=\"v\" direction=\"in\"/>\n"
                                       "    </method>\n"
                                       "    <method name='Get'>\n"
                                       "       <arg name=\"interface_name\" type=\"s\" direction=\"in\"/>\n"
                                       "       <arg name=\"property_name\" type=\"s\" direction=\"in\"/>\n"
                                       "       <arg name=\"value\" type=\"v\" direction=\"out\"/>\n"
                                       "    </method>\n"

                                       "    <method name='GetAll'>\n"
                                       "      <arg name='properties' type='a{sv}' direction='out'/>\n"
                                       "    </method>\n"

                                       "    <method name='Quit'>\n"
                                       "      <arg name='properties' type=\"s\" direction='out'/>\n"
                                       "    </method>\n"
                                       "  </interface>\n"

                                       "  <interface name='com.qti.loopback.app.properties'>\n"
                                       "     <method name='Set'>\n"
                                       "       <arg name=\"interface_name\" type=\"s\" direction=\"in\"/>\n"
                                       "       <arg name=\"property_name\" type=\"s\" direction=\"in\"/>\n"
                                       "       <arg name=\"value\" type=\"v\" direction=\"in\"/>\n"
                                       "    </method>\n"
                                       "    <method name='Get'>\n"
                                       "       <arg name=\"interface_name\" type=\"s\" direction=\"in\"/>\n"
                                       "       <arg name=\"property_name\" type=\"s\" direction=\"in\"/>\n"
                                       "       <arg name=\"value\" type=\"v\" direction=\"out\"/>\n"
                                       "    </method>\n"

                                       "    <method name='GetAll'>\n"
                                       "      <arg name='properties' type='a{sv}' direction='out'/>\n"
                                       "    </method>\n"

                                       "    <method name='Quit'>\n"
                                       "      <arg name='properties' type=\"s\" direction='out'/>\n"
                                       "    </method>\n"
                                       "  </interface>\n"
                                       "  <interface name='com.qti.loopback.stream.config'>\n"
                                       "    <property name='DecSampleFreq' type=\"u\" access=\"read\">\n"
                                       "    </property>\n"
                                       "    <property name='DecChConfig' type=\"u\" access=\"readwrite\">\n"
                                       "    </property>\n"
                                       "    <property name='EnforcePCM' type=\"u\" access=\"write\">\n"
                                       "    </property>\n"

                                       "    <method name='DecodeRestart'>\n"
                                       "      <arg name=\"Format\" type=\"s\" direction=\"in\"/>\n"
                                       "    </method>\n"

                                       "    <signal name='DetectedFormat'>\n"
                                       "      <arg name=\"DetectedFormat\" type=\"s\" direction=\"out\"/>\n"
                                       "    </signal>\n"
                                       "  </interface>\n"

                                       "  <interface name='com.qti.loopback.stream.PCM.config'>\n"
                                       "    <property name='SamplingFreq' type=\"u\" access=\"read\">\n"
                                       "    </property>\n"
                                       "    <property name='ChConfig' type=\"u\" access=\"read\">\n"
                                       "    </property>\n"
                                       "    <property name='PCMZeroSampleLimit' type=\"u\" access=\"write\">\n"
                                       "    </property>\n"
                                       "    <property name='DTSCDSyncWordLimit' type=\"u\" access=\"write\">\n"
                                       "    </property>\n"
                                       "    <property name='UnknownPCMSampleCount' type=\"u\" access=\"write\">\n"
                                       "    </property>\n"
                                       "    <property name='sync' type=\"b\" access=\"write\">\n"
                                       "    </property>\n"
                                       "  </interface>\n"

                                       "</node>\n";

/*  G S T R E A M E R - P I P E L I N E
 *
 *                                                           GstBin (audio/x-IEC61937)
 *                                                  |---------------------------------------------|
 *                                                  |            |->     ddpdec     -> |          |
 *                        ------->dolbysreamdetect->| identity ->|-> matdec + thdec -> |-identity |--->|
 *                        |                         |            |->      dtsdec    -> |          |    |
 *                        |                         |---------------------------------------------|    |
 * pulsesrc -> capsfilter--                                                                            |---> pulsesink
 *                        |                                                                            |
 *                        |                                                                            |
 *                        ------------------------------(audio/x-raw)--------------------------------->|
 */

const DBusObjectPathVTable server_vtable = { .message_function = dlb_dbus_message_handler_cb };
const DBusObjectPathVTable stream_config_server_vtable = { .message_function = stream_config_dbus_message_handler_cb };
const DBusObjectPathVTable server_vtable_loop_back = { .message_function = loop_back_dbus_message_handler_cb };

int main (int argc, char *argv[])
{
    sd_test_cxt_t app_ctx;
    GstBus *bus;
    guint bus_watch_id;
    GstPad *pad;
    GList *devices;
    gchar *str;
    gboolean device_found = FALSE;
    GError *err = NULL;
    gchar **arg, **args = NULL;
    GOptionContext *ctx;
    GstStructure *props;
    DBusError dbus_err;
    int ret_val;

    dbus_error_init(&dbus_err);
    struct sched_param sp = {0};
    sp.sched_priority = 5;
    cpu_set_t cpuset;
    pthread_t thread = pthread_self();
    int ret;

    GST_DEBUG_CATEGORY_INIT(loopback_debug, "loop-back", 0, "loop-back");

    ctx = g_option_context_new("");
    g_option_context_add_main_entries(ctx, options, NULL );
    g_option_context_add_group(ctx, gst_init_get_option_group());
    if (!g_option_context_parse(ctx, &argc, &argv, &err)) {
        g_printerr("Error initializing: %s\n", GST_STR_NULL(err->message));
        g_option_context_free(ctx);
        g_clear_error(&err);
        return 1;
    }
    g_option_context_free(ctx);

    set_dbus_env_variables();

    if (latency == LATENCY_UNSET) {
        latency = (sink_name && (strcmp(sink_name, "offload0") == 0)) ?
                  LATENCY_NORMAL : LATENCY_LOW;
    }

    if (latency == LATENCY_LOW) {
        if (pthread_setschedparam(pthread_self(), SCHED_RR, &sp) != 0)
            g_printerr("ERROR: cannot set sched params!\n");

        CPU_ZERO(&cpuset);
        CPU_SET(1, &cpuset);
        CPU_SET(2, &cpuset);
        CPU_SET(3, &cpuset);
        ret = pthread_setaffinity_np(thread, sizeof(cpu_set_t), &cpuset);
        if (ret != 0)
            g_printerr("ERROR: cannot set sched affinitiy!\n");
    }

    if (format != GST_SOURCE_FORMAT_PCM && format != GST_SOURCE_FORMAT_IEC61937 &&
                format != GST_SOURCE_FORMAT_DSD && format != GST_SOURCE_FORMAT_ALL) {
        g_printerr("ERROR: Invalid argument --format : %d. Run with --help\n", format);
        exit(1);
    }

    if (source != GST_DEVICE_SOURCE_HDMI && source != GST_DEVICE_SOURCE_SPDIF && source != GST_DEVICE_SOURCE_LINEIN) {
        g_printerr("ERROR: Invalid argument --source : %d. Run with --help\n", source);
        exit(1);
    }

    if (dolby_graph != GST_GRAPH_TYPE_IIDK &&
            dolby_graph != GST_GRAPH_TYPE_DOLBY_DEC_DAP &&
            dolby_graph != GST_GRAPH_TYPE_DOLBY_DEC_ONLY ) {
        g_printerr("ERROR: Invalid argument --dolby-graph : %d. Run with --help\n", dolby_graph);
        exit(1);
    }

    if (dts_graph != GST_GRAPH_TYPE_DTSX_ONLY && dts_graph != GST_GRAPH_TYPE_DTSX_VIRTUALX) {
        g_printerr("ERROR: Invalid argument --dts-graph : %d. Run with --help\n", dolby_graph);
        exit(1);
    }

    GST_CAT_DEBUG(GST_CAT_DEFAULT, "Hello");
    /* Initialize gstreamer */
    gst_init(&argc, &argv);

    memset(&app_ctx, 0, sizeof(sd_test_cxt_t));

   GST_CAT_DEBUG(GST_CAT_DEFAULT," spkr mask set to %lld ",spkr_mask);
   if ( dolby_graph == GST_GRAPH_TYPE_DOLBY_DEC_DAP )
        GST_CAT_DEBUG(GST_CAT_DEFAULT," Graph is dec->dap : DAP can process only channel based content !");

    /* set dolby graph for IIDK mode ie. extended or regualar */
    if ( dolby_graph == GST_GRAPH_TYPE_IIDK ) {

      dolby_graph = get_dolby_graph_type(spkr_mask);
      if ( dolby_graph == GST_GRAPH_TYPE_DOLBY_DEC_DAP_OAR ) {
          if ( -1 == validate_extended_graph_spkr_mask(spkr_mask) ) {
               spkr_mask = GST_DOLBY_SPKR_MASK;
               GST_CAT_DEBUG(GST_CAT_DEFAULT,"Speaker-mask set to default 5.1.2 \n");
               dolby_graph = GST_GRAPH_TYPE_DOLBY_DEC_OAR_DAP;
               is_extended_graph=false;
          } else
               is_extended_graph = true;
      }
      else
          is_extended_graph=false;
    }

    if (print_available_sink_devices_and_exit) {
        print_available_audio_sink_device_names(argv[0], &app_ctx);
        return 0;
    }

    if (dsd_path == DSD_PATH_NATIVE)
        GST_CAT_DEBUG(GST_CAT_DEFAULT, "Native DSD path chosen");
    else if (dsd_path == DSD_PATH_NON_NATIVE)
        GST_CAT_DEBUG(GST_CAT_DEFAULT, "Non Native DSD path chosen");
    chosen_dsd_path = dsd_path;

    g_mutex_init(&mutex);

    /* Create gstreamer elements*/
    app_ctx.loop = g_main_loop_new(NULL, FALSE);

    /* Create gstreamer elements*/
    app_ctx.pipeline = gst_pipeline_new("pipeline");
    g_assert(app_ctx.pipeline);

    /* This mutex is used to wait for the condition signal used by "cond"
     * condition variable */
    g_mutex_init (&(app_ctx.decoder_components.mutex));
    /* This mutex is used to handle the callbacks of the deinterleave element:
     * pad-added and no-more-pads sequentially. */
    g_mutex_init (&(app_ctx.decoder_components.mutex_de_interleave));
    /* This condition variale is used for signalling when the required task
     * is completed. Dropping the EOS, all pads being created by deinterleave */
    g_cond_init (&(app_ctx.decoder_components.cond));
    app_ctx.is_current_stream_dual_mono = FALSE;

    GST_CAT_DEBUG(GST_CAT_DEFAULT, " TTP ENABLED : %d", ttp_enabled);
    if(ttp_enabled)
        gst_pipeline_use_clock(GST_PIPELINE (app_ctx.pipeline), NULL);

    if (ttp_enabled) {
        app_ctx.pulsesrc = gst_element_factory_make("pulsedirectsrc", "pulsesrc");
        g_assert(app_ctx.pulsesrc);
        GST_CAT_DEBUG(GST_CAT_DEFAULT, " capturing timestamps... ");
        g_object_set(G_OBJECT(app_ctx.pulsesrc), "capture-timestamp", TRUE, NULL);
    } else {
        app_ctx.pulsesrc = gst_element_factory_make("pulsesrc", "pulsesrc");
        g_assert(app_ctx.pulsesrc);
        g_object_ref_sink(app_ctx.pulsesrc);
    }

    app_ctx.stream_detect = gst_element_factory_make("dolbystreamdetect", "iec61937parser");
    //g_assert(app_ctx.stream_detect);
    if ( app_ctx.stream_detect ) {
        app_ctx.is_stream_detect_plugin_available = TRUE;
        if(ttp_enabled) {
            g_object_set(G_OBJECT(app_ctx.stream_detect), "interpolate-timestamp", TRUE, NULL );
        }
        if (disable_flush_on_discont) {
            g_object_set(G_OBJECT(app_ctx.stream_detect), "disable-flushing-on-discont", TRUE, NULL );
            GST_CAT_DEBUG(GST_CAT_DEFAULT,"flushing-on-discont is disabled\n");
        } else
            GST_CAT_DEBUG(GST_CAT_DEFAULT,"flushing-on-discont is enabled\n");
    } else {
        GST_CAT_WARNING(GST_CAT_DEFAULT, "Iec61937parser is not found! IEC Streams will be dropped ");
        app_ctx.stream_detect = gst_element_factory_make("identity","iec61937parser");
        app_ctx.is_stream_detect_plugin_available = FALSE;
    }

    g_object_ref_sink(app_ctx.stream_detect);

    app_ctx.pcm_stream_detect = gst_element_factory_make("pcmstreamdetect", "pcmdetector");
    if (!app_ctx.pcm_stream_detect) {
        GST_CAT_WARNING(GST_CAT_DEFAULT, "pcmdetector is not found! Adding identity element instead.");
        app_ctx.pcm_stream_detect = gst_element_factory_make("identity","pcmdetector");
    }

    g_object_ref_sink(app_ctx.pcm_stream_detect);

    app_ctx.pulsedirectsrc = gst_element_factory_make("pulsedirectsrc", "pulsedirectsrc");
    g_assert(app_ctx.pulsedirectsrc);
    g_object_ref_sink(app_ctx.pulsedirectsrc);

    /* Set encoding format to DSD */
    g_object_set(G_OBJECT(app_ctx.pulsedirectsrc), "encoding-format", "dsd", NULL );

    app_ctx.pulsedirectsink = gst_element_factory_make("pulsedirectsink", "pulsedirectsink");
    g_assert(app_ctx.pulsedirectsink);
    g_object_ref_sink(app_ctx.pulsedirectsink);

    /* Set tlength property for pulsedirectsink to DSD out buffer size */
    g_object_set(G_OBJECT(app_ctx.pulsedirectsink), "tlength", GST_DSD_NATIVE_SINK_BUFFERSIZE, "device", "offload0", NULL );

    app_ctx.avdec = gst_element_factory_make("avdec_dsd_msbf_planar", "avdec");
    g_assert(app_ctx.avdec);
    g_object_ref_sink(app_ctx.avdec);

    if (ttp_enabled) {
        g_object_set(G_OBJECT(app_ctx.pulsesrc), "provide-clock", FALSE, NULL );
    }
    else {
        if (latency == LATENCY_LOW)
            g_object_set(G_OBJECT(app_ctx.pulsesrc), "stream-flags", 0x0000220f, "buffer-time", (gint64)40000, "latency-time", (gint64)4000, NULL );
        else
            g_object_set(G_OBJECT(app_ctx.pulsesrc), "stream-flags", 0x0000220f, "buffer-time", (gint64)600000, NULL );
    }
    app_ctx.decoder_bin = create_decoder_bin(&app_ctx);
    g_assert(app_ctx.decoder_bin);

    app_ctx.capssetter = gst_element_factory_make("capssetter", "capssetter");
    g_assert(app_ctx.capssetter);
    g_object_ref_sink(app_ctx.capssetter);

    /* connect to the daemon bus */
    app_ctx.conn = dbus_bus_get(DBUS_BUS_SESSION, &dbus_err);

    if (!app_ctx.conn) {
        g_warning("Failed to get a session DBus connection: %s\n", dbus_err.message);
        dbus_error_free(&dbus_err);
    }

    app_ctx.app_conn = dbus_bus_get(DBUS_BUS_SESSION,&dbus_err);

    if ( !app_ctx.app_conn) {
        g_warning("Failed to get Dbus connection for loop-back: %s\n",dbus_err.message);
        dbus_error_free(&dbus_err);
    }

    if (app_ctx.conn != NULL ) {
        ret_val = dbus_bus_request_name(app_ctx.conn, "com.qcom.dolby.harmonious.properties.DAP",
                                        DBUS_NAME_FLAG_REPLACE_EXISTING, &dbus_err);
        if (ret_val != DBUS_REQUEST_NAME_REPLY_PRIMARY_OWNER) {
            g_warning("Failed to request name on bus for DAP: %s\n", dbus_err.message);
            dbus_error_free(&dbus_err);
        }

        if (!dbus_connection_register_object_path(app_ctx.conn, "/com/qcom/dolby/harmonious/properties/DAP",
                                                  &server_vtable, &app_ctx)) {
            g_warning("Failed to register a object path for '/com/qcom/dolby/harmonious/properties/DAP'\n");
            dbus_error_free(&dbus_err);
        }

        g_snprintf(global_bus_name, STREAM_CONFIG_BUS_NAME_WIDTH, "%s.%s.config",
                             STREAM_CONFIG_BUS_NAME_PREFIX, source_type[source]);

        ret_val = dbus_bus_request_name(app_ctx.conn, global_bus_name, DBUS_NAME_FLAG_REPLACE_EXISTING,
                                                                                             &dbus_err);
        if (ret_val != DBUS_REQUEST_NAME_REPLY_PRIMARY_OWNER) {
            g_warning("Failed to request name on bus for PCM stream detect: %s\n", dbus_err.message);
            dbus_error_free(&dbus_err);
        }

        if (!dbus_connection_register_object_path(app_ctx.conn, STREAM_CONFIG_OBJ_PATH,
                                                  &stream_config_server_vtable, &app_ctx)) {
            g_warning("Failed to register a object path for %s\n", STREAM_CONFIG_OBJ_PATH);
            dbus_error_free(&dbus_err);
        }

        /* set up the DBus connection to work in a GLib event loop */
        dbus_connection_setup_with_g_main(app_ctx.conn, NULL ); /* need to retain this when using loop back mainloop */
    }

    if (app_ctx.app_conn != NULL ) {
       ret_val = dbus_bus_request_name(app_ctx.app_conn,LOOP_BACK_APP_INTERFACE,
                                        DBUS_NAME_FLAG_REPLACE_EXISTING, &dbus_err);
        if (ret_val != DBUS_REQUEST_NAME_REPLY_PRIMARY_OWNER) {
            g_warning("Failed to request name on bus for loop-back app: %s\n", dbus_err.message);
            dbus_error_free(&dbus_err);
        }

        if (!dbus_connection_register_object_path(app_ctx.app_conn,LOOP_BACK_APP_OBJECT_PATH,
                                                  &server_vtable_loop_back, &app_ctx)) {
            g_warning("Failed to register a object path for '/com/qti/loopback/app/properties'\n");
            dbus_error_free(&dbus_err);
        }

        /* set up the DBus connection to work in a GLib event loop */
        dbus_connection_setup_with_g_main(app_ctx.app_conn, NULL ); /* need to retain this when using loop back mainloop */
    }

    if (dap_prop_initialize(&app_ctx.dap_props) != 0)
        g_warning("ERROR: unable initilize dap props\n");
    if (ddp_prop_initialize(&app_ctx.ddp_props) != 0)
        g_warning("ERROR: unable initilize ddp props\n");
    if (mat_prop_initialize(&app_ctx.mat_props) != 0)
        g_warning("ERROR: unable initilize mat props\n");
    if (thd_prop_initialize(&app_ctx.thd_props) != 0)
        g_warning("ERROR: unable initilize thd props\n");
    if (dtsx_prop_initialize(&app_ctx.dtsx_props) != 0)
        g_warning("ERROR: unable initilize dts props\n");



    GST_CAT_DEBUG(GST_CAT_DEFAULT,"virtual_mode : %d",virt_params.virt_mode);

    app_ctx.dap_props.static_params.virt_mode = virt_params.virt_mode;

    if (virt_params.virt_mode != GST_DOLBY_VIRT_MODE_DISABLE) {
        if (virt_params.front_angle != GST_DOLBY_VIRT_FRONT_ANGLE) {
            app_ctx.dap_props.static_params.front_angle = virt_params.front_angle;
        }
        if (virt_params.surr_angle != GST_DOLBY_VIRT_SURR_ANGLE) {
            app_ctx.dap_props.static_params.surr_angle = virt_params.surr_angle;
        }
        if (virt_params.rear_surr_angle != GST_DOLBY_VIRT_REAR_SURR_ANGLE) {
            app_ctx.dap_props.static_params.rear_surr_angle = virt_params.rear_surr_angle;
        }
        if (virt_params.height_angle != GST_DOLBY_VIRT_HIEGHT_ANGLE) {
            app_ctx.dap_props.static_params.height_angle = virt_params.height_angle;
        }
    }

    GST_CAT_DEBUG(GST_CAT_DEFAULT,"system_gain : %d",virt_params.system_gain);
    app_ctx.dap_props.dynamic_params.system_gain = virt_params.system_gain;


   GST_CAT_DEBUG(GST_CAT_DEFAULT," spkr mask set to %lld ",spkr_mask);
    /* update dap with all recent values */
    if (app_ctx.decoder_components.is_dap_plugin_available && dolby_graph != GST_GRAPH_TYPE_DOLBY_DEC_ONLY ) {
        GST_CAT_DEBUG(GST_CAT_DEFAULT, "update dap params");
        app_ctx.dap_props.static_params.speakers = spkr_mask;
         if ( GST_GRAPH_TYPE_DOLBY_DEC_DAP_OAR == dolby_graph ) {
             GST_CAT_DEBUG(GST_CAT_DEFAULT," Dolby graph is set to Extended, DAP properties will be set only if channel-based content \n");
         }
        /* For regular graph there is a limited set of speaker-mask, if the mask is not valid wil get
            set to 5.1.2 and OAR has to be updated*/
        if ( dolby_graph == GST_GRAPH_TYPE_DOLBY_DEC_OAR_DAP && dolby_graph == GST_GRAPH_TYPE_DOLBY_DEC_DAP  )
         spkr_mask = dlb_dap_update_static(&app_ctx.dap_props, &app_ctx.decoder_components,dolby_graph);
        else
            dlb_dap_update_static(&app_ctx.dap_props, &app_ctx.decoder_components,dolby_graph);
    }
    /* Update OAR speaker-bitfield property */
    if ( app_ctx.decoder_components.is_oar_plugin_available &&
          dolby_graph != GST_GRAPH_TYPE_DOLBY_DEC_ONLY &&
          dolby_graph != GST_GRAPH_TYPE_DOLBY_DEC_DAP  ) {
         guint64 speaker_bitfield= set_oar_speaker_bitfield(dolby_graph,spkr_mask,virt_params.virt_mode );
         GST_CAT_DEBUG(GST_CAT_DEFAULT," oar speaker bitfield set to %lld",speaker_bitfield);
         g_object_set(G_OBJECT(app_ctx.decoder_components.oar), "speaker-bitfield", speaker_bitfield, NULL);
         /* Set property only for extended graph.
            These properties are required to beset when
            the playback is channel based content */
         if ( dolby_graph == GST_GRAPH_TYPE_DOLBY_DEC_DAP_OAR ) {
            g_object_set(G_OBJECT(app_ctx.decoder_components.oar), "oamd-encode-enable", true,"upmixenable",true,NULL);
            GST_CAT_DEBUG(GST_CAT_DEFAULT, "OAR: oamd-encode-enable and upmixenable set to true" );
         }

    }

    if (ttp_enabled) {
        app_ctx.pulsesink = gst_element_factory_make("pulsedirectsink", "pulsesink");
        g_assert(app_ctx.pulsesink);
        props = gst_structure_from_string ("props,media.role=music", NULL);
        g_object_set(G_OBJECT(app_ctx.pulsesink), "timestamp", TRUE , "device", sink_name, NULL );
        GST_CAT_DEBUG(GST_CAT_DEFAULT, " tlength : %d", tlength);
        g_object_set(G_OBJECT(app_ctx.pulsesink), "tlength", tlength, NULL );
        g_object_set(G_OBJECT(app_ctx.pulsesink), "stream-properties", props, NULL);
    } else {
      app_ctx.pulsesink = gst_element_factory_make("pulsesink", "pulsesink");
      g_assert(app_ctx.pulsesink);
      g_object_ref_sink(app_ctx.pulsesink);
      props = gst_structure_from_string ("props,media.role=music", NULL);
      if (latency == LATENCY_LOW) {
        if (sink_name) {
            g_object_set(G_OBJECT(app_ctx.pulsesink), "stream-flags", 0x0000220b,
                         "buffer-time", (gint64)150000, "latency-time", (gint64)4000,
                         "sync", FALSE, "prebuf", (gint)0,
                         "device", sink_name,
                         "stream-properties", props, NULL );
        } else {
            g_object_set(G_OBJECT(app_ctx.pulsesink), "stream-flags", 0x0000220b,
                         "buffer-time", (gint64)150000, "latency-time", (gint64)4000,
                         "sync", FALSE, "prebuf", (gint)0,
                         "stream-properties", props, NULL );
        }
      } else {
        if (sink_name) {
          g_object_set(G_OBJECT(app_ctx.pulsesink), "stream-flags", 0x0000220b,
              "slave-method", 2,
              "device", sink_name,
              "stream-properties", props, NULL );
        } else {
          g_object_set(G_OBJECT(app_ctx.pulsesink), "stream-flags", 0x0000220b,
              "slave-method", 2,
              "stream-properties", props, NULL );
        }
      }
      gst_structure_free (props);
    }
    GST_CAT_DEBUG(GST_CAT_DEFAULT, "Playback on pulsesink [%s]", sink_name);

    app_ctx.capsfilter = gst_element_factory_make("capsfilter", "capsfilter");
    g_assert(app_ctx.capsfilter);
    g_object_ref_sink(app_ctx.capsfilter);

    /* add elements to pipeline */
    gst_bin_add(GST_BIN(app_ctx.pipeline), app_ctx.pulsesrc);
    gst_bin_add(GST_BIN(app_ctx.pipeline), app_ctx.capsfilter);
    gst_bin_add(GST_BIN(app_ctx.pipeline), app_ctx.stream_detect);
    gst_bin_add(GST_BIN(app_ctx.pipeline), app_ctx.pulsesink);

    /* link elements */
    gst_element_link_pads(app_ctx.pulsesrc, "src", app_ctx.capsfilter, "sink");
    gst_element_link_pads(app_ctx.capsfilter, "src", app_ctx.stream_detect, "sink");
    app_ctx.cur_stream_type = GST_STREAM_TYPE_ENCODED;

    /* Attach probe to monitor caps change of iec61937 parser*/
    pad = gst_element_get_static_pad(app_ctx.stream_detect, "src");
    gst_pad_add_probe(pad, GST_PAD_PROBE_TYPE_BLOCK | GST_PAD_PROBE_TYPE_EVENT_DOWNSTREAM, sd_pad_probe_event_cb_caps,
    &app_ctx, NULL );
    gst_object_unref(pad);

    /* Attach probe to monitor caps change of pcm stream detector*/
    pad = gst_element_get_static_pad(app_ctx.pcm_stream_detect, "src");
    gst_pad_add_probe(pad, GST_PAD_PROBE_TYPE_BLOCK | GST_PAD_PROBE_TYPE_EVENT_DOWNSTREAM, sd_pad_probe_event_cb_pcm_detect,
    &app_ctx, NULL );
    gst_object_unref(pad);

    if(!ttp_enabled) {
        /* Attach probe to monitor caps change of pulsesink*/
        pad = gst_element_get_static_pad(app_ctx.pulsesink, "sink");
        gst_pad_add_probe(pad, GST_PAD_PROBE_TYPE_BLOCK | GST_PAD_PROBE_TYPE_EVENT_DOWNSTREAM, sd_pad_probe_event_cb_pulsesink,
        &app_ctx, NULL );
        gst_pad_add_probe(pad, GST_PAD_PROBE_TYPE_EVENT_FLUSH, sd_pad_probe_flush_cb_pulsesink, &app_ctx, NULL );
        gst_object_unref(pad);
    } else {
        /* Drop flush events in ttp usecase for now, as there is an assertion seen in pulsedirectsink */
        pad = gst_element_get_static_pad(app_ctx.pulsesink, "sink");
        gst_pad_add_probe(pad, GST_PAD_PROBE_TYPE_EVENT_FLUSH, sd_pad_probe_flush_cb_pulsesink, &app_ctx, NULL );
        gst_object_unref(pad);
    }

    /* we add a message handler */
    bus = gst_pipeline_get_bus(GST_PIPELINE(app_ctx.pipeline));
    bus_watch_id = gst_bus_add_watch(bus, pipeline_bus_call, &app_ctx);
    gst_object_unref(bus);
    gst_element_set_state(app_ctx.pipeline, GST_STATE_NULL);

    /* Setup monitor */
    app_ctx.monitor = setup_audio_source_device_monitor(&app_ctx);

    /* Probe for devices */
    device_found = probe_audio_source_devices(&app_ctx);
    if (!device_found) {
        GST_CAT_DEBUG(GST_CAT_DEFAULT, "No devices connected!");
    }

    GST_CAT_DEBUG(GST_CAT_DEFAULT, "Monitoring for %s devices, waiting for devices to be removed or "
                  "new devices to be added to start the playback on pulsesink [%s]...",
                  source_type[source], sink_name);
    g_main_loop_run(app_ctx.loop);
    g_mutex_clear (&(app_ctx.decoder_components.mutex));
    g_mutex_clear (&(app_ctx.decoder_components.mutex_de_interleave));
    g_cond_clear (&(app_ctx.decoder_components.cond));

    /* Out of the main loop, clean up nicely */
    GST_CAT_DEBUG(GST_CAT_DEFAULT, "Decoding complete..\n");
    gst_element_set_state(app_ctx.pipeline, GST_STATE_NULL);

    g_source_remove(app_ctx.monitor_watch_id);
    gst_device_monitor_stop(app_ctx.monitor);
    gst_object_unref(app_ctx.monitor);

    GST_CAT_DEBUG(GST_CAT_DEFAULT, "Deleting pipeline\n");
    g_source_remove(bus_watch_id);
    gst_object_unref(GST_OBJECT(app_ctx.pipeline));
    g_main_loop_unref(app_ctx.loop);
    cleanup(&app_ctx);
    return 0;
}

const char *codec_type_to_string(gst_codec_type_t codec_type) {
    switch (codec_type) {
        case GST_CODEC_TYPE_DDP:
            return "DDP";
        case GST_CODEC_TYPE_DD:
            return "DD";
        case GST_CODEC_TYPE_MAT:
            return "MAT";
        case GST_CODEC_TYPE_THD:
            return "THD";
        case GST_CODEC_TYPE_DTSX:
        case GST_CODEC_TYPE_DTS_CD:
            return "DTS";
        case GST_CODEC_TYPE_MP3:
            return "MP3";
        case GST_CODEC_TYPE_AAC:
            return "AAC";
        case GST_CODEC_TYPE_WMA:
            return "WMA";
        case GST_CODEC_TYPE_ALS:
            return "ALS";
        default:
            GST_CAT_DEBUG(GST_CAT_DEFAULT, "%s: Invalid codec type", __func__);
    }

    return NULL;
}

gboolean is_decoder_restart_valid(gst_codec_type_t codec_type, const char *decoder) {
    const char *codec_string = codec_type_to_string(codec_type);

    if (!g_strcmp0(decoder, codec_string)) {
        GST_CAT_DEBUG(GST_CAT_DEFAULT, "Restarting %s decoder", decoder);
        return TRUE;
    }

    return FALSE;
}

static const char *signature_from_basic_type (int type)
{
    switch (type) {
        case DBUS_TYPE_BOOLEAN: {
            return DBUS_TYPE_BOOLEAN_AS_STRING;
        }
        case DBUS_TYPE_BYTE: {
            return DBUS_TYPE_BYTE_AS_STRING;
        }
        case DBUS_TYPE_INT16: {
            return DBUS_TYPE_INT16_AS_STRING;
        }
        case DBUS_TYPE_UINT16: {
            return DBUS_TYPE_UINT16_AS_STRING;
        }
        case DBUS_TYPE_INT32: {
            return DBUS_TYPE_INT32_AS_STRING;
        }
        case DBUS_TYPE_UINT32: {
            return DBUS_TYPE_UINT32_AS_STRING;
        }
        case DBUS_TYPE_INT64: {
            return DBUS_TYPE_INT64_AS_STRING;
        }
        case DBUS_TYPE_UINT64: {
            return DBUS_TYPE_UINT64_AS_STRING;
        }
        case DBUS_TYPE_DOUBLE: {
            return DBUS_TYPE_DOUBLE_AS_STRING;
        }
        case DBUS_TYPE_STRING: {
            return DBUS_TYPE_STRING_AS_STRING;
        }
        case DBUS_TYPE_OBJECT_PATH: {
            return DBUS_TYPE_OBJECT_PATH_AS_STRING;
        }
        case DBUS_TYPE_SIGNATURE: {
            return DBUS_TYPE_SIGNATURE_AS_STRING;
        }
        default: {
            return "variant not found";
        }
    }
}

static void stream_config_dbus_send_basic_variant_reply (DBusConnection *c, DBusMessage *in_reply_to, int type, void *data)
{
    DBusMessage *reply = NULL;
    DBusMessageIter msg_iter;
    DBusMessageIter variant_iter;

    assert(c);
    assert(in_reply_to);
    assert(dbus_type_is_basic(type));
    assert(data);

    assert((reply = dbus_message_new_method_return(in_reply_to)));
    dbus_message_iter_init_append(reply, &msg_iter);
    assert(dbus_message_iter_open_container(&msg_iter, DBUS_TYPE_VARIANT, signature_from_basic_type(type),
                                            &variant_iter));
    assert(dbus_message_iter_append_basic(&variant_iter, type, data));
    assert(dbus_message_iter_close_container(&msg_iter, &variant_iter));
    assert(dbus_connection_send(c, reply, NULL));
    dbus_message_unref(reply);
}

static void stream_config_dbus_append_basic_variant (DBusMessageIter *iter, int type, void *data)
{
    DBusMessageIter variant_iter;

    assert(iter);
    assert(dbus_type_is_basic(type));
    assert(data);

    assert(dbus_message_iter_open_container(iter, DBUS_TYPE_VARIANT,
                    signature_from_basic_type(type), &variant_iter));
    assert(dbus_message_iter_append_basic(&variant_iter, type, data));
    assert(dbus_message_iter_close_container(iter, &variant_iter));
}


static void stream_config_dbus_append_basic_variant_dict_entry (DBusMessageIter *iter, const char *key, int type, void *data)
{
    DBusMessageIter new_entry_iter;

    assert(iter);
    assert(key);
    assert(dbus_type_is_basic(type));
    assert(data);

    assert(dbus_message_iter_open_container(iter, DBUS_TYPE_STRUCT, NULL, &new_entry_iter));
    assert(dbus_message_iter_append_basic(&new_entry_iter, DBUS_TYPE_STRING, &key));
    stream_config_dbus_append_basic_variant(&new_entry_iter, type, data);
    assert(dbus_message_iter_close_container(iter, &new_entry_iter));
}

gst_codec_type_t stream_config_get_actual_decoder(decoder_bin_t *comp_holder) {
    int32_t mat_val = 0;
    int32_t thd_val = 0;

    g_object_get(G_OBJECT(comp_holder->thdec), "stream-type", &thd_val, NULL);
    g_object_get(G_OBJECT(comp_holder->matdec), "stream-type", &mat_val, NULL);

    if ((mat_val == 2) || (mat_val == 3)) {
        return GST_CODEC_TYPE_MAT;
    } else if (mat_val == 1) {
        if ((thd_val == 0) || (thd_val == 1))
            return GST_CODEC_TYPE_THD;
    }
}

DBusHandlerResult stream_config_set_property (DBusConnection *conn, DBusMessage *msg, void *userdata) {
    DBusHandlerResult ret = DBUS_HANDLER_RESULT_HANDLED;
    int16_t prop_range = 0;
    sd_test_cxt_t *app_ctx = (sd_test_cxt_t *)userdata;
    gst_codec_type_t cur_codec_type;
    decoder_bin_t *comp_holder = (decoder_bin_t *) &app_ctx->decoder_components;
    gst_codec_type_t actual_decoder;
    const char* property = NULL;
    const char *property_interface = NULL;
    DBusMessageIter msg_iter, variant_iter;
    const char *ch_config = NULL;
    int32_t value = 0;
    gint retval = -1;
    const char *prop_str = NULL;
    bool enforce_pcm_value = false;

    assert(conn);
    assert(msg);
    assert(dbus_message_get_interface(msg));
    assert(dbus_message_get_member(msg));
    assert(dbus_message_get_signature(msg));

    dbus_message_iter_init(msg, &msg_iter);
    dbus_message_iter_get_basic(&msg_iter, &property_interface);
    dbus_message_iter_next(&msg_iter);
    dbus_message_iter_get_basic(&msg_iter, &property);

    /* check for property string */
    for (prop_range = 0; prop_range < STREAM_CONFIG_PROP_MAX_COUNT; prop_range++) {
        if (strcmp(stream_config_property_handlers[prop_range].property_name, property) == 0)
            break;
    }

    if (prop_range == STREAM_CONFIG_PROP_MAX_COUNT) {
        GST_CAT_DEBUG(GST_CAT_DEFAULT, "Invalid property");
        return DBUS_HANDLER_RESULT_NOT_YET_HANDLED;
    }

    dbus_message_iter_next(&msg_iter);

    if (prop_range == STREAM_CONFIG_PROP_ENFORCE_PCM) {
        dbus_message_iter_get_basic(&msg_iter, &enforce_pcm_value);
        app_ctx->enforce_pcm = enforce_pcm_value;

        if ((app_ctx->cur_stream_type == GST_STREAM_TYPE_ENCODED) ||
            (app_ctx->pcm_decoded_stream_type == GST_STREAM_TYPE_DTS_CD)) {
            if (app_ctx->enforce_pcm)
                GST_CAT_DEBUG(GST_CAT_DEFAULT, "Set mute on pulsesink");
            else
                GST_CAT_DEBUG(GST_CAT_DEFAULT, "Set un-mute on pulsesink");

            g_object_set(G_OBJECT(app_ctx->pulsesink), "mute", app_ctx->enforce_pcm, NULL );
        } else if (!(app_ctx->enforce_pcm)) {
            GST_CAT_DEBUG(GST_CAT_DEFAULT, "Set un-mute on pulsesink");
            g_object_set(G_OBJECT(app_ctx->pulsesink), "mute", app_ctx->enforce_pcm, NULL );
        }

        goto exit;
    } else if (prop_range == STREAM_CONFIG_PROP_SAMPLE_CNT_UNKNOWN_PCM) {
        dbus_message_iter_recurse(&msg_iter, &variant_iter);
        dbus_message_iter_get_basic(&variant_iter, &value);

        g_object_set(G_OBJECT(app_ctx->stream_detect), property, value, NULL );
        g_object_set(G_OBJECT(app_ctx->pcm_stream_detect), property, value, NULL );
        GST_CAT_DEBUG(GST_CAT_DEFAULT, "Set value %d to stream detector", value);

        goto exit;
    }

    /* Get active decoder */
    if ((app_ctx->cur_stream_type == GST_STREAM_TYPE_ENCODED) ||
        (app_ctx->pcm_decoded_stream_type == GST_STREAM_TYPE_DTS_CD)) {
        cur_codec_type = comp_holder->cur_codec_type;
    } else {
        GST_CAT_DEBUG(GST_CAT_DEFAULT, "No active decoder");
        return DBUS_HANDLER_RESULT_NOT_YET_HANDLED;
    }

    if ((cur_codec_type == GST_CODEC_TYPE_AAC) || (cur_codec_type == GST_CODEC_TYPE_MP3) ||
            (cur_codec_type == GST_CODEC_TYPE_WMA) || (cur_codec_type == GST_CODEC_TYPE_ALS) ||
            (app_ctx->cur_stream_type == GST_STREAM_TYPE_DSD)) {
        GST_CAT_DEBUG(GST_CAT_DEFAULT, "Not a Dolby/DTS stream running");
        return DBUS_HANDLER_RESULT_NOT_YET_HANDLED;
    }

    switch (prop_range) {
        case STREAM_CONFIG_PROP_CHANNEL_CONFIG:
            dbus_message_iter_recurse(&msg_iter, &variant_iter);
            dbus_message_iter_get_basic(&variant_iter, &value);
            prop_str = "channel-config";
            break;
        default:
            GST_CAT_DEBUG(GST_CAT_DEFAULT, "Invalid property");
            return DBUS_HANDLER_RESULT_NOT_YET_HANDLED;
    }

    if ((cur_codec_type == GST_CODEC_TYPE_DDP) || (cur_codec_type == GST_CODEC_TYPE_DD)) {
        g_object_set(G_OBJECT(comp_holder->ddpdec), prop_str, value, NULL );
    } else if ((cur_codec_type == GST_CODEC_TYPE_MAT) || (cur_codec_type == GST_CODEC_TYPE_THD)) {
        actual_decoder = stream_config_get_actual_decoder(comp_holder);

        if (actual_decoder == GST_CODEC_TYPE_MAT)
            g_object_set(G_OBJECT(comp_holder->matdec), prop_str, value, NULL );
        else if (actual_decoder == GST_CODEC_TYPE_THD)
            g_object_set(G_OBJECT(comp_holder->thdec), prop_str, value, NULL );
    } else if (cur_codec_type == GST_CODEC_TYPE_DTSX) {
        if(prop_range == STREAM_CONFIG_PROP_CHANNEL_CONFIG)
            prop_str = "spkrout";
        g_object_set(G_OBJECT(comp_holder->dtsxdec), prop_str, value, NULL );
    }

exit:
    dbus_connection_send(app_ctx->conn, dbus_message_new_method_return(msg), NULL);

    return ret;
}

DBusHandlerResult stream_config_getall_property (DBusMessage *msg, void *userdata) {
    DBusMessage *reply = NULL;
    DBusMessageIter msg_iter, dict_iter;
    sd_test_cxt_t *app_ctx = (sd_test_cxt_t *)userdata;
    uint32_t prop_val;
    uint32_t i = 0;
    gst_codec_type_t cur_codec_type;
    decoder_bin_t *comp_holder = (decoder_bin_t *) &app_ctx->decoder_components;
    const char *prop_str = NULL;
    gst_codec_type_t actual_decoder;

    assert(app_ctx);
    assert(app_ctx->conn);
    assert(msg);

    /* Get active decoder */
    if (app_ctx->cur_stream_type == GST_STREAM_TYPE_DSD) {
        GST_CAT_DEBUG(GST_CAT_DEFAULT, "current stream is of type DSD");
        if (dsd_path == DSD_PATH_NATIVE){
            GST_CAT_DEBUG(GST_CAT_DEFAULT, "DSD path is Native");
            return DBUS_HANDLER_RESULT_NOT_YET_HANDLED;
        }
    } else if ((app_ctx->cur_stream_type == GST_STREAM_TYPE_ENCODED) ||
        (app_ctx->pcm_decoded_stream_type == GST_STREAM_TYPE_DTS_CD)) {
        cur_codec_type = comp_holder->cur_codec_type;
    } else {
        GST_CAT_DEBUG(GST_CAT_DEFAULT, "No active decoder");
        return DBUS_HANDLER_RESULT_NOT_YET_HANDLED;
    }

    if ((cur_codec_type == GST_CODEC_TYPE_AAC) || (cur_codec_type == GST_CODEC_TYPE_MP3) ||
            (cur_codec_type == GST_CODEC_TYPE_WMA) || (cur_codec_type == GST_CODEC_TYPE_ALS)
            && (app_ctx->cur_stream_type != GST_STREAM_TYPE_DSD)) {
        GST_CAT_DEBUG(GST_CAT_DEFAULT, "Not a Dolby/DTS stream running");
        return DBUS_HANDLER_RESULT_NOT_YET_HANDLED;
    }

    /* Initialize DBus reply and open container for Key - Value pair */
    assert((reply = dbus_message_new_method_return(msg)));
    dbus_message_iter_init_append(reply, &msg_iter);
    assert(dbus_message_iter_open_container(&msg_iter, DBUS_TYPE_ARRAY, "(sv)", &dict_iter));

    /* Get values of all the Integrated Decdoer properties */
    for (i = 0; i < STREAM_CONFIG_PROP_MAX_COUNT; i++) {
        if (i == STREAM_CONFIG_PROP_CHANNEL_CONFIG) {
            prop_str = "channel-config";
            if ((app_ctx->cur_stream_type == GST_STREAM_TYPE_DSD) &&
                    (dsd_path == DSD_PATH_NON_NATIVE)) {
                prop_val = app_ctx->dsd_props.channels;
                goto exit;
            }
        } else if (i == STREAM_CONFIG_PROP_SAMPLING_RATE) {
            prop_str = "sample-rate";
            if ((app_ctx->cur_stream_type == GST_STREAM_TYPE_DSD) &&
                    (dsd_path == DSD_PATH_NON_NATIVE)) {
                prop_val = ((app_ctx->dsd_props.sample_rate) * (app_ctx->dsd_props.dsd_type))/8;
                goto exit;
            } else if (is_dts_codec(cur_codec_type)) {
                prop_str = "sampling-rate";
            }
        } else if (i == STREAM_CONFIG_PROP_OUT_SAMPLE_FREQ) {
            if ((app_ctx->cur_stream_type == GST_STREAM_TYPE_DSD) &&
                    (dsd_path == DSD_PATH_NON_NATIVE)) {
                /*Note : Since there is no post processing for DSD, this will be same as
                STREAM_CONFIG_PROP_SAMPLING_RATE and hence fall back to the same.If post
                processing is to be added for nonnative DSD in future, then will have to
                handle this accordingly.*/
                prop_val = ((app_ctx->dsd_props.sample_rate) * (app_ctx->dsd_props.dsd_type))/8;
                goto exit;
            }
        } else
            continue;

        if ((cur_codec_type == GST_CODEC_TYPE_DDP) || (cur_codec_type == GST_CODEC_TYPE_DD)) {
            g_object_get(G_OBJECT(comp_holder->ddpdec), prop_str, &(prop_val), NULL );
        } else if ((cur_codec_type == GST_CODEC_TYPE_MAT) || (cur_codec_type == GST_CODEC_TYPE_THD)) {
            actual_decoder = stream_config_get_actual_decoder(comp_holder);

            if (actual_decoder == GST_CODEC_TYPE_MAT)
                g_object_get(G_OBJECT(comp_holder->matdec), prop_str, &(prop_val), NULL );
            else if (actual_decoder == GST_CODEC_TYPE_THD)
                g_object_get(G_OBJECT(comp_holder->thdec), prop_str, &(prop_val), NULL );
        } else if (is_dts_codec(cur_codec_type)) {
            g_object_get(G_OBJECT(comp_holder->dtsxdec), prop_str, &(prop_val), NULL );
        }

exit:
        /* Add all property to container */
        switch (i) {
            case STREAM_CONFIG_PROP_SAMPLING_RATE:
            case STREAM_CONFIG_PROP_CHANNEL_CONFIG:
            case STREAM_CONFIG_PROP_OUT_SAMPLE_FREQ:
                stream_config_dbus_append_basic_variant_dict_entry(&dict_iter,
                    stream_config_property_handlers[i].property_name, DBUS_TYPE_UINT32, &(prop_val));

                break;
            default:
                GST_CAT_DEBUG(GST_CAT_DEFAULT, "Invalid property");
                return DBUS_HANDLER_RESULT_NOT_YET_HANDLED;
        }
    }

    assert(dbus_message_iter_close_container(&msg_iter, &dict_iter));
    assert(dbus_connection_send(app_ctx->conn, reply, NULL));
    dbus_message_unref(reply);
}

DBusHandlerResult stream_config_get_property (const char *property, DBusMessage *msg, void *userdata) {
    DBusHandlerResult ret = DBUS_HANDLER_RESULT_HANDLED;
    int16_t prop_range = 0;
    sd_test_cxt_t *app_ctx = (sd_test_cxt_t *)userdata;
    int32_t value;
    gst_codec_type_t cur_codec_type;
    decoder_bin_t *comp_holder = (decoder_bin_t *) &app_ctx->decoder_components;
    gst_codec_type_t actual_decoder;
    const char *prop_str = NULL;
    gboolean get_dap_out_freq = FALSE;
    gboolean get_virtualx_out_freq = FALSE;

    assert(msg);
    assert(app_ctx->conn);

    GST_CAT_DEBUG(GST_CAT_DEFAULT, "%s: key: %s", __func__, property);

    /* check for property string */
    for (prop_range = 0; prop_range < STREAM_CONFIG_PROP_MAX_COUNT; prop_range++) {
        if (strcmp(stream_config_property_handlers[prop_range].property_name, property) == 0)
            break;
    }

    if (prop_range == STREAM_CONFIG_PROP_MAX_COUNT) {
        GST_CAT_DEBUG(GST_CAT_DEFAULT, "Invalid property");
        return DBUS_HANDLER_RESULT_NOT_YET_HANDLED;
    }

    /* handle the get request for DSD type streams*/
    if (app_ctx->cur_stream_type == GST_STREAM_TYPE_DSD) {
        if (dsd_path == DSD_PATH_NON_NATIVE) {
            switch (prop_range) {
                case STREAM_CONFIG_PROP_OUT_SAMPLE_FREQ:
                    /*Note : Since there is no post processing for DSD, this will be same as
                    STREAM_CONFIG_PROP_SAMPLING_RATE and hence fall back to the same.If post
                    processing is to be added for nonnative DSD in future, then will have to
                    handle this accordingly.*/
                case STREAM_CONFIG_PROP_SAMPLING_RATE:
                    value =
                        ((app_ctx->dsd_props.sample_rate) * (app_ctx->dsd_props.dsd_type)) / 8;
                    break;
                case STREAM_CONFIG_PROP_CHANNEL_CONFIG:
                    value = app_ctx->dsd_props.channels;
                    break;
                default:
                    GST_CAT_DEBUG(GST_CAT_DEFAULT, "Invalid property for DSD");
                    return DBUS_HANDLER_RESULT_NOT_YET_HANDLED;
            }
            GST_CAT_DEBUG(GST_CAT_DEFAULT, "Property %s value in DSD decoder is %d",
                property, value);
            goto handle_prop;
        } else {
            GST_CAT_DEBUG(GST_CAT_DEFAULT, "DSD path is Native");
            return DBUS_HANDLER_RESULT_NOT_YET_HANDLED;
        }
    }

    if (prop_range == STREAM_CONFIG_PROP_ENFORCE_PCM) {
        GST_CAT_DEBUG(GST_CAT_DEFAULT, "Property %s has value is %d",
                                      property, app_ctx->enforce_pcm);
        stream_config_dbus_send_basic_variant_reply(app_ctx->conn, msg,
                            DBUS_TYPE_BOOLEAN, &(app_ctx->enforce_pcm));
    }

    /* Get active decoder */
    if ((app_ctx->cur_stream_type == GST_STREAM_TYPE_ENCODED) ||
        (app_ctx->pcm_decoded_stream_type == GST_STREAM_TYPE_DTS_CD)) {
        cur_codec_type = comp_holder->cur_codec_type;
    } else {
        GST_CAT_DEBUG(GST_CAT_DEFAULT, "No active decoder");
        return DBUS_HANDLER_RESULT_NOT_YET_HANDLED;
    }

    if (prop_range == STREAM_CONFIG_PROP_SAMPLING_RATE) {
        prop_str = "sample-rate";

        if (is_dts_codec(cur_codec_type))
            prop_str = "sampling-rate";
    } else if (prop_range == STREAM_CONFIG_PROP_CHANNEL_CONFIG) {
        prop_str = "channel-config";
    } else if (prop_range == STREAM_CONFIG_PROP_OUT_SAMPLE_FREQ) {
        prop_str = "out-sample-freq";

        if (!is_non_dolby_codec(cur_codec_type)) {
            get_dap_out_freq = TRUE;

            if ((comp_holder->is_dap_plugin_available == FALSE) ||
                    (dolby_graph == GST_GRAPH_TYPE_DOLBY_DEC_ONLY)) {
                prop_str = "sample-rate";
                get_dap_out_freq = FALSE;
            }
        } else if (is_dts_codec(cur_codec_type)) {
            get_virtualx_out_freq = TRUE;

            if ((comp_holder->is_soundx_plugin_available == FALSE) ||
                (comp_holder->is_mcdyn_plugin_available == FALSE) || (dts_graph == GST_GRAPH_TYPE_DTSX_ONLY)) {
                prop_str = "sampling-rate";
                get_virtualx_out_freq = FALSE;
            }
        } else if (cur_codec_type == GST_CODEC_TYPE_AAC || cur_codec_type == GST_CODEC_TYPE_MP3 ||
                    cur_codec_type == GST_CODEC_TYPE_WMA || cur_codec_type == GST_CODEC_TYPE_ALS) {
            get_dap_out_freq = TRUE;

            if (comp_holder->is_dap_plugin_available ==  FALSE || pcm_postproc_path == PCM_NO_POSTPROC) {
                get_dap_out_freq = FALSE;
            }
        }
    }

    if (prop_range == STREAM_CONFIG_PROP_OUT_SAMPLE_FREQ) {
        if ((!is_non_dolby_codec(cur_codec_type)) && (get_dap_out_freq)) {
            g_object_get(G_OBJECT(comp_holder->dap), prop_str, &value, NULL );
            GST_CAT_DEBUG(GST_CAT_DEFAULT, "Property %s value in DAP is %d", property, value);
            goto handle_prop;
        }

        if ((is_dts_codec(cur_codec_type)) && (get_virtualx_out_freq)) {
            g_object_get(G_OBJECT(comp_holder->soundx), prop_str, &value, NULL );
            GST_CAT_DEBUG(GST_CAT_DEFAULT, "Property %s value in SOUNDX is %d", property, value);
            goto handle_prop;
        }

        if ((cur_codec_type == GST_CODEC_TYPE_AAC || cur_codec_type == GST_CODEC_TYPE_MP3 ||
                cur_codec_type == GST_CODEC_TYPE_WMA || cur_codec_type == GST_CODEC_TYPE_ALS) && get_dap_out_freq) {
            g_object_get(G_OBJECT(comp_holder->dap), prop_str, &value, NULL );
            GST_CAT_DEBUG(GST_CAT_DEFAULT, "Property %s value in DAP is %d", property, value);
            goto handle_prop;
        }
    }

    if ((cur_codec_type == GST_CODEC_TYPE_DDP) || (cur_codec_type == GST_CODEC_TYPE_DD)) {
        g_object_get(G_OBJECT(comp_holder->ddpdec), prop_str, &value, NULL );
        GST_CAT_DEBUG(GST_CAT_DEFAULT, "Property %s value in DD/DDP decoder is %d",
                                                                   property, value);
    } else if ((cur_codec_type == GST_CODEC_TYPE_MAT) || (cur_codec_type == GST_CODEC_TYPE_THD)) {
        actual_decoder = stream_config_get_actual_decoder(comp_holder);

        if (actual_decoder == GST_CODEC_TYPE_MAT) {
            g_object_get(G_OBJECT(comp_holder->matdec), prop_str, &value, NULL );
            GST_CAT_DEBUG(GST_CAT_DEFAULT, "Property %s value in MAT decoder is %d",
                                                                    property, value);
        } else if (actual_decoder == GST_CODEC_TYPE_THD) {
            g_object_get(G_OBJECT(comp_holder->thdec), prop_str, &value, NULL );
            GST_CAT_DEBUG(GST_CAT_DEFAULT, "Property %s value in THD decoder is %d",
                                                                    property, value);
        }
    } else if (cur_codec_type == GST_CODEC_TYPE_DTSX) {
        if(prop_range == STREAM_CONFIG_PROP_CHANNEL_CONFIG)
            prop_str = "spkrout";
        g_object_get(G_OBJECT(comp_holder->dtsxdec), prop_str, &value, NULL );
        GST_CAT_DEBUG(GST_CAT_DEFAULT, "Property %s value in DTSX decoder is %d",
                                                                 property, value);
    } else if (cur_codec_type == GST_CODEC_TYPE_AAC || cur_codec_type == GST_CODEC_TYPE_MP3 ||
                cur_codec_type == GST_CODEC_TYPE_WMA || cur_codec_type == GST_CODEC_TYPE_ALS) {
        switch (prop_range) {
            case STREAM_CONFIG_PROP_OUT_SAMPLE_FREQ:
            //fallback to STREAM_CONFIG_PROP_SAMPLING_RATE because DAP is not present
            case STREAM_CONFIG_PROP_SAMPLING_RATE:
                value = comp_holder->decbin_params.sample_rate;
                break;
            case STREAM_CONFIG_PROP_CHANNEL_CONFIG:
                value = comp_holder->decbin_params.channels;
                break;
            default:
                GST_CAT_DEBUG(GST_CAT_DEFAULT, "Invalid property for AAC/MP3/WMA");
                return DBUS_HANDLER_RESULT_NOT_YET_HANDLED;
        }
        GST_CAT_DEBUG(GST_CAT_DEFAULT, "Property %s value in AAC/MP3/WMA decoder is %d",
                                                              property, value);
    }

handle_prop:
    switch (prop_range) {
        case STREAM_CONFIG_PROP_SAMPLING_RATE:
        case STREAM_CONFIG_PROP_OUT_SAMPLE_FREQ:
            stream_config_dbus_send_basic_variant_reply(app_ctx->conn, msg,
                                                  DBUS_TYPE_UINT32, &value);
        case STREAM_CONFIG_PROP_CHANNEL_CONFIG:
            stream_config_dbus_send_basic_variant_reply(app_ctx->conn, msg,
                                                  DBUS_TYPE_INT32, &value);
            break;
        default:
            GST_CAT_DEBUG(GST_CAT_DEFAULT, "Invalid property");
            return DBUS_HANDLER_RESULT_NOT_YET_HANDLED;
    }

    return ret;
}

DBusHandlerResult stream_config_restart_decoder (const char *decoder, DBusMessage *msg, void *userdata) {
    DBusHandlerResult ret = DBUS_HANDLER_RESULT_HANDLED;
    sd_test_cxt_t *app_ctx = (sd_test_cxt_t *)userdata;
    gst_stream_type_t cur_stream_type = GST_STREAM_TYPE_ERROR;
    GstElement *decoder_bin = NULL;

    assert(msg);
    assert(app_ctx->conn);

    GST_CAT_DEBUG(GST_CAT_DEFAULT, "%s: key: %s", __func__, decoder);

    /* Get active decoder */
    if(app_ctx->cur_stream_type == GST_STREAM_TYPE_PCM)
        cur_stream_type = app_ctx->pcm_decoded_stream_type;
    else
        cur_stream_type = app_ctx->cur_stream_type;

    /* Check whether requested decoder is active */
    switch (cur_stream_type) {
        case GST_STREAM_TYPE_ENCODED:
        case GST_STREAM_TYPE_DTS_CD:
            if (is_decoder_restart_valid(app_ctx->decoder_components.cur_codec_type, decoder)) {
                gst_element_set_state(app_ctx->pipeline, GST_STATE_NULL);

                /* Remove and add back decoder_bin */
                decoder_bin = gst_bin_get_by_name(GST_BIN(app_ctx->pipeline), "Decoder-Bin");
                if (decoder_bin != NULL) {
                    GST_DEBUG_OBJECT (app_ctx->pipeline, "removing %" GST_PTR_FORMAT, app_ctx->decoder_bin);
                    gst_element_set_state(app_ctx->decoder_bin, GST_STATE_NULL);
                    gst_bin_remove(GST_BIN(app_ctx->pipeline), app_ctx->decoder_bin);
                    g_object_unref(decoder_bin);
                }

                GST_DEBUG_OBJECT (app_ctx->pipeline, "adding %" GST_PTR_FORMAT, app_ctx->decoder_bin);
                gst_bin_add(GST_BIN(app_ctx->pipeline), app_ctx->decoder_bin);

                if (app_ctx->cur_stream_type == GST_STREAM_TYPE_ENCODED) {
                    GST_DEBUG_OBJECT(app_ctx->pipeline, "linking..iec61937parser->decoder_bin");
                    if (!gst_element_link_pads(app_ctx->stream_detect, "src", app_ctx->decoder_bin, "sink")) {
                        g_printerr("Could not link iec61937parser->decoder_bin\n");
                        exit(-1);
                    }
                } else if (app_ctx->pcm_decoded_stream_type == GST_STREAM_TYPE_DTS_CD) {
                    GST_DEBUG_OBJECT(app_ctx->pipeline, "linking..pcm_stream_detect->decoder_bin");
                    if (!gst_element_link_pads(app_ctx->pcm_stream_detect, "src", app_ctx->decoder_bin, "sink")) {
                        g_printerr("Could not link pcm_stream_detect->decoder_bin\n");
                        exit(-1);
                    }
                }

                GST_DEBUG_OBJECT(app_ctx->pipeline, "linking..decoder_bin->pulsesink");
                if (!gst_element_link_pads(app_ctx->decoder_bin, "src", app_ctx->pulsesink, "sink")) {
                    g_printerr("Could not link decoder_bin->pulsesink\n");
                    exit(-1);
                }

                gst_element_set_state(app_ctx->decoder_bin, GST_STATE_PLAYING);
                gst_element_set_state(app_ctx->pipeline, GST_STATE_PLAYING);

                break;
            } else {
                GST_CAT_DEBUG(GST_CAT_DEFAULT, "%s: Restart requested for inactive decoder", __func__);
                return DBUS_HANDLER_RESULT_NOT_YET_HANDLED;
            }
        case GST_STREAM_TYPE_DSD:
            if (dsd_path == DSD_PATH_NON_NATIVE) {
                gst_element_set_state(app_ctx->pipeline, GST_STATE_NULL);

                /* Remove and add back decoder bin */
                decoder_bin = gst_bin_get_by_name(GST_BIN(app_ctx->pipeline), "avdec");
                if (decoder_bin != NULL) {
                    GST_DEBUG_OBJECT (app_ctx->pipeline, "removing %" GST_PTR_FORMAT,
                        app_ctx->avdec);
                    gst_element_set_state(app_ctx->avdec, GST_STATE_NULL);
                    gst_bin_remove(GST_BIN(app_ctx->pipeline), app_ctx->avdec);
                    g_object_unref(decoder_bin);
                }

                GST_DEBUG_OBJECT (app_ctx->pipeline, "adding %" GST_PTR_FORMAT, app_ctx->avdec);
                gst_bin_add(GST_BIN(app_ctx->pipeline), app_ctx->avdec);

                GST_DEBUG_OBJECT(app_ctx->pipeline, "linking..capsfilter->avdec");
                if (!gst_element_link_pads(app_ctx->capsfilter, "src", app_ctx->avdec, "sink")) {
                    g_printerr("Could not link capsfilter->avdec\n");
                    exit(-1);
                }

                GST_DEBUG_OBJECT(app_ctx->pipeline, "linking..avdec->pulsesink");
                if (!gst_element_link_pads(app_ctx->avdec, "src", app_ctx->pulsesink, "sink")) {
                    g_printerr("Could not link avdec->pulsesink\n");
                    exit(-1);
                }

                gst_element_set_state(app_ctx->avdec, GST_STATE_PLAYING);
                gst_element_set_state(app_ctx->pipeline, GST_STATE_PLAYING);

                break;
            } else if (dsd_path == DSD_PATH_NATIVE) {
                GST_CAT_DEBUG(GST_CAT_DEFAULT,
                    "%s: Current DSD Path is Native and restart is not applicable", __func__);
                return DBUS_HANDLER_RESULT_NOT_YET_HANDLED;
            }
        default:
            GST_CAT_DEBUG(GST_CAT_DEFAULT, "%s: No active decoder", __func__);
            return DBUS_HANDLER_RESULT_NOT_YET_HANDLED;
    }

    dbus_connection_send(app_ctx->conn, dbus_message_new_method_return(msg), NULL);

    return ret;
}

DBusHandlerResult stream_config_dbus_message_handler_cb (DBusConnection *conn, DBusMessage *message, void *data) {
    DBusHandlerResult result;
    DBusMessage *reply = NULL;
    DBusError err;
    sd_test_cxt_t *app_ctx = (sd_test_cxt_t *) data;
    gst_stream_config_property_type interface_owner = GST_STREAM_CONFIG_PROP_UNKNOWN;
    const char error_name[STREAM_CONFIG_BUS_NAME_WIDTH];
    DBusMessageIter msg_iter, variant_iter;
    const char *property_interface = NULL;
    const char *property = NULL;
    const char *decoder = NULL;
    const char *dsd_chosen_path = NULL;

    assert(conn);
    assert(message);

    assert(dbus_message_get_interface(message));
    assert(dbus_message_get_member(message));
    assert(dbus_message_get_signature(message));

    GST_CAT_DEBUG(GST_CAT_DEFAULT, "Got D-Bus request: %s.%s on %s\n", dbus_message_get_interface(message),
                                          dbus_message_get_member(message), dbus_message_get_path(message));

    /* no memory allocated, need to free only error is set at some point */
    dbus_error_init(&err);
    dbus_message_iter_init(message, &msg_iter);

    /* check is valid method */
    if (dbus_message_is_method_call(message, DBUS_INTERFACE_INTROSPECTABLE, "Introspect")) {
        if (!(reply = dbus_message_new_method_return(message)))
            goto fail;

        dbus_message_append_args(reply, DBUS_TYPE_STRING, &server_introspection_xml, DBUS_TYPE_INVALID);
    } else if (dbus_message_is_method_call(message, DBUS_INTERFACE_PROPERTIES, "Set")) {
        /* Get property interface and property string from D-Bus message */
        dbus_message_iter_get_basic(&msg_iter, &property_interface);
        dbus_message_iter_next(&msg_iter);

        interface_owner = stream_config_get_interface_owner(property_interface);

        switch (interface_owner) {
            case GST_STREAM_CONFIG_PROP_PCM:
                return pcm_set_property(conn, message, app_ctx);
            case GST_STREAM_CONFIG_PROP_DDP:
                return ddp_set_property(conn, message, app_ctx);
            case GST_STREAM_CONFIG_PROP_MAT:
                return thd_set_property(conn, message, app_ctx);
            case GST_STREAM_CONFIG_PROP_DTSX:
                return dtsx_set_property(conn, message, app_ctx);
            case GST_STREAM_CONFIG_PROP_DTSX_PRO:
                return dtsx_pro_set_property(conn, message, app_ctx);
            case GST_STREAM_CONFIG_PROP_DAP:
                return dap_set_property(conn, message, app_ctx);
            case GST_STREAM_CONFIG_PROP_AAC:
                return aac_set_property(conn, message, app_ctx);
            case GST_STREAM_CONFIG_PROP_GLOBAL:
                return stream_config_set_property(conn, message, app_ctx);
            default:
                GST_CAT_DEBUG(GST_CAT_DEFAULT, "Invalid property interface received");
                break;
        }
    } else if (dbus_message_is_method_call(message, DBUS_INTERFACE_PROPERTIES, "Get")) {
        /* Get property interface and property string from D-Bus message */
        dbus_message_iter_get_basic(&msg_iter, &property_interface);
        dbus_message_iter_next(&msg_iter);
        dbus_message_iter_get_basic(&msg_iter, &property);

        interface_owner = stream_config_get_interface_owner(property_interface);

        switch (interface_owner) {
            case GST_STREAM_CONFIG_PROP_PCM:
                return pcm_get_property(property, message, app_ctx);
            case GST_STREAM_CONFIG_PROP_DDP:
                return ddp_get_property(conn, message, app_ctx);
            case GST_STREAM_CONFIG_PROP_MAT:
                return thd_get_property(conn, message, app_ctx);
            case GST_STREAM_CONFIG_PROP_DTSX:
                return dtsx_get_property(conn, message, app_ctx);
            case GST_STREAM_CONFIG_PROP_DTSX_PRO:
                return dtsx_pro_get_property(conn, message, app_ctx);
            case GST_STREAM_CONFIG_PROP_DAP:
                return dap_get_property(conn, message, app_ctx);
            case GST_STREAM_CONFIG_PROP_AAC:
                return aac_get_property(conn, message, app_ctx);
            case GST_STREAM_CONFIG_PROP_GLOBAL:
                return stream_config_get_property(property, message, app_ctx);
            case GST_STREAM_CONFIG_PROP_DSD:
                return dsd_get_property(property, message, app_ctx);
            default:
                GST_CAT_DEBUG(GST_CAT_DEFAULT, "Invalid property interface received");
                break;
        }
    } else if (dbus_message_is_method_call(message, DBUS_INTERFACE_PROPERTIES, "GetAll")) {
        /* Get property interface and property string from D-Bus message */
        dbus_message_iter_get_basic(&msg_iter, &property_interface);

        interface_owner = stream_config_get_interface_owner(property_interface);

        switch (interface_owner) {
            case GST_STREAM_CONFIG_PROP_PCM:
                return pcm_getall_property(message, app_ctx);
            case GST_STREAM_CONFIG_PROP_GLOBAL:
                return stream_config_getall_property(message, app_ctx);
            default:
                GST_CAT_DEBUG(GST_CAT_DEFAULT, "Invalid property interface received");
                break;
        }
    } else if (dbus_message_is_method_call(message, STREAM_CONFIG_INTERFACE, "DecRestart")) {
            /* Get property interface and property string from D-Bus message */
            dbus_message_iter_get_basic(&msg_iter, &decoder);

            return stream_config_restart_decoder(decoder, message, app_ctx);
    } else if (dbus_message_is_method_call(message, STREAM_CONFIG_INTERFACE, "DSDPath")) {
            /* Get property interface and property string from D-Bus message */
            dbus_message_iter_get_basic(&msg_iter, &dsd_chosen_path);

            if (!g_strcmp0(dsd_chosen_path, "Native"))
                chosen_dsd_path = DSD_PATH_NATIVE;
            else if (!g_strcmp0(dsd_chosen_path, "Non-Native"))
                chosen_dsd_path = DSD_PATH_NON_NATIVE;

            GST_CAT_DEBUG(GST_CAT_DEFAULT, "Chosen DSD path: %d %s", chosen_dsd_path,dsd_chosen_path);

            dbus_connection_send(app_ctx->conn, dbus_message_new_method_return(message), NULL);
            return DBUS_HANDLER_RESULT_HANDLED;
    } else {
        return DBUS_HANDLER_RESULT_NOT_YET_HANDLED;
    }

fail:
    if (dbus_error_is_set(&err)) {
        if (reply)
            dbus_message_unref(reply);

        reply = dbus_message_new_error(message, err.name, err.message);

        dbus_error_free(&err);
    }

    /* Send the reply which might be an error one too. */
    result = DBUS_HANDLER_RESULT_HANDLED;

    /* Return custom error when reply is not set */
    if (!reply) {
        g_snprintf(error_name, STREAM_CONFIG_BUS_NAME_WIDTH, "%s.%s", global_bus_name, "NotFound");

        reply = dbus_message_new_error(message, error_name, "Invalid Interface Requested");
        if (!dbus_connection_send(conn, reply, NULL ))
            result = DBUS_HANDLER_RESULT_NEED_MEMORY;

        dbus_message_unref(reply);
        return result;
    }

    if (!dbus_connection_send(conn, reply, NULL ))
        result = DBUS_HANDLER_RESULT_NEED_MEMORY;

    dbus_message_unref(reply);

    return result;
}

DBusHandlerResult dlb_dbus_message_handler_cb (DBusConnection *conn, DBusMessage *message, void *data)
{
    DBusHandlerResult result;
    DBusMessage *reply = NULL;
    DBusError err;
    sd_test_cxt_t *app_ctx = (sd_test_cxt_t *) data;
    gboolean quit = FALSE;

    GST_CAT_DEBUG(GST_CAT_DEFAULT, "Got D-Bus request: %s.%s on %s\n", dbus_message_get_interface(message),
                  dbus_message_get_member(message), dbus_message_get_path(message));

    /* no memory allocated, need to free only error is set at some point */
    dbus_error_init(&err);

    /* check is valid method */
    if (dbus_message_is_method_call(message, DBUS_INTERFACE_INTROSPECTABLE, "Introspect")) {

        if (!(reply = dbus_message_new_method_return(message)))
            goto fail;

        dbus_message_append_args(reply, DBUS_TYPE_STRING, &server_introspection_xml, DBUS_TYPE_INVALID);

    } else if (dbus_message_is_method_call(message, "com.qcom.dolby.harmonious.properties.DAP", "Set")
            || (!dbus_message_get_interface(message) && dbus_message_has_member(message, "Set"))) {

        return dap_set_property(conn, message, app_ctx);

    } else if (dbus_message_is_method_call(message, "com.qcom.dolby.harmonious.properties.DAP", "Get")
            || (!dbus_message_get_interface(message) && dbus_message_has_member(message, "Get"))) {

        return dap_get_property(conn, message, app_ctx);
    } else if (dbus_message_is_method_call(message, "com.qcom.dolby.harmonious.properties.DAP", "GetAll")) {

        return dap_get_all_properties(conn, message, app_ctx);
    } else if (dbus_message_is_method_call(message, "com.qcom.dolby.harmonious.properties.DAP", "Quit")) {
        GST_CAT_DEBUG(GST_CAT_DEFAULT, "Quitting...\n");
        /*
         * Quit() has no return values but a METHOD_RETURN
         * reply is required, so the caller will know the
         * method was successfully processed.
         */
        reply = dbus_message_new_method_return(message);
        quit = TRUE;
    } else
        return DBUS_HANDLER_RESULT_NOT_YET_HANDLED;

    fail: if (dbus_error_is_set(&err)) {
        if (reply)
            dbus_message_unref(reply);
        reply = dbus_message_new_error(message, err.name, err.message);
        dbus_error_free(&err);
    }

    /* allocated less memory */
    if (!reply)
        return DBUS_HANDLER_RESULT_NEED_MEMORY;

    /* Send the reply which might be an error one too. */
    result = DBUS_HANDLER_RESULT_HANDLED;
    if (!dbus_connection_send(conn, reply, NULL ))
        result = DBUS_HANDLER_RESULT_NEED_MEMORY;
    dbus_message_unref(reply);

    if (quit) {
        GST_CAT_DEBUG(GST_CAT_DEFAULT, "DBus server exiting...\n");
        g_main_loop_quit(app_ctx->loop);
    }
    return result;
}

DBusHandlerResult loop_back_dbus_message_handler_cb (DBusConnection *conn, DBusMessage *message, void *data)
{
    DBusHandlerResult result;
    DBusMessage *reply = NULL;
    DBusError err;
    sd_test_cxt_t *app_ctx = (sd_test_cxt_t *) data;
    gboolean quit = FALSE;

    GST_CAT_DEBUG(GST_CAT_DEFAULT, "Got D-Bus request: %s.%s on %s\n", dbus_message_get_interface(message),
                  dbus_message_get_member(message), dbus_message_get_path(message));

    /* no memory allocated, need to free only error is set at some point */
    dbus_error_init(&err);

    /* check is valid method */
    if (dbus_message_is_method_call(message, DBUS_INTERFACE_INTROSPECTABLE, "Introspect")) {

        if (!(reply = dbus_message_new_method_return(message)))
            goto fail;

        dbus_message_append_args(reply, DBUS_TYPE_STRING, &server_introspection_xml, DBUS_TYPE_INVALID);

    } else if (dbus_message_is_method_call(message,LOOP_BACK_APP_INTERFACE, "Set")
            || (!dbus_message_get_interface(message) && dbus_message_has_member(message, "Set"))) {

        return loop_back_app_set_property(conn, message,app_ctx);

    } else if (dbus_message_is_method_call(message, LOOP_BACK_APP_INTERFACE, "Get")
            || (!dbus_message_get_interface(message) && dbus_message_has_member(message, "Get"))) {

        return loop_back_app_get_property(conn, message);

    } else if (dbus_message_is_method_call(message, LOOP_BACK_APP_INTERFACE, "GetAll")) {

        return loop_back_app_get_all_properties(conn, message);

    } else if (dbus_message_is_method_call(message, LOOP_BACK_APP_INTERFACE, "Quit")) {

        GST_CAT_DEBUG(GST_CAT_DEFAULT, "Quitting...\n");
        /*
         * Quit() has no return values but a METHOD_RETURN
         * reply is required, so the caller will know the
         * method was successfully processed.
         */
        reply = dbus_message_new_method_return(message);
        quit = TRUE;
    } else
        return DBUS_HANDLER_RESULT_NOT_YET_HANDLED;

    fail: if (dbus_error_is_set(&err)) {
        if (reply)
            dbus_message_unref(reply);
        reply = dbus_message_new_error(message, err.name, err.message);
        dbus_error_free(&err);
    }

    /* allocated less memory */
    if (!reply)
        return DBUS_HANDLER_RESULT_NEED_MEMORY;

    /* Send the reply which might be an error one too. */
    result = DBUS_HANDLER_RESULT_HANDLED;
    if (!dbus_connection_send(conn, reply, NULL ))
        result = DBUS_HANDLER_RESULT_NEED_MEMORY;
    dbus_message_unref(reply);

    if (quit) {
        GST_CAT_DEBUG(GST_CAT_DEFAULT, "DBus server exiting...\n");
        g_main_loop_quit(app_ctx->loop);
    }
    return result;
}

static gst_stream_config_property_type stream_config_get_interface_owner(const char *interface)
{
    gst_stream_config_property_type ret = GST_STREAM_CONFIG_PROP_UNKNOWN;

    assert(interface);

    if (!strncmp(interface, PCM_STREAM_CONFIG_INTERFACE, strlen(PCM_STREAM_CONFIG_INTERFACE)))
        ret = GST_STREAM_CONFIG_PROP_PCM;
    else if (!strncmp(interface, DDP_STREAM_CONFIG_INTERFACE, strlen(STREAM_CONFIG_INTERFACE)))
        ret = GST_STREAM_CONFIG_PROP_DDP;
    else if (!strncmp(interface, MAT_STREAM_CONFIG_INTERFACE, strlen(STREAM_CONFIG_INTERFACE)))
        ret = GST_STREAM_CONFIG_PROP_MAT;
    else if (!strncmp(interface, DTSX_STREAM_CONFIG_INTERFACE, strlen(DTSX_STREAM_CONFIG_INTERFACE))
            && dts_enable_pro == 0)
        ret = GST_STREAM_CONFIG_PROP_DTSX;
    else if (!strncmp(interface, DTSX_PRO_STREAM_CONFIG_INTERFACE,
            strlen(DTSX_PRO_STREAM_CONFIG_INTERFACE)) && dts_enable_pro == 1)
        ret = GST_STREAM_CONFIG_PROP_DTSX_PRO;
    else if (!strncmp(interface, DAP_STREAM_CONFIG_INTERFACE, strlen(STREAM_CONFIG_INTERFACE)))
        ret = GST_STREAM_CONFIG_PROP_DAP;
    else if (!strncmp(interface, AAC_STREAM_CONFIG_INTERFACE,
                strlen(AAC_STREAM_CONFIG_INTERFACE)))
        ret = GST_STREAM_CONFIG_PROP_AAC;
    else if (!strncmp(interface, STREAM_CONFIG_INTERFACE, strlen(STREAM_CONFIG_INTERFACE)))
        ret = GST_STREAM_CONFIG_PROP_GLOBAL;
    else if (!strncmp(interface, DSD_STREAM_CONFIG_INTERFACE, strlen(DSD_STREAM_CONFIG_INTERFACE)))
        ret = GST_STREAM_CONFIG_PROP_DSD;

    return ret;
}

static void raise_pause_burst_signal(sd_test_cxt_t *app_ctx)
{
    DBusMessage *message = NULL;

    if (!(app_ctx->conn)) {
        GST_CAT_ERROR(GST_CAT_DEFAULT, "No valid D-BUS connection");
        return;
    }

    g_assert((message = dbus_message_new_signal(STREAM_CONFIG_OBJ_PATH, STREAM_CONFIG_INTERFACE,
              PAUSE_BURST_SIGNAL)));

    dbus_connection_send(app_ctx->conn, message, NULL);
    dbus_message_unref(message);
}

static gboolean is_non_dolby_codec(gst_codec_type_t codec_type)
{
    gboolean ret = FALSE;

    if ((codec_type == GST_CODEC_TYPE_DTSX) ||
         (codec_type == GST_CODEC_TYPE_DTS_CD) ||
         (codec_type == GST_CODEC_TYPE_MP3) ||
         (codec_type == GST_CODEC_TYPE_AAC) ||
         (codec_type == GST_CODEC_TYPE_WMA) ||
         (codec_type == GST_CODEC_TYPE_ALS))
        ret = TRUE;

    return ret;
}

static gboolean is_dts_codec (gst_codec_type_t codec_type)
{
    return (codec_type == GST_CODEC_TYPE_DTSX || codec_type == GST_CODEC_TYPE_DTS_CD);
}

static void new_dec_pad_cb(GstElement *decodebin, GstPad *pad, gpointer data)
{
    sd_test_cxt_t *app_ctx = (sd_test_cxt_t *) data;
    decoder_bin_t *comp_holder = (decoder_bin_t *) &app_ctx->decoder_components;
    GstPad *decbin_pad;
    GstCaps *caps;
    GstStructure *s;
    gchar *pad_name;

    pad_name = gst_pad_get_name(pad);

    /* Remember the name of the pad added to the decodebin element.
     * Currently used in case of dual mono feature only. */
    app_ctx->decbin_pad_name = gst_pad_get_name(pad);
    GST_DEBUG_OBJECT(comp_holder->decbin, "decbin padname is %s\n",
            app_ctx->decbin_pad_name);

    decbin_pad = gst_element_get_static_pad(comp_holder->decbin, pad_name);
    if (GST_PAD_IS_LINKED(decbin_pad)) {
        GST_DEBUG_OBJECT(comp_holder->decbin, "decbin is already linked, ignore linking");
        g_object_unref(decbin_pad);
        g_free(pad_name);
        return;
    }

    caps = gst_pad_get_current_caps(pad);
    s = gst_caps_get_structure(caps, 0);
    gst_structure_get_int(s, "rate", &comp_holder->decbin_params.sample_rate);
    gst_structure_get_int(s, "channels", &comp_holder->decbin_params.channels);

    /* Sending the Dual Mono Siganl only when the channel count from decoder
     * is "2" and also the audio parser has send the "isDualMono" signal.
     *
     * if not then the signal will be sent even for streams which has channel
     * count other than "2" as well. - Which is not the requirement for
     * Dual Mono FR. */
    if ((DUAL_MONO_CHANNEL_CONF_SUPPORT == comp_holder->decbin_params.channels)
            && (TRUE == app_ctx->is_current_stream_dual_mono)) {
        DBusMessage *message = NULL;
        g_assert((message = dbus_message_new_signal(STREAM_CONFIG_OBJ_PATH,
                        STREAM_CONFIG_INTERFACE,
                        STREAM_CONFIG_DUAL_MONO_DETECT_SIGNAL)));
        dbus_connection_send(app_ctx->conn, message, NULL);
        dbus_message_unref(message);
    }
    else {
        /* Resetting the flag so that the Get/Set for Channel configuration
         * should not be supported if stream being played is not a Dual Mono. */
        app_ctx->is_current_stream_dual_mono = FALSE;
    }

    if (pcm_postproc_path == PCM_DOLBY_DAP_POSTPROC) {
        GST_DEBUG_OBJECT(comp_holder->decbin, "linking..decbin->dolby_postproc_bin");
        if (!gst_element_link_pads(comp_holder->decbin, pad_name, comp_holder->dolby_postproc_bin, "sink")) {
            g_printerr("Could not link decbin->dolby_postproc_bin\n");
        }

        GST_DEBUG_OBJECT(comp_holder->decbin, "linking..dolby_postproc_bin->identity_sink");
        if (!gst_element_link_pads(comp_holder->dolby_postproc_bin, "src", comp_holder->identity_sink, "sink")) {
            g_printerr("Could not link dolby_postproc_bin -> identity_sink\n");
        }
    } else {
        GST_DEBUG_OBJECT(comp_holder->decbin, "linking..decbin->identity_sink");
        if (!gst_element_link_pads(comp_holder->decbin, pad_name, comp_holder->identity_sink, "sink")) {
            g_printerr("Could not link decbin->identity_sink\n");
        }
    }

    g_free(pad_name);
    return;

err:
    g_free(pad_name);
    exit(-1);
}


/*This function is generic for creating regular and extended graph
   -decoder->oar->dap (regular)
   -decoder->dap->oar (extended)

@PARAMETERS:
  dec ( type char *):
        The dec string determines what type of decoder has to be linked in graph.
        dec will be NULL if it is called from device_added() (pcm->encoded).

  init_flag:
       init_flag will be set only for default graph which is done when called
       from create_decoder_bin and if the graph gets updated. ie: via speaker-mask
       The following linking will take place whenevr this flag is set:
        ddpdec->oar->dolby_post_prcc_bin->identitysink , if regular
        ddpdec->dolby_postprocbin->oar->identity_sink , if extended

  is_regular_graph:
        links the graph components as per this flag.
        IF TRUE: extended graph , FALSE:regular graph

  is_graph_updated:
        This parameter is set when speaker-mask is updated
        vi a dbus. Based on the speakermask the graph is set
        to regular or extended graph

This function will be called from:
   1. create_decoder_bin:
         - to create initial graph' ddpdec'.
         - is_extended_graph will decide wether graph will be regular or extended
         - is_init_flag is used for this condition.
  2. swap_decoders_in_decoder_bin:
         - The linking of components ( decoder,oar,dolby-postproc-bin) will be done as per
             is_extended_graph flag.
         - The decoder for which the linking will be done, is passed as string to this function
  3. device_added:
         - Whenever there is a transition from PCM/DSD -> ENCODED
         - Whenever there is speaker-mask update and transition is
            from Regular to Extended or vice_versa.
            In this case, All the components will be removed and added as per
            the initial graph (ddpdec).
            The transition is handled by is_graph_updated flag.
            In scenario, where speaker-mask is updated by dbus but the
            playback is dtsx, then the graph updation will
            happen whenever the decoder is dolby.
*/
static void create_extended_or_regular_graph( sd_test_cxt_t *app_ctx, gboolean is_extended_graph ,char *dec)
{
    decoder_bin_t *comp_holder = (decoder_bin_t *) &app_ctx->decoder_components;
    GstElement *decoder;
    static int init_flag=1;

    /* This condition is hit whenever the spkr-mask gets updated via D-bus
        and the graph gets changed from regular-->extended and vice-versa.
        In that case always unlinking of elements in dolby_dts_bin happens
        and default graph is created.
        Later the graph changes by detecting the caps in
        swap_decoder_in_decoder_bin function */
    if ( is_graph_updated ) {
        GST_CAT_DEBUG(GST_CAT_DEFAULT,"unlinking dolby_dts_bin components ");
        if ( gst_bin_get_by_name(comp_holder->bin,"ddp_decoder") ) {
            GST_CAT_DEBUG(GST_CAT_DEFAULT," Removing ddpdec ..");
            gst_bin_remove(GST_BIN(comp_holder->bin),comp_holder->ddpdec);
        } else if ( gst_bin_get_by_name(comp_holder->bin,"mat_decoder") ) {
            GST_CAT_DEBUG(GST_CAT_DEFAULT," Removing matdec ..");
            gst_bin_remove(GST_BIN(comp_holder->bin),comp_holder->matdec);
            GST_CAT_DEBUG(GST_CAT_DEFAULT,"Removing thdec ...");
            gst_bin_remove(GST_BIN(comp_holder->bin),comp_holder->thdec);
        } else if ( gst_bin_get_by_name(comp_holder->bin,"dtsx_decoder") ) {
            GST_CAT_DEBUG(GST_CAT_DEFAULT," Removing dtsxdec ..");
            gst_bin_remove(GST_BIN(comp_holder->bin),comp_holder->dtsxdec);
        }
        gst_bin_add(GST_BIN(comp_holder->bin),comp_holder->ddpdec);
        if ( gst_bin_get_by_name(comp_holder->bin,"Virtualx-PostProc-Bin") )
            gst_bin_remove(GST_BIN(comp_holder->bin),comp_holder->virtualx_postproc_bin);
        if ( gst_bin_get_by_name(comp_holder->bin,"oar") )
            gst_bin_remove(GST_BIN(comp_holder->bin),comp_holder->oar);
        gst_bin_add(GST_BIN(comp_holder->bin),comp_holder->oar);
        if ( gst_bin_get_by_name(comp_holder->bin,"Dolby-PostProc-Bin") )
            gst_bin_remove(GST_BIN(comp_holder->bin),comp_holder->dolby_postproc_bin);
        gst_bin_add(GST_BIN(comp_holder->bin),comp_holder->dolby_postproc_bin);
        is_graph_updated=0;
        init_flag=1;
        /* create basic graph again */
        GST_CAT_DEBUG(GST_CAT_DEFAULT,"creating default graph again ...");
        GST_DEBUG_OBJECT(comp_holder->bin, "linking..identity_src->ddpdec");
        if (!gst_element_link_pads(comp_holder->identity_src, "src", comp_holder->ddpdec, "sink")) {
            g_printerr("Could not link identity_src to ddpdec\n");
            exit(-1);
        }
        create_extended_or_regular_graph(app_ctx,is_extended_graph,"ddpdec");
        gst_element_set_state(app_ctx->decoder_bin, GST_STATE_NULL);
        gst_element_set_state(app_ctx->decoder_bin, GST_STATE_PLAYING);
        comp_holder->cur_codec_type = GST_CODEC_TYPE_DDP;
        return;
    }

   /* Decoder is NULL determines, there is transition happening
      from PCM TO ENCODED or the speaker-mask has got updated.
      This cass will always be from device_added function
      The other possiblity is of ddpdec or thdec where
      components have to be connected as per graph ( is_extended_graph)
   */

    if ( dec != NULL ) {
        if ( !strcmp(dec,"ddpdec") ) {
            decoder=comp_holder->ddpdec;
        } else if ( !strcmp(dec,"thdec") ) {
            decoder=comp_holder->thdec;
        }
    } else {
        /* shift from pcm->encoded */
        decoder = NULL;
    }

    /* regular graph  */
    if ( !is_extended_graph ) {
        GST_CAT_DEBUG(GST_CAT_DEFAULT,"####### REGULAR GRAPH #######");
        if ( dec != NULL ) {
            /* Case when decoder is swapped or not yet linked.
               The decoder has to be linked to next
               component ie: OAR for regular graph
             */
            GST_DEBUG_OBJECT(comp_holder->bin, "linking..%s->oar",dec);
            if (!gst_element_link_pads(decoder, "src", comp_holder->oar, "sink")) {
                g_printerr("Could not link %s to oar\n",dec);
                exit(-1);
            }
        }

        if ( init_flag ) {
            GST_DEBUG_OBJECT(comp_holder->bin, "linking..oar->dolby_postproc_bin");
            if (!gst_element_link_pads(comp_holder->oar, "src", comp_holder->dolby_postproc_bin, "sink")) {
                g_printerr("Could not link oar to dolby_postproc_bin\n");
                exit(-1);
            }
        } else {
            /* If not, initial condition,
               if it is a dolbydecoder to be linked, check wether the current codec is not dtsx or non-dolby or not known (PCM->ENCODED),
               in that case oar has to be linked to dolby_postproc_bin since dts/non-dolby would have unlinked*/
            if ( dec != NULL ) {
                if ( is_non_dolby_codec(comp_holder->cur_codec_type) ) {
                    GST_DEBUG_OBJECT(comp_holder->bin, "linking..oar->dolby_postproc_bin");
                    if (!gst_element_link_pads(comp_holder->oar, "src", comp_holder->dolby_postproc_bin, "sink")) {
                        g_printerr("Could not link oar to dolby_postproc_bin\n");
                        exit(-1);
                    }
                }

            } else {
                /* To keep the log under pipeline */
                GST_DEBUG_OBJECT(app_ctx->pipeline,"linking..oar->dolby_postproc_bin");
                if (!gst_element_link_pads(comp_holder->oar, "src", comp_holder->dolby_postproc_bin, "sink")) {
                        g_printerr("Could not link oar to dolby_postproc_bin\n");
                        exit(-1);
                }

            }
        }

        if ( dec != NULL ) {
            if (  is_non_dolby_codec(comp_holder->cur_codec_type) || init_flag ) {
                GST_DEBUG_OBJECT(comp_holder->bin, "linking..dolby_postproc_bin->identity_sink");
                if (!gst_element_link_pads(comp_holder->dolby_postproc_bin, "src", comp_holder->identity_sink, "sink")) {
                    g_printerr("Could not link dolby_postproc_bin to identity_sink\n");
                    exit(-1);
                }
            }
        } else {
            GST_DEBUG_OBJECT(app_ctx->pipeline,"linking..dolby_postproc_bin->identity_sink");
            if (!gst_element_link_pads(comp_holder->dolby_postproc_bin, "src", comp_holder->identity_sink, "sink")) {
                    g_printerr("Could not link dolby_postproc_bin to identity_sink\n");
                    exit(-1);
            }
        }

    } else {
    /* extended graph */
        GST_CAT_DEBUG(GST_CAT_DEFAULT,"####### EXTENDED GRAPH #######");
        if ( dec != NULL ) {
            /* Case when decoder is swapped or not yet linked.
               The decoder has to be linked to next
               component ie: dolby_postproc_bin for extended graph
            */
           GST_DEBUG_OBJECT(comp_holder->bin, "linking.. %s->dolby_postproc_bin",dec);
           if (!gst_element_link_pads(decoder, "src", comp_holder->dolby_postproc_bin, "sink")) {
                g_printerr("Could not link %s to dolby_postproc_bin\n",dec);
                exit(-1);
            }
        } else {
           /* For PCM/DSD -> ENCODED case,
              The decoder has to be set as per-last playback.
              For Regular this was already handled in device_added callback
           */
           if ( comp_holder->cur_codec_type == GST_CODEC_TYPE_DD || comp_holder->cur_codec_type == GST_CODEC_TYPE_DDP ) {
               dec="ddpdec";
               decoder=comp_holder->ddpdec;
           } else if ( comp_holder->cur_codec_type == GST_CODEC_TYPE_MAT || comp_holder->cur_codec_type == GST_CODEC_TYPE_THD ) {
               dec="thdec";
               decoder=comp_holder->thdec;
           }
           GST_DEBUG_OBJECT(app_ctx->pipeline,"linking..%s->dolby_postproc_bin",dec);
           if (!gst_element_link_pads(decoder, "src", comp_holder->dolby_postproc_bin, "sink")) {
                g_printerr("Could not link %s to dolby_postproc_bin\n",dec);
                exit(-1);
            }
            dec=NULL;
        }

        if ( init_flag ) {
            GST_DEBUG_OBJECT(comp_holder->bin, "linking..dolby_postproc_bin->oar");
            if (!gst_element_link_pads(comp_holder->dolby_postproc_bin, "src", comp_holder->oar, "sink")) {
                g_printerr("Could not link dolby_postproc_bin to oar \n");
                exit(-1);
            }
        } else {
            if ( dec != NULL ) {
                if ( is_non_dolby_codec(comp_holder->cur_codec_type) )  {
                    GST_DEBUG_OBJECT(comp_holder->bin, "linking..dolby_postproc_bin->oar");
                    if (!gst_element_link_pads(comp_holder->dolby_postproc_bin, "src", comp_holder->oar, "sink")) {
                        g_printerr("Could not link dolby_postproc_bin to oar \n");
                        exit(-1);
                    }
                }
            } else {
                GST_DEBUG_OBJECT(app_ctx->pipeline,"linking..dolby_postproc_bin->oar");
                if (!gst_element_link_pads(comp_holder->dolby_postproc_bin, "src", comp_holder->oar, "sink")) {
                        g_printerr("Could not link dolby_postproc_bin to oar \n");
                        exit(-1);
                    }
            }
        }

        if ( dec != NULL ) {
             if ( is_non_dolby_codec(comp_holder->cur_codec_type) || init_flag ) {
                GST_DEBUG_OBJECT(comp_holder->bin, "linking..oar->identity_sink");
                    if (!gst_element_link_pads(comp_holder->oar, "src", comp_holder->identity_sink, "sink")) {
                        GST_CAT_DEBUG(GST_CAT_DEFAULT,"sink : %p",comp_holder->identity_sink);
                        g_printerr("Could not link oar to identity_sink\n");
                        exit(-1);
                    }
            }
        }
    }

    init_flag=0;
}


static GstElement *create_decoder_bin (sd_test_cxt_t *app_ctx)
{
    GstPad *pad;
    decoder_bin_t *comp_holder = (decoder_bin_t *) &app_ctx->decoder_components;
    /* create result bin */
    comp_holder->bin = gst_bin_new("Decoder-Bin");
    g_assert(comp_holder->bin);
    g_object_ref_sink(comp_holder->bin);

    /* create elements  */
    comp_holder->queue = gst_element_factory_make("queue", "queue");
    g_assert(comp_holder->queue);
    g_object_ref_sink(comp_holder->queue);
    g_object_set(G_OBJECT(comp_holder->queue), "max-size-time", (guint64) 30000000, NULL );

    comp_holder->ddpdec = gst_element_factory_make("ddpdec", "ddp_decoder");
    if (comp_holder->ddpdec) {
        g_object_ref_sink(comp_holder->ddpdec);
        if (!disable_ddp_force_timeslice_decoding)
            g_object_set(G_OBJECT(comp_holder->ddpdec), "force-timeslice-decoding", true, NULL );
        comp_holder->is_ddpdec_plugin_available = TRUE;
    } else {
        GST_CAT_WARNING(GST_CAT_DEFAULT, "Dolby Digital Plus decoder not found! All the ddp buffers will be dropped");
        comp_holder->ddpdec = gst_element_factory_make("valve", "ddp_decoder_valve");
        g_object_set(G_OBJECT(comp_holder->ddpdec), "drop", TRUE, NULL );
        g_object_ref_sink(comp_holder->ddpdec);
        comp_holder->is_ddpdec_plugin_available = FALSE;
    }

    comp_holder->matdec = gst_element_factory_make("matdec", "mat_decoder");
    if (comp_holder->matdec) {
        g_object_ref_sink(comp_holder->matdec);
        comp_holder->is_matdec_plugin_available = TRUE;
    } else {
        GST_CAT_WARNING(GST_CAT_DEFAULT, "Dolby MAT decoder not found! All the MAT buffers will be dropped");
        comp_holder->matdec = gst_element_factory_make("valve", "mat_decoder_valve");
        g_object_set(G_OBJECT(comp_holder->matdec), "drop", TRUE, NULL );
        g_object_ref_sink(comp_holder->matdec);
        comp_holder->is_matdec_plugin_available = FALSE;
    }

    comp_holder->thdec = gst_element_factory_make("thdec", "truehd_decoder");
    if (comp_holder->thdec) {
        g_object_ref_sink(comp_holder->thdec);
        comp_holder->is_thdec_plugin_available = TRUE;
    } else {
        comp_holder->thdec = gst_element_factory_make("identity", "truehd_decoder_passthrough");
        g_object_ref_sink(comp_holder->thdec);
        GST_CAT_WARNING(GST_CAT_DEFAULT, "Dolby TrueHD decoder not found! All the TrueHD buffers will be dropped");
        comp_holder->is_thdec_plugin_available = FALSE;
    }
    if (dts_disable_imax)
        comp_holder->dtsxdec = gst_element_factory_make("dtshddec", "dtshd_decoder");
    else if (dts_enable_pro)
        comp_holder->dtsxdec = gst_element_factory_make("dtsxprodec", "dtsxpro_decoder");
    else
        comp_holder->dtsxdec = gst_element_factory_make("dtsxdec", "dtsx_decoder");
    if (comp_holder->dtsxdec) {
        g_object_set(G_OBJECT(comp_holder->dtsxdec), "spkrout", dts_spkr_mask, NULL );
        if (!dts_disable_imax) {
            g_object_set(G_OBJECT(comp_holder->dtsxdec), "sett1ccmode", sett1ccmode, NULL );
            g_object_set(G_OBJECT(comp_holder->dtsxdec), "extpp_basslevel", extpp_basslevel, NULL );
            g_object_set(G_OBJECT(comp_holder->dtsxdec), "extpp_dynamics", extpp_dynamics, NULL );
            g_object_set(G_OBJECT(comp_holder->dtsxdec), "extpp_speakersize", extpp_speakersize, NULL );
            g_object_set(G_OBJECT(comp_holder->dtsxdec), "small-speaker-mask", tbhdx_small_spkr_mask, NULL );
        }
        if (dts_enable_pro) {
            struct dtsx_pro_dbus_handle * user =
                    (struct dtsx_pro_dbus_handle *) &app_ctx->dtsx_pro_props;
            /* store default/user_defined values for input option params */
            user->dynamic_params.b_directmode = directmode;
            user->dynamic_params.b_blindparma = blindparma;
            if (directmode == TRUE)
                g_object_set(G_OBJECT(comp_holder->dtsxdec), "enabledirectmode", TRUE, NULL);
            else
                g_object_set(G_OBJECT(comp_holder->dtsxdec), "disabledirectmode", TRUE, NULL);
            if (blindparma == TRUE)
                g_object_set(G_OBJECT(comp_holder->dtsxdec), "enableblindparma", TRUE, NULL);
            else
                g_object_set(G_OBJECT(comp_holder->dtsxdec), "disableblindparma", TRUE, NULL);

            g_object_set(G_OBJECT(comp_holder->dtsxdec), "nodialnorm", nodialnorm, NULL);
            g_object_set(G_OBJECT(comp_holder->dtsxdec), "sett1ccmode", sett1ccmode, NULL);
        }
        g_object_ref_sink(comp_holder->dtsxdec);
        comp_holder->is_dtsdec_plugin_available = TRUE;
    } else {
        GST_CAT_WARNING(GST_CAT_DEFAULT, "DTS decoder not found! All the dts buffers will be dropped");
        comp_holder->dtsxdec = gst_element_factory_make("valve", "dtsx_decoder_valve");
        g_object_set(G_OBJECT(comp_holder->dtsxdec), "drop", TRUE, NULL );
        g_object_ref_sink(comp_holder->dtsxdec);
        comp_holder->is_dtsdec_plugin_available = FALSE;
    }

    comp_holder->oar = gst_element_factory_make("oar", "oar");
    if (comp_holder->oar) {
        g_object_ref_sink(comp_holder->oar);
        g_object_set(G_OBJECT(comp_holder->oar), "speaker-bitfield", 1039, NULL );
        comp_holder->is_oar_plugin_available = TRUE;
    } else {
        GST_CAT_WARNING(GST_CAT_DEFAULT, "Dolby OAR not found! Atmos processing is disabled");
        comp_holder->oar = gst_element_factory_make("identity", "oar_passthrough");
        g_object_set(G_OBJECT(comp_holder->oar), "signal-handoffs", FALSE, NULL);
        g_object_ref_sink(comp_holder->oar);
        comp_holder->is_oar_plugin_available = FALSE;
    }

    comp_holder->decbin = gst_element_factory_make("decodebin", "decoderbin");
    if (comp_holder->decbin) {
        g_object_ref_sink(comp_holder->decbin);
        g_signal_connect(comp_holder->decbin, "pad-added", G_CALLBACK(new_dec_pad_cb), app_ctx);
        comp_holder->is_dec_bin_available = TRUE;
    } else {
        GST_CAT_WARNING(GST_CAT_DEFAULT, "Decode bin not found! All the non dolby encoded buffers will be dropped");
        comp_holder->decbin = gst_element_factory_make("valve", "decbin_parser_valve");
        g_object_set(G_OBJECT(comp_holder->decbin), "drop", TRUE, NULL );
        g_object_ref_sink(comp_holder->decbin);
        comp_holder->is_dec_bin_available = FALSE;
    }

    comp_holder->identity_src = gst_element_factory_make("identity", "identity_src");
    g_assert(comp_holder->identity_src);
    g_object_set(G_OBJECT(comp_holder->identity_src), "signal-handoffs", FALSE, NULL);

    comp_holder->identity_sink = gst_element_factory_make("identity", "identity_sink");
    g_assert(comp_holder->identity_sink);
    g_object_set(G_OBJECT(comp_holder->identity_sink), "signal-handoffs", FALSE, NULL);

    /* Create dolby post proc bin (audioresampler->datdownmix->dap) */
    create_dolby_postproc_bin(comp_holder);
    /* Create dtsx post proc bin (soundx->mcdyn) */
    create_virtualx_postproc_bin(comp_holder);

/* Create default graph */
     switch (dolby_graph) {
        case GST_GRAPH_TYPE_DOLBY_DEC_OAR_DAP:
        case GST_GRAPH_TYPE_DOLBY_DEC_DAP_OAR:
            if ( !is_extended_graph ) {
                    GST_CAT_DEBUG(GST_CAT_DEFAULT, "Creating graph : GST_GRAPH_TYPE_DOLBY_DEC_OAR_DAP (regular graph)");
            } else {
                    GST_CAT_DEBUG(GST_CAT_DEFAULT, "Creating graph : GST_GRAPH_TYPE_DOLBY_DEC_DAP_OAR (extended graph)");
            }
                GST_DEBUG_OBJECT (comp_holder->bin, "adding %" GST_PTR_FORMAT, comp_holder->identity_src);
                gst_bin_add(GST_BIN(comp_holder->bin), comp_holder->identity_src);
                GST_DEBUG_OBJECT (comp_holder->bin, "adding %" GST_PTR_FORMAT, comp_holder->ddpdec);
                gst_bin_add(GST_BIN(comp_holder->bin), comp_holder->ddpdec);
                GST_DEBUG_OBJECT (comp_holder->bin, "adding %" GST_PTR_FORMAT, comp_holder->oar);
                gst_bin_add(GST_BIN(comp_holder->bin), comp_holder->oar);
                GST_DEBUG_OBJECT (comp_holder->bin, "adding %" GST_PTR_FORMAT, comp_holder->dolby_postproc_bin);
                gst_bin_add(GST_BIN(comp_holder->bin), comp_holder->dolby_postproc_bin);
                GST_DEBUG_OBJECT (comp_holder->bin, "adding %" GST_PTR_FORMAT, comp_holder->identity_sink);
                gst_bin_add(GST_BIN(comp_holder->bin), comp_holder->identity_sink);


            GST_DEBUG_OBJECT(comp_holder->bin, "linking..identity_src->ddpdec");
            if (!gst_element_link_pads(comp_holder->identity_src, "src", comp_holder->ddpdec, "sink")) {
                g_printerr("Could not link identity_src to ddpdec\n");
                exit(-1);
            }
            create_extended_or_regular_graph(app_ctx,is_extended_graph,"ddpdec");
        break;
        case GST_GRAPH_TYPE_DOLBY_DEC_DAP:
                GST_CAT_DEBUG(GST_CAT_DEFAULT, "Creating graph : GST_GRAPH_TYPE_DOLBY_DEC_DAP");
                GST_DEBUG_OBJECT (comp_holder->bin, "adding %" GST_PTR_FORMAT, comp_holder->identity_src);
                gst_bin_add(GST_BIN(comp_holder->bin), comp_holder->identity_src);
                GST_DEBUG_OBJECT (comp_holder->bin, "adding %" GST_PTR_FORMAT, comp_holder->ddpdec);
                gst_bin_add(GST_BIN(comp_holder->bin), comp_holder->ddpdec);
                GST_DEBUG_OBJECT (comp_holder->bin, "adding %" GST_PTR_FORMAT, comp_holder->dolby_postproc_bin);
                gst_bin_add(GST_BIN(comp_holder->bin), comp_holder->dolby_postproc_bin);
                GST_DEBUG_OBJECT (comp_holder->bin, "adding %" GST_PTR_FORMAT, comp_holder->identity_sink);
                gst_bin_add(GST_BIN(comp_holder->bin), comp_holder->identity_sink);

            GST_DEBUG_OBJECT(comp_holder->bin, "linking..identity_src->ddpdec");
            if (!gst_element_link_pads(comp_holder->identity_src, "src", comp_holder->ddpdec, "sink")) {
                g_printerr("Could not link identity_src to ddpdec\n");
                exit(-1);
            }

            GST_DEBUG_OBJECT(comp_holder->bin, "linking..ddpdec->dolby_postproc_bin");
            if (!gst_element_link_pads(comp_holder->ddpdec, "src", comp_holder->dolby_postproc_bin, "sink")) {
                g_printerr("Could not link ddpdec to dolby_postproc_bin\n");
                exit(-1);
            }

            GST_DEBUG_OBJECT(comp_holder->bin, "linking..dolby_postproc_bin->identity_sink");
            if (!gst_element_link_pads(comp_holder->dolby_postproc_bin, "src", comp_holder->identity_sink, "sink")) {
                g_printerr("Could not link dolby_postproc_bin to identity_sink\n");
                exit(-1);
            }
        break;
        case GST_GRAPH_TYPE_DOLBY_DEC_ONLY:
            if ( !is_graph_updated ) {
                GST_CAT_DEBUG(GST_CAT_DEFAULT, "Creating graph : GST_GRAPH_TYPE_DOLBY_DEC_ONLY");
                GST_DEBUG_OBJECT (comp_holder->bin, "adding %" GST_PTR_FORMAT, comp_holder->identity_src);
                gst_bin_add(GST_BIN(comp_holder->bin), comp_holder->identity_src);
                GST_DEBUG_OBJECT (comp_holder->bin, "adding %" GST_PTR_FORMAT, comp_holder->ddpdec);
                gst_bin_add(GST_BIN(comp_holder->bin), comp_holder->ddpdec);
                GST_DEBUG_OBJECT (comp_holder->bin, "adding %" GST_PTR_FORMAT, comp_holder->identity_sink);
                gst_bin_add(GST_BIN(comp_holder->bin), comp_holder->identity_sink);
            }
            GST_DEBUG_OBJECT(comp_holder->bin, "linking..identity_src->ddpdec");
            if (!gst_element_link_pads(comp_holder->identity_src, "src", comp_holder->ddpdec, "sink")) {
                g_printerr("Could not link identity_src to ddpdec\n");
                exit(-1);
            }

            GST_DEBUG_OBJECT(comp_holder->bin, "linking..ddpdec->identity_sink");
            if (!gst_element_link_pads(comp_holder->ddpdec, "src", comp_holder->identity_sink, "sink")) {
                g_printerr("Could not link ddpdec to identity_sink\n");
                exit(-1);
            }
        break;
        default:
        break;
    }

    comp_holder->cur_codec_type = GST_CODEC_TYPE_DDP;

    /* ghost src and sink pads */
    pad = gst_element_get_static_pad(comp_holder->identity_src, "sink");
    gst_element_add_pad(comp_holder->bin, gst_ghost_pad_new("sink", pad));
    gst_object_unref(pad);

    pad = gst_element_get_static_pad(comp_holder->identity_sink, "src");
    gst_element_add_pad(comp_holder->bin, gst_ghost_pad_new("src", pad));
    gst_object_unref(pad);

    return comp_holder->bin;
}

static GstElement *create_virtualx_postproc_bin(decoder_bin_t *comp_holder)
{
    GstPad *pad;

    comp_holder->virtualx_postproc_bin = gst_bin_new("Virtualx-PostProc-Bin");
    g_assert(comp_holder->virtualx_postproc_bin);
    g_object_ref_sink(comp_holder->virtualx_postproc_bin);

    comp_holder->soundx = gst_element_factory_make("soundx", "soundx");
    if (comp_holder->soundx) {
        g_object_set(G_OBJECT(comp_holder->soundx), "soundx-out-mode", 4, NULL);
        comp_holder->is_soundx_plugin_available = TRUE;
    } else {
        GST_CAT_WARNING(GST_CAT_DEFAULT, "DTS Soundx not found! Soundx post processing is disabled");
        comp_holder->soundx = gst_element_factory_make("identity", "soundx_passthrough");
        comp_holder->is_soundx_plugin_available = FALSE;
    }

    comp_holder->mcdyn = gst_element_factory_make("mcdyn", "mcdynamics");
    if (comp_holder->mcdyn) {
        g_object_set(G_OBJECT(comp_holder->mcdyn), "mcd-mbhl-mvol-step", 100, NULL);
        comp_holder->is_mcdyn_plugin_available = TRUE;
    } else {
        GST_CAT_WARNING(GST_CAT_DEFAULT, "DTS mcdynamics not found! mcdynamics post processing is disabled");
        comp_holder->mcdyn = gst_element_factory_make("identity", "mcdynamics_passthrough");
        comp_holder->is_mcdyn_plugin_available = FALSE;
    }

    GST_DEBUG_OBJECT (comp_holder->virtualx_postproc_bin, "adding %" GST_PTR_FORMAT, comp_holder->soundx);
    gst_bin_add(GST_BIN(comp_holder->virtualx_postproc_bin), comp_holder->soundx);

    GST_DEBUG_OBJECT (comp_holder->virtualx_postproc_bin, "adding %" GST_PTR_FORMAT, comp_holder->mcdyn);
    gst_bin_add(GST_BIN(comp_holder->virtualx_postproc_bin), comp_holder->mcdyn);

    /* ghost src and sink pads for dolby_postproc_bin */
    pad = gst_element_get_static_pad(comp_holder->soundx, "sink");
    gst_element_add_pad(comp_holder->virtualx_postproc_bin, gst_ghost_pad_new("sink", pad));
    gst_object_unref(pad);
    pad = gst_element_get_static_pad(comp_holder->mcdyn, "src");
    gst_element_add_pad(comp_holder->virtualx_postproc_bin, gst_ghost_pad_new("src", pad));
    gst_object_unref(pad);

    GST_DEBUG_OBJECT(comp_holder->virtualx_postproc_bin, "linking..soundx->mcdyn");
    if (!gst_element_link_pads(comp_holder->soundx, "src", comp_holder->mcdyn, "sink")) {
        g_printerr("Could not link soundx to mcdyn \n");
        exit(-1);
    }

}

static GstElement *create_dolby_postproc_bin (decoder_bin_t *comp_holder)
{
    GstPad *pad;

    comp_holder->dolby_postproc_bin = gst_bin_new("Dolby-PostProc-Bin");
    g_assert(comp_holder->dolby_postproc_bin);
    g_object_ref_sink(comp_holder->dolby_postproc_bin);

    comp_holder->dap = gst_element_factory_make("dap", "dap");
    if (comp_holder->dap) {
        comp_holder->is_dap_plugin_available = TRUE;
    }
    else {
        GST_CAT_WARNING(GST_CAT_DEFAULT, "Dolby DAP not found! DAP post processing is disabled");
        comp_holder->dap = gst_element_factory_make("identity", "dap_passthrough");
        g_object_set(G_OBJECT(comp_holder->dap), "signal-handoffs", FALSE, NULL);
        comp_holder->is_dap_plugin_available = FALSE;
    }

    if (comp_holder->is_dap_plugin_available)
        comp_holder->datdownmix = gst_element_factory_make("datdownmix", "datdownmix");

    if (comp_holder->datdownmix == NULL) {
        comp_holder->datdownmix = gst_element_factory_make("identity", "datdownmix_passthrough");
        g_object_set(G_OBJECT(comp_holder->datdownmix), "signal-handoffs", FALSE, NULL);
    }

    if (comp_holder->is_dap_plugin_available)
        comp_holder->audioresampler = gst_element_factory_make("audioresampler", "audioresampler");

    if (comp_holder->audioresampler)
        g_object_set(G_OBJECT(comp_holder->audioresampler), "mode", 1, NULL );
    else {
        comp_holder->audioresampler = gst_element_factory_make("identity", "audioresampler_passthrough");
        g_object_set(G_OBJECT(comp_holder->audioresampler), "signal-handoffs", FALSE, NULL);
    }

    GST_DEBUG_OBJECT (comp_holder->dolby_postproc_bin, "adding %" GST_PTR_FORMAT, comp_holder->dap);
    gst_bin_add(GST_BIN(comp_holder->dolby_postproc_bin), comp_holder->dap);

    GST_DEBUG_OBJECT (comp_holder->dolby_postproc_bin, "adding %" GST_PTR_FORMAT, comp_holder->datdownmix);
    gst_bin_add(GST_BIN(comp_holder->dolby_postproc_bin), comp_holder->datdownmix);

    GST_DEBUG_OBJECT (comp_holder->dolby_postproc_bin, "adding %" GST_PTR_FORMAT, comp_holder->audioresampler);
    gst_bin_add(GST_BIN(comp_holder->dolby_postproc_bin), comp_holder->audioresampler);

    /* ghost src and sink pads for dolby_postproc_bin */
    pad = gst_element_get_static_pad(comp_holder->audioresampler, "sink");
    gst_element_add_pad(comp_holder->dolby_postproc_bin, gst_ghost_pad_new("sink", pad));
    gst_object_unref(pad);
    pad = gst_element_get_static_pad(comp_holder->dap, "src");
    gst_element_add_pad(comp_holder->dolby_postproc_bin, gst_ghost_pad_new("src", pad));
    gst_object_unref(pad);

    GST_DEBUG_OBJECT(comp_holder->dolby_postproc_bin, "linking..audioresampler->datdownmix");
    if (!gst_element_link_pads(comp_holder->audioresampler, "src", comp_holder->datdownmix, "sink")) {
        g_printerr("Could not link audioresampler to datdownmix\n");
        exit(-1);
    }

    GST_DEBUG_OBJECT(comp_holder->dolby_postproc_bin, "linking..datdownmix->dap");
    if (!gst_element_link_pads(comp_holder->datdownmix, "src", comp_holder->dap, "sink")) {
        g_printerr("Could not link datdownmix to dap\n");
        exit(-1);
    }
}


GstDeviceMonitor *setup_audio_source_device_monitor (sd_test_cxt_t *app_ctx)
{
    GstDeviceMonitor *monitor;
    GstBus *bus;
    GstCaps *caps;
    GList *devices;

    monitor = gst_device_monitor_new();

    bus = gst_device_monitor_get_bus(monitor);
    app_ctx->monitor_watch_id = gst_bus_add_watch(bus, device_monitor_bus_call, app_ctx);
    gst_object_unref(bus);

    if (format == GST_SOURCE_FORMAT_PCM || format == GST_SOURCE_FORMAT_ALL) {
        caps = gst_caps_new_empty_simple("audio/x-raw");
        gst_device_monitor_add_filter(monitor, "Audio/Source", caps);
        gst_caps_unref(caps);
    }

    if (format == GST_SOURCE_FORMAT_IEC61937 || format == GST_SOURCE_FORMAT_ALL) {
        caps = gst_caps_new_empty_simple("audio/x-iec61937");
        gst_device_monitor_add_filter(monitor, "Audio/Source", caps);
        gst_caps_unref(caps);
    }

    if (format == GST_SOURCE_FORMAT_DSD || format == GST_SOURCE_FORMAT_ALL) {
        caps = gst_caps_new_empty_simple("audio/x-dsd");
        gst_device_monitor_add_filter(monitor, "Audio/Source", caps);
        gst_caps_unref(caps);
    }

    gst_device_monitor_start(monitor);

    return monitor;
}

void *print_available_audio_sink_device_names (char *self_name, sd_test_cxt_t *app_ctx)
{
    GstDeviceMonitor *monitor;
    GstCaps *caps;
    GList *devices;
    gchar *str;
    gint count = 0;

    monitor = gst_device_monitor_new();

    caps = gst_caps_new_empty_simple("audio/x-raw");
    app_ctx->monitor_watch_id = gst_device_monitor_add_filter(monitor, "Audio/Sink", caps);
    gst_caps_unref(caps);

    gst_device_monitor_start(monitor);

    devices = gst_device_monitor_get_devices(monitor);
    if (devices != NULL ) {
        while (devices != NULL ) {
            GstDevice *device = devices->data;

            str = get_device_name(device);
            if (str) {
                count++;
                g_print("\nSink %d found -> %s\n", count, str);
                g_print("Usage : %s --sink-name=%s\n", self_name, str);
                g_free(str);
            }
            gst_object_unref(device);
            devices = g_list_delete_link(devices, devices);
        }
    }
    gst_device_monitor_stop(monitor);
    gst_object_unref(monitor);
}

static gchar *get_device_name (GstDevice * device)
{
    GString *device_name;
    GstElement *element;
    GstElement *pelement;
    GParamSpec **class_properties, *class_property;
    GValue prop_value = G_VALUE_INIT;
    GValue pvalue = G_VALUE_INIT;
    guint i, prop_count;
    GstElementFactory *element_factory;

    element = gst_device_create_element(device, NULL );

    if (!element)
        return NULL ;

    element_factory = gst_element_get_factory(element);
    if (!element_factory) {
        gst_object_unref(element);
        return NULL ;
    }

    if (!gst_plugin_feature_get_name(element_factory)) {
        gst_object_unref(element);
        return NULL ;
    }

    device_name = g_string_new("");

    pelement = gst_element_factory_create(element_factory, NULL );

    /* get paramspecs and show non-default properties */
    class_properties = g_object_class_list_properties(G_OBJECT_GET_CLASS(element), &prop_count);
    if (class_properties) {
        for (i = 0; i < prop_count; i++) {
            class_property = class_properties[i];

            if ((class_property->flags & G_PARAM_READWRITE) != G_PARAM_READWRITE)
                continue;
            if (g_strcmp0("device", class_property->name))
                continue;

            g_value_init(&prop_value, class_property->value_type);
            g_value_init(&pvalue, class_property->value_type);
            g_object_get_property(G_OBJECT(element), class_property->name, &prop_value);
            g_object_get_property(G_OBJECT(pelement), class_property->name, &pvalue);
            if (gst_value_compare(&prop_value, &pvalue) != GST_VALUE_EQUAL) {
                gchar *value_string = gst_value_serialize(&prop_value);

                if (!value_string) {
                    GST_WARNING("Unable to serialize property %s:%s", GST_OBJECT_NAME(element), class_property->name);
                    g_free(value_string);
                    goto next;
                } else {
                    g_string_append_printf(device_name, "%s", value_string);
                    g_free(value_string);
                    g_value_unset(&prop_value);
                    g_value_unset(&pvalue);
                    break;
                }
            }

            next: g_value_unset(&prop_value);
            g_value_unset(&pvalue);
        }
        g_free(class_properties);
    } else {
        GST_CAT_DEBUG(GST_CAT_DEFAULT, "Device name not found");
        g_string_free(device_name, TRUE);
        return NULL ;
    }

    if (i == prop_count) {
        g_string_free(device_name, TRUE);
        return NULL ;
    }

    gst_object_unref(element);
    gst_object_unref(pelement);

    return g_string_free(device_name, FALSE);
}

static void device_removed (sd_test_cxt_t *app_ctx)
{
    gst_element_set_state(app_ctx->pipeline, GST_STATE_NULL);
    app_ctx->device_status = GST_DEVICE_INACTIVE;
    GST_CAT_DEBUG(GST_CAT_DEFAULT, "Pipeline set to NULL");
}

static void handle_error_from_pipeline(sd_test_cxt_t *app_ctx)
{
    gst_element_set_state(app_ctx->pipeline, GST_STATE_NULL);
    app_ctx->device_status = GST_DEVICE_INACTIVE;
    GST_CAT_DEBUG(GST_CAT_DEFAULT, "Pipeline set to NULL");
}

static const char *stream_type_to_string(gst_stream_type_t stream_type, gst_codec_type_t codec_type) {
    switch (stream_type) {
        case GST_STREAM_TYPE_ENCODED:
            switch (codec_type) {
                case GST_CODEC_TYPE_DD:
                    return "DD";
                case GST_CODEC_TYPE_DDP:
                    return "DDP";
                case GST_CODEC_TYPE_MAT:
                    return "MAT";
                case GST_CODEC_TYPE_THD:
                    return "TrueHD";
                case GST_CODEC_TYPE_DTSX:
                    return "DTS";
                case GST_CODEC_TYPE_MP3:
                    return "MP3";
                case GST_CODEC_TYPE_AAC:
                    return "AAC";
                case GST_CODEC_TYPE_WMA:
                    return "WMA";
                case GST_CODEC_TYPE_ALS:
                    return "ALS";
                default:
                    return "ENCODED";
            }
        case GST_STREAM_TYPE_PCM:
            return "PCM";
        case GST_STREAM_TYPE_PCM_ZERO:
            return "PCM Zero";
        case GST_STREAM_TYPE_DTS_CD:
            return "DTS CD";
        case GST_STREAM_TYPE_DSD:
            return "DSD";
        case GST_STREAM_TYPE_ERROR:
            return "Unknown";
        default:
            return "INVALID";
    }
}

static void stream_type_changed(gst_stream_type_t new_stream_type, gst_codec_type_t codec_type, sd_test_cxt_t *app_ctx)
{
    DBusMessage *message = NULL;
    DBusMessageIter arg_i;
    const char *stream_type_string = NULL;
    gst_stream_type_t stream_type;
    int32_t mat_val = 0;
    int32_t thd_val = 0;
    int32_t obj_val = 0;
    int32_t media_type = 0;
    decoder_bin_t *comp_holder = (decoder_bin_t *) &app_ctx->decoder_components;

    g_assert(app_ctx);

    if (!(app_ctx->conn)) {
        GST_CAT_ERROR(GST_CAT_DEFAULT, "No valid D-BUS connection");
        return;
    }

    g_assert((message = dbus_message_new_signal(STREAM_CONFIG_OBJ_PATH, STREAM_CONFIG_INTERFACE, STREAM_CONFIG_FORMAT_SIGNAL)));

    stream_type_string = stream_type_to_string(new_stream_type, codec_type);

    if (new_stream_type == GST_STREAM_TYPE_ENCODED) {
        if ((codec_type == GST_CODEC_TYPE_MAT) || (codec_type == GST_CODEC_TYPE_THD)) {
            g_object_get(G_OBJECT(comp_holder->thdec), "stream-type", &thd_val, NULL);
            g_object_get(G_OBJECT(comp_holder->matdec), "stream-type", &mat_val, NULL);

            if (mat_val == 2) {
                stream_type_string = "MAT ATMOS";
            } else if (mat_val == 3) {
                stream_type_string = "MAT CH";
            } else if (mat_val == 1) {
                if (thd_val == 0)
                    stream_type_string = "THD CH";
                else if (thd_val == 1)
                    stream_type_string = "THD ATMOS";
            }
        } else if ((codec_type == GST_CODEC_TYPE_DD) || (codec_type == GST_CODEC_TYPE_DDP)) {
            g_object_get(G_OBJECT(comp_holder->ddpdec), "object-audio", &obj_val, NULL);
            g_object_get(G_OBJECT(comp_holder->ddpdec), "media-type", &media_type, NULL);

            if (media_type == 3) {
                if (obj_val == 1)
                    stream_type_string = "DD ATMOS";
                else if (obj_val == 0)
                    stream_type_string = "DD CH";
            } else if ( media_type == 4) {
                if (obj_val == 1)
                    stream_type_string = "DDP ATMOS";
                else if (obj_val == 0)
                    stream_type_string = "DDP CH";
            }
        }
    } else if (new_stream_type == GST_STREAM_TYPE_PCM) {
        if (app_ctx->pcm_decoded_stream_type == GST_STREAM_TYPE_DTS_CD)
            stream_type_string = "DTS CD";
    }

    dbus_message_iter_init_append(message, &arg_i);
    dbus_message_iter_append_basic(&arg_i, DBUS_TYPE_STRING, &(stream_type_string));

    dbus_connection_send(app_ctx->conn, message, NULL);

    dbus_message_unref(message);
}

static void get_dsd_props_from_caps(GstCaps *caps, sd_test_cxt_t *app_ctx)
{
    GstStructure *s = gst_caps_get_structure(caps, 0);
    gst_structure_get_int(s, "rate", &(app_ctx->dsd_props.sample_rate));
    gst_structure_get_int(s, "channels", &(app_ctx->dsd_props.channels));
    gst_structure_get_int(s, "dsd-type", &(app_ctx->dsd_props.dsd_type));
}

static GstCaps *set_dsd_non_native_caps(GstCaps *caps)
{
    GstStructure *structure = NULL;
    int32_t rate, dsd_type, channels;
    GstCaps *new_caps;

    structure = gst_caps_get_structure (caps, 0);
    gst_structure_get_int (structure, "rate", &rate);
    gst_structure_get_int (structure, "dsd-type", &dsd_type);
    gst_structure_get_int (structure, "channels", &channels);

    dsd_in_channels = channels;

    new_caps = gst_caps_new_simple("audio/x-dsd",
                                   "rate",  G_TYPE_INT, (rate * dsd_type) / 8,
                                   "channels", G_TYPE_INT, channels,
                                   "lsbf", G_TYPE_BOOLEAN, FALSE,
                                   "planar", G_TYPE_BOOLEAN, TRUE,
                                   "dsd-type", G_TYPE_INT, dsd_type,
                                   "non-native", G_TYPE_BOOLEAN, TRUE,
                                   "capture-frequency", G_TYPE_INT, rate,
                                   NULL);

    return new_caps;
}

static void set_dbus_env_variables() {
    FILE *fptr = NULL;
    char *line = NULL;
    size_t line_size;
    char *saveptr;
    char *var = NULL;
    char *val = NULL;

    if((fptr = fopen(DBUS_SESSION_FILE_PATH, "r")) == NULL) {
        GST_CAT_ERROR(GST_CAT_DEFAULT, "Failed to open dbus-session file");
        return;
    }
    while(getline(&line, &line_size, fptr) > 0) {
        if((var = strtok_r(line, "=", &saveptr)) == NULL || (val = strtok_r(NULL, "\n", &saveptr)) == NULL)
            break;
        if (setenv(var, val, 1) != 0) {
            GST_CAT_ERROR(GST_CAT_DEFAULT, "Unable to set D-Bus address");
        }
    }
    free(line);
    fclose(fptr);
}

static gint get_channel_position_from_string(gchar *str) {
    int i, position = GST_AUDIO_CHANNEL_POSITION_INVALID;

    for(i = 0; i < PA_MAX_CHANNEL_POSITION; i++) {
        if(!g_strcmp0(str, pa_gst_ch_pos_table[i].pa_pos_name)) {
            position = pa_gst_ch_pos_table[i].gst_pos;
            break;
        }
    }
    return position;
}

static guint64 get_channel_mask_from_channel_map(guint8 channels, GVariant *channel_map) {
    GVariantIter *channel_map_iter;
    gchar *str;
    GstAudioChannelPosition gst_channel_positions[channels];
    guint8 channel_index = 0;
    guint64 channel_mask = 0;

    g_variant_get(channel_map, "as", &channel_map_iter);
    while (g_variant_iter_loop(channel_map_iter, "s", &str)) {
        if(channel_index >= channels) {
            return 0;
        }
        gst_channel_positions[channel_index++] = get_channel_position_from_string(str);
    }

    if(channel_index >= channels && !gst_audio_channel_positions_to_mask(gst_channel_positions, channels, false, &channel_mask))
        GST_CAT_DEBUG(GST_CAT_DEFAULT, "Failed to get channel mask from positions");

    return channel_mask;
}

guint64 bytes_to_usec(guint64 length,  int rate, int channels, int bitdepth) {
      return (((guint64) (length / ((bitdepth/8) * channels)) * GST_MSECOND) / rate);
}

static GstCaps* get_caps_from_sample_spec(GVariant *device_info) {
    gchar *source_name;
    GVariantIter device_info_iter, config_iter, ss_iter;
    GVariant *device_config, *sample_spec;
    gchar *key;
    GVariant *value;
    guint32 sample_rate;
    guint8 channels;
    gchar *bit_width;
    gchar *bit_width_ucase;
    guint64 channel_mask = 0;
    gsize len;
    GstCaps *caps = NULL;
    gchar *encoding_format;
    GstAudioFormatInfo *info;
    gint bitdepth;
    gboolean is_4x = FALSE;
    guint64 buffer_size = 0;

    g_variant_iter_init(&device_info_iter, device_info);
    g_variant_iter_next(&device_info_iter, "s", &source_name);
    device_config = g_variant_iter_next_value(&device_info_iter);
    g_variant_iter_init(&config_iter, device_config);

   if(ttp_enabled) {
     caps = gst_caps_new_empty ();
     GstStructure *new_s;
     while (g_variant_iter_loop (&config_iter, "{sv}", &key, &value)) {
       if (!g_strcmp0(key, "SampleSpec")) {
         sample_spec = value;
         g_variant_iter_init (&ss_iter, sample_spec);
         while (g_variant_iter_loop (&ss_iter, "{sv}", &key, &value)) {
           if (!g_strcmp0(key, "Rate")) {
             sample_rate = g_variant_get_uint32(value);
             GST_CAT_DEBUG(GST_CAT_DEFAULT," sample rate %d ", sample_rate);
           }
           else if (!g_strcmp0(key, "Channels")) {
             channels = g_variant_get_byte(value);
             GST_CAT_DEBUG(GST_CAT_DEFAULT," channels %d ", channels);
           }
           else if (!g_strcmp0(key, "Format")) {
             bit_width = g_variant_get_string(value, &len);
             bit_width_ucase = g_ascii_strup(bit_width, len);
             info = gst_audio_format_get_info (gst_audio_format_from_string (bit_width_ucase));
             bitdepth = GST_AUDIO_FORMAT_INFO_WIDTH (info);
             GST_CAT_DEBUG(GST_CAT_DEFAULT," Format %s  bitdepth : %d", bit_width, bitdepth);
           }
         }
       } else if (!g_strcmp0(key, "ChannelMap")) {
         channel_mask = get_channel_mask_from_channel_map(channels, value);
       } else if (!g_strcmp0(key, "BufferSize")) {
         buffer_size = g_variant_get_uint64(value);
         GST_CAT_DEBUG(GST_CAT_DEFAULT," buffer_size : %llu" , buffer_size);
       } else if(!g_strcmp0(key, "SupportedEncoding")) {
         encoding_format = get_supported_encoding_formats(value);
         if(!g_strcmp0(encoding_format,"unknown-iec61937")) {
           GST_CAT_DEBUG(GST_CAT_DEFAULT," Its unknown-iec61937 !!!");
           encoding_format = "audio/x-iec61937";
           new_s = gst_structure_new(encoding_format,
               "format", G_TYPE_STRING, bit_width_ucase,
               "payload-type", G_TYPE_STRING, "normal",
               "rate", G_TYPE_INT, sample_rate,
               "channels", G_TYPE_INT, channels,
               NULL);
         } else if (!g_strcmp0(encoding_format,"unknown-4x-iec61937")) {
           GST_CAT_DEBUG(GST_CAT_DEFAULT," Its unknown-4x-iec61937 !!!");
           is_4x = TRUE;
           encoding_format = "audio/x-iec61937";
           sample_rate = sample_rate/4;
           new_s = gst_structure_new(encoding_format,
               "format", G_TYPE_STRING, bit_width_ucase,
               "payload-type", G_TYPE_STRING, "4x",
               "rate", G_TYPE_INT, sample_rate,
               "channels", G_TYPE_INT, channels,
               NULL);

         }
         else if (!g_strcmp0(encoding_format,"unknown-hbr-iec61937")) {
           GST_CAT_DEBUG(GST_CAT_DEFAULT," Its unknown-hbr-iec61937 !!!");
           encoding_format = "audio/x-iec61937";
           sample_rate = sample_rate;
           new_s = gst_structure_new(encoding_format,
               "format", G_TYPE_STRING, bit_width_ucase,
               "payload-type", G_TYPE_STRING, "hbr",
               "rate", G_TYPE_INT, sample_rate,
               "channels", G_TYPE_INT, channels,
               NULL);
         }
         else if (!g_strcmp0(encoding_format,"pcm")) {
           GST_CAT_DEBUG(GST_CAT_DEFAULT," Its PCM !!!");
           encoding_format = "audio/x-raw";
           new_s = gst_structure_new(encoding_format,
               "format", G_TYPE_STRING, bit_width_ucase,
               "rate", G_TYPE_INT, sample_rate,
               "channels", G_TYPE_INT, channels,
               NULL);
         } else {
           GST_CAT_DEBUG(GST_CAT_DEFAULT," Bad Source Format !!!");
         }
         GST_CAT_DEBUG(GST_CAT_DEFAULT, "encoding_format is :%s", encoding_format);
       }
     }
     GST_CAT_DEBUG(GST_CAT_DEFAULT, "rate %d, bitwidth %s, channels %d, channel mask %0x",
         sample_rate, bit_width_ucase, channels, channel_mask);
     /* adding channel mask to the caps */
     gst_structure_set (new_s,"channel-mask", GST_TYPE_BITMASK, channel_mask, NULL);
     caps = gst_caps_merge_structure (caps, new_s);
     /* set the block size based on the source device created and according to timestamped
      * buffer size in bytes */
     blocksize = (guint) buffer_size;
     if(is_4x)
         capture_interval = bytes_to_usec(buffer_size, sample_rate * 4, channels, bitdepth);
     else
         capture_interval = bytes_to_usec(buffer_size, sample_rate, channels, bitdepth);
     GST_CAT_DEBUG(GST_CAT_DEFAULT," blocksize : %d ", blocksize);
     GST_CAT_DEBUG(GST_CAT_DEFAULT, "caps after appending :%s", gst_caps_to_string(caps));
   } else {
     while (g_variant_iter_loop (&config_iter, "{sv}", &key, &value)) {
       if (!g_strcmp0(key, "SampleSpec")) {
         sample_spec = value;
         g_variant_iter_init (&ss_iter, sample_spec);
         while (g_variant_iter_loop (&ss_iter, "{sv}", &key, &value)) {
           if (!g_strcmp0(key, "Rate"))
             sample_rate = g_variant_get_uint32(value);
           else if (!g_strcmp0(key, "Channels"))
             channels = g_variant_get_byte(value);
           else if (!g_strcmp0(key, "Format")) {
             bit_width = g_variant_get_string(value, &len);
             bit_width_ucase = g_ascii_strup(bit_width, len);
           }
         }
       } else if (!g_strcmp0(key, "ChannelMap")) {
         channel_mask = get_channel_mask_from_channel_map(channels, value);
       }
     }
     GST_CAT_DEBUG(GST_CAT_DEFAULT, "rate %d, bitwidth %s, channels %d, channel mask %0x",
         sample_rate, bit_width_ucase, channels, channel_mask);

     if(channels <= 2 || channel_mask != 0) {
       caps = gst_caps_new_simple("audio/x-raw",
           "format", G_TYPE_STRING, bit_width_ucase,
           "layout", G_TYPE_STRING, "interleaved",
           "rate", G_TYPE_INT, sample_rate,
           "channels", G_TYPE_INT, channels,
           "channel-mask", GST_TYPE_BITMASK, channel_mask,
           NULL);
     }
   }
    return caps;
}

static GstCaps* get_src_caps_from_adk_manager (gchar *device_name, sd_test_cxt_t *app_ctx) {
    GVariant *result = NULL;
    GError *error = NULL;
    GstCaps *caps = NULL;

    /* Call ADK pulseclient to retrieve source sample spec and channel map */
    const GDBusConnectionFlags flags = (GDBusConnectionFlags)(G_DBUS_CONNECTION_FLAGS_AUTHENTICATION_CLIENT |
                                                                G_DBUS_CONNECTION_FLAGS_MESSAGE_BUS_CONNECTION);

    const gchar *address = g_dbus_address_get_for_bus_sync(G_BUS_TYPE_SESSION, NULL, &error);
    if(error != NULL) {
        GST_CAT_ERROR(GST_CAT_DEFAULT, "Error in dbus address creation: %s", error->message);
        goto finish;
    }

    GDBusConnection *dbus_conn = g_dbus_connection_new_for_address_sync(address, flags, NULL, NULL, &error);
    if(error != NULL) {
        GST_CAT_DEBUG(GST_CAT_DEFAULT, "Error in creating dbus connection: %s", error->message);
        goto finish;
    }

    result = g_dbus_connection_call_sync(dbus_conn,
                    ADK_PULSECLIENT_BUS_NAME,
                    ADK_PULSECLIENT_OBJ_PATH,
                    ADK_PULSECLIENT_INTERFACE,
                    "GetPASourceDeviceInfo",
                    g_variant_new("(s)", device_name),
                    G_VARIANT_TYPE("(sa{sv})"),
                    G_DBUS_CALL_FLAGS_NONE,
                    -1,
                    NULL,
                    &error);

    if (error != NULL) {
        GST_CAT_DEBUG(GST_CAT_DEFAULT, "Error in getting GetPASourceDeviceInfo: %s", error->message);
        goto finish;
    }

    caps = get_caps_from_sample_spec(result);
    g_variant_unref(result);

finish:
    if(error != NULL) {
        g_error_free(error);
        error = NULL;
    }

    if (dbus_conn != NULL) {
        if (!g_dbus_connection_close_sync(dbus_conn, NULL, &error)) {
            GST_CAT_DEBUG(GST_CAT_DEFAULT, "Error in connection close(): %s", error->message);
            g_error_free(error);
        }
        g_object_unref(dbus_conn);
    }

    if(address != NULL) {
        g_free(address);
    }

    return caps;
}

static char* get_supported_encoding_formats(GVariant *encoding_formats) {
  GVariantIter encoding_format_iter;
  gchar *key;
  GVariant *value;
  gchar *proplist;
  gchar *format_value;
  gchar *format;
  gsize len;

  g_variant_iter_init(&encoding_format_iter, encoding_formats);

  while (g_variant_iter_loop (&encoding_format_iter, "{sv}", &key, &value)) {
    if (!g_strcmp0(key, "Format")) {

      GVariantIter format_iter;
      g_variant_iter_init (&format_iter, value);

      while(g_variant_iter_loop (&format_iter, "s", &format_value)) {
        GST_CAT_DEBUG(GST_CAT_DEFAULT," format : %s", format_value);
        /* currently using the first supported format of the source device */
        format = format_value;
        break;
      }
    } else if(!g_strcmp0(key, "Proplist")) {
        proplist = g_variant_get_string(value, &len);
        GST_CAT_DEBUG(GST_CAT_DEFAULT," proplist : %s", proplist);
    }
  }
  return format;
}

static gboolean device_added (GstDevice * device, gchar *name, sd_test_cxt_t *app_ctx)
{
    switch( pcm_postproc_path ) {
        case PCM_DOLBY_DAP_POSTPROC :
            GST_CAT_DEBUG(GST_CAT_DEFAULT,"PCM PATH : DAP post processing applied ");
            break;
        case PCM_DTS_VIRTUALX_POSTPROC:
            GST_CAT_DEBUG(GST_CAT_DEFAULT,"PCM PATH : Virtualx post processing applied ");
            break;
        case PCM_NO_POSTPROC :
            GST_CAT_DEBUG(GST_CAT_DEFAULT,"PCM PATH : No post processing applied ");
            break;
    }

    gchar *str;
    GstCaps *caps;
    guint i, size;
    gboolean is_pcm = FALSE;
    gboolean is_dsd = FALSE;
    GstElement *decoder_bin = NULL;
    decoder_bin_t *comp_holder = (decoder_bin_t *) &app_ctx->decoder_components;
    guint64 speaker_bitfield;
    GstElement *capssetter = NULL;
    GstElement *dolby_stream_detect = NULL;
    GstElement *pcm_stream_detect = NULL;

    cur_device_name = name;

    /* Get caps */
    caps = gst_device_get_caps(device);
    GST_CAT_DEBUG(GST_CAT_DEFAULT," ====================================== ");
    GST_CAT_DEBUG(GST_CAT_DEFAULT," GST DEVICE MONITOR caps got from device added : %" GST_PTR_FORMAT, caps);
    GST_CAT_DEBUG(GST_CAT_DEFAULT," ====================================== ");
    if(ttp_enabled) {
      caps = get_src_caps_from_adk_manager(name, app_ctx);
      GST_CAT_DEBUG(GST_CAT_DEFAULT," ====================================== ");
      GST_CAT_DEBUG(GST_CAT_DEFAULT," AUDIO MANAGER caps got from device added : %" GST_PTR_FORMAT, caps);
      GST_CAT_DEBUG(GST_CAT_DEFAULT," ====================================== ");
      GST_CAT_DEBUG(GST_CAT_DEFAULT, " Setting blocksize to pulsedirectsrc : %d", blocksize);
      g_object_set(G_OBJECT(app_ctx->pulsesrc), "blocksize", blocksize, NULL );
      g_object_set(G_OBJECT(app_ctx->pulsesrc), "capture-interval", capture_interval, NULL);
    }

    if (caps != NULL )
        size = gst_caps_get_size(caps);
    else
        return TRUE;

    cur_device_name = name;
    cur_caps = gst_caps_copy(caps);

    for (i = 0; i < size; ++i) {
        GstStructure *s = gst_caps_get_structure(caps, i);
        if (gst_structure_has_name(s, "audio/x-raw"))
            is_pcm = TRUE;
        else if (gst_structure_has_name(s, "audio/x-dsd"))
            is_dsd = TRUE;

        str = gst_structure_to_string(s);
        GST_CAT_DEBUG(GST_CAT_DEFAULT, "\t%s %s\n", (i == 0) ? "caps  :" : "       ", str);
        g_free(str);
    }

    /* Check for speaker layout preference from user
     * The value set by the user from dbus-send will be deffered till a transmission switch happens
     */

    if ( app_ctx->dap_props.static_params.is_static_params_updated &&
          comp_holder->is_dap_plugin_available  ) {
           switch ( dolby_graph ) {
             case GST_GRAPH_TYPE_DOLBY_DEC_DAP:
                  if ( app_ctx->dap_props.static_params.is_speakers_updated ) {
                       GST_CAT_DEBUG(GST_CAT_DEFAULT, "spkr-mask has been updated ... ");
                       app_ctx->dap_props.static_params.speakers = app_ctx->dap_props.static_params.updated_speakers;
                       spkr_mask = app_ctx->dap_props.static_params.updated_speakers;
                       app_ctx->dap_props.static_params.updated_speakers = 0;
                       app_ctx->dap_props.static_params.is_speakers_updated = false;
                   }
                  GST_CAT_DEBUG(GST_CAT_DEFAULT, "update dap params");
                  dlb_dap_update_static(&app_ctx->dap_props, &app_ctx->decoder_components,dolby_graph);
               break;
             case GST_GRAPH_TYPE_DOLBY_DEC_OAR_DAP:
             case GST_GRAPH_TYPE_DOLBY_DEC_DAP_OAR:
                 if ( app_ctx->dap_props.static_params.is_speakers_updated ) {
                       GST_CAT_DEBUG(GST_CAT_DEFAULT, "spkr-mask has been updated ... ");
                       app_ctx->dap_props.static_params.speakers = app_ctx->dap_props.static_params.updated_speakers;
                       spkr_mask = app_ctx->dap_props.static_params.updated_speakers;
                       /* update dolby_graph ( Extended or Regular ) based on speaker-mask */
                       gst_dolby_graph_type_t updated_graph = get_dolby_graph_type( app_ctx->dap_props.static_params.speakers);

                       if ( updated_graph == GST_GRAPH_TYPE_DOLBY_DEC_DAP_OAR &&
                         dolby_graph == GST_GRAPH_TYPE_DOLBY_DEC_OAR_DAP ) {
                            is_extended_graph= true;
                            is_graph_updated = true;

                       } else if ( updated_graph == GST_GRAPH_TYPE_DOLBY_DEC_OAR_DAP &&
                         dolby_graph == GST_GRAPH_TYPE_DOLBY_DEC_DAP_OAR ) {
                         is_extended_graph= false;
                         is_graph_updated = true;
                      }
                      /* validate if updated mask is valid in case of extended graph
                         If any speaker-mask is invalid 5.1.2 will be set */
                      if ( updated_graph == GST_GRAPH_TYPE_DOLBY_DEC_DAP_OAR ) {
                         if ( -1 == validate_extended_graph_spkr_mask(app_ctx->dap_props.static_params.speakers) ) {
                             GST_CAT_DEBUG(GST_CAT_DEFAULT,"Speaker-mask set to default 5.1.2 \n");
                             app_ctx->dap_props.static_params.speakers = GST_DOLBY_SPKR_MASK;
                             spkr_mask = GST_DOLBY_SPKR_MASK;
                             is_extended_graph=false;
                             updated_graph = GST_GRAPH_TYPE_DOLBY_DEC_OAR_DAP;
                             if ( dolby_graph == GST_GRAPH_TYPE_DOLBY_DEC_DAP_OAR )
                               is_graph_updated = true;
                             else
                               is_graph_updated = false;
                          }
                      }

                      dolby_graph = updated_graph;

                      if ( GST_GRAPH_TYPE_DOLBY_DEC_DAP_OAR == dolby_graph ) {
                         GST_CAT_DEBUG(GST_CAT_DEFAULT,"****** Dolby graph is set to Extended, DAP properties will be set only if channel-based content****** \n");
                      }
                      app_ctx->dap_props.static_params.updated_speakers = 0;
                      app_ctx->dap_props.static_params.is_speakers_updated = false;
                }
                 GST_CAT_DEBUG(GST_CAT_DEFAULT, "update dap params");
                /* For regular graph there is a limited set of speaker-mask, if the mask is not valid wil get
                 set to 5.1.2 and OAR has to be updated*/
                if ( dolby_graph == GST_GRAPH_TYPE_DOLBY_DEC_OAR_DAP )
                   spkr_mask = dlb_dap_update_static(&app_ctx->dap_props, &app_ctx->decoder_components,dolby_graph);
               else
                   dlb_dap_update_static(&app_ctx->dap_props, &app_ctx->decoder_components,dolby_graph);
               /* Update speaker-bitfield of OAR as per graph and virtualisation of DAP */
               speaker_bitfield = set_oar_speaker_bitfield ( dolby_graph , spkr_mask , app_ctx->dap_props.static_params.virt_mode  );
               GST_CAT_DEBUG(GST_CAT_DEFAULT, "OAR speaker-bitfield set to %lld",speaker_bitfield);
               g_object_set(G_OBJECT(app_ctx->decoder_components.oar), "speaker-bitfield", speaker_bitfield, NULL);
               if ( dolby_graph == GST_GRAPH_TYPE_DOLBY_DEC_DAP_OAR ) {
                   g_object_set(G_OBJECT(app_ctx->decoder_components.oar), "oamd-encode-enable", true,"upmixenable",true,NULL);
                   GST_CAT_DEBUG(GST_CAT_DEFAULT, "OAR: oamd-encode-enable and upmixenable set to true" );
               } else {
                   g_object_set(G_OBJECT(app_ctx->decoder_components.oar), "oamd-encode-enable",false,"upmixenable",false,NULL);
                   GST_CAT_DEBUG(GST_CAT_DEFAULT, "OAR: oamd-encode-enable and upmixenable set to false" );
               }
               app_ctx->dap_props.static_params.is_static_params_updated = false;
             break;
           case GST_GRAPH_TYPE_DOLBY_DEC_ONLY:
                 GST_CAT_DEBUG(GST_CAT_DEFAULT, "GRAPH selected doesn't have DAP and OAR ");
                 if ( app_ctx->dap_props.static_params.is_speakers_updated ) {
                       GST_CAT_DEBUG(GST_CAT_DEFAULT, "spkr-mask cannot be implied to the components ");
                       app_ctx->dap_props.static_params.is_speakers_updated = false;
                       app_ctx->dap_props.static_params.updated_speakers = 0;
                 }
             break;
       }
   }

   /* If the graph is decoder only no need to update DAP */
    if ( dolby_graph != GST_GRAPH_TYPE_DOLBY_DEC_ONLY ) {
         if (!app_ctx->dap_props.static_params.xml_file_success && comp_holder->is_dap_plugin_available ) {
                /* Always re-initialize DAP with latest user-set properties, unless XML file was successfully parsed */
                dlb_dap_update_dynamic(&app_ctx->dap_props, &app_ctx->decoder_components);
         } else if (app_ctx->dap_props.static_params.xml_file_success && comp_holder->is_dap_plugin_available ) {
                 GST_CAT_DEBUG(GST_CAT_DEFAULT, "XML file is successfully parsed, DAP dynamic properties will not be re-initialized");
    }
   }

    if (module_init_error && (app_ctx->cur_stream_type == GST_STREAM_TYPE_ENCODED)) {
        decoder_bin = gst_bin_get_by_name(GST_BIN(app_ctx->pipeline), "Dolby-DTS-Bin");
        if (decoder_bin != NULL) {
            GST_DEBUG_OBJECT (app_ctx->pipeline, "removing %" GST_PTR_FORMAT, app_ctx->decoder_bin);
            gst_element_set_state(app_ctx->decoder_bin, GST_STATE_NULL);
            gst_bin_remove(GST_BIN(app_ctx->pipeline), app_ctx->decoder_bin);
            g_object_unref(decoder_bin);
        }
        module_init_error = FALSE;
    }

    capssetter = gst_bin_get_by_name(GST_BIN(app_ctx->pipeline), "capssetter");
    if (capssetter != NULL) {
        /* remove unlinks automatically */
        GST_DEBUG_OBJECT (app_ctx->pipeline, "removing %" GST_PTR_FORMAT, app_ctx->capssetter);
        gst_element_set_state(app_ctx->capssetter, GST_STATE_NULL);
        gst_bin_remove(GST_BIN(app_ctx->pipeline), app_ctx->capssetter);
        g_object_unref(capssetter);
    }

    /* On new device, reset the stream detectors sync/error mode */
    g_object_set(G_OBJECT(app_ctx->stream_detect), "decode-error", FALSE, NULL );
    g_object_set(G_OBJECT(app_ctx->pcm_stream_detect), "decode-error", FALSE, NULL );

    /* Set pipeline to NULL */
    if (is_pcm) {
        GstCaps* pcm_caps = get_src_caps_from_adk_manager(name, app_ctx);
        if(pcm_caps != NULL) {
            caps = pcm_caps;
        }

        switch (app_ctx->cur_stream_type) {
            case GST_STREAM_TYPE_PCM:
                /* If previous stream is PCM and incomming stream is PCM
                   don't make any changes. */
                GST_CAT_DEBUG(GST_CAT_DEFAULT, "PCM --> PCM");
                /* Set device and caps  */
                g_object_set(G_OBJECT(app_ctx->pulsesrc), "device", name, NULL );
                g_object_set(G_OBJECT(app_ctx->capsfilter), "caps", caps, NULL );
                if (comp_holder->is_dap_plugin_available == FALSE && pcm_postproc_path == PCM_DOLBY_DAP_POSTPROC)
                    GST_CAT_WARNING(GST_CAT_DEFAULT, "Dolby DAP not found! DAP post processing is disabled");
                if (comp_holder->is_soundx_plugin_available == FALSE && pcm_postproc_path == PCM_DTS_VIRTUALX_POSTPROC)
                     GST_CAT_WARNING(GST_CAT_DEFAULT, "Dts soundx not found! DAP post processing is disabled");
                if (comp_holder->is_mcdyn_plugin_available == FALSE && pcm_postproc_path == PCM_DTS_VIRTUALX_POSTPROC)
                     GST_CAT_WARNING(GST_CAT_DEFAULT,"Dts mcdyn not found! DAP post processing is disabled");

                gst_element_set_state(app_ctx->pipeline, GST_STATE_PLAYING);
                app_ctx->device_status = GST_DEVICE_ACTIVE;
            break;
            case GST_STREAM_TYPE_ENCODED:
                /* If previous stream is Encoded and incomming stream is PCM
                     1. Unlink the pipeline :
                            stream-detect->decoder_bin->pulsesink
                     2. Check if needed to remove dap_post_proc or virtualx_post_proc from dolbydtsbin
                     3. create path:
                               capsfilter->pulsesink (no post processing required)
                               capsfilter->dap_post_proc_bin->pulsesink (dap post processing required)
                               capsfilter->virtualx_post_proc_bin->pulsesink(soundx post processing required)
                 */
                GST_CAT_DEBUG(GST_CAT_DEFAULT, "ENCODED --> PCM");
                /* Reset PCM stream detector stream type to UNKNOWN */
                app_ctx->pcm_decoded_stream_type = GST_STREAM_TYPE_ERROR;

                /* remove unlinks automatically */
                dolby_stream_detect = gst_bin_get_by_name(GST_BIN(app_ctx->pipeline), "iec61937parser");
                if (dolby_stream_detect != NULL) {
                    GST_DEBUG_OBJECT (app_ctx->pipeline, "removing %" GST_PTR_FORMAT, app_ctx->stream_detect);
                    gst_element_set_state(app_ctx->stream_detect, GST_STATE_NULL);
                    gst_bin_remove(GST_BIN(app_ctx->pipeline), app_ctx->stream_detect);
                    g_object_unref(dolby_stream_detect);
                }

                decoder_bin = gst_bin_get_by_name(GST_BIN(app_ctx->pipeline), "Decoder-Bin");
                if (decoder_bin != NULL) {
                    GST_DEBUG_OBJECT (app_ctx->pipeline, "removing %" GST_PTR_FORMAT, app_ctx->decoder_bin);
                    gst_element_set_state(app_ctx->decoder_bin, GST_STATE_NULL);
                    gst_bin_remove(GST_BIN(app_ctx->pipeline), app_ctx->decoder_bin);
                    g_object_unref(decoder_bin);
                }

                /* Set device and caps  */
                g_object_set(G_OBJECT(app_ctx->pulsesrc), "device", name, NULL );
                g_object_set(G_OBJECT(app_ctx->capsfilter), "caps", caps, NULL );

                if (!is_non_dolby_codec(comp_holder->cur_codec_type) && dolby_graph != GST_GRAPH_TYPE_DOLBY_DEC_ONLY && pcm_postproc_path == PCM_DOLBY_DAP_POSTPROC) {
                    GST_DEBUG_OBJECT (app_ctx->decoder_bin, "removing %" GST_PTR_FORMAT, comp_holder->dolby_postproc_bin);
                    gst_element_set_state(comp_holder->dolby_postproc_bin, GST_STATE_NULL);
                    gst_bin_remove(GST_BIN(app_ctx->decoder_bin), comp_holder->dolby_postproc_bin);
                }

                if (is_dts_codec(comp_holder->cur_codec_type) &&
                        dts_graph != GST_GRAPH_TYPE_DTSX_ONLY && pcm_postproc_path == PCM_DTS_VIRTUALX_POSTPROC) {
                    GST_DEBUG_OBJECT (app_ctx->decoder_bin, "removing %" GST_PTR_FORMAT, comp_holder->virtualx_postproc_bin);
                    gst_element_set_state(comp_holder->virtualx_postproc_bin, GST_STATE_NULL);
                    gst_bin_remove(GST_BIN(app_ctx->decoder_bin), comp_holder->virtualx_postproc_bin);
                }

                pcm_stream_detect = gst_bin_get_by_name(GST_BIN(app_ctx->pipeline), "pcmdetector");
                if (pcm_stream_detect == NULL) {
                    GST_DEBUG_OBJECT (app_ctx->pipeline, "adding %" GST_PTR_FORMAT, app_ctx->pcm_stream_detect);
                    gst_bin_add(GST_BIN(app_ctx->pipeline), app_ctx->pcm_stream_detect);
                    g_object_unref(pcm_stream_detect);
                } else {
                    GST_DEBUG_OBJECT (app_ctx->decoder_bin, "removing %" GST_PTR_FORMAT, app_ctx->pcm_stream_detect);
                    gst_element_set_state(app_ctx->pcm_stream_detect, GST_STATE_NULL);
                    gst_bin_remove(GST_BIN(app_ctx->pipeline), app_ctx->pcm_stream_detect);
                    g_object_unref(pcm_stream_detect);

                    GST_DEBUG_OBJECT (app_ctx->pipeline, "adding %" GST_PTR_FORMAT, app_ctx->pcm_stream_detect);
                    gst_bin_add(GST_BIN(app_ctx->pipeline), app_ctx->pcm_stream_detect);
                }

                if (pcm_postproc_path == PCM_NO_POSTPROC) {
                    GST_DEBUG_OBJECT(app_ctx->pipeline, "linking..capsfilter->pcm_stream_detect");
                    if (!gst_element_link(app_ctx->capsfilter, app_ctx->pcm_stream_detect)) {
                        g_printerr("Could not link capsfilter to pcm_stream_detect\n");
                        exit(-1);
                    }
                } else {
                    if (pcm_postproc_path == PCM_DOLBY_DAP_POSTPROC) {
                        GST_DEBUG_OBJECT (app_ctx->pipeline, "adding %" GST_PTR_FORMAT, comp_holder->dolby_postproc_bin);
                        gst_bin_add(GST_BIN(app_ctx->pipeline), comp_holder->dolby_postproc_bin);

                        GST_DEBUG_OBJECT(app_ctx->pipeline, "linking..capsfilter->pcm_stream_detect");
                        if (!gst_element_link(app_ctx->capsfilter, app_ctx->pcm_stream_detect)) {
                            g_printerr("Could not link capsfilter to pcm_stream_detect\n");
                            exit(-1);
                        }
                    }
                    if (pcm_postproc_path == PCM_DTS_VIRTUALX_POSTPROC) {
                        GST_DEBUG_OBJECT (app_ctx->pipeline, "adding %" GST_PTR_FORMAT, comp_holder->virtualx_postproc_bin);
                        gst_bin_add(GST_BIN(app_ctx->pipeline), comp_holder->virtualx_postproc_bin);

                        GST_DEBUG_OBJECT(app_ctx->pipeline, "linking..capsfilter->pcm_stream_detect");
                        if (!gst_element_link(app_ctx->capsfilter, app_ctx->pcm_stream_detect)) {
                            g_printerr("Could not link capsfilter to pcm_stream_detect\n");
                            exit(-1);
                        }
                    }
                }

                if (comp_holder->is_dap_plugin_available == FALSE && pcm_postproc_path == PCM_DOLBY_DAP_POSTPROC)
                    GST_CAT_WARNING(GST_CAT_DEFAULT, "Dolby DAP not found! DAP post processing is disabled");
                if (comp_holder->is_soundx_plugin_available == FALSE && pcm_postproc_path == PCM_DTS_VIRTUALX_POSTPROC)
                    GST_CAT_WARNING(GST_CAT_DEFAULT, "Dts soundx not found! Virtualx post processing is disabled");
                if (comp_holder->is_mcdyn_plugin_available == FALSE && pcm_postproc_path == PCM_DTS_VIRTUALX_POSTPROC)
                    GST_CAT_WARNING(GST_CAT_DEFAULT,"Dts mcdyn not found! Virtualx post processing is disabled");
                gst_element_set_state(app_ctx->pipeline, GST_STATE_PLAYING);
                app_ctx->cur_stream_type = GST_STREAM_TYPE_PCM;
                app_ctx->device_status = GST_DEVICE_ACTIVE;
            break;
            case GST_STREAM_TYPE_DSD:
                GST_CAT_DEBUG(GST_CAT_DEFAULT, "DSD --> PCM");
                /* Reset PCM stream detector stream type to UNKNOWN */
                app_ctx->pcm_decoded_stream_type = GST_STREAM_TYPE_ERROR;

                /* Remove pulsedirectsrc */
                GST_DEBUG_OBJECT (app_ctx->pipeline, "removing %" GST_PTR_FORMAT, app_ctx->pulsedirectsrc);
                gst_element_set_state(app_ctx->pulsedirectsrc, GST_STATE_NULL);
                gst_bin_remove(GST_BIN(app_ctx->pipeline), app_ctx->pulsedirectsrc);

                /* Remove and add capsfilter */
                GST_DEBUG_OBJECT (app_ctx->pipeline, "removing %" GST_PTR_FORMAT, app_ctx->capsfilter);
                gst_element_set_state(app_ctx->capsfilter, GST_STATE_NULL);
                gst_bin_remove(GST_BIN(app_ctx->pipeline), app_ctx->capsfilter);

                GST_DEBUG_OBJECT (app_ctx->pipeline, "adding %" GST_PTR_FORMAT, app_ctx->capsfilter);
                gst_bin_add(GST_BIN(app_ctx->pipeline), app_ctx->capsfilter);

                /* Add pulsesrc */
                GST_DEBUG_OBJECT (app_ctx->pipeline, "adding %" GST_PTR_FORMAT, app_ctx->pulsesrc);
                gst_bin_add(GST_BIN(app_ctx->pipeline), app_ctx->pulsesrc);

                /* Set device and caps  */
                g_object_set(G_OBJECT(app_ctx->pulsesrc), "device", name, NULL );
                g_object_set(G_OBJECT(app_ctx->capsfilter), "caps", caps, NULL );

                GST_DEBUG_OBJECT(app_ctx->pipeline, "linking..pulsesrc->capsfilter");
                if (!gst_element_link_pads(app_ctx->pulsesrc, "src", app_ctx->capsfilter, "sink")) {
                    g_printerr("Could not link pulsesrc->capsfilter\n");
                    exit(-1);
                }

                if (dsd_path == DSD_PATH_NON_NATIVE) {
                    GST_DEBUG_OBJECT (app_ctx->pipeline, "removing %" GST_PTR_FORMAT, app_ctx->avdec);
                    gst_element_set_state(app_ctx->avdec, GST_STATE_NULL);
                    gst_bin_remove(GST_BIN(app_ctx->pipeline), app_ctx->avdec);
                } else if (dsd_path == DSD_PATH_NATIVE) {
                    /* Unlink pulsedirectsink */
                    GST_DEBUG_OBJECT (app_ctx->pipeline, "removing %" GST_PTR_FORMAT, app_ctx->pulsedirectsink);
                    gst_element_set_state(app_ctx->pulsedirectsink, GST_STATE_NULL);
                    gst_bin_remove(GST_BIN(app_ctx->pipeline), app_ctx->pulsedirectsink);

                    /* Add pulsesink */
                    GST_DEBUG_OBJECT (app_ctx->pipeline, "adding %" GST_PTR_FORMAT, app_ctx->pulsesink);
                    gst_bin_add(GST_BIN(app_ctx->pipeline), app_ctx->pulsesink);
                }

                GST_DEBUG_OBJECT (app_ctx->pipeline, "adding %" GST_PTR_FORMAT, app_ctx->pcm_stream_detect);
                gst_bin_add(GST_BIN(app_ctx->pipeline), app_ctx->pcm_stream_detect);

                if (pcm_postproc_path == PCM_NO_POSTPROC) {
                    GST_DEBUG_OBJECT(app_ctx->pipeline, "linking..capsfilter->pcm_stream_detect");
                    if (!gst_element_link(app_ctx->capsfilter, app_ctx->pcm_stream_detect)) {
                        g_printerr("Could not link capsfilter to pcm_stream_detect\n");
                        exit(-1);
                    }
                } else {
                    if (pcm_postproc_path == PCM_DOLBY_DAP_POSTPROC) {
                        GST_DEBUG_OBJECT (app_ctx->pipeline, "adding %" GST_PTR_FORMAT, comp_holder->dolby_postproc_bin);
                        gst_bin_add(GST_BIN(app_ctx->pipeline), comp_holder->dolby_postproc_bin);

                        GST_DEBUG_OBJECT(app_ctx->pipeline, "linking..capsfilter->pcm_stream_detect");
                        if (!gst_element_link(app_ctx->capsfilter, app_ctx->pcm_stream_detect)) {
                            g_printerr("Could not link capsfilter to pcm_stream_detect\n");
                            exit(-1);
                        }
                    }

                    if (pcm_postproc_path == PCM_DTS_VIRTUALX_POSTPROC) {
                        GST_DEBUG_OBJECT (app_ctx->pipeline, "adding %" GST_PTR_FORMAT, comp_holder->virtualx_postproc_bin);
                        gst_bin_add(GST_BIN(app_ctx->pipeline), comp_holder->virtualx_postproc_bin);

                        GST_DEBUG_OBJECT(app_ctx->pipeline, "linking..capsfilter->pcm_stream_detect");
                        if (!gst_element_link(app_ctx->capsfilter, app_ctx->pcm_stream_detect)) {
                            g_printerr("Could not link capsfilter to pcm_stream_detect\n");
                            exit(-1);
                        }
                    }
                }

                if (comp_holder->is_dap_plugin_available == FALSE && pcm_postproc_path == PCM_DOLBY_DAP_POSTPROC)
                    GST_CAT_WARNING(GST_CAT_DEFAULT, "Dolby DAP not found! DAP post processing is disabled");
                if (comp_holder->is_soundx_plugin_available == FALSE && pcm_postproc_path == PCM_DTS_VIRTUALX_POSTPROC)
                    GST_CAT_WARNING(GST_CAT_DEFAULT, "Dts soundx not found! Virtualx post processing is disabled");
                if (comp_holder->is_mcdyn_plugin_available == FALSE && pcm_postproc_path == PCM_DTS_VIRTUALX_POSTPROC)
                    GST_CAT_WARNING(GST_CAT_DEFAULT,"Dts mcdyn not found! Virtualx post processing is disabled");

                gst_element_set_state(app_ctx->pipeline, GST_STATE_PLAYING);
                app_ctx->cur_stream_type = GST_STREAM_TYPE_PCM;
                app_ctx->device_status = GST_DEVICE_ACTIVE;
            break;
        }
    } else if (is_dsd) {
        switch (app_ctx->cur_stream_type) {
            case GST_STREAM_TYPE_PCM:
                GST_CAT_DEBUG(GST_CAT_DEFAULT, "PCM --> DSD");

                if (chosen_dsd_path != dsd_path)
                    dsd_path = chosen_dsd_path;

                GST_DEBUG_OBJECT (app_ctx->pipeline, "removing %" GST_PTR_FORMAT, app_ctx->pulsesrc);
                gst_element_set_state(app_ctx->pulsesrc, GST_STATE_NULL);
                gst_bin_remove(GST_BIN(app_ctx->pipeline), app_ctx->pulsesrc);

                GST_DEBUG_OBJECT (app_ctx->pipeline, "removing %" GST_PTR_FORMAT, app_ctx->capsfilter);
                gst_element_set_state(app_ctx->capsfilter, GST_STATE_NULL);
                gst_bin_remove(GST_BIN(app_ctx->pipeline), app_ctx->capsfilter);

                GST_DEBUG_OBJECT (app_ctx->pipeline, "adding %" GST_PTR_FORMAT, app_ctx->pulsedirectsrc);
                gst_bin_add(GST_BIN(app_ctx->pipeline), app_ctx->pulsedirectsrc);

                GST_DEBUG_OBJECT (app_ctx->pipeline, "adding %" GST_PTR_FORMAT, app_ctx->capsfilter);
                gst_bin_add(GST_BIN(app_ctx->pipeline), app_ctx->capsfilter);

                /* Get DSD configs from caps */
                get_dsd_props_from_caps(caps, app_ctx);

                if (dsd_path == DSD_PATH_NON_NATIVE) {
                    caps = set_dsd_non_native_caps(caps);
                    blocksize = 4096;

                    if (dsd_in_channels != 2)
                        blocksize = 4800;
                } else if (dsd_path == DSD_PATH_NATIVE) {
                    blocksize = 4096;
                }

                GST_DEBUG_OBJECT(app_ctx->pipeline, "caps: %s", gst_caps_to_string(caps));

                /* Set device and caps  */
                g_object_set(G_OBJECT(app_ctx->pulsedirectsrc), "device", name, "blocksize", blocksize, NULL );
                g_object_set(G_OBJECT(app_ctx->capsfilter), "caps", caps, NULL );

                GST_DEBUG_OBJECT(app_ctx->pipeline, "linking..pulsedirectsrc->capsfilter");
                if (!gst_element_link_pads(app_ctx->pulsedirectsrc, "src", app_ctx->capsfilter, "sink")) {
                    g_printerr("Could not link pulsedirectsrc->capsfilter\n");
                    exit(-1);
                }

                if (dsd_path == DSD_PATH_NATIVE) {
                    GST_DEBUG_OBJECT (app_ctx->pipeline, "removing %" GST_PTR_FORMAT, app_ctx->pulsesink);
                    gst_element_set_state(app_ctx->pulsesink, GST_STATE_NULL);
                    gst_bin_remove(GST_BIN(app_ctx->pipeline), app_ctx->pulsesink);

                    GST_DEBUG_OBJECT (app_ctx->pipeline, "adding %" GST_PTR_FORMAT, app_ctx->pulsedirectsink);
                    gst_bin_add(GST_BIN(app_ctx->pipeline), app_ctx->pulsedirectsink);
                }

                GST_DEBUG_OBJECT (app_ctx->pipeline, "removing %" GST_PTR_FORMAT, app_ctx->pcm_stream_detect);
                gst_element_set_state(app_ctx->pcm_stream_detect, GST_STATE_NULL);
                gst_bin_remove(GST_BIN(app_ctx->pipeline), app_ctx->pcm_stream_detect);

                if (pcm_postproc_path == PCM_DOLBY_DAP_POSTPROC) {
                    GST_DEBUG_OBJECT (app_ctx->pipeline, "removing %" GST_PTR_FORMAT, comp_holder->dolby_postproc_bin);
                    gst_element_set_state(comp_holder->dolby_postproc_bin, GST_STATE_NULL);
                    gst_bin_remove(GST_BIN(app_ctx->pipeline), comp_holder->dolby_postproc_bin);
                } else if (pcm_postproc_path == PCM_DTS_VIRTUALX_POSTPROC) {
                    GST_DEBUG_OBJECT (app_ctx->pipeline, "removing %" GST_PTR_FORMAT, comp_holder->virtualx_postproc_bin);
                    gst_element_set_state(comp_holder->virtualx_postproc_bin, GST_STATE_NULL);
                    gst_bin_remove(GST_BIN(app_ctx->pipeline), comp_holder->virtualx_postproc_bin);
                }

                decoder_bin = gst_bin_get_by_name(GST_BIN(app_ctx->pipeline), "Decoder-Bin");
                if (decoder_bin != NULL) {
                    GST_DEBUG_OBJECT (app_ctx->pipeline, "removing %" GST_PTR_FORMAT, app_ctx->decoder_bin);
                    gst_element_set_state(app_ctx->decoder_bin, GST_STATE_NULL);
                    gst_bin_remove(GST_BIN(app_ctx->pipeline), app_ctx->decoder_bin);
                    g_object_unref(decoder_bin);
                }

                if (dsd_path == DSD_PATH_NON_NATIVE) {
                    GST_DEBUG_OBJECT (app_ctx->pipeline, "adding %" GST_PTR_FORMAT, app_ctx->avdec);
                    gst_bin_add(GST_BIN(app_ctx->pipeline), app_ctx->avdec);

                    GST_DEBUG_OBJECT(app_ctx->pipeline, "linking..capsfilter->avdec");
                    if (!gst_element_link_pads(app_ctx->capsfilter, "src", app_ctx->avdec, "sink")) {
                        g_printerr("Could not link capsfilter->avdec\n");
                        exit(-1);
                    }

                    GST_DEBUG_OBJECT(app_ctx->pipeline, "linking..avdec->pulsesink");
                    if (!gst_element_link_pads(app_ctx->avdec, "src", app_ctx->pulsesink, "sink")) {
                        g_printerr("Could not link avdec->pulsesink\n");
                        exit(-1);
                    }
                } else if (dsd_path == DSD_PATH_NATIVE) {
                    GST_DEBUG_OBJECT(app_ctx->pipeline, "linking..capsfilter->pulsedirectsink");
                    if (!gst_element_link_pads(app_ctx->capsfilter, "src", app_ctx->pulsedirectsink, "sink")) {
                        g_printerr("Could not link capsfilter->pulsedirectsink\n");
                        exit(-1);
                    }
                }

                gst_element_set_state(app_ctx->pipeline, GST_STATE_PLAYING);
                app_ctx->cur_stream_type = GST_STREAM_TYPE_DSD;
                app_ctx->device_status = GST_DEVICE_ACTIVE;
            break;
            case GST_STREAM_TYPE_ENCODED:
                GST_CAT_DEBUG(GST_CAT_DEFAULT, "ENCODED --> DSD");

                if (chosen_dsd_path != dsd_path)
                    dsd_path = chosen_dsd_path;

                GST_DEBUG_OBJECT (app_ctx->pipeline, "removing %" GST_PTR_FORMAT, app_ctx->pulsesrc);
                gst_element_set_state(app_ctx->pulsesrc, GST_STATE_NULL);
                gst_bin_remove(GST_BIN(app_ctx->pipeline), app_ctx->pulsesrc);

                GST_DEBUG_OBJECT (app_ctx->pipeline, "removing %" GST_PTR_FORMAT, app_ctx->capsfilter);
                gst_element_set_state(app_ctx->capsfilter, GST_STATE_NULL);
                gst_bin_remove(GST_BIN(app_ctx->pipeline), app_ctx->capsfilter);

                GST_DEBUG_OBJECT (app_ctx->pipeline, "adding %" GST_PTR_FORMAT, app_ctx->pulsedirectsrc);
                gst_bin_add(GST_BIN(app_ctx->pipeline), app_ctx->pulsedirectsrc);

                GST_DEBUG_OBJECT (app_ctx->pipeline, "adding %" GST_PTR_FORMAT, app_ctx->capsfilter);
                gst_bin_add(GST_BIN(app_ctx->pipeline), app_ctx->capsfilter);

                /* Get DSD configs from caps */
                get_dsd_props_from_caps(caps, app_ctx);

                if (dsd_path == DSD_PATH_NON_NATIVE) {
                    caps = set_dsd_non_native_caps(caps);
                    blocksize = 4096;

                    if (dsd_in_channels != 2)
                        blocksize = 4800;
                } else if (dsd_path == DSD_PATH_NATIVE) {
                    blocksize = 4096;
                }

                GST_DEBUG_OBJECT(app_ctx->pipeline, "caps: %s", gst_caps_to_string(caps));

                /* Set device and caps  */
                g_object_set(G_OBJECT(app_ctx->pulsedirectsrc), "device", name, "blocksize", blocksize, NULL );
                g_object_set(G_OBJECT(app_ctx->capsfilter), "caps", caps, NULL );

                GST_DEBUG_OBJECT(app_ctx->pipeline, "linking..pulsedirectsrc->capsfilter");
                if (!gst_element_link_pads(app_ctx->pulsedirectsrc, "src", app_ctx->capsfilter, "sink")) {
                    g_printerr("Could not link pulsedirectsrc->capsfilter\n");
                    exit(-1);
                }

                if (dsd_path == DSD_PATH_NATIVE) {
                    GST_DEBUG_OBJECT (app_ctx->pipeline, "removing %" GST_PTR_FORMAT, app_ctx->pulsesink);
                    gst_element_set_state(app_ctx->pulsesink, GST_STATE_NULL);
                    gst_bin_remove(GST_BIN(app_ctx->pipeline), app_ctx->pulsesink);

                    GST_DEBUG_OBJECT (app_ctx->pipeline, "adding %" GST_PTR_FORMAT, app_ctx->pulsedirectsink);
                    gst_bin_add(GST_BIN(app_ctx->pipeline), app_ctx->pulsedirectsink);
                }

                /* remove unlinks automatically */
                GST_DEBUG_OBJECT (app_ctx->pipeline, "removing %" GST_PTR_FORMAT, app_ctx->stream_detect);
                gst_element_set_state(app_ctx->stream_detect, GST_STATE_NULL);
                gst_bin_remove(GST_BIN(app_ctx->pipeline), app_ctx->stream_detect);

                decoder_bin = gst_bin_get_by_name(GST_BIN(app_ctx->pipeline), "Decoder-Bin");
                if (decoder_bin != NULL) {
                    GST_DEBUG_OBJECT (app_ctx->pipeline, "removing %" GST_PTR_FORMAT, app_ctx->decoder_bin);
                    gst_element_set_state(app_ctx->decoder_bin, GST_STATE_NULL);
                    gst_bin_remove(GST_BIN(app_ctx->pipeline), app_ctx->decoder_bin);
                    g_object_unref(decoder_bin);
                }

                if (!is_non_dolby_codec(comp_holder->cur_codec_type) && dolby_graph != GST_GRAPH_TYPE_DOLBY_DEC_ONLY && pcm_postproc_path == PCM_DOLBY_DAP_POSTPROC) {
                    GST_DEBUG_OBJECT (app_ctx->decoder_bin, "removing %" GST_PTR_FORMAT, comp_holder->dolby_postproc_bin);
                    gst_element_set_state(comp_holder->dolby_postproc_bin, GST_STATE_NULL);
                    gst_bin_remove(GST_BIN(app_ctx->decoder_bin), comp_holder->dolby_postproc_bin);
                }

                if (comp_holder->cur_codec_type == GST_CODEC_TYPE_DTSX && dts_graph != GST_GRAPH_TYPE_DTSX_ONLY && pcm_postproc_path == PCM_DTS_VIRTUALX_POSTPROC) {
                    GST_DEBUG_OBJECT (app_ctx->decoder_bin, "removing %" GST_PTR_FORMAT, comp_holder->virtualx_postproc_bin);
                    gst_element_set_state(comp_holder->virtualx_postproc_bin, GST_STATE_NULL);
                    gst_bin_remove(GST_BIN(app_ctx->decoder_bin), comp_holder->virtualx_postproc_bin);
                }

                if (dsd_path == DSD_PATH_NON_NATIVE) {
                    GST_DEBUG_OBJECT (app_ctx->pipeline, "adding %" GST_PTR_FORMAT, app_ctx->avdec);
                    gst_bin_add(GST_BIN(app_ctx->pipeline), app_ctx->avdec);

                    GST_DEBUG_OBJECT(app_ctx->pipeline, "linking..capsfilter->avdec");
                    if (!gst_element_link_pads(app_ctx->capsfilter, "src", app_ctx->avdec, "sink")) {
                        g_printerr("Could not link capsfilter->avdec\n");
                        exit(-1);
                    }

                    GST_DEBUG_OBJECT(app_ctx->pipeline, "linking..avdec->pulsesink");
                    if (!gst_element_link_pads(app_ctx->avdec, "src", app_ctx->pulsesink, "sink")) {
                        g_printerr("Could not link avdec->pulsesink\n");
                        exit(-1);
                    }
                } else if (dsd_path == DSD_PATH_NATIVE) {
                    GST_DEBUG_OBJECT(app_ctx->pipeline, "linking..capsfilter->pulsedirectsink");
                    if (!gst_element_link_pads(app_ctx->capsfilter, "src", app_ctx->pulsedirectsink, "sink")) {
                        g_printerr("Could not link capsfilter->pulsedirectsink\n");
                        exit(-1);
                    }
                }

                gst_element_set_state(app_ctx->pipeline, GST_STATE_PLAYING);
                app_ctx->cur_stream_type = GST_STREAM_TYPE_DSD;
                app_ctx->device_status = GST_DEVICE_ACTIVE;
            break;
            case GST_STREAM_TYPE_DSD:
                GST_CAT_DEBUG(GST_CAT_DEFAULT, "DSD --> DSD");
                /* Set device and caps  */
                g_object_set(G_OBJECT(app_ctx->pulsedirectsrc), "device", name, NULL );
                g_object_set(G_OBJECT(app_ctx->capsfilter), "caps", caps, NULL );
                gst_element_set_state(app_ctx->pipeline, GST_STATE_PLAYING);
                app_ctx->device_status = GST_DEVICE_ACTIVE;
            break;
        }
    } else {
        /* Not PCM */
        switch (app_ctx->cur_stream_type) {
            case GST_STREAM_TYPE_PCM:
                /* If stream is changed from pcm to encoded
                       1. unlink the pcm pipeline
                       2. add dap_postproc_bin and virtualx_postproc_bin to dolby/dts graph
                       3. switch to dolby/dts graph */

                GST_CAT_DEBUG(GST_CAT_DEFAULT, "PCM --> ENCODED");
                if ( !app_ctx->is_stream_detect_plugin_available ) {
                    /* stream detect plugin is not available
                     * Don't set pipeline to playing state */
                    return FALSE;
                }
                GST_DEBUG_OBJECT (app_ctx->pipeline, "removing %" GST_PTR_FORMAT, app_ctx->pcm_stream_detect);
                gst_element_set_state(app_ctx->pcm_stream_detect, GST_STATE_NULL);
                gst_bin_remove(GST_BIN(app_ctx->pipeline), app_ctx->pcm_stream_detect);

                /* Set device and caps  */
                g_object_set(G_OBJECT(app_ctx->pulsesrc), "device", name, NULL);
                g_object_set(G_OBJECT(app_ctx->capsfilter), "caps", caps, NULL );

                if (pcm_postproc_path == PCM_DOLBY_DAP_POSTPROC) {
                    GST_DEBUG_OBJECT (app_ctx->pipeline, "removing %" GST_PTR_FORMAT, comp_holder->dolby_postproc_bin);
                    gst_element_set_state(comp_holder->dolby_postproc_bin, GST_STATE_NULL);
                    gst_bin_remove(GST_BIN(app_ctx->pipeline), comp_holder->dolby_postproc_bin);
                } else if (pcm_postproc_path == PCM_DTS_VIRTUALX_POSTPROC) {
                    GST_DEBUG_OBJECT (app_ctx->pipeline, "removing %" GST_PTR_FORMAT, comp_holder->virtualx_postproc_bin);
                    gst_element_set_state(comp_holder->virtualx_postproc_bin, GST_STATE_NULL);
                    gst_bin_remove(GST_BIN(app_ctx->pipeline), comp_holder->virtualx_postproc_bin);
                }

                GST_DEBUG_OBJECT (app_ctx->pipeline, "adding   %" GST_PTR_FORMAT, app_ctx->stream_detect);
                gst_bin_add(GST_BIN(app_ctx->pipeline), app_ctx->stream_detect);
                GST_DEBUG_OBJECT(app_ctx->pipeline, "linking..capsfilter->iec61937parser");
                if (!gst_element_link_many(app_ctx->capsfilter, app_ctx->stream_detect, NULL )) {
                    g_printerr("Could not link capsfilter -> iec61937parser\n");
                    exit(-1);
                }

                /*Since speaker-mask is updated, so graph has to be updated */
                if ( pcm_postproc_path == PCM_NO_POSTPROC &&
                      is_graph_updated  &&
                      !is_non_dolby_codec(comp_holder->cur_codec_type)  )
                            create_extended_or_regular_graph(app_ctx,is_extended_graph,NULL);

                if ( pcm_postproc_path == PCM_DOLBY_DAP_POSTPROC && !is_non_dolby_codec(comp_holder->cur_codec_type) && dolby_graph != GST_GRAPH_TYPE_DOLBY_DEC_ONLY) {
                    GST_DEBUG_OBJECT (app_ctx->decoder_bin, "adding %" GST_PTR_FORMAT, comp_holder->dolby_postproc_bin);
                    gst_bin_add(GST_BIN(comp_holder->bin), comp_holder->dolby_postproc_bin);

                    switch (dolby_graph) {
                        case GST_GRAPH_TYPE_DOLBY_DEC_OAR_DAP:
                        case GST_GRAPH_TYPE_DOLBY_DEC_DAP_OAR:
                            create_extended_or_regular_graph(app_ctx,is_extended_graph,NULL);
                        break;
                        case GST_GRAPH_TYPE_DOLBY_DEC_DAP:
                            if (comp_holder->cur_codec_type == GST_CODEC_TYPE_MAT) {
                                GST_DEBUG_OBJECT(app_ctx->pipeline, "linking..thdec->dolby_postproc_bin");
                                if (!gst_element_link_pads(comp_holder->thdec, "src", comp_holder->dolby_postproc_bin, "sink")) {
                                    g_printerr("Could not link thdec -> dolby_postproc_bin\n");
                                    exit(-1);
                                }
                            } else {
                                GST_DEBUG_OBJECT(app_ctx->pipeline, "linking..ddpdec->dolby_postproc_bin");
                                if (!gst_element_link_pads(comp_holder->ddpdec, "src", comp_holder->dolby_postproc_bin, "sink")) {
                                    g_printerr("Could not link ddpdec -> dolby_postproc_bin\n");
                                    exit(-1);
                                }
                            }

                            GST_DEBUG_OBJECT(app_ctx->pipeline, "linking..dolby_postproc_bin->identity_sink");
                            if (!gst_element_link_pads(comp_holder->dolby_postproc_bin, "src", comp_holder->identity_sink,
                                "sink")) {
                                g_printerr("Could not link dolby_postproc_bin -> identity_sink\n");
                                exit(-1);
                            }
                            break;
                        default:
                            break;
                    }
                }
                if ( pcm_postproc_path == PCM_DTS_VIRTUALX_POSTPROC && is_dts_codec(comp_holder->cur_codec_type) &&
                            dts_graph != GST_GRAPH_TYPE_DTSX_ONLY) {
                    GST_DEBUG_OBJECT (app_ctx->decoder_bin, "adding %" GST_PTR_FORMAT, comp_holder->virtualx_postproc_bin);
                    gst_bin_add(GST_BIN(comp_holder->bin), comp_holder->virtualx_postproc_bin);
                    if (dts_disable_imax)
                        GST_DEBUG_OBJECT(comp_holder->bin, "linking..dtshddec->virtualx_postproc_bin");
                    else if (dts_enable_pro)
                        GST_DEBUG_OBJECT(comp_holder->bin, "linking..dtsxprodec->virtualx_postproc_bin");
                    else
                        GST_DEBUG_OBJECT(comp_holder->bin, "linking..dtsxdec->virtualx_postproc_bin");
                    if (!gst_element_link_pads(comp_holder->dtsxdec, "src", comp_holder->virtualx_postproc_bin, "sink")) {
                        g_printerr("Could not link dtsxdec->virtualx_postproc_bin\n");
                        exit(-1);
                   }

                    GST_DEBUG_OBJECT(comp_holder->bin, "linking..virtualx_postproc_bin->identity_sink");
                   if (!gst_element_link_pads(comp_holder->virtualx_postproc_bin, "src", comp_holder->identity_sink, "sink")) {
                        g_printerr("Could not link virtualx_postproc_bin->identity_sink\n");
                        exit(-1);
                    }
                }
                gst_element_set_state(app_ctx->pipeline, GST_STATE_PLAYING);
                app_ctx->cur_stream_type = GST_STREAM_TYPE_ENCODED;
                app_ctx->device_status = GST_DEVICE_ACTIVE;
            break;
            case GST_STREAM_TYPE_ENCODED:
                GST_CAT_DEBUG(GST_CAT_DEFAULT, "ENCODED --> ENCODED");
                if ( !app_ctx->is_stream_detect_plugin_available ) {
                    /* stream detect plugin is not available
                     * Don't set pipeline to playing state*/
                    return FALSE ;
                }
                /* Set device and caps  */
                g_object_set(G_OBJECT(app_ctx->pulsesrc), "device", name, NULL );
                g_object_set(G_OBJECT(app_ctx->capsfilter), "caps", caps, NULL );
                /* only go for transition if the decoder is dolby */
                if ( is_graph_updated && !is_non_dolby_codec(comp_holder->cur_codec_type) )
                      create_extended_or_regular_graph(app_ctx,is_extended_graph,NULL);
                gst_element_set_state(app_ctx->pipeline, GST_STATE_PLAYING);
                app_ctx->device_status = GST_DEVICE_ACTIVE;
            break;
            case GST_STREAM_TYPE_DSD:
                GST_CAT_DEBUG(GST_CAT_DEFAULT, "DSD --> ENCODED");

                /* Remove pulsedirectsrc */
                GST_DEBUG_OBJECT (app_ctx->pipeline, "removing %" GST_PTR_FORMAT, app_ctx->pulsedirectsrc);
                gst_element_set_state(app_ctx->pulsedirectsrc, GST_STATE_NULL);
                gst_bin_remove(GST_BIN(app_ctx->pipeline), app_ctx->pulsedirectsrc);

                /* Remove and add capsfilter */
                GST_DEBUG_OBJECT (app_ctx->pipeline, "removing %" GST_PTR_FORMAT, app_ctx->capsfilter);
                gst_element_set_state(app_ctx->capsfilter, GST_STATE_NULL);
                gst_bin_remove(GST_BIN(app_ctx->pipeline), app_ctx->capsfilter);

                GST_DEBUG_OBJECT (app_ctx->pipeline, "adding %" GST_PTR_FORMAT, app_ctx->capsfilter);
                gst_bin_add(GST_BIN(app_ctx->pipeline), app_ctx->capsfilter);

                /* Add pulsesrc */
                GST_DEBUG_OBJECT (app_ctx->pipeline, "adding %" GST_PTR_FORMAT, app_ctx->pulsesrc);
                gst_bin_add(GST_BIN(app_ctx->pipeline), app_ctx->pulsesrc);

                /* Set device and caps  */
                g_object_set(G_OBJECT(app_ctx->pulsesrc), "device", name, NULL );
                g_object_set(G_OBJECT(app_ctx->capsfilter), "caps", caps, NULL );

                GST_DEBUG_OBJECT(app_ctx->pipeline, "linking..pulsesrc->capsfilter");
                if (!gst_element_link_pads(app_ctx->pulsesrc, "src", app_ctx->capsfilter, "sink")) {
                    g_printerr("Could not link pulsesrc->capsfilter\n");
                    exit(-1);
                }

                if (dsd_path == DSD_PATH_NON_NATIVE) {
                    GST_DEBUG_OBJECT (app_ctx->pipeline, "removing %" GST_PTR_FORMAT, app_ctx->avdec);
                    gst_element_set_state(app_ctx->avdec, GST_STATE_NULL);
                    gst_bin_remove(GST_BIN(app_ctx->pipeline), app_ctx->avdec);
                } else if (dsd_path == DSD_PATH_NATIVE) {
                    /* Unlink pulsedirectsink */
                    GST_DEBUG_OBJECT (app_ctx->pipeline, "removing %" GST_PTR_FORMAT, app_ctx->pulsedirectsink);
                    gst_element_set_state(app_ctx->pulsedirectsink, GST_STATE_NULL);
                    gst_bin_remove(GST_BIN(app_ctx->pipeline), app_ctx->pulsedirectsink);

                    /* Add pulsesink */
                    GST_DEBUG_OBJECT (app_ctx->pipeline, "adding %" GST_PTR_FORMAT, app_ctx->pulsesink);
                    gst_bin_add(GST_BIN(app_ctx->pipeline), app_ctx->pulsesink);
                }

                GST_DEBUG_OBJECT (app_ctx->pipeline, "adding   %" GST_PTR_FORMAT, app_ctx->stream_detect);
                gst_bin_add(GST_BIN(app_ctx->pipeline), app_ctx->stream_detect);

                GST_DEBUG_OBJECT(app_ctx->pipeline, "linking..capsfilter->iec61937parser");
                if (!gst_element_link_many(app_ctx->capsfilter, app_ctx->stream_detect, NULL )) {
                    g_printerr("Could not link capsfilter -> iec61937parser\n");
                    exit(-1);
                }

                if ( pcm_postproc_path == PCM_NO_POSTPROC &&
                      is_graph_updated  &&
                      !is_non_dolby_codec(comp_holder->cur_codec_type)  )
                            create_extended_or_regular_graph(app_ctx,is_extended_graph,NULL);

                if ( pcm_postproc_path == PCM_DOLBY_DAP_POSTPROC && !is_non_dolby_codec(comp_holder->cur_codec_type) && dolby_graph != GST_GRAPH_TYPE_DOLBY_DEC_ONLY) {
                    GST_DEBUG_OBJECT (app_ctx->decoder_bin, "adding %" GST_PTR_FORMAT, comp_holder->dolby_postproc_bin);
                    gst_bin_add(GST_BIN(comp_holder->bin), comp_holder->dolby_postproc_bin);

                    switch (dolby_graph) {
                        case GST_GRAPH_TYPE_DOLBY_DEC_OAR_DAP:
                        case GST_GRAPH_TYPE_DOLBY_DEC_DAP_OAR:
                            create_extended_or_regular_graph(app_ctx,is_extended_graph,NULL);
                        break;
                        case GST_GRAPH_TYPE_DOLBY_DEC_DAP:
                            if (comp_holder->cur_codec_type == GST_CODEC_TYPE_MAT) {
                                GST_DEBUG_OBJECT(app_ctx->pipeline, "linking..thdec->dolby_postproc_bin");
                                if (!gst_element_link_pads(comp_holder->thdec, "src", comp_holder->dolby_postproc_bin, "sink")) {
                                    g_printerr("Could not link thdec -> dolby_postproc_bin\n");
                                    exit(-1);
                                }
                            } else {
                                GST_DEBUG_OBJECT(app_ctx->pipeline, "linking..ddpdec->dolby_postproc_bin");
                                if (!gst_element_link_pads(comp_holder->ddpdec, "src", comp_holder->dolby_postproc_bin, "sink")) {
                                    g_printerr("Could not link ddpdec -> dolby_postproc_bin\n");
                                    exit(-1);
                                }
                            }

                            GST_DEBUG_OBJECT(app_ctx->pipeline, "linking..dolby_postproc_bin->identity_sink");
                            if (!gst_element_link_pads(comp_holder->dolby_postproc_bin, "src", comp_holder->identity_sink,
                                "sink")) {
                                g_printerr("Could not link dolby_postproc_bin -> identity_sink\n");
                                exit(-1);
                            }
                            break;
                        default:
                            break;
                    }
                }
                if ( pcm_postproc_path == PCM_DTS_VIRTUALX_POSTPROC && comp_holder->cur_codec_type == GST_CODEC_TYPE_DTSX && dts_graph != GST_GRAPH_TYPE_DTSX_ONLY) {
                    GST_DEBUG_OBJECT (app_ctx->decoder_bin, "adding %" GST_PTR_FORMAT, comp_holder->virtualx_postproc_bin);
                    gst_bin_add(GST_BIN(comp_holder->bin), comp_holder->virtualx_postproc_bin);
                    if (dts_disable_imax)
                        GST_DEBUG_OBJECT(comp_holder->bin, "linking..dtshddec->virtualx_postproc_bin");
                    else if (dts_enable_pro)
                        GST_DEBUG_OBJECT(comp_holder->bin, "linking..dtsxprodec->virtualx_postproc_bin");
                    else
                        GST_DEBUG_OBJECT(comp_holder->bin, "linking..dtsxdec->virtualx_postproc_bin");
                    if (!gst_element_link_pads(comp_holder->dtsxdec, "src", comp_holder->virtualx_postproc_bin, "sink")) {
                        g_printerr("Could not link dtsxdec->virtualx_postproc_bin\n");
                        exit(-1);
                   }

                    GST_DEBUG_OBJECT(comp_holder->bin, "linking..virtualx_postproc_bin->identity_sink");
                   if (!gst_element_link_pads(comp_holder->virtualx_postproc_bin, "src", comp_holder->identity_sink, "sink")) {
                        g_printerr("Could not link virtualx_postproc_bin->identity_sink\n");
                        exit(-1);
                    }
                }

                gst_element_set_state(app_ctx->pipeline, GST_STATE_PLAYING);
                app_ctx->cur_stream_type = GST_STREAM_TYPE_ENCODED;
                app_ctx->device_status = GST_DEVICE_ACTIVE;
            break;
        }
    }
    if (caps != NULL )
        gst_caps_unref(caps);
    return TRUE;
}

static gboolean is_preferred_device (gchar *device_name, gst_device_type_t type)
{
    gint i;
    gboolean ret = FALSE;
    static const char * const hdmi_devices[] = { "regular-hdmi-in", "regular-hdmi-arc", "iec61937-hdmi-in",
                                                 "iec61937-hdmi-arc", "dsd-hdmi-in", NULL };
    static const char * const spdif_devices[] = { "regular-spdif-in", "iec61937-spdif-in", NULL };
    static const char * const linein_devices[] = { "regular-linein", NULL };

    switch (type) {
      case GST_DEVICE_SOURCE_HDMI:
        for (i = 0; hdmi_devices[i]; i++)
          if (!g_strcmp0(hdmi_devices[i], device_name))
            ret = TRUE;
        break;
      case GST_DEVICE_SOURCE_SPDIF:
        for (i = 0; spdif_devices[i]; i++)
          if (!g_strcmp0(spdif_devices[i], device_name))
            ret = TRUE;
        break;
      case GST_DEVICE_SOURCE_LINEIN:
        for (i = 0; linein_devices[i]; i++)
          if (!g_strcmp0(linein_devices[i], device_name))
            ret = TRUE;
        break;
      default:
        break;
    }
    return ret;
}

static GstPadProbeReturn sd_pad_probe_event_cb_pcm_detect (GstPad * pad, GstPadProbeInfo * info, gpointer user_data) {
    sd_test_cxt_t *app_ctx = (sd_test_cxt_t *)user_data;
    GstEvent *event = NULL;
    GstStructure *event_structure = NULL;
    GstStructure *s = NULL;
    gchar *name = NULL;
    GstCaps *caps = NULL;
    GstEventType event_type;
    gst_stream_type_t stream_type = GST_STREAM_TYPE_PCM;
    gst_stream_type_t new_stream_type;
    decoder_bin_t *comp_holder = (decoder_bin_t *) &app_ctx->decoder_components;
    GstElement *decoder_bin = NULL;

    event = gst_pad_probe_info_get_event(info);
    event_type = event->type;

    switch (event_type) {
        case GST_EVENT_CAPS:
            GST_CAT_DEBUG(GST_CAT_DEFAULT, "pcmdetector pad is blocked now");

            /* Parse caps */
            gst_event_parse_caps(event, &caps);
            s = gst_caps_get_structure(caps, 0);
            name = gst_structure_get_name(s);
            g_assert(name);

            GST_CAT_DEBUG(GST_CAT_DEFAULT, "pcmdetector got new caps - %s\n", name);

            if (!g_strcmp0(name, "audio/x-dts")) {
                comp_holder->new_codec_type = GST_CODEC_TYPE_DTS_CD;
                new_stream_type = GST_STREAM_TYPE_DTS_CD;

                if (!comp_holder->is_dtsdec_plugin_available) {
                    GST_CAT_DEBUG(GST_CAT_DEFAULT, "Cannot decode DTS content. Decoder not available");
                    return GST_PAD_PROBE_DROP;
                }
            } else if (!g_strcmp0(name, "audio/x-raw")) {
                new_stream_type = GST_STREAM_TYPE_PCM;
            }

            if (new_stream_type == app_ctx->pcm_decoded_stream_type) {
                GST_CAT_DEBUG(GST_CAT_DEFAULT, "previous stream and new stream (codec) type are same");
                GST_CAT_DEBUG(GST_CAT_DEFAULT, "no need to swap the decoders");
                goto exit;
            } else {
                if (new_stream_type == GST_STREAM_TYPE_PCM) {
                    GST_CAT_DEBUG(GST_CAT_DEFAULT, "PCM type detected");
                    app_ctx->pcm_decoded_stream_type = GST_STREAM_TYPE_PCM;

                    decoder_bin = gst_bin_get_by_name(GST_BIN(app_ctx->pipeline), "Decoder-Bin");
                    if (decoder_bin != NULL) {
                        GST_DEBUG_OBJECT (app_ctx->pipeline, "removing %" GST_PTR_FORMAT, app_ctx->decoder_bin);
                        gst_element_set_state(app_ctx->decoder_bin, GST_STATE_NULL);
                        gst_bin_remove(GST_BIN(app_ctx->pipeline), app_ctx->decoder_bin);
                        g_object_unref(decoder_bin);
                    }

                    if (pcm_postproc_path == PCM_NO_POSTPROC) {
                        GST_DEBUG_OBJECT(app_ctx->pipeline, "linking..pcm_stream_detect->pulsesink");
                        if (!gst_element_link(app_ctx->pcm_stream_detect, app_ctx->pulsesink)) {
                            g_printerr("Could not link pcm_stream_detect to pulsesink\n");
                            exit(-1);
                        }
                    } else {
                        if (pcm_postproc_path == PCM_DOLBY_DAP_POSTPROC) {
                            GST_DEBUG_OBJECT(app_ctx->pipeline, "linking..pcm_stream_detect->dolby_postproc_bin");
                            if (!gst_element_link(app_ctx->pcm_stream_detect, comp_holder->dolby_postproc_bin)) {
                                g_printerr("Could not link pcm_stream_detect to dolby_postproc_bin\n");
                                exit(-1);
                            }

                            GST_DEBUG_OBJECT(app_ctx->pipeline, "linking..dolby_postproc_bin->pulsesink");
                            if (!gst_element_link(comp_holder->dolby_postproc_bin, app_ctx->pulsesink)) {
                                g_printerr("Could not link dolby_postproc_bin to pulsesink\n");
                                exit(-1);
                            }
                        }
                        if (pcm_postproc_path == PCM_DTS_VIRTUALX_POSTPROC) {
                            GST_DEBUG_OBJECT(app_ctx->pipeline, "linking..pcm_stream_detect->virtualx_postproc_bin");
                            if (!gst_element_link(app_ctx->pcm_stream_detect, comp_holder->virtualx_postproc_bin)) {
                                g_printerr("Could not link pcm_stream_detect to virtualx_postproc_bin\n");
                                exit(-1);
                            }

                            GST_DEBUG_OBJECT(app_ctx->pipeline, "linking..virtualx_postproc_bin->pulsesink");
                            if (!gst_element_link(comp_holder->virtualx_postproc_bin, app_ctx->pulsesink)) {
                                g_printerr("Could not link virtualx_postproc_bin to pulsesink\n");
                                exit(-1);
                            }
                        }
                    }

                    /* Once PCM path is set, always come out of sync mode in stream detectors */
                    g_object_set(G_OBJECT(app_ctx->stream_detect), "decode-error", FALSE, NULL );
                    g_object_set(G_OBJECT(app_ctx->pcm_stream_detect), "decode-error", FALSE, NULL );

                    GST_CAT_DEBUG(GST_CAT_DEFAULT, "unblocking pcmdetector blocked pad");
                    goto exit;
                } else if (new_stream_type == GST_STREAM_TYPE_DTS_CD) {
                    GST_CAT_DEBUG(GST_CAT_DEFAULT, "DTS CD type detected");

                    /* If prev PCM detected type not equal to DTS CD */
                    if (app_ctx->pcm_decoded_stream_type != new_stream_type) {
                        /* Unlink PCM stream detector and Pulsesink */
                        GST_DEBUG_OBJECT(app_ctx->pipeline, "unlinking..pcm_stream_detect->pulsesink");
                        gst_element_unlink(app_ctx->pcm_stream_detect, app_ctx->pulsesink);
                    }

                    app_ctx->pcm_decoded_stream_type = new_stream_type;
                    stream_type_changed(app_ctx->pcm_decoded_stream_type,
                                    comp_holder->new_codec_type, app_ctx);
                }
            }

            if (!is_non_dolby_codec(comp_holder->new_codec_type) && comp_holder->is_dap_plugin_available == FALSE && dolby_graph != GST_GRAPH_TYPE_DOLBY_DEC_ONLY)
                GST_CAT_WARNING(GST_CAT_DEFAULT, "Dolby DAP not found! DAP post processing is disabled");

            if (!is_non_dolby_codec(comp_holder->new_codec_type) && comp_holder->is_oar_plugin_available == FALSE && dolby_graph != GST_GRAPH_TYPE_DOLBY_DEC_ONLY)
                GST_CAT_WARNING(GST_CAT_DEFAULT, "Dolby OAR not found! Atmos processing is disabled");

            if (is_dts_codec(comp_holder->new_codec_type) &&
                    comp_holder->is_soundx_plugin_available == FALSE && dts_graph != GST_GRAPH_TYPE_DTSX_ONLY)
                GST_CAT_WARNING(GST_CAT_DEFAULT, "Soundx not found! Soundx processing is disabled");

            if (is_dts_codec(comp_holder->new_codec_type) &&
                    comp_holder->is_mcdyn_plugin_available == FALSE && dts_graph != GST_GRAPH_TYPE_DTSX_ONLY)
                GST_CAT_WARNING(GST_CAT_DEFAULT, "mcdynamics not found! mcdynamics processing is disabled");

            if (comp_holder->new_codec_type != comp_holder->cur_codec_type) {
                swap_decoders_in_decoder_bin(app_ctx);

                gst_element_set_state(app_ctx->pulsesink, GST_STATE_NULL);
                gst_element_set_state(app_ctx->pulsesink, GST_STATE_PLAYING);
            } else {
                GST_CAT_DEBUG(GST_CAT_DEFAULT, "no change in codec type\n");
                GST_CAT_DEBUG(GST_CAT_DEFAULT, "no need to swap the decoders");
                if (NULL != comp_holder->dualmonobin) {
                    GST_CAT_DEBUG(GST_CAT_DEFAULT, "Removing present Dual mono bin\n");
                    gst_element_set_state(comp_holder->dualmonobin, GST_STATE_NULL);
                    gst_bin_remove(GST_BIN(comp_holder->bin), comp_holder->dualmonobin);
                    gst_object_unref (comp_holder->dualmonobin);
                    comp_holder->dualmonobin = NULL;
                }
            }

            /* reset the dual mono flag */
            app_ctx->is_current_stream_dual_mono = FALSE;

            if (app_ctx->pcm_decoded_stream_type == GST_STREAM_TYPE_DTS_CD) {
                decoder_bin = gst_bin_get_by_name(GST_BIN(app_ctx->pipeline), "Decoder-Bin");
                if (decoder_bin == NULL) {
                    /* Unlink PCM stream detector and Pulsesink */
                    GST_DEBUG_OBJECT(app_ctx->pipeline, "unlinking..pcm_stream_detect->pulsesink");
                    gst_element_unlink(app_ctx->pcm_stream_detect, app_ctx->pulsesink);

                    GST_DEBUG_OBJECT (app_ctx->pipeline, "adding %" GST_PTR_FORMAT, app_ctx->decoder_bin);
                    gst_bin_add(GST_BIN(app_ctx->pipeline), app_ctx->decoder_bin);

                    GST_DEBUG_OBJECT(app_ctx->pipeline, "linking..pcm_stream_detect->decoder_bin");
                    if (!gst_element_link_pads(app_ctx->pcm_stream_detect, "src", app_ctx->decoder_bin, "sink")) {
                        g_printerr("Could not link pcm_stream_detect->decoder_bin\n");
                        exit(-1);
                    }

                    GST_DEBUG_OBJECT(app_ctx->pipeline, "linking..decoder_bin->pulsesink");
                    if (!gst_element_link_pads(app_ctx->decoder_bin, "src", app_ctx->pulsesink, "sink")) {
                        g_printerr("Could not link decoder_bin->pulsesink\n");
                        exit(-1);
                    }
                } else {
                    g_object_unref(decoder_bin);
                }
            }

            gst_element_set_state(app_ctx->decoder_bin, GST_STATE_PLAYING);

            GST_CAT_DEBUG(GST_CAT_DEFAULT, "unblocking pcmdetector blocked pad");

            break;
        case GST_EVENT_CUSTOM_DOWNSTREAM:
            event_structure = gst_event_get_structure(event);

            if (event_structure) {
                if (gst_structure_has_name(event_structure, "PCM-Zero")) {
                    GST_CAT_DEBUG(GST_CAT_DEFAULT, "PCM-Zero");
                    stream_type = GST_STREAM_TYPE_PCM_ZERO;
                    app_ctx->pcm_decoded_stream_type = GST_STREAM_TYPE_PCM;

                    /* send signal over dbus */
                    stream_type_changed(stream_type, app_ctx->decoder_components.cur_codec_type, app_ctx);
                } else if (gst_structure_has_name(event_structure, "PCM")) {
                    GST_CAT_DEBUG(GST_CAT_DEFAULT, "PCM");
                    stream_type = GST_STREAM_TYPE_PCM;
                    app_ctx->pcm_decoded_stream_type = GST_STREAM_TYPE_PCM;

                    /* send signal over dbus */
                    stream_type_changed(stream_type, app_ctx->decoder_components.cur_codec_type, app_ctx);
                } else if (gst_structure_has_name(event_structure, "unknown")) {
                    /* DTS CD decoder unable to recover. Switch back to PCM */
                    GST_CAT_DEBUG(GST_CAT_DEFAULT, "UNKNOWN --> PCM");

                    /* No need to relink the pipeline, as PCM detector will set caps in the next frame */
                    /* send signal over dbus */
                    stream_type = GST_STREAM_TYPE_PCM;
                    stream_type_changed(stream_type, app_ctx->decoder_components.cur_codec_type, app_ctx);
                } else if (gst_structure_has_name(event_structure, "encoded")) {
                    /* DTS CD decoder recovered. Continue the current pipeline */
                    GST_CAT_DEBUG(GST_CAT_DEFAULT, "UNKNOWN --> DTS CD");

                    return GST_PAD_PROBE_PASS;
                }
            }
        default:
            break;

    }

exit:
    return GST_PAD_PROBE_PASS;
}

static GstPadProbeReturn sd_pad_probe_event_cb_caps (GstPad * pad, GstPadProbeInfo * info, gpointer user_data)
{
    GstPad *srcpad, *sinkpad;
    sd_test_cxt_t *app_ctx = (sd_test_cxt_t *)user_data;
    decoder_bin_t *comp_holder = (decoder_bin_t *) &app_ctx->decoder_components;
    GstEvent *event;
    GstCaps *caps;
    GstStructure *s;
    gchar *name;
    GstElement *decoder_bin = NULL;
    GstStructure *structure;
    GstCaps *pcmcaps = gst_caps_new_simple("audio/x-raw",
                                "format", G_TYPE_STRING, "S16LE",
                                "layout", G_TYPE_STRING, "interleaved",
                                "rate", G_TYPE_INT, 44100,
                                "channels", G_TYPE_INT, 2,
                                NULL);

    if (GST_EVENT_TYPE(GST_PAD_PROBE_INFO_DATA(info)) == GST_EVENT_CUSTOM_DOWNSTREAM) {
        event = gst_pad_probe_info_get_event(info);
        if (event)
            structure = gst_event_get_structure(event);

        if (!structure)
            return GST_PAD_PROBE_DROP;

        if (gst_structure_has_name(structure, "pauseframes") && pause_frames == FALSE) {
            /* send signal to client on pause frames first time */
            raise_pause_burst_signal(app_ctx);
            pause_frames = TRUE;

            return GST_PAD_PROBE_DROP;
        }

        if ((gst_structure_has_name(structure, "discontinuity") && disable_flush_on_discont == FALSE)) {
            GST_DEBUG_OBJECT (app_ctx->pipeline, "Handled stream discontinuity");
        }

        /* Switch to PCM path (Unknown to PCM transition) */
        if (gst_structure_has_name(structure, "unknown") && stream_type_unknown == FALSE) {
            if (g_mutex_trylock(&mutex)) {
                stream_type_unknown = TRUE;

                /* Switch to PCM path */
                GST_CAT_DEBUG(GST_CAT_DEFAULT, "UNKNOWN --> PCM");
                /* Reset PCM stream detector stream type to UNKNOWN */
                app_ctx->pcm_decoded_stream_type = GST_STREAM_TYPE_ERROR;

                /* remove unlinks automatically */
                GST_DEBUG_OBJECT (app_ctx->pipeline, "removing %" GST_PTR_FORMAT, app_ctx->stream_detect);
                gst_element_set_state(app_ctx->stream_detect, GST_STATE_NULL);
                gst_bin_remove(GST_BIN(app_ctx->pipeline), app_ctx->stream_detect);

                decoder_bin = gst_bin_get_by_name(GST_BIN(app_ctx->pipeline), "Decoder-Bin");
                if (decoder_bin != NULL) {
                    GST_DEBUG_OBJECT (app_ctx->pipeline, "removing %" GST_PTR_FORMAT, app_ctx->decoder_bin);
                    gst_element_set_state(app_ctx->decoder_bin, GST_STATE_NULL);
                    gst_bin_remove(GST_BIN(app_ctx->pipeline), app_ctx->decoder_bin);
                    g_object_unref(decoder_bin);
                }

                /* Set device and caps  */
                g_object_set(G_OBJECT(app_ctx->pulsesrc), "device", cur_device_name, NULL );
                g_object_set(G_OBJECT(app_ctx->capsfilter), "caps", cur_caps, NULL );

                if (!is_non_dolby_codec(comp_holder->cur_codec_type) && dolby_graph != GST_GRAPH_TYPE_DOLBY_DEC_ONLY && pcm_postproc_path == PCM_DOLBY_DAP_POSTPROC) {
                    GST_DEBUG_OBJECT (app_ctx->decoder_bin, "removing %" GST_PTR_FORMAT, comp_holder->dolby_postproc_bin);
                    gst_element_set_state(comp_holder->dolby_postproc_bin, GST_STATE_NULL);
                    gst_bin_remove(GST_BIN(app_ctx->decoder_bin), comp_holder->dolby_postproc_bin);
                }

                if (is_dts_codec(comp_holder->cur_codec_type) &&
                        dts_graph != GST_GRAPH_TYPE_DTSX_ONLY && pcm_postproc_path == PCM_DTS_VIRTUALX_POSTPROC) {
                    GST_DEBUG_OBJECT (app_ctx->decoder_bin, "removing %" GST_PTR_FORMAT, comp_holder->virtualx_postproc_bin);
                    gst_element_set_state(comp_holder->virtualx_postproc_bin, GST_STATE_NULL);
                    gst_bin_remove(GST_BIN(app_ctx->decoder_bin), comp_holder->virtualx_postproc_bin);
                }

                GST_DEBUG_OBJECT (app_ctx->pipeline, "adding %" GST_PTR_FORMAT, app_ctx->capssetter);
                gst_bin_add(GST_BIN(app_ctx->pipeline), app_ctx->capssetter);

                g_object_set(G_OBJECT(app_ctx->capssetter), "caps", pcmcaps, "join", FALSE, "replace", TRUE, NULL );
                GST_DEBUG_OBJECT(app_ctx->pipeline, "linking..capsfilter->capssetter");
                if (!gst_element_link(app_ctx->capsfilter, app_ctx->capssetter)) {
                    g_printerr("Could not link capsfilter to capssetter\n");
                    exit(-1);
                }

                GST_DEBUG_OBJECT (app_ctx->pipeline, "adding %" GST_PTR_FORMAT, app_ctx->pcm_stream_detect);
                gst_bin_add(GST_BIN(app_ctx->pipeline), app_ctx->pcm_stream_detect);

                if (pcm_postproc_path == PCM_NO_POSTPROC) {
                    GST_DEBUG_OBJECT(app_ctx->pipeline, "linking..capssetter->pcm_stream_detect");
                    if (!gst_element_link(app_ctx->capssetter, app_ctx->pcm_stream_detect)) {
                        g_printerr("Could not link capssetter to pcm_stream_detect\n");
                        exit(-1);
                    }
                } else {
                    if (pcm_postproc_path == PCM_DOLBY_DAP_POSTPROC) {
                        GST_DEBUG_OBJECT (app_ctx->pipeline, "adding %" GST_PTR_FORMAT, comp_holder->dolby_postproc_bin);
                        gst_bin_add(GST_BIN(app_ctx->pipeline), comp_holder->dolby_postproc_bin);

                        GST_DEBUG_OBJECT(app_ctx->pipeline, "linking..capssetter->pcm_stream_detect");
                        if (!gst_element_link(app_ctx->capssetter, app_ctx->pcm_stream_detect)) {
                            g_printerr("Could not link capssetter to pcm_stream_detect\n");
                            exit(-1);
                        }
                    }

                    if (pcm_postproc_path == PCM_DTS_VIRTUALX_POSTPROC) {
                        GST_DEBUG_OBJECT (app_ctx->pipeline, "adding %" GST_PTR_FORMAT, comp_holder->virtualx_postproc_bin);
                        gst_bin_add(GST_BIN(app_ctx->pipeline), comp_holder->virtualx_postproc_bin);

                        GST_DEBUG_OBJECT(app_ctx->pipeline, "linking..capssetter->pcm_stream_detect");
                        if (!gst_element_link(app_ctx->capssetter, app_ctx->pcm_stream_detect)) {
                            g_printerr("Could not link capssetter to pcm_stream_detect\n");
                            exit(-1);
                        }
                    }
                }

                if (comp_holder->is_dap_plugin_available == FALSE && pcm_postproc_path == PCM_DOLBY_DAP_POSTPROC)
                    GST_CAT_WARNING(GST_CAT_DEFAULT, "Dolby DAP not found! DAP post processing is disabled");
                if (comp_holder->is_soundx_plugin_available == FALSE && pcm_postproc_path == PCM_DTS_VIRTUALX_POSTPROC)
                    GST_CAT_WARNING(GST_CAT_DEFAULT, "Dts soundx not found! Virtualx post processing is disabled");
                if (comp_holder->is_mcdyn_plugin_available == FALSE && pcm_postproc_path == PCM_DTS_VIRTUALX_POSTPROC)
                    GST_CAT_WARNING(GST_CAT_DEFAULT,"Dts mcdyn not found! Virtualx post processing is disabled");

                gst_element_set_state(app_ctx->capssetter, GST_STATE_PLAYING);
                gst_element_set_state(app_ctx->pcm_stream_detect, GST_STATE_PLAYING);
                gst_element_set_state(app_ctx->pipeline, GST_STATE_PLAYING);
                app_ctx->device_status = GST_DEVICE_ACTIVE;

                g_mutex_unlock(&mutex);
                return GST_PAD_PROBE_DROP;
            }
        }

        /* Switch to PCM path (Unknown to PCM transition) */
        if (gst_structure_has_name(structure, "encoded") && stream_type_encoded == FALSE) {
            if (g_mutex_trylock(&mutex)) {
                stream_type_encoded = TRUE;

                /* Switch to PCM path */
                GST_CAT_DEBUG(GST_CAT_DEFAULT, "UNKNOWN --> ENCODED");

                /* Reset PCM stream detector stream type to UNKNOWN */
                app_ctx->pcm_decoded_stream_type = GST_STREAM_TYPE_ERROR;

                g_mutex_unlock(&mutex);
                return GST_PAD_PROBE_PASS;
            }
        }
    }

    /* Check for caps event */
    if (GST_EVENT_TYPE(GST_PAD_PROBE_INFO_DATA(info)) != GST_EVENT_CAPS)
        return GST_PAD_PROBE_PASS;

    GST_CAT_DEBUG(GST_CAT_DEFAULT, "iec61937parser pad is blocked now");
    pause_frames = FALSE;
    stream_type_unknown = FALSE;
    stream_type_encoded = FALSE;

    /* Get caps */
    event = gst_pad_probe_info_get_event(info);
    gst_event_parse_caps(event, &caps);
    s = gst_caps_get_structure(caps, 0);
    name = gst_structure_get_name(s);
    g_assert(name);

    GST_CAT_DEBUG(GST_CAT_DEFAULT, "iec61937parser got new caps - %s\n", name);


    if (strcmp(name, "audio/x-ac3") == 0) {
        comp_holder->new_codec_type = GST_CODEC_TYPE_DD;
        if (!comp_holder->is_ddpdec_plugin_available) {
            GST_CAT_DEBUG(GST_CAT_DEFAULT, "Cannot decode DD content. Decoder not available");
            return GST_PAD_PROBE_DROP;
        }
    } else if (strcmp(name, "audio/x-eac3") == 0) {
        comp_holder->new_codec_type = GST_CODEC_TYPE_DDP;
        if (!comp_holder->is_ddpdec_plugin_available) {
            GST_CAT_DEBUG(GST_CAT_DEFAULT, "Cannot decode DDP content. Decoder not available");
            return GST_PAD_PROBE_DROP;
        }
    } else if (strcmp(name, "audio/x-mat") == 0) {
        comp_holder->new_codec_type = GST_CODEC_TYPE_MAT;
        if (!comp_holder->is_matdec_plugin_available) {
            GST_CAT_DEBUG(GST_CAT_DEFAULT, "Cannot decode MAT content. Decoder not available");
            return GST_PAD_PROBE_DROP;
        }
    }
    else if (strcmp(name, "audio/x-dts") == 0) {
        comp_holder->new_codec_type = GST_CODEC_TYPE_DTSX;
        if (!comp_holder->is_dtsdec_plugin_available) {
            GST_CAT_DEBUG(GST_CAT_DEFAULT, "Cannot decode DTS content. Decoder not available");
            return GST_PAD_PROBE_DROP;
        }
    } else if (strcmp(name, "audio/mpeg") == 0) {
        int version = 0;
        gst_structure_get_int(s, "mpegversion", &version);
        if (version == 1)
            comp_holder->new_codec_type = GST_CODEC_TYPE_MP3;
        else
            comp_holder->new_codec_type = GST_CODEC_TYPE_AAC;

        if (!comp_holder->is_dec_bin_available) {
            GST_CAT_DEBUG(GST_CAT_DEFAULT, "Cannot decode MP3/AAC content. Decoder bin not available");
            return GST_PAD_PROBE_DROP;
        }
    } else if (strcmp(name, "audio/x-wma") == 0) {
        comp_holder->new_codec_type = GST_CODEC_TYPE_WMA;
        if (!comp_holder->is_dec_bin_available) {
            GST_CAT_DEBUG(GST_CAT_DEFAULT, "Cannot decode WMA content. Decoder bin not available");
            return GST_PAD_PROBE_DROP;
        }
    } else if (strcmp(name, "audio/x-raw") == 0) {
        comp_holder->new_codec_type = GST_CODEC_TYPE_ALS;
        if (!comp_holder->is_dec_bin_available) {
            GST_CAT_DEBUG(GST_CAT_DEFAULT, "Cannot decode ALS content. Decoder bin not available");
            return GST_PAD_PROBE_DROP;
        }
    }

    if (!is_non_dolby_codec(comp_holder->new_codec_type) && comp_holder->is_dap_plugin_available == FALSE && dolby_graph != GST_GRAPH_TYPE_DOLBY_DEC_ONLY)
        GST_CAT_WARNING(GST_CAT_DEFAULT, "Dolby DAP not found! DAP post processing is disabled");

    if (!is_non_dolby_codec(comp_holder->new_codec_type) && comp_holder->is_oar_plugin_available == FALSE && dolby_graph != GST_GRAPH_TYPE_DOLBY_DEC_ONLY)
        GST_CAT_WARNING(GST_CAT_DEFAULT, "Dolby OAR not found! Atmos processing is disabled");

    if (!is_non_dolby_codec(comp_holder->new_codec_type) && comp_holder->is_soundx_plugin_available == FALSE && dts_graph != GST_GRAPH_TYPE_DTSX_ONLY)
        GST_CAT_WARNING(GST_CAT_DEFAULT, "Soundx not found! Soundx processing is disabled");

    if (!is_non_dolby_codec(comp_holder->new_codec_type) && comp_holder->is_mcdyn_plugin_available == FALSE && dts_graph != GST_GRAPH_TYPE_DTSX_ONLY)
        GST_CAT_WARNING(GST_CAT_DEFAULT, "mcdynamics not found! mcdynamics processing is disabled");

    /* Based on the new caps from iec61937parser, change the decoder in the bin */
    if (comp_holder->new_codec_type != comp_holder->cur_codec_type) {
        swap_decoders_in_decoder_bin(app_ctx);
        gst_element_set_state(app_ctx->pulsesink, GST_STATE_NULL);
        gst_element_set_state(app_ctx->pulsesink, GST_STATE_PLAYING);
    }
    else {
        GST_CAT_DEBUG(GST_CAT_DEFAULT, "previous stream and new stream (codec) type are same");
        GST_CAT_DEBUG(GST_CAT_DEFAULT, "no need to swap the decoders");
        if (NULL != comp_holder->dualmonobin) {
            GST_CAT_DEBUG(GST_CAT_DEFAULT, "Removing present Dual mono bin\n");
            gst_element_set_state(comp_holder->dualmonobin, GST_STATE_NULL);
            gst_bin_remove(GST_BIN(comp_holder->bin), comp_holder->dualmonobin);
            gst_object_unref (comp_holder->dualmonobin);
            comp_holder->dualmonobin = NULL;
        }
    }

    /* reset the dual mono flag */
    app_ctx->is_current_stream_dual_mono = FALSE;

    decoder_bin = gst_bin_get_by_name(GST_BIN(app_ctx->pipeline), "Decoder-Bin");
    if (decoder_bin == NULL) {
        GST_DEBUG_OBJECT (app_ctx->pipeline, "adding %" GST_PTR_FORMAT, app_ctx->decoder_bin);
        gst_bin_add(GST_BIN(app_ctx->pipeline), app_ctx->decoder_bin);

        GST_DEBUG_OBJECT(app_ctx->pipeline, "linking..iec61937parser->decoder_bin");
        if (!gst_element_link_pads(app_ctx->stream_detect, "src", app_ctx->decoder_bin, "sink")) {
            g_printerr("Could not link iec61937parser->decoder_bin\n");
            exit(-1);
        }

        GST_DEBUG_OBJECT(app_ctx->pipeline, "linking..decoder_bin->pulsesink");
        if (!gst_element_link_pads(app_ctx->decoder_bin, "src", app_ctx->pulsesink, "sink")) {
            g_printerr("Could not link decoder_bin->pulsesink\n");
            exit(-1);
        }
    }
    else {
        g_object_unref(decoder_bin);
    }

    gst_element_set_state(app_ctx->decoder_bin, GST_STATE_PLAYING);

    GST_CAT_DEBUG(GST_CAT_DEFAULT, "unblocking iec61937parser blocked pad");
    return GST_PAD_PROBE_PASS;
}

/* probe to handle the buffer at pulsesrc.
   this will be enabled once we get the first buffer at pulsesink.
   flush the pipeline here to avoid drops and latency due to the initial buffering */
static GstPadProbeReturn sd_pad_probe_buffer_cb_pulsesrc (GstPad * pad, GstPadProbeInfo * info, gpointer user_data)
{
    sd_test_cxt_t *app_ctx = (sd_test_cxt_t *)user_data;
    GstPad *pad2;

    if(app_ctx->wait_for_flush) {
        GST_CAT_DEBUG(GST_CAT_DEFAULT, "flushing the pipeline data");
        pad2 = gst_element_get_static_pad(GST_ELEMENT(app_ctx->capsfilter), "sink");
        flush_downstream(pad2);
        gst_object_unref(pad2);

        GST_CAT_DEBUG(GST_CAT_DEFAULT, "flushing the src ring buffer");
        flush_downstream(pad);

        app_ctx->wait_for_flush = false;
        return GST_PAD_PROBE_DROP;
    }

    GST_CAT_DEBUG(GST_CAT_DEFAULT, "flush done, remove the probe");
    return GST_PAD_PROBE_REMOVE;
}

/* probe to capture caps event at pulsesink.
   set the prebuf value here and enable the probe to handle the first buffer */
static GstPadProbeReturn sd_pad_probe_event_cb_pulsesink (GstPad * pad, GstPadProbeInfo * info, gpointer user_data)
{
    sd_test_cxt_t *app_ctx = (sd_test_cxt_t *)user_data;
    decoder_bin_t *comp_holder = (decoder_bin_t *) &app_ctx->decoder_components;
    GstEvent *event;
    GstCaps *caps;
    GstPad *pad2;
    GstAudioInfo audioinfo= {0};
    guint prebuf_ms;
    gint64 prebuf_bytes;

    if (GST_EVENT_TYPE(GST_PAD_PROBE_INFO_DATA(info)) == GST_EVENT_CAPS) {
        event = gst_pad_probe_info_get_event(info);
        gst_event_parse_caps(event, &caps);
        gst_audio_info_from_caps(&audioinfo,caps);

        app_ctx->sink_ms_bytes = audioinfo.rate * audioinfo.bpf / 1000;

        prebuf_ms = PULSE_SINK_PREBUF;
        prebuf_bytes = prebuf_ms * app_ctx->sink_ms_bytes;

        GST_CAT_DEBUG(GST_CAT_DEFAULT, "pulsesink prebuf = %lu ms", prebuf_ms);
        g_object_set(G_OBJECT(app_ctx->pulsesink), "prebuf", (gint64) prebuf_bytes, NULL);

        app_ctx->wait_for_sink_buffer = true;
        pad2 = gst_element_get_static_pad(app_ctx->pulsesink, "sink");
        gst_pad_add_probe(pad2, GST_PAD_PROBE_TYPE_BUFFER, sd_pad_probe_buffer_cb_pulsesink, app_ctx, NULL );
        gst_object_unref(pad2);
    }

    return GST_PAD_PROBE_PASS;
}

/* probe to handle the buffer at pulsesink.
   replace first buffer with silence to introduce delay before first actual frame.
   once the first buffer is pushed, wait for the flush event to accept next buffer */
static GstPadProbeReturn sd_pad_probe_buffer_cb_pulsesink (GstPad * pad, GstPadProbeInfo * info, gpointer user_data)
{
    sd_test_cxt_t *app_ctx = (sd_test_cxt_t *)user_data;
    decoder_bin_t *comp_holder = (decoder_bin_t *) &app_ctx->decoder_components;
    GstBuffer *buffer;
    GstPad *pad2;
    guint silence_ms;
    guint64 silence_bytes;

    if(app_ctx->wait_for_sink_buffer) {
        GST_CAT_DEBUG(GST_CAT_DEFAULT, "first buffer, push the prebuf silence we want");

        silence_ms = SILENCE_BYTES;
        silence_bytes = silence_ms * app_ctx->sink_ms_bytes;

        buffer = create_silence_buffer(silence_bytes);
        GST_PAD_PROBE_INFO_DATA (info) = buffer;

        app_ctx->wait_for_flush = true;

        pad2 = gst_element_get_static_pad(app_ctx->pulsesrc, "src");
        gst_pad_add_probe(pad2, GST_PAD_PROBE_TYPE_BUFFER, sd_pad_probe_buffer_cb_pulsesrc, app_ctx, NULL );
        gst_object_unref(pad2);

        app_ctx->wait_for_sink_buffer = false;
        return GST_PAD_PROBE_PASS;
    } else if (app_ctx->wait_for_flush) {
        GST_CAT_DEBUG(GST_CAT_DEFAULT, "wait for flush, drop the buffer");
        return GST_PAD_PROBE_DROP;
    }

    GST_CAT_DEBUG(GST_CAT_DEFAULT, "new buffer after flush, remove the probe");
    return GST_PAD_PROBE_REMOVE;
}

/* probe to capture flush event at pulsesink.
   drop them to avoid flushing pulseaudio */
static GstPadProbeReturn sd_pad_probe_flush_cb_pulsesink (GstPad * pad, GstPadProbeInfo * info, gpointer user_data)
{
    if (GST_EVENT_TYPE(GST_PAD_PROBE_INFO_DATA(info)) == GST_EVENT_FLUSH_START)
        GST_CAT_DEBUG(GST_CAT_DEFAULT, "received FLUSH_START");
    if (GST_EVENT_TYPE(GST_PAD_PROBE_INFO_DATA(info)) == GST_EVENT_FLUSH_STOP)
        GST_CAT_DEBUG(GST_CAT_DEFAULT, "received FLUSH_STOP");

    return GST_PAD_PROBE_DROP;
}

static GstBuffer* create_silence_buffer (guint64 size) {
    GstBuffer *buffer = gst_buffer_new_allocate (NULL, size, NULL);
    gst_buffer_memset (buffer, 0, 0, size);
    return buffer;
}

static void flush_downstream(GstPad* pad) {
    GstEvent *flush_start;
    GstEvent *flush_stop;

    flush_start = gst_event_new_flush_start();
    if (!gst_pad_send_event(pad, flush_start)) {
        GST_CAT_DEBUG(GST_CAT_DEFAULT, "failed to send FLUSH_START event");
        return;
    }

    flush_stop = gst_event_new_flush_stop(FALSE);
    if (!gst_pad_send_event(pad, flush_stop)) {
        GST_CAT_DEBUG(GST_CAT_DEFAULT, "failed to send FLUSH_STOP event");
    }
}

static void add_queue_before_decoder (decoder_bin_t *comp_holder, GstElement *decoder) {
    GST_DEBUG_OBJECT (comp_holder->bin, "adding   %" GST_PTR_FORMAT, comp_holder->queue);
    gst_bin_add(GST_BIN(comp_holder->bin), comp_holder->queue);

    GST_DEBUG_OBJECT(comp_holder->bin, "linking..identity_src->queue");
    if (!gst_element_link_pads(comp_holder->identity_src, "src", comp_holder->queue, "sink")) {
        g_printerr("Could not link identity_src->queue\n");
        exit(-1);
    }

    GST_DEBUG_OBJECT(comp_holder->bin, "linking..queue->decoder");
    if (!gst_element_link_pads(comp_holder->queue, "src", decoder, "sink")) {
        g_printerr("Could not link queue->decoder\n");
        exit(-1);
    }
}

static void swap_decoders_in_decoder_bin ( sd_test_cxt_t *app_ctx )
{
    decoder_bin_t *comp_holder = (decoder_bin_t *) &app_ctx->decoder_components;
    switch (comp_holder->cur_codec_type) {
        case GST_CODEC_TYPE_DD:
        case GST_CODEC_TYPE_DDP:
            /* remove unlinks automatically */
            gst_element_set_state(comp_holder->ddpdec, GST_STATE_NULL);
            GST_DEBUG_OBJECT (comp_holder->bin, "removing %" GST_PTR_FORMAT, comp_holder->ddpdec);
            gst_bin_remove(GST_BIN(comp_holder->bin), comp_holder->ddpdec);

            if (is_non_dolby_codec(comp_holder->new_codec_type) && dolby_graph != GST_GRAPH_TYPE_DOLBY_DEC_ONLY) {
                switch (dolby_graph) {
                    case GST_GRAPH_TYPE_DOLBY_DEC_OAR_DAP:
                    case GST_GRAPH_TYPE_DOLBY_DEC_DAP_OAR:
                        gst_element_set_state(comp_holder->oar, GST_STATE_NULL);
                        GST_DEBUG_OBJECT (comp_holder->bin, "removing %" GST_PTR_FORMAT, comp_holder->oar);
                        gst_bin_remove(GST_BIN(comp_holder->bin), comp_holder->oar);

                        GST_DEBUG_OBJECT (comp_holder->bin, "removing %" GST_PTR_FORMAT, comp_holder->dolby_postproc_bin);
                        gst_element_set_state(comp_holder->dolby_postproc_bin, GST_STATE_NULL);
                        gst_bin_remove(GST_BIN(comp_holder->bin), comp_holder->dolby_postproc_bin);
                        break;
                    case GST_GRAPH_TYPE_DOLBY_DEC_DAP:
                        GST_DEBUG_OBJECT (comp_holder->bin, "removing %" GST_PTR_FORMAT, comp_holder->dolby_postproc_bin);
                        gst_element_set_state(comp_holder->dolby_postproc_bin, GST_STATE_NULL);
                        gst_bin_remove(GST_BIN(comp_holder->bin), comp_holder->dolby_postproc_bin);
                        break;
                    default:
                        break;
                }

            }
        break;
        case GST_CODEC_TYPE_MAT:
            /* remove unlinks automatically */
            gst_element_set_state(comp_holder->matdec, GST_STATE_NULL);
            GST_DEBUG_OBJECT (comp_holder->bin, "removing %" GST_PTR_FORMAT, comp_holder->matdec);
            gst_bin_remove(GST_BIN(comp_holder->bin), comp_holder->matdec);
            gst_element_set_state(comp_holder->thdec, GST_STATE_NULL);
            GST_DEBUG_OBJECT (comp_holder->bin, "removing %" GST_PTR_FORMAT, comp_holder->thdec);
            gst_bin_remove(GST_BIN(comp_holder->bin), comp_holder->thdec);

            if (is_non_dolby_codec(comp_holder->new_codec_type) && dolby_graph != GST_GRAPH_TYPE_DOLBY_DEC_ONLY) {
                switch (dolby_graph) {
                    case GST_GRAPH_TYPE_DOLBY_DEC_OAR_DAP:
                    case GST_GRAPH_TYPE_DOLBY_DEC_DAP_OAR:
                        gst_element_set_state(comp_holder->oar, GST_STATE_NULL);
                        GST_DEBUG_OBJECT (comp_holder->bin, "removing %" GST_PTR_FORMAT, comp_holder->oar);
                        gst_bin_remove(GST_BIN(comp_holder->bin), comp_holder->oar);

                        GST_DEBUG_OBJECT (comp_holder->bin, "removing %" GST_PTR_FORMAT, comp_holder->dolby_postproc_bin);
                        gst_element_set_state(comp_holder->dolby_postproc_bin, GST_STATE_NULL);
                        gst_bin_remove(GST_BIN(comp_holder->bin), comp_holder->dolby_postproc_bin);
                        break;
                    case GST_GRAPH_TYPE_DOLBY_DEC_DAP:
                        GST_DEBUG_OBJECT (comp_holder->bin, "removing %" GST_PTR_FORMAT, comp_holder->dolby_postproc_bin);
                        gst_element_set_state(comp_holder->dolby_postproc_bin, GST_STATE_NULL);
                        gst_bin_remove(GST_BIN(comp_holder->bin), comp_holder->dolby_postproc_bin);
                        break;
                    default:
                        break;
                }

            }
        break;
        case GST_CODEC_TYPE_DTSX:
        case GST_CODEC_TYPE_DTS_CD:
            gst_element_set_state(comp_holder->dtsxdec, GST_STATE_NULL);
            /* remove unlinks automatically */
            GST_DEBUG_OBJECT (comp_holder->bin, "removing %" GST_PTR_FORMAT, comp_holder->dtsxdec);
            gst_bin_remove(GST_BIN(comp_holder->bin), comp_holder->dtsxdec);

            if (comp_holder->cur_codec_type == GST_CODEC_TYPE_DTS_CD) {
                gst_element_set_state(comp_holder->queue, GST_STATE_NULL);
                GST_DEBUG_OBJECT (comp_holder->bin, "removing %" GST_PTR_FORMAT, comp_holder->queue);
                gst_bin_remove(GST_BIN(comp_holder->bin), comp_holder->queue);
            }

            if (dts_graph == GST_GRAPH_TYPE_DTSX_VIRTUALX) {
                GST_DEBUG_OBJECT (comp_holder->bin, "removing %" GST_PTR_FORMAT, comp_holder->virtualx_postproc_bin);
                gst_element_set_state(comp_holder->virtualx_postproc_bin, GST_STATE_NULL);
                gst_bin_remove(GST_BIN(comp_holder->bin), comp_holder->virtualx_postproc_bin);
            }
        break;
        case GST_CODEC_TYPE_MP3:
        case GST_CODEC_TYPE_AAC:
        case GST_CODEC_TYPE_WMA:
        case GST_CODEC_TYPE_ALS:
            /* remove unlinks automatically */
            gst_element_set_state(comp_holder->decbin, GST_STATE_NULL);
            GST_DEBUG_OBJECT (comp_holder->bin, "removing %" GST_PTR_FORMAT, comp_holder->decbin);
            gst_bin_remove(GST_BIN(comp_holder->bin), comp_holder->decbin);

            /* Freeing the menory used to store the decodebin's src pad in the
             * new_dec_pad_cb callback */
            if (NULL != app_ctx->decbin_pad_name) {
                g_free(app_ctx->decbin_pad_name);
                app_ctx->decbin_pad_name = NULL;
            }

            if (NULL != comp_holder->dualmonobin)
            {
                GST_CAT_DEBUG(GST_CAT_DEFAULT, "Removing present Dual mono bin\n");
                gst_element_set_state(comp_holder->dualmonobin, GST_STATE_NULL);
                gst_bin_remove(GST_BIN(comp_holder->bin), comp_holder->dualmonobin);
                gst_object_unref (comp_holder->dualmonobin);
                comp_holder->dualmonobin = NULL;
            }

            if (pcm_postproc_path == PCM_DOLBY_DAP_POSTPROC) {
                GST_DEBUG_OBJECT (comp_holder->bin, "removing %" GST_PTR_FORMAT, comp_holder->dolby_postproc_bin);
                gst_element_set_state(comp_holder->dolby_postproc_bin, GST_STATE_NULL);
                gst_bin_remove(GST_BIN(comp_holder->bin), comp_holder->dolby_postproc_bin);
            }
        break;
        default:
            g_printerr("unknown stream type");
        break;
    }

    switch (comp_holder->new_codec_type) {
        case GST_CODEC_TYPE_DD:
        case GST_CODEC_TYPE_DDP:

            switch (dolby_graph) {
                case GST_GRAPH_TYPE_DOLBY_DEC_OAR_DAP:
                case GST_GRAPH_TYPE_DOLBY_DEC_DAP_OAR:
                    GST_DEBUG_OBJECT (comp_holder->bin, "adding   %" GST_PTR_FORMAT, comp_holder->ddpdec);
                    gst_bin_add(GST_BIN(comp_holder->bin), comp_holder->ddpdec);

                    if (is_non_dolby_codec(comp_holder->cur_codec_type)) {
                        GST_DEBUG_OBJECT (comp_holder->bin, "adding   %" GST_PTR_FORMAT, comp_holder->oar);
                        gst_bin_add(GST_BIN(comp_holder->bin), comp_holder->oar);
                        GST_DEBUG_OBJECT (comp_holder->bin, "adding %" GST_PTR_FORMAT, comp_holder->dolby_postproc_bin);
                        gst_bin_add(GST_BIN(comp_holder->bin), comp_holder->dolby_postproc_bin);
                    }

                    GST_DEBUG_OBJECT(comp_holder->bin, "linking..identity_src->ddpdec");
                    if (!gst_element_link_pads(comp_holder->identity_src, "src", comp_holder->ddpdec, "sink")) {
                        g_printerr("Could not link identity_src->ddpdec\n");
                        exit(-1);
                    }
                    create_extended_or_regular_graph(app_ctx,is_extended_graph,"ddpdec");
                  break;
                case GST_GRAPH_TYPE_DOLBY_DEC_DAP:
                    GST_DEBUG_OBJECT (comp_holder->bin, "adding   %" GST_PTR_FORMAT, comp_holder->ddpdec);
                    gst_bin_add(GST_BIN(comp_holder->bin), comp_holder->ddpdec);

                    if (is_non_dolby_codec(comp_holder->cur_codec_type)) {
                        GST_DEBUG_OBJECT (comp_holder->bin, "adding %" GST_PTR_FORMAT, comp_holder->dolby_postproc_bin);
                        gst_bin_add(GST_BIN(comp_holder->bin), comp_holder->dolby_postproc_bin);
                    }

                    GST_DEBUG_OBJECT(comp_holder->bin, "linking..identity_src->ddpdec");
                    if (!gst_element_link_pads(comp_holder->identity_src, "src", comp_holder->ddpdec, "sink")) {
                        g_printerr("Could not link identity_src->ddpdec\n");
                        exit(-1);
                    }

                    GST_DEBUG_OBJECT(comp_holder->bin, "linking..ddpdec->dolby_postproc_bin");
                    if (!gst_element_link_pads(comp_holder->ddpdec, "src", comp_holder->dolby_postproc_bin, "sink")) {
                        g_printerr("Could not link ddpdec->dolby_postproc_bin\n");
                        exit(-1);
                    }

                    if (is_non_dolby_codec(comp_holder->cur_codec_type)) {

                        GST_DEBUG_OBJECT(comp_holder->bin, "linking..dolby_postproc_bin->identity_sink");
                        if (!gst_element_link_pads(comp_holder->dolby_postproc_bin, "src", comp_holder->identity_sink, "sink")) {
                            g_printerr("Could not link dolby_postproc_bin -> identity_sink\n");
                            exit(-1);
                        }
                    }
                    break;
                case GST_GRAPH_TYPE_DOLBY_DEC_ONLY:
                    GST_DEBUG_OBJECT (comp_holder->bin, "adding   %" GST_PTR_FORMAT, comp_holder->ddpdec);
                    gst_bin_add(GST_BIN(comp_holder->bin), comp_holder->ddpdec);


                    GST_DEBUG_OBJECT(comp_holder->bin, "linking..identity_src->ddpdec");
                    if (!gst_element_link_pads(comp_holder->identity_src, "src", comp_holder->ddpdec, "sink")) {
                        g_printerr("Could not link identity_src->ddpdec\n");
                        exit(-1);
                    }

                    GST_DEBUG_OBJECT(comp_holder->bin, "linking..ddpdec->identity_sink");
                    if (!gst_element_link_pads(comp_holder->ddpdec, "src", comp_holder->identity_sink, "sink")) {
                        g_printerr("Could not link ddpdec->identity_sink\n");
                        exit(-1);
                    }
                    break;
                default:
                    break;
            }
        break;
        case GST_CODEC_TYPE_MAT:
            switch (dolby_graph) {
                case GST_GRAPH_TYPE_DOLBY_DEC_OAR_DAP:
                case GST_GRAPH_TYPE_DOLBY_DEC_DAP_OAR:
                    GST_DEBUG_OBJECT (comp_holder->bin, "adding   %" GST_PTR_FORMAT, comp_holder->matdec);
                    gst_bin_add(GST_BIN(comp_holder->bin), comp_holder->matdec);
                    GST_DEBUG_OBJECT (comp_holder->bin, "adding   %" GST_PTR_FORMAT, comp_holder->thdec);
                    gst_bin_add(GST_BIN(comp_holder->bin), comp_holder->thdec);
                    if (is_non_dolby_codec(comp_holder->cur_codec_type)) {
                        GST_DEBUG_OBJECT (comp_holder->bin, "adding   %" GST_PTR_FORMAT, comp_holder->oar);
                        gst_bin_add(GST_BIN(comp_holder->bin), comp_holder->oar);
                        GST_DEBUG_OBJECT (comp_holder->bin, "adding %" GST_PTR_FORMAT, comp_holder->dolby_postproc_bin);
                        gst_bin_add(GST_BIN(comp_holder->bin), comp_holder->dolby_postproc_bin);
                    }

                    GST_DEBUG_OBJECT(comp_holder->bin, "linking..identity_src->matdec");
                    if (!gst_element_link_pads(comp_holder->identity_src, "src", comp_holder->matdec, "sink")) {
                        g_printerr("Could not link identity_src->matdec\n");
                        exit(-1);
                    }

                    GST_DEBUG_OBJECT(comp_holder->bin, "linking..matdec->thdec");
                    if (!gst_element_link_pads(comp_holder->matdec, "src", comp_holder->thdec, "sink")) {
                        g_printerr("Could not link matdec->thdec\n");
                        exit(-1);
                    }

                    create_extended_or_regular_graph(app_ctx,is_extended_graph,"thdec");
                   break;
                case GST_GRAPH_TYPE_DOLBY_DEC_DAP:
                    GST_DEBUG_OBJECT (comp_holder->bin, "adding   %" GST_PTR_FORMAT, comp_holder->matdec);
                    gst_bin_add(GST_BIN(comp_holder->bin), comp_holder->matdec);
                    GST_DEBUG_OBJECT (comp_holder->bin, "adding   %" GST_PTR_FORMAT, comp_holder->thdec);
                    gst_bin_add(GST_BIN(comp_holder->bin), comp_holder->thdec);
                    if (is_non_dolby_codec(comp_holder->cur_codec_type)) {
                        GST_DEBUG_OBJECT (comp_holder->bin, "adding %" GST_PTR_FORMAT, comp_holder->dolby_postproc_bin);
                        gst_bin_add(GST_BIN(comp_holder->bin), comp_holder->dolby_postproc_bin);
                    }

                    GST_DEBUG_OBJECT(comp_holder->bin, "linking..identity_src->matdec");
                    if (!gst_element_link_pads(comp_holder->identity_src, "src", comp_holder->matdec, "sink")) {
                        g_printerr("Could not link identity_src->matdec\n");
                        exit(-1);
                    }

                    GST_DEBUG_OBJECT(comp_holder->bin, "linking..matdec->thdec");
                    if (!gst_element_link_pads(comp_holder->matdec, "src", comp_holder->thdec, "sink")) {
                        g_printerr("Could not link matdec->thdec\n");
                        exit(-1);
                    }

                    GST_DEBUG_OBJECT(comp_holder->bin, "linking..thdec->dolby_postproc_bin");
                    if (!gst_element_link_pads(comp_holder->thdec, "src", comp_holder->dolby_postproc_bin, "sink")) {
                        g_printerr("Could not link thdec->dolby_postproc_bin\n");
                        exit(-1);
                    }

                    if (is_non_dolby_codec(comp_holder->cur_codec_type)) {
                        GST_DEBUG_OBJECT(comp_holder->bin, "linking..dolby_postproc_bin->identity_sink");
                        if (!gst_element_link_pads(comp_holder->dolby_postproc_bin, "src", comp_holder->identity_sink, "sink")) {
                            g_printerr("Could not link dolby_postproc_bin -> identity_sink\n");
                            exit(-1);
                        }
                    }
                    break;
                case GST_GRAPH_TYPE_DOLBY_DEC_ONLY:
                    GST_DEBUG_OBJECT (comp_holder->bin, "adding   %" GST_PTR_FORMAT, comp_holder->matdec);
                    gst_bin_add(GST_BIN(comp_holder->bin), comp_holder->matdec);
                    GST_DEBUG_OBJECT (comp_holder->bin, "adding   %" GST_PTR_FORMAT, comp_holder->thdec);
                    gst_bin_add(GST_BIN(comp_holder->bin), comp_holder->thdec);

                    GST_DEBUG_OBJECT(comp_holder->bin, "linking..identity_src->matdec");
                    if (!gst_element_link_pads(comp_holder->identity_src, "src", comp_holder->matdec, "sink")) {
                        g_printerr("Could not link identity_src->matdec\n");
                        exit(-1);
                    }

                    GST_DEBUG_OBJECT(comp_holder->bin, "linking..matdec->thdec");
                    if (!gst_element_link_pads(comp_holder->matdec, "src", comp_holder->thdec, "sink")) {
                        g_printerr("Could not link matdec->thdec\n");
                        exit(-1);
                    }

                    GST_DEBUG_OBJECT(comp_holder->bin, "linking..thdec->identity_sink");
                    if (!gst_element_link_pads(comp_holder->thdec, "src", comp_holder->identity_sink, "sink")) {
                        g_printerr("Could not link thdec->identity_sink\n");
                        exit(-1);
                    }
                    break;
            }
        break;
        case GST_CODEC_TYPE_DTSX:
        case GST_CODEC_TYPE_DTS_CD:

            if (dts_graph == GST_GRAPH_TYPE_DTSX_ONLY) {
                GST_DEBUG_OBJECT (comp_holder->bin, "adding   %" GST_PTR_FORMAT, comp_holder->dtsxdec);
                gst_bin_add(GST_BIN(comp_holder->bin), comp_holder->dtsxdec);

                if (comp_holder->new_codec_type == GST_CODEC_TYPE_DTS_CD) {
                    add_queue_before_decoder(comp_holder, comp_holder->dtsxdec);
                } else {
                    if (dts_enable_pro)
                        GST_DEBUG_OBJECT(comp_holder->bin, "linking..identity_src->dtsxprodec");
                    else
                        GST_DEBUG_OBJECT(comp_holder->bin, "linking..identity_src->dtsxdec");
                    if (!gst_element_link_pads(comp_holder->identity_src, "src", comp_holder->dtsxdec, "sink")) {
                        g_printerr("Could not link identity_src->dtsxdec\n");
                        exit(-1);
                    }
                }
                if (dts_disable_imax)
                    GST_DEBUG_OBJECT(comp_holder->bin, "linking..dtshddec->identity_sink");
                else if (dts_enable_pro)
                    GST_DEBUG_OBJECT(comp_holder->bin, "linking..dtsxprodec->identity_sink");
                else
                    GST_DEBUG_OBJECT(comp_holder->bin, "linking..dtsxdec->identity_sink");
                if (!gst_element_link_pads(comp_holder->dtsxdec, "src", comp_holder->identity_sink, "sink")) {
                    g_printerr("Could not link dtsxdec->identity_sink\n");
                    exit(-1);
                }
            }
            else {
                GST_DEBUG_OBJECT (comp_holder->bin, "adding   %" GST_PTR_FORMAT, comp_holder->dtsxdec);
                gst_bin_add(GST_BIN(comp_holder->bin), comp_holder->dtsxdec);
                GST_DEBUG_OBJECT (comp_holder->bin, "adding   %" GST_PTR_FORMAT, comp_holder->virtualx_postproc_bin);
                gst_bin_add(GST_BIN(comp_holder->bin), comp_holder->virtualx_postproc_bin);

                if (comp_holder->new_codec_type == GST_CODEC_TYPE_DTS_CD) {
                    add_queue_before_decoder(comp_holder, comp_holder->dtsxdec);
                } else {
                    GST_DEBUG_OBJECT(comp_holder->bin, "linking..identity_src->dtsxdec");
                    if (!gst_element_link_pads(comp_holder->identity_src, "src", comp_holder->dtsxdec, "sink")) {
                        g_printerr("Could not link identity_src->dtsxdec\n");
                        exit(-1);
                    }
                }
                if (dts_disable_imax)
                    GST_DEBUG_OBJECT(comp_holder->bin, "linking..dtshddec->virtualx_postproc_bin");
                else if (dts_enable_pro)
                    GST_DEBUG_OBJECT(comp_holder->bin, "linking..dtsxprodec->virtualx_postproc_bin");
                else
                    GST_DEBUG_OBJECT(comp_holder->bin, "linking..dtsxdec->virtualx_postproc_bin");
                if (!gst_element_link_pads(comp_holder->dtsxdec, "src", comp_holder->virtualx_postproc_bin, "sink")) {
                    g_printerr("Could not link dtsxdec->virtualx_postproc_bin\n");
                    exit(-1);
                }

                GST_DEBUG_OBJECT(comp_holder->bin, "linking..virtualx_postproc_bin->identity_sink");
                if (!gst_element_link_pads(comp_holder->virtualx_postproc_bin, "src", comp_holder->identity_sink, "sink")) {
                    g_printerr("Could not link virtualx_postproc_bin->identity_sink\n");
                    exit(-1);
                }
            }
        break;
        case GST_CODEC_TYPE_MP3:
        case GST_CODEC_TYPE_AAC:
        case GST_CODEC_TYPE_WMA:
        case GST_CODEC_TYPE_ALS:
            GST_DEBUG_OBJECT (comp_holder->bin, "adding   %" GST_PTR_FORMAT, comp_holder->decbin);
            gst_bin_add(GST_BIN(comp_holder->bin), comp_holder->decbin);

            if (pcm_postproc_path == PCM_DOLBY_DAP_POSTPROC) {
                GST_DEBUG_OBJECT (comp_holder->bin, "adding %" GST_PTR_FORMAT, comp_holder->dolby_postproc_bin);
                gst_bin_add(GST_BIN(comp_holder->bin), comp_holder->dolby_postproc_bin);
            }

            GST_DEBUG_OBJECT(comp_holder->bin, "linking..identity_src->decbin");
            if (!gst_element_link_pads(comp_holder->identity_src, "src", comp_holder->decbin, "sink")) {
                g_printerr("Could not link identity_src->decbin\n");
                exit(-1);
            }
            /* remaining pipeline is linked once decbin src pad is available in new_dec_pad_cb() */
        break;
        default:
            g_printerr("unknown stream type");
        break;
    }

    comp_holder->cur_codec_type = comp_holder->new_codec_type;
    comp_holder->new_codec_type = -1;
    GST_DEBUG_OBJECT(comp_holder->bin, "swap done");

}

static gboolean device_monitor_bus_call (GstBus * bus, GstMessage * message, gpointer user_data)
{
    GstDevice *device;
    gchar *name;
    gboolean ret;
    sd_test_cxt_t *app_ctx = (sd_test_cxt_t *) user_data;
    GstDeviceMonitor *monitor = (GstDeviceMonitor *) app_ctx->monitor;

    switch (GST_MESSAGE_TYPE(message)) {
        case GST_MESSAGE_DEVICE_ADDED:
            gst_message_parse_device_added(message, &device);
            name = get_device_name(device);
            if (name) {
                if (is_preferred_device(name, source)) {
                    if (app_ctx->device_status == GST_DEVICE_ACTIVE) {
                        GST_CAT_DEBUG(GST_CAT_DEFAULT, "Busy : We are already playing from [%s]\n", app_ctx->dev_name);
                        g_free(name);
                        break;
                    }
                    g_strlcpy(app_ctx->dev_name, name, GST_DEVICE_NAMELEN);
                    GST_CAT_DEBUG(GST_CAT_DEFAULT, "Device added: [%s]", name);
                    if ( (ret = device_added(device, app_ctx->dev_name, app_ctx))) {
                        GST_CAT_DEBUG(GST_CAT_DEFAULT, "Playing from [%s]", app_ctx->dev_name);
                    } else {
                        GST_CAT_WARNING(GST_CAT_DEFAULT, "Iec61937parser is not found! IEC Streams will be dropped ");
                        GST_CAT_DEBUG(GST_CAT_DEFAULT, "[%s]: pipeline is in NULL state", app_ctx->dev_name);
                    }
                } else
                    GST_CAT_DEBUG(GST_CAT_DEFAULT, "Device added: [%s]. Not a %s device - skipping", name,
                                  source_type[source]);
                g_free(name);
            }
        break;
        case GST_MESSAGE_DEVICE_REMOVED:
            gst_message_parse_device_removed(message, &device);
            name = get_device_name(device);
            if (name) {
                if (is_preferred_device(name, source)) {
                    if (app_ctx->device_status == GST_DEVICE_ACTIVE) {
                        if (!g_strcmp0(app_ctx->dev_name, name)) {
                            GST_CAT_DEBUG(GST_CAT_DEFAULT, "Device removed: [%s]. Stopping playback from [%s]",
                                          app_ctx->dev_name, app_ctx->dev_name);
                            device_removed(app_ctx);
                            g_free(name);
                            break;
                        } else
                            GST_CAT_DEBUG(GST_CAT_DEFAULT, "Device removed: [%s]. Not a device we are playing from",
                                          app_ctx->dev_name);
                    } else
                        GST_CAT_DEBUG(GST_CAT_DEFAULT, "Device removed: [%s]. Not an active device", app_ctx->dev_name);
                } else
                    GST_CAT_DEBUG(GST_CAT_DEFAULT, "Device removed: [%s]. Not a %s device - skipping", name,
                                  source_type[source]);
                g_free(name);
            }
        break;
        default:
        break;

            return G_SOURCE_CONTINUE;
    }
}
/* Probe for devices */
static gboolean probe_audio_source_devices(sd_test_cxt_t *app_ctx)
{
    gboolean device_found=FALSE;
    GList *devices;
    gchar *str;

    devices = gst_device_monitor_get_devices(app_ctx->monitor);
    if (devices != NULL ) {
        while (devices != NULL ) {
            GstDevice *device = devices->data;
            if (device_found == FALSE) {
                    str = get_device_name(device);
                    if (str) {
                        if (is_preferred_device(str, source)) {
                            g_strlcpy(app_ctx->dev_name, str, GST_DEVICE_NAMELEN);
                            GST_CAT_DEBUG(GST_CAT_DEFAULT, "Device found: [%s]", app_ctx->dev_name);
                            if (app_ctx->device_status == GST_DEVICE_INACTIVE) {
                                device_added(device, app_ctx->dev_name, app_ctx);
                                GST_CAT_DEBUG(GST_CAT_DEFAULT, "Playing from [%s]", app_ctx->dev_name);
                                device_found = TRUE;
                                gst_object_unref(device);
                                devices = g_list_delete_link(devices, devices);
                                g_free(str);
                                continue;
                            }
                            else
                                GST_CAT_DEBUG(GST_CAT_DEFAULT, "Busy : We are already playing from [%s]", app_ctx->dev_name);
                        }
                        else
                            GST_CAT_DEBUG(GST_CAT_DEFAULT, "Device found: [%s]. Not a %s device - skipping", str,
                    source_type[source]);
                    g_free(str);
                    }
            }
            gst_object_unref(device);
            devices = g_list_delete_link(devices, devices);
        }
    }
    return device_found;
}

static gboolean pipeline_bus_call (GstBus *bus, GstMessage *msg, gpointer data)
{
    sd_test_cxt_t *app_ctx = (sd_test_cxt_t *) data;
    GList *devices;
    gchar *str;
    gboolean format_changed = FALSE;
    gboolean device_active = FALSE;
    gboolean ret;
    decoder_bin_t *comp_holder = &(app_ctx->decoder_components);
    GstElement *decoder_bin = NULL;

    switch (GST_MESSAGE_TYPE(msg)) {

        case GST_MESSAGE_EOS:
            GST_CAT_DEBUG(GST_CAT_DEFAULT, "End of stream");
            /* Reset the is_current_stream_dual_mono variable*/
            app_ctx->is_current_stream_dual_mono = FALSE;
            g_main_loop_quit(app_ctx->loop);
        break;

        case GST_MESSAGE_ERROR: {
            gchar *debug;
            GError *error;

            /* Reset the is_current_stream_dual_mono variable*/
            app_ctx->is_current_stream_dual_mono = FALSE;
            gst_message_parse_error(msg, &error, &debug);
            g_free(debug);

            if (!g_strcmp0(error->message, "Disconnected: Connection terminated")) {
                GST_CAT_DEBUG(GST_CAT_DEFAULT, "Disconnected: Connection terminated");
                format_changed = TRUE;
            } else if (!g_strcmp0(error->message, "Disconnected: Entity killed")) {
                GST_CAT_DEBUG(GST_CAT_DEFAULT, "Disconnected: Entity killed");
                format_changed = TRUE;
            } else if (!g_strcmp0(error->message, "Failed to connect stream: Timeout")) {
                GST_CAT_DEBUG(GST_CAT_DEFAULT, "Failed to connect stream: Timeout");
                /* Try to reopen the device if exists */
                format_changed = TRUE;
            } else if (g_error_matches(error, GST_LIBRARY_ERROR, GST_LIBRARY_ERROR_INIT)) {
                /* This case is specifically for DTS & DD 2ch/48kHz clips if license validation fails.
                 * Format change can happen between DTX DVD & Dolby Digital without stream restart.
                 * Pipeline goes to NULL state on error if module init fails.
                 * Audio will be mute until we switch to a file where stream restart happens ie., DDP, THD, MAT (transmission rate in 192kHz).
                 * But if switch between AC3 & DTS, we are in a dead lock and audio will be mute.
                 */
                GST_CAT_ERROR(GST_CAT_DEFAULT, "%s", error->message);
                if (app_ctx->device_status == GST_DEVICE_ACTIVE
                    && GST_STREAM_TYPE_ENCODED == app_ctx->cur_stream_type) {
                    GST_DEBUG_OBJECT (app_ctx->pipeline, "removing %" GST_PTR_FORMAT, app_ctx->decoder_bin);
                    gst_bin_remove(GST_BIN(app_ctx->pipeline), app_ctx->decoder_bin);
                }
                GST_CAT_DEBUG(GST_CAT_DEFAULT, "Restarting Pipeline..");
                gst_element_set_state(app_ctx->pipeline, GST_STATE_NULL);
                gst_element_set_state(app_ctx->pipeline, GST_STATE_PLAYING);
                g_error_free(error);
                module_init_error = TRUE;
                return TRUE;
            } else if (g_error_matches(error, GST_STREAM_ERROR, GST_STREAM_ERROR_DECODE)) {
                /* Upon error from decoder, encoded audio is switched to PCM path if no encoded audio is encountered with in
                 * particular limit.
                 * Once error is received from decoder, stream detector are set in sync/error mode. If the bytes consumed in this mode
                 * is greater than the specified limit, then switch to PCM. It is to note that, if decoder doesn't throw error in next
                 * 1 - 2 frames, it means that the decoder is recovered and stream path continues to be ENCODED.
                */
                if (g_mutex_trylock(&mutex)) {
                    if (app_ctx->cur_stream_type == GST_STREAM_TYPE_ENCODED) {
                        if (GST_OBJECT_CAST(msg->src) == app_ctx->decoder_components.ddpdec) {
                            if ((app_ctx->decoder_components.cur_codec_type == GST_CODEC_TYPE_DD) ||
                                (app_ctx->decoder_components.cur_codec_type == GST_CODEC_TYPE_DDP)) {
                                GST_CAT_ERROR(GST_CAT_DEFAULT, "Error from DD/DDP decoder. [ENCODED->UNKNOWN]");

                                /* Check for encoded audio in dolby stream detector */
                                g_object_set(G_OBJECT(app_ctx->stream_detect), "decode-error", TRUE, NULL );

                                /* Raise Unknown stream type signal */
                                stream_type_changed(GST_STREAM_TYPE_ERROR, comp_holder->new_codec_type, app_ctx);
                            }
                        } else if (GST_OBJECT_CAST(msg->src) == app_ctx->decoder_components.matdec) {
                            if ((app_ctx->decoder_components.cur_codec_type == GST_CODEC_TYPE_MAT)) {
                                GST_CAT_ERROR(GST_CAT_DEFAULT, "Error from MAT decoder. [ENCODED->UNKNOWN]");

                                /* Check for encoded audio in dolby stream detector */
                                g_object_set(G_OBJECT(app_ctx->stream_detect), "decode-error", TRUE, NULL );

                                /* Raise Unknown stream type signal */
                                stream_type_changed(GST_STREAM_TYPE_ERROR, comp_holder->new_codec_type, app_ctx);
                            }
                        } else if (GST_OBJECT_CAST(msg->src) == app_ctx->decoder_components.thdec) {
                            if ((app_ctx->decoder_components.cur_codec_type == GST_CODEC_TYPE_THD)) {
                                GST_CAT_ERROR(GST_CAT_DEFAULT, "Error from THD decoder. [ENCODED->UNKNOWN]");

                                /* Check for encoded audio in dolby stream detector */
                                g_object_set(G_OBJECT(app_ctx->stream_detect), "decode-error", TRUE, NULL );

                                /* Raise Unknown stream type signal */
                                stream_type_changed(GST_STREAM_TYPE_ERROR, comp_holder->new_codec_type, app_ctx);
                            }
                        } else if (GST_OBJECT_CAST(msg->src) == app_ctx->decoder_components.dtsxdec) {
                            if (app_ctx->decoder_components.cur_codec_type == GST_CODEC_TYPE_DTSX) {
                                GST_CAT_ERROR(GST_CAT_DEFAULT, "Error from DTSX decoder. [ENCODED->UNKNOWN]");

                                /* Check for encoded audio in dolby stream detector */
                                g_object_set(G_OBJECT(app_ctx->stream_detect), "decode-error", TRUE, NULL );

                                /* Raise Unknown stream type signal */
                                stream_type_changed(GST_STREAM_TYPE_ERROR, comp_holder->new_codec_type, app_ctx);
                            }
                        } else if (GST_OBJECT_CAST(msg->src) == app_ctx->decoder_components.decbin) {
                            if ((app_ctx->decoder_components.cur_codec_type == GST_CODEC_TYPE_WMA) ||
                                (app_ctx->decoder_components.cur_codec_type == GST_CODEC_TYPE_AAC) ||
                                (app_ctx->decoder_components.cur_codec_type == GST_CODEC_TYPE_MP3)) {
                                GST_CAT_ERROR(GST_CAT_DEFAULT, "Error from decbin decoder. [ENCODED->UNKNOWN]");

                                /* Check for encoded audio in dolby stream detector */
                                g_object_set(G_OBJECT(app_ctx->stream_detect), "decode-error", TRUE, NULL );

                                /* Raise Unknown stream type signal */
                                stream_type_changed(GST_STREAM_TYPE_ERROR, comp_holder->new_codec_type, app_ctx);
                            }
                        } else {
                            GST_CAT_ERROR(GST_CAT_DEFAULT, "Current codec and decoder error doesn't match");

                            /* Raise Unknown stream type signal */
                            stream_type_changed(GST_STREAM_TYPE_ERROR, comp_holder->new_codec_type, app_ctx);
                        }
                    } else if (app_ctx->cur_stream_type == GST_STREAM_TYPE_PCM) {
                        /* PCM detector is linked in pipeline */
                        if (app_ctx->pcm_decoded_stream_type == GST_STREAM_TYPE_DTS_CD) {
                            if (GST_OBJECT_CAST(msg->src) == app_ctx->decoder_components.dtsxdec) {
                                if (app_ctx->decoder_components.cur_codec_type == GST_CODEC_TYPE_DTS_CD) {
                                    GST_CAT_ERROR(GST_CAT_DEFAULT, "Error from DTSX decoder. [PCM->UNKNOWN]");

                                    /* Check for valid DTS audio in pcm stream detector */
                                    g_object_set(G_OBJECT(app_ctx->stream_detect), "decode-error", TRUE, NULL );

                                    /* Raise Unknown stream type signal */
                                    stream_type_changed(GST_STREAM_TYPE_ERROR, comp_holder->new_codec_type, app_ctx);
                                }
                            } else {
                                GST_CAT_ERROR(GST_CAT_DEFAULT, "Current codec and decoder error doesn't match");

                                /* Raise Unknown stream type signal */
                                stream_type_changed(GST_STREAM_TYPE_ERROR, comp_holder->new_codec_type, app_ctx);
                            }
                        }
                    }

                    GST_CAT_DEBUG(GST_CAT_DEFAULT, "Restarting Pipeline..");
                    gst_element_set_state(app_ctx->pipeline, GST_STATE_NULL);
                    gst_element_set_state(app_ctx->pipeline, GST_STATE_PLAYING);
                }

                g_error_free(error);
                g_mutex_unlock(&mutex);
                return TRUE;
            } else if (g_error_matches(error, GST_CORE_ERROR, GST_CORE_ERROR_MISSING_PLUGIN)) {
                /* Decodebin may raise missing plugin error causing the pipeline to go to NULL state.
                 * This happens when depacketizer detects wrong format and sets the path through decodebin.
                 * For example: say DD is detected as WMA. In this case, pipeline goes to NULL, before the
                 * depacketizer could recover and sets proper caps.
                 */
                GST_CAT_ERROR(GST_CAT_DEFAULT, "Error \"%s\" from %s; Setting pipeline to NULL",
                                error->message, GST_OBJECT_NAME(msg->src));
                GST_CAT_DEBUG(GST_CAT_DEFAULT, "Restarting Pipeline..");
                gst_element_set_state(app_ctx->pipeline, GST_STATE_NULL);
                gst_element_set_state(app_ctx->pipeline, GST_STATE_PLAYING);

                g_error_free(error);
                return TRUE;
            } else {
                GST_CAT_ERROR(GST_CAT_DEFAULT, "Error \"%s\" from %s; Setting pipeline to NULL",
                                error->message, GST_OBJECT_NAME(msg->src));
            }
            g_error_free(error);
            handle_error_from_pipeline(app_ctx);

            if (format_changed) {
                devices = gst_device_monitor_get_devices(app_ctx->monitor);
                if (devices != NULL ) {
                    while (devices != NULL ) {
                        GstDevice *device = devices->data;

                        if (device_active == FALSE) {
                            str = get_device_name(device);
                            if (str) {
                                if (!g_strcmp0(app_ctx->dev_name, str)) {
                                    GST_CAT_DEBUG(GST_CAT_DEFAULT, "Format change on device [%s]", app_ctx->dev_name);
                                    if ( (ret = device_added(device, app_ctx->dev_name, app_ctx))) {
                                           GST_CAT_DEBUG(GST_CAT_DEFAULT, "Playing from [%s]", app_ctx->dev_name);
                                     } else {
                                         GST_CAT_WARNING(GST_CAT_DEFAULT, "Iec61937parser is not found! IEC Streams will be dropped ");
                                         GST_CAT_DEBUG(GST_CAT_DEFAULT, "[%s]: pipeline is in NULL state", app_ctx->dev_name);
                                    }
                                    gst_object_unref(device);
                                    devices = g_list_delete_link(devices, devices);
                                    g_free(str);
                                    device_active = TRUE;
                                    continue;
                                }
                                g_free(str);
                            }
                        }
                        gst_object_unref(device);
                        devices = g_list_delete_link(devices, devices);
                    }
                }

                if (!device_active)
                    GST_CAT_DEBUG(GST_CAT_DEFAULT, "Device removed: [%s]. Stopping playback from [%s]",
                                  app_ctx->dev_name, app_ctx->dev_name);
            }
            break;
        }
        break;

        case GST_MESSAGE_STATE_CHANGED: {
            GstState oldstate;
            GstState newstate;

            gst_message_parse_state_changed(msg, &oldstate, &newstate, NULL);
            g_print ("Element %s changed state from %s to %s.\n",
                GST_OBJECT_NAME (msg->src), gst_element_state_get_name (oldstate),
                                            gst_element_state_get_name (newstate));

            if ((!g_strcmp0(GST_OBJECT_NAME(msg->src), "pulsesink")) &&
                                        (newstate == GST_STATE_PLAYING)) {
                if (app_ctx->enforce_pcm) {
                    if ((app_ctx->cur_stream_type == GST_STREAM_TYPE_ENCODED) ||
                 (app_ctx->pcm_decoded_stream_type == GST_STREAM_TYPE_DTS_CD)) {
                        GST_CAT_DEBUG(GST_CAT_DEFAULT, "Set mute on pulsesink");
                        g_object_set(G_OBJECT(app_ctx->pulsesink), "mute",
                                                              true, NULL );
                    } else {
                        GST_CAT_DEBUG(GST_CAT_DEFAULT,
                                        "Set un-mute on pulsesink");
                        g_object_set(G_OBJECT(app_ctx->pulsesink), "mute",
                                                             false, NULL );
                    }
                }
            } else if ((!g_strcmp0(GST_OBJECT_NAME(msg->src), "pipeline")) &&
                                            (newstate == GST_STATE_PLAYING)) {
                stream_type_changed(app_ctx->cur_stream_type,
                          app_ctx->decoder_components.cur_codec_type, app_ctx);
            }
        }

        break;

        case GST_MESSAGE_APPLICATION:
        {
            GST_CAT_DEBUG(GST_CAT_DEFAULT, "Sequence#d %d Got %s from %s..\n",
                    GST_MESSAGE_SEQNUM(msg),
                    GST_MESSAGE_TYPE_NAME(msg),
                    GST_MESSAGE_SRC_NAME(msg));
            if (gst_message_has_name (msg, "isDualMono")) {
                /* Set the is_current_stream_dual_mono variable*/
                app_ctx->is_current_stream_dual_mono = TRUE;
            }
        }
        break;

        default:
        break;
    }

    return TRUE;
}

void cleanup (sd_test_cxt_t *app_ctx)
{
    if (app_ctx->conn != NULL ) {
        dap_prop_deinitialize(&app_ctx->dap_props);
        dbus_connection_flush(app_ctx->conn);
        dbus_connection_unref(app_ctx->conn);
    }
    g_mutex_clear(&mutex);
    gst_object_unref(GST_OBJECT(app_ctx->decoder_bin));
    gst_object_unref(GST_OBJECT(app_ctx->decoder_components.ddpdec));
    gst_object_unref(GST_OBJECT(app_ctx->decoder_components.matdec));
    gst_object_unref(GST_OBJECT(app_ctx->decoder_components.thdec));
    gst_object_unref(GST_OBJECT(app_ctx->decoder_components.dtsxdec));
    gst_object_unref(GST_OBJECT(app_ctx->decoder_components.oar));
    gst_object_unref(GST_OBJECT(app_ctx->stream_detect));
    gst_object_unref(GST_OBJECT(app_ctx->decoder_components.dolby_postproc_bin));
    gst_object_unref(GST_OBJECT(app_ctx->pcm_stream_detect));
    gst_object_unref(GST_OBJECT(app_ctx->decoder_components.virtualx_postproc_bin));
    return;
}

static gboolean low_latency_arg_parser(const gchar *name, const gchar *value, gpointer data, GError **error) {
    static GError error_val;
    error_val.domain = G_OPTION_ERROR;

    if (!value) {
        latency = LATENCY_LOW;
        return TRUE;
    } else if (strcmp(value, "yes") == 0) {
        latency = LATENCY_LOW;
        return TRUE;
    } else if (strcmp(value, "no") == 0) {
        latency = LATENCY_NORMAL;
        return TRUE;
    }

    *error = g_error_new(G_OPTION_ERROR, G_OPTION_ERROR_BAD_VALUE, "Invalid value '%s' for option %s", value, name);
    return FALSE;
}

/* DBUS properties for loopback */

 DBusHandlerResult loop_back_app_set_property (DBusConnection *conn, DBusMessage *msg, void *userdata)
{
     DBusHandlerResult r = DBUS_HANDLER_RESULT_HANDLED;
     DBusMessageIter msg_iter;
     int16_t prop_range = 0;
     dbus_bool_t ret;
     DBusMessage *reply = NULL;
     sd_test_cxt_t *app_ctx = (sd_test_cxt_t *) userdata;
     const char* property;
     const char *property_interface;
     gint prop_val;
     DBusMessageIter variant_iter;

     assert(conn);
     assert(msg);
     assert(dbus_message_get_interface(msg));
     assert(dbus_message_get_member(msg));
     assert(dbus_message_get_signature(msg));

     dbus_message_iter_init(msg, &msg_iter);
     dbus_message_iter_get_basic(&msg_iter, &property_interface);
     dbus_message_iter_next(&msg_iter);
     dbus_message_iter_get_basic(&msg_iter, &property);

     /* check for property string */
    for (prop_range = 0; prop_range <LOOP_BACK_PROP_COUNT; prop_range++) {
        if (strcmp(loop_back_property_handlers[prop_range].property_name, property) == 0) {
            break;
        }
    }

    if ( prop_range == LOOP_BACK_PROP_COUNT ) {
        GST_CAT_DEBUG(GST_CAT_DEFAULT,"Not a valid property! \n");
        return DBUS_HANDLER_RESULT_NOT_YET_HANDLED;
    }
    dbus_message_iter_next(&msg_iter);
    dbus_message_iter_recurse(&msg_iter, &variant_iter);

    /* Change to switch-case if more properties added */
    if ( prop_range == LOOP_BACK_PROP_SOURCE ) {
        dbus_message_iter_get_basic(&variant_iter, &prop_val);
        if ( source == prop_val ) {
             GST_CAT_DEBUG(GST_CAT_DEFAULT," Same source is configured.Playing...");
             goto finish;
        }
        if ( prop_val == GST_DEVICE_SOURCE_HDMI ) {
            source= GST_DEVICE_SOURCE_HDMI;
            GST_CAT_DEBUG(GST_CAT_DEFAULT, "source changed to HDMI \n");

        } else if ( prop_val == GST_DEVICE_SOURCE_SPDIF ) {
            source = GST_DEVICE_SOURCE_SPDIF;
            GST_CAT_DEBUG(GST_CAT_DEFAULT, "source changed to SPDIF \n");

        } else if ( prop_val == GST_DEVICE_SOURCE_LINEIN) {
            source = GST_DEVICE_SOURCE_LINEIN;
            GST_CAT_DEBUG(GST_CAT_DEFAULT, "source changed to LINEIN \n");

        } else {
            GST_CAT_WARNING(GST_CAT_DEFAULT," not a proper source value! \n");
            return DBUS_HANDLER_RESULT_NOT_YET_HANDLED;
        }
        device_removed(app_ctx);
        probe_audio_source_devices(app_ctx);
     }

    finish:
    reply = dbus_message_new_method_return(msg);
    dbus_connection_send(conn, reply, NULL);

    if (reply)
        dbus_message_unref(reply);

    return r;
}

void loop_back_dbus_append_basic_variant (DBusMessageIter *iter, int type, void *data)
{
    DBusMessageIter variant_iter;

    assert(iter);
    assert(dbus_type_is_basic(type));
    assert(data);

    assert(dbus_message_iter_open_container(iter, DBUS_TYPE_VARIANT, signature_from_basic_type(type), &variant_iter));
    assert(dbus_message_iter_append_basic(&variant_iter, type, data));
    assert(dbus_message_iter_close_container(iter, &variant_iter));
}

void loop_back_dbus_append_basic_variant_dict_entry (DBusMessageIter *iter, const char *key, int type, void *data)
{
    DBusMessageIter new_entry_iter;

    assert(iter);
    assert(key);
    assert(dbus_type_is_basic(type));
    assert(data);

    assert(dbus_message_iter_open_container(iter, DBUS_TYPE_STRUCT, NULL, &new_entry_iter));
    assert(dbus_message_iter_append_basic(&new_entry_iter, DBUS_TYPE_STRING, &key));
    loop_back_dbus_append_basic_variant(&new_entry_iter, type, data);
    assert(dbus_message_iter_close_container(iter, &new_entry_iter));
}

void loop_back_dbus_send_basic_variant_reply (DBusConnection *c, DBusMessage *in_reply_to, int type, void *data)
{
    DBusMessage *reply = NULL;
    DBusMessageIter msg_iter;
    DBusMessageIter variant_iter;

    assert(c);
    assert(in_reply_to);
    assert(dbus_type_is_basic(type));
    assert(data);

    assert((reply = dbus_message_new_method_return(in_reply_to)));
    dbus_message_iter_init_append(reply, &msg_iter);
    assert(dbus_message_iter_open_container(&msg_iter, DBUS_TYPE_VARIANT, signature_from_basic_type(type),
                                            &variant_iter));
    assert(dbus_message_iter_append_basic(&variant_iter, type, data));
    assert(dbus_message_iter_close_container(&msg_iter, &variant_iter));
    assert(dbus_connection_send(c, reply, NULL));
    dbus_message_unref(reply);
}

DBusHandlerResult loop_back_app_get_property (DBusConnection *conn, DBusMessage *msg)
{
    const char *loop_back_prop_string = NULL;
    DBusMessageIter msg_iter;
    dbus_int32_t loopback_prop_source;
    int16_t prop_range = 0;

    assert(conn);
    assert(msg);
    assert(dbus_message_iter_init(msg, &msg_iter));
    assert(dbus_message_iter_next(&msg_iter));

    dbus_message_iter_get_basic(&msg_iter, &loop_back_prop_string);

    for (prop_range = 0; prop_range < LOOP_BACK_PROP_COUNT; prop_range++) {
        if (strcmp(loop_back_property_handlers[prop_range].property_name, loop_back_prop_string) == 0) {
            break;
        }
    }
    /* Change to switch-case if more properties added */
    if ( prop_range == LOOP_BACK_PROP_SOURCE ) {
        loopback_prop_source = source;
        loop_back_dbus_send_basic_variant_reply(conn, msg,DBUS_TYPE_INT32, &loopback_prop_source);
    } else {
        GST_CAT_WARNING(GST_CAT_DEFAULT," not a defined property! \n");
        return DBUS_HANDLER_RESULT_NOT_YET_HANDLED;
    }
}

DBusHandlerResult loop_back_app_get_all_properties (DBusConnection *conn, DBusMessage *msg)
{
    DBusMessage *reply = NULL;
    DBusMessageIter msg_iter, dict_iter;

    assert(conn);
    assert(msg);
    assert((reply = dbus_message_new_method_return(msg)));

    dbus_message_iter_init_append(reply, &msg_iter);
    /* Add all properties to container */
    assert(dbus_message_iter_open_container(&msg_iter, DBUS_TYPE_ARRAY, "(sv)", &dict_iter));

    loop_back_dbus_append_basic_variant_dict_entry(&dict_iter,loop_back_property_handlers[LOOP_BACK_PROP_SOURCE].property_name,
                                             DBUS_TYPE_INT32, &source);

    assert(dbus_message_iter_close_container(&msg_iter, &dict_iter));
    assert(dbus_connection_send(conn, reply, NULL));
    dbus_message_unref(reply);
}

/* Function: create_dual_mono_bin
 *
 * This function creates the Dual-Mono-Bin required for Dual Mono handling. */
gboolean create_dual_mono_bin (decoder_bin_t *comp_holder)
{
    GstPad *pad;
    GstCaps *caps = NULL;
    gboolean ret = TRUE;

    GST_CAT_DEBUG(GST_CAT_DEFAULT, "Entered %s\n", __func__);
    comp_holder->de_interleave = gst_element_factory_make("deinterleave", "de_interleave");
    g_assert(comp_holder->de_interleave);

    comp_holder->multi_queue = gst_element_factory_make("multiqueue", "multi_queue");
    g_assert(comp_holder->multi_queue);

    comp_holder->input_selector = gst_element_factory_make("input-selector", "input_selector");
    g_assert(comp_holder->input_selector);

    comp_holder->audio_converter = gst_element_factory_make("audioconvert", "audio_converter");
    g_assert(comp_holder->audio_converter);

    comp_holder->audio_converter_filter = gst_element_factory_make("capsfilter",
            "audio_converter_filter");
    g_assert(comp_holder->audio_converter_filter);

    comp_holder->dualmonobin = gst_bin_new("Dual-Mono-Bin");
    g_assert(comp_holder->dualmonobin);

    GST_CAT_DEBUG(GST_CAT_DEFAULT, "adding %" GST_PTR_FORMAT, comp_holder->de_interleave);
    GST_CAT_DEBUG(GST_CAT_DEFAULT, "adding %" GST_PTR_FORMAT, comp_holder->multi_queue);
    GST_CAT_DEBUG(GST_CAT_DEFAULT, "adding %" GST_PTR_FORMAT, comp_holder->input_selector);
    GST_CAT_DEBUG(GST_CAT_DEFAULT, "adding %" GST_PTR_FORMAT, comp_holder->audio_converter);
    GST_CAT_DEBUG(GST_CAT_DEFAULT, "adding %" GST_PTR_FORMAT, comp_holder->audio_converter_filter);
    gst_bin_add_many (GST_BIN (comp_holder->dualmonobin), comp_holder->de_interleave,
            comp_holder->multi_queue, comp_holder->input_selector,
            comp_holder->audio_converter, comp_holder->audio_converter_filter, NULL);

    /* Add callbacks for:
     * pad-added and no-more-pads signal for the De-Interleave element. */
    g_signal_connect (comp_holder->de_interleave, "pad-added",
            (GCallback) cb_deinter_pad_added, comp_holder);
    g_signal_connect (comp_holder->de_interleave, "no-more-pads",
            (GCallback) cb_deinter_no_more_pads, comp_holder);

    g_object_set(G_OBJECT(comp_holder->multi_queue), "max-size-buffers",
            GST_MAX_BUFFERS_SET_ON_MULTI_QUEUE, NULL );

    caps = gst_caps_new_simple ("audio/x-raw",
            "channels", G_TYPE_INT, GST_DUAL_MONO_CHANNEL_OUTPUT,
            NULL);
    g_assert(caps);
    g_object_set (G_OBJECT (comp_holder->audio_converter_filter), "caps", caps, NULL);

    /* ghost sink and src pads for dualmonobin */
    pad = gst_element_get_static_pad(comp_holder->de_interleave, "sink");
    gst_element_add_pad(comp_holder->dualmonobin, gst_ghost_pad_new("sink", pad));
    gst_object_unref(pad);
    pad = gst_element_get_static_pad(comp_holder->audio_converter_filter, "src");
    gst_element_add_pad(comp_holder->dualmonobin, gst_ghost_pad_new("src", pad));
    gst_object_unref(pad);
    return ret;
}

/* cb_deinter_pad_added:
 * Called when deinterleave adds a new src pad */
static void cb_deinter_pad_added (GstElement *element, GstPad *pad, gpointer user_data)
{
    decoder_bin_t *comp_holder = (decoder_bin_t *)user_data;
    g_assert(comp_holder);
    g_mutex_lock (&(comp_holder->mutex_de_interleave));
    /* Linking deinterleave-->multiqueue-->input-selector elements */
    gst_element_link (element, comp_holder->multi_queue);
    gst_element_link (comp_holder->multi_queue, comp_holder->input_selector);
    gst_element_set_state(comp_holder->multi_queue, GST_STATE_PLAYING);
    gst_element_set_state(comp_holder->input_selector, GST_STATE_PLAYING);
    /* TODO:
     * This should be added as a notify::active-pad signal for input-selector */
    gst_activate_input_selector (comp_holder);
    g_mutex_unlock (&(comp_holder->mutex_de_interleave));
}

/* cb_deinter_no_more_pads:
 * Called when deinterleave has done with adding of the src pads */
static void cb_deinter_no_more_pads (GstElement *element, gpointer user_data)
{
    decoder_bin_t *comp_holder = (decoder_bin_t *)user_data;
    GST_DEBUG_OBJECT(element, "pad-added for element %s\n",
            GST_ELEMENT_NAME(element));
    g_assert(comp_holder);
    g_mutex_lock (&(comp_holder->mutex_de_interleave));
    /* Signalling that all the src pads were created for deinterleave element */
    g_cond_signal (&(comp_holder->cond));
    g_mutex_unlock (&(comp_holder->mutex_de_interleave));
}

/* gst_activate_input_selector:
 * Activating the input-selector's src pad and connect the required elements */
void gst_activate_input_selector (decoder_bin_t *comp_holder)
{
    GstPad *src_pad = NULL;
    if (NULL == comp_holder) {
        GST_CAT_DEBUG(GST_CAT_DEFAULT, "Decoder-Bin is not available\n");
        g_assert(comp_holder);
    }

    src_pad = gst_element_get_static_pad (comp_holder->input_selector, "src");
    if (!gst_pad_is_active (src_pad)) {
        /* making the src pad active if it is not active */
        (void) gst_pad_set_active (src_pad, TRUE);
    }
    if (GST_PAD_IS_LINKED (src_pad)) {
        GST_CAT_DEBUG(GST_CAT_DEFAULT, "Input-selector is already linked\n");
        gst_object_unref(src_pad);
        return;
    }
    /* Linking input-selector-->audioconvert-->capsfilter(audio_conv_filter) */
    gst_element_link_many (comp_holder->input_selector, comp_holder->audio_converter,
            comp_holder->audio_converter_filter, NULL);
    gst_element_set_state(comp_holder->audio_converter, GST_STATE_PLAYING);
    gst_element_set_state(comp_holder->audio_converter_filter, GST_STATE_PLAYING);
    gst_element_set_state(comp_holder->dualmonobin, GST_STATE_PLAYING);
    gst_object_unref(src_pad);
    return;
}

/* aac_set_property:
 * Function to handle the request for channel configuration selection
 * Below is the current supported channel configurations
 * If channel_config_play:
 * 0 ---> Play Stereo.
 * 1 ---> Play Left channel
 * 2 ---> Play Right channel
 * */
static DBusHandlerResult aac_set_property (DBusConnection *conn,
        DBusMessage *msg, void *userdata)
{
    GstPad *sinkpad = NULL;
    gchar *pad_name = NULL;
    gint64 end_time;
    GstElement *element = NULL;
    sd_test_cxt_t *app_ctx = NULL;
    decoder_bin_t *comp_holder = NULL;
    DBusHandlerResult ret = DBUS_HANDLER_RESULT_HANDLED;
    const char* property = NULL;
    const char *property_interface = NULL;
    DBusMessageIter msg_iter, variant_iter;
    int32_t channel_config_play = 0;
    assert(conn);
    assert(msg);
    assert(userdata);
    app_ctx = (sd_test_cxt_t *)userdata;
    comp_holder = &(app_ctx->decoder_components);

    GST_CAT_DEBUG(GST_CAT_DEFAULT, "Entered %s\n", __func__);
    dbus_message_iter_init(msg, &msg_iter);
    dbus_message_iter_get_basic(&msg_iter, &property_interface);
    dbus_message_iter_next(&msg_iter);
    dbus_message_iter_get_basic(&msg_iter, &property);
    GST_CAT_DEBUG(GST_CAT_DEFAULT, "%s: key: %s", __func__, property);
    if (strcmp(property, DUAL_MONO_CHANNEL_MODE) != 0) {
        GST_CAT_DEBUG(GST_CAT_DEFAULT,
                "Unsupported property for Dual Mono interface %s\n", property);
        return DBUS_HANDLER_RESULT_NOT_YET_HANDLED;
    }

    dbus_message_iter_next(&msg_iter);
    dbus_message_iter_recurse(&msg_iter, &variant_iter);
    dbus_message_iter_get_basic(&variant_iter, &channel_config_play);
    GST_CAT_DEBUG(GST_CAT_DEFAULT, "%s: channel_config_play: %d\n", __func__, channel_config_play);
    GST_CAT_DEBUG(GST_CAT_DEFAULT, "DualMono flag= %d\n", app_ctx->is_current_stream_dual_mono);

    switch (channel_config_play) {
        case 0:
            if (TRUE == app_ctx->is_current_stream_dual_mono) {
                element = gst_bin_get_by_name (GST_BIN(app_ctx->pipeline), "Dual-Mono-Bin");
                if (NULL != element) {
                    gst_set_both_channel_playback (app_ctx);
                }
            } else {
                GST_CAT_DEBUG(GST_CAT_DEFAULT, "Stream being played is not a Dual mono stream\n");
                return DBUS_HANDLER_RESULT_NOT_YET_HANDLED;
            }
            break;

        case 1:
        case 2:
            if (TRUE == app_ctx->is_current_stream_dual_mono) {
                if (1 == channel_config_play) {
                    GST_CAT_DEBUG(GST_CAT_DEFAULT, "Request to play only left channel\n");
                } else if (2 == channel_config_play) {
                    GST_CAT_DEBUG(GST_CAT_DEFAULT, "Request to play only right channel\n");
                }

                element = gst_bin_get_by_name (GST_BIN(app_ctx->pipeline), "Dual-Mono-Bin");
                if (NULL == element) {
                    g_mutex_lock (&(app_ctx->decoder_components.mutex));
                    gst_set_single_channel_playback (app_ctx);
                    end_time = g_get_monotonic_time () + GST_DUAL_MONO_WAIT_TIME;
                    if (!g_cond_wait_until (&(app_ctx->decoder_components.cond),
                                &(app_ctx->decoder_components.mutex), end_time)) {
                        /* timeout has occured */
                        GST_CAT_DEBUG(GST_CAT_DEFAULT, "Condition Timed Out\n");
                    }
                    else {
                        GST_CAT_DEBUG(GST_CAT_DEFAULT, "Received the signal\n");
                    }
                    g_mutex_unlock (&(app_ctx->decoder_components.mutex));
                }

                if (NULL != comp_holder->input_selector) {
                    /* The input-selector element has pads name starting with:
                     * sink_0, sink_1 and so on.
                     * Hence the "channel_config_play - 1" below */
                    pad_name = g_strdup_printf ("sink_%u", (channel_config_play - 1));
                    sinkpad = gst_element_get_static_pad (comp_holder->input_selector, pad_name);
                    g_free(pad_name);
                    g_object_set (G_OBJECT (comp_holder->input_selector), "active-pad", sinkpad,
                            NULL);
                }
            } else {
                GST_CAT_DEBUG(GST_CAT_DEFAULT, "Stream being played is not a Dual mono stream\n");
                return DBUS_HANDLER_RESULT_NOT_YET_HANDLED;
            }
            break;

        default:
            {
                GST_CAT_DEBUG(GST_CAT_DEFAULT,
                        "Unsupported input channel configuration : %d\n",
                        channel_config_play);
                return DBUS_HANDLER_RESULT_NOT_YET_HANDLED;
            }
    }
    dbus_connection_send(app_ctx->conn, dbus_message_new_method_return(msg), NULL);
    return ret;
}

/* cb_ignore_eos:
 * This callback is used to send the data packets that is present in the Dual
 * Mono Bin before removing the Dual-Mono-Bin in case both_the channel data
 * has to be played */
static GstPadProbeReturn cb_ignore_eos (GstPad *pad, GstPadProbeInfo *info,
        gpointer user_data)
{
    sd_test_cxt_t *app_ctx = (sd_test_cxt_t *)user_data;
    GstEvent *event = NULL;

    if (app_ctx == NULL)
        return GST_PAD_PROBE_REMOVE;

    if (app_ctx->pipeline == NULL)
        return GST_PAD_PROBE_REMOVE;

    event = gst_pad_probe_info_get_event (info);
    if (GST_EVENT_TYPE (event) != GST_EVENT_EOS) {
        return GST_PAD_PROBE_PASS;
    }
    /* Signalling that the EOS is out and will be dropped. */
    g_cond_signal (&(app_ctx->decoder_components.cond));
    return GST_PAD_PROBE_DROP;
}

/* cb_single_channel_playback:
 * This performs the single channel selection and playback in case of a Dual
 * Mono Stream playback */
static GstPadProbeReturn cb_single_channel_playback (GstPad *pad,
        GstPadProbeInfo *info, gpointer user_data)
{
    sd_test_cxt_t *app_ctx = (sd_test_cxt_t *)user_data;
    decoder_bin_t *comp_holder = NULL;
    GstElement *element = NULL;
    GstElement *decbin = NULL;
    GST_CAT_DEBUG(GST_CAT_DEFAULT, "Entered %s\n", __func__);
    if (NULL == app_ctx)
        return GST_PAD_PROBE_REMOVE;

    comp_holder = &(app_ctx->decoder_components);
    if (NULL == comp_holder)
        return GST_PAD_PROBE_REMOVE;

    decbin = gst_pad_get_parent_element (pad);
    element = gst_bin_get_by_name (GST_BIN(app_ctx->pipeline), "Dual-Mono-Bin");
    if ((NULL == element) && (NULL != decbin)) {
        GstPad *pad1 = NULL;
        gchar *pad_name;

        pad_name = gst_pad_get_name(pad);

        /* get the peer linked pad */
        pad1 = gst_pad_get_peer (pad);
        g_assert(pad1);

        /* Get the peer element after decodebin */
        element = gst_pad_get_parent_element (pad1);
        g_assert(element);
        gst_element_unlink_pads(decbin, pad_name, element, "sink");
        gst_object_unref (pad1);

        /* create dual_mono_bin */
        if (TRUE == create_dual_mono_bin (comp_holder))
        {
            gst_bin_add (GST_BIN (comp_holder->bin), comp_holder->dualmonobin);
            GST_CAT_DEBUG(GST_CAT_DEFAULT, "sink pad available for Dual mono bin\n");
            gst_element_link_pads(decbin, pad_name, comp_holder->dualmonobin, "sink");
            gst_element_link_many (comp_holder->dualmonobin, element, NULL);
            gst_element_set_state(comp_holder->dualmonobin, GST_STATE_PLAYING);
        }
        g_free(pad_name);
        gst_object_unref (element);
        gst_object_unref (decbin);
    }
    return GST_PAD_PROBE_REMOVE;
}

/* cb_play_both_channel_data:
 * This performs the stereo channel playback in case of a Dual
 * Mono Stream playback */
static GstPadProbeReturn cb_play_both_channel_data (GstPad *pad, GstPadProbeInfo *info,
        gpointer user_data)
{
    sd_test_cxt_t *app_ctx = (sd_test_cxt_t *)user_data;
    decoder_bin_t *comp_holder = NULL;
    GstElement *decbin = NULL;
    GST_CAT_DEBUG(GST_CAT_DEFAULT, "Entered %s\n", __func__);

    if (app_ctx == NULL)
        return GST_PAD_PROBE_REMOVE;

    comp_holder = &(app_ctx->decoder_components);

    g_mutex_lock (&(app_ctx->decoder_components.mutex));
    decbin = gst_pad_get_parent_element (pad);
    if ((NULL != comp_holder->dualmonobin) && (NULL != decbin)) {
        GstPad *srcpad, *sinkpad;
        gint64 end_time;
        GstElement *downstream_element = NULL;
        GstPad *pad1 = NULL;
        GstPad *pad2 = NULL;
        gchar *pad_name;

        pad_name = gst_pad_get_name(pad);
        /* install probe for EOS */
        srcpad = gst_element_get_static_pad (comp_holder->dualmonobin, "src");
        gst_pad_add_probe (srcpad, GST_PAD_PROBE_TYPE_EVENT_DOWNSTREAM,
                cb_ignore_eos, app_ctx, NULL);
        gst_object_unref (srcpad);
        /* push EOS into the dual mono bin */
        sinkpad = gst_element_get_static_pad (comp_holder->dualmonobin, "sink");
        gst_pad_send_event (sinkpad, gst_event_new_eos ());
        end_time = g_get_monotonic_time () + GST_DUAL_MONO_WAIT_TIME;
        if (!g_cond_wait_until (&(app_ctx->decoder_components.cond),
                    &(app_ctx->decoder_components.mutex), end_time)) {
            /* timeout has passed */
            GST_CAT_DEBUG(GST_CAT_DEFAULT, "Condition Timed Out\n");
        }
        else {
            GST_CAT_DEBUG(GST_CAT_DEFAULT, "Received the signal\n");
        }
        gst_object_unref (sinkpad);
        pad1 = gst_element_get_static_pad (comp_holder->dualmonobin, "src");
        /* get the peer linked pad */
        pad2 = gst_pad_get_peer (pad1);
        /* Get the peer element after decodebin */
        downstream_element = gst_pad_get_parent_element (pad2);
        gst_element_unlink_pads(decbin, pad_name, comp_holder->dualmonobin, "sink");
        gst_element_unlink_many (comp_holder->dualmonobin, downstream_element, NULL);
        gst_element_send_event (comp_holder->dualmonobin, gst_event_new_flush_start());
        gst_element_send_event (comp_holder->dualmonobin, gst_event_new_flush_stop(-1));
        gst_element_set_state (comp_holder->dualmonobin, GST_STATE_NULL);
        gst_bin_remove (GST_BIN (comp_holder->bin), comp_holder->dualmonobin);

        /* Link decoderbin and the next element (identity_sink/pp-bin)*/
        gst_element_link_pads(decbin, pad_name, downstream_element, "sink");
        gst_element_sync_state_with_parent (decbin);
        gst_element_sync_state_with_parent (downstream_element);
        gst_object_unref (downstream_element);
        gst_object_unref (pad1);
        gst_object_unref (pad2);
        g_free(pad_name);
    }
    if (decbin) {
        gst_object_unref (decbin);
    }
    g_mutex_unlock (&(app_ctx->decoder_components.mutex));
    return GST_PAD_PROBE_REMOVE;
}

/* gst_set_single_channel_playback:
 * Function that installs a probe callback to perform single channel selection
 * and playback in case of a Dual Mono stream */
static void gst_set_single_channel_playback (sd_test_cxt_t *app_ctx)
{
    gulong probe;
    GstElement *element = NULL;
    GST_CAT_DEBUG(GST_CAT_DEFAULT, "Entered %s\n", __func__);
    element = gst_bin_get_by_name (GST_BIN((app_ctx->pipeline)), "decoderbin");
    if (NULL != element) {
        /* We need to handle the below in case the pipeline formation
         * changes from decodebin to element based approach.
         * We have to look for the appropriate pad name */
        GST_DEBUG_OBJECT(app_ctx->pipeline, "decbin_pad_name %s\n",
                app_ctx->decbin_pad_name);
        GstPad *pad = gst_element_get_static_pad (GST_ELEMENT_CAST (element),
                app_ctx->decbin_pad_name);
        probe = gst_pad_add_probe (pad, (GST_PAD_PROBE_TYPE_BLOCK_DOWNSTREAM |
                    GST_PAD_PROBE_TYPE_BLOCK | GST_PAD_PROBE_TYPE_IDLE),
                (GstPadProbeCallback) cb_single_channel_playback, app_ctx,
                NULL);
        (void) probe;
    }
    return;
}

/* gst_set_both_channel_playback:
 * Function that installs a probe callback to perform stereo channel playback
 * in case of a Dual Mono stream */
static void gst_set_both_channel_playback (sd_test_cxt_t *app_ctx)
{
    gulong probe;
    GstElement *element = NULL;
    GST_CAT_DEBUG(GST_CAT_DEFAULT, "Entered %s\n", __func__);
    element = gst_bin_get_by_name (GST_BIN(app_ctx->pipeline), "decoderbin");
    if (NULL != element) {
        GstPad *pad = gst_element_get_static_pad (GST_ELEMENT_CAST (element),
                app_ctx->decbin_pad_name);
        probe = gst_pad_add_probe (pad, (GST_PAD_PROBE_TYPE_BLOCK_DOWNSTREAM |
                    GST_PAD_PROBE_TYPE_BLOCK | GST_PAD_PROBE_TYPE_IDLE),
                (GstPadProbeCallback) cb_play_both_channel_data, app_ctx, NULL);
        (void) probe;
    }
    return;
}

/* aac_get_property:
 * Gets the DualMono property:
 * TRUE - if the current playback is Dual Mono, else FALSE - not a Dual Mono */
DBusHandlerResult aac_get_property (DBusConnection *conn, DBusMessage *msg, void *userdata)
{
    /* Send the status hold by is_current_stream_dual_mono
     * flag for dual mono availability. */
    DBusMessage *reply = NULL;
    DBusMessageIter msg_iter, variant_iter;
    sd_test_cxt_t *app_ctx = (sd_test_cxt_t *)userdata;
    const char* property = NULL;

    /* Used to represent the current channel selection mode*/
    int32_t channel_config = 0;
    GstElement *dualmonobin = NULL;
    GstElement *inputselector = NULL;

    assert(conn);
    assert(msg);
    assert(app_ctx);

    GST_CAT_DEBUG(GST_CAT_DEFAULT, "Entered %s\n", __func__);
    dbus_message_iter_init(msg, &msg_iter);

    /* Jumping to skip the property_interface */
    dbus_message_iter_next(&msg_iter);
    dbus_message_iter_get_basic(&msg_iter, &property);
    if (strcmp(property, DUAL_MONO_CHANNEL_MODE) != 0) {
        GST_CAT_DEBUG(GST_CAT_DEFAULT,
                "Unsupported property for Dual Mono interface %s\n", property);
        return DBUS_HANDLER_RESULT_NOT_YET_HANDLED;
    }

    if (FALSE == app_ctx->is_current_stream_dual_mono) {
        return DBUS_HANDLER_RESULT_NOT_YET_HANDLED;
    }

    dualmonobin = gst_bin_get_by_name (GST_BIN((app_ctx->pipeline)), "Dual-Mono-Bin");
    if (NULL != dualmonobin) {
        inputselector = gst_bin_get_by_name (GST_BIN((app_ctx->pipeline)), "input_selector");
        if (NULL != inputselector) {
            /* get the current active pad to get the dual mono channel mode*/
            int num_pads = 0;
            /* get the total number of available inputs to the input
             * selector element */
            g_object_get (G_OBJECT (inputselector), "n-pads", &num_pads, NULL);
            if (0 != num_pads) {
                /* Get each sinkpad and check if it is active.
                 * If active pad is found then break the loop and return
                 * the current active channel mode for dual mono*/
                int i;
                gboolean active = FALSE;
                gchar *pad_name = NULL;
                GstPad *sinkpad = NULL;
                for (i = 0; i < num_pads; ++i)
                {
                    pad_name = g_strdup_printf ("sink_%u", i);
                    sinkpad = gst_element_get_static_pad (inputselector, pad_name);
                    g_free(pad_name);
                    g_object_get (G_OBJECT (sinkpad), "active", &active,
                            NULL);
                    if (TRUE == active) {
                        /* The pad names starts from sink_0, sink_1 and
                         * so on in case of input_selector.
                         * 0 --> Stereo
                         * 1 --> Left Channel
                         * 2 --> Right Channel.
                         * Since the pad name of input selector starts with
                         * sink_0 (the ending "0"), we have to add "1" to
                         * get the current active channel number. */
                        channel_config = i + 1;
                        break;
                    }
                }
            }
        }
    }
    stream_config_dbus_send_basic_variant_reply(app_ctx->conn, msg,
            DBUS_TYPE_INT32, &channel_config);
    GST_CAT_DEBUG(GST_CAT_DEFAULT, "channel_config detected is %d\n", channel_config);
    return DBUS_HANDLER_RESULT_HANDLED;
}
