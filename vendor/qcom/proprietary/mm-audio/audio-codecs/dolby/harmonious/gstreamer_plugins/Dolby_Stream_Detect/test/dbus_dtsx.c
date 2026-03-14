/*============================================================================
 * Copyright (c) 2019-2020 Qualcomm Technologies, Inc.
 * All Rights Reserved.
 * Confidential and Proprietary - Qualcomm Technologies, Inc.
 ============================================================================*/
#include "loop_back_app.h"

GST_DEBUG_CATEGORY_EXTERN ( loopback_debug);
#define GST_CAT_DEFAULT loopback_debug

#define BIT_SET(n) (1<<n)


/** DTSX DBUS interface property list */
enum propertyList_dtshddec {
    DTSHDDEC_PROP_BITRATE,
    DTSHDDEC_PROP_ES_MATRIX_FLAG,
    DTSHDDEC_PROP_XCH_FLAG,
    DTSHDDEC_PROP_X96_FLAG,
    DTSHDDEC_PROP_DIALOGUE_NORMALIZATION,
    DTSHDDEC_PROP_EXTENSION_MASK,
    DTSHDDEC_PROP_PROG_CH_MASK,
    DTSHDDEC_PROP_XLL_SAMPLE_RATE,
    DTSHDDEC_PROP_REMAPPING_SCALE,
    DTSHDDEC_PROP_SOFTLIMITER_SCALE_FACTOR,
    DTSHDDEC_PROP_EMBEDDED_DOWNMIX_SELECT,
    DTSHDDEC_PROP_SAMPLING_RATE,
    DTSHDDEC_PROP_STREAM_TYPE,
    DTSHDDEC_PROP_DECODE_INFO,
    DTSHDDEC_PROP_CORE_BITRATE,
    DTSHDDEC_PROP_BED_CHANNEL_NUM,
    DTSHDDEC_PROP_OBJECT_NUM,
    DTSHDDEC_PROP_DIALOGUE_CONTROL_AVAILABILITY,
    DTSHDDEC_PROP_ANALOG_COMPENSATION_GAIN,
    DTSHDDEC_PROP_DRCPERCENT,    /* Dynamix Range Control */
    DTSHDDEC_PROP_DECODE_SAMPLING_RATE,
    DTSHDDEC_PROP_OUTPUT_CH_CFG,    /* Output Channel Cfg */
    DTSHDDEC_PROP_GETT1CCMODE,      /* DTSX-Profile1 CFG */
    DTSHDDEC_PROP_GETT1CCSTATE,
    DTSHDDEC_PROP_GETINPUTLAYOUT,
    DTSHDDEC_PROP_SETT1CCMODE,
    DTSHDDEC_PROP_EXTPP_CHANNEL_ENABLE,
    DTSHDDEC_PROP_EXTPP_BASSLEVEL,
    DTSHDDEC_PROP_EXTPP_DYNAMICS,
    DTSHDDEC_PROP_EXTPP_SPEAKERSIZE,
    DTSHDDEC_PROP_SMALL_SPEAKER_MASK,
    DTSHDDEC_PROP_BITWIDTH,
    DTSHDDEC_PROP_COUNT,
};

/* struct for DBus prop handler */
typedef struct dtshddec_dbus_property_handler {
    const char *property_name;
    const char *type;
} dtshddec_dbus_property_handler;

/** DTSX-PRO DBUS interface properties list **/
enum propertyList_dtsxprodec {
    DTSXPRODEC_PROP_BLIND_PARMA,
    DTSXPRODEC_PROP_DIRECT_MODE,
    DTSXPRODEC_PROP_GETDIALNORMDB,
    DTSXPRODEC_PROP_NODIALNORM,
    DTSXPRODEC_PROP_SPKROUT,
    DTSXPRODEC_PROP_PARMAFRONTSPLIT2BOTTOM,
    DTSXPRODEC_PROP_GETDRCDB,
    DTSXPRODEC_PROP_ANALOGCOMP,
    DTSXPRODEC_PROP_GETANALOGCOMPGAIN,
    DTSXPRODEC_PROP_DRCPERCENT,
    DTSXPRODEC_PROP_SETT1CCMODE,
    DTSXPRODEC_PROP_GETT1CCMODE,
    DTSXPRODEC_PROP_GETT1CCSTATE,
    DTSXPRODEC_PROP_GETPARMASTATUS,
    DTSXPRODEC_PROP_COUNT,
};

/* struct for DBus prop handler */
typedef struct dtsxprodec_dbus_property_handler {
    const char *property_name;
    const char *type;
} dtsxprodec_dbus_property_handler;

/* DTSXPRODEC Property list and types */
static dtsxprodec_dbus_property_handler dtsxprodec_property_handlers[DTSXPRODEC_PROP_COUNT] = {
[DTSXPRODEC_PROP_BLIND_PARMA]  = { .property_name = "blindparma", .type = "b" },
[DTSXPRODEC_PROP_DIRECT_MODE] = { .property_name = "directmode", .type = "b" },
[DTSXPRODEC_PROP_NODIALNORM] = { .property_name = "Nodialnorm", .type = "b" },
[DTSXPRODEC_PROP_GETDIALNORMDB] = { .property_name = "Getdialnormdb", .type = "i" },
[DTSXPRODEC_PROP_SPKROUT] = { .property_name = "Spkrout", .type = "i" },
[DTSXPRODEC_PROP_PARMAFRONTSPLIT2BOTTOM] = { .property_name = "Parmafrontsplit2bottom", .type = "b" },
[DTSXPRODEC_PROP_GETDRCDB] = { .property_name = "Getdrcdb", .type = "i" },
[DTSXPRODEC_PROP_ANALOGCOMP] = { .property_name = "Analogcomp", .type = "b" },
[DTSXPRODEC_PROP_SETT1CCMODE] = { .property_name = "Sett1ccmode", .type = "i" },
[DTSXPRODEC_PROP_GETT1CCSTATE] = { .property_name = "Gett1ccstate", .type = "i" },
[DTSXPRODEC_PROP_GETT1CCMODE] = { .property_name = "Gett1ccmode", .type = "i" },
[DTSXPRODEC_PROP_GETPARMASTATUS] = { .property_name = "Getparmastatus", .type = "b" },
[DTSXPRODEC_PROP_GETANALOGCOMPGAIN] = { .property_name = "Getanalogcompgain", .type = "i" },
[DTSXPRODEC_PROP_DRCPERCENT] = { .property_name = "Drcpercent", .type = "i" },
};

