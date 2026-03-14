/******************************************************************************/
/*                Copyright (c) Sirius XM Satellite Radio, Inc.               */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Satellite Radio, Inc.      */
/******************************************************************************/
/***************************************************************************//**
 *
 * \file sxm_retrofit.c
 * \author David Franklin
 * \date 6/23/2017
 * \brief Helpful utilities for converting WBMD formatted data to Legacy formatted data.
 *
 * \page retrofit_page 
 *
 * \section retrofit_page_intro Introduction
 *
 * Some services may need to support data in either WBMD or Legacy mode, such as Channel
 * or Cut data. If the application relies on WBMD to provide the data then there 
 * must be a means of converting the WBMD formatted data into Legacy format. The 
 * following API's will provide the means to do this.
 *
 *******************************************************************************/

#include <sxm_build.h>

#if SXM_USE_WBMD_AUDIO
#include <sxm_wbmd.h>
#include "sxm_noname_internal.h"
#include "sxm_retrofit.h"
#include <wbmd/sxm_wbmd_internal.h>
#include <wbmd/sxm_wbmd_cat_internal.h>

#if SXM_USE_GEN8
#include <sxi8/sxm_sxi8_internal.h>
#include "sxm_audio8.h"
#include "sxm_sxi8.h"
#include "sxm_ir8_defs.h"
#else
#include <sxi/sxm_sxi_internal.h>
#endif

#define SXM_LEGACY_SONG_ID_MASK             0xffffff
#define SXM_LEGACY_SONG_ID_BIT              30
#define SXM_LEGACY_TRAFFIC_VALID            0xff
#define SXM_LEGACY_TRAFFIC_MASK             0x7f
#define SXM_LEGACY_TRAFFIC_SHIFT            21
#define SXM_LEGACY_SPORTS_ID_BIT            29
#define SXM_LEGACY_SPORTS_LEAGUE_MASK       0x7f
#define SXM_LEGACY_SPORTS_LEAGUE_SHIFT      22
#define SXM_LEGACY_SPORTS_TEAM_MASK         0x03
#define SXM_LEGACY_SPORTS_TEAM_SHIFT        20
#define SXM_LEGACY_SPORTS_TEAM_LEAGUE_SHIFT 16
#define SXM_LEGACY_SPORTS_ID_MASK           0x3ff
#define SXM_LEGACY_SPORTS_ID_SHIFT          10
#define SXM_LEGACY_SPORTS_AWAY_TEAM_IDX     0
#define SXM_LEGACY_SPORTS_HOME_TEAM_IDX     1

#if (!SXM_USE_GEN8)
int sxm_retrofit_convert_wbmd_cat_to_legacy_cat(const SXM_WBMD_CAT * from, SXMCategory * out_cat) {
    int rc = SXM_E_OK;

    if (SXM_WBMD_CAT_VALID == from->entryValid &&
        ISBITSET(from->valid, SXM_CAT_SCAT_ID_VALID) &&
        ISBITSET(from->valid, SXM_CAT_SCAT_NAME_VALID)) {

        STATIC_ASSERT(sizeof(out_cat->cats) >= sizeof(from->catName), insufficient_size_of_cats);
        STATIC_ASSERT(sizeof(out_cat->catm) >= sizeof(from->catName), insufficient_size_of_catm);
        STATIC_ASSERT(sizeof(out_cat->catl) >= sizeof(from->catName), insufficient_size_of_catl);

        out_cat->id = from->catId;
        memcpy(out_cat->cats, from->catName, sizeof(out_cat->cats));
        memcpy(out_cat->catm, from->catName, sizeof(out_cat->catm));
        memcpy(out_cat->catl, from->catName, sizeof(out_cat->catl));
    }
    else {
        rc = SXM_E_NOENT;
    }

    return rc;
}
#endif

#if (!SXM_USE_GEN8)
int sxm_retrofit_convert_wbmd_cat_chlist_to_legacy_cat_chlist(const SXM_WBMD_CAT * from, uint * out_sid_count, SXMIdSid * out_idsid, uint idsid_size) {
    int rc = SXM_E_OK;
    uint i;

    *out_sid_count = 0;
    if (SXM_WBMD_CAT_VALID == from->entryValid && from->sidNum > 0) {
        if (from->sidNum < idsid_size) {
            idsid_size = from->sidNum;
        }
        for (i = 0; i < idsid_size; i++) {
            if (SXM_E_OK == sxm_wbmd_ch_entry_extract_channel_value(from->sidList[i].sid, &out_idsid[*out_sid_count].id)) {
                out_idsid[*out_sid_count].sid = from->sidList[i].sid;
                (*out_sid_count)++;
            }
        }
    }
    else {
        rc = SXM_E_NOENT;
    }

    return rc;
}
#endif

