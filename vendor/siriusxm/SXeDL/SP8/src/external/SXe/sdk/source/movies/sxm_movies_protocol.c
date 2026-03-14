/************************************************************************
 *                                                                      *
 *            SXM_MOVIES_PROTOCOL.C                                     *
 *            =====================                                     *
 *                                                                      *
 *                                 Copyright 2013 Sirius XM Radio, Inc. *
 *                                                 All Rights Reserved. *
 *               Licensed Materials - Property of Sirius XM Radio, Inc. *
 *                                                                      *
 *    Implementation of the bitstream decoder for movies                *
 *                                                                      *
 *    The code also handles save and restore of the cycle file data.    *
 *    'state' indicates how far along in the initialization the code    *
 *    has progressed.                                                   *
 *        '000'     not even started                                    *
 *        '001'     cycle file restored (if possible)                   *
 *        '010'     SXi time is known, old cycle data pruned            *
 *        '100'     User has submitted request                          *
 *                                                                      *
 *    The user request is not processed until the state is '7' (i.e.    *
 *    all three preconditions are met)                                  *
 *                                                                      *
 *    protocol_start:                                                   *
 *        reload cycle file, check CRC, set '001'                       *
 *                                                                      *
 *    subscription update:                                              *
 *        check timestamp of cycle file, set '010'                      *
 *                                                                      *
 *    user request:                                                     *
 *        set list of needed regions, set '100'                         *
 *                                                                      *
 *    state '111':                                                      *
 *        build region list, load baselines, check cached, notify       *
 *                                                                      *
 *    new data:                                                         *
 *        update cache, write cycle file, notify                        *
 *                                                                      *
 ************************************************************************/

#define DEBUG_TAG "movies"

#include "sxm_movies_internal.h"

/* Special debug macros */
#define SXM_MOVIES_LOG_AU_PACKET(_carId, _size) \
    DEBUG_PKT("Incoming AU (CARID: %u, Size: %u)", (uint)(_carId), (uint)(_size))

#define SXM_MOVIES_LOG_DESCRIPTION_AU(_auct, _autot, _version) \
    DEBUG_PKT("Description AU %u/%u (MDVER: %u)", (_auct), (_autot), (_version))

#define SXM_MOVIES_LOG_DESCRIPTION_DATA_COMPLETE(_auct, _autot, _version) \
    EVENT_PKT("PROCESSED MOVIE DESCRIPTION (AU %u/%u, Version: %u)", (_auct), (_autot), (_version))

#define SXM_MOVIES_LOG_TIMES_AU(_auct, _autot, _state, _version) \
    DEBUG_PKT("Times AU %u/%u (STATE: %u, MTVER: %u)", (_auct), (_autot), (_state), (_version))

#define SXM_MOVIES_LOG_TIMES_DATA_COMPLETE(_auct, _autot, _state, _version) \
    EVENT_PKT("PROCESSED MOVIE TIMES AU %u/%u (STATE : %u, MTVER: %u)", \
        (_auct), (_autot), (_state), (_version))

#define SXM_MOVIES_LOG_METADATA_AU(_updateCarId, _fileName) \
    DEBUG_PKT("Received metadata (CARID: %u, FILE: %s)", (_updateCarId), (_fileName))

#define SXM_MOVIES_LOG_RFD_DATA_AU(_size) \
    EVENT_UPD("Added RFD packet (size: %u)", (uint)(_size))

static MovieService *service = NULL;

#ifdef SXM_DEBUG_PKT_METRICS
SXESDK_API uint movies_packets = 0;
SXESDK_API uint movies_bytes = 0;
#endif //#ifdef SXM_DEBUG_PKT_METRICS

#define COMPLETE_MASK(_x) (((_x) < 32)?((1U << (_x)) - 1):0xFFFFFFFF)


// Static Prototypes
static void Check_Pending_Changes(BOOL lockRequest);
static void buildTheaters( void );
static int read_theater_location( SXMPoint *pLoc, SXMStateGridBaseLine *pBase, ushort thid );
static int read_theater_location_info( SXMMovieTheater *pRet, SXMStateGridBaseLine *pBase, uint id );
static void read_theater_movie_info( SXMMovieTheater *pRet, TheaterRecord *pMovieData );
static void movies_parse_description_payload( SXMBitBuff *pkt );
static void movies_handle_descriptions_packet(SXMBitBuff *pkt, BOOL monitor);
static void movies_handle_times_payload( SXMBitBuff *pkt, int hix );
static void movies_handle_times_packet(SXMBitBuff *pkt, SXMPacket *fp, BOOL monitor);
static void movies_handle_metadata( SXMBitBuff *pkt, SXMPacket *fp );
static void complete( SXMBitBuff *pkt, byte *packet, int pl, BOOL monitor);
static void replay( void );
static void reload_state( void );

static int movies_index_compare_callback( const MoviesFavLocation *pLoc1, const MoviesFavLocation *pLoc2 );
static int movies_locations_index_compare_callback( const TheaterRecord *pRec1, const TheaterRecord *pRec2 );
static void* movies_bsearch(const void *key, const void *base, size_t nitems,
                             size_t size, int (*compare)(const void*, const void*));
static int movies_locations_state_compare_callback(const MoviesFavLocation *pLoc1, const MoviesFavLocation *pLoc2);
static BOOL sxm_movies_is_favorite_state( int state );
static TheaterRecord* sxm_movies_get_poi_data( int index, int ix );
static MoviesFavLocation* sxm_movies_is_poi_from_favorite_list( uint index );

/*******************************************************************************
 *
 * Function    :  Check_Pending_Changes
 *
 * Description :  Checks for pending changes and applies them if not curently
 *                in an user extraction.
 *
 * Parameters  :  lockRequest - if TRUE, protects request data from changes
 *
 * Returns     :  None
 *
 * Note        :
 *
 ********************************************************************************/
static void Check_Pending_Changes(BOOL lockRequest)
{
    int update = 0;
    int ix;

    LOCK(service->service_mutex);
    if ( service->grid.ext.state != SXM_GRID_EXT_STATE_EXTRACTING )
    {
        if ( (service->data_status & MOVIES_DSTAT_DESC_PENDING) == MOVIES_DSTAT_DESC_PENDING )
        {
            sxm_cfile_clear_section((SXMCFileRootBlock*)service->pData, MOVIES_CFILE_SECT_DESC);
            sxm_cfile_clear_section((SXMCFileRootBlock*)service->pData, MOVIES_CFILE_SECT_NAMETEXT);
            sxm_cfile_clear_section((SXMCFileRootBlock*)service->pData, MOVIES_CFILE_SECT_ACTORTEXT);
            sxm_cfile_clear_section((SXMCFileRootBlock*)service->pData, MOVIES_CFILE_SECT_SYNTEXT);

            memcpy (service->pData->p2.mvdesc, &service->work_desc.DescData, sizeof(MovieDescriptions));
            memcpy (service->pData->p3.nametext, service->work_desc.NameBuff, service->work_desc.NameUsedCnt);
            memcpy (service->pData->p4.actortext, service->work_desc.ActorBuff, service->work_desc.ActorUsedCnt);
            memcpy (service->pData->p5.syntext, service->work_desc.SynBuff, service->work_desc.SynUsedCnt);

            service->pData->root.sections[MOVIES_CFILE_SECT_DESC].version = service->work_desc.mdesc_ver;
            service->grid.root->sections[MOVIES_CFILE_SECT_DESC].count = service->work_desc.DescData.mv_cnt;
            service->grid.root->sections[MOVIES_CFILE_SECT_NAMETEXT].count = service->work_desc.NameUsedCnt;
            service->grid.root->sections[MOVIES_CFILE_SECT_ACTORTEXT].count = service->work_desc.ActorUsedCnt;
            service->grid.root->sections[MOVIES_CFILE_SECT_SYNTEXT].count = service->work_desc.SynUsedCnt;

            BITSET(service->sections_update, MOVIES_UPDATE_BIT_DESCRIPTIONS);

            // Build Crossreference Index
            memset( service->xref, MOVIES_MAX_MVID, sizeof(service->xref) );
            for ( ix = 0; ix < service->grid.root->sections[MOVIES_CFILE_SECT_DESC].count ; ix++ )
                service->xref[service->pData->p2.mvdesc->Movie[ix].mvid] = (byte)ix;

            service->data_status |= MOVIES_DSTAT_DESC;
        }

        if ( (service->data_status & MOVIES_DSTAT_TIMES_PENDING) == MOVIES_DSTAT_TIMES_PENDING )
        {
            service->pData->root.sections[MOVIES_CFILE_SECT_BASE].version = service->work_times.mtime_ver;

            BITSET(service->sections_update, MOVIES_UPDATE_BIT_TIMES);

            service->data_status |= MOVIES_DSTAT_TIMES;
        }

        if ( service->data_status & (MOVIES_DSTAT_DESC_PENDING + MOVIES_DSTAT_TIMES_PENDING) )
        {
            // Both Times and Descriptions Recieved, signal update to application
            service->data_status &= (uint) ~(MOVIES_DSTAT_DESC_PENDING + MOVIES_DSTAT_TIMES_PENDING);
            update = 1;
        }
    }
    UNLOCK(service->service_mutex);

    // See if we need to notify that collection is updated
    if ((update || (service->data_status & MOVIES_DSTAT_RELOAD_CHECK)) &&
        (service->grid.ext.state == SXM_GRID_EXT_STATE_ACTIVE) &&
        ((service->data_status & MOVIES_DSTAT_DATA_AVAIL) == MOVIES_DSTAT_DATA_AVAIL))
    {
        if (lockRequest == TRUE)
        {
            LOCK(service->grid.mutex);
        }

        service->grid.ext.flags |= SXM_SDK_FLAG_INUSE;
        (*service->grid.ext.notification)(&service->grid.ext, service->grid.ext.usercx);
        service->grid.ext.flags &= (uint) ~(SXM_SDK_FLAG_INUSE + SXM_SDK_FLAG_NOTIFY);

        if (lockRequest == TRUE)
        {
            UNLOCK(service->grid.mutex);
        }
    }

    // See if we need to notify that PPOIs are updated
    if ( service->PFavorites.dirty_flag &&
         service->PFavorites.active &&
         service->PFavorites.notification &&
         (service->data_status & MOVIES_DSTAT_DESC) )
    {
        BITSET(service->sections_update, MOVIES_UPDATE_BIT_PPOI);

        service->PFavorites.dirty_flag = 0;
        LOCK(service->PFavorites.mutex);

        service->grid.ext.flags |= SXM_SDK_FLAG_INUSE;
        (*service->PFavorites.notification)(service->PFavorites.usercx, service->PFavorites.user_flags);
        service->grid.ext.flags &= (uint) ~SXM_SDK_FLAG_INUSE;
        service->PFavorites.user_flags = 0;

        UNLOCK(service->PFavorites.mutex);

        DEBUG_PKT("(PPOI notified)");
    }
}

/*******************************************************************************
 *
 * Function    :  buildTheaters
 *
 * Description :  Builds the list of theaters for the extraction.
 *
 * Parameters  :  None
 *
 * Returns     :  Nothing
 *
 * Note        :
 *
 ********************************************************************************/
static void buildTheaters( void )
{
    uint i;
    int ix;
    SXMPoint p;

    ENTER_REQ("");

    service->grid.sp = 0;
    memset(service->records, 0, sizeof(service->records));
    memset(service->grid.ploc, 0, service->grid.locsize);

    for  (ix = 0; ix < STATEGRID_MAX_STATE_COUNT; ix++)
    {
        SXMStateGridBaseLine *b = service->grid.bptr[ix];
        service->grid.hstarts[ix] = (int) service->grid.sp;

        if  (b->dbentry && BITP(service->grid.st_req, b->region))
            for  (i = 1; i <= b->dbentry[0]; i++)
            {
                if  (b->dbentry[i] != MOVIES_INVALID_UINT_ID)
                {
                    byte *rp = b->base + b->dbentry[i];
#if SXM_USE_FIX
                    p.lon = ((SXMPoint *)rp)->lon;
                    p.lat = ((SXMPoint *)rp)->lat;
#else
                    p.lon = fix2float(*(int *)(void*)rp);
                    p.lat = fix2float(*(int *)(void*)(rp+4));
#endif
                    if (sxm_mbr_inside(&service->grid.ext.mbr, &p))
                    {
                        service->records[service->grid.sp].id = SXM_STATEGRID_ID_PACK(b->region, (int)i);
                        sxm_stategrid_add_location(&service->grid, p.lon, p.lat);
                        service->grid.sp++;
                    }
                }

                if (service->grid.sp >= ARRAY_SIZE(service->records))
                    break;
            }
    }

    //  end marker
    service->grid.hstarts[ix] = (int) service->grid.sp;
    LEAVE_REQ("(ix=%d start=%d)", ix, service->grid.sp);
}

/*******************************************************************************
 *
 * Function    :  read_theater_location
 *
 * Description :  This function reads the theater location's coordinates.
 *
 * Parameters  :
 *          1  :  pLoc = a pointer to an SXMPoint that will be filled up with
 *                the location coordinates.
 *          2  :  pBase = the information collection for a single state.
 *          3  :  thid = theater id.
 *
 * Returns     :  SXM_E_OK = data has been extracted.
 *             :  SXM_E_NOENT = not able to find an entry.
 *             :  SXM_E_INVAL = id no longer in use
 *
 * Note        :
 *
 ********************************************************************************/
