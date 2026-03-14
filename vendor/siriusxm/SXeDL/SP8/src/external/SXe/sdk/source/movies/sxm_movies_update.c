/************************************************************************
 *                                                                      *
 *            SXM_MOVIES_UPDATE.C                                       *
 *            ===================                                       *
 *                                                                      *
 *    Apply the update file to the saved database                       *
 *                                                                      *
 ************************************************************************/

#define DEBUG_TAG "movies"

#include "sxm_movies_internal.h"

/* Special debug macros */
#define SXM_MOVIES_LOG_RFD_DATA_COMPLETE(_fileName, _updateVersion) \
    EVENT_UPD("PROCESSED UPDATE: %s (VERSION %u)", (_fileName), (_updateVersion))

#define MOVIES_UPDATE_PROTOCOL_VER    1

#define MOVIES_UPDATE_NONE            0x0
#define MOVIES_UPDATE_THEATER_ONLY    0x1
#define MOVIES_UPDATE_RSYS_ONLY       0x2
#define MOVIES_UPDATE_THEATER_RSYS    0x3

#define MOVIES_UTYPE_DELETE           0x0
#define MOVIES_UTYPE_NEW              0x1
#define MOVIES_UTYPE_MODIFY           0x2
#define MOVIES_UTYPE_EOL              0x3

#define MOVIES_UPDATE_FIXED_SZ        (12)
#define MOVIES_UPDATE_NAME_SZ         (31)
#define MOVIES_UPDATE_STREET_SZ       (31)
#define MOVIES_UPDATE_CITY_SZ         (31)
#define MOVIES_UPDATE_ZIP_SZ          (15)
#define MOVIES_UPDATE_ZIP_SZ_FMT0     (5)
#define MOVIES_UPDATE_PHONE_SZ        (13)

/** This structure combines information using during the update processing */
typedef struct 
{
    SXMTFile *dbfile;                //!< The Tfile for EV
    ushort *root;                    //!< The root of the TFile
    SXMTFileStream *stream;
    SXMStateGridBaseLine base;       //!< The current region info from the tfile
    BOOL rsys;                       //!< Flag shows if need to process rsys part
    uint nstate;                     //!< Number of states in the update
    uint sidx;                       //!< Current processed state index number in update file
    byte newver;                     //!< Update version from header
    SXMGridUpdateStatus stored;      //!< Update status information stored in TFile root block
    int result;                      //!< Update result
    uint idx[MOVIES_MAX_THID + 1];
    uint thver;                      //!< Theaters update version
    BOOL verupdated;                 //!< TRUE if DB version has been updated
} MoviesUpdate;

static MovieService *service = NULL;
static MoviesUpdate *upd = NULL; 

// Static Prototypes
static void skipTheater(SXMBitBuff *pkt, uint ut);
static void copy_unchanged_data( uint * pMaxIdx );

/**
    Deallocates MoviesUpdate structure.

    \param upd Pointer to MoviesUpdate to free.
**/
static void freeMoviesUpdate(MoviesUpdate * pUpd) {
    if (pUpd) {
        sxm_tfile_close(pUpd->dbfile);
        sxm_tstream_destroy(pUpd->stream);
        if (pUpd->base.dbentry)
        {
            sxe_free(pUpd->base.dbentry);
        };
        if (pUpd->base.chain) {
            sxe_free(pUpd->base.chain);
        };
        sxe_free(pUpd);
    };
};

/*******************************************************************************
 *
 * Function    :  skipTheater
 *
 * Description :  This function is called to parse over a Movie Thearer record 
 *                in the update file without processing any of the data.  
 *                Essentially, a single record is dicarded or 'skipped over', 
 *                because it contains invalid data.
 *
 * Parameters  : 
 *          1  :  pkt = Pointer to the SXM BitBuff containing packet data.
 *          2  :  ut = update type.
 *
 * Returns     :  Nothing
 *
 * Note        :  
 *
 ********************************************************************************/
static void skipTheater(SXMBitBuff *pkt, uint ut)
{
    uint esize;

    if (ut != 0)
    {        
        if (FLAG()) BSKIP(BAUDOT_MODE_START_WITH_LETTERS); // NAME (String)
        if (FLAG()) BSKIP(BAUDOT_MODE_START_WITH_SYMBOLS); // STREET (String)
        if (FLAG()) BSKIP(BAUDOT_MODE_START_WITH_LETTERS); // CITY (String)

        if (FLAG()) SKIP(20);  // LAT
        if (FLAG()) SKIP(20);  // LONG

        // F+ZIP
        if  (FLAG()) 
        {
            if  (FLAG() == 0) 
                SKIP(17);
            else
                BSKIP(BAUDOT_MODE_START_WITH_LETTERS);
        }

        // PHONE (String)
        if (FLAG())
        {
            SKIP(10);
            SKIP(10);
            SKIP(14);
        }

        if (FLAG()) SKIP(8);  // AM1
        if (FLAG()) SKIP(8);  // AM2

        // EXT
        if  (FLAG()) 
        {
            NEXT(esize, 8);
            while (esize)
            {
                SKIP(8);
                esize--;
            }
        }
    }
}

