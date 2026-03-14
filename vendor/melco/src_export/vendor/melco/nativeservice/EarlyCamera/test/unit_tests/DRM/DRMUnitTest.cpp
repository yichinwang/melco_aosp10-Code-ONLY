/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gmock/gmock.h>
#include <gtest/gtest.h>

#include "DRM/DRMDeviceMockHolder.h"
#include "EventProcessor/MockIInternalEventPusher.h"
#include "LinuxOSApi/MockLinuxOSApiHolder.h"

#include "C2D2/C2D2FunctionMockHolder.h"
#include "DRM/DRMConstants.h"
#include "DRM/DRMUnit.h"

using ::testing::_;
using ::testing::Return;
using ::testing::SetArgPointee;

using namespace std::chrono_literals;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlycamera {

const Resolution16_t DUMMY_DISPLAY_RESOLUTION{1024, 768};
const size_t DISPLAY_BUFFER_SIZE = 3145728;

const Resolution16_t DUMMY_CAMERA_RESOLUTION{640, 480};
const size_t CAMERA_BUFFER_SIZE = 614400;

const uint64_t PROPERTY_ENABLED{1};
const uint64_t PROPERTY_DISABLED{0};

const size_t NUM_PLANE_PROPERTIES = 12;
const std::string PLANE_PROPERTIES_NAMES[NUM_PLANE_PROPERTIES] = {
    "FB_ID",  "CRTC_ID", "zpos",  "alpha", "CRTC_X", "CRTC_Y",
    "CRTC_W", "CRTC_H",  "SRC_X", "SRC_Y", "SRC_W",  "SRC_H"};

const uint64_t PLANE_ALPHA_VISIBLE = 255;
const uint64_t PLANE_ALPHA_TRANSPARENT = 0;

class DRMUnitTest : public ::testing::Test {
public:
    DRMUnitTest()
        : mEventPusherPtr{nullptr}
        , mDeviceFD{1}
        , mIonFD{2}
        , mCameraIonFD{3}
        , mConnectors{2}
        , mEncoders{3}
        , mProps{1, 2}
        , mCrtcs{4}
        , mPlanes{5}
        , mDummyGPUAddress{8}
        , mDummyCameraGPUAddress{29}
        , mDisplayC2DSurfaceId{6}
        , mCameraC2DSurfaceId{7}
        , mFrameBufferId{333} {};

    void SetUp() override
    {
        for (uint32_t i = 1; i <= NUM_PLANE_PROPERTIES; i++) {
            mPlaneProps.push_back(i);
            drmModePropertyRes property;
            property.prop_id = i;
            strncpy(property.name, PLANE_PROPERTIES_NAMES[i - 1].c_str(), DRM_PROP_NAME_LEN);
            mPlaneProperties.push_back(property);
        }

        mDrmPlaneProperties.props = &mPlaneProps[0];

        mEventPusher = std::make_unique<MockIInternalEventPusher>();
        mEventPusherPtr = mEventPusher.get();

        // code works with allocated buffers memory so require this for tests
        mDummyMapped = new char[DISPLAY_BUFFER_SIZE]();
    }
    void TearDown() override { delete mDummyMapped; }

    void initExpectations()
    {
        C2DDriverInitExpectations();

        openDRMDeviceExpectations();

        initClientCapExpectations();

        initResourcesExpectations();

        initConnectorExpectations();

        initCrtcExpectations();

        initPlaneExpectations();

        initAllocateDisplayBuffersExpectations();

        setupConnectorExpectations();

        C2DDisplayContextInitExpectations();
    }

    void initDRM()
    {
        initExpectations();

        mUnit = std::make_unique<DRMUnit>(std::move(mEventPusher));
        EXPECT_TRUE(mUnit->init(DUMMY_DISPLAY_RESOLUTION));

        VerifyAndClearExpectations();
    }

    void deInitDRM()
    {
        ASSERT_TRUE(mUnit);

        deinitSetupConnectorExpectations();

        deinitResourcesExpectations();

        C2DDriverDeInitExpectations();

        deinitAllocateDisplayBuffersExpectations();

        C2DDisplayContextDeInitExpectations();

        closeDRMDeviceExpectations();

        EXPECT_TRUE(mUnit->deinit());
        mUnit.reset();
    }

    void initCameraBuffers()
    {
        auto clipping = ClippingRect(0, 0, 0, 0);
        auto displayAdj = ClippingRect(0, 0, 0, 0);

        auto videoBuffersInfo =
            std::make_unique<VideoBuffersInfo>(DUMMY_CAMERA_RESOLUTION, QCARCAM_FMT_UYVY_8);

        allocateCameraBuffersExpectations();

        C2DCameraContextInitExpectations();

        EXPECT_TRUE(mUnit->initVideoBuffers(*videoBuffersInfo, QCARCAM_FRAME_BUFFERS_NUM, clipping,
                                            displayAdj, EResizeMode::Fullscreen));
    }

protected:
    std::unique_ptr<DRMUnit> mUnit;

    std::unique_ptr<MockIInternalEventPusher> mEventPusher;
    MockIInternalEventPusher* mEventPusherPtr;

    MockLinuxOSApiHolder mMockLinuxOSApi;
    DRMDeviceMockHolder mDRMDeviceMockHolder;
    C2D2FunctionMockHolder mC2D2MockHolder;

    ::testing::Sequence seq;

    // stored device file descriptor
    int mDeviceFD;
    int mIonFD;
    int mCameraIonFD;

    uint32_t mConnectors;
    uint32_t mEncoders;

    uint32_t mProps[2];
    uint64_t mProp_values{0};
    uint32_t mCrtcs;
    uint32_t mPlanes;

    std::vector<uint32_t> mPlaneProps;
    std::vector<drmModePropertyRes> mPlaneProperties;

    char* mDummyMapped;
    int mDummyGPUAddress;
    int mDummyCameraGPUAddress;
    uint32 mDisplayC2DSurfaceId;
    uint32 mCameraC2DSurfaceId;
    uint32_t mFrameBufferId;

    ClippingRect mClipping = ClippingRect(0, 0, 0, 0);
    ClippingRect mDisplayAdj = ClippingRect(0, 0, 0, 0);

    drmModeModeInfo mDrmModeModeInfo{.hdisplay = DUMMY_DISPLAY_RESOLUTION.width,
                                     .vdisplay = DUMMY_DISPLAY_RESOLUTION.height};

    drmModeConnector mDrmModeConnector{
        .connector_id = mConnectors,
        .encoder_id = 1,
        .connector_type = 1,
        .connector_type_id = 1,
        .connection = DRM_MODE_CONNECTED,
        .count_modes = 1,
        .modes = &mDrmModeModeInfo,
        .count_props = 1,
        .props = mProps,
        .prop_values = &mProp_values,
        .count_encoders = 1,
        .encoders = &mEncoders,
    };

    drmModeRes mResources{
        .count_crtcs = 1,
        .crtcs = &mCrtcs,
        .count_connectors = 1,
        .connectors = &mConnectors,
        .count_encoders = 1,
        .encoders = &mEncoders,
    };

    drmModeObjectProperties mDrmModeConnectorProperties{
        .count_props = 1,
        .props = mProps,
        .prop_values = &mProp_values,
    };

    drmModeObjectProperties mDrmModeCRTCProperties{
        .count_props = 2,
        .props = mProps,
        .prop_values = &mProp_values,
    };

    drmModeObjectProperties mDrmPlaneProperties{
        .count_props = NUM_PLANE_PROPERTIES,
        .prop_values = &mProp_values,
    };

    drmModePropertyRes mDrmModePropertyRes{
        .prop_id = 1,
        .name = "CRTC_ID",
    };

    drmModeEncoder mDrmModeEncoder{
        .encoder_id = 1,
        .encoder_type = 1,
        .crtc_id = 1,
        .possible_crtcs = 1,
        .possible_clones = 1,
    };

    drmModeCrtc mDrmModeCrtc{
        .crtc_id = mCrtcs,
        .mode = mDrmModeModeInfo,
    };

    drmModePropertyRes mCrtcActivePropertyRes{
        .prop_id = 1,
        .name = "ACTIVE",
    };

    drmModePropertyRes mCrtcModePropertyRes{
        .prop_id = 2,
        .name = "MODE_ID",
    };

    drmModePlaneRes mDrmModePlaneRes{
        .count_planes = 1,
        .planes = &mPlanes,
    };

    drmModePlane mDrmModePlane{
        .count_formats = 1,
        .plane_id = mPlanes,
        .crtc_id = 1,
        .fb_id = 1,
        .crtc_x = 1,
        .crtc_y = 1,
        .x = 1,
        .y = 1,
        .possible_crtcs = 1,
        .gamma_size = 1,
    };

    drmModeAtomicReq mDrmModeAtomicReq;

    ion_allocation_data mDisplayIonAllocData{
        .len = DISPLAY_BUFFER_SIZE,
        .heap_id_mask = 15,
        .flags = 0,
        .fd = 10,
    };

    ion_allocation_data mCameraIonAllocData{
        .len = CAMERA_BUFFER_SIZE,
        .heap_id_mask = 15,
        .flags = 0,
        .fd = 20,
    };

    void VerifyAndClearExpectations()
    {
        ::testing::Mock::VerifyAndClearExpectations(&mDRMDeviceMockHolder.getDRMDeviceMock());
        ::testing::Mock::VerifyAndClearExpectations(&mMockLinuxOSApi.getMockLinuxOSApi());
        ::testing::Mock::VerifyAndClearExpectations(&mC2D2MockHolder.getC2D2FunctionMock());
    }

    void openDRMDeviceExpectations()
    {
        EXPECT_CALL(mMockLinuxOSApi.getMockLinuxOSApi(), open(EDRM_DEVICE, _))
            .WillOnce(Return(mDeviceFD));

        EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(),
                    drmGetCap(mDeviceFD, DRM_CAP_DUMB_BUFFER, _))
            .WillOnce(DoAll(SetArgPointee<2>(1), Return(1)));
    }

    void closeDRMDeviceExpectations()
    {
        EXPECT_CALL(mMockLinuxOSApi.getMockLinuxOSApi(), close(mDeviceFD)).WillOnce(Return(0));
    }

    void initClientCapExpectations()
    {
        EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(),
                    drmSetClientCap(mDeviceFD, DRM_CLIENT_CAP_UNIVERSAL_PLANES, 1))
            .WillOnce(Return(0));

        EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(),
                    drmSetClientCap(mDeviceFD, DRM_CLIENT_CAP_ATOMIC, 1))
            .WillOnce(Return(0));
    }

    void initResourcesExpectations()
    {
        EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(), drmModeGetResources(mDeviceFD))
            .WillOnce(Return(&mResources));
    }

    void deinitResourcesExpectations()
    {
        EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(), drmModeFreeResources(&mResources));
    }

    void initConnectorExpectations()
    {
        EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(),
                    drmModeGetConnector(mDeviceFD, mResources.connectors[0]))
            .InSequence(seq)
            .WillOnce(Return(&mDrmModeConnector));

        EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(),
                    drmModeObjectGetProperties(mDeviceFD, mDrmModeConnector.connector_id,
                                               DRM_MODE_OBJECT_CONNECTOR))
            .WillOnce(Return(&mDrmModeConnectorProperties));

        EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(),
                    drmModeGetProperty(mDeviceFD, mProps[0]))
            .InSequence(seq)
            .WillOnce(Return(&mDrmModePropertyRes));

        EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(),
                    drmModeFreeProperty(&mDrmModePropertyRes));

        EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(),
                    drmModeFreeConnector(&mDrmModeConnector))
            .InSequence(seq);

        EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(),
                    drmModeFreeObjectProperties(&mDrmModeConnectorProperties))
            .InSequence(seq);
    }

    void initCrtcExpectations()
    {
        EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(),
                    drmModeGetConnector(mDeviceFD, mDrmModeConnector.connector_id))
            .InSequence(seq)
            .WillOnce(Return(&mDrmModeConnector));

        EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(),
                    drmModeGetEncoder(mDeviceFD, mEncoders))
            .WillOnce(Return(&mDrmModeEncoder));

        EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(), drmModeGetCrtc(mDeviceFD, mCrtcs))
            .WillOnce(Return(&mDrmModeCrtc));

        EXPECT_CALL(
            mDRMDeviceMockHolder.getDRMDeviceMock(),
            drmModeObjectGetProperties(mDeviceFD, mDrmModeCrtc.crtc_id, DRM_MODE_OBJECT_CRTC))
            .WillOnce(Return(&mDrmModeCRTCProperties));

        EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(),
                    drmModeGetProperty(mDeviceFD, mProps[0]))
            .InSequence(seq)
            .WillOnce(Return(&mCrtcActivePropertyRes));

        EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(),
                    drmModeGetProperty(mDeviceFD, mProps[1]))
            .InSequence(seq)
            .WillOnce(Return(&mCrtcModePropertyRes));

        EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(),
                    drmModeFreeProperty(&mCrtcActivePropertyRes));

        EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(),
                    drmModeFreeProperty(&mCrtcModePropertyRes));

        EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(),
                    drmModeFreeObjectProperties(&mDrmModeCRTCProperties))
            .InSequence(seq);
        EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(), drmModeFreeEncoder(&mDrmModeEncoder));
        EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(), drmModeFreeCrtc(&mDrmModeCrtc));

        EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(),
                    drmModeFreeConnector(&mDrmModeConnector))
            .InSequence(seq);
    }

    void initPlaneExpectations()
    {
        EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(), drmModeGetPlaneResources(mDeviceFD))
            .WillOnce(Return(&mDrmModePlaneRes));

        EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(), drmModeGetPlane(mDeviceFD, mPlanes))
            .WillOnce(Return(&mDrmModePlane));

        EXPECT_CALL(
            mDRMDeviceMockHolder.getDRMDeviceMock(),
            drmModeObjectGetProperties(mDeviceFD, mDrmModePlane.plane_id, DRM_MODE_OBJECT_PLANE))
            .WillOnce(Return(&mDrmPlaneProperties));

        for (uint32_t i = 0; i < NUM_PLANE_PROPERTIES; i++) {
            EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(),
                        drmModeGetProperty(mDeviceFD, mPlaneProps[i]))
                .InSequence(seq)
                .WillOnce(Return(&mPlaneProperties[i]));
        }

        for (uint32_t i = 0; i < NUM_PLANE_PROPERTIES; i++) {
            EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(),
                        drmModeFreeProperty(&mPlaneProperties[i]));
        }

        EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(),
                    drmModeFreeObjectProperties(&mDrmPlaneProperties))
            .InSequence(seq);

        EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(), drmModeFreePlane(&mDrmModePlane));

        EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(),
                    drmModeFreePlaneResources(&mDrmModePlaneRes));
    }

    void setupConnectorExpectations()
    {
        uint32_t blob_id = 15;

        EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(), drmModeAtomicAlloc())
            .WillOnce(Return(&mDrmModeAtomicReq));

        EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(),
                    drmModeCreatePropertyBlob(mDeviceFD, _, sizeof(drmModeModeInfo), _))
            .WillOnce(DoAll(SetArgPointee<3>(blob_id), Return(0)));

        // set MODE_ID
        EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(),
                    drmModeAtomicAddProperty(&mDrmModeAtomicReq, mCrtcs,
                                             mCrtcModePropertyRes.prop_id, blob_id));

        // set active
        EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(),
                    drmModeAtomicAddProperty(&mDrmModeAtomicReq, mCrtcs,
                                             mCrtcActivePropertyRes.prop_id, PROPERTY_ENABLED));

        // set CRTC_ID
        EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(),
                    drmModeAtomicAddProperty(&mDrmModeAtomicReq, mDrmModeConnector.connector_id,
                                             mDrmModePropertyRes.prop_id, mCrtcs));

        EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(),
                    drmModeAtomicCommit(mDeviceFD, &mDrmModeAtomicReq, _, _))
            .InSequence(seq)
            .WillOnce(Return(0));

        EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(),
                    drmModeAtomicSetCursor(&mDrmModeAtomicReq, _))
            .InSequence(seq);
    }

    void deinitSetupConnectorExpectations()
    {
        EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(),
                    drmModeAtomicAddProperty(&mDrmModeAtomicReq, mDrmModePlane.plane_id,
                                             mPlaneProperties[0].prop_id, 0));

        EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(),
                    drmModeAtomicAddProperty(&mDrmModeAtomicReq, mDrmModePlane.plane_id,
                                             mPlaneProperties[1].prop_id, 0));

        // set MODE_ID
        EXPECT_CALL(
            mDRMDeviceMockHolder.getDRMDeviceMock(),
            drmModeAtomicAddProperty(&mDrmModeAtomicReq, mCrtcs, mCrtcModePropertyRes.prop_id, 0));

        // set active
        EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(),
                    drmModeAtomicAddProperty(&mDrmModeAtomicReq, mCrtcs,
                                             mCrtcActivePropertyRes.prop_id, PROPERTY_DISABLED));

        // set CRTC_ID
        EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(),
                    drmModeAtomicAddProperty(&mDrmModeAtomicReq, mDrmModeConnector.connector_id,
                                             mDrmModePropertyRes.prop_id, 0));

        EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(),
                    drmModeAtomicCommit(mDeviceFD, &mDrmModeAtomicReq, _, _))
            .InSequence(seq)
            .WillOnce(Return(0));

        EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(),
                    drmModeAtomicSetCursor(&mDrmModeAtomicReq, _))
            .InSequence(seq);

        EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(), drmModeAtomicFree(&mDrmModeAtomicReq));
    }

    void initAllocateDisplayBuffersExpectations()
    {
        EXPECT_CALL(mMockLinuxOSApi.getMockLinuxOSApi(), open(ION_NODE, _))
            .WillOnce(Return(mIonFD));

        EXPECT_CALL(mMockLinuxOSApi.getMockLinuxOSApi(), ioctl(mIonFD, ION_IOC_ALLOC, _))
            .Times(DRM_FRAME_BUFFERS_NUM)
            .WillRepeatedly(DoAll(SetArgPointee<2>(mDisplayIonAllocData), Return(0)));

        EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(),
                    drmIoctl(mDeviceFD, DRM_IOCTL_PRIME_FD_TO_HANDLE, _))
            .WillRepeatedly(Return(0));

        EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(),
                    drm_mmap(_, DISPLAY_BUFFER_SIZE, _, _, mDisplayIonAllocData.fd, 0))
            .Times(DRM_FRAME_BUFFERS_NUM)
            .WillRepeatedly(Return(mDummyMapped));

        EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(),
                    drmModeAddFB2(mDeviceFD, DUMMY_DISPLAY_RESOLUTION.width,
                                  DUMMY_DISPLAY_RESOLUTION.height, _, _, _, _, _, _))
            .WillRepeatedly(DoAll(SetArgPointee<7>(mFrameBufferId), Return(0)));

        EXPECT_CALL(mMockLinuxOSApi.getMockLinuxOSApi(), close(mIonFD))
            .InSequence(seq)
            .WillOnce(Return(0));
    }

    void deinitAllocateDisplayBuffersExpectations()
    {
        EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(), drmModeRmFB(mDeviceFD, mFrameBufferId))
            .WillRepeatedly(Return(0));

        EXPECT_CALL(mMockLinuxOSApi.getMockLinuxOSApi(), munmap(mDummyMapped, DISPLAY_BUFFER_SIZE))
            .Times(DRM_FRAME_BUFFERS_NUM)
            .WillRepeatedly(Return(0));

        EXPECT_CALL(mMockLinuxOSApi.getMockLinuxOSApi(), close(mDisplayIonAllocData.fd))
            .Times(DRM_FRAME_BUFFERS_NUM)
            .WillRepeatedly(Return(0));
    }

    void C2DDriverInitExpectations()
    {
        EXPECT_CALL(mC2D2MockHolder.getC2D2FunctionMock(), c2dDriverInit)
            .WillOnce(Return(C2D_STATUS_OK));
    }

    void C2DDriverDeInitExpectations()
    {
        EXPECT_CALL(mC2D2MockHolder.getC2D2FunctionMock(), c2dDriverDeInit)
            .WillOnce(Return(C2D_STATUS_OK));
    }

    void C2DDisplayContextInitExpectations()
    {
        EXPECT_CALL(mC2D2MockHolder.getC2D2FunctionMock(),
                    c2dMapAddr(mDisplayIonAllocData.fd, mDummyMapped, DISPLAY_BUFFER_SIZE, _, _, _))
            .Times(DRM_FRAME_BUFFERS_NUM)
            .WillRepeatedly(DoAll(SetArgPointee<5>(&mDummyGPUAddress), Return(C2D_STATUS_OK)));

        EXPECT_CALL(mC2D2MockHolder.getC2D2FunctionMock(),
                    c2dCreateSurface(
                        _, _, (C2D_SURFACE_TYPE)(C2D_SURFACE_RGB_HOST | C2D_SURFACE_WITH_PHYS), _))
            .Times(DRM_FRAME_BUFFERS_NUM)
            .WillRepeatedly(DoAll(SetArgPointee<0>(mDisplayC2DSurfaceId), Return(C2D_STATUS_OK)));
    }

    void C2DDisplayContextDeInitExpectations()
    {
        EXPECT_CALL(mC2D2MockHolder.getC2D2FunctionMock(), c2dDestroySurface(mDisplayC2DSurfaceId))
            .Times(DRM_FRAME_BUFFERS_NUM)
            .WillRepeatedly(Return(C2D_STATUS_OK));

        EXPECT_CALL(mC2D2MockHolder.getC2D2FunctionMock(), c2dUnMapAddr(&mDummyGPUAddress))
            .Times(DRM_FRAME_BUFFERS_NUM)
            .WillRepeatedly(Return(C2D_STATUS_OK));
    }

    void C2DCameraContextInitExpectations()
    {
        EXPECT_CALL(mC2D2MockHolder.getC2D2FunctionMock(),
                    c2dMapAddr(mCameraIonAllocData.fd, mDummyMapped, CAMERA_BUFFER_SIZE, _, _, _))
            .Times(QCARCAM_FRAME_BUFFERS_NUM)
            .WillRepeatedly(
                DoAll(SetArgPointee<5>(&mDummyCameraGPUAddress), Return(C2D_STATUS_OK)));

        EXPECT_CALL(mC2D2MockHolder.getC2D2FunctionMock(),
                    c2dCreateSurface(
                        _, _, (C2D_SURFACE_TYPE)(C2D_SURFACE_YUV_HOST | C2D_SURFACE_WITH_PHYS), _))
            .Times(QCARCAM_FRAME_BUFFERS_NUM)
            .WillRepeatedly(DoAll(SetArgPointee<0>(mCameraC2DSurfaceId), Return(C2D_STATUS_OK)));
    }

    void C2DCameraContextDeInitExpectations()
    {
        EXPECT_CALL(mC2D2MockHolder.getC2D2FunctionMock(), c2dDestroySurface(mCameraC2DSurfaceId))
            .Times(QCARCAM_FRAME_BUFFERS_NUM)
            .WillRepeatedly(Return(C2D_STATUS_OK));

        EXPECT_CALL(mC2D2MockHolder.getC2D2FunctionMock(), c2dUnMapAddr(&mDummyCameraGPUAddress))
            .Times(QCARCAM_FRAME_BUFFERS_NUM)
            .WillRepeatedly(Return(C2D_STATUS_OK));
    }

    void C2DFrameProcessExpectations()
    {
        EXPECT_CALL(mC2D2MockHolder.getC2D2FunctionMock(), c2dUpdateSurface(_, _, _, _))
            .Times(QCARCAM_FRAME_BUFFERS_NUM)
            .WillRepeatedly(Return(C2D_STATUS_OK));

        EXPECT_CALL(mC2D2MockHolder.getC2D2FunctionMock(),
                    c2dDraw(mDisplayC2DSurfaceId, _, _, _, _, _, _))
            .Times(QCARCAM_FRAME_BUFFERS_NUM)
            .WillRepeatedly(Return(C2D_STATUS_OK));

        EXPECT_CALL(mC2D2MockHolder.getC2D2FunctionMock(), c2dFlush(mDisplayC2DSurfaceId, _))
            .Times(QCARCAM_FRAME_BUFFERS_NUM)
            .WillRepeatedly(Return(C2D_STATUS_OK));

        EXPECT_CALL(mC2D2MockHolder.getC2D2FunctionMock(), c2dWaitTimestamp(_))
            .Times(QCARCAM_FRAME_BUFFERS_NUM)
            .WillRepeatedly(Return(C2D_STATUS_OK));
    }

    void allocateCameraBuffersExpectations()
    {
        EXPECT_CALL(mMockLinuxOSApi.getMockLinuxOSApi(), open(ION_NODE, _))
            .WillOnce(Return(mCameraIonFD));

        EXPECT_CALL(mMockLinuxOSApi.getMockLinuxOSApi(), ioctl(mCameraIonFD, ION_IOC_ALLOC, _))
            .Times(QCARCAM_FRAME_BUFFERS_NUM)
            .WillRepeatedly(DoAll(SetArgPointee<2>(mCameraIonAllocData), Return(0)));

        EXPECT_CALL(mMockLinuxOSApi.getMockLinuxOSApi(), mmap(0, CAMERA_BUFFER_SIZE, _, _, _, _))
            .Times(QCARCAM_FRAME_BUFFERS_NUM)
            .InSequence(seq)
            .WillRepeatedly(Return(mDummyMapped));

        EXPECT_CALL(mMockLinuxOSApi.getMockLinuxOSApi(), close(mCameraIonFD)).WillOnce(Return(0));
    }

    void deallocateCameraBuffersExpectations()
    {
        EXPECT_CALL(mMockLinuxOSApi.getMockLinuxOSApi(), munmap(mDummyMapped, CAMERA_BUFFER_SIZE))
            .Times(QCARCAM_FRAME_BUFFERS_NUM)
            .WillRepeatedly(Return(0));

        EXPECT_CALL(mMockLinuxOSApi.getMockLinuxOSApi(), close(mCameraIonAllocData.fd))
            .Times(QCARCAM_FRAME_BUFFERS_NUM)
            .WillRepeatedly(Return(0));
    }

    void setupPlaneOnPreviewExpectations(uint64_t alpha)
    {
        ASSERT_EQ(mPlaneProperties.size(), NUM_PLANE_PROPERTIES);
        // skip FB_ID
        for (uint32_t i = 1; i < NUM_PLANE_PROPERTIES; i++) {
            if (!strcmp(mPlaneProperties[i].name, "alpha")) {
                EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(),
                            drmModeAtomicAddProperty(&mDrmModeAtomicReq, mDrmModePlane.plane_id,
                                                     mPlaneProperties[i].prop_id, alpha));
            }
            else if (!strcmp(mPlaneProperties[i].name, "zpos")) {
                EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(),
                            drmModeAtomicAddProperty(&mDrmModeAtomicReq, mDrmModePlane.plane_id,
                                                     mPlaneProperties[i].prop_id, 0));
            }
            else if (!strcmp(mPlaneProperties[i].name, "CRTC_W")) {
                EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(),
                            drmModeAtomicAddProperty(&mDrmModeAtomicReq, mDrmModePlane.plane_id,
                                                     mPlaneProperties[i].prop_id,
                                                     DUMMY_DISPLAY_RESOLUTION.width));
            }
            else if (!strcmp(mPlaneProperties[i].name, "CRTC_H")) {
                EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(),
                            drmModeAtomicAddProperty(&mDrmModeAtomicReq, mDrmModePlane.plane_id,
                                                     mPlaneProperties[i].prop_id,
                                                     DUMMY_DISPLAY_RESOLUTION.height));
            }
            else if (!strcmp(mPlaneProperties[i].name, "SRC_W")) {
                EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(),
                            drmModeAtomicAddProperty(
                                &mDrmModeAtomicReq, mDrmModePlane.plane_id,
                                mPlaneProperties[i].prop_id,
                                static_cast<uint64_t>(DUMMY_DISPLAY_RESOLUTION.width << 16)));
            }
            else if (!strcmp(mPlaneProperties[i].name, "SRC_H")) {
                EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(),
                            drmModeAtomicAddProperty(
                                &mDrmModeAtomicReq, mDrmModePlane.plane_id,
                                mPlaneProperties[i].prop_id,
                                static_cast<uint64_t>(DUMMY_DISPLAY_RESOLUTION.height << 16)));
            }

            else {
                EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(),
                            drmModeAtomicAddProperty(&mDrmModeAtomicReq, mDrmModePlane.plane_id,
                                                     mPlaneProperties[i].prop_id, _));
            }
        }
    }

    void displayBufferToDisplay(int times)
    {
        ASSERT_EQ(mPlaneProperties.size(), NUM_PLANE_PROPERTIES);
        EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(),
                    drmModeAtomicAddProperty(&mDrmModeAtomicReq, mDrmModePlane.plane_id,
                                             mPlaneProperties[0].prop_id, mFrameBufferId))
            .Times(times);

        EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(),
                    drmModeAtomicCommit(mDeviceFD, &mDrmModeAtomicReq, _, _))
            .Times(times)
            .WillRepeatedly(Return(0));

        EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(),
                    drmModeAtomicSetCursor(&mDrmModeAtomicReq, _))
            .Times(times);
    }

    void eraseScreenExpectaions()
    {
        setupPlaneOnPreviewExpectations(PLANE_ALPHA_TRANSPARENT);

        EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(),
                    drmModeAtomicCommit(mDeviceFD, &mDrmModeAtomicReq, _, _))
            .InSequence(seq)
            .WillOnce(Return(0));

        EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(),
                    drmModeAtomicSetCursor(&mDrmModeAtomicReq, _))
            .InSequence(seq);
    }

    void stopPlaybackExpectations()
    {
        ASSERT_NE(mEventPusherPtr, nullptr);
        EXPECT_CALL(*mEventPusherPtr, pushEvent(EInternalEvent::ScreenOff));

        // erase screen
        eraseScreenExpectaions();
    }
};

