/******************************************************************************/
/*                Copyright (c) Sirius XM Satellite Radio, Inc.               */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Satellite Radio, Inc.      */
/******************************************************************************/
/***************************************************************************//**
 * \file dyno_hal_hw.c
 * \author Alexander Pylchagin
 * \date 6/27/2018
 * 
 * Dynamic HAL implementation.
 * 
 * This files implements basic HAL functionality to mimic any regular HAL
 * in terms of API, but supports dynamically selectable HAL implementation.
 *
 ******************************************************************************/
/* this is done for the reason since the legacy HAL interface
 * shall be supported by the DYNO-HAL via the same code while
 * all other implementation has to be re-mapped
 */
#if defined(SXM_HAL_DYNO_MODE_UNITY)
#   undef SXM_HAL_DYNO_MODE_UNITY
#endif
#if defined(SXM_HAL_DYNO_MODE_INIT_REG)
#   undef SXM_HAL_DYNO_MODE_INIT_REG
#endif

#include <stdlib.h>
#include <stdio.h>
#include <string.h>
#include <stdarg.h>
#include "sxm_hal_dyno_internal.h"
#include "sxm_hal_internal.h"
#include "sxm_hal_sniffer.h"

/** Schema delimiter */
#define DYNO_SCHEMA_DELIMITER "://"

enum {
    /** Defines schema delimiter length */
    DYNO_SCHEMA_DELIMITER_LEN = 3,
    /** Defines max supported HAL module name len */
    DYNO_HAL_MODULE_LEN_MAX = 64
};

#ifndef DYNO_HAL_MODULE_FMT
#   ifdef WIN32
/** HAL library format to be load */
#       define DYNO_HAL_MODULE_FMT "sxe_hal_%s.dll"
#   elif defined(__APPLE__)
/** HAL library format to be load */
#       define DYNO_HAL_MODULE_FMT "libsxe_hal_%s.dylib"
#   else
/** HAL library format to be load */
#       define DYNO_HAL_MODULE_FMT "libsxe_hal_%s.so"
#   endif
#endif

#ifndef SXM_HAL_SNIFFER_TX_PIPE
/** Defines the Tx pipe-fifo file */
#   define SXM_HAL_SNIFFER_TX_PIPE "/tmp/sxi_tx"
#endif

#ifndef SXM_HAL_SNIFFER_RX_PIPE
/** Defines the Rx pipe-fifo file */
#   define SXM_HAL_SNIFFER_RX_PIPE "/tmp/sxi_rx"
#endif

/** Defines the Dyno instance */
typedef struct {
    /** Module handle */
    DynoModule module;
    /** Callback function to print log data */
    SXMHALPrintCallback_t callback;
    /** Current HAL interface */
    DynoHALInterface intf;
} DynoHALInstance;

/** Check that the instance is valid
 * \param[in] inst instance
 */
#define DYNO_IS_VALID(_inst, _name) \
    ((_inst).intf. _name != NULL)

/** Calls the interface
 * \param[in] inst instance
 * \param[in] _name interface to be called
 * \param[in] ... set of argument for that interface
 */
#define DYNO_CALL(_inst, _name, ...) \
    ((_inst).intf. _name ( __VA_ARGS__ ))

/* Forward declaration(s) */
static DynoResultCode dyno_hal_unload(DynoHALInstance *inst);    

/** The HAL instance */
static DynoHALInstance gInstance = {NULL, NULL, {NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL}};

/***************************************************************************//**
 * Unloads HAL interface
 * \param[in] inst the dyno instance
 *
 * \return error code
 *******************************************************************************/
static DynoResultCode dyno_hal_unload(DynoHALInstance *inst) {
    if (inst->module != NULL) {
        sxm_dyno_unreg(inst->module);
        inst->module = NULL;
    }
    memset(inst, 0, sizeof(*inst));
    return DYNO_OK;
}

/** \name External Interface
 * @{
*/

/***************************************************************************//**
 * Prints logs
 * \param[in] type  log type
 * \param[in] fmt   log format
 *******************************************************************************/
void sxm_hal_io_print(int type, const char *fmt, ...) {
    SXMHALPrintCallback_t callback = gInstance.callback;
    if ((NULL != callback) && (NULL != fmt)) {
        char buffer[512];
        va_list ap;
        va_start(ap, fmt);
        vsnprintf(buffer, sizeof(buffer), fmt, ap);
        callback(type, buffer);
        va_end(ap);
    }
    return;
}

