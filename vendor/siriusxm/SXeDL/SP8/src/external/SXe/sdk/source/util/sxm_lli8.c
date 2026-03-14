/******************************************************************************/
/*                Copyright (c) Sirius XM Satellite Radio, Inc.               */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Satellite Radio, Inc.      */
/******************************************************************************/
/***************************************************************************//**
 *
 * \file sxm_lli8.c
 * \author Leslie French $
 * \date 8/1/2014
 * \brief Implementation of the common Low-level-interface API
 *        for components using the SDK directly.
 *
 ********************************************************************************/
#if !defined(SXM_USE_SMS)
#include <sxm_build.h>

#if (SXM_USE_GEN8)

#define DEBUG_VAR (currService->ds->debug_level)
#define DEBUG_TAG (&currService->ds->service[0])

#include <sxm_sdk.h>
#include <util/sxm_msg_queue_incl.h>
#include <sxi8/sxm_sxi8_internal.h>
#include "sxm_link8.h"
#include <util/sxm_common_internal.h>
#include <util/sxm_noname_internal.h>
#include <util/sxm_iomanager_internal.h>

#include "lli.h"

/* LLI service thread message queue size */
#define LLI_MSG_QUEUE_SIZE  (16)

/** LLI Monitor Messages */
enum {
    LLI_DATAPACKET_MSG_TYPE    = 0xFFF9, //!< New data packet
    LLI_RFD_UPDATED_MSG_TYPE   = 0xFFFA, //!< RFD Updated
    LLI_TIME_MSG_TYPE          = 0xFFFB, //!< Time received
    LLI_CONN_READY_MSG_TYPE    = 0xFFFC, //!< Connection is ready
    LLI_SUBS_UPDATE_MSG_TYPE   = 0xFFFD, //!< Subscription update
    LLI_LINK_LOSS_MSG_TYPE     = 0xFFFE, //!< Link/Connection loss
    LLI_STOP_MSG_TYPE          = 0xFFFF  //!< Stop message processing / stop thread
};

/** Defines size of the max supported message */
#define LLI_MAX_MSG_SIZE (2048)
/** Defines thread name prefix */
#define LLI_THREAD_NAME_PREFIX "lli_"
/** Defines macro to pack dsi index into the message's content */
#define LLI_MAKE_PARAM(_dsi, _dsi_idx) (((_dsi) & 0xFFFF) | ((_dsi_idx) << 16))
/** Defines macro to unpack dsi index */
#define LLI_UNPACK_DSI(_v) ((_v) & 0xFFFF)
/** Defines macro to unpack original param aka dsi */
#define LLI_UNPACK_DSI_IDX(_v) (((_v) >> 16) & 0xFFFF)

/** Calculates index of assembly from dsi/dmi indexes */
#define LLI_ASSEMBLY_INDEX(_dsi_idx, _dmi_idx) (_dsi_idx * SXI_SP_MAX_DMI_CNT + _dmi_idx)

enum {
    /** Defines location of DMI in Packet Dispatch */
    SXM_LLI_DMI_OFFSET        = 2,
    /** Defines location of Packet start in Packet Dispatch */
    SXM_LLI_DATA_OFFSET       = 6,
    /** Defines location of PCNT (packet size) in Packet Dispatch */
    SXM_LLI_PCNT_OFFSET       = 8,
    /** Defines location of Packet data in Packet Dispatch */
    SXM_LLI_MSG_OFFSET        = 10,
    /** Mask to extract PCNT bits from Packet header */
    SXM_LLI_PCNT_MASK         = 0x3FF,
    /** Masks to extract SOA and EOA bit from Packet header */
    SXM_LLI_SOA_MASK          = 0x800000,
    /** Mask to extract EOA bit from Packet header */
    SXM_LLI_EOA_MASK          = 0x400000,
    SXM_LLI_SOA_EOA_MASK      = 0xC00000
};

typedef struct sxmsdkservice
{
    struct sxmsdkservice *link; //!< Reference to the next item inside the list
    SXMDataService *ds;         //!< Reference to the DS structure
    SXMThread_t pid;            //!< Monitor thread handle
    unsigned int radio;         //!< Data provider device's handle
    MSG_QUEUE_STRUCT mq;        //!< LLI queue
    SXMMutex_t qmutex;          //!< Queue attached mutex
    SXMMutex_t amutex;          //!< Assemblies protecting mutex
    SXMSdtp **assemblies;       //!< Array of assemblies for each service DSI/DMI
    uint asize;                 //!< Size of array of assemblies
    SXMList sar_pool;           //!< Pool of assemblies
    SXMRfdService rfd;          //!< RFD control structure
    SXMSXeTime_t timer_saved;   //!< Time of the latest timer notification
} SXMSDKService;

/** The structure used to pass payload data to a service monitor thread */
typedef struct {
    ushort size;                //!< Payload size
    byte dmi_idx;               //!< Index of related DMI in array of DMIs
    byte dsi_idx;               //!< Index of related DSI in array of DSIs
} LLIDataPacket;

/** Data services list protection */
static SXMMutex_t mutex = SXM_PAL_MUTEX_INITIALIZER;

/** Active data services linked list */
static SXMSDKService *root = NULL;

/***************************************************************************//**
 * Get a list of DMIs to filter for a given list of DSIs 
 *
 * This will build a DMI list for a given DSI 
 *
 * \param[in,out] fl Pointer to a list of DSIs to filter.
 *                dc Pointer to dmi count that gets built
 *                dmis Pointer to dmi list which gets built
 *                maxCount  max entry count of dmis
 *
 ******************************************************************************/
static void get_filter_dmi_list(SXMDataDsi *fl, UINT8 *dc, ushort *dmis, UINT8 maxCount)
{
    uint j;
    for  (j = 0; (*dc < maxCount) && (j < fl->dmi.dmic); j++)
    {
        if  (BITP(fl->filter, j))
        {
            dmis[(*dc)++] = fl->dmi.dmis[j];
        }
    }
    
    return;
}

/***************************************************************************//**
 * Rebuilds a list of DMIs to filter for a given list of DSIs.
 *
 * This will build a DMI list for a given DSI and send a monitor dispatch.
 * This may be used when the user sends a data filter request to update DMI's.
 *
 * \param[in] currService main service structure
 * \param[in,out] fl Pointer to a list of DSIs to filter.
 *
 ******************************************************************************/
static void rebuild_filter(SXMSDKService *currService, SXMDataDsi *fl)
{
    ushort dmis[sizeof(fl->filter) * SXM_ARCH_BITS_IN_BYTE];
    UINT8 dc = 0;

    LOCK(currService->qmutex);
    get_filter_dmi_list(fl, &dc, dmis, ARRAY_SIZE(dmis));
    UNLOCK(currService->qmutex);

    sxm_sxi8_data_service_monitor_dispatch(fl->dsi, (SXI8_DS_FILTER_ENABLE | dc), dmis);
    return;
}

/***************************************************************************//**
 * Removing assembly from DMI which is filtered out
 *
 * \param[in] currService main service structure
 * \param[in] idx index of assembly
 *
 ******************************************************************************/
static void remove_assembly(SXMSDKService *currService, uint idx)
{
    LOCK(currService->amutex);

    if (currService->assemblies[idx] != NULL)
    {
        /* placing assembly back to pool since its not needed */
        int rc;
        SXMSdtp *assembly = currService->assemblies[idx];
        currService->assemblies[idx] = NULL;
        rc = sxm_list_add(&currService->sar_pool, assembly, FALSE, NULL);
        if (rc != SXM_E_OK)
        {
            sxm_sdtp_delete(assembly);
            ERROR_LLI("Failed to return assembly to pool (%s)",
                      sxm_sdk_format_result(rc));
        }
    }

    UNLOCK(currService->amutex);

    return;
}

/***************************************************************************//**
 * Deallocating assemblies which are in the pool
 *
 * \param[in] pool List of assemblies
 *
 ******************************************************************************/
static void clean_pool(SXMList *pool)
{
    SXMListEntry *entry;

    entry = sxm_list_first(pool);
    while (entry != NULL)
    {
        if (sxm_list_remove(pool, entry) == SXM_E_OK)
        {
            sxm_sdtp_delete((SXMSdtp *)sxm_list_data(entry));
            entry = sxm_list_first(pool);
        }
        else
        {
            entry = NULL;
        }
    }

    return;
}

