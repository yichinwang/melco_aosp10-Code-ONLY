/************************************************************************
 *
 *            SXM_APOGEE_PROTOCOL.C
 *            =====================
 *
 *                                 Copyright 2013 Sirius XM Radio, Inc. 
 *                                                 All Rights Reserved. 
 *               Licensed Materials - Property of Sirius XM Radio, Inc. 
 *
 *    Protocol Handler, independent of SMS or SDK low-level interface
 *
 *    All routines with 'locked' prefix must be called with colMutex
 *    held.
 *
 ************************************************************************/

#define DEBUG_TAG "apogee"

#include "sxm_apogee_internal.h"

/* Special debug macros */
#define SXM_APOGEE_LOG_AU_PACKET(_carId, _auSize) \
    DEBUG_PKT("Incoming AU (CARID: %u, Size: %u)", (_carId), (_auSize))

#define SXM_APOGEE_LOG_RTFLOW_AU(_carId, _auct, _autot, _table) \
    DEBUG_PKT("RT %s AU %u/%u (CARID: %u, TABLE: %u)", \
        (CARID_RT_ROADS == _carId) ? "FLOW" : "RAMP", (_auct), (_autot), (_carId), (_table))

#define SXM_APOGEE_LOG_RTFLOW_DATA_COMPLETE(_autot, _carId, _table, _bsaDirCount) \
    EVENT_PKT("PROCESSED RT %s DATA (%u AU(s), CARID: %u, TABLE: %u, %u BSA(s))", \
        (CARID_RT_ROADS == _carId) ? "FLOW" : "RAMP", (_autot), (_carId), (_table), (_bsaDirCount))

#define SXM_APOGEE_LOG_CI_AU(_carId, _auct, _autot, _table) \
    DEBUG_PKT("%s AU %u/%u (CARID: %u, TABLE: %u)", \
        (CARID_RT_INCIDENT == _carId) ? "INCIDENT" : "CONSTRUCTION", (_auct), (_autot), (_carId), (_table))

#define SXM_APOGEE_LOG_CI_DATA_COMPLETE(_autot, _carId, _table, _bsaDirCount) \
    EVENT_PKT("PROCESSED %s DATA (%u AU(s), CARID: %u, TABLE: %u, %u BSA(s))", \
        (CARID_RT_INCIDENT == _carId) ? "INCIDENT" : "CONSTRUCTION", (_autot), (_carId), (_table), (_bsaDirCount))

#define SXM_APOGEE_LOG_PREDICTIVE_AU(_carId, _auct, _autot, _table, _sequence) \
    DEBUG_PKT("PREDICTIVE (P%u) AU %u/%u (CARID: %u, TABLE: %u)", \
        (_sequence) + 1, (_auct), (_autot), (_carId), (_table))

#define SXM_APOGEE_LOG_PREDICTIVE_DATA_COMPLETE(_autot, _carId, _table, _sequence, _bsaDirCount) \
    EVENT_PKT("PROCESSED PREDICTIVE (P%u) DATA (%u AU(s), CARID: %u, TABLE: %u, %u BSA(s))", \
        (_sequence) + 1, (_autot), (_carId), (_table), (_bsaDirCount))

#define SXM_APOGEE_LOG_FORECAST_AU(_carId, _table) \
    DEBUG_PKT("Forecast AU (CARID: %u, TABLE: %u)", (_carId), (_table))

#define SXM_APOGEE_LOG_FORECAST_DATA_COMPLETE(_autot, _carId, _table, _fcount, _bsaDirCount) \
    EVENT_PKT("PROCESSED FORECAST DATA " \
        "(%u AU(s), CARID: %u, TABLE: %u, FCOUNT: %u, %u BSA(s))", \
        (_autot), (_carId), (_table), (_fcount), (_bsaDirCount))

#define SXM_APOGEE_LOG_METADATA_AU(_updateCarId, _fileName, _updateType) \
    DEBUG_PKT("Received metadata (CARID: %u, FILE: %s, TYPE: %u)", (_updateCarId), (_fileName), (_updateType))

#define SXM_APOGEE_LOG_RFD_DATA_AU(_carId, _size) \
    DEBUG_PKT("Added RFD packet (CARID: %u, size: %u)", (_carId), (_size))

static ushort sequenceRequestMap[] = {
    SXM_APOGEE_REQ_P1,
    SXM_APOGEE_REQ_P2,
    SXM_APOGEE_REQ_P3,
    SXM_APOGEE_REQ_P4
};

static ushort sequenceAuSaveIdxMap[] = {
    SAVE_IDX_P1,
    SAVE_IDX_P2,
    SAVE_IDX_P3,
    SAVE_IDX_P4
};

typedef struct {
    byte* pktbuff;
    uint pktLength;
    // The byte offset from pktbuff were all parsed byte offsets reference from.  It varies by carousel.
    byte* copy;
    uint bsaDataEnd;
    uint crc;
    ushort auSaveIdx;
    ushort sbuffIdx;
    ushort reqBit;
    ushort carid;
    ushort table;
    ushort fctsize;
    ushort ctsize;
    ushort autot;
    ushort auct;
    ushort auid;
    ushort isCiMsg;
    // Predictive related
    ushort sequence;
    ushort pcount;
    ushort poffset[APOGEE_PROTOCOL_PRED_DATASET_COUNT];
    // String buff related
    ushort sbuffOffset;
    ushort sbuffLength;

#if (SXM_USE_APOGEE_FULL == 1)
    // Forecast related
    ushort fc_offset;
    ushort fc_delta;
    ushort fc_fcount;
#endif
}ApogeeAU;

static ApogeeService *service = NULL;

/*******************************************************************************
 *
 * Function    :  GetTableCollection
 *
 * Description :  Searches for a given table in the Service array of collections.
 *
 * Parameters  :
 *          1  :  tableNumber
 *
 * Returns     :  pointer to TableCollection if found, else NULL if not found
 *
 * Note        :  
 *
 ********************************************************************************/
static SXE_INLINE TableCollection *GetTableCollection(int tableNumber) {
    uint i;

    for (i = 0; i < ARRAY_SIZE(service->collection); i++)
        if  (service->collection[i].table == tableNumber)
            return &service->collection[i];

    return NULL;
}

/*******************************************************************************
 *
 * Function    :  ProcessToAUCount
 *
 * Description :  This function processes the AU Group Header for an Apogee SDTP.
 *
 * Parameters  :
 *          1  :  pkt - Pointer to a raw data packet received.
 *          2  :  au - Pointer to an AU being built from data in the pkt.
 *
 * Returns     :  APOGEE_E_AU_STOP_PROCESSING - Some data was invalid, stop processing this AU.
 *             :  APOGEE_E_AU_KEEP_PROCESSING - Data valid, continue processing the AU.
 *
 * Note        :  
 *
 ********************************************************************************/
static int ProcessToAUCount(SXMBitBuff *pkt, ApogeeAU *au) {
    int rc = APOGEE_E_AU_STOP_PROCESSING;
    uint keep;

    ENTER_PKT("CARID: %u, pktBuff: 0x%x, pktLength: %u",
              au->carid, au->pktbuff, au->pktLength);

    switch (0) { default: {

        // Get the table number.  We guaranteed the bits are present prior to this.
        NEXT_TO(ushort, au->table, APOGEE_AU_TABLE_ID_SIZE);

        // Validate the table.
        if ((au->table == 0) || (au->table > SXM_APOGEE_MAX_TABLE_COUNT)) {
            ERROR_PKT_EXT("SXM-1330996",
                "Invalid table number (CARID: %u, TABLE: %u, Max: %d)",
                au->carid, au->table, SXM_APOGEE_MAX_TABLE_COUNT);
            break;
        }

        // See if we care about this table.
        LOCK(service->colMutex);
        keep = service->currentMask.tableInfo[au->table] & au->reqBit;
        UNLOCK(service->colMutex);

        if (0 == keep) {
            DEBUG_PKT("Ignored AU (not requested data) (CARID: %u, TABLE: %u)",
                      au->carid, au->table);
            break;
        }

        // Check the crc.
        if (sxm_crc32_check(au->pktbuff, au->pktLength, &au->crc) == 0) {
            WARN_PKT_EXT("SXM-1331302",
                "CRC check failed. AU CRC: 0x%x, CARID: %u, TABLE: %u",
                au->crc, au->carid, au->table);
            break;
        }

        // Get multi au params, if present.
        au->fctsize = (ushort)FLAG();
        if (au->fctsize) {
            NEXT_TO_ADD(ushort, au->ctsize, APOGEE_AU_CTSIZE_SIZE, 1);
            NEXT_TO_ADD(ushort, au->autot, (uint)au->ctsize, 1);
            NEXT_TO(ushort, au->auct, (uint)au->ctsize);
            // Construction and Incident AU's have added group header data to read
            if ((au->carid == CARID_RT_CONSTRUCTION) || (au->carid == CARID_RT_INCIDENT))
                NEXT_TO(ushort, au->auid, APOGEE_AU_ID_SIZE);

            // Check the range of AUTOT and AUCT (Bug #32636)
            if ((au->auct >= APOGEE_AU_MAX_MULTI_GATHER_CNT) || (au->autot > APOGEE_AU_MAX_MULTI_GATHER_CNT) || (au->auct >= au->autot)) {
                ERROR_PKT_EXT("SXM-1331187",
                    "Unsupported AUTOT (%u) or AUCNT (%u) (CARID: %u, table: %u)",
                    au->autot, au->auct, au->carid, au->table);
                break;
            }

        // if this is not a multi au, then set following to values for single au
        } else {
            au->ctsize = 0;
            au->autot = 1;
            au->auct = 0;
        }

        // See if we succeeded.
        if (0 != pkt->err) {
            ERROR_PKT_EXT("SXM-1356614",
                "Failed to parse multi AU fields (CARID: %u, TABLE: %u)",
                au->carid, au->table);
            break;
        }

        // Keep processing further.
        rc = APOGEE_E_AU_KEEP_PROCESSING;
    }};

    LEAVE_PKT("(%d) (CARID: %u, pktBuff: 0x%x, pktLength: %u)",
              rc, au->carid, au->pktbuff, au->pktLength);

    return rc;
}