/*******************************************************************************
 *
 * Function    :  copy_unchanged_data
 *
 * Description :  Copies unchanged data from current database to update output 
 *                buffer.
 *
 * Parameters  : 
 *          1  :  pMaxIdx = Pointer to current maximum index value.
 *
 * Returns     :  Nothing
 *
 * Note        :  
 *
 ********************************************************************************/
static void copy_unchanged_data( uint *pMaxIdx ) 
{
    uint currIdx = 0;
    int jx;
    byte *rec;

    if ( upd->base.dbentry[0] <= (MOVIES_MAX_THID + 1) )
    {
        while (++currIdx < upd->base.dbentry[0])
        {
            if  (upd->base.dbentry[currIdx] != MOVIES_INVALID_UINT_ID)
            {
                rec = upd->base.base + upd->base.dbentry[currIdx];

                upd->idx[currIdx] = (uint)sxm_tstream_tell(upd->stream);

                // Copy fixed size part
                sxm_tstream_putb(upd->stream, rec, MOVIES_UPDATE_FIXED_SZ);
                rec += MOVIES_UPDATE_FIXED_SZ;

                // Copy 5 strings
                for  (jx = 0; jx < 5; jx++) 
                {
                    sxm_tstream_puts(upd->stream, (char*)rec);
                    rec += strlen((char *)rec)+1;
                }
                
                //  Round up
                sxm_tstream_alignup(upd->stream, sizeof(uint));

                // Update maximum
                if (currIdx > *pMaxIdx) 
                    *pMaxIdx = currIdx;
            }
        }
    }
}

/***************************************************************************//**
 *
 * Parses ratings part of Movies RFD update file.
 *
 * \param[out] data buffer containing parsed ratings
 * \param[in] pkt SXMBitBuff pointer
 *
 * \retval SXM_E_OK if content is parsed correctly
 * \retval SXM_E_UNSUPPORTED in case of error during the parsing
 *
 ********************************************************************************/
static int parseRatings(byte *data, SXMBitBuff *pkt) {
    int rc = SXM_E_OK;
    uint utype, scode, rcode;
    byte *rowStart, *rcodeStart;

    while (pkt->err == 0 && (NEXT(utype, 2)) != MOVIES_UTYPE_EOL) {
        NEXT(scode, 3);
        rowStart = data + 1 + (scode * MOVIES_RATINGS_ROW_SZ);

        switch (utype) {
            case MOVIES_UTYPE_DELETE: {
                DEBUG_UPD("Deleting scode %d", scode);
                memset(rowStart, 0, MOVIES_RATINGS_ROW_SZ);
            }
            break;

            case MOVIES_UTYPE_NEW:
            case MOVIES_UTYPE_MODIFY: {
                DEBUG_UPD("Add/Modifying scode %d", scode);

                // STEXT
                memset(rowStart, 0, MOVIES_MAX_SCODE_TEXT);
                BAUDOT((char*)rowStart, BAUDOT_MODE_START_WITH_LETTERS,
                    MOVIES_MAX_SCODE_TEXT, MOVIES_MAX_SCODE_TEXT);

                while (pkt->err == 0 && FLAG()) {
                    NEXT(rcode, 4);
                    rcodeStart = rowStart + MOVIES_MAX_SCODE_TEXT + 
                        (rcode * MOVIES_MAX_RCODE_TEXT);

                    memset(rcodeStart, 0, MOVIES_MAX_RCODE_TEXT);
                    BAUDOT((char*)rcodeStart, 
                        BAUDOT_MODE_START_WITH_LETTERS, 
                        MOVIES_MAX_RCODE_TEXT, MOVIES_MAX_RCODE_TEXT);
                }
            }
            break;

            default: {
                ERROR_UPD("Invalid update type %u", utype);
                pkt->err = 1;
            }
            break;
        }

        if (0 != pkt->err) {
            ERROR_UPD("Parsing error in data file. Aborting");
            rc = SXM_E_UNSUPPORTED;
            break;
        }
    }

    return rc;
}

/***************************************************************************//**
 *
 * Stores updated ratings information to TFile
 *
 * \param[in] data buffer containing parsed ratings
 *
 * \retval SXM_E_OK if content is parsed correctly
 * \retval SXM_E_UNSUPPORTED not enough space to store content
 * \retval SXM_E_PIPE if writing is failed
 *
 ********************************************************************************/
