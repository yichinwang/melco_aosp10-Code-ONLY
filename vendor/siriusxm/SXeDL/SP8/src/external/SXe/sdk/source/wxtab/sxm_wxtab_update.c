/************************************************************************
 *
 *            SXM_WXTAB_UPDATE.C
 *            ==================
 *
 *    Apply the update file to the saved database
 *
 ************************************************************************/

#define DEBUG_TAG "wxtab"

#include "sxm_wxtab_internal.h"

static WxTabService *service = NULL;

/*******************************************************************************
 *
 * Function    :  sxm_wxtab_update_start
 *
 * Description :  Contains the state machine for update processing
 *
 * Parameters  :
 *          1  :  rfd - RFD metadata
 *          2  :  pkt - input data
 *          3  :  pArg - User data pointer
 *
 * Returns     :
 *             :  SXM_E_OK - all good
 *             :  SXM_E_STATE - update in wrong state
 *             :  SXM_E_PIPE - cannot access a file
 *             :  SXM_E_UNSUPPORTED - unexpected or unsupported update format
 *
 ********************************************************************************/
int sxm_wxtab_update_start(const SXMRfdMetadata *rfd, SXMBitBuff *pkt, ptr pArg)
{
    int upd_version, baseline;
    byte version;
    int rc;

    UNUSED_VAR(pArg);

    if (NULL == service) {
        return SXM_E_STATE;
    }

    ENTER_UPD("rfd: %p", rfd);

    DEBUG_UPD("file %s: size %d with compression mode %d", rfd->name,
        rfd->size, (int)rfd->comp);

    service->rfd.success = FALSE;

    upd_version = sxm_wxtab_get_metadata_version(&rfd->name[0], &baseline);
    if (upd_version == -1) {
        ERROR_UPD("Unsupported update '%s'", &rfd->name[0]);
        LEAVE_UPD("%s", sxm_sdk_format_result(SXM_E_UNSUPPORTED));
        return SXM_E_UNSUPPORTED;
    }
    else {
        service->new_version = (uint)upd_version;
    }

    // Reading file version
    NEXT_TO(byte, version, WXTAB_RFD_VER_BITLEN);
    if (0 != pkt->err)
    {
        // looks like we cannot read anything from file
        ERROR_PKT("Failed to read Version");
        LEAVE_UPD("%s", sxm_sdk_format_result(SXM_E_PIPE));
        return SXM_E_PIPE;
    }
    else if (version != service->new_version)
    {
        // looks like something wrong with RFD file - its version is
        // different from name. We do not support such files.
        ERROR_UPD("Version in file and name are different (%u != %u)",
                  version, service->new_version);
        // looks like we cannot read anything from file
        LEAVE_UPD("%s", sxm_sdk_format_result(SXM_E_UNSUPPORTED));
        return SXM_E_UNSUPPORTED;
    }

    // Open the DB for update
    rc = sxm_wxtab_db_start_update(&service->db);
    if  (rc != SXM_E_OK)
    {
        ERROR_DBF("Failed to start DB update (%s)", sxm_sdk_format_result(rc));
        LEAVE_UPD("%s", sxm_sdk_format_result(SXM_E_PIPE));
        return SXM_E_PIPE;
    }

    LEAVE_UPD("%s", sxm_sdk_format_result(SXM_E_OK));
    return SXM_E_OK;
}

