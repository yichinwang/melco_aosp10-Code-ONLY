/******************************************************************************/
/*                Copyright (c) Sirius XM Satellite Radio, Inc.               */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Satellite Radio, Inc.      */
/******************************************************************************/
/***************************************************************************//**
 * 
 * \file sxm_epg_protocol.c
 * \author Leslie French, Sergey Kotov
 * \date 8/20/2013
 *
 * Implementation of the bitstream decoder for Electronic Program Guide
 *
 ******************************************************************************/
#include "sxm_build.h"
#if SXM_USE_EPG

#define DEBUG_TAG "epg"

#include "sxm_epg_internal.h"

// Check that maximum number of days specified in the API header
// does not exceed maximum number of days supported by the protocol.
SIZE_GE_STATIC_ASSERT(EPG_NUM_DAYS_MAX, EPG_NUM_DAYS_TOTAL_MAX);

// Duration codes array. Index represents duration code, value - duration in minutes.
// According to the EPG Protocol Specification version 1.6:
// 0 - 30 minutes; 1 - 1 hour; 2 - 2 hours; 3 - 3 hours; 4 - 4 hours; 5 - 5 hours.
// Also see EPG_PEM_DUR_... definitions in the sxm_epg_internal.h
static uint durations[] = {30, 60, 120, 180, 240, 300};

static EpgService *service = NULL;

#ifdef SXM_DEBUG_PKT_METRICS
SXESDK_API uint epg_packets = 0;
SXESDK_API uint epg_bytes = 0;
#endif //#ifdef SXM_DEBUG_PKT_METRICS

#ifdef _DEBUG
// ==============================
// THIS SECTION IS FOR DEBUG ONLY
// ==============================

#include <stdarg.h>

// Extra log enabling/disabling
#define EPG_DBG_LOG_SCHEDULE_GRID       (0)
#define EPG_DBG_LOG_SEGMENT_POOLS       (0)
#define EPG_DBG_LOG_AU_POOLS            (0)

// Output formatting
#define EPG_DBG_SCHEDULE_COL_WIDTH      (20)
#define EPG_DBG_SEG_POOL_COL_WIDTH      (20)
#define EPG_DBG_AU_POOL_COL_WIDTH       (10)

#if EPG_DBG_LOG_SCHEDULE_GRID || EPG_DBG_LOG_SEGMENT_POOLS || EPG_DBG_LOG_AU_POOLS
static void dbgPrintColumn(uint colWidth, const char *format, ...)
{
    uint numPrinted = 0;
    uint numPaddingChars = 0;

    va_list args;
    va_start(args, format);

    // Print arguments
    numPrinted += (uint)sxm_printf(" ");
    numPrinted += (uint)vprintf(format, args);

    // Calculate number of padding characters
    if (colWidth > numPrinted)
    {
        numPaddingChars = colWidth - numPrinted;
    }

    // Print padding characters
    while (1 != numPaddingChars--)
    {
        sxm_putchar(' ');
    }

    sxm_putchar('|');

    va_end(args);

    return;
}

static void dbgPrintFooter(uint colWidth, byte numColumns)
{
    uint footerLen = numColumns * colWidth;

    while (0 != footerLen--)
    {
        sxm_putchar('-');
    }

    sxm_putchar('\n');
}
#endif

#if (EPG_DBG_LOG_SEGMENT_POOLS)
static void dbgPrintGridSegmentPool(const EpgGridSegment *pGridSegmentPool, uint numSegments)
{
    uint poolIdx = 0;

    sxm_printf("\nGRID POOL:\n");

    // Print header
    dbgPrintFooter(EPG_DBG_SEG_POOL_COL_WIDTH, 3);
    dbgPrintColumn(EPG_DBG_SEG_POOL_COL_WIDTH, "INDEX");
    dbgPrintColumn(EPG_DBG_SEG_POOL_COL_WIDTH, "EPOCH:VERSION-DAY");
    dbgPrintColumn(EPG_DBG_SEG_POOL_COL_WIDTH, "REF COUNT");
    sxm_printf("\n"); dbgPrintfooter(EPG_DBG_SEG_POOL_COL_WIDTH, 3);

    for (poolIdx = 0; poolIdx < numSegments; poolIdx++)
    {
        dbgPrintColumn(EPG_DBG_SEG_POOL_COL_WIDTH, "%u", poolIdx);

        if (0 != pGridSegmentPool[poolIdx].refCount)
        {
            dbgPrintColumn(EPG_DBG_SEG_POOL_COL_WIDTH, "%u:%u-%u",
                        pGridSegmentPool[poolIdx].scheduleEpoch,
                        pGridSegmentPool[poolIdx].segmentVersion,
                        pGridSegmentPool[poolIdx].day);

            dbgPrintColumn(EPG_DBG_SEG_POOL_COL_WIDTH, "%u",
                           pGridSegmentPool[poolIdx].refCount);
        }

        sxm_printf("\n"); dbgPrintfooter(EPG_DBG_SEG_POOL_COL_WIDTH, 3);
    }
}

static void dbgPrintStringTablesPool(const EpgStringTable *pStringTablePool, uint numStrTables)
{
    uint poolIdx = 0;

    sxm_printf("\nSTRING TABLE POOL:\n");

    // Print header
    dbgPrintFooter(EPG_DBG_SEG_POOL_COL_WIDTH, 3);
    dbgPrintColumn(EPG_DBG_SEG_POOL_COL_WIDTH, "INDEX");
    dbgPrintColumn(EPG_DBG_SEG_POOL_COL_WIDTH, "NUMBER OF STRINGS");
    dbgPrintColumn(EPG_DBG_SEG_POOL_COL_WIDTH, "REF COUNT");
    sxm_printf("\n"); dbgPrintfooter(EPG_DBG_SEG_POOL_COL_WIDTH, 3);

    for (poolIdx = 0; poolIdx < numStrTables; poolIdx++)
    {
        dbgPrintColumn(EPG_DBG_SEG_POOL_COL_WIDTH, "%u", poolIdx);

        if (0 != pStringTablePool[poolIdx].refCount)
        {
            dbgPrintColumn(EPG_DBG_SEG_POOL_COL_WIDTH, "%u",
                            pStringTablePool[poolIdx].numStrings);

            dbgPrintColumn(EPG_DBG_SEG_POOL_COL_WIDTH, "%u",
                            pStringTablePool[poolIdx].refCount);
        }

        sxm_printf("\n"); dbgPrintfooter(EPG_DBG_SEG_POOL_COL_WIDTH, 3);
    }
}
#else // #if (EPG_DBG_LOG_SEGMENT_POOLS)
#define dbgPrintGridSegmentPool(...)
#define dbgPrintStringTablesPool(...)
#endif // #if (EPG_DBG_LOG_SEGMENT_POOLS) ... #else ...

#if (EPG_DBG_LOG_SCHEDULE_GRID)
static void dbgSprintUsedStringTableNumbers(EpgGridSegment *pGridSegment, char *pDst)
{
    byte segNum = 0;

    for (segNum = 0; segNum < EPG_NUM_DAYS_TOTAL_MAX; segNum++)
    {
        if (EPG_INVALID_SEGMENT_POOL_INDEX !=
            pGridSegment->strTableIndexes[segNum])
        {
            pDst += sxm_printf(pDst, "%u ", segNum);
        }
    }
}

static void dbgPrintScheduleStatistics(EpgSchedule *pSchedule)
{
    byte segNum = 0;
    byte poolIndex = 0;
    EpgGridSegment *pGridSegment = NULL;
    char str[EPG_DBG_SCHEDULE_COL_WIDTH] = "---";

    // Print header
    sxm_printf("EPOCH: %u; VERSION: %u; SEGMENTS: %u of %u\n",
        pSchedule->epoch, pSchedule->version,
        pSchedule->numSegmentsAssembled,
        service->numSegmentsToRecieve);
    dbgPrintfooter(EPG_DBG_SCHEDULE_COL_WIDTH, 5);
    dbgPrintColumn(EPG_DBG_SCHEDULE_COL_WIDTH, "SEGMENT #");
    dbgPrintColumn(EPG_DBG_SCHEDULE_COL_WIDTH, "EPOCH:VERSION-DAY");
    dbgPrintColumn(EPG_DBG_SCHEDULE_COL_WIDTH, "GRID POOL INDEX");
    dbgPrintColumn(EPG_DBG_SCHEDULE_COL_WIDTH, "TEXT SEGMENTS");
    dbgPrintColumn(EPG_DBG_SCHEDULE_COL_WIDTH, "REF COUNT");
    sxm_printf("\n"); dbgPrintfooter(EPG_DBG_SCHEDULE_COL_WIDTH, 5);

    for (segNum = 0; segNum < service->numSegmentsToRecieve; segNum++)
    {
        // 1st column
        dbgPrintColumn(EPG_DBG_SCHEDULE_COL_WIDTH, "SEGMENT %u", segNum);

        poolIndex = pSchedule->gridSegmentIndexes[segNum];
        if (poolIndex == EPG_INVALID_SEGMENT_POOL_INDEX)
        {
            // 2nd column
            dbgPrintColumn(EPG_DBG_SCHEDULE_COL_WIDTH, "---");
            sxm_printf("\n"); dbgPrintfooter(EPG_DBG_SCHEDULE_COL_WIDTH, 2);
            continue;
        }

        pGridSegment = &service->gridSegmentPool[poolIndex];

        // 2nd column: Segment's version-number (epoch)
        dbgPrintColumn(EPG_DBG_SCHEDULE_COL_WIDTH, "%u:%u-%u",
                       pGridSegment->scheduleEpoch,
                       pGridSegment->segmentVersion,
                       pGridSegment->day);

        // 3rd column: Segments's pool index
        dbgPrintColumn(EPG_DBG_SCHEDULE_COL_WIDTH, "%u", poolIndex);

        // 4th column: Used strings segments
        dbgSprintUsedStringTableNumbers(pGridSegment, str);
        dbgPrintColumn(EPG_DBG_SCHEDULE_COL_WIDTH, "%s", str);

        // 5th column: Reference count
        dbgPrintColumn(EPG_DBG_SCHEDULE_COL_WIDTH, "%u",
                       pGridSegment->refCount);

        sxm_printf("\n"); dbgPrintfooter(EPG_DBG_SCHEDULE_COL_WIDTH, 5);
    }
}
#else // #if (EPG_DBG_LOG_SCHEDULE_GRID)
#define dbgPrintScheduleStatistics(...)
#endif // #if (EPG_DBG_LOG_SCHEDULE_GRID) ... #else ...

#if (EPG_DBG_LOG_AU_POOLS)
static void dbgPrintAuPool(byte index)
{
    uint segNum = 0;
    EpgAuPoolIndex *pIndex =
        &(service->pCycleData->uIndex.index[index]);

    // Print header
    sxm_printf("\nAU POOL[%u] (EPOCH: %u; VERSION: %u; SEGMENTS: %u):\n",
        index, pIndex->epoch, pIndex->version, pIndex->numSegmentsReady);
    dbgPrintFooter(EPG_DBG_AU_POOL_COL_WIDTH, 3);
    dbgPrintColumn(EPG_DBG_AU_POOL_COL_WIDTH, "SEG#");
    dbgPrintColumn(EPG_DBG_AU_POOL_COL_WIDTH, "GRID");
    dbgPrintColumn(EPG_DBG_AU_POOL_COL_WIDTH, "TEXT");
    sxm_printf("\n"); dbgPrintfooter(EPG_DBG_AU_POOL_COL_WIDTH, 3);

    for (segNum = 0; segNum < EPG_NUM_DAYS_TOTAL_MAX; segNum++)
    {
        // Print segment index
        dbgPrintColumn(EPG_DBG_AU_POOL_COL_WIDTH, "%u", segNum);
        // Print number of grid AUs
        dbgPrintColumn(EPG_DBG_AU_POOL_COL_WIDTH, "%u/%u",
            pIndex->segmentIndex[segNum].numGridAuSaved,
            pIndex->segmentIndex[segNum].numGridAuTotal);
        // Print number of text AUs
        dbgPrintColumn(EPG_DBG_AU_POOL_COL_WIDTH, "%u/%u",
            pIndex->segmentIndex[segNum].numTextAuSaved,
            pIndex->segmentIndex[segNum].numTextAuTotal);
        // Print footer
        sxm_printf("\n"); dbgPrintfooter(EPG_DBG_AU_POOL_COL_WIDTH, 3);
    }
}

static void dbgPrintAuPools(void)
{
    byte i = 0;

    for (i = 0; i < EPG_NUM_AU_POOLS; i++)
    {
        dbgPrintAuPool(i);
    }
}
#else // #if (EPG_DBG_LOG_AU_POOLS)
#define dbgPrintAuPool(...)
#define dbgPrintAuPools(...)
#endif // #if (EPG_DBG_LOG_AU_POOLS) ... #else ...

static void dbgPrintStatistics(void)
{
#if (EPG_DBG_LOG_SCHEDULE_GRID)
    // Print Current Schedule
    sxm_printf("\nCURRENT SCHEDULE:\n");
    dbgPrintScheduleStatistics(&service->currentSchedule);

    // Print Processing Schedule
    sxm_printf("\nPROCESSING SCHEDULE:\n");
    dbgPrintScheduleStatistics(&service->processingSchedule);
#endif // #if (EPG_DBG_LOG_SCHEDULE_GRID)

#if (EPG_DBG_LOG_SEGMENT_POOLS)
    // Print GRID Pool
    dbgPrintGridSegmentPool(service->gridSegmentPool,
                            service->numgGridSegmentsMax);

    // Print String Table Pool
    dbgPrintStringTablesPool(service->stringTablePool,
                             service->numStringTablesMax);
#endif // #if (EPG_DBG_LOG_SEGMENT_POOLS)

#if (EPG_DBG_LOG_AU_POOLS)
    // Print AU Pool statistics
    dbgPrintAuPools();
#endif // #if (EPG_DBG_LOG_AU_POOLS)
}
#else // #ifdef _DEBUG
#define dbgPrintAuPools(...)
#define dbgPrintStatistics(...)
#endif // #ifdef _DEBUG ... else ...

/******************************************************************************
 *                                                                            *
 *            Slot Manager                                                    *
 *            ============                                                    *
 *                                                                            *
 ******************************************************************************/

#define EPG_DAY_TIME_TO_UTC_TIME(_epoch, _day, _dayTime) \
        ((((SXMTime_t)(_epoch) + (_day)) * SECONDS_IN_DAY) + (_dayTime))

#ifdef SXM_EXT_LOGGING
/* Previous function protoype declaration */
static void cleanAuPool(EpgAuPoolIndex *pIndex);

/* Function returns the last program event for day and sid */
static EpgProgramSlot * getLastProgramEvent(byte day,
                                            ushort serviceId,
                                            ushort *pProgIdx)
{
    byte gridSegmentIndex =
        service->processingSchedule.gridSegmentIndexes[day];
    EpgGridSegment *pGridSegment =
        &service->gridSegmentPool[gridSegmentIndex];
    EpgChannelSlot *pChanSlot =
        &pGridSegment->chanSlot[serviceId];

    if (pChanSlot->numProgs > 0)
    {
        *pProgIdx = (ushort)(pChanSlot->numProgs - 1);
        return pChanSlot->progSlot[*pProgIdx];
    }

    return NULL;
}

/* Function checks if there is a time gap between two programs
   and outputs debug warning message is the gap is discovered. */
