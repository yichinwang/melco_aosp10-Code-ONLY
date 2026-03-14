/************************************************************************
 *                                                                      *
 *            SXM_EV_DATABASE.C                                         *
 *            =================                                         *
 *                                                                      *
 *                                 Copyright 2014 Sirius XM Radio, Inc. *
 *                                                 All Rights Reserved. *
 *               Licensed Materials - Property of Sirius XM Radio, Inc. *
 *                                                                      *
 *                                    The baseline file for Ev charging *
 *                                                                      *
 ************************************************************************/
/***************************************************************************//**
 *
 * \file sxm_parking_database.c
 * \author Leslie French
 * \date 8/20/2013
 * 
 * The baseline file for Ev stations
*
 * \page ev_record "Ev DB Structure"
 *
 * The file is organized as a transaction file with an certain block size
 * defined by \ref EV_BLOCK_SIZE which has been defined by service
 * designed.
 *
 * \section ev_root Ev Root Block
 *
 * The root block is 2048 4-byte entries, one per region.
 * 
 * Each entry is:
 * - \b offset of first data block : 2 bytes
 * - \b number of data blocks : 2 bytes
 *
 * Followed by:
 * - \b offset of logo data block : 2 bytes
 * - \b number of logo data blocks: 2 bytes
 * - \b offset of text data block : 2 bytes
 * - \b number of text data blocks: 2 bytes
 *
 * The data blocks for each region comprise a header followed by a variable
 * number of variable length records. The index into the record is the CSUID
 * used to identify the charge station
 *
 * \par Header
 *  - number of records in data block : 4 bytes
 *  - offset to record [number of records] * 4 bytes
 *
 * \par Record
 *  - \b longitude in fixpoint : 4 bytes
 *  - \b latitude in fixpoint : 4 bytes
 *  - \b version of record : 2 bytes
 *  - \b amenity 1 fields : 2 bytes
 *  - \b amenity 2 fields : 2 bytes
 *  - \b logo number: 2 bytes
 *  - \b number of ctypes : 1 byte
 *  - \b chtype: 1 byte * N
 *  - \b number of chnums: 1 byte
 *  - \b chnum: 1 byte * N
 *  - \b brand : String
 *  - \b name : String
 *  - \b address : String
 *  - \b city : String
 *  - \b state : String
 *  - \b zip : String
 *  - \b phone : String
 *  - \b padding bytes: up to sizeof(unsigned int)
 *
 ******************************************************************************/

#define DEBUG_TAG "ev"

#include "sxm_ev_internal.h"

/***************************************************************************//**
 * Returns pointers to the short & long text descriptions for a charger type.
 *
 * \param[in] service service instance
 * \param[in] charger_type The charger type
 * \param[out] short_ptr_ptr A pointer to the pointer that stores the short
 *                           description
 * \param[out] long_ptr_ptr A pointer to the pointer that stores the long
 *                          description.
 * \param[out] ver          A pointer to the version keeper is caller provided
 *
 ******************************************************************************/
void sxm_ev_get_text_from_baseline(EvService *service, uint charger_type,
                                   const char **short_ptr_ptr, const char **long_ptr_ptr,
                                   byte *ver) {
    //  only try to find valid types
    const uint max_avail_type = *(uint*)((void*)service->text_base);
    if (charger_type < max_avail_type) {
        const uint *text_data_start = (uint*)((void*)service->text_base) + max_avail_type + 1; 
        const uint curoffset = ((uint*)((void*)service->text_base))[charger_type + 1];
        const size_t shortlen = strlen((const char*)text_data_start + curoffset + 1 /* skip version */);
        if (ver) {
            *ver = ((const byte*)text_data_start)[curoffset]; // version
        }

        // Set the descriptions (adding in padding for the null terminators
        *short_ptr_ptr = (const char*)text_data_start + curoffset + 1;
        *long_ptr_ptr = (*short_ptr_ptr) + shortlen + 1;
    }

    return;
}


/***************************************************************************//**
 * Returns the current version for a logo id & type.
 *
 * \param[in] service service instance
 * \param[in] logo_id The logo we're interested in
 * \param[in] logo_type An integer representing small/med/large 
 * \param[out] long_ptr_ptr A pointer to the pointer that stores the long
 *                          description.
 * \return the logo version, or \p -1 in case if logo is not available
 *
 ******************************************************************************/
short sxm_ev_get_logo_version_from_baseline(EvService *service, uint logo_id, EvLogoType logo_type) {
    short ret = -1;
    EvLogo * const logo = &service->logo_base[logo_id];
    if (ISBITSET(logo->mask, logo_type)) {
        ret = logo->version[logo_type];
    }
    return ret;
}