/*******************************************************************************
*
* Function    :  sxm_retrofit_convert_wbmd_ch_to_legacy_ch
*
* Description :  This function converts wbmd channel to legacy channel
*
* Parameters  :  pChannelWBMD - pointer to wbmd channel data
*             :  ret          - pointer to returned legacy channel data
*
* Returns     :
********************************************************************************/
int sxm_retrofit_convert_wbmd_ch_to_legacy_ch(const SXM_WBMD_CHANNEL_ENTRY *pChannelWBMD, const SXMAttribInfo *opt_attrib, SXMChannel *ret) {
    int rc = SXM_E_OK;
    SXM_WBMD_CAT catEntry;

    if (ISBITSET(pChannelWBMD->valid, SXM_CH_WSID_VALID) && (ISBITSET(pChannelWBMD->valid, SXM_CH_NUMBER_VALID))) {

        memset(ret, 0, sizeof(*ret));

        ret->id = pChannelWBMD->chnNum;

        /* Recording Restrictions no longer valid, set to RESTRICTED just in case
        someone tries to use them */
        ret->rr = 0xff;
        /* although SRC field not marked valid, set all restrictions just in case
        user tries to check the field any way */
        ret->src = 0xff;

        if (ISBITSET(pChannelWBMD->valid, SXM_CH_NAME_VALID)) {
            STATIC_ASSERT(sizeof(ret->namem) >= sizeof(pChannelWBMD->chnName), insufficient_size_of_namem);
            STATIC_ASSERT(sizeof(ret->namel) >= sizeof(pChannelWBMD->chnName), insufficient_size_of_namel);
            memcpy(ret->namel, pChannelWBMD->chnName, sizeof(pChannelWBMD->chnName));
            memcpy(ret->namem, pChannelWBMD->chnName, sizeof(pChannelWBMD->chnName));
        }

        if (ISBITSET(pChannelWBMD->valid, SXM_CH_SHORT_NAME_VALID)) {
            STATIC_ASSERT(sizeof(ret->names) >= sizeof(pChannelWBMD->chnShortName), insufficient_size_of_names);
            memcpy(ret->names, pChannelWBMD->chnShortName, sizeof(pChannelWBMD->chnShortName));
        }

        if (ISBITSET(pChannelWBMD->valid, SXM_CH_DESC_VALID)) {
            STATIC_ASSERT(sizeof(ret->descs) >= sizeof(pChannelWBMD->chnDesc), insufficient_size_of_descs);
            STATIC_ASSERT(sizeof(ret->descl) >= sizeof(pChannelWBMD->chnDesc), insufficient_size_of_descl);
            memcpy(ret->descl, pChannelWBMD->chnDesc, sizeof(pChannelWBMD->chnDesc));
            memcpy(ret->descs, pChannelWBMD->chnDesc, sizeof(pChannelWBMD->chnDesc));
            BITSET(ret->valid, CH_SHORT_VALID_BIT);
            BITSET(ret->valid, CH_LONG_VALID_BIT);
        }

        if (ISBITSET(pChannelWBMD->valid, SXM_CH_AFFINITY2_VALID)) {
            STATIC_ASSERT(ARRAY_SIZE(ret->ymal) >= ARRAY_SIZE(pChannelWBMD->aff2), insufficient_size_of_ymal);
            STATIC_ASSERT(sizeof(ret->ymal[0]) == sizeof(pChannelWBMD->aff2[0]), incompatible_type_of_ymal);
            memcpy(ret->ymal, pChannelWBMD->aff2, sizeof(pChannelWBMD->aff2));
            BITSET(ret->valid, RELATED_CH_LIST_VALID_BIT);
        }

        if (ISBITSET(pChannelWBMD->valid, SXM_CH_LIST_ORDER_VALID)) {
            ret->clo = pChannelWBMD->chnListOrder;
            BITSET(ret->valid, CH_LIST_ORDER_VALID_BIT);
        }

        if (ISBITSET(pChannelWBMD->valid, SXM_CH_PLAY_ON_SEL_VALID)) {
            ret->pos = pChannelWBMD->playOnSelect;
            BITSET(ret->valid, PLAY_ON_SELECT_VALID_BIT);
        }

        if (ISBITSET(pChannelWBMD->valid, SXM_CH_CONTENT_TYPE_VALID)) {
            ret->cct = pChannelWBMD->chnConType;
            BITSET(ret->valid, CH_CONTENT_TYPE_VALID_BIT);
        }

        if (ISBITSET(pChannelWBMD->valid, SXM_CH_IR_NAV_CLASS_VALID)) {
            ret->irnc = pChannelWBMD->iRNavClass;
            BITSET(ret->valid, PB_NAV_CLASS_VALID_BIT);
        }

        if (ISBITSET(pChannelWBMD->valid, SXM_CH_PRIMARY_CAT_VALID)) {
            ret->catid = pChannelWBMD->primaryCat;
            ret->refcat = ret->catid;
        }

        if (sxm_wbmd_cat_extract_sat(ret->catid, &catEntry) == SXM_E_OK) {
            STATIC_ASSERT(sizeof(ret->cats) >= sizeof(catEntry.catName), insufficient_size_of_cats);
            STATIC_ASSERT(sizeof(ret->catm) >= sizeof(catEntry.catName), insufficient_size_of_catm);
            STATIC_ASSERT(sizeof(ret->catl) >= sizeof(catEntry.catName), insufficient_size_of_catl);
            memcpy(ret->catl, catEntry.catName, sizeof(catEntry.catName));
            memcpy(ret->catm, catEntry.catName, sizeof(catEntry.catName));
            memcpy(ret->cats, catEntry.catName, sizeof(catEntry.catName));
        }

        if (opt_attrib != NULL && opt_attrib->bAttribValid) {
            ret->attr = opt_attrib->attrib;
        }
        else if (sxm_wbmd_ch_extract_channel_attributes(pChannelWBMD->sid, &ret->attr) != SXM_E_OK) {
            ret->attr = SXI_CHAN_ATTRIBUTE_NOT_AVAILABLE;
        }
    }
    else {
        rc = SXM_E_NOENT;
    }

    return rc;
}