static int saveRsysData(byte *data) {
    int rc;

    rc = sxm_tfile_start(upd->dbfile);
    if (rc != SXM_E_OK) {
        PLOG_UPD("Failed to start transaction (%s)",
            sxm_sdk_format_result(rc));
        return rc;
    }

    switch (0) { default: {
        uint start, blockc;
        ushort olds, oldc;

        rc = sxm_tstream_create(upd->dbfile, &upd->stream);
        if (rc != SXM_E_OK) {
            PLOG_UPD("Failed to init tfile stream (%s)",
                sxm_sdk_format_result(rc));
            break;
        }

        // Write the ratings table to front of stream
        rc = sxm_tstream_write(upd->stream, data, MOVIES_RATINGS_SIZE, TRUE);
        if (rc != SXM_E_OK) {
            ERROR_UPD("Cannot write tstream (%s)", sxm_sdk_format_result(rc));
            break;
        }

        // Commit the stream data
        rc = sxm_tstream_commit(upd->stream, &start, &blockc);
        DEBUG_UPD("Commit stream result (%s, stream state=%d)",
            sxm_sdk_format_result(rc), sxm_tstream_state(upd->stream));
        if (rc != SXM_E_OK) {
            SXMTFileStreamState state = sxm_tstream_state(upd->stream);

            ERROR_UPD("Failed commit stream(%s, stream state=%d)",
                sxm_sdk_format_result(rc), sxm_tstream_state(upd->stream));

            if (state == SXM_TFILE_STREAM_NOBLOCKS) {
                /* means that no blocks to store data;
                need to change TFile version and stop here */
                PLOG_UPD("Not enough space, updating Movies DB to "
                    "version %u", upd->newver);

                rc = sxm_tstream_destroy(upd->stream);
                if (rc != SXM_E_OK) {
                    ERROR_UPD("Failed to destroy tstream (%s)",
                        sxm_sdk_format_result(rc));
                }
                upd->stream = NULL;

                rc = sxm_tfile_update_version(upd->dbfile, (uint)upd->newver);
                if (rc != SXM_E_OK) {
                    PLOG_UPD("Failed to update version (%s)",
                        sxm_sdk_format_result(rc));
                    break;
                }

                rc = sxm_tfile_commit(upd->dbfile);
                if (rc != SXM_E_OK) {
                    PLOG_UPD("Failed to commit changes to TFile (%s)", 
                        sxm_sdk_format_result(rc));
                    break;
                }

                /* Set version update flag to send DB UPDATE service event*/
                upd->verupdated = TRUE;

                /* setting update type to unsupported to remove update file */
                rc = SXM_E_UNSUPPORTED;
            }

            break;
        }

        if (upd->stream != NULL) {
            rc = sxm_tstream_destroy(upd->stream);
            if (rc != SXM_E_OK) {
                ERROR_UPD("Failed to destroy tstream (%s)", 
                    sxm_sdk_format_result(rc));
            }
            upd->stream = NULL;
        }

        //  release old blocks
        olds = upd->root[0];
        oldc = upd->root[1];

        if (upd->base.chain) {
            (void)sxm_tfile_free(upd->dbfile, upd->base.chain);
            sxm_tfile_chain_free(upd->base.chain);
            upd->base.chain = NULL;
        }

        DEBUG_UPD("Update Ratings Table (%3d) from %d,%d to %d,%d",
            0, olds, oldc, start, blockc);
        upd->root[0] = (ushort)start;
        upd->root[1] = (ushort)blockc;

        LOCK(service->grid.dbmutex);
        service->grid.updated = TRUE;

        rc = sxm_tfile_commit(upd->dbfile);
        if (rc != SXM_E_OK) {
            PLOG_UPD("Failed to commit changes to TFile (%s)", 
                sxm_sdk_format_result(rc));
            service->grid.updated = FALSE;
        }

        UNLOCK(service->grid.dbmutex);
    }}

    return rc;
}

/***************************************************************************//**
 *
 * Skips ratings part in input bistream
 *
 * \param[in] pkt input bitstream
 *
 * \retval SXM_E_OK success
 * \retval SXM_E_UNSUPPORTED error in input bitstream
 *
 ********************************************************************************/
static int skipRsysUpdate(SXMBitBuff *pkt) {
    uint utype;

    while (pkt->err == 0 && (NEXT(utype, 2)) != MOVIES_UTYPE_EOL) {
        SKIP(3);
        if ((utype == MOVIES_UTYPE_NEW) || (utype == MOVIES_UTYPE_MODIFY)) {
            BSKIP(BAUDOT_MODE_START_WITH_LETTERS);
            while (pkt->err == 0 && FLAG()) {
                SKIP(4);
                BSKIP(BAUDOT_MODE_START_WITH_LETTERS);
            }
        }
    }

    if (pkt->err != 0) {
        /* error during parsing, lets mark it unsupported and remove */
        return SXM_E_UNSUPPORTED;
    }
    
    return SXM_E_OK;
}

/***************************************************************************//**
 *
 * Parses and saves updated ratings table to TFile
 *
 * \param[in] pkt bistream containing update
 * \param[in] rsysver update file ratings version
 *
 * \retval SXM_E_OK success
 * \retval SXM_E_UNSUPPORTED not enough space to store content
 * \retval SXM_E_NOMEM if not enough memory
 *
 ********************************************************************************/