/***************************************************************************//**
 * Initializes DB environment
 *
 * \param[in] service service instance
 *
 ******************************************************************************/
int sxm_ev_database_start(EvService *service) {
    int rc;

    ENTER_DBF("");

    sxm_mutex_init(&service->dbupd.mtx, SXM_MUTEX_TYPE_REGULAR);
    rc = sxm_grid_database_start(&service->grid, EV_TFILE_SCHEMA_VERSION);
    if (rc != SXM_E_OK) {
        DEBUG_DBF("Failed to open ev database (%s)", sxm_sdk_format_result(rc));
        if (rc == SXM_E_PIPE) {
            rc = SXM_E_BAD_DB;
        }
    }
    else {
        service->logo_base = (EvLogo *)sxm_tfile_alloc_and_read(service->grid.dbfile,
            service->grid.dbuser[EV_LOGO_BLOCK_INDEX],
            service->grid.dbuser[EV_LOGO_COUNT_INDEX], &service->logo_chain, &rc);

        service->text_base = (byte *)sxm_tfile_alloc_and_read(service->grid.dbfile,
            service->grid.dbuser[EV_TEXT_BLOCK_INDEX],
            service->grid.dbuser[EV_TEXT_COUNT_INDEX], &service->text_chain, &rc);
        if ((NULL == service->logo_base) || (NULL == service->text_base)) {
            if (NULL != service->logo_base) {
                sxe_free(service->logo_base);
                service->logo_base = NULL;
                sxm_tfile_chain_free(service->logo_chain);
                service->logo_chain = NULL;
            }
            if (NULL != service->text_base) {
                sxe_free(service->text_base);
                service->text_base = NULL;
                sxm_tfile_chain_free(service->text_chain);
                service->text_chain = NULL;
            }

            ERROR_DBF("No memory to load TFile");
            rc = SXM_E_NOMEM;
        }
    }

    if (rc != SXM_E_OK) {
        sxm_tfile_close(service->grid.dbfile);
        service->grid.dbfile = NULL;
        sxm_mutex_destroy(&service->dbupd.mtx);
    }

    LEAVE_DBF("%s", sxm_sdk_format_result(rc));
    return rc;
}

/***************************************************************************//**
 * Uninitializes DB environment
 *
 * \param[in] service service instance
 *
 ******************************************************************************/
void sxm_ev_database_stop(EvService *service) {
    if (service) {
        ENTER_DBF("");
        if (service->grid.dbfile) {
            DEBUG_DBF("version=%d", service->grid.db_version);
            if (service->logo_base != NULL) {
                sxe_free(service->logo_base);
                service->logo_base = NULL;
            }
            sxm_tfile_chain_free(service->logo_chain);
            service->logo_chain = NULL;
            if (service->text_base != NULL) {
                sxe_free(service->text_base);
                service->text_base = NULL;
            }
            sxm_tfile_chain_free(service->text_chain);
            service->text_chain = NULL;
            sxm_tfile_close(service->grid.dbfile);
            service->grid.dbfile = NULL;
            sxm_mutex_destroy(&service->dbupd.mtx);
        }
        LEAVE_DBF("");
    }

    return;
}

/***************************************************************************//**
 * Initializes DB Update environment
 *
 * \param[in] service service instance
 *
 ******************************************************************************/
int sxm_ev_database_update_init(EvService *service) {
    int rc = sxm_grid_database_open(&service->grid, &service->dbupd.dbfile,
        "r+b", EV_TFILE_SCHEMA_VERSION);

    // We can't do anything if our dbfile isn't available for opening
    if (NULL == service->dbupd.dbfile) {
        PLOG_DBF("Unable to open DB (%s)", sxm_sdk_format_result(rc));
        rc = SXM_E_PIPE;
    }
    else {
        rc = SXM_E_OK; // Just to make sure we're good here
    }

    DEBUG_DBF("%s", sxm_sdk_format_result(rc));
    return rc;
}

/***************************************************************************//**
 * De-initializes DB Update environment
 *
 * \param[in] service service instance
 * \param[in] bDoRestart TRUE to perform restart, FALSE - otherwise
 *
 ******************************************************************************/
int sxm_ev_database_update_uninit(EvService *service, BOOL bDoRestart) {
    int rc = SXM_E_OK;

    if (service->dbupd.dbfile) {
        // Let's do it separately
        sxm_tfile_close(service->dbupd.dbfile);
        service->dbupd.dbfile = NULL;
        if (bDoRestart == TRUE) {
            rc = sxm_ev_database_restart(service);
        }
    }

    DEBUG_DBF("%s", sxm_sdk_format_result(rc));
    return rc;
}

