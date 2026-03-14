/******************************************************************************/
/*                Copyright (c) Sirius XM Satellite Radio, Inc.               */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Satellite Radio, Inc.      */
/******************************************************************************//**
 * \file sxm_audio_legacy.c
 * \author Sergey Morenkov
 * \date 01/16/2018
 *
 * Implements the Gen7 wbmd audio internal routines
 ************************************************************************/
#include <sxm_build.h>

#if (!SXM_USE_GEN8 && SXM_USE_WBMD_AUDIO)
#include "sxm_audio_internal.h"
#include <wbmd/sxm_wbmd_internal.h>
#include <wbmd/sxm_wbmd_cut_internal.h>
#include <wbmd/sxm_wbmd_seg_internal.h>
#include <wbmd/sxm_wbmd_pg_internal.h>
#include <wbmd/sxm_wbmd_cat_internal.h>
#include <sxm_cclogo.h>
#include <sxm_pix.h>
#include <sxm_audio_mode_tracker_defs.h>
#include <sxm_cs_defs.h>
#include <sxm_ir_defs.h>
#include <sxm_sf_defs.h>
#include <sxm_twn_defs.h>
#include <sxm_tm_defs.h>
#include <sxm_ts_defs.h>
#include <util/sxm_retrofit.h>

static void sxm_wbmd_cat_filter_unsub_sid(SXM_WBMD_CAT *pCatInfo) {
    uint i, count;
    byte attr;

    /* filter out unsubscribed channels */
    count = pCatInfo->sidNum;
    pCatInfo->sidNum = 0;
    for (i = 0; i < count; i++) {
        if ((sxm_sxi_extract_channel_attributes(pCatInfo->sidList[i].sid, &attr) == SXM_E_OK) &&
             ((attr & SXI_CHAN_ATTRIBUTE_NOT_AVAILABLE) == 0) && 
             (((attr & SXI_CHAN_ATTRIBUTE_NOT_SUBSCRIBED) == 0) || (attr & SXI_CHAN_ATTRIBUTE_FREE_TO_AIR))){
            pCatInfo->sidList[pCatInfo->sidNum++].sid = pCatInfo->sidList[i].sid;
        }
    }
}

static int sxm_audio_wbmd_extract_category_wbmd(byte category, SXM_WBMD_CAT *ret, BOOL subscribedSidOnlyFiter) {
    int rc;

    if (SXM_E_OK == (rc = sxm_wbmd_cat_extract_sat(category, ret))) {
        if (subscribedSidOnlyFiter == TRUE) {
            sxm_wbmd_cat_filter_unsub_sid(ret);
        }
    }

    return rc;
}

static int sxm_audio_wbmd_extract_category_list_wbmd(SXMAudioCategoryListWbmd *ret, BOOL subscribedSidOnlyFiter) {
    int rc;

    if (SXM_E_OK == (rc = sxm_wbmd_cat_all_extract_sat(&ret->catList))) {
        /* filter if needed */
        if (subscribedSidOnlyFiter == TRUE) {
            uint i;
            for (i = 0; i < ret->catList.catNum; i++) {
                if (ret->catList.cat[i].entryValid) {
                    sxm_wbmd_cat_filter_unsub_sid(&(ret->catList.cat[i]));
                }
            }
        }
    }

    return rc;
}


