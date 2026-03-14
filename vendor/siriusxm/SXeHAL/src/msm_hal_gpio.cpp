/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "msm_hal_options.h"

#include <memory>

#include "sxmPowerController.h"
#include "CpuCom.h"
#include "Error.h"

using com::mitsubishielectric::ahu::cpucom::ICpuCom;
using com::mitsubishielectric::ahu::common::Error;

std::unique_ptr<SxmPowerController> g_sxmPowerController;

void sxm_hw_gpio_init(int is_first_start)
{
    SXM_HAL_ENTER_API("");

    g_sxmPowerController.reset(new SxmPowerController(ICpuCom::create()));
    // sxm module powered up by vcpu, skip this on first boot, is_first_start==1
    // but call init in all subsequent cases when reinitialization is required
    if (!is_first_start && g_sxmPowerController->initializeSXM() == Error::ERR_SUCCESS)
    {
        SXM_HAL_DEBUG("Initialized SXM power controler");
    }
    else if(is_first_start)
    {
        SXM_HAL_DEBUG("Initializing omitted, PowerUp unstead");
        sxm_hal_hw_powerup();
    }
    else
    {
        SXM_HAL_ERROR("Failed initializing SXM power controler");
    }

    SXM_HAL_LEAVE_API("");
}

void sxm_hw_gpio_term(void)
{
    SXM_HAL_ENTER_API("");

    g_sxmPowerController.reset(nullptr);

    SXM_HAL_LEAVE_API("");
}

void sxm_hal_hw_powerdown(void)
{
    SXM_HAL_ENTER_API("");

    if (g_sxmPowerController->powerDownSXM() == Error::ERR_SUCCESS)
    {
        SXM_HAL_DEBUG("Successful SXM powerDown process");
    }
    else
    {
        SXM_HAL_ERROR("Failed SXM powerDown process");
    }

    SXM_HAL_LEAVE_API("");
}

void sxm_hal_hw_powerup(void)
{
    SXM_HAL_ENTER_API("");

    if (g_sxmPowerController->powerUpSXM() == Error::ERR_SUCCESS)
    {
        SXM_HAL_DEBUG("Successful SXM power up process");
    }
    else
    {
        SXM_HAL_ERROR("Failed SXM power up process");
    }

    SXM_HAL_LEAVE_API("");
}
