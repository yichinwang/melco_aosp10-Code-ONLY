/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <vector>
#include "LogEncLog.h"
#include "AsymmetricSecret.h"

#include "KeyInstallDaemonCommunication.h"

using namespace com::mitsubishielectric::ahu::common;
using namespace com::mitsubishielectric::ahu::libkeyinstalldaemoncommunication;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace logenc {

std::vector<uint8_t> AsymmetricSecret::getKey() const
{
    std::vector<uint8_t> key;

    if (!getKeyBlob(key))
    {
        MLOGW(sec_log_enc, FailedToUseKeys);
    }
    return key;
}

std::vector<uint8_t> AsymmetricSecret::getIv() const
{
    return std::vector<uint8_t>();
}

} /* logenc */
} /* ahu */
} /* mitsubishielectric */
} /* com */
