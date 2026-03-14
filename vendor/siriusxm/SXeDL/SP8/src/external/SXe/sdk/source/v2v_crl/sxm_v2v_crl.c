/************************************************************************
 *                                                                      *
 *            SXM_V2V_CRL.C                                             *
 *            =============                                             *
 *                                                                      *
 *            Copyright 2015 Sirius XM Radio, Inc.                      *
 *            All Rights Reserved.                                      *
 *            Licensed Materials - Property of Sirius XM Radio, Inc.    *
 *                                                                      *
 *                                                                      *
 *                                                                      *
 ************************************************************************//**
 * \file sxm_v2v_crl.c
 * \author David Hayes (Adapted from SOTA code by Leslie French)
 * \date August 31, 2015
 *
 * Uses the SOTA data service to receive the current V2V Certificate
 * Revocation List (CRL)
 ************************************************************************/
#include <sxm_build.h>

#if SXM_USE_V2V

#define DEBUG_TAG "v2v_crl"

#include "sxm_v2v_crl_internal.h"
#ifdef WIN32
    #include <Windows.h>
#endif
#define CALLBACK_TYPE_STRING(_type) ((_type==SXM_CALLBACK_ERROR) ? "SXM_CALLBACK_ERROR" : ((_type==SXM_CALLBACK_SUBS) ? "SXM_CALLBACK_SUBS" : ((_type==SXM_CALLBACK_DB_UPDATED) ? "SXM_CALLBACK_DB_UPDATED" : "unexpected type")))

static SXMStatus status = {SXM_SERVICE_STOPPED, SXM_SUBS_UNKNOWN};
static V2VCRLService *service = NULL;
SXMMutex_t v2v_crl_service_mutex = SXM_PAL_MUTEX_INITIALIZER;

/***************************************************************************//**
 * Handle reports.
 *
 * This function is called by the monitor thread when an event occurs.
 * When type is SXM_CALLBACK_SUBS, param is the subscription status.
 * When type is SXM_CALLBACK_RFD, param is a SXM_E_* return code generated when
 * an entire file was collected, or an SXM_E_* error code generated when an
 * attempt to start another collection failed, or an SXM_E_*error code generated 
 * when a new block couldn't be added to a RFD collection.
 * When type is SXM_CALLBACK_ERROR, param will be SXM_E_PIPE which indicates
 * the service's monitor thread stopped due to an error.
 *
 * \param[in] type one of the SXM_CALLBACK_* macro value.SUBS
 * \param[in] param the meaning of this value varies based on the value of type
 * \param[in] dsuser optional, not used here
 *
 ********************************************************************************/
static void sxm_v2v_crl_report_up(int type, int param, ptr dsuser) {
    UNUSED_VAR(dsuser);
    CALLB_API("(type=%d [%s], param=%d)", type, CALLBACK_TYPE_STRING(type), param);
    service->callback(type, param);
}

/***************************************************************************//**
 * Timer callback from LLI thread.
 *
 * This function is called by the monitor thread every time through the thread's
 * loop. We use it to poll the status of the RFD collection of the CRL and,
 * if the status changes we report it up to the application.
 * 
  ********************************************************************************/
static void v2v_crl_timer_callback(void *pArg) {
    static int savedPermilComplete = -1;

    int permilComplete;

    UNUSED_VAR(pArg);

    if (SXM_E_OK != sxm_v2v_crl_lli_rfd_permil_complete(&permilComplete)) {
        permilComplete = -1;
    }

    if (permilComplete != savedPermilComplete) {
        savedPermilComplete = permilComplete;
        service->callback(SXM_CALLBACK_PROGRESS, permilComplete);
    }
}

/***************************************************************************//**
 * Handle a completely received RFD file.
 *
 * This function is called by the RFD thread when a complete file
 * has been received. This function copies or decompresses
 * the received file into the 'O' file system and notifies
 * the application that a new file has been received
 *
 * \param[in] rfd The meta data for the file that was received
 * \param[in] pArg User data pointer
 *
 * \returns SXM_E_OK If the file can be deleted by the RFD thread, any other 
 *          value causes the RFD system to retain the file and re-deliver it on 
 *          the next data service start
 *
 ********************************************************************************/