static int read_theater_location( SXMPoint *pLoc, SXMStateGridBaseLine *pBase, ushort thid )
{
    int rc;

    DEBUG_EXT("Extracting coordinates for THID = 0x%X", thid);

    if ((uint)thid <= pBase->dbentry[0])
    {
        if (pBase->dbentry[thid] != SXM_DB_INVALID_ENTRY)
        {
            const byte *dbrec = pBase->base + pBase->dbentry[thid];

#if SXM_USE_FIX
            pLoc->lon = *(fix *)dbrec;
            pLoc->lat = *((fix *)dbrec + 1);
#else
            pLoc->lon = fix2float(*(int *)(void*)dbrec);
            pLoc->lat = fix2float(*(int *)(void*)(dbrec+4));
#endif
            rc = SXM_E_OK;
        }
        else
        {
            rc = SXM_E_INVAL;
        }
    }
    else
    {
        rc = SXM_E_NOENT;
    }
    return rc;
}


/*******************************************************************************
 *
 * Function    :  read_theater_location_info
 *
 * Description :  This function reads the theater location's information from
 *                the movies service database.
 *
 * Parameters  :
 *          1  :  pRet = a pointer to an SXMMovieTheater record that will be filled
 *                with the location coordinates.
 *          2  :  pBase = the information collection for a single state.
 *          3  :  id = Packed ID of theater.
 *
 * Returns     :  SXM_E_OK = data has been extracted.
 *             :  SXM_E_NOENT = not able to find an entry.
 *             :  SXM_E_INVAL = id no longer in use
 *
 * Note        :
 *
 ********************************************************************************/
static int read_theater_location_info( SXMMovieTheater *pRet, SXMStateGridBaseLine *pBase, uint id )
{
    int rc = SXM_E_NOENT;
    uint thid = SXM_STATEGRID_UNPACK_UID(id);

    DEBUG_EXT("Extracting  location for THID = 0x%X", thid);

    if  ((uint)thid <= pBase->dbentry[0])
    {
        if (pBase->dbentry[thid] != SXM_DB_INVALID_ENTRY)
        {
            const byte *dbrec = pBase->base + pBase->dbentry[thid];
            char *sr;

            pRet->id = id;

#if SXM_USE_FIX
            pRet->lon = *(fix *)dbrec;
            pRet->lat = *((fix *)dbrec + 1);
#else
            pRet->lon = fix2float(*(int *)(void*)dbrec);
            pRet->lat = fix2float(*(int *)(void*)(dbrec+4));
#endif
            pRet->version = *(ushort *)(void*)(dbrec+8);
            pRet->amenity = (ushort)(((ushort)*(dbrec+10) << 8) + *(dbrec+11));

            sr = (char *)(dbrec+12);
            strncpy(pRet->name, sr, sizeof(pRet->name)-1);

            sr += strlen(sr)+1;
            strncpy(pRet->street, sr, sizeof(pRet->street)-1);

            sr += strlen(sr)+1;
            strncpy(pRet->city, sr, sizeof(pRet->city)-1);

            sr += strlen(sr)+1;
            strncpy(pRet->zip, sr, sizeof(pRet->zip)-1);

            sr += strlen(sr)+1;
            strncpy(pRet->phone, sr, sizeof(pRet->phone)-1);

            // Fill in the state abbriviation
            // no need to register to use this api, done at start
            strncpy(pRet->st, sxm_states_abbr((int)SXM_STATEGRID_UNPACK_STATE(id)), sizeof(pRet->st)-1);

            rc = SXM_E_OK;
        }
        else
        {
            rc = SXM_E_INVAL;
        }
    }

    return rc;
}


/*******************************************************************************
 *
 * Function    :  read_theater_movie_info
 *
 * Description :  This function copies the movie showing data to a theater
 *                location record.
 *
 * Parameters  :
 *          1  :  pRet = pointer to an SXMMovieTheater record that will be filled
 *                with the location information.
 *          2  :  pMovieData = pointer to collected Movie Showing Data.
 *
 * Returns     :  Nothing.
 *
 * Note        :
 *
 ********************************************************************************/
static void read_theater_movie_info( SXMMovieTheater *pRet, TheaterRecord *pMovieData )
{
    SXMTime_t time = 0;
    int mx, tx;

    pRet->showc = pMovieData->mvno;
    for  (mx = 0; mx < pRet->showc; mx++)
    {
        pRet->show[mx].mvid = pMovieData->show[mx].mvid;
        pRet->show[mx].tc = pMovieData->show[mx].numshows;
        for  (tx = 0; tx < pRet->show[mx].tc; tx++)
        {
            if (tx == 0)
                time = (((SXMTime_t)pMovieData->show[mx].showtime_epoch * 86400) +
                        ((SXMTime_t)pMovieData->show[mx].showtime_etime * 3600) +
                        ((SXMTime_t)pMovieData->show[mx].showtime_from_offset[tx] * 300));
            else
                time += ((SXMTime_t)pMovieData->show[mx].showtime_from_offset[tx] * 300);

            pRet->show[mx].time[tx] = time;
        }

        sxm_movies_get_rating_from_baseline(
            pMovieData->show[mx].mvid,
            pMovieData->show[mx].rmap,
            pMovieData->show[mx].rcode_x,
            pRet->show[mx].rating,
            SXM_MOVIES_RATING_SIZE_MAX);
    }
}


/*******************************************************************************
 *
 * Function    :  movies_handle_descriptions_payload
 *
 * Description :  Parses Movie Descriptons payload section from an incoming
 *                packet.
 *
 * Parameters  :
 *          1  :  pkt = Pointer to the SXM BitBuff containing packet data.
 *
 * Returns     :  Nothing
 *
 * Note        :
 *
 ********************************************************************************/
static void movies_parse_description_payload( SXMBitBuff *pkt )
{
    char text_buff[MOVIES_OTA_TEXT_MAXSIZE];
    ushort text_len;
    int ix;
    ushort prevNameCnt = service->work_desc.NameUsedCnt;
    ushort prevActorCnt = service->work_desc.ActorUsedCnt;
    ushort prevSynCnt = service->work_desc.SynUsedCnt;

    // Movie ID
    NEXT_TO(byte, service->work_desc.DescData.Movie[service->work_desc.DescData.mv_cnt].mvid, 8);

    if (0 != pkt->err)
    {
        ERROR_PKT("Failed to read MVID for Entry[%u]",
                  service->work_desc.DescData.mv_cnt);
        return;
    }

    // MVNAME (one per language)
    for (ix = 0; ix < MOVIES_MAX_NUMLANG; ix++)
        if ( service->work_desc.DescData.lang & (0x20 >> ix) )
            if  (FLAG())
            {
                BAUDOT(text_buff, BAUDOT_MODE_START_WITH_LETTERS, MOVIES_NAME_TEXT_MAXSIZE, MOVIES_NAME_TEXT_MAXSIZE);
                text_len = (ushort)(strlen(text_buff) + 1);
                if ( (service->work_desc.NameUsedCnt + text_len) <= MOVIES_NAME_BUFFER_SIZE)
                {
                    service->work_desc.DescData.Movie[service->work_desc.DescData.mv_cnt].nameOffset[ix] = service->work_desc.NameUsedCnt;
                    strncpy(service->work_desc.NameBuff + service->work_desc.NameUsedCnt, text_buff, text_len);
                    service->work_desc.NameUsedCnt = (ushort)(service->work_desc.NameUsedCnt + text_len);
                }
                else
                {
                    WARN_PKT("Unable to save Movie Name for Entry[%u], MVID: %u, LANG: %u."
                        " Insufficient Movies Name buffer size: (%u + %u) <= %u ()",
                        service->work_desc.DescData.mv_cnt,
                        service->work_desc.DescData.Movie[service->work_desc.DescData.mv_cnt].mvid,
                        service->work_desc.DescData.lang, service->work_desc.NameUsedCnt,
                        text_len, MOVIES_NAME_BUFFER_SIZE);
                }
            }

    // RCode
    for (ix = 0; ix < service->work_desc.DescData.num_rmaps; ix++)
        if  (FLAG())
        {
            NEXT_TO(byte, service->work_desc.DescData.Movie[service->work_desc.DescData.mv_cnt].rcode[ix], 4);
        }

    // Movie run time
    NEXT_TO(byte, service->work_desc.DescData.Movie[service->work_desc.DescData.mv_cnt].mvrun, 5);

    // Actor List
    if  (FLAG())
    {
        BAUDOT(text_buff, BAUDOT_MODE_START_WITH_LETTERS, MOVIES_OTA_BADOUT_MAXSIZE, MOVIES_OTA_TEXT_MAXSIZE);
        text_len = (ushort)(strlen(text_buff) + 1);
        if ( (service->work_desc.ActorUsedCnt + text_len) <= MOVIES_ACTOR_BUFFER_SIZE)
        {
            service->work_desc.DescData.Movie[service->work_desc.DescData.mv_cnt].actorOffset = service->work_desc.ActorUsedCnt;
            strncpy(service->work_desc.ActorBuff + service->work_desc.ActorUsedCnt, text_buff, text_len);
            service->work_desc.ActorUsedCnt = (ushort)(service->work_desc.ActorUsedCnt + text_len);
        }
    }

    // Synopsis (one per language)
    for (ix = 0; ix < MOVIES_MAX_NUMLANG; ix++)
        if ( service->work_desc.DescData.lang & (0x20 >> ix) )
            if  (FLAG())
            {
                BAUDOT(text_buff, BAUDOT_MODE_START_WITH_LETTERS, MOVIES_OTA_BADOUT_MAXSIZE, MOVIES_OTA_TEXT_MAXSIZE);
                text_len = (ushort)(strlen(text_buff) + 1);
                if ( (service->work_desc.SynUsedCnt + text_len) <= MOVIES_SYN_BUFFER_SIZE)
                {
                    service->work_desc.DescData.Movie[service->work_desc.DescData.mv_cnt].synOffset[ix] = service->work_desc.SynUsedCnt;
                    strncpy(service->work_desc.SynBuff + service->work_desc.SynUsedCnt, text_buff, text_len);
                    service->work_desc.SynUsedCnt = (ushort)(service->work_desc.SynUsedCnt +text_len);
                }
            }

    // Moresize
    if  (FLAG())
    {
        uint moresize;
        NEXT(moresize, 8);
        SKIP(moresize);
    }

    if (0 != pkt->err)
    {
        ERROR_PKT("Failed to read Movie Description Entry[%u] (MVID: %u)",
            service->work_desc.DescData.mv_cnt,
            service->work_desc.DescData.Movie[service->work_desc.DescData.mv_cnt].mvid);

        // Restore string pool
        service->work_desc.NameUsedCnt = prevNameCnt;
        service->work_desc.ActorUsedCnt = prevActorCnt;
        service->work_desc.SynUsedCnt = prevSynCnt;
    }
    else
    {
        DEBUG_PKT("Read Movie Description Entry[%u] (MVID: %u)",
            service->work_desc.DescData.mv_cnt,
            service->work_desc.DescData.Movie[service->work_desc.DescData.mv_cnt].mvid);
			
        service->work_desc.DescData.mv_cnt++;
}
}

/*******************************************************************************
 *
 * Function    :  movies_handle_descriptions_packet
 *
 * Description :  Parses Movie Descriptons from an incoming packet and
 *                updates the corresponding structure in the service.
 *
 * Parameters  :
 *          1  :  pkt = Pointer to the SXM BitBuff containing packet data.
 *          2  :  monitor = Flag showing call from monitor thread
 *
 * Returns     :  Nothing
 *
 * Note        :
 *
 ********************************************************************************/
