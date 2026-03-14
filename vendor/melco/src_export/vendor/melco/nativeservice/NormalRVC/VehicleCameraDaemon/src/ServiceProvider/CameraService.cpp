/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "CameraService.h"
#include "Log/VehicleCameraDaemonLog.h"

using namespace android;
using namespace android::binder;
using namespace com::mitsubishielectric::ahu::normalrvc;

// Messages to be used as part of exceptions for Java clients:
namespace err_msg {
const char* SERVICE_NOT_ACTIVATED = "NormalRVCService is not activated yet";
const char* AIDL_RETURN_IS_NOT_INITIALIZED = "Returned value is not initialized";
const char* HMI_SURFACE_IS_NOT_INITIALIZED = "HMI surface is not initialized";
const char* UNABLE_TO_GET_GUIDELINE_SETTINGS = "Unable to get guideline settings";
const char* ENGINEERING_MODE_IS_NOT_ENABLED = "Engineering mode is not enabled";
const char* UNKNOWN_HATCH_STATUS = "Unknown hatch status";
const char* CAMERA_START_FAILED = "Camera start failed";
const char* CAMERA_STOP_FAILED = "Camera stop failed";
const char* PARKING_ASSISTANCE_IS_NOT_SUPPORTED = "Parking assistance is not supported";
const char* CAMERA_OPTION_IS_NOT_SUPPORTED = "Camera option is not supported";
const char* FAILED_TO_SEND_MORECAMSREQUEST_STATUS = "failed to send moreCamsRequestStatus to VCPU";
}  // namespace err_msg

CameraService::CameraService(
    std::weak_ptr<IEMFacade> emFacade,
    sp<IDiag>& diag,
    sp<ICameraIconManager>& cameraIconManager,
    sp<ITouchEventManager> touchEventManager,
    ISettingsUnit& settingsUnit,
    IZoomUnit& zoomUnit,
    ICameraStatusSubscription& cameraStatusSubscription,
    IDTCSubscription& dtcSubscription,
    IHatchStatusSubscription& hatchStatusSubscription,
    ITouchControlSubscription& touchControlSubscription,
    ICameraRoleSubscription& cameraRoleSubscription,
    std::weak_ptr<IDisplayViewSubscription> displayViewSubscription,
    std::weak_ptr<IServiceMoreCamsStsSubscription> moreCamsStsSubscription,
    std::weak_ptr<IOptionalCameraButtonPressSubscription> OptionalCameraButtonPressSubscription,
    ITouchControlStatusProvider& touchControlStatusProvider,
    ICameraRoleStatusProvider& cameraRoleStatusProvider,
    ICameraTypeProvider& cameraTypeProvider,
    std::weak_ptr<ICameraVideoInputChecker> videoInputChecker,
    IRVCStatusSubscriber& rvcStatusSubscriber,
    IHatchStatusProvider& hatchStatusProvider,
    std::weak_ptr<ISurfaceHolder> hmiSurfaceHolder,
    std::weak_ptr<IManualView> manualView,
    ICameraServiceActivator& cameraServiceActivator,
    std::weak_ptr<IVehicleConfigurationMismatch> vehicleConfigurationMismatch,
    android::sp<IParkingAssistanceManager> parkingAssistanceManager,
    android::sp<ICameraOptionsManager> cameraOptionsManager,
    std::weak_ptr<ICameraOptionsController> cameraOptionsController,
    std::weak_ptr<ServiceMoreCamsButtonHandler> serviceMoreCamsButtonHandler,
    ITRSCStatusSubscription& trscStatusSubscription,
    ITHAStatusSubscription& thaStatusSubscription,
    IGearEngagedStatusSubscription& gearEngagedStatusSubscription,
    IShiftLeverPositionSubscription& shiftLeverPositionSubscription,
    IReverseGearStatusSubscription& reverseGearStatusSubscription,
    ITrgLockOutPopUpSubscription& trgLockOutPopUpSubscription,
    IDynamicGridStatusSubscription& dynamicGridStatusSubscription,
    IStaticGridStatusSubscription& staticGridStatusSubscription,
    std::weak_ptr<ICameraDisplayViewProvider> cameraDisplayViewProvider,
    std::weak_ptr<ITargetCameraProvider> targetCameraProvider,
    std::weak_ptr<IDispatcher> userInputFlowDispatcher)
    : mEMFacade{emFacade}
    , mDiag{diag}
    , mCameraIconManager{cameraIconManager}
    , mTouchEventManager{touchEventManager}
    , mSettingsUnit{settingsUnit}
    , mZoomUnit{zoomUnit}
    , mCameraStatusSubscription{cameraStatusSubscription}
    , mDtcSubscription{dtcSubscription}
    , mHatchStatusSubscription{hatchStatusSubscription}
    , mTouchControlSubscription{touchControlSubscription}
    , mCameraRoleSubscription{cameraRoleSubscription}
    , mDisplayViewSubscription{displayViewSubscription}
    , mMoreCamsStsSubscription{moreCamsStsSubscription}
    , mOptionalCameraButtonPressSubscription{OptionalCameraButtonPressSubscription}
    , mTouchControlStatusProvider(touchControlStatusProvider)
    , mCameraRoleStatusProvider(cameraRoleStatusProvider)
    , mCameraTypeProvider{cameraTypeProvider}
    , mVideoInputChecker{videoInputChecker}
    , mRvcStatusSubscriber{rvcStatusSubscriber}
    , mHatchStatusProvider{hatchStatusProvider}
    , mHMISurfaceHolder{hmiSurfaceHolder}
    , mManualView{manualView}
    , mCameraServiceActivator{cameraServiceActivator}
    , mVehicleConfigurationMismatch{vehicleConfigurationMismatch}
    , mParkingAssistanceManager{parkingAssistanceManager}
    , mCameraOptionsManager{cameraOptionsManager}
    , mCameraOptionsController{cameraOptionsController}
    , mServiceMoreCamsButtonHandler(serviceMoreCamsButtonHandler)
    , mTRSCStatusSubscription{trscStatusSubscription}
    , mTHAStatusSubscription{thaStatusSubscription}
    , mGearEngagedStatusSubscription{gearEngagedStatusSubscription}
    , mShiftLeverPositionSubscription{shiftLeverPositionSubscription}
    , mReverseGearStatusSubscription{reverseGearStatusSubscription}
    , mTrgLockOutPopUpSubscription{trgLockOutPopUpSubscription}
    , mDynamicGridStatusSubscription{dynamicGridStatusSubscription}
    , mStaticGridStatusSubscription{staticGridStatusSubscription}
    , mCameraDisplayViewProvider{cameraDisplayViewProvider}
    , mTargetCameraProvider{targetCameraProvider}
    , mServiceRequestExecutor{
          std::make_unique<DispatchedServiceRequestExecutor>(cameraServiceActivator,
                                                             cameraTypeProvider,
                                                             manualView,
                                                             cameraOptionsController,
                                                             targetCameraProvider,
                                                             userInputFlowDispatcher)}
{
}

