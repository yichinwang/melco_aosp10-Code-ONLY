/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "UpdateFileStorage.h"

#include "ISignatureFileReader.h"
#include "ISignatureFileValidator.h"
#include "IUpdateFileReader.h"
#include "IUpdateFileValidator.h"
#include "IZipFileReader.h"

#include "EpmdLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace appservice {
namespace epm {
namespace daemon {
namespace V1_0 {
namespace implementation {

UpdateFileStorage::UpdateFileStorage(IZipFileReader& zipFileReader,
                                     IUpdateFileValidator& updateFileValidator,
                                     IUpdateFileReader& updateFileReader,
                                     ISignatureFileValidator& signatureFileValidator,
                                     ISignatureFileReader& signatureFileReader)
    : mZipFileReader{zipFileReader}
    , mUpdateFileValidator{updateFileValidator}
    , mUpdateFileReader{updateFileReader}
    , mSignatureFileValidator{signatureFileValidator}
    , mSignatureFileReader{signatureFileReader}
{
}

bool UpdateFileStorage::loadUpdateFiles(const std::string& path)
{
    bool filesValid = mZipFileReader.openArchive(path);

    if (filesValid) {
        if (!mSignatureFileValidator.isFwSignatureValid()) {
            MLOGW(LogId::UpdateFileStorage_invalid_Fw_Signature);
            filesValid = false;
        }
        if (!mSignatureFileValidator.isCfgSignatureValid()) {
            MLOGW(LogId::UpdateFileStorage_invalid_Cfg_Signature);
            filesValid = false;
        }
        if (!mUpdateFileValidator.isFwUpdateFileValid()) {
            MLOGW(LogId::UpdateFileStorage_invalid_Fw_UpdateFile);
            filesValid = false;
        }
        if (!mUpdateFileValidator.isCfgUpdateFileValid()) {
            MLOGW(LogId::UpdateFileStorage_invalid_Cfg_UpdateFile);
            filesValid = false;
        }
    }

    if (filesValid) {
        mCachedFwSignature = mSignatureFileReader.readFwSignature();
        mCachedCfgSignature = mSignatureFileReader.readCfgSignature();
        mCachedFwUpdateFile = mUpdateFileReader.readFwUpdateFile();
        mCachedCfgUpdateFile = mUpdateFileReader.readCfgUpdateFile();
    }

    mZipFileReader.closeArchive();
    return filesValid;
}

void UpdateFileStorage::deleteCachedFiles()
{
    mCachedFwUpdateFile.clear();
    mCachedCfgUpdateFile.clear();
    mCachedFwSignature = INVALID_SIGNATURE;
    mCachedCfgSignature = INVALID_SIGNATURE;
}

std::vector<uint8_t> UpdateFileStorage::readFwUpdateFile() { return mCachedFwUpdateFile; }

std::vector<uint8_t> UpdateFileStorage::readCfgUpdateFile() { return mCachedCfgUpdateFile; }

file_signature UpdateFileStorage::readFwSignature() { return mCachedFwSignature; }

file_signature UpdateFileStorage::readCfgSignature() { return mCachedCfgSignature; }

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
