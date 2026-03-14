/******************************************************************************/
/*                Copyright (c) Sirius XM Satellite Radio, Inc.               */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Satellite Radio, Inc.      */
/******************************************************************************/
/***************************************************************************//**
 *
 * \file sxm_sportslogo_protocol.c
 * \author Eugene Lopatukhin
 * \date 6/8/2016
 *
 * Implementation of the SXM SDK for Sports Logo Service
 *
 * \author David Franklin
 * \date 3/17/2020
 *
 * Additions for Sports Team and League High Quality Image Data Service
 *
 ********************************************************************************/
#include <sxm_build.h>

#if (SXM_USE_SPORTSLOGO && !SXM_USE_HQ_SPORTSLOGO)

#include "sxm_sportslogo_internal.h"
#include <util/sxm_image_internal.h>

#ifdef SXM_DEBUG_PKT_METRICS
SXESDK_API UINT32 sportslogo_packets;
SXESDK_API UINT32 sportslogo_bytes;
#endif

static SportsLogoService *service = NULL;

/* internal helper functions */
static void sxm_sportslogo_handle_assignment(SXMBitBuff *pkt);
static void sxm_sportslogo_handle_logo_file(SXMBitBuff *pkt);
static int sxm_sportslogo_load_image(SXMSportsLogoImage *ret);

static void sxm_sportslogo_make_logo_fname_light(char *fname, size_t size, UINT8 id, UINT8 ver, UINT8 leagueId);
static void sxm_sportslogo_make_logo_fname_dark(char *fname, size_t size, UINT8 id, UINT8 ver, UINT8 leagueId);
static void sxm_sportslogo_make_logo_fname_both(char *fname, size_t size, UINT8 id, UINT8 ver, UINT8 leagueId);
static void sxm_sportslogo_make_logo_fallback_fname_light(char *fname, size_t size, UINT8 ver);
static void sxm_sportslogo_make_logo_fallback_fname_dark(char *fname, size_t size, UINT8 ver);
static void sxm_sportslogo_make_logo_fname(char *fname, size_t size, UINT8 id, UINT8 ver, UINT8 leagueId, char bckgnd);
static BOOL sxm_sportslogo_save_logo_fname(char *fname, byte *image, UINT16 fileSize);
static INT32 sxm_sportslogo_protocol_extract_logo_by_id_unlocked(UINT8 leagueId, UINT8 logoId, UINT8 logoVer, SPORTS_LOGO_BTYPE bType,
    BOOL setUpFallbackLogoFlag, SXMSportsLogoImage *ret);
static INT32 sxm_sportslogo_protocol_extract_logo_unlocked(UINT8 leagueId, UINT8 teamId, SPORTS_LOGO_BTYPE bType, SXMSportsLogoImage *ret);
/* league id character mapping */
static char lType[] = {'F','M','B','H'}; /* Warning!!!!!! <do not change order of these entries> Warning!!!!!! */

#define DATA_LOCK() sxm_mutex_lock(&(service->service_mutex))
#define DATA_UNLOCK() sxm_mutex_unlock(&(service->service_mutex))

/*****************************************************************************//**
 *
 * \brief Process assignment data and update runtime configuration.
 * 
 * This function processes assignment data and updates runtime configuration.
 *
 * \param[in] sportsLogoAssignmentData       Pointer to the parsed assignment data.
 *
 ********************************************************************************/
