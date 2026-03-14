/************************************************************************
 *
 *            SXM_APOGEE_DEBUG.C
 *            ==================
 *
 *                                 Copyright 2013 Sirius XM Radio, Inc.
 *                                                 All Rights Reserved.
 *               Licensed Materials - Property of Sirius XM Radio, Inc.
 *
 *    These routines are needed only for debugging the apogee code
 *    They are not needed, or even compiled in PRODUCTION builds.
 *
 *    Note: these routines use sxm_file_log directly, and are not
 *    affected by the debug-level switches.
 *
 ************************************************************************/

#include "sxm_apogee_internal.h"

#if (!defined(SXM_DEBUG_PRODUCTION) && defined(APOGEE_DEBUG))

static ApogeeService *service = NULL;

static char ebuff[64];

static char *formatRequestTransEnum(int id) {
    // Use the result executor macro to create the cases and stringify the name.
    switch(id) {
#define _ACTION_(a,b) case a: return #a "(" #b ")";
    REQ_TRANS_LIST_EXECUTOR_
#undef _ACTION_
    default:
    break;
    }
    sxm_sprintf(ebuff, "REQ_TRANS_LIST_UNKNOWN(%d)", id);
    return ebuff;
}

static void printTransactionList(TransactionItem* listRoot, char* msg) {
    TransactionItem* item;
    int count= 0;

    sxm_file_log("%s", msg);

    item = listRoot;
    while (item) {
        count++;
        item = item->link;
    };
    sxm_file_log("count %3d", count);

    sxm_file_log("{");
    item = listRoot;
    while (item) {
        sxm_file_log("%2d %2d %3d 0x%04x",
                     item->action,
                     BSAREF_TABLE(item->bsaref),
                     BSAREF_INDEX(item->bsaref),
                     item->flags);
        item = item->link;
    }
    sxm_file_log("}");
}

void sxm_apogee_debug_printDatasetMask(DatasetMask* mask, char* msg) {
    int i,j;
    LocationTable* table;

    sxm_file_log("%s", msg);
    if ((table = (LocationTable*)sxm_tfile_root(service->dbfile)) == NULL) {
        sxm_file_log("No tfile_root for Apogee");
    }
    else {
        for (i = 1; i <= SXM_APOGEE_MAX_TABLE_COUNT; i++) {
            if (!mask->tableInfo[i]) {
                sxm_file_log("t%2d %3d 0x%04x", i, 0, mask->tableInfo[i]);
                sxm_file_log("{");
                sxm_file_log("}");
                continue;
            }

            sxm_file_log("t%2d %3d 0x%04x", i, table[i].count, mask->tableInfo[i]);
            sxm_file_log("{");
            for (j = 0; j < table[i].count; j++) {
                sxm_file_log("0x%04x", mask->map[i][j]);
            }
            sxm_file_log("}");
        }
    }
}

void sxm_apogee_debug_printTransaction(RequestTransaction *trans, char* msg) {
    int i;
    sxm_file_log("%s", msg);
    sxm_file_log("{");
    for (i = 0; i < REQ_TRANS_LIST_MAX; i++) {
        printTransactionList(trans->root[i], formatRequestTransEnum(i));
    }
    sxm_file_log("}", msg);
}

void sxm_apogee_debug_checkTransList() {
    TransactionItem* item;
    int count = 0;

    item = service->transRoot;
    while (item) {
        count++;
        item = item->link;
    }

    if (count != ARRAY_SIZE(service->transBuffer)) {
        sxm_file_log("Transaction List InUse: freeCount=%d totalCount=%u",
                     count, ARRAY_SIZE(service->transBuffer));
    }
    else {
        sxm_file_log("Transaction List AllFree: freeCount=%d totalCount=%u",
                     count, ARRAY_SIZE(service->transBuffer));
    }
}

void sxm_apogee_debug_checkCITrackingList() {
    CITrackingItem* item;
    int count = 0;

    item = service->ciTrackingRoot;
    while (item) {
        count++;
        item = item->link;
    }

    if (count != ARRAY_SIZE(service->ciTrackingBuffer)) {
        sxm_file_log("CITrackingList InUse: freeCount=%d totalCount=%u",
                     count, ARRAY_SIZE(service->ciTrackingBuffer));
    }
    else {
        sxm_file_log("CITrackingList AllFree: freeCount=%d totalCount=%u",
                     count, ARRAY_SIZE(service->ciTrackingBuffer));
    }
}

void sxm_apogee_debug_checkAuPacketList() {
    MultiAuPacket* item;
    int count = 0;

    item = service->auPacketRoot;
    while (item) {
        count++;
        item = item->link;
    }

    if (count != ARRAY_SIZE(service->auPacketBuffer)) {
        sxm_file_log("auPacketList InUse: freeCount=%d totalCount=%u",
                     count, ARRAY_SIZE(service->auPacketBuffer));
    }
    else {
        sxm_file_log("auPacketList AllFree: freeCount=%d totalCount=%u",
                     count, ARRAY_SIZE(service->auPacketBuffer));
    }
}

