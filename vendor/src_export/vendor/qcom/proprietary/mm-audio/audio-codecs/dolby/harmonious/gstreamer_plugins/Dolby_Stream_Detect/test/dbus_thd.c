/*============================================================================
 * Copyright (c) 2019 Qualcomm Technologies, Inc.
 * All Rights Reserved.
 * Confidential and Proprietary - Qualcomm Technologies, Inc.
 ============================================================================*/
#include "loop_back_app.h"

GST_DEBUG_CATEGORY_EXTERN ( loopback_debug);
#define GST_CAT_DEFAULT loopback_debug

#define BIT_SET(n) (1<<n)


/** THDDEC DBUS interface property list */
enum propertyList_thddec {
    THDDEC_PROP_STREAM_TYPE,
    THDDEC_PROP_GAIN,
    THDDEC_PROP_REMAPPING_SCALE_FACTOR,
    THDDEC_PROP_FBB_CHANNEL,
    THDDEC_PROP_FBA_CHANNEL,
    THDDEC_PROP_FBA_SURROUND_EX,
    THDDEC_PROP_FBA_DIALOGUE_NORMALIZATION,
    THDDEC_PROP_SYNC_WORD,
    THDDEC_PROP_SAMPLE_RATE,
    THDDEC_PROP_CH_CFG,
    THDDEC_PROP_DECODE_FORMAT,
    THDDEC_PROP_COUNT,
};

/* struct for DBus prop handler */
typedef struct thddec_dbus_property_handler {
    const char *property_name;
    const char *type;
} thddec_dbus_property_handler;

/* THDDEC Property list and types */
static thddec_dbus_property_handler thddec_property_handlers[THDDEC_PROP_COUNT] = {
[THDDEC_PROP_STREAM_TYPE] = { .property_name = "StreamType", .type = "s" },
[THDDEC_PROP_GAIN] = { .property_name = "GainRequired", .type = "i" },
[THDDEC_PROP_REMAPPING_SCALE_FACTOR] = { .property_name = "RemappingScaleFactor", .type = "i" },
[THDDEC_PROP_FBB_CHANNEL] = { .property_name = "FbbCh", .type = "u" },
[THDDEC_PROP_FBA_CHANNEL] = { .property_name = "FbaCh",  .type = "u" },
[THDDEC_PROP_FBA_SURROUND_EX] = { .property_name = "FbaSurroundCh",  .type = "i" },
[THDDEC_PROP_FBA_DIALOGUE_NORMALIZATION] = { .property_name = "FbaDialogueNormalization",  .type = "i" },
[THDDEC_PROP_SYNC_WORD] = { .property_name = "TrueHdSync", .type = "u" },
[THDDEC_PROP_SAMPLE_RATE] = { .property_name = "DecSamplFreq", .type = "u" },
[THDDEC_PROP_CH_CFG] = { .property_name = "DecChConfig", .type = "i" },
[THDDEC_PROP_DECODE_FORMAT] = { .property_name = "DecodeFormat", .type = "s" }
};


