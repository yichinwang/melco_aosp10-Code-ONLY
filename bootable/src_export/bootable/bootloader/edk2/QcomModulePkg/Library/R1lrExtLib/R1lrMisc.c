/** @file
  R1L Refresh extension library - miscelanious.

  Copyright (C) 2021, Mitsubishi Electric Corporation. All rights reserved.
**/

#include <Uefi.h>
#include <Protocol/EFIPmicPwrOn.h>
#include <Protocol/EFITlmm.h>
#include <Protocol/EFIRamPartition.h>
#include <Library/BootLinux.h>
#include <Library/DebugLib.h>
#include <Library/PrintLib.h>

#include <Library/R1lrExtLib.h>
#include <Library/R1lrMisc.h>
#include <Library/R1lrMeDevinfo.h>
#include <Library/R1lrDisplay.h>
#include <Library/Board.h>

#include "InternalR1lrExtLib.h"

#define PM_PWRON_WDOG_S1_TIMER_SEC   1
#define PM_PWRON_WDOG_S2_TIMER_SEC   1

#define TLMM_GPIO_SERIAL_LOG_ON_OFF  40

#define BYTES_TO_GB_SHIFT 30
#define LPDDR4_DENSITY_4GB 4
#define LPDDR4_DENSITY_6GB 6

EFI_STATUS
EFIAPI
R1lrPrepareBootLinux (
  BootInfo  *Info
  )
{
  EFI_STATUS Status = EFI_SUCCESS;

  Status = gPmicPwrOn->WdogEnable (0, FALSE);
  if (EFI_ERROR (Status)) {
    DEBUG ((EFI_D_ERROR, "Failed to enable watchdog, %r\n",
            Status));
    return Status;
  }

  if (!Info->BootIntoRecovery) {
    Status = gPmicPwrOn->WdogCfg (0,
                                  PM_PWRON_WDOG_S1_TIMER_SEC,
                                  PM_PWRON_WDOG_S2_TIMER_SEC,
                                  EFI_PM_PWRON_RESET_CFG_NORMAL_SHUTDOWN);
    if (EFI_ERROR (Status)) {
      DEBUG ((EFI_D_ERROR, "Failed to configure watchdog, %r\n",
              Status));
      return Status;
    }

    Status = gPmicPwrOn->WdogEnable (0, TRUE);
    if (EFI_ERROR (Status)) {
      DEBUG ((EFI_D_ERROR, "Failed to enable watchdog, %r\n",
              Status));
      return Status;
    }
  }

  return Status;
}

BOOLEAN
EFIAPI
R1lrIsSerialLogOn (
  VOID
  )
{
  EFI_STATUS Status = EFI_SUCCESS;
  UINT32 GpioValue = 0;
  UINT32 GpioConfig = 0;

  GpioConfig = EFI_GPIO_CFG (TLMM_GPIO_SERIAL_LOG_ON_OFF, 0, GPIO_INPUT,
                             GPIO_PULL_UP, GPIO_2MA);

  Status = gTlmm->ConfigGpio (GpioConfig, TLMM_GPIO_ENABLE);
  if (EFI_ERROR (Status)) {
    DEBUG ((EFI_D_ERROR, "Failed to configure SERIAL_LOG_ON_OFF GPIO, %r\n",
            Status));
    return FALSE;
  }

  Status = gTlmm->GpioIn(GpioConfig, &GpioValue);
  if (EFI_ERROR (Status)) {
    DEBUG ((EFI_D_ERROR, "Failed to get SERIAL_LOG_ON_OFF GPIO level, %r\n",
            Status));
    return FALSE;
  }

  DEBUG ((EFI_D_VERBOSE, "SERIAL_LOG_ON_OFF GPIO level is %d\n",
          GpioValue));

  if (GpioValue == GPIO_LOW_VALUE) {
    return TRUE;
  }

  return FALSE;
}

