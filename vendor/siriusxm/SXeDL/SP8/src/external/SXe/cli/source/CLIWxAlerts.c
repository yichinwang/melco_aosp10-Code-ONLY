/************************************************************************
 *                                                                      *
 *            CLI_WXALERTS.C                                            *
 *            ==============                                            *
 *                                                                      *
 *                                 Copyright 2013 Sirius XM Radio, Inc. *
 *                                                 All Rights Reserved. *
 *               Licensed Materials - Property of Sirius XM Radio, Inc. *
 *                                                                      *
 *    Test Program for the SXM WXAlerts SDK                             *
 *                                                                      *
 ************************************************************************/
#include <sxm_build.h>

#if SXM_USE_WXALERTS

#include <sxm_wxalerts.h>
#include <sxm_sdk_cli.h>

// Application's Message Keeper
typedef struct
{
    // Original message
    SXMWXAlertObject *msg;

    // Extracted Alert Types in accordance with the Alert Objects
    struct
    {
        size_t count;
        SXMWXAlertType *items;
    } alerts;
    
    // Extracted Alert Locations in accordance with the Alert Objects
    struct
    {
        size_t count;
        SXMWXAlertLocation *items;
    } locations;
    
} WxaMessageKeeper;

typedef struct
{
    const char *name;
    const char *id;
} WxaLocationStateDesc;

// Defines max number of messages kept simultaneously
#define CLI_WXALERTS_MESSAGE_MAX (250)
#define CLI_WXALERTS_STATES_MAX (98) // Protocol: Table 13: State Coding
#define CLI_WXALERTS_MARINES_MAX (16) // Protocol: Table 14: Marine Zone Codes

// Keeps all extracted messages
static WxaMessageKeeper messages[CLI_WXALERTS_MESSAGE_MAX];

// Defines time to string decoding buffer
#define CLI_WXA_TIME_BUFFER_SIZE (128)
#define CLI_WXA_OUTPUT_BUFFER (512)

// Keeps signs of the modification for each state or zone
static uint states[CLI_WXALERTS_STATES_MAX];
static uint marines[CLI_WXALERTS_MARINES_MAX];

// Help macro definitions for the modification keepers
#define CLI_WXA_ACTION_IS_USED(_action) ((_action) & 0x80000000)
#define CLI_WXA_ACTION_PACK(_action) ((_action) | 0x80000000)
#define CLI_WXA_ACTION_UPACK(_action) ((_action) & 0x7FFFFFFF)

// String representations for STATE and ZONE (Table 13: State Coding)
static const WxaLocationStateDesc CLI_WXA_STATE_NAME_MAP[] =
{
    {"North America (No state assignment)", ""},
    /* Table US-S1 */
    {"Alabama", "AL"},
    {"Alaska", "AK"},
    {"Arizona", "AZ"},
    {"Arkansas", "AR"},
    {"California", "CA"},
    {"Colorado", "CO"},
    {"Connecticut", "CT"},
    {"Delaware", "DE"},
    {"Florida", "FL"},
    {"Georgia", "GA"},
    {"Hawaii", "HI"},
    {"Idaho", "ID"},
    {"Illinois", "IL"},
    {"Indiana", "IN"},
    {"Iowa", "IA"},
    {"Kansas", "KS"},
    {"Kentucky", "KY"},
    {"Louisiana", "LA"},
    {"Maine", "ME"},
    {"Maryland", "MD"},
    {"Massachusetts", "MA"},
    {"Michigan", "MI"},
    {"Minnesota", "MN"},
    {"Mississippi", "MS"},
    {"Missouri", "MO"},
    {"Montana", "MT"},
    {"Nebraska", "NE"},
    {"Nevada", "NV"},
    {"New Hampshire", "NH"},
    {"New Jersey", "NJ"},
    {"New Mexico", "NM"},
    {"New York", "NY"},
    {"North Carolina", "NC"},
    {"North Dakota", "ND"},
    {"Ohio", "OH"},
    {"Oklahoma", "OK"},
    {"Oregon", "OR"},
    {"Pennsylvania", "PA"},
    {"Rhode Island", "RI"},
    {"South Carolina", "SC"},
    {"South Dakota", "SD"},
    {"Tennessee", "TN"},
    {"Texas", "TX"},
    {"Utah", "UT"},
    {"Vermont", "VT"},
    {"Virginia", "VA"},
    {"Washington", "WA"},
    {"West Virginia", "WV"},
    {"Wisconsin", "WI"},
    {"Wyoming", "WY"},
    {"Washington, D.C.", "DC"},
    /* Puerto Rico */
    {"Puerto Rico", "PR"},
    /* Canada */
    {"Alberta", "AB"},
    {"British Columbia", "BC"},
    {"Manitoba", "MB"},
    {"New Brunswick", "NB"},
    {"Newfoundland/Labrador", "NL"},
    {"Nova Scotia", "NS"},
    {"Ontario", "ON"},
    {"Prince Edward Island", "PE"},
    {"Quebec", "QC"},
    {"Saskatchewan", "SK"},
    {"Northwest Territories", "NT"},
    {"Nunavut", "NU"},
    {"Yukon Territories", "YT"},
    /* Mexico */
    {"Aguascalientes", "AGU"},
    {"Baja California", "BCN"},
    {"Baja California Sur", "BCS"},
    {"Campeche", "CAM"},
    {"Chiapas", "CHP"},
    {"Chihuahua", "CHH"},
    {"Coahuila", "COA"},
    {"Colima", "COL"},
    {"Durango", "DUR"},
    {"Guanajuato", "GUA"},
    {"Guerrero", "GRO"},
    {"Hidalgo", "HID"},
    {"Jalisco", "JAL"},
    {"Mexico State", "MEX"},
    {"Michoacan", "MIC"},
    {"Morelos", "MOR"},
    {"Nayarit", "NAY"},
    {"Nuevo Leon", "NLE"},
    {"Oaxaca", "OAX"},
    {"Puebla", "PUE"},
    {"Queretaro", "QUE"},
    {"Quintana Roo", "ROO"},
    {"San Luis Potosi", "SLP"},
    {"Sinaloa", "SIN"},
    {"Sonora", "SON"},
    {"Tabasco", "TAB"},
    {"Tamaulipas", "TAM"},
    {"Tlaxcala", "TLA"},
    {"Veracruz", "VER"},
    {"Yucatan", "YUC"},
    {"Zacatecas", "ZAC"},
    {"Distrito Federal", "DIF"}
};

