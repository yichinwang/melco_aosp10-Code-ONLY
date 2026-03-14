/******************************************************************************/
/*                Copyright (c) Sirius XM Satellite Radio, Inc.               */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Satellite Radio, Inc.      */
/******************************************************************************/
/*****************************************************************************//**
 * \file sxm_wbmd_cat.c
 * \author Victor Abreu
 * \date 11/09/2015
 *
 * Implementation of the SiriusXM SDK for Wide Band Metadata Category tables. 
 ********************************************************************************/
#include <sxm_build.h>

#if SXM_USE_WBMD
#define DEBUG_TAG "wbmd_cat"
#include "sxm_wbmd_cat_internal.h"

/*
 * A pointer to the service structure.
 */
static WbmdCatServiceType *service;
/*
 * A mutex used to ensure serial execution of the Service commands.
 */
static SXMMutex_t apimutex = SXM_PAL_MUTEX_INITIALIZER;
/*
 * A shared mutex for Category and Channels tables extractions.
 */
extern SXMMutex_t ccmutex;

/** Forward declarations */
static INT32 wbmd_cat_save_data(SXMIOStat *pStat, void *pArg);

/*****************************************************************************//**
 *
 * \brief helper function to insert all category 
 * 
 * This function handles extraction all channels in a given category and channel map.
 *
 * \param[out] ret  channel entry in which to insert channel zero 
 *
 * \retval SXM_E_OK     Data found.
 * \retval SXM_E_FAULT  User-provided memory is NULL.

 *
 ********************************************************************************/
static INT32 wbmd_ch_insert_category_all( SXM_WBMD_CAT *ret) {
    SXMResultCode rc;

    if(ret == NULL) {
        rc = SXM_E_FAULT; 
    }else {
        /* insert channel zero information */
        memset(ret,0,sizeof(SXM_WBMD_CAT));
        strcpy(ret->catName, "All Channels");
        ret->catId = SXM_WBMD_CAT_ALL_NUM;
        (void)wbmd_ch_get_all_sid(&(ret->sidNum), ret->sidList, ARRAY_SIZE(ret->sidList));
        ret->valid = ((1<<SXM_CAT_SCAT_ID_VALID) | (1<<SXM_CAT_SCAT_NAME_VALID) | (1<<SXM_CAT_SCAT_LIST_ORDER_VALID));
        ret->entryValid = SXM_WBMD_CAT_VALID;

        if(ret->sidNum == 0) {
            rc = SXM_E_NOENT;
        } else {
            rc = SXM_E_OK;
        }
    }

    return rc; 
}

/*******************************************************************************//**
 *
 * \brief a helper function to get super category object
 * * 
 * \param[in] 
 *
 * \retval SXM_E_OK         get super category object completed successfully.
 * \retval SXM_E_NOENT      super category object is not available or invalid.
 *
 ********************************************************************************/
static INT32 wbmd_get_super_cat_object(UINT8 superCatId, SXM_WBMD_SUPERCAT *ret) {

    UINT8 catId, catIndex, catNum, superCatIdx = (UINT8)(superCatId - 1);
    INT32 rc = SXM_E_OK;

     /* for safety, lets intialize the vaid flag and 
     number of categories in this super category */
     ret->entryValid = SXM_WBMD_CAT_NOT_VALID;
     ret->catNum = 0;

    /* Is the super category table available ? */
    /* Is the super category available ? */
    if((catTabCurrState(service) != SXM_WBMD_TABLE_STATE_AVAIL) || 
        (service->pWbmdSuperCatTabCurr[superCatIdx].entryValid != SXM_WBMD_CAT_VALID) ||
        (superCatId != service->pWbmdSuperCatTabCurr[superCatIdx].catId)) {
            /* no entry */
            DEBUG_API("Super Category is not available");
            rc = SXM_E_NOENT;
    } else {
        /* echo back the super category ID, get the super category name, and super
        category description */
        ret->entryValid = SXM_WBMD_CAT_VALID;
        ret->valid = service->pWbmdSuperCatTabCurr[superCatIdx].valid;
        ret->superCatId = service->pWbmdSuperCatTabCurr[superCatIdx].catId;
        memcpy(ret->superCatName, service->pWbmdSuperCatTabCurr[superCatIdx].catName, SXM_WBMD_SUPER_CAT_NAME_SIZE);
        memcpy(ret->superCatDesc, service->pWbmdSuperCatTabCurr[superCatIdx].catDesc, SXM_WBMD_SUPER_CAT_DESC_SIZE);
        memcpy(ret->superCatTxt1, service->pWbmdSuperCatTabCurr[superCatIdx].catTxt1, SXM_WBMD_SUPER_CAT_TXT1_SIZE);
        memcpy(ret->superCatShortName, service->pWbmdSuperCatTabCurr[superCatIdx].catShortName, SXM_WBMD_SUPER_CAT_SHORT_NAME_SIZE);
        ret->listOrder = service->pWbmdSuperCatTabCurr[superCatIdx].listOrder;

        /* Is the super category member table available ? */
        if(catMemTabCurrState(service) == SXM_WBMD_TABLE_STATE_AVAIL) {
            if ((service->pWbmdSuperCatMemTabCurr[superCatIdx].entryValid == SXM_WBMD_CAT_VALID) &&
                (superCatId == service->pWbmdSuperCatMemTabCurr[superCatIdx].superCatId)) {

                /* get the number of categories which belongs to this super category */
                catNum = service->pWbmdSuperCatMemTabCurr[superCatIdx].catNum;

                /* range check category number */
                if (catNum > SXM_WBMD_CAT_MAX_NUM)
                    catNum = SXM_WBMD_CAT_MAX_NUM;

                /* super category member table is available */
                /* lets get the category that belongs to this super category */
                for (catIndex = 0; catIndex < catNum; catIndex++) {

                    /* get the category ID */
                    catId = service->pWbmdSuperCatMemTabCurr[superCatIdx].catIdList[catIndex];

                    /* range check on category ID */
                    /* get the category name */
                    /* range check on category identifier */
                    if ((catId > 0) && (catId <= SXM_WBMD_CAT_MAX_NUM)) {

                        /* get category ID */
                        ret->catList[ret->catNum].catId = catId;

                        /* Is the category name available ? */
                        if (service->pWbmdCatTabCurr[catId - 1].entryValid == SXM_WBMD_CAT_VALID) {
                            /* get the category name */
                            memcpy(ret->catList[ret->catNum].catName,
                                service->pWbmdCatTabCurr[catId - 1].catName,
                                SXM_WBMD_CAT_NAME_SIZE);

                            /* get the category name short */
                            memcpy(ret->catList[ret->catNum].catTxt1,
                                service->pWbmdCatTabCurr[catId - 1].catTxt1,
                                SXM_WBMD_CAT_TXT1_SIZE);

                            /* get the category list order */
                            ret->catList[ret->catNum].listOrder = service->pWbmdCatTabCurr[catId - 1].listOrder;
                        } else {
                            /* currently do not have this category name */
                            memset(ret->catList[ret->catNum].catName, 0, SXM_WBMD_CAT_NAME_SIZE);
                            memset(ret->catList[ret->catNum].catTxt1, 0, SXM_WBMD_CAT_TXT1_SIZE);
                        }
                        /* Got one, add to total */
                        ret->catNum++;
                    }
                }
            } else {
                DEBUG_API("Super Category is empty");
                ret->entryValid = SXM_WBMD_CAT_NOT_VALID;
                rc = SXM_E_NOENT;
            }
        }
    }

    return rc; 
}


