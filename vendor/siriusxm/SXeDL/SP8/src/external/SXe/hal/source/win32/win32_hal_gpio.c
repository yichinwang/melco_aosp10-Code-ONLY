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

#include "win32_hal_options.h"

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
    //  put the board in reset and remove power
    if (win32_hw_set_signal(SXM_HAL_DTR, TRUE) != -1) {
        if (win32_hw_set_signal(SXM_HAL_RTS, TRUE) != -1) {
            Sleep(UART_SHDN_RESET_TIME_SEC * SXM_HAL_MILLISEC_PER_SEC + UART_SHDN_RESET_TIME_MSEC);
        }
    }
    return;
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
    return;
}

/************************************************************************
 *
 *            External Interface
 *            ==================
 *
 ************************************************************************/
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
    SXM_HAL_ENTER_API("");

    win32_hw_set_signal(SXM_HAL_DTR, TRUE);    //reset
    Sleep(UART_SHDN_RESET_TIME_SEC * SXM_HAL_MILLISEC_PER_SEC + UART_SHDN_RESET_TIME_MSEC);
    win32_hw_set_signal(SXM_HAL_RTS, TRUE);    //shdn
    Sleep(UART_RESET_CONTINUE_TIME_SEC * SXM_HAL_MILLISEC_PER_SEC + UART_RESET_CONTINUE_TIME_MSEC);

    SXM_HAL_LEAVE_API("");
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
    SXM_HAL_ENTER_API("");

    win32_hw_set_signal(SXM_HAL_RTS, FALSE);    //shdn
    Sleep(UART_SHDN_RESET_TIME_SEC * SXM_HAL_MILLISEC_PER_SEC + UART_SHDN_RESET_TIME_MSEC);
    win32_hw_set_signal(SXM_HAL_DTR, FALSE);    //reset
    Sleep(UART_RESET_CONTINUE_TIME_SEC * SXM_HAL_MILLISEC_PER_SEC + UART_RESET_CONTINUE_TIME_MSEC);

    SXM_HAL_LEAVE_API("");
}
