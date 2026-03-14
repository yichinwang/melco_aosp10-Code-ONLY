/************************************************************************
 *
 *            CLI_FUEL.C
 *            ==========
 *
 *                                 Copyright 2013 Sirius XM Radio, Inc. 
 *                                                 All Rights Reserved. 
 *               Licensed Materials - Property of Sirius XM Radio, Inc. 
 *
 *    Test Program for the SXM Fuel SDK
 *
 ************************************************************************/
#include <sxm_build.h>

#if SXM_USE_FUEL
#include <sxm_fuel.h>
#include "sxm_sdk_cli.h"

static int update = 0;
static SXMFuelStation stored[16];
static int extract_index = 0;

#define CLI_FUEL_MAX_SUPPORTED_PPOI (512)
#define CLI_FUEL_STORAGE_SIZE \
    ((SXM_PPOI_MAX > CLI_FUEL_MAX_SUPPORTED_PPOI) ? \
CLI_FUEL_MAX_SUPPORTED_PPOI : SXM_PPOI_MAX)

extern int fuel_main(int, char *[]);
extern int fuel_sob_main(int, char *[]);

static PPOISpec ppois[CLI_FUEL_STORAGE_SIZE];
static uint ppois_count = 0;

static char *amen_field = "UABN";

/*******************************************************************************
 *
 * Function    :  callback_fuel
 *
 * Description :  
 *
 * Parameters  :
 *
 * Returns     :  
 *
 * Note        :
 *
 ********************************************************************************/
static void callback_fuel(int type, int param) {
    cli_print_status("Fuel", type, param);
}

/*******************************************************************************
 *
 * Function    :  fuel_updated
 *
 * Description :  
 *
 * Parameters  :
 *
 * Returns     :  
 *
 * Note        :
 *
 ********************************************************************************/
static void fuel_updated(ptr req, ptr user) {

    UNUSED_VAR(req);
    UNUSED_VAR(user);

    cli_printf("Fuel collection updated");
    update = 1;
}

/*******************************************************************************
 *
 * Function    :  fuel_ppoi_updated
 *
 * Description :  
 *
 * Parameters  :

 *
 * Returns     :  
 *
 * Note        :
 *
 ********************************************************************************/
static void fuel_ppoi_updated(ptr user, byte flags) {

    cli_printf("Fuel PPOI collection updated [user: %p, flags: %0x]", user, (int)flags);
}

/*******************************************************************************
 *
 * Function    :  show_station
 *
 * Description :  
 *
 * Parameters  :
 *
 * Returns     :  
 *
 * Note        :
 *
 ********************************************************************************/
static void show_station(SXMFuelStation *st) {
    char type[32];
    char ctemp[128];
#if SXM_USE_FIX
    char sPrint1[SXM_FIXED_DISPLAY_BUFFER_SIZE], sPrint2[SXM_FIXED_DISPLAY_BUFFER_SIZE], sPrint3[SXM_FIXED_DISPLAY_BUFFER_SIZE];
#endif
    int i;

    ctemp[0] = '\0';
    cli_prints(ctemp, "Fuel Station Number %d in Region %d", st->id & 0xFFFF, st->id >> 16);
#if SXM_USE_FIX
    cli_prints(ctemp, "    [%s, %s] (%s miles)", 
                            sxm_fix_sprint(sPrint1, st->lon), 
                            sxm_fix_sprint(sPrint2, st->lat), 
                            sxm_fix_sprint(sPrint3, st->distance));
#else
    cli_prints(ctemp, "    [%f, %f] (%f miles)", st->lon, st->lat, st->distance);
#endif
    cli_puts(ctemp);
    cli_printf("    Brand: %s", st->brand);
    cli_printf("        %s", st->name);
    cli_printf("        %s", st->address);
    cli_printf("        %s, %s %s", st->city, st->state, st->zip);
    cli_printf("        %s", st->phone);

    // prices for ALL supported fuel types are not necessarily known
    for  (i = 0; i < SXM_FUEL_MAX_TYPE; i++)
    {
        // if price is known for this fuel type
        if  (st->prices[i].known == TRUE)
        {
            cli_printf("    Type %d (%s).  Age %d   Price %s", 
                i, 
                sxm_fuel_string_type(type, i), 
                st->prices[i].age, 
                st->prices[i].priceprint);
        }
        else
        {
            // price is not known for this fuel type
            cli_printf("    Type %d (%s).  Age %s   Price %s", 
                i, 
                sxm_fuel_string_type(type, i), 
                "N/A", 
                st->prices[i].priceprint);
        }
    }

    ctemp[0] = '\0';
    //  interpret the amenity field in the correct order
    cli_prints(ctemp, "    Amen: %08x = ", st->amen);
    for  (i = 30; i >= 0; i -= 2)
        cli_prints(ctemp, "%c", amen_field[(st->amen >> i) & 3]);
    cli_puts(ctemp);
    cli_printf("    Version: %d", st->version);
}

