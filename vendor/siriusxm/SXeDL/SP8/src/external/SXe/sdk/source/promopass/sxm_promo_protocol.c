/******************************************************************************/
/*                Copyright (c) Sirius XM Satellite Radio, Inc.               */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Satellite Radio, Inc.      */
/******************************************************************************/
/***************************************************************************//**
 *
 * \file sxm_promo_protocol.c
 * \author David Franklin
 * \date 10/10/2016
 *
 * Protocol level Implementation of the SXM SDK for Promo Pass Service
 *
 ********************************************************************************/
#include <sxm_build.h>

#if SXM_USE_PROMO

#define DEBUG_TAG "promo"

#include "sxm_promo_internal.h"

#ifdef SXM_DEBUG_PKT_METRICS
SXESDK_API UINT32 promo_packets;
SXESDK_API UINT32 promo_bytes;
#endif

/* service pointer */
static promoService *service = NULL;
static SXMList pPromoCache;

/* functions for internal use */
static void sxm_promo_handle_image(SXMBitBuff *pkt);
static void sxm_promo_handle_payload(SXMBitBuff *pkt);
static SXMPromoCacheData *sxm_promo_get_memory(UINT16 searchKey);
static void sxm_promo_timer_expired(void *pArg);
static void sxm_promo_prune_cache(void);
static INT32 sxm_promo_cb_prune(SXMList *list, SXMListEntry *entry, ptr arg);
static void sxm_promo_start_cache_timer(void);
static INT32 sxe_cb_iterate_keep_pack(SXMList *list, SXMListEntry *entry, ptr arg);
static INT32 sxe_cb_iterate_expire_pack(SXMList *list, SXMListEntry *entry, ptr arg);
static void sxm_promo_copy_promopack(SXMPromoPack *dest, SXMPromoPack *src);

/* some functions useful when debugging but not needed for release */
#if _DEBUG_SXM
INT32 sxm_promo_extract_list_item(UINT32 entryNumber, SXMPromoPack *ret);
UINT32 sxm_promo_extract_cache_size(void);
void sxm_promo_test_create_list(void);
void sxm_promo_test_print(void);
#endif

/* data mutex */
#define DATA_LOCK() sxm_mutex_lock(&(service->service_mutex))
#define DATA_UNLOCK() sxm_mutex_unlock(&(service->service_mutex))

/*****************************************************************************//**
 *
 * \brief This function starts a SXe system timer for the Promo Pass service. 
 * 
 * A one-shot timer is created, and if successful, it is started. The timer is
 * used to determine when to delete older items from the PromoPack cache.
 *
 ********************************************************************************/
static void sxm_promo_start_cache_timer(void) {
    BOOL isMemFound;

    isMemFound = sxm_timers_create_timer((UINT32)PROMO_CACHE_CLEANUP_TIMER_SEC, 
        &(service->cacheTimeoutHandle), ONESHOT, 
        sxm_promo_timer_expired, NULL);
    if (isMemFound == FALSE) {
        service->isCacheTimerActive = FALSE;
    }
    else {
        service->isCacheTimerActive = TRUE;
        sxm_timers_start_timer(service->cacheTimeoutHandle);
    }
}

/*****************************************************************************//**
 *
 * \brief Get memory to save PromoPack data.
 * 
 * Scan the existing PromoPack cache looking for an existing PromoPack with the
 * given search key data. If a match is found then PromoPack memory already exists.
 * Return a pointer to this memory. If no match is found then create a new PromoPack
 * memory and return a pointer to this memory.
 *
 * \param[in] searchKey       PromoKey value to search for to see if this memory
 *                            already exists.
 *
 * \retval Pointer to the memory to use to save a PromoPack.
 *
 ********************************************************************************/
static SXMPromoCacheData *sxm_promo_get_memory(UINT16 searchKey) {  
    SXMListEntry *pCurrent;
    SXMPromoCacheData *pCurrPack;
    SXMPromoCacheData *pNewData = NULL;

    DATA_LOCK();
    pCurrent = sxm_list_first(&pPromoCache);
    while (pCurrent != NULL) {
        pCurrPack = (SXMPromoCacheData *)sxm_list_data(pCurrent);
        if (pCurrPack->promoData->promoKey == searchKey) {
            if (pCurrPack->state != PROMO_EMPTY) {
                pNewData = pCurrPack;
                break;
            }
        }
        pCurrent = sxm_list_next(pCurrent);
    }

    /* PromoPack memory not previously defined, create new one */
    if (pNewData == NULL) {
        /* get memory to save new PromoPack */
        pNewData = (SXMPromoCacheData *)sxe_malloc(sizeof(SXMPromoCacheData));
        if (pNewData != NULL) {
            memset(pNewData, 0, sizeof(SXMPromoCacheData));
            pNewData->promoData = (SXMPromoPack *)sxe_malloc(sizeof(SXMPromoPack));
            if (pNewData->promoData != NULL) {
                memset(pNewData->promoData, 0, sizeof(SXMPromoPack));
                pNewData->state = PROMO_EMPTY;
            }
            else {
                sxe_free(pNewData);
                pNewData = NULL;
            }
        }
    }
    DATA_UNLOCK();
    return pNewData;
}

