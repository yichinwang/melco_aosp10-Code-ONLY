/******************************************************************************/
/*                Copyright (c) Sirius XM Satellite Radio, Inc.               */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Satellite Radio, Inc.      */
/******************************************************************************/
/***************************************************************************//**
 * \file lnxgpio_hal_gpio.c
 * \author Alexander Pylchagin
 * \date 6/27/2018
 * 
 * GPIO controller
 *
 ******************************************************************************/
#include <time.h>
#include <errno.h>
#include <fcntl.h>
#include <unistd.h>
#include <string.h>
#include <stdio.h>
#include "lnxgpio_hal_options.h"

/***************************************************************************//**
 * Reserve the GPIO
 * \param[in] action GPIO required action
 * \param[in] gpio port number
 * \return error code, \c 0 in case of success
 *******************************************************************************/
static int gpio_export(GPIOAction action, int gpio) {
    int err = 0;
#if GPIO_ALLOW_EXPORTING
    int fd;
    const char * const path = (action == GPIO_ACT_EXPORT) ? GPIO_EXPORT : GPIO_UNEXPORT;
    
    fd = open(path, O_WRONLY);
    if (fd == INVALID_FD) {
        err = errno;
        SXM_HAL_ERROR("Failed to open %s: (%d) %s", path, err, strerror(err));
    }
    else {
        char buf[16];
        ssize_t result = snprintf(&buf[0], sizeof(buf), "%d", gpio);
        if (result == -1) {
            err = EINVAL;
        }
        else {
            result = write(fd, buf, result);
            if (result == -1) {
                err = errno;
                SXM_HAL_ERROR("Failed to write %s: (%d) %s", path, err, strerror(err));
            }
        }
        result = close(fd);
        if (result == -1) {
            err = errno;
            SXM_HAL_ERROR("Failed to close %s: (%d) %s", path, err, strerror(err));
        }
    }
#else
    (void)action;
    (void)gpio;
#endif
    return err;
}

/***************************************************************************//**
 * Sends gpio direction
 * \param[in] port port number;
 * \param[in] direction gpio direction.
 * \return error code, \c 0 in case of success
 *******************************************************************************/
static int gpio_direction(int gpio, GPIODirection direction) {
    int fd;
    char buf[MAX_PATH_LEN];
    int err = 0;

    snprintf(buf, sizeof(buf), GPIO_DIRECTION_FMT, gpio);
    fd = open(buf, O_WRONLY);
    if (fd == INVALID_FD) {
        err = errno;
        SXM_HAL_ERROR("Failed to open gpio%d/direction: (%d) %s", gpio, err, strerror(err));
    }
    else {
        ssize_t result;
        if (direction == GPIO_DIR_OUT) {
            /* Set out direction */
            result = write(fd, "out", 3);
        }
        else {
            /* Set in direction */
            result = write(fd, "in", 2); 
        }

        if (result == -1) {
            err = errno;
            SXM_HAL_ERROR("Failed to write gpio%d/direction: (%d) %s", gpio, err, strerror(err));
        }

        result = close(fd);
        if (result == -1) {
            err = errno;
            SXM_HAL_ERROR("Failed to close gpio%d/direction: (%d) %s", gpio, err, strerror(err));
        }
    }
    return err;
}

/***************************************************************************//**
 * Sends gpio level
 * \param[in] port port number;
 * \param[in] gpio_value gpio value.
 * \return error code, \c 0 in case of success
 *******************************************************************************/
static int gpio_level(int gpio, GPIOLevel gpio_value) {
    int fd;
    char buf[MAX_PATH_LEN];
    int err = 0;

    snprintf(&buf[0], sizeof(buf), GPIO_VALUE_FMT, gpio);
    fd = open(&buf[0], O_WRONLY);
    if (fd == INVALID_FD) {
        err = errno;
        SXM_HAL_ERROR("Failed to open gpio%d/value: (%d) %s", gpio, err, strerror(err));
    }
    else {
        ssize_t result;
        if (gpio_value == GPIO_LEVEL_1) {
            /* Set GPIO high status */
            result = write(fd, "1", 1); 
        }
        else {
            /* Set GPIO low status */
            result = write(fd, "0", 1); 
        }
        
        if (result == -1) {
            err = errno;
            SXM_HAL_ERROR("Failed to write gpio%d/value: (%d) %s", err, strerror(err));
        }

        result = close(fd);
        if (result == -1) {
            err = errno;
            SXM_HAL_ERROR("Failed to close gpio%d/value: (%d) %s", err, strerror(err));
        }
    }
    return err;
}