/*******************************************************************************
 *
 * Function    :  help_command
 *
 * Description :  
 *
 * Parameters  :
 *
 * Returns     :  
 *
 * Note        :
 *
 ********************************************************************************/
static Value *help_command(CliParserDesc, int);

/*******************************************************************************
 *
 * Function    :  fuel_begin_command
 *
 * Description :  
 *
 * Parameters  :
 *
 * Returns     :  
 *
 * Note        :
 *
 ********************************************************************************/
static Value *fuel_begin_command(CliParserDesc parserDesc, int si) {
    ptr handle;
    int rc;
    SXMPoint *point = NULL;

    ARG_HANDLE(0, fuel_begin, VALUE_HANDLE_FUEL_REQ, handle);

    point = (SXMPoint *)cli_parser_get_object_subtype(parserDesc, si + 1,
                                                      VALUE_OBJECT_POINT);

    extract_index = 0;

    if ((rc = sxm_fuel_begin(handle, point)) != 0)
        cli_sdk_error("sxm_fuel_begin", rc);

    CLI_RET_INT(rc);
}

/*******************************************************************************
 *
 * Function    :  fuel_brands_list_command
 *
 * Description :
 *
 * Parameters  :
 *
 * Returns     :
 *
 * Note        :
 *
 ********************************************************************************/
static Value *fuel_brands_list_command(CliParserDesc parserDesc, int si) {
    int rc;
    SXMFuelBrands brNames[1024];
    size_t count = 0, i;

    UNUSED_VAR(si);

    if ((rc = sxm_fuel_get_brands_list(&brNames[0], 1024, &count)) != SXM_E_OK) {
        cli_sdk_error("sxm_fuel_begin", rc);
    }
    else {
        for (i = 0; i < count; i++) {
            cli_printf("[%02d]\t%s", i, brNames[i].text);
        }
    }

    CLI_RET_INT(rc);
}

/*******************************************************************************
 *
 * Function    :  fuel_closest_command
 *
 * Description :  
 *
 * Parameters  :
 *
 * Returns     :  
 *
 * Note        :
 *
 ********************************************************************************/
static Value *fuel_closest_command(CliParserDesc parserDesc, int si) {
    int rc;
    SXMPoint *point;
    SXMFLOAT dist;

    point = (SXMPoint *)cli_parser_get_object_subtype(parserDesc, si,
                                                      VALUE_OBJECT_POINT);

    if ((rc = sxm_fuel_point_closest(point, &dist)) != SXM_E_OK)
    {
        cli_sdk_error("sxm_fuel_point_closest", rc);
    }
    else
    {
#if SXM_USE_FIX == 1
        char buffer[SXM_FIXED_DISPLAY_BUFFER_SIZE];
        cli_printf("Distance: %s\n", sxm_fix_sprint(buffer, (fix)dist));
#else
        cli_printf("Distance: %f\n", dist);
#endif
    }

    CLI_RET_INT(rc);
}