static int sxm_audio_wbmd_extract_channel_list_wbmd(byte category, SXMAudioChannelListWbmd *ret, BOOL subscribedSidOnlyFiter) {
    int rc;
    SXM_WBMD_VER_CH ver;

    if ((category == 0) || ((category > SXM_WBMD_CAT_MAX_NUM) && (category != SXM_WBMD_CAT_ALL_NUM))) {
        rc = SXM_E_INVAL;
    }
    else if (SXM_E_OK == (rc = sxm_wbmd_ch_ver_extract(&ver))) {
        if (SXM_WBMD_TABLE_STATE_NOT_AVAIL == ver.chTabState) {
            if (category == SXM_WBMD_CAT_ALL_NUM) {
                /* All Channels category always has at least channel 0 
                   We allow to extract it even before received Channels Table*/

                /* Clearing channels info and attributes */
                memset(&(ret->attribInfo), 0, sizeof(ret->attribInfo));
                memset(&(ret->channelInfo), 0, sizeof(ret->channelInfo));
                /* Extracting just channel 0 */
                rc = sxm_wbmd_ch_entry_extract_sid(0, &ret->channelInfo.chn[0]);
                if (rc == SXM_E_OK) {
                    rc = sxm_sxi_extract_channel_attributes(0, &ret->attribInfo[0].attrib);
                    if (rc == SXM_E_OK) {
                        ret->attribInfo[0].bAttribValid = TRUE;
                    }
                }
            }
            else {
                rc = SXM_E_NOENT;
            }
        }
        /* Virtual channel 0 is NOT returned by sxm_wbmd_ch_all_extract()
         * Hence, adding it manually. */
        else if ((SXM_E_OK == (rc = sxm_wbmd_ch_all_extract(&ret->channelInfo))) &&
                ((SXM_E_OK == (rc = sxm_wbmd_ch_entry_extract_sid(0, &ret->channelInfo.chn[0]))))) {

            uint i;
            /* go through channel list */
            for (i = 0; i < ARRAY_SIZE(ret->channelInfo.chn); i++) {
                /* check if channel is in category */
                if ((category == SXM_WBMD_CAT_ALL_NUM) || (category == ret->channelInfo.chn[i].primaryCat)) {
                    if (ret->channelInfo.chn[i].valid != 0) {

                        if ((sxm_sxi_extract_channel_attributes(ret->channelInfo.chn[i].sid, &ret->attribInfo[i].attrib) == SXM_E_OK)) {
                            ret->attribInfo[i].bAttribValid = TRUE;
                        }
                        else {
                            ret->attribInfo[i].bAttribValid = FALSE;
                        }

                        /* check if filtering for subsribed only channels */
                        if (subscribedSidOnlyFiter) {
                            if ((ret->attribInfo[i].bAttribValid) &&
                                ((ret->attribInfo[i].attrib & SXI_CHAN_ATTRIBUTE_NOT_AVAILABLE) == 0) &&
                                (((ret->attribInfo[i].attrib & SXI_CHAN_ATTRIBUTE_NOT_SUBSCRIBED) == 0) || (ret->attribInfo[i].attrib & SXI_CHAN_ATTRIBUTE_FREE_TO_AIR))) {
                                // channel is good leave in list
                            }
                            else {
                                memset(&ret->channelInfo.chn[i], 0, sizeof(ret->channelInfo.chn[0]));
                                memset(&ret->attribInfo[i], 0, sizeof(ret->attribInfo[0]));
                            }
                        }
                    }
                    else {
                        ret->attribInfo[i].bAttribValid = FALSE;
                    }
                }
                else {
                    memset(&ret->channelInfo.chn[i], 0, sizeof(ret->channelInfo.chn[0]));
                    memset(&ret->attribInfo[i], 0, sizeof(ret->attribInfo[0]));
                }
            }
        }
    }

    return rc;
}

#if (SXM_USE_CCLOGO)
static void sxm_audio_wbmd_extract_cclogo_image_valid(logoTypes type, ushort id, UINT8 bckgnd, ccLogoImage * ret, BOOL * ret_valid) {

    if (ret != NULL && sxm_cclogo_extract_image(type, id, (logoBckgndTypes)bckgnd, ret) == SXM_E_OK) {
        *ret_valid = TRUE;
    }
}
#endif

