/************************************************************************
 *                                                                      *
 *            CLI_MOVIES.C                                              *
 *            ============                                              *
 *                                                                      *
 *                                 Copyright 2013 Sirius XM Radio, Inc. *
 *                                                 All Rights Reserved. *
 *               Licensed Materials - Property of Sirius XM Radio, Inc. *
 *                                                                      *
 *    Test Program for the SXM Movies SDK                               *
 *                                                                      *
 ************************************************************************/
#include <sxm_build.h>
#if SXM_USE_MOVIES
#include <sxm_movies.h>
#include <sxm_sdk_cli.h>

static int update = 0;
static SXMMovieTheater stored[20];
static int extract_index = 0;

static SXMMoviePPOISpec ppois[SXM_MOVIES_PPOI_MAX];

static char *amen_field = "UABN";
static char amen1_fld1[4][32] = {"Stadium Seating Unknown","Stadium Seating","Stadium Rocker Seating","No Stadium Seating"};

extern int movies_main(int, char *[]);
static Value *help_command(CliParserDesc, int);

/*******************************************************************************
 *
 * Function    :  callback_movies
 *
 * Description :  Callback function called when the service needs to report some 
 *                  information after a successful start.
 * Parameters  :
 *          1  :  type = type of message, such as error or status
 *          2  :  param = parameter that may be passed to the callback
 *
 * Returns     :  Nothing
 *
 * Note        :
 *
 ********************************************************************************/
static void callback_movies(int type, int param) 
{
    cli_print_status("Movies", type, param);
}

/*******************************************************************************
 *
 * Function    :  movies_updated
 *
 * Description :  Callback function for when the request is updated.
 *                
 * Parameters  :
 *          1  :  req = handle to the extraction request 
 *          2  :  user = the extraction's usercx 
 *
 * Returns     :  Nothing
 *
 * Note        :
 *
 ********************************************************************************/
static void movies_updated(ptr req, ptr user) 
{
    UNUSED_VAR(req);
    UNUSED_VAR(user);

    cli_printf("Movie collection updated");
    update = 1;
}

/*******************************************************************************
 *
 * Function    :  movies_ppoi_updated
 *
 * Description :  Callback function for when the ppoi request is updated.
 *                
 * Parameters  :
 *          1  :  req = handle to the extraction request 
 *          2  :  user = the extraction's usercx 
 *
 * Returns     :  Nothing
 *
 * Note        :
 *
 ********************************************************************************/
static void movies_ppoi_updated(ptr user, byte flags) {

    cli_printf("Movie theater PPOI collection updated [user: %p, flags: %0x]", user, flags);
}

/*******************************************************************************
 *
 * Function    :  show_movie
 *
 * Description :  Displays movie details returned from an extraction.
 *
 * Parameters  :
 *          1  :  mv = Movie information returned from extraction
 *
 * Returns     :  Nothing
 *
 * Note        :
 *
 ********************************************************************************/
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


/*******************************************************************************
 *
 * Function    :  show_theater
 *
 * Description :  Displays theater information returned from an extraction.
 *
 * Parameters  :
 *          1  :  loc = Theater information returned from extraction
 *          2  :  isPOIExtract = 1 if POI extraction
 *
 * Returns     :  Nothing
 *
 * Note        :
 *
 ********************************************************************************/