/*******************************************************************************
 *
 * Function    :  fuel_debug_command
 *
 * Description :  
 *
 * Parameters  :
 *
 * Returns     :  
 *
 * Note        :
 *
 ********************************************************************************/
static Value *fuel_debug_command(CliParserDesc parserDesc, int si) {
    int rc = 0;

    cli_parser_get_debug_level(parserDesc, si, &rc);

    rc = sxm_fuel_set_debug(rc);
    if (rc != SXM_E_OK)
        cli_sdk_error("sxm_fuel_set_debug", rc);

    CLI_RET_INT(rc);
}

/*******************************************************************************
 *
 * Function    :  fuel_demo_command
 *
 * Description :  
 *
 * Parameters  :
 *
 * Returns     :  
 *
 * Note        :
 *
 ********************************************************************************/
static Value *fuel_demo_command(CliParserDesc parserDesc, int si) {
    UNUSED_VAR(si);

    CLI_RET_INT(fuel_main(0, NULL));
}

/*******************************************************************************
 *
 * Function    :  fuel_end_command
 *
 * Description :  
 *
 * Parameters  :
 *
 * Returns     :  
 *
 * Note        :
 *
 ********************************************************************************/
static Value *fuel_end_command(CliParserDesc parserDesc, int si) {
    ptr handle;
    int rc;

    ARG_HANDLE(0, fuel_end, VALUE_HANDLE_FUEL_REQ, handle);

    if ((rc = sxm_fuel_end(handle)) != SXM_E_OK)
        cli_sdk_error("sxm_fuel_end", rc);

    CLI_RET_INT(rc);
}

/*******************************************************************************
 *
 * Function    :  fuel_extract_command
 *
 * Description :  
 *
 * Parameters  :
 *
 * Returns     :  
 *
 * Note        :
 *
 ********************************************************************************/
static Value *fuel_extract_command(CliParserDesc parserDesc, int si) {
    SXMFuelStation st;
    ptr handle;
    int rc;

    ARG_HANDLE(0, fuel_extract, VALUE_HANDLE_FUEL_REQ, handle);

    if  ((rc = sxm_fuel_extract_station(handle, &st)) == SXM_E_OK) {
        show_station(&st);
        if  (extract_index < 16)
            memcpy(&stored[extract_index], &st, sizeof(SXMFuelStation));
    } else 
        cli_printf("No more stations in the list");

    extract_index++;
    CLI_RET_INT(rc);
}

/*******************************************************************************
 *
 * Function    :  fuel_furthest_command
 *
 * Description :  
 *
 * Parameters  :
 *
 * Returns     :  
 *
 * Note        :
 *
 ********************************************************************************/
static Value *fuel_furthest_command(CliParserDesc parserDesc, int si) {
    int rc;
    SXMPoint *point;
    SXMFLOAT dist;

    point = (SXMPoint *)cli_parser_get_object_subtype(parserDesc, si,
                                                      VALUE_OBJECT_POINT);

    if ((rc = sxm_fuel_point_furthest(point, &dist)) != SXM_E_OK)
    {
        cli_sdk_error("fuel_furthest_command", rc);
    }
    else
    {
#if SXM_USE_FIX == 1
        char buffer[SXM_FIXED_DISPLAY_BUFFER_SIZE];
        cli_printf("Distance: %s\n", sxm_fix_sprint(buffer, (fix)dist));
#else
        cli_printf("Distance: %f\n", dist);
#endif
    }

    CLI_RET_INT(rc);
}

/*******************************************************************************
 *
 * Function    :  fuel_mbr_command
 *
 * Description :  
 *
 * Parameters  :

 *
 * Returns     :  
 *
 * Note        :
 *
 ********************************************************************************/