STATIC
EFI_STATUS
GetMemArg (
  UINT32  *MemArg
  )
{
  EFI_STATUS Status = EFI_SUCCESS;
  EFI_RAMPARTITION_PROTOCOL *pRamPartProtocol = NULL;
  UINT64 SDRamSize = 0;
  UINT32 LPDDR4Density = 0;

  if (!MemArg) {
    return EFI_INVALID_PARAMETER;
  }

  Status = gBS->LocateProtocol (&gEfiRamPartitionProtocolGuid, NULL,
                                (VOID **)&pRamPartProtocol);
  if (EFI_ERROR (Status) || (pRamPartProtocol == NULL)) {
    DEBUG ((EFI_D_ERROR,
            "Locate EFI_RAMPARTITION_Protocol failed, Status =  (0x%x)\n",
                                                                  Status));
    return EFI_NOT_FOUND;
  }

  Status = pRamPartProtocol->GetInstalledSDRAMMemory (pRamPartProtocol, &SDRamSize);
  if (EFI_ERROR (Status)) {
    DEBUG ((EFI_D_ERROR, "Error at GetInstalledSDRAMMemory, Status %r\n", Status));
    return Status;
  }

  SDRamSize >>= BYTES_TO_GB_SHIFT;

  if (SDRamSize == 0) {
    DEBUG ((EFI_D_ERROR, "Failed get SDRamSizeGB=%u. Status %r\n",
                                              SDRamSize, EFI_UNSUPPORTED));
    return EFI_UNSUPPORTED;
  }

  Status = R1lrMeDevinfoReadLpddr4Density (&LPDDR4Density);
  if (EFI_ERROR (Status)) {
    DEBUG ((EFI_D_ERROR, "Failed read Lpddr4Density, Status: %r\n", Status));
    return Status;
  }

  if (LPDDR4Density <= SDRamSize &&
      (LPDDR4Density == LPDDR4_DENSITY_4GB ||
          LPDDR4Density == LPDDR4_DENSITY_6GB)) {
    DEBUG ((EFI_D_INFO, "Matched Lpddr4Density=%u\n", LPDDR4Density));
    *MemArg = LPDDR4Density;
    Status = EFI_SUCCESS;
  } else {
    DEBUG ((EFI_D_ERROR,
            "Failed matching Lpddr4Density=%u, SDRamSizeGB=%u\n",
                                        LPDDR4Density, SDRamSize));
    Status = EFI_INVALID_PARAMETER;
  }

  return Status;
}

EFI_STATUS
EFIAPI
R1lrGetMiscDataCmdline (
     OUT VOID   *CmdLine,
  IN OUT UINTN  *CmdLineLen
  )
{
  EFI_STATUS Status = EFI_SUCCESS;
  UINTN Size = 0;
  UINT32  MemArg = 0;
  UINTN BufferSize = *CmdLineLen;

  *CmdLineLen = 0;
  /* Add Mem arg option to command line */
  Status = GetMemArg (&MemArg);
  if (EFI_ERROR (Status)) {
    DEBUG ((EFI_D_ERROR,
            "Error on get RAM size. Status %r\n", Status));
    MemArg = 0;
  }

  if (MemArg) {
    DEBUG ((EFI_D_VERBOSE, "Add CmdLine option mem=%u\n", MemArg));
    Size = AsciiSPrint (CmdLine, BufferSize, " mem=%dG", MemArg);
    *CmdLineLen = Size;
  }

  if (*CmdLineLen == BufferSize)
    return EFI_BUFFER_TOO_SMALL;

  /* Add display misc arg to command line */
  Size = BufferSize - *CmdLineLen;
  Status = R1lrDisplayGetMiscCmdline (CmdLine + *CmdLineLen, &Size);
  if (EFI_ERROR (Status)) {
    DEBUG ((EFI_D_ERROR,
            "Error on get display misc cmdline. Status %r\n", Status));
  } else {
    *CmdLineLen += Size;
  }

  return EFI_SUCCESS;
}