static void show_theater(SXMMovieTheater *loc, int isPOIExtract) 
{
    char ctemp[128];
#if SXM_USE_FIX
    char fb[SXM_FIXED_DISPLAY_BUFFER_SIZE];
#endif
    int mx, tx;   
    SXMMovieObject movie;
    const char unit = (SXM_SDK_UNIT_METRIC == cli_get_unit()) ? 'K' : 'M';

    ctemp[0] = '\0';
    cli_prints(ctemp, "Theater THID %d in State %d", loc->id & 0xFFFF, loc->id >> 16);
#if SXM_USE_FIX
    cli_prints(ctemp, "    [%s, ", sxm_fix_sprint(fb, loc->lon));
    cli_prints(ctemp,"%s] ", sxm_fix_sprint(fb, loc->lat));
    if (loc->distance != sxm_fix_int(-1))
        cli_prints(ctemp, " (%s %c)", sxm_fix_sprint(fb, loc->distance), unit);
#else
    cli_prints(ctemp, "    [%f, %f]", loc->lon, loc->lat);    
    if (loc->distance > (SXMFLOAT)-1)
        cli_prints(ctemp, " (%f %c)", loc->distance, unit);
#endif
    cli_puts(ctemp);
    cli_printf("        %s", loc->name);
    cli_printf("        %s", loc->street);
    cli_printf("        %s, %s %s", loc->city, loc->st, loc->zip);
    cli_printf("        %s", loc->phone);

    //  interpret the amenity field in the correct order
    ctemp[0] = '\0';
    cli_prints(ctemp, "        Amen: 0x%04x = ", loc->amenity );
    for  (mx = 14; mx >= 0; mx -= 2)
        cli_prints(ctemp, "%c", amen_field[(loc->amenity >> mx) & 3]);
    cli_puts(ctemp);
    cli_printf("        Amenities: %s", amen1_fld1[(loc->amenity >> 14) & 3]);   // AM1: Field Position 1
    cli_printf("        Flags: 0x%04x", loc->user_flag);
    cli_printf("");
    
    if ( loc->showc == 0)
    {
        if (!isPOIExtract)
            cli_printf("**  Data is being collected for this location  **");
    }
    else
        for  (mx = 0; mx < loc->showc; mx++)
        {
            cli_printf("  Movie number [%d of %d]", mx+1, loc->showc);
            cli_printf("    MVID     : %d", loc->show[mx].mvid);
            cli_printf("    Rating   : %s", strlen(loc->show[mx].rating)?loc->show[mx].rating:"Rating Unknown");
        
            if (loc->show[mx].tc == 0)
                cli_printf("    Num Shows: Call Theater for show times.");
            else
            {
                cli_printf("    Num Shows: %d", loc->show[mx].tc);
                for  (tx = 0; tx < loc->show[mx].tc; tx++)
                {
                    SXMTime timeinfo;
                    sxm_time_decode(loc->show[mx].time[tx], &timeinfo);
                    // Feb 13 15:46:11 2013
                    sxm_time_strftime(ctemp, sizeof(ctemp), &timeinfo);
                    cli_printf("        %s", ctemp);                   
                }
            }

            // Display the movie info
            if  ( sxm_movies_get_movie(loc->show[mx].mvid, &movie) == SXM_E_OK) 
                show_movie(&movie);

            cli_printf("");
        }
}


/************************************************************************
 *                                                                      *
 *            Commands                                                  *
 *            ========                                                  *
 *                                                                      *
 ************************************************************************/
/*******************************************************************************
 *
 * Function    :  movies_begin_command
 *
 * Description :  Begins an extraction.
 *
 * Parameters  :
 *          1  :  si = index for the command parameters
 *
 * Returns     :  Value indicating success or failure of the request command.
 *
 * Note        :
 *
 ********************************************************************************/
static Value *movies_begin_command(CliParserDesc parserDesc, int si) 
{
    ptr handle;
    int rc;
    SXMPoint *point = NULL;

    ARG_HANDLE(0, movies_begin, VALUE_HANDLE_MOVIES_REQ, handle);

    point = (SXMPoint *)cli_parser_get_object_subtype(parserDesc, si + 1,
                                                      VALUE_OBJECT_POINT);

    extract_index = 0;

    if ((rc = sxm_movies_begin(handle, point)) != 0)
        cli_sdk_error("sxm_movies_begin", rc);

    CLI_RET_INT(rc);
}

/*******************************************************************************
 *
 * Function    :  movies_end_command
 *
 * Description :  Ends an extraction.
 *
 * Parameters  :
 *          1  :  si = index for the command parameters
 *
 * Returns     :  Value indicating success or failure of the request command.
 *
 * Note        :
 *
 ********************************************************************************/
static Value *movies_end_command(CliParserDesc parserDesc, int si)
{
    ptr handle;
    int rc;

    ARG_HANDLE(0, movies_end, VALUE_HANDLE_MOVIES_REQ, handle);

    if ((rc = sxm_movies_end(handle)) != SXM_E_OK)
        cli_sdk_error("sxm_movies_end", rc);
    CLI_RET_INT(rc);
}

/*******************************************************************************
 *
 * Function    :  movies_extract_command
 *
 * Description :  Extracts the next available Theater Location.
 *
 * Parameters  :
 *          1  :  si = index for the command parameters
 *
 * Returns     :  Value indicating success or failure of the request command.
 *
 * Note        :
 *
 ********************************************************************************/
