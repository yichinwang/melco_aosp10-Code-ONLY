/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "OemKeyManager.h"

#include <cstdint>
#include <map>
#include <memory>
#include <mutex>

#include "BlobManager.h"
#include "FileOperations.h"
#include "InstallSequence.h"
#include "KeysInstallerFactory.h"
#include "KeysKeeper.h"
#include "PartitionManager.h"
#include "OemKeyManagerBaseImpl.h"
#include "ServerSocket.h"
#include "AttestKeyManager.h"
#include "OemKeyManagerLogDog.h"
#include "RpmbProvision.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace oemkeymanager {

using libkeyinstalldaemoncommunication::kOemManagerSocketName;

OemKeyManager::OemKeyManager()
{
    auto oemManagerSocket = std::make_unique<common::ServerSocket>(
        kOemManagerSocketName,
        std::unordered_set<std::string>{"u:r:keyinstallservice_app:s0"});
    auto fileOperations = std::make_unique<libkeyinstallcommon::FileOperations>();
    auto partitionManager = std::make_unique<libkeyinstallcommon::PartitionManager>(
                std::move(fileOperations));
    auto blobManager = std::make_unique<libkeyinstallcommon::BlobManager>();
    auto keysKeeper = std::make_unique<libkeyinstallcommon::KeysKeeper>();
    auto installSequence = std::make_unique<libkeyinstallcommon::InstallSequence>();

    auto keysInstaller = libkeysinstaller::createKeysInstaller(partitionManager.get(),
                                                               blobManager.get(), keysKeeper.get(),
                                                               installSequence.get());
    auto attestKeyFIO = std::make_unique<libkeyinstallcommon::FileOperations>();
    auto attestKeyBlobMan = std::make_unique<libkeyinstallcommon::BlobManager>();
    auto attestKeyManager = std::make_unique<libkeyinstallcommon::AttestKeyManager>(
        std::move(attestKeyFIO), std::move(attestKeyBlobMan));
    auto rpmbProvision = std::make_unique<libkeyinstallcommon::RpmbProvision>();

    mOemKeyManagerImpl = std::make_unique<OemKeyManagerImpl>(
                                 std::move(oemManagerSocket), std::move(partitionManager),
                                 std::move(blobManager), std::move(keysKeeper),
                                 std::move(installSequence), std::move(keysInstaller),
                                 std::move(attestKeyManager), std::move(rpmbProvision));
}

OemKeyManager::~OemKeyManager() = default;

void OemKeyManager::start()
{
    std::thread oemKeyManagerThread([this](){
        LOGD(GuardWrapper::getGuard().getLogger(), "oemKeyManagerThread: Started");
        mOemKeyManagerImpl->start();
    });
    oemKeyManagerThread.join();
}

void OemKeyManager::stop()
{
    mOemKeyManagerImpl->stop();
}

} // oemkeymanager
} // ahu
} // mitsubishielectric
} // com
