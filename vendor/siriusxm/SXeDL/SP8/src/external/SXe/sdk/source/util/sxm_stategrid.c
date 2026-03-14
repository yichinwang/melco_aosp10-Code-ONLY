/******************************************************************************/
/*                Copyright (c) Sirius XM Satellite Radio, Inc.               */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Satellite Radio, Inc.      */
/******************************************************************************/
/***************************************************************************//**
 *
 * \file sxm_stategrid.c
 * \author Frank Falcone
 * \date 28/10/2014
 * \brief Common operations for services that use state grids
 *        for location referencing (Movies)
******************************************************************************/

#define DEBUG_TAG "stategrid"

#include <util/sxm_common_internal.h>
#include <util/sxm_noname_internal.h>
#include <util/sxm_grid.h>

/************************************************************************
 *                                                                      *
 *            Function Predefinition                                    *
 *            ======================                                    *
 *                                                                      *
 ************************************************************************/
int sxm_stategrid_count(SXMStateGridService *grid, int idx);

/***************************************************************************//**
 * \name Data Builders
 *
 * 'heap' is a heap of station indexes sorted by distance from the collection
 * point (the 'distance' function). The actual distance is R * sqrt(distance)
 * but the distance function is monotonic and good enough for compares.
 *
 * The heap is only built at the 'begin' point, and is destroyed during
 * extraction.
 *
 * @{
 ******************************************************************************/
/***************************************************************************//**
 * Allocates heap structure for sorting the stations entries during extraction.
 *
 * \param[in] grid a pointer to an initialized grid structure
 * \param[in] depth expressed as the number of station indexes
 *
 * \retval SXM_E_OK success
 * \retval SXM_E_NOMEM memory allocation failed
 *
 ********************************************************************************/
int sxm_stategrid_heap_alloc(SXMStateGridService *grid, size_t depth)
{
    int rc;
    size_t heapsize, locsize;

    // allocation sizes
    heapsize = depth * sizeof(short);
    locsize = depth * sizeof(SXMGridLocation);

    // clear sizes
    grid->heapsize = grid->locsize = 0;

    // attempt to create the heap structures
    grid->pheap = (short *)sxe_malloc(heapsize);
    if (grid->pheap != NULL)
    {
        grid->ploc = (SXMGridLocation *)sxe_malloc(locsize);
        if (grid->ploc == NULL)
        {
            sxe_free(grid->pheap);
            grid->pheap = NULL;
            rc = SXM_E_NOMEM;
        }
        else
        {
            grid->heapsize = heapsize;
            grid->locsize = locsize;
            rc = SXM_E_OK;
        }
    }
    else
    {
        rc = SXM_E_NOMEM;
    }

    return rc;
}

/***************************************************************************//**
 * Destroys the heap structure for sorting the stations entries during extraction.
 *
 * \param[in] grid a pointer to an initialized grid structure
 *
 ********************************************************************************/
void sxm_stategrid_heap_free(SXMStateGridService *grid)
{

    // free any existing instances
    if (grid->pheap != NULL)
    {
        sxe_free(grid->pheap);
        grid->pheap = NULL;
        grid->heapsize = 0;
    }

    if (grid->ploc != NULL)
    {
        sxe_free(grid->ploc);
        grid->ploc = NULL;
        grid->locsize = 0;
    }

    return;
}

/***************************************************************************//**
 * Inserts a record into the heap according to distance from center point.
 *
 * Extractions are sorted from the supplied center sort point. The objects
 * (actually the indexes into the loc array) are held in a heap structure,
 * based on the distance metric in the loc array).
 *
 * \param[in] grid a pointer to an initialized state grid structure
 * \param[in] rn record number to insert into heap
 *
 ********************************************************************************/
void sxm_stategrid_heap_insert(SXMStateGridService *grid, short rn)
{
    int ix = grid->hc;
    SXMFLOAT d0 = grid->ploc[rn].distance;

    grid->pheap[grid->hc++] = rn;
    while (ix > 0)
        if  (d0 >= grid->ploc[grid->pheap[(ix-1)/2]].distance)
            return;
        else
        {
            grid->pheap[ix] = grid->pheap[(ix-1)/2];
            ix = (ix-1)/2;
            grid->pheap[ix] = rn;
        }
}

/***************************************************************************//**
 * The routine returns the location at the top of the heap, removing that entry
 * and rebuilding the heap for the next-closest location
 *
 * \param[in] grid a pointer to an initialized state grid structure
 *
 * \return the loc index of the next closest object
 *
 ********************************************************************************/