/*******************************************************************************
 *
 * Function    :  ProcessPredictiveToAUCount
 *
 * Description :  This function processes the AU Group Header for a Predictive SDTP.
 *
 * Parameters  :
 *          1  :  pkt - Pointer to a raw data packet received.
 *          2  :  au - Pointer to an AU being built from data in the pkt.
 *
 * Returns     :  APOGEE_E_AU_STOP_PROCESSING - Some data was invalid, stop processing this AU.
 *             :  APOGEE_E_AU_KEEP_PROCESSING - Data valid, continue processing the AU.
 *
 * Note        :  
 *
 ********************************************************************************/
static int ProcessPredictiveToAUCount(SXMBitBuff *pkt, ApogeeAU *au) {
    int rc = APOGEE_E_AU_STOP_PROCESSING;
    uint i;

    ENTER_PKT("CARID: %u, pktBuff: 0x%x, pktLength: %u",
              au->carid, au->pktbuff, au->pktLength);

    switch (0) { default: {

        // Get the table number.  We guaranteed the bits are present prior to this.
        NEXT_TO(ushort, au->table, APOGEE_AU_TABLE_ID_SIZE);

        // Validate the table.
        if ((au->table == 0) || (au->table > SXM_APOGEE_MAX_TABLE_COUNT)) {
            ERROR_PKT_EXT("SXM-1333620",
                 "Invalid table number (CARID: %u, TABLE: %u, Max: %d)",
                 au->carid, au->table, SXM_APOGEE_MAX_TABLE_COUNT);
            break;
        }

        // Check the crc.
        if (sxm_crc32_check(au->pktbuff, au->pktLength, &au->crc) == 0) {
            WARN_PKT_EXT("SXM-1333674",
                "CRC check failed (AU CRC: 0x%x, CARID: %u, TABLE: %u)",
                au->crc, au->carid, au->table);
            break;
        }

        NEXT_TO(ushort, au->sequence, APOGEE_AU_SEQUENCE_SIZE);

        // Get the request bit this packet maps to.
        if (au->sequence >= ARRAY_SIZE(sequenceRequestMap)) {
            ERROR_PKT_EXT("SXM-1333622",
                      "Unsupported SEQUENCE (%u) (CARID: %u, TABLE: %u)",
                      au->sequence, au->carid, au->table);
            break;
        }
        au->reqBit = sequenceRequestMap[au->sequence];
        au->auSaveIdx = sequenceAuSaveIdxMap[au->sequence];

        // Cull based on interest.
        LOCK(service->colMutex);
        i = service->currentMask.tableInfo[au->table] & au->reqBit;
        UNLOCK(service->colMutex);

        if (0 == i) {
            break;
        }

        NEXT_TO_ADD(ushort, au->pcount, APOGEE_AU_PCOUNT_SIZE, 1);
        for (i = 0; i < au->pcount; ++i) {
            NEXT_TO(ushort, au->poffset[i], APOGEE_AU_POFFSET_SIZE);
        }

        // Get multi au params.
        au->fctsize = (ushort)FLAG();
        if (au->fctsize) {
            NEXT_TO_ADD(ushort, au->ctsize, APOGEE_AU_CTSIZE_SIZE, 1);
            NEXT_TO_ADD(ushort, au->autot, (uint)au->ctsize, 1);
            NEXT_TO(ushort, au->auct, (uint)au->ctsize);

            // Check the range of AUTOT and AUCT (Bug SXE-6758)
            if ((au->auct >= APOGEE_AU_MAX_MULTI_GATHER_CNT) || (au->autot > APOGEE_AU_MAX_MULTI_GATHER_CNT) || (au->auct >= au->autot)) {
                ERROR_PKT("Unsupported AUTOT (%u) or AUCNT (%u) (CARID: %u, table: %u)",
                    au->autot, au->auct, au->carid, au->table);
                break;
            }
        } else {
            au->ctsize = 0;
            au->autot = 1;
            au->auct = 0;
        }

        // See if we succeeded.
        if (0 != pkt->err) {
            ERROR_PKT_EXT("SXM-1356626",
                "Failed to parse  multi AU fields (CARID: %u, TABLE: %u)",
                au->carid, au->table);
            break;
        }

        // Keep processing further.
        rc = APOGEE_E_AU_KEEP_PROCESSING;
    }};

    LEAVE_PKT("(%d) (CARID: %u, pktBuff: 0x%x, pktLength: %u)",
              rc, au->carid, au->pktbuff, au->pktLength);

    return rc;
}

/*******************************************************************************
 *
 * Function    :  ParseBsaDirectory
 *
 * Description :  This function processes the AU Header for Lane Speed and Flow SDTPs.
 *
 * Parameters  :
 *          1  :  pkt - Pointer to a raw data packet received.
 *          2  :  au - Pointer to an AU being built from data in the pkt.
 *
 * Returns     :  APOGEE_E_AU_STOP_PROCESSING - Some data was invalid, stop processing this AU.
 *             :  APOGEE_E_AU_KEEP_PROCESSING - Data valid, continue processing the AU.
 *
 * Note        :  
 *
 ********************************************************************************/
static int ParseBsaDirectory(SXMBitBuff *pkt, ApogeeAU *au) {
    uint i;
    LocationTable *table = (LocationTable*)sxm_tfile_root(service->dbfile);

    if (table == NULL) {
        ERROR_PKT("Failed to load table root");
        return APOGEE_E_AU_STOP_PROCESSING;
    }

    // We must get and validate the count by itself since we loop over count in an array.
    NEXT_TO_ADD(uint, service->bsaDirCount, APOGEE_AU_BSACOUNT_SIZE, 1);
    if (0 != pkt->err) {
        ERROR_PKT_EXT("SXM-1331190",
            "Failed to parse bsaDir COUNT (CARID: %u, AU %u/%u, TABLE: %u)",
            au->carid, au->auct, au->autot, au->table);
        return APOGEE_E_AU_STOP_PROCESSING;
    }

    if ((service->bsaDirCount > table[au->table].count) ||
        (service->bsaDirCount > SXM_APOGEE_MAX_TABLE_BSA_COUNT)) {
        ERROR_PKT_EXT("SXM-1331190",
            "Invalid bsaDir COUNT "
            "(CARID: %u, AU %u/%u, TABLE: %u, COUNT: %u, Max: %u)",
            au->carid, au->auct, au->autot, au->table,
            service->bsaDirCount, table[au->table].count);
        return APOGEE_E_AU_STOP_PROCESSING;
    }

    for (i = 0; i < service->bsaDirCount; i++) {
        NEXT_TO(ushort, service->bsaDir[i].index, APOGEE_AU_BSABID_SIZE);
        NEXT_TO(ushort, service->bsaDir[i].offset, APOGEE_AU_BSAOFFSET_SIZE);
        NEXT_TO(ushort, service->bsaDir[i].sig, APOGEE_AU_BSASIG_SIZE);
    }
    service->bsaDir[i].offset = (ushort)au->bsaDataEnd;

    if (0 != pkt->err) {
        ERROR_PKT_EXT("SXM-1356614",
            "Failed to parse bsaDir "
            "(CARID: %u, AU %u/%u, TABLE: %u, COUNT: %u)",
            au->carid, au->auct, au->autot, au->table, service->bsaDirCount);
        return APOGEE_E_AU_STOP_PROCESSING;
    }

    return APOGEE_E_AU_KEEP_PROCESSING;
}

/*******************************************************************************
 *
 * Function    :  lockedProcessBsaDir
 *
 * Description :  This function processes BSAs for a given AU.
 *
 * Parameters  :
 *          1  :  pkt - Pointer to a raw data packet received.
 *          2  :  au - Pointer to an AU being built from data in the pkt.
 *          3  :  col - Pointer to the Collection Table for this AU.
 *
 * Returns     :  
 *
 * Note        :  
 *
 ********************************************************************************/
