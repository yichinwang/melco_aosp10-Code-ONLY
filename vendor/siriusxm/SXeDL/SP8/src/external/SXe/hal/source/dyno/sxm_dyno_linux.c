/******************************************************************************/
/*                Copyright (c) Sirius XM Satellite Radio, Inc.               */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Satellite Radio, Inc.      */
/******************************************************************************/
/***************************************************************************//**
 * \file sxm_dyno_linux.c
 * \author Alexander Pylchagin
 * \date 6/27/2018
 * 
 * Dynamic libraries loader Interface implementation for *nix-like systems
 *
 ******************************************************************************/
#include "sxm_hal_dyno_internal.h"

#if defined(SXM_HAL_DYNO_SHARED_MODULE)

#if defined(__linux__) || defined(__QNX__) || defined(__ANDROID__) || defined(__APPLE__)

#include <stdlib.h>
#include <dlfcn.h>
#include <unistd.h>

/***************************************************************************//**
 * Load the library and returns it's handler to the caller in the case of 
 * success
 *
 * \param[in] module library module to be loaded
 * \param[out] instance instance of the loaded module
 *
 * \retval DYNO_OK Success
 * \retval DYNO_EINVAL Invalid arguments
 * \retval DYNO_ENOENT There is no such module
 *******************************************************************************/
DynoResultCode dynold_load(const char *module, DynoLibraryInstance *instance) {
    DynoResultCode rc;
    if ((module == NULL) || (instance == NULL)) {
        rc = DYNO_EINVAL;
    }
    else {
        DynoLibraryInstance inst;
        inst = (DynoLibraryInstance)dlopen(module, RTLD_NOW | RTLD_LOCAL);
        if (inst != NULL) {
            *instance = inst;
            rc = DYNO_OK;
        }
        else {
            rc = DYNO_ENOENT;
        }
    }
    return rc;
}

/***************************************************************************//**
 * Unloads the library by it's handler
 *
 * \param[in,out] instance instance of the module to unload
 * 
 * \retval DYNO_OK Success
 * \retval DYNO_EINVAL Invalid arguments
 *******************************************************************************/
DynoResultCode dynold_unload(DynoLibraryInstance instance) {
    DynoResultCode rc;
    if (instance == NULL) {
        rc = DYNO_EINVAL;
    }
    else {
        dlclose(instance);
        rc = DYNO_OK;
    }
    return rc;
}

/***************************************************************************//**
 * Provides the function entry point by it's name
 *
 * \param[in,out] instance instance of the module
 * \param[in] name function name to be found
 * \param[out] func the pointer of the function in the case of success
 *
 * \retval DYNO_OK Success
 * \retval DYNO_EINVAL Invalid arguments
 *******************************************************************************/
DynoResultCode dynold_sym(DynoLibraryInstance instance, const char *name, DynoLibraryFunction *func) {
    DynoResultCode rc = DYNO_EINVAL;
    if ((instance != NULL) && (name != NULL) && (func != NULL)) {
        *func = (DynoLibraryFunction)dlsym(instance, name);
        if (*func != NULL) {
            rc = DYNO_OK;
        }
    }
    return rc;
}

#endif /* defined(__linux__) || defined(__QNX__) || defined(__ANDROID__) */

#endif /* SXM_HAL_DYNO_SHARED_MODULE */
