/******************************************************************************/
/*                Copyright (c) Sirius XM Satellite Radio, Inc.               */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Satellite Radio, Inc.      */
/******************************************************************************/
/***************************************************************************//**
 *
 * \file sxm_hqcclogo_protocol.c
 * \author Eugene Lopatukhin
 * \date 11/13/2019                          
 *
 * Protocol level Implementation of the SXM SDK for High Quality Integrated Channel/Category Logo Service
 *
 ********************************************************************************/

#include <sxm_build.h>

#if SXM_USE_HQCCLOGO

#define DEBUG_TAG "hqcclogo"

#include "sxm_typ.h"
#include "cclogo/sxm_hqcclogo_internal.h"
#include "wbmd/sxm_wbmd_internal.h"
#include "util/sxm_image_internal.h"

#ifdef SXM_DEBUG_PKT_METRICS
SXESDK_API UINT32 hqcclogo_packets;
SXESDK_API UINT32 hqcclogo_bytes;
#endif

/* macro for marking CFile data to be saved */
#define SXM_HQCCLOGO_SAVE_TABLE()           BITSET(service->hqccLogoCycleSectionUpdate, HQCCLOGO_SECTION_TAB_OFFSET)
#define SXM_HQCCLOGO_SAVE_DELETE()          BITSET(service->hqccLogoCycleSectionUpdate, HQCCLOGO_SECTION_DEL_OFFSET)

/* service pointer */
static HQCCLogoService *service = NULL;

/* current version for each Logo table, from Version Table which is part of WBMD service */
static UINT32 verHqChannel = SXM_HQCCLOGO_LAVER_INVAL;
static UINT32 verHqCategory = SXM_HQCCLOGO_LAVER_INVAL;
static UINT32 verHqSuperCat = SXM_HQCCLOGO_LAVER_INVAL;

static char hqcclogoType[] = {'l', 'd', 'b'};

/* logo file name build helpers */
static char hqcclogoUseGroup[] = { 'C', 'S', 'T', 'F' };
static char *hqcclogoFileType[] = { SXM_HQCCLOGO_LOGO_FNAME_PNG_EXTENSION, SXM_HQCCLOGO_LOGO_FNAME_SVG_EXTENSION };

static UINT8 hqFileTypeToImageFormatMap[] = { SXM_IMAGE_PNG, SXM_IMAGE_SVGZ };


static void sxm_hqcclogo_handle_logo_file(SXMBitBuff *pkt, UINT32 carid);
static void sxm_hqcclogo_handle_assignment_ch(SXMBitBuff *pkt);
static void sxm_hqcclogo_handle_assignment_cat_scat(SXMBitBuff *pkt);
static int sxm_hqcclogo_handle_delete_file_list(SXMBitBuff *pkt);
static void sxm_hqcclogo_delete_file(UINT8 type, UINT16 id, BOOL keepVer, UINT8 ver);
static INT32 sxm_hqcclogo_cfile_open(void);
static void sxm_hqcclogo_def_tab_param_init(void);
static void sxm_hqcclogo_tab_instance_init(void);
static INT32 sxm_read_default(UINT8 type, UINT8 bckgnd, ccLogoImage *ret, UINT16 *pFileType);
static INT32 sxm_read_fallback(UINT8 bckgnd, ccLogoImage *ret, UINT16 *pFileType);
static INT32 hqcclogo_image_init(ccLogoImage *ret, char type);
static ccLogoAssignmentData *sxm_hqlogo_get_current_table(UINT8 type);


#define DATA_LOCK() sxm_mutex_lock(&(service->service_mutex))
#define DATA_UNLOCK() sxm_mutex_unlock(&(service->service_mutex))


/* Special debug macros */
#define SXM_HQCCLOGO_LOG_AU_PACKET(_carId, _auSize) \
    DEBUG_PKT("Incoming AU (CARID: %u, Size: %u)", (_carId), (_auSize))

#define SXM_HQCCLOGO_LOG_FILE_AU(_carId, _auct, _autot, _hqLogoUse, _hqLogoId, _hqLogoVer, _hqLogoFormat, _offset) \
    DEBUG_PKT("STARTED COLLECTING (CARID: %u, AU: %u/%u, hqLogoUse: %u, " \
              "hqLogoID: %u, hqLogoVer: %u, hqLogoFormat: %u, offset: %u)", (_carId), (_auct), \
              (_autot), (_hqLogoUse), (_hqLogoId), (_hqLogoVer), (_hqLogoFormat), (_offset))

#define SXM_HQCCLOGO_LOG_FILE_DATA_COMPLETE(_carId, _logoUse, _logoId, _logoVer, _offset) \
    EVENT_PKT("PROCESSED LOGO FILE (CARID: %u, logoUse: %u, logoID: %u," \
              " logoVer: %u, offset: %u)", (_carId), (_logoUse), \
              (_logoId), (_logoVer), (_offset))

#define SXM_HQCCLOGO_LOG_ASSIGNMENT_DATA_COMPLETE(_laver, _atype) \
    EVENT_PKT("PROCESSED ASSIGNMENT (LAVER: %u, ATYPE: %u)", (_laver), (_atype))

#define SXM_HQCCLOGO_LOG_DELETE_LIST_AU(_ldver) \
    DEBUG_PKT("Delete List AU (LDVER: %u)", (_ldver))

#define SXM_HQCCLOGO_LOG_DELETE_LIST_DATA_COMPLETE(_ldver) \
    EVENT_PKT("PROCESSED LOGO DELETE LIST (LDVER: %u)", (_ldver))


/*****************************************************************************//**
 *
 * \brief Update the Assignment Table version number.
 * 
 * This function is a helper function used to update a given Assignment Table. The new 
 * version is saved and the Assignment slots are checked. If the new
 * version is in one of the slots then the CURRENT flags are updated. If the 
 * new version has not been saved in either slot then both CURRENT flags are
 * cleared.
 *
 * \param[in]   version - The new Assignment Table version number.
 * \param[in]   slot0   - Pointer to SLOT0 of the Assignment Table.
 * \param[in]   slot1   - Pointer to SLOT1 of the Assignment Table.
 *
 * \retval      TRUE        Table has been updated, it must be updated.
 * \retval      FALSE       Table has not changed, do not update.
 *
 ********************************************************************************/
static BOOL sxm_hqlogo_assignment_table_update(UINT16 version, ccLogoAssignmentData *slot0, ccLogoAssignmentData *slot1) {
    BOOL save = FALSE;

    if ((slot0->version == version) && (slot0->fValid == TRUE)) {
        /* if this version already saved then nothing to do */
        if (slot0->fCurrent != TRUE) {
            DATA_LOCK();
            slot0->fCurrent = TRUE;
            slot1->fCurrent = FALSE;
            DATA_UNLOCK();
            save = TRUE;
        }
    }
    else if ((slot1->version == version) && (slot1->fValid == TRUE)) {
        /* if this version already saved then nothing to do */
        if (slot1->fCurrent != TRUE) {
            DATA_LOCK();
            slot0->fCurrent = FALSE;
            slot1->fCurrent = TRUE;
            DATA_UNLOCK();
            save = TRUE;
        }
    }
    else {
        /* for some reason a new table version is received but the 
           new table has not been received */
        DATA_LOCK();
        slot0->fCurrent = FALSE;
        slot1->fCurrent = FALSE;
        DATA_UNLOCK();
    }
    return save;
}

/*****************************************************************************//**
 *
 * \brief Update the HQ Logo Channel Assignment Table version number.
 * 
 * This function is called by the Wideband Metadata Version Table function 
 * when a new HQ Logo Channel Assignment Table version is received. The new 
 * version is saved and the HQ Channel Assignment slots are checked. If the new
 * version is in one of the slots then the CURRENT flags are updated. If the 
 * new version has not been saved in either slot then both CURRENT flags are
 * cleared.
 *
 * \param[in]   version - Pointer to memory containing the updated version 
 *                        number for the Channel Assignment table.
 *
 ********************************************************************************/
void sxm_hqcclogo_cb_channel_version_update(UINT16 *version) {

    ccLogoAssignmentData *slot0 = &service->pCycleTable->slot0.chTable;
    ccLogoAssignmentData *slot1 = &service->pCycleTable->slot1.chTable;

    DEBUG_PKT("HQ LOGO CHANNEL VERSION UPDATED: %u -> %u", verHqChannel, *version);
    verHqChannel = *version;

    if (sxm_hqlogo_assignment_table_update((UINT16)verHqChannel, slot0, slot1) == TRUE) {
        DATA_LOCK();
        SXM_HQCCLOGO_SAVE_TABLE();
        DATA_UNLOCK();
        LOCK(service->request_mutex);
        if (service->request != NULL) {
            service->request(SXM_CCLOGO_ASSIGNMENT_CHANGE, SXM_CCLOGO_CHANNEL_TABLE, 0, 0, service->usercx);
        }
        UNLOCK(service->request_mutex);
    }
    return;
}

/*****************************************************************************//**
 *
 * \brief Update the HQ Logo Category Assignment Table version number.
 * 
 * This function is called by the Wideband Metadata Version Table function 
 * when a new HQ Logo Category Assignment Table version is received. The new 
 * version is saved and the HQ Category Assignment slots are checked. If the new
 * version is in one of the slots then the CURRENT flags are updated. If the 
 * new version has not been saved in either slot then both CURRENT flags are
 * cleared.
 *
 * \param[in]   version - Pointer to memory containing the updated version 
 *                        number for the Category Assignment table.
 *
 ********************************************************************************/
void sxm_hqcclogo_cb_category_version_update(UINT16 *version) {

    ccLogoAssignmentData *slot0 = &service->pCycleTable->slot0.catTable;
    ccLogoAssignmentData *slot1 = &service->pCycleTable->slot1.catTable;

    DEBUG_PKT("HQ LOGO CAT VERSION UPDATED: %u -> %u", verHqCategory, *version);
    verHqCategory = *version;

    if (sxm_hqlogo_assignment_table_update((UINT16)verHqCategory, slot0, slot1) == TRUE) {
        DATA_LOCK();
        SXM_HQCCLOGO_SAVE_TABLE();
        DATA_UNLOCK();
        LOCK(service->request_mutex);
        if (service->request != NULL) {
            service->request(SXM_CCLOGO_ASSIGNMENT_CHANGE, SXM_CCLOGO_CATEGORY_TABLE, 0, 0, service->usercx);
        }
        UNLOCK(service->request_mutex);
    }
    return;
}

/*****************************************************************************//**
 *
 * \brief Update the HQ Logo Super Category Assignment Table version number.
 * 
 * This function is called by the Wideband Metadata Version Table function 
 * when a new HQ Logo Super Category Assignment Table version is received. The new 
 * version is saved and the HQ Super Category Assignment slots are checked. If the new
 * version is in one of the slots then the CURRENT flags are updated. If the 
 * new version has not been saved in either slot then both CURRENT flags are
 * cleared.
 *
 * \param[in]   version - Pointer to memory containing the updated version 
 *                        number for the SuperCategory Assignment table.
 *
 ********************************************************************************/
void sxm_hqcclogo_cb_super_category_version_update(UINT16 *version) {
    ccLogoAssignmentData *slot0 = &service->pCycleTable->slot0.superCatTable;
    ccLogoAssignmentData *slot1 = &service->pCycleTable->slot1.superCatTable;

    DEBUG_PKT("HQ LOGO SUPER CAT VERSION UPDATED: %u -> %u", verHqSuperCat, *version);
    verHqSuperCat = *version;

    if (sxm_hqlogo_assignment_table_update((UINT16)verHqSuperCat, slot0, slot1) == TRUE) {
        DATA_LOCK();
        SXM_HQCCLOGO_SAVE_TABLE();
        DATA_UNLOCK();
        LOCK(service->request_mutex);
        if (service->request != NULL) {
            service->request(SXM_CCLOGO_ASSIGNMENT_CHANGE, SXM_CCLOGO_SUPER_CATEGORY_TABLE, 0, 0, service->usercx);
        }
        UNLOCK(service->request_mutex);
    }
    return;
}