void sxm_apogee_debug_checkAuGatherList() {
    MultiAuGather* item;
    int count = 0;

    item = service->auGatherFreeRoot;
    while (item) {
        count++;
        item = item->link;
    }

    if (count != ARRAY_SIZE(service->auGatherBuffer)) {
        sxm_file_log("auGatherFreeList InUse: freeCount=%d totalCount=%u",
                     count, ARRAY_SIZE(service->auGatherBuffer));
    }
    else {
        sxm_file_log("auGatherFreeList AllFree: freeCount=%d totalCount=%u",
                     count, ARRAY_SIZE(service->auGatherBuffer));
    }
}

//
//  print routines for extractions
//

void sxm_apogee_debug_print_roads(byte* buff, int buffLen, int table, int bsaIndex) {
    uint i, lin;
    uint code, speed, flow, extent, laneCount, linearCount;
    uint laneType[8];
    SXMBitBuff bitParser; 
    SXMBitBuff* pkt = &bitParser;  // "pkt" needed for parsing macro

    if (!buff) {
        sxm_file_log("Flow Roads: No buff Table=%d BsaIndex=%d", table, bsaIndex);
        return;
    }

    sxm_bitbuff_setup(pkt, buff, (uint)buffLen);

    laneCount = 1;
    laneType[0] = 0;
    if (FLAG()) {
        NEXT(laneCount, 3) + 1;
        for (i = 0; i < laneCount; i++)
            NEXT(laneType[i], 3);
    }

    sxm_file_log("Flow Roads: Table=%d BsaIndex=%d LaneCount=%u", table, bsaIndex, laneCount);

    for (i = 0; i < laneCount; i++) {
        NEXT(linearCount, 14) + 1;

        sxm_file_log("lane:%u type:%u linearCount=%u", i, laneType[i], linearCount);

        lin = 0;
        while (lin < linearCount) {
            NEXT(code, 2);
            if (code == 0x0) {            // 00 - end of data for this linear.
                sxm_file_log("%u:", code);
                sxm_file_log("lin:%u", lin);
            } else if (code == 0x3) {     // 11 - uniform speed/flow in both directions for whole linear
                NEXT(speed, 4);
                NEXT(flow, 3);
                sxm_file_log("%u: %u %u", code, speed, flow);
                sxm_file_log("lin:%u", lin);
            } else {                    // 01 or 10 - directional speed and flow
                // 01 positive direction speed and flow
                while (code == 0x1) {
                    NEXT(speed, 4);
                    NEXT(flow, 3);
                    NEXT(extent, 7)+1;
                    sxm_file_log("%u: %u %u %u", code, speed, flow, extent);
                    NEXT(code, 2);
                }

                // 10 negative direction speed and flow
                while (code == 0x2) {
                    NEXT(speed, 4);
                    NEXT(flow, 3);
                    NEXT(extent, 7)+1;
                    sxm_file_log("%u: %u %u %u", code, speed, flow, extent);
                    NEXT(code, 2);
                }

                sxm_file_log("%u:", code);
                if (code != 0) {
                    sxm_file_log("lin:%u Invalid termination", lin);
                    break;
                }

                sxm_file_log("lin:%u", lin);
            }
            lin++;
        }
    }

    ALIGN();

    sxm_file_log("Parser: err=%d e=%x b=%x bytesLeft=%d", pkt->err, pkt->e, pkt->b, (pkt->e-pkt->b));
    if (pkt->e != pkt->b) {
        DEBUG_EXT("Excess Bytes:");
        DUMPB_EXT(pkt->b, (size_t)(pkt->e-pkt->b));
    }
}

void sxm_apogee_debug_print_ramps(byte *buff, int buffLen, int table, int bsaIndex) {
    uint i, tmcCount, sxmCount, rlevel;
    SXMBitBuff bitParser;
    SXMBitBuff* pkt = &bitParser;  // "pkt" needed for parsing macro

    sxm_file_log("Flow Ramps: Table=%d BsaIndex=%d", table, bsaIndex);

    if (!buff) {
        sxm_file_log("No ramp buff");
        return;
    }

    sxm_bitbuff_setup(pkt, buff, (uint)buffLen);
    NEXT(tmcCount, 12);
    NEXT(sxmCount, 12);

    sxm_file_log("TMC:%u", tmcCount);
    for (i = 0; i < tmcCount; i++) {
        NEXT(rlevel, 2);
        sxm_file_log("%u: %u", i, rlevel);
    }

    sxm_file_log("SXM:%u", sxmCount);
    for (i = 0; i < sxmCount; i++) {
        NEXT(rlevel, 2);
        sxm_file_log("%u: %u", i, rlevel);
    }

    ALIGN();
    sxm_file_log("Parser: err=%d e=%x b=%x bytesLeft=%d", pkt->err, pkt->e, pkt->b, (pkt->e-pkt->b));
    if (pkt->e != pkt->b) {
        DEBUG_EXT("Excess Bytes:");
        DUMPB_EXT(pkt->b, (size_t)(pkt->e-pkt->b));
    }
}

