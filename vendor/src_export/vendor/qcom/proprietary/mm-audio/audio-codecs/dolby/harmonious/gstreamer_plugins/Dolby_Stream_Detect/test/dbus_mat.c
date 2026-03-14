/*============================================================================
 * Copyright (c) 2019 Qualcomm Technologies, Inc.
 * All Rights Reserved.
 * Confidential and Proprietary - Qualcomm Technologies, Inc.
 ============================================================================*/
#include "loop_back_app.h"

GST_DEBUG_CATEGORY_EXTERN ( loopback_debug);
#define GST_CAT_DEFAULT loopback_debug

#define BIT_SET(n) (1<<n)


/** MAT DBUS interface property list */
enum propertyList_thddec {
    MAT_PROP_STREAM_TYPE,
    MAT_PROP_SAMPLE_RATE,
    MAT_PROP_DECODE_FORMAT,
    MAT_PROP_CH_CONFIG,
    MAT_PROP_COUNT,
};

/* struct for DBus prop handler */
typedef struct mat_dbus_property_handler {
    const char *property_name;
    const char *type;
} mat_dbus_property_handler;

/* MAT Property list and types */
static mat_dbus_property_handler matdec_property_handlers[MAT_PROP_COUNT] = {
[MAT_PROP_STREAM_TYPE] = { .property_name = "StreamType", .type = "i" },
[MAT_PROP_SAMPLE_RATE] = { .property_name = "DecSamplFreq", .type = "u" },
[MAT_PROP_DECODE_FORMAT] = { .property_name = "DecodeFormat", .type = "i" },
[MAT_PROP_CH_CONFIG] = { .property_name = "DecChConfig", .type = "i" },
};


DBusHandlerResult mat_set_property (DBusConnection *conn, DBusMessage *msg, void *userdata)
{
    DBusHandlerResult r = DBUS_HANDLER_RESULT_HANDLED;
    const char *matdec_property_string = NULL;
    DBusMessageIter msg_iter;
    int16_t prop_range = 0;
    dbus_bool_t ret;
    sd_test_cxt_t *app_ctx = (sd_test_cxt_t *) userdata;
    decoder_bin_t *comp_holder = (decoder_bin_t *) &app_ctx->decoder_components;
    struct mat_dbus_handle * u = (struct mat_dbus_handle *) &app_ctx->mat_props;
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
    for (prop_range = 0; prop_range < MAT_PROP_COUNT; prop_range++) {
        if (strcmp(matdec_property_handlers[prop_range].property_name, property) == 0) {
            break;
        }
    }

    dbus_message_iter_next(&msg_iter);
    dbus_message_iter_recurse(&msg_iter, &variant_iter);

    switch (prop_range) {
        case MAT_PROP_STREAM_TYPE: {
            dbus_message_iter_get_basic(&variant_iter, &u->dynamic_params.i_strmtype);
            GST_CAT_DEBUG(GST_CAT_DEFAULT, "stream type = %u\n", u->dynamic_params.i_strmtype);
        }
        break;
        default: {
            return DBUS_HANDLER_RESULT_NOT_YET_HANDLED;
        }
    }

    if (comp_holder->is_matdec_plugin_available) {
        GST_CAT_DEBUG(GST_CAT_DEFAULT, "Stream type %d", u->dynamic_params.i_strmtype);
        g_object_set(G_OBJECT(comp_holder->matdec), "Stream type", u->dynamic_params.i_strmtype, NULL );
    } else {
        r = DBUS_HANDLER_RESULT_NOT_YET_HANDLED;
    }

    reply = dbus_message_new_method_return(msg);
    dbus_connection_send(conn, reply, NULL);

finish: if (reply)
        dbus_message_unref(reply);

    return r;
}