/*****************************************************************************//**
 *
 * \brief Handle incoming data packets for the PromoPass Image Carousel.
 * 
 *
 * \param[in] pkt       Pointer to the data stream to decode.
 *
 ********************************************************************************/
static void sxm_promo_handle_image(SXMBitBuff *pkt) {
    UINT16 bytesToCopy = 0;
    UINT16 key;
    UINT8 *pImageMem = NULL;
    SXMPromoCacheData *pNewPack = NULL;
    INT32 rc;

    DEBUG_PKT(": enter Image File");

    do {

        /* read the PromoKey, indicates which PromoPack this image goes with */
        NEXT_TO(UINT16, key, SXM_PROMO_KEY_SIZE);

        /* check to see if this is already saved, if so then update timeout and done, if 
           not then has space been allocated (image arrived first), if not then allocate */
        pNewPack = sxm_promo_get_memory(key);
        if (pNewPack == NULL) {
            break;
        }

        /* if this is a new entry then save the PromoKey, this is used as a reference to 
           help determine if PromoPack memory exists for this entry */
        if (pNewPack->state == PROMO_EMPTY) {
            pNewPack->promoData->promoKey = key;
        }
        /* if image already saved then just need to update expiration timer and done */
        else if ((pNewPack->state == PROMO_IMAGE_ONLY) || (pNewPack->state == PROMO_COMPLETE)) {
            /* update timestamp field */
            pNewPack->timestamp = PROMO_CACHE_EXPIRATION_TIME;
            break;
        }
        /* Done with header, determine image size. */
        bytesToCopy = (UINT16)(pkt->e - pkt->b);

        /* if size is too big then discard the message */
        if (bytesToCopy > (UINT16)SXM_PROMO_MAX_IMAGE_SIZE) {
            sxe_free(pNewPack);
            break;
        }

        pImageMem = (UINT8 *)sxe_malloc(bytesToCopy);
        if (pImageMem == NULL) {
            sxe_free(pNewPack);
            break;
        }

        /* if we get here then there is memory to save the image and it needs to be saved */
        memcpy((void *)pImageMem, (const void *)pkt->b, (size_t)bytesToCopy);
        pNewPack->promoData->pImage = pImageMem;
        pNewPack->promoData->imageSize = bytesToCopy;
        if (pNewPack->state == PROMO_EMPTY) {
            pNewPack->state = PROMO_IMAGE_ONLY;

            /* when done, initialize expiration timer and initialize DoNotDelete flag to FALSE */
            pNewPack->timestamp = PROMO_CACHE_EXPIRATION_TIME;
            pNewPack->bDoNotDelete = FALSE;

            /* if this is first entry in cache then we need to start expiration timer */
            if (service->isCacheTimerActive == FALSE) {
                /* create timer to determine when to delete items from the PromoPack cache, timer
                   updated elsewhere when deleting itesm from cache */
                sxm_promo_start_cache_timer();
            }
            /* add new item to the PromoPack cache */
            DATA_LOCK();
            rc = sxm_list_add(&pPromoCache, pNewPack, FALSE, NULL);
            DATA_UNLOCK();
            /* something went wrong trying to save, throw away */
            if (rc != (INT32)SXM_E_OK) {
               break;
            }
        }
        /* if we get here then we have both PromoPack data and image */
        else {
            pNewPack->state = PROMO_COMPLETE;
        }
        /* if requests are enabled then notify the app that the PromoPack has new information */
        if (service->request != NULL) {
            service->request(pNewPack->promoData->promoKey, service->usercx);
        }


    } while (0);
}

/*****************************************************************************//**
 *
 * \brief Handle incoming data packets for the PromoPack Payload Carousel.
 * 
 *
 * \param[in] pkt       Pointer to the data stream to decode.
 *
 ********************************************************************************/
