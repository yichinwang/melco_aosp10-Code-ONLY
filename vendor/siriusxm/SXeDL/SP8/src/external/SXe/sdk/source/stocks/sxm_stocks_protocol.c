/******************************************************************************/
/*                Copyright (c) Sirius XM Satellite Radio, Inc.               */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Satellite Radio, Inc.      */
/******************************************************************************/
/***************************************************************************//**
 * 
 * \file sxm_stocks_protocol.c
 * \author Leslie French, Alexander Pylchagin
 * \date 8/20/2013
 *
 * Implementation of low-level stream processing for the
 * SXM SDK Stocks Service (XMAppID)
 *
 ******************************************************************************/

#define DEBUG_TAG "stocks"

#include "sxm_sdk.h"
#include "sxm_stocks_internal.h"

/* Special debug macros */
#define SXM_STOCKS_LOG_AU_PACKET(_size) DEBUG_PKT("Incoming AU (Size: %u)", (_size))

#define SXM_STOCKS_LOG_AU(_type, _seq) \
    DEBUG_PKT("Message AU (TYPE: %u, SEQ: %u)", (_type), (_seq))

#define SXM_STOCKS_LOG_DATA_COMPLETE(_type, _seq, _len) \
    EVENT_PKT("PROCESSED (TYPE: %u, SEQ: %u, Len: %u)", (_type), (_seq), (_len))

/** A pointer to the service structure for Stocks.
 */
static StocksService *service = NULL;

#ifdef SXM_DEBUG_PKT_METRICS
/**
 * \name Protocol statistics
 * The following two items HAVE to be here in the global namespace
 * (and not in the service struct) as they're referenced by a stats
 * macro over in CLIList.c
 * @{
 */
/** Number of processed access units */
SXESDK_API uint stocks_packets = 0;
/** Number of processed  bytes within processed access units */
SXESDK_API uint stocks_bytes = 0;
/** @} */
#endif //#ifdef SXM_DEBUG_PKT_METRICS

/************************************************************************
 *                                                                      *
 *            Private Predefinitions                                    *
 *            ======================                                    *
 *                                                                      *
 ************************************************************************/
static SXMResultCode stocks_symbols_mill_header(StocksService *s, SXMByteBuff *buffer,
                                      void *millData, ushort *expected_size);
static SXMResultCode stocks_symbols_mill_content(StocksService *s, SXMByteBuff *buffer,
                                       void *millData);

static SXMResultCode stocks_values_mill_header(StocksService *s, SXMByteBuff *buffer,
                                     void *millData, ushort *expected_size);
static SXMResultCode stocks_values_mill_content(StocksService *s, SXMByteBuff *buffer,
                                      void *millData);

static SXMResultCode stocks_values_ex_mill_header(StocksService *s, SXMByteBuff *buffer,
                                        void *millData, ushort *expected_size);
static SXMResultCode stocks_values_ex_mill_content(StocksService *s, SXMByteBuff *buffer,
                                         void *millData);

static SXMResultCode stocks_provider_mill_header(StocksService *s, SXMByteBuff *buffer,
                                       void *millData, ushort *expected_size);
static SXMResultCode stocks_provider_mill_content(StocksService *s, SXMByteBuff *buffer,
                                        void *millData);

/***************************************************************************//**
 * Helper function to make sure that the group with certain id is loaded and
 * available to be used.
 *
 * \param[in] s service instance
 * \param[in] group group index
 * \return reference to the cache if it could be loaded from the t-file or
 *         \p NULL in case if the id is unsupported
 *
 ******************************************************************************/
static StocksDBGroupCache *stocks_db_cache_get(StocksDB *db, ushort group) {
    StocksDBGroupCache *ret = NULL;

    if ((group < ARRAY_SIZE(db->dbroot->groups)) && db->dbroot->groups[group].blockId) {
        StocksDBGroupCache *empty = NULL,
                           *oldest = NULL;
        ushort idx;
        // Look through all cache items to see that the group already loaded.
        // If not - add it either into the empty spot or oldest spot 
        // pruning it.
        for (idx = 0; idx < ARRAY_SIZE(db->cache); ++idx) {
            if (db->cache[idx].group) {
                // In this spot group exists
                if (db->cache[idx].groupId == group) {
                    // Found
                    ret = &db->cache[idx];
                    break;
                }

                // Update oldest keeper just in case
                if (!oldest) {
                    oldest = &db->cache[idx];
                }
                else if (oldest->seq > db->cache[idx].seq) {
                    oldest = &db->cache[idx];
                }
            }
            else if (!empty) {
                empty = &db->cache[idx];
            }
        }

        if (!ret && (empty || oldest)) {
            StocksDBGroupCache cache;
            memset(&cache, 0, sizeof(cache));
            cache.groupId = group;
            cache.group = &db->dbroot->groups[group];
            cache.data =
                empty ? (char *)sxe_malloc(sxm_tfile_bsize(db->dbfile)) : oldest->data;
            
            if (cache.data) {
                if (sxm_tfile_read(db->dbfile, cache.group->blockId, 1, NULL, cache.data) == 1) {
                    cache.seq = db->seq++;
                    if (empty) {
                        ret = empty;
                        DEBUG_DBF("Making a new cache for group #%d", (int)group);
                    }
                    else {
                        ret = oldest;
                        DEBUG_DBF("Re-use cache for group #%d from #%d",
                            (int)group, (int)oldest->groupId);
                    }
                    *ret = cache;
                }
                else {
                    ERROR_DBF("Failed to read block %u", cache.group->blockId);
                    sxe_free(cache.data);
                }
            }
            else {
                ERROR_DBF("Failed to allocate memory for the cache");
            }
        }
    }
    return ret;
}

/***************************************************************************//**
 * Helper function to find stock index among tables
 *
 * \param[in] cache the group's cache to do the search
 * \param[in] name symbol name the caller is interested in
 * \param[in] nameLen \a name length
 * \param[out] index index of corresponded symbol if found
 *
 * \retval SXM_E_OK symbol index found
 * \retval SXM_E_NOENT there is no such symbol
 *
 ******************************************************************************/
static SXMResultCode stocks_db_cache_find_index(const StocksDBGroupCache *cache,
                                                const char *name, const size_t nameLen,
                                                ushort *index) 
{
    SXMResultCode rc = SXM_E_NOENT;
    const StocksDBGroup *group = cache->group;

    DEBUG_DBF("cache: %p, name: %s, len: %u, index: %p", cache, name, nameLen, index);

    if (group && group->blockId && IS_IN_RANGE(nameLen, group->minLen, group->maxLen) &&
        STOCKS_TFILE_ISVALID(*name) && STOCKS_TFILE_GROUP_GET(group, *name))
    {
        const char *content = cache->data;
        ushort symidx;
        for (symidx = 0; symidx < STOCKS_TFILE_SYMBOLS_PER_BLOCK;
            ++symidx, content += STOCKS_TFILE_SYMBOL_SPACE_LEN)
        {
            if (((size_t)(*content) == nameLen) && !memcmp(name, content + 1, nameLen)) {
                *index = (ushort)(cache->groupId * STOCKS_TFILE_SYMBOLS_PER_BLOCK + symidx);
                rc = SXM_E_OK;
                DEBUG_DBF("found!!!");
                break;
            }
        }
    }
    return rc;
}

/***************************************************************************//**
 * Opens the T-File performing regular checks.
 *
 * \param[in] db service's DB valid instance
 * \param[in] readOnly TRUE if the file should be opened in READ-ONLY mode,
 *                     FALSE - can be modified
 *
 * \retval SXM_E_OK t-file has been loaded
 * \retval SXM_E_BAD_DB bad t-file detected
 * \retval SXM_E_NO_DB no t-file found
 *
 ******************************************************************************/
static SXMResultCode stocks_db_open(StocksDB *db, BOOL readOnly)
{
    SXMResultCode rc;
    uint schema;
    int intRc;

    ENTER_DBF("db: %p, readOnly: %d", db, (int)readOnly);

    // Make sure the input data is cleaned up
    memset(db, 0, sizeof(*db));

    db->dbfile = sxm_tfile_open(STOCKS_DB_FILE_TYPE,
                                STOCKS_SERVICE_NAME,
                                STOCKS_DB_NAME,
                                ((readOnly == TRUE) ? "rb" : "r+b"),
                                STOCKS_SERVICE_NAME, &schema, &intRc);
    if (db->dbfile) {
        // Assuming the BAD DB since here
        rc = SXM_E_BAD_DB;

        if (STOCKS_TFILE_SCHEMA_VERSION != schema) {
            ERROR_DBF("Invalid TFile schema version: %u vs expected %u",
                      schema, STOCKS_TFILE_SCHEMA_VERSION);
        }
        else {
            // Read the data
            db->dbroot = (StocksDBRoot*)sxm_tfile_root(db->dbfile);
            if (db->dbroot) {
                rc = SXM_E_OK;
            }
        }
    }
    else {
        rc = (SXMResultCode)intRc;
    }

    if (rc != SXM_E_OK) {
        if (rc == SXM_E_BAD_DB) {
            ERROR_DBF("Failed to read corrupted TFile");
        }
        else {
            ERROR_DBF("Failed to open TFile (%s)", sxm_sdk_format_result(rc));
        }
        if (db->dbfile) {
            sxm_tfile_close(db->dbfile);
        }
        memset(db, 0, sizeof(*db));
    }

    LEAVE_DBF("%s", sxm_sdk_format_result(rc));
    return rc;
}

/***************************************************************************//**
 * Helper function to find stock index among groups
 *
 * \param[in] db service's DB instance
 * \param[in] name symbol name the caller is interested in
 * \param[in] nameLen \a name length
 * \param[out] index index of corresponded symbol if found
 *
 * \retval SXM_E_OK symbol index found
 * \retval SXM_E_NOENT there is no such symbol
 *
 ******************************************************************************/
