/** @file
  R1L Refresh extension library - access me-devinfo data.

  Copyright (C) 2021, Mitsubishi Electric Corporation. All rights reserved.
**/

#include <string.h>
#include <Uefi.h>
#include <Base.h>
#include <Protocol/EFITlmm.h>
#include <Protocol/EFIRamPartition.h>
#include <Library/DebugLib.h>
#include <Library/LinuxLoaderLib.h>
#include <Library/UefiBootServicesTableLib.h>

#include <Library/R1lrHwId.h>
#include <Library/R1lrMeDevinfo.h>

#include "InternalR1lrExtLib.h"

#define SUB_PART_SIGNATURE_SIZE      8

#define BOOT_DEFAULT_LBA             0
#define BOOT_HWID_OFFSET             8
#define BOOT_HWID_SIZE               4

#define BOOT_STARTUP_COUNTER_OFFSET  12
#define BOOT_STARTUP_COUNTER_SIZE    4

#define BOOT_LPDDR4_DENSITY_SIZE    4

#define BYTES_TO_GB_SHIFT 30
#define LPDDR4_DENSITY_4GB 4
#define LPDDR4_DENSITY_6GB 6

#define BOOT_SUBPART_SIZE (sizeof(R1LR_ME_DEVINFO_BOOT))

#define DISPLAY_DATA_OFFSET          8
#define DISPLAY_DATA_DELIMITER       ' '
#define CAMERA_DATA_DELIMITER       ' '
#define CAMERA_CMDLINE_DELIMITER    ','

STATIC EFI_BLOCK_IO_PROTOCOL  *mR1lrMeDevinfoBlkIo = NULL;

STATIC
CHAR8*
R1lrMeDevinfoAsciiStrTokR (
  CHAR8 *String,
  CHAR8 Delimiter,
  CHAR8 **Next
  )
{
  CHAR8 *Token = NULL;

  if (String == NULL) {
    String = *Next;
    if (String == NULL) {
       return NULL;
    }
  }

  /* Skip leading delimiters */
  while (*String == Delimiter && *String != '\0') {
    String++;
  }

  /* There is no non-delimiter characters */
  if (*String == '\0') {
    *Next = NULL;
    return NULL;
  }

  Token = String;

  /* Scan string for the next delimiter */
  while (*String != Delimiter && *String != '\0') {
    String++;
  }

  if (*String == '\0') {
    *Next = NULL;
  } else {
    if (*(String + 1) == '\0') {
      *Next = NULL;
    } else {
      *String = '\0';
      *Next = String + 1;
    }
  }

  return Token;
}

STATIC
EFI_STATUS
EFIAPI
R1lrMeDevinfoGetSubPartSize (
  OUT UINT32  *SubPartSize
  )
{
  if (mR1lrMeDevinfoBlkIo == NULL) {
    DEBUG ((EFI_D_ERROR, "Invalid partition handle - not initialized\n"));
    return EFI_INVALID_PARAMETER;
  }

  *SubPartSize = mR1lrMeDevinfoBlkIo->Media->BlockSize;

  DEBUG ((EFI_D_VERBOSE, "me-devinfo sub-partition size: %u\n", *SubPartSize));

  return EFI_SUCCESS;
}

