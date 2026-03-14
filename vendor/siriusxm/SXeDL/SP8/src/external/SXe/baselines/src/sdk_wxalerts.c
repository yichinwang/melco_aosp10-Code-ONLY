/************************************************************************
 *                                                                      *
 *            Build and Analyse the locations database                  *
 *            ========================================                  *
 *                                                                      *
 *                                 Copyright 2013 Sirius XM Radio, Inc. *
 *                                                 All Rights Reserved. *
 *               Licensed Materials - Property of Sirius XM Radio, Inc. *
 *                                                                      *
 *    Create and dump W/S Alerts T- and C- files                        *
 *                                                                      *
 ************************************************************************/

#define DEBUG_TAG "wxalerts"

#include <limits.h>
#include <stdio.h>
#include <util/sxm_bytebuff.h>
#include "sdkfiles.h"

/** NB: TO BE SURE THAT ALL DATA STRUCTURES AND MACROSES ARE THE SAME **/
#define SDKFILES_BUILDER
#include <wxalerts/sxm_wxalerts_internal.h>
#undef SDKFILES_BUILDER

/** In accordance with the protocol the RFD file version can be used by
 * the service to detect newer data than the service has. Underneath each
 * separate table is examined using it's own version. So, in order to do not
 * ignore some update the initial version is always 0 assuming that any
 * new data which can come over-the-air most likely will have not-9 version
 */
#define WXA_TFILE_INIT_VERSION (0)

STATIC_ASSERT(sizeof(WxaLocationTableHeader) <= WXA_TFILE_BLOCK_SIZE,
    WxaLocationTableHeader_more_than_one_block);
STATIC_ASSERT(!(WXA_TFILE_BLOCK_SIZE & (WXA_TFILE_BLOCK_SIZE - 1)),
    WxaBlockSize_is_not_power_of_2);
STATIC_ASSERT(WXA_TFILE_DATA_SIZE < (WXA_TFILE_BLOCK_SIZE * WXA_TFILE_BLOCK_COUNT),
    WxAlertsTFile_not_big_enough);

/** Maximum size of the line in psv files */
#define WXALERTS_PSV_LINE_SIZE_MAX      20480
#define WXALERTS_PSV_FILE_NAME_FORMAT   "C%03dT%03dL%03dV%03d.psv"

typedef struct {
    SxmCsvParser *pPsv;
    WxaTFileHeader *root;
    SXMTFile *dbfile;
    char inputCsvFile[256];
    char *inputCsvFileDelimPos;
    byte tmp_buff[WXA_ALIGNED(WXA_UPDATE_IDX_SIZE)];
    char tmpStr[WXALERTS_PSV_LINE_SIZE_MAX];
} WxaSdkFileGenerator;

#define WXALERTS_FLOAT_BUFFER_SIZE (32)
#define WXALERTS_TABLE_NAME_MAX (16)

#ifdef SDKFILES_STANDALONE_BUILD
static SXMTqlStatement tql = NULL;

SXMTQL_TABLES()
    SXMTQL_TABLE_ID(WXA_TFILE_TABLE_CLASS_ALERT_TYPE, CLASS0)
        SXMTQL_COLUMN(code, INT, WxaDBRowClass0, acode)
        SXMTQL_COLUMN(extref, STR, WxaDBRowClass0, extref)
        SXMTQL_COLUMN(priority, INT, WxaDBRowClass0, apriority)
        SXMTQL_COLUMN(text, STR, WxaDBRowClass0, atext)
    SXMTQL_TABLE_END()
    SXMTQL_TABLE_ID(WXA_TFILE_TABLE_CLASS_ALERT_LOCATION, CLASS1)
        SXMTQL_COLUMN(tabindex, INT, WxaDBRowClass1, tabindex)
        SXMTQL_COLUMN(code, INT, WxaDBRowClass1, lcode)
        SXMTQL_COLUMN(text, STR, WxaDBRowClass1, ltext)
        SXMTQL_COLUMN(extref, STR, WxaDBRowClass1, extref)
        SXMTQL_COLUMN(exttype, STR, WxaDBRowClass1, exttype)
        SXMTQL_COLUMN(points, BLOB, WxaDBRowClass1, points)
    SXMTQL_TABLE_END()
    SXMTQL_TABLE_ID(WXA_TFILE_TABLE_CLASS_PHRASE, CLASS2)
        SXMTQL_COLUMN(code, INT, WxaDBRowClass2, cpcode)
        SXMTQL_COLUMN(text, STR, WxaDBRowClass2, cptext)
    SXMTQL_TABLE_END()
SXMTQL_TABLES_END()

typedef struct {
    WxaTFileHeader *root;
    char names[1024];
    char *pname;
    SXMTqlShemeCallback* ref_tables;
} WxaTQLArg;

static const char *wxalerts_trancated_float(char *buff, size_t size,
                                            const char *fmt, float val)
{
    int written_size;

    memset(buff, 0, size);

    written_size = sxm_snprintf(buff, size, fmt, val);
    if ((written_size > 0) && (strchr(buff, '.') != NULL)) {
        int idx = written_size - 1;
        while (buff[idx] == '0') {
            buff[idx] = '\0';
            --idx;
        }
        if (buff[idx] == '.') {
            buff[idx] = '\0';
        }
    }
    return buff;
}

#define WXA_TQL_MAKE_TABLE_ID(_c, _t, _l) \
    (int)(((_c) << 24) | ((_t) << 16) | (_l))
#define WXA_TQL_UNPACK_CLS(_id) \
    (((_id) >> 24) & 0xFF)

static int wxalerts_tprobe(SXMTqlTable *tables, int capacity,
                           int *size, const void *arg)
{
    WxaTQLArg *pArgs = (WxaTQLArg *)arg;
    if (capacity < pArgs->root->tables_count) {
        return SXM_E_NOMEM;
    }
    else {
        SXMTqlTable *pTableDst = tables;
        const WxaTable *pTfileTable = &pArgs->root->tables[0];
        const WxaTable *pTFileTableEnd = &pArgs->root->tables[pArgs->root->tables_count];

        *size = pArgs->root->tables_count;
        for (;pTfileTable < pTFileTableEnd; ++pTableDst, ++pTfileTable) {
            pTableDst->id = WXA_TQL_MAKE_TABLE_ID(pTfileTable->cls, pTfileTable->table, pTfileTable->lang);
            pTableDst->name = pArgs->pname;
            pArgs->pname +=
                sxm_snprintf(pArgs->pname,
                         (size_t)(&pArgs->names[sizeof(pArgs->names) - 1] - pArgs->pname),
                         "c%dt%dl%d", /* Unique name */
                         pTfileTable->cls, pTfileTable->table, pTfileTable->lang) + 1;
        }
        return SXM_E_OK;
    }
}

static int wxalerts_cprobe(int table, SXMTqlTableColumn *columns,
                           int capacity, int *size, const void *arg)
{
    /* Since the tables with the same class have the same structure we can
       pass the class assuming that the set of tables defined for each class
       where the table id is the class id. */
    return SXMTQL_DEFAULT_INTERFACE->cprobe(
                WXA_TQL_UNPACK_CLS(table), columns, capacity, size,
                ((WxaTQLArg *)arg)->ref_tables);
};

static int wxalerts_row_lookup(int table, int id, SXMTqlValue *value,
                               const void *row_data, const void *arg)
{
    const int rc =
        SXMTQL_DEFAULT_INTERFACE->row_lookup(
                WXA_TQL_UNPACK_CLS(table), id, value, row_data,
                ((WxaTQLArg *)arg)->ref_tables);
    if ((rc == SXM_E_OK) && (value->type == SXM_TQL_TYPE_BLOB)) {
        const WxaDBRowClass1 *row = (const WxaDBRowClass1*)row_data;
        value->value.blob.data = row->points;
        value->value.blob.count = row->points_count;
        value->value.blob.size = sizeof(*row->points);
    }
    return rc;
}

static int wxalerts_value_output(int table, int column,
                                 const SXMTqlValue *value, const void *arg)
{
    int rc;
    if (value->type == SXM_TQL_TYPE_BLOB) {
        const SXMFixPoint *points = (const SXMFixPoint *)value->value.blob.data;
        const SXMFixPoint *pp_it;
        char floatLon[WXALERTS_FLOAT_BUFFER_SIZE];
        int p_it;
        size_t passes = 2;
        while (passes-- > 0) {
            sxm_printf("|");
            for (p_it = 0, pp_it = points;
                 p_it < value->value.blob.count;
                 ++pp_it, ++p_it) {
                sxm_printf("%s", wxalerts_trancated_float(floatLon, sizeof(floatLon),
                    "%.6f", fix2float(passes ? pp_it->lon : pp_it->lat)));
                if ((p_it + 1) != value->value.blob.count) {
                    sxm_printf(",");
                }
            }

        }
        rc = SXM_E_OK;
    }
    else {
        rc = SXMTQL_DEFAULT_INTERFACE->value_output(
            WXA_TQL_UNPACK_CLS(table), column, value, ((WxaTQLArg *)arg)->ref_tables);
    }
    return rc;
}

static SXMTqlCallback wxalerts_tql_interface;
#endif /* #ifdef SDKFILES_STANDALONE_BUILD */

static const char *wxalerts_str(SxmCsvParser *csv, const char *name)
{
    int i = sxm_csv_index(csv, name);
    if (i < 0)
        return NULL;
    else
        return sxm_csv_str_val(csv, (uint)i, NULL);
}

static int wxalerts_int(SxmCsvParser *csv, const char *name)
{
    const char *val = wxalerts_str(csv, name);
    if (val == NULL)
        return -1;
    else
        return (int)strtol(val, NULL, 10);
}