static int processRsysUpdate(SXMBitBuff *pkt, uint rsysver)
{
    int rc = SXM_E_OK;
    byte *data;

    if (service->pRatings[0] != rsysver)
    {
        DEBUG_UPD("Starting update for Ratings System to ver %d.", rsysver);

        switch (0) { default: {
            if ((data = (byte *)sxe_calloc(1, MOVIES_RATINGS_SIZE)) == NULL) {
                PLOG_UPD("Failed to allocate memory for ratings table update."
                    " Aborting");
                rc = SXM_E_NOMEM;
                break;
            }
            
            memcpy(data, service->pRatings, MOVIES_RATINGS_SIZE);

            rc = parseRatings(data, pkt);
            if (rc != SXM_E_OK) {
                PLOG_UPD("Failed to parse ratings part.");
                break;
            }

            // Update version
            data[0] = (byte)rsysver;

            rc = saveRsysData(data);
        }}

        if (data != NULL) {
            sxe_free(data);
        }
    }
    else {
        rc = skipRsysUpdate(pkt);
    }

    return rc;
}

/***************************************************************************//**
 *
 * Skips a single state in theaters update input bistream
 *
 * \param[in] pkt input bitstream
 *
 * \retval SXM_E_OK success
 * \retval SXM_E_UNSUPPORTED error in input bitstream
 *
 ********************************************************************************/
static int skipState(SXMBitBuff *pkt) {
    uint thsize, utype;

    SKIP(7);
    NEXT(thsize, 4);
    while (pkt->err == 0 && (NEXT(utype, 2)) != MOVIES_UTYPE_EOL) {
        SKIP(thsize);
        skipTheater(pkt, utype);
    }

    if (pkt->err != 0) {
        ERROR_PKT("Parsing error happened");
        return SXM_E_UNSUPPORTED;
    }

    return SXM_E_OK;
}

/***************************************************************************//**
 *
 * Stores a single updated state theaters to TFile
 *
 * \param[in] stateID An ID of state to store
 *
 * \retval SXM_E_OK success
 * \retval SXM_E_UNSUPPORTED not enough memory to store the updated state
 * \retval SXM_E_PIPE writing failed
 *
 ********************************************************************************/
static int saveStateData(int stateID) {
    int rc;

    switch (0) { default: {
        rc = sxm_tstream_write(upd->stream, upd->idx, 
            (upd->idx[0] + 1) * sizeof(uint), TRUE);
        if (rc == SXM_E_OK) {
            uint start, blockc;
            // Commit the stream data
            rc = sxm_tstream_commit(upd->stream, &start, &blockc);
            DEBUG_UPD("Commit stream result (%s, stream state=%d)",
                sxm_sdk_format_result(rc), sxm_tstream_state(upd->stream));
            if (rc == SXM_E_OK) {
                DEBUG_UPD("Update State ID (%3d) from %d,%d to %d,%d",
                    stateID, upd->root[2 * stateID], upd->root[2 * stateID + 1],
                    start, blockc);
                upd->root[2 * stateID] = (ushort)start;
                upd->root[2 * stateID + 1] = (ushort)blockc;
            }
        }

        if (rc != SXM_E_OK) {
            SXMTFileStreamState state = sxm_tstream_state(upd->stream);
            if (state == SXM_TFILE_STREAM_NOBLOCKS) {
                /* means that no blocks to store data;
                need to change TFile version and stop here */
                PLOG_UPD("Not enough space, updating Movies DB to "
                    "version %u", upd->newver);

                rc = sxm_tstream_destroy(upd->stream);
                if (rc != SXM_E_OK) {
                    ERROR_UPD("Failed to destroy tstream (%s)",
                        sxm_sdk_format_result(rc));
                }
                upd->stream = NULL;

                rc = sxm_tfile_update_version(upd->dbfile, (uint)upd->newver);
                if (rc != SXM_E_OK) {
                    PLOG_UPD("Failed to update version (%s)",
                        sxm_sdk_format_result(rc));
                    break;
                }

                /* cleaning stored update status */
                memset(&upd->stored, 0, sizeof(SXMGridUpdateStatus));
                rc = sxm_grid_store_upd_status(upd->dbfile, &upd->stored);
                if (rc != SXM_E_OK) {
                    PLOG_UPD("Failed to store update status (%s)",
                        sxm_sdk_format_result(rc));
                }

                rc = sxm_tfile_commit(upd->dbfile);
                if (rc != SXM_E_OK) {
                    PLOG_UPD("Failed to commit changes to TFile (%s)",
                        sxm_sdk_format_result(rc));
                    break;
                }

                /* Set version update flag to send DB UPDATE service event*/
                upd->verupdated = TRUE;

                /* reporting update as unsupported to remove update file */
                rc = SXM_E_UNSUPPORTED;
            }

            break;
        }

        if (upd->stream != NULL) {
            rc = sxm_tstream_destroy(upd->stream);
            if (rc != SXM_E_OK) {
                ERROR_UPD("Failed to destroy tstream (%s)",
                    sxm_sdk_format_result(rc));
            }
            upd->stream = NULL;
        }

        if (upd->base.chain) {
            (void)sxm_tfile_free(upd->dbfile, upd->base.chain);
            sxm_tfile_chain_free(upd->base.chain);
            upd->base.chain = NULL;
        }

        rc = sxm_grid_store_upd_status(upd->dbfile, &upd->stored);
        if (rc != SXM_E_OK) {
            PLOG_UPD("Failed to store update status (%s)",
                sxm_sdk_format_result(rc));
        }

        LOCK(service->grid.dbmutex);
        service->grid.updated = TRUE;

        rc = sxm_tfile_commit(upd->dbfile);
        if (rc != SXM_E_OK) {
            PLOG_UPD("Failed to commit changes to TFile (%s)",
                sxm_sdk_format_result(rc));
            service->grid.updated = FALSE;
        }

        UNLOCK(service->grid.dbmutex);
    }}

    return rc;
}

