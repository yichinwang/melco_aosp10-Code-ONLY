/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#ifndef com_mitsubishielectric_ahu_normalrvc_CACDF_159810_H_
#define com_mitsubishielectric_ahu_normalrvc_CACDF_159810_H_

#include <qcarcam.h>

#include "AidlRelated/Mocks/MockICameraIconStatusListener.h"
#include "AidlRelated/Mocks/MockICameraStatusListener.h"
#include "AidlRelated/Mocks/MockIOptionalCameraButtonPressListener.h"
#include "AidlRelated/Mocks/MockIRVCStatusListener.h"
#include "AndroidInit/AndroidInitMockHolder.h"
#include "CpuComm/MockICpuComHolder.h"
#include "DisplayAPI/DisplayAPIMockHolder.h"
#include "ISM/BootdClientCreatorMockHolder.h"
#include "MeDevinfo/MeDevinfoConstants.h"
#include "NativeWindow/NativeWindowMockHolder.h"
#include "PowerManagement/MockNativeClient.h"
#include "QCarCam/QCarCamMockHolder.h"
#include "Surface/SurfaceComposerMockHolder.h"
#include "Surface/SurfaceControlMocksHolder.h"
#include "Surface/SurfaceMocksHolder.h"
#include "VehicleConfig/VehicleConfigReaderMockHolder.h"
#include "src/CpuComInteraction/CameraDisplayModeNotifier.h"
#include "src/CpuComInteraction/DisplayView/CameraDisplayView/CameraDisplayViewHandler.h"
#include "src/CpuComInteraction/IgnitionStatusHandler.h"
#include "src/CpuComInteraction/PreviewNotificationNotifier.h"
#include "src/CpuComInteraction/VehicleSpeed/VehicleSpeedHandlerGen3.h"
#include "src/Renderer/CameraRenderer.h"
#include "src/Renderer/SurfaceManager.h"
#include "src/Settings/SettingsConstants.h"
#include "test/functional_tests/SAD_v2/FunctionalTestsConstants.h"
#include "test/functional_tests/SAD_v2/General/NCDCreator.h"
#include "test/functional_tests/SAD_v2/General/SequenceBase.h"

using namespace ::testing;
using ::android::binder::Status;
using std::chrono_literals::operator""ms;

namespace {
const uint8_t PROXI_VALUE_PRESENT{1};
const uint8_t PROXI_VALUE_ABSENT{0};
static const int WIDTH = 640, HEIGHT = 480;
const std::string CAMERA_SUB1_SURFACE_NAME{"VEHICLESub1CAMERA"};
const std::string CAMERA_SUB1_BACKGROUND_SURFACE_NAME{"VEHICLESub1BACKGROUNDCAMERA"};
const std::string CAMERA_SUB2_SURFACE_NAME{"VEHICLESub2CAMERA"};
const std::string CAMERA_SUB2_BACKGROUND_SURFACE_NAME{"VEHICLESub2BACKGROUNDCAMERA"};
int _HANDLER_SUB1 = 1;
int _HANDLER_SUB2 = 2;
const qcarcam_hndl_t HANDLER_SUB1{reinterpret_cast<qcarcam_hndl_t>(&_HANDLER_SUB1)};
const qcarcam_hndl_t HANDLER_SUB2{reinterpret_cast<qcarcam_hndl_t>(&_HANDLER_SUB2)};
}  // namespace