static void checkProgramTimeGap(ushort serviceId,
    byte prevProgDay, ushort prevProgIdx, EpgProgramSlot *pPrevProgSlot,
    byte nextProgDay, ushort nextProgIdx, EpgProgramSlot *pNextProgSlot)
{
    SXMTime_t prevProgTime =
        EPG_DAY_TIME_TO_UTC_TIME(service->processingSchedule.epoch,
                                 prevProgDay, pPrevProgSlot->time);
    SXMTime_t nextProgTime =
        EPG_DAY_TIME_TO_UTC_TIME(service->processingSchedule.epoch,
                                 nextProgDay, pNextProgSlot->time);
    SXMTime_t timeGap =
        nextProgTime - (prevProgTime + pPrevProgSlot->duration);

    if (0 != timeGap)
    {
        SXMTime prevProgDecodedTime;
        SXMTime nextProgDecodedTime;

        sxm_time_decode(prevProgTime, &prevProgDecodedTime);
        sxm_time_decode(nextProgTime, &nextProgDecodedTime);

        WARN_PKT("Gap detected (sid %u): "
                 "program #%u day %u time %u (%02u/%02u/%04u %02u:%02u:%02u) duration %u seconds (%02uh%02um%02us)"
                 " --> %u seconds (%02uh%02um%02us) -->"
                 "program #%u day %u time %u (%02u/%02u/%04u %02u:%02u:%02u) duration %u seconds (%02uh%02um%02us)",
                 serviceId,
                 /* Previous Program */
                 prevProgIdx, prevProgDay, pPrevProgSlot->time,
                 prevProgDecodedTime.mon, prevProgDecodedTime.day, prevProgDecodedTime.year,
                 prevProgDecodedTime.hour, prevProgDecodedTime.min, prevProgDecodedTime.sec,
                 pPrevProgSlot->duration, pPrevProgSlot->duration / SECONDS_IN_HOUR,
                 (pPrevProgSlot->duration % SECONDS_IN_HOUR) / SECONDS_IN_MINUTE,
                 (pPrevProgSlot->duration % SECONDS_IN_HOUR) % SECONDS_IN_MINUTE,
                 /* Time Gap value */
                 timeGap, timeGap / SECONDS_IN_HOUR,
                 (timeGap % SECONDS_IN_HOUR) / SECONDS_IN_MINUTE,
                 (timeGap % SECONDS_IN_HOUR) % SECONDS_IN_MINUTE,
                 /* Next Program */
                 nextProgIdx, nextProgDay, pNextProgSlot->time,
                 nextProgDecodedTime.mon, nextProgDecodedTime.day, nextProgDecodedTime.year,
                 nextProgDecodedTime.hour, nextProgDecodedTime.min, nextProgDecodedTime.sec,
                 pNextProgSlot->duration, pNextProgSlot->duration / SECONDS_IN_HOUR,
                 (pNextProgSlot->duration % SECONDS_IN_HOUR) / SECONDS_IN_MINUTE,
                 (pPrevProgSlot->duration % SECONDS_IN_HOUR) % SECONDS_IN_MINUTE);
    }

    return;
}

/* Function checks schedule integrity for specified day and sid
   and outputs debug warning message is the time gap is discovered. */
static void checkScheduleIntegrity(byte day, ushort serviceId)
{
    byte gridSegmentIndex =
        service->processingSchedule.gridSegmentIndexes[day];
    EpgGridSegment *pGridSegment =
        &service->gridSegmentPool[gridSegmentIndex];
    EpgChannelSlot *pChanSlot =
        &pGridSegment->chanSlot[serviceId];
    ushort nextProgIdx = 0;
    EpgProgramSlot *pNextProgSlot;
    EpgProgramSlot *pPrevProgSlot;

    if (0 == pChanSlot->numProgs)
    {
        WARN_PKT("No programs found for day %u sid %u", day, serviceId);
        return;
    }

    pNextProgSlot = pChanSlot->progSlot[nextProgIdx];

    /* Check for a gap between the first event in the current day
       and the last event from the previos day */
    if (day > 0)
    {
        ushort prevProgIdx;

        pPrevProgSlot = getLastProgramEvent((byte)(day - 1),
                                            serviceId, &prevProgIdx);
        if (NULL != pPrevProgSlot)
        {
            checkProgramTimeGap(serviceId,
                                (byte)(day - 1), prevProgIdx, pPrevProgSlot,
                                day, nextProgIdx, pNextProgSlot);
        }
        else
        {
            WARN_PKT("No programs found for day %u sid %u", day - 1, serviceId)
        }
    }

    nextProgIdx++;

    while (nextProgIdx < pChanSlot->numProgs)
    {
        pPrevProgSlot = pChanSlot->progSlot[nextProgIdx - 1];
        pNextProgSlot = pChanSlot->progSlot[nextProgIdx];

        checkProgramTimeGap(serviceId,
                            day, (ushort)(nextProgIdx - 1), pPrevProgSlot,
                            day, nextProgIdx, pNextProgSlot);

        nextProgIdx++;
    }

    return;
}
#endif /* #ifdef SXM_EXT_LOGGING */

// Returns newly allocated slot
static EpgProgramSlot *allocProgSlot(EpgSchedule *pSchedule,
                                     ushort serviceId,
                                     byte day,
                                     uint time)
{
    EpgGridSegment *pGridSegment =
        &service->gridSegmentPool[pSchedule->gridSegmentIndexes[day]];
    EpgChannelSlot *pChanSlot = &pGridSegment->chanSlot[serviceId];
    int i, j;

    if (pChanSlot->numProgs >= EPG_NUM_CHAN_PROG_IN_DAY_MAX)
    {
        ERROR_PKT("Max number of slots exceeded for DAY: %u, SID: %u",
                  day, serviceId);
        return NULL;
    }

    for (i = 0; i < pChanSlot->numProgs; i++)
    {
        if (pChanSlot->progSlot[i]->time == time)
        {
            // Return error if program already exists
            ERROR_PKT("Program slot already exists for "
                "DAY: %u, SID: %u, Time: %u (%02uh%02um%02us)",
                day, serviceId, time, time / SECONDS_IN_HOUR,
                (time % SECONDS_IN_HOUR) / SECONDS_IN_MINUTE,
                (time % SECONDS_IN_HOUR) % SECONDS_IN_MINUTE);
            return NULL;
        }
        else if (pChanSlot->progSlot[i]->time > time)
        {
            // Sort slots by time (move later programs to the tail)
            for (j = pChanSlot->numProgs; j > i; j--)
            {
                pChanSlot->progSlot[j] = pChanSlot->progSlot[j - 1];
            }
            break;
        }
    }

    // Check if there is available heap slot
    if (pGridSegment->slotHeapPointer >= EPG_NUM_PROG_IN_DAY_MAX)
    {
        // This is critical error which never must happen.
        ERROR_PKT("Program Slot Heap is full");
        return NULL;
    }

    // Assign next available slot
    pChanSlot->progSlot[i] = &pGridSegment->slotheap[pGridSegment->slotHeapPointer++];
    memset(pChanSlot->progSlot[i], 0, sizeof(EpgProgramSlot));
    pChanSlot->progSlot[i]->time = time;
    pChanSlot->numProgs++;

    return pChanSlot->progSlot[i];
}

// Returns copy of existing slot found by Series ID or NULL if not found.
static EpgProgramSlot *getProgSlotCopyBySeriesId(EpgSchedule *pSchedule,
                                                 ushort serviceId,
                                                 byte day,
                                                 uint seriesId,
                                                 uint time)
{
    byte dayNum = 0;
    byte progNum = 0;
    EpgGridSegment *pGridSegment = NULL;
    EpgChannelSlot *pChanSlot = NULL;

    // Find already allocated slot by Series ID
    for (dayNum = 0; dayNum <= day; dayNum++)
    {
        pGridSegment =
            &service->gridSegmentPool[pSchedule->gridSegmentIndexes[dayNum]];
        pChanSlot = &pGridSegment->chanSlot[serviceId];

        for (progNum = 0; progNum < pChanSlot->numProgs; progNum++)
        {
            if (pChanSlot->progSlot[progNum]->seriesId == seriesId)
            {
                // Create slot copy
                EpgProgramSlot *pNewSlot =
                    allocProgSlot(pSchedule, serviceId, day, time);
                if (pNewSlot != NULL)
                {
                    *pNewSlot = *(pChanSlot->progSlot[progNum]);
                    pNewSlot->time = time;
                }

                return pNewSlot;
            }
        }
    }

    ERROR_PKT("No program found by Series ID %u "
        "for day %u sid %u time %u (%02uh%02um%02us)",
        seriesId, day, serviceId, time,
        time / SECONDS_IN_HOUR,
        (time % SECONDS_IN_HOUR) / SECONDS_IN_MINUTE,
        (time % SECONDS_IN_HOUR) % SECONDS_IN_MINUTE);

    return NULL;
}

// Returns existing slot by start time or NULL if not found.
static EpgProgramSlot *findProgSlotByTime(EpgSchedule *pSchedule,
                                          ushort serviceId,
                                          byte day,
                                          uint time)
{
    EpgGridSegment *pGridSegment =
        &service->gridSegmentPool[pSchedule->gridSegmentIndexes[day]];
    EpgChannelSlot *pChanSlot = &pGridSegment->chanSlot[serviceId];
    int i = 0;

    for (i = 0; i < pChanSlot->numProgs; i++)
    {
        if (pChanSlot->progSlot[i]->time == time)
        {
            // Return found slot
            return pChanSlot->progSlot[i];
        }
     }

    // No slot is found
    return NULL;
}

// Returns existing slot by time between start time and end time
// or NULL if not found.
static EpgProgramSlot *findProgSlotWithinTime(EpgSchedule *pSchedule,
                                              ushort serviceId,
                                              byte day,
                                              uint time)
{
    EpgGridSegment *pGridSegment = NULL;
    EpgChannelSlot *pChanSlot = NULL;
    int dayNum = day;
    int progNum = 0;

    // Program can have duration up to 42 hours
    // so we need to calculate start day for searching.
    dayNum -= EPG_DURATION_MINUTES_MAX / MINUTES_IN_DAY + 1;
    if (dayNum < 0)
    {
        dayNum = 0;
    }

    // Calculate consecutive time value
    time += (uint)(day * SECONDS_IN_DAY);

    // Iterate through several segments
    while (dayNum <= day)
    {
        pGridSegment =
            &service->gridSegmentPool[pSchedule->gridSegmentIndexes[dayNum]];
        pChanSlot = &pGridSegment->chanSlot[serviceId];

        progNum = 0;

        while (progNum < pChanSlot->numProgs)
        {
            // Calculate consecutive program time value
            uint progTime =
                (uint)(dayNum * SECONDS_IN_DAY) +
                pChanSlot->progSlot[progNum]->time;

            if (time >= progTime &&
                time <= (progTime +
                         pChanSlot->progSlot[progNum]->duration))
            {
                // Return found slot
                return pChanSlot->progSlot[progNum];
            }

            progNum++;
        }

        dayNum++;
    }

    // No slot is found
    return NULL;
}

static int addProgramCopy(EpgSchedule *pSchedule,
                          ushort serviceId,
                          byte day,
                          EpgProgramSlot *pProgSlot,
                          uint time)
{
    EpgProgramSlot *pNewProgSlot =
        allocProgSlot(pSchedule, serviceId, day, time);
    if (pNewProgSlot == NULL)
    {
        ERROR_PKT("Failed to add program copy"
            " for day %u sid %u time %u (%02uh%02um%02us)",
            day, serviceId, time, time / SECONDS_IN_HOUR,
            (time % SECONDS_IN_HOUR) / SECONDS_IN_MINUTE,
            (time % SECONDS_IN_HOUR) % SECONDS_IN_MINUTE);
        return SXM_E_ERROR;
    }

    *pNewProgSlot = *pProgSlot;
    pNewProgSlot->time = time;

    return SXM_E_OK;
}

static int addExtraProgramInstances(EpgSchedule *pSchedule,
                                    EpgProgramSlot *pProgSlot,
                                    ushort serviceId,
                                    byte day,
                                    uint *startTimes,
                                    ushort numStartTimes,
                                    uint dailyRepeat)
{
    int rc = SXM_E_OK;
    uint startTimeCounter = 0;
    // Set original program start time first
    uint newStartTime = pProgSlot->time;
    byte extraDayCounter = 0;

    // Add additional program instances
    // depending on additional start times and daily repeat presence.

    do // while (startTimeCounter <= numStartTimes)
    {
        // Add additional program instances to the current channel
        // in subsequent segments if daily repeat is defined.
        // Each bit means subsequent day after the current day.
        if (dailyRepeat != 0)
        {
            extraDayCounter = 1;
            while (extraDayCounter < (pSchedule->numSegmentsAllocated - day))
            {
                // Check if program instance should be added to a certain day
                if ((dailyRepeat & (1U << (uint)(extraDayCounter - 1))) != 0)
                {
                    byte extraDayNumber = (byte)(day + extraDayCounter);

                    byte extraDayGridSegmentIndex =
                        pSchedule->gridSegmentIndexes[extraDayNumber];
                    EpgGridSegment *pExtraDayGridSegment =
                        &service->gridSegmentPool[extraDayGridSegmentIndex];

                    byte strTableIndex = pSchedule->stringTableIndexes[day];

                    rc = addProgramCopy(pSchedule,
                                        serviceId,
                                        extraDayNumber,
                                        pProgSlot,
                                        newStartTime);
                    if (rc != SXM_E_OK)
                    {
                        return rc;
                    }

                    DEBUG_PKT("Added extra program instance "
                        "for day: %u, sid: %u, time: %u (%02uh%02um%02us)",
                        extraDayNumber, serviceId, newStartTime,
                        newStartTime / SECONDS_IN_HOUR,
                        (newStartTime % SECONDS_IN_HOUR) / SECONDS_IN_MINUTE,
                        (newStartTime % SECONDS_IN_HOUR) % SECONDS_IN_MINUTE);

                    // Here we have to update grid<->text segments references.
                    // Subsequent segment uses this segment's string table.
                    pExtraDayGridSegment->strTableIndexes[day] = strTableIndex;
                }

                extraDayCounter++;
            };
        }

        if (startTimeCounter == numStartTimes)
        {
            // No more additional times are defined
            break;
        }

        // Calculate start time for additional program instance in the current segment.
        newStartTime = startTimes[startTimeCounter];

        // Add program instance to the current channel in the current segment
        rc = addProgramCopy(pSchedule,
                            serviceId,
                            day,
                            pProgSlot,
                            newStartTime);
        if (rc != SXM_E_OK)
        {
           return rc;
        }

        DEBUG_PKT("Added extra program instance "
            "for day: %u, sid: %u, time: %u (%02uh%02um%02us)",
            day, serviceId, newStartTime,
            newStartTime / SECONDS_IN_HOUR,
            (newStartTime % SECONDS_IN_HOUR) / SECONDS_IN_MINUTE,
            (newStartTime % SECONDS_IN_HOUR) % SECONDS_IN_MINUTE);

        startTimeCounter++;

    } while (startTimeCounter <= numStartTimes);

    return SXM_E_OK;
}

/******************************************************************************
 *                                                                            *
 *            Field Decoding                                                  *
 *            ==============                                                  *
 *                                                                            *
 ******************************************************************************/

static int extractServiceId(SXMBitBuff *pkt, ushort *pServiceId)
{
    int sinc = 0;
    ushort sid = 0;

    // Service ID increment
    NEXT_TO(int, sinc, EPG_PEB_HEADER_SINC_BITLEN);
    if (pkt->err != 0)
    {
        ERROR_PKT("Failed to read SINC");
        return -1;
    }

    // Set new SID value
    switch (sinc)
    {
    case EPG_PEB_HEADER_SINC_CODE_ABSOLUTE:
        NEXT_TO(ushort, sid, EPG_PEB_HEADER_SID_BITLEN);
        if (pkt->err != 0)
        {
            ERROR_PKT("Failed to read SID");
            sinc = -1;
            break;
        }
        DEBUG_PKT("SINC: Absolute SID: %u", sid);
        *pServiceId = sid;
        break;

    case EPG_PEB_HEADER_SINC_CODE_INC_OF_ONE:
        DEBUG_PKT("SINC: Inc 1 SID: %u + 1 = %u",
                  *pServiceId, (*pServiceId) + 1);
        (*pServiceId)++;
        break;

    case EPG_PEB_HEADER_SINC_CODE_INC_OF_TWO:
        DEBUG_PKT("SINC: Inc 2 SID: %u + 2 = %u",
                  *pServiceId, (*pServiceId) + 2);
        (*pServiceId)++;
        (*pServiceId)++;
        break;

    case EPG_PEB_HEADER_SINC_CODE_END_OF_LIST:
        DEBUG_PKT("SINC: END OF LIST");
        break;

    default:
        ERROR_PKT("Invalid SINC value: %d", sinc);
        sinc = -1;
        break;
    }

    return sinc;
}