/*****************************************************************************//**
 *
 * \brief Update the Assignment Table Database.
 * 
 * This function updates the Database File for the HQ Channel/Category Logo service. 
 * First it determines which part of the table to check (HQ Channel, HQ Super Category, HQ Category).
 * It then compares the received update to information already stored in the Database
 * (if any) and determines where to save the update. Each part of the Database has two
 * slots, allowing two versions to be saved (CURRENT and NEXT). Here is the algorithm
 * used to determine where and what to save:
 * 
 * A receiver shall use the following algorithm for managing the storage of the hq logo assignment 
 * version tables.  Let the two tables be stored in SLOT0 and SLOT1. The version of the logo assignment 
 * table that is referenced in the Integrated Metadata Version Table (HqLogoChannelVersion, HqLogoCatVersion, 
 * and HqLogoSuperCatVersion) shall be called the CURRENT version. If the receiver does not have the CURRENT 
 * version saved in either SLOT, it shall wait for that version and save it into SLOT0 before displaying any 
 * logos. If the receiver sees a version in the HQ Logo Assignment Carousel other than the CURRENT version, it 
 * shall be called the NEXT version. If the receiver does not have the NEXT version stored:
 * If the receiver has the CURRENT version stored, it shall store the NEXT version into SLOT0 if the current 
 * version is in SLOT1 and vice-versa.
 * If the receiver does not have the CURRENT version stored, it shall store the NEXT version in SLOT1.
 *
 * \param[in] aFile     Pointer to the decoded AU received.
 *
 ********************************************************************************/
static int sxm_hqcclogo_db_update(ccLogoAssignmentData *aFile) {
    ccLogoAssignmentData *slot0 = NULL;
    ccLogoAssignmentData *slot1 = NULL;
    UINT32 verCurrent = SXM_HQCCLOGO_LAVER_INVAL;
    UINT32 type = SXM_HQCCLOGO_ATYPE_INVALID;
    int rc = SXM_E_OK;

    /* first determine which table type is being saved */
    switch (aFile->atype) {
        case SXM_HQCCLOGO_ATYPE_CHAN:
            slot0 = &service->pCycleTable->slot0.chTable;
            slot1 = &service->pCycleTable->slot1.chTable;
            DATA_LOCK();
            verCurrent = verHqChannel;
            DATA_UNLOCK();
            type = SXM_CCLOGO_CHANNEL_TABLE;
            DEBUG_PKT("HQ Channel Assignment Update");
            break;
        case SXM_HQCCLOGO_ATYPE_CAT:
            slot0 = &service->pCycleTable->slot0.catTable;
            slot1 = &service->pCycleTable->slot1.catTable;
            DATA_LOCK();
            verCurrent = verHqCategory;
            DATA_UNLOCK();
            type = SXM_CCLOGO_CATEGORY_TABLE;
            DEBUG_PKT("HQ Category Assignment Update");
            break;
        case SXM_HQCCLOGO_ATYPE_SUPERCAT:
            slot0 = &service->pCycleTable->slot0.superCatTable;
            slot1 = &service->pCycleTable->slot1.superCatTable;
            DATA_LOCK();
            verCurrent = verHqSuperCat;
            DATA_UNLOCK();
            type = SXM_CCLOGO_SUPER_CATEGORY_TABLE;
            DEBUG_PKT("HQ Super Category Assignment Update");
            break;
    }

    do {
        if ((slot0 == NULL) || (slot1 == NULL)) {
            ERROR_PKT("Bad pointer");
            rc = SXM_E_ERROR;
            break;
        }
        /* does the received version match the CURRENT version */
        if (aFile->version == verCurrent) {
            /* the CURRENT version has been received, is there an 
               existing CURRENT version saved in a slot? */
            if ((slot0->fCurrent == FALSE) && (slot1->fCurrent == FALSE)) {
                /* CURRENT not saved anywhere, save in slot 0 */
                DATA_LOCK();
                memcpy(slot0, aFile, sizeof(ccLogoAssignmentData));
                slot0->fCurrent = TRUE;
                slot0->fValid = TRUE;
                SXM_HQCCLOGO_SAVE_TABLE();
                DATA_UNLOCK();
                LOCK(service->request_mutex);
                if (service->request != NULL) {
                    service->request(SXM_CCLOGO_ASSIGNMENT_CHANGE, type, 0, 0, service->usercx);
                }
                UNLOCK(service->request_mutex);
            }
            /* a CURRENT version exists, but it is not the same as the version in the 
               Version Table */
            else if (((slot0->fCurrent == TRUE) && (slot0->version != verCurrent)) ||
                    ((slot1->fCurrent == TRUE) && (slot1->version != verCurrent))) {
                sxm_hqlogo_assignment_table_update(aFile->version, slot0, slot1);
            }
        }
        /* received version is not the CURRENT, then save as the NEXT version */
        else {
            WARN_PKT("HQ Logo Assignment version (%u) does not match "
                "version in Version Table (%u) (ATYPE=%u)", aFile->version, verCurrent, aFile->atype);
            /* if the receiver does not have a CURRENT version AND the receiver does not
               have a NEXT version stored, then save data in SLOT1 */
            if ((slot0->fCurrent == FALSE) && (slot1->fCurrent == FALSE)) {
                /* check to see if this update has already been saved */
                if ((slot1->version != aFile->version) || (slot1->fValid != TRUE)) {
                    DATA_LOCK();
                    memcpy(slot1, aFile, sizeof(ccLogoAssignmentData));
                    slot1->fValid = TRUE;
                    SXM_HQCCLOGO_SAVE_TABLE();
                    DATA_UNLOCK();
                }
            }
            /* slot0 has CURRENT then save in slot1 */
            else if (slot0->fCurrent == TRUE) {
                /* check to see if this update has already been saved */
                if ((slot1->version != aFile->version) || (slot1->fValid != TRUE)) {
                    DATA_LOCK();
                    memcpy(slot1, aFile, sizeof(ccLogoAssignmentData));
                    slot1->fValid = TRUE;
                    SXM_HQCCLOGO_SAVE_TABLE();
                    DATA_UNLOCK();
                }
            }
            /* slot1 has CURRENT then save in slot0 */
            else {
                /* check to see if this update has already been saved */
                if ((slot0->version != aFile->version) || (slot0->fValid != TRUE)) {
                    DATA_LOCK();
                    memcpy(slot0, aFile, sizeof(ccLogoAssignmentData));
                    slot0->fValid = TRUE;
                    SXM_HQCCLOGO_SAVE_TABLE();
                    DATA_UNLOCK();
                }
            }
        }
    } while (0);

    return rc;
}

/*****************************************************************************//**
 *
 * \brief Delete a hq cclogo file.
 * 
 * This function deletes all versions of a given hq cclogo ID. If a given version
 * is flagged to keep, then it is skipped. All other versions that are found
 * are deleted.
 *
 * \param[in] type      The type of image:  SXM_HQCCLOGO_ATYPE_CHAN (Channel)
 *                                          SXM_HQCCLOGO_ATYPE_SUPERCAT (Super Category)
 *                                          SXM_HQCCLOGO_ATYPE_CAT (Category).
 * \param[in] id        The image ID, either provided by the Protocol or the User.
 * \param[in] keepVer   If TRUE then the file with version = ver is skipped.
 *                      If FALSE then all versions are deleted.
 * \param[in] ver       The version number for the given image ID.
 *
 ********************************************************************************/
static void sxm_hqcclogo_delete_file(UINT8 type, UINT16 id, BOOL keepVer, UINT8 ver) {
    UINT16 nextVer, i, j;
    char fName[SXM_HQCCLOGO_MAX_FILENAME_SIZE];

    for (nextVer = 0; nextVer <= SXM_HQCCLOGO_MAX_VER; nextVer ++) {
        if ((keepVer == FALSE) || (nextVer != ver)) {
            /* remove all logo variations for specific hq logo */
            for (i = 0; i < sizeof(hqcclogoType) / sizeof(hqcclogoType[0]); i++) {
                for (j = 0; j < sizeof(hqcclogoFileType) / sizeof(hqcclogoFileType[0]); j++) {
                    sxm_snprintf(fName, sizeof(fName), "L%c%04d_T%c_V%03d.%s", hqcclogoUseGroup[type], id, hqcclogoType[i], nextVer, hqcclogoFileType[j]);
                    DATA_LOCK();
                    sxm_file_remove(SXM_HQCCLOGO_IMAGE_FILE_TYPE, SXM_HQCCLOGO_SERVICE_NAME, fName);
                    DATA_UNLOCK();
                }
            }
        }
    }
    return;
}

/*****************************************************************************//**
 *
 * \brief Handle incoming data packets for the HQ Logo File Carousel.
 * 
 * This function decodes data packets for HQ Logo File carousels (both High and Low
 * priority). This may be a multiAU message. The first AU header is saved along 
 * with image data. Other headers are then checked against first header to validate
 * the AU. If the first header has the F+OFFSET field set to a non-zero value then
 * there are two images being sent, otherwise there is only one. If F+OFFSET has
 * a value it will be equal to the size of the first header plus the size of the
 * first image. The remainder of the message will be the second image. All image
 * data is saved in a buffer until the message is complete. If the message was
 * received without incident then the image(s) will be extracted from the buffer
 * and saved as a file in host memory, if not already saved.
 *
 * \param[in] pkt       Pointer to the data stream to decode.
 *
 ********************************************************************************/
