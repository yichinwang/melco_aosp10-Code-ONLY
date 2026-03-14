/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "KeyOperations.h"
#include "PathFormatter.h"
#include "ECUCertLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace ecucert {


bool KeyOperations::copyKey(int appUID, int keyUID, const std::string &alias)
{
    bool result = true;
    std::string keyFile, hiddenKeyFile, newKeyFile, hiddenNewKeyFile,
        certFile, newCertFile, CAcertFile, newCACertFile;
    MLOGD(ecucert_daemon, CopyKey, appUID, keyUID, alias.c_str());

    keyFile = PathFormatter::formatKeyPath(keyUID, alias, keystorePathUser0, false);
    hiddenKeyFile = PathFormatter::formatKeyPath(keyUID, alias, keystorePathUser0, true);
    certFile = PathFormatter::formatCertPath(keyUID, alias, keystorePathUser0);
    CAcertFile = PathFormatter::formatCACertPath(keyUID, alias, keystorePathUser0);
    newKeyFile = PathFormatter::formatKeyPath(appUID, alias, keystorePathUser0, false);
    hiddenNewKeyFile = PathFormatter::formatKeyPath(appUID, alias, keystorePathUser0, true);
    newCertFile = PathFormatter::formatCertPath(appUID, alias, keystorePathUser0);
    newCACertFile = PathFormatter::formatCACertPath(appUID, alias, keystorePathUser0);

    result = mFileOperations->copyFile(keyFile, newKeyFile);
    if (result) {
        result = mFileOperations->copyFile(hiddenKeyFile, hiddenNewKeyFile);
    }
    if (result) {
        result = mFileOperations->copyFile(certFile, newCertFile);
    }
    mFileOperations->copyFile(CAcertFile, newCACertFile);
    MLOGD(ecucert_daemon, CopyKeyRes, result);
    return result;
}

bool KeyOperations::storeKey(int keyUID, const std::string& alias)
{
    bool result = true;
    std::string keyFile, hiddenKeyFile, backupKeyFile, hiddenBackupKeyFile,
        certFile, backupCertFile, CAcertFile, backupCACertFile;
    MLOGD(ecucert_daemon, StoreKey, keyUID, alias.c_str());

    keyFile = PathFormatter::formatKeyPath(keyUID, alias, keystorePathUser0, false);
    hiddenKeyFile = PathFormatter::formatKeyPath(keyUID, alias, keystorePathUser0, true);
    certFile = PathFormatter::formatCertPath(keyUID, alias, keystorePathUser0);
    CAcertFile = PathFormatter::formatCACertPath(keyUID, alias, keystorePathUser0);
    backupKeyFile = PathFormatter::formatKeyPath(0, alias, oemkeysPath, false);
    hiddenBackupKeyFile = PathFormatter::formatKeyPath(0, alias, oemkeysPath, true);
    backupCertFile = PathFormatter::formatCertPath(0, alias, oemkeysPath);
    backupCACertFile = PathFormatter::formatCACertPath(0, alias, oemkeysPath);

    result = mFileOperations->copyFile(keyFile, backupKeyFile);
    if (result) {
        result = mFileOperations->copyFile(hiddenKeyFile, hiddenBackupKeyFile);
    }
    if (result) {
        result = mFileOperations->copyFile(certFile, backupCertFile);
    }
    mFileOperations->copyFile(CAcertFile, backupCACertFile);
    MLOGD(ecucert_daemon, StoreKeyRes, result);
    return result;
}

bool KeyOperations::restoreKey(int keyUID, const std::string& alias)
{
    bool result = true;
    std::string keyFile, hiddenKeyFile, backupKeyFile, hiddenBackupKeyFile,
        certFile, backupCertFile, CAcertFile, backupCACertFile;
    MLOGD(ecucert_daemon, RestoreKey, keyUID, alias.c_str());

    backupKeyFile = PathFormatter::formatKeyPath(0, alias, oemkeysPath, false);
    hiddenBackupKeyFile = PathFormatter::formatKeyPath(0, alias, oemkeysPath, true);
    backupCertFile = PathFormatter::formatCertPath(0, alias, oemkeysPath);
    backupCACertFile = PathFormatter::formatCACertPath(0, alias, oemkeysPath);
    keyFile = PathFormatter::formatKeyPath(keyUID, alias, keystorePathUser0, false);
    hiddenKeyFile = PathFormatter::formatKeyPath(keyUID, alias, keystorePathUser0, true);
    certFile = PathFormatter::formatCertPath(keyUID, alias, keystorePathUser0);
    CAcertFile = PathFormatter::formatCACertPath(keyUID, alias, keystorePathUser0);

    result = mFileOperations->copyFile(backupKeyFile, keyFile);
    if (result) {
        result = mFileOperations->copyFile(hiddenBackupKeyFile, hiddenKeyFile);
    }
    if (result) {
        result = mFileOperations->copyFile(backupCertFile, certFile);
    }
    mFileOperations->copyFile(backupCACertFile, CAcertFile);
    MLOGD(ecucert_daemon, RestoreKeyRes, result);
    return result;
}

void KeyOperations::removeKey(int keyUID, const std::string& alias, bool removeBackupRequired)
{
    std::string keyFile, hiddenKeyFile, backupKeyFile, hiddenBackupKeyFile,
        certFile, backupCertFile, CAcertFile, backupCACertFile;

    MLOGD(ecucert_daemon, RemoveKey, keyUID, alias.c_str());

    if (removeBackupRequired) {
        MLOGD(ecucert_daemon, RemoveBackupKey);
        backupKeyFile = PathFormatter::formatKeyPath(0, alias, oemkeysPath, false);
        hiddenBackupKeyFile = PathFormatter::formatKeyPath(0, alias, oemkeysPath, true);
        backupCertFile = PathFormatter::formatCertPath(0, alias, oemkeysPath);
        backupCACertFile = PathFormatter::formatCACertPath(0, alias, oemkeysPath);

        mFileOperations->removeFile(backupKeyFile);
        mFileOperations->removeFile(hiddenBackupKeyFile);
        mFileOperations->removeFile(backupCertFile);
        mFileOperations->removeFile(backupCACertFile);
    }

    keyFile = PathFormatter::formatKeyPath(keyUID, alias, keystorePathUser0, false);
    hiddenKeyFile = PathFormatter::formatKeyPath(keyUID, alias, keystorePathUser0, true);
    certFile = PathFormatter::formatCertPath(keyUID, alias, keystorePathUser0);
    CAcertFile = PathFormatter::formatCACertPath(keyUID, alias, keystorePathUser0);

    mFileOperations->removeFile(keyFile);
    mFileOperations->removeFile(hiddenKeyFile);
    mFileOperations->removeFile(certFile);
    mFileOperations->removeFile(CAcertFile);
    MLOGD(ecucert_daemon, RemoveKeyRes);
}

} // ecucert
} // ahu
} // mitsubishielectric
} // com