/*******************************************************************************
 *
 * Function    :  wxa_tbl_init
 *
 ********************************************************************************/
static SXMResultCode wxa_tbl_init(WxaSdkFileGenerator *g,
                        WxaUpdateBuilder *builder,
                        WxaTable *table)
{
    SXMResultCode rc;

    DEBUG_SDK("    ** TBL: Init with %d index(s)", (int)WXA_UPDATE_IDX_MAX);

    /* TABLE */
    builder->table = table;

    /* INDEX */
    builder->table->idx_rec_count = 0;
    builder->idx.capacity = WXA_UPDATE_IDX_MAX;
    builder->idx.raw = (ushort*)(void*)&g->tmp_buff[0];
    memset(builder->idx.raw, 0xFF, WXA_ALIGNED(WXA_UPDATE_IDX_SIZE));

    if (NULL != builder->stream) {
        rc = (SXMResultCode)sxm_tstream_clean(builder->stream);
        if (rc != SXM_E_OK) {
            WARN_SDK("Failed to clean stream (%s)", sxm_sdk_format_result((int)rc));
        }
    }
    else {
        rc = (SXMResultCode) sxm_tstream_create(g->dbfile, &builder->stream);
        if (rc != SXM_E_OK) {
            WARN_SDK("Failed to create stream (%s)", sxm_sdk_format_result((int)rc));
        }
    }

    return rc;
}

/*******************************************************************************
 *
 * Function    :  wxa_tbl_commit
 *
 ********************************************************************************/
static SXMResultCode wxa_tbl_commit(WxaSdkFileGenerator *g,
                                    WxaUpdateBuilder *builder,
                                    ushort tabindex)
{
    SXMResultCode rc;
    WxaTable *tbl = builder->table;
    const uint index_bytes =
        (uint) WXA_ALIGNED_SIZE(
                sizeof(ushort) * builder->table->idx_rec_count,
                sizeof(int));

    UNUSED_VAR(g);

    DEBUG_SDK("    ** TBL: %d idx(s) (%d byte(s), %d byte(s) [tabindex: %d]",
        (int)tbl->idx_rec_count, (int)index_bytes,
        (int)sxm_tstream_tell(builder->stream), (int)tabindex);

    /* Prepare data for writing */
    rc = (SXMResultCode)sxm_tstream_write(builder->stream,
                                          &builder->idx.raw[0],
                                          index_bytes, TRUE);
    if (rc == SXM_E_OK) {
        uint block_no1, blocks_required;
        rc = (SXMResultCode)sxm_tstream_commit(builder->stream,
                                               &block_no1,
                                               &blocks_required);
        if (rc == SXM_E_OK) {
            tbl->block_1st = (ushort)block_no1;
            tbl->block_count = (ushort)blocks_required;
            tbl->content_offset = index_bytes;
            DEBUG_SDK("    ** TBL: Commit with %d block(s)", blocks_required);
        }
        else {
            WARN_SDK("Failed to write index area (%s)",
                     sxm_sdk_format_result((int)rc));
        }
    }
    //TODO: rc is always overwritten by sxm_tstream_clean() result
    rc = (SXMResultCode)sxm_tstream_clean(builder->stream);

    return rc;
}

/*******************************************************************************
 *
 * Function    :  wxa_tbl_begin
 *
 ********************************************************************************/
static WxaUpdateTransaction *wxa_tbl_begin(WxaUpdateBuilder *builder)
{
    WxaUpdateTransaction *tr = &builder->transaction;
    tr->data_start = sxm_tstream_tell(builder->stream);
    tr->stream = builder->stream;
    return tr;
}

/*******************************************************************************
 *
 * Function    :  wxa_tbl_put_idx
 *
 * Description :  Adds row's start point from transaction into the index
 *                addressed by \c idx_rec
 *
 ********************************************************************************/
static BOOL wxa_tbl_put_idx(WxaUpdateBuilder *builder, uint idx_rec)
{
    BOOL rc = FALSE;
    /* Offset */
    size_t offset = builder->transaction.data_start;

    if (builder->idx.capacity <= idx_rec) {
        WARN_SDK("Not enough index's storage: idx %u vs capacity %u",
                 idx_rec, (uint)builder->idx.capacity);
        return FALSE;
    }

    /* Update usage if needed */
    if (builder->table->idx_rec_count <= idx_rec) {
        builder->table->idx_rec_count = (ushort)(idx_rec + 1);
    }

    /* Make sure that offset is in *sizeof(int)* alignment */
    if (!WXA_TFILE_OFFSET_IS_VALID(offset)) {
        WARN_SDK("Invalid address alignment");
    }
    else {
        offset = WXA_TFILE_OFFSET_PACK(offset);

        if (offset >= WXA_TFILE_INDEX_INVALID_2B) {
            WARN_SDK("Value overflow #%u offset %X", idx_rec, offset);
        }
        else {
            ((short*)builder->idx.raw)[idx_rec] =
                (short)(offset & WXA_TFILE_INDEX_INVALID_2B);
            rc = TRUE;
        }
    }
    return rc;
}

/*******************************************************************************
 *
 * Function    :  wxa_tbl_end
 *
 ********************************************************************************/
static void wxa_tbl_end(WxaUpdateBuilder *bld)
{
    sxm_tstream_alignup(bld->stream, sizeof(int));
    memset(&bld->transaction, 0, sizeof(bld->transaction));
}

/*******************************************************************************
 *
 * Function    :  wxalerts_fixmbr_expand
 *
 ********************************************************************************/
static void wxalerts_fixmbr_expand(SXMFixMBR *mbr, fix val)
{
    mbr->ll.lat -= val;
    mbr->ll.lon -= val;
    mbr->ur.lat += val;
    mbr->ur.lon += val;
}

/*******************************************************************************
 *
 * Function    :  wxalerts_read_array_fix
 *
 ********************************************************************************/
static uint wxalerts_read_array_fix(char *str, const char *seps,
                                    SXMFixPoint *values, size_t values_size,
                                    fix *valMin, fix *valMax,
                                    int isLat)
{
    char *valueS;
    uint total = 0U;
    valueS = strtok(str, seps);
    while (valueS != NULL) {
        if (total < values_size) {
            fix *val =
                (isLat != 0) ? &values[total].lat : &values[total].lon;

            *val = strtofix(valueS);
            if ((0 == isLat) && (*val > 0)) {
                *val = float2fix(-180.0f);
            }

            if (0U == total) {
                *valMin = *valMax = *val;
            }
            else if (*valMin > *val) {
                *valMin = *val;
            }
            else if (*valMax < *val) {
                *valMax = *val;
            }

            valueS = strtok(NULL, seps);
        }
        ++total;
    }

    return total;
}

/*******************************************************************************
 *
 * Function    :  wxalerts_register_table_field
 *
 ********************************************************************************/
static void wxalerts_register_table_field(WxaSdkFileGenerator *g,
                                          const byte cls,
                                          const byte labid,
                                          const char *name)
{
    BOOL found = FALSE;
    WxaTableField *fld_iter = &g->root->fields[0],
                  *fld_end = &g->root->fields[g->root->fields_count];
    /* Find the field with this name for the required class and if */
    for (; fld_iter < fld_end; ++fld_iter) {
        if ((fld_iter->cls == cls) && (!strcmp(name, fld_iter->name))) {
            found = TRUE;
            break;
        }
    }
    if (FALSE == found) {
        if (g->root->fields_count >= ARRAY_SIZE(g->root->fields)) {
            WARN_SDK("Not enough field's place holders");
        }
        else {
            WxaTableField *fld = &g->root->fields[g->root->fields_count];
            memset(fld, 0, sizeof(*fld));
            fld->cls = cls;
            fld->id = labid;
            strncpy(fld->name, name, sizeof(fld->name) - 1);
            ++g->root->fields_count;
        }
    }
}

/*******************************************************************************
 *
 * Function    :  wxalerts_verify_table_fields
 *
 ********************************************************************************/
static void wxalerts_verify_table_fields(WxaSdkFileGenerator *g,
                                         const byte cls)
{
    WxaTableField *fld_iter = &g->root->fields[0],
                  *fld_end = &g->root->fields[g->root->fields_count];
    /* Find the field with this name for the required class and if */
    for (; fld_iter < fld_end; ++fld_iter) {
        if (fld_iter->cls == cls) {

            const byte id = (byte)wxalerts_int(g->pPsv, (char*)fld_iter->name);

            if (fld_iter->id != id) {
                WARN_SDK_EXT(SXM_GLOBAL_ID(cls,
                                WXA_TFILE_TABLE_CLASS_ALERT_TYPE, "SXM-1357320",
                                WXA_TFILE_TABLE_CLASS_ALERT_LOCATION, "SXM-1357364",
                                WXA_TFILE_TABLE_CLASS_PHRASE, "SXM-1361117"),
                             "Incorrect LABID %u vs expected %u for CLASS %u",
                             (uint)id, (uint)fld_iter->id, (uint)cls);
                break;
            }
        }
    }
}

/*******************************************************************************
 *
 * Function    :  wxalerts_register_table
 *
 ********************************************************************************/
