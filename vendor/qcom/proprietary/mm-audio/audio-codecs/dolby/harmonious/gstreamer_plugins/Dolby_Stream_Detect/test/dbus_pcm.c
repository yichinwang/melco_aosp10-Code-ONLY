/*============================================================================
 * Copyright (c) 2019-2020 Qualcomm Technologies, Inc.
 * All Rights Reserved.
 * Confidential and Proprietary - Qualcomm Technologies, Inc.
 ============================================================================*/
#include "loop_back_app.h"

GST_DEBUG_CATEGORY_EXTERN (loopback_debug);
#define GST_CAT_DEFAULT loopback_debug

/* PCM property list */
enum property_list {
    PCM_PROP_PCM_ZERO_N_SAMPLES,
    PCM_PROP_DTSCD_SYNCWORD_LIMIT,
    PCM_PROP_SAMPLING_RATE,
    PCM_PROP_CHANNEL_CONFIG,
    PROP_PCM_UNKNWON_SYNC_CNT_CONFIG,
    PROP_PCM_UNKNWON_SYNC,
    PROP_PCM_DROP_INITIAL_PCM_SAMPLES,
    PCM_PROP_MAX_COUNT,
};

/* struct for DBus prop handler */
typedef struct pa_dbus_property_handler {
    const char *property_name;
    const char *type;
} pa_dbus_property_handler;

/* PCM Property list and types */
static pa_dbus_property_handler pcm_property_handlers[PCM_PROP_MAX_COUNT] = {
    [PCM_PROP_PCM_ZERO_N_SAMPLES] = { .property_name = "PCMZeroSampleLimit", .type = "u" },
    [PCM_PROP_DTSCD_SYNCWORD_LIMIT] = { .property_name = "DTSCDSyncWordLimit", .type = "u" },
    [PCM_PROP_SAMPLING_RATE] = { .property_name = "SamplingRate", .type = "u" },
    [PCM_PROP_CHANNEL_CONFIG] = { .property_name = "ChConfig", .type = "u" },
    [PROP_PCM_UNKNWON_SYNC_CNT_CONFIG] = { .property_name = "UnknownPCMSampleCount", .type = "u" },
    [PROP_PCM_UNKNWON_SYNC] = { .property_name = "sync", .type = "b" },
    [PROP_PCM_DROP_INITIAL_PCM_SAMPLES] = { .property_name = "DropInitialSamples", .type = "u" },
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

static void pcm_dbus_send_basic_variant_reply (DBusConnection *c, DBusMessage *in_reply_to, int type, void *data)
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
    assert(dbus_message_iter_open_container(&msg_iter, DBUS_TYPE_VARIANT,
                         signature_from_basic_type(type), &variant_iter));
    assert(dbus_message_iter_append_basic(&variant_iter, type, data));
    assert(dbus_message_iter_close_container(&msg_iter, &variant_iter));
    assert(dbus_connection_send(c, reply, NULL));
    dbus_message_unref(reply);
}

static void pcm_dbus_append_basic_variant (DBusMessageIter *iter, int type, void *data)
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

static void pcm_dbus_append_basic_variant_dict_entry (DBusMessageIter *iter, const char *key, int type, void *data)
{
    DBusMessageIter new_entry_iter;

    assert(iter);
    assert(key);
    assert(dbus_type_is_basic(type));
    assert(data);

    assert(dbus_message_iter_open_container(iter, DBUS_TYPE_STRUCT, NULL,
                                                        &new_entry_iter));
    assert(dbus_message_iter_append_basic(&new_entry_iter,
                                 DBUS_TYPE_STRING, &key));
    pcm_dbus_append_basic_variant(&new_entry_iter, type, data);
    assert(dbus_message_iter_close_container(iter, &new_entry_iter));
}