static void lockedProcessBsaDir(SXMBitBuff *pkt, ApogeeAU *au, TableCollection *col) {
    uint i, j, k;
    SXMSXeTime_t timeStamp;
    int size;
    ushort bsaref;
    BsaDirEntry *e;
    AUSave *auSave;

    ENTER_PKT("(%u, %u) pktBuff=0x%x pktLength=%u pkt=%p", au->carid, au->table, au->pktbuff, au->pktLength, pkt);

    timeStamp = sxm_sxe_time_now();

    // Process the bsas and save them if required.  We record change/interest in the directory entry and do a second pass
    // to notify change.  Notification involves looping over all bsarefs of all requests.
    DEBUG_PKT("(%u, %u) BSA Dir: cnt=%u ts=%u", au->carid, au->table, service->bsaDirCount, (uint)timeStamp);
    for (i = 0; i < service->bsaDirCount; i++) {
        e = &service->bsaDir[i];
        e->change = -1; // -1 one means we will ignore this entry

        DEBUG_PKT("(%u, %u) Entry[%d]: index=%u offset=%u sig=%u",
            au->carid, au->table, i, e->index, e->offset, e->sig);

        // Does this (table,bsa) pair have interest in the type of data.
        if (0 == (service->currentMask.map[au->table][e->index] & au->reqBit)) {
            DEBUG_PKT("(%u, %u) No interest: entry=%u index=%u", au->carid, au->table, i, e->index);
            continue;
        }

        // We map 0 -> 0xffff so in the data store a 0 sig indicates data not present.  We increase the chance of missing
        // change slightly.
        if (e->sig == 0)
            e->sig = (ushort)-1;

        auSave = &col->bsa[e->index].aus[au->auSaveIdx];

        // Refresh
        if (auSave->sig == e->sig) {
            e->change = 0;
            DEBUG_PKT("(%u, %u) Refresh: entry=%u index=%u sig=%u",
                      au->carid, au->table, i, e->index, e->sig);
            auSave->timeStamp = timeStamp;
            continue;
        }

        // Cannot update someone is using data for extraction.
        if (auSave->useCount) {
            DEBUG_PKT("(%u, %u) Bsa data in use. Update skipped: useCount=%u entry=%u index=%u start=%u end=%u pktLength=%u",
                  au->carid, au->table, auSave->useCount, i, e->index, e->offset, service->bsaDir[i+1].offset, au->pktLength);
            continue;
        }

        // Validate size.
        size = service->bsaDir[i+1].offset - e->offset;
        if (size <= 0) {
            ERROR_PKT_EXT("SXM-1356614",
                "(%u, %u) invalid bsadir size: entry=%u index=%u size=%u, start=%u end=%u pktLength=%u",
                au->carid, au->table, i, e->index, size, e->offset, service->bsaDir[i+1].offset, au->pktLength);
            continue;
        }

        // Make sure the end is in bounds of the packet.
        if (service->bsaDir[i + 1].offset > (au->pktLength - CRC_BYTELEN)) {
            ERROR_PKT_EXT("SXM-1356614",
                "(%u, %u) out of bounds bsadir offset: entry=%u index=%u start=%u end=%u pktLength=%u",
                au->carid, au->table, i, e->index, e->offset, service->bsaDir[i+1].offset, au->pktLength);
            continue;
        }

        // Our current au storage is too small free it so we reallocate it.
        if (NULL != auSave->packet) {
            if (sxm_mempool_get_memloc_size(service->auHeap, auSave->packetLoc) < (uint)size) {
                DEBUG_PKT("(%u, %u) new auSave size: entry=%u index=%u oldLen=%u newlen=%d memLocCnt=%u bsize=%u",
                           au->carid, au->table, i, e->index, auSave->packetLen, 
                           size, auSave->packetLoc.count, sxm_mempool_get_bsize(service->auHeap));
                sxm_mempool_free(service->auHeap, &auSave->packetLoc);
                auSave->packet = NULL;
                auSave->packetLen = 0;
            }
        }
        // We need storage for the au data.
        if (NULL == auSave->packet) {
            auSave->packet = (byte*)sxm_mempool_alloc(service->auHeap, (size_t)size, &auSave->packetLoc);
            if (NULL == auSave->packet) {
                ERROR_PKT("(%u, %u) packet alloc failed: entry=%u index=%u byteCount=%d",
                          au->carid, au->table, i, e->index, size);
                continue;
            }
        }

        DEBUG_PKT("(%u, %u) Change: entry=%u index=%u oldsig=%u newsig=%u size=%d",
              au->carid, au->table, i, e->index, auSave->sig, e->sig, size);
        DUMPB_PKT(auSave->packet, auSave->packetLen);

        memcpy(auSave->packet, au->copy+e->offset, (size_t)size);
        auSave->packetLen = (ushort)size;
        auSave->sig = e->sig;
        auSave->timeStamp = timeStamp;
        e->change = 1;
    }

    // TODO?:  Evaluate if this is worth optimizing.  We can make a per bsa bitfield indicating which
    // requests have interest in a bsa.  The memory cost is dependent on the number of requests we
    // decide to support.  The bitfield would be per data set map entry(max_table_count*max_bsa_per_table)(36*64).
    // We keep a new and old map so maybe x2.
    for (i = 0; i < ARRAY_SIZE(service->request); ++i) {
        if (service->request[i].provisioned) {
            if (service->request[i].userTypes & au->reqBit) {
                for (j = 0; j < service->bsaDirCount; ++j) {
                    if (service->bsaDir[j].change != -1) {

                        // Only report predictive change if we have all needed data sets collected.
                        if(au->reqBit & SXM_APOGEE_REQ_PREDICTIVE){
                            if(au->reqBit & SXM_APOGEE_REQ_P1){
                                size = col->bsa[service->bsaDir[j].index].aus[SAVE_IDX_FLOW].packet &&
                                       col->bsa[service->bsaDir[j].index].aus[SAVE_IDX_P1].packet;
                            } else if (au->reqBit & SXM_APOGEE_REQ_P2){
                                size =  col->bsa[service->bsaDir[j].index].aus[SAVE_IDX_FLOW].packet &&
                                        col->bsa[service->bsaDir[j].index].aus[SAVE_IDX_P1].packet &&
                                        col->bsa[service->bsaDir[j].index].aus[SAVE_IDX_P2].packet;
                            } else if (au->reqBit & SXM_APOGEE_REQ_P3){
                                size =  col->bsa[service->bsaDir[j].index].aus[SAVE_IDX_FLOW].packet &&
                                        col->bsa[service->bsaDir[j].index].aus[SAVE_IDX_P1].packet &&
                                        col->bsa[service->bsaDir[j].index].aus[SAVE_IDX_P2].packet &&
                                        col->bsa[service->bsaDir[j].index].aus[SAVE_IDX_P3].packet;
                            } else if (au->reqBit & SXM_APOGEE_REQ_P4){
                                size =  col->bsa[service->bsaDir[j].index].aus[SAVE_IDX_FLOW].packet &&
                                        col->bsa[service->bsaDir[j].index].aus[SAVE_IDX_P1].packet &&
                                        col->bsa[service->bsaDir[j].index].aus[SAVE_IDX_P2].packet &&
                                        col->bsa[service->bsaDir[j].index].aus[SAVE_IDX_P3].packet &&
                                        col->bsa[service->bsaDir[j].index].aus[SAVE_IDX_P4].packet;
                            } else{
                                size = 0;
                            }

                            if(0 == size){
                                DEBUG_PKT("(%u,%u) Flow Data: rt=%u p1=%u p2=%u p3=%u p4=%u",
                                        au->carid,
                                        au->table,
                                        col->bsa[service->bsaDir[j].index].aus[SAVE_IDX_FLOW].packet,
                                        col->bsa[service->bsaDir[j].index].aus[SAVE_IDX_P1].packet,
                                        col->bsa[service->bsaDir[j].index].aus[SAVE_IDX_P2].packet,
                                        col->bsa[service->bsaDir[j].index].aus[SAVE_IDX_P3].packet,
                                        col->bsa[service->bsaDir[j].index].aus[SAVE_IDX_P4].packet);
                                continue;
                            }
                        }

                        bsaref = (ushort)BSAREF(au->table, service->bsaDir[j].index);
                        for (k = 0; k < service->request[i].req.bsac; k++) {
                            if (service->request[i].req.bsaref[k] == bsaref) {
                                service->request[i].notifyCallback((ptr)(&service->request[i]), au->reqBit, bsaref, 
                                                                    service->bsaDir[j].change, 
                                                                    service->request[i].userData);
                                break;
                            }
                        }
                    }
                }
            }
        }
    }

    LEAVE_PKT("");
}

/*******************************************************************************
 *
 * Function    :  sxm_apogee_helper_freeGather
 *
 * Description :  This function resets the links for packets from multipacket AU's
 *                when no longer needed.
 *
 * Parameters  :
 *          1  :  item - Pointer to a structure for gathering multi-AU packets.
 *
 * Returns     :  
 *
 * Note        :  This is called for situations such as a lost AU to clean up memory.
 *
 ********************************************************************************/
void sxm_apogee_helper_freeGather(MultiAuGather *item) {
    int i;

    for(i = 0; i < item->packetTot; i++) {
        item->packets[i]->link = service->auPacketRoot;
        service->auPacketRoot = item->packets[i];
    }
    
    item->link = service->auGatherFreeRoot;
    service->auGatherFreeRoot = item;
}