/*******************************************************************************//**
 *
 * \brief a helper function to get category object
 * * 
 * \param[in] 
 *
 * \retval SXM_E_OK         get super category object completed successfully.
 *
 ********************************************************************************/
static INT32 wbmd_get_cat_object(UINT8 catId, UINT16 max_sid, SXM_WBMD_CAT *ret) {

    UINT16 sidIndex,sidNum, sid, catIdx = (UINT16)(catId - 1);
    INT32 rc = SXM_E_OK;

     /* for safety, lets intialize the vaid flag and 
     number of categories in this super category */
     ret->entryValid = SXM_WBMD_CAT_NOT_VALID;
     ret->sidNum = 0;

    /* Is the super category table available ? */
    /* Is the super category available ? */
    if ((catTabCurrState(service) != SXM_WBMD_TABLE_STATE_AVAIL) ||
    (service->pWbmdCatTabCurr[catIdx].entryValid != SXM_WBMD_CAT_VALID) ||
    (catId != service->pWbmdCatTabCurr[catIdx].catId)) {
        /* no entry */
        rc = SXM_E_NOENT;
    }
    else {
        /* echo back the category ID, get thecategory name, and category description */
        ret->entryValid = SXM_WBMD_CAT_VALID;
        ret->valid = service->pWbmdCatTabCurr[catIdx].valid;
        ret->catId = service->pWbmdCatTabCurr[catIdx].catId;
        memcpy(ret->catName, service->pWbmdCatTabCurr[catIdx].catName, SXM_WBMD_CAT_NAME_SIZE);
        memcpy(ret->catDesc, service->pWbmdCatTabCurr[catIdx].catDesc, SXM_WBMD_CAT_DESC_SIZE);
        memcpy(ret->catTxt1, service->pWbmdCatTabCurr[catIdx].catTxt1, SXM_WBMD_CAT_TXT1_SIZE);
        memcpy(ret->catShortName, service->pWbmdCatTabCurr[catIdx].catShortName, SXM_WBMD_CAT_SHORT_NAME_SIZE);
        ret->listOrder = service->pWbmdCatTabCurr[catIdx].listOrder;

        /* Is the category member table available ? */
        if ((catMemTabCurrState(service) == SXM_WBMD_TABLE_STATE_AVAIL) &&
            (service->pWbmdCatMemTabCurr[catIdx].entryValid == SXM_WBMD_CAT_VALID) &&
            (catId == service->pWbmdCatMemTabCurr[catIdx].catId)) {

            /* get the number of channel number which belongs to this category */
            sidNum = service->pWbmdCatMemTabCurr[catIdx].sidNum;

            /* range check channel number */
            if (sidNum >= SXM_WBMD_CAT_SID_MAX_NUM)
                sidNum = SXM_WBMD_CAT_SID_MAX_NUM;

            /* category member table is available */
            /* lets get the channels that belongs to this super category */
            for (sidIndex = 0; sidIndex < sidNum; sidIndex++) {

                /* get the sid */
                sid = service->pWbmdCatMemTabCurr[catIdx].sidList[sidIndex];

                /* range check on sid */
                /* checking the sat range and IP range */
#if SXM_USE_WBMD_EXT_IP
                if((sid <= SXI_SP_MAX_SID) || ((sid > SXI_SP_MAX_EXT_SAT_SIDS) && (sid <= max_sid))) {
#else
                if(sid <= max_sid) {
#endif
                    
                    /* get category ID */
                    ret->sidList[ret->sidNum].sid = sid;

                    /* Got one, add to total */
                    ret->sidNum++;
                }
            }
        }
    }

    return rc;

}

/*******************************************************************************//**
 *
 * \brief a helper function to determine if a sid belongs to a category
 * *
 * \param[in] catId     Category Id for which check is being made.
 *
 * \param[in] sid       Service Id for which check is being made.
 *
 * \retval SXM_E_OK      SID is in the category
 * \retval SXM_E_STATE   Service is not running
 * \retval SXM_E_NOENT   No entry found
 * \retval SXM_E_INVAL   Invalid category/service Id
 *
 ********************************************************************************/
INT32 wbmd_cat_sid_in_cat(UINT8 catId, UINT16 sid, UINT16 max_sid) {

    UINT16 sidIndex;
    SXM_WBMD_CAT allCat;
    INT32 rc = SXM_E_NOENT;

    if (service == NULL) {
        rc = SXM_E_STATE;
        
#if SXM_USE_WBMD_EXT_IP
    } else if(!((sid <= SXI_SP_MAX_SID) || ((sid > SXI_SP_MAX_EXT_SAT_SIDS) && (sid <= max_sid)))) {
#else
    } else if(sid > max_sid) {
#endif

        /* invalid sid */
        rc = SXM_E_INVAL;

    /* Is it the all category ? */
    } else if (catId == SXM_WBMD_CAT_ALL_NUM) {

            rc = SXM_E_NOENT;
            /* get sid list for the all category */
            memset(&allCat, 0, sizeof(SXM_WBMD_CAT));
            (void)wbmd_ch_get_all_sid(&(allCat.sidNum), allCat.sidList, ARRAY_SIZE(allCat.sidList));

            /* Is the sid in the all category ? */
            for (sidIndex = 0; sidIndex < allCat.sidNum; sidIndex++) {
                if (allCat.sidList[sidIndex].sid == sid) {
                    rc = SXM_E_OK;
                    break;
                }
            }

    } else if ((catId == 0) || (catId > SXM_WBMD_CAT_MAX_NUM)) {
            /* category ID is out of range */
            rc = SXM_E_INVAL;

    /* Is the category table available ? */
    /* Is the category available ? */
    } else if ((catTabCurrState(service) != SXM_WBMD_TABLE_STATE_AVAIL) ||
        (service->pWbmdCatTabCurr[catId - 1].entryValid != SXM_WBMD_CAT_VALID) ||
        (catId != service->pWbmdCatTabCurr[catId - 1].catId)) {
        /* no entry */
        rc = SXM_E_NOENT;

    /* Is the category member table available ? */
    } else if ((catMemTabCurrState(service) != SXM_WBMD_TABLE_STATE_AVAIL) ||
        (service->pWbmdCatMemTabCurr[catId - 1].entryValid != SXM_WBMD_CAT_VALID) ||
        (catId != service->pWbmdCatMemTabCurr[catId - 1].catId)) {
        /* no entry */
        rc = SXM_E_NOENT;

    } else {

        /* category member table is available */
        /* lets get the channels that belongs to this category  */
        for (sidIndex = 0; sidIndex < service->pWbmdCatMemTabCurr[catId - 1].sidNum; sidIndex++) {

            /* Is the sid in the category ? */
            if(service->pWbmdCatMemTabCurr[catId - 1].sidList[sidIndex] == sid) {
                rc = SXM_E_OK;
                break;
            }
        }
    }

    return rc;

}

/*******************************************************************************//**
 *
 * \brief a helper function to determine if the cat tables are available 
 * *
 * \param[in]
 *
 * \retval SXM_E_OK         cat table available 
 *
 ********************************************************************************/
INT32 wbmd_cat_table_avail(UINT8 catId) {

    INT32 rc;
 
    if (service == NULL) {
        rc = SXM_E_STATE;
    }
    else if (catId == SXM_WBMD_CAT_ALL_NUM) {
     
         /* all the category is always available */
         rc = SXM_E_OK;
         
    }
    else {
     
         if((catId == 0) || (catId > SXM_WBMD_CAT_MAX_NUM)) {
            /* category ID is out of range */
            rc = SXM_E_INVAL;
        /* Is the super category table available ? */
        /* Is the super category available ? */
        } else if ((catTabCurrState(service) != SXM_WBMD_TABLE_STATE_AVAIL) ||
            (service->pWbmdCatTabCurr[catId - 1].entryValid != SXM_WBMD_CAT_VALID) ||
            (catId != service->pWbmdCatTabCurr[catId - 1].catId)) {
            /* no entry */
            rc = SXM_E_NOENT;
        /* Is the category member table available ? */
        } else if ((catMemTabCurrState(service) != SXM_WBMD_TABLE_STATE_AVAIL) ||
            (service->pWbmdCatMemTabCurr[catId - 1].entryValid != SXM_WBMD_CAT_VALID) ||
            (catId != service->pWbmdCatMemTabCurr[catId - 1].catId)) {
            /* no entry */
            rc = SXM_E_NOENT;
        } else {
            /* category table is available */
            rc = SXM_E_OK; 
        }

    }
 

    return rc;
}


/*****************************************************************************//**
 *
 * \brief Gets the WBMD category object for a given category ID (SATELLITE ONLY) 
 * 
 * This function passes 
 * 
 * \param[out] ret   
 *
 * \retval SXM_E_OK     Operation completed successfully.
 * \retval SXM_E_STATE   service is not running.
 * \retval SXM_E_FAULT  NULL parameter passed to the function.
 *
 ********************************************************************************/
INT32 sxm_wbmd_cat_extract_sat(UINT8 catId, SXM_WBMD_CAT *ret){

    INT32 rc = SXM_E_OK;

    /* safety/robustness initialization */
    if(ret != NULL) {
        ret->entryValid = SXM_WBMD_CAT_NOT_VALID;
        ret->sidNum = 0;
    }

    /* Is the service running ? */
    if(service == NULL) {
         /* service not running */
         rc = SXM_E_STATE;

    /* Is the output or return pointer non-NULL */
    } else if (ret == NULL) {
         /* no where to put the requested information */
         rc = SXM_E_FAULT;
         
    }     
    /* category ID range check */
     else if((catId == 0) || ((catId != SXM_WBMD_CAT_ALL_NUM) && (catId > SXM_WBMD_CAT_MAX_NUM))) {
        /* category ID is out of range */
        rc = SXM_E_INVAL;

    } else {

        if(catId == SXM_WBMD_CAT_ALL_NUM) {

            /* insert category zero */
            rc = wbmd_ch_insert_category_all(ret);

        } else {
        
            /* protect shared memory */
            LOCK(service->service_mutex);
            
            /* get the category object */
            rc = wbmd_get_cat_object(catId,SXI_SP_MAX_SID,ret);

            /* protect shared memory */
            UNLOCK(service->service_mutex);
        }
    }

    return rc; 
}

/*****************************************************************************//**
 *
 * \brief Gets all the categories (SATELLITE ONLY)
 * 
 * This function passes 
 * 
 * \param[out] ret   
 *
 * \retval SXM_E_OK     Operation completed successfully.
 * \retval SXM_E_STATE   service is not running.\
 * \retval SXM_E_FAULT  NULL parameter passed to the function.
 *
 ********************************************************************************/
INT32 sxm_wbmd_cat_all_extract_sat(SXM_WBMD_ALL_CAT *ret){

    UINT8 catId;
    INT32 rc = SXM_E_OK;

    /* safety/robustness initialization */
    if(ret != NULL) {
        ret->catNum = 0;
    }
     /* Is the service running ? */
     if(service == NULL) {
         /* service not running */
         rc = SXM_E_STATE;

     /* Is the output or return pointer non-NULL */
     } else if (ret == NULL) {
         /* no where to put the requested information */
         rc = SXM_E_FAULT;
    
     } else {

        /* protect shared memory */
         LOCK(service->service_mutex); 

         /* Is the category table available ? */
         if(catTabCurrState(service) == SXM_WBMD_TABLE_STATE_AVAIL){

            /* lets try to get the categories */
            for(catId = 1; catId <= SXM_WBMD_CAT_MAX_NUM; catId++) {
                
                /* get the category object */

                if(wbmd_get_cat_object(catId,SXI_SP_MAX_SID,&ret->cat[ret->catNum]) == SXM_E_OK) {
                    
                    /* found one vaild super category */
                    ret->catNum++;
                }
            }
       }
         
       /* protect shared memory */
       UNLOCK(service->service_mutex);
        
        /* Was there at each one super category found ? */
        if( ret->catNum == 0) {
            /* no categories found */
            rc = SXM_E_NOENT;
        }
    }

    return rc;
}

/*******************************************************************************//**
 *
 * \brief a helper function to prevent switching out the table in the middle of extraction 
 * *
 * \param[in]
 *
 * \retval SXM_E_OK         cat table available 
 *
 ********************************************************************************/
INT32 wbmd_cat_table_begin(void) {

    INT32 rc = SXM_E_OK;

    LOCK(apimutex);

    /* ignore command if service is not running */
    if (service == NULL) {
        rc = (INT32)SXM_E_STATE;
    }
    else {
        LOCK(service->service_mutex);
    }

    return rc;
}

/*******************************************************************************//**
 *
 * \brief a helper function to prevent switching out the table in the middle of extraction 
 * *
 * \param[in]
 *
 * \retval SXM_E_OK         cat table available 
 *
 ********************************************************************************/
INT32 wbmd_cat_table_end(void) {

    INT32 rc = SXM_E_OK;

    /* ignore command if service is not running */
    if (service == NULL) {
        rc = (INT32)SXM_E_STATE;
    }
    else {
        UNLOCK(service->service_mutex);
    }

    UNLOCK(apimutex);

    return rc;
}

/*******************************************************************************//**
 *
 * \brief Starts the SXM WBMD category subservice
 *
 * First it checks to see if the subservice has already started. If not then it
 * initializes information about the WBMD category subservice.
 * 
 * \param[in] callback      A callback function defined by the OEM developer to be called
 *                          when the service needs to report some information after a successful start.
 * \param[in] debugLevel    Set the service debug level. This should be set to 0 for release code.
 *
 * \retval SXM_E_OK         Start completed successfully.
 * \retval SXM_E_STATE      Service is already running
 * \retval SXM_E_FAULT      Service pointer is NULL.
 * \retval SXM_E_NOMEM      Memory could not be allocated for the service.
 * \retval SXM_E_RESOURCE   Resource unavailable.
 *
 ********************************************************************************/
INT32 sxm_wbmd_cat_start(SXMWBMDServiceCallback callback, int debugLevel) {
    INT32 mutexInitialized = 0;
    INT32 rc = SXM_E_OK;

    LOCK(apimutex);

    ENTER_START_API(debugLevel, "callback: %p, debugLevel: %d", callback, debugLevel);

    do {
        
        /* service needs to be in stopped state to start it */
        if  (service != NULL) {
            ERROR_API("Service already started");
            rc = SXM_E_STATE;
            break;
        }

       /* allocate memory for WBMD category table service */
        service = (WbmdCatServiceType *)sxe_calloc(1, sizeof(WbmdCatServiceType));
        if (service == NULL) {
            ERROR_API("WbmdCatServiceType allocation failed");
            rc = SXM_E_NOMEM;
            break;
        }

        /* service mutex is used when accessing shared critical area
        between processing AU and high level APIs */
        if (sxm_mutex_init(&service->service_mutex, SXM_MUTEX_TYPE_REGULAR) != SXM_EPAL_OK){
            ERROR_API("Mutex init failed");
            rc = SXM_E_RESOURCE;
            break;
        }
        mutexInitialized++; 

        /* set the debug level */
        service->ds.debug_level = (uint)debugLevel;

        /* save the callback */
        service->ds.callback = callback;

        /* I/O Manager reg info */
        service->ds.iom.pFunc = &wbmd_cat_save_data;
        service->ds.iom.pArg = service;
        service->ds.iom.tQuota = sizeof(WbmdCatCycleData);
        service->ds.iom.psTag = DEBUG_TAG;

        /* register the auto-save callback */
        rc = sxm_iomanager_reg(&service->ds.iom);
        if (rc != SXM_E_OK) {
            ERROR_API("IO Manager registration failed (rc=%d)", rc);
            break;
        }

        /* internal startup items are handled here */
        rc = sxm_wbmd_cat_protocol_start(service);
        if (rc != SXM_E_OK) {
            ERROR_API("Protocol start failed (rc=%d)", rc);
            sxm_iomanager_unreg(&service->ds.iom);
        }

    } while (0);

    /* Is there a failure ? */
    /* Is the service partially started ? */
    if (rc != SXM_E_OK){

        /* was the service memory allocated ? */
        if (service != NULL) {
            /* was the service mutex  initialized ? */
            if(mutexInitialized) {
                sxm_mutex_destroy(&service->service_mutex);
            }
            sxe_free(service);
            service = NULL;
        }
        ERROR_API("WBMD category fail to start (rc=%d)", rc);
    }

    LEAVE_START_API(debugLevel, "%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);
    return rc;
}

/*****************************************************************************//**
 *
 * \brief Stops the WBMD category subservice
 * 
 * This function stops the SXM WBMD service and cleans up memory.
 *
 ********************************************************************************/
void sxm_wbmd_cat_stop(void) {

    WbmdCatServiceType *pSvc;
    uint debugLevel;

    LOCK(apimutex);
    ENTER_API("");

    pSvc = service;
    debugLevel = DEBUG_VAR;

    /* service is no longer running */
    service = NULL;

    if (pSvc != NULL)
    {
        /* unreg auto save callback */
        sxm_iomanager_unreg(&pSvc->ds.iom);

        /* stop the category from processing AU */
        sxm_wbmd_cat_protocol_stop(pSvc);

        /* done with the mutex */
        sxm_mutex_destroy(&pSvc->service_mutex);

        /* free service memory */
        sxe_free(pSvc);
    }

    LEAVE_START_API(debugLevel, "");
    UNLOCK(apimutex);

    return;
}


/*****************************************************************************//**
 *
 * \brief Sets up a service request
 * 
 * This function sets up a callback function for the service. 
 * No user interaction is required once the service has started. The callback is 
 * defined by the developer.
 *
 * \param[in] callback      The OEM Developer provided callback function for this service.
 * \param[in] filter        filter to control the number of WBMD callbacks
 *
 * \retval SXM_E_OK     Callback set up correctly.
 * \retval SXM_E_STATE  Service is not running.
 *
 ********************************************************************************/
INT32 sxm_wbmd_cat_request(SXMWBMDRequestCallback request, UINT8 filter) {
    INT32 rc = SXM_E_OK;

    LOCK(apimutex);
    ENTER_API("request: %p, filter: %d", request, (int)filter);

    if (service == NULL) {
        rc = SXM_E_STATE;
    }
    else {
        sxm_wbmd_cat_protocol_request(request,filter);
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);
    return rc;
}

/*****************************************************************************//**
 * Notifies the listener via the request callback if it has been set
 ********************************************************************************/
void sxm_wbmd_cat_notify_current(void) {
    ENTER_API("");
    if (service != NULL) {
        sxm_wbmd_cat_protocol_notify_current();
    }
    LEAVE_API("");
    return;
}

/*****************************************************************************//**
 *
 * \brief Gets the WBMD super category object for a given super category ID
 * 
 * This function passes 
 * 
 * \param[out] ret   
 *
 * \retval SXM_E_OK     Operation completed successfully.
 * \retval SXM_E_STATE  Service not running.
 * \retval SXM_E_INVAL  Parameter out of range.
 * \retval SXM_E_FAULT  NULL parameter passed to the function.
 * \retval SXM_E_NOENT  super category object is not available.
 *
 ********************************************************************************/
SXESDK_API INT32 sxm_wbmd_super_cat_extract(UINT8 superCatId, SXM_WBMD_SUPERCAT *ret) {

    INT32 rc = SXM_E_OK;

    LOCK(apimutex);

    ENTER_API("superCatId: %d, ret: %p", (int)superCatId, ret);

    /* safety/robustness initialization */
    if(ret != NULL) {
        ret->entryValid = SXM_WBMD_CAT_NOT_VALID;
        ret->catNum = 0;
    }

    /* Is the service running ? */
    if(service == NULL) {
        /* service not running */
        rc = SXM_E_STATE;

    /* Is the output or return pointer non-NULL */
    } else if (ret == NULL) {
        /* no where to put the requested information */
        rc = SXM_E_FAULT;

    /* super category ID range check */
    } else if((superCatId == 0) || (superCatId > SXM_WBMD_SUPER_CAT_MAX_NUM)) {
        /* super category ID is out of range */
        rc = SXM_E_INVAL;

    } else {

        /* protect shared memory */
        LOCK(service->service_mutex);
        
        /* get the super category object */
        rc = wbmd_get_super_cat_object(superCatId,ret);

        /* protect shared memory */
        UNLOCK(service->service_mutex);
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));

    UNLOCK(apimutex);

    return rc; 
}

/*****************************************************************************//**
 *
 * \brief Gets all the super category 
 * 
 * This function passes 
 * 
 * \param[out] ret   
 *
 * \retval SXM_E_OK     Operation completed successfully.
 * \retval SXM_E_STATE   service is not running.
 * \retval SXM_E_FAULT  NULL parameter passed to the function.
 *
 ********************************************************************************/
SXESDK_API INT32 sxm_wbmd_super_cat_all_extract(SXM_WBMD_ALL_SUPERCAT *ret){

    UINT8 superCatId;
    INT32 rc = SXM_E_OK;

    LOCK(apimutex);

    ENTER_API("ret: %p", ret);

    /* safety/robustness initialization */
    if(ret != NULL) {
        ret->superCatNum = 0;
    }
     /* Is the service running ? */
     if(service == NULL) {
         /* service not running */
         rc = SXM_E_STATE;

     /* Is the output or return pointer non-NULL */
     } else if (ret == NULL) {
         /* no where to put the requested information */
         rc = SXM_E_FAULT;
    
     } else {

        /* protect shared memory */
         LOCK(service->service_mutex); 

         /* Is the category table available ? */
         if(catTabCurrState(service) == SXM_WBMD_TABLE_STATE_AVAIL){

            /* lets try to get the super categories */
            for(superCatId = 1; superCatId <= SXM_WBMD_SUPER_CAT_MAX_NUM; superCatId++) {
                
                /* get the super category object */
                if(wbmd_get_super_cat_object(superCatId, &ret->cat[ret->superCatNum]) == SXM_E_OK) {
                    /* found one vaild super category */
                    ret->superCatNum++;
                }
            }
       }
         
       /* protect shared memory */
       UNLOCK(service->service_mutex);
        
        /* Was there at each one super category found ? */
        if( ret->superCatNum == 0) {
            /* no super categories found */
            rc = SXM_E_NOENT;
        }
    }

     LEAVE_API("%s", sxm_sdk_format_result(rc));

    UNLOCK(apimutex);

    return rc;
}

/*****************************************************************************//**
 *
 * \brief Gets the WBMD category object for a given category ID (SAT TABLES plus IP TABLES)
 * 
 * This function passes 
 * 
 * \param[out] ret   
 *
 * \retval SXM_E_OK     Operation completed successfully.
 * \retval SXM_E_STATE   service is not running.
 * \retval SXM_E_FAULT  NULL parameter passed to the function.
 *
 ********************************************************************************/
SXESDK_API INT32 sxm_wbmd_cat_extract(UINT8 catId, SXM_WBMD_CAT *ret){

    INT32 rc = SXM_E_OK;

    LOCK(ccmutex);

    ENTER_API("catId: %d, rec: %p", (int)catId, ret);

    /* safety/robustness initialization */
    if(ret != NULL) {
        ret->entryValid = SXM_WBMD_CAT_NOT_VALID;
        ret->sidNum = 0;
    }

    /* Is the service running ? */
    if(service == NULL) {
         /* service not running */
         rc = SXM_E_STATE;

    /* Is the output or return pointer non-NULL */
    } else if (ret == NULL) {
         /* no where to put the requested information */
         rc = SXM_E_FAULT;
         
    }     
    /* category ID range check */
     else if((catId == 0) || ((catId != SXM_WBMD_CAT_ALL_NUM) && (catId > SXM_WBMD_CAT_MAX_NUM))) {
        /* category ID is out of range */
        rc = SXM_E_INVAL;

    } else {

        if(catId == SXM_WBMD_CAT_ALL_NUM) {

            /* insert category zero */
            rc = wbmd_ch_insert_category_all(ret);

        } else {
        
            /* protect shared memory */
            LOCK(service->service_mutex);
            
            /* get the category object */
            rc = wbmd_get_cat_object(catId,sxm_wbmd_get_max_sid(),ret);

            /* protect shared memory */
            UNLOCK(service->service_mutex);
        }
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));

    UNLOCK(ccmutex);

    return rc; 
}

