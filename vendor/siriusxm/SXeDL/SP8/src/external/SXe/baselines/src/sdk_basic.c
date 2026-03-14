/******************************************************************************/
/*                Copyright (c) Sirius XM Satellite Radio, Inc.               */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Satellite Radio, Inc.      */
/******************************************************************************/
/***************************************************************************//**
* \file sxm_basic.c
* \author Alexander Pylchagin
* \date 11/28/2017
* \brief Sdkfiles Basic Code
*******************************************************************************/

#define DEBUG_TAG "sdkf_basic"

#include "sdkfiles.h"

/** Defuult sdkfiles debug level */
static int gSxeSdkFilesDebugLevel = SXM_DEBUG_ALL_TYPES_BITMASK |
                                    SXM_DEBUG_AREA_BIT(SXM_DBG_AREA_SDK);

/** \name Compiler vs Code compatibility on data types level
* @{
*/
TYPE_SIZE_STATIC_ASSERT(char,       1U);
TYPE_SIZE_STATIC_ASSERT(byte,       1U);
TYPE_SIZE_STATIC_ASSERT(ushort,     2U);
TYPE_SIZE_STATIC_ASSERT(short,      2U);
TYPE_SIZE_STATIC_ASSERT(fix,        4U);
TYPE_SIZE_STATIC_ASSERT(int,        4U);
TYPE_SIZE_STATIC_ASSERT(uint,       4U);
TYPE_SIZE_STATIC_ASSERT(CUINT8,     1U);
TYPE_SIZE_STATIC_ASSERT(UINT8,      1U);
TYPE_SIZE_STATIC_ASSERT(INT8,       1U);
TYPE_SIZE_STATIC_ASSERT(UINT16,     2U);
TYPE_SIZE_STATIC_ASSERT(INT16,      2U);
TYPE_SIZE_STATIC_ASSERT(CUINT16,    2U);
TYPE_SIZE_STATIC_ASSERT(UINT32,     4U);
TYPE_SIZE_STATIC_ASSERT(INT32,      4U);
TYPE_SIZE_STATIC_ASSERT(SXM_UINT64, 8U);
TYPE_SIZE_STATIC_ASSERT(SXM_INT64,  8U);

/** For 32-bit int value the structure has to have 8 bytes size
 * in order to fulfill SXe needs
 * \note There are some systems which has int in 64-bit in 64-bit build
 *       configuration. In this case the check shall fail. Please, contact
 *       to SXe development team if needed.
 */
typedef struct sdkfiles_alignment_check_struct {
    UINT8 one_byte;
    UINT32 four_bytes;
} SDKFILES_ALIGNMENT_CHECK_STRUCT;
TYPE_SIZE_STATIC_ASSERT(SDKFILES_ALIGNMENT_CHECK_STRUCT, 8U);
/** @} */

/** Application instance */
static SdkfilesAppInstance gSdkfilesApp = {
    /* times = */ {
        /*start =*/ {0, 0UL},
        /*end =*/ {0, 0UL},
    },
    /* params = */ {
        /* is_silent = */ FALSE,
        /* img_check = */ FALSE,
        /* warn_as_error = */ FALSE,
        /* jobs =      */ 0U
    }
#if SDKFILES_USE_THREAD_POOL
    /* tpool = */, NULL
#endif
};