DBusHandlerResult mat_get_property (DBusConnection *conn, DBusMessage *msg, void *userdata)
{

    const char *matdec_property_string = NULL;
    DBusMessageIter msg_iter;
    dbus_bool_t matdec_property_value_bool;
    dbus_uint64_t matdec_property_value_uint64;
    double matdec_property_value_double;
    unsigned char matdec_property_value_byte;
    int32_t matdec_property_value_int32;
    uint32_t matdec_property_value_uint32;
    int16_t prop_range = 0;
    const char* property;
    sd_test_cxt_t *app_ctx = (sd_test_cxt_t *) userdata;
    decoder_bin_t *comp_holder = (decoder_bin_t *) &app_ctx->decoder_components;
    struct mat_dbus_handle * u = (struct mat_dbus_handle *) &app_ctx->mat_props;
    int32_t val, val2;
    uint32_t uval;
    gchar *strval;

    assert(conn);
    assert(msg);
    assert(u);
    assert(dbus_message_iter_init(msg, &msg_iter));
    assert(dbus_message_iter_next(&msg_iter));

    dbus_message_iter_get_basic(&msg_iter, &matdec_property_string);
           GST_CAT_DEBUG(GST_CAT_DEFAULT, "property %s\n	", matdec_property_string);
    for (prop_range = 0; prop_range < MAT_PROP_COUNT; prop_range++) {
        if (strcmp(matdec_property_handlers[prop_range].property_name, matdec_property_string) == 0) {
            break;
        }
    }

    switch (prop_range) {
        case MAT_PROP_STREAM_TYPE:
            GST_CAT_DEBUG(GST_CAT_DEFAULT, "stream-type");
            g_object_get(G_OBJECT(comp_holder->matdec), "stream-type", &val, NULL);
            GST_CAT_DEBUG(GST_CAT_DEFAULT, "stream type = %d\n", val);
            u->dynamic_params.i_strmtype = val;
            matdec_property_value_int32 = val;
            dlb_dbus_send_basic_variant_reply(conn, msg, DBUS_TYPE_INT32, &matdec_property_value_int32);
        break;
        case MAT_PROP_SAMPLE_RATE:
            g_object_get(G_OBJECT(comp_holder->matdec), "sample-rate", &uval, NULL);
            GST_CAT_DEBUG(GST_CAT_DEFAULT, "sample rate = %d\n", uval);
            u->dynamic_params.u_samplerate = uval;
            matdec_property_value_uint32 = uval;
            dlb_dbus_send_basic_variant_reply(conn, msg, DBUS_TYPE_UINT32, &matdec_property_value_uint32);
        break;
        case MAT_PROP_DECODE_FORMAT:
            g_object_get(G_OBJECT(comp_holder->thdec), "stream-type", &val, NULL);
            g_object_get(G_OBJECT(comp_holder->matdec), "stream-type", &val2, NULL);
            GST_CAT_DEBUG(GST_CAT_DEFAULT, "stream type thd %d mat %d \n", val, val2);
            if (val2 == 2) strval = "MAT ATMOS";
            if (val2 == 3) strval = "MAT CH";
            if ((val2 == 1) && (val == 0)) strval = "THD CH";
            if ((val2 == 1) && (val == 1)) strval = "THD ATMOS";

            dlb_dbus_send_basic_variant_reply(conn, msg, DBUS_TYPE_STRING, &strval);
        break;
        case MAT_PROP_CH_CONFIG:
            GST_CAT_DEBUG(GST_CAT_DEFAULT, "get_property channel-config\n");
            g_object_get(G_OBJECT(comp_holder->matdec), "channel-config", &val, NULL);
            GST_CAT_DEBUG(GST_CAT_DEFAULT, "got procperty channel-config %d \n", val);
            u->dynamic_params.i_chcfg = val;
            matdec_property_value_int32 = val;
            dlb_dbus_send_basic_variant_reply(conn, msg, DBUS_TYPE_INT32, &matdec_property_value_int32);
        break;
        default: {
            GST_CAT_DEBUG(GST_CAT_DEFAULT, "return DBUS_HANDLER_RESULT_NOT_YET_HANDLED\n");
            return DBUS_HANDLER_RESULT_NOT_YET_HANDLED;
        }
    }

}

DBusHandlerResult mat_get_all_properties (DBusConnection *conn, DBusMessage *msg, void *userdata)
{

    DBusMessage *reply = NULL;
    DBusMessageIter msg_iter, dict_iter;
    sd_test_cxt_t *app_ctx = (sd_test_cxt_t *) userdata;
    struct mat_dbus_handle * u = (struct mat_dbus_handle *) &app_ctx->mat_props;

    assert(u);
    assert(conn);
    assert(msg);
    assert((reply = dbus_message_new_method_return(msg)));

    dbus_message_iter_init_append(reply, &msg_iter);

    /* Add all properties to container */
    assert(dbus_message_iter_open_container(&msg_iter, DBUS_TYPE_ARRAY, "(sv)", &dict_iter));

    dlb_dbus_append_basic_variant_dict_entry(&dict_iter, matdec_property_handlers[MAT_PROP_STREAM_TYPE].property_name,
                                             DBUS_TYPE_INT32, &u->dynamic_params.i_strmtype);
    assert(dbus_message_iter_close_container(&msg_iter, &dict_iter));
    assert(dbus_connection_send(conn, reply, NULL));
    dbus_message_unref(reply);
}

int mat_prop_initialize (void *mat_prop)
{

    struct mat_dbus_handle *matdec_prop_obj = (struct mat_dbus_handle *) mat_prop;

    assert(matdec_prop_obj);

    /* set defaults one time, values set one at time will go with default initially */
    matdec_prop_obj->dynamic_params.i_strmtype = 0;   /*check the default value */

    return 0;
}

int mat_prop_deinitialize (void *matdec_prop)
{
    return 0;
}

