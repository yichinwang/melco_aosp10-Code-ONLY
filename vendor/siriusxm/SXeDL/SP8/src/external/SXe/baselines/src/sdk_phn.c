/************************************************************************
*                                                                       *
*            Create the PHN Baseline File                               *
*            ============================                               *
*                                                                       *
*              Copyright 2013 Sirius XM Radio, Inc.                     *
*                 All Rights Reserved.                                  *
*     Licensed Materials - Property of Sirius XM Radio, Inc.            *
*                                                                       *
*    Create and dump PHN almost-tfile                                   *
*                                                                       *
************************************************************************/

#define DEBUG_TAG "phonetics"

#include <ctype.h>
#include "sdkfiles.h"

/** NB: TO BE SURE THAT ALL INTERNAL DATA STRUCTURES AND MACROSES ARE THE SAME **/
#define SDKFILES_BUILDER
#include <phonetics/sxm_phonetics_internal.h>
#undef SDKFILES_BUILDER

#define PHN_PSV_LINE_SIZE_MAX           1024
#define PHN_PSV_FILENAME_LEN            12
#define PHN_PSV_FILENAME_INT_VAL_LEN    3
#define PHN_PSV_FILENAME_TID_PREFIX     'T'
#define PHN_PSV_FILENAME_VER_PREFIX     'V'
#define PHN_PSV_FILENAME_TID_VAL_MAX    255
#define PHN_PSV_FILENAME_VER_VAL_MAX    999

/* 7-bit ASCII to scode */
#ifndef _WIN32
const byte scodes[128] = { /*[0 ... 127]=0xff,
                           ['\0']=0x00,*/[' ']=0x01, ['.']=0x02, ['"']=0x03, ['%']=0x04, ['~']=0x05, ['2'
                           ]=0x06, ['3']=0x07, ['4']=0x08, ['9']=0x09, ['@']=0x0a, ['{']=0x0b, ['a'
                           ]=0x0c, ['b']=0x0d, ['d']=0x0e, ['e']=0x0f, ['f']=0x10, ['g']=0x11, ['h'
                           ]=0x12, ['?']=0x13, ['i']=0x14, ['j']=0x15, ['\\']=0x16, ['k']=0x17, ['l'
                           ]=0x18, ['m']=0x19, ['n']=0x1a, ['o']=0x1b, ['p']=0x1c, ['r']=0x1d, ['s'
                           ]=0x1e, ['t']=0x1f, ['u']=0x20, ['v']=0x21, ['w']=0x22, ['x']=0x23, ['y'
                           ]=0x24, ['z']=0x25, ['A']=0x26, ['B']=0x27, ['D']=0x28, ['E']=0x29, ['G'
                           ]=0x2a, ['H']=0x2b, ['I']=0x2c, ['J']=0x2d, ['Y']=0x2e, ['N']=0x2f, ['O'
                           ]=0x30, ['R']=0x31, ['S']=0x32, ['T']=0x33, ['U']=0x34, ['V']=0x35, ['Z'
                           ]=0x36, ['`']=0x38, };

/* 7-bit ASCII to scode lookup table */
#else
const byte scodes[128] = {
    /*00*/ 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00,
    /*08*/ 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00,
    /*10*/ 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00,
    /*18*/ 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00,
    /*20*/ 0x01, 0x00, 0x03, 0x00, 0x00, 0x04, 0x00, 0x00,
    /*28*/ 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x02, 0x00,
    /*30*/ 0x00, 0x00, 0x06, 0x07, 0x08, 0x00, 0x00, 0x00,
    /*38*/ 0x00, 0x09, 0x00, 0x00, 0x00, 0x00, 0x00, 0x13,
    /*40*/ 0x0a, 0x26, 0x27, 0x00, 0x28, 0x29, 0x00, 0x2a,
    /*48*/ 0x2b, 0x2c, 0x2d, 0x00, 0x00, 0x00, 0x2f, 0x30,
    /*50*/ 0x00, 0x00, 0x31, 0x32, 0x33, 0x34, 0x35, 0x00,
    /*58*/ 0x00, 0x2e, 0x36, 0x00, 0x16, 0x00, 0x00, 0x00,
    /*60*/ 0x38, 0x0c, 0x0d, 0x00, 0x0e, 0x0f, 0x10, 0x11,
    /*68*/ 0x12, 0x14, 0x15, 0x17, 0x18, 0x19, 0x1a, 0x1b,
    /*70*/ 0x1c, 0x00, 0x1d, 0x1e, 0x1f, 0x20, 0x21, 0x22,
    /*78*/ 0x23, 0x24, 0x25, 0x0b, 0x00, 0x00, 0x05, 0x00,
};
#endif

/* Common SAMPA strings coding sequences */
#define OFFSET 0x39
const char* const common[] = { "D@", " \"", "\"sports",
    "hVn.drEd", "re.di.o", "sl.ri.@s", "Eks.\"Em" };

typedef struct
{
    PhoneticsTable table;
    const char *scode[8];
    const char *lgl;
} PhnTableRow;

#ifdef SDKFILES_STANDALONE_BUILD

SXMTQL_TABLES()
    SXMTQL_TABLE(channels)
    SXMTQL_COLUMN(sid, INT, PhnTableRow, table.id)
    SXMTQL_COLUMN(ver, INT, PhnTableRow, table.ver)
    SXMTQL_COLUMN(lang0, INT, PhnTableRow, table.lang[0])
    SXMTQL_COLUMN(phon0, STR, PhnTableRow, scode[0])
    SXMTQL_COLUMN(lang1, INT, PhnTableRow, table.lang[1])
    SXMTQL_COLUMN(phon1, STR, PhnTableRow, scode[1])
    SXMTQL_COLUMN(lang2, INT, PhnTableRow, table.lang[2])
    SXMTQL_COLUMN(phon2, STR, PhnTableRow, scode[2])
    SXMTQL_COLUMN(lang3, INT, PhnTableRow, table.lang[3])
    SXMTQL_COLUMN(phon3, STR, PhnTableRow, scode[3])
    SXMTQL_COLUMN(lang4, INT, PhnTableRow, table.lang[4])
    SXMTQL_COLUMN(phon4, STR, PhnTableRow, scode[4])
    SXMTQL_COLUMN(lang5, INT, PhnTableRow, table.lang[5])
    SXMTQL_COLUMN(phon5, STR, PhnTableRow, scode[5])
    SXMTQL_COLUMN(lang6, INT, PhnTableRow, table.lang[6])
    SXMTQL_COLUMN(phon6, STR, PhnTableRow, scode[6])
    SXMTQL_COLUMN(lang7, INT, PhnTableRow, table.lang[7])
    SXMTQL_COLUMN(phon7, STR, PhnTableRow, scode[7])
    SXMTQL_TABLE_END()
    SXMTQL_TABLE(categories)
    SXMTQL_COLUMN(catid, INT, PhnTableRow, table.id)
    SXMTQL_COLUMN(ver, INT, PhnTableRow, table.ver)