STATIC
EFI_STATUS
EFIAPI
R1lrMeDevinfoReadSubPart (
  IN  CHAR8  *Signature,
  IN  UINTN  Offset,
  IN  UINTN  DataSize,
  OUT UINT8  *Data
  )
{
  EFI_STATUS Status = EFI_SUCCESS;
  UINT32 MediaId = 0;
  EFI_LBA Lba = 0;
  UINTN SignatureSize = 0;
  UINTN BufferSize = 0;
  UINT8 *Buffer = NULL;

  MediaId = mR1lrMeDevinfoBlkIo->Media->MediaId;
  BufferSize = mR1lrMeDevinfoBlkIo->Media->BlockSize;

  if (mR1lrMeDevinfoBlkIo == NULL) {
    DEBUG ((EFI_D_ERROR, "Invalid partition handle - not initialized\n"));
    return EFI_INVALID_PARAMETER;
  }

  if (DataSize > BufferSize - Offset) {
    DEBUG ((EFI_D_ERROR, "Invalid offset / data size\n"));
    return EFI_INVALID_PARAMETER;
  }

  SignatureSize = AsciiStrLen(Signature);
  if (SignatureSize == 0 || SignatureSize + 1 > SUB_PART_SIGNATURE_SIZE) {
    DEBUG ((EFI_D_ERROR, "Invalid signature size\n"));
    return EFI_INVALID_PARAMETER;
  }

  Buffer = AllocatePool(BufferSize);
  if (Buffer == NULL) {
    DEBUG ((EFI_D_ERROR, "Failed to allocate memory pool\n"));
    return EFI_OUT_OF_RESOURCES;
  }

  for (Lba = 0; Lba < mR1lrMeDevinfoBlkIo->Media->LastBlock; Lba++) {
    Status = mR1lrMeDevinfoBlkIo->ReadBlocks(mR1lrMeDevinfoBlkIo, MediaId,
                                             Lba, BufferSize, Buffer);
    if (EFI_ERROR (Status)) {
      DEBUG ((EFI_D_ERROR, "Failed to read block at LBA %lu, %r\n", Lba,
              Status));
      break;
    }

    if (CompareMem (Buffer, Signature, SignatureSize) == 0) {
      gBS->CopyMem (Data, Buffer + Offset, DataSize);
      break;
    }
  }

  if (Lba == mR1lrMeDevinfoBlkIo->Media->LastBlock) {
    Status = EFI_NOT_FOUND;
  }

  FreePool (Buffer);

  return Status;
}

STATIC
EFI_STATUS
EFIAPI
R1lrMeDevinfoWriteSubPart (
  IN CHAR8  *Signature,
  IN UINTN  Offset,
  IN UINTN  DataSize,
  IN UINT8  *Data
  )
{
  EFI_STATUS Status = EFI_SUCCESS;
  UINT32 MediaId = 0;
  EFI_LBA Lba = 0;
  UINTN SignatureSize = 0;
  UINTN BufferSize = 0;
  UINT8 *Buffer = NULL;

  MediaId = mR1lrMeDevinfoBlkIo->Media->MediaId;
  BufferSize = mR1lrMeDevinfoBlkIo->Media->BlockSize;

  if (mR1lrMeDevinfoBlkIo == NULL) {
    DEBUG ((EFI_D_ERROR, "Invalid partition handle - not initialized\n"));
    return EFI_INVALID_PARAMETER;
  }

  if (DataSize > BufferSize - Offset) {
    DEBUG ((EFI_D_ERROR, "Invalid offset / data size\n"));
    return EFI_INVALID_PARAMETER;
  }

  SignatureSize = AsciiStrLen(Signature);
  if (SignatureSize == 0 || SignatureSize + 1 > SUB_PART_SIGNATURE_SIZE) {
    DEBUG ((EFI_D_ERROR, "Invalid signature size\n"));
    return EFI_INVALID_PARAMETER;
  }

  Buffer = AllocatePool(BufferSize);
  if (Buffer == NULL) {
    DEBUG ((EFI_D_ERROR, "Failed to allocate memory pool\n"));
    return EFI_OUT_OF_RESOURCES;
  }

  for (Lba = 0; Lba < mR1lrMeDevinfoBlkIo->Media->LastBlock; Lba++) {
    Status = mR1lrMeDevinfoBlkIo->ReadBlocks (mR1lrMeDevinfoBlkIo, MediaId,
                                              Lba, BufferSize, Buffer);
    if (EFI_ERROR (Status)) {
      DEBUG ((EFI_D_ERROR, "Failed to read block at LBA %lu, %r\n", Lba,
              Status));
      break;
    }

    if (CompareMem (Buffer, Signature, SignatureSize) == 0) {
      gBS->CopyMem (Buffer + Offset, Data, DataSize);
      Status = mR1lrMeDevinfoBlkIo->WriteBlocks (mR1lrMeDevinfoBlkIo, MediaId,
                                                 Lba, BufferSize, Buffer);
      if (EFI_ERROR (Status)) {
        DEBUG ((EFI_D_ERROR, "Failed to write block at LBA %lu, %r\n", Lba,
                Status));
      }
      break;
    }
  }

  if (Lba == mR1lrMeDevinfoBlkIo->Media->LastBlock) {
    Status = EFI_NOT_FOUND;
  }

  FreePool (Buffer);

  return Status;
}

