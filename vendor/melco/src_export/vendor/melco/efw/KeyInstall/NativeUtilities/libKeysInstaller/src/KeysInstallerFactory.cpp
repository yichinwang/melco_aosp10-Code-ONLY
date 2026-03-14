/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "KeysInstallerFactory.h"

#include "ExternalStorageManager.h"
#include "KeysInstaller.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace libkeysinstaller {

using IPartitionManager = libkeyinstallcommon::IPartitionManager;
using IBlobManager = libkeyinstallcommon::IBlobManager;
using IKeysKeeper = libkeyinstallcommon::IKeysKeeper;
using IInstallSequence  = libkeyinstallcommon::IInstallSequence;

std::unique_ptr<IKeysInstaller> createKeysInstaller(IPartitionManager *partitionMan,
                                                    IBlobManager *blobMan,
                                                    IKeysKeeper *keysKeeper,
                                                    IInstallSequence *installSequence)
{
    auto storageManager = std::make_unique<libkeyinstallcommon::ExternalStorageManager>();
    return std::make_unique<libkeysinstaller::KeysInstallerDevelopment>(
                partitionMan, blobMan, keysKeeper, installSequence,
                storageManager.release());
}
} // namespace libkeysinstaller
} // namespace ahu
} // namespace mitsubishielectric
} // namespace com