static Value *fuel_mbr_command(CliParserDesc parserDesc, int si) {
    int rc;
    ptr handle;
    SXMMBR mbr;

    ARG_HANDLE(0, fuel_get_mbr, VALUE_HANDLE_FUEL_REQ, handle);

    rc = sxm_fuel_get_mbr(handle, &mbr);
    if (rc == SXM_E_OK) {
        SXMMBR *p = HEAPNEW(SXMMBR);
        *p = mbr;
        CLI_RET_OBJECT(VALUE_OBJECT_MBR, p);
    }
    else {
        cli_sdk_error("sxm_fuel_get_mbr", rc);
        CLI_RET_ERROR(rc);
    }
}

/*******************************************************************************
 *
 * Function    :  fuel_modify_command
 *
 * Description :  
 *
 * Parameters  :
 *
 * Returns     :  
 *
 * Note        :
 *
 ********************************************************************************/
static Value *fuel_modify_command(CliParserDesc parserDesc, int si) {
    SXMMBR *mbr = NULL;
    SXMPoint *point = NULL;
    ptr handle;
    int rc;

    ARG_HANDLE(0, fuel_modify, VALUE_HANDLE_FUEL_REQ, handle);

    mbr = (SXMMBR *)cli_parser_get_object_subtype(parserDesc, si + 1,
                                                  VALUE_OBJECT_MBR);

    point = (SXMPoint *)cli_parser_get_object_subtype(parserDesc, si + 2,
                                                      VALUE_OBJECT_POINT);

    if ((rc = sxm_fuel_modify(handle, mbr, point)) != 0)
        cli_sdk_error("sxm_fuel_modify", rc);

    CLI_RET_INT(rc);
}

/*******************************************************************************
 *
 * Function    :  fuel_poi_begin_command
 *
 * Description :  
 *
 * Parameters  :

 *
 * Returns     :  
 *
 * Note        :
 *
 ********************************************************************************/
static Value *fuel_poi_begin_command(CliParserDesc parserDesc, int si) {
    int rc, idx;
    ushort filter = 0;
    const SXMMBR *mbr;

    mbr = (const SXMMBR *)cli_parser_get_object_subtype(parserDesc, si, VALUE_OBJECT_MBR);
    idx = mbr ? 1 : 0; // Init the start idx of command line options

    do  {
        ushort val;
        int param = 0;
        const char *opt = cli_parser_get_string(parserDesc, si + idx);
        if (!opt) {
            rc = cli_parser_get_int(parserDesc, si + idx, &param);
            val = (ushort)param;
        }
        else {
            rc = !0;
            if (strequ("/ppoi", opt))
                val = SXM_LOCATION_IS_IN_PPOIS;
            else if (strequ("/col", opt))
                val = SXM_LOCATION_IS_IN_COLLECTION;
            else if (strequ("/ext", opt))
                val = SXM_LOCATION_IS_IN_EXTRACTION;
            else {
                cli_printf("Unknown option %s", opt);
                val = 0;
                rc = 0;
            }
        }
        if (rc) {
            filter |= val;
            ++idx;
        }
    } while (rc != 0);
    
    if  ((rc = sxm_fuel_poi_begin(mbr, filter)) != SXM_E_OK) {
        cli_sdk_error("sxm_fuel_poi_begin", rc);
    }

    CLI_RET_INT(rc);
}

/*******************************************************************************
 *
 * Function    :  fuel_poi_end_command
 *
 * Description :  
 *
 * Parameters  :

 *
 * Returns     :  
 *
 * Note        :
 *
 ********************************************************************************/
static Value *fuel_poi_end_command(CliParserDesc parserDesc, int si) {
    int rc;
    UNUSED_VAR(si);

    if ((rc = sxm_fuel_poi_end()) != SXM_E_OK)
        cli_sdk_error("sxm_fuel_end", rc);
    CLI_RET_INT(rc);
}

/*******************************************************************************
 *
 * Function    :  fuel_poi_extract_command
 *
 * Description :  
 *
 * Parameters  :

 *
 * Returns     :  
 *
 * Note        :
 *
 ********************************************************************************/