STATIC
EFI_STATUS
EFIAPI
R1lrMeDevinfoCreateSubPart (
  IN EFI_LBA  Lba,
  IN CHAR8  *Signature,
  IN UINTN  DataSize,
  IN UINT8  *Data
  )
{
  EFI_STATUS Status = EFI_SUCCESS;
  UINT32 MediaId = 0;
  UINTN SignatureSize = 0;
  UINTN BufferSize = 0;
  UINT8 *Buffer = NULL;

  MediaId = mR1lrMeDevinfoBlkIo->Media->MediaId;
  BufferSize = mR1lrMeDevinfoBlkIo->Media->BlockSize;

  if (mR1lrMeDevinfoBlkIo == NULL) {
    DEBUG ((EFI_D_ERROR, "Invalid partition handle - not initialized\n"));
    return EFI_INVALID_PARAMETER;
  }

  if (Lba >= mR1lrMeDevinfoBlkIo->Media->LastBlock) {
    DEBUG ((EFI_D_ERROR, "Invalid LBA\n"));
    return EFI_INVALID_PARAMETER;
  }

  SignatureSize = AsciiStrLen(Signature);
  if (SignatureSize == 0 || SignatureSize + 1 > SUB_PART_SIGNATURE_SIZE) {
    DEBUG ((EFI_D_ERROR, "Invalid signature size\n"));
    return EFI_INVALID_PARAMETER;
  }

  if (DataSize > BufferSize - SUB_PART_SIGNATURE_SIZE) {
    DEBUG ((EFI_D_ERROR, "Invalid data size\n"));
    return EFI_INVALID_PARAMETER;
  }

  Buffer = AllocateZeroPool(BufferSize);
  if (Buffer == NULL) {
    DEBUG ((EFI_D_ERROR, "Failed to allocate memory pool\n"));
    return EFI_OUT_OF_RESOURCES;
  }

  gBS->CopyMem (Buffer, Signature, SignatureSize);
  gBS->CopyMem (Buffer + SUB_PART_SIGNATURE_SIZE, Data, DataSize);

  Status = mR1lrMeDevinfoBlkIo->WriteBlocks (mR1lrMeDevinfoBlkIo, MediaId,
                                             Lba, BufferSize, Buffer);
  if (EFI_ERROR (Status)) {
    DEBUG ((EFI_D_ERROR, "Failed to write block at LBA %lu, %r\n", Lba,
            Status));
  }

  FreePool (Buffer);

  return Status;
}