short sxm_stategrid_heap_extract(SXMStateGridService *grid)
{
    short ret = grid->pheap[0];
    int curr = 0;
    int n1, n2;
    short ix1, ix2;

    while ((2*curr+1) < grid->hc)
    {
        n1 = 2*curr+1;
        n2 = 2*curr+2;

        if  (n2 == grid->hc)
        {
            grid->pheap[curr] = grid->pheap[n1];
            curr = n1;
            break;
        }
        ix1 = grid->pheap[n1];
        ix2 = grid->pheap[n2];

        if (ix1 == -1)
        {
            if (ix2 == -1)
                break;
            else
            {
                grid->pheap[curr] = ix2;
                curr = n2;
            }
        }
        else if (ix2 == -1)
        {
            grid->pheap[curr] = ix1;
            curr = n1;
        }
        else
        {
            if  (grid->ploc[ix1].distance < grid->ploc[ix2].distance)
            {
                grid->pheap[curr] = ix1;
                curr = n1;
            }
            else
            {
                grid->pheap[curr] = ix2;
                curr = n2;
            }
        }
    }
    grid->pheap[curr] = -1;
    return ret;
}

/***************************************************************************//**
 * Rebuilds the heap for a given center point.
 *
 * If the service is given a new sort point, but does not need to re-evaluate
 * the list of objects, or is starting a new extraction at the same point
 * before, the existing heap can be recreated. The \ref sxm_stategrid_heap_rebuild
 * routine constructs a heap from the existing loc array, updating the distance
 * values according to the new sort point.
 *
 * \param[in] grid a pointer to an initialized state grid structure
 * \param[in] center the new center (sort) point
 *
 ********************************************************************************/
void sxm_stategrid_heap_rebuild(SXMStateGridService *grid, SXMPoint *center)
{
    uint i;
    short j;

    if  (center != NULL)
    {
        memcpy(&grid->ext.center, center, sizeof(SXMPoint));
        //  rebuild the distances
        for  (i = 0; i < grid->sp; i++)
        {
            grid->ploc[i].distance = sxm_point_distance(center, &grid->ploc[i].p);
        }
    }

    //  build the heap at this point, ready for extract
    grid->hc = 0;
    grid->pheap[0] = -1;
    for  (j = 0; j < (short)(grid->sp); j++)
        sxm_stategrid_heap_insert(grid, j);
}
/** @} */

/***************************************************************************//**
 * Adds a location record.
 *
 * Once the service has access to the baseline database entries, it can construct
 * the list of objects to be returned in the extraction.  The list is contained in
 * the loc array.  Elements are added to the end of this list using the
 * \ref sxm_stategrid_add_location routine
 *
 * \param[in] grid a pointer to an initialized grid structure
 * \param[in] lon the longitude of the location, in signed decimal degrees
 * \param[in] lat the latitude of the location, in signed decimal degrees
 *
 ********************************************************************************/
void sxm_stategrid_add_location(SXMStateGridService *grid, SXMFLOAT lon, SXMFLOAT lat)
{
    SXMPoint other;

    other.lon = lon;
    other.lat = lat;
    grid->ploc[grid->sp].p = other;
    grid->ploc[grid->sp].distance = sxm_point_distance(&grid->ext.center, &grid->ploc[grid->sp].p);
}

/***************************************************************************//**
 * Returns the index of a region (State) if it is loaded.
 *
 * The sxm_grid_baseix routine determines if a region is one that is currently
 * being collected, and returns the index in the bptr array if it is.
 *
 * \param[in] grid a pointer to an initialized grid structure
 * \param[in] region State ID to load
 *
 * \return  index of loaded region, -1 if not loaded
 *
 ********************************************************************************/
int sxm_stategrid_baseix(SXMStateGridService *grid, int region)
{
    int i;

    if (region)
        for (i = 0; i < STATEGRID_MAX_STATE_COUNT; i++)
            if  (grid->bptr[i]->region == region)
                return i;
    return -1;
}

/***************************************************************************//**
 * Check and save access unit (AU).
 *
 * If an incoming Access Unit lies within one of the regions being collected,
 * the \ref sxm_stategrid_aucheck routine will add that data to the collection, unless
 * it is a simple repeats (same signature) of data already received.
 *
 * \note It validates AU by computing CRC and saving with timestamp.
 * \note The AU may originate from the broadcast or from the CFile AU cache
 * during replay.
 *
 * \param[in] grid a pointer to an initialized grid structure
 * \param[in] hix index of loaded baselines for region containing the AU
 * \param[in] fp a pointer to the common packet data structure
 * \param[in] aucnt the sequence number of this access unit in the region
 *
 * \retval 1 if AU CRC check passed, or AU was already saved
 *              (the service must process the packet)
 * \retval 0 if AU CRC check failed (no further processing required)
 *
 ********************************************************************************/
