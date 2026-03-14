/******************************************************************************/
/*                Copyright (c) Sirius XM Satellite Radio, Inc.               */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Satellite Radio, Inc.      */
/******************************************************************************/
/***************************************************************************//**
 * 
 * \file sxm_wxalerts_database.c
 * \author Leslie French, Alexander Pylchagin
 * \date 8/20/2013
 *
 * The baseline (database) file for W/S Alerts
 *
 ******************************************************************************/

#define DEBUG_TAG "wxalerts"

#include "sxm_wxalerts_internal.h"

/** A pointer to the service structure for WxAlerts.
 */
static WxaService *service = NULL;

/***************************************************************************//**
 * Fetch 4 bytes value
 * \param[out] to destination address
 * \param[in] from reading source
 * \return Address inside the \p from buffer shifted by the type size
 ******************************************************************************/
static const byte* wxa_bget4(ushort *to, const void* from) {
    *to = (ushort)(*((const uint*)from));
    return (const byte*)from + sizeof(uint);
}

/***************************************************************************//**
 * Fetch 1 byte value
 * \param[out] to destination address
 * \param[in] from reading source
 * \return Address inside the \p from buffer shifted by the type size
 ******************************************************************************/
static const byte* wxa_bget1(byte *to, const void *from) {
    *to = *((const byte*)from);
    return (const byte*)from + sizeof(*to);
}

/***************************************************************************//**
 * Fetch null-terminated string
 *
 * \param[out] to destination address
 * \param[in,out] from reading source
 *
 ******************************************************************************/
static const byte* wxa_sget(const char **to, const void* from) {
    *to = (const char*)from;
    return (const byte*)from + strlen(*to) + 1;
}

/***************************************************************************//**
 * Loads the DB file into the DB session
 *
 * \param[in] db valid DB session
 * \param[in] isReadOnly DB opening mode
 *
 * \retval SXM_E_OK load is completed successfully
 * \retval SXM_E_STATE DB already loaded
 * \retval SXM_E_NO_DB there is no t-file
 * \retval SXM_E_BAD_DB there a bad(corrupted) t-file
 *
 ******************************************************************************/
static SXMResultCode wxa_db_load(WxaDBSession *db, BOOL isReadOnly)
{
    SXMResultCode rc;

    ENTER_DBF("");

    if (db->pFile)
    {
        WARN_DBF("DB already loaded");
        rc = SXM_E_STATE;
    }
    else
    {
        uint schema;
        int intRc;

        db->pFile =
            sxm_tfile_open(WXA_SERVICE_DB_FILE_TYPE, WXA_SERVICE_NAME, WXA_SERVICE_DB_NAME,
                (isReadOnly == TRUE ? "rb" : "r+b"), WXA_SERVICE_NAME, &schema, &intRc);
        rc = (SXMResultCode)intRc;
        if  (NULL == db->pFile)
        {
            ERROR_DBF("Failed to open %s file (%s)",
                WXA_SERVICE_DB_NAME, sxm_sdk_format_result(rc));
        }
        else if (WXA_TFILE_SCHEMA_VERSION != schema)
        {
            ERROR_DBF("Invalid DB schema version: %d vs %u",
                WXA_TFILE_SCHEMA_VERSION, schema);

            // Close the file
            sxm_tfile_close(db->pFile);
            db->pFile = NULL;

            rc = SXM_E_BAD_DB;
        }
        else
        {
            db->pRoot = (WxaTFileHeader *)sxm_tfile_root(db->pFile);
            db->pUser = sxm_tfile_user(db->pFile);

            DEBUG_DBF("DB version is %u and schema %u",
                sxm_wxa_db_version(db), schema);

            rc = SXM_E_OK;
        }
    }

    LEAVE_DBF("%s", sxm_sdk_format_result(rc));

    return rc;
}

/***************************************************************************//**
 * Unloads previously opened session
 *
 * \param[in] db valid DB session
 *
 ******************************************************************************/
static void wxa_db_unload(WxaDBSession *db)
{
    ENTER_DBF("");

    db->pRoot = NULL;
    db->pUser = NULL;

    // Close the DB file if it exists
    if (db->pFile)
    {
        sxm_tfile_close(db->pFile);
        db->pFile = NULL;
    }

    LEAVE_DBF("");

    return;
}

/***************************************************************************//**
 * Provides table of CLASS 0 and CLASS 2 loaded into the memory
 *
 * \param[in] db DB descriptor
 * \param[in] db DB session
 * \param[in] cls class id
 * \param[in] table table id
 * \param[in] lang language id
 * \param[out] out reference to the table in case of success
 *
 * \retval SXM_E_OK on success
 * \retval SXM_E_NOENT there is no table for the provided input data
 * \retval SXM_E_PIPE I/O operation has been failed.
 * \retval SXM_E_NOMEM cannot complete call due to the no-mem
 *
 ******************************************************************************/