/* Table 14: Marine Zone Codes */
static const WxaLocationStateDesc CLI_WXA_MARINE_ZONE_NAME_MAP[] =
{
    {"North America (No state assignment)", ""},
    {"Northwestern North Atlantic", "AN"},
    {"Western North Atlantic", "AM"},
    {"Gulf of Mexico", "GM"},
    {"Lake St Clair", "LC"},
    {"Lake Erie", "LE"},
    {"Lake Huron", "LH"},
    {"Lake Michigane", "LM"},
    {"Lake Ontario", "LO"},
    {"Lake Superior", "LS"},
    {"Central Pacific including Hawai`i", "PH"},
    {"North Pacific near Alaska", "PK"},
    {"Western Pacific including Mariana", "PM"},
    {"South Central Pacific including Samoa", "PS"},
    {"Eastern North Pacific", "PZ"},
    {"Saint Lawrence River", "SL"}
};

#define CLI_WXA_STATE_DESC(_state) \
    (SXM_WXALERTS_IS_MARINE(_state) ? \
        &CLI_WXA_MARINE_ZONE_NAME_MAP[SXM_WXALERTS_STATE(_state)] : \
        &CLI_WXA_STATE_NAME_MAP[SXM_WXALERTS_STATE(_state)])

/*********************************************************************************
* This function deletes WxAlerts database from the service working directory
*
* \retval      SXM_E_OK    database removed.
* \retval      SXM_E_ERROR An error occurred while trying to delete. The
*                          operation did not complete successfully.
*
**********************************************************************************/
static int wxalerts_db_delete(void)
{
    int rc;
    char toDirectory[MAX_FILENAME_SIZE] = "";

    cli_makepath(toDirectory, MAX_FILENAME_SIZE, 'W', "wxalerts", "");

    rc = sxm_rmdir(toDirectory, SXM_PAL_RMDIR_F_RECURSIVE) == 0 ? SXM_E_OK : SXM_E_ERROR;
    return rc;
}

/*********************************************************************************
* This function copies default WxAlerts database from the baseline directory to the
* service working directory.
*
* \retval      SXM_E_OK    Default database copied.
* \retval      SXM_E_ERROR An error occurred while trying to copy. The
*                          operation did not complete successfully.
*
**********************************************************************************/
static int wxalerts_copy_default(void)
{
    int rc = SXM_E_OK;
    char fromDirectory[MAX_FILENAME_SIZE] = "";
    char toDirectory[MAX_FILENAME_SIZE] = "";

    cli_makepath(toDirectory, MAX_FILENAME_SIZE, 'W', "wxalerts", "");
    cli_baseline_makepath(fromDirectory, MAX_FILENAME_SIZE, 'W', "wxalerts", "");

    rc = copydir(toDirectory, fromDirectory);
    return rc;
}

