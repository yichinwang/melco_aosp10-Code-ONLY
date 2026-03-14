/************************************************************************
 *                                                                      *
 *            CLI MOVIE TIMES EXAMPLE                                   *
 *            =======================                                   *
 *                                                                      *
 *                                 Copyright 2014 Sirius XM Radio, Inc. *
 *                                                 All Rights Reserved. *
 *               Licensed Materials - Property of Sirius XM Radio, Inc. *
 *                                                                      *
 *    This is a complete example of Movie Times Processing as a         *
 *    stand-alone CLI function                                          *
 *                                                                      *
 ************************************************************************/
#include <sxm_build.h>

#if SXM_USE_MOVIES
#include <sxm_movies.h>
#include "sxm_sdk_cli.h"

//  this variable is changed when data arrives from the Movie Times Service
static int updated = 0;

// forward declaration of a global function
int movies_main(int argc, char *argv[]);

#if !defined(SXM_USE_SMS)
static SXMAudioCallbacks acbs;
//
//  this routine is called whenever there is a audio state change, or module error
//
static void movies_callback_audio(int type, int param) {
    cli_print_status("Audio", type, param);
}
#endif

//
//  this routine displays (prints) the details of a theater location
//  The same code as is used in the 'show' command
//

static char *amen_field = "UABN";
static char amen1_fld1[4][32] = {"Stadium Seating Unknown","Stadium Seating","Stadium Rocker Seating","No Stadium Seating"};

static void show_movie(SXMMovieObject *mv) 
{
    int runtime;

    cli_printf("    Title    : %s", mv->title);

    if (mv->runtime == 0)
        cli_printf("    Runtime  : %d (60 minutes or less)", mv->runtime);
    else if (mv->runtime >= 0x1F)
        cli_printf("    Runtime  : %d (3 hours and 35 minutes or more)", mv->runtime);
    else
    {
        runtime = (mv->runtime +12) * 5;
        cli_printf("    Runtime  : %d (%d hours and %d minutes)", mv->runtime, runtime/60,  runtime%60);
    }

    cli_printf("    Actors   : %s", mv->anames);
    cli_printf("    Synopsis : %s", mv->synopsis);
}

static void show_theater(SXMMovieTheater *loc)
{
    char ctemp[128];
#if SXM_USE_FIX
    char fb[SXM_FIXED_DISPLAY_BUFFER_SIZE];
#endif
    int mx, tx;
    SXMMovieObject movie;
    const char unit = (SXM_SDK_UNIT_METRIC == cli_get_unit()) ? 'K' : 'M';

    ctemp[0] = '\0';
    cli_prints(ctemp, "Theater THID %d in State %d", loc->id & 0xFFFF,
                    loc->id >> 16);
#if SXM_USE_FIX
    cli_prints(ctemp, "    [%s, ", sxm_fix_sprint(fb, loc->lon));
    cli_prints(ctemp,"%s] ", sxm_fix_sprint(fb, loc->lat));
    if (loc->distance != sxm_fix_int(-1))
    cli_prints(ctemp, " (%s %c)", sxm_fix_sprint(fb, loc->distance), unit);
#else
    cli_prints(ctemp, "    [%f, %f]", loc->lon, loc->lat);
    if (loc->distance > (SXMFLOAT) -1)
        cli_prints(ctemp, " (%f %c)", loc->distance, unit);
#endif
    cli_puts(ctemp);
    cli_printf("        %s", loc->name);
    cli_printf("        %s", loc->street);
    cli_printf("        %s, %s %s", loc->city, loc->st, loc->zip);
    cli_printf("        %s", loc->phone);

    //  interpret the amenity field in the correct order
    ctemp[0] = '\0';
    cli_prints(ctemp, "        Amen: 0x%04x = ", loc->amenity);
    for (mx = 14; mx >= 0; mx -= 2)
        cli_prints(ctemp, "%c", amen_field[(loc->amenity >> mx) & 3]);
    cli_puts(ctemp);
    cli_printf("        Amenities: %s", amen1_fld1[(loc->amenity >> 14) & 3]); // AM1: Field Position 1
    cli_printf("        Flags: 0x%04x", loc->user_flag);
    cli_printf("");

    if (loc->showc == 0) {
        cli_printf("**  Data is being collected for this location  **");
    }
    else {
        for (mx = 0; mx < loc->showc; mx++) {
            cli_printf("  Movie number [%d of %d]", mx + 1, loc->showc);
            cli_printf("    MVID     : %d", loc->show[mx].mvid);
            cli_printf("    Rating   : %s",
                            strlen(loc->show[mx].rating) ?
                                            loc->show[mx].rating :
                                            "Rating Unknown");

            if (loc->show[mx].tc == 0) {
                cli_printf("    Num Shows: Call Theater for show times.");
            }
            else {
                cli_printf("    Num Shows: %d", loc->show[mx].tc);
                for (tx = 0; tx < loc->show[mx].tc; tx++) {
                    SXMTime timeinfo;

                    sxm_time_decode(loc->show[mx].time[tx], &timeinfo);
                    sxm_time_strftime(ctemp, sizeof(ctemp), &timeinfo);
                    cli_printf("        %s", ctemp);
                }
            }

            // Display the movie info
            if (sxm_movies_get_movie(loc->show[mx].mvid, &movie) == SXM_E_OK) {
                show_movie(&movie);
            }
            cli_printf("");
        }
    }
}