static int wxalerts_register_table(WxaSdkFileGenerator *g,
                                   byte cls, byte table, byte lang, byte version)
{
    WxaTable *tbl_iter = &g->root->tables[0],
             *tbl_end = &g->root->tables[g->root->tables_count];
    /* Find out if the table with this parameters already exists.
     * If so the table cannot be applied and apparently provided baseline is
     * incorrect.
     */
    for (; tbl_iter < tbl_end; ++tbl_iter) {
        if ((tbl_iter->cls == cls) &&
            (tbl_iter->table == table) &&
            (tbl_iter->lang == lang))
        {
            WARN_SDK(
                "Table CLS:%d, TABLE:%d, LANG:%d with version %d already exists",
                (int)cls, (int)table, (int)lang, (int)tbl_iter->version);
            return -1;
        }
    }

    if (g->root->tables_count >= ARRAY_SIZE(g->root->tables)) {
        WARN_SDK("Not enough table's place holders");
        return -1;
    }
    else {
        WxaTable *tbl = &g->root->tables[g->root->tables_count];
        tbl->cls = cls;
        tbl->table = table;
        tbl->lang = lang;
        tbl->version = version;
        return g->root->tables_count++;
    }
}

/*******************************************************************************
 *
 * Function    :  wxalerts_build_table
 *
 ********************************************************************************/