TEST_F(DRMUnitTest, init_deinit)
{
    initDRM();

    deInitDRM();
}

TEST_F(DRMUnitTest, init_twice)
{
    initDRM();
    ASSERT_TRUE(mUnit);
    EXPECT_FALSE(mUnit->init(DUMMY_DISPLAY_RESOLUTION));
}

TEST_F(DRMUnitTest, deinit_twice)
{
    initDRM();
    ASSERT_TRUE(mUnit);

    deinitResourcesExpectations();

    C2DDriverDeInitExpectations();

    deinitSetupConnectorExpectations();

    deinitAllocateDisplayBuffersExpectations();

    C2DDisplayContextDeInitExpectations();

    closeDRMDeviceExpectations();
    EXPECT_TRUE(mUnit->deinit());
    EXPECT_TRUE(mUnit->deinit());
}

TEST_F(DRMUnitTest, init_c2ddriver_fails)
{
    EXPECT_CALL(mC2D2MockHolder.getC2D2FunctionMock(), c2dDriverInit)
        .WillOnce(Return(C2D_STATUS_NOT_SUPPORTED));

    EXPECT_CALL(mC2D2MockHolder.getC2D2FunctionMock(), c2dDriverDeInit).Times(0);

    mUnit = std::make_unique<DRMUnit>(std::move(mEventPusher));
    EXPECT_FALSE(mUnit->init(DUMMY_DISPLAY_RESOLUTION));
}

