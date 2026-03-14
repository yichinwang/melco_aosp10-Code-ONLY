/******************************************************************************/
/*                Copyright (c) Sirius XM Satellite Radio, Inc.               */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Satellite Radio, Inc.      */
/******************************************************************************//**
 * \file sxm_audio_legacy.c
 * \author Sergey Morenkov
 * \date 01/16/2018
 *
 * Implements the Gen7 retrofit audio internal routines
 ************************************************************************/
#include <sxm_build.h>

#if (!SXM_USE_GEN8 && SXM_USE_WBMD_AUDIO)
#include "sxm_audio_internal.h"
#include <util/sxm_retrofit.h>
#include <wbmd/sxm_wbmd_cut_internal.h>
#include <wbmd/sxm_wbmd_cat_internal.h>
#include "sxm_hla_audio_incl.h"
#include <stdlib.h>

#define CALL_METHOD(method, ...) (method != NULL ? method(__VA_ARGS__) : SXM_E_UNSUPPORTED)

static int sxm_audio_retrofit_extract_channel_attributes(ushort sid, byte * attrib) {

    return CALL_METHOD(sxm_audio_wbmd_impl.extract_channel_attributes, sid, attrib);
}

static int idsid_entry_compare_id(const void * v1, const void * v2) {
    return (int)((SXMIdSid*)v1)->id - (int)((SXMIdSid*)v2)->id;
}

static int sxm_audio_retrofit_extract_category(byte category, SXMAudioCategoryObject *ret, BOOL subscribedSidOnlyFiter) {
    int rc;
    SXM_WBMD_CAT wcat;

    if (SXM_E_OK == (rc = sxm_audio_wbmd_impl.extract_category_wbmd(category, &wcat, subscribedSidOnlyFiter)) &&
        SXM_E_OK == (rc = sxm_retrofit_convert_wbmd_cat_to_legacy_cat(&wcat, &ret->cat))) {

        sxm_retrofit_convert_wbmd_cat_chlist_to_legacy_cat_chlist(&wcat, &ret->count, ret->idsid, ARRAY_SIZE(ret->idsid));
        qsort(ret->idsid, ret->count, sizeof(ret->idsid[0]), &idsid_entry_compare_id);
        ret->valid = 0;
    }

    return rc;
}

static int sxm_audio_retrofit_extract_category_list(SXMAudioCategoryList *ret, BOOL subscribedSidOnlyFiter) {
    int rc;
    SXMAudioCategoryListWbmd wret;
    SXM_WBMD_VER_CH chVer;

    if (SXM_E_OK == (rc = sxm_audio_wbmd_impl.extract_category_list_wbmd(&wret, subscribedSidOnlyFiter))) {

        uint i;
        STATIC_ASSERT(ARRAY_SIZE(ret->cat) >= ARRAY_SIZE(wret.catList.cat), insufficient_size_of_cat);

        ret->count = 0;
        for (i = 0; i < wret.catList.catNum; i++) {
            if (SXM_E_OK == sxm_retrofit_convert_wbmd_cat_to_legacy_cat(&wret.catList.cat[i], &ret->cat[ret->count])) {
                ret->count++;
            }
        }

        /* if there is a valid channel list then add all channels category */
        chVer.chTabState = 0;
        sxm_wbmd_ch_ver_extract(&chVer);
        if (chVer.chTabState == SXM_WBMD_TABLE_STATE_AVAIL) {
            /* must generate All Channels category, it is not sent over the air */
            memcpy(ret->cat[ret->count].catl, SXM_AUDIO_CAT_ALL_CHANNEL_NAME, sizeof(SXM_AUDIO_CAT_ALL_CHANNEL_NAME));
            memcpy(ret->cat[ret->count].catm, SXM_AUDIO_CAT_ALL_CHANNEL_NAME, sizeof(SXM_AUDIO_CAT_ALL_CHANNEL_NAME));
            memcpy(ret->cat[ret->count].cats, SXM_AUDIO_CAT_ALL_CHANNEL_NAME, sizeof(SXM_AUDIO_CAT_ALL_CHANNEL_NAME));
            ret->cat[ret->count].id = SXI_CATID_ALL_NUM;
            ret->count++;
        }
    }

    return rc;
}

static int sxm_audio_retrofit_extract_channel_list(byte category, SXMAudioChannelList *ret, BOOL subscribedSidOnlyFiter) {
    int rc;
    SXM_WBMD_CAT wcat;

    ret->count = 0;
    if (SXM_E_OK == (rc = sxm_audio_wbmd_impl.extract_category_wbmd(category, &wcat, subscribedSidOnlyFiter)) &&
        SXM_E_OK == (rc = sxm_retrofit_convert_wbmd_cat_chlist_to_legacy_cat_chlist(&wcat, &ret->count, ret->idsid, ARRAY_SIZE(ret->idsid)))) {

        qsort(ret->idsid, ret->count, sizeof(ret->idsid[0]), &idsid_entry_compare_id);
    }

    return rc;
}

static int chid_entry_compare_id(const void * v1, const void * v2) {
    return (int)((SXMChannelId*)v1)->id - (int)((SXMChannelId*)v2)->id;
}

