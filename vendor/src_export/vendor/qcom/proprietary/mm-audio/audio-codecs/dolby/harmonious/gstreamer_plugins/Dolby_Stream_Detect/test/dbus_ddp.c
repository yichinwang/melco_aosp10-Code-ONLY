/*============================================================================
 * Copyright (c) 2019-2020 Qualcomm Technologies, Inc.
 * All Rights Reserved.
 * Confidential and Proprietary - Qualcomm Technologies, Inc.
 ============================================================================*/
#include "loop_back_app.h"

GST_DEBUG_CATEGORY_EXTERN ( loopback_debug);
#define GST_CAT_DEFAULT loopback_debug

#define BIT_SET(n) (1<<n)


/** DDPDEC DBUS interface property list */
enum propertyList_ddpdec {
    DDPDEC_PROP_STREAM_TYPE,
    DDPDEC_PROP_SURROUND_EX,
    DDPDEC_PROP_DUAL_MONO,
    DDPDEC_PROP_KARAOKE,
    DDPDEC_PROP_REMAPPING_SCALE_FACTOR,
    DDPDEC_PROP_CENTER_DOWNMIX_LEVEL,
    DDPDEC_PROP_SURROUND_DOWNMIX_LEVEL,
    DDPDEC_PROP_DIALOGUE_NORMALIZATION,
    DDPDEC_PROP_AUDIO_CODE_MODE,
    DDPDEC_PROP_LFE_ON,
    DDPDEC_PROP_CUSTOM_CHANNEL_MAP,
    DDPDEC_PROP_BIT_RATE,
    DDPDEC_PROP_DRC_MODE,
    DDPDEC_PROP_SAMPLE_RATE,
    DDPDEC_PROP_CH_CONFIG,
    DDPDEC_PROP_DECODE_FORMAT,
    DDPDEC_PROP_COUNT,
};

/* struct for DBus prop handler */
typedef struct ddpdec_dbus_property_handler {
    const char *property_name;
    const char *type;
} ddpdec_dbus_property_handler;

/* DDPDEC Property list and types */
static ddpdec_dbus_property_handler ddpdec_property_handlers[DDPDEC_PROP_COUNT] = {
[DDPDEC_PROP_STREAM_TYPE] = { .property_name = "StreamType", .type = "s" },
[DDPDEC_PROP_SURROUND_EX] = { .property_name = "SurroundEx", .type = "i" },
[DDPDEC_PROP_DUAL_MONO] = { .property_name = "DualMono", .type = "i" },
[DDPDEC_PROP_KARAOKE] = { .property_name = "Karaoke", .type = "i" },
[DDPDEC_PROP_REMAPPING_SCALE_FACTOR] = { .property_name = "RemappingScaleFactor", .type = "i" },
[DDPDEC_PROP_CENTER_DOWNMIX_LEVEL] = { .property_name = "CenterDownmixLevel", .type = "i" },
[DDPDEC_PROP_SURROUND_DOWNMIX_LEVEL] = { .property_name = "SurroundDownmixLevel", .type = "i" },
[DDPDEC_PROP_DIALOGUE_NORMALIZATION] = { .property_name = "DialogueNormalization", .type = "i" },
[DDPDEC_PROP_AUDIO_CODE_MODE] = { .property_name = "AudioCodingMode", .type = "i" },
[DDPDEC_PROP_LFE_ON] = { .property_name = "LfeOn", .type = "i" },
[DDPDEC_PROP_CUSTOM_CHANNEL_MAP] = { .property_name = "CustomChMap", .type = "u" },
[DDPDEC_PROP_BIT_RATE ]= { .property_name = "BitRate", .type = "i" },
[DDPDEC_PROP_DRC_MODE ]= { .property_name = "DrcMode", .type = "ai" },
[DDPDEC_PROP_SAMPLE_RATE ]= { .property_name = "DecSamplFreq", .type = "u" },
[DDPDEC_PROP_CH_CONFIG ]= { .property_name = "DecChConfig", .type = "i" },
[DDPDEC_PROP_DECODE_FORMAT ]= { .property_name = "DecodeFormat", .type = "s" },
};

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