/*******************************************************************************
 *
 * Function    :  PurgeOldGathers
 *
 * Description :  This function scans the Gather Multi-AU items and removes old ones.
 *
 * Parameters  :
 *
 * Returns     :  
 *
 * Note        :  Any Gathers older than MULTI_AU_GATHER_AGE_OUT_INTERVAL can be 
 *             :  eliminated.
 *
 ********************************************************************************/
static void PurgeOldGathers(void) {
    MultiAuGather *item;
    MultiAuGather *next;
    MultiAuGather *keep = NULL;
    SXMSXeTime_t checkTime;

    checkTime = sxm_sxe_time_now() - MULTI_AU_GATHER_AGE_OUT_INTERVAL;
    item = service->auGatherActiveRoot;
    while(item) {
        next = item->link;
        if(item->timeStamp < checkTime)
            sxm_apogee_helper_freeGather(item);
        else {
            item->link = keep;
            keep = item;
        }
        item = next;
    }
    service->auGatherActiveRoot = keep;
}

/*******************************************************************************
 *
 * Function    :  lockedHandleMultiAuPacket
 *
 * Description :  This function processes a generic MultiAU packet.
 *
 * Parameters  :
 *          1  :  pkt - Pointer to a raw data packet received.
 *          2  :  au - Pointer to an AU being built from data in the pkt.
 *
 * Returns     :  APOGEE_E_AU_STOP_PROCESSING - Packet invalid or incomplete.
 *             :  APOGEE_E_AU_KEEP_PROCESSING - Packet completed.
 *
 * Note        :  Real-Time Flow, Construction/Incident, and Predictive messages
 *             :  all use this function.
 *
 ********************************************************************************/
static int lockedHandleMultiAuPacket(SXMBitBuff *pkt, ApogeeAU *au) {
    MultiAuGather *item;
    MultiAuGather *next;
    MultiAuGather *gather = NULL;
    MultiAuGather *keep = NULL;
    MultiAuPacket *packet;
    int count, i, ok;
    byte *copy;

    // Find an active gather if there is one.  It is removed from the active list.
    item = service->auGatherActiveRoot;
    while(item) {
        next = item->link;

        ok = (item->table == au->table) && (item->carid == au->carid);
        if (0 == au->isCiMsg) {
            ok &= (int)(item->bsa == service->bsaDir[0].index);
        }

        if (0 != ok) {
            gather = item;
        } else {
            item->link = keep;
            keep = item;
        }
        item = next;
    }
    service->auGatherActiveRoot = keep;

    if (NULL != gather) {
        if (gather->packetTot != au->autot) {
            // Total au count changed: drop.
            DEBUG_PKT("Total AU count changed (%u != %u). "
                      "Drop processing (AU %u/%u, CARID: %u, TABLE: %u).",
                      gather->packetTot, au->autot, au->auct, au->autot,
                      au->carid, au->table);

            sxm_apogee_helper_freeGather(gather);
            goto StartGatherLabel;
        }

        ok = (au->isCiMsg) ? au->auid : service->bsaDir[0].sig;
        if (gather->sig != ok) {
            // sig changed: drop.
            DEBUG_PKT("AU SIG changed (%u != %u). "
                "Drop processing (AU %u/%u, CARID: %u, TABLE: %u).",
                gather->sig, ok, au->auct, au->autot, au->carid, au->table);

            sxm_apogee_helper_freeGather(gather);
            goto StartGatherLabel;
        }

        if (0 == (gather->packetHaveMask & (1<<au->auct))) {
            ALIGN();

            // First packet keep beginning headers.
            if (au->auct == 0) {
                count = (int)au->pktLength - APOGEE_AU_CHECKSUM_SIZE;
                copy = au->pktbuff;

                if (0 == au->isCiMsg) {
                    // record the bsa dir
                    gather->bsaDirCount = service->bsaDirCount;
                    memcpy(gather->bsaDir, service->bsaDir, sizeof(gather->bsaDir[0])*gather->bsaDirCount);
                }
                gather->startOffset = (ushort)(pkt->b - au->pktbuff);
            } else {
                count = (int)au->pktLength - APOGEE_AU_CHECKSUM_SIZE - (int)(pkt->b - au->pktbuff);
                copy = pkt->b;
            }

            if (count >= 0) {
                memcpy(gather->packets[au->auct]->b, copy, (size_t)count);
                gather->packets[au->auct]->count = (uint)count;
                gather->packetHaveMask = (ushort)(gather->packetHaveMask | 1<<au->auct);
                gather->timeStamp = sxm_sxe_time_now();
            } else {
                // Bogus size packet: drop.
                WARN_PKT_EXT("SXM-1356614", "Bogus size (%d). "
                    "Drop processing (AU %u/%u, CARID: %u, TABLE: %u).",
                    count, au->auct, au->autot, au->carid, au->table);

                sxm_apogee_helper_freeGather(gather);
                goto StartGatherLabel;
            }
        }

        // Gather complete.
        if ((gather->packetHaveMask & gather->packetNeedMask) == gather->packetNeedMask) {
            // Assemble new packet.
            count = 0;
            for (i = 0; i < gather->packetTot; i++) {
                memcpy(&service->assembleBuffer[count], gather->packets[i]->b, gather->packets[i]->count);
                count += (int)gather->packets[i]->count;
            }

            // Add the crc back into the packet size.  Bsa processing range checks using packetSize - 4.
            count += APOGEE_AU_CHECKSUM_SIZE;

            // Set up the passed in au object
            au->pktLength = (uint)count;
            au->pktbuff = service->assembleBuffer;
            au->copy = au->pktbuff;
            // These should still be correct.
            //au->auct;
            //au->autot;
            //au->carid;
            //au->table;

            // Make bsa directory the same as the first packet of the group.
            if (0 == au->isCiMsg) {
                au->bsaDataEnd = au->pktLength - APOGEE_AU_CHECKSUM_SIZE;
                memcpy(service->bsaDir, gather->bsaDir, sizeof(gather->bsaDir[0])*gather->bsaDirCount);
                service->bsaDirCount = gather->bsaDirCount;
                service->bsaDir[service->bsaDirCount].offset = (ushort)au->bsaDataEnd;  // make offset of the artificial entry the end of packet data.
            }
            // Set up the passed in parser to use the assembled buffer.
            sxm_bitbuff_setup(pkt, service->assembleBuffer, au->pktLength);
            // number of bytes to skip * 8 as this MACRO reads x number of bits
            SKIP((uint)gather->startOffset * SXM_ARCH_BITS_IN_BYTE);

            // Drop the gather we are done with it.
            sxm_apogee_helper_freeGather(gather);
            return APOGEE_E_AU_KEEP_PROCESSING;
        }

        // Move the gather back to the active list.  We need more au data to complete.
        gather->link = service->auGatherActiveRoot;
        service->auGatherActiveRoot = gather;

        return APOGEE_E_AU_STOP_PROCESSING;
    }

StartGatherLabel:
    // We need a gather object.
    gather = service->auGatherFreeRoot;
    if (NULL == gather) {
        PurgeOldGathers();
        gather = service->auGatherFreeRoot;
        if (NULL == gather) {
            ERROR_PKT("Unable to use gather object");
            return APOGEE_E_AU_STOP_PROCESSING;
        }
    }

    // Make sure we have enough packets for the entire gather.
    packet = service->auPacketRoot;
    count = 0;
    while (NULL != packet) {
        count++;
        if (count == (int)au->autot)
            break;
        packet = packet->link;
    }

    if (count != (int)au->autot) {
        ERROR_PKT("Not enough packets for entire gather (%d != %u)",
                 count, au->autot);
        return APOGEE_E_AU_STOP_PROCESSING;
    }

    // Provision the gather object.
    service->auGatherFreeRoot = gather->link;
    memset(gather, 0, sizeof(*gather));
    gather->table = au->table;
    gather->carid = au->carid;
    gather->packetTot = (byte)au->autot;

    if (0 != au->isCiMsg) {
        gather->sig = au->auid;
    } else {
        gather->bsa = service->bsaDir[0].index;
        gather->sig = service->bsaDir[0].sig;
    }

    gather->timeStamp = sxm_sxe_time_now();
    for (count = 0; count < (int)au->autot; count++) {
        gather->packetNeedMask = (ushort)(gather->packetNeedMask | 1<<count);
        gather->packets[count] = service->auPacketRoot;
        service->auPacketRoot = gather->packets[count]->link;
    }

    ALIGN();

    // First packet keep beginning headers.
    if (au->auct == 0) {
        count = (int)au->pktLength - APOGEE_AU_CHECKSUM_SIZE;
        copy = au->pktbuff;

        // record the bsa dir
        if (0 == au->isCiMsg) {
            gather->bsaDirCount = service->bsaDirCount;
            memcpy(gather->bsaDir, service->bsaDir, sizeof(gather->bsaDir[0])*gather->bsaDirCount);
        }
        gather->startOffset = (ushort)(pkt->b - au->pktbuff);
    } else {
        count = (int)(au->pktLength - APOGEE_AU_CHECKSUM_SIZE - (uint)(pkt->b - au->pktbuff));
        copy = pkt->b;
    }

    if (count >= 0) {
        memcpy(gather->packets[au->auct]->b, copy, (size_t)count);
        gather->packetHaveMask = (ushort)(1<<au->auct);
        gather->packets[au->auct]->count = (uint)count;
    } else {
        // Bogus sized packet: drop the gather.
        WARN_PKT_EXT("SXM-1356614", "Bogus size (%d). "
            "Drop processing (AU %u/%u, CARID: %u, TABLE: %u).",
            count, au->auct, au->autot, au->carid, au->table);

        sxm_apogee_helper_freeGather(gather);
        return APOGEE_E_AU_STOP_PROCESSING;
    }

    // Move the gather to the active list.
    gather->link = service->auGatherActiveRoot;
    service->auGatherActiveRoot = gather;

    DEBUG_PKT("Started processing (AU %u/%u, CARID: %u, TABLE: %u)",
              au->auct, au->autot, au->carid, au->table);

    return APOGEE_E_AU_STOP_PROCESSING;
}

