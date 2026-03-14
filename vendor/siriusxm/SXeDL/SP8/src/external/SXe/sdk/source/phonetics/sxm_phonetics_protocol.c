/************************************************************************
*                                                                      *
*            SXM_PHONETICS_PROTOCOL.C                                  *
*            ========================                                  *
*                                                                      *
*            Copyright 2013 Sirius XM Radio, Inc.                      *
*                   All Rights Reserved.                               *
*            Licensed Materials - Property of Sirius XM Radio, Inc.    *
*                                                                      *
*    Implementation of the bitstream decoder for phonetics             *
*                                                                      *
************************************************************************/

#define DEBUG_TAG "phonetics"

#define PHN_SCODES_TABLE
#include "sxm_phonetics_internal.h"

static PhoneticsService *service = NULL;

/* Special debug macros */
#define SXM_PHONETICS_LOG_AU_PACKET(_carId, _auSize) \
    DEBUG_PKT("Incoming AU (CARID: %u, Size: %u)", (_carId), (uint)(_auSize))

#define SXM_PHONETICS_LOG_DEFINITION_DATA_COMPLETE(_tid, _tdver) \
    EVENT_PKT("PROCESSED Table Definition (TID: %u, TDVER: %u)", (_tid), (_tdver))

#define SXM_PHONETICS_LOG_UPDATE_AU(_carId, _auct, _autot, _tid) \
    DEBUG_PKT("Update Entry AU %u/%u (CARID: %u, TID: %u)", (_auct), \
              (_autot), (_carId), (_tid))

#define SXM_PHONETICS_LOG_UPDATE_DATA_COMPLETE(_carid, _tid, _tdver, _tabver) \
    EVENT_PKT("PROCESSED Update Table Entry (CARID: %u, TID: %u, TDVER: %u, TABVER: %u)", \
              (_carid), (_tid), (_tdver), (_tabver))

#ifdef SXM_DEBUG_PKT_METRICS
SXESDK_API uint phonetics_packets = 0;
SXESDK_API uint phonetics_bytes = 0;
#endif //#ifdef SXM_DEBUG_PKT_METRICS

// table capacities indexed by Table ID
static uint caps[PHN_ACTIVE_TABLE_COUNT] = { CHANNELS, CATEGORIES, TRAFFIC, TEAMS, LEAGUES};
// max value id
static uint idsMax[] = {1023, 63, 63, 1023, 15, 1023, 63};

//
// 7-bit ASCII to scode
//
#ifndef _WIN32
static const byte scodes[128] = { /*[0 ... 127]=0xff,
                                  ['\0']=0x00,*/[' ']=0x01, ['.']=0x02, ['"']=0x03, ['%']=0x04, ['~']=0x05, ['2'
                                  ]=0x06, ['3']=0x07, ['4']=0x08, ['9']=0x09, ['@']=0x0a, ['{']=0x0b, ['a'
                                  ]=0x0c, ['b']=0x0d, ['d']=0x0e, ['e']=0x0f, ['f']=0x10, ['g']=0x11, ['h'
                                  ]=0x12, ['?']=0x13, ['i']=0x14, ['j']=0x15, ['\\']=0x16, ['k']=0x17,
                                  ['l' ]=0x18, ['m']=0x19, ['n']=0x1a, ['o']=0x1b, ['p']=0x1c, ['r']=0x1d,
                                  ['s' ]=0x1e, ['t']=0x1f, ['u']=0x20, ['v']=0x21, ['w']=0x22, ['x']=0x23,
                                  ['y' ]=0x24, ['z']=0x25, ['A']=0x26, ['B']=0x27, ['D']=0x28, ['E']=0x29,
                                  ['G' ]=0x2a, ['H']=0x2b, ['I']=0x2c, ['J']=0x2d, ['Y']=0x2e, ['N']=0x2f,
                                  ['O' ]=0x30, ['R']=0x31, ['S']=0x32, ['T']=0x33, ['U']=0x34, ['V']=0x35,
                                  ['Z' ]=0x36, ['`']=0x38, };

//
// 7-bit ASCII to scode lookup table
//
#else
static const byte scodes[128] = {
    /*00*/0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00,
    /*08*/0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00,
    /*10*/0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00,
    /*18*/0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00,
    /*20*/0x01, 0x00, 0x03, 0x00, 0x00, 0x04, 0x00, 0x00,
    /*28*/0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x02, 0x00,
    /*30*/0x00, 0x00, 0x06, 0x07, 0x08, 0x00, 0x00, 0x00,
    /*38*/0x00, 0x09, 0x00, 0x00, 0x00, 0x00, 0x00, 0x13,
    /*40*/0x0a, 0x26, 0x27, 0x00, 0x28, 0x29, 0x00, 0x2a,
    /*48*/0x2b, 0x2c, 0x2d, 0x00, 0x00, 0x00, 0x2f, 0x30,
    /*50*/0x00, 0x00, 0x31, 0x32, 0x33, 0x34, 0x35, 0x00,
    /*58*/0x00, 0x2e, 0x36, 0x00, 0x16, 0x00, 0x00, 0x00,
    /*60*/0x38, 0x0c, 0x0d, 0x00, 0x0e, 0x0f, 0x10, 0x11,
    /*68*/0x12, 0x14, 0x15, 0x17, 0x18, 0x19, 0x1a, 0x1b,
    /*70*/0x1c, 0x00, 0x1d, 0x1e, 0x1f, 0x20, 0x21, 0x22,
    /*78*/0x23, 0x24, 0x25, 0x0b, 0x00, 0x00, 0x05, 0x00,
};
#endif

//
//  Common SAMPA strings coding sequences
//
#define OFFSET 0x39
static const char* const common[] = { "D@", " \"", "\"sports", "hVn.drEd",
    "re.di.o", "sl.ri.@s", "Eks.\"Em" };

/*******************************************************************************
*
* Function    :  This closes T-file.
*
********************************************************************************/
static void sxm_phn_tfile_close(void)
{
    ENTER_DBF("");

    // Close the DB file if it exists
    if (service->tfile != NULL)
    {
        sxm_tfile_close(service->tfile);
        service->tfile = NULL;
    }

    LEAVE_DBF("");
}

/*******************************************************************************
 *
 * This function is called to check and load database file.
 *
 * \param[in]   s             Pointer to the PHN Service Object.
 *
 * \retval    SXM_E_NO_DB     If transaction file is missing.
 * \retval    SXM_E_BAD_DB    If transaction file is corrupt.
 * \retval    SXM_E_OK        If success.
 *
 ********************************************************************************/