/*******************************************************************************
*
* Function    :  sxm_wxtab_update_apply
*
* Description :  Contains the state machine for update processing
*
* Parameters  :
*          1  :  rfd - RFD metadata
*          2  :  pArg - User data pointer
*
* Returns     :
*             :  SXM_E_OK - success
*             :  SXM_E_PIPE - DB writing failed
*
********************************************************************************/
int sxm_wxtab_update_apply(const SXMRfdMetadata *rfd, ptr pArg) {
    int rc = SXM_E_OK;

    UNUSED_VAR(pArg);

    ENTER_UPD("rfd: %p", rfd);

    if (service->rfd.success == TRUE) {
        rc = sxm_wxtab_db_complete_update(&service->db, service->new_version);
        if (rc == SXM_E_OK) {
            sxm_lli_rfd_set_db_updated(service->lli);

            EVENT_UPD("PROCESSED UPDATE: %s", &rfd->name[0]);
        }
        else {
            ERROR_DBF("Failed to complete DB update (%s)", sxm_sdk_format_result(rc));
        }
    }
    else {
        sxm_wxtab_db_reset_update(&service->db);
        ERROR_UPD("Update '%s' processing failed", &rfd->name[0]);
    }

    LEAVE_UPD("%s", sxm_sdk_format_result(rc));

    return rc;
}

/*******************************************************************************
*
* Function    :  sxm_wxtab_rfd_done
*
* Description :  This function is called to complete update after
*                RFD resources been released
*
* Parameters  :
*          1  :  rfd - RFD metadata
*          2  :  pArg - User data pointer
*
* Returns     : None
*
********************************************************************************/
void sxm_wxtab_rfd_done(const SXMRfdMetadata *rfd, ptr pArg) {

    UNUSED_VAR(pArg);
    UNUSED_VAR(rfd);

    /* make sure the LLI is ready to accept the messages */
    if ((service != NULL))
    {
        int rc;
        rc = sxm_lli_send_event(service->lli, NULL, WXTAB_RFD_DONE, 0);
        if (rc != SXM_E_OK)
        {
            ERROR_LLI("Failed to send WXTAB_RFD_DONE message, rc=%d", rc);
        }
    }
}

void sxm_wxtab_update_init(WxTabService *s)
{
    service = s;
    CALLR_UPD("s: %p", s);
}

void sxm_wxtab_update_uninit(void)
{
    CALLR_UPD("");
    service = NULL;
}

/***************************************************************************//**
 * Skips a single record in update bitstream
 *
 * \param[in,out] pkt Bitstream pointer
 * \param[in] utype Record update type
 * 
 * \retval SXM_E_OK Success
 * \retval SXM_E_ERROR Bitstream error
 ******************************************************************************/
static int skipRecord(SXMBitBuff *pkt, byte utype) {
    SKIP(WXTAB_RFD_LOCID_BITLEN); // locid

    if ((utype == WXTAB_UTYPE_NEW) || (utype == WXTAB_UTYPE_MODIFY)) {
        SKIP(1 /* flag */ + WXTAB_RFD_LOCLAT_BITLEN + WXTAB_RFD_LOCLON_BITLEN);
        BSKIP(BAUDOT_MODE_START_WITH_LETTERS);
        BSKIP(BAUDOT_MODE_START_WITH_LETTERS);
    }

    return (pkt->err == 0 ? SXM_E_OK : SXM_E_ERROR);
}