static void sxm_hqcclogo_handle_logo_file(SXMBitBuff *pkt, UINT32 carid) {
    UINT8 autot = 0;
    UINT8 auct = 0;
    UINT8 hqLogoUse = 0;
    UINT16 hqLogoID = SXM_HQCCLOGO_DEFAULT_ID;
    UINT8 hqLogoVer = 0;
    UINT8 hqLogoFormat = 0;
    UINT32 offset = 0;
    UINT32 fileSize;
    UINT32 bytesToCopy = 0;
    char newFname[SXM_HQCCLOGO_MAX_FILENAME_SIZE];
    char bckgnd;
    int rc = -1;
    BOOL logoSaved = FALSE;
    UINT32 numBytes;
    UINT32 sizeToCheck;
    byte *beginBuff;
    byte *endBuff;
    BOOL validAssign = TRUE;
    ccLogoAssignmentData *aTable;
    UINT16 count;
    UINT8 group;
    size_t sz = 0;
    UINT32 imageOffset;
    BOOL foundFlag = FALSE;

    DEBUG_PKT("Enter HQ Logo File");

    do {

        /* set up image assemby buffer for caurusel id */
        imageOffset = carid;

        /* keep track of number of bytes in header, start with PVN + CARID */
        beginBuff = pkt->b - 1;

        NEXT_TO(UINT16, hqLogoID, SXM_HQCCLOGO_HQLOGOID_SIZE);
        NEXT_TO(UINT8, hqLogoVer, SXM_HQCCLOGO_HQLOGOVER_SIZE);

        NEXT_TO(UINT8, hqLogoFormat, SXM_HQCCLOGO_HQFORMAT_SIZE);
        /* verify value for HQFORMAT is valid, else do not process */
        if (hqLogoFormat > SXM_HQCCLOGO_HQLOGOFMAT_MAX_VAL) {
            ERROR_PKT("Unsupported HQFORMAT: %u", hqLogoFormat);
            break;
        }
        NEXT_TO(UINT8, hqLogoUse, SXM_HQCCLOGO_HQLOGOUSE_SIZE);

        /* is the image Offset present? */
        if (FLAG()) {
            NEXT_TO(UINT32, offset, SXM_HQCCLOGO_HQOFFSET_SIZE);
        }

        /* get total num of au's*/
        NEXT_TO(UINT8, autot, SXM_HQCCLOGO_HQAUTOT_SIZE);
        
        /* get au position in series */
        NEXT_TO(UINT8, auct, SXM_HQCCLOGO_HQAUCT_SIZE);

        /* consume stuffing bytes*/
        ALIGN();

        if (0 != pkt->err) {
            ERROR_PKT("AU Header reading failed");
            break;
        }

        /* Done with header, determine how many bytes were used, this is needed in case we have two images
           with F+OFFSET field set. In this case the value for F+OFFSET is determined starting at the 
           beginning of the first header so those bytes must be accounted for when determining where the second
           image starts. Then they must be subtracted when determining the image size. */
        endBuff = pkt->b;
        numBytes = endBuff - beginBuff;

        /* this is the first AU initialize for beginning of image collection */
        if (auct == 0) {
            /* make sure image parameters are valid before continuing, this will validate both HQLOGOUSE and HQLOGOID fields */
            switch (hqLogoUse) {
                case SXM_HQCCLOGO_ATYPE_CHAN:
                    if (hqLogoID > SXM_HQCCLOGO_CHAN_LOGOID_MAX) {
                        ERROR_PKT("Unsupported HQ Channel Logo ID: %u", hqLogoID);
                        validAssign = FALSE;
                    }
                    break;
                case SXM_HQCCLOGO_ATYPE_SUPERCAT:
                    if (hqLogoID > SXM_HQCCLOGO_SUPERCAT_LOGOID_MAX) {
                        ERROR_PKT("Unsupported HQ Supercategory Logo ID: %u", hqLogoID);
                        validAssign = FALSE;
                    }
                    break;
                case SXM_HQCCLOGO_ATYPE_CAT:
                    if (hqLogoID > SXM_HQCCLOGO_CAT_LOGOID_MAX) {
                        ERROR_PKT("Unsupported HQ Category Logo ID: %u", hqLogoID);
                        validAssign = FALSE;
                    }
                    break;
                default:
                    ERROR_PKT("Unsupported HQOGOUSE: %u", hqLogoUse);
                    validAssign = FALSE;
                    break;
            }

            /* if image sent with invalid HQLOGOUSE or HQLOGOID then do not save */
            if (validAssign == FALSE) {
                break;
            }

            /* valid image data, start processing */
            service->imageData[imageOffset].imageSize = 0;
            service->imageData[imageOffset].bp = service->imageData[imageOffset].image;
            service->imageData[imageOffset].hqLogoUse = hqLogoUse;
            service->imageData[imageOffset].hqLogoID = hqLogoID;
            service->imageData[imageOffset].hqLogoVer = hqLogoVer;
            service->imageData[imageOffset].hqLogoFormat = hqLogoFormat;
            service->imageData[imageOffset].lastAU = 0;
            service->imageData[imageOffset].offset = offset;
            service->imageData[imageOffset].headerSize = numBytes;


            SXM_HQCCLOGO_LOG_FILE_AU(carid, auct, autot, hqLogoUse, hqLogoID, hqLogoVer, hqLogoFormat, offset);

        } else {
            /* If the current AU is not equal to the last AU + 1,
               then we missed an AU so stop */
            if (auct != (service->imageData[imageOffset].lastAU + 1U)) {
                DEBUG_PKT("Skipped non sequential CARID %u AU#%u", carid, auct);
                break;
            }

            /* If this is not the first AU,
               then make sure AU header values match with the first AU,
               otherwise there is an error */
            if ((service->imageData[imageOffset].hqLogoUse != hqLogoUse) ||
                (service->imageData[imageOffset].hqLogoID != hqLogoID) ||
                (service->imageData[imageOffset].hqLogoVer != hqLogoVer) ||
                (service->imageData[imageOffset].hqLogoFormat != hqLogoFormat) ||
                (service->imageData[imageOffset].offset != offset)) {

                DEBUG_PKT("Skipped CARID %u AU#%u (mismatch): "
                          "hqLogoUse: %u, hqLogoID: %u, hqLogoVer: %u, hqLogoFormat: %u, offset: %u",
                          carid, auct, hqLogoUse, hqLogoID, hqLogoVer, hqLogoFormat, offset);
                break;
            }

            service->imageData[imageOffset].lastAU = auct;
        }

        /* process the image part of the AU, if the size of the image exceeds the maximum size,
           then there is an error with the received data so exit */
        bytesToCopy = pkt->e - pkt->b;
        service->imageData[imageOffset].imageSize = service->imageData[imageOffset].imageSize + bytesToCopy;
        sizeToCheck = (offset == 0) ? service->imageData[imageOffset].imageSize :
            (service->imageData[imageOffset].imageSize + service->imageData[imageOffset].headerSize);
        if (offset > (service->imageData[imageOffset].headerSize + SXM_HQCCLOGO_MAX_IMAGE_SIZE) ||
            sizeToCheck > (offset + SXM_HQCCLOGO_MAX_IMAGE_SIZE))
        {
            ERROR_PKT("Image data size exceeded maximum %u. "
                "CARID %u AU#%u: hqLogoUse: %u, hqLogoID: %u, hqLogoVer: %u, offset: %u",
                SXM_HQCCLOGO_MAX_IMAGE_SIZE,
                carid, auct, hqLogoUse, hqLogoID, hqLogoVer, offset);
            break;
        }
        memcpy(service->imageData[imageOffset].bp, pkt->b, bytesToCopy);
        service->imageData[imageOffset].bp += bytesToCopy;

        DEBUG_PKT("SAVED AU %u/%u, CARID: %u, "
            "hqLogoUse: %u, hqLogoID: %u, hqLogoVer: %u, offset: %u, size: %u",
            auct, autot, carid, hqLogoUse, hqLogoID, hqLogoVer, offset, bytesToCopy);

        /* save image(s) to file(s) when done */
        if (autot == auct) {
            /* if F+OFFSET is 0 then there is only 1 image and it is type "Both" */
            if (service->imageData[imageOffset].offset == 0) {
                bckgnd = 'b';
                fileSize = service->imageData[imageOffset].imageSize;
            }
            /* if F+OFFSET not 0 then there are 2 images and the first is type "Dark" */
            else {
                offset = (UINT32)(service->imageData[imageOffset].offset - service->imageData[imageOffset].headerSize);
                bckgnd = 'd';
                fileSize = offset;
            }

            /* build file name from header data collected */
            sxm_snprintf(newFname,
                            SXM_HQCCLOGO_MAX_FILENAME_SIZE,
                            "L%c%04d_T%c_V%03d.%s",
                             hqcclogoUseGroup[hqLogoUse],                     
                             hqLogoID, bckgnd, hqLogoVer, hqcclogoFileType[hqLogoFormat]);


            /* if this file already exists then no need to continue */
            if ((sxm_file_size(SXM_HQCCLOGO_IMAGE_FILE_TYPE, SXM_HQCCLOGO_SERVICE_NAME, newFname, &sz) != -1) && (sz != 0))
            {
                DEBUG_PKT("File '%s' already saved", newFname);
                rc = SXM_E_OK;
                break;
            }
            
            DATA_LOCK();
            /* save "dark" or "both" image received */
            rc = sxm_file_save(SXM_HQCCLOGO_SERVICE_NAME, newFname,
                        service->imageData[imageOffset].image, fileSize);
            DATA_UNLOCK();
            /* if save failed then exit */
            if (rc != 0) {
                ERROR_PKT("File '%s' saving failed", newFname);
                rc = SXM_E_PIPE;
                break;
            }

            rc = SXM_E_OK;
            EVENT_PKT("Saved file: %s", newFname);

            /* if there is no second image then set flag to indicate image saved */
            if (service->imageData[imageOffset].offset == 0) {
                logoSaved = TRUE;
            }
            /* if there is a "light" image then save it */
            else {
                fileSize = (UINT32)(service->imageData[imageOffset].imageSize - offset);
                bckgnd = 'l';

                /* build file name from header data collected */
                sxm_snprintf(newFname,
                             SXM_HQCCLOGO_MAX_FILENAME_SIZE,
                             "L%c%04d_T%c_V%03d.%s",
                             hqcclogoUseGroup[hqLogoUse],
                             hqLogoID, bckgnd, hqLogoVer, hqcclogoFileType[hqLogoFormat]);

                /* if this file already exists then no need to continue */
                sz = 0;
                if ((sxm_file_size(SXM_HQCCLOGO_IMAGE_FILE_TYPE, SXM_HQCCLOGO_SERVICE_NAME, newFname, &sz) != -1) && (sz != 0))
                {
                    DEBUG_PKT("File '%s' already saved", newFname);
                    rc = SXM_E_OK;
                    break;
                }
                DATA_LOCK();
                rc = sxm_file_save(SXM_HQCCLOGO_SERVICE_NAME, newFname,
                        &service->imageData[imageOffset].image[offset], fileSize);
                DATA_UNLOCK();
                /* if image failed to save then exit */
                if (rc != 0) {
                    ERROR_PKT("File '%s' saving failed", newFname);
                    rc = SXM_E_PIPE;
                    break;
                }

                rc = SXM_E_OK;
                logoSaved = TRUE;
                EVENT_PKT("Saved file: %s", newFname);
            }
            /* check to see if this was a default image,
               if so then delete old defaults and notify user of the update */
            if (hqLogoID == SXM_HQCCLOGO_DEFAULT_ID) {
                /* default images saved, delete any old versions */
                sxm_hqcclogo_delete_file(hqLogoUse, hqLogoID, TRUE, hqLogoVer);

                /* notify user Default image has changed */
                LOCK(service->request_mutex);
                if (service->request != NULL) {
                    service->request(SXM_CCLOGO_DEFAULT_CHANGE, hqLogoUse, hqLogoID, hqLogoVer, service->usercx);
                }
                UNLOCK(service->request_mutex);
            }
            /* If not a Default, then check to see if this new logo is a part of the current
               Assignment Table. If so then notify the user of the updated image */
            else {
                aTable = sxm_hqlogo_get_current_table(hqLogoUse);
                if (aTable != NULL) {
                    if (hqLogoUse == SXM_HQCCLOGO_ATYPE_CHAN) {
                        /* doing channel */
                        for (group = 0; (group < aTable->groupCount) && (foundFlag == FALSE); group++) {
                            for (count = 0; count < aTable->chAssignGroupInfo[group].acnt; count++) {
                                /* if the image is in the current table then stop the search, count will
                                indicate the image was found */
                                if ((aTable->logoID[aTable->chAssignGroupInfo[group].baseEsid + count] == hqLogoID) && (aTable->logoVer[aTable->chAssignGroupInfo[group].baseEsid + count] == hqLogoVer)) {
                                    foundFlag = TRUE;
                                    break;
                                }
                            }
                         }
                    } else {
                        /* doing cat or scat */
                        for (count = 0; count < aTable->acnt; count++) {
                            /* if the image is in the current table then stop the search, count will
                            indicate the image was found */
                            if ((aTable->logoID[count] == hqLogoID) && (aTable->logoVer[count] == hqLogoVer)) {
                                foundFlag = TRUE;
                                break;
                            }
                        }
                    }

                    /* if the image ID and Version are already in the table then notify user the image
                       was received */
                    if (foundFlag) {
                        /* notify image has changed */
                        LOCK(service->request_mutex);
                        if (service->request != NULL) {
                            service->request(SXM_CCLOGO_IMAGE_CHANGE, hqLogoUse, hqLogoID, hqLogoVer, service->usercx);
                        }
                        UNLOCK(service->request_mutex);
                    }
                }
            }
        }
    } while (0);

    if ((SXM_E_OK == rc) && (TRUE == logoSaved)) {
        SXM_HQCCLOGO_LOG_FILE_DATA_COMPLETE(carid, hqLogoUse, hqLogoID, hqLogoVer, offset);
    }

    return;
}

/*****************************************************************************//**
 *
 * \brief Handle incoming data packets for the HQ Assignment Table Carousel for channel.
 * 
 * This function decodes data packets for HQ Logo Assignment carousel for channel.
 *
 * \param[in] pkt       Pointer to the data stream to decode.
 *
 ********************************************************************************/