static int sxm_phn_tfile_open(void) {
    uint schema;
    int rc;
    uint *pUser;
    PhnDBRoot *pRoot;

    ENTER_DBF("");

    service->tfile = sxm_tfile_open(PHN_DB_FILE_TYPE,
                                    PHN_SERVICE_NAME,
                                    PHN_SERVICE_NAME, "r+b",
                                    PHN_SERVICE_NAME,
                                    &schema, &rc);

    if (service->tfile == NULL)
    {
        ERROR_DBF("Failed to open DB file (%s)", sxm_sdk_format_result(rc));
    }
    else
    {
        if (schema != PHN_TFILE_SCHEMA_VERSION)
        {
            ERROR_DBF("Unsupported schema version %d (expected: %d)",
                      (int)schema, PHN_TFILE_SCHEMA_VERSION);
            rc = SXM_E_BAD_DB;
        }
        else
        {
            pRoot = (PhnDBRoot *)(void*)sxm_tfile_root(service->tfile);
            if (pRoot == NULL)
            {
                ERROR_DBF("Failed to get root data");
                rc = SXM_E_BAD_DB;
            }
            else
            {
                service->dbroot = *pRoot;
                pUser = sxm_tfile_user(service->tfile);
                DEBUG_DBF("t-file validation success (version: %d)", pUser[0]);
            }
        }
    }

    if (rc != SXM_E_OK) {
        sxm_phn_tfile_close();
    }

    LEAVE_DBF("%s", sxm_sdk_format_result(rc));
    return rc;
}

/*******************************************************************************
 *
 * This function updates the T-file.
 *
 ********************************************************************************/
static int sxm_phn_tfile_update(void) {
    int rc;

    ENTER_DBF("");

    rc = sxm_tfile_start(service->tfile);
    if (SXM_E_OK != rc)
    {
        ERROR_DBF("Failed to start t-file (%s)", sxm_sdk_format_result(rc));
    }
    else
    {
        PhnDBRoot *pRoot = (PhnDBRoot*)sxm_tfile_root(service->tfile);
        if (NULL == pRoot)
        {
            ERROR_DBF("Failed to get root data");
            rc = SXM_E_PIPE;
        }
        else
        {
            *pRoot = service->dbroot;
            rc = sxm_tfile_commit(service->tfile);
            if (SXM_E_OK != rc)
            {
                ERROR_DBF("Failed t-file commit (%s)", sxm_sdk_format_result(rc));
            }
        }
        if (SXM_E_OK != rc)
        {
            sxm_tfile_cancel(service->tfile);
        }
    }

    LEAVE_DBF("(%d)", rc);
    return rc;
}

/*******************************************************************************
 *
 * This function initializes service info.
 *
 ********************************************************************************/
static void phn_service_init(PhoneticsService *s)
{
    int i;

    ENTER_DBF("");

    // init version info
    for (i = SXM_PHN_TABLE_FIRST; i < PHN_ACTIVE_TABLE_COUNT; i++)
    {
        s->version[i] = s->dbroot.version[i];
        s->updtbl[i].tabver = (ushort)s->dbroot.version[i];
    }

    // init table addresses indexed by Table ID
    s->table[SXM_PHN_TABLE_FIRST] = s->dbroot.Channel;
    s->table[SXM_PHN_TABLE_FIRST + 1] = s->dbroot.Category;
    s->table[SXM_PHN_TRAFFIC] = s->dbroot.Traffic;
    s->table[SXM_PHN_TEAMS] = s->dbroot.Teams;
    s->table[SXM_PHN_LEAGUES] = s->dbroot.Leagues;

    // map table id
    s->indexes[SXM_PHN_CHANNEL]   = 0;
    s->indexes[SXM_PHN_CATEGORY]  = 1;
    s->indexes[SXM_PHN_TRAFFIC]   = 2;
    s->indexes[SXM_PHN_TEAMS]     = 3;
    s->indexes[SXM_PHN_LEAGUES]   = 4;
    s->indexes[SXM_PHN_ICHANNEL]  = 0;
    s->indexes[SXM_PHN_ICATEGORY] = 1;

    LEAVE_DBF("");
}

/*******************************************************************************
 *
 * This function initializes cfile.
 *
 * \param[in]  s  Pointer to the Phonetics Service information.
 *
 * \retval  SXM_E_OK        Initialized successfully.
 * \retval  SXM_E_NOMEM     Memory could not be allocated to load the c-file.
 * \retval  SXM_E_PIPE      No cycle file.
 *
 ********************************************************************************/