/*******************************************************************************
*
* Function    :  sxm_retrofit_convert_wbmd_ch_to_legacy_chbas
*
* Description :  This function converts wbmd channel to legacy basic channel
*
* Parameters  :  pChannelWBMD - pointer to wbmd channel data
*             :  ret          - pointer to returned legacy basic channel data
*
* Returns     :
********************************************************************************/
int sxm_retrofit_convert_wbmd_ch_to_legacy_chbas(const SXM_WBMD_CHANNEL_ENTRY *pChannelWBMD, const SXMAttribInfo * opt_attrib, SXMChannelBas *ret) {
    int rc = SXM_E_OK;
#if (!SXM_USE_GEN8)
    SXM_WBMD_CAT catEntry;
#endif

    if (ISBITSET(pChannelWBMD->valid, SXM_CH_WSID_VALID) && (ISBITSET(pChannelWBMD->valid, SXM_CH_NUMBER_VALID))) {

        memset(ret, 0, sizeof(*ret));

        ret->id = pChannelWBMD->chnNum;

        /* Recording Restrictions no longer valid, set to RESTRICTED just in case
        someone tries to use them */
        ret->rr = 0xff;

        if (ISBITSET(pChannelWBMD->valid, SXM_CH_PRIMARY_CAT_VALID)) {
            ret->catid = pChannelWBMD->primaryCat;
            ret->refcat = ret->catid;
        }

#if (!SXM_USE_GEN8)
        if (ISBITSET(pChannelWBMD->valid, SXM_CH_NAME_VALID)) {
            STATIC_ASSERT(sizeof(ret->namem) >= sizeof(pChannelWBMD->chnName), insufficient_size_of_namem);
            STATIC_ASSERT(sizeof(ret->namel) >= sizeof(pChannelWBMD->chnName), insufficient_size_of_namel);
            memcpy(ret->namel, pChannelWBMD->chnName, sizeof(pChannelWBMD->chnName));
            memcpy(ret->namem, pChannelWBMD->chnName, sizeof(pChannelWBMD->chnName));
        }

        if (ISBITSET(pChannelWBMD->valid, SXM_CH_SHORT_NAME_VALID)) {
            STATIC_ASSERT(sizeof(ret->names) >= sizeof(pChannelWBMD->chnShortName), insufficient_size_of_names);
            memcpy(ret->names, pChannelWBMD->chnShortName, sizeof(pChannelWBMD->chnShortName));
        }

        if (sxm_wbmd_cat_extract_sat(ret->catid, &catEntry) == SXM_E_OK) {
            STATIC_ASSERT(sizeof(ret->cats) >= sizeof(catEntry.catName), insufficient_size_of_cats);
            STATIC_ASSERT(sizeof(ret->catm) >= sizeof(catEntry.catName), insufficient_size_of_catm);
            STATIC_ASSERT(sizeof(ret->catl) >= sizeof(catEntry.catName), insufficient_size_of_catl);
            memcpy(ret->catl, catEntry.catName, sizeof(catEntry.catName));
            memcpy(ret->catm, catEntry.catName, sizeof(catEntry.catName));
            memcpy(ret->cats, catEntry.catName, sizeof(catEntry.catName));
        }
#endif

        if (opt_attrib != NULL && opt_attrib->bAttribValid) {
            ret->attr = opt_attrib->attrib;
        }
        else if (sxm_wbmd_ch_extract_channel_attributes(pChannelWBMD->sid, &ret->attr) != SXM_E_OK) {
            ret->attr = SXI_CHAN_ATTRIBUTE_NOT_AVAILABLE;
        }
    }
    else {
        rc = SXM_E_NOENT;
    }

    return rc;
}


