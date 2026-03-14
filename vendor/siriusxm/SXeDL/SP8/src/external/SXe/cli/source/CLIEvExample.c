/************************************************************************
 *
 *            CLI EV EXAMPLE
 *            ==============
 *
 *                                 Copyright 2014 Sirius XM Radio, Inc. 
 *                                                 All Rights Reserved. 
 *               Licensed Materials - Property of Sirius XM Radio, Inc. 
 *
 *    This is a complete example of EV Processing as a stand-alone
 *    CLI function
 *
 *    This example simulates a vehicle driving around Atlanta
 *
 ************************************************************************/

#include <sxm_build.h>

#if SXM_USE_EV
#include <sxm_ev.h>
#include "sxm_sdk_cli.h"

//
//  Change these parameters to change the behavior of the vehicle
//

#define VEHICLE_SPEED   60      // mph
#define DRIVE_TIME      60      // minutes
#define DRIVE_RADIUS    50      // miles

static SXMAudioCallbacks acbs;
static int update = 0;

// forward declaration of a global function
int ev_main(int argc, char *argv[]);

/*******************************************************************************
 *
 * Function    :  ev_callback_audio
 *
 * Description :  this routine is called whenever there is a audio state change, or module error
 *
 * Parameters  :
 *
 * Returns     :  
 *
 * Note        :  
 *
 ********************************************************************************/
static void ev_callback_audio(int type, int param) {
    cli_print_status("Audio", type, param);
}

/*******************************************************************************
 *
 * Function    :  callback_ev
 *
 * Description :  this routine is called whenever the service status of ev changes
 *
 * Parameters  :
 *
 * Returns     :  
 *
 * Note        :  
 *
 ********************************************************************************/
static void callback_ev(int type, int param) {
    cli_print_status("EV", type, param);
}

/*******************************************************************************
 *
 * Function    :  ev_updated
 *
 * Description :  this routine is called whenever the EV data are updated
 *
 * Parameters  :
 *
 * Returns     :  
 *
 * Note        :  
 *
 ********************************************************************************/
static void ev_updated(ptr req, ptr user) {

    UNUSED_VAR(req);
    UNUSED_VAR(user);

    cli_printf("EV collection updated");
    update = 1;
}

/*******************************************************************************
 *
 * Function    :  extract_ev_locations
 *
 * Description :  Show up to 20 stations around the current location
 *             :  Here just display name address and distance information
 *
 * Parameters  :
 *
 * Returns     :  
 *
 * Note        :  
 *
 ********************************************************************************/
static void extract_ev_locations(ptr rv) {
    SXMEVLocation st;
    int i;
#if SXM_USE_FIX
    char sPrint1[SXM_FIXED_DISPLAY_BUFFER_SIZE];
#endif

    for  (i = 0; i < 20; i++){
        if  (sxm_ev_extract_location(rv, &st) == SXM_E_OK) {
#if SXM_USE_FIX
            cli_printf("        %s  (%s miles away)", st.name, sxm_fix_sprint(sPrint1, st.distance));
#else
            cli_printf("        %s  (%f miles away)", st.name, st.distance);
#endif
            cli_printf("        %s", st.addr);
            if  (strlen(st.ldesc))
            cli_printf("        (%s)", st.ldesc);
        } else {
                cli_printf("No more locations in the list");
                break;
        }
    }
}

/*******************************************************************************
 *
 * Function    :  ev_main
 *
 * Description :  a main routine that runs the ev service
 *
 * Parameters  :
 *
 * Returns     :  
 *
 * Note        :  
 *
 ********************************************************************************/
