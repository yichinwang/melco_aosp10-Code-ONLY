/************************************************************************
 *                                                                      *
 *            Analyse the WBMD cycle file                               *
 *            ==========================                                *
 *                                                                      *
 *                                 Copyright 2013 Sirius XM Radio, Inc. *
 *                                                 All Rights Reserved. *
 *               Licensed Materials - Property of Sirius XM Radio, Inc. *
 *                                                                      *
 ************************************************************************/

#define DEBUG_TAG "wbmd"

#include <sxm_build.h>

#if (SXM_USE_WBMD && defined(SDKFILES_STANDALONE_BUILD))

#include "sdkfiles.h"
#define SDKFILES_BUILDER
#include <wbmd/sxm_wbmd_internal.h>
#include <wbmd/sxm_wbmd_cat_internal.h>
#include <wbmd/sxm_wbmd_ch_internal.h>
#include <wbmd/sxm_wbmd_cut_internal.h>
#include <wbmd/sxm_wbmd_evt_internal.h>
#include <wbmd/sxm_wbmd_pg_internal.h>
#include <wbmd/sxm_wbmd_seg_internal.h>
#include <wbmd/sxm_wbmd_ver_internal.h>
#undef SDKFILES_BUILDER

static const void* wbmd_cfile_open(const char *module, const char *file,
                                   const char *format, uint schema_ver,
                                   size_t size, SXMMakePathCallback_t makePath);
static void wbmd_show_def(const WbmdDefTable *def);