EFI_STATUS
EFIAPI
R1lrMeDevinfoReadDisplay (
  OUT R1LR_ME_DEVINFO_DISPLAY  *MeDevinfoDisplay
  )
{
  EFI_STATUS Status = EFI_SUCCESS;
  UINT32 SubPartSize = 0;
  UINTN DataSize = 0;
  UINT8 *Data = NULL;
  CHAR8 *Token = NULL;
  CHAR8 *Next = NULL;

  Status = R1lrMeDevinfoGetSubPartSize (&SubPartSize);
  if (EFI_ERROR (Status)) {
     DEBUG ((EFI_D_ERROR, "Failed to get sub-partition size, %r\n", Status));
     return Status;
  }

  DataSize = SubPartSize - SUB_PART_SIGNATURE_SIZE;

  Data = AllocatePool(DataSize);
  if (Data == NULL) {
    DEBUG ((EFI_D_ERROR, "Failed to allocate memory pool\n"));
    return EFI_OUT_OF_RESOURCES;
  }

  Status = R1lrMeDevinfoReadSubPart (DISPLAY_SIGNATURE, SUB_PART_SIGNATURE_SIZE,
                                     DataSize, Data);
  if (!EFI_ERROR (Status)) {
    Data[DataSize - 1] = '\0';
    Token = R1lrMeDevinfoAsciiStrTokR ((CHAR8 *)Data, DISPLAY_DATA_DELIMITER,
                                       &Next);
    if (Token != NULL && AsciiStrLen(Token) > 0) {
      if (AsciiStrCmp (Token, "dcsd") == 0) {
        MeDevinfoDisplay->Type = R1lrDisplayTypeDcsd;
      } else if (AsciiStrCmp (Token, "acsd") == 0) {
        MeDevinfoDisplay->Type = R1lrDisplayTypeAcsd;
      } else {
        MeDevinfoDisplay->Type = R1lrDisplayTypeUnknown;
      }
    }

    Token = R1lrMeDevinfoAsciiStrTokR (NULL, DISPLAY_DATA_DELIMITER, &Next);
    if (Token != NULL && AsciiStrLen(Token) > 0) {
      MeDevinfoDisplay->Width = AsciiStrDecimalToUintn (Token);
    }

    Token = R1lrMeDevinfoAsciiStrTokR (NULL, DISPLAY_DATA_DELIMITER, &Next);
    if (Token != NULL && AsciiStrLen(Token) > 0) {
      MeDevinfoDisplay->Height = AsciiStrDecimalToUintn (Token);
    }

    Token = R1lrMeDevinfoAsciiStrTokR (NULL, DISPLAY_DATA_DELIMITER, &Next);
    if (Token != NULL && AsciiStrLen(Token) > 0) {
      MeDevinfoDisplay->MountAngle = AsciiStrDecimalToUintn (Token);
    }

    Token = R1lrMeDevinfoAsciiStrTokR (NULL, DISPLAY_DATA_DELIMITER, &Next);
    if (Token != NULL && AsciiStrLen(Token) > 0) {
      MeDevinfoDisplay->Crc = AsciiStrDecimalToUintn (Token);
    }

    DEBUG ((EFI_D_VERBOSE,
            "Read %s %a sub-partition: width %u, height %u, mount angle %u, crc %u\n",
            ME_DEVINFO_PARTITION_NAME, DISPLAY_SIGNATURE,
            MeDevinfoDisplay->Width, MeDevinfoDisplay->Height,
            MeDevinfoDisplay->MountAngle, MeDevinfoDisplay->Crc));
  }

  FreePool (Data);

  return Status;
}

EFI_STATUS
EFIAPI
R1lrMeDevinfoReadCamera (
  OUT CHAR8  *MeDevinfoCamera,
  IN UINT32 DataLimit
  )
{
  EFI_STATUS Status = EFI_SUCCESS;
  UINT32 SubPartSize = 0;
  UINTN DataSize = 0;
  UINT8 *Data = NULL;

  Status = R1lrMeDevinfoGetSubPartSize (&SubPartSize);
  if (EFI_ERROR (Status)) {
     DEBUG ((EFI_D_ERROR, "Failed to get sub-partition size, %r\n", Status));
     return Status;
  }

  DataSize = SubPartSize - SUB_PART_SIGNATURE_SIZE;

  Data = AllocatePool(DataSize);
  if (Data == NULL) {
    DEBUG ((EFI_D_ERROR, "Failed to allocate memory pool\n"));
    return EFI_OUT_OF_RESOURCES;
  }

  Status = R1lrMeDevinfoReadSubPart (CAMERA_SIGNATURE, SUB_PART_SIGNATURE_SIZE,
                                     DataSize, Data);

  if (!EFI_ERROR (Status)) {
    UINT32 DataIndex = 0;

    Data[DataSize - 1] = '\0';
    while(DataIndex < DataSize) {
      if (Data[DataIndex] == CAMERA_DATA_DELIMITER) {
        Data[DataIndex] = CAMERA_CMDLINE_DELIMITER;
      }
      MeDevinfoCamera[DataIndex] = Data[DataIndex];
      DataIndex++;
      if (DataIndex >= DataLimit) {
        break;
      }
    }
  }
  FreePool (Data);

  return Status;
}