static Value *fuel_poi_extract_command(CliParserDesc parserDesc, int si) {
    SXMFuelStation st;
    int rc;
    UNUSED_VAR(si);

    if  ((rc = sxm_fuel_poi_extract_station(&st)) == SXM_E_OK) {
        show_station(&st);
    } else 
        cli_printf("No more locations in the list");
    CLI_RET_INT(rc);
}

/*******************************************************************************
 *
 * Function    :  fuel_ppoi_remove_command
 *
 * Description :  
 *
 * Parameters  :

 *
 * Returns     :  
 *
 * Note        :
 *
 ********************************************************************************/
static Value *fuel_ppoi_remove_command(CliParserDesc parserDesc, int si) {
    int rc;
    UNUSED_VAR(si);

    if ((rc = sxm_fuel_set_ppoi_list(0, NULL, NULL, NULL)) == SXM_E_OK)
    {
        cli_printf("PPOI list has been removed");
    }
    else
    {
        cli_sdk_error("sxm_fuel_set_ppoi_list", rc);
    }
    CLI_RET_INT(rc);
}

/*******************************************************************************
 *
 * Function    :  fuel_ppoi_set_command
 *
 * Description :  
 *
 * Parameters  :

 *
 * Returns     :  
 *
 * Note        :
 *
 ********************************************************************************/
static Value *fuel_ppoi_set_command(CliParserDesc parserDesc, int si) {
    int rc = SXM_E_OK, ret;

    ppois_count = 0;

    while ((ppois_count < CLI_ARRAY_SIZE(ppois)) &&
           cli_parser_get_int(parserDesc, si + (int)ppois_count * 2, &ret) != 0)
    {
        ppois[ppois_count].ppoi_id = (uint)ret;
        if (cli_parser_get_int(parserDesc, si + (int)ppois_count * 2 + 1, &ret) == 0)
        {
            rc = PARSE_E_ARG;
            break;
        }
        ppois[ppois_count].type_flags = (byte)ret;
        ++ppois_count;
    }

    if (rc == SXM_E_OK)
    {
        rc =  sxm_fuel_set_ppoi_list(ppois_count, &ppois[0], fuel_ppoi_updated, NULL);
        if (rc == SXM_E_OK)
        {
            cli_printf("PPOI list of %u items has been set", ppois_count);
        }
    }
    if (rc != SXM_E_OK)
    {
        cli_sdk_error("sxm_fuel_set_ppoi_list", rc);
    }
    CLI_RET_INT(rc);
}

/*******************************************************************************
 *
 * Function    :  fuel_remove_command
 *
 * Description :  
 *
 * Parameters  :
 *
 * Returns     :  
 *
 * Note        :
 *
 ********************************************************************************/
static Value *fuel_remove_command(CliParserDesc parserDesc, int si) {
    ptr handle;
    int rc;

    ARG_HANDLE(0, fuel_remove, VALUE_HANDLE_FUEL_REQ, handle);

    if ((rc = sxm_fuel_remove(handle)) != SXM_E_OK)
        cli_sdk_error("sxm_fuel_remove", rc);

    CLI_RET_INT(rc);
}

/*******************************************************************************
 *
 * Function    :  fuel_request_command
 *
 * Description :  
 *
 * Parameters  :
 *
 * Returns     :  
 *
 * Note        :
 *
 ********************************************************************************/
static Value *fuel_request_command(CliParserDesc parserDesc, int si) {
    SXMMBR *mbr = NULL;
    SXMPoint *point = NULL;
    ptr rv;
    int rc;

    mbr = (SXMMBR *)cli_parser_get_object_subtype(parserDesc, si,
                                                  VALUE_OBJECT_MBR);
    if (!mbr)
    {
        cli_parser_error("First argument to request must be MBR");
        CLI_RET_ERROR(PARSE_E_ARG);
    }

    point = (SXMPoint *)cli_parser_get_object_subtype(parserDesc, si+1,
                                                      VALUE_OBJECT_POINT);

    if ((rc = sxm_fuel_request(mbr, point, fuel_updated, NULL, &rv)) != 0)
    {
        cli_sdk_error("sxm_fuel_request", rc);
        rv = NULL;
    }

    CLI_RET_HANDLE(VALUE_HANDLE_FUEL_REQ, rv);
}

