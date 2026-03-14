/******************************************************************************/
/*                Copyright (c) Sirius XM Satellite Radio, Inc.               */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Satellite Radio, Inc.      */
/******************************************************************************//**
 * \file sxm_audio_legacy.c
 * \author Sergey Morenkov
 * \date 01/16/2018
 *
 * Implements the Gen7 legacy audio internal routines
 ************************************************************************/
#include <sxm_build.h>

#if (!SXM_USE_GEN8)
#include "sxm_audio_internal.h"
#include <sxm_cs_defs.h>
#include <sxm_ir_defs.h>
#include <sxm_sf_defs.h>
#include <sxm_twn_defs.h>
#include <sxm_tm_defs.h>
#include <sxm_ts_defs.h>

static int sxm_audio_legacy_extract_category(byte category, SXMAudioCategoryObject *ret, BOOL subscribedSidOnlyFiter) {
    int rc, sid;
    byte attr;
    uint i, j, k, bits[BITS_FOR_MAX_AUD_CH];
    ushort temp_sid, temp_id;

    /* populate pointer with object data and get the channels in the category */
    if (SXM_E_OK == (rc = sxm_sxi_extract_category(category, &ret->cat)) &&
        SXM_E_OK == sxm_sxi_extract_channel_map(bits, category)) {

        /* for each channel check if category bit is set */
        for (sid = 0, ret->count = 0; sid < SXI_SP_MAX_SID_CNT; sid++) {
            if (BITP(bits, sid)) {
                /* get the channel attributes */
                /* Is the channel available ? */
                if((sxm_sxi_extract_channel_attributes(sid,&attr) == SXM_E_OK) &&
                    ((attr & SXI_CHAN_ATTRIBUTE_NOT_AVAILABLE) == 0) &&
                    ((FALSE == subscribedSidOnlyFiter) || (((attr & SXI_CHAN_ATTRIBUTE_NOT_SUBSCRIBED) == 0) || (attr & SXI_CHAN_ATTRIBUTE_FREE_TO_AIR)))) {
                        /* channel is subscribed and channel is available */
                        ret->idsid[ret->count++].sid = (ushort) sid;
                }
            }
        }

        /* Is there at least one channel in the channel lineup ? */
        if(ret->count > 0) {

            /* step 1: lets get the channel number for the given sid */
            for (i = 0; i < ret->count; i++)
                    ret->idsid[i].id = sxm_sxi_sid_to_chno(ret->idsid[i].sid);

            /* lets sort the channel number list from low to high */
            for(i = 0; i < (ret->count - 1); i++) {
                for(j = i + 1; j < ret->count; j++) {
                    if(ret->idsid[j].id < ret->idsid[i].id) {
                        temp_id = ret->idsid[i].id;
                        temp_sid = ret->idsid[i].sid;
                        ret->idsid[i].id = ret->idsid[j].id;
                        ret->idsid[i].sid = ret->idsid[j].sid;
                        ret->idsid[j].id = temp_id;
                        ret->idsid[j].sid = temp_sid;
                    }
                }
            }

            /* lets check if there is for any zero sids */
            for( i = 1; i < ret->count; i++) {

                /* Is it vaild channel ? */
                if((ret->idsid[i].sid == 0) || (ret->idsid[i].id == 0)) {
                    /* lets remove this channel or block of channels from the lineup */
                    /* search for the next non-zero sid channel */
                    for( j = i + 1; j < ret->count; j++) {
                        /* find the next non zero sid or non zero channnel */
                        if((ret->idsid[j].sid != 0) && (ret->idsid[j].id != 0)) {

                            /* found the first non-zero sid and non-zero channel  */
                            for(k = i; k < ret->count - (j - i); k++)
                                ret->idsid[k] = ret->idsid[k + (j - i)];

                            /* found a non-zero SID and moving up the channels */
                            break;
                        }
                    }

                    /* there a couple less channel */
                    ret->count -= j - i;
                }
            }
        }
    }

    ret->valid = 0;

    /* Was there at least one channel found in this category ? */
    if(rc != SXM_E_OK){
        ret->cat.id = 0;
        ret->count = 0;
    }

    return rc;
}