SXMResultCode sxm_wxa_db_get_dict(WxaDB *db, WxaDBSession *dbS,
                                  byte cls, byte table, byte lang,
                                  const WxaDictTableDesc **out)
{
    WxaTable *table_found = NULL;
    WxaDictTableDesc *desc = NULL;
    WxaDictTableDesc **ppcache = NULL;
    ushort *pcache_count = NULL;
    const ushort slotId = (ushort)((table * WXA_TFILE_LANG_COUNT) + lang);
    SXMResultCode rc = SXM_E_OK;

    DEBUG_DBF("db: %p, cls: %d, table: %d, lang: %d",
        db, (int)cls, (int)table, (int)lang);

    /////////////////////////////////////////
    // Find proper cache and make sure it has
    // enough space to keep required table
    switch (cls) {
        case WXA_TFILE_TABLE_CLASS_ALERT_TYPE:
            ppcache = &db->cls0cache;
            pcache_count = &db->cls0cache_count;
        break;
        case WXA_TFILE_TABLE_CLASS_PHRASE:
            ppcache = &db->cls2cache;
            pcache_count = &db->cls2cache_count;
        break;
        default:
            WARN_DBF("CLS %d is unsupported", (int)cls);
            rc = SXM_E_NOENT;
        break;
    }

    if (rc == SXM_E_OK) {
        if ((*pcache_count) < (slotId + 1U)) {
            WxaDictTableDesc *tmp_cache =
                (WxaDictTableDesc *)sxe_calloc(slotId + 1U, sizeof(WxaDictTableDesc));
            DEBUG_DBF("Reallocating dictionary CLASS %d cache", cls);
            if (!tmp_cache) {
                ERROR_DBF("Cannot reallocate dictionary CLASS %d cache", cls);
                rc = SXM_E_NOMEM;
            }
            else {
                if (*pcache_count > 0) {
                    DEBUG_DBF("Moving dictionary CLASS %d cache", cls);
                    // Move data to the new cache
                    memcpy(tmp_cache, *ppcache, sizeof(WxaDictTableDesc) * (*pcache_count));
                    sxe_free(*ppcache);
                }
                *pcache_count = (ushort)(slotId + 1U);
                *ppcache = tmp_cache;
            }
        }
        if (rc == SXM_E_OK) {
            desc = &(*ppcache)[slotId];
        }
    }

    if (!desc) {
        ERROR_DBF("Cannot obtain dictionary");
    }
    /////////////////////////////////////////
    // If data already loaded we have nothing
    // to do here - return the table
    else if (desc->data ||
             (!desc->data && desc->table && !desc->table->block_count)) {
        *out = desc;
        rc = SXM_E_OK;
    }
    else {
        /////////////////////////////////////////
        // Find corresponded table within tfile
        rc = sxm_wxa_db_get_table(dbS, cls, table, lang, &table_found);
        if (rc == SXM_E_OK) {
            /////////////////////////////////////////
            // Update the desc for the table
            desc->table = table_found;

            /////////////////////////////////////////
            // Load the tfile blocks into the memory
            // If there is something to load
            if (desc->table->block_count) {
                int intRc;
                desc->data = 
                    sxm_tfile_alloc_and_read(dbS->pFile,
                        desc->table->block_1st, desc->table->block_count, &desc->chain, &intRc);
                rc = (SXMResultCode)intRc;
                if (!desc->data) {
                    ERROR_DBF("Cannot read blocks (%s)", sxm_sdk_format_result(rc));
                }
                else {
                    // Good for now. Populate
                    *out = desc;
                }
            }
            else {
                ERROR_DBF("Empty table has been requested, nothing to load");
                // Good for now. Populate
                *out = desc;
            }
        }
        else {
            DEBUG_DBF("Table is absent (%s)", sxm_sdk_format_result(rc));
        }
    }

    return rc;
}

/***************************************************************************//**
 * Releases resources allocate for dictionaries (CLASS 0 and CLASS 2)
 *
 * \param[in] dict valid DB dictionary descriptor
 * \param[in] count number of individual tables to release within the descriptor
 *
 ******************************************************************************/
static void wxa_db_release_dict(WxaDictTableDesc *dict, int count)
{
    if (dict) {
        while (count --> 0) {
            if (dict->data) {
                sxe_free((void*)dict->data);
                dict->data = NULL;
            }
            sxm_tfile_chain_free(dict->chain);
            dict->chain = NULL;
            dict->table = NULL;
            ++dict; // Move to the next
        }
    }

    return;
}

/***************************************************************************//**
 * Provides table descriptor of CLASS 1
 *
 * \param[in] db DB descriptor
 * \param[in] dbS DB session for the query
 * \param[in] table table id
 * \param[in] lang language id
 * \param[out] out reference to the table in case of success
 *
 * \retval SXM_E_OK on success
 * \retval SXM_E_NOENT there is no table for the provided input data
 * \retval SXM_E_PIPE I/O operation has been failed.
 * \retval SXM_E_NOMEM cannot complete call due to the no-mem
 *
 ******************************************************************************/