static SXMResultCode stocks_db_find_index(StocksDB *db,
                                          const char *name, const size_t nameLen,
                                          ushort *index)
{
    SXMResultCode rc = SXM_E_NOENT;
    ushort idx;
    const StocksDBGroupCache *cache;

    DEBUG_DBF("db: %p, name: %s, len: %u, index: %p", db, name, nameLen, index);
    *index = 0;

    // Look through all cached groups first to make sure the symbol is not
    // where to avoid useless I/Os
    for (idx = 0, cache = &db->cache[0]; idx < sizeof(db->cache); ++idx) {
        rc = stocks_db_cache_find_index(cache, name, nameLen, index);
        if (rc == SXM_E_OK) {
            // Found already. Leave the loop
            DEBUG_DBF("Name %s found in cache as #&d", name, (int)*index);
            break;
        }
    }

    if (rc != SXM_E_OK) {
        const StocksDBGroup *group;
        // Look through all groups ignoring those from the cache just 
        // looked. \TODO!
        for (idx = 0, group = db->dbroot->groups;
             (idx < ARRAY_SIZE(db->dbroot->groups)) && (rc != SXM_E_OK);
             ++idx, ++group) {
            // Can the group have required symbol:
            // - the group exists (based on block-id which must not be 0;
            // - the name based on it's length ca appear inside the group;
            // - the name's first symbol is on of the group symbols' prefixes;
            if (group->blockId && IS_IN_RANGE(nameLen, group->minLen, group->maxLen) &&
                STOCKS_TFILE_ISVALID(*name) && STOCKS_TFILE_GROUP_GET(group, *name)) {
                // Look through the block to see if it has that name.
                const StocksDBGroupCache *local_cache = stocks_db_cache_get(db, idx);
                if (local_cache) {
                    rc = stocks_db_cache_find_index(local_cache, name, nameLen, index);
                    if (rc == SXM_E_OK) {
                        // Found already. Leave the loop
                        DEBUG_DBF("name %s found as #%d", name, (int)*index);
                        break;
                    }
                }
                else {
                    ERROR_DBF("Failed to get cache for #%d", (int)*index);
                }
            }
        }
    }

    return rc;
}

/***************************************************************************//**
 * Helper function to find stock name
 *
 * \param[in] db service DB valid instance
 * \param[in] index symbol index the caller is interested in
 * \param[out] out holder for symbol name in case of success
 * \param[in] outSize size of the \a out buffer in bytes
 * \param[out] size real symbol len excluding trailing nil
 *
 * \retval SXM_E_OK symbol index found
 * \retval SXM_E_NOENT there is no such symbol
 *
 ******************************************************************************/
static SXMResultCode stocks_db_find_name(StocksDB *db, ushort index,
                                         char *out, size_t outSize, byte *size)
{
    SXMResultCode rc = SXM_E_NOENT;

    DEBUG_DBF("db: %p, index: %d, out: %p, outSize: %d", db, index, out, outSize);

    if (STOCKS_TFILE_BIT_GET(db->dbroot->mask, index)) {
        const ushort group = STOCKS_TFILE_SYMBOL_GROUP_BY_ID(index);
        const StocksDBGroupCache * const cache = stocks_db_cache_get(db, group);
        if (cache) {
            const char *content = cache->data + STOCKS_TFILE_SYMBOL_OFFSET_BY_ID(index);
            *size = (const byte)*content;
            outSize = MIN((size_t)(*size), (size_t)(outSize - 1));
            memcpy(out, content + 1, outSize);
            out[outSize] = '\0';
            rc = SXM_E_OK;
        }
    }
    return rc;
}

/***************************************************************************//**
 * Helper function which does the loop through all symbols in t-file.
 *
 * \param[in] db valid reference to Stocks DB
 * \param[in] prefix the prefix the caller would like to use as filter or NULL if
 *                   no filtration is needed.
 * \param[in] prefixLen length of the \a prefix
 * \param[in] callback the function which is called for each symbol inside the tables
 *                     filtered via \a prefix criteria. Refer to \ref StockSymbolsCallback
 *                     for usage details.
 * \param[in] ctx caller data which will be passed during \a callback function call.
 *
 ******************************************************************************/
static void stocks_db_loop(StocksDB *db, const char *prefix, size_t prefixLen,
                           StockSymbolsCallback callback, ptr ctx)
{
    BOOL cont = TRUE;
    ushort idx;
    StocksDBGroup *group;

    DEBUG_DBF("db: %p, prefix: %s, prefixLen: %d, callback: %p, ctx: %p",
        db, (prefix ? prefix : "(null)"), (int)prefixLen, callback, ctx);

    // Look through all groups
    for (idx = 0, group = &db->dbroot->groups[0];
        (idx < ARRAY_SIZE(db->dbroot->groups)) && (cont == TRUE);
        ++idx, ++group) {

        // Can the group have required symbols?
        // - group should exist, i.e., block id is valid
        // - if prefix provided it's length should be not bigger than max group symbols' length
        // - if prefix provided it's first symbols shall be one of group symbols' start with
        if (group->blockId &&
            (!prefixLen || (prefixLen <= group->maxLen)) &&
            (!prefix || (STOCKS_TFILE_ISVALID(*prefix) && STOCKS_TFILE_GROUP_GET(group, *prefix)))) {
            // Look through the block to see if it has that name.
            const StocksDBGroupCache *cache = stocks_db_cache_get(db, idx);
            if (cache) {
                const char *content = cache->data;
                ushort symidx;
                for (symidx = 0; (symidx < STOCKS_TFILE_SYMBOLS_PER_BLOCK) && (cont == TRUE);
                    ++symidx, content += STOCKS_TFILE_SYMBOL_SPACE_LEN) {
                    // 1) The symbol has to have len thus if exists.
                    // 2) The request should be either for all symbols or by prefix
                    //    a) if no prefix - do the callback
                    //    b) if prefix requested compare it to the T-file's symbol
                    if (*content && (!prefixLen ||
                        (((size_t)*content >= prefixLen) && prefix && !memcmp(content + 1, prefix, prefixLen)))) {
                        cont = callback((ushort)(idx * STOCKS_TFILE_SYMBOLS_PER_BLOCK + symidx),
                                        content + 1, (byte)*content, ctx);
                    }
                }
            }
        }
    }

    return;
}

/***************************************************************************//**
 * Applies new CRC into the guardian structure.
 * The function  looks foe the CRC passed as argument inside the set of known ones
 * and if the CRC already exists moved it on the top of the set, if not - removes
 * the oldest one (which lays at the beginning the guardian's set) and as a new one
 * on the top.
 *
 * \param[in] g the valid guardian reference
 * \param[in] crc value calculated based on stocks' message content
 *
 ******************************************************************************/
static void stocks_db_apply_crc(StocksDBDataGuardian *g, uint crc) {
    byte idx = 0;
    BOOL bFound = FALSE;

    // Try to find the CRC inside the array
    for (idx = 0; idx < g->count; ++idx) {
        if (g->crcs[idx] == crc) {
            bFound = TRUE;
            break;
        }
    }

    // Make a new allocation if there is 
    if ((bFound == FALSE) && (g->count < STOCKS_TFILE_GUARDIAN_COUNT)) {
        ++g->count; // Allocate one more slot
        idx = g->count; // Prevent shifting
    }

    // Shift remaining items if needed
    for (; idx < g->count - 1; ++idx) {
        g->crcs[idx] = g->crcs[idx + 1];
    }

    // Substitute the latest item
    // after the shift
    g->crcs[g->count - 1] = crc;

    return;
}

/** Tries to find the CRC among already applied to the t-file
 * \param[in] g the valid guardian reference
 * \param[in] crc value calculated based on stocks' message content
 * \retval TRUE the value already inside the guardian
 * \retval FALSE the value is absent
 */
static BOOL stocks_db_find_crc(const StocksDBDataGuardian *g, uint crc) {
    byte idx = 0;
    BOOL bFound = FALSE; 
    DEBUG_DBF("g: %p, crc: 0x%08X", g, crc);

    // Try to find the CRC inside the array
    for (idx = 0; idx < g->count; ++idx) {
        if (g->crcs[idx] == crc) {
            bFound = TRUE;
            break;
        }
    }

    return bFound;
}

/***************************************************************************//**
 * Closes active DB
 *
 * \param[in] db valid reference to Stocks DB
 *
 ******************************************************************************/
static void stocks_db_close(StocksDB *db) {
    ENTER_DBF("db: %p", db);
    if (db) {
        size_t idx;

        // Release all cached items
        for (idx = 0; idx < ARRAY_SIZE(db->cache); ++idx) {
            StocksDBGroupCache * const cache = &db->cache[idx];
            if (cache->data) {
                sxe_free(cache->data);
            }
        }
        // Close the file
        if (db->dbfile) {
            sxm_tfile_close(db->dbfile);
        }
        // Make sure all is clean since here
        memset(db, 0, sizeof(*db));
    }
    LEAVE_DBF("");

    return;
}

/***************************************************************************//**
 * Restarts the DB
 *
 * \param[in] db valid reference to Stocks DB
 * \param[in] readOnly read only mode if TRUE, writable if FALSE
 *
 ******************************************************************************/
static SXMResultCode stocks_db_restart(StocksDB *db, BOOL readOnly) {
    SXMResultCode rc;
    ENTER_DBF("db: %p, readOnly: %d", db, readOnly);
    stocks_db_close(db);
    rc = stocks_db_open(db, readOnly);
    LEAVE_DBF("%s", sxm_sdk_format_result(rc));
    return rc;
}

/***************************************************************************//**
 * Initializes XMApp stream parsing structures
 *
 * \param[in] collection the collection description which is being initialized
 *
 ******************************************************************************/