#if SXM_USE_WBMD
    SXMTQL_COLUMN(type, INT, PhnTableRow, table.type)
#endif
    SXMTQL_COLUMN(lang0, INT, PhnTableRow, table.lang[0])
    SXMTQL_COLUMN(phon0, STR, PhnTableRow, scode[0])
    SXMTQL_COLUMN(lang1, INT, PhnTableRow, table.lang[1])
    SXMTQL_COLUMN(phon1, STR, PhnTableRow, scode[1])
    SXMTQL_COLUMN(lang2, INT, PhnTableRow, table.lang[2])
    SXMTQL_COLUMN(phon2, STR, PhnTableRow, scode[2])
    SXMTQL_COLUMN(lang3, INT, PhnTableRow, table.lang[3])
    SXMTQL_COLUMN(phon3, STR, PhnTableRow, scode[3])
    SXMTQL_COLUMN(lang4, INT, PhnTableRow, table.lang[4])
    SXMTQL_COLUMN(phon4, STR, PhnTableRow, scode[4])
    SXMTQL_COLUMN(lang5, INT, PhnTableRow, table.lang[5])
    SXMTQL_COLUMN(phon5, STR, PhnTableRow, scode[5])
    SXMTQL_COLUMN(lang6, INT, PhnTableRow, table.lang[6])
    SXMTQL_COLUMN(phon6, STR, PhnTableRow, scode[6])
    SXMTQL_COLUMN(lang7, INT, PhnTableRow, table.lang[7])
    SXMTQL_COLUMN(phon7, STR, PhnTableRow, scode[7])
    SXMTQL_TABLE_END()
    SXMTQL_TABLE(traffic)
    SXMTQL_COLUMN(mktid, INT, PhnTableRow, table.id)
    SXMTQL_COLUMN(ver, INT, PhnTableRow, table.ver)
    SXMTQL_COLUMN(lang0, INT, PhnTableRow, table.lang[0])
    SXMTQL_COLUMN(phon0, STR, PhnTableRow, scode[0])
    SXMTQL_COLUMN(lang1, INT, PhnTableRow, table.lang[1])
    SXMTQL_COLUMN(phon1, STR, PhnTableRow, scode[1])
    SXMTQL_COLUMN(lang2, INT, PhnTableRow, table.lang[2])
    SXMTQL_COLUMN(phon2, STR, PhnTableRow, scode[2])
    SXMTQL_COLUMN(lang3, INT, PhnTableRow, table.lang[3])
    SXMTQL_COLUMN(phon3, STR, PhnTableRow, scode[3])
    SXMTQL_COLUMN(lang4, INT, PhnTableRow, table.lang[4])
    SXMTQL_COLUMN(phon4, STR, PhnTableRow, scode[4])
    SXMTQL_COLUMN(lang5, INT, PhnTableRow, table.lang[5])
    SXMTQL_COLUMN(phon5, STR, PhnTableRow, scode[5])
    SXMTQL_COLUMN(lang6, INT, PhnTableRow, table.lang[6])
    SXMTQL_COLUMN(phon6, STR, PhnTableRow, scode[6])
    SXMTQL_COLUMN(lang7, INT, PhnTableRow, table.lang[7])
    SXMTQL_COLUMN(phon7, STR, PhnTableRow, scode[7])
    SXMTQL_TABLE_END()
    SXMTQL_TABLE(leagues)
    SXMTQL_COLUMN(leagueid, INT, PhnTableRow, table.id)
    SXMTQL_COLUMN(ver, INT, PhnTableRow, table.ver)
    SXMTQL_COLUMN(lang0, INT, PhnTableRow, table.lang[0])
    SXMTQL_COLUMN(phon0, STR, PhnTableRow, scode[0])
    SXMTQL_COLUMN(lang1, INT, PhnTableRow, table.lang[1])
    SXMTQL_COLUMN(phon1, STR, PhnTableRow, scode[1])
    SXMTQL_COLUMN(lang2, INT, PhnTableRow, table.lang[2])
    SXMTQL_COLUMN(phon2, STR, PhnTableRow, scode[2])
    SXMTQL_COLUMN(lang3, INT, PhnTableRow, table.lang[3])
    SXMTQL_COLUMN(phon3, STR, PhnTableRow, scode[3])
    SXMTQL_COLUMN(lang4, INT, PhnTableRow, table.lang[4])
    SXMTQL_COLUMN(phon4, STR, PhnTableRow, scode[4])
    SXMTQL_COLUMN(lang5, INT, PhnTableRow, table.lang[5])
    SXMTQL_COLUMN(phon5, STR, PhnTableRow, scode[5])
    SXMTQL_COLUMN(lang6, INT, PhnTableRow, table.lang[6])
    SXMTQL_COLUMN(phon6, STR, PhnTableRow, scode[6])
    SXMTQL_COLUMN(lang7, INT, PhnTableRow, table.lang[7])
    SXMTQL_COLUMN(phon7, STR, PhnTableRow, scode[7])
    SXMTQL_TABLE_END()
    SXMTQL_TABLE(teams)
    SXMTQL_COLUMN(teamid, INT, PhnTableRow, table.id)
    SXMTQL_COLUMN(lglist, STR, PhnTableRow, lgl)
    SXMTQL_COLUMN(ver, INT, PhnTableRow, table.ver)
    SXMTQL_COLUMN(lang0, INT, PhnTableRow, table.lang[0])
    SXMTQL_COLUMN(phon0, STR, PhnTableRow, scode[0])
    SXMTQL_COLUMN(lang1, INT, PhnTableRow, table.lang[1])
    SXMTQL_COLUMN(phon1, STR, PhnTableRow, scode[1])
    SXMTQL_COLUMN(lang2, INT, PhnTableRow, table.lang[2])
    SXMTQL_COLUMN(phon2, STR, PhnTableRow, scode[2])
    SXMTQL_COLUMN(lang3, INT, PhnTableRow, table.lang[3])
    SXMTQL_COLUMN(phon3, STR, PhnTableRow, scode[3])
    SXMTQL_COLUMN(lang4, INT, PhnTableRow, table.lang[4])
    SXMTQL_COLUMN(phon4, STR, PhnTableRow, scode[4])
    SXMTQL_COLUMN(lang5, INT, PhnTableRow, table.lang[5])
    SXMTQL_COLUMN(phon5, STR, PhnTableRow, scode[5])
    SXMTQL_COLUMN(lang6, INT, PhnTableRow, table.lang[6])
    SXMTQL_COLUMN(phon6, STR, PhnTableRow, scode[6])
    SXMTQL_COLUMN(lang7, INT, PhnTableRow, table.lang[7])
    SXMTQL_COLUMN(phon7, STR, PhnTableRow, scode[7])
    SXMTQL_TABLE_END()