static SXMResultCode wxalerts_build_table(WxaSdkFileGenerator *g,
                                           byte cls, byte tabId,
                                           byte lang, byte version)
{
    int count = 0, table_idx = 0;
    WxaUpdateBuilder bld;
    WxaUpdateTransaction *tr;
    SXMResultCode rc = SXM_E_OK;

    DEBUG_SDK("  *Generating table C%03uT%03uL%03uV%03u",
              cls, tabId, lang, version);

    /* Check that the class is known by the service and fill up class' fields*/
    switch (cls)
    {
        case WXA_TFILE_TABLE_CLASS_ALERT_TYPE:
            wxalerts_register_table_field(g, cls,
                WXA_TFILE_CLASS0_ACODE_LABID, WXA_TFILE_CLASS0_ACODE);
            wxalerts_register_table_field(g, cls,
                WXA_TFILE_CLASS0_EXTREF_LABID, WXA_TFILE_CLASS0_EXTREF);
            wxalerts_register_table_field(g, cls,
                WXA_TFILE_CLASS0_APRIORITY_LABID, WXA_TFILE_CLASS0_APRIORITY);
            wxalerts_register_table_field(g, cls,
                WXA_TFILE_CLASS0_ATEXT_LABID, WXA_TFILE_CLASS0_ATEXT);
            break;
        case WXA_TFILE_TABLE_CLASS_ALERT_LOCATION:
            wxalerts_register_table_field(g, cls,
                WXA_TFILE_CLASS1_TABINDEX_LABID, WXA_TFILE_CLASS1_TABINDEX);
            wxalerts_register_table_field(g, cls,
                WXA_TFILE_CLASS1_LCODE_LABID, WXA_TFILE_CLASS1_LCODE);
            wxalerts_register_table_field(g, cls,
                WXA_TFILE_CLASS1_LTEXT_LABID, WXA_TFILE_CLASS1_LTEXT);
            wxalerts_register_table_field(g, cls,
                WXA_TFILE_CLASS1_EXTREF_LABID, WXA_TFILE_CLASS1_EXTREF);
            wxalerts_register_table_field(g, cls,
                WXA_TFILE_CLASS1_EXTTYPE_LABID, WXA_TFILE_CLASS1_EXTTYPE);
            wxalerts_register_table_field(g, cls,
                WXA_TFILE_CLASS1_LON_LABID, WXA_TFILE_CLASS1_LON);
            wxalerts_register_table_field(g, cls,
                WXA_TFILE_CLASS1_LAT_LABID, WXA_TFILE_CLASS1_LAT);
            break;
        case WXA_TFILE_TABLE_CLASS_PHRASE:
            wxalerts_register_table_field(g, cls,
                WXA_TFILE_CLASS2_CPCODE_LABID, WXA_TFILE_CLASS2_CPCODE);
            wxalerts_register_table_field(g, cls,
                WXA_TFILE_CLASS2_CPTEXT_LABID, WXA_TFILE_CLASS2_CPTEXT);
            break;
        default:
            WARN_SDK_EXT("SXM-1357085",
                         "Unsupported LUT CLASS in C%03uT%03uL%03uV%03u."
                         " Ignoring in accordance with the protocol.",
                         cls, tabId, lang, version);
            /* Skip this file and continue iteration */
            return SXM_E_OK;
    }

    /* Check that the language is known by the service */
    switch (lang) {
        case WXA_TFILE_LANG_ENGLISH:
        case WXA_TFILE_LANG_SPANISH:
        case WXA_TFILE_LANG_FRENCH:
            break;
        default:
            WARN_SDK_EXT("SXM-1357092",
                         "Unsupported LUT LANG %u in C%03uT%03uL%03uV%03u."
                         " Ignoring in accordance with the protocol.",
                         (uint)lang, (uint)cls, (uint)tabId, (uint)lang, (uint)version);
            /* Skip this file and continue iteration */
            return SXM_E_OK;
    }

    /* Register the table */
    table_idx = wxalerts_register_table(g, cls, tabId, lang, version);
    if (table_idx < 0) {
        PLOG_SDK("Failed to register the table C%03uT%03uL%03uV%03u",
                 cls, tabId, lang, version);
        return SXM_E_ERROR;
    }

    /* Read the indexes row */
    rc = (SXMResultCode)sxm_csv_next_line(g->pPsv);
    if (SXM_E_OK != rc)
    {
        PLOG_SDK_EXT("SXM-1357352",
                     "Failed to read the second line"
                     " from C%03uT%03uL%03uV%03u",
                     cls, tabId, lang, version);
        return rc;
    }

    /* Verify fields in accordance with the protocol requirements */
    wxalerts_verify_table_fields(g, cls);

    /* Clean the builder */
    memset(&bld, 0, sizeof(bld));

    switch (cls) {
        case WXA_TFILE_TABLE_CLASS_ALERT_TYPE: {
            wxa_tbl_init(g, &bld, &g->root->tables[table_idx]);

            /* Fill up the data */
            while (SXM_E_OK == rc) {
                int readVal;
                WxaDBRowClass0 row;

                rc = (SXMResultCode)sxm_csv_next_line(g->pPsv);
                if (SXM_E_OK != rc) {
                    if (SXM_E_NOENT == rc) {
                        rc = SXM_E_OK;
                    }
                    break;
                }

                tr = wxa_tbl_begin(&bld);

                readVal = wxalerts_int(g->pPsv, WXA_TFILE_CLASS0_ACODE);
                if (!IS_IN_RANGE(readVal, 0, (int)USHRT_MAX)) {
                    /* Ignore entry with unsupported value */
                    WARN_SDK_EXT("SXM-1357360",
                            "Unsupported CLASS0_ACODE: %d "
                            "(C%03uT%03uL%03uV%03u, line: %u)",
                            readVal, cls, tabId, lang, version,
                            sxm_csv_current_line(g->pPsv));
                    continue;
                }
                row.acode = (ushort)readVal;

                readVal = wxalerts_int(g->pPsv, WXA_TFILE_CLASS0_APRIORITY);
                if (!IS_IN_RANGE(readVal, 0, WXA_SYSTEM_PRIORITY_VAL_MAX)) {
                    /* Ignore entry with unsupported value */
                    WARN_SDK_EXT("SXM-1357361",
                                 "Unsupported CLASS0_APRIORITY: %d "
                                 "(C%03uT%03uL%03uV%03u, line: %u)",
                                 readVal, cls, tabId, lang, version,
                                 sxm_csv_current_line(g->pPsv));
                    continue;
                }
                row.apriority = (byte)readVal;
                sxm_tstream_put(tr->stream, row.apriority);

                row.atext = wxalerts_str(g->pPsv, WXA_TFILE_CLASS0_ATEXT);
                if (row.atext != NULL) {
                    if (strlen(row.atext) < SXM_WXALERTS_ALERT_TEXT_MAX) {
                        sxm_tstream_puts(tr->stream, row.atext);
                    }
                    else {
                        char truncatedAtext[SXM_WXALERTS_ALERT_TEXT_MAX];
                        memcpy(truncatedAtext, row.atext, SXM_WXALERTS_ALERT_TEXT_MAX - 1);
                        truncatedAtext[SXM_WXALERTS_ALERT_TEXT_MAX - 1] = '\0';
                        sxm_tstream_puts(tr->stream, truncatedAtext);

                        WARN_SDK_EXT("SXM-1357362",
                            "CLASS0_ATEXT: '%s'. Max size exceeded (%u >= %u). "
                            "Truncated: '%s' (C%03uT%03uL%03uV%03u, line: %u).",
                            row.atext, strlen(row.atext),
                            SXM_WXALERTS_ALERT_TEXT_MAX, &truncatedAtext[0],
                            cls, tabId, lang, version, sxm_csv_current_line(g->pPsv));
                    }
                }
                else {
                    WARN_SDK_EXT("SXM-1357362",
                                 "Failed to read CLASS0_ATEXT "
                                 "(C%03uT%03uL%03uV%03u, line: %u)",
                                 cls, tabId, lang, version,
                                 sxm_csv_current_line(g->pPsv));
                }

                row.extref = wxalerts_str(g->pPsv, WXA_TFILE_CLASS0_EXTREF);
                if (row.extref != NULL) {
                    if (strlen(row.extref) < SXM_WXALERTS_ALERT_EXTREF_MAX) {
                        sxm_tstream_puts(tr->stream, row.extref);
                    }
                    else {
                        char truncatedExtRef[SXM_WXALERTS_ALERT_EXTREF_MAX];
                        memcpy(truncatedExtRef, row.extref, SXM_WXALERTS_ALERT_EXTREF_MAX - 1);
                        truncatedExtRef[SXM_WXALERTS_ALERT_EXTREF_MAX - 1] = '\0';
                        sxm_tstream_puts(tr->stream, truncatedExtRef);

                        WARN_SDK_EXT("SXM-1386239",
                            "CLASS0_EXTREF: '%s'. Max size exceeded (%u >= %u). "
                            "Truncated: '%s' (C%03uT%03uL%03uV%03u, line: %u).",
                            row.extref, strlen(row.extref),
                            SXM_WXALERTS_ALERT_EXTREF_MAX, &truncatedExtRef[0],
                            cls, tabId, lang, version, sxm_csv_current_line(g->pPsv));
                    }
                }
                else {
                    WARN_SDK_EXT("SXM-1386239",
                                 "Failed to read CLASS0_EXTREF "
                                 "(C%03uT%03uL%03uV%03u, line: %u)",
                                 cls, tabId, lang, version,
                                 sxm_csv_current_line(g->pPsv));
                }

                if (wxa_tbl_put_idx(&bld, row.acode) == TRUE) {
                    ++count;
                    wxa_tbl_end(&bld);
                }
                else {
                    WARN_SDK("Ignoring the record with ACODE %u"
                             " (C%03uT%03uL%03uV%03u, line: %u)",
                             row.acode, cls, tabId, lang, version,
                             sxm_csv_current_line(g->pPsv));
                }
            }

            rc = wxa_tbl_commit(g, &bld, (ushort)-1);
        }
        break;

        case WXA_TFILE_TABLE_CLASS_ALERT_LOCATION: {
            WxaLocationTableHeader *locationHdr;
            WxaTable fakeTable;
            SXMFixMBR locBB;
            SXMFixMBR subTableBB;
            int subTableInit = 0;
            int curTABINDEX = -1;
            ushort locationHdrBlocks;
            WxaDBRowClass1 row;
            SXMTFileChain *tableRootChain = NULL;
            SXMFixPoint* pPoints = NULL;
            memset(&fakeTable, 0, sizeof(fakeTable));
            memset(&locBB, 0, sizeof(locBB));
            memset(&subTableBB, 0, sizeof(subTableBB));

            memset(&fakeTable, 0, sizeof(fakeTable));
            memset(&locBB, 0, sizeof(locBB));
            memset(&subTableBB, 0, sizeof(subTableBB));

            /* The first block represents the header for all location regions */
            locationHdrBlocks =
                (ushort)WXA_LOCATION_TABLE_HEADER_MAX_BLOCKS(g->dbfile);
            locationHdr =
                (WxaLocationTableHeader*)sxe_calloc(locationHdrBlocks,
                    locationHdrBlocks * sxm_tfile_bsize(g->dbfile));
            if (NULL == locationHdr) {
                PLOG_SDK("Cannot allocate intermediate storage in %u blocks",
                         locationHdrBlocks);
                rc = SXM_E_NOMEM;
                break;
            }

            rc = (SXMResultCode)sxm_tfile_alloc(g->dbfile,
                                                locationHdrBlocks,
                                                &tableRootChain);
            if (rc != SXM_E_OK) {
                WARN_SDK("Cannot allocate %u block(s) for root of table[%d]",
                         locationHdrBlocks, table_idx);
                sxe_free(locationHdr);
                /* Even if number of blocks in DB is not enough,
                   need to complete DB generation. */
                rc = SXM_E_OK;
                break;
            }

            /* Flush only root block since all others already in place */
            DEBUG_SDK("Table location index required %d block(s)", locationHdrBlocks);
            g->root->tables[table_idx].block_1st = sxm_tfile_chain_start(tableRootChain);
            g->root->tables[table_idx].block_count = sxm_tfile_chain_count(tableRootChain);

            /* The array is too big for the stack. Let's use the heap for it */
            pPoints = (SXMFixPoint *)sxm_malloc(sizeof(*pPoints) * SXM_WXALERTS_LOC_POINT_MAX);
            if (pPoints == NULL) {
                WARN_SDK("Cannot allocate memory for %u point(s)", (uint)SXM_WXALERTS_LOC_POINT_MAX);
                sxe_free(locationHdr);
                sxm_tfile_chain_free(tableRootChain);
                rc = SXM_E_NOMEM;
                break;
            }

            /* Read all rows from the file and commit per region basis. */
            while (SXM_E_OK == rc) {
                uint valueLatCount, valueLonCount;
                const char *LON, *LAT;
                int readVal;

                rc = (SXMResultCode)sxm_csv_next_line(g->pPsv);
                if (SXM_E_OK != rc) {
                    if (SXM_E_NOENT == rc) {
                        rc = SXM_E_OK;
                    }
                    break;
                }

                readVal = wxalerts_int(g->pPsv, WXA_TFILE_CLASS1_TABINDEX);
                if (readVal < 0) {
                    WARN_SDK_EXT(SXM_GLOBAL_ID(tabId,
                                    WXA_TFILE_LOCATION_TID_STATES,"SXM-1357368",
                                    WXA_TFILE_LOCATION_TID_MARINA, "SXM-1361085",
                                    WXA_TFILE_LOCATION_TID_FIRE_ZONE, "SXM-1361096",
                                    WXA_TFILE_LOCATION_TID_RIVER_GAGE, "SXM-1361106"),
                                 "Failed to read CLASS1_TABINDEX "
                                 "(C%03uT%03uL%03uV%03u, line: %u)",
                                 cls, tabId, lang, version,
                                 sxm_csv_current_line(g->pPsv));
                    continue;
                }
                else {
                    int tabIndexMax;

                    if (WXA_TFILE_LOCATION_TID_STATES == tabId) {
                        tabIndexMax = WXA_TFILE_LOCATION_REGIONS_MAX - 1;
                    }
                    else if (WXA_TFILE_LOCATION_TID_MARINA == tabId) {
                        tabIndexMax = SXM_WXALERTS_MARINE_ZONE_CODE_MAX;
                    }
                    else if (WXA_TFILE_LOCATION_TID_FIRE_ZONE == tabId) {
                        tabIndexMax = SXM_WXALERTS_FIRE_ZONE_CODE_MAX;
                    }
                    else if (WXA_TFILE_LOCATION_TID_RIVER_GAGE == tabId) {
                        tabIndexMax = SXM_WXALERTS_RIVER_GAGE_CODE_MAX;
                    }
                    else {
                        WARN_SDK_EXT("SXM-1357364",
                                     "Unsupported TABID: %d "
                                     "(C%03uT%03uL%03uV%03u, line: %u)",
                                     readVal, cls, tabId, lang, version,
                                     sxm_csv_current_line(g->pPsv));

                        /* Set the maximum value supported by SXe */
                        tabIndexMax = WXA_TFILE_LOCATION_REGIONS_MAX - 1;
                    }

                    if (readVal > tabIndexMax) {
                        WARN_SDK_EXT(SXM_GLOBAL_ID(tabId,
                                        WXA_TFILE_LOCATION_TID_STATES, "SXM-1357368",
                                        WXA_TFILE_LOCATION_TID_MARINA, "SXM-1361085",
                                        WXA_TFILE_LOCATION_TID_FIRE_ZONE, "SXM-1361096",
                                        WXA_TFILE_LOCATION_TID_RIVER_GAGE, "SXM-1361106",
                                        "SXE-LIMIT"),
                                     "Unsupported CLASS1_TABINDEX %d for TABID %u "
                                     "(C%03uT%03uL%03uV%03u, line: %u)",
                                     readVal, tabId, cls, tabId, lang, version,
                                     sxm_csv_current_line(g->pPsv));
                        continue;
                    }

                    row.tabindex = (ushort)readVal;
                }

                readVal = wxalerts_int(g->pPsv, WXA_TFILE_CLASS1_LCODE);
                if (readVal < 0) {
                    WARN_SDK_EXT(SXM_GLOBAL_ID(tabId,
                                    WXA_TFILE_LOCATION_TID_STATES, "SXM-1361075",
                                    WXA_TFILE_LOCATION_TID_MARINA, "SXM-1361086",
                                    WXA_TFILE_LOCATION_TID_FIRE_ZONE, "SXM-1361097",
                                    WXA_TFILE_LOCATION_TID_RIVER_GAGE, "SXM-1361107"),
                                 "Failed to read CLASS1_LCODE "
                                 "(C%03uT%03uL%03uV%03u, line: %u)",
                                 cls, tabId, lang, version,
                                 sxm_csv_current_line(g->pPsv));
                    continue;
                }
                else if (readVal > USHRT_MAX) {
                    WARN_SDK_EXT(SXM_GLOBAL_ID(tabId,
                                    WXA_TFILE_LOCATION_TID_STATES, "SXM-1361075",
                                    WXA_TFILE_LOCATION_TID_MARINA, "SXM-1361086",
                                    WXA_TFILE_LOCATION_TID_FIRE_ZONE, "SXM-1361097",
                                    WXA_TFILE_LOCATION_TID_RIVER_GAGE, "SXM-1361107"),
                                 "Unsupported CLASS1_LCODE: %d "
                                 "(C%03uT%03uL%03uV%03u, line: %u)",
                                 readVal, cls, tabId, lang, version,
                                 sxm_csv_current_line(g->pPsv));
                    continue;
                }
                row.lcode = (uint)readVal;

                row.points = pPoints;
                row.points_count = 0;
                LON = wxalerts_str(g->pPsv, WXA_TFILE_CLASS1_LON);
                LAT = wxalerts_str(g->pPsv, WXA_TFILE_CLASS1_LAT);
                memset(&locBB, 0, sizeof(locBB));
                memset(pPoints, 0, sizeof(*pPoints) * SXM_WXALERTS_LOC_POINT_MAX);

                if (row.tabindex != curTABINDEX) {
                    if (curTABINDEX != -1) {
                        WxaLocationTableIdx *idx = &locationHdr->idx[curTABINDEX];
                        /* Commit the previous one if exists */
                        wxa_tbl_commit(g, &bld, (ushort)curTABINDEX);
                        idx->block1st = fakeTable.block_1st;
                        idx->blockCount = fakeTable.block_count;
                        idx->idx_rec_count = fakeTable.idx_rec_count;
                        idx->content_offset = fakeTable.content_offset;
                        idx->bounding_box = subTableBB;
                        /* Expand the BB by ~0.0001 of degree to compensate
                           calculate and float-to-fix conversation */
                        wxalerts_fixmbr_expand(&idx->bounding_box, (fix)3);
                    }
                    /* Start new table creation */
                    memset(&subTableBB, 0, sizeof(subTableBB));
                    memset(&fakeTable, 0, sizeof(fakeTable));
                    subTableInit = 0;
                    wxa_tbl_init(g, &bld, &fakeTable);
                    curTABINDEX = row.tabindex;
                }

                tr = wxa_tbl_begin(&bld);

                /* Convert coordinates separated by ',' into fix values */
                if (LON != NULL) {
                    strncpy(g->tmpStr, LON, ARRAY_SIZE(g->tmpStr) - 1);
                    g->tmpStr[ARRAY_SIZE(g->tmpStr) - 1] = '\0';
                    valueLonCount = wxalerts_read_array_fix(&g->tmpStr[0],
                                            ",", pPoints, SXM_WXALERTS_LOC_POINT_MAX,
                                            &locBB.ll.lon, &locBB.ur.lon, 0);
                    if (valueLonCount > SXM_WXALERTS_LOC_POINT_MAX) {
                        WARN_SDK_EXT(SXM_GLOBAL_ID(tabId,
                                        WXA_TFILE_LOCATION_TID_STATES, "SXM-1361082",
                                        WXA_TFILE_LOCATION_TID_MARINA, "SXM-1361091",
                                        WXA_TFILE_LOCATION_TID_FIRE_ZONE, "SXM-1361102",
                                        WXA_TFILE_LOCATION_TID_RIVER_GAGE, "SXM-1361112"),
                                    "Found %u CLASS1_LON points "
                                    "while supported up to %u "
                                    "(C%03uT%03uL%03uV%03u, line: %u)",
                                    valueLonCount, SXM_WXALERTS_LOC_POINT_MAX,
                                    cls, tabId, lang, version,
                                    sxm_csv_current_line(g->pPsv));
                    }
                }
                else {
                    WARN_SDK_EXT(SXM_GLOBAL_ID(tabId,
                                    WXA_TFILE_LOCATION_TID_STATES, "SXM-1361082",
                                    WXA_TFILE_LOCATION_TID_MARINA, "SXM-1361091",
                                    WXA_TFILE_LOCATION_TID_FIRE_ZONE, "SXM-1361102",
                                    WXA_TFILE_LOCATION_TID_RIVER_GAGE, "SXM-1361112"),
                                 "Failed to read CLASS1_LON "
                                 "(C%03uT%03uL%03uV%03u, line: %u)",
                                 cls, tabId, lang, version,
                                 sxm_csv_current_line(g->pPsv));
                    break;
                }

                if (LAT != NULL) {
                    strncpy(g->tmpStr, LAT, ARRAY_SIZE(g->tmpStr) - 1);
                    g->tmpStr[ARRAY_SIZE(g->tmpStr) - 1] = '\0';
                    valueLatCount = wxalerts_read_array_fix(&g->tmpStr[0],
                                            ",", pPoints, SXM_WXALERTS_LOC_POINT_MAX,
                                            &locBB.ll.lat, &locBB.ur.lat, 1);
                    if (valueLatCount > SXM_WXALERTS_LOC_POINT_MAX) {
                        WARN_SDK_EXT(SXM_GLOBAL_ID(tabId,
                                        WXA_TFILE_LOCATION_TID_STATES, "SXM-1361081",
                                        WXA_TFILE_LOCATION_TID_MARINA, "SXM-1361090",
                                        WXA_TFILE_LOCATION_TID_FIRE_ZONE, "SXM-1361101",
                                        WXA_TFILE_LOCATION_TID_RIVER_GAGE, "SXM-1361111"),
                                    "Found %u CLASS1_LAT points "
                                    "while supported up to %u "
                                    "(C%03uT%03uL%03uV%03u, line: %u)",
                                    valueLatCount, SXM_WXALERTS_LOC_POINT_MAX,
                                    cls, tabId, lang, version,
                                    sxm_csv_current_line(g->pPsv));
                    }
                }
                else {
                    WARN_SDK_EXT(SXM_GLOBAL_ID(tabId,
                                    WXA_TFILE_LOCATION_TID_STATES, "SXM-1361081",
                                    WXA_TFILE_LOCATION_TID_MARINA, "SXM-1361090",
                                    WXA_TFILE_LOCATION_TID_FIRE_ZONE, "SXM-1361101",
                                    WXA_TFILE_LOCATION_TID_RIVER_GAGE, "SXM-1361111"),
                                 "Failed to read CLASS1_LAT "
                                 "(C%03uT%03uL%03uV%03u, line: %u)",
                                 cls, tabId, lang, version,
                                 sxm_csv_current_line(g->pPsv));
                    break;
                }

                if (valueLatCount != valueLonCount) {
                    WARN_SDK_EXT("SXM-1357364",
                                 "Mismatch between amount of "
                                 "LAT (%u) and LON (%u) values "
                                 "(C%03uT%03uL%03uV%03u, line: %u)",
                                 valueLatCount, valueLonCount,
                                 cls, tabId, lang, version,
                                 sxm_csv_current_line(g->pPsv));
                    break;
                }

                /* Generate row depending in TABLEID */
                if (tabId != WXA_TFILE_LOCATION_TID_RIVER_GAGE) {
                    /* Expand the BB by ~0.0001 of degree to compensate
                       calculate and float-to-fix conversation */
                    wxalerts_fixmbr_expand(&locBB, (fix)3);
                    /* Write Bounding box */
                    sxm_tstream_put(tr->stream, locBB);
                    sxm_tstream_put(tr->stream, valueLonCount);
                    sxm_tstream_putb(tr->stream, pPoints, valueLonCount * sizeof(*pPoints));
                }
                else {
                    /* One point location */
                    if (valueLatCount != 1) {
                        WARN_SDK_EXT("SXM-1357364",
                                     "TABID %u must have only one-point location"
                                     " instead of provided %u points "
                                     "(C%03uT%03uL%03uV%03u, line: %u)",
                                     WXA_TFILE_LOCATION_TID_RIVER_GAGE,
                                     valueLatCount, cls, tabId, lang, version,
                                     sxm_csv_current_line(g->pPsv));
                        break;
                    }
                    sxm_tstream_put(tr->stream, pPoints[0]);
                }

                row.ltext = wxalerts_str(g->pPsv, WXA_TFILE_CLASS1_LTEXT);
                if (row.ltext != NULL) {
                    if (strlen(row.ltext) < SXM_WXALERTS_LOC_TEXT_MAX) {
                        sxm_tstream_puts(bld.stream, row.ltext);
                    }
                    else {
                        char truncatedLtext[SXM_WXALERTS_LOC_TEXT_MAX];
                        memcpy(truncatedLtext, row.ltext, SXM_WXALERTS_LOC_TEXT_MAX - 1);
                        truncatedLtext[SXM_WXALERTS_LOC_TEXT_MAX - 1] = '\0';
                        sxm_tstream_puts(tr->stream, truncatedLtext);

                        WARN_SDK_EXT(SXM_GLOBAL_ID(tabId,
                                        WXA_TFILE_LOCATION_TID_STATES,"SXM-1361077",
                                        WXA_TFILE_LOCATION_TID_MARINA, "SXM-1361087",
                                        WXA_TFILE_LOCATION_TID_FIRE_ZONE, "SXM-1361098",
                                        WXA_TFILE_LOCATION_TID_RIVER_GAGE, "SXM-1361108"),
                                     "CLASS1_LTEXT: '%s'. Max size exceeded (%u >= %u). "
                                     "Truncated: '%s' (C%03uT%03uL%03uV%03u, line: %u).",
                                     row.ltext, strlen(row.ltext),
                                     SXM_WXALERTS_LOC_TEXT_MAX, &truncatedLtext[0],
                                     cls, tabId, lang, version, sxm_csv_current_line(g->pPsv));
                    }
                }
                else {
                    WARN_SDK_EXT(SXM_GLOBAL_ID(tabId,
                                    WXA_TFILE_LOCATION_TID_STATES,"SXM-1361077",
                                    WXA_TFILE_LOCATION_TID_MARINA, "SXM-1361087",
                                    WXA_TFILE_LOCATION_TID_FIRE_ZONE, "SXM-1361098",
                                    WXA_TFILE_LOCATION_TID_RIVER_GAGE, "SXM-1361108"),
                                 "Failed to read CLASS1_LTEXT "
                                 "(C%03uT%03uL%03uV%03u, line: %u)",
                                 cls, tabId, lang, version,
                                 sxm_csv_current_line(g->pPsv));
                }

                row.extref = wxalerts_str(g->pPsv, WXA_TFILE_CLASS1_EXTREF);
                if (row.extref != NULL) {
                    if (strlen(row.extref) < SXM_WXALERTS_LOC_EXTREF_MAX) {
                        sxm_tstream_puts(bld.stream, row.extref);
                    }
                    else {
                        char truncatedExtRef[SXM_WXALERTS_LOC_EXTREF_MAX];
                        memcpy(truncatedExtRef, row.extref, SXM_WXALERTS_LOC_EXTREF_MAX - 1);
                        truncatedExtRef[SXM_WXALERTS_LOC_EXTREF_MAX - 1] = '\0';
                        sxm_tstream_puts(tr->stream, truncatedExtRef);

                        WARN_SDK_EXT(SXM_GLOBAL_ID(tabId,
                                        WXA_TFILE_LOCATION_TID_STATES,"SXM-1361079",
                                        WXA_TFILE_LOCATION_TID_MARINA, "SXM-1361088",
                                        WXA_TFILE_LOCATION_TID_FIRE_ZONE, "SXM-1361099",
                                        WXA_TFILE_LOCATION_TID_RIVER_GAGE, "SXM-1361109"),
                                     "CLASS1_EXTREF: '%s'. Max size exceeded (%u >= %u). "
                                     "Truncated: '%s' (C%03uT%03uL%03uV%03u, line: %u).",
                                     row.extref, strlen(row.extref),
                                     SXM_WXALERTS_LOC_EXTREF_MAX, &truncatedExtRef[0],
                                     cls, tabId, lang, version, sxm_csv_current_line(g->pPsv));
                    }
                }
                else {
                    WARN_SDK_EXT(SXM_GLOBAL_ID(tabId,
                                    WXA_TFILE_LOCATION_TID_STATES,"SXM-1361079",
                                    WXA_TFILE_LOCATION_TID_MARINA, "SXM-1361088",
                                    WXA_TFILE_LOCATION_TID_FIRE_ZONE, "SXM-1361099",
                                    WXA_TFILE_LOCATION_TID_RIVER_GAGE, "SXM-1361109"),
                                 "Failed to read CLASS1_EXTREF "
                                 "(C%03uT%03uL%03uV%03u, line: %u)",
                                 cls, tabId, lang, version,
                                 sxm_csv_current_line(g->pPsv));
                }

                row.exttype = wxalerts_str(g->pPsv, WXA_TFILE_CLASS1_EXTTYPE);
                if (row.exttype != NULL) {
                    if (strlen(row.exttype) < SXM_WXALERTS_LOC_EXTTYPE_MAX) {
                        sxm_tstream_puts(bld.stream, row.exttype);
                    }
                    else {
                        char truncatedExtType[SXM_WXALERTS_LOC_EXTTYPE_MAX];
                        memcpy(truncatedExtType, row.exttype, SXM_WXALERTS_LOC_EXTTYPE_MAX - 1);
                        truncatedExtType[SXM_WXALERTS_LOC_EXTTYPE_MAX - 1] = '\0';
                        sxm_tstream_puts(tr->stream, truncatedExtType);

                        WARN_SDK_EXT(SXM_GLOBAL_ID(tabId,
                                        WXA_TFILE_LOCATION_TID_STATES,"SXM-1361080",
                                        WXA_TFILE_LOCATION_TID_MARINA, "SXM-1361089",
                                        WXA_TFILE_LOCATION_TID_FIRE_ZONE, "SXM-1361100",
                                        WXA_TFILE_LOCATION_TID_RIVER_GAGE, "SXM-1361110"),
                                     "CLASS1_EXTTYPE: '%s'. Max size exceeded (%u >= %u). "
                                     "Truncated: '%s' (C%03uT%03uL%03uV%03u, line: %u).",
                                     row.exttype, strlen(row.exttype),
                                     SXM_WXALERTS_LOC_EXTTYPE_MAX, &truncatedExtType[0],
                                     cls, tabId, lang, version, sxm_csv_current_line(g->pPsv));
                    }
                }
                else {
                    WARN_SDK_EXT(SXM_GLOBAL_ID(tabId,
                                    WXA_TFILE_LOCATION_TID_STATES,"SXM-1361080",
                                    WXA_TFILE_LOCATION_TID_MARINA, "SXM-1361089",
                                    WXA_TFILE_LOCATION_TID_FIRE_ZONE, "SXM-1361100",
                                    WXA_TFILE_LOCATION_TID_RIVER_GAGE, "SXM-1361110"),
                                 "Failed to read CLASS1_EXTTYPE "
                                 "(C%03uT%03uL%03uV%03u, line: %u)",
                                 cls, tabId, lang, version,
                                 sxm_csv_current_line(g->pPsv));
                }

                if (wxa_tbl_put_idx(&bld, row.lcode) == TRUE) {
                    if (0 == subTableInit) {
                        subTableBB = locBB;
                        subTableInit = !subTableInit;
                    }
                    else {
                        subTableBB.ll.lat = MIN(locBB.ll.lat, subTableBB.ll.lat);
                        subTableBB.ll.lon = MIN(locBB.ll.lon, subTableBB.ll.lon);
                        subTableBB.ur.lat = MAX(locBB.ur.lat, subTableBB.ur.lat);
                        subTableBB.ur.lon = MAX(locBB.ur.lon, subTableBB.ur.lon);
                    }
                    wxa_tbl_end(&bld);
                    ++count;
                }
                else {
                    WARN_SDK("Ignoring the record with LCODE %u TABINDEX %u"
                             " (C%03uT%03uL%03uV%03u, line: %u)",
                             row.lcode, row.tabindex, cls, tabId, lang, version,
                             sxm_csv_current_line(g->pPsv));
                }
            }

            if (0 != count) {
                WxaLocationTableIdx *idx;

                rc = wxa_tbl_commit(g, &bld, (ushort)curTABINDEX);
                if (rc != SXM_E_OK) {
                    sxe_free(locationHdr);
                    sxm_tfile_chain_free(tableRootChain);
                    sxe_free(pPoints);
                    break;
                }

                idx = &locationHdr->idx[curTABINDEX];
                idx->block1st = fakeTable.block_1st;
                idx->blockCount = fakeTable.block_count;
                idx->idx_rec_count = fakeTable.idx_rec_count;
                idx->content_offset = fakeTable.content_offset;
                idx->bounding_box = subTableBB;
                /* Expand the BB by ~0.0001 of degree to compensate
                   calculate and float-to-fix conversation */
                wxalerts_fixmbr_expand(&idx->bounding_box, (fix)3);
            }

            if (sxm_tfile_write(g->dbfile, tableRootChain,
                    sxm_tfile_chain_count(tableRootChain), locationHdr) != sxm_tfile_chain_count(tableRootChain))
            {
                WARN_SDK("Failed to write location's descriptor block");
                sxe_free(pPoints);
                sxm_tfile_chain_free(tableRootChain);
                sxe_free(locationHdr);
                rc = SXM_E_ERROR;
                break;
            }
            else
            {
                DEBUG_SDK("    ** Writing %d block(s)",
                    (int)sxm_tfile_chain_count(tableRootChain));
            }


            sxm_free(pPoints);

            sxm_tfile_chain_free(tableRootChain);
            sxe_free(locationHdr);
        }
        break;

        case WXA_TFILE_TABLE_CLASS_PHRASE: {
            wxa_tbl_init(g, &bld, &g->root->tables[table_idx]);

            /* Fill up the data */
            while (SXM_E_OK == rc) {
                long readVal;
                WxaDBRowClass2 row;

                rc = (SXMResultCode)sxm_csv_next_line(g->pPsv);
                if (SXM_E_OK != rc) {
                    if (SXM_E_NOENT == rc) {
                        rc = SXM_E_OK;
                    }
                    break;
                }

                tr = wxa_tbl_begin(&bld);

                readVal = wxalerts_int(g->pPsv, WXA_TFILE_CLASS2_CPCODE);
                if (!IS_IN_RANGE(readVal, 0, (int)USHRT_MAX)) {
                    WARN_SDK_EXT("SXM-1361121",
                                 "Unsupported CLASS2_CPCODE: %d "
                                 "(C%03uT%03uL%03uV%03u, line: %u)",
                                 readVal, cls, tabId, lang, version,
                                 sxm_csv_current_line(g->pPsv));
                    continue;
                }
                row.cpcode = (ushort)readVal;

                row.cptext = wxalerts_str(g->pPsv, WXA_TFILE_CLASS2_CPTEXT);
                if (row.cptext != NULL) {
                    if (strlen(row.cptext) < SXM_WXALERTS_CPTEXT_MAX) {
                        sxm_tstream_puts(bld.stream, row.cptext);
                    }
                    else {
                        char truncatedCpText[SXM_WXALERTS_CPTEXT_MAX];
                        memcpy(truncatedCpText, row.cptext, SXM_WXALERTS_CPTEXT_MAX - 1);
                        truncatedCpText[SXM_WXALERTS_CPTEXT_MAX - 1] = '\0';
                        sxm_tstream_puts(tr->stream, truncatedCpText);

                        WARN_SDK_EXT("SXM-1361123",
                            "CLASS2_CPTEXT: '%s'. Max size exceeded (%u >= %u). "
                            "Truncated: '%s' (C%03uT%03uL%03uV%03u, line: %u).",
                            row.cptext, strlen(row.cptext),
                            SXM_WXALERTS_CPTEXT_MAX, &truncatedCpText[0],
                            cls, tabId, lang, version, sxm_csv_current_line(g->pPsv));
                    }
                }
                else {
                    WARN_SDK_EXT("SXM-1361123",
                                 "Failed to read CLASS2_CPTEXT "
                                 "(C%03uT%03uL%03uV%03u, line: %u)",
                                 cls, tabId, lang, version,
                                 sxm_csv_current_line(g->pPsv));
                }

                if (wxa_tbl_put_idx(&bld, row.cpcode) == TRUE) {
                    ++count;
                    wxa_tbl_end(&bld);
                }
                else {
                    WARN_SDK("Phrase, Ignoring the record #%d. Line: %u",
                        (int)row.cpcode, sxm_csv_current_line(g->pPsv));
                }
            }

            rc = wxa_tbl_commit(g, &bld, (ushort)-1);
        }
        break;
        default: {
            WARN_SDK("Unsupported table class detected %d", (int)cls);
        }
        break;
    }

    /* Destroy the stream */
    sxm_tstream_destroy(bld.stream);
    bld.stream = NULL;

    DEBUG_SDK("Loaded %d row(s)", count);
    return rc;
}

