/******************************************************************************/
/*                Copyright (c) Sirius XM Satellite Radio, Inc.               */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Satellite Radio, Inc.      */
/******************************************************************************/
/***************************************************************************//**
 * 
 * \file sxm_wxalerts_update.c
 * \author Leslie French, Alexander Pylchagin
 * \date 8/20/2013
 *
 * Apply the update file to the saved database for Weather And Security Alerts
 *
 ******************************************************************************/

#define DEBUG_TAG "wxalerts"

#include "sxm_wxalerts_internal.h"

/* Special debug macros */
#define SXM_WXALERTS_LOG_RFD_DATA_COMPLETE(_fileName, _updateVersion) \
    EVENT_UPD("PROCESSED UPDATE: %s (VERSION %u)", (_fileName), (uint)(_updateVersion))

/** A pointer to the service structure for WxAlerts.
 */
static WxaService *service = NULL;

/************************************************************************
 *                                                                      *
 *            Private Predefinitions                                    *
 *            ======================                                    *
 *                                                                      *
 ************************************************************************/

static SXMResultCode wxa_update_partition(WxaService *s,
                                          WxaUpdatePartDesc *par,
                                          SXMBitBuff *pkt);
static void wxa_update_cleanup(WxaService *s);

static SXMResultCode wxa_update_tbl_init(WxaUpdate *upd,
                                         WxaTable *table,
                                         const ushort idx_capacity);

static WxaUpdateTransaction *wxa_update_tbl_begin(WxaUpdateBuilder *bld);

static void wxa_update_tbl_end(WxaUpdateBuilder *bld,
                               WxaUpdateTransaction *tr);

static SXMResultCode wxa_update_tbl_commit(WxaUpdate *upd,
                                 WxaUpdateBuilder *bld,
                                 SXMTFileChain *chain
                                 );

static void wxa_update_tbl_put_idx(WxaUpdateBuilder *bld, int idx_rec);

static void wxa_update_tbl_remove_idx(WxaUpdateBuilder *bld, int idx_rec);

static SXMResultCode wxa_update_prepare(SXMBitBuff *pkt);

/***************************************************************************//**
 * Initialized update feature
 *
 * \param[in] s service instance
 *
 ******************************************************************************/
void sxm_wxa_update_init(WxaService *s)
{
    service = s;

    CALLR_UPD("s: %p", s);

    return;
}

/***************************************************************************//**
 * Entry function for update processing
 *
 * \param[in] rfd RFD metadata
 * \param[in] pkt RFD data
 * \param[in] pArg User data pointer
 *
 * \retval SXM_E_OK all good
 * \retval SXM_E_STATE update in wrong state
 * \retval SXM_E_NOMEM insufficient memory
 * \retval SXM_E_BAD_DB corrupted t-file
 * \retval SXM_E_PIPE cannot open RFD update file
 * \retval SXM_E_ERROR other error cases
 *
 ******************************************************************************/
int sxm_wxa_update_start(const SXMRfdMetadata *rfd, SXMBitBuff *pkt, ptr pArg)
{
    SXMResultCode rc = SXM_E_OK;

    UNUSED_VAR(pArg);

    if (NULL == service)
    {
        return SXM_E_STATE;
    }

    ENTER_UPD("File %s size %u with compression mode %d",
        &rfd->name[0], rfd->size, (int)rfd->comp);

    // Make sure the Updater's data is ready to be used
    if (NULL != service->upd)
    {
        DEBUG_UPD("This must not be initialized here");
        memset(service->upd, 0, sizeof(*service->upd));
    }
    else
    {
        service->upd = (WxaUpdate *)sxe_calloc(1U, sizeof(WxaUpdate));
        if (!service->upd)
        {
            ERROR_PAL("Failed to allocate WxaUpdate");
            rc = SXM_E_NOMEM;
        }
    }

    if (service->upd)
    {
        // Open the DB for update
        rc = sxm_wxa_db_start_update(&service->db);
        if (rc != SXM_E_OK)
        {
            PLOG_DBF("Failed to open DB for update (%s)",
                     sxm_sdk_format_result((int)rc));
            wxa_update_cleanup(service);
        }
        else
        {
            service->upd->db = &service->db.upd;
            service->upd->newver = (uint)strtol(&rfd->name[1], NULL, 10);
        }
    }

    if (rc != SXM_E_OK)
    {
        PLOG_UPD("Update start procedure unexpectedly failed (%s)",
                 sxm_sdk_format_result((int)rc));
    }
    else {
        rc = wxa_update_prepare(pkt);
        if (rc != SXM_E_OK) {
            wxa_update_cleanup(service);
        }
        else {
            WXA_DB_LOCK(&service->db);

            rc = (SXMResultCode)sxm_tfile_start(service->upd->db->pFile);
            if (rc != SXM_E_OK) {
                ERROR_DBF("Failed to start transaction (%s)",
                          sxm_sdk_format_result((int)rc));
                WXA_DB_UNLOCK(&service->db);

                wxa_update_cleanup(service);
            }
        }
    }

    LEAVE_UPD("%s", sxm_sdk_format_result((int)rc));

    return (int)rc;
}

/***************************************************************************//**
 * Apply update and deallocates resources
 *
 * \param[in] rfd RFD metadata
 * \param[in] pArg User data pointer
 *
 * \retval SXM_E_OK update processed successfully and can be removed
 * \retval SXM_E_STATE wrong state
 * \retval SXM_E_ERROR other error cases
 *
 ******************************************************************************/
int sxm_wxa_update_apply(const SXMRfdMetadata *rfd, ptr pArg)
{
    WxaUpdate *upd = service->upd;
    SXMResultCode rc = upd->rc;

    UNUSED_VAR(pArg);

    if (rc == SXM_E_NOENT)
    {
        /* Set database version */
        sxm_wxa_db_set_version(upd->db, upd->newver);

        /* Commit changes */
        rc = (SXMResultCode)sxm_tfile_commit(upd->db->pFile);
        if (rc == SXM_E_OK)
        {
            DEBUG_UPD("Restart the DB to let application use new data");
            (void)sxm_wxa_db_restart(service);
        }
        else
        {
            ERROR_DBF("Failed to commit (%s)", sxm_sdk_format_result((int)rc));
        }
    }
    else
    {
        (void)sxm_tfile_cancel(upd->db->pFile);
        DEBUG_UPD("Restart the DB to let application use possible newer data");
        (void)sxm_wxa_db_restart(service);
    }

    WXA_DB_UNLOCK(&service->db);

    DEBUG_UPD("Completed process with %s", sxm_sdk_format_result((int)rc));
    if (rc == SXM_E_OK)
    {
        SXM_WXALERTS_LOG_RFD_DATA_COMPLETE(&rfd->name[0], upd->newver);

        sxm_lli_rfd_set_db_updated(service->lli);
    }
    else
    {
        ERROR_UPD("Update '%s' processing failed (%s)",
            &rfd->name[0], sxm_sdk_format_result((int)rc));
    }

    wxa_update_cleanup(service);
    return (int)rc;
}

/***************************************************************************//**
 * This function is called to complete update after RFD resources been released
 *
 * \param[in] rfd RFD metadata
 * \param[in] pArg User data pointer
 *
 * \retval None
 *
 ******************************************************************************/
void sxm_wxa_rfd_done(const SXMRfdMetadata *rfd, ptr pArg)
{
    UNUSED_VAR(pArg);
    UNUSED_VAR(rfd);

    /* make sure the LLI is ready to accept the messages */
    if ((service != NULL))
    {
        int rc;
        rc = sxm_lli_send_event(service->lli, NULL, WXA_RFD_DONE, 0);
        if (rc != SXM_E_OK)
        {
            ERROR_LLI("Failed to send WXA_RFD_DONE message, rc=%d", rc);
        }
    }
    return;
}

/***************************************************************************//**
 * Processes the binary stream as database update 
 *
 * \param[in] rfd RFD metadata
 * \param[in] pkt RFD data
 * \param[in] pArg User data pointer
 *
 * \retval SXM_E_OK partition processed successfully
 * \retval SXM_E_STATE update in wrong state
 * \retval SXM_E_NOENT all partitions processed
 * \retval SXM_E_ERROR other error cases
 *
 ******************************************************************************/
