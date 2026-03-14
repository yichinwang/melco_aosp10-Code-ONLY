/************************************************************************
 *
 *            SXM_APOGEE_REQUEST.C
 *            ======================
 *
 *                                 Copyright 2013 Sirius XM Radio, Inc. 
 *                                                 All Rights Reserved. 
 *               Licensed Materials - Property of Sirius XM Radio, Inc. 
 *
 *    Manage collection requests
 *
 *    All routines with 'locked' prefix must be called with colMutex
 *    held.
 *
 ************************************************************************/

#define DEBUG_TAG "apogee"

#include "sxm_apogee_internal.h"

#define DMI_ASSIGNMENT_TYPE_CI 0
#define DMI_ASSIGNMENT_TYPE_FLOW 1
#define DMI_ASSIGNMENT_TYPE_PF 2
#define DMI_ASSIGNMENT_TYPE_COUNT 3

static ApogeeService *service = NULL;

static ushort DsiAssignmentTable[DMI_ASSIGNMENT_TYPE_COUNT] = {490, 491, 491};
static ushort DmiAssigmentTable[SXM_APOGEE_MAX_TABLE_COUNT+1][DMI_ASSIGNMENT_TYPE_COUNT] =
{
    {0,     0,  0},
    
    {641,   673,    705},
    {642,   674,    706},
    {643,   675,    707},
    {644,   676,    708},
    {645,   677,    709},
    
    {646,   678,    710},
    {647,   679,    711},
    {648,   680,    712},
    {649,   681,    713},
    {650,   682,    714},
    {651,   683,    715},
    
    {652,   684,    716},
    {653,   685,    717},
    {654,   686,    718},
    {655,   687,    719},
    {656,   688,    720},
    {657,   689,    721},
    
    {658,   690,    722},
    {659,   691,    723},
    {660,   692,    724},
    {661,   693,    725},
    {662,   694,    726},
    {663,   695,    727},
    
    {664,   696,    728},
    {665,   697,    729},
    {666,   698,    730},
    {667,   699,    731},
    {668,   700,    732},
    {669,   701,    733},

    {670,   702,    734},
    {670,   702,    734},
    {670,   702,    734},
    {670,   702,    734},
    {670,   702,    734},
    {671,   703,    735},
};

//typedef int (*TRANSACTION_ITEM_HANDLER_FUNC)(TransactionItem *item);

//
//  DMI filtering
//

/*******************************************************************************
 *
 * Function    :  AddDMIFilter
 *
 * Description :  This function adds a DMI to the list of DMI's to be processed
 *             :  by the decoder.
 *
 * Parameters  :
 *          1  :  tableNumber - Indicates which Apogee service table to update.
 *          2  :  mask - Indiates which bits to set in the table (SXM_APOGEE_REQ_FLOW, 
 *             :                SXM_APOGEE_REQ_RAMPS, SXM_APOGEE_REQ_CONSTRUCTION, 
 *             :                SXM_APOGEE_REQ_INCIDENT, SXM_APOGEE_REQ_PREDICTIVE, 
 *             :                SXM_APOGEE_REQ_FORECAST).
 *          3  :  type - The data type to add (DMI_ASSIGNMENT_TYPE_FLOW, DMI_ASSIGNMENT_TYPE_CI,
 *             :         DMI_ASSIGNMENT_TYPE_PF).
 *
 * Returns     :  Nothing
 *
 * Note        :  Table Number is up to SXM_APOGEE_MAX_TABLE_COUNT. Each region has
 *             :  its own DMI assignments for different services. 
 *
 ********************************************************************************/
static SXE_INLINE void AddDMIFilter(int tableNumber, ushort mask, int type) {

    ushort oldFilter, newFilter;

    newFilter = (service->newMask.tableInfo[tableNumber]) & mask;
    oldFilter = (service->currentMask.tableInfo[tableNumber]) & mask;
    if (!oldFilter && newFilter) {
        int rc = sxm_apogee_lli_set_filter(service, DsiAssignmentTable[type],
                                           DmiAssigmentTable[tableNumber][type], 1);
        UNUSED_VAR(rc);
        DEBUG_REQ("ENABLE DMI FILTERING (TABLE: %02d, DSI: %03d, DMI: %03d) (%s)",
                  tableNumber, DsiAssignmentTable[type],
                  DmiAssigmentTable[tableNumber][type],
                  sxm_sdk_format_result(rc));
    }
}

/*******************************************************************************
 *
 * Function    :  RemoveDMIFilter
 *
 * Description :  This function removes a DMI to the list of DMI's to be processed
 *             :  by the decoder.
 *
 * Parameters  :
 *          1  :  tableNumber - Indicates which Apogee service table to update.
 *          2  :  mask - Indiates which bits to clear in the table (SXM_APOGEE_REQ_FLOW, 
 *             :                SXM_APOGEE_REQ_RAMPS, SXM_APOGEE_REQ_CONSTRUCTION, 
 *             :                SXM_APOGEE_REQ_INCIDENT, SXM_APOGEE_REQ_PREDICTIVE,
 *             :                SXM_APOGEE_REQ_FORECAST).
 *          3  :  type - The data type to remove (DMI_ASSIGNMENT_TYPE_FLOW, DMI_ASSIGNMENT_TYPE_CI,
 *             :         DMI_ASSIGNMENT_TYPE_PF).
 *
 * Returns     :  Nothing
 *
 * Note        :  
 *
 ********************************************************************************/
static SXE_INLINE void RemoveDMIFilter(int tableNumber, ushort mask, int type) {

    ushort oldFilter, newFilter;

    newFilter = (service->newMask.tableInfo[tableNumber]) & mask;
    oldFilter = (service->currentMask.tableInfo[tableNumber]) & mask;
    if(!newFilter && oldFilter) {
        int rc = sxm_apogee_lli_set_filter(service, DsiAssignmentTable[type],
                                           DmiAssigmentTable[tableNumber][type], 0);
        UNUSED_VAR(rc);
        DEBUG_REQ("DISABLE DMI FILTERING (TABLE: %02d, DSI: %03d, DMI: %03d) (%s)",
                  tableNumber, DsiAssignmentTable[type],
                  DmiAssigmentTable[tableNumber][type],
                  sxm_sdk_format_result(rc));
    }
}

/*******************************************************************************
 *
 * Function    :  expandPredictiveBits
 *
 * Description :  This function sets flags to indicate which set of Predictive 
 *             :  Flows (PF) are to be processed.
 *
 * Parameters  :
 *          1  :  types - Indicates which Predictive Flow (PF) flags to set.
 *
 * Returns     :  New flag settings 
 *             :  0 - invalid value passed in types.
 *
 * Note        :  This function is called when a Modify Request command is issued.
 *
 ********************************************************************************/
static SXE_INLINE int expandPredictiveBits(int types){
    if(types & SXM_APOGEE_REQ_P4){
        return SXM_APOGEE_REQ_FLOW | SXM_APOGEE_REQ_P4 | SXM_APOGEE_REQ_P3 | SXM_APOGEE_REQ_P2 | SXM_APOGEE_REQ_P1;
    }
    if(types & SXM_APOGEE_REQ_P3){
        return SXM_APOGEE_REQ_FLOW | SXM_APOGEE_REQ_P3 | SXM_APOGEE_REQ_P2 | SXM_APOGEE_REQ_P1;
    }
    if(types & SXM_APOGEE_REQ_P2){
        return SXM_APOGEE_REQ_FLOW | SXM_APOGEE_REQ_P2 | SXM_APOGEE_REQ_P1;
    }
    if(types & SXM_APOGEE_REQ_P1){
        return SXM_APOGEE_REQ_FLOW | SXM_APOGEE_REQ_P1;
    }
    return 0;
}

/*******************************************************************************
 *
 * Function    :  MultiAuGatherRemove
 *
 * Description :  This function removes Multi AU Gathers for a given type.
 *
 * Parameters  :
 *          1  :  table - Indicates which Apogee service table to check.
 *          2  :  carid - Indicates which service to check based on Carousel ID.
 *          3  :  bsa - Index indicating which BSA to check.
 *
 * Returns     :  Nothing
 *
 * Note        :  Multi AU Gathers are for service elements that do not fit
 *             :  in a single AU.
 *
 ********************************************************************************/
