/************************************************************************
 *
 *            CLI_PARKING.C
 *            =============
 *
 *                                 Copyright 2014 Sirius XM Radio, Inc. 
 *                                                 All Rights Reserved. 
 *               Licensed Materials - Property of Sirius XM Radio, Inc. 
 *
 *    Test Program for the SXM Ev SDK
 *
 ************************************************************************/
#include <sxm_build.h>
#if SXM_USE_PARKING
#include <sxm_parking.h>
#include <sxm_sdk_cli.h>

#define CLI_PARKING_MAX_SUPPORTED_PPOI (512)
#define CLI_PARKING_STORAGE_SIZE \
    ((SXM_PPOI_MAX > CLI_PARKING_MAX_SUPPORTED_PPOI) ? \
            CLI_PARKING_MAX_SUPPORTED_PPOI : SXM_PPOI_MAX)

extern int parking_main(int,int);

static int update = 0;
static SXMParkingLocation stored[16];
static int extract_index = 0;
static PPOISpec ppois[CLI_PARKING_STORAGE_SIZE];
static uint ppois_count = 0;

static const char *amen_field = "UABN";


/*********************************************************************************
 * This function deletes Parking database from the service working directory
 *
 * \retval      SXM_E_OK    database removed.
 * \retval      SXM_E_ERROR An error occurred while trying to delete. The 
 *                          operation did not complete successfully.
 *
 **********************************************************************************/
static int parking_db_delete( void )
{
    int rc = SXM_E_OK;
    char toDirectory[MAX_FILENAME_SIZE] = "";

    cli_makepath(toDirectory, MAX_FILENAME_SIZE, 'W', "parking", "");

    rc = (sxm_rmdir(toDirectory, SXM_PAL_RMDIR_F_RECURSIVE) == 0) ? SXM_E_OK : SXM_E_ERROR;
    return rc;
}

/*********************************************************************************
 * This function copies default Parking database from the baseline directory to the 
 * service working directory.
 *
 * \retval      SXM_E_OK    Default database copied.
 * \retval      SXM_E_ERROR An error occurred while trying to copy. The 
 *                          operation did not complete successfully.
 *
 **********************************************************************************/
static int parking_copy_default( void ) 
{
    int rc = SXM_E_OK;
    char fromDirectory[MAX_FILENAME_SIZE] = "";
    char toDirectory[MAX_FILENAME_SIZE] = "";

    cli_makepath(toDirectory, MAX_FILENAME_SIZE, 'W', "parking", "");
    cli_baseline_makepath(fromDirectory, MAX_FILENAME_SIZE, 'W', "parking", "");

    rc = copydir(toDirectory, fromDirectory);
    return rc;
}

/*********************************************************************************
 * This function performs the needed steps to restore defaults settings for the 
 * Parking service. First, all existing files are deleted, then the files with
 * original default settings are copied in place of the deleted items.
 *
 * \retval      SXM_E_OK    Default settings restored.
 * \retval      SXM_E_ERROR An error occurred while trying to restore. The 
 *                          operation did not complete successfully.
 *
 **********************************************************************************/
static int parking_restore_default_db(void) {
    int rc = SXM_E_OK;

    cli_printf("Step 1: Remove current db.");
    rc = parking_db_delete();

    if (rc == SXM_E_OK)
    {
        cli_printf("Step 2: Restore default db.");
        rc = parking_copy_default();
    }
    else
    {
        cli_printf("Cannot remove Parking db.");
    }
    return rc;
}