static int sxm_sportslogo_process_assignment_data(sportsLogoAssignmentData *pAssignmentData) {

    int i, j;
    int rc = SXM_E_OK;
    SXMSportsLogoRequestCallback req = NULL;
    ptr user = NULL;

    DATA_LOCK();

    /* start update transaction */
    rc = sxm_tfile_start(service->dbfile);
    if (SXM_E_OK == rc) {
        /* go through the list and if id provided for  update runtime configuration mapping */
        for (i = 0; i < pAssignmentData->lcnt; i++) {
            /* if have valid image id update assignment information */
            if (pAssignmentData->tlogoid[i] != SXM_SPORTSLOGO_INVALID_LOGO_ID) {
                sportsLogoAssignmentInfoValidFlag(pAssignmentData->league, i) = 1;
                sportsLogoAssignmentInfoSportsLogoId(pAssignmentData->league, i) = pAssignmentData->tlogoid[i];
            } else {
                sportsLogoAssignmentInfoValidFlag(pAssignmentData->league, i) = 0;
                sportsLogoAssignmentInfoSportsLogoId(pAssignmentData->league, i) = 0;
            }
        }

        /* go through the list and if id provided for deletion delta all logo files for this id */
        for (i = 0; i < pAssignmentData->dcnt; i++) {

            /* if have valid image id update assignment information */
            if (pAssignmentData->dlogoid[i] != SXM_SPORTSLOGO_INVALID_LOGO_ID) {

                /* go through all version for specific logo id */
                for (j = 0; j <= SXM_SPORTSLOGO_FILE_VER_MAX; j++) {
                    char fname[SXM_SPORTSLOGO_LOGO_FNAME_CHARS];
                    /* optimization where both backgrounds and light/dark are exclusive     */
                    /* so if find file with both don't need to worry about light/dark files */
                    sxm_sportslogo_make_logo_fname_both(&fname[0], sizeof(fname), pAssignmentData->dlogoid[i], (UINT8)j, pAssignmentData->league);
                    if (sxm_file_remove('F', SXM_SPORTSLOGO_SERVICE_NAME, &fname[0]) != 0) {
                        sxm_sportslogo_make_logo_fname_light(&fname[0], sizeof(fname), pAssignmentData->dlogoid[i], (UINT8)j, pAssignmentData->league);
                        sxm_file_remove('F', SXM_SPORTSLOGO_SERVICE_NAME, &fname[0]);

                        sxm_sportslogo_make_logo_fname_dark(&fname[0], sizeof(fname), pAssignmentData->dlogoid[i], (UINT8)j, pAssignmentData->league);
                        sxm_file_remove('F', SXM_SPORTSLOGO_SERVICE_NAME, &fname[0]);
                    }
                }

                /* remove this logo id from all instances of assignment table */
                for (j = 0; j < SXM_SPORTS_LOGO_TEAM_MAX_COUNT; j++) {
                    if (sportsLogoAssignmentInfoValidFlag(pAssignmentData->league, j) && 
                        sportsLogoAssignmentInfoSportsLogoId(pAssignmentData->league, j) == pAssignmentData->dlogoid[i]) {
                        
                        sportsLogoAssignmentInfoValidFlag(pAssignmentData->league, j) = 0;
                        sportsLogoAssignmentInfoSportsLogoId(pAssignmentData->league, j) = 0;
                    }
                }

                /* remove logo id from version table */
                if (sportsLogoVersionInfo.logoVerInfo[pAssignmentData->league][pAssignmentData->dlogoid[i]].valid) {
                    sportsLogoVersionInfo.logoVerInfo[pAssignmentData->league][pAssignmentData->dlogoid[i]].valid = 0;
                    sportsLogoVersionInfo.logoVerInfo[pAssignmentData->league][pAssignmentData->dlogoid[i]].logoVer = 0;
                }
            }
        }

        /* update assignment version to new assignment version just processed */
        sportsLogoCurAssignmentTabVer(pAssignmentData->league) = pAssignmentData->laver;

        /* commit current transactions */
        rc = sxm_tfile_commit(service->dbfile);
        if (SXM_E_OK == rc) {
            /* to keep the request callback and it's argument */
            req = service->request;
            user = service->usercx;
        }
        else {
            sxm_tfile_cancel(service->dbfile);
            ERROR_DBF("DB commit failed (rc=%d)", rc);
        }
    }
    else {
        ERROR_DBF("DB transaction start failed (rc=%d)", rc);
    }

    DATA_UNLOCK();

    /* inform application assignment table change took place */
    if ((SXM_E_OK == rc) && (req != NULL)) {
        req(SXM_SPORTSLOGO_UPDATE,
            SXM_SPORTSLOGO_ASSIGNMENT_TABLE,
            pAssignmentData->league,
            SXM_LOGO_VER_INVALID,
            user);
    }

    return rc;
}

/*****************************************************************************//**
 *
 * \brief Handle incoming data packets for the File Carousel.
 * 
 * This function decodes data packets for Sports Logos Files carousel.
 *
 * \param[in] pkt       Pointer to the data stream to decode.
 *
 ********************************************************************************/