static int sxm_audio_retrofit_extract_channel_id_list(byte category, SXMAudioChannelIdList *ret) {
    int rc;
    SXM_WBMD_CAT wcat;

    ret->count = 0;
    if (SXM_E_OK == (rc = sxm_audio_wbmd_impl.extract_category_wbmd(category, &wcat, FALSE))) {

        SXM_WBMD_CHANNEL_ENTRY * wch = (SXM_WBMD_CHANNEL_ENTRY *)sxe_malloc(wcat.sidNum * sizeof(wch[0]));

        if (wch != NULL) {
            UINT16 * sid_list = &wcat.sidList[0].sid;

            if (SXM_E_OK == (rc = sxm_wbmd_ch_entry_sidlist_extract(wcat.sidNum, sid_list, wch))) {
                uint i;

                STATIC_ASSERT(ARRAY_SIZE(ret->chn) >= ARRAY_SIZE(wcat.sidList), insufficient_size_of_chn);
                for (i = 0; i < wcat.sidNum; i++) {
                    byte attr;
                    if ((sxm_audio_retrofit_extract_channel_attributes(wch[i].sid, &attr) == SXM_E_OK) &&
                        ((attr & SXI_CHAN_ATTRIBUTE_NOT_AVAILABLE) == 0) && 
                        (((attr & SXI_CHAN_ATTRIBUTE_NOT_SUBSCRIBED) == 0) || (attr & SXI_CHAN_ATTRIBUTE_FREE_TO_AIR))) {

                        ret->chn[ret->count].id = wch[i].chnNum;
                        ret->chn[ret->count].sid = wch[i].sid;
                        ret->chn[ret->count].catid = ISBITSET(wch[i].valid, SXM_CH_PRIMARY_CAT_VALID) ? wch[i].primaryCat : 0;
                        ret->chn[ret->count].attr = attr;
                        ret->count++;
                    }
                }
            }
            sxe_free(wch);
            qsort(ret->chn, ret->count, sizeof(ret->chn[0]), &chid_entry_compare_id);
        }
        else {
            rc = SXM_E_NOMEM;
        }
    }

    return rc;
}

static int chidname_entry_compare_id(const void * v1, const void * v2) {
    return (int)((SXMChannelIdName*)v1)->id - (int)((SXMChannelIdName*)v2)->id;
}

static int sxm_audio_retrofit_extract_channel_id_name_list(byte category, SXMAudioChannelIdNameList *ret) {
    int rc;
    SXM_WBMD_CAT wcat;

    ret->count = 0;
    if (SXM_E_OK == (rc = sxm_audio_wbmd_impl.extract_category_wbmd(category, &wcat, FALSE))) {

        SXM_WBMD_CHANNEL_ENTRY * wch = (SXM_WBMD_CHANNEL_ENTRY *)sxe_malloc(wcat.sidNum * sizeof(wch[0]));

        if (wch != NULL) {
            UINT16 * sid_list = &wcat.sidList[0].sid;

            if (SXM_E_OK == (rc = sxm_wbmd_ch_entry_sidlist_extract(wcat.sidNum, sid_list, wch))) {
                uint i;

                STATIC_ASSERT(ARRAY_SIZE(ret->chn) >= ARRAY_SIZE(wcat.sidList), insufficient_size_of_chn);
                STATIC_ASSERT(sizeof(ret->chn[0].namel) >= sizeof(wch->chnName), insufficient_size_of_namel);
                for (i = 0; i < wcat.sidNum; i++) {
                    byte attr;
                    if ((sxm_audio_retrofit_extract_channel_attributes(wch[i].sid, &attr) == SXM_E_OK) &&
                        ((attr & SXI_CHAN_ATTRIBUTE_NOT_AVAILABLE) == 0) && 
                        (((attr & SXI_CHAN_ATTRIBUTE_NOT_SUBSCRIBED) == 0) || (attr & SXI_CHAN_ATTRIBUTE_FREE_TO_AIR))){

                        ret->chn[ret->count].id = wch[i].chnNum;
                        ret->chn[ret->count].sid = wch[i].sid;
                        ret->chn[ret->count].catid = ISBITSET(wch[i].valid, SXM_CH_PRIMARY_CAT_VALID) ? wch[i].primaryCat : 0;
                        ret->chn[ret->count].attr = attr;
                        if (ISBITSET(wch[i].valid, SXM_CH_NAME_VALID)) {
                            memcpy(ret->chn[ret->count].namel, wch[i].chnName, sizeof(wch[i].chnName));
                        }
                        else {
                            ret->chn[ret->count].namel[0] = 0;
                        }
                        ret->count++;
                    }
                }
            }
            sxe_free(wch);
            qsort(ret->chn, ret->count, sizeof(ret->chn[0]), &chidname_entry_compare_id);
        }
        else {
            rc = SXM_E_NOMEM;
        }
    }

    return rc;
}

static int sxm_audio_retrofit_extract_channel_category(ushort sid, byte * catid) {
    int rc;
    SXM_WBMD_CHANNEL_ENTRY wch;

    if (SXM_E_OK == (rc = sxm_wbmd_ch_entry_extract_sid(sid, &wch))) {
        if (ISBITSET(wch.valid, SXM_CH_PRIMARY_CAT_VALID)) {
            *catid = wch.primaryCat;
        }
        else {
            rc = SXM_E_NOENT;
        }
    }

    return rc;
}