static int sxm_v2v_crl_update_start(SXMRfdMetadata *rfd, ptr pArg) {
    SXM_FILE *in, *out;
    int rc;
    size_t l;
    byte *bbc;
    char oldFileName[SXM_RFD_METADATA_FILE_NAME_LEN_MAX];
    char extractingName[SXM_RFD_METADATA_FILE_NAME_LEN_MAX];
    void (*notify_func)(void);

    UNUSED_VAR(pArg);

    LOCK(v2v_crl_service_mutex);
    if (status.service != SXM_SERVICE_OK) {
        UNLOCK(v2v_crl_service_mutex);
        return SXM_E_STATE;
    }
    memcpy(oldFileName, service->receivedName, SXM_RFD_METADATA_FILE_NAME_LEN_MAX);
    memcpy(extractingName, service->extractingName, SXM_RFD_METADATA_FILE_NAME_LEN_MAX);
    if (service->receivedSize == 0) {
        oldFileName[0] = '\0';
    }
    service->receivedSize = 0;
    memcpy(service->receivedName, rfd->name, SXM_RFD_METADATA_FILE_NAME_LEN_MAX);
    UNLOCK(v2v_crl_service_mutex);
    DEBUG_UPD(": complete CRL Received name=\"%s\", oldFileName=\"%s\", extractingName=\"%s\"", rfd->name, oldFileName, extractingName);

    //if old file is valid and isn't being extracted, we delete it (no sense in keeping multiple CRLs)
    //if it is being extracted, it will be deleted after extraction.
    if (oldFileName[0] != '\0' && strncmp(oldFileName, extractingName, SXM_RFD_METADATA_FILE_NAME_LEN_MAX) != 0) {
        //file names are different
        sxm_file_remove('O', V2V_CRL_SERVICE_NAME, oldFileName);
    }
    
    //  expand (or copy) the RFD file 
    if ((in = sxm_v2v_crl_lli_rfd_open(rfd, 0)) == NULL) {
        DEBUG_UPD(": Failed to open RFD file");
        return SXM_E_OK; //return OK so file gets deleted
    }

    if  ((out = sxm_file_open('O', V2V_CRL_SERVICE_NAME, rfd->name, "wb")) == NULL) {
        DEBUG_UPD(": Failed to open/create v2v_crl output file");
        sxm_fclose(in);
        return SXM_E_PIPE; //Return error so file isn't deleted and we can try again on next power cycle (e.g. when there might be disk space)
    }

    if  (rfd->comp == 0) {
        DEBUG_UPD(": Starting to copy %s", rfd->name);

        //  just copy the input file to the output file (use the bbc buffer)
        if ((bbc = (byte*)sxe_malloc(16384)) == NULL) {
            PLOG_UPD("Out of memory for v2v crl copy");
            sxm_fclose(in);
            sxm_fclose(out);
            return SXM_E_OK; //TODO: shouldn't this be not OK so file isn't deleted and we can try again on next power cycle (e.g. when there might be memory available)
        }
        while  ((l = sxm_fread(bbc, 1, 16384, in)) > 0)
            sxm_fwrite(bbc, l, 1, out);
        rc = (int)rfd->size;
        sxe_free(bbc);
        DEBUG_UPD(": Completed copy %s. File is %d bytes", rfd->name, rc);
    } else {
        DEBUG_UPD(": Starting to unzip %s", rfd->name);
        rc = sxm_deflate_zipfile(in, out); //returns the size of the deflated file
        DEBUG_UPD(": Completed unzip %s. File is %d bytes", rfd->name, rc);
    }
    sxm_fclose(in);
    sxm_fclose(out);
    if  (rc < 0) {
        DEBUG_UPD(": Failed to unzip/copy RFD file");
        return SXM_E_OK; //return OK so the original file gets deleted
    }

    LOCK(v2v_crl_service_mutex);
    //service could have changed to NULL while mutex was unlocked
    if (status.service != SXM_SERVICE_OK) {
        return SXM_E_STATE;
    }
    service->receivedSize = (size_t)rc;
    if (strncmp(service->ignoreName, rfd->name, SXM_RFD_METADATA_FILE_NAME_LEN_MAX) != 0) {
        DEBUG_UPD(": Not ignored, calling notify");
        notify_func = service->notify;
    } else {
        DEBUG_UPD(": Ignored, NOT calling notify");
        notify_func = NULL;
    }
    UNLOCK(v2v_crl_service_mutex);

    if  (notify_func) {
        notify_func();
        DEBUG_UPD(": Notify function was called");
    }
    return SXM_E_OK;
}