static void stocks_parser_init(StocksCollection *collection)
{
    // Initialize all state machines
    STOCKS_MSG_DESC_INIT(
        collection->descs[STOCKS_APPID_TO_MSG_TYPE(STOCKS_APPID_SYMBOLS)],
        STOCKS_SYMBOLS_MSG_HEADER_BYTELEN,
        collection->symbols,
        stocks_symbols_mill_header,
        stocks_symbols_mill_content);

    STOCKS_MSG_DESC_INIT(
        collection->descs[STOCKS_APPID_TO_MSG_TYPE(STOCKS_APPID_VALUES)],
        STOCKS_VALUES_MSG_HEADER_BYTELEN,
        collection->values,
        stocks_values_mill_header,
        stocks_values_mill_content);

    STOCKS_MSG_DESC_INIT(
        collection->descs[STOCKS_APPID_TO_MSG_TYPE(STOCKS_APPID_VALUES_EX)],
        STOCKS_VALUES_EX_MSG_HEADER_BYTELEN,
        collection->valuesEx,
        stocks_values_ex_mill_header,
        stocks_values_ex_mill_content);

    STOCKS_MSG_DESC_INIT(
        collection->descs[STOCKS_APPID_TO_MSG_TYPE(STOCKS_APPID_PROVIDER)],
        STOCKS_PROVIDER_MSG_HEADER_BYTELEN,
        collection->provider,
        stocks_provider_mill_header,
        stocks_provider_mill_content);

    return;
}

/***************************************************************************//**
 * Process current state of the XMApp parser and add additional
 * input data.
 *
 * This routine keep processing data and transfer state machines through
 * different states until the data provides is enough to do that.
 *
 * \param[in] s Service information structure
 * \param[in] buff new data to be process
 * \param[in] pl data size in bytes
 * \param[in] type data type (symbols, values, valuesex, data provider)
 * \param[in] seq sequence number of the piece of data
 *
 ******************************************************************************/
static void stocks_parser_process(StocksService *s,
                                  byte *buff, ushort pl, byte type, byte seq)
{
    StocksCollection *collection = &s->collection;
    StocksMsgCollectionDesc *desc = &collection->descs[type];
    StocksCollectionStateMachine *sm = &desc->sm;
    BOOL bCont = TRUE;

    ENTER_PKT("buff: %p, pl: %d, type: %d, seq: %d", buff, pl, type, seq);

    SXM_STOCKS_LOG_AU(type, seq);

    if (sm->state != STOCKS_PARSER_STATE_EMPTY) {
        if ((((sm->lastSeqId + 1) % 255) != seq) || ((sm->capacity - sm->write) < pl)) {
            DEBUG_PKT("Reject seq(%d ? %d), size(%d ? %d)"
                " (appId: %2d, seqId: %3d, len: %3d)",
                sm->lastSeqId, seq, sm->capacity - sm->write, pl,
                type, seq, pl);

            // Unexpected seq-id or new packet will lay out
            // of the buffer, thus, start from scratch
            sm->state = STOCKS_PARSER_STATE_EMPTY;
        }
        else {
            /* Adjust the data to make sure it fits into the protocol defined size buffer */
            pl = MIN(pl, (ushort)(sm->capacity - sm->write));
            DEBUG_PKT("Copy data to the sm buffer sized %u", (uint)pl);

            memcpy(&sm->buf[sm->write], buff, pl);
            sm->size += pl;
            sm->write += pl;
            sm->lastSeqId = seq;
        }
    }

    while (bCont == TRUE) {
        DEBUG_PKT("(loop) state %d", sm->state);

        switch (sm->state) {
            /*****************************
             * EMPTY STATE
             */
            case STOCKS_PARSER_STATE_EMPTY: {
                // Check the sync sequence over here since this is all
                // we need to process message for now
                if (pl < XMAPP_MSG_SYNC_SEQ_LEN) {
                    // Skip since there is not enough data to find the
                    // sync

                    bCont = FALSE;
                    break;
                }

                if (memcmp(buff, XMAPP_MSG_SYNC_SEQ, XMAPP_MSG_SYNC_SEQ_LEN) != 0) {
                    // Skip this packet since it doesn't start with sync
                    bCont = FALSE;
                    break;
                }

                // Move to SEEK_HEADER state to mill header first
                sm->state = STOCKS_PARSER_STATE_SEEK_HEADER;
                sm->size = sm->write = pl - XMAPP_MSG_SYNC_SEQ_LEN;
                sm->read = FALSE;
                sm->lastSeqId = seq;

                // All buffer's data except the sync to the
                // builder's buffer
                if (pl <= XMAPP_MSG_SYNC_SEQ_LEN) {
                    // Nothing after the sync - wait for the next
                    // packet
                    bCont = FALSE;
                    break;
                }

                // Copy data after sync to the parser's buffer
                memcpy(sm->buf,
                    buff + XMAPP_MSG_SYNC_SEQ_LEN,
                    MIN(sm->capacity, pl - XMAPP_MSG_SYNC_SEQ_LEN));
            }
            break;

            /*****************************
             * SEEKING HEADER STATE
             */
            case STOCKS_PARSER_STATE_SEEK_HEADER: {
                SXMResultCode rc;

                // Is there enough data to parse header?
                if (desc->hdrSize > sm->size) {
                    // Not enough data to read out message's header.
                    // Wait for the next one.
                    bCont = FALSE;
                    break;
                }

                DEBUG_PKT("Processing header");

                if (sxm_bytebuff_init(&collection->byteBuffer,
                                  &sm->buf[sm->read], (int)sm->size, 0) == NULL)
                {
                    rc = SXM_E_NOENT;
                }
                else
                {
                    rc = desc->millHeader(s, &collection->byteBuffer,
                                          desc->millData, &desc->contentSize);
                }

                if (rc != SXM_E_OK) {
                    DEBUG_PKT("The message rejected by header mill");

                    // The header shows that data which is coming with this
                    // message is unneeded for the service at least for now.
                    // Thus, the state machine shall start seeking for the
                    // next message
                    sm->state = STOCKS_PARSER_STATE_EMPTY;

                    bCont = FALSE;
                }
                else {
                    DEBUG_PKT("Header mill requested %d byte(s)",
                        desc->contentSize);

                    // Start seeking for the message content to fulfill
                    // header mill's request
                    sm->state = STOCKS_PARSER_STATE_SEEK_CONTENT;
                    sm->read += desc->hdrSize;
                    sm->size -= desc->hdrSize;
                }
            }
            break;

            /*****************************
             * SEEKING MESSAGE CONTENT STATE
             */
            case STOCKS_PARSER_STATE_SEEK_CONTENT: {
                if (desc->contentSize <= sm->size) {
                    DEBUG_PKT("Enough data for content processing");

                    // Do the CRC check over here since we've got the
                    // full message, but in order to decide how to
                    // process it we need to make sure that the t-file
                    // has no information that such message has been
                    // applied to the t-file, at least, during recent
                    // X messages.
                    sm->state = STOCKS_PARSER_STATE_READY;
                }
                else {
                    // Not enough data for the message's content.

                    DEBUG_PKT("Wait for next packet [%d of %d byte(s)]",
                        sm->size, desc->contentSize);

                    bCont = FALSE;
                }
            }
            break;

            /*****************************
             * READY STATE
             */
            case STOCKS_PARSER_STATE_READY: {
                SXMResultCode rc;
                SXMByteBuff *buffer;

                DEBUG_PKT("Content processing");

                buffer = sxm_bytebuff_init(&collection->byteBuffer, &sm->buf[sm->read], (int)sm->size, 0);
                if (((buffer == NULL) && (sm->size == 0U)) || (buffer != NULL))
                {
                    rc = desc->millContent(s, buffer, desc->millData);
                }
                else
                {
                    ERROR_PKT("Failed to init buffer");
                    rc = SXM_E_NOENT;
                }

                sm->state = STOCKS_PARSER_STATE_EMPTY;

                if (SXM_E_OK == rc)
                {
                    SXM_STOCKS_LOG_DATA_COMPLETE(type, seq, pl);
                }
                else
                {
                    ERROR_PKT("Processing failed: appId: %2d, seqId: %3d, len: %3d",
                              type, seq, pl);
                }

                // Start new message collection thus stop here
                bCont = FALSE;
            }
            break;
        }
    }

    LEAVE_PKT("");

    return;
}

/***************************************************************************//**
 * Helper function to do stock index comparison via stocks quotes.
 *
 * \param[in] o1 the first object to compare
 * \param[in] o2 the second object to compare
 * \return comparison result.
 *
 ******************************************************************************/
static int stocks_request_compare_callback(const RequestStockQuote *o1,
                                           const RequestStockQuote *o2)
{
    return o1->obj.index - o2->obj.index;
}

/***************************************************************************//**
 * Helper function to do a check that application asked to monitor this index
 * and if such index exists return corresponded placeholder.
 * 
 * \param[in] request request object with indexes set
 * \param[in] index the stock index the caller wishes to find
 * \return request keeper for the certain index or
 *         NULL if request doesn't know about it.
 *
 ******************************************************************************/
static RequestStockQuote* stocks_request_find_by_index(StocksRequest *request,
                                                       ushort index)
{
    RequestStockQuote criteria;
    criteria.obj.index = index;

    return (RequestStockQuote*)
                bsearch(&criteria, request->quotes, request->size,
                   sizeof(*request->quotes),
                   (int (*)(const void*, const void*))
                       stocks_request_compare_callback);
}

/***************************************************************************//**
 *  Helper function to check if the quote price has changed and if it did call
 *  application callback.
 *
 * \param[in] request request object to be updated
 * \param[in] quote the reference to the quote which need to be updated
 * \param[in] price new price for the quote
 * \param[in] change new price's change for the quote
 * \param[in] valid TRUE the data is valid and FALSE is invalid
 * \param[in] invalidate triggers symbol invalidation
 *
 ******************************************************************************/
