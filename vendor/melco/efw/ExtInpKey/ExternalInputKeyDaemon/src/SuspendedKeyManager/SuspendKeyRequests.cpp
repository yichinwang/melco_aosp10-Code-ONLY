/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "SuspendKeyRequests.h"
#include "ExternalInputKeyDaemonLog.h"

#include <limits>
#include <stdint.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace extinpkey {
namespace impl {

SuspendKeyRequests::SuspendKeyRequests(IKeyConverter& keyConverter)
    : mKeyConverter{keyConverter}
{
}

auto SuspendKeyRequests::add(EKey key) -> bool
{
    bool success{false};

    KeyUniqueId keyUniqueId;
    const bool isKeyConverted = mKeyConverter.eKeyToKeyUniqueId(key, keyUniqueId);
    if (isKeyConverted) {
        std::lock_guard<std::mutex> lock{mSuspendKeyRequestsMutex};

        // LCOV_EXCL_START - this check is precaution, impossible to simulate in unit-tests.
        if (mSuspendKeyRequests[keyUniqueId] == std::numeric_limits<int>::max()) {
            MLOGW(EIKD, SuspendKeyRequests_add_type_overflow, "int type overflow");
            return false;
        }
        // LCOV_EXCL_STOP

        mSuspendKeyRequests[keyUniqueId]++;
        success = true;
    }  // LCOV_EXCL_LINE - exclude compiler specific generated stuff

    return success;
}

auto SuspendKeyRequests::remove(EKey key) -> bool
{
    bool success{false};

    KeyUniqueId keyUniqueId;
    const bool isKeyConverted = mKeyConverter.eKeyToKeyUniqueId(key, keyUniqueId);
    if (isKeyConverted) {
        std::lock_guard<std::mutex> lock{mSuspendKeyRequestsMutex};
        auto keyIt = mSuspendKeyRequests.find(keyUniqueId);

        if (keyIt != mSuspendKeyRequests.end()) {
            auto& keySuspendCounter = keyIt->second;

            // LCOV_EXCL_START - this check is precaution, impossible to simulate in unit-tests.
            if (keySuspendCounter > 0) {
                // LCOV_EXCL_STOP
                keySuspendCounter--;
                success = true;

                if (keySuspendCounter == 0) {
                    mSuspendKeyRequests.erase(keyIt);
                }
            }
        }
    }

    return success;
}

auto SuspendKeyRequests::isKeyNotificationSuspended(KeyUniqueId key) -> bool
{
    std::lock_guard<std::mutex> lock{mSuspendKeyRequestsMutex};
    return mSuspendKeyRequests.find(key) != mSuspendKeyRequests.end();
}

}  // namespace impl
}  // namespace extinpkey
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