/* DTSXDEC Property list and types */
static dtshddec_dbus_property_handler dtshddec_property_handlers[DTSHDDEC_PROP_COUNT] = {
[DTSHDDEC_PROP_BITRATE] = { .property_name = "BitRate", .type = "i" },
[DTSHDDEC_PROP_ES_MATRIX_FLAG] = { .property_name = "EsMatrixFlag", .type = "i" },
[DTSHDDEC_PROP_XCH_FLAG] = { .property_name = "XchFlag", .type = "i" },
[DTSHDDEC_PROP_X96_FLAG] = { .property_name = "X96Flag", .type = "i" },
[DTSHDDEC_PROP_DIALOGUE_NORMALIZATION] = { .property_name = "DialogueNormalization", .type = "i" },
[DTSHDDEC_PROP_EXTENSION_MASK] = { .property_name = "ExtensionMask", .type = "i" },
[DTSHDDEC_PROP_PROG_CH_MASK] = { .property_name = "ProgChMask", .type = "u" },
[DTSHDDEC_PROP_XLL_SAMPLE_RATE] = { .property_name = "XllSampleRate", .type = "i" },
[DTSHDDEC_PROP_REMAPPING_SCALE] = { .property_name = "RemappingScale", .type = "i" },
[DTSHDDEC_PROP_SOFTLIMITER_SCALE_FACTOR] = { .property_name = "SoftLimiterScaleFactor", .type = "i" },
[DTSHDDEC_PROP_EMBEDDED_DOWNMIX_SELECT] = { .property_name = "EmbeddedDownMixSelect", .type = "i" },
[DTSHDDEC_PROP_SAMPLING_RATE] = { .property_name = "SampleRate", .type = "u" },
[DTSHDDEC_PROP_STREAM_TYPE] = { .property_name = "StreamType", .type = "i" },
[DTSHDDEC_PROP_DECODE_INFO] = { .property_name = "DecodeInfo", .type = "i" },
[DTSHDDEC_PROP_CORE_BITRATE] = { .property_name = "CoreBitRate", .type = "i" },
[DTSHDDEC_PROP_BED_CHANNEL_NUM] = { .property_name = "BedChannelNum", .type = "i" },
[DTSHDDEC_PROP_OBJECT_NUM] = { .property_name = "ObjectNum", .type = "i" },
[DTSHDDEC_PROP_DIALOGUE_CONTROL_AVAILABILITY] = { .property_name = "DialogueControlAvailability", .type = "i" },
[DTSHDDEC_PROP_ANALOG_COMPENSATION_GAIN] = { .property_name = "AnalogCompensationGain", .type = "i" },
[DTSHDDEC_PROP_DRCPERCENT] = { .property_name = "DrcPercent", .type = "i" },
[DTSHDDEC_PROP_DECODE_SAMPLING_RATE] = { .property_name = "DecSamplFreq", .type = "u" },
[DTSHDDEC_PROP_OUTPUT_CH_CFG] = { .property_name = "DecChConfig", .type = "i" },
[DTSHDDEC_PROP_GETT1CCMODE] = { .property_name = "GetT1CCMode", .type = "i" },
[DTSHDDEC_PROP_GETINPUTLAYOUT] = { .property_name = "GetInputLayout", .type = "i" },
[DTSHDDEC_PROP_GETT1CCSTATE] = { .property_name = "GetT1CCState", .type = "i" },
[DTSHDDEC_PROP_SETT1CCMODE] = { .property_name = "SetT1CCMode", .type = "i" },
[DTSHDDEC_PROP_EXTPP_CHANNEL_ENABLE] = { .property_name = "extpp_channel_enable", .type = "i" },
[DTSHDDEC_PROP_EXTPP_BASSLEVEL] = { .property_name = "extpp_basslevel", .type = "d" },
[DTSHDDEC_PROP_EXTPP_DYNAMICS] = { .property_name = "extpp_dynamics", .type = "d" },
[DTSHDDEC_PROP_EXTPP_SPEAKERSIZE] = { .property_name = "extpp_speakersize", .type = "i" },
[DTSHDDEC_PROP_SMALL_SPEAKER_MASK] = { .property_name = "small_speaker_mask", .type = "i" },
[DTSHDDEC_PROP_BITWIDTH] = { .property_name = "BitWidth", .type = "i" },
};