static int wxalerts_files_input_callback(const SXMFilesInputProps *pProps,
                                         const SXMFilesInputRecord *pRecord,
                                         void *pUserData)
{
    SXMResultCode rc = SXM_E_OK;
    int cls = 0, table = 0, lang = 0, ver = 0, scrc;
    const char *pFileName = sdkfiles_get_file_name_pointer(pProps->pFileName);

    if (pFileName == NULL) {
        PLOG_SDK("Failed to get filename from '%s'", pProps->pFileName);
        return SXM_E_INVAL;
    }

    /* Parse file name */
    scrc = sscanf(pFileName,
                  WXALERTS_PSV_FILE_NAME_FORMAT,
                  &cls, &table, &lang, &ver);

    if ((scrc != 4 /* magic number of sscanf'ed elements */) ||
        (0 != (cls & ~0xFF)) ||
        (0 != (table & ~0xFF)) ||
        (0 != (lang & ~0xFF))) {
        WARN_SDK_EXT("SXM-1357084", "Unsupported baseline: %s", pFileName);
        /* Skip this file and continue iteration */
        rc = SXM_E_OK;
    }
    else {
        WxaSdkFileGenerator *pGenData = (WxaSdkFileGenerator*)pUserData;

        /* Process file */
        rc = (SXMResultCode)sdkfiles_create_buffer_psv_parser(pRecord, '|',
                                                  WXALERTS_PSV_LINE_SIZE_MAX,
                                                  &(pGenData->pPsv));
        if (SXM_E_OK == rc) {

            rc = wxalerts_build_table(pGenData, (byte)cls, (byte)table, (byte)lang, (byte)ver);

            sxm_csv_delete(pGenData->pPsv);
            pGenData->pPsv = NULL;
        }
        else {
            PLOG_SDK("Failed to create PSV parser for '%s' (%s)",
                     pProps->pFileName, sxm_sdk_format_result((int)rc));
            /* Stop iteration */
            rc = SXM_E_ERROR;
        }
    }

    return (int)rc;
}