int sxm_stategrid_aucheck(SXMStateGridService *grid, int hix, SXMPacket *fp, int aucnt)
{
    SXMStateGridBaseLine *b = grid->bptr[hix];
    int ix;

    if  (sxm_crc32_check(fp->packet, fp->pl, &fp->crc) == 0)
        return 0;

    //  if this AU is beyond the range of saved aus, process but don't save it
    if (aucnt >= STATEGRID_MAX_AU_PER_STATE)
        return 1;

    //  if this AU is the same as the previous one, ignore it
    if  (fp->crc == b->safe[aucnt].crc)
        return 0;

    //  pick one off the heap
    if  (b->safe[aucnt].pkt == NULL)
    {
        if ((ix = sxm_cfile_map_alloc(grid->root, grid->heap_sec, 1)) == -1)
        {
            PLOG_DBF("AU heap is full");
            return 0;
        }
        b->safe[aucnt].pktix = (uint)ix;
        b->safe[aucnt].pkt = (byte *)&grid->pAU[ix];
    }

    //  only copy if the addresses are different (i.e. not a rebuild)
    if (b->safe[aucnt].pkt != fp->packet)
        memcpy(b->safe[aucnt].pkt, fp->packet, fp->pl);
    b->safe[aucnt].crc = fp->crc;
    b->safe[aucnt].pl = fp->pl;
    return 1;
}

/***************************************************************************//**
 * Finds the best open slot for a new region.
 *
 * \param[in] grid a pointer to an initialized state grid structure
 *
 * \return index of slot, -1 if none available
 *
 ********************************************************************************/
int sxm_stategrid_get_slot(SXMStateGridService *grid)
{
    int ix, jx;

    // First look for unused available slots
    for  (ix = 0; ix < STATEGRID_MAX_STATE_COUNT; ix++)
        if ( grid->bptr[ix]->region == 0)
            return ix;

    // The look for cached unneeded slots
    for  (ix = 0; ix < STATEGRID_MAX_STATE_COUNT; ix++)
        if ( !BITP(grid->st_req, grid->bptr[ix]->region) )
        {
            for  (jx = 0; jx < STATEGRID_MAX_AU_PER_STATE; jx++)
                if  (grid->bptr[ix]->safe[jx].pkt)
                    sxm_cfile_map_free(grid->root, grid->heap_sec, grid->bptr[ix]->safe[jx].pktix, 1);

            if  (grid->bptr[ix]->dbentry)
                sxe_free(grid->bptr[ix]->dbentry);
            memset(grid->bptr[ix], 0, sizeof(SXMStateGridBaseLine));

            return ix;
        }

    // Nothing available
    return -1;
}

/***************************************************************************//**
 * Reloads the regions required for a given extraction.
 *
 * \param[in] grid a pointer to an initialized state grid structure
 *
 * \retval SXM_E_CORRPUT TFile corrupted or has unsupported format.
 * \retval SXM_E_NOENT Failed to open TFile.
 * \retval SXM_E_INVAL Too many slots (states) required. MBR too big.
 * \retval SXM_E_OK Regions reloaded
 *
 ********************************************************************************/
