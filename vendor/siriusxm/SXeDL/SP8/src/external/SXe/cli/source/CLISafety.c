/************************************************************************
 *                                                                      *
 *            CLI_SAFETY.C                                              *
 *            ============                                              *
 *                                                                      *
 *  Copyright 2013 Sirius XM Radio, Inc.                                *
 *  All Rights Reserved.                                                *
 *  Licensed Materials - Property of Sirius XM Radio, Inc.              *
 *                                                                      *
 *    Test Program for the SXM Safety SDK                               *
 *                                                                      *
 ************************************************************************/
#include <sxm_build.h>
#if SXM_USE_SAFETY
#include <sxm_safety.h>
#include <sxm_sdk_cli.h>

static void callback_safety(int type, int param)
{
    cli_print_status("Safety", type, param);
}

static void safety_updated(ptr req, ptr user)
{
    UNUSED_VAR(req);
    UNUSED_VAR(user);

    cli_printf("===== SAFETY COLLECTION UPDATED =====");
}

static void show_safety_location(SXMCameraObject *pObject)
{
    byte sublocIndex = 0;
    SXMSafetySublocation *pSubloc = NULL;
    const char unit = (SXM_SDK_UNIT_METRIC == cli_get_unit()) ? 'K' : 'M';
#if SXM_USE_FIX
    char sPrint1[SXM_FIXED_DISPLAY_BUFFER_SIZE], sPrint2[SXM_FIXED_DISPLAY_BUFFER_SIZE];
#endif

    cli_printf("LOCATION %5u  (Region %4u)\n"
               "=============================",
               pObject->id, pObject->region);
    // Latitude and Longitude
#if SXM_USE_FIX
    cli_printf("Coordinates: %s, %s",
               sxm_fix_sprint(sPrint1, pObject->lat), sxm_fix_sprint(sPrint2, pObject->lon));
    // Distance from sorting point
    cli_printf("Distance:    %s %c",
               sxm_fix_sprint(sPrint1, pObject->distance), unit);
#else
    cli_printf("Coordinates: %f, %f",
               pObject->lat, pObject->lon);
    // Distance from sorting point
    cli_printf("Distance:    %f %c",
               pObject->distance, unit);
#endif
    // Description
    cli_printf("Description: %s", pObject->desc);

    // Print sub-locations
    for (sublocIndex = 0;
         sublocIndex < pObject->subCount;
         sublocIndex++)
    {
        pSubloc = &pObject->sublocations[sublocIndex];

        // Sub-location ID
        cli_printf("    Sub-location %2u\n"
                   "    ---------------", sublocIndex);
        // Alert Type
        cli_printf("    Type:        %u (%s)",
                pSubloc->type, pSubloc->desc);
        // Latitude and Longitude
#if SXM_USE_FIX
        cli_printf("    Coordinates: %s, %s",
                   sxm_fix_sprint(sPrint1, pSubloc->lat), sxm_fix_sprint(sPrint2, pSubloc->lon));
        // Direction
        cli_printf("    Direction:   %u", pSubloc->direction);
        // Speed 1
        cli_printf("    Speed 1:     %s %c",
                   sxm_fix_sprint(sPrint1, pSubloc->speed1), unit);
        // Speed 2
        cli_printf("    Speed 2:     %s %c",
                   sxm_fix_sprint(sPrint1, pSubloc->speed2), unit);
#else
        cli_printf("    Coordinates: %f, %f",
                   pSubloc->lat, pSubloc->lon);
        // Direction
        cli_printf("    Direction:   %u", pSubloc->direction);
        // Speed 1
        cli_printf("    Speed 1:     %f %c",
                   pSubloc->speed1, unit);
        // Speed 2
        cli_printf("    Speed 2:     %f %c",
                   pSubloc->speed2, unit);
#endif
    }
}

static Value *help_command(CliParserDesc, int);

static Value *safety_debug_command(CliParserDesc parserDesc, int si)
{
    int rc;

    ARG_DEBUG_LEVEL(0, safety_debug, rc);

    rc = sxm_safety_set_debug(rc);
    if (rc != SXM_E_OK)
    {
        cli_sdk_error("sxm_safety_set_debug", rc);
    }

    CLI_RET_INT(rc);
}

static Value *safety_start_command(CliParserDesc parserDesc, int si)
{
    int rc;
    int level = 0;

    cli_parser_get_debug_level(parserDesc, si, &level);

    rc = sxm_safety_start(callback_safety, level);
    if (SXM_E_OK != rc)
    {
        cli_sdk_error("sxm_safety_start", rc);
    }
    else
    {
        cli_stoplist_push(sxm_safety_stop);
    }

    CLI_RET_INT(rc);
}

