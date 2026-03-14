/******************************************************************************/
/*                Copyright (c) Sirius XM Satellite Radio, Inc.               */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Satellite Radio, Inc.      */
/******************************************************************************/
/***************************************************************************//**
 * \file sxm_hal_dyno.c
 * \author Alexander Pylchagin
 * \date 6/27/2018
 * 
 * Dyno HAL API implementation
 ******************************************************************************/
#include <stdlib.h>
#include <string.h>
#include "sxm_hal_dyno_internal.h"

/** Describes single interface */
typedef struct {
    DynoHALInterface intf; //!< HAL implementation
    DynoModule handle; //!< Module handle
    char schema[DYNO_HAL_MODULE_SCHEMA_LEN_MAX]; //!< Interface's schema
    int owned; //!< Indicates that this HAL owned by DYNO
} DynoHALDesc;

/** Describes the instance */
typedef struct {
    /** Keeps set of registered HAL interfaces */
    DynoHALDesc hals[DYNO_HAL_INTERFACES_MAX];
    /** Handler generator */
    size_t nextHandle;
} DynoInstance;

/** DYNO instance
 * \internal
 */
static DynoInstance gInstance;

/***************************************************************************//**
 * Looks for the empty slot for the new module
 * 
 * \param[in] inst DYNO instance
 *
 * \return not-NULL pointer to the empty slot or \p NULL if no available
 *******************************************************************************/
static DynoHALDesc* dyno_find_empty(DynoInstance *inst) {
    DynoHALDesc *res = NULL;
    DynoHALDesc *itr = &inst->hals[0];
    DynoHALDesc *eitr = &inst->hals[DYNO_HAL_INTERFACES_MAX];
    for (; itr < eitr; ++itr) {
        if (itr->handle == NULL) {
            res = itr;
            break;
        }
    }
    return res;
}

/***************************************************************************//**
 * Looks for the slot by schema name
 * 
 * \param[in] inst DYNO instance
 * \param[in] schema the name to find
 *
 * \return not-NULL pointer to the slot or \p NULL if not found
 *******************************************************************************/
static const DynoHALDesc* dyno_find_schema(const DynoInstance *inst, const char *schema) {
    const DynoHALDesc *res = NULL;
    const DynoHALDesc *itr = &inst->hals[0];
    const DynoHALDesc *eitr = &inst->hals[DYNO_HAL_INTERFACES_MAX];
    for (; itr < eitr; ++itr) {
        if ((itr->handle != NULL) && (strcmp(schema, &itr->schema[0]) == 0)) {
            res = itr;
            break;
        }
    }
    return res;
}

/***************************************************************************//**
 * Registers new interface which should be addressed by the provided schema
 * 
 * \param[in] schema the schema name; nil-terminated string which size not
 *                   more than #DYNO_HAL_MODULE_SCHEMA_LEN_MAX
 * \param[in] intf handle for the loaded module
 * \param[out] handle unique reference to that interface in the case of success
 * \param[in] owner indicates who owns the module
 *
 * \retval DYNO_OK Success
 * \retval DYNO_EINAL Invalid argument
 * \retval DYNO_EDUP Interface already registered
 * \retval DYNO_ENOMEM No more space for new interfaces
 *******************************************************************************/
static DynoResultCode dyno_reg(const char *schema, const DynoHALInterface *intf, DynoModule handle, int owned) {
    DynoResultCode rc;
    if ((schema == NULL) || (intf == NULL)) {
        rc = DYNO_EINVAL;
    }
    else if (dyno_find_schema(&gInstance, schema) != NULL) {
        rc = DYNO_EDUP;
    }
    else {
        DynoHALDesc *slot = dyno_find_empty(&gInstance);
        if (slot == NULL) {
            rc = DYNO_ENOMEM;
        }
        else {
            memset(slot, 0, sizeof(*slot));
            strncpy(&slot->schema[0], schema, sizeof(slot->schema) - 1);
            slot->handle = handle;
            slot->intf = *intf;
            slot->owned = owned;
            rc = DYNO_OK;
        }
    }
    return rc;
}