static int sxm_audio_legacy_extract_category_list(SXMAudioCategoryList *ret, BOOL subscribedSidOnlyFiter) {
    int rc, sid;
    byte category, attr;
    uint bits[BITS_FOR_MAX_AUD_CH];
    uint map[SXM_CATEGORY_MAP_SIZE];

    /* for roboustness, intialize the category map */
    ret->count = 0;

    /* get category data */
    if((rc = sxm_sxi_extract_category_map(map)) == SXM_E_OK){

        /* verify the category - this there at least one channel in each category */
        for( category = 0; category < SXI_CATID_MAX_NUM; category++) {

            /* Is there a category ? */
            if(BITP(map, category)) {
                /* Is there at least one channel in this category ? */
                if (sxm_sxi_extract_channel_map(bits, category) == SXM_E_OK) {

                    /* for each channel check if category bit is set */
                    for (sid = 0; sid < SXI_SP_MAX_SID_CNT; sid++) {
                        /* Is the channel in the line up ? */
                        /* get the channel attributes */
                        /* Is the channel available ? */
                        if ((BITP(bits, sid)) &&
                            (sxm_sxi_extract_channel_attributes(sid,&attr) == SXM_E_OK) &&
                            ((attr & SXI_CHAN_ATTRIBUTE_NOT_AVAILABLE) == 0) &&
                            ((FALSE == subscribedSidOnlyFiter) || (((attr & SXI_CHAN_ATTRIBUTE_NOT_SUBSCRIBED) == 0) || (attr & SXI_CHAN_ATTRIBUTE_FREE_TO_AIR)))) {

                            /* there  is at least one subscribe and available channel */
                            if (sxm_sxi_extract_category(category, &(ret->cat[ret->count])) == SXM_E_OK) {
                                ret->count++;
                            }
                            break;
                        }
                    }
                }
            }
        }

        /* lets check if "all channel" category */
        if(sxm_sxi_extract_category(SXI_CATID_ALL_NUM, &(ret->cat[ret->count]))== SXM_E_OK)
            ret->count++;

        /* Is there a least one category present ? */
        if(ret->count == 0) {
            rc = SXM_E_NOENT;
        }
    }

    return rc;
}

static int sxm_audio_legacy_extract_channel_list(byte category, SXMAudioChannelList *ret, BOOL subscribedSidOnlyFiter) {
    int rc;
    ushort sid;
    byte attr;
    ushort temp_sid, temp_id;
    uint i, j, bits[BITS_FOR_MAX_AUD_CH];

    ret->count = 0;
    if (SXM_E_OK == (rc = sxm_sxi_extract_channel_map(bits, category))) {
        /* for each channel check if category bit is set */
        for (sid = 0; sid < ARRAY_SIZE(ret->idsid); sid++) {
            if (BITP(bits, sid)) {
                /* get the channel attributes */
                /* Is the channel available ? */
                if ((sxm_sxi_extract_channel_attributes(sid, &attr) == SXM_E_OK) &&
                    ((attr & SXI_CHAN_ATTRIBUTE_NOT_AVAILABLE) == 0) &&
                    ((FALSE == subscribedSidOnlyFiter) || (((attr & SXI_CHAN_ATTRIBUTE_NOT_SUBSCRIBED) == 0) || (attr & SXI_CHAN_ATTRIBUTE_FREE_TO_AIR)))){
                    /* channel is subscribed and channel is available */
                    ret->idsid[ret->count++].sid = sid;
                }
            }
        }

        /* Is there at least one channel in the channel lineup ? */
        if (ret->count > 0) {
            uint startindex = 0;

            /* step 1: lets get the channel number for the given sid */
            for (i = 0; i < ret->count; i++)
                ret->idsid[i].id = sxm_sxi_sid_to_chno(ret->idsid[i].sid);

            /* lets sort the channel number list from low to high */
            for (i = 0; i < (ret->count - 1); i++) {
                for (j = (ushort)(i + 1); j < ret->count; j++) {
                    if ((ret->idsid[j].id < ret->idsid[i].id) ||
                        ((ret->idsid[j].id == 0) && (ret->idsid[j].sid < ret->idsid[i].sid))) {
                        temp_id = ret->idsid[i].id;
                        temp_sid = ret->idsid[i].sid;
                        ret->idsid[i].id = ret->idsid[j].id;
                        ret->idsid[i].sid = ret->idsid[j].sid;
                        ret->idsid[j].id = temp_id;
                        ret->idsid[j].sid = temp_sid;
                    }
                }
            }

            if (ret->idsid[0].sid == 0) {
                /* If we have SID 0 in our list then we need to skip it while
                scrubbing the list of channels from unsubscribed/unavailable
                ones. Since the list was just sorted, SID 0 could only be
                the first one */
                startindex = 1;
            }

            /* lets check if there is for any zero sids */
            for (i = startindex; i < ret->count; i++) {

                /* Is it vaild channel ? */
                if ((ret->idsid[i].sid == 0) || (ret->idsid[i].id == 0)) {
                    /* lets remove this channel or block of channels from the lineup */
                    /* search for the next non-zero sid channel */
                    for (j = i + 1; j < ret->count; j++) {
                        /* find the next non zero sid or non zero channnel */
                        if ((ret->idsid[j].sid != 0) && (ret->idsid[j].id != 0)) {
                            uint k;

                            /* found the first non-zero sid and non-zero channel  */
                            for (k = i; k < (ret->count - (j - i)); k++)
                                ret->idsid[k] = ret->idsid[k + (j - i)];

                            /* found a non-zero SID and moving up the channels */
                            break;
                        }
                    }

                    /* there a couple less channel */
                    ret->count = (ret->count - (j - i));
                }
            }
        }

        /* Is there at least one channel ? */
        if (ret->count == 0) {
            rc = SXM_E_NOENT;
        }
    }

    return rc;
}

