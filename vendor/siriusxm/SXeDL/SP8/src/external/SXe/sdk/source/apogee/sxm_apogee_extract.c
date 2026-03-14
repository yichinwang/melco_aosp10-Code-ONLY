/************************************************************************
 *
 *            SXM_APOGEE_EXTRACT.C
 *            ======================
 *
 *                                 Copyright 2013 Sirius XM Radio, Inc. 
 *                                                 All Rights Reserved. 
 *               Licensed Materials - Property of Sirius XM Radio, Inc. 
 *
 *    Extract objects from AUs
 *
 *    All routines with 'locked' prefix must be called with colMutex
 *    held.
 *
 *    All routine with 'inuse' prefix must operate on AU buffers
 *    that have non-zero usecount -- they do not need colMutex
 *
 ************************************************************************/

#define DEBUG_TAG "apogee"

#include "sxm_apogee_internal.h"

#define APOGEE_CI_LANGUAGE_ENGLISH  0
#define APOGEE_CI_LANGUAGE_SPANISH  1
#define APOGEE_CI_LANGUAGE_FRENCH   2
#define APOGEE_CI_LANGUAGE_UNKNOWN  3

static ApogeeService *service = NULL;

static int predExtractSaveMap[1 + APOGEE_IMPL_PRED_DATASET_COUNT] = {
        SAVE_IDX_FLOW,
        SAVE_IDX_P1,
        SAVE_IDX_P2,
        SAVE_IDX_P3,
        SAVE_IDX_P4
};

// Age out per carousel in minutes
static uint auSaveDataAgeOut[SAVE_IDX_COUNT] = {
    10, // SAVE_IDX_FLOW
    10, // SAVE_IDX_RAMP
    10, // SAVE_IDX_CONSTRUCTION
    10, // SAVE_IDX_INCIDENT
    10, // SAVE_IDX_P1
    10, // SAVE_IDX_P2
    10, // SAVE_IDX_P3
    10, // SAVE_IDX_P4
    10  // SAVE_IDX_FORECAST
};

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
        if (service->collection[i].table == tableNumber)
            return &service->collection[i];
    
    return NULL;
}

/*******************************************************************************
 *
 * Function    :  checkAuData
 *
 * Description :  This function checks the validity of an AU.
 *
 * Parameters  :
 *          1  :  auSave - Pointer to a saved AU to be validated.
 *          2  :  auSaveIdx - Index into table of saved AU's.
 *
 * Returns     :  SXM_E_OK - saved AU is still valid.
 *             :  APOGEE_E_NO_AU_DATA - The saved AU has no data.
 *             :  APOGEE_E_AU_DATA_AGEOUT - The saved AU has data but it has expired.
 *
 * Note        :  
 *
 ********************************************************************************/
static SXE_INLINE int checkAuData(AUSave *auSave, int auSaveIdx) {
    SXMSXeTime_t age, timeNow;
    
    // No au data, this is normal:
    // 1) We set interest but have not yet received data.  We indicate change through the request call back when we
    //    have successfully saved the au data.  Polling usage or examining bsaref's that did not indicate change
    //    will encounter this case.
    // 2) We need to re allocate due to size change but the mempool is empty.
    //
    if (NULL == auSave->packet) {
        DEBUG_EXT("No AU data");
        return APOGEE_E_NO_AU_DATA;
    }

    timeNow = sxm_sxe_time_now();
    age = timeNow - auSave->timeStamp;
    // if the AU expired then make sure to clean up it's allocated heap memory 
    if (age > auSaveDataAgeOut[auSaveIdx]) {
        DEBUG_EXT("Age out: timeNow: %u, ts: %u, age: %u, maxAge: %u",
                  (uint)timeNow, (uint)auSave->timeStamp, (uint)age, auSaveDataAgeOut[auSaveIdx]);
        sxm_mempool_free(service->auHeap, &auSave->packetLoc);
        auSave->packet = NULL;
        auSave->packetLen = 0;
        auSave->timeStamp = 0;
        return APOGEE_E_AU_DATA_AGEOUT;
    }
    return SXM_E_OK;
}

/*******************************************************************************
 *
 * Function    :  skipOne
 *
 * Description :  This function skips a single linear from a Flow message AU.
 *
 * Parameters  :
 *          1  :  pkt - Pointer to the data packet buffer being checked.
 *
 * Returns     :  APOGEE_E_SKIP_LINEAR_SUCCESS - The Linear Data has been skipped over without error.
 *             :  APOGEE_E_SKIP_LINEAR_FAIL - An error was found in the data packet.
 *
 * Note        :  
 *
 ********************************************************************************/
static int skipOne(SXMBitBuff *pkt) {
    uint code;

    NEXT(code, APOGEE_LINEAR_CODE_SIZE);
    // no further data fields, done
    if  (code == APOGEE_LINEAR_CODE_END)
        return APOGEE_E_SKIP_LINEAR_SUCCESS;

    // Flow in both directions
    if  (code == APOGEE_LINEAR_CODE_BOTH) {
        SKIP(APOGEE_LINEAR_BUCKET_SIZE + APOGEE_LINEAR_CLEVEL_SIZE);
        return APOGEE_E_SKIP_LINEAR_SUCCESS;
    }

    // positive direction speed and flow
    while (code == APOGEE_LINEAR_CODE_POSITIVE) {
        SKIP(APOGEE_LINEAR_BUCKET_SIZE + APOGEE_LINEAR_CLEVEL_SIZE + APOGEE_LINEAR_EXTENT_SIZE);
        NEXT(code, APOGEE_LINEAR_CODE_SIZE);
    }

    // negative direction speed and flow
    while (code == APOGEE_LINEAR_CODE_NEGATIVE) {
        SKIP(APOGEE_LINEAR_BUCKET_SIZE + APOGEE_LINEAR_CLEVEL_SIZE + APOGEE_LINEAR_EXTENT_SIZE);
        NEXT(code, APOGEE_LINEAR_CODE_SIZE);
    }

    // no further fields for this linear
    if (pkt->err == 0 && code == APOGEE_LINEAR_CODE_END)
        return APOGEE_E_SKIP_LINEAR_SUCCESS;

    //  invalid code
    pkt->err = 1;
    return APOGEE_E_SKIP_LINEAR_FAIL;
}

/*******************************************************************************
 *
 * Function    :  inuseGetFlowDeltaUpdate
 *
 * Description :  This function updates data to an existing Flow vector.
 *
 * Parameters  :
 *          1  :  ext - Pointer to an existing Flow extraction.
 *          2  :  pkt - Pointer to the data packet being read.
 *          3  :  out - Pointer to the Flow vector to be updated.
 *
 * Returns     :  SXM_E_OK - Flow vector updated.
 *             :  SXM_E_NOENT - No entry could be found for the flow vector or the vector is invalid.
 *
 * Note        :  
 *
 ********************************************************************************/
static int inuseGetFlowDeltaUpdate(Extraction *ext, SXMBitBuff *pkt, SXMApogeeFlowVector *out){
    uint i, code, speed, flow, extent, curExtent;
    ushort count;

    NEXT(code, APOGEE_LINEAR_CODE_SIZE);

    if(code == APOGEE_LINEAR_CODE_END) {
        // 00 - no data for this linear
        DEBUG_EXT("Gen(%u, %u): CODE_END(0)", ext->table, ext->bsaIndex);
    }
    else if(code == APOGEE_LINEAR_CODE_BOTH) {
        // 11 - uniform speed/flow in both directions for whole linear
        NEXT(speed, APOGEE_LINEAR_BUCKET_SIZE);
        NEXT(flow, APOGEE_LINEAR_CLEVEL_SIZE);

        DEBUG_EXT("Gen(%u, %u): CODE_BOTH(3): speed: %u flow: %u",
                  ext->table, ext->bsaIndex, speed, flow);

        count = (ushort)MIN((ushort)ARRAY_SIZE(out->flow), out->count);
        if(speed != BUCKET_EXISTING_SPEED){
            for (i = 0; i < count; i++) {
                out->speed[i][0] = (byte)speed;
                out->speed[i][1] = (byte)speed;
            }
        }

        if(flow != CLEVEL_EXISTING_FLOW){
            for (i = 0; i < count; i++) {
                out->flow[i][0] = (byte)flow;
                out->flow[i][1] = (byte)flow;
            }
        }
    }
    else {
        // All positive direction followed by all negative direction terminated by 00;
        // 01 positive direction speed and flow
        curExtent = 0;
        while (code == APOGEE_LINEAR_CODE_POSITIVE) {
            NEXT(speed, APOGEE_LINEAR_BUCKET_SIZE);
            NEXT(flow, APOGEE_LINEAR_CLEVEL_SIZE);
            NEXT(extent, APOGEE_LINEAR_EXTENT_SIZE)+1;
            NEXT(code, APOGEE_LINEAR_CODE_SIZE);

            DEBUG_EXT("Gen(%u, %u): CODE_POSITIVE(1): speed: %u flow: %u extent: %u",
                      ext->table, ext->bsaIndex, speed, flow, extent);

            // Clip to output but keep going.  We may be able to get other linears from the bsa.
            if((curExtent + extent) >= ARRAY_SIZE(out->flow)){
                extent = (uint)ARRAY_SIZE(out->flow) - curExtent;
            }

            if(speed != BUCKET_EXISTING_SPEED){
                for (i = 0; i < extent; i++) {
                    out->speed[curExtent+i][0] = (byte)speed;
                }
            }
            if(flow != CLEVEL_EXISTING_FLOW){
                for (i = 0; i < extent; i++) {
                    out->flow[curExtent+i][0] = (byte)flow;
                }
            }
            curExtent += extent;
        }

        if(curExtent > out->count){
            DEBUG_EXT("Extent (%u) exceeds DB value (%u)", curExtent, out->count);
        }
        // 10 negative direction speed and flow
        curExtent = 0;
        while (code == APOGEE_LINEAR_CODE_NEGATIVE) {
            NEXT(speed, APOGEE_LINEAR_BUCKET_SIZE);
            NEXT(flow, APOGEE_LINEAR_CLEVEL_SIZE);
            NEXT(extent, APOGEE_LINEAR_EXTENT_SIZE)+1;
            NEXT(code, APOGEE_LINEAR_CODE_SIZE);

            DEBUG_EXT("Gen(%u, %u): CODE_NEGATIVE(2): speed: %u flow: %u extent: %u",
                      ext->table, ext->bsaIndex, speed, flow, extent);

            // Clip to output but keep going.  We may be able to get other linears from the bsa.
            if((curExtent + extent) >= ARRAY_SIZE(out->flow)){
                extent = (uint)ARRAY_SIZE(out->flow) - curExtent;
            }

            if(speed != BUCKET_EXISTING_SPEED){
                for (i = 0; i < extent; i++) {
                    out->speed[curExtent+i][1] = (byte)speed;
                }
            }

            if(flow != CLEVEL_EXISTING_FLOW){
                for (i = 0; i < extent; i++) {
                    out->flow[curExtent+i][1] = (byte)flow;
                }
            }
            curExtent += extent;
        }
        if(curExtent > out->count) {
            DEBUG_EXT("Extent (%u) exceeds DB value (%u)", curExtent, out->count);
        }
        if  (code != 0) {
            ERROR_PKT_EXT("SXM-1356615",
                "(%u, %u) Invalid linear bit stream 3", ext->table, ext->bsaIndex);
            pkt->err = 1;
        }

        if (0 != pkt->err) {
            ERROR_PKT_EXT("SXM-1356615",
                "(%u, %u) Parse overflow 2", ext->table, ext->bsaIndex);
            return SXM_E_NOENT;
        }
    }
    return SXM_E_OK;
}