int sxm_stategrid_reload(SXMStateGridService *grid)
{
    int rc = SXM_E_OK;
    int ix;
    int cnt, slot;
    uint st_check[4];

    // Find the intersecting states
    sxm_states_lookup(&grid->ext.mbr, grid->st_req, 0);
    memcpy(st_check, grid->st_req, sizeof(st_check));

    //  if we can re-use any of the save data
    for  (ix = 0; ix < STATEGRID_MAX_STATE_COUNT; ix++)
        if (grid->bptr[ix]->region && BITP(grid->st_req, grid->bptr[ix]->region))
        {
            cnt = sxm_stategrid_count(grid, ix);
            if ( !cnt )
                BITC(grid->st_req, grid->bptr[ix]->region);

            BITC(st_check, grid->bptr[ix]->region);
        }

    // load any new regions
    for  (ix = 1; ix <= STATEGRID_MAX_STATE; ix++)
        if ( BITP(st_check, ix) )
        {
            slot = sxm_stategrid_get_slot(grid);

            if (slot != -1)
            {
                    grid->bptr[slot]->region = ix;
                    LOCK(grid->dbmutex);
                    if (grid->updated == TRUE)
                    {
                        rc = sxm_stategrid_database_reload(grid);
                        if (rc < 0)
                        {
                            rc = -rc;
                            PLOG_DBF("Failed to reload db (%s)", 
                                sxm_sdk_format_result(rc));
                        }
                        else
                        {
                            rc = SXM_E_OK;
                        }
                    }
                    if (rc == SXM_E_OK)
                    {
                        sxm_stategrid_load_region(grid->dbfile, 
                            (SXMStateGridBaseLine *)grid->bptr[slot], 
                            grid->bptr[slot]->region, FALSE);
                    }
                    UNLOCK(grid->dbmutex);

                    if (rc != SXM_E_OK)
                    {
                        break;
                    }

                    // Check if we really need it
                    if (sxm_stategrid_count(grid, slot) == 0)
                    {
                        BITC(grid->st_req, grid->bptr[slot]->region);
                        if  (grid->bptr[slot]->dbentry)
                            sxe_free(grid->bptr[slot]->dbentry);
                        memset(grid->bptr[slot], 0, sizeof(SXMStateGridBaseLine));
                    }
            }
            else
            {
                rc = SXM_E_INVAL;
                break;
            }
        }

    return rc;
}


/***************************************************************************//**
 * Checks existence of data for the specified state.
 *
 * The function simple checks existence of the state's data inside database
 * with no attempt to load it.
 *
 * \param[in] grid a pointer to an initialized stategrid structure, see \ref SXMStateGridService
 * \param[in] state the state number to be checked
 *
 * \retval 0 there is no data for the region
 * \retval !0 data available and can be loaded if needed
 *
 ********************************************************************************/
int sxm_stategrid_state_has_data(SXMStateGridService *grid, int state)
{
    ushort *dbroot = sxm_tfile_root(grid->dbfile);
    return dbroot[2 * state + 1] ? !0 : 0;
}

/***************************************************************************//**
 * Frees any cached regions that no longer need to be collected
 * when a version number change is detected.
 *
 * \param[in] grid a pointer to an initialized state grid structure
 *
 ********************************************************************************/
void sxm_stategrid_invalidate(SXMStateGridService *grid)
{
    int ix, jx;

    //  Remove unneeded cached regions
    for  (ix = 0; ix < STATEGRID_MAX_STATE_COUNT; ix++)
        if (grid->bptr[ix]->region && !BITP(grid->st_req, grid->bptr[ix]->region))
        {
            for  (jx = 0; jx < STATEGRID_MAX_AU_PER_STATE; jx++)
                if  (grid->bptr[ix]->safe[jx].pkt)
                    sxm_cfile_map_free(grid->root, grid->heap_sec, grid->bptr[ix]->safe[jx].pktix, 1);

            if  (grid->bptr[ix]->dbentry)
                sxe_free(grid->bptr[ix]->dbentry);
            memset(grid->bptr[ix], 0, sizeof(SXMStateGridBaseLine));
        }
}

/***************************************************************************//**
 * Counts the number of items that fall within the mbr for a
 * a given loaded region.
 *
 * \param[in] grid a pointer to an initialized state grid structure
 * \param[in] idx Index of existing loaded region
 *
 * \return Number of items
 *
 ********************************************************************************/
int sxm_stategrid_count(SXMStateGridService *grid, int idx)
{
    uint ix;
    int count = 0;
    SXMPoint p;
    SXMStateGridBaseLine *b = grid->bptr[idx];

    if  (b->dbentry)
        for  (ix = 1; ix <= b->dbentry[0]; ix++)
            if  (b->dbentry[ix] != SXM_DB_INVALID_ENTRY)
            {
                byte *rp = b->base + b->dbentry[ix];

#if SXM_USE_FIX
                p.lon = ((SXMPoint *)rp)->lon;
                p.lat = ((SXMPoint *)rp)->lat;
#else
				p.lon = fix2float(*(int *)(void*)rp);
				p.lat = fix2float(*(int *)(void*)(rp+4));
#endif
                if (sxm_mbr_inside(&grid->ext.mbr, &p))
                    count++;
            }

    return count;
}


/***************************************************************************//**
 * Counts the number of items that fall within the mbr for
 * all loaded regions.
 *
 * \param[in] grid a pointer to an initialized state grid structure
 *
 * \return Number of items
 *
 ********************************************************************************/