int ev_main(int argc, char *argv[]) {
    int speed = VEHICLE_SPEED;
    int time = DRIVE_TIME*60;       // seconds
    int level = 0;
    int period = 60;
    SXMFLOAT radius;
    int rc;
    SXMMBR mbr;
    SXMPoint curr;
    ptr rv;
    SXMSxeVerNum sxe_ver_num;
    SXMStatus status;
#if SXM_USE_FIX
    SXMFLOAT speedOffset;
    char sPrint1[SXM_FIXED_DISPLAY_BUFFER_SIZE], sPrint2[SXM_FIXED_DISPLAY_BUFFER_SIZE];
#endif

#if SXM_USE_FIX
    radius = sxm_fix_int(DRIVE_RADIUS);
#else
    radius = DRIVE_RADIUS;
#endif

    UNUSED_VAR(argc);
    UNUSED_VAR(argv);

// commented out the following two lines as they are unreachable, speed is initialized when declared above
//    if (speed <= 30)
//        period = 30;
    
    //  Displaying SDK version number 
    cli_printf("Running demonstration with SDK version");
    sxm_sdk_get_version(&sxe_ver_num);
    cli_printf("SXe Version Number (Major.Minor.Inc): %d.%d.%d",
         sxe_ver_num.major_ver,sxe_ver_num.minor_ver,sxe_ver_num.inc_ver);
    cli_printf("SXe Release Date:                     %d/%d/%d\n",
         sxe_ver_num.month,sxe_ver_num.day,sxe_ver_num.year);

    //  start the SDK
    sxm_sdk_start(port_path, cli_makepath, cli_sxe_log, NULL);

    // is audio service already running?
    rc = sxm_audio_status(&status);
    if (status.service != SXM_SERVICE_STOPPED)
    {
        rc = SXM_E_ERROR;
        cli_sdk_error("Error - audio service is already started.  Please restart cli and module.", rc);
        return rc;
    }

    //  start the SXi and Audio paths
    memset(&acbs, 0, sizeof(acbs));
    acbs.content = hla_content;

    if ((rc = sxm_audio_start(ev_callback_audio, &acbs, 0)) == SXM_E_OK) {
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

    //  start the EV service
    if ((rc = sxm_ev_start(callback_ev, level)) != SXM_E_OK) {
        cli_sdk_error("sxm_ev_start", rc);
        return rc;
    }

    //  build a collection request
#if SXM_USE_FIX
    mbr.ll.lon = sxm_fix_real(-84, 50000);
    mbr.ll.lat = sxm_fix_real(33, 50000);
    mbr.ur.lon = sxm_fix_real(-83, 50000);
    mbr.ur.lat = sxm_fix_real(34, 30000);
    curr.lon = sxm_fix_real(-84, 400);
    curr.lat = sxm_fix_real(33, 89890);
#else
    mbr.ll.lon = -84.5f;
    mbr.ll.lat = 33.5f;
    mbr.ur.lon = -83.5f;
    mbr.ur.lat = 34.3f;
    curr.lon = -84.004f;
    curr.lat = 33.8989f;
#endif

    if  ((rc = sxm_ev_request(&mbr, &curr, ev_updated, NULL, &rv)) != 0) {
        cli_sdk_error("sxm_ev_request", rc);
        return rc;
    }

    while (time >= 0) {
        cli_printf("\n========================================================");
#if SXM_USE_FIX
        cli_printf("Time %d: === Moved to [%s, %s]", time, sxm_fix_sprint(sPrint1, curr.lat), sxm_fix_sprint(sPrint2, curr.lon));
#else
        cli_printf("Time %d: === Moved to [%f, %f]", time, curr.lat, curr.lon);
#endif
        cli_printf("========================================================\n");

    //  if we received an update message process the locations
        if (update) {
            update = 0;
            if  ((rc = sxm_ev_begin(rv, NULL)) != SXM_E_OK)
                cli_sdk_error("sxm_ev_begin", rc);
            else
                extract_ev_locations(rv);

            if  ((rc = sxm_ev_end(rv)) != SXM_E_OK) 
                cli_sdk_error("sxm_ev_end", rc);
        }

        sxm_sleep((uint)period);
        time = time-period;

#if SXM_USE_FIX
        speedOffset = sxm_fix_mul(sxm_fix_mul(sxm_fix_div(sxm_fix_int(speed), sxm_fix_real(60, 0)), 
                                    sxm_fix_real(0, 72000)), sxm_fix_real(0, 2000));
        curr.lon = curr.lon - speedOffset;
        curr.lat = curr.lat - speedOffset;
#else
        curr.lon = curr.lon - ((float)speed / 60.0f * 0.72f * 0.02f);
        curr.lat = curr.lat - ((float)speed / 60.0f * 0.72f * 0.02f);
#endif

        sxm_mbr_about(&mbr, &curr, radius);
        if ((rc = sxm_ev_modify(rv, &mbr, &curr)) != SXM_E_OK)
            cli_sdk_error("sxm_ev_modify", rc);
    }

    if ((rc = sxm_ev_remove(rv)) != SXM_E_OK)
        cli_sdk_error("sxm_ev_remove", rc);

    if  ((rc = sxm_ev_stop()) != SXM_E_OK)
        cli_sdk_error("sxm_ev_stop", rc);
#if (!SXM_USE_GEN8)
    sxm_audio_stop(SXI_PWR_MODE_DOWN);
#endif
    cli_printf("Demonstration Ended Successfully");
    return 0;
}

#endif