/***************************************************************************//**
 * This function is called to complete update after RFD resources been released
 *
 * \param[in] rfd The meta data for the file that was received
 * \param[in] pArg User data pointer
 *
 * \returns None
 *
 ********************************************************************************/
static void sxm_v2v_crl_rfd_done(const SXMRfdMetadata *rfd, ptr pArg) {
    UNUSED_VAR(rfd);
    UNUSED_VAR(pArg);

    /* make sure the LLI is ready to accept the messages */
    if ((service != NULL))
    {
        int rc;
        rc = sxm_lli_send_event(service->lli, NULL, V2V_CRL_RFD_DONE, 0);
        if (rc != SXM_E_OK)
        {
            ERROR_LLI("Failed to send V2V_CRL_RFD_DONE message, rc=%d", rc);
        }
    }
}
/************************************************************************//**
 *
 * \brief Starts Vehicle-to-Vehicle (V2V) Certificate Revocation List (CRL) service
 * 
 * \param[in] callback    pointer to a function that is called to deliver event indications.
 *                        The callback's 1st arg indicates the callback type (one of SXM_CALLBACK_*), 
 *                        The callback's 2nd arg is param. 
 *                        When type is SXM_CALLBACK_SUBS, param is the CRL service's subscription status (one of SXM_SUBS_*) 
 *                        When type is SXM_CALLBACK_RFD, param is a return code (one of SXM_E_*) when
 *                        an entire CRL was collected, or when an attempt to start another CRL collection failed
 *                        When type is SXM_CALLBACK_ERROR, param will be SXM_E_PIPE which indicates
 *                        the service's monitor thread stopped due to an error
 *
 * \param[in] debugLevel  debug logging mask
 * 
 * \retval SXM_E_OK       success
 * \retval SXM_E_STATE    service is already running
 * \retval SXM_E_NOMEM    not enough memory
 *
 ************************************************************************/


int sxm_v2v_crl_start(void (*callback)(int, int), int debugLevel) {
    int rc;
    SXMStatus sdk_status, link_status;

    ENTER_API("(callback=%p, debugLevel=0x%08X)", callback, debugLevel);
    
    sxm_sdk_status(&sdk_status);
    sxm_sxi_status(&link_status);
    LOCK(v2v_crl_service_mutex);
    if (sdk_status.service != SXM_SERVICE_OK || status.service != SXM_SERVICE_STOPPED || 
        link_status.service != SXM_SERVICE_OK) {
        rc = SXM_E_STATE;
    } else if (callback == NULL) {
        rc = SXM_E_FAULT;
    } else if ((service = sxe_calloc(1, sizeof(V2VCRLService))) == NULL) {
        PLOG_UPD("Failed to allocate service structure");
        rc = SXM_E_NOMEM;
    } else {

        service->ds.debug_level = (uint)debugLevel;
        ENTER_API("(debugLevel: 0x%08X)", debugLevel);

        service->ds.status = &status;
        service->ds.substate_mutex = &v2v_crl_service_mutex;
        service->callback = callback;

        //  create the v2v_crl service object
        service->ds.maxau = 5120;
        service->ds.minau = CRC_BYTELEN + 1; /* CRC + PVN + CARID */
        service->ds.report = sxm_v2v_crl_report_up;
        service->ds.complete = sxm_v2v_crl_complete_au;

        service->ds.carsize = 3;
        service->ds.collected = sxm_v2v_crl_update_start;
        service->ds.rfd_done = sxm_v2v_crl_rfd_done;
        service->ds.queue_callback = sxm_v2v_crl_msg_hander;

        service->ds.dsis[0].dsi = 700; //Re-using the SOTA data service DSI
        BITSALL(service->ds.dsis[0].filter);
        strcpy(service->ds.service, V2V_CRL_SERVICE_NAME);

        sxm_v2v_crl_protocol_start(service);
        rc = sxm_v2v_crl_lli_start(service);
        if (rc == SXM_E_OK) {
            // set timervalue to 0 minutes so the v2v_crl_timer_callback function 
            // will be called on every loop through the lli thread
            sxm_lli_timer(service->lli, v2v_crl_timer_callback, 0); 
        }
        else {
            sxm_v2v_crl_protocol_stop();
            sxe_free(service);
            service = NULL;
            status.service = SXM_SERVICE_STOPPED;
            status.substate = SXM_SUBS_UNKNOWN;
        }
    }
    LEAVE_API("(rc=%d [%s])", rc, sxm_sdk_format_result(rc));
    UNLOCK(v2v_crl_service_mutex);
    return rc;
}

