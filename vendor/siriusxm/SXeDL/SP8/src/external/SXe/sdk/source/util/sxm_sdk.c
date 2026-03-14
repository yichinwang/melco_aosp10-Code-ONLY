/******************************************************************************/
/*                Copyright (c) Sirius XM Satellite Radio, Inc.               */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Satellite Radio, Inc.      */
/******************************************************************************/
/***************************************************************************//**
*
* \file sxm_sdk.c
* \author Leslie French
* \date 8/20/2013
* \brief Overall SDK-Related operations.
*
*******************************************************************************/
#define DEBUG_TAG "sdk"
#include <sxm_build.h>
#include <sxm_pal.h>
#include <util/sxm_common_internal.h>
#include <util/sxm_noname_internal.h>
#include <util/sxm_timers_incl.h>
#include <util/sxm_iomanager_internal.h>

#if (SXM_USE_SMCU8)
#include <smcu8/sxm_smcu8_internal.h>
#endif

#ifndef SDKFILES_STANDALONE_BUILD
#   if SXM_USE_CANFUEL
#       include <sxm_canfuel.h>
#   endif
#   if SXM_USE_CCLOGO
#       include <sxm_cclogo.h>
#   endif
#   if SXM_USE_EPG
#       include <sxm_epg.h>
#   endif
#   if SXM_USE_EV
#       include <sxm_ev.h>
#   endif
#   if SXM_USE_GMD
#       include <sxm_gmd.h>
#   endif
#   if SXM_USE_IGS
#       include <sxm_igs.h>
#   endif
#   if SXM_USE_IVSM
#       include <sxm_ivsm.h>
#   endif
#   if SXM_USE_FUEL
#       include <sxm_fuel.h>
#   endif
#   if SXM_USE_MOVIES
#       include <sxm_movies.h>
#   endif
#   if SXM_USE_PARKING
#       include <sxm_parking.h>
#   endif
#   if SXM_USE_PHONETICS
#       include <sxm_phonetics.h>
#   endif
#   if SXM_USE_SPORTS
#       include <sxm_sports.h>
#   endif
#   if SXM_USE_WBMD
#       include <sxm_wbmd.h>
#   endif
#   if SXM_USE_WXAGW
#       include <sxm_wxagw.h>
#   endif
#   if SXM_USE_WXMA
#       include <sxm_wxma.h>
#   endif
#   if SXM_USE_WXTAB
#       include <sxm_wxtab.h>
#   endif
#endif

/** Keeps current device path. \sa sxm_sdk_start */
static char* sxm_device_path = NULL;

/** Keeps current SXe SDK status */
static SXMStatus status = {SXM_SERVICE_STOPPED, SXM_SUBS_UNKNOWN};

/****************************************************************************//**
 *
 * Initializes the SXe SDK.
 *
 * The first main call into the SXe SDK should be this function.
 *
 * \param[in] device_path a string which refers a device to be used to communication
 *                        with a satellited module. This parameter is passed unchanged
 *                        to the communication driver implementation (\ref sxm_hal_hw_init)
 *                        to let SXe integrator use this information to initialize
 *                        and control communication. For examples, in common implementations,
 *                        it could be a non-NULL pointer to NUL-terminated string that
 *                        indicates the path to the satellite module device interface
 *                        (e.g. "\\.\COM10", "/dev/ser1", etc). Another more advanced
 *                        sample could be device and some additional arguments like 
 *                        GPIOs, e.g. "/dev/ttyS0,5,11" where '5' is the reset pin and
 *                        '11' is for power.
 *                        Please note, this function copies the path (if not NULL) to
 *                        an internal variable, it is OK if the memory pointed to by
 *                        \p devicePath is free or reused after calling this function.
 * \param[in] make_path_func a non-NULL pointer to a function that generates file paths
 *                           in an implementation specific way for the different files
 *                           created and/or used by SXe. Refer to #SXMMakePathCallback_t
 *                           for the requirements of this function.
 * \param[in] log_func a pointer to a function that consumes log messages
 *                     in an implementation specific way (e.g. store to debug log
 *                     file, output to console, store in RAM buffer, ignored, etc.).
 *                     The \p log_func routine is used for all debug output generated
 *                     by the SXe SDK library. See #SXMExtLogHandler_t.
 *                     Optional perameter, may be NULL if no logging is required.
 * \param[in] log_ctx a user context value supplied on the log_func callback
 *
 * \note The way how paths are being generated as response to the set of three
 *       SXe path elements: type, module and filename - correlates to the way
 *       how the system generated SXe resources tree. The vital designation of
 *       this function is to support the caller by the accessible file path.
 *       As a rule it means that all path components exist and SXe can use the path
 *       for various I/O operations such as \c create, \c open, \c read and \c write
 *       in accordance to the file types. Please, refer to \ref sdkfiles_generators_page
 *       for more details and responsibilities. 
 *
 * \retval SXM_E_OK    the SDK was successfully initialized.
 * \retval SXM_E_FAULT one of the parameters is NULL.
 * \retval SXM_E_NOMEM couldn't allocate memory needed for initialization
 * \retval SXM_E_STATE the SDK is already initialized
 *
 * \see sxm_sdk_status()
 * \see sxm_sdk_stop()
 *
 ********************************************************************************/