/*******************************************************************************
 *
 * Function    :  inuseExtractFlow
 *
 * Description :  This function performs an extraction on Linear Flow data 
 *
 * Parameters  :
 *          1  :  ext - Pointer to an existing Flow extraction.
 *          2  :  lane - The Lane Data index for BSA Table data for a given Lane.
 *          3  :  linearIndex - The linear index within the BSA.
 *          4  :  out - Pointer to the Flow vector.
 *          5  :  changed - Pointer to BSA table data indicating a change or no change to data.
 *          6  :  idx - Index into the extraction table.
 *          7  :  tot - Total number of extractions in the table.
 *
 * Returns     :  SXM_E_OK - Extraction succeeded.
 *             :  SXM_E_NOENT - Bad data or invalid index (idx).
 *             :  SXM_E_INVAL - Invalid lane.
 *
 * Note        :  
 *
 ********************************************************************************/
static int inuseExtractFlow(Extraction *ext,
                int lane,
                int linearIndex,
                SXMApogeeFlowVector *out,
                int *changed,
                int idx,
                int tot) {
    int clane, clinear, laneProcessCount, seekIndex, rc;
    SXMBitBuff *pkt;  // "pkt" needed for parsing macro
    uint sig = 0;

    // Set up a parser.
    pkt = ext->pBitParser;

    //  don't continue with a bad parse
    if  (pkt->err)
        return SXM_E_NOENT;

    clane = ext->laneCursor;
    clinear = ext->linearCursor;

    DEBUG_EXT("Seek Begin(%u, %u)(%d of %d): ext->linearCount=%d ext->laneCursor=%d ext->linearCursor=%d lane=%d linearIndex=%d",
              ext->table, ext->bsaIndex, idx, tot, ext->linearCount, ext->laneCursor, ext->linearCursor, lane, linearIndex);

    if  (lane == clane) {
        // Lane unchanged.
        if  (linearIndex < ext->linearCount) {
            // The broadcast has data for this linear.  Seek to it.
            while (clinear < linearIndex)  {
                if (skipOne(pkt) == APOGEE_E_SKIP_LINEAR_FAIL) {
                    ERROR_PKT_EXT("SXM-1356615",
                              "Failed to skip linear "
                              "(TABLE: %u, BSA: %u, lane: %d, linear: %d)",
                              ext->table, ext->bsaIndex, clane, clinear);
                    return SXM_E_NOENT;
                }
                clinear++;
            }
        }
        else {
            return SXM_E_NOENT;
        }
    }
    else if  (lane < clane){
        ERROR_EXT("lane (%d) < ext->laneCursor (%d) (TABLE: %u, BSA: %u)",
                  lane, clane, ext->table, ext->bsaIndex);
        return SXM_E_INVAL;
    }
    else {
        // Seek to the desired lane and linear
        laneProcessCount = lane - clane + 1;
        seekIndex = ext->linearCount; // first we must seek to the end of current lane
        for (;;) {
            DEBUG_EXT("Seek Lane(%u, %u)(%d of %d): clane=%d clinear=%d seekIndex=%d laneProcessCount=%d",
                      ext->table, ext->bsaIndex, idx, tot, clane, clinear, seekIndex, laneProcessCount);
            while(clinear < seekIndex) {
                if  (skipOne(pkt) == APOGEE_E_SKIP_LINEAR_FAIL) {
                    ERROR_PKT_EXT("SXM-1356615",
                              "Failed to skip linear "
                              "(TABLE: %u, BSA: %u, lane: %d, linear: %d)",
                              ext->table, ext->bsaIndex, clane, clinear);
                    return SXM_E_NOENT;
                }
                clinear++;
            }
            laneProcessCount--;

            // More to skip
            if (laneProcessCount > 0) {
                // Advance the lane.
                clane++;
                // Get number of linears for this lane type.
                NEXT_TO(int, ext->linearCount, 14)+1;
                // Reset linear pointer.
                clinear = 0;

                // Final destination.
                if  (clane == lane) {
                    if  (linearIndex >= ext->linearCount) {
                        // The broadcast has no data for the desired destination.
                        return SXM_E_NOENT;
                    } else {
                        // We have data for the final destination.
                        seekIndex = linearIndex;
                    }
                } else {
                    // Skipping entire lane.
                    seekIndex = ext->linearCount;
                }
                continue;
            }
            break;
        }
    }

    DEBUG_EXT("Seek After(%u,%u)(%d of %d): laneCursor=%d linearCursor=%d lane=%d linearIndex=%d",
          ext->table, ext->bsaIndex, idx, tot, ext->laneCursor, ext->linearCursor, lane, linearIndex);

    if (0 != pkt->err) {
        ERROR_PKT_EXT("SXM-1356615",
                  "(%u, %u) Parse overflow 1: clane=%d clinear=%d lane=%d linearIndex=%d",
                  ext->table, ext->bsaIndex, clane, clinear, lane, linearIndex);
        return SXM_E_NOENT;
    }

    DEBUG_EXT("Gen(%u, %u)(%d of %d): clane=%d clinear=%d lane=%d linearIndex=%d",
              ext->table, ext->bsaIndex, idx, tot, clane, clinear, lane, linearIndex);

    rc = inuseGetFlowDeltaUpdate(ext, pkt, out);

    // Update our cursors.
    ext->laneCursor = clane;
    ext->linearCursor = clinear+1; // +1 for the linear we just parsed

    // Process the new sig if this is the last index in the group.
    if(rc == SXM_E_OK)
    {
        switch (ext->type)
        {
            case SXM_APOGEE_REQ_HISTORICAL:
                *changed = 1;
                break;
            case SXM_APOGEE_REQ_FORECAST:
                *changed = 1;
                break;
            default:
                *changed = 0;
                if(idx == tot){
                    sig = sxm_crc32_part(SXM_CRC32_INIT_VAL, out->flow, (uint)(out->count * sizeof(out->flow[0][0])));
                    sig = sxm_crc32_part(sig, &out->flow[0][1], (uint)(out->count * sizeof(out->flow[0][0])));
                    sig = sxm_crc32_part(sig, out->speed, (uint)(out->count * sizeof(out->speed[0][0])));
                    sig = sxm_crc32_part(sig, &out->speed[0][1], (uint)(out->count * sizeof(out->speed[0][0])));
                    sig ^= SXM_CRC32_INIT_VAL;

                    DEBUG_EXT("End(%u,%u)(%d of %d): newSig=%u oldSig=%u ext->auSaveIndex=%u  laneCursor=%d linearCursor=%d lane=%d lastLinearIndex=%d linearIndex=%d",
                              ext->table, ext->bsaIndex, idx, tot, sig, ext->col->bsa[ext->bsaIndex].aus[ext->auSaveIndex].dataSig[linearIndex], ext->auSaveIndex, ext->laneCursor, ext->linearCursor, lane, ext->lastLinearIndex, linearIndex);

                    if (sig != ext->col->bsa[ext->bsaIndex].aus[ext->auSaveIndex].dataSig[linearIndex]) {
                        *changed = 1;
                        ext->col->bsa[ext->bsaIndex].aus[ext->auSaveIndex].dataSig[linearIndex] = sig;
                    }
                }
        }
    }

    DEBUG_EXT("End(%u, %u)(%d of %d): change=%d newSig=%d laneCursor=%d linearCursor=%d lane=%d lastLinearIndex=%d linearIndex=%d  valid=%d",
          ext->table, ext->bsaIndex, idx, tot, *changed, sig, ext->laneCursor, ext->linearCursor, lane, ext->lastLinearIndex, linearIndex, out->count);

    ext->lastLinearIndex = linearIndex;
    ext->lastLaneIndex = lane;
    return rc;
}

/*******************************************************************************
 *
 * Function    :  lockedExtractBeginRamp
 *
 * Description :  This function determines if a Ramp Extraction may begin.
 *
 * Parameters  :
 *          1  :  ext - Pointer to an existing Flow extraction.
 *          2  :  type - The desired collection type to extract.
 *          3  :  subType - Used when type is Forecast or Historical data.
 *          4  :  bsaref - The BSA reference to be extracted.
 *          5  :  c1 - Pointer to user memory to store number of TMC ramps in BSA.
 *          6  :  c2 - Pointer to user memory to store number of SXM ramps in BSA
 *
 * Returns     :  SXM_E_OK - Extraction data is valid.
 *             :  SXM_E_NOENT - Bad data or collection table not found.
 *             :  SXM_E_INVAL - Invalid subType.
 *
 * Note        :  Input data and corresponding table data are validated. If there is a 
 *             :  problem with any data then an extraction cannot be done.
 *
 ********************************************************************************/
static int lockedExtractBeginRamp(Extraction *ext,
                  int type,
                  int subType,
                  int bsaref,
                  int *c1,
                  int *c2) {
    int tableNumber, bsaIndex;
    AUSave *auSave;
    TableCollection *col;
    const uint auSaveIdx = SAVE_IDX_RAMP;

    UNUSED_VAR(c1);
    UNUSED_VAR(c2);

    tableNumber = BSAREF_TABLE(bsaref);
    bsaIndex = BSAREF_INDEX(bsaref);

    if ((subType != LDB_RAMP_TMC) && (subType != LDB_RAMP_SXM)) {
        ERROR_EXT("(%d, %d) Invalid subtype: %d", tableNumber, bsaIndex, subType);
        return SXM_E_INVAL;
    }

    if ((col = GetTableCollection(tableNumber)) == NULL || bsaIndex >= SXM_APOGEE_MAX_TABLE_BSA_COUNT) {
        DEBUG_EXT("(%d, %d) Collection not found", tableNumber, bsaIndex);
        return SXM_E_NOENT;
    }

    auSave = &col->bsa[bsaIndex].aus[auSaveIdx];
    if (checkAuData(auSave, (int)auSaveIdx) != SXM_E_OK)
        return SXM_E_NOENT;

    ext->col = col;
    ext->type = type;
    ext->subType = subType;
    ext->table = (ushort)tableNumber;
    ext->bsaIndex = (ushort)bsaIndex;
    ext->auSaveIndex = (ushort)auSaveIdx;
    if (subType == LDB_RAMP_TMC)
        ext->dbRampCount = col->ldbBsa[bsaIndex].rcount;
    else if (col->rdbBsa != NULL) 
        ext->dbRampCount = col->rdbBsa[bsaIndex].rcount;
    else
        ext->dbRampCount = 0;
    ext->pBitParser = &ext->bitParser;

    // Lock the bsa aus from update.
    auSave->useCount++;

    SXM_APOGEE_DEXT_PRINT_RAMPS(auSave->packet, auSave->packetLen, tableNumber, bsaIndex);

    return SXM_E_OK;
}