static Value *movies_extract_command(CliParserDesc parserDesc, int si)
{
    SXMMovieTheater loc;
    ptr handle;
    int rc;

    ARG_HANDLE(0, movies_extract, VALUE_HANDLE_MOVIES_REQ, handle);

    if ((rc = sxm_movies_extract_theater(handle, &loc)) == SXM_E_OK)
    {
        show_theater(&loc, 0);

        if  (extract_index < 20)
            memcpy(&stored[extract_index], &loc, sizeof(SXMMovieTheater));
    } 
    else 
        cli_printf("No more theaters in the list");

    extract_index++;
    CLI_RET_INT(rc);
}


/*******************************************************************************
 *
 * Function    :  movies_mbr_command
 *
 * Description :  Retrieves the actual MBR in use for a request.
 *
 * Parameters  :
 *          1  :  si = index for the command parameters
 *
 * Returns     :  Value indicating success or failure of the request command.
 *
 * Note        :
 *
 ********************************************************************************/
static Value *movies_mbr_command(CliParserDesc parserDesc, int si) 
{
    int rc;
    ptr handle;
    SXMMBR mbr;

    ARG_HANDLE(0, movies_get_mbr, VALUE_HANDLE_MOVIES_REQ, handle);

    rc = sxm_movies_get_mbr(handle, &mbr);
    if (rc == SXM_E_OK) 
    {
        SXMMBR *p = HEAPNEW(SXMMBR);
        *p = mbr;
        CLI_RET_OBJECT(VALUE_OBJECT_MBR, p);
    }
    else 
    {
        cli_sdk_error("sxm_movies_get_mbr", rc);
        CLI_RET_ERROR(rc);
    }
}


/*******************************************************************************
 *
 * Function    :  movies_movie_command
 *
 * Description :  Retrieves a movie description by mvid.
 *
 * Parameters  :
 *          1  :  si = index for the command parameters
 *
 * Returns     :  Value indicating success or failure of the request command.
 *
 * Note        :
 *
 ********************************************************************************/
static Value *movies_movie_command(CliParserDesc parserDesc, int si) 
{
    SXMMovieObject movie;
    int rc;
    int mvid;

    // First Parameter
    cli_parser_get_int(parserDesc, si, &mvid);

    if (mvid > 255)
    {
        cli_parser_error("Invalid movie ID argument: %d", mvid);
        CLI_RET_ERROR(PARSE_E_ARG);
    }

    rc = sxm_movies_get_movie((byte)mvid, &movie);
    if (rc == SXM_E_OK)
        show_movie(&movie);
    else
        cli_sdk_error("sxm_movies_get_movie", rc);

    CLI_RET_INT(rc);
}

/*******************************************************************************
 *
 * Function    :  movies_debug_command
 *
 * Description :  Sets the debug level for the Movies service. 
 *
 * Parameters  :
 *          1  :  si = index for the command parameters
 *
 * Returns     :  Value indicating success or failure of the request command.
 *
 * Note        :
 *
 ********************************************************************************/
static Value *movies_debug_command(CliParserDesc parserDesc, int si) 
{
    int rc = 0;

    // First Parameter
    cli_parser_get_debug_level(parserDesc, si, &rc);

    rc = sxm_movies_set_debug(rc);
    if (rc != SXM_E_OK)
        cli_sdk_error("sxm_movies_set_debug", rc);

    CLI_RET_INT(rc);
}

/*******************************************************************************
 *
 * Function    :  movies_demo_command
 *
 * Description :  Runs the demonstration code for the Movies service. 
 *
 * Parameters  :
 *          1  :  si = index for the command parameters
 *
 * Returns     :  Value indicating success or failure of the request command.
 *
 * Note        :
 *
 ********************************************************************************/
static Value *movies_demo_command(CliParserDesc parserDesc, int si) {
    UNUSED_VAR(si);

    CLI_RET_INT(movies_main(0, NULL));
}

/*******************************************************************************
 *
 * Function    :  movies_remove_command
 *
 * Description :  Deletes an existing extraction request. 
 *
 * Parameters  :
 *          1  :  si = index for the command parameters
 *
 * Returns     :  Value indicating success or failure of the request command.
 *
 * Note        :
 *
 ********************************************************************************/
static Value *movies_remove_command(CliParserDesc parserDesc, int si) 
{
    ptr handle;
    int rc;

    ARG_HANDLE(0, movies_remove, VALUE_HANDLE_MOVIES_REQ, handle);

    if ((rc = sxm_movies_remove(handle)) != SXM_E_OK)
    {
        cli_sdk_error("sxm_movies_remove", rc);
    }

    CLI_RET_INT(rc);
}

