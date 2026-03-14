/************************************************************************
 *
 *            CLI APOGEE EXAMPLE
 *            ==================
 *
 *                                 Copyright 2013 Sirius XM Radio, Inc. 
 *                                                 All Rights Reserved. 
 *               Licensed Materials - Property of Sirius XM Radio, Inc. 
 *
 *    This is a complete example of Apogee Traffic Process as a
 *    stand-alone CLI function
 *
 ************************************************************************/
#include "sxm_build.h"

#if SXM_USE_APOGEE
#include "CLIApogeeInternal.h"
#include <stdlib.h>
#include "sxm_sdk_cli.h"

#define COLLECT_LA          1
#define COLLECT_PHL         2
#define COLLECT_MOVE        4
#define COLLECT_T18         8
#define COLLECT_DET         16
#define COLLECT_FORECAST    32

#define PRINT_FLOW_VECTOR   1
#define PRINT_FLOW_ALL      2

#define MAX_DESC_SIZE       64

typedef struct _TRequest{
    struct _TRequest* link;
    uint types;
    SXMApogeeRequest request;
    SXMMBR colMbr;
    SXMMBR extMbr;
    ptr collectHandle;
    ushort changed[SXM_APOGEE_MAX_REQ_BSAREF_COUNT];
    SXMMutex_t mutex;
    char desc[MAX_DESC_SIZE];
    SXMApogeeFilter linearFilter;
}TRequest;

static TRequest gRequestBuff[8];
static TRequest* gFreeRequestRoot = gRequestBuff;
static TRequest* gActiveRequestRoot = NULL;
static TRequest* gMovingRequest = NULL;

#if SXM_USE_FIX
static SXMPoint movingCenter = {-3870989, 1108744};
static SXMFLOAT collectExtentMiles = sxm_fix_int(30);
static SXMFLOAT extractExtentMiles = sxm_fix_int(30);
#else
static SXMPoint movingCenter = {-118.1332397f, 33.8362014f};
static SXMFLOAT collectExtentMiles = 30.0;
static SXMFLOAT extractExtentMiles = 30.0;
#endif
static int movingExtentMiles = 100;
static unsigned short forecastSubtype = 0;

static SXMApogeeFlowVector fv;
static SXMApogeeRampVector rv;
static SXMApogeeCIMessage cim;

static int printVerbose;
static int audioServiceHasTime;

#if !defined(SXM_USE_SMS)
static SXMAudioCallbacks acbs;
#endif

/* timout for stale data, in seconds */
#define STALE_TIMEOUT_TIME      900
static int staleDataTimeout = STALE_TIMEOUT_TIME;

/*******************************************************************************
 *
 * Function    :  create_request
 *
 * Description :  This function is used to help build up collection tables.
 *
 * Parameters  :
 *          1  :  desc - String that describes the Request ("LA Roads and Ramps" etc).
 *          2  :  types - Request types (SXM_APOGEE_REQ_FLOW, etc).
 *
 * Returns     :  ret - Pointer to the created Request.
 *
 * Note        :  
 *
 ********************************************************************************/
static TRequest* create_request(const char* desc, uint types) {
    int rc;
    TRequest* ret = gFreeRequestRoot;

    if (ret)
    {
        gFreeRequestRoot = ret->link;
        memset(ret, 0, sizeof(*ret));
        ret->types = types;
        strncpy(ret->desc, desc, sizeof(ret->desc)-1);
        ret->desc[sizeof(ret->desc)-1] = '\0';
        rc = sxm_mutex_init(&ret->mutex, SXM_MUTEX_TYPE_REGULAR);
        if (rc != SXM_EPAL_OK)
        {
            ret->link = gFreeRequestRoot;
            gFreeRequestRoot = ret;
            ret = NULL;
            cli_parser_error("sxm_mutex_init() error: %d", rc);
        }
    }
    return ret;
}

/*******************************************************************************
 *
 * Function    :  destroy_request
 *
 * Description :  This function is used to remove an active request.
 *
 * Parameters  :
 *          1  :  r - Pointer to the Request.
 *
 * Returns     :  Nothing
 *
 * Note        :  
 *
 ********************************************************************************/
static void destroy_request(TRequest* r) {
    int rc;

    if(r) {
        rc = sxm_mutex_destroy(&r->mutex);
        if (rc != SXM_E_OK)
            cli_printf("sxm_mutex_destroy() error: %d", rc);
    
        r->link = gFreeRequestRoot;
        gFreeRequestRoot = r;
    }
}

#if !defined(SXM_USE_SMS)

/*******************************************************************************
 *
 * Function    :  apogee_callback_time
 *
 * Description :  This function is called when time indications are being received.
 *
 * Parameters  :
 *          1  :  type - This indicates the nature of the callback.
 *          2  :  param - This provides additional detail about the nature of the callback.
 *
 * Returns     :  
 *
 * Note        :  The demonstration uses system time, this function will set a 
 *             :  flag to indicate the demo may use the time.
 *
 ********************************************************************************/
static void apogee_callback_time(int type, int param) {

    UNUSED_VAR(type);

    if (param & SXM_AUDIO_RADIO_TIME) {
        audioServiceHasTime = 1;
    }
}

/*******************************************************************************
 *
 * Function    :  apogee_callback_audio
 *
 * Description :  This function is called when audio state changes.
 *
 * Parameters  :
 *          1  :  type - This indicates the nature of the callback.
 *          2  :  param - This provides additional detail about the nature of the callback.
 *
 * Returns     :  Nothing
 *
 * Note        :  Audio must start before data services like Apogee can receive data.
 *
 ********************************************************************************/
static void apogee_callback_audio(int type, int param) {
    cli_printf("Audio service callback. Type %d. Parameter %d", type, param);
}
#endif

/*******************************************************************************
 *
 * Function    :  callback_apogee
 *
 * Description :  This function is called whenever the service status of apogee changes
 *
 * Parameters  :
 *          1  :  type - This indicates the nature of the callback.
 *          2  :  param - This provides additional detail about the nature of the callback.
 *
 * Returns     :  Nothing
 *
 * Note        :  
 *
 ********************************************************************************/
static void callback_apogee(int type, int param) {
    cli_printf("Apogee service callback. Type %d. Parameter %d", type, param);
}

/*******************************************************************************
 *
 * Function    :  indication_apogee
 *
 * Description :  This function is called whenever one of the traffic BSAS being collected is updated.
 *
 * Parameters  :
 *          1  :  cx - Collection Handle
 *          2  :  types - Flags indicating which types of data are available.
 *          3  :  bsaref - Reference to BSA for the collection.
 *          4  :  changeflag - Indicates if any changes have taken place since last collection.
 *          5  :  user - Pointer for user-defined data for this thread.
 *
 * Returns     :  Nothing
 *
 * Note        :  
 *
 ********************************************************************************/
