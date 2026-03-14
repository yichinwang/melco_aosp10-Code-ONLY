/************************************************************************
 *                                                                      *
 *            Build and Analyse the sports file                         *
 *            =================================                         *
 *                                                                      *
 *                                 Copyright 2013 Sirius XM Radio, Inc. *
 *                                                 All Rights Reserved. *
 *               Licensed Materials - Property of Sirius XM Radio, Inc. *
 *                                                                      *
 *    analyse sports cfile                                              *
 *                                                                      *
 ************************************************************************/

#define DEBUG_TAG "sports"

#include "sdkfiles.h"

 /** NB: TO BE SURE THAT ALL INTERNAL DATA STRUCTURES AND MACROSES ARE THE SAME **/
#define SDKFILES_BUILDER
#include <sports/sxm_sports_internal.h>
#undef SDKFILES_BUILDER

#define SPORTS_BUFFER_SIZE (4000U)

#ifdef SDKFILES_STANDALONE_BUILD
void sports_check_cfile(SXMMakePathCallback_t makePath) {
    char *buffer = NULL;

    SXMCFile *cfile = sxm_cfile_open_ro(SPORTS_SERVICE_NAME,
        SPORTS_CFILE_NAME, makePath);
    if (cfile == NULL)
    {
        PLOG_SDK("Failed to open Sports CFile");
        return;
    }

    switch (0) {
    default:
    {
        SXMCFileRootBlock root;
        uint i, j, schema;
        ushort ix;
        SportSection *ss = NULL;
        AffiliationSection *as = NULL;
        STableSection *ts = NULL;
        int rc;
        char *tmpbuf;
        size_t desc;

        rc = sxm_cfile_load_root(cfile, &root);
        if (rc != SXM_E_OK) {
            PLOG_SDK("Failed to load Sports CFile root block (%s)", sxm_sdk_format_result(rc));
            break;
        }

        rc = sxm_cfile_check_format(&root, SPORTS_SERVICE_NAME, &schema);
        if (rc != SXM_E_OK) {
            PLOG_SDK("Failed to check Sports CFile format (%s)", sxm_sdk_format_result(rc));
            break;
        }

        if (schema != SPORTS_CFILE_SCHEMA_VERSION) {
            PLOG_SDK("Unsupported schema version %u (expected %u)", schema,
                SPORTS_CFILE_SCHEMA_VERSION);
            break;
        }

        buffer = sxe_malloc(SPORTS_BUFFER_SIZE);
        if (buffer == NULL) {
            PLOG_SDK("Cannot allocate buffer");
            break;
        }

        desc = sxm_cfile_describe(&root, SPORTS_BUFFER_SIZE, buffer);
        if (desc <= 0) {
            PLOG_SDK("Failed to get CFile description");
            break;
        }

        DEBUG_SDK("%s", buffer);

        DEBUG_SDK("\nSport Definitions");
        DEBUG_SDK("=================");

        rc = sxm_cfile_alloc_and_load_section(cfile, &root,
            SPORTS_SECTION_SPORTS, (void**)&ss);
        if (rc != SXM_E_OK) {
            PLOG_SDK("Failed to load section %d (%s)",
                     SPORTS_SECTION_SPORTS,
                     sxm_sdk_format_result(rc));
            break;
        }

        DEBUG_SDK(" Id  Ix             Sport       Tables");
        tmpbuf = buffer;
        buffer[0] = '\0';
        for (i = 0; i < 256; i++) {
            ix = ss->map[i];
            if (ix < 32) {
                for (j = 0; (j < ss->sport[ix].tno) && (j < 16); j++) {
                    rc = sxm_snprintf(tmpbuf, (size_t)((int)SPORTS_BUFFER_SIZE -
                        (tmpbuf - buffer)), "%2d ",
                        ss->sport[ix].tables[j]);
                    if (rc < 0) {
                        break;
                    }

                    if (((int)SPORTS_BUFFER_SIZE -
                        (tmpbuf - buffer)) <= rc)
                    {
                        // overflow
                        break;
                    }

                    tmpbuf += rc;
                }

                if (rc < 0) {
                    PLOG_SDK("Failed to print sport tables");
                    break;
                }
                *tmpbuf = '\0';

                DEBUG_SDK(" %2d: %2u %20s   %s", i, ix, ss->sport[ix].name,
                    buffer);
            }
        }

        sxe_free(ss);
        ss = NULL;

        DEBUG_SDK("\nAffiliations");
        DEBUG_SDK("==========");

        rc = sxm_cfile_alloc_and_load_section(cfile, &root,
            SPORTS_SECTION_AFFS, (void**)&as);
        if (rc != SXM_E_OK) {
            PLOG_SDK("Failed to load section %d (%s)",
                     SPORTS_SECTION_AFFS,
                     sxm_sdk_format_result(rc));
            break;
        }

        DEBUG_SDK("   Id    Ix   GMI AFID SPID Ver Parent Level Root  Name");

        for (i = 0; i < 1024; i++) {
            ix = as->map[i];
            if (ix < 256) {
                DEBUG_SDK(" %4d: %4u %5d %4d %4d %3d %6d %5d %4d  %s", i, ix,
                    as->aff[ix].global, as->aff[ix].afid, as->aff[ix].spid,
                    as->aff[ix].ver, as->aff[ix].parentid, as->aff[ix].level,
                    as->aff[ix].rootid,
                    as->aff[ix].name);
            }
        }

        DEBUG_SDK("\nSaved Tables");
        DEBUG_SDK("============");

        for (i = 0; i < 256; i++) {
            if (as->aff[i].name[0]) {
                DEBUG_SDK("    %s", as->aff[i].name);
                for (j = 0; j < 17; j++) {
                    SportsTable *t = &as->aff[i].schedule[j];
                    if (t->tabno != 0xffff) {
                        DEBUG_SDK("        S[%2d]: %2d %4d %4d %6d "
                            "%d %d %8d %08x %d", j,
                            t->tabno, t->heapix, t->size, t->epoch, t->season,
                            t->offset, (uint)t->timeStamp, t->crc, t->inuse);
                    }
                }
                for (j = 0; j < 24; j++) {
                    SportsTable *t = &as->aff[i].others[j];
                    if (t->tabno != 0xffff) {
                        DEBUG_SDK("        O[%2d]: %2d %4d %4d %6d %d %d %8d"
                            " %08x %d", j, t->tabno, t->heapix, t->size,
                            t->epoch, t->season, t->offset, (uint)t->timeStamp,
                            t->crc, t->inuse);
                    }
                }
            }
        }

        sxe_free(as);
        as = NULL;

        DEBUG_SDK("\nTables");
        DEBUG_SDK("======");

        rc = sxm_cfile_alloc_and_load_section(cfile, &root,
            SPORTS_SECTION_TABLES, (void**)&ts);
        if (rc != SXM_E_OK) {
            PLOG_SDK("Failed to load section %d (%s)",
                     SPORTS_SECTION_TABLES,
                     sxm_sdk_format_result(rc));
            break;
        }

        for (i = 0; i < 1024; i++) {
            ix = ts->map[i];
            if (ix < 64) {
                STable *t = &ts->table[ix];

                DEBUG_SDK("%3d: %3u  Type %d Version %d", i, ix, t->tclass,
                    t->ver);
                for (j = 0; (j < t->lc) && (j < 64); j++) {
                    DEBUG_SDK("    %2d:  %2d %d %2d %d %d %6d %s", j,
                        t->l[j].lbid, t->l[j].dtype, t->l[j].lbtype,
                        t->l[j].dmod, t->l[j].prio, t->l[j].lbsize,
                        t->l[j].text);
                }
            }
        }

        sxe_free(ts);
        ts = NULL;
    }}

    if (buffer != NULL) {
        sxe_free(buffer);
    }

    sxm_cfile_close(cfile, NULL);
}
#endif /* #ifdef SDKFILES_STANDALONE_BUILD */