/***************************************************************************//**
 * This function passes provided payloads to a service monitor thread
 *
 * \param[in] currService main service structure
 * \param[in] payload received payload
 * \param[in] size number of bytes in payload
 * \param[in] dsi_idx an index of DSI structure in a service list of DSIs
 *                    for which payload is received
 * \param[in] dmi_idx an index of DMI in the DSI list of DMIs for
 *                    for which payload is received
 *
 * \retval SXM_E_OK data has been placed to queue
 * \retval SXM_E_NOMEM not enough memory to allocate buffer for data
 * \retval SXM_E_ERROR queue is broken
 * \retval SXM_E_RESOURCE queue is full
 *
 ******************************************************************************/
static int post_datapacket(SXMSDKService *currService, const void *payload,
                           ushort size, byte dsi_idx, byte dmi_idx)
{
    LLIDataPacket packet;
    SXMQueueMsgData sData[2];
    packet.dmi_idx = dmi_idx;
    packet.dsi_idx = dsi_idx;
    packet.size = size;

    sData[0].pData = &packet;
    sData[0].size = sizeof(packet);
    sData[1].pData = payload;
    sData[1].size = size;

    /* We have got our data packet */
    return sxm_queue_put_custom(&currService->mq, &sData[0],
                                LLI_DATAPACKET_MSG_TYPE,
                                ARRAY_SIZE(sData),
                                MSG_PRIO_NORMAL, NULL);
}

/***************************************************************************//**
 * This function invokes appropriate service's protocol AU processing routine.
 *
 * \param[in] currService Main service structure
 * \param[in] pPacket A structure containing message info
 * \param[in] pAuData Access Unit payload
 * \param[in] dataSize Access Unit payload size
 *
 ******************************************************************************/
static void process_au(SXMSDKService *currService,
                       LLIDataPacket *pPacket,
                       byte *pAuData, uint dataSize)
{
    if (dataSize >= currService->ds->minau)
    {
        if (NULL != currService->ds->complete_ex)
        {
            currService->ds->complete_ex(pAuData, dataSize,
                                    currService->ds->dsuser,
                                    currService->ds->dsis[pPacket->dsi_idx].dsi,
                                    currService->ds->dsis[pPacket->dsi_idx].dmi.dmis[pPacket->dmi_idx]);
        }
        else
        {
            currService->ds->complete(pAuData, (int)dataSize, currService->ds->dsuser);
        }
    }
    else
    {
        ERROR_LLI("Inappropriate data payload size: "
                  "%u < min (%u) byte(s) (DSI: %u, DMI: %u)",
                  dataSize, currService->ds->minau,
                  currService->ds->dsis[pPacket->dsi_idx].dsi,
                  currService->ds->dsis[pPacket->dsi_idx].dmi.dmis[pPacket->dmi_idx]);
    }

    return;
}

/***************************************************************************//**
 * This function processes sdtp packets
 *
 * \param[in] currService main service structure
 * \param[in] packet A structure containing message info
 * \param[in] payload message's payload
 *
 ******************************************************************************/
static void process_sdtp_packet(SXMSDKService *currService,
                                LLIDataPacket *packet,
                                byte *payload)
{
    /* determining state of assembly for dmi */
    SXMSdtp *assembly = NULL;
    uint idx = (uint)LLI_ASSEMBLY_INDEX(packet->dsi_idx, packet->dmi_idx);

    LOCK(currService->amutex);

    if (currService->assemblies[idx] == NULL)
    {
        /* assembly is not assigned, looking in a pool */
        SXMListEntry *vacant = sxm_list_first(&currService->sar_pool);
        if (vacant == NULL)
        {
            /* in case if pool is empty, let's create new entry */
            assembly = sxm_sdtp_new(currService->ds->maxau);
            if (assembly == NULL)
            {
                ERROR_LLI("Cannot allocate assembly");
            }
        }
        else
        {
            int rc = sxm_list_remove(&currService->sar_pool, vacant);
            if (rc != SXM_E_OK)
            {
                ERROR_LLI("Cannot take assembly from pool (%s)",
                          sxm_sdk_format_result(rc));
            }
            else
            {
                assembly = (SXMSdtp*) sxm_list_data(vacant);
            }
        }

        currService->assemblies[idx] = assembly;
    }
    else
    {
        assembly = currService->assemblies[idx];
    }

    UNLOCK(currService->amutex);

    if (assembly != NULL)
    {
        int rc = sxm_sdtp_add(assembly, payload + SXM_LLI_DATA_OFFSET);
        if (rc == SXM_E_OK)
        {
            DEBUG_LLI("Completed SDTP AU (DSI: %u, DMI: %u, Size: %4u)",
                      currService->ds->dsis[packet->dsi_idx].dsi,
                      currService->ds->dsis[packet->dsi_idx].dmi.dmis[packet->dmi_idx],
                      assembly->pl);

            process_au(currService, packet, assembly->buffer, assembly->pl);

            LOCK(currService->amutex);
            /* Packet has been assembled and processed by data service,
               assembly can be placed back to pool */
            currService->assemblies[idx] = NULL;
            rc = sxm_list_add(&currService->sar_pool, assembly, FALSE, NULL);
            if (rc != SXM_E_OK)
            {
                ERROR_LLI("Cannot place assembly to the pool (%s)",
                          sxm_sdk_format_result(rc));
                sxm_sdtp_delete(assembly);
            }
            UNLOCK(currService->amutex);
        }
        else if (SXM_E_NOENT != rc)
        {
            if (SXM_E_RESOURCE == rc)
            {
                PLOG_LLI("Rejected oversize SDTP packet(s) (%s) "
                    "(Already assembled size: %u, AU size max: %u, DSI: %u, DMI: %u)",
                    sxm_sdk_format_result(rc), assembly->pl, assembly->max,
                    currService->ds->dsis[packet->dsi_idx].dsi,
                    currService->ds->dsis[packet->dsi_idx].dmi.dmis[packet->dmi_idx]);
            }
            else {
                WARN_LLI("Dropped non sequential SDTP packet(s) (%s) "
                    "(Already assembled size: %u, AU size max: %u, DSI: %u, DMI: %u)",
                    sxm_sdk_format_result(rc), assembly->pl, assembly->max,
                    currService->ds->dsis[packet->dsi_idx].dsi,
                    currService->ds->dsis[packet->dsi_idx].dmi.dmis[packet->dmi_idx]);
            }
        }
    }

    return;
}

/***************************************************************************//**
 * Notifies the LLI about time update, called when TimeInd is received in
 * sxi thread.
 *
 * \param[in] t  Pointer to the current time in SXMTime structure
 *
 ******************************************************************************/
void sxm_lli_time_update(const SXMTime *t)
{
    SXMSDKService *currService;
    SXMSXeTime_t now = 0U;

    LOCK(mutex);
    for (currService = root; currService; currService = currService->link)
    {
        if (currService->ds->timer != NULL)
        {
            int rc;

            if (now == 0U)
            {
                now = sxm_sxe_time_encode_local(t);
            }

            rc = sxm_queue_put(&currService->mq, &now, LLI_TIME_MSG_TYPE,
                               sizeof(now), MSG_PRIO_NORMAL);

            DEBUG_LLI("Posted time %u (%s)", now, sxm_sdk_format_result(rc));
        }
    }
    UNLOCK(mutex);
    return;
}

/***************************************************************************//**
 *
 * This callback function receives the SXE8_DATA_MSG_TYPE messages from Link Layer.
 *
 * \param[in] type Message type (unused)
 * \param[in] payload Message payload
 * \param[in] size Size of the payload
 * \param[in] user Pointer to the user defined data, message queue
 *
 ******************************************************************************/
