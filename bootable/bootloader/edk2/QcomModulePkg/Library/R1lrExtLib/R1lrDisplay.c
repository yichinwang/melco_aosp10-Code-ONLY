/** @file
  R1L Refresh extension library - hardware identification.

  Copyright (C) 2021, Mitsubishi Electric Corporation. All rights reserved.
**/

#include <Uefi.h>
#include <Protocol/EFITlmm.h>
#include <Library/DebugLib.h>
#include <Library/PrintLib.h>

#include <Library/R1lrDisplay.h>
#include <Library/R1lrDeviceTree.h>
#include <Library/R1lrHwId.h>
#include <Library/R1lrMeDevinfo.h>

#include "InternalR1lrExtLib.h"

STATIC R1LR_DISPLAY  mR1lrDisplay = {0};
STATIC UINT32  mMdssPllSscPpm = 0;
STATIC CONST CHAR8 *DispFailReason = "unknown_failure";

STATIC
VOID
EFIAPI
R1lrSetDefaultAcsdConfiguration (
  IN VOID  *Dtb
  )
{
   mR1lrDisplay.Type = R1lrDisplayTypeAcsd;
   mR1lrDisplay.Width = 1024;
   mR1lrDisplay.Height = 768;
   mR1lrDisplay.MountAngle = 0;
}

STATIC
VOID
EFIAPI
R1lrSetDefaultDcsdConfiguration (
  IN VOID  *Dtb
  )
{
   mR1lrDisplay.Type = R1lrDisplayTypeDcsd;
   mR1lrDisplay.Width = 1920;
   mR1lrDisplay.Height = 1200;
   mR1lrDisplay.MountAngle = 0;
}

STATIC
EFI_STATUS
EFIAPI
R1lrReadGpioValue (
   IN VOID         *Dtb,
   IN CONST CHAR8  *Label,
   IN UINT32       Gpio,
  OUT UINT32       *Value
  )
{
  UINT32 GpioConfig = 0;
  EFI_STATUS Status = EFI_SUCCESS;

  GpioConfig = EFI_GPIO_CFG (Gpio, 0, GPIO_INPUT, GPIO_NO_PULL, GPIO_2MA);
  Status = gTlmm->ConfigGpio (GpioConfig, TLMM_GPIO_ENABLE);
  if (EFI_ERROR (Status)) {
    DEBUG ((EFI_D_ERROR, "Failed to configure %a GPIO, %r\n", Label, Status));
  } else {
    Status = gTlmm->GpioIn (GpioConfig, Value);
    if (EFI_ERROR (Status)) {
      DEBUG ((EFI_D_ERROR, "Failed to get %a GPIO value, %r\n", Label, Status));
    }
  }

  return Status;
}

EFI_STATUS
EFIAPI
R1lrDetectDisplay (
  IN VOID  *Dtb
  )
{
  EFI_STATUS Status = EFI_SUCCESS;
  UINT32 DetDispGpio = 0;
  UINT32 DetDispSizeValue = GPIO_LOW_VALUE;
  UINT32 DetDispTypeValue = GPIO_HIGH_VALUE;
  BOOLEAN IsAcsdPanelEnabled = R1lrDtbIsAcsdPanelEnabled (Dtb);
  BOOLEAN IsDcsdPanelEnabled = R1lrDtbIsDcsdSerEnabled (Dtb);
  R1LR_ME_DEVINFO_DISPLAY MeDevinfoDisplay = {0};
  CHAR8 *DispConfDesc = "DTB default";
  CHAR8 *DispSrcDrvIc = "";

  if (IsAcsdPanelEnabled && !IsDcsdPanelEnabled) {
    R1lrSetDefaultAcsdConfiguration (Dtb);

    Status = R1lrDtbGetDetDispSizeGpio (Dtb, &DetDispGpio);
    if (!EFI_ERROR (Status)) {
      Status = R1lrReadGpioValue (Dtb, "DET_DISP_SIZE", DetDispGpio,
                                  &DetDispSizeValue);
      if (!EFI_ERROR (Status)) {
        if (DetDispSizeValue == GPIO_HIGH_VALUE) {
          mR1lrDisplay.Width = 1280;
        } else {
          mR1lrDisplay.Width = 1024;
        }
        DispConfDesc = "HW detected";
      } else {
        DEBUG ((EFI_D_ERROR, "Failed to detect display size\n"));
      }
    } else {
      DEBUG ((EFI_D_INFO, "Display size detection is not supported\n"));
    }

    Status = R1lrDtbGetDetDispTypeGpio (Dtb, &DetDispGpio);
    if (!EFI_ERROR (Status)) {
      Status = R1lrReadGpioValue (Dtb, "DET_DISP_TYPE", DetDispGpio,
                                  &DetDispTypeValue);
      if (!EFI_ERROR (Status)) {
        if (mR1lrDisplay.Width == 1024) {
          if (DetDispTypeValue == GPIO_HIGH_VALUE) {
            DispSrcDrvIc = "Himax";
          } else {
            mMdssPllSscPpm = 2000;
            DispSrcDrvIc = "Novatek";
          }

          DEBUG ((EFI_D_INFO, "Display source driver IC (HW detected): %a\n",
                  DispSrcDrvIc));
        }
      } else {
        DEBUG ((EFI_D_ERROR, "Failed to detect display type\n"));
      }
    } else {
      DEBUG ((EFI_D_INFO, "Display type detection is not supported\n"));
    }

    /*
     * Display size and type detection support depends on HW variant and
     * version. In case one or both are not supported continue to boot the
     * system with the default ACSD and MDSS PLL configuration.
     */
    Status = EFI_SUCCESS;

    DEBUG ((EFI_D_INFO, "Display configuration (%a): ACSD %dx%d, Mount angle %d\n",
            DispConfDesc, mR1lrDisplay.Width, mR1lrDisplay.Height,
            mR1lrDisplay.MountAngle));

  } else if (!IsAcsdPanelEnabled && IsDcsdPanelEnabled) {
    R1lrSetDefaultDcsdConfiguration (Dtb);

    Status = R1lrMeDevinfoReadDisplay (&MeDevinfoDisplay);
    if (Status == EFI_NOT_FOUND) {
      DEBUG ((EFI_D_WARN, "Failed to find %s %a sub-partition\n",
              ME_DEVINFO_PARTITION_NAME, DISPLAY_SIGNATURE));
      DispFailReason = "failed_find";
    } else if (EFI_ERROR (Status)) {
      DEBUG ((EFI_D_ERROR, "Failed to read %s %a sub-partition\n",
              ME_DEVINFO_PARTITION_NAME, DISPLAY_SIGNATURE));
      DispFailReason = "failed_read";
    }

    if (!EFI_ERROR (Status)) {
      if (MeDevinfoDisplay.Type == R1lrDisplayTypeDcsd) {
        mR1lrDisplay.Type = MeDevinfoDisplay.Type;
        mR1lrDisplay.Width = MeDevinfoDisplay.Width;
        mR1lrDisplay.Height = MeDevinfoDisplay.Height;
        mR1lrDisplay.MountAngle = MeDevinfoDisplay.MountAngle;

        DispConfDesc = "me-devinfo";
        DispFailReason = "applied";
      } else {
        DEBUG ((EFI_D_ERROR, "%s %a sub-partition: invalid display type %u\n",
                ME_DEVINFO_PARTITION_NAME, DISPLAY_SIGNATURE,
                MeDevinfoDisplay.Type));
        DispFailReason = "invalid";
      }
    } else {
      /*
       * It is expected condition when me-devinfo display sub-partition
       * is not found. Also me-devinfo data can be corrupted. In this case
       * continue with the default DCSD configuration to boot the system,
       * so DCSD daemon detect display type and create me-devinfo display
       * sub-partition or update it with the correct data.
       */
      Status = EFI_SUCCESS;
    }

    DEBUG ((EFI_D_INFO, "Display configuration (%a): DCSD %dx%d, Mount angle %d\n",
            DispConfDesc, mR1lrDisplay.Width, mR1lrDisplay.Height,
            mR1lrDisplay.MountAngle));
  } else {
    DEBUG ((EFI_D_ERROR,
            "Unsupported display configuration in DT: ACSD is %a, DCSD is %a\n",
            IsAcsdPanelEnabled ? "enabled" : "disabled",
            IsDcsdPanelEnabled ? "enabled" : "disabled"));
    DispFailReason = "invalid_dt_cfg";

    return EFI_UNSUPPORTED;
  }

  mR1lrDisplay.IsValid = TRUE;

  return Status;
}