/*******************************************************************************//**
 *
 * \brief This function extracts Legacy Cut/Pad metadata from the Legacy PID.
 *
 * \param[in] pid       PID for which data should be extracted.
 * \param[in] ret       Pointer to user defined memory to store legacy pad data in.
 *
 *******************************************************************************/
void sxm_retrofit_extract_pad_for_pid(UINT32 pid, SXMPadMeta *ret) {

    /* Is it a Music PID type (bit30 = 0 bit 29 = Don't care) ? */
    if ((pid & BIT(SXM_LEGACY_SONG_ID_BIT)) == 0) {
        /* bit 23 to bit 0 is the song ID */
        ret->songid = pid & SXM_LEGACY_SONG_ID_MASK;
        BITSET(ret->valid, SONG_ID_VALID_BIT);
    }
    /* Is it a Sport PID type (bit30 = 1 bit 29 = 0) ? */
    else if ((pid & BIT(SXM_LEGACY_SPORTS_ID_BIT)) == 0) {
        /* SXI_TMI_SPORT_LEAGUE_BROADCAST_ID */
        /* bit 28 to bit 22 is the league ID */
        /*SXi "Sports League Broadcast ID" EMI 10 with
        EMI value = PID[28:22]*/
        ret->leaguebroadcastid = (pid >> SXM_LEGACY_SPORTS_LEAGUE_SHIFT) & SXM_LEGACY_SPORTS_LEAGUE_MASK;
        BITSET(ret->valid, SPORTS_LEAGUE_VALID_BIT);
        /* SXI_TMI_SPORTS_BROADCAST_BIAS */
        /* bit 21 to 20 2-bit broadcast flag */
        /* SXi "Sports Broadcast Type ID" EMI 280 with
        EMI value = PID[21:20] */
        ret->teambroadcastbias = (pid >> SXM_LEGACY_SPORTS_TEAM_SHIFT) & SXM_LEGACY_SPORTS_TEAM_MASK;
        BITSET(ret->valid, SPORTS_TEAM_BIAS_VALID_BIT);
        /* SXI_TMI_SPORT_TEAM_BROADCAST_ID */
        /* bit 19 to bit 10 is AWAY sports team ID */
        /* Maps along with League ID to first entry of SXi "Sports Team Broadcast IDs" array EMI 11
        with EMI value = {'0 0000 0000', PID[28:22], '00 0000', PID[19:10] */
        ret->teambroadcastid[SXM_LEGACY_SPORTS_AWAY_TEAM_IDX] =
            ((pid >> SXM_LEGACY_SPORTS_ID_SHIFT) & SXM_LEGACY_SPORTS_ID_MASK) | ((uint)ret->leaguebroadcastid << SXM_LEGACY_SPORTS_TEAM_LEAGUE_SHIFT);
        /* SXI_TMI_SPORT_TEAM_BROADCAST_ID */
        /* bit 9 to bit 0 is HOME sports team ID */
        /* Maps along with League ID to second entry of SXi "Sports Team Broadcast IDs" array EMI 11 with
        EMI value = {'0 0000 0000', PID[28:22], '00 0000', PID[9:0] */
        ret->teambroadcastid[SXM_LEGACY_SPORTS_HOME_TEAM_IDX] =
            (pid & SXM_LEGACY_SPORTS_ID_MASK) | ((uint)ret->leaguebroadcastid << SXM_LEGACY_SPORTS_TEAM_LEAGUE_SHIFT);
        BITSET(ret->valid, SPORTS_TEAM_VALID_BIT);
    }
#if (!SXM_USE_GEN8)
    /* Is the type (bit 28 to bit 25) and subtype (bit 24 to bit 21)
    set to traffic pid ? */
    else if (((pid >> SXM_LEGACY_TRAFFIC_SHIFT) & SXM_LEGACY_TRAFFIC_VALID) == 0) {
        /* SXi "Traffic/Weather Market Broadcast ID" EMI 15 with
        EMI value = PID[6:0] (lower 7 bits) */
        ret->traffic = pid & SXM_LEGACY_TRAFFIC_MASK;
        BITSET(ret->valid, TRAFFIC_WEATHER_VALID_BIT);
    }
#endif 
}