void property_changed(DBusConnection *conn, char *property, int type, void *val, char *interface, int cnt)
{
    DBusMessage *message = NULL;
    DBusMessageIter msg_iter, dict_iter, dict_entry_iter, variant_iter;
    int i = 0;
    int32_t *tmp = (int32_t *)val;
    gst_codec_type_t cur_codec_type;

    GST_CAT_DEBUG(GST_CAT_DEFAULT,"property %s, interface %s, value %d", property, interface, *tmp );
    g_assert((message = dbus_message_new_signal(STREAM_CONFIG_OBJ_PATH, DBUS_INTERFACE_PROPERTIES, "PropertiesChanged")));
    dbus_message_iter_init_append(message, &msg_iter);
    GST_CAT_DEBUG(GST_CAT_DEFAULT,"after init ");
    dbus_message_iter_append_basic(&msg_iter, DBUS_TYPE_STRING,	&interface);
    GST_CAT_DEBUG(GST_CAT_DEFAULT,"after adding DDP interface ");
    assert(dbus_message_iter_open_container(&msg_iter, DBUS_TYPE_ARRAY, "{sv}", &dict_iter));
    GST_CAT_DEBUG(GST_CAT_DEFAULT,"after sign ");
    while (cnt) {
        dbus_message_iter_open_container(&dict_iter, DBUS_TYPE_DICT_ENTRY, NULL, &dict_entry_iter);
        dbus_message_iter_append_basic(&dict_entry_iter, DBUS_TYPE_STRING, &property);
        dbus_message_iter_open_container(&dict_entry_iter, DBUS_TYPE_VARIANT, signature_from_basic_type(type), &variant_iter);
        dbus_message_iter_append_basic(&variant_iter, type, tmp);
        tmp++;
        i++;
        cnt--;
        assert(dbus_message_iter_close_container(&dict_entry_iter, &variant_iter));
        assert(dbus_message_iter_close_container(&dict_iter, &dict_entry_iter));
    }
    dbus_message_iter_close_container(&msg_iter, &dict_iter);
    dbus_connection_send(conn, message, NULL);
    dbus_message_unref(message);
}

void property_changed_v2(DBusConnection *conn, char *property, char *signature, int type,
    void *val, char *interface, int cnt)
{
    DBusMessage *message = NULL;
    DBusMessageIter msg_iter, dict_iter, dict_entry_iter, variant_iter, array_iter;

    GST_CAT_DEBUG(GST_CAT_DEFAULT,"property %s, interface %s", property, interface);

    g_assert((message = dbus_message_new_signal(STREAM_CONFIG_OBJ_PATH, DBUS_INTERFACE_PROPERTIES,
        "PropertiesChanged")));
    dbus_message_iter_init_append(message, &msg_iter);
    dbus_message_iter_append_basic(&msg_iter, DBUS_TYPE_STRING, &interface);
    assert(dbus_message_iter_open_container(&msg_iter, DBUS_TYPE_ARRAY, "{sv}", &dict_iter));
    dbus_message_iter_open_container(&dict_iter, DBUS_TYPE_DICT_ENTRY, NULL, &dict_entry_iter);
    dbus_message_iter_append_basic(&dict_entry_iter, DBUS_TYPE_STRING, &property);
    dbus_message_iter_open_container(&dict_entry_iter, DBUS_TYPE_VARIANT, signature, &variant_iter);

    if (cnt == 1) {
        dbus_message_iter_append_basic(&variant_iter, type, val);
    } else if (cnt > 1) {
        if (strcmp(signature, "ai") == 0) {
            dbus_message_iter_open_container(&variant_iter, DBUS_TYPE_ARRAY,
                signature_from_basic_type(type), &array_iter);
            dbus_message_iter_append_fixed_array(&array_iter, type, &val, cnt);
            assert(dbus_message_iter_close_container(&variant_iter, &array_iter));
        } else {
            /* TODO: add handling for the new signatures in future. */
        }
    }

    assert(dbus_message_iter_close_container(&dict_entry_iter, &variant_iter));
    assert(dbus_message_iter_close_container(&dict_iter, &dict_entry_iter));
    dbus_message_iter_close_container(&msg_iter, &dict_iter);
    dbus_connection_send(conn, message, NULL);
    dbus_message_unref(message);
}