static void movies_handle_descriptions_packet(SXMBitBuff *pkt, BOOL monitor)
{
    byte mdesc_ver;
    uint ctsize, autot = 1, aucnt = 0;
    int ix;

    ENTER_PKT("");

    // Movie Description Carousel Version
    NEXT_TO(byte, mdesc_ver, 4);

    if (0 != pkt->err)
    {
        ERROR_PKT("Failed to read MDVER");
        return;
    }

    // Check if version number matches CFile
    if  (mdesc_ver == service->grid.root->sections[MOVIES_CFILE_SECT_DESC].version)
    {
        DEBUG_PKT("Ignored already saved version %u", mdesc_ver);
        return;
    }

    // Check the scratch copy version number
    if ( mdesc_ver !=  service->work_desc.mdesc_ver )
    {
        // erase any accumulated working copy information
        memset(&service->work_desc, 0, sizeof(MoviesDescWorking));

        // Set start index to 1 (Index 0 points to null for unassigned string offsets)
        service->work_desc.NameUsedCnt = 1;
        service->work_desc.ActorUsedCnt = 1;
        service->work_desc.SynUsedCnt = 1;

        service->work_desc.mdesc_ver = mdesc_ver;
        service->data_status &= (uint) ~MOVIES_DSTAT_DESC_PENDING;
        DEBUG_PKT("New Movie Desc version %u found.", mdesc_ver);
    }

    // Ratings System File Version
    NEXT_TO(byte, service->work_desc.DescData.rsys_ver, 4);

    // Access Unit info
    if  (FLAG())
    {
        NEXT(ctsize, 4)+1;     // AU Count Size
        NEXT(autot, ctsize)+1; // AU Total
        NEXT(aucnt, ctsize);   // AU Sequence Number
    }

    if (0 != pkt->err)
    {
        ERROR_PKT("Failed to read Description AU Header (MDVER: %u)", mdesc_ver);
        return;
    }

    SXM_MOVIES_LOG_DESCRIPTION_AU(aucnt, autot, mdesc_ver);

    if (aucnt >= 32)
    {
        // Don't store past 32 aus,
        // as we can't keep track of reception (32 bit uint limitation)
        WARN_PKT("Ignored AU %u/%u MDVER %u (AUCNT (%u) >= 32)",
                 aucnt, autot, mdesc_ver, aucnt);
        return;
    }
    else
    {
        // Check if we have this AU Seq Num
        if (0 != (service->work_desc.rcvd_au & (uint)(1 << aucnt)))
        {
            DEBUG_PKT("Ignored already processed AU %u/%u MDVER %u",
                      aucnt, autot, mdesc_ver);
            return;
        }
        service->work_desc.rcvd_au |= (uint)(1 << aucnt);
    }

    // Languages Supported
    NEXT_TO(byte, service->work_desc.DescData.lang, 6);
    if (service->work_desc.DescData.lang == 0)
    {
        ERROR_PKT("Invalid value of 0 for LANG field detected.");
        return;
    }

    // Number of Ratings maps (MAPNO + 1)
    NEXT_TO(byte, service->work_desc.DescData.num_rmaps, 4);
    service->work_desc.DescData.num_rmaps++;
    for  (ix = 0; ix < service->work_desc.DescData.num_rmaps; ix++)
    {
        // Ratings Map ID
        NEXT_TO(byte, service->work_desc.DescData.rmap[ix].rmapid, 4);

        // Ratings System Code
        NEXT_TO(byte, service->work_desc.DescData.rmap[ix].scode, 3);
    }

    if (0 != pkt->err)
    {
        ERROR_PKT("Failed to read Language and Ratings Map"
            " (AU %u/%u, MDVER: %u)", aucnt, autot, mdesc_ver);
        return;
    }

    // Parse AU payload till complete
    while (pkt->b < pkt->e)
    {
        if (service->work_desc.DescData.mv_cnt >= MOVIES_MAX_MVID)
        {
            WARN_PKT("Maximum movie description limit (%u) reached"
                     " (AU %u/%u, MDVER: %u)",
                     service->work_desc.DescData.mv_cnt,
                     aucnt, autot, mdesc_ver);
            break;
        }

        movies_parse_description_payload(pkt);
        if (0 != pkt->err)
        {
            break;
        }
    }

    if (0 == pkt->err)
    {
        DEBUG_PKT("Processed Movie Description AU %u/%u, MDVER: %u",
                  aucnt, autot, mdesc_ver);
    }
    else
    {
        ERROR_PKT("Movie Description AU processing failed"
                  " (AU %u/%u, MDVER: %u)", aucnt, autot, mdesc_ver);
    }

    // Check if all AUs have been processed
    if ( service->work_desc.rcvd_au == COMPLETE_MASK(autot) )
    {
        SXM_MOVIES_LOG_DESCRIPTION_DATA_COMPLETE(aucnt, autot, mdesc_ver);

        service->data_status |= MOVIES_DSTAT_DESC_PENDING;

        Check_Pending_Changes(monitor);
    }

    LEAVE_PKT("Finished Movie Description Update");
}

/*******************************************************************************
 *
 * Function    :  movies_handle_times_payload
 *
 * Description :  Parses Movie Times payload section from an incoming packet.
 *
 * Parameters  :
 *          1  :  pkt = Pointer to the SXM BitBuff containing packet data.
 *          2  :  hix = Index into the extraction list.
 *
 * Returns     :  Nothing
 *
 * Note        :
 *
 ********************************************************************************/
static void movies_handle_times_payload( SXMBitBuff *pkt, int hix)
{
    int ih;
    int code;
    uint thid;
    byte showno;
    uint time;
    uint tot_time;
    uint mx, ix;
    TheaterRecord* pRec = NULL;
    MoviesFavLocation *ifav = NULL;

    // THID
    NEXT(thid, service->work_times.thsize);
    code = SXM_STATEGRID_ID_PACK(service->work_times.state, (int)thid);

    if (0 != pkt->err)
    {
        ERROR_PKT("Failed to read THID");
        return;
    }

    if (hix != -1)
    {
        ih = service->grid.hstarts[hix];

        //  find the heap record for this station, if it is in the scan list
        for  (; ih < service->grid.hstarts[hix+1] && service->records[ih].id < code; ih++)
            ;

        if (service->records[ih].id == code)
            pRec = &service->records[ih];
    }

    if (!pRec)
        pRec = &service->scratch;

    if ((ifav = sxm_movies_is_poi_from_favorite_list((uint)code)) != NULL)
    {
        memset (pRec, 0 , sizeof(TheaterRecord));
        pRec->id = code;
    }

    NEXT_TO(byte, pRec->mvno, 5);
    pRec->mvno++;
    for (mx= 0; mx < pRec->mvno; mx++)
    {
        NEXT_TO(byte, pRec->show[mx].mvid, 8);
        NEXT_TO(byte, showno, 4);

        if (showno != 0xF)
            pRec->show[mx].numshows = (byte)(showno+1);
        else
        {
            NEXT_TO(byte, showno, 4);
            pRec->show[mx].numshows = (byte)((showno == 0xF)?0:(showno+16));
        }

        pRec->show[mx].showtime_epoch = service->work_times.epoch;
        pRec->show[mx].showtime_etime = service->work_times.etime;
        for (ix= 0; ix < pRec->show[mx].numshows; ix++)
        {
            tot_time = 0;
            do
            {
                NEXT(time, 6);
                tot_time += time;
            } while (time == 0x3F);
            pRec->show[mx].showtime_from_offset[ix] = (ushort)tot_time;
        }

        if (0 != pkt->err)
        {
            ERROR_PKT("Failed to read Movie Time Entry[%u/%u] (THID: %u)",
                      mx, pRec->mvno, thid);
            break;
        }

        // Determine if Rating is an exception
        pRec->show[mx].rmap  = service->work_times.rmap;
        pRec->show[mx].rcode_x = 0xFF;
        for (ix=0; ix < service->work_times.recount; ix++)
            if (pRec->show[mx].mvid == service->work_times.rexcept[ix].mvid)
                pRec->show[mx].rcode_x = service->work_times.rexcept[ix].rcode;
    }

    if (ifav != NULL)
    {
        if (memcmp(pRec, &ifav->fav_theater, sizeof(TheaterRecord)))
        {
            ifav->fav_theater = *pRec;
            service->PFavorites.dirty_flag = 1;
            service->PFavorites.user_flags |= ifav->ppoi_spec.type_flags;
        }
    }
}

/*******************************************************************************
 *
 * Function    :  movies_handle_times_packet
 *
 * Description :  Parses Movie Times from an incoming packet and
 *                updates the corresponding structure in the service.
 *
 * Parameters  :
 *          1  :  pkt = Pointer to the SXM BitBuff containing packet data.
 *          2  :  fp = Pointer to an Movie SXMPacket.
 *          3  :  monitor = Flag showing call from monitor thread
 *
 * Returns     :  Nothing
 *
 * Note        :
 *
 ********************************************************************************/
static void movies_handle_times_packet(SXMBitBuff *pkt, SXMPacket *fp, 
    BOOL monitor)
{
    byte mtime_ver;
    int state_id;
    uint ctsize, autot = 1, aucnt = 0;
    ushort rx;
    int hix, ix;
    BOOL check = TRUE;

    NEXT_TO(byte, mtime_ver, 4);    // Movie Times Carousel Version
    NEXT_TO(int, state_id, 7);      // State ID
    if (state_id == 0)
    {
        ERROR_PKT("Invalid value of 0 for STATE field detected.");
        return;
    }

    ENTER_PKT("State: %d (%s)", state_id, sxm_states_name(state_id));

    if  (FLAG())
    {
        NEXT(ctsize, 4)+1;     // AU Count Size
        NEXT(autot, ctsize)+1; // AU Total
        NEXT(aucnt, ctsize); // AU Sequence Number
    }

    if (0 != pkt->err)
    {
        ERROR_PKT("Failed to read Movie Time AU Header");
        return;
    }

    SXM_MOVIES_LOG_TIMES_AU(aucnt, autot, state_id, mtime_ver);

    if (monitor == TRUE)
    {
        LOCK(service->grid.mutex);
    }

    // Check the version number
    if ( mtime_ver !=  service->work_times.mtime_ver )
    {
        // Remove unneeded cached regions (Does not remove items needed for request)
        sxm_stategrid_invalidate(&service->grid);

        // erase any accumulated working copy information
        memset(&service->work_times, 0, sizeof(MovieTimes));

        service->work_times.mtime_ver = mtime_ver;
        service->data_status &= (uint) ~(MOVIES_DSTAT_TIMES_PENDING + MOVIES_DSTAT_TIMES);
        DEBUG_PKT("New Movie Times version %u found.", mtime_ver);
    }

    service->work_times.state = state_id;

    switch (0) { default:
    {
        hix = sxm_stategrid_baseix(&service->grid, state_id);
        if ((hix == -1) &&
            (0 == sxm_movies_is_favorite_state(state_id)))
        {
            DEBUG_PKT("Ignore AU since it doesn't belong to neither GRID nor PPOI"
                " (AU %u/%u, MTVER: %u, STATE: %u)", aucnt, autot, mtime_ver, state_id);
            check = FALSE;
            break;
        }

        // Check if in collection
        if  (hix != -1)
        {
            // Check if we have this AU Seq Num
            if  (sxm_stategrid_aucheck(&service->grid, hix, fp, (int)aucnt) == 0)
            {
                DEBUG_PKT("Ignored AU because of AU check result"
                    " (AU %u/%u, MTVER: %u, STATE: %u)",
                    aucnt, autot, mtime_ver, state_id);
                check = FALSE;
                break;
            }

            // Set the received AU bit
            if (aucnt < STATEGRID_MAX_AU_PER_STATE)
                service->work_times.rcvd_au[hix] |= (uint)(1 << aucnt);

            // Set the total value
            if (service->work_times.tot_au[hix] != autot)
            {
                service->work_times.tot_au[hix] = autot;
            }
        }

        //
        //  now process the AU Data
        //

        NEXT_TO(byte, service->work_times.rmap, 4);             // Ratings Mapping

        if  (FLAG())
        {
            NEXT_TO(ushort, service->work_times.recount, 8);    // Ratings Execption Count (REXCEPT + 1)
            service->work_times.recount++;                      //     
            for (rx= 0; rx < service->work_times.recount; rx++)
            {
                NEXT_TO(byte, service->work_times.rexcept[rx].mvid, 8);  // Movie ID
                NEXT_TO(byte, service->work_times.rexcept[rx].rcode, 4); // Rating Code
            }
        }
        else
            service->work_times.recount = 0;

        NEXT_TO(ushort, service->work_times.epoch, 16);             // Epoch
        NEXT_TO(byte, service->work_times.etime, 5);                // Epoch Offset
        NEXT_TO(byte, service->work_times.thsize, 4);               // Theater ID size in bits

        if (0 != pkt->err)
        {
            ERROR_PKT("Failed to read Ratings Mapping, EPOCH, ETIME or THSIZE"
                " (AU %u/%u, MTVER: %u, STATE: %u)",
                aucnt, autot, mtime_ver, state_id);
        }

        // Parse AU payload till complete
        while ((uint)(pkt->e - pkt->b) > 1)
        {
            movies_handle_times_payload(pkt, hix);
            if (0 != pkt->err)
            {
                break;
            }
        }

        if (0 == pkt->err)
        {
            SXM_MOVIES_LOG_TIMES_DATA_COMPLETE(aucnt, autot, state_id, mtime_ver);
        }
        else
        {
            ERROR_PKT("Movie Time AU processing failed "
                "(AU %u/%u, MTVER: %u, STATE: %u)",
                aucnt, autot, mtime_ver, state_id);
        }

        // Check if notification is required
        if  (hix != -1)
        {
            // Check if all AUs of the required states have been rcvd/processed
            for  (ix = 0; ix < STATEGRID_MAX_STATE_COUNT; ix++)
                if ( ( BITP(service->grid.st_req, service->grid.bptr[ix]->region) && !service->work_times.tot_au[ix]) ||
                    ( service->work_times.rcvd_au[ix] != COMPLETE_MASK(service->work_times.tot_au[ix] ) ))
                {
                    break;
                }

            if ( (ix == STATEGRID_MAX_STATE_COUNT) &&
                (service->grid.ext.state == SXM_GRID_EXT_STATE_ACTIVE) &&
                (!(service->data_status & MOVIES_DSTAT_REPLAY)) )
            {
                service->data_status |= MOVIES_DSTAT_TIMES_PENDING;

                EVENT_PKT("UPDATED MOVIE TIMES (Version: %u)", mtime_ver);
            }
        }
    }}

    if (monitor == TRUE)
    {
        UNLOCK(service->grid.mutex);
    }

    if (check == TRUE)
    {
        Check_Pending_Changes(monitor);
    }

    LEAVE_PKT("Finished Movie Times Update");
}

/************************************************************************
 *                                                                      *
 * movies_handle_metadata                                               *
 * ======================                                               *
 *                                                                      *
 * Parses RFD update metadata from an incoming packet and updates       *
 * the corresponding structure in the service.                          *
 *                                                                      *
 * *pkt: the SXM BitBuff containing packet data.                        *
 * *fp: a pointer to an EV Packet                                       *
 *                                                                      *
 * returns: nothing                                                     *
 *                                                                      *
 ************************************************************************/
