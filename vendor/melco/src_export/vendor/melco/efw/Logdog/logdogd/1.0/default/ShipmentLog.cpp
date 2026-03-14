/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ShipmentLog.h"

namespace mitsubishielectric {
namespace ahu {
namespace logdogdaemon {

bool ShipmentLog::isShipmentRequest(struct SnapshotLogBackupInfo* reqLogBackupInfo)
{
    bool ret = false;

    if (reqLogBackupInfo->triggerType == LDD_TRIGGER_TYPE_EXTDEV &&
        (reqLogBackupInfo->outputKind == LDD_OUTPUT_KIND_STANDARD || reqLogBackupInfo->outputKind == LDD_OUTPUT_KIND_UFS) &&
        (reqLogBackupInfo->backupKind == LDD_EXT_KIND_SNAPSHOT || reqLogBackupInfo->backupKind == LDD_EXT_KIND_SNAPSHOTANDLOGGET))
    {
        ret = true;
    }

    return ret;
}

}
}
}