/***************************************************************************//**
 * Initializes HAL interface by loading the set of public functions from the 
 * HAL module. The function are well-known and declared in \ref hal_page_intrf
 * 
 * \param[in] inst the dyno instance
 * \param[out] hal the interface to be populated.
 *
 * \return error code
 *******************************************************************************/
static DynoResultCode dyno_load_interface(DynoLibraryInstance inst, DynoHALInterface *hal) {
    DynoResultCode rc = DYNO_OK;
    SXM_DYNOLD_ASSIGN(inst, "sxm_hal_hw_powerup", DynoVoidVoidFunc, hal->hw_powerup, rc);
    SXM_DYNOLD_ASSIGN(inst, "sxm_hal_hw_powerdown", DynoVoidVoidFunc, hal->hw_powerdown, rc);
    SXM_DYNOLD_ASSIGN(inst, "sxm_hal_hw_init", DynoInitFunction, hal->hw_init, rc);
    SXM_DYNOLD_ASSIGN(inst, "sxm_hal_hw_term", DynoVoidVoidFunc, hal->hw_term, rc);
    SXM_DYNOLD_ASSIGN(inst, "sxm_hal_hw_tx", DynoIOFunc, hal->hw_tx, rc);
    SXM_DYNOLD_ASSIGN(inst, "sxm_hal_hw_rx", DynoIOFunc, hal->hw_rx, rc);
    SXM_DYNOLD_ASSIGN(inst, "sxm_hal_hw_select", DynoIntIntFunc, hal->hw_select, rc);
    SXM_DYNOLD_ASSIGN(inst, "sxm_hal_hw_change_baud_rate", DynoIntUintFunc, hal->hw_change_baud_rate, rc);
    if (rc != DYNO_OK) {
        memset(hal, 0, sizeof(*hal));
    }
    return rc;
}

/***************************************************************************//**
 * Registers new interface which should be addressed by the provided schema
 * 
 * \param[in] schema the schema name; nil-terminated string which size not
 *                   more than #DYNO_HAL_MODULE_SCHEMA_LEN_MAX
 * \param[in] intf handle for the loaded module
 * \param[out] handle unique reference to that interface in the case of success
 *
 * \retval DYNO_OK Success
 * \retval DYNO_EINAL Invalid argument
 * \retval DYNO_EDUP Interface already registered
 * \retval DYNO_ENOMEM No more space for new interfaces
 *******************************************************************************/
DynoResultCode sxm_dyno_reg(const char *schema, const DynoHALInterface *intf, DynoModule *handle) {
    DynoResultCode rc;
    if (handle == NULL) {
        rc = DYNO_EINVAL;
    }
    else {
        *handle = (DynoModule)(&gInstance.nextHandle + gInstance.nextHandle);
        rc = dyno_reg(schema, intf, *handle, 0);
        if (rc != DYNO_OK) {
            *handle = NULL;
        }
    }
    return rc;
}

/***************************************************************************//**
 * Unregisters existing interfaces by the handle
 * 
 * \param[out] handle unique reference
 *
 * \retval DYNO_OK Success
 * \retval DYNO_EINAL Invalid argument
 *******************************************************************************/
DynoResultCode sxm_dyno_unreg(DynoModule handle) {
    DynoResultCode rc;
    if (handle == NULL) {
        rc = DYNO_EINVAL;
    }
    else {
        int owned = 0;
        DynoHALDesc *itr = &gInstance.hals[0];
        DynoHALDesc *eitr = &gInstance.hals[DYNO_HAL_INTERFACES_MAX];
        for (; itr < eitr; ++itr) {
            if (itr->handle == handle) {
                owned = itr->owned;
                memset(itr, 0, sizeof(*itr));
            }
        }
        /* unload the module if it was required */
        if (owned) {
            (void)dynold_unload((DynoLibraryInstance)handle);
        }
        rc = DYNO_OK;
    }
    return rc;
}

/***************************************************************************//**
 * Callback to be used for registering interfaces via module init routine
 * 
 * \param[in] schema the interface schema
 * \param[in] intf interface to be registered
 * \param[in] arg the argument to be passed to the init routine
 *
 * \return refer to #DynoInitCallackFunc
 *******************************************************************************/