/***************************************************************************//**
 * This functions performs SAT receiver power up sequence with required timings
 *******************************************************************************/
void sxm_hal_hw_powerup(void) {
    SXM_HAL_ENTER_API("");
    if (DYNO_IS_VALID(gInstance, hw_powerup)) {
        DYNO_CALL(gInstance, hw_powerup);
    }
    SXM_HAL_LEAVE_API("");
    return;
}

/***************************************************************************//**
 * This functions performs SAT receiver power down sequence with required timings
 *******************************************************************************/
void sxm_hal_hw_powerdown(void) {
    SXM_HAL_ENTER_API("");
    if (DYNO_IS_VALID(gInstance, hw_powerdown)) {
        DYNO_CALL(gInstance, hw_powerdown);
    }
    SXM_HAL_LEAVE_API("");
    return;
}

/***************************************************************************//**
 * Initializes driver setting port and logging function
 *
 * This function does several steps to initialize HAL based on DYNO.
 *  -# The path is provided as <b>schema://device</b>, where \b schema is a key
 *     to be used to find out appropriate implementation. Thus, once the path is
 *     provided the function check DYNO about existing interface for it - if
 *     it exists the provided one will be used.
 *  -# If there is no such HAL interface the function tries to load the shared
 *     library assuming it has HAL API and named in accordance with the format
 *     #DYNO_HAL_MODULE_FMT. If it failed on this step either - no more additional
 *     actions.
 * In the case of success the function excludes the schema from the path and passes
 * remaining string as-is to the real implementation.
 * 
 * \param[in] device_path a device path
 * \param[in] print_callback callback function to log debug and error messages
 *
 * \return error code
 *******************************************************************************/
int sxm_hal_hw_init(const char *device_path, SXMHALPrintCallback_t print_callback) {
    int rc = SXM_HAL_EXIT_FAIL;
    gInstance.callback = print_callback;
    SXM_HAL_ENTER_API("device_path: %s, print_callback: %p", device_path, print_callback);
    if (device_path == NULL) {
        SXM_HAL_ERROR("No path provided");
    }
    else {
        const char *native_device_path;
        /* Check just in case if another HAL is active */
        if (gInstance.module != NULL) {
            dyno_hal_unload(&gInstance);
            /* restore the callback */
            gInstance.callback = print_callback;
        }

        switch (0) { default: {
            /* Read schema and try to query it from the storage */
            char name[DYNO_HAL_MODULE_LEN_MAX];
            char sch[DYNO_HAL_MODULE_SCHEMA_LEN_MAX];
            size_t sch_len;
            DynoResultCode drc;
            native_device_path = strstr(device_path, DYNO_SCHEMA_DELIMITER);
            if (native_device_path == NULL) {
                SXM_HAL_ERROR("no schema found in %s", device_path);
                break;
            }
            sch_len = (size_t)(native_device_path - device_path);
            if (sch_len >= sizeof(sch)) {
                SXM_HAL_ERROR("Schema too long");
                break;
            }
            
            /* Extract the schema name and create the module name */
            memcpy(&sch[0], device_path, sch_len);
            sch[sch_len] = '\0'; 
            if (dyno_query_interface(&sch[0], &gInstance.intf) == DYNO_ENOENT) {
                SXM_HAL_DEBUG("no interface, try to load module shared lib");
                /* try to load interface via module */
                if (snprintf(&name[0], sizeof(name), DYNO_HAL_MODULE_FMT, &sch[0]) == -1) {
                    break;
                }

                /* try to reg the module */
                drc = sxm_dyno_reg_module(&name[0], &sch[0], &gInstance.module);
                if (drc != DYNO_OK) {
                    SXM_HAL_ERROR("Failed to load %s, drc: %d", &name[0], drc);
                    break;
                }
                SXM_HAL_DEBUG("Loaded %s for %s", &name[0], &sch[0]);

                /* try to query it back */
                drc = dyno_query_interface(&sch[0], &gInstance.intf);
                if (drc != DYNO_OK) {
                    SXM_HAL_ERROR("Failed to query just reg'ed %s, drc: %d", &sch[0], drc);
                    dyno_hal_unload(&gInstance);
                    break;
                }
            }

            /** init stiffer prior any I/O operations */
            rc = sxm_sniffer_init(SXM_HAL_SNIFFER_RX_PIPE, SXM_HAL_SNIFFER_TX_PIPE);
            if (rc != 0) {
                SXM_HAL_ERROR("Sniffer initialization failed, %d (%s)",
                    rc, strerror(rc));
                rc = SXM_HAL_EXIT_FAIL;
                break;
            }

            /* Do the call passing the device name w/o schema part */
            rc = DYNO_CALL(gInstance, hw_init, native_device_path + DYNO_SCHEMA_DELIMITER_LEN, gInstance.callback);
            if (rc != SXM_HAL_EXIT_OK) {
                SXM_HAL_ERROR("Failed to call to hw_init");
                dyno_hal_unload(&gInstance);
                break;
            }
            rc = SXM_HAL_EXIT_OK;
        }}
    }
    SXM_HAL_LEAVE_API("rc: %d", rc);
    if (rc != SXM_HAL_EXIT_OK) {
        gInstance.callback = NULL;
    }
    return rc;
}