static void movies_handle_metadata(SXMBitBuff *pkt, SXMPacket *fp)
{
    SXMRfdMetadata rfd;
    int result = 0;
    uint *dbuser;
    int cur_version, upd_version, old_version;
    uint ret;

    ENTER_PKT("");

    if (service->rfd.received == TRUE) {
        uint crc = sxm_crc32_get(fp->packet, fp->pl);
        if (service->rfd.crc == crc) {
            DEBUG_PKT("Metadata already processed: AU CRC 0x%X", crc);
            LEAVE_PKT("");
            return;
        }
    }

    ret = sxm_crc32_check(fp->packet, fp->pl, &fp->crc);
    if (ret == 0) {
        WARN_PKT("CRC check failed. AU CRC: 0x%x", fp->crc);
        LEAVE_PKT("");
        return;
    }

    // parse RFD
    if (sxm_rfd_parse(pkt, &rfd))
    {
        ERROR_PKT("Error during metadata parsing, skipping packet.");
        LEAVE_PKT("");
        return;
    }

    SXM_MOVIES_LOG_METADATA_AU(rfd.carid, &rfd.name[0]);

    // check to see if we support this update file by looking at the prefix/size
    if ((rfd.name[0] != MOVIES_UPDATE_FNAME_PREFIX) ||
        (strlen(rfd.name) != MOVIES_UPDATE_FNAME_SIZE))
    {
        ERROR_PKT("Invalid update filename %s.", rfd.name);
        service->rfd.crc = fp->crc;
        service->rfd.received = TRUE;
        LEAVE_PKT("");
        return;
    }

    // assigning packet CRC to metadata for future use
    rfd.crc = fp->crc;

    // For MOVIES, the updates come in the form Uxxyy; we can do some
    // simple arithmetic to get the old & new versions from the name.
    dbuser = sxm_tfile_user(service->grid.dbfile);
    cur_version = (int)dbuser[0];
    old_version = atoi(rfd.name + 1);
    upd_version = old_version % 100;
    old_version = old_version / 100;

    if (cur_version == upd_version) {
        LEAVE_PKT("RFD update %s from %d to %d is not needed for version %d",
            rfd.name, old_version, upd_version, cur_version);
        service->rfd.crc = fp->crc;
        service->rfd.received = TRUE;
        return;
    }

    result = sxm_movies_lli_rfd_start(&rfd);
    if (result == SXM_E_NOENT) {
        int i;

        DEBUG_PKT("Cannot start update, no free slots. Cleaning slots.");
        for (i = 0; i < (int)service->rfd.rfd_options.nslots; i++) {
            if (sxm_movies_lli_rfd_status(i, NULL) == SXM_E_OK) {
                (void)sxm_movies_lli_rfd_remove(i);
            }
        }

        result = sxm_movies_lli_rfd_start(&rfd);
    }

    if (result != SXM_E_OK) {
        ERROR_PKT("Failed to start update %s (%s)",
                  &rfd.name[0], sxm_sdk_format_result(result));
        LEAVE_PKT("");
        return;
    }

    service->rfd.state = MOVIES_RFD_STATE_COLLECTING;
    service->rfd.crc = fp->crc;
    service->rfd.received = TRUE;

    EVENT_PKT("STARTED COLLECTING: CARID: %u, FILE: %s",
              rfd.carid, &rfd.name[0]);

    LEAVE_PKT("");
}

/************************************************************************
 *                                                                      *
 *          CFile Functions                                             *
 *          =================                                           *
 *                                                                      *
 ************************************************************************/

/*******************************************************************************
 * Secures all cycle file sections and commits root.
 *
 * \param[out] pStat I/O statistics if requested
 *
 * \retval SXM_E_OK Data has been written to file system successfully.
 * \retval SXM_E_PIPE Unable to commit C-File.
 *
 ********************************************************************************/
int sxm_movies_commit( SXMIOStat *pStat )
{
    int rc = SXM_E_OK;
    int num;
    uint sections_update = service->sections_update;

    ENTER_DBF("");

    // secure the appropriate sections
    if (ISBITSET(service->sections_update, MOVIES_UPDATE_BIT_DESCRIPTIONS))
    {
        // Descriptions section
        num = sxm_cfile_secure(service->hCycle, service->grid.root, MOVIES_CFILE_SECT_DESC, pStat);
        if (num > 0)
            num = sxm_cfile_secure(service->hCycle, service->grid.root, MOVIES_CFILE_SECT_NAMETEXT, pStat);
        if (num > 0)
            num = sxm_cfile_secure(service->hCycle, service->grid.root, MOVIES_CFILE_SECT_ACTORTEXT, pStat);
        if (num > 0)
            num = sxm_cfile_secure(service->hCycle, service->grid.root, MOVIES_CFILE_SECT_SYNTEXT, pStat);

        if (num <= 0)
        {
            ERROR_PKT("Unable to store Movie Descriptions C-File sections");
            BITCLR(service->sections_update, MOVIES_UPDATE_BIT_DESCRIPTIONS);
        }
    }

    if (ISBITSET(service->sections_update, MOVIES_UPDATE_BIT_TIMES))
    {
        // Movie Times section
        num = sxm_cfile_secure(service->hCycle, service->grid.root, MOVIES_CFILE_SECT_BASE, pStat);
        if (num > 0)
            num = sxm_cfile_secure(service->hCycle, service->grid.root, MOVIES_CFILE_SECT_HEAP, pStat);

        if (num <= 0)
        {
            ERROR_PKT("Unable to store Movie Times C-File sections.");
            BITCLR(service->sections_update, MOVIES_UPDATE_BIT_TIMES);
        }
    }

    if (ISBITSET(service->sections_update, MOVIES_UPDATE_BIT_PPOI))
    {
        // PPOI section
        num = sxm_cfile_secure(service->hCycle, service->grid.root, MOVIES_CFILE_SECT_PPOI, pStat);

        if (num <= 0)
        {
            ERROR_PKT("Unable to store Movies PPOI C-File section.");
            BITCLR(service->sections_update, MOVIES_UPDATE_BIT_PPOI);
        }
    }

    // commit
    if (service->sections_update != MOVIES_CFILE_UPDATE_NONE)
    {
        num = sxm_cfile_commit(service->hCycle, service->grid.root, pStat);
        if (num <= 0)
        {
            rc = SXM_E_PIPE;
        }
    }

    if (sections_update != service->sections_update)
    {
        rc = SXM_E_PIPE;
    }
    service->sections_update ^= sections_update;

    LEAVE_DBF("%s", sxm_sdk_format_result(rc));
    return rc;
}

/************************************************************************
 *                                                                      *
 *            Collection Layer                                          *
 *            ================                                          *
 *                                                                      *
 ************************************************************************/

/*******************************************************************************
 *
 * Function    :  complete
 *
 * Description :  The master packet handler for the Movies SDK; will redirect
 *                to the appropriate message handler based on carousel ID.
 *
 * Parameters  :
 *          1  :  pkt = Pointer to the SXM BitBuff containing packet data.
 *          2  :  packet = Pointer to an Movie Packet.
 *          3  :  pl = Packet length.
 *          4  :  monitor = Flag showing call from monitor thread
 *
 * Returns     :  Nothing
 *
 * Note        :
 *
 ********************************************************************************/
static void complete( SXMBitBuff *pkt, byte *packet, int pl, BOOL monitor)
{
    SXMPacket fp;
    uint pvn, cid;

    ENTER_PKT(": pkt=%p, packet=%p, pl=%d, monitor=%u", pkt, packet, pl, monitor);

    DEBUG_PKT("======================"
              " MOVIES AU PROCESSING "
              "======================");

    //  if it's the wrong PVN we can stop now
    NEXT(pvn, 4);
    if (pvn != 1)
    {
        LEAVE_PKT("Wrong PVN: %u != 1)", pvn);
        return;
    }
    NEXT(cid, 3);

    fp.packet = packet;
    fp.pl = (uint)pl;

    switch (cid)
    {
        case MOVIES_CARID_DESCRIPTION: {
            uint ret = sxm_crc32_check(packet, (uint)pl, &fp.crc);
            if (ret == 0) {
                WARN_PKT("CRC check failed. AU CRC: 0x%x", fp.crc);
            }
            else {
                movies_handle_descriptions_packet(pkt, monitor);
            }
        }
        break;

        case MOVIES_CARID_TIMES: {
            if ((service->state == 7) ||
                ((service->state == 3) && service->PFavorites.fav_data->count)) {
                uint ret = sxm_crc32_check(packet, (uint)pl, &fp.crc);
                if (ret == 0) {
                    WARN_PKT("CRC check failed. AU CRC: 0x%x", fp.crc);
                }
                else {
                    movies_handle_times_packet(pkt, &fp, monitor);
                }
            }
        }
        break;

        case MOVIES_CARID_RFD_DATA: { // Movie Theater Database Updates
            if (service->rfd.state == MOVIES_RFD_STATE_COLLECTING) {
                uint ret = sxm_crc32_check(packet, (uint)pl, &fp.crc);
                if (ret == 0) {
                    WARN_PKT("CRC check failed. AU CRC: 0x%x", fp.crc);
                }
                else {
                    int rc = sxm_movies_lli_rfd_add(packet, pl);
                    if (SXM_E_OK == rc) {
                        SXM_MOVIES_LOG_RFD_DATA_AU(pl);
                    }
                    else {
                        ERROR_PKT("Failed to add RFD packet (CARID: %u, size: %d)", cid, pl);
                    }
                }
            }
        }
        break;

        case MOVIES_CARID_RFD_METADATA: { // Update File Metadata
            if (service->rfd.state == MOVIES_RFD_STATE_IDLE) {
                movies_handle_metadata(pkt, &fp);
			}
        }
        break;

        default:
            ERROR_PKT("Unknown Movie Carousel %u", cid);
    }

    SXM_MOVIES_LOG_AU_PACKET(cid, pl);

    LEAVE_PKT("");
}

/*******************************************************************************
 *
 * Function    :  sxm_movies_complete_au
 *
 * Description :  Callback for recieved data backet.
 *
 * Parameters  :
 *          1  :  buff - Pointer to packet buffer.
 *          2  :  pl - Packet length
 *          3  :  dsuser - Optional, not used here
 *
 * Returns     :  Nothing
 *
 * Note        :
 *
 ********************************************************************************/
void sxm_movies_complete_au(byte *buff, int pl, ptr dsuser)
{
    SXMBitBuff pkt;

    UNUSED_VAR(dsuser);

    // Update statistics
    if (0 == (service->state & 2))
    {
        sxm_movies_check_timestamp();
    }
    else
    {
#ifdef SXM_DEBUG_PKT_METRICS
        movies_packets++;
        movies_bytes += (uint)pl;
#endif //#ifdef SXM_DEBUG_PKT_METRICS

        sxm_bitbuff_setup(&pkt, buff, (uint)(pl-4));
        complete(&pkt, buff, pl, TRUE);
    }
}

/************************************************************************
 *                                                                      *
 *            Protocol Level                                            *
 *            ==============                                            *
 *                                                                      *
 ************************************************************************/

/*******************************************************************************
 *
 * Function    :  sxm_movies_protocol_start
 *
 * Description :  Start the Movies protocol.
 *
 * Parameters  :
 *          1  :  ims = Pointer to the service structure for Movies.
 *
 * Returns     :  SXM_E_OK = service protocol start completed successfully.
 *             :  SXM_E_PIPE = No cycle file is found.
 *             :  SXM_E_NOMEM = No memory is available for the cycle file.
 *
 * Note        :
 *
 ********************************************************************************/