static int sxm_audio_legacy_extract_channel_id_list(byte category, SXMAudioChannelIdList *ret) {
    int rc;
    ushort temp_sid, temp_id;
    uint i, j, k, bits[BITS_FOR_MAX_AUD_CH];

    /* for roboustness, intialize the count */
    ret->count = 0;

    /* extract the available sids in the lineup */
    rc = sxm_sxi_extract_channel_map(bits, category);

    /* there at least one entry ? */
    if (rc == SXM_E_OK) {

        /* for each channel check if sid bit is set */
        for (i = 0, k = 0; i < SXI_SP_MAX_SID_CNT; i++) {
            if (BITP(bits, i))
                ret->chn[k++].sid = (ushort) i;
        }

        /* populate channel lineup count */
        ret->count = (ushort)k;

        /* Is there at least one channel in the channel lineup ? */
        if (ret->count > 0) {
            ushort startindex = 0;

            /* step 1: lets get the channel number for the given sid */
            for (i = 0; i < ret->count; i++)
                    ret->chn[i].id = sxm_sxi_sid_to_chno(ret->chn[i].sid);

            /* lets sort the channel number list from low to high */
            for (i = 0; i < (uint)(ret->count - 1); i++) {
                for (j = i + 1U; j < ret->count; j++) {
                    if ((ret->chn[j].id < ret->chn[i].id) ||
                        ((ret->chn[j].id == 0) && (ret->chn[j].sid < ret->chn[i].sid))) {
                        temp_id = ret->chn[i].id;
                        temp_sid = ret->chn[i].sid;
                        ret->chn[i].id = ret->chn[j].id;
                        ret->chn[i].sid = ret->chn[j].sid;
                        ret->chn[j].id = temp_id;
                        ret->chn[j].sid = temp_sid;
                    }
                }
            }

            if (ret->chn[0].sid == 0) {
                /* If we have SID 0 in our list then we need to skip it while 
                   scrubbing the list of channels from unsubscribed/unavailable
                   ones. Since the list was just sorted, SID 0 could only be 
                   the first one */
                startindex = 1;
            }

            /* lets get complete channel ID structure which includes
                        the attribute and reference category */
            for (i = startindex; i < ret->count; i++) {
                sxm_sxi_extract_channel_id(ret->chn[i].sid, &(ret->chn[i]));
                /* Is the channel unsubscribed ? */
                /* Is the channel unavailable ? */
                if ((ret->chn[i].attr & SXI_CHAN_ATTRIBUTE_NOT_AVAILABLE) ||
                    ((ret->chn[i].attr & SXI_CHAN_ATTRIBUTE_NOT_SUBSCRIBED) && ((ret->chn[i].attr & SXI_CHAN_ATTRIBUTE_FREE_TO_AIR) == 0)))  {
                    /* channel is either unsubscribed or not available */
                    ret->chn[i].sid = 0;
                    ret->chn[i].id = 0;
                }
            }

            /* lets check if there is for any zero sids */
            for (i = startindex; i < ret->count; i++) {

                /* Is it vaild channel ? */
                if ((ret->chn[i].sid == 0) || (ret->chn[i].id == 0)) {
                    /* lets remove this channel or block of channels from the lineup */
                    /* search for the next non-zero sid channel */
                    for (j = i + 1; j < ret->count; j++) {
                        /* find the next non zero sid or non zero channnel */
                        if ((ret->chn[j].sid != 0) && (ret->chn[j].id != 0)) {

                            /* found the first non-zero sid and non-zero channel  */
                            for (k = i; k < (ret->count - (j - i)); k++)
                                ret->chn[k] = ret->chn[k + (j - i)];

                            /* found a non-zero SID and moving up the channels */
                            break;
                        }
                    }

                    /* there are couple less channels */
                    ret->count = (ushort)(ret->count - (j - i));
                }
            }
        }
    }

    /* Is there at least one channel ? */
    if (ret->count == 0) {
        rc = SXM_E_NOENT;
    }

    return rc;
}