int sxm_wxa_update_process(const SXMRfdMetadata *rfd, SXMBitBuff *pkt, ptr pArg)
{
    WxaUpdate *upd = service->upd;
    WxaUpdatePartDesc *par_desc;
    SXMStatus status;

    UNUSED_VAR(pArg);

    ENTER_UPD("rfd: %p, pkt: %p", rfd, pkt);

    (void)sxm_wxalerts_status(&status);
    if (status.service == SXM_SERVICE_STOPPING) {
        upd->rc = SXM_E_STATE;
        LEAVE_UPD("%s", sxm_sdk_format_result(SXM_E_STATE));
        return SXM_E_STATE;
    }

    /* check if all partitions are completed */
    if (upd->part_iter >= upd->partitions.count) {
        upd->rc = SXM_E_NOENT;
        LEAVE_UPD("%s", sxm_sdk_format_result(SXM_E_NOENT));
        return SXM_E_NOENT;
    }

    par_desc = &upd->partitions.items[upd->part_iter];

    /* Skip not needed update */
    if (par_desc->db_table != NULL)
    {
        upd->rc = wxa_update_partition(service, par_desc, pkt);
        if (upd->rc == SXM_E_NOENT)
        {
            DEBUG_UPD("Partition has no data for update");
            upd->rc = SXM_E_OK;
        }
        else if (upd->rc != SXM_E_OK)
        {
            ERROR_UPD("Failed to process partition (%s)",
                      sxm_sdk_format_result((int)upd->rc));
        }
    }
    else
    {
        DEBUG_UPD("Skipping partition #%d", (int)upd->part_iter);
    }

    upd->part_iter++;

    LEAVE_UPD("%s", sxm_sdk_format_result((int)upd->rc));
    return (int)upd->rc;
}

static SXMResultCode wxa_update_prepare(SXMBitBuff *pkt) {
    SXMResultCode rc = SXM_E_OK;
    ushort part_iter, part_applied = 0U;
    WxaUpdate *upd = service->upd;
    WxaUpdatePartDesc *par_desc;

    ENTER_UPD("pkt: %p", pkt);

    // Read out the header of the partition
    SKIP(WXA_RFD_FLAGS_BITLEN); // FLAGS

    // PARTITIONS
    NEXT_TO_ADD(ushort, upd->partitions.count, WXA_RFD_PARTITIONS_BITLEN, 1);

    // Allocate partition keepers
    upd->partitions.items = (WxaUpdatePartDesc *)
        sxe_calloc(upd->partitions.count, sizeof(WxaUpdatePartDesc));
    if (upd->partitions.items == NULL)
    {
        ERROR_PAL("Failed to allocate memory for partition descriptors");
        return SXM_E_NOMEM;
    }

    // Read out all partitions from the RFD
    for (par_desc = &upd->partitions.items[0], part_iter = 0U;
        part_iter < upd->partitions.count;
        ++part_iter, ++par_desc)
    {
        WxaUpdatePartition *updPart = &par_desc->partition;
        NEXT_TO(byte, updPart->cls, WXA_RFD_CLASS_BITLEN);

        NEXT_TO(byte, updPart->table, WXA_RFD_TAB_BITLEN);

        NEXT_TO(byte, updPart->lang, WXA_RFD_LANG_BITLEN);

        NEXT_TO(ushort, updPart->ver_min, WXA_RFD_VER_MIN_BITLEN);

        NEXT_TO(ushort, updPart->ver_update, WXA_RFD_UPDATE_VER_BITLEN);

        NEXT(updPart->par_index, WXA_RFD_PAR_INDEX_BITLEN);

        DEBUG_UPD("#%02d C%03dT%03dL%03d V%03d -> V%03d {offset %d byte(s)}",
            part_iter, updPart->cls, updPart->table,
            updPart->lang, updPart->ver_min,
            updPart->ver_update, updPart->par_index);

        // Check if the language is supported
        switch (updPart->lang) {
            case WXA_TFILE_LANG_ENGLISH:
            case WXA_TFILE_LANG_SPANISH:
            case WXA_TFILE_LANG_FRENCH:
                rc = SXM_E_OK;
                break;
            default:
                ERROR_UPD_EXT("SXM-1356799",
                    "Unsupported LANG: %u. Skip", (uint)updPart->lang);
                rc = SXM_E_INVAL;
                break;
        }

        if (rc == SXM_E_OK) {
            // Check if the class is supported
            switch (updPart->cls) {
                case WXA_TFILE_TABLE_CLASS_ALERT_TYPE:
                case WXA_TFILE_TABLE_CLASS_ALERT_LOCATION:
                case WXA_TFILE_TABLE_CLASS_PHRASE:
                    rc = SXM_E_OK;
                    break;
                default:
                    ERROR_UPD_EXT("SXM-1356797",
                        "Unsupported CLASS: %u. Skip", (uint)updPart->cls);
                    rc = SXM_E_INVAL;
                    break;
            }
        }

        if (rc == SXM_E_OK) {
            // Find the table for the partition
            rc = sxm_wxa_db_get_table(&service->db.upd,
                                      updPart->cls,
                                      updPart->table,
                                      updPart->lang,
                                      &par_desc->db_table);
            if (rc == SXM_E_NOENT)
            {
                DEBUG_UPD("Adding new table to the DB per protocol requirement");
                rc = sxm_wxa_db_add_table(&service->db.upd,
                                          updPart->cls,
                                          updPart->table,
                                          updPart->lang,
                                          &par_desc->db_table);
                if (rc == SXM_E_OK) {
                    DEBUG_UPD("New table C%03dT%03dL%03d has been added",
                              updPart->cls, updPart->table, updPart->lang);
                }
                else {
                    DEBUG_UPD("There is no more empty slots for new table, skip it");
                    rc = SXM_E_OK;
                }
                ++part_applied;
            }
            else if ((par_desc->db_table->version < updPart->ver_min) ||
                     (par_desc->db_table->version >= updPart->ver_update))
            {
                DEBUG_UPD("Skip. partition has nothing for version %d",
                    (int)par_desc->db_table->version);
                par_desc->db_table = NULL; // No need to process
            }
            else {
                ++part_applied;
            }
        }
    }

    LEAVE_UPD("%s", sxm_sdk_format_result(rc));

    return (part_applied > 0U) ? SXM_E_OK : SXM_E_NOENT;
}

/***************************************************************************//**
 * Helps to connect partition's item and certain field
 *
 * \param[in] par partition descriptor
 * \param[in] field field descriptor
 *
 ******************************************************************************/