/*********************************************************************************
* This function performs the needed steps to restore defaults settings for the
* WxAlerts service. First, all existing files are deleted, then the files with
* original default settings are copied in place of the deleted items.
*
* \retval      SXM_E_OK    Default settings restored.
* \retval      SXM_E_ERROR An error occurred while trying to restore. The
*                          operation did not complete successfully.
*
**********************************************************************************/
static int wxalerts_restore_default_db(void) {
    int rc = SXM_E_OK;

    cli_printf("Step 1: Remove current db.");
    rc = wxalerts_db_delete();

    if (rc == SXM_E_OK)
    {
        cli_printf("Step 2: Restore default db.");
        rc = wxalerts_copy_default();
    }
    else
    {
        cli_printf("Cannot remove WxAlerts db.");
    }
    return rc;
}

static void callback_wxalerts(int type, int param)
{
    cli_print_status("WXAlerts", type, param);
}

static void notification_wxalerts(ptr handle, byte state,
                                  SXMWXAlertsStateAction action, ptr userctx)
{
    cli_printf("WXAlerts: %p, %d, %d, %p,",
        handle, (int)state, (int)action, userctx);

    if (SXM_WXALERTS_IS_MARINE(state))
    {
        if (CLI_WXALERTS_MARINES_MAX <= SXM_WXALERTS_STATE(state))
        {
            cli_sdk_error("Unexpected Marine ID %d", SXM_WXALERTS_STATE(state));
        }
        else
        {
            marines[SXM_WXALERTS_STATE(state)] = CLI_WXA_ACTION_PACK(action);
        }
    }
    else
    {
        if (CLI_WXALERTS_STATES_MAX <= SXM_WXALERTS_STATE(state))
        {
            cli_sdk_error("Unexpected State ID %d", SXM_WXALERTS_STATE(state));
        }
        else
        {
            states[SXM_WXALERTS_STATE(state)] = CLI_WXA_ACTION_PACK(action);
        }
    }
}

static void wxa_cleanup_message(WxaMessageKeeper *msg)
{
    if (msg->msg)
    {
        sxe_free(msg->msg);
        msg->msg = NULL;
    }

    if (msg->alerts.items)
    {
        sxe_free(msg->alerts.items);
        msg->alerts.items = NULL;
    }

    if (msg->locations.items)
    {
        sxe_free(msg->locations.items);
        msg->locations.items = NULL;
    }
}

static void wxa_cleanup_messages(void)
{
    uint id;
    WxaMessageKeeper *msg_iter;

    for (id = 0, msg_iter = messages;
         id < CLI_ARRAY_SIZE(messages);
         ++id, ++msg_iter)
    {
        if (msg_iter->msg)
        {
            SXMWXAlertsStateAction action;
            uint *keepers;

            keepers = 
                (SXM_WXALERTS_IS_MARINE(msg_iter->msg->state)) ? marines : states;
            action = (SXMWXAlertsStateAction)
                CLI_WXA_ACTION_UPACK(keepers[SXM_WXALERTS_STATE(msg_iter->msg->state)]);
            if ((action == SXM_WXALERTS_MODIFIED) ||
                (action == SXM_WXALERTS_REMOVED))
            {
                wxa_cleanup_message(msg_iter);
            }
        }
    }
}

static WxaMessageKeeper *wxa_message_get_empty_slot(void)
{
    size_t id;
    WxaMessageKeeper *msg_iter, *result = NULL;

    for (id = 0, msg_iter = messages;
         (id < (sizeof(messages) / sizeof(messages[0]))) && !result;
         ++id, ++msg_iter)
    {
        if (!msg_iter->msg)
        {
            result = msg_iter;
        }
    }
    return result;
}

