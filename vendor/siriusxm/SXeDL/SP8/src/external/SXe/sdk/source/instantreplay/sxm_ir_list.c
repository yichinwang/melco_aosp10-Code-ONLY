/******************************************************************************/
/*                Copyright (c) Sirius XM Satellite Radio, Inc.               */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Satellite Radio, Inc.      */
/******************************************************************************/
/*******************************************************************************
*
*$Workfile:      sxm_ir_list.c $
*$Author(s):     Eugene Lopatukhin $
*$Creation Date: 4/17/2014 $
*
*DESCRIPTION
*
*   Implementation file for instant replay list management.
*
*******************************************************************************/

#include "sxm_build.h"

#if (!SXM_USE_GEN8)

#include <util/sxm_common_internal.h>
#include <audio/sxm_audio_internal.h>
#include "sxm_ir_list_defs.h"
#include "sxm_ir_list_incl.h"

#if SXM_USE_WBMD_IR
#include "wbmd/sxm_wbmd_cut_internal.h"
#include "wbmd/sxm_wbmd_pg_internal.h"
#include "wbmd/sxm_wbmd_seg_internal.h"
#endif

/* private functions */
static IR_LIST_ENTRY_STRUCT *sxm_ir_list_get_list_entry_pbid_internal(IR_LIST_STRUCT *pIrList, uint playbackId);
#if SXM_USE_WBMD_IR
static IR_LIST_ENTRY_STRUCT *sxm_ir_list_get_list_entry_mref_internal(IR_LIST_STRUCT *pIrList, uint mref);
#endif
static void sxm_ir_list_advance_to_next_entry(IR_LIST_ENTRY_STRUCT **pEntryTemp, IR_LIST_SPECIFIER_DIRECTION advDirection);

#define  DATA_LOCK() sxm_mutex_lock(dataMutex);
#define  DATA_UNLOCK() sxm_mutex_unlock(dataMutex);

/*******************************************************************************
*
* Function    :  sxm_ir_list_flush
*
* Description :  Frees up memory associated with currently active list.
*
* Parameters  :
*
* Returns     :
*
* Note        :
*             :
********************************************************************************/
void sxm_ir_list_flush(IR_LIST_STRUCT *pIrList, SXMMutex_t *dataMutex) {

    IR_LIST_ENTRY_STRUCT *pEntryTemp;

    DATA_LOCK();

    /* go through the list and free up resources */
    while (pIrList->pFirst != NULL) {
        /* free up data associated with the entry payload */
        if (pIrList->pFirst->pEntry != NULL) {
            sxe_free(pIrList->pFirst->pEntry);
        }
        pEntryTemp = pIrList->pFirst;

        /* advance to next entry */
        pIrList->pFirst = pIrList->pFirst->pNext;
        /* free list entry */
        sxe_free(pEntryTemp);
    }

    /* reset to initial state */
    pIrList->pLast = NULL;
    pIrList->curNumOfEntries = 0;

    DATA_UNLOCK();
}

