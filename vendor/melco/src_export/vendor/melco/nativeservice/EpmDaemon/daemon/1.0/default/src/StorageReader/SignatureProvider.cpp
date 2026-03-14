/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "SignatureProvider.h"

#include "Defs.h"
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

static const std::string FIRMWARE_SIGNATURE_FILE = "firmware_signature.bin";
static const std::string CONFIG_SIGNATURE_FILE = "configuration_signature.bin";

SignatureProvider::SignatureProvider(IZipFileReader& zipFileReader)
    : mZipFileReader{zipFileReader}
{
}

file_signature SignatureProvider::readSignature(const std::string& entryName)
{
    const auto fileSize = mZipFileReader.getEntrySize(entryName);

    if (fileSize != SIGNATURE_SIZE) {
        MLOGW(LogId::SignatureProvider_readSignature_sizeMismatch, SIGNATURE_SIZE, fileSize,
              entryName.c_str());
        return INVALID_SIGNATURE;
    }

    const auto entryData = mZipFileReader.readEntryData(entryName);

    file_signature signature;
    std::copy(std::cbegin(entryData), std::cend(entryData), std::begin(signature));

    return signature;
}

file_signature SignatureProvider::readFwSignature()
{
    return readSignature(FIRMWARE_SIGNATURE_FILE);
}

file_signature SignatureProvider::readCfgSignature()
{
    return readSignature(CONFIG_SIGNATURE_FILE);
}

bool SignatureProvider::isFwSignatureValid()
{
    return mZipFileReader.getEntrySize(FIRMWARE_SIGNATURE_FILE) == SIGNATURE_SIZE;
}

bool SignatureProvider::isCfgSignatureValid()
{
    return mZipFileReader.getEntrySize(CONFIG_SIGNATURE_FILE) == SIGNATURE_SIZE;
}

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