/*******************************************************************************
 *
 * Function    :  callback_parking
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
static void callback_parking(int type, int param) {
    cli_print_status("Parking", type, param);
}

/*******************************************************************************
 *
 * Function    :  parking_updated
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
static void parking_updated(ptr req, ptr user) {

    UNUSED_VAR(req);
    UNUSED_VAR(user);

    cli_printf("Parking collection updated");
    update = 1;
}

/*******************************************************************************
 *
 * Function    :  parking_ppoi_updated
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
static void parking_ppoi_updated(ptr user, byte flags) {

    cli_printf("Parking PPOI collection updated [user: %p, flags: %0x]", user, flags);
}

/*******************************************************************************
 *
 * Function    :  show_location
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
static void show_location(SXMParkingLocation *st) {
    char ctemp[128];
#if SXM_USE_FIX
    char fb[SXM_FIXED_DISPLAY_BUFFER_SIZE];
#endif
    int i;

    ctemp[0] = '\0';
    cli_prints(ctemp, "[ID: %08x] Parking Location Number %d in Region %d",
        st->id, st->id & 65535, st->id >> 16);
 
#if SXM_USE_FIX
    cli_prints(ctemp, "    [%s, ", sxm_fix_sprint(fb, st->lon));
    cli_prints(ctemp,"%s] ", sxm_fix_sprint(fb, st->lat));
    cli_prints(ctemp, " (%s miles)", sxm_fix_sprint(fb, st->distance));
#else
    cli_prints(ctemp, "    [%f, %f] (%f miles)", st->lon, st->lat, st->distance);
#endif
    cli_puts(ctemp);
    cli_printf("        %s", &st->name[0]);
    cli_printf("        %s", &st->address[0]);

    if  (st->lon_sec < (SXMFLOAT)0 || st->lat_sec > (SXMFLOAT)0) {
        ctemp[0] = '\0';
#if SXM_USE_FIX
        cli_prints(ctemp, "    secondary: [%s, ", sxm_fix_sprint(fb, st->lon_sec));
        cli_prints(ctemp, "%s] ", sxm_fix_sprint(fb, st->lat_sec));
#else
        cli_prints(ctemp, "    secondary: [%f, %f]", st->lon_sec, st->lat_sec);
#endif
        cli_puts(ctemp);
        cli_printf("        %s", st->address_sec);
    }
    cli_printf("        %s, %s %s", st->city, st->state, st->zip);
    cli_printf("        %s", st->phone);
    if  (st->comment[0])
        cli_printf("        %s", &st->comment[0]);

    cli_printf("      Flags: %04x", st->user_flag);
    cli_printf("    Heights: %d %d", st->height, st->height_sec);

    //  interpret the amenity field in the correct order
    ctemp[0] = '\0';
    cli_prints(ctemp, "    Amen: %08x = ", st->amen);
    for  (i = 30; i >= 0; i -= 2)
        cli_prints(ctemp, "%c", amen_field[(st->amen >> i) & 3]);
    cli_puts(ctemp);

    cli_printf("    Capacity: %d", st->capacity);
    if  (st->valid & SXM_PARKING_VALID_NUMTOTAL) {
        cli_printf("    Temporary Capacity: %d", st->numtotal);
    }
    //  fullness
    if  (st->valid & SXM_PARKING_VALID_FULL0) {
        ctemp[0] = '\0';
        cli_prints(ctemp, "        Fullness:  now %d", st->fullness[0]);

        if  (st->valid & SXM_PARKING_VALID_FULL1) 
            cli_prints(ctemp, " +15 %d", st->fullness[1]);
        if  (st->valid & SXM_PARKING_VALID_FULL2) 
            cli_prints(ctemp, " +30 %d", st->fullness[2]);
        if  (st->valid & SXM_PARKING_VALID_FULL3) 
            cli_prints(ctemp, " +45 %d", st->fullness[3]);
        if  (st->valid & SXM_PARKING_VALID_FULL4) 
            cli_prints(ctemp, " +60 %d", st->fullness[4]);

        cli_puts(ctemp);
    }

    cli_printf("    Opening times:");
    for  (i = 0; i < 7; i++)
        cli_printf("        [%d]: %s", i, st->days[i].times);

    if (st->valid & SXM_PARKING_VALID_STATUS) {
        cli_printf("    Open Status: %d", st->status);
    } else {
        cli_printf("    Open Status: unknown");
    }
    cli_printf("    Availability data time: %02d hour %02d minute", st->avail_time / 60, st->avail_time % 60);
    cli_printf("    Pricing:   Hourly %d  Daily %d", st->price_hour, st->price_day);

    //  detailed pricing
    if  (st->valid & SXM_PARKING_VALID_WK_HR) {
        ctemp[0] = '\0';
        cli_prints(ctemp, "        Weekday Hr:");
        for  (i = 0; i < 24; i++)
            cli_prints(ctemp, " %d", st->weekday_hour[i]);
        cli_puts(ctemp);
    }
    if  (st->valid & SXM_PARKING_VALID_SA_HR) {
        ctemp[0] = '\0';
        cli_prints(ctemp, "        Saturday Hr:");
        for  (i = 0; i < 24; i++)
            cli_prints(ctemp, " %d", st->saturday_hour[i]);
        cli_puts(ctemp);
    }
    if  (st->valid & SXM_PARKING_VALID_SU_HR) {
        ctemp[0] = '\0';
        cli_prints(ctemp, "        Sunday Hr:");
        for  (i = 0; i < 24; i++)
            cli_prints(ctemp, " %d", st->sunday_hour[i]);
        cli_puts(ctemp);
    }

    if  (st->valid & SXM_PARKING_VALID_WK_DY) 
        cli_printf("      WeekDay Daily: %d", st->weekday_day);
    if  (st->valid & SXM_PARKING_VALID_SA_DY) 
        cli_printf("      Saturday Daily: %d", st->saturday_day);
    if  (st->valid & SXM_PARKING_VALID_SU_DY) 
        cli_printf("      Sunday Daily: %d", st->sunday_day);
    if  (st->valid & SXM_PARKING_VALID_EBIRD) 
        cli_printf("      Early Bird Daily: %d", st->ebird);
    if  (st->valid & SXM_PARKING_VALID_EVENT) 
        cli_printf("      Special Event Daily: %d", st->event);
    if  (st->valid & SXM_PARKING_VALID_OTHER) 
        cli_printf("      Other Days Daily: %d", st->other);

    cli_printf("    Database Version: %d", st->version);
}

static Value *help_command(CliParserDesc, int);

/*******************************************************************************
 *
 * Function    :  parking_begin_command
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
static Value *parking_begin_command(CliParserDesc parserDesc, int si) {
    ptr handle;
    int rc;
    SXMPoint *point = NULL;

    ARG_HANDLE(0, parking_begin, VALUE_HANDLE_PARKING_REQ, handle);

    point = (SXMPoint *)cli_parser_get_object_subtype(parserDesc, si + 1,
                                                      VALUE_OBJECT_POINT);

    extract_index = 0;

    if  ((rc = sxm_parking_begin(handle, point)) != SXM_E_OK)
        cli_sdk_error("sxm_parking_begin", rc);

    CLI_RET_INT(rc);
}

/*******************************************************************************
 *
 * Function    :  parking_closest_command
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
static Value *parking_closest_command(CliParserDesc parserDesc, int si) {
    int rc;
    SXMPoint *point;
    SXMFLOAT dist;

    point = (SXMPoint *)cli_parser_get_object_subtype(parserDesc, si,
                                                      VALUE_OBJECT_POINT);

    if ((rc = sxm_parking_point_closest(point, &dist)) != SXM_E_OK)
    {
        cli_sdk_error("sxm_parking_point_closest", rc);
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
 * Function    :  parking_debug_command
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
static Value *parking_debug_command(CliParserDesc parserDesc, int si) {
    int rc = 0;

    cli_parser_get_debug_level(parserDesc, si, &rc);

    rc = sxm_parking_set_debug(rc);
    if (rc != SXM_E_OK)
        cli_sdk_error("sxm_parking_set_debug", rc);

    CLI_RET_INT(rc);
}

/*******************************************************************************
 *
 * Function    :  parking_demo_command
 *
 * Description :  
 *
 * Parameters  :  pDebugLevel [optional] - debug level for Parking service
 *                aDebugLevel [optional] - debug level for Audio
 *
 * Returns     :  
 *
 * Note        :
 *
 ********************************************************************************/