TEST_F(DRMUnitTest, init_open_device_fails)
{
    C2DDriverInitExpectations();
    EXPECT_CALL(mMockLinuxOSApi.getMockLinuxOSApi(), open(EDRM_DEVICE, _)).WillOnce(Return(-1));

    mUnit = std::make_unique<DRMUnit>(std::move(mEventPusher));
    EXPECT_FALSE(mUnit->init(DUMMY_DISPLAY_RESOLUTION));
}

TEST_F(DRMUnitTest, init_allocateBuffers_fails)
{
    C2DDriverInitExpectations();

    openDRMDeviceExpectations();

    initClientCapExpectations();

    initResourcesExpectations();

    initConnectorExpectations();

    initCrtcExpectations();

    initPlaneExpectations();

    EXPECT_CALL(mMockLinuxOSApi.getMockLinuxOSApi(), open(ION_NODE, _)).WillOnce(Return(-1));

    mUnit = std::make_unique<DRMUnit>(std::move(mEventPusher));
    EXPECT_FALSE(mUnit->init(DUMMY_DISPLAY_RESOLUTION));
}

TEST_F(DRMUnitTest, init_setupConnector_fails)
{
    C2DDriverInitExpectations();

    openDRMDeviceExpectations();

    initClientCapExpectations();

    initResourcesExpectations();

    initConnectorExpectations();

    initCrtcExpectations();

    initPlaneExpectations();

    initAllocateDisplayBuffersExpectations();

    EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(), drmModeAtomicAlloc())
        .WillOnce(Return(nullptr));

    deinitResourcesExpectations();

    C2DDriverDeInitExpectations();

    deinitAllocateDisplayBuffersExpectations();

    closeDRMDeviceExpectations();

    mUnit = std::make_unique<DRMUnit>(std::move(mEventPusher));
    EXPECT_FALSE(mUnit->init(DUMMY_DISPLAY_RESOLUTION));

    VerifyAndClearExpectations();
}