static void sxm_promo_handle_payload(SXMBitBuff *pkt) {
    SXMPromoCacheData *pNewPack = NULL;
    INT32 rc = (INT32)SXM_E_OK;
    UINT16 lPromoKey;

    do {
        /* first read PromoKey */
        NEXT_TO(UINT16, lPromoKey, SXM_PROMO_KEY_SIZE);
        /* check to see if this is already saved, if so then update timeout and done, if 
           not then has space been allocated (image arrived first), if not then allocate */
        pNewPack = sxm_promo_get_memory(lPromoKey);
        if (pNewPack == NULL) {
            break;
        }
        if ((pNewPack->state == PROMO_COMPLETE) || (pNewPack->state == PROMO_DATA_ONLY)) {
            /* update timestamp field */
            pNewPack->timestamp = PROMO_CACHE_EXPIRATION_TIME;
            break;
        }

        /* if this PromoPack has not been saved yet, then proceed saving data */
        pNewPack->promoData->promoKey = lPromoKey;

        NEXT_TO(UINT16, pNewPack->promoData->expires, SXM_PROMO_EXPIRES_SIZE);
        rc = BAUDOT((char *)pNewPack->promoData->text1, BAUDOT_MODE_START_WITH_LETTERS, SXM_PROMO_MAX_BAUDOT_SIZE, SXM_PROMO_MAX_TEXT_LENGTH); 
        if (rc != (INT32)SXM_E_OK) {
            break;
        }
        rc = BAUDOT((char *)pNewPack->promoData->text2, BAUDOT_MODE_START_WITH_LETTERS, SXM_PROMO_MAX_BAUDOT_SIZE, SXM_PROMO_MAX_TEXT_LENGTH); 
        if (rc != (INT32)SXM_E_OK) {
            break;
        }
        rc = BAUDOT((char *)pNewPack->promoData->text3, BAUDOT_MODE_START_WITH_LETTERS, SXM_PROMO_MAX_BAUDOT_SIZE, SXM_PROMO_MAX_TEXT_LENGTH); 
        if (rc != (INT32)SXM_E_OK) {
            break;
        }
        /* initialize valid flags to all items not present */
        pNewPack->promoData->valid = 0;

        if (FLAG()) {
            NEXT_TO(UINT16, pNewPack->promoData->live, SXM_PROMO_LIVE_SIZE);
            BITSET(pNewPack->promoData->valid, SXM_PROMO_LIVE_FLAG);
        }
        if (FLAG()) {
            NEXT_TO(UINT8, pNewPack->promoData->display, SXM_PROMO_DISPLAY_SIZE);
            BITSET(pNewPack->promoData->valid, SXM_PROMO_DISPLAY_FLAG);
        }
        if (FLAG()) {
            NEXT(pNewPack->promoData->start, SXM_PROMO_START_SIZE);
            BITSET(pNewPack->promoData->valid, SXM_PROMO_START_FLAG);
        }
        /* read ACTION code, determines following fields */
        NEXT_TO(UINT8, pNewPack->promoData->code, SXM_PROMO_CODE_SIZE);
        switch (pNewPack->promoData->code) {
            case SXM_PROMO_CODE_SHOW:
                NEXT_TO(UINT16, pNewPack->promoData->promoCode, SXM_PROMO_PROMOCODE_SIZE);
                BITSET(pNewPack->promoData->valid, SXM_PROMO_PROMOCODE_FLAG);
                NEXT_TO(UINT16, pNewPack->promoData->wsid, SXM_PROMO_WSID_SIZE);
                BITSET(pNewPack->promoData->valid, SXM_PROMO_WSID_FLAG);
                if (FLAG()) {
                    NEXT(pNewPack->promoData->ipref, SXM_PROMO_IPREF_SIZE);
                    BITSET(pNewPack->promoData->valid, SXM_PROMO_IPREF_FLAG);
                }
            break;

            case SXM_PROMO_CODE_EVENT:
                NEXT_TO(UINT16, pNewPack->promoData->eventID, SXM_PROMO_EVENTID_SIZE);
                BITSET(pNewPack->promoData->valid, SXM_PROMO_EVENTID_FLAG);
                NEXT_TO(UINT16, pNewPack->promoData->wsid, SXM_PROMO_WSID_SIZE);
                BITSET(pNewPack->promoData->valid, SXM_PROMO_WSID_FLAG);
                if (FLAG()) {
                    NEXT(pNewPack->promoData->ipref, SXM_PROMO_IPREF_SIZE);
                    BITSET(pNewPack->promoData->valid, SXM_PROMO_IPREF_FLAG);
                }
            break;

            case SXM_PROMO_CODE_CHANNEL:
                NEXT_TO(UINT16, pNewPack->promoData->promoCode, SXM_PROMO_PROMOCODE_SIZE);
                BITSET(pNewPack->promoData->valid, SXM_PROMO_PROMOCODE_FLAG);
                NEXT_TO(UINT16, pNewPack->promoData->wsid, SXM_PROMO_WSID_SIZE);
                BITSET(pNewPack->promoData->valid, SXM_PROMO_WSID_FLAG);
                if (FLAG()) {
                    NEXT(pNewPack->promoData->ipref, SXM_PROMO_IPREF_SIZE);
                    BITSET(pNewPack->promoData->valid, SXM_PROMO_IPREF_FLAG);
                }
            break;

            case SXM_PROMO_CODE_AOD:
                NEXT(pNewPack->promoData->aodRef, SXM_PROMO_AOD_REF_SIZE);
                BITSET(pNewPack->promoData->valid, SXM_PROMO_AOD_REF_FLAG);
            break;

            case SXM_PROMO_CODE_IPASSET:
                NEXT(pNewPack->promoData->ipref, SXM_PROMO_IPREF_SIZE);
                BITSET(pNewPack->promoData->valid, SXM_PROMO_IPREF_FLAG);
            break;

            default:
            break;
        }

        ALIGN();

        /* if there were errors then throw this message away */
        if ((pkt->err != (UINT8)0)) {
            rc = (INT32)SXM_E_ERROR;
            break;
        }

        /* when done, initialize expiration timer and initialize DoNotDelete flag to FALSE */
        pNewPack->timestamp = PROMO_CACHE_EXPIRATION_TIME;
        pNewPack->bDoNotDelete = FALSE;

        /* if this is first entry in cache then we need to start expiration timer */
        if (service->isCacheTimerActive == FALSE) {
            /* create timer to determine when to delete items from the PromoPack cache, timer
               updated elsewhere when deleting itesm from cache */
            sxm_promo_start_cache_timer();
        }

        /* message valid, update state of the memory and add to cache if not already present */
        if (pNewPack->state == PROMO_IMAGE_ONLY) {
            /* this PromoPack is already in the cache, just update the data */
            pNewPack->state = PROMO_COMPLETE;
        }
        else {
            pNewPack->state = PROMO_DATA_ONLY;
            /* no image at this time, so make sure pointer is set to NULL */
            pNewPack->promoData->pImage = NULL;
            /* if we got here then this is new PromoPack data, add to cache */
            DATA_LOCK();
            rc = sxm_list_add(&pPromoCache, pNewPack, FALSE, NULL);
            DATA_UNLOCK();
            /* something went wrong trying to save, throw away */
            if (rc != (INT32)SXM_E_OK) {
                break;
            }
        }

        /* notify user that new entry has been saved, if request has been set up */
        if (service->request != NULL) {
            service->request(pNewPack->promoData->promoKey, service->usercx);
        }


    } while (0);
    if (rc != (INT32)SXM_E_OK) {
        sxe_free(pNewPack);
    }
}