static void sxm_lli_link_data_callback(int type, const byte * payload,
                                       uint size, void * user)
{
    SXMSDKService *currService = (SXMSDKService *)user;
    const ushort dmi = (ushort)((payload[SXM_LLI_DMI_OFFSET] << 8) |
                                 payload[SXM_LLI_DMI_OFFSET + 1]);
    byte dsiIdx;
    BOOL found = FALSE;

    UNUSED_VAR(type);

    for (dsiIdx = 0; (dsiIdx < ARRAY_SIZE(currService->ds->dsis)) && (found == FALSE); ++dsiIdx)
    {
        if (currService->ds->dsis[dsiIdx].dsi != 0U)
        {
            byte dmiIdx;
            SXMDataDsi *fl = &currService->ds->dsis[dsiIdx];
            LOCK(currService->qmutex);
            for (dmiIdx = 0; dmiIdx < fl->dmi.dmic; ++dmiIdx)
            {
                if (fl->dmi.dmis[dmiIdx] == dmi)
                {
                    if (BITP(fl->filter, dmiIdx))
                    {
                        /* We have got our data packet */
                        found = TRUE;
                    }
                    break;
                }
            }
            UNLOCK(currService->qmutex);

            if (found == TRUE)
            {
                int rc = post_datapacket(currService, payload,
                                         (ushort)size, dsiIdx, dmiIdx);
                if (SXM_E_OK != rc) {
                    ERROR_LLI("Failed to post data packet (%s)"
                              "(DSI: %u, DMI: %u, size: %u)",
                              sxm_sdk_format_result(rc), fl->dsi, dmi, size);
                }
            }
        }
    }

    return;
}

/***************************************************************************//**
 *
 * This function collects and sets up the DMIs to monitor for the given Service.
 *
 * SXe this is running on the SXi thread, so post the callback data
 * into the service structure and let the monitor thread pick it up.
 *
 * \param[in] type Should be set to #SXM_CALLBACK_SUBS to indicate this is a
 *                 subscription based callback type or #SXM_CALLBACK_CONN_READY
 *                 that the connection is ready and the service start set up
 *                 monitors and filters.
 * \param[in] param Set to the DSI for the given Service.
 * \param[in] arg data service instance
 *
 ******************************************************************************/
static void sxm_callback(int type, int param, void *arg)
{
    SXMSDKService *currService = (SXMSDKService *)arg;
    uint i;

    if ((type != SXM_CALLBACK_SUBS) && (type != SXM_CALLBACK_CONN_READY))
    {
        /* This function has nothing to process anything except 
         * subscription status.
         */
        return;
    }

    /* The callback is called under the lock and can be modified under
     * lock only, thus, while this function is being executed the service
     * instance remains valid and there is no need to find the service
     * among those who are running now
     */
    for (i = 0; i < ARRAY_SIZE(currService->ds->dsis); ++i)
    {
        if (currService->ds->dsis[i].dsi == param)
        {
            uint msgType;
            /* pack the index of DSI into the parameter in addition
             * to the dsi which is already inside the param. Since
             * dsi can fit into 16 bit the upper 16 bits will be used
             * for dsi index within the service's structure
             */
            param = (int)LLI_MAKE_PARAM(param, i);
            msgType =
                (type == SXM_CALLBACK_SUBS) ? LLI_SUBS_UPDATE_MSG_TYPE :
                                              LLI_CONN_READY_MSG_TYPE;
            if (SXM_E_OK != sxm_queue_put(&currService->mq, &param,
                                          msgType, sizeof(param),
                                          MSG_PRIO_NORMAL_PLUS))
            {
                PLOG_LLI("Failed to put message %u", msgType);
            }
            else {
                DEBUG_LLI("DSI %d found, posting message %u",
                          LLI_UNPACK_DSI(param), msgType);
            }
            break;
        }
    }

    return;
}

/************************************************************************
 *                                                                      *
 *            The Data Service Monitor (I/O) Thread                     *
 *            =====================================                     *
 *                                                                      *
 ************************************************************************/

/***************************************************************************//**
 * The function checks if timer is set and invokes specified timer callback
 * if timeout exceeds.
 *
 * \param[in] currService Pointer to the Service Structure for the Service
 *                        calling this function.
 *
 ******************************************************************************/
static void sxm_lli_timer_handler(SXMSDKService *currService, SXMSXeTime_t now)
{
    LOCK(mutex);
    if (currService->ds->timer != NULL)
    {
        if (now == 0U)
        {
            now = sxm_sxe_time_now();
        }

        /* Don't call the first time, when timer_saved is still 0 */
        if (0U != currService->timer_saved)
        {
            if ((now - currService->timer_saved) >= currService->ds->timer_mins)
            {
                UNLOCK(mutex);
                currService->ds->timer(currService->ds->dsuser);
                LOCK(mutex);
                currService->timer_saved = now;
            }
        }
        /* Don't call the first time, if time is not yet configured */
        else if (0U != now)
        {
            /* Call immediately if timeout is 0 */
            if (0U == currService->ds->timer_mins)
            {
                UNLOCK(mutex);
                currService->ds->timer(currService->ds->dsuser);
                LOCK(mutex);
            }

            currService->timer_saved = now;
        }
    }
    UNLOCK(mutex);

    return;
}

/***************************************************************************//**
 * The function updates a service DSI structure on subscription update event
 *
 * \param[in] currService Pointer to the Service Structure for the Service
 *                        calling this function.
 * \param[in] dsi         Pointer to DSI structure to update
 *
 ******************************************************************************/
static void sxm_lli_update_dsi_status(SXMSDKService *currservice, SXMDataDsi *dsi)
{
    uint i, subs_mask;
    int substate;

    LOCK(currservice->qmutex);
    sxm_sxi8_extract_dmis(dsi->dsi, &dsi->dmi);

    /* add any pending filter requests in to the filter mask */
    for (i = 0; i < dsi->pending.dmic; ++i)
    {
        uint k;
        for (k = 0; k < dsi->dmi.dmic; ++k)
        {
            if (dsi->dmi.dmis[k] == dsi->pending.dmis[i])
            {
                BITS(dsi->filter, k);
            }
        }
    }

    dsi->pending.dmic = 0;

    /* convert the subscription state to SXM_SUBS values */
    switch (dsi->dmi.status)
    {
        case SXI_FULLY_SUBSCRIBED:
            dsi->substate = SXM_SUBS_FULL;
            break;
        case SXI_PARTIALLY_SUBSCRIBED:
            dsi->substate = SXM_SUBS_PARTIAL;
            break;
        case SXI_UNSUBSCRIBED:
            dsi->substate = SXM_SUBS_NONE;
            break;
        default:
            dsi->substate = SXM_SUBS_UNKNOWN;
            break;
    }

    /* Check all states for all available DSIs */
    for (subs_mask = 0, i = 0; i < ARRAY_SIZE(currservice->ds->dsis); ++i)
    {
        if (currservice->ds->dsis[i].dsi != 0U)
        {
            BITSET(subs_mask, currservice->ds->dsis[i].substate);
        }
    }

    /* Check the power of 2 since only in this case all states are the same */
    if (!(subs_mask & (subs_mask - 1)))
    {
        /* All have the same state */
        substate = dsi->substate;
    }
    else if (subs_mask & (BIT(SXM_SUBS_FULL) | BIT(SXM_SUBS_PARTIAL)))
    {
        /* There is something enabled thus it can be considered as
           partially subscribed. */
        substate = SXM_SUBS_PARTIAL;
    }
    else
    {
        /* Consider not-subscribed if there is a combination
           of NONE and UNKNOWN states. */
        substate = SXM_SUBS_NONE;
    }
    UNLOCK(currservice->qmutex);

    if (currservice->ds->substate_mutex != NULL)
    {
        sxm_mutex_lock(currservice->ds->substate_mutex);
        currservice->ds->status->substate = substate;
        sxm_mutex_unlock(currservice->ds->substate_mutex);
    }
    else
    {
        /* substate associated mutex not specified -- update directly (possible data race) */
        currservice->ds->status->substate = substate;
    }

    return;
}

/***************************************************************************//**
 * This function starts and monitors incoming data for a selected Service.
 * 
 * \note This function should continue to run until the Service is stopped.
 * \param[in] dsp Pointer to the structure for the given Data Service.
 *
 ******************************************************************************/