static int sxm_audio_legacy_extract_channel_id_name_list(byte category, SXMAudioChannelIdNameList *ret) {
    int rc;
    ushort i, j, k, temp_sid, temp_id;
    uint bits[BITS_FOR_MAX_AUD_CH];

    /* for roboustness, intialize the count */
    ret->count = 0;

    /* extract the available sids in the lineup */
    rc = sxm_sxi_extract_channel_map(bits, category);

    /* there at least one entry ? */
    if (rc == SXM_E_OK) {

        /* for each channel check if sid bit is set */
        for (i = 0, j = 0; i < SXI_SP_MAX_SID_CNT; i++) {
            if (BITP(bits, i))
                ret->chn[j++].sid = (ushort)i;
        }

        /* populate channel lineup count */
        ret->count = j;

        /* Is there at least one channel in the channel lineup ? */
        if (ret->count > 0) {
            ushort startindex = 0;

            /* step 1: lets get the channel number for the given sid */
            for (i = 0; i < ret->count; i++)
                ret->chn[i].id = sxm_sxi_sid_to_chno(ret->chn[i].sid);

            /* lets sort the channel number list from low to high */
            for (i = 0; i < (ret->count - 1); i++) {
                for (j = (ushort)(i + 1); j < ret->count; j++) {
                    if ((ret->chn[j].id < ret->chn[i].id) ||
                        ((ret->chn[j].id == 0) && (ret->chn[j].sid < ret->chn[i].sid))) {
                        temp_id = ret->chn[i].id;
                        temp_sid = ret->chn[i].sid;
                        ret->chn[i].id = ret->chn[j].id;
                        ret->chn[i].sid = ret->chn[j].sid;
                        ret->chn[j].id = temp_id;
                        ret->chn[j].sid = temp_sid;
                    }
                }
            }

            if (ret->chn[0].sid == 0) {
                /* If we have SID 0 in our list then we need to skip it while
                scrubbing the list of channels from unsubscribed/unavailable
                ones. Since the list was just sorted, SID 0 could only be
                the first one */
                startindex = 1;
            }

            /* lets get complete channel ID structure which includes
                        the attribute and reference category */
            for (i = startindex; i < ret->count; i++) {
                sxm_sxi_extract_channel_id_name(ret->chn[i].sid, &(ret->chn[i]));
                /* Is the channel unsubscribed ? */
                /* Is the channel unavailable ? */
                if ((ret->chn[i].attr &SXI_CHAN_ATTRIBUTE_NOT_AVAILABLE) ||
                    ((ret->chn[i].attr & SXI_CHAN_ATTRIBUTE_NOT_SUBSCRIBED) && ((ret->chn[i].attr & SXI_CHAN_ATTRIBUTE_FREE_TO_AIR) == 0))) {
                    /* channel is either unsubscribed or not available */
                    ret->chn[i].sid = 0;
                    ret->chn[i].id = 0;
                }
            }

            /* lets check if there is for any zero sids */
            for (i = startindex; i < ret->count; i++) {

                /* Is it vaild channel ? */
                if ((ret->chn[i].sid == 0) || (ret->chn[i].id == 0)) {
                    /* lets remove this channel or block of channels from the lineup */
                    /* search for the next non-zero sid channel */
                    for (j = (ushort)(i + 1); j < ret->count; j++) {
                        /* find the next non zero sid or non zero channnel */
                        if ((ret->chn[j].sid != 0) && (ret->chn[j].id != 0)) {

                            /* found the first non-zero sid and non-zero channel  */
                            for (k = i; k < (ret->count - (j - i)); k++)
                                ret->chn[k] = ret->chn[k + (j - i)];

                            /* found a non-zero SID and moving up the channels */
                            break;
                        }
                    }

                    /* there a couple less channel */
                    ret->count = (ushort)(ret->count - (j - i));
                }
            }
        }
    }

    /* Is there at least one channel ? */
    if (ret->count == 0) {
        rc = SXM_E_NOENT;
    }

    return rc;
}

