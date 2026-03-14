/** @file
  R1L Refresh extension library - device tree.

  Copyright (C) 2021, Mitsubishi Electric Corporation. All rights reserved.
**/

#include <Uefi.h>
#include <Protocol/EFITlmm.h>
#include <Library/DebugLib.h>

#include <Library/R1lrDeviceTree.h>
#include <Library/R1lrHwId.h>

#include "libfdt.h"
#include "InternalR1lrExtLib.h"

#define FULL_OPTION_G80_COMPATIBLE    "mitsubishi,sa6155p-r1l-refresh-g80-acsd"
#define FULL_OPTION_G80_HWID_VARIANT  0x00
#define FULL_OPTION_G80_HWID_VERSION  0x00

#define CELL_SIZE    4
#define GET_CELL(p)  (p += (CELL_SIZE), *((CONST UINT32 *)(p - (CELL_SIZE))))

BOOLEAN
EFIAPI
R1lrMatchSocDtb (
  IN DtInfo  *CurDtbInfo
  )
{
  CONST CHAR8 *SocDtbCompatible = "mitsubishi,sa6155p-r1l-refresh";
  CONST CHAR8 *Compatible = NULL;
  INT32 RootOffset = 0;
  INT32 Len = 0;

  RootOffset = fdt_path_offset (CurDtbInfo->Dtb, "/");
  if (RootOffset < 0) {
    DEBUG ((EFI_D_ERROR, "Failed to locate root node\n"));
    return FALSE;
  }

  Compatible = fdt_getprop (CurDtbInfo->Dtb, RootOffset, "compatible", &Len);
  if (Compatible == NULL || Len == 0) {
    DEBUG ((EFI_D_VERBOSE, "Failed to locate compatible property\n"));
    return FALSE;
  }

  if (fdt_node_check_compatible (CurDtbInfo->Dtb, RootOffset, SocDtbCompatible)) {
    DEBUG ((EFI_D_VERBOSE, "Skip SOC DTB (compatible %a does not match %a)\n",
            Compatible, SocDtbCompatible));
    return FALSE;
  }

  DEBUG ((EFI_D_VERBOSE, "Match SOC DTB (compatible %a)\n",
          Compatible));

  return TRUE;
}