static void indication_apogee(ptr cx, int types, int bsaref, int changeflag, ptr user) {
    int i;
    SXMApogeeRequest* req = (SXMApogeeRequest*)cx;
    TRequest* r = (TRequest*) user;
    
    if(cx != r->collectHandle) {
        cli_printf("***Apogee indication error. User data - callback handle mismatch");
        return;
    }
    
    /* whenever data is received we want to reset this timer. If this timer reaches 0 it 
       indicates no data has been received within the given time and the displayed information
       must be cleared as it is no longer valid. */
    staleDataTimeout = STALE_TIMEOUT_TIME;

    /* keep only known mask bits */
    types &= (SXM_APOGEE_REQ_REALTIME | 
              SXM_APOGEE_REQ_PREDICTIVE |
              SXM_APOGEE_REQ_FORECAST |
              SXM_APOGEE_REQ_HISTORICAL);

    if (changeflag) {
        for (i = 0; i < req->bsac; i++) {
            if (req->bsaref[i] == bsaref) {
                // Be careful.  This mutex is locked in an SDK callback.  It should never be locked
                // across any other SDK API call.  The SDK has internal synchronization objects that could
                // result in a deadlock.
                CLI_LOCK(r->mutex);
                r->changed[i] = (ushort)(r->changed[i] | types);
                CLI_UNLOCK(r->mutex);
            }
        }
    }
}

/*******************************************************************************
 *
 * Function    :  create_collection
 *
 * Description :  This function starts requests for a given collection area.
 *
 * Parameters  :
 *          1  :  desc - Text description of the collection ("LA Roads and Ramps" etc).
 *          2  :  types - Types of data to collect.
 *          3  :  col -  Map Bounded Rectangle for geographic area covered.
 *          4  :  ext -  Map Bounded Rectangle for smaller geographic area within col.
 *
 * Returns     :  Pointer to Request memory.
 *
 * Note        :  
 *
 ********************************************************************************/
static TRequest* create_collection(const char* desc,
                   ushort types,
                   SXMMBR* col,
                   SXMMBR* ext) {
    TRequest* r;
    int rc = SXM_E_ERROR;
    int i;
    char cbuff[256];

    r = create_request(desc, types);
    if(!r) {
        cli_printf("***Failed to create request. desc=%s", desc);
        return NULL;
    }

    switch(rc) {
    default:
        // Assign the collection region.
        memcpy(&r->colMbr, col, sizeof(*col));

        // Use utility function to convert the region to (table, BSA) pairs.
        rc = sxm_apogee_add_bsas(&r->request , &r->colMbr);
        if(rc != SXM_E_OK) {
            cli_sdk_error("sxm_apogee_add_bsas", rc);
            break;
        }

        // Submit the request for the collection region.
        rc = sxm_apogee_request(&r->request,
                    (int)types,
                    indication_apogee,
                    r,
                    &r->collectHandle);

        if(rc != SXM_E_OK) {
            cli_sdk_error("sxm_apogee_request", rc);
            break;
        }

        cbuff[0] = '\0';
        cli_prints(cbuff, "Collecting(types=0x%x)", types);
        for  (i = 0; i < r->request.bsac; i++)
            cli_prints(cbuff, " %d.%d", r->request.bsaref[i] >> 8, r->request.bsaref[i] & 255);
        cli_puts(cbuff);

        // Create a smaller window into the collection.
        memcpy(&r->extMbr, ext, sizeof(*ext));

        // Use utility function to get linears that are in the smaller region of interest.
        if(r->types & (SXM_APOGEE_REQ_FLOW | SXM_APOGEE_REQ_PREDICTIVE | SXM_APOGEE_REQ_FORECAST | SXM_APOGEE_REQ_HISTORICAL)) {
            rc = sxm_apogee_add_all_linears(&r->linearFilter, &r->extMbr, &r->request);
            if(rc != SXM_E_OK) {
                cli_sdk_error("sxm_apogee_add_all_linears", rc);
                break;
            }
        }

        r->link = gActiveRequestRoot;
        gActiveRequestRoot = r;
    
        return r;
    }

    destroy_request(r);
    return NULL;
}

/*******************************************************************************
 *
 * Function    :  create_apogee_collections_la
 *
 * Description :  This function sets up the demo to collect data for the 
 *             :  Los Angeles area.
 *
 * Parameters  :
 *
 * Returns     :  Combination of handles for all requests.
 *
 * Note        :  Fixed values are used here for demonstration purposes. Locations
 *             :  should typically be obtained from GPS data.
 *
 ********************************************************************************/
static int create_apogee_collections_la(void) {
    SXMMBR col, ext;
    SXMPoint center;
    TRequest* a;
    TRequest* b;
    TRequest* c;
    
#if SXM_USE_FIX
    center.lat = sxm_fix_real(33, 83620);
    center.lon = sxm_fix_real(-118, 13323);
#else
    center.lat =   33.8362014f;
    center.lon = -118.1332397f;
#endif
    sxm_mbr_about(&col, &center, 30);
    sxm_mbr_about(&ext, &center, 25);
    
    a = create_collection("LA Roads and Ramps",
              SXM_APOGEE_REQ_FLOW | SXM_APOGEE_REQ_RAMPS,
              &col,
              &ext);
    
    b = create_collection("LA Construction",
              SXM_APOGEE_REQ_CONSTRUCTION,
              &col,
              &col);
    
    c = create_collection("LA Incidents",
              SXM_APOGEE_REQ_INCIDENT,
              &col,
              &col);
    return (a && b && c);
}

/*******************************************************************************
 *
 * Function    :  create_apogee_collections_phl
 *
 * Description :  This function sets up the demo to collect data for the 
 *             :  Philadelphia area.
 *
 * Parameters  :
 *
 * Returns     :  Combination of handles for all requests.
 *
 * Note        :  Fixed values are used here for demonstration purposes. Locations
 *             :  should typically be obtained from GPS data.
 *
 ********************************************************************************/
static int create_apogee_collections_phl(void) {
    SXMMBR col, ext;
    SXMPoint center;
    TRequest* a;
    TRequest* b;
    TRequest* c;
    
#if SXM_USE_FIX
    center.lat = sxm_fix_real(39, 94343);
    center.lon = sxm_fix_real(-75, 16296);
#else
    center.lat =  39.9434365f;
    center.lon = -75.1629639f;
#endif
    sxm_mbr_about(&col, &center, 30);
    sxm_mbr_about(&ext, &center, 25);

    
    a = create_collection("Philly Roads",
              SXM_APOGEE_REQ_FLOW,
              &col,
              &ext);
    
    b = create_collection("Philly Ramps",
              SXM_APOGEE_REQ_RAMPS,
              &col,
              &ext);
    
    c = create_collection("Philly Construction and Incidents",
              SXM_APOGEE_REQ_CONSTRUCTION|SXM_APOGEE_REQ_INCIDENT,
              &col,
              &col);
    
    return (a && b && c);
}