static void stocks_request_notify(StocksRequest *request,
                                  RequestStockQuote *quote,
                                  uint price, int change,
                                  BOOL valid,
                                  BOOL invalidate)
{
    if (quote->obj.valid & SXM_STOCK_SYMBOL_VALID_MASK) {
        // Update timestamp
        quote->timestamp = sxm_sxe_time_now();

        // Do the notification only if something really changed.
        if ((quote->obj.price != price) ||
            (quote->obj.change != change) ||
            (!(quote->obj.valid & SXM_STOCK_PRICE_VALID_MASK) && (valid == TRUE)) ||
            ((quote->obj.valid & SXM_STOCK_PRICE_VALID_MASK) && (valid == FALSE)) ||
            (invalidate == TRUE))
        {
            quote->obj.price = price;
            quote->obj.change = change;
            if (valid) {
                quote->obj.valid |= SXM_STOCK_PRICE_VALID_MASK;
            }
            else {
                quote->obj.valid &= (uint)~SXM_STOCK_PRICE_VALID_MASK;
            }

            request->notifyCallback((ptr)request, quote->obj.index,
                request->notifyCtx);
        }
    }
    else {
        WARN_PKT("Ignore notification for invalid symbol");
    }

    return;
}

/***************************************************************************//**
 * Update current request by new set of symbols. If some
 * of indexes already in the request the function will keep
 * all it's corresponded data, for instance, symbol and prices.
 *
 * \param[in] db Service's DB instance
 * \param[in] request request object to be updated
 * \param[in] ids array of stocks indexes which caller wishes set as
 *                new request's set.
 * \param[in] count number of indexes addressed by *ids*
 *
 * \retval SXM_E_OK request has been updated
 * \retval SXM_E_NOMEM in case if there are memory issues to complete the update
 * \retval SXM_E_INVAL the passes array has unknown indexes
 *
 ******************************************************************************/
static SXMResultCode stocks_request_update(StocksDB *db, StocksRequest *request, ushort *ids, ushort count)
{
    SXMResultCode rc;

    RequestStockQuote *newQuotes;

    // Allocate memory for the quotes
    newQuotes = (RequestStockQuote*)sxe_calloc(count, sizeof(RequestStockQuote));
    if (!newQuotes) {
        ERROR_REQ("RequestStockQuote allocation failed");
        rc = SXM_E_NOMEM;
    }
    else {
        RequestStockQuote *quote, *quoteExists = NULL;
        ushort *id;
        ushort newQuotesSize = 0;

        // Check all symbols and make sure the service knows all of them
        rc = SXM_E_OK;
        for (newQuotesSize = 0, id = ids, quote = newQuotes;
                (newQuotesSize < count) && (rc == SXM_E_OK);
                ++newQuotesSize, ++id, ++quote)
        {
            if (request->quotes) {
                // Try to find the index within old set
                quoteExists = stocks_request_find_by_index(request, *id);
                if (quoteExists &&
                    !(quoteExists->obj.valid & SXM_STOCK_SYMBOL_VALID_MASK)) {
                    // pretend there is no such symbol
                    quoteExists = NULL;
                }
            }

            if (quoteExists) {
                // Copy data from the current set
                *quote = *quoteExists;
            }
            else {
                quote->obj.index = *id;
                quote->obj.valid = SXM_STOCK_SYMBOL_VALID_MASK;
                quote->timestamp = STOCKS_REQUEST_PRICES_INVALID_TIME;
                
                if (!STOCKS_TFILE_BIT_GET(service->db.dbroot->mask, *id)) {
                    // Unknown index
                    DEBUG_DBF("There is no stocks symbol #%d", (int)*id);
                    rc = SXM_E_INVAL;
                }
                else {
                    // Read the name right here since later we need to track
                    // possible OTA updates
                    rc = stocks_db_find_name(db, *id, &quote->obj.symbol[0],
                                             sizeof(quote->obj.symbol), &quote->size);
                    if (rc != SXM_E_OK) {
                        ERROR_DBF("Failed to fetch up symbol name for #%d", (int)*id);
                    }
                }
            }
        }

        if (rc != SXM_E_OK) {
            sxe_free(newQuotes);
        }
        else {
            if (request->quotes) {
                sxe_free(request->quotes);
            }

            // Update current set
            request->quotes = newQuotes;
            request->size = newQuotesSize;

            // Sort the sequence to speed up following processing
            qsort(request->quotes, request->size,
                sizeof(*request->quotes),
                (int (*)(const void*, const void*))
                stocks_request_compare_callback);
        }
    }

    return rc;
}

/***************************************************************************//**
 * Releases resources used by request.
 *
 * \param[in] request active request descriptor
 *
 ******************************************************************************/
static void stocks_request_delete(StocksRequest *request)
{
    if (request->quotes) {
        sxe_free(request->quotes);
        request->quotes = NULL;
    }
    request->state = STOCKS_REQ_STATE_IDLE;

    return;
}

/***************************************************************************//**
 * Callback function called by the framework for each stock
 * ticker data packed received over the SXi.
 *
 * \param[in] buff address to the memory where the complete AU lays
 * \param[in] pl size of the AU addressed by \c buff
 * \param[in] dsuser Optional, not used here
 *
 ******************************************************************************/
void sxm_stocks_complete_au(byte *buff, int pl, ptr dsuser)
{
    StocksRequest *r = &service->request;
    SXMBitBuff *pkt = &service->collection.bitBuffer;
    byte syncByte;

    UNUSED_VAR(dsuser);

    ENTER_PKT("buff: %p, pl: %d, dsuser: %p", buff, pl, dsuser);

#ifdef SXM_DEBUG_PKT_METRICS
    // Update statistics
    ++stocks_packets;
    stocks_bytes += pl;
#endif //#ifdef SXM_DEBUG_PKT_METRICS

    DEBUG_PKT("======================"
              " STOCKS AU PROCESSING "
              "======================");

    sxm_bitbuff_setup(pkt, buff, (uint)pl);

    // read out the header
    NEXT_TO(byte, syncByte, XMAPP_PACKET_SYNC_SEQ_BITLEN); /* Sync Byte */
    if (syncByte != XMAPP_PACKET_SYNC_SEQ) {
        ERROR_PKT("Bad sync byte: 0x%x", syncByte);
    }
    else {
        byte appId;

        NEXT_TO(byte, appId, XMAPP_APPID_BITLEN); /* Application ID */

        // Filter out messages which are not going to be persistently stored
        // or if request has not been set
        if  ((r->state == STOCKS_REQ_STATE_IDLE) &&
                (appId != STOCKS_APPID_SYMBOLS) &&
                (appId != STOCKS_APPID_PROVIDER)) {
            DEBUG_PKT("Reject (appId: %d)", (int)appId);
        }
        else {
            byte seqId;
            ushort len;
            byte crc;
            ushort crc_calc;

            NEXT_TO(ushort, len, XMAPP_PAYLOAD_LEN_BITLEN); /* Payload length */
            NEXT_TO(byte, seqId, XMAPP_MSG_SEQ_ID_BITLEN); /* XM Application Packet
                                                        Sequence Number for this
                                                        Application ID */
            NEXT_TO(byte, crc, XMAPP_HDR_CRC_BITLEN); /* Header CRC */
            crc_calc = sxm_crc16_part(XMAPP_HDR_CRC16_INIT, buff,
                            XMAPP_HDR_DATA_LEN_FOR_CRC) ^ XMAPP_HDR_CRC16_XOR;

            DEBUG_PKT("appId: %2d, seqId: %3d, len: %3d, crc: 0x%02x",
                appId, seqId, len, crc, (int)(crc_calc & XMAPP_HDR_CRC8_MASK));

            if ((crc_calc & XMAPP_HDR_CRC8_MASK) != crc) {
                ERROR_PKT("Invalid CRC detected "
                            "(appId: %2d, seqId: %3d, len: %3d, crc: 0x%02x),"
                            " skip the packet", appId, seqId, len, crc);
            }
            else if ((len + XMAPP_HDR_BYTELEN + XMAPP_CRC_BYTELEN) != pl) {
                ERROR_PKT("Bad size %d in hdr and %d in callback"
                    "(appId: %2d, seqId: %3d, len: %3d, crc: 0x%02x),",
                    len, pl - (XMAPP_HDR_BYTELEN + XMAPP_CRC_BYTELEN),
                    appId, seqId, len, crc);
            }
            else {
                stocks_parser_process(service, buff + XMAPP_HDR_BYTELEN,
                    len, STOCKS_APPID_TO_MSG_TYPE(appId), seqId);
            }
        }
    }

    SXM_STOCKS_LOG_AU_PACKET(pl);

    LEAVE_PKT("");

    return;
}

/***************************************************************************//**
 * Starts extraction
 *
 * \param[in] handle valid request's handle
 *
 * \retval SXM_E_OK      Extraction has been started
 * \retval SXM_E_BUSY    Request currently extracting.
 * \retval SXM_E_INVAL   Invalid request handle provided
 *
 ******************************************************************************/
SXMResultCode sxm_stocks_protocol_begin(ptr handle)
{
    StocksRequest *request = &service->request;
    SXMResultCode rc;

    ENTER_EXT("handle: %p", handle);

    if ((handle != request) || (request->state == STOCKS_REQ_STATE_IDLE)) {
        // Since the request is part of the service the handle
        // address can be valid, but if the service has info
        // that the request is not active it is the same
        // as the caller provides invalid handle.
        rc = SXM_E_INVAL;
    }
    else if (request->state == STOCKS_REQ_STATE_EXTRACTING) {
        rc = SXM_E_BUSY;
    }
    else {
        request->state = STOCKS_REQ_STATE_EXTRACTING;
        rc = SXM_E_OK;
    }

    LEAVE_EXT("%s", sxm_sdk_format_result(rc));
    return rc;
}

/***************************************************************************//**
 * Extracts price for the certain index
 *
 * \param[in] handle request handle
 * \param[in] index index of the stocks symbol to fetch the price data for.
 * \param[out] out a pointer to the SXMStockObject which is filled in
 *                 by the service.
 *
 * \retval SXM_E_OK The price has been extracted
 * \retval SMX_E_NOENT There is no price for the index due to absence of the index
 *                     within the collection OR price doesn't exists for the
 *                     index which belongs to the collection.
 * \retval SXM_E_STATE There is no active extraction.
 * \retval SXM_E_INVAL Invalid request handle
 *
 ******************************************************************************/
