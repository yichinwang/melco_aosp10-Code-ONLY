/*============================================================================
 * Copyright (c) 2020 Qualcomm Technologies, Inc.
 * All Rights Reserved.
 * Confidential and Proprietary - Qualcomm Technologies, Inc.
 ============================================================================*/
#include "loop_back_app.h"

GST_DEBUG_CATEGORY_EXTERN (loopback_debug);
#define GST_CAT_DEFAULT loopback_debug

/* DSD property list */
enum property_list {
    DSD_PROP_SAMPLING_RATE,
    DSD_PROP_CHANNEL_CONFIG,
    DSD_PROP_DSD_TYPE,
    DSD_PROP_MAX_COUNT,
};

/* struct for DBus prop handler */
typedef struct pa_dbus_property_handler {
    const char *property_name;
    const char *type;
} pa_dbus_property_handler;

/* DSD Property list and types */
static pa_dbus_property_handler dsd_property_handlers[DSD_PROP_MAX_COUNT] = {
    [DSD_PROP_SAMPLING_RATE] = { .property_name = "SamplingRate", .type = "u" },
    [DSD_PROP_CHANNEL_CONFIG] = { .property_name = "ChConfig", .type = "i" },
    [DSD_PROP_DSD_TYPE] = { .property_name = "DsdType", .type = "u" },
};

static const char *signature_from_basic_type (int type) {
    switch (type) {
        case DBUS_TYPE_INT32: {
            return DBUS_TYPE_INT32_AS_STRING;
        }
        case DBUS_TYPE_UINT32: {
            return DBUS_TYPE_UINT32_AS_STRING;
        }
        case DBUS_TYPE_STRING: {
            return DBUS_TYPE_STRING_AS_STRING;
        }
        default: {
            return "variant not found";
        }
    }
}

static void dsd_dbus_send_basic_variant_reply (
    DBusConnection *c, DBusMessage *in_reply_to, int type, void *data) {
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

static void dsd_dbus_append_basic_variant (DBusMessageIter *iter, int type, void *data) {
    DBusMessageIter variant_iter;

    assert(iter);
    assert(dbus_type_is_basic(type));
    assert(data);

    assert(dbus_message_iter_open_container(iter, DBUS_TYPE_VARIANT,
                    signature_from_basic_type(type), &variant_iter));
    assert(dbus_message_iter_append_basic(&variant_iter, type, data));
    assert(dbus_message_iter_close_container(iter, &variant_iter));
}

static void dsd_dbus_append_basic_variant_dict_entry (
    DBusMessageIter *iter, const char *key, int type, void *data) {
    DBusMessageIter new_entry_iter;

    assert(iter);
    assert(key);
    assert(dbus_type_is_basic(type));
    assert(data);

    assert(dbus_message_iter_open_container(iter, DBUS_TYPE_STRUCT, NULL,
                                                        &new_entry_iter));
    assert(dbus_message_iter_append_basic(&new_entry_iter,
                                 DBUS_TYPE_STRING, &key));
    dsd_dbus_append_basic_variant(&new_entry_iter, type, data);
    assert(dbus_message_iter_close_container(iter, &new_entry_iter));
}

DBusHandlerResult dsd_get_property (const char *property, DBusMessage *msg, void *userdata) {
    DBusHandlerResult ret = DBUS_HANDLER_RESULT_HANDLED;
    int16_t prop_range = 0;
    sd_test_cxt_t *app_ctx = (sd_test_cxt_t *)userdata;
    uint32_t value;

    assert(msg);
    assert(app_ctx->conn);

    GST_CAT_DEBUG(GST_CAT_DEFAULT, "%s: key: %s", __func__, property);

    /* check for property string */
    for (prop_range = 0; prop_range < DSD_PROP_MAX_COUNT; prop_range++) {
        if (strcmp(dsd_property_handlers[prop_range].property_name, property) == 0)
            break;
    }

    if (prop_range == DSD_PROP_MAX_COUNT) {
        GST_CAT_DEBUG(GST_CAT_DEFAULT, "Invalid property");
        return DBUS_HANDLER_RESULT_NOT_YET_HANDLED;
    }

    switch(prop_range) {
        case DSD_PROP_SAMPLING_RATE:
            GST_CAT_DEBUG(GST_CAT_DEFAULT, "DSD sampling rate is %u",
                app_ctx->dsd_props.sample_rate);
            dsd_dbus_send_basic_variant_reply(app_ctx->conn, msg,
                                     DBUS_TYPE_UINT32, &(app_ctx->dsd_props.sample_rate));

            break;
        case DSD_PROP_CHANNEL_CONFIG:
            GST_CAT_DEBUG(GST_CAT_DEFAULT, "DSD channels is %d", app_ctx->dsd_props.channels);
            dsd_dbus_send_basic_variant_reply(app_ctx->conn, msg,
                                     DBUS_TYPE_INT32, &(app_ctx->dsd_props.channels));

            break;
        case DSD_PROP_DSD_TYPE:
            GST_CAT_DEBUG(GST_CAT_DEFAULT, "DSD type is %u", app_ctx->dsd_props.dsd_type);
            dsd_dbus_send_basic_variant_reply(app_ctx->conn, msg,
                                     DBUS_TYPE_UINT32, &(app_ctx->dsd_props.dsd_type));

            break;
        default:
            return DBUS_HANDLER_RESULT_NOT_YET_HANDLED;
    }

    return ret;
}

DBusHandlerResult dsd_get_all_properties (DBusConnection *conn, DBusMessage *msg, void *userdata)
{

    DBusMessage *reply = NULL;
    DBusMessageIter msg_iter, dict_iter;
    sd_test_cxt_t *app_ctx = (sd_test_cxt_t *) userdata;
    uint32_t i = 0;

    assert(conn);
    assert(msg);

    /* Initialize DBus reply and open container for Key - Value pair */
    assert((reply = dbus_message_new_method_return(msg)));
    dbus_message_iter_init_append(reply, &msg_iter);
    assert(dbus_message_iter_open_container(&msg_iter, DBUS_TYPE_ARRAY, "(sv)", &dict_iter));

    /* Add all properties to container */
    for (i = 0; i < DSD_PROP_MAX_COUNT; i++) {
        switch (i) {
            case DSD_PROP_SAMPLING_RATE:
                dsd_dbus_append_basic_variant_dict_entry(&dict_iter,
                    dsd_property_handlers[i].property_name,
                    DBUS_TYPE_UINT32, &(app_ctx->dsd_props.sample_rate));
                break;
            case DSD_PROP_CHANNEL_CONFIG:
                dsd_dbus_append_basic_variant_dict_entry(&dict_iter,
                    dsd_property_handlers[i].property_name,
                    DBUS_TYPE_INT32, &(app_ctx->dsd_props.channels));
                break;
            case DSD_PROP_DSD_TYPE:
                dsd_dbus_append_basic_variant_dict_entry(&dict_iter,
                    dsd_property_handlers[i].property_name,
                    DBUS_TYPE_UINT32, &(app_ctx->dsd_props.dsd_type));
                break;
            default:
                GST_CAT_DEBUG(GST_CAT_DEFAULT, "Invalid property");
                return DBUS_HANDLER_RESULT_NOT_YET_HANDLED;
        }
    }

    assert(dbus_message_iter_close_container(&msg_iter, &dict_iter));
    assert(dbus_connection_send(conn, reply, NULL));
    dbus_message_unref(reply);
}