/*****************************************************************************//**
 *
 * \brief Gets all the categories (SAT TABLES plus IP TABLES)
 * 
 * This function passes 
 * 
 * \param[out] ret   
 *
 * \retval SXM_E_OK     Operation completed successfully.
 * \retval SXM_E_STATE   service is not running.\
 * \retval SXM_E_FAULT  NULL parameter passed to the function.
 *
 ********************************************************************************/
SXESDK_API INT32 sxm_wbmd_cat_all_extract(SXM_WBMD_ALL_CAT *ret){

    UINT8 catId;
    INT32 rc = SXM_E_OK;

    LOCK(ccmutex);

    ENTER_API("ret: %p", ret);

    /* safety/robustness initialization */
    if(ret != NULL) {
        ret->catNum = 0;
    }
     /* Is the service running ? */
     if(service == NULL) {
         /* service not running */
         rc = SXM_E_STATE;

     /* Is the output or return pointer non-NULL */
     } else if (ret == NULL) {
         /* no where to put the requested information */
         rc = SXM_E_FAULT;
    
     } else {

        /* protect shared memory */
         LOCK(service->service_mutex); 

         /* Is the category table available ? */
         if(catTabCurrState(service) == SXM_WBMD_TABLE_STATE_AVAIL){

            /* lets try to get the categories */
            for(catId = 1; catId <= SXM_WBMD_CAT_MAX_NUM; catId++) {              
                /* get the category object */
                if(wbmd_get_cat_object(catId,sxm_wbmd_get_max_sid(),&ret->cat[ret->catNum]) == SXM_E_OK) {
                    /* found one vaild super category */
                    ret->catNum++;
                }
            }
       }
         
       /* protect shared memory */
       UNLOCK(service->service_mutex);
        
        /* Was there at each one super category found ? */
        if( ret->catNum == 0) {
            /* no categories found */
            rc = SXM_E_NOENT;
        }
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));

    UNLOCK(ccmutex);

    return rc;
}