SXMResultCode sxm_stocks_protocol_extract(ptr handle, ushort index, SXMStockObject *out)
{
    StocksRequest *request = &service->request;
    RequestStockQuote *quote;
    SXMResultCode rc;

    ENTER_EXT("handle: %p, index: %u, out: %p", handle, index, out);

    if ((handle != request) || (request->state == STOCKS_REQ_STATE_IDLE)) {
        // Since the request is part of the service the handle
        // address can be valid, but if the service has info
        // that the request is not active it is the same
        // as the caller provides invalid handle.
        rc = SXM_E_INVAL;
    }
    else if (request->state != STOCKS_REQ_STATE_EXTRACTING) {
        rc = SXM_E_STATE;
    }
    else {
        // Initialize the output
        memset(out, 0, sizeof(*out));

        // Get safe access to the request set
        LOCK(service->request_mutex);

        quote = stocks_request_find_by_index(request, index);
        if (!quote) {
            // The symbol is unknown in frame of the collection,
            // thus, we keep the *out* empty and return NOENT
            // to indicate that there is no data for it.
            rc = SXM_E_NOENT;
        }
        else {
            // Populate the object's content as-is
            *out = quote->obj;
            rc = SXM_E_OK;
        }

        UNLOCK(service->request_mutex);
    }

    LEAVE_EXT("%s", sxm_sdk_format_result(rc));
    return rc;
}

/***************************************************************************//**
 * Ends current extraction
 *
 * \param[in] handle a valid request handle
 *
 * \retval SXM_E_OK    Extraction has been ended
 * \retval SXM_E_STATE The extraction is not activated.
 * \retval SXM_E_INVAL Invalid request handle
 *
 ******************************************************************************/
SXMResultCode sxm_stocks_protocol_end(ptr handle)
{
    StocksRequest *request = &service->request;
    SXMResultCode rc;

    ENTER_EXT("handle: %p", handle);

    if ((handle != request) || (request->state == STOCKS_REQ_STATE_IDLE)) {
        // Since the request is part of the service the handle
        // address can be valid, but if the service has info
        // that the request is not active it is the same
        // as the caller provides invalid handle.
        rc = SXM_E_INVAL;
    }
    else if (request->state != STOCKS_REQ_STATE_EXTRACTING) {
        rc = SXM_E_STATE;
    }
    else {
        request->state = STOCKS_REQ_STATE_ACTIVE;
        rc = SXM_E_OK;
    }

    LEAVE_EXT("%s", sxm_sdk_format_result(rc));
    return rc;
}

/***************************************************************************//**
 * Maps Stock symbol name to the index
 *
 * \param[in] name null-terminated string which stock index the application
 *                 is willing to find out.
 * \param[in] index pointer to the variable which will have stock index in
 *                  case of success.
 *
 * \retval SXM_E_OK     Index found and provided.
 * \retval SXM_E_NOENT  The passed name is unknown as stock symbol
 *
 ******************************************************************************/
SXMResultCode sxm_stocks_protocol_get_index(const char *name, ushort *index)
{
    SXMResultCode rc;

    ENTER_EXT("name: %s, index: %p", name, index);

    LOCK(service->service_mutex);
    // Looking through t-file
    rc = stocks_db_find_index(&service->db, name, strlen(name), index);
    UNLOCK(service->service_mutex);

    LEAVE_EXT("%s", sxm_sdk_format_result(rc));
    return rc;
}

/***************************************************************************//**
 * Maps Stock index to symbol name
 *
 * \param[in] index stock symbol index to map
 * \param[out] out a pointer to the char buffer which is filled in by
 *                 the SDK in case of success
 * \param[in] size size of the out buffer
 *
 * \retval SXM_E_OK     Symbol name found and provided.
 * \retval SXM_E_NOENT  The passed value is unknown as stock index
 *
 ******************************************************************************/
SXMResultCode sxm_stocks_protocol_get_symbol(ushort index, char *out, uint size)
{
    SXMResultCode rc;
    byte realSize = 0;

    ENTER_EXT("index: %d, out: %p, size: %u", index, out, size);
    LOCK(service->service_mutex);
    rc = stocks_db_find_name(&service->db, index, out, size, &realSize);
    UNLOCK(service->service_mutex);
    LEAVE_EXT("%s, realSize: %u", sxm_sdk_format_result(rc), realSize);
    return rc;
}

/***************************************************************************//**
 * Provides Stocks Ticker data provider information as null terminated string
 *
 * \param[out] out a pointer to the char buffer which is filled in
 *                 by the SDK in case of success
 * \param[in] size size of the \a out buffer
 *
 * \retval SXM_E_OK     Success.
 * \retval SXM_E_NOENT The provider data has not been received yet. 
 *
 ******************************************************************************/
SXMResultCode sxm_stocks_protocol_get_provider_info(char* out, uint size)
{
    SXMResultCode rc;
    const StockDBProvider *provider;

    ENTER_EXT("out: %p, size: %u", out, size);

    LOCK(service->service_mutex);

    provider = &service->db.dbroot->provider;
    if (provider->valid != (byte)FALSE) {
        const uint sizeToCopy = MIN(size - 1, provider->size);
        memcpy(out, provider->text, sizeToCopy);
        out[sizeToCopy] = '\0';
        rc = SXM_E_OK;
    }
    else {
        rc = SXM_E_NOENT;
    }

    UNLOCK(service->service_mutex);

    LEAVE_EXT("%s", sxm_sdk_format_result(rc));

    return rc;
}

/***************************************************************************//**
 * Provides full set of known symbols by the service
 *
 * \param[in] prefix null terminated string provides ability for the application
 *                   to fetch only symbols started with that prefix. In case
 *                   if NULL or empty string is passed the service provides 
 *                   whole list of stock symbols.
 * \param[in] callback a pointer to the callback routine which is called
 *                     for each symbol name
 * \param[in] ctx application data which will be passed during each callback
 *                execution.
 *
 ******************************************************************************/
void sxm_stocks_protocol_get_symbols(
    const char *prefix,
    StockSymbolsCallback callback,
    ptr ctx)
{
    const size_t prefixLen = prefix ? strlen(prefix) : 0;

    ENTER_EXT("prefix: %s, callback: %p, ctx: %p",
        (prefix ? prefix : "(null)"), callback, ctx);

    if (prefixLen <= SXM_STOCK_SYMBOL_NAME_LEN_MAX) {
        LOCK(service->service_mutex);
        stocks_db_loop(&service->db, (prefixLen ? prefix : NULL), prefixLen, callback, ctx);
        UNLOCK(service->service_mutex);
    }

    LEAVE_EXT("");

    return;
}

/***************************************************************************//**
 * Returns artificial version of the stock symbol tables set
 *
 * \param[out] version pointer to the variable which will have stock
 *                     symbol tables set version.
 *
 * \retval SXM_E_OK Success
 * \retval SXM_E_NOENT The version number is not available
 *
 ******************************************************************************/
SXMResultCode sxm_stocks_protocol_get_symbols_version(uint *version)
{
    SXMResultCode rc;
    const uint *user;
    ENTER_EXT("version: %p", version);

    LOCK(service->service_mutex);

    user = sxm_tfile_user(service->db.dbfile);
    if (user) {
        *version = user[0];
        rc = SXM_E_OK;
    }
    else {
        rc = SXM_E_NOENT;
    }

    UNLOCK(service->service_mutex);

    LEAVE_EXT("%s", sxm_sdk_format_result(rc));
    return rc;
}

/***************************************************************************//**
 * Creates request from the application based on provided
 * set of stock indexes.
 *
 * \param[in] ids a pointer to a array of stocks indexes which
 *                application is interested in.
 * \param[in] count number of indexes addressed by the \a ids array.
 * \param[in] notification a pointer to the notification callback routine
 * \param[in] ctx application data which will be passed during
 *                each callback execution.
 * \param[out] handle collection handler in case of success
 *
 * \retval SXM_E_OK      Request has been created
 * \retval SXM_E_BUSY    Maximum requests active.
 * \retval SXM_E_INVAL   Invalid parameter (some of indexes are unknown)
 * \retval SXM_E_STATE   Service in wrong state
 * \retval SMX_E_NOMEM   There is no memory to make a request
 *
 ******************************************************************************/
SXMResultCode sxm_stocks_protocol_request(ushort* ids, ushort count,
                                StockRequestCallback notification,
                                ptr ctx, ptr *handle)
{
    StocksRequest *request = &service->request;
    SXMResultCode rc;

    ENTER_REQ("ids: %p, count: %d, notification: %p, ctx: %p, handle: %p",
              ids, count, notification, ctx, handle);

    if (request->state > STOCKS_REQ_STATE_IDLE) {
        rc = SXM_E_BUSY;
    }
    else {
        LOCK(service->request_mutex); // will change request set

        // Clean up previous request data if any
        memset(request, 0, sizeof(*request));

        rc = stocks_request_update(&service->db, request, ids, count);
        if (rc == SXM_E_OK) {
            request->notifyCallback = notification;
            request->notifyCtx = ctx;
            request->state = STOCKS_REQ_STATE_ACTIVE;
            *handle = request;
        }

        UNLOCK(service->request_mutex);

        if (rc != SXM_E_OK) {
            stocks_request_delete(request);
        }
    }

    LEAVE_REQ("%s", sxm_sdk_format_result(rc));
    return rc;
}

/***************************************************************************//**
 * Allows to to change the set of stocks indexed which are
 * being collected and extracted of an active request
 *
 * \param[in] handle request handle to modify
 * \param[in] ids a pointer to a array of stocks indexes which
 *                application is interested in.
 * \param[in] count number of indexes addressed by the ids array.
 *
 * \retval SXM_E_OK      Request has been modified
 * \retval SXM_E_BUSY    Request currently extracting.
 * \retval SXM_E_INVAL   Invalid parameter (some of indexes are unknown or
 *                       handle is not what the sxm_stock_requiets() provided)
 * \retval SMX_E_NOMEM   There is no memory to make a request modification
 *
 ******************************************************************************/