/*******************************************************************************
*
* Function    :  sxm_retrofit_convert_cut_to_legacy_pad
*
* Description :  This function converts wbmd cut data to legacy pad data
*
* Parameters  :  pCutEntry - pointer to cut data
*             :  ret       - pointer to returned pad data
*
* Returns     :
********************************************************************************/
void sxm_retrofit_convert_cut_to_legacy_pad(const SXM_WBMD_CUT *pCutEntry, SXMPad *ret) {
    do {
        if ((pCutEntry == NULL) || (ret == NULL)) {
            break;
        }

        ret->m.valid = 0;

        /* convert the Cut data to Legacy Pad data */
        if (ISBITSET(pCutEntry->valid, SXM_WBMD_CUT_ARTIST_VALID)) {
            strncpy(ret->artistb, pCutEntry->artist, sizeof(ret->artistb) - 1);
            ret->artistb[ARRAY_SIZE(ret->artistb) - 1] = 0;
            strncpy(ret->artiste, pCutEntry->artist, sizeof(ret->artiste) - 1);
            ret->artiste[ARRAY_SIZE(ret->artiste) - 1] = 0;
        } else {
            ret->artistb[0] = ret->artiste[0] = 0;
        }

        if (ISBITSET(pCutEntry->valid, SXM_WBMD_CUT_SONG_VALID)) {
            strncpy(ret->songb, pCutEntry->song, sizeof(ret->songb) - 1);
            ret->songb[ARRAY_SIZE(ret->songb) - 1] = 0;
            strncpy(ret->songe, pCutEntry->song, sizeof(ret->songe) - 1);
            ret->songe[ARRAY_SIZE(ret->songe) - 1] = 0;
        } else {
            ret->songb[0] = ret->songe[0] = 0;
        }

        if (ISBITSET(pCutEntry->valid, SXM_WBMD_CUT_ALBUM_VALID)) {
            strncpy(ret->m.albumname, pCutEntry->album, sizeof(ret->m.albumname) - 1);
            ret->m.albumname[ARRAY_SIZE(ret->m.albumname) - 1] = 0;
            BITSET(ret->m.valid, ALBUM_NAME_VALID_BIT);
        }
        if (ISBITSET(pCutEntry->valid, SXM_WBMD_CUT_ARTISTID_VALID)) {
            ret->m.artistid = pCutEntry->artistID;
            BITSET(ret->m.valid, ARTIST_ID_VALID_BIT);
        }
        if (ISBITSET(pCutEntry->valid, SXM_WBMD_CUT_INFO_VALID)) {
            strncpy(ret->m.content, pCutEntry->info, sizeof(ret->m.content) - 1);
            ret->m.content[ARRAY_SIZE(ret->m.content) - 1] = 0;
            BITSET(ret->m.valid, CONTENT_INFO_VALID_BIT);
        }

        if (ISBITSET(pCutEntry->valid, SXM_WBMD_CUT_PID_VALID)) {
            ret->pid = pCutEntry->pid;
            sxm_retrofit_extract_pad_for_pid(pCutEntry->pid, &ret->m);
        } else {
            ret->pid = 0;
        }

        /* Recording Restrictions no longer valid, set to RESTRICTED just in case
        someone tries to use them */
        ret->rr = 0xff;
    } while (0);
}

/*******************************************************************************
*
* Function    :  sxm_retrofit_convert_cut_to_legacy_lapad
*
* Description :  This function converts wbmd cut data to legacy look ahead pad data
*
* Parameters  :  pCutEntry - pointer to cut data
*             :  ret       - pointer to returned look ahead data
*
* Returns     :
********************************************************************************/
void sxm_retrofit_convert_cut_to_legacy_lapad(const SXM_WBMD_CUT *pCutEntry, SXMLAPad *ret) {
    SXM_WBMD_MREF_NOTIFICATION notification;
    INT32 rc;
    ret->m.valid = 0;

    /* convert the Cut data to Legacy Pad data */
    if (ISBITSET(pCutEntry->valid, SXM_WBMD_CUT_ALBUM_VALID)) {
        memcpy(ret->m.albumname, pCutEntry->album, SXI_ALBUM_NAME_MAX);
        BITSET(ret->m.valid, ALBUM_NAME_VALID_BIT);
    }
    if (ISBITSET(pCutEntry->valid, SXM_WBMD_CUT_ARTISTID_VALID)) {
        ret->m.artistid = pCutEntry->artistID;
        BITSET(ret->m.valid, ARTIST_ID_VALID_BIT);
    }
    if (ISBITSET(pCutEntry->valid, SXM_WBMD_CUT_INFO_VALID)) {
        memcpy(ret->m.content, pCutEntry->info, SXI_CONTENT_INFO_CHAR_MAX);
        BITSET(ret->m.valid, CONTENT_INFO_VALID_BIT);
    }
 
    if (ISBITSET(pCutEntry->valid, SXM_WBMD_CUT_PID_VALID)) {
        ret->pid = pCutEntry->pid;
        sxm_retrofit_extract_pad_for_pid(pCutEntry->pid, &ret->m);
    }
    /* for Gen8 the offset value needs to be sent to the user as it is no longer fixed, if the value cannot be read
       then return 0 */
    ret->offset = SXM_AUDIO_LAPAD_OFFSET_UNKNOWN;
    rc = sxm_wbmd_protocol_ext_not_cache(SXM_GET_MREF_WSID(pCutEntry->mRef), SXM_CUT_MREF_TYPE, SXM_ARM_CACHE, &notification);
    if (rc == SXM_E_OK) {
        ret->offset = notification.mRefData.offset;
    }
    else {
        ret->pid = 0;
    }
}