SXMResultCode sxm_wxa_db_get_loc(WxaDB *db, WxaDBSession *dbS, byte table, byte lang,
                                 WxaLocationTableDesc **out)
{
    SXMResultCode rc = SXM_E_OK;
    WxaLocationTableDesc *desc = NULL;
    const ushort slotId = (ushort)((table * WXA_TFILE_LANG_COUNT) + lang);

    DEBUG_DBF("db: %p, table: %d, lang: %d", db, (int)table, (int)lang);

    /////////////////////////////////////////
    // Find proper cache and make sure it has
    // enough space to keep required table
    if (db->cls1cache_count < (slotId + 1)) {
        WxaLocationTableDescPtr *tmp_cache =
            (WxaLocationTableDescPtr *)sxe_calloc(slotId + 1U, sizeof(WxaLocationTableDescPtr));
        if (!tmp_cache) {
            ERROR_DBF("WxaLocationTableDescPtr allocation failed");
            rc = SXM_E_NOMEM;
        }
        else {
            if (db->cls1cache_count > 0) {
                // Move data to the new cache
                memcpy(tmp_cache, db->cls1cache, sizeof(WxaLocationTableDescPtr) * db->cls1cache_count);
                sxe_free(db->cls1cache);
            }
            db->cls1cache_count = (ushort)(slotId + 1);
            db->cls1cache = tmp_cache;
        }
    }
    if (rc == SXM_E_OK) {
        // Do we have dedicated descriptor?
        if (!db->cls1cache[slotId]) {
            // If not - allocate it
            WxaLocationTableDesc *tmp_desc =
                (WxaLocationTableDesc*)sxe_calloc(1U, sizeof(WxaLocationTableDesc));
            if (!tmp_desc) {
                ERROR_DBF("WxaLocationTableDesc allocation failed");
                rc = SXM_E_NOMEM;
            }
            else {
                db->cls1cache[slotId] = tmp_desc;
            }
        }
        // Still ok? Use descriptor
        if (rc == SXM_E_OK) {
            desc = db->cls1cache[slotId];
        }
    }

    if (desc) {
        /////////////////////////////////////////
        // If data already loaded we have nothing
        // to do here - return the table
        if (!desc->hdr && !desc->table) {
            WxaTable *table_found;

            /////////////////////////////////////////
            // Find corresponded table within tfile
            rc = sxm_wxa_db_get_table(dbS, WXA_TFILE_TABLE_CLASS_ALERT_LOCATION,
                                      table, lang, &table_found);
            if (rc != SXM_E_OK) {
                DEBUG_DBF("Table is absent in tfile");
            }
            else {
                /////////////////////////////////////////
                // Update the desc for the table
                desc->table = table_found;

                /////////////////////////////////////////
                // Load the tfile blocks into the memory
                // where the header exists
                if (desc->table->block_count) {
                    int intRc;
                    desc->hdr =
                        (WxaLocationTableHeader*)
                            sxm_tfile_alloc_and_read(dbS->pFile,
                                desc->table->block_1st,
                                desc->table->block_count, &desc->hdrChain, &intRc);
                    rc = (SXMResultCode)intRc;
                    if (!desc->hdr) {
                        ERROR_DBF("Cannot load %d block(s) from #%d (%s)",
                            desc->table->block_count, desc->table->block_1st,
                            sxm_sdk_format_result(rc));
                        rc = SXM_E_NOMEM;
                    }
                }
                else {
                    const uint bsize = sxm_tfile_bsize(dbS->pFile);
                    DEBUG_DBF("Empty table has been requested, creatin fake index section");
                    desc->hdr = (WxaLocationTableHeader *)
                        sxe_calloc(WXA_ALIGNED_BLOCKS(sizeof(WxaLocationTableHeader), bsize), bsize);
                    if (!desc->hdr) {
                        ERROR_DBF("Failed to allocate fake index section");
                        rc = SXM_E_NOMEM;
                    }
                }
            }
        }

        if (rc == SXM_E_OK) {
            *out = desc;
        }
        else {
            if (desc->hdr) {
                sxe_free(desc->hdr);
            }
            sxm_tfile_chain_free(desc->hdrChain);
            // Clean up the descriptor
            memset(desc, 0, sizeof(*desc));
        }
    }
    return rc;
}

/***************************************************************************//**
 * Provides region's table descriptor within CLASS 1
 *
 * \param[in] db DB descriptor
 * \param[in] dbS  DB session to do the query
 * \param[in] desc location table desc
 * \param[in] tabindex region index within the table
 * \param[out] out reference to the region desc in case of success
 *
 * \retval SXM_E_OK on success
 * \retval SXM_E_NOENT there is no table for the provided input data
 * \retval SXM_E_PIPE I/O operation has been failed.
 * \retval SXM_E_NOMEM cannot complete call due to the no-mem
 *
 ******************************************************************************/
SXMResultCode sxm_wxa_db_get_loc_reg(WxaDB *db, WxaDBSession *dbS,
                                     WxaLocationTableDesc *desc,
                                     ushort tabindex, WxaLocationRegDesc **out)
{
    SXMResultCode rc = SXM_E_NOENT;
    WxaLocationRegDesc *reg_desc = NULL;

    DEBUG_DBF("db: %p, desc: %p, tabindex: %d, out: %d)",
              db, desc, (int)tabindex, out);

    if (tabindex < WXA_TFILE_LOCATION_REGIONS_MAX)
    {
        WxaLocationTableIdx *idx = &desc->hdr->idx[tabindex];

        reg_desc = &desc->regions[tabindex];
        // The TABINDEX is valid so far
        if(reg_desc->data)
        {
            // Data already loaded. Return it to the caller then
            rc = SXM_E_OK;
        }
        else if (idx->idx_rec_count)
        {
            int intRc;
            // This region has some records. Lets load it
            reg_desc->data =
                    sxm_tfile_alloc_and_read(dbS->pFile,
                        idx->block1st, idx->blockCount, &reg_desc->chain, &intRc);
            rc = (SXMResultCode)intRc;
            if (reg_desc->data)
            {
                DEBUG_DBF("Loaded region #%d", (int)tabindex);
            }
            else
            {
                ERROR_DBF("Failed to load region #%d", (int)tabindex);
            }
        }
    }

    // Populate to the caller
    *out = (rc == SXM_E_OK) ? reg_desc : NULL;

    return rc;
}

/***************************************************************************//**
 * Releases resources allocate for location tables (CLASS 1)
 *
 * \param[in] loc location table desc
 * \param[in] count number of individual region descriptors to release
 *
 ******************************************************************************/