SXMResultCode sxm_stocks_protocol_modify(ptr handle, ushort* ids, ushort count)
{
    StocksRequest *request = &service->request;
    SXMResultCode rc;

    ENTER_REQ("handle: %p, ids: %p, count: %d", handle, ids, count);

    if ((handle != request) || (request->state == STOCKS_REQ_STATE_IDLE)) {
        // Since the request is part of the service the handle
        // address can be valid, but if the service has info
        // that the request is not active it is the same
        // as the caller provides invalid handle.
        rc = SXM_E_INVAL;        
    }
    else if (request->state == STOCKS_REQ_STATE_EXTRACTING) {
        rc = SXM_E_BUSY;
    }
    else {
        // Make sure no one notify application while the request
        // is being modified
        LOCK(service->request_mutex);
        rc = stocks_request_update(&service->db, request, ids, count);
        UNLOCK(service->request_mutex);
    };

    LEAVE_REQ("%s", sxm_sdk_format_result(rc));
    return rc;
}

/***************************************************************************//**
 * Removes current request if exists
 *
 * \param[in] handle request handle to remove
 *
 * \retval SXM_E_OK      Request has been removed
 * \retval SXM_E_BUSY    Request currently extracting.
 * \retval SXM_E_INVAL   Invalid request handle provided
 *
 ******************************************************************************/
SXMResultCode sxm_stocks_protocol_remove(ptr handle)
{
    StocksRequest *request = &service->request;
    SXMResultCode rc;

    ENTER_REQ("handle: %p", handle);

    if ((handle != request) || (request->state == STOCKS_REQ_STATE_IDLE)) {
        // Since the request is part of the service the handle
        // address can be valid, but if the service has info
        // that the request is not active it is the same
        // as the caller provides invalid handle.
        rc = SXM_E_INVAL;
    }
    else if (request->state == STOCKS_REQ_STATE_EXTRACTING) {
        rc = SXM_E_BUSY;
    }
    else {
        LOCK(service->request_mutex);
        stocks_request_delete(request);
        UNLOCK(service->request_mutex);
        rc = SXM_E_OK;
    }

    LEAVE_REQ("%s", sxm_sdk_format_result(rc));

    return rc;
}

/***************************************************************************//**
 * This function is called to start the Stock Ticker protocol
 *
 * \param[in] s pointer to the Stocks Service Object
 *
 * \retval SXM_E_NO_DB      The stocks database file is absent.
 * \retval SXM_E_BAD_DB     The stocks database file is corrupted or unsupported.
 * \retval SXM_E_PIPE       If unable to open/create cycle file
 *
 ******************************************************************************/
SXMResultCode sxm_stocks_protocol_start(StocksService *s) {
    SXMResultCode rc;

    service = s;

    ENTER_PKT("s: %p", s);

    //  Baseline File
    rc = stocks_db_open(&s->db, TRUE);
    if (rc == SXM_E_OK) {
        // Parser data structures
        stocks_parser_init(&service->collection);

        // Request update mutex init
        sxm_mutex_init(&service->request_mutex, SXM_MUTEX_TYPE_REGULAR);
        service->mutexCreatedFlag = 1;
    }

    LEAVE_PKT("%s", sxm_sdk_format_result(rc));
    return rc;
}

/***************************************************************************//**
 * This function is called to stop the Stock Ticker protocol 
 *
 ******************************************************************************/
void sxm_stocks_protocol_stop(void)
{
    ENTER_PKT("");

    if (service->mutexCreatedFlag) {
        sxm_mutex_destroy(&service->request_mutex);
        service->mutexCreatedFlag = 0;
    }

    stocks_request_delete(&service->request);
    stocks_db_close(&service->db);

    LEAVE_PKT("");

    return;
}

/***************************************************************************//**
 * This function is being called by the service in case if time got expired. 
 *
 ******************************************************************************/
void sxm_stocks_protocol_timer(void* pArg)
{
    StocksRequest *request = &service->request;
    RequestStockQuote *quote = &request->quotes[0];
    ushort quoteIter;
    SXMSXeTime_t time_now;

    UNUSED_VAR(pArg);

    ENTER_PKT("pArg: %p", pArg);

    // Grab current time
    time_now = sxm_sxe_time_now();

    if ((request->state > STOCKS_REQ_STATE_IDLE) && (time_now != 0U)) {
        // Try to expire quotes
        for (quoteIter = 0; quoteIter < request->size; ++quoteIter, ++quote) {
            if ((quote->timestamp != STOCKS_REQUEST_PRICES_INVALID_TIME) &&
                ((quote->timestamp + STOCKS_REQUEST_PRICES_TIMEOUT) <= time_now)) {
                // Notify the application that price has been expired via
                // setting zero values and corresponded flag
                stocks_request_notify(request, quote, 0, 0, FALSE, FALSE);

                // Do check once and keep it
                quote->timestamp = STOCKS_REQUEST_PRICES_INVALID_TIME;
            }
        }
    }

    LEAVE_PKT("");

    return;
}

/***************************************************************************//**
 * \name Collection mill handlers 
 * \brief This set functions are used by the collection state machine depending
 *        on particular data type.
 * @{
 ******************************************************************************/

/***************************************************************************//**
 * Parsers buffer to read out symbols message header data
 *
 ******************************************************************************/
static SXMResultCode stocks_symbols_mill_header(StocksService *s, SXMByteBuff *buffer,
                                                void *millData, ushort *expContentSize)
{
    SXMResultCode rc;
    StocksSymbolsMillData *md = (StocksSymbolsMillData*)millData;
    byte count;

    UNUSED_VAR(s);

    // Read out header's data first
    md->seq = sxm_bytebuff_b1(buffer);
    count = sxm_bytebuff_b1(buffer);
    md->size = sxm_bytebuff_b1(buffer);
    if (md->size <= SXM_STOCK_SYMBOL_NAME_LEN_MAX) {
        md->firstIndex = sxm_bytebuff_b2(buffer);
        md->lastIndex = (ushort)(md->firstIndex + count - 1);
        md->crc = sxm_crc32_part(STOCKS_TFILE_GUARDIAN_CRC_INIT,
            sxm_bytebuff_align(buffer),
            STOCKS_SYMBOLS_MSG_HEADER_BYTELEN);

        DEBUG_PKT("seq: %d, size: %d, first: %d, count: %d, crc: %08x",
            md->seq, md->size, md->firstIndex, (int)count, md->crc);

        /* Populate the size of the expected content */
        *expContentSize = (ushort)(count * md->size);
        rc = SXM_E_OK;
    }
    else {
        ERROR_PKT("seq: %d, size: %d, rejected due to invalid content",
            md->seq, md->size);
        rc = SXM_E_INVAL;
    }

    return rc;
}

/***************************************************************************//**
 * Performs commit actions for the update transaction.
 *
 * \param[in] db valid DB instance
 * \param[in] pStart groups data start point
 * \param[in] pEnd groups data end point
 *
 * \retval SXM_E_OK Success
 * \retval SXM_E_PIPE I/O Failures
 * \retval SXM_E_BAD_DB Invalid DB found during reload after commit
 *
 ******************************************************************************/
static SXMResultCode stocks_symbols_commit_and_restart(StocksDB *db,
                                           StocksDBGroupCache *pStart,
                                           StocksDBGroupCache *pEnd)
{
    SXMResultCode rc = SXM_E_OK;
    StocksDBGroupCache *pIter;

    // Write all blocks one by one
    for (pIter = pStart; pIter <= pEnd; ++pIter) {
        if (pIter->data) {
            int idx;
            const char *content;
            DEBUG_DBF("Writing block %d for used for group #%d",
                pIter->group->blockId, pIter->groupId);
            if (sxm_tfile_write(db->dbfile, pIter->newChain, (uint)-1, pIter->data) != 1) {
                rc = SXM_E_PIPE;
                break;
            }
            /* Release the new chain */
            sxm_tfile_chain_free(pIter->newChain);
            pIter->newChain = NULL;
            /* Release blocks which belong to the currently used chain */
            if (pIter->chain) {
                DEBUG_DBF("Releasing block %d used for group #%d",
                    pIter->seq, pIter->groupId);
                rc = (SXMResultCode)sxm_tfile_free(db->dbfile, pIter->chain);
                if (rc != SXM_E_OK) {
                    ERROR_DBF("Failed to release block %d", sxm_tfile_chain_count(pIter->chain));
                    break;
                }
                sxm_tfile_chain_free(pIter->chain);
                pIter->chain = NULL;
            }
            else {
                DEBUG_DBF("Nothing to release for group #%d since it's a new one",
                    pIter->groupId);
            }

            // Rebuild the symbol-based mask of the group based on it's block
            // content
            DEBUG_DBF("Rebuilding prefix mask for #%d", (int)pIter->groupId);
            memset(pIter->group->mask, 0, sizeof(pIter->group->mask));
            for (content = pIter->data, idx = 0;
                 idx < STOCKS_TFILE_SYMBOLS_PER_BLOCK;
                 ++idx, content += STOCKS_TFILE_SYMBOL_SPACE_LEN)
            {
                if (STOCKS_TFILE_BIT_GET(db->dbroot->mask,
                        pIter->groupId * STOCKS_TFILE_SYMBOLS_PER_BLOCK + idx) &&
                    STOCKS_TFILE_ISVALID(*(content + 1)))
                {
                    STOCKS_TFILE_GROUP_SET(pIter->group, *(content + 1) /* skip size */);
                }
            }
        }
    }

    if (rc == SXM_E_OK) {
        // Increment the version and do commit
        const uint *uactive = sxm_tfile_user(db->dbfile);
        uint * uother = sxm_tfile_other_user(db->dbfile);
        if (uactive && uother) {
            uother[0] = uactive[0] + 1;
            rc = (SXMResultCode)sxm_tfile_commit(db->dbfile);
            if (rc == SXM_E_OK) {
                rc = stocks_db_restart(db, FALSE);

                // Clean up memory allocated for committed blocks
                for (pIter = pStart; pIter <= pEnd; ++pIter) {
                    if (pIter->data) {
                        // The memory no longer needed
                        sxe_free(pIter->data);
                    }
                    // Clean it the memory addressed by the iterator
                    memset(pIter, 0, sizeof(*pIter));
                }
            }
            else {
                ERROR_DBF("Failed to commit DB (%s)", sxm_sdk_format_result(rc));
            }
        }
        else {
            rc = SXM_E_BAD_DB;
        }
    }
    return rc;
}