/***************************************************************************//**
 * GPIO toggle
 * \param[in] inst HAL instance
 * \param[in] pin pin number
 * \param[in] level #GPIO_LEVEL_1 to enable reset; #GPIO_LEVEL_0 - disable
 * \return error code, \c 0 in case of success
 *******************************************************************************/
static int gpio_toggle(const LinuxGPIOHALInstance *inst, int pin, GPIOLevel level) {
    int rc;
    if (pin == inst->powerPin) {
        rc = gpio_level(pin, ((level == GPIO_LEVEL_1) ? GPIO_LEVEL_1 : GPIO_LEVEL_0));
    }
    else if (pin == inst->resetPin) {
        rc = gpio_level(pin, ((level == GPIO_LEVEL_1) ? GPIO_LEVEL_0 : GPIO_LEVEL_1));
    }
    else {
        rc = -1;
    }
    return rc;
}

/***************************************************************************//**
 * This functions initializes the shutdown pin as an output and
 * initializes to LOW which puts the SDAR to shutdown or power down
 * condition.
 * \param[in] inst HAL instance
 * \return error code, \c 0 in case of success
 *******************************************************************************/
static int gpio_shdn_init(const LinuxGPIOHALInstance *inst) {
    int rc = gpio_export(GPIO_ACT_EXPORT, inst->powerPin);
    if (rc == 0) {
        rc = gpio_direction(inst->powerPin, GPIO_DIR_OUT);
        if (rc == 0) {
            rc = gpio_toggle(inst, inst->powerPin, GPIO_LEVEL_0);
        }
    }
    return rc;
}

/***************************************************************************//**
 * This functions initializes the reset pin as an output and
 * initializes to LOW which puts the SDAR micro to reset condition
 * \param[in] inst HAL instance
 * \return error code, \c 0 in case of success
 *******************************************************************************/
static int gpio_reset_init(const LinuxGPIOHALInstance *inst) {
    int rc = gpio_export(GPIO_ACT_EXPORT, inst->resetPin);
    if (rc == 0) {
        rc = gpio_direction(inst->resetPin, GPIO_DIR_OUT);
        if (rc == 0) {
            rc = gpio_toggle(inst, inst->resetPin, GPIO_LEVEL_1);
        }
    }
    return rc;
}

/***************************************************************************//**
 * Process the Shutdown pin
 * \param[in] state new required state (#GPIO_SHDN_PWRDWN, #GPIO_SHDN_PWRUP)
 * \param[in] inst HAL instance
 * \return error code, \c 0 in case of success 
 *******************************************************************************/
static int gpio_shdn_process(const LinuxGPIOHALInstance *inst, int state) {
    int rc;
    /* shutdown  ? */
    switch (state) {
        case GPIO_SHDN_PWRUP:
            /* disable shutdown of the SDAR module */
            rc = gpio_toggle(inst, inst->powerPin, GPIO_LEVEL_1);
            break;
        case GPIO_SHDN_PWRDWN:
            /* shutdown the SDAR module */
            rc = gpio_toggle(inst, inst->powerPin, GPIO_LEVEL_0);
            break;
        default:
            SXM_HAL_ERROR("Unsupported Shutdown state %d", state);
            rc = -1;
            break;
    }
    return rc;
}

/***************************************************************************//**
 * Process the Shutdown pin
 * \param[in] state new required state (#GPIO_SHDN_PWRDWN, #GPIO_SHDN_PWRUP)
 * \param[in] inst HAL instance
 * \return error code, \c 0 in case of success 
 *******************************************************************************/