TEST_F(DRMUnitTest, init_initDisplayContext_fails)
{
    C2DDriverInitExpectations();

    openDRMDeviceExpectations();

    initClientCapExpectations();

    initResourcesExpectations();

    initConnectorExpectations();

    initCrtcExpectations();

    initPlaneExpectations();

    initAllocateDisplayBuffersExpectations();

    setupConnectorExpectations();

    EXPECT_CALL(mC2D2MockHolder.getC2D2FunctionMock(),
                c2dMapAddr(mDisplayIonAllocData.fd, mDummyMapped, DISPLAY_BUFFER_SIZE, _, _, _))
        .WillOnce(Return(C2D_STATUS_NOT_SUPPORTED));

    deinitSetupConnectorExpectations();

    deinitResourcesExpectations();

    C2DDriverDeInitExpectations();

    deinitAllocateDisplayBuffersExpectations();

    closeDRMDeviceExpectations();

    mUnit = std::make_unique<DRMUnit>(std::move(mEventPusher));
    EXPECT_FALSE(mUnit->init(DUMMY_DISPLAY_RESOLUTION));

    VerifyAndClearExpectations();
}

TEST_F(DRMUnitTest, init_deinit_twice)
{
    initDRM();

    deInitDRM();

    // test several times as operations should support this
    initDRM();

    deInitDRM();
}