static void MultiAuGatherRemove(int table, int carid, int bsa) {
    MultiAuGather *item;
    MultiAuGather *next;
    MultiAuGather *keep = NULL;
    int drop;

    item = service->auGatherActiveRoot;
    while(item) {
        next = item->link;
        drop = (bsa == -1) ? (item->table == table) && (item->carid == carid) :
            ((item->table == table) && (item->carid == carid) && (item->bsa == bsa));
        if(drop)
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
 * Function    :  dropMultiauGathers
 *
 * Description :  This function calls MultiAuGatherRemove for any type.
 *
 * Parameters  :
 *          1  :  tableNumber - Indicates which table to remove gathers from.
 *          2  :  bsaIndex - Indicates which BSA to use.
 *          3  :  types - Indicates which types to remove.
 *
 * Returns     :  Nothing
 *
 * Note        :  
 *
 ********************************************************************************/
static SXE_INLINE void dropMultiauGathers(int tableNumber, int bsaIndex, int types){
    if (types & SXM_APOGEE_REQ_FLOW)
        MultiAuGatherRemove(tableNumber, CARID_RT_ROADS, bsaIndex);

    if (types & SXM_APOGEE_REQ_RAMPS)
        MultiAuGatherRemove(tableNumber, CARID_RT_RAMPS, bsaIndex);

    if (types & SXM_APOGEE_REQ_CONSTRUCTION)
        MultiAuGatherRemove(tableNumber, CARID_RT_CONSTRUCTION, bsaIndex);

    if (types & SXM_APOGEE_REQ_INCIDENT)
        MultiAuGatherRemove(tableNumber, CARID_RT_INCIDENT, bsaIndex);

    if (types & SXM_APOGEE_REQ_PREDICTIVE)
        MultiAuGatherRemove(tableNumber, CARID_PREDICTIVE_DATA, bsaIndex);
}

//
// Table (Dataset) level filtering
//

/*******************************************************************************
 *
 * Function    :  ApplyNewDatasetMask
 *
 * Description :  This function updates the DMI Filter list when there is a request
 *             :  to add, modify, or remove a DMI.
 *
 * Parameters  :
 *
 * Returns     :  Nothing
 *
 * Note        :  
 *
 ********************************************************************************/
static void ApplyNewDatasetMask(void) {
    int i;

    // Update dmi interest.
    for (i = 1; i <= SXM_APOGEE_MAX_TABLE_COUNT; i++) {
        AddDMIFilter(i, (SXM_APOGEE_REQ_FLOW | SXM_APOGEE_REQ_RAMPS), DMI_ASSIGNMENT_TYPE_FLOW);
        AddDMIFilter(i, (SXM_APOGEE_REQ_CONSTRUCTION | SXM_APOGEE_REQ_INCIDENT), DMI_ASSIGNMENT_TYPE_CI);
        AddDMIFilter(i, (SXM_APOGEE_REQ_FORECAST |SXM_APOGEE_REQ_PREDICTIVE), DMI_ASSIGNMENT_TYPE_PF);

        RemoveDMIFilter(i, (SXM_APOGEE_REQ_FLOW | SXM_APOGEE_REQ_RAMPS), DMI_ASSIGNMENT_TYPE_FLOW);
        RemoveDMIFilter(i, (SXM_APOGEE_REQ_CONSTRUCTION | SXM_APOGEE_REQ_INCIDENT), DMI_ASSIGNMENT_TYPE_CI);
        RemoveDMIFilter(i, (SXM_APOGEE_REQ_FORECAST |SXM_APOGEE_REQ_PREDICTIVE), DMI_ASSIGNMENT_TYPE_PF);
    }

    // Update the current data set structure.
    memcpy(&service->currentMask, &service->newMask, sizeof(DatasetMask));

    SXM_APOGEE_DREQ_DATA_SET_MASK(&service->currentMask, "Resultant Dataset Mask");
}

/*******************************************************************************
 *
 * Function    :  ServiceGetTableCollection
 *
 * Description :  This function searches the array of collection tables and 
 *             :  returns a pointer to the desired table.
 *
 * Parameters  :
 *          1  :  tableNumber - Indicates the desired collection table.
 *
 * Returns     :  Pointer to the desired table or NULL if the table cannot be found.
 *
 * Note        :  
 *
 ********************************************************************************/
static SXE_INLINE TableCollection *ServiceGetTableCollection(int tableNumber) {
    uint i;

    for (i = 0; i < ARRAY_SIZE(service->collection); i++) 
    if(service->collection[i].table == tableNumber)
        return &service->collection[i];
    return NULL;
}

//
//  saved Access Units
//

/*******************************************************************************
 *
 * Function    :  AuSaveRemove
 *
 * Description :  This function removes a saved AU from the collection table.
 *
 * Parameters  :
 *          1  :  auSave - Pointer to the saved AU to remove.
 *
 * Returns     :  Nothing
 *
 * Note        :  
 *
 ********************************************************************************/
static void AuSaveRemove(AUSave *auSave) {
    if  (auSave->dataSig) {
        sxm_mempool_free(service->linearHeap, &auSave->dataSigLoc);
        auSave->dataSig = NULL;
    }
    
    if  (auSave->packet) {
        sxm_mempool_free(service->auHeap, &auSave->packetLoc);
        auSave->packet = NULL;
    }
    
    auSave->sig = 0;
    auSave->packetLen = 0;
}

/*******************************************************************************
 *
 * Function    :  FreeCITrackingList
 *
 * Description :  This function deletes a list of Construction & Incident items from a collection.
 *
 * Parameters  :
 *          1  :  root - Pointer to the collection array for Construction or Incident data.
 *
 * Returns     :  Nothing
 *
 * Note        :  The CI tracking list holds the change markers for Construction and
 *             :  Incident messages
 *
 ********************************************************************************/
static void FreeCITrackingList(CITrackingItem **root) {
    CITrackingItem *item = *root;
    CITrackingItem *next;

    while(item) {
        next = item->link;
        item->link = service->ciTrackingRoot;
        service->ciTrackingRoot = item;
        item = next;
    }
    *root = NULL;
}

/************************************************************************
 *
 *            Transactions
 *            ============
 *
 *    Individual collection requests may not be supported becaause
 *    of resource limitations.  Rather than leave the collections in
 *    an unknown state, the SDK implements a transaction scheme to
 *    back off a failed change.
 *
 *    If the change is backed off, the steps are left in the logging
 *    area so a developer can understand what failed
 *
 ************************************************************************/

/*******************************************************************************
 *
 * Function    :  TableRemove
 *
 * Description :  
 *
 * Parameters  :
 *          1  :  tableNumber - Index for the collection table to remove.
 *
 * Returns     :  SXM_E_OK - Table removed.
 *             :  SXM_E_INVAL - Collection could not be found.
 *
 * Note        :  Delete all associated strings and Multi AU Gathers and free
 *             :  BSA data.
 *
 ********************************************************************************/
static int TableRemove(int tableNumber) {
    uint i;
    TableCollection *col = ServiceGetTableCollection(tableNumber);
    
    if (col) {
        if (col->ldbBsa) {
            sxm_mempool_free(service->linearHeap, &col->ldbBsaLoc);
            col->ldbBsa = NULL;
        }
    
        if (col->rdbBsa) {
            sxm_mempool_free(service->linearHeap, &col->rdbBsaLoc);
            col->rdbBsa = NULL;
        }
    
        for (i = 0; i < ARRAY_SIZE(col->strings); i++)
            sxm_apogee_helper_FreeStringBuff(&col->strings[i]);

        dropMultiauGathers(tableNumber, -1, SXM_APOGEE_REQ_REALTIME|SXM_APOGEE_REQ_PREDICTIVE);
    
        col->table = TABLE_INVALID_ID;
        return SXM_E_OK;
    }
    return SXM_E_INVAL;
}

/*******************************************************************************
 *
 * Function    :  TableModPrune
 *
 * Description :  This function removes a selected Table from the collection.
 *
 * Parameters  :
 *          1  :  tableNumber - Identifies the table to prune.
 *          2  :  types - Flags indicating what services are active for this item.
 *
 * Returns     :  SXM_E_OK - Table pruned.
 *             :  SXM_E_INVAL - Table could not be found.
 *
 * Note        :  Multi AU Gathers are always pruned. If this is a Construction or
 *             :  Incident type then strings must also be pruned.
 *
 ********************************************************************************/
static int TableModPrune(int tableNumber, int types) {
    TableCollection *col = ServiceGetTableCollection(tableNumber);

    if (col) {
        if (types & SXM_APOGEE_REQ_CONSTRUCTION)
            sxm_apogee_helper_FreeStringBuff(&col->strings[SBUFF_IDX_CONSTRUCTION]);

        if (types & SXM_APOGEE_REQ_INCIDENT)
            sxm_apogee_helper_FreeStringBuff(&col->strings[SBUFF_IDX_INCIDENT]);

        dropMultiauGathers(tableNumber, -1, types);
        return SXM_E_OK;
    }
    return SXM_E_INVAL;
}

/*******************************************************************************
 *
 * Function    :  TableAdd
 *
 * Description :  This function adds an item to the collection table.
 *
 * Parameters  :
 *          1  :  tableNumber - Identifies the table to add.
 *
 * Returns     :  SXM_E_OK - Table pruned.
 *             :  SXM_E_INVAL - Table could not be found.
 *             :  SXM_E_NOMEM - Memory could not be found to store the new item.
 *
 * Note        :  
 *
 ********************************************************************************/
static int TableAdd(int tableNumber) {
    int rc;
    TableCollection *col = ServiceGetTableCollection(TABLE_INVALID_ID);

    if (!col)
        return SXM_E_INVAL;

    switch (0) { default: {
        // Locations DB
        col->ldbBsa = (BSA*)sxm_mempool_alloc(service->linearHeap, LDB_BSA_BUFFER_SIZE, &col->ldbBsaLoc);
        if (!col->ldbBsa) {
            ERROR_REQ("ldbBsa alloc: tableNumber=%d size=%d", tableNumber, LDB_BSA_BUFFER_SIZE);
            rc = SXM_E_NOMEM;
            break;
        }

        rc = sxm_apogee_helper_ldbTableGetBsas(tableNumber, col->ldbBsa);
        if  (rc != SXM_E_OK)
            break;

        // SXM Ramps DB
        col->rdbBsa = (BSA*)sxm_mempool_alloc(service->linearHeap, LDB_BSA_BUFFER_SIZE, &col->rdbBsaLoc);
        if (!col->rdbBsa) {
            ERROR_REQ("rdbBsa alloc: tableNumber=%d size=%d", tableNumber, LDB_BSA_BUFFER_SIZE);
            rc = SXM_E_NOMEM;
            break;
        }

        rc = sxm_apogee_helper_rdbTableGetBsas(tableNumber, col->rdbBsa);
        if  (rc != SXM_E_OK)
            break;

        col->table = tableNumber;
        return SXM_E_OK;
    }};
    
    if (col->ldbBsa) {	
        sxm_mempool_free(service->linearHeap, &col->ldbBsaLoc);
        col->ldbBsa = NULL;
    }

    if (col->rdbBsa) {	
        sxm_mempool_free(service->linearHeap, &col->rdbBsaLoc);
        col->rdbBsa = NULL;
    }

    return rc;
}

/*******************************************************************************
 *
 * Function    :  BsaRemove
 *
 * Description :  This function removes a BSA from a collection table.
 *
 * Parameters  :
 *          1  :  bsaref Reference to the BSA to remove.
 *
 * Returns     :  SXM_E_OK - BSA removed.
 *             :  SXM_E_INVAL - BSA not found.
  *
 * Note        :  All data associated with a BSA, linears, ramps, C & I, and all
 *             :  collected AU's are removed.
 *
 ********************************************************************************/
static int BsaRemove(int bsaref) {
    int tableNumber, bsaIndex;
    uint i;
    TableCollection *col;
    BsaCollection *bsaCol;
    AUSave *auSave;
    
    tableNumber = BSAREF_TABLE(bsaref);
    bsaIndex = BSAREF_INDEX(bsaref);
    
    col = ServiceGetTableCollection(tableNumber);

    if (!col || bsaIndex >= SXM_APOGEE_MAX_TABLE_BSA_COUNT) {
        ERROR_REQ("Collection not found: tableNumber=%d bsaIndex=%d", tableNumber, bsaIndex);
        return SXM_E_INVAL;
    }
    
    //
    // First the 'static' items.
    //
    bsaCol = &(col->bsa[bsaIndex]);
    if (bsaCol->ldbLinear) {
        sxm_mempool_free(service->linearHeap, &bsaCol->linearLoc);
        bsaCol->ldbLinear = NULL;
    }
    if (bsaCol->ldbRamp) {
        sxm_mempool_free(service->linearHeap, &bsaCol->rampLoc);
        bsaCol->ldbRamp = NULL;
    }
    if (bsaCol->rdbRamp) {
        sxm_mempool_free(service->linearHeap, &bsaCol->rampSXM);
        bsaCol->rdbRamp = NULL;
    }
    
    //
    // Now broadcast items.
    //
    
    for (i = 0; i <ARRAY_SIZE(bsaCol->aus); i++) {
        auSave = &bsaCol->aus[i];
        AuSaveRemove(auSave);
    }

    dropMultiauGathers(tableNumber, bsaIndex, SXM_APOGEE_REQ_REALTIME|SXM_APOGEE_REQ_PREDICTIVE);

    for (i = 0; i < ARRAY_SIZE(bsaCol->ciTrackingRoot); i++)
        FreeCITrackingList(&bsaCol->ciTrackingRoot[i]);

    return SXM_E_OK;
}

/*******************************************************************************
 *
 * Function    :  BsaModPrune
 *
 * Description :  This function removes specified broadcast items from BSA.
 *
 * Parameters  :
 *          1  :  bsaref - Reference to the BSA to prune.
 *          2  :  types - Indicates which items in the BSA to prune.
 *
 * Returns     :  SXM_E_OK - BSA removed.
 *             :  SXM_E_INVAL - BSA not found.
 *
 * Note        :  Unlike the BsaRemove function, only need to prune broadcast items. 
 *             :  Static items are still needed since the BSA is still around.
 *
 ********************************************************************************/
static int BsaModPrune(int bsaref, int types) {
    int tableNumber, bsaIndex;
    uint i;
    TableCollection *col;
    BsaCollection *bsaCol;
    AUSave *auSave;
    
    tableNumber = BSAREF_TABLE(bsaref);
    bsaIndex = BSAREF_INDEX(bsaref);
    
    col = ServiceGetTableCollection(tableNumber);
    if (!col || bsaIndex >= SXM_APOGEE_MAX_TABLE_BSA_COUNT) {
        ERROR_REQ("Collection not found: tableNumber=%d bsaIndex=%d", tableNumber, bsaIndex);
        return SXM_E_INVAL;
    }
    
    bsaCol = &(col->bsa[bsaIndex]);
    
    //
    // We only need to prune broadcast items.  Static items are still needed since the bsa is still around.
    //
    
    for (i = 0; i < ARRAY_SIZE(bsaCol->aus); i++) {
        if (types & (1 << i)) {
            auSave = &bsaCol->aus[i];
            AuSaveRemove(auSave);
        }
    }
    
    dropMultiauGathers(tableNumber, bsaIndex, types);

    // Clean up tracking of ci messages.
    if (types & SXM_APOGEE_REQ_CONSTRUCTION)
        FreeCITrackingList(&bsaCol->ciTrackingRoot[SBUFF_IDX_CONSTRUCTION]);

    if (types & SXM_APOGEE_REQ_INCIDENT)
        FreeCITrackingList(&bsaCol->ciTrackingRoot[SBUFF_IDX_INCIDENT]);
    
    return SXM_E_OK;
}

/*******************************************************************************
 *
 * Function    :  BsaModAdd
 *
 * Description :  This function adds designated types to the BSA.
 *
 * Parameters  :
 *          1  :  bsaref - Reference to the BSA to add to.
 *          2  :  types - Indicates which items in the BSA to add.
 *
 * Returns     :  SXM_E_OK - BSA modified.
 *             :  SXM_E_INVAL - BSA not found.
 *             :  SXM_E_NOMEM - Memory could not be allocated for new items.
 *
 * Note        :  
 *
 ********************************************************************************/
static int BsaModAdd(int bsaref, int types) {
    int tableNumber, bsaIndex, sigAdd, rc;
    size_t byteCount;
    uint i;
    TableCollection *col;
    BsaCollection *bsaCol;
    
    tableNumber = BSAREF_TABLE(bsaref);
    bsaIndex = BSAREF_INDEX(bsaref);
    
    col = ServiceGetTableCollection(tableNumber);
    if (!col || bsaIndex >= SXM_APOGEE_MAX_TABLE_BSA_COUNT) {
        ERROR_REQ("Collection not found: tableNumber=%d bsaIndex=%d", tableNumber, bsaIndex);
        return SXM_E_INVAL;
    }

    switch (0) { default: {
        bsaCol = &(col->bsa[bsaIndex]);
        sigAdd = types & REQ_BSA_MOD_ADD_LINEAR_SIG_MASK;

        if (sigAdd) {
            byteCount = col->ldbBsa[bsaIndex].lcount * sizeof(bsaCol->aus[0].dataSig[0]);
            for (i = 0; i < ARRAY_SIZE(bsaCol->aus); i++)
                if (sigAdd & (1 << i)) {
                    bsaCol->aus[i].dataSig = (uint*)sxm_mempool_alloc(service->linearHeap, byteCount, &bsaCol->aus[i].dataSigLoc);
                    if (!bsaCol->aus[i].dataSig)
                        break;
                    memset(bsaCol->aus[i].dataSig, 0, byteCount);
                }
            if (i != ARRAY_SIZE(bsaCol->aus)) {
                rc = SXM_E_NOMEM;
                break;
            }
        }
        return SXM_E_OK;
    }};

    for (i = 0; i < ARRAY_SIZE(bsaCol->aus); i++)
        if (sigAdd & (1 << i))
            AuSaveRemove(&bsaCol->aus[i]);
    
    return rc;
}

/*******************************************************************************
 *
 * Function    :  BsaAdd
 *
 * Description :  This function adds an entire new BSA to the collection.
 *
 * Parameters  :
 *          1  :  bsaref - Reference to the BSA to add.
 *          2  :  types - Indicates which items are in the BSA to add.
 *
 * Returns     :  SXM_E_OK - BSA added.
 *             :  SXM_E_INVAL - BSA not found or invalid.
 *             :  SXM_E_NOMEM - Memory could not be allocated for new items.
 *
 * Note        :  
 *
 ********************************************************************************/
static int BsaAdd(int bsaref, int types) {
    int tableNumber, bsaIndex, rc, sigAdd;
    size_t byteCount;
    uint i;
    TableCollection *col;
    BsaCollection *bsaCol;
    
    tableNumber = BSAREF_TABLE(bsaref);
    bsaIndex = BSAREF_INDEX(bsaref);
    
    col = ServiceGetTableCollection(tableNumber);
    if (!col || bsaIndex >= SXM_APOGEE_MAX_TABLE_BSA_COUNT) {
        ERROR_REQ("Collection not found: tableNumber=%d bsaIndex=%d", tableNumber, bsaIndex);
        return SXM_E_INVAL;
    }
    
    switch (0) { default: {
        bsaCol = &(col->bsa[bsaIndex]);
        sigAdd = types & REQ_BSA_MOD_ADD_LINEAR_SIG_MASK;
    
        bsaCol->ldbLinear = NULL;
        bsaCol->ldbRamp = NULL;
        bsaCol->rdbRamp = NULL;
    
        // Allocate and load linear data.
        byteCount = sxm_apogee_helper_ldbLinearTypeGetRequiredBytes(col->ldbBsa[bsaIndex].lcount);
        bsaCol->ldbLinear = (Linear*)sxm_mempool_alloc(service->linearHeap, byteCount, &bsaCol->linearLoc);
        if (!bsaCol->ldbLinear) {
            ERROR_REQ("ldbLinear alloc: tableNumber=%d bsaIndex=%d size=%u", tableNumber, bsaIndex, byteCount);
            rc = SXM_E_NOMEM;
            break;
        }
    
        rc = sxm_apogee_helper_ldbBsaGetLinears(&col->ldbBsa[bsaIndex], bsaCol->ldbLinear);
        if (rc != SXM_E_OK) {
            ERROR_REQ("Failed to get linear data from locations db: tableNumber=%d bsaIndex=%d (%s)",
                      tableNumber, bsaIndex, sxm_sdk_format_result(rc));
            break;
        }
    
        // Allocate and load ramp data.
        byteCount = sxm_apogee_helper_ldbLinearTypeGetRequiredBytes(col->ldbBsa[bsaIndex].rcount);
        bsaCol->ldbRamp = (Linear*)sxm_mempool_alloc(service->linearHeap, byteCount, &bsaCol->rampLoc);
        if (!bsaCol->ldbRamp) {
            ERROR_REQ("ldbRamp alloc: tableNumber=%d bsaIndex=%d size=%u", tableNumber, bsaIndex, byteCount);
            rc = SXM_E_NOMEM;
            break;
        }
    
        rc = sxm_apogee_helper_ldbBsaGetRamps(&col->ldbBsa[bsaIndex], bsaCol->ldbRamp);
        if (rc != SXM_E_OK) {
            ERROR_REQ("Failed to get ramp data from locations db: tableNumber=%d bsaIndex=%d (%s)",
                      tableNumber, bsaIndex, sxm_sdk_format_result(rc));
            break;
        }

        // Allocate and load SXM ramp data.
        if (col->rdbBsa) {
            byteCount = sxm_apogee_helper_rdbLinearTypeGetRequiredBytes(col->rdbBsa[bsaIndex].rcount);
            bsaCol->rdbRamp = (Linear*)sxm_mempool_alloc(service->linearHeap, byteCount, &bsaCol->rampSXM);
            if (!bsaCol->rdbRamp) {
                ERROR_REQ("rdbRamp alloc: tableNumber=%d bsaIndex=%d size=%u", tableNumber, bsaIndex, byteCount);
                rc = SXM_E_NOMEM;
                break;
            }

            rc = sxm_apogee_helper_rdbBsaGetRamps(&col->rdbBsa[bsaIndex], bsaCol->rdbRamp);
            if (rc != SXM_E_OK) {
                ERROR_REQ("Failed to get ramp data from SXM ramps db: tableNumber=%d bsaIndex=%d (%s)",
                          tableNumber, bsaIndex, sxm_sdk_format_result(rc));
                break;
            }
        }

        // Allocate data for sigs.
        if (sigAdd) {
            byteCount = col->ldbBsa[bsaIndex].lcount * sizeof(bsaCol->aus[0].dataSig[0]);
            for (i = 0; i < ARRAY_SIZE(bsaCol->aus); i++) {
                if (sigAdd & (1 << i)) {
                    bsaCol->aus[i].dataSig = (uint*)sxm_mempool_alloc(service->linearHeap, byteCount, &bsaCol->aus[i].dataSigLoc);
                    if (NULL == bsaCol->aus[i].dataSig) {
                        break;
                    }
                    memset(bsaCol->aus[i].dataSig, 0, byteCount);
                }
            }
            if (i != ARRAY_SIZE(bsaCol->aus)) {
                rc = SXM_E_NOMEM;
                break;
            }
        }
    
        return SXM_E_OK;
    }};
    
    if (bsaCol->ldbLinear) {
        sxm_mempool_free(service->linearHeap, &bsaCol->linearLoc);
        bsaCol->ldbLinear = NULL;
    }

    if (bsaCol->ldbRamp) {
        sxm_mempool_free(service->linearHeap, &bsaCol->rampLoc);
        bsaCol->ldbRamp = NULL;
    }
    
    if (bsaCol->rdbRamp) {
        sxm_mempool_free(service->linearHeap, &bsaCol->rampSXM);
        bsaCol->rdbRamp = NULL;
    }

    for (i = 0; i < ARRAY_SIZE(bsaCol->aus); i++)
        if (sigAdd & (1 << i))
            AuSaveRemove(&bsaCol->aus[i]);

    return rc;
}

//
//  Move all transaction items back to the free queue
//

/*******************************************************************************
 *
 * Function    :  ClearTransaction
 *
 * Description :  This function removes a selected Transaction memory.
 *
 * Parameters  :
 *          1  :  trans - Pointer to the Transaction to clear.
 *
 * Returns     :  Nothing
 *
 * Note        :  This cleans up memory after a Transaction is complete.
 *
 ********************************************************************************/
static void ClearTransaction(RequestTransaction *trans) {
    int i;
    TransactionItem *item;
    TransactionItem *next;
    
    for (i = 0; i < REQ_TRANS_LIST_MAX; i++) {
        item = trans->root[i];
        while (item) {
            next = item->link;
            item->link = service->transRoot;
            service->transRoot = item;
            item = next;
        };
        trans->root[i] = NULL;
    }
}

//
//  build up a transaction
//

/*******************************************************************************
 *
 * Function    :  lockedMakeTransaction
 *
 * Description :  This function performs a Transaction for a new, modified or added request.
 *
 * Parameters  :
 *          1  :  trans - Pointer to the Transaction to clear.
 *
 * Returns     :  SXM_E_OK - Transaction complete.
 *             :  SXM_E_BAD_LOCS - There was a problem with the Locations database.
 *             :  SXM_E_NOMEM - Memory could not be allocated for new items.
 *
 * Note        :  
 *
 ********************************************************************************/
static int lockedMakeTransaction(RequestTransaction *trans) {
    int i,j,rc, action, list;
    ushort add, remove;
    LocationTable *table;
    TransactionItem *item;
    DatasetMask *oldMask;
    DatasetMask *newMask;

    //  clear the transaction list
    for (i = 0; i < REQ_TRANS_LIST_MAX; i++)
        trans->root[i] = NULL;

    table = (LocationTable*)sxm_tfile_root(service->dbfile);
    if  (table == NULL)
        return SXM_E_BAD_LOCS;

    oldMask = &service->currentMask;
    newMask = &service->newMask;

    rc = SXM_E_OK;
    for (i = 1; i <= SXM_APOGEE_MAX_TABLE_COUNT; i++) {
        // No interest in this table.
        if (!oldMask->tableInfo[i] && !newMask->tableInfo[i])
            continue;

        for (j = 0; j < table[i].count; j++) {
            remove = (ushort)(~newMask->map[i][j]) & oldMask->map[i][j];
            if (remove) {
                item = service->transRoot;
                if (!item) {
                    ERROR_REQ("Remove: item alloc: table=%d bsaIndex=%d", i,j);
                    rc = SXM_E_NOMEM;
                    break;
                }
                service->transRoot = item->link;

                // All fields of item get set here.
                item->bsaref = (ushort)BSAREF(i,j);
                item->flags = remove;

                if (newMask->map[i][j]) {
                    item->action = REQ_TRANS_ACTION_BSA_MOD_PRUNE;
                    item->link = trans->root[REQ_TRANS_LIST_MOD_PRUNE];
                    trans->root[REQ_TRANS_LIST_MOD_PRUNE] = item;
                } else {
                    item->action = REQ_TRANS_ACTION_BSA_REMOVE;
                    item->link = trans->root[REQ_TRANS_LIST_BSA_REMOVE];
                    trans->root[REQ_TRANS_LIST_BSA_REMOVE] = item;
                }
            }

            add = (ushort)(~oldMask->map[i][j]) & newMask->map[i][j];
            if (add) {
                if (!oldMask->map[i][j]) {
                    action = REQ_TRANS_ACTION_BSA_ADD;
                    list = REQ_TRANS_LIST_BSA_ADD;
                } else if (add & REQ_QUALIFY_BSA_MOD_ADD ) {
                    action = REQ_TRANS_ACTION_BSA_MOD_ADD;
                    list = REQ_TRANS_LIST_MOD_ADD;
                } else {
                    action = REQ_TRANS_ACTION_NONE;
                    list = REQ_TRANS_LIST_MAX;
                }

                if (action != REQ_TRANS_ACTION_NONE) {
                    item = service->transRoot;
                    if (!item) {
                        ERROR_REQ("Add: item alloc: table=%d bsaIndex=%d", i,j);
                        rc = SXM_E_NOMEM;
                    break;
                    }

                    // All fields of item get set here.
                    service->transRoot = item->link;
                    item->bsaref = (ushort)BSAREF(i,j);
                    item->action = (ushort)action;
                    item->flags = add;
                    item->link = trans->root[list];
                    trans->root[list] = item;
                }
            }
        }

        if (rc != SXM_E_OK) {
            break;
        }

        // Handle table transactions.
        add = (!oldMask->tableInfo[i] && newMask->tableInfo[i]);
        if (add) {
            item = service->transRoot;
            if (!item) {
                ERROR_REQ("add: item alloc: table=%d", i);
                rc = SXM_E_NOMEM;
                break;
            }
            service->transRoot = item->link;
            // All fields of item get set here.
            item->bsaref = (ushort)BSAREF(i,0);
            item->flags = (ushort)(~oldMask->tableInfo[i]) & newMask->tableInfo[i];
            item->action = REQ_TRANS_ACTION_TABLE_ADD;
            item->link = trans->root[REQ_TRANS_LIST_TABLE_ADD];
            trans->root[REQ_TRANS_LIST_TABLE_ADD] = item;
        }

        remove = (ushort)(~newMask->tableInfo[i]) & oldMask->tableInfo[i];
        if (remove) {
            if (!newMask->tableInfo[i]) {
                action = REQ_TRANS_ACTION_TABLE_REMOVE;
                list = REQ_TRANS_LIST_TABLE_REMOVE;
            } else if (remove & REQ_QUALIFY_TABLE_MOD_PRUNE) {
                action = REQ_TRANS_ACTION_TABLE_MOD_PRUNE;
                list = REQ_TRANS_LIST_MOD_PRUNE;
            } else {
                action = REQ_TRANS_ACTION_NONE;
                list = REQ_TRANS_LIST_MAX;
            }

            if (action != REQ_TRANS_ACTION_NONE) {
                item = service->transRoot;
                if (!item) {
                    ERROR_REQ("remove: item alloc: table=%d", i);
                    rc = SXM_E_NOMEM;
                    break;
                }
                service->transRoot = item->link;
                // All fields of item get set here.
                item->bsaref = (ushort)BSAREF(i,0);
                item->flags = remove;
                item->action = (ushort)action;
                item->link = trans->root[list];
                trans->root[list] = item;
            }
        }
    }

    if (rc != SXM_E_OK) {
        ClearTransaction(trans);
    }
    
    return rc;
}

/*******************************************************************************
 *
 * Function    :  ExecuteTransactionList
 *
 * Description :  This function will call the appropriate function to execute the 
 *             :  next item for the desired Transaction request.
 *
 * Parameters  :
 *          1  :  trans - Pointer to the Transaction to execute.
 *          2  :  index - Indicates action to perform.
 *
 * Returns     :  SXM_E_OK - Transaction completed successfully.
 *             :  SXM_E_INVAL - BSA not found.
 *             :  SXM_E_NOMEM - Memory could not be allocated for new items.
 *
 * Note        :  
 *
 ********************************************************************************/
static int ExecuteTransactionList(RequestTransaction *trans, int index) {
    TransactionItem **listRoot = &trans->root[index];
    TransactionItem **historyRoot = &trans->root[REQ_TRANS_LIST_HISTORY];
    TransactionItem *item = *listRoot;
    TransactionItem *next;
    int rc = SXM_E_OK;

    // We execute the item at the root of the list and move it to the root of the history list.

    while (item) {
        next = item->link;

        switch (item->action) {
        case REQ_TRANS_ACTION_TABLE_REMOVE:
            rc = TableRemove(BSAREF_TABLE(item->bsaref));
            break;

        case REQ_TRANS_ACTION_TABLE_MOD_PRUNE:
            rc = TableModPrune(BSAREF_TABLE(item->bsaref), item->flags);
            break;

        case REQ_TRANS_ACTION_TABLE_ADD:
            rc = TableAdd(BSAREF_TABLE(item->bsaref));
            break;

        case REQ_TRANS_ACTION_BSA_REMOVE:
            rc = BsaRemove(item->bsaref);
            break;

        case REQ_TRANS_ACTION_BSA_MOD_PRUNE:
            rc = BsaModPrune(item->bsaref, item->flags);
            break;

        case REQ_TRANS_ACTION_BSA_MOD_ADD:
            rc = BsaModAdd(item->bsaref, item->flags);
            break;

        case REQ_TRANS_ACTION_BSA_ADD:
            rc = BsaAdd(item->bsaref, item->flags);
            break;

        default:
            DEBUG_REQ("Unknown action: action=%d", item->action);
            break;
        };

        if (rc != SXM_E_OK) {
            ERROR_REQ("ExecuteItem failed "
                      "(item->action=%d item->bsaref=%d item->flags=%x) (%s)",
                      item->action, item->bsaref, item->flags, sxm_sdk_format_result(rc));
            break;
        }
    
        // Add handled item to history.
        item->link = *historyRoot;
        *historyRoot = item;
        // Remove handled item from list.
        *listRoot = next;
        // Examine the next item(same as the list root)
        item = next;
    }
    return rc;
}

/*******************************************************************************
 *
 * Function    :  lockedRevertTransaction
 *
 * Description :  This function reverts the Transaction list back to its former 
 *             :  state if an item fails to execute.
 *
 * Parameters  :
 *          1  :  trans - Pointer to the Transaction to revert.
 *
 * Returns     :  
 *
 * Note        :  We revert the transaction by doing the inverse operation on entries 
 *             :  in the history list. Processed history items are placed in the revert 
 *             :  log list. The revert log is for post analysis...
 *
 ********************************************************************************/
static int lockedRevertTransaction(RequestTransaction *trans) {
    TransactionItem **listRoot = &trans->root[REQ_TRANS_LIST_HISTORY];
    TransactionItem **historyRoot = &trans->root[REQ_TRANS_LIST_REVERTLOG];
    TransactionItem *item = *listRoot;
    TransactionItem *next;
    int rc = SXM_E_OK;;
    
    while (item) {
        next = item->link;
    
        switch (item->action) {
        case REQ_TRANS_ACTION_TABLE_REMOVE:
            rc = TableAdd(BSAREF_TABLE(item->bsaref));
            break;
        
        case REQ_TRANS_ACTION_TABLE_MOD_PRUNE:
            // No op all it does is free up string tables when there is no longer interest in CI data.
            // Broadcast allocates string tables when it needs to.
            break;
        
        case REQ_TRANS_ACTION_TABLE_ADD:
            rc = TableRemove(BSAREF_TABLE(item->bsaref));
            break;
        
        case REQ_TRANS_ACTION_BSA_REMOVE:
            rc = BsaAdd(item->bsaref, item->flags);
            break;
        
        case REQ_TRANS_ACTION_BSA_MOD_PRUNE:
            rc = BsaModAdd(item->bsaref, item->flags);
            break;
        
        case REQ_TRANS_ACTION_BSA_MOD_ADD:
            rc = BsaModPrune(item->bsaref, item->flags);
            break;
        
        case REQ_TRANS_ACTION_BSA_ADD:
            rc = BsaRemove(item->bsaref);
            break;
        
        default:
            DEBUG_REQ("Unknown action: action=%d", item->action);
            break;
        }
    
        if (rc != SXM_E_OK) {
            ERROR_REQ("Revert failed (item->action=%d item->bsaref=%d item->flags=%x) (%s)",
                      item->action, item->bsaref, item->flags, sxm_sdk_format_result(rc));
            break;
        }
    
        // Add handled item to history.
        item->link = *historyRoot;
        *historyRoot = item;
        // Remove handled item from list.
        *listRoot = next;
        // Examine the next item(same as the list root)
        item = next;
    }

    return rc;
}

/*******************************************************************************
 *
 * Function    :  lockedExecuteTransaction
 *
 * Description :  This function executes a series of operations for the given Transaction.
 *
 * Parameters  :
 *          1  :  trans - Pointer to the Transaction to execute.
 *
 * Returns     :  SXM_E_OK - Transaction completed successfully.
 *             :  SXM_E_INVAL - BSA not found.
 *             :  SXM_E_NOMEM - Memory could not be allocated for new items.
 *
 * Note        :  
 *
 ********************************************************************************/
static int lockedExecuteTransaction(RequestTransaction *trans) {
    int rc;

    //
    // Order is important.  Remove first to free up resources for the adds.  Bsas are children of tables and require table resources
    // their removal/delete order is also defined due to this.  We move items to a single history list by placing the item at the list
    // root after it is handled.  The history is logically a stack.  We process the history list from head to tail to revert.
    //
    // 1) Mod existing by prune
    // 2) Remove bsas
    // 3) Remove tables
    // 4) Mod existing by addition
    // 5) Add tables
    // 6) Add bsas

    switch (0) { default: {
        // 1) Mod existing by prune
        rc = ExecuteTransactionList(trans, REQ_TRANS_LIST_MOD_PRUNE);
        if(rc != SXM_E_OK) {
            ERROR_REQ("mod existing bsa by prune failed (%s)", sxm_sdk_format_result(rc));
            break;
        }

        // Remove bsas.
        rc = ExecuteTransactionList(trans, REQ_TRANS_LIST_BSA_REMOVE);
        if(rc != SXM_E_OK) {
            ERROR_REQ("remove bsas failed (%s)", sxm_sdk_format_result(rc));
            break;
        }
        // Remove tables.
        rc = ExecuteTransactionList(trans, REQ_TRANS_LIST_TABLE_REMOVE);
        if(rc != SXM_E_OK) {
            ERROR_REQ("remove tables failed (%s)", sxm_sdk_format_result(rc));
            break;
        }

        // Mod existing by addition
        rc = ExecuteTransactionList(trans, REQ_TRANS_LIST_MOD_ADD);
        if(rc != SXM_E_OK) {
            ERROR_REQ("mod existing bsa by addition failed (%s)", sxm_sdk_format_result(rc));
            break;
        }

        // Add tables.
        rc = ExecuteTransactionList(trans, REQ_TRANS_LIST_TABLE_ADD);
        if(rc != SXM_E_OK) {
            ERROR_REQ("add tables failed (%s)", sxm_sdk_format_result(rc));
            break;
        }

        // Add bsas.
        rc = ExecuteTransactionList(trans, REQ_TRANS_LIST_BSA_ADD);
        if(rc != SXM_E_OK) {
            ERROR_REQ("Add bsas failed (%s)", sxm_sdk_format_result(rc));
            break;
        }
    }};

    if (rc != SXM_E_OK) {
        // This leaves all the data in the log sequence.
        SXM_APOGEE_DREQ_TRANSACTION(trans, "revert trans");
        (void)lockedRevertTransaction(trans);
    }

    ClearTransaction(trans);
    SXM_APOGEE_TRANS_LIST_CHECK();
    return rc;
}

/************************************************************************
 *
 *            Local Helpers
 *            =============
 *
 ************************************************************************/

/*******************************************************************************
 *
 * Function    :  lockedGetRequestCount
 *
 * Description :  This function determines how many requests are running.
 *
 * Parameters  :
 *
 * Returns     :  count - number of current requests.
 *
 * Note        :  
 *
 ********************************************************************************/
static int lockedGetRequestCount(void) {
    uint i;
    int count = 0;

    for(i=0; i<ARRAY_SIZE(service->request); i++)
        if(service->request[i].provisioned)
            count++;
    
    return count;
}

/*******************************************************************************
 *
 * Function    :  lockedGetDatasetTableCount
 *
 * Description :  This function gets the number of available datasets in the
 *             :  DatasetMask table.
 *
 * Parameters  :
 *          1  :  mask - Pointer to table of mask settings for all BSA's.
 *
 * Returns     :  count - Number of datasets available.
 *
 * Note        :  This validates the table size for a new or modified request.
 *
 ********************************************************************************/
static int lockedGetDatasetTableCount(DatasetMask *mask) {
    int count = 0;
    int i;
    
    for (i = 1; i<=SXM_APOGEE_MAX_TABLE_COUNT; i++) {
        if (0 != mask->tableInfo[i]) {
            count++;
        }
    }

    return count;
}

/*******************************************************************************
 *
 * Function    :  lockedMakeDatasetMask
 *
 * Description :  This function creates a new Dataset Mask for the selected entry.
 *
 * Parameters  :
 *          1  :  dest - Pointer to desired entry in table of mask settings for all BSA's.
 *
 * Returns     :  Nothing
 *
 * Note        :  
 *
 ********************************************************************************/
static void lockedMakeDatasetMask(DatasetMask *dest) {
    uint i,j;
    int tableNumber;
    ushort bsaIndex;
    Request *req;

    memset(dest, 0, sizeof(DatasetMask));

    for (i = 0; i < ARRAY_SIZE(service->request); i++) {
        req = &service->request[i];
        if (req->provisioned) {
            for (j = 0; j < req->req.bsac; j++) {
                tableNumber = BSAREF_TABLE(req->req.bsaref[j]);
                bsaIndex = BSAREF_INDEX(req->req.bsaref[j]);

                dest->map[tableNumber][bsaIndex] = (ushort)(dest->map[tableNumber][bsaIndex] | req->types);
                dest->tableInfo[tableNumber] = (ushort)(dest->tableInfo[tableNumber] | req->types);
            }
        }
    }
}

/******************************************************************************
 *
 * Shared helper functions
 *
******************************************************************************/

/*******************************************************************************
 *
 * Function    :  sxm_apogee_helper_reqValidateSXMRequest
 *
 * Description :  This function validates request parameters.
 *
 * Parameters  :
 *          1  :  req - Pointer to the request to validate.
 *          2  :  types - Indicates what types are in the request (Flow, Ramps, etc.)
 *
 * Returns     :  SXM_E_OK - Request is valid.
 *             :  SXM_E_BAD_LOCS - Location database invalid or not found.
 *             :  SXM_E_INVAL - Request is invalid.
 *
 * Note        :  
 *
 ********************************************************************************/
int sxm_apogee_helper_reqValidateSXMRequest(SXMApogeeRequest *req, int *types) {
    uint i;
    int tableNumber, bsaIndex;
    LocationTable *table = (LocationTable *)sxm_tfile_root(service->dbfile);

    if  (table == NULL)
        return SXM_E_BAD_LOCS;

    // Range check types.  API requires it and the data set diff logic counts on at least one type set.
    if (types != NULL && *types == 0) {
        ERROR_REQ("No types specified");
        return SXM_E_INVAL;
    }

    // Range check the bsaref count.
    if (req->bsac > SXM_APOGEE_MAX_REQ_BSAREF_COUNT) {
        ERROR_REQ("Exceeded bsaref count: count=%d max=%d",
                  req->bsac, SXM_APOGEE_MAX_REQ_BSAREF_COUNT);
        return SXM_E_INVAL;
    }

    // Range check the the request table numbers and bsarefs.

    for (i = 0; i < req->bsac; i++) {
        tableNumber = BSAREF_TABLE(req->bsaref[i]);
        bsaIndex = BSAREF_INDEX(req->bsaref[i]);
        if (tableNumber == 0 || tableNumber > SXM_APOGEE_MAX_TABLE_COUNT) {
            ERROR_REQ("Invalid table number: index=%d tableNumber=%d max=%d",
                      i, tableNumber, SXM_APOGEE_MAX_TABLE_COUNT);
            return SXM_E_INVAL;
        }

        if (bsaIndex >= table[tableNumber].count) {
            ERROR_REQ("Invalid bsaIndex: index=%d table=%d bsaIndex=%d table->count=%d",
                      i, tableNumber, bsaIndex, table[tableNumber].count);
            return SXM_E_INVAL;
        }
    }
    return SXM_E_OK;
}

/*******************************************************************************
 *
 * Function    :  sxm_apogee_helper_FreeStringBuff
 *
 * Description :  This function frees memory used by a string.
 *
 * Parameters  :
 *          1  :  sbuff - Pointer to the string to free.
 *
 * Returns     :  Nothing.
 *
 * Note        :  
 *
 ********************************************************************************/
void sxm_apogee_helper_FreeStringBuff(StringBuff *sbuff) {
    if (sbuff->expanded) {
        sxm_mempool_free(service->auHeap, &sbuff->expandedLoc);
        sbuff->expanded = NULL;
        sbuff->expandedLen = 0;
    }
    if (sbuff->packed) {
        sxm_mempool_free(service->auHeap, &sbuff->packedLoc);
        sbuff->packed = NULL;
        sbuff->packedLen = 0;
    }
    sbuff->useCount = 0;
}

/*******************************************************************************
 *
 * Function    :  sxm_apogee_helper_locked_GetRequest
 *
 * Description :  This function finds the desired request in the service request list.
 *
 * Parameters  :
 *          1  :  handle - The request handle to locate.
 *
 * Returns     :  Address of request in the list, NULL if the request is not found.
 *
 * Note        :  
 *
 ********************************************************************************/
Request *sxm_apogee_helper_locked_GetRequest(ptr handle) {
    uint i;

    for (i = 0; i < ARRAY_SIZE(service->request); i++)
        if (&service->request[i] == handle)
            return &service->request[i];

    return NULL;
}

/******************************************************************************
 *
 * API entry point functions
 *
 ******************************************************************************/

/*******************************************************************************
 *
 * Function    :  sxm_apogee_request_add
 *
 * Description :  This function adds a new request to the collection.
 *
 * Parameters  :
 *          1  :  req - Pointer to the request to add.
 *          2  :  types - All types of SXM_APOGEE_REQ included in the request (flow, ramps, C & I, etc.)
 *          3  :  notifyCallback - Pointer to the function to use for request notifications.
 *          4  :  userData - Pointer to memory that can be used by the notifyCallback function to pass data.
 *          5  :  handle - Memory used to hold a handle that can be used to reference this request.
 *
 * Returns     :  SXM_E_OK - Request is valid.
 *             :  SXM_E_BAD_LOCS - Location database invalid or not found.
 *             :  SXM_E_INVAL - Request is invalid.
 *             :  SXM_E_ERROR - Failed to add request.
 *             :  SXM_E_NOMEM - Could not find memory for the request.
 *             :  SXM_E_BUSY - All available requests are currently in use.
 *
 * Note        :  
 *
 ********************************************************************************/
int sxm_apogee_request_add(SXMApogeeRequest *req,
               int types,
               void (*notification)(ptr, int, int, int, ptr),
               ptr userData,
               ptr *handle) {
    uint i;
    int rc, count;
    Request *newReq = NULL;
    RequestTransaction trans;

    ENTER_REQ("(req: %p, types: %x, notification: %p, userData: %p, handle: %p)",
              req, types, notification, userData, handle);

    if ((rc = sxm_apogee_helper_reqValidateSXMRequest(req, &types)) != SXM_E_OK) {
        LEAVE_REQ("%s", sxm_sdk_format_result(rc));
        return rc;
    }

    LOCK(service->colMutex);

    switch (0) { default: {
        count = lockedGetRequestCount();
        if (count >= SXM_APOGEE_MAX_REQ_COUNT) {
            WARN_REQ("Reached request limit: limit=%d", SXM_APOGEE_MAX_REQ_COUNT);
            rc = SXM_E_BUSY;
            break;
        }

        // Find a free request.
        for (i = 0; i < ARRAY_SIZE(service->request); i++)
            if (!service->request[i].provisioned)  {
                newReq = &service->request[i];
                break;
            }

        if (!newReq) {
            ERROR_REQ("Failed to find free request entry: count=%d", count);
            rc = SXM_E_NOMEM;
            break;
        }

        // Init the request.
        memset(newReq, 0, sizeof(*newReq));
        memcpy(&newReq->req, req, sizeof(SXMApogeeRequest));
        newReq->req.country_code = SXM_APOGEE_COUNTRY_CODE;
        newReq->notifyCallback = notification;
        newReq->userData = userData;
        newReq->userTypes = types;
        newReq->types = types | expandPredictiveBits(types);

        // Generate a data set map of the new collection.
        newReq->provisioned = 1;
        lockedMakeDatasetMask(&service->newMask);
        newReq->provisioned = 0;

        SXM_APOGEE_DREQ_DATA_SET_MASK(&service->currentMask, "add cur");
        SXM_APOGEE_DREQ_DATA_SET_MASK(&service->newMask, "add new");

        // Range check the new collection size in tables.
        count  = lockedGetDatasetTableCount(&service->newMask);
        if (count > SXM_APOGEE_COL_TABLE_COUNT) {
            ERROR_REQ("New request exceeds collection limit: newCount=%d max=%d",
                      count, SXM_APOGEE_COL_TABLE_COUNT);
            rc = SXM_E_NOMEM;
            break;
        }

        // Generate a set of transactions to get us where we want.
        rc = lockedMakeTransaction(&trans);
        if (rc != SXM_E_OK) {
            ERROR_REQ("Failed to make transaction (%s)", sxm_sdk_format_result(rc));
            break;
        }

        SXM_APOGEE_DREQ_TRANSACTION(&trans, "add trans");

        // Execute the transaction.
        rc = lockedExecuteTransaction(&trans);
        if(rc != SXM_E_OK) {
            LEAVE_REQ("() failed to execute transaction (%s)", sxm_sdk_format_result(rc));
            break;
        }

        // Keep the request.
        newReq->provisioned = 1;
        ApplyNewDatasetMask();

        *handle = (ptr)newReq;
        DEBUG_REQ("(OK) bsacount=%d", newReq->req.bsac);
    }};

    LEAVE_REQ("%s", sxm_sdk_format_result(rc));
    UNLOCK(service->colMutex);
    return rc;
}

/*******************************************************************************
 *
 * Function    :  sxm_apogee_request_modify
 *
 * Description :  
 *
 * Parameters  :
 *          1  :  handle - Handle for the request that is to be modified.
 *          2  :  req - Pointer to the request to modify.
 *          3  :  types - All types of SXM_APOGEE_REQ included in the request (flow, ramps, C & I, etc.)
 *
 * Returns     :  SXM_E_OK - Request modified successfully.
 *             :  SXM_E_BAD_LOCS - Location database invalid or not found.
 *             :  SXM_E_INVAL - Request is invalid.
 *             :  SXM_E_ERROR - Failed to add request.
 *             :  SXM_E_NOMEM - Could not find memory for the request.
 *             :  SXM_E_BUSY - All available requests are currently in use.
 *             :  SXM_E_STATE - The selected request has not been provisioned.
 *
 * Note        :  
 *
 ********************************************************************************/
int sxm_apogee_request_modify(ptr handle, SXMApogeeRequest *req, int types) {
    uint i;
    int rc, count, expTypes;
    Request *modReq;
    Request *trialReq;
    RequestTransaction trans;

    rc = sxm_apogee_helper_reqValidateSXMRequest(req, &types);
    if (rc != SXM_E_OK) {
        ERROR_REQ("Invalid request: handle=0x%x (%s)",
                  handle, sxm_sdk_format_result(rc));
        LEAVE_REQ("%s", sxm_sdk_format_result(rc));
        return rc;
    }

    LOCK(service->colMutex);

    switch (0) { default: {
        if ((modReq = sxm_apogee_helper_locked_GetRequest(handle)) == NULL) {
            ERROR_REQ("Unable to find request: handle=0x%x", handle);
            rc = SXM_E_INVAL;
            break;
        }

        if (!modReq->provisioned) {
            ERROR_REQ("Request not provisioned: handle=0x%x", handle);
            rc = SXM_E_STATE;
            break;
        }

        if (APOGEE_REQUEST_IN_USE == modReq->inuse) {
            ERROR_REQ("Request inuse: handle=0x%x", handle);
            rc = SXM_E_BUSY;
            break;
        }

        // Get a trial request.  There should always be one since we allocated an extra one.
        for (i = 0, trialReq = NULL; i < ARRAY_SIZE(service->request); i++)
            if (!service->request[i].provisioned) {
                trialReq = &service->request[i];
                break;
            }

        if (!trialReq) {
            ERROR_REQ("Failed to find free request: handle=0x%x", handle);
            rc = SXM_E_NOMEM;
            break;
        }

        expTypes = types | expandPredictiveBits(types);

        // Init the trial request.
        memset(trialReq, 0, sizeof(*trialReq));
        memcpy(&trialReq->req, req, sizeof(SXMApogeeRequest));
        trialReq->userTypes = types;
        trialReq->types = expTypes;

        // Generate a data set map of the new collection.  Swap in the trial - make data set mask - put back original.
        modReq->provisioned = 0;
        trialReq->provisioned = 1;
        lockedMakeDatasetMask(&service->newMask);
        trialReq->provisioned = 0;
        modReq->provisioned = 1;

        SXM_APOGEE_DREQ_DATA_SET_MASK(&service->currentMask, "modify cur");
        SXM_APOGEE_DREQ_DATA_SET_MASK(&service->newMask, "modify new");

        // Range check the new collection size in tables.
        count = lockedGetDatasetTableCount(&service->newMask);
        if (count > SXM_APOGEE_COL_TABLE_COUNT) {
            ERROR_REQ("New request exceeds collection limit:"
                      " handle=0x%x newCount=%d max=%d",
                      handle, count, SXM_APOGEE_COL_TABLE_COUNT);
            rc = SXM_E_NOMEM;
            break;
        }

        // Generate a set of transactions to get us where we want.
        rc = lockedMakeTransaction(&trans);
        if (rc != SXM_E_OK) {
            ERROR_REQ("Failed to make transaction: handle=0x%x (%s)",
                      handle, sxm_sdk_format_result(rc));
            break;
        }

        SXM_APOGEE_DREQ_TRANSACTION(&trans, "modify trans");

        // Execute the transaction.
        rc = lockedExecuteTransaction(&trans);
        if (rc != SXM_E_OK) {
            ERROR_REQ("Failed to execute transaction: handle=0x%x (%s)",
                      handle, sxm_sdk_format_result(rc));
            break;
        }

        // Mod the request.
        memcpy(&modReq->req, req, sizeof(SXMApogeeRequest));
        modReq->userTypes = types;
        modReq->types = expTypes;
        ApplyNewDatasetMask();
        DEBUG_REQ("(OK) bsacount=%d", modReq->req.bsac);
    }};

    LEAVE_REQ("%s", sxm_sdk_format_result(rc));
    UNLOCK(service->colMutex);
    return rc;
}

/*******************************************************************************
 *
 * Function    :  sxm_apogee_request_remove
 *
 * Description :  This function removes a selected request from the collection table.
 *
 * Parameters  :
 *          1  :  handle - Internal reference handle for the selected request.
 *
 * Returns     :  SXM_E_OK - Request removed successfully.
 *             :  SXM_E_INVAL - Request is invalid.
 *             :  SXM_E_BUSY - All available requests are currently in use.
 *             :  SXM_E_STATE - The selected request has not been provisioned.
 *
 * Note        :  
 *
 ********************************************************************************/
int sxm_apogee_request_remove(ptr handle) {
    int rc;
    int count;
    Request *req;
    RequestTransaction trans;
    
    LOCK(service->colMutex);
    switch (0) { default: {
        if ((req = sxm_apogee_helper_locked_GetRequest(handle)) == NULL) {
            ERROR_REQ("Unable to find handle: handle=0x%x", handle);
            rc = SXM_E_INVAL;
            break;
        }
    
        if (!req->provisioned) {
            ERROR_REQ("Request not provisioned: handle=0x%x", handle);
            rc = SXM_E_STATE;
            break;
        }
    
        if (APOGEE_REQUEST_IN_USE == req->inuse) {
            ERROR_REQ("Request inuse: handle=0x%x", handle);
            rc = SXM_E_BUSY;
            break;
        }
    
        // Generate a data set map of the new collection.
        req->provisioned = 0;
        lockedMakeDatasetMask(&service->newMask);
        req->provisioned = 1;
    
        SXM_APOGEE_DREQ_DATA_SET_MASK(&service->currentMask, "remove cur");
        SXM_APOGEE_DREQ_DATA_SET_MASK(&service->newMask, "remove new");
    
        // Range check the new collection size in tables.  We are removing.  This should always be true.
        if ((count = lockedGetDatasetTableCount(&service->newMask)) > SXM_APOGEE_COL_TABLE_COUNT) {
            ERROR_REQ("Request removal exceeds collection limit???:"
                      " handle=0x%x newCount=%d max=%d",
                      handle, count, SXM_APOGEE_COL_TABLE_COUNT);
            rc = SXM_E_INVAL;
            break;
        }

        // Generate a set of transactions to get us where we want.
        if ((rc = lockedMakeTransaction(&trans)) != SXM_E_OK) {
            ERROR_REQ("Failed to make transaction: handle=0x%x (%s)",
                      handle, sxm_sdk_format_result(rc));
            break;
        }

        SXM_APOGEE_DREQ_TRANSACTION(&trans, "remove trans");

        // Execute the transaction.
        rc = lockedExecuteTransaction(&trans);
        if (rc != SXM_E_OK) {
            ERROR_REQ("Failed to execute transaction: handle=0x%x (%s)",
                      handle, sxm_sdk_format_result(rc));
            break;
        }

        req->provisioned = 0;
        ApplyNewDatasetMask();

        // SXE-7421: Close any open pattern files that exist in this request.
#if (SXM_USE_APOGEE_FULL == 1)
        sxm_apogee_patterns_close_pattern(&req->PtrnBuf);
#endif

    #ifndef SXM_DEBUG_PRODUCTION
        if (!lockedGetRequestCount()) {
            SXM_APOGEE_CI_TRACKING_CHECK();
            SXM_APOGEE_TRANS_LIST_CHECK();
            SXM_APOGEE_MEMPOOL_TRACE(service->auHeap, 1);
            SXM_APOGEE_MEMPOOL_TRACE(service->linearHeap, 1);
        }
    #endif
        DEBUG_REQ("(OK)");
    }};
    
    UNLOCK(service->colMutex);
    return rc;
}

/*******************************************************************************
 *
 * Function    :  sxm_apogee_request_start
 *
 * Description :  This function sets the service pointer as part of a request start.
 *
 * Parameters  :
 *          1  :  svc - Pointer to the memory used by the Apogee service.
 *
 * Returns     :  Nothing
 *
 * Note        :  
 *
 ********************************************************************************/
void sxm_apogee_request_start(ApogeeService *svc) {
    service = svc;
}

/*******************************************************************************
 *
 * Function    :  sxm_apogee_request_stop
 *
 * Description :  This function clears the service pointer as part of a request stop.
 *
 * Parameters  :
 *
 * Returns     :  Nothing
 *
 * Note        :  
 *
 ********************************************************************************/
void sxm_apogee_request_stop() {
    service = NULL;
}