/** Defines the lookup table */
static const SdkfilesInterface gLookupTable[] = {
    SDKFILES_DECL("all",            SXM_ALL,                NULL,                   &all_build,             NULL,                           NULL,                   "",             ' '),
#if SXM_USE_APOGEE_FULL
    SDKFILES_DECL("apogee_ptrn",    SXM_TRAFFIC_PATTERN,    &apogee_patterns_ver,   &apogee_patterns_build, &apogee_patterns_check_tfile,   NULL,                   "patternsdb",   'W'),
#endif
#if SXM_USE_APOGEE
    SDKFILES_DECL("apogee_sramp",   SXM_TRAFFIC_SXMRAMP,    &apogee_sxmramp_ver,    &apogee_sxmramp_build,  &apogee_sxmramp_check_tfile,    NULL,                   "rampsdb",      'W'),
    SDKFILES_DECL("apogee",         SXM_TRAFFIC,            &locations_ver,         &locations_build,       &locations_check_tfile,         NULL,                   "locations",    'R'),
#endif
#if SXM_USE_BCATIMAGE
    SDKFILES_DECL("bcatimage",      SXM_BCATIMAGE,          &bcatimage_ver,         &bcatimage_build,       &bcatimage_check_tfile,         NULL,                   "bcatimagedb",  'W'),
#endif
#if SXM_USE_CANFUEL
    SDKFILES_DECL("canfuel",        SXM_CANFUEL,            &fuel_ver,              &canfuel_build,         &canfuel_check_tfile,           &canfuel_check_cfile,   "canfueldb",    'W'),
#endif
#if SXM_USE_CCLOGO
    SDKFILES_DECL("cclogo",         SXM_CCLOGO,             NULL,                   &cclogo_build,          NULL,                           &cclogo_check_cfile,    "cclogo",       ' '),
#endif
#if SXM_USE_HQCCLOGO
    SDKFILES_DECL("hqcclogo",       SXM_HQCCLOGO,           NULL,                   &hqcclogo_build,        NULL,                           &hqcclogo_check_cfile,   "hqcclogo",    ' '),
#endif
#if SXM_USE_EPG
    SDKFILES_DECL("epg",            SXM_EPG,                NULL,                   NULL,                   NULL,                           &epg_check_cfile,       "",             ' '),
#endif
#if SXM_USE_EV    
    SDKFILES_DECL("ev",             SXM_EV,                 &ev_ver,                &ev_build,              &ev_check_tfile,                &ev_check_cfile,        "evdb",         'W'),
#endif
#if SXM_USE_FUEL
    SDKFILES_DECL("fuel",           SXM_FUEL,               &fuel_ver,              &fuel_build,            &fuel_check_tfile,              &fuel_check_cfile,      "fueldb",       'W'),
#endif
#if SXM_USE_GMD
    SDKFILES_DECL("gmd",            SXM_GMD,                NULL,                   &gmd_build_tfile,       &gmd_check_tfile,               &gmd_check_cfile,       "metadata",     'R'),
#endif
#if SXM_USE_IGS
    SDKFILES_DECL("igs",            SXM_IGS,                NULL,                   &igs_build,             &igs_check_tfile,               &igs_check_cfile,       "igs",          'R'),
#endif
#if SXM_USE_IVSM
    SDKFILES_DECL("ivsm",           SXM_IVSM,               NULL,                   NULL,                   NULL,                           &ivsm_check_cfile,      "",             ' '),
#endif
#if SXM_USE_MOVIES
    SDKFILES_DECL("movies",         SXM_MOVIES,             &movies_ver,            &movies_build,          &movies_check_tfile,            &movies_check_cfile,    "moviesdb",     'W'),
#endif
#if SXM_USE_PARKING
    SDKFILES_DECL("parking",        SXM_PARKING,            &parking_ver,           &parking_build,         &parking_check_tfile,           &parking_check_cfile,   "parkingdb",    'W'),
#endif
#if SXM_USE_PHONETICS
    SDKFILES_DECL("phn",            SXM_PHONETICS,          NULL,                   &phn_build,             &phn_check_tfile,               &phn_check_cfile,       "phn",          'W'),
#endif
#if SXM_USE_HQPIX
    SDKFILES_DECL("hqpix",          SXM_HQPIX,              &sxmpix_ver,            &sxmpix_build,          &sxmpix_check_tfile,            NULL,                   "hqpix",        'W'),
#elif SXM_USE_PIX
    SDKFILES_DECL("pix",            SXM_PIX,                &sxmpix_ver,            &sxmpix_build,          &sxmpix_check_tfile,            NULL,                   "pix",          'W'),
#endif
#if SXM_USE_SAFETY
    SDKFILES_DECL("safety",         SXM_SAFETY,             NULL,                   &safety_build,          &safety_check_tfile,            NULL,                   "safetydb",     'W'),
#endif
#if SXM_USE_SPORTS
    SDKFILES_DECL("sports",         SXM_SPORTS,             NULL,                   NULL,                   NULL,                           &sports_check_cfile,    "",             ' '),
#endif
#if SXM_USE_SPORTSLOGO
    SDKFILES_DECL("sportslogo",     SXM_SPORTSLOGO,         &sportslogo_ver,        &sportslogo_build,      &sportslogo_check_tfile,        NULL,                   "sportslogodb", 'W'),
#endif
#if SXM_USE_HQ_SPORTSLOGO
    SDKFILES_DECL("hqsportslogo",   SXM_HQSPORTSLOGO,       &hqsportslogo_ver,      &hqsportslogo_build,    &hqsportslogo_check_tfile,      NULL,                   "hqsportslogodb", 'W'),
#endif
    SDKFILES_DECL("states",         SXM_STATES,             NULL,                   &states_build,          &states_check_tfile,            NULL,                   "states",       'R'),
#if SXM_USE_STOCKS
    SDKFILES_DECL("stocks",         SXM_STOCKS,             NULL,                   &stocks_build,          &stocks_check_tfile,            NULL,                   "stocksdb",     'W'),
#endif
#if !SXM_USE_GEN8
    SDKFILES_DECL("sxi",            SXM_SXI,                NULL,                   &sxi_build_tfile,       &sxi_check_tfile,               &sxi_check_cfile,       "metadata",     'R'),
#endif
#if SXM_USE_WBMD
    SDKFILES_DECL("wbmdcat",        SXM_WBMDCAT,            NULL,                   NULL,                   NULL,                           &wbmd_check_cfile_cat,  "",             ' '),
    SDKFILES_DECL("wbmdch",         SXM_WBMDCH,             NULL,                   NULL,                   NULL,                           &wbmd_check_cfile_ch,   "",             ' '),
    SDKFILES_DECL("wbmdcut",        SXM_WBMDCUT,            NULL,                   NULL,                   NULL,                           &wbmd_check_cfile_cut,  "",             ' '),
    SDKFILES_DECL("wbmdevt",        SXM_WBMDEVT,            NULL,                   NULL,                   NULL,                           &wbmd_check_cfile_evt,  "",             ' '),
    SDKFILES_DECL("wbmdpg",         SXM_WBMDPG,             NULL,                   NULL,                   NULL,                           &wbmd_check_cfile_pg,   "",             ' '),
    SDKFILES_DECL("wbmdseg",        SXM_WBMDSEG,            NULL,                   NULL,                   NULL,                           &wbmd_check_cfile_seg,  "",             ' '),
    SDKFILES_DECL("wbmdver",        SXM_WBMDVER,            NULL,                   NULL,                   NULL,                           &wbmd_check_cfile_ver,  "",             ' '),
#endif
#if SXM_USE_WXALERTS
    SDKFILES_DECL("wxalerts",       SXM_WXALERTS,           NULL,                   &wxalerts_build,        &wxalerts_check_tfile,          NULL,                   "wxalertsdb",   'W'),
#endif
#if SXM_USE_FISHMAP
    SDKFILES_DECL("fishmap",        SXM_FISHMAP,            NULL,                   NULL,                   NULL,                           &fishmap_check_cfile,   "",             ' '),
#endif
#if SXM_USE_WXAGW
    SDKFILES_DECL("wxagw",          SXM_WXAGW,              NULL,                   NULL,                   NULL,                           &wxagw_check_cfile,     "",             ' '),
#endif
#if SXM_USE_WXMA
    SDKFILES_DECL("wxma",           SXM_WXMA,               NULL,                   NULL,                   NULL,                           &wxma_check_cfile,      "",             ' '),
#endif
#if SXM_USE_WXTAB
    SDKFILES_DECL("wxtab",          SXM_WXTAB,              &wxtab_ver,             &wxtab_build,           &wxtab_check_tfile,             &wxtab_check_cfile,     "wxtabdb",      'W')
#endif
};