SXMTQL_TABLES_END()

#define PHN_BUFFER_SIZE (4000)

static SXMTqlStatement tql = NULL;
static SXMTqlCallback phn_tql_interface;

static int phn_value_output(int table, int column,
    const SXMTqlValue *value,
    const void *arg)
{
    int rc;
    if (value->type == SXM_TQL_TYPE_STR)
    {
        const char *p = value->value.str.strV;
        sxm_printf("|");
        while (*p)
        {
            if (0 != isprint(*p)) {
                sxm_putchar(*p);
            }
            else {
                sxm_printf("\\x%02X", *p);
            }
            ++p;
        }
        rc = SXM_E_OK;
    }
    else
    {
        rc = SXMTQL_DEFAULT_INTERFACE->value_output(table, column, value, arg);
    }
    return rc;
}

static void phn_tql_evaluate(const PhoneticsTable *table, int count)
{
    int idx;

    for (idx = 0; idx < count; ++idx)
    {
        if (0 != table[idx].fields)
        {
            uint scode_idx;
            int rc;
            PhnTableRow row;
            row.table = table[idx];
            for (scode_idx = 0; scode_idx < ARRAY_SIZE(row.table.scode); ++scode_idx)
            {
                row.scode[scode_idx] = (const char*)row.table.scode[scode_idx];
            }
            row.lgl = &row.table.lgl[0];
            rc = sxm_tql_evaluate(tql, &row);
            if ((rc != SXM_E_OK) && (rc != SXM_E_NOENT))
            {
                PLOG_SDK("Failed to evaluate TQL");
                return;
            }
        }
    }
}

#endif /* #ifdef SDKFILES_STANDALONE_BUILD */

static const char *phn_str(SxmCsvParser *csv, const char *name)
{
    int i = sxm_csv_index(csv, name);
    if (i < 0)
        return NULL;
    else
        return sxm_csv_str_val(csv, (uint)i, NULL);
}

static int phn_int(SxmCsvParser *psv, const char *name)
{
    const char *val = phn_str(psv, name);
    if (val == NULL)
        return -1;
    else
        return atoi(val);
}

static char phn_chr(SxmCsvParser *psv, const char *name)
{
    const char *val = phn_str(psv, name);
    if (val == NULL)
        return '\0';
    else
        return *val;
}

static uint sampa2scode(char *sampa, byte *buff) {

    char *t;
    uint i;
    byte *b = buff;

    size_t s = sizeof(common)/sizeof(*common);
    size_t len;

    t = strtok(sampa, " ");
    while (NULL != t) {
        for (i=0; i<s; i++) {

            if (strcmp(t, common[i]) == 0) {
                *buff++ = (byte) (i+OFFSET);
                *buff = scodes[' '];
                break;
            }
        }

        if (i == s) {
            len = strlen(t);
            for (i=0; i < len; i++, t++) {
                if (((*t) == 'j') &&
                    ((*(t+1)) == '\\')) {
                        *buff++ = 0x16;
                        t++;
                } else {
                    *buff++ = scodes[(uint)*t];
                }
            }
            *buff = scodes[' '];
        }

        t = strtok(NULL, " ");
        if (t != NULL ) {
            buff++;
        }
    }

    *buff = 0x00; /* terminator */

    return (uint)(buff - b);
}

static int phn_parse_file_name(const char *pFileName,
                               uint *pTid, uint *pVersion)
{
    char acBuffer[PHN_PSV_FILENAME_INT_VAL_LEN + 1];
    byte acBufLen = 0;

    /* Verify length */
    if (strlen(pFileName) != PHN_PSV_FILENAME_LEN) {
        return SXM_E_INVAL;
    }

    /* Verify first character 'T' */
    if (PHN_PSV_FILENAME_TID_PREFIX != *(pFileName++)) {
        return SXM_E_INVAL;
    }

    /* Parse next 3 characters as TID */
    acBufLen = 0;
    while (acBufLen < PHN_PSV_FILENAME_INT_VAL_LEN)
    {
        if (0 == isdigit(*pFileName)) {
            return SXM_E_INVAL;
        }
        acBuffer[acBufLen++] = *(pFileName++);
    }
    acBuffer[PHN_PSV_FILENAME_INT_VAL_LEN] = '\0';
    *pTid = (byte)atoi(acBuffer);

    if (*pTid > PHN_PSV_FILENAME_TID_VAL_MAX) {
        return SXM_E_INVAL;
    }

    /* Verify next character 'V' */
    if (PHN_PSV_FILENAME_VER_PREFIX != *(pFileName++)) {
        return SXM_E_INVAL;
    }

    /* Parse next 3 characters as a Version */
    acBufLen = 0;
    while (acBufLen < PHN_PSV_FILENAME_INT_VAL_LEN)
    {
        if (0 == isdigit(*pFileName)) {
            return SXM_E_INVAL;
        }
        acBuffer[acBufLen++] = *(pFileName++);
    }
    acBuffer[PHN_PSV_FILENAME_INT_VAL_LEN] = '\0';
    *pVersion = (byte)atoi(acBuffer);

    if (*pVersion > PHN_PSV_FILENAME_VER_VAL_MAX) {
        return SXM_E_INVAL;
    }

    return SXM_E_OK;
}

