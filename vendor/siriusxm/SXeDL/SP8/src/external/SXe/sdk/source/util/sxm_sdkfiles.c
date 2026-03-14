/******************************************************************************/
/*                Copyright (c) Sirius XM Satellite Radio, Inc.               */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Satellite Radio, Inc.      */
/******************************************************************************/
/***************************************************************************//**
 *
 * \file sxm_sdkfiles.c
 * \author Eugene Mlodik, Sergey Kotov
 * \date 18/2/2016
 *
 * Implementation of the SDK file tool
 *
 ******************************************************************************/

#include <sxm_build.h>

#if (SXM_USE_SDKFILES)
#include <ctype.h>
#include <sys/stat.h>
#include <stdarg.h>
#include <util/sxm_common_internal.h>
#include <util/sxm_noname_internal.h>
#include "sxm_sdkfiles.h"
#include "sdkfiles.h"

/******************************************************************************
*                                                                            *
*            Public Functions                                                *
*            ==================                                              *
*                                                                            *
******************************************************************************/

/***************************************************************************//**
 * This function maps service type represented by \ref SXMSdkfilesServiceType
 * to the corresponding human readable string.
 * \param[in] tType the service type
 * \return nil-terminated string or \c NULL in case if the type is invalid
 ******************************************************************************/
const char * sxm_sdkfiles_map_type(SXMSdkfilesServiceType tType) {
    const SdkfilesInterface * const pIntf = sdkfiles_query_intf_by_type(tType);
    return (pIntf != NULL) ? pIntf->moduleName : NULL;
}

/***************************************************************************//**
 * This function maps a string to service type represented by
 * \ref SXMSdkfilesServiceType
 * \param[in] pName the name of the service the called wishes to map
 * \param[out] ptType the corresponding type in case of success
 * \retval SXM_E_OK Success
 * \retval SXM_E_INVAL Invalid argument
 * \retval SXM_E_FAULT NULL argument
 ******************************************************************************/
int sxm_sdkfiles_map_name(const char *pName, SXMSdkfilesServiceType *ptType) {
    SXMResultCode rc;
    if ((pName == NULL) || (ptType == NULL)) {
        rc = SXM_E_FAULT;
    }
    else {
        const SdkfilesInterface *pIntf = sdkfiles_query_intf_by_name(pName);
        if (pIntf == NULL) {
            rc = SXM_E_INVAL;
        }
        else {
            *ptType = pIntf->serviceType;
            rc = SXM_E_OK;
        }
    }
    return rc;
}

/** Defines callback argument */
typedef struct _sdkfiles_lookup_callback_arg_struct
{
    SXMSdkfilesInterfaceLookupFunc pFunc; //!< The caller's function
    void *pArg; //!< Callback argument
} SdkfilesLookupCallbackArg;

/***************************************************************************//**
 * Internal lookup callback
 ******************************************************************************/
static BOOL sdkfiles_lookup_callback(const SdkfilesInterface *pIntf, void *pArg) {
    const SdkfilesLookupCallbackArg *psArg = (const SdkfilesLookupCallbackArg*)pArg;
    return psArg->pFunc(pIntf->moduleName, pIntf->serviceType, psArg->pArg);
}

/***************************************************************************//**
 * Performs iteration through the list of registered services for generation
 * and calls the providing function.
 * \param[in] pFunc the callback to be called for each generator
 * \param[in] pArg the argument which will be passed to each call of \p pFunc
 * \retval SXM_E_OK Success
 * \retval SXM_E_FAULT NULL Callback
 ******************************************************************************/
int sxm_sdkfiles_lookup(SXMSdkfilesInterfaceLookupFunc pFunc, void *pArg) {
    SXMResultCode rc;
    if (pFunc == NULL) {
        rc = SXM_E_FAULT;
    }
    else {
        SdkfilesLookupCallbackArg sArg;
        sArg.pFunc = pFunc;
        sArg.pArg = pArg;
        sdkfiles_query_intf_lookup(&sdkfiles_lookup_callback, &sArg);
        rc = SXM_E_OK;
    }
    return rc;
}