DBusHandlerResult dtsx_set_property (DBusConnection *conn, DBusMessage *msg, void *userdata)
{
    DBusHandlerResult r = DBUS_HANDLER_RESULT_HANDLED;
    const char *dtshddec_property_string = NULL;
    DBusMessageIter msg_iter;
    int16_t prop_range = 0;
    dbus_bool_t ret;
    sd_test_cxt_t *app_ctx = (sd_test_cxt_t *) userdata;
    decoder_bin_t *comp_holder = (decoder_bin_t *) &app_ctx->decoder_components;
    struct dtsx_dbus_handle * u = (struct dtsx_dbus_handle *) &app_ctx->dtsx_props;
    DBusMessage *reply = NULL;
    const char* property;
    const char *property_interface;
    unsigned char byte_val;
    DBusMessageIter variant_iter;

    assert(u);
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
    for (prop_range = 0; prop_range < DTSHDDEC_PROP_COUNT; prop_range++) {
        if (strcmp(dtshddec_property_handlers[prop_range].property_name, property) == 0) {
            break;
        }
    }

    dbus_message_iter_next(&msg_iter);
    dbus_message_iter_recurse(&msg_iter, &variant_iter);

    switch (prop_range) {
        case DTSHDDEC_PROP_DRCPERCENT: {
            dbus_message_iter_get_basic(&variant_iter, &u->dynamic_params.i_drcpercent);
            GST_CAT_DEBUG(GST_CAT_DEFAULT, "drc-percent val = %d\n", u->dynamic_params.i_drcpercent);
            if (comp_holder->is_dtsdec_plugin_available) {
                GST_CAT_DEBUG(GST_CAT_DEFAULT, "drc-percent %d", u->dynamic_params.i_drcpercent);
                g_object_set(G_OBJECT(comp_holder->dtsxdec), "drcpercent", u->dynamic_params.i_drcpercent, NULL );
                property_changed(conn, property, DBUS_TYPE_INT32, &u->dynamic_params.i_drcpercent, property_interface, 1);
            } else {
                r = DBUS_HANDLER_RESULT_NOT_YET_HANDLED;
            }
        }
        break;
        case DTSHDDEC_PROP_OUTPUT_CH_CFG: {
            dbus_message_iter_get_basic(&variant_iter, &u->dynamic_params.i_outchcfg);
            GST_CAT_DEBUG(GST_CAT_DEFAULT, "output-ch-cfg val = %d\n", u->dynamic_params.i_outchcfg);
            if (comp_holder->is_dtsdec_plugin_available) {
                GST_CAT_DEBUG(GST_CAT_DEFAULT, "output-ch-cfg %d", u->dynamic_params.i_outchcfg);
                g_object_set(G_OBJECT(comp_holder->dtsxdec), "spkrout", u->dynamic_params.i_outchcfg, NULL );
                property_changed(conn, property, DBUS_TYPE_INT32, &u->dynamic_params.i_outchcfg, property_interface, 1);
            } else {
                r = DBUS_HANDLER_RESULT_NOT_YET_HANDLED;
            }
        }
        break;
        case DTSHDDEC_PROP_SETT1CCMODE: {
           dbus_message_iter_get_basic(&variant_iter, &u->dynamic_params.i_sett1ccmode);
           GST_CAT_DEBUG(GST_CAT_DEFAULT, "sett1ccmode val = %u\n", u->dynamic_params.i_sett1ccmode);
           if (comp_holder->is_dtsdec_plugin_available) {
                GST_CAT_DEBUG(GST_CAT_DEFAULT, "sett1ccmode %d", u->dynamic_params.i_sett1ccmode);
                g_object_set(G_OBJECT(comp_holder->dtsxdec), "sett1ccmode", u->dynamic_params.i_sett1ccmode, NULL );
           } else {
              r = DBUS_HANDLER_RESULT_NOT_YET_HANDLED;
           }
           break;
        }
        case DTSHDDEC_PROP_EXTPP_CHANNEL_ENABLE: {
            dbus_message_iter_get_basic(&variant_iter, &u->dynamic_params.i_extpp_channel_enable);
            GST_CAT_DEBUG(GST_CAT_DEFAULT, "extpp-channel-enable val = %u\n", u->dynamic_params.i_extpp_channel_enable);
            if (comp_holder->is_dtsdec_plugin_available) {
                GST_CAT_DEBUG(GST_CAT_DEFAULT, "extpp-channel-enable %d", u->dynamic_params.i_extpp_channel_enable);
                g_object_set(G_OBJECT(comp_holder->dtsxdec), "extpp-channel-enable", u->dynamic_params.i_extpp_channel_enable, NULL );
            } else {
              r = DBUS_HANDLER_RESULT_NOT_YET_HANDLED;
            }
            break;
        }
        case DTSHDDEC_PROP_EXTPP_BASSLEVEL: {
            dbus_message_iter_get_basic(&variant_iter, &u->dynamic_params.f_extpp_basslevel);
            GST_CAT_DEBUG(GST_CAT_DEFAULT, "extpp-basslevel val = %lf\n", u->dynamic_params.f_extpp_basslevel);
            if (comp_holder->is_dtsdec_plugin_available) {
                GST_CAT_DEBUG(GST_CAT_DEFAULT, "extpp-basslevel %lf", u->dynamic_params.f_extpp_basslevel);
                g_object_set(G_OBJECT(comp_holder->dtsxdec), "extpp-basslevel", u->dynamic_params.f_extpp_basslevel, NULL );
            } else {
              r = DBUS_HANDLER_RESULT_NOT_YET_HANDLED;
            }
            break;
        }
        case DTSHDDEC_PROP_EXTPP_DYNAMICS: {
            dbus_message_iter_get_basic(&variant_iter, &u->dynamic_params.f_extpp_dynamics);
            GST_CAT_DEBUG(GST_CAT_DEFAULT, "extpp-dynamic val = %lf\n", u->dynamic_params.f_extpp_dynamics);
            if (comp_holder->is_dtsdec_plugin_available) {
                GST_CAT_DEBUG(GST_CAT_DEFAULT, "extpp-dynamics %lf", u->dynamic_params.f_extpp_dynamics);
                g_object_set(G_OBJECT(comp_holder->dtsxdec), "extpp-dynamics", u->dynamic_params.f_extpp_dynamics, NULL );
            } else {
              r = DBUS_HANDLER_RESULT_NOT_YET_HANDLED;
            }
            break;
        }
        case DTSHDDEC_PROP_EXTPP_SPEAKERSIZE: {
            dbus_message_iter_get_basic(&variant_iter, &u->dynamic_params.i_extpp_speakersize);
            GST_CAT_DEBUG(GST_CAT_DEFAULT, "extpp-speakersize val = %u\n", u->dynamic_params.i_extpp_speakersize);
            if (comp_holder->is_dtsdec_plugin_available) {
                GST_CAT_DEBUG(GST_CAT_DEFAULT, "extpp-speakersize %d", u->dynamic_params.i_extpp_speakersize);
                g_object_set(G_OBJECT(comp_holder->dtsxdec), "extpp-speakersize", u->dynamic_params.i_extpp_speakersize, NULL );
            } else {
              r = DBUS_HANDLER_RESULT_NOT_YET_HANDLED;
            }
            break;
        }
        case DTSHDDEC_PROP_SMALL_SPEAKER_MASK: {
            dbus_message_iter_get_basic(&variant_iter, &u->dynamic_params.i_small_speaker_mask);
            GST_CAT_DEBUG(GST_CAT_DEFAULT, "small-speaker-mask val = %u\n", u->dynamic_params.i_small_speaker_mask);
            if (comp_holder->is_dtsdec_plugin_available) {
                GST_CAT_DEBUG(GST_CAT_DEFAULT, "small-speaker-mask  %d", u->dynamic_params.i_small_speaker_mask);
                g_object_set(G_OBJECT(comp_holder->dtsxdec), "small-speaker-mask", u->dynamic_params.i_small_speaker_mask, NULL );
            } else {
                 r = DBUS_HANDLER_RESULT_NOT_YET_HANDLED;
            }
            break;
        }
        case DTSHDDEC_PROP_BITWIDTH: {
            dbus_message_iter_get_basic(&variant_iter, &u->dynamic_params.i_bitwidth);
            GST_CAT_DEBUG(GST_CAT_DEFAULT, "bitwidth = %d\n", u->dynamic_params.i_bitwidth);
            if (comp_holder->is_dtsdec_plugin_available) {
                GST_CAT_DEBUG(GST_CAT_DEFAULT, "bitwidth  %d", u->dynamic_params.i_bitwidth);
                g_object_set(G_OBJECT(comp_holder->dtsxdec), "bitwidth",
                    u->dynamic_params.i_bitwidth, NULL);
            } else {
                 r = DBUS_HANDLER_RESULT_NOT_YET_HANDLED;
            }
            break;
        }
        default: {
            return DBUS_HANDLER_RESULT_NOT_YET_HANDLED;
        }
    }

  
    dbus_connection_send(conn, dbus_message_new_method_return(msg), NULL);

    return r;
}