static int extractProgramFlags(SXMBitBuff *pkt, ushort *pFlags)
{
    ushort flags1 = EPG_PEM_FLAGS_UNDEFINED;
    ushort flags2 = EPG_PEM_FLAGS_UNDEFINED;
    byte valid = 0;

    // FLAGS1
    if (FLAG())
    {
        NEXT_TO(ushort, flags1, EPG_PEM_FLAGS1_BITLEN);
        valid = 1;
    }
    // FLAGS2
    if (FLAG())
    {
        NEXT_TO(ushort, flags2, EPG_PEM_FLAGS2_BITLEN);
        flags1 = (ushort)(flags1 | (flags2 << EPG_PEM_FLAGS1_BITLEN));
        valid = 1;
    }

    if (pkt->err != 0)
    {
        ERROR_PKT("Failed to read FLAGS");
        return SXM_E_ERROR;
    }

    if (valid)
    {
        *pFlags = flags1;
    }
    else
    {
        *pFlags = EPG_PEM_FLAGS_INVALID;
    }

    return SXM_E_OK;
}

static void parseProgramFlags(ushort flags, SXMEPGProgram *pProgram)
{
    pProgram->flags = EPG_PROGRAM_FLAG_UNDEFINED;
    pProgram->eRecordingOption = EPG_PROGRAM_RECORD_UNDEFINED;

    // Set Program Flags
    if ((flags & EPG_PEM_FLAGS_FEATURED) == EPG_PEM_FLAGS_FEATURED)
    {
        pProgram->flags |= EPG_PROGRAM_FLAG_FEATURED;
    }
    if ((flags & EPG_PEM_FLAGS_HIGHLIGHTED) == EPG_PEM_FLAGS_HIGHLIGHTED)
    {
        pProgram->flags |= EPG_PROGRAM_FLAG_HIGHLIGHTED;
    }
    if ((flags & EPG_PEM_FLAGS_LIVE) == EPG_PEM_FLAGS_LIVE)
    {
        pProgram->flags |= EPG_PROGRAM_FLAG_LIVE;
    }
    if ((flags & EPG_PEM_FLAGS_NEW_THIS) == EPG_PEM_FLAGS_NEW_THIS)
    {
        pProgram->flags |= EPG_PROGRAM_FLAG_NEW_THIS;
    }

    // Set recording options
    switch ((flags & EPG_PEM_FLAGS_RECORD_BIT_MASK))
    {
        case EPG_PEM_FLAGS_RECORD_ALWAYS:
            pProgram->eRecordingOption = EPG_PROGRAM_RECORD_ALWAYS;
            break;
        case EPG_PEM_FLAGS_RECORD_RESTRICTED:
            pProgram->eRecordingOption = EPG_PROGRAM_RECORD_RESTRICTED;
            break;
        case EPG_PEM_FLAGS_RECORD_APPROVED:
            pProgram->eRecordingOption = EPG_PROGRAM_RECORD_APPROVED;
            break;
        case EPG_PEM_FLAGS_RECORD_NONE:
            pProgram->eRecordingOption = EPG_PROGRAM_RECORD_NONE;
            break;
        default:
            break;
    }

    return;
}

static int extractDuration(SXMBitBuff *pkt,
                           uint *pDuration,
                           uint time,
                           byte mandatory)
{
    int duration = -1;

    // Read duration code
    if (mandatory != 0)
    {
        NEXT_TO(int, duration, EPG_PEM_DUR_BITLEN);
    }
    else if (FLAG())
    {
        NEXT_TO(int, duration, EPG_PEM_DUR_BITLEN);
    }
    if (pkt->err != 0)
    {
        ERROR_PKT("Failed to read DUR");
        return SXM_E_ERROR;
    }

    if (duration == -1)
    {
        DEBUG_PKT("Duration is not specified. Set to 0");
        *pDuration = 0;
        return SXM_E_OK;
    }

    DEBUG_PKT("Duration code: %d", duration);

    if (duration == EPG_PEM_DUR_ESCAPE_TO_ODUR)
    {
        // Read optional duration
        NEXT_TO(int, duration, EPG_PEM_ODUR_BITLEN);
        if (pkt->err != 0)
        {
            ERROR_PKT("Failed to read ODUR");
            return SXM_E_ERROR;
        }

        // Convert value from LSB to seconds
        *pDuration =
            (uint)(duration * EPG_PEM_ODUR_LSB_VALUE * SECONDS_IN_MINUTE);

        DEBUG_PKT("Optional Duration: %d lsb"
            " (%u seconds (%02uh%02um%02us))",
            duration, *pDuration, *pDuration / SECONDS_IN_HOUR,
            (*pDuration % SECONDS_IN_HOUR) / SECONDS_IN_MINUTE,
            (*pDuration % SECONDS_IN_HOUR) % SECONDS_IN_MINUTE);
    }
    else if (duration == EPG_PEM_DUR_END_OF_SEGMENT)
    {
        // Calculate to the end of day
        *pDuration = SECONDS_IN_DAY - time;
    }
    else if (duration < EPG_PEM_DUR_END_OF_SEGMENT)
    {
        // Get from duration code
        *pDuration = durations[duration] * SECONDS_IN_MINUTE;
    }

    DEBUG_PKT("Duration: %u (%02uh%02um%02us)",
        *pDuration, *pDuration / SECONDS_IN_HOUR,
        (*pDuration % SECONDS_IN_HOUR) / SECONDS_IN_MINUTE,
        (*pDuration % SECONDS_IN_HOUR) % SECONDS_IN_MINUTE);

    return SXM_E_OK;
}

static int extractAdditionalTimes(SXMBitBuff *pkt, uint *pTimes)
{
    int numTimes = 0;
    int count = 0;
    uint readVal = 0;

    // Number of Additional Start Times
    if (FLAG())
    {
        NEXT_TO(int, numTimes, EPG_PEM_STNUM_BITLEN) + 1;
    }
    if (pkt->err != 0)
    {
        ERROR_PKT("Failed to read STNUM");
        return -1;
    }

    DEBUG_PKT("Additional start times count: %d", numTimes);

    // Read all additional start times of the program
    for (count = 0; count < numTimes; count++)
    {
        NEXT(readVal, EPG_PEM_START_BITLEN);
        if (pkt->err != 0)
        {
            ERROR_PKT("Failed to read START time[%d]", count);
            return -1;
        }

        // Convert from LSB to seconds
        pTimes[count] =
            readVal * EPG_PEM_START_LSB_VALUE * SECONDS_IN_MINUTE;

        DEBUG_PKT("Additional start time[%d] = %u lsb"
            " (%u seconds (%02uh%02um%02us))",
            count, readVal, pTimes[count],
            pTimes[count] / SECONDS_IN_HOUR,
            (pTimes[count] % SECONDS_IN_HOUR) / SECONDS_IN_MINUTE,
            (pTimes[count] % SECONDS_IN_HOUR) % SECONDS_IN_MINUTE);
    }

    return numTimes;
}

static int extractTopics(SXMBitBuff *pkt, ushort *pTopics)
{
    int numTopics = 0;

    if (FLAG())
    {
        int i;

        NEXT_TO(int, numTopics, EPG_PEM_TCNT_BITLEN) + 1;
        for (i = 0; i < numTopics; i++)
        {
            NEXT_TO(ushort, pTopics[i], service->extract.topicIdSize);
        }
    }

    if (pkt->err != 0)
    {
        ERROR_PKT("Failed to read topics");
        numTopics = -1;
    }

    return numTopics;
}

static int extractPemFull(SXMBitBuff *pkt,
                          ushort serviceId,
                          byte day,
                          uint *pTime)
{
    // Get newly allocated slot
    EpgProgramSlot *pProgSlot = allocProgSlot(&service->processingSchedule,
                                              serviceId, day, *pTime);
    int rc = SXM_E_OK;
    uint startTimes[EPG_NUM_ADDITIONAL_START_TIMES_MAX];
    ushort numStartTimes = 0;
    uint daylyRepeat = 0;

    if (pProgSlot == NULL)
    {
        ERROR_PKT("Failed to add new program slot for "
            "day: %u, sid: %u, time: %u (%02uh%02um%02us)",
            day, serviceId, *pTime, *pTime / SECONDS_IN_HOUR,
            (*pTime % SECONDS_IN_HOUR) / SECONDS_IN_MINUTE,
            (*pTime % SECONDS_IN_HOUR) % SECONDS_IN_MINUTE);
        return SXM_E_ERROR;
    }

    // Series ID
    if (FLAG())
    {
        NEXT(pProgSlot->seriesId, service->extract.serIdSize);
    }
    else
    {
        pProgSlot->seriesId = EPG_INVALID_UINT_ID;
    }

    // Program ID
    NEXT(pProgSlot->programId, service->extract.progIdSize);
    if (0 != pkt->err)
    {
        ERROR_PKT("Failed to read Program Id for "
            "day: %u, sid: %u, time: %u (%02uh%02um%02us)",
            day, serviceId, *pTime, *pTime / SECONDS_IN_HOUR,
            (*pTime % SECONDS_IN_HOUR) / SECONDS_IN_MINUTE,
            (*pTime % SECONDS_IN_HOUR) % SECONDS_IN_MINUTE);
        return SXM_E_ERROR;
    }

    // Program flags
    rc = extractProgramFlags(pkt, &pProgSlot->flags);
    if (rc != SXM_E_OK)
    {
        return rc;
    }
    if (pProgSlot->flags == EPG_PEM_FLAGS_INVALID)
    {
        // For FULL event there could be no INVALID flags
        pProgSlot->flags = EPG_PEM_FLAGS_UNDEFINED;
    }

    // Duration (mandatory)
    rc = extractDuration(pkt, &pProgSlot->duration, *pTime, 1);
    if (rc != SXM_E_OK)
    {
        return rc;
    }

    // Short name index
    NEXT(pProgSlot->progNameShortIdx, service->extract.textIndexSize);
    pProgSlot->progNameShortIdx |=
        (uint)service->processingSchedule.stringTableIndexes[day]
            << EPG_TEXT_SEGMENT_INDEX_OFFSET;

    // Long name index
    if (FLAG())
    {
        NEXT(pProgSlot->progNameLongIdx, service->extract.textIndexSize);
        pProgSlot->progNameLongIdx |=
            (uint)service->processingSchedule.stringTableIndexes[day]
                << EPG_TEXT_SEGMENT_INDEX_OFFSET;
    }
    else
    {
        pProgSlot->progNameLongIdx = EPG_INVALID_UINT_ID;
    }

    // Series description index
    if (FLAG())
    {
        NEXT(pProgSlot->seriesDescIdx, service->extract.textIndexSize);
        pProgSlot->seriesDescIdx |=
            (uint)service->processingSchedule.stringTableIndexes[day]
                << EPG_TEXT_SEGMENT_INDEX_OFFSET;
    }
    else
    {
        pProgSlot->seriesDescIdx = EPG_INVALID_UINT_ID;
    }

    // Program description index
    if (FLAG())
    {
        NEXT(pProgSlot->progDescIdx, service->extract.textIndexSize);
        pProgSlot->progDescIdx |=
            (uint)service->processingSchedule.stringTableIndexes[day]
                << EPG_TEXT_SEGMENT_INDEX_OFFSET;
    }
    else
    {
        pProgSlot->progDescIdx = EPG_INVALID_UINT_ID;
    }

    // Original date
    if (FLAG())
    {
        NEXT(pProgSlot->originalDate, EPG_PEM_ORIGIN_BITLEN);
    }
    else
    {
        pProgSlot->originalDate = EPG_INVALID_UINT_ID;
    }

    // Additional start times
    rc = extractAdditionalTimes(pkt, startTimes);
    if (rc < 0)
    {
        return SXM_E_ERROR;
    }
    numStartTimes = (ushort)rc;

    // Daily repeat indicator
    if (FLAG())
    {
        NEXT(daylyRepeat, EPG_PEM_DAY_BITLEN);
    }

    // Topics
    rc = extractTopics(pkt, pProgSlot->topics);
    if (rc < 0)
    {
        return SXM_E_ERROR;
    }
    pProgSlot->numTopics = (byte)rc;

    // Extra data (skip as not required)
    if (FLAG())
    {
        int byteCount = 0;

        NEXT_TO_ADD(int, byteCount, EPG_PEM_EXTCNT_BITLEN, 1);
        SKIP(byteCount * SXM_ARCH_BITS_IN_BYTE);
    }

    if (pkt->err != 0)
    {
        ERROR_PKT("Failed to read extra data for "
            "day: %u, sid: %u, time: %u (%02uh%02um%02us), programId: %u",
            day, serviceId, *pTime, *pTime / SECONDS_IN_HOUR,
            (*pTime % SECONDS_IN_HOUR) / SECONDS_IN_MINUTE,
            (*pTime % SECONDS_IN_HOUR) % SECONDS_IN_MINUTE,
            pProgSlot->programId);
        return SXM_E_ERROR;
    }

    // Add extra program instances if required
    rc = addExtraProgramInstances(&service->processingSchedule,
                                  pProgSlot,
                                  serviceId,
                                  day,
                                  startTimes,
                                  numStartTimes,
                                  daylyRepeat);
    if (rc != SXM_E_OK)
    {
        ERROR_PKT("Failed to add extra program instances for "
            "day: %u, sid: %u, time: %u (%02uh%02um%02us), programId: %u",
            day, serviceId, *pTime, *pTime / SECONDS_IN_HOUR,
            (*pTime % SECONDS_IN_HOUR) / SECONDS_IN_MINUTE,
            (*pTime % SECONDS_IN_HOUR) % SECONDS_IN_MINUTE,
            pProgSlot->programId);
        return rc;
    }

    // Update time
    *pTime += pProgSlot->duration;

    return SXM_E_OK;
}

static int extractPemModify(SXMBitBuff *pkt,
                            ushort serviceId,
                            byte day,
                            uint *pTime)
{
    // Find already allocated slot by time
    EpgProgramSlot *pProgSlot = findProgSlotByTime(&service->processingSchedule,
                                                   serviceId, day, *pTime);
    int rc = SXM_E_OK;
    ushort flags = EPG_PEM_FLAGS_INVALID;
    uint duration = 0;
    uint progDescIdx = EPG_INVALID_UINT_ID;
    uint originalDate = EPG_INVALID_UINT_ID;

    if (pProgSlot == NULL)
    {
        ERROR_PKT("No previous instance of the program found "
            "by start time %u (%02uh%02um%02us) for day %u sid %u",
            *pTime, *pTime / SECONDS_IN_HOUR,
            (*pTime % SECONDS_IN_HOUR) / SECONDS_IN_MINUTE,
            (*pTime % SECONDS_IN_HOUR) % SECONDS_IN_MINUTE,
            day, serviceId);
        return SXM_E_ERROR;
    }

    // Series ID is not present

    // Program ID
    NEXT(pProgSlot->programId, service->extract.progIdSize);

    // Program flags
    rc = extractProgramFlags(pkt, &flags);
    if (rc != SXM_E_OK)
    {
        return rc;
    }

    // Duration (optional)
    rc = extractDuration(pkt, &duration, *pTime, 0);
    if (rc != SXM_E_OK)
    {
        return rc;
    }

    // Program description index
    if (FLAG())
    {
        NEXT(progDescIdx, service->extract.textIndexSize);
        progDescIdx |=
            (uint)service->processingSchedule.stringTableIndexes[day]
                << EPG_TEXT_SEGMENT_INDEX_OFFSET;
    }

    // Original date
    if (FLAG())
    {
        NEXT(originalDate, EPG_PEM_ORIGIN_BITLEN);
    }

    // Topics
    rc = extractTopics(pkt, pProgSlot->topics);
    if (rc < 0)
    {
        return SXM_E_ERROR;
    }
    else if (rc > 0)
    {
        pProgSlot->numTopics = (byte)rc;
    }

    // Extra data (skip as not required)
    if (FLAG())
    {
        int byteCount = 0;

        NEXT_TO_ADD(int, byteCount, EPG_PEM_EXTCNT_BITLEN, 1);
        SKIP(byteCount * SXM_ARCH_BITS_IN_BYTE);
    }

    if (pkt->err != 0)
    {
        ERROR_PKT("Failed to read extra data for "
            "day: %u, sid: %u, time: %u (%02uh%02um%02us), programId: %u",
            day, serviceId, *pTime, *pTime / SECONDS_IN_HOUR,
            (*pTime % SECONDS_IN_HOUR) / SECONDS_IN_MINUTE,
            (*pTime % SECONDS_IN_HOUR) % SECONDS_IN_MINUTE,
            pProgSlot->programId);
        return SXM_E_ERROR;
    }

    // Update optional fields
    if (flags != EPG_PEM_FLAGS_INVALID)
    {
        pProgSlot->flags = flags;
    }
    if (progDescIdx != EPG_INVALID_UINT_ID)
    {
        pProgSlot->progDescIdx = progDescIdx;
    }
    if (originalDate != EPG_INVALID_UINT_ID)
    {
        pProgSlot->originalDate = originalDate;
    }
    if (duration != 0)
    {
        pProgSlot->duration = duration;
    }

    // Update time
    *pTime += pProgSlot->duration;

    return SXM_E_OK;
}