static int phn_build_table(SxmCsvParser *pPsv, uint tid, uint version, PhnDBRoot *pRoot) {

    int rc = SXM_E_OK;
    uint ix, i, j;
    char f[8];
    const char *t[8];
    int index;
    char tmpBuf[PHN_PSV_LINE_SIZE_MAX];

    tmpBuf[PHN_PSV_LINE_SIZE_MAX - 1] = '\0';

    DEBUG_SDK("Building T%03uV%03u", tid, version);

    switch (tid) {
        case SXM_PHN_CURRENT_CHANNEL: {
            /* labels */
            rc = sxm_csv_next_line(pPsv);
            if (SXM_E_OK != rc) {
                WARN_SDK("Error reading Channel table (%s)", sxm_sdk_format_result(rc));
                break;
            }

            index = phn_int(pPsv, "SID");
            if ((index >= 0) && (index < LABELS)) {
                sxm_snprintf(pRoot->Labels[SXM_PHN_CHANNEL][index].l,
                         sizeof(Label) - 1, "%s", "SID");
            }

            index = phn_int(pPsv, "VER");
            if ((index >= 0) && (index < LABELS)) {
                sxm_snprintf(pRoot->Labels[SXM_PHN_CHANNEL][index].l,
                         sizeof(Label) - 1, "%s", "VER");
            }

            for (j=0; j < 8; j++) {

                sxm_snprintf(f, sizeof(f) - 1, "LANG%d", j);
                index = phn_int(pPsv, f);
                if ((index >= 0) && (index < LABELS)) {
                    sxm_snprintf(pRoot->Labels[SXM_PHN_CHANNEL][index].l,
                             sizeof(Label) - 1, "%s", f);
                }

                sxm_snprintf(f, sizeof(f) - 1, "PHON%d", j);
                index = phn_int(pPsv, f);
                if ((index >= 0) && (index < LABELS)) {
                    sxm_snprintf(pRoot->Labels[SXM_PHN_CHANNEL][index].l,
                             sizeof(Label) - 1, "%s", f);
                }
            }

            /* entries */
            ix = 0;
            while (SXM_E_OK == rc) {

                int id;

                rc = sxm_csv_next_line(pPsv);
                if (SXM_E_OK != rc) {
                    if (SXM_E_NOENT == rc) {
                        rc = SXM_E_OK;
                    }
                    break;
                }

                id = phn_int(pPsv, "SID");

                /* range check the ID before proceeding */
                if (!IS_IN_RANGE(id, PHN_SID_MIN_ID, PHN_SID_MAX_ID)) {
                    WARN_SDK("ID (%d) out of range for Channel Table,"
                              " skipping this record", id);
                    continue;
                }

                /* the Channel ID and the entry Version */
                pRoot->Channel[ix].id = (ushort)id;
                pRoot->Channel[ix].ver = (ushort)phn_int(pPsv, "VER");

                /* the Phonetics and associated Language */
                for (j=0; j < 8; j++) {
                    const char *a;
                    sxm_snprintf(f, sizeof(f) - 1, "PHON%d", j);
                    a = phn_str(pPsv, f);
                    if (a != NULL) {
                        strncpy(tmpBuf, a, sizeof(tmpBuf) - 1);
                        if (sampa2scode(tmpBuf,
                            &pRoot->Channel[ix].scode[j][0])) {
                            int lng;
                            sxm_snprintf(f, sizeof(f) - 1, "LANG%d", j);
                            lng = phn_int(pPsv, f);

                            /* range check the Language */
                            if (!IS_IN_RANGE(lng, 0, PHN_LANG_MAX_ID)) {
                                pRoot->Channel[ix].lang[j] = 0;
                                pRoot->Channel[ix].scode[j][0] = 0;
                                WARN_SDK("ID (%d) language (%d) out of range for Channel Table,"
                                    " skipping this record", id, lng);
                            }
                            else {
                                pRoot->Channel[ix].lang[j] = (byte)lng;
                            }
                            pRoot->Channel[ix].fields++;
                        }
                    }
                }

                /* capacity check */
                if (++ix == CHANNELS) {
                    WARN_SDK("tfile CHANNELS capacity exceeded");
                    /* it's not critical error; database can be generated anyway */
                    rc = SXM_E_OK;
                    break;
                }
            }

            /* reset unfilled id */
            for (; ix < CHANNELS; ix++)
            {
                pRoot->Channel[ix].id = PHN_ID_INVALID;
            }
            /* set table version */
            pRoot->version[SXM_PHN_CHANNEL] = version;
        }
        break;

        case SXM_PHN_CURRENT_CATEGORY: {
            /* labels */
            rc = sxm_csv_next_line(pPsv);
            if (SXM_E_OK != rc) {
                WARN_SDK("Error reading Category table (%s)", sxm_sdk_format_result(rc));
                break;
            }

            index = phn_int(pPsv, "CATID");
            if ((index >= 0) && (index < LABELS)) {
                sxm_snprintf(pRoot->Labels[SXM_PHN_CATEGORY][index].l,
                         sizeof(Label) - 1, "%s", "CATID");
            }
#if SXM_USE_WBMD
            index = phn_int(pPsv, "TYPE");
            if ((index >= 0) && (index < LABELS)) {
                sxm_snprintf(pRoot->Labels[SXM_PHN_CATEGORY][index].l,
                         sizeof(Label) - 1, "%s", "TYPE");
            }
#endif
            index = phn_int(pPsv, "VER");
            if ((index >= 0) && (index < LABELS)) {
                sxm_snprintf(pRoot->Labels[SXM_PHN_CATEGORY][index].l,
                         sizeof(Label) - 1, "%s", "VER");
            }

            for (j=0; j < 8; j++) {

                sxm_snprintf(f, sizeof(f) - 1, "LANG%d", j);
                index = phn_int(pPsv, f);
                if ((index >= 0) && (index < LABELS)) {
                    sxm_snprintf(pRoot->Labels[SXM_PHN_CATEGORY][index].l,
                             sizeof(Label) - 1, "%s", f);
                }

                sxm_snprintf(f, sizeof(f) - 1, "PHON%d", j);
                index = phn_int(pPsv, f);
                if ((index >= 0) && (index < LABELS)) {
                    sxm_snprintf(pRoot->Labels[SXM_PHN_CATEGORY][index].l,
                             sizeof(Label) - 1, "%s", f);
                }
            }

            /* entries */
            ix = 0;
            while (SXM_E_OK == rc) {
                int id;
#if SXM_USE_WBMD
                char type;
#endif
                rc = sxm_csv_next_line(pPsv);
                if (SXM_E_OK != rc) {
                    if (SXM_E_NOENT == rc) {
                        rc = SXM_E_OK;
                    }
                    break;
                }

                id = phn_int(pPsv, "CATID");

                /* range check the ID before proceeding */
                if (!IS_IN_RANGE(id, 0, PHN_CATEGORY_MAX_ID)) {
                    WARN_SDK("ID (%d) out of range for Category Table,"
                              " skipping this record", id);
                    continue;
                }

                /* the Category ID and the entry Version */
                pRoot->Category[ix].id = (ushort)id;
                pRoot->Category[ix].ver = (ushort)phn_int(pPsv, "VER");
#if SXM_USE_WBMD
                type = phn_chr(pPsv, "TYPE");
                if (type == 'C')
                {
                    pRoot->Category[ix].type = SXM_PHN_ICAT_TYPE_CATEGORY;
                }
                else if (type == 'S')
                {
                    pRoot->Category[ix].type = SXM_PHN_ICAT_TYPE_SUPERCATEGORY;
                }
                else
                {
                    WARN_SDK("Type (%c) out of range for ICategory Table, skipping this record", type);
                    continue;
                }
#endif
                /* the Phonetics and associated Language */
                for (j=0; j < 8; j++) {
                    const char *a;
                    sxm_snprintf(f, sizeof(f) - 1, "PHON%d", j);
                    a = phn_str(pPsv, f);
                    if (a != NULL) {
                        strncpy(tmpBuf, a, sizeof(tmpBuf) - 1);
                        if (sampa2scode(tmpBuf,
                            &pRoot->Category[ix].scode[j][0])) {
                            int lng;
                            sxm_snprintf(f, sizeof(f) - 1, "LANG%d", j);
                            lng = phn_int(pPsv, f);

                            /* range check the Language */
                            if (!IS_IN_RANGE(lng, 0, PHN_LANG_MAX_ID)) {
                                pRoot->Category[ix].lang[j] = 0;
                                pRoot->Category[ix].scode[j][0] = 0;
                                WARN_SDK("ID (%d) language (%d) out of range for Category Table,"
                                    " skipping this record", id, lng);
                            }
                            else {
                                pRoot->Category[ix].lang[j] = (byte)lng;
                            }
                            pRoot->Category[ix].fields++;
                        }
                    }
                }

                /* capacity check */
                if (++ix == CATEGORIES) {
                    WARN_SDK("tfile CATEGORIES capacity exceeded");
                    /* it's not critical error; database can be generated anyway */
                    rc = SXM_E_OK;
                    break;
                }
            }

            /* reset unfilled id */
            for (; ix < CATEGORIES; ix++)
            {
                pRoot->Category[ix].id = PHN_ID_INVALID;
            }

            /* set table version */
            pRoot->version[SXM_PHN_CATEGORY] = version;
        }
        break;

        case SXM_PHN_TRAFFIC: {
            /* labels */
            rc = sxm_csv_next_line(pPsv);
            if (SXM_E_OK != rc) {
                WARN_SDK("Error reading Traffic table (%s)", sxm_sdk_format_result(rc));
                break;
            }

            index = phn_int(pPsv, "MKTID");
            if ((index >= 0) && (index < LABELS)) {
                sxm_snprintf(pRoot->Labels[tid][index].l,
                         sizeof(Label) - 1, "%s", "MKTID");
            }

            index = phn_int(pPsv, "VER");
            if ((index >= 0) && (index < LABELS)) {
                sxm_snprintf(pRoot->Labels[tid][index].l,
                         sizeof(Label) - 1, "%s", "VER");
            }

            for (j=0; j < 8; j++) {
                sxm_snprintf(f, sizeof(f) - 1, "LANG%d", j);
                index = phn_int(pPsv, f);
                if ((index >= 0) && (index < LABELS)) {
                    sxm_snprintf(pRoot->Labels[tid][index].l,
                             sizeof(Label) -1 , "%s", f);
                }

                sxm_snprintf(f, sizeof(f) - 1, "PHON%d", j);
                index = phn_int(pPsv, f);
                if ((index >= 0) && (index < LABELS)) {
                    sxm_snprintf(pRoot->Labels[tid][index].l,
                             sizeof(Label) - 1, "%s", f);
                }
            }

            /* entries */
            ix = 0;
            while (SXM_E_OK == rc) {
                int id;

                rc = sxm_csv_next_line(pPsv);
                if (SXM_E_OK != rc) {
                    if (SXM_E_NOENT == rc) {
                        rc = SXM_E_OK;
                    }
                    break;
                }

                id = phn_int(pPsv, "MKTID");

                /* range check the ID before proceeding */
                if (!IS_IN_RANGE(id, 0, PHN_TRAFFIC_MAX_ID)) {
                    WARN_SDK("ID (%d) out of range for Traffic Table,"
                              " skipping this record", id);
                    continue;
                }

                /* the Traffic ID and the entry Version */
                pRoot->Traffic[ix].id = (ushort)id;
                pRoot->Traffic[ix].ver = (ushort)phn_int(pPsv, "VER");

                /* the Phonetics and associated Language */
                for (j=0; j < 8; j++) {
                    const char *a;
                    sxm_snprintf(f, sizeof(f) - 1, "PHON%d", j);
                    a = phn_str(pPsv, f);
                    if (a != NULL) {
                        strncpy(tmpBuf, a, sizeof(tmpBuf) - 1);
                        if (sampa2scode(tmpBuf,
                            &pRoot->Traffic[ix].scode[j][0])) {
                            int lng;
                            sxm_snprintf(f, sizeof(f) - 1, "LANG%d", j);
                            lng = phn_int(pPsv, f);

                            /* range check the Language */
                            if (!IS_IN_RANGE(lng, 0, PHN_LANG_MAX_ID)) {
                                pRoot->Traffic[ix].lang[j] = 0;
                                pRoot->Traffic[ix].scode[j][0] = 0;
                                WARN_SDK("ID (%d) language (%d) out of range for Traffic Table,"
                                    " skipping this record", id, lng);
                            }
                            else {
                                pRoot->Traffic[ix].lang[j] = (byte)lng;
                            }
                            pRoot->Traffic[ix].fields++;
                        }
                    }
                }

                /* capacity check */
                if (++ix == TRAFFIC) {
                    WARN_SDK("tfile TRAFFIC capacity exceeded");
                    /* it's not critical error; database can be generated anyway */
                    rc = SXM_E_OK;
                    break;
                }
            }

            /* reset unfilled id */
            for (; ix < TRAFFIC; ix++)
            {
                pRoot->Traffic[ix].id = PHN_ID_INVALID;
            }

            /* set table version */
            pRoot->version[tid] = version;
        }
        break;

        case SXM_PHN_TEAMS: {
            /* labels */
            rc = sxm_csv_next_line(pPsv);
            if (SXM_E_OK != rc) {
                WARN_SDK("Error reading Teams table (%s)", sxm_sdk_format_result(rc));
                break;
            }

            index = phn_int(pPsv, "TEAMID");
            if ((index >= 0) && (index < LABELS)) {
                sxm_snprintf(pRoot->Labels[tid][index].l,
                         sizeof(Label) - 1, "%s", "TEAMID");
            }

            index = phn_int(pPsv, "LGLIST");
            if ((index >= 0) && (index < LABELS)) {
                sxm_snprintf(pRoot->Labels[tid][index].l,
                         sizeof(Label) - 1, "%s", "LGLIST");
            }

            index = phn_int(pPsv, "VER");
            if ((index >= 0) && (index < LABELS)) {
                sxm_snprintf(pRoot->Labels[tid][index].l,
                         sizeof(Label) - 1, "%s", "VER");
            }

            for (j=0; j < 8; j++) {
                sxm_snprintf(f, sizeof(f) - 1, "LANG%d", j);
                index = phn_int(pPsv, f);
                if ((index >= 0) && (index < LABELS)) {
                    sxm_snprintf(pRoot->Labels[tid][index].l,
                             sizeof(Label) - 1, "%s", f);
                }

                sxm_snprintf(f, sizeof(f), "PHON%d", j);
                index = phn_int(pPsv, f);
                if ((index >= 0) && (index < LABELS)) {
                    sxm_snprintf(pRoot->Labels[tid][index].l,
                             sizeof(Label) - 1, "%s", f);
                }
            }

            /* entries */
            ix = 0;
            while (SXM_E_OK == rc) {
                int id;
                const char *lglist;

                rc = sxm_csv_next_line(pPsv);
                if (SXM_E_OK != rc) {
                    if (SXM_E_NOENT == rc) {
                        rc = SXM_E_OK;
                    }
                    break;
                }

                id = phn_int(pPsv, "TEAMID");

                /* range check the ID before proceeding */
                if (!IS_IN_RANGE(id, 0, PHN_TEAMS_MAX_ID)) {
                    WARN_SDK("ID (%u) out of range for Teams Table,"
                              " skipping this record", id);
                    continue;
                }

                /* the Teams ID and the entry Version */
                pRoot->Teams[ix].id = (ushort)id;
                lglist = phn_str(pPsv, "LGLIST");
                if (lglist != NULL) {
                    strncpy(tmpBuf, lglist, sizeof(tmpBuf) - 1);
                    j = strsplit(tmpBuf, ',', t, 8);
                    for (i = 0; i < j; i++) {
                        if (i) strcat(pRoot->Teams[ix].lgl, ",");
                        sxm_snprintf(f, 3, "%02d", atoi(t[i]));
                        strcat(pRoot->Teams[ix].lgl, f);
                    }
                }
                pRoot->Teams[ix].ver = (ushort)phn_int(pPsv, "VER");

                /* the Phonetics and associated Language */
                for (j = 0; j < 8; j++) {
                    const char * a;
                    sxm_snprintf(f, sizeof(f) - 1, "PHON%d", j);
                    a = phn_str(pPsv, f);
                    if (a != NULL) {
                        strncpy(tmpBuf, a, sizeof(tmpBuf) - 1);
                        if (sampa2scode(tmpBuf,
                            &pRoot->Teams[ix].scode[j][0])) {
                            int lng;
                            sxm_snprintf(f, sizeof(f) - 1, "LANG%d", j);
                            lng = phn_int(pPsv, f);

                            /* range check the Language */
                            if (!IS_IN_RANGE(lng, 0, PHN_LANG_MAX_ID)) {
                                pRoot->Teams[ix].lang[j] = 0;
                                pRoot->Teams[ix].scode[j][0] = 0;
                                WARN_SDK("ID (%d) language (%d) out of range for Teams Table,"
                                    " skipping this record", id, lng);
                            }
                            else {
                                pRoot->Teams[ix].lang[j] = (byte)lng;
                            }
                            pRoot->Teams[ix].fields++;
                        }
                    }
                }

                /* capacity check */
                if (++ix == TEAMS) {
                    WARN_SDK("tfile TEAMS capacity exceeded");
                    rc = SXM_E_OK;
                    /* it's not critical error; database can be generated anyway */
                    break;
                }
            }

            /* reset unfilled id */
            for (; ix < TEAMS; ix++)
            {
                pRoot->Teams[ix].id = PHN_ID_INVALID;
            }

            /* set table version */
            pRoot->version[tid] = version;
        }
        break;

        case SXM_PHN_LEAGUES: {
            /* labels */
            rc = sxm_csv_next_line(pPsv);
            if (SXM_E_OK != rc) {
                WARN_SDK("Error reading Leagues table (%s)", sxm_sdk_format_result(rc));
                break;
            }

            index = phn_int(pPsv, "LEAGUEID");
            if ((index >= 0) && (index < LABELS)) {
                sxm_snprintf(pRoot->Labels[tid][index].l,
                         sizeof(Label) - 1 , "%s", "LEAGUEID");
            }

            index = phn_int(pPsv, "VER");
            if ((index >= 0) && (index < LABELS)) {
                sxm_snprintf(pRoot->Labels[tid][index].l,
                         sizeof(Label)- 1, "%s", "VER");
            }

            for (j=0; j < 8; j++) {
                sxm_snprintf(f, sizeof(f) - 1, "LANG%d", j);
                index = phn_int(pPsv, f);
                if ((index >= 0) && (index < LABELS)) {
                    sxm_snprintf(pRoot->Labels[tid][index].l,
                             sizeof(Label) - 1, "%s", f);
                }

                sxm_snprintf(f, sizeof(f) - 1, "PHON%d", j);
                index = phn_int(pPsv, f);
                if ((index >= 0) && (index < LABELS)) {
                    sxm_snprintf(pRoot->Labels[tid][index].l,
                             sizeof(Label) - 1, "%s", f);
                }
            }

            /* entries */
            ix = 0;
            while (SXM_E_OK == rc) {
                int id;

                rc = sxm_csv_next_line(pPsv);
                if (SXM_E_OK != rc) {
                    if (SXM_E_NOENT == rc) {
                        rc = SXM_E_OK;
                    }
                    break;
                }

                id = phn_int(pPsv, "LEAGUEID");

                /* range check the ID before proceeding */
                if (!IS_IN_RANGE(id, 0, PHN_LEAGUES_MAX_ID)) {
                    WARN_SDK("ID (%d) out of range for Leagues Table,"
                              " skipping this record", id);
                    continue;
                }

                /* the Leagues ID and the entry Version */
                pRoot->Leagues[ix].id = (ushort)id;
                pRoot->Leagues[ix].ver = (ushort)phn_int(pPsv, "VER");

                /* the Phonetics and associated Language */
                for (j=0; j < 8; j++) {
                    const char *a;
                    sxm_snprintf(f, sizeof(f) - 1, "PHON%d", j);
                    a = phn_str(pPsv, f);
                    if (a != NULL) {
                        strncpy(tmpBuf, a, sizeof(tmpBuf) - 1);
                        if (sampa2scode(tmpBuf,
                            &pRoot->Leagues[ix].scode[j][0])) {
                            int lng;
                            sxm_snprintf(f, sizeof(f) - 1, "LANG%d", j);
                            lng = phn_int(pPsv, f);

                            /* range check the Language */
                            if (!IS_IN_RANGE(lng, 0, PHN_LANG_MAX_ID)) {
                                pRoot->Leagues[ix].lang[j] = 0;
                                pRoot->Leagues[ix].scode[j][0] = 0;
                                WARN_SDK("ID (%d) language (%d) out of range for Leagues Table,"
                                    " skipping this record", id, lng);
                            }
                            else {
                                pRoot->Leagues[ix].lang[j] = (byte)lng;
                            }
                            pRoot->Leagues[ix].fields++;
                        }
                    }
                }

                /* capacity check */
                if (++ix == LEAGUES) {
                    WARN_SDK("tfile LEAGUES capacity exceeded");
                    rc = SXM_E_OK;
                    /* it's not critical error; database can be generated anyway */
                    break;
                }
            }

            /* reset unfilled id */
            for (; ix < LEAGUES; ix++)
            {
                pRoot->Leagues[ix].id = PHN_ID_INVALID;
            }

            /* set table version */
            pRoot->version[tid] = version;
        }
        break;

        default: {
            WARN_SDK("Unsupported table Id: %u", tid);
        }
        break;
    }

    return rc;
}