static void wxa_db_release_loc(WxaLocationTableDescPtr *loc, int count)
{
    while (count --> 0) {
        if (*loc) {
            WxaLocationTableDesc *desc = *loc;
            WxaLocationRegDesc *reg = &desc->regions[0],
                               *reg_end = &desc->regions[ARRAY_SIZE(desc->regions)];
            // Remove the header blocks
            if (desc->hdr) {
                sxe_free(desc->hdr);
            }
            sxm_tfile_chain_free(desc->hdrChain);

            // Remove all region blocks if any
            for (; reg < reg_end; ++reg) {
                if (reg->data) {
                    sxe_free((void*)reg->data);
                    reg->data = NULL;
                }
                sxm_tfile_chain_free(reg->chain);
                reg->chain = NULL;
            }

            // Clean up
            *loc = NULL;
            sxe_free(desc);
        }
        // Move to the next
        ++loc;
    }

    return;
}

/***************************************************************************//**
 * Converts FIX point into SXMPoint
 *
 * \param[in] wxapoint fix-representation of the geo-point
 * \param[in] sxmpoint SXe configurable geo-point representation
 *
 ******************************************************************************/
static void wxa_db_sxmpoint(const SXMFixPoint *wxapoint, SXMPoint *sxmpoint)
{
    sxmpoint->lat = WXA_DB_TO_FLOAT(wxapoint->lat);
    sxmpoint->lon = WXA_DB_TO_FLOAT(wxapoint->lon);

    return;
}

/***************************************************************************//**
 * Converts FIX MBR into SXMMB
 *
 * \param[in] wxambr fix-representation of the geo-region
 * \param[in] sxmmbr SXe configurable geo-region representation
 *
 ******************************************************************************/
static void wxa_db_sxmmbr(const SXMFixMBR *wxambr, SXMMBR *sxmmbr)
{
    wxa_db_sxmpoint(&wxambr->ll, &sxmmbr->ll);
    wxa_db_sxmpoint(&wxambr->ur, &sxmmbr->ur);

    return;
}

/***************************************************************************//**
 * Converts array of SXMFixPoint into SXMPoint
 *
 * \param[in] db DB descriptor
 * \param[in] points fix-representation of the geo-region
 * \param[in] count number of points represented by \a points
 * \return Address of the array with converted point and size equal to \a count
 *
 ******************************************************************************/
static SXMPoint *wxa_db_sxmpoints(WxaDB *db, const SXMFixPoint *points, uint count)
{
    if ((db->fix_polygon.count < count) && db->fix_polygon.items)
    {
        sxe_free(db->fix_polygon.items);
        db->fix_polygon.items = NULL;
    }

    // Allocate new memory for more point than used to be
    if (!db->fix_polygon.items)
    {
        db->fix_polygon.items =
            (SXMPoint*)sxe_malloc(count * sizeof(SXMPoint));
    }

    if (!db->fix_polygon.items)
    {
        ERROR_DBF("Failed to allocate memory for intermediate polygon keeper");
    }
    else
    {
        const SXMFixPoint *pnt, *pnt_end;
        SXMPoint *dst_pnt;
        for (pnt = &points[0], pnt_end = &points[count],
                dst_pnt = db->fix_polygon.items;
             pnt < pnt_end;
             ++pnt, ++dst_pnt)
        {
            wxa_db_sxmpoint(pnt, dst_pnt);
        }
    }

    return db->fix_polygon.items;
}

/***************************************************************************//**
 * Start the DB processing
 *
 * \param[in] s reference to the service which start the BD
 * 
 * \retval SXM_E_OK DB opened w/o error
 * \retval SXM_E_NO_DB there is no W/S Alerts DB
 * \retval SXM_E_BAD_DB there is a bad (corrupted) W/S Alerts DB
 *
 ******************************************************************************/
SXMResultCode sxm_wxa_db_start(WxaService *s)
{
    SXMResultCode rc;

    service = s;

    ENTER_DBF("s: %p", s);

    sxm_mutex_init(&s->db.db_mutex, SXM_MUTEX_TYPE_REGULAR);

    rc = wxa_db_load(&s->db.stable, TRUE);

    LEAVE_DBF("%s", sxm_sdk_format_result(rc));

    if (rc != SXM_E_OK)
    {
        (void) sxm_wxa_db_stop(s);
    }

    return rc;
}

/***************************************************************************//**
 * Restarts the DB
 *
 * \param[in] s reference to the service which start the BD
 * 
 * \retval SXM_E_OK DB opened w/o error
 * \retval SXM_E_NO_DB there is no W/S Alerts DB
 * \retval SXM_E_BAD_DB there is a bad (corrupted) W/S Alerts DB
 *
 ******************************************************************************/
SXMResultCode sxm_wxa_db_restart(WxaService *s)
{
    SXMResultCode rc;

    ENTER_DBF("s: %p", s);

    wxa_db_unload(&s->db.stable);

    // Release all resources used by the DB
    sxm_wxa_db_unload(&s->db);

    rc = wxa_db_load(&s->db.stable, TRUE);

    LEAVE_DBF("%s", sxm_sdk_format_result(rc));

    return rc;
}

/***************************************************************************//**
 * Unloads resources allocated by the DB service
 *
 * \param[in] db valid DB descriptor
 *
 ******************************************************************************/