static int extractPemAdd(SXMBitBuff *pkt,
                         ushort serviceId,
                         byte day,
                         uint *pTime)
{
    int rc = SXM_E_OK;
    EpgProgramSlot *pProgSlot = NULL;
    uint seriesId = EPG_INVALID_UINT_ID;
    ushort flags = EPG_PEM_FLAGS_INVALID;
    uint duration = 0;
    uint progDescIdx = EPG_INVALID_UINT_ID;
    uint originalDate = EPG_INVALID_UINT_ID;
    uint startTimes[EPG_NUM_ADDITIONAL_START_TIMES_MAX];
    ushort numStartTimes = 0;
    uint daylyRepeat = 0;

    // Series ID
    NEXT(seriesId, service->extract.serIdSize);
    if (pkt->err != 0)
    {
        ERROR_PKT("Failed to read Series ID"
            " for day %u sid %u time %u (%02uh%02um%02us)",
            day, serviceId, *pTime, *pTime / SECONDS_IN_HOUR,
            (*pTime % SECONDS_IN_HOUR) / SECONDS_IN_MINUTE,
            (*pTime % SECONDS_IN_HOUR) % SECONDS_IN_MINUTE);
        return SXM_E_ERROR;
    }

    // Get copy of already allocated slot found by Series ID
    pProgSlot = getProgSlotCopyBySeriesId(&service->processingSchedule,
                                          serviceId, day, seriesId, *pTime);
    if (pProgSlot == NULL)
    {
        ERROR_PKT("Unable to add program copy by Series ID %u"
            " for day %u sid %u time %u (%02uh%02um%02us)",
            seriesId, day, serviceId, *pTime,
            *pTime / SECONDS_IN_HOUR,
            (*pTime % SECONDS_IN_HOUR) / SECONDS_IN_MINUTE,
            (*pTime % SECONDS_IN_HOUR) % SECONDS_IN_MINUTE);
        return SXM_E_ERROR;
    }

    // Program ID
    NEXT(pProgSlot->programId, service->extract.progIdSize);

    // Program flags
    rc = extractProgramFlags(pkt, &flags);
    if (rc != SXM_E_OK)
    {
        return rc;
    }

    // Duration (optional)
    rc = extractDuration(pkt, &duration, *pTime, 0);
    if (rc != SXM_E_OK)
    {
        return rc;
    }

    // Program description index
    if (FLAG())
    {
        NEXT(progDescIdx, service->extract.textIndexSize);
        progDescIdx |=
            (uint)service->processingSchedule.stringTableIndexes[day]
                << EPG_TEXT_SEGMENT_INDEX_OFFSET;
    }

    // Original date
    if (FLAG())
    {
        NEXT(originalDate, EPG_PEM_ORIGIN_BITLEN);
    }

    // Additional start times
    rc = extractAdditionalTimes(pkt, startTimes);
    if (rc < 0)
    {
        return SXM_E_ERROR;
    }
    numStartTimes = (ushort)rc;

    // Daily repeat indicator
    if (FLAG())
    {
        NEXT(daylyRepeat, EPG_PEM_DAY_BITLEN);
    }

    // Topics
    rc = extractTopics(pkt, pProgSlot->topics);
    if (rc < 0)
    {
        return SXM_E_ERROR;
    }
    else if (rc > 0)
    {
        pProgSlot->numTopics = (byte)rc;
    }

    // Extra data (skip as not required)
    if (FLAG())
    {
        int byteCount = 0;

        NEXT_TO_ADD(int, byteCount, EPG_PEM_EXTCNT_BITLEN, 1);
        SKIP(byteCount * SXM_ARCH_BITS_IN_BYTE);
    }

    if (pkt->err != 0)
    {
        ERROR_PKT("Failed to read extra data for "
            "day: %u, sid: %u, time: %u (%02uh%02um%02us), programId: %u",
            day, serviceId, *pTime, *pTime / SECONDS_IN_HOUR,
            (*pTime % SECONDS_IN_HOUR) / SECONDS_IN_MINUTE,
            (*pTime % SECONDS_IN_HOUR) % SECONDS_IN_MINUTE,
            pProgSlot->programId);
        return SXM_E_ERROR;
    }

    // Update optional fields
    if (flags != EPG_PEM_FLAGS_INVALID)
    {
        pProgSlot->flags = flags;
    }
    if (progDescIdx != EPG_INVALID_UINT_ID)
    {
        pProgSlot->progDescIdx = progDescIdx;
    }
    if (originalDate != EPG_INVALID_UINT_ID)
    {
        pProgSlot->originalDate = originalDate;
    }
    if (duration != 0)
    {
        pProgSlot->duration = duration;
    }

    // Add extra program instances if required
    rc = addExtraProgramInstances(&service->processingSchedule,
                                    pProgSlot,
                                    serviceId,
                                    day,
                                    startTimes,
                                    numStartTimes,
                                    daylyRepeat);
    if (rc != SXM_E_OK)
    {
        ERROR_PKT("Failed to add extra program instances for "
            "day: %u, sid: %u, time: %u (%02uh%02um%02us), programId: %u",
            day, serviceId, *pTime, *pTime / SECONDS_IN_HOUR,
            (*pTime % SECONDS_IN_HOUR) / SECONDS_IN_MINUTE,
            (*pTime % SECONDS_IN_HOUR) % SECONDS_IN_MINUTE,
            pProgSlot->programId);
        return rc;
    }

    // Update time
    *pTime += pProgSlot->duration;

    return SXM_E_OK;
}

static int extractPemDuration(SXMBitBuff *pkt, uint *pTime)
{
    int rc = SXM_E_OK;
    uint duration = 0;

    rc = extractDuration(pkt, &duration, *pTime, 1);
    if (rc == SXM_E_OK)
    {
        *pTime += duration;
    }

    return rc;
}

/******************************************************************************
 *                                                                            *
 *            Schedule Decoding                                               *
 *            =================                                               *
 *                                                                            *
 ******************************************************************************/

static void freeAu(EpgAuIndex *pAuIndex);

// Get next available element index by bit in the map bit array
// (appropriate bit is marked as occupied).
static byte allocMapIndex(uint *map, byte mapArraySize, byte numElementsMax)
{
    byte i = 0;
    byte j = 0;

    // Find available slot by bit in the map bit array
    for (i = 0; i < mapArraySize; i++)
    {
        for (j = 0; j < SXM_ARCH_INT_BITS; j++)
        {
            if (0 == numElementsMax)
            {
                break;
            }

            if ((map[i] & (1U << j)) == 0)
            {
                // Mark slot as occupied
                map[i] |= (1U << j);
                // Return slot index
                return (byte)(i * SXM_ARCH_INT_BITS + j);
            }

            numElementsMax--;
        }
    }

    // There are no available slots
    return EPG_INVALID_SEGMENT_POOL_INDEX;
}

// Reset appropriate bit in map bit array
static void freeMapIndex(uint *map, byte index)
{
    // Clean appropriate bit
    map[index / SXM_ARCH_INT_BITS] &= ~(1U << (index % SXM_ARCH_INT_BITS));

    return;
}

static void initGridSegment(EpgGridSegment *pGridSegment)
{
    // Zero data
    memset(pGridSegment, 0, sizeof(EpgGridSegment));
    // Reset indexes
    memset(pGridSegment->strTableIndexes,
           EPG_INVALID_SEGMENT_POOL_INDEX,
           sizeof(pGridSegment->strTableIndexes));

    return;
}

// Get available grid segment from the pool
static byte allocGridSegment(EpgGridSegment **ppGridSegment)
{
    byte index = allocMapIndex(service->gridSegmentMap,
                               ARRAY_SIZE(service->gridSegmentMap),
                               service->numgGridSegmentsMax);

    if (index == EPG_INVALID_SEGMENT_POOL_INDEX)
    {
        ERROR_PKT("Unable to allocate Grid Segment");
    }
    else
    {
        initGridSegment(&service->gridSegmentPool[index]);

        DEBUG_PKT("Allocated Grid Segment[%u]", index);

        if (ppGridSegment != NULL)
        {
            *ppGridSegment = &service->gridSegmentPool[index];
        }
    }

    return index;
}

// Get available string table from the pool
static byte allocStringTable(EpgStringTable **ppStrTable)
{
    byte index = allocMapIndex(service->stringTableMap,
                               ARRAY_SIZE(service->stringTableMap),
                               service->numStringTablesMax);

    if (index == EPG_INVALID_SEGMENT_POOL_INDEX)
    {
        ERROR_PKT("Unable to allocate String Table");
    }
    else
    {
        // Clean data
        memset(&service->stringTablePool[index], 0, sizeof(EpgStringTable));

        DEBUG_PKT("Allocated String table[%u]", index);

        if (ppStrTable != NULL)
        {
            *ppStrTable = &service->stringTablePool[index];
        }
    }

    return index;
}

// Find existing appropriate string table referenced in the current schedule
static byte findStringTable(byte day,
                            ushort epoch,
                            byte version,
                            EpgStringTable **ppStrTable)
{
    byte index;

    index = service->currentSchedule.gridSegmentIndexes[day];
    if (EPG_INVALID_SEGMENT_POOL_INDEX != index)
    {
        EpgGridSegment *pGridSegment = &service->gridSegmentPool[index];

        if ((day == pGridSegment->day) &&
            (epoch == pGridSegment->scheduleEpoch) &&
            (version == pGridSegment->segmentVersion))
        {
            index = pGridSegment->strTableIndexes[day];

            DEBUG_PKT("Found existing String Table[%u] %u:%u-%u",
                      index, epoch, version, day);

            if (ppStrTable != NULL)
            {
                *ppStrTable = &service->stringTablePool[index];
            }
        }
        else
        {
            index = EPG_INVALID_SEGMENT_POOL_INDEX;
        }
    }

    return index;
}

static int addTextAuData(SXMBitBuff *pkt, char **ppBuf)
{
    // Skip common AU header
    SKIP(EPG_AU_HEADER_PVN_BITLEN);
    SKIP(EPG_AU_HEADER_CARID_BITLEN);
    SKIP(EPG_AU_HEADER_TFLAG_BITLEN);
    SKIP(EPG_AU_HEADER_SHVER_BITLEN);
    SKIP(EPG_AU_HEADER_EPOCH_BITLEN);
    SKIP(EPG_AU_HEADER_NOSEG_BITLEN);
    SKIP(EPG_AU_HEADER_SHSEG_BITLEN);

    // Read Text AU header
    NEXT(service->extract.numStrings, EPG_AU_HEADER_NOSTRING_BITLEN) + 1;
    NEXT(service->extract.uncompressedFileSize, EPG_AU_HEADER_FILESIZE_BITLEN) + 1;
    if (FLAG())
    {
        uint ctsize = 0;

        NEXT(ctsize, EPG_AU_HEADER_CTSIZE_BITLEN) + 1;
        SKIP(ctsize);
        SKIP(ctsize);
    }

    ALIGN();

    if (pkt->err != 0)
    {
        ERROR_PKT("Failed to read Text AU header");
        return SXM_E_ERROR;
    }

    memcpy(*ppBuf, pkt->b, (size_t)(pkt->e - pkt->b));
    *ppBuf += (pkt->e - pkt->b);

    return SXM_E_OK;
}

// Update string table for a day
static int updateStringTable(byte strTablePoolIndex, byte day)
{
    SXMBitBuff apkt;
    EpgAuPoolIndex *pIndex = service->pAuPoolIndex;
    char *pZb = service->extract.zbuff;
    EpgStringTable *pStrTable =
        &service->stringTablePool[strTablePoolIndex];
    int rc = SXM_E_OK;
    uint i = 0;

    // Combine text AUs to the buffer
    for (i = 0; i < pIndex->segmentIndex[day].numTextAuTotal; i++)
    {
        EpgAuIndex *pAuIndex = &pIndex->textAuIndex[i][day];

        sxm_bitbuff_setup(&apkt,
            service->pCycleData->uHeap.heap[pAuIndex->auHeapIndex].heap.auData,
            (uint)(pAuIndex->auSize - CRC_BYTELEN));
        rc = addTextAuData(&apkt, &pZb);
        if (rc != SXM_E_OK)
        {
            return rc;
        }
    }

    sxm_bitbuff_setup(&apkt,
        (byte *)service->extract.zbuff + 2,//Why 2?
        (uint)(pZb - service->extract.zbuff - 2));

    // Reallocate uncompressed text buffer
    if (pStrTable->textBuf != NULL)
    {
        if (pStrTable->textBufSize <
            service->extract.uncompressedFileSize)
        {
            sxe_free(pStrTable->textBuf);
            pStrTable->textBuf = NULL;
            pStrTable->textBufSize = 0;
        }
    }
    if (pStrTable->textBuf == NULL)
    {
        pStrTable->textBuf =
            (char*)sxe_malloc(service->extract.uncompressedFileSize);
        if (pStrTable->textBuf == NULL)
        {
            ERROR_PKT("textBuf allocation failed (%u bytes)",
                      service->extract.uncompressedFileSize);
            return SXM_E_NOMEM;
        }
    }
    pStrTable->textBufSize = service->extract.uncompressedFileSize;

    pStrTable->numStrings = 0;

    rc = sxm_deflate(&apkt, (byte *)pStrTable->textBuf,
                     service->extract.uncompressedFileSize);
    if (rc <= 0)
    {
        ERROR_PKT("Failed to deflate strings for day %u", day);

        sxe_free(pStrTable->textBuf);
        pStrTable->textBuf = NULL;
        pStrTable->textBufSize = 0;

        return SXM_E_ERROR;
    }

    pStrTable->strings[pStrTable->numStrings++] = pStrTable->textBuf;
    for (i = 0; i < (service->extract.uncompressedFileSize - 1); i++)
    {
        if (pStrTable->textBuf[i] == '\0')
        {
            if (pStrTable->numStrings >= EPG_NUM_STRINGS_IN_DAY_MAX)
            {
                /* Attempting to resize memory block and deallocate memory containing useless data */
                char *pNewData = sxe_realloc(pStrTable->textBuf, i + 1);
                if (pNewData != NULL)
                {
                    /* Realloc succeeded, setting new pointer value and new buffer size */
                    pStrTable->textBuf = pNewData;
                    /* Setting buffer size to i + 1 to include null-symbol */
                    pStrTable->textBufSize = i + 1;
                }
                /* If realloc is not successful, let all data stay in buffer */

                /* Displaying warning message */
                WARN_PKT("Reached day string count limit of %u. Surplus data will be ignored (%u bytes).",
                    EPG_NUM_STRINGS_IN_DAY_MAX,
                    service->extract.uncompressedFileSize - i - 1);

                /* Quit from loop */
                break;
            }

            pStrTable->strings[pStrTable->numStrings++] =
                pStrTable->textBuf + i + 1;
        }
    }

    return SXM_E_OK;
}