/*****************************************************************************//**
 *
 * \brief Handle completed AU for the service.
 * 
 * This function is called when the low-level interface determines a complete
 * PromoPass Logo AU has been received. First it validates the message and checks
 * the PVN to make sure the message can be decoded. Then it checks the Carousel
 * ID. If the Carousel ID is known then the appropriate function will be called 
 * to complete decoding the AU.
 *
 * \param[in] buff       Pointer to the data stream to decode.
 * \param[in] pl         Size of the data in buff.
 * \param  dsuser        Optional, not used here.
 *
 ********************************************************************************/
void sxm_promo_complete_au(byte *buff, int pl, ptr dsuser) {
    SXMBitBuff apkt;
    SXMBitBuff *pkt = &apkt;
    INT32 pvn;
    INT32 carid;
    INT8 mtype;
    UINT32 crc;

#ifdef SXM_DEBUG_PKT_METRICS
    /* Update statistics */
    promo_packets++;
    promo_bytes += pl;
#endif 

    UNUSED_VAR(dsuser);

    sxm_bitbuff_setup(pkt, buff, (uint)(pl-4));
    /* get the PVN and validate the version number, if it is invalid then exit */
    NEXT_TO(INT32, pvn, SXM_PROMO_PVN_SIZE);
    do {
        if  (pvn != SXM_PROMO_PVN) {
            break;
        }

        if (sxm_crc32_check(buff, (uint)pl, &crc) == 0) {
            WARN_PKT("CRC check failed. AU CRC: 0x%X", crc);
            break;
        }

        /* get the carousel ID, 0 is PromoPack, and 1 is Promo Image */
        NEXT_TO(INT32, carid, SXM_PROMO_CARID_SIZE);
        DEBUG_PKT(": CARID = %d", carid);

        switch (carid) {
            case SXM_PROMO_IMAGE_CARID:
                sxm_promo_handle_image(pkt);
                break;
            case SXM_PROMO_PAYLOAD_CARID:
                /* get MTYPE, currently 0 is the only valid type */
                NEXT_TO(INT8, mtype, SXM_PROMO_MTYPE_SIZE);
                if (mtype != SXM_PROMO_MTYPE_PROMO_PACK) {
                    break;
                }
                sxm_promo_handle_payload(pkt);
                break;
            default:
                break;
        }
    } while (0);
}

/*****************************************************************************//**
 *
 * \brief Inform the service when the PromoPack expiration timer ends.
 * 
 * The timer is used to determine when to delete old PromoPacks from the cache.
 * When the timer expires send a message to the service message handler. The
 * handler will decide what action to take.
 *
 * \param[in] pArg       Required as part of timer setup. Unused for this function.
 *
 ********************************************************************************/
static void sxm_promo_timer_expired(void *pArg) {
    UNUSED_VAR(pArg);
    sxm_promo_send_message(NULL, 0, PROMO_PRUNE_CACHE);
}

/*****************************************************************************//**
 *
 * \brief Starts internal protocol for the PromoPass service.
 * 
 * This function handles needed startup operations that do not need to be exposed
 * globally. 
 *
 * \param[in] ims       Pointer to the service structure.
 *
 * \retval SXM_E_OK     Service stopped successfully.
 * \retval SXM_E_NOMEM  Memory Allocation Failed.
 *
 ********************************************************************************/
