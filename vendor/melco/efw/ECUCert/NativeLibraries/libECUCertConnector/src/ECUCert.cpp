/**
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ECUCert.h"
#include "ECUCertConnector.h"

#include "Socket.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace libecucertconnector {

ECUCert::ECUCert()
{
}

ECUCert::~ECUCert()
{
}

bool ECUCert::copyKey(const int32_t appUID, const int32_t managerUID,
                        const std::string& alias)
{
    auto clientSocket = std::make_unique<common::Socket>();
    auto mEcuKeyManagerConnector = std::make_unique<ECUCertConnector>(std::move(clientSocket));
    return mEcuKeyManagerConnector->copyKey(appUID, managerUID, alias);
}

bool ECUCert::restoreKey(const int32_t managerUID, const std::string& alias)
{
    auto clientSocket = std::make_unique<common::Socket>();
    auto mEcuKeyManagerConnector = std::make_unique<ECUCertConnector>(std::move(clientSocket));
    return mEcuKeyManagerConnector->restoreKey(managerUID, alias);
}

bool ECUCert::storeKey(const int32_t managerUID, const std::string& alias)
{
    auto clientSocket = std::make_unique<common::Socket>();
    auto mEcuKeyManagerConnector = std::make_unique<ECUCertConnector>(std::move(clientSocket));
    return mEcuKeyManagerConnector->storeKey(managerUID, alias);
}

bool ECUCert::removeKey(const int32_t managerUID, const std::string& alias,
            const bool removeBackupRequired)
{
    auto clientSocket = std::make_unique<common::Socket>();
    auto mEcuKeyManagerConnector = std::make_unique<ECUCertConnector>(std::move(clientSocket));
    return mEcuKeyManagerConnector->removeKey(managerUID, alias, removeBackupRequired);
}


} // namespace libecucertconnector
} // namespace ahu
} // namespace mitsubishielectric
} // namespace com