static BOOL freeStringTable(byte strTablePoolIndex)
{
    EpgStringTable *pStrTable =
        &service->stringTablePool[strTablePoolIndex];

    // Check if this string table is not in use
    if (pStrTable->refCount == 0)
    {
        // Clean string table data
        if (pStrTable->textBuf != NULL)
        {
            sxe_free(pStrTable->textBuf);
            pStrTable->textBuf = NULL;
        }

        pStrTable->numStrings = 0;
        pStrTable->textBufSize = 0;

        // Mark as free in the pool map
        freeMapIndex(service->stringTableMap, strTablePoolIndex);

        DEBUG_PKT("Released String Table[%u]", strTablePoolIndex);

        return TRUE;
    }

    return FALSE;
}

static void freeScheduleSegment(EpgSchedule *pSchedule, byte day)
{
    byte gridSegmentIndex = pSchedule->gridSegmentIndexes[day];
    EpgGridSegment *pGridSegment = NULL;
    byte stringTableIndex = 0;
    byte segNum = 0;

    if (gridSegmentIndex == EPG_INVALID_SEGMENT_POOL_INDEX)
    {
        return;
    }

    if ((gridSegmentIndex >= service->numgGridSegmentsMax) ||
        (gridSegmentIndex >= EPG_GRID_POOL_NUM_ELEMENTS_MAX))
    {
        ERROR_PKT("gridSegmentIndex is out of range (%u >= %u)",
                  gridSegmentIndex,
                  MIN(service->numgGridSegmentsMax,
                      EPG_GRID_POOL_NUM_ELEMENTS_MAX));
        return;
    }

    pGridSegment = &service->gridSegmentPool[gridSegmentIndex];

    // Check reference counter
    if (pGridSegment->refCount > 0)
    {
        pGridSegment->refCount--;
    }
    else
    {
        ERROR_PKT("Try to free already released Grid Segment[%u]",
                  gridSegmentIndex);
    }

    // Remove segment reference from this schedule
    pSchedule->gridSegmentIndexes[day] = EPG_INVALID_SEGMENT_POOL_INDEX;

    if (pGridSegment->refCount != 0)
    {
        DEBUG_PKT("Grid Segment[%u] %u:%u-%u in use (refCount: %u)",
            gridSegmentIndex, pGridSegment->scheduleEpoch,
            pGridSegment->segmentVersion, pGridSegment->day,
            pGridSegment->refCount);
        return;
    }

    /* Try to free all string tables used by this segment
       (subsequent segments can use String Tables
        from previous segments because of daily repeats
        of segment's programs added to subsequent segments) */
    for (segNum = 0; segNum <= pGridSegment->day; segNum++)
    {
        stringTableIndex = pGridSegment->strTableIndexes[segNum];
        if (EPG_INVALID_SEGMENT_POOL_INDEX != stringTableIndex)
        {
            EpgStringTable *pStrTable =
                &service->stringTablePool[stringTableIndex];

            if (pStrTable->refCount > 0)
            {
                pStrTable->refCount--;

                // Try to release string table if it is not used
                if (TRUE == freeStringTable(stringTableIndex))
                {
                    DEBUG_PKT("Removed String Table[%u] %u:%u-%u",
                        pGridSegment->strTableIndexes[segNum],
                        pGridSegment->scheduleEpoch,
                        pGridSegment->segmentVersion, segNum);
                }
                else
                {
                    DEBUG_PKT("String Table[%u] %u:%u-%u in use (refCount: %u)",
                        pGridSegment->strTableIndexes[segNum],
                        pGridSegment->scheduleEpoch,
                        pGridSegment->segmentVersion,
                        segNum, pStrTable->refCount);
                }
            }
            else
            {
                ERROR_PKT("Try to free already released String Table[%u]",
                          stringTableIndex);
            }

            pGridSegment->strTableIndexes[segNum] =
                EPG_INVALID_SEGMENT_POOL_INDEX;
        }
    }

    // Mark as free in the pool
    freeMapIndex(service->gridSegmentMap, gridSegmentIndex);

    DEBUG_PKT("Removed Grid Segment[%u] %u:%u-%u",
        gridSegmentIndex, pGridSegment->scheduleEpoch,
        pGridSegment->segmentVersion, pGridSegment->day);

    return;
}

static int extractProgramEvent(SXMBitBuff *pkt,
                               ushort serviceId,
                               byte day,
                               uint *pTime)
{
    byte pemType = 0;
    int rc = SXM_E_OK;

    // Program event type
    NEXT_TO(byte, pemType, EPG_PEM_PTYPE_BITLEN);
    if (pkt->err != 0)
    {
        ERROR_PKT("Failed to read PTYPE");
        return SXM_E_ERROR;
    }

    switch (pemType)
    {
    case EPG_PEM_PTYPE_FULL_EVENT:
        DEBUG_PKT("PEM TYPE: FULL");
        rc = extractPemFull(pkt, serviceId, day, pTime);
        break;

    case EPG_PEM_PTYPE_MODIFY_EVENT:
        DEBUG_PKT("PEM TYPE: MODIFY");
        rc = extractPemModify(pkt, serviceId, day, pTime);
        break;

    case EPG_PEM_PTYPE_ADD_EVENT:
        DEBUG_PKT("PEM TYPE: ADD");
        rc = extractPemAdd(pkt, serviceId, day, pTime);
        break;

    case EPG_PEM_PTYPE_DURATION_ONLY_EVENT:
        DEBUG_PKT("PEM TYPE: DURATION");
        if (0 != *pTime)
        {
            WARN_PKT("Duration event is not the first event "
                "in day %u sid %u time: %u (%02uh%02um%02us)",
                day, serviceId, *pTime, *pTime / SECONDS_IN_HOUR,
                (*pTime % SECONDS_IN_HOUR) / SECONDS_IN_MINUTE,
                (*pTime % SECONDS_IN_HOUR) % SECONDS_IN_MINUTE);
        }
        rc = extractPemDuration(pkt, pTime);
        break;

    default:
        ERROR_PKT("Invalid PEM type: %u", pemType);
        rc = SXM_E_ERROR;
        break;
    }

    return rc;
}

static int extractGridAu(SXMBitBuff *pkt, byte day)
{
    ushort serviceId = 0;
    ushort numProgs = 0;
    ushort progCount = 0;
    uint time = 0; // seconds
    int rc = SXM_E_OK;

    // Skip common AU header
    SKIP(EPG_AU_HEADER_PVN_BITLEN);
    SKIP(EPG_AU_HEADER_CARID_BITLEN);
    SKIP(EPG_AU_HEADER_TFLAG_BITLEN);
    SKIP(EPG_AU_HEADER_SHVER_BITLEN);
    SKIP(EPG_AU_HEADER_EPOCH_BITLEN);
    SKIP(EPG_AU_HEADER_NOSEG_BITLEN);
    SKIP(EPG_AU_HEADER_SHSEG_BITLEN);

    // Read Grid AU header
    NEXT(service->extract.serIdSize, EPG_AU_HEADER_SERSIZE_BITLEN) + 1;
    NEXT(service->extract.progIdSize, EPG_AU_HEADER_PROGSIZE_BITLEN) + 1;
    NEXT(service->extract.textIndexSize, EPG_AU_HEADER_ISIZE_BITLEN) + 1;
    NEXT(service->extract.topicIdSize, EPG_AU_HEADER_TSIZE_BITLEN) + 1;
    if (FLAG())
    {
        uint ctsize = 0;

        NEXT(ctsize, EPG_AU_HEADER_CTSIZE_BITLEN) + 1;
        SKIP(ctsize);
        SKIP(ctsize);
    }

    if (pkt->err != 0)
    {
        ERROR_PKT("Failed to read GRID AU header");
        return SXM_E_ERROR;
    }

    do
    {
        // Service ID
        rc = extractServiceId(pkt, &serviceId);
        if (rc == -1)
        {
            ERROR_PKT("Failed to get SID");
            rc = SXM_E_ERROR;
            break;
        }
        if (rc == EPG_PEB_HEADER_SINC_CODE_END_OF_LIST)
        {
            // No more Channels are listed in the Access Unit. Exit.
            DEBUG_PKT("End of list");
            rc = SXM_E_OK;
            break;
        }

        DEBUG_PKT("EXTRACTING DAY: %u SID: %u ...", day, serviceId);

        // Number of Program Event Messages for this SID in this Segment
        NEXT_TO_ADD(ushort, numProgs, EPG_PEB_HEADER_SHOWNO_BITLEN, 1);
        if (pkt->err != 0)
        {
            ERROR_PKT("Failed to read SHOWNO");
            rc = SXM_E_ERROR;
            break;
        }

        DEBUG_PKT("NUMBER OF PROGRAMS: %u", numProgs);

        time = 0;
        progCount = 0;
        while (progCount < numProgs)
        {
            DEBUG_PKT("Extracting program event #%u for "
                "day %u sid %u time %u (%02uh%02um%02us)."
                " Programs remained: %u",
                progCount, day, serviceId, time,
                time / SECONDS_IN_HOUR,
                (time % SECONDS_IN_HOUR) / SECONDS_IN_MINUTE,
                (time % SECONDS_IN_HOUR) % SECONDS_IN_MINUTE,
                numProgs - progCount);

            rc = extractProgramEvent(pkt, serviceId, day, &time);
            if (rc != SXM_E_OK)
            {
                ERROR_PKT("Failed to extraxct program "
                          "event #%u for day %u sid %u",
                          progCount, day, serviceId);
                break;
            }

            progCount++;
        };

#ifdef SXM_EXT_LOGGING
        if (SXM_E_OK == rc)
        {
            /* Function just produces debug warnings */
            checkScheduleIntegrity(day, serviceId);
        }
#endif /* #ifdef SXM_EXT_LOGGING */

    } while (rc == SXM_E_OK);

    return rc;
}

static void copyString(uint idx, char *pDst, uint dstBufSize)
{
    byte strTableIndex = (byte)(idx >> EPG_TEXT_SEGMENT_INDEX_OFFSET);

    if (idx == EPG_INVALID_UINT_ID)
    {
        // This is normal case meaning empty string
        pDst[0] = '\0';
        return;
    }

    idx &= EPG_STRING_INDEX_MASK;

    if ((strTableIndex >= service->numStringTablesMax)
        || (idx >= EPG_NUM_STRINGS_IN_DAY_MAX))
    {
        ERROR_PKT("Invalid String Table Index %u or String Index %u",
                  strTableIndex, idx);
        pDst[0] = '\0';
        return;
    }

    strncpy(pDst,
            service->stringTablePool[strTableIndex].strings[idx],
            dstBufSize - 1);

    return;
}

static int extractDaySchedule(byte day)
{
    byte auNum = 0;
    uint dayNum = 0;
    int rc = SXM_E_OK;
    SXMBitBuff apkt;

    EpgAuPoolIndex *pIndex = service->pAuPoolIndex;

    byte gridSegmentIndex =
        service->processingSchedule.gridSegmentIndexes[day];
    EpgGridSegment *pGridSegment =
        &service->gridSegmentPool[gridSegmentIndex];

    byte stringTableIndex = 0;
    EpgStringTable *pStringTable = NULL;

    DEBUG_PKT("======================================"
              " BEGIN DECODING SEGMENT %u VERSION %u "
              "======================================",
              day, pIndex->segmentIndex[day].version);

    // Find existing string table referenced in the current (main) schedule
    stringTableIndex = findStringTable(day, pIndex->epoch,
                                       pIndex->segmentIndex[day].version,
                                       &pStringTable);
    if (stringTableIndex == EPG_INVALID_SEGMENT_POOL_INDEX)
    {
        // Allocate String Table slot
        stringTableIndex = allocStringTable(&pStringTable);
        if (stringTableIndex == EPG_INVALID_SEGMENT_POOL_INDEX)
        {
            ERROR_PKT("Unable to allocate String Table for day %u", day);
            return SXM_E_ERROR;
        }

        // Update string table data
        rc = updateStringTable(stringTableIndex, day);
        if (rc != SXM_E_OK)
        {
            ERROR_PKT("Failed to extract strings for day %u version %u",
                      day, pIndex->segmentIndex[day].version);
            freeStringTable(stringTableIndex);
            return rc;
        }
    }

    // Save string table index
    service->processingSchedule.stringTableIndexes[day] = stringTableIndex;

    // Expand Grid AUs
    for (auNum = 0; auNum < pIndex->segmentIndex[day].numGridAuTotal; auNum++)
    {
        EpgAuIndex *pAuIndex = &pIndex->gridAuIndex[auNum][day];

        DEBUG_PKT("PROCESS AU %u:%u", day, auNum);

        sxm_bitbuff_setup(&apkt,
                          service->pCycleData->uHeap.heap[pAuIndex->auHeapIndex].heap.auData,
                          (uint)(pAuIndex->auSize - CRC_BYTELEN));

        rc = extractGridAu(&apkt, day);
        if (rc != SXM_E_OK)
        {
            ERROR_PKT("Failed to extract GRID AU %u:%u version %u",
                      day, auNum, pIndex->segmentIndex[day].version);

            // Try to free main string table for this segment
            freeStringTable(stringTableIndex);

            // Remove main string table reference from the schedule
            service->processingSchedule.stringTableIndexes[day] =
                                    EPG_INVALID_SEGMENT_POOL_INDEX;

            // Remove references to the main string table
            // if it is used by subsequent segments
            // (added during this segment decoding because of daily repeats
            // of this segment's programs added to subsequent segments)
            for (dayNum = (day + 1U);
                dayNum < service->processingSchedule.numSegmentsAllocated;
                dayNum++)
            {
                gridSegmentIndex =
                    service->processingSchedule.gridSegmentIndexes[dayNum];
                pGridSegment =
                    &service->gridSegmentPool[gridSegmentIndex];

                pGridSegment->strTableIndexes[day] =
                        EPG_INVALID_SEGMENT_POOL_INDEX;
            }

            // Clean failed AU
            freeAu(&pIndex->gridAuIndex[auNum][day]);
            pIndex->segmentIndex[day].numGridAuSaved--;
            pIndex->numSegmentsReady = day;

            return rc;
        }
    }

    // Set segment version
    pGridSegment->segmentVersion = pIndex->segmentIndex[day].version;
    pGridSegment->scheduleEpoch = pIndex->epoch;

    // Update main string table reference for this segment
    pGridSegment->strTableIndexes[day] = stringTableIndex;
    pStringTable->refCount++;

    // Update reference counter of main string table
    // if it is used by subsequent segments
    // (added during this segment decoding because of daily repeats
    // of this segment's programs added to subsequent segments)
    for (dayNum = (day + 1U);
         dayNum < service->processingSchedule.numSegmentsAllocated;
         dayNum++)
    {
        gridSegmentIndex =
            service->processingSchedule.gridSegmentIndexes[dayNum];
        pGridSegment =
            &service->gridSegmentPool[gridSegmentIndex];

        stringTableIndex = pGridSegment->strTableIndexes[day];
        if (EPG_INVALID_SEGMENT_POOL_INDEX != stringTableIndex)
        {
            service->stringTablePool[stringTableIndex].refCount++;
        }
    }

    DEBUG_PKT("Added String Table[%u] %u:%u-%u",
        stringTableIndex, pIndex->epoch,
        pIndex->segmentIndex[day].version, day);

    return SXM_E_OK;
}

static void initSchedule(EpgSchedule *pSchedule)
{
    // Reset static data
    pSchedule->epoch = 0;
    pSchedule->version = 0;
    pSchedule->numSegmentsAllocated = 0;
    pSchedule->numSegmentsAssembled = 0;

    memset(pSchedule->gridSegmentIndexes,
           EPG_INVALID_SEGMENT_POOL_INDEX,
           sizeof(byte) * EPG_NUM_DAYS_MAX);

    memset(pSchedule->stringTableIndexes,
           EPG_INVALID_SEGMENT_POOL_INDEX,
           sizeof(byte) * EPG_NUM_DAYS_MAX);

    return;
}