/*******************************************************************************
*
* Function    :  sxm_ir_list_get_list_entry_pbid_internal
*
* Description :  This helper function provides reference to list entry based on playbackId.
*                passed in.
*
* Parameters  :
*          1  :  pIrList = pointer to the list.
*          2  :  playbackId = provided form last entry retrieved.
*
* Returns     :  pointer to list entry. NULL if entry not found.
*             :
*
* Note:       : List must be locked when this function is called.
********************************************************************************/
static IR_LIST_ENTRY_STRUCT *sxm_ir_list_get_list_entry_pbid_internal(IR_LIST_STRUCT *pIrList, uint playbackId) {

    IR_LIST_ENTRY_STRUCT *pListEntry = NULL;

    pListEntry = pIrList->pFirst;

    /* go through the list and make sure specified entry is there */
    while (pListEntry != NULL) {

        if (pListEntry->pEntry->ris.id == playbackId) {
            /* found it */
            break;
        } else {
            pListEntry = pListEntry->pNext;
        }
    }

    return pListEntry;
}
#if SXM_USE_WBMD_IR
/*******************************************************************************
*
* Function    :  sxm_ir_list_get_list_entry_mref_internal
*
* Description :  This helper function provides reference to list entry based on mref.
*                passed in.
*
* Parameters  :
*          1  :  pIrList = pointer to the list.
*          2  :  mref = provided form last entry retrieved.
*
* Returns     :  pointer to list entry. NULL if entry not found.
*             :
*
* Note:       : List must be locked when this function is called.
********************************************************************************/
static IR_LIST_ENTRY_STRUCT *sxm_ir_list_get_list_entry_mref_internal(IR_LIST_STRUCT *pIrList, uint mref) {

    IR_LIST_ENTRY_STRUCT *pListEntry = NULL;

    pListEntry = pIrList->pFirst;

    /* go through the list and make sure specified entry is there */
    while (pListEntry != NULL) {

        if (pListEntry->pEntry->wbmdCutInfo.valid  && (pListEntry->pEntry->wbmdCutInfo.mRef == mref)) {
            /* found it */
            break;
        } else {
            pListEntry = pListEntry->pNext;
        }
    }

    return pListEntry;
}
#endif
/*******************************************************************************
*
* Function    :  sxm_ir_list_is_entry_on_list
*
* Description :  This helper function checks if requested playback id is on ir list.
*                
*
* Parameters  :
*          1  :  pIrList = pointer to the list.
*          2  :  dataMutex = api mutex.
*          3  :  playbackId = entry playback id.
*
* Returns     :  TRUE if entry on list and FALSE otherwise.
*             :
*
* Note:       : 
********************************************************************************/
BOOL sxm_ir_list_is_entry_on_list(IR_LIST_STRUCT *pIrList, SXMMutex_t *dataMutex, uint playbackId) {
    
    IR_LIST_ENTRY_STRUCT *pListEntry = NULL;
    BOOL rc = FALSE;
    
    DATA_LOCK();
    pListEntry = sxm_ir_list_get_list_entry_pbid_internal(pIrList, playbackId);
    DATA_UNLOCK();

    if (pListEntry != NULL) {
        rc = TRUE;
    } else {
        rc = FALSE;
    }

    return rc;
}
#if SXM_USE_WBMD_IR
/*******************************************************************************
*
* Function    :  sxm_ir_list_get_playbackid_for_mref
*
* Description :  This helper function get playback id for specified mref.
*                
*
* Parameters  :
*          1  :  pIrList = pointer to the list.
*          2  :  dataMutex = api mutex.
*          3  :  mref = mref for specific cut
* Returns     :  TRUE if entry on list found and playback id populated and FALSE otherwise.
*             :
*
* Note:       : List must be locked when this function is called.
********************************************************************************/
BOOL sxm_ir_list_get_playbackid_for_mref(IR_LIST_STRUCT *pIrList, SXMMutex_t *dataMutex, UINT32 mref,  ushort *pPlaybackId) {
    IR_LIST_ENTRY_STRUCT *pListEntry = NULL;
    BOOL rc = FALSE;

    DATA_LOCK();
    pListEntry = sxm_ir_list_get_list_entry_mref_internal(pIrList, mref);


    if (pListEntry != NULL) {
        *pPlaybackId = pListEntry->pEntry->ris.id;
        rc = TRUE;
    } else {
        rc = FALSE;
    }
    DATA_UNLOCK();

    return rc;
}
#endif

/*******************************************************************************
*
* Function    :  sxm_ir_list_advance_to_next_entry
*
* Description :  Helper function which populates supplied pointer with reference to next entry on the list.
*
* Parameters  :
*          1  :  pEntryTemp = address of pointer to the entry.
*          2  :  getDirection = direction to advance.
*
* Returns     :
*
* Note        : List must be locked when this functin is used.
********************************************************************************/
static void sxm_ir_list_advance_to_next_entry(IR_LIST_ENTRY_STRUCT **pEntryTemp,
        IR_LIST_SPECIFIER_DIRECTION advDirection) {

    /* start off with next/previous relative to the entry supplied */
    switch(advDirection) {
        default:
        case PLAYBACK_ID_NOT_USED:
            break;
        case TOWARD_NEWEST_FROM_PLAYBACK_ID:
            *pEntryTemp = (*pEntryTemp)->pNext;
            break;
        case TOWARD_OLDEST_FROM_PLAYBACK_ID:
            *pEntryTemp = (*pEntryTemp)->pPrev;
            break;
    }
}