CameraService::~CameraService() { mCameraServiceActivator.deactivate(); }

Status CameraService::activate(const android::sp<IRVCStatusListener>& statusListener)
{
    MLOGI(LogFuncId::NRVC, LogId::CameraService_activate);
    if (mCameraTypeProvider.getCameraType() != CamType::CT_NOCAM) {
        mRvcStatusSubscriber.setIRVCStatusListener(statusListener);
    }
    else {
        MLOGD(LogFuncId::NRVC, LogId::CameraService_activate_UnavailableCamera);
    }

    return Status::ok();
}

Status CameraService::start(int cameraView) { return mServiceRequestExecutor->start(cameraView); }

Status CameraService::stop() { return mServiceRequestExecutor->stop(); }

Status CameraService::getCameraType(int32_t* _aidl_return)
{
    Status ret = Status::ok();
    MLOGD(LogFuncId::NRVC, LogId::CameraService_getCameraType);

    if (nullptr == _aidl_return) {
        MLOGW(LogFuncId::NRVC,
              LogId::CameraService_getCameraType_Cant_return_camera_type_aidl_return_is_null);
        ret = Status::fromServiceSpecificError(Status::EX_SERVICE_SPECIFIC,
                                               err_msg::AIDL_RETURN_IS_NOT_INITIALIZED);
    }
    else {
        int32_t cameraType{static_cast<int32_t>(mCameraTypeProvider.getCameraType())};
        *_aidl_return = cameraType;
        MLOGI(LogFuncId::NRVC, LogId::CameraService_getCameraType_Returning_camera_type,
              static_cast<uint32_t>(cameraType));
    }

    return ret;
}

android::binder::Status CameraService::getDisplayView(int32_t* _aidl_return)
{
    Status ret = Status::ok();
    MLOGD(LogFuncId::NRVC, LogId::CameraService_getDisplayView);

    if (nullptr == _aidl_return) {
        MLOGW(LogFuncId::NRVC,
              LogId::CameraService_getDisplayView_Cant_return_display_view_aidl_return_is_null);
        ret = Status::fromServiceSpecificError(Status::EX_SERVICE_SPECIFIC,
                                               err_msg::AIDL_RETURN_IS_NOT_INITIALIZED);
    }
    else {
        if (auto displayViewHandler = mCameraDisplayViewProvider.lock()) {
            int32_t displayView{static_cast<int32_t>(
                displayViewHandler->getCameraDisplayViewData().CameraDisplayView)};
            *_aidl_return = displayView;
            MLOGI(LogFuncId::NRVC, LogId::CameraService_getDisplayView_Returning_display_view,
                  static_cast<uint32_t>(displayView));
        }
        else {
            MLOGW(LogFuncId::NRVC, LogId::CameraService_getDisplayView_displayViewHandler_is_null);
        }
    }

    return ret;
}

android::binder::Status CameraService::isAllCamerasClosed(bool* _aidl_return)
{
    return mServiceRequestExecutor->isAllCamerasClosed(_aidl_return);
}

