/** @file
  R1L Refresh extension library - hardware identification.

  Copyright (C) 2021, Mitsubishi Electric Corporation. All rights reserved.
**/

#include <Uefi.h>
#include <Protocol/EFITlmm.h>
#include <Library/DebugLib.h>

#include <Library/R1lrExtLib.h>
#include <Library/R1lrHwId.h>
#include <Library/R1lrMeDevinfo.h>

#include "InternalR1lrExtLib.h"

#define TLMM_GPIO_HWID  {30, 31, 42, 46, 49, 77, 73, 79, 6, 121}

#define FULL_OPTION_G80_HWID          0x00
#define FULL_OPTION_G81_HWID_VARIANT  0x3e
#define FULL_OPTION_G82_HWID_VARIANT  0x3f

#define ARRAY_SIZE(arr) (sizeof(arr) / sizeof((arr)[0]))

STATIC UINT32  mRawHwId = R1LR_HWID_VALUE_UNKNOWN;
STATIC UINT32  mHwId = R1LR_HWID_VALUE_UNKNOWN;

STATIC
BOOLEAN
EFIAPI
R1lrIsFullOptionHw (
  IN UINT32  HwId
  )
{
   if (HwId == FULL_OPTION_G80_HWID ||
       R1LR_HWID_VARIANT(HwId) == FULL_OPTION_G81_HWID_VARIANT ||
       R1LR_HWID_VARIANT(HwId) == FULL_OPTION_G82_HWID_VARIANT) {
     return TRUE;
   }

  return FALSE;
}

UINT32
EFIAPI
R1lrGetHwId (
  VOID
  )
{
   return mHwId;
}


UINT32
EFIAPI
R1lrGetRawHwId (
  VOID
  )
{
   return mRawHwId;
}

EFI_STATUS
EFIAPI
R1lrOverrideRawHwId (
  IN UINT32  HwId
  )
{
  EFI_STATUS Status = EFI_SUCCESS;
  UINT32 RawHwId = R1lrGetRawHwId ();

  if ((HwId >= R1LR_HWID_VALUE_MIN && HwId <= R1LR_HWID_VALUE_MAX) ||
      HwId == R1LR_HWID_VALUE_UNKNOWN) {
    Status = R1lrMeDevinfoWriteBootHwId (HwId);
    if (EFI_ERROR (Status)) {
      DEBUG ((EFI_D_ERROR, "Failed to write %s %a sub-partition: hwid, %r\n",
              ME_DEVINFO_PARTITION_NAME, BOOT_SIGNATURE, Status));
    } else {
      if (HwId == R1LR_HWID_VALUE_UNKNOWN) {
        mHwId = RawHwId;
      } else {
        mHwId = HwId;
      }
    }
  } else {
    Status = EFI_INVALID_PARAMETER;

    DEBUG ((EFI_D_ERROR, "Failed to override raw HWID by HWID 0x%03x, %r\n",
            HwId, Status));
  }

  return Status;
}

STATIC
EFI_STATUS
EFIAPI
R1lrInitGpioRawHwId (
  OUT UINT32  *HwId
  )
{
  EFI_STATUS Status = EFI_SUCCESS;
  UINT32 HwIdGpio[] = TLMM_GPIO_HWID;
  UINT32 HwIdValue = 0;
  UINTN Bit = 0;
  UINT32 GpioConfig = 0;
  UINT32 GpioValue = 0;

  for (Bit = 0; Bit < ARRAY_SIZE (HwIdGpio); Bit++) {
    GpioConfig = EFI_GPIO_CFG (HwIdGpio[Bit], 0, GPIO_INPUT,
                               GPIO_PULL_DOWN, GPIO_2MA);
    GpioValue = 0;

    Status = gTlmm->ConfigGpio (GpioConfig, TLMM_GPIO_ENABLE);
    if (EFI_ERROR (Status))
      break;

    Status = gTlmm->GpioIn (GpioConfig, &GpioValue);
    if (EFI_ERROR (Status))
      break;

    HwIdValue |= (GpioValue << Bit);
  }

  if (!EFI_ERROR (Status)) {
    *HwId = HwIdValue;
  }

  return Status;
}

STATIC
VOID
EFIAPI
R1lrInitDefaultRawHwId (
  OUT UINT32  *HwId
  )
{
  *HwId = R1LR_HWID(R1LR_HWID_VARIANT_DEFAULT, R1LR_HWID_VERSION_DEFAULT);
}

VOID
EFIAPI
R1lrHwIdInit (
  VOID
  )
{
  EFI_STATUS Status = EFI_SUCCESS;
  UINT32 RawHwId = R1LR_HWID_VALUE_UNKNOWN;
  UINT32 HwId = R1LR_HWID_VALUE_UNKNOWN;
  R1LR_ME_DEVINFO_BOOT MeDevinfoBoot = {0};

  Status = R1lrInitGpioRawHwId (&RawHwId);
  if (EFI_ERROR (Status)) {
    DEBUG ((EFI_D_ERROR, "Failed to init GPIO raw HWID, %r\n", Status));
    DEBUG ((EFI_D_ERROR, "Use default HWID to continue\n"));
    R1lrInitDefaultRawHwId(&RawHwId);
  }

  mRawHwId = RawHwId;

  DEBUG ((EFI_D_INFO, "Raw HWID: 0x%03x (variant: 0x%03x, sample version: 0x%03x)\n",
          RawHwId, R1LR_HWID_VARIANT(RawHwId), R1LR_HWID_VERSION(RawHwId)));

  HwId = RawHwId;

  if (R1lrIsFullOptionHw (RawHwId)) {
    Status = R1lrMeDevinfoReadBoot (&MeDevinfoBoot);
    if (!EFI_ERROR (Status)) {
      if (MeDevinfoBoot.HwId != R1LR_HWID_VALUE_UNKNOWN) {
        if (MeDevinfoBoot.HwId >= R1LR_HWID_VALUE_MIN &&
            MeDevinfoBoot.HwId <= R1LR_HWID_VALUE_MAX) {
          HwId = MeDevinfoBoot.HwId;

          DEBUG ((EFI_D_VERBOSE, "Override raw HWID 0x%03x by %s %a HWID 0x%03x\n",
                  RawHwId, ME_DEVINFO_PARTITION_NAME, BOOT_SIGNATURE,
                  MeDevinfoBoot.HwId));
        } else {
          Status = EFI_INVALID_PARAMETER;

          DEBUG ((EFI_D_ERROR, "Failed to apply %s %a HWID 0x%03x, %r\n",
                  ME_DEVINFO_PARTITION_NAME, BOOT_SIGNATURE,
                  MeDevinfoBoot.HwId, Status));
        }
      } else {
        DEBUG ((EFI_D_VERBOSE, "%s %a HWID is not set\n",
                ME_DEVINFO_PARTITION_NAME, BOOT_SIGNATURE));
      }
    } else {
      DEBUG ((EFI_D_ERROR, "Failed to read %s %a sub-partition, %r\n",
              ME_DEVINFO_PARTITION_NAME, BOOT_SIGNATURE, Status));
    }

    if (EFI_ERROR (Status)) {
      DEBUG ((EFI_D_ERROR, "Failed to override raw HWID by %s %a HWID\n",
              ME_DEVINFO_PARTITION_NAME, BOOT_SIGNATURE));
    }
  }

  mHwId = HwId;

  DEBUG ((EFI_D_INFO, "HWID: 0x%03x (variant: 0x%03x, sample version: 0x%03x)\n",
          HwId, R1LR_HWID_VARIANT(HwId), R1LR_HWID_VERSION(HwId)));
}
