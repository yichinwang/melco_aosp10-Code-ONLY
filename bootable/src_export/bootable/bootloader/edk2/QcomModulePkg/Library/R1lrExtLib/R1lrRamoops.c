/*
 * Copyright (c) 2021, Mitsubishi Electric Corp. All rights reserved.
*/

#include "AutoGen.h"
#include <string.h>
#include <Uefi.h>
#include <Base.h>
#include <Library/UefiBootServicesTableLib.h>
#include <Library/DebugLib.h>
#include <Protocol/EFIPmicPon.h>
#include <Protocol/Cpu.h>
#include "R1lrRamoops.h"

#define RAMOOPS_ADDRESS (0xa2a00000)
#define RAMOOPS_SIZE (0x100000)

STATIC EFI_STATUS
IsWarmBoot (BOOLEAN *warmStatus)
{
  EFI_QCOM_PMIC_PON_PROTOCOL *PonProtocol;
  EFI_STATUS Status;

  Status = gBS->LocateProtocol (&gQcomPmicPonProtocolGuid, NULL, (VOID **)&PonProtocol);
  if (EFI_ERROR (Status)) {
    DEBUG ((EFI_D_ERROR, "Error locating the reset reason protocol\n"));
    return Status;
  }
  Status = PonProtocol->WarmResetStatus(0, warmStatus);
  if (EFI_ERROR (Status)) {
    DEBUG ((EFI_D_ERROR, "Error calling WarmResetStatus\n"));
    return Status;
  }
  return Status;
}

EFI_STATUS
R1lrRamoopsClean (VOID)
{
  EFI_STATUS Status;
  BOOLEAN WarmBoot;
  EFI_CPU_ARCH_PROTOCOL  *Cpu;

  Status = IsWarmBoot (&WarmBoot);
  if (EFI_ERROR (Status))
    return EFI_PROTOCOL_ERROR;
  if (WarmBoot) {
    DEBUG ((EFI_D_INFO, "Warm boot\n"));
  } else {
    DEBUG ((EFI_D_INFO, "Cold boot\n"));
    Status = gBS->LocateProtocol (&gEfiCpuArchProtocolGuid, NULL, (VOID **)&Cpu);
    if (EFI_ERROR (Status)) {
      DEBUG ((EFI_D_ERROR, "Error locating CPU ARCH protocol\n"));
      return EFI_PROTOCOL_ERROR;
    }
    Status = Cpu->SetMemoryAttributes (Cpu, RAMOOPS_ADDRESS, RAMOOPS_SIZE, EFI_MEMORY_WT);
    if (EFI_ERROR (Status)) {
      DEBUG ((EFI_D_ERROR, "Error SetMemoryAttributes\n"));
      return Status;
    }
    memset((void *)RAMOOPS_ADDRESS, 0, RAMOOPS_SIZE);
  }
  return EFI_SUCCESS;
}