void wbmd_check_cfile_cat(SXMMakePathCallback_t makePath) {
    WbmdCatCycleData *cfiledata;
    cfiledata =
        (WbmdCatCycleData *) wbmd_cfile_open(SXM_WBMD_SERVICE_NAME,
                                             WBMD_CAT_CYCLE_FILE_NAME,
                                             WBMD_CAT_CYCLE_FILE_NAME,
                                             WBMD_CAT_CFILE_SCHEMA_VERSION,
                                             sizeof(*cfiledata), makePath);
    if (cfiledata != NULL) {
        int rc;

        /* SUPER CATEGORIES SECTION */
        DEBUG_SDK("Super Categories\n"
                  "----------------");
        rc = sxm_cfile_check(&cfiledata->sFileRoot, WBMD_CAT_SECTION_SUPER_CAT_TAB_OFFSET, FALSE);
        if (rc != 0) {
            const WbmdSuperCatTab *table =
                &cfiledata->p0.wbmdSuperCatTab[0];
            const WbmdSuperCatTab * const etable =
                &cfiledata->p0.wbmdSuperCatTab[ARRAY_SIZE(cfiledata->p0.wbmdSuperCatTab)];
            while (table < etable) {
                DEBUG_SDK("entryValid %3X, valid %3X, superCatId %3u, listOrder %3u\n"
                       "name '%s'\n"
                       "desc '%s'\n"
                       "txt1 '%s'\n"
                       "short name '%s'\n",
                    table->entryValid, table->valid,
                    (uint)table->catId, (uint)table->listOrder,
                    &table->catName[0], &table->catDesc[0],
                    &table->catTxt1[0], &table->catShortName[0]);
                ++table;
            }
        }
        else {
            WARN_SDK("Section #%d is corrupted", WBMD_CAT_SECTION_SUPER_CAT_TAB_OFFSET);
        }

        /* CATEGORIES SECTION */
        DEBUG_SDK("Categories\n"
                  "----------");
        rc = sxm_cfile_check(&cfiledata->sFileRoot, WBMD_CAT_SECTION_CAT_TAB_OFFSET, FALSE);
        if (rc != 0) {
            const WbmdCatTab *table =
                &cfiledata->p1.wbmdCatTab[0];
            const WbmdCatTab * const etable =
                &cfiledata->p1.wbmdCatTab[ARRAY_SIZE(cfiledata->p1.wbmdCatTab)];
            while (table < etable) {
                DEBUG_SDK("entryValid %3X, valid %3X, catId %3u, listOrder %3u\n"
                       "name '%s'\n"
                       "desc '%s'\n"
                       "txt1 '%s'\n"
                       "short name '%s'\n",
                    table->entryValid, table->valid,
                    (uint)table->catId, (uint)table->listOrder,
                    &table->catName[0], &table->catDesc[0],
                    &table->catTxt1[0], &table->catShortName[0]);
                ++table;
            }
        }
        else {
            WARN_SDK("Section #%d is corrupted", WBMD_CAT_SECTION_CAT_TAB_OFFSET);
        }

        /* SUPER CATEGORIES MEM SECTION */
        DEBUG_SDK("Super Categories Mem\n"
                  "--------------------");
        rc = sxm_cfile_check(&cfiledata->sFileRoot, WBMD_CAT_SECTION_SUPER_CAT_MEM_TAB_OFFSET, FALSE);
        if (rc != 0) {
            const WbmdSuperCatMemTab *table =
                &cfiledata->p2.wbmdSuperCatMemTab[0];
            const WbmdSuperCatMemTab * const etable =
                &cfiledata->p2.wbmdSuperCatMemTab[ARRAY_SIZE(cfiledata->p2.wbmdSuperCatMemTab)];
            while (table < etable) {
                size_t idx;
                DEBUG_SDK("entryValid %3X, valid %3X, superCatId %3u, catNum %3u\n"
                       "catIdList:",
                    table->entryValid, table->valid, (uint)table->superCatId, (uint)table->catNum);
                for (idx = 0; idx < ARRAY_SIZE(table->catIdList); ++idx) {
                    DEBUG_SDK("          %u", (uint)table->catIdList[idx]);
                }
                DEBUG_SDK("");
                ++table;
            }
        }
        else {
            WARN_SDK("Section #%d is corrupted", WBMD_CAT_SECTION_SUPER_CAT_MEM_TAB_OFFSET);
        }

        /* CATEGORIES MEM SECTION */
        DEBUG_SDK("Categories Mem\n"
                  "--------------");
        rc = sxm_cfile_check(&cfiledata->sFileRoot, WBMD_CAT_SECTION_CAT_MEM_TAB_OFFSET, FALSE);
        if (rc != 0) {
            const WbmdCatMemTab *table =
                &cfiledata->p3.wbmdCatMemTab[0];
            const WbmdCatMemTab *etable =
                &cfiledata->p3.wbmdCatMemTab[ARRAY_SIZE(cfiledata->p3.wbmdCatMemTab)];
            while (table < etable) {
                size_t idx;
                DEBUG_SDK("entryValid %3X, valid %3X, catId %3u, catNum %3u\n"
                       "sidList:",
                    table->entryValid, table->valid, table->catId, table->sidNum);
                for (idx = 0; idx < ARRAY_SIZE(table->sidList); ++idx) {
                    DEBUG_SDK("        %u", (uint)table->sidList[idx]);
                }
                DEBUG_SDK("");
                ++table;
            }
        }
        else {
            WARN_SDK("Section #%d is corrupted", WBMD_CAT_SECTION_CAT_MEM_TAB_OFFSET);
        }

        /* CATEGORIES DEF SECTION */
        DEBUG_SDK("Categories Def\n"
                  "--------------");
        rc = sxm_cfile_check(&cfiledata->sFileRoot, WBMD_CAT_SECTION_CAT_DEF_TAB_OFFSET, FALSE);
        if (rc != 0) {
            wbmd_show_def(&cfiledata->p4.wbmdCatDefTab[0]);
        }
        else {
            WARN_SDK("Section #%d is corrupted", WBMD_CAT_SECTION_CAT_DEF_TAB_OFFSET);
        }

        /* CATEGORIES MEM DEF SECTION */
        DEBUG_SDK("Categories Mem Def\n"
                  "------------------");
        rc = sxm_cfile_check(&cfiledata->sFileRoot, WBMD_CAT_SECTION_CAT_MEM_DEF_TAB_OFFSET, FALSE);
        if (rc != 0) {
            wbmd_show_def(&cfiledata->p5.wbmdCatMemDefTab[0]);
        }
        else {
            WARN_SDK("Section #%d is corrupted", WBMD_CAT_SECTION_CAT_MEM_DEF_TAB_OFFSET);
        }

        sxe_free(cfiledata);
    }
    return;
}