static void wxa_update_field_atach(WxaUpdatePartDesc *par,
                                   WxaUpdateFieldDesc *field)
{
    DEBUG_UPD("");

    switch (par->db_table->cls)
    {
        case WXA_TFILE_TABLE_CLASS_ALERT_TYPE:
        {
            if (!strcmp(WXA_TFILE_CLASS0_ACODE, &field->db_field->name[0]))
            {
                field->fld = WXA_UPDATE_FIELD_REF_GET(WxaDBRowClass0, acode);
            }
            else if (!strcmp(WXA_TFILE_CLASS0_APRIORITY, &field->db_field->name[0]))
            {
                field->fld = WXA_UPDATE_FIELD_REF_GET(WxaDBRowClass0, apriority);
            }
            else if (!strcmp(WXA_TFILE_CLASS0_ATEXT, &field->db_field->name[0]))
            {
                field->fld = WXA_UPDATE_FIELD_REF_GET(WxaDBRowClass0, atext);
            }
            else if (!strcmp(WXA_TFILE_CLASS0_EXTREF, &field->db_field->name[0]))
            {
                field->fld = WXA_UPDATE_FIELD_REF_GET(WxaDBRowClass0, extref);
            }
            else
            {
                DEBUG_UPD("Field %s not supported for CLASS 0. Skip it", 
                    &field->db_field->name[0]);
            }
        }
        break;
        case WXA_TFILE_TABLE_CLASS_ALERT_LOCATION:
        {
            if (!strcmp(WXA_TFILE_CLASS1_TABINDEX, &field->db_field->name[0]))
            {
                field->fld = WXA_UPDATE_FIELD_REF_GET(WxaDBRowClass1, tabindex);
            }
            else if (!strcmp(WXA_TFILE_CLASS1_LCODE, &field->db_field->name[0]))
            {
                field->fld = WXA_UPDATE_FIELD_REF_GET(WxaDBRowClass1, lcode);
            }
            else if (!strcmp(WXA_TFILE_CLASS1_LTEXT, &field->db_field->name[0]))
            {
                field->fld = WXA_CLASS1_FLD_LTEXT;
            }
            else if (!strcmp(WXA_TFILE_CLASS1_EXTREF, &field->db_field->name[0]))
            {
                field->fld = WXA_CLASS1_FLD_EXTREF;
            }
            else if (!strcmp(WXA_TFILE_CLASS1_EXTTYPE, &field->db_field->name[0]))
            {
                field->fld = WXA_CLASS1_FLD_EXTTYPE;
            }
            else if (!strcmp(WXA_TFILE_CLASS1_LON, &field->db_field->name[0]))
            {
                field->fld = WXA_CLASS1_FLD_LON;
            }
            else if (!strcmp(WXA_TFILE_CLASS1_LAT, &field->db_field->name[0]))
            {
                field->fld = WXA_CLASS1_FLD_LAT;
            }
        }
        break;
        case WXA_TFILE_TABLE_CLASS_PHRASE:
        {
            if (!strcmp(WXA_TFILE_CLASS2_CPCODE, &field->db_field->name[0]))
            {
                field->fld = WXA_UPDATE_FIELD_REF_GET(WxaDBRowClass2, cpcode);
            }
            else if (!strcmp(WXA_TFILE_CLASS2_CPTEXT, &field->db_field->name[0]))
            {
                field->fld = WXA_UPDATE_FIELD_REF_GET(WxaDBRowClass2, cptext);
            }
            else
            {
                DEBUG_UPD("Field %s not supported for CLASS 2. Skip it", 
                    &field->db_field->name[0]);
            }
        }
        break;
    }
}

/***************************************************************************//**
 * Helps to connect partition's item and certain field
 *
 * \param[in] upd DB updater's descriptor
 * \param[in] par partition descriptor
 * \param[in] pkt bit-stream attached to update source
 *
 * \retval SXM_E_OK success
 * \retval SXM_E_NOMEM no memory to complete the call
 *
 ******************************************************************************/
static SXMResultCode wxa_update_partition_hdr(WxaUpdate *upd,
                                              WxaUpdatePartDesc *par,
                                              SXMBitBuff *pkt)
{
    SXMResultCode rc = SXM_E_OK;
    byte lb_iter;
    WxaUpdateFieldDesc *plb_iter;

    DEBUG_UPD("");

    NEXT_TO_ADD(byte, par->fields.count, WXA_RFD_LBNO_BITLEN, 1);

    par->fields.items = (WxaUpdateFieldDesc *)
        sxe_calloc(par->fields.count, sizeof(WxaUpdateFieldDesc));
    if (!par->fields.items)
    {
        ERROR_PAL("Failed to allocate memory for fields");
        rc = SXM_E_NOMEM;
        return rc;
    }

    // Read out field descriptors
    for (lb_iter = 0, plb_iter = par->fields.items;
         (lb_iter < par->fields.count) && (rc == SXM_E_OK);
         ++lb_iter, ++plb_iter)
    {
        NEXT_TO(byte, plb_iter->lbid, WXA_RFD_LBID_BITLEN);

        BAUDOT((char*)&upd->tmp_buff[0],
                      BAUDOT_MODE_START_WITH_LETTERS,
                      WXA_RFD_LBTXT_MAX, WXA_RFD_LBTXT_MAX);

        NEXT_TO(byte, plb_iter->dtype, WXA_RFD_DTYPE_BITLEN);

        NEXT_TO_ADD(ushort, plb_iter->lbsize, WXA_RFD_LBSIZE_BITLEN, 1);

        if (plb_iter->dtype == WXA_RFD_DTYPE_ARRAY)
        {
            NEXT_TO_ADD(byte, plb_iter->arrayno, WXA_RFD_ARRAYNO_BITLEN, 1);
        }

        DEBUG_UPD("%d -> %s TYPE %d, SIZE %d",
            plb_iter->lbid, &upd->tmp_buff[0],
            plb_iter->dtype, plb_iter->lbsize);

        // Check the field via DB
        rc = sxm_wxa_db_get_table_field(upd->db, par->db_table,
                                        plb_iter->lbid, &plb_iter->db_field);
        if (rc == SXM_E_NOENT)
        {
            DEBUG_UPD("Field has no reference in DB, "
                      "thus, don't apply update for it");
            rc = SXM_E_OK;
        }
        else
        {
            wxa_update_field_atach(par, plb_iter);
        }
    }

    return rc;
}

/***************************************************************************//**
 * Helps to allocate space for single field based with certain side in bytes
 *
 * \param[in] upd DB updater's descriptor
 * \param[in] s size in bytes to be allocated
 *
 * \return address of the memory block where \c s bytes are available
 *
 ******************************************************************************/
static void* wxa_update_allocate_field(WxaUpdate *upd, size_t s)
{
    void *result = upd->bld.p_row_data;
    const size_t aligned_s = WXA_ALIGNED(s);
    memset(result, 0, aligned_s);
    upd->bld.p_row_data += aligned_s;
    return result;
}

/***************************************************************************//**
 * Helps to read single fields from the update source
 *
 * \param[in] upd DB updater's descriptor
 * \param[in] pkt bit-stream attached to update source
 * \param[in] field the field descriptor to be read
 * \param[out] data reading result
 *
 * \retval SXM_E_OK success
 * \retval SXM_E_ERROR reading general error
 * \retval SXM_E_NOENT the bit-stream has no such field
 *
 ******************************************************************************/
static SXMResultCode wxa_update_read_field(WxaUpdate *upd, SXMBitBuff *pkt,
                                           const WxaUpdateFieldDesc *field,
                                           WxaUpdateFieldData *data)
{
    SXMResultCode rc;
    if (FLAG())
    {
        rc = SXM_E_OK;

        DEBUG_UPD("Reading field %s (%d)",
            ((field->db_field != NULL)? &field->db_field->name[0] : "(null)"),
            field->lbid);
        switch (field->dtype)
        {
            case WXA_RFD_DTYPE_INTEGER:
            {
                NEXT(data->v_int, field->lbsize);
                DEBUG_UPD("INTEGER %d", data->v_int);
            }
            break;
            case WXA_RFD_DTYPE_BAUDOT:
            case WXA_RFD_DTYPE_ISO8859_1:
            {
                size_t slen;
                data->v_str = (char*)upd->bld.p_row_data;

                if (field->dtype == WXA_RFD_DTYPE_BAUDOT)
                {
                    BAUDOT((char*)data->v_str,
                        BAUDOT_MODE_START_WITH_LETTERS,
                        field->lbsize + 1,  field->lbsize + 1);
                    DEBUG_UPD("BAUDOT %s", (const char*)upd->bld.p_row_data);
                }
                else
                {
                    CSTRING((char*)data->v_str, field->lbsize + 1);
                    DEBUG_UPD("ISO8859_1 %s", data->v_str);
                }
                slen = strlen(data->v_str) + 1;
                upd->bld.p_row_data += WXA_ALIGNED(slen);
            }
            break;
            case WXA_RFD_DTYPE_ARRAY:
            {
                data->v_array.values = (ushort*)((void*)upd->bld.p_row_data);
                NEXT_TO_ADD(ushort, data->v_array.count, field->lbsize, 1);

                if (data->v_array.count > field->arrayno)
                {
                    ERROR_UPD_EXT("SXM-1357042",
                        "Array has %u while max is %u",
                        (uint)data->v_array.count, (uint)field->arrayno);

                    rc = SXM_E_ERROR;
                }
                else
                {
                    ushort array_iter;
                    ushort *parray_iter;
                    size_t array_bytesize;
                    DEBUG_UPD("Reading %d item(s)", data->v_array.count);
                    for (array_iter = 0, parray_iter = data->v_array.values;
                         array_iter < data->v_array.count;
                         ++array_iter, ++parray_iter)
                    {
                        NEXT_TO(ushort, *parray_iter, field->lbsize);
                        DEBUG_UPD("item #%03d -> %u", array_iter, *parray_iter);
                    }
                    array_bytesize =
                        data->v_array.count * sizeof(*data->v_array.values); 
                    upd->bld.p_row_data +=
                        WXA_ALIGNED(array_bytesize);
                }
            }
            break;
            default:
            {
                ERROR_UPD_EXT("SXM-1356909",
                    "Unsupported data type %u", (uint)field->dtype);
                rc = SXM_E_ERROR;
            }
            break;
        }
        if ((rc == SXM_E_OK) && (pkt->err != 0)) {
            ERROR_UPD_EXT("SXM-1356161", "Failed to read label entry");
            rc = SXM_E_ERROR;
        }
    }
    else
    {
        DEBUG_UPD("Skipping field %s (%d)",
            ((field->db_field != NULL) ? &field->db_field->name[0] : "(null)"),
            field->lbid);
        rc = SXM_E_NOENT;
    }
    return rc;
}