DBusHandlerResult dtsx_get_property (DBusConnection *conn, DBusMessage *msg, void *userdata)
{

    const char *dtshddec_property_string = NULL;
    DBusMessageIter msg_iter;
    dbus_bool_t dtshddec_property_value_bool;
    dbus_uint64_t dtshddec_property_value_uint64;
    double dtshddec_property_value_double;
    unsigned char dtshddec_property_value_byte;
    int32_t dtshddec_property_value_int32;
    uint32_t dtshddec_property_value_uint32;
    int16_t prop_range = 0;
    const char* property;
    sd_test_cxt_t *app_ctx = (sd_test_cxt_t *) userdata;
    decoder_bin_t *comp_holder = (decoder_bin_t *) &app_ctx->decoder_components;
    struct dtsx_dbus_handle * u = (struct dtsx_dbus_handle *) &app_ctx->dtsx_props;
    gint val;
    guint uval;

    assert(conn);
    assert(msg);
    assert(u);
    assert(dbus_message_iter_init(msg, &msg_iter));
    assert(dbus_message_iter_next(&msg_iter));

    dbus_message_iter_get_basic(&msg_iter, &dtshddec_property_string);

    for (prop_range = 0; prop_range < DTSHDDEC_PROP_COUNT; prop_range++) {
        if (strcmp(dtshddec_property_handlers[prop_range].property_name, dtshddec_property_string) == 0) {
            break;
        }
    }

    GST_CAT_DEBUG(GST_CAT_DEFAULT, "property = %s\n", dtshddec_property_string);

    switch (prop_range) {
        case DTSHDDEC_PROP_ES_MATRIX_FLAG:
            g_object_get(G_OBJECT(comp_holder->dtsxdec), "es-matrix-flag", &val, NULL);
            u->dynamic_params.i_esmatrixflag = val;
            dtshddec_property_value_int32 = val;
            dlb_dbus_send_basic_variant_reply(conn, msg, DBUS_TYPE_INT32, &dtshddec_property_value_int32);
        break;
        case DTSHDDEC_PROP_XCH_FLAG:
            g_object_get(G_OBJECT(comp_holder->dtsxdec), "xch-flag", &val, NULL);
            u->dynamic_params.i_xchflag = val;
            dtshddec_property_value_int32 = val;
            dlb_dbus_send_basic_variant_reply(conn, msg, DBUS_TYPE_INT32, &dtshddec_property_value_int32);
        break;
        case DTSHDDEC_PROP_X96_FLAG:
            g_object_get(G_OBJECT(comp_holder->dtsxdec), "x96-flag", &val, NULL);
            u->dynamic_params.i_x96flag = val;
            dtshddec_property_value_int32 = val;
            dlb_dbus_send_basic_variant_reply(conn, msg, DBUS_TYPE_INT32, &dtshddec_property_value_int32);
        break;
        case DTSHDDEC_PROP_DIALOGUE_NORMALIZATION:
            g_object_get(G_OBJECT(comp_holder->dtsxdec), "dialogue-normalization", &val, NULL);
            u->dynamic_params.i_dialoguenormalization = val;
            dtshddec_property_value_int32 = val;
            dlb_dbus_send_basic_variant_reply(conn, msg, DBUS_TYPE_INT32, &dtshddec_property_value_int32);
        break;
        case DTSHDDEC_PROP_EXTENSION_MASK:
        case DTSHDDEC_PROP_STREAM_TYPE:
            g_object_get(G_OBJECT(comp_holder->dtsxdec), "stream-type", &val, NULL);
            u->dynamic_params.i_extensionmask = val;
            u->dynamic_params.i_streamtype = val;
            dtshddec_property_value_int32 = val;
            dlb_dbus_send_basic_variant_reply(conn, msg, DBUS_TYPE_INT32, &dtshddec_property_value_int32);
        break;
        case DTSHDDEC_PROP_PROG_CH_MASK:
            g_object_get(G_OBJECT(comp_holder->dtsxdec), "prog-ch-mask", &uval, NULL);
            u->dynamic_params.u_progchmask = uval;
            dtshddec_property_value_uint32 = uval;
            dlb_dbus_send_basic_variant_reply(conn, msg, DBUS_TYPE_UINT32, &dtshddec_property_value_uint32);
        break;
        case DTSHDDEC_PROP_XLL_SAMPLE_RATE:
            g_object_get(G_OBJECT(comp_holder->dtsxdec), "xll-sample-rate", &val, NULL);
            u->dynamic_params.i_xllsamplerate = val;
            dtshddec_property_value_int32 = val;
            dlb_dbus_send_basic_variant_reply(conn, msg, DBUS_TYPE_INT32, &dtshddec_property_value_int32);
        break;
        case DTSHDDEC_PROP_REMAPPING_SCALE:
            g_object_get(G_OBJECT(comp_holder->dtsxdec), "remapping-scale", &val, NULL);
            u->dynamic_params.i_remappingscale = val;
            dtshddec_property_value_int32 = val;
            dlb_dbus_send_basic_variant_reply(conn, msg, DBUS_TYPE_INT32, &dtshddec_property_value_int32);
        break;
        case DTSHDDEC_PROP_SOFTLIMITER_SCALE_FACTOR:
            g_object_get(G_OBJECT(comp_holder->dtsxdec), "softlimiter-scale-factor", &val, NULL);
            u->dynamic_params.i_softlimiterscalefactor = val;
            dtshddec_property_value_int32 = val;
            dlb_dbus_send_basic_variant_reply(conn, msg, DBUS_TYPE_INT32, &dtshddec_property_value_int32);
        break;
        case DTSHDDEC_PROP_EMBEDDED_DOWNMIX_SELECT:
            g_object_get(G_OBJECT(comp_holder->dtsxdec), "embedded-downmix-select", &val, NULL);
            u->dynamic_params.i_embeddeddownmixselect = val;
            dtshddec_property_value_int32 = val;
            dlb_dbus_send_basic_variant_reply(conn, msg, DBUS_TYPE_INT32, &dtshddec_property_value_int32);
        break;
        case DTSHDDEC_PROP_DECODE_SAMPLING_RATE:
        case DTSHDDEC_PROP_SAMPLING_RATE:
            g_object_get(G_OBJECT(comp_holder->dtsxdec), "sampling-rate", &uval, NULL);
            GST_CAT_DEBUG(GST_CAT_DEFAULT, "sampling-rate = %u\n", uval);
            u->dynamic_params.u_samplingrate = uval;
            dtshddec_property_value_uint32 = uval;
            dlb_dbus_send_basic_variant_reply(conn, msg, DBUS_TYPE_UINT32, &dtshddec_property_value_uint32);
        break;
        case DTSHDDEC_PROP_DECODE_INFO:
            g_object_get(G_OBJECT(comp_holder->dtsxdec), "decode-info", &val, NULL);
            u->dynamic_params.i_decodeinfo = val;
            dtshddec_property_value_int32 = val;
            dlb_dbus_send_basic_variant_reply(conn, msg, DBUS_TYPE_INT32, &dtshddec_property_value_int32);
        break;
        case DTSHDDEC_PROP_BITRATE:
        case DTSHDDEC_PROP_CORE_BITRATE:
            g_object_get(G_OBJECT(comp_holder->dtsxdec), "core-bit-rate", &val, NULL);
            u->dynamic_params.i_corebitrate = val;
            dtshddec_property_value_int32 = val;
            dlb_dbus_send_basic_variant_reply(conn, msg, DBUS_TYPE_INT32, &dtshddec_property_value_int32);
        break;
        case DTSHDDEC_PROP_BED_CHANNEL_NUM:
            g_object_get(G_OBJECT(comp_holder->dtsxdec), "bed-channel-num", &val, NULL);
            u->dynamic_params.i_bedchannelnum = val;
            dtshddec_property_value_int32 = val;
            dlb_dbus_send_basic_variant_reply(conn, msg, DBUS_TYPE_INT32, &dtshddec_property_value_int32);
        break;
        case DTSHDDEC_PROP_OBJECT_NUM:
            g_object_get(G_OBJECT(comp_holder->dtsxdec), "object-num", &val, NULL);
            u->dynamic_params.i_objectnum = val;
            dtshddec_property_value_int32 = val;
            dlb_dbus_send_basic_variant_reply(conn, msg, DBUS_TYPE_INT32, &dtshddec_property_value_int32);
        break;
        case DTSHDDEC_PROP_DIALOGUE_CONTROL_AVAILABILITY:
            g_object_get(G_OBJECT(comp_holder->dtsxdec), "dialogue-control-availability", &val, NULL);
            u->dynamic_params.i_dialoguecontrolavailability = val;
            dtshddec_property_value_int32 = val;
            dlb_dbus_send_basic_variant_reply(conn, msg, DBUS_TYPE_INT32, &dtshddec_property_value_int32);
        break;
        case DTSHDDEC_PROP_ANALOG_COMPENSATION_GAIN:
            g_object_get(G_OBJECT(comp_holder->dtsxdec), "getanalogcompgain", &val, NULL);
            u->dynamic_params.i_analogcompensationgain = val;
            dtshddec_property_value_int32 = val;
            dlb_dbus_send_basic_variant_reply(conn, msg, DBUS_TYPE_INT32, &dtshddec_property_value_int32);
        break;
        case DTSHDDEC_PROP_OUTPUT_CH_CFG:
            g_object_get(G_OBJECT(comp_holder->dtsxdec), "spkrout", &val, NULL);
            u->dynamic_params.i_outchcfg = val;
            dtshddec_property_value_int32 = val;
            dlb_dbus_send_basic_variant_reply(conn, msg, DBUS_TYPE_INT32, &dtshddec_property_value_int32);
        break;
        case DTSHDDEC_PROP_GETT1CCMODE:
            g_object_get(G_OBJECT(comp_holder->dtsxdec), "gett1ccmode", &uval, NULL);
            u->dynamic_params.i_gett1ccmode = uval;
            dtshddec_property_value_int32 = uval;
            dlb_dbus_send_basic_variant_reply(conn, msg, DBUS_TYPE_INT32, &dtshddec_property_value_int32);
        break;
        case DTSHDDEC_PROP_GETT1CCSTATE:
            g_object_get(G_OBJECT(comp_holder->dtsxdec), "gett1ccstate", &uval, NULL);
            u->dynamic_params.i_gett1ccstate = uval;
            dtshddec_property_value_int32 = uval;
            dlb_dbus_send_basic_variant_reply(conn, msg, DBUS_TYPE_INT32, &dtshddec_property_value_int32);
        break;
        case DTSHDDEC_PROP_GETINPUTLAYOUT:
            g_object_get(G_OBJECT(comp_holder->dtsxdec), "getinputlayout", &uval, NULL);
            u->dynamic_params.i_getinputlayout = uval;
            dtshddec_property_value_int32 = uval;
            dlb_dbus_send_basic_variant_reply(conn, msg, DBUS_TYPE_INT32, &dtshddec_property_value_int32);
        break;
        case DTSHDDEC_PROP_BITWIDTH:
            g_object_get(G_OBJECT(comp_holder->dtsxdec), "bitwidth", &val, NULL);
            u->dynamic_params.i_bitwidth = val;
            dtshddec_property_value_int32 = val;
            dlb_dbus_send_basic_variant_reply(conn, msg, DBUS_TYPE_INT32,
                &dtshddec_property_value_int32);
        break;
        case DTSHDDEC_PROP_DRCPERCENT:
            g_object_get(G_OBJECT(comp_holder->dtsxdec), "drcpercent", &val, NULL);
            u->dynamic_params.i_drcpercent = val;
            dtshddec_property_value_int32 = val;
            dlb_dbus_send_basic_variant_reply(conn, msg, DBUS_TYPE_INT32, &dtshddec_property_value_int32);
        break;
        default: {
            GST_CAT_DEBUG(GST_CAT_DEFAULT, "return DBUS_HANDLER_RESULT_NOT_YET_HANDLED\n");
            return DBUS_HANDLER_RESULT_NOT_YET_HANDLED;
        }
    }

}