/***************************************************************************//**
 *
 * Parses and stores a single updated state theaters to TFile
 *
 * \param[in] rfd An update metadata
 * \param[in] pkt input bitstream
 *
 * \retval SXM_E_OK success
 * \retval SXM_E_UNSUPPORTED not enough memory to store the updated state or 
 *                           error in input bitstream
 * \retval SXM_E_PIPE writing failed
 * \retval SXM_E_BAD_DB Database is corrupted
 *
 ********************************************************************************/
static int processStateUpdate(const SXMRfdMetadata *rfd, SXMBitBuff *pkt) {
    int rc, state = 0;

    ENTER_UPD("rfd=%p, pkt=%p", rfd, pkt);

    rc = sxm_tfile_start(upd->dbfile);
    if (rc != SXM_E_OK) {
        ERROR_UPD("Failed to start transaction (%s)", 
            sxm_sdk_format_result(rc));
        LEAVE_UPD("%s", sxm_sdk_format_result(rc));
        return rc;
    }

    rc = sxm_tstream_create(upd->dbfile, &upd->stream);
    if (rc != SXM_E_OK) {
        (void)sxm_tfile_cancel(upd->dbfile);
        ERROR_UPD("Failed to create stream (%s)", 
            sxm_sdk_format_result(rc));
        LEAVE_UPD("%s", sxm_sdk_format_result(rc));
        return rc;
    }

    switch (0) { default: {
        uint thid, thsize, utype, esize;
        char *pName, *pStreet, *pCity, *pZip, *pPhone;
        byte fixedSec[MOVIES_UPDATE_FIXED_SZ];
        char name[MOVIES_UPDATE_NAME_SZ];
        char street[MOVIES_UPDATE_STREET_SZ];
        char city[MOVIES_UPDATE_CITY_SZ];
        char zip[MOVIES_UPDATE_ZIP_SZ];
        char phone[MOVIES_UPDATE_PHONE_SZ+1];
        uint area, npa, nxx;
        int Value;
        uint maxid;
        char Empty = 0;

        NEXT_TO(int, state, 7);
        NEXT(thsize, 4);

        DEBUG_UPD("Starting update for State ID %d. (thsize)=%u", state, thsize);

        if (state == 0) {
            ERROR_UPD("Invalid State ID %d", state);
            rc = SXM_E_UNSUPPORTED;
            break;
        }

        sxm_stategrid_load_region(upd->dbfile, &upd->base, state, TRUE);
        if (upd->base.region != state) {
            ERROR_UPD("Loaded State ID %d not %d", upd->base.region, state);
            rc = SXM_E_BAD_DB;
            break;
        }
        if (upd->base.dbentry == NULL) {
            ERROR_UPD("Unable to load entry table for State ID %d", state);
            rc = SXM_E_BAD_DB;
            break;
        }

        memset(upd->idx, 0xff, sizeof(upd->idx));
        maxid = 0;

        while (pkt->err == 0 && (NEXT(utype, 2)) != MOVIES_UTYPE_EOL) {
            NEXT(thid, thsize);

            // ignore theater IDs that are out of range
            if ((thid == 0) || (thid > MOVIES_MAX_THID)) {
                skipTheater(pkt, utype);
                WARN_UPD("Unsupported Theater ID: %u, state %d", thid, state);
            }
            else {
                switch (utype) {
                    case MOVIES_UTYPE_DELETE: {
                        DEBUG_UPD("Deleting id %d", thid);

                        // Mark original as invalid
                        if (thid <= upd->base.dbentry[0]) {
                            upd->base.dbentry[thid] = MOVIES_INVALID_UINT_ID;
                        }
                    }
                    break;

                    case MOVIES_UTYPE_NEW:
                    case MOVIES_UTYPE_MODIFY: {
                        DEBUG_UPD("Add/Modifying id %d", thid);

                        upd->idx[thid] = (uint)sxm_tstream_tell(upd->stream);

                        //  load any existing data
                        if (thid <= upd->base.dbentry[0] && upd->base.dbentry[thid] != MOVIES_INVALID_UINT_ID 
                            && utype == MOVIES_UTYPE_MODIFY) {
                            // Copy the fixed size section of original data
                            memcpy(fixedSec, upd->base.base + upd->base.dbentry[thid], MOVIES_UPDATE_FIXED_SZ);

                            pName = (char *)(upd->base.base + upd->base.dbentry[thid] + MOVIES_UPDATE_FIXED_SZ);
                            pStreet = pName + strlen(pName) + 1;
                            pCity = pStreet + strlen(pStreet) + 1;
                            pZip = pCity + strlen(pCity) + 1;
                            pPhone = pZip + strlen(pZip) + 1;
                        }
                        else {
                            memset(fixedSec, 0, MOVIES_UPDATE_FIXED_SZ);
                            pName = pStreet = pCity = pZip = pPhone = &Empty;
                        }

                        // Set Version
                        *(short*)(void*)&fixedSec[8] = (short)upd->thver;

                        // NAME (String)
                        if (FLAG()) {
                            BAUDOT(name, BAUDOT_MODE_START_WITH_LETTERS, MOVIES_UPDATE_NAME_SZ, MOVIES_UPDATE_NAME_SZ);
                            pName = name;
                        }

                        // STREET (String)
                        if (FLAG()) {
                            BAUDOT(street, BAUDOT_MODE_START_WITH_SYMBOLS,
                                MOVIES_UPDATE_STREET_SZ, MOVIES_UPDATE_STREET_SZ);
                            pStreet = street;
                        }

                        // CITY (String)
                        if (FLAG()) {
                            BAUDOT(city, BAUDOT_MODE_START_WITH_LETTERS, MOVIES_UPDATE_CITY_SZ, MOVIES_UPDATE_CITY_SZ);
                            pCity = city;
                        }

                        // LAT
                        if (FLAG()) {
                            NEXT_TO(int, Value, 20);
                            // Resolution of update is 1/8192, File is 1/32768
                            *(int *)(void *)&fixedSec[4] = Value * 4;
                        }

                        // LONG
                        if (FLAG()) {
                            NEXT_TO(int, Value, 20);
                            // Same as Latitude, but value sent is offset from -50 deg.
                            *(int *)(void *)&fixedSec[0] = (-50 * 32768) - (Value * 4);
                        }

                        // ZIP (String)
                        if (FLAG()) {
                            NEXT_TO(int, Value, 1);
                            if (Value == 0) {
                                NEXT_TO(int, Value, 17);
                                sxm_snprintf(zip, MOVIES_UPDATE_ZIP_SZ_FMT0 + 1, "%05d", Value);
                                zip[MOVIES_UPDATE_ZIP_SZ_FMT0] = 0;
                            }
                            else {
                                BAUDOT(zip, BAUDOT_MODE_START_WITH_LETTERS,
                                    MOVIES_UPDATE_ZIP_SZ, MOVIES_UPDATE_ZIP_SZ);
                            }
                            pZip = zip;
                        }

                        // PHONE (String)
                        if (FLAG()) {
                            NEXT(area, 10);
                            NEXT(npa, 10);
                            NEXT(nxx, 14);
                            sxm_snprintf(phone, sizeof(phone), "(%03u)%03u-%04u", area, npa, nxx);
                            phone[MOVIES_UPDATE_PHONE_SZ] = 0;
                            pPhone = phone;
                        }

                        // AM1
                        if (FLAG())
                            NEXT_TO(byte, *(fixedSec + 10), 8);

                        // AM2
                        if (FLAG())
                            NEXT_TO(byte, *(fixedSec + 11), 8);

                        // EXT
                        if (FLAG()) {
                            NEXT(esize, 8);
                            SKIP(8 * esize);
                        }

                        // Copy record into stream
                        sxm_tstream_putb(upd->stream, fixedSec, MOVIES_UPDATE_FIXED_SZ);
                        sxm_tstream_puts(upd->stream, pName);
                        sxm_tstream_puts(upd->stream, pStreet);
                        sxm_tstream_puts(upd->stream, pCity);
                        sxm_tstream_puts(upd->stream, pZip);
                        sxm_tstream_puts(upd->stream, pPhone);
                        sxm_tstream_alignup(upd->stream, sizeof(uint));

                        // Mark original as invalid
                        if (thid <= upd->base.dbentry[0]) {
                            upd->base.dbentry[thid] = MOVIES_INVALID_UINT_ID;
                        }

                        // Update maximum
                        if (thid > maxid) {
                            maxid = thid;
                        }

                        DEBUG_UPD("Updated id %d", thid);
                    }
                    break;

                    default: {
                        ERROR_UPD("Invalid update type %d", utype);
                        pkt->err = 1;
                    }
                    break;
                }
            }
        }

        if (sxm_tstream_state(upd->stream) != SXM_TFILE_STREAM_OK) {
            ERROR_UPD("Service output stream error detected, aborting");
            rc = SXM_E_PIPE;
            break;
        }

        if (0 != pkt->err) {
            ERROR_UPD("Service parsing error in data file, aborting");
            rc = SXM_E_UNSUPPORTED;
            break;
        }

        // Copy unchanged items
        if (upd->base.dbentry) {
            copy_unchanged_data(&maxid);

            sxe_free(upd->base.dbentry);
            upd->base.dbentry = NULL;
        }

        upd->idx[0] = maxid;
    }}

    if (rc == SXM_E_OK) {
        upd->stored.ridx = upd->sidx;
        upd->stored.status = TRUE;

        rc = saveStateData(state);
    }

    LEAVE_UPD("%s", sxm_sdk_format_result(rc));
    return rc;
}