static int sxm_audio_wbmd_extract_channel_wbmd(ushort sid, SXMAudioChannelObjectWbmd *ret, BOOL subscribedSidOnlyFiter, UINT8 bckgnd) {
    int rc;
    SXM_WBMD_SUPERCATID_LIST scatList;

    if (SXM_E_OK == (rc = sxm_wbmd_ch_extract_channel_attributes(sid, &ret->attribInfo.attrib))) {
        ret->attribInfo.bAttribValid = TRUE;
    } else {
        ret->attribInfo.bAttribValid = FALSE;
    }

    /* check if filtering for subscribed only channels */
    if (subscribedSidOnlyFiter) {
        if((ret->attribInfo.bAttribValid) &&
            ((ret->attribInfo.attrib & SXI_CHAN_ATTRIBUTE_NOT_AVAILABLE) == 0) &&
            (((ret->attribInfo.attrib & SXI_CHAN_ATTRIBUTE_NOT_SUBSCRIBED) == 0) || (ret->attribInfo.attrib & SXI_CHAN_ATTRIBUTE_FREE_TO_AIR))) {
            // ok to proceed with extraction
        } else {
            rc = SXM_E_NOENT;
        }
    }

    if (SXM_E_OK == rc &&
       (rc = sxm_wbmd_ch_header_extract(&ret->chHeader)) == SXM_E_OK &&
       (rc = sxm_wbmd_ch_entry_extract_sid(sid, &ret->chEntry)) == SXM_E_OK) {

        /* assume no images */
        ret->bChanLogoValid = ret->bCatLogoValid = ret->bScatLogoValid = FALSE;
    }

#if (SXM_USE_CCLOGO)
    if (SXM_E_OK == rc) {
        sxm_audio_wbmd_extract_cclogo_image_valid(SXM_CCLOGO_CHANNEL_TABLE, sid, bckgnd, ret->pChanLogo, &ret->bChanLogoValid);
        sxm_audio_wbmd_extract_cclogo_image_valid(SXM_CCLOGO_CATEGORY_TABLE, ret->chEntry.primaryCat, bckgnd, ret->pCatLogo, &ret->bCatLogoValid);
        if (ret->pScatLogo && (sxm_wbmd_cat_get_supercat_id_extract(ret->chEntry.primaryCat, &scatList) == SXM_E_OK)) {
            sxm_audio_wbmd_extract_cclogo_image_valid(SXM_CCLOGO_SUPER_CATEGORY_TABLE, scatList.superCatId[0], bckgnd, ret->pScatLogo, &ret->bScatLogoValid);
        }
    }
#endif

    return rc;
}

static void sxm_audio_wbmd_extract_cut_valid(ushort sid, CACHE_TYPE_SPECIFIER metaType, SXM_WBMD_CUT * ret, BOOL * valid) {
    SXM_WBMD_MREF_NOTIFICATION mrefNotif;

    if (ret != NULL &&
        sxm_wbmd_cut_not_extract_by_sid(sid, metaType, &mrefNotif) == SXM_E_OK &&
        sxm_wbmd_cut_extract(mrefNotif.mRef, ret) == SXM_E_OK) {

        *valid = TRUE;
    }
    else {
        *valid = FALSE;
    }
}

static void sxm_audio_wbmd_extract_seg_valid(ushort sid, CACHE_TYPE_SPECIFIER metaType, SXM_WBMD_SEGMENT * ret, BOOL * valid) {
    SXM_WBMD_MREF_NOTIFICATION mrefNotif;

    if (ret != NULL &&
        sxm_wbmd_seg_not_extract_by_sid(sid, metaType, &mrefNotif) == SXM_E_OK &&
        sxm_wbmd_seg_for_mref_extract(mrefNotif.mRef, ret) == SXM_E_OK) {

        *valid = TRUE;
    }
    else {
        *valid = FALSE;
    }
}

static void sxm_audio_wbmd_extract_pg_valid(ushort sid, CACHE_TYPE_SPECIFIER metaType, SXM_WBMD_PROGRAM * ret, BOOL * valid) {
    SXM_WBMD_MREF_NOTIFICATION mrefNotif;

    if (ret != NULL &&
        sxm_wbmd_pg_not_extract_by_sid(sid, metaType, &mrefNotif) == SXM_E_OK &&
        sxm_wbmd_pg_for_mref_extract(mrefNotif.mRef, ret) == SXM_E_OK) {

        *valid = TRUE;
    }
    else {
        *valid = FALSE;
    }
}