static void sxm_monitor(void *dsp)
{
    SXMSDKService *currService = (SXMSDKService *)dsp;
    SXMDataService *ds = currService->ds;
    int rc;
    uint i;
    SXMQueueMsg msg = { 0U, 0U, NULL };
    uint filter0, filter1;

    /* Main thread's messages processing loop */
    do
    {
        rc = sxm_queue_get(&currService->mq, &msg, SXM_QUEUE_INFINITE_TIMEOUT);
        if (rc != SXM_E_OK)
        {
            if (rc != SXM_E_TIMEOUT)
            {
                /* exit immediately */
                PLOG_LLI("Queue get failed (%s), exiting the thread",
                         sxm_sdk_format_result(rc));
                break;
            }
            /* false signal, let's continue */
            DEBUG_LLI("False signal received from %s queue", currService->mq.id);
        }
        else {
            /* process even type */
            switch (msg.msgType)
            {
                case LLI_STOP_MSG_TYPE:
                {
                    DEBUG_LLI("Exiting the thread by STOP event");
                    rc = SXM_E_STATE;
                }
                break;

                case LLI_LINK_LOSS_MSG_TYPE:
                {
                    DEBUG_LLI("Exiting the thread by LINK_LOSS event");
                    rc = SXM_E_LINK_LOSS;
                }
                break;

                case LLI_CONN_READY_MSG_TYPE:
                {
                    const int param = *((int *)(sxm_queue_msg_data(&msg)));
                    const ushort dsi = (ushort)(LLI_UNPACK_DSI(param));
                    const int dsi_idx = LLI_UNPACK_DSI_IDX(param);

                    DEBUG_LLI("DSI %u permit to enable monitor received from %s queue, dsi_idx = %d",
                              dsi, currService->mq.id, dsi_idx);

                    if (dsi_idx >= (int)ARRAY_SIZE(ds->dsis)) {
                        PLOG_LLI("Invalid DSI index %d received", dsi_idx);
                        break;
                    }

                    if (currService->radio == 0)
                    {
                        if (SXM_E_OK != sxm_link8_subscribe(SXE8_DATA_MSG_TYPE,
                                                            &currService->radio,
                                                            &sxm_lli_link_data_callback,
                                                            currService))
                        {
                            if (currService->radio != 0) {
                                sxm_link8_unsubscribe_all(currService->radio);
                                currService->radio = 0;
                            }
                            PLOG_LLI("Subscribing to LINK has failed");
                            break;
                        }
                    }

                    /* The default SXi state is to deliver all DMIs.
                       If the filter is set to zero, then disable this at the outset
                       This doesn't always work, but we'll try again when we get the DMI list */
                    if (ds->dsis[dsi_idx].dsi == dsi)
                    {
                        sxm_sxi8_data_service_monitor_dispatch(dsi, SXI8_DS_FILTER_DISABLE,
                                                               ds->dsis[dsi_idx].dmi.dmis);
                        LOCK(currService->qmutex);
                        filter0 = ds->dsis[dsi_idx].filter[0];
                        filter1 = ds->dsis[dsi_idx].filter[1];
                        UNLOCK(currService->qmutex);
                        
                        if ((filter0 == 0) && (filter1 == 0))
                        {
                            sxm_sxi8_data_service_monitor_dispatch(dsi, SXI8_DS_FILTER_ENABLE,
                                                                   ds->dsis[dsi_idx].dmi.dmis);
                        }
                    }
                    else
                    {
                        PLOG_LLI("Service integrity failure, DSI %u is not at %d", dsi, dsi_idx);
                    }
                }
                break;

                case LLI_SUBS_UPDATE_MSG_TYPE:
                {
                    const int param = *((int *)(sxm_queue_msg_data(&msg)));
                    const ushort dsi = (ushort)(LLI_UNPACK_DSI(param));
                    const int dsi_idx = LLI_UNPACK_DSI_IDX(param);

                    DEBUG_LLI("DSI %u subscription update received from %s queue, dsi_idx = %d",
                              dsi, currService->mq.id, dsi_idx);

                    if (dsi_idx >= (int)ARRAY_SIZE(ds->dsis)) {
                        PLOG_LLI("Invalid DSI index %d received", dsi_idx);
                        break;
                    }

                    if (ds->dsis[dsi_idx].dsi == dsi)
                    {
                        sxm_lli_update_dsi_status(currService, &ds->dsis[dsi_idx]);
                        currService->ds->report(SXM_CALLBACK_SUBS,
                                                currService->ds->status->substate,
                                                currService->ds->dsuser);
                    }
                    else
                    {
                        PLOG_LLI("Service integrity failure, DSI %u is not at %d", dsi, dsi_idx);
                    }
                }
                break;

                case LLI_TIME_MSG_TYPE:
                {
                    sxm_lli_timer_handler(currService,
                                          *((SXMSXeTime_t *)sxm_queue_msg_data(&msg)));
                }
                break;

                case LLI_DATAPACKET_MSG_TYPE:
                {
                    LLIDataPacket *packet = (LLIDataPacket *)sxm_queue_msg_data(&msg);
                    byte *payload = (byte*)(packet + 1);
                    if (packet == NULL)
                    {
                        PLOG_LLI("Unexpected LLI_DATAPACKET_MSG_TYPE message content");
                        break;
                    }

                    if (ds->maxau == 0)
                    {
                        DEBUG_LLI("Raw AU (DSI: %u, DMI: %u, Size: %4u)",
                                  ds->dsis[packet->dsi_idx].dsi,
                                  ds->dsis[packet->dsi_idx].dmi.dmis[packet->dmi_idx],
                                  packet->size - SXM_LLI_DATA_OFFSET);

                        process_au(currService, packet,
                                   payload + SXM_LLI_DATA_OFFSET,
                                   (uint)(packet->size - SXM_LLI_DATA_OFFSET));
                    }
                    else
                    {
                        UINT32 csum;
                        UINT32 pcktSize;
                        UINT32 sig;

                        /* DUPLICATE SEARCH */
                        /* Gen8 module will send repeat packets if no response is received within a specified
                           window. We must check for repeat packets and ignore them if we determine we already
                           have that packet. To do this we will generate a signature (sig) for each message
                           made up of the 3 meaningful header bytes plus checksum byte. Then we may compare the
                           current message sig with the sig of the previous message received for the given DMI.*/

                        /* Read the packet header minus the sync byte */
                        sig = (UINT32)(*(payload + SXM_LLI_DATA_OFFSET + 1) << 16 |
                                       *(payload + SXM_LLI_DATA_OFFSET + 2) << 8 |
                                       *(payload + SXM_LLI_DATA_OFFSET + 3));

                        /* if this is a single packet AU (both Start and End flags set) then we cannot say for sure
                           this is a repeat so we cannot check it, however it will not result in a misformed AU so
                           it is acceptable, the service can determine if it is a repeat message and handle it */
                        if ((sig & SXM_LLI_SOA_EOA_MASK) != SXM_LLI_SOA_EOA_MASK) {
                            /* Read checksum byte at end of packet, if this is an END of AU packet then we must read
                               packet size from the header data, otherwise it is a fixed length */
                            if ((sig & SXM_LLI_EOA_MASK) == 0) {
                                csum = *(payload + SXM_LLI_MSG_OFFSET + SXM_SDTP_PACKET_SIZE_MAX);
                            }
                            else {
                                pcktSize = sig & SXM_LLI_PCNT_MASK;
                                csum = *(payload + SXM_LLI_MSG_OFFSET + pcktSize);
                            }
                            /* shift header and append checksum byte to end, a little faster than shifting csum 24 bits */
                            sig = sig << 8;
                            sig = sig | csum;

                            /* if the current sig matches the last sig for this DMI then do nothing */
                            if (ds->dsis->dmi.sig[packet->dmi_idx] == sig) {
                                DEBUG_LLI("duplicate sdtp packet found DMI %3u", ds->dsis->dmi.dmis[packet->dmi_idx]);
                                break;
                            }
                            else {
                                ds->dsis->dmi.sig[packet->dmi_idx] = sig;
                            }
                        }
                        /* DUPLICATE SEARCH  DONE */
                        process_sdtp_packet(currService, packet, payload);
                    }
                }
                break;

                case LLI_RFD_UPDATED_MSG_TYPE:
                {
                    DEBUG_LLI("RFD updated msg received from %s queue",
                              currService->mq.id);
                    /* Do the DB update notification to the service */
                    ds->report(SXM_CALLBACK_DB_UPDATED, SXM_E_OK, ds->dsuser);
                }
                break;

                default:
                {
                    DEBUG_LLI("Custom message %u in %s queue",
                              msg.msgType, currService->mq.id);
                    if (ds->queue_callback != NULL)
                    {
                        ds->queue_callback(msg.msgType, msg.msgSize, sxm_queue_msg_data(&msg));
                    }
                }
                break;
            }
            /* Release message's data if any */
            sxm_queue_msg_release(&msg);
        }
    } while (SXM_E_OK == rc);

    /* Unregister the LINK if it has been registered */
    if (currService->radio != 0U) {
        rc = sxm_link8_unsubscribe_all(currService->radio);
        if (rc != SXM_E_OK) {
            ERROR_LLI("Unable to un-subscribe from LINK (%s) (radio: %u)",
                      sxm_sdk_format_result(rc), currService->radio);
        }
        currService->radio = 0U;
    }

    for (i = 0; i < ARRAY_SIZE(ds->dsis); i++)
    {
        if (ds->dsis[i].dsi != 0)
        {
            /* Remove the callback regardless of the reason for the
             * service stop
             */
            rc = sxm_sxi8_set_dsi_callback(ds->dsis[i].dsi, NULL, NULL);
            if (rc != SXM_E_OK)
            {
                ERROR_LLI("Failed to un-reg DSI %u callback (%s)",
                          ds->dsis[i].dsi, sxm_sdk_format_result(rc));
            }
            if (LLI_LINK_LOSS_MSG_TYPE != msg.msgType)
            {
                /* There is no need in this command if the connection lost
                 * since the chance to get unexpected situation is high while
                 * the SXi level is being stopped as well.
                 * With SXi8 the service is stopped by sending a Monitor dispatch
                 * with filter option turned on and no filters set.
                 */
                rc = sxm_sxi8_data_service_monitor_dispatch(ds->dsis[i].dsi, SXI8_DS_FILTER_ENABLE, NULL);
                if (rc != SXM_E_OK)
                {
                    ERROR_LLI("Failed to disable data service on DSI %u (%s)",
                              ds->dsis[i].dsi, sxm_sdk_format_result(rc));
                }
            }
        }
    }

    if (LLI_STOP_MSG_TYPE != msg.msgType)
    {
        ds->report(SXM_CALLBACK_ERROR, SXM_E_PIPE, ds->dsuser);
        if (LLI_LINK_LOSS_MSG_TYPE != msg.msgType)
        {
            ERROR_LLI("Exiting with %s", sxm_sdk_format_result(rc));
        }
        else
        {
            ERROR_LLI("Exiting due to link loss");
        }
    }

    return;
}