static int wxa_extract_alert_types(ptr handle, WxaMessageKeeper *msg)
{
    int rc = SXM_E_OK;

    UNUSED_VAR(handle);

    msg->alerts.count = msg->msg->alerts.count;
    msg->alerts.items = (SXMWXAlertType*)sxe_calloc(msg->alerts.count,
                                                sizeof(*msg->alerts.items));
    if (!msg->alerts.items)
    {
        rc = SXM_E_NOMEM;
        cli_sdk_error("Failed to allocate memory for alert types storage", rc);
    }
    else
    {
        size_t alert_iter;
        for (alert_iter = 0; alert_iter < msg->alerts.count; ++alert_iter)
        {
            rc =
                sxm_wxalerts_extract_alert_type(msg->msg->alerts.items[alert_iter],
                                                msg->msg->language, &msg->alerts.items[alert_iter]);
            if (rc != SXM_E_OK)
            {
                cli_sdk_error("sxm_wxalerts_extract_alert_type", rc);
            }
            else
            {
                cli_printf("\t[%d, prio: %d] %s, \"%s\"",
                    msg->alerts.items[alert_iter].code,
                    msg->alerts.items[alert_iter].priority,
                    msg->alerts.items[alert_iter].extref,
                    msg->alerts.items[alert_iter].text);
            }
        }
    }
    return rc;
}

static int wxa_extract_locations(ptr handle, WxaMessageKeeper *msg)
{
    int rc = SXM_E_OK;

    UNUSED_VAR(handle);

    msg->locations.count = msg->msg->locations.count;
    msg->locations.items = (SXMWXAlertLocation *)sxe_calloc(msg->locations.count,
                                                        sizeof(*msg->locations.items));
    if (!msg->locations.items)
    {
        rc = SXM_E_NOMEM;
        cli_sdk_error("Failed to allocate memory for alert locations storage", rc);
    }
    else
    {
        size_t loc_iter;
        for (loc_iter = 0; loc_iter < msg->locations.count; ++loc_iter)
        {
            rc =
                sxm_wxalerts_extract_location(msg->msg->locations.items[loc_iter],
                                              msg->msg->language,
                                              &msg->locations.items[loc_iter]);
            if (rc != SXM_E_OK)
            {
                cli_sdk_error("sxm_wxalerts_extract_location", rc);
            }
            else
            {
                cli_printf("\t[TYPE %d, STATE %d, LOCID %d] {%s} {%s} {%s} POINTS %d",
                    (int)msg->locations.items[loc_iter].type,
                    (int)msg->locations.items[loc_iter].state,
                    (int)msg->locations.items[loc_iter].locid,
                    msg->locations.items[loc_iter].extref,
                    msg->locations.items[loc_iter].exttype,
                    msg->locations.items[loc_iter].text,
                    (int)msg->locations.items[loc_iter].points.count);
            }
        }
    }
    return rc;
}

static int wxa_extract_message(ptr handle, SXMWXAlertObject **msg)
{
    int rc = SXM_E_OK;
    uint *keepers = (SXM_WXALERTS_IS_MARINE((*msg)->state)) ? marines : states;
    const size_t keepers_len =
        (keepers == marines) ? CLI_ARRAY_SIZE(marines) : CLI_ARRAY_SIZE(states);
    const uint action_index = SXM_WXALERTS_STATE((*msg)->state);
    SXMWXAlertsStateAction action;

    if (action_index >= keepers_len)
    {
        cli_printf("Unexpected state/marine %u", action_index);
        return SXM_E_INVAL;
    }

    action = (SXMWXAlertsStateAction)CLI_WXA_ACTION_UPACK(keepers[action_index]);

    cli_printf("Signature: %8x\nState: (%s) %d\nMessage: %s",
        (*msg)->signature,
        SXM_WXALERTS_IS_MARINE((*msg)->state) ? "*" : " ",
        SXM_WXALERTS_STATE((*msg)->state), (*msg)->text);

    // Check whether this state is needed
    if ((action == SXM_WXALERTS_MODIFIED) || (action == SXM_WXALERTS_ADDED))
    {
        WxaMessageKeeper *msg_slot;

        msg_slot = wxa_message_get_empty_slot();
        if (!msg_slot)
        {
            rc = SXM_E_NOMEM;
            cli_sdk_error("There is no more room for new messages", rc);
        }
        else
        {
            // Initialize the slot
            memset(msg_slot, 0, sizeof(*msg_slot));

            // Move the message into the keeper
            msg_slot->msg = *msg;
            *msg = NULL; // The message is being controlled by the slot

            // Fetch and print alert types associated with the message
            cli_printf("ALERT TYPES: %d", (int)msg_slot->msg->alerts.count);
            if (msg_slot->msg->alerts.count)
            {
                rc = wxa_extract_alert_types(handle, msg_slot);
                if (rc != SXM_E_OK)
                {
                    cli_sdk_error("wxa_extract_alert_types", rc);
                }
            }

            // Fetch and print locations associated with the message
            cli_printf("LOCATIONS: %d", (int)msg_slot->msg->locations.count);
            if (msg_slot->msg->locations.count)
            {
                rc = wxa_extract_locations(handle, msg_slot);
                if (rc != SXM_E_OK)
                {
                    cli_sdk_error("wxa_extract_locations", rc);
                }
            }

            // Print polygons associated with the message
            cli_printf("POLYGONS: %d", (int)msg_slot->msg->polygons.count);
            if (msg_slot->msg->polygons.count)
            {
                byte poly_iter;
                const SXMWXAlertPolygon *poly = msg_slot->msg->polygons.items;
                for (poly_iter = 0;
                     poly_iter < msg_slot->msg->polygons.count;
                     ++poly_iter, ++poly)
                {
                    cli_printf("\tPOINTS %d\n", (int)poly->points_count);
                }
            }

            if (rc != SXM_E_OK)
            {
                wxa_cleanup_message(msg_slot);
            }
        }
    }
    else
    {
        cli_printf("Message has nothing new");
    }

    return rc;
}