Status CameraService::getSurface(view::Surface* _aidl_return)
{
    Status ret = Status::ok();
    MLOGI(LogFuncId::NRVC, LogId::CameraService_getSurface);

    if (!mCameraServiceActivator.isActivated()) {
        ret = Status::fromServiceSpecificError(Status::EX_SERVICE_SPECIFIC,
                                               err_msg::SERVICE_NOT_ACTIVATED);
    }
    else if (nullptr == _aidl_return) {
        MLOGW(LogFuncId::NRVC,
              LogId::CameraService_getSurface_Cant_return_Surface_aidl_return_is_null);
        ret = Status::fromServiceSpecificError(Status::EX_SERVICE_SPECIFIC,
                                               err_msg::AIDL_RETURN_IS_NOT_INITIALIZED);
    }
    else {
        if (auto surfaceHolder = mHMISurfaceHolder.lock()) {
            auto surface = surfaceHolder->getSurface();
            if (nullptr == surface.get()) {
                MLOGW(LogFuncId::NRVC,
                      LogId::CameraService_getSurface_Cant_return_Surface_surface_is_null);
                ret = Status::fromServiceSpecificError(Status::EX_SERVICE_SPECIFIC,
                                                       err_msg::HMI_SURFACE_IS_NOT_INITIALIZED);
            }
            else {
                _aidl_return->name = android::String16(surfaceHolder->getSurfaceName().c_str());
                _aidl_return->graphicBufferProducer = surface->getIGraphicBufferProducer();
            }
        }
        else {
            MLOGW(LogFuncId::NRVC, LogId::CameraService_getSurface_HMI_surface_holder_is_null);
            ret = Status::fromServiceSpecificError(Status::EX_SERVICE_SPECIFIC,
                                                   err_msg::HMI_SURFACE_IS_NOT_INITIALIZED);
        }
    }

    return ret;
}

Status CameraService::getDiagnostic(android::sp<IDiag>* _aidl_return)
{
    auto ret = ::android::binder::Status::ok();

    if (!mCameraServiceActivator.isActivated())
        ret = Status::fromServiceSpecificError(Status::EX_SERVICE_SPECIFIC,
                                               err_msg::SERVICE_NOT_ACTIVATED);
    else if (!_aidl_return) {
        MLOGW(LogFuncId::NRVC, LogId::CameraService_getDiagnostic_aidl_return_is_null);

        ret = Status::fromServiceSpecificError(Status::EX_SERVICE_SPECIFIC,
                                               err_msg::AIDL_RETURN_IS_NOT_INITIALIZED);
    }
    else {
        *_aidl_return = mDiag;
    }

    return ret;
}

Status CameraService::getVideoInputStatus(int32_t* _aidl_return)
{
    Status ret = Status::ok();
    MLOGI(LogFuncId::NRVC, LogId::CameraService_getVideoInputStatus);

    if (nullptr == _aidl_return) {
        MLOGW(LogFuncId::NRVC, LogId::CameraService_getVideoInputStatus_aidl_return_is_null);
        ret = Status::fromServiceSpecificError(Status::EX_SERVICE_SPECIFIC);
    }
    else {
        auto inputChecker = mVideoInputChecker.lock();
        VideoInputStatus inputStatus = inputChecker
                                           ? inputChecker->getTargetCameraVideoInputStatus()
                                           : VideoInputStatus::UNDEFINED;
        *_aidl_return = static_cast<int32_t>(inputStatus);
    }

    return ret;
}

Status CameraService::getDelaySetting(bool* _aidl_return)
{
    Status ret = Status::ok();
    MLOGD(LogFuncId::NRVC, LogId::CameraService_getDelaySetting);

    if (nullptr == _aidl_return) {
        MLOGW(LogFuncId::NRVC, LogId::CameraService_getDelaySetting_aidl_return_is_null);
        ret = Status::fromServiceSpecificError(Status::EX_SERVICE_SPECIFIC,
                                               err_msg::AIDL_RETURN_IS_NOT_INITIALIZED);
    }
    else {
        auto delayValuePtr =
            mSettingsUnit.getSettingValue(ESettingType::DELAY).get<EVehicleSettingStatus>();

        *_aidl_return = delayValuePtr && *delayValuePtr == EVehicleSettingStatus::ON;

        MLOGI(LogFuncId::NRVC, LogId::CameraService_getDelaySetting_Returning_delay_setting,
              *_aidl_return);
    }
    return ret;
}

Status CameraService::setDelaySetting(bool onoff, bool* _aidl_return)
{
    Status ret = Status::ok();
    MLOGI(LogFuncId::NRVC, LogId::CameraService_setDelaySetting, onoff);

    if (nullptr == _aidl_return) {
        MLOGW(LogFuncId::NRVC, LogId::CameraService_setDelaySetting_aidl_return_is_null);
        ret = Status::fromServiceSpecificError(Status::EX_SERVICE_SPECIFIC,
                                               err_msg::AIDL_RETURN_IS_NOT_INITIALIZED);
    }
    else {
        SettingsVariant variant;
        variant.set<EVehicleSettingStatus>(onoff ? EVehicleSettingStatus::ON
                                                 : EVehicleSettingStatus::OFF);
        mSettingsUnit.setSettingValue(ESettingType::DELAY, std::move(variant));

        *_aidl_return = true;
    }

    return ret;
}

Status CameraService::getGuidelineSetting(bool* _aidl_return)
{
    Status ret = Status::ok();
    MLOGD(LogFuncId::NRVC, LogId::CameraService_getGuidelineSetting);

    if (nullptr == _aidl_return) {
        MLOGW(
            LogFuncId::NRVC,
            LogId::
                CameraService_getGuidelineSetting_Cant_return_guideline_setting_aidl_return_is_null);
        ret = Status::fromServiceSpecificError(Status::EX_SERVICE_SPECIFIC,
                                               err_msg::AIDL_RETURN_IS_NOT_INITIALIZED);
    }
    else {
        auto gridlineValuePtr = mSettingsUnit.getSettingValue(ESettingType::DYNAMIC_GUIDELINE)
                                    .get<EVehicleSettingStatus>();

        *_aidl_return = gridlineValuePtr && *gridlineValuePtr == EVehicleSettingStatus::ON;

        MLOGI(LogFuncId::NRVC, LogId::CameraService_getGuidelineSetting_Returning_guideline_setting,
              *_aidl_return);
    }

    return ret;
}

