/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

// LCOV_EXCL_START
// This is excluded from a unit test coverage report because it has no logic.

#include "IExternalInputKeyServiceClient.h"

#include "ExternalInputKeyServiceClient.h"

#include <memory>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace extinpkey {

std::unique_ptr<IExternalInputKeyServiceClient> IExternalInputKeyServiceClient::create()
{
    return std::unique_ptr<IExternalInputKeyServiceClient>(
        new impl::ExternalInputKeyServiceClient());
}

}  // namespace extinpkey
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com

// LCOV_EXCL_STOP