/***************************************************************************//**
 * Allocates and initializes LLI internal structures for the specified data service.
 *
 * \param[in]  ds Pointer to the Service Structure for the Service to start.
 * \param[out] handle Caller-provided pointer internally set to Service Structure.
 * \param[in]  rfd_opt RFD options (NULL if RFD is not used)
 * \param[in]  timer_opt timer options (NULL if timer is not used)
 *
 * \retval SXM_E_OK Success
 * \retval SXM_E_NOMEM Failed to allocate memory
 * \retval SXM_E_RESOURCE Failed to initialize internal resources
 * \retval SXM_E_PIPE Failed to initialize RFD
 *
 ******************************************************************************/
int sxm_lli_create(SXMDataService *ds, ptr *handle,
                   const SXMRfdOptions *rfd_opt,
                   const SXMTimerOptions *timer_opt)
{
    SXMSDKService *currService =
        (SXMSDKService *)sxe_calloc(1, sizeof(SXMSDKService));
    uint i;

    if (currService == NULL)
    {
        return SXM_E_NOMEM;
    }

    /* if service uses SDTP, need to create array for assemblies */
    if (ds->maxau > 0)
    {
        ushort count = 0;
        int rc;

        for (i = 0; i < ARRAY_SIZE(ds->dsis); ++i)
        {
            if (ds->dsis[i].dsi != 0)
            {
                ++count;
            }
        }

        /* calculating total number of DMIs for this service */
        count = (ushort)(count * SXI_SP_MAX_DMI_CNT);

        currService->assemblies = (SXMSdtp**)sxe_calloc(count, sizeof(SXMSdtp*));
        if (currService->assemblies == NULL)
        {
            sxe_free(currService);
            return SXM_E_NOMEM;
        }

        currService->asize = count;

        rc = sxm_list_create(&currService->sar_pool, SXM_LIST_PREALLOCATED);
        if (rc != SXM_E_OK)
        {
            sxe_free(currService->assemblies);
            sxe_free(currService);
            return SXM_E_RESOURCE;
        }
    }

    if (SXM_EPAL_OK != sxm_mutex_init(&currService->qmutex, SXM_MUTEX_TYPE_REGULAR))
    {
        sxe_free(currService->assemblies);
        sxe_free(currService);
        return SXM_E_RESOURCE;
    }

    if (SXM_EPAL_OK != sxm_mutex_init(&currService->amutex, SXM_MUTEX_TYPE_REGULAR))
    {
        sxe_free(currService->assemblies);
        sxm_mutex_destroy(&currService->qmutex);
        sxe_free(currService);
        return SXM_E_RESOURCE;
    }

    currService->ds = ds;

    if (SXM_E_OK != sxm_queue_create(&currService->mq,
                                     LLI_MSG_QUEUE_SIZE,
                                     &currService->qmutex,
                                     SXM_QUEUE_RESERVE_ADAPTIVE,
                                     ds->service, &(DEBUG_VAR)))
    {
        sxe_free(currService->assemblies);
        sxm_mutex_destroy(&currService->qmutex);
        sxm_mutex_destroy(&currService->amutex);
        sxe_free(currService);
        return SXM_E_RESOURCE;
    }

    if ((timer_opt != NULL) && (SXM_E_OK != sxm_lli_timer(currService, timer_opt->callback, timer_opt->mins)))
    {
        sxm_queue_destroy(&currService->mq);
        sxe_free(currService->assemblies);
        sxm_mutex_destroy(&currService->qmutex);
        sxm_mutex_destroy(&currService->amutex);
        sxe_free(currService);
        return SXM_E_RESOURCE;
    }

    if ((rfd_opt != NULL) && (SXM_E_OK != sxm_lli_rfd_init(currService, rfd_opt)))
    {
        PLOG_LLI("RFD init of %s failed", currService->ds->service);
        sxm_queue_destroy(&currService->mq);
        sxe_free(currService->assemblies);
        sxm_mutex_destroy(&currService->qmutex);
        sxm_mutex_destroy(&currService->amutex);
        sxe_free(currService);
        return SXM_E_PIPE;
    }

    if (ds->iom.pFunc != NULL)
    {
        ds->iom.pArg = ds->dsuser;
        ds->iom.psTag = &ds->service[0];
        if (sxm_iomanager_reg(&ds->iom) != SXM_E_OK)
        {
            PLOG_LLI("I/O Manager registration of %s failed", currService->ds->service);
            currService->radio = 0;
            sxm_lli_rfd_stop(currService);
            sxm_queue_destroy(&currService->mq);
            sxe_free(currService->assemblies);
            sxm_mutex_destroy(&currService->qmutex);
            sxm_mutex_destroy(&currService->amutex);
            sxe_free(currService);
            return SXM_E_RESOURCE;
        }
    }

    /* populate the handle */
    *handle = currService;
    return SXM_E_OK;
}

/***************************************************************************//**
 * Destroys previously allocated LLI internal structures.
 *
 * \param[in] handle Pointer to the Low Level Interface handle for the selected Service.
 *
 ******************************************************************************/
void sxm_lli_destroy(ptr handle)
{
    SXMSDKService *currService = (SXMSDKService *)handle;

    sxm_iomanager_unreg(&currService->ds->iom);
    sxm_lli_rfd_stop(currService);
    sxm_queue_destroy(&currService->mq);
    sxm_mutex_destroy(&currService->qmutex);
    sxm_mutex_destroy(&currService->amutex);
    sxe_free(currService->assemblies);
    sxe_free(currService);
}

/***************************************************************************//**
 * Starts LLI thread for the specified data service.
 *
 * \param[in] handle Pointer to the Low Level Interface handle for the selected Service.
 *
 * \retval SXM_E_OK Success
 * \retval SXM_E_THREAD Failed to create monitor thread
 *
 ******************************************************************************/