/***************************************************************************//**
 * Checks the CLASS 0 fields
 *
 * \param[in] fld filed offset from \ref WxaDBRowClass0 start in bytes
 * \return TRUE all fields lay in with proper offset or FALSE otherwise
 *
 ******************************************************************************/
static BOOL wxa_update_cls0_check(size_t fld)
{
    return WXA_UPDATE_FIELD_REF_EQ(WxaDBRowClass0, acode, fld) ? TRUE : FALSE;
}

/***************************************************************************//**
 * Updates the CLASS 0 data structure
 *
 * \param[in] data peace of data for single column
 * \param[in] field field descriptor
 * \param[in] prow address of the object to be updated
 *
 ******************************************************************************/
static void wxa_update_cls0_update(const WxaUpdateFieldData *data,
                                   const WxaUpdateFieldDesc *field,
                                   void *prow)
{
    WxaDBRowClass0 *row = (WxaDBRowClass0*)prow;
    switch ((int)field->fld)
    {
        case (int)WXA_UPDATE_FIELD_REF_GET(WxaDBRowClass0, apriority):
            row->apriority = (byte)data->v_int;
            break;
        case (int)WXA_UPDATE_FIELD_REF_GET(WxaDBRowClass0, extref):
            row->extref = data->v_str;
            break;
        case (int)WXA_UPDATE_FIELD_REF_GET(WxaDBRowClass0, atext):
            row->atext = data->v_str;
            break;
    }
}

/***************************************************************************//**
 * Writes CLASS 0 data structure to the DB
 *
 * \param[in] tr active internal DB transaction
 * \param[in] prow address of the object to be written
 *
 ******************************************************************************/
static void wxa_update_cls0_write(WxaUpdateTransaction *tr,
                                  const void *prow)
{
    const WxaDBRowClass0 *row = (const WxaDBRowClass0*)prow;
    sxm_tstream_put(tr->stream, row->apriority);
    WXA_TBL_STR(tr, row->atext);
    WXA_TBL_STR(tr, row->extref);
}

/***************************************************************************//**
 * Updates the CLASS 1 data structure 
 *
 * \param[in] upd DB updater's descriptor
 * \param[in] data peace of data for single column
 * \param[in] field field descriptor
 * \param[in] row address of the object to be updated
 *
 ******************************************************************************/
static void wxa_update_cls1_update(WxaUpdate *upd,
                                   const WxaUpdateFieldData *data,
                                   const WxaUpdateFieldDesc *field,
                                   WxaDBRowClass1 *row)
{
    switch ((int)field->fld)
    {
        case WXA_CLASS1_FLD_LTEXT:
            row->ltext = data->v_str;
            break;
        case WXA_CLASS1_FLD_EXTREF:
            row->extref = data->v_str;
            break;
        case WXA_CLASS1_FLD_EXTTYPE:
            row->exttype = data->v_str;
            break;
        case WXA_CLASS1_FLD_LAT:
        case WXA_CLASS1_FLD_LON:
        {
            ushort val_iter;
            const ushort *pval_iter;
            SXMFixPoint *ppoint_iter;
            if (!row->bb)
            {
                row->bb =
                    (SXMFixMBR*)wxa_update_allocate_field(upd, sizeof(*row->bb));
            }
            row->points_count = data->v_array.count;
            if (!row->points)
            {
                row->points =
                    (SXMFixPoint*)wxa_update_allocate_field(
                        upd, sizeof(*row->points) * row->points_count);
            }
            for(val_iter = 0, pval_iter = &data->v_array.values[0],
                ppoint_iter = row->points;
                val_iter < data->v_array.count;
                ++val_iter, ++pval_iter, ++ppoint_iter)
            {
#ifndef SXM_DEBUG_PRODUCTION
                int whole, frac;
#endif
                if ((int)field->fld == WXA_CLASS1_FLD_LAT)
                {
                    // Convert LAT
                    ppoint_iter->lat = WXA_RFD_LAT_TO_DB(*pval_iter);
#ifndef SXM_DEBUG_PRODUCTION
                    sxm_fix_printable(ppoint_iter->lat, &whole, &frac);
                    DEBUG_UPD(": LAT #%04u -> %d.%05d", val_iter, whole, frac);
#endif
                    // Update BB's LAT
                    if (!row->bb->ll.lat ||
                         row->bb->ll.lat > ppoint_iter->lat)
                    {
                        row->bb->ll.lat = ppoint_iter->lat;
                    }
                    if (!row->bb->ur.lat ||
                         row->bb->ur.lat < ppoint_iter->lat)
                    {
                        row->bb->ur.lat = ppoint_iter->lat;
                    }
                }
                else
                {
                    // Convert LON
                    ppoint_iter->lon = WXA_RFD_LON_TO_DB(*pval_iter);
#ifndef SXM_DEBUG_PRODUCTION
                    sxm_fix_printable(ppoint_iter->lon, &whole, &frac);
                    DEBUG_UPD(": LON #%04u -> %d.%05d", val_iter, whole, frac);
#endif
                    // Update BB's LON
                    if (!row->bb->ll.lon ||
                         row->bb->ll.lon > ppoint_iter->lon)
                    {
                        row->bb->ll.lon = ppoint_iter->lon;
                    }
                    if (!row->bb->ur.lon ||
                         row->bb->ur.lon < ppoint_iter->lon)
                    {
                        row->bb->ur.lon = ppoint_iter->lon;
                    }
                }
            }
        }
    }
}

/***************************************************************************//**
 * Writes CLASS 1 data structure to the DB
 *
 * \param[in] tr active internal DB transaction
 * \param[in] table table id
 * \param[in] row address of the object to be written
 *
 ******************************************************************************/
static void wxa_update_cls1_write(WxaUpdateTransaction *tr,
                                  byte table,
                                  const WxaDBRowClass1 *row)
{
    if (table == WXA_TFILE_LOCATION_TID_RIVER_GAGE)
    {
        WXA_TBL_BLOB(tr, row->points, sizeof(*row->points));
    }
    else
    {
        const uint count = row->points_count;
        WXA_TBL_BLOB(tr, row->bb, sizeof(*row->bb));
        sxm_tstream_put(tr->stream, count);
        WXA_TBL_BLOB(tr, row->points, sizeof(*row->points) * row->points_count);
    }
    WXA_TBL_STR(tr, row->ltext);
    WXA_TBL_STR(tr, row->extref);
    WXA_TBL_STR(tr, row->exttype);
}

/***************************************************************************//**
 * Commits changes of CLASS 1 data structure to the DB
 *
 * \param[in] s service instance
 * \param[in] upd DB updater's descriptor
 * \param[in] desc CLASS 1 table descriptor
 * \param[in] region_desc CLASS 1 region location descriptor
 * \param[in] tabindex region within the table
 * \param[in] bb location bounding box
 *
 ******************************************************************************/