SXMResultCode sxm_promo_protocol_start(promoService *ims) {
    SXMResultCode rc;

    service = ims;

    rc = (SXMResultCode)sxm_list_create(&pPromoCache, SXM_LIST_NONE);
    if (rc == SXM_E_OK) {
        service->isCacheTimerActive = FALSE;
    }
    return rc;
}

/*****************************************************************************//**
 *
 * \brief Stops internal protocol for the Channel/Category Logo service.
 * 
 * This function stops the Channel/Category Logo service. 
 *
 * \retval SXM_E_OK     Service stopped successfully.
 * \retval SXM_E_PIPE   Unable to commit C-File or error writing SXi data to file system.
 *
 ********************************************************************************/
INT32 sxm_promo_protocol_stop(promoService *ims) {
    INT32 rc = (INT32)SXM_E_OK;
    UINT32 cacheSize;
    UINT32 count;
    SXMPromoCacheData *pCacheData;
    SXMListEntry *pPromoCacheEntry;
    SXMListEntry *pPromoCacheNext;

    do {
        service = ims;
        /* make sure cache expiration timer is stopped */
        if (service->isCacheTimerActive == TRUE) {
            sxm_timers_stop_timer(service->cacheTimeoutHandle);
        }

        /* if there are any items left in the PromoPack cache then they must be deleted, 
           too many items in each entry are malloc'ed to make use of generic utility so
           it is all done manually here */
        cacheSize = (UINT32)sxm_list_size(&pPromoCache);
        if (cacheSize > 0) {
            pPromoCacheEntry = sxm_list_first(&pPromoCache);
            for (count = 0; count < cacheSize; count++) {
                /* get pointer to next entry before removing this entry */
                pPromoCacheNext = sxm_list_next(pPromoCacheEntry);
                /* check for image, if one exists then free its memory */
                pCacheData = (SXMPromoCacheData *)sxm_list_data(pPromoCacheEntry);
                if (pCacheData->promoData->pImage != NULL) {
                    sxe_free(pCacheData->promoData->pImage);
                }
                /* free the entry data */
                sxe_free(pCacheData->promoData);
                /* free the entry from the list */
                sxm_list_remove(&pPromoCache, pPromoCacheEntry);
                /* go to next entry */
                pPromoCacheEntry = pPromoCacheNext;
            }
        }
    } while (0);
    return rc;
}


/************************************************************************
 *                                                                      *
 *            User Collection and Extraction Requests                   *
 *            =======================================                   *
 *                                                                      *
 ************************************************************************/

/*****************************************************************************//**
 *
 * \brief Copy PromoPack data and image if available.
 * 
 *
 * \param[in] dest      Pointer to memory where the data is to be copied.
 * \param[in] src       Pointer to memory which is to be copied.
 *
 * \note    Optional data that is not present will be set to 0. If the image is
 *          not present or no destination memory is provided for it, then set 
 *          the image to NULL and the length to 0.
 *
 ********************************************************************************/
static void sxm_promo_copy_promopack(SXMPromoPack *dest, SXMPromoPack *src) {

    /* copy PromoPack data, set unused items to 0 */
    dest->promoKey = src->promoKey;
    dest->expires = src->expires;
    strncpy(dest->text1, src->text1, SXM_PROMO_MAX_TEXT_LENGTH);
    strncpy(dest->text2, src->text2, SXM_PROMO_MAX_TEXT_LENGTH);
    strncpy(dest->text3, src->text3, SXM_PROMO_MAX_TEXT_LENGTH);
    dest->valid = src->valid;
    if (ISBITSET(src->valid, SXM_PROMO_LIVE_FLAG)) {
        dest->live = src->live;
    }
    else {
        dest->live = 0;
    }
    if (ISBITSET(src->valid, SXM_PROMO_DISPLAY_FLAG)) {
        dest->display = src->display;
    }
    else {
        dest->display = 0;
    }
    if (ISBITSET(src->valid, SXM_PROMO_START_FLAG)) {
        dest->start = src->start;
    }
    else {
        dest->start = 0;
    }
    dest->code = src->code;
    if (ISBITSET(src->valid, SXM_PROMO_PROMOCODE_FLAG)) {
        dest->promoCode = src->promoCode;
    }
    else {
        dest->promoCode = 0;
    }
    if (ISBITSET(src->valid, SXM_PROMO_WSID_FLAG)) {
        dest->wsid = src->wsid;
    }
    else {
        dest->wsid = 0;
    }
    if (ISBITSET(src->valid, SXM_PROMO_IPREF_FLAG)) {
        dest->ipref = src->ipref;
    }
    else {
        dest->ipref = 0;
    }
    if (ISBITSET(src->valid, SXM_PROMO_EVENTID_FLAG)) {
        dest->eventID = src->eventID;
    }
    else {
        dest->eventID = 0;
    }
    if (ISBITSET(src->valid, SXM_PROMO_AOD_REF_FLAG)) {
        dest->aodRef = src->aodRef;
    }
    else {
        dest->aodRef = 0;
    }
    /* if there is an image and the user provided memory has defined 
       space to store the image then copy image */
    if ((src->pImage != NULL) && (dest->pImage != NULL)) {
        memcpy(dest->pImage, src->pImage, src->imageSize);
        dest->imageSize = src->imageSize;
    }
    else {
        dest->pImage = NULL;
        dest->imageSize = 0;
    }
}