/*******************************************************************************
 *
 * Function    :  create_apogee_collections_table18
 *
 * Description :  This function sets up the demo to collect data for  
 *             :  Construction and Incident tables for TMC area 18.
 *
 * Parameters  :
 *
 * Returns     :  Handle for C & I request.
 *
 * Note        :  Fixed values are used here for demonstration purposes. Locations
 *             :  should typically be obtained from GPS data.
 *
 ********************************************************************************/
static int create_apogee_collections_table18(void) {

    SXMMBR col, ext;
    SXMPoint center;
    TRequest* a;

#if SXM_USE_FIX
    center.lat = sxm_fix_real(43, 50000);
    center.lon = sxm_fix_real(-96, 0);
#else
    center.lat =  43.5;
    center.lon = -96;
#endif
    sxm_mbr_about(&col, &center, 90);
    sxm_mbr_about(&ext, &center, 90);

    a = create_collection("table 18 Construction and Incidents",
              255, //SXM_APOGEE_REQ_CONSTRUCTION|SXM_APOGEE_REQ_INCIDENT,
              &col,
              &col);

    return (a != 0);
}

/*******************************************************************************
 *
 * Function    :  create_apogee_collections_forecast
 *
 * Description :  This function sets up the demo to collect data for  
 *             :  forecast data in the Detroit area.
 *
 * Parameters  :
 *
 * Returns     :  Handle for C & I request.
 *
 * Note        :  Fixed values are used here for demonstration purposes. Locations
 *             :  should typically be obtained from GPS data.
 *
 ********************************************************************************/
static int create_apogee_collections_forecast(void) {

    SXMMBR col, ext;
    SXMPoint center;
    TRequest* a;

#if SXM_USE_FIX
    center.lat = sxm_fix_real(42, 46795);
    center.lon = sxm_fix_real(-83, 43494);
#else
    center.lat =   42.46795f;
    center.lon = -83.43494f;
#endif
    sxm_mbr_about(&col, &center, 90);
    sxm_mbr_about(&ext, &center, 90);

    a = create_collection("Detroit Forecast",
              SXM_APOGEE_REQ_FORECAST,
              &col,
              &col);

    return (a != 0);
}

/*******************************************************************************
 *
 * Function    :  create_apogee_collections_det
 *
 * Description :  This function sets up the demo to collect data for the 
 *             :  Detroit area.
 *
 * Parameters  :
 *
 * Returns     :  Combination of handles for all requests.
 *
 * Note        :  Fixed values are used here for demonstration purposes. Locations
 *             :  should typically be obtained from GPS data.
 *
 ********************************************************************************/
static int create_apogee_collections_det(void) {
    SXMMBR col, ext;
    SXMPoint center;
    TRequest* a;
    TRequest* b;
    TRequest* c;
    
#if SXM_USE_FIX
    center.lat = sxm_fix_real(42, 46795);
    center.lon = sxm_fix_real(-83, 43494);
#else
    center.lat =   42.46795f;
    center.lon = -83.43494f;
#endif
    sxm_mbr_about(&col, &center, 30);
    sxm_mbr_about(&ext, &center, 25);
    
    a = create_collection("Detroit Roads and Ramps",
              SXM_APOGEE_REQ_FLOW | SXM_APOGEE_REQ_RAMPS,
              &col,
              &ext);
    
    b = create_collection("Detroit Construction",
              SXM_APOGEE_REQ_CONSTRUCTION,
              &col,
              &col);
    
    c = create_collection("Detroit Incidents",
              SXM_APOGEE_REQ_INCIDENT,
              &col,
              &col);
    return (a && b && c);
}

/*******************************************************************************
 *
 * Function    :  create_apogee_collections_moving
 *
 * Description :  This function sets up the demo to collect data for a 
 *             :  moving vehicle.
 *
 * Parameters  :
 *
 * Returns     :  Combination of handles for all requests.
 *
 * Note        :  Fixed values are used here for demonstration purposes. Locations
 *             :  should typically be obtained from GPS data.
 *
 ********************************************************************************/
static int create_apogee_collections_moving(void) {
    SXMMBR col, ext;
    TRequest* a;
    TRequest* b;

    sxm_mbr_about(&col, &movingCenter, collectExtentMiles);
    sxm_mbr_about(&ext, &movingCenter, extractExtentMiles);
    
    a = create_collection("Moving Roads and Ramps",
              SXM_APOGEE_REQ_FLOW | SXM_APOGEE_REQ_RAMPS,
              &col,
              &ext);
    
    b = create_collection("Moving Construction and Incidents",
              SXM_APOGEE_REQ_CONSTRUCTION|SXM_APOGEE_REQ_INCIDENT,
              &col,
              &col);
    gMovingRequest = a;
    
    return (a && b);
}

#if 0
static int create_apogee_collection(SXMFLOAT clat, SXMFLOAT clon, SXMFLOAT miles, uint types, char* desc) {
    SXMMBR col, ext;
    SXMPoint center;
    TRequest* a;

    center.lat =  clat;
    center.lon = clon;
    sxm_mbr_about(&col, &center, miles);
    sxm_mbr_about(&ext, &center, miles);

    a = create_collection(desc,
              types,
              &col,
              &ext);
    return (a != NULL);
}
#endif

/*******************************************************************************
 *
 * Function    :  create_apogee_collections
 *
 * Description :  This function starts collections for the selected demo area.
 *
 * Parameters  :
 *          1  :  loc - The collection area selected for the demo.
 *
 * Returns     :  Combination of handles for all requests for the selected area.
 *
 * Note        :  
 *
 ********************************************************************************/
int create_apogee_collections(int loc) {
    int ok = 0;
    
    if (loc & COLLECT_LA)
        ok |= create_apogee_collections_la();

    if (loc & COLLECT_PHL)
        ok |= create_apogee_collections_phl();

    if (loc & COLLECT_MOVE)
        ok |= create_apogee_collections_moving();

    if (loc & COLLECT_DET)
        ok |= create_apogee_collections_det();

    if (loc & COLLECT_T18)
        ok |= create_apogee_collections_table18();

    if (loc & COLLECT_FORECAST)
        ok |= create_apogee_collections_forecast();

    return ok;
}

/*******************************************************************************
 *
 * Function    :  destroy_apogee_collections
 *
 * Description :  This function removes all active requests.
 *
 * Parameters  :
 *
 * Returns     :  Nothing
 *
 * Note        :  
 *
 ********************************************************************************/
void destroy_apogee_collections(void) {
    int rc;
    TRequest* next;

    while (gActiveRequestRoot) {
        next = gActiveRequestRoot->link;
    
        // Remove the request from the service.
        rc = sxm_apogee_remove(gActiveRequestRoot->collectHandle);
        if (rc != SXM_E_OK)
            cli_sdk_error("sxm_apogee_remove", rc);
    
        destroy_request(gActiveRequestRoot);
        gActiveRequestRoot = next;
    };
}