/***************************************************************************//**
 * Terminates hal hw
 *******************************************************************************/
void sxm_hal_hw_term(void){
    void (*callback)(int, const char*) = gInstance.callback;
    SXM_HAL_ENTER_API("");
    if (DYNO_IS_VALID(gInstance, hw_term)) {
        (void)sxm_sniffer_term();
        DYNO_CALL(gInstance, hw_term);
        dyno_hal_unload(&gInstance);
        gInstance.callback = callback;
    }
    SXM_HAL_LEAVE_API("");
    gInstance.callback = NULL;
    return;
}

/***************************************************************************//**
 * Checks for data available in port and waits for the specified timeout
 *
 * \param[in] timeout timeout to wait in milliseconds
 *
 * \retval 0 if timeout has expired, 
 * \retval 1 if data has become available,
 * \retval -1 if an error has happened.
 *******************************************************************************/
int sxm_hal_hw_select(int timeout) {
    int rc;
    SXM_HAL_ENTER_API("timeout: %d", timeout);
    if (DYNO_IS_VALID(gInstance, hw_select)) {
        rc = DYNO_CALL(gInstance, hw_select, timeout);
    }
    else {
        rc = SXM_HAL_EXIT_FAIL;
    }
    SXM_HAL_LEAVE_API("rc: %d", rc);
    return rc;
}

/***************************************************************************//**
 * Reads data from port
 *
 * \param[out] buffer pointer to the buffer to store data
 * \param[in] pl size of the buffer
 *
 * \return count of bytes actually read or -1 if an error happened
 *******************************************************************************/
int sxm_hal_hw_rx(unsigned char *buffer, unsigned int pl) {
    int rc;
    SXM_HAL_ENTER_API("buffer: %p, pl: %u", buffer, pl);
    if (DYNO_IS_VALID(gInstance, hw_rx)) {
        rc = DYNO_CALL(gInstance, hw_rx, buffer, pl);
        if (rc != -1) {
            (void)sxm_sniffer_rx(buffer, rc);
        }
    }
    else {
        rc = -1;
    }
    SXM_HAL_LEAVE_API("rc: %d", rc);
    return rc;
}

/***************************************************************************//**
 * Transmits data.
 *
 * \param[in] buffer pointer to a transmit buffer
 * \param[in] pl buffer length
 *
 * \retval SXM_HAL_EXIT_FAIL in case of failure
 * \retval SXM_HAL_EXIT_OK in case of success
 *******************************************************************************/
int sxm_hal_hw_tx(unsigned char *buffer, unsigned int pl) {
    int rc;
    SXM_HAL_ENTER_API("buffer: %p, pl: %u", buffer, pl);
    if (DYNO_IS_VALID(gInstance, hw_tx)) {
        rc = DYNO_CALL(gInstance, hw_tx, buffer, pl);
        if (rc != SXM_HAL_EXIT_FAIL) {
            (void)sxm_sniffer_tx(buffer, pl);
        }
    }
    else {
        rc = SXM_HAL_EXIT_FAIL;
    }
    SXM_HAL_LEAVE_API("rc: %d", rc);
    return rc;
}

/***************************************************************************//**
 * Changes hw baud rate
 * \param[in] baud_rate  = baud rate value
 * \return 0 => Ok, otherwise -1
 *******************************************************************************/
int sxm_hal_hw_change_baud_rate(unsigned int baud_rate) {
    int rc;
    SXM_HAL_ENTER_API("baud_rate: %u", baud_rate);
    if (DYNO_IS_VALID(gInstance, hw_change_baud_rate)) {
        rc = DYNO_CALL(gInstance, hw_change_baud_rate, baud_rate);
    }
    else {
        rc = SXM_HAL_EXIT_FAIL;
    }
    SXM_HAL_LEAVE_API("rc: %d", rc);
    return rc;
}