/*******************************************************************************
*
* Function    :  sxm_wxtab_update_process
*
* Description :  Contains the state machine for update processing
*
* Parameters  :
*          1  :  meta - RFD update metadata
*          2  :  pkt - input data
*          3  :  pArg - User data pointer
*
* Returns     :
*             :  SXM_E_OK - success
*             :  SXM_E_PIPE - DB writing failed
*
********************************************************************************/
int sxm_wxtab_update_process(const SXMRfdMetadata *meta, SXMBitBuff *pkt,
    ptr pArg)
{
    int rc = SXM_E_OK;

    UNUSED_VAR(meta);
    UNUSED_VAR(pArg);

    ENTER_UPD("");

    do
    {
        byte utype, state, locid;
        uint coord;
        WxTabDbLoadedState *loaded_state;
        WxTabDbState *state_data;

        while (SXM_E_OK == rc)
        {
            // reading type of record
            NEXT_TO(byte, utype, WXTAB_RFD_UTYPE_BITLEN);
            if (utype == WXTAB_UTYPE_EOF)
            {
                // this is the end
                rc = sxm_wxtab_db_store_update_changes(&service->db);
                if (rc != SXM_E_OK)
                {
                    ERROR_UPD("Failed to store update changes (%s)",
                              sxm_sdk_format_result(rc));
                    break;
                }
                service->rfd.success = TRUE;
                /* no more entries to process */
                rc = SXM_E_NOENT;
                break;
            }

            NEXT_TO(byte, state, WXTAB_RFD_STATE_BITLEN);

            if ((state > WXTAB_STATES_NUMBER_MAX) || (state == 0)) {
                WARN_UPD("Uknown state value %u received, skipping record.", state);
                rc = skipRecord(pkt, utype);
                if (rc != SXM_E_OK) {
                    ERROR_UPD("Failed to parse and skip reserved state %u data (%s)",
                        state, sxm_sdk_format_result(rc));
                    break;
                }

                continue;
            }

            rc = sxm_wxtab_db_load_updating_state(&service->db.upd, state, &loaded_state);
            if (rc == SXM_E_NOMEM)
            {
                // means that all session slots are filled
                // need to store the data and try once again
                DEBUG_DBF("All slots are filled, need to store changes "
                    "before continuing.");
                rc = sxm_wxtab_db_store_update_changes(&service->db);
                if (rc != SXM_E_OK)
                {
                    ERROR_UPD("Failed to store update changes (%s)",
                              sxm_sdk_format_result(rc));
                    break;
                }

                rc = sxm_wxtab_db_load_updating_state(&service->db.upd, state, &loaded_state);
            }

            if (rc != SXM_E_OK)
            {
                ERROR_DBF("Failed to load state %u from DB (%s)",
                          state, sxm_sdk_format_result(rc));
                // Loading failed, need to stop now
                break;
            }

            state_data = loaded_state->state_data;

            NEXT_TO(byte, locid, WXTAB_RFD_LOCID_BITLEN);

            switch (utype)
            {
                case WXTAB_UTYPE_DELETE:
                {
                    // just set the flags field to 0
                    state_data->locs[locid].flags = 0;
                }
                break;

                case WXTAB_UTYPE_NEW:
                case WXTAB_UTYPE_MODIFY:
                {
                    // Since new and modify contain the same amount of data,
                    // both cases could be combined together.
                    state_data->locs[locid].flags |=
                        (1 << WXTAB_LOCATION_FLAG_VALID);

                    // checking ski flag. Based on result, make changes
                    // in our flags
                    if (FLAG())
                    {
                        state_data->locs[locid].flags |= (byte)
                            (1 << WXTAB_LOCATION_FLAG_SKI);
                    }
                    else
                    {
                        state_data->locs[locid].flags &= (byte)
                            (~(1 << WXTAB_LOCATION_FLAG_SKI));
                    }

                    NEXT(coord, WXTAB_RFD_LOCLAT_BITLEN);
                    state_data->locs[locid].lat = sxm_fix_div(
                        (fix)coord, (fix)WXTAB_RFD_COORD_DELIMITER);

                    NEXT(coord, WXTAB_RFD_LOCLON_BITLEN);
                    state_data->locs[locid].lon = (-1) * sxm_fix_div(
                        (fix)coord, (fix)WXTAB_RFD_COORD_DELIMITER) -
                        sxm_fix_int(50);

                    BAUDOT(state_data->locs[locid].name,
                        BAUDOT_MODE_START_WITH_LETTERS, WXTAB_RFD_LNAME_MAX_LEN,
                        WXTAB_RFD_LNAME_MAX_LEN);

                    BAUDOT(state_data->locs[locid].icao,
                        BAUDOT_MODE_START_WITH_LETTERS, WXTAB_RFD_LCODE_MAX_LEN,
                        WXTAB_RFD_LCODE_MAX_LEN);
                }
                break;

                default:
                break;
            }

            if (0 != pkt->err)
            {
                rc = SXM_E_ERROR;
                break;
            }
        }

    } while (FALSE);

    LEAVE_UPD("%s", sxm_sdk_format_result(rc));

    return rc;
}