static int sxm_audio_wbmd_extract_content_wbmd(ushort sid, CACHE_TYPE_SPECIFIER metaType, SXMAudioContentObjectWbmd *ret, BOOL subscribedSidOnlyFiter, UINT8 bckgnd) {
    int rc;

    if (SXM_E_OK == (rc = sxm_audio_wbmd_extract_channel_wbmd(sid, &ret->ch, subscribedSidOnlyFiter, bckgnd))) {

        sxm_audio_wbmd_extract_cut_valid(sid, metaType, ret->pCut, &ret->bCutValid);
        sxm_audio_wbmd_extract_seg_valid(sid, metaType, ret->pSeg, &ret->bSegValid);
        sxm_audio_wbmd_extract_pg_valid(sid, metaType, ret->pProg, &ret->bProgValid);

        sxm_audio_wbmd_extract_cut_valid(sid, SXM_ARM_CACHE, ret->pCutLA, &ret->bCutLAValid);
        sxm_audio_wbmd_extract_seg_valid(sid, SXM_ARM_CACHE, ret->pSegLA, &ret->bSegLAValid);
        sxm_audio_wbmd_extract_pg_valid(sid, SXM_ARM_CACHE, ret->pProgLA, &ret->bProgLAValid);

#if SXM_USE_PIX
        ret->bPixValid = FALSE;
        if (ret->pPix != NULL) {
            SXM_WBMD_CUT localCut;
            SXM_WBMD_CUT * cut = ret->pCut;
            BOOL cutValid;

            if (cut != NULL) {
                cutValid = ret->bCutValid;
            }
            else {
                cut = &localCut;
                sxm_audio_wbmd_extract_cut_valid(sid, metaType, cut, &cutValid);
            }

            if (cutValid && ISBITSET(cut->valid, SXM_WBMD_CUT_PID_VALID) &&
                SXM_E_OK == sxm_pix_extract_image(sid, cut->pid, ret->pPix)) {
                ret->bPixValid = TRUE;
            }
        }
#endif
    }
    else if (rc == SXM_E_INVAL) {
        /* Invalid channel do not have any content, so changing return code to SXM_E_NOENT */
        rc = SXM_E_NOENT;
    }

    return rc;
}

static int sxm_audio_wbmd_extract_now_playing_sid(ushort * sid) {
    return sxm_wbmd_extract_now_playing_sid_internal(sid);
}

static int sxm_audio_wbmd_extract_track_info_wbmd(ushort sid, uint pid, SXMPad* p, SXM_WBMD_CUT* cut, SXM_WBMD_PROGRAM* prog, SXM_WBMD_SEGMENT* seg) {

    int rc;
    SXM_WBMD_CUT local_cut;
    SXM_WBMD_CUT * pcut = cut != NULL ? cut : &local_cut;
    UINT32 assocPGmRef = 0;
    UINT32 assocSGmRef = 0;

    pcut->valid = 0;
    sxm_wbmd_get_cut_info(sid, pid, pcut, &assocPGmRef, &assocSGmRef);
    if (pcut->valid != 0) {

        if (p != NULL) {
            sxm_retrofit_convert_cut_to_legacy_pad(pcut, p);
        }

        if (prog != NULL) {
            prog->valid = 0;
            if (assocPGmRef != 0) {
                sxm_wbmd_get_prg_info(sid, assocPGmRef, prog);
            }
        }

        if (seg != NULL) {
            seg->valid = 0;
            if (assocSGmRef != 0) {
                sxm_wbmd_get_seg_info(sid, assocSGmRef, seg);
            }
        }

        rc = SXM_E_OK;
    }
    else {
        rc = SXM_E_NOENT;
    }

    return rc;
}