DBusHandlerResult pcm_set_property (DBusConnection *conn, DBusMessage *msg, void *userdata) {
    DBusHandlerResult ret = DBUS_HANDLER_RESULT_HANDLED;
    int16_t prop_range = 0;
    sd_test_cxt_t *app_ctx = (sd_test_cxt_t *)userdata;
    const char* property = NULL;
    const char *property_interface = NULL;
    DBusMessageIter msg_iter, variant_iter;
    uint32_t value;

    assert(msg);
    assert(conn);

    dbus_message_iter_init(msg, &msg_iter);
    dbus_message_iter_get_basic(&msg_iter, &property_interface);
    dbus_message_iter_next(&msg_iter);
    dbus_message_iter_get_basic(&msg_iter, &property);

    GST_CAT_DEBUG(GST_CAT_DEFAULT, "%s: key: %s", __func__, property);

    /* check for property string */
    for (prop_range = 0; prop_range < PCM_PROP_MAX_COUNT; prop_range++) {
        if (strcmp(pcm_property_handlers[prop_range].property_name,
                                                    property) == 0)
            break;
    }

    if (prop_range == PCM_PROP_MAX_COUNT) {
        GST_CAT_DEBUG(GST_CAT_DEFAULT, "Invalid property");
        return DBUS_HANDLER_RESULT_NOT_YET_HANDLED;
    }

    if ((prop_range == PCM_PROP_SAMPLING_RATE) || (prop_range == PCM_PROP_CHANNEL_CONFIG)) {
        GST_CAT_DEBUG(GST_CAT_DEFAULT, "Set on sampling rate and channel config not supported");
        return DBUS_HANDLER_RESULT_NOT_YET_HANDLED;
    }

    dbus_message_iter_next(&msg_iter);
    dbus_message_iter_recurse(&msg_iter, &variant_iter);
    dbus_message_iter_get_basic(&variant_iter, &value);

    switch (prop_range) {
        case PCM_PROP_PCM_ZERO_N_SAMPLES:
            /* Set plugin property */
            GST_CAT_DEBUG(GST_CAT_DEFAULT, "Setting PCM property %s to %d",
                                                           property, value);
            g_object_set(G_OBJECT(app_ctx->pcm_stream_detect), property,
                                                           value, NULL );

            break;
        case PCM_PROP_DTSCD_SYNCWORD_LIMIT:
            /* Set plugin property */
            GST_CAT_DEBUG(GST_CAT_DEFAULT, "Setting PCM property %s to %d",
                                                           property, value);
            g_object_set(G_OBJECT(app_ctx->pcm_stream_detect), property,
                                                           value, NULL );

            break;
        case PROP_PCM_DROP_INITIAL_PCM_SAMPLES:
            /* Set plugin property */
            GST_CAT_DEBUG(GST_CAT_DEFAULT, "Setting PCM property %s to %d",
                                                           property, value);
            g_object_set(G_OBJECT(app_ctx->pcm_stream_detect), property,
                                                           value, NULL );

            break;
        default:
            return DBUS_HANDLER_RESULT_NOT_YET_HANDLED;
    }

    dbus_connection_send(app_ctx->conn, dbus_message_new_method_return(msg),
                                                                       NULL);

    return ret;
}

DBusHandlerResult pcm_get_property (const char *property, DBusMessage *msg, void *userdata) {
    DBusHandlerResult ret = DBUS_HANDLER_RESULT_HANDLED;
    int16_t prop_range = 0;
    sd_test_cxt_t *app_ctx = (sd_test_cxt_t *)userdata;
    uint32_t prop_val;
    const gchar *ch_config = NULL;

    assert(msg);
    assert(app_ctx->conn);

    GST_CAT_DEBUG(GST_CAT_DEFAULT, "%s: key: %s", __func__, property);

    /* check for property string */
    for (prop_range = 0; prop_range < PCM_PROP_MAX_COUNT; prop_range++) {
        if (strcmp(pcm_property_handlers[prop_range].property_name,
                                                    property) == 0)
            break;
    }

    if (prop_range == PCM_PROP_MAX_COUNT) {
        GST_CAT_DEBUG(GST_CAT_DEFAULT, "Invalid property");
        return DBUS_HANDLER_RESULT_NOT_YET_HANDLED;
    }

    if ((prop_range == PCM_PROP_SAMPLING_RATE) ||
        (prop_range == PCM_PROP_CHANNEL_CONFIG)) {
        /* Don't call PCM plugin as these are valid only when PCM stream is running */
        if ((app_ctx->cur_stream_type == GST_STREAM_TYPE_ENCODED) ||
            (app_ctx->pcm_decoded_stream_type == GST_STREAM_TYPE_DTS_CD)) {
            GST_CAT_DEBUG(GST_CAT_DEFAULT, "No valid PCM running");
            return DBUS_HANDLER_RESULT_NOT_YET_HANDLED;
        }
    }

    switch (prop_range) {
        case PCM_PROP_SAMPLING_RATE:
            g_object_get(G_OBJECT(app_ctx->pcm_stream_detect), property,
                                                       &prop_val, NULL );
            GST_CAT_DEBUG(GST_CAT_DEFAULT, "PCM sampling rate is %u", prop_val);
            pcm_dbus_send_basic_variant_reply(app_ctx->conn, msg,
                                     DBUS_TYPE_UINT32, &prop_val);

            break;
        case PCM_PROP_CHANNEL_CONFIG:
            g_object_get(G_OBJECT(app_ctx->pcm_stream_detect), property,
                                                      &ch_config, NULL );
            GST_CAT_DEBUG(GST_CAT_DEFAULT, "PCM channel config is %s", ch_config);

            if (!ch_config)
                ch_config = "-";
            pcm_dbus_send_basic_variant_reply(app_ctx->conn, msg,
                                    DBUS_TYPE_STRING, &ch_config);

            break;
        default:
            return DBUS_HANDLER_RESULT_NOT_YET_HANDLED;
    }

    return ret;
}

