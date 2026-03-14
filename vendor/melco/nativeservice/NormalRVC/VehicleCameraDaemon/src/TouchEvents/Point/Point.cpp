/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "Point.h"
#include <binder/Parcel.h>
#include <utils/Errors.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

using android::BAD_VALUE;
using android::OK;

status_t Point::writeToParcel(Parcel* parcel) const
{
    status_t result = BAD_VALUE;
    if (nullptr != parcel) {
        parcel->writeInt32(mX);
        parcel->writeInt32(mY);
        result = OK;
    }
    return result;
}

status_t Point::readFromParcel(const Parcel* parcel)
{
    status_t result = BAD_VALUE;
    if (nullptr != parcel) {
        parcel->readInt32(&mX);
        parcel->readInt32(&mY);
        result = OK;
    }
    return result;
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
