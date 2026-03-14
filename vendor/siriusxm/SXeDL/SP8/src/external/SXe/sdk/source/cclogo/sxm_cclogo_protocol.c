/******************************************************************************/
/*                Copyright (c) Sirius XM Satellite Radio, Inc.               */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Satellite Radio, Inc.      */
/******************************************************************************/
/***************************************************************************//**
 *
 * \file sxm_cclogo_protocol.c
 * \author David Franklin
 * \date 3/22/2016
 *
 * Protocol level Implementation of the SXM SDK for Integrated Channel/Category Logo Service
 *
 ********************************************************************************/

#include <sxm_build.h>

#if SXM_USE_CCLOGO

#define DEBUG_TAG "cclogo"

#include "sxm_typ.h"
#include "sxm_cclogo_internal.h"
#include "wbmd/sxm_wbmd_internal.h"
#include "util/sxm_image_internal.h"

#ifdef SXM_DEBUG_PKT_METRICS
SXESDK_API UINT32 cclogo_packets;
SXESDK_API UINT32 cclogo_bytes;
#endif

/* macro for marking CFile data to be saved */
#define SXM_CCLOGO_SAVE_TABLE()           BITSET(service->ccLogoCycleSectionUpdate, CCLOGO_SECTION_TAB_OFFSET)
#define SXM_CCLOGO_SAVE_DELETE()          BITSET(service->ccLogoCycleSectionUpdate, CCLOGO_SECTION_DEL_OFFSET)

/* service pointer */
static CCLogoService *service = NULL;
/* current version for each Logo table, from Version Table which is part of WBMD service */
static UINT32 verChannel = SXM_CCLOGO_LAVER_INVAL;
static UINT32 verCategory = SXM_CCLOGO_LAVER_INVAL;
static UINT32 verSuperCat = SXM_CCLOGO_LAVER_INVAL;

/* logo file name build helpers */
static char cclogoUseClassA[] = {'C', 'S', 'T', 'F'};
static char *cclogoUseClassAFType[] = {"png", "png", "png", "png" };

static char cclogoUseClassB[] = {'C', 'V', 'W', 'F' };
static char *cclogoUseClassBFType[] = {"png", "svg", "svg", "png" };

static char cclogoType[] = {'l', 'd', 'b'};

static void sxm_cclogo_handle_logo_file(SXMBitBuff *pkt, UINT32 carid);
static void sxm_cclogo_handle_assignment(SXMBitBuff *pkt);
static int sxm_cclogo_handle_delete_file_list(SXMBitBuff *pkt);
static void sxm_cclogo_delete_file(UINT8 type, UINT16 id, BOOL keepVer, UINT8 ver);
static void sxm_cclogo_set_up_for_rcvr_class(UINT8 type, char *pUVal, char **pFType);
static INT32 sxm_cclogo_cfile_open(void);
static void sxm_cclogo_def_tab_param_init(void);
static void sxm_cclogo_tab_instance_init(void);
static INT32 sxm_read_default(UINT8 type, UINT8 bckgnd, ccLogoImage *ret);
static INT32 sxm_read_fallback(UINT8 bckgnd, ccLogoImage *ret);
static INT32 cclogo_image_init(ccLogoImage *ret, char type);
static ccLogoAssignmentData *sxm_logo_get_current_table(UINT8 type);
static SXMImageFormat sxm_cclogo_get_image_format(logoTypes type);

#define DATA_LOCK() sxm_mutex_lock(&(service->service_mutex))
#define DATA_UNLOCK() sxm_mutex_unlock(&(service->service_mutex))

#define GET_RECEIVER_CLASS() (service->receiverClass)
#define IS_RECEIVER_CLASS_A() (service->receiverClass == SXM_SDK_RECEIVER_CLASS_A)
#define IS_RECEIVER_CLASS_B() (service->receiverClass == SXM_SDK_RECEIVER_CLASS_B)

/* Special debug macros */
#define SXM_CCLOGO_LOG_AU_PACKET(_carId, _auSize) \
    DEBUG_PKT("Incoming AU (CARID: %u, Size: %u)", (_carId), (_auSize))

#define SXM_CCLOGO_LOG_FILE_AU(_carId, _auct, _autot, _logoUse, _logoId, _logoVer, _offset) \
    DEBUG_PKT("STARTED COLLECTING (CARID: %u, AU: %u/%u, logoUse: %u, " \
              "logoID: %u, logoVer: %u, offset: %u)", (_carId), (_auct), \
              (_autot), (_logoUse), (_logoId), (_logoVer), (_offset))

#define SXM_CCLOGO_LOG_FILE_DATA_COMPLETE(_carId, _logoUse, _logoId, _logoVer, _offset) \
    EVENT_PKT("PROCESSED LOGO FILE (CARID: %u, logoUse: %u, logoID: %u," \
              " logoVer: %u, offset: %u)", (_carId), (_logoUse), \
              (_logoId), (_logoVer), (_offset))

#define SXM_CCLOGO_LOG_ASSIGNMENT_DATA_COMPLETE(_laver, _atype) \
    EVENT_PKT("PROCESSED ASSIGNMENT (LAVER: %u, ATYPE: %u)", (_laver), (_atype))

#define SXM_CCLOGO_LOG_DELETE_LIST_AU(_ldver) \
    DEBUG_PKT("Delete List AU (LDVER: %u)", (_ldver))