/*******************************************************************************
 *
 * Function    :  HandleRtFlow
 *
 * Description :  This function processes a Real-Time Flow (Carousel 0) or Speed (Carousel 1) message.
 *
 * Parameters  :
 *          1  :  pkt - Pointer to a raw data packet received.
 *          2  :  au - Pointer to an AU being built from data in the pkt.
 *
 * Returns     :  
 *
 * Note        :  
 *
 ********************************************************************************/
static void HandleRtFlow(SXMBitBuff *pkt, ApogeeAU *au) {
    int keep;
    TableCollection *col;

    ENTER_PKT("CARID: %u, pktBuff: 0x%x, pktLength: %u",
              au->carid, au->pktbuff, au->pktLength);

    if (ProcessToAUCount(pkt, au) == APOGEE_E_AU_STOP_PROCESSING) {
        return;
    }

    DEBUG_PKT("Flow Packet (size: %u):", au->pktLength);
    DUMPB_PKT(au->pktbuff, au->pktLength);

    // Set the reference for parsed byte offsets: start of packet.
    au->copy = au->pktbuff;
    au->bsaDataEnd = au->pktLength - APOGEE_AU_CHECKSUM_SIZE;  // ends at the crc

    if (ParseBsaDirectory(pkt, au) == APOGEE_E_AU_STOP_PROCESSING) {
        return;
    }

    SXM_APOGEE_LOG_RTFLOW_AU(au->carid, au->auct, au->autot, au->table);

    if (au->autot > 1) {

        SXM_APOGEE_DPROTO_PRINT_BSADIR();

        // Only one bsa can be present for flow multi au packets.
        if (service->bsaDirCount != 1) {
            ERROR_PKT_EXT("SXM-1357155",
                "BsaDir COUNT (%u) != 1 for multi AU packets"
                " (CARID: %, AU %u/%u, TABLE: %u)",
                service->bsaDirCount, au->carid,
                au->auct, au->autot, au->table);
            return;
        }

        LOCK(service->colMutex);
        keep = lockedHandleMultiAuPacket(pkt, au);
        UNLOCK(service->colMutex);

        if (APOGEE_E_AU_STOP_PROCESSING == keep) {
            return;
        }

        DEBUG_PKT("Multi AU %u/%u (size: %u):",
                  au->auct, au->autot, au->pktLength);
        DUMPB_PKT(au->pktbuff, au->pktLength);
    }

    LOCK(service->colMutex);

    // Get the collection structure for the table. We do not keep the data set or request change locked through the
    // whole process prior to here.  We are locked here and ready to make change.  If we do not get a collection for this
    // table it was removed from when we first peeked at the data set for the quick cull decision.
    col = GetTableCollection(au->table);
    if (col != NULL) {
        lockedProcessBsaDir(pkt, au, col);

        EVENT_PKT("SAVED RT %s DATA (%u AU(s), CARID: %u, TABLE: %u, %u BSA(s))",
                  (SXM_APOGEE_REQ_FLOW == au->reqBit) ? "FLOW" : "RAMP",
                  au->autot, au->carid, au->table, service->bsaDirCount);
    }
    else {
        ERROR_PKT("Collection Not Found (CARID: %u, TABLE: %u)", au->carid, au->table);
    }

    UNLOCK(service->colMutex);

    LEAVE_PKT("CARID: %u, pktBuff: 0x%x, pktLength: %u",
              au->carid, au->pktbuff, au->pktLength);
}

/*******************************************************************************
 *
 * Function    :  HandleCI
 *
 * Description :  This function processes a Construction (Carousel 2 ) or Incident (Carousel 3) message.
 *
 * Parameters  :
 *          1  :  pkt - Pointer to a raw data packet received.
 *          2  :  au - Pointer to an AU being built from data in the pkt.
 *
 * Returns     :  
 *
 * Note        :  
 *
 ********************************************************************************/
static void HandleCI(SXMBitBuff *pkt, ApogeeAU *au) {
    int keep, bsaInUse, update;
    SXMSXeTime_t timeStamp;
    uint i;
    ushort sig;
    BsaDirEntry *e;
    AUSave *auSave;
    TableCollection *col;
    StringBuff *sbuff;

    ENTER_PKT("CARID: %u, pktBuff: 0x%x, pktLength: %u",
              au->carid, au->pktbuff, au->pktLength);

    au->isCiMsg = 1;
    if (ProcessToAUCount(pkt, au) == APOGEE_E_AU_STOP_PROCESSING) {
        return;
    }

    if (au->autot > 1) {
        DEBUG_PKT("Multi AU %u/%u (CARID: %u, TABLE: %u)",
                  au->auct, au->autot, au->carid, au->table);

        LOCK(service->colMutex);
        keep = lockedHandleMultiAuPacket(pkt, au);
        UNLOCK(service->colMutex);

        if (APOGEE_E_AU_STOP_PROCESSING == keep) {
            return;
        }

        DEBUG_PKT("Multi AU %u/%u (size: %u):",
                  au->auct, au->autot, au->pktLength);
        DUMPB_PKT(au->pktbuff, au->pktLength);
    }

    ALIGN();
    // Set the reference for parsed byte offsets
    au->copy = pkt->b;
    NEXT_TO(ushort, au->sbuffOffset, 16);
    NEXT_TO(ushort, au->sbuffLength, 16);
    au->bsaDataEnd = au->sbuffOffset;  // ends at the string table

    if (0 != pkt->err) {
        ERROR_PKT_EXT("SXM-1331996",
            "Failed to read string table offset or length"
            " (AU %u/%u, CARID: %u, TABLE: %u)",
            au->auct, au->autot, au->carid, au->table);
        return;
    }

    if (ParseBsaDirectory(pkt, au) == APOGEE_E_AU_STOP_PROCESSING) {
        return;
    }

    SXM_APOGEE_LOG_CI_AU(au->carid, au->auct, au->autot, au->table);

    DEBUG_PKT("CI Packet (size: %u):", au->pktLength);
    DUMPB_PKT(au->pktbuff, au->pktLength);

    DEBUG_PKT("(%u, %u) : sbuffOffset=%u sbuffLen=%u pktLen=%u",
        au->carid, au->table, au->sbuffOffset, au->sbuffLength, au->pktLength);
    SXM_APOGEE_DPROTO_PRINT_BSADIR();

    // Range check string buff location.
    if ((au->sbuffOffset + au->sbuffLength) > (int)(au->pktLength - CRC_BYTELEN)) {
        ERROR_PKT_EXT("SXM-1356618",
                  "Stringbuff params invalid: offset=%u len=%u pktLen=%u"
                  " (AU %u/%u, CARID: %u, TABLE: %u)",
                  au->sbuffOffset, au->sbuffLength, au->pktLength,
                  au->auct, au->autot, au->carid, au->table);
        return;
    }

    // Lock out everybody.
    LOCK(service->colMutex);
    switch (0) { default: {
        // Re check interest.
        if (0 == (service->currentMask.tableInfo[au->table] & au->reqBit)) {
            break;
        }

        // Get the collection structure for the table.
        // It should be here. We have been locked since the data set mask check above.
        col = GetTableCollection(au->table);
        if (col == NULL) {
            ERROR_PKT("(%u, %u) failed to get collection"
                      " when mask indicated its presence",
                      au->carid, au->table);
            break;
        }

        // See if any bsa we are interested in is in use and if there is update.
        bsaInUse = 0;
        update = 0;
        timeStamp = sxm_sxe_time_now();
        for (i = 0; i < service->bsaDirCount; ++i) {
            e = &service->bsaDir[i];
            if (service->currentMask.tableInfo[au->table] & au->reqBit) {
                auSave = &col->bsa[e->index].aus[au->auSaveIdx];
                if (e->sig == 0)
                    sig = (ushort)-1;
                else
                    sig = e->sig;
                if (auSave->sig != sig) {
                    if (auSave->useCount) {
                        bsaInUse = 1;
                        DEBUG_PKT("(%u, %u) BSA Inuse: update skipped useCount=%d bsaIndex=%u",
                                 au->carid, au->table,auSave->useCount, e->index);
                    }
                    DEBUG_PKT("(%u, %u) BSA Update: bsaIndex=%u oldSig=%u newSig=%u ts=%u",
                          au->carid, au->table, e->index, auSave->sig, sig, (uint)timeStamp);
                    update++;
                } else {
                    auSave->timeStamp = timeStamp;
                    DEBUG_PKT("(%u, %u) BSA Refresh: bsaIndex=%u oldSig=%u newSig=%u ts=%u",
                          au->carid, au->table, e->index, auSave->sig, sig, (uint)timeStamp);
                }
            } else {
                DEBUG_PKT("(%u, %u) BSA No Interest: bsaIndex=%u ts=%u",
                          au->carid, au->table, e->index, (uint)timeStamp);
            }
        }

        DEBUG_PKT("(%u, %u) Update state: update=%d bsaInUse=%d ts=%u",
              au->carid, au->table, update, bsaInUse, timeStamp );

        if ((0 == update) || (0 != bsaInUse)) {
            break;
        }

        sbuff = &col->strings[au->sbuffIdx];

        // We are going to update see if we need to resize.
        if (NULL != sbuff->packed) {
            if (sxm_mempool_get_memloc_size(service->auHeap, sbuff->packedLoc) < au->sbuffLength) {
                DEBUG_PKT("(%u, %u) SBUFF old alloc too small: oldAlloc=%u newsize%u",
                      au->carid, au->table, sxm_mempool_get_memloc_size(service->auHeap, sbuff->packedLoc), au->sbuffLength);
                sxm_apogee_helper_FreeStringBuff(sbuff);
            }
        }

        // Drop any expanded buffer we will make a new one during extract.
        if (0 != sbuff->expanded) {
            sxm_mempool_free(service->auHeap, &sbuff->expandedLoc);
            sbuff->expanded = NULL;
            sbuff->expandedLen = 0;
        }

        // Get a block of data for the string buffer if needed.
        if (NULL == sbuff->packed) {
            DEBUG_PKT("(%u, %u) SBUFF new alloc: size%u", au->carid, au->table, au->sbuffLength);
            sbuff->packed = (byte*)sxm_mempool_alloc(service->auHeap, au->sbuffLength, &sbuff->packedLoc);
            if (NULL == sbuff->packed) {
                PLOG_PKT("(%u, %u) SBUFF packed alloc failed: byteCount=%u",
                         au->carid, au->table, au->sbuffLength);
                break;
            }
        }

        memcpy(sbuff->packed, au->copy + au->sbuffOffset, au->sbuffLength);
        sbuff->packedLen = au->sbuffLength;

        lockedProcessBsaDir(pkt, au, col);

        EVENT_PKT("SAVED %s DATA (%u AU(s), CARID: %u, TABLE: %u, %u BSA(s))",
            (SXM_APOGEE_REQ_INCIDENT == au->reqBit) ? "INCIDENT" : "CONSTRUCTION",
            au->autot, au->carid, au->table, service->bsaDirCount);
    }};

    UNLOCK(service->colMutex);

    LEAVE_PKT("CARID: %u, pktBuff: 0x%x, pktLength: %u",
              au->carid, au->pktbuff, au->pktLength);
}