/*******************************************************************************
 *
 * Function    :  wxalerts_build
 *
 ********************************************************************************/
int wxalerts_build(const SXMFilesInput *pFilesInput,
                   SXMMakePathCallback_t makePath, int version)
{
    int rc = SXM_E_OK;
    WxaSdkFileGenerator *pGenData = NULL;

    UNUSED_VAR(version);

    DEBUG_SDK("  WxaTFileHeader = %d", (int)sizeof(WxaTFileHeader));

    switch (0) { default: {

        SXMTFileStat st;

        pGenData = (WxaSdkFileGenerator*)sxe_calloc(1, sizeof(WxaSdkFileGenerator));
        if (NULL == pGenData) {
            WARN_SDK("Failed to allocate WxaSdkFileGenerator");
            rc = SXM_E_NOMEM;
            break;
        }

        pGenData->dbfile =
            sxm_tfile_create(WXA_SERVICE_DB_FILE_TYPE,
                             WXA_SERVICE_NAME,
                             WXA_SERVICE_DB_NAME,
                             WXA_SERVICE_NAME,
                             WXA_TFILE_SCHEMA_VERSION,
                             SXM_TFILE_VERSION,
                             WXA_TFILE_ROOT_BLOCK_COUNT * WXA_TFILE_BLOCK_SIZE,
                             WXA_TFILE_BLOCK_COUNT,
                             WXA_TFILE_BLOCK_SIZE,
                             makePath, &rc);
        if (NULL == pGenData->dbfile) {
            PLOG_SDK("Failed to create DB file (%s)", sxm_sdk_format_result(rc));
            break;
        }

        pGenData->root = (WxaTFileHeader*)sxm_tfile_root(pGenData->dbfile);
        if (NULL == pGenData->root) {
            PLOG_SDK("Failed to start to get root");
            rc = SXM_E_ERROR;
            break;
        }

        rc = sxm_tfile_start(pGenData->dbfile);
        if (rc != SXM_E_OK) {
            PLOG_SDK("Failed to start transaction (%s)", sxm_sdk_format_result(rc));
            break;
        }

        /* Enumerate psv files */
        rc = sxm_files_input_enumerate(pFilesInput, "psv",
                                       wxalerts_files_input_callback,
                                       pGenData);
        if (SXM_E_OK != rc) {
            PLOG_SDK("Input files enumeration failed (%s)", sxm_sdk_format_result(rc));
            break;
        }

        /* Set the DB version to initial/never updated value */
        rc = sxm_tfile_update_version(pGenData->dbfile, WXA_TFILE_INIT_VERSION);
        if (rc != SXM_E_OK) {
            PLOG_SDK("Failed to update DB version (%s)", sxm_sdk_format_result(rc));
            break;
        }

        rc = sxm_tfile_commit(pGenData->dbfile);
        if (rc != SXM_E_OK) {
            WARN_SDK("Failed to commit DB file (%s)", sxm_sdk_format_result(rc));
            break;
        }

        rc = sxm_tfile_stat(pGenData->dbfile, &st);
        if (rc != SXM_E_OK) {
            PLOG_SDK("Failed to gather stat from the t-file (%s)", sxm_sdk_format_result(rc));
            break;
        }

        print_tfile_statistics(WXA_SERVICE_NAME, st);

    }} /* switch (0) { default: { */

    if (NULL != pGenData) {
        if (NULL != pGenData->dbfile) {
            sxm_tfile_close(pGenData->dbfile);
        }

        sxe_free(pGenData);
    }

    return rc;
}