static Value *safety_status_command(CliParserDesc parserDesc, int si)
{
    int rc;
    SXMStatus status;

    UNUSED_VAR(si);

    rc = sxm_safety_status(&status);
    if (SXM_E_OK == rc)
    {
        show_status(&status);
    }
    else
    {
        cli_sdk_error("sxm_safety_status", rc);
    }

    CLI_RET_INT(rc);
}

static Value *safety_stop_command(CliParserDesc parserDesc, int si)
{
    int rc;

    UNUSED_VAR(si);

    rc = sxm_safety_stop();
    if (SXM_E_OK != rc)
    {
        cli_sdk_error("sxm_safety_stop", rc);
    }
    else
    {
        cli_stoplist_remove(sxm_safety_stop);
    }

    CLI_RET_INT(rc);
}

static Value *safety_request_command(CliParserDesc parserDesc, int si)
{
    SXMMBR *mbr = NULL;
    SXMPoint *point = NULL;
    ptr reqHandle;
    int rc;

    mbr = (SXMMBR *)cli_parser_get_object_subtype(parserDesc, si,
                                                  VALUE_OBJECT_MBR);
    if (!mbr)
    {
        cli_parser_error("First argument to request must be MBR");
        CLI_RET_ERROR(PARSE_E_ARG);
    }

    point = (SXMPoint *)cli_parser_get_object_subtype(parserDesc, si + 1,
                                                      VALUE_OBJECT_POINT);

    rc = sxm_safety_request(mbr, point, safety_updated, NULL, &reqHandle);
    if (SXM_E_OK != rc)
    {
        cli_sdk_error("sxm_safety_request", rc);
        reqHandle = NULL;
    }

    CLI_RET_HANDLE(VALUE_HANDLE_SAFETY_REQ, reqHandle);
}

static Value *safety_modify_command(CliParserDesc parserDesc, int si)
{
    ptr handle;
    SXMMBR *mbr = NULL;
    SXMPoint *point = NULL;
    int rc;

    ARG_HANDLE(0, safety_modify, VALUE_HANDLE_SAFETY_REQ, handle);

    mbr = (SXMMBR *)cli_parser_get_object_subtype(parserDesc, si + 1,
                                                  VALUE_OBJECT_MBR);

    point = (SXMPoint *)cli_parser_get_object_subtype(parserDesc, si + 2,
                                                      VALUE_OBJECT_POINT);

    rc = sxm_safety_modify(handle, mbr, point);
    if (SXM_E_OK != rc)
    {
        cli_sdk_error("sxm_safety_modify", rc);
    }

    CLI_RET_INT(rc);
}

static Value *safety_remove_command(CliParserDesc parserDesc, int si)
{
    ptr handle;
    int rc;

    ARG_HANDLE(0, safety_remove, VALUE_HANDLE_SAFETY_REQ, handle);

    rc = sxm_safety_remove(handle);
    if (SXM_E_OK != rc)
    {
        cli_sdk_error("sxm_safety_remove", rc);
    }

    CLI_RET_INT(rc);
}

static Value *safety_begin_command(CliParserDesc parserDesc, int si)
{
    ptr handle;
    SXMPoint *point = NULL;
    int rc;

    ARG_HANDLE(0, safety_begin, VALUE_HANDLE_SAFETY_REQ, handle);

    point = (SXMPoint *)cli_parser_get_object_subtype(parserDesc, si + 1,
                                                      VALUE_OBJECT_POINT);

    rc = sxm_safety_begin(handle, point);
    if (SXM_E_OK != rc)
    {
        cli_sdk_error("sxm_safety_begin", rc);
    }

    CLI_RET_INT(rc);
}

static Value *safety_extract_command(CliParserDesc parserDesc, int si)
{
    SXMCameraObject object;
    ptr handle;
    int rc;

    ARG_HANDLE(0, safety_extract, VALUE_HANDLE_SAFETY_REQ, handle);

    rc = sxm_safety_extract_camera(handle, &object);
    if  (SXM_E_OK == rc)
    {
        show_safety_location(&object);
    }
    else if (SXM_E_NOENT == rc)
    {
        cli_printf("No more locations available");
    }
    else
    {
        cli_sdk_error("sxm_safety_extract_camera", rc);
    }

    CLI_RET_INT(rc);
}

static Value *safety_end_command(CliParserDesc parserDesc, int si)
{
    ptr handle;
    int rc;

    ARG_HANDLE(0, safety_end, VALUE_HANDLE_SAFETY_REQ, handle);

    rc = sxm_safety_end(handle);
    if (SXM_E_OK != rc)
    {
        cli_sdk_error("sxm_safety_end", rc);
    }

    CLI_RET_INT(rc);
}