Status CameraService::setGuidelineSetting(bool onoff, bool* _aidl_return)
{
    Status ret = Status::ok();
    MLOGD(LogFuncId::NRVC, LogId::CameraService_setGuidelineSetting, onoff);

    if (!_aidl_return) {
        MLOGW(LogFuncId::NRVC, LogId::CameraService_setGuidelineSetting_aidl_return_is_null);
        ret = Status::fromServiceSpecificError(Status::EX_SERVICE_SPECIFIC,
                                               err_msg::AIDL_RETURN_IS_NOT_INITIALIZED);
    }
    else {
        SettingsVariant variant;
        variant.set<EVehicleSettingStatus>(onoff ? EVehicleSettingStatus::ON
                                                 : EVehicleSettingStatus::OFF);
        mSettingsUnit.setSettingValue(ESettingType::DYNAMIC_GUIDELINE, std::move(variant));

        *_aidl_return = true;
    }

    return ret;
}

Status CameraService::addSettingsListener(const android::sp<ISettingsListener>& listener)
{
    MLOGI(LogFuncId::NRVC, LogId::CameraService_addSettingsListener);
    mSettingsUnit.addSettingsSubscriptionListener(listener);
    return Status::ok();
}

Status CameraService::removeSettingsListener(const android::sp<ISettingsListener>& listener)
{
    MLOGI(LogFuncId::NRVC, LogId::CameraService_removeSettingsListener);
    mSettingsUnit.removeSettingsSubscriptionListener(listener);
    return Status::ok();
}

Status CameraService::addCameraStatusListener(const android::sp<ICameraStatusListener>& listener)
{
    MLOGI(LogFuncId::NRVC, LogId::CameraService_addCameraStatusListener);
    mCameraStatusSubscription.addSubscriber(listener);
    return Status::ok();
}

Status CameraService::removeCameraStatusListener(const android::sp<ICameraStatusListener>& listener)
{
    MLOGI(LogFuncId::NRVC, LogId::CameraService_removeCameraStatusListener);
    mCameraStatusSubscription.removeSubscriber(listener);
    return Status::ok();
}

Status CameraService::addTrgLockOutPopUpListener(
    const android::sp<ITrgLockOutPopUpListener>& listener)
{
    MLOGI(LogFuncId::NRVC, LogId::CameraService_addTrgLockOutPopUpListener);
    mTrgLockOutPopUpSubscription.addSubscriber(listener);
    return Status::ok();
}
Status CameraService::removeTrgLockOutPopUpListener(
    const android::sp<ITrgLockOutPopUpListener>& listener)
{
    MLOGI(LogFuncId::NRVC, LogId::CameraService_removeTrgLockOutPopUpListener);
    mTrgLockOutPopUpSubscription.removeSubscriber(listener);
    return Status::ok();
}

Status CameraService::addDynamicGridStatusListener(
    const android::sp<IDynamicGridStatusListener>& listener)
{
    MLOGI(LogFuncId::NRVC, LogId::CameraService_addDynamicGridStatusListener);
    mDynamicGridStatusSubscription.addSubscriber(listener);
    return Status::ok();
}

Status CameraService::removeDynamicGridStatusListener(
    const android::sp<IDynamicGridStatusListener>& listener)
{
    MLOGI(LogFuncId::NRVC, LogId::CameraService_removeDynamicGridStatusListener);
    mDynamicGridStatusSubscription.removeSubscriber(listener);
    return Status::ok();
}

Status CameraService::addStaticGridStatusListener(
    const android::sp<IStaticGridStatusListener>& listener)
{
    MLOGI(LogFuncId::NRVC, LogId::CameraService_addStaticGridStatusListener);
    mStaticGridStatusSubscription.addSubscriber(listener);
    return Status::ok();
}

Status CameraService::removeStaticGridStatusListener(
    const android::sp<IStaticGridStatusListener>& listener)
{
    MLOGI(LogFuncId::NRVC, LogId::CameraService_removeStaticGridStatusListener);
    mStaticGridStatusSubscription.removeSubscriber(listener);
    return Status::ok();
}

Status CameraService::addDTCListener(const android::sp<IDTCListener>& listener)
{
    MLOGI(LogFuncId::NRVC, LogId::CameraService_addDTCListener);
    mDtcSubscription.addSubscriber(listener);
    return Status::ok();
}

Status CameraService::removeDTCListener(const android::sp<IDTCListener>& listener)
{
    MLOGI(LogFuncId::NRVC, LogId::CameraService_removeDTCListener);
    mDtcSubscription.removeSubscriber(listener);
    return Status::ok();
}

Status CameraService::addHatchStatusListener(const android::sp<IHatchStatusListener>& listener)
{
    MLOGI(LogFuncId::NRVC, LogId::CameraService_addHatchStatusListener_Adding_listener);
    mHatchStatusSubscription.addSubscriber(listener);
    return Status::ok();
}

Status CameraService::removeHatchStatusListener(const android::sp<IHatchStatusListener>& listener)
{
    MLOGI(LogFuncId::NRVC, LogId::CameraService_removeHatchStatusListener_Removing_listener);
    mHatchStatusSubscription.removeSubscriber(listener);
    return Status::ok();
}