/*******************************************************************************
 *
 * Function    :  inuseExtractRamp
 *
 * Description :  This function extracts Ramp data as it is being received.
 *
 * Parameters  :
 *          1  :  ext - Pointer to an existing Flow extraction.
 *          2  :  subType - Determines data to provide, TMC or SXM.
 *          3  :  out - Pointer to the Ramp vector memory provided by the calling function.
 *
 * Returns     :  SXM_E_OK - Extraction data is valid.
 *             :  SXM_E_NOENT - Error in the incoming data packet.
 *
 * Note        :  
 *
 ********************************************************************************/
static int inuseExtractRamp(Extraction *ext,
                 int subType,
                 SXMApogeeRampVector *out) {
    uint i, tmcCount, sxmCount, count;
    SXMBitBuff *pkt;  // "pkt" needed for parsing macro

    pkt = ext->pBitParser;

    // We will populate with what we get from the bitstream, it may be less or more.
    // If less we use the default.  If more we do not bother to process the extra.  To the user data does not exist
    // if the locations db does not know about it.
    NEXT(tmcCount, APOGEE_LINEAR_COUNT1_SIZE);
    NEXT(sxmCount, APOGEE_LINEAR_COUNT2_SIZE);

    // if we have SXM data then skip the TMC data
    if (subType == LDB_RAMP_SXM) {
        count = sxmCount;
        for (i = tmcCount*APOGEE_LINEAR_RLEVEL1_SIZE; i>32 ; i-=32 )
            SKIP( 32 );
        SKIP( i );
    } else
        count = tmcCount;

    out->count = (ushort)MIN(count, (uint)ext->dbRampCount);
    if (out->count >= SXM_APOGEE_MAX_RAMP_COUNT)
        out->count = SXM_APOGEE_MAX_RAMP_COUNT;

    memset(out->flow, 0, sizeof(out->flow[0])*out->count); // Default flow to unknown state: 0.

    for (i = 0; i < out->count; i++) {
        NEXT_TO(byte, out->flow[i], 2);
        if (subType == LDB_RAMP_TMC) {
            out->tmc[i]  = ext->col->bsa[ext->bsaIndex].ldbRamp[i].tmc1;
            out->type[i] = 0;
        } else {
            out->tmc[i]  = ext->col->bsa[ext->bsaIndex].rdbRamp[i].tmc1;
            out->type[i] = (byte)ext->col->bsa[ext->bsaIndex].rdbRamp[i].type;
        }
    }

    if (0 != pkt->err) {
        ERROR_PKT_EXT("SXM-1356617",
            "(%u, %u) Parse overflow: subType=%d",
            ext->table, ext->bsaIndex, ext->subType);
        return SXM_E_NOENT;
    }

    return SXM_E_OK;
}

/*******************************************************************************
 *
 * Function    :  purgeUntouchedMessages
 *
 * Description :  This function eliminates old messages from the data set.
 *
 * Parameters  :
 *          1  :  root - Pointer to the first item in the data set.
 *          2  :  forceDrop - Indicates if items should be dropped regardless of whether
 *             :              they were touched or not. Set to FORCE_PURGE to purge the
 *             :              data set, DO_NOT_FORCE_PURGE to purge untouched items only.
 *
 * Returns     :  Nothing
 *
 * Note        :  
 *
 ********************************************************************************/
static void purgeUntouchedMessages(CITrackingItem* *root, int forceDrop) {
    CITrackingItem *item;
    CITrackingItem *next;
    CITrackingItem *keep = NULL;
    
    item = *root;
    while(item) {
        next = item->link;

        if (!item->touched || forceDrop) {
            DEBUG_EXT("drop: id=%08x seq=%u sig=%u force=%d", item->id, item->sequence, item->sig, forceDrop);
            item->link = service->ciTrackingRoot;
            service->ciTrackingRoot = item;
        } else {
            DEBUG_EXT("keep: id=%08x seq=%u sig=%u", item->id, item->sequence, item->sig);
            item->link = keep;
            keep = item;
        }
    
        item = next;
    }
    *root = keep;
}

/*******************************************************************************
 *
 * Function    :  lockedExtractBeginCI
 *
 * Description :  This function extracts data from a Collection for Construction 
 *             :  (CarID 2) and Incidents (CarID 3).
 *
 * Parameters  :
 *          1  :  ext - Pointer to the memory where extraction data will be stored.
 *          2  :  type - Indicates if this is Construction (SXM_APOGEE_REQ_CONSTRUCTION) or 
 *             :         Incident (SXM_APOGEE_REQ_INCIDENT).
 *          3  :  subType - a sub-type of a specific collection type.
 *          4  :  bsaref - Reference to the Broadcast Service Area (BSA) to extract from.
 *          5  :  c1 - Not used for C and I.
 *          6  :  c2 - Not used for C and I.
 *
 * Returns     :  SXM_E_OK - Extraction succeeded.
 *             :  SXM_E_NOENT - The desired entry could not be found.
 *
 * Note        :  This extracts data already saved in a collection table for the selected BSA.
 *             :  Data can also be extracted from incoming data by the function inuseExtractCI.
 *
 ********************************************************************************/
static int lockedExtractBeginCI(Extraction *ext,
                int type,
                int subType,
                int bsaref,
                int *c1,
                int *c2) {
    int tableNumber, bsaIndex, size, deflateSize;
    byte *end;
    AUSave *auSave;
    TableCollection *col;
    StringBuff *sbuff;
    SXMBitBuff bitParser;
    CITrackingItem *item;

    UNUSED_VAR(c1);
    UNUSED_VAR(c2);

    tableNumber = BSAREF_TABLE(bsaref);
    bsaIndex = BSAREF_INDEX(bsaref);

    if ((col = GetTableCollection(tableNumber)) == NULL || bsaIndex >= 64) {
        DEBUG_EXT("Collection not found: tableNumber=%d bsaIndex=%d", tableNumber, bsaIndex);
        return SXM_E_NOENT;
    }

    if(type == SXM_APOGEE_REQ_CONSTRUCTION){
        ext->auSaveIndex = SAVE_IDX_CONSTRUCTION;
        ext->packedIndex = SBUFF_IDX_CONSTRUCTION;
    }
    else {
        ext->auSaveIndex = SAVE_IDX_INCIDENT;
        ext->packedIndex = SBUFF_IDX_INCIDENT;
    }

    sbuff = &col->strings[ext->packedIndex];

    auSave = &col->bsa[bsaIndex].aus[ext->auSaveIndex];
    if  ((size = checkAuData(auSave, (int)ext->auSaveIndex)) != SXM_E_OK) {
        // Time out
        if( size == APOGEE_E_AU_DATA_AGEOUT) 
            purgeUntouchedMessages(&col->bsa[bsaIndex].ciTrackingRoot[ext->packedIndex], FORCE_PURGE);
        else
            return SXM_E_NOENT;
    }

    // This could happen if we never received data or ran out of au space for storage or failed to deflate and dropped
    // the data.
    if (NULL == sbuff->packed) {
        DEBUG_EXT("(%d, %u) No packed sbuff", tableNumber, ext->auSaveIndex);
        return SXM_E_NOENT;
    }

    // Deflate the string table if we need to.
    if (NULL == sbuff->expanded) {
        if (sbuff->packedLen < PACKED_STRING_MIN) {
            ERROR_PKT_EXT("SXM-1351608",
                "(%d, %u) Packed sbuff too small: len=%u",
                tableNumber, ext->auSaveIndex, sbuff->packedLen);
            return SXM_E_NOENT;
        }

        end = &(sbuff->packed[sbuff->packedLen-4]);
        size = (end[3] << 24) | (end[2] << 16) | (end[1] << 8) | end[0];
        // Skip the the Compression Method and Flags byte and the Flag byte of RFC 1950.  
        // These are always 0x78 and 0xda respectively.
        sxm_bitbuff_setup(&bitParser, sbuff->packed+2, sbuff->packedLen-2);

        // size + 1.  The deflate code is robust and adds an extra null to the end so the table terminates in range the matter what
        // the contents may be.
        sbuff->expanded = (byte*)sxm_mempool_alloc(service->auHeap, (size_t)(size+1), &sbuff->expandedLoc);
        if (NULL == sbuff->expanded) {
            ERROR_EXT("(%d, %u) expanded sbuff alloc failed: size=%d", tableNumber, ext->auSaveIndex, size);
            return SXM_E_NOENT;
        }

        deflateSize = sxm_deflate(&bitParser, sbuff->expanded, (size_t)(size+1));
        if (deflateSize != size) {
            ERROR_PKT_EXT("SXM-1332093",
                "(%d, %u) deflate failed: size=%d deflateSize=%d",
                tableNumber, ext->auSaveIndex, size, deflateSize);
            // Drop the entire string buffer.  It is useless.  The next time the data changes we will try again.
            sxm_apogee_helper_FreeStringBuff(sbuff);
            return SXM_E_NOENT;
        }
        sbuff->expandedLen = (uint)size;
    }

    SXM_APOGEE_DEXT_PRINT_SBUFF(sbuff->expanded, sbuff->expandedLen, tableNumber, bsaIndex, type);

    // Mark each tracked message for this bsa untouched.
    item = col->bsa[bsaIndex].ciTrackingRoot[ext->packedIndex];
    while (item) {
        item->touched = APOGEE_ITEM_NOT_TOUCHED;
        item = item->link;
    }

    // Initialize the extraction.
    ext->col = col;
    ext->type = type;
    ext->subType = subType;
    ext->table = (ushort)tableNumber;
    ext->bsaIndex = (ushort)bsaIndex;
    ext->pBitParser = &ext->bitParser;

    sxm_bitbuff_setup(&ext->bitParser, auSave->packet, auSave->packetLen);

    // Lock the bsa aus from update.
    auSave->useCount++;

    return SXM_E_OK;
}

/*******************************************************************************
 *
 * Function    :  inuseExtractCI
 *
 * Description :  This function extracts data from current data for Construction 
 *             :  (CarID 2) and Incidents (CarID 3).
 *
 * Parameters  :
 *          1  :  ext - Pointer to the memory where extraction data will be stored.
 *          2  :  out - Pointer to memory provided by the IVI to store the extracted data.
 *
 * Returns     :  SXM_E_OK - Extraction succeeded.
 *             :  SXM_E_NOENT - The desired entry could not be found.
 *
 * Note        :  This extracts incoming data not yet saved in a collection table for the selected BSA.
 *             :  Data can also be extracted from collection tables by the function lockedExtractBeginCI.
 *
 ********************************************************************************/