static int phn_cfile_init(PhoneticsService *s)
{
    int rc = SXM_E_OK;
    SXMCFileValidationResult validationResult = SXM_CFILE_INVALID;

    ENTER_PKT("s: %p", s);

    s->cycle = sxm_cfile_open_validated(PHN_SERVICE_NAME,
                                        PHN_CFILE_NAME, sizeof(PhnCycle),
                                        (ptr*)&s->data, PHN_SERVICE_NAME,
                                        PHN_CFILE_SCHEMA_VERSION,
                                        &validationResult, &rc);
    if (NULL != service->cycle) {

        s->croot = &s->data->g;

        if (SXM_CFILE_PARTIALY_VALID == validationResult) {
            uint sectionIdx;

            for (sectionIdx = 0; sectionIdx < PHN_ACTIVE_TABLE_COUNT; ++sectionIdx) {
                if (sxm_cfile_check(s->croot, sectionIdx, FALSE) == 0) {
                    rc = sxm_cfile_clear_section(s->croot, sectionIdx);
                    if (SXM_E_OK == rc) {
                        WARN_PKT("Cleared CFile section[%u]", sectionIdx);
                    }
                    else {
                        ERROR_PKT("Failed to clear CFile section[%u] (%s)",
                                  sectionIdx, sxm_sdk_format_result(rc));
                        break;
                    }
                }
            }
        }
        else if (SXM_CFILE_FULLY_VALID != validationResult) {
            /* Set the error here to reset the whole file below */
            rc = SXM_E_PIPE;
        }

        while (SXM_E_OK != rc) {
            /* Need to reset the whole file */

            memset(s->data, 0, sizeof(PhnCycle));
            sxm_cfile_set_format(s->croot, PHN_SERVICE_NAME,
                                 PHN_CFILE_SCHEMA_VERSION);

            rc = sxm_cfile_add_section(s->croot,
                                       s->indexes[SXM_PHN_CURRENT_CHANNEL],
                                       CSIZE(PhoneticsTD, 1));
            if (SXM_E_OK != rc) {
                ERROR_PKT("Failed to add CFile section[%u]:CHANNEL (%s)",
                    s->indexes[SXM_PHN_CURRENT_CHANNEL], sxm_sdk_format_result(rc));
                break;
            }

            rc = sxm_cfile_add_section(s->croot,
                                       s->indexes[SXM_PHN_CURRENT_CATEGORY],
                                       CSIZE(PhoneticsTD, 1));
            if (SXM_E_OK != rc) {
                ERROR_PKT("Failed to add CFile section[%u]:CATEGORY (%s)",
                    s->indexes[SXM_PHN_CURRENT_CATEGORY], sxm_sdk_format_result(rc));
                break;
            }

            rc = sxm_cfile_add_section(s->croot,
                                       s->indexes[SXM_PHN_TRAFFIC],
                                       CSIZE(PhoneticsTD, 1));
            if (SXM_E_OK != rc) {
                ERROR_PKT("Failed to add CFile section[%u]:TRAFFIC (%s)",
                    s->indexes[SXM_PHN_TRAFFIC], sxm_sdk_format_result(rc));
                break;
            }

            rc = sxm_cfile_add_section(s->croot,
                                       s->indexes[SXM_PHN_TEAMS],
                                       CSIZE(PhoneticsTD, 1));
            if (SXM_E_OK != rc) {
                ERROR_PKT("Failed to add CFile section[%u]:TEAMS (%s)",
                    s->indexes[SXM_PHN_TEAMS], sxm_sdk_format_result(rc));
                break;
            }

            rc = sxm_cfile_add_section(s->croot,
                                       s->indexes[SXM_PHN_LEAGUES],
                                       CSIZE(PhoneticsTD, 1));
            if (SXM_E_OK != rc) {
                ERROR_PKT("Failed to add CFile section[%u]:LEAGUES (%s)",
                    s->indexes[SXM_PHN_LEAGUES], sxm_sdk_format_result(rc));
                break;
            }

            if (SXM_CFILE_NOT_INITIALIZED == validationResult) {
                DEBUG_PKT("Created CFile");
            }
            else {
                WARN_PKT("Reset CFile");
            }
        }

        /* Check if the file was corrupted */
        if ((SXM_E_OK == rc) && (SXM_CFILE_FULLY_VALID != validationResult)) {
            rc = sxm_cfile_secure_all(s->cycle, s->croot, NULL);
            if (SXM_E_OK == rc) {
                DEBUG_PKT("Saved CFile to correct corruption");
            }
            else {
                ERROR_PKT("Failed to save CFile (%s)", sxm_sdk_format_result(rc));
            }
        }

        if (SXM_E_OK != rc) {
            /* Cleanup */
            sxe_free(s->data);
            s->data = NULL;

            sxm_cfile_close(s->cycle, NULL);
            s->cycle = NULL;
        }
    }
    else {
        ERROR_PKT("Failed to load CFile (%s)", sxm_sdk_format_result(rc));
    }

    LEAVE_PKT("%s", sxm_sdk_format_result(rc));

    return rc;
}

/***************************************************************************//**
* This function performs an update of a Phonetics table.
*
* \note It copies the inactive table which has just been updated
* \note to the active table.
*
* \param[in] tid   Table ID
* \param[in] other inactive table index
* \param[in] version database version
*
* \retval SXM_E_OK if table updated successfully
* \retval SXM_E_INVAL if invalid label ID, data type or AU header
*
******************************************************************************/
static void sxm_phn_table_update(SXM_PHN_TABLES tid, uint version)
{
    int rc;
    uint index = service->indexes[tid];
#if (SXM_USE_WBMD != 0)
    // in WBMD mode, only update if version is synced with WBMD Version Table
    rc = sxm_phn_vcheck(tid, version);
    if (rc != SXM_E_OK)
    {
        // table versions are not synced
        DEBUG_PKT("Table update postponed, version not synced"
                  " (tid: %u, version: %u)", tid, version);
        return;
    }
#endif
    service->dbroot.version[index] = version;
    // commit the database table
    rc = sxm_phn_tfile_update();
    if (rc == SXM_E_OK)
    {
        service->version[index] = version;
        if (service->request_callback != NULL)
        {
            service->request_callback(tid, version);
        }
    }

    // all AUs have been applied, update complete
    service->updtbl[index].autrack = 0;

    return;
}

/*******************************************************************************
* This is the Service Message handler.
* This function runs once the message has come to via the service's monitor
* queue. Possible messages include:
*
* #PHN_VERSION_UPDATE - this indicates an updated WBMD version table
* is available.
*
* \param[in] msgType message type
* \param[in] msgSize message size
* \param[in] pData   Pointer to message data.
*
********************************************************************************/
void sxm_phn_msg_handler(uint msgType, uint msgSize, void *pData)
{
    UNUSED_VAR(msgSize);

    ENTER_PKT("msgType: %u, msgSize: %u, pData: %p", msgType, msgSize, pData);
    /* process message */
    switch (msgType) {
#if ((SXM_USE_WBMD != 0) || defined(SXM_EXT_LOGGING))
        // WBMD Version Table Update
        case PHN_VERSION_UPDATE:
        {
            update *pUpd;
            int tid;
            uint index;
            if (sxm_wbmd_ver_extract(&service->verTable) != SXM_E_OK)
            {
                service->verTable.valid = 0;
            }

            DEBUG_PKT("WBMD Version Table notification");
            for (tid = SXM_PHN_CURRENT_FIRST; tid <= SXM_PHN_CURRENT_LAST; tid++) {
            // WBMD Channel Table
                index = service->indexes[tid];
                pUpd = &service->updtbl[index];
                LOCK(service->table_mutex[index]);
                sxm_phn_table_update(tid, pUpd->tabver);
                UNLOCK(service->table_mutex[index]);
            }
        }
        break;
#endif
        // Individual Table Update
        case PHN_TABLE_UPDATE:
        {
            update **ppUpd;
            ppUpd = (update **)pData;
            if (ppUpd == NULL)
            {
                WARN_PKT("NULL data pointer has been got from queue");
            }
            else
            {
                uint index = service->indexes[((*ppUpd)->tid)];
                LOCK(service->table_mutex[index]);
                if (service->version[index] != (*ppUpd)->tabver)
                {
                    sxm_phn_table_update((*ppUpd)->tid, (*ppUpd)->tabver);
                }
                UNLOCK(service->table_mutex[index]);
                DEBUG_PKT("Phonetics Table update (TID: %u)", (*ppUpd)->tid);
            }
        }
        break;
        default:
        {
            DEBUG_API("Unknown message (%u)", msgType);
        }
        break;
    }

    LEAVE_PKT("");
    return;
}