static SXMResultCode wxa_update_cls1_commit(WxaService *s,
                                            WxaUpdate *upd,
                                            WxaLocationTableDesc *desc,
                                            WxaLocationRegDesc *region_desc,
                                            ushort tabindex,
                                            const SXMFixMBR *bb)
{
    WxaLocationTableIdx *idx;
    ushort idx_iter;
    WxaDBRowClass1 row;
    SXMResultCode rc;

    // Move rows from current DB to new one
    for (idx_iter = 0; idx_iter < upd->bld.orig_idx_count; ++idx_iter)
    {
        if ( /* has not been deleted */
            (upd->bld.idx_delete.raw[idx_iter] != WXA_TFILE_INDEX_INVALID_2B) &&
             /* has not been added or updated */
            (upd->bld.idx.raw[idx_iter] == WXA_TFILE_INDEX_INVALID_2B))
        {
            rc = sxm_wxa_db_query_cls1(&s->db, &s->db.upd, upd->bld.table->table,
                    upd->bld.table->lang, tabindex, idx_iter, &row, &desc, &region_desc);
            if (rc == SXM_E_OK)
            {
                WxaUpdateTransaction *tr;
                DEBUG_UPD("Move row #%d", (int)idx_iter);
                tr = wxa_update_tbl_begin(&upd->bld);
                wxa_update_cls1_write(tr, upd->bld.table->table, &row);
                wxa_update_tbl_put_idx(&upd->bld, idx_iter);
                wxa_update_tbl_end(&upd->bld, tr);
            }
        }
    }

    rc = wxa_update_tbl_commit(upd, &upd->bld,
                               (region_desc ? region_desc->chain : NULL));
    if (rc == SXM_E_OK)
    {
        SXMFixMBR *mbr;
        SXMFixMBR nullMbr = {{(fix)0, (fix)0}, {(fix)0, (fix)0}};
        idx = &desc->hdr->idx[tabindex];
        mbr = &idx->bounding_box;
        idx->block1st = upd->bld.table->block_1st;
        idx->blockCount = upd->bld.table->block_count;
        idx->content_offset = upd->bld.table->content_offset;
        idx->idx_rec_count = upd->bld.table->idx_rec_count;
        if (memcmp(&nullMbr, &idx->bounding_box, sizeof(SXMFixMBR)) == 0)
        {
            // The first MBR
            *mbr = *bb;
            // Expand the BB by ~0.0001 of degree to compensate
            // calculate and float-to-fix conversation
            if (mbr->ll.lat > WXA_RFD_COMPENSATION) {
                mbr->ll.lat -= WXA_RFD_COMPENSATION;
            }
            if (mbr->ll.lon > WXA_RFD_COMPENSATION) {
                mbr->ll.lon -= WXA_RFD_COMPENSATION;
            }
            mbr->ur.lat += WXA_RFD_COMPENSATION;
            mbr->ur.lon += WXA_RFD_COMPENSATION;
        }
        else
        {
            // Make sure the new one and old one are covered by the same
            // bounding box expending those edges where new value is applying.
            if (mbr->ll.lat > bb->ll.lat) {
                mbr->ll.lat = bb->ll.lat;
                if (mbr->ll.lat > WXA_RFD_COMPENSATION) { 
                    mbr->ll.lat -= WXA_RFD_COMPENSATION;
                }
            }
            if (mbr->ll.lon > bb->ll.lon) {
                mbr->ll.lon = bb->ll.lon;
                if (mbr->ll.lon > WXA_RFD_COMPENSATION) {
                    mbr->ll.lon -= WXA_RFD_COMPENSATION;
                }
            }
            if (mbr->ur.lat < bb->ur.lat) {
                mbr->ur.lat = bb->ur.lat + WXA_RFD_COMPENSATION;
            }
            if (mbr->ur.lon < bb->ur.lon) {
                mbr->ur.lon = bb->ur.lon + WXA_RFD_COMPENSATION;
            }
        }
    }
    return rc;
}

/***************************************************************************//**
 * Check the CLASS 2 fields 
 *
 * \param[in] fld filed offset from \ref WxaDBRowClass2 start in bytes
 * \return TRUE all fields lay in with proper offset or FALSE otherwise 
 *
 ******************************************************************************/
static BOOL wxa_update_cls2_check(size_t fld)
{
    return WXA_UPDATE_FIELD_REF_EQ(WxaDBRowClass2, cpcode, fld) ? TRUE : FALSE;
}

/***************************************************************************//**
 * Updates the CLASS 2 data structure 
 *
 * \param[in] data peace of data for single column
 * \param[in] field field descriptor
 * \param[in] prow address of the object to be updated
 *
 ******************************************************************************/
static void wxa_update_cls2_update(const WxaUpdateFieldData *data,
                                   const WxaUpdateFieldDesc *field,
                                   void *prow)
{
    if (WXA_UPDATE_FIELD_REF_EQ(WxaDBRowClass2, cptext, field->fld))
    {
        ((WxaDBRowClass2*)prow)->cptext = data->v_str;
    }
}

/***************************************************************************//**
 * Writes CLASS 2 data structure to the DB
 *
 * \param[in] tr active internal DB transaction
 * \param[in] prow address of the object to be written
 *
 ******************************************************************************/
static void wxa_update_cls2_write(WxaUpdateTransaction *tr,
                                  const void *prow)
{
    WXA_TBL_STR(tr, ((const WxaDBRowClass2*)prow)->cptext);
}

/***************************************************************************//**
 * Helps to do the update for dictionary-like tables (CLASS 0 and CLASS 2)
 *
 * \param[in] s service instance
 * \param[in] par partition descriptor
 * \param[in] pkt update data bit-stream
 * \param[in] prow data structure of CLASS 0 or CLASS 2
 * \param[in] prow_size size of the memory addressed by \p prow
 * \param[in] fCheck corresponded to \c prow check routine
 * \param[in] fQuery corresponded to \c prow data query routine
 * \param[in] fUpdate corresponded to \c prow data update routine
 * \param[in] fWrite corresponded to \c prow data write routine
 * \param[out] chain corresponding t-file chain
 *
 * \retval SXM_E_OK success
 * \retval SXM_E_ERROR general execution error
 *
 ******************************************************************************/