static int sxm_audio_wbmd_extract_cs_cur_play_info(ushort sid, uint pid, struct cs_cur_track_meta_info* info) {

    int rc;

    rc = sxm_retrofit_extract_chbas_for_sid(sid, &info->cb);
    if (SXM_E_OK == rc) {
        rc = sxm_audio_wbmd_extract_track_info_wbmd(sid, pid, &info->p, info->pWbmdCutInfo, info->pWbmdProgInfo, info->pWbmdSegInfo);
    }

    if (SXM_E_OK != rc) {
        /* wbmd extraction failure, extract from sxi */
        rc = sxm_sxi_extract_pad_chn_scan(&info->p, &info->cb);
        if (SXM_E_OK == rc) {
            if (info->pWbmdCutInfo != NULL) {
                info->pWbmdCutInfo->valid = 0;
            }
            if (info->pWbmdProgInfo != NULL) {
                info->pWbmdProgInfo->valid = 0;
            }
            if (info->pWbmdSegInfo != NULL) {
                info->pWbmdSegInfo->valid = 0;
            }
        }
    }

    return rc;
}

static int sxm_audio_wbmd_extract_cur_play_info(ushort sid, uint pid, SXMTrackIdStatus* is, SXMChannel* c,
                                                SXMPad* p, SXM_WBMD_CUT* cut, SXM_WBMD_PROGRAM* prog, SXM_WBMD_SEGMENT* seg) {
    int rc;

    rc = sxm_retrofit_extract_ch_for_sid(sid, c);
    if (SXM_E_OK == rc) {
        rc = sxm_audio_wbmd_extract_track_info_wbmd(sid, pid, p, cut, prog, seg);
    }

    if (SXM_E_OK == rc) {
        rc = sxm_sxi_extract_ir_cur_play_info(is, NULL, NULL);
    }
    else {
        /* wbmd extraction failure, extract from sxi */
        rc = sxm_sxi_extract_ir_cur_play_info(is, c, p);
        if (SXM_E_OK == rc) {
            if (cut != NULL) {
                cut->valid = 0;
            }
            if (prog != NULL) {
                prog->valid = 0;
            }
            if (seg != NULL) {
                seg->valid = 0;
            }
        }
    }

    return rc;
}

static int sxm_audio_wbmd_extract_ir_cur_play_info(ushort sid, uint pid, struct ir_cur_playback_meta_info * info) {

    return sxm_audio_wbmd_extract_cur_play_info(sid, pid, &info->is, &info->c, &info->p, info->pWbmdCutInfo, info->pWbmdProgInfo, info->pWbmdSegInfo);
}

static int sxm_audio_wbmd_extract_sf_cur_play_info(ushort sid, uint pid, struct sf_cur_playback_meta_info * info) {

    return sxm_audio_wbmd_extract_cur_play_info(sid, pid, &info->is, &info->c, &info->p, info->pWbmdCutInfo, info->pWbmdProgInfo, info->pWbmdSegInfo);
}

static int sxm_audio_wbmd_extract_twn_cur_play_info(ushort sid, uint pid, struct twn_cur_playback_meta_info * info) {

    return sxm_audio_wbmd_extract_cur_play_info(sid, pid, &info->is, &info->c, &info->p, info->pWbmdCutInfo, info->pWbmdProgInfo, info->pWbmdSegInfo);
}

static int sxm_audio_wbmd_extract_tm_cur_play_info(ushort sid, uint pid, struct tm_cur_playback_meta_info * info) {

    return sxm_audio_wbmd_extract_cur_play_info(sid, pid, &info->is, &info->c, &info->p, info->pWbmdCutInfo, info->pWbmdProgInfo, info->pWbmdSegInfo);
}

static int sxm_audio_wbmd_extract_ts_cur_play_info(ushort sid, uint pid, struct ts_cur_track_meta_info * info) {

    return sxm_audio_wbmd_extract_cur_play_info(sid, pid, &info->is, &info->c, &info->p, info->pWbmdCutInfo, info->pWbmdProgInfo, info->pWbmdSegInfo);
}