/*******************************************************************************
*
* Function    :  sxm_ir_list_add_list_entries
*
* Description :  This function adds supplied list of entries to instant replay list.
*                One entry, whole list or partial consecutive pieces of the list can
*                be added.
*
* Parameters  :
*          1  :  pIrList = pointer to the list operated on
*          2  :  dataMutex = mutex which locks supplied list
*          3  :  pEntry = pointer to the array of entries containing list data to be added.
*          4  :  startEntry = specifies starting point for where list entries are being added.
*          5  :  playbackId = used to add data to any location on the list. Allows ability to add arbitrary
*                chunks of list by multiple calls. This field is ignored if adding to First or Last list entry.
*          6  :  addDirection = used in conjunction with playbackId to specify which direction relative to entry
*                corresponding to playbackId the list is added. This field is ignored if adding First or Last
*                list entry.
*          7  :  maxCount = maximum number of entries to be added
*          8  :  actCount = actual number of entries added
*
* Returns     :  if operation successful SXM_E_OK and actCount populated with number of entries added.
*             :  Otherwise error code is returned.
*
* Note        :
********************************************************************************/
int sxm_ir_list_add_list_entries(IR_LIST_STRUCT *pIrList,
        SXMMutex_t *dataMutex,
        IR_STORED_TRACK_INFO_STRUCT *pEntry,
        IR_LIST_ENTRY_SPECIFIER_LOCATION addPoint,
        uint playbackId,
        uint addCount,
        uint *actCount) {

    int rc = SXM_E_OK;
    IR_LIST_ENTRY_STRUCT *pListEntry, *pListEntry1 = NULL, *pListEntry2;

    /* make sure arguments passed in are good */
    if ((pIrList != NULL) &&
        (dataMutex != NULL) &&
        (pEntry != NULL) &&
        (addCount != 0) &&
        (actCount != NULL)) {

        /* reset how many entries actually added */
        (*actCount) = 0;

        DATA_LOCK();

        /* make sure valid point is provided on the list for entries to be added if playbackId is used */
        if (addPoint == USE_PLAYBACK_ID) {
            pListEntry1 = sxm_ir_list_get_list_entry_pbid_internal(pIrList, playbackId);
            if (pListEntry1 == NULL) {
                rc = SXM_E_NOENT;
            }
        }

        if (rc == SXM_E_OK) {
            /* add one at a time */
            while (((*actCount) < addCount) && (rc == SXM_E_OK)) {

                /* allocate memory for entry */
                pListEntry = (IR_LIST_ENTRY_STRUCT*)sxe_malloc(sizeof(IR_LIST_ENTRY_STRUCT));

                if (pListEntry != NULL) {

                    /* allocate memory for entry payload */
                    pListEntry->pEntry = (IR_STORED_TRACK_INFO_STRUCT*)sxe_malloc(sizeof(IR_STORED_TRACK_INFO_STRUCT));

                    if (pListEntry->pEntry != NULL) {

                        /* copy payload data and connect to the list */
                        memcpy(pListEntry->pEntry, pEntry, sizeof(IR_STORED_TRACK_INFO_STRUCT));

                        /* check if list is empty */
                        if (pIrList->pFirst == NULL) {
                            pIrList->pFirst = pListEntry;
                            pIrList->pLast = pListEntry;
                            pListEntry->pNext = NULL;
                            pListEntry->pPrev = NULL;
                        } else {
                            switch (addPoint) {
                                default:
                                case NEWEST:
                                    /* connect to the back of the list */
                                    pListEntry->pNext = NULL;
                                    pListEntry->pPrev = pIrList->pLast;
                                    pIrList->pLast->pNext = pListEntry;
                                    pIrList->pLast = pListEntry;
                                    break;
                                case OLDEST:
                                    /* connect to the front of the list */
                                    pListEntry->pPrev = NULL;
                                    pListEntry->pNext = pIrList->pFirst;
                                    pIrList->pFirst->pPrev = pListEntry;
                                    pIrList->pFirst = pListEntry;
                                    break;
                                case USE_PLAYBACK_ID:
                                    /* Connect to the middle of the list of the list always go forward for this  */
                                    /* type of add where inserting supplied list between pListEntry1 and pListEntry2 */
                                    pListEntry2 = pListEntry1->pNext;
                                    pListEntry1->pNext = pListEntry;
                                    pListEntry->pPrev = pListEntry1;
                                    pListEntry2->pPrev = pListEntry;
                                    pListEntry->pNext = pListEntry2;
                                    break;
                            }
                        }

                        /* advance for current list count */
                        pIrList->curNumOfEntries++;
                        /* advance how many entries added so far count */
                        (*actCount)++;
                        /* advance to next entry which will be added */
                        pEntry++;

                    } else {
                        /* clean up previously allocated memory */
                        sxe_free(pListEntry);
                        rc = SXM_E_NOENT;
                        /* something wrong not point going further */
                        break;
                    }
                } else {
                    rc = SXM_E_NOENT;
                    /* something wrong not point going further */
                    break;
                }
            }

            /* check if something was done */
            if (*actCount == 0) {
                rc = SXM_E_NOENT;
            }
        }

        DATA_UNLOCK();

    } else {
        rc = SXM_E_INVAL;
    }

    return rc;
}