int sxm_movies_protocol_start( MovieService *ims )
{
    int rc = SXM_E_OK;
    int ix, jx;
    SXMCFileValidationResult validationResult = SXM_CFILE_INVALID;

    service = ims;

    ENTER_PKT("ims: %p", ims);

    service->hCycle = sxm_cfile_open_validated(MOVIES_SERVICE_NAME,
                                MOVIES_CFILE_NAME, sizeof(MoviesSave),
                                (ptr*)&service->pData, MOVIES_SERVICE_NAME,
                                MOVIES_CFILE_SCHEMA_VERSION, &validationResult, &rc);
    if (NULL != service->hCycle)
    {
        // set up pointers
        service->grid.root = &service->pData->root;
        service->grid.heap_sec = MOVIES_CFILE_SECT_HEAP;
        service->grid.pAU = (SXMGridAU *)&service->pData->p1.heap;
        service->pNameText = (char *)&service->pData->p3.nametext;
        service->pActorText = (char *)&service->pData->p4.actortext;
        service->pSynText = (char *)&service->pData->p5.syntext;

        for (ix = 0; ix < STATEGRID_MAX_STATE_COUNT; ix++)
        {
            // only region and safe items should be loaded from CFile, 
            // other items are dynamically allocated
            service->grid.bptr[ix] = (SXMStateGridBaseLine *)&service->pData->p0.baseb[ix];
            service->grid.bptr[ix]->dbentry = NULL;
            service->grid.bptr[ix]->base = NULL;
            service->grid.bptr[ix]->chain = NULL;
        }

        service->PFavorites.fav_data = &service->pData->p6.fav_loc[0];

        // With the CFile loaded, we're ready to go.
        service->data_status = 0;
        service->state = 1;
        service->work_desc.mdesc_ver = MOVIES_DESC_INVALID_VER;
        service->work_times.mtime_ver = MOVIES_TIMES_INVALID_VER;

        if (SXM_CFILE_PARTIALY_VALID == validationResult)
        {
            // See if we can keep Movie Descriptions (4 sections)
            if ((sxm_cfile_check(service->grid.root, MOVIES_CFILE_SECT_DESC, FALSE) != 0) &&
                (sxm_cfile_check(service->grid.root, MOVIES_CFILE_SECT_NAMETEXT, FALSE) != 0) &&
                (sxm_cfile_check(service->grid.root, MOVIES_CFILE_SECT_ACTORTEXT, FALSE) != 0) &&
                (sxm_cfile_check(service->grid.root, MOVIES_CFILE_SECT_SYNTEXT, FALSE) != 0))
            {
                // See if we can keep Movie Times (2 sections)
                if  ((sxm_cfile_check(service->grid.root, MOVIES_CFILE_SECT_BASE, FALSE) == 0) ||
                     (sxm_cfile_check(service->grid.root, MOVIES_CFILE_SECT_HEAP, FALSE) == 0))
                {
                    //  Clear Movie Times sections
                    rc = sxm_cfile_clear_section((SXMCFileRootBlock*)service->pData,
                                                 MOVIES_CFILE_SECT_BASE);
                    if (SXM_E_OK == rc)
                    {
                        WARN_PKT("Cleared CFile section[%u]:BASE", MOVIES_CFILE_SECT_BASE);

                        rc = sxm_cfile_clear_section((SXMCFileRootBlock*)service->pData,
                                                     MOVIES_CFILE_SECT_HEAP);
                        if (SXM_E_OK == rc)
                        {
                            WARN_PKT("Cleared CFile section[%u]:HEAP", MOVIES_CFILE_SECT_HEAP);

                            rc = sxm_cfile_map_init(service->grid.root, MOVIES_CFILE_SECT_HEAP, 0);
                            if (SXM_E_OK != rc)
                            {
                                ERROR_PKT("Failed to init map for CFile section[%u]:HEAP (%s)",
                                          MOVIES_CFILE_SECT_HEAP, sxm_sdk_format_result(rc));
                            }
                        }
                        else
                        {
                            ERROR_PKT("Failed to clear CFile section[%u]:HEAP (%s)",
                                MOVIES_CFILE_SECT_HEAP, sxm_sdk_format_result(rc));
                        }
                    }
                    else
                    {
                        ERROR_PKT("Failed to clear CFile section[%u]:BASE (%s)",
                            MOVIES_CFILE_SECT_BASE, sxm_sdk_format_result(rc));
                    }
                }
                else
                {
                    service->work_times.mtime_ver = (byte)service->pData->root.sections[MOVIES_CFILE_SECT_BASE].version;
                }

                service->work_desc.mdesc_ver = (byte)service->pData->root.sections[MOVIES_CFILE_SECT_DESC].version;
            }
            else
            {
                /* Set the error here to reset the whole file below */
                rc = SXM_E_CORRUPT;
            }
        }
        else if (SXM_CFILE_FULLY_VALID == validationResult)
        {
            service->work_desc.mdesc_ver =
                (byte)service->pData->root.sections[MOVIES_CFILE_SECT_DESC].version;
            service->work_times.mtime_ver =
                (byte)service->pData->root.sections[MOVIES_CFILE_SECT_BASE].version;
        }
        else
        {
            /* Set the error here to reset the whole file below */
            rc = SXM_E_CORRUPT;
        }

        // Set data_status available bits
        if (service->work_desc.mdesc_ver != MOVIES_DESC_INVALID_VER)
        {
            service->data_status |= MOVIES_DSTAT_DESC;
        }

        if (service->work_times.mtime_ver != MOVIES_TIMES_INVALID_VER)
        {
            service->data_status |= MOVIES_DSTAT_TIMES;
        }

        if (SXM_E_OK == rc)
        {
            // Load regions
            for  (ix = 0; ix < STATEGRID_MAX_STATE_COUNT; ix++)
            {
                if ((0 != (service->data_status & MOVIES_DSTAT_TIMES)) &&
                    (0 != service->grid.bptr[ix]->region))
                {
                    sxm_stategrid_load_region(service->grid.dbfile, service->grid.bptr[ix],
                                              service->grid.bptr[ix]->region, FALSE);

                    // Convert index values back into pointers
                for  (jx = 0; jx < STATEGRID_MAX_AU_PER_STATE; jx++)
                    {
                    if  (service->grid.bptr[ix]->safe[jx].pl)
                        {
                            service->grid.bptr[ix]->safe[jx].pkt =
                                (byte *)&service->pData->p1.heap[service->grid.bptr[ix]->safe[jx].pktix];
                        }
                    }
                }
                else
                {
                memset(service->grid.bptr[ix], 0, sizeof(SXMStateGridBaseLine));
    }
            }
        }
        else
    {
            switch (0) { default: {

                /* Need to restart from the beginning
                   and collect all the sections again */

        // Clear out the CFile data structure before we start adding anything
        memset(service->pData, 0, sizeof(MoviesSave));

        // Add the Movies Sections to the CFile
                sxm_cfile_set_format((SXMCFileRootBlock*)service->pData,
                        MOVIES_SERVICE_NAME, MOVIES_CFILE_SCHEMA_VERSION);

                rc = sxm_cfile_add_section((SXMCFileRootBlock*)service->pData,
                                           MOVIES_CFILE_SECT_BASE,
                                           CSIZE(SXMStateGridBaseLine, STATEGRID_MAX_STATE_COUNT));
                if (SXM_E_OK != rc)
                {
                    ERROR_PKT("Failed to add CFile section[%u]:BASE (%s)",
                        MOVIES_CFILE_SECT_BASE, sxm_sdk_format_result(rc));
                    break;
                }

                rc = sxm_cfile_add_dsection((SXMCFileRootBlock*)service->pData,
                                            MOVIES_CFILE_SECT_HEAP, sizeof(SXMGridAU),
                                            MOVIES_TIMES_AU_HEAP_SIZE);
                if (SXM_E_OK != rc)
                {
                    ERROR_PKT("Failed to add CFile section[%u]:HEAP (%s)",
                        MOVIES_CFILE_SECT_HEAP, sxm_sdk_format_result(rc));
                    break;
                }

                rc = sxm_cfile_add_section((SXMCFileRootBlock*)service->pData,
                                           MOVIES_CFILE_SECT_DESC,
                                           CSIZE(MovieDescriptions, 1));
                if (SXM_E_OK != rc)
                {
                    ERROR_PKT("Failed to add CFile section[%u]:DESC (%s)",
                        MOVIES_CFILE_SECT_DESC, sxm_sdk_format_result(rc));
                    break;
                }

                rc = sxm_cfile_add_section((SXMCFileRootBlock*)service->pData,
                                           MOVIES_CFILE_SECT_NAMETEXT,
                                           CSIZE(SXMSector, MOVIES_NAME_BLOCKS));
                if (SXM_E_OK != rc)
                {
                    ERROR_PKT("Failed to add CFile section[%u]:NAMETEXT (%s)",
                        MOVIES_CFILE_SECT_NAMETEXT, sxm_sdk_format_result(rc));
                    break;
                }

                rc = sxm_cfile_add_section((SXMCFileRootBlock*)service->pData,
                                           MOVIES_CFILE_SECT_ACTORTEXT,
                                           CSIZE(SXMSector, MOVIES_ACTOR_BLOCKS));
                if (SXM_E_OK != rc)
                {
                    ERROR_PKT("Failed to add CFile section[%u]:ACTORTEXT (%s)",
                        MOVIES_CFILE_SECT_ACTORTEXT, sxm_sdk_format_result(rc));
                    break;
                }

                rc = sxm_cfile_add_section((SXMCFileRootBlock*)service->pData,
                                           MOVIES_CFILE_SECT_SYNTEXT,
                                           CSIZE(SXMSector, MOVIES_SYN_BLOCKS));
                if (SXM_E_OK != rc)
                {
                    ERROR_PKT("Failed to add CFile section[%u]:SYNTEXT (%s)",
                        MOVIES_CFILE_SECT_SYNTEXT, sxm_sdk_format_result(rc));
                    break;
                }

                rc = sxm_cfile_add_section((SXMCFileRootBlock*)service->pData,
                                           MOVIES_CFILE_SECT_PPOI,
                                           CSIZE(MoviesFavPersData, 1));
                if (SXM_E_OK != rc)
                {
                    ERROR_PKT("Failed to add CFile section[%u]:PPOI (%s)",
                        MOVIES_CFILE_SECT_PPOI, sxm_sdk_format_result(rc));
                    break;
                }

                if (SXM_CFILE_NOT_INITIALIZED == validationResult)
                {
                    DEBUG_PKT("Created CFile");
                }
                else
                {
                    WARN_PKT("Reset CFile");
                }

        service->grid.root->sections[MOVIES_CFILE_SECT_BASE].version = MOVIES_TIMES_INVALID_VER;
        service->grid.root->sections[MOVIES_CFILE_SECT_DESC].version = MOVIES_DESC_INVALID_VER;
        service->data_status = 0;

                rc = sxm_cfile_secure_all(service->hCycle, service->grid.root, NULL);
                if (SXM_E_OK == rc)
                {
                    DEBUG_PKT("Saved CFile to correct corruption");
                }
                else
                {
                    ERROR_PKT("Failed to save CFile (%s)", sxm_sdk_format_result(rc));
                    break;
                }

        service->grid.heap_sec = MOVIES_CFILE_SECT_HEAP;
        service->grid.pAU = &(service->pData->p1.heap[0].heap);
        for   (ix = 0; ix < STATEGRID_MAX_STATE_COUNT; ix++)
                {
                    service->grid.bptr[ix] = (SXMStateGridBaseLine *)&service->pData->p0.baseb[ix];
                }
            }} /* switch (0) { default: { */
        }

        if (SXM_E_OK == rc)
        {
    // Build Crossreference Index
    memset( service->xref, MOVIES_MAX_MVID, sizeof(service->xref) );
    for ( ix = 0; ix < service->pData->p2.mvdesc->mv_cnt ; ix++ )
            {
        service->xref[service->pData->p2.mvdesc->Movie[ix].mvid] = (byte)ix;
            }

    sxm_states_register();
        }
        else
        {
            /* Cleanup */
            sxe_free(service->pData);
            service->pData = NULL;

            sxm_cfile_close(service->hCycle, NULL);
            service->hCycle = NULL;
        }
    }
    else
    {
        ERROR_PKT("Failed to load CFile (%s)", sxm_sdk_format_result(rc));
    }

    LEAVE_PKT("%s", sxm_sdk_format_result(rc));
    return rc;
}

/*******************************************************************************
 *
 * Function    :  sxm_movies_protocol_stop
 *
 * Description :  Stops the Movies protocol.
 *
 * Parameters  :  None
 *
 * Returns     :  Nothing
 *
 * Note        :
 *
 ********************************************************************************/
void sxm_movies_protocol_stop(void)
{
    int ix;

    ENTER_PKT("");

    if  (service->hCycle)
    {
        Check_Pending_Changes(FALSE);

        if (sxm_movies_commit(NULL) != SXM_E_OK)
        {
            ERROR_PKT("Unable to store C-File.");
        }
        sxm_cfile_close(service->hCycle, NULL);
        service->hCycle = NULL;

        // The following are populated from tfile_alloc_and_read, so we have to make
        // sure to free these out before shutting down.
        if (service->pRatings)
        {
            sxe_free(service->pRatings);
            service->pRatings = NULL;
        }

        if  (service->pData)
        {
            for (ix = 0; ix < STATEGRID_MAX_STATE_COUNT; ix++)
                if  (service->grid.bptr[ix]->dbentry)
                {
                    sxe_free(service->grid.bptr[ix]->dbentry);
                    service->grid.bptr[ix]->dbentry = NULL;
                }
            sxe_free(service->pData);
            service->pData = NULL;
        }
    }

    sxm_states_unregister();

    LEAVE_PKT("");
    service = NULL;
}

/************************************************************************
 *                                                                      *
 *            TimeStamps and State                                      *
 *            ====================                                      *
 *                                                                      *
 ************************************************************************/

/*******************************************************************************
 *
 * Function    :  replay
 *
 * Description :  re-process any saved access units for the different states.
 *
 * Parameters  :  None
 *
 * Returns     :  Nothing
 *
 * Note        :
 *
 ********************************************************************************/
static void replay(void)
{
    int ix, jx;
    DEBUG_REQ("Replay AUs");

    //  prepare variable that keep track of whats been processed for the replay
    service->data_status |= MOVIES_DSTAT_REPLAY;
    for  (ix = 0; ix < STATEGRID_MAX_STATE_COUNT; ix++)
        if (BITP(service->grid.st_req, service->grid.bptr[ix]->region))
        {
            service->work_times.tot_au[ix] = 0;
            service->work_times.rcvd_au[ix] = 0;
        }

    //  re-process any saved access units for the different states
    for  (ix = (STATEGRID_MAX_STATE_COUNT-1); ix >= 0; ix--)
        if (BITP(service->grid.st_req, service->grid.bptr[ix]->region))
        {
            for  (jx = 0; jx < STATEGRID_MAX_AU_PER_STATE; jx++)
                if  (service->grid.bptr[ix]->safe[jx].pl)
                {
                    SXMBitBuff pkt;

                    service->grid.bptr[ix]->safe[jx].crc = 0;		//  force reload
                    sxm_bitbuff_setup(&pkt, service->grid.bptr[ix]->safe[jx].pkt, service->grid.bptr[ix]->safe[jx].pl);
                    complete(&pkt, service->grid.bptr[ix]->safe[jx].pkt, (int) service->grid.bptr[ix]->safe[jx].pl, FALSE);
                }
        }

    service->data_status &= (uint) ~MOVIES_DSTAT_REPLAY;
}