/***************************************************************************//**
 *
 * Initializes update structure and processes ratings part of update 
 * (if available)
 *
 * \param[in] rfd An update metadata
 * \param[in] pkt input bitstream
 * \param[in] pArg User data pointer
 *
 * \retval SXM_E_OK success
 * \retval SXM_E_UNSUPPORTED not enough memory to store the updated state or 
 *                           error in input bitstream
 * \retval SXM_E_PIPE writing failed
 * \retval SXM_E_BAD_DB Database is corrupted
 * \retval SXM_E_NOMEM Not enough memory to process an update
 *
 ********************************************************************************/
int sxm_movies_update_start(const SXMRfdMetadata *rfd, SXMBitBuff *pkt,
    ptr pArg) {
    int rc;

    UNUSED_VAR(pArg);

    ENTER_UPD("(rfd->name: %s)", rfd->name);
    DEBUG_UPD("File %s: size %d. Compression mode %d", rfd->name, rfd->size, 
        rfd->comp);

    switch (0) { default: {
        uint schema, pvn, ufile;

        if (upd != NULL) {
            memset(upd, 0, sizeof(MoviesUpdate));
        }
        else if ((upd = (MoviesUpdate*)sxe_calloc(1, sizeof(MoviesUpdate))) == NULL) {
            ERROR_UPD("Failed to allocate memory for update context");
            rc = SXM_E_NOMEM;
            break;
        }

        rc = sxm_stategrid_database_open(&upd->dbfile,  MOVIES_SERVICE_NAME,
            MOVIES_SERVICE_DATABASE_NAME, "r+b",
            MOVIES_SERVICE_NAME, &schema);
        if (rc != SXM_E_OK) {
            PLOG_UPD("Unable to open movies database file (%s)",
                sxm_sdk_format_result(rc));
            break;
        }

        if (schema != MOVIES_TFILE_SCHEMA_VERSION) {
            PLOG_UPD("Unsupported schema version %u", schema);
            rc = SXM_E_BAD_DB;
            break;
        }

        upd->newver = (byte)(atoi(rfd->name + 1) % 100);

        upd->root = (ushort *)sxm_tfile_root(upd->dbfile);

        rc = sxm_grid_restore_upd_status(upd->dbfile, &upd->stored);
        if (rc != SXM_E_OK) {
            PLOG_UPD("Cannot restore update data (%s)", 
                sxm_sdk_format_result(rc));
            break;
        }

        if ((upd->stored.status == TRUE) && (upd->stored.crc != rfd->crc)) {
            /* another update is applying, need to reset status */
            upd->stored.status = FALSE;
        }

        upd->stored.crc = rfd->crc;

        NEXT(pvn, 4);
        if (pvn != MOVIES_UPDATE_PROTOCOL_VER) {
            WARN_UPD("Movies update protocol version %d not supported.", pvn);
            rc = SXM_E_UNSUPPORTED;
            break;
        }

        NEXT(ufile, 2);
        if ((ufile == MOVIES_UPDATE_RSYS_ONLY) ||
            (ufile == MOVIES_UPDATE_THEATER_RSYS)) {
            uint rsysver;
            NEXT(rsysver, 4);

            if (upd->stored.status == TRUE) {
                rc = skipRsysUpdate(pkt);
            }
            else {
                rc = processRsysUpdate(pkt, rsysver);
            }

            if (rc != SXM_E_OK) {
                ERROR_UPD("Cannot apply rsys update part (%s)",
                    sxm_sdk_format_result(rc));
                break;
            }
        }

        if ((ufile == MOVIES_UPDATE_THEATER_RSYS) ||
            (ufile == MOVIES_UPDATE_THEATER_ONLY)) {
            NEXT(upd->thver, 8);
            NEXT(upd->nstate, 7) + 1;
        }
    }}

    if ((upd != NULL) && (upd->verupdated == TRUE) && (rc == SXM_E_UNSUPPORTED)) {
        /* This case happen if DB is full and further update actions cannot 
           be proceed */
        sxm_movies_database_restart();
        sxm_lli_rfd_set_db_updated(service->lli);
    }

    if (rc != SXM_E_OK) {
        freeMoviesUpdate(upd);
        upd = NULL;
    }

    LEAVE_UPD("%s", sxm_sdk_format_result(rc));
    return rc;
}