/*******************************************************************************
*
* Function    :  sxm_ir_list_update_list_entries
*
* Description :  Updates list with supplied data. One entry, whole list or partial
*                consecutive pieces of the list can be updated.
*
* Parameters  :
*          1  :  pIrList = pointer to the list operated on
*          2  :  dataMutex = mutex which locks supplied list
*          3  :  pEntry = pointer to the array of entries which contain new data to update list.
*          4  :  startEntry = specifies starting point for updating list entries. Can be used for efficiency
*             :  if partial list needed.
*          5  :  playbackId = used to get data from any location on the list. Allows ability to update arbitrary
*                chunks of list by multiple calls. This field is ignored if getting First or Last list entry.
*          6  :  updateDirection = used in conjunction with playbackId to specify which direction relative to entry
*                corresponding to playbackId the list is updated. This field is ignored if getting First or Last
*                list entry.
*          7  :  maxCount = maximum number of entries which can be updated
*          8  :  actCount = actual number of entries updated
*
* Returns     :  populate actCount argument with number of entries updated. Returns SXM_E_OK on successful
*                otherwise error code is returned.
*
* Note        :
********************************************************************************/
int sxm_ir_list_update_list_entries(IR_LIST_STRUCT *pIrList,
        SXMMutex_t *dataMutex,
        IR_STORED_TRACK_INFO_STRUCT *pEntry,
        IR_LIST_ENTRY_SPECIFIER_LOCATION startEntry,
        uint playbackId,
        IR_LIST_SPECIFIER_DIRECTION updateDirection,
        uint updateCount,
        uint *actCount) {

    int rc = SXM_E_OK;
    IR_LIST_ENTRY_STRUCT *pEntryTemp;
    STATUS argValidationStatus1 = PASS;
    STATUS argValidationStatus2 = PASS;

    /* validate arguments passed in */
    if ((pIrList == NULL) ||
        (dataMutex == NULL) ||
        (pEntry == NULL) ||
        (updateCount == 0) ||
        (actCount == NULL)) {
        argValidationStatus1 = FAIL;
    }

    if ((startEntry == USE_PLAYBACK_ID) && (updateDirection == PLAYBACK_ID_NOT_USED)) {
        argValidationStatus2 = FAIL;
    }

    /* make sure arguments are good */
    if ((argValidationStatus1 == PASS) && (argValidationStatus2 == PASS)) {

         /* reset how many entries will be retrieved */
        (*actCount) = 0;

        DATA_LOCK();

        /* set up starting point for get */
        switch(startEntry) {
            default:
            case OLDEST:
                pEntryTemp = pIrList->pFirst;
                break;
            case NEWEST:
                pEntryTemp = pIrList->pLast;
                break;
            case USE_PLAYBACK_ID:
                pEntryTemp = sxm_ir_list_get_list_entry_pbid_internal(pIrList, playbackId);
                if (pEntryTemp != NULL) {
                    /* start off with next/previous relative to the playbackId supplied */
                    sxm_ir_list_advance_to_next_entry(&pEntryTemp, updateDirection);
                }
                break;
        }

        /* copy one at a time */
        while((pEntryTemp != NULL) && ((*actCount) < updateCount)) {

            memcpy(pEntryTemp->pEntry, pEntry, sizeof(IR_STORED_TRACK_INFO_STRUCT));

            /* advance */
            switch(startEntry) {
                default:
                case OLDEST:
                    pEntryTemp = pEntryTemp->pNext;
                    break;
                case NEWEST:
                    pEntryTemp = pEntryTemp->pPrev;
                    break;
                case USE_PLAYBACK_ID:
                    sxm_ir_list_advance_to_next_entry(&pEntryTemp, updateDirection);
                    break;
            }
            /* advance and update count */
            pEntry++;
            (*actCount)++;
        }

        /* check if something was done */
        if (*actCount == 0) {
            rc = SXM_E_NOENT;
        }

        DATA_UNLOCK();


    } else {
        rc = SXM_E_INVAL;
    }

    return rc;
}