DBusHandlerResult ddp_set_property (DBusConnection *conn, DBusMessage *msg, void *userdata)
{
    DBusHandlerResult r = DBUS_HANDLER_RESULT_HANDLED;
    const char *ddpdec_property_string = NULL;
    DBusMessageIter msg_iter;
    int16_t prop_range = 0;
    dbus_bool_t ret;
    sd_test_cxt_t *app_ctx = (sd_test_cxt_t *) userdata;
    decoder_bin_t *comp_holder = (decoder_bin_t *) &app_ctx->decoder_components;
    struct ddp_dbus_handle * u = (struct ddp_dbus_handle *) &app_ctx->ddp_props;
    const char* property;
    const char *property_interface;
    unsigned char byte_val;
    DBusMessageIter variant_iter;
    DBusMessageIter array_iter;
    int32_t *data = NULL;
    int32_t n_elements = 0;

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
    for (prop_range = 0; prop_range < DDPDEC_PROP_COUNT; prop_range++) {
        if (strcmp(ddpdec_property_handlers[prop_range].property_name, property) == 0) {
            break;
        }
    }

    dbus_message_iter_next(&msg_iter);
    dbus_message_iter_recurse(&msg_iter, &variant_iter);
    GST_CAT_DEBUG(GST_CAT_DEFAULT, "property %s, variant_iter %d\n", property, variant_iter);
    switch (prop_range) {
        case DDPDEC_PROP_DRC_MODE: {
            dbus_message_iter_recurse(&variant_iter, &array_iter);
            dbus_message_iter_get_fixed_array(&array_iter, &data, &n_elements);
            GST_CAT_DEBUG(GST_CAT_DEFAULT, "drc_mode = %d drc_cut = %d drc_boost = %d \n",
                data[0], data[1], data[2]);
            if (comp_holder->is_ddpdec_plugin_available) {
                GST_CAT_DEBUG(GST_CAT_DEFAULT, "drc_mode %d", data[0]);
                g_object_set(G_OBJECT(comp_holder->ddpdec), "drc-mode", data[0], NULL );
                g_object_set(G_OBJECT(comp_holder->ddpdec), "drc-scale-cut", data[1], NULL );
                g_object_set(G_OBJECT(comp_holder->ddpdec), "drc-scale-boost", data[2], NULL );
                property_changed_v2(conn, property, ddpdec_property_handlers[prop_range].type,
                    DBUS_TYPE_INT32, data, property_interface, n_elements);
            } else {
                r = DBUS_HANDLER_RESULT_NOT_YET_HANDLED;
            }
        }
        break;
        case DDPDEC_PROP_CH_CONFIG: {
            dbus_message_iter_get_basic(&variant_iter, &u->dynamic_params.i_chcfg);
            GST_CAT_DEBUG(GST_CAT_DEFAULT, "ch cfg = %d\n", u->dynamic_params.i_chcfg);
            if (comp_holder->is_ddpdec_plugin_available) {
                u->dynamic_params.b_directdecodeenable = true;
                u->dynamic_params.i_usecase = 1;
                u->dynamic_params.b_jocenable = 0;
                u->dynamic_params.i_runningmode = 0;
                u->dynamic_params.i_outchannel = 8;
                g_object_set(G_OBJECT(comp_holder->ddpdec), "direct-decode-enable", u->dynamic_params.b_directdecodeenable, NULL );
                g_object_set(G_OBJECT(comp_holder->ddpdec), "usecase", u->dynamic_params.i_usecase, NULL );
                g_object_set(G_OBJECT(comp_holder->ddpdec), "joc-enable", u->dynamic_params.b_jocenable, NULL );
                g_object_set(G_OBJECT(comp_holder->ddpdec), "running-mode", u->dynamic_params.i_runningmode, NULL );
                g_object_set(G_OBJECT(comp_holder->ddpdec), "out-chans", u->dynamic_params.i_outchannel, NULL );
                GST_CAT_DEBUG(GST_CAT_DEFAULT, "ch cfg %d", u->dynamic_params.i_chcfg);
                g_object_set(G_OBJECT(comp_holder->ddpdec), "channel-config", u->dynamic_params.i_chcfg, NULL );
                property_changed(conn, property, DBUS_TYPE_INT32, &u->dynamic_params.i_chcfg, property_interface, 1);
            } else {
                r = DBUS_HANDLER_RESULT_NOT_YET_HANDLED;
            }
        }
        break;
        case DDPDEC_PROP_DUAL_MONO: {
            dbus_message_iter_get_basic(&variant_iter, &u->dynamic_params.i_dualmono);
            GST_CAT_DEBUG(GST_CAT_DEFAULT, "dual mono = %d\n", u->dynamic_params.i_dualmono);
            if (comp_holder->is_ddpdec_plugin_available) {
                GST_CAT_DEBUG(GST_CAT_DEFAULT, "dual mono %d", u->dynamic_params.i_dualmono);
                g_object_set(G_OBJECT(comp_holder->ddpdec), "dual-mono", u->dynamic_params.i_dualmono, NULL );
                property_changed(conn, property, DBUS_TYPE_INT32, &u->dynamic_params.i_dualmono, property_interface, 1);
            } else {
                r = DBUS_HANDLER_RESULT_NOT_YET_HANDLED;
            }
        }
        break;
        case DDPDEC_PROP_KARAOKE: {
            dbus_message_iter_get_basic(&variant_iter, &u->dynamic_params.i_karaoke);
            GST_CAT_DEBUG(GST_CAT_DEFAULT, "karaoke = %d\n", u->dynamic_params.i_karaoke);
            if (comp_holder->is_ddpdec_plugin_available) {
                GST_CAT_DEBUG(GST_CAT_DEFAULT, "karaoke %d", u->dynamic_params.i_karaoke);
                g_object_set(G_OBJECT(comp_holder->ddpdec), "karaoke", u->dynamic_params.i_karaoke, NULL );
                property_changed(conn, property, DBUS_TYPE_INT32, &u->dynamic_params.i_karaoke, property_interface, 1);
            } else {
                r = DBUS_HANDLER_RESULT_NOT_YET_HANDLED;
            }
        }
        break;

        default: {
            return DBUS_HANDLER_RESULT_NOT_YET_HANDLED;
        }
        break;
    }


    dbus_connection_send(conn, dbus_message_new_method_return(msg), NULL);

    return r;
}