/*****************************************************************************//**
 *
 * \brief Extract the desired PromoPack.
 * 
 *
 * \param[in] promoKey  Unique identifier for the desired PromoPack.
 * \param[in] bckgnd    Indicates which image to choose: SXM_CCLOGO_BCKGND_LIGHT,
 *                                                       SXM_CCLOGO_BCKGND_DARK
 * \param[out] ret      Pointer to memory provided by the application where the 
 *                      image is stored.
 *
 * \retval  SXM_E_OK        Image retrieved successfully.
 * \retval  SXM_E_NOENT     No PromoPack found.
 *
 ********************************************************************************/
SXMResultCode sxm_promo_protocol_extract(UINT16 promoKey, SXMPromoPack *ret) {
    SXMResultCode rc = SXM_E_OK;
    SXMListEntry *pPromoCacheEntry;
    SXMPromoCacheData *pCacheData;

    DATA_LOCK();

    do {
        pPromoCacheEntry = sxm_list_first(&pPromoCache);
        if (pPromoCacheEntry == NULL) {
            rc = SXM_E_NOENT;
            break;
        }
        while (pPromoCacheEntry != NULL) {
            pCacheData = (SXMPromoCacheData *)sxm_list_data(pPromoCacheEntry);
            if (pCacheData->promoData->promoKey == promoKey) {
                sxm_promo_copy_promopack(ret, pCacheData->promoData);
                break;
            }
            pPromoCacheEntry = sxm_list_next(pPromoCacheEntry);
        }
        if (pPromoCacheEntry == NULL) {
            rc = SXM_E_NOENT;
            break;
        }
    } while (0);

    DATA_UNLOCK();

    return rc;
}

/*********************************************************************//**
 *
 * This function allows the application to extract the image size for a Promo Pack 
 * image.
 *
 *
 * \param[in] promoKey   the code associated with the audio content that 
 *                       is advertising promoted content as part of the PromoPass service. 
 * \param[in] imageSize  Pointer to user provided memory to store iamge size in. 
 *
 * \retval SXM_E_OK      Image size returned successfully. 
 * \retval SXM_E_INVAL   No Promo Pack has a matching promoKey. 
 * \retval SXM_E_NOENT   No Promo Packs exist.
 *
************************************************************************/
INT32 sxm_promo_protocol_extract_il(UINT16 promoKey, UINT16 *imageSize) {
    INT32 rc = SXM_E_OK;
    SXMListEntry *pPromoCacheEntry;
    SXMPromoCacheData *pCacheData;

    DATA_LOCK();
    do {
        *imageSize = 0;
        pPromoCacheEntry = sxm_list_first(&pPromoCache);
        if (pPromoCacheEntry == NULL) {
            rc = SXM_E_NOENT;
            break;
        }
        while (pPromoCacheEntry != NULL) {
            pCacheData = (SXMPromoCacheData *)sxm_list_data(pPromoCacheEntry);
            if (pCacheData->promoData->promoKey == promoKey) {
                if (pCacheData->promoData->pImage != NULL) {
                    *imageSize = pCacheData->promoData->imageSize;
                }
                rc = SXM_E_OK;
                break;
            }
            pPromoCacheEntry = sxm_list_next(pPromoCacheEntry);
        }
        if (pPromoCacheEntry == NULL) {
            rc = SXM_E_INVAL;
            break;
        }
    } while (0);
    DATA_UNLOCK();

    return rc;
}

/*****************************************************************************//**
 *
 * \brief Callback function to delete old PromoPacks from the cache.
 * 
 * This function is called by sxm_list_iterate. It will check to determine if
 * the current entry needs to be deleted. The entry timestamp is decremented.
 * If it is 0 and this entry is not to be saved (as part of Replay data) then 
 * delete the item from the list. 
 *
 * \param[in] list          The list of cached PromoPacks.
 * \param[out] entry        The current list entry to be checked.
 * \param[out] arg          Unused for this function.
 *
 * \retval  TRUE            Function complete.
 *
 ********************************************************************************/
static INT32 sxm_promo_cb_prune(SXMList *list, SXMListEntry *entry, ptr arg) {
    SXMPromoCacheData *pCacheData;

    UNUSED_VAR(arg);

    DATA_LOCK();

    pCacheData = (SXMPromoCacheData *)sxm_list_data(entry);
    if (pCacheData->timestamp > (UINT32)0) {
        pCacheData->timestamp = pCacheData->timestamp - (UINT32)1;
    }
    /* if expiration timer reaches 0 then this item should be deleted */
    if ((pCacheData->timestamp == (UINT32)0) && (pCacheData->bDoNotDelete == FALSE)) {
        if (pCacheData->promoData->pImage != NULL) {
            sxe_free(pCacheData->promoData->pImage);
        }
        sxe_free(pCacheData->promoData);
        sxm_list_remove(list, entry);
#ifdef _DEBUG_SXM
        sxm_promo_test_print();
#endif
    }

    DATA_UNLOCK();
    return TRUE;
}