static void sxm_hqcclogo_handle_assignment_ch(SXMBitBuff *pkt) {
    UINT16 hqLogoAssignVer = 0;
    UINT8 autot = 0;
    UINT8 auct = 0;
    UINT8 curGroup;
    UINT16 baseEsid;
    UINT16 acnt, count;
    UINT32 extcnt;
    UINT16 tempLogoID, tempLogoVer;
    ccLogoAssignmentData *afile = &service->aTable.chTable;
    BOOL dbUpdateNeeded = FALSE;

    DEBUG_PKT("HQ channel logo assignment channel");

    do {

        /* read the ch logo Assignment version */
        NEXT_TO(UINT16, hqLogoAssignVer, SXM_HQCCLOGO_CH_LAVER_SIZE);

        /* set up versiong and atype */
        afile->version = hqLogoAssignVer;
        afile->atype = SXM_HQCCLOGO_ATYPE_CHAN;

        /* get total num of au's*/
        NEXT_TO(UINT8, autot, SXM_HQCCLOGO_CH_AUTOT_SIZE);

        /* get au position in series */
        NEXT_TO(UINT8, auct, SXM_HQCCLOGO_CH_AUCT_SIZE);

        /* this is the first AU initialize for beginning of assignment table collection */
        if (auct == 0) {
            service->assignmentData[SXM_HQCCLOGO_ASSIGN_CH_TABLE_OFFSET].hqLogoAssignVer = hqLogoAssignVer;
            service->assignmentData[SXM_HQCCLOGO_ASSIGN_CH_TABLE_OFFSET].lastAU = 0;
            
            /* set to 0 not used in HQ logo mode. Need to refer to group clusters below for acnt for each group */
            afile->acnt = 0;
        
        } else {
            /* If the current AU is not equal to the last AU + 1, then we missed an AU so stop */
            if (auct != (service->assignmentData[SXM_HQCCLOGO_ASSIGN_CH_TABLE_OFFSET].lastAU + 1U)) {
                DEBUG_PKT("Skipped non sequential hq ch table AU#%u", auct);
                break;
            }

            /* If this is not the first AU, then make sure AU header values match with the first AU, otherwise there is an error */
            if ((service->assignmentData[SXM_HQCCLOGO_ASSIGN_CH_TABLE_OFFSET].hqLogoAssignVer != hqLogoAssignVer)) {
                DEBUG_PKT("Skipped hq assingment ch table AU#%u (mismatch): "
                          "hqLogoVer: %u", hqLogoAssignVer);
                break;
            }

            service->assignmentData[SXM_HQCCLOGO_ASSIGN_CH_TABLE_OFFSET].lastAU = auct;
        }

        /* get number of assignment goups */
        NEXT_TO_ADD(UINT8, afile->groupCount, SXM_HQCCLOGO_CH_GROUP_COUNT_SIZE, 1);

        /* loop through the assignment groups */
        for (curGroup = 0; curGroup < afile->groupCount; curGroup++) {

            NEXT_TO(UINT16, baseEsid, SXM_HQCCLOGO_BASE_ESID_SIZE);
            NEXT_TO_ADD(UINT16, acnt, SXM_HQCCLOGO_ACOUNT_SIZE, 1);

            /* make sure ACNT does not exceed maximum size for the number of entries specified in the protocol */
            if (acnt <= SXM_HQCCLOGO_CHAN_MAX_ENTRIES) {

                /***********************************************************************************************************************************/
                /* For SAT only recevier the IP assignments get filtered out. Assignment table contains both SAT and IP and code checks the ranges */
                /* for assignment and throws out IP assignment for SAT only implemntation.                                                         */
                /***********************************************************************************************************************************/

                /* keep running count of ch assignemnts since it is useful information for possible debugging. For detailed breakdown refer to chAssignGroupInfo */
                afile->acnt += acnt;

                afile->chAssignGroupInfo[curGroup].baseEsid = baseEsid;
                afile->chAssignGroupInfo[curGroup].acnt = 0;

                for (count = 0; count < acnt; count++) {

                    /* does assignment for in range of how receiver is configured */
                    if ((baseEsid + count) < MAX_CHANNELS) {

                        /* got valid assignment advance */
                        afile->chAssignGroupInfo[curGroup].acnt++;

                        /* get HQ Logo ID if present */
                        if (FLAG()) {
                            NEXT_TO(UINT16, afile->logoID[baseEsid + count], SXM_HQCCLOGO_HQLOGOID_SIZE);
                            /* check for protocol violation. Invalidate AU if violation detected */
                            if (afile->logoID[baseEsid + count] > SXM_HQCCLOGO_CHAN_LOGOID_MAX) {
                                ERROR_PKT("Unsupported HQ Logo ID for channel: %u", afile->logoID[baseEsid + count]);
                                break;
                            }

                            /* get HQ Logo version */
                            NEXT_TO(UINT8, afile->logoVer[baseEsid + count], SXM_HQCCLOGO_HQLOGOVER_SIZE);

                        } else {
                            /* HQ Logo ID not present then set ID to 0 */
                            afile->logoID[baseEsid + count] = 0;
                            afile->logoVer[baseEsid + count] = 0;
                        }

                    } else {
                        /* just eat it since out of range for receiver configuration and continue processing */
                        if (FLAG()) {
                            NEXT_TO(UINT16, tempLogoID, SXM_HQCCLOGO_HQLOGOID_SIZE);
                            NEXT_TO(UINT8, tempLogoVer, SXM_HQCCLOGO_HQLOGOVER_SIZE);
                        }
                    }
                }

                // if some logoID is invalid the AU ignored
                if (count == acnt) {
                    if (pkt->err == 0) {
                        if (autot == auct) {
                            dbUpdateNeeded = TRUE;
                        }
                    } else {
                        ERROR_PKT("Assignment reading failed");
                        /* something is wrong with parsing no update even if partial data is good*/
                        dbUpdateNeeded = FALSE;
                        break;
                    }
                }

            } else {
                ERROR_PKT("ACNT for type %u exceeds max value: %u > %u",
                          SXM_HQCCLOGO_ATYPE_CHAN, acnt, SXM_HQCCLOGO_CHAN_MAX_ENTRIES);
                break;
            }
        }

        /* check for extra data and consume it if present */
        if (FLAG()) {
            NEXT(extcnt, SXM_HQCCLOGO_EXTCNT_SIZE);
            SKIP((extcnt + 1) * 8);
        }

        ALIGN();

        /* if all parsing went well need to update the database */
        if (dbUpdateNeeded) {
            /* Decode Assignment complete for a group, save as needed */
            if (SXM_E_OK == sxm_hqcclogo_db_update(afile)) {
                SXM_HQCCLOGO_LOG_ASSIGNMENT_DATA_COMPLETE(hqLogoAssignVer, SXM_HQCCLOGO_ATYPE_CHAN);
            }
        }
    } while (0);

    return;
}

/*****************************************************************************//**
 *
 * \brief Handle incoming data packets for the HQ Assignment Table Carousel for cat/scat.
 * 
 * This function decodes data packets for HQ Logo Assignment carousel for cat/scat.
 *
 * \param[in] pkt       Pointer to the data stream to decode.
 *
 ********************************************************************************/
static void sxm_hqcclogo_handle_assignment_cat_scat(SXMBitBuff *pkt) {
    UINT16 hqCatScatLogoAssignVer = 0;
    UINT8 autot = 0;
    UINT8 auct = 0;
    UINT16 sacnt = 0, cacnt = 0;
    UINT8 curScat, curCat;
    UINT32 extcnt;
    ccLogoAssignmentData *afileCat = &service->aTable.catTable;
    ccLogoAssignmentData *afileScat = &service->aTable.superCatTable;
    DEBUG_PKT("HQ channel logo assignment cat/scat");

    do {
        /* read the ch logo Assignment version */
        NEXT_TO(UINT16, hqCatScatLogoAssignVer, SXM_HQCCLOGO_CAT_SCAT_LAVER_SIZE);

        /* set up versiong and atype */
        afileCat->version = hqCatScatLogoAssignVer;
        afileScat->version = hqCatScatLogoAssignVer;
        afileCat->atype = SXM_HQCCLOGO_ATYPE_CAT;
        afileScat->atype = SXM_HQCCLOGO_ATYPE_SUPERCAT;

        /* get total num of au's*/
        NEXT_TO(UINT8, autot, SXM_HQCCLOGO_CAT_SCAT_AUTOT_SIZE);

        /* get au position in series */
        NEXT_TO(UINT8, auct, SXM_HQCCLOGO_CAT_SCAT_AUCT_SIZE);

        /* this is the first AU initialize for beginning of assignment table collection */
        if (auct == 0) {
            service->assignmentData[SXM_HQCCLOGO_ASSIGN_CAT_SCAT_TABLE_OFFSET].hqLogoAssignVer = hqCatScatLogoAssignVer;
            service->assignmentData[SXM_HQCCLOGO_ASSIGN_CAT_SCAT_TABLE_OFFSET].lastAU = 0;
        } else {
            /* If the current AU is not equal to the last AU + 1, then we missed an AU so stop */
            if (auct != (service->assignmentData[SXM_HQCCLOGO_ASSIGN_CAT_SCAT_TABLE_OFFSET].lastAU + 1U)) {
                DEBUG_PKT("Skipped non sequential hq cat/scat table AU#%u", auct);
                break;
            }

            /* If this is not the first AU, then make sure AU header values match with the first AU, otherwise there is an error */
            if ((service->assignmentData[SXM_HQCCLOGO_ASSIGN_CAT_SCAT_TABLE_OFFSET].hqLogoAssignVer != hqCatScatLogoAssignVer)) {
                DEBUG_PKT("Skipped hq assingment cat/scat table AU#%u (mismatch): "
                            "hqLogoVer: %u",hqCatScatLogoAssignVer);
                break;
            }

            service->assignmentData[SXM_HQCCLOGO_ASSIGN_CAT_SCAT_TABLE_OFFSET].lastAU = auct;
        }
       
        /* get number of assignment in supercategory array */                       
        NEXT_TO_ADD(UINT8, sacnt, SXM_HQCCLOGO_CAT_SCAT_SACNT_SIZE, 1);
        /* check left in just in case increase the field bits. For now with 4 bits it will never gointo the if below. */
        if (sacnt > SXM_HQCCLOGO_SUPERCAT_MAX_ENTRIES) {
            DEBUG_PKT("HQ logo assingment invalid sacnt #%u", sacnt);
            break;
        }
               
        /* set up acnt*/
        afileScat->acnt = sacnt;

        /* loop through the supercat assignments */
        for (curScat = 0; curScat < sacnt; curScat++) {
            /* get HQ Logo ID if present */
            if (FLAG()) {
                NEXT_TO(UINT16, afileScat->logoID[curScat], SXM_HQCCLOGO_SCAT_LOGOID_SIZE);
                if (afileScat->logoID[curScat] > SXM_HQCCLOGO_SUPERCAT_LOGOID_MAX) {
                    ERROR_PKT("Unsupported HQ Logo ID for scat: %u", afileScat->logoID[curScat]);
                    break;
                }
                /* get HQ Logo version */
                NEXT_TO(UINT8, afileScat->logoVer[curScat], SXM_HQCCLOGO_SCAT_LOGOVER_SIZE);
            }
            /* if HQ Logo ID not present then set ID to 0 */
            else {
                afileScat->logoID[curScat] = 0;
                afileScat->logoVer[curScat] = 0;
            }
        }
        /* if broke out of the loop above found invalid logoId ignore whole AU */
        if (curScat < sacnt) {
            break;
        }

        /* get number of assignment in category array */
        NEXT_TO_ADD(UINT8, cacnt, SXM_HQCCLOGO_CAT_CAT_SACNT_SIZE, 1);
        if (cacnt > SXM_HQCCLOGO_CAT_MAX_ENTRIES) {
            DEBUG_PKT("HQ logo assingment invalid cacnt #%u", cacnt);
            break;
        }

        /* set up acnt*/
        afileCat->acnt = cacnt;

        /* loop through the cat assignments */
        for (curCat = 0; curCat < cacnt; curCat++) {
            /* get HQ Logo ID if present */
            if (FLAG()) {
                NEXT_TO(UINT16, afileCat->logoID[curCat], SXM_HQCCLOGO_CAT_LOGOID_SIZE);
                if (afileCat->logoID[curCat] > SXM_HQCCLOGO_CAT_LOGOID_MAX) {
                    ERROR_PKT("Unsupported HQ Logo ID for cat: %u", afileCat->logoID[curCat]);
                    break;
                }
                /* get HQ Logo version */
                NEXT_TO(UINT8, afileCat->logoVer[curCat], SXM_HQCCLOGO_CAT_LOGOVER_SIZE);
            }
            /* if HQ Logo ID not present then set ID to 0 */
            else {
                afileCat->logoID[curCat] = 0;
                afileCat->logoVer[curCat] = 0;
            }
        }

        /* if broke out of the loop above found invalid logoId ignore whole AU */
        if (curCat < cacnt) {
            break;
        }

        /* check for extra data and consume it if present */
        if (FLAG()) {
            NEXT(extcnt, SXM_HQCCLOGO_CAT_SCAT_EXTCNT_SIZE);
            SKIP((extcnt + 1) * 8);
        }

        ALIGN();

        if (pkt->err == 0) {
            if (autot == auct) {
                /* Decode Scat Assignment complete, save as needed */
                if (SXM_E_OK == sxm_hqcclogo_db_update(afileScat)) {
                    SXM_HQCCLOGO_LOG_ASSIGNMENT_DATA_COMPLETE(afileScat->version, SXM_HQCCLOGO_ATYPE_SUPERCAT);
                }

                /* Decode Cat Assignment complete, save as needed */
                if (SXM_E_OK == sxm_hqcclogo_db_update(afileCat)) {
                    SXM_HQCCLOGO_LOG_ASSIGNMENT_DATA_COMPLETE(afileCat->version, SXM_HQCCLOGO_ATYPE_CAT);
                }
            }
        } else {
            ERROR_PKT("Assignment reading failed");
            break;
        }
        
    } while (0);

    return;
}

