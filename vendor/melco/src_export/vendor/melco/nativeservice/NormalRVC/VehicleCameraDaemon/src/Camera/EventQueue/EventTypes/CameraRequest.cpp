/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "CameraRequest.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

CameraRequest::CameraRequest(ECameraRequests request, ECameraTarget camera)
    : mRequest{request}
    , mCamera{camera}
{
}

CameraRequest::CameraRequest(const CameraRequest& inputRequest)
{
    this->mRequest = inputRequest.mRequest;
    this->mCamera = inputRequest.mCamera;
}

bool CameraRequest::operator!=(const CameraRequest& inputRequest) const
{
    return !(inputRequest == *this);
}

ECameraRequests CameraRequest::getRequest() { return mRequest; }

ECameraTarget CameraRequest::getCamera() { return mCamera; }

bool CameraRequest::operator<(const CameraRequest& inputRequest) const
{
    return (inputRequest.mRequest < this->mRequest) || (inputRequest.mCamera < this->mCamera);
}

bool CameraRequest::operator==(const CameraRequest& inputRequest) const
{
    return (inputRequest.mRequest == this->mRequest) && (inputRequest.mCamera == this->mCamera);
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