/*******************************************************************************
 *
 * Function    :  do_flow_extraction
 *
 * Description :  This function performs a Flow type extraction for the given Request.
 *
 * Parameters  :
 *          1  :  r - Pointer to the Request memory.
 *          2  :  types - Indicates either Flow type or a Predictive type should be extracted.
 *
 * Returns     :  Nothing
 *
 * Note        :  
 *
 ********************************************************************************/
static void do_flow_extraction(TRequest* r, ushort types) {
    int bsaix, i,j, lin, lane, changed, rc;
    int laneInfo[8];
    int showMsg = 1;

    if (!(r->types & types))
        return;

    for (bsaix = 0; bsaix < r->request.bsac; bsaix++) {
        // Take a snap shot of the shared change structure.  We cannot lock our change structure across the
        // extraction since we lock it for update in the indication callback.  The service has internal synchronization
        // structures shared between the gather task(calls the indication callback) and the extraction(sxm_apogee_begin()).
        // We will deadlock.
        //
        // In general for the entire SDK: if an application developer mutex is locked in a callback it can never be
        // locked across any apogee API call.
        CLI_LOCK(r->mutex);
        changed = r->changed[bsaix] & types;
        CLI_UNLOCK(r->mutex);

        if(!changed)
            continue;

        if(showMsg) {
            cli_printf("Extract: %s", r->desc);
            showMsg = 0;
        }
        cli_printf("BSA(%4d) ", bsaix);

        rc = sxm_apogee_begin(r->collectHandle,
                  (int)types,
                  0,
                  bsaix,
                  &lin,
                  &lane);
    
        if(rc != SXM_E_OK) {
            cli_sdk_error("sxm_apogee_begin", rc);
            continue;
        }
    
        //
        // This bsaix data cannot be changed underneath us since we have begun our extraction.
        //
    
        cli_printf("lanes:%4d linears:%4d", lane, lin);
    
        rc = sxm_apogee_get_lanes(r->collectHandle, laneInfo);
        if (rc != SXM_E_OK)
            cli_sdk_error("sxm_apogee_get_lanes", rc);

        for (j = 0; j < lane; j++) {
            int ccount = 0;
            cli_printf("    Lane(%d) type: %d", j, laneInfo[j]);
        
            for (i = 0; i < lin; i++) {
                if (CLI_BITP(r->linearFilter.f[bsaix].lf, i)) {
                    rc = sxm_apogee_extract_flow(r->collectHandle, j, i, &fv, &changed);
                    if (rc == SXM_E_OK) {
                        if(changed) {
                            ccount++;
                            if (printVerbose & PRINT_FLOW_VECTOR) {
                                cli_printf("lin(%4d) change", i);
                                show_apogee_flow_vector(&fv);
                            }
                        } else {
                            if(printVerbose & PRINT_FLOW_ALL)
                                cli_printf("lin(%4d) refresh", i);
                        }
                    } else if(rc == SXM_E_NOENT) {
                        if (printVerbose & PRINT_FLOW_ALL)
                            cli_printf("lin(%4d) no data", i);
                        break;
                    } else {
                        cli_printf("lin(%4d) *abnormal* rc %s", i, sxm_sdk_format_result(rc));
                        break;
                    }
                } else {
                    if(printVerbose & PRINT_FLOW_ALL)
                        cli_printf("lin(%4d) filtered", i);
                }
            }
            cli_printf("    %d linears changed out of %d", ccount, lin);
        }

        // Clear the change marker before we end the extraction.  If we do it after we could potentially change.
        CLI_LOCK(r->mutex);
        r->changed[bsaix] &= (ushort)(~types);
        CLI_UNLOCK(r->mutex);
    
        rc = sxm_apogee_end(r->collectHandle);
        if(rc != SXM_E_OK)
            cli_sdk_error("sxm_apogee_end", rc);
    }
}

#if (SXM_USE_APOGEE_FULL == 1)
/*******************************************************************************
 *
 * Function    :  do_forecast_extraction
 *
 * Description :  This function performs a Flow and Ramp type extraction for the given Request.
 *
 * Parameters  :
 *          1  :  r - Pointer to the Request memory.
 *          2  :  types - Indicates either Flow type or a Predictive type should be extracted.
 *
 * Returns     :  Nothing
 *
 * Note        :  
 *
 ********************************************************************************/
static void do_forecast_extraction(TRequest* r, ushort types) {
    int bsaix, i, j, lin, lane, rc, changed;
    SXMTime_t ts;
    uint delta, cnt;
    SXMTime decodedTime;
    int laneInfo[8];
    char* desc[2] = {"TMC", "SXM"};
    int showMsg = 1;

    if (!(r->types & types))
        return;

    for (bsaix = 0; bsaix < r->request.bsac; bsaix++) {
        // Take a snap shot of the shared change structure.  We cannot lock our change structure across the
        // extraction since we lock it for update in the indication callback.  The service has internal synchronization
        // structures shared between the gather task(calls the indication callback) and the extraction(sxm_apogee_begin()).
        // We will deadlock.
        //
        // In general for the entire SDK: if an application developer mutex is locked in a callback it can never be
        // locked across any apogee API call.
        CLI_LOCK(r->mutex);
        changed = r->changed[bsaix] & types;
        CLI_UNLOCK(r->mutex);

        if(!changed)
            continue;

        if(showMsg) {
            cli_printf("Extract: %s", r->desc);
            showMsg = 0;
        }
        cli_printf("BSA(%4d) Subtype(%4d)", bsaix, forecastSubtype);

        rc = sxm_apogee_begin(r->collectHandle,
                    (int)types,
                    (int)forecastSubtype,
                    bsaix,
                    &lin,
                    &lane);
    
        if(rc != SXM_E_OK) {
            cli_sdk_error("sxm_apogee_begin", rc);
            continue;
        }
    
        //
        // This bsaix data cannot be changed underneath us since we have begun our extraction.
        //

        // Print timestamp
        rc = sxm_apogee_get_forecast(r->collectHandle, &ts, &delta, &cnt);
        if(rc == SXM_E_OK) {
            sxm_time_decode(ts + (SXMTime_t)(delta * forecastSubtype), &decodedTime);
            cli_printf("Forecast Timestamp[%d]:   %2u/%02u/%04u %02u:%02u", forecastSubtype,
                       decodedTime.mon, decodedTime.day, decodedTime.year,
                       decodedTime.hour, decodedTime.min);
        }

        cli_printf("lanes:%4d linears:%4d", lane, lin);
    
        rc = sxm_apogee_get_lanes(r->collectHandle, laneInfo);
        if (rc != SXM_E_OK)
            cli_sdk_error("sxm_apogee_get_lanes", rc);

        for(j=0; j<lane; j++) {
            int ccount = 0;
            cli_printf("    Lane(%d) type: %d", j, laneInfo[j]);
        
            for(i = 0; i < lin; i++) {
                if (CLI_BITP(r->linearFilter.f[bsaix].lf, i)) {
                    rc = sxm_apogee_extract_flow(r->collectHandle, j, i, &fv, &changed);
                    if(rc == SXM_E_OK) {
                        if(changed) {
                            ccount++;
                            if(printVerbose & PRINT_FLOW_VECTOR) {
                                cli_printf("lin(%4d) change", i);
                                show_apogee_flow_vector(&fv);
                            }
                        } else {
                            if(printVerbose & PRINT_FLOW_ALL)
                                cli_printf("lin(%4d) refresh", i);
                        }
                    } else if(rc == SXM_E_NOENT) {
                        if(printVerbose & PRINT_FLOW_ALL)
                            cli_printf("lin(%4d) no data", i);
                        break;
                    } else {
                        cli_printf("lin(%4d) *abnormal* rc %s", i, sxm_sdk_format_result(rc));
                        break;
                    }
                } else {
                    if(printVerbose & PRINT_FLOW_ALL)
                        cli_printf("lin(%4d) filtered", i);
                }
            }
            cli_printf("    %d linears changed out of %d", ccount, lin);
        }
    
        // Extract Ramps
        // Use ramp type 0 (SXM_APOGEE_RAMP_TMC) for TMC ramps 
        //               1 (SXM_APOGEE_RAMP_SXM) for SXM ramps
        for (i=0; i<2; i++) {
            cli_printf("%s Ramps:", desc[i]);
            rc = sxm_apogee_get_stored_rampdata(r->collectHandle, i, &rv);
            if(rc == SXM_E_OK)
                show_apogee_ramp_vector(&rv);
            else if(rc == SXM_E_NOENT)
                cli_printf("ramps: 0");
            else
                cli_sdk_error("sxm_apogee_get_stored_rampdata", rc);
        }

        // Clear the change marker before we end the extraction.  If we do it after we could potentially change.
        CLI_LOCK(r->mutex);
        r->changed[bsaix] &= (ushort)(~types);
        CLI_UNLOCK(r->mutex);

        rc = sxm_apogee_end(r->collectHandle);
        if(rc != SXM_E_OK)
            cli_sdk_error("sxm_apogee_end", rc);
    }
}
#endif