void wbmd_check_cfile_ch(SXMMakePathCallback_t makePath) {
    WbmdChCycleData *cfiledata;
    cfiledata =
        (WbmdChCycleData *) wbmd_cfile_open(SXM_WBMD_SERVICE_NAME,
                                            WBMD_CH_CYCLE_FILE_NAME,
                                            WBMD_CH_CYCLE_FILE_NAME,
                                            WBMD_CH_CFILE_SCHEMA_VERSION,
                                            sizeof(*cfiledata), makePath);
    if (cfiledata != NULL) {
        int rc;
        /* ENTRIES */
        DEBUG_SDK("Entries\n"
                  "-------");
        rc = sxm_cfile_check(&cfiledata->sFileRoot,
                        WBMD_CH_SECTION_CH_TAB_OFFSET, FALSE);
        if (rc != 0) {
            size_t set_idx;
            for (set_idx = 0U; set_idx < ARRAY_SIZE(cfiledata->p0.wbmdChTab); ++set_idx) {
                const SXM_WBMD_CHANNEL_ENTRY *entry =
                    &cfiledata->p0.wbmdChTab[set_idx].chn[0];
                const SXM_WBMD_CHANNEL_ENTRY * const eentry =
                    &cfiledata->p0.wbmdChTab[set_idx].chn[ARRAY_SIZE(cfiledata->p0.wbmdChTab[set_idx].chn)];
                DEBUG_SDK("Set #%u\n--------------------", (uint)set_idx);
                while (entry < eentry) {
                    size_t idx;
                    DEBUG_SDK("--- --- ---\n"
                        "valid %2X, sid %4u, chnNum %5u, xL %4u, chnListOrder %5u, chnPopularity %5u,\n"
                        "playOnSelect %3u, chnConType %3u, iRNavClass %3u, lang %3u, primaryCat %3u\n",
                        entry->valid, (uint)entry->sid, (uint)entry->chnNum, (uint)entry->xL,
                        (uint)entry->chnListOrder, (uint)entry->chnPopularity,
                        (uint)entry->playOnSelect, (uint)entry->chnConType,
                        (uint)entry->iRNavClass, (uint)entry->lang, (uint)entry->primaryCat);
                    DEBUG_SDK("aff2:");
                    for (idx = 0; idx < ARRAY_SIZE(entry->aff2); ++idx) {
                        DEBUG_SDK("     %u", (uint)entry->aff2[idx]);
                    }
                    DEBUG_SDK("\nname '%s'\n"
                        "desc '%s'\n"
                        "txt1 '%s'\n"
                        "short desc '%s'\n",
                        &entry->chnName[0], &entry->chnDesc[0],
                        &entry->chnTxt1[0], &entry->chnShortDesc[0]);
                    ++entry;
                }
            }
        }
        else {
            WARN_SDK("Section #%d is corrupted", WBMD_CH_SECTION_CH_TAB_OFFSET);
        }

        /* TABLE DEFINITION */
        DEBUG_SDK("Definition\n"
                  "----------");
        rc = sxm_cfile_check(&cfiledata->sFileRoot,
                             WBMD_CH_SECTION_CH_DEF_TAB_OFFSET, FALSE);
        if (rc != 0) {
            size_t idx;
            const SXM_WBMD_CHANNEL_HEADER *hdr = &cfiledata->p1.wbmdChDefTab[0].header;
            DEBUG_SDK("Header\n"
                   "valid %2X, maxBackSkip %3u, maxFwdSkip %3u, backSkipDur %3u, fwdSkipDur %3u"
                   "maxLovedSongsDur %3u, maxLovedSongCount %3u, recommendationValuesCount = %3u\n"
                   "recommendationValues = ",
                hdr->valid, (uint)hdr->maxBackSkip, (uint)hdr->maxFwdSkip,
                (uint)hdr->backSkipDur, (uint)hdr->fwdSkipDur,
                (uint)hdr->maxLovedSongsDur, (uint)hdr->maxLovedSongCount,
                (uint)hdr->recommendationValuesCount);
            for (idx = 0U; idx < ARRAY_SIZE(hdr->recommendationValues); ++idx) {
                DEBUG_SDK("                     %u", hdr->recommendationValues[idx]);
            }
            DEBUG_SDK("");
            wbmd_show_def(&cfiledata->p1.wbmdChDefTab[0].def);
        }
        else {
            WARN_SDK("Section #%d is corrupted", WBMD_CH_SECTION_CH_DEF_TAB_OFFSET);
        }
        sxe_free(cfiledata);
    }
    return;
}

void wbmd_check_cfile_cut(SXMMakePathCallback_t makePath) {
    WbmdCutCycleData *cfiledata;
    cfiledata =
        (WbmdCutCycleData *) wbmd_cfile_open(SXM_WBMD_SERVICE_NAME,
                                             WBMD_CUT_CYCLE_FILE_NAME,
                                             WBMD_CUT_CYCLE_FILE_NAME,
                                             WBMD_CUT_CFILE_SCHEMA_VERSION,
                                             sizeof(*cfiledata), makePath);
    if (cfiledata != NULL) {
        int rc = sxm_cfile_check(&cfiledata->sFileRoot,
                                 WBMD_CUT_SECTION_CUT_DEF_TAB_OFFSET, FALSE);
        if (rc != 0) {
            wbmd_show_def(&cfiledata->p0.wbmdCutDefTab[0]);
        }
        else {
            WARN_SDK("Section #%d is corrupted", WBMD_CUT_SECTION_CUT_DEF_TAB_OFFSET);
        }
        sxe_free(cfiledata);
    }
    return;
}