static int sxm_audio_legacy_chno_to_sid(ushort chno, ushort * sid) {
    int rc;

    if (chno == 0) {
        *sid = 0;
        rc = SXM_E_OK;
    }
    else {
        *sid = sxm_sxi_chno_to_sid(chno);
        rc = (0 == *sid) ? SXM_E_NOENT : SXM_E_OK;
    }

    return rc;
}

static int sxm_audio_legacy_set_category(byte id, SXMAudioSetCategoryObject *set) {

    return sxm_sxi_usercat_cfg(id, set->catl, set->sids);
}

static int sxm_audio_legacy_extract_channel(ushort sid, SXMChannel *ret) {

    return sxm_sxi_extract_channel(sid, ret);
}

static int sxm_audio_legacy_extract_pad(ushort sid, SXMPad *ret) {

    return sxm_sxi_extract_pad(sid, ret);
}

static int sxm_audio_legacy_extract_lapad(ushort sid, SXMLAPad *ret) {

    return sxm_sxi_extract_la_pad(sid, ret);
}

static int sxm_audio_legacy_extract_channel_attributes(ushort sid, byte * attrib) {

    return sxm_sxi_extract_channel_attributes(sid, attrib);
}

static int sxm_audio_legacy_extract_channel_category(ushort sid, byte * catid) {

    return sxm_sxi_extract_channel_category(sid, catid);
}

#if SXM_USE_WBMD_AUDIO
static void sxm_audio_legacy_clear_wbmd_data(SXM_WBMD_CUT * cut, SXM_WBMD_PROGRAM * prog, SXM_WBMD_SEGMENT * seg) {

    if (cut) {
        cut->valid = 0;
    }

    if (prog) {
        prog->valid = 0;
    }

    if (seg) {
        seg->valid = 0;
    }
}
#define CLEAR_WBMD_DATA(x) sxm_audio_legacy_clear_wbmd_data(x->pWbmdCutInfo, x->pWbmdProgInfo, x->pWbmdSegInfo)
#else
#define CLEAR_WBMD_DATA(x)
#endif

static int sxm_audio_legacy_extract_cs_cur_play_info(ushort sid, uint pid, struct cs_cur_track_meta_info * info) {

    UNUSED_VAR(sid);
    UNUSED_VAR(pid);

    CLEAR_WBMD_DATA(info);
    return sxm_sxi_extract_pad_chn_scan(&info->p, &info->cb);
}

static int sxm_audio_legacy_extract_ir_cur_play_info(ushort sid, uint pid, struct ir_cur_playback_meta_info * info) {

    UNUSED_VAR(sid);
    UNUSED_VAR(pid);

    CLEAR_WBMD_DATA(info);
    return sxm_sxi_extract_ir_cur_play_info(&info->is, &info->c, &info->p);
}

static int sxm_audio_legacy_extract_sf_cur_play_info(ushort sid, uint pid, struct sf_cur_playback_meta_info * info) {

    UNUSED_VAR(sid);
    UNUSED_VAR(pid);

    CLEAR_WBMD_DATA(info);
    return sxm_sxi_extract_ir_cur_play_info(&info->is, &info->c, &info->p);
}