/*********************************************************************//**
 * Get status of the V2V CRL data service.
 *
 * Copies the service status and the current subscription 
 * level to the caller supplied SXMStatus structure. If the return value is 
 * SXM_E_OK, the module status and subscription state may be interrogated 
 * in the caller's local copy of the SXMStatus structure.
 *
 * \param[out]   pStatus   pointer to status structure to be filled
 *
 * \retval  SXM_E_OK     status query successful
 * \retval  SXM_E_FAULT  null argument
 *
 ************************************************************************/
int sxm_v2v_crl_status(SXMStatus *pStatus)
{
    int rc = SXM_E_OK;

    // trace
    ENTER_API("(pStatus: %p)", pStatus);

    if (pStatus != NULL) {
        /* fill the caller-supplied memory with the current status */
        LOCK(v2v_crl_service_mutex);
        *pStatus = status;
        UNLOCK(v2v_crl_service_mutex);
    } else {
        DEBUG_API(": NULL pointer argument %p", pStatus);
        rc = SXM_E_FAULT;
    }

    LEAVE_API("(return=%d [%s])", rc, sxm_sdk_format_result(rc));
    return rc;
}


/***********************************************************************//**
 *
 * \brief Stops V2V CRL service
 *
 * \retval SXM_E_OK      service stopped successfully
 * \retval SXM_E_STATE   service is already stopped
 * \retval SXM_E_BUSY    service cannot be stopped from its own thread
 *
 ************************************************************************/
int sxm_v2v_crl_stop(void) {
    int rc;

    LOCK(v2v_crl_service_mutex);
    ENTER_API("()");
    if (status.service != SXM_SERVICE_OK) {
        rc = SXM_E_STATE; //  already stopped
    } else {
        // To prevent deadlock, we must unlock the mutex so that 
        // any function called from the LLI thread can gracefully complete and the LLI thread can be joined.
        // All functions that use the mutex MUST check that the service state
        // is not "STOPPING" before doing anything
        status.service = SXM_SERVICE_STOPPING;
        UNLOCK(v2v_crl_service_mutex);
        rc = sxm_lli_stop(service->lli);
        LOCK(v2v_crl_service_mutex);
        if (rc == SXM_E_OK) {
            sxm_v2v_crl_protocol_stop();
            sxe_free(service);
            service = NULL;
            status.service = SXM_SERVICE_STOPPED;
            status.substate = SXM_SUBS_UNKNOWN;
        } else {
            status.service = SXM_SERVICE_OK;
        }
    }
    LEAVE_API("(rc=%d [%s])", rc, sxm_sdk_format_result(rc));
    UNLOCK(v2v_crl_service_mutex);
    return rc;
}

/***********************************************************************
 * Internal function to set/change request params. Should be called with a
 * a lock on the v2v_crl_service_mutex.
 ************************************************************************/
static int set_request_params(void (*notify)(void), const char *ignoreName) {
    int res;
    int rc = SXM_E_OK;

    service->notify = notify;
    if (ignoreName) {
        res = sxm_snprintf(service->ignoreName, SXM_RFD_METADATA_FILE_NAME_LEN_MAX, "%s", ignoreName);
        if ((res < 0) || (res >= SXM_RFD_METADATA_FILE_NAME_LEN_MAX)) {
            service->ignoreName[0] = '\0';
            rc = SXM_E_INVAL;
        }
    } else {
        service->ignoreName[0] = '\0';
    }
    return rc;
}

