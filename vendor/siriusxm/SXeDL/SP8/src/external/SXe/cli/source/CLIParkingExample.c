/************************************************************************
 *
 *            CLI PARKING EXAMPLE
 *            ===================
 *
 *                                 Copyright 2014 Sirius XM Radio, Inc. 
 *                                                 All Rights Reserved. 
 *               Licensed Materials - Property of Sirius XM Radio, Inc. 
 *
 *    This is a complete example of Parking Processing as a stand-alone
 *    CLI function
 *
 ************************************************************************/
#include <sxm_build.h>

#if SXM_USE_PARKING
#include <sxm_parking.h>
#include "sxm_sdk_cli.h"

//  this variable is changed when data arrives from the Parking Service
static int updated = 0;

// forward declaration of a global function
int parking_main(int pDebugLevel, int aDebugLevel);

#if !defined(SXM_USE_SMS)
static SXMAudioCallbacks acbs;

/*******************************************************************************
 *
 * Function    :  parking_callback_audio
 *
 * Description :  this routine is called whenever there is a audio state change, or module error
 *
 * Parameters  :

 *
 * Returns     :  
 *
 * Note        :  Not used in SMS
 *
 ********************************************************************************/
static void parking_callback_audio(int type, int param) {
    cli_print_status("Audio", type, param);
}
#endif

static char *amen_field = "UABN";

/*******************************************************************************
 *
 * Function    :  show_location
 *
 * Description :  this routine displays (prints) the details of a parking location
 *             :  The same code as is used in the 'show' command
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
    cli_prints(ctemp, "Parking Location Number %d in Region %d", st->id & 65535, st->id >> 16);
#if SXM_USE_FIX
    cli_prints(ctemp, "    [%s, %s] (%s miles)", sxm_fix_sprint(fb, st->lon), 
                                                    sxm_fix_sprint(fb, st->lat), 
                                                    sxm_fix_sprint(fb, st->distance));
#else
    cli_prints(ctemp, "    [%f, %f] (%f miles)", st->lon, st->lat, st->distance);
#endif
    cli_puts(ctemp);
    cli_printf("        %s", st->name);
    cli_printf("        %s", st->address);

    if  (st->lon_sec < (SXMFLOAT)0 || st->lat_sec > (SXMFLOAT)0) {
        ctemp[0] = '\0';
#if SXM_USE_FIX
        cli_prints(ctemp, "    secondary: [%s, %s]", sxm_fix_sprint(fb, st->lon_sec), sxm_fix_sprint(fb, st->lat_sec));
#else
        cli_prints(ctemp, "    secondary: [%f, %f]", st->lon_sec, st->lat_sec);
#endif
        cli_puts(ctemp);
        cli_printf("        %s", st->address_sec);
    }
    cli_printf("        %s, %s %s", st->city, st->state, st->zip);
    cli_printf("        %s", st->phone);
    if  (st->comment[0])
        cli_printf("        %s", st->comment[0]);

    cli_printf("    Heights: %d %d", st->height, st->height_sec);

    //  interpret the amenity field in the correct order
    ctemp[0] = '\0';
    cli_prints(ctemp, "    Amen: %08x = ", st->amen);
    for  (i = 30; i >= 0; i -= 2)
        cli_prints(ctemp, "%c", amen_field[(st->amen >> i) & 3]);
    cli_puts(ctemp);

    cli_printf("    Capacity: %d", st->capacity);
    if (st->valid & SXM_PARKING_VALID_NUMTOTAL) {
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
        cli_printf("        [%d]: %s\n", i, st->days[i].times);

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
        cli_printf("      Other Daily: %d", st->other);

    cli_printf("    Database Version: %d", st->version);
}

/*******************************************************************************
 *
 * Function    :  callback_parking
 *
 * Description :  this routine is called whenever the service status of parking changes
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
 * Description :  this routine is called whenever one of the parking regions being collected is updated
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
    updated++;
}

/*******************************************************************************
 *
 * Function    :  parking_main
 *
 * Description :  a main routine that runs the parking service
 *
 * Parameters  :

 *
 * Returns     :  
 *
 * Note        :
 *
 ********************************************************************************/