#define SXM_CCLOGO_LOG_DELETE_LIST_DATA_COMPLETE(_ldver) \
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
static BOOL sxm_logo_assignment_table_update(UINT16 version, ccLogoAssignmentData *slot0, ccLogoAssignmentData *slot1) {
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
 * \brief Update the Logo Channel Assignment Table version number.
 * 
 * This function is called by the Wideband Metadata Version Table function 
 * when a new Logo Channel Assignment Table version is received. The new 
 * version is saved and the Channel Assignment slots are checked. If the new
 * version is in one of the slots then the CURRENT flags are updated. If the 
 * new version has not been saved in either slot then both CURRENT flags are
 * cleared.
 *
 * \param[in]   version - Pointer to memory containing the updated version 
 *                        number for the Channel Assignment table.
 *
 ********************************************************************************/
void sxm_cclogo_cb_channel_version_update(UINT16 *version) {
    ccLogoAssignmentData *slot0 = &service->pCycleTable->slot0.chTable;
    ccLogoAssignmentData *slot1 = &service->pCycleTable->slot1.chTable;

    DEBUG_PKT("LOGO CHANNEL VERSION UPDATED: %u -> %u", verChannel, *version);
    verChannel = *version;

    if (sxm_logo_assignment_table_update((UINT16)verChannel, slot0, slot1) == TRUE) {
        DATA_LOCK();
        SXM_CCLOGO_SAVE_TABLE();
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
 * \brief Update the Logo Category Assignment Table version number.
 * 
 * This function is called by the Wideband Metadata Version Table function 
 * when a new Logo Category Assignment Table version is received. The new 
 * version is saved and the Category Assignment slots are checked. If the new
 * version is in one of the slots then the CURRENT flags are updated. If the 
 * new version has not been saved in either slot then both CURRENT flags are
 * cleared.
 *
 * \param[in]   version - Pointer to memory containing the updated version 
 *                        number for the Category Assignment table.
 *
 ********************************************************************************/
void sxm_cclogo_cb_category_version_update(UINT16 *version) {
    ccLogoAssignmentData *slot0 = &service->pCycleTable->slot0.catTable;
    ccLogoAssignmentData *slot1 = &service->pCycleTable->slot1.catTable;

    DEBUG_PKT("LOGO CAT VERSION UPDATED: %u -> %u", verCategory, *version);
    verCategory = *version;

    if (sxm_logo_assignment_table_update((UINT16)verCategory, slot0, slot1) == TRUE) {
        DATA_LOCK();
        SXM_CCLOGO_SAVE_TABLE();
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
 * \brief Update the Logo Super Category Assignment Table version number.
 * 
 * This function is called by the Wideband Metadata Version Table function 
 * when a new Logo Super Category Assignment Table version is received. The new 
 * version is saved and the Super Category Assignment slots are checked. If the new
 * version is in one of the slots then the CURRENT flags are updated. If the 
 * new version has not been saved in either slot then both CURRENT flags are
 * cleared.
 *
 * \param[in]   version - Pointer to memory containing the updated version 
 *                        number for the SuperCategory Assignment table.
 *
 ********************************************************************************/
void sxm_cclogo_cb_super_category_version_update(UINT16 *version) {
    ccLogoAssignmentData *slot0 = &service->pCycleTable->slot0.superCatTable;
    ccLogoAssignmentData *slot1 = &service->pCycleTable->slot1.superCatTable;

    DEBUG_PKT("LOGO SUPER CAT VERSION UPDATED: %u -> %u", verSuperCat, *version);
    verSuperCat = *version;

    if (sxm_logo_assignment_table_update((UINT16)verSuperCat, slot0, slot1) == TRUE) {
        DATA_LOCK();
        SXM_CCLOGO_SAVE_TABLE();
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
 * This function updates the Database File for the Channel/Category Logo service. 
 * First it determines which part of the table to check (Channel, Super Category, Category).
 * It then compares the received update to information already stored in the Database
 * (if any) and determines where to save the update. Each part of the Database has two
 * slots, allowing two versions to be saved (CURRENT and NEXT). Here is the algorithm
 * used to determine where and what to save:
 * 
 * A receiver shall use the following algorithm for managing the storage of the logo assignment 
 * version tables.  Let the two tables be stored in SLOT0 and SLOT1. The version of the logo assignment 
 * table that is referenced in the Integrated Metadata Version Table (LogoChannelVersion, LogoCatVersion, 
 * and LogoSuperCatVersion) shall be called the CURRENT version. If the receiver does not have the CURRENT 
 * version saved in either SLOT, it shall wait for that version and save it into SLOT0 before displaying any 
 * logos. If the receiver sees a version in the Logo Assignment Carousel other than the CURRENT version, it 
 * shall be called the NEXT version. If the receiver does not have the NEXT version stored:
 * If the receiver has the CURRENT version stored, it shall store the NEXT version into SLOT0 if the current 
 * version is in SLOT1 and vice-versa.
 * If the receiver does not have the CURRENT version stored, it shall store the NEXT version in SLOT1.
 *
 * \param[in] aFile     Pointer to the decoded AU received.
 *
 ********************************************************************************/
static int sxm_cclogo_db_update(ccLogoAssignmentData *aFile) {
    ccLogoAssignmentData *slot0 = NULL;
    ccLogoAssignmentData *slot1 = NULL;
    UINT32 verCurrent = SXM_CCLOGO_LAVER_INVAL;
    UINT32 type = SXM_CCLOGO_ATYPE_INVALID;
    int rc = SXM_E_OK;

    /* first determine which table type is being saved */
    switch (aFile->atype) {
        case SXM_CCLOGO_ATYPE_CHAN:
            slot0 = &service->pCycleTable->slot0.chTable;
            slot1 = &service->pCycleTable->slot1.chTable;
            DATA_LOCK();
            verCurrent = verChannel;
            DATA_UNLOCK();
            type = SXM_CCLOGO_CHANNEL_TABLE;
            DEBUG_PKT("Channel Assignment Update");
            break;
        case SXM_CCLOGO_ATYPE_CAT:
            slot0 = &service->pCycleTable->slot0.catTable;
            slot1 = &service->pCycleTable->slot1.catTable;
            DATA_LOCK();
            verCurrent = verCategory;
            DATA_UNLOCK();
            type = SXM_CCLOGO_CATEGORY_TABLE;
            DEBUG_PKT("Category Assignment Update");
            break;
        case SXM_CCLOGO_ATYPE_SUPERCAT:
            slot0 = &service->pCycleTable->slot0.superCatTable;
            slot1 = &service->pCycleTable->slot1.superCatTable;
            DATA_LOCK();
            verCurrent = verSuperCat;
            DATA_UNLOCK();
            type = SXM_CCLOGO_SUPER_CATEGORY_TABLE;
            DEBUG_PKT("Super Category Assignment Update");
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
                SXM_CCLOGO_SAVE_TABLE();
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
                sxm_logo_assignment_table_update(aFile->version, slot0, slot1);
            }
        }
        /* received version is not the CURRENT, then save as the NEXT version */
        else {
            WARN_PKT("Logo Assignment version (%u) does not match "
                "version in Version Table (%u) (ATYPE=%u)", aFile->version, verCurrent, aFile->atype);
            /* if the receiver does not have a CURRENT version AND the receiver does not
               have a NEXT version stored, then save data in SLOT1 */
            if ((slot0->fCurrent == FALSE) && (slot1->fCurrent == FALSE)) {
                /* check to see if this update has already been saved */
                if ((slot1->version != aFile->version) || (slot1->fValid != TRUE)) {
                    DATA_LOCK();
                    memcpy(slot1, aFile, sizeof(ccLogoAssignmentData));
                    slot1->fValid = TRUE;
                    SXM_CCLOGO_SAVE_TABLE();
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
                    SXM_CCLOGO_SAVE_TABLE();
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
                    SXM_CCLOGO_SAVE_TABLE();
                    DATA_UNLOCK();
                }
            }
        }
    } while (0);

    return rc;
}

/*****************************************************************************//**
 *
 * \brief Delete a cclogo file.
 * 
 * This function deletes all versions of a given cclogo ID. If a given version
 * is flagged to keep, then it is skipped. All other versions that are found
 * are deleted.
 *
 * \param[in] type      The type of image:  SXM_CCLOGO_ATYPE_CHAN (Channel)
 *                                          SXM_CCLOGO_ATYPE_SUPERCAT (Super Category)
 *                                          SXM_CCLOGO_ATYPE_CAT (Category).
 * \param[in] id        The image ID, either provided by the Protocol or the User.
 * \param[in] keepVer   If TRUE then the file with version = ver is skipped.
 *                      If FALSE then all versions are deleted.
 * \param[in] ver       The version number for the given image ID.
 *
 ********************************************************************************/
static void sxm_cclogo_delete_file(UINT8 type, UINT16 id, BOOL keepVer, UINT8 ver) {
    UINT16 nextVer, i;
    char fName[SXM_CCLOGO_MAX_FILENAME_SIZE];
    char uVal;
    char *fType;

    /* set up U value and file extension for recevier class */
    sxm_cclogo_set_up_for_rcvr_class(type, &uVal, &fType);

    for (nextVer = 0; nextVer <= SXM_CCLOGO_MAX_VER; nextVer ++) {
        if ((keepVer == FALSE) || (nextVer != ver)) {
            /* remove all logo variations for specific logo */
            for (i = 0; i < sizeof(cclogoType) / sizeof(cclogoType[0]); i++) {
                sxm_snprintf(fName, sizeof(fName), "L%c%04d_T%c_V%03d.%s", uVal, id, cclogoType[i], nextVer, fType);
                DATA_LOCK();
                sxm_file_remove(SXM_CCLOGO_IMAGE_FILE_TYPE, SXM_CCLOGO_SERVICE_NAME, fName);
                DATA_UNLOCK();
            }
        }
    }
    return;
}

/*****************************************************************************//**
 *
 * \brief Set up U value and ext based on receiver class.
 * 
 * This function sets up U value and extension for image file name based on recever class.
 *
 * \param[in] type      The type of image:  SXM_CCLOGO_ATYPE_CHAN (Channel)
 *                                          SXM_CCLOGO_ATYPE_SUPERCAT (Super Category)
 *                                          SXM_CCLOGO_ATYPE_CAT (Category).
 * \param[in] pUval     Pointer to U value in file name
 * \param[in] pFtype    Pointer to file type string.
 *
 ********************************************************************************/
static void sxm_cclogo_set_up_for_rcvr_class(UINT8 type, char *pUVal, char **pFType) {
    /* set up for receiver class */
    if (IS_RECEIVER_CLASS_A()) {
        *pUVal = cclogoUseClassA[type];
        *pFType = cclogoUseClassAFType[type];
    } else {
        *pUVal = cclogoUseClassB[type];
        *pFType = cclogoUseClassBFType[type];
    }
}

/*****************************************************************************//**
 *
 * \brief Handle incoming data packets for the Logo File Carousel.
 * 
 * This function decodes data packets for Logo File carousels (both High and Low
 * priority as well as .svg). This may be a multiAU message. The first AU header is saved along 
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
static void sxm_cclogo_handle_logo_file(SXMBitBuff *pkt, UINT32 carid) {
    UINT32 ctsize;
    UINT32 autot = 0;
    UINT32 auct = 0;
    UINT8 logoUse = SXM_CCLOGO_ATYPE_INVALID;
    UINT16 logoID = SXM_CCLOGO_DEFAULT_ID;
    UINT8 logoVer = 0;
    UINT16 offset = 0;
    UINT16 fileSize;
    UINT32 extcnt;
    UINT16 bytesToCopy = 0;
    char newFname[SXM_CCLOGO_MAX_FILENAME_SIZE];
    char bckgnd;
    int rc = -1;
    BOOL logoSaved = FALSE;
    UINT16 numBytes;
    UINT32 sizeToCheck;
    byte *beginBuff;
    byte *endBuff;
    BOOL validAssign = TRUE;
    ccLogoAssignmentData *aTable;
    UINT16 count;
    size_t sz = 0;
    UINT32 imageOffset;
    char uVal;
    char *fType;

    DEBUG_PKT("Enter Logo File");

    do {
        /* validate that receiver class supports carusel id */
        if (IS_RECEIVER_CLASS_A()) {
            if ((carid != SXM_CCLOGO_HI_PRIO_CARID) && (carid != SXM_CCLOGO_LO_PRIO_CARID)) {
                break;
            } else {
                imageOffset = carid;
            }
        } else {
            if ((carid == SXM_CCLOGO_SVG_CARID)) {
                imageOffset = SXM_CCLOGO_SVG_IMAGE_OFFSET;
            } else {
                if ((carid == SXM_CCLOGO_HI_PRIO_CARID) || (carid == SXM_CCLOGO_LO_PRIO_CARID)) {
                    imageOffset = carid;
                } else {
                    break;
                }
            }
        }

        /* keep track of number of bytes in header, start with PVN + CARID */
        beginBuff = pkt->b - 1;

        /* process header */
        if (FLAG()) {
            NEXT(ctsize, SXM_CCLOGO_CTSIZE_SIZE) + 1;
            NEXT(autot, ctsize);
            NEXT(auct, ctsize);
        }

        NEXT_TO(UINT8, logoUse, SXM_CCLOGO_LOGOUSE_SIZE);
        /* verify value for LOGOUSE is valid, else do not process */
        if (logoUse > SXM_CCLOGO_ATYPE_CAT) {
            ERROR_PKT("Unsupported LOGOUSE: %u", logoUse);
            break;
        }

        NEXT_TO(UINT16, logoID, SXM_CCLOGO_LOGOID_SIZE);
        NEXT_TO(UINT8, logoVer, SXM_CCLOGO_LOGOVER_SIZE);
        /* is the image Offset present? */
        if (FLAG()) {
            NEXT_TO(UINT16, offset, SXM_CCLOGO_OFFSET_SIZE);
        }

        /* check for extra header data and consume it if present */
        if (FLAG()) {
            NEXT(extcnt, SXM_CCLOGO_EXTCNT_SIZE) + 1;
            SKIP(extcnt * SXM_ARCH_BITS_IN_BYTE);
        }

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
        numBytes = (UINT16)(endBuff - beginBuff);

        /* this is the first AU initialize for beginning of image collection */
        if (auct == 0) {
            /* make sure image parameters are valid before continuing, this will validate both 
               LOGOUSE and LOGOID fields */
            switch (logoUse) {
                case SXM_CCLOGO_ATYPE_CHAN:
                    if (logoID > SXM_CCLOGO_CHAN_LOGOID_MAX) {
                        ERROR_PKT("Unsupported Channel Logo ID: %u", logoID);
                        validAssign = FALSE;
                    }
                    break;
                case SXM_CCLOGO_ATYPE_SUPERCAT:
                    if (logoID > SXM_CCLOGO_SUPERCAT_LOGOID_MAX) {
                        ERROR_PKT("Unsupported Supercategory Logo ID: %u", logoID);
                        validAssign = FALSE;
                    }
                    break;
                case SXM_CCLOGO_ATYPE_CAT:
                    if (logoID > SXM_CCLOGO_CAT_LOGOID_MAX) {
                        ERROR_PKT("Unsupported Category Logo ID: %u", logoID);
                        validAssign = FALSE;
                    }
                    break;
                default:
                    ERROR_PKT("Unsupported LOGOUSE: %u", logoUse);
                    validAssign = FALSE;
                    break;
            }

            /* if image sent with invalid LOGOUSE or LOGOID then do not save */
            if (validAssign == FALSE) {
                break;
            }

            /* valid image data, start processing */
            service->imageData[imageOffset].imageSize = 0;
            service->imageData[imageOffset].bp = service->imageData[imageOffset].image;
            service->imageData[imageOffset].logoUse = logoUse;
            service->imageData[imageOffset].logoID = logoID;
            service->imageData[imageOffset].logoVer = logoVer;
            service->imageData[imageOffset].lastAU = 0;
            service->imageData[imageOffset].offset = offset;
            service->imageData[imageOffset].headerSize = numBytes;

            SXM_CCLOGO_LOG_FILE_AU(carid, auct, autot, logoUse, logoID, logoVer, offset);
        }
        else {
            /* If the current AU is not equal to the last AU + 1,
               then we missed an AU so stop */
            if (auct != (service->imageData[imageOffset].lastAU + 1U)) {
                DEBUG_PKT("Skipped non sequential CARID %u AU#%u", carid, auct);
                break;
            }

            /* If this is not the first AU,
               then make sure AU header values match with the first AU,
               otherwise there is an error */
            if ((service->imageData[imageOffset].logoUse != logoUse) ||
                (service->imageData[imageOffset].logoID != logoID) ||
                (service->imageData[imageOffset].logoVer != logoVer) ||
                (service->imageData[imageOffset].offset != offset)) {

                DEBUG_PKT("Skipped CARID %u AU#%u (mismatch): "
                          "logoUse: %u, logoID: %u, logoVer: %u, offset: %u",
                          carid, auct, logoUse, logoID, logoVer, offset);
                break;
            }

            service->imageData[imageOffset].lastAU = (UINT16)auct;
        }

        /* process the image part of the AU, if the size of the image exceeds the maximum size,
           then there is an error with the received data so exit */
        bytesToCopy = (UINT16)(pkt->e - pkt->b);
        service->imageData[imageOffset].imageSize = (UINT16)(service->imageData[imageOffset].imageSize + bytesToCopy);
        sizeToCheck = (offset == 0) ? service->imageData[imageOffset].imageSize :
            (service->imageData[imageOffset].imageSize + service->imageData[imageOffset].headerSize);
        if (offset > (service->imageData[imageOffset].headerSize + SXM_CCLOGO_MAX_IMAGE_SIZE) ||
            sizeToCheck > (offset + SXM_CCLOGO_MAX_IMAGE_SIZE))
        {
            ERROR_PKT("Image data size exceeded maximum %u. "
                "CARID %u AU#%u: logoUse: %u, logoID: %u, logoVer: %u, offset: %u",
                SXM_CCLOGO_MAX_IMAGE_SIZE,
                carid, auct, logoUse, logoID, logoVer, offset);
            break;
        }
        memcpy(service->imageData[imageOffset].bp, pkt->b, bytesToCopy);
        service->imageData[imageOffset].bp += bytesToCopy;

        DEBUG_PKT("SAVED AU %u/%u, CARID: %u, "
            "logoUse: %u, logoID: %u, logoVer: %u, offset: %u, size: %u",
            auct, autot, carid, logoUse, logoID, logoVer, offset, bytesToCopy);

        /* save image(s) to file(s) when done */
        if (autot == auct) {
            /* if F+OFFSET is 0 then there is only 1 image and it is type "Both" */
            if (service->imageData[imageOffset].offset == 0) {
                bckgnd = 'b';
                fileSize = service->imageData[imageOffset].imageSize;
            }
            /* if F+OFFSET not 0 then there are 2 images and the first is type "Dark" */
            else {
                offset = (UINT16)(service->imageData[imageOffset].offset - service->imageData[imageOffset].headerSize);
                bckgnd = 'd';
                fileSize = offset;
            }

            /* set up U value and file extension for recevier class */
            sxm_cclogo_set_up_for_rcvr_class(logoUse, &uVal, &fType);

            /* build file name from header data collected */
            sxm_snprintf(newFname,
                            SXM_CCLOGO_MAX_FILENAME_SIZE,
                            "L%c%04d_T%c_V%03d.%s",
                             uVal,
                             logoID, bckgnd, logoVer, fType);

            /* if this file already exists then no need to continue */
            if ((sxm_file_size(SXM_CCLOGO_IMAGE_FILE_TYPE, SXM_CCLOGO_SERVICE_NAME, newFname, &sz) != -1) && (sz != 0))
            {
                DEBUG_PKT("File '%s' already saved", newFname);
                rc = SXM_E_OK;
                break;
            }
            
            DATA_LOCK();
            /* save "dark" or "both" image received */
            rc = sxm_file_save(SXM_CCLOGO_SERVICE_NAME, newFname,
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
                fileSize = (UINT16)(service->imageData[imageOffset].imageSize - offset);
                bckgnd = 'l';

                /* set up U value and file extension for recevier class */
                sxm_cclogo_set_up_for_rcvr_class(logoUse, &uVal, &fType);

                /* build file name from header data collected */
                sxm_snprintf(newFname,
                             SXM_CCLOGO_MAX_FILENAME_SIZE,
                             "L%c%04d_T%c_V%03d.%s",
                             uVal,
                             logoID, bckgnd, logoVer, fType);

                /* if this file already exists then no need to continue */
                sz = 0;
                if ((sxm_file_size(SXM_CCLOGO_IMAGE_FILE_TYPE, SXM_CCLOGO_SERVICE_NAME, newFname, &sz) != -1) && (sz != 0))
                {
                    DEBUG_PKT("File '%s' already saved", newFname);
                    rc = SXM_E_OK;
                    break;
                }
                DATA_LOCK();
                rc = sxm_file_save(SXM_CCLOGO_SERVICE_NAME, newFname,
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
            if (logoID == SXM_CCLOGO_DEFAULT_ID) {
                /* default images saved, delete any old versions */
                sxm_cclogo_delete_file(logoUse, logoID, TRUE, logoVer);

                /* notify user Default image has changed */
                LOCK(service->request_mutex);
                if (service->request != NULL) {
                    service->request(SXM_CCLOGO_DEFAULT_CHANGE, logoUse, logoID, logoVer, service->usercx);
                }
                UNLOCK(service->request_mutex);
            }
            /* If not a Default, then check to see if this new logo is a part of the current
               Assignment Table. If so then notify the user of the updated image */
            else {
                aTable = sxm_logo_get_current_table(logoUse);
                if (aTable != NULL) {
                    for (count = 0; count < aTable->acnt; count++) {
                        /* if the image is in the current table then stop the search, count will
                           indicate the image was found */
                        if ((aTable->logoID[count] == logoID) && (aTable->logoVer[count] == logoVer)) {
                            break;
                        }
                    }
                    /* if the image ID and Version are already in the table then notify user the image
                       was received */
                    if (count < aTable->acnt) {
                        /* notify image has changed */
                        LOCK(service->request_mutex);
                        if (service->request != NULL) {
                            service->request(SXM_CCLOGO_IMAGE_CHANGE, logoUse, logoID, logoVer, service->usercx);
                        }
                        UNLOCK(service->request_mutex);
                    }
                }
            }
        }
    } while (0);

    if ((SXM_E_OK == rc) && (TRUE == logoSaved)) {
        SXM_CCLOGO_LOG_FILE_DATA_COMPLETE(carid, logoUse, logoID, logoVer, offset);
    }

    return;
}

/*****************************************************************************//**
 *
 * \brief Handle incoming data packets for the Assignment Table Carousel.
 * 
 * This function decodes data packets for Logo Assignment carousel.
 *
 * \param[in] pkt       Pointer to the data stream to decode.
 *
 ********************************************************************************/
static void sxm_cclogo_handle_assignment(SXMBitBuff *pkt) {
    UINT16 laver;
    UINT8 atype;
    UINT16 count;
    UINT16 maxEntries = 0, maxID = 0;
    UINT32 extcnt;
    ccLogoAssignmentData *afile = NULL;

    DEBUG_PKT("Assignment");

    /* read the logo Assignment version */
    NEXT_TO(UINT16, laver, SXM_CCLOGO_LAVER_SIZE);
    /* read the logo Assignment type */
    NEXT_TO(UINT8, atype, SXM_CCLOGO_ATYPE_SIZE);
    DEBUG_PKT("version = %u, atype = %u", laver, atype);

    if (atype == SXM_CCLOGO_ATYPE_CHAN) {
        afile = &service->aTable.chTable;
        maxEntries = SXM_CCLOGO_CHAN_MAX_ENTRIES;
        maxID = SXM_CCLOGO_CHAN_LOGOID_MAX;
    }
    else if (atype == SXM_CCLOGO_ATYPE_SUPERCAT) {
        afile = &service->aTable.superCatTable;
        maxEntries = SXM_CCLOGO_SUPERCAT_MAX_ENTRIES;
        maxID = SXM_CCLOGO_SUPERCAT_LOGOID_MAX;
    }
    else if (atype == SXM_CCLOGO_ATYPE_CAT) {
        afile = &service->aTable.catTable;
        maxEntries = SXM_CCLOGO_CAT_MAX_ENTRIES;
        maxID = SXM_CCLOGO_CAT_LOGOID_MAX;
    }
    else {
        ERROR_PKT("Unsupported ATYPE: %u", atype);
    }

    /* if a valid ATYPE was received then proceed reading rest of the message */
    if (afile != NULL) {
        /* read the number of values in Assignment array */
        afile->version = laver;
        afile->atype = atype;
        NEXT_TO_ADD(UINT16, count, SXM_CCLOGO_COUNT_SIZE, 1);
        DEBUG_PKT("count = %u", count);
        /* make sure ACNT does not exceed maximum size for the number of entries */
        if (count <= maxEntries) {

            afile->acnt = count;

            for (count = 0; count < afile->acnt; count++) {
                /* get Logo ID if present */
                if (FLAG()) {
                    NEXT_TO(UINT16, afile->logoID[count], SXM_CCLOGO_LOGOID_SIZE);
                    if (afile->logoID[count] > maxID)
                    {
                        ERROR_PKT("Unsupported Logo ID for type %u: %u",
                            atype, afile->logoID[count]);
                        break;
                    }
                    /* get Logo version */
                    NEXT_TO(UINT8, afile->logoVer[count], SXM_CCLOGO_LOGOVER_SIZE);
                }
                /* if Logo ID not present then set ID to 0 */
                else {
                    afile->logoID[count] = 0;
                    afile->logoVer[count] = 0;
                }
            }
            // if some logoID is invalid the AU ignored
            if (count == afile->acnt)
            {
                /* check for extra data and consume it if present */
                if (FLAG()) {
                    NEXT(extcnt, SXM_CCLOGO_EXTCNT_SIZE) + 1;
                    SKIP(extcnt * 8);
                }

                ALIGN();

                if (0 == pkt->err) {
                    /* Decode Assignment complete, save as needed */
                    if (SXM_E_OK == sxm_cclogo_db_update(afile)) {
                        SXM_CCLOGO_LOG_ASSIGNMENT_DATA_COMPLETE(laver, atype);
                    }
                }
                else {
                    ERROR_PKT("Assignment reading failed");
                }
            }
        }
        else {
            ERROR_PKT("ACNT for type %u exceeds max value: %u > %u",
                  atype, count, maxEntries);
        }
    }

    return;
}

/*****************************************************************************//**
 *
 * \brief Handle incoming data packets for the Delete File List Carousel.
 * 
 * This function decodes data packets for Logo Delete File carousel,
 *
 * \param[in] pkt       Pointer to the data stream to decode.
 *
 ********************************************************************************/
static int sxm_cclogo_handle_delete_file_list(SXMBitBuff *pkt) {
    UINT16 ldver;
    UINT8 logouse;
    UINT8 useCount;
    UINT16 dcnt;
    UINT16 count, acount;
    UINT16 logoid = 0;
    UINT8 keepLogoVer;
    BOOL keepVer;
    UINT32 extcnt;
    ccLogoAssignmentData *aTable;
    int rc = SXM_E_OK;

    NEXT_TO(UINT16, ldver, SXM_CCLOGO_LDVER_SIZE);
    SXM_CCLOGO_LOG_DELETE_LIST_AU(ldver);
    do {
        /* check ldver against the last delete performed, if versions are the
           same then there is nothing to do */
        if (service->pCycleDel->fValid == TRUE) {
            if (ldver == service->pCycleDel->ldVer) {
                DEBUG_PKT("Skipped saved version %u", ldver);
                break;
            }
        }

        /* read payload, repeat for each value of LOGOUSE */
        for (useCount = 0; useCount < (SXM_CCLOGO_MAX_TABLE_SIZE - SXM_CCLOGO_OFFSET_TYPE_ID); useCount++) {
            NEXT_TO(UINT8, logouse, SXM_CCLOGO_LOGOUSE_SIZE);
            NEXT_TO(UINT16, dcnt, SXM_CCLOGO_DCNT_SIZE);
            /* validate size of DCNT, stop if there is an error */
            if (dcnt > SXM_CCLOGO_DCNT_MAX) {
                ERROR_PKT("Invalid DCNT: %u", dcnt);
                rc = SXM_E_ERROR;
                break;
            }
            for (count = 0; count < dcnt; count++) {
                NEXT_TO(UINT16, logoid, SXM_CCLOGO_LOGOID_SIZE);
                if ((logouse == SXM_CCLOGO_ATYPE_CHAN && logoid > SXM_CCLOGO_CHAN_LOGOID_MAX) ||
                    (logouse == SXM_CCLOGO_ATYPE_SUPERCAT && logoid > SXM_CCLOGO_SUPERCAT_LOGOID_MAX) ||
                    (logouse == SXM_CCLOGO_ATYPE_CAT && logoid > SXM_CCLOGO_CAT_LOGOID_MAX))
                {
                    ERROR_PKT("Unsupported Logo ID for type %u: %u", logouse, logoid);
                    break;
                }
                /* initialize keep flag to false for each ID, then check for KEEPLOGOVER */
                keepVer = FALSE;
                keepLogoVer = 0;
                if (FLAG()) {
                    NEXT_TO(UINT8, keepLogoVer, SXM_CCLOGO_LOGOVER_SIZE);
                    keepVer = TRUE;
                }
                /* delete files as needed */
                sxm_cclogo_delete_file(logouse, logoid, keepVer, keepLogoVer);
                aTable = sxm_logo_get_current_table(logouse);
                if (aTable != NULL) {
                    for (acount = 0; acount < aTable->acnt; acount++) {
                        /* if the image is in the current table then stop the search, count will
                           indicate the image was found */
                        if (aTable->logoID[acount] == logoid) {
                           /* if the image ID in the table and version isn't keepLogoVer then notify user the image
                              was deleted */
                            if (keepVer == FALSE || (aTable->logoVer[acount] != keepLogoVer)) {
                                LOCK(service->request_mutex);
                                if (service->request != NULL) {
                                    service->request(SXM_CCLOGO_IMAGE_DELETE, logouse, logoid, aTable->logoVer[acount], service->usercx);
                                }
                                UNLOCK(service->request_mutex);
                            }
                        }
                    }
                }
            }
            // if some logoID is invalid the AU ignored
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
            NEXT(extcnt, SXM_CCLOGO_EXTCNT_SIZE) + 1;
            SKIP(extcnt * 8);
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
        SXM_CCLOGO_SAVE_DELETE();

        SXM_CCLOGO_LOG_DELETE_LIST_DATA_COMPLETE(ldver);

    } while (0);

    return rc;
}

/*****************************************************************************//**
 *
 * \brief Handle completed AU for the Channel Logo service.
 * 
 * This function is called when the low-level interface determines a complete
 * Channel Logo AU has been received. First it validates the message and checks
 * the PVN to make sure the message can be decoded. Then it checks the Carousel
 * ID. If the Carousel ID is known then the appropriate function will be called 
 * to complete decoding the AU.
 *
 * \param[in] buff       Pointer to the data stream to decode.
 * \param[in] pl         Size of the data in buff.
 * \param  dsuser        Optional, not used here.
 *
 ********************************************************************************/
void sxm_cclogo_complete_au(byte *buff, int pl, ptr dsuser) {
    SXMBitBuff apkt;
    SXMBitBuff *pkt = &apkt;
    uint readValue;

    UNUSED_VAR(dsuser);

#ifdef SXM_DEBUG_PKT_METRICS
    // Update statistics
    cclogo_packets++;
    cclogo_bytes += (UINT32)pl;
#endif //#ifdef SXM_DEBUG_PKT_METRICS

    sxm_bitbuff_setup(pkt, buff, (UINT32)(pl - CRC_BYTELEN));
    /* get the PVN and validate the version number, if it is invalid then exit */
    NEXT(readValue, SXM_CCLOGO_PVN_SIZE);

    if  (readValue != SXM_CCLOGO_PVN) {
        ERROR_PKT("Version verification failed: %u != %u",
                  readValue, SXM_CCLOGO_PVN);
        return;
    }

    if  (sxm_crc32_check(buff, (UINT32)pl, &readValue) == 0) {
        WARN_PKT("CRC check failed. AU CRC: 0x%X", readValue);
        return;
    }

    /* get the carousel ID, 0, and 1 are high and low priority, 2 is Default Image
     * Association.
     */
    NEXT(readValue, SXM_CCLOGO_CARID_SIZE);
    DEBUG_PKT("CARID = %u", readValue);
    switch (readValue) {
        case SXM_CCLOGO_HI_PRIO_CARID:
        case SXM_CCLOGO_LO_PRIO_CARID:
        case SXM_CCLOGO_SVG_CARID:
            sxm_cclogo_handle_logo_file(pkt, readValue);
            break;
        case SXM_CCLOGO_ASSIGNMENT_CARID:
            sxm_cclogo_handle_assignment(pkt);
            break;
        case SXM_CCLOGO_DELETE_CARID:
            sxm_cclogo_handle_delete_file_list(pkt);
            break;
        default:
            ERROR_PKT("Unsupported CARID: %u", readValue);
            break;
    }
    SXM_CCLOGO_LOG_AU_PACKET(readValue, pl);
    return;
}

/*****************************************************************************//**
 *
 * \brief Starts internal protocol for the Channel/Category Logo service.
 * 
 * This function starts the Channel/Category Logo service. 
 *
 * \param[in] ims       Pointer to the service structure.
 *
 * \retval SXM_E_OK     Service stopped successfully.
 * \retval SXM_E_PIPE   Failed to open C file.
 * \retval SXM_E_NOMEM  Memory Allocation Failed.
 *
 ********************************************************************************/
INT32 sxm_cclogo_protocol_start(CCLogoService *ims) {
    INT32 rc = SXM_E_OK;

    do {
        INT32 verRC;
        SXM_WBMD_VER verList;
        service = ims;

        /* first read the version table from stored file */
        rc = sxm_cclogo_cfile_open();
        if (rc != SXM_E_OK) {
            break;
        }

        /* set up current receiver class */
        service->receiverClass = sxm_wbmd_get_receiver_class_control();

        /* get current table version numbers from version table, if available */
        verRC = sxm_wbmd_ver_extract(&verList);
        /* verify numbers agree with logo table version, otherwise make sure table not marked as current */
        if ((verRC == SXM_E_OK) && ISBITSET(verList.valid, WBMD_VER_LOGO_CH_VALID)) {
            verChannel = verList.logoChVer;
            if (service->pCycleTable->slot0.chTable.fValid == TRUE) {
                if (verChannel != service->pCycleTable->slot0.chTable.version) {
                    service->pCycleTable->slot0.chTable.fCurrent = FALSE;
                }
                else {
                    service->pCycleTable->slot0.chTable.fCurrent = TRUE;
                    service->pCycleTable->slot1.chTable.fCurrent = FALSE;
                }
            }
            if (service->pCycleTable->slot1.chTable.fValid == TRUE) {
                if (verChannel != service->pCycleTable->slot1.chTable.version) {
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
                verChannel = service->pCycleTable->slot0.chTable.version;
            }
            else if ((service->pCycleTable->slot1.chTable.fValid == TRUE) &&
                (service->pCycleTable->slot1.chTable.fCurrent == TRUE)) {
                verChannel = service->pCycleTable->slot1.chTable.version;
            }
            else {
                verChannel = SXM_CCLOGO_LAVER_INVAL;
            }
        }

        if ((verRC == SXM_E_OK) && ISBITSET(verList.valid, WBMD_VER_LOGO_CAT_VALID)) {
            verCategory = verList.logoCatVer;
            if (service->pCycleTable->slot0.catTable.fValid == TRUE) {
                if (verCategory != service->pCycleTable->slot0.catTable.version) {
                    service->pCycleTable->slot0.catTable.fCurrent = FALSE;
                }
                else {
                    service->pCycleTable->slot0.catTable.fCurrent = TRUE;
                    service->pCycleTable->slot1.catTable.fCurrent = FALSE;
                }
            }
            if (service->pCycleTable->slot1.catTable.fValid == TRUE) {
                if (verCategory != service->pCycleTable->slot1.catTable.version) {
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
                verCategory = service->pCycleTable->slot0.catTable.version;
            }
            else if ((service->pCycleTable->slot1.catTable.fValid == TRUE) &&
                (service->pCycleTable->slot1.catTable.fCurrent == TRUE)) {
                verCategory = service->pCycleTable->slot1.catTable.version;
            }
            else {
                verCategory = SXM_CCLOGO_LAVER_INVAL;
            }
        }

        if ((verRC == SXM_E_OK) && ISBITSET(verList.valid, WBMD_VER_LOGO_SUPER_CAT_VALID)) {
            verSuperCat = verList.logoSuperCatVer;
            if (service->pCycleTable->slot0.superCatTable.fValid == TRUE) {
                if (verSuperCat != service->pCycleTable->slot0.superCatTable.version) {
                    service->pCycleTable->slot0.superCatTable.fCurrent = FALSE;
                }
                else {
                    service->pCycleTable->slot0.superCatTable.fCurrent = TRUE;
                    service->pCycleTable->slot1.superCatTable.fCurrent = FALSE;
                }
            }
            if (service->pCycleTable->slot1.superCatTable.fValid == TRUE) {
                if (verSuperCat != service->pCycleTable->slot1.superCatTable.version) {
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
                verSuperCat = service->pCycleTable->slot0.superCatTable.version;
            }
            else if ((service->pCycleTable->slot1.superCatTable.fValid == TRUE) &&
                (service->pCycleTable->slot1.superCatTable.fCurrent == TRUE)) {
                verSuperCat = service->pCycleTable->slot1.superCatTable.version;
            }
            else {
                verSuperCat = SXM_CCLOGO_LAVER_INVAL;
            }
        }

    } while (0);

    return rc;
}

/*****************************************************************************//**
 *
 * \brief Stops internal protocol for the Channel/Category Logo service.
 * 
 * This function stops the Channel/Category Logo service. 
 *
 * \retval SXM_E_OK     Service stopped successfully.
 * \retval SXM_E_PIPE   Unable to commit C-File or error writing SXi data to file system.
 *
 ********************************************************************************/
INT32 sxm_cclogo_protocol_stop(CCLogoService *ims) {
    INT32 rc = SXM_E_OK;

    service = ims;

    /* cycle file */
    if (service->pCycle != NULL) {
        /* commit this database table */
        rc = sxm_cclogo_cfile_commit(NULL);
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
 * This function determines which  Channel/Category Logo service Assignment Table 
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
static ccLogoAssignmentData *sxm_logo_get_current_table(UINT8 type) {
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
            ERROR_PKT("Unsupported Logo Type: %d", (int)type);
            break;
    }
    return aTable;
}

/**********************************************************************//**
 *
 * \brief This function reports the current version of the selected Assignment Table.
 *
 * This function finds the current version number for the given type
 * of Assignment Table (SXM_CCLOGO_CHANNEL_TABLE, SXM_CCLOGO_SUPER_CATEGORY_TABLE,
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
INT32 sxm_cclogo_protocol_get_version(UINT8 type, uint *pVersion) {
    INT32 rc = SXM_E_OK;
    ccLogoAssignmentData *aTable = NULL;

    /* get pointer to the desired table */
    DATA_LOCK();
    aTable = sxm_logo_get_current_table(type);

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
 * This function sets all Assignment Tables (SXM_CCLOGO_CHANNEL_TABLE, 
 * SXM_CCLOGO_SUPER_CATEGORY_TABLE, SXM_CCLOGO_CATEGORY_TABLE) to Invalid. 
 * This returns the service to it's original default state, showing default
 * images only.
 *
 * \param  None.
 *
 * \retval SXM_E_OK     Reset complete.
 *
 ************************************************************************/
INT32 sxm_cclogo_protocol_reset_version(void) {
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
    SXM_CCLOGO_SAVE_TABLE();
    DATA_UNLOCK();

    return rc;
}

/*****************************************************************************//**
 *
 * \brief Search for and read the desired Default Logo image.
 * 
 * This function uses a brute force method to find the selected Default Logo.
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
 * \retval  SXM_E_OK        Image retrieved successfully.
 * \retval  SXM_E_NOENT     No image found.
 *
 ********************************************************************************/
static INT32 sxm_read_default(UINT8 type, UINT8 bckgnd, ccLogoImage *ret) {
    INT32 rc = SXM_E_NOENT;
    UINT16 ver;
    char uVal;
    char *fType;

    /* set up U value and file extension for recevier class */
    sxm_cclogo_set_up_for_rcvr_class(type, &uVal, &fType);

    /* search for version for given background */
    for (ver = 0U; ver < 256U; ++ver) {
        sxm_snprintf(&ret->img.desc.file[0], 
                     sizeof(ret->img.desc.file),
                     "L%c0000_T%c_V%03d.%s", 
                     uVal,
                     cclogoType[bckgnd], 
                     ver, fType);

        /* if this file already exists then no need to continue */
        rc = cclogo_image_init(ret, 'F');
        if (rc == SXM_E_OK) {
            break;
        }
    }
    /* if no image found for selected background then search for image with background of "both" */
    if (rc != SXM_E_OK) {
        for (ver = 0U; ver < 256U; ++ver) {
            sxm_snprintf(&ret->img.desc.file[0],
                         sizeof(ret->img.desc.file), 
                         "L%c0000_Tb_V%03d.%s", 
                         uVal, 
                         ver,fType);
            /* if this file already exists then no need to continue */
            rc = cclogo_image_init(ret, 'F');
            if (rc == SXM_E_OK) {
                break;
            }
        }
    }
    /* clean up the memory in case of error */
    if (rc != SXM_E_OK) {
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
static INT32 cclogo_image_init(ccLogoImage *ret, char type)
{
    INT32 rc;
    /* if this file already exists then no need to continue */
    rc = sxm_image_init(&ret->img, type,
                        SXM_CCLOGO_SERVICE_NAME,
                        NULL, SXM_IMAGE_UNKNOWN_SIZE);
    if (rc == SXM_E_OK) {
        if (ret->img.size > SXM_CCLOGO_MAX_IMAGE_SIZE) {
            rc = SXM_E_NOENT;
        }
    }
    return rc;
}

/*****************************************************************************//**
 *
 * \brief Search for and read the Fallback Logo image.
 * 
 * This function uses a brute force method to find the Fallback Logo.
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
 * \retval  SXM_E_OK        Image retrieved successfully.
 * \retval  SXM_E_NOENT     No image found.
 *
 ********************************************************************************/
static INT32 sxm_read_fallback(UINT8 bckgnd, ccLogoImage *ret) {
    INT32 rc = SXM_E_NOENT;
    UINT16 ver;

    /* search for version for given background */
    for (ver = 0; ver < 256; ver++) {
        sxm_snprintf(&ret->img.desc.file[0], sizeof(ret->img.desc.file),
                 "LF0000_T%c_V%03d.png", cclogoType[bckgnd], ver);
        /* if this file already exists then no need to continue */
        if (cclogo_image_init(ret, 'R') == SXM_E_OK) {
            ret->type = SXM_CCLOGO_FALLBACK;
            rc = SXM_E_OK;
            break;
        }
    }
    /* if no image found for selected background then search for image with background of "both" */
    if (rc != SXM_E_OK) {
        for (ver = 0; ver < 256; ver++) {
            sxm_snprintf(&ret->img.desc.file[0], sizeof(ret->img.desc.file),
                     "LF0000_Tb_V%03d.png", ver);
            /* if this file already exists then no need to continue */
            if (cclogo_image_init(ret, 'R') == SXM_E_OK) {
                ret->type = SXM_CCLOGO_FALLBACK;
                rc = SXM_E_OK;
                break;
            }
        }
    }
    if (rc != SXM_E_OK) {
        memset(&ret->img.desc, 0, sizeof(ret->img.desc));
        ret->img.size = 0U;
    }
    return rc;
}

/*****************************************************************************//**
 *
 * \brief Extract the desired Logo image.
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
INT32 sxm_logo_protocol_extract_image(logoTypes type, UINT16 id, UINT8 bckgnd, ccLogoImage *ret) {
    INT32 rc = SXM_E_OK;
    ccLogoAssignmentData *aTable;
    char uVal;
    char *fType;

    /* set up U value and file extension for recevier class */
    sxm_cclogo_set_up_for_rcvr_class(type, &uVal, &fType);

    ret->type = type;
    ret->img.format = sxm_cclogo_get_image_format(type);
    ret->id = id;
    ret->fallbackFlag = FALSE;

    DATA_LOCK();
    /* find current Assignment table, if defined */
    aTable = sxm_logo_get_current_table(type);

    do {
        /* if Assignment Table exists then try to find assigned image */
        if (aTable != NULL) {
            /* if ID is not a Default (0000) then try to read the selected image from memory */
            if (aTable->logoID[id] != SXM_CCLOGO_DEFAULT_ID) {
                sxm_snprintf(&ret->img.desc.file[0], 
                         sizeof(ret->img.desc.file),
                         "L%c%04d_T%c_V%03d.%s", 
                         uVal, 
                         aTable->logoID[id], 
                         cclogoType[bckgnd], 
                         aTable->logoVer[id],
                         fType);
                if (cclogo_image_init(ret, 'F') == SXM_E_OK) {
                    break;
                }
                /* image not found, try to find image marked as "both" */
                sxm_snprintf(&ret->img.desc.file[0],
                         sizeof(ret->img.desc.file), 
                         "L%c%04d_Tb_V%03d.%s", 
                         uVal, 
                         aTable->logoID[id], 
                         aTable->logoVer[id],
                         fType);
                if (cclogo_image_init(ret, 'F') == SXM_E_OK) {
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
        rc = sxm_read_default(type, bckgnd, ret);
        if (rc == SXM_E_OK) {
            ret->fallbackFlag = TRUE;
            break;
        }

        /* no image, if this is a channel extraction then use Fallback image */
        if (type == SXM_CCLOGO_CHANNEL_TABLE) {
            rc = sxm_read_fallback(bckgnd, ret);
            if (rc == SXM_E_OK) {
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
 * \brief Extract the desired Logo image based on ID and Version Number.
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
INT32 sxm_logo_protocol_extract_image_by_id(logoTypes type, UINT16 id, UINT8 bckgnd, UINT8 version, ccLogoImage *ret) {
    INT32 rc = SXM_E_OK;
    char uVal;
    char *fType;

    /* set up U value and file extension for recevier class */
    sxm_cclogo_set_up_for_rcvr_class(type, &uVal, &fType);

    ret->type = type;    
    ret->img.format = sxm_cclogo_get_image_format(type);
    ret->id = id;

    DATA_LOCK();

    do {
        sxm_snprintf(&ret->img.desc.file[0], 
                 sizeof(ret->img.desc.file),
                 "L%c%04d_T%c_V%03d.%s", 
                 uVal, 
                 id, 
                 cclogoType[bckgnd], 
                 version,
                 fType);

        if (type == SXM_CCLOGO_FALLBACK) {
            /* if this file already exists then no need to continue */
            if (cclogo_image_init(ret, 'R') == SXM_E_OK) {
                break;
            }
        }
        else {
            if (cclogo_image_init(ret, 'F') == SXM_E_OK) {
                break;
            }
            /* image not found, try to find image marked as "both" */
            sxm_snprintf(&ret->img.desc.file[0],
                     sizeof(ret->img.desc.file), 
                     "L%c%04d_Tb_V%03d.%s", 
                     uVal, 
                     id, 
                     version,
                     fType);
            if (cclogo_image_init(ret, 'F') == SXM_E_OK) {
                break;
            }
        }
        /* no valid image of any kind found then return error */
        rc = SXM_E_NOENT;
    } while (0);
    DATA_UNLOCK();

    if (rc != SXM_E_OK) {
        memset(ret, 0, sizeof(*ret));
    }

    return rc;
}

/*****************************************************************************//**
 *
 * \brief Gets image format based on image type.
 * 
 * \param[in] type      The Logo type:  SXM_CCLOGO_CHANNEL_TABLE, 
 *                                      SXM_CCLOGO_SUPER_CATEGORY_TABLE,
 *                                      SXM_CCLOGO_CATEGORY_TABLE,
 *                                      SXM_CCLOGO_FALLBACK
 *
 * \retval  image format
 *
 ********************************************************************************/
static SXMImageFormat sxm_cclogo_get_image_format(logoTypes type) {
    SXMImageFormat format = SXM_IMAGE_PNG;

    if (IS_RECEIVER_CLASS_B() && 
        ((type == SXM_CCLOGO_CATEGORY_TABLE) || (type == SXM_CCLOGO_SUPER_CATEGORY_TABLE))) {
        format = SXM_IMAGE_SVG;
    }

    return format;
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
void sxm_cclogo_protocol_extract_assignment(ccLogoAssignmentTable *ret) {
    ccLogoAssignmentData *aTable = NULL;

    DATA_LOCK();
    /* first, read and copy the current Channel Table */
    aTable = sxm_logo_get_current_table(SXM_CCLOGO_CHANNEL_TABLE);
    if (aTable == NULL) {
        memset(&ret->chTable, 0, sizeof(ccLogoAssignmentData));
    }
    else {
        ret->chTable = *aTable;
    }

    DEBUG_PKT("Channels Table Count: %u, version: %u",
        ret->chTable.acnt, ret->chTable.version);

    /* next, read and copy the current Super Category Table */
    aTable = sxm_logo_get_current_table(SXM_CCLOGO_SUPER_CATEGORY_TABLE);
    if (aTable == NULL) {
        memset(&ret->superCatTable, 0, sizeof(ccLogoAssignmentData));
    }
    else {
        ret->superCatTable = *aTable;
    }

    DEBUG_PKT("SuperCategories Table Count: %u, version: %u",
        ret->superCatTable.acnt, ret->superCatTable.version);

    /* last, read and copy the current Category Table */
    aTable = sxm_logo_get_current_table(SXM_CCLOGO_CATEGORY_TABLE);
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
 * \brief Internal cclogo cfile open.
 * 
 * \retval SXM_E_OK     Startup complete.
 * \retval SXM_E_PIPE   Failed to open file.
 * \retval SXM_E_NOMEM  Memory Allocation Failed.
 *
 ********************************************************************************/
static INT32 sxm_cclogo_cfile_open(void) {
    INT32 rc = SXM_E_OK;
    SXMCFileValidationResult validationResult = SXM_CFILE_INVALID;

    service->pCycle = sxm_cfile_open_validated(SXM_CCLOGO_SERVICE_NAME,
                            SXM_CCLOGO_CYCLE_FILE_NAME, sizeof(ccLogoCycleData),
                            (ptr*)&service->pCycleData, SXM_CCLOGO_SERVICE_NAME,
                            SXM_CCLOGO_CFILE_SCHEMA_VERSION, &validationResult, &rc);
    if (NULL != service->pCycle) {
        /* Check validation result */
        if (SXM_CFILE_PARTIALY_VALID == validationResult) {
            /* Check TABLE section */
            if (sxm_cfile_check(&service->pCycleData->sFileRoot,
                                CCLOGO_SECTION_TAB_OFFSET, FALSE) == 0) {
                rc = sxm_cfile_clear_section(&service->pCycleData->sFileRoot,
                                             CCLOGO_SECTION_TAB_OFFSET);
                if (SXM_E_OK == rc) {
                    WARN_PKT("Cleared CFile section[%u]:TABLE",
                             CCLOGO_SECTION_TAB_OFFSET);
                }
                else {
                    ERROR_PKT("Failed to clear CFile section[%u]:TABLE",
                              CCLOGO_SECTION_TAB_OFFSET);
                }
            }

            /* Check DELETE section */
            if ((SXM_E_OK == rc) &&
                (sxm_cfile_check(&service->pCycleData->sFileRoot,
                                 CCLOGO_SECTION_DEL_OFFSET, FALSE) == 0)) {

                rc = sxm_cfile_clear_section(&service->pCycleData->sFileRoot,
                                             CCLOGO_SECTION_DEL_OFFSET);
                if (SXM_E_OK == rc) {
                    WARN_PKT("Cleared CFile section[%u]:DELETE",
                             CCLOGO_SECTION_DEL_OFFSET);
                }
                else {
                    ERROR_PKT("Failed to clear CFile section[%u]:DELETE",
                              CCLOGO_SECTION_DEL_OFFSET);
                }
            }
        }
        else if (SXM_CFILE_FULLY_VALID != validationResult) {
            /* Set the error here to reset the whole file below */
            rc = SXM_E_CORRUPT;
        }

        while (SXM_E_OK != rc) {
            /* Need to reset the whole file */

            memset(service->pCycleData, 0, sizeof(ccLogoCycleData));
            sxm_cfile_set_format(&service->pCycleData->sFileRoot,
                                 SXM_CCLOGO_SERVICE_NAME,
                                 SXM_CCLOGO_CFILE_SCHEMA_VERSION);

            /* Add TABLE definition section */
            rc = sxm_cfile_add_section(&service->pCycleData->sFileRoot,
                        CCLOGO_SECTION_TAB_OFFSET,
                        CSIZE(ccLogoTableVersion, CCLOGO_TABLE_DEF_NUM));
            if (SXM_E_OK != rc) {
                ERROR_PKT("Failed to add CFile section[%u]:TABLE (%s)",
                    CCLOGO_SECTION_TAB_OFFSET, sxm_sdk_format_result(rc));
                    break;
            }

            /* Add DELETE definition section */
            rc = sxm_cfile_add_section(&service->pCycleData->sFileRoot,
                        CCLOGO_SECTION_DEL_OFFSET,
                        CSIZE(ccLogoTableDelete, CCLOGO_TABLE_DEL_NUM));
            if (SXM_E_OK != rc) {
                ERROR_PKT("Failed to add CFile section[%u]:DELETE (%s)",
                    CCLOGO_SECTION_DEL_OFFSET, sxm_sdk_format_result(rc));
                break;
            }

            /* re-intialize the table parameters */
            sxm_cclogo_def_tab_param_init();

            if (SXM_CFILE_NOT_INITIALIZED == validationResult) {
                DEBUG_PKT("Created CFile");
            }
            else {
                WARN_PKT("Reset CFile");
            }
        }

        if (SXM_E_OK == rc) {
            /* Initialize the definition table parameter */
            sxm_cclogo_def_tab_param_init();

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
            sxm_cclogo_tab_instance_init();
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
static void sxm_cclogo_def_tab_param_init(void) {

    /* Initialize the ch table parameter */
    ccLogoTabState = SXM_CCLOGO_TABLE_STATE_NOT_AVAIL;
    ccLogoTabVer = (UINT16)-1;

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
static void sxm_cclogo_tab_instance_init(void) {

    /* assignment table */
    service->pCycleTable = (ccLogoTableVersion *)sxm_cfile_base_section(&service->pCycleData->sFileRoot, CCLOGO_SECTION_TAB_OFFSET);
    service->pCycleDel = (ccLogoTableDelete *)sxm_cfile_base_section(&service->pCycleData->sFileRoot, CCLOGO_SECTION_DEL_OFFSET);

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
int sxm_cclogo_cfile_commit(SXMIOStat *pStat)
{
    INT32 rc = SXM_E_OK, num;
    UINT32 sections_update = service->ccLogoCycleSectionUpdate;
    SXMIOStat ioStat = { 0U };
    if (pStat == NULL) {
        pStat = &ioStat;
    }

    /********************************/
    /* SAVING Assignment TABLE      */
    /********************************/
    /* does the table need saving ? */
    if (ISBITSET(service->ccLogoCycleSectionUpdate, CCLOGO_SECTION_TAB_OFFSET)) {
        /* table need updating */
        num = sxm_cfile_secure(service->pCycle,&service->pCycleData->sFileRoot, CCLOGO_SECTION_TAB_OFFSET, pStat);
        if (num <= 0) {
            ERROR_PKT("Unable to store C-File section.");
            BITCLR(service->ccLogoCycleSectionUpdate, CCLOGO_SECTION_TAB_OFFSET);
        }
    }

    /********************************/
    /* SAVING Delete Structure      */
    /********************************/
    /* does the table need saving ? */
    if (ISBITSET(service->ccLogoCycleSectionUpdate, CCLOGO_SECTION_DEL_OFFSET)) {
        /* table need updating */
        num = sxm_cfile_secure(service->pCycle,&service->pCycleData->sFileRoot, CCLOGO_SECTION_DEL_OFFSET, pStat);
        if (num <= 0) {
            ERROR_PKT("Unable to store C-File section.");
            BITCLR(service->ccLogoCycleSectionUpdate, CCLOGO_SECTION_DEL_OFFSET);
        }
    }

    /***********************************/
    /* SAVING ROOT                     */
    /***********************************/
    /* safety check on the section total counts before saving root */
    if (service->ccLogoCycleSectionUpdate != 0) {
        ccLogoTabVer = (UINT16)(ccLogoTabVer + 1);
        num = sxm_cfile_commit(service->pCycle, &service->pCycleData->sFileRoot, pStat);

        if (num <= 0)
        {
            rc = SXM_E_PIPE;
        }
    }

    if (sections_update != service->ccLogoCycleSectionUpdate) {
        rc = SXM_E_PIPE;
    }

    service->ccLogoCycleSectionUpdate ^= sections_update;

    return rc;
}

/*******************************************************************************
* This is the Service Message handler.
* This function runs once the message has come to via the service's monitor
* queue. Possible messages include:
*
* #CCLOGO_VERSION_UPDATE - this indicates an Assignment Table version
* update has taken place. The WBMD Version service will notify the logo
* service of the update. A message will then be passed to this thread to
* update the version number(s) without blocking the WBMD thread.
*
* \param[in] msgType message type
* \param[in] msgSize message size
* \param[in] pData   Pointer to message data.
*
********************************************************************************/
void sxm_cclogo_msg_handler(uint msgType, uint msgSize, void *pData) {
    UNUSED_VAR(msgSize);
    
    if (msgType == CCLOGO_VERSION_UPDATE) {
        SXM_WBMD_VER *pVer = (SXM_WBMD_VER *)pData;
        sxm_cclogo_cb_channel_version_update(&pVer->logoChVer);
        sxm_cclogo_cb_category_version_update(&pVer->logoCatVer);
        sxm_cclogo_cb_super_category_version_update(&pVer->logoSuperCatVer);
    }
    else {
        DEBUG_API("Unknown message %u", msgType);
    }
    return;
}

#endif
