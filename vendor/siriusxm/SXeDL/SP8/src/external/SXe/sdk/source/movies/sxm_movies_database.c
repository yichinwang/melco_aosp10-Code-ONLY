/************************************************************************
 *                                                                      *
 *            SXM_MOVIES_DATABASE.C                                     *
 *            =====================                                     *
 *                                                                      *
 *                                 Copyright 2014 Sirius XM Radio, Inc. *
 *                                                 All Rights Reserved. *
 *               Licensed Materials - Property of Sirius XM Radio, Inc. *
 *                                                                      *
 *    The baseline file for movies theaters and rating system           *
 *                                                                      *
 *    The file is organized as a transaction file with an 4k blocksize  *
 *    So the first block is the transaction block.                      *
 *                                                                      *
 *    The root block is 2048 4-byte entries: first for Ratings, 127 per *
 *    state, the rest are unused.                                       * 
 *    Each entry is:                                                    *
 *        offset of first data block : 2 bytes                          *
 *        number of data blocks : 2 bytes                               *
 *                                                                      *
 *    The data blocks for each state comprise a header followed by      *
 *    a variable number of variable length records.  The index into the *
 *    record is the THID used to identify the theater                   *
 *    Header                                                            *
 *        number of records in data block : 4 bytes                     *
 *        offset to record [number of records] * 4 bytes                *
 *    Record                                                            *
 *        longitude in fixpoint : 4 bytes                               *
 *        latitude in fixpoint : 4 bytes                                *
 *        version of record : 2 bytes                                   *
 *        amenity fields : 2 bytes                                      *
 *        theater name : String                                         *
 *        theater address : String                                      *
 *        city : String                                                 *
 *        state : String                                                *
 *        zip : String                                                  *
 *        phone : String                                                *
 *                                                                      *
 *    The next record is then aligned to the next int boundary.         *
 *                                                                      *
 *    Entry[0] points to the ratings system data. The layout is:        *
 *    Ratings                                                           *
 *        RSys Ver : 1 byte                                             *
 *        SCode Table[8] : 1360 bytes                                   *
 *    SCode Table                                                       *
 *        SCode : String [fixed 10 bytes]                               *
 *        RCode Table[16] : 160 bytes                                   *
 *    RCode Table                                                       *
 *        RCode : String [fixed 10 bytes]                               *
 *                                                                      *
 ************************************************************************/

#define DEBUG_TAG "movies"

#include "sxm_movies_internal.h"

static MovieService *service = NULL;

/*******************************************************************************
 *
 * Function    :  sxm_movies_get_rating_from_baseline
 *
 * Description :  Returns the current movie rating for a MVID.
 *
 * Parameters  : 
 *          1  :  mvid = movie ID
 *          2  :  rmap = Rating Map ID
 *          3  :  rcode_x = Rcode exception if specified in Movie Times Payload
 *          4  :  pRating = Output string containing the rating for this movie.
 *          5  :  bufSize = Size of the buffer pointed by pRating parameter.
 *
 * Returns     :  Nothing
 *
 * Note        :  Will return blank if not defined.
 *
 ********************************************************************************/
void sxm_movies_get_rating_from_baseline(byte mvid,
                                         byte rmap,
                                         byte rcode_x,
                                         char *pRating,
                                         size_t bufSize)
{
    int ix;
    byte scode, rcode;
    pRating[0] = 0;

    LOCK(service->grid.dbmutex);
    
    if (service->pRatings && (service->pData->p2.mvdesc->rsys_ver == service->pRatings[0]))
    {
        for (ix=0; ix < service->pData->p2.mvdesc->num_rmaps; ix++)
            if (rmap == service->pData->p2.mvdesc->rmap[ix].rmapid)
            {
                scode = service->pData->p2.mvdesc->rmap[ix].scode;
                if (rcode_x != 0xFF)
                    rcode = rcode_x;
                else
                    rcode = service->pData->p2.mvdesc->Movie[service->xref[mvid]].rcode[ix];

                if ( scode <= MOVIES_MAX_SCODE && rcode <= MOVIES_MAX_RCODE )
                {
                    byte * dp = service->pRatings + 1 + (scode * MOVIES_RATINGS_ROW_SZ);
                    dp += MOVIES_MAX_SCODE_TEXT + (rcode * MOVIES_MAX_RCODE_TEXT);
                    if ( *dp != 0)
                    {
                        strncpy(pRating, (char*)dp, bufSize - 1);
                        pRating[bufSize - 1] = '\0';
                    }
                }

                break;
            }
    }

    UNLOCK(service->grid.dbmutex);
}