static int inuseExtractCI(Extraction *ext, SXMApogeeCIMessage *out) {
    uint extend, strOffset, id, lCount, lang[4], text[4], i;
    ushort crc;
    int loc[2];
    int unknownOffset, usrOffset;
    size_t len;
    SXMBitBuff *pkt;  // "pkt" needed for parsing macro
    StringBuff *sbuff;
    CITrackingItem *item;
    uint ciLanguage;
    SXMSdkConfig config;

    if (sxm_sdk_get_config(&config) != SXM_E_OK) {
        return SXM_E_NOENT;
    }

    switch (config.lang) {
        case SXM_SDK_LANG_ENGLISH: ciLanguage = APOGEE_CI_LANGUAGE_ENGLISH; break;
        case SXM_SDK_LANG_FRENCH: ciLanguage = APOGEE_CI_LANGUAGE_FRENCH; break;
        case SXM_SDK_LANG_SPANISH: ciLanguage = APOGEE_CI_LANGUAGE_SPANISH; break; 
        default: ciLanguage = APOGEE_CI_LANGUAGE_UNKNOWN; break;
    }

    sbuff = &ext->col->strings[ext->packedIndex];
    // This could happen if we never received data or ran out of au space for storage or failed to deflate and dropped
    // the data.
    if (!sbuff->expanded) {
        DEBUG_EXT("(%u, %u) no expanded sbuff", ext->table, ext->auSaveIndex);
        return SXM_E_NOENT;
    }

    // We reached the end of the data.  No more.
    pkt = &ext->bitParser;
    if (pkt->b >= pkt->e) {
        // Purge untouched messages.  They are no longer in the data set.
        DEBUG_EXT("(%u,%u) reached end: pkt->b=%u pkt->e=%u", ext->table, ext->auSaveIndex, pkt->b, pkt->e);
        purgeUntouchedMessages(&ext->col->bsa[ext->bsaIndex].ciTrackingRoot[ext->packedIndex], DO_NOT_FORCE_PURGE);
        return SXM_E_NOENT;
    }

    memset(out, 0, sizeof(SXMApogeeCIMessage));

    // We are always aligned at the start of a message. first bit of LOCATION is etype
    NEXT_TO(byte, out->etype, APOGEE_CI_ETYPE_SIZE);
    // message is either TMC based or Location based
    if (out->etype == CI_ETYPE_GEO_LOC) {
        NEXT_TO(int, loc[0], APOGEE_CI_GEO_LOC0_SIZE);       // 8.17 fixed point (Longitude), as per Protocol Spec.
        NEXT_TO(int, loc[1], APOGEE_CI_GEO_LOC1_SIZE);       // 7.17 fixed point (Latitude), as per Protocol Spec.

        // fixed values used to convert location values to actual lat/lon
#if SXM_USE_FIX
        out->loc.ll.geo.lon = -1*(loc[0]>>2);    // fixed library is xx.15
        out->loc.ll.geo.lat = loc[1]>>2;        // fixed library is xx.15
#else
        out->loc.ll.geo.lon = -1*((SXMFLOAT)loc[0] / 131072.0f);
        out->loc.ll.geo.lat = (SXMFLOAT)loc[1] / 131072.0f;
#endif
        NEXT(strOffset, APOGEE_CI_GEO_LOC_TEXT_SIZE);
        DEBUG_EXT("GEO strOffset=%d", strOffset);
        if (strOffset < sbuff->expandedLen) {
            len = strlen((char*)(sbuff->expanded+strOffset));
            if (len < sizeof(out->loc.ll.desc) && ((strOffset + len) < sbuff->expandedLen))
            strcpy(out->loc.ll.desc, (char*)(sbuff->expanded+strOffset));
        } else {
            out->loc.ll.desc[0] = '\0';
        }
    } else {
        NEXT_TO(ushort, out->loc.tmc.tmc, APOGEE_CI_TMC_LOC_SIZE);
        NEXT_TO(byte, out->loc.tmc.offset, APOGEE_CI_TMC_OFFSET_SIZE);
        NEXT_TO(byte, out->loc.tmc.direction, APOGEE_CI_TMC_DIRECTION_SIZE);
        NEXT_TO(byte, out->loc.tmc.extent, APOGEE_CI_TMC_EXTENT_SIZE);
        if (FLAG()) {
            NEXT_TO(ushort, out->loc.tmc.start_tmc, APOGEE_CI_TMC_START_SIZE);
            NEXT_TO(byte, out->loc.tmc.start_offset, APOGEE_CI_TMC_START_OFFSET_SIZE);
        }
    }

    NEXT_TO(ushort, out->event, APOGEE_CI_EVENT_CODE_SIZE);
    NEXT_TO(byte, out->severity, APOGEE_CI_EVENT_SEVERITY_SIZE);
    // if FLAG is set then ID field is present
    if (FLAG())
        NEXT(id, APOGEE_CI_EVENT_ID_SIZE);
    else
        id = 0;

    // create a unique ID for this data
    if (out->etype == CI_ETYPE_GEO_LOC)
        id = (uint)APOGEE_FORMAT_CI_ID(sxm_crc16_calculate((byte*)loc, (int)sizeof(loc)), 0, 0, id, ext->packedIndex, CI_ETYPE_GEO_LOC);
    else 
        id = (uint)APOGEE_FORMAT_CI_ID(out->loc.tmc.tmc, out->loc.tmc.offset,
                                 out->loc.tmc.direction, id,
                                 ext->packedIndex, CI_ETYPE_TMC);

    // Parse the language list.
    lCount = 0;
    do {
        NEXT(extend, APOGEE_CI_LANG_SIZE);
        NEXT(strOffset, APOGEE_CI_STRING_OFFSET_SIZE);
        DEBUG_EXT("%u: strOffset=%u", lCount, strOffset);
        if (lCount < ARRAY_SIZE(lang)) {
            lang[lCount] = extend;
            text[lCount] = strOffset;
        }
            lCount++;
    } while (FLAG());

    // Apply the language rules. Search order: user -> unknown -> first entry
    unknownOffset = usrOffset = -1;
    for (i = 0; i < lCount; i++)
        if (lang[i] == ciLanguage) {
            usrOffset = (int)i;
            break;
        } else if (lang[i] == APOGEE_CI_LANGUAGE_UNKNOWN && unknownOffset == -1) {
            unknownOffset = (int)i;
        }

    if (usrOffset > -1)
        strOffset = text[usrOffset];
    else if (unknownOffset > -1)
        strOffset = text[unknownOffset];
    else
        strOffset = text[0];

    if (strOffset < sbuff->expandedLen) {
        len = strlen((char*)(sbuff->expanded+strOffset));
        if(len < sizeof(out->text) && ((strOffset + len) < sbuff->expandedLen))
            strcpy(out->text, (char*)(sbuff->expanded+strOffset));
    } else {
        out->text[0] = '\0';
    }

    // EXT field not decodable by this version, if present then skip over it
    if (FLAG()) {
        NEXT(extend, APOGEE_CI_EXT_SIZE);
        SKIP(APOGEE_CI_SKIP_EXTEND(extend));
    }

    if (0 != pkt->err) {
        ERROR_PKT_EXT("SXM-1356619",
            "(%u, %u) Parse overflow", ext->table, ext->auSaveIndex);
        return SXM_E_NOENT;
    }

    // We zeroed out the output structure and populated it from the bit stream.  The sig is the crc of the output structure
    // minus the filled in id and sequence.
    crc = sxm_crc16_calculate((byte*)out, sizeof(SXMApogeeCIMessage));

    item = ext->col->bsa[ext->bsaIndex].ciTrackingRoot[ext->packedIndex];
    while (item) {
        if (item->id == id) {
            DEBUG_EXT("(%u, %u) tracking: id=%08x seq=%u sig=%u newsig=%u",
                      ext->table, ext->auSaveIndex, item->id, item->sequence, item->sig, crc);
            if (item->sig != crc) {
                item->sig = crc;
                item->sequence++;
            }
            item->touched = APOGEE_ITEM_TOUCHED;
            break;
        }
        item = item->link;
    }

    // Not tracking this message.
    if (item == NULL) {
        DEBUG_EXT("(%u, %u) not tracking: id=%08x newsig=%u", ext->table, ext->auSaveIndex, id, crc);
        if (service->ciTrackingRoot) {
            item = service->ciTrackingRoot;
            service->ciTrackingRoot = item->link;

            item->id = id;
            item->sig = crc;
            item->sequence = 0;
            item->touched = APOGEE_ITEM_TOUCHED;

            item->link = ext->col->bsa[ext->bsaIndex].ciTrackingRoot[ext->packedIndex];
            ext->col->bsa[ext->bsaIndex].ciTrackingRoot[ext->packedIndex] = item;
        } else {
            DEBUG_EXT("(%u, %u) out of tracking entries: id=%08x", ext->table, ext->auSaveIndex, id);
            out->id = id;
            out->sequence = 0;
        }
    }

    if (item) {
        out->id = item->id;
        out->sequence = item->sequence;
    }

    SXM_APOGEE_DEXT_PRINT_CI(out, ext->table);

    return SXM_E_OK;
}

/*******************************************************************************
 *
 * Function    :  lockedExtractBeginFlow
 *
 * Description :  This function extracts data from a Collection for Lane Speed Flow 
 *             :  (CarID 0)
 *
 * Parameters  :
 *          1  :  r - Pointer to the data for a given request handle.
 *          2  :  type - Indicates if this is Lane Flow (SXM_APOGEE_REQ_FLOW).
 *          3  :  subType - Not used for Flow.
 *          4  :  bsaref - Reference to the Broadcast Service Area (BSA) to extract from.
 *          5  :  c1 - Pointer to IVI memory where number of available items is stored.
 *          6  :  c2 - Pointer to IVI memory where number of lane types is stored.
 *          7  :  predCount - This indicates the Data Prediction Dataset to use.
 *
 * Returns     :  SXM_E_OK - Extraction succeeded.
 *             :  SXM_E_FAULT - Invalid input parameter.
 *             :  SXM_E_NOENT - The desired entry could not be found.
 *
 * Note        :  
 *
 ********************************************************************************/