Status CameraService::getHatchOpenedStatus(bool* _aidl_return)
{
    Status ret = Status::ok();

    if (nullptr == _aidl_return) {
        MLOGW(LogFuncId::NRVC, LogId::CameraService_getHatchOpenedStatus_aidl_return_is_null);
        ret = Status::fromServiceSpecificError(Status::EX_SERVICE_SPECIFIC,
                                               err_msg::AIDL_RETURN_IS_NOT_INITIALIZED);
    }
    else {
        bool status;
        if (mHatchStatusProvider.getHatchOpenedStatus(status)) {
            *_aidl_return = status;
            MLOGI(LogFuncId::NRVC, LogId::CameraService_getHatchOpenedStatus, status);
        }
        else {  // Hatch status is not known yet:
            ret = Status::fromServiceSpecificError(Status::EX_SERVICE_SPECIFIC,
                                                   err_msg::UNKNOWN_HATCH_STATUS);
        }
    }
    return ret;
}

Status CameraService::addShiftLeverPositionListener(
    const android::sp<IShiftLeverPositionListenerExt>& listener)
{
    MLOGI(LogFuncId::NRVC, LogId::CameraService_addShiftLeverPositionListener_Adding_listener);
    mShiftLeverPositionSubscription.addSubscriber(listener);
    return Status::ok();
}

Status CameraService::removeShiftLeverPositionListener(
    const android::sp<IShiftLeverPositionListenerExt>& listener)
{
    MLOGI(LogFuncId::NRVC, LogId::CameraService_removeShiftLeverPositionListener_Removing_listener);
    mShiftLeverPositionSubscription.removeSubscriber(listener);
    return Status::ok();
}

Status CameraService::addTRSCStatusListener(const android::sp<ITRSCStatusListenerExt>& listener)
{
    MLOGI(LogFuncId::NRVC, LogId::CameraService_addTRSCStatusListener_Adding_listener);
    mTRSCStatusSubscription.addSubscriber(listener);
    return Status::ok();
}

Status CameraService::removeTRSCStatusListener(const android::sp<ITRSCStatusListenerExt>& listener)
{
    MLOGI(LogFuncId::NRVC, LogId::CameraService_removeTRSCStatusListener_Removing_listener);
    mTRSCStatusSubscription.removeSubscriber(listener);
    return Status::ok();
}

Status CameraService::addTHAStatusListener(const android::sp<ITHAStatusListenerExt>& listener)
{
    MLOGI(LogFuncId::NRVC, LogId::CameraService_addTHAStatusListener_Adding_listener);
    mTHAStatusSubscription.addSubscriber(listener);
    return Status::ok();
}

Status CameraService::removeTHAStatusListener(const android::sp<ITHAStatusListenerExt>& listener)
{
    MLOGI(LogFuncId::NRVC, LogId::CameraService_removeTHAStatusListener_Removing_listener);
    mTHAStatusSubscription.removeSubscriber(listener);
    return Status::ok();
}

Status CameraService::addGearEngagedStatusListener(
    const android::sp<IGearEngagedStatusListenerExt>& listener)
{
    MLOGI(LogFuncId::NRVC, LogId::CameraService_addGearEngagedStatusListener_Adding_listener);
    mGearEngagedStatusSubscription.addSubscriber(listener);
    return Status::ok();
}

Status CameraService::removeGearEngagedStatusListener(
    const android::sp<IGearEngagedStatusListenerExt>& listener)
{
    MLOGI(LogFuncId::NRVC, LogId::CameraService_removeGearEngagedStatusListener_Removing_listener);
    mGearEngagedStatusSubscription.removeSubscriber(listener);
    return Status::ok();
}

Status CameraService::addReverseGearStatusListener(
    const android::sp<IReverseGearStatusListenerExt>& listener)
{
    MLOGI(LogFuncId::NRVC, LogId::CameraService_addReverseGearStatusListener_Adding_listener);
    mReverseGearStatusSubscription.addSubscriber(listener);
    return Status::ok();
}

Status CameraService::removeReverseGearStatusListener(
    const android::sp<IReverseGearStatusListenerExt>& listener)
{
    MLOGI(LogFuncId::NRVC, LogId::CameraService_removeReverseGearStatusListener_Removing_listener);
    mReverseGearStatusSubscription.removeSubscriber(listener);
    return Status::ok();
}

Status CameraService::addTouchControlListener(const android::sp<ITouchControlListener>& listener)
{
    MLOGI(LogFuncId::NRVC, LogId::CameraService_addTouchControlListener);
    mTouchControlSubscription.addSubscriber(listener);
    return Status::ok();
}

Status CameraService::removeTouchControlListener(const android::sp<ITouchControlListener>& listener)
{
    MLOGI(LogFuncId::NRVC, LogId::CameraService_removeTouchControlListener);
    mTouchControlSubscription.removeSubscriber(listener);
    return Status::ok();
}

Status CameraService::addCameraRoleStatusListener(
    const android::sp<ICameraRoleStatusListener>& listener)
{
    MLOGI(LogFuncId::NRVC, LogId::CameraService_addSwitchCameraRoleSubscription);
    mCameraRoleSubscription.addSubscriber(listener);
    return Status::ok();
}

Status CameraService::removeCameraRoleStatusListener(
    const android::sp<ICameraRoleStatusListener>& listener)
{
    MLOGI(LogFuncId::NRVC, LogId::CameraService_removeSwitchCameraRoleSubscription);
    mCameraRoleSubscription.removeSubscriber(listener);
    return Status::ok();
}