/*****************************************************************************//**
 *
 * \brief Gets the super category ID for a given category 
 * 
 * This function passes in the category ID and returns the super category ID it is found in 
 * 
 * \param[out] ret    a list of super categories in which the category belongs to 
 *
 * \retval SXM_E_OK     Operation completed successfully.
 * \retval SXM_E_STATE   service is not running.
 * \retval SXM_E_FAULT  NULL parameter passed to the function.
 * \retval SXM_E_NOENT  no entry found 
 * .\retval SXM_E_INVAL  invalid category id 
 *
 ********************************************************************************/
SXESDK_API INT32 sxm_wbmd_cat_get_supercat_id_extract(UINT8 catId, SXM_WBMD_SUPERCATID_LIST *ret) {

    UINT8 superCatIdx, catIndex;
    INT32 rc;
    
    LOCK(apimutex);

     ENTER_API("catId: %d, ret: %p", (int)catId, ret);

    /* Initialize the number of super category ID found with the given category */
    if(ret != NULL) 
        ret->superCatNum = 0;

    /* Is the service running ? */
    if(service == NULL) {
        /* service not running */
        rc = SXM_E_STATE;
    }
    /* Is the output or return pointer non-NULL */
    else if (ret == NULL) {
        /* no where to put the requested information */
        rc = SXM_E_FAULT;
    } 
    /* category ID range check */
     else if((catId == 0) || ((catId != SXM_WBMD_CAT_ALL_NUM) && (catId > SXM_WBMD_CAT_MAX_NUM))) {
        /* category ID is out of range */
        rc = SXM_E_INVAL;
    }
    else {

         /* protect shared memory */
         LOCK(service->service_mutex); 

         /* Is the tables availiable ? */
         if((catMemTabCurrState(service) == SXM_WBMD_TABLE_STATE_AVAIL) && (catTabCurrState(service) == SXM_WBMD_TABLE_STATE_AVAIL)) {

            /* search all the super category table which contains the given category ID */
            for(superCatIdx = 0; superCatIdx < SXM_WBMD_SUPER_CAT_MAX_NUM; superCatIdx++) {

                /*Is the category member table valid ? */
                if((service->pWbmdSuperCatMemTabCurr[superCatIdx].entryValid == SXM_WBMD_CAT_VALID) &&
                   ((superCatIdx + 1) == service->pWbmdSuperCatMemTabCurr[superCatIdx].superCatId)) {

                    /* Is the super category table available ? */
                    if((service->pWbmdSuperCatTabCurr[superCatIdx].entryValid == SXM_WBMD_CAT_VALID) &&
                       ((superCatIdx + 1) == service->pWbmdSuperCatTabCurr[superCatIdx].catId)) {

                       if(catId == SXM_WBMD_CAT_ALL_NUM) {
                        
                           /* if all category, then report back all super categories */
                           ret->superCatId[ret->superCatNum] = (UINT8)(superCatIdx + 1);
                           ret->superCatNum = (UINT8)(ret->superCatNum + 1);
                           
                        }
                        else {
                            
                            /* lets get the channels that belongs to this  category  */
                            for (catIndex = 0; catIndex < service->pWbmdSuperCatMemTabCurr[superCatIdx].catNum; catIndex++) {

                                /* get category ID */
                                if(catId == service->pWbmdSuperCatMemTabCurr[superCatIdx].catIdList[catIndex]) {
                                    /* category ID in super category list  */
                                    ret->superCatId[ret->superCatNum] = (UINT8)(superCatIdx + 1);
                                    ret->superCatNum = (UINT8)(ret->superCatNum + 1);
                                    break;
                                    
                                }
                            }
                        }
                    }
                }
            }
         }
         
         /* protect shared memory */
         UNLOCK(service->service_mutex); 

        /* Is there at least one super category ID on the list ? */
        if(ret->superCatNum > 0 )
            rc = SXM_E_OK;
        else 
            rc = SXM_E_NOENT;
        
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    
     UNLOCK(apimutex);

    return rc; 

}


/*****************************************************************************//**
 *
 * \brief This function searches the category member table and determine if the sid is in the category
 * 
 * This function passes in the category ID and sid, then returns SXM_E_OK if the cat is in the category
 * 
 *
 * \retval SXM_E_OK     sid is in the category
 * \retval SXM_E_STATE  service is not running.
 * \retval SXM_E_NOENT  no entry found 
 * .\retval SXM_E_INVAL invalid category id 
 *
 ********************************************************************************/
SXESDK_API INT32 sxm_wbmd_cat_is_sid_in_cat_extract(UINT8 catId, UINT16 sid) {

    INT32 rc;

    LOCK(ccmutex);

    ENTER_API("catId: %d, sid: %u", (int)catId, sid);

    rc = wbmd_cat_sid_in_cat(catId,sid,sxm_wbmd_get_max_sid());

    LEAVE_API("%s", sxm_sdk_format_result(rc));

    UNLOCK(ccmutex);

    return rc; 
}

/*****************************************************************************//**
 *
 * \brief Gets the WBMD category versions
 * 
 * This function returns the version number for the category table and 
 * category member table. 
 * 
 * \param[out] ret      category version object
 *
 * \retval SXM_E_OK     Operation completed successfully.
 * \retval SXM_E_FAULT  NULL parameter passed to the function.
 *
 ********************************************************************************/
SXESDK_API INT32 sxm_wbmd_cat_ver_extract(SXM_WBMD_VER_CAT *ret){

    INT32 rc = SXM_E_OK;

    LOCK(apimutex);

    ENTER_API("ret: %p", ret);

    /* Is the service running ? */
    if(service == NULL) {
         /* service not running */
         rc = SXM_E_STATE;
         
    /* Is the output or return pointer non-NULL */
    } else if (ret == NULL) {
         /* no where to put the requested information */
         rc = SXM_E_FAULT;
         
    } else {
    
       /* protect shared memory */
        LOCK(service->service_mutex); 

        /* get the category tables state and version numbers */
        ret->catTabState = (UINT8) catTabCurrState(service);
        ret->catTabVer = (UINT16) catTabCurrVer(service);
        ret->catMemTabState = (UINT8) catMemTabCurrState(service);
        ret->catMemTabVer = (UINT16) catMemTabCurrVer(service);

        /* protect shared memory */
        UNLOCK(service->service_mutex); 
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));

    UNLOCK(apimutex);

    return rc;
}