EFI_STATUS
EFIAPI
R1lrMeDevinfoReadBoot (
  OUT R1LR_ME_DEVINFO_BOOT  *MeDevinfoBoot
  )
{
  EFI_STATUS Status = EFI_SUCCESS;
  UINTN DataSize = BOOT_SUBPART_SIZE;
  UINT8 *Data = NULL;

  Data = AllocatePool(DataSize);
  if (Data == NULL) {
    DEBUG ((EFI_D_ERROR, "Failed to allocate memory pool\n"));
    return EFI_OUT_OF_RESOURCES;
  }

  Status = R1lrMeDevinfoReadSubPart (BOOT_SIGNATURE, SUB_PART_SIGNATURE_SIZE,
                                     DataSize, Data);

  if (!EFI_ERROR (Status)) {
    gBS->CopyMem (&MeDevinfoBoot->HwId, Data, BOOT_HWID_SIZE);
    gBS->CopyMem (&MeDevinfoBoot->StartupCounter, Data + BOOT_HWID_SIZE,
                  BOOT_STARTUP_COUNTER_SIZE);
    gBS->CopyMem (&MeDevinfoBoot->Lpddr4Density,
                  (Data + OFFSET_OF(R1LR_ME_DEVINFO_BOOT, Lpddr4Density)),
                  BOOT_LPDDR4_DENSITY_SIZE);

    DEBUG ((EFI_D_VERBOSE,
            "Read %s %a sub-partition: HWID 0x%03x, startup counter %u\n",
            ME_DEVINFO_PARTITION_NAME, BOOT_SIGNATURE,
            MeDevinfoBoot->HwId, MeDevinfoBoot->StartupCounter));
  }

  FreePool (Data);

  return Status;
}

EFI_STATUS
EFIAPI
R1lrMeDevinfoCreateBoot (
  IN R1LR_ME_DEVINFO_BOOT  *MeDevinfoBoot
  )
{
  EFI_STATUS Status = EFI_SUCCESS;
  UINTN DataSize = BOOT_SUBPART_SIZE;
  UINT8 *Data = NULL;

  Data = AllocatePool(DataSize);
  if (Data == NULL) {
    DEBUG ((EFI_D_ERROR, "Failed to allocate memory pool\n"));
    return EFI_OUT_OF_RESOURCES;
  }

  gBS->CopyMem (Data, &MeDevinfoBoot->HwId, BOOT_HWID_SIZE);
  gBS->CopyMem (Data + BOOT_HWID_SIZE, &MeDevinfoBoot->StartupCounter,
                BOOT_STARTUP_COUNTER_SIZE);
  gBS->CopyMem ((Data + OFFSET_OF(R1LR_ME_DEVINFO_BOOT, Lpddr4Density)),
                &MeDevinfoBoot->Lpddr4Density,
                BOOT_LPDDR4_DENSITY_SIZE);

  Status = R1lrMeDevinfoCreateSubPart (BOOT_DEFAULT_LBA, BOOT_SIGNATURE,
                                       DataSize, Data);
  if (!EFI_ERROR (Status)) {
    DEBUG ((EFI_D_VERBOSE,
            "Create %s %a sub-partition: HWID 0x%03x, startup counter %u\n",
            ME_DEVINFO_PARTITION_NAME, BOOT_SIGNATURE,
            MeDevinfoBoot->HwId, MeDevinfoBoot->StartupCounter));
  }

  FreePool (Data);

  return Status;
}