int sxm_stategrid_total_count(SXMStateGridService *grid)
{
    int ix;
    int count = 0;

    for  (ix = 0; ix < STATEGRID_MAX_STATE_COUNT; ix++)
        if ( BITP(grid->st_req, grid->bptr[ix]->region) )
            count += sxm_stategrid_count(grid, ix);

    return count;
}

/**
 * \name Database (T-File) Handling
 * @{
 */

/***************************************************************************//**
 * Loads a region (State) from the T-File which is assumed to be organized 
 * as State Grid.
 *
 * \param[in] dbfile a pointer to an initialized SXMTFile structure
 * \param[in] bl location to load data from TFile
 * \param[in] region State ID to load
 * \param[in] bChainNeeded \p TRUE if the chain handle is neede or \p FALSE - of not
 *
 ********************************************************************************/
void sxm_stategrid_load_region(SXMTFile *dbfile, SXMStateGridBaseLine *bl, 
    int region, BOOL bChainNeeded)
{
    int rc;
    uint i, c;
    byte *b;
    ushort *dbroot = sxm_tfile_root(dbfile);

    i = dbroot[2 * region];
    c = dbroot[2 * region + 1];

    // freeing previously used region memory
    if (bl->dbentry != NULL) {
        sxe_free(bl->dbentry);
        bl->dbentry = NULL;
        bl->base = NULL;
    }

    if (bl->chain != NULL) {
        sxm_tfile_chain_free(bl->chain);
        bl->chain = NULL;
    }

    //  if c == 0 this is an empty region (no blocks), so create a dummy area
    if  (c == 0)
    {
        if ((b = (byte *)sxe_calloc(1, 16)) != NULL)
        {
            bl->dbentry = (uint*)(void*)b;
            bl->base = b+4;
            bl->region = region;
            bl->chain = NULL;
        }
    }
    else
    {
        b = (byte*)sxm_tfile_alloc_and_read(dbfile, i, c, ((bChainNeeded == TRUE)? &bl->chain : NULL), &rc);
        if (b == NULL)
        {
            PLOG_DBF("Failed to load region %d (rc=%d)", region, rc);
            // trying fill it with dummy area
            b = (byte *)sxe_calloc(1, 16);
            if (b != NULL) {
                bl->dbentry = (uint*)(void*)b;
                bl->base = b + 4;
                bl->region = region;
                bl->chain = NULL;
            }
        }
        else
        {
            bl->dbentry = (uint*)(void*)b;
            bl->base = b;
            bl->region = region;
            bl->base += (bl->dbentry[0]+1)*4;
        }
    }
}

/***************************************************************************//**
 * The routine opens the associated T-File which is assumed to be organized
 * as State Grid.
 *
 * \param[out] ppTFile pointer to SXMTFile*
 * \param[in] service the module name of the service
 * \param[in] dbfile the name of the baseline (database) file
 * \param[in] mode the file open mode  ("rb" or "w+b" usually)
 * \param[in] format the internal data format unique identifier
 * \param[in] schema a pointer to an unsigned integer to hold opened T-File schema
 *
 * \retval SXM_E_OK TFile opened
 * \retval SXM_E_CORRUPT TFile corrupted or has unsupported format
 * \retval SXM_E_NOENT TFile failed to open
 *
 ********************************************************************************/
int sxm_stategrid_database_open(SXMTFile **ppTFile, const char *service,
                                const char *dbfile, const char *mode,
                                const char *format, uint *schema)
{
    int rc = SXM_E_NOENT;
    SXMTFile *pTFile;
    uint overall_schema;

    // Validate input
    if (!ppTFile || !service || !dbfile || !format) {
        return SXM_E_FAULT;
    }

    pTFile =
        sxm_tfile_open('W', service, dbfile, mode, format, &overall_schema, &rc);
    if (pTFile)
    {
        if (STATEGRID_TFILE_SCHEMA_VERSION != STATEGRID_EXTRACT_OWN_SCHEMA(overall_schema))
        {
            sxm_tfile_close(pTFile);
            pTFile = NULL;
            rc = SXM_E_BAD_DB;
        }
        else
        {
            rc = SXM_E_OK;
        }
    }

    if (schema)
    {
        *schema = (rc == SXM_E_OK) ?
            STATEGRID_EXTRACT_SERVICE_SCHEMA(overall_schema) : (uint)-1;
    }

    *ppTFile = pTFile;

    return rc;
}