TEST_F(DRMUnitTest, init_camera_buffers)
{
    initDRM();

    ASSERT_TRUE(mUnit);

    initCameraBuffers();

    C2DCameraContextDeInitExpectations();

    deallocateCameraBuffersExpectations();

    deInitDRM();
}

TEST_F(DRMUnitTest, start_stop_playback)
{
    initDRM();

    ASSERT_TRUE(mUnit);

    initCameraBuffers();

    VerifyAndClearExpectations();

    EXPECT_TRUE(mUnit->startPlayback());

    setupPlaneOnPreviewExpectations(PLANE_ALPHA_TRANSPARENT);

    EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(),
                drmModeAtomicSetCursor(&mDrmModeAtomicReq, _))
        .InSequence(seq);

    EXPECT_TRUE(mUnit->stopPlayback());

    VerifyAndClearExpectations();

    C2DCameraContextDeInitExpectations();

    deallocateCameraBuffersExpectations();

    deInitDRM();
}

TEST_F(DRMUnitTest, show_bluescreen)
{
    initDRM();

    ASSERT_TRUE(mUnit);

    initCameraBuffers();

    VerifyAndClearExpectations();

    EXPECT_TRUE(mUnit->startPlayback());

    // show blue screen
    setupPlaneOnPreviewExpectations(PLANE_ALPHA_VISIBLE);

    displayBufferToDisplay(DRM_FRAME_BUFFERS_NUM);

    ASSERT_NE(mEventPusherPtr, nullptr);
    EXPECT_CALL(*mEventPusherPtr, pushEvent(EInternalEvent::ScreenOn));

    EXPECT_TRUE(mUnit->showBlueScreen());
    std::this_thread::sleep_for(20ms);

    stopPlaybackExpectations();

    EXPECT_TRUE(mUnit->stopPlayback());

    VerifyAndClearExpectations();

    C2DCameraContextDeInitExpectations();

    deallocateCameraBuffersExpectations();

    deInitDRM();
}