/***************************************************************************//**
 * The routine creates a proprietary DB file format from the source baseline file.
 *
 * \param[in] version The version of the baseline, or (-1) to allow the sdkfiles
 *                    to derive the version number using different approaches
 *                    depending on the service to arrive as the baseline
 *                    version number.
 * \param[in] serviceType A type of baseline to convert (SXM service).
 * \param[in] extraFilter The filter which comes in addition to the \p serviceType
 *                        if the caller wishes to perform some additional filtration.
 *                        Per current design the filter makes sense for \ref SXM_ALL 
 *                        service type only.
 * \param[in] pInputFiles Semicolon-separated list of input files.
 *                        Depending on serviceType parameter it could be either:
 *                          - single file path,
 *                          - list of files paths delimited by ';' character.
 *                        If pBaseDir parameter is not NULL, this parameter must
 *                        include file names or paths relative to pBaseDir.
 *                        When SXM_ALL service type is used BASEDIR path(s) 
 *                        within PSV file must be also specified relative to pBaseDir.
 * \param[in] pBaseDir Path to the base directory common for all files
 *                     listed in pInputFiles parameter. If this parameter is NULL,
 *                     pInputFiles must include full absolute file paths.
 * \param[in] makePath  An application callback function that is called when
 *                      application needs to compose DB output file name for
 *                      given file type, module and file.
 * \warning the argument \p pTempPath will be removed as unused by the function.
 *          Thus, now it can be any pointer value, for example, \p NULL.
 * \return SXe error code
 * \retval SXM_E_OK Success
 * \retval SXM_E_INVAL Invalid parameter
 * \retval SXM_E_FAULT NULL parameter
 * \retval SXM_E_NOMEM Memory allocation failed
 * \retval SXM_E_PIPE File operation failed
 * \retval SXM_E_ERROR General error
 * \retval SXM_E_UNSUPPORTED Unsupported input file
 *
 ******************************************************************************/
int sxm_sdkfiles_create(int version,
                        SXMSdkfilesServiceType serviceType,
                        SXMSdkfilesServicesFilter extraFilter,
                        const char *pInputFiles,
                        const char *pBaseDir,
                        SXMMakePathCallback_t makePath)
{
    int rc;
    SXMStatus status;
    const SdkfilesInterface *pIntf = NULL;
    if (NULL == pInputFiles)
    {
        return SXM_E_FAULT;
    }
    if (NULL == makePath) {
        /* get the basic callback if the caller has not provide the callback */
        makePath = sxm_sdk_get_makepath();
        if (makePath == NULL) {
            return SXM_E_FAULT;
        }
    }
    rc = sxm_sdk_status(&status);
    if ((rc != SXM_E_OK) || (status.service != SXM_SERVICE_OK)) {
        return rc;
    }

    pIntf = sdkfiles_query_intf_by_type(serviceType);
    if ((pIntf == NULL) || (pIntf->tfileBuildFunc == NULL))
    {
        rc = SXM_E_INVAL;
    }
    else
    {
        /* Allocate and init files input object */
        SXMFilesInput *pFilesInput = NULL;
        SdkfilesInputFilesCallbackArg sArg;
        memset(&sArg, 0, sizeof(sArg));
        if (-1 == version)
        {
            sArg.tfileVersion = pIntf->tfileVersion;
            sArg.pVersion = &version;
        }
        else {
            sArg.tfileVersion = NULL;
            sArg.pVersion = NULL;
        }
        sArg.tFilters = extraFilter;
        sArg.pBaseDir = pBaseDir;

        rc = sxm_files_input_create(SXM_SDKFILES_INPUTS_DELIMITER, pBaseDir, pInputFiles,
                                    &sdkfiles_input_file_callback, &sArg, &pFilesInput);
        if (SXM_E_OK != rc)
        {
            WARN_SDK("Failed to process files input (%s)", sxm_sdk_format_result(rc));
        }
        else
        {
            /* Call appropriate builder */
            rc = pIntf->tfileBuildFunc(pFilesInput, makePath, version);
            if (SXM_E_OK != rc)
            {
                rc = SXM_E_ERROR;
            }

            /* Cleanup */
            sxm_files_input_destroy(pFilesInput);
        }
    }

    return rc;
}

/***************************************************************************//**
 * The routine returns a proprietary DB file version.
 *
 * \param[in] serviceType SXM service type
 * \param[in] makePath An application callback function that is called
 *                      when application needs to compose DB output file name
 *                      for given file type, module and file.
 *
 * \return DB version on success or -1 otherwise
 *
 ******************************************************************************/
int sxm_sdkfiles_getversion(SXMSdkfilesServiceType serviceType,
                            SXMMakePathCallback_t makePath)
{
    int ver = -1;

    if (makePath != NULL)
    {
        const SdkfilesInterface *pIntf = sdkfiles_query_intf_by_type(serviceType);
        if (pIntf != NULL)
        {
            SXMTFile *dbfile;

            dbfile = sxm_tfile_open_cust(pIntf->dbFileType,
                                         pIntf->moduleName,
                                         pIntf->dbFileName,
                                         "rb",
                                         pIntf->moduleName,
                                         NULL, makePath, NULL);
            if (dbfile != NULL) {
                SXMTFileStat st;

                ver = (sxm_tfile_stat(dbfile, &st) == SXM_E_OK) ? (int)st.dversion : -1;
                sxm_tfile_close(dbfile);
            }
        }
    }
    return ver;
}

#endif /* #if !defined(SXM_USE_SDKFILES) */