#ifdef SDKFILES_STANDALONE_BUILD
/*******************************************************************************
*
* Function    :  wxalerts_init_rec_bytebuff
*
* Description :  Creates byte buffer pointed to the address within
*                memory block according to the index of the row
*
********************************************************************************/
static SXMByteBuff *wxalerts_init_rec_bytebuff(const WxaTable *tbl,
                                               uint idx, byte *pData,
                                               SXMByteBuff *pByteBuf)
{
    const ushort offset = ((ushort*)(void*)pData)[idx];
    if (offset != WXA_TFILE_INDEX_INVALID_2B) {
        const uint abs_offset = tbl->content_offset + WXA_TFILE_OFFSET_UNPACK(offset);
        pByteBuf = sxm_bytebuff_init(pByteBuf, pData,
            (int)(tbl->block_count * sxm_tfile_bsize_static(WXA_TFILE_BLOCK_SIZE)),
            (int)abs_offset);
    }
    else {
        pByteBuf = NULL;
    }

    return pByteBuf;
}

/*******************************************************************************
 *
 * Function    :  wxalerts_check_tfile_table
 *
 ********************************************************************************/
static void wxalerts_check_tfile_table(SXMTFile *dbfile, WxaTable *tbl)
{
    byte *data;
    int rc;
    SXMTFileChain *chain = NULL;
    data = (byte*)sxm_tfile_alloc_and_read(dbfile, tbl->block_1st, tbl->block_count, &chain, &rc);
    if (NULL == data) {
        PLOG_SDK("Failed to load %d block since %d (%d)", rc, tbl->block_1st, tbl->block_count);
        return;
    }
    else if (tbl->cls == WXA_TFILE_TABLE_CLASS_ALERT_TYPE)
    {
        WxaDBRowClass0 row;
        SXMByteBuff byteBuf;
        for (row.acode = 0; row.acode < tbl->idx_rec_count; ++row.acode) {

            if (NULL != wxalerts_init_rec_bytebuff(tbl, row.acode, data, &byteBuf)) {

                row.apriority = sxm_bytebuff_b1(&byteBuf);

                row.atext = (const char*)sxm_bytebuff_align(&byteBuf);
                sxm_bytebuff_string_skip(&byteBuf);

                row.extref = (const char*)sxm_bytebuff_align(&byteBuf);
                sxm_bytebuff_string_skip(&byteBuf);

                if (NULL != tql) {
                    rc = sxm_tql_evaluate(tql, &row);
                    if ((rc != SXM_E_OK) && (rc != SXM_E_NOENT)) {
                        WARN_SDK("Failed to evaluate TQL");
                    }
                }
            }
        }
    }
    else if (tbl->cls == WXA_TFILE_TABLE_CLASS_ALERT_LOCATION)
    {
        WxaTable fakeTbl;
        const WxaLocationTableHeader *hdr = (WxaLocationTableHeader *)(void*)data;
        WxaDBRowClass1 row;
        SXMByteBuff byteBuf;

        for (row.tabindex = 0;
            row.tabindex < (int)ARRAY_SIZE(hdr->idx);
             ++row.tabindex)
        {
            byte* sub_tbl_data;
            SXMTFileChain *subChain;
            const WxaLocationTableIdx *idx = &hdr->idx[row.tabindex];

            if (NULL == tql) {
                DEBUG_SDK("  *** TABINDEX = %2d, Blocks [%d:%d], "
                       "Idx: %d, ll[%.6f, %.6f] - ur [%.6f, %.6f]",
                    (int)row.tabindex,
                    idx->block1st, idx->block1st + idx->blockCount - 1,
                    idx->idx_rec_count,
                    fix2float(idx->bounding_box.ll.lat),
                    fix2float(idx->bounding_box.ll.lon),
                    fix2float(idx->bounding_box.ur.lat),
                    fix2float(idx->bounding_box.ur.lon));
            }
            fakeTbl.block_1st = idx->block1st;
            fakeTbl.block_count = idx->blockCount;
            fakeTbl.idx_rec_count = idx->idx_rec_count;
            fakeTbl.content_offset = idx->content_offset;

            if (fakeTbl.block_count == 0) {
                continue;
            }

            /* Read table the data */
            sub_tbl_data = (byte*)
                sxm_tfile_alloc_and_read(dbfile,
                    fakeTbl.block_1st, fakeTbl.block_count, &subChain, &rc);
            if (NULL == sub_tbl_data) {
                WARN_SDK("Failed to read enough data required by the sub-table (%s)",
                         sxm_sdk_format_result(rc));
                continue;
            }

            for (row.lcode = 0; row.lcode < fakeTbl.idx_rec_count; ++row.lcode)
            {
                if (NULL != wxalerts_init_rec_bytebuff(&fakeTbl, row.lcode, sub_tbl_data, &byteBuf)) {
                    if (tbl->table == WXA_TFILE_LOCATION_TID_RIVER_GAGE) {
                        SXMFixMBR bbox;
                        row.bb = &bbox;
                        row.bb->ll = row.bb->ur = *((SXMFixPoint*)sxm_bytebuff_align(&byteBuf));
                        sxm_bytebuff_skip(&byteBuf, (uint)sizeof(SXMFixPoint));

                        row.ltext = (const char*)sxm_bytebuff_align(&byteBuf);
                        sxm_bytebuff_string_skip(&byteBuf);

                        row.extref = (const char*)sxm_bytebuff_align(&byteBuf);
                        sxm_bytebuff_string_skip(&byteBuf);

                        row.exttype = (const char*)sxm_bytebuff_align(&byteBuf);
                        sxm_bytebuff_string_skip(&byteBuf);

                        if (NULL == tql) {
                            DEBUG_SDK(
                                "[%4d]  > %4d pt(s) ll[%.6f, %.6f] - ur [%.6f, %.6f]",
                                (int)row.lcode, 1,
                                fix2float(row.bb->ll.lat), fix2float(row.bb->ll.lon),
                                fix2float(row.bb->ur.lat), fix2float(row.bb->ur.lon));
                        }
                        else {
                            rc = sxm_tql_evaluate(tql, &row);
                            if ((rc!= SXM_E_OK) && (rc != SXM_E_NOENT)) {
                                WARN_SDK("Failed to evaluate TQL");
                                continue;
                            }
                        }
                    }
                    else {
                        row.bb = (SXMFixMBR*)sxm_bytebuff_align(&byteBuf);
                        sxm_bytebuff_skip(&byteBuf, (uint)sizeof(SXMFixMBR));

                        row.points_count = (ushort)sxm_bytebuff_g4(&byteBuf);

                        row.points = (SXMFixPoint*)sxm_bytebuff_align(&byteBuf);
                        sxm_bytebuff_skip(&byteBuf, (uint)(row.points_count * sizeof(SXMFixPoint)));

                        row.ltext = (const char*)sxm_bytebuff_align(&byteBuf);
                        sxm_bytebuff_string_skip(&byteBuf);

                        row.extref = (const char*)sxm_bytebuff_align(&byteBuf);
                        sxm_bytebuff_string_skip(&byteBuf);

                        row.exttype = (const char*)sxm_bytebuff_align(&byteBuf);
                        sxm_bytebuff_string_skip(&byteBuf);

                        if (NULL == tql) {
                            DEBUG_SDK(
                                "[%4u]      > %4u pt(s) ll[%.6f, %.6f] - ur [%.6f, %.6f]",
                                row.lcode, row.points_count,
                                fix2float(row.bb->ll.lat), fix2float(row.bb->ll.lon),
                                fix2float(row.bb->ur.lat), fix2float(row.bb->ur.lon));
                        }
                        else {
                            rc = sxm_tql_evaluate(tql, &row);
                            if ((rc!= SXM_E_OK) && (rc != SXM_E_NOENT)) {
                                WARN_SDK("Failed to evaluate TQL %d", rc);
                                continue;
                            }
                        }
                    }
                }
            }
            sxe_free(sub_tbl_data);
            sxm_tfile_chain_free(subChain);
        }
    }
    else if (tbl->cls == WXA_TFILE_TABLE_CLASS_PHRASE) {
        WxaDBRowClass2 row;
        for (row.cpcode = 0; row.cpcode < tbl->idx_rec_count; ++row.cpcode) {
            SXMByteBuff bb;
            if (wxalerts_init_rec_bytebuff(tbl, row.cpcode, data, &bb) != NULL) {
                row.cptext = (char*)sxm_bytebuff_align(&bb);
                if ((row.cptext != NULL) && (tql != NULL)) {
                    rc = sxm_tql_evaluate(tql, &row);
                    if ((rc != SXM_E_OK) && (rc != SXM_E_NOENT)) {
                        WARN_SDK("Failed to evaluate TQL %d", rc);
                    }
                }
            }

        }
    }
    if (NULL != data) {
        sxe_free(data);
    }
    sxm_tfile_chain_free(chain);

    return;
}