BOOLEAN
EFIAPI
R1lrMatchVariantDtb (
  IN OUT DtInfo  *CurDtbInfo
  )
{
  CONST CHAR8 *VarDtbCompatible = "mitsubishi,sa6155p-r1l-refresh";
  CONST CHAR8 *Compatible = NULL;
  INT32 RootOffset = 0;
  INT32 Len = 0;
  CONST CHAR8 *DtbHwIdProp = NULL;
  UINT32 DtbHwIdVariant = 0;
  UINT32 DtbHwIdVersion = 0;
  UINT32 HwId = 0;
  UINT32 HwIdVariant = 0;
  UINT32 HwIdVersion = 0;

  CurDtbInfo->DtOemHwIdVersion = 0;
  CurDtbInfo->DtOemMatchVal = 0;

  RootOffset = fdt_path_offset (CurDtbInfo->Dtb, "/");
  if (RootOffset < 0) {
    DEBUG ((EFI_D_ERROR, "Failed to locate root node\n"));
    return FALSE;
  }

  Compatible = fdt_getprop (CurDtbInfo->Dtb, RootOffset, "compatible", &Len);
  if (!Compatible && Len == 0) {
    DEBUG ((EFI_D_VERBOSE, "Failed to locate compatible property\n"));
    return FALSE;
  }

  if (fdt_node_check_compatible (CurDtbInfo->Dtb, RootOffset, VarDtbCompatible)) {
    DEBUG ((EFI_D_VERBOSE, "Skip variant DTBO (compatible %a does not match %a)\n",
            Compatible, VarDtbCompatible));
    return FALSE;
  }

  DEBUG ((EFI_D_VERBOSE, "Match variant DTBO (compatible %a)\n",
          Compatible));

  DtbHwIdProp = fdt_getprop (CurDtbInfo->Dtb, RootOffset, "mitsubishi,hwid",
                             &Len);

  if (DtbHwIdProp == NULL || Len < CELL_SIZE * 2) {
    DEBUG ((EFI_D_VERBOSE,
            "Skip variant DTBO (mitsubishi,hwid does not exist or incorrect)\n"));
    return FALSE;
  }
  DtbHwIdVariant = fdt32_to_cpu (GET_CELL(DtbHwIdProp));
  DtbHwIdVersion = fdt32_to_cpu (GET_CELL(DtbHwIdProp));

  DEBUG ((EFI_D_VERBOSE, "DTBO: variant 0x%02x, sample version 0x%02x\n",
          DtbHwIdVariant, DtbHwIdVersion));

  /* WA: there is no way to distinguish ACSD and DCSD variants of R1L refresh
   * ED/ED2 (G80) hardware in runtime due to the same HWID 0x000. So hardcode
   * compatible of the prefferable variant and select it for HWID 0x000.
   */
  if (DtbHwIdVariant == FULL_OPTION_G80_HWID_VARIANT &&
      DtbHwIdVersion == FULL_OPTION_G80_HWID_VERSION) {
    if (fdt_node_check_compatible (CurDtbInfo->Dtb, RootOffset,
                                   FULL_OPTION_G80_COMPATIBLE)) {
      DEBUG ((EFI_D_VERBOSE, "Skip variant DTBO - G80 WA (compatible %a)\n",
              Compatible));
      return FALSE;
    }
  }

  /* Default Variant DTBO can be used when no Variant DTBO is found for
   * the HW variant and HW sample version values have been read from R1L
   * refresh hardware. Default Variant DTBO is the  solution to boot the
   * target in exceptional case and normally should never happen.
   */
  if (DtbHwIdVariant == R1LR_HWID_VARIANT_DEFAULT &&
      DtbHwIdVersion == R1LR_HWID_VERSION_DEFAULT) {
    DEBUG ((EFI_D_VERBOSE, "Match variant DTBO as default (compatible %a)\n",
            Compatible));
    CurDtbInfo->DtOemMatchVal |= BIT (OemHwVarDefaultMatch);
    CurDtbInfo->DtOemMatchVal |= BIT (OemHwVerDefaultMatch);
  }

  HwId = R1lrGetHwId ();
  HwIdVariant = R1LR_HWID_VARIANT (HwId);
  HwIdVersion = R1LR_HWID_VERSION (HwId);

  DEBUG ((EFI_D_VERBOSE, "HWID: variant 0x%02x, sample version 0x%02x\n",
          HwIdVariant, HwIdVersion));

  if (HwIdVariant != DtbHwIdVariant) {
    DEBUG ((EFI_D_VERBOSE,
            "Skip variant DTBO (HW variant 0x%02x does not match DTBO variant 0x%02x)\n",
            HwIdVariant, DtbHwIdVariant));
    return FALSE;
  }

  if (HwIdVersion == DtbHwIdVersion) {
    CurDtbInfo->DtOemMatchVal |= BIT (OemHwVerExactMatch);
  } else if (HwIdVersion > DtbHwIdVersion) {
    CurDtbInfo->DtOemMatchVal |= BIT (OemHwVerCompatMatch);
  }

  if (CurDtbInfo->DtOemMatchVal & BIT (OemHwVerCompatMatch) ||
      CurDtbInfo->DtOemMatchVal & BIT (OemHwVerExactMatch)) {
    CurDtbInfo->DtOemHwIdVersion = DtbHwIdVersion;
    DEBUG ((EFI_D_VERBOSE,
            "Match variant DTBO (HWID/DTBO variant exact match 0x%02x/0x%02x)\n",
            HwIdVariant, DtbHwIdVariant));
    DEBUG ((EFI_D_VERBOSE,
            "Match variant DTBO (HWID/DTBO sample version %a match 0x%02x/0x%02x)\n",
            HwIdVersion == DtbHwIdVersion ? "exact" : "compatible",
            HwIdVersion, DtbHwIdVersion));
  } else {
    DEBUG ((EFI_D_VERBOSE,
            "Skip variant DTBO (HWID/DTBO sample version does not match 0x%02x/0x%02x)\n",
            HwIdVersion, DtbHwIdVersion));
    return FALSE;
  }

  return TRUE;
}

BOOLEAN
EFIAPI
R1lrMatchDefaultDtb (
  IN DtInfo  *CurDtbInfo,
  IN DtInfo  *DefaultDtbInfo
  )
{
  if (CurDtbInfo->DtOemMatchVal & BIT (OemHwVarDefaultMatch) &&
      CurDtbInfo->DtOemMatchVal & BIT (OemHwVerDefaultMatch)) {
    gBS->CopyMem (DefaultDtbInfo, CurDtbInfo, sizeof (struct DtInfo));
    return TRUE;
  }

  return FALSE;
}