/***********************************************************************//**
 *
 * \brief Sets up a V2V CRL request
 *
 * If a CRL was received before the request was made, no notification will be called.
 * It is recommended that, after calling this function, the application call 
 * sxm_v2v_crl_begin() to see if there are any previously received CRLs.
 * 
 * \param[in] notify      a pointer to the notification callback routine (called 
 *                        when a new CRL is available) or NULL if no notifications 
 *                        are desired
 * \param[in] ignoreName  a pointer to a crl name for which no notification is 
 *                        desired (usually because it's been received previously) 
 *                        or NULL to indicate that notification is desired regardless 
 *                        of the crl name.
 *
 * \retval SXM_E_OK     request has been successfully created
 * \retval SXM_E_STATE  service is not running
 * \retval SXM_E_INVAL  ignoreName is too long (more than SXM_RFD_METADATA_FILE_NAME_LEN_MAX chars including NUL terminator)
 *
 ************************************************************************/
int sxm_v2v_crl_request(void (*notify)(void), const char *ignoreName) {
    int rc;

    LOCK(v2v_crl_service_mutex);
    ENTER_API("(notify=%p, ignoreName=%s)", notify, (ignoreName) ? ignoreName : "NULL");
    if (status.service != SXM_SERVICE_OK)
    {
        rc = SXM_E_STATE;
    }
    else
    {
        rc = set_request_params(notify, ignoreName);
    }
    LEAVE_API("(rc=%d [%s])", rc, sxm_sdk_format_result(rc));
    UNLOCK(v2v_crl_service_mutex);
    return rc;
}


/***********************************************************************//**
 *
 * \brief Modifies a V2V CRL request
 *
 * \param[in] ignoreName  a pointer to a crl name for which no notification is 
 *                        desired (usually because it's been received previously)
 *                        or NULL to indicate that notification is desired regardless 
 *                        of the crl name.
 *
 * \retval SXM_E_OK     request has been successfully created
 * \retval SXM_E_STATE  service is not running or no request is active
 * \retval SXM_E_INVAL  ignoreName is too long (more than SXM_RFD_METADATA_FILE_NAME_LEN_MAX chars including NUL terminator)
 *
 ************************************************************************/
int sxm_v2v_crl_modify(const char *ignoreName) {
    int rc = SXM_E_OK;

    LOCK(v2v_crl_service_mutex);
    ENTER_API("(ignoreName=%s)", (ignoreName) ? ignoreName : "NULL");
    if (status.service != SXM_SERVICE_OK)
    {
        rc = SXM_E_STATE;
    }
    else
    {
        rc = set_request_params(service->notify, ignoreName);
    }
    LEAVE_API("(rc=%d [%s])", rc, sxm_sdk_format_result(rc));
    UNLOCK(v2v_crl_service_mutex);
    return rc;
}

/***********************************************************************//**
 *
 * \brief Removes a existing V2V CRL request
 *
 * Note: There is a small possibility that the notify function can still be 
 * called after this function is called. This occurs when a new file is received
 * just before thie function is called.
 * 
 * \retval SXM_E_OK     request has been successfully removed
 * \retval SXM_E_STATE  service is not running
 *
 ************************************************************************/
int sxm_v2v_crl_remove() {
    
    int rc = SXM_E_OK;

    LOCK(v2v_crl_service_mutex);
    ENTER_API("()");
    if (status.service != SXM_SERVICE_OK)
    {
        rc = SXM_E_STATE;
    }
    else
    {
        service->notify = NULL;
        service->ignoreName[0] = '\0';
    }
    LEAVE_API("(rc=%d [%s])", rc, sxm_sdk_format_result(rc));
    UNLOCK(v2v_crl_service_mutex);
    return rc;
}

