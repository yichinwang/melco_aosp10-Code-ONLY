/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "TrailerConnectedStatusHolder.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

TrailerConnectedStatusHolder::TrailerConnectedStatusHolder()
    : mTrailerConnectedStatus{ETrailerConnectedStatus::NOT_CONNECTED}
{
}

ETrailerConnectedStatus TrailerConnectedStatusHolder::getTrailerConnectedStatus() const
{
    return mTrailerConnectedStatus;
}

void TrailerConnectedStatusHolder::onTrailerConnectedStatus(
    ETrailerConnectedStatus trailerConnectedStatus)
{
    if (mTrailerConnectedStatus != trailerConnectedStatus) {
        mTrailerConnectedStatus = trailerConnectedStatus;
    }
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