/*****************************************************************************//**
 * 
 * \brief Sets debugging level
 * 
 * This function can be used to aid in debugging by setting the desired debug level 
 * for the service. This will enable Trace information.
 *
 * \param[in] debugLevel    Level of debugging desired.
 *
 * \retval SXM_E_OK     The debug level has been changed.
 * \retval SXM_E_STATE  Service is not running.
 *
 ********************************************************************************/
INT32 sxm_wbmd_cat_set_debug(INT32 debugLevel) {
    INT32 rc = SXM_E_OK;

    LOCK(apimutex);

    if (service == NULL) {
        rc = SXM_E_STATE;
    }
    else {
        service->ds.debug_level = (uint)debugLevel;
        DEBUG_API("debugLevel=%d", debugLevel);
    }

    UNLOCK(apimutex);
    return rc;
}

/*****************************************************************************//**
 * 
 * \brief Gets debugging level
 * 
 * This function reports the debug level for the service, if it has been set.
 *
 * \param[out] pDebugLevel  Caller-provided pointer for the returned debug level.
 *
 * \retval SXM_E_OK     Debug Level found.
 * \retval SXM_E_STATE  Service is not running.
 * \retval SXM_E_FAULT  Caller-provided pointer is NULL.
 *
 ********************************************************************************/
