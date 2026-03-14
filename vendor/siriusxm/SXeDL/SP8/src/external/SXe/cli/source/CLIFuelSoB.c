/************************************************************************
 *
 *            CLI Swarm-Of-Bees Example
 *            =========================
 *
 *                                 Copyright 2013 Sirius XM Radio, Inc. 
 *                                                 All Rights Reserved. 
 *               Licensed Materials - Property of Sirius XM Radio, Inc. 
 *
 ************************************************************************/
#include <sxm_build.h>

#if SXM_USE_FUEL

#include <sxm_fuel.h>
#include "sxm_sdk_cli.h"
#if !SXM_USE_FIX
#include <math.h>           //  sin/cos
#endif

//  this variable is changed when data arrives from the Fuel Service
static int updated = 0;

// forward declaration of a global function
int fuel_sob_main(int argc, char *argv[]);

#if !defined(SXM_USE_SMS)
static SXMAudioCallbacks acbs;

/*******************************************************************************
 *
 * Function    :  fuel_callback_audio
 *
 * Description :  this routine is called whenever there is a audio state change, or module error.
 *
 * Parameters  :
 *          1  :  type = Item passed to the callback function.
 *          2  :  param = Item passed to the callback function.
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
#if SXM_USE_FIX
    char sPrint1[SXM_FIXED_DISPLAY_BUFFER_SIZE], sPrint2[SXM_FIXED_DISPLAY_BUFFER_SIZE], sPrint3[SXM_FIXED_DISPLAY_BUFFER_SIZE];
#endif

    cli_printf("Fuel Station Number %d in Region %d", st->id & 0xFFFF, st->id >> 16);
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

    cli_printf("    Amen: %04x", st->amen);
    cli_printf("    Version: %d", st->version);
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
 * Function    :  extract_and_sort
 *
 * Description :  extract up to 10 stations with prices, and sort them.
 *
 * Parameters  :
 *
 * Returns     :  Nothing
 *
 * Note        :
 *
 ********************************************************************************/
static void extract_and_sort(ptr rv) {
    int j = 0, k;
    SXMFuelStation st[10];
    SXMFuelStation *stack[10];

    while (j < 10)
    if  (sxm_fuel_extract_station(rv, &st[j]) != 0)
        break;
#if SXM_USE_FIX
    else if (st[j].prices[0].price == 0)
#else
    else if (st[j].prices[0].price < 0.001f /* 1/10 cent threshold */)
#endif
        continue;
    else {
        for  (k = j-1; k >= 0; k--)
        if  (stack[k]->prices[0].price > st[j].prices[0].price)
            stack[k+1] = stack[k];
        else
            break;
        stack[k+1] = &st[j];
        j++;
    }

    for  (k = 0; k < j; k++)
    show_station(stack[k]);
}

/*******************************************************************************
 *
 * Function    :  fuel_sob_main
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
int fuel_sob_main(int argc, char *argv[]) {
    int i, rc;
    SXMMBR mbr;
    SXMPoint point;
    SXMPoint curr;
    SXMStatus status;
#if SXM_USE_FIX
    SXMFLOAT theta = 0;
    char sPrint1[SXM_FIXED_DISPLAY_BUFFER_SIZE], sPrint2[SXM_FIXED_DISPLAY_BUFFER_SIZE];
#else
    // double is not normally used in SXe for performance issues, however this is just some example code and
    // performance is not an issue, so it is used here to calculate different random locations for the SOB
    // (Swarm Of Bees) demo.
    double theta = 0.0;
#endif
    ptr rv;

    UNUSED_VAR(argc);
    UNUSED_VAR(argv);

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
    point.lon = sxm_fix_real(-95, 36670);
    point.lat = sxm_fix_real(29, 75000);
    sxm_mbr_about(&mbr, &point, sxm_fix_real(20, 0));
#else
    point.lon = (SXMFLOAT)-95.3667;
    point.lat = (SXMFLOAT)29.75;
    sxm_mbr_about(&mbr, &point, 20.0);
#endif
    
    if  ((rc = sxm_fuel_request(&mbr, &point, fuel_updated, NULL, &rv)) != 0) {
        cli_sdk_error("sxm_fuel_request", rc);
        return rc;
    }

    //  now wait for something to happen (for a region of data to be given to me)

    while (updated < 1) {
        sxm_sleep(2);
    }

    //  walk around a 0.0833 degree radius circle, moving 6 degrees per minute
 
    for  (i = 0; i < 1800; i++) {
#if SXM_USE_FIX
        curr.lon = point.lon + sxm_fix_mul(sxm_fix_real(0, 8330), 
                                (sxm_fix_cos(sxm_fix_mul(theta, sxm_fix_div(sxm_fix_real(3, 14159), sxm_fix_real(180, 0))))));
        curr.lat = point.lat + sxm_fix_mul(sxm_fix_real(0, 8330), 
                                (sxm_fix_sin(sxm_fix_mul(theta, sxm_fix_div(sxm_fix_real(3, 14159), sxm_fix_real(180, 0))))));
#else
        curr.lon = point.lon + (SXMFLOAT)(0.0833*cos(theta*3.14159264/180.0));
        curr.lat = point.lat + (SXMFLOAT)(0.0833*(SXMFLOAT)sin(theta*3.14159264/180.0));
#endif
        //  start to extract the data, using the new center value

        if  ((rc = sxm_fuel_begin(rv, &curr)) != 0) {
            cli_sdk_error("sxm_fuel_begin", rc);
            return rc;
        }
    
        //  display the closest 10 stations to the current point
#if SXM_USE_FIX
        cli_printf("Time %d: === Moved to [%s, %s]", i, sxm_fix_sprint(sPrint1, curr.lon), sxm_fix_sprint(sPrint2, curr.lat));
         
#else
        cli_printf("Time %d: === Moved to [%f, %f]", i, curr.lon, curr.lat);
#endif

        extract_and_sort(rv);
    
        // all done
    
        if  ((rc = sxm_fuel_end(rv)) != 0) {
            cli_sdk_error("sxm_fuel_end", rc);
            return rc;
        }

#if SXM_USE_FIX
        theta += sxm_fix_real(6, 0);
#else
        theta += 6.0;
#endif
        if  (i > 0 && (i % 4) == 0) {
#if SXM_USE_FIX
            sxm_mbr_about(&mbr, &curr, sxm_fix_real(20, 0));
#else
            sxm_mbr_about(&mbr, &curr, 20.0);
#endif
            sxm_fuel_modify(rv, &mbr, NULL);
        }

        sxm_sleep(60);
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
    return 0;

}
#endif
