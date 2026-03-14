/************************************************************************
*                                                                      *
*            Build and Analise the locations database                  *
*            ========================================                  *
*                                                                      *
*                                 Copyright 2013 Sirius XM Radio, Inc. *
*                                                 All Rights Reserved. *
*               Licensed Materials - Property of Sirius XM Radio, Inc. *
*                                                                      *
*    Process the ALL meta-resource generation target                   *
*                                                                      *
************************************************************************/

#define DEBUG_TAG "sdkf_all"

#include "sdkfiles.h"
#if SDKFILES_USE_THREAD_POOL
#   include "sxm_pal.h"
#endif

enum {
    ALL_PSV_LINE_SIZE_MAX = 2048
};

#if SDKFILES_USE_THREAD_POOL
typedef struct _sdk_all_build_generator_job {
    struct _sdk_all_build_generator *pGen;
    const SdkfilesInterface *pIntf;
    const char *pPsvInput;
    const char *pPsvBaseDir;
    int version;
} SdkAllBuildGeneratorJob_t, *SdkAllBuildGeneratorJobPtr_t;
#endif

/** Defines the builder structure for the ALL type input */
typedef struct _sdk_all_build_generator {
    /** Make path callback */
    SXMMakePathCallback_t makePath;
    /** Keeps referent to the user data */
    const SdkfilesInputFilesCallbackArg *psUserData;
    /** \name CSV helpers
     * @{
     */
    SxmCsvParser *pPsv; /** The instance of CSV */
    int idxFormat;
    int idxInput;
    int idxBaseDir;
    int idxVersion;
    /** @} */
#if SDKFILES_USE_THREAD_POOL
    SXMMutex_t mtx; //! Internal protection
    SXMResultCode overallRc; //!< Overall result code for the MT execution
    SXMThreadPool_t pool; //!< Quick reference to the thread pool
    SXMThreadPoolBin_t pool_bin; //!< Dedicated bin for ALL generators
    SXMSdkfilesServicesFilter mask; //!< The mask of enqueued jobs by formats
#endif
} SdkAllBuildGenerator;

static int all_build_service(SdkAllBuildGenerator *pGen,
                             const SdkfilesInterface *pIntf,
                             const char *pPsvInput,
                             const char *pPsvBaseDir,
                             int version)
{
    int rc;
#ifndef SDKFILES_STANDALONE_BUILD
    char baseDir[SXE_FILE_PATH_MAX_SIZE];
#endif
    DEBUG_SDK(">>> Building for %s", pIntf->moduleName);
#ifndef SDKFILES_STANDALONE_BUILD
    if ((pGen->psUserData->pBaseDir != NULL) && (pPsvBaseDir[0] != '\0')) {
        sxm_snprintf(&baseDir[0], sizeof(baseDir), "%s/%s", pGen->psUserData->pBaseDir, pPsvBaseDir);
        pPsvBaseDir = &baseDir[0];
    }
    else if (pGen->psUserData->pBaseDir != NULL) {
        pPsvBaseDir = pGen->psUserData->pBaseDir;
    }
#endif
    /* do the build */
    rc = sdkfiles_build_tfile(pIntf, SXM_SDKFILES_SERVICES_FILTER_NONE,
        pGen->makePath, pPsvInput,
#ifdef SDKFILES_STANDALONE_BUILD
        pGen->psUserData->pBuildOutput,
#endif
        pPsvBaseDir, version);
    DEBUG_SDK(">>> Build for %s is completed with %s", pIntf->moduleName, sxm_sdk_format_result(rc));
    return rc;
}