EFI_STATUS
EFIAPI
R1lrMeDevinfoWriteBootHwId (
  IN UINT32  HwId
  )
{
  EFI_STATUS Status = EFI_SUCCESS;

  Status = R1lrMeDevinfoWriteSubPart (BOOT_SIGNATURE,
                                      BOOT_HWID_OFFSET,
                                      BOOT_HWID_SIZE,
                                      (UINT8 *)&HwId);
  if (!EFI_ERROR (Status)) {
    DEBUG ((EFI_D_VERBOSE, "Write %s %a sub-partition: HWID 0x%03x\n",
            ME_DEVINFO_PARTITION_NAME, BOOT_SIGNATURE, HwId));
  }

  return Status;
}

EFI_STATUS
EFIAPI
R1lrMeDevinfoWriteBootStartupCounter (
  IN UINT32  StartupCounter
  )
{
  EFI_STATUS Status = EFI_SUCCESS;

  Status = R1lrMeDevinfoWriteSubPart (BOOT_SIGNATURE,
                                      BOOT_STARTUP_COUNTER_OFFSET,
                                      BOOT_STARTUP_COUNTER_SIZE,
                                      (UINT8 *)&StartupCounter);
  if (!EFI_ERROR (Status)) {
    DEBUG ((EFI_D_VERBOSE, "Write %s %a sub-partition: startup counter %u\n",
            ME_DEVINFO_PARTITION_NAME, BOOT_SIGNATURE, StartupCounter));
  }

  return Status;
}

EFI_STATUS
EFIAPI
R1lrMeDevinfoInit (
  VOID
  )
{
  EFI_STATUS Status = EFI_SUCCESS;
  HandleInfo HandleInfo[2] = {};
  UINT32 MaxHandles = ARRAY_SIZE(HandleInfo);
  UINT32 Attribs = 0;
  PartiSelectFilter HandleFilter = {0};
  R1LR_ME_DEVINFO_BOOT MeDevinfoBoot = {0};

  Attribs = BLK_IO_SEL_MEDIA_TYPE_NON_REMOVABLE;
  Attribs |= BLK_IO_SEL_PARTITIONED_GPT;
  Attribs |= BLK_IO_SEL_MATCH_PARTITION_LABEL;
  Attribs |= BLK_IO_SEL_STRING_CASE_INSENSITIVE;

  HandleFilter.PartitionLabel = ME_DEVINFO_PARTITION_NAME;
  HandleFilter.VolumeName = 0;
  HandleFilter.RootDeviceType = 0;
  HandleFilter.PartitionType = 0;

  Status = GetBlkIOHandles (Attribs, &HandleFilter, HandleInfo, &MaxHandles);
  if (EFI_ERROR (Status)) {
    DEBUG ((EFI_D_ERROR, "Failed to get block IO handle, %r\n", Status));
    return Status;
  }

  if (MaxHandles != 1) {
    DEBUG ((EFI_D_ERROR, "Failed to get block IO handle - %d handles is found\n",
            MaxHandles));
    return  EFI_NOT_FOUND;
  }

  mR1lrMeDevinfoBlkIo = HandleInfo[0].BlkIo;

  Status = R1lrMeDevinfoReadBoot (&MeDevinfoBoot);
  if (Status == EFI_NOT_FOUND) {
    DEBUG ((EFI_D_INFO, "Failed to find %s %a sub-partition\n",
            ME_DEVINFO_PARTITION_NAME, BOOT_SIGNATURE));

    MeDevinfoBoot.HwId = R1LR_HWID_VALUE_UNKNOWN;
    MeDevinfoBoot.StartupCounter = 0;
    MeDevinfoBoot.Lpddr4Density = 0;

    Status = R1lrMeDevinfoCreateBoot (&MeDevinfoBoot);

    if (EFI_ERROR (Status)) {
      DEBUG ((EFI_D_ERROR, "Failed to create default %s %a sub-partition, %r\n",
              ME_DEVINFO_PARTITION_NAME, BOOT_SIGNATURE, Status));
    } else {
      DEBUG ((EFI_D_INFO, "Create default %s %a sub-partition\n",
              ME_DEVINFO_PARTITION_NAME, BOOT_SIGNATURE));
    }
  } else if (EFI_ERROR (Status)) {
    DEBUG ((EFI_D_ERROR, "Failed to read %s %a sub-partition, %r\n",
            ME_DEVINFO_PARTITION_NAME, BOOT_SIGNATURE, Status));
  }

  return Status;
}