int sxm_sdk_start(const char *device_path,
                  SXMMakePathCallback_t make_path_func,
                  SXMExtLogHandler_t log_func, void *log_ctx)
{
    /* No NULL arguments allowed */
    if (make_path_func == NULL)
    {
        return SXM_E_FAULT;
    }

    /* Check that service isn't already initialized */
    if (status.service != SXM_SERVICE_STOPPED) 
    {
        return SXM_E_STATE;
    }

    if (device_path != NULL)
    {
        const size_t len = strlen(device_path) + 1;
        sxm_device_path = (char *) sxe_malloc(len);
        /* Check that device_path and it's NUL terminator
           will fit in sxm_device_path */
        if (sxm_device_path == NULL) {
            return SXM_E_NOMEM;
        }
        memcpy(sxm_device_path, device_path, len);
    }
    else
    {
        sxm_device_path = NULL;
    }

    /** Acquires the PAL instance */
    sxm_pal_control(SXM_PAL_CMD_ACUIRE, NULL);
    sxm_file_init(make_path_func);
    sxm_file_log_init(log_func, log_ctx);

    sxm_crc16_initialize();
    sxm_crc32_initialize();

    /* initialize SMCU status, need to do it here for standalone mode */
#if (SXM_USE_SMCU8)
    sxm_smcu_init();
#endif

    /* SDK is initialized */
    status.service = SXM_SERVICE_OK;
    return SXM_E_OK;
}

/****************************************************************************//**
 * Queries the status of the SXe SDK.
 *
 * After successful completion of this function, 'ret->service' will indicate
 * if the SDK is initialized (#SXM_SERVICE_OK) or not (#SXM_SERVICE_STOPPED)
 *
 * \param[out] ret a pointer to the structure into which the current status should
 *                 be copied.
 *
 * \retval SXM_E_OK    the status query completed successfully.
 * \retval SXM_E_FAULT \p ret was NULL
 *
 * \see sxm_sdk_start()
 * \see sxm_sdk_stop()
 *
 ********************************************************************************/
int sxm_sdk_status(SXMStatus *ret) {
    SXMResultCode rc;
    /* ret parameter verification */
    if (ret == NULL) {
        rc = SXM_E_FAULT;
    }
    else {
        /* copy over the status of the sxi thread */
        *ret = status;
        rc = SXM_E_OK;
    }

    /* report back if the audio thread is running or not */
    return rc;
}

/****************************************************************************//**
 * Frees any resources created by the SXe SDK.
 *
 * \retval SXM_E_OK    the SDK was successfully uninitialized.
 * \retval SXM_E_STATE the SDK is already stopped
 *
 * \see sxm_sdk_status()
 * \see sxm_sdk_start()
 *
 ********************************************************************************/
int sxm_sdk_stop(void) {
    SXMResultCode rc;
    /* SDK is started */
    if (status.service != SXM_SERVICE_OK)
    {
        rc = SXM_E_STATE;
    }
    else {
        /* stop the I/O manager */
        (void) sxm_iomanager_uninit();

        /* stop timers service (does nothing if service is not running)*/
        (void) sxm_timers_stop();

        /* uninit rfd resources */
        sxm_rfd_uninit();

        /* free the memory holding the device path */
        if (NULL != sxm_device_path)
        {
            sxe_free(sxm_device_path);
            sxm_device_path = NULL;
        }

        /* move to stopped stated since we're not ready to work */
        status.service = SXM_SERVICE_STOPPED;
        /* Clean up makepath function */
        sxm_file_init((SXMMakePathCallback_t)NULL);
        /* Clean up log function */
        sxm_file_log_init((SXMExtLogHandler_t)NULL, NULL);
        /* Release the PAL */
        sxm_pal_control(SXM_PAL_CMD_RELEASE, NULL);
        rc = SXM_E_OK;
    }

    return rc;
}

/*****************************************************************************//**
 * Gets the path to the interface that communicates with the satellite module.
 * The path was set by a call to #sxm_sdk_start()
 *
 * \returns a pointer to the NUL-terminated string that describes the path
 *
 ********************************************************************************/
