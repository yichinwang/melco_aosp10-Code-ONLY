/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "Camera/EventHandler/ImageShown/CameraImageShownFilter.h"
#include "Log/VehicleCameraDaemonLog.h"

using std::lock_guard;
using std::mutex;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

CameraImageShownFilter::CameraImageShownFilter(
    ICameraTypeProvider& cameraTypeProvider,
    IOptionCamTypeProvider& cameraOptionProvider,
    std::initializer_list<CamType> filteredCameraType,
    std::initializer_list<EOptionCamType> filteredCameraOptionType)
    : mCameraTypeProvider{cameraTypeProvider}
    , mCameraOptionProvider{cameraOptionProvider}
    , mFilteredCameraType{filteredCameraType}
    , mFilteredCameraOptionType{filteredCameraOptionType}

{
}

void CameraImageShownFilter::onCameraImageShown(const ECameraTarget camera)
{
    do {
        if (camera >= ECameraTarget::MAX_CAMERAS) {
            break;
        }

        if ((ECameraTarget::MainCam == camera) && !checkCameraType()) {
            break;
        }

        if (isValidSubCameraValue(camera) && !checkCameraOptionType(camera)) {
            break;
        }

        // pass none also
        notifySubscribers(camera);

    } while (false);
}

void CameraImageShownFilter::addCameraEventListener(ICameraImageShownEventListener& listener)
{
    lock_guard<mutex> lck(mMutex);
    auto newListener = mInternalListeners.insert(&listener);
    if (!newListener.second) {
        MLOGD(LogFuncId::NRVC,
              LogId::CameraImageShownFilter_addCameraEventListener_Insertion_failed);
    }
}

void CameraImageShownFilter::removeCameraEventListener(ICameraImageShownEventListener& listener)
{
    lock_guard<mutex> lck(mMutex);
    if (!mInternalListeners.erase(&listener)) {
        MLOGW(LogFuncId::NRVC,
              LogId::CameraImageShownFilter_removeCameraEventListener_Erase_failed);
    }
}

void CameraImageShownFilter::notifySubscribers(const ECameraTarget event)
{
    for (auto item : mInternalListeners) {
        if (item)
            item->onCameraImageShown(event);
    }
}

bool CameraImageShownFilter::checkCameraType()
{
    CamType cameraType = mCameraTypeProvider.getCameraType();

    return std::find(mFilteredCameraType.begin(), mFilteredCameraType.end(), cameraType) !=
           mFilteredCameraType.end();
}

bool CameraImageShownFilter::checkCameraOptionType(const ECameraTarget camera)
{
    bool result = false;

    int index = static_cast<int>(camera) - 1;

    std::vector<EOptionCamType> options = mCameraOptionProvider.getOrderedOptionCameras();

    if ((index >= 0) && (static_cast<size_t>(index) < options.size())) {
        EOptionCamType optionType = options.at(index);

        result = std::find(mFilteredCameraOptionType.begin(), mFilteredCameraOptionType.end(),
                           optionType) != mFilteredCameraOptionType.end();
    }
    return result;
}
}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