/*******************************************************************************//**
 *
 * \brief This function extracts WBMD channel/category data and converts it to Legacy format.
 *
 * \param[in] sid       SID for which data should be extracted.
 * \param[in] ret       Pointer to user defined memory to store legacy data in.
 *
 * \retval SXM_E_OK     success
 * \retval SXM_E_FAULT  User-provided memory is NULL.
 * \retval SXM_E_STATE  Service not running.
 * \retval SXM_E_INVAL  User-provided parameter out of range.
 * \retval SXM_E_NOENT  No entry for specified sid.
 *
 *******************************************************************************/
int sxm_retrofit_extract_ch_for_sid(ushort sid, SXMChannel *ret) {
    int rc;
    SXM_WBMD_CHANNEL_ENTRY channelWBMD;

    if (SXM_E_OK == (rc = sxm_wbmd_ch_entry_extract_sid(sid, &channelWBMD))) {
        rc = sxm_retrofit_convert_wbmd_ch_to_legacy_ch(&channelWBMD, NULL, ret);
    }

    return rc;
}

/*******************************************************************************//**
 *
 * \brief This function extracts WBMD channel/category data and converts it to Legacy format.
 *
 * \param[in] sid       SID for which data should be extracted.
 * \param[in] ret       Pointer to user defined memory to store legacy data in.
 *
 * \retval SXM_E_OK     success
 * \retval SXM_E_FAULT  User-provided memory is NULL.
 * \retval SXM_E_STATE  Service not running.
 * \retval SXM_E_INVAL  User-provided parameter out of range.
 * \retval SXM_E_NOENT  No entry for specified sid.
 *
 *******************************************************************************/
int sxm_retrofit_extract_chbas_for_sid(ushort sid, SXMChannelBas *ret) {
    int rc;
    SXM_WBMD_CHANNEL_ENTRY channelWBMD;

    if (SXM_E_OK == (rc = sxm_wbmd_ch_entry_extract_sid(sid, &channelWBMD))) {
        rc = sxm_retrofit_convert_wbmd_ch_to_legacy_chbas(&channelWBMD, NULL, ret);
    }

    return rc;
}

/*******************************************************************************//**
 *
 * \brief This function extracts Legacy Cut/Pad data from WBMD Cut data.
 *
 * \param[in] sid       SID for which data should be extracted.
 * \param[in] ret       Pointer to user defined memory to store legacy pad data in.
 *
 * \retval SXM_E_OK     success
 * \retval SXM_E_FAULT  User-provided memory is NULL.
 * \retval SXM_E_STATE  Service has not been initialized properly.
 * \retval SXM_E_NOENT  No data could be found for the given entry or the entry is reserved.
 * \retval SXM_E_INVAL  Invalid type (must be SXM_TRIGGER_CACHE or SXM_ARM_CACHE) or requested sid
 *                      is out of range.
 *
 *******************************************************************************/
int sxm_retrofit_extract_pad_for_sid(UINT16 sid, SXMPad *ret) {
    int rc;

    if (sid == 0) {
#if SXM_USE_GEN8
        SXMModuleConfigResponse modCfgRsp;

        if (SXM_E_OK == (rc = sxm_sxi8_config_response_extract(&modCfgRsp))) {
            /* radio ID for virtual channel 0 */
            memset(ret, 0, sizeof(SXMPad));
            memcpy(ret->artistb, modCfgRsp.radioId, sizeof(modCfgRsp.radioId));
            memcpy(ret->artiste, modCfgRsp.radioId, sizeof(modCfgRsp.radioId));
        }
#else
        rc = sxm_sxi_extract_pad(sid, ret);
#endif
    }
    else {
        SXM_WBMD_MREF_NOTIFICATION notEntry;
        SXM_WBMD_CUT cutEntry;

        if (SXM_E_OK == (rc = sxm_wbmd_cut_not_extract_by_sid(sid, SXM_TRIGGER_CACHE, &notEntry)) &&
            SXM_E_OK == (rc = sxm_wbmd_cut_extract(notEntry.mRef, &cutEntry))) {

            sxm_retrofit_convert_cut_to_legacy_pad(&cutEntry, ret);
        }
    }

    return rc;
}

/*******************************************************************************//**
 *
 * \brief This function extracts Legacy Cut/Pad data from WBMD Cut data.
 *
 * \param[in] sid       SID for which data should be extracted.
 * \param[in] ret       Pointer to user defined memory to store legacy pad data in.
 *
 * \retval SXM_E_OK     success
 * \retval SXM_E_FAULT  User-provided memory is NULL.
 * \retval SXM_E_STATE  Service has not been initialized properly.
 * \retval SXM_E_NOENT  No data could be found for the given entry or the entry is reserved.
 * \retval SXM_E_INVAL  Invalid type (must be SXM_TRIGGER_CACHE or SXM_ARM_CACHE) or requested sid
 *                      is out of range.
 *
 *******************************************************************************/