static SXMResultCode wxa_update_partition_dict(WxaService *s, WxaUpdatePartDesc *par,
                                     SXMBitBuff *pkt, void *prow, size_t prow_size,
                                     WXA_UPDATE_DICT_CHECK fCheck,
                                     WXA_UPDATE_DICT_QUERY fQuery,
                                     WXA_UPDATE_DICT_UPDATE fUpdate,
                                     WXA_UPDATE_DICT_WRITE fWrite,
                                     const WxaDictTableDesc **ppDesc)
{
    SXMResultCode rc;
    WxaUpdateTransaction *tr;
    WxaUpdate *upd = s->upd;
    const WxaDictTableDesc *desc = NULL;
    ushort idx;

    DEBUG_UPD("");

    if (!fCheck(par->fields.items[0].fld)) {
        ERROR_UPD("Invalid the first field type for CLASS %d", par);
        return SXM_E_ERROR;
    }

    // Pick up the description if it has been provided
    if (ppDesc && *ppDesc) {
        desc = *ppDesc;
    }

    do {
        WxaUpdateFieldData data;
        WXA_RFD_UPDATE_ACTION utypea;

        NEXT_TO(WXA_RFD_UPDATE_ACTION, utypea, WXA_RFD_UTYPEA_BITLEN);

        DEBUG_UPD("Action is %d", (int)utypea);

        if (utypea == WXA_RFD_UPDATE_EOL) {
            DEBUG_UPD("EOL detected");
            break;
        }

        tr = wxa_update_tbl_begin(&upd->bld);

        // Read the idx
        wxa_update_read_field(upd, pkt, &par->fields.items[0], &data);
        idx = (ushort)data.v_int;

        if (utypea == WXA_RFD_UPDATE_DELETE) {
            DEBUG_UPD("Remove %d", (int)idx);
            wxa_update_tbl_remove_idx(&upd->bld, idx);
        }
        else if ((utypea == WXA_RFD_UPDATE_NEW) ||
                 (utypea == WXA_RFD_UPDATE_MODIFY)) {
            byte field_iter = 1;
            WxaUpdateFieldDesc *field = &par->fields.items[field_iter];

            // Init the data holder
            memset(prow, 0, prow_size);

            // Find the record if it may exist inside the original DB
            if (idx < s->upd->bld.orig_idx_count) {
                fQuery(&s->db, &s->db.upd, par->db_table->table,
                    par->db_table->lang, idx, prow, &desc);
            }

            for (;field_iter < par->fields.count; ++field_iter, ++field) {
                rc = wxa_update_read_field(upd, pkt, field, &data);
                if (rc == SXM_E_OK) {
                    fUpdate(&data, field, prow);
                }
            }

            // Write the ROW data
            fWrite(tr, prow);

            wxa_update_tbl_put_idx(&upd->bld, idx);
        }
        wxa_update_tbl_end(&upd->bld, tr);

    } while (!pkt->err);

    /* Move rows from current DB to new one if the table is not the new one */
    for (idx = 0; idx < upd->bld.orig_idx_count; ++idx) {
        if ( /* has not been deleted */
            (upd->bld.idx_delete.raw[idx] != WXA_TFILE_INDEX_INVALID_2B) &&
            /* has not been added or updated */
            (upd->bld.idx.raw[idx] == WXA_TFILE_INDEX_INVALID_2B))
        {
            rc = (SXMResultCode)
                fQuery(&s->db, &s->db.upd, par->db_table->table,
                       par->db_table->lang, idx, prow, &desc);
            if (rc == SXM_E_OK) {
                DEBUG_UPD("Move row #%d", (int)idx);
                tr = wxa_update_tbl_begin(&upd->bld);
                fWrite(tr, prow);
                wxa_update_tbl_put_idx(&upd->bld, idx);
                wxa_update_tbl_end(&upd->bld, tr);
            }
        }
    }

    // Populate the chain
    if (ppDesc && desc) {
        *ppDesc = desc;
    }

    return SXM_E_OK;
}

/***************************************************************************//**
 * Performs DB update by single partition's content
 *
 * \param[in] s service instance
 * \param[in] par partition descriptor
 * \param[in] pkt update data bit-stream
 *
 * \retval SXM_E_OK success
 * \retval SXM_E_ERROR general execution error
 *
 ******************************************************************************/
static SXMResultCode wxa_update_partition_content(WxaService *s,
                                        WxaUpdatePartDesc *par,
                                        SXMBitBuff *pkt)
{
    SXMResultCode rc = SXM_E_OK;
    WxaUpdate *upd = s->upd;

    DEBUG_UPD("");

    if (par->db_table->cls == WXA_TFILE_TABLE_CLASS_ALERT_LOCATION)
    {
        WxaLocationTableDesc *loc_desc;
        rc = sxm_wxa_db_get_loc(&s->db, &s->db.upd,
                                par->db_table->table,
                                par->db_table->lang, &loc_desc);
        if (rc != SXM_E_OK) {
            ERROR_DBF("Failed to load descriptor (%s)",
                      sxm_sdk_format_result(rc));
        }
        else {
            int tabindex_latest = -1;
            BOOL firstBBExists = FALSE;
            WxaTable fakeTable;
            SXMFixMBR fakeTableBB;
            WxaLocationRegDesc *reg_loc = NULL;

            memset(&fakeTable, 0, sizeof(fakeTable));
            memset(&fakeTableBB, 0, sizeof(fakeTableBB));

            do {
                WxaUpdateFieldData data;
                WxaUpdateTransaction *tr;
                WxaDBRowClass1 row, row1;
                ushort idx1, idx2;
                WXA_RFD_UPDATE_ACTION utypea;

                NEXT_TO(WXA_RFD_UPDATE_ACTION, utypea, WXA_RFD_UTYPEA_BITLEN);
                DEBUG_UPD("Action is %d", (int)utypea);
                if (utypea == WXA_RFD_UPDATE_EOL) {
                    DEBUG_UPD("EOL detected");
                    break;
                }

                // Read the idx
                rc = wxa_update_read_field(upd, pkt, &par->fields.items[0], &data);
                if (rc != SXM_E_OK) {
                    ERROR_UPD("Failed reading idx1 (%s)",
                              sxm_sdk_format_result((int)rc));
                    break;
                }
                idx1 = (ushort)data.v_int;
                rc = wxa_update_read_field(upd, pkt, &par->fields.items[1], &data);
                if (rc != SXM_E_OK) {
                    ERROR_UPD("Failed reading idx2 (%s)",
                              sxm_sdk_format_result((int)rc));
                    break;
                }
                idx2 = (ushort)data.v_int;

                if (tabindex_latest != idx1) {
                    WxaLocationTableIdx *idx;

                    if (tabindex_latest != -1) {
                        rc = wxa_update_cls1_commit(s, upd, loc_desc, reg_loc,
                                                    (ushort)tabindex_latest,
                                                    &fakeTableBB);
                        if (rc != SXM_E_OK) {
                            ERROR_DBF("Failed to commit table %d", tabindex_latest);
                            break;
                        }
                        firstBBExists = FALSE;
                    }

                    tabindex_latest = idx1 % WXA_TFILE_LOCATION_REGIONS_MAX;
                    reg_loc = NULL;

                    // Load the region location from here
                    rc = sxm_wxa_db_get_loc_reg(&s->db, &s->db.upd, loc_desc,
                                                (ushort)tabindex_latest, &reg_loc);
                    if (rc == SXM_E_NOENT) {
                        DEBUG_DBF("Seems like a new area is requested");
                        rc = SXM_E_OK;
                    }
                    else if (rc != SXM_E_OK) {
                        ERROR_DBF("Failed to load region %d", tabindex_latest);
                        break;
                    }

                    idx = &loc_desc->hdr->idx[tabindex_latest];
                    memset(&fakeTable, 0, sizeof(fakeTable));
                    memset(&fakeTableBB, 0, sizeof(fakeTableBB));
                    fakeTable.block_1st = idx->block1st;
                    fakeTable.block_count = idx->blockCount;
                    fakeTable.content_offset = idx->content_offset;
                    fakeTable.idx_rec_count = idx->idx_rec_count;
                    fakeTable.table = par->db_table->table;
                    fakeTable.lang = par->db_table->lang;
                    wxa_update_tbl_init(upd, &fakeTable, WXA_UPDATE_IDX_MAX);
                }

                // Start transaction
                tr = wxa_update_tbl_begin(&upd->bld);

                if (utypea == WXA_RFD_UPDATE_DELETE) {
                    wxa_update_tbl_remove_idx(&upd->bld, idx2);
                }
                else if ((utypea == WXA_RFD_UPDATE_NEW) ||
                         (utypea == WXA_RFD_UPDATE_MODIFY)) {
                    ushort fld_iter;
                    WxaUpdateFieldDesc *pfld_iter;

                    memset(&row1, 0, sizeof(row1));
                    memset(&row, 0, sizeof(row));

                    // Try to query the record which may exist inside the original table
                    if (idx2 < upd->bld.orig_idx_count) {
                        if (sxm_wxa_db_query_cls1(&s->db, &s->db.upd, fakeTable.table,
                                fakeTable.lang, (ushort)tabindex_latest,
                                idx2, &row, &loc_desc, &reg_loc) == SXM_E_OK) {
                            row1.extref = row.extref;
                            row1.exttype = row.exttype;
                            row1.ltext = row.ltext;
                        }
                    }

                    fld_iter = 2;
                    pfld_iter = &par->fields.items[fld_iter];
                    for (; fld_iter < par->fields.count; ++fld_iter, ++pfld_iter) {
                        SXMResultCode intRc = wxa_update_read_field(upd, pkt, pfld_iter, &data);
                        if (intRc == SXM_E_OK) {
                            // Update corresponded field
                            wxa_update_cls1_update(upd, &data, pfld_iter, &row1);
                        }
                        else if (intRc != SXM_E_NOENT) {
                            ERROR_UPD("Failed to read the field (%s)",
                                      sxm_sdk_format_result((int)intRc));
                            rc = intRc;
                            break;
                        }
                    }
                    if (rc != SXM_E_OK) {
                        ERROR_UPD("Stopping update process (%s)",
                                  sxm_sdk_format_result((int)rc));
                        break;
                    }

                    if (!row1.bb) {
                        if (!row.bb) {
                            row.bb =
                                (SXMFixMBR*)wxa_update_allocate_field(upd, sizeof(*row.bb));
                        }
                        row1.bb = row.bb;
                        row1.points_count = row.points_count;
                        row1.points = row.points;
                    }

                    wxa_update_cls1_write(tr, fakeTable.table, &row1);
                    wxa_update_tbl_put_idx(&upd->bld, idx2);
                    /* Update region bounding box if needed */
                    if (firstBBExists == FALSE) {
                        fakeTableBB = *row1.bb;
                        firstBBExists = TRUE;
                    }
                    else {
                        fakeTableBB.ll.lat = MIN(row1.bb->ll.lat, fakeTableBB.ll.lat);
                        fakeTableBB.ll.lon = MIN(row1.bb->ll.lon, fakeTableBB.ll.lon);
                        fakeTableBB.ur.lat = MAX(row1.bb->ur.lat, fakeTableBB.ur.lat);
                        fakeTableBB.ur.lon = MAX(row1.bb->ur.lon, fakeTableBB.ur.lon);
                    }
                }
                wxa_update_tbl_end(&upd->bld, tr);
            } while (!pkt->err);

            if ((rc == SXM_E_OK) && (tabindex_latest != -1)) {
                rc = wxa_update_cls1_commit(s, upd, loc_desc, reg_loc,
                    (ushort)tabindex_latest, &fakeTableBB);
            }

            if (rc == SXM_E_OK) {
                SXMTFileChain *chain = NULL;
                // Reallocate the INDEX block for the table
                rc = (SXMResultCode)sxm_tfile_alloc(upd->db->pFile,
                        (uint)WXA_LOCATION_TABLE_HEADER_MAX_BLOCKS(upd->db->pFile), &chain);
                if (rc == SXM_E_OK) {
                    int intRc;
                    intRc = sxm_tfile_write(upd->db->pFile, chain,
                            sxm_tfile_chain_count(chain), loc_desc->hdr);
                    if (intRc == sxm_tfile_chain_count(chain)) {
                        if (loc_desc->hdrChain) {
                            rc = (SXMResultCode)sxm_tfile_free(upd->db->pFile, loc_desc->hdrChain);
                        }
                        else {
                            DEBUG_UPD("No blocks to release for the table's header");
                            rc = SXM_E_OK;
                        }

                        if (rc != SXM_E_OK) {
                            ERROR_UPD("Failed to release blocks for table's header");
                        }
                        else {
                            // Update table's version within the root-block
                            par->db_table->block_1st = sxm_tfile_chain_start(chain);
                            par->db_table->block_count = sxm_tfile_chain_count(chain);
                            par->db_table->version = par->partition.ver_update;
                            DEBUG_UPD(": new table version is %d",
                                (int)par->db_table->version);
                        }
                    }
                    else {
                        ERROR_DBF("Failed to write %u block(s)"
                                  " for the table's header",
                                  sxm_tfile_chain_count(chain));
                        rc = SXM_E_PIPE;
                    }
                    // Release the chain
                    sxm_tfile_chain_free(chain);
                }
                else {
                    ERROR_DBF("Failed to allocate %u block(s) for the table's header",
                              WXA_LOCATION_TABLE_HEADER_MAX_BLOCKS(upd->db->pFile));
                }
            }
        }
    }
    else
    {
        const WxaDictTableDesc *desc = NULL;

        rc = sxm_wxa_db_get_dict(&s->db, &s->db.upd,
                                 par->db_table->cls,
                                 par->db_table->table,
                                 par->db_table->lang, &desc);
        if (rc != SXM_E_OK) {
            ERROR_DBF("Unable to find dictionary (%s)",
                      sxm_sdk_format_result((int)rc));
        }
        else {
            wxa_update_tbl_init(upd, par->db_table, WXA_UPDATE_IDX_MAX);

            if (par->db_table->cls == WXA_TFILE_TABLE_CLASS_ALERT_TYPE)
            {
                WxaDBRowClass0 row;
                rc = wxa_update_partition_dict(s, par, pkt, &row, sizeof(row),
                    wxa_update_cls0_check,
                    (WXA_UPDATE_DICT_QUERY)sxm_wxa_db_query_cls0,
                    wxa_update_cls0_update,
                    wxa_update_cls0_write,
                    &desc);
            }
            else
            {
                WxaDBRowClass2 row;
                rc = wxa_update_partition_dict(s, par, pkt, &row, sizeof(row),
                    wxa_update_cls2_check,
                    (WXA_UPDATE_DICT_QUERY)sxm_wxa_db_query_cls2,
                    wxa_update_cls2_update,
                    wxa_update_cls2_write,
                    &desc);
            }
        }
        if (rc == SXM_E_OK)
        {
            rc = wxa_update_tbl_commit(upd, &upd->bld, desc->chain);
            if (rc == SXM_E_OK)
            {
                // Update table's version
                par->db_table->version = par->partition.ver_update;
                DEBUG_UPD("New table version is %d", (int)par->db_table->version);
            }
            else
            {
                ERROR_DBF("Failed to commit update CLS %d, TBL %d, LANG %d, VER %d (%s)",
                    par->db_table->cls, par->db_table->table, par->db_table->lang,
                    par->db_table->version, sxm_sdk_format_result((int)rc));
            }
        }
    }

    return rc;
}

