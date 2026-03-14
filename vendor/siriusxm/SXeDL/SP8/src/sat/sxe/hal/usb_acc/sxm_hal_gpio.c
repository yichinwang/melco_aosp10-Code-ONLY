/************************************************************************
 *                                                                      *
 *            SXM_HAL_GPIO.C                                            *
 *            ==================                                        *
 *                                                                      *
 *                                 Copyright 2014 Sirius XM Radio, Inc. *
 *                                                 All Rights Reserved. *
 *               Licensed Materials - Property of Sirius XM Radio, Inc. *
 *                                                                      *
 *    Control Handler for Radio with reset, and pin remapping           *
 *    This uses the DTR/RTS pins to control a module or mimosa          *
 *                                                                      *
 ************************************************************************/
#include <time.h>
#include "sxm_hal_options.h"

/*******************************************************************************
*
* Function    : sxm_hw_gpio_init
*
* Description : 
*
* Parameters  : none
*
* Returns     : none
*
*******************************************************************************/
void sxm_hw_gpio_init(void) {
    int result = SXM_HAL_EXIT_FAIL;
    struct timespec sleepSpec;

    do {
        SXM_HAL_DEBUG("put the board in reset and remove power");

        result = sxm_hal_hw_set_signal(SXM_HAL_DTR, 1);

        if (SXM_HAL_EXIT_OK != result)
        {
            SXM_HAL_ERROR("sxm_hw_gpio_init(): setting signal failed: DTR 1");
            break;
        }

        result = sxm_hal_hw_set_signal(SXM_HAL_RTS, 1);

        if (SXM_HAL_EXIT_OK != result)
        {
            SXM_HAL_ERROR("sxm_hw_gpio_init(): setting signal failed: RTS 1");
            break;
        }

        sleepSpec.tv_sec = UART_SHDN_RESET_TIME_SEC;
        sleepSpec.tv_nsec = UART_SHDN_RESET_TIME_NSEC;
        nanosleep(&sleepSpec, NULL);

        SXM_HAL_DEBUG("sxm_hw_gpio_init(): success");
    } while (0);

    return;
}


/*******************************************************************************
*
* Function    :  sxm_hal_hw_powerdown

* Description :  This functions performs SAT receiver power down sequence with required timings
*
* Parameters  :  None
*
* Returns     :  None
*
*
*******************************************************************************/
void sxm_hal_hw_powerdown(void) {
    struct timespec sleepSpec;

    SXM_HAL_DEBUG("sxm_hal_gpio_powerdown");

    sxm_hal_hw_set_signal(SXM_HAL_DTR, 1);    //reset
    sleepSpec.tv_sec = UART_SHDN_RESET_TIME_SEC;
    sleepSpec.tv_nsec = UART_SHDN_RESET_TIME_NSEC;
    nanosleep(&sleepSpec, NULL);

    sxm_hal_hw_set_signal(SXM_HAL_RTS, 1);    //shdn
    sleepSpec.tv_sec = UART_RESET_CONTINUE_TIME_SEC;
    sleepSpec.tv_nsec = UART_RESET_CONTINUE_TIME_NSEC;
    nanosleep(&sleepSpec, NULL);
}

/*******************************************************************************
*
* Function    :  sxm_hal_hw_powerup

* Description :  This functions performs SAT receiver power up sequence with required timings
*
* Parameters  :  None
*
* Returns     :  None
*
*
*******************************************************************************/
void sxm_hal_hw_powerup(void) {
    struct timespec sleepSpec;

    SXM_HAL_DEBUG("sxm_hal_gpio_powerup");

    sxm_hal_hw_set_signal(SXM_HAL_RTS, 0);    //shdn
    sleepSpec.tv_sec = UART_SHDN_RESET_TIME_SEC;
    sleepSpec.tv_nsec = UART_SHDN_RESET_TIME_NSEC;
    nanosleep(&sleepSpec, NULL);

    sxm_hal_hw_set_signal(SXM_HAL_DTR, 0);    //reset
    sleepSpec.tv_sec = UART_RESET_CONTINUE_TIME_SEC;
    sleepSpec.tv_nsec = UART_RESET_CONTINUE_TIME_NSEC;
    nanosleep(&sleepSpec, NULL);
}

/*******************************************************************************
*
* Function    :  sxm_hw_gpio_term

* Description :  
*
* Parameters  :  None
*
*
* Returns     :  None
*
*
*******************************************************************************/
void sxm_hw_gpio_term(void) {
}
