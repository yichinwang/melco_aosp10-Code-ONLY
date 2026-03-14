/************************************************************************
 *                                                                      *
 *            SXM_GFUEL_DATABASE.C                                      *
 *            ====================                                      *
 *                                                                      *
 *                                 Copyright 2013 Sirius XM Radio, Inc. *
 *                                                 All Rights Reserved. *
 *               Licensed Materials - Property of Sirius XM Radio, Inc. *
 *                                                                      *
 *                          The baseline file for Fuel/CanFule stations *
 *                                                                      *
 ************************************************************************/
/***************************************************************************//**
 *
 * \file sxm_gfuel_database.c
 * \author Leslie French, Phillip Arnao
 * \date 8/20/2013
 * 
 * The baseline file for Fuel/CanFuel stations
 *
 * \page fuel_record "Fuel/CanFuel DB Structure
 *
 * The file is organized as a transaction file with an certain block size
 * defined by \ref FUEL_BLOCK_SIZE which has been defined by service
 * designed.
 *
 * \section fuel_root Fuel/CanFuel Root Block
 * The root block is 2048 4-byte entries, one per region.
 * 
 * Each entry is:
 * - \b offset of first data block : 2 bytes
 * - \b number of data blocks : 2 bytes
 * 
 * \section fuel_data_block Fuel/CanFuel Data Block(s)
 * 
 * The data blocks for each region comprise a header followed by a variable
 * number of variable length records. The index into the record is the FSUID
 * used to identify the station
 * 
 * \par Header
 *  - number of records in data block : 4 bytes
 *  - offset to record [number of records] * 4 bytes
 * \par Record
 *  - \b longitude in fixpoint : 4 bytes
 *  - \b latitude in fixpoint : 4 bytes
 *  - \b version of record : 2 bytes
 *  - \b amenity fields 1 : 2 bytes
 *  - \b amenity fields 2 : 2 bytes
 *  - \b phone : 5 bytes (4 bits per digit)
 *  - \b brand : nil-terminated string
 *  - \b station name : nil-terminated string
 *  - \b station address : nil-terminated string
 *  - \b city : nil-terminated string
 *  - \b state : nil-terminated string
 *  - \b zip : nil-terminated string
 *  - \b padding bytes: up to sizeof(unsigned int)
 *
 ******************************************************************************/

#include "sxm_gfuel_internal.h"

/***************************************************************************//**
 * De-initializes DB environment
 *
 * \param[in] service service instance
 *
 ******************************************************************************/
void sxm_gfuel_database_stop(FuelService *service) {

    ENTER_DBF("service: %p", service);

    if (service) {
        if (service->grid.dbfile) {
            DEBUG_DBF("version: %d", service->grid.db_version);
            sxm_tfile_close(service->grid.dbfile);
            service->grid.dbfile = NULL;
        }
    }

    LEAVE_DBF("");

    return;
}

/***************************************************************************//**
 * Restarts the Fuel(s) database.
 *
 * If the database file is updated (for example using a file delivered over RFD),
 * the grid library needs to refresh its copy of the data.
 * The \ref sxm_gfuel_database_restart routine reloads any data from the Fuel(s)
 * baseline file.
 *
 * \param[in] service service instance
 *
 * \retval SXM_E_OK Success
 * \retval SXM_E_NOENT TFile failed to open
 * \retval SXM_E_CORRUPT TFile corrupted or has unsupported schema
 * \retval SXM_E_PIPE Error reading data from the TFILE
 * \retval SXM_E_FAULT database never started
 *
 ********************************************************************************/
int sxm_gfuel_database_restart(FuelService *service) {
    SXMResultCode rc;

    ENTER_DBF("service: %p", service);

    if (NULL != service) {

        rc = sxm_grid_database_restart(&service->grid,
            service->aux.tfile_schema);
        if (rc == SXM_E_OK) {
            DEBUG_DBF("version: %d", service->grid.db_version);
        }
    }
    else {
        rc = SXM_E_FAULT;
    }

    LEAVE_DBF("%s", sxm_sdk_format_result(rc));
    return rc;
}