static void sxm_sportslogo_handle_logo_file(SXMBitBuff *pkt) {
    UINT16 autot = 0;
    UINT16 auct = 0;
    UINT8 league;
    UINT16 ctsize;
    UINT8 logoID = 0;
    UINT16 offset = 0;
    UINT16 fileSize = 0;
    UINT16 bytesToCopy = 0;
    UINT8 logoVer = 0;
    byte *beginBuff;
    byte *endBuff;
    UINT16 numBytes;
    UINT32 sizeToCheck;
    char fname[SXM_SPORTSLOGO_LOGO_FNAME_CHARS];
    char bckgnd;
    int rc = SXM_E_OK;
    BOOL fileSaved = FALSE;
    SXMSportsLogoRequestCallback req = NULL;
    ptr user = NULL;

    DEBUG_PKT("Enter Sportslogo File");

    do {
        /* keep track of number of bytes in header, start with PVN + CARID */
        beginBuff = pkt->b - 1;

        /* process header */
        if (FLAG()) {
            NEXT_TO_ADD(UINT16, ctsize, SXM_SPORTSLOGO_COUNT_SIZE, 1);
            NEXT_TO(UINT16, autot, ctsize);
            NEXT_TO(UINT16, auct, ctsize);
        }

        NEXT_TO(UINT8, league, SXM_SPORTSLOGO_LEAGUE_SIZE);

        /* verify value for league is valid, else do not process */
        if (league >= SXM_SPORTS_LOGO_LEAGUE_COUNT_MAX) {
            ERROR_PKT("Unsupported LEAGUE: %u", league);
            rc = SXM_E_ERROR;
            break;
        }

        NEXT_TO(UINT8, logoID, SXM_SPORTSLOGO_LOGOID_SIZE);
        /* verify value for logo id is valid, else do not process */
        if (logoID > SXM_SPORTSLOGO_ID_MAX) {
            ERROR_PKT("Unsupported LOGOID: %u", logoID);
            rc = SXM_E_ERROR;
            break;
        }
        NEXT_TO(UINT8, logoVer, SXM_SPORTSLOGO_LOGOVER_SIZE);

        if (0 != pkt->err) {
            ERROR_PKT("Logo File AU Header reading failed");
            rc = SXM_E_ERROR;
            break;
        }

        /* is the image Offset present? */
        if (FLAG()) {
            NEXT_TO(UINT16, offset, SXM_SPORTSLOGO_OFFSET_SIZE);
        }

        /* check for extra header data and consume it if present */
        if (FLAG()) {
            UINT8 extcnt;
            NEXT_TO(UINT8, extcnt, SXM_SPORTSLOGO_EXTCNT_SIZE);
            SKIP((extcnt + 1) * SXM_ARCH_BITS_IN_BYTE);
        }
        ALIGN();

        if (0 != pkt->err) {
            ERROR_PKT("Logo File AU Header extra data reading failed,"
                      " logoID: %u, logoVer: %u", logoID, logoVer);
            rc = SXM_E_ERROR;
            break;
        }

        /* Done with header, determine how many bytes were used, this is needed in case we have two images
           with F+OFFSET field set. In this case the value for F+OFFSET is determined starting at the 
           beginning of the first header so those bytes must be accounted for when determining where the second
           image starts. Then they must be subtracted when determining the image size. */

        endBuff = pkt->b;
        numBytes = (UINT16)(endBuff - beginBuff);

        /* this is the first AU initialize for beginning of image collection */
        if (auct == 0) {
            service->imageData.imageSize = 0;
            service->imageData.bp = service->imageData.image;
            service->imageData.league = league;
            service->imageData.logoID = logoID;
            service->imageData.logoVer = logoVer;
            service->imageData.lastAU = 0;
            service->imageData.offset = offset;
            service->imageData.headerSize = numBytes;

            EVENT_PKT("STARTED COLLECTING: AU: %u/%u, "
                "logoID: %u, logoVer: %u, offset: %u",
                 auct, autot, logoID, logoVer, offset);
        } else {
            /* if the current AU is not equal to the last AU + 1 then we missed an AU so stop */
            if (auct != (service->imageData.lastAU + 1)) {
                DEBUG_PKT("Skipped non sequential AU#%u", auct);
                break;
            }

            /* if this is not the first AU, then make sure first AU was received and 
               AU header values match with the first AU, otherwise there is an error. */
            if ((service->imageData.league  != league)  ||
                (service->imageData.logoID  != logoID)  ||
                (service->imageData.logoVer != logoVer) ||
                (service->imageData.offset  != offset)) {
                DEBUG_PKT("Skipped AU#%u: "
                    "logoID: %u, logoVer: %u, offset: %u",
                    auct, logoID, logoVer, offset);
                break;
            }

            service->imageData.lastAU = auct;
        }

        /* process the image part of the AU */
        bytesToCopy = (UINT16)(pkt->e - pkt->b);
        service->imageData.imageSize = (UINT16)(service->imageData.imageSize + bytesToCopy);
        sizeToCheck = (offset == 0) ? (UINT32)service->imageData.imageSize :
            (UINT32)(service->imageData.imageSize + service->imageData.headerSize);
        if (offset > (service->imageData.headerSize + SXM_SPORTSLOGO_LOGO_SIZE_BYTES_MAX) ||
            sizeToCheck > (offset + SXM_SPORTSLOGO_LOGO_SIZE_BYTES_MAX))
        {
            ERROR_PKT("Image data size exceeded maximum %u. "
                "AU#%u: logoID: %u, logoVer: %u, offset: %u",
                SXM_SPORTSLOGO_LOGO_SIZE_BYTES_MAX,
                auct, logoID, logoVer, offset);
            break;
        }

        /* copy image data */
        memcpy(service->imageData.bp, pkt->b, bytesToCopy);
        service->imageData.bp += bytesToCopy;

        DEBUG_PKT("SAVED AU %u/%u, "
            "logoID: %u, logoVer: %u, offset: %u",
            auct, autot, logoID, logoVer, offset);

        /* save image(s) to file(s) when done */
        if (autot == auct) {

            if (service->imageData.offset == 0) {
                /* if F+OFFSET is 0, only 1 image and it is type "Both" */
                bckgnd = 'b';
                fileSize = service->imageData.imageSize;
            } else {
                /* if F+OFFSET not 0, 2 images and the first is type "Dark" */
                offset = (UINT16)(service->imageData.offset - service->imageData.headerSize);
                bckgnd = 'd';
                fileSize = offset;
            }

            sxm_sportslogo_make_logo_fname(fname, sizeof(fname), logoID, logoVer, league, bckgnd);
            fileSaved = sxm_sportslogo_save_logo_fname(fname, service->imageData.image, fileSize);
            if (FALSE == fileSaved) {
                break;
            }

            /* check if have light image and handle it */
            if (service->imageData.offset != 0) {
                fileSize = (UINT16)(service->imageData.imageSize - offset);
                bckgnd = 'l';

                sxm_sportslogo_make_logo_fname(fname, sizeof(fname), logoID, logoVer, league, bckgnd);
                fileSaved = sxm_sportslogo_save_logo_fname(fname, service->imageData.image + offset, fileSize);
                if (FALSE == fileSaved) {
                    break;
                }
            }

            DATA_LOCK();

            /* start update transaction */
            rc = sxm_tfile_start(service->dbfile);
            if (SXM_E_OK == rc) {

                /* Fallback logo never gets updated OTA so do not need to worry about it.
                   At this point image files were saved with no issues,
                   need to update runtime configuration and deleted prev file versions */
                if (service->imageData.offset == 0) {
                    /* only 1 image and it is type "Both" */
                    sxm_sportslogo_make_logo_fname(fname, sizeof(fname), logoID,
                        sportsLogoVersionInfo.logoVerInfo[league][logoID].logoVer,
                        league, 'b');

                    sxm_file_remove('F', SXM_SPORTSLOGO_SERVICE_NAME, fname);

                    /* update to new version */
                    sportsLogoVersionInfo.logoVerInfo[league][logoID].valid = 1;
                    sportsLogoVersionInfo.logoVerInfo[league][logoID].logoVer = logoVer;
                }
                else {
                    /* 2 images dark and light */
                    sxm_sportslogo_make_logo_fname(fname, sizeof(fname), logoID,
                        sportsLogoVersionInfo.logoVerInfo[league][logoID].logoVer,
                        league, 'l');
                    sxm_file_remove('F', SXM_SPORTSLOGO_SERVICE_NAME, fname);

                    sxm_sportslogo_make_logo_fname(fname, sizeof(fname), logoID,
                        sportsLogoVersionInfo.logoVerInfo[league][logoID].logoVer,
                        league, 'd');
                    sxm_file_remove('F', SXM_SPORTSLOGO_SERVICE_NAME, fname);

                    /* update to new version */
                    sportsLogoVersionInfo.logoVerInfo[league][logoID].valid = 1;
                    sportsLogoVersionInfo.logoVerInfo[league][logoID].logoVer = logoVer;
                }

                /* commit current transactions */
                rc = sxm_tfile_commit(service->dbfile);
                if (SXM_E_OK == rc) {
                    /* to keep the request callback and it's argument */
                    req = service->request;
                    user = service->usercx;
                }
                else {
                    sxm_tfile_cancel(service->dbfile);
                    ERROR_DBF("DB commit failed (rc=%d)", rc);
                }
            }
            else {
                ERROR_DBF("DB transaction start failed (rc=%d)", rc);
            }

            DATA_UNLOCK();
        }

    } while (0);

    if ((SXM_E_OK == rc) && (TRUE == fileSaved))
    {
        /* notify appication image changed */
        if (req != NULL)
        {
            /* in this case both assignment and logo file updated */
            req(SXM_SPORTSLOGO_UPDATE,
                SXM_SPORTSLOGO_ASSIGNMENT_TABLE,
                league, 0, user);
            req(SXM_SPORTSLOGO_UPDATE,
                SXM_SPORTSLOGO_LOGO_FILE_UPDATE,
                logoID, logoVer, user);
        }
        EVENT_PKT("PROCESSED LOGO FILE: "
            "logoID: %u, logoVer: %u, offset: %u",
            logoID, logoVer, offset);
    }

    return;
}