static int gpio_reset_process(const LinuxGPIOHALInstance *inst, int state) {
    int rc;
    switch (state) {
        case GPIO_RESET_HIGH:
            /* release the SDAR micro from reset condition */
            rc = gpio_toggle(inst, inst->resetPin, GPIO_LEVEL_0);
            break;
        case GPIO_RESET_LOW:
            /* put the SDAR micro in reset condition */
            rc = gpio_toggle(inst, inst->resetPin, GPIO_LEVEL_1);
            break;
        default:
            SXM_HAL_ERROR("Unsupported Reset state %d", state);
            rc = -1;
            break;
    }
    return rc;
}

/** \name External Interface
 * @{
 */

/***************************************************************************//**
 * Initializes GPIO
 * \param[in] resetPin reset pin id
 * \param[in] powerPin power pin id
 *******************************************************************************/
int sxm_hw_gpio_init(LinuxGPIOHALInstance *inst, int resetPin, int powerPin) {
    int rc;
    struct timespec sleepSpec;

    inst->resetPin = resetPin;
    inst->powerPin = powerPin;

    /* configuration and initialization of the reset  pin */
    rc = gpio_reset_init(inst);
    if (rc == 0) {
        /* configuration and initialization of the shut down  pin */
        rc = gpio_shdn_init(inst);
        if (rc == 0) {
            sleepSpec.tv_sec = UART_SHDN_RESET_TIME_SEC;
            sleepSpec.tv_nsec = UART_SHDN_RESET_TIME_NSEC;
            nanosleep(&sleepSpec, NULL);
        }
    }

    return rc;
}

/***************************************************************************//**
 * Terminates GPIO
 *******************************************************************************/
int sxm_hw_gpio_term(const LinuxGPIOHALInstance *inst) {
    int rc;
    rc = gpio_export(GPIO_ACT_UNEXPORT, inst->powerPin);
    if (rc == 0) {
        gpio_export(GPIO_ACT_UNEXPORT, inst->resetPin);
    }
    return rc;
}

/***************************************************************************//**
 * This functions performs SAT receiver power up sequence with required timings
 *******************************************************************************/
int linux_gpio_powerup(const LinuxGPIOHALInstance *inst) {
    int rc;

    rc = gpio_shdn_process(inst, GPIO_SHDN_PWRUP);
    if (rc == 0) {
        struct timespec sleepSpec;
        sleepSpec.tv_sec = UART_SHDN_RESET_TIME_SEC;
        sleepSpec.tv_nsec = UART_SHDN_RESET_TIME_NSEC;
        nanosleep(&sleepSpec, NULL);

        rc = gpio_reset_process(inst, GPIO_RESET_HIGH);
        if (rc == 0) {
            sleepSpec.tv_sec = UART_RESET_CONTINUE_TIME_SEC;
            sleepSpec.tv_nsec = UART_RESET_CONTINUE_TIME_NSEC;
            nanosleep(&sleepSpec, NULL);
        }
    }

    return rc;
}

/***************************************************************************//**
 * This functions performs SAT receiver power down sequence with required timings
 * \param[in] inst HAL instance
 *******************************************************************************/
int linux_gpio_powerdown(const LinuxGPIOHALInstance *inst) {
    int rc;

    rc = gpio_reset_process(inst, GPIO_RESET_LOW);
    if (rc == 0) {
        struct timespec sleepSpec;

        sleepSpec.tv_sec = UART_SHDN_RESET_TIME_SEC;
        sleepSpec.tv_nsec = UART_SHDN_RESET_TIME_NSEC;
        nanosleep(&sleepSpec, NULL);

        rc = gpio_shdn_process(inst, GPIO_SHDN_PWRDWN);
        if (rc == 0) {
            sleepSpec.tv_sec = UART_RESET_CONTINUE_TIME_SEC;
            sleepSpec.tv_nsec = UART_RESET_CONTINUE_TIME_NSEC;
            nanosleep(&sleepSpec, NULL);
        }
    }

    return rc;
}

/** @} */