static DynoResultCode dyno_reg_module_callback(const char *schema, const DynoHALInterface *intf, void *arg) {
    DynoModule* phandle = (DynoModule*)arg;
    return dyno_reg(schema, intf, *phandle, 1);
}

/***************************************************************************//**
 * Loads the module and try to load all interfaces implemented in it via callback.
 * Once the module is loaded and registered DYNO does management over it and
 * will unload it once the module, via provided hander, is unregistered.
 * 
 * There are two ways to get interface loaded via this function.
 *  -# on the first stage the function load the #DYNO_INIT_FUNCT to let the 
 *     module provide all interfaces it has.
 *  -# if by some reason function #DYNO_INIT_FUNCT is absent the code tries
 *     to load the full set of functions by their names and compose interface.
 *     In this case the function uses \p schema to assign it to this newly
 *     registered interface.
 * 
 * \param[in] module the module name
 * \param[in] schema schema name in case if the module has legacy HAL implementation
 * \param[out] handle handle for the loaded module
 *
 * \retval DYNO_OK Success
 * \retval DYNO_EINVAL Invalid argument
 * \retval DYNO_EDUP Schema already known by DYNO
 * \retval DYNO_ENOENT The module or some required function not found
 * \retval DYNO_ENOMEM No more space for new interfaces
 *******************************************************************************/
DynoResultCode sxm_dyno_reg_module(const char *module, const char *schema, DynoModule *handle) {
    DynoResultCode rc;
    if ((module == NULL) || (handle == NULL)) {
        rc = DYNO_EINVAL;
    }
    else {
        DynoInitFunc initFunc = NULL;
        DynoLibraryInstance lib = NULL;
        /* Load the module */
        rc = dynold_load(module, &lib);
        if (rc == DYNO_OK) {
            /* Load the function */
            SXM_DYNOLD_ASSIGN(lib, DYNO_INIT_FUNCT_STR, DynoInitFunc, initFunc, rc);
            if (rc == DYNO_OK) {
                rc = initFunc(&dyno_reg_module_callback, (DynoModule*)&lib);
                if (rc != DYNO_OK) {
                    /* remove all interfaces which are belong to this module
                     * and unload the module
                     */
                    sxm_dyno_unreg((DynoModule)lib);
                }
                else {
                    /** Populate the lib instance as the handle */
                    *handle = (DynoModule)lib;
                }
                lib = NULL;
            }
            /* Since we're going to reg the legacy impl we have to be sure
             * that it's going to be unique
             */
            else {
                /* try to load legacy functions */
                DynoHALInterface intf;
                rc = dyno_load_interface(lib, &intf);
                if (rc == DYNO_OK) {
                    /* try to reg the legacy interface */
                    rc = dyno_reg(schema, &intf, (DynoModule)lib, 1);
                    if (rc == DYNO_OK) {
                        /** Populate the lib instance as the handle */
                        *handle = (DynoModule)lib;
                        lib = NULL;
                    }
                }
            }
            if (lib != NULL) {
                (void)dynold_unload(lib);
            }
        }
    }
    return rc;
}

/***************************************************************************//**
 * Queries the interface in accordance with the schema
 * 
 * \param[in] schema schema to query
 * \param[out] intf place holder for the interface in the case of success
 *
 * \retval DYNO_OK Success
 * \retval DYNO_EINVAL Invalid arguments
 * \retval DYNO_ENOENT There is no interface
 *******************************************************************************/
DynoResultCode dyno_query_interface(const char *schema, DynoHALInterface *intf) {
    DynoResultCode rc;
    if ((schema == NULL) || (intf == NULL)) {
        rc = DYNO_EINVAL;
    }
    else {
        const DynoHALDesc *desc = dyno_find_schema(&gInstance, schema);
        if (desc != NULL) {
            *intf = desc->intf;
            rc = DYNO_OK;
        }
        else {
            rc = DYNO_ENOENT;
        }
    }
    return rc;
}