/*******************************************************************************
 *
 * Function    :  movies_request_command
 *
 * Description :  Starts an extraction for a given mbr (and optional point). 
 *
 * Parameters  :
 *          1  :  si = index for the command parameters
 *
 * Returns     :  Value indicating success or failure of the request command.
 *
 * Note        :  If point is ommitted, a center point is calculated.
 *
 ********************************************************************************/
static Value *movies_request_command(CliParserDesc parserDesc, int si) 
{
    SXMMBR *mbr = NULL;
    SXMPoint *point = NULL;
    ptr rv;
    int rc;

    // First Parameter
    mbr = (SXMMBR *)cli_parser_get_object_subtype(parserDesc, si,
                                                  VALUE_OBJECT_MBR);
    if (!mbr)
    {
        cli_parser_error("First argument to request must be MBR");
        CLI_RET_ERROR(PARSE_E_ARG);
    }

    // Second Parameter
    point = (SXMPoint *)cli_parser_get_object_subtype(parserDesc, si+1,
                                                      VALUE_OBJECT_POINT);

    update = 0;

    if ((rc = sxm_movies_request(mbr, point, movies_updated, NULL, &rv)) != 0)
    {
        cli_sdk_error("sxm_movies_request", rc);
        rv = NULL;
    }

    CLI_RET_HANDLE(VALUE_HANDLE_MOVIES_REQ, rv);
}

/*******************************************************************************
 *
 * Function    :  movies_modify_command
 *
 * Description :  Modifies the mbr and/or point of an existing extraction. 
 *
 * Parameters  :
 *          1  :  si = index for the command parameters
 *
 * Returns     :  Value indicating success or failure of the request command.
 *
 * Note        :  If mbr or point is ommitted, existing is used.
 *
 ********************************************************************************/
static Value *movies_modify_command(CliParserDesc parserDesc, int si) 
{
    SXMMBR *mbr = NULL;
    SXMPoint *point = NULL;
    ptr handle;
    Value *v = NULL;
    int rc;

    ARG_HANDLE(0, movies_modify, VALUE_HANDLE_MOVIES_REQ, handle);

    // Second Parameter
    v = cli_parser_get(parserDesc, si + 1);
    if (v)
    {
        if  (v->subtype == VALUE_OBJECT_MBR)
            mbr = (SXMMBR *)v->v.p;
        else if (v->subtype == VALUE_OBJECT_POINT)
            point = (SXMPoint *)v->v.p;
    }

    // Third Parameter
    v = cli_parser_get(parserDesc, si + 2);
    if (v)
    {
        if  (v->subtype == VALUE_OBJECT_MBR)
            mbr = (SXMMBR *)v->v.p;
        else if (v->subtype == VALUE_OBJECT_POINT)
            point = (SXMPoint *)v->v.p;
    }

    update = 0;
    if ((rc = sxm_movies_modify(handle, mbr, point)) != 0)
        cli_sdk_error("sxm_movies_modify", rc);
    
    CLI_RET_INT(rc);
}

/*******************************************************************************
 *
 * Function    :  movies_poi_begin_command
 *
 * Description :  Begins an poi extraction.
 *
 * Parameters  :
 *          1  :  si = index for the command parameters
 *
 * Returns     :  Value indicating success or failure of the request command.
 *
 * Note        :
 *
 ********************************************************************************/
static Value *movies_poi_begin_command(CliParserDesc parserDesc, int si) 
{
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
    
    if  ((rc = sxm_movies_poi_begin(mbr, filter)) != SXM_E_OK) {
        cli_sdk_error("sxm_movies_poi_begin", rc);
    }

    CLI_RET_INT(rc);
}

/*******************************************************************************
 *
 * Function    :  movies_poi_end_command
 *
 * Description :  Ends an poi extraction.
 *
 * Parameters  :
 *          1  :  si = index for the command parameters
 *
 * Returns     :  Value indicating success or failure of the request command.
 *
 * Note        :
 *
 ********************************************************************************/
static Value *movies_poi_end_command(CliParserDesc parserDesc, int si) 
{
    int rc;
    UNUSED_VAR(si);

    if ((rc = sxm_movies_poi_end()) != SXM_E_OK)
        cli_sdk_error("sxm_movies_end", rc);
    CLI_RET_INT(rc);
}

/*******************************************************************************
 *
 * Function    :  movies_poi_extract_command
 *
 * Description :  Extracts the next available poi Theater Location.
 *
 * Parameters  :
 *          1  :  si = index for the command parameters
 *
 * Returns     :  Value indicating success or failure of the request command.
 *
 * Note        :
 *
 ********************************************************************************/