int sxm_retrofit_extract_lapad_for_sid(ushort sid, SXMLAPad *ret) {
    int rc;
    SXM_WBMD_MREF_NOTIFICATION notEntry;
    SXM_WBMD_CUT cutEntry;

    if (SXM_E_OK == (rc = sxm_wbmd_cut_not_extract_by_sid(sid, SXM_ARM_CACHE, &notEntry)) &&
        SXM_E_OK == (rc = sxm_wbmd_cut_extract(notEntry.mRef, &cutEntry))) {

        sxm_retrofit_convert_cut_to_legacy_lapad(&cutEntry, ret);
    }

    return rc;
}

/*******************************************************************************//**
 *
 * \brief This function extracts Legacy Cut/Pad data from WBMD Cut data.
 *
 * \param[in] mRef      mref for which data should be extracted.
 * \param[in] ret       Pointer to user defined memory to store legacy pad data in.
 *
 * \retval SXM_E_OK     success
 * \retval SXM_E_FAULT  User-provided memory is NULL.
 * \retval SXM_E_STATE  Service has not been initialized properly.
 * \retval SXM_E_NOENT  No data could be found for the given entry or the entry is reserved.
 * \retval SXM_E_INVAL  Invalid type (must be SXM_TRIGGER_CACHE or SXM_ARM_CACHE) or requested sid
 *                      is out of range.
 *
 *******************************************************************************/
int sxm_retrofit_extract_pad_for_mref(UINT32 mRef, SXMPad *ret) {
    int rc = SXM_E_OK;
    SXM_WBMD_CUT cutEntry;
    do {
        if (ret == NULL) {
            rc = SXM_E_FAULT;
            break;
        }
        /* initialize return structure, not all fields may be filled */
        memset(ret, 0, sizeof(SXMPad));
        rc = sxm_wbmd_cut_extract(mRef, &cutEntry);
        if (rc != SXM_E_OK) {
            break;
        }

        sxm_retrofit_convert_cut_to_legacy_pad(&cutEntry, ret);

    } while (FALSE);

    return rc;
}

#if (SXM_USE_GEN8)

/*******************************************************************************
 *
 * \brief Determine if a selected SID is available.
 *
 * \param[in]  attr      list of channel attributes from module
 * \param[in]  sid       SID to check for availability
 *
 * \return  result -    0 Channel is available
 *                      SXI_CHAN_ATTRIBUTE_NOT_AVAILABLE
 *
 *******************************************************************************/
INT32 sxm_retrofit_get_ch_available_attr(UINT16 sid, byte *attributes) {
    return sxm_wbmd_ch_extract_channel_attributes(sid, attributes);
}

/*******************************************************************************
 *
 * \brief Get data for channels related to a selected category.
 * Data for the selected category is read and returned via a pointer passed in
 * by the calling function. This includes a list of channels for the category
 * and category data such as name and number of channels. If the filter flag is set to TRUE
 * then any channel in the list that is not available is excluded from the list.
 * All parameters must be validated by the calling function.
 *
 * \param[in]  category                 Category ID to use
 * \param[out]  ret                     Pointer to the category and list of channels for the category
 * \param[in]  subscribedSidOnlyFiter   If TRUE then apply attribute filters to ret
 *
 * \retval  SXM_E_OK        Success
 * \retval  SXM_E_INVAL     category not valid or size of channel list invalid
 * \retval  SXM_E_STATE     not in valid state to read attributes
 * \retval  SXM_E_NOENT     no valid entries found
 *
 *******************************************************************************/