TEST_F(DRMUnitTest, show_bluescreen_without_playback)
{
    initDRM();

    ASSERT_TRUE(mUnit);

    initCameraBuffers();

    VerifyAndClearExpectations();

    // show blue screen
    displayBufferToDisplay(0);

    ASSERT_NE(mEventPusherPtr, nullptr);
    EXPECT_CALL(*mEventPusherPtr, pushEvent(EInternalEvent::ScreenOn)).Times(0);

    EXPECT_FALSE(mUnit->showBlueScreen());
    std::this_thread::sleep_for(20ms);

    // No expectations
    EXPECT_TRUE(mUnit->stopPlayback());

    VerifyAndClearExpectations();

    C2DCameraContextDeInitExpectations();

    deallocateCameraBuffersExpectations();

    deInitDRM();
}

TEST_F(DRMUnitTest, show_bluescreen_without_init)
{
    mUnit = std::make_unique<DRMUnit>(std::move(mEventPusher));

    EXPECT_FALSE(mUnit->startPlayback());

    ASSERT_NE(mEventPusherPtr, nullptr);
    EXPECT_CALL(*mEventPusherPtr, pushEvent(EInternalEvent::ScreenOn)).Times(0);

    EXPECT_FALSE(mUnit->showBlueScreen());
    std::this_thread::sleep_for(20ms);

    EXPECT_CALL(*mEventPusherPtr, pushEvent(EInternalEvent::ScreenOff)).Times(0);

    EXPECT_TRUE(mUnit->stopPlayback());

    VerifyAndClearExpectations();

    // no init happened. check that deinit does no actions
    EXPECT_CALL(mMockLinuxOSApi.getMockLinuxOSApi(), close(mDeviceFD)).Times(0);

    EXPECT_TRUE(mUnit->deinit());
    mUnit.reset();
}