void wbmd_check_cfile_evt(SXMMakePathCallback_t makePath) {
    WbmdEvtCycleData *cfiledata;
    cfiledata =
        (WbmdEvtCycleData *) wbmd_cfile_open(SXM_WBMD_SERVICE_NAME,
                                             WBMD_EVT_CYCLE_FILE_NAME,
                                             WBMD_EVT_CYCLE_FILE_NAME,
                                             WBMD_EVT_CFILE_SCHEMA_VERSION,
                                             sizeof(*cfiledata), makePath);
    if (cfiledata != NULL) {
        int rc = sxm_cfile_check(&cfiledata->sFileRoot,
                                 WBMD_EVT_SECTION_DEF_OFFSET, FALSE);
        if (rc != 0) {
            wbmd_show_def(&cfiledata->p0.wbmdEvtDefTab[0]);
        }
        else {
            WARN_SDK("Section #%d is corrupted", WBMD_EVT_SECTION_DEF_OFFSET);
        }
        sxe_free(cfiledata);
    }
    return;
}

void wbmd_check_cfile_pg(SXMMakePathCallback_t makePath) {
    WbmdPgCycleData *cfiledata;
    cfiledata =
        (WbmdPgCycleData *) wbmd_cfile_open(SXM_WBMD_SERVICE_NAME,
                                            WBMD_PG_CYCLE_FILE_NAME,
                                            WBMD_PG_CYCLE_FILE_NAME,
                                            WBMD_PG_CFILE_SCHEMA_VERSION,
                                            sizeof(*cfiledata), makePath);
    if (cfiledata != NULL) {
        int rc = sxm_cfile_check(&cfiledata->sFileRoot,
                                 WBMD_PG_TABLE_0_OFFSET, FALSE);
        if (rc != 0) {
            wbmd_show_def(&cfiledata->p0.wbmdPgDefTab[0]);
        }
        else {
            WARN_SDK("Section #%d is corrupted", WBMD_PG_TABLE_0_OFFSET);
        }
        sxe_free(cfiledata);
    }
    return;
}

void wbmd_check_cfile_seg(SXMMakePathCallback_t makePath) {
    WbmdSegCycleData *cfiledata;
    cfiledata =
        (WbmdSegCycleData *) wbmd_cfile_open(SXM_WBMD_SERVICE_NAME,
                                             WBMD_SEG_CYCLE_FILE_NAME,
                                             WBMD_SEG_CYCLE_FILE_NAME,
                                             WBMD_SEG_CFILE_SCHEMA_VERSION,
                                             sizeof(*cfiledata), makePath);
    if (cfiledata != NULL) {
        int rc = sxm_cfile_check(&cfiledata->sFileRoot,
                                 WBMD_SEG_SECTION_SEG_DEF_TAB_OFFSET, FALSE);
        if (rc != 0) {
            wbmd_show_def(&cfiledata->p0.wbmdSegDefTab[0]);
        }
        else {
            WARN_SDK("Section #%d is corrupted", WBMD_SEG_SECTION_SEG_DEF_TAB_OFFSET);
        }
        sxe_free(cfiledata);
    }
    return;
}