/*****************************************************************************//**
 *
 * \brief Save sports logo to file.
 * 
 * This function saves sports logo to file system.
 *
 * \param[in] fname       File name where sports logo is saved to.
 * \param[in] pImageData  Pointer to image data.
 * \param[in] fileSize    Size of image data in bytes.
 * \param[out] ret        TRUE if operation sucessfull and FALSE otherwise.
 *
 ********************************************************************************/
static BOOL sxm_sportslogo_save_logo_fname(char *fname, byte *pImageData, UINT16 fileSize) {
    BOOL rc = FALSE;
    size_t sz = 0;

    /* if this file already exists then no need to continue */
    if ((sxm_file_size('F', SXM_SPORTSLOGO_SERVICE_NAME, fname, &sz) == -1) || (sz == 0)) {
        DATA_LOCK();

        /* save "dark" or "both" image received */
        if (sxm_file_save(SXM_SPORTSLOGO_SERVICE_NAME, fname, pImageData, fileSize) == 0) {
            rc = TRUE;
        }
        else {
            ERROR_PKT("File '%s' saving failed", fname);
        }

        DATA_UNLOCK();
    }
    else {
        DEBUG_PKT("File '%s' already saved", fname);
    }

    return rc;
}

/*****************************************************************************//**
 *
 * \brief Handle incoming data packets for the Assignment Table Carousel.
 * 
 * This function decodes data packets for Sports Logos Assignment carousel.
 *
 * \param[in] pkt       Pointer to the data stream to decode.
 *
 ********************************************************************************/