DBusHandlerResult dtsx_get_all_properties (DBusConnection *conn, DBusMessage *msg, void *userdata)
{

    DBusMessage *reply = NULL;
    DBusMessageIter msg_iter, dict_iter;
    sd_test_cxt_t *app_ctx = (sd_test_cxt_t *) userdata;
    struct dtsx_dbus_handle * u = (struct dtsx_dbus_handle *) &app_ctx->dtsx_props;

    assert(u);
    assert(conn);
    assert(msg);
    assert((reply = dbus_message_new_method_return(msg)));

    dbus_message_iter_init_append(reply, &msg_iter);

    /* Add all properties to container */
    assert(dbus_message_iter_open_container(&msg_iter, DBUS_TYPE_ARRAY, "(sv)", &dict_iter));

    dlb_dbus_append_basic_variant_dict_entry(&dict_iter, dtshddec_property_handlers[DTSHDDEC_PROP_EXTENSION_MASK].property_name,
                                             DBUS_TYPE_UINT32, &u->dynamic_params.i_extensionmask);
    dlb_dbus_append_basic_variant_dict_entry(&dict_iter, dtshddec_property_handlers[DTSHDDEC_PROP_PROG_CH_MASK].property_name,
                                             DBUS_TYPE_UINT32, &u->dynamic_params.u_progchmask);
    dlb_dbus_append_basic_variant_dict_entry(&dict_iter, dtshddec_property_handlers[DTSHDDEC_PROP_SAMPLING_RATE].property_name,
                                             DBUS_TYPE_UINT32, &u->dynamic_params.u_samplingrate);
    dlb_dbus_append_basic_variant_dict_entry(&dict_iter, dtshddec_property_handlers[DTSHDDEC_PROP_STREAM_TYPE].property_name,
                                             DBUS_TYPE_INT32, &u->dynamic_params.i_streamtype);
    dlb_dbus_append_basic_variant_dict_entry(&dict_iter, dtshddec_property_handlers[DTSHDDEC_PROP_DIALOGUE_CONTROL_AVAILABILITY].property_name,
                                             DBUS_TYPE_INT32, &u->dynamic_params.i_dialoguecontrolavailability);
    assert(dbus_message_iter_close_container(&msg_iter, &dict_iter));
    assert(dbus_connection_send(conn, reply, NULL));
    dbus_message_unref(reply);
}