namespace com::mitsubishielectric::ahu::normalrvc {

class CACDF_159810
    : public Test
    , public SequenceBase
    , public FileWrapperFactoryMockHolder
    , public VehicleConfigReaderMockHolder
    , public BootdClientCreatorMockHolder
    , public SurfaceComposerMockHolder
    , public SurfaceMocksHolder
    , public SurfaceControlMocksHolder
    , public AndroidInitMockHolder
    , public QCarCamMockHolder
    , public MockICpuComHolder
    , public DisplayAPIMockHolder
    , public NativeWindowMockHolder {
public:
    CACDF_159810() = default;

    void setUpSequence() override
    {
        // Setup HDCC carline with SVC

        EXPECT_CALL(getQCarCamMock(), qcarcam_initialize(_));

        setUpConfigSequence();

        EXPECT_CALL(getBootdClientCreatorMock(), createCameraDaemonClient(_));

        ASSERT_NE(mRVCStatusListener, nullptr);
        EXPECT_CALL(*mRVCStatusListener, onRVCStatus(_))
            .WillRepeatedly(Return(::android::binder::Status::ok()));

        EXPECT_NE(nullptr, mPwrMgrMock);

        EXPECT_CALL(*mPwrMgrMock, subscribe(_))
            .WillOnce(DoAll(SaveArg<0>(&mPowerManager), Return()));
        EXPECT_CALL(*mPwrMgrMock, unsubscribe());

        EXPECT_CALL(getAndroidInitMock(), property_get(_, _, _)).WillRepeatedly(Return(1));
        EXPECT_CALL(getAndroidInitMock(), property_set(_, _)).WillRepeatedly(Return(1));

        mNCDCreator.createNCD();
        std::this_thread::sleep_for(30ms);

        setupDisplayAPI();

        setUpInitSurfaceExpectationsSequence();

        // Subscribe Cpu Listener

        EXPECT_CALL(getICpuComMock(), subscribe(Matcher<const common::CpuCommand&>(_), _))
            .Times(AnyNumber());
        EXPECT_CALL(getICpuComMock(), send(Matcher<const common::CpuCommand&>(_), _))
            .Times(AnyNumber());

        EXPECT_CALL(getICpuComMock(), send(VEHICLE_SPEED_GEN3_REQUEST, _));
        EXPECT_CALL(getICpuComMock(), subscribe(VEHICLE_SPEED_GEN3_NOTIFICATION, _))
            .WillOnce(SaveArg<1>(&mCpuListener));

        EXPECT_CALL(getICpuComMock(), send(IGNITION_STATUS_REQUEST, _));
        EXPECT_CALL(getICpuComMock(), subscribe(IGNITION_STATUS_NOTIFICATION, _))
            .WillOnce(SaveArg<1>(&mCpuListener));

        EXPECT_CALL(getICpuComMock(), send(CAMERA_DISPLAY_VIEW_REQUEST, _));
        EXPECT_CALL(getICpuComMock(), subscribe(CAMERA_DISPLAY_VIEW_NOTIFICATION, _))
            .WillOnce(SaveArg<1>(&mCpuListener));

        EXPECT_CALL(getICpuComMock(), send(HDCC_GUIDELINE_REQUEST, _));
        EXPECT_CALL(getICpuComMock(), subscribe(HDCC_GUIDELINE_NOTIFICATION, _))
            .WillOnce(SaveArg<1>(&mCpuListener));

        EXPECT_CALL(getDisplayAPIMock(), setMetaData(_, _, _)).WillRepeatedly(Return(0));

        ASSERT_NE(mPowerManager, nullptr);
        mPowerManager->onSystemStateChange(vehiclepwrmgr::common::EVpdState::APP_START_COLDBOOT);
        std::this_thread::sleep_for(30ms);

        auto cameraDaemonListener = getCameraDaemonListener().lock();
        ASSERT_NE(cameraDaemonListener, nullptr);
        cameraDaemonListener->switchCameraRole();

        auto cameraService = getCameraService();
        ASSERT_NE(cameraService, nullptr);

        EXPECT_CALL(*mCameraIconListener,
                    onCameraIconStatusChange(ICameraIconManager::DISABLE_CAMERA_ICON));

        android::sp<ICameraIconManager> cameraIconManager;
        cameraService->getCameraIconManager(&cameraIconManager);
        ASSERT_NE(cameraIconManager, nullptr);

        {
            InSequence dummy;

            EXPECT_CALL(*mCameraIconListener,
                        onCameraIconStatusChange(ICameraIconManager::DEACTIVATE_CAMERA_ICON));

            EXPECT_CALL(*mCameraIconListener,
                        onCameraIconStatusChange(ICameraIconManager::ENABLE_CAMERA_ICON));
        }
        cameraIconManager->addCameraIconStatusListener({mCameraIconListener});

        EXPECT_CALL(*mOptionalCameraButtonPressListener,
                    onOptionalCameraButtonPressed(
                        IOptionalCameraButtonPressListener::CAMERA_BUTTON_NOT_PRESSED));

        EXPECT_CALL(
            *mOptionalCameraButtonPressListener,
            onOptionalCameraButtonPressed(IOptionalCameraButtonPressListener::CAMERA_BUTTON_AUX1));

        cameraService->addOptionalCameraButtonPressListener({mOptionalCameraButtonPressListener});

        std::this_thread::sleep_for(5ms);

        ASSERT_NE(mCpuListener, nullptr);

        mCpuListener->onReceiveCommand(VEHICLE_SPEED_GEN3_NOTIFICATION, {0, 0});

        mCpuListener->onReceiveCommand(IGNITION_STATUS_NOTIFICATION,
                                       {static_cast<uint8_t>(EIgnitionSR22::RUN)});

        cameraService->activate({mRVCStatusListener});

        std::this_thread::sleep_for(30ms);

        EXPECT_CALL(getQCarCamMock(), qcarcam_uninitialize());

        std::vector<uint8_t> previewStatusData{PREVIEW_STATUS_HEADER, 0x00, PREVIEW_ON};
        EXPECT_CALL(getICpuComMock(), send(PREVIEW_STATUS_NOTIFICATION, previewStatusData))
            .Times(AnyNumber());

        auto displayStatusPayload = std::vector<uint8_t>{
            static_cast<uint8_t>(ETgwCameraDispStat::DISP_TRAILER_CAMERA),
            static_cast<uint8_t>(ECameraDisplaySts::DEFAULT),
            static_cast<uint8_t>(
                ETrailerViewReq::DEFAULT)};  // payload for show optional AUX camera

        EXPECT_CALL(getICpuComMock(), send(CAMERA_DISPLAY_MODE_NOTIFICATION, displayStatusPayload));
    }

    void startSequence() override
    {
        setUpStartStopMaintance();

        auto cameraService = getCameraService();
        ASSERT_NE(cameraService, nullptr);

        auto targetView = INormalRVCService::CAMERA_VIEW_SURROUND;

        auto future = std::async(std::launch::async, [&cameraService, targetView]() {
            return cameraService->start(targetView);
        });

        auto displayStatusPayload =
            std::vector<uint8_t>{static_cast<uint8_t>(EDisplayView::VIEW_7),
                                 static_cast<uint8_t>(EImageDefeat::NOT_PRESSED),
                                 static_cast<uint8_t>(EImageMoreCamsSts::NOT_PRESSED),
                                 static_cast<uint8_t>(EAuxCamSts::PRESSED)};

        ASSERT_NE(mCpuListener, nullptr);
        mCpuListener->onReceiveCommand(CAMERA_DISPLAY_VIEW_NOTIFICATION, displayStatusPayload);

        auto startResult = future.get();
        ASSERT_EQ(startResult, android::binder::Status::ok());

        ::android::sp<ICameraOptionsManager> optionManager;

        cameraService->getICameraOptionsManager(&optionManager);

        ASSERT_NE(optionManager, nullptr);
        optionManager->start(ICameraOptionsManager::CAMERA_TARGET_OPTION_SUB1,
                             ICameraOptionsManager::DEFAULT_VIEW);

        std::this_thread::sleep_for(100ms);
    }

    void stopSequence() { mNCDCreator.cleanUpNCD(); }

protected:
    void setupDisplayAPI()
    {
        const display_info DISP_DESCRIPTOR = {FLAGS,
                                              DISP_ID,
                                              WIDTH,
                                              HEIGHT,
                                              ACTIVE_DISPLAY_STATUS,
                                              DISP_INTF_DSI0,
                                              "dsi_sn65dsi83_melco_1280x768"};

        EXPECT_CALL(getQCarCamMock(), qcarcam_query_inputs(nullptr, 0, _))
            .WillRepeatedly(DoAll(SetArgPointee<2>(INPUT_NUMBER), Return(QCARCAM_RET_OK)))
            .RetiresOnSaturation();
        EXPECT_CALL(getQCarCamMock(), qcarcam_query_inputs(_, 1, _))
            .WillRepeatedly(DoAll(SetArgPointee<0>(CAM_DESCRIPTOR), SetArgPointee<2>(INPUT_NUMBER),
                                  Return(QCARCAM_RET_OK)))
            .RetiresOnSaturation();

        EXPECT_CALL(getQCarCamMock(), qcarcam_open(QCARCAM_INPUT_TYPE_ANALOG_MEDIA))
            .WillOnce(Return(HANDLER));

        EXPECT_CALL(getQCarCamMock(),
                    qcarcam_s_param(HANDLER, QCARCAM_PARAM_EVENT_CB, _))  // calbackParam
            .WillOnce(Return(QCARCAM_RET_OK))
            .RetiresOnSaturation();

        EXPECT_CALL(
            getQCarCamMock(),
            qcarcam_s_param(HANDLER, QCARCAM_PARAM_EVENT_MASK,
                            testing::Field(&qcarcam_param_value_t::uint_value,
                                           QCARCAM_EVENT_FRAME_READY | QCARCAM_EVENT_INPUT_SIGNAL |
                                               QCARCAM_EVENT_ERROR)))
            .WillOnce(Return(QCARCAM_RET_OK))
            .RetiresOnSaturation();

        EXPECT_CALL(getDisplayAPIMock(), disp_api_get_num_displays(DISP_HANDLE, _, _))
            .WillRepeatedly(DoAll(testing::SetArgPointee<1>(1), Return(SUCCESS)));

        EXPECT_CALL(getDisplayAPIMock(), disp_api_get_display_info(DISP_HANDLE, 0, _))
            .WillRepeatedly(DoAll(SetArgPointee<2>(DISP_DESCRIPTOR), Return(SUCCESS)));

        EXPECT_CALL(getDisplayAPIMock(), disp_api_init(_, _))
            .WillOnce(DoAll(SetArgPointee<0>(DISP_HANDLE), Return(SUCCESS)));

        EXPECT_CALL(getDisplayAPIMock(), disp_api_get_global_pa_config(DISP_HANDLE, DISP_ID, _, _))
            .WillRepeatedly(
                DoAll(SetArgPointee<3>(DISP_CONFIG), SetArgPointee<2>(ENABLE), Return(SUCCESS)));

        EXPECT_CALL(getDisplayAPIMock(),
                    disp_api_set_global_pa_config(DISP_HANDLE, DISP_ID, ENABLE, _))
            .WillRepeatedly(Return(SUCCESS));
    }

    void setUpInitSurfaceExpectations(std::string surfaceName,
                                      android::sp<android::SurfaceControl>& surfaceControl,
                                      android::sp<android::Surface>& surface,
                                      int32_t surfaceLayer,
                                      PixelFormat pixelFormat)
    {
        using namespace ::testing;
        EXPECT_CALL(getSurfaceComposerMock(),
                    createSurface(String8(surfaceName), WIDTH, HEIGHT, pixelFormat))
            .WillOnce(Return(surfaceControl));
        EXPECT_CALL(*surfaceControl, getSurface()).WillRepeatedly(Return(surface));
    }

    void setUpStartStopMaintance()
    {
        using namespace ::testing;
        EXPECT_CALL(*getCameraSurface(),
                    query(getCameraSurface().get(), NATIVE_WINDOW_MIN_UNDEQUEUED_BUFFERS, _))
            .WillOnce(DoAll(SetArgPointee<2>(MINIMUM_UNDEQUEUED_BUFFERS), Return(OK)))
            .RetiresOnSaturation();

        EXPECT_CALL(getNativeWindowMock(),
                    native_window_set_buffer_count(getCameraSurface().get(), MAX_BUFFERS))
            .WillOnce(Return(OK))
            .RetiresOnSaturation();

        EXPECT_CALL(getNativeWindowMock(),
                    native_window_set_buffers_dimensions(getCameraSurface().get(), WIDTH, HEIGHT))
            .WillOnce(Return(OK))
            .RetiresOnSaturation();

        EXPECT_CALL(getNativeWindowMock(),
                    native_window_set_scaling_mode(getCameraSurface().get(),
                                                   NATIVE_WINDOW_SCALING_MODE_SCALE_TO_WINDOW))
            .WillOnce(Return(OK))
            .RetiresOnSaturation();

        EXPECT_CALL(getNativeWindowMock(),
                    native_window_api_connect(getCameraSurface().get(), NATIVE_WINDOW_API_CAMERA))
            .WillOnce(Return(OK))
            .RetiresOnSaturation();

        EXPECT_CALL(*getCameraSurface(), dequeueBuffer(getCameraSurface().get(), _, _))
            .Times(2 * MAX_BUFFERS)
            .WillRepeatedly(DoAll(SetArgPointee<1>(&ANATIVE_WINDOW_BUFFER),
                                  SetArgPointee<2>(NO_FENCE), Return(OK)))
            .RetiresOnSaturation();

        EXPECT_CALL(getQCarCamMock(), qcarcam_s_buffers(HANDLER, _))
            .WillOnce(Return(QCARCAM_RET_OK))
            .RetiresOnSaturation();

        EXPECT_CALL(getNativeWindowMock(), native_window_set_crop(getCameraSurface().get(), _))
            .WillOnce(Return(OK))
            .RetiresOnSaturation();

        EXPECT_CALL(*getCameraSurfaceControl(), setSize(WIDTH, HEIGHT))
            .WillOnce(Return(0))
            .RetiresOnSaturation();

        EXPECT_CALL(*getCameraSurfaceControl(), setPosition(_, _)).WillRepeatedly(Return(0));

        EXPECT_CALL(getQCarCamMock(), qcarcam_start(HANDLER))
            .WillOnce(Return(QCARCAM_RET_OK))
            .RetiresOnSaturation();
    }

    void setUpConfigSequence()
    {
        using namespace ::testing;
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

        EXPECT_CALL(getVehicleConfigMock(), getByte(_, _))
            .WillRepeatedly(Return(common::ERR_SUCCESS));

        EXPECT_CALL(getVehicleConfigMock(), getByte("CAN_ARCHI", _))
            .Times(AtLeast(1))
            .WillRepeatedly(DoAll(SetArgReferee<1>(static_cast<uint8_t>(ECanArchType::PNET)),
                                  Return(common::ERR_SUCCESS)));

        EXPECT_CALL(getVehicleConfigMock(), getByte("PNET_PROXI_VEHICLE_LINE", _))
            .Times(AtLeast(1))
            .WillRepeatedly(DoAll(SetArgReferee<1>(static_cast<uint8_t>(VehicleLineIdSR22::VL_D2)),
                                  Return(common::ERR_SUCCESS)));
        EXPECT_CALL(getVehicleConfigMock(),
                    getByte("PNET_PROXI_FULL_CENTRAL_VISION_PROCESSING_PRESENT", _))
            .Times(AtLeast(1))
            .WillRepeatedly(
                DoAll(SetArgReferee<1>(PROXI_VALUE_PRESENT), Return(common::ERR_SUCCESS)));
        EXPECT_CALL(getVehicleConfigMock(), getByte("PNET_PROXI_REAR_VIEW_CAMERA", _))
            .Times(AtLeast(1))
            .WillRepeatedly(
                DoAll(SetArgReferee<1>(PROXI_VALUE_ABSENT), Return(common::ERR_SUCCESS)));
        EXPECT_CALL(getVehicleConfigMock(),
                    getByte("PNET_PROXI_DGTL_RVC_PRSNT_DIGITAL_REAR_VIEW_CAMERA_PRESENT", _))
            .Times(AtLeast(1))
            .WillRepeatedly(
                DoAll(SetArgReferee<1>(PROXI_VALUE_PRESENT), Return(common::ERR_SUCCESS)));
        EXPECT_CALL(getVehicleConfigMock(), getByte("PNET_PROXI_CVPM", _))
            .Times(AtLeast(1))
            .WillRepeatedly(
                DoAll(SetArgReferee<1>(PROXI_VALUE_PRESENT), Return(common::ERR_SUCCESS)));
        EXPECT_CALL(getVehicleConfigMock(), getByte("PNET_PROXI_AUXILIARY_TRAILER_CAMERA", _))
            .Times(AtLeast(1))
            .WillRepeatedly(
                DoAll(SetArgReferee<1>(PROXI_VALUE_PRESENT), Return(common::ERR_SUCCESS)));
    }

    void setUpInitSurfaceExpectationsSequence()
    {
        setUpInitSurfaceExpectations(CAMERA_MAIN_SURFACE_NAME, getCameraSurfaceControl(),
                                     getCameraSurface(), CAMERA_SURFACE_LAYER,
                                     HAL_PIXEL_FORMAT_CbYCrY_422_I);
        setUpInitSurfaceExpectations(CAMERA_BACKGROUND_SURFACE_NAME, getBackgroundSurfaceControl(),
                                     getBackgroundSurface(), CAMERA_SURFACE_LAYER - 1,
                                     HAL_PIXEL_FORMAT_CbYCrY_422_I);
        setUpInitSurfaceExpectations(CAMERA_SUB1_SURFACE_NAME, getCameraSurfaceControl(),
                                     getCameraSurface(), CAMERA_SURFACE_LAYER,
                                     HAL_PIXEL_FORMAT_CbYCrY_422_I);
        setUpInitSurfaceExpectations(CAMERA_SUB1_BACKGROUND_SURFACE_NAME,
                                     getBackgroundSurfaceControl(), getBackgroundSurface(),
                                     CAMERA_SURFACE_LAYER - 1, HAL_PIXEL_FORMAT_CbYCrY_422_I);
        setUpInitSurfaceExpectations(CAMERA_SUB2_SURFACE_NAME, getCameraSurfaceControl(),
                                     getCameraSurface(), CAMERA_SURFACE_LAYER,
                                     HAL_PIXEL_FORMAT_CbYCrY_422_I);
        setUpInitSurfaceExpectations(CAMERA_SUB2_BACKGROUND_SURFACE_NAME,
                                     getBackgroundSurfaceControl(), getBackgroundSurface(),
                                     CAMERA_SURFACE_LAYER - 1, HAL_PIXEL_FORMAT_CbYCrY_422_I);
        setUpInitSurfaceExpectations(CAMERA_HMI_SURFACE_NAME, getHMISurfaceControl(),
                                     getHMISurface(), CAMERA_HMI_SURFACE_LAYER,
                                     android::PIXEL_FORMAT_TRANSPARENT);
    }

protected:
    NCDCreator mNCDCreator;
    vehiclepwrmgr::lib::INativeCallback* mPowerManager{nullptr};
    std::shared_ptr<MockINativeClient> mPwrMgrMock{getMockINativeClient()};
    std::shared_ptr<MockICameraIconStatusListener> mCameraIconListener{
        std::make_shared<MockICameraIconStatusListener>()};
    cpucom::ICpuCommandListener* mCpuListener{nullptr};
    std::shared_ptr<MockIRVCStatusListener> mRVCStatusListener{
        std::make_shared<MockIRVCStatusListener>()};
    std::shared_ptr<MockIOptionalCameraButtonPressListener> mOptionalCameraButtonPressListener{
        std::make_shared<MockIOptionalCameraButtonPressListener>()};
};

TEST_F(CACDF_159810, test)
{
    setUpSequence();
    startSequence();

    stopSequence();
}

}  // namespace com::mitsubishielectric::ahu::normalrvc

#endif  // com_mitsubishielectric_ahu_normalrvc_CACDF_159810_H_