/*******************************************************************************
 *
 * Function    :  HandlePredictive
 *
 * Description :  This function processes a Predictive (Carousel 4) message.
 *
 * Parameters  :
 *          1  :  pkt - Pointer to a raw data packet received.
 *          2  :  au - Pointer to an AU being built from data in the pkt.
 *
 * Returns     :  
 *
 * Note        :  
 *
 ********************************************************************************/
static void HandlePredictive(SXMBitBuff *pkt, ApogeeAU *au) {
    int keep;
    uint i, copyOffset;
    TableCollection *col;

    ENTER_PKT("CARID: %u, pktBuff: 0x%x, pktLength: %u",
              au->carid, au->pktbuff, au->pktLength);

    if (ProcessPredictiveToAUCount(pkt, au) == APOGEE_E_AU_STOP_PROCESSING) {
        return;
    }

    ALIGN();

    DEBUG_PKT("Packet (size: %u):", au->pktLength);
    DUMPB_PKT(au->pktbuff, au->pktLength);

    // Initialize the reference for parsed byte offsets: start of packet.  Multi au could change so
    // offset is accounted for after multi au.
    au->copy = au->pktbuff;
    au->bsaDataEnd = au->pktLength - CRC_BYTELEN;  // ends at the crc
    copyOffset = (uint)(pkt->b - au->pktbuff);

    if (ParseBsaDirectory(pkt, au) == APOGEE_E_AU_STOP_PROCESSING) {
        return;
    }

    SXM_APOGEE_LOG_PREDICTIVE_AU(au->carid, au->auct, au->autot, au->table, au->sequence);

    if (au->autot > 1) {

        SXM_APOGEE_DPROTO_PRINT_BSADIR();

        // Only one bsa can be present for flow multi au packets.
        if (service->bsaDirCount != 1) {
            ERROR_PKT_EXT("SXM-1357155",
                "BsaDir COUNT (%u) != 1 for multi AU packets"
                " (CARID: %, AU %u/%u, TABLE: %u)",
                service->bsaDirCount, au->carid,
                au->auct, au->autot, au->table);
            return;
        }

        LOCK(service->colMutex);
        keep = lockedHandleMultiAuPacket(pkt, au);
        UNLOCK(service->colMutex);

        if (APOGEE_E_AU_STOP_PROCESSING == keep) {
            return;
        }

        DEBUG_PKT("Multi AU %u/%u (size: %u):",
            au->auct, au->autot, au->pktLength);
        DUMPB_PKT(au->pktbuff, au->pktLength);
    }

    // Set the reference for copying bsa data.
    au->copy = au->pktbuff + copyOffset;
    au->bsaDataEnd -= copyOffset;

    LOCK(service->colMutex);

    // Get the collection structure for the table.  We do not keep the data set or request change locked through the
    // whole process prior to here.  We are locked here and ready to make change.  If we do not get a collection for this
    // table it was removed from when we first peeked at the data set for the quick cull decision.
    col = GetTableCollection(au->table);
    if (col != NULL) {
        lockedProcessBsaDir(pkt, au, col);

        service->predCount = MIN(ARRAY_SIZE(service->predOffset), au->pcount);
        for (i = 0; i < service->predCount; i++) {
            service->predOffset[i] = au->poffset[i];
        }
        service->predTimeStamp = sxm_time_now();

        EVENT_PKT("SAVED PREDICTIVE (P%u) DATA (%u AU(s), CARID: %u, TABLE: %u, %u BSA(s))",
                  au->sequence + 1, au->autot, au->carid, au->table, service->bsaDirCount);
    }
    else {
        ERROR_PKT("Collection Not Found (CARID: %u, TABLE: %u", au->carid, au->table);
    }

    UNLOCK(service->colMutex);

    LEAVE_PKT("CARID: %u, pktBuff: 0x%x, pktLength: %u",
              au->carid, au->pktbuff, au->pktLength);

    return;
}

/*******************************************************************************
 *
 * Function    :  HandleForecast
 *
 * Description :  This function processes a Forecast (Carousel 5) message.
 *
 * Parameters  :
 *          1  :  pkt - Pointer to a raw data packet received.
 *          2  :  au - Pointer to an AU being built from data in the pkt.
 *
 * Returns     :  
 *
 * Note        : 
 *
 ********************************************************************************/