Status CameraService::isCameraRoleChanged(bool* _aidl_return)
{
    Status ret = Status::ok();

    if (nullptr == _aidl_return) {
        MLOGW(LogFuncId::NRVC,
              LogId::CameraService_getCameraRoleStatusProvider_aidl_return_is_null);
        ret = Status::fromServiceSpecificError(Status::EX_SERVICE_SPECIFIC,
                                               err_msg::AIDL_RETURN_IS_NOT_INITIALIZED);
    }
    else {
        *_aidl_return = mCameraRoleStatusProvider.isCameraRoleChanged();
        MLOGI(LogFuncId::NRVC,
              LogId::CameraService_getCameraRoleStatusProvider_Returning_touch_control_status,
              *_aidl_return);
    }
    return ret;
}

Status CameraService::addDisplayViewListener(const android::sp<IDisplayViewListener>& listener)
{
    Status status{Status::ok()};
    MLOGI(LogFuncId::NRVC, LogId::CameraService_addDisplayViewListener);

    if (auto subscription = mDisplayViewSubscription.lock()) {
        subscription->addSubscriber(listener);
    }
    else {
        MLOGW(
            LogFuncId::NRVC,
            LogId::
                CameraService_addDisplayViewListener_Display_view_notifications_are_not_supported);
    }

    return status;
}

Status CameraService::removeDisplayViewListener(const android::sp<IDisplayViewListener>& listener)
{
    Status status{Status::ok()};
    MLOGI(LogFuncId::NRVC, LogId::CameraService_removeDisplayViewListener);

    if (auto subscription = mDisplayViewSubscription.lock()) {
        subscription->removeSubscriber(listener);
    }
    else {
        MLOGW(
            LogFuncId::NRVC,
            LogId::
                CameraService_removeDisplayViewListener_Display_view_notifications_are_not_supported);
    }

    return status;
}

Status CameraService::moreCamsRequestStatus(bool pressed)
{
    Status result{Status::ok()};
    MLOGI(LogFuncId::NRVC, LogId::CameraService_moreCamsRequestStatus,
          static_cast<uint8_t>(pressed));

    if (auto notifier = mServiceMoreCamsButtonHandler.lock()) {
        if (!notifier->processMoreCamsStatus(pressed)) {
            result = Status::fromServiceSpecificError(
                Status::EX_SERVICE_SPECIFIC, err_msg::FAILED_TO_SEND_MORECAMSREQUEST_STATUS);
            MLOGW(LogFuncId::NRVC,
                  LogId::CameraService_moreCamsRequestStatus_failed_to_send_status);
        }
    }
    else {
        MLOGW(LogFuncId::NRVC, LogId::CameraService_moreCamsRequestStatus_not_supported);
    }

    return result;
}

Status CameraService::addMoreCamsStsListener(
    const android::sp<IServiceMoreCamsStsListener>& listener)
{
    Status status{Status::ok()};
    MLOGI(LogFuncId::NRVC, LogId::CameraService_addMoreCamsStsListener);

    if (auto subscription = mMoreCamsStsSubscription.lock()) {
        subscription->addSubscriber(listener);
    }
    else {
        MLOGW(LogFuncId::NRVC,
              LogId::
                  CameraService_addMoreCamsStsListener_MoreCamsSts_notifications_are_not_supported);
    }

    return status;
}

Status CameraService::removeMoreCamsStsListener(
    const android::sp<IServiceMoreCamsStsListener>& listener)
{
    Status status{Status::ok()};

    MLOGI(LogFuncId::NRVC, LogId::CameraService_removeMoreCamsStsListener);

    if (auto subscription = mMoreCamsStsSubscription.lock()) {
        subscription->removeSubscriber(listener);
    }
    else {
        MLOGW(
            LogFuncId::NRVC,
            LogId::
                CameraService_removeMoreCamsStsListener_MoreCamsSts_notifications_are_not_supported);
    }

    return status;
}

Status CameraService::addOptionalCameraButtonPressListener(
    const android::sp<IOptionalCameraButtonPressListener>& listener)
{
    Status status{Status::ok()};
    MLOGI(LogFuncId::NRVC, LogId::CameraService_addOptionalCameraButtonPressListener);

    if (auto subscription = mOptionalCameraButtonPressSubscription.lock()) {
        subscription->addSubscriber(listener);
    }
    else {
        MLOGW(
            LogFuncId::NRVC,
            LogId::
                CameraService_addOptionalCameraButtonPressListener_OptionalCameraButtonPress_notifications_are_not_supported);
    }

    return status;
}

Status CameraService::removeOptionalCameraButtonPressListener(
    const android::sp<IOptionalCameraButtonPressListener>& listener)
{
    Status status{Status::ok()};

    MLOGI(LogFuncId::NRVC, LogId::CameraService_removeOptionalCameraButtonPressListener);

    if (auto subscription = mOptionalCameraButtonPressSubscription.lock()) {
        subscription->removeSubscriber(listener);
    }
    else {
        MLOGW(
            LogFuncId::NRVC,
            LogId::
                CameraService_removeOptionalCameraButtonPressListener_OptionalCameraButtonPress_notifications_are_not_supported);
    }

    return status;
}

Status CameraService::isTouchControlRoleChanged(bool* _aidl_return)
{
    Status ret = Status::ok();

    if (nullptr == _aidl_return) {
        MLOGW(LogFuncId::NRVC,
              LogId::CameraService_getTouchControlStatusProvider_aidl_return_is_null);
        ret = Status::fromServiceSpecificError(Status::EX_SERVICE_SPECIFIC,
                                               err_msg::AIDL_RETURN_IS_NOT_INITIALIZED);
    }
    else {
        *_aidl_return = mTouchControlStatusProvider.isRoleChanged();
        MLOGI(LogFuncId::NRVC,
              LogId::CameraService_getTouchControlStatusProvider_Returning_touch_control_status,
              *_aidl_return);
    }
    return ret;
}