static int sxm_audio_retrofit_sid_to_chno(ushort sid, ushort * chno) {

    return CALL_METHOD(sxm_audio_wbmd_impl.sid_to_chno, sid, chno);
}

static int sxm_audio_retrofit_chno_to_sid(ushort chno, ushort * sid) {

    return CALL_METHOD(sxm_audio_wbmd_impl.chno_to_sid, chno, sid);
}

static int sxm_audio_retrofit_extract_category_wbmd(byte category, SXM_WBMD_CAT *ret, BOOL subscribedSidOnlyFiter) {

    return CALL_METHOD(sxm_audio_wbmd_impl.extract_category_wbmd, category, ret, subscribedSidOnlyFiter);
}

static int sxm_audio_retrofit_extract_category_list_wbmd(SXMAudioCategoryListWbmd *ret, BOOL subscribedSidOnlyFiter) {

    return CALL_METHOD(sxm_audio_wbmd_impl.extract_category_list_wbmd, ret, subscribedSidOnlyFiter);
}

static int sxm_audio_retrofit_extract_channel_list_wbmd(byte category, SXMAudioChannelListWbmd *ret, BOOL subscribedSidOnlyFiter) {

    return CALL_METHOD(sxm_audio_wbmd_impl.extract_channel_list_wbmd, category, ret, subscribedSidOnlyFiter);
}

static int sxm_audio_retrofit_extract_channel_wbmd(ushort sid, SXMAudioChannelObjectWbmd *ret, BOOL subscribedSidOnlyFiter, UINT8 bckgnd) {

    return CALL_METHOD(sxm_audio_wbmd_impl.extract_channel_wbmd, sid, ret, subscribedSidOnlyFiter, bckgnd);
}

static int sxm_audio_retrofit_extract_content_wbmd(ushort sid, CACHE_TYPE_SPECIFIER metaType, SXMAudioContentObjectWbmd *ret, BOOL subscribedSidOnlyFiter, UINT8 bckgnd) {

    return CALL_METHOD(sxm_audio_wbmd_impl.extract_content_wbmd, sid, metaType, ret, subscribedSidOnlyFiter, bckgnd);
}

static int sxm_audio_retrofit_extract_cs_cur_play_info(ushort sid, uint pid, struct cs_cur_track_meta_info * info) {

    return CALL_METHOD(sxm_audio_wbmd_impl.extract_cs_cur_play_info, sid, pid, info);
}

static int sxm_audio_retrofit_extract_ir_cur_play_info(ushort sid, uint pid, struct ir_cur_playback_meta_info * info) {

    return CALL_METHOD(sxm_audio_wbmd_impl.extract_ir_cur_play_info, sid, pid, info);
}

static int sxm_audio_retrofit_extract_sf_cur_play_info(ushort sid, uint pid, struct sf_cur_playback_meta_info * info) {

    return CALL_METHOD(sxm_audio_wbmd_impl.extract_sf_cur_play_info, sid, pid, info);
}

static int sxm_audio_retrofit_extract_twn_cur_play_info(ushort sid, uint pid, struct twn_cur_playback_meta_info * info) {

    return CALL_METHOD(sxm_audio_wbmd_impl.extract_twn_cur_play_info, sid, pid, info);
}

static int sxm_audio_retrofit_extract_tm_cur_play_info(ushort sid, uint pid, struct tm_cur_playback_meta_info * info) {

    return CALL_METHOD(sxm_audio_wbmd_impl.extract_tm_cur_play_info, sid, pid, info);
}

static int sxm_audio_retrofit_extract_ts_cur_play_info(ushort sid, uint pid, struct ts_cur_track_meta_info * info) {

    return CALL_METHOD(sxm_audio_wbmd_impl.extract_ts_cur_play_info, sid, pid, info);
}

static int sxm_audio_retrofit_extract_track_info_wbmd(ushort sid, uint pid, SXMPad * pad, SXM_WBMD_CUT * cut, SXM_WBMD_PROGRAM * prog, SXM_WBMD_SEGMENT * seg) {

    return CALL_METHOD(sxm_audio_wbmd_impl.extract_track_info_wbmd, sid, pid, pad, cut, prog, seg);
}

static int sxm_audio_retrofit_extract_flash_ind(const SXMFlashStatus *ind, SXMFlashStatus *ret) {

    return CALL_METHOD(sxm_audio_wbmd_impl.extract_flash_ind, ind, ret);
}

static int sxm_audio_retrofit_extract_chmeta_ver(int *ret) {

    return CALL_METHOD(sxm_audio_wbmd_impl.extract_chmeta_ver, ret);
}

#define CALLBACK_EXISTS(member) (service->acbs->member != NULL)
#define CALLBACK(member, type, param) (CALLBACK_EXISTS(member) ? service->acbs->member(type, param) : (void)0)

/**************************************************/
/* WBMD events to Audio callbacks data structures */
/**************************************************/

typedef struct {
    unsigned int tabver;
    SXM_WBMD_CHANNEL ch;
} wbmdChData;

typedef struct {
    BOOL lineupCompleted;
    wbmdChData tables[2];
    wbmdChData * prev;
    wbmdChData * next;
} wbmdChAnalysisData;