static int sxm_audio_legacy_extract_twn_cur_play_info(ushort sid, uint pid, struct twn_cur_playback_meta_info * info) {

    UNUSED_VAR(sid);
    UNUSED_VAR(pid);

    CLEAR_WBMD_DATA(info);
    return sxm_sxi_extract_ir_cur_play_info(&info->is, &info->c, &info->p);
}

static int sxm_audio_legacy_extract_tm_cur_play_info(ushort sid, uint pid, struct tm_cur_playback_meta_info * info) {

    UNUSED_VAR(sid);
    UNUSED_VAR(pid);

    CLEAR_WBMD_DATA(info);
    return sxm_sxi_extract_ir_cur_play_info(&info->is, &info->c, &info->p);
}

static int sxm_audio_legacy_extract_ts_cur_play_info(ushort sid, uint pid, struct ts_cur_track_meta_info * info) {

    UNUSED_VAR(sid);
    UNUSED_VAR(pid);

    CLEAR_WBMD_DATA(info);
    return sxm_sxi_extract_ir_cur_play_info(&info->is, &info->c, &info->p);
}

static int sxm_audio_legacy_extract_flash_ind(const SXMFlashStatus *ind, SXMFlashStatus *ret) {

    *ret = *ind;
    return SXM_E_OK;
}

static int sxm_audio_legacy_extract_chmeta_ver(int *ret) {

    return sxm_sxi_global_chan_ext_metadata_version(ret);
}

#if SXM_USE_WBMD_AUDIO
static int sxm_audio_legacy_extract_track_info_wbmd(ushort sid, uint pid, SXMPad* p, SXM_WBMD_CUT* cut, SXM_WBMD_PROGRAM* prog, SXM_WBMD_SEGMENT* seg) {
    UNUSED_VAR(sid);
    UNUSED_VAR(pid);
    UNUSED_VAR(p);

    sxm_audio_legacy_clear_wbmd_data(cut, prog, seg);
    return SXM_E_OK;
}
#endif

const AUDIO_API_IMPL sxm_audio_legacy_impl = {
    .extract_category = sxm_audio_legacy_extract_category,
    .extract_category_list = sxm_audio_legacy_extract_category_list,
    .extract_channel_list = sxm_audio_legacy_extract_channel_list,
    .extract_channel_id_list = sxm_audio_legacy_extract_channel_id_list,
    .extract_channel_id_name_list = sxm_audio_legacy_extract_channel_id_name_list,

    .extract_chmeta_ver = sxm_audio_legacy_extract_chmeta_ver,

    .extract_content = sxm_audio_extract_content_internal,
    .extract_channel_browse = sxm_audio_extract_channel_browse_internal,

    .extract_channel = sxm_audio_legacy_extract_channel,
    .extract_pad = sxm_audio_legacy_extract_pad,
    .extract_lapad = sxm_audio_legacy_extract_lapad,
    .extract_channel_attributes = sxm_audio_legacy_extract_channel_attributes,
    .extract_channel_category = sxm_audio_legacy_extract_channel_category,
    .extract_now_playing_sid = sxm_audio_extract_now_playing_sid_internal,

    .extract_cs_cur_play_info = sxm_audio_legacy_extract_cs_cur_play_info,
    .extract_ir_cur_play_info = sxm_audio_legacy_extract_ir_cur_play_info,
    .extract_sf_cur_play_info = sxm_audio_legacy_extract_sf_cur_play_info,
    .extract_twn_cur_play_info = sxm_audio_legacy_extract_twn_cur_play_info,
    .extract_tm_cur_play_info = sxm_audio_legacy_extract_tm_cur_play_info,
    .extract_ts_cur_play_info = sxm_audio_legacy_extract_ts_cur_play_info,
    .extract_flash_ind =  sxm_audio_legacy_extract_flash_ind,

    .sid_to_chno = NULL,
    .chno_to_sid = sxm_audio_legacy_chno_to_sid,

    .set_category = sxm_audio_legacy_set_category,

#if SXM_USE_WBMD_AUDIO
    .extract_track_info_wbmd = sxm_audio_legacy_extract_track_info_wbmd,
#endif
    };

#endif