static int lockedExtractBeginFlow(Request* r,
                  int type,
                  int subType,
                  int bsaref,
                  int *c1,
                  int *c2,
                  int predCount) {
    int tableNumber, bsaIndex, i, j;
    AUSave *auSave;
    TableCollection *col;
    SXMBitBuff *pkt;            // "pkt" needed for parsing macro
    Extraction *ext;

    UNUSED_VAR(subType);

    if ((NULL == c1) || (NULL == c2)) {
        ERROR_EXT("NULL c1 (%p) or c2 (%p)", c1, c2);
        return SXM_E_FAULT;
    }

    if(predCount > APOGEE_IMPL_PRED_DATASET_COUNT)
        return SXM_E_NOENT;

    tableNumber = BSAREF_TABLE(bsaref);
    bsaIndex = BSAREF_INDEX(bsaref);

    col = GetTableCollection(tableNumber);
    if ((bsaIndex >= SXM_APOGEE_MAX_TABLE_BSA_COUNT) || !col) {
        DEBUG_EXT("(%d, %d) Collection not found", tableNumber, bsaIndex);
        return SXM_E_NOENT;
    }

    r->extractCount = predCount + 1;
    for(j=0; j<r->extractCount; j++){
        ext = &r->extracts[j];

        auSave = &col->bsa[bsaIndex].aus[predExtractSaveMap[j]];

        if (checkAuData(auSave, predExtractSaveMap[j]) != SXM_E_OK)
            return SXM_E_NOENT;

        // Set up a parser
        pkt = &ext->bitParser;
        sxm_bitbuff_setup(pkt, auSave->packet, auSave->packetLen);

        // Get the lane info.
        if (FLAG()) {
            NEXT_TO(int, ext->laneCount, APOGEE_FLOW_LANE_COUNT_SIZE) + 1;
            for (i = 0; i < ext->laneCount; i++)
                NEXT_TO(byte, ext->laneType[i], APOGEE_FLOW_LANE_TYPE_SIZE);
        } else {
            ext->laneCount = 1;
            ext->laneType[0] = 0;
        }

        NEXT_TO(int, ext->linearCount, APOGEE_FLOW_LINEAR_COUNT_SIZE) + 1;

        //  If we have an error here, the broadcast is wrong, stop any further processing
        //  Don't notify again until the AU has changed
        if (0 != pkt->err) {
            ERROR_PKT_EXT("SXM-1331225",
                "Failed to read LANE data for TABLE %d, BSA %d,"
                " EXTRACT TYPE %d ([0...5]: FLOW, P1, P2, P3, P4)",
                tableNumber, bsaIndex, predExtractSaveMap[j]);
            return SXM_E_NOENT;
        }

        ext->type = type;
        ext->table = (ushort)tableNumber;
        ext->col = col;
        ext->bsaIndex = (ushort)bsaIndex;
        ext->auSaveIndex = (ushort)predExtractSaveMap[j];
        ext->laneCursor = 0;
        ext->linearCursor = 0;
        ext->ldbLinearCount = col->ldbBsa[bsaIndex].lcount;
        ext->lastLinearIndex = -1;
        ext->lastLaneIndex = -1;
        ext->pBitParser = &ext->bitParser;

        SXM_APOGEE_DEXT_PRINT_ROADS(auSave->packet, auSave->packetLen, tableNumber, bsaIndex);
    }

    // The user knows about the location db linear count.  The broadcast bitstream could have more or less.
    // The extraction parser needs to traverse lanes using the bitstream count of linears.
    *c1 = r->extracts[predExtractSaveMap[0]].ldbLinearCount;
    *c2 = r->extracts[predExtractSaveMap[0]].laneCount;

    // Lock the bsa aus from update.  The cursors must be consistent across extract_flow calls.
    for(j=0; j<r->extractCount; j++){
        col->bsa[bsaIndex].aus[r->extracts[j].auSaveIndex].useCount++;
    }

    return SXM_E_OK;
}

/*******************************************************************************
 *
 * Function    :  lockedExtractBeginForecast
 *
 * Description :  This function extracts data from a Collection for Forecast Speed Flow 
 *             :  (CarID 5)
 *
 * Parameters  :
 *          1  :  r - Pointer to the data for a given request handle.
 *          2  :  type - Indicates if this is Forecast Flow (SXM_APOGEE_REQ_FORECAST).
 *          3  :  subType - Used when type is Forecast or Historical data.
 *          4  :  bsaref - Reference to the Broadcast Service Area (BSA) to extract from.
 *          5  :  c1 - Pointer to IVI memory where number of available items is stored.
 *          6  :  c2 - Pointer to IVI memory where number of lane types is stored.
 *
 * Returns     :  SXM_E_OK - Extraction succeeded.
 *             :  SXM_E_FAULT - Invalid input parameter.
 *             :  SXM_E_NOENT - The desired entry could not be found.
 *
 * Note        :  
 *
 ********************************************************************************/
static int lockedExtractBeginForecast(Request* r,
                  int type,
                  int subType,
                  int bsaref,
                  int *c1,
                  int *c2) {
#if (SXM_USE_APOGEE_FULL == 1)
    int tableNumber, bsaIndex, i;
    int minver = -1, maxver = -1;
    uint pattern;
    AUSave *auSave;
    TableCollection *col;
    SXMBitBuff *pkt;
    Extraction *ext;
    SXMBitBuff bitParser;

    if ((NULL == c1) || (NULL == c2)) {
        ERROR_EXT("NULL c1 (%p) or c2 (%p)", c1, c2);
        return SXM_E_FAULT;
    }

    tableNumber = BSAREF_TABLE(bsaref);
    bsaIndex = BSAREF_INDEX(bsaref);

    col = GetTableCollection(tableNumber);
    if ( (bsaIndex >= SXM_APOGEE_MAX_TABLE_BSA_COUNT) || (NULL == col)) {
        DEBUG_EXT("(%d, %d) Collection not found", tableNumber, bsaIndex);
        return SXM_E_NOENT;
    }

    if ((subType < 0) || (subType > col->fcount)) {
        DEBUG_EXT("subType (%d) out of range (fcount: %u)", subType, col->fcount);
        return SXM_E_NOENT;
    }

    ext = &r->extracts[0];

    auSave = &col->bsa[bsaIndex].aus[SAVE_IDX_FORECAST];
    if (checkAuData(auSave, (int)SAVE_IDX_FORECAST) != SXM_E_OK)
        return SXM_E_NOENT;

    // Set up a parser
    pkt = &bitParser;
    sxm_bitbuff_setup(pkt, auSave->packet, auSave->packetLen);

    // Skip to the correct entry and read
    for (i = 0; i < subType; i++) {
        SKIP(APOGEE_FC_PATTERN_SIZE);
        if (FLAG()) SKIP(APOGEE_FC_VER_SIZE);
        if (FLAG()) SKIP(APOGEE_FC_VER_SIZE);
    }
    NEXT(pattern, APOGEE_FC_PATTERN_SIZE);
    if (FLAG()) NEXT_TO(int, minver, APOGEE_FC_VER_SIZE);
    if (FLAG()) NEXT_TO(int, maxver, APOGEE_FC_VER_SIZE);

    //  If we have an error here, the broadcast is wrong, stop any further processing
    //  Don't notify again until the AU has changed
    if (0 != pkt->err)
    {
        ERROR_PKT_EXT("SXM-1333722",
            "Failed to read forecast entry %d ", subType);
        return SXM_E_NOENT;
    }

    if ( sxm_apogee_patterns_open_pattern((uint)tableNumber, (uint)bsaIndex, pattern, &r->PtrnBuf) != SXM_E_OK )
    {
        ERROR_EXT("Failed to load pattern (TABLE: %d, BSA: %d, pattern: %d)",
                  tableNumber, bsaIndex, pattern);
        return SXM_E_NOENT;
    }

    // Check version number.
    if ( ((minver != -1) && ((int)(r->PtrnBuf.header.version) < minver)) ||
         ((maxver != -1) && ((int)(r->PtrnBuf.header.version) > maxver)) )
    {
        DEBUG_EXT("Inappropriate pattern version: %u (min: %d, max: %d)"
                  " (TABLE: %d, BSA: %d, pattern: %d)",
                  r->PtrnBuf.header.version, minver, maxver,
                  tableNumber, bsaIndex, pattern);
        sxm_apogee_patterns_close_pattern(&r->PtrnBuf);
        return SXM_E_NOENT;
    }

    // Load lane data from file.
    if ( sxm_apogee_patterns_load_lane(&r->PtrnBuf) != SXM_E_OK )
    {
        ERROR_EXT("Failed to load lane data "
            "(TABLE: %d, BSA: %d, pattern: %d)",
            tableNumber, bsaIndex, pattern);
        sxm_apogee_patterns_close_pattern(&r->PtrnBuf);
        return SXM_E_NOENT;
    }

    // Get the lane info.
    pkt = &r->PtrnBuf.BitBuf.b;
    if (FLAG()) {
        NEXT_TO(int, ext->laneCount, APOGEE_FLOW_LANE_COUNT_SIZE) + 1;
        for (i = 0; i < ext->laneCount; i++)
            NEXT_TO(byte, ext->laneType[i], APOGEE_FLOW_LANE_TYPE_SIZE);
    } else {
        ext->laneCount = 1;
        ext->laneType[0] = 0;
    }
    NEXT_TO(int, ext->linearCount, APOGEE_FLOW_LINEAR_COUNT_SIZE) + 1;

    //  If we have an error here, the pattern file has an issue, stop any further processing
    //  Don't notify again until the AU has changed
    if (0 != pkt->err)
    {
        ERROR_EXT("Failed to read Lane and Linear info"
                  " (TABLE: %d, BSA: %d, pattern: %d)",
                  tableNumber, bsaIndex, pattern);
        sxm_apogee_patterns_close_pattern(&r->PtrnBuf);
        return SXM_E_NOENT;
    }

    ext->col = col;
    ext->type = type;
    ext->subType = subType;
    ext->table = (ushort)tableNumber;
    ext->bsaIndex = (ushort)bsaIndex;
    ext->auSaveIndex = SAVE_IDX_FORECAST;
    ext->laneCursor = 0;
    ext->linearCursor = 0;
    ext->ldbLinearCount = col->ldbBsa[bsaIndex].lcount;
    ext->dbRampCount = SXM_APOGEE_MAX_RAMP_COUNT; // Read from file later
    ext->lastLinearIndex = -1;
    ext->lastLaneIndex = -1;
    ext->pBitParser = &r->PtrnBuf.BitBuf.b;
    ext->patternIdx = (int)pattern;

    // Lock the bsa aus from update.
    auSave->useCount++;

    SXM_APOGEE_DEXT_PRINT_FORECAST(auSave->packet, auSave->packetLen, tableNumber, bsaIndex, col->fcount);

    *c1 = ext->linearCount;
    *c2 = ext->laneCount;

    return SXM_E_OK;
#else
    UNUSED_VAR(subType);
    UNUSED_VAR(bsaref);
    UNUSED_VAR(c1);
    UNUSED_VAR(c2);
    WARN_EXT("Type not supported: req=0x%0x type=0x%08x", r, type);
    return SXM_E_UNSUPPORTED;
#endif
}