typedef struct {
    unsigned int tabver;
    unsigned int memver;
    SXM_WBMD_ALL_CAT cat;
    SXM_WBMD_ALL_SUPERCAT supercat;
} wbmdCatData;

typedef struct {
    wbmdCatData tables[2];
    wbmdCatData * prev;
    wbmdCatData * next;
} wbmdCatAnalysisData;

typedef struct {
    wbmdChAnalysisData ch;
    wbmdCatAnalysisData cat;
} wbmdAnalysisData;

typedef struct {
    wbmdAnalysisData wbmdAnData;
    SXMAudioCallbacks * acbs;
} RETROFIT_IMPL;

static RETROFIT_IMPL * service;

static int audio_compare_wbmd_supercat_entries(const void * v1, const void * v2) {
    const SXM_WBMD_SUPERCAT * cat1 = (const SXM_WBMD_SUPERCAT *)v1;
    const SXM_WBMD_SUPERCAT * cat2 = (const SXM_WBMD_SUPERCAT *)v2;

    /* all invalid entries are bigger than valid ones; valid entries are ordered by super-cat id */
    uint value1 = (cat1->entryValid == SXM_WBMD_CAT_VALID ? cat1->superCatId : ((uint)(-1) >> 1));
    uint value2 = (cat2->entryValid == SXM_WBMD_CAT_VALID ? cat2->superCatId : ((uint)(-1) >> 1));

    return value1 < value2 ? -1 : (value1 > value2 ? 1 : 0);
}

static int audio_compare_wbmd_cat_entries(const void * v1, const void * v2) {
    const SXM_WBMD_CAT * cat1 = (const SXM_WBMD_CAT *)v1;
    const SXM_WBMD_CAT * cat2 = (const SXM_WBMD_CAT *)v2;

    /* all invalid entries are bigger than valid ones; valid entries are ordered by cat id */
    uint value1 = (cat1->entryValid == SXM_WBMD_CAT_VALID ? cat1->catId : ((uint)(-1) >> 1));
    uint value2 = (cat2->entryValid == SXM_WBMD_CAT_VALID ? cat2->catId : ((uint)(-1) >> 1));

    return value1 < value2 ? -1 : (value1 > value2 ? 1 : 0);
}

static int audio_compare_wbmd_channel_entries(const void * v1, const void * v2) {
    const SXM_WBMD_CHANNEL_ENTRY * ch1 = (const SXM_WBMD_CHANNEL_ENTRY *)v1;
    const SXM_WBMD_CHANNEL_ENTRY * ch2 = (const SXM_WBMD_CHANNEL_ENTRY *)v2;

    /* all invalid entries are bigger than valid ones; valid entries are ordered by sid */
    uint value1 = (ch1->valid ? ch1->sid : ((uint)(-1) >> 1));
    uint value2 = (ch2->valid ? ch2->sid : ((uint)(-1) >> 1));

    return value1 < value2 ? -1 : (value1 > value2 ? 1 : 0);
}