/***************************************************************************//**
 * Performs DB update by single partition
 *
 * \param[in] s service instance
 * \param[in] par partition descriptor
 * \param[in] pkt update data bit-stream
 *
 * \retval SXM_E_OK success
 * \retval SXM_E_ERROR general execution error
 *
 ******************************************************************************/
static SXMResultCode wxa_update_partition(WxaService *s,
                                          WxaUpdatePartDesc *par,
                                          SXMBitBuff *pkt)
{
    SXMResultCode rc;

    rc = (SXMResultCode)sxm_bitbuff_seek(pkt, par->partition.par_index);
    if (rc == SXM_E_OK) {
        rc = wxa_update_partition_hdr(s->upd, par, pkt);
        if (rc != SXM_E_OK) {
            ERROR_UPD("Failed to process partition header(%s)",
                      sxm_sdk_format_result((int)rc));
        }
        else {
            rc = wxa_update_partition_content(s, par, pkt);
            if (rc != SXM_E_OK) {
                ERROR_UPD("Failed to process partition content (%s)",
                          sxm_sdk_format_result((int)rc));
            }
        }

        // Release memory if allocated
        if (par->fields.items) {
            sxe_free(par->fields.items);
            par->fields.items = NULL;
            par->fields.count = 0;
        }
    }
    else {
        ERROR_UPD("Failed to set up stream for partition (%s)",
                  sxm_sdk_format_result((int)rc));
    }

    return rc;
}

/***************************************************************************//**
 * Cleanups all resources allocated to update feature
 *
 * \param[in] s service instance
 *
 ******************************************************************************/
static void wxa_update_cleanup(WxaService *s)
{
    DEBUG_UPD("s: %p", s);
    if (s->upd) {
        WxaUpdate *upd = s->upd;

        sxm_tstream_destroy(upd->bld.stream);
        sxm_wxa_db_stop_update(&s->db);
        if (upd->partitions.items) {
            sxe_free(upd->partitions.items);
        }
        sxe_free(upd);
        s->upd = NULL;
    }
}

/***************************************************************************//**
 * Initializes single table update
 *
 * \param[in] builder update builder instance
 * \param[in] buffer intermediate buffer
 * \param[in] table the reference to the table descriptor which is being updated
 * \param[in] idx_capacity define max index capacity
 *
 ******************************************************************************/