EFI_STATUS
EFIAPI
R1lrMeDevinfoWriteLpddr4Density (
  IN UINT32  Lpddr4Density
  )
{
  EFI_STATUS Status = EFI_SUCCESS;
  EFI_RAMPARTITION_PROTOCOL *pRamPartProtocol = NULL;
  UINT64 SDRamSize = 0;

  Status = gBS->LocateProtocol (&gEfiRamPartitionProtocolGuid, NULL,
                                (VOID **)&pRamPartProtocol);
  if (EFI_ERROR (Status) || (pRamPartProtocol == NULL)) {
    DEBUG ((EFI_D_ERROR,
            "Locate EFI_RAMPARTITION_Protocol failed, Status =  (0x%x)\n",
            Status));
    return EFI_NOT_FOUND;
  }

  Status = pRamPartProtocol->GetInstalledSDRAMMemory(pRamPartProtocol, &SDRamSize);
  if (EFI_ERROR (Status)) {
    DEBUG ((EFI_D_ERROR, "Error at GetInstalledSDRAMMemory, Status %r\n", Status));
    return Status;
  }

  SDRamSize >>= BYTES_TO_GB_SHIFT;

  if (SDRamSize == 0) {
    DEBUG ((EFI_D_ERROR, "Failed get SDRamSize=%u. Status %r\n",
                                              SDRamSize, EFI_UNSUPPORTED));
    return EFI_UNSUPPORTED;
  }

  if (Lpddr4Density > SDRamSize ||
      (Lpddr4Density != LPDDR4_DENSITY_4GB &&
          Lpddr4Density != LPDDR4_DENSITY_6GB)) {
    DEBUG ((EFI_D_ERROR, "Failed matching Lpddr4Density: %u, SDRamSize: %u\n",
            Lpddr4Density, SDRamSize));
    return EFI_INVALID_PARAMETER;
  }

  Status = R1lrMeDevinfoWriteSubPart (BOOT_SIGNATURE,
                                      (SUB_PART_SIGNATURE_SIZE +
                                       OFFSET_OF(R1LR_ME_DEVINFO_BOOT, Lpddr4Density)),
                                      BOOT_LPDDR4_DENSITY_SIZE,
                                      (UINT8 *)&Lpddr4Density);
  if (!EFI_ERROR (Status)) {
    DEBUG ((EFI_D_VERBOSE, "Write %s %a sub-partition: Lpddr4Density %u\n",
                  ME_DEVINFO_PARTITION_NAME, BOOT_SIGNATURE, Lpddr4Density));
  }

  return Status;
}

EFI_STATUS
EFIAPI
R1lrMeDevinfoReadLpddr4Density (
  OUT UINT32  *Lpddr4Density
  )
{
  EFI_STATUS Status = EFI_SUCCESS;
  R1LR_ME_DEVINFO_BOOT MeDevinfoBoot = {0};

  if (!Lpddr4Density) {
    return EFI_INVALID_PARAMETER;
  }

  Status = R1lrMeDevinfoReadBoot (&MeDevinfoBoot);
  if (EFI_ERROR (Status)) {
    DEBUG ((EFI_D_ERROR, "Failed to read %s %a sub-partition, %r\n",
            ME_DEVINFO_PARTITION_NAME, BOOT_SIGNATURE, Status));
    return Status;
  } else if (MeDevinfoBoot.Lpddr4Density != LPDDR4_DENSITY_4GB &&
                MeDevinfoBoot.Lpddr4Density != LPDDR4_DENSITY_6GB) {
    DEBUG ((EFI_D_ERROR, "Invalid value at me-devinfo. Lpddr4Density: %u\n",
                                                MeDevinfoBoot.Lpddr4Density));
    return EFI_UNSUPPORTED;
  }
  *Lpddr4Density = MeDevinfoBoot.Lpddr4Density;

  return Status;
}