/*******************************************************************************
 *
 * Function    :  sxm_movies_database_start
 *
 * Description :  Starts the state grid service and loads the Rating System.
 *
 * Parameters  : 
 *          1  :  fs - Pointer to the service structure for Movies.
 *          2  :  version - A version of opened database
 *
 * Returns     :  SXM_E_OK - Success
 *             :  SXM_E_NO_STATES - No states DB
 *             :  SXM_E_BAD_STATES - The states Db file is corrupted
 *             :  SXM_E_NOENT - TFile failed to open
 *             :  SXM_E_CORRUPT - TFile corrupted
 *
 * Note        :  Loads the TFile for movie theater locations.
 *
 ********************************************************************************/
int sxm_movies_database_start(MovieService *fs, uint *version)
{
    int rc;
    ushort *dbroot;

    service = fs;
    ENTER_DBF(":fs=%p, version=%p", fs, version);

    service->grid.service = MOVIES_SERVICE_NAME;
    service->grid.dbname = MOVIES_SERVICE_DATABASE_NAME;
    service->grid.format = MOVIES_SERVICE_NAME;
    service->grid.schema = MOVIES_TFILE_SCHEMA_VERSION;

    rc = sxm_stategrid_database_start(&service->grid, version);
    if (rc != SXM_E_OK) 
    {
        ERROR_DBF("Failed to open movies database file");
        service = NULL;
        LEAVE_DBF("%s", sxm_sdk_format_result(rc));
        return rc;
    }

    dbroot = sxm_tfile_root(service->grid.dbfile);

    service->pRatings = (byte*)sxm_tfile_alloc_and_read(service->grid.dbfile,
                                                        dbroot[0],
                                                        dbroot[1],
                                                        NULL, &rc);
    if (service->pRatings == NULL) 
    {
        DEBUG_DBF("Failed to retrieve ratings system.");
        sxm_movies_database_stop();
        service = NULL;
        LEAVE_DBF("%s", sxm_sdk_format_result(SXM_E_CORRUPT));
        return SXM_E_CORRUPT;
    }

    DEBUG_DBF("version=%u", *version);

    LEAVE_DBF("%s", sxm_sdk_format_result(rc));
    return rc;
}

/*******************************************************************************
 *
 * Function    :  sxm_movies_database_stop
 *
 * Description :  Closes open TFiles for the service
 *
 * Parameters  :  None
 *
 * Returns     :  Nothing
 *
 * Note        :  
 *
 ********************************************************************************/
void sxm_movies_database_stop( void )
{
    if (service)
    {
        ENTER_DBF("");
        if (service->grid.dbfile)
        {
            sxm_tfile_close(service->grid.dbfile);
        }
        if (service->pRatings)
        {
            sxe_free(service->pRatings);
            service->pRatings = NULL;
        }

        sxm_stategrid_database_stop();
        LEAVE_DBF("");
    }
}

/*******************************************************************************
 *
 * Function    :  sxm_movies_database_restart
 *
 * Description :  Restarts the state grid service and loads the Rating System.
 *
 * Parameters  :  None
 *
 * Returns     :  SXM_E_OK - Database restarted 
 *
 * Note        :  
 *
 ********************************************************************************/
int sxm_movies_database_restart( void )
{
    int rc = SXM_E_STATE;

    ENTER_DBF("");

    if  (service)
    {
        LOCK(service->grid.dbmutex);

        rc = sxm_stategrid_database_restart(&service->grid, &service->db_version);

        if (rc == SXM_E_OK) {
            ushort *dbroot;

            if (service->pRatings) {
                sxe_free(service->pRatings);
                service->pRatings = NULL;
            }

            dbroot = sxm_tfile_root(service->grid.dbfile);
            service->pRatings = (byte*)sxm_tfile_alloc_and_read(service->grid.dbfile,
                                                                dbroot[0],
                                                                dbroot[1],
                                                                NULL, &rc);
            if (service->pRatings == NULL) {
                ERROR_DBF("Failed to retrieve ratings system.");
                sxm_movies_database_stop();
                rc = SXM_E_CORRUPT;
            }
        }

        UNLOCK(service->grid.dbmutex);

    }

    LEAVE_DBF("%s", sxm_sdk_format_result(rc));
    return rc;
}