static SXMResultCode wxa_update_tbl_init(WxaUpdate *upd,
                                         WxaTable *table,
                                         const ushort idx_capacity)
{
    SXMResultCode rc;
    WxaUpdateBuilder *builder = &upd->bld;
    DEBUG_UPD("Init with %d index(s)", (int)idx_capacity);

    /* TABLE */
    builder->table = table;
     
    /* INDEX */
    builder->orig_idx_count = builder->table->idx_rec_count;
    builder->table->idx_rec_count = 0; // Pretend nothing inside
    builder->idx_delete.capacity = idx_capacity;
    builder->idx_delete.raw = (ushort*)((void*)&upd->tmp_buff[0]);
    builder->idx.capacity = idx_capacity;
    builder->idx.raw = (ushort*)((void*)(&upd->tmp_buff[0] + WXA_ALIGNED(WXA_UPDATE_IDX_SIZE)));
    memset(builder->idx.raw, WXA_TFILE_INDEX_INVALID_2B & 0xFF, WXA_UPDATE_IDX_SIZE);
    memset(builder->idx_delete.raw, (~WXA_TFILE_INDEX_INVALID_2B) & 0xFF, WXA_UPDATE_IDX_SIZE);

    /* ROW */
    builder->row_data = &upd->tmp_buff[0] + WXA_ALIGNED(WXA_UPDATE_IDX_SIZE) * 2;
    builder->p_row_data = builder->row_data;

    /* CONTENT */
    if (builder->stream) {
        rc = (SXMResultCode)sxm_tstream_clean(builder->stream);
        if (rc != SXM_E_OK) {
            ERROR_DBF("Failed to clean up the stream before usage (%s)",
                      sxm_sdk_format_result((int)rc));
        }
    }
    else {
        rc = (SXMResultCode)sxm_tstream_create(upd->db->pFile, &builder->stream);
        if (rc != SXM_E_OK) {
            ERROR_DBF("Failed to create the stream before usage (%s)",
                      sxm_sdk_format_result((int)rc));
        }
    }
    
    /* TRANSACTION */
    builder->transaction.data_start = 0;
    builder->transaction.stream     = NULL;

    return rc;
}

/***************************************************************************//**
 * Begins single table update as transaction
 *
 * \param[in] bld update builder instance
 * 
 * \return address of the active transaction
 *
 ******************************************************************************/
static WxaUpdateTransaction *wxa_update_tbl_begin(WxaUpdateBuilder *bld)
{
    WxaUpdateTransaction *tr = &bld->transaction;
    DEBUG_UPD("");

    // Init the ROW builder
    tr->stream = bld->stream;
    tr->data_start = sxm_tstream_tell(tr->stream);

    // Init intermediate ROW output buffer
    bld->p_row_data = bld->row_data;

    return tr;
}

/***************************************************************************//**
 * Commits single table update
 *
 * \param[in] upd DB updater's descriptor
 * \param[in] bld update builder instance
 *
 ******************************************************************************/
static SXMResultCode wxa_update_tbl_commit(WxaUpdate *upd,
                                 WxaUpdateBuilder *bld,
                                 SXMTFileChain *chain
                                 )
{
    const uint idx_size =
        (uint) WXA_ALIGNED_SIZE(
            sizeof(ushort) * bld->table->idx_rec_count,
            sizeof(int));
    SXMResultCode rc, clnRc;

    DEBUG_UPD("index => %d idx(s) (%d byte(s)), data => %d byte(s)",
        bld->table->idx_rec_count, idx_size, (int)sxm_tstream_tell(bld->stream));
    // Check if there is any data to be written into the t-file
    DEBUG_UPD("move the content to the idx section");
    rc = (SXMResultCode)sxm_tstream_write(bld->stream, &bld->idx.raw[0], idx_size, TRUE);
    if (rc != SXM_E_OK) {
        ERROR_DBF("Failed to write index area into the stream (%s)",
                  sxm_sdk_format_result((int)rc));
    }
    else {
        const size_t tsize = sxm_tstream_tell(bld->stream);
        uint block_no1 = 0U, blocks_required = 0U;
        if (tsize) {
            rc = (SXMResultCode)sxm_tstream_commit(bld->stream, &block_no1, &blocks_required);
            if (rc == SXM_E_OK) {
                DEBUG_DBF("Committed  %d block(s) from %d", blocks_required, block_no1);
            }
            else if (rc == SXM_E_NOMEM) {
                ERROR_DBF("The DB is FULL, there is no space for %u byte(s)",
                    (int)tsize);
            }
            else {
                ERROR_DBF("Failed to commit stream in %u byte(s) with %s",
                    (int)tsize, sxm_sdk_format_result((int)rc));
            }
        }
        if (rc == SXM_E_OK) {
            if (bld->table->block_count) {
                DEBUG_DBF("Release %d block(s) from %d",
                    bld->table->block_count, bld->table->block_1st);

                // Release previous used block(s) for this table
                rc = (SXMResultCode)sxm_tfile_free(upd->db->pFile, chain);
                if (rc != SXM_E_OK) {
                    ERROR_DBF("Failed to release previous used block: %u since %u",
                        sxm_tfile_chain_count(chain), sxm_tfile_chain_start(chain));
                }
            }
            else {
                DEBUG_DBF("No blocks to release for previously empty/new table");
            }
        }
        if (rc == SXM_E_OK) {
            bld->table->block_1st = (ushort)block_no1;
            bld->table->block_count = (ushort)blocks_required;
            bld->table->content_offset = idx_size;
        }
    }

    // Clean up the stream
    clnRc = (SXMResultCode)sxm_tstream_clean(bld->stream);
    if (clnRc != SXM_E_OK) {
        ERROR_DBF("Failed to clean up the stream (%s)",
                  sxm_sdk_format_result((int)clnRc));
        if (rc == SXM_E_OK) {
            rc = clnRc;
        }
    }
    return rc;
}


/***************************************************************************//**
 * Ends single table update transaction
 *
 * \param[in] bld update builder instance
 * \param[in] tr active transaction
 *
 ******************************************************************************/
static void wxa_update_tbl_end(WxaUpdateBuilder *bld,
                               WxaUpdateTransaction *tr)
{
    UNUSED_VAR(tr);
    DEBUG_UPD("");
    sxm_tstream_alignup(bld->stream, sizeof(int));
    memset(&bld->transaction, 0, sizeof(bld->transaction));
    return;
}

/***************************************************************************//**
 * Reserves the index within the table for future usage
 *
 * \param[in] bld update builder instance
 * \param[in] idx_rec the index which caller wishes to reserve
 *
 ******************************************************************************/
static void wxa_update_tbl_put_idx(WxaUpdateBuilder *bld, int idx_rec)
{
    DEBUG_UPD("idx_rec: %d", idx_rec);

    if (bld->idx.capacity > idx_rec)
    {
        // Offset
        uint offset = (uint)bld->transaction.data_start;

        // Update usage if needed
        if (bld->table->idx_rec_count <= idx_rec)
        {
            bld->table->idx_rec_count = (ushort)(idx_rec + 1);
        }

        // Make sure that offset is aligned
        if (WXA_TFILE_OFFSET_IS_VALID(offset))
        {
            offset = (uint)WXA_TFILE_OFFSET_PACK(offset);
            if (offset < WXA_TFILE_INDEX_INVALID_2B)
            {
                bld->idx.raw[idx_rec] =
                    (ushort)(offset & WXA_TFILE_INDEX_INVALID_2B);
            }
        }
        else
        {
            ERROR_UPD("Invalid offset detected %d", (int)offset);
        }
    }
    else
    {
        DEBUG_UPD("Index %d is out of capacity %d",
            idx_rec, bld->idx.capacity);
    }
}

/***************************************************************************//**
 * Removes the index
 *
 * \param[in] bld update builder instance
 * \param[in] idx_rec the index which caller wishes to remove
 *
 ******************************************************************************/
static void wxa_update_tbl_remove_idx(WxaUpdateBuilder *bld, int idx_rec)
{
    DEBUG_UPD("idx_rec: %d", idx_rec);

    if (bld->idx_delete.capacity > idx_rec)
    {
        bld->idx_delete.raw[idx_rec] = WXA_TFILE_INDEX_INVALID_2B;
    }
    else
    {
        DEBUG_UPD("Index %d is out of capacity %d",
            idx_rec, bld->idx_delete.capacity);
    }
}