/***************************************************************************//**
 *
 * Applies update and cleans all related update processing data
 *
 * \param[in] rfd An update metadata
 * \param[in] pArg User data pointer
 *
 * \retval SXM_E_OK success
 * \retval SXM_E_STATE Service is in stopping state
 * \retval SXM_E_UNSUPPORTED not enough memory to store the updated state or 
 *                           error in input bitstream
 * \retval SXM_E_PIPE writing failed
 * \retval SXM_E_BAD_DB Database is corrupted
 * \retval SXM_E_NOMEM Not enough memory to process an update
 *
 ********************************************************************************/
int sxm_movies_update_apply(const SXMRfdMetadata *rfd, ptr pArg) {
    int rc = upd->result;

    UNUSED_VAR(pArg);

    ENTER_UPD("rfd=%p", rfd);

    if (SXM_E_NOENT == rc) {

        SXM_MOVIES_LOG_RFD_DATA_COMPLETE(&rfd->name[0], upd->newver);

        rc = sxm_tfile_start(upd->dbfile);
        if (rc != SXM_E_OK) {
            PLOG_UPD("Failed to start transaction (%s)",
                sxm_sdk_format_result(rc));
        }
        else {
            rc = sxm_tfile_update_version(upd->dbfile, (uint)upd->newver);
            if (rc != SXM_E_OK) {
                PLOG_UPD("Failed to update version (%s)",
                    sxm_sdk_format_result(rc));
            }
            else {
                /* cleaning stored update status */
                memset(&upd->stored, 0, sizeof(SXMGridUpdateStatus));
                rc = sxm_grid_store_upd_status(upd->dbfile, &upd->stored);
                if (rc != SXM_E_OK) {
                    PLOG_UPD("Failed to store update status (%s)",
                        sxm_sdk_format_result(rc));
                }

                rc = sxm_tfile_commit(upd->dbfile);
                if (rc != SXM_E_OK) {
                    PLOG_UPD("Failed to commit changes to TFile (%s)",
                        sxm_sdk_format_result(rc));
                }

                upd->verupdated = TRUE;
            }
        }
    }

    if (upd->verupdated == TRUE) {
        sxm_movies_database_restart();
        sxm_lli_rfd_set_db_updated(service->lli);
    }

    freeMoviesUpdate(upd);
    upd = NULL;

    if (SXM_E_OK != rc) {
        ERROR_UPD("Update '%s' processing failed (%s)",
                  &rfd->name[0], sxm_sdk_format_result(rc));
    }

    LEAVE_UPD("%s", sxm_sdk_format_result(rc));

    return rc;
}