void sxm_wxa_db_unload(WxaDB *db)
{
    ENTER_DBF("db: %p", db);

    // FIXME: This shall be optimized
    if (db->fix_polygon.items) {
        sxe_free(db->fix_polygon.items);
        db->fix_polygon.items = NULL;
    }

    // Clean up resources (dictionaries)
    wxa_db_release_dict(db->cls0cache, db->cls0cache_count);
    if (db->cls0cache) {
        sxe_free(db->cls0cache);
        db->cls0cache = NULL;
        db->cls0cache_count = 0;
    }
    wxa_db_release_dict(db->cls2cache, db->cls2cache_count);
    if (db->cls2cache) {
        sxe_free(db->cls2cache);
        db->cls2cache = NULL;
        db->cls2cache_count = 0;
    }

    // Clean up resources (locations)
    wxa_db_release_loc(db->cls1cache, db->cls1cache_count);
    if (db->cls1cache) {
        sxe_free(db->cls1cache);
        db->cls1cache = NULL;
        db->cls1cache_count = 0;
    }

    LEAVE_DBF("");

    return;
}

/***************************************************************************//**
 * Stops the DB processing
 *
 * \param[in] s service instance
 * \retval SXM_E_OK DB successfully closed
 * \retval SXM_E_STATE invalid state of the DB
 *
 ******************************************************************************/
SXMResultCode sxm_wxa_db_stop(WxaService *s)
{
    SXMResultCode rc;

    if ((NULL != s) && (NULL != service))
    {
        ENTER_DBF("s: %p", s);

        wxa_db_unload(&s->db.stable);

        // Release all resources used by the DB
        sxm_wxa_db_unload(&s->db);

        sxm_mutex_destroy(&s->db.db_mutex);

        // Wipe out whole DB data
        memset(&s->db, 0, sizeof(s->db));

        rc = SXM_E_OK;

        LEAVE_DBF("%s", sxm_sdk_format_result(rc));

        service = NULL;
    }
    else
    {
        rc = SXM_E_STATE;
    }

    return rc;
}

/***************************************************************************//**
 * Starts DB update processes
 *
 * \param[in] db valid DB descriptor
 *
 * \retval SXM_E_OK load is completed successfully
 * \retval SXM_E_STATE DB already loaded
 * \retval SXM_E_NO_DB there is no t-file
 * \retval SXM_E_BAD_DB there a bad(corrupted) t-file
 *
 ******************************************************************************/
SXMResultCode sxm_wxa_db_start_update(WxaDB *db)
{
    DEBUG_DBF("");

    return wxa_db_load(&db->upd, FALSE);
}

/***************************************************************************//**
 * Stops DB update processes and release all allocated resources
 *
 * \param[in] db valid DB descriptor
 *
 ******************************************************************************/
void sxm_wxa_db_stop_update(WxaDB *db)
{
    DEBUG_DBF("");
    if (db->upd.pFile)
    {
        wxa_db_unload(&db->upd);
    }

    return;
}

/***************************************************************************//**
 * Provides DB version for the passed session
 *
 * \param[in] db valid DB session
 *
 ******************************************************************************/
uint sxm_wxa_db_get_version(const WxaDBSession *db)
{
    return sxm_wxa_db_version(db);
}

/***************************************************************************//**
 * Searches and returns tables for the CLASS, TABLEID and LANG
 *
 * \param[in] db active DB session
 * \param[in] cls LUT class ID
 * \param[in] table LUT table ID
 * \param[in] lang LUT language ID
 * \param[out] out returns address of the corresponded table in case of success
 *
 * \retval SXM_E_OK table is found
 * \retval SXM_E_NOENT there is no such table in LUT known by the service
 *
 ******************************************************************************/
SXMResultCode sxm_wxa_db_get_table(const WxaDBSession *db,
                                   byte cls, byte table, byte lang,
                                   WxaTable **out)
{
    WxaTable *ptable_iter = &db->pRoot->tables[0],
             *ptable_end = &db->pRoot->tables[db->pRoot->tables_count];
    *out = NULL;
    for (; (ptable_iter < ptable_end) && !(*out); ++ptable_iter)
    {
        if ((ptable_iter->cls == cls) &&
            (ptable_iter->table == table) &&
            (ptable_iter->lang == lang))
        {
            *out = ptable_iter;
        }
    }

    return (*out) ? SXM_E_OK : SXM_E_NOENT;
}

/***************************************************************************//**
 * This function adds new table to the DB in case if by some reason it's required.
 * \note The function doesn't do check that the table already exists assuming
 *       that caller already knows that somehow and decided to add new table
 *       by some reason.
 *
 * \param[in] db active DB session
 * \param[in] cls LUT class ID
 * \param[in] table LUT table ID
 * \param[in] lang LUT language ID
 * \param[out] out returns address of the corresponded table in case of success
 *
 * \retval SXM_E_OK table is found
 * \retval SXM_E_NOMEM there is no slots for new table
 *
 ******************************************************************************/
SXMResultCode sxm_wxa_db_add_table(WxaDBSession *db,
                                   byte cls, byte table, byte lang,
                                   WxaTable **out)
{
    if (db->pRoot->tables_count < ARRAY_SIZE(db->pRoot->tables)) {
        WxaTable *emptySlot = &db->pRoot->tables[db->pRoot->tables_count++];
        memset(emptySlot, 0, sizeof(*emptySlot));
        emptySlot->cls = cls;
        emptySlot->table = table;
        emptySlot->lang = lang;
        *out = emptySlot;

        return SXM_E_OK;
    }
    return SXM_E_NOMEM;
}

/***************************************************************************//**
 * Searches and returns table's field for the table
 *
 * \param[in] db active DB session
 * \param[in] table reference to the table where caller expects to find the field
 * \param[in] field_id field ID
 * \param[out] out returns address of the corresponded table's field in
 *                 case of success
 *
 * \retval SXM_E_OK field is found
 * \retval SXM_E_NOENT there is no such table's field in LUT known by the service
 *
 ******************************************************************************/