#if SDKFILES_USE_THREAD_POOL
/** Defines the single job executer */
static SXMThreadPoolCode_t all_build_service_job(SXMThreadPoolFuncAction_t role, void *arg) {
    SdkAllBuildGeneratorJobPtr_t job = (SdkAllBuildGeneratorJobPtr_t)arg;
    if (role == SXM_TP_ACTION_EXECUTE) {
        const SXMResultCode rc = all_build_service(job->pGen, job->pIntf, job->pPsvInput,
                                                   job->pPsvBaseDir, job->version);
        if (rc != SXM_E_OK) {
            if (sxm_mutex_lock(&job->pGen->mtx) == SXM_EPAL_OK) {
                /* Update the status */
                job->pGen->overallRc = rc;
                (void)sxm_mutex_unlock(&job->pGen->mtx);
            }
        }
    }
    else if (role == SXM_TP_ACTION_CLEANUP) {
        sxm_free((void*)job->pPsvInput);
        sxm_free((void*)job->pPsvBaseDir);
        sxm_free(job);
    }
    return SXM_TP_OK;
}
#endif

static int all_build_input_callback(const SXMFilesInputProps *pProps,
                                    const SXMFilesInputRecord *pRecord,
                                    void *pUserData)
{
    SdkAllBuildGenerator *pGen = (SdkAllBuildGenerator*)pUserData;
    int rc;
    UNUSED_VAR(pProps);

    switch (0) { default: {
        rc = sdkfiles_create_buffer_psv_parser(pRecord, '|', ALL_PSV_LINE_SIZE_MAX, &pGen->pPsv);
        if (rc != SXM_E_OK) {
            WARN_SDK("Failed to create PSV (%s)", sxm_sdk_format_result(rc));
            break;
        }
        rc = SXM_E_INVAL; /* make default as an error */
                          /* request indices */
        pGen->idxFormat = sxm_csv_index(pGen->pPsv, "FORMAT");
        if (pGen->idxFormat == -1) {
            WARN_SDK("Failed to get field FORMAT PSV (%s)", sxm_sdk_format_result(rc));
            break;
        }
        pGen->idxInput = sxm_csv_index(pGen->pPsv, "INPUT");
        if (pGen->idxInput == -1) {
            WARN_SDK("Failed to get field INPUT PSV (%s)", sxm_sdk_format_result(rc));
            break;
        }
        pGen->idxBaseDir = sxm_csv_index(pGen->pPsv, "BASEDIR");
        if (pGen->idxBaseDir == -1) {
            WARN_SDK("Failed to get field BASEDIR PSV (%s)", sxm_sdk_format_result(rc));
            break;
        }
        pGen->idxVersion = sxm_csv_index(pGen->pPsv, "VERSION");
        if (pGen->idxVersion == -1) {
            WARN_SDK("Failed to get field VERSION PSV (%s)", sxm_sdk_format_result(rc));
            break;
        }
        rc = SXM_E_OK;

        while (sxm_csv_next_line(pGen->pPsv) == SXM_E_OK) {
            const char *pFormat;
            const SdkfilesInterface *pIntf;

            pFormat = sxm_csv_str_val(pGen->pPsv, (uint)pGen->idxFormat, &rc);
            if (pFormat == NULL) {
                WARN_SDK("FORMAT is missed (%s)", sxm_sdk_format_result(rc));
                break;
            }
            pIntf = sdkfiles_query_intf_by_name(pFormat);
            if (pIntf != NULL) {
                /* check the filter, then */
                if (SXM_SDKFILES_SERVICES_FILTER_IS_SET(pGen->psUserData->tFilters, pIntf->serviceType)) {
                    if (pIntf->tfileBuildFunc != NULL) {
                        const char *pPsvInput;
                        const char *pPsvBaseDir;
                        int version = -1;
                        pPsvInput = sxm_csv_str_val(pGen->pPsv, (uint)pGen->idxInput, &rc);
                        if (pPsvInput == NULL) {
                            WARN_SDK("INPUT is missed (%s)", sxm_sdk_format_result(rc));
                            break;
                        }
                        pPsvBaseDir = sxm_csv_str_val(pGen->pPsv, (uint)pGen->idxBaseDir, &rc);
                        if (pPsvBaseDir == NULL) {
                            WARN_SDK("BASEDIR is missed (%s)", sxm_sdk_format_result(rc));
                            break;
                        }
                        version = sxm_csv_int_val(pGen->pPsv, (uint)pGen->idxVersion, &rc);
                        if (rc != SXM_E_OK) {
                            version = -1;
                        }
#if SDKFILES_USE_THREAD_POOL
                        if (pGen->pool != NULL) {
                            SdkAllBuildGeneratorJobPtr_t job = (SdkAllBuildGeneratorJobPtr_t)sxe_malloc(sizeof(*job));
                            if (job == NULL) {
                                WARN_SDK("Failed to allocate job handler");
                                rc = SXM_E_NOMEM;
                            }
                            else if (SXM_SDKFILES_SERVICES_FILTER_IS_SET(pGen->mask,  pIntf->serviceType)) {
                                WARN_SDK("Generator for %s already enqueued, skip...", pIntf->moduleName);
                                sxe_free(job);
                            }
                            else {
                                job->pGen = pGen;
                                job->pIntf = pIntf;
                                job->pPsvInput = sxm_strdup(pPsvInput);
                                job->pPsvBaseDir = sxm_strdup(pPsvBaseDir);
                                job->version = version;
                                if (sxm_tpool_enqueue(pGen->pool, pGen->pool_bin, pFormat, &all_build_service_job, job) == SXM_TP_OK) {
                                    SXM_SDKFILES_SERVICES_FILTER_ADD(pGen->mask, pIntf->serviceType);
                                    rc = SXM_E_OK;
                                }
                                else {
                                    WARN_SDK("Failed to enqueue job for %s", pFormat);
                                    sxe_free(job);
                                    rc = SXM_E_ERROR;
                                }
                            }
                        }
                        else
#endif
                        {
                            rc = all_build_service(pGen, pIntf, pPsvInput, pPsvBaseDir, version);
                        }
                    }
                    else {
                        DEBUG_SDK("There is no generator for %s, skip...", pFormat);
                    }
                }
                else {
                    DEBUG_SDK("Generation of %s is filtered out", pFormat);
                }
            }
            else {
                DEBUG_SDK("Unable to find generator for %s, skip...", pFormat);
            }
        }
    }}
    if (pGen->pPsv != NULL) {
        sxm_csv_delete(pGen->pPsv);
        pGen->pPsv = NULL;
    }
    return rc;
}