/***************************************************************************//**
* This function checks the update table access unit (AU) for missing labels.
*
* \note It validates the AU by parsing through and checking that all update
* \note table entries have the required labels based on the table ID.
*
* \param[in] pkt a pointer to the bit buffer used to parse the AU
*
* \retval SXM_E_OK if AU check passed
* \retval SXM_E_FAULT if AU check found missing mandatory labels
* \retval SXM_E_PIPE if parsing error was encountered
* \retval SXM_E_INVAL if invalid label ID, data type or AU header
*
******************************************************************************/
static int sxm_phn_aucheck(SXMBitBuff *pkt)
{
    byte ctsize;
    char scode;
    int rc, i, j, k;
    SXM_PHN_TABLES tid;
    PhoneticsTD *tbld;

    // Initialize return value to 'OK'
    rc = SXM_E_OK;

    // skip the header
    SKIP(4 + 3);                        // PVN, CARID
    NEXT_TO(SXM_PHN_TABLES, tid, 10);   // TID
    SKIP(8);                            // TDVER
    if (FLAG())
    {
        SKIP(16 + 16);                  // TABVER, ENTCT
        NEXT_TO(byte, ctsize, 4);        // CTSIZE
        SKIP(ctsize + 1U);               // AUTOT
        SKIP(ctsize + 1U);               // AUCT
    }
    else
    {
        ERROR_PKT("Bitbuff parsing error. Mandatory TABVER presence flag equal 0");
        return SXM_E_INVAL;
    }

    // table definition
    tbld = (PhoneticsTD *)sxm_cfile_base_section(service->croot, service->indexes[tid]);

    // now check that all mandatory labels are present for this table
    do
    {
        for (k = 0; (k < tbld->lbno && rc == SXM_E_OK); k++)
        {
            // if the label is present, just skip over it
            if (FLAG())
            {

                switch (tbld->l[k].dtype)
                {
                case TDS_DATA_INT:

                    // integer
                    SKIP(tbld->l[k].lbsize);
                    break;

                case TDS_DATA_STRING:

                    // ISO
                    CSKIP();
                    break;

                case TDS_DATA_BAUDOT:

                    // BAUDOT
                    BSKIP(0);
                    break;

                case TDS_DATA_ARRAY:

                    // array of integers
                    NEXT_TO(int, i, tbld->l[k].lensize);
                    for (j = 0; j < i; j++)
                    {
                        SKIP(tbld->l[k].lbsize);
                    }
                    break;

                case TDS_DATA_SAMPA:

                    // SAMPA
                    do
                    {
                        scode = (char)sxm_bitbuff_read(pkt, 6);
                    } while (scode);
                    break;

                default:

                    // undefined data type
                    ERROR_PKT("label:%u undefined data type: %u",
                              tbld->l[k].lbid, tbld->l[k].dtype);
                    SKIP(tbld->l[k].lbsize);
                    rc = SXM_E_INVAL;
                    break;
                }
            }
            // this label is not present
            else
            {
                // 'league list' label must be present for TEAMS Table
                // 'type' label must be present for ICATEGORY Table
                if ((tbld->l[k].lbid == LGLIST && tid == SXM_PHN_TEAMS) ||
                    (tbld->l[k].lbid == TYPE && tid == SXM_PHN_ICATEGORY))
                {
                    ERROR_PKT("Mandatory label:%u missing for table ID: %d",
                             tbld->l[k].lbid, tid);
                    rc = SXM_E_FAULT;
                }
                else
                {
                    // check for mandatory labels for all tables
                    switch(tbld->l[k].lbid)
                    {
                    case ID:
                    case EVER:
                    case PHON0:
                    case LANG0:
                        ERROR_PKT("Mandatory label:%u missing for table ID: %d",
                                  tbld->l[k].lbid, tid);
                        rc = SXM_E_FAULT;
                        break;

                    default:
                        break;
                    }
                }
            }
        }

        // check for parsing errors
        if (0 != pkt->err)
        {
            ERROR_PKT("Bitbuff parsing error (pkt->err: %u)", pkt->err);
            rc = SXM_E_ERROR;
            break;
        }

    } while (pkt->b + 1 < pkt->e && rc == SXM_E_OK);

    return rc;
}

/*******************************************************************************
*
* Function    : sxm_phn_scode
*
* Description : Private function to convert sampa string to scodes
*
* Parameters  :
*          1  : char *sampa = SAMPA encoded string
*          2  : byte *buff = scodes result buffer
*
* Return      : scode count
*
********************************************************************************/
uint sxm_phn_scode(char *sampa, byte *buff)
{
    char *t;
    uint i;
    byte *b = buff;

    size_t s = sizeof(common) / sizeof(*common);
    size_t len;

    t = strtok(sampa, " ");
    while (t) {
        for (i = 0; i < s; i++) {

            if (strcmp(t, common[i]) == 0) {
                *buff++ = (byte)(i + OFFSET);
                *buff = scodes[' '];
                break;
            }
        }

        if (i == s) {
            len = strlen(t);
            for (i = 0; i < len; i++, t++) {
                if (((*t) == 'j') && ((*(t + 1)) == '\\')) {
                    *buff++ = 0x16;
                    t++;
                } else {
                    *buff++ = scodes[(uint) *t];
                }
            }
            *buff = scodes[' '];
        }

        if ((t = strtok(NULL, " ")) != NULL)
            buff++;
    }

    *buff = 0x00; // terminator

    return (uint)(buff - b);
}

/*******************************************************************************
*
* Function    :  sxm_phn_table_definition
*
* Description :  Private function to commit PHN table definitions
*
* Parameters  :
*          1  :  tid = Phonetics Table Definition Table ID
*          2  :  version = table definition version
*
* Return      :  SXM_E_OK for success
*             :  SXM_E_INVAL for invalid table ID
*             :  SXM_E_FAULT for failure
*
* Note: The table definition specified by _tid_ is committed to NVM by means of
* the cycle file, the section values in the cycle file are updated in the root
* block for the appropriate table definition, and the root block is then written
* to NVM.
*
********************************************************************************/
static int sxm_phn_table_definition(SXM_PHN_TABLES tid, byte version) {

    int rc;
    uint index = service->indexes[tid];
    PhoneticsTD *tbld =
        (PhoneticsTD *) sxm_cfile_base_section(service->croot, index);

    tbld->tdver = version;
    tbld->valid = 1;

    /* Secure table definition */
    rc = sxm_cfile_secure(service->cycle, service->croot, index, NULL);
    if (rc == service->croot->sections[index].length) {
        /* Commit */
        rc = sxm_cfile_commit(service->cycle, service->croot, NULL);
        if (rc <= 0) {
            ERROR_DBF("Commit Table definition failed (tid: %u)", tid);
            rc = SXM_E_ERROR;
        }
        else {
            rc = SXM_E_OK;
        }
    }
    else {
        ERROR_DBF("Securing Table definition failed (tid: %u)", tid);
        rc = SXM_E_ERROR;
    }

    return rc;
}

/***********************************************************************
*                                                                      *
*            Collection Layer                                          *
*            ================                                          *
*                                                                      *
************************************************************************/