/*****************************************************************************//**
 *
 * \brief Handle incoming data packets for the HQ Delete File List Carousel.
 * 
 * This function decodes data packets for HQ Logo Delete File carousel,
 *
 * \param[in] pkt       Pointer to the data stream to decode.
 *
 ********************************************************************************/
static int sxm_hqcclogo_handle_delete_file_list(SXMBitBuff *pkt) {
    UINT16 ldver;
    UINT8 hqLogouse;
    UINT8 group;
    UINT8 useCount;
    UINT16 dcnt;
    UINT16 count, acount;
    UINT16 hqLogoid = 0;
    UINT8 keepLogoVer;
    BOOL keepVer;
    UINT32 extcnt;
    ccLogoAssignmentData *aTable;
    int rc = SXM_E_OK;

    NEXT_TO(UINT16, ldver, SXM_HQCCLOGO_LDVER_SIZE);
    SXM_HQCCLOGO_LOG_DELETE_LIST_AU(ldver);

    do {
        /* check ldver against the last delete performed, if versions are the
           same then there is nothing to do */
        if (service->pCycleDel->fValid == TRUE) {
            if (ldver == service->pCycleDel->ldVer) {
                DEBUG_PKT("Skipped saved version %u", ldver);
                break;
            }
        }

        /* read payload, repeat for each value of HQLOGOUSE */
        for (useCount = 0; useCount < SXM_CCLOGO_MAX_TABLE_SIZE; useCount++) {

            NEXT_TO(UINT8, hqLogouse, SXM_HQCCLOGO_HQLOGOUSE_SIZE);
            NEXT_TO(UINT16, dcnt, SXM_HQCCLOGO_DCNT_SIZE);

            /* validate size of DCNT, stop if there is an error */
            if (dcnt > SXM_HQCCLOGO_DCNT_MAX) {
                ERROR_PKT("Invalid DCNT: %u", dcnt);
                rc = SXM_E_ERROR;
                break;
            }

            for (count = 0; count < dcnt; count++) {
                NEXT_TO(UINT16, hqLogoid, SXM_HQCCLOGO_HQLOGOID_SIZE);

                if ((hqLogouse == SXM_HQCCLOGO_ATYPE_CHAN) && 
                    (hqLogoid > SXM_HQCCLOGO_CHAN_LOGOID_MAX))
                {
                    ERROR_PKT("Unsupported Logo ID for type hq channel: %u", hqLogoid);
                    break;
                }

                if ((hqLogouse == SXM_HQCCLOGO_ATYPE_SUPERCAT) && 
                    (hqLogoid > SXM_HQCCLOGO_SUPERCAT_LOGOID_MAX)) {
                    ERROR_PKT("Unsupported Logo ID for type hq supercat: %u", hqLogoid);
                    break;
                }

                if ((hqLogouse == SXM_HQCCLOGO_ATYPE_CAT) && 
                    (hqLogoid > SXM_HQCCLOGO_CAT_LOGOID_MAX)) {
                    ERROR_PKT("Unsupported Logo ID for type hq cat: %u", hqLogoid);
                    break;
                }

                /* initialize keep flag to false for each ID, then check for KEEPLOGOVER */
                keepVer = FALSE;
                keepLogoVer = 0;
                if (FLAG()) {
                    NEXT_TO(UINT8, keepLogoVer, SXM_HQCCLOGO_KEEPLOGOVER_SIZE);
                    keepVer = TRUE;
                }
                /* delete files as needed */
                sxm_hqcclogo_delete_file(hqLogouse, hqLogoid, keepVer, keepLogoVer);
                aTable = sxm_hqlogo_get_current_table(hqLogouse);
                if (aTable != NULL) {
                    if (hqLogouse == SXM_HQCCLOGO_ATYPE_CHAN) {
                        /* doing channel */
                        for (group = 0; (group < aTable->groupCount); group++) {
                            for (acount = 0; acount < aTable->chAssignGroupInfo[group].acnt; acount++) {
                                /* if the image is in the current table then stop the search, count will
                                indicate the image was found */
                                if (aTable->logoID[aTable->chAssignGroupInfo[group].baseEsid + acount] == hqLogoid) {
                                    /* if the image ID in the table and version isn't keepLogoVer then notify user the image
                                    was deleted */
                                    if (keepVer == FALSE || (aTable->logoVer[aTable->chAssignGroupInfo[group].baseEsid + acount] != keepLogoVer)) {
                                        LOCK(service->request_mutex);
                                        if (service->request != NULL) {
                                            service->request(SXM_CCLOGO_IMAGE_DELETE, hqLogouse, hqLogoid, aTable->logoVer[aTable->chAssignGroupInfo[group].baseEsid + acount], service->usercx);
                                        }
                                        UNLOCK(service->request_mutex);
                                    }
                                }
                            }
                        }
                    } else {
                        for (acount = 0; acount < aTable->acnt; acount++) {
                            /* if the image is in the current table then stop the search, count will
                               indicate the image was found */
                            if (aTable->logoID[acount] == hqLogoid) {
                                /* if the image ID in the table and version isn't keepLogoVer then notify user the image
                                   was deleted */
                                if (keepVer == FALSE || (aTable->logoVer[acount] != keepLogoVer)) {
                                    LOCK(service->request_mutex);
                                    if (service->request != NULL) {
                                        service->request(SXM_CCLOGO_IMAGE_DELETE, hqLogouse, hqLogoid, aTable->logoVer[acount], service->usercx);
                                    }
                                    UNLOCK(service->request_mutex);
                                }
                            }
                        }
                    }
                }
            }
            // if some hqlogoID is invalid the AU ignored
            if (count < dcnt)
            {
                rc = SXM_E_ERROR;
                break;
            }
        }

        /* if there was an error found in the message then stop processing */
        if (SXM_E_OK != rc) {
            break;
        }

        /* check for additional data */
        if (FLAG()) {
            NEXT(extcnt, SXM_HQCCLOGO_EXTCNT_SIZE);
            SKIP((extcnt + 1) * 8);
        }

        ALIGN();

        if (0 != pkt->err) {
            ERROR_PKT("Logo Delete List Payload reading failed");
            rc = SXM_E_ERROR;
            break;
        }

        /* when done save the LDVER so we do not keep doing this over and over again */
        service->pCycleDel->ldVer = ldver;
        service->pCycleDel->fValid = TRUE;
        SXM_HQCCLOGO_SAVE_DELETE();

        SXM_HQCCLOGO_LOG_DELETE_LIST_DATA_COMPLETE(ldver);

    } while (0);

    return rc;
}

/*****************************************************************************//**
 *
 * \brief Handle completed AU for the HQ Channel Logo service.
 * 
 * This function is called when the low-level interface determines a complete
 * HQ Channel Logo AU has been received. First it validates the message and checks
 * the PVN to make sure the message can be decoded. Then it checks the Carousel
 * ID. If the Carousel ID is known then the appropriate function will be called 
 * to complete decoding the AU.
 *
 * \param[in] buff       Pointer to the data stream to decode.
 * \param[in] pl         Size of the data in buff.
 * \param  dsuser        Optional, not used here.
 *
 ********************************************************************************/
void sxm_hqcclogo_complete_au(byte *buff, int pl, ptr dsuser) {

    SXMBitBuff apkt;
    SXMBitBuff *pkt = &apkt;
    uint readValue;

    UNUSED_VAR(dsuser);

#ifdef SXM_DEBUG_PKT_METRICS
    // Update statistics
    hqcclogo_packets++;
    hqcclogo_bytes += (UINT32)pl;
#endif //#ifdef SXM_DEBUG_PKT_METRICS

    sxm_bitbuff_setup(pkt, buff, (UINT32)(pl - CRC_BYTELEN));
    /* get the PVN and validate the version number, if it is invalid then exit */
    NEXT(readValue, SXM_HQCCLOGO_PVN_SIZE);

    if  (readValue != SXM_HQCCLOGO_PVN) {
        ERROR_PKT("Version verification failed: %u != %u",
                  readValue, SXM_HQCCLOGO_PVN);
        return;
    }

    if  (sxm_crc32_check(buff, (UINT32)pl, &readValue) == 0) {
        WARN_PKT("CRC check failed. AU CRC: 0x%X", readValue);
        return;
    }

    NEXT(readValue, SXM_HQCCLOGO_CARID_SIZE);
    DEBUG_PKT("CARID = %u", readValue);
    switch (readValue) {
        case SXM_HQCCLOGO_HI_PRIO_SAT_CARID:
        case SXM_HQCCLOGO_LO_PRIO_SAT_CARID:
            sxm_hqcclogo_handle_logo_file(pkt, readValue);
            break;
        case SXM_HQCCLOGO_HI_PRIO_IP_CARID:
        case SXM_HQCCLOGO_LO_PRIO_IP_CARID:
/* only process if sat and ip enabled */
#if (!SXM_USE_HQCCLOGO_SAT_ONLY_CHANNELS_NO_IP)
                sxm_hqcclogo_handle_logo_file(pkt, readValue);
#endif
            break;
        case SXM_HQCCLOGO_CHANNEL_ASSIGNMENT_CARID:
            sxm_hqcclogo_handle_assignment_ch(pkt); 
            break;
        case SXM_HQCCLOGO_CAT_SCAT_ASSIGNMENT_CARID:
            sxm_hqcclogo_handle_assignment_cat_scat(pkt);              
            break;
        case SXM_HQCCLOGO_DELETE_CARID:
            sxm_hqcclogo_handle_delete_file_list(pkt);
            break;
        default:
            ERROR_PKT("Unsupported CARID: %u", readValue);
            break;
    }
    SXM_HQCCLOGO_LOG_AU_PACKET(readValue, pl);

    return;
}

/*****************************************************************************//**
 *
 * \brief Starts internal protocol for the HQ Channel/Category Logo service.
 * 
 * This function starts the HQ Channel/Category Logo service. 
 *
 * \param[in] ims       Pointer to the service structure.
 *
 * \retval SXM_E_OK     Service stopped successfully.
 * \retval SXM_E_PIPE   Failed to open C file.
 * \retval SXM_E_NOMEM  Memory Allocation Failed.
 *
 ********************************************************************************/