static const char* wxa_show_loc_type(SXMWXAlertLocationType type)
{
    const char *result = "N/A";
    switch (type)
    {
        case SXM_WXALERTS_LOC_TYPE_STATE:
            result = "STATE";
            break;
        case SXM_WXALERTS_LOC_TYPE_MARINE:
            result = "MARINE";
            break;
        case SXM_WXALERTS_LOC_TYPE_FIRE:
            result = "FIRE";
            break;
        case SXM_WXALERTS_LOC_TYPE_RIVER_GAGE:
            result = "RIVER GAGE";
            break;
    }
    return result;
}

static const char* wxa_show_language(SXMWXAlertsLang lang)
{
    const char *result = "N/A";
    switch (lang)
    {
        case SXM_WXALERTS_MSG_LANG_ENGLISH:
            result = "EN";
            break;
        case SXM_WXALERTS_MSG_LANG_FRENCH:
            result = "FR";
            break;
        case SXM_WXALERTS_MSG_LANG_SPANISH:
            result = "SP";
            break;
    }
    return result;
}

static void wxa_show_polygon(const SXMPoint *points, ushort count)
{
    ushort point_iter;
    const SXMPoint *ppoint_iter;
    char buffer[CLI_WXA_OUTPUT_BUFFER] = "\0";
    char *buffer_pos = &buffer[0];
    const char * const buffer_end = &buffer[0] + sizeof(buffer);
    int written;
#if SXM_USE_FIX
    char lat_buf[SXM_FIXED_DISPLAY_BUFFER_SIZE],
         lon_buf[SXM_FIXED_DISPLAY_BUFFER_SIZE];
#endif

    for (point_iter = 0, ppoint_iter = points;
         point_iter < count;
         ++point_iter, ++ppoint_iter)
    {
        if ((point_iter % 2) == 0)
        {
            cli_printf(buffer);
            written = sxm_snprintf(buffer_pos, (size_t)(buffer_end - buffer_pos), "\t\t");
            buffer_pos = &buffer[0];
            if (written > 0)
            {
                buffer_pos += written;
            }
        }
        written = sxm_snprintf(buffer_pos, (size_t)(buffer_end - buffer_pos),
            " [#%04d] "
#if SXM_USE_FIX
            "%9s, %9s",
#else
            "%9.4f, %9.4f",
#endif
            (int)point_iter,
#if SXM_USE_FIX
            sxm_fix_sprint(lat_buf, ppoint_iter->lat),
            sxm_fix_sprint(lon_buf, ppoint_iter->lon)
#else
            ppoint_iter->lat, ppoint_iter->lon
#endif
                );
        if (written > 0)
        {
            buffer_pos += written;
        }
    }
    if ((point_iter % 2) != 0)
    {
        cli_printf(buffer);
    }
    return;
}