/*******************************************************************************
*
* Function    :  sxm_ir_list_remove_list_entries
*
* Description :  This function removes specified entries from the list and frees up associate resources.
*                Can remove multiple entries in one operation from front/back/middle of the list.
*
* Parameters  :
*          1  :  pIrList = pointer to the list operated on
*          2  :  dataMutex = mutex which locks supplied list
*          3  :  entryLocation = starting location on the list for remove operation.
*          4  :  removeDirection = direction to advance when removing multiple entries. For just one
*                entry does not matter. Only applies when using playbackId based remove operation.
*          5  :  playbackId = id identifying the entry to be removed
*          6  :  remCount = number of entries being requested to be removed.
*          7  :  actCount = number of entries actually removed.
*
* Returns     :  if operation successful SXM_E_OK and actCount populated with number of entries removed.
*             :  Otherwise error code is returned.
*
* Note        :
********************************************************************************/
int sxm_ir_list_remove_list_entries(IR_LIST_STRUCT *pIrList,
        SXMMutex_t *dataMutex,
        IR_LIST_ENTRY_SPECIFIER_LOCATION entryLocation,
        IR_LIST_SPECIFIER_DIRECTION removeDirection,
        uint playbackId,
        uint remCount,
        uint *actCount) {

    IR_LIST_ENTRY_STRUCT *pEntryToRemove = NULL;
    int rc = SXM_E_OK;
    uint i;

    /* validate args */
    if ((pIrList != NULL) &&
        (dataMutex != NULL) &&
        (remCount != 0) &&
        (actCount != NULL)) {

        /* reset actual count */
        (*actCount) = 0;

        DATA_LOCK();

        /* try to remove entries requested */
        for (i = 0; i < remCount; i++) {
            /* get reference for starting entry for remove operation */
            switch (entryLocation) {
                case NEWEST:
                    if (pIrList->pLast != NULL) {
                        pEntryToRemove = pIrList->pLast;
                        if (pIrList->pFirst == pEntryToRemove) {
                            pIrList->pFirst = NULL;
                        }
                        pIrList->pLast = pIrList->pLast->pPrev;
                        if (pIrList->pLast != NULL) {
                            pIrList->pLast->pNext = NULL;
                        }
                    }
                    break;
                case OLDEST:
                    if (pIrList->pFirst != NULL) {
                        pEntryToRemove = pIrList->pFirst;
                        if (pIrList->pLast == pEntryToRemove) {
                            pIrList->pLast = NULL;
                        }
                        pIrList->pFirst = pIrList->pFirst->pNext;
                        if (pIrList->pFirst != NULL) {
                            pIrList->pFirst->pPrev = NULL;
                        }
                    }
                    break;
                case USE_PLAYBACK_ID:
                    pEntryToRemove = sxm_ir_list_get_list_entry_pbid_internal(pIrList, playbackId);

                    /* make sure got entry */
                    if (pEntryToRemove != NULL) {
                        /* check if have prev entry */
                        if (pEntryToRemove->pPrev != NULL) {
                            pEntryToRemove->pPrev->pNext = pEntryToRemove->pNext;
                        }

                        /* check if have next entry */
                        if (pEntryToRemove->pNext != NULL) {
                            pEntryToRemove->pNext->pPrev = pEntryToRemove->pPrev;
                        }

                        /* set up entry playbackId for next time around if no next/prev entry */
                        switch (removeDirection) {
                            default:
                            case TOWARD_NEWEST_FROM_PLAYBACK_ID:
                                if (pEntryToRemove->pNext != NULL) {
                                    playbackId = pEntryToRemove->pNext->pEntry->ris.id;
                                }
                                break;
                            case TOWARD_OLDEST_FROM_PLAYBACK_ID:
                                if (pEntryToRemove->pPrev != NULL) {
                                    playbackId = pEntryToRemove->pPrev->pEntry->ris.id;
                                }
                                break;
                        }
                    }
                    break;
                default:
                    break;
            }

            /* make sure have stuff to remove */
            if (pEntryToRemove != NULL) {

                if(pEntryToRemove->pEntry != NULL) {
                    sxe_free(pEntryToRemove->pEntry);
                }
                sxe_free(pEntryToRemove);

                /* update how many entries actually removed from list */
                (*actCount)++;

                /* update how many entries still on the list */
                pIrList->curNumOfEntries--;

            } else {
                break;
            }
        }

        DATA_UNLOCK();

        /* check if something was done */
        if (*actCount == 0) {
            rc = SXM_E_NOENT;
        }
    } else {
        rc = SXM_E_INVAL;
    }

    return rc;
}