void ddp_dlb_dbus_send_basic_variant_reply (DBusConnection *c, DBusMessage *in_reply_to, int type, void *data)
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

void ddp_dlb_dbus_send_variant_array_reply (DBusConnection *c, DBusMessage *in_reply_to,
    char *signature, int type, void *data, int32_t num)
{
    DBusMessage *reply = NULL;
    DBusMessageIter msg_iter;
    DBusMessageIter variant_iter;
    DBusMessageIter array_iter;

    assert(c);
    assert(in_reply_to);
    assert(dbus_type_is_basic(type));
    assert(data);

    assert((reply = dbus_message_new_method_return(in_reply_to)));
    dbus_message_iter_init_append(reply, &msg_iter);
    assert(dbus_message_iter_open_container(&msg_iter, DBUS_TYPE_VARIANT, signature, &variant_iter));
    assert(dbus_message_iter_open_container(&variant_iter, DBUS_TYPE_ARRAY,
        signature_from_basic_type(type), &array_iter));
    assert(dbus_message_iter_append_fixed_array(&array_iter, type, &data, num));
    assert(dbus_message_iter_close_container(&variant_iter, &array_iter));
    assert(dbus_message_iter_close_container(&msg_iter, &variant_iter));
    assert(dbus_connection_send(c, reply, NULL));
    dbus_message_unref(reply);
}