static void wxa_show_message(const WxaMessageKeeper *msg_slot)
{
    const SXMWXAlertObject *msg = msg_slot->msg;
    char start_time[CLI_WXA_TIME_BUFFER_SIZE] = "N/A",
         end_time[CLI_WXA_TIME_BUFFER_SIZE] = "N/A";
    SXMTime timeinfo;
    byte iter;
    const SXMWXAlertType *alert_type;
    const SXMWXAlertLocation *loc;
    const SXMWXAlertPolygon *polygon;
    byte alert_priority = 0;

    if (msg->mask & SXM_WXALERTS_MASK_START_TIME)
    {
        sxm_time_decode(msg->start_time, &timeinfo);
        sxm_time_strftime(&start_time[0], sizeof(start_time), &timeinfo);
    }
    if (msg->mask & SXM_WXALERTS_MASK_END_TIME)
    {
        sxm_time_decode(msg->end_time, &timeinfo);
        sxm_time_strftime(&end_time[0], sizeof(end_time), &timeinfo);
    }
    if (msg->mask & SXM_WXALERTS_MASK_PRIORITY)
    {
        alert_priority = msg->priority;
    }

    cli_printf("SIGNATURE: %8x\n"
               "MASK: %08x, LANGUAGE: %s (%d)\n"
               "TIME: [%s, %s]\n"
               "TYPE: %s [%d -> {%s, %s]",
               msg->signature,
               msg->mask, wxa_show_language(msg->language),
               (int)msg->language,
               start_time, end_time,
               SXM_WXALERTS_IS_MARINE(msg->state) ? "MARINE" : "STATE",
               SXM_WXALERTS_STATE(msg->state),
               CLI_WXA_STATE_DESC(msg->state)->name,
               CLI_WXA_STATE_DESC(msg->state)->id);
    if (msg->mask & SXM_WXALERTS_MASK_PRIORITY)
    {
        cli_printf("SYSTEM PRIORITY: %d", (int)alert_priority);
    }
    else
    {
        cli_printf("SYSTEM PRIORITY: N/A");
    }

    cli_printf("ALERT TYPES: %d item(s)", (int)msg->alerts.count);
    for (iter = 0, alert_type = &msg_slot->alerts.items[0];
         iter < msg->alerts.count; ++iter, ++alert_type)
    {
        cli_printf("\t#%02d => %3d [%2d] {%s}",
            iter, (int)alert_type->code, (int)alert_type->priority,
            alert_type->extref);
        alert_priority = CLI_MAX(alert_type->priority, alert_priority);
    }
    cli_printf("MESSAGE PRIORITY: %d", (int)alert_priority);

    cli_printf("LOCATIONS (LUT): %d item(s)", (int)msg->locations.count);
    for (iter = 0, loc = &msg_slot->locations.items[0];
         iter < msg->locations.count; ++iter, ++loc)
    {
        cli_printf("\t#%02d => TYPE: %s (%d) [ST/ZM: %d, LID: %d]\n"
                   "\tREF {%s}, TYPE {%s}, TEXT {%s}\n"
                   "\tPOINTS: %d",
            iter, wxa_show_loc_type(loc->type), (int)loc->type,
            (int)loc->state, (int)loc->locid,
            loc->extref, loc->exttype, loc->text,
            (int)loc->points.count);
        wxa_show_polygon(&loc->points.items[0], loc->points.count);
    }

    cli_printf("POLYGONS: %d item(s)", (int)msg->polygons.count);
    for (iter = 0, polygon = &msg->polygons.items[0];
         iter < msg->polygons.count; ++iter, ++polygon)
    {
        cli_printf("\t#%02d => %d point(s)",
            iter, (int)polygon->points_count);
        wxa_show_polygon(&polygon->points[0], polygon->points_count);
    }
    cli_printf("MESSAGE:\n%s", msg->text);
}

static Value *help_command(CliParserDesc, int);

static Value *wxalerts_debug_command(CliParserDesc parserDesc, int si)
{
    int level = 0, rc;

    cli_parser_get_debug_level(parserDesc, si, &level);

    rc = sxm_wxalerts_set_debug(level);
    if (rc != SXM_E_OK)
    {
        cli_sdk_error("sxm_wxalerts_set_debug", rc);
    }

    CLI_RET_INT(rc);
}

static Value *wxalerts_begin_command(CliParserDesc parserDesc, int si)
{
    ptr handle;
    int rc;

    ARG_HANDLE(0, wxalerts_begin, VALUE_HANDLE_WXALERTS_REQ, handle);

    rc = sxm_wxalerts_begin(handle);
    if (rc != SXM_E_OK)
    {
        cli_sdk_error("sxm_wxalerts_begin", rc);
    }
    else
    {
        wxa_cleanup_messages();
    }

    CLI_RET_INT(rc);
}

static Value *wxalerts_end_command(CliParserDesc parserDesc, int si)
{
    ptr handle;
    int rc;

    ARG_HANDLE(0, wxalerts_end, VALUE_HANDLE_WXALERTS_REQ, handle);

    rc = sxm_wxalerts_end(handle);
    if (rc != SXM_E_OK)
    {
        cli_sdk_error("sxm_wxalerts_end", rc);
    }

    CLI_RET_INT(rc);
}