static void sxm_sportslogo_handle_assignment(SXMBitBuff *pkt) {
    UINT16 laver;
    UINT8 league;
    UINT8 count;

    sportsLogoAssignmentData *pAssignmentDataTemp = &service->assignmentDataTemp;

    DEBUG_PKT("Enter Sports Logo Image Assignment");

    /* read logo assignment version */
    NEXT_TO(UINT16, laver, SXM_SPORTSLOGO_LAVER_SIZE);

    /* read league for which assigment table is received */
    NEXT_TO(UINT8, league, SXM_SPORTSLOGO_LEAGUE_SIZE);

    /* if league is good and received version is different than what we have need to process payload */
    if (league < SXM_SPORTS_LOGO_LEAGUE_COUNT_MAX) {
        if (laver == sportsLogoCurAssignmentTabVer(league)) {
            DEBUG_PKT("Skipped saved version %u", laver);
        }
        else
        {
            /* store league and its verstion for current assingment */
            pAssignmentDataTemp->league = league;
            pAssignmentDataTemp->laver = laver;

            /* parse logo count */
            NEXT_TO(UINT8, pAssignmentDataTemp->lcnt, SXM_SPORTSLOGO_LCNT_SIZE);

            /* get logo id list */
            for (count = 0; count < pAssignmentDataTemp->lcnt; count++) {
                 /* extract logo id if present */
                if (FLAG()) {
                    NEXT_TO(UINT8, pAssignmentDataTemp->tlogoid[count], SXM_SPORTSLOGO_LOGOID_SIZE);
                } else {
                   pAssignmentDataTemp->tlogoid[count] = SXM_SPORTSLOGO_INVALID_LOGO_ID;
                }
            }

            /* parse delete count */
            NEXT_TO(UINT8, pAssignmentDataTemp->dcnt, SXM_SPORTSLOGO_DCNT_SIZE);
            /* get delete logo id list */
            for (count = 0; count < pAssignmentDataTemp->dcnt; count++) {
                NEXT_TO(UINT8, pAssignmentDataTemp->dlogoid[count], SXM_SPORTSLOGO_LOGOID_SIZE);
            }

            /* check for extra data and consume it if present */
            if (FLAG()) {
                UINT8 extcnt;
                NEXT_TO(UINT8, extcnt, SXM_SPORTSLOGO_EXTCNT_SIZE);
                SKIP((extcnt + 1) * SXM_ARCH_BITS_IN_BYTE);
            }

            /* allign for stuffing bits */
            ALIGN();

            /* if no errors in parsing assignment data go ahead and process it */
            if (pkt->err == 0) {
                int rc = SXM_E_OK;
               rc = sxm_sportslogo_process_assignment_data(pAssignmentDataTemp);
               if (SXM_E_OK == rc) {
                   EVENT_PKT("PROCESSED ASSIGNMENT LAVER %u LEAGUE %u", laver, league);
               }
            }
        }
    }
    else {
        ERROR_PKT("Unsupported LEAGUE: %u", league);
    }

    return;
}

static void sxm_sportslogo_make_logo_fname_light(char *fname, size_t size, UINT8 id, UINT8 ver, UINT8 leagueId) {
    sxm_snprintf(fname, size, "S%c%02d_Tl_V%03d.png", lType[leagueId], id, ver);
}

static void sxm_sportslogo_make_logo_fname_dark(char *fname, size_t size, UINT8 id, UINT8 ver, UINT8 leagueId) {
    sxm_snprintf(fname, size, "S%c%02d_Td_V%03d.png", lType[leagueId], id, ver);
}

static void sxm_sportslogo_make_logo_fname_both(char *fname, size_t size, UINT8 id, UINT8 ver, UINT8 leagueId) {
    sxm_snprintf(fname, size, "S%c%02d_Tb_V%03d.png", lType[leagueId], id, ver);
}

static void sxm_sportslogo_make_logo_fallback_fname_light(char *fname, size_t size, UINT8 ver) {
    sxm_snprintf(fname, size, "SS00_Tl_V%03d.png", ver);
}

static void sxm_sportslogo_make_logo_fallback_fname_dark(char *fname, size_t size, UINT8 ver) {
    sxm_snprintf(fname, size, "SS00_Td_V%03d.png", ver);
}

static void sxm_sportslogo_make_logo_fname(char *fname, size_t size, UINT8 id, UINT8 ver, UINT8 leagueId, char bckgnd) {
    sxm_snprintf(fname, size, "S%c%02d_T%c_V%03d.png", lType[leagueId], id, bckgnd, ver);
}

static int sxm_sportslogo_load_image(SXMSportsLogoImage *ret) {
    int rc;
    rc = sxm_image_init(&ret->img, 'F', SXM_SPORTSLOGO_SERVICE_NAME,
                        NULL, SXM_IMAGE_UNKNOWN_SIZE);
    if ((rc == SXM_E_OK) && (ret->img.size > SXM_SPORTSLOGO_LOGO_SIZE_BYTES_MAX)) {
        rc = SXM_E_NOENT;
        ret->img.size = 0U;
    }
    return rc;
}