BOOLEAN
EFIAPI
R1lrMatchVersionDtb (
  IN DtInfo  *CurDtbInfo,
  IN DtInfo  *BestDtbInfo
  )
{
  if (!(BestDtbInfo->DtOemMatchVal & BIT (OemHwVerExactMatch))) {
    if ((CurDtbInfo->DtOemMatchVal & BIT (OemHwVerExactMatch)) ||
        (CurDtbInfo->DtOemHwIdVersion > BestDtbInfo->DtOemHwIdVersion)) {
      return TRUE;
    }
  }

  return FALSE;
}

STATIC
EFI_STATUS
R1lrDtbGetGpio (
   IN VOID         *Dtb,
   IN CONST CHAR8  *NodePath,
   IN CONST CHAR8  *PropName,
  OUT UINT32       *Gpio
  )
{
  CONST CHAR8 *GpioProp = NULL;
  INT32 NodeOffset = 0;
  INT32 Len = 0;

  NodeOffset = fdt_path_offset (Dtb, NodePath);
  if (NodeOffset < 0) {
    DEBUG ((EFI_D_VERBOSE, "Failed to locate %a node\n", NodePath));
    return EFI_NOT_FOUND;
  }

  GpioProp = fdt_getprop (Dtb, NodeOffset, PropName, &Len);
  if (!GpioProp) {
    DEBUG ((EFI_D_VERBOSE, "Failed to locate GPIO property %a/%a\n",
            NodePath, PropName));
    return EFI_NOT_FOUND;
  }
  if (Len < CELL_SIZE * 2) {
    DEBUG ((EFI_D_VERBOSE, "Failed to decode GPIO property %a/%a\n",
            NodePath, PropName));
    return EFI_INVALID_PARAMETER;
  }

  GpioProp += CELL_SIZE; /* Skip GPIO controller's phandle */
  *Gpio = fdt32_to_cpu (GET_CELL(GpioProp));

  DEBUG ((EFI_D_VERBOSE, "%a/%a GPIO number = %u\n",
          NodePath, PropName, *Gpio));

  return EFI_SUCCESS;
}

STATIC
BOOLEAN
R1lrDtbIsNodeEnabled (
  IN VOID         *Dtb,
  IN CONST CHAR8  *NodePath
  )
{
  CONST CHAR8 *StatusProp = "status";
  CONST CHAR8 *NodeStatus = NULL;
  INT32 NodeOffset = 0;
  INT32 Len = 0;

  NodeOffset = fdt_path_offset (Dtb, NodePath);
  if (NodeOffset < 0) {
    DEBUG ((EFI_D_VERBOSE, "Failed to locate %a node\n", NodePath));
    return FALSE;
  }

  NodeStatus = fdt_getprop (Dtb, NodeOffset, StatusProp, &Len);
  if (!NodeStatus && Len == 0) {
    DEBUG ((EFI_D_VERBOSE, "Failed to locate %s property\n", StatusProp));
    return FALSE;
  }

  DEBUG ((EFI_D_VERBOSE, "%a/%a = %a\n", NodePath, StatusProp, NodeStatus));

  if (AsciiStrCmp (NodeStatus, "disabled") == 0) {
    return FALSE;
  }

  return TRUE;
};

BOOLEAN
EFIAPI
R1lrDtbIsAcsdPanelEnabled (
  IN VOID  *Dtb
  )
{
  return R1lrDtbIsNodeEnabled (Dtb, "/acsd-panel");
}

BOOLEAN
EFIAPI
R1lrDtbIsDcsdSerEnabled (
  IN VOID  *Dtb
  )
{
  return R1lrDtbIsNodeEnabled (Dtb, "/soc/i2c@88c000/ds90ub947@c");
};

EFI_STATUS
EFIAPI
R1lrDtbGetDetDispTypeGpio (
   IN VOID    *Dtb,
  OUT UINT32  *Gpio
  )
{
  return R1lrDtbGetGpio (Dtb, "/acsd-panel", "det-disp-type-gpio", Gpio);
}

EFI_STATUS
EFIAPI
R1lrDtbGetDetDispSizeGpio (
   IN VOID    *Dtb,
  OUT UINT32  *Gpio
  )
{
  return R1lrDtbGetGpio (Dtb, "/acsd-panel", "det-disp-size-gpio", Gpio);
}