/*******************************************************************************
 *
 * Function    :  fuel_show_command
 *
 * Description :  
 *
 * Parameters  :
 *
 * Returns     :  
 *
 * Note        :
 *
 ********************************************************************************/
static Value *fuel_show_command(CliParserDesc parserDesc, int si) {
    int index = 0;

    cli_parser_get_int(parserDesc, si, &index);
    if  (index < 0 || index > 16)
    {
        cli_parser_error("fuel_show: invalid index");
        CLI_RET_ERROR(PARSE_E_ARG);
    }

    show_station(&stored[index]);
    CLI_RET_INT(0);
}

/*******************************************************************************
 *
 * Function    :  fuel_sob_command
 *
 * Description :  
 *
 * Parameters  :
 *
 * Returns     :  
 *
 * Note        :
 *
 ********************************************************************************/
static Value *fuel_sob_command(CliParserDesc parserDesc, int si) {
    UNUSED_VAR(si);

    CLI_RET_INT(fuel_sob_main(0, NULL));
}

/*******************************************************************************
 *
 * Function    :  fuel_start_command
 *
 * Description :  
 *
 * Parameters  :
 *
 * Returns     :  
 *
 * Note        :
 *
 ********************************************************************************/
static Value *fuel_start_command(CliParserDesc parserDesc, int si) {
    int rc;
    int level = 0;

    cli_parser_get_debug_level(parserDesc, si, &level);
    if ((rc = sxm_fuel_start(callback_fuel, level)) != SXM_E_OK)
        cli_sdk_error("sxm_fuel_start", rc);
    else
        cli_stoplist_push(sxm_fuel_stop);
    CLI_RET_INT(rc);
}

/*******************************************************************************
 *
 * Function    :  fuel_status_command
 *
 * Description :  
 *
 * Parameters  :
 *
 * Returns     :  
 *
 * Note        :
 *
 ********************************************************************************/
static Value *fuel_status_command(CliParserDesc parserDesc, int si) {

    SXMStatus status;
    int rc = sxm_fuel_status(&status);

    UNUSED_VAR(si);

    if (rc != SXM_E_OK)
    {
        cli_sdk_error("sxm_fuel_status", rc);
    }
    else
    {
        show_status(&status);
    }

    CLI_RET_INT(rc);
}

/*******************************************************************************
 *
 * Function    :  fuel_stop_command
 *
 * Description :  
 *
 * Parameters  :
 *
 * Returns     :  
 *
 * Note        :
 *
 ********************************************************************************/
static Value *fuel_stop_command(CliParserDesc parserDesc, int si) {
    int rc;

    UNUSED_VAR(si);

    if  ((rc = sxm_fuel_stop()) != SXM_E_OK)
        cli_sdk_error("sxm_fuel_stop", rc);
    else {
        cli_printf("Fuel Service is now stopped");
        cli_stoplist_remove(sxm_fuel_stop);
    }
    CLI_RET_INT(rc);
}

/*******************************************************************************
 *
 * Function    :  fuel_wait_command
 *
 * Description :  
 *
 * Parameters  :
 *
 * Returns     :  
 *
 * Note        :
 *
 ********************************************************************************/
static Value *fuel_wait_command(CliParserDesc parserDesc, int si) {

    UNUSED_VAR(si);

    while (update == 0)
        sxm_sleep(1);
    update = 0;
    CLI_RET_INT(0);
}

/*******************************************************************************
 *
 * Function    :  extract_fuel_stations
 *
 * Description :  
 *
 * Parameters  :
 *
 * Returns     :  
 *
 * Note        :
 *
 ********************************************************************************/
static void extract_fuel_stations(ptr rv) {
    SXMFuelStation st;
    int i;

    for  (i = 0; i < 20; i++)
    {
        if  (sxm_fuel_extract_station(rv, &st) == SXM_E_OK)
            show_station(&st);
        else {
            cli_printf("No more stations in the list");
            break;
        }
    }
}