static int phn_files_input_callback(const SXMFilesInputProps *pProps,
                                    const SXMFilesInputRecord *pRecord,
                                    void *pUserData)
{
    int rc;
    SxmCsvParser *pPsvParser;
    uint tid;
    uint version;

    rc = phn_parse_file_name(sdkfiles_get_file_name_pointer(pProps->pFileName), &tid, &version);
    if (SXM_E_OK == rc) {

        /* Create PSV parser */
        rc = sdkfiles_create_buffer_psv_parser(pRecord, '|',
                                      PHN_PSV_LINE_SIZE_MAX,
                                      &pPsvParser);
        if (SXM_E_OK == rc) {
            rc = phn_build_table(pPsvParser, tid, version, (PhnDBRoot*)pUserData);
            sxm_csv_delete(pPsvParser);
        }
    }

    return rc;
}

int phn_build(const SXMFilesInput *pFilesInput, SXMMakePathCallback_t makePath,
    int version) {

    int rc = SXM_E_OK;
    SXMTFile *tFile = NULL;

    switch(0) { default: {
        PhnDBRoot *pRoot;

        tFile = sxm_tfile_create(PHN_DB_FILE_TYPE,
                                 PHN_SERVICE_NAME,
                                 PHN_SERVICE_NAME,
                                 PHN_SERVICE_NAME,
                                 PHN_TFILE_SCHEMA_VERSION,
                                 SXM_TFILE_VERSION,
                                 PHN_TFILE_ROOT_SIZE,
                                 PHN_TFILE_BLOCK_COUNT,
                                 PHN_TFILE_BLOCK_SIZE,
                                 makePath, &rc);
        if (NULL == tFile) {
            WARN_SDK("Failed to create tfile (%s)", sxm_sdk_format_result(rc));
            break;
        }

        rc = sxm_tfile_start(tFile);
        if (SXM_E_OK != rc) {
            WARN_SDK("Failed to begin transaction (%s)", sxm_sdk_format_result(rc));
            break;
        }

        pRoot = (PhnDBRoot*)sxm_tfile_root(tFile);
        if (NULL == pRoot) {
            WARN_SDK("Failed to get root data");
            rc = SXM_E_ERROR;
            break;
        }

        rc = sxm_files_input_enumerate(pFilesInput, "psv",
                                       phn_files_input_callback,
                                       pRoot);
        if (SXM_E_OK != rc) {
            WARN_SDK("Input files enumeration failed (%s)", sxm_sdk_format_result(rc));
            break;
        }

        if (version == -1) {
            DEBUG_SDK("Database version %d, forcing version to 0", version);
            version = 0;
        }
        else {
            DEBUG_SDK("Database version %d", version);
        }
        rc = sxm_tfile_update_version(tFile, (uint)version);
        if (SXM_E_OK != rc) {
            WARN_SDK("Failed to update DB version (%s)", sxm_sdk_format_result(rc));
            break;
        }

        rc = sxm_tfile_commit(tFile);
        if (SXM_E_OK != rc) {
            WARN_SDK("DB commit failed (%s)", sxm_sdk_format_result(rc));
            break;
        }
    }}

    if (NULL != tFile) {
        sxm_tfile_close(tFile);
    }

    return rc;
}

