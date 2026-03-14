/************************************************************************
 *
 *            CLI FUEL EXAMPLE
 *            ================
 *
 *                                 Copyright 2013 Sirius XM Radio, Inc. 
 *                                                 All Rights Reserved. 
 *               Licensed Materials - Property of Sirius XM Radio, Inc. 
 *
 *    This is a complete example of Fuel Processing as a stand-alone
 *    CLI function
 *
 ************************************************************************/
#include <sxm_build.h>

#if SXM_USE_FUEL
#include <sxm_fuel.h>
#include "sxm_sdk_cli.h"

#define FRENCH

//  this variable is changed when data arrives from the Fuel Service
static int updated = 0;

// forward declaration of a global function
int fuel_main(int argc, char *argv[]);

#if !defined(SXM_USE_SMS)
static SXMAudioCallbacks acbs;

/*******************************************************************************
 *
 * Function    :  fuel_callback_audio
 *
 * Description :  this routine is called whenever there is a audio state change, or module error.
 *
 * Parameters  :
 *
 * Returns     :  Nothing
 *
 * Note        :
 *
 ********************************************************************************/
static void fuel_callback_audio(int type, int param) {
    cli_print_status("Audio", type, param);
}
#endif

#ifdef FRENCH
static char *ages[]= {"Prix d'aujourd'hui", "Prix d'hier", "Prix d'avant hier", "Prix de 3 jours ou plus"};
#else
static char *ages[]= {"today", "yesterday", "3 days", "over 3 days"};
#endif
 
/*******************************************************************************
 *
 * Function    :  show_station
 *
 * Description :  this routine displays (prints) the details of a fuel station.
 *
 * Parameters  :
 *
 * Returns     :  Nothing
 *
 * Note        :
 *
 ********************************************************************************/
static void show_station(SXMFuelStation *st) {
    int i;
    char type[32];
// need some variables for displaying floating point numbers as strings for fixpoint processors
#if SXM_USE_FIX
    char sPrint1[SXM_FIXED_DISPLAY_BUFFER_SIZE], sPrint2[SXM_FIXED_DISPLAY_BUFFER_SIZE], sPrint3[SXM_FIXED_DISPLAY_BUFFER_SIZE];
#endif

#ifdef FRENCH
    cli_printf("Station d'Essence Numero %d dans Region %d", st->id & 0xFFFF, st->id >> 16);
#if SXM_USE_FIX
    cli_printf("    [%s, %s] (%s km)", sxm_fix_sprint(sPrint1, st->lon), 
                                        sxm_fix_sprint(sPrint2, st->lat), 
                                        sxm_fix_sprint(sPrint3, st->distance));
#else
    cli_printf("    [%f, %f] (%f km)", st->lon, st->lat, st->distance);
#endif
    cli_printf("    Marque: %s", st->brand);
    cli_printf("        %s", st->name);
    cli_printf("        %s", st->address);
    cli_printf("        %s, %s %s", st->city, st->state, st->zip);
    cli_printf("        %s", st->phone);

    // prices for ALL fuel types are not necessarily known
    for  (i = 0; i < SXM_FUEL_MAX_TYPE; i++)
    {
        // if price is known for this fuel type
        if  (st->prices[i].known == TRUE)
        {
            cli_printf("    Essence %s.  %s: %s", 
                sxm_fuel_string_type(type, i), 
                ages[st->prices[i].age], st->prices[i].priceprint);
        }
        else
        {
            // price is not known for this fuel type
            cli_printf("    Essence %s.  %s: %s", 
                sxm_fuel_string_type(type, i), 
                "N/A", st->prices[i].priceprint);
        }
    }
    cli_printf("    Amen: %08x", st->amen);
    cli_printf("    Version: %d", st->version);
#else
    cli_printf("Fuel Station Number %d in Region %d", st->fsuid, st->region);
#if SXM_USE_FIX
    cli_printf("    [%s, %s] (%s miles)", sxm_fix_sprint(sPrint1, st->lon), 
                                        sxm_fix_sprint(sPrint2, st->lat), 
                                        sxm_fix_sprint(sPrint3, st->distance));
#else
    cli_printf("    [%f, %f] (%f miles)", st->lon, st->lat, st->distance);
#endif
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
                sxm_fuel_string_type(type, i), 
                ages[st->prices[i].age], st->prices[i].priceprint);
        }
        else
        {
            // price is not known for this fuel type
            cli_printf("    Type %d (%s).  Age %s   Price %s", 
                sxm_fuel_string_type(type, i), 
                "N/A", st->prices[i].priceprint);
        }
    }
    cli_printf("    Amen: %04x", st->amen);
    cli_printf("    Version: %d", st->version);
#endif
}