/***************************************************************************//**
 * Parsers buffer to read out symbols name and do needed
 * updates for cfile
 *
 ******************************************************************************/
static SXMResultCode stocks_symbols_mill_content(StocksService *s, SXMByteBuff *buffer,
                                                 void *millData)
{
    StocksSymbolsMillData *md = (StocksSymbolsMillData*)millData;
    SXMResultCode rc;
    BOOL bExists = FALSE;
    StocksDB upd;
    StocksDBGroupCache groups[STOCKS_TFILE_SYMBOLS_BLOCKS];

    DEBUG_DBF("s: %p, buffer: %p, md: %p", s, buffer, millData);

    memset(groups, 0, sizeof(groups));
    memset(&upd, 0, sizeof(upd));

    // Since this the tables is about to be changed - lock the mutex
    LOCK(s->request_mutex);
    LOCK(s->service_mutex);

    switch(0) { default: {
        uint index; // have to use uint since the loop for max ushort must stop
        BOOL touchTheRequest = FALSE;
        BOOL newSymbol = FALSE;

        /* Check input data */
        if (buffer == NULL) {
            ERROR_DBF("Buffer is NULL");
            rc = SXM_E_INVAL;
            break;
        }

        // Here just check that this message has not been processed among
        // recent ones.
        md->crc = sxm_crc32_part(md->crc, sxm_bytebuff_align(buffer),
                                 sxm_bytebuff_size(buffer));

        bExists = stocks_db_find_crc(&s->db.dbroot->guardian, md->crc);
        if (bExists == TRUE) {
            DEBUG_DBF("Seems like this message already processed, skip it");
            rc = SXM_E_OK;
            break;
        }

        // Open the instance in writable mode
        rc = stocks_db_open(&upd, FALSE);
        if (rc != SXM_E_OK) {
            ERROR_DBF("Failed to open DB (%s)", sxm_sdk_format_result(rc));
            break;
        }

        // Start the transaction
        rc = (SXMResultCode)sxm_tfile_start(upd.dbfile);
        if (rc != SXM_E_OK) {
            ERROR_DBF("Failed to start stransaction (%s)", sxm_sdk_format_result(rc));
            break;
        }

        // Check whether the table has something for current request set
        if (s->request.state > STOCKS_REQ_STATE_IDLE) {
            touchTheRequest =
                ((md->firstIndex > s->request.quotes[s->request.size - 1].obj.index) ||
                 (md->lastIndex < s->request.quotes[0].obj.index)) ? FALSE : TRUE;
        }

        // Look trough all symbols inside the
        for (index = md->firstIndex; index <= md->lastIndex; ++index) {
            const ushort group = STOCKS_TFILE_SYMBOL_GROUP_BY_ID(index);
            StocksDBGroupCache *pGroup = &groups[group];
            char *content;
            if (!pGroup->group) {
                int intRc;
                SXMTFileChain *chain;
                DEBUG_DBF("Start update for group #%d", (int)group);
                pGroup->group = &upd.dbroot->groups[group];

                // Allocate new block for update data
                rc = (SXMResultCode)sxm_tfile_alloc(upd.dbfile, 1, &chain);
                if (rc == SXM_E_NOMEM) {
                    rc = stocks_symbols_commit_and_restart(&upd, &groups[0], &groups[ARRAY_SIZE(groups) - 1]);
                    if (rc != SXM_E_OK) {
                        ERROR_DBF("Intermediate commit has failed (%s)", sxm_sdk_format_result(rc));
                        break;
                    }

                    // Allocate new block one more time
                    rc = (SXMResultCode)sxm_tfile_alloc(upd.dbfile, 1, &chain);
                    if (rc != SXM_E_OK) {
                        // Something bad has happened, but, slow down and
                        // stop any activities for this
                        break;
                    }
                    DEBUG_DBF("Allocated block %d for group #%d", sxm_tfile_chain_start(chain), group);
                }
                else if (rc != SXM_E_OK) {
                    ERROR_DBF("Failed to do block allocation (%s)", sxm_sdk_format_result(rc));
                    break;
                }

                // Prepare storage for the update and existing data
                if (pGroup->group->blockId) {
                    // Load data for the group
                    pGroup->data = (char*)sxm_tfile_alloc_and_read(upd.dbfile,
                                            pGroup->group->blockId, 1, &pGroup->chain, &intRc);
                    if (!pGroup->data) {
                        /* Release the chain as soon as not needed */
                        sxm_tfile_chain_free(chain);
                        ERROR_DBF("Failed to read data for group #%d (%s)",
                                (int)group, sxm_sdk_format_result(intRc));
                        rc = (SXMResultCode)intRc;
                        break;
                    }
                }
                else {
                    // Allocate new memory for absent blocks
                    pGroup->data = (char*)sxe_calloc(1, sxm_tfile_bsize(upd.dbfile));
                    if (!pGroup->data) {
                        /* Release the chain as soon as not needed */
                        sxm_tfile_chain_free(chain);
                        rc = SXM_E_NOMEM;
                        ERROR_DBF("Failed to allocate data for new group #%d (%s)",
                                (int)group, sxm_sdk_format_result(rc));
                        break;
                    }

                    // Put default sizes
                    pGroup->group->minLen = pGroup->group->maxLen = md->size;
                }

                // Keep new chain
                pGroup->newChain = chain;
                // Move group for the new block
                pGroup->group->blockId = (ushort)sxm_tfile_chain_start(chain);
                // Safe the group ID
                pGroup->groupId = group;
            }

            // Keep the sign that the symbol used to belong to the table
            // or not
            if (touchTheRequest == TRUE) {
                newSymbol = STOCKS_TFILE_BIT_GET(upd.dbroot->mask, index) ? FALSE : TRUE;
            }

            // Do real update
            STOCKS_TFILE_BIT_SET(upd.dbroot->mask, index); // Update mask
            content = pGroup->data + STOCKS_TFILE_SYMBOL_OFFSET_BY_ID(index);
            memset(content, 0, STOCKS_TFILE_SYMBOL_SPACE_LEN); // Clean up place in the block
            *content = (char)(sxm_bytebuff_blob(buffer, content + 1, md->size) & 0xFF);
            pGroup->group->minLen = MIN(pGroup->group->minLen, (byte)*content);
            pGroup->group->maxLen = MAX(pGroup->group->maxLen, (byte)*content);

            // In case if the check detects that the update may have
            // something to modify current request we have to validate
            // that the request set remain the same, otherwise, invalidate
            // those items which change their names.
            if ((newSymbol == FALSE) && touchTheRequest) {
                RequestStockQuote * quote;
                quote = stocks_request_find_by_index(&s->request, index & 0xFFFF);
                // If not NULL the index is under track, thus, let's make sure it
                // still has the same name as upon creation/
                if (quote && ((quote->size != md->size) ||
                              (memcmp(content + 1, &quote->obj.symbol[0], md->size) != 0)))
                {
                    // Looks like the name has been changed, thus, the application
                    // expected differ value than not will be on track, so,
                    // let's invalidate it's data to let the app know that
                    // content has been changed and not longer valid
                    stocks_request_notify(&s->request, quote, 0, 0, FALSE, TRUE);
                    quote->obj.valid = SXM_STOCK_SYMBOL_INVALID; // Not longer valid
                    quote->timestamp = STOCKS_REQUEST_PRICES_INVALID_TIME;
                }
            }
        }
    }};

    // Make final step for the update (commit or cancel)
    if (upd.dbfile) {
        StocksDBGroupCache *pIter = NULL;
        if (rc != SXM_E_OK) {
            rc = (SXMResultCode)sxm_tfile_cancel(upd.dbfile);
        }
        else {
            // We keep the crc of the processed message only here since 
            // at this point we know the message has been processed completely
            // even if a few
            stocks_db_apply_crc(&upd.dbroot->guardian, md->crc);
            rc = stocks_symbols_commit_and_restart(&upd, &groups[0], &groups[ARRAY_SIZE(groups) - 1]);
        }

        // Clean up any memory allocated during update
        for (pIter = &groups[0]; pIter < &groups[ARRAY_SIZE(groups)]; ++pIter) {
            if (pIter->data) {
                sxe_free(pIter->data);
            }
            sxm_tfile_chain_free(pIter->chain);
            sxm_tfile_chain_free(pIter->newChain);
        }

        // Close the update-able instance
        stocks_db_close(&upd);
        // Restart the original DB
        stocks_db_restart(&s->db, TRUE);
    }

    UNLOCK(s->service_mutex);
    UNLOCK(s->request_mutex);

    if ((rc == SXM_E_OK) && (bExists == FALSE)) {
        // Do application notification that something within symbol tables
        // has been changed.
        s->ds.report(SXM_CALLBACK_STOCKS, SXM_STOCKS_SYMBOLS_TABLE, NULL);
    }

    return rc;
}

/***************************************************************************//**
 * Parsers buffer to read out values message header data
 *
 ******************************************************************************/
static SXMResultCode stocks_values_mill_header(StocksService *s, SXMByteBuff *buffer,
                                               void *millData, ushort *expContentSize)
{
    StocksValuesMillData *md = (StocksValuesMillData*)millData;
    StocksRequest *request = &s->request;
    byte count;
    SXMResultCode rc;

    count = sxm_bytebuff_b1(buffer);
    md->firstIndex = sxm_bytebuff_b2(buffer);
    md->lastIndex = (ushort)(md->firstIndex + count - 1);

    DEBUG_PKT("Prices from %d through %d", md->firstIndex, md->lastIndex);

    LOCK(s->request_mutex);

    // Do the simple check to reject those messages which are definitely
    // has nothing related to current request set. The request set is sorted
    // and this check makes sense
    if ((md->firstIndex > request->quotes[request->size - 1].obj.index) ||
        (md->lastIndex < request->quotes[0].obj.index)) {
        rc = SXM_E_NOENT;
    }
    else {
        *expContentSize = (ushort)(count * STOCKS_VALUES_MSG_ITEM_BYTELEN);
        rc = SXM_E_OK;
    }

    UNLOCK(s->request_mutex);

    return rc;
}

