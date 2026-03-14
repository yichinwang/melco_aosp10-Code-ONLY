/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "HeaderReader.h"
#include "LogConstants.h"
#include <EarlyLog.h>

#include <cstring>
#include <unistd.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlymain {
namespace impl {

std::unique_ptr<Header> HeaderReader::read(IStorageDevice& storageDevice) const
{
    auto header = std::make_unique<Header>();

    if (storageDevice.read(header.get(), sizeof(Header))) {
        if (validate(*header)) {
            if (!storageDevice.setPosition(RESERVED_HEADER_SIZE)) {
                header = nullptr;
                common::EarlyLogE(
                    EARLYMAIN_TAG,
                    "HeaderReader::read: Could not set read position to the first Frame\n");
            }
        }
        else {
            header = nullptr;
            common::EarlyLogE(EARLYMAIN_TAG, "HeaderReader::read: Header is invalid\n");
        }
    }
    else {
        header = nullptr;
        common::EarlyLogE(EARLYMAIN_TAG, "HeaderReader::read: Could not read Animation Header\n");
    }

    return header;
}  // LCOV_EXCL_LINE - exclude compiler specific generated stuff

bool HeaderReader::validate(const Header& header) const
{
    return strcmp(header.magic, LOGO_IMG_MAGIC) == 0;
}

}  // namespace impl
}  // namespace earlymain
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com