static void cleanSchedule(EpgSchedule *pSchedule)
{
    byte segNum = 0;

    // Clean schedule segments
    for (segNum = 0; segNum < EPG_NUM_DAYS_TOTAL_MAX; segNum++)
    {
        freeScheduleSegment(pSchedule, segNum);
    }

    // Reset static data
    initSchedule(pSchedule);

    return;
}

static int allocScheduleGrid(EpgSchedule *pSchedule, byte numSegments)
{
    byte segNum = 0;
    byte gridSegmentIndex = 0;
    EpgGridSegment *pGridSegment = NULL;

    for (segNum = 0; segNum < numSegments; segNum++)
    {
        gridSegmentIndex = allocGridSegment(&pGridSegment);
        if (gridSegmentIndex == EPG_INVALID_SEGMENT_POOL_INDEX)
        {
            // Clean already allocated segments
            cleanSchedule(pSchedule);
            return SXM_E_ERROR;
        }

        // Set segment day number
        pGridSegment->day = segNum;
        // Save segment index
        pSchedule->gridSegmentIndexes[segNum] = gridSegmentIndex;
        // Mark this segment as used by this schedule
        pGridSegment->refCount = 1;

        pSchedule->numSegmentsAllocated++;

        DEBUG_PKT("Added Grid Segment[%u] day %u",
                  gridSegmentIndex, segNum);
    }

    return SXM_E_OK;
}

static int replaceScheduleSegment(EpgSchedule *pSchedule,
                                  byte day,
                                  byte newGridSegmentIndex)
{
    EpgGridSegment *pNewGridSegment =
        &service->gridSegmentPool[newGridSegmentIndex];
    byte prevSegmentIndex = pSchedule->gridSegmentIndexes[day];

    if (day > pSchedule->numSegmentsAssembled)
    {
        // It seems the schedule integrity is broken
        ERROR_PKT("Try to add segment %u to the "
                  "schedule with %u segments assembled",
                  day, pSchedule->numSegmentsAssembled);
        return SXM_E_ERROR;
    }

    // Check if there is a previously assigned segment
    if (prevSegmentIndex != EPG_INVALID_SEGMENT_POOL_INDEX)
    {
        // Check if the segment should be updated
        EpgGridSegment *pPrevGridSegment =
            &service->gridSegmentPool[prevSegmentIndex];

        if ((pNewGridSegment->scheduleEpoch ==
             pPrevGridSegment->scheduleEpoch)
            &&
            (pNewGridSegment->segmentVersion ==
             pPrevGridSegment->segmentVersion))
        {
            // Replacement is not required
            DEBUG_PKT("Grid Segment[%u] %u:%u-%u"
                      " replacement is not required",
                      prevSegmentIndex,
                      pPrevGridSegment->scheduleEpoch,
                      pPrevGridSegment->segmentVersion,
                      pPrevGridSegment->day);

            return SXM_E_STATE;
        }

        // Free previosly assigned segment
        freeScheduleSegment(pSchedule, day);
    }

    // Set new segment index
    pSchedule->gridSegmentIndexes[day] = newGridSegmentIndex;

    // Update ref counter
    pNewGridSegment->refCount++;

    DEBUG_PKT("Grid Segment[%u] %u:%u-%u"
              " is added to the Current Schedule",
              newGridSegmentIndex,
              pNewGridSegment->scheduleEpoch,
              pNewGridSegment->segmentVersion,
              pNewGridSegment->day);

    // Update number of schedule's segments
    if (day == pSchedule->numSegmentsAssembled)
    {
        pSchedule->numSegmentsAssembled++;
    }

    return SXM_E_OK;
}

static int updateScheduleSegment(byte day, BOOL updateNextOnly)
{
    byte segNum = 0;
    int rc = SXM_E_STATE; // Means already decoded

    if (day >= service->processingSchedule.numSegmentsAllocated)
    {
        DEBUG_PKT("%u segment(s) can be decoded only",
                  service->processingSchedule.numSegmentsAllocated);

        day = (byte)(service->processingSchedule.numSegmentsAllocated - 1);
    }

    for (segNum = service->processingSchedule.numSegmentsAssembled;
         segNum <= day;
         segNum++)
    {
        rc = extractDaySchedule(segNum);
        if (rc != SXM_E_OK)
        {
            ERROR_PKT("Failed to extract schedule for day %u version %u",
                      segNum, service->pAuPoolIndex->version);
            break;
        }

        service->processingSchedule.numSegmentsAssembled++;

        EVENT_PKT("SEGMENT %u IS EXTRACTED", segNum);

        // Reference to the updated segment should be placed to the Current Schedule
        rc = replaceScheduleSegment(&service->currentSchedule,
                                    segNum,
                                    service->processingSchedule.gridSegmentIndexes[segNum]);
        if (rc != SXM_E_OK)
        {
            if (rc == SXM_E_STATE)
            {
                // Replacement is not required,
                // since surrent schedule contains up-to-date segment data.
                rc = SXM_E_OK;
            }

            break;
        }

        // Report up day update event (if specified)
        if (service->request_callback != NULL)
        {
            EVENT_PKT("REPORT UP SEGMENT %u UPDATE", segNum);

            service->request_callback(service->pUpdateArg, segNum);
        }

        if (updateNextOnly)
        {
            break;
        }
    }

    return rc;
}

static void updateSchedule(BOOL updateNextOnly)
{
    EpgAuPoolIndex *pIndex = service->pAuPoolIndex;
    int rc = SXM_E_OK;

    if (pIndex->numSegmentsReady == 0)
    {
        return;
    }

    rc = updateScheduleSegment((byte)(pIndex->numSegmentsReady - 1),
                               updateNextOnly);
    if (rc == SXM_E_OK)
    {
        // Update Schedule version
        service->currentSchedule.epoch =
            service->processingSchedule.epoch = pIndex->epoch;
        service->currentSchedule.version =
            service->processingSchedule.version = pIndex->version;

        dbgPrintStatistics(); // For debug only
    }
    else if (rc != SXM_E_STATE)
    {
        byte numPreviouslyAllocated =
            service->processingSchedule.numSegmentsAllocated;

        ERROR_PKT("Failed to decode schedule. Reallocate the schedule.");

        cleanSchedule(&service->processingSchedule);
        allocScheduleGrid(&service->processingSchedule,
                          numPreviouslyAllocated);
    }

    return;
}

static void arrangeSegmentsOnEpochChange(EpgSchedule *pSchedule,
                                         ushort newEpoch)
{
    int numDaysToShift = newEpoch - pSchedule->epoch;

    // Re-arrange the Schedule if epoch is changed
    if ((pSchedule->epoch == 0) ||
        (newEpoch == pSchedule->epoch))
    {
        return;
    }

    if ((numDaysToShift < 0) ||
        (numDaysToShift >= pSchedule->numSegmentsAssembled))
    {
        DEBUG_PKT("Schedule is out-of-date and should be cleaned");
        cleanSchedule(pSchedule);
    }
    else
    {
        byte numSegmentsToMove =
            (byte)(pSchedule->numSegmentsAssembled - numDaysToShift);
        byte segNum = 0;

        DEBUG_PKT("Schedule EPOCH is out-of-date "
                  "so the schedule should be shifted by %d day(s) "
                  "from epoch %u to %u",
                  numDaysToShift, pSchedule->epoch, newEpoch);

        // Remove unnecessary segments
        for (segNum = 0; segNum < numDaysToShift; segNum++)
        {
            freeScheduleSegment(pSchedule, segNum);
        }

        // Shift segments
        for (segNum = 0; segNum < numSegmentsToMove; segNum++)
        {
            pSchedule->gridSegmentIndexes[segNum] =
                pSchedule->gridSegmentIndexes[segNum + numDaysToShift];

            pSchedule->gridSegmentIndexes[segNum + numDaysToShift] =
                EPG_INVALID_SEGMENT_POOL_INDEX;

            // Report up day update event (if specified)
            if (service->request_callback != NULL)
            {
                DEBUG_PKT("REPORT UP DAY %u UPDATE", segNum);

                service->request_callback(service->pUpdateArg, segNum);
            }
        }

        // Update schedule epoch
        pSchedule->epoch = newEpoch;
        // Update number of segments
        pSchedule->numSegmentsAssembled = numSegmentsToMove;
    }

    return;
}

static void handleScheduleVersionChange(ushort newEpoch,
                                        byte newVersion)
{
    // Reallocate processing schedule
    cleanSchedule(&service->processingSchedule);
    allocScheduleGrid(&service->processingSchedule,
                      service->numSegmentsToRecieve);

    // Set new version
    service->processingSchedule.epoch = newEpoch;
    service->processingSchedule.version = newVersion;

    // Shift segments if required
    arrangeSegmentsOnEpochChange(&service->currentSchedule, newEpoch);

    dbgPrintStatistics(); // For debug only

    return;
}

static void decodeLoadedScheduleData(void)
{
    EpgAuPoolIndex *pIndex =
        &service->pCycleData->uIndex.index[0];
    ushort epoch = pIndex->epoch;
    byte version = pIndex->version;
    byte auPoolNum = 0;
    byte newestPoolIndex = 0;
    EpgAuPoolIndex *pNewestAuPool = NULL;
    uint currentEpoch = sxm_time_epoch_from_time(sxm_time_now_utc());

    DEBUG_PKT("CURRENT EPOCH: %u", currentEpoch);

    LOCK(service->service_mutex);

    // Determine AU Pool with the oldest data
    for (auPoolNum = 1; auPoolNum < EPG_NUM_AU_POOLS; auPoolNum++)
    {
        pIndex = &service->pCycleData->uIndex.index[auPoolNum];

        if (pIndex->epoch > epoch ||
            (pIndex->epoch == epoch && pIndex->version > version))
        {
            newestPoolIndex = auPoolNum;
        }

        epoch = pIndex->epoch;
        version = pIndex->version;
    }

    pNewestAuPool = &service->pCycleData->uIndex.index[newestPoolIndex];

    // Allocate processing schedule
    allocScheduleGrid(&service->processingSchedule,
                      service->numSegmentsToRecieve);

    // Decode data from all available pools sequentially from the oldest one
    for (auPoolNum = 0; auPoolNum < EPG_NUM_AU_POOLS; auPoolNum++)
    {
        service->currentAuPoolIndex =
            (byte)((newestPoolIndex + 1 + auPoolNum) % EPG_NUM_AU_POOLS);
        service->pAuPoolIndex = pIndex =
            &service->pCycleData->uIndex.index[service->currentAuPoolIndex];

        // Check if this pool includes actual data
        if (pIndex->epoch == 0 ||
            pIndex->numSegmentsReady == 0)
        {
            DEBUG_PKT("AU Pool[%u] (EPOCH: %u; VER: %u)"
                      " is empty. Skip it.",
                      service->currentAuPoolIndex,
                      pIndex->epoch, pIndex->version);
            continue;
        }
        else if ((service->currentAuPoolIndex != newestPoolIndex) &&
                 (pIndex->numSegmentsReady <= pNewestAuPool->numSegmentsReady))
        {
            DEBUG_PKT("AU Pool[%u] (EPOCH: %u; VER: %u; SEGMENTS: %u)"
                      " is less than the latest AU Pool[%u] "
                      "(EPOCH: %u; VER: %u; SEGMENTS: %u). Skip it.",
                      service->currentAuPoolIndex, pIndex->epoch,
                      pIndex->version, pIndex->numSegmentsReady,
                      newestPoolIndex, pNewestAuPool->epoch,
                      pNewestAuPool->version, pNewestAuPool->numSegmentsReady);
            continue;
        }
        else
        {
            int numDaysToShift = (int)(currentEpoch - pIndex->epoch);

            if ((numDaysToShift < 0) ||
                (numDaysToShift >= pIndex->numSegmentsReady) ||
                (numDaysToShift >= service->numSegmentsToRecieve))
            {
                DEBUG_PKT("AU Pool[%u] (EPOCH: %u; VER: %u)"
                          " is not complete enough (out-of-date). Skip it.",
                          service->currentAuPoolIndex,
                          pIndex->epoch, pIndex->version);
                continue;
            }
        }

        DEBUG_PKT("Extracting AU Pool[%u] "
                  "(EPOCH: %u; VER: %u; SEGMENTS: %u)...",
                  service->currentAuPoolIndex, pIndex->epoch,
                  pIndex->version, pIndex->numSegmentsReady);

        // Reallocate processing schedule
        cleanSchedule(&service->processingSchedule);
        allocScheduleGrid(&service->processingSchedule,
                          service->numSegmentsToRecieve);

        // Set new version
        service->processingSchedule.epoch = pIndex->epoch;
        service->processingSchedule.version = pIndex->version;
        // Update schedule
        updateSchedule(FALSE);
        // Shift segments if required
        arrangeSegmentsOnEpochChange(&service->currentSchedule,
                                     (ushort)currentEpoch);

        // Remove unnecessary segments if required
        while (service->currentSchedule.numSegmentsAssembled >
               service->numSegmentsToRecieve)
        {
            service->currentSchedule.numSegmentsAssembled--;

            freeScheduleSegment(&service->currentSchedule,
                service->currentSchedule.numSegmentsAssembled);
        }
    }

    DEBUG_PKT("LOADED SCHEDULE:    EPOCH: %u   VERSION: %u",
              service->currentSchedule.epoch,
              service->currentSchedule.version);

    dbgPrintStatistics(); // For debug only

    UNLOCK(service->service_mutex);

    return;
}

/******************************************************************************
 *                                                                            *
 *            Protocol Level                                                  *
 *            ==============                                                  *
 *                                                                            *
 ******************************************************************************/

int sxm_epg_protocol_start(EpgService *pService)
{
    int rc = SXM_E_OK;

    if (NULL != service)
    {
        // Already started
        rc = SXM_E_STATE;
    }
    else
    {
        SXMCFileValidationResult validationResult = SXM_CFILE_INVALID;

        pService->pCycleFile = sxm_cfile_open_validated(EPG_SERVICE_NAME,
                                EPG_CYCLE_FILE_NAME, sizeof(EpgCycleData),
                                (ptr*)&pService->pCycleData, EPG_SERVICE_NAME,
                                EPG_CFILE_SCHEMA_VERSION, &validationResult, &rc);
        if (NULL != pService->pCycleFile)
        {
            service = pService;

            if (SXM_CFILE_FULLY_VALID != validationResult)
            {
                memset(pService->pCycleData, 0, sizeof(EpgCycleData));

                sxm_cfile_set_format(&pService->pCycleData->sFileRoot,
                            EPG_SERVICE_NAME, EPG_CFILE_SCHEMA_VERSION);

                rc = sxm_cfile_add_section(&pService->pCycleData->sFileRoot,
                        EPG_INDEX_OFFSET, CSIZE(EpgAuPoolIndex, EPG_NUM_AU_POOLS));
                if (SXM_E_OK == rc)
                {
                    rc = sxm_cfile_add_dsection(&pService->pCycleData->sFileRoot,
                                            EPG_AU_HEAP_OFFSET, sizeof(EpgAU),
                                            EPG_NUM_AU_TOTAL_MAX * EPG_NUM_AU_POOLS);
                    if (SXM_E_OK == rc)
                    {
                        // Cycle file is (re)created and therefore updated
                        pService->cfile_updated = TRUE;

                        if (SXM_CFILE_NOT_INITIALIZED == validationResult)
                        {
                            DEBUG_PKT("Created CFile");
                        }
                        else
                        {
                            WARN_PKT("Reset CFile");
                        }
                    }
                    else
                    {
                        ERROR_PKT("Failed to add CFile section[%u]:HEAP (%s)",
                                  EPG_AU_HEAP_OFFSET, sxm_sdk_format_result(rc));
                    }
                }
                else
                {
                    ERROR_PKT("Failed to add CFile section[%u]:INDEX (%s)",
                              EPG_INDEX_OFFSET, sxm_sdk_format_result(rc));
                }
            }

            if (SXM_E_OK == rc)
            {
                // Init schedule data
                initSchedule(&pService->processingSchedule);
                initSchedule(&pService->currentSchedule);

                // Decode previously received schedule data if available
                decodeLoadedScheduleData();
            }
            else
            {
                /* Cleanup */
                sxe_free(pService->pCycleData);
                pService->pCycleData = NULL;

                sxm_cfile_close(pService->pCycleFile, NULL);
                pService->pCycleFile = NULL;

                service = NULL;
            }
        }
        else
        {
            ERROR_PKT("Failed to load CFile (%s)", sxm_sdk_format_result(rc));
        }
    }

    return rc;
}

