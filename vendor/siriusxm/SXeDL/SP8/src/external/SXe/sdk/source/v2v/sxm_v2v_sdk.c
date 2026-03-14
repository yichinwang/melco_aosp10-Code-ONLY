/* **********************************************************************
 *                                                                      *
 *            SXM_V2V_SDK.C                                             *
 *            ================                                          *
 *                                                                      *
 *                                 Copyright 2014 Sirius XM Radio, Inc. *
 *                                                 All Rights Reserved. *
 *               Licensed Materials - Property of Sirius XM Radio, Inc. *
 *                                                                      *
 *    V2V Interface when using the SDK for low-level I/O                *
 *                                                                      *
 ************************************************************************/
#include <sxm_build.h>

#if SXM_USE_V2V

#define DEBUG_TAG "v2v"

#include "sxm_v2v_internal.h"

/*!
 * Starts the LLI thread
 * 
 * @warning You must have a lock on the v2v_service_mutex when calling this function
 * @warning You must have checked that v2v_service isn't NULL after locking the mutex and before calling this function
 */
int sxm_v2v_lli_start() {
    int rc;

    rc = sxm_lli_start(&v2v_service->ds, &v2v_service->lli, NULL, NULL);
    CALLR_LLI("%s", sxm_sdk_format_result(rc));
    return rc;
}

/*!
 * Stops and joins the LLI thread.
 *
 * @warning You must have a lock on the v2v_service_mutex when calling this function
 * @warning You must have checked that v2v_service isn't NULL after locking the mutex and before calling this function
 */
int sxm_v2v_lli_stop() {
    int rc;
    ENTER_LLI("()");
    // To prevent deadlock, we must unlock the v2v_service_mutex so that 
    // any API called from the LLI thread can gracefully complete and the LLI thread can be joined.
    // All API calls that use the v2v_service_mutex must check that the service state
    // is not "STOPPING" before doing anything
    v2v_status.service = SXM_SERVICE_STOPPING;
    sxm_mutex_unlock(&v2v_service_mutex);
    rc = sxm_lli_stop(v2v_service->lli);
    sxm_mutex_lock(&v2v_service_mutex);
    if (rc != SXM_E_OK) {
        v2v_status.service = SXM_SERVICE_OK;
    }
    LEAVE_LLI("(return code = %d)", rc);
    return rc;
}

#endif