TEST_F(DRMUnitTest, display_frame)
{
    initDRM();

    ASSERT_TRUE(mUnit);

    initCameraBuffers();

    VerifyAndClearExpectations();

    EXPECT_TRUE(mUnit->startPlayback());

    // show frame
    C2DFrameProcessExpectations();

    setupPlaneOnPreviewExpectations(PLANE_ALPHA_VISIBLE);
    displayBufferToDisplay(QCARCAM_FRAME_BUFFERS_NUM);

    ASSERT_NE(mEventPusherPtr, nullptr);
    EXPECT_CALL(*mEventPusherPtr, pushEvent(EInternalEvent::ScreenOn));

    for (int i = 0; i < QCARCAM_FRAME_BUFFERS_NUM; i++) {
        EXPECT_TRUE(mUnit->displayVideoBuffer(i));
        std::this_thread::sleep_for(10ms);
    }

    stopPlaybackExpectations();

    EXPECT_TRUE(mUnit->stopPlayback());

    VerifyAndClearExpectations();

    C2DCameraContextDeInitExpectations();

    deallocateCameraBuffersExpectations();

    deInitDRM();
}

TEST_F(DRMUnitTest, display_frame_without_playback)
{
    initDRM();

    ASSERT_TRUE(mUnit);

    initCameraBuffers();

    // show frame
    displayBufferToDisplay(0);

    ASSERT_NE(mEventPusherPtr, nullptr);
    EXPECT_CALL(*mEventPusherPtr, pushEvent(EInternalEvent::ScreenOn)).Times(0);

    for (int i = 0; i < QCARCAM_FRAME_BUFFERS_NUM; i++) {
        EXPECT_FALSE(mUnit->displayVideoBuffer(i));
        std::this_thread::sleep_for(10ms);
    }

    EXPECT_TRUE(mUnit->stopPlayback());

    VerifyAndClearExpectations();

    C2DCameraContextDeInitExpectations();

    deallocateCameraBuffersExpectations();

    deInitDRM();
}

TEST_F(DRMUnitTest, display_frame_without_camera_buffers)
{
    initDRM();

    ASSERT_TRUE(mUnit);

    VerifyAndClearExpectations();

    EXPECT_TRUE(mUnit->startPlayback());

    // show frame
    ASSERT_NE(mEventPusherPtr, nullptr);
    EXPECT_CALL(*mEventPusherPtr, pushEvent(EInternalEvent::ScreenOn)).Times(0);

    for (int i = 0; i < QCARCAM_FRAME_BUFFERS_NUM; i++) {
        EXPECT_FALSE(mUnit->displayVideoBuffer(i));
        std::this_thread::sleep_for(10ms);
    }

    VerifyAndClearExpectations();

    // erase screen
    eraseScreenExpectaions();

    EXPECT_TRUE(mUnit->stopPlayback());

    VerifyAndClearExpectations();

    deInitDRM();
}

}  // namespace earlycamera
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