DBusHandlerResult pcm_getall_property (DBusMessage *msg, void *userdata) {
    DBusMessage *reply = NULL;
    DBusMessageIter msg_iter, dict_iter;
    sd_test_cxt_t *app_ctx = (sd_test_cxt_t *)userdata;
    uint32_t prop_val;
    uint32_t i = 0;
    const gchar *ch_config = NULL;
    gboolean sync = FALSE;

    assert(app_ctx);
    assert(app_ctx->conn);
    assert(msg);

    /* Initialize DBus reply and open container for Key - Value pair */
    assert((reply = dbus_message_new_method_return(msg)));
    dbus_message_iter_init_append(reply, &msg_iter);
    assert(dbus_message_iter_open_container(&msg_iter, DBUS_TYPE_ARRAY, "(sv)",
                                                                   &dict_iter));

    /* Get values of all the PCM properties */
    for (i = 0; i < PCM_PROP_MAX_COUNT; i++) {
        if ((i == PCM_PROP_SAMPLING_RATE) || (i == PCM_PROP_CHANNEL_CONFIG)) {
            /* Don't call PCM plugin as these are valid only when PCM stream is running */
            if ((app_ctx->cur_stream_type == GST_STREAM_TYPE_ENCODED) ||
                (app_ctx->pcm_decoded_stream_type == GST_STREAM_TYPE_DTS_CD)) {
                GST_CAT_DEBUG(GST_CAT_DEFAULT, "No valid PCM running");
                continue;
            }
        }

        if (i == PCM_PROP_CHANNEL_CONFIG) {
            g_object_get(G_OBJECT(app_ctx->pcm_stream_detect),
                    pcm_property_handlers[i].property_name, &ch_config, NULL);

            if (!ch_config)
                ch_config = "-";

            pcm_dbus_append_basic_variant_dict_entry(&dict_iter,
                pcm_property_handlers[i].property_name, DBUS_TYPE_STRING,
                                                              &ch_config);
        } else if (i == PROP_PCM_UNKNWON_SYNC) {
            g_object_get(G_OBJECT(app_ctx->pcm_stream_detect),
                    pcm_property_handlers[i].property_name, &sync, NULL);

            pcm_dbus_append_basic_variant_dict_entry(&dict_iter,
                pcm_property_handlers[i].property_name, DBUS_TYPE_BOOLEAN, &sync);
        } else {
            g_object_get(G_OBJECT(app_ctx->pcm_stream_detect),
                pcm_property_handlers[i].property_name, &(prop_val), NULL);

            pcm_dbus_append_basic_variant_dict_entry(&dict_iter,
                    pcm_property_handlers[i].property_name, DBUS_TYPE_UINT32,
                                                                 &(prop_val));
        }
    }

    assert(dbus_message_iter_close_container(&msg_iter, &dict_iter));
    assert(dbus_connection_send(app_ctx->conn, reply, NULL));
    dbus_message_unref(reply);
}