SdkfilesAppInstance* sdkfiles_instance(void) {
    return &gSdkfilesApp;
}

const SdkfilesAppParams* sdkfiles_params(void) {
    return &gSdkfilesApp.params;
}

void sdkfiles_init(void) {
#ifdef SDKFILES_STANDALONE_BUILD
    sxm_crc16_initialize();
    sxm_crc32_initialize();
    sxm_clock_gettime(SXM_PAL_CLOCK_MONO, &gSdkfilesApp.times.start);
#endif
    /* Silent mode. Keep WARNING and PLOG output only */
    if (gSdkfilesApp.params.is_silent == TRUE) {
        sxm_sdkfiles_set_debug(SXM_DEBUG_AREA_BIT(SXM_DBG_AREA_SDK) |
                               SXM_DEBUG_TYPE_BIT(SXM_DBG_TYPE_WARN) |
                               SXM_DEBUG_TYPE_BIT(SXM_DBG_TYPE_PLOG));
    }
#if SDKFILES_USE_THREAD_POOL
    /* Use the tpool only of the amount of simultaneous jobs
     * are set more that one
     */
    if (sdkfiles_params()->jobs > 1U) {
        gSdkfilesApp.tpool = NULL;
        if (sxm_tpool_init(&gSdkfilesApp.tpool, "sdkfiles", sdkfiles_params()->jobs) != SXM_TP_OK) {
            WARN_SDK("Failed to get create thread pool");
        }
    }
#endif
    return;
}