void sxm_phn_complete_au(byte *buff, int pl, ptr dsuser)
{
    SXMBitBuff apkt, bpkt, *pkt;
    uint pvn, carid;
    uint i, j, k, n, match, index;
    int rc;

    ushort id, ver;
    SXM_PHN_TABLES tid;
    byte tdver, extcnt;
    byte lbid;
    byte ctsize;
    char integer[8];
    SXM_PHN_ICATEGORY_TYPES type = SXM_PHN_ICAT_TYPE_CATEGORY;

    BOOL pass = FALSE;

    PhoneticsTD *tbld;
    PhoneticsTable *tbl;

    UNUSED_VAR(dsuser);

#ifdef SXM_DEBUG_PKT_METRICS
    // Update statistics
    phonetics_packets++;
    phonetics_bytes += (uint)pl;
#endif //#ifdef SXM_DEBUG_PKT_METRICS

    // setup two bitbuffs instances
    pkt = &apkt;
    sxm_bitbuff_setup(pkt, buff, (uint)(pl - 4));
    pkt = &bpkt;
    sxm_bitbuff_setup(pkt, buff, (uint)(pl - 4));

    DEBUG_PKT("======================="
              " PHN AU PROCESSING (%d bytes) "
              "========================", pl);

    do {

        uint crc;

        // CRC-Check the AU before processing it
        if (sxm_crc32_check(buff, (uint)pl, &crc) == 0)
        {
            WARN_PKT("CRC check failed. AU CRC: 0x%X", crc);
            break;
        }

        /* Parse the common AU header */
        NEXT(pvn, 4);
        NEXT(carid, 3);
        NEXT_TO(SXM_PHN_TABLES, tid, SXM_PHONETICS_TID_BITLEN);
        NEXT_TO(byte, tdver, 8);

        if (0 != pkt->err)
        {
            ERROR_PKT("Failed to read AU Header (pkt->err: %u)", pkt->err);
            break;
        }

        if (pvn != PHN_PVN)
        {
            ERROR_PKT("Unsupported protocol version (%u != %u)", pvn, PHN_PVN);
            break;
        }

        DEBUG_PKT("CARID: %u, TID: %u, TDVER: %u", carid, tid, tdver);

        switch (carid) {

        /* Table definition carousel */
        case TABDEF_CAR:

            // by table ID
            switch (tid) {
            case SXM_PHN_CURRENT_CHANNEL:
            case SXM_PHN_CURRENT_CATEGORY:
            case SXM_PHN_TRAFFIC:
            case SXM_PHN_TEAMS:
            case SXM_PHN_LEAGUES:
                index = service->indexes[tid];
                /* Get appropriate Table definition data */
                tbld = (PhoneticsTD *)sxm_cfile_base_section(service->croot, index);

                /* Busy check */
                if (service->updtbl[index].autrack)
                {
                    DEBUG_PKT("Ignoring new Table Definition, Table %u is being updated",
                              tid);
                    break;
                }

#ifndef SXM_EXT_LOGGING
                /* Process new table definition if none, or versions don't match */
                if ((tbld->valid != 0) && (tbld->tdver == tdver))
                {
                    DEBUG_PKT("Ignoring saved Table %u Definition version %u", tid, tdver);
                }
                else
#endif
                {
                    /* Skip TTIME and DEFRFU */
                    SKIP(12);
                    SKIP(4);

                    /* Read number of labels */
                    NEXT_TO(byte, tbld->lbno, 6);
                    if (0 != pkt->err)
                    {
                        ERROR_PKT("Failed to read LBNO (pkt->err: %u)", pkt->err);
                        break;
                    }

                    tbld->lbno++;
                    DEBUG_PKT("Number of labels: %u", tbld->lbno);

                    /* Read labels */
                    for (i = 0; i < tbld->lbno; i++)
                    {
                        NEXT_TO(byte, lbid, 8);

                        /* If this label is constant,
                           we're done, since all variable
                           labels are listed in the table
                           definition before any constant
                           labels, and we only care about
                           the variable labels */
                        if (!(FLAG()))
                        {
                            break;
                        }

                        tbld->l[i].lbid = lbid;
                        tbld->l[i].lbtype = TDS_LABEL_VARIABLE;
                        DEBUG_PKT("Label ID (lbid: %d)", tbld->l[i].lbid);
                        NEXT_TO(TDS_DATA_TYPE, tbld->l[i].dtype, 3);
                        DEBUG_PKT("Data type (dtype: %d)", tbld->l[i].dtype);
                        NEXT_TO_ADD(ushort, tbld->l[i].lbsize, 12, 1);
                        DEBUG_PKT("Label size (lbsize: %d)", tbld->l[i].lbsize);

                        if (tbld->l[i].dtype == TDS_DATA_ARRAY)
                        {
                            NEXT_TO_ADD(byte, tbld->l[i].lensize, 4, 1);
                            DEBUG_PKT("Array size (lensize: %d)",
                                tbld->l[i].lensize);
                            NEXT_TO_ADD(ushort, tbld->l[i].arraymax, tbld->l[i].lensize, 1);
                            DEBUG_PKT("Array max size (arraymax: %d)", tbld->l[i].arraymax);
                            tbld->l[i].valid = 1;
                        }

                        /* Ignoring any extra attributes */
                        if (FLAG()) {
                            NEXT_TO(byte, extcnt, 8);
                            DEBUG_PKT("extcnt (extcnt: %d)", extcnt);
                            for (k = 0; k <= extcnt; k++)
                                SKIP(8);
                        }

                        /* Save index */
                        tbld->idx[lbid] = (byte)i;
                    }

                    if (0 != pkt->err)
                    {
                        ERROR_PKT("Failed to read labels (tid: %u, tdver: %u, pkt->err: %u)",
                                  tid, tdver, pkt->err);
                        break;
                    }

                    /* Update the new table definition */
                    rc = sxm_phn_table_definition(tid, tdver);
                    if (rc == SXM_E_OK)
                    {
                        SXM_PHONETICS_LOG_DEFINITION_DATA_COMPLETE(tid, tdver);
                    }
                    else
                    {
                        ERROR_PKT("Table %u definition version %u update failed (%s)",
                                  tid, tdver, sxm_sdk_format_result(rc));
                    }
                }
                break;

            default:
                DEBUG_PKT("Ignoring TID %u", tid);
                break;
            }
            break;

        /* Update table carousels */
        case UPDATE_CAR1:
        case UPDATE_CAR2:

            // by table ID
            switch (tid)
            {
            // CAR1: Tables 0, 1, 2, 5, 6
            case SXM_PHN_CURRENT_CHANNEL:
            case SXM_PHN_CURRENT_CATEGORY:
            case SXM_PHN_TRAFFIC:

                if (carid != UPDATE_CAR1) {
                    ERROR_PKT("Inappropriate TID %u for CARID %u", tid, carid);
                    break;
                } else {
                    pass = TRUE;    // fall through
                }

            // CAR2: Tables 3,4
            case SXM_PHN_TEAMS:
            case SXM_PHN_LEAGUES:
                if ((pass == FALSE) && (carid != UPDATE_CAR2) ) {
                    ERROR_PKT("Inappropriate TID %u for CARID %u", tid, carid);
                    break;
                }
                index = service->indexes[tid];

                // table definition
                tbld = (PhoneticsTD *)sxm_cfile_base_section(service->croot, index);

                if (!(FLAG()))
                {
                    ERROR_PKT("Extended fields are missing (tid: %u, tdver: %u)", tid, tdver);
                    break;
                }

                NEXT_TO(ushort, ver, 16);
                if (0 != pkt->err)
                {
                    ERROR_PKT("Failed to read table version (tid: %d, tdver: %u, pkt->err: %u)",
                              tid, tdver, pkt->err);
                    break;
                }

                DEBUG_PKT("Table version: %u", ver);

                // process the update table
                if (tbld->valid == 0)
                {
                    DEBUG_PKT("No valid Table %u definition available", tid);
                    break;
                }

                if (tdver != tbld->tdver)
                {
                    WARN_PKT("Table Definition Version (%u) != "
                             "Table Entry Definition Version (%u), tid: %u, tabver: %u",
                             tbld->tdver, tdver, tid, ver);
                    break;
                }

#ifndef SXM_EXT_LOGGING
                if (service->version[index] == ver)
                {
                    DEBUG_PKT("Update for Table %u, version %u, matches stored version %u",
                              tid, ver, service->version[index]);
                    break;
                }
#endif
                // parse the rest of the payload
                NEXT(service->updtbl[index].entct, 16);
                service->updtbl[index].entct++;
                DEBUG_PKT("Entry count: %u", service->updtbl[index].entct);
                NEXT_TO(byte, ctsize, 4);
                NEXT_TO(uint, service->updtbl[index].autot, ctsize + 1U);
                service->updtbl[index].autot++;
                DEBUG_PKT("AU total count: %u", service->updtbl[index].autot);
                NEXT_TO(ushort, service->updtbl[index].auct, ctsize + 1U);
                DEBUG_PKT("AU sequence number: %u", service->updtbl[index].auct);
                service->updtbl[index].aumask = (uint)((1 << (service->updtbl[index].autot)) - 1);
                DEBUG_PKT("AU mask: 0x%x", service->updtbl[index].aumask);

                if (0 != pkt->err)
                {
                    ERROR_PKT("Failed to read Table AU header (tid: %u, tdver: %u, tabver: %u,"
                              " pkt->err: %u)", tid, tdver, ver, pkt->err);
                    break;
                }

                if (service->updtbl[index].auct >= service->updtbl[index].autot)
                {
                    ERROR_PKT("auct (%u) >= autot (%u) "
                              "(tid: %u, tdver: %u, tabver: %u)",
                              service->updtbl[index].auct,
                              service->updtbl[index].autot,
                              tid, tdver, ver);
                    break;
                }

                rc = sxm_phn_aucheck(&apkt);
                if (rc != SXM_E_OK)
                {
                    ERROR_PKT("AU check failed (%s) (tid: %u, tdver: %u, tabver: %u)",
                              sxm_sdk_format_result(rc), tid, tdver, ver);
                }
                else
                {
                    SXM_PHONETICS_LOG_UPDATE_AU(carid, service->updtbl[index].auct,
                                                service->updtbl[index].autot, tid);
                    service->updtbl[index].tabver = ver;
                    // update this table
                    service->updtbl[index].tid = tid;
                    DEBUG_PKT("Table update (tid: %u, version: %u)",
                              tid, service->updtbl[index].tabver);
#ifndef SXM_EXT_LOGGING
                    // skip this AU if already processed
                    if (ISBITSET(service->updtbl[index].autrack, service->updtbl[index].auct))
                    {
                        DEBUG_PKT("Skipping AU %d for table %u, already processed",
                                  service->updtbl[index].auct, tid);
                        break;
                    }
#endif
                    DEBUG_PKT("Processing AU %u for Table %u, version %u to stored version %u",
                              service->updtbl[index].auct, tid, service->updtbl[index].tabver,
                              service->version[index]);

                    // parse all the entries in this AU
                    do
                    {
                        // labels are broadcast in table definition order
                        for (k = 0; k < tbld->lbno && rc == SXM_E_OK; k++)
                        {
                            // start with NULL string for this label
                            memset(service->updtbl[index].f[k], '\0', sizeof(service->updtbl[index].f[k]));

                            // if the label is present
                            if (FLAG())
                            {
                                DEBUG_PKT("Label %u present, has maximum %u symbols",
                                          tbld->l[k].lbid, tbld->l[k].lbsize);

                                switch (tbld->l[k].dtype)
                                {
                                case TDS_DATA_INT:
                                    {
                                        // integer
                                        uint value;
                                        NEXT_TDS(&value, sizeof(value), 1, &tbld->l[k]);
                                        sxm_snprintf(service->updtbl[index].f[k], sizeof(service->updtbl[index].f[k]),
                                            "%u", value);
                                        DEBUG_PKT("Label:%d, INTEGER string: %s",
                                            tbld->l[k].lbid, service->updtbl[index].f[k]);
                                    }
                                    break;

                                case TDS_DATA_STRING:

                                    // ignoring, ISO not supported
                                    CSKIP();
                                    DEBUG_PKT("Skipping label %d, unsupported data type:%d for tid:%u",
                                        tbld->l[k].lbid, tbld->l[k].dtype, tid);
                                    break;

                                case TDS_DATA_BAUDOT:

                                    // ignoring, BAUDOT not supported
                                    BSKIP(0);
                                    DEBUG_PKT("Skipping label %d, unsupported data type:%d for tid:%u",
                                        tbld->l[k].lbid, tbld->l[k].dtype, tid);
                                    break;

                                case TDS_DATA_ARRAY:
                                    {
                                        // could be 'malloc' using tbld->l[k].arraymax
                                        byte value[8];
                                        UINT32 count;
                                        char *fmt;

                                        // array of integers
                                        if ((rc = NEXT_TDS_ARRAY(value, sizeof(value[0]),
                                                ARRAY_SIZE(value), &tbld->l[k], &count)) != SXM_E_OK)
                                        {
                                            ERROR_PKT("Invalid Array (Label ID: %u, "
                                                      "tid: %u, tdver: %u, tabver: %u)",
                                                      tbld->l[k].lbid, tid, tdver, ver);
                                        }
                                        else
                                        {
                                            for (j = 0; j < count; j++)
                                            {
                                                fmt = (j+1 < count) ? "%02u," : "%02u";
                                                sxm_snprintf(integer, sizeof(integer), fmt, value[j]);
                                                strncat(service->updtbl[index].f[k], integer,
                                                    sizeof(service->updtbl[index].f[k]) - 1 - strlen(service->updtbl[index].f[k]));
                                            }
                                            DEBUG_PKT("Label:%d, INTEGER array: %s",
                                                tbld->l[k].lbid, service->updtbl[index].f[k]);
                                        }
                                    }
                                    break;

                                case TDS_DATA_SAMPA:

                                    // scodes
                                    NEXT_TDS(service->updtbl[index].f[k], sizeof(char),
                                        sizeof(service->updtbl[index].f[0]), &tbld->l[k]);
                                    DEBUG_PKT("Label:%d, SAMPA string: %s",
                                        tbld->l[k].lbid, service->updtbl[index].f[k]);
                                    break;

                                default:
                                    WARN_PKT("Undefined data type: %u for "
                                        "Label ID: %u, tid: %u, tdver: %u, tabver: %u",
                                        tbld->l[k].dtype, tbld->l[k].lbid, tid, tdver, ver);

                                    SKIP(tbld->l[k].lbsize);
                                    break;
                                }
                            }
                            else
                            {
                                // label is not present in this update table
                                DEBUG_PKT("Label %u NOT present, has maximum of %u symbols",
                                          tbld->l[k].lbid, tbld->l[k].lbsize);
                            }
                        }

                        if (rc != SXM_E_OK)
                        {
                             service->updtbl[index].entct = 0;
                             break;
                        }

                        for (k = 0; k < tbld->lbno; k++)
                        {
                            lbid = tbld->l[k].lbid;
                            if (lbid > LANG0)
                            {
                                byte lang = (byte)atoi(service->updtbl[index].f[tbld->idx[lbid]]);
                                if (lang > PHN_LANG_MAX_ID)
                                {
                                    memset(service->updtbl[index].f[tbld->idx[lbid]], '\0', sizeof(service->updtbl[index].f[lbid]));
                                    memset(service->updtbl[index].f[tbld->idx[lbid - LANG_MAX]], '\0', sizeof(service->updtbl[index].f[tbld->idx[lbid - LANG_MAX]]));
                                    DEBUG_PKT("Other language %u out of range"
                                        " (tid: %u, tdver: %u, tabver: %u, lbid: %u)",
                                        lang, tid, tdver, ver, lbid);
                                }
                            }
                        }

                        // now update the entry (if needed)
                        switch (tid)
                        {
                        case SXM_PHN_CURRENT_CHANNEL:
                        case SXM_PHN_CURRENT_CATEGORY:
                        case SXM_PHN_TRAFFIC:
                        case SXM_PHN_TEAMS:
                        case SXM_PHN_LEAGUES:
                            {
                                byte lng;
                                tbl = service->table[index];
                                id = (ushort)atoi(service->updtbl[index].f[tbld->idx[ID]]);
                                if ((tid == SXM_PHN_CURRENT_CHANNEL && !IS_IN_RANGE(id, 1, idsMax[tid])) ||
                                        (id > idsMax[tid]))
                                {
                                    service->updtbl[index].entct--;
                                    WARN_PKT("ID %u ignored (out of range) (tid: %u, tdver: %u, tabver: %u)",
                                        id, tid, tdver, ver);
                                    break;
                                }
                                ver = (ushort)atoi(service->updtbl[index].f[tbld->idx[EVER]]);
                                if (ver > PHN_EVER_MAX)
                                {
                                    service->updtbl[index].entct--;
                                    WARN_PKT("EVER %u ignored (out of range) (tid: %u, tdver: %u, tabver: %u)",
                                        ver, tid, tdver, ver);
                                    break;
                                }
                                lng = (byte)atoi(service->updtbl[index].f[tbld->idx[LANG0]]);
                                if(lng > PHN_LANG_MAX_ID)
                                {
                                    service->updtbl[index].entct--;
                                    WARN_PKT("Primary language %d out of range"
                                              " (tid: %u, tdver: %u, tabver: %u)",
                                              lng, tid, tdver, ver);
                                    break;
                                }
                                if (tid == SXM_PHN_ICATEGORY) {
                                    type = (SXM_PHN_ICATEGORY_TYPES)atoi(service->updtbl[index].f[tbld->idx[TYPE]]);
                                }

                                // look for a match
                                for (j = match = 0; j < caps[index]; j++)
                                {
                                    if ((tbl[j].id == id) && (tid == SXM_PHN_TEAMS ?
                                        (strcmp(tbl[j].lgl,
                                        service->updtbl[index].f[LGLIST]) == 0) : 1) && (tid == SXM_PHN_ICATEGORY ?
                                        tbl[j].type == type : 1) 
                                        && (tbl[j].ver != ver) )
                                    {
                                        DEBUG_PKT("table:%u, ID:%d updated from VER:%d to VER:%d",
                                            tid, id, tbl[j].ver, ver);
                                        memset(&tbl[j].scode, 0, sizeof(tbl[j].scode));

                                        // unequal entry versions, so update
                                        for (k = 1, tbl[j].fields = 0; k < tbld->lbno; k++)
                                        {
                                            int idx = -1;
                                            char *l = service->dbroot.Labels[index][tbld->l[k].lbid].l;
                                            char *brk = strpbrk(l, "01234567");
                                            DEBUG_PKT("label:%s:%s", l, service->updtbl[index].f[k]);

                                            if (brk != NULL)
                                                idx = atoi(brk);

                                            if (!strncmp("PHON", l, sizeof("PHON") - 1) && IS_IN_RANGE(idx, 0, (LANG_MAX - 1)))
                                            {
                                                if ((n = sxm_phn_scode(service->updtbl[index].f[k],
                                                    tbl[j].scode[idx])) != 0)
                                                    tbl[j].fields++;

                                                for (i = 0; i <= n; i++)
                                                {
                                                    DEBUG_PKT("scode:%d:%0x", i, tbl[j].scode[idx][i]);
                                                }
                                            }
                                            else if (!strncmp("LANG", l, sizeof("LANG") - 1) && IS_IN_RANGE(idx, 0, (LANG_MAX - 1)))
                                            {
                                                tbl[j].lang[idx] = (byte)atoi(service->updtbl[index].f[k]);
                                                DEBUG_PKT("lang%d:%d", idx, tbl[j].lang[idx]);
                                            }
                                            else if (!strncmp("LGLIST", l, sizeof("LGLIST") - 1))
                                            {
                                                DEBUG_PKT("lglist%s:", tbl[j].lgl);
                                            }
                                            else if (!strncmp("TYPE", l, sizeof("TYPE") - 1))
                                            {
                                                tbl[j].type = (SXM_PHN_ICATEGORY_TYPES)atoi(service->updtbl[index].f[k]);
                                                DEBUG_PKT("type%d:", tbl[j].type);
                                            }
                                        }

                                        // entry version
                                        tbl[j].ver = ver;

                                        // match
                                        match = 1;

                                        break;

                                    }
                                    else if ((tbl[j].id == id) && (tid == SXM_PHN_TEAMS ?
                                        (strcmp(tbl[j].lgl,
                                        service->updtbl[index].f[LGLIST]) == 0) : 1) && (tid == SXM_PHN_ICATEGORY ?
                                        tbl[j].type == type : 1) 
                                        && (tbl[j].ver == ver) )
                                    {
                                        // equal entry versions, so no need to replace
                                        DEBUG_PKT("tid: %u, ID: %d unmodified from VER: %d to VER: %d",
                                                  tid, id, tbl[j].ver, ver);
                                        match = 1;
                                        break;
                                    }
                                    else
                                    {
                                        // continue searching
                                        continue;
                                    }
                                }

                                // if no match, must be an add
                                if (!match)
                                {
                                    for (j = 0; j < caps[index]; j++)
                                    {
                                        // if zero fields, it's an empty entry
                                        if (tbl[j].fields == 0)
                                        {
                                            tbl[j].id = id;

                                            for (k = 1, tbl[j].fields = 0; k < tbld->lbno; k++)
                                            {
                                                int idx = -1;
                                                char *l = service->dbroot.Labels[index][tbld->l[k].lbid].l;
                                                char *brk = strpbrk(l, "01234567");
                                                DEBUG_PKT("label:%s:%s", l, service->updtbl[index].f[k]);

                                                if (brk != NULL)
                                                    idx = atoi(brk);

                                                if (!strncmp("PHON", l, sizeof("PHON") - 1) && IS_IN_RANGE(idx, 0, (LANG_MAX - 1)))
                                                {
                                                    if ((n = sxm_phn_scode(service->updtbl[index].f[k],
                                                        tbl[j].scode[idx])) != 0)
                                                        tbl[j].fields++;

                                                    for (i = 0; i <= n; i++)
                                                    {
                                                        DEBUG_PKT("scode:%d:%0x", i, tbl[j].scode[idx][i]);
                                                    }
                                                }
                                                else if (!strncmp("LANG", l, sizeof("LANG") - 1) && IS_IN_RANGE(idx, 0, (LANG_MAX - 1)))
                                                {
                                                    tbl[j].lang[idx] = (byte)atoi(service->updtbl[index].f[k]);
                                                    DEBUG_PKT("lang%d:%d", idx, tbl[j].lang[idx]);
                                                }
                                                else if (!strncmp("LGLIST", l, sizeof("LGLIST") - 1))
                                                {
                                                    strncat(tbl[j].lgl, service->updtbl[index].f[k], sizeof(tbl[j].lgl) - 1 - strlen(tbl[j].lgl));
                                                    DEBUG_PKT("lglist%s:", tbl[j].lgl);
                                                }
                                                else if (!strncmp("TYPE", l, sizeof("TYPE") - 1))
                                                {
                                                    tbl[j].type = (SXM_PHN_ICATEGORY_TYPES)atoi(service->updtbl[index].f[k]);
                                                    DEBUG_PKT("type%d:", tbl[j].type);
                                                }
                                            }

                                            // entry version
                                            tbl[j].ver = ver;
                                            DEBUG_PKT("tid: %u, ID: %d added VER: %d",
                                                      tid, id, ver);
                                            break;
                                        }
                                    }
                                }

                            }
                            break;

                        case SXM_PHN_TABLE_COUNT:
                        default:
                            break;
                        }
                    } while (pkt->b + 1 < pkt->e);

                    // set this AU processed
                    BITSET(service->updtbl[index].autrack, service->updtbl[index].auct);

                    // check if update needs to be done
                    if (((service->updtbl[index].autrack & service->updtbl[index].aumask)
                        == service->updtbl[index].aumask) && service->updtbl[index].entct != 0)
                    {
                        update *pUpd = &service->updtbl[index];
                        SXM_PHONETICS_LOG_UPDATE_DATA_COMPLETE(carid, tid, tdver, ver);

                        // queue update table request
                        rc= sxm_phn_lli_send(&pUpd, sizeof(pUpd), PHN_TABLE_UPDATE);
                        if (rc == SXM_E_OK)
                        {
                            DEBUG_PKT("Queued update request for table %u, 0x%x AU's"
                                      " out of 0x%x AUs applied", tid, service->updtbl[index].autrack,
                                      service->updtbl[index].aumask);
                        }
                        else
                        {
                            // all AUs have been applied
                            service->updtbl[index].autrack = 0;
                            ERROR_PKT("Queueing of update request for table %u failed (%s)",
                                      tid, sxm_sdk_format_result(rc));
                        }
                    }
                }
                break;

            default:
                DEBUG_PKT("Ignoring Table ID %u", tid);
                break;
            }

            break;

        default:

            WARN_PKT("Ignoring carousel ID %u", carid);
            break;
        }
        SXM_PHONETICS_LOG_AU_PACKET(carid, pl);
        break;

    } while (0);

    return;
}