/*****************************************************************************//**
 *
 * \brief Extract the desired Sports Logo without data lock.
 *
 *
 * \param[in] leagueId  League identifier for league logo requested.
 * \param[in] teamId    Team identifier for team logo requested.
 * \param[in] bType     Background for which logo is requested.
 * \param[out] ret      Provided by the OEM developer as free space to copy the selected logo into.
 *
 * \retval  SXM_E_OK        Image retrieved successfully.
 * \retval  SXM_E_NOENT     No image found.
 *
 ********************************************************************************/
static INT32 sxm_sportslogo_protocol_extract_logo_unlocked(UINT8 leagueId, UINT8 teamId, SPORTS_LOGO_BTYPE bType, SXMSportsLogoImage *ret) {

    INT32 rc = SXM_E_OK;
    UINT8 logoId = 0, logoVer = 0;


    BOOL setUpFallbackLogoFlag = FALSE;

    /* has assignment table been processed and have logo id for league/team specified */
    if (sportsLogoCurAssignmentTabVer(leagueId) != SXM_SPORTSLOGO_ASSIGN_TABLE_VER_INVAL) {

        if (sportsLogoAssignmentInfoValidFlag(leagueId, teamId)) {

            logoId = sportsLogoAssignmentInfoSportsLogoId(leagueId, teamId);

            if (sportsLogoVersionInfo.logoVerInfo[leagueId][logoId].valid) {
                logoVer = sportsLogoVersionInfo.logoVerInfo[leagueId][logoId].logoVer;
            }
            else {
                /* try to get generic league logo */
                teamId = 0;
                if (sportsLogoAssignmentInfoValidFlag(leagueId, teamId)) {

                    logoId = sportsLogoAssignmentInfoSportsLogoId(leagueId, teamId);

                    if (sportsLogoVersionInfo.logoVerInfo[leagueId][logoId].valid) {
                        logoVer = sportsLogoVersionInfo.logoVerInfo[leagueId][logoId].logoVer;
                    }
                    else {
                        setUpFallbackLogoFlag = TRUE;
                    }
                }
                else {
                    setUpFallbackLogoFlag = TRUE;
                }
            }
        }
        else {
            /* try to get generic league logo */
            teamId = 0;
            if (sportsLogoAssignmentInfoValidFlag(leagueId, teamId)) {

                logoId = sportsLogoAssignmentInfoSportsLogoId(leagueId, teamId);

                if (sportsLogoVersionInfo.logoVerInfo[leagueId][logoId].valid) {
                    logoVer = sportsLogoVersionInfo.logoVerInfo[leagueId][logoId].logoVer;
                }
                else {
                    setUpFallbackLogoFlag = TRUE;
                }
            }
            else {
                setUpFallbackLogoFlag = TRUE;
            }
        }
    }
    else {
        setUpFallbackLogoFlag = TRUE;
    }

    /* could not find necessary info do fallback */
    if (setUpFallbackLogoFlag) {
        if (sportsLogoFallbackInfo.valid) {
            logoId = 0;
            logoVer = sportsLogoFallbackInfo.logoVer;
        }
        else {
            rc = SXM_E_NOENT;
        }
    }

    /* if everything is OK get the image data */
    if (rc == SXM_E_OK) {
        rc = sxm_sportslogo_protocol_extract_logo_by_id_unlocked(leagueId, logoId, logoVer, bType, setUpFallbackLogoFlag, ret);
    }

    return rc;
}

/*****************************************************************************//**
 *
 * \brief Extract the desired Sports Logo given Logo ID and version without data locking
 *
 * \param[in]  leagueId  League identifier for logo requested
 * \param[in]  logoId    Image identifier for logo requested
 * \param[in]  logoVer   Version for logo requested
 * \param[in]  bType     Background type (LIGHT or DARK)
 * \param[out] ret       Provided by the OEM developer as free space to copy the selected logo into
 *
 * \retval  SXM_E_OK     Image retrieved successfully.
 * \retval  SXM_E_NOENT  No image found.
 *
 ********************************************************************************/
static INT32 sxm_sportslogo_protocol_extract_logo_by_id_unlocked(UINT8 leagueId, UINT8 logoId, UINT8 logoVer,
    SPORTS_LOGO_BTYPE bType, BOOL setUpFallbackLogoFlag, SXMSportsLogoImage *ret) {

    INT32 rc = SXM_E_OK;

    ret->ll = 0;
    ret->lId = logoId;
    ret->lVer = logoVer;
    ret->fallbackLogoFlag = (UINT8)setUpFallbackLogoFlag;
    ret->img.format = SXM_IMAGE_PNG;

    /* check if doing fallback logo or not */
    if (setUpFallbackLogoFlag == TRUE) {

        if (bType == LIGHT) {
            sxm_sportslogo_make_logo_fallback_fname_light(
                &ret->img.desc.file[0], sizeof(ret->img.desc.file), logoVer);
        }
        else {
            sxm_sportslogo_make_logo_fallback_fname_dark(
                &ret->img.desc.file[0], sizeof(ret->img.desc.file), logoVer);
        }

        rc = sxm_sportslogo_load_image(ret);
    }
    else {

        if (bType == LIGHT) {
            sxm_sportslogo_make_logo_fname_light(
                &ret->img.desc.file[0], sizeof(ret->img.desc.file), logoId, logoVer, leagueId);
        }
        else {
            sxm_sportslogo_make_logo_fname_dark(
                &ret->img.desc.file[0], sizeof(ret->img.desc.file), logoId, logoVer, leagueId);
        }
        rc = sxm_sportslogo_load_image(ret);
    }

    /* if did not find get image for both backgrounds */
    if (rc != SXM_E_OK) {
        sxm_sportslogo_make_logo_fname_both(&ret->img.desc.file[0], sizeof(ret->img.desc.file), logoId, logoVer, leagueId);
        rc = sxm_sportslogo_load_image(ret);
    }

    /* remap to no entry */
    if (rc != SXM_E_OK) {
        rc = SXM_E_NOENT;
    }

    return rc;
}