int sxm_lli_start_thread(ptr handle)
{
    SXMSDKService *currService = (SXMSDKService *)handle;
    SXMThreadAttrs_t threadAttrs;
    uint i;

    /* make sure the name is better distinguishable from other threads */
    memset(&threadAttrs, 0, sizeof(threadAttrs));
    sxm_snprintf(&threadAttrs.name[0], sizeof(threadAttrs.name),
        LLI_THREAD_NAME_PREFIX "%s", &currService->ds->service[0]);

    if (sxm_thread_create(&currService->pid, &threadAttrs, &sxm_monitor, currService) != SXM_EPAL_OK)
    {
        PLOG_LLI("Creation of %s%s thread failed", LLI_THREAD_NAME_PREFIX, currService->ds->service);
        return SXM_E_THREAD;
    }

    /* put new service into the least */
    LOCK(mutex);
    currService->link = root;
    root = currService;
    UNLOCK(mutex);

    for (i = 0; i < ARRAY_SIZE(currService->ds->dsis); i++)
    {
        if (currService->ds->dsis[i].dsi != 0)
        {
            sxm_sxi8_set_dsi_callback(currService->ds->dsis[i].dsi, &sxm_callback, currService);
        }
    }

    /* Transition service status to ok.
    SMS based services manage multiple Generic Data Service objects
    which have asynchronous startup in their lli.
    We want to keep status transition in the lli and not the module to keep
    target environment differences out of the core module implementation. */
    currService->ds->status->service = SXM_SERVICE_OK;

    return SXM_E_OK;
}

/***************************************************************************//**
 * This function opens a device handle to receive data messages and
 * starts a thread to handle those messages as they are received.
 *
 * \param[in]  ds Pointer to the Service Structure for the Service to start.
 * \param[out] handle Caller-provided pointer internally set to Service Structure.
 * \param[in]  rfd_opt RFD options (NULL if RFD is not used)
 * \param[in]  timer_opt timer options (NULL if timer is not used)
 *
 * \retval SXM_E_OK Success
 * \retval SXM_E_NOMEM Failed to allocate memory
 * \retval SXM_E_PIPE Failed open corresponded device
 * \retval SXM_E_THREAD Failed to create monitor thread
 * \retval SXM_E_RESOURCE Failed to initialize internal resources
 *
 ******************************************************************************/
int sxm_lli_start(SXMDataService *ds, ptr *handle,
                  const SXMRfdOptions *rfd_opt,
                  const SXMTimerOptions *timer_opt)
{
    int rc;
    ptr orig = *handle;

    rc = sxm_lli_create(ds, handle, rfd_opt, timer_opt);
    if (rc == SXM_E_OK)
    {
        SXMSDKService *currService = *(SXMSDKService **)handle;
        rc = sxm_lli_start_thread(currService);
        if (rc != SXM_E_OK)
        {
            sxm_lli_destroy(currService);
            *handle = orig;
        }
    }
    return rc;
}

/***************************************************************************//**
 * This function stops a selected Data Service.
 *
 * The Service Monitor thread is stopped, a Halt Service message is sent to
 * the Server, memory is cleaned up, and the Service status is set to reflect
 * that it is no longer running.
 *
 * \param[in] handle Pointer to the Low Level Interface handle for the selected Service.
 *
 * \retval SXM_E_OK Success
 * \retval SXM_E_FAULT NULL parameter
 * \retval SXM_E_BUSY The function is called from corresponded monitor thread
 * \retval SXM_E_STATE The handle belongs to the service which is stopped already
 *
 ******************************************************************************/
int sxm_lli_stop(ptr handle)
{
    SXMSDKService *currService = (SXMSDKService *)handle;
    uint i;
    int found = 1;

    if (!handle)
    {
        return SXM_E_FAULT;
    }

    /* prevent the thread from stopping and killing itself */
    if (sxm_thread_isme(currService->pid) == SXM_EPAL_OK)
    {
        return SXM_E_BUSY;
    }

    LOCK(mutex);
    if (!root)
    {
        found = 0;
    }
    else if (root == currService)
    {
        root = root->link;
    }
    else
    {
        SXMSDKService *prev = root;
        while (prev->link && prev->link != currService)
        {
            prev = prev->link;
        }

        if (prev->link == currService)
        {
            prev->link = currService->link;
        }
        else
        {
            found = 0;
        }
    }
    UNLOCK(mutex);

    if (!found)
    {
        return SXM_E_STATE;
    }

    /* terminate (cleanly) the monitor thread */
    sxm_queue_put(&currService->mq, NULL, LLI_STOP_MSG_TYPE, 0, MSG_PRIO_HIGH);

    /* Be sure monitor thread is not reading from device while closing. */
    sxm_thread_join(currService->pid);
    DEBUG_LLI("Thread exited");

    /* clean up the assembly buffers */
    clean_pool(&currService->sar_pool);
    sxm_list_destroy(&currService->sar_pool);
    for (i = 0; i < currService->asize; i++)
    {
        sxm_sdtp_delete(currService->assemblies[i]);
    }

    sxm_lli_destroy(currService);
    return SXM_E_OK;
}

/***************************************************************************//**
 * This function removes a given DMI from the calling Service.
 *
 * First, the desired DMI is found in the list, the filter is cleared
 * and the filter list then rebuilt, then the DMI is removed from
 * the Service.
 *
 * \param[in] handle Pointer to the calling Service Data Structure
 * \param[in] dsi The DSI that the DMI should be added to.
 * \param[in] dmi The DMI to be removed from the Service.
 *
 * \retval SXM_E_OK DMI removed successfully.
 * \retval SXM_E_FAULT NULL handle parameter.
 *
 ******************************************************************************/
int sxm_lli_remove(ptr handle, int dsi, int dmi)
{
    int rc = SXM_E_OK;
    SXMSDKService *currService = (SXMSDKService *)handle;
    uint dsi_idx;
    SXMDataDsi *dsidata = NULL;
    BOOL changed = FALSE;

    DEBUG_LLI("(handle: %p, dsi: %d, dmi: %d)", handle, dsi, dmi);

    if (!handle)
    {
        rc = SXM_E_FAULT;
    }
    else
    {
        // Locate DSI entry
        for (dsi_idx = 0; dsi_idx < ARRAY_SIZE(currService->ds->dsis); dsi_idx++)
        {
            if (currService->ds->dsis[dsi_idx].dsi == (ushort)dsi)
            {
                dsidata = &currService->ds->dsis[dsi_idx];
                break;
            }
        }

        if (dsidata != NULL)
        {
            uint dmi_idx;
            LOCK(currService->qmutex);
            for (dmi_idx = 0; dmi_idx < dsidata->dmi.dmic; dmi_idx++)
            {
                if (dsidata->dmi.dmis[dmi_idx] == (ushort)dmi)
                {
                    if (BITP(dsidata->filter, dmi_idx) != 0)
                    {
                        changed = TRUE;
                        BITC(dsidata->filter, dmi_idx);

                        if (currService->ds->maxau > 0)
                        {
                            remove_assembly(currService, LLI_ASSEMBLY_INDEX(dsi_idx, dmi_idx));
                        }
                    }
                    break;  // item found
                }
            }
            UNLOCK(currService->qmutex);
        }

        if (changed == TRUE)
        {
            rebuild_filter(currService, dsidata);
        }
    }

    return rc;
}

/***************************************************************************//**
 * This function adds a given DMI to the calling Service.
 *
 * First, the desired DSI is found in the list. Then if the DMI
 * has not already been set in the filter, it is set here. Then
 * the DMI is added to the list for the DSI and the filter is
 * updated.
 *
 * \param[in] handle Pointer to the calling Service Data Structure.
 * \param[in] dsi The DSI that the DMI should be added to.
 * \param[in] dmi The DMI to be added to the Service.
 *
 * \retval SXM_E_OK DMI added successfully.
 * \retval SXM_E_FAULT NULL handle parameter.
 * \retval SXM_E_NOENT No entry was found for the value passed in dsi.
 *
 ******************************************************************************/