/*****************************************************************************//**
 *
 * \brief Search the PromoPack cache for expired items to delete.
 * 
 * Go through the cache looking for items that have expired and may be removed.
 * When done check to see if there are any remaining items in the cache. If so 
 * then keep the timer used for determining when to delete items running. If there
 * are no items left in the cache then the timer does not need to run.
 *
 ********************************************************************************/
static void sxm_promo_prune_cache(void) {
    

    sxm_list_iterate(&pPromoCache, sxm_promo_cb_prune, NULL);

    /* when done see if there are any items left in the cache,
       if so then restart expiration timer */
    if (sxm_list_size(&pPromoCache) > (UINT32)0) {
        sxm_promo_start_cache_timer();
    }
    else {
        service->isCacheTimerActive = FALSE;
    }

}

/*****************************************************************************//**
 *
 * \brief Callback function to mark a PromoPack to save in the cache.
 * 
 * This function is called by sxm_list_iterate when a new Cut is saved as Buffered 
 * Content (Replay Buffer). If the current entry matches the Cut PromoKey then this 
 * PromoPack should be saved (do not delete when timestamp expires).
 *
 * \param[in] list          The list of cached PromoPacks.
 * \param[out] entry        The current list entry to be checked.
 * \param[out] arg          PromoKey to save.
 *
 * \retval  TRUE            Function complete.
 *
 ********************************************************************************/
static INT32 sxe_cb_iterate_keep_pack(SXMList *list, SXMListEntry *entry, ptr arg) {
    SXMPromoCacheData *currEntry;

    UNUSED_VAR(list);

    DATA_LOCK();
    currEntry = (SXMPromoCacheData *)sxm_list_data(entry);
    /* if the current entry PromoKey matches the Cut PromoKey then do not delete */
    if (currEntry->promoData->promoKey == *(UINT16 *)arg) {
        currEntry->bDoNotDelete = TRUE;
    }
    DATA_UNLOCK();
    return TRUE;
}

/*****************************************************************************//**
 *
 * \brief Callback function to mark a PromoPack to delete from the cache.
 * 
 * This function is called by sxm_list_iterate when a Cut is removed from Buffered 
 * Content (Replay Buffer). If the current entry matches the Cut PromoKey then this 
 * PromoPack should be deleted when its timestamp expires.
 *
 * \param[in] list          The list of cached PromoPacks.
 * \param[out] entry        The current list entry to be checked.
 * \param[out] arg          PromoKey to delete.
 *
 * \retval  TRUE            Function complete.
 *
 ********************************************************************************/
static INT32 sxe_cb_iterate_expire_pack(SXMList *list, SXMListEntry *entry, ptr arg) {
    SXMPromoCacheData *currEntry;

    UNUSED_VAR(list);

    DATA_LOCK();
    currEntry = (SXMPromoCacheData *)sxm_list_data(entry);
    if (currEntry->promoData->promoKey == *(UINT16 *)arg) {
        currEntry->bDoNotDelete = FALSE;
    }
    DATA_UNLOCK();
    return TRUE;
}

/*******************************************************************************//**
* \brief This is the Service Message thread.
*
* This function runs once the message has come to via the service's monitor
* queue. Possible messages include:
*
* \ref PROMO_PRUNE_CACHE - this indicates the Expiration timer has timed
* out and it is time to check the PromoPack cache for items to prune.
*
* \ref PROMO_KEEP_PACK - This indicates a new item has been added to the 
* Content Buffer (Replay, etc.) and it must be compared against items
* in the PromoPack cache for matching entries. If a PromoPack corresponds
* to an item in the Content Buffer then it must be marked to prevent it
* being deleted while the item is in the Buffer.
*
* \ref PROMO_EXPIRE_PACK - This indicates an item has been removed from the 
* Content Buffer (Replay, etc.) and it must be compared against items
* in the PromoPack cache for matching entries. If a PromoPack corresponds
* to the item removed from the Content Buffer then it must be marked to allow it
* being deleted when it is time to prune.
*
* \param[in] msgType message type
* \param[in] msgSize message size
* \param[in] pData   Pointer to message data.
*
********************************************************************************/
void sxm_promo_msg_handler(uint msgType, uint msgSize, void *pData) {
    UNUSED_VAR(msgSize);
    /* process message */
    switch (msgType) {
        case PROMO_PRUNE_CACHE:
            sxm_promo_prune_cache();
        break;
        /* update PromoPack cache for items that must be saved because they are in replay buffer */
        case PROMO_KEEP_PACK:
            sxm_list_iterate(&pPromoCache, &sxe_cb_iterate_keep_pack, pData);
        break;

        case PROMO_EXPIRE_PACK:
            sxm_list_iterate(&pPromoCache, &sxe_cb_iterate_expire_pack, pData);
        break;
    }
    return;
}