static void HandleForecast(SXMBitBuff *pkt, ApogeeAU *au)  {
#if (SXM_USE_APOGEE_FULL == 1)
    TableCollection *col;

    ENTER_PKT("CARID: %u, pktBuff: 0x%x, pktLength: %u",
              au->carid, au->pktbuff, au->pktLength);

    // Get the table number.  We guaranteed the bits are present prior to this.
    NEXT_TO(ushort, au->table, APOGEE_AU_TABLE_ID_SIZE);

    // Validate the table.
    if ((au->table == 0) || (au->table > SXM_APOGEE_MAX_TABLE_COUNT)) {
        ERROR_PKT_EXT("SXM-1333689",
            "Invalid table number (CARID: %u, TABLE: %u, Max: %d)",
            au->carid, au->table, SXM_APOGEE_MAX_TABLE_COUNT);
        return;
    }

    // Check the crc.
    if (sxm_crc32_check(au->pktbuff, au->pktLength, &au->crc) == 0) {
        WARN_PKT_EXT("SXM-1333702",
            "CRC check failed. AU CRC: 0x%x, CARID: %u, TABLE: %u",
            au->crc, au->carid, au->table);
        return;
    }

    NEXT_TO(ushort, au->fc_offset, APOGEE_AU_FC_OFFSET_SIZE);
    NEXT_TO(ushort, au->fc_delta, APOGEE_AU_FC_DELTA_SIZE);
    NEXT_TO(ushort, au->fc_fcount, APOGEE_AU_FC_FCOUNT_SIZE);

    ALIGN();

    if (0 != pkt->err) {
        ERROR_PKT_EXT("SXM-1333694",
            "Failed to read OFFSET, DELTA or FCOUNT (CARID: %u, TABLE: %u)",
            au->carid, au->table);
        return;
    }

    // Set the reference for parsed byte offsets: start of packet.
    au->copy = au->pktbuff;
    au->bsaDataEnd = au->pktLength - APOGEE_AU_CHECKSUM_SIZE;  // ends at the crc

    au->auct = 0;
    au->autot = 1;

    if (ParseBsaDirectory(pkt, au) == APOGEE_E_AU_STOP_PROCESSING) {
        return;
    }

    SXM_APOGEE_LOG_FORECAST_AU(au->carid, au->table);

    DEBUG_PKT("Forecast Packet (size: %u):", au->pktLength);
    DUMPB_PKT(au->pktbuff, au->pktLength);
    DEBUG_PKT("(%u, %u): sbuffOffset=%u sbuffLen=%u pktLen=%u",
              au->carid, au->table, au->sbuffOffset, au->sbuffLength, au->pktLength);
    SXM_APOGEE_DPROTO_PRINT_BSADIR();

    LOCK(service->colMutex);

    // Get the collection structure for the table.  We do not keep the data set or request change locked through the
    // whole process prior to here.  We are locked here and ready to make change.  If we do not get a collection for this
    // table it was removed from when we first peeked at the data set for the quick cull decision.
    col = GetTableCollection(au->table);
    if  (col != NULL) {
        lockedProcessBsaDir(pkt, au, col);

        col->fcount = au->fc_fcount;
        service->forecastCount = au->fc_fcount;
        service->forecastDelta = au->fc_delta;
        service->forecastTimeStamp = sxm_time_now();
        service->forecastOffset = au->fc_offset;

        EVENT_PKT("SAVED FORECAST DATA (%u AU(s), CARID: %u, TABLE: %u, FCOUNT: %u, %u BSA(s))",
                  au->autot, au->carid, au->table, au->fc_fcount, service->bsaDirCount);
    }
    else {
        ERROR_PKT("Collection Not Found (CARID: %u, TABLE: %u", au->carid, au->table);
    }

    UNLOCK(service->colMutex);

    LEAVE_PKT("CARID: %u, pktBuff: 0x%x, pktLength: %u",
              au->carid, au->pktbuff, au->pktLength);
#else
    UNUSED_VAR(pkt);
    UNUSED_VAR(au);
#endif
}

/*******************************************************************************
 *
 * Function    :  HandleMetadata
 *
 * Description :  This function processes a Carousel 6 RFD Metadata message.
 *
 * Parameters  :
 *          1  :  pkt - Pointer to a raw data packet received.
 *          2  :  au - Pointer to an AU being built from data in the pkt.
 *
 * Returns     :  
 *
 * Note        :
 *
 ********************************************************************************/
static void HandleMetadata(SXMBitBuff *pkt, ApogeeAU *au) {
    SXMRfdMetadata rfd;
    BOOL bIsProcessing, bIsCollecting;

    ENTER_PKT("");

    // Check the CRC before doing anything
    if (sxm_crc32_check(au->pktbuff, au->pktLength, &au->crc) == 0)
    {
        WARN_PKT_EXT("SXM-1390767",
            "Metadata CRC check failed (AU CRC: 0x%x, CARID: %u)",
            au->crc, au->carid);
    }
    else
    {
        // parse RFD
        if (sxm_rfd_parse(pkt, &rfd) != 0)
        {
            ERROR_PKT_EXT("SXM-1390748", "Failed to parse RFD Metadata");
        }
        else
        {
            enum APOGEE_UPDATETYPES uType;
            uint cur_version = 0, upd_version;
            int rc;
            BOOL collectRFD;

            // Determine update type from filename
            switch (rfd.name[0])
            {
                case 'R':
                    uType = APOGEE_UPDATETYPE_RAMP;
                    sxm_apogee_sxmramps_version(&cur_version);
                    break;
#if (SXM_USE_APOGEE_FULL == 1)
                case 'P':
                    uType = APOGEE_UPDATETYPE_PATTERN;
                    sxm_apogee_patterns_version(&cur_version);
                    break;
#endif
                default:
                    uType = NUM_APOGEE_UPDATETYPES;
                    break;
            }

            SXM_APOGEE_LOG_METADATA_AU(rfd.carid, &rfd.name[0], uType);

            upd_version = (uint)atoi(rfd.name + 1);
            collectRFD = (upd_version == (cur_version + 1)) ? TRUE : FALSE;

            // check to see if we support this update file by looking at the prefix/size
            if ((uType == NUM_APOGEE_UPDATETYPES) || (strlen(rfd.name) != APOGEE_UPDATE_FNAME_SIZE))
            {
                ERROR_PKT_EXT("SXM-1351744", "Unsupported update filename: %s.", rfd.name);
            }
            else if (FALSE == collectRFD)
            {
                DEBUG_PKT("RFD update %s version %u is not needed for version %u",
                    rfd.name, upd_version, cur_version);
            }
            else
            {
                LOCK(service->colMutex);
                bIsProcessing = service->rfd.bIsProcessing;
                bIsCollecting = service->rfd.bIsCollecting[uType];
                UNLOCK(service->colMutex);

                if (bIsProcessing)
                {
                    DEBUG_PKT("Skip the metadata since a DB update is being applied");
                }
                else
                {
                    // assigning packet CRC to metadata for future use
                    rfd.crc = au->crc;

                    // check if RFD update is collecting
                    if (bIsCollecting)
                    {
                        // checking if this metadata is processing right now
                        int i;
                        SXMRfdMetadata meta;

                        for (i = 0; (uint)i < SXM_APOGEE_RFD_MAX_COLLECTION; i++)
                        {
                            if (sxm_apogee_lli_rfd_status(i, &meta) == SXM_E_OK)
                            {
                                // Check if the current collection is of the same type.
                                if (rfd.name[0] == meta.name[0])
                                {
                                    if (meta.crc == rfd.crc)
                                    {
                                        DEBUG_PKT("Already collecting update %s, skip metadata", meta.name);
                                        break;
                                    }
                                    else
                                    {
                                        DEBUG_PKT("Cleaning service slot id %d, name %s, ", i, meta.name);
                                        (void)sxm_apogee_lli_rfd_remove(i);

                                        LOCK(service->colMutex);
                                        service->rfd.bIsCollecting[uType] = FALSE;
                                        UNLOCK(service->colMutex);

                                        bIsCollecting = FALSE;
                                        break;
                                    }
                                }
                            }
                        }
                    }

                    if (FALSE == bIsCollecting)
                    {
                        rc = sxm_apogee_lli_rfd_start(&rfd);
                        if (rc != SXM_E_OK)
                        {
                            ERROR_PKT("Failed to start RFD update %s (%s)",
                                &rfd.name[0], sxm_sdk_format_result(rc));
                        }
                        else
                        {
                            LOCK(service->colMutex);
                            service->rfd.bIsCollecting[uType] = TRUE;
                            UNLOCK(service->colMutex);

                            EVENT_PKT("STARTED RFD COLLECTING: CARID: %u, FILE: %s",
                                rfd.carid, &rfd.name[0]);
                        }
                    }
                }
            }
        }
    }

    LEAVE_PKT("");

    return;
}

/*******************************************************************************
 *
 * Function    :  HandleUpdate
 *
 * Description :  This function processes a Carousel 7 RFD Update message.
 *
 * Parameters  :
 *          1  :  pkt - Pointer to a raw data packet received.
 *          2  :  au - Pointer to an AU being built from data in the pkt.
 *
 * Returns     :  
 *
 * Note        :
 *
 ********************************************************************************/
static void HandleUpdate(SXMBitBuff *pkt, ApogeeAU *au) {
    int slot_idx = NUM_APOGEE_UPDATETYPES;

    UNUSED_VAR(pkt);

    // See if we are collecting packets
    LOCK(service->colMutex);
    if (FALSE == service->rfd.bIsProcessing)
    {
        for (slot_idx = 0; slot_idx < NUM_APOGEE_UPDATETYPES; slot_idx++)
        {
            if (TRUE == service->rfd.bIsCollecting[slot_idx])
                break;
        }
    }
    UNLOCK(service->colMutex);

    if (slot_idx != NUM_APOGEE_UPDATETYPES)
    {
        // Check the CRC before doing anything
        if (sxm_crc32_check(au->pktbuff, au->pktLength, &au->crc) == 0)
        {
            WARN_PKT_EXT("SXM-1390780",
                "CRC check failed (AU CRC: 0x%x, CARID: %u)",
                au->crc, au->carid);
        }
        else
        {
            // Add the packet to rfd collection
            if (SXM_E_OK == sxm_apogee_lli_rfd_add(au->pktbuff, (int)au->pktLength))
            {
                SXM_APOGEE_LOG_RFD_DATA_AU(au->carid, au->pktLength);
            }
            else
            {
                ERROR_PKT_EXT("SXM-1390769",
                    "Failed to add RFD packet (CARID: %u, size: %u)",
                    au->carid, au->pktLength);
            }
        }
    }    
}