/*******************************************************************************
 *
 * Function    :  fuel_drivetest_command
 *
 * Description :  
 *
 * Parameters  :
 *
 * Returns     :  
 *
 * Note        :
 *
 ********************************************************************************/
static Value *fuel_drivetest_command(CliParserDesc parserDesc, int si) {
    int speed = 60; //mph
    int level = 0;
    int time = 60; //mins
    int period = 60;
    SXMFLOAT radius; //miles
    int rc;
    SXMMBR mbr;
    SXMPoint point;
    SXMPoint curr;
    ptr rv;
// need some variables for displaying floating point numbers as strings for fixpoint processors
#if SXM_USE_FIX
    char sPrint1[SXM_FIXED_DISPLAY_BUFFER_SIZE], sPrint2[SXM_FIXED_DISPLAY_BUFFER_SIZE];
    SXMFLOAT temp;
#endif

#if SXM_USE_FIX
    radius = sxm_fix_real(50, 0);
#else
    radius = 50.0;
#endif

    if (cli_parser_get_int(parserDesc, si, &speed) == 0) {
        cli_printf("Speed parameter is not specified or incorrect. %d mph is used by default", speed);
    }

    if (cli_parser_get_int(parserDesc, si+1, &time) == 0) {
        cli_printf("Time parameter is not specified or incorrect. %d mins is used by default", time);
    }
    time = time*60; //secs

    cli_parser_get_int(parserDesc, si+2, &level);

    if (speed <= 30)
        period = 30;

    if ((rc = sxm_fuel_start(callback_fuel, level)) != SXM_E_OK) {
        cli_sdk_error("sxm_fuel_start", rc);
        CLI_RET_INT(rc);
    }
    sxm_sleep(5);
    cli_printf("===================== FUEL DRIVE TEST IS STARTED ==================");

#if SXM_USE_FIX
    point.lat =  sxm_fix_real(40, 64945);
    point.lon = sxm_fix_real(-74, 13597);
#else
    point.lat =  40.6494528f;
    point.lon = -74.1359731f;
#endif
    curr = point;
    sxm_mbr_about(&mbr, &point, radius);

    if  ((rc = sxm_fuel_request(&mbr, &point, fuel_updated, NULL, &rv)) != SXM_E_OK) {
        cli_sdk_error("sxm_fuel_request", rc);
        CLI_RET_INT(rc);
    }
    sxm_sleep(10);

    while (time >= 0) {
        cli_printf("\n========================================================");
#if SXM_USE_FIX
        cli_printf("Time %d: === Moved to [%s, %s]", time, sxm_fix_sprint(sPrint1, curr.lat), sxm_fix_sprint(sPrint2, curr.lon));
#else
        cli_printf("Time %d: === Moved to [%f, %f]", time, curr.lat, curr.lon);
#endif
        cli_printf("========================================================\n");

        if (update)
        {
            update = 0;
            if  ((rc = sxm_fuel_begin(rv, NULL)) != SXM_E_OK) {
                cli_sdk_error("sxm_fuel_begin", rc);
            }

            extract_fuel_stations(rv);

            if  ((rc = sxm_fuel_end(rv)) != SXM_E_OK) {
                cli_sdk_error("sxm_fuel_end", rc);
            }
        }

        sxm_sleep((uint)period);
        time = time-period;

#if SXM_USE_FIX
        temp = 
          sxm_fix_mul(sxm_fix_mul(sxm_fix_div(sxm_fix_int(speed), sxm_fix_int(60)), sxm_fix_real(0, 72000)), sxm_fix_real(0, 2000));
        curr.lon = curr.lon - temp;
        curr.lat = curr.lat - temp;
#else
        curr.lon = curr.lon - ((float)speed / 60.0f * 0.72f * 0.02f);
        curr.lat = curr.lat - ((float)speed / 60.0f * 0.72f * 0.02f);
#endif
        sxm_mbr_about(&mbr, &curr, radius);
        if ((rc = sxm_fuel_modify(rv, &mbr, &curr)) != SXM_E_OK) {
            cli_sdk_error("sxm_fuel_modify", rc);
        }

    }

    if ((rc = sxm_fuel_remove(rv)) != SXM_E_OK) {
        cli_sdk_error("sxm_fuel_remove", rc);
    }
    if  ((rc = sxm_fuel_stop()) != SXM_E_OK) {
        cli_sdk_error("sxm_fuel_stop", rc);
    }

    cli_printf("===================== FUEL DRIVE TEST IS FINISHED SUCCESSFULLY ==================");
    CLI_RET_INT(SXM_E_OK);
}