/*******************************************************************************
 *
 * Function    :  do_ramp_extraction
 *
 * Description :  This function performs a Ramp type extraction for the given Request.
 *
 * Parameters  :
 *          1  :  r - Pointer to the Request memory.
 *
 * Returns     :  Nothing
 *
 * Note        :  
 *
 ********************************************************************************/
static void do_ramp_extraction(TRequest* r) {
    int rc, i, bsaix, changed;
    char* desc[2] = {"TMC", "SXM"};
    int showMsg = 1;
    
    if (!(r->types & SXM_APOGEE_REQ_RAMPS))
        return;

    // Loop thru ramp types
    // Use ramp type 0 (SXM_APOGEE_RAMP_TMC) for TMC ramps 
    //               1 (SXM_APOGEE_RAMP_SXM) for SXM ramps
    for (i=0; i<2; i++) {
        for(bsaix=0; bsaix<r->request.bsac; bsaix++) {
            // Take a snap shot of the shared change structure.  We cannot lock our change structure across the
            // extraction since we lock it for update in the indication callback.  The service has internal synchronization
            // structures shared between the gather task(calls the indication callback) and the extraction(sxm_apogee_begin()).
            // We will deadlock.
            //
            // In general for the entire SDK: if an application developer mutex is locked in a callback it can never be
            // locked across any apogee API call.
            CLI_LOCK(r->mutex);
            changed = r->changed[bsaix]&SXM_APOGEE_REQ_RAMPS;
            CLI_UNLOCK(r->mutex);
        
            if(!changed)
                continue;
        
            if(showMsg) {
                cli_printf("Extract: %s", r->desc);
                cli_printf("    %s", desc[i]);
                showMsg=0;
            }
            cli_printf("        BSA(%4d) ", bsaix);
        
            rc = sxm_apogee_begin(r->collectHandle,
                      SXM_APOGEE_REQ_RAMPS,
                      i,
                      bsaix,
                      NULL,
                      NULL);
        
            if(rc != SXM_E_OK) {
                cli_sdk_error("sxm_apogee_begin", rc);
                continue;
            }
        
            //
            // This bsaix data cannot be changed underneath us since we have begun our extraction.
            //

            rc = sxm_apogee_extract_ramp(r->collectHandle, &rv);
            if(rc == SXM_E_OK)
                show_apogee_ramp_vector(&rv);
            else if(rc == SXM_E_NOENT)
                cli_printf("ramps: 0");
            else
                cli_sdk_error("sxm_apogee_extract_ramp", rc);
        
            // Clear the change marker before we end the extraction.  If we do it after we could potentially miss change.
            CLI_LOCK(r->mutex);
            r->changed[bsaix] &= (ushort)(~SXM_APOGEE_REQ_RAMPS);
            CLI_UNLOCK(r->mutex);
        
            rc = sxm_apogee_end(r->collectHandle);
            if(rc != SXM_E_OK)
                cli_sdk_error("sxm_apogee_end", rc);
        }
    }
}

/*******************************************************************************
 *
 * Function    :  do_ci_msg_extraction
 *
 * Description :  This function performs a C & I type extraction for the given Request.
 *
 * Parameters  :
 *          1  :  r - Pointer to the Request memory.
 *          2  :  type - Indicates this is either Construction or Incident data.
 *          3  :  msg - Text indicating "Construction" or "Incidents."
 *
 * Returns     :  Nothing
 *
 * Note        :  
 *
 ********************************************************************************/
static void do_ci_msg_extraction(TRequest* r, ushort type, char* msg) {
    int rc, bsaix;
    ushort changed;
    int showMsg = 1;
    
    if (!(r->types & type))
        return;

    for (bsaix=0; bsaix<r->request.bsac; bsaix++) {
    // Take a snap shot of the shared change structure.  We cannot lock our change structure across the
        // extraction since we lock it for update in the indication callback.  The service has internal synchronization
        // structures shared between the gather task(calls the indication callback) and the extraction(sxm_apogee_begin()).
        // We will deadlock.
        //
        // In general for the entire SDK: if an application developer mutex is locked in a callback it can never be
        // locked across any apogee API call.
        CLI_LOCK(r->mutex);
        changed = r->changed[bsaix] & type;
        CLI_UNLOCK(r->mutex);

        if(!changed)
            continue;

        if(showMsg) {
            cli_printf("Extract: %s", r->desc); 
            showMsg=0;
        }
        cli_printf("BSA(%4d) %s", bsaix, (type==SXM_APOGEE_REQ_CONSTRUCTION) ? "Construction" : "Incident");
    
        rc = sxm_apogee_begin(r->collectHandle,
                      (int)type,
                      0,
                      bsaix,
                      NULL,
                      NULL);

        if(rc != SXM_E_OK) {
            cli_sdk_error("sxm_apogee_begin", rc);
            continue;
        }
    
        //
        // This bsaix data cannot be changed underneath us since we have begun our extraction.
        //
    
        cli_printf("%s", msg);
    
        for(;;) {
            rc = sxm_apogee_extract_ci(r->collectHandle, &cim);
            if(rc != SXM_E_OK)
                break;
        
            show_apogee_ci_message(&cim);
        }
    
            // Clear the change marker before we end the extraction.  If we do it after we could potentially miss change.
        CLI_LOCK(r->mutex);
        r->changed[bsaix] &= (ushort)(~type);
        CLI_UNLOCK(r->mutex);
    
        rc = sxm_apogee_end(r->collectHandle);
        if(rc != SXM_E_OK)
            cli_sdk_error("sxm_apogee_end", rc);
    }
}