static Value *wxalerts_extract_command(CliParserDesc parserDesc, int si)
{
    ptr handle;
    SXMWXAlertObject *msg;
    int rc;

    ARG_HANDLE(0, wxalerts_extract, VALUE_HANDLE_WXALERTS_REQ, handle);

    msg = (SXMWXAlertObject *)sxe_calloc(1, sizeof(SXMWXAlertObject));
    if (!msg)
    {
        rc = SXM_E_NOMEM;
        cli_sdk_error("Failed to allocate memory for the alert message instance", rc);
    }
    else
    {
        rc = sxm_wxalerts_extract(handle, msg);
        if (rc == SXM_E_NOENT)
        {
            cli_printf("There are no more messages for extraction");
        }
        else if (rc != SXM_E_OK)
        {
            cli_sdk_error("sxm_wxalerts_extract", rc);
        }
        else
        {
            rc = wxa_extract_message(handle, &msg);
            if (rc != SXM_E_OK)
            {
                cli_sdk_error("wxa_extract_message", rc);
            }
        }
        if (msg)
        {
            sxe_free(msg);
        }
    }

    CLI_RET_INT(rc);
}

static Value *wxalerts_modify_command(CliParserDesc parserDesc, int si)
{
    ptr handle;
    SXMMBR *mbr = NULL;
    int rc;

    ARG_HANDLE(0, wxalerts_modify, VALUE_HANDLE_WXALERTS_REQ, handle);

    mbr = (SXMMBR*)cli_parser_get_object_subtype(parserDesc, si + 1,
                                                 VALUE_OBJECT_MBR);

    rc = sxm_wxalerts_modify(handle, mbr);
    if (rc != SXM_E_OK)
    {
        cli_sdk_error("sxm_wxalerts_modify", rc);
    }

    CLI_RET_INT(rc);
}

static Value *wxalerts_remove_command(CliParserDesc parserDesc, int si)
{
    ptr handle;
    int rc;

    ARG_HANDLE(0, wxalerts_remove, VALUE_HANDLE_WXALERTS_REQ, handle);

    rc = sxm_wxalerts_remove(handle);
    if (rc != SXM_E_OK)
    {
        cli_sdk_error("sxm_wxalerts_remove", rc);
    }

    CLI_RET_INT(rc);
}

static Value *wxalerts_request_command(CliParserDesc parserDesc, int si)
{
    SXMMBR *mbr;
    ptr handle;
    int rc;

    mbr = (SXMMBR*)cli_parser_get_object_subtype(parserDesc, si,
                                                 VALUE_OBJECT_MBR);
    if (!mbr)
    {
        cli_parser_error("First argument to request must be MBR");
        CLI_RET_ERROR(PARSE_E_ARG);
    }

    rc = sxm_wxalerts_request(mbr, notification_wxalerts, NULL, &handle);
    if (rc != SXM_E_OK)
    {
        cli_sdk_error("sxm_wxalerts_request", rc);
        handle = NULL;
    }

    CLI_RET_HANDLE(VALUE_HANDLE_WXALERTS_REQ, handle);
}

static Value *wxalerts_show_command(CliParserDesc parserDesc, int is)
{
    int msg_index, rc;
    const WxaMessageKeeper *msg_slot = &messages[0],
                           *msg_slot_end = &messages[CLI_WXALERTS_MESSAGE_MAX],
                           *msg_slot_to_show = NULL;

    cli_parser_get_int(parserDesc, is, &msg_index);

    while ((msg_slot < msg_slot_end) && !msg_slot_to_show)
    {
        if (msg_slot->msg)
        {
            if (!msg_index)
            {
                msg_slot_to_show = msg_slot;
            }
            else
            {
                --msg_index;
            }
        }
        // Move to the next slot
        ++msg_slot;
    }

    if (msg_slot_to_show)
    {
        wxa_show_message(msg_slot_to_show);
        rc = SXM_E_OK;
    }
    else
    {
        cli_parser_get_int(parserDesc, is, &msg_index);
        cli_printf("There is no message #%d", msg_index);
        rc = SXM_E_NOENT;
    }

    CLI_RET_INT(rc);
}

static Value *wxalerts_start_command(CliParserDesc parserDesc, int si)
{
    int rc;
    int level = 0;

    wxa_cleanup_messages();

    cli_parser_get_debug_level(parserDesc, si, &level);
    rc = sxm_wxalerts_start(callback_wxalerts, level);
    if (rc != SXM_E_OK)
    {
        cli_sdk_error("sxm_wxalerts_start", rc);
    }
    else 
    {
        cli_stoplist_push(sxm_wxalerts_stop);
    }
    CLI_RET_INT(rc);
}