/*******************************************************************************
 *
 * Function    :  wxalerts_check_tfile
 *
 ********************************************************************************/
void wxalerts_check_tfile(const char *query, SXMMakePathCallback_t makePath)
{
    WxaTFileHeader *root;
    WxaTable *tbl_iter, *tbl_end;
    WxaTQLArg tqlArgs;
    SXMTFile *dbfile = NULL;
    SXMTFileStat st;
    uint schema;
    int rc;

    switch (0) { default: {
        dbfile = sxm_tfile_open_cust(WXA_SERVICE_DB_FILE_TYPE,
                                     WXA_SERVICE_NAME,
                                     WXA_SERVICE_DB_NAME, "rb",
                                     WXA_SERVICE_NAME, &schema, 
                                     makePath, &rc);
        if (NULL == dbfile) {
            WARN_SDK("Failed to open DB the file (%s)",
                     sxm_sdk_format_result(rc));
            break;
        }

        root = (WxaTFileHeader*) sxm_tfile_root(dbfile);
        if (NULL != query)
        {
            memset(&tqlArgs, 0, sizeof(tqlArgs));
            tqlArgs.ref_tables = SXMTQL_SERVICE_TABLES;
            tqlArgs.root = root;
            tqlArgs.pname = &tqlArgs.names[0];

            wxalerts_tql_interface.tprobe = &wxalerts_tprobe;
            wxalerts_tql_interface.cprobe = &wxalerts_cprobe;
            wxalerts_tql_interface.row_lookup = &wxalerts_row_lookup;
            wxalerts_tql_interface.value_output = &wxalerts_value_output; 
            if (SXM_E_OK != sxm_tql_statement(&tql, &wxalerts_tql_interface, query, &tqlArgs))
            {
                WARN_SDK("failed to create statement for TQL query %s", query);
                break;
            }
            else if (NULL == tql)
            {
                WARN_SDK("Zero TQL handle");
                break;
            }
        }

        rc = sxm_tfile_stat(dbfile, &st);
        if (rc != SXM_E_OK) {
            WARN_SDK("Failed to gather stat from the t-file (%s)",
                     sxm_sdk_format_result(rc));
            break;
        }

        print_tfile_statistics(WXA_SERVICE_NAME, st);

        if (NULL == tql)
            DEBUG_SDK("Versions: data version %u  Schema version %u",
            st.dversion, st.dschema);
        if (st.dschema != WXA_TFILE_SCHEMA_VERSION) {
            WARN_SDK("Unsupported schema version %u", st.dschema);
            break;
        }

        /* TABLES */
        if (NULL == tql)
            DEBUG_SDK("Found %d table(s)", root->tables_count);
        for (tbl_iter = &root->tables[0], tbl_end = &root->tables[root->tables_count];
            tbl_iter < tbl_end;
            ++tbl_iter)
        {
            if (NULL == tql) {
                WxaTableField *fld_iter = &root->fields[0],
                    *fld_end = &root->fields[root->fields_count];
                DEBUG_SDK("C: %03d, T: %03d, L: %03d, V:%03d, Blocks [%d:%d], Idx: %d",
                    (int)tbl_iter->cls, (int)tbl_iter->table,
                    (int)tbl_iter->lang, (int)tbl_iter->version,
                    (int)tbl_iter->block_1st,
                    (int)(tbl_iter->block_count ? (tbl_iter->block_1st + tbl_iter->block_count - 1) : 0),
                    (int)tbl_iter->idx_rec_count);

                for (; fld_iter < fld_end; ++fld_iter) {
                    if (fld_iter->cls == tbl_iter->cls) {
                        DEBUG_SDK("%2d -> %*.*s",
                            (int)fld_iter->id,
                            (int)sizeof(fld_iter->name),
                            (int)sizeof(fld_iter->name), fld_iter->name);
                    }
                }
            }
            else {
                char table_name[WXALERTS_TABLE_NAME_MAX];
                sxm_snprintf(table_name, sizeof(table_name) - 1, "c%dt%dl%d",
                    (int)tbl_iter->cls, (int)tbl_iter->table, (int)tbl_iter->lang);
                if (sxm_tql_query_table(tql, &table_name[0]) != SXM_E_OK) {
                    /* Move to the next table for verification */
                    continue;
                }
            }

            wxalerts_check_tfile_table(dbfile, tbl_iter);
        }
    }}

    if (NULL != dbfile)
    {
        sxm_tfile_close(dbfile);
    }
    if (NULL != tql)
    {
        sxm_tql_statement_destroy(tql);
        tql = NULL;
    }
}
#endif /* #ifdef SDKFILES_STANDALONE_BUILD */