int sxm_lli_request(ptr handle, int dsi, int dmi)
{
    int rc = SXM_E_NOENT;
    SXMSDKService *currService = (SXMSDKService *)handle;
    uint dsi_idx;
    SXMDataDsi *dsidata = NULL;
    BOOL changed = FALSE;

    DEBUG_LLI("(handle: %p, dsi: %d, dmi: %d)", handle, dsi, dmi);

    if (!handle)
    {
        rc = SXM_E_FAULT;
    }
    else
    {
        // Locate DSI entry
        for (dsi_idx = 0; dsi_idx < ARRAY_SIZE(currService->ds->dsis); dsi_idx++)
        {
            if (currService->ds->dsis[dsi_idx].dsi == (ushort)dsi)
            {
                dsidata = &currService->ds->dsis[dsi_idx];
                break;
            }
        }

        if (dsidata != NULL)
        {
            uint dmi_idx;
            LOCK(currService->qmutex);
            if (dsidata->dmi.dmic == 0)
            {
                dsidata->pending.dmis[dsidata->pending.dmic++] = (ushort)dmi;
                rc = SXM_E_OK;
            }
            else
            {
                for (dmi_idx = 0; dmi_idx < dsidata->dmi.dmic; dmi_idx++)
                {
                    if (dsidata->dmi.dmis[dmi_idx] == (ushort)dmi)
                    {
                        if (BITP(dsidata->filter, dmi_idx) == 0)
                        {
                            changed = TRUE;
                            BITS(dsidata->filter, dmi_idx);
                        }
                        rc = SXM_E_OK;
                        break;
                    }
                }
            }
            UNLOCK(currService->qmutex);
        }

        if (changed == TRUE)
        {
            rebuild_filter(currService, dsidata);
        }
    }

    return rc;
}

/***************************************************************************//**
 * This function modifies DMI list for a given service.
 *
 * First, the desired DSI is found in the list. Then if the DMI
 * has not already been set in the filter, it is set here. If DMI is set 
 * already, no effect for given DMI.
 * If DMI has been set before and not present in provided list, it will be 
 * disabled.
 * 
 * Any DMIs not related to service will be silently ignored.
 *
 * \param[in] handle Pointer to the calling Service Data Structure.
 * \param[in] dsi The DSI which DMI list should be changed
 * \param[in] dmic The number of DMIs in the list
 * \param[in] dmis The list of DMIs to be enabled
 *
 * \retval SXM_E_OK DMI list updated successfully.
 * \retval SXM_E_FAULT NULL parameter.
 * \retval SXM_E_INVAL Parameter is wrong or out of range
 * \retval SXM_E_NOENT No entry was found for the value passed in handle.
 *
 ******************************************************************************/
int sxm_lli_update(ptr handle, int dsi, ushort dmic, ushort *dmis)
{
    SXMSDKService *currService = (SXMSDKService *)handle;
    uint i, idx = 0;
    SXMDataDsi *dsidata = NULL;

    if ((handle == NULL) || ((dmic != 0U) && (dmis == NULL))) {
        return SXM_E_FAULT;
    }

    if ((currService->ds->maxau != 0) && (dmic > SXI_SP_MAX_DMI_CNT)) {
        return SXM_E_INVAL;
    }

    DEBUG_LLI("(handle: %p, dsi: %d, dmic: %u, dmis: %p)",
              handle, dsi, dmic, dmis);

    for (i = 0; i < ARRAY_SIZE(currService->ds->dsis); i++) {
        if (currService->ds->dsis[i].dsi == dsi)
        {
            dsidata = &currService->ds->dsis[i];
            idx = i;
            break;
        }
    }

    if (dsidata != NULL)
    {
        BOOL changed = FALSE;
        LOCK(currService->qmutex);
        for (i = 0; i < dsidata->dmi.dmic; i++) {
            BOOL found = FALSE;
            uint j;
            for (j = 0; j < dmic; j++) {
                if (dsidata->dmi.dmis[i] == dmis[j]) {
                    found = TRUE;
                    if (BITP(dsidata->filter, i) == 0) {
                        /* dmi is disabled for now, need to enable */
                        BITS(dsidata->filter, i);
                        changed = TRUE;
                    }
                    break;
                }
            }

            if ((found == FALSE) && (BITP(dsidata->filter, i) != 0)) {
                /* dmi is enabled, need to disable */
                BITC(dsidata->filter, i);
                if (currService->ds->maxau > 0) {
                    remove_assembly(currService, LLI_ASSEMBLY_INDEX(idx, i));
                }
                changed = TRUE;
            }
        }
        UNLOCK(currService->qmutex);

        if (changed == TRUE) {
            rebuild_filter(currService, dsidata);
        }

        return SXM_E_OK;
    }

    return SXM_E_NOENT;
}

/***************************************************************************//**
 * This function compares the thread ID passed in to the thread ID 
 * for the calling thread.
 *
 * \param[in] handle Pointer to a Data Service structure.
 *
 * \retval 0 IDs do not match.
 * \retval Non-Zero IDs match.
 *
 ******************************************************************************/
int sxm_lli_on_thread(ptr handle)
{
    SXMSDKService *currService = (SXMSDKService *)handle;

    if (sxm_thread_isme(currService->pid) == SXM_EPAL_OK)
    {
        return 1;
    }

    return 0;
}

/**
 * \name RFD Interface
 * @{
 */
/***************************************************************************//**
 * This function starts the RFD thread as needed.
 *
 * This is called when starting a Service that uses RFD.
 *
 * \param[in] handle Pointer to a Data Service structure.
 * \param[in] options Pointer to RFD options structure, can be NULL
 * \retval SXM_E_OK     on success
 * \retval SXM_E_NOENT  if RFD failed to start (e.g. RFD slot file issue)
 * \retval SXM_E_THREAD if RFD thread couldn't be started
 *
 ******************************************************************************/
int sxm_lli_rfd_init(ptr handle, const SXMRfdOptions *options)
{
    int rc;
    SXMSDKService *currService = (SXMSDKService *)handle;

    rc = sxm_lli_core_rfd_init(&currService->rfd, currService->ds, options);
    return rc;
}

/***************************************************************************//**
 * Opens RFD segment for reading providing file handle
 *
 * \param[in] handle Pointer to a Data Service structure.
 * \param[in] meta Pointer to RFD file meta data.
 * \param[in] frag RFD file fragment.
 *
 * \return file handle to the RFD file or \c NULL in case of error
 *
 ******************************************************************************/
SXM_FILE *sxm_lli_rfd_open(ptr handle, SXMRfdMetadata *meta, int frag)
{
    SXMSDKService *currService = (SXMSDKService *)handle;

    return sxm_lli_core_rfd_open(&currService->rfd, meta, frag);
}

/***************************************************************************//**
 * This function starts collection of RFD data for a given Service.
 * 
 * \note In case of error this function internally fires up a notification
 *       through service callback about RFD issues.
 *
 * \param[in] handle Pointer to a Data Service structure.
 * \param[in] meta Pointer to RFD file meta data.
 *
 * \retval SXM_E_OK RFD started successfully.
 * \retval SXM_E_NOENT Cannot initialize RFD slot
 * \retval SXM_E_NOMEM Not enough memory to start RFD collection
 *
 ******************************************************************************/
int sxm_lli_rfd_start(ptr handle, SXMRfdMetadata* meta)
{
    SXMSDKService *currService = (SXMSDKService *)handle;
    return sxm_lli_core_rfd_start(&currService->rfd, currService->ds, meta);
}

/***************************************************************************//**
 * This function adds data to an RFD.
 *
 * \note In case of error this function internally fires up a notification
 *       through service callback about RFD issues.
 *
 * \param[in] handle Pointer to a Data Service structure.
 * \param[in] packet Pointer to the data packet to add to the RFD.
 * \param[in] pl Starting place in the packet for the data to add.
 *
 * \retval SXM_E_OK - Slave started successfully.
 *
 ******************************************************************************/
int sxm_lli_rfd_add(ptr handle, byte *packet, int pl)
{
    SXMSDKService *currService = (SXMSDKService *)handle;
    return sxm_lli_core_rfd_add(&currService->rfd, packet, pl);
}

/** @} */

/***************************************************************************//**
 * A timer that sets the expiration time (in minutes) and the function
 * to call when the timer expires.
 *
 * \param[in] handle Pointer to a Data Service structure that will use the timer.
 * \param[in] callback Pointer to the function to call when the timer expires.
 * \param[in] mins Timer duration in minutes.
 *
 * \retval SXM_E_OK Timer set
 * \retval SXM_E_RESOURCE Failed to place LLI_TIME_MSG_TYPE message to the queue
 *
 ******************************************************************************/