/*******************************************************************************
 *
 * Function    :  fuel_version_command
 *
 * Description :  
 *
 * Parameters  :
 *
 * Returns     :  
 *
 * Note        :
 *
 ********************************************************************************/
static Value *fuel_version_command(CliParserDesc parserDesc, int si) {
    int ret;
    uint ver;

    UNUSED_VAR(si);

    ret = sxm_fuel_get_version(&ver);
    if (ret == SXM_E_OK)
        cli_printf("Version is %d", ver);
    else
        cli_sdk_error("sxm_fuel_get_version", ret);

    CLI_RET_INT(ret);
}

static Prefix commands[] = {
    {"begin", fuel_begin_command, "[req] [point].  start an extraction"},
    {"brands", fuel_brands_list_command, "print Brands list"},
    {"closest", fuel_closest_command, "[point]. Distance from the sort point to the closest MBR edge"},
    {"debug", fuel_debug_command, "[debug].  change the debug level on the fuel module"},
    {"demo", fuel_demo_command, "  demonstrate the fuel service"},
    {"drive", fuel_drivetest_command, "[speed] [time] [debug]  start the fuel drive test"},
    {"end", fuel_end_command, "[req].  end an extraction"},
    {"extract", fuel_extract_command, "[req].  extract and display a fuel station"},
    {"furthest", fuel_furthest_command, "[point]. Distance from the sort point to the furthest MBR edge"}, 
    {"help", help_command, "print this text"},
    {"mbr", fuel_mbr_command, "[req]. the actual collection MBR"},
    {"modify", fuel_modify_command, "[req] [mbr] [point].  modify a fuel request"},
    {"poi_begin", fuel_poi_begin_command, "[mbr] [<number>,/ppoi,/col,/ext]. start poi extraction"}, 
    {"poi_end", fuel_poi_end_command, ". end poi extraction"},
    {"poi_extract", fuel_poi_extract_command, ". extract and display a poi fuel location"},
    {"ppoi_remove", fuel_ppoi_remove_command, ". remove list of PPOI"},
    {"ppoi_set", fuel_ppoi_set_command, "<id1> <id1_flags> <id2> <id2_flags> ... set list of PPOI"},
    {"remove", fuel_remove_command, "[req].  remove a request"},
    {"request", fuel_request_command, "[mbr] [point].  start a fuel request"},
    {"sob", fuel_sob_command, "run the swarm-of-bees demo"},
    {"show", fuel_show_command, "[N].  show Nth fuel station"},
    {"start", fuel_start_command, "[debug].  start the fuel service"},
    {"status", fuel_status_command, "show the status of the fuel module"},
    {"stop", fuel_stop_command, "stop the fuel service"},
    {"wait", fuel_wait_command, "wait for a status update"},
    {"version", fuel_version_command, "show baseline version"},
    {NULL, NULL, NULL}
};

static Value *help_command(CliParserDesc parserDesc, int si) {

    UNUSED_VAR(parserDesc);
    UNUSED_VAR(si);

    cli_print_help(commands);
    return NULL;
}

Value *cli_fuel_command(CliParserDesc parserDesc, int si) {
    return cli_parser_dispatch(parserDesc, "fuel", si, commands);
}

#endif