DBusHandlerResult dtsx_pro_set_property(DBusConnection *conn, DBusMessage *msg, void *userdata) {

    DBusHandlerResult ret = DBUS_HANDLER_RESULT_HANDLED;
    DBusMessageIter msg_iter;
    int16_t prop_range = 0;
    sd_test_cxt_t *app_ctx = (sd_test_cxt_t *) userdata;
    decoder_bin_t *comp_holder = (decoder_bin_t *) &app_ctx->decoder_components;
    struct dtsx_pro_dbus_handle * u = (struct dtsx_pro_dbus_handle *) &app_ctx->dtsx_pro_props;
    const char* property = NULL;
    const char *property_interface = NULL;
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

    /* check for DTS plugin availablity */
    if (!(comp_holder->is_dtsdec_plugin_available)) {
        GST_CAT_DEBUG(GST_CAT_DEFAULT, "return DBUS_HANDLER_RESULT_NOT_YET_HANDLED\n");
        return DBUS_HANDLER_RESULT_NOT_YET_HANDLED;
    }
    /* check for property string */
    for (prop_range = 0; prop_range < DTSXPRODEC_PROP_COUNT; prop_range++) {
        if (strcmp(dtsxprodec_property_handlers[prop_range].property_name, property) == 0) {
            break;
        }
    }

    dbus_message_iter_next(&msg_iter);
    dbus_message_iter_recurse(&msg_iter, &variant_iter);

    switch (prop_range) {
        case DTSXPRODEC_PROP_BLIND_PARMA: {
            dbus_message_iter_get_basic(&variant_iter, &u->dynamic_params.b_blindparma);
            GST_CAT_DEBUG(GST_CAT_DEFAULT, "blindparma %d", u->dynamic_params.b_blindparma);
            if (u->dynamic_params.b_blindparma == TRUE) {
                g_object_set(G_OBJECT(comp_holder->dtsxdec), "enableblindparma", TRUE, NULL);
            } else {
                g_object_set(G_OBJECT(comp_holder->dtsxdec), "disableblindparma", TRUE, NULL);
            }
            break;
        }
        case DTSXPRODEC_PROP_DIRECT_MODE: {
            dbus_message_iter_get_basic(&variant_iter, &u->dynamic_params.b_directmode);
            GST_CAT_DEBUG(GST_CAT_DEFAULT, "directmode %d", u->dynamic_params.b_directmode);
            if (u->dynamic_params.b_directmode == TRUE) {
                g_object_set(G_OBJECT(comp_holder->dtsxdec), "enabledirectmode", TRUE, NULL);
            } else {
                g_object_set(G_OBJECT(comp_holder->dtsxdec), "disabledirectmode", TRUE, NULL);
            }
            break;
        }
        case DTSXPRODEC_PROP_ANALOGCOMP: {
            dbus_message_iter_get_basic(&variant_iter, &u->dynamic_params.b_analogcomp);
            GST_CAT_DEBUG(GST_CAT_DEFAULT, "analogcomp %d", u->dynamic_params.b_analogcomp);
            g_object_set(G_OBJECT(comp_holder->dtsxdec), "analogcomp",
                    u->dynamic_params.b_analogcomp, NULL);
            break;
        }
        case DTSXPRODEC_PROP_SETT1CCMODE: {
            dbus_message_iter_get_basic(&variant_iter, &u->dynamic_params.i_sett1ccmode);
            GST_CAT_DEBUG(GST_CAT_DEFAULT, "sett1ccmode %d", u->dynamic_params.i_sett1ccmode);
            g_object_set(G_OBJECT(comp_holder->dtsxdec), "sett1ccmode",
                    u->dynamic_params.i_sett1ccmode, NULL);
            break;
        }
        case DTSXPRODEC_PROP_DRCPERCENT: {
            dbus_message_iter_get_basic(&variant_iter, &u->dynamic_params.i_drcpercent);
            GST_CAT_DEBUG(GST_CAT_DEFAULT, "drc-percent %d", u->dynamic_params.i_drcpercent);
            g_object_set(G_OBJECT(comp_holder->dtsxdec), "drcpercent",
                    u->dynamic_params.i_drcpercent, NULL);
            property_changed(conn, property, DBUS_TYPE_INT32, &u->dynamic_params.i_drcpercent,
                    property_interface, 1);
            break;
        }
        case DTSXPRODEC_PROP_NODIALNORM: {
            dbus_message_iter_get_basic(&variant_iter, &u->dynamic_params.b_nodialnorm);
            GST_CAT_DEBUG(GST_CAT_DEFAULT, "nodialnorm %d", u->dynamic_params.b_nodialnorm);
            g_object_set(G_OBJECT(comp_holder->dtsxdec), "nodialnorm",
                    u->dynamic_params.b_nodialnorm, NULL);
            break;
        }
        case DTSXPRODEC_PROP_PARMAFRONTSPLIT2BOTTOM: {
            dbus_message_iter_get_basic(&variant_iter, &u->static_params.b_parmafrontsplit2bottom);
            GST_CAT_DEBUG(GST_CAT_DEFAULT, "parmafrontsplit2bottom %d",
                    u->static_params.b_parmafrontsplit2bottom);
            g_object_set(G_OBJECT(comp_holder->dtsxdec), "parmafrontsplit2bottom",
                    u->static_params.b_parmafrontsplit2bottom, NULL);
            break;
        }
        case DTSXPRODEC_PROP_SPKROUT: {
            dbus_message_iter_get_basic(&variant_iter, &u->static_params.i_spkrout);
            GST_CAT_DEBUG(GST_CAT_DEFAULT, "spkrout %d", u->static_params.i_spkrout);
            g_object_set(G_OBJECT(comp_holder->dtsxdec), "spkrout", u->static_params.i_spkrout,
                    NULL);
            break;
        }
        default: {
            GST_CAT_DEBUG(GST_CAT_DEFAULT, "return DBUS_HANDLER_RESULT_NOT_YET_HANDLED\n");
            ret = DBUS_HANDLER_RESULT_NOT_YET_HANDLED;
        }
    }
    dbus_connection_send(conn, dbus_message_new_method_return(msg), NULL);
    return ret;
}