static int sxm_audio_wbmd_extract_flash_ind(const SXMFlashStatus *ind, SXMFlashStatus *ret) {

    int rc;
    SXMChannel channel;

    rc = sxm_retrofit_extract_ch_for_sid(ind->sid, &channel);
    if (SXM_E_OK == rc) {
        /* Copy channel data */
        ret->channel = channel.id;
        ret->chattr = channel.attr;
        strncpy(ret->namel, channel.namel, SXM_CHAN_NAME_LONG_MAX);
        /* Ensure string ending */
        ret->namel[SXM_CHAN_NAME_LONG_MAX - 1] = '\0';
        strncpy(ret->namem, channel.namem, SXM_CHAN_NAME_MED_MAX);
        /* Ensure string ending */
        ret->namem[SXM_CHAN_NAME_MED_MAX - 1] = '\0';
        strncpy(ret->names, channel.names, SXM_CHAN_NAME_SHORT_MAX);
        /* Ensure string ending */
        ret->names[SXM_CHAN_NAME_SHORT_MAX - 1] = '\0';

        /* Copy data form incoming ind */
        ret->eventdata = ind->eventdata;
        ret->eventid = ind->eventid;
        ret->pid = ind->pid;
        ret->sid = ind->sid;
        ret->status = ind->status;
        ret->type = ind->type;
    }

    return rc;
}

static int sxm_audio_wbmd_extract_chmeta_ver(int * ret) {

    SXM_WBMD_VER_CH version;
    int rc = sxm_wbmd_ch_ver_extract(&version);

    if (rc == SXM_E_OK && (version.chTabState == SXM_WBMD_TABLE_STATE_AVAIL))
    {
        *ret = version.chTabVer;
    }
    else
    {
        rc = SXM_E_NOENT;
    }
    return rc;
}

const AUDIO_API_IMPL sxm_audio_wbmd_impl = {
    .extract_channel = sxm_retrofit_extract_ch_for_sid,
    .extract_channel_attributes = sxm_wbmd_ch_extract_channel_attributes,
    .extract_now_playing_sid = sxm_audio_wbmd_extract_now_playing_sid,

    .extract_chmeta_ver = sxm_audio_wbmd_extract_chmeta_ver,

    .extract_cs_cur_play_info = sxm_audio_wbmd_extract_cs_cur_play_info,
    .extract_ir_cur_play_info = sxm_audio_wbmd_extract_ir_cur_play_info,
    .extract_sf_cur_play_info = sxm_audio_wbmd_extract_sf_cur_play_info,
    .extract_twn_cur_play_info = sxm_audio_wbmd_extract_twn_cur_play_info,
    .extract_tm_cur_play_info = sxm_audio_wbmd_extract_tm_cur_play_info,
    .extract_ts_cur_play_info = sxm_audio_wbmd_extract_ts_cur_play_info,
    .extract_flash_ind = sxm_audio_wbmd_extract_flash_ind,

    .extract_track_info_wbmd = sxm_audio_wbmd_extract_track_info_wbmd,

    .sid_to_chno = sxm_wbmd_ch_entry_extract_channel_value,
    .chno_to_sid = sxm_wbmd_ch_entry_extract_sid_value,

    .extract_super_category_wbmd = sxm_wbmd_super_cat_extract,
    .extract_super_category_list_wbmd = sxm_wbmd_super_cat_all_extract,

    .extract_category_wbmd = sxm_audio_wbmd_extract_category_wbmd,
    .extract_category_list_wbmd = sxm_audio_wbmd_extract_category_list_wbmd,

    .extract_channel_list_wbmd = sxm_audio_wbmd_extract_channel_list_wbmd,
    .extract_channel_wbmd = sxm_audio_wbmd_extract_channel_wbmd,

    .extract_content_wbmd = sxm_audio_wbmd_extract_content_wbmd,
};

#endif
