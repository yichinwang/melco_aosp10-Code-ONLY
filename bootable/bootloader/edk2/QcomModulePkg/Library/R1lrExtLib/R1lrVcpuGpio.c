/** @file
  R1L Refresh extension library - VCPU <--> MCPU GPIO communication.

  Copyright (C) 2021, Mitsubishi Electric Corporation. All rights reserved.
**/

#include <Uefi.h>
#include <Protocol/EFIPmicGpio.h>
#include <Protocol/EFIPmicPon.h>
#include <Library/DebugLib.h>
#include <Library/TimerLib.h>
#include <Library/UefiBootServicesTableLib.h>
#include <Library/ShutdownServices.h>

#include <Library/R1lrExtLib.h>
#include <Library/R1lrVcpuGpio.h>

#include "InternalR1lrExtLib.h"

#define PM_GPIO_NAVI_OFF_RDY   EFI_PM_GPIO_6
#define PM_GPIO_RECOVERY_MODE  EFI_PM_GPIO_7

#define VCPU_NOTIFY_RESET_POST_DELAY_US     (1000 * 1000)
#define VCPU_NOTIFY_SHUTDOWN_POST_DELAY_US  (1000 * 1000)

EFI_STATUS
EFIAPI
R1lrVcpuGpioSetNaviOffRdy (
  IN R1LR_GPIO_VALUE  GpioValue
  )
{
  EFI_STATUS Status = EFI_SUCCESS;

  Status = gPmicGpio->ConfigDigitalOutput (0, PM_GPIO_NAVI_OFF_RDY,
                                           EFI_PM_GPIO_OUT_BUFFER_CONFIG_CMOS,
                                           EFI_PM_GPIO_VIN0,
                                           EFI_PM_GPIO_SOURCE_GND,
                                           EFI_PM_GPIO_OUT_BUFFER_HIGH,
                                           !!GpioValue);
  if (EFI_ERROR (Status)) {
    DEBUG ((EFI_D_ERROR,
            "Failed to set NAVI_OFF_RDY GPIO level %d, %r\n",
            GpioValue, Status));
  } else {
    DEBUG ((EFI_D_VERBOSE, "Set NAVI_OFF_RDY GPIO level %d\n",
            GpioValue));
  }

  return Status;
}

EFI_STATUS
EFIAPI
R1lrVcpuGpioSetRecoveryMode (
  IN R1LR_GPIO_VALUE  GpioValue
  )
{
  EFI_STATUS Status = EFI_SUCCESS;

  Status = gPmicGpio->ConfigDigitalOutput (0, PM_GPIO_RECOVERY_MODE,
                                           EFI_PM_GPIO_OUT_BUFFER_CONFIG_CMOS,
                                           EFI_PM_GPIO_VIN0,
                                           EFI_PM_GPIO_SOURCE_GND,
                                           EFI_PM_GPIO_OUT_BUFFER_HIGH,
                                           !!GpioValue);
  if (EFI_ERROR (EFI_SUCCESS)) {
    DEBUG ((EFI_D_ERROR,
            "Failed to set RECOVERY_MODE GPIO level %d, %r\n",
            GpioValue, Status));
  } else {
    DEBUG ((EFI_D_VERBOSE, "Set RECOVERY_MODE GPIO level %d\n",
            GpioValue));
  }

  return Status;
}

EFI_STATUS
EFIAPI
R1lrVcpuGpioConfigWarmRB (
  IN BOOLEAN FollowWarmRB
  )
{
  EFI_STATUS Status = EFI_SUCCESS;

  Status = gPmicGpio->FollowWarmRBPinConfig (0, FollowWarmRB,
                                             PM_GPIO_NAVI_OFF_RDY);
  if (!EFI_ERROR (Status)) {
    Status = gPmicGpio->FollowWarmRBPinConfig (0, FollowWarmRB,
                                               PM_GPIO_RECOVERY_MODE);
  }
  if (EFI_ERROR (Status)) {
    DEBUG ((EFI_D_ERROR,
            "Failed to set follow warm rb config to %d, status: %r\n",
            FollowWarmRB, Status));
  } else {
    DEBUG ((EFI_D_VERBOSE,
            "Set follow warm rb config to %d\n", FollowWarmRB));
  }

  return Status;
}

VOID
EFIAPI
R1lrVcpuGpioNotifyReboot (
  IN UINT8  RebootReason
  )
{
  EFI_STATUS Status = EFI_SUCCESS;
  EFI_QCOM_PMIC_PON_PROTOCOL *PmicPonProtocol = NULL;

  Status = gBS->LocateProtocol (&gQcomPmicPonProtocolGuid, NULL,
                                (VOID **) &PmicPonProtocol);
  if (!EFI_ERROR (Status)) {
    Status = PmicPonProtocol->SetSpareReg (0,
                                           EFI_PM_PON_SOFT_SPARE,
                                           RebootReason << 1,
                                           0xFE);
    if (EFI_ERROR (Status)) {
      DEBUG ((EFI_D_ERROR, "Failed to set reboot reason, %r\n", Status));
    }
  } else {
    DEBUG ((EFI_D_ERROR, "Failed to locate QcomPmicPonProtocol, %r\n",
            Status));
  }

  if (RebootReason == EMERGENCY_DLOAD) {
    R1lrVcpuGpioConfigWarmRB (FALSE);
    R1lrVcpuGpioSetRecoveryMode (GPIO_VALUE_HIGH);
  } else {
    R1lrVcpuGpioConfigWarmRB (TRUE);
    R1lrVcpuGpioSetNaviOffRdy (GPIO_VALUE_LOW);
    R1lrVcpuGpioSetRecoveryMode (GPIO_VALUE_LOW);
  }
  MicroSecondDelay (VCPU_NOTIFY_RESET_POST_DELAY_US);
}

VOID
EFIAPI
R1lrVcpuGpioNotifyShutdown (
  VOID
  )
{
  R1lrVcpuGpioSetNaviOffRdy (GPIO_VALUE_LOW);
  R1lrVcpuGpioSetRecoveryMode(GPIO_VALUE_LOW);

  MicroSecondDelay(VCPU_NOTIFY_SHUTDOWN_POST_DELAY_US);
}