int sxm_lli_timer(ptr handle, void (*callback)(void *), uint mins)
{
    SXMSDKService *currService = (SXMSDKService *)handle;
    int rc;
    const SXMSXeTime_t now = 0U; /* special variable for the message's content */

    LOCK(mutex);

    currService->ds->timer_mins = mins;
    currService->ds->timer = callback;
    currService->timer_saved = 0U; /* Make sure the timer restarted */

    /* Notify the thread to setup the timer */
    rc = sxm_queue_put(&currService->mq, &now,
                       LLI_TIME_MSG_TYPE, sizeof(now), MSG_PRIO_NORMAL);
    if (SXM_E_OK != rc)
    {
        PLOG_LLI("Failed to put LLI_TIME_MSG_TYPE (%s)",
                 sxm_sdk_format_result(rc));
    }
    UNLOCK(mutex);

    return rc;
}

/***************************************************************************//**
 * The function allows to send out event via LLI event queue.
 * In order to catch this event the service has to implement and provide 
 * callback \ref SXMDataService::queue_callback for it's own specific events. 
 *
 * \param[in] handle Pointer to a Data Service structure that
 *                   owns the desirable message queue.
 * \param[in] pData pointer to message data being placed on the queue
 * \param[in] msgType type of message identifier
 * \param[in] msgSize size of message
 *
 * \retval SXM_E_OK Event has been sent
 * \retval SXM_E_RESOURCE Failed to place the message to the queue
 *
 ******************************************************************************/
int sxm_lli_send_event(ptr handle, const void *pData, uint msgType, uint msgSize)
{
    int rc;
    SXMSDKService *currService = (SXMSDKService *)handle;
    /* Put the message to the queue */
    rc = sxm_queue_put(&currService->mq, pData, msgType, msgSize, MSG_PRIO_NORMAL);
    if (SXM_E_OK != rc)
    {
        PLOG_LLI("Failed to put message %u (%s)",
                 msgType, sxm_sdk_format_result(rc));
    }
    return rc;
}

/***************************************************************************//**
 * The function allows to send out event via LLI event queue.
 * In order to catch this event the service has to implement and provide 
 * callback \ref SXMDataService::queue_callback for it's own specific events. 
 *
 * \param[in] handle Pointer to a Data Service structure that
 *                   owns the desirable message queue.
 * \param[in] pData pointer to message data being placed on the queue
 * \param[in] msgType type of message identifier
 * \param[in] msgSize size of message
 * \param[in] msgPriority priority of the message. High priority messages
 *                        (#MSG_PRIO_HIGH) are placed in front of the queue and
 *                        normal priority (#MSG_PRIO_NORMAL) messages are placed
 *                        on the back.
 * \param[in] customFree customer provided Free function, that will be used to 
                         free the \p pData pointer on message release.
 *
 * \retval SXM_E_OK Event has been sent
 * \retval SXM_E_RESOURCE Failed to place the message to the queue
 *
 ******************************************************************************/
int sxm_lli_send_event_custom(ptr handle, const void *pData, uint msgType,
    uint msgSize, SXMQueueMsgPriority msgPriority, SXMQueueCustomFree customFree)
{
    int rc;
    SXMSDKService *currService = (SXMSDKService *)handle;
    SXMQueueMsgData sData;
    sData.size = msgSize;
    sData.pData = pData;
    /* Put the message to the queue */
    rc = sxm_queue_put_custom(&currService->mq, &sData, msgType, 1U, msgPriority, customFree);
    if (SXM_E_OK != rc)
    {
        PLOG_LLI("Failed to put message %u (%s)",
                 msgType, sxm_sdk_format_result(rc));
    }
    return rc;
}

/***************************************************************************//**
 * This function returns status of Data Service RFD slot
 *
 * \param[in] handle Pointer to a Data Service structure.
 * \param[in] id Data Service slot number [0 to SXM_RFD_MAX_COLLECTION-1]
 * \param[out] meta RFD update metadata structure assigned to the slot.
 *
 * \retval SXM_E_OK Data Service slot is busy.
 * \retval SXM_E_NOENT Data Service slot is not used.
 *
 ******************************************************************************/
int sxm_lli_rfd_status(ptr handle, int id, SXMRfdMetadata *meta) {
    SXMSDKService *self = (SXMSDKService *)handle;

    return sxm_lli_core_rfd_status(&self->rfd, (uint)id, meta);
}

/***************************************************************************//**
 * This function returns the permil complete (percent complete times 10) of
 * and RFD fragment collection.
 *
 * Indicates how many of the needed blocks have been received for an RFD fragment.
 * Keep in mind that there are error cases which allow the permil complete to
 * go backwards. It can even get up to 1000 and then drop to -1 or 0.
 *
 * A -1 value means that the permil complete is unknown. Data blocks may 
 * or may not have been received (e.g. on a previous power cycle) but we don't
 * know yet how many.
 *
 * \param[in]  handle         Pointer to a SXMSDKService structure.
 * \param[in]  id             Data Service's RFD slot index
 * \param[out] permilComplete RFD update metadata structure assigned to the slot.
 *
 * \retval SXM_E_OK     Success, \p permilComplete now contains a value from -1 to 1000
 * \retval SXM_E_INVAL  If \p slotIndex is not valid
 * \retval SXM_E_FAULT  If \p permilComplete is NULL
 * \retval SXM_E_NOENT  If slot is not in use (empty slot)
 *
 ******************************************************************************/
int sxm_lli_rfd_permil_complete(ptr handle, int id, int *permilComplete) {
    SXMSDKService *self = (SXMSDKService *)handle;
    return sxm_lli_core_rfd_permil_complete(&(self->rfd), (uint)id, permilComplete);
}

/***************************************************************************//**
 * This function changes Data Service RFD slot status from busy to not used
 *
 * \param[in] handle Pointer to a Data Service structure.
 * \param[in] id Data Service slot number
 *
 * \retval SXM_E_OK Data Service slot status successfully changed.
 *
 ******************************************************************************/
int sxm_lli_rfd_remove(ptr handle, int id) {
    SXMSDKService *self = (SXMSDKService *)handle;

    return sxm_lli_core_rfd_remove(&self->rfd, (uint)id);
}

/***************************************************************************//**
 * This function deallocates and deinitializes resources used by RFD service
 *
 * \param[in] handle Pointer to a Data Service structure.
 *
 ******************************************************************************/
void sxm_lli_rfd_stop(ptr handle) {
    SXMSDKService *self = (SXMSDKService *)handle;

    sxm_lli_core_rfd_stop(&self->rfd);
}

/***************************************************************************//**
 * This function posts DB update notification event
 *
 * \param[in] handle Pointer to a Data Service structure.
 *
 ******************************************************************************/
void sxm_lli_rfd_set_db_updated(ptr handle) {
    SXMSDKService *currService = (SXMSDKService *)handle;
    int rc = sxm_queue_put(&currService->mq, NULL,
                           LLI_RFD_UPDATED_MSG_TYPE,
                           0, MSG_PRIO_NORMAL_PLUS);
    if (SXM_E_OK != rc)
    {
        PLOG_LLI("Failed to put LLI_RFD_UPDATED_MSG_TYPE (%s)",
                 sxm_sdk_format_result(rc));
    }
}

void sxm_lli_handle_link_loss_for_non_audio_data_services(void) {
    SXMSDKService *currService;
    int rc;

    LOCK(mutex);

    for (currService = root; currService; currService = currService->link) {
        /* This is a link loss opcode, lets notify the thread */
        rc = sxm_queue_put(&currService->mq, NULL,
                           LLI_LINK_LOSS_MSG_TYPE,
                           0, MSG_PRIO_NORMAL_PLUS);

        if (SXM_E_OK != rc) {
            PLOG_LLI("Failed to put LLI_LINK_LOSS_MSG_TYPE (%s)",
                     sxm_sdk_format_result(rc));
        }
    }
    UNLOCK(mutex);
}

#endif /* #if (SXM_USE_GEN8) */
#endif /* #if !defined(SXM_USE_SMS) */