static Value *movies_poi_extract_command(CliParserDesc parserDesc, int si) 
{
    SXMMovieTheater loc;
    int rc;
    UNUSED_VAR(si);

    if  ((rc = sxm_movies_poi_extract_theater(&loc)) == SXM_E_OK) {
        show_theater(&loc, 1);
    } else 
        cli_printf("No more locations in the list");
    CLI_RET_INT(rc);
}

/*******************************************************************************
 *
 * Function    :  movies_ppoi_remove_command
 *
 * Description :  Clears the ppoi list for the service.
 *
 * Parameters  :
 *          1  :  si = index for the command parameters
 *
 * Returns     :  Value indicating success or failure of the request command.
 *
 * Note        :
 *
 ********************************************************************************/
static Value *movies_ppoi_remove_command(CliParserDesc parserDesc, int si) 
{
    int rc;
    UNUSED_VAR(si);

    if ((rc = sxm_movies_set_ppoi_list(0, NULL, NULL, NULL)) == SXM_E_OK)
    {
        cli_printf("PPOI list has been removed");
    }
    else
    {
        cli_sdk_error("sxm_movies_set_ppoi_list", rc);
    }
    CLI_RET_INT(rc);
}

/*******************************************************************************
 *
 * Function    :  movies_ppoi_set_command
 *
 * Description :  Sets the ppoi list for the service.
 *
 * Parameters  :
 *          1  :  si = index for the command parameters
 *
 * Returns     :  Value indicating success or failure of the request command.
 *
 * Note        :
 *
 ********************************************************************************/
static Value *movies_ppoi_set_command(CliParserDesc parserDesc, int si) 
{
    int rc = SXM_E_OK, ret;
    uint ppois_count = 0;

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
        rc =  sxm_movies_set_ppoi_list(ppois_count, &ppois[0], movies_ppoi_updated, NULL);
        if (rc == SXM_E_OK)
        {
            cli_printf("PPOI list of %u items has been set", ppois_count);
        }
    }
    if (rc != SXM_E_OK)
    {
        cli_sdk_error("sxm_movies_set_ppoi_list", rc);
    }
    CLI_RET_INT(rc);
}

/*******************************************************************************
 *
 * Function    :  movies_show_command
 *
 * Description :  Displays information on a collected extraction previously
 *                aquired from an extraction. (Does not use SDK api) 
 *
 * Parameters  :
 *          1  :  si = index for the command parameters
 *
 * Returns     :  Value indicating success or failure of the request command.
 *
 * Note        :  
 *
 ********************************************************************************/
static Value *movies_show_command(CliParserDesc parserDesc, int si) 
{
    int index = 0;

    cli_parser_get_int(parserDesc, si, &index);
    if (index < 0 || index >= 20)
    {
        cli_parser_error("movies_show: invalid index");
        CLI_RET_ERROR(PARSE_E_ARG);
    }

    show_theater(&stored[index], 0);
    CLI_RET_INT(SXM_E_OK);
}

/*******************************************************************************
 *
 * Function    :  movies_start_command
 *
 * Description :  Starts the movie service.
 *
 * Parameters  :
 *          1  :  si = index for the command parameters
 *
 * Returns     :  Value indicating success or failure of the request command.
 *
 * Note        :  
 *
 ********************************************************************************/
static Value *movies_start_command(CliParserDesc parserDesc, int si) 
{
    int rc;
    int level = 0;

    cli_parser_get_debug_level(parserDesc, si, &level);
    if ((rc = sxm_movies_start(callback_movies, level)) != 0)
        cli_sdk_error("sxm_movies_start", rc);
    else
        cli_stoplist_push(sxm_movies_stop);
    CLI_RET_INT(rc);
}

/*******************************************************************************
 *
 * Function    :  movies_status_command
 *
 * Description :  Returns the current status of the movie service
 *
 * Parameters  :
 *          1  :  si = index for the command parameters
 *
 * Returns     :  Value indicating success or failure of the request command.
 *
 * Note        :  
 *
 ********************************************************************************/
static Value *movies_status_command(CliParserDesc parserDesc, int si)
{
    SXMStatus status;
    int rc = sxm_movies_status(&status);

    UNUSED_VAR(si);

    if (rc != SXM_E_OK)
    {
        cli_sdk_error("sxm_movies_status", rc);
    }
    else
    {
        show_status(&status);
    }

    CLI_RET_INT(rc);
}