void sxm_epg_protocol_stop(void)
{
    if (NULL != service)
    {
        if (NULL != service->pCycleData)
        {
            if (service->cfile_updated)
            {
                sxm_cfile_shutdown(service->pCycleFile,
                                   &service->pCycleData->sFileRoot);
            }
            else
            {
                sxm_cfile_close(service->pCycleFile, NULL);
            }

            service->pCycleFile = NULL;

            sxe_free(service->pCycleData);
            service->pCycleData = NULL;
        }

        cleanSchedule(&service->currentSchedule);
        cleanSchedule(&service->processingSchedule);

        service = NULL;
    }

    return;
}

/******************************************************************************
 *                                                                            *
 *                       C-file operations                                    *
 *                       =================                                    *
 *                                                                            *
 ******************************************************************************/
/***************************************************************************//**
 *
 * Writes updated C-file to file system
 *
 * \param[in] pService service instance
 * \param[out] pStat I/O statistics if requested
 *
 * \retval  SXM_E_OK     Data has been written to file system successfully.
 * \retval  SXM_E_PIPE   Error writing to file system
 *
 ********************************************************************************/
int sxm_epg_commit(EpgService *pService, SXMIOStat *pStat) {
    int rc = SXM_E_OK;

    LOCK(pService->cfile_mutex);

    if (pService->cfile_updated)
    {
        rc = sxm_cfile_secure_all(pService->pCycleFile,
                                  &pService->pCycleData->sFileRoot, pStat);
        if (rc == SXM_E_OK)
        {
            pService->cfile_updated = FALSE;
        }
        else
        {
            ERROR_PKT("CFile commit failed (%s)", sxm_sdk_format_result(rc));
        }
    }

    UNLOCK(pService->cfile_mutex);

    return rc;
}

/************************************************************************
 *                                                                      *
 *            User Collection and Extraction Requests                   *
 *            =======================================                   *
 *                                                                      *
 ************************************************************************/

// Set the parameters for one day's
// worth of programs for a single SID.
int sxm_epg_protocol_begin(byte day, ushort serviceId)
{
    int rc = SXM_E_OK;

    LOCK(service->service_mutex);

    if (service->extract.extractionInProgress != 0)
    {
        ERROR_EXT("Extraction already in progress");
        rc = SXM_E_BUSY;
    }
    else if (day >= service->currentSchedule.numSegmentsAssembled)
    {
        rc = SXM_E_NOENT;
    }
    else
    {
        byte gridSegmentIndex =
            service->currentSchedule.gridSegmentIndexes[day];
        EpgGridSegment *pGridSegment =
            &service->gridSegmentPool[gridSegmentIndex];
        EpgChannelSlot *pChanSlot = &pGridSegment->chanSlot[serviceId];

        if (0 == pChanSlot->numProgs)
        {
            rc = SXM_E_NOENT;
        }
        else
        {
            service->extract.day = day;
            service->extract.serviceId = serviceId;
            service->extract.progIndex = 0;
            service->extract.extractionInProgress = 1;
        }
    }

    UNLOCK(service->service_mutex);

    return rc;
}

static void copyProgramData(SXMEPGProgram *pProgram,
                            EpgProgramSlot *pProgSlot,
                            byte day,
                            ushort serviceId,
                            EpgSchedule *pSchedule)
{
    memset(pProgram, 0, sizeof(SXMEPGProgram));

    pProgram->sid = serviceId;
    pProgram->start_time =
        EPG_DAY_TIME_TO_UTC_TIME(pSchedule->epoch, day, pProgSlot->time);
    pProgram->duration = pProgSlot->duration;
    pProgram->series_id = pProgSlot->seriesId;
    pProgram->program_id = pProgSlot->programId;
    parseProgramFlags(pProgSlot->flags, pProgram);
    copyString(pProgSlot->progNameShortIdx,
        pProgram->spname, EPG_SHORT_NAME_LEN_MAX);
    copyString(pProgSlot->progNameLongIdx,
        pProgram->lpname, EPG_LONG_NAME_LEN_MAX);
    copyString(pProgSlot->seriesDescIdx,
        pProgram->sdesc, EPG_SERIES_DESC_LEN_MAX);
    copyString(pProgSlot->progDescIdx,
        pProgram->pdesc, EPG_PROGRAM_DESC_LEN_MAX);
    pProgram->original_air_date = pProgSlot->originalDate;
    pProgram->tcnt = pProgSlot->numTopics;
    memcpy(pProgram->topic,
           pProgSlot->topics,
           pProgram->tcnt * sizeof(ushort));

    return;
}

// Return the next program for that day and SID
int sxm_epg_protocol_extract_program(SXMEPGProgram *pRet)
{
    byte gridSegmentIndex;
    EpgGridSegment *pGridSegment;
    EpgChannelSlot *pChanSlot;
    EpgProgramSlot *pProgSlot;

    if (service->extract.extractionInProgress == 0)
    {
        ERROR_EXT("Extraction not in progress");
        return SXM_E_STATE;
    }

    gridSegmentIndex =
        service->currentSchedule.gridSegmentIndexes[service->extract.day];

    pGridSegment = &service->gridSegmentPool[gridSegmentIndex];

    pChanSlot = &pGridSegment->chanSlot[service->extract.serviceId];

    if (service->extract.progIndex >= pChanSlot->numProgs)
    {
        return SXM_E_NOENT;
    }

    pProgSlot = pChanSlot->progSlot[service->extract.progIndex++];

    copyProgramData(pRet,
                    pProgSlot,
                    service->extract.day,
                    service->extract.serviceId,
                    &service->currentSchedule);

    return SXM_E_OK;
}

// Unlock the extractor
int sxm_epg_protocol_end(void)
{
    LOCK(service->service_mutex);

    if (service->extract.extractionInProgress == 0)
    {
        ERROR_EXT("Extraction not in progress");
        UNLOCK(service->service_mutex);
        return SXM_E_STATE;
    }

    service->extract.extractionInProgress = 0;

    UNLOCK(service->service_mutex);

    return SXM_E_OK;
}

// Return the program for a day+time on a SID
int sxm_epg_protocol_get_program(byte day,
                                 ushort serviceId,
                                 uint time,
                                 SXMEPGProgram *pRet)
{
    int rc;

    LOCK(service->service_mutex);

    if (service->extract.extractionInProgress != 0)
    {
        ERROR_EXT("Extraction in progress");
        rc = SXM_E_BUSY;
    }
    else if (day >= service->currentSchedule.numSegmentsAssembled)
    {
        rc = SXM_E_NOENT;
    }
    else
    {
        EpgProgramSlot *pProgSlot =
            findProgSlotWithinTime(&service->currentSchedule,
                                   serviceId, day, time);
        if (pProgSlot == NULL)
        {
            rc = SXM_E_NOENT;
        }
        else
        {
            copyProgramData(pRet,
                            pProgSlot,
                            day,
                            serviceId,
                            &service->currentSchedule);
            rc = SXM_E_OK;
        }
    }

    UNLOCK(service->service_mutex);

    return rc;
}

/************************************************************************
 *                                                                      *
 *            Collection Layer                                          *
 *            ================                                          *
 *                                                                      *
 ************************************************************************/

static void freeAu(EpgAuIndex *pAuIndex)
{
    EpgAU *pAU = NULL;

    if (pAuIndex->auSize == 0)
    {
        // The slot is not allocated
        DEBUG_PKT("AU[%u] is not allocated", pAuIndex->auHeapIndex);
        return;
    }

    pAuIndex->auSize = 0;

    pAU = &service->pCycleData->uHeap.heap[pAuIndex->auHeapIndex].heap;

    if (pAU->refCount > 0)
    {
        pAU->refCount--;

        if (pAU->refCount == 0)
        {
            sxm_cfile_map_free(&service->pCycleData->sFileRoot,
                               EPG_AU_HEAP_OFFSET, pAuIndex->auHeapIndex, 1);
            DEBUG_PKT("AU[%u] is removed", pAuIndex->auHeapIndex);
        }
        else
        {
            DEBUG_PKT("AU[%u] in use (refCount: %u)",
                      pAuIndex->auHeapIndex, pAU->refCount);
        }
    }

    return;
}

static void cleanAuPoolSegment(EpgAuPoolIndex *pIndex, byte day)
{
    EpgSegmentIndex *pSegIndex = &(pIndex->segmentIndex[day]);
    byte auNum = 0;

    // Reset Grid AUs
    for (auNum = 0; auNum < pSegIndex->numGridAuTotal; auNum++)
    {
        DEBUG_REQ("Removing GRID AU %u:%u", day, auNum);
        freeAu(&pIndex->gridAuIndex[auNum][day]);
    }
    pSegIndex->numGridAuSaved = 0;
    pSegIndex->numGridAuTotal = 0;

    // Reset Text AUs
    for (auNum = 0; auNum < pSegIndex->numTextAuTotal; auNum++)
    {
        DEBUG_REQ("Removing TEXT AU %u:%u", day, auNum);
        freeAu(&pIndex->textAuIndex[auNum][day]);
    }
    pSegIndex->numTextAuSaved = 0;
    pSegIndex->numTextAuTotal = 0;

    return;
}

static void cleanAuPool(EpgAuPoolIndex *pIndex)
{
    byte segNum = 0;

    for (segNum = 0; segNum < EPG_NUM_DAYS_MAX; segNum++)
    {
        DEBUG_REQ("Removing SEGMENT %u", segNum);
        cleanAuPoolSegment(pIndex, segNum);
    }

    memset(pIndex, 0, sizeof(EpgAuPoolIndex));

    return;
}

static void copyAuPool(EpgAuPoolIndex *pSrc, EpgAuPoolIndex *pDst)
{
    byte segNum = 0;
    byte auNum = 0;
    ushort auPoolIndex = 0;

    // Clean pool
    cleanAuPool(pDst);
    // Copy index data
    memcpy(pDst, pSrc, sizeof(EpgAuPoolIndex));

    // Update AUs references
    for (segNum = 0; segNum < service->numSegmentsToRecieve; segNum++)
    {
        // Update Grid AUs reference counters
        for (auNum = 0; auNum < pDst->segmentIndex[segNum].numGridAuTotal; auNum++)
        {
            // Check if AU is allocated
            if (pDst->gridAuIndex[auNum][segNum].auSize != 0)
            {
                auPoolIndex = pDst->gridAuIndex[auNum][segNum].auHeapIndex;
                service->pCycleData->uHeap.heap[auPoolIndex].heap.refCount++;

                DEBUG_PKT("GRID AU %u:%u refCount = %u", segNum, auNum,
                    service->pCycleData->uHeap.heap[auPoolIndex].heap.refCount);
            }
        }

        // Update Text AUs reference counters
        for (auNum = 0; auNum < pDst->segmentIndex[segNum].numTextAuTotal; auNum++)
        {
            // Check if AU is allocated
            if (pDst->textAuIndex[auNum][segNum].auSize != 0)
            {
                auPoolIndex = pDst->textAuIndex[auNum][segNum].auHeapIndex;
                service->pCycleData->uHeap.heap[auPoolIndex].heap.refCount++;

                DEBUG_REQ("TEXT AU %u:%u refCount = %u", segNum, auNum,
                    service->pCycleData->uHeap.heap[auPoolIndex].heap.refCount);
            }
        }
    }

    return;
}

static void checkSegmentsReadiness(void)
{
    byte segNumber = 0;
    EpgAuPoolIndex *pIndex = service->pAuPoolIndex;
    EpgSegmentIndex *pSegIndex = NULL;

    for (segNumber = pIndex->numSegmentsReady;
         segNumber < service->numSegmentsToRecieve;
         segNumber++)
    {
        pSegIndex = &(pIndex->segmentIndex[segNumber]);

        if ((pSegIndex->numGridAuSaved == 0) ||
            (pSegIndex->numTextAuSaved == 0) ||
            (pSegIndex->numGridAuSaved != pSegIndex->numGridAuTotal) ||
            (pSegIndex->numTextAuSaved != pSegIndex->numTextAuTotal))
        {
            DEBUG_PKT("SEGMENT %u IS INCOMPLETE. "
                "GRID AUs: %u/%u; TEXT AUs: %u/%u",
                segNumber, pSegIndex->numGridAuSaved,
                pSegIndex->numGridAuTotal,
                pSegIndex->numTextAuSaved,
                pSegIndex->numTextAuTotal);
            break;
        }

        pIndex->numSegmentsReady++;

        EVENT_PKT("ALL SEGMENT %u AUs ASSEMBLED", segNumber);

        dbgPrintAuPools(); // For debug only
    }

    LOCK(service->service_mutex);

    // Check if schedule can be updated at this moment
    if (service->extract.extractionInProgress != 0)
    {
        // Schedule extraction is in progress,
        // so it will be updated on extraction completion.
        DEBUG_PKT("Schedule extraction is in progress. "
            "Schedule data will be updated after extraction"
            " complete.");
    }
    else
    {
        // Update schedule with the data
        // collected in the AU Pool.
        updateSchedule(TRUE);
    }

    UNLOCK(service->service_mutex);

    return;
}

static void handleAuPoolVersionChange(void)
{
    // Get current AU Pool Index structure
    EpgAuPoolIndex *pIndex = service->pAuPoolIndex;

    if (pIndex->numSegmentsReady < EPG_NUM_REQUIRED_SEGMENTS_MIN)
    {
        DEBUG_PKT("Current AU Pool[%u] contains %u received segment(s) "
            "of %u minimum required. Continue collecting AUs "
            "to the current AU Pool.",
            service->currentAuPoolIndex, pIndex->numSegmentsReady,
            EPG_NUM_REQUIRED_SEGMENTS_MIN);
        return;
    }

    DEBUG_PKT("Current AU Pool[%u] contains %u received segment(s) "
        "so AU Pool should be switched.",
        service->currentAuPoolIndex, pIndex->numSegmentsReady);

    // Switch AU Pool pointer
    service->currentAuPoolIndex =
        (byte)((service->currentAuPoolIndex + 1) % EPG_NUM_AU_POOLS);
    service->pAuPoolIndex =
        &(service->pCycleData->uIndex.index[service->currentAuPoolIndex]);

    // Copy AU Pool
    copyAuPool(pIndex, service->pAuPoolIndex);

    DEBUG_PKT("Current AU Pool is switched to %u",
              service->currentAuPoolIndex);

    return;
}

// Return value: Non-zero - if a version is accepted, 0 - otherwise
static byte processScheduleVersion(ushort receivedEpoch,
                                   byte receivedVersion)
{
    byte bVersionChanged = 0;
    byte bVersionAccepted = 1;

    DEBUG_PKT("CURRENT SCHEDULE:    EPOCH: %u   VERSION: %u",
              service->pAuPoolIndex->epoch, service->pAuPoolIndex->version);
    DEBUG_PKT("INCOMING SCHEDULE:   EPOCH: %u   VERSION: %u",
              receivedEpoch, receivedVersion);

    // Check if Epoch is changed
    if (receivedEpoch != service->pAuPoolIndex->epoch)
    {
        bVersionChanged = 1;
        bVersionAccepted = 1;
    }
    // There can be a situation when schedule version is updated,
    // but several AUs with old version can be broadcasted after version change.
    else if (receivedVersion < service->pAuPoolIndex->version)
    {
        DEBUG_PKT("VERSION CHANGE (%u->%u) IS IGNORED",
            service->pAuPoolIndex->version, receivedVersion);
        bVersionAccepted = 0;
    }
    else if (receivedVersion > service->pAuPoolIndex->version)
    {
        bVersionChanged = 1;
    }

    if (bVersionChanged)
    {
        LOCK(service->service_mutex);

        // Exchange AU Pools if required
        handleAuPoolVersionChange();

        // Clean all segments in the AU Pool
        EVENT_PKT("VERSION IS CHANGED. CLEAN AU POOL.");

        cleanAuPool(service->pAuPoolIndex);

        // Save new version
        service->pAuPoolIndex->epoch = receivedEpoch;
        service->pAuPoolIndex->version = receivedVersion;

        // Update decoded schedule appropriately
        handleScheduleVersionChange(receivedEpoch, receivedVersion);

        service->cfile_updated = TRUE;

        UNLOCK(service->service_mutex);
    }

    return bVersionAccepted;
}