static Value *parking_demo_command(CliParserDesc parserDesc, int si) {
    int pDebugLevel = 0;
    int aDebugLevel = 0;

    cli_parser_get_int(parserDesc, si++, &pDebugLevel);
    cli_parser_get_int(parserDesc, si  , &aDebugLevel);

    CLI_RET_INT(parking_main(pDebugLevel, aDebugLevel));
}

/*******************************************************************************
 *
 * Function    :  parking_end_command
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
static Value *parking_end_command(CliParserDesc parserDesc, int si) {
    ptr handle;
    int rc;

    ARG_HANDLE(0, parking_end, VALUE_HANDLE_PARKING_REQ, handle);

    if ((rc = sxm_parking_end(handle)) != SXM_E_OK)
        cli_sdk_error("sxm_parking_end", rc);
    CLI_RET_INT(rc);
}

/*******************************************************************************
 *
 * Function    :  parking_extract_command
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
static Value *parking_extract_command(CliParserDesc parserDesc, int si) {
    SXMParkingLocation st;
    ptr handle;
    int rc;

    ARG_HANDLE(0, parking_extract, VALUE_HANDLE_PARKING_REQ, handle);

    if  ((rc = sxm_parking_extract_location(handle, &st)) == SXM_E_OK) {
        show_location(&st);
        if  (extract_index < 16)
            memcpy(&stored[extract_index], &st, sizeof(SXMParkingLocation));
    } else 
        cli_printf("No more locations in the list");

    extract_index++;
    CLI_RET_INT(rc);
}

/*******************************************************************************
 *
 * Function    :  parking_furthest_command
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
static Value *parking_furthest_command(CliParserDesc parserDesc, int si) {
    int rc;
    SXMPoint *point;
    SXMFLOAT dist;

    point = (SXMPoint *)cli_parser_get_object_subtype(parserDesc, si,
                                                      VALUE_OBJECT_POINT);

    if ((rc = sxm_parking_point_furthest(point, &dist)) != SXM_E_OK)
    {
        cli_sdk_error("sxm_parking_point_furthest", rc);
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
 * Function    :  parking_mbr_command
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
static Value *parking_mbr_command(CliParserDesc parserDesc, int si) {
    int rc;
    ptr handle;
    SXMMBR mbr;

    ARG_HANDLE(0, parking_get_mbr, VALUE_HANDLE_PARKING_REQ, handle);

    rc = sxm_parking_get_mbr(handle, &mbr);
    if (rc == SXM_E_OK) {
        SXMMBR *p = HEAPNEW(SXMMBR);
        *p = mbr;
        CLI_RET_OBJECT(VALUE_OBJECT_MBR, p);
    }
    else {
        cli_sdk_error("sxm_parking_get_mbr", rc);
        CLI_RET_ERROR(rc);
    }
}

/*******************************************************************************
 *
 * Function    :  parking_modify_command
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
static Value *parking_modify_command(CliParserDesc parserDesc, int si) {
    SXMMBR *mbr = NULL;
    SXMPoint *point = NULL;
    ptr handle;
    int rc;

    ARG_HANDLE(0, parking_modify, VALUE_HANDLE_PARKING_REQ, handle);

    mbr = (SXMMBR *)cli_parser_get_object_subtype(parserDesc, si + 1,
                                                  VALUE_OBJECT_MBR);

    point = (SXMPoint *)cli_parser_get_object_subtype(parserDesc, si + 2,
                                                      VALUE_OBJECT_POINT);

    if ((rc = sxm_parking_modify(handle, mbr, point)) != SXM_E_OK)
        cli_sdk_error("sxm_parking_modify", rc);

    CLI_RET_INT(rc);
}

/*******************************************************************************
 *
 * Function    :  parking_poi_begin_command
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
static Value *parking_poi_begin_command(CliParserDesc parserDesc, int si) {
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
    
    if  ((rc = sxm_parking_poi_begin(mbr, filter)) != SXM_E_OK) {
        cli_sdk_error("sxm_parking_poi_begin", rc);
    }

    CLI_RET_INT(rc);
}

/*******************************************************************************
 *
 * Function    :  parking_poi_end_command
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
static Value *parking_poi_end_command(CliParserDesc parserDesc, int si) {
    int rc;
    UNUSED_VAR(si);

    if ((rc = sxm_parking_poi_end()) != SXM_E_OK)
        cli_sdk_error("sxm_parking_end", rc);
    CLI_RET_INT(rc);
}

/*******************************************************************************
 *
 * Function    :  parking_poi_extract_command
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
static Value *parking_poi_extract_command(CliParserDesc parserDesc, int si) {
    SXMParkingLocation st;
    int rc;
    UNUSED_VAR(si);

    if  ((rc = sxm_parking_poi_extract_station(&st)) == SXM_E_OK) {
        show_location(&st);
    } else 
        cli_printf("No more locations in the list");
    CLI_RET_INT(rc);
}

/*******************************************************************************
 *
 * Function    :  parking_ppoi_remove_command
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
static Value *parking_ppoi_remove_command(CliParserDesc parserDesc, int si) {
    int rc;
    UNUSED_VAR(si);

    if ((rc = sxm_parking_set_ppoi_list(0, NULL, NULL, NULL)) == SXM_E_OK)
    {
        cli_printf("PPOI list has been removed");
    }
    else
    {
        cli_sdk_error("sxm_parking_set_ppoi_list", rc);
    }
    CLI_RET_INT(rc);
}

/*******************************************************************************
 *
 * Function    :  parking_ppoi_set_command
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
static Value *parking_ppoi_set_command(CliParserDesc parserDesc, int si) {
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
        rc =  sxm_parking_set_ppoi_list(ppois_count, &ppois[0], parking_ppoi_updated, NULL);
        if (rc == SXM_E_OK)
        {
            cli_printf("PPOI list of %u items has been set", ppois_count);
        }
    }
    if (rc != SXM_E_OK)
    {
        cli_sdk_error("sxm_parking_set_ppoi_list", rc);
    }
    CLI_RET_INT(rc);
}

/*******************************************************************************
 *
 * Function    :  parking_remove_command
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
static Value *parking_remove_command(CliParserDesc parserDesc, int si) {
    ptr handle;
    int rc;

    ARG_HANDLE(0, parking_remove, VALUE_HANDLE_PARKING_REQ, handle);

    if ((rc = sxm_parking_remove(handle)) != SXM_E_OK)
        cli_sdk_error("sxm_parking_remove", rc);
    CLI_RET_INT(rc);
}

/*******************************************************************************
 *
 * Function    :  parking_request_command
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
static Value *parking_request_command(CliParserDesc parserDesc, int si) {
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

    point = (SXMPoint *)cli_parser_get_object_subtype(parserDesc, si + 1,
                                                      VALUE_OBJECT_POINT);

    rc = sxm_parking_request(mbr, point, parking_updated, NULL, &rv);
    if (rc != SXM_E_OK)
    {
        cli_sdk_error("sxm_parking_request", rc);
        rv = NULL;
    }

    CLI_RET_HANDLE(VALUE_HANDLE_PARKING_REQ, rv);
}

/*******************************************************************************
 * Function    :  parking_restore_command
 *
 *  Description: This function restores default settings for the Parking Service.
 *  This is done by deleting Parking c-file and the Parking database,
 *  then replacing these items with default settings stored in the folder 
 * 'baselines'. The 'baselines' folder will follow the same structure as 'sirius-xm', 
 *  so the Parking default database will be in the sub-folder 'W\parking' 
 *  The service is stopped at first, if it is running, then start it again when the restore 
 *  operation is complete.
 *
 * Parameters  :
 *
 * Returns     :  Value indicating success or failure of the command.
 *
 * Note        :
 *
 ********************************************************************************/