/***********************************************************************
*                                                                      *
*            Protocol Level                                            *
*            ==============                                            *
*                                                                      *
************************************************************************/

/*******************************************************************************
*
* Function    :  sxm_phn_protocol_start
*
* Description :  function is called to start the PHN protocol
*
* Parameters  :
*          1  :  ims = pointer to the PHN Service Object
*
* Returns     :  SXM_E_NO_DB if transaction file is missing
*             :  SXM_E_BAD_DB if transaction file is corrupt
*             :  SXM_E_PIPE if unable to open/create cycle file
*             :  SXM_E_THREAD if unable to create the service thread
*
********************************************************************************/
int sxm_phn_protocol_start(PhoneticsService *phn) {
    int rc;

    service = phn;

    ENTER_PKT("(phn: %p)", phn);

    rc = sxm_phn_tfile_open();
    if (rc == SXM_E_OK)
    {
        phn_service_init(service);
        rc = phn_cfile_init(service);
        if (rc != SXM_E_OK)
        {
            sxm_phn_tfile_close();
            ERROR_PKT("Failed to init CFile (%s)", sxm_sdk_format_result(rc));
        }
    }

    LEAVE_PKT("%s", sxm_sdk_format_result(rc));
    return rc;
}

/*******************************************************************************
*
* Function    :  sxm_phn_protocol_stop
*
* Description :  function is called to stop the PHN protocol
*
* Parameters  :  NONE
*
* Returns     :  NONE
*
********************************************************************************/
void sxm_phn_protocol_stop(void) {

    ENTER_PKT("");

    // cycle file
    if (service->cycle != NULL) {
        sxm_cfile_close(service->cycle, NULL);
        service->cycle = NULL;
        sxe_free(service->data);
    }

    // transaction file
    sxm_phn_tfile_close();

    LEAVE_PKT("");

    service = NULL;
}