SXMResultCode sxm_wxa_db_get_table_field(const WxaDBSession *db, const WxaTable *table,
                                         byte field_id, WxaTableField **out)
{
    WxaTableField *pfield_iter = &db->pRoot->fields[0],
                  *pfield_end = &db->pRoot->fields[db->pRoot->fields_count];
    *out = NULL;
    for (; (pfield_iter < pfield_end) && !*out; ++pfield_iter) {
        if ((pfield_iter->cls == table->cls) && (pfield_iter->id == field_id)) {
            *out = pfield_iter;
        }
    }

    return (*out) ? SXM_E_OK : SXM_E_NOENT;
}

/***************************************************************************//**
 * Loads single record for CLASS 0
 *
 * \param[in] data address where the data for CLASS 0 row lay
 * \param[out] out object to be filled by the data from the \c data
 *
 ******************************************************************************/
static void sxm_wxa_db_load_rec_cls0(const void *data, WxaDBRowClass0 *out)
{
    data = wxa_bget1(&out->apriority, data);
    data = wxa_sget(&out->atext, data);
    wxa_sget(&out->extref, data);

    return;
}

/***************************************************************************//**
 * Loads single record for CLASS 1
 *
 * \param[in] table table id from the CLASS 1 collection
 * \param[in] data address where the data for CLASS 0 row lay
 * \param[in] load_full if TRUE - whole row data will be loaded,
 *                         FALSE - only the geo location data will be loaded
 * \param[out] out object to be filled by the data from the \c data
 *
 ******************************************************************************/
static void sxm_wxa_db_load_rec_cls1(ushort table, const void *data,
                                     BOOL load_full,
                                     WxaDBRowClass1 *out)
{
    if (table == WXA_TFILE_LOCATION_TID_RIVER_GAGE)
    {
        out->bb = NULL; // There is no need in bounding box
        out->points_count = 1;
        out->points = (SXMFixPoint *)data;
        data = (const byte*)data + sizeof(SXMFixPoint);

        if (TRUE == load_full)
        {
            data = wxa_sget(&out->ltext, data);
            data = wxa_sget(&out->extref, data);
            wxa_sget(&out->exttype, data);
        }
    }
    else
    {
        out->bb = (SXMFixMBR *)data;
        data = (const byte *)data + sizeof(SXMFixMBR);

        data = wxa_bget4(&out->points_count, data);
        out->points = (SXMFixPoint*)data;
        data = (const byte *)data + out->points_count * sizeof(SXMFixPoint);

        if (TRUE == load_full)
        {
            data = wxa_sget(&out->ltext, data);
            data = wxa_sget(&out->extref, data);
            wxa_sget(&out->exttype, data);
        }
    }

    return;
}

/***************************************************************************//**
 * Performs query from table CLASS 0
 *
 * \param[in] db valid DB instance
 * \param[in] dbS valid DB Session
 * \param[in] table table id from the CLASS 0 collection
 * \param[in] lang desired language
 * \param[in] acode identifier to query
 * \param[out] out object to be filled by the data from the table
 * \param[out] pDictDesc optional argument to keep table descriptor
 *                       in case of success and only if the caller
 *                       needs it.
 *
 * \retval SXM_E_OK data as found and provide
 * \retval SXM_E_NOENT there is no data based on query input
 * \retval SXM_E_STATE invalid service / DB state
 *
 ******************************************************************************/
SXMResultCode sxm_wxa_db_query_cls0(WxaDB *db, WxaDBSession *dbS,
                                    byte table, byte lang,
                                    uint acode, WxaDBRowClass0 *out,
                                    const WxaDictTableDesc **pDictDesc)
{
    SXMResultCode rc;
    const WxaDictTableDesc *desc = NULL;

    ENTER_DBF("db: %p, dbS: %p, table: %u, lang: %u, acode: %u, out: %p, pDictDesc: %p",
              db, dbS, table, lang, acode, out, pDictDesc);

    if (pDictDesc && *pDictDesc) {
        desc = *pDictDesc;
        rc = SXM_E_OK;
    }
    else {
        rc = sxm_wxa_db_get_dict(db, dbS, WXA_TFILE_TABLE_CLASS_ALERT_TYPE,
                             table, lang, &desc);
        if ((rc == SXM_E_OK) && pDictDesc) {
            *pDictDesc = desc;
        }
    }

    if (rc == SXM_E_OK)
    {
        rc = SXM_E_NOENT;
        if ((acode < desc->table->idx_rec_count) && desc->data)
        {
            const ushort offset = ((ushort*)desc->data)[acode];
            if (offset != WXA_TFILE_INDEX_INVALID_2B)
            {
                uint real_offset =
                    WXA_TFILE_OFFSET_UNPACK(offset) + desc->table->content_offset;
                out->acode = (ushort)acode;
                sxm_wxa_db_load_rec_cls0((const byte*)desc->data + real_offset, out);
                rc = SXM_E_OK;
            }
        }
    }

    LEAVE_DBF("%s", sxm_sdk_format_result(rc));

    return rc;
}

/***************************************************************************//**
 * Detect intersection between MBR and the location area
 *
 * \param[in] db valid DB instance
 * \param[in] dbS valid DB session
 * \param[in] table table id from the CLASS 1 collection
 * \param[in] lang desired language
 * \param[in] tabindex TABINDEX
 * \param[in] lcode identifier to query
 * \param[in] mbr represents the MBR to do the location match.
 *
 * \retval SXM_E_OK row matches the MBR
 * \retval SXM_E_NOENT there is no intersection
 *
 ******************************************************************************/