DBusHandlerResult ddp_get_property (DBusConnection *conn, DBusMessage *msg, void *userdata)
{

    const char *ddpdec_property_string = NULL;
    DBusMessageIter msg_iter;
    dbus_bool_t ddpdec_property_value_bool;
    dbus_uint64_t ddpdec_property_value_uint64;
    double ddpdec_property_value_double;
    unsigned char ddpdec_property_value_byte;
    int32_t ddpdec_property_value_int32;
    uint32_t ddpdec_property_value_uint32;
    int16_t prop_range = 0;
    const char* property;
    sd_test_cxt_t *app_ctx = (sd_test_cxt_t *) userdata;
    decoder_bin_t *comp_holder = (decoder_bin_t *) &app_ctx->decoder_components;
    struct ddp_dbus_handle * u = (struct ddp_dbus_handle *) &app_ctx->ddp_props;
    int32_t val, val2;
    uint32_t uval;
    gchar *strval;
    int32_t drc_prop_data[3] = {0};

    assert(conn);
    assert(msg);
    assert(u);
    assert(dbus_message_iter_init(msg, &msg_iter));
    assert(dbus_message_iter_next(&msg_iter));

    dbus_message_iter_get_basic(&msg_iter, &ddpdec_property_string);

    for (prop_range = 0; prop_range < DDPDEC_PROP_COUNT; prop_range++) {
        if (strcmp(ddpdec_property_handlers[prop_range].property_name, ddpdec_property_string) == 0) {
            break;
        }
    }

    switch (prop_range) {
        case DDPDEC_PROP_SURROUND_EX:
            g_object_get(G_OBJECT(comp_holder->ddpdec), "surround-ex", &val, NULL);
            u->dynamic_params.i_surroundex = val;
            ddpdec_property_value_int32 = val;
            ddp_dlb_dbus_send_basic_variant_reply(conn, msg, DBUS_TYPE_INT32, &ddpdec_property_value_int32);
        break;
        case DDPDEC_PROP_DUAL_MONO:
            g_object_get(G_OBJECT(comp_holder->ddpdec), "dual-mono", &val, NULL);
            u->dynamic_params.i_dualmono = val;
            ddpdec_property_value_int32 = val;
            ddp_dlb_dbus_send_basic_variant_reply(conn, msg, DBUS_TYPE_INT32, &ddpdec_property_value_int32);
        break;
        case DDPDEC_PROP_KARAOKE:
            g_object_get(G_OBJECT(comp_holder->ddpdec), "karaoke", &val, NULL);
            u->dynamic_params.i_karaoke = val;
            ddpdec_property_value_int32 = val;
            ddp_dlb_dbus_send_basic_variant_reply(conn, msg, DBUS_TYPE_INT32, &ddpdec_property_value_int32);
        break;
        case DDPDEC_PROP_REMAPPING_SCALE_FACTOR:
            g_object_get(G_OBJECT(comp_holder->ddpdec), "remapping-scale-factor", &val, NULL);
            u->dynamic_params.i_remappingscalefactor = val;
            ddpdec_property_value_int32 = val;
            ddp_dlb_dbus_send_basic_variant_reply(conn, msg, DBUS_TYPE_INT32, &ddpdec_property_value_int32);
        break;
        case DDPDEC_PROP_CENTER_DOWNMIX_LEVEL:
            g_object_get(G_OBJECT(comp_holder->ddpdec), "center-downmix-level", &val, NULL);
            u->dynamic_params.i_centerdownmixlevel = val;
            ddpdec_property_value_int32 = val;
            ddp_dlb_dbus_send_basic_variant_reply(conn, msg, DBUS_TYPE_INT32, &ddpdec_property_value_int32);
        break;
        case DDPDEC_PROP_SURROUND_DOWNMIX_LEVEL:
            g_object_get(G_OBJECT(comp_holder->ddpdec), "surround-downmix-level", &val, NULL);
            u->dynamic_params.i_surrounddownmixlevel = val;
            ddpdec_property_value_int32 = val;
            ddp_dlb_dbus_send_basic_variant_reply(conn, msg, DBUS_TYPE_INT32, &ddpdec_property_value_int32);
        break;
        case DDPDEC_PROP_AUDIO_CODE_MODE:
            g_object_get(G_OBJECT(comp_holder->ddpdec), "audio-coding-mode", &val, NULL);
            u->dynamic_params.i_audiocodemode = val;
            ddpdec_property_value_int32 = val;
            ddp_dlb_dbus_send_basic_variant_reply(conn, msg, DBUS_TYPE_INT32, &ddpdec_property_value_int32);
        break;
        case DDPDEC_PROP_DIALOGUE_NORMALIZATION:
            g_object_get(G_OBJECT(comp_holder->ddpdec), "dialogue-normalization", &val, NULL);
            u->dynamic_params.i_dialoguenormalization = val;
            ddpdec_property_value_int32 = val;
            ddp_dlb_dbus_send_basic_variant_reply(conn, msg, DBUS_TYPE_INT32, &ddpdec_property_value_int32);
        break;
        case DDPDEC_PROP_LFE_ON:
            g_object_get(G_OBJECT(comp_holder->ddpdec), "lfe-on-bsi", &val, NULL);
            u->dynamic_params.i_lfeon = val;
            ddpdec_property_value_int32 = val;
            ddp_dlb_dbus_send_basic_variant_reply(conn, msg, DBUS_TYPE_INT32, &ddpdec_property_value_int32);
            break;
        case DDPDEC_PROP_CUSTOM_CHANNEL_MAP:
            g_object_get(G_OBJECT(comp_holder->ddpdec), "custom-channel-map", &uval, NULL);
            u->dynamic_params.u_customchannelmap = uval;
            ddpdec_property_value_uint32 = uval;
            ddp_dlb_dbus_send_basic_variant_reply(conn, msg, DBUS_TYPE_UINT32, &ddpdec_property_value_uint32);
        break;
        case DDPDEC_PROP_BIT_RATE:
            g_object_get(G_OBJECT(comp_holder->ddpdec), "bit-rate", &val, NULL);
            u->dynamic_params.i_bitrate = val;
            ddpdec_property_value_int32 = val;
            ddp_dlb_dbus_send_basic_variant_reply(conn, msg, DBUS_TYPE_INT32, &ddpdec_property_value_int32);
        break;
        case DDPDEC_PROP_SAMPLE_RATE:
            g_object_get(G_OBJECT(comp_holder->ddpdec), "sample-rate", &uval, NULL);
            u->dynamic_params.u_samplerate = uval;
            ddpdec_property_value_uint32 = uval;
            ddp_dlb_dbus_send_basic_variant_reply(conn, msg, DBUS_TYPE_UINT32, &ddpdec_property_value_uint32);
        break;
        case DDPDEC_PROP_CH_CONFIG:
            g_object_get(G_OBJECT(comp_holder->ddpdec), "channel-config", &val, NULL);
            u->dynamic_params.i_chcfg = val;
            ddpdec_property_value_int32 = val;
            ddp_dlb_dbus_send_basic_variant_reply(conn, msg, DBUS_TYPE_INT32, &ddpdec_property_value_int32);
        break;
        case DDPDEC_PROP_DECODE_FORMAT:
        case DDPDEC_PROP_STREAM_TYPE:
            g_object_get(G_OBJECT(comp_holder->ddpdec), "object-audio", &val, NULL);
            g_object_get(G_OBJECT(comp_holder->ddpdec), "media-type", &val2, NULL);
            if (val2 == 3) {
                if (val==1) strval = "DD ATMOS";
                else if (val ==0) strval = "DD CH";
            } else if ( val2 == 4) {
                if (val==1) strval = "DDP ATMOS";
                else if (val ==0) strval = "DDP CH";
            }
            u->dynamic_params.i_decodeformat = val2;
            ddpdec_property_value_int32 = val2;
            ddp_dlb_dbus_send_basic_variant_reply(conn, msg, DBUS_TYPE_STRING, &strval);
        break;
        case DDPDEC_PROP_DRC_MODE:
            g_object_get(G_OBJECT(comp_holder->ddpdec), "drc-mode", &val, NULL);
            drc_prop_data[0] = val;
            g_object_get(G_OBJECT(comp_holder->ddpdec), "drc-scale-cut", &val, NULL);
            drc_prop_data[1] = val;
            g_object_get(G_OBJECT(comp_holder->ddpdec), "drc-scale-boost", &val, NULL);
            drc_prop_data[2] = val;
            ddp_dlb_dbus_send_variant_array_reply(conn, msg,
                ddpdec_property_handlers[prop_range].type, DBUS_TYPE_INT32, drc_prop_data, 3);
        break;

        default: {
            GST_CAT_DEBUG(GST_CAT_DEFAULT, "return DBUS_HANDLER_RESULT_NOT_YET_HANDLED\n");
            return DBUS_HANDLER_RESULT_NOT_YET_HANDLED;
        }
    }

}