/*******************************************************************************
*
* Function    :  sxm_ir_list_get_list_entries
*
* Description :  Populates supplied data structure with list contents. One entry, whole list or partial
*                consecutive pieces of the list can be retrieved.
*
* Parameters  :
*          1  :  pIrList = pointer to the list operated on
*          2  :  dataMutex = mutex which locks supplied list
*          3  :  pEntry = pointer to the array of IR_STORED_TRACK_INFO_STRUCT where list data will be copied to.
*          4  :  startEntry = specifies starting point for getting list entries. Can be used for efficiency
*             :  if partial list needed.
*          5  :  playbackId = used to get data from any location on the list. Allows ability to retrieve arbitrary
*                chunks of list by multiple calls. This field is ignored if getting First or Last list entry.
*          6  :  getDirection = used in conjunction with playbackId to specify which direction relative to entry
*                corresponding to playbacId. This field is ignored if getting First or Last
*                list entry.
*          7  :  maxCount = maximum number of entries which can be copied
*          8  :  actCount = actual number of entries copied.
*
* Returns     :  if operation successful SXM_E_OK and actCount populated with number of entries retrieved.
*             :  Otherwise error code is returned.
*
* Note        :
********************************************************************************/
int sxm_ir_list_get_list_entries(IR_LIST_STRUCT *pIrList,
        SXMMutex_t *dataMutex,
        IR_STORED_TRACK_INFO_STRUCT *pEntry,
        IR_LIST_ENTRY_SPECIFIER_LOCATION startEntry,
        uint playbackId,
        IR_LIST_SPECIFIER_DIRECTION getDirection,
        uint getCount,
        uint *actCount) {

    int rc = SXM_E_OK;
    IR_LIST_ENTRY_STRUCT *pEntryTemp;

    /* make sure arguments are good */
    if ((pIrList != NULL) &&
        (dataMutex != NULL) &&
        (pEntry != NULL) &&
        (getCount != 0) &&
        (actCount != NULL)) {

        /* reset how many entries will be retrieved */
        (*actCount) = 0;

        DATA_LOCK();

        /* set up starting point for get */
        switch(startEntry) {
            default:
            case OLDEST:
                pEntryTemp = pIrList->pFirst;
                break;
            case NEWEST:
                pEntryTemp = pIrList->pLast;
                break;
            case USE_PLAYBACK_ID:
                pEntryTemp = sxm_ir_list_get_list_entry_pbid_internal(pIrList, playbackId);
                if (pEntryTemp != NULL) {
                    /* start off with next/previous relative to the playbackId supplied */
                    sxm_ir_list_advance_to_next_entry(&pEntryTemp, getDirection);
                }
                break;
        }

        /* copy one at a time */
        while((pEntryTemp != NULL) && ((*actCount) < getCount)) {
            // Find WBMD data
#if SXM_USE_WBMD_IR
            AudioService* audio = sxm_audio_service();
            if (audio->pimpl->extract_track_info_wbmd != NULL) {
                IR_STORED_TRACK_INFO_STRUCT* pInfo = pEntryTemp->pEntry;
                ushort sid = sxm_sxi_chno_to_sid(pInfo->chNum); /* always use sxi api to get sid because channel number came from BIC */
                audio->pimpl->extract_track_info_wbmd(sid, pInfo->rp.pid, &pInfo->rp, &pInfo->wbmdCutInfo, &pInfo->wbmdProgInfo, &pInfo->wbmdSegInfo);
            }
#endif
            memcpy(pEntry, pEntryTemp->pEntry, sizeof(IR_STORED_TRACK_INFO_STRUCT));

            /* advance */
            switch(startEntry) {
                default:
                case OLDEST:
                    pEntryTemp = pEntryTemp->pNext;
                    break;
                case NEWEST:
                    pEntryTemp = pEntryTemp->pPrev;
                    break;
                case USE_PLAYBACK_ID:
                    sxm_ir_list_advance_to_next_entry(&pEntryTemp, getDirection);
                    break;
            }
            /* advance and update count */
            pEntry++;
            (*actCount)++;
        }

        DATA_UNLOCK();

        /* check if something was done */
        if (*actCount == 0) {
            rc = SXM_E_NOENT;
        }

    } else {
        rc = SXM_E_INVAL;
    }

    return rc;
}