void sdkfiles_uninit(void) {
#if SDKFILES_USE_THREAD_POOL
    if (gSdkfilesApp.tpool != NULL) {
        /* If tpool exists wait for all jobs to complete */
        (void)sxm_tpool_wait(gSdkfilesApp.tpool, NULL);
        (void)sxm_tpool_destroy(gSdkfilesApp.tpool);
        gSdkfilesApp.tpool = NULL;
    }
#endif
#ifdef SDKFILES_STANDALONE_BUILD
    sxm_clock_gettime(SXM_PAL_CLOCK_MONO, &gSdkfilesApp.times.end);
    {
        const SXMTime_t diff = sxm_time_get_absolute_time_diff(&gSdkfilesApp.times.end, &gSdkfilesApp.times.start);
        sxm_printf("Operation done in %u.%03u second(s)\n",
            (unsigned int)(diff / SXM_MILLISEC_PER_SEC), (unsigned int)(diff % SXM_MILLISEC_PER_SEC));
    }
    {
        SXMPALCtlParam param;
        memset(&param, 0, sizeof(param));
        if (sxm_pal_control(SXM_PAL_CMD_MEM_STAT, &param) == SXM_EPAL_OK) {
            DEBUG_SDK("Memory statistics:\n"
                    "  Total: %u byte(s) in %u block(s)\n"
                    "    Max: %u byte(s) in %u block(s)",
                    param.memStat.totalSize, param.memStat.totalBlocks,
                    param.memStat.maxSize, param.memStat.maxBlocks);
        }
    }
#endif
    return;
}

void sdkfiles_query_intf_lookup(SdkfilesInterfaceLookupFunc fLookup, void* pArg) {
    const SdkfilesInterface *pIntfItr;
    const SdkfilesInterface * const pIntfEnd = &gLookupTable[ARRAY_SIZE(gLookupTable)];
    for (pIntfItr = &gLookupTable[0]; pIntfItr < pIntfEnd; ++pIntfItr) {
        if (fLookup(pIntfItr, pArg) == FALSE) {
            break;
        }
    }
    return;
}

const SdkfilesInterface * sdkfiles_query_intf_by_name(const char *pFeature) {
    const SdkfilesInterface * pIntf = NULL, *pIntfItr;
    const SdkfilesInterface * const pIntfEnd = &gLookupTable[ARRAY_SIZE(gLookupTable)];
    for (pIntfItr = &gLookupTable[0]; pIntfItr < pIntfEnd; ++pIntfItr) {
        if (strcmp(pFeature, pIntfItr->moduleName) == 0) {
            pIntf = pIntfItr;
            break;
        }
    }
    return pIntf;
}

const SdkfilesInterface * sdkfiles_query_intf_by_type(SXMSdkfilesServiceType type) {
    const SdkfilesInterface * pIntf = NULL, *pIntfItr;
    const SdkfilesInterface * const pIntfEnd = &gLookupTable[ARRAY_SIZE(gLookupTable)];
    for (pIntfItr = &gLookupTable[0]; pIntfItr < pIntfEnd; ++pIntfItr) {
        if (type == pIntfItr->serviceType) {
            pIntf = pIntfItr;
            break;
        }
    }
    return pIntf;
}

int sdkfiles_create_buffer_psv_parser(const SXMFilesInputRecord *pFileRecord,
    char separator, uint lineSizeMax,
    SxmCsvParser **ppRet)
{
    int rc;
    void *pData;
    size_t dataSize;

    rc = sxm_files_input_alloc_and_read(pFileRecord, &pData, &dataSize);
    if (SXM_E_OK != rc) {
        WARN_SDK("Input file read failed");
    }
    else {
        rc = sxm_csv_buffer_new(pData, dataSize,
            lineSizeMax,
            SXM_CSV_OPTION_DATA_OWNER,
            separator, ppRet);
        if (SXM_E_OK != rc) {
            WARN_SDK("CSV parser creation failed");
            sxe_free(pData);
        }
    }

    return rc;
}