INT32 sxm_retrofit_get_channel_list(UINT8 category, RETRO_CAT_DATA *ret, BOOL subscribedSidOnlyFiter) {
    INT32 rc = SXM_E_OK;
    SXMModuleChannelStatusDispatch chStatus;

    do {
    /* first get category information */
        rc = sxm_wbmd_cat_extract_sat(category, &ret->catWBMD);
        if (rc != SXM_E_OK) {
            break;
        }

        if (subscribedSidOnlyFiter == TRUE) {
            /* if we need to filter list then get Channel Status list */
            rc = sxm_sxi8_channel_status_dispatch_extract(&chStatus);
            if (rc != SXM_E_OK) {
                break;
            }

            /* if category is set to ALL CHANNEL CATEGORY (255), then channel 0 needs to be included */
            if(category == SXI_CATID_ALL_NUM) {
                chStatus.chAvailMap[CH_AVAIL_MAP_SIZE_BYTES - 1] = 
                    chStatus.chAvailMap[CH_AVAIL_MAP_SIZE_BYTES - 1] | 0x01;
            }
            
            /* valid Channel Status list read, now get list of channels in category */
            rc = sxm_wbmd_ch_wattr_sort_chnum_sidmap_extract(category,
                                                        SXI_OVERRIDE_MATURE_ENABLED,
                                                        (UINT8 *)chStatus.chAvailMap,
                                                        &ret->catWBMD.sidNum,
                                                        &ret->chList);
            if (rc != SXM_E_OK) {
                break;
            }
        }
        else {
            /* if we do not need to filter then extract full list of channels in category */
            rc = sxm_wbmd_ch_wattr_sort_chnum_sidmap_extract(category,
                                                         SXI_OVERRIDE_MATURE_ENABLED,
                                                         NULL,
                                                         &ret->catWBMD.sidNum,
                                                         &ret->chList);
            if (rc != SXM_E_OK) {
                break;
            }
        }
    } while (FALSE);
    return rc;
}


 /*******************************************************************************//**
 *
 * \brief This function extracts WBMD channel/category data and converts it to Legacy format.
 *
 * \param[in] mref      mref for which data should be extracted.
 * \param[in] ret       Pointer to user defined memory to store legacy data in.
 *
 * \retval SXM_E_OK     success
 * \retval SXM_E_FAULT  User-provided memory is NULL.
 * \retval SXM_E_STATE  Service not running.
 * \retval SXM_E_INVAL  User-provided parameter out of range.
 * \retval SXM_E_NOENT  No entry for specified sid.
 *
 *******************************************************************************/
extern INT32 sxm_retrofit_extract_ch_for_mref(UINT32 mRef, SXMChannel *ret) {
    INT32 rc = SXM_E_OK;
    SXM_WBMD_CHANNEL_ENTRY channelWBMD;
    UINT16 sid;

    do {
        if (ret == NULL) {
            rc = SXM_E_FAULT;
            break;
        }

        /* get sid from mref */
        sid = SXM_GET_MREF_WSID(mRef);

        rc = sxm_wbmd_ch_entry_extract_sid(sid, &channelWBMD);
        if (rc != SXM_E_OK) {
            break;
        }

        sxm_retrofit_convert_wbmd_ch_to_legacy_ch(&channelWBMD, NULL, ret);

    } while (FALSE);

    return rc;
}

extern INT32 sxm_retrofit_extract_track_id_status_for_mref(UINT32 mRef, SXMTrackIdStatus *ret) {
    INT32 rc = SXM_E_OK;
    do {
        if (ret == NULL) {
            rc = SXM_E_FAULT;
            break;
        }

        /* use hour and trans id as playback id (unique id) */
        ret->id = (SXM_GET_MREF_HOUR(mRef) << 9) | SXM_GET_MREF_TRANSID(mRef);

        /* beginning and ending stored not reported in gen8 so set to 0 */
        ret->status = 0;

    } while (FALSE);

    return rc;
}


/*******************************************************************************
*
* Function    :  sxm_retrofit_get_playback_state_from_service_state
*
* Description :  Gets retro playback state based on SXi8 service state
*
* Parameters  :  serviceState        - SXi8 service state

*
* Returns     :  Retro sxi playback state
********************************************************************************/
UINT8 sxm_retrofit_get_playback_state_from_service_state(UINT8 serviceState) {
    UINT8 playbackState;

    switch (GET_NOW_PLAYING_STATE(serviceState)) {
        default:
        case NO_AUDIO_SELECTED:
        case PLAYING_FROM_LIVE_POINT:
            playbackState = SXI_STREAM_INACTIVE;
            break;
        case PLAYING_FROM_STORED_AUDIO:
            playbackState = SXI_STREAM_BEING_PLAYED;
            break;
        case PAUSED:
            playbackState = SXI_STREAM_PAUSED;
            break;
    }
    return  playbackState;
}

/*******************************************************************************
*
* Function    :  sxm_retrofit_update_playback_progress_info
*
* Description :  Updates legacy playback progress information with now playing dispatch data
*
* Parameters  :  pProgInfo - pointer to progress information to be updated
*             :  pDispatch - pointer to now playing dispatch
*
* Returns     :  
********************************************************************************/
void sxm_retrofit_update_playback_progress_info(IR_CUR_PLAYBACK_PROGRESS_INFO_STRUCT *pProgInfo, const SXMModuleNowPlayingDispatch *pDispatch) {
    
    memset(pProgInfo, 0, sizeof(IR_CUR_PLAYBACK_PROGRESS_INFO_STRUCT));

    pProgInfo->r.duration = pDispatch->durationOfTrack;
    pProgInfo->r.state = sxm_retrofit_get_playback_state_from_service_state(pDispatch->serviceState);
    pProgInfo->r.timeb = pDispatch->timeBefore;
    pProgInfo->r.timer = pDispatch->timeRemaining;
    pProgInfo->r.tracks = pDispatch->tracksRemaining;

}
#endif  /* SXM_USE_GEN8 */
#endif  /* SXM_USE_WBMD_AUDIO */