void wbmd_check_cfile_ver(SXMMakePathCallback_t makePath) {
    WbmdVerCycleData *cfiledata;
    cfiledata =
        (WbmdVerCycleData *) wbmd_cfile_open(SXM_WBMD_SERVICE_NAME,
                                             WBMD_VER_CYCLE_FILE_NAME,
                                             WBMD_VER_CYCLE_FILE_NAME,
                                             WBMD_VER_CFILE_SCHEMA_VERSION,
                                             sizeof(*cfiledata), makePath);
    if (cfiledata != NULL) {
        int rc = sxm_cfile_check(&cfiledata->sFileRoot,
                                 WBMD_VER_SECTION_DEF_OFFSET, FALSE);
        if (rc != 0) {
            wbmd_show_def(&cfiledata->p1.wbmdVerDefTab[0]);
        }
        else {
            WARN_SDK("Section #%d is corrupted", WBMD_VER_SECTION_DEF_OFFSET);
        }

        rc = sxm_cfile_check(&cfiledata->sFileRoot, 
                             WBMD_VER_SECTION_TAB_OFFSET, FALSE);
        if (rc != 0) {
            const SXM_WBMD_VER *vers = &cfiledata->p0.wbmdVerTab[0].ver;
            DEBUG_SDK("Valid %2X\n"
                   "   Cat:     ver %5u,  mem-ver %5u, phon-ver %5u\n"
                   "    Ch:     ver %5u, phon-ver %5u\n"
                   "  City:     ver %5u, phon-ver %5u\n"
                   "League:     ver %5u, phon-ver %5u\n"
                   "  Team:     ver %5u, phon-ver %5u\n"
                   "  Logo: cat-ver %5u,   ch-ver %5u, scat-ver %5u\n",
                   (uint)vers->valid,
                   (uint)vers->catVer, (uint)vers->catMemVer, (uint)vers->catPhonVer,
                   (uint)vers->chVer, (uint)vers->chPhonVer,
                   (uint)vers->cityVer, (uint)vers->cityPhonVer,
                   (uint)vers->leagueVer, (uint)vers->leaguePhonVer,
                   (uint)vers->teamVer, (uint)vers->teamPhonVer,
                   (uint)vers->logoCatVer, (uint)vers->logoChVer, (uint)vers->logoSuperCatVer);
        }
        else {
            WARN_SDK("Section #%d is corrupted", WBMD_VER_SECTION_TAB_OFFSET);
        }
        sxe_free(cfiledata);
    }
    return;
}

static const void* wbmd_cfile_open(const char *module, const char *file,
                                   const char *format, uint schema_ver,
                                   size_t size, SXMMakePathCallback_t makePath)
{
    SXMCFile *cfile;
    void* cfiledata = NULL;
    const void *ret = NULL;

    switch (0) { default: {
        int rc;
        uint fileschema;
        SXMCFileValidationResult vc;
        /* Try to load the file */
        cfile = sxm_cfile_open_ro(module, file, makePath);
        if (NULL == cfile) {
            WARN_SDK("Failed to open CFile, module %s, file %s", module, file);
            break;
        }
        /* Load the cycle file */
        rc = sxm_cfile_alloc_and_load(cfile, size, (ptr*)&cfiledata);
        if (((size_t)rc * sizeof(SXMSector)) != size) {
            WARN_SDK("Failed read %u bytes (rc=%d)", (uint)size, rc);
            break;
        }
        /* validate cycle file data */
        vc = sxm_cfile_validate((SXMCFileRootBlock*)cfiledata);
        if (vc == SXM_CFILE_INVALID) {
            WARN_SDK("File is invalid, abort reading");
        }
        DEBUG_SDK("C-File is %s valid", ((vc == SXM_CFILE_FULLY_VALID) ? "fully" : "partially"));

        /* Check version and format */
        rc = sxm_cfile_check_format((SXMCFileRootBlock*)cfiledata, format, &fileschema);
        if (rc != SXM_E_OK) {
            WARN_SDK("Failed to check format/schema (%s)", sxm_sdk_format_result(rc));
            break;
        }
        DEBUG_SDK("Schema version %u", fileschema);
        if (schema_ver != fileschema) {
            WARN_SDK("Unsupported schema version %u", fileschema);
            break;
        }

        ret = cfiledata;
    }}

    if (ret != cfiledata) {
        sxe_free(cfiledata);
    }

    if (cfile != NULL) {
        sxm_cfile_close(cfile, NULL);
    }
    return ret;
}

static void wbmd_show_def(const WbmdDefTable *def) {
    uint idx;
    DEBUG_SDK("tdver %3u, ttime %5u, lbno %3u", (uint)def->tdver, (uint)def->ttime, (uint)def->lbno);
    for (idx = 0U; idx < def->lbno; ++idx) {
        const TdsLabel *lbl = &def->label[idx];
        DEBUG_SDK("[%3u] valid %u, lbid %3u, lbtype %3u, dtype %3u, lbsize %5u, lensize %3u, arraymax %5u, extcnt %5u",
            idx, lbl->valid, (uint)lbl->lbid, (uint)lbl->lbtype, (uint)lbl->dtype, (uint)lbl->lbsize,
            (uint)lbl->lensize, (uint)lbl->arraymax, (uint)lbl->extcnt);
    }
    return;
}

#endif /* #if (SXM_USE_WBMD && defined(SDKFILES_STANDALONE_BUILD)) */