Status CameraService::enableEngineeringMode(bool* _aidl_return)
{
    std::lock_guard<std::mutex> lock(mMutex);
    MLOGI(LogFuncId::NRVC, LogId::CameraService_enableEngineeringMode);
    Status ret = Status::ok();

    auto emFacade = mEMFacade.lock();
    if (emFacade == nullptr) {
        *_aidl_return = true;
    }
    else if (!mCameraServiceActivator.isActivated()) {
        MLOGD(LogFuncId::NRVC, LogId::CameraService_enableEngineeringMode_Service_did_not_activate);
        ret = Status::fromServiceSpecificError(Status::EX_SERVICE_SPECIFIC,
                                               err_msg::SERVICE_NOT_ACTIVATED);
    }
    else if (nullptr == _aidl_return) {
        MLOGW(LogFuncId::NRVC, LogId::CameraService_enableEngineeringMode_aidl_return_is_null);
        ret = Status::fromServiceSpecificError(Status::EX_SERVICE_SPECIFIC,
                                               err_msg::AIDL_RETURN_IS_NOT_INITIALIZED);
    }
    else if (emFacade->isEnabled()) {
        MLOGI(LogFuncId::NRVC, LogId::CameraService_enableEngineeringMode_EngMode_enabled);
        *_aidl_return = true;
    }
    else {
        if (CamType::CT_NOCAM != mCameraTypeProvider.getCameraType() && emFacade->enable()) {
            *_aidl_return = true;
        }
        else {
            *_aidl_return = false;
        }
    }

    return ret;
}

Status CameraService::disableEngineeringMode(bool* _aidl_return)
{
    MLOGI(LogFuncId::NRVC, LogId::CameraService_disableEngineeringMode);

    Status ret = Status::ok();
    if (!mCameraServiceActivator.isActivated()) {
        ret = Status::fromServiceSpecificError(Status::EX_SERVICE_SPECIFIC,
                                               err_msg::SERVICE_NOT_ACTIVATED);
    }
    else if (nullptr == _aidl_return) {
        MLOGW(LogFuncId::NRVC, LogId::CameraService_disableEngineeringMode_aidl_return_is_null);
        ret = Status::fromServiceSpecificError(Status::EX_SERVICE_SPECIFIC,
                                               err_msg::AIDL_RETURN_IS_NOT_INITIALIZED);
    }
    else {
        *_aidl_return = true;
    }
    return ret;
}

Status CameraService::getEngineeringMode(android::sp<IEngineeringMode>* _aidl_return)
{
    std::lock_guard<std::mutex> lock(mMutex);
    MLOGI(LogFuncId::NRVC, LogId::CameraService_getEngineeringMode);
    Status ret = Status::ok();

    auto emFacade = mEMFacade.lock();
    if (emFacade == nullptr) {
        *_aidl_return = nullptr;
    }
    else if (!mCameraServiceActivator.isActivated()) {
        ret = Status::fromServiceSpecificError(Status::EX_SERVICE_SPECIFIC,
                                               err_msg::SERVICE_NOT_ACTIVATED);
    }
    else if (nullptr == _aidl_return) {
        MLOGW(LogFuncId::NRVC, LogId::CameraService_getEngineeringMode_aidl_return_is_null);
        ret = Status::fromServiceSpecificError(Status::EX_SERVICE_SPECIFIC,
                                               err_msg::AIDL_RETURN_IS_NOT_INITIALIZED);
    }
    else if (!emFacade->isEnabled()) {
        *_aidl_return = nullptr;
        ret = Status::fromServiceSpecificError(Status::EX_SERVICE_SPECIFIC,
                                               err_msg::ENGINEERING_MODE_IS_NOT_ENABLED);
    }
    else {
        emFacade->getEngineeringMode(*_aidl_return);
    }

    return ret;
}

Status CameraService::getCameraIconManager(android::sp<ICameraIconManager>* _aidl_return)
{
    MLOGI(LogFuncId::NRVC, LogId::CameraService_getCameraIconManager);
    Status ret = Status::ok();
    if (nullptr == _aidl_return) {
        MLOGW(LogFuncId::NRVC, LogId::CameraService_getCameraIconManager_aidl_return_is_null);
        ret = Status::fromServiceSpecificError(Status::EX_SERVICE_SPECIFIC,
                                               err_msg::AIDL_RETURN_IS_NOT_INITIALIZED);
    }
    else {
        *_aidl_return = mCameraIconManager;
    }
    return ret;
}

Status CameraService::getSettingManager(android::sp<ISettingManager>* _aidl_return)
{
    MLOGI(LogFuncId::NRVC, LogId::CameraService_getSettingManager);
    Status ret = Status::ok();
    if (nullptr == _aidl_return) {
        MLOGW(LogFuncId::NRVC, LogId::CameraService_getSettingManager_aidl_return_is_null);
        ret = Status::fromServiceSpecificError(Status::EX_SERVICE_SPECIFIC,
                                               err_msg::AIDL_RETURN_IS_NOT_INITIALIZED);
    }
    else {
        mSettingsUnit.getSettingManager(*_aidl_return);
    }
    return ret;
}