/*******************************************************************************
 *
 * Function    :  check_apogee_changes
 *
 * Description :  This function is called at regular intervals to update requested data.
 *
 * Parameters  :
 *
 * Returns     :  Nothing
 *
 * Note        :  
 *
 ********************************************************************************/
static void check_apogee_changes(void) {
    TRequest* item = gActiveRequestRoot;

    cli_printf("Process change begin.");
    while(item) {
        do_flow_extraction(item, SXM_APOGEE_REQ_FLOW);
        do_flow_extraction(item, SXM_APOGEE_REQ_P1);
        do_flow_extraction(item, SXM_APOGEE_REQ_P2);
        do_flow_extraction(item, SXM_APOGEE_REQ_P3);
        do_flow_extraction(item, SXM_APOGEE_REQ_P4);
        do_ramp_extraction(item);
        do_ci_msg_extraction(item, SXM_APOGEE_REQ_CONSTRUCTION, "Construction:");
        do_ci_msg_extraction(item, SXM_APOGEE_REQ_INCIDENT, "Incidents");
#if (SXM_USE_APOGEE_FULL == 1)
        do_forecast_extraction(item, SXM_APOGEE_REQ_FORECAST);
#endif
        item = item->link;
    }
    cli_printf("Process change end.");
}

/*******************************************************************************
 *
 * Function    :  process_apogee
 *
 * Description :  This function performs location and gathering processes for a 
 *             :  moving demonstration.
 *
 * Parameters  :
 *          1  :  changeIntervalSec - Time interval for update in seconds.
 *          2  :  moveIntervalSec - Time interval for simulating moving vehicle in seconds.
 *          3  :  durationMin - Time in minutes until the end of this process.
 *
 * Returns     :  Nothing
 *
 * Note        :  
 *
 ********************************************************************************/
void process_apogee(uint changeIntervalSec, uint moveIntervalSec, uint durationMin) {
    int rc;
    uint timeNow, endTime;
    SXMMBR col, ext;
    SXMPoint center;
    SXMFLOAT dlat, dlon;
    SXMFLOAT s1, s2;
    uint sec;
#if SXM_USE_FIX
    char sS1[SXM_FIXED_DISPLAY_BUFFER_SIZE], sS2[SXM_FIXED_DISPLAY_BUFFER_SIZE];
#endif
    
    endTime = (uint) sxm_time_now() + (uint)(durationMin * SECONDS_IN_MINUTE);
    
    for (sec = 0;;) {
        timeNow = (uint) sxm_time_now();
        if (timeNow > endTime)
            break;
        sxm_sleep(1);
        sec++;

        /* check for stale data. If no apogee data is received for 15 minutes, 
           then display information must be cleared. The timer is reset in 
           the request callback function. */
        if (staleDataTimeout > 0) {
            staleDataTimeout = staleDataTimeout - 1;
            /* A timeout has occurred. Clear the display. */
            if (staleDataTimeout == 0) {
                cli_printf("Clear display! No data for 15 minutes.");
            }
        }
    
        // Process any move
        if (gMovingRequest && (moveIntervalSec > 0) && (sec%moveIntervalSec == 0)) {        
#if SXM_USE_FIX
            // Randomly jump the point around in the mbr relative to the ll corner.
            // Calculate new center.
            sxm_mbr_about(&col, &movingCenter, sxm_fix_int(movingExtentMiles));

            s1 = sxm_fix_div(rand(), (RAND_MAX));
            s2 = sxm_fix_div(rand(), (RAND_MAX));
#else
            // Randomly jump the point around in the mbr relative to the ll corner.
            // Calculate new center.
            sxm_mbr_about(&col, &movingCenter, (SXMFLOAT)movingExtentMiles);

            s1 = ((SXMFLOAT)rand())/((SXMFLOAT)(RAND_MAX));
            s2 = ((SXMFLOAT)rand())/((SXMFLOAT)(RAND_MAX));
#endif
            dlat = col.ur.lat - col.ll.lat;
            dlon = col.ur.lon - col.ll.lon;

#if SXM_USE_FIX
            center.lat = col.ll.lat + sxm_fix_mul(s1, dlat);
            center.lon = col.ll.lon + sxm_fix_mul(s2, dlon);
#else
            center.lat = col.ll.lat + s1*dlat;
            center.lon = col.ll.lon + s2*dlon;
#endif
            sxm_mbr_about(&col, &center, collectExtentMiles);
            sxm_mbr_about(&ext, &center, extractExtentMiles);

        
#if SXM_USE_FIX
            cli_printf("Move: s1=%s s2=%s extentMiles=%d", sxm_fix_sprint(sS1 ,s1), sxm_fix_sprint(sS2 ,s2), movingExtentMiles);
#else
            cli_printf("Move: s1=%f s2=%f extentMiles=%d", s1, s2, movingExtentMiles);
#endif
            cli_printf("old");
            show_mbr(&gMovingRequest->colMbr);
            cli_printf("new");
            show_mbr(&col);
        
            // Assign the collection region.
            memcpy(&gMovingRequest->colMbr, &col, sizeof(col));
        
            // Use utility function to convert the region to (table, BSA) pairs.
            rc = sxm_apogee_add_bsas(&gMovingRequest->request , &gMovingRequest->colMbr);
            if(rc != SXM_E_OK) {
                cli_sdk_error("sxm_apogee_add_bsas", rc);
            }
        
            // Modify the request for the collection region.
            rc = sxm_apogee_modify(gMovingRequest->collectHandle,
                       &gMovingRequest->request,
                       (int)gMovingRequest->types);
        
            if(rc != SXM_E_OK)
                cli_sdk_error("sxm_apogee_modify", rc);
        
            // Create a smaller window into the collection.
            memcpy(&gMovingRequest->extMbr, &ext, sizeof(ext));
        
            // Use utility function to get linears that are in the smaller region of interest.
            if(gMovingRequest->types & SXM_APOGEE_REQ_FLOW) {
                rc = sxm_apogee_add_all_linears(&gMovingRequest->linearFilter, &gMovingRequest->extMbr, &gMovingRequest->request);
                if(rc != SXM_E_OK)
                    cli_sdk_error("sxm_apogee_add_all_linears", rc);
            }
        }
    
        // Process change.
        if (sec%changeIntervalSec == 0)
            check_apogee_changes();
    }
}