/*******************************************************************************
 *
 * Function    :  sxm_apogee_protocol_complete_au
 *
 * Description :  This function processes a complete AU from the Low Level Interface.
 *
 * Parameters  :
 *          1  :  buff - Pointer to a buffer containing the raw data packet received.
 *          2  :  pl - Size of the packet in bytes.
 *          3  :  dsuser - Optional, not used here.
 *
 * Returns     :  
 *
 * Note        :  
 *
 ********************************************************************************/
void sxm_apogee_protocol_complete_au(byte *buff, int pl, ptr dsuser) {
    SXMBitBuff bitParser;
    SXMBitBuff *pkt = &bitParser;  // "pkt" needed for parsing macro
    ApogeeAU au;
    uint pvn;

    UNUSED_VAR(dsuser);

    // Range check the first 16 bits and guarantee we can use the crc API that addresses buff[pl-4].
    if (pl < APOGEE_PROTOCOL_MIN_PACKET_BYTE_COUNT) {
        ERROR_PKT_EXT("SXM-1330962",
            "Packet length (%d) too small for protocol version %u",
            pl, APOGEE_PROTOCOL_VERSION);
        return;
    }

    sxm_bitbuff_setup(pkt, buff, (uint)pl);

    NEXT(pvn, 4);
    NEXT_TO(ushort, au.carid, 4);

    if (pvn != APOGEE_PROTOCOL_VERSION) {
        ERROR_PKT_EXT("SXM-1330991",
            "Unsupported PVN: %u != %u",
            pvn, APOGEE_PROTOCOL_VERSION);
        return;
    }

    au.pktbuff = buff;
    au.pktLength = (uint)pl;
    au.crc = 0;
    au.isCiMsg = 0;

    switch(au.carid) {
    case CARID_RT_ROADS: {
        // Real-time SF data for roads.
        au.auSaveIdx = SAVE_IDX_FLOW;
        au.reqBit = SXM_APOGEE_REQ_FLOW;
        HandleRtFlow(pkt, &au);
    }
    break;

    case CARID_RT_RAMPS: {
        // Real-time SF data for ramps.
        au.auSaveIdx = SAVE_IDX_RAMP;
        au.reqBit = SXM_APOGEE_REQ_RAMPS;
        HandleRtFlow(pkt, &au);
    }
    break;

    case CARID_RT_CONSTRUCTION: {
        // Real-time construction data.
        au.auSaveIdx = SAVE_IDX_CONSTRUCTION;
        au.reqBit = SXM_APOGEE_REQ_CONSTRUCTION;
        au.sbuffIdx = SBUFF_IDX_CONSTRUCTION;
        HandleCI(pkt, &au);
    }
    break;

    case CARID_RT_INCIDENT: {
        // Real-time incident data.
        au.auSaveIdx = SAVE_IDX_INCIDENT;
        au.reqBit = SXM_APOGEE_REQ_INCIDENT;
        au.sbuffIdx = SBUFF_IDX_INCIDENT;
        HandleCI(pkt, &au);
    }
    break;

    case CARID_PREDICTIVE_DATA: {
        // Predictive data.  Cannot determine save index or request bit until we parse the sequence field.
        HandlePredictive(pkt, &au);
    }
    break;

    case CARID_FORECAST_DATA: {
        // Forecast data.
        au.auSaveIdx = SAVE_IDX_FORECAST;
        au.reqBit = SXM_APOGEE_REQ_FORECAST;
        HandleForecast(pkt, &au);
    }
    break;

    case CARID_RFD_FILE: {
        // RFD file updates.
        HandleUpdate(pkt, &au);
    }
    break;

    case CARID_RFD_METADATA: {
        // RFD metadata.
        HandleMetadata(pkt, &au);
    }
    break;

    default: {
        WARN_PKT_EXT("SXM-1330962",
            "Unknown CARID: %u", au.carid);
        break;
    }
    break;
    };

    SXM_APOGEE_LOG_AU_PACKET(au.carid, pl);
}

/***************************************************************************//**
 * This function syncs state of the service's RFD collection tracker and
 * real situation reported by the RFD engine
 *
 * \param[in] s Pointer to the Apogee Service information.
 *
 ******************************************************************************/
void sxm_apogee_protocol_rfd_sync(ApogeeService *s)
{
    int slot_idx;
    int found_slot_idx[NUM_APOGEE_UPDATETYPES] = {0,0};
    BOOL bFound[NUM_APOGEE_UPDATETYPES] = {FALSE,FALSE};
    SXMRfdMetadata found_slot_rfd[NUM_APOGEE_UPDATETYPES];
    char filename[NUM_APOGEE_UPDATETYPES][APOGEE_UPDATE_FNAME_SIZE+1];
    uint *pUser;

    ENTER_PKT("(s: %p)", s);

    // Ramp Tables update file
    filename[APOGEE_UPDATETYPE_RAMP][0] = 0;
    pUser = sxm_tfile_user(service->dbfile_ramps);
    if (pUser)
    {
        service->rfd.version[APOGEE_UPDATETYPE_RAMP] = (pUser[0] > 998)?0:pUser[0]+1;
        sxm_snprintf(filename[APOGEE_UPDATETYPE_RAMP], sizeof(filename[APOGEE_UPDATETYPE_RAMP]), "R%03d", service->rfd.version[APOGEE_UPDATETYPE_RAMP]);
    }

    // Historical and Patterns update file
    filename[APOGEE_UPDATETYPE_PATTERN][0] = 0;
#if (SXM_USE_APOGEE_FULL == 1)
    pUser = sxm_tfile_user(service->dbfile_ptrn);
    if (pUser)
    {
        service->rfd.version[APOGEE_UPDATETYPE_PATTERN] = (pUser[0] > 998)?0:pUser[0]+1;
        sxm_snprintf(filename[APOGEE_UPDATETYPE_PATTERN], sizeof(filename[APOGEE_UPDATETYPE_PATTERN]), "P%03d", service->rfd.version[APOGEE_UPDATETYPE_PATTERN]);
    }
#endif

    // Load current RFD collection state
    for (slot_idx = 0; (uint)slot_idx < SXM_APOGEE_RFD_MAX_COLLECTION; ++slot_idx)
    {
        SXMRfdMetadata slot_rfd;
        enum APOGEE_UPDATETYPES uType;
        if (sxm_lli_rfd_status(s->lliHandle, slot_idx, &slot_rfd) == SXM_E_OK) {
            if (!strcmp(slot_rfd.name, filename[APOGEE_UPDATETYPE_RAMP]))
                uType = APOGEE_UPDATETYPE_RAMP;
            else if (!strcmp(slot_rfd.name, filename[APOGEE_UPDATETYPE_PATTERN]))
                uType = APOGEE_UPDATETYPE_PATTERN;
            else
            {
                // collection not required
                sxm_lli_rfd_remove(s->lliHandle, slot_idx);
                continue;
            }

            // Check if it is repeated in another slot
            if (bFound[uType] == FALSE)
            {
                service->rfd.bIsCollecting[uType] = TRUE;
                found_slot_rfd[uType] = slot_rfd;
                found_slot_idx[uType] = slot_idx;
                bFound[uType] = TRUE;
            }
            else if (found_slot_rfd[uType].lifetime < slot_rfd.lifetime) 
            {
                // Remove previously found
                sxm_lli_rfd_remove(s->lliHandle, found_slot_idx[uType]);
                // Store the better one
                found_slot_rfd[uType] = slot_rfd;
                found_slot_idx[uType] = slot_idx;
            }
        }
    }

    LEAVE_PKT("");

    return;
}

/*******************************************************************************
 *
 * Function    :  sxm_apogee_protocol_start
 *
 * Description :  This function is part of the service start-up.
 *
 * Parameters  :
 *          1  :  svc - Pointer to the Service Structure for Apogee.
 *
 * Returns     :  
 *
 * Note        :  
 *
 ********************************************************************************/
void sxm_apogee_protocol_start(ApogeeService *svc) {
    service = svc;
}

/*******************************************************************************
 *
 * Function    :  sxm_apogee_protocol_stop
 *
 * Description :  This function is part of the service stop.
 *
 * Parameters  :
 *
 * Returns     :  
 *
 * Note        :  
 *
 ********************************************************************************/
void sxm_apogee_protocol_stop(void) {
    service = NULL;
}

/*******************************************************************************
* This is the Service Message handler.
* This function runs once the message has come to via the service's monitor
* queue. Possible messages include:
*
* #APOGEE_RFD_DONE - this indicates an RFD collection has taken place and all
* related data have been released.
*
* \param[in] msgType message type
* \param[in] msgSize message size
* \param[in] pData   Pointer to message data.
*
********************************************************************************/
void sxm_apogee_msg_hander(uint msgType, uint msgSize, void *pData) {
    char type = *((char *)pData);
    UNUSED_VAR(msgSize);

    if (msgType == APOGEE_RFD_DONE) {
        /* Move back to idle state */
        switch (type)
        {
            case 'R': service->rfd.bIsCollecting[APOGEE_UPDATETYPE_RAMP] = FALSE; break;
            case 'P': service->rfd.bIsCollecting[APOGEE_UPDATETYPE_PATTERN] = FALSE; break;
        }
    }
    else {
        DEBUG_API("Unknown message %u", msgType);
    }
}