DBusHandlerResult ddp_get_all_properties (DBusConnection *conn, DBusMessage *msg, void *userdata)
{

    DBusMessage *reply = NULL;
    DBusMessageIter msg_iter, dict_iter;
    sd_test_cxt_t *app_ctx = (sd_test_cxt_t *) userdata;
    struct ddp_dbus_handle * u = (struct ddp_dbus_handle *) &app_ctx->ddp_props;

    assert(u);
    assert(conn);
    assert(msg);
    assert((reply = dbus_message_new_method_return(msg)));

    dbus_message_iter_init_append(reply, &msg_iter);

    /* Add all properties to container */
    assert(dbus_message_iter_open_container(&msg_iter, DBUS_TYPE_ARRAY, "(sv)", &dict_iter));

    dlb_dbus_append_basic_variant_dict_entry(&dict_iter, ddpdec_property_handlers[DDPDEC_PROP_STREAM_TYPE].property_name,
                                             DBUS_TYPE_INT32, &u->dynamic_params.i_strmtype);
    dlb_dbus_append_basic_variant_dict_entry(&dict_iter, ddpdec_property_handlers[DDPDEC_PROP_SURROUND_EX].property_name,
                                             DBUS_TYPE_INT32, &u->dynamic_params.i_surroundex);
    dlb_dbus_append_basic_variant_dict_entry(&dict_iter, ddpdec_property_handlers[DDPDEC_PROP_DUAL_MONO].property_name,
                                             DBUS_TYPE_INT32, &u->dynamic_params.i_dualmono);
    dlb_dbus_append_basic_variant_dict_entry(&dict_iter, ddpdec_property_handlers[DDPDEC_PROP_KARAOKE].property_name,
                                             DBUS_TYPE_INT32, &u->dynamic_params.i_karaoke);
    dlb_dbus_append_basic_variant_dict_entry(&dict_iter, ddpdec_property_handlers[DDPDEC_PROP_AUDIO_CODE_MODE].property_name,
                                             DBUS_TYPE_INT32, &u->dynamic_params.i_audiocodemode);
    dlb_dbus_append_basic_variant_dict_entry(&dict_iter, ddpdec_property_handlers[DDPDEC_PROP_LFE_ON].property_name,
                                             DBUS_TYPE_INT32, &u->dynamic_params.i_lfeon);
    dlb_dbus_append_basic_variant_dict_entry(&dict_iter, ddpdec_property_handlers[DDPDEC_PROP_CUSTOM_CHANNEL_MAP].property_name,
                                             DBUS_TYPE_UINT32, &u->dynamic_params.u_customchannelmap);
    assert(dbus_message_iter_close_container(&msg_iter, &dict_iter));
    assert(dbus_connection_send(conn, reply, NULL));
    dbus_message_unref(reply);
}

int ddp_prop_initialize (void *ddpdec_prop)
{

    struct ddp_dbus_handle *ddpdec_prop_obj = (struct ddp_dbus_handle *) ddpdec_prop;

    assert(ddpdec_prop_obj);

    /* set defaults one time, values set one at time will go with default initially */
    ddpdec_prop_obj->dynamic_params.i_strmtype = 0;
    ddpdec_prop_obj->dynamic_params.i_dualmono = 0; /*DDPI_UDC_DUAL_STEREO */
    ddpdec_prop_obj->dynamic_params.i_audiocodemode = 0; /* check default vlaue */
    ddpdec_prop_obj->dynamic_params.i_lfeon = 1; /*DDPI_UDC_LFEOUTSINGLE */
    ddpdec_prop_obj->dynamic_params.u_customchannelmap = 0; /* check default vlaue */

    return 0;
}

int ddp_prop_deinitialize (void *ddpdec_prop)
{
    return 0;
}