//
//  this routine is called whenever the service status of movies changes
//
static void callback_movies(int type, int param) {
    cli_print_status("Movies", type, param);
}

//
//  this routine is called whenever one of the movie collections is updated
//
static void movies_updated(ptr req, ptr user) {

    UNUSED_VAR(req);
    UNUSED_VAR(user);

    cli_printf("Movie Times collection updated");
    updated++;
}

//
//  a main routine that runs the parking service
//
int movies_main(int argc, char *argv[]) {
    int i, rc;
    SXMMBR mbr;
    SXMPoint point;
    SXMMovieTheater th;
    ptr rv;
    SXMSxeVerNum sxe_ver_num;
    SXMStatus status;

    UNUSED_VAR(argc);
    UNUSED_VAR(argv);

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

    if ((rc = sxm_audio_start(movies_callback_audio, &acbs, 0)) == SXM_E_OK) {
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

    //  start the movies service,
    if ((rc = sxm_movies_start(callback_movies, 0)) != 0) 
    {
        cli_sdk_error("sxm_movies_start", rc);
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

    if  ((rc = sxm_movies_request(&mbr, &point, movies_updated, NULL, &rv)) != 0) 
    {
        cli_sdk_error("sxm_movies_request", rc);
        return rc;
    }

    //  now wait for something to happen (for data to be given to me)

    cli_printf("Waiting for movie data...");
    while (!updated)
        sxm_sleep(2);

    //  start to extract the data, using the same center value as before

    if ((rc = sxm_movies_begin(rv, NULL)) != 0)
    {
        cli_sdk_error("sxm_movies_begin", rc);
        return rc;
    }
    
    //  display the closest 3 locations

    for  (i = 0; i < 3; i++) 
        if  (sxm_movies_extract_theater(rv, &th) == 0)
            show_theater(&th);
        else
        {
            cli_printf("No more locations in the list");
            break;
        }

    // all done

    if  ((rc = sxm_movies_end(rv)) != 0) 
    {
        cli_sdk_error("sxm_movies_end", rc);
        return rc;
    }

    //  we don't need the services any more, so

    if ((rc = sxm_movies_remove(rv)) != 0) 
    {
        cli_sdk_error("sxm_movies_remove", rc);
        return rc;
    }
    if  ((rc = sxm_movies_stop()) != 0) 
    {
        cli_sdk_error("sxm_movies_stop", rc);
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