/***********************************************************************//**
 *
 * \brief Start the extraction of a received CRL
 * 
 * \param[out] crlName      string into which the name of the CRL is written
 * \param[in]  crlNameSize  number of bytes that can be safely written to \p crlName. 
 *                          This should be at least SXM_RFD_METADATA_FILE_NAME_LEN_MAX.
 * \param[out] crlSize      number of bytes in the crl. This is the minimum 
 *                          size of the buffer needed to receive the entire 
 *                          CRL when calling passed to sxm_v2v_crl_extract()
 *
 * \retval SXM_E_OK     success
 * \retval SXM_E_STATE  service is not running
 * \retval SXM_E_FAULT  \p crlName or \p crlSize is a null pointer
 * \retval SXM_E_BUSY   an extraction has already begun. Call sxm_v2v_crl_end() to end the existing extraction.
 * \retval SXM_E_NOENT  there is no received file or the file is no longer available
 * \retval SXM_E_INVAL  \p crlNameSize is not large enough to hold the CRL name and it's NUL terminator
 *
 ************************************************************************/
int sxm_v2v_crl_begin(char *crlName, size_t crlNameSize, size_t *crlSize) {
    int strlen, rc;

    LOCK(v2v_crl_service_mutex);
    ENTER_API("(crlName=%p, crlNameSize=%u, crlSize=%p)", crlName, crlNameSize, crlSize);
    // service must currently be 'ok', otherwise return "state" error
    if  (status.service != SXM_SERVICE_OK) {
        rc = SXM_E_STATE;
    } else if (crlName == NULL || crlSize == NULL) {
        rc = SXM_E_FAULT;
    } else if (service->extractingName[0] != '\0') {
        //A file is already being extracted. There can only be one!
        rc = SXM_E_BUSY;
    } else if (service->receivedSize == 0 || service->receivedName[0] == '\0') {
        //There is no file to extract
        rc = SXM_E_NOENT;
    } else {
        strlen = sxm_snprintf(crlName, crlNameSize, "%s", service->receivedName);
        if ((strlen < 0) || (strlen >= (int) crlNameSize)) {
            //File name is too large for the buffer we were given
            rc = SXM_E_INVAL;
        } else {
            *crlSize = service->receivedSize;
            memcpy(service->extractingName, service->receivedName, SXM_RFD_METADATA_FILE_NAME_LEN_MAX);
            rc = SXM_E_OK;
        }
    }
    LEAVE_API("(rc=%d [%s])", rc, sxm_sdk_format_result(rc));
    UNLOCK(v2v_crl_service_mutex);
    return rc;
}


/***********************************************************************//**
 *
 * \brief Extracts the CRL
 * 
 * Extracts the first \p crlBufferSize bytes of the most recently received
 * CRL into \p crlBuffer. You must call sxm_v2v_crl_begin() before calling 
 * this function. You should call sxm_v2v_crl_end() after calling this function.
 *
 * NOTE: Do not attempt to read the CRL in parts by calling this function multiple times.
 * This function ALWAYS copies the FIRST \p crlSize bytes of the CRL.
 *
 * \param[out] crlBuffer      where to store the CRL bytes
 * \param[in]  crlBufferSize  number of bytes that can be written to \p crlBuffer
 * \param[out] bytesWritten   number of bytes written to \p crlBuffer
 *                            this number will be the \p crlBufferSize or the size of the
 *                            received CRL, whichever is smaller
 *
 * \retval SXM_E_OK     success
 * \retval SXM_E_STATE  service is not running or there is no extraction in 
 *                      progress. Usually because sxm_v2v_crl_begin() wasn't called. 
 * \retval SXM_E_PIPE   unable to open the saved CRL file
 * \retval SXM_E_FAULT  \p crlBuffer or \p bytesWritten were NULL
 *
 ************************************************************************/