INT32 sxm_hqcclogo_protocol_start(HQCCLogoService *ims) {            

    INT32 rc = SXM_E_OK;

    do {
        INT32 verRC;
        SXM_WBMD_VER verList;
        service = ims;

        /* first read the version table from stored file */
        rc = sxm_hqcclogo_cfile_open();
        if (rc != SXM_E_OK) {
            break;
        }

        /* get current table version numbers from version table, if available */
        verRC = sxm_wbmd_ver_extract(&verList);
        /* verify numbers agree with hq logo table version, otherwise make sure table not marked as current */
        if ((verRC == SXM_E_OK) && ISBITSET(verList.valid, WBMD_VER_HQ_LOGO_CH_VALID)) {
            verHqChannel = verList.logoHqChVer;
            if (service->pCycleTable->slot0.chTable.fValid == TRUE) {
                if (verHqChannel != service->pCycleTable->slot0.chTable.version) {
                    service->pCycleTable->slot0.chTable.fCurrent = FALSE;
                }
                else {
                    service->pCycleTable->slot0.chTable.fCurrent = TRUE;
                    service->pCycleTable->slot1.chTable.fCurrent = FALSE;
                }
            }
            if (service->pCycleTable->slot1.chTable.fValid == TRUE) {
                if (verHqChannel != service->pCycleTable->slot1.chTable.version) {
                    service->pCycleTable->slot1.chTable.fCurrent = FALSE;
                }
                else {
                    service->pCycleTable->slot1.chTable.fCurrent = TRUE;
                    service->pCycleTable->slot0.chTable.fCurrent = FALSE;
                }
            }
        }
        else {
            if ((service->pCycleTable->slot0.chTable.fValid == TRUE) &&
                (service->pCycleTable->slot0.chTable.fCurrent == TRUE)) {
                verHqChannel = service->pCycleTable->slot0.chTable.version;
            }
            else if ((service->pCycleTable->slot1.chTable.fValid == TRUE) &&
                (service->pCycleTable->slot1.chTable.fCurrent == TRUE)) {
                verHqChannel = service->pCycleTable->slot1.chTable.version;
            }
            else {
                verHqChannel = SXM_HQCCLOGO_LAVER_INVAL;
            }
        }

        if ((verRC == SXM_E_OK) && ISBITSET(verList.valid, WBMD_VER_HQ_LOGO_CAT_VALID)) {
            verHqCategory = verList.logoHqCatVer;
            if (service->pCycleTable->slot0.catTable.fValid == TRUE) {
                if (verHqCategory != service->pCycleTable->slot0.catTable.version) {
                    service->pCycleTable->slot0.catTable.fCurrent = FALSE;
                }
                else {
                    service->pCycleTable->slot0.catTable.fCurrent = TRUE;
                    service->pCycleTable->slot1.catTable.fCurrent = FALSE;
                }
            }
            if (service->pCycleTable->slot1.catTable.fValid == TRUE) {
                if (verHqCategory != service->pCycleTable->slot1.catTable.version) {
                    service->pCycleTable->slot1.catTable.fCurrent = FALSE;
                }
                else {
                    service->pCycleTable->slot1.catTable.fCurrent = TRUE;
                    service->pCycleTable->slot0.catTable.fCurrent = FALSE;
                }
            }
        }
        else {
            if ((service->pCycleTable->slot0.catTable.fValid == TRUE) &&
                (service->pCycleTable->slot0.catTable.fCurrent == TRUE)) {
                verHqCategory = service->pCycleTable->slot0.catTable.version;
            }
            else if ((service->pCycleTable->slot1.catTable.fValid == TRUE) &&
                (service->pCycleTable->slot1.catTable.fCurrent == TRUE)) {
                verHqCategory = service->pCycleTable->slot1.catTable.version;
            }
            else {
                verHqCategory = SXM_HQCCLOGO_LAVER_INVAL;
            }
        }

        if ((verRC == SXM_E_OK) && ISBITSET(verList.valid, WBMD_VER_HQ_LOGO_SUPER_CAT_VALID)) {
            verHqSuperCat = verList.logoHqSuperCatVer;
            if (service->pCycleTable->slot0.superCatTable.fValid == TRUE) {
                if (verHqSuperCat != service->pCycleTable->slot0.superCatTable.version) {
                    service->pCycleTable->slot0.superCatTable.fCurrent = FALSE;
                }
                else {
                    service->pCycleTable->slot0.superCatTable.fCurrent = TRUE;
                    service->pCycleTable->slot1.superCatTable.fCurrent = FALSE;
                }
            }
            if (service->pCycleTable->slot1.superCatTable.fValid == TRUE) {
                if (verHqSuperCat != service->pCycleTable->slot1.superCatTable.version) {
                    service->pCycleTable->slot1.superCatTable.fCurrent = FALSE;
                }
                else {
                    service->pCycleTable->slot1.superCatTable.fCurrent = TRUE;
                    service->pCycleTable->slot0.superCatTable.fCurrent = FALSE;
                }
            }
        }
        else {
            if ((service->pCycleTable->slot0.superCatTable.fValid == TRUE) &&
                (service->pCycleTable->slot0.superCatTable.fCurrent == TRUE)) {
                verHqSuperCat = service->pCycleTable->slot0.superCatTable.version;
            }
            else if ((service->pCycleTable->slot1.superCatTable.fValid == TRUE) &&
                (service->pCycleTable->slot1.superCatTable.fCurrent == TRUE)) {
                verHqSuperCat = service->pCycleTable->slot1.superCatTable.version;
            }
            else {
                verHqSuperCat = SXM_HQCCLOGO_LAVER_INVAL;
            }
        }
    } while (0);

    return rc;
}

/*****************************************************************************//**
 *
 * \brief Stops internal protocol for the HQ Channel/Category Logo service.
 * 
 * This function stops the HQ Channel/Category Logo service. 
 *
 * \retval SXM_E_OK     Service stopped successfully.
 * \retval SXM_E_PIPE   Unable to commit C-File or error writing SXi data to file system.
 *
 ********************************************************************************/
INT32 sxm_hqcclogo_protocol_stop(HQCCLogoService *ims) {
    INT32 rc = SXM_E_OK;

    service = ims;

    /* cycle file */
    if (service->pCycle != NULL) {
        /* commit this database table */
        rc = sxm_hqcclogo_cfile_commit(NULL);     
        if (rc != SXM_E_OK) {
            ERROR_PKT("unable to store C-File.");
        }
        /* done with the cycle file */
        sxm_cfile_close(service->pCycle, NULL);
    }
    /* done with cycle file data */
    if (service->pCycleData != NULL) {
        sxe_free(service->pCycleData);
    }
    service = NULL;

    return rc;
}

/************************************************************************
 *                                                                      *
 *            User Collection and Extraction Requests                   *
 *            =======================================                   *
 *                                                                      *
 ************************************************************************/

/*****************************************************************************//**
 *
 * \brief Set pointer to the Assignment Table for the selected Logo Type.
 * 
 * This function determines which HQ Channel/Category Logo service Assignment Table 
 * to use based on the input. It then sets a pointer to the correct table and 
 * returns the pointer to the calling function.
 *
 * \param[in] type      The Logo type:  SXM_CCLOGO_CHANNEL_TABLE, 
 *                                      SXM_CCLOGO_SUPER_CATEGORY_TABLE,
 *                                      SXM_CCLOGO_CATEGORY_TABLE
 *
 * \retval      Pointer to the appropriate Assignment Table.
 *
 ********************************************************************************/
static ccLogoAssignmentData *sxm_hqlogo_get_current_table(UINT8 type) {
    ccLogoAssignmentData *aTable = NULL;

    switch (type) {
        case SXM_CCLOGO_CHANNEL_TABLE:                       
            if (service->pCycleTable->slot0.chTable.fCurrent == TRUE) {
                aTable = &service->pCycleTable->slot0.chTable;
            }
            else if (service->pCycleTable->slot1.chTable.fCurrent == TRUE) {
                aTable = &service->pCycleTable->slot1.chTable;
            }
            break;
        case SXM_CCLOGO_SUPER_CATEGORY_TABLE:
            if (service->pCycleTable->slot0.superCatTable.fCurrent == TRUE) {
                aTable = &service->pCycleTable->slot0.superCatTable;
            }
            else if (service->pCycleTable->slot1.superCatTable.fCurrent == TRUE) {
                aTable = &service->pCycleTable->slot1.superCatTable;
            }
            break;
        case SXM_CCLOGO_CATEGORY_TABLE:
            if (service->pCycleTable->slot0.catTable.fCurrent == TRUE) {
                aTable = &service->pCycleTable->slot0.catTable;
            }
            else if (service->pCycleTable->slot1.catTable.fCurrent == TRUE) {
                aTable = &service->pCycleTable->slot1.catTable;
            }
            break;
        default:
            ERROR_PKT("Unsupported HQ Logo Type: %d", (int)type);
            break;
    }
    return aTable;
}

/**********************************************************************//**
 *
 * \brief This function reports the current version of the selected HQ Assignment Table.
 *
 * This function finds the current version number for the given type
 * of HQ Assignment Table (SXM_CCLOGO_CHANNEL_TABLE, SXM_CCLOGO_SUPER_CATEGORY_TABLE,
 * SXM_CCLOGO_CATEGORY_TABLE), if a current valid table exists.
 *
 * \param[in] type      The Logo type:  SXM_CCLOGO_CHANNEL_TABLE, 
 *                                      SXM_CCLOGO_SUPER_CATEGORY_TABLE,
 *                                      SXM_CCLOGO_CATEGORY_TABLE
 * \param[out] pVersion  A place holder for the DB version.
 *
 * \retval SXM_E_OK     Version was provided.
 * \retval SXM_E_NOENT  No valid version for the selected table.
 *
 ************************************************************************/
INT32 sxm_hqcclogo_protocol_get_version(UINT8 type, uint *pVersion) {
    INT32 rc = SXM_E_OK;
    ccLogoAssignmentData *aTable = NULL;

    /* get pointer to the desired table */
    DATA_LOCK();
    aTable = sxm_hqlogo_get_current_table(type);
    /* if valid table found then get version */
    if (aTable != NULL) {
        *pVersion = aTable->version;
    }
    else {
        rc = SXM_E_NOENT;
    }
    DATA_UNLOCK();

    return rc;
}

/**********************************************************************//**
 *
 * \brief This function resets the Assignment Table to it's default state.
 *
 * This function sets all HQ Assignment Tables (SXM_CCLOGO_CHANNEL_TABLE, 
 * SXM_CCLOGO_SUPER_CATEGORY_TABLE, SXM_CCLOGO_CATEGORY_TABLE) to Invalid. 
 * This returns the service to it's original default state, showing default
 * images only.
 *
 * \param  None.
 *
 * \retval SXM_E_OK     Reset complete.
 *
 ************************************************************************/
INT32 sxm_hqcclogo_protocol_reset_version(void) {
    INT32 rc = SXM_E_OK;

    DATA_LOCK();
    service->pCycleTable->slot0.chTable.fValid = FALSE;
    service->pCycleTable->slot0.chTable.fCurrent = FALSE;
    service->pCycleTable->slot1.chTable.fValid = FALSE;
    service->pCycleTable->slot1.chTable.fCurrent = FALSE;

    service->pCycleTable->slot0.superCatTable.fValid = FALSE;
    service->pCycleTable->slot0.superCatTable.fCurrent = FALSE;
    service->pCycleTable->slot1.superCatTable.fValid = FALSE;
    service->pCycleTable->slot1.superCatTable.fCurrent = FALSE;

    service->pCycleTable->slot0.catTable.fValid = FALSE;
    service->pCycleTable->slot0.catTable.fCurrent = FALSE;
    service->pCycleTable->slot1.catTable.fValid = FALSE;
    service->pCycleTable->slot1.catTable.fCurrent = FALSE;

    /* Don't forget to update the CFile when done */
    SXM_HQCCLOGO_SAVE_TABLE();
    DATA_UNLOCK();

    return rc;
}

/*****************************************************************************//**
 *
 * \brief Search for and read the desired Default HQ Logo image.
 * 
 * This function uses a brute force method to find the selected Default HQ Logo.
 * It searches for all possible version numbers until the Default is found. 
 * Since no more than one Default version exists at a time, the search need
 * only look for the first instance. If the image with the selected background
 * is not found then repeat the search with a background type of "both."
 *
 * \param[in] type      The Logo type:  SXM_CCLOGO_CHANNEL_TABLE, 
 *                                      SXM_CCLOGO_SUPER_CATEGORY_TABLE,
 *                                      SXM_CCLOGO_CATEGORY_TABLE
 * \param[in] bckgnd    Indicates which image to choose: SXM_CCLOGO_BCKGND_LIGHT,
 *                                                       SXM_CCLOGO_BCKGND_DARK
 * \param[out] ret      Pointer to memory provided by the application where the 
 *                      image is stored.
 *
 * \param[out] pFileType Pointer to file type which is populated if file is found.
 *                      
 *
 * \retval  SXM_E_OK        Image retrieved successfully.
 * \retval  SXM_E_NOENT     No image found.
 *
 ********************************************************************************/