Status CameraService::getTouchEventManager(android::sp<ITouchEventManager>* _aidl_return)
{
    MLOGI(LogFuncId::NRVC, LogId::CameraService_getTouchEventManager);
    Status ret = Status::ok();
    if (nullptr == _aidl_return) {
        MLOGW(LogFuncId::NRVC, LogId::CameraService_getTouchEventManager_aidl_return_is_null);
        ret = Status::fromServiceSpecificError(Status::EX_SERVICE_SPECIFIC,
                                               err_msg::AIDL_RETURN_IS_NOT_INITIALIZED);
    }
    else {
        *_aidl_return = mTouchEventManager;
    }
    return ret;
}

Status CameraService::isEngineeringMode(bool* _aidl_return)
{
    std::lock_guard<std::mutex> lock(mMutex);
    Status ret = Status::ok();

    auto emFacade = mEMFacade.lock();
    if (emFacade == nullptr) {
        *_aidl_return = false;
    }
    else if (nullptr == _aidl_return) {
        MLOGW(LogFuncId::NRVC, LogId::CameraService_isEngineeringMode_aidl_return_is_null);
        ret = Status::fromServiceSpecificError(Status::EX_SERVICE_SPECIFIC,
                                               err_msg::AIDL_RETURN_IS_NOT_INITIALIZED);
    }
    else {
        *_aidl_return = emFacade->isEnabled();
        MLOGI(LogFuncId::NRVC, LogId::CameraService_isEngineeringMode, *_aidl_return);
    }
    return ret;
}

Status CameraService::getZoomManager(android::sp<IZoomManager>* _aidl_return)
{
    MLOGI(LogFuncId::NRVC, LogId::CameraService_getZoomManager);
    Status ret = Status::ok();
    if (nullptr == _aidl_return) {
        MLOGW(LogFuncId::NRVC, LogId::CameraService_getZoomManager_aidl_return_is_null);
        ret = Status::fromServiceSpecificError(Status::EX_SERVICE_SPECIFIC,
                                               err_msg::AIDL_RETURN_IS_NOT_INITIALIZED);
    }
    else {
        mZoomUnit.getZoomManager(*_aidl_return);
    }
    return ret;
}

Status CameraService::getParkingAssistanceManager(
    android::sp<IParkingAssistanceManager>* _aidl_return)
{
    MLOGI(LogFuncId::NRVC, LogId::CameraService_getParkingAssistanceManager);
    Status ret = Status::ok();
    if (nullptr == _aidl_return) {
        MLOGW(LogFuncId::NRVC,
              LogId::CameraService_getParkingAssistanceManager_aidl_return_is_null);
        ret = Status::fromServiceSpecificError(Status::EX_SERVICE_SPECIFIC,
                                               err_msg::AIDL_RETURN_IS_NOT_INITIALIZED);
    }
    else {
        if (mParkingAssistanceManager != nullptr) {
            *_aidl_return = mParkingAssistanceManager;
        }
        else {
            MLOGW(LogFuncId::NRVC,
                  LogId::CameraService_getParkingAssistanceManager_PAM_is_not_supported);
            ret = Status::fromServiceSpecificError(Status::EX_SERVICE_SPECIFIC,
                                                   err_msg::PARKING_ASSISTANCE_IS_NOT_SUPPORTED);
        }
    }
    return ret;
}

Status CameraService::isVehicleConfigurationMatch(bool* _aidl_return)
{
    MLOGI(LogFuncId::NRVC, LogId::CameraService_isVehicleConfigurationMatch);
    Status ret = Status::ok();
    if (nullptr == _aidl_return) {
        MLOGW(LogFuncId::NRVC,
              LogId::CameraService_isVehicleConfigurationMatch_aidl_return_is_null);
        ret = Status::fromServiceSpecificError(Status::EX_SERVICE_SPECIFIC);
    }
    else {
        auto vehicleConfigurationMismatch = mVehicleConfigurationMismatch.lock();
        *_aidl_return = vehicleConfigurationMismatch
                            ? vehicleConfigurationMismatch->isVehicleConfigurationMatch()
                            : false;
        MLOGD(LogFuncId::NRVC,
              LogId::CameraService_isVehicleConfigurationMatch_Returning_vehicle_config_status,
              *_aidl_return);
    }

    return ret;
}

Status CameraService::getICameraOptionsManager(::android::sp<ICameraOptionsManager>* _aidl_return)
{
    Status ret = Status::ok();

    MLOGI(LogFuncId::NRVC, LogId::CameraService_getICameraOptionsManager);

    do {
        if (nullptr == _aidl_return) {
            MLOGW(LogFuncId::NRVC,
                  LogId::CameraService_getICameraOptionsManager_aidl_return_is_null);
            ret = Status::fromServiceSpecificError(Status::EX_SERVICE_SPECIFIC,
                                                   err_msg::AIDL_RETURN_IS_NOT_INITIALIZED);

            break;
        }

        if (mCameraOptionsManager == nullptr) {
            MLOGW(LogFuncId::NRVC,
                  LogId::CameraService_getICameraOptionsManager_camera_options_are_not_supported);
            ret = Status::fromServiceSpecificError(Status::EX_SERVICE_SPECIFIC,
                                                   err_msg::CAMERA_OPTION_IS_NOT_SUPPORTED);
        }

        *_aidl_return = mCameraOptionsManager;

    } while (false);

    return ret;
}

void CameraService::activate() { mCameraServiceActivator.activate(); }