int sxm_v2v_crl_extract(void *crlBuffer, size_t crlSize, size_t *bytesWritten) {
    int rc;
    char fname[SXM_RFD_METADATA_FILE_NAME_LEN_MAX];
    SXM_FILE *in;
    

    LOCK(v2v_crl_service_mutex);
    ENTER_API("(crlBuffer=%p, crlSize=%u, bytesWritten=%p)", crlBuffer, crlSize, bytesWritten);
    // service must currently be 'ok', otherwise return "state" error
    if  (status.service != SXM_SERVICE_OK) {
        rc = SXM_E_STATE;
    } else if (crlBuffer == NULL || bytesWritten == NULL) {
        rc = SXM_E_FAULT;
    } else {

        memcpy(fname, service->extractingName, SXM_RFD_METADATA_FILE_NAME_LEN_MAX);

        if (fname[0] == '\0') {
            //extracting name can only be an empty string if begin wasn't called successfully
            rc = SXM_E_STATE;
        } else if  ((in = sxm_file_open('O', V2V_CRL_SERVICE_NAME, fname, "rb")) == NULL) {
            rc = SXM_E_PIPE;
        } else {
            *bytesWritten = sxm_fread(crlBuffer, 1, crlSize, in);
            rc = (*bytesWritten == crlSize || sxm_feof(in)) ? SXM_E_OK : SXM_E_PIPE;
            sxm_fclose(in);
        }
    }
    LEAVE_API("(rc=%d [%s])", rc, sxm_sdk_format_result(rc));
    UNLOCK(v2v_crl_service_mutex);
    return rc;
}

/***********************************************************************//**
 *
 * \brief Ends reading a received CRL
 * 
 * Ends reading of the received CRL and deletes the resources it occupied.
 *
 * \note
 * Ending an extraction will destroy the extracted data from SXe storage.
 * 
 * \retval SXM_E_OK     success
 * \retval SXM_E_STATE  service is not running
 ************************************************************************/
int sxm_v2v_crl_end(void) {
    int rc;

    LOCK(v2v_crl_service_mutex);
    ENTER_API("()");
    // service must currently be 'ok', otherwise return "state" error
    if  (status.service != SXM_SERVICE_OK) {
        rc = SXM_E_STATE;
    } else {
        if (service->extractingName[0] != '\0') {
            if (sxm_file_remove('O', V2V_CRL_SERVICE_NAME, service->extractingName) != 0) {
                DEBUG_API(": unable to remove \"%s\" file for \"" V2V_CRL_SERVICE_NAME "\" service in the 'O' file system!", service->extractingName);
            }
            service->extractingName[0] = '\0';
        }
        rc = SXM_E_OK;
    }
    LEAVE_API("(rc=%d [%s])", rc, sxm_sdk_format_result(rc));
    UNLOCK(v2v_crl_service_mutex);
    return rc;
}



/***********************************************************************//**
 *
 * \brief Sets debugging level
 * 
 * \param[in] debugLevel  debug level to set
 * 
 * \retval SXM_E_OK     success
 * \retval SXM_E_STATE  service is not running
 *
 ************************************************************************/
int sxm_v2v_crl_set_debug(int debugLevel)
{
    int rc;

    LOCK(v2v_crl_service_mutex);
    ENTER_API("(debugLevel=0x%08X)", debugLevel);
    if (SXM_SERVICE_OK != status.service)
    {
        rc = SXM_E_STATE;
    }
    else
    {
        service->ds.debug_level = (uint)debugLevel;
        rc = SXM_E_OK;
    }
    LEAVE_API("(rc=%d [%s])", rc, sxm_sdk_format_result(rc));
    UNLOCK(v2v_crl_service_mutex);
    return rc;
}

/***********************************************************************//**
 *
 * \brief Gets debugging level
 * 
 * \param[out] pDebugLevel  current debug level
 * 
 * \retval SXM_E_OK     success
 * \retval SXM_E_STATE  service is not running
 *
 ************************************************************************/
int sxm_v2v_crl_get_debug(int *pDebugLevel)
{
    int rc;

    ENTER_API("(pDebugLevel: %p)", pDebugLevel);

    if (SXM_SERVICE_OK != status.service)
    {
        rc = SXM_E_STATE;
    }
    else if (NULL == pDebugLevel)
    {
        rc = SXM_E_FAULT;
    }
    else
    {
        *pDebugLevel = (int)service->ds.debug_level;
        DEBUG_API("debugLevel: %d", *pDebugLevel);
        rc = SXM_E_OK;
    }

    LEAVE_API("(): %d", rc);
    return rc;
}

#endif