extern void sdkfiles_input_file_callback(const char *pFileInput, BOOL isArchive, void *pUserData) {
    SdkfilesInputFilesCallbackArg *psArg = (SdkfilesInputFilesCallbackArg *)pUserData;
    if (psArg->tfileVersion != NULL) {
        psArg->tfileVersion(pFileInput, isArchive, psArg->pVersion);
    }
    return;
}

int sdkfiles_build_tfile(const SdkfilesInterface *pIntf,
                         SXMSdkfilesServicesFilter tFilters,
                         SXMMakePathCallback_t makePath,
                         const char *pBuildInput,
#ifdef SDKFILES_STANDALONE_BUILD
                         const char *pBuildOutput,
#endif
                         const char *pBaseDir, int version)
{
    int rc;
#ifdef SDKFILES_STANDALONE_BUILD
    DEBUG_SDK("Building %s: '%s' into '%s'", pIntf->moduleName, pBuildInput, pBuildOutput);
#else
    DEBUG_SDK("Building %s: '%s'", pIntf->moduleName, pBuildInput);
#endif

    if (NULL == pIntf->tfileBuildFunc) {
        WARN_SDK("No build method specified");
        rc = SXM_E_INVAL;
    }
    else {
        /* Allocate and init files input object */
        SXMFilesInput *pFilesInput = NULL;
        SdkfilesInputFilesCallbackArg sArg;

        memset(&sArg, 0, sizeof(sArg));
        if (-1 == version)
        {
            sArg.tfileVersion = pIntf->tfileVersion;
            sArg.pVersion = &version;
        }
        sArg.tFilters = SXM_SDKFILES_SERVICES_FILTER_NONE;
#ifdef SDKFILES_STANDALONE_BUILD
        sArg.pBuildOutput = pBuildOutput;
#endif
        sArg.tFilters = tFilters;

        rc = sxm_files_input_create(SXM_SDKFILES_INPUTS_DELIMITER, pBaseDir, pBuildInput,
                                    &sdkfiles_input_file_callback, &sArg, &pFilesInput);
        if (SXM_E_OK != rc) {
            WARN_SDK("Failed to process files input (%s)", sxm_sdk_format_result(rc));
        }
        else {
            /* Call appropriate builder */
            rc = pIntf->tfileBuildFunc(pFilesInput, makePath, version);

            /* Cleanup */
            sxm_files_input_destroy(pFilesInput);
        }
    }

    if (SXM_E_OK != rc) {
        WARN_SDK("DB Creation error (%s)", sxm_sdk_format_result(rc));
    }
    return rc;
}

const char *sdkfiles_get_file_name_pointer(const char *pFilePath) {

    const char *pFileName = strrchr(pFilePath, '/');

    if (NULL == pFileName) {
        pFileName = strrchr(pFilePath, '\\');
    }

    if (NULL != pFileName) {
        ++pFileName;
    }
    else {
        pFileName = pFilePath;
    }

    return pFileName;
}

void salign(SXMTFileStream *stream, size_t size) {
    sxm_tstream_alignup(stream, size);
    return;
}

void sputb(SXMTFileStream *stream, const void *b, size_t s) {
    sxm_tstream_putb(stream, b, s);
    return;
}

void sputs(SXMTFileStream *stream, const char *s) {
    sxm_tstream_puts(stream, s);
    return;
}

void sput4(SXMTFileStream *stream, int i) {
    sxm_tstream_put(stream, i);
    return;
}

void sput2(SXMTFileStream *stream, short i) {
    sxm_tstream_put(stream, i);
    return;
}

void sput1(SXMTFileStream *stream, unsigned char i) {
    sxm_tstream_put(stream, i);
    return;
}

void sxm_sdkfiles_set_debug(int debugLevel)
{
    gSxeSdkFilesDebugLevel = debugLevel;
}

int sxm_sdkfiles_debug_level(void) {
    return gSxeSdkFilesDebugLevel;
}