void sxm_apogee_debug_print_ci(SXMApogeeCIMessage *msg, int table) {
    sxm_file_log("CI Msg: Table=%d{", table);
    sxm_file_log("  etype: %d", msg->etype);
    sxm_file_log("  event: %d", msg->event);
    sxm_file_log("  severity: %d", msg->severity);
    sxm_file_log("  text: %s", msg->text);
    sxm_file_log("    id: %08x", msg->id);
    sxm_file_log("   seq: %d", msg->sequence);
    sxm_file_log("  text: %s", msg->text);

    if (msg->etype == 1) {
        sxm_file_log(" Geo:");
#if SXM_USE_FIX
        sxm_file_log("  lat: %d", msg->loc.ll.geo.lat);
        sxm_file_log("  lon: %d", msg->loc.ll.geo.lon);
#else
        sxm_file_log("  lat: %f", msg->loc.ll.geo.lat);
        sxm_file_log("  lon: %f", msg->loc.ll.geo.lon);
#endif
        sxm_file_log("  desc: %s", msg->text);
    } else {
        sxm_file_log(" TMC:");
        sxm_file_log("  tmc: %d", msg->loc.tmc.tmc);
        sxm_file_log("  dir: %d", msg->loc.tmc.direction);
        sxm_file_log("  offset: %d", msg->loc.tmc.offset);
        sxm_file_log("  extent: %d", msg->loc.tmc.extent);
        sxm_file_log("  start_tmc: %d", msg->loc.tmc.start_tmc);
        sxm_file_log("  start_offset: %d", msg->loc.tmc.start_offset);
    }
}

void sxm_apogee_debug_print_sbuff(byte* buff, int buffLen, int table, int bsaIndex, int type) {
    int i;
    size_t len, offset;

    sxm_file_log("String Buffer: Table=%d BsaIndex=%d type=%d", table, bsaIndex, type);

    if (!buff) {
        sxm_file_log("No buff");
        return;
    }

    i = 0;
    offset = 0;
    while (offset < (size_t) buffLen) {
        len = strlen((char*)(buff+offset));
        sxm_file_log("%d:%u %s", i, offset, buff+offset);
        offset += (len+1);
        i++;
    }
}

void sxm_apogee_debug_print_forecast(byte* buff, int buffLen, int table, int bsaIndex, int fcount) {
    int i;
    int pattern, minver, maxver;
    SXMBitBuff bitParser;
    SXMBitBuff* pkt = &bitParser;  // "pkt" needed for parsing macro

    sxm_file_log("Forecast Data: Table=%d BsaIndex=%d", table, bsaIndex);

    if(!buff) {
        sxm_file_log("No forecast buff");
        return;
    }

    sxm_bitbuff_setup(pkt, buff, (uint)buffLen);

    sxm_file_log("FCOUNT:%d", fcount);
    for (i = 0; i <= fcount; i++) {
        minver = maxver = -1;
        NEXT_TO(int, pattern, APOGEE_FC_PATTERN_SIZE);
        if (FLAG()) NEXT_TO(int, minver, APOGEE_FC_VER_SIZE);
        if (FLAG()) NEXT_TO(int, maxver, APOGEE_FC_VER_SIZE);

        sxm_file_log("%d: %d(%d::%d)", i, pattern, minver, maxver);
    }

    ALIGN();
    sxm_file_log("Parser: err=%d e=%x b=%x bytesLeft=%d",
                 pkt->err, pkt->e, pkt->b, (pkt->e-pkt->b));
    if (pkt->e != pkt->b) {
        DEBUG_EXT("Excess Bytes:");
        DUMPB_EXT(pkt->b, (size_t)(pkt->e-pkt->b));
    }
}

void sxm_apogee_debug_print_BSADir() {
    uint i;

    sxm_file_log("BSA Dir %d {", service->bsaDirCount);
    for (i=0; i<service->bsaDirCount; i++) {
        sxm_file_log("  ind: %d", service->bsaDir[i].index);
        sxm_file_log("  off: %d", service->bsaDir[i].offset);
        sxm_file_log("  sig: %d", service->bsaDir[i].sig);
    }
    sxm_file_log("}");
}

void sxm_apogee_debug_start(ApogeeService *svc) {
    service = svc;
}

void sxm_apogee_debug_stop() {
    service = NULL;
}
#endif