/*******************************************************************************
 *
 * Function    :  lockedExtractBeginHistorical
 *
 * Description :  This function extracts pattern data for Historical Speed Flow 
 *
 * Parameters  :
 *          1  :  r - Pointer to the data for a given request handle.
 *          2  :  type - Indicates if this is Historical Flow (SXM_APOGEE_REQ_HISTORICAL).
 *          3  :  subType - Used when type is Forecast or Historical data.
 *          4  :  bsaref - Reference to the Broadcast Service Area (BSA) to extract from.
 *          5  :  c1 - Pointer to IVI memory where number of available items is stored.
 *          6  :  c2 - Pointer to IVI memory where number of lane types is stored.
 *
 * Returns     :  SXM_E_OK - Extraction succeeded.
 *             :  SXM_E_FAULT - Invalid input parameter.
 *             :  SXM_E_INVAL - A parameter was passed with an invalid value.
 *             :  SXM_E_NOENT - The desired entry could not be found.
 *
 * Note        :  
 *
 ********************************************************************************/
static int lockedExtractBeginHistorical(Request* r,
                  int type,
                  int subType,
                  int bsaref,
                  int *c1,
                  int *c2) {
#if (SXM_USE_APOGEE_FULL == 1)
    int tableNumber, bsaIndex, i, rc;
    uint season = (uint)APOGEE_HIST_SUBTYPE_SEASON(subType);
    uint dayofweek = (uint)APOGEE_HIST_SUBTYPE_DAYOFWEEK(subType);
    uint interval = (uint)APOGEE_HIST_SUBTYPE_INTERVAL(subType);
    TableCollection *col;
    Extraction *ext;
    SXMBitBuff *pkt;

    if ((NULL == c1) || (NULL == c2)) {
        ERROR_EXT("NULL c1 (%p) or c2 (%p)", c1, c2);
        return SXM_E_FAULT;
    }

    if ((season >= SXM_APOGEE_HIST_NUM_SEASONS) ||
        (dayofweek >= SXM_APOGEE_HIST_NUM_DAYS) ||
        (interval >= SXM_APOGEE_HIST_NUM_INTERVALS)) {
        ERROR_EXT("Invalid season (%u), dayofweek (%u) or interval (%u)",
                  season, dayofweek, interval);
        return SXM_E_INVAL;
    }

    tableNumber = BSAREF_TABLE(bsaref);
    bsaIndex = BSAREF_INDEX(bsaref);

    col = GetTableCollection(tableNumber);
    if ( (bsaIndex >= SXM_APOGEE_MAX_TABLE_BSA_COUNT) || !col) {
        DEBUG_EXT("(%d, %d) Collection not found", tableNumber, bsaIndex);
        return SXM_E_NOENT;
    }

    ext = &r->extracts[0];
    rc = sxm_apogee_patterns_open_hist_pattern((uint)tableNumber, (uint)bsaIndex, season,
                                               dayofweek, interval, &r->PtrnBuf);
    if (SXM_E_OK != rc) {
        ERROR_EXT("Failed to open History Pattern (%s) (TABLE: %d, BSA: %d,"
                  " season: %u, dayofweek: %u, interval: %u)", sxm_sdk_format_result(rc),
                  tableNumber, bsaIndex, season, dayofweek, interval);
        return SXM_E_NOENT;
    }

    // Load lane data from file.
    rc = sxm_apogee_patterns_load_lane(&r->PtrnBuf);
    if (SXM_E_OK != rc)
    {
        ERROR_EXT("Failed to load lane (%s) (TABLE: %d, BSA: %d, season: %u,"
                  " dayofweek: %u, interval: %u)", sxm_sdk_format_result(rc),
                  tableNumber, bsaIndex, season, dayofweek, interval);
        sxm_apogee_patterns_close_pattern(&r->PtrnBuf);
        return SXM_E_NOENT;
    }

    // Get the lane info.
    pkt = &r->PtrnBuf.BitBuf.b;
    if (FLAG()) {
        NEXT_TO(int, ext->laneCount, APOGEE_FLOW_LANE_COUNT_SIZE) + 1;
        for (i = 0; i < ext->laneCount; i++)
            NEXT_TO(byte, ext->laneType[i], APOGEE_FLOW_LANE_TYPE_SIZE);
    } else {
        ext->laneCount = 1;
        ext->laneType[0] = 0;
    }
    NEXT_TO(int, ext->linearCount, APOGEE_FLOW_LINEAR_COUNT_SIZE) + 1;

    //  If we have an error here, the pattern file has an issue, stop any further processing
    //  Don't notify again until the AU has changed
    if (0 != pkt->err)
    {
        ERROR_EXT("Failed to read Lane and Linear info "
            "(TABLE: %d, BSA: %d, season: %u, dayofweek: %u, interval: %u)",
            tableNumber, bsaIndex, season, dayofweek, interval);
        sxm_apogee_patterns_close_pattern(&r->PtrnBuf);
        return SXM_E_NOENT;
    }

    ext->col = col;
    ext->type = type;
    ext->subType = subType;
    ext->table = (ushort)tableNumber;
    ext->bsaIndex = (ushort)bsaIndex;
    ext->auSaveIndex = SAVE_IDX_COUNT;  // Set to Invalid Index
    ext->laneCursor = 0;
    ext->linearCursor = 0;
    ext->ldbLinearCount = col->ldbBsa[bsaIndex].lcount;
    ext->dbRampCount = SXM_APOGEE_MAX_RAMP_COUNT;  // Read from file later
    ext->lastLinearIndex = -1;
    ext->lastLaneIndex = -1;
    ext->pBitParser = &r->PtrnBuf.BitBuf.b;
    ext->patternIdx = (int)r->PtrnBuf.pattern;

    *c1 = ext->linearCount;
    *c2 = ext->laneCount;

    return SXM_E_OK;
#else
    UNUSED_VAR(subType);
    UNUSED_VAR(bsaref);
    UNUSED_VAR(c1);
    UNUSED_VAR(c2);
    WARN_EXT("Type not supported: req=0x%0x type=0x%08x", r, type);
    return SXM_E_UNSUPPORTED;
#endif
}

/******************************************************************************
 *
 * API entry point functions
 *
******************************************************************************/

/*******************************************************************************
 *
 * Function    :  sxm_apogee_extraction_begin
 *
 * Description :  This function starts an extraction, and locks the database to 
 *             :  prevent updates during an extraction.
 *
 * Parameters  :
 *          1  :  req - Pointer to the data for a given request handle.
 *          2  :  type - Indicates the type of collection (Flow, Ramps, C & I, etc).
 *          3  :  subType - type may be broken down to specific subtypes.
 *          4  :  bsa_ix_ref - Reference to the Broadcast Service Area (BSA) to extract from.
 *          5  :  isRef - True if bsa_ix_ref refers to a BSAREF.
 *          6  :  c1 - Pointer to IVI memory where a counter may be returned.
 *          7  :  c2 - Pointer to IVI memory where a counter may be returned.
 *
 * Returns     :  SXM_E_OK - Extraction started.
 *             :  SXM_E_INVAL - One of the inputs to the function is invalid.
 *             :  SXM_E_BUSY - A request is in the middle of processing.
 *             :  SXM_E_NOENT - The desired entry could not be found.
 *             :  SXM_E_UNSUPPORTED - The extraction type is not supported in this version.
 *
 * Note        :  We lock the whole time we set up an extraction.  We may parse a few 
 *             :  fields of the BSA and we could set the bsa in use and unlock briefly 
 *             :  but it does not get us much.  We will immediately re-enter.  It would 
 *             :  give the thread serving sdtp a 2nd change to block the app thread which 
 *             :  we do not want.
 *
 ********************************************************************************/
int sxm_apogee_extraction_begin(ptr req,
                int type,
                int subType,
                int bsa_ix_ref,
                BOOL isRef,
                int *c1,
                int *c2) {
    int rc;
    Request *r;
    int ix, bsaref;

    // We lock the whole time we set up an extraction.  We may parse a few fields of the BSA and we could set the bsa in use
    // and unlock briefly but it does not get us much.  We will immediately re-enter.  It would give the thread serving sdtp
    // a 2nd change to block the app thread which we do not want.
    LOCK(service->colMutex);

    switch (0) { default: {
        r = sxm_apogee_helper_locked_GetRequest(req);
        if (r == NULL) {
            ERROR_EXT("Request handle (%p) not found", req);
            rc = SXM_E_INVAL;
            break;
        }

        if (APOGEE_REQUEST_NOT_IN_USE != r->inuse) {
            ERROR_EXT("Request (%p) extraction in progress", req);
            rc = SXM_E_BUSY;
            break;
        }

        if (0 == (type & r->types)) {
            ERROR_EXT("Inappropriate request type (0x%x) "
                      "(request types: 0x%x)", type, r->types);
            rc = SXM_E_INVAL;
            break;
        }

        if (isRef) {
            // Check if bsaref is valid
            for ( ix = 0; ix < r->req.bsac; ix++) {
                if (r->req.bsaref[ix] == bsa_ix_ref)
                    break;
            }

            if ( ix ==  r->req.bsac) {
                rc = SXM_E_NOENT;
                break;
            }

            bsaref = bsa_ix_ref;
        } else {
            // Check if index is valid
            if ( (bsa_ix_ref < 0) || (bsa_ix_ref >= SXM_APOGEE_MAX_REQ_BSAREF_COUNT) ) {
                ERROR_EXT("BSA index (%d) out of range (max: %d)",
                          bsa_ix_ref, SXM_APOGEE_MAX_REQ_BSAREF_COUNT);
                rc = SXM_E_INVAL;
                break;
            }

            if (bsa_ix_ref >= r->req.bsac) {
                rc = SXM_E_NOENT;
                break;
            }

            bsaref =  r->req.bsaref[bsa_ix_ref];
        }

        // Predictive extracts will increase this.
        r->extractCount = 1;

        switch(type & r->types) {
        case SXM_APOGEE_REQ_FLOW:
            rc = lockedExtractBeginFlow(r, type, subType, bsaref, c1, c2, 0);
            break;

        case SXM_APOGEE_REQ_RAMPS:
            rc = lockedExtractBeginRamp(&r->extracts[0], type, subType, bsaref, c1, c2);
            break;

        case SXM_APOGEE_REQ_CONSTRUCTION:
            rc = lockedExtractBeginCI(&r->extracts[0], type, subType, bsaref, c1, c2);
            break;

        case SXM_APOGEE_REQ_INCIDENT:
            rc = lockedExtractBeginCI(&r->extracts[0], type, subType, bsaref, c1, c2);
            break;

        case SXM_APOGEE_REQ_P1:
            rc = lockedExtractBeginFlow(r, type, subType, bsaref, c1, c2, 1);
            break;

        case SXM_APOGEE_REQ_P2:
            rc = lockedExtractBeginFlow(r, type, subType, bsaref, c1, c2, 2);
            break;

        case SXM_APOGEE_REQ_P3:
            rc = lockedExtractBeginFlow(r, type, subType, bsaref, c1, c2, 3);
            break;

        case SXM_APOGEE_REQ_P4:
            rc = lockedExtractBeginFlow(r, type, subType, bsaref, c1, c2, 4);
            break;

        case SXM_APOGEE_REQ_FORECAST:
            rc = lockedExtractBeginForecast(r, type, subType, bsaref, c1, c2);
            break;

        case SXM_APOGEE_REQ_HISTORICAL:
            rc = lockedExtractBeginHistorical(r, type, subType, bsaref, c1, c2);
            break;

        default:
            ERROR_EXT("Type unknown: req=0x%0x type=0x%08x", req, type);
            rc = SXM_E_INVAL;
            break;
        }
    
        if (rc == SXM_E_OK) {
            r->inuse = APOGEE_REQUEST_IN_USE;
        }
        else {
            r->extractCount = 0;
        }

    }};

    UNLOCK(service->colMutex);

    return rc;
}