INT32 sxm_wbmd_cat_get_debug(INT32 *pDebugLevel)
{
    INT32 rc = SXM_E_OK;
    LOCK(apimutex);
    ENTER_API("pDebugLevel: %p", pDebugLevel);

    if (service == NULL) {
        rc = SXM_E_STATE;
    }
    else if (pDebugLevel == NULL) {
        rc = SXM_E_FAULT;
    }
    else {
        *pDebugLevel = (INT32)service->ds.debug_level;
        DEBUG_API("debugLevel: %d", *pDebugLevel);
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);
    return rc;
}

/***************************************************************************//**
 * The routine flushes any cached cat service data required to be persisted over
 * power-cycles to the persisted file system such as non-volatile memory (NVM). 
 *
 * \param[in,out] pStat the I/O statistics to update
 * \param[in] pArg the callback argument
 *
 * \retval  SXM_E_OK     Data has been written to file system successfully.
 * \retval  SXM_E_STATE  Service data not available
 * \retval  SXM_E_PIPE   Error writing service data to file system
 *
 ********************************************************************************/
static INT32 wbmd_cat_save_data(SXMIOStat *pStat, void *pArg) {
    INT32 rc = SXM_E_STATE;
    WbmdCatServiceType *pService = (WbmdCatServiceType*)pArg;

    ENTER_DBF("pStat: %p, pArg: %p", pStat, pArg);

    /* service state check */
    if (pService != NULL)
    {
        LOCK(pService->service_mutex);
        rc = sxm_wbmd_cat_cfile_commit(pService, pStat);
        UNLOCK(pService->service_mutex);
    }

    LEAVE_DBF("%s", sxm_sdk_format_result(rc));
    return rc;
}

#endif