SXMResultCode sxm_wxa_db_match_cls1(WxaDB *db, WxaDBSession *dbS, byte table, byte lang,
                                    ushort tabindex, uint lcode,
                                    const SXMMBR *mbr)
{
    SXMResultCode rc = SXM_E_NOENT;

    DEBUG_DBF("db: %p, dbS: %p, table %d, lang: %d, tabindex: %d, lcode: %d)\n"
              "\tmbr[ll(%f, %f), ur(%f, %f)]",
        db, dbS, (int)table, (int)lang, (int)tabindex, (int)lcode,
        WXA_POLY_TO_FLOAT(mbr->ll.lat), WXA_POLY_TO_FLOAT(mbr->ll.lon),
        WXA_POLY_TO_FLOAT(mbr->ur.lat), WXA_POLY_TO_FLOAT(mbr->ur.lon));

    do
    {
        WxaLocationTableDesc *desc;
        WxaLocationTableIdx *idx;
        WxaLocationRegDesc *reg;
        ushort offset;
        SXMMBR sxmmbr;
        const void *row_data;

        if (tabindex >= WXA_TFILE_LOCATION_REGIONS_MAX)
        {
            ERROR_DBF("TABINDEX out of range: %u", tabindex);
            rc = SXM_E_ERROR;
            break;
        }

        // Load up the table
        rc = sxm_wxa_db_get_loc(db, dbS, table, lang, &desc);
        if (rc != SXM_E_OK)
        {
            ERROR_DBF("Couldn't fetch table (%s)", sxm_sdk_format_result(rc));
            break;
        }

        // Check the LCODE within TABINDEX
        idx = &desc->hdr->idx[tabindex];
        if (lcode >= idx->idx_rec_count)
        {
            ERROR_DBF("LCODE %u out of range for the TABINDEX %u",
                      lcode, tabindex);
            rc = SXM_E_ERROR;
            break;
        }
        rc = SXM_E_NOENT; // Restore the code

        // To reject the whole region w/o checking each particular
        // LCODE this code check the region's bounding box area
        // to save time on loading TFile blocks which belong to the
        // region's LCODEs
        wxa_db_sxmmbr(&idx->bounding_box, &sxmmbr);
        if (!sxm_mbr_intersects(&sxmmbr, (SXMMBR*)mbr))
        {
            DEBUG_DBF("Region bounding box is out of MBR");
            break;
        }
        DEBUG_DBF("Region bounding box overlaps MBR");

        // Fetch up region's data
        rc = sxm_wxa_db_get_loc_reg(db, dbS, desc, tabindex, &reg);
        if (rc != SXM_E_OK)
        {
            ERROR_DBF("Failed to fetch region data for TABINDEX %u (%s)",
                      tabindex, sxm_sdk_format_result(rc));
            break;
        }
        rc = SXM_E_NOENT; // Restore the code

        // Reach the real data within the TFile blocks
        offset = ((ushort*)reg->data)[lcode];
        if (offset == WXA_TFILE_INDEX_INVALID_2B)
        {
            break;
        }

        // Calculate offset to row's data for LCODE
        row_data =
            (const byte*)reg->data + desc->hdr->idx[tabindex].content_offset +
                        WXA_TFILE_OFFSET_UNPACK(offset);

        // Go deeper and check the LCODE location secondly.
        if (table == WXA_TFILE_LOCATION_TID_RIVER_GAGE)
        {
            SXMPoint sxmpoint;
            wxa_db_sxmpoint((SXMFixPoint*)row_data, &sxmpoint);

            // This particular type has only one point
            // location thus we simply need to check one point
            if (!sxm_mbr_inside((SXMMBR*)mbr, &sxmpoint))
            {
                DEBUG_DBF("LCODE's point is out of MBR");
            }
            else
            {
                DEBUG_DBF("LCODE's point is in MBR");
                rc = SXM_E_OK;
            }
        }
        else
        {
            WxaDBRowClass1 cls1out;

            // Load the row from the DB to access location polygon
            sxm_wxa_db_load_rec_cls1(table, row_data, FALSE, &cls1out);
            DEBUG_DBF("Row loaded");

            // For other location types do additional bounding box
            // comparison first
            wxa_db_sxmmbr(cls1out.bb, &sxmmbr);
            if (!sxm_mbr_intersects((SXMMBR*)mbr, (SXMMBR*)&sxmmbr))
            {
                DEBUG_DBF("LCODE's bounding box is out of MBR");
                break;
            }
            DEBUG_DBF("LCODE's bounding box overlaps MBR");

            // There is a fact that BB and MBR intersected, thus, if
            // BB lays fully inside the MBR the polygon belongs to the MBR
            if (!sxm_mbr_inside_mbr(mbr, &sxmmbr))
            {
                const SXMPoint *points;

                DEBUG_DBF("LCODE's not fully inside the MBR");

                // Do the accurate calculation for polygon and MBR intersection
                // check
                points = wxa_db_sxmpoints(db, cls1out.points,
                                              cls1out.points_count);
                if (!points)
                {
                    ERROR_DBF("Failed to convert fix-based into FLOAT-based");
                    rc = SXM_E_NOMEM;
                    break;
                }
                if (!sxm_mbr_intersects_polygon(mbr, points, cls1out.points_count,!0))
                {
                    DEBUG_DBF("LCODE's polygon is out of MBR");
                }
                else
                {
                    DEBUG_DBF("LCODE's polygon overlaps MBR");
                    rc = SXM_E_OK;
                }
            }
            else
            {
                DEBUG_DBF("LCODE's fully inside the MBR");
                rc = SXM_E_OK;
            }
        }
    } while (FALSE);

    return rc;
}