/***************************************************************************//**
 * Parsers buffer to read out values and do needed application
 * notification if application requested it
 *
 ******************************************************************************/
static SXMResultCode stocks_values_mill_content(StocksService *s, SXMByteBuff *buffer,
                                                void *millData)
{
    SXMResultCode rc;
    DEBUG_PKT("s: %p, buffer: %p, md: %p", s, buffer, millData);

    /* Check the input */
    if (buffer == NULL) {
        ERROR_DBF("Buffer is NULL");
        rc = SXM_E_INVAL;
    }
    else {
        StocksRequest *request = &s->request;
        StocksValuesMillData *md = (StocksValuesMillData*)millData;
        uint symIndex;

        LOCK(s->request_mutex);

        for (symIndex = md->firstIndex; symIndex <= md->lastIndex; ++symIndex) {
            RequestStockQuote *quote;

            quote = stocks_request_find_by_index(request, symIndex & 0xFFFF);

            if (quote) {
                uint price;
                int change;
                byte whole, frac, d_whole, d_frac;
                BOOL valid;

                whole = sxm_bytebuff_b1(buffer);
                frac = sxm_bytebuff_b1(buffer);
                d_whole = sxm_bytebuff_b1(buffer);
                d_frac = sxm_bytebuff_b1(buffer);

                if (STOCKS_VALUES_FRAC_IS_VALID(frac)) {
                    valid = TRUE;
                    price =
                        (uint)whole * STOCKS_VALUES_MSG_PRICE_MULTIPLIER + frac;
                    change =
                        (d_whole & (~(1 << 7))) * STOCKS_VALUES_MSG_PRICE_MULTIPLIER + d_frac;
                    if (d_whole & (1 << 7)) {
                        change *= -1;
                    }

                    DEBUG_PKT("%d -> %d (%d)", symIndex, price, change);
                }
                else {
                    valid = FALSE;
                    price = 0;
                    change = 0;
                    DEBUG_PKT("%d -> N/A", symIndex);
                }

                stocks_request_notify(request, quote, price, change, valid, FALSE);
            }
            else {
                sxm_bytebuff_skip(buffer, STOCKS_VALUES_MSG_ITEM_BYTELEN);
            }
        }

        UNLOCK(s->request_mutex);
        rc = SXM_E_OK;
    }

    return rc;
}

/***************************************************************************//**
 * Parsers buffer to read out values message header data
 *
 ******************************************************************************/
static SXMResultCode stocks_values_ex_mill_header(StocksService *s, SXMByteBuff *buffer,
                                                  void *millData, ushort *expContentSize)
{
    StocksValuesExMillData *md = (StocksValuesExMillData*)millData;
    UNUSED_VAR(s);
    md->count = sxm_bytebuff_b1(buffer);
    *expContentSize = (ushort)(md->count * STOCKS_VALUES_EX_MSG_ITEM_BYTELEN);

    DEBUG_PKT("Prices for %d index(es)", md->count);

    return SXM_E_OK;
}

/***************************************************************************//**
 * Parsers buffer to read out values-ex and do needed application
 * notification if application requested it
 *
 ******************************************************************************/
static SXMResultCode stocks_values_ex_mill_content(StocksService *s, SXMByteBuff *buffer,
                                                   void *millData)
{
    SXMResultCode rc;
    DEBUG_PKT("s: %p, buffer: %p, md: %p", s, buffer, millData);

    /* Check input data */
    if (buffer == NULL) {
        ERROR_DBF("Buffer is NULL");
        rc = SXM_E_INVAL;
    }
    else {
        StocksValuesExMillData *md = (StocksValuesExMillData*)millData;
        StocksRequest *request = &s->request;
        SXMBitBuff *pkt = &s->collection.bitBuffer;
        int price_iter;

        sxm_bitbuff_setup(pkt, buffer->b, sxm_bytebuff_size(buffer));

        LOCK(s->request_mutex);

        for (price_iter = 0; price_iter < md->count; ++price_iter) {
            RequestStockQuote *quote;
            ushort index;

            NEXT_TO(ushort, index, STOCKS_VALUES_EX_MSG_INDEX_BITLEN);
            quote = stocks_request_find_by_index(request, index);

            if (quote) {
                uint price, whole;
                int change, d_whole;
                byte frac, d_frac;
                BOOL valid;

                NEXT_TO(uint, whole, STOCKS_VALUES_EX_MSG_WHOLE_BITSIZE);
                NEXT_TO(byte, frac, STOCKS_VALUES_EX_MSG_FRAC_BITSIZE);
                NEXT_TO(int, d_whole, STOCKS_VALUES_EX_MSG_WHOLE_BITSIZE);
                NEXT_TO(byte, d_frac, STOCKS_VALUES_EX_MSG_FRAC_BITSIZE);

                if (STOCKS_VALUES_FRAC_IS_VALID(frac)) {
                    valid = TRUE;
                    price =
                        whole * STOCKS_VALUES_EX_MSG_PRICE_MULTIPLIER + frac;
                    change =
                        (d_whole & (~STOCKS_VALUES_EX_MSG_PRICE_DIR_MASK)) * STOCKS_VALUES_EX_MSG_PRICE_MULTIPLIER + d_frac;
                    if (d_whole & STOCKS_VALUES_EX_MSG_PRICE_DIR_MASK) {
                        change *= -1;
                    }

                    DEBUG_PKT("%d -> %d (%d)", index, price, change);
                }
                else {
                    valid = FALSE;
                    price = 0;
                    change = 0;
                    DEBUG_PKT("%d -> N/A", index);
                }

                stocks_request_notify(request, quote, price, change, valid, FALSE);
            }
            else {
                SKIP(STOCKS_VALUES_EX_MSG_PRICE_BITLEN);
            }
        }

        UNLOCK(s->request_mutex);
        rc = SXM_E_OK;
    }
    return rc;
}

/***************************************************************************//**
 * Parsers buffer to read out data provide message header data
 *
 ******************************************************************************/
static SXMResultCode stocks_provider_mill_header(StocksService *s, SXMByteBuff *buffer,
                                                 void *millData, ushort *expContentSize)
{
    StocksDataProviderMillData *md = (StocksDataProviderMillData*)millData;
    SXMResultCode rc = SXM_E_NOENT;

    md->seq = sxm_bytebuff_b1(buffer);
    md->ref = sxm_bytebuff_b1(buffer);
    md->size = sxm_bytebuff_b1(buffer);

    DEBUG_PKT("seq: %d, ref: %d, size: %d", md->seq, md->ref, md->size);

    if (md->ref == STOCKS_PROVIDER_MSG_REF_STOCKS) {
        LOCK(s->service_mutex);
        if (md->seq != s->db.dbroot->provider.seq) {
            *expContentSize = md->size;
            rc = SXM_E_OK;
        }
        UNLOCK(s->service_mutex);
    }

    return rc;
}

/***************************************************************************//**
 * Parsers buffer to read out data provide and do needed application
 * notification if application requested it
 *
 ******************************************************************************/
static SXMResultCode stocks_provider_mill_content(StocksService *s, SXMByteBuff *buffer,
                                                  void *millData)
{
    SXMResultCode rc;
    StocksDB upd;
    BOOL bNotify = FALSE;

    DEBUG_DBF("s: %p, buffer: %p, md: %p", s, buffer, millData);

    LOCK(s->service_mutex);

    rc = stocks_db_open(&upd, FALSE);
    if (rc != SXM_E_OK) {
        ERROR_DBF("Failed to open db for provider's data update (%s)",
            sxm_sdk_format_result(rc));
    }
    else {
        rc = (SXMResultCode)sxm_tfile_start(upd.dbfile);
        if (rc != SXM_E_OK) {
            ERROR_DBF("Failed to start provider's data update (%s)",
                sxm_sdk_format_result(rc));
            stocks_db_close(&upd);
        }
        else {
            StocksDataProviderMillData * const md = (StocksDataProviderMillData*)millData;
            StockDBProvider * const provider = &upd.dbroot->provider;
            /* Perform real update  */
            provider->seq = md->seq;
            provider->size = (byte)sxm_bytebuff_blob(buffer, &provider->text[0], md->size);
            provider->text[provider->size] = '\0';
            provider->valid = (byte)TRUE;

            /* Commit and do full restart to allow application using new data */
            rc = (SXMResultCode)sxm_tfile_commit(upd.dbfile);
            if (rc != SXM_E_OK) {
                ERROR_DBF("Failed to perform commit (%s)", sxm_sdk_format_result(rc));
                /* Cancel transaction and close DB w/o restart for the currently
                 * in use since it will have nothing new.
                 */
                rc = (SXMResultCode)sxm_tfile_cancel(upd.dbfile);
                if (rc != SXM_E_OK) {
                    ERROR_DBF("Failed to perform transaction cancellation (%s)",
                        sxm_sdk_format_result(rc));
                }
                stocks_db_close(&upd);
            }
            else {
                stocks_db_close(&upd);
                rc = stocks_db_restart(&s->db, TRUE);
                if (rc != SXM_E_OK) {
                    ERROR_DBF("Failed to perform DB restart (%s)",
                        sxm_sdk_format_result(rc));
                }
                bNotify = TRUE; /* let's try to make a notification anyway */
            }
        }
    }

    UNLOCK(s->service_mutex);

    /* Do application notification that something within the data provider
     * information has changed. It should be done out side the service lock
     * to make sure the application can do the extraction if required.
     */
    if (bNotify == TRUE) {
        s->ds.report(SXM_CALLBACK_STOCKS, SXM_STOCKS_DATA_PROVIDER, s->ds.dsuser);
    }

    return rc;
}

/** @} */