#ifdef SDKFILES_STANDALONE_BUILD

void phn_check_tfile(const char *query, SXMMakePathCallback_t makePath) {
    int rc = SXM_E_OK;
    SXMTFile *tFile = NULL;
    uint schema;
    PhnDBRoot *pRoot;

    switch (0) { default: {

        if (query)
        {
            phn_tql_interface = *SXMTQL_DEFAULT_INTERFACE;
            phn_tql_interface.value_output = phn_value_output;

            if (SXM_E_OK != sxm_tql_statement(&tql, &phn_tql_interface,
                query, SXMTQL_SERVICE_TABLES))
            {
                PLOG_SDK("Failed to create statement for TQL query %s", query);
            }
            else if (!tql)
            {
                return;
            }
        }

        // Open the file
        tFile = sxm_tfile_open_cust(PHN_DB_FILE_TYPE, PHN_SERVICE_NAME, PHN_SERVICE_NAME, "rb",
                            PHN_SERVICE_NAME, &schema, makePath, &rc);
        if (NULL == tFile) {
            WARN_SDK("Failed to open DB file (%s)", sxm_sdk_format_result(rc));
            break;
        }

        if (PHN_TFILE_SCHEMA_VERSION != schema) {
            WARN_SDK("Unsupported schema version %u", schema);
            break;
        }

        pRoot = (PhnDBRoot*)sxm_tfile_root(tFile);
        if (NULL == pRoot) {
            WARN_SDK("Failed to get root data");
            break;
        }

        if (tql == NULL)
        {
            DEBUG_SDK("    Channel Table: %d", SXM_PHN_CURRENT_CHANNEL);
            DEBUG_SDK(" Version %3d", pRoot->version[SXM_PHN_CHANNEL]);
            DEBUG_SDK("    Category Table: %d", SXM_PHN_CURRENT_CATEGORY);
            DEBUG_SDK(" Version %3d", pRoot->version[SXM_PHN_CATEGORY]);
            DEBUG_SDK("    Traffic Table: %d", SXM_PHN_TRAFFIC);
            DEBUG_SDK(" Version %3d", pRoot->version[SXM_PHN_TRAFFIC]);
            DEBUG_SDK("    Teams Table: %d", SXM_PHN_TEAMS);
            DEBUG_SDK(" Version %3d", pRoot->version[SXM_PHN_TEAMS]);
            DEBUG_SDK("    Leagues Table: %d", SXM_PHN_LEAGUES);
            DEBUG_SDK(" Version %3d", pRoot->version[SXM_PHN_LEAGUES]);
        }
        else
        {
            if ((sxm_tql_query_table(tql, "channels") == SXM_E_OK))
            {
                phn_tql_evaluate(pRoot->Channel, CHANNELS);
            }

            if ((sxm_tql_query_table(tql, "categories") == SXM_E_OK))
            {
                phn_tql_evaluate(pRoot->Category, CATEGORIES);
            }

            if ((sxm_tql_query_table(tql, "traffic") == SXM_E_OK))
            {
                phn_tql_evaluate(pRoot->Traffic, TRAFFIC);
            }

            if ((sxm_tql_query_table(tql, "teams") == SXM_E_OK))
            {
                phn_tql_evaluate(pRoot->Teams, TEAMS);
            }

            if ((sxm_tql_query_table(tql, "leagues") == SXM_E_OK))
            {
                phn_tql_evaluate(pRoot->Leagues, LEAGUES);
            }
        }
    }}

    if (NULL != tFile) {
        sxm_tfile_close(tFile);
    }

    if (tql)
    {
        sxm_tql_statement_destroy(tql);
        tql = NULL;
    }
}