/*******************************************************************************
 *
 * Function    :  create_apogee_collections_moving_d
 *
 * Description :  This function initializes a moving demonstration.
 *
 * Parameters  :
 *          1  :  center - Pointer to the center coordinates to start the demo.
 *          2  :  radius - Distance from center to collect data.
 *
 * Returns     :  Pointer to Request memory.
 *
 * Note        :  
 *
 ********************************************************************************/
static int create_apogee_collections_moving_d(SXMPoint *center, SXMFLOAT radius) {
    SXMMBR col;
    TRequest* req;

    sxm_mbr_about(&col, center, radius);

    req = create_collection("Moving collection",
        SXM_APOGEE_REQ_REALTIME|SXM_APOGEE_REQ_PREDICTIVE,
        &col,
        &col);

    gMovingRequest = req;
    return (req != 0);
}

/*******************************************************************************
 *
 * Function    :  drive_test_start
 *
 * Description :  This function starts a drive test simulation.
 *
 * Parameters  :
 *          1  :  ci - Speed and Time inputs for the test. If left blank then
 *             :  default values will be used (60mph, 30 minutes).
 *
 * Returns     :  0 - Success
 *             :  -1 - Failed to run.
 *
 * Note        :  Note that this is not part of the example, so Audio and Apogee
 *             :  must be started for this function to work.
 *
 ********************************************************************************/
int drive_test_start(CliParserDesc parserDesc, int ci){
    int rc;
    int time, period, debugLevel, speed, tryCount;
    SXMFLOAT radius;
    SXMStatus status = {SXM_SERVICE_STOPPED, SXM_SUBS_UNKNOWN};
    SXMMBR col;
    SXMPoint center;
#if SXM_USE_FIX
    SXMFLOAT temp;
    char sLat[SXM_FIXED_DISPLAY_BUFFER_SIZE];
    char sLon[SXM_FIXED_DISPLAY_BUFFER_SIZE];
#endif

#if SXM_USE_FIX
    center.lat = sxm_fix_real(38, 94382);
    center.lon = sxm_fix_real(-76, 79657);
    radius = sxm_fix_int(50);                        //miles
#else
    center.lat = 38.943827f;
    center.lon = -76.796573f;
    radius = 50.0f;                     //miles
#endif
    time = 30;
    period = 60;
    speed = 60;
    debugLevel =0;
    printVerbose = PRINT_FLOW_VECTOR;

    if (cli_parser_get_int(parserDesc, ci, &speed) == 0) {
        cli_printf("Speed parameter is not specified or incorrect. %d mph is used by default", speed);
    }

    if (cli_parser_get_int(parserDesc, ci+1, &time) == 0) {
        cli_printf("Time parameter is not specified or incorrect. %d mins is used by default", time);
    }

    time = time*60; //secs

    cli_parser_get_int(parserDesc, ci+2, &debugLevel);

    if (speed <= 30)
        period = 30;

    //  start the apogee traffic service
    rc = sxm_apogee_start(callback_apogee, debugLevel);
    if(rc != SXM_E_OK) {
        cli_sdk_error("sxm_apogee_start", rc);
        return rc;
    }

    // Wait for the ok state.  For change we poll the service here rather than use the callback to set state 
    cli_printf("Waiting for apogee service...");
    tryCount = 60;
    while(tryCount) {
        rc = sxm_apogee_status(&status);
        if ((rc == SXM_E_OK) && (status.service == SXM_SERVICE_OK))
            break;
        sxm_sleep(1);
        tryCount--;
    }
    cli_printf("Apogee service status =%d status.substate=%d", status.service, status.substate);

    rc = create_apogee_collections_moving_d(&center, radius);
    sxm_sleep (10);
    if (!rc){
        cli_printf("Unable to create collection request");
        return -1;
    }

    while (time >= 0){

#if SXM_USE_FIX
        temp = sxm_fix_div(sxm_fix_int(speed), sxm_fix_real(60, 0));
        temp = sxm_fix_mul(temp, sxm_fix_real(0, 72000));
        temp = sxm_fix_mul(temp, sxm_fix_real(0, 2000));
        center.lat = center.lat - temp;
        center.lon = center.lon - temp;
        sxm_mbr_about(&col, &center, radius);
        cli_printf("\n========================================================");
        cli_printf("Time %d: === Moved to [%s, %s]", time, sxm_fix_sprint(sLat ,center.lat), sxm_fix_sprint(sLon ,center.lon));
        cli_printf("========================================================\n");
#else
        center.lat = center.lat - ((float)speed / 60.0f * 0.72f * 0.02f);
        center.lon = center.lon - ((float)speed / 60.0f * 0.72f * 0.02f);
        sxm_mbr_about(&col, &center, radius);

        cli_printf("\n========================================================");
        cli_printf("Time %d: === Moved to [%f, %f]", time, center.lat, center.lon);
        cli_printf("========================================================\n");
#endif

        // Assign the collection region.
        memcpy(&gMovingRequest->colMbr, &col, sizeof(col));

        // Use utility function to convert the region to (table, BSA) pairs.
        rc = sxm_apogee_add_bsas(&gMovingRequest->request , &gMovingRequest->colMbr);
        if(rc != SXM_E_OK) {
            cli_sdk_error("sxm_apogee_add_bsas", rc);
            return rc;
        }

        // Modify the request for the collection region.
        rc = sxm_apogee_modify(gMovingRequest->collectHandle,
            &gMovingRequest->request,
            (int)gMovingRequest->types);

        if(rc != SXM_E_OK){  
            cli_sdk_error("sxm_apogee_modify", rc);
            return rc;
        }

        // Process change.
        check_apogee_changes();
        sxm_sleep((uint)period);
        time = time-period;
    }      

    destroy_apogee_collections();

    rc = sxm_apogee_stop();
    if(rc != SXM_E_OK) 
        cli_sdk_error("sxm_apogee_stop", rc);

    return 0;
}

/*******************************************************************************
 *
 * Function    :  apogee_main
 *
 * Description :  This function sets up, starts, monitors and ends the demonstration.
 *
 * Parameters  :
 *          1  :  argc - Number of input arguments.
 *          2  :  argv - Argument strings.
 *
 * Returns     :  SXM_E_OK - Demo completed.
 *             :  SXM_E_FAULT - Problem starting or stopping.
 *             :  SXM_E_STATE - Some service needed has already started.
 * Apogee failure Returns
 *             :  SXM_E_NOMEM     Memory Allocation Failed
 *             :  SXM_E_THREAD    Thread creation Failed
 *             :  SXM_E_PIPE      No radio device
 *             :  SXM_E_NO_LOCS   No locations baseline database
 *             :  SXM_E_BAD_LOCS  Locations baseline database corrupt
 *
 * Note        :  
 *
 ********************************************************************************/