static void audio_retrofit_ch_update(int t, int v) {

    SXM_WBMD_VER_CH ch_ver;

    UNUSED_VAR(t);
    UNUSED_VAR(v);

    do {
        if (!CALLBACK_EXISTS(lineup) && !CALLBACK_EXISTS(navigation)) {
            /* not subscribed */
            break;
        }

        if (SXM_E_OK != sxm_wbmd_ch_ver_extract(&ch_ver)) {
            break;
        }

        if (ch_ver.chTabState != SXM_WBMD_TABLE_STATE_AVAIL) {
            /* not the actual set of tables */
            break;
        }

        if (service->wbmdAnData.ch.prev->tabver == ch_ver.chTabVer) {
            /* already analyzed */
            break;
        }

        if (SXM_E_OK != sxm_wbmd_ch_all_extract(&service->wbmdAnData.ch.next->ch)) {
            break;
        }

        /* analysis */
        {
            BOOL lineupCompleted = service->wbmdAnData.ch.lineupCompleted;
            size_t tbl_size = ARRAY_SIZE(service->wbmdAnData.ch.tables[0].ch.chn);
            SXM_WBMD_CHANNEL_ENTRY * prev = service->wbmdAnData.ch.prev->ch.chn;
            SXM_WBMD_CHANNEL_ENTRY * prev_end = prev + tbl_size;
            SXM_WBMD_CHANNEL_ENTRY * next = service->wbmdAnData.ch.next->ch.chn;
            SXM_WBMD_CHANNEL_ENTRY * next_end = next + tbl_size;

            /* sort extracted table to speed-up the analysis;
            previous table is either already sorted or empty */
            qsort(next, tbl_size, sizeof(*next), audio_compare_wbmd_channel_entries);

            /* analyze the table */
            while ((prev < prev_end && prev->valid != 0) || (next < next_end && next->valid != 0)) {

                int action;

                if (!(prev < prev_end && prev->valid != 0) || (next < next_end && next->valid != 0 && prev->sid > next->sid)) {
                    action = (lineupCompleted == TRUE) ? SXM_SXI_CHANNEL_ADDED : SXM_SXI_CHANNEL_UNKNOWN;
                    audio_sxi_callback_channel(RETROFIT_AUDIO_MODE, SXM_SXI_CHANNEL_PACK(action, (int)next->sid));
                    audio_sxi_callback_ext_channel(RETROFIT_AUDIO_MODE, (int)next->sid);
                    next++;

                } else if (!(next < next_end && next->valid != 0) || next->sid > prev->sid) {

                    action = (lineupCompleted == TRUE) ? SXM_SXI_CHANNEL_REMOVED : SXM_SXI_CHANNEL_UNKNOWN;
                    audio_sxi_callback_channel(RETROFIT_AUDIO_MODE, SXM_SXI_CHANNEL_PACK(action, (int)prev->sid));
                    prev++;

                } else {

                    UINT32 vdiff = prev->valid ^ next->valid;
                    UINT32 vboth = prev->valid & next->valid;

                    /* basic fields */
                    if (ISBITSET(vdiff, SXM_CH_NUMBER_VALID) || (ISBITSET(vboth, SXM_CH_NUMBER_VALID) && prev->chnNum != next->chnNum) ||
                        ISBITSET(vdiff, SXM_CH_PRIMARY_CAT_VALID) || (ISBITSET(vboth, SXM_CH_PRIMARY_CAT_VALID) && prev->primaryCat != next->primaryCat) ||
                        ISBITSET(vdiff, SXM_CH_NAME_VALID) || (ISBITSET(vboth, SXM_CH_NAME_VALID) && strcmp(prev->chnName, next->chnName) != 0)) {

                        action = (lineupCompleted == TRUE) ? SXM_SXI_CHANNEL_UDPATED : SXM_SXI_CHANNEL_UNKNOWN;
                        audio_sxi_callback_channel(RETROFIT_AUDIO_MODE, SXM_SXI_CHANNEL_PACK(action, (int)next->sid));
                    }

                    /* other fields */
                    if (ISBITSET(vdiff, SXM_CH_CONTENT_TYPE_VALID) || (ISBITSET(vboth, SXM_CH_CONTENT_TYPE_VALID) && prev->chnConType != next->chnConType) ||
                        ISBITSET(vdiff, SXM_CH_IR_NAV_CLASS_VALID) || (ISBITSET(vboth, SXM_CH_IR_NAV_CLASS_VALID) && prev->iRNavClass != next->iRNavClass) ||
                        ISBITSET(vdiff, SXM_CH_LANGUAGE_VALID) || (ISBITSET(vboth, SXM_CH_LANGUAGE_VALID) && prev->lang != next->lang) ||
                        ISBITSET(vdiff, SXM_CH_PLAY_ON_SEL_VALID) || (ISBITSET(vboth, SXM_CH_PLAY_ON_SEL_VALID) && prev->playOnSelect != next->playOnSelect) ||
                        ISBITSET(vdiff, SXM_CH_XL_VALID) || (ISBITSET(vboth, SXM_CH_XL_VALID) && prev->xL != next->xL) ||
                        ISBITSET(vdiff, SXM_CH_LIST_ORDER_VALID) || (ISBITSET(vboth, SXM_CH_LIST_ORDER_VALID) && prev->chnListOrder != next->chnListOrder) ||
                        ISBITSET(vdiff, SXM_CH_DESC_VALID) || (ISBITSET(vboth, SXM_CH_DESC_VALID) && prev->chnDesc != next->chnDesc) ||
                        ISBITSET(vdiff, SXM_CH_AFFINITY2_VALID) || (ISBITSET(vboth, SXM_CH_AFFINITY2_VALID) && memcmp(prev->aff2, next->aff2, sizeof(prev->aff2)) != 0) ||
                        ISBITSET(vdiff, SXM_CH_DESC_VALID) || (ISBITSET(vboth, SXM_CH_DESC_VALID) && strcmp(prev->chnDesc, next->chnDesc) != 0) ||
                        ISBITSET(vdiff, SXM_CH_TXT1_VALID) || (ISBITSET(vboth, SXM_CH_TXT1_VALID) && strcmp(prev->chnTxt1, next->chnTxt1) != 0) ||
                        ISBITSET(vdiff, SXM_CH_SHORT_DESC_VALID) || (ISBITSET(vboth, SXM_CH_SHORT_DESC_VALID) && strcmp(prev->chnShortDesc, next->chnShortDesc) != 0)) {

                        audio_sxi_callback_ext_channel(RETROFIT_AUDIO_MODE, (int)next->sid);
                    }

                    prev++;
                    next++;
                }
            }

            if (lineupCompleted == FALSE) {
                service->wbmdAnData.ch.lineupCompleted = TRUE;
                audio_sxi_callback_channel(RETROFIT_AUDIO_MODE, SXM_SXI_CHANNEL_PACK(SXM_SXI_CHANNEL_LINEUP, 0));
            }

            sxm_audio_do_callback_ext_metadata();
        }

        /* swap tables */
        {
            wbmdChData * tmp = service->wbmdAnData.ch.prev;
            service->wbmdAnData.ch.prev = service->wbmdAnData.ch.next;
            service->wbmdAnData.ch.next = tmp;

            service->wbmdAnData.ch.prev->tabver = ch_ver.chTabVer;
        }
    } while (FALSE);
}

