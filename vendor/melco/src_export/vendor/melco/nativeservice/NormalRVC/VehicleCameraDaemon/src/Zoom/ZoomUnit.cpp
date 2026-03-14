/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ZoomUnit.h"

#include "ConfigProvider/RvcZoomPresentProvider.h"
#include "ConfigProvider/BodyTypesProvider.h"
#include "ConfigProvider/ProxiValueGetter.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

namespace {
constexpr uint8_t DRVC_SUPPORT_ZOOM = 1 << static_cast<uint8_t>(CamType::CT_DRVC);
constexpr uint8_t TRSC_SUPPORT_ZOOM = 1 << static_cast<uint8_t>(CamType::CT_TRSC_RVCM);

const std::map<CarlineType, uint8_t> ZOOM_CONFIGURATION{
    {CarlineType::CL_WL, DRVC_SUPPORT_ZOOM},
    {CarlineType::CL_D2, DRVC_SUPPORT_ZOOM | TRSC_SUPPORT_ZOOM},
    {CarlineType::CL_DD, DRVC_SUPPORT_ZOOM | TRSC_SUPPORT_ZOOM},
    {CarlineType::CL_DF, DRVC_SUPPORT_ZOOM | TRSC_SUPPORT_ZOOM},
    {CarlineType::CL_DP, DRVC_SUPPORT_ZOOM | TRSC_SUPPORT_ZOOM},
    {CarlineType::CL_DJ, DRVC_SUPPORT_ZOOM | TRSC_SUPPORT_ZOOM},
    {CarlineType::CL_DT, DRVC_SUPPORT_ZOOM | TRSC_SUPPORT_ZOOM},
    {CarlineType::CL_DT25, DRVC_SUPPORT_ZOOM | TRSC_SUPPORT_ZOOM}};

const std::string PROXI_REAR_VIEW_CAMERA_TYPE{"PROXI_REAR_VIEW_CAMERA_TYPE"};
const uint8_t RVC_TYPE_ANALOGIC{0};

bool isCarlineSupportZoom(CarlineType carline,
                          CamType cameraType,
                          const vehicleconfig::IVehicleConfigReader& proxiReader)
{
    bool result{false};

    auto configurationIter = ZOOM_CONFIGURATION.find(carline);
    if (configurationIter != std::end(ZOOM_CONFIGURATION)) {
        result = (configurationIter->second & (1 << static_cast<uint8_t>(cameraType)));
    }

    switch (carline) {
    case CarlineType::CL_DT:
    case CarlineType::CL_DJ:
    case CarlineType::CL_D2:
    case CarlineType::CL_DD:
    case CarlineType::CL_DP:
    case CarlineType::CL_DF:
        result &= RvcZoomPresentProvider(proxiReader).receiveParameter();
        break;
    case CarlineType::CL_DT25:
        if (BodyTypesProvider(proxiReader).receiveParameter() != EBodyTypes::TYPE_7) {
            if (ProxiValueGetter::isProxiValueEqual(PROXI_REAR_VIEW_CAMERA_TYPE, proxiReader,
                                                    RVC_TYPE_ANALOGIC)) {
                result = false;
            }
        }
        break;
    default:
        break;
    }

    return result;
}

};  // namespace

ZoomUnit::ZoomUnit(CamType camType,
                   CarlineType carline,
                   std::shared_ptr<IDispatcher> dispatcher,
                   std::shared_ptr<IChecker<SpeedData>> speedChecker,
                   IVehicleSpeedHandlerHolder& vehicleSpeedHandlerHolder,
                   const vehicleconfig::IVehicleConfigReader& reader)
    : mZoomManager{nullptr}
    , mZoomButtonHandler{nullptr}
    , mDispatcher{dispatcher}
    , mSpeedChecker{speedChecker}
{
    initZoomUnit(camType, carline, reader);

    if (mZoomButtonHandler) {
        vehicleSpeedHandlerHolder.registerListener(*mZoomButtonHandler);
    }
}

void ZoomUnit::initCameraImageShownSubscription(
    ListenersStack& listenersStack,
    ICameraImageShownSubscription& cameraEventSubscription) const
{
    if (mZoomButtonHandler) {
        listenersStack.push(
            [&] { cameraEventSubscription.addCameraEventListener(*mZoomButtonHandler); },
            [&] { cameraEventSubscription.removeCameraEventListener(*mZoomButtonHandler); });
    }
}

void ZoomUnit::initZoomUnit(CamType camType,
                            CarlineType carline,
                            const vehicleconfig::IVehicleConfigReader& reader)
{
    if (isCarlineSupportZoom(carline, camType, reader)) {
        auto zm = new ZoomManager{mDispatcher};
        mZoomManager = zm;
        mZoomButtonHandler = std::make_unique<ZoomButtonHandler>(*zm, mSpeedChecker);
    }
}

void ZoomUnit::subsribeOnSteeringAngle(
    ListenersContainer<ISteeringAngleListener>& steeringAngleEventNotifier)
{
    if (mZoomButtonHandler) {
        steeringAngleEventNotifier.addListener(*mZoomButtonHandler);
    }
}

void ZoomUnit::unsubsribeOnSteeringAngle(
    ListenersContainer<ISteeringAngleListener>& steeringAngleEventNotifier)
{
    if (mZoomButtonHandler) {
        steeringAngleEventNotifier.removeListener(*mZoomButtonHandler);
    }
}

void ZoomUnit::subscribeOnTrailerReverseAssistStatusStatus(
    ListenersContainer<ITrailerReverseAssistListener>& rgStatusNotifier)
{
    if (mZoomButtonHandler) {
        mListenersStack.registerListener(rgStatusNotifier, *mZoomButtonHandler);
    }
}

void ZoomUnit::subscribeOnShiftLeverPositionStatus(
    ListenersContainer<IShiftLeverPositionListener>& shiftLeverNotifier)
{
    if (mZoomButtonHandler) {
        mListenersStack.registerListener(shiftLeverNotifier, *mZoomButtonHandler);
    }
}

void ZoomUnit::subscribeOnZoomViewRespStatus(
    ListenersContainer<IZoomViewRespListener>& zoomViewRespNotifier)
{
    if (mZoomButtonHandler) {
        zoomViewRespNotifier.addListener(*mZoomButtonHandler);
    }
}

void ZoomUnit::unsubscribeOnZoomViewRespStatus(
    ListenersContainer<IZoomViewRespListener>& zoomViewRespNotifier)
{
    if (mZoomButtonHandler) {
        zoomViewRespNotifier.removeListener(*mZoomButtonHandler);
    }
}

void ZoomUnit::addZoomStateListener(IZoomStateChanger& zoomStateChanger)
{
    if (mZoomButtonHandler && mZoomManager != nullptr) {
        mListenersStack.registerListener(*mZoomButtonHandler, zoomStateChanger);

        mListenersStack.push([&] { mZoomManager->addListener(zoomStateChanger); },
                             [&] { mZoomManager->removeListener(zoomStateChanger); });
    }
}

void ZoomUnit::getZoomManager(android::sp<IZoomManager>& zoomManager)
{
    zoomManager = mZoomManager;
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