static void processGridMessage(byte day,
                               SXMBitBuff *pkt,
                               byte *pBuff,
                               ushort bufSize)
{
    uint readValue = 0;
    byte numAuTotal = 1;
    byte auSequenceNumber = 0;
    EpgAuPoolIndex *pIndex = service->pAuPoolIndex;
    EpgSegmentIndex *pSegIndex = &pIndex->segmentIndex[day];
    EpgAuIndex *pGridAuIndex = NULL;

    // Try to save AU if it is not yet saved.

    // Read Grid AU header. Skip some data for now
    // (all fields will be processed upon schedule extraction).
    SKIP(EPG_AU_HEADER_SERSIZE_BITLEN);
    SKIP(EPG_AU_HEADER_PROGSIZE_BITLEN);
    SKIP(EPG_AU_HEADER_ISIZE_BITLEN);
    SKIP(EPG_AU_HEADER_TSIZE_BITLEN);
    if (FLAG())
    {
        NEXT(readValue, EPG_AU_HEADER_CTSIZE_BITLEN) + 1;
        NEXT_TO_ADD(byte, numAuTotal, readValue, 1);
        NEXT_TO(byte, auSequenceNumber, readValue);
    }

    if (pkt->err != 0)
    {
        ERROR_PKT("Failed to read Grid AU Header");
        return;
    }

    if (numAuTotal > EPG_NUM_GRID_AU_IN_DAY_MAX)
    {
        ERROR_PKT("Max number of Grid AUs exceeded (%u > %u)",
                  numAuTotal, EPG_NUM_GRID_AU_IN_DAY_MAX);
        return;
    }

    // Save number of AUs
    pSegIndex->numGridAuTotal = numAuTotal;

    pGridAuIndex = &(pIndex->gridAuIndex[auSequenceNumber][day]);

    // Check if AU is already saved
    if (pGridAuIndex->auSize != 0)
    {
        DEBUG_PKT("GRID AU %u:%u IS ALREADY SAVED",
                  day, auSequenceNumber);
        return;
    }

    // AU is not yet saved. Get available pool heap slot for one AU.
    pGridAuIndex->auHeapIndex =
        (byte)sxm_cfile_map_alloc(&service->pCycleData->sFileRoot, EPG_AU_HEAP_OFFSET, 1);
    if (0xff == pGridAuIndex->auHeapIndex)
    {
        ERROR_PKT("Failed to allocate heap slot for Grid AU %u:%u",
                  day, auSequenceNumber);
        return;
    }

    // Copy AU payload
    memcpy(service->pCycleData->uHeap.heap[pGridAuIndex->auHeapIndex].heap.auData, pBuff, bufSize);
    pGridAuIndex->auSize = bufSize;

    pSegIndex->numGridAuSaved++;

    // Set reference counter
    service->pCycleData->uHeap.heap[pGridAuIndex->auHeapIndex].heap.refCount = 1;

    service->cfile_updated = TRUE;

    DEBUG_PKT("SAVED GRID AU %u:%u", day, auSequenceNumber);

    return;
}

static void processTextMessage(byte day,
                               SXMBitBuff *pkt,
                               byte *pBuff,
                               ushort bufSize)
{
    uint readValue = 0;
    byte numAuTotal = 1;
    byte auSequenceNumber = 0;
    EpgAuPoolIndex *pIndex = service->pAuPoolIndex;
    EpgSegmentIndex *pSegIndex = &(pIndex->segmentIndex[day]);
    EpgAuIndex *pTextAuIndex = NULL;

    // Try to save AU, if AU is not yet saved.

    // Read Text AU header. Skip some data for now
    // (all fields will be processed upon schedule extraction).
    SKIP(EPG_AU_HEADER_NOSTRING_BITLEN);
    SKIP(EPG_AU_HEADER_FILESIZE_BITLEN);
    if (FLAG())
    {
        NEXT(readValue, EPG_AU_HEADER_CTSIZE_BITLEN) + 1;
        NEXT_TO_ADD(byte, numAuTotal, readValue, 1);
        NEXT_TO(byte, auSequenceNumber, readValue);
    }

    if (pkt->err != 0)
    {
        ERROR_PKT("Failed to read Text AU Header");
        return;
    }

    if (numAuTotal > EPG_NUM_TEXT_AU_IN_DAY_MAX)
    {
        ERROR_PKT("Max number of Text AUs exceeded (%u > %u)",
                  numAuTotal, EPG_NUM_TEXT_AU_IN_DAY_MAX);
        return;
    }

    // Save number of AUs
    pSegIndex->numTextAuTotal = numAuTotal;

    pTextAuIndex = &(pIndex->textAuIndex[auSequenceNumber][day]);

    // Check if AU is already saved
    if (pTextAuIndex->auSize != 0)
    {
        DEBUG_PKT("TEXT AU %u:%u IS ALREADY SAVED",
                  day, auSequenceNumber);
        return;
    }

    // AU is not yet saved. Get available pool heap slot for one AU.
    pTextAuIndex->auHeapIndex =
        (byte)sxm_cfile_map_alloc(&service->pCycleData->sFileRoot, EPG_AU_HEAP_OFFSET, 1);
    if (0xff == pTextAuIndex->auHeapIndex)
    {
        ERROR_PKT("Failed to allocate heap slot for Text AU %u:%u",
                  day, auSequenceNumber);
        return;
    }

    // Copy AU Payload
    memcpy(service->pCycleData->uHeap.heap[pTextAuIndex->auHeapIndex].heap.auData, pBuff, bufSize);
    pTextAuIndex->auSize = bufSize;

    pSegIndex->numTextAuSaved++;

    // Set reference counter
    service->pCycleData->uHeap.heap[pTextAuIndex->auHeapIndex].heap.refCount = 1;

    service->cfile_updated = TRUE;

    DEBUG_PKT("SAVED TEXT AU %u:%u", day, auSequenceNumber);

    return;
}

static void processScheduleMessage(SXMBitBuff *pkt,
                                   byte *pBuff,
                                   ushort bufSize)
{
    byte typeFlag = EPG_AU_HEADER_TFLAG_GRID;
    byte receivedVersion = 0;
    ushort receivedEpoch = 0;
    byte numSegTotal = 0;
    byte segNumber = 0;

    // 1) Read and process common data

    // Message type (TFLAG field)
    NEXT_TO(byte, typeFlag, EPG_AU_HEADER_TFLAG_BITLEN);
    // Schedule version
    NEXT_TO(byte, receivedVersion, EPG_AU_HEADER_SHVER_BITLEN);
    // Epoch
    NEXT_TO(ushort, receivedEpoch, EPG_AU_HEADER_EPOCH_BITLEN);
    // Total number of segments
    NEXT_TO_ADD(byte, numSegTotal, EPG_AU_HEADER_NOSEG_BITLEN, 1);
    // Segment number
    NEXT_TO(byte, segNumber, EPG_AU_HEADER_SHSEG_BITLEN);

    if (pkt->err != 0)
    {
        ERROR_PKT("Failed to read Schedule AU Header");
        return;
    }

    DEBUG_PKT("%s AU HEADER:      EPOCH: %u   SCHVER:  %d  NOSEG: %u/%u  SCHSEG: %u",
              typeFlag == EPG_AU_HEADER_TFLAG_GRID ? "GRID" : "TEXT",
              receivedEpoch, receivedVersion, numSegTotal,
              service->numSegmentsToRecieve, segNumber);

    // Check segment number
    if (segNumber >= service->numSegmentsToRecieve)
    {
        DEBUG_PKT("Unnecessary segment %u is ignored", segNumber);
        return;
    }

    // Set epoch of segment 0 of incoming schedule
    receivedEpoch = (ushort)(receivedEpoch - segNumber);

    LOCK(service->cfile_mutex);

    // Process version info. Non-zero result means that version is accepted.
    if (processScheduleVersion(receivedEpoch, receivedVersion) == 0)
    {
        // The version is not accepted
        DEBUG_PKT("Ignored segment %u with version %u",
                  segNumber, receivedVersion);
        UNLOCK(service->cfile_mutex);
        return;
    }

    // Save general segment's info
    service->pAuPoolIndex->segmentIndex[segNumber].version = receivedVersion;

    // 2) Read and process specific data depending on message type
    if (EPG_AU_HEADER_TFLAG_GRID == typeFlag)
    {
        processGridMessage(segNumber, pkt, pBuff, bufSize);
    }
    else
    {
        processTextMessage(segNumber, pkt, pBuff, bufSize);
    }

    // 3) Check for segment completion, assemble schedule data
    // and report "DAY UPDATE" event to the application
    // for each newly assembled schedule segment.
    checkSegmentsReadiness();

    UNLOCK(service->cfile_mutex);

    return;
}

static void processScheduleVersioningMessage(SXMBitBuff *pkt)
{
    byte newVersion;
    ushort newEpoch;
    byte bVersionChanged = 0;
    byte numSegTotal = 0;
    byte segNumber = 0;
    byte segVersion = 0;

    LOCK(service->service_mutex);

    do
    {
        // Skip reserved bit
        SKIP(EPG_AU_HEADER_SSV_RESERVED_BITLEN);
        // Schedule version
        NEXT_TO(byte, newVersion, EPG_AU_HEADER_SHVER_BITLEN);
        // Epoch
        NEXT_TO(ushort, newEpoch, EPG_AU_HEADER_EPOCH_BITLEN);

        if (pkt->err != 0)
        {
            ERROR_PKT("Failed to read SSV Header");
            break;
        }

        DEBUG_PKT("SSV: Current schedule   EPOCH:%u  VERSION:%u",
            service->pAuPoolIndex->epoch, service->pAuPoolIndex->version);
        DEBUG_PKT("SSV: Incoming schedule  EPOCH:%u  VERSION:%u",
            newEpoch, newVersion);

        // Compare Version and Epoch
        if ((newEpoch != service->pAuPoolIndex->epoch) ||
            (newVersion < service->pAuPoolIndex->version))
        {
            // All segments shall be processed again in numerical order.
            // So clean all segments (delete collected AUs).
            EVENT_PKT("SSV: Version is entirely changed. Clean all segments.");
            bVersionChanged = 1;
            // Exchange AU Pools if required
            handleAuPoolVersionChange();
            // Clean AU Pool data
            cleanAuPool(service->pAuPoolIndex);
            break;
        }
        else if (newVersion == service->pAuPoolIndex->version)
        {
            // Version is not changed. Do nothing.
            DEBUG_PKT("SSV: Version is not changed");
            bVersionChanged = 0;
            break;
        }

        bVersionChanged = 1;
        // Exchange AU Pools if required
        handleAuPoolVersionChange();

        // Check segments versions

        // Read Number of Segments
        NEXT_TO_ADD(byte, numSegTotal, EPG_AU_HEADER_NOSEG_BITLEN, 1);
        if (pkt->err != 0)
        {
            ERROR_PKT("Failed to read NOSEG");
            break;
        }

        // Limit number of segments
        if (numSegTotal > service->numSegmentsToRecieve)
        {
            numSegTotal = service->numSegmentsToRecieve;
        }

        // Read segments versions
        for (segNumber = 0; segNumber < numSegTotal; segNumber++)
        {
            // Segment Version
            NEXT_TO(byte, segVersion, EPG_SSV_SEGVER_BITLEN);
            if (pkt->err != 0)
            {
                ERROR_PKT("Failed to read SEGVER");
                break;
            }

            DEBUG_PKT("SSV: Segment %u  Version %u",
                      segNumber, segVersion);

            // Reset all segments with new version
            // higher than current schedule version.
            if (segVersion > service->pAuPoolIndex->version)
            {
                EVENT_PKT("SSV: Segment %u version is changed."
                          " Clean segment AU data.", segNumber);
                // Clean collected AUs for this segment
                cleanAuPoolSegment(service->pAuPoolIndex, segNumber);

                // Set counters to the lowest resetted segment number
                if (service->pAuPoolIndex->numSegmentsReady > segNumber)
                {
                    service->pAuPoolIndex->numSegmentsReady = segNumber;
                }
            }
        }

        // Don't save extra data, just skip it.

    } while (0);

    if (bVersionChanged)
    {
        // Save new version
        service->pAuPoolIndex->epoch = newEpoch;
        service->pAuPoolIndex->version = newVersion;

        // Update schedule appropriately
        handleScheduleVersionChange(newEpoch, newVersion);

        // Reassemble schedule
        updateSchedule(TRUE);

        service->cfile_updated = TRUE;
    }

    UNLOCK(service->service_mutex);

    return;
}

void sxm_epg_complete_au(byte *pBuff, int bufSize, ptr dsuser)
{
    SXMBitBuff bitBuf;
    // This variable name is used in pre-defined macros
    SXMBitBuff *pkt = &bitBuf;
    uint readValue = 0;

    UNUSED_VAR(dsuser);

#ifdef SXM_DEBUG_PKT_METRICS
    // Update statistics
    epg_packets++;
    epg_bytes += bufSize;
#endif //#ifdef SXM_DEBUG_PKT_METRICS

    DEBUG_PKT("========================== EPG AU PROCESSING ===========================");

    // Prepare bit buffer (excluding CRC).
    sxm_bitbuff_setup(pkt, pBuff, (uint)bufSize - CRC_BYTELEN);

    // Read and verify Protocol Version
    NEXT(readValue, EPG_AU_HEADER_PVN_BITLEN);
    if ((pkt->err != 0) || (EPG_PVN_VAL != readValue))
    {
        ERROR_PKT("Version verification failed (%u != %u)",
                  readValue, EPG_PVN_VAL);
        return;
    }

    // Verify CRC
    if (sxm_crc32_check(pBuff, (uint)bufSize, &readValue) == 0U)
    {
        WARN_PKT("CRC check failed. AU CRC: 0x%X", readValue);
        return;
    }

    // Read and check Carousel ID
    NEXT(readValue, EPG_AU_HEADER_CARID_BITLEN);
    if (pkt->err != 0)
    {
        ERROR_PKT("Failed to read CARID");
        return;
    }

    switch (readValue)
    {
    case EPG_AU_HEADER_CARID_SCHEDULE_TODAY:
    case EPG_AU_HEADER_CARID_SCHEDULE_UPCOMING:
        DEBUG_PKT("MSG TYPE: Schedule Message");
        processScheduleMessage(pkt, pBuff, (ushort)bufSize);
        break;

    case EPG_AU_HEADER_CARID_SCHEDULE_VERSIONING:
        DEBUG_PKT("MSG TYPE: Schedule Segment Versioning Message");
        processScheduleVersioningMessage(pkt);
        break;

    case EPG_AU_HEADER_CARID_PAM:
        DEBUG_PKT("MSG TYPE: Program Announcement Message");
        break;

    case EPG_AU_HEADER_CARID_TAD:
        DEBUG_PKT("MSG TYPE: Table Affinity Message");
        break;

    case EPG_AU_HEADER_CARID_PROFILE_CONFIG:
        DEBUG_PKT("MSG TYPE: Profile Configuration Message");
        break;

    default:
        ERROR_PKT("Unknown Message Type: %d", readValue);
        break;
    };

    return;
}
#endif /* SXM_USE_EPG */