static void audio_retrofit_cat_update(int t, int v) {

    SXM_WBMD_VER_CAT cat_ver;

    UNUSED_VAR(t);
    UNUSED_VAR(v);

    do {
        if (!CALLBACK_EXISTS(navigation)) {
            /* not subscribed */
            break;
        }

        if (SXM_E_OK != sxm_wbmd_cat_ver_extract(&cat_ver)) {
            break;
        }
        if (cat_ver.catTabState != SXM_WBMD_TABLE_STATE_AVAIL ||
            cat_ver.catMemTabState != SXM_WBMD_TABLE_STATE_AVAIL) {
            /* not the actual set of tables */
            break;
        }


        if (service->wbmdAnData.cat.prev->tabver == cat_ver.catTabVer &&
            service->wbmdAnData.cat.prev->memver == cat_ver.catMemTabVer) {
            /* already analyzed */
            break;
        }
        if (SXM_E_OK != sxm_wbmd_cat_all_extract_sat(&service->wbmdAnData.cat.next->cat) ||
            SXM_E_OK != sxm_wbmd_super_cat_all_extract(&service->wbmdAnData.cat.next->supercat)) {
            break;
        }

        /* analyzing super-categories */
        {
            size_t prev_size = service->wbmdAnData.cat.prev->supercat.superCatNum;
            SXM_WBMD_SUPERCAT * prev = service->wbmdAnData.cat.prev->supercat.cat;
            SXM_WBMD_SUPERCAT * prev_end = prev + prev_size;
            size_t next_size = service->wbmdAnData.cat.next->supercat.superCatNum;
            SXM_WBMD_SUPERCAT * next = service->wbmdAnData.cat.next->supercat.cat;
            SXM_WBMD_SUPERCAT * next_end = next + next_size;

            /* sort extracted table to speed-up the analysis;
            previous table is either already sorted or empty */
            qsort(next, next_size, sizeof(*next), audio_compare_wbmd_supercat_entries);

            /* analyze the table */
            while ((prev < prev_end && prev->entryValid == SXM_WBMD_CAT_VALID) || (next < next_end && next->entryValid == SXM_WBMD_CAT_VALID)) {

                if (!(prev < prev_end && prev->entryValid == SXM_WBMD_CAT_VALID) ||
                    (next < next_end && next->entryValid == SXM_WBMD_CAT_VALID && prev->superCatId > next->superCatId)) {

                    CALLBACK(navigation, SXM_AUDIO_CALLBACK_SUPER_CATEGORY, next->superCatId);
                    next++;

                } else if (!(next < next_end && next->entryValid == SXM_WBMD_CAT_VALID) || next->superCatId > prev->superCatId) {

                    CALLBACK(navigation, SXM_AUDIO_CALLBACK_SUPER_CATEGORY, prev->superCatId);
                    prev++;

                } else {

                    UINT16 vdiff = prev->valid ^ next->valid;
                    UINT16 vboth = prev->valid & next->valid;

                    if (ISBITSET(vdiff, SXM_CAT_SCAT_NAME_VALID) || (ISBITSET(vboth, SXM_CAT_SCAT_NAME_VALID) && strcmp(prev->superCatName, next->superCatName) != 0) ||
                        ISBITSET(vdiff, SXM_CAT_SCAT_DESC_VALID) || (ISBITSET(vboth, SXM_CAT_SCAT_DESC_VALID) && strcmp(prev->superCatDesc, next->superCatDesc) != 0) ||
                        ISBITSET(vdiff, SXM_CAT_SCAT_TXT1_VALID) || (ISBITSET(vboth, SXM_CAT_SCAT_TXT1_VALID) && strcmp(prev->superCatTxt1, next->superCatTxt1) != 0) ||
                        ISBITSET(vdiff, SXM_CAT_SCAT_SHORT_NAME_VALID) || (ISBITSET(vboth, SXM_CAT_SCAT_SHORT_NAME_VALID) && strcmp(prev->superCatShortName, next->superCatShortName) != 0) ||
                        ISBITSET(vdiff, SXM_CAT_SCAT_LIST_ORDER_VALID) || (ISBITSET(vboth, SXM_CAT_SCAT_LIST_ORDER_VALID) && prev->listOrder != next->listOrder) ||
                        prev->catNum != next->catNum || memcmp(prev->catList, next->catList, prev->catNum * sizeof(prev->catList[0]))) {

                        CALLBACK(navigation, SXM_AUDIO_CALLBACK_SUPER_CATEGORY, next->superCatId);
                    }

                    prev++;
                    next++;
                }
            }
        }

        /* analyzing categories */
        {
            size_t prev_size = service->wbmdAnData.cat.prev->cat.catNum;
            SXM_WBMD_CAT * prev = service->wbmdAnData.cat.prev->cat.cat;
            SXM_WBMD_CAT * prev_end = prev + prev_size;
            size_t next_size = service->wbmdAnData.cat.next->cat.catNum;
            SXM_WBMD_CAT * next = service->wbmdAnData.cat.next->cat.cat;
            SXM_WBMD_CAT * next_end = next + next_size;

            /* sort extracted table to speed-up the analysis;
            previous table is either already sorted or empty */
            qsort(next, next_size, sizeof(*next), audio_compare_wbmd_cat_entries);

            /* analyze the table */
            while ((prev < prev_end && prev->entryValid == SXM_WBMD_CAT_VALID) || (next < next_end && next->entryValid == SXM_WBMD_CAT_VALID)) {

                if (!(prev < prev_end && prev->entryValid == SXM_WBMD_CAT_VALID) ||
                    (next < next_end && next->entryValid == SXM_WBMD_CAT_VALID && prev->catId > next->catId)) {

                    audio_sxi_callback_category(RETROFIT_AUDIO_MODE, next->catId);
                    next++;

                } else if (!(next < next_end && next->entryValid == SXM_WBMD_CAT_VALID) || next->catId > prev->catId) {

                    /* no callback for removed category -- simulating legacy behavior */
                    prev++;

                } else {

                    UINT16 vdiff = prev->valid ^ next->valid;
                    UINT16 vboth = prev->valid & next->valid;

                    if (ISBITSET(vdiff, SXM_CAT_SCAT_NAME_VALID) || (ISBITSET(vboth, SXM_CAT_SCAT_NAME_VALID) && strcmp(prev->catName, next->catName) != 0) ||
                        ISBITSET(vdiff, SXM_CAT_SCAT_DESC_VALID) || (ISBITSET(vboth, SXM_CAT_SCAT_DESC_VALID) && strcmp(prev->catDesc, next->catDesc) != 0) ||
                        ISBITSET(vdiff, SXM_CAT_SCAT_TXT1_VALID) || (ISBITSET(vboth, SXM_CAT_SCAT_TXT1_VALID) && strcmp(prev->catTxt1, next->catTxt1) != 0) ||
                        ISBITSET(vdiff, SXM_CAT_SCAT_SHORT_NAME_VALID) || (ISBITSET(vboth, SXM_CAT_SCAT_SHORT_NAME_VALID) && strcmp(prev->catShortName, next->catShortName) != 0) ||
                        ISBITSET(vdiff, SXM_CAT_SCAT_LIST_ORDER_VALID) || (ISBITSET(vboth, SXM_CAT_SCAT_LIST_ORDER_VALID) && prev->listOrder != next->listOrder) ||
                        prev->sidNum != next->sidNum || memcmp(prev->sidList, next->sidList, prev->sidNum * sizeof(prev->sidList[0]))) {

                        audio_sxi_callback_category(RETROFIT_AUDIO_MODE, next->catId);
                    }

                    prev++;
                    next++;
                }
            }
        }

        /* swap tables */
        {
            wbmdCatData * tmp = service->wbmdAnData.cat.prev;
            service->wbmdAnData.cat.prev = service->wbmdAnData.cat.next;
            service->wbmdAnData.cat.next = tmp;

            service->wbmdAnData.cat.prev->tabver = cat_ver.catTabVer;
            service->wbmdAnData.cat.prev->memver = cat_ver.catMemTabVer;
        }

    } while (FALSE);
}