/***************************************************************************//**
 * Tries to lock DB Update environment
 *
 * \param[in] service service instance
 *
 * \retval SXM_E_OK Success
 * \retval SXM_E_BUSY Mutex already locked
 ******************************************************************************/
int sxm_ev_database_update_trylock(EvService *service) {
    int rc;
    ENTER_DBF("service: %p", service);
    rc = sxm_mutex_trylock(&service->dbupd.mtx);
    if (rc != SXM_EPAL_OK) {
        rc = SXM_E_BUSY;
    }
    else {
        rc = SXM_E_OK;
    }
    LEAVE_DBF("%s", sxm_sdk_format_result(rc));
    return rc;
}

/***************************************************************************//**
 * Lock DB Update environment
 *
 * \param[in] service service instance
 *
 ******************************************************************************/
void sxm_ev_database_update_lock(EvService *service) {
    ENTER_DBF("service: %p", service);
    LOCK(service->dbupd.mtx);
    LEAVE_DBF("");
}

/***************************************************************************//**
 * Unlocks DB Update environment
 *
 * \param[in] service service instance
 *
 ******************************************************************************/
void sxm_ev_database_update_unlock(EvService *service) {
    ENTER_DBF("service: %p", service);
    UNLOCK(service->dbupd.mtx);
    LEAVE_DBF("");
}

/***************************************************************************//**
 * Restarts the EV database.
 *
 * If the database file is updated (for example using a file delivered over RFD),
 * the grid library needs to refresh its copy of the data.
 * The \ref sxm_ev_database_restart routine reloads any data from the EV
 * baseline file.
 *
 * \param[in] service service instance
 *
 * \retval SXM_E_OK Success
 * \retval SXM_E_NO_DB TFile failed to open
 * \retval SXM_E_BAD_DB TFile corrupted or has unsupported schema
 * \retval SXM_E_PIPE Error reading data from the TFILE
 * \retval SXM_E_FAULT database never started
 *
 ********************************************************************************/
int sxm_ev_database_restart(EvService *service) {
    int rc;

    if (service) {
        ENTER_DBF("");
        switch (0) { default: {
            rc = sxm_grid_database_restart(&service->grid, 
                EV_TFILE_SCHEMA_VERSION);
            if (rc != SXM_E_OK) {
                ERROR_DBF("DB restart failed (%s)", sxm_sdk_format_result(rc));
                break;
            }

            if (service->logo_chain) {
                sxm_tfile_chain_free(service->logo_chain);
                service->logo_chain = NULL;
            }
            if (service->text_chain) {
                sxm_tfile_chain_free(service->text_chain);
                service->text_chain = NULL;
            }
            // now load the service texts
            rc = sxm_tfile_read(service->grid.dbfile, 
                service->grid.dbuser[EV_TEXT_BLOCK_INDEX],
                service->grid.dbuser[EV_TEXT_COUNT_INDEX],
                &service->text_chain, service->text_base);
            if ((uint)rc != service->grid.dbuser[EV_TEXT_COUNT_INDEX]) {
                rc = SXM_E_PIPE;
                ERROR_DBF("Unsuccessful texts load from TFILE");
                break;
            }
            rc = sxm_tfile_read(service->grid.dbfile, 
                service->grid.dbuser[EV_LOGO_BLOCK_INDEX],
                service->grid.dbuser[EV_LOGO_COUNT_INDEX],
                &service->logo_chain, service->logo_base);
            if ((uint)rc != service->grid.dbuser[EV_LOGO_COUNT_INDEX]) {
                rc = SXM_E_PIPE;
                ERROR_DBF("Unsuccessful logos load from T-File");
                break;
            }

            DEBUG_DBF("version=%d", service->grid.db_version);
            rc = SXM_E_OK;
        }}

        if (rc != SXM_E_OK) {
            sxm_tfile_close(service->grid.dbfile);
            service->grid.dbfile = NULL;
            if (service->text_base) {
                sxe_free(service->text_base);
                service->text_base = NULL;
                sxm_tfile_chain_free(service->text_chain);
                service->text_chain = NULL;
            }
            if (service->logo_base) {
                sxe_free(service->logo_base);
                service->logo_base = NULL;
                sxm_tfile_chain_free(service->logo_chain);
                service->logo_chain = NULL;
            }
        }

        LEAVE_DBF("%s", sxm_sdk_format_result(rc));
    }
    else {
        rc = SXM_E_FAULT;
    }

    return rc;
}