/***************************************************************************//**
 *
 * This function is called to complete update after RFD resources been released
 *
 * \param[in] rfd An update metadata
 * \param[in] pArg User data pointer
 *
 * \retval None
 *
 ********************************************************************************/
void sxm_movies_rfd_done(const SXMRfdMetadata *rfd, ptr pArg) {
    UNUSED_VAR(pArg);
    UNUSED_VAR(rfd);

    /* make sure the LLI is ready to accept the messages */
    if ((service != NULL))
    {
        int rc;
        rc = sxm_lli_send_event(service->lli, NULL, MOVIES_RFD_DONE, 0);
        if (rc != SXM_E_OK)
        {
            ERROR_LLI("Failed to send MOVIES_RFD_DONE message, rc=%d", rc);
        }
    }
}

/***************************************************************************//**
 *
 * Processes a theaters update from a single state
 *
 * \param[in] rfd An update metadata
 * \param[in] pkt An input bitstream
 * \param[in] pArg User data pointer
 *
 * \retval SXM_E_OK success, there are more states to process
 * \retval SXM_E_NOENT success, all states completed
 * \retval SXM_E_STATE Service is stopping
 * \retval SXM_E_UNSUPPORTED not enough memory to store the updated state or 
 *                           error in input bitstream
 * \retval SXM_E_PIPE writing failed
 * \retval SXM_E_BAD_DB Database is corrupted
 * \retval SXM_E_NOMEM Not enough memory to process an update
 *
 ********************************************************************************/
int sxm_movies_update_process(const SXMRfdMetadata *rfd, SXMBitBuff *pkt,
    ptr pArg) {
    SXMStatus status;

    UNUSED_VAR(pArg);

    ENTER_UPD("rfd=%p, pkt=%p", rfd, pkt);

    (void)sxm_movies_status(&status);
    if (status.service == SXM_SERVICE_STOPPING) {
        DEBUG_UPD("Service is stopping");
        upd->result = SXM_E_STATE;
        LEAVE_UPD("%s", sxm_sdk_format_result(SXM_E_STATE));
        return SXM_E_STATE;
    }

    if (upd->nstate <= upd->sidx) {
        /* update is completed */
        upd->result = SXM_E_NOENT;
        LEAVE_UPD("%s", sxm_sdk_format_result(SXM_E_NOENT));
        return SXM_E_NOENT;
    }

    if ((upd->stored.status == TRUE) && (upd->sidx <= upd->stored.ridx)) {
        /* the state is processed, need to skip and move to next */
        upd->result = skipState(pkt);
    }
    else {
        upd->result = processStateUpdate(rfd, pkt);
    }

    upd->sidx++;

    LEAVE_UPD("%s", sxm_sdk_format_result(upd->result));
    return upd->result;
}

/*******************************************************************************
 *
 * Function    :  sxm_movies_update_init
 *
 * Description :  Initializes the update service for the theaters baseline file.
 *
 * Parameters  : 
 *          1  :  svc - Pointer to the service structure for Movies.
 *
 * Returns     :  Nothing
 *
 * Note        :  
 *
 ********************************************************************************/
void sxm_movies_update_init( MovieService *svc ) 
{
    service = svc;
    CALLR_UPD("");
}

/*******************************************************************************
 *
 * Function    :  sxm_movies_update_uninit
 *
 * Description :  Cleanup for the update service.
 *
 * Parameters  :  None
 *
 * Returns     :  Nothing
 *
 * Note        :  
 *
 ********************************************************************************/
void sxm_movies_update_uninit( void ) 
{
    CALLR_UPD("");

    freeMoviesUpdate(upd);
    upd = NULL;
    service = NULL;
}