static void audio_retrofit_event_update(int t, int v) {
    const int sid = SXM_WBMD_PARSE_FIRST_PARAM(v);

    UNUSED_VAR(t);
    UNUSED_VAR(v);

    /* validate SID before using */
    if (sid < SXM_ARCH_NUM_SIDS) {
        CALLBACK(content, SXM_AUDIO_CALLBACK_EVENT_UPDATE, sid);
    }
}

static void audio_retrofit_cut_trigger_update(uint mref) {

    ushort sid = SXM_GET_MREF_WSID(mref);
    ushort chno;
    int rc;

    rc = sxm_audio_retrofit_sid_to_chno(sid, &chno);
    if (SXM_E_OK == rc) {
        /* simulate MetadataInd for HLA */
        MetadataInd ind;
        rc = sxm_retrofit_extract_pad_for_mref(mref, &ind.p);
        if (SXM_E_OK == rc) {
            ind.sid = sid;
            ind.id = chno;
            HLA_SEND(HLA_META_DATA_IND, ind);
        }
    }

    audio_ring_post(audio_sxi_callback_pad, RETROFIT_AUDIO_MODE, sid);
}

void sxm_audio_retrofit_callback(uint type, uint param) {

    /* filter out not interesting events */
    switch (type) {
    case SXM_WBMD_TYPE_CHN_UPDATED:
        audio_ring_post(audio_retrofit_ch_update, (int)type, (int)param);
        break;
    case SXM_WBMD_TYPE_CAT_UPDATED:
        audio_ring_post(audio_retrofit_cat_update, (int)type, (int)param);
        break;
    case SXM_WBMD_TYPE_EVT_UPDATED:
        audio_ring_post(audio_retrofit_event_update, (int)type, (int)param);
        break;
    case SXM_WBMD_TYPE_CUT_PLAY_NOW_SENT:
        audio_ring_post(audio_sxi_callback_pad, RETROFIT_AUDIO_MODE, SXM_GET_MREF_WSID(param));
        break;
    case SXM_WBMD_TYPE_PROGRAM_PLAY_NOW_SENT:
    case SXM_WBMD_TYPE_SEGMENT_PLAY_NOW_SENT:
    case SXM_WBMD_TYPE_ALL_PLAY_NOW_SENT:
        /* if in RETROFIT mode then ignore Program and Segment data as they are irrelevant */
        break;
    case SXM_WBMD_TYPE_CUT_TRIGGER_SENT:
        audio_retrofit_cut_trigger_update(param);
        break;
    case SXM_WBMD_TYPE_ALL_TRIGGER_SENT:
    case SXM_WBMD_TYPE_PROGRAM_TRIGGER_SENT:
    case SXM_WBMD_TYPE_SEGMENT_TRIGGER_SENT:
        /* if in RETROFIT mode then ignore Program and Segment data as they are irrelevant */
        break;
    case SXM_WBMD_TYPE_CUT_ARM_SENT:
        audio_ring_post(audio_sxi_callback_low, SXM_AUDIO_CALLBACK_LOOKAHEAD, SXM_GET_MREF_WSID(param));
        break;
    case SXM_WBMD_TYPE_PROGRAM_ARM_SENT:
    case SXM_WBMD_TYPE_SEGMENT_ARM_SENT:
        /* if in RETROFIT mode then ignore Program and Segment data as they are irrelevant */
        break;
    case SXM_WBMD_TYPE_SEGMENT_ARM_PEND:
        break;
    case SXM_WBMD_TYPE_PROGRAM_TRIGGER_PEND:
        break;
    case SXM_WBMD_TYPE_PROGRAM_ARM_PEND:
        break;
    default:
        break;
    }
}

