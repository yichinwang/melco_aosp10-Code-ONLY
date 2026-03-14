/** @file
  R1L Refresh extension library.

  Copyright (C) 2021, Mitsubishi Electric Corporation. All rights reserved.
**/

#include <Uefi.h>
#include <Protocol/EFIPmicGpio.h>
#include <Protocol/EFIPmicPwrOn.h>
#include <Protocol/EFITlmm.h>
#include <Library/DebugLib.h>
#include <Library/UefiBootServicesTableLib.h>

#include <Library/R1lrExtLib.h>

EFI_QCOM_PMIC_GPIO_PROTOCOL  *gPmicGpio = NULL;
EFI_QCOM_PMIC_PWRON_PROTOCOL *gPmicPwrOn = NULL;
EFI_TLMM_PROTOCOL  *gTlmm = NULL;

RETURN_STATUS
EFIAPI
R1lrExtLibConstructor (
  VOID
  )
{
  EFI_STATUS Status = EFI_SUCCESS;

  Status = gBS->LocateProtocol(&gQcomPmicGpioProtocolGuid, NULL,
                               (VOID **) &gPmicGpio);
  if (EFI_ERROR (Status)) {
    DEBUG ((EFI_D_ERROR,
            "Failed to locate QcomPmicGpioProtocol for R1lrExtLib, %r\n",
            Status));
    return Status;
  }

  Status = gBS->LocateProtocol(&gQcomPmicPwrOnProtocolGuid, NULL,
                               (VOID **) &gPmicPwrOn);
  if (EFI_ERROR (Status)) {
    DEBUG ((EFI_D_ERROR,
            "Failed to locate QcomPmicPwrOnProtocol for R1lrExtLib, %r\n",
            Status));
    return Status;
  }

  Status = gBS->LocateProtocol(&gQcomTlmmGpioProtocolGuid, NULL,
                               (VOID **) &gTlmm);
  if (EFI_ERROR (Status)) {
    DEBUG ((EFI_D_ERROR,
            "Failed to locate QcomTlmmGpioProtocol for R1lrExtLib, %r\n",
            Status));
    return Status;
  }

  return EFI_SUCCESS;
}