int all_build(const SXMFilesInput *pFilesInput, SXMMakePathCallback_t makePath, int version) {
    int rc;
    SdkfilesInputFilesCallbackArg *psArg;
    UNUSED_VAR(version);

    rc = sxm_files_input_userdata(pFilesInput, (void**)&psArg);
    if (rc == SXM_E_OK) {
        SdkAllBuildGenerator gen;
        memset(&gen, 0, sizeof(gen));
        gen.makePath = makePath;
        gen.psUserData = psArg;

#if SDKFILES_USE_THREAD_POOL
        gen.overallRc = SXM_E_OK;
        gen.pool = sdkfiles_instance()->tpool;
        gen.pool_bin = NULL;
        gen.mask = SXM_SDKFILES_SERVICES_FILTER_NONE;
        if (gen.pool != NULL) {
            if (sxm_tpool_bin_reserve(&gen.pool_bin, gen.pool, DEBUG_TAG) != SXM_TP_OK) {
                gen.pool = NULL;
                WARN_SDK("Failed to reserve tpool bin. Use no tpool");
            }
            else {
                (void)sxm_mutex_init(&gen.mtx, SXM_MUTEX_TYPE_REGULAR);
            }
        }
#endif
        rc = sxm_files_input_enumerate(pFilesInput, "psv", &all_build_input_callback, &gen);
        if (rc != SXM_E_OK) {
            WARN_SDK("Failed to enum input (%s)", sxm_sdk_format_result(rc));
        }

#if SDKFILES_USE_THREAD_POOL
        if (gen.pool != NULL) {
            (void)sxm_tpool_wait(gen.pool, gen.pool_bin);
            (void)sxm_mutex_destroy(&gen.mtx);
            if (gen.overallRc != SXM_E_OK) {
                WARN_SDK("Failed to process input (%s)", sxm_sdk_format_result((int)gen.overallRc));
            }
        }
#endif
    }
    else {
        WARN_SDK("Failed to retrive the user-data as expected (%s)", sxm_sdk_format_result(rc));
    }
    return rc;
}