DBusHandlerResult dtsx_pro_get_property(DBusConnection *conn, DBusMessage *msg, void *userdata) {

    const char *dtsxprodec_property_string = NULL;
    DBusMessageIter msg_iter;
    DBusHandlerResult ret = DBUS_HANDLER_RESULT_HANDLED;
    dbus_bool_t dtsxprodec_property_value_bool;
    int32_t dtsxprodec_property_value_int32;
    int16_t prop_range = 0;
    sd_test_cxt_t *app_ctx = (sd_test_cxt_t *) userdata;
    decoder_bin_t *comp_holder = (decoder_bin_t *) &app_ctx->decoder_components;
    struct dtsx_pro_dbus_handle * u = (struct dtsx_pro_dbus_handle *) &app_ctx->dtsx_pro_props;
    guint uval;

    assert(conn);
    assert(msg);
    assert(dbus_message_iter_init(msg, &msg_iter));
    assert(dbus_message_iter_next(&msg_iter));

    dbus_message_iter_get_basic(&msg_iter, &dtsxprodec_property_string);

    /* check for DTS plugin availablity */
    if (!(comp_holder->is_dtsdec_plugin_available)) {
        GST_CAT_DEBUG(GST_CAT_DEFAULT, "return DBUS_HANDLER_RESULT_NOT_YET_HANDLED\n");
        return DBUS_HANDLER_RESULT_NOT_YET_HANDLED;
    }
    /* check for property string */
    for (prop_range = 0; prop_range < DTSXPRODEC_PROP_COUNT; prop_range++) {
        if (strcmp(dtsxprodec_property_handlers[prop_range].property_name,
                dtsxprodec_property_string) == 0) {
            break;
        }
    }

    GST_CAT_DEBUG(GST_CAT_DEFAULT, "property = %s\n", dtsxprodec_property_string);

    switch (prop_range) {
        case DTSXPRODEC_PROP_BLIND_PARMA:
            dlb_dbus_send_basic_variant_reply(conn, msg, DBUS_TYPE_BOOLEAN,
                    &u->dynamic_params.b_blindparma);
            break;
        case DTSXPRODEC_PROP_DIRECT_MODE:
            dlb_dbus_send_basic_variant_reply(conn, msg, DBUS_TYPE_BOOLEAN,
                    &u->dynamic_params.b_directmode);
            break;
        case DTSXPRODEC_PROP_SPKROUT:
            g_object_get(G_OBJECT(comp_holder->dtsxdec), "spkrout", &uval, NULL);
            u->static_params.i_spkrout = uval;
            dtsxprodec_property_value_int32 = uval;
            dlb_dbus_send_basic_variant_reply(conn, msg, DBUS_TYPE_INT32,
                    &dtsxprodec_property_value_int32);
            break;
        case DTSXPRODEC_PROP_PARMAFRONTSPLIT2BOTTOM:
            g_object_get(G_OBJECT(comp_holder->dtsxdec), "parmafrontsplit2bottom",
                    &dtsxprodec_property_value_bool, NULL);
            u->static_params.b_parmafrontsplit2bottom = dtsxprodec_property_value_bool;
            dlb_dbus_send_basic_variant_reply(conn, msg, DBUS_TYPE_BOOLEAN,
                    &dtsxprodec_property_value_bool);
            break;
        case DTSXPRODEC_PROP_ANALOGCOMP:
            g_object_get(G_OBJECT(comp_holder->dtsxdec), "analogcomp",
                    &dtsxprodec_property_value_bool, NULL);
            u->dynamic_params.b_analogcomp = dtsxprodec_property_value_bool;
            dlb_dbus_send_basic_variant_reply(conn, msg, DBUS_TYPE_INT32,
                    &dtsxprodec_property_value_bool);
            break;
        case DTSXPRODEC_PROP_GETT1CCMODE:
            g_object_get(G_OBJECT(comp_holder->dtsxdec), "gett1ccmode", &uval, NULL);
            u->dynamic_params.i_gett1ccmode = uval;
            dtsxprodec_property_value_int32 = uval;
            dlb_dbus_send_basic_variant_reply(conn, msg, DBUS_TYPE_INT32,
                    &dtsxprodec_property_value_int32);
            break;
        case DTSXPRODEC_PROP_GETT1CCSTATE:
            g_object_get(G_OBJECT(comp_holder->dtsxdec), "gett1ccstate", &uval, NULL);
            u->dynamic_params.i_gett1ccstate = uval;
            dtsxprodec_property_value_int32 = uval;
            dlb_dbus_send_basic_variant_reply(conn, msg, DBUS_TYPE_INT32,
                    &dtsxprodec_property_value_int32);
            break;
        case DTSXPRODEC_PROP_GETPARMASTATUS:
            g_object_get(G_OBJECT(comp_holder->dtsxdec), "getparmastatus",
                    &dtsxprodec_property_value_bool, NULL);
            u->dynamic_params.b_getparmastatus = dtsxprodec_property_value_bool;
            dlb_dbus_send_basic_variant_reply(conn, msg, DBUS_TYPE_BOOLEAN,
                    &dtsxprodec_property_value_bool);
            break;
        case DTSXPRODEC_PROP_GETDIALNORMDB:
            g_object_get(G_OBJECT(comp_holder->dtsxdec), "getdialnormdb", &uval, NULL);
            u->dynamic_params.i_getdialnormdb = uval;
            dtsxprodec_property_value_int32 = uval;
            dlb_dbus_send_basic_variant_reply(conn, msg, DBUS_TYPE_INT32,
                    &dtsxprodec_property_value_int32);
            break;
        case DTSXPRODEC_PROP_GETANALOGCOMPGAIN:
            g_object_get(G_OBJECT(comp_holder->dtsxdec), "getanalogcompgain", &uval, NULL);
            u->dynamic_params.i_getanalogcomp = uval;
            dtsxprodec_property_value_int32 = uval;
            dlb_dbus_send_basic_variant_reply(conn, msg, DBUS_TYPE_INT32,
                    &dtsxprodec_property_value_int32);
            break;
        case DTSXPRODEC_PROP_GETDRCDB:
            g_object_get(G_OBJECT(comp_holder->dtsxdec), "getdrcdb", &uval, NULL);
            u->dynamic_params.i_getdrcdb = uval;
            dtsxprodec_property_value_int32 = uval;
            dlb_dbus_send_basic_variant_reply(conn, msg, DBUS_TYPE_INT32,
                    &dtsxprodec_property_value_int32);
            break;
        default: {
            GST_CAT_DEBUG(GST_CAT_DEFAULT, "return DBUS_HANDLER_RESULT_NOT_YET_HANDLED\n");
            ret = DBUS_HANDLER_RESULT_NOT_YET_HANDLED;
        }
    }
    return ret;
}