static Value *parking_restore_command(CliParserDesc parserDesc, int si)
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
        sxm_parking_status(&status);
        if (status.service != SXM_SERVICE_STOPPED)
        {
            cli_printf("Stopping the Parking service");
            sxm_parking_get_debug(&debug_level);
            rc = sxm_parking_stop();
        }

        if (rc == SXM_E_OK)
        {
            cli_printf("Removing the cycle file");
            rc = sxm_parking_cfile_clean();
            if (rc == SXM_E_STATE)
            {
                cli_printf("Cannot remove Parking cycle file - service is still running");
            }
            else
            {
                rc = parking_restore_default_db();
                if (rc == SXM_E_OK)
                {
                    if (status.service == SXM_SERVICE_OK)
                    {
                        cli_printf("Starting the service");
                        rc = sxm_parking_start(callback_parking, debug_level);
                        if (rc != SXM_E_OK)
                        {
                            cli_sdk_error("Failed to re-start Parking service", rc);
                        }
                    }
                }
                else
                {
                    cli_sdk_error("Failed to restore default db", rc);
                }
            }
        }
        else
        {
            cli_sdk_error("Factory Default restore failed", rc);
        }
    }
    
    CLI_RET_INT(rc);
}
/*******************************************************************************
 *
 * Function    :  parking_show_command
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
static Value *parking_show_command(CliParserDesc parserDesc, int si) {
    int index = 0;

    cli_parser_get_int(parserDesc, si, &index);
    if  (index < 0 || index > 16)
    {
        cli_parser_error("parking_show: invalid index");
        CLI_RET_ERROR(PARSE_E_ARG);
    }

    show_location(&stored[index]);
    CLI_RET_INT(0);
}

/*******************************************************************************
 *
 * Function    :  parking_start_command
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
static Value *parking_start_command(CliParserDesc parserDesc, int si) {
    int rc;
    int level = 0;

    cli_parser_get_debug_level(parserDesc, si, &level);
    if ((rc = sxm_parking_start(callback_parking, level)) != SXM_E_OK)
        cli_sdk_error("sxm_parking_start", rc);
    else
        cli_stoplist_push(sxm_parking_stop);
    CLI_RET_INT(rc);
}

/*******************************************************************************
 *
 * Function    :  parking_status_command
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
static Value *parking_status_command(CliParserDesc parserDesc, int si) {

    SXMStatus status;
    int rc = sxm_parking_status(&status);

    UNUSED_VAR(si);

    if (rc != SXM_E_OK)
    {
        cli_sdk_error("sxm_parking_status", rc);
    }
    else
    {
        show_status(&status);
    }

    CLI_RET_INT(rc);
}

/*******************************************************************************
 *
 * Function    :  parking_stop_command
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
static Value *parking_stop_command(CliParserDesc parserDesc, int si) {
    int rc;

    UNUSED_VAR(si);

    if ((rc = sxm_parking_stop()) != SXM_E_OK)
        cli_sdk_error("sxm_parking_stop", rc);
    else
        cli_stoplist_remove(sxm_parking_stop);
    CLI_RET_INT(rc);
}

/*******************************************************************************
 *
 * Function    :  parking_wait_command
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
static Value *parking_wait_command(CliParserDesc parserDesc, int si) {

    UNUSED_VAR(si);

    while (update == 0)
        sxm_sleep(1);
    update = 0;
    CLI_RET_INT(0);
}

/*******************************************************************************
 *
 * Function    :  parking_version_command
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
static Value *parking_version_command(CliParserDesc parserDesc, int si) {
    int ret;
    uint ver;

    UNUSED_VAR(si);

    ret = sxm_parking_get_version(&ver);
    if (ret == SXM_E_OK)
        cli_printf("Version is %d", ver);
    else
        cli_sdk_error("sxm_parking_get_version", ret);

    CLI_RET_INT(ret);
}

static Prefix commands[] = {
    {"begin", parking_begin_command, "[req] [point].  start an extraction"},
    {"closest", parking_closest_command, "[point]. Distance from the sort point to the closest MBR edge"}, 
    {"debug", parking_debug_command, "[debug].  change the debug level on the parking module"},
    {"demo", parking_demo_command, "[debug parking] [debug audio].  run the parking demonstration code"},
    {"end", parking_end_command, "[req].  end an extraction"},
    {"extract", parking_extract_command, "[req].  extract and display a parking location"},
    {"furthest", parking_furthest_command, "[point]. Distance from the sort point to the furthest MBR edge"}, 
    {"help", help_command, "print this text"},
    {"mbr", parking_mbr_command, "[req]. the actual collection MBR"},
    {"modify", parking_modify_command, "[req] [mbr] [point].  modify a parking request"},
    {"poi_begin", parking_poi_begin_command, "[mbr] [<number>,/ppoi,/col,/ext]. start poi extraction"}, 
    {"poi_end", parking_poi_end_command, ". end poi extraction"},
    {"poi_extract", parking_poi_extract_command, ". extract and display a poi parking location"},
    {"ppoi_remove", parking_ppoi_remove_command, ". remove list of PPOI"},
    {"ppoi_set", parking_ppoi_set_command, "<id1> <id1_flags> <id2> <id2_flags> ... set list of PPOI"},
    {"remove", parking_remove_command, "[req].  remove a request"},
    {"request", parking_request_command, "[mbr] [point].  start a parking request"},
    {"restore", parking_restore_command, "Restore Default Images and Database."},
    {"show", parking_show_command, "[N].  show Nth parking location"},
    {"start", parking_start_command, "[debug].  start the parking service"},
    {"status", parking_status_command, "show the status of the parking module"},
    {"stop", parking_stop_command, "stop the parking service"},
    {"wait", parking_wait_command, "wait for a status update"},
    {"version", parking_version_command, "show baseline version"},
    {NULL, NULL, NULL}
};

static Value *help_command(CliParserDesc parserDesc, int si) {

    UNUSED_VAR(parserDesc);
    UNUSED_VAR(si);

    cli_print_help(commands);
    return NULL;
}

Value *cli_parking_command(CliParserDesc parserDesc, int si) {
    return cli_parser_dispatch(parserDesc, "parking", si, commands);
}
#endif
                                                             