/*******************************************************************************
 *
 * Function    :  reload_state
 *
 * Description :  Reloads and sorts the extraction, adjusting the mbr if needed.
 *
 * Parameters  :  None
 *
 * Returns     :  Nothing
 *
 * Note        :
 *
 ********************************************************************************/
static void reload_state( void )
{
    int reload_res;
    SXMStateGridExtraction *ext = &service->grid.ext;

    reload_res = sxm_stategrid_reload(&service->grid);

    //  reduce the collection area if there are too many service->Theaters
    while ((reload_res != SXM_E_OK) || (sxm_stategrid_total_count(&service->grid) >= MOVIES_MAX_SITES))
    {
        const SXMMBR origin = ext->mbr;

        sxm_mbr_reduce(&origin, MOVIES_MBR_SHRINK_FACTOR, &ext->center, &ext->mbr);

        // Reload incase we had too many states returned
        if (reload_res != SXM_E_OK)
            reload_res = sxm_stategrid_reload(&service->grid);
    }

    buildTheaters();

    replay();

    service->data_status |= MOVIES_DSTAT_RELOAD_CHECK;
    Check_Pending_Changes(FALSE);
    service->data_status &= (uint) ~MOVIES_DSTAT_RELOAD_CHECK;
}

/*******************************************************************************
 *
 * Function    :  sxm_movies_check_timestamp
 *
 * Description :  Checks the timestamps of the cycle file sections.
 *
 * Parameters  :  None
 *
 * Returns     :  Nothing
 *
 * Note        :
 *
 ********************************************************************************/
void sxm_movies_check_timestamp( void )
{
    SXMSXeTime_t age;
    int ix;

    if  ( !(service->state & 2) )
    {
        SXMSXeTime_t timenow = sxm_cfile_time_now();

        if (!timenow || (timenow < service->grid.root->ts)) 
        {
            DEBUG_PKT("Ignore this check since section's time in future or time is invalid");
        }
        else
        {
            //  check the descriptions timestamp
            age = timenow - service->grid.root->sections[MOVIES_CFILE_SECT_DESC].ts;
            if  (age > MOVIES_DESC_MAX_AGE)
            {
                DEBUG_PKT("Description sections of file too old (%u)", age);
                service->data_status &= (uint) ~MOVIES_DSTAT_DESC;

                sxm_cfile_clear_section((SXMCFileRootBlock*)service->pData, MOVIES_CFILE_SECT_DESC);
                sxm_cfile_clear_section((SXMCFileRootBlock*)service->pData, MOVIES_CFILE_SECT_NAMETEXT);
                sxm_cfile_clear_section((SXMCFileRootBlock*)service->pData, MOVIES_CFILE_SECT_ACTORTEXT);
                sxm_cfile_clear_section((SXMCFileRootBlock*)service->pData, MOVIES_CFILE_SECT_SYNTEXT);

                service->grid.root->sections[MOVIES_CFILE_SECT_DESC].version = MOVIES_DESC_INVALID_VER;

                BITSET(service->sections_update, MOVIES_UPDATE_BIT_DESCRIPTIONS);
            }

            LOCK(service->grid.mutex);
            //  check the movie times timestamp
            age = timenow - service->grid.root->sections[MOVIES_CFILE_SECT_BASE].ts;
            if  (age > MOVIES_SHOWTIME_MAX_AGE)
            {
                DEBUG_PKT("Grid section of file too old (%u)", age);
                service->data_status &= (uint) ~MOVIES_DSTAT_TIMES;

                for (ix = 0; ix < STATEGRID_MAX_STATE_COUNT; ix++)
                {
                    if  (service->grid.bptr[ix]->dbentry)
                        sxe_free(service->grid.bptr[ix]->dbentry);
                    memset(service->grid.bptr[ix], 0, sizeof(SXMStateGridBaseLine));
                }
                sxm_cfile_clear_section((SXMCFileRootBlock*)service->pData, MOVIES_CFILE_SECT_BASE);
                sxm_cfile_clear_section((SXMCFileRootBlock*)service->pData, MOVIES_CFILE_SECT_HEAP);
                sxm_cfile_clear_section((SXMCFileRootBlock*)service->pData, MOVIES_CFILE_SECT_PPOI);
                sxm_cfile_map_init(service->grid.root, MOVIES_CFILE_SECT_HEAP, 0);

                service->grid.root->sections[MOVIES_CFILE_SECT_BASE].version = MOVIES_TIMES_INVALID_VER;

                BITSET(service->sections_update, MOVIES_UPDATE_BIT_TIMES);
                BITSET(service->sections_update, MOVIES_UPDATE_BIT_PPOI);
            }

            service->state |= 2;

            reload_state();

            if (((service->data_status & MOVIES_DSTAT_DATA_AVAIL) == MOVIES_DSTAT_DATA_AVAIL) && 
                (service->grid.ext.flags & SXM_SDK_FLAG_NOTIFY))
            {
                (*service->grid.ext.notification)(&service->grid.ext, service->grid.ext.usercx);
                service->grid.ext.flags &= (uint)~SXM_SDK_FLAG_NOTIFY;
            }

            UNLOCK(service->grid.mutex);
        }
    }
}

/************************************************************************
 *                                                                      *
 *            User Collection and Extraction Requests                   *
 *            =======================================                   *
 *                                                                      *
 ************************************************************************/

/*******************************************************************************
 *
 * Function    :  sxm_movies_user_request
 *
 * Description :  Sets up an Movies request.
 *
 * Parameters  :
 *          1  :  ext = Pointer to the service extraction structure.
 *
 * Returns     :  SXM_E_OK = Request created.
 *
 * Note        :
 *
 ********************************************************************************/
int sxm_movies_user_request( SXMStateGridExtraction *ext )
{
    ENTER_REQ(":ext=%p", ext);

    LOCK(service->grid.mutex);

    ext->state = SXM_GRID_EXT_STATE_ACTIVE;
    ext->flags = SXM_SDK_FLAG_NOTIFY;

    service->state |= 4;

    reload_state();

    UNLOCK(service->grid.mutex);

    LEAVE_REQ("%s", sxm_sdk_format_result(SXM_E_OK));
    return SXM_E_OK;
}

/*******************************************************************************
 *
 * Function    :  sxm_movies_user_modify
 *
 * Description :  Modifies an existing Movies request.
 *
 * Parameters  :
 *          1  :  mbr = pointer to the request bounding rectange.
 *          2  :  center = a point structure for the center of the request.
 *
 * Returns     :  SXM_E_OK = Request modified.
 *
 * Note        :
 *
 ********************************************************************************/
int sxm_movies_user_modify( const SXMMBR *mbr, const SXMPoint *center )
{
    ENTER_REQ(":mbr=%p, center=%p", mbr, center);

    LOCK(service->grid.mutex);

    if  (center)
        memcpy(&service->grid.ext.center, center, sizeof(SXMPoint));
    if  (mbr)
        memcpy(&service->grid.ext.mbr, mbr, sizeof(SXMMBR));

    service->grid.ext.state = SXM_GRID_EXT_STATE_ACTIVE;
    service->grid.ext.flags = SXM_SDK_FLAG_NOTIFY;

    service->state |= 4;

    reload_state();

    UNLOCK(service->grid.mutex);

    LEAVE_REQ("%s", sxm_sdk_format_result(SXM_E_OK));
    return SXM_E_OK;
}

/*******************************************************************************
 *
 * Function    :  sxm_movies_user_begin
 *
 * Description :  Begins an Movie extraction.
 *
 * Parameters  :
 *          1  :  center = a point structure for the center of the request.
 *
 * Returns     :  Nothing
 *
 * Note        :
 *
 ********************************************************************************/
void sxm_movies_user_begin( SXMPoint *center )
{
    ENTER_EXT(":center=%p", center);
    
    LOCK(service->grid.mutex);
    service->grid.ext.state = SXM_GRID_EXT_STATE_EXTRACTING;
    if (service->state & 0x04)
        sxm_stategrid_heap_rebuild(&service->grid, center);
    UNLOCK(service->grid.mutex);

    LEAVE_EXT("");
}

/*******************************************************************************
 *
 * Function    :  sxm_movies_user_end
 *
 * Description :  Ends an Movie extraction.
 *
 * Parameters  :  None
 *
 * Returns     :  Nothing
 *
 * Note        :
 *
 ********************************************************************************/
void sxm_movies_user_end( void )
{
    ENTER_EXT("");

    // Check for any deffered updates.
    Check_Pending_Changes(TRUE);

    LEAVE_EXT("");
}


/*******************************************************************************
 *
 * Function    :  sxm_movies_user_extract
 *
 * Description :  Extracts the next theater in list.
 *
 * Parameters  :
 *          1  :  pRet = a pointer to an SXM Theater Location that will be
 *                  populated with movie times data.
 *
 * Returns     :  SXM_E_OK = Extraction ended sucessfully.
 *             :  SXM_E_NOENT = No entry found.
 *
 * Note        :
 *
 ********************************************************************************/
int sxm_movies_user_extract( SXMMovieTheater *pRet )
{
    short res;
    int rr, hix, rc = SXM_E_OK;
    TheaterRecord *pRec;
    MoviesFavLocation *ifav;

    ENTER_EXT(":pRet=%p", pRet);

    memset(pRet, 0, sizeof(SXMMovieTheater));

    LOCK(service->grid.mutex);

    switch (0) { default:
    {
        if ((res = sxm_stategrid_heap_extract(&service->grid)) == -1 )
        {
            rc = SXM_E_NOENT;
            break;
        }

        pRec = &service->records[res];
        rr = (int) SXM_STATEGRID_UNPACK_STATE(pRec->id);
        if ((hix = sxm_stategrid_baseix(&service->grid, rr)) == -1)
        {
            rc = SXM_E_NOENT;
            break;
        }

        DEBUG_EXT("Extracting index %d.  StateID %d thid %d.  Heap Index %d",
            res, rr, SXM_STATEGRID_UNPACK_UID(pRec->id), hix);
        if ( read_theater_location_info(pRet, (SXMStateGridBaseLine *)service->grid.bptr[hix], (uint)pRec->id) != SXM_E_OK)
        {
            rc = SXM_E_NOENT;
            break;
        }

        // Calculate Distance
        pRet->distance = sxm_point_true_distance(service->grid.ploc[res].distance);

        pRet->user_flag = SXM_LOCATION_IS_IN_COLLECTION | SXM_LOCATION_IS_IN_EXTRACTION;
        if (service->PFavorites.active &&
            ((ifav = sxm_movies_is_poi_from_favorite_list(pRet->id)) != NULL))
        {
            pRet->user_flag |= (ushort) (SXM_LOCATION_IS_IN_PPOIS | ifav->ppoi_spec.type_flags);
            // NOTE: Assumption that the ppoi storage should have better or the same data
            //       in comparison to the regular location. This is happening due to sync
            //       between regular locations and ppoi storages during AU processing either
            //       set ppoi routine or broadcast data processing by *complete* function.
            DEBUG_EXT("Using ppoi dynamic data (request data is %p)", pRec);
            pRec = &ifav->fav_theater;
        }

        read_theater_movie_info(pRet , pRec);
    }}

    UNLOCK(service->grid.mutex);

    LEAVE_EXT("%s", sxm_sdk_format_result(rc));
    return rc;
}

/*******************************************************************************
 *
 * Function    :  sxm_movies_user_get_movie
 *
 * Description :  Extracts movie details by mvid/language.
 *
 * Parameters  :
 *          1  :  mvid = movie ID to extract.
 *          2  :  lang = Language to be extracted.
 *          3  :  pRet =  a pointer to an SXM Movie Object that will be
 *                  populated with movie details.
 *
 * Returns     :  SXM_E_OK = Extraction ended sucessfully.
 *             :  SXM_E_NOENT = no entry available
 *
 * Note        :  Will provide English if requested language is not present.
 *
 ********************************************************************************/
int sxm_movies_user_get_movie( byte mvid, SXMMovieLang lang, SXMMovieObject *pRet )
{
    int rc = SXM_E_OK;
    char *text_ptr;
    byte id = service->xref[mvid];

    ENTER_EXT("");

    memset(pRet, 0, sizeof(SXMMovieObject));
    pRet->id = mvid;

    if ( id >= MOVIES_MAX_MVID ) {
        rc = SXM_E_NOENT;
    }
    else
    {
        // Movie Run Time
        pRet->runtime = service->pData->p2.mvdesc->Movie[id].mvrun;

        // Movie Title
        if (service->pData->p2.mvdesc->Movie[id].nameOffset[lang])
        {
            text_ptr = service->pNameText + service->pData->p2.mvdesc->Movie[id].nameOffset[lang];
            strncpy(pRet->title, text_ptr, sizeof(pRet->title)-1);
        }
        else if (service->pData->p2.mvdesc->Movie[id].nameOffset[0])
        {
            text_ptr = service->pNameText + service->pData->p2.mvdesc->Movie[id].nameOffset[0];
            strncpy(pRet->title, text_ptr, sizeof(pRet->title)-1);
        }

        // Actor List
        if (service->pData->p2.mvdesc->Movie[id].actorOffset)
        {
            text_ptr = service->pActorText + service->pData->p2.mvdesc->Movie[id].actorOffset;
            strncpy(pRet->anames, text_ptr, sizeof(pRet->anames)-1);
        }

        // Synopsis
        if (service->pData->p2.mvdesc->Movie[id].synOffset[lang])
        {
            text_ptr = service->pSynText + service->pData->p2.mvdesc->Movie[id].synOffset[lang];
            strncpy(pRet->synopsis, text_ptr, sizeof(pRet->synopsis)-1);
        }
        else if (service->pData->p2.mvdesc->Movie[id].synOffset[0])
        {
            text_ptr = service->pSynText + service->pData->p2.mvdesc->Movie[id].synOffset[0];
            strncpy(pRet->synopsis, text_ptr, sizeof(pRet->synopsis)-1);
        }
    }

    LEAVE_EXT("%s", sxm_sdk_format_result(rc));
    return rc;
}


/************************************************************************
 *                                                                      *
 *            Preferred Points of Interest (PPOI)                       *
 *            ===================================                       *
 *                                                                      *
 ************************************************************************/

/***************************************************************************//**
 * Helper function to perform location id comparison over
 * MoviesFavLocation.
 *
 * \param[in] pLoc1 the first object to compare
 * \param[in] pLoc2 the second object to compare
 * \return returns the difference between p1 and p2. Value can be positive or
 *                 negative.
 *
 ******************************************************************************/
static int movies_index_compare_callback( const MoviesFavLocation *pLoc1,
                                          const MoviesFavLocation *pLoc2 )
{
    return ((int)(pLoc1->ppoi_spec.ppoi_id - pLoc2->ppoi_spec.ppoi_id));
}


/***************************************************************************//**
 * Helper function to perform location id comparison over TheaterRecord
 *
 * \param[in] pRec1 the first object to compare
 * \param[in] pRec2 the second object to compare
 * \return returns the difference between p1 and p2. Value can be positive or
 *                 negative.
 *
 ******************************************************************************/
static int movies_locations_index_compare_callback( const TheaterRecord *pRec1,
                                                    const TheaterRecord *pRec2 )
{
    return (pRec1->id - pRec2->id);
}

/***************************************************************************//**
 * Helper function to enhance c-like bsearch() function by performing additional
 * corner case checks which is usually is not done by stdlib implementation.
 *
 * \param[in] key this is the pointer to the object that serves as key for the
 *            search, type-casted as a void*
 * \param[in] base this is the pointer to the first object of the array where the
 *            search is performed, type-casted as a void*.
 * \param[in] nitems This is the number of elements in the array pointed by \p base
 * \param[in] size this is the size in bytes of each element in the array
 * \param[in] compare this is the function that compares two elements
 *
 * \return This function returns a pointer to an entry in the array that matches
 *         the search key. If key is not found, a \p NULL pointer is returned
 *
 ******************************************************************************/
static void* movies_bsearch(const void *key, const void *base, size_t nitems,
                             size_t size, int (*compare)(const void*, const void*))
{
    return nitems ? bsearch(key, base, nitems, size, compare) : NULL;
}

/***************************************************************************//**
 * Helper function to perform theater location state comparison over
 * MoviesFavLocation.
 *
 * \param[in] pLoc1 the first object to compare
 * \param[in] pLoc2 the second object to compare
 * \return returns the difference between p1 and p2. Value can be positive or
 *                 negative.
 *
 ******************************************************************************/
static int movies_locations_state_compare_callback( const MoviesFavLocation *pLoc1,
                                                    const MoviesFavLocation *pLoc2 )
{
    return ((int)(SXM_STATEGRID_UNPACK_STATE(pLoc1->ppoi_spec.ppoi_id) -
                  SXM_STATEGRID_UNPACK_STATE(pLoc2->ppoi_spec.ppoi_id)));
}

/***************************************************************************//**
 * The sxm_movies_is_favorite_state function checks if there are any
 * PPOIs in the state.
 *
 * \param[in] state State id to search for a PPOI locations.
 *
 * \return TRUE if there is PPOI in the region, FALSE otherwise.
 *
 ******************************************************************************/
static BOOL sxm_movies_is_favorite_state( int state )
{
    MoviesFavLocation *ret, key;

    key.ppoi_spec.ppoi_id = (uint)SXM_STATEGRID_ID_PACK(state, 0 /* doesn't matter */);

    ret = (MoviesFavLocation*)
        movies_bsearch(&key, service->PFavorites.fav_data->locations,
            service->PFavorites.fav_data->count, sizeof(key),
            (int (*)(const void*, const void*))movies_locations_state_compare_callback);

    return ret ? TRUE : FALSE;
}

/***************************************************************************//**
 * This function calculates the set of states which are intersected with
 * expected POI extraction MBR.
 *
 * \param[in] mbr POI extraction mbr, see \ref SXMMBR
 * \param[in] service_mask the service related part of the POI extraction filter
 *
 * \retval SXM_E_OK intersection has been found and internal POI extraction
 *                  information has been updated
 * \retval SXM_E_INVAL Invalid MBR provided
 * \retval SXM_E_NOENT No states are covered by the MBR or the service has
 *                     nothing to provide in accordance with the requested mask.
 ******************************************************************************/
int sxm_movies_user_poi_begin(const SXMMBR *mbr, const ushort service_mask) {
    int rc = SXM_E_OK;
    MoviesPoiExtract *ppe = &service->PoiExtract;

    // Initialize the state. Remaining part of the function will find data which
    // can be extracted based on application request and move extraction into the
    // proper state if needed.
    ppe->mask_src_origin = SXM_POI_EXT_INACTIVE;
    if (mbr) {
        sxm_states_lookup((SXMMBR *)mbr, service->PoiExtract.st_list, 0);
        BITSET(ppe->mask, POI_EXT_HAS_VALID_MBR_BIT);
        ppe->mbr = *mbr;
    }
    else {
        memset(service->PoiExtract.st_list, 0xFF, sizeof(service->PoiExtract.st_list));
        ppe->mask = 0; // No special conditions
        memset(&ppe->mbr, 0, sizeof(ppe->mbr));
    }

    if (service_mask == SXM_LOCATION_ALL) {
        // No specific mask set, thus, the application wants to see all
        // locations. However, the mbr can be provided and the service needs to
        // take it into account even for that case
        ppe->mask_src_origin |= SXM_POI_EXT_GRID;
        if (!mbr) {
            DEBUG_EXT("Whole GRID area requested for POI extraction");
            BITCLR(ppe->mask, POI_EXT_HAS_VALID_MBR_BIT);
            BITSET(ppe->mask, POI_EXT_ALL_REGION_BIT);
        }
    }
    else {
        if (service_mask & (SXM_LOCATION_IS_IN_COLLECTION |
                            SXM_LOCATION_IS_IN_EXTRACTION)) {
            // Application asks about the grid-like extraction. Here, we
            // need to see if the collection/request has been set.
            if (service->grid.ext.state == SXM_GRID_EXT_STATE_IDLE) {
                DEBUG_EXT("No active collection, no states to look at for MBR");
                rc = SXM_E_NOENT;
            }
            // At least the request has been set. Since the collection set the
            // fact of having EXTRACTED mask doesn't hurt anyone. The code
            // should look through the grid's states and mark those stations
            // which belong to the extraction set by corresponding flag.
            else if (service_mask & SXM_LOCATION_IS_IN_COLLECTION) {
                if (mbr) {
                    SXMMBR overlapMbr;

                    DEBUG_EXT("Collection selected, mbr filtration");

                    // In order to reduce set of states for iteration the
                    // intersection between collection mbr and requested
                    // mbr can be used.
                    if (!sxm_mbr_intersects_get(mbr, &service->grid.ext.mbr, &overlapMbr)) {
                        // there is no intersection, thus no regions to iterate
                        DEBUG_EXT("There is no overlapped region for both "
                                  "collection and requested mbrs");
                        rc = SXM_E_NOENT;
                    }
                    else {
                        ppe->mask_src_origin |= SXM_POI_EXT_GRID;
                    }
                }
            }
            else if (service->grid.sp > 0) { // SXM_LOCATION_IS_IN_EXTRACTION is set
                DEBUG_EXT("Extraction selected while the request has locations");
                // Only EXTRACTED items requested in the mask and there are
                // some locations inside the extraction set.
                ppe->mask_src_origin |= SXM_POI_EXT_EXTRACTION;
            }
            else {
                DEBUG_EXT("Nothing to extract");
                // Nothing to extract.
                rc = SXM_E_NOENT;
            }
        }

        // Additionally check the PPOI flag to start with them if requested
        if ((service_mask & SXM_LOCATION_IS_IN_PPOIS) && service->PFavorites.active) {
            DEBUG_EXT("PPOI selected while ppoi is active");
            // Application wishes to see PPOI during this extraction.
            ppe->mask_src_origin |= SXM_POI_EXT_PPOI;
            rc = SXM_E_OK;
        }
    }

    if (rc == SXM_E_OK) {
        // Sync-up origin and working masks
        ppe->mask_src = ppe->mask_src_origin;
        if (ppe->mask_src_origin == SXM_POI_EXT_INACTIVE) {
            rc = SXM_E_NOENT;
        }
    }

    return rc;
}


/***************************************************************************//**
 * This function provides corresponded dynamic data for the regular
 * location if it exists.
 *
 * \param[in] index location unique id
 * \param[in] ix region index among 4 supported for collection
 *
 * \retval NULL no record found
 * \retval not-NULL valid pointer to corresponded record
 *
 ******************************************************************************/
static TheaterRecord* sxm_movies_get_poi_data( int index, int ix )
{
    TheaterRecord *ret, key;

    // Only this field will be used, thus, do designated init
    key.id = index;

    ret = (TheaterRecord*)
        movies_bsearch(&key, &service->records[service->grid.hstarts[ix]],
            (size_t)(service->grid.hstarts[ix + 1] - service->grid.hstarts[ix]), sizeof(key),
            (int (*)(const void*,const void*)) movies_locations_index_compare_callback);

    return ret;
}


/***************************************************************************//**
 * This function returns pointer to the PPOI data structure which matches the
 * theater id (state << 16) | thid).
 *
 * \param[in] index unique id of the location (state << 16) | thid)
 *
 * \retval NULL no record found
 * \retval not-NULL valid pointer to corresponding record
 *
 ******************************************************************************/
static MoviesFavLocation* sxm_movies_is_poi_from_favorite_list( uint index )
{
    MoviesFavLocation *ret, key;

    // Only this field will be used, thus, do designated init
    key.ppoi_spec.ppoi_id = index;

    ret = (MoviesFavLocation*)
        movies_bsearch(&key, service->PFavorites.fav_data->locations,
                service->PFavorites.fav_data->count, sizeof(key),
                (int (*)(const void*,const void*))movies_index_compare_callback);

    return ret;
}