/*****************************************************************************//**
 *
 * \brief Handle completed AU for the Sports Logo service.
 * 
 * This function is called when the low-level interface determines a complete
 * Sports Logo AU has been received. First it validates the message and checks
 * the PVN to make sure the message can be decoded. Then it checks the Carousel
 * ID. If the Carousel ID is known then the appropriate function will be called 
 * to complete decoding the AU.
 *
 * \param[in] buff       Pointer to the data stream to decode.
 * \param[in] pl         Size of the data in buff.
 * \param[in] dsuser     Pointer to user data.
 ********************************************************************************/
void sxm_sportslogo_complete_au(byte *buff, int pl, ptr dsuser) {
    SXMBitBuff apkt;
    SXMBitBuff *pkt = &apkt;
    uint readValue;

    UNUSED_VAR(dsuser);

#ifdef SXM_DEBUG_PKT_METRICS
    // Update statistics
    sportslogo_packets++;
    sportslogo_bytes += pl;
#endif //#ifdef SXM_DEBUG_PKT_METRICS

    char inputData[4096];

    sxm_bitbuff_setup(pkt, buff, (uint)(pl - CRC_BYTELEN));
    memcpy(inputData, buff, 4096);

    /* get the PVN and validate the version number, if it is invalid then exit */
    NEXT(readValue, SXM_SPORTSLOGO_PVN_SIZE);
    if  (readValue != SXM_SPORTSLOGO_PVN) {
        ERROR_PKT("Wrong PVN: %d != %u",
                  readValue, SXM_SPORTSLOGO_PVN);
        return;
    }

    if (sxm_crc32_check(buff, (uint)pl, &readValue) == 0) {
        WARN_PKT("CRC check failed. AU CRC: 0x%X", readValue);
        return;
    }

    /* get the carousel ID, 0 file, 1 associations */
    NEXT(readValue, SXM_SPORTSLOGO_CARID_SIZE);
    DEBUG_PKT("CARID = %d", readValue);
    switch (readValue) {
        case SXM_SPORTSLOGO_FILES_CARID:
            sxm_sportslogo_handle_logo_file(pkt);
            break;
        case SXM_SPORTSLOGO_ASSIGNMENT_CARID:
            sxm_sportslogo_handle_assignment(pkt);
            break;
        default:
            ERROR_PKT("Unknown sportslogo Carousel %u", readValue);
            break;
    }

    return;
}

/*****************************************************************************//**
 *
 * \brief Starts internal protocol for the Sports Logo service.
 * 
 * This function starts the Sports Logo service. 
 *
 * \param[in] ims       Pointer to the service structure.
 *
 * \retval SXM_E_OK     Service started successfully.
 *
 ********************************************************************************/
INT32 sxm_sportslogo_protocol_start(SportsLogoService *ims) {
    
    int rc = SXM_E_OK;
    uint schema;

    do
    {
        service = ims;

        service->dbfile = sxm_tfile_open('W', SXM_SPORTSLOGO_SERVICE_NAME, 
            SXM_SPORTSLOGO_DB_NAME, "r+b", SXM_SPORTSLOGO_SERVICE_NAME, &schema, &rc);

        /* verify the T-file is good */
        if (service->dbfile == NULL)
        {
            ERROR_DBF("Failed to open %s file (%d)", SXM_SPORTSLOGO_DB_NAME, rc);
            break;
        }

        if (schema != SXM_SPORTSLOGO_TFILE_SCHEMA_VERSION)
        {
            ERROR_DBF("Failed to open transaction file %d vs expected %d",
                (int)schema, SXM_SPORTSLOGO_TFILE_SCHEMA_VERSION);
            rc = SXM_E_BAD_DB;
            break;
        }

        if ((service->root = (SportsLogoRootBlock *)sxm_tfile_root(service->dbfile)) == NULL)
        {
            ERROR_DBF("Failed to get root of tfile");
            rc = SXM_E_BAD_DB;
            break;
        }
    } while (FALSE);

    /* clean up if something went wrong */
    if (rc != SXM_E_OK)
    {
        // Close the DB file if it exists
        if (service->dbfile) {
            sxm_tfile_close(service->dbfile);
            service->dbfile = NULL;
        }
    }

    return rc;
}