static int sxm_audio_retrofit_initialize(void) {

    service = (RETROFIT_IMPL*)sxe_malloc(sizeof(*service));
    if (service == NULL) {
        return SXM_E_NOMEM;
    }

    service->acbs = sxm_audio_service()->acbs;

    service->wbmdAnData.ch.prev = &service->wbmdAnData.ch.tables[0];
    service->wbmdAnData.ch.next = &service->wbmdAnData.ch.tables[1];
    service->wbmdAnData.ch.prev->tabver = ~0u;
    service->wbmdAnData.ch.lineupCompleted = FALSE;
    service->wbmdAnData.cat.prev = &service->wbmdAnData.cat.tables[0];
    service->wbmdAnData.cat.next = &service->wbmdAnData.cat.tables[1];
    service->wbmdAnData.cat.prev->tabver = service->wbmdAnData.cat.prev->memver = ~0u;

    return SXM_E_OK;
}

static int sxm_audio_retrofit_destroy(void) {

    if (service != NULL) {
        sxe_free(service);
        service = NULL;
    }
    return SXM_E_OK;
}

const AUDIO_API_IMPL sxm_audio_retrofit_impl = {
    .initialize = sxm_audio_retrofit_initialize,
    .destroy = sxm_audio_retrofit_destroy,

    .extract_category = sxm_audio_retrofit_extract_category,
    .extract_category_list = sxm_audio_retrofit_extract_category_list,
    .extract_channel_list = sxm_audio_retrofit_extract_channel_list,
    .extract_channel_id_list = sxm_audio_retrofit_extract_channel_id_list,
    .extract_channel_id_name_list = sxm_audio_retrofit_extract_channel_id_name_list,

    .extract_chmeta_ver = sxm_audio_retrofit_extract_chmeta_ver,

    .extract_content = sxm_audio_extract_content_internal,
    .extract_channel_browse = sxm_audio_extract_channel_browse_internal,

    .extract_channel = sxm_retrofit_extract_ch_for_sid,
    .extract_pad = sxm_retrofit_extract_pad_for_sid,
    .extract_lapad = sxm_retrofit_extract_lapad_for_sid,
    .extract_channel_attributes = sxm_audio_retrofit_extract_channel_attributes,
    .extract_channel_category = sxm_audio_retrofit_extract_channel_category,
    .extract_now_playing_sid = sxm_audio_extract_now_playing_sid_internal,

    .extract_cs_cur_play_info = sxm_audio_retrofit_extract_cs_cur_play_info,
    .extract_ir_cur_play_info = sxm_audio_retrofit_extract_ir_cur_play_info,
    .extract_sf_cur_play_info = sxm_audio_retrofit_extract_sf_cur_play_info,
    .extract_twn_cur_play_info = sxm_audio_retrofit_extract_twn_cur_play_info,
    .extract_tm_cur_play_info = sxm_audio_retrofit_extract_tm_cur_play_info,
    .extract_ts_cur_play_info = sxm_audio_retrofit_extract_ts_cur_play_info,

    .extract_flash_ind = sxm_audio_retrofit_extract_flash_ind,

    .extract_track_info_wbmd = sxm_audio_retrofit_extract_track_info_wbmd,

    .sid_to_chno = sxm_audio_retrofit_sid_to_chno,
    .chno_to_sid = sxm_audio_retrofit_chno_to_sid,

    .extract_super_category_wbmd = sxm_wbmd_super_cat_extract,
    .extract_super_category_list_wbmd = sxm_wbmd_super_cat_all_extract,

    .extract_category_wbmd = sxm_audio_retrofit_extract_category_wbmd,
    .extract_category_list_wbmd = sxm_audio_retrofit_extract_category_list_wbmd,

    .extract_channel_list_wbmd = sxm_audio_retrofit_extract_channel_list_wbmd,
    .extract_channel_wbmd = sxm_audio_retrofit_extract_channel_wbmd,

    .extract_content_wbmd = sxm_audio_retrofit_extract_content_wbmd,
};

#endif
