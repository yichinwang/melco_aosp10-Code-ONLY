/**
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "DeviceID.h"
#include "DAuthDaemonLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace dauth {

DeviceID::DeviceID(std::shared_ptr<IFileSystemOperations> fso)
    : mFso(fso)
{
}

bool DeviceID::getDeviceId(std::string& out)
{
    bool res = false;

    if (mFso->getFileContent(DEVICE_ID_PATH, out) == IOErrorCode::OK && !out.empty())
    {
        res = true;
    }

    return res;
}

} /* namespace dauth */
} /* namespace ahu */
} /* namespace mitsubishielectric */
} /* namespace com */