DBusHandlerResult thd_set_property (DBusConnection *conn, DBusMessage *msg, void *userdata)
{
    DBusHandlerResult r = DBUS_HANDLER_RESULT_HANDLED;
    const char *thddec_property_string = NULL;
    DBusMessageIter msg_iter;
    int16_t prop_range = 0;
    dbus_bool_t ret;
    sd_test_cxt_t *app_ctx = (sd_test_cxt_t *) userdata;
    decoder_bin_t *comp_holder = (decoder_bin_t *) &app_ctx->decoder_components;
    struct thd_dbus_handle * u = (struct thd_dbus_handle *) &app_ctx->thd_props;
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
    for (prop_range = 0; prop_range < THDDEC_PROP_COUNT; prop_range++) {
        if (strcmp(thddec_property_handlers[prop_range].property_name, property) == 0) {
            break;
        }
    }

    dbus_message_iter_next(&msg_iter);
    dbus_message_iter_recurse(&msg_iter, &variant_iter);

    switch (prop_range) {
        case THDDEC_PROP_CH_CFG: {
            dbus_message_iter_get_basic(&variant_iter, &u->dynamic_params.i_chcfg);
            GST_CAT_DEBUG(GST_CAT_DEFAULT, "channel-config %d", u->dynamic_params.i_chcfg);
            g_object_set(G_OBJECT(comp_holder->thdec), "channel-config", u->dynamic_params.i_chcfg, NULL );
            property_changed(conn, property, DBUS_TYPE_INT32, &u->dynamic_params.i_chcfg, property_interface, 1);
        }
        break;
        default: {
            return DBUS_HANDLER_RESULT_NOT_YET_HANDLED;
        }
    }
    dbus_connection_send(conn, dbus_message_new_method_return(msg), NULL);
    return r;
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

void thd_dlb_dbus_send_basic_variant_reply (DBusConnection *c, DBusMessage *in_reply_to, int type, void *data)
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

DBusHandlerResult thd_get_property (DBusConnection *conn, DBusMessage *msg, void *userdata)
{

    const char *thddec_property_string = NULL;
    DBusMessageIter msg_iter;
    dbus_bool_t thddec_property_value_bool;
    dbus_uint64_t thddec_property_value_uint64;
    double thddec_property_value_double;
    unsigned char thddec_property_value_byte;
    int32_t thddec_property_value_int32;
    uint32_t thddec_property_value_uint32;
    int16_t prop_range = 0;
    const char* property;
    gchar *strval;
    sd_test_cxt_t *app_ctx = (sd_test_cxt_t *) userdata;
    decoder_bin_t *comp_holder = (decoder_bin_t *) &app_ctx->decoder_components;
    struct thd_dbus_handle * u = (struct thd_dbus_handle *) &app_ctx->thd_props;
    int32_t val, val2;
    uint32_t uval;

    assert(conn);
    assert(msg);
    assert(u);
    assert(dbus_message_iter_init(msg, &msg_iter));
    assert(dbus_message_iter_next(&msg_iter));

    dbus_message_iter_get_basic(&msg_iter, &thddec_property_string);
    GST_CAT_DEBUG(GST_CAT_DEFAULT, "property %s\n	", thddec_property_string);

    for (prop_range = 0; prop_range < THDDEC_PROP_COUNT; prop_range++) {
        if (strcmp(thddec_property_handlers[prop_range].property_name, thddec_property_string) == 0) {
            break;
        }
    }

    switch (prop_range) {
        case THDDEC_PROP_STREAM_TYPE:
        case THDDEC_PROP_DECODE_FORMAT:
            g_object_get(G_OBJECT(comp_holder->thdec), "stream-type", &val, NULL);
            g_object_get(G_OBJECT(comp_holder->matdec), "stream-type", &val2, NULL);
            GST_CAT_DEBUG(GST_CAT_DEFAULT, "stream type thd %d mat %d \n", val, val2);
            if (val2 == 2) strval = "MAT ATMOS";
            if (val2 == 3) strval = "MAT CH";
            if ((val2 == 1) && (val == 0)) strval = "THD CH";
            if ((val2 == 1) && (val == 1)) strval = "THD ATMOS";

            thd_dlb_dbus_send_basic_variant_reply(conn, msg, DBUS_TYPE_STRING, &strval);
        break;
        case THDDEC_PROP_GAIN:
            g_object_get(G_OBJECT(comp_holder->thdec), "gain", &val, NULL);
            u->dynamic_params.i_gain = val;
            thddec_property_value_int32 = val;
            thd_dlb_dbus_send_basic_variant_reply(conn, msg, DBUS_TYPE_INT32, &thddec_property_value_int32);
        break;
        case THDDEC_PROP_REMAPPING_SCALE_FACTOR:
            g_object_get(G_OBJECT(comp_holder->thdec), "remapping-scale-factor", &val, NULL);
            u->dynamic_params.i_remappingscalefactor = val;
            thddec_property_value_int32 = val;
            thd_dlb_dbus_send_basic_variant_reply(conn, msg, DBUS_TYPE_INT32, &thddec_property_value_int32);
        break;
        case THDDEC_PROP_FBA_SURROUND_EX:
            g_object_get(G_OBJECT(comp_holder->thdec), "fba-surround-ex", &val, NULL);
            u->dynamic_params.i_fbasurroundex = val;
            thddec_property_value_int32 = val;
            thd_dlb_dbus_send_basic_variant_reply(conn, msg, DBUS_TYPE_INT32, &thddec_property_value_int32);
        break;
        case THDDEC_PROP_FBA_DIALOGUE_NORMALIZATION:
            g_object_get(G_OBJECT(comp_holder->thdec), "fba-dialogue-normalization", &val, NULL);
            u->dynamic_params.i_fbadialoguenormalization = val;
            thddec_property_value_int32 = val;
            thd_dlb_dbus_send_basic_variant_reply(conn, msg, DBUS_TYPE_INT32, &thddec_property_value_int32);
        break;
        case THDDEC_PROP_FBB_CHANNEL:
            g_object_get(G_OBJECT(comp_holder->thdec), "fbb-ch-summary", &uval, NULL);
            u->dynamic_params.u_fbbchannel = uval;
            thddec_property_value_uint32 = uval;
            thd_dlb_dbus_send_basic_variant_reply(conn, msg, DBUS_TYPE_UINT32, &thddec_property_value_uint32);
        break;
        case THDDEC_PROP_FBA_CHANNEL:
            g_object_get(G_OBJECT(comp_holder->thdec), "fba-ch", &uval, NULL);
            u->dynamic_params.u_fbachannel = uval;
            thddec_property_value_uint32 = uval;
            thd_dlb_dbus_send_basic_variant_reply(conn, msg, DBUS_TYPE_UINT32, &thddec_property_value_uint32);
        break;
        case THDDEC_PROP_SYNC_WORD:
            g_object_get(G_OBJECT(comp_holder->thdec), "sync-word", &uval, NULL);
            GST_CAT_DEBUG(GST_CAT_DEFAULT, "syncword %u\n	", uval);
            u->dynamic_params.u_syncword = uval;
            thddec_property_value_uint32 = uval;
            thd_dlb_dbus_send_basic_variant_reply(conn, msg, DBUS_TYPE_UINT32, &thddec_property_value_uint32);
        break;
        case THDDEC_PROP_SAMPLE_RATE:
            g_object_get(G_OBJECT(comp_holder->thdec), "sample-rate", &uval, NULL);
            u->dynamic_params.u_samplerate = uval;
            thddec_property_value_uint32 = uval;
            thd_dlb_dbus_send_basic_variant_reply(conn, msg, DBUS_TYPE_UINT32, &thddec_property_value_uint32);
        break;
        case THDDEC_PROP_CH_CFG:
            g_object_get(G_OBJECT(comp_holder->thdec), "channel-config", &val, NULL);
            u->dynamic_params.i_chcfg = val;
            thddec_property_value_int32 = val;
            thd_dlb_dbus_send_basic_variant_reply(conn, msg, DBUS_TYPE_INT32, &thddec_property_value_int32);
        break;
        default: {
            GST_CAT_DEBUG(GST_CAT_DEFAULT, "return DBUS_HANDLER_RESULT_NOT_YET_HANDLED\n");
            return DBUS_HANDLER_RESULT_NOT_YET_HANDLED;
        }
    }

}

DBusHandlerResult thd_get_all_properties (DBusConnection *conn, DBusMessage *msg, void *userdata)
{

    DBusMessage *reply = NULL;
    DBusMessageIter msg_iter, dict_iter;
    sd_test_cxt_t *app_ctx = (sd_test_cxt_t *) userdata;
    struct thd_dbus_handle * u = (struct thd_dbus_handle *) &app_ctx->thd_props;

    assert(u);
    assert(conn);
    assert(msg);
    assert((reply = dbus_message_new_method_return(msg)));

    dbus_message_iter_init_append(reply, &msg_iter);

    /* Add all properties to container */
    assert(dbus_message_iter_open_container(&msg_iter, DBUS_TYPE_ARRAY, "(sv)", &dict_iter));

    dlb_dbus_append_basic_variant_dict_entry(&dict_iter, thddec_property_handlers[THDDEC_PROP_STREAM_TYPE].property_name,
                                             DBUS_TYPE_INT32, &u->dynamic_params.i_strmtype);
    dlb_dbus_append_basic_variant_dict_entry(&dict_iter, thddec_property_handlers[THDDEC_PROP_FBB_CHANNEL].property_name,
                                             DBUS_TYPE_UINT32, &u->dynamic_params.u_fbbchannel);
    dlb_dbus_append_basic_variant_dict_entry(&dict_iter, thddec_property_handlers[THDDEC_PROP_FBA_CHANNEL].property_name,
                                             DBUS_TYPE_UINT32, &u->dynamic_params.u_fbachannel);
    dlb_dbus_append_basic_variant_dict_entry(&dict_iter, thddec_property_handlers[THDDEC_PROP_SYNC_WORD].property_name,
                                             DBUS_TYPE_BYTE, &u->dynamic_params.u_syncword);
    assert(dbus_message_iter_close_container(&msg_iter, &dict_iter));
    assert(dbus_connection_send(conn, reply, NULL));
    dbus_message_unref(reply);
}

int thd_prop_initialize (void *thddec_prop)
{

    struct thd_dbus_handle *thddec_prop_obj = (struct thd_dbus_handle *) thddec_prop;

    assert(thddec_prop_obj);

    /* set defaults one time, values set one at time will go with default initially */
    thddec_prop_obj->dynamic_params.i_strmtype = 0;   /*check the default value */
    thddec_prop_obj->dynamic_params.u_fbbchannel = 0; /*check the default value */
    thddec_prop_obj->dynamic_params.u_fbachannel = 0; /*check the default value */
    thddec_prop_obj->dynamic_params.u_syncword = 0; /*check the default value */
    return 0;
}

int thd_prop_deinitialize (void *thddec_prop)
{
    return 0;
}