DBusHandlerResult dtsx_pro_get_all_properties(DBusConnection *conn, DBusMessage *msg,
        void *userdata) {

    DBusMessage *reply = NULL;
    DBusMessageIter msg_iter, dict_iter;
    sd_test_cxt_t *app_ctx = (sd_test_cxt_t *) userdata;
    struct dtsx_pro_dbus_handle * u = (struct dtsx_pro_dbus_handle *) &app_ctx->dtsx_pro_props;

    assert(conn);
    assert(msg);
    assert((reply = dbus_message_new_method_return(msg)));

    dbus_message_iter_init_append(reply, &msg_iter);

    /* Add all properties to container */
    assert(dbus_message_iter_open_container(&msg_iter, DBUS_TYPE_ARRAY, "(sv)", &dict_iter));

    dlb_dbus_append_basic_variant_dict_entry(&dict_iter,
            dtsxprodec_property_handlers[DTSXPRODEC_PROP_GETPARMASTATUS].property_name,
            DBUS_TYPE_UINT32, &u->dynamic_params.b_getparmastatus);
    dlb_dbus_append_basic_variant_dict_entry(&dict_iter,
            dtsxprodec_property_handlers[DTSXPRODEC_PROP_SPKROUT].property_name, DBUS_TYPE_UINT32,
            &u->static_params.i_spkrout);
    dlb_dbus_append_basic_variant_dict_entry(&dict_iter,
            dtsxprodec_property_handlers[DTSXPRODEC_PROP_GETT1CCMODE].property_name,
            DBUS_TYPE_UINT32, &u->dynamic_params.i_gett1ccmode);
    dlb_dbus_append_basic_variant_dict_entry(&dict_iter,
            dtsxprodec_property_handlers[DTSXPRODEC_PROP_GETT1CCSTATE].property_name,
            DBUS_TYPE_INT32, &u->dynamic_params.i_gett1ccstate);
    dlb_dbus_append_basic_variant_dict_entry(&dict_iter,
            dtsxprodec_property_handlers[DTSXPRODEC_PROP_GETANALOGCOMPGAIN].property_name,
            DBUS_TYPE_INT32, &u->dynamic_params.i_getanalogcomp);

    assert(dbus_message_iter_close_container(&msg_iter, &dict_iter));
    assert(dbus_connection_send(conn, reply, NULL));
    dbus_message_unref(reply);
}

int dtsx_prop_initialize (void *dtsx_prop)
{

    struct dtsx_dbus_handle *dtsx_prop_obj = (struct dtsx_dbus_handle *) dtsx_prop;

    assert(dtsx_prop_obj);

    /* set defaults one time, values set one at time will go with default initially */

    return 0;
}

int dtsx_prop_deinitialize (void *dtsx_prop)
{
    return 0;
}