static INT32 sxm_read_default(UINT8 type, UINT8 bckgnd, ccLogoImage *ret, UINT16 *pFileType) {

    INT32 rc = SXM_E_NOENT;
    UINT16 ver, fileType;
    BOOL imageFound = FALSE;
    
    for (fileType = 0; (imageFound == FALSE) && (fileType < sizeof(hqcclogoFileType) / sizeof(hqcclogoFileType[0])); fileType++) {
        /* search for version for given background */
        for (ver = 0U; (imageFound == FALSE) && (ver < 256U); ++ver) {
            sxm_snprintf(&ret->img.desc.file[0],
                         sizeof(ret->img.desc.file),
                         "L%c0000_T%c_V%03d.%s",
                         hqcclogoUseGroup[type],
                         hqcclogoType[bckgnd],
                         ver, hqcclogoFileType[fileType]);

            /* if this file already exists then no need to continue */
            rc = hqcclogo_image_init(ret, 'F');
            if (rc == SXM_E_OK) {
                imageFound = TRUE;
                *pFileType = fileType;
            }
        }
        /* if no image found for selected background then search for image with background of "both" */
        for (ver = 0U; (imageFound == FALSE) && (ver < 256U); ++ver) {
            sxm_snprintf(&ret->img.desc.file[0],
                            sizeof(ret->img.desc.file),
                            "L%c0000_Tb_V%03d.%s",
                            hqcclogoUseGroup[type],
                            ver, hqcclogoFileType[fileType]);
            /* if this file already exists then no need to continue */
            rc = hqcclogo_image_init(ret, 'F');
            if (rc == SXM_E_OK) {
                imageFound = TRUE;
                *pFileType = fileType;
            }
        }
    }

    /* clean up the memory in case of error */
    if (imageFound == FALSE) {
        memset(&ret->img.desc, 0, sizeof(ret->img.desc));
        ret->img.size = 0U;
    }
    return rc;
}

/*****************************************************************************//**
 * Initialized the image instance
 * \param[in,out] ret image instance
 * \param[in] type file type
 * \retval SXM_E_OK Success
 * \retval SXM_E_NOENT Image not found or has bigger size than allowed to be
 *******************************************************************************/
static INT32 hqcclogo_image_init(ccLogoImage *ret, char type)
{
    INT32 rc;
    /* if this file already exists then no need to continue */
    rc = sxm_image_init(&ret->img, type,
                        SXM_HQCCLOGO_SERVICE_NAME,
                        NULL, SXM_IMAGE_UNKNOWN_SIZE);
    if (rc == SXM_E_OK) {
        if (ret->img.size > SXM_HQCCLOGO_MAX_IMAGE_SIZE) {
            rc = SXM_E_NOENT;
        }
    }
    return rc;
}

/*****************************************************************************//**
 *
 * \brief Search for and read the Fallback HQ Logo image.
 * 
 * This function uses a brute force method to find the Fallback HQ Logo.
 * It searches for all possible version numbers until the Fallback is found. 
 * Since no more than one Fallback version exists at a time, the search need
 * only look for the first instance. If the image with the selected background
 * is not found then repeat the search with a background type of "both."
 *
 * \param[in] bckgnd    Indicates which image to choose: SXM_CCLOGO_BCKGND_LIGHT,
 *                                                       SXM_CCLOGO_BCKGND_DARK
 * \param[out] ret      Pointer to memory provided by the application where the 
 *                      image is stored.
 *
 * \param[out] pFileType Pointer to file type which is populated if file is found.
 *
 * \retval  SXM_E_OK        Image retrieved successfully.
 * \retval  SXM_E_NOENT     No image found.
 *
 ********************************************************************************/
static INT32 sxm_read_fallback(UINT8 bckgnd, ccLogoImage *ret, UINT16 *pFileType) {
    INT32 rc = SXM_E_NOENT;
    UINT16 ver, fileType;
    BOOL imageFound = FALSE;

    for (fileType = 0; (imageFound == FALSE) && (fileType < sizeof(hqcclogoFileType) / sizeof(hqcclogoFileType[0])); fileType++) {
        /* search for version for given background */
        for (ver = 0; (imageFound == FALSE) && (ver < 256); ver++) {
            sxm_snprintf(&ret->img.desc.file[0], sizeof(ret->img.desc.file),
                         "LF0000_T%c_V%03d.%s", hqcclogoType[bckgnd], ver, hqcclogoFileType[fileType]);
            /* if this file already exists then no need to continue */
            if (hqcclogo_image_init(ret, 'R') == SXM_E_OK) {
                ret->type = SXM_CCLOGO_FALLBACK;
                imageFound = TRUE;
                *pFileType = fileType;
                rc = SXM_E_OK;
            }
        }
        /* if no image found for selected background then search for image with background of "both" */
        for (ver = 0; (imageFound == FALSE) && (ver < 256); ver++) {
            sxm_snprintf(&ret->img.desc.file[0], sizeof(ret->img.desc.file),
                            "LF0000_Tb_V%03d.%s", ver, hqcclogoFileType[fileType]);
            /* if this file already exists then no need to continue */
            if (hqcclogo_image_init(ret, 'R') == SXM_E_OK) {
                ret->type = SXM_CCLOGO_FALLBACK;
                imageFound = TRUE;
                *pFileType = fileType;
                rc = SXM_E_OK;
            }
        }
    }

    if (imageFound == FALSE) {
        memset(&ret->img.desc, 0, sizeof(ret->img.desc));
        ret->img.size = 0U;
    }
    return rc;
}

/*****************************************************************************//**
 *
 * \brief Extract the desired HQ Logo image.
 * 
 *
 * \param[in] type      The Logo type:  SXM_CCLOGO_CHANNEL_TABLE, 
 *                                      SXM_CCLOGO_SUPER_CATEGORY_TABLE,
 *                                      SXM_CCLOGO_CATEGORY_TABLE
 * \param[in] id        Offset in Assignment Table for the desired image.
 * \param[in] bckgnd    Indicates which image to choose: SXM_CCLOGO_BCKGND_LIGHT,
 *                                                       SXM_CCLOGO_BCKGND_DARK
 * \param[out] ret      Pointer to memory provided by the application where the 
 *                      image is stored.
 *
 * \retval  SXM_E_OK        Image retrieved successfully.
 * \retval  SXM_E_NOENT     No image found.
 *
 ********************************************************************************/
INT32 sxm_hqlogo_protocol_extract_image(logoTypes type, UINT16 id, UINT8 bckgnd, ccLogoImage *ret) {
    INT32 rc = SXM_E_OK;
    ccLogoAssignmentData *aTable;
    UINT16 fileType;
    BOOL imageFound = FALSE;

    ret->type = type;
    ret->img.format = SXM_IMAGE_UNKNOWN;
    ret->id = id;
    ret->fallbackFlag = FALSE;

    DATA_LOCK();
    /* find current Assignment table, if defined */
    aTable = sxm_hqlogo_get_current_table(type);

    do {
        /* if Assignment Table exists then try to find assigned image */
        if (aTable != NULL) {
            /* if ID is not a Default (0000) then try to read the selected image from memory */
            if (aTable->logoID[id] != SXM_HQCCLOGO_DEFAULT_ID) {
               for (fileType = 0; (imageFound == FALSE) && (fileType < sizeof(hqcclogoFileType) / sizeof(hqcclogoFileType[0])); fileType++) {
                    sxm_snprintf(&ret->img.desc.file[0], 
                             sizeof(ret->img.desc.file),
                             "L%c%04d_T%c_V%03d.%s", 
                             hqcclogoUseGroup[type],
                             aTable->logoID[id], 
                             hqcclogoType[bckgnd], 
                             aTable->logoVer[id],
                             hqcclogoFileType[fileType]);
                
                    if (hqcclogo_image_init(ret, 'F') == SXM_E_OK) {
                        imageFound = TRUE;
                        break;
                    }
                }

                /* if image found done */
                if (imageFound) {
                    ret->img.format = hqFileTypeToImageFormatMap[fileType];
                    break;
                }

                for (fileType = 0; (imageFound == FALSE) && (fileType < sizeof(hqcclogoFileType) / sizeof(hqcclogoFileType[0])); fileType++) {
                    /* image not found, try to find image marked as "both" */
                    sxm_snprintf(&ret->img.desc.file[0],
                                 sizeof(ret->img.desc.file),
                                 "L%c%04d_Tb_V%03d.%s",
                                 hqcclogoUseGroup[type],
                                 aTable->logoID[id],
                                 aTable->logoVer[id],
                                 hqcclogoFileType[fileType]);
                    if (hqcclogo_image_init(ret, 'F') == SXM_E_OK) {
                        imageFound = TRUE;
                        break;
                    }
                }
                /* if image found done */
                if (imageFound) {
                    ret->img.format = hqFileTypeToImageFormatMap[fileType];
                    break;
                }
            }
        }

        /* if Category or Super Category and Assignment Table not valid then show nothing */
        if ((aTable == NULL) && ((type == SXM_CCLOGO_SUPER_CATEGORY_TABLE) || (type == SXM_CCLOGO_CATEGORY_TABLE))) {
            rc = SXM_E_NOENT;
            break;
        }

        /* image not found or Assignment Table not found, try to find type Default Image where one exists */
        rc = sxm_read_default(type, bckgnd, ret, &fileType);   
        if (rc == SXM_E_OK) {
            ret->img.format = hqFileTypeToImageFormatMap[fileType];
            ret->fallbackFlag = TRUE;
            break;
        }

        /* no image, if this is a channel extraction then use Fallback image */
        if (type == SXM_CCLOGO_CHANNEL_TABLE) {
            rc = sxm_read_fallback(bckgnd, ret, &fileType);    
            if (rc == SXM_E_OK) {
                ret->img.format = hqFileTypeToImageFormatMap[fileType];
                ret->fallbackFlag = TRUE;
                break;
            }
        }
        
        memset(ret, 0, sizeof(*ret));
        /* no valid image of any kind found then return error */
        rc = SXM_E_NOENT;

    } while (0);
    DATA_UNLOCK();

    return rc;
}

/*****************************************************************************//**
 *
 * \brief Extract the desired HQ Logo image based on ID and Version Number.
 * 
 * \param[in] type      The Logo type:  SXM_CCLOGO_CHANNEL_TABLE, 
 *                                      SXM_CCLOGO_SUPER_CATEGORY_TABLE,
 *                                      SXM_CCLOGO_CATEGORY_TABLE,
 *                                      SXM_CCLOGO_FALLBACK
 * \param[in] id        Image ID.
 * \param[in] bckgnd    Indicates which image to choose: SXM_CCLOGO_BCKGND_LIGHT,
 *                                                       SXM_CCLOGO_BCKGND_DARK
 * \param[in] version   Version Number for the selected Image ID.
 * \param[out] ret      Pointer to memory provided by the application where the 
 *                      image is stored.
 *
 * \retval  SXM_E_OK        Image retrieved successfully.
 * \retval  SXM_E_NOENT     No image found.
 *
 ********************************************************************************/
INT32 sxm_hqlogo_protocol_extract_image_by_id(logoTypes type, UINT16 id, UINT8 bckgnd, UINT8 version, ccLogoImage *ret) {
    INT32 rc = SXM_E_OK;
    UINT16 fileType;

    /* set up U value and file extension for recevier class */
    ret->type = type;    
    ret->img.format = SXM_IMAGE_UNKNOWN;
    ret->id = id;

    DATA_LOCK();

    do {
        for (fileType = 0; fileType < sizeof(hqcclogoFileType) / sizeof(hqcclogoFileType[0]); fileType++) {
            sxm_snprintf(&ret->img.desc.file[0],
                         sizeof(ret->img.desc.file),
                         "L%c%04d_T%c_V%03d.%s",
                         hqcclogoUseGroup[type],
                         id,
                         hqcclogoType[bckgnd],
                         version,
                         hqcclogoFileType[fileType]);

            if (type == SXM_CCLOGO_FALLBACK) {
                /* if this file already exists then no need to continue */
                if ((rc = hqcclogo_image_init(ret, 'R')) == SXM_E_OK) {
                    ret->img.format = hqFileTypeToImageFormatMap[fileType];
                    break;
                }
            } else {
                if ((rc = hqcclogo_image_init(ret, 'F')) == SXM_E_OK) {
                    ret->img.format = hqFileTypeToImageFormatMap[fileType];
                    break;
                }
                /* image not found, try to find image marked as "both" */
                sxm_snprintf(&ret->img.desc.file[0],
                             sizeof(ret->img.desc.file),
                             "L%c%04d_Tb_V%03d.%s",
                             hqcclogoUseGroup[type],
                             id,
                             version,
                             hqcclogoFileType[fileType]);
                if ((rc = hqcclogo_image_init(ret, 'F')) == SXM_E_OK) {
                    ret->img.format = hqFileTypeToImageFormatMap[fileType];
                    break;
                }
            }
            /* no valid image of any kind found then return error */
            rc = SXM_E_NOENT;
        }
    } while (0);

    DATA_UNLOCK();

    if (rc != SXM_E_OK) {
        memset(ret, 0, sizeof(*ret));
    }

    return rc;
}