/***************************************************************************//**
 * Performs request from table CLASS 1
 *
 * \param[in] db valid DB instance
 * \param[in] dbS DB session to do the query
 * \param[in] table table id from the CLASS 1 collection
 * \param[in] lang desired language
 * \param[in] tabindex TABINDEX
 * \param[in] lcode identifier to query (LCODE for CLASS 1)
 * \param[out] out object to be filled by the data from the table
 * \param[out] ppDesc optional argument to get the location descriptor
 * \param[out] ppRegDesc optional argument to get the region location descriptor
 *
 * \retval SXM_E_OK data as found and provide
 * \retval SXM_E_NOENT there is no data based on query input
 * \retval SXM_E_STATE invalid service / DB state
 *
 ******************************************************************************/
SXMResultCode sxm_wxa_db_query_cls1(WxaDB *db, WxaDBSession *dbS,
                                    byte table, byte lang,
                                    ushort tabindex, uint lcode,
                                    WxaDBRowClass1 *out,
                                    WxaLocationTableDesc **ppDesc,
                                    WxaLocationRegDesc **ppRegDesc)
{
    SXMResultCode rc;
    WxaLocationTableDesc *desc;

    DEBUG_DBF("db: %p, table: %d, lang: %d,tabindex: %d,lcode: %d",
        db, (int)table, (int)lang, (int)tabindex, (int)lcode);

    if (ppDesc && *ppDesc) {
        desc = *ppDesc;
        rc = SXM_E_OK;
    }
    else {
        // Get the ZONE or STATE descriptor first
        rc = sxm_wxa_db_get_loc(db, dbS, table, lang, &desc);
        if ((rc == SXM_E_OK) && ppDesc) {
            *ppDesc = desc;
        }
    }

    if (rc == SXM_E_OK) {
        WxaLocationRegDesc *region_desc;
        if (ppRegDesc && *ppRegDesc) {
            region_desc = *ppRegDesc;
        }
        else {
            // Get the region based on TABINDEX
            rc = sxm_wxa_db_get_loc_reg(db, dbS, desc, tabindex, &region_desc);
            if ((rc == SXM_E_OK) && ppRegDesc) {
                *ppRegDesc = region_desc;
            }
        }

        if (rc == SXM_E_OK) {
            if (lcode < desc->hdr->idx[tabindex].idx_rec_count) {
                ushort offset = ((ushort*)region_desc->data)[lcode];
                if (offset != WXA_TFILE_INDEX_INVALID_2B) {
                    uint real_offset =
                        WXA_TFILE_OFFSET_UNPACK(offset) +
                        desc->hdr->idx[tabindex].content_offset;
                    out->tabindex = tabindex;
                    out->lcode = lcode;
                    sxm_wxa_db_load_rec_cls1(table,
                            (const byte*)region_desc->data + real_offset, TRUE, out);
                }
                else {
                    rc = SXM_E_NOENT;
                }
            }
            else {
                DEBUG_DBF("lcode #%d is absent in region #%d",
                    lcode, tabindex);
                rc = SXM_E_NOENT;
            }
        }
    }

    LEAVE_DBF("%s", sxm_sdk_format_result(rc));
    return rc;
}

/***************************************************************************//**
 * Performs request from table CLASS 2
 *
 * \param[in] db valid DB instance
 * \param[in] dbS DB session
 * \param[in] table table id from the CLASS @ collection
 * \param[in] lang desired language
 * \param[in] cpcode identifier to query (CPCODE for CLASS 2)
 * \param[out] out object to be filled by the data from the table
 * \param[out] pDictDesc optional argument to keep table descriptor
 *                       in case of success and only if the caller
 *                       needs it.
 *
 * \retval SXM_E_OK data as found and provide
 * \retval SXM_E_NOENT there is no data based on query input
 * \retval SXM_E_STATE invalid service / DB state
 *
 ******************************************************************************/
SXMResultCode sxm_wxa_db_query_cls2(WxaDB *db, WxaDBSession *dbS,
                                    byte table, byte lang,
                                    uint cpcode, WxaDBRowClass2 *out,
                                    const WxaDictTableDesc **pDictDesc)
{
    SXMResultCode rc;
    const WxaDictTableDesc *desc = NULL;
    ENTER_DBF("");

    if (pDictDesc && *pDictDesc) {
        desc = *pDictDesc;
        rc = SXM_E_OK;
    }
    else {
        rc = sxm_wxa_db_get_dict(db, dbS, WXA_TFILE_TABLE_CLASS_PHRASE,
            table, lang, &desc);
        if ((rc == SXM_E_OK) && pDictDesc) {
            *pDictDesc = desc;
        }
    }

    if (rc == SXM_E_OK)
    {
        rc = SXM_E_NOENT;
        if ((cpcode < desc->table->idx_rec_count) && desc->data)
        {
            const ushort offset = ((const ushort*)desc->data)[cpcode];
            if (offset != WXA_TFILE_INDEX_INVALID_2B)
            {
                const uint real_offset =
                    WXA_TFILE_OFFSET_UNPACK(offset) +
                    desc->table->content_offset;
                out->cpcode = (ushort)cpcode;
                out->cptext = (const char*)desc->data + real_offset;
                rc = SXM_E_OK;
            }
        }
    }

    LEAVE_DBF("%s", sxm_sdk_format_result(rc));

    return rc;
}