/*******************************************************************************
*
* Function    :  sxm_ir_list_add_newest_list_entry
*
* Description :  Add single entry at the tail of the list.
*
* Parameters  :
*          1  :  pIrList = pointer to the list operated on
*          2  :  dataMutex = mutex which locks supplied list
*          3  :  pEntry = pointer to a single entry which contain new data to update list.
*
* Returns     :  Returns SXM_E_OK on when entry was added otherwise error code is returned.
*
* Note        :  This is a wrapper for more powerful list management function. This does simple one entry add at the tail
*             :  of the list.
********************************************************************************/
int sxm_ir_list_add_newest_list_entry(IR_LIST_STRUCT *pIrList,
        SXMMutex_t *pDataMutex,
        IR_STORED_TRACK_INFO_STRUCT *pEntry) {

    uint actCount;

    return sxm_ir_list_add_list_entries(pIrList,
            pDataMutex, pEntry, NEWEST, 0, 1, &actCount);
}

/*******************************************************************************
*
* Function    :  sxm_ir_list_remove_oldest_list_entry
*
* Description :  Removes single entry from the head of the list.
*
* Parameters  :
*          1  :  pIrList = pointer to the list operated on
*          2  :  dataMutex = mutex which locks supplied list
*
* Returns     :  Returns SXM_E_OK on when entry was removed otherwise error code is returned.
*
* Note        :  This is a wrapper for more powerful list management function. This does simple one entry remove from the tail
*             :  of the list.
********************************************************************************/
int sxm_ir_list_remove_oldest_list_entry(IR_LIST_STRUCT *pIrList,
        SXMMutex_t *dataMutex) {

    uint actCount;

    return sxm_ir_list_remove_list_entries(pIrList,
            dataMutex, OLDEST, PLAYBACK_ID_NOT_USED, 0, 1, &actCount);
}

/*******************************************************************************
*
* Function    :  sxm_ir_list_update_newest_list_entry
*
* Description :  Updates single entry on the head or tail for the list.
*
* Parameters  :
*          1  :  pIrList = pointer to the list operated on
*          2  :  dataMutex = mutex which locks supplied list
*          3  :  pEntry = pointer to a single entry which contain new data to update list.
*
* Returns     :  Returns SXM_E_OK on when entry was updated otherwise error code is returned.
*
* Note        :  This is a wrapper for more powerful list management function. This does simple one entry update on
*             :  head or tail of the list.
********************************************************************************/
int sxm_ir_list_update_newest_list_entry(IR_LIST_STRUCT *pIrList,
        SXMMutex_t *dataMutex,
        IR_STORED_TRACK_INFO_STRUCT *pEntry) {

    uint actCount;

    return sxm_ir_list_update_list_entries(pIrList,
            dataMutex, pEntry, NEWEST, 0, PLAYBACK_ID_NOT_USED, 1, &actCount);
}