int parking_main(int pDebugLevel, int aDebugLevel) {
    int i, rc;
    SXMFLOAT pClose, pFurthest;
    SXMMBR mbr;
    SXMPoint point;
    SXMParkingLocation st;
    ptr rv;
    SXMSxeVerNum sxe_ver_num;
    SXMStatus status;
#if SXM_USE_FIX
    char sClose[SXM_FIXED_DISPLAY_BUFFER_SIZE], sFurthest[SXM_FIXED_DISPLAY_BUFFER_SIZE];
#endif

    //  Displaying SDK version number 
    cli_printf("Running demonstration with SDK version");
    sxm_sdk_get_version(&sxe_ver_num);
    cli_printf("SXe Version Number (Major.Minor.Inc): %d.%d.%d",
         sxe_ver_num.major_ver,sxe_ver_num.minor_ver,sxe_ver_num.inc_ver);
    cli_printf("SXe Release Date:                     %d/%d/%d\n",
         sxe_ver_num.month,sxe_ver_num.day,sxe_ver_num.year);

    //  start the SDK
    sxm_sdk_start(port_path, cli_makepath, cli_sxe_log, NULL);

#if !defined(SXM_USE_SMS)
    // is audio service already running?
    (void)sxm_audio_status(&status);
    if (status.service != SXM_SERVICE_STOPPED)
    {
        rc = SXM_E_ERROR;
        cli_sdk_error("Error - audio service is already started.  Please restart cli and module.", rc);
        return rc;
    }

    //  start the SXi and Audio paths
    memset(&acbs, 0, sizeof(acbs));
    acbs.content = hla_content;

    if ((rc = sxm_audio_start(parking_callback_audio, &acbs, aDebugLevel)) == SXM_E_OK) {
#if (!SXM_USE_GEN8)
        rc = (ATU_REQ_SUCCESS == sxm_audio_tune_sid(1,SXI_OVERRIDE_MATURE_ENABLED)) ? SXM_E_OK : SXM_E_ERROR;
#endif
        if (rc == SXM_E_OK) {
            rc = sxm_time_set_utc_offset(-5 * MINUTES_IN_HOUR);
        }
   }

   if(rc != SXM_E_OK) {
        cli_sdk_error("audio-start", rc);
        return rc;
    }
#endif

    //  start the parking service,
    if ((rc = sxm_parking_start(callback_parking, pDebugLevel)) != 0) {
        cli_sdk_error("sxm_parking_start", rc);
        return rc;
    }

    //  build a collection request
#if SXM_USE_FIX
    mbr.ll.lon = sxm_fix_real(-84, 50000);
    mbr.ll.lat = sxm_fix_real(33, 50000);
    mbr.ur.lon = sxm_fix_real(-83, 50000);
    mbr.ur.lat = sxm_fix_real(34, 30000);
    point.lon = sxm_fix_real(-84, 400);
    point.lat = sxm_fix_real(33, 89890);
#else
    mbr.ll.lon = (SXMFLOAT)-84.5;
    mbr.ll.lat = (SXMFLOAT)33.5;
    mbr.ur.lon = (SXMFLOAT)-83.5;
    mbr.ur.lat = (SXMFLOAT)34.3;
    point.lon = (SXMFLOAT)-84.004;
    point.lat = (SXMFLOAT)33.8989;
#endif
    
    if  ((rc = sxm_parking_request(&mbr, &point, parking_updated, NULL, &rv)) != 0) {
        cli_sdk_error("sxm_parking_request", rc);
        return rc;
    }

    sxm_parking_point_furthest(&point, &pFurthest);
    sxm_parking_point_closest(&point, &pClose);
    
#if SXM_USE_FIX 
    cli_printf("Collection Location data for between %s miles and %s miles away", 
                sxm_fix_sprint(sClose ,pClose), 
                sxm_fix_sprint(sFurthest, pFurthest));
#else
    cli_printf("Collection Location data for between %3.4f miles and %3.4f miles away", pClose, pFurthest);
#endif

    //  now wait for something to happen (for 4 regions of data to be given to me)

    while (updated < 2)
        sxm_sleep(2);

    //  start to extract the data, using the same center value as before

    if  ((rc = sxm_parking_begin(rv, NULL)) != 0) {
        cli_sdk_error("sxm_parking_begin", rc);
        return rc;
    }
    
    //  display the closest 3 locations

    for  (i = 0; i < 3; i++) 
        if  (sxm_parking_extract_location(rv, &st) == 0)
            show_location(&st);
        else
            cli_printf("No more locations in the list");

    // all done

    if  ((rc = sxm_parking_end(rv)) != 0) {
        cli_sdk_error("sxm_parking_end", rc);
        return rc;
    }

    //  we don't need the services any more, so

    if ((rc = sxm_parking_remove(rv)) != 0) {
        cli_sdk_error("sxm_parking_remove", rc);
        return rc;
    }
    if  ((rc = sxm_parking_stop()) != 0) {
        cli_sdk_error("sxm_parking_stop", rc);
        return rc;
    }

#if !defined(SXM_USE_SMS)
#if (!SXM_USE_GEN8)
    sxm_audio_stop(SXI_PWR_MODE_DOWN);
#endif
#endif

    cli_printf("Demonstration Ended Successfully");
    updated = 0;
    return 0;
}
#endif