/***************************************************************************//**
 * Reloads the state grid database.
 *
 * \param[in] grid a pointer to an initialized StateGridService structure
 * 
 * \retval >=0 version number of TFile for service
 * \retval Negative(SXM_E_NOENT) TFile failed to open
 * \retval Negative(SXM_E_CORRUPT) TFile corrupted or has unsupported format
 *
 ********************************************************************************/
int sxm_stategrid_database_reload(SXMStateGridService *grid)
{
    int rc;
    char format[SXM_TFILE_FORMAT_LEN];
    uint schema;

    // Keep in the temp storage current format and sver
    memcpy(format, grid->dbfile->hdr->format, sizeof(format));

    // Close active DB
    sxm_tfile_close(grid->dbfile);
    grid->dbfile = NULL;
    grid->updated = FALSE;

    rc = sxm_stategrid_database_open(&grid->dbfile, grid->service, 
        grid->dbname, "rb", grid->format, &schema);
    if ((rc == SXM_E_OK) && (schema == grid->schema))
    {
        uint *dbuser = sxm_tfile_user(grid->dbfile);
        if (dbuser != NULL)
        {
            rc = (int)dbuser[0];
        }
    }
    else if ((rc == SXM_E_OK) && (schema != grid->schema))
    {
        rc = -SXM_E_CORRUPT;
    }
    else
    {
        rc = -rc;
    }

    return rc;
}


/***************************************************************************//**
 * Starts the state grid service
 *
 * \param[in] grid a pointer to initialized StateGridService structure
 * \param[out] version a version of opened database, can be NULL
 *
 * \retval SXM_E_OK Success
 * \retval SXM_E_NO_STATES No states DB
 * \retval SXM_E_BAD_STATES The states Db file is corrupted
 * \retval SXM_E_NOENT TFile failed to open
 * \retval SXM_E_CORRUPT TFile corrupted or has unsupported format
 *
 ********************************************************************************/
int sxm_stategrid_database_start(SXMStateGridService *grid, uint *version)
{
    int rc;

    rc = sxm_states_register();
    if (rc == SXM_E_OK)
    {
        uint schema;

        rc = sxm_stategrid_database_open(&grid->dbfile, grid->service, 
            grid->dbname, "rb", grid->format, &schema);
        if ((rc == SXM_E_OK) && (schema == grid->schema))
        {
            uint *dbuser = sxm_tfile_user(grid->dbfile);

            if ((dbuser != NULL) && (version != NULL))
            {
                *version = dbuser[0];
            }
        }
        else if ((rc == SXM_E_OK) && (schema != grid->schema))
        {
            sxm_tfile_close(grid->dbfile);
            grid->dbfile = NULL;
            rc = SXM_E_CORRUPT;
        }

        if (rc != SXM_E_OK)
        {
            sxm_states_unregister();
        }
    }

    return rc;
}

/***************************************************************************//**
 * Restarts the state grid service.
 *
 * \param[in] grid a pointer to an empty StateGridService structure
 * \param[out] version a version of opened database, can be NULL
 *
 * \retval SXM_E_OK Success
 * \retval SXM_E_NO_STATES No states DB
 * \retval SXM_E_BAD_STATES The states Db file is corrupted
 * \retval SXM_E_NOENT TFile failed to open
 * \retval SXM_E_CORRUPT TFile corrupted or has unsupported format
 *
 ********************************************************************************/
int sxm_stategrid_database_restart(SXMStateGridService *grid, uint *version)
{
    int rc;
    int i;
    char format[SXM_TFILE_FORMAT_LEN];

    // Keep in the temp storage current format and sver
    memcpy(format, grid->dbfile->hdr->format, sizeof(format));

    // Close active DB
    sxm_tfile_close(grid->dbfile);
    grid->dbfile = NULL;
    grid->updated = FALSE;

    sxm_states_unregister();
    rc = sxm_stategrid_database_start(grid, version);
    if (rc == SXM_E_OK)
    {
        // Valid return (version number)
        for (i = 0; i < STATEGRID_MAX_STATE_COUNT; i++) {
            if (grid->bptr[i]) {
                sxm_stategrid_load_region(grid->dbfile, grid->bptr[i],
                    grid->bptr[i]->region, FALSE);
            }
        }
    }

    return rc;
}

/***************************************************************************//**
 * Stops the state grid service and clean up memory.
 *
 * \retval SXM_E_OK Service stopped successfully
 *
 ********************************************************************************/
int sxm_stategrid_database_stop(void)
{
    sxm_states_unregister();

    return SXM_E_OK;
}

/** @} */