/*******************************************************************************
 *
 * Function    :  callback_fuel
 *
 * Description :  this routine is called whenever the service status of fuel changes.
 *
 * Parameters  :
 *
 * Returns     :  Nothing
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
 * Description :  this routine is called whenever one of the fuel regions being collected is updated.
 *
 * Parameters  :
 *
 * Returns     :  Nothing
 *
 * Note        :
 *
 ********************************************************************************/
static void fuel_updated(ptr req, ptr user) {

    UNUSED_VAR(req);
    UNUSED_VAR(user);

    cli_printf("Fuel collection updated");
    updated++;
}

/*******************************************************************************
 *
 * Function    :  fuel_main
 *
 * Description :  a main routine that runs the fuel service.
 *
 * Parameters  :
 *
 * Returns     :  Nothing
 *
 * Note        :
 *
 ********************************************************************************/
int fuel_main(int argc, char *argv[]) {
    int i, rc;
    SXMFLOAT dist1, dist2;
    SXMMBR mbr;
    SXMPoint point;
    SXMFuelStation st;
    ptr rv;
    SXMSxeVerNum sxe_ver_num;
    SXMStatus status;
// need some variables for displaying floating point numbers as strings for fixpoint processors
#if SXM_USE_FIX
    char sPrint1[SXM_FIXED_DISPLAY_BUFFER_SIZE], sPrint2[SXM_FIXED_DISPLAY_BUFFER_SIZE];
#endif
    SXMSdkConfig config;

    UNUSED_VAR(argc);
    UNUSED_VAR(argv);

    cli_printf("Running demonstration with SDK version");
    sxm_sdk_get_version(&sxe_ver_num);
    cli_printf("SXe Version Number (Major.Minor.Inc): %d.%d.%d",
         sxe_ver_num.major_ver,sxe_ver_num.minor_ver,sxe_ver_num.inc_ver);
    cli_printf("SXe Release Date:                     %d/%d/%d\n",
         sxe_ver_num.month,sxe_ver_num.day,sxe_ver_num.year);

    config.flags = SXM_SDK_CONFIG_LANGUAGE | SXM_SDK_CONFIG_UNIT;
#ifdef FRENCH
    config.lang = SXM_SDK_LANG_FRENCH;
    config.unit = SXM_SDK_UNIT_METRIC;
#else
    config.lang = SXM_SDK_LANG_ENGLISH;
    config.unit = SXM_SDK_UNIT_IMPERIAL;
#endif
    sxm_sdk_set_config(&config);

    //  start the SDK
    sxm_sdk_start(port_path, cli_makepath, cli_sxe_log, NULL);

#if !defined(SXM_USE_SMS)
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

    if ((rc = sxm_audio_start(fuel_callback_audio, &acbs, 0)) == SXM_E_OK) {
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

    //  start the fuel service,
    if ((rc = sxm_fuel_start(callback_fuel, 0)) != 0) {
        cli_sdk_error("sxm_fuel_start", rc);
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
    if  ((rc = sxm_fuel_request(&mbr, &point, fuel_updated, NULL, &rv)) != 0) {
        cli_sdk_error("sxm_fuel_request", rc);
        return rc;
    }

    sxm_fuel_point_closest(&point, &dist1);
    sxm_fuel_point_furthest(&point, &dist2);
#ifdef FRENCH
#if SXM_USE_FIX
    cli_printf("Collection Station data for between %skm and %skm away", sxm_fix_sprint(sPrint1, dist1), 
                                                                            sxm_fix_sprint(sPrint2, dist2));
#else
    cli_printf("Collection Station data for between %fkm and %fkm away", dist1, dist2);
#endif
#else
#if SXM_USE_FIX
    cli_printf("Collection Station data for between %s miles and %s miles away", sxm_fix_sprint(sPrint1, dist1), 
                                                                                    sxm_fix_sprint(sPrint2, dist2));
#else
    cli_printf("Collection Station data for between %f miles and %f miles away", dist1, dist2);
#endif
#endif

    //  now wait for something to happen (for 4 regions of data to be given to me)

    while (!updated)
        sxm_sleep(2);

    //  start to extract the data, using the same center value as before

    if  ((rc = sxm_fuel_begin(rv, NULL)) != 0) {
        cli_sdk_error("sxm_fuel_begin", rc);
        return rc;
    }
    
    //  display the closest 3 stations

    for  (i = 0; i < 3; i++) 
        if  (sxm_fuel_extract_station(rv, &st) == 0)
            show_station(&st);
        else
            cli_printf("No more stations in the list");

    // all done

    if  ((rc = sxm_fuel_end(rv)) != 0) {
        cli_sdk_error("sxm_fuel_end", rc);
        return rc;
    }

    //  we don't need the services any more, so

    if ((rc = sxm_fuel_remove(rv)) != 0) {
        cli_sdk_error("sxm_fuel_remove", rc);
        return rc;
    }
    if  ((rc = sxm_fuel_stop()) != 0) {
        cli_sdk_error("sxm_fuel_stop", rc);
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