/***********************************************************************************
* This function is used to forward messages to the cclogo 
* Service for processing.
*
* \param[in]    pData      Pointer to message data.
* \param[in]    msgSize    Size of message in bytes.
* \param[in]    msgType    Type of message.
*
* \retval       TRUE       Message was sent to the Service.
* \retval       FALSE      Message failed to be sent to the Service.
*
***********************************************************************************/
BOOL sxm_promo_send_message(void *pData, uint msgSize, PROMO_MSG_TYPE msgType) {
    BOOL rc = TRUE;
    /* if service is not running ignore it */
    if ((service != NULL) &&
        (sxm_lli_send_event(service->lli, pData, msgType, msgSize) == SXM_E_OK)) {
        rc = TRUE;
    } 
    else {
        rc = FALSE;
    }
    return rc;
}

#ifdef _DEBUG_SXM

/*****************************************************************************
 *
 * Test function that prints data in the PromoPack cache.
 * 
 * This verifies list is being built correctly.
 *
 ********************************************************************************/
void sxm_promo_test_print(void) {
    UINT32 cacheSize;
    UINT32 count;
    SXMPromoPack promoPackData;

    /* not interested with image at this time so do not extract */
    promoPackData.pImage = NULL;
    cacheSize = sxm_promo_extract_cache_size();
    if (cacheSize == (UINT32)0) {
        sxm_printf("Promo Pack cache is empty\n");
    }
    else {
        sxm_printf("------------ PromoPack Cache ------------\n");

        for (count = 0; count < cacheSize; count++) {
            printf("        Entry #%d\n", count + 1);
            sxm_promo_extract_list_item(count, &promoPackData);
            sxm_printf("PromoKey:  %d\n", promoPackData.promoKey);
        }
    }
}

/*****************************************************************************
 *
 * Test function generates a test PromoPack cache.
 * 
 * Building up a list is helpful when testing functionality.
 *
 ********************************************************************************/
void sxm_promo_test_create_list(void) {
    SXMPromoCacheData *pNewPack = NULL;
    UINT16 lPromoKey;
    UINT16 x;

    for (x = 0; x < 5; x++) {
        lPromoKey = x + 10;
        pNewPack = sxm_promo_get_memory(lPromoKey);
        if (pNewPack != NULL) {
            pNewPack->bDoNotDelete = FALSE;
            pNewPack->promoData->promoKey = lPromoKey;
            pNewPack->timestamp = x;
        }
        sxm_list_add(&pPromoCache, pNewPack, FALSE, NULL);
    }
    /* if this is first entry in cache then we need to start expiration timer */
    if (service->isCacheTimerActive == FALSE) {
        /* create timer to determine when to delete items from the PromoPack cache, timer
           updated elsewhere when deleting itesm from cache */
        sxm_promo_start_cache_timer();
    }
#ifdef _DEBUG_SXM
    sxm_promo_test_print();
#endif
}

/*****************************************************************************//**
 *
 * \brief Extract the number of PromoPacks saved.
 * 
 * PromoPacks are stored in a cache. The number of PromoPacks saved can be 
 * useful when a list of all saved PromoPacks is desired.
 *
 * \retval  promoListSize        Number of PromoPacks saved.
 *
 ********************************************************************************/
UINT32 sxm_promo_extract_cache_size(void) {
    UINT32 promoListSize;

    promoListSize = sxm_list_size(&pPromoCache);

    return promoListSize;
}

/*****************************************************************************//**
 *
 * \brief Extract the list of saved PromoPacks.
 * 
 *
 * \param[in] entryNumber   The PromoPack to extract, based on its position in the list.
 * \param[out] ret          Pointer to memory provided by the application where the 
 *                          PromoPack is stored.
 *
 * \retval  SXM_E_OK        PromoPack retrieved successfully.
 * \retval  SXM_E_NOENT     PromoPack not found.
 *
 ********************************************************************************/
INT32 sxm_promo_extract_list_item(UINT32 entryNumber, SXMPromoPack *ret) {
    INT32 rc = (INT32)SXM_E_OK;
    SXMListEntry *pPromoCacheEntry;
    UINT32 entryCount = (UINT32)0;
    SXMPromoCacheData *pCacheData;

    pPromoCacheEntry = sxm_list_first(&pPromoCache);
    while (entryCount != entryNumber) {
        pPromoCacheEntry = sxm_list_next(pPromoCacheEntry);
        entryCount = entryCount + (UINT32)1;
    }
    pCacheData = (SXMPromoCacheData *)sxm_list_data(pPromoCacheEntry);
    if (pCacheData != NULL) {
        sxm_promo_copy_promopack(ret, pCacheData->promoData);
    }
    else {
        rc = (INT32)SXM_E_NOENT;
    }
    return rc;
}

#endif

#endif