/*******************************************************************************
*
* Function    :  sxm_ir_list_get_oldest_list_entry
*
* Description :  Gets oldest list entry.
*
* Parameters  :
*          1  :  pIrList = pointer to the list operated on
*          2  :  dataMutex = mutex which locks supplied list
*          3  :  pEntry = pointer to a single entry which will be populated.
*
* Returns     :  Returns SXM_E_OK on success, and fail otherwise.
*
* Note        :
********************************************************************************/
int sxm_ir_list_get_oldest_list_entry(IR_LIST_STRUCT *pIrList,
        SXMMutex_t *dataMutex,
        IR_STORED_TRACK_INFO_STRUCT *pEntry) {

    uint actCount;

    return sxm_ir_list_get_list_entries(pIrList,
            dataMutex, pEntry, OLDEST, 0, PLAYBACK_ID_NOT_USED, 1, &actCount);
}

/*******************************************************************************
*
* Function    :  sxm_ir_list_get_newest_list_entry
*
* Description :  Gets newest list entry.
*
* Parameters  :
*          1  :  pIrList = pointer to the list operated on
*          2  :  dataMutex = mutex which locks supplied list
*          3  :  pEntry = pointer to a single entry which will be populated.
*
* Returns     :  Returns SXM_E_OK on success, and fail otherwise.
*
* Note        :
********************************************************************************/
int sxm_ir_list_get_newest_list_entry(IR_LIST_STRUCT *pIrList,
        SXMMutex_t *dataMutex,
        IR_STORED_TRACK_INFO_STRUCT *pEntry) {

    uint actCount;

    return sxm_ir_list_get_list_entries(pIrList,
            dataMutex, pEntry, NEWEST, 0, PLAYBACK_ID_NOT_USED, 1, &actCount);
}

/*******************************************************************************
*
* Function    :  sxm_ir_list_update_newest_entry_duration
*
* Description :  Update sxm_ir_list_update_oldest_entry_duration list entry duration field.
*
* Parameters  :
*          1  :  pIrList = pointer to the list operated on
*          2  :  dataMutex = mutex which locks supplied list
*          3  :  duration = new duration value.
*
* Returns     :  Returns TRUE on success, and FAIL otherwise.
*
* Note        :
********************************************************************************/
BOOL sxm_ir_list_update_oldest_entry_duration(IR_LIST_STRUCT *pIrList, SXMMutex_t *dataMutex, ushort duration) {
        
    BOOL rc = FALSE;
        
    DATA_LOCK();

    if (pIrList->pFirst != NULL && pIrList->pFirst->pEntry != NULL) {
        pIrList->pFirst->pEntry->rd.duration = duration;
        rc = TRUE;
    }
            
    DATA_UNLOCK();

    return rc;
}
    
/*******************************************************************************
*
* Function    :  sxm_ir_list_update_newest_entry_duration
*
* Description :  Update oldest list entry duration field.
*
* Parameters  :
*          1  :  pIrList = pointer to the list operated on
*          2  :  dataMutex = mutex which locks supplied list
*          3  :  pbid = playback id the new durartion is related to
*          4  :  duration = new duration value.
*
* Returns     :  Returns TRUE on success, and FAIL otherwise.
*
* Note        :
********************************************************************************/
BOOL sxm_ir_list_update_newest_entry_duration(IR_LIST_STRUCT *pIrList, SXMMutex_t *dataMutex, ushort pbid, ushort duration) {
    BOOL rc = FALSE;

    DATA_LOCK();

    if (pIrList->pLast != NULL && pIrList->pLast->pEntry != NULL && pbid == pIrList->pLast->pEntry->ris.id) {
        pIrList->pLast->pEntry->rd.duration = duration;
        rc = TRUE;
    }
            
    DATA_UNLOCK();

    return rc;
}
    
#endif /* !SXM_USE_GEN8 */