/*******************************************************************************
 *
 * Function    :  movies_stop_command
 *
 * Description :  Stops the movie service.
 *
 * Parameters  :
 *          1  :  si = index for the command parameters
 *
 * Returns     :  Value indicating success or failure of the request command.
 *
 * Note        :  
 *
 ********************************************************************************/
static Value *movies_stop_command(CliParserDesc parserDesc, int si) 
{
    int rc;

    UNUSED_VAR(si);

    if ((rc = sxm_movies_stop()) != SXM_E_OK)
        cli_sdk_error("sxm_movies_stop", rc);
    else
        cli_stoplist_remove(sxm_movies_stop);
    CLI_RET_INT(rc);
}

/*******************************************************************************
 *
 * Function    :  movies_wait_command
 *
 * Description :  Waits for the update callback to fire.
 *
 * Parameters  :
 *          1  :  si = index for the command parameters
 *
 * Returns     :  Value indicating success or failure of the request command.
 *
 * Note        :  
 *
 ********************************************************************************/
static Value *movies_wait_command(CliParserDesc parserDesc, int si) 
{
    UNUSED_VAR(si);

    while (update == 0)
        sxm_sleep(1);
    CLI_RET_INT(0);
}

/*******************************************************************************
 *
 * Function    :  movies_version_command
 *
 * Description :  Returns the current version number of the database file.
 *
 * Parameters  :
 *          1  :  si = index for the command parameters
 *
 * Returns     :  Value indicating success or failure of the request command.
 *
 * Note        :  
 *
 ********************************************************************************/
static Value *movies_version_command(CliParserDesc parserDesc, int si) 
{
    int ret;
    uint ver;

    UNUSED_VAR(si);

    ret = sxm_movies_get_version(&ver);
    if (ret == SXM_E_OK)
        cli_printf("Version is %d", ver);
    else
        cli_sdk_error("sxm_movies_get_version", ret);

    CLI_RET_INT(ret);
}


static Prefix commands[] = 
{
    {"begin", movies_begin_command, "[req] [point].  start an extraction"},
    {"debug", movies_debug_command, "[debug].  change the debug level on the movies module"},
    {"demo", movies_demo_command, ".  run the movies demonstration code"},
    {"end", movies_end_command, "[req].  end an extraction"},
    {"extract", movies_extract_command, "[req].  extract and display a theater"},
    {"help", help_command, "print this text"},
    {"mbr", movies_mbr_command, "[req]. the actual collection MBR"},
    {"modify", movies_modify_command, "[req] [mbr] [point].  modify an movie request"},
    {"movie", movies_movie_command, "[mvid].  retrieve a movie description by mvid"},
    {"poi_begin", movies_poi_begin_command, "[mbr] [<number>,/ppoi,/col,/ext]. start poi extraction"}, 
    {"poi_end", movies_poi_end_command, ". end poi extraction"},
    {"poi_extract", movies_poi_extract_command, ". extract and display a poi theater location"},
    {"ppoi_remove", movies_ppoi_remove_command, ". remove list of PPOI"},
    {"ppoi_set", movies_ppoi_set_command, "<id1> <id1_flags> <id2> <id2_flags> ... set list of PPOI"},
    {"remove", movies_remove_command, "[req].  remove a request"},
    {"request", movies_request_command, "[mbr] [point].  start a movie request"},
    {"show", movies_show_command, "[N].  show the Nth retrieved theater location"},
    {"start", movies_start_command, "[debug].  start the movies service"},
    {"status", movies_status_command, "show the status of the movies module"},
    {"stop", movies_stop_command, "stop the movies service"},
    {"version", movies_version_command, "show baseline version"},
    {"wait", movies_wait_command, "wait for a status update"},
    {NULL, NULL, NULL}
};

/*******************************************************************************
 *
 * Function    :  help_command
 *
 * Description :  Display help info for movies command.
 *
 * Parameters  :
 *          1  :  i = index for the command parameters
 *
 * Returns     :  NULL
 *
 * Note        :  
 *
 ********************************************************************************/
static Value *help_command(CliParserDesc parserDesc, int si)
{
    UNUSED_VAR(parserDesc);
    UNUSED_VAR(si);

    cli_print_help(commands);
    return NULL;
}

Value *cli_movies_command(CliParserDesc parserDesc, int si)
{
    return cli_parser_dispatch(parserDesc, "movies", si, commands);
}
#endif
