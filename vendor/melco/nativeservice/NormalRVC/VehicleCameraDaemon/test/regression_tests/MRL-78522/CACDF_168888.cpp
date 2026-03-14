/*
 * COPYRIGHT (C) 2023 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "AidlRelated/Mocks/MockICameraIconStatusListener.h"
#include "AidlRelated/Mocks/MockICameraOptionsStatusListener.h"
#include "AidlRelated/Mocks/MockICameraStatusListener.h"
#include "AidlRelated/Mocks/MockIRVCStatusListener.h"
#include "AndroidInitMockHolder.h"
#include "Base/FileWrapper/FileWrapperFactoryMockHolder.h"
#include "ConfigProvider/ETransmissionEquipped.h"
#include "CpuComm/MockICpuComHolder.h"
#include "DisplayAPI/DisplayAPIMockHolder.h"
#include "ISM/BootdClientCreatorMockHolder.h"
#include "NCDMain/CarLineBase.h"
#include "NativeWindow/NativeWindowMockHolder.h"
#include "PowerManagement/MockNativeClient.h"
#include "QCarCam/QCarCamMockHolder.h"
#include "Settings/SettingsConstants.h"
#include "Surface/SurfaceComposerMockHolder.h"
#include "Surface/SurfaceControlMocksHolder.h"
#include "Surface/SurfaceMocksHolder.h"
#include "TouchEvents/TouchControlSubscription/MockITouchControlListener.h"
#include "VehicleConfig/VehicleConfigReaderMockHolder.h"
#include "com/mitsubishielectric/ahu/normalrvc/ICameraOptionsManager.h"
#include "com/mitsubishielectric/ahu/normalrvc/ICameraOptionsStatusListener.h"
#include "com/mitsubishielectric/ahu/normalrvc/ICameraStatusListener.h"
#include "gmock/gmock-actions.h"
#include "gmock/gmock-more-actions.h"
#include "test/functional_tests/SAD_v2/FunctionalTestsConstants.h"
#include "test/functional_tests/SAD_v2/FunctionalTestsEnums.h"
#include "test/functional_tests/SAD_v2/General/NCDCreator.h"
#include "test/functional_tests/SAD_v2/General/SequenceBase.h"
#include "test/functional_tests/SAD_v2/NotificationCounter.h"

#include <algorithm>
#include <chrono>
#include <mutex>
#include <random>
#include <thread>

namespace com::mitsubishielectric::ahu::normalrvc {

namespace {

std::chrono::milliseconds getRandomDelay()
{
    static std::random_device sRD;
    static std::default_random_engine sGen(sRD());
    static std::uniform_int_distribution<> sDist(20, 100);
    return std::chrono::milliseconds(sDist(sGen));
}

}  // namespace

class CACDF_168888_Sequence
    : public SequenceBase
    , public FileWrapperFactoryMockHolder
    , public VehicleConfigReaderMockHolder
    , public AndroidInitMockHolder
    , public BootdClientCreatorMockHolder
    , public QCarCamMockHolder
    , public MockICpuComHolder
    , public SurfaceControlMocksHolder
    , public SurfaceMocksHolder
    , public SurfaceComposerMockHolder
    , public DisplayAPIMockHolder
    , public NativeWindowMockHolder {
public:
    void setUpSuppression() override
    {
        EXPECT_CALL(getFileWrapperFactoryMock(),
                    createFileWrapper(me_devinfo::DEVICE_PATH, EOpenMode::ReadFromFile));
        EXPECT_CALL(getFileWrapperFactoryMock(),
                    createFileWrapper(
                        "/data/vendor/vehiclecameradaemon/Engineering_Default_Camera_Config.xml",
                        EOpenMode::ReadFromFile))
            .Times(AnyNumber());
        EXPECT_CALL(getFileWrapperFactoryMock(),
                    createFileWrapper(
                        "/data/vendor/vehiclecameradaemon/Engineering_Default_Camera_Config.xml",
                        EOpenMode::WriteToFile))
            .Times(AnyNumber());

        EXPECT_CALL(getVehicleConfigMock(), getByte(_, _)).WillRepeatedly(Return(0));

        EXPECT_CALL(getAndroidInitMock(), property_get(_, _, _)).WillRepeatedly(Return(1));
        EXPECT_CALL(getAndroidInitMock(), property_set(_, _)).WillRepeatedly(Return(1));

        // qcarcam
        EXPECT_CALL(getQCarCamMock(), qcarcam_initialize(_));
        EXPECT_CALL(getQCarCamMock(), qcarcam_switch_to_logcat());
        EXPECT_CALL(getQCarCamMock(), qcarcam_uninitialize());
        EXPECT_CALL(getQCarCamMock(), qcarcam_g_param(_, _, _))
            .WillRepeatedly(Return(QCARCAM_RET_OK));

        // vcpu
        EXPECT_CALL(getICpuComMock(), subscribe(Matcher<const common::CpuCommand&>(_), _))
            .Times(AnyNumber());
        EXPECT_CALL(getICpuComMock(), send(_, _)).Times(AnyNumber());
        EXPECT_CALL(getICpuComMock(), setErrorCallback(_)).Times(AnyNumber());

        EXPECT_CALL(getDisplayAPIMock(), setMetaData(_, _, _)).WillRepeatedly(Return(0));
    }

    void setUpSequence() override
    {
        setUpProxiValues();
        setUpAndroidPropertyValues();

        // subscribing on BootDaemon
        EXPECT_CALL(getBootdClientCreatorMock(), createCameraDaemonClient(_));

        // subscribing on PwrDaemon
        EXPECT_NE(nullptr, mPwrMgrMock);
        EXPECT_CALL(*mPwrMgrMock, subscribe(_))
            .WillOnce(DoAll(SaveArg<0>(&mPowerManager), Return()));
        EXPECT_CALL(*mPwrMgrMock, unsubscribe());

        EXPECT_CALL(getICpuComMock(), subscribe(IGNITION_STATUS_NOTIFICATION, _))
            .WillOnce(SaveArg<1>(&mCpuListener));

        ASSERT_NE(mCameraDaemonClientMock, nullptr);
        EXPECT_CALL(*mCameraDaemonClientMock, cameraReady());

        EXPECT_CALL(*mRVCStatusListener, onRVCStatus(_))
            .WillRepeatedly(Return(::android::binder::Status::ok()));

        EXPECT_CALL(*mCameraIconListener, onCameraIconStatusChange(_)).Times(AtLeast(1));

        EXPECT_CALL(*mCameraStatusListener, onCameraStatusSet(_))
            .WillRepeatedly(Invoke([this](int32_t status) {
                switch (status) {
                case ICameraStatusListener::CAMERA_STOPPED:
                    --mNotificationCounter;
                    break;
                default:
                    break;
                }
                return ::android::binder::Status::ok();
            }));

        EXPECT_CALL(*mCameraOptionsStatusListener, onCameraStatusSet(_, _))
            .WillRepeatedly(Invoke([this](int32_t status, int32_t camera) {
                switch (status) {
                case ICameraOptionsStatusListener::CAMERA_STOPPED:
                    --mNotificationCounter;
                    break;
                default:
                    break;
                }
                return ::android::binder::Status::ok();
            }));

        ASSERT_NE(mTouchControlListener, nullptr);
        EXPECT_CALL(*mTouchControlListener, onRoleChanged());

        setUpStartStopMaintance(getCameraSurface(), getCameraSurfaceControl(), HANDLER);
        setUpStartStopMaintance(getSub1CameraSurface(), getSub1CameraSurfaceControl(),
                                HANDLER_SUB1);
        setUpStartStopMaintance(getSub2CameraSurface(), getSub2CameraSurfaceControl(),
                                HANDLER_SUB2);
        setUpInitSurfacesExpectations();
        setUpQCarCamExpectationsDRVC();
        setUpInitQCarCamExpectations();

        setUpDisplayAPI();
        setUpMainCameraActivation();
        setUpSubCameraActivation(CAMERA_SUB1_SURFACE_NAME, getSub1CameraSurfaceControl(),
                                 getSub1CameraSurface(), CAMERA_SUB1_BACKGROUND_SURFACE_NAME,
                                 getSub1BackgroundSurfaceControl(), HANDLER_SUB1);
        setUpSubCameraActivation(CAMERA_SUB2_SURFACE_NAME, getSub2CameraSurfaceControl(),
                                 getSub2CameraSurface(), CAMERA_SUB2_BACKGROUND_SURFACE_NAME,
                                 getSub2BackgroundSurfaceControl(), HANDLER_SUB2);

        MockGraphicBufferMapper& graphicBufferMapper = GraphicBufferMapper::get();
        graphicBufferMapper.delegateCalls();
        EXPECT_CALL(graphicBufferMapper,
                    lock(_, GRALLOC_USAGE_SW_WRITE_OFTEN | GRALLOC_USAGE_SW_READ_OFTEN, _, _,
                         nullptr, nullptr))
            .WillRepeatedly(Return(0));
    }

    void startSequence() override
    {
        mNCDCreator.createNCD();
        ASSERT_NE(dynamic_cast<CarLineBase*>(mNCDCreator.mNCD.get()), nullptr);

        std::this_thread::sleep_for(100ms);

        ASSERT_NE(mPowerManager, nullptr);
        mPowerManager->onSystemStateChange(vehiclepwrmgr::common::EVpdState::APP_START_COLDBOOT);

        std::this_thread::sleep_for(100ms);

        // receiving switch camera role from ism daemon
        auto cameraDaemonListener = getCameraDaemonListener().lock();
        ASSERT_NE(cameraDaemonListener, nullptr);
        cameraDaemonListener->switchCameraRole();

        ASSERT_NE(mCpuListener, nullptr);

        // receiving ignition run from vcpu
        mCpuListener->onReceiveCommand(IGNITION_STATUS_NOTIFICATION,
                                       {static_cast<uint8_t>(EIgnitionSR22::RUN)});

        auto cameraService = getCameraService();
        ASSERT_NE(cameraService, nullptr);

        cameraService->activate({mRVCStatusListener});

        cameraService->addCameraStatusListener({mCameraStatusListener});

        android::sp<ICameraOptionsManager> cameraOptionsManager;
        EXPECT_EQ(cameraService->getICameraOptionsManager(&cameraOptionsManager),
                  ::android::binder::Status::ok());
        ASSERT_NE(cameraOptionsManager, nullptr);
        cameraOptionsManager->addCameraOptionsStatusListener({mCameraOptionsStatusListener});

        android::sp<ICameraIconManager> cameraIconManager;
        ASSERT_EQ(cameraIconManager, nullptr);
        cameraService->getCameraIconManager(&cameraIconManager);
        ASSERT_NE(cameraIconManager, nullptr);
        cameraIconManager->addCameraIconStatusListener({mCameraIconListener});

        cameraService->addTouchControlListener({mTouchControlListener});
        ASSERT_NE(cameraDaemonListener, nullptr);
        cameraDaemonListener->switchRoleOfTouchControl();

        mCpuListener->onReceiveCommand(HATCH_STATUS_NOTIFICATION, {HATCH_CLOSED});

        std::this_thread::sleep_for(300ms);

        // Shift Lever Position
        mCpuListener->onReceiveCommand(SHIFT_LEVER_POSITION_NOTIFICATION,
                                       {static_cast<uint8_t>(EShiftLeverPositionSR22::REVERSE), 0});
        std::this_thread::sleep_for(750ms + 200ms);

        mNotificationCounter += 3;
        cameraOptionsManager->start(ICameraOptionsManager::CAMERA_TARGET_OPTION_SUB2,
                                    ICameraOptionsManager::DEFAULT_VIEW);

        std::this_thread::sleep_for(500ms);

        mCpuListener->onReceiveCommand(SHIFT_LEVER_POSITION_NOTIFICATION,
                                       {static_cast<uint8_t>(EShiftLeverPositionSR22::NEUTRAL), 0});

        const auto endOfChattering = std::chrono::steady_clock::now() + 10s;
        auto status = ::android::binder::Status::ok();
        while (endOfChattering >= std::chrono::steady_clock::now()) {
            status = cameraOptionsManager->start(ICameraOptionsManager::CAMERA_TARGET_OPTION_SUB1,
                                                 ICameraOptionsManager::DEFAULT_VIEW);
            if (status == ::android::binder::Status::ok())
                ++mNotificationCounter;
            std::this_thread::sleep_for(2 * getRandomDelay());

            if (endOfChattering >= std::chrono::steady_clock::now())
                break;

            status = cameraOptionsManager->start(ICameraOptionsManager::CAMERA_TARGET_OPTION_SUB2,
                                                 ICameraOptionsManager::DEFAULT_VIEW);
            if (status == ::android::binder::Status::ok())
                ++mNotificationCounter;
            std::this_thread::sleep_for(2 * getRandomDelay());
        }

        mNotificationCounter.waitForAllNotificationsWithTimeout(120s);

        std::this_thread::sleep_for(200ms);

        {
            auto assert_item = [](const std::pair<std::string, int>& item) {
                EXPECT_EQ(item.second, -1) << "Surface hide/show call balance was broken, "
                                           << item.first << ", " << item.second;
            };
            std::lock_guard<std::mutex> lock{mSurfaceShowHideBalanceMutex};
            std::for_each(mSurfaceShowHideBalance.begin(), mSurfaceShowHideBalance.end(),
                          assert_item);
        }
    }

    void stopSequence() override { mNCDCreator.cleanUpNCD(); }

private:
    void setUpProxiValues()
    {
        expectProperty("CAN_ARCHI", ECanArchType::PNET);
        expectProperty("PNET_PROXI_VEHICLE_LINE", VehicleLineIdSR22::VL_DT);
        expectProperty("PNET_PROXI_REAR_CAMERA_PRESENT", 1);
        expectProperty("PNET_PROXI_REAR_VIEW_CAMERA", 1);
        expectProperty("PNET_PROXI_DGTL_RVC_PRSNT_DIGITAL_REAR_VIEW_CAMERA_PRESENT", 1);
        expectProperty("PNET_PROXI_CVPM", 0);
        expectProperty("PNET_PROXI_TGWM", 0);
        expectProperty("PNET_PROXI_FULL_CENTRAL_VISION_PROCESSING_PRESENT", 0);
        expectProperty("PNET_PROXI_CHMSL_CAMERA", 0);
        expectProperty("PNET_PROXI_AUXILIARY_TRAILER_CAMERA", 1);
        expectProperty("PNET_PROXI_DUAL_REAR_WHEEL_DRW_VEHICLE_PRESENT", 0);
        expectProperty("PNET_PROXI_STEERING_C_FACTOR", 1);
        expectProperty("PNET_PROXI_CHASSIS_TYPE", 0x0b);
        expectProperty("PNET_PROXI_TRANSMISSION_EQUIPED", ETransmissionEquipped::AUTOMATIC);
    }

    void setUpAndroidPropertyValues()
    {
        expectAndroidProperty(DELAY_PROPERTY, VALUE_ONE);
        // expectAndroidProperty(GUIDELINE_PROPERTY, VALUE_ONE);
        // expectAndroidProperty(STATIC_GUIDELINE_PROPERTY, VALUE_ONE);
    }

    void expectAndroidProperty(const std::string& name, const std::string& value)
    {
        EXPECT_CALL(getAndroidInitMock(), property_get(StrEq(name), _, _))
            .WillRepeatedly(
                DoAll(SetArrayArgument<1>(value.c_str(), value.c_str() + value.size() + 1),
                      Return(value.size() + 1)));
    }

    void setUpStartStopMaintance(android::sp<android::Surface>& surface,
                                 android::sp<android::SurfaceControl>& control,
                                 qcarcam_hndl_t handler)
    {
        ASSERT_NE(surface.get(), nullptr);
        ASSERT_NE(control.get(), nullptr);

        EXPECT_CALL(*surface.get(), query(surface.get(), NATIVE_WINDOW_MIN_UNDEQUEUED_BUFFERS, _))
            .WillRepeatedly(DoAll(SetArgPointee<2>(MINIMUM_UNDEQUEUED_BUFFERS), Return(OK)));

        EXPECT_CALL(getNativeWindowMock(),
                    native_window_set_buffer_count(surface.get(), MAX_BUFFERS))
            .WillRepeatedly(Return(OK));

        EXPECT_CALL(getNativeWindowMock(),
                    native_window_set_buffers_dimensions(surface.get(), WIDTH, HEIGHT))
            .WillRepeatedly(Return(OK));

        EXPECT_CALL(getNativeWindowMock(),
                    native_window_set_scaling_mode(surface.get(),
                                                   NATIVE_WINDOW_SCALING_MODE_SCALE_TO_WINDOW))
            .WillRepeatedly(Return(OK));

        EXPECT_CALL(getNativeWindowMock(),
                    native_window_api_connect(surface.get(), NATIVE_WINDOW_API_CAMERA))
            .WillRepeatedly(Return(OK));

        EXPECT_CALL(*surface, setAsyncMode(true)).WillRepeatedly(Return(OK));

        EXPECT_CALL(*surface, dequeueBuffer(surface.get(), _, _))
            .WillRepeatedly(DoAll(SetArgPointee<1>(&ANATIVE_WINDOW_BUFFER),
                                  SetArgPointee<2>(NO_FENCE), Return(OK)));

        EXPECT_CALL(*surface, queueBuffer(surface.get(), &ANATIVE_WINDOW_BUFFER, NO_FENCE))
            .WillRepeatedly(Return(OK));

        EXPECT_CALL(*surface, cancelBuffer(surface.get(), &ANATIVE_WINDOW_BUFFER, NO_FENCE))
            .WillRepeatedly(Return(OK));

        EXPECT_CALL(getQCarCamMock(), qcarcam_s_buffers(handler, _))
            .WillRepeatedly(Return(QCARCAM_RET_OK));

        EXPECT_CALL(getNativeWindowMock(), native_window_set_crop(surface.get(), _))
            .WillRepeatedly(Return(OK));

        EXPECT_CALL(*control.get(), setSize(WIDTH, HEIGHT)).WillRepeatedly(Return(0));

        EXPECT_CALL(*control.get(), setPosition(0, 0)).WillRepeatedly(Return(0));

        EXPECT_CALL(getQCarCamMock(), qcarcam_start(handler))
            .WillRepeatedly(InvokeWithoutArgs([]() {
                std::this_thread::sleep_for(getRandomDelay());
                return QCARCAM_RET_OK;
            }));

        EXPECT_CALL(getQCarCamMock(), qcarcam_stop(handler)).WillRepeatedly(InvokeWithoutArgs([]() {
            std::this_thread::sleep_for(getRandomDelay());
            return QCARCAM_RET_OK;
        }));

        EXPECT_CALL(getNativeWindowMock(),
                    native_window_api_disconnect(surface.get(), NATIVE_WINDOW_API_CAMERA))
            .WillRepeatedly(Return(OK));
    }

    void setUpQCarCamExpectationsDRVC()
    {
        EXPECT_CALL(getQCarCamMock(), qcarcam_open(QCARCAM_INPUT_TYPE_EXT_REAR))
            .WillRepeatedly(Return(HANDLER));

        EXPECT_CALL(getQCarCamMock(), qcarcam_s_param(HANDLER, QCARCAM_PARAM_EVENT_CB, _))
            .WillRepeatedly(Return(QCARCAM_RET_OK));

        EXPECT_CALL(getQCarCamMock(), qcarcam_s_param(HANDLER, QCARCAM_PARAM_GRID_ZOOM, _))
            .WillRepeatedly(Return(QCARCAM_RET_OK));

        EXPECT_CALL(getQCarCamMock(), qcarcam_s_param(HANDLER, QCARCAM_PARAM_EVENT_MASK, _))
            .WillRepeatedly(Return(QCARCAM_RET_OK));

        EXPECT_CALL(getQCarCamMock(), qcarcam_s_param(HANDLER, QCARCAM_PARAM_VEHICLE_UPDATE_1, _))
            .WillRepeatedly(Return(QCARCAM_RET_OK));

        EXPECT_CALL(getQCarCamMock(), qcarcam_s_param(HANDLER, QCARCAM_PARAM_VEHICLE_UPDATE_2, _))
            .WillRepeatedly(Return(QCARCAM_RET_OK));

        EXPECT_CALL(getQCarCamMock(),
                    qcarcam_s_param(HANDLER, QCARCAM_PARAM_PWR_SHUTDOWN_NOTIFICATION, _))
            .WillRepeatedly(Return(QCARCAM_RET_OK));
    }

    void setUpInitQCarCamExpectations()
    {
        EXPECT_CALL(getQCarCamMock(), qcarcam_query_inputs(nullptr, 0, _))
            .WillRepeatedly(DoAll(SetArgPointee<2>(CAMERAS_INPUTS_NUMBER), Return(QCARCAM_RET_OK)));

        EXPECT_CALL(getQCarCamMock(), qcarcam_query_inputs(NotNull(), CAMERAS_INPUTS_NUMBER, _))
            .WillRepeatedly(
                DoAll(SetArrayArgument<0>(CAMERA_INPUTS_DRVC_AUX,
                                          CAMERA_INPUTS_DRVC_AUX + CAMERAS_INPUTS_NUMBER),
                      SetArgPointee<2>(CAMERAS_INPUTS_NUMBER), Return(QCARCAM_RET_OK)));

        EXPECT_CALL(getQCarCamMock(), qcarcam_open(QCARCAM_INPUT_TYPE_ANALOG_MEDIA))
            .WillRepeatedly(Return(HANDLER_SUB1));

        EXPECT_CALL(getQCarCamMock(), qcarcam_open(QCARCAM_INPUT_TYPE_DIGITAL_MEDIA))
            .WillRepeatedly(Return(HANDLER_SUB2));

        EXPECT_CALL(getQCarCamMock(), qcarcam_s_param(HANDLER_SUB1, QCARCAM_PARAM_EVENT_CB, _))
            .WillRepeatedly(Return(QCARCAM_RET_OK));

        EXPECT_CALL(
            getQCarCamMock(),
            qcarcam_s_param(HANDLER_SUB1, QCARCAM_PARAM_EVENT_MASK,
                            testing::Field(&qcarcam_param_value_t::uint_value,
                                           QCARCAM_EVENT_FRAME_READY | QCARCAM_EVENT_INPUT_SIGNAL |
                                               QCARCAM_EVENT_ERROR)))
            .WillRepeatedly(Return(QCARCAM_RET_OK));

        EXPECT_CALL(getQCarCamMock(), qcarcam_s_param(HANDLER_SUB2, QCARCAM_PARAM_EVENT_CB, _))
            .WillRepeatedly(Return(QCARCAM_RET_OK));

        EXPECT_CALL(
            getQCarCamMock(),
            qcarcam_s_param(HANDLER_SUB2, QCARCAM_PARAM_EVENT_MASK,
                            testing::Field(&qcarcam_param_value_t::uint_value,
                                           QCARCAM_EVENT_FRAME_READY | QCARCAM_EVENT_INPUT_SIGNAL |
                                               QCARCAM_EVENT_ERROR)))
            .WillRepeatedly(Return(QCARCAM_RET_OK));
    }

    void setUpSurfaceExpectations(std::string surfaceName,
                                  android::sp<android::SurfaceControl>& surfaceControl,
                                  android::sp<android::Surface>& surface,
                                  int32_t surfaceLayer,
                                  PixelFormat pixelFormat)
    {
        EXPECT_CALL(getSurfaceComposerMock(),
                    createSurface(String8(surfaceName), WIDTH, HEIGHT, pixelFormat))
            .WillRepeatedly(Return(surfaceControl));

        EXPECT_CALL(*surfaceControl, setLayer(surfaceLayer)).Times(AtLeast(1));

        EXPECT_CALL(*surfaceControl, hide())
            .WillRepeatedly(InvokeWithoutArgs([this, surfaceName]() {
                std::lock_guard<std::mutex> lock{mSurfaceShowHideBalanceMutex};
                mSurfaceShowHideBalance[surfaceName] = mSurfaceShowHideBalance[surfaceName] - 1;
                return 0;
            }));

        EXPECT_CALL(*surfaceControl, getSurface()).WillRepeatedly(Return(surface));
    }

    void setUpInitSurfacesExpectations()
    {
        setUpSurfaceExpectations(CAMERA_HMI_SURFACE_NAME, getHMISurfaceControl(), getHMISurface(),
                                 CAMERA_HMI_SURFACE_LAYER, android::PIXEL_FORMAT_TRANSPARENT);
        setUpSurfaceExpectations(CAMERA_MAIN_SURFACE_NAME, getCameraSurfaceControl(),
                                 getCameraSurface(), CAMERA_SURFACE_LAYER,
                                 HAL_PIXEL_FORMAT_CbYCrY_422_I);
        setUpSurfaceExpectations(CAMERA_BACKGROUND_SURFACE_NAME, getBackgroundSurfaceControl(),
                                 getBackgroundSurface(), CAMERA_SURFACE_LAYER - 1,
                                 HAL_PIXEL_FORMAT_CbYCrY_422_I);

        setUpSurfaceExpectations(CAMERA_SUB1_SURFACE_NAME, getSub1CameraSurfaceControl(),
                                 getSub1CameraSurface(), CAMERA_SURFACE_LAYER,
                                 HAL_PIXEL_FORMAT_CbYCrY_422_I);
        setUpSurfaceExpectations(CAMERA_SUB1_BACKGROUND_SURFACE_NAME,
                                 getSub1BackgroundSurfaceControl(), getSub1BackgroundSurface(),
                                 CAMERA_SURFACE_LAYER - 1, HAL_PIXEL_FORMAT_CbYCrY_422_I);

        setUpSurfaceExpectations(CAMERA_SUB2_SURFACE_NAME, getSub2CameraSurfaceControl(),
                                 getSub2CameraSurface(), CAMERA_SURFACE_LAYER,
                                 HAL_PIXEL_FORMAT_CbYCrY_422_I);
        setUpSurfaceExpectations(CAMERA_SUB2_BACKGROUND_SURFACE_NAME,
                                 getSub2BackgroundSurfaceControl(), getSub2BackgroundSurface(),
                                 CAMERA_SURFACE_LAYER - 1, HAL_PIXEL_FORMAT_CbYCrY_422_I);
    }

    void setUpMainCameraActivation()
    {
        EXPECT_CALL(getQCarCamMock(), qcarcam_start(HANDLER))
            .WillRepeatedly(InvokeWithoutArgs([]() {
                std::this_thread::sleep_for(getRandomDelay());
                return QCARCAM_RET_OK;
            }));

        EXPECT_CALL(getQCarCamMock(), qcarcam_get_frame(HANDLER, _, _, _))
            .WillRepeatedly(DoAll(::testing::SetArgPointee<1>(FRAME_INFO), Return(QCARCAM_RET_OK)));

        std::vector<uint8_t> displayDigitalRVCData{
            static_cast<uint8_t>(ETgwCameraDispStat::DISP_DIGITAL_RVC_CAMERA),
            static_cast<uint8_t>(ECameraDisplaySts::DEFAULT),
            static_cast<uint8_t>(ETrailerViewReq::DEFAULT)};
        EXPECT_CALL(*getMockICpuCom(),
                    send(CAMERA_DISPLAY_MODE_NOTIFICATION, displayDigitalRVCData))
            .Times(AtLeast(1));

        std::vector<uint8_t> previewStatusData{PREVIEW_STATUS_HEADER, 0x00, PREVIEW_ON};
        EXPECT_CALL(*getMockICpuCom(), send(PREVIEW_STATUS_NOTIFICATION, previewStatusData))
            .Times(AtLeast(1));

        EXPECT_CALL(*getHMISurfaceControl(), show()).WillRepeatedly(InvokeWithoutArgs([this]() {
            std::lock_guard<std::mutex> lock{mSurfaceShowHideBalanceMutex};
            mSurfaceShowHideBalance[CAMERA_HMI_SURFACE_NAME] =
                mSurfaceShowHideBalance[CAMERA_HMI_SURFACE_NAME] + 1;
            return 0;
        }));

        EXPECT_CALL(*getCameraSurfaceControl(), show()).WillRepeatedly(InvokeWithoutArgs([this]() {
            std::lock_guard<std::mutex> lock{mSurfaceShowHideBalanceMutex};
            mSurfaceShowHideBalance[CAMERA_MAIN_SURFACE_NAME] =
                mSurfaceShowHideBalance[CAMERA_MAIN_SURFACE_NAME] + 1;
            return 0;
        }));

        EXPECT_CALL(*getBackgroundSurfaceControl(), show())
            .WillRepeatedly(InvokeWithoutArgs([this]() {
                std::lock_guard<std::mutex> lock{mSurfaceShowHideBalanceMutex};
                mSurfaceShowHideBalance[CAMERA_BACKGROUND_SURFACE_NAME] =
                    mSurfaceShowHideBalance[CAMERA_BACKGROUND_SURFACE_NAME] + 1;
                return 0;
            }));
    }

    void setUpDisplayAPI()
    {
        EXPECT_CALL(getDisplayAPIMock(), disp_api_get_num_displays(DISP_HANDLE, _, _))
            .WillRepeatedly(DoAll(testing::SetArgPointee<1>(1), Return(SUCCESS)));

        EXPECT_CALL(getDisplayAPIMock(), disp_api_get_display_info(DISP_HANDLE, 0, _))
            .WillRepeatedly(DoAll(SetArgPointee<2>(DISP_DESCRIPTOR), Return(SUCCESS)));

        EXPECT_CALL(getDisplayAPIMock(), disp_api_init(_, _))
            .WillRepeatedly(DoAll(SetArgPointee<0>(DISP_HANDLE), Return(SUCCESS)));

        EXPECT_CALL(getDisplayAPIMock(), disp_api_get_global_pa_config(DISP_HANDLE, DISP_ID, _, _))
            .WillRepeatedly(
                DoAll(SetArgPointee<3>(DISP_CONFIG), SetArgPointee<2>(ENABLE), Return(SUCCESS)));

        EXPECT_CALL(getDisplayAPIMock(),
                    disp_api_set_global_pa_config(DISP_HANDLE, DISP_ID, ENABLE, _))
            .WillRepeatedly(Return(SUCCESS));
    }

    void setUpSubCameraActivation(const std::string& cameraSurfaceName,
                                  android::sp<android::SurfaceControl>& cameraSurfaceControl,
                                  android::sp<android::Surface>& cameraSurface,
                                  const std::string& backgroundSurfaceName,
                                  android::sp<android::SurfaceControl>& backgroundSurfaceControl,
                                  qcarcam_hndl_t cameraHandler)
    {
        EXPECT_CALL(*cameraSurfaceControl, show())
            .WillRepeatedly(InvokeWithoutArgs([this, cameraSurfaceName]() {
                std::lock_guard<std::mutex> lock{mSurfaceShowHideBalanceMutex};
                mSurfaceShowHideBalance[cameraSurfaceName] =
                    mSurfaceShowHideBalance[cameraSurfaceName] + 1;
                return 0;
            }));

        EXPECT_CALL(*backgroundSurfaceControl, show())
            .WillRepeatedly(InvokeWithoutArgs([this, backgroundSurfaceName]() {
                std::lock_guard<std::mutex> lock{mSurfaceShowHideBalanceMutex};
                mSurfaceShowHideBalance[backgroundSurfaceName] =
                    mSurfaceShowHideBalance[backgroundSurfaceName] + 1;
                return 0;
            }));

        EXPECT_CALL(*cameraSurface.get(),
                    query(cameraSurface.get(), NATIVE_WINDOW_MIN_UNDEQUEUED_BUFFERS, _))
            .WillRepeatedly(DoAll(SetArgPointee<2>(MINIMUM_UNDEQUEUED_BUFFERS), Return(OK)));

        EXPECT_CALL(getNativeWindowMock(),
                    native_window_set_buffer_count(cameraSurface.get(), MAX_BUFFERS))
            .WillRepeatedly(Return(OK));

        EXPECT_CALL(getNativeWindowMock(),
                    native_window_set_buffers_dimensions(cameraSurface.get(), WIDTH, HEIGHT))
            .WillRepeatedly(Return(OK));

        EXPECT_CALL(getNativeWindowMock(),
                    native_window_set_scaling_mode(cameraSurface.get(),
                                                   NATIVE_WINDOW_SCALING_MODE_SCALE_TO_WINDOW))
            .WillRepeatedly(Return(OK));

        EXPECT_CALL(getNativeWindowMock(),
                    native_window_api_connect(cameraSurface.get(), NATIVE_WINDOW_API_CAMERA))
            .WillRepeatedly(Return(OK));

        EXPECT_CALL(*cameraSurface.get(), dequeueBuffer(cameraSurface.get(), _, _))
            .WillRepeatedly(DoAll(SetArgPointee<1>(&ANATIVE_WINDOW_BUFFER),
                                  SetArgPointee<2>(NO_FENCE), Return(OK)));

        EXPECT_CALL(*cameraSurface,
                    cancelBuffer(cameraSurface.get(), &ANATIVE_WINDOW_BUFFER, NO_FENCE))
            .WillRepeatedly(Return(OK));

        EXPECT_CALL(getQCarCamMock(), qcarcam_s_buffers(cameraHandler, _))
            .WillRepeatedly(Return(QCARCAM_RET_OK));

        EXPECT_CALL(getNativeWindowMock(), native_window_set_crop(cameraSurface.get(), _))
            .WillRepeatedly(Return(OK));

        EXPECT_CALL(*cameraSurfaceControl.get(), setSize(WIDTH, HEIGHT)).WillRepeatedly(Return(0));

        EXPECT_CALL(*cameraSurfaceControl.get(), setPosition(0, 0)).WillRepeatedly(Return(0));

        // qcarcam expectations of sub camera
        EXPECT_CALL(getQCarCamMock(), qcarcam_start(cameraHandler))
            .WillRepeatedly(InvokeWithoutArgs([]() {
                std::this_thread::sleep_for(getRandomDelay());
                return QCARCAM_RET_OK;
            }));

        EXPECT_CALL(getQCarCamMock(), qcarcam_get_frame(cameraHandler, _, _, _))
            .WillRepeatedly(DoAll(SetArgPointee<1>(FRAME_INFO), Return(QCARCAM_RET_OK)));
    }

private:
    const uint32_t CAMERAS_INPUTS_NUMBER{3};

    const qcarcam_input_t DRVC_CAM_DESCRIPTOR{QCARCAM_INPUT_TYPE_EXT_REAR,
                                              "Rear",
                                              "",
                                              {{WIDTH, HEIGHT, 30.}},
                                              NUMBER_RES,
                                              {QCARCAM_FMT_RGB_888},
                                              NUM_COLOUR_FMT,
                                              (QCARCAM_VERSION_MAJOR << 8) |
                                                  (QCARCAM_VERSION_MINOR)};

    const qcarcam_input_t AUX1_CAM_DESCRIPTOR{QCARCAM_INPUT_TYPE_ANALOG_MEDIA,
                                              "Aux1",
                                              "",
                                              {{640, 480, 30.}},
                                              NUMBER_RES,
                                              {QCARCAM_FMT_RGB_888},
                                              NUM_COLOUR_FMT,
                                              (QCARCAM_VERSION_MAJOR << 8) |
                                                  (QCARCAM_VERSION_MINOR)};

    const qcarcam_input_t AUX2_CAM_DESCRIPTOR{QCARCAM_INPUT_TYPE_DIGITAL_MEDIA,
                                              "Aux2",
                                              "",
                                              {{640, 480, 30.}},
                                              NUMBER_RES,
                                              {QCARCAM_FMT_RGB_888},
                                              NUM_COLOUR_FMT,
                                              (QCARCAM_VERSION_MAJOR << 8) |
                                                  (QCARCAM_VERSION_MINOR)};

    const qcarcam_input_t CAMERA_INPUTS_DRVC_AUX[3] = {DRVC_CAM_DESCRIPTOR, AUX1_CAM_DESCRIPTOR,
                                                       AUX2_CAM_DESCRIPTOR};
    int _HANDLER_SUB1 = 1;
    int _HANDLER_SUB2 = 2;
    const qcarcam_hndl_t HANDLER_SUB1{reinterpret_cast<qcarcam_hndl_t>(&_HANDLER_SUB1)};
    const qcarcam_hndl_t HANDLER_SUB2{reinterpret_cast<qcarcam_hndl_t>(&_HANDLER_SUB2)};

    const qcarcam_frame_info_t FRAME_INFO{
        0,                  // index
        0,                  // flags
        0,                  // seq_no
        0,                  // timestamp
        0,                  // timestamp_system
        0,                  // sof_qtimestamp
        QCARCAM_FIELD_EVEN  // field_type
    };

private:
    std::mutex mSurfaceShowHideBalanceMutex;
    std::map<std::string, int> mSurfaceShowHideBalance{{CAMERA_HMI_SURFACE_NAME, 0},
                                                       {CAMERA_MAIN_SURFACE_NAME, 0},
                                                       {CAMERA_BACKGROUND_SURFACE_NAME, 0},
                                                       {CAMERA_SUB1_SURFACE_NAME, 0},
                                                       {CAMERA_SUB1_BACKGROUND_SURFACE_NAME, 0},
                                                       {CAMERA_SUB2_SURFACE_NAME, 0},
                                                       {CAMERA_SUB2_BACKGROUND_SURFACE_NAME, 0}};

    std::shared_ptr<MockINativeClient> mPwrMgrMock{getMockINativeClient()};
    vehiclepwrmgr::lib::INativeCallback* mPowerManager{nullptr};

    std::shared_ptr<MockICameraDaemonClient> mCameraDaemonClientMock{getMockICameraDaemonClient()};
    cpucom::ICpuCommandListener* mCpuListener{nullptr};

    std::shared_ptr<MockIRVCStatusListener> mRVCStatusListener{
        std::make_shared<MockIRVCStatusListener>()};
    std::shared_ptr<MockICameraIconStatusListener> mCameraIconListener{
        std::make_shared<MockICameraIconStatusListener>()};
    std::shared_ptr<MockICameraStatusListener> mCameraStatusListener{
        std::make_shared<MockICameraStatusListener>()};
    std::shared_ptr<MockICameraOptionsStatusListener> mCameraOptionsStatusListener{
        std::make_shared<MockICameraOptionsStatusListener>()};
    std::shared_ptr<MockITouchControlListener> mTouchControlListener{
        std::make_shared<MockITouchControlListener>()};

    NCDCreator mNCDCreator;
    test::NotificationCounter mNotificationCounter;
};

class CACDF_168888 : public Test {
protected:
    CACDF_168888_Sequence mDB;
};

TEST_F(CACDF_168888, test)
{
    mDB.setUpSuppression();
    mDB.setUpSequence();
    mDB.startSequence();
    mDB.stopSequence();
}

}  // namespace com::mitsubishielectric::ahu::normalrvc