/**************************************************************************//**
* The function sxm_movies_user_ppoi_modify populates the PPOI
* structure \ref MoviesFavorites with information from the movies service
* database and readies the movies PPOIs for use by the service.

* \param[in] pPpoiIndex pointer to the array of ids provided by the application,
*                        see \ref SXMMovieLocation::thid.
* \param[in] maxCount the number of PPOIs provided by the application.
* \param[in] notification notification callback.
* \param[in] usercx user data passed to each callback call
*
* \retval SXM_E_OK Success
* \retval SXM_E_NOMEM Failed to compose cumulative list of PPOIs due to
*                     lack of memory
*
******************************************************************************/
int sxm_movies_user_ppoi_modify( const SXMMoviePPOISpec *pPpoiIndex, const uint maxCount,
                                 SXMGridPPOIExtCallback_t notification, ptr usercx )
{
    int rc = SXM_E_OK;
    uint i;
    MoviesFavLocation *p_loc;
    MoviesFavorites *pf = &service->PFavorites;

    if (maxCount == 0)
    {
        // Cleanup internal storage
        pf->fav_data->count = 0;
        memset(pf->fav_data->locations, 0, sizeof(pf->fav_data->locations));
        rc = SXM_E_INVAL; // This code is used for internal needs only and
                          // won't be seen by the caller
    }
    else
    {
        uint uniq = 0;

        // Check current ppoi set - it may have data to share for new set
        if (pf->fav_data->count != 0)
        {
            memset(pf->mask, 0, sizeof(pf->mask));
            memset(pf->new_mask, 0, sizeof(pf->new_mask));

            // Find all record which shall remain after update marking each of them
            // inside two independent masks to avoid additional search during internal
            // ppoi set update among apparently not sorted list of new ppois.
            for (i = 0; i < maxCount; ++i)
            {
                MoviesFavLocation *ifav;
                ifav = sxm_movies_is_poi_from_favorite_list(pPpoiIndex[i].ppoi_id);
                if (ifav)
                {
                    // Set bit for the existing record which belong to the new set
                    BITS(pf->mask, ifav - &pf->fav_data->locations[0]);
                    // Set bit for the new record which belong to existing set
                    BITS(pf->new_mask, i);
                    ifav->ppoi_spec = pPpoiIndex[i]; // Update just user flags
                }
                else
                {
                    ++uniq;
                }
            }
            if (uniq == maxCount)
            {
                // No duplicates detected, thus pretend we've got nothing
                // to keep among existing points and can blindly apply new set
                DEBUG_REQ("All ppois are new, apply blindly all of them");
                pf->fav_data->count = 0;
            }
            else if (!uniq && (maxCount == pf->fav_data->count))
            {
                DEBUG_REQ("There are no new PPOIs, skip this request");
                rc = SXM_E_NOENT;
            }
        }

        // Check current ppoi set - it may still have data to share for new set
        if (pf->fav_data->count == 0)
        {
            DEBUG_REQ("Apply full set of new PPOIs");

            // Just put all ids into internal storage
            pf->fav_data->count = maxCount;
            for (p_loc = &pf->fav_data->locations[0], i = 0;
                 i < pf->fav_data->count;
                 ++i, ++p_loc)
            {
                p_loc->ppoi_spec = pPpoiIndex[i];
                // Clean up only in case if we here due to completely new set of ppois
                if (uniq == maxCount)
                {
                    memset(&p_loc->fav_theater, 0, sizeof(p_loc->fav_theater));
                }
            }
        }
        else if (rc == SXM_E_OK)
        {
            uint p_loc_idx = 0;

            // Put new record into the fav-list using just releases slots or
            // slots which have not been used by current set of PPOIs.
            for (i = 0; i < maxCount; ++i)
            {
                if (!BITP(pf->new_mask, i))
                {
                    p_loc = NULL;
                    // The station is out of the list detected, need to find place for it
                    for (;p_loc_idx < (uint)ARRAY_SIZE(pf->fav_data->locations); ++p_loc_idx)
                    {
                        if (!BITP(pf->mask, p_loc_idx))
                        {
                            p_loc = &pf->fav_data->locations[p_loc_idx];
                            break;
                        }
                    }
                    if (p_loc)
                    {
                        memset(p_loc, 0, sizeof(*p_loc)); // Clean up the slot
                        p_loc->ppoi_spec = pPpoiIndex[i]; // Update id & flags
                        BITS(pf->mask, p_loc_idx); // Mark it as used
                    }
                    else
                    {
                        // This is a barely possible case since there is a check that
                        // list of newly added and remaining PPOIs shall not exceed
                        // SXM_MOVIES_PPOI_MAX records
                        DEBUG_REQ("Failed to find empty slot for new PPOI, stop update");
                        rc = SXM_E_NOMEM;
                        break;
                    }
                }
            }

            // Move the tail of the array if it still has mix of used and unused slots
            if (pf->fav_data->count > (p_loc_idx + 1))
            {
                int used_idx = (int)pf->fav_data->count - 1,
                    free_idx = 0;

                while (free_idx < used_idx)
                {
                    // Looking for free
                    for (; free_idx < (int)ARRAY_SIZE(pf->fav_data->locations); ++free_idx)
                    {
                        if (!BITP(pf->mask, free_idx))
                        {
                            // Found
                            break;
                        }
                    }
                    // Looking for used
                    for (; used_idx >= 0; --used_idx)
                    {
                        if (BITP(pf->mask, used_idx))
                        {
                            // Found
                            break;
                        }
                    }

                    // Move data from used one to the free one
                    if (free_idx < used_idx)
                    {
                        // Mark free slot as used on
                        BITS(pf->mask, free_idx);
                        // Mark found used slot as free one since it
                        // can be reused.
                        BITC(pf->mask, used_idx);
                        // Copy the data
                        pf->fav_data->locations[free_idx] = pf->fav_data->locations[used_idx];
                    }
                }

                pf->fav_data->count = (uint)free_idx;
            }
            else
            {
                // Update number of PPOIs
                pf->fav_data->count = p_loc_idx + 1;
            }
        }

        if (rc == SXM_E_OK)
        {
            // sort favorite locations by id
            qsort(pf->fav_data->locations, pf->fav_data->count,
                sizeof(*pf->fav_data->locations),
                (int (*)(const void*, const void*))movies_index_compare_callback);
        }
    }

    /* Either the request has something new or the the PPOI set from C-File
     * has the same values as the caller set, but it's the PPOI creation */
    if ((rc == SXM_E_OK) || ((rc == SXM_E_NOENT) && !pf->active))
    {
        pf->dirty_flag = 0;
        pf->user_flags = 0;
        pf->notification = notification;
        pf->usercx = usercx;
        pf->active = TRUE;

        // Replay all aus since they may have data for ppois
        replay();

#ifndef SXM_DEBUG_PRODUCTION
        DEBUG_REQ("PPOI list has %u item(s)", pf->fav_data->count);
        for (i = 0; i < pf->fav_data->count; ++i)
        {
            const MoviesFavLocation *loc = &pf->fav_data->locations[i];
            UNUSED_VAR(loc);
            DEBUG_REQ("(%c) theater %08x [%4u:%4u] [%04x]",
                ((loc->ppoi_spec.ppoi_id == (uint)loc->fav_theater.id) ? '*' : ' '),
                loc->ppoi_spec.ppoi_id,
                SXM_STATEGRID_UNPACK_STATE(loc->ppoi_spec.ppoi_id),
                SXM_STATEGRID_UNPACK_UID(loc->ppoi_spec.ppoi_id),
                loc->ppoi_spec.type_flags);
        }
#endif
        rc = SXM_E_OK;
    }
    else if ((rc == SXM_E_INVAL) || (rc == SXM_E_NOENT))
    {
        // All set w/o real PPOI content modifications.
        rc = SXM_E_OK;
    }

    service->grid.root->sections[MOVIES_CFILE_SECT_PPOI].count = (ushort)service->PFavorites.fav_data->count;
    BITSET(service->sections_update, MOVIES_UPDATE_BIT_PPOI);

    return rc;
}


/***************************************************************************//**
 * This function extracts an individual location with the POI filter settings
 * and from expected POI extracted MBR
 *
 * \param[out] pRet a pointer to an SXM Theater Location that will be
 *                   filled up with movie data, see \ref SXMMovieTheater
 *
 * \retval SXM_E_OK    if data has been extracted
 * \retval SXM_E_NOENT if no entry found
 * \retval SXM_E_INVAL if found entry is out of expected POI MBR
 * \retval SXM_E_BAD_DB cannot access database
 *
 ******************************************************************************/
int sxm_movies_user_poi_extract( SXMMovieTheater *pRet )
{
    int rc = SXM_E_OK;
    int extracted = 0, ix;
    SXMPoint loc;
    MoviesPoiExtract *ppe = &service->PoiExtract;

    ENTER_EXT("(pRet: %p)", pRet);

    while (!extracted && (ppe->state_index_extract <= STATEGRID_MAX_STATE))
    {
        while ( (ppe->state_index_extract <= STATEGRID_MAX_STATE) &&
                !BITP(ppe->st_list, ppe->state_index_extract) )
        {
            ++(ppe->state_index_extract);
        }

        if (ppe->state_index_extract != ppe->grid_buff_poi.region)
        {
            if ((ppe->p_grid_base == &ppe->grid_buff_poi) &&
                ppe->grid_buff_poi.dbentry)
            {
                sxe_free(ppe->grid_buff_poi.dbentry);
            }
            memset(&ppe->grid_buff_poi, 0, sizeof(ppe->grid_buff_poi));
            ppe->grid_buff_poi.region = -1;

            if (!sxm_stategrid_state_has_data(&service->grid, ppe->state_index_extract))
            {
                DEBUG_EXT("There is no data for state 0x%X, thus moving to another one", ppe->state_index_extract);
                ++(ppe->state_index_extract);
                continue;
            }

            LOCK(service->grid.dbmutex);
            if (service->grid.updated == TRUE)
            {
                rc = sxm_stategrid_database_reload(&service->grid);
                if (rc < 0) {
                    ERROR_DBF("Failed to reload database (%s)", 
                        sxm_sdk_format_result(-rc));
                    rc = SXM_E_BAD_DB;
                    UNLOCK(service->grid.dbmutex);
                    break;
                }
                else {
                    rc = SXM_E_OK;
                }
            }

            sxm_stategrid_load_region(service->grid.dbfile, &ppe->grid_buff_poi,
                ppe->state_index_extract, FALSE);
            UNLOCK(service->grid.dbmutex);

            if (!ppe->grid_buff_poi.dbentry)
            {
                ERROR_EXT("Unable to load entry table for state 0x%X", ppe->state_index_extract);
                ++(ppe->state_index_extract);
                continue;
            }

            // Use own location for the baseline data
            ppe->p_grid_base = &ppe->grid_buff_poi;
            DEBUG_EXT("Loaded region 0x%X", ppe->state_index_extract);
        }

        rc = read_theater_location(&loc, ppe->p_grid_base,
                                   ppe->thid_index_extract);
        if (rc == SXM_E_OK)
        {
            // Either region should be valid and station belongs to it,
            // or all regions have been requested.
            if (!ISBITSET(ppe->mask, POI_EXT_ALL_REGION_BIT) &&
                ISBITSET(ppe->mask, POI_EXT_HAS_VALID_MBR_BIT) &&
                !sxm_mbr_inside(&service->PoiExtract.mbr, &loc))
            {
                rc = SXM_E_INVAL;
            }
        }
        if (rc == SXM_E_OK)
        {
            TheaterRecord *rec = NULL;
            MoviesFavLocation *ifav;
            const uint id = (uint)SXM_STATEGRID_ID_PACK(ppe->state_index_extract, ppe->thid_index_extract);
            ushort flags = 0;

            DEBUG_EXT("Loaded thid 0x%X", ppe->thid_index_extract);

            LOCK(service->grid.mutex);

            ix = sxm_stategrid_baseix(&service->grid, ppe->state_index_extract);
            if (ix >= 0)
            {
                flags |= SXM_LOCATION_IS_IN_COLLECTION;

                // Based on current logic the MBR kept by extraction data structure
                // contains only points with dynamic data, thus, this check is
                // enough to say that the point has dynamic data from the collection
                if (sxm_mbr_inside(&service->grid.ext.mbr, &loc))
                {
                    flags |= SXM_LOCATION_IS_IN_EXTRACTION;
                }
            }

            UNLOCK(service->grid.mutex);

            if (service->PFavorites.active &&
                ((ifav = sxm_movies_is_poi_from_favorite_list(id)) != NULL))
            {
                flags |= (ushort) (SXM_LOCATION_IS_IN_PPOIS | ifav->ppoi_spec.type_flags);

                // Keep this pointer for future usage if the point data is outside
                // the extraction area.
                rec = &ifav->fav_theater;
            }

            // Check service and user flags to detect necessity of the station
            if (ppe->service_filter == SXM_LOCATION_ALL)
            {
                extracted = !0;
            }
            else if (flags & ppe->service_filter)
            {
                if ((flags & ppe->service_filter) == SXM_LOCATION_IS_IN_PPOIS)
                {
                    extracted = (!ppe->ppoi_filter ||
                                 (flags & ppe->ppoi_filter));
                }
                else
                {
                    extracted = !0;
                }
            }

            if (extracted)
            {
                memset(pRet, 0, sizeof(*pRet));

                rc = read_theater_location_info(pRet, ppe->p_grid_base, id);
                if (rc == SXM_E_OK)
                {
                    pRet->user_flag = flags;
                    /* no distance even if available */
#if SXM_USE_FIX
                    pRet->distance = sxm_fix_int(-1);
#else
                    pRet->distance = -1;
#endif

                    // Since we're here the dynamic data should be provided to the application.
                    // Thus, we can use either PPOI storage or regular stations collection storage.
                    // At this moment data from PPOIs storage might be already found and taking into
                    // account that data is the same in both places or at least PPOI data is better
                    // there is no need to search for the data among regular location collection.
                    if (!rec && (flags & SXM_LOCATION_IS_IN_EXTRACTION))
                    {
                        rec = sxm_movies_get_poi_data((int)id, ix);
                    }

                    if (rec)
                    {
                        read_theater_movie_info(pRet, rec);
                    }
                }
                else
                {
                    DEBUG_EXT("Failed to extract data for THID 0x%X",
                        ppe->thid_index_extract);
                    extracted = 0; /* No extraction performed */
                }
            }
            ++(ppe->thid_index_extract);
        }
        else if (rc == SXM_E_INVAL)
        {
            DEBUG_EXT("There is no thid 0x%X in 0x%X. move to next thid",
                service->PoiExtract.thid_index_extract, ppe->state_index_extract);
            ++(ppe->thid_index_extract);
        }
        else if (rc == SXM_E_NOENT)
        {
            DEBUG_EXT("There are no more thids in 0x%X. move to the next state",
                ppe->state_index_extract);
            ++(ppe->state_index_extract);
            ppe->thid_index_extract = 1;
        }
    }

    if (ppe->state_index_extract == STATEGRID_MAX_STATE)
         rc = SXM_E_NOENT;

    LEAVE_EXT("%s", sxm_sdk_format_result(rc));
    return rc;
}

/*******************************************************************************
* This is the Service Message handler.
* This function runs once the message has come to via the service's monitor
* queue. Possible messages include:
*
* #MOVIES_RFD_DONE - this indicates an RFD collection has taken place and all
* related data have been released.
*
* \param[in] msgType message type
* \param[in] msgSize message size
* \param[in] pData   Pointer to message data.
*
********************************************************************************/
void sxm_movies_msg_hander(uint msgType, uint msgSize, void *pData) {
    UNUSED_VAR(msgSize);
    UNUSED_VAR(pData);

    if (msgType == MOVIES_RFD_DONE) {
        /* Move back to idle state */
        service->rfd.state = MOVIES_RFD_STATE_IDLE;
    }
    else {
        DEBUG_API("Unknown message %u", msgType);
    }
}