const char *sxm_sdk_get_device_path(void) {
    return sxm_device_path;
}

#ifndef SDKFILES_STANDALONE_BUILD

/****************************************************************************//**
 *
 * Clears cycle files for all supported services. May be used to reset SDk to Factory
 * Default state.
 *
 * The function shall be called either before SDK startup (before \ref sxm_sdk_start)
 * or after SDK is stopped (\ref sxm_sdk_stop)
 *
 * \param[in] make_path_func a non-NULL pointer to a function that generates file paths
 *                           in an implementation specific way for the different files
 *                           created and/or used by SXe. THe funciton is expected to be
 *                           the same as passed as parameter into \ref sxm_sdk_start.
 *                           Refer to #SXMMakePathCallback_t for the detailed requirements.
 * \param[in] log_func a pointer to a function that consumes log messages
 *                     in an implementation specific way (e.g. store to debug log
 *                     file, output to console, store in RAM buffer, ignored, etc.).
 *                     The \p log_func routine is used for all debug output generated
 *                     by the SXe SDK library. See #SXMExtLogHandler_t.
 *                     Optional perameter, may be NULL if no logging is required.
 * \param[in] log_ctx a user context value supplied on the log_func callback
 *
 * \retval SXM_E_OK    all cycle files were removed
 * \retval SXM_E_FAULT one of input parameters is NULL.
 * \retval SXM_E_STATE Attempt to call the function while any of services is working
 *
 ********************************************************************************/
int sxm_sdk_cfiles_clean(SXMMakePathCallback_t make_path_func,
                         SXMExtLogHandler_t log_func, void *log_ctx)
{
    int rc = SXM_E_OK;
    SXMStatus sdk_status;
    
    /* No NULL arguments allowed */
    if (make_path_func == NULL) {
        rc =  SXM_E_FAULT;
    }
    /* Check that service isn't already initialized */
    else if ((sxm_sdk_status(&sdk_status) != SXM_E_OK) || (sdk_status.service != SXM_SERVICE_STOPPED)) {
        rc =  SXM_E_STATE;
    }
    else {
        size_t idx;
        typedef int (*SXMCFileCleanFunc)(void);
        static const SXMCFileCleanFunc aCFileCleaners[] = {
#if ((SXM_USE_GEN8 == 0) && !defined(SXM_USE_SMS))
            &sxm_sxi_cfile_clean,
#endif
#if SXM_USE_CANFUEL
            &sxm_canfuel_cfile_clean,
#endif
#if SXM_USE_CCLOGO
            &sxm_cclogo_cfile_clean,
#endif
#if SXM_USE_EPG
            &sxm_epg_cfile_clean,
#endif
#if SXM_USE_EV
            &sxm_ev_cfile_clean,
#endif
#if SXM_USE_FUEL
            &sxm_fuel_cfile_clean,
#endif
#if SXM_USE_GMD
            &sxm_gmd_cfile_clean,
#endif
#if SXM_USE_IGS
            &sxm_igs_cfile_clean,
#endif
#if SXM_USE_IVSM
            &sxm_ivsm_cfile_clean,
#endif
#if SXM_USE_MOVIES
            &sxm_movies_cfile_clean,
#endif
#if SXM_USE_PARKING
            &sxm_parking_cfile_clean,
#endif
#if SXM_USE_PHONETICS
            &sxm_phn_cfile_clean,
#endif
#if SXM_USE_RFD
            &sxm_rfd_cfile_clean,
#endif
#if SXM_USE_SPORTS
            &sxm_sports_cfile_clean,
#endif
#if SXM_USE_WBMD
            &sxm_wbmd_cfile_clean,
#endif
#if SXM_USE_WXAGW
            &sxm_wxagw_cfile_clean,
#endif
#if SXM_USE_WXMA
            &sxm_wxma_cfile_clean,
#endif
#if SXM_USE_WXTAB
            &sxm_wxtab_cfile_clean
#endif
        };
        /* Assigning MakePath and Logging functions. Those will be rewritten by sxm_sdk_start() */
        sxm_file_init(make_path_func);
        sxm_file_log_init(log_func, log_ctx);

        /* Removing cycle files one by one */
        for (idx = 0; idx < ARRAY_SIZE(aCFileCleaners); ++idx) {
            const int rcLocal = aCFileCleaners[idx]();
            if (rcLocal == SXM_E_STATE) {
                rc = SXM_E_STATE;
            }
        }
        sxm_file_log_init((SXMExtLogHandler_t)NULL, NULL);
        sxm_file_init((SXMMakePathCallback_t)NULL);
    }

    return rc;
}

#endif /* ifndef SDKFILES_STANDALONE_BUILD */