/*****************************************************************************//**
 *
 * \brief Stops internal protocol for the Sports Logo service.
 * 
 * This function stops the Sports Logo service. 
 *
 * \retval SXM_E_OK     Service stopped successfully.
 *
 ********************************************************************************/
INT32 sxm_sportslogo_protocol_stop(SportsLogoService *ims) {

    UNUSED_VAR(ims);

    /* Close the DB file if it exists */
    if (service->dbfile) {
        sxm_tfile_close(service->dbfile);
        service->dbfile = NULL;
    }
    service = NULL;

    return SXM_E_OK;
}

/************************************************************************
 *                                                                      *
 *            User Collection and Extraction Requests                   *
 *            =======================================                   *
 *                                                                      *
 ************************************************************************/

 /*****************************************************************************//**
  *
  * \brief Extract the desired Sports Logo.
  *
  *
  * \param[in] leagueId  League identifier for league logo requested.
  * \param[in] teamId    Team identifier for team logo requested.
  * \param[in] bType     Background for which logo is requested.
  * \param[out] ret      Provided by the OEM developer as free space to copy the selected logo into.
  *
  * \retval  SXM_E_OK        Image retrieved successfully.
  * \retval  SXM_E_NOENT     No image found.
  *
  ********************************************************************************/
INT32 sxm_sportslogo_protocol_extract_logo(UINT8 leagueId, UINT8 teamId, SPORTS_LOGO_BTYPE bType, SXMSportsLogoImage *ret) {
    INT32 rc;

    DATA_LOCK();
    rc = sxm_sportslogo_protocol_extract_logo_unlocked(leagueId, teamId, bType, ret);
    DATA_UNLOCK();

    return rc;
}

/*****************************************************************************//**
 *
 * \brief Extract the desired Sports Logo given Logo ID and version without data locking
 *
 * \param[in]  leagueId  League identifier for logo requested
 * \param[in]  logoId    Image identifier for logo requested
 * \param[in]  logoVer   Version for logo requested
 * \param[in]  bType     Background type (LIGHT or DARK)
 * \param[out] ret       Provided by the OEM developer as free space to copy the selected logo into
 *
 * \retval  SXM_E_OK     Image retrieved successfully.
 * \retval  SXM_E_NOENT  No image found.
 *
 ********************************************************************************/
INT32 sxm_sportslogo_protocol_extract_logo_by_id(UINT8 leagueId, UINT8 logoId, UINT8 logoVer, SPORTS_LOGO_BTYPE bType, SXMSportsLogoImage *ret) {

    INT32 rc = SXM_E_OK;

    DATA_LOCK();
    rc = sxm_sportslogo_protocol_extract_logo_by_id_unlocked(leagueId, logoId, logoVer, bType, FALSE, ret);
    DATA_UNLOCK();

    return rc;
}

/*****************************************************************************//**
 *
 * \brief Extracts assignment table
 * 
 *
 * \param[out] ret      Provided by the OEM developer as free space to copy the assignment table into.
 *
 * \retval  NONE
 *
 ********************************************************************************/
void sxm_sportslogo_protocol_extract_assignment_table(SXMSportsLogoAssignmentTable *ret) {
    int leagueId, teamId, logoId;

    DATA_LOCK();

    /* fallback info */
    ret->versionInfo.fallbackVerInfo.valid = sportsLogoFallbackInfo.valid;
    ret->versionInfo.fallbackVerInfo.logoVer = sportsLogoFallbackInfo.logoVer;

    /* process image id assignment info */
    for (leagueId = 0; leagueId < SXM_SPORTS_LOGO_LEAGUE_COUNT_MAX; leagueId++) {
        ret->assignmentInfo.assignmentInfoLeague[leagueId].laver = (UINT16)sportsLogoCurAssignmentTabVer(leagueId);
        if (sportsLogoCurAssignmentTabVer(leagueId) != SXM_SPORTSLOGO_ASSIGN_TABLE_VER_INVAL) {
            for (teamId = 0; teamId < SXM_SPORTS_LOGO_TEAM_MAX_COUNT; teamId++) {
                /* process logo id assignment info */
                ret->assignmentInfo.assignmentInfoLeague[leagueId].sportsLogoAssignLogoId[teamId].valid =
                    sportsLogoAssignmentInfoValidFlag(leagueId, teamId);
                ret->assignmentInfo.assignmentInfoLeague[leagueId].sportsLogoAssignLogoId[teamId].sportsLogoId =
                    sportsLogoAssignmentInfoSportsLogoId(leagueId, teamId);
            }
        }
        for(logoId = 0; logoId < SXM_SPORTSLOGO_ID_SIZE_MAX; logoId++) {
            /* process logo version assignment info */
            ret->versionInfo.logoVerInfo[leagueId][logoId].valid = 
                sportsLogoVersionInfoValidFlag(leagueId, logoId);

            ret->versionInfo.logoVerInfo[leagueId][logoId].logoVer = 
                sportsLogoVersionInfoSportsLogoVer(leagueId, logoId);
        }
    }   

    DATA_UNLOCK();
}
#endif