static Value *safety_version_command(CliParserDesc parserDesc, int si)
{
    int rc;
    ushort version;

    UNUSED_VAR(si);

    rc = sxm_safety_get_version(&version);
    if (SXM_E_OK != rc)
    {
        cli_sdk_error("sxm_safety_get_version", rc);
    }
    else
    {
        cli_printf("DB version: %u", version);
    }

    CLI_RET_INT(rc);
}

#if 0
static Value *safety_drivetest_command(CliParserDesc parserDesc, int si)
{
    int speed = 60; //mph
    int level = 0;
    int time = 60; //mins
    int period = 60;
    float radius = 50.0; //miles
    int rc;
    SXMMBR mbr;
    SXMPoint point;
    SXMPoint curr;
    ptr rv;

    if (cli_parser_get_int(parserDesc, si, &speed) == 0)
    {
        cli_printf("Speed parameter is not specified or incorrect."
                   " %d mph is used by default", speed);
    }

    if (cli_parser_get_int(parserDesc, si+1, &time) == 0)
    {
        cli_printf("Time parameter is not specified or incorrect."
                   " %d mins is used by default", time);
    }
    time = time*60; //secs

    cli_parser_get_int(parserDesc, si+2, &level);

    if (speed <= 30)
    {
        period = 30;
    }

    rc = sxm_safety_start(callback_safety, level);
    if (SXM_E_OK != rc)
    {
        cli_sdk_error("sxm_safety_start", rc);
        CLI_RET_INT(rc);
    }
    sleep(5);
    cli_printf("===================== SAFETY DRIVE TEST IS STARTED ==================");

    point.lat =  40.6494528f;
    point.lon = -74.1359731f;
    curr = point;
    sxm_mbr_about(&mbr, &point, radius);

    rc = sxm_safety_request(&mbr, &point, safety_updated, NULL, &rv);
    if (SXM_E_OK != rc)
    {
        cli_sdk_error("sxm_safety_request", rc);
        CLI_RET_INT(rc);
    }
    sleep(10);

    while (time >= 0)
    {
        cli_printf("\n========================================================");
        cli_printf("Time %d: === Moved to [%f, %f]", time, curr.lat, curr.lon);
        cli_printf("========================================================\n");

        if (update)
        {
            update = 0;
            rc = sxm_safety_begin(rv, NULL);
            if  (SXM_E_OK != rc)
            {
                cli_sdk_error("sxm_safety_begin", rc);
            }

            extract_safety_locations(rv);

            rc = sxm_safety_end(rv);
            if (SXM_E_OK != rc)
            {
                cli_sdk_error("sxm_safety_end", rc);
            }
        }

        sleep(period);
        time = time - period;

        curr.lon = curr.lon - (speed/60.0f*0.72f*0.02f);
        curr.lat = curr.lat - (speed/60.0f*0.72f*0.02f);

        sxm_mbr_about(&mbr, &curr, radius);

        rc = sxm_safety_modify(rv, &mbr, &curr);
        if (SXM_E_OK != rc)
        {
            cli_sdk_error("sxm_safety_modify", rc);
        }
    }

    rc = sxm_safety_remove(rv);
    if (SXM_E_OK != rc)
    {
        cli_sdk_error("sxm_safety_remove", rc);
    }

    rc = sxm_safety_stop();
    if  (SXM_E_OK != rc)
    {
        cli_sdk_error("sxm_safety_stop", rc);
    }

    cli_printf("===================== SAFETY DRIVE TEST IS FINISHED SUCCESSFULLY ==================");
    CLI_RET_INT(SXM_E_OK);
}
#endif

static Prefix commands[] = {
    {"help",    help_command,               "                       print this text"},
    {"start",   safety_start_command,       "[debug]                start the Safety service"},
    {"status",  safety_status_command,      "                       show the status of the Safety module"},
    {"stop",    safety_stop_command,        "                       stop the Safety service"},
    {"request", safety_request_command,     "[mbr] <point>          start a Safety request"},
    {"modify",  safety_modify_command,      "[req] <mbr> <point>    modify a Safety request"},
    {"remove",  safety_remove_command,      "[req]                  remove a request"},
    {"begin",   safety_begin_command,       "[req] <point>          start an extraction"},
    {"extract", safety_extract_command,     "[req]                  extract and display a Safety location"},
    {"end",     safety_end_command,         "[req]                  end an extraction"},
    {"debug",   safety_debug_command,       "[debug]                change the debug level on the Safety module"},
    {"version", safety_version_command,     "                       print DB version"},
    {NULL, NULL, NULL}
};

static Value *help_command(CliParserDesc parserDesc, int si)
{
    UNUSED_VAR(parserDesc);
    UNUSED_VAR(si);

    cli_print_help(commands);
    return NULL;
}

Value *cli_safety_command(CliParserDesc parserDesc, int si)
{
    return cli_parser_dispatch(parserDesc, "safety", si, commands);
}

#endif // #if SXM_USE_SAFETY