int apogee_main(int argc, char *argv[]) {
    int rc, tryCount, i, regions;
    uint durationMin, changeIntervalSec, moveIntervalSec;
    int debugLevel;
    SXMStatus status;
    SXMSdkConfig config;

    for (i = 0; i < 7; i++)
        gRequestBuff[i].link = &gRequestBuff[i+1];
    gRequestBuff[i].link = NULL;

    audioServiceHasTime = 0;
    durationMin = 30;
    changeIntervalSec = 20;
    moveIntervalSec = (uint)-1;
    printVerbose = PRINT_FLOW_VECTOR;
    regions = 0;
    debugLevel = 0;
    
    for(i=0;i<argc; i++) {
        if(strequ(argv[i], "r_la"))
            regions |= COLLECT_LA;
        else if(strequ(argv[i], "r_phl"))
            regions |= COLLECT_PHL;
        else if(strequ(argv[i], "r_t18"))
            regions |= COLLECT_T18;
        else if(strequ(argv[i], "r_move"))
            regions |= COLLECT_MOVE;
        else if(strequ(argv[i], "r_det"))
            regions |= COLLECT_DET;
        else if(strequ(argv[i], "no-p_flow_vec"))
            printVerbose &= ~PRINT_FLOW_VECTOR;
        else if(strequ(argv[i], "p_flow_all"))
            printVerbose |= PRINT_FLOW_ALL;
        else if(argv[i][0] == 'l')
            sscanf(argv[i], "l%9u", &durationMin);
        else if(argv[i][0] == 'i')
            sscanf(argv[i], "i%9u", &changeIntervalSec);
        else if(argv[i][0] == 'd')
            sscanf(argv[i], "d%10x", &debugLevel);
        else if(argv[i][0] == 'm')
            sscanf(argv[i], "m%9u", &moveIntervalSec);
#if (SXM_USE_APOGEE_FULL == 1)
        else if(strequ(argv[i], "r_fc"))
            regions |= COLLECT_FORECAST;
        else if(argv[i][0] == 'f') {
            int intType;
            sscanf(argv[i], "f%9d", &intType);
            forecastSubtype = (ushort)intType;
        }
#endif
    }
    
    if(!regions)
        regions |= COLLECT_PHL;

    if((regions & COLLECT_MOVE) && moveIntervalSec == (uint)-1)
        moveIntervalSec = 5*60;

    cli_printf("Demo begin.");

    //  start the SDK
    sxm_sdk_start(port_path, cli_makepath, cli_sxe_log, NULL);

    if  (durationMin == 0 || durationMin > 30*1440) {
        cli_printf("Setting very long duration to 1 month");
        durationMin = 30*1440;
    }

    if  (forecastSubtype > 7) {
        cli_printf("Setting forcast index to max index");
        forecastSubtype = 7;        
    }

#if !defined(SXM_USE_SMS)
    // is audio service already running?
    rc = sxm_audio_status(&status);
    if (status.service != SXM_SERVICE_STOPPED)
    {
        rc = SXM_E_ERROR;
        cli_sdk_error("Error - audio service is already started.  Please restart cli and module.", rc);
        return rc;
    }

    //  start the SXi and Audio paths
    memset(&acbs, 0, sizeof(acbs));
    // We will synchronize our start up with broadcast time.  Set interest in time updates.
    acbs.radio = apogee_callback_time;
    acbs.content = hla_content;

    /* start audio */
    if ((rc = sxm_audio_start(apogee_callback_audio, &acbs, 0)) == SXM_E_OK) {
#if (!SXM_USE_GEN8)
        rc = (ATU_REQ_SUCCESS == sxm_audio_tune_sid(1,SXI_OVERRIDE_MATURE_ENABLED)) ? SXM_E_OK : SXM_E_ERROR;
#endif
        if (rc == SXM_E_OK) {
            rc = sxm_time_set_utc_offset(-5 * MINUTES_IN_HOUR);
        }
    }
    if(rc != SXM_E_OK) {
        cli_sdk_error("audio-start", rc);
        return rc;
    }
    
    // We are using sxm_time_now() as our clock for this demo.  It uses time derived from the satellite feed
    // so we must wait until it is valid.  The apogee service does not require the wait.  sxm_time_now() is used
    // for example purposes and to highlight its usage.

    tryCount = 60*5;
    while(tryCount) {
        if(audioServiceHasTime)
            break;
    
        cli_printf("Waiting for audio service to lock onto stream time...");
        sxm_sleep(1);
        tryCount--;
    }
    
    // Clear interest in time updates.
    acbs.radio = NULL;
#endif
    //  start the apogee traffic service
    rc = sxm_apogee_start(callback_apogee, debugLevel);
    if(rc != SXM_E_OK) {
        cli_sdk_error("sxm_apogee_start", rc);
        return rc;
    }
    
    // Wait for the ok state.  For change we poll the service here rather than use the callback to set state like
    // with the audio service above.
    tryCount = 60;
    while(tryCount) {
        rc = sxm_apogee_status(&status);
        if ((rc == SXM_E_OK) && (status.service == SXM_SERVICE_OK))
            break;
        
        cli_printf("Waiting for apogee service... status.service=%d status.substate=%d", status.service, status.substate);
        sxm_sleep(1);
        tryCount--;
    }

    if(rc == SXM_SERVICE_OK) {
        srand((uint) sxm_time_now());
    
        sxm_apogee_set_debug(debugLevel);

        config.flags = SXM_SDK_CONFIG_LANGUAGE;
        config.lang = SXM_SDK_LANG_ENGLISH;
        rc = sxm_sdk_set_config(&config);
        if (rc != SXM_E_OK)
            cli_sdk_error("sxm_sdk_set_config(ENGLISH)", rc);
    
        rc = create_apogee_collections(regions);
//	    rc = create_apogee_collection(39.9434365f, -75.1629639f, 30, SXM_APOGEE_REQ_FLOW, "test_pred_phl");
//	    rc = create_apogee_collection(39.9434365f, -75.1629639f, 5, SXM_APOGEE_REQ_FLOW, "test_pred_phl");
//	    rc = create_apogee_collection(39.9434365f, -75.1629639f, 5, SXM_APOGEE_REQ_P3, "test_pred_phl");

        if (rc)
            process_apogee(changeIntervalSec, moveIntervalSec, durationMin);
    
        destroy_apogee_collections();
    }
    
    rc = sxm_apogee_stop();
    if(rc != SXM_E_OK) 
        cli_sdk_error("sxm_apogee_stop", rc);
    
#if !defined(SXM_USE_SMS)
#if (!SXM_USE_GEN8)
    rc = sxm_audio_stop(SXI_PWR_MODE_DOWN);
#endif
    if(rc != SXM_E_OK) {
        cli_sdk_error("sxm_audio_stop", rc);
        return rc;
    }
#endif
    
    cli_printf("Demo complete.");
    return SXM_E_OK;
}
#endif