static Value *wxalerts_status_command(CliParserDesc parserDesc, int si)
{
    SXMStatus status;
    int rc = sxm_wxalerts_status(&status);

    UNUSED_VAR(si);

    if (rc != SXM_E_OK)
    {
        cli_sdk_error("sxm_wxalerts_status", rc);
    }
    else
    {
        show_status(&status);
    }

    CLI_RET_INT(rc);
}

static Value *wxalerts_stop_command(CliParserDesc parserDesc, int si)
{
    int rc;

    UNUSED_VAR(si);

    wxa_cleanup_messages();

    rc = sxm_wxalerts_stop();
    if (rc != SXM_E_OK)
    {
        cli_sdk_error("sxm_wxalerts_stop", rc);
    }
    else 
    {
        cli_stoplist_remove(sxm_wxalerts_stop);
    }
    CLI_RET_INT(rc);
}

static Value *wxalerts_version_command(CliParserDesc parserDesc, int si)
{
    int rc;
    uint ver;

    UNUSED_VAR(si);

    rc = sxm_wxalerts_get_version(&ver);
    if (rc != SXM_E_OK)
    {
        cli_sdk_error("sxm_wxalerts_get_version", rc);
    }
    else
    {
        cli_printf("DB version is %d", ver);
    }
    CLI_RET_INT(rc);
}

static Value *wxalerts_restore_command(CliParserDesc parserDesc, int si)
{
    int rc = SXM_E_OK;
    SXMStatus status;
    UNUSED_VAR(si);

    // Check SDK status since the service will use makepath to gather the file
    // path and it's better to use the same method for file deletion.
    sxm_sdk_status(&status);
    if (status.service != SXM_SERVICE_OK)
    {
        cli_printf("SDK has not been initialized, thus cannot "
            "proceed with restore operation");
        rc = SXM_E_ERROR;
    }
    else
    {
        int debug_level = 0;

        // Check the status to re-run service is needed
        sxm_wxalerts_status(&status);
        if (status.service != SXM_SERVICE_STOPPED)
        {
            cli_printf("Stopping WxAlerts service");
            sxm_wxalerts_get_debug(&debug_level);
            rc = sxm_wxalerts_stop();
        }

        if (rc == SXM_E_OK)
        {
            rc = wxalerts_restore_default_db();
            if (rc == SXM_E_OK)
            {
                if (status.service == SXM_SERVICE_OK)
                {
                    cli_printf("Starting the service");
                    rc = sxm_wxalerts_start(callback_wxalerts, debug_level);
                    if (rc != SXM_E_OK)
                    {
                        cli_sdk_error("Failed to re-start WxAlerts service", rc);
                    }
                }
            }
            else
            {
                cli_sdk_error("Failed to restore default db", rc);
            }
        }
        else
        {
            cli_sdk_error("Factory Default restore failed", rc);
        }
    }

    CLI_RET_INT(rc);
}

static Prefix commands[] = {
    {"begin", wxalerts_begin_command, "[req] begin extraction"},
    {"debug", wxalerts_debug_command, "[debug]. change the debug level on the WXAlerts module"},
    {"end", wxalerts_end_command, "[req] end extraction"},
    {"extract", wxalerts_extract_command, "[req] extract next message"},
    {"help", help_command, "print this text"},
    {"modify", wxalerts_modify_command, "[req] [mbr] modify a WXAlerts request"},
    {"remove", wxalerts_remove_command, "[req] remove WXAlerts request"},
    {"request", wxalerts_request_command, "[mbr]  start a request"},
    {"restore", wxalerts_restore_command, "restore default database." },
    {"show", wxalerts_show_command, "[msg id] shows full message's information"},
    {"start", wxalerts_start_command, "[debug].  start the WXAlerts service"},
    {"status", wxalerts_status_command, "show the status of the WXAlerts module"},
    {"stop", wxalerts_stop_command, "stop the WXAlerts service"},
    {"version", wxalerts_version_command, "DB version"},
    {NULL, NULL, NULL}
};

static Value *help_command(CliParserDesc parserDesc, int si)
{
    UNUSED_VAR(parserDesc);
    UNUSED_VAR(si);

    cli_print_help(commands);
    return NULL;
}

Value *cli_wxalerts_command(CliParserDesc parserDesc, int si)
{
    return cli_parser_dispatch(parserDesc, "wxalerts", si, commands);
}

#endif /* SXM_USE_WXALERTS */