/*******************************************************************************
 *
 * Function    :  sxm_apogee_extraction_extract_flow
 *
 * Description :  This function extracts all road flow types.
 *
 * Parameters  :
 *          1  :  req - Pointer to the data for a given request handle.
 *          2  :  lane - Lane index, 0 is the main roadbed.
 *          3  :  linearIndex - Index within the BSA.
 *          4  :  out - Pointer to IVI memory where the extracted flow vector is stored.
 *          5  :  changed -Pointer to IVI memory where a change marker is stored.
 *
 * Returns     :  SXM_E_OK - Extraction started.
 *             :  SXM_E_ERROR - Extraction failed.
 *             :  SXM_E_STATE - Request is in use, no extraction can be done.
 *             :  SXM_E_INVAL - One of the inputs to the function is invalid.
 *             :  SXM_E_NOENT - The desired entry could not be found.
 *
 * Note        :  
 *
 ********************************************************************************/
int sxm_apogee_extraction_extract_flow(ptr req,
                       int lane,
                       int linearIndex,
                       SXMApogeeFlowVector *out,
                       int *changed) {
    int i, rc = SXM_E_ERROR;
    Request *r;
    Extraction *ext;

    LOCK(service->colMutex);

    switch (0) { default: {
        r = sxm_apogee_helper_locked_GetRequest(req);
        if (r == NULL) {
            ERROR_EXT("Request handle (%p) not found", req);
            rc = SXM_E_INVAL;
            break;
        }

        if (APOGEE_REQUEST_NOT_IN_USE == r->inuse) {
            ERROR_EXT("Request (%p) extraction is not started", req);
            rc = SXM_E_STATE;
            break;
        }

#if (SXM_USE_APOGEE_FULL == 1)
        if (0 == (r->extracts[0].type & (SXM_APOGEE_REQ_FLOW |
                                         SXM_APOGEE_REQ_PREDICTIVE |
                                         SXM_APOGEE_REQ_FORECAST |
                                         SXM_APOGEE_REQ_HISTORICAL))) {
#else
        if (0 == (r->extracts[0].type & (SXM_APOGEE_REQ_FLOW | SXM_APOGEE_REQ_PREDICTIVE))) {
#endif
            ERROR_EXT("Inappropriate request type (%d)", r->extracts[0].type);
            rc = SXM_E_INVAL;
            break;
        }

        if(r->extractCount > (int)ARRAY_SIZE(r->extracts)){
            rc = SXM_E_NOENT;
            break;
        }

        for(i=0; i<r->extractCount; i++){
            ext = &r->extracts[i];

            if (lane >= ext->laneCount) {
                rc = SXM_E_NOENT;
                break;
            }

#if (SXM_USE_APOGEE_FULL == 1)
            if (ext->auSaveIndex != SAVE_IDX_COUNT)
            {
#endif
                // No au data, this is normal:
                // 1) We set interest but have not yet received data.  We indicate change through the request call back when we
                //    have successfully saved the au data.  Polling usage or examining bsaref's that did not indicate change
                //    will encounter this case.
                // 2) We need to re allocate due to size change but the mempool is empty.
                //
                if (!ext->col->bsa[ext->bsaIndex].aus[ext->auSaveIndex].packet) {
                    DEBUG_EXT("No AU data (extIdx: %d tableNumber=%d bsaIndex=%d", i, ext->table, ext->bsaIndex);
                    rc = SXM_E_NOENT;
                    break;
                }
#if (SXM_USE_APOGEE_FULL == 1)
            }
#endif

            // Linear index must be within the locations db file range.
            if (linearIndex >= ext->ldbLinearCount) {
                DEBUG_EXT("linearIndex out of ldb range: extIdx=%d tableNumber=%d bsaIndex=%d linearIndex=%d ldbCount=%d",
                      i, ext->table, ext->bsaIndex, linearIndex, ext->col->ldbBsa[ext->bsaIndex].lcount);
                rc = SXM_E_NOENT;
                break;
            }

            // Lane same: linear restrictions.
            if (lane == ext->lastLaneIndex) {
                // The linear index must be increasing.
                if (linearIndex <= ext->lastLinearIndex) {
                    ERROR_EXT("Failed constraint: linearIndex must increase: extIdx=%d tableNumber=%d bsaIndex=%d linearIndex=%d lastIndex=%d",
                          i, ext->table, ext->bsaIndex, linearIndex, ext->lastLinearIndex);
                    rc = SXM_E_INVAL;
                    break;
                }
            } else if (lane < ext->lastLaneIndex) {
                ERROR_EXT("Failed constraint: lane must increase: extIdx=%d tableNumber=%d bsaIndex=%d lane=%d lastLaneIndex=%d",
                    i, ext->table, ext->bsaIndex, lane, ext->lastLaneIndex);
                // Lane decrease: not allowed.
                rc = SXM_E_INVAL;
                break;
            }
        }

        if(i != r->extractCount){
            break;
        }

        // Initialize to the null vector.
        ext = &r->extracts[0];
        memset(out->flow, CLEVEL_NULL_FLOW, sizeof(out->flow));
        memset(out->speed, BUCKET_NULL_SPEED, sizeof(out->speed));
        out->count = (ushort) (8U * ext->col->bsa[ext->bsaIndex].ldbLinear[linearIndex].count);
        out->tmc_start = ext->col->bsa[ext->bsaIndex].ldbLinear[linearIndex].tmc1;
        out->tmc_end = ext->col->bsa[ext->bsaIndex].ldbLinear[linearIndex].tmc2;

        for (i = 0; i < r->extractCount; i++){
            rc = inuseExtractFlow(&r->extracts[i], lane, linearIndex, out, changed, i + 1, r->extractCount);
            if (rc != SXM_E_OK) {
                break;
            }
        }

        if((rc == SXM_E_NOENT) && r->extractCount){
            // A no ent after all range checking to the bsa means no data.  Clear the sig.  The sig for an extract
            // is always the last one in our group.
            ext = &r->extracts[r->extractCount-1];
            if (NULL != ext->col->bsa[ext->bsaIndex].aus[ext->auSaveIndex].dataSig) {
                ext->col->bsa[ext->bsaIndex].aus[ext->auSaveIndex].dataSig[linearIndex] = 0;
            }
        }
    }};

    UNLOCK(service->colMutex);
    return rc;
}

/*******************************************************************************
 *
 * Function    :  sxm_apogee_extraction_extract_ramp
 *
 * Description :  This function extracts all ramp vector information.
 *
 * Parameters  :
 *          1  :  req - Pointer to the data for a given request handle.
 *          2  :  rampType - The ramp type to retrieve, -1 to use ext subtype.
 *          3  :  out - Pointer to IVI memory where the extracted ramp vector is stored.
 *
 * Returns     :  SXM_E_OK - Extraction started.
 *             :  SXM_E_INVAL - One of the inputs to the function is invalid.
 *             :  SXM_E_NOENT - The desired entry could not be found.
 *
 * Note        :  
 *
 ********************************************************************************/
int sxm_apogee_extraction_extract_ramp(ptr req, int rampType, SXMApogeeRampVector *out) {
    int rc;
    Request *r;
    Extraction *ext;
    
    LOCK(service->colMutex);

    switch (0) { default: {

        r = sxm_apogee_helper_locked_GetRequest(req);
        if (r == NULL) {
            ERROR_EXT("Request handle (%p) not found", req);
            rc = SXM_E_INVAL;
            break;
        }

        if (APOGEE_REQUEST_NOT_IN_USE == r->inuse) {
            ERROR_EXT("Request (%p) extraction is not started", req);
            rc = SXM_E_STATE;
            break;
        }

        ext = &r->extracts[0];

#if (SXM_USE_APOGEE_FULL == 1)
        if (!(ext->type & (SXM_APOGEE_REQ_RAMPS | SXM_APOGEE_REQ_FORECAST | SXM_APOGEE_REQ_HISTORICAL))) {
#else
        if (!(ext->type & SXM_APOGEE_REQ_RAMPS)) {
#endif
            ERROR_EXT("Inappropriate request type (%d)", ext->type);
            rc = SXM_E_INVAL;
            break;
        }

#if (SXM_USE_APOGEE_FULL == 1)
        if (ext->auSaveIndex != SAVE_IDX_COUNT)
        {
#endif
            // No au data, this is normal:
            // 1) We set interest but have not yet received data.  We indicate change through the request call back when we
            //    have successfully saved the au data.  Polling usage or examining bsaref's that did not indicate change
            //    will encounter this case.
            // 2) We need to re allocate due to size change but the mempool is empty.
            //
            if (!ext->col->bsa[ext->bsaIndex].aus[ext->auSaveIndex].packet) {
                DEBUG_EXT("No au data: tableNumber=%d bsaIndex=%d", ext->table, ext->bsaIndex);
                rc = SXM_E_NOENT;
                break;
            }
#if (SXM_USE_APOGEE_FULL == 1)
        }
#endif

#if (SXM_USE_APOGEE_FULL == 1)
        if ( ext->type & SXM_APOGEE_REQ_RAMPS )
#endif               
        {
            if (ext->auSaveIndex != SAVE_IDX_COUNT)
            {
                ext->pBitParser = &ext->bitParser;
                sxm_bitbuff_setup(ext->pBitParser, ext->col->bsa[ext->bsaIndex].aus[ext->auSaveIndex].packet, 
                                  ext->col->bsa[ext->bsaIndex].aus[ext->auSaveIndex].packetLen);
            }
            else
            {
                rc = SXM_E_NOENT;
                break;
            }
        }
#if (SXM_USE_APOGEE_FULL == 1)
        else
        {
            // Load lane data from file.
            ext->pBitParser = &r->PtrnBuf.BitBuf.b;
            if ( sxm_apogee_patterns_load_ramp(&r->PtrnBuf) != SXM_E_OK )
            {
                sxm_apogee_patterns_close_pattern(&r->PtrnBuf);
                rc = SXM_E_NOENT;
                break;
            }
        }
#endif

        rc = inuseExtractRamp(ext, (rampType==-1)?ext->subType:rampType, out);
    }};

    UNLOCK(service->colMutex);

    return rc;
}

/*******************************************************************************
 *
 * Function    :  sxm_apogee_extraction_get_lanes
 *
 * Description :  This function extracts lane type information.
 *
 * Parameters  :
 *          1  :  req - Pointer to the data for a given request handle.
 *          2  :  vec - Pointer to IVI memory where the extracted lane data is stored.
 *
 * Returns     :  SXM_E_OK - Extraction started.
 *             :  SXM_E_INVAL - One of the inputs to the function is invalid.
 *             :  SXM_E_NOENT - The desired entry could not be found.
 *             :  SXM_E_STATE - Request is busy.
 *
 * Note        :  
 *
 ********************************************************************************/
int sxm_apogee_extraction_get_lanes(ptr req, int *vec) {
    int rc, i;
    Request *r;
    Extraction *ext;

    rc = SXM_E_OK;

    LOCK(service->colMutex);
    switch (0) { default: {
        if ((r = sxm_apogee_helper_locked_GetRequest(req)) == NULL) {
            rc = SXM_E_INVAL;
            break;
        }

        if (APOGEE_REQUEST_NOT_IN_USE == r->inuse) {
            rc = SXM_E_STATE;
            break;
        }

        ext = &r->extracts[0];

#if (SXM_USE_APOGEE_FULL == 1)
        if (!(ext->type & (SXM_APOGEE_REQ_FLOW | SXM_APOGEE_REQ_PREDICTIVE | SXM_APOGEE_REQ_FORECAST | SXM_APOGEE_REQ_HISTORICAL))) {
#else
        if (!(ext->type & (SXM_APOGEE_REQ_FLOW | SXM_APOGEE_REQ_PREDICTIVE))) {
#endif
            rc = SXM_E_INVAL;
            break;
        }
    
        for (i = 0; i < ext->laneCount; i++)
            vec[i] = ext->laneType[i];

        if (0 == ext->laneCount) {
            rc = SXM_E_NOENT;
            break;
        }

    }};

    UNLOCK(service->colMutex);

    return rc;
}

/*******************************************************************************
 *
 * Function    :  sxm_apogee_extraction_get_predictive
 *
 * Description :  This function retrieves the time ranges of the currently-available datasets.
 *
 * Parameters  :
 *          1  :  req - Pointer to the data for a given request handle.
 *          2  :  timeref - a pointer to an SXMTime_t value that contains the
 *                          time-reference point (seconds since 00:00:00 Jan 1, 1970)
 *                          from which the predictive times are offsets.
 *          3  :  vec - a pointer to an array of 4 integers that is filled in to
 *                      the contain the offsets, in seconds, of the available
 *                      predictive datasets.
 *
 * Returns     :  SXM_E_OK - Extraction started.
 *             :  SXM_E_INVAL - One of the inputs to the function is invalid.
 *             :  SXM_E_NOENT - The desired entry could not be found.
 *             :  SXM_E_STATE - Request is busy.
 *
 * Note        :  
 *
 ********************************************************************************/
int sxm_apogee_extraction_get_predictive(ptr req, SXMTime_t* timeref, int* vec) {
    int rc;
    Request *r;
    uint i, cnt;

    LOCK(service->colMutex);
    switch (0) { default: {
        if ((r = sxm_apogee_helper_locked_GetRequest(req)) == NULL) {
            rc = SXM_E_INVAL;
            break;
        }

        if (APOGEE_REQUEST_NOT_IN_USE == r->inuse) {
            rc = SXM_E_STATE;
            break;
        }

        if (!(r->extracts[0].type & SXM_APOGEE_REQ_PREDICTIVE)) {
            rc = SXM_E_INVAL;
            break;
        }

        if(service->predCount == 0){
            rc = SXM_E_NOENT;
            break;
        }

        for(i=0;i<APOGEE_IMPL_PRED_DATASET_COUNT;i++){
            vec[i] = 0;
        }

        cnt = MIN(service->predCount, (uint)ARRAY_SIZE(service->predOffset));
        for(i=0;i<cnt;i++){
            vec[i] = service->predOffset[i] * APOGEE_PRED_TIMEINC_SEC;
        }
        *timeref = service->predTimeStamp;

        rc = SXM_E_OK;
    }};

    UNLOCK(service->colMutex);

    return rc;
}

/*******************************************************************************
 *
 * Function    :  sxm_apogee_extraction_get_forecast
 *
 * Description :  This function retrieves the time ranges of the currently-available datasets.
 *
 * Parameters  :
 *          1  :  req - Pointer to the data for a given request handle.
 *          2  :  timeref - a pointer to an SXMTime_t value that contains the 
 *                          time-reference point (seconds since 00:00:00 Jan 1, 1970)
 *                          from which the forecast times are offsets.
 *          3  :  delta - a pointer to an integer value that is filled in to
 *                        the contain the delta time between offsets, in seconds.
 *          3  :  count - a pointer to an integer value that is filled in to
 *                        the contain the count of available forecast datasets.
 *
 * Returns     :  SXM_E_OK - Extraction started.
 *             :  SXM_E_INVAL - One of the inputs to the function is invalid.
 *             :  SXM_E_NOENT - The desired entry could not be found.
 *             :  SXM_E_STATE - Request is busy.
 *
 * Note        :  
 *
 ********************************************************************************/
int sxm_apogee_extraction_get_forecast(ptr req, SXMTime_t* timeref, uint* delta, uint* count) {
#if (SXM_USE_APOGEE_FULL == 1)
    int rc;
    Request *r;

    LOCK(service->colMutex);
    switch (0) { default: {
        if ((r = sxm_apogee_helper_locked_GetRequest(req)) == NULL) {
            rc = SXM_E_INVAL;
            break;
        }

        if (APOGEE_REQUEST_NOT_IN_USE == r->inuse) {
            rc = SXM_E_STATE;
            break;
        }

        if (!(r->extracts[0].type & SXM_APOGEE_REQ_FORECAST)) {
            rc = SXM_E_INVAL;
            break;
        }

        if(service->forecastCount == 0){
            rc = SXM_E_NOENT;
            break;
        }

        *timeref = service->forecastTimeStamp + (SXMTime_t)(service->forecastOffset * APOGEE_FC_TIMEINC_SEC);
        *delta = (service->forecastDelta * APOGEE_FC_TIMEINC_SEC);
        *count = service->forecastCount+1;

        rc = SXM_E_OK;
    }};

    UNLOCK(service->colMutex);

    return rc;
#else
    UNUSED_VAR(req);
    UNUSED_VAR(timeref);
    UNUSED_VAR(delta);
    UNUSED_VAR(count);
    return SXM_E_NOENT;
#endif
}

/*******************************************************************************
 *
 * Function    :  sxm_apogee_extraction_extract_ci
 *
 * Description :  This function extracts Construction and Incident data.
 *
 * Parameters  :
 *          1  :  req - Pointer to the data for a given request handle.
 *          2  :  out - Pointer to IVI memory where the extracted data is stored.
 *
 * Returns     :  SXM_E_OK - Extraction started.
 *             :  SXM_E_INVAL - One of the inputs to the function is invalid.
 *             :  SXM_E_NOENT - The desired entry could not be found.
 *             :  SXM_E_STATE - Request is busy.
 *
 * Note        :  
 *
 ********************************************************************************/
int sxm_apogee_extraction_extract_ci(ptr req, SXMApogeeCIMessage *out) {
    int rc;
    Request *r;
    Extraction *ext;

    LOCK(service->colMutex);
    switch (0) { default: {
        if ((r = sxm_apogee_helper_locked_GetRequest(req)) == NULL) {
            rc = SXM_E_INVAL;
            break;
        }

        if (APOGEE_REQUEST_NOT_IN_USE == r->inuse) {
            rc = SXM_E_STATE;
            break;
        }

        ext = &r->extracts[0];
        if (!(ext->type & (SXM_APOGEE_REQ_CONSTRUCTION | SXM_APOGEE_REQ_INCIDENT))) {
            rc = SXM_E_INVAL;
            break;
        }

        // No au data, this is normal:
        // 1) We set interest but have not yet received data.  We indicate change through the request call back when we
        //    have successfully saved the au data.  Polling usage or examining bsaref's that did not indicate change
        //    will encounter this case.
        // 2) We need to re allocate due to size change but the mempool is empty.
        //
        if (!ext->col->bsa[ext->bsaIndex].aus[ext->auSaveIndex].packet) {
            DEBUG_EXT("No au data: tableNumber=%d bsaIndex=%d", ext->table, ext->bsaIndex);
            rc = SXM_E_NOENT;
            break;
        }

        rc = inuseExtractCI(ext, out);
    }};

    UNLOCK(service->colMutex);

    return rc;
}

/*******************************************************************************
 *
 * Function    :  sxm_apogee_extraction_end
 *
 * Description :  This function terminates an extraction.
 *
 * Parameters  :
 *          1  :  req - Pointer to the data for a given request handle.
 *
 * Returns     :  SXM_E_OK - Extraction started.
 *             :  SXM_E_INVAL - One of the inputs to the function is invalid.
 *             :  SXM_E_STATE - Request is busy.
 *
 * Note        :  
 *
 ********************************************************************************/
int sxm_apogee_extraction_end(ptr req) {
    int rc;
    Request *r;

    LOCK(service->colMutex);
    switch (0) { default: {
        if ((r = sxm_apogee_helper_locked_GetRequest(req)) == NULL) {
            rc = SXM_E_INVAL;
            break;
        }

        if (APOGEE_REQUEST_NOT_IN_USE == r->inuse) {
            rc = SXM_E_STATE;
            break;
        }

        for(rc=0; rc < r->extractCount; rc++){
            r->extracts[rc].col->bsa[r->extracts[rc].bsaIndex].aus[r->extracts[rc].auSaveIndex].useCount--;
        }
        r->inuse = APOGEE_REQUEST_NOT_IN_USE;

        rc = SXM_E_OK;
    }};

    UNLOCK(service->colMutex);

    return rc;
}

/*******************************************************************************
 *
 * Function    :  sxm_apogee_extraction_start
 *
 * Description :  This function starts the extraction process.
 *
 * Parameters  :
 *          1  :  svc - Pointer to the data service memory.
 *
 * Returns     :  
 *
 * Note        :  This function is called from sxm_apogee_start. For the Apogee
 *             :  service all that is required is to initialize the service 
 *             :  memory pointer to the memory set up in sxm_apogee_start.
 *
 ********************************************************************************/
void sxm_apogee_extraction_start(ApogeeService *svc) {
    service = svc;
}

/*******************************************************************************
 *
 * Function    :  sxm_apogee_extraction_stop
 *
 * Description :  This function stops the extraction process.
 *
 * Parameters  :
 *
 * Returns     :  
 *
 * Note        :  This function is called from sxm_apogee_stop. For the Apogee
 *             :  service all that is required is to clear the service 
 *             :  memory pointer to the service memory.
 *
 ********************************************************************************/
void sxm_apogee_extraction_stop(void) {
    service = NULL;
}