/*****************************************************************************//**
 *
 * \brief Internal Assignment Table Extraction.
 * 
 * This function extracts all data from the Current Logo Assignment Table. The data
 * is copied into memory provided by the application. If there is no Current Table 
 * for given data then the data is set to 0.
 * 
 ********************************************************************************/
void sxm_hqcclogo_protocol_extract_assignment(ccLogoAssignmentTable *ret) {
    ccLogoAssignmentData *aTable = NULL;

    DATA_LOCK();
    /* first, read and copy the current Channel Table */
    aTable = sxm_hqlogo_get_current_table(SXM_CCLOGO_CHANNEL_TABLE);
    if (aTable == NULL) {
        memset(&ret->chTable, 0, sizeof(ccLogoAssignmentData));
    }
    else {
        ret->chTable = *aTable;
    }

    DEBUG_PKT("Channels Table Count: %u, version: %u",
        ret->chTable.acnt, ret->chTable.version);

    /* next, read and copy the current Super Category Table */
    aTable = sxm_hqlogo_get_current_table(SXM_CCLOGO_SUPER_CATEGORY_TABLE);
    if (aTable == NULL) {
        memset(&ret->superCatTable, 0, sizeof(ccLogoAssignmentData));
    }
    else {
        ret->superCatTable = *aTable;
    }

    DEBUG_PKT("SuperCategories Table Count: %u, version: %u",
        ret->superCatTable.acnt, ret->superCatTable.version);

    /* last, read and copy the current Category Table */
    aTable = sxm_hqlogo_get_current_table(SXM_CCLOGO_CATEGORY_TABLE);
    DATA_UNLOCK();
    if (aTable == NULL) {
        memset(&ret->catTable, 0, sizeof(ccLogoAssignmentData));
    }
    else {
        ret->catTable = *aTable;
    }

    DEBUG_PKT("Categories Table Count: %u, version: %u",
        ret->catTable.acnt, ret->catTable.version);

    return;

}

/*****************************************************************************//**
 *
 * \brief Internal hq cclogo cfile open.
 * 
 * \retval SXM_E_OK     Startup complete.
 * \retval SXM_E_PIPE   Failed to open file.
 * \retval SXM_E_NOMEM  Memory Allocation Failed.
 *
 ********************************************************************************/
static INT32 sxm_hqcclogo_cfile_open(void) {

    INT32 rc = SXM_E_OK;
    SXMCFileValidationResult validationResult = SXM_CFILE_INVALID;

    service->pCycle = sxm_cfile_open_validated(SXM_HQCCLOGO_SERVICE_NAME,
                            SXM_HQCCLOGO_CYCLE_FILE_NAME, sizeof(hqccLogoCycleData),
                            (ptr*)&service->pCycleData, SXM_HQCCLOGO_SERVICE_NAME,
                            SXM_HQCCLOGO_CFILE_SCHEMA_VERSION, &validationResult, &rc);
    if (NULL != service->pCycle) {
        /* Check validation result */
        if (SXM_CFILE_PARTIALY_VALID == validationResult) {
            /* Check TABLE section */
            if (sxm_cfile_check(&service->pCycleData->sFileRoot,
                                HQCCLOGO_SECTION_TAB_OFFSET, FALSE) == 0) {
                rc = sxm_cfile_clear_section(&service->pCycleData->sFileRoot,
                                             HQCCLOGO_SECTION_TAB_OFFSET);
                if (SXM_E_OK == rc) {
                    WARN_PKT("Cleared CFile section[%u]:TABLE",
                             HQCCLOGO_SECTION_TAB_OFFSET);
                }
                else {
                    ERROR_PKT("Failed to clear CFile section[%u]:TABLE",
                              HQCCLOGO_SECTION_TAB_OFFSET);
                }
            }

            /* Check DELETE section */
            if ((SXM_E_OK == rc) &&
                (sxm_cfile_check(&service->pCycleData->sFileRoot,
                                 HQCCLOGO_SECTION_DEL_OFFSET, FALSE) == 0)) {

                rc = sxm_cfile_clear_section(&service->pCycleData->sFileRoot,
                                             HQCCLOGO_SECTION_DEL_OFFSET);
                if (SXM_E_OK == rc) {
                    WARN_PKT("Cleared CFile section[%u]:DELETE",
                             HQCCLOGO_SECTION_DEL_OFFSET);
                }
                else {
                    ERROR_PKT("Failed to clear CFile section[%u]:DELETE",
                              HQCCLOGO_SECTION_DEL_OFFSET);
                }
            }
        }
        else if (SXM_CFILE_FULLY_VALID != validationResult) {
            /* Set the error here to reset the whole file below */
            rc = SXM_E_CORRUPT;
        }

        while (SXM_E_OK != rc) {
            /* Need to reset the whole file */

            memset(service->pCycleData, 0, sizeof(hqccLogoCycleData));
            sxm_cfile_set_format(&service->pCycleData->sFileRoot,
                                 SXM_HQCCLOGO_SERVICE_NAME,
                                 SXM_HQCCLOGO_CFILE_SCHEMA_VERSION);

            /* Add TABLE definition section */
            rc = sxm_cfile_add_section(&service->pCycleData->sFileRoot,
                        HQCCLOGO_SECTION_TAB_OFFSET,
                        CSIZE(hqccLogoTableVersion, HQCCLOGO_TABLE_DEF_NUM));
            if (SXM_E_OK != rc) {
                ERROR_PKT("Failed to add CFile section[%u]:TABLE (%s)",
                    HQCCLOGO_SECTION_TAB_OFFSET, sxm_sdk_format_result(rc));
                    break;
            }

            /* Add DELETE definition section */
            rc = sxm_cfile_add_section(&service->pCycleData->sFileRoot,
                        HQCCLOGO_SECTION_DEL_OFFSET,
                        CSIZE(hqccLogoTableDelete, HQCCLOGO_TABLE_DEL_NUM));
            if (SXM_E_OK != rc) {
                ERROR_PKT("Failed to add CFile section[%u]:DELETE (%s)",
                    HQCCLOGO_SECTION_DEL_OFFSET, sxm_sdk_format_result(rc));
                break;
            }

            /* re-intialize the table parameters */
            sxm_hqcclogo_def_tab_param_init();

            if (SXM_CFILE_NOT_INITIALIZED == validationResult) {
                DEBUG_PKT("Created CFile");
            }
            else {
                WARN_PKT("Reset CFile");
            }
        }

        if (SXM_E_OK == rc) {
            /* Initialize the definition table parameter */
            sxm_hqcclogo_def_tab_param_init();

            /* Check if the file was corrupted */
            if (SXM_CFILE_FULLY_VALID != validationResult) {
                rc = sxm_cfile_secure_all(service->pCycle,&service->pCycleData->sFileRoot, NULL);
                if (SXM_E_OK == rc) {
                    DEBUG_PKT("Saved CFile to correct corruption");
                }
                else {
                    ERROR_PKT("Failed to save CFile (%s)", sxm_sdk_format_result(rc));
                }
            }

            /* initialize the instances */
            sxm_hqcclogo_tab_instance_init();
        }
        else {
            /* Cleanup */
            sxe_free(service->pCycleData);
            service->pCycleData = NULL;

            sxm_cfile_close(service->pCycle, NULL);
            service->pCycle = NULL;
        }
    }
    else {
        ERROR_PKT("Failed to load CFile (%s)", sxm_sdk_format_result(rc));
    }

    return rc;
}

/*****************************************************************************//**
 *
 * \brief This function initializes the cfile definition parameters 
 * 
 * \param[in] none
 *
 * \retval none
 *
 ********************************************************************************/
static void sxm_hqcclogo_def_tab_param_init(void) {

    /* Initialize the ch table parameter */
    hqccLogoTabState = SXM_HQCCLOGO_TABLE_STATE_NOT_AVAIL;
    hqccLogoTabVer = (UINT16)-1;

    return;
}

/*****************************************************************************//**
 *
 * \brief This function initializes the table instance 
 * 
 * \param[in] none
 *
 * \retval none
 *
 *********************************************************************************/
static void sxm_hqcclogo_tab_instance_init(void) {

    /* assignment table */
    service->pCycleTable = (hqccLogoTableVersion *)sxm_cfile_base_section(&service->pCycleData->sFileRoot, HQCCLOGO_SECTION_TAB_OFFSET);
    service->pCycleDel = (hqccLogoTableDelete *)sxm_cfile_base_section(&service->pCycleData->sFileRoot, HQCCLOGO_SECTION_DEL_OFFSET);

    return;
}

/***************************************************************************//**
 *
 * This private function to commit cycle file sections.
 *
 * \param[out] pStat I/O statistics
 *
 * \retval SXM_E_PIPE  Unable to commit C-File.
 * \retval SXM_E_OK    Data has been written to file system successfully.
 * \retval SXM_E_PIPE  Error writing SXi data to file system
 *
 * \note  The requested section is written to disk, the section
 *        values are updated in the root block, and the root block is the
 *        written.
 *
 ******************************************************************************/
int sxm_hqcclogo_cfile_commit(SXMIOStat *pStat)
{
    INT32 rc = SXM_E_OK, num;
    UINT32 sections_update = service->hqccLogoCycleSectionUpdate;
    SXMIOStat ioStat = { 0U };
    if (pStat == NULL) {
        pStat = &ioStat;
    }

    /********************************/
    /* SAVING Assignment TABLE      */
    /********************************/
    /* does the table need saving ? */
    if (ISBITSET(service->hqccLogoCycleSectionUpdate, HQCCLOGO_SECTION_TAB_OFFSET)) {
        /* table need updating */
        num = sxm_cfile_secure(service->pCycle,&service->pCycleData->sFileRoot, HQCCLOGO_SECTION_TAB_OFFSET, pStat);
        if (num <= 0) {
            ERROR_PKT("Unable to store C-File section.");
            BITCLR(service->hqccLogoCycleSectionUpdate, HQCCLOGO_SECTION_TAB_OFFSET);
        }
    }

    /********************************/
    /* SAVING Delete Structure      */
    /********************************/
    /* does the table need saving ? */
    if (ISBITSET(service->hqccLogoCycleSectionUpdate, HQCCLOGO_SECTION_DEL_OFFSET)) {
        /* table need updating */
        num = sxm_cfile_secure(service->pCycle,&service->pCycleData->sFileRoot, HQCCLOGO_SECTION_DEL_OFFSET, pStat);
        if (num <= 0) {
            ERROR_PKT("Unable to store C-File section.");
            BITCLR(service->hqccLogoCycleSectionUpdate, HQCCLOGO_SECTION_DEL_OFFSET);
        }
    }

    /***********************************/
    /* SAVING ROOT                     */
    /***********************************/
    /* safety check on the section total counts before saving root */
    if (service->hqccLogoCycleSectionUpdate != 0) {
        hqccLogoTabVer = (UINT16)(hqccLogoTabVer + 1);
        num = sxm_cfile_commit(service->pCycle, &service->pCycleData->sFileRoot, pStat);

        if (num <= 0)
        {
            rc = SXM_E_PIPE;
        }
    }

    if (sections_update != service->hqccLogoCycleSectionUpdate) {
        rc = SXM_E_PIPE;
    }

    service->hqccLogoCycleSectionUpdate ^= sections_update;

    return rc;
}

/*******************************************************************************
* This is the Service Message handler.
* This function runs once the message has come to via the service's monitor
* queue. Possible messages include:
*
* #HQCCLOGO_VERSION_UPDATE - this indicates an HQ Assignment Table version
* update has taken place. The WBMD Version service will notify the HQ logo
* service of the update. A message will then be passed to this thread to
* update the version number(s) without blocking the WBMD thread.
*
* \param[in] msgType message type
* \param[in] msgSize message size
* \param[in] pData   Pointer to message data.
*
********************************************************************************/
void sxm_hqcclogo_msg_handler(uint msgType, uint msgSize, void *pData) {

    UNUSED_VAR(msgSize);
    if (msgType == HQCCLOGO_VERSION_UPDATE) {
        SXM_WBMD_VER *pVer = (SXM_WBMD_VER *)pData;
        sxm_hqcclogo_cb_channel_version_update(&pVer->logoHqChVer);
        sxm_hqcclogo_cb_category_version_update(&pVer->logoHqCatVer);
        sxm_hqcclogo_cb_super_category_version_update(&pVer->logoHqSuperCatVer);
    }
    else {
        DEBUG_API("Unknown message %u", msgType);
    }

    return;
}


#endif