void phn_check_cfile(SXMMakePathCallback_t makePath)
{
    SXMCFileRootBlock root;
    int rc;
    char *buffer = NULL;
    SXMCFile *cfile = sxm_cfile_open_ro(PHN_SERVICE_NAME,
        PHN_CFILE_NAME, makePath);

    if (cfile == NULL)
    {
        PLOG_SDK("Failed to open Phonetics CFile");
        return;
    }

    switch (0) { default:
    {
        uint schema;
        size_t desc;

        rc = sxm_cfile_load_root(cfile, &root);
        if (rc != SXM_E_OK)
        {
            PLOG_SDK("Failed to load Phonetics CFile root block (%s)", sxm_sdk_format_result(rc));
            break;
        }

        rc = sxm_cfile_check_format(&root, PHN_SERVICE_NAME, &schema);
        if (rc != SXM_E_OK)
        {
            PLOG_SDK("Failed to check Phonetics CFile format (%s)", sxm_sdk_format_result(rc));
            break;
        }

        if (schema != PHN_CFILE_SCHEMA_VERSION)
        {
            PLOG_SDK("Unsupported schema version %u (expected %u)", schema,
                PHN_CFILE_SCHEMA_VERSION);
            break;
        }

        buffer = sxe_malloc(PHN_BUFFER_SIZE);
        if (buffer == NULL)
        {
            PLOG_SDK("Cannot allocate buffer");
            break;
        }

        desc = sxm_cfile_describe(&root, PHN_BUFFER_SIZE, buffer);
        if (desc <= 0)
        {
            PLOG_SDK("Failed to get CFile description");
            break;
        }

        DEBUG_SDK("%s", buffer);
    }}

    if (buffer != NULL)
    {
        sxe_free(buffer);
    }

    sxm_cfile_close(cfile, NULL);

    return;
}

#endif /* #ifdef SDKFILES_STANDALONE_BUILD */
