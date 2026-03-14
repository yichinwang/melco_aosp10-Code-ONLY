/** @file
  R1L Refresh extension library - cyclic reboot detection.

  Copyright (C) 2021, Mitsubishi Electric Corporation. All rights reserved.
**/

#include <Uefi.h>
#include <Library/DebugLib.h>

#include <Library/R1lrCyclicReboot.h>
#include <Library/R1lrMeDevinfo.h>

#include "InternalR1lrExtLib.h"

#define CYCLIC_REBOOT_MAX_COUNT  600

STATIC
UINT32
EFIAPI
R1lrUpdateStartupCounter (
  IN BOOLEAN  ResetBeforeUpdate
  )
{
  EFI_STATUS Status = EFI_SUCCESS;
  R1LR_ME_DEVINFO_BOOT MeDevinfoBoot = {0};

  Status = R1lrMeDevinfoReadBoot (&MeDevinfoBoot);
  if (EFI_ERROR (Status)) {
    DEBUG ((EFI_D_ERROR, "Failed to read %s %a sub-partition, %r\n",
            ME_DEVINFO_PARTITION_NAME, BOOT_SIGNATURE, Status));
  }

  if (ResetBeforeUpdate)
    MeDevinfoBoot.StartupCounter = 0;

  if (MeDevinfoBoot.StartupCounter > 0) {
    DEBUG ((EFI_D_WARN, "%s %a sub-partition: startup counter %u\n",
            ME_DEVINFO_PARTITION_NAME, BOOT_SIGNATURE,
	    MeDevinfoBoot.StartupCounter));
  }

  if (MeDevinfoBoot.StartupCounter < CYCLIC_REBOOT_MAX_COUNT) {
    MeDevinfoBoot.StartupCounter++;

    Status = R1lrMeDevinfoWriteBootStartupCounter (MeDevinfoBoot.StartupCounter);
    if (EFI_ERROR (Status)) {
      DEBUG ((EFI_D_ERROR,
              "Failed to write %s %a sub-partition (startup counter), %r\n",
              ME_DEVINFO_PARTITION_NAME, BOOT_SIGNATURE, Status));
    }
  }

  return MeDevinfoBoot.StartupCounter;
}

BOOLEAN
EFIAPI
R1lrCheckCyclicReboot (
  VOID
  )
{
  UINT32 StartupCounter = 0;

  DEBUG ((EFI_D_VERBOSE,
         "Update startup counter and check cyclic reboot condition\n"));

  StartupCounter = R1lrUpdateStartupCounter (FALSE);
  return StartupCounter < CYCLIC_REBOOT_MAX_COUNT ? FALSE : TRUE ;
}

VOID
EFIAPI
R1lrResetStartupCounter (
  VOID
  )
{
  DEBUG ((EFI_D_VERBOSE, "Reset startup counter to zero\n"));
  R1lrUpdateStartupCounter (TRUE);
}