EFI_STATUS
EFIAPI
R1lrGetDisplayCmdline (
     OUT VOID   *CmdLine,
  IN OUT UINTN  *CmdLineLen
  )
{
  CHAR8 *DisplayTypeName = NULL;
  UINTN Size = 0;

  if (!mR1lrDisplay.IsValid) {
    DEBUG ((EFI_D_ERROR, "Invalid display data\n"));
    return EFI_INVALID_PARAMETER;
  }

  switch (mR1lrDisplay.Type) {
  case R1lrDisplayTypeAcsd:
    DisplayTypeName = "acsd";
    break;
  case R1lrDisplayTypeDcsd:
    DisplayTypeName = "dcsd";
    break;
  default:
    DEBUG ((EFI_D_ERROR, "Invalid display type: %d\n", mR1lrDisplay.Type));
    return EFI_INVALID_PARAMETER;
  }

  Size = AsciiSPrint (CmdLine, *CmdLineLen, " msm_drm.dsi_display0=%a-%dx%d:",
                      DisplayTypeName, mR1lrDisplay.Width, mR1lrDisplay.Height);
  *CmdLineLen = Size;

  return EFI_SUCCESS;
}

EFI_STATUS
EFIAPI
R1lrDisplayGetMdssPllCmdline (
     OUT VOID   *CmdLine,
  IN OUT UINTN  *CmdLineLen
  )
{
  UINTN Size = 0;

  if (!mR1lrDisplay.IsValid) {
    DEBUG ((EFI_D_ERROR, "Invalid display data\n"));
    return EFI_INVALID_PARAMETER;
  }

  if (mMdssPllSscPpm > 0) {
    Size = AsciiSPrint (CmdLine, *CmdLineLen, " pll_drv.ssc_ppm=%u",
                        mMdssPllSscPpm);
  }
  *CmdLineLen = Size;

  return EFI_SUCCESS;
}

EFI_STATUS
EFIAPI
R1lrDisplayGetMiscCmdline (
     OUT VOID   *CmdLine,
  IN OUT UINTN  *CmdLineLen
  )
{
  UINTN BufferSize = *CmdLineLen;
  UINTN Size = 0;
  CONST CHAR8 *DispParam = " sysc.me_devinfo_disp";

  *CmdLineLen = 0;

  if (mR1lrDisplay.Type == R1lrDisplayTypeAcsd)
    return EFI_SUCCESS;

  if (!mR1lrDisplay.IsValid) {
    Size = AsciiSPrint (CmdLine, BufferSize, "%a=%a", DispParam, DispFailReason);
    *CmdLineLen = Size;
    return EFI_SUCCESS;
  }

  Size = AsciiSPrint (CmdLine, BufferSize, "%a=%a:%dx%d", DispParam,
                        DispFailReason, mR1lrDisplay.Width, mR1lrDisplay.Height);
  *CmdLineLen = Size;

  return EFI_SUCCESS;
}
