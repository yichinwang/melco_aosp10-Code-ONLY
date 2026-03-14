/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "TrailerSettings.h"
#include <binder/Parcel.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

using android::BAD_VALUE;
using android::OK;

android::status_t TrailerSettings::writeToParcel(android::Parcel* parcel) const
{
    status_t result = BAD_VALUE;
    if (nullptr != parcel) {
        parcel->writeChar(mHeight);
        parcel->writeChar(mLength);
        parcel->writeByte(mType);
        parcel->writeChar(mWidth);
        result = OK;
    }
    return result;
}

android::status_t TrailerSettings::readFromParcel(const android::Parcel* parcel)
{
    status_t result = BAD_VALUE;
    if (nullptr != parcel) {
        parcel->readChar(&mHeight);
        parcel->readChar(&mLength);
        parcel->readByte(&mType);
        parcel->readChar(&mWidth);
        result = OK;
    }
    return result;
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
