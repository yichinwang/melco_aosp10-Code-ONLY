/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "DRM/devices/DRMDevice.h"
#include "DRM/DRMDeviceMockHolder.h"
#include "MockLinuxOSApiHolder.h"

#include <fcntl.h>
#include <gtest/gtest.h>

#include "DRM/DRMConstants.h"

using ::testing::_;
using ::testing::DoAll;
using ::testing::Return;
using ::testing::ReturnNew;
using ::testing::SetArgPointee;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlycamera {

class DRMDeviceTest : public ::testing::Test {
public:
    DRMDeviceTest()
        : mConnectors{1, 2}
        , mFrameBufferId{5}
    {
    }

    void SetUp() override
    {
        // code works with allocated buffers memory so require this for tests
        mDummyMapped = new char[DISPLAY_BUFFER_SIZE]();
    }

    void TearDown() override { delete mDummyMapped; }

protected:
    void successful_open_device()
    {
        EXPECT_CALL(mMockLinuxOSApi.getMockLinuxOSApi(), open(EDRM_DEVICE, O_RDWR | O_CLOEXEC))
            .WillOnce(Return(mFd));
        EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(), drmGetCap(mFd, DRM_CAP_DUMB_BUFFER, _))
            .WillOnce(DoAll(SetArgPointee<2>(1), Return(1)));
    }

    void close_device()
    {
        EXPECT_CALL(mMockLinuxOSApi.getMockLinuxOSApi(), close(mFd)).WillOnce(Return(0));
    }

    void free_ion_buffers()
    {
        EXPECT_CALL(mMockLinuxOSApi.getMockLinuxOSApi(), close(mDisplayIonAllocData.fd))
            .WillRepeatedly(Return(0));
    }

    void successful_initClientCap()
    {  // initClientCap
        EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(),
                    drmSetClientCap(mFd, DRM_CLIENT_CAP_UNIVERSAL_PLANES, 1))
            .WillOnce(Return(0));
        EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(),
                    drmSetClientCap(mFd, DRM_CLIENT_CAP_ATOMIC, 1))
            .WillOnce(Return(0));
    }

    void successful_allocateBuffers()
    {
        EXPECT_CALL(mMockLinuxOSApi.getMockLinuxOSApi(), open(ION_NODE, _))
            .WillOnce(Return(mIonFd));
        EXPECT_CALL(mMockLinuxOSApi.getMockLinuxOSApi(), ioctl(mIonFd, ION_IOC_ALLOC, _))
            .Times(DRM_FRAME_BUFFERS_NUM)
            .WillRepeatedly(DoAll(SetArgPointee<2>(mDisplayIonAllocData), Return(0)));

        EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(),
                    drmIoctl(mFd, DRM_IOCTL_PRIME_FD_TO_HANDLE, _))
            .WillRepeatedly(Return(0));

        EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(),
                    drm_mmap(_, DISPLAY_BUFFER_SIZE, _, _, mDisplayIonAllocData.fd, 0))
            .Times(DRM_FRAME_BUFFERS_NUM)
            .WillRepeatedly(Return(mDummyMapped));

        EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(),
                    drmModeAddFB2(mFd, DUMMY_DISPLAY_RESOLUTION.width,
                                  DUMMY_DISPLAY_RESOLUTION.height, _, _, _, _, _, _))
            .WillRepeatedly(DoAll(SetArgPointee<7>(mFrameBufferId), Return(0)));

        EXPECT_CALL(mMockLinuxOSApi.getMockLinuxOSApi(), close(mIonFd)).WillOnce(Return(0));
    }

    void successful_init_expectations()
    {
        successful_open_device();

        successful_initClientCap();

        EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(), drmModeGetResources(mFd))
            .WillOnce(Return(&mResources));

        mDrmModeConnector.encoder_id = 0;
        EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(), drmModeGetConnector(mFd, _))
            .WillRepeatedly(Return(&mDrmModeConnector));
        EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(),
                    drmModeFreeConnector(&mDrmModeConnector))
            .Times(2);

        EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(),
                    drmModeObjectGetProperties(mFd, mDrmModeConnector.connector_id,
                                               DRM_MODE_OBJECT_CONNECTOR))
            .WillOnce(Return(&mDrmModeObjectProperties));
        EXPECT_CALL(
            mDRMDeviceMockHolder.getDRMDeviceMock(),
            drmModeObjectGetProperties(mFd, mDrmModeConnector.connector_id, DRM_MODE_OBJECT_PLANE))
            .WillOnce(Return(&mDrmModeObjectProperties));
        EXPECT_CALL(
            mDRMDeviceMockHolder.getDRMDeviceMock(),
            drmModeObjectGetProperties(mFd, mDrmModeConnector.connector_id, DRM_MODE_OBJECT_CRTC))
            .WillOnce(Return(&mDrmModeObjectProperties));

        EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(),
                    drmModeFreeObjectProperties(&mDrmModeObjectProperties))
            .Times(3);

        EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(), drmModeGetProperty(mFd, _))
            .WillRepeatedly(Return(&mDrmModePropertyRes));
        EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(), drmModeGetEncoder(mFd, _))
            .WillOnce(Return(&mDrmModeEncoder));
        EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(), drmModeGetCrtc(mFd, _))
            .WillOnce(Return(&mDrmModeCrtc));
        EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(), drmModeFreeCrtc(_)).Times(1);
        EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(), drmModeFreeEncoder(_)).Times(1);
        EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(), drmModeGetPlaneResources(mFd))
            .WillOnce(Return(&mDrmModePlaneRes));
        EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(), drmModeGetPlane(mFd, _))
            .WillOnce(Return(&mDrmModePlane));
        EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(), drmModeFreePlane(_)).Times(1);
        EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(), drmModeFreePlaneResources(_)).Times(1);

        // allocateBuffers
        successful_allocateBuffers();

        // setup connector
        EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(), drmModeAtomicAlloc())
            .WillOnce(Return(&mDrmModeAtomicReq));
    }

    int mFd{1};
    int mIonFd{2};

    const size_t DISPLAY_BUFFER_SIZE = 3145728;
    const Resolution16_t DUMMY_DISPLAY_RESOLUTION{1024, 768};
    char* mDummyMapped;

    uint32_t mFbs;
    uint32_t mCrtcs;
    uint32_t mConnectors[2];
    uint32_t mEncoders;
    drmModeModeInfo mDrmModeModeInfo{.hdisplay = DUMMY_DISPLAY_RESOLUTION.width,
                                     .vdisplay = DUMMY_DISPLAY_RESOLUTION.height};
    uint32_t mProps;
    uint64_t mProp_values{0};
    uint32_t mFormats;
    uint32_t mBlob_ids;
    struct drm_mode_property_enum mDrm_mode_property_enum {
        .value = mProp_values, .name = "CRTC_ID",
    };
    uint32_t mPlanes = 1;
    drmModeRes mResources{
        .count_fbs = 1,
        .fbs = &mFbs,
        .count_crtcs = 1,
        .crtcs = &mCrtcs,
        .count_connectors = 1,
        .connectors = &mConnectors[0],
        .count_encoders = 1,
        .encoders = &mEncoders,
    };
    drmModeConnector mDrmModeConnector{
        .connector_id = 1,
        .encoder_id = 1,
        .connector_type = 1,
        .connector_type_id = 1,
        .connection = DRM_MODE_CONNECTED,
        .mmWidth = 0,
        .mmHeight = 0,
        .subpixel = DRM_MODE_SUBPIXEL_UNKNOWN,
        .count_modes = 1,
        .modes = &mDrmModeModeInfo,
        .count_props = 1,
        .props = &mProps,
        .prop_values = &mProp_values,
        .count_encoders = 1,
        .encoders = &mEncoders,
    };
    drmModeEncoder mDrmModeEncoder{
        .encoder_id = 1,
        .encoder_type = 1,
        .crtc_id = 1,
        .possible_crtcs = 1,
        .possible_clones = 1,
    };
    drmModePropertyRes mDrmModePropertyRes{
        .prop_id = 1,
        .name = "CRTC_ID",
        .count_values = 1,
        .values = &mProp_values,
        .count_enums = 1,
        .enums = &mDrm_mode_property_enum,
        .count_blobs = 1,
        .blob_ids = &mBlob_ids,
    };
    drmModePlaneRes mDrmModePlaneRes{
        .count_planes = 1,
        .planes = &mPlanes,
    };
    drmModeObjectProperties mDrmModeObjectProperties{
        .count_props = 1,
        .props = &mProps,
        .prop_values = &mProp_values,
    };
    drmModePlane mDrmModePlane{
        .count_formats = 1,
        .formats = &mFormats,
        .plane_id = 1,
        .crtc_id = 1,
        .fb_id = 1,
        .crtc_x = 1,
        .crtc_y = 1,
        .x = 1,
        .y = 1,
        .possible_crtcs = 1,
        .gamma_size = 1,
    };
    drmModeCrtc mDrmModeCrtc{
        .crtc_id = 1,
        .buffer_id = 1,
        .x = 1,
        .y = 1,
        .width = 1,
        .height = 1,
        .mode_valid = 1,
        .mode = mDrmModeModeInfo,
        .gamma_size = 1,
    };
    ion_allocation_data mDisplayIonAllocData{
        .len = DISPLAY_BUFFER_SIZE,
        .heap_id_mask = 15,
        .flags = 0,
        .fd = 10,
    };

    uint32_t mFrameBufferId;

    MockLinuxOSApiHolder mMockLinuxOSApi;
    DRMDeviceMockHolder mDRMDeviceMockHolder;

    drmModeAtomicReq mDrmModeAtomicReq;

    DRMDevice device{EDRM_DEVICE, 0};
};

TEST_F(DRMDeviceTest, drmdevice_init_successful)
{
    // openDevice
    successful_open_device();

    successful_initClientCap();

    // initDisplaySetup
    EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(), drmModeGetResources(mFd))
        .WillOnce(Return(&mResources));

    mDrmModeConnector.encoder_id = 0;
    EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(), drmModeGetConnector(mFd, _))
        .WillRepeatedly(Return(&mDrmModeConnector));

    EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(), drmModeFreeConnector(&mDrmModeConnector))
        .Times(2);

    EXPECT_CALL(
        mDRMDeviceMockHolder.getDRMDeviceMock(),
        drmModeObjectGetProperties(mFd, mDrmModeConnector.connector_id, DRM_MODE_OBJECT_CONNECTOR))
        .WillOnce(Return(&mDrmModeObjectProperties));
    EXPECT_CALL(
        mDRMDeviceMockHolder.getDRMDeviceMock(),
        drmModeObjectGetProperties(mFd, mDrmModeConnector.connector_id, DRM_MODE_OBJECT_PLANE))
        .WillOnce(Return(&mDrmModeObjectProperties));
    EXPECT_CALL(
        mDRMDeviceMockHolder.getDRMDeviceMock(),
        drmModeObjectGetProperties(mFd, mDrmModeConnector.connector_id, DRM_MODE_OBJECT_CRTC))
        .WillOnce(Return(&mDrmModeObjectProperties));

    EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(),
                drmModeFreeObjectProperties(&mDrmModeObjectProperties))
        .Times(3);

    EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(), drmModeGetProperty(mFd, _))
        .WillRepeatedly(Return(&mDrmModePropertyRes));
    EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(), drmModeGetEncoder(mFd, _))
        .WillOnce(Return(&mDrmModeEncoder));
    EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(), drmModeGetCrtc(mFd, _))
        .WillOnce(Return(&mDrmModeCrtc));
    EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(), drmModeFreeCrtc(_)).Times(1);
    EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(), drmModeFreeEncoder(_)).Times(1);

    EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(), drmModeGetPlaneResources(mFd))
        .WillOnce(Return(&mDrmModePlaneRes));
    EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(), drmModeGetPlane(mFd, _))
        .WillOnce(Return(&mDrmModePlane));
    EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(), drmModeFreePlane(_)).Times(1);
    EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(), drmModeFreePlaneResources(_)).Times(1);

    // allocateBuffers
    successful_allocateBuffers();

    // setup connector
    EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(), drmModeAtomicAlloc())
        .WillOnce(Return(&mDrmModeAtomicReq));

    EXPECT_TRUE(device.initDRM(Resolution16_t()));

    free_ion_buffers();
    close_device();
}

TEST_F(DRMDeviceTest, drmdevice_init_failed_to_set_client_cap)
{
    successful_open_device();

    EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(),
                drmSetClientCap(mFd, DRM_CLIENT_CAP_UNIVERSAL_PLANES, 1))
        .WillOnce(Return(-1));
    EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(),
                drmSetClientCap(mFd, DRM_CLIENT_CAP_ATOMIC, 1))
        .WillOnce(Return(-1));

    EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(), drmModeGetResources(mFd))
        .WillOnce(Return(&mResources));
    EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(), drmModeGetConnector(mFd, _))
        .WillRepeatedly(Return(&mDrmModeConnector));
    mDrmModeConnector.encoder_id = 0;
    EXPECT_CALL(
        mDRMDeviceMockHolder.getDRMDeviceMock(),
        drmModeObjectGetProperties(mFd, mDrmModeConnector.connector_id, DRM_MODE_OBJECT_CONNECTOR))
        .WillOnce(Return(&mDrmModeObjectProperties));
    EXPECT_CALL(
        mDRMDeviceMockHolder.getDRMDeviceMock(),
        drmModeObjectGetProperties(mFd, mDrmModeConnector.connector_id, DRM_MODE_OBJECT_PLANE))
        .WillOnce(Return(&mDrmModeObjectProperties));
    EXPECT_CALL(
        mDRMDeviceMockHolder.getDRMDeviceMock(),
        drmModeObjectGetProperties(mFd, mDrmModeConnector.connector_id, DRM_MODE_OBJECT_CRTC))
        .WillOnce(Return(&mDrmModeObjectProperties));
    EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(), drmModeGetProperty(mFd, _))
        .WillRepeatedly(Return(&mDrmModePropertyRes));
    EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(), drmModeGetEncoder(mFd, _))
        .WillOnce(Return(&mDrmModeEncoder));
    EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(), drmModeGetCrtc(mFd, _))
        .WillOnce(Return(&mDrmModeCrtc));
    EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(), drmModeFreeCrtc(_)).Times(1);
    EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(), drmModeFreeEncoder(_)).Times(1);
    EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(), drmModeGetPlaneResources(mFd))
        .WillOnce(Return(&mDrmModePlaneRes));
    EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(), drmModeGetPlane(mFd, _))
        .WillOnce(Return(&mDrmModePlane));
    EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(), drmModeFreePlane(_)).Times(1);
    EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(), drmModeFreePlaneResources(_)).Times(1);

    // allocateBuffers
    successful_allocateBuffers();

    // setup connector
    EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(), drmModeAtomicAlloc())
        .WillOnce(Return(&mDrmModeAtomicReq));

    EXPECT_TRUE(device.initDRM(Resolution16_t()));

    free_ion_buffers();
    close_device();
}

TEST_F(DRMDeviceTest, drmdevice_init_failed_cannot_open_device)
{
    EXPECT_CALL(mMockLinuxOSApi.getMockLinuxOSApi(), open(EDRM_DEVICE, O_RDWR | O_CLOEXEC))
        .WillOnce(Return(-1));
    EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(), drmGetCap(mFd, DRM_CAP_DUMB_BUFFER, _))
        .Times(0);
    EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(),
                drmSetClientCap(mFd, DRM_CLIENT_CAP_UNIVERSAL_PLANES, 1))
        .Times(0);
    EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(),
                drmSetClientCap(mFd, DRM_CLIENT_CAP_ATOMIC, 1))
        .Times(0);
    EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(), drmModeGetResources(mFd)).Times(0);
    EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(), drmModeGetConnector(mFd, _)).Times(0);
    EXPECT_CALL(
        mDRMDeviceMockHolder.getDRMDeviceMock(),
        drmModeObjectGetProperties(mFd, mDrmModeConnector.connector_id, DRM_MODE_OBJECT_CONNECTOR))
        .Times(0);
    EXPECT_CALL(
        mDRMDeviceMockHolder.getDRMDeviceMock(),
        drmModeObjectGetProperties(mFd, mDrmModeConnector.connector_id, DRM_MODE_OBJECT_PLANE))
        .Times(0);
    EXPECT_CALL(
        mDRMDeviceMockHolder.getDRMDeviceMock(),
        drmModeObjectGetProperties(mFd, mDrmModeConnector.connector_id, DRM_MODE_OBJECT_CRTC))
        .Times(0);
    EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(), drmModeGetProperty(mFd, _)).Times(0);
    EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(), drmModeGetEncoder(mFd, _)).Times(0);
    EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(), drmModeGetCrtc(mFd, _)).Times(0);
    EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(), drmModeFreeCrtc(_)).Times(0);
    EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(), drmModeFreeEncoder(_)).Times(0);
    EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(), drmModeGetPlaneResources(mFd)).Times(0);
    EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(), drmModeGetPlane(mFd, _)).Times(0);
    EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(), drmModeFreePlane(_)).Times(0);
    EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(), drmModeFreePlaneResources(_)).Times(0);

    EXPECT_FALSE(device.initDRM(Resolution16_t()));

    free_ion_buffers();
}

TEST_F(DRMDeviceTest, drmdevice_init_failed_cannot_open_dumb_buffer)
{
    EXPECT_CALL(mMockLinuxOSApi.getMockLinuxOSApi(), open(EDRM_DEVICE, O_RDWR | O_CLOEXEC))
        .WillOnce(Return(mFd));
    EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(), drmGetCap(mFd, DRM_CAP_DUMB_BUFFER, _))
        .WillOnce(DoAll(SetArgPointee<2>(0), Return(0)));

    EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(),
                drmSetClientCap(mFd, DRM_CLIENT_CAP_UNIVERSAL_PLANES, 1))
        .Times(0);
    EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(),
                drmSetClientCap(mFd, DRM_CLIENT_CAP_ATOMIC, 1))
        .Times(0);
    EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(), drmModeGetResources(mFd)).Times(0);
    EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(), drmModeGetConnector(mFd, _)).Times(0);
    EXPECT_CALL(
        mDRMDeviceMockHolder.getDRMDeviceMock(),
        drmModeObjectGetProperties(mFd, mDrmModeConnector.connector_id, DRM_MODE_OBJECT_CONNECTOR))
        .Times(0);
    EXPECT_CALL(
        mDRMDeviceMockHolder.getDRMDeviceMock(),
        drmModeObjectGetProperties(mFd, mDrmModeConnector.connector_id, DRM_MODE_OBJECT_PLANE))
        .Times(0);
    EXPECT_CALL(
        mDRMDeviceMockHolder.getDRMDeviceMock(),
        drmModeObjectGetProperties(mFd, mDrmModeConnector.connector_id, DRM_MODE_OBJECT_CRTC))
        .Times(0);
    EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(), drmModeGetProperty(mFd, _)).Times(0);
    EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(), drmModeGetEncoder(mFd, _)).Times(0);
    EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(), drmModeGetCrtc(mFd, _)).Times(0);
    EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(), drmModeFreeCrtc(_)).Times(0);
    EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(), drmModeFreeEncoder(_)).Times(0);
    EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(), drmModeGetPlaneResources(mFd)).Times(0);
    EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(), drmModeGetPlane(mFd, _)).Times(0);
    EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(), drmModeFreePlane(_)).Times(0);
    EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(), drmModeFreePlaneResources(_)).Times(0);

    EXPECT_FALSE(device.initDRM(Resolution16_t()));

    close_device();
}

TEST_F(DRMDeviceTest, drmdevice_init_failed_to_get_resources)
{
    successful_open_device();

    EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(),
                drmSetClientCap(mFd, DRM_CLIENT_CAP_UNIVERSAL_PLANES, 1))
        .WillOnce(Return(0));
    EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(),
                drmSetClientCap(mFd, DRM_CLIENT_CAP_ATOMIC, 1))
        .WillOnce(Return(0));
    EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(), drmModeGetResources(mFd))
        .WillOnce(Return(nullptr));
    EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(), drmModeGetConnector(mFd, _)).Times(0);
    EXPECT_CALL(
        mDRMDeviceMockHolder.getDRMDeviceMock(),
        drmModeObjectGetProperties(mFd, mDrmModeConnector.connector_id, DRM_MODE_OBJECT_CONNECTOR))
        .Times(0);
    EXPECT_CALL(
        mDRMDeviceMockHolder.getDRMDeviceMock(),
        drmModeObjectGetProperties(mFd, mDrmModeConnector.connector_id, DRM_MODE_OBJECT_PLANE))
        .Times(0);
    EXPECT_CALL(
        mDRMDeviceMockHolder.getDRMDeviceMock(),
        drmModeObjectGetProperties(mFd, mDrmModeConnector.connector_id, DRM_MODE_OBJECT_CRTC))
        .Times(0);
    EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(), drmModeGetProperty(mFd, _)).Times(0);
    EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(), drmModeGetEncoder(mFd, _)).Times(0);
    EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(), drmModeGetCrtc(mFd, _)).Times(0);
    EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(), drmModeFreeCrtc(_)).Times(0);
    EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(), drmModeFreeEncoder(_)).Times(0);
    EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(), drmModeGetPlaneResources(mFd)).Times(0);
    EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(), drmModeGetPlane(mFd, _)).Times(0);
    EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(), drmModeFreePlane(_)).Times(0);
    EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(), drmModeFreePlaneResources(_)).Times(0);

    EXPECT_FALSE(device.initDRM(Resolution16_t()));

    free_ion_buffers();
    close_device();
}

TEST_F(DRMDeviceTest, drmdevice_init_failed_to_get_connector)
{
    successful_open_device();

    successful_initClientCap();

    EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(), drmModeGetResources(mFd))
        .WillOnce(Return(&mResources));
    EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(), drmModeGetConnector(mFd, _))
        .WillOnce(Return(nullptr));
    EXPECT_CALL(
        mDRMDeviceMockHolder.getDRMDeviceMock(),
        drmModeObjectGetProperties(mFd, mDrmModeConnector.connector_id, DRM_MODE_OBJECT_CONNECTOR))
        .Times(0);
    EXPECT_CALL(
        mDRMDeviceMockHolder.getDRMDeviceMock(),
        drmModeObjectGetProperties(mFd, mDrmModeConnector.connector_id, DRM_MODE_OBJECT_PLANE))
        .Times(0);
    EXPECT_CALL(
        mDRMDeviceMockHolder.getDRMDeviceMock(),
        drmModeObjectGetProperties(mFd, mDrmModeConnector.connector_id, DRM_MODE_OBJECT_CRTC))
        .Times(0);
    EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(), drmModeGetProperty(mFd, _)).Times(0);
    EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(), drmModeGetEncoder(mFd, _)).Times(0);
    EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(), drmModeGetCrtc(mFd, _)).Times(0);
    EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(), drmModeFreeCrtc(_)).Times(0);
    EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(), drmModeFreeEncoder(_)).Times(0);
    EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(), drmModeGetPlaneResources(mFd)).Times(0);
    EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(), drmModeGetPlane(mFd, _)).Times(0);
    EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(), drmModeFreePlane(_)).Times(0);
    EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(), drmModeFreePlaneResources(_)).Times(0);

    EXPECT_FALSE(device.initDRM(Resolution16_t()));

    free_ion_buffers();
    close_device();
}

TEST_F(DRMDeviceTest, drmdevice_init_failed_to_get_crtc_cannot_get_connector)
{
    successful_open_device();

    successful_initClientCap();

    EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(), drmModeGetResources(mFd))
        .WillOnce(Return(&mResources));
    EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(), drmModeGetConnector(mFd, _))
        .WillOnce(Return(&mDrmModeConnector))
        .WillOnce(Return(nullptr));
    EXPECT_CALL(
        mDRMDeviceMockHolder.getDRMDeviceMock(),
        drmModeObjectGetProperties(mFd, mDrmModeConnector.connector_id, DRM_MODE_OBJECT_CONNECTOR))
        .WillOnce(Return(&mDrmModeObjectProperties));
    EXPECT_CALL(
        mDRMDeviceMockHolder.getDRMDeviceMock(),
        drmModeObjectGetProperties(mFd, mDrmModeConnector.connector_id, DRM_MODE_OBJECT_PLANE))
        .Times(0);
    EXPECT_CALL(
        mDRMDeviceMockHolder.getDRMDeviceMock(),
        drmModeObjectGetProperties(mFd, mDrmModeConnector.connector_id, DRM_MODE_OBJECT_CRTC))
        .Times(0);
    EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(), drmModeGetProperty(mFd, _))
        .WillRepeatedly(Return(&mDrmModePropertyRes));
    EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(), drmModeGetEncoder(mFd, _)).Times(0);
    EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(), drmModeGetCrtc(mFd, _)).Times(0);
    EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(), drmModeFreeCrtc(_)).Times(0);
    EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(), drmModeFreeEncoder(_)).Times(0);
    EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(), drmModeGetPlaneResources(mFd)).Times(0);
    EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(), drmModeGetPlane(mFd, _)).Times(0);
    EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(), drmModeFreePlane(_)).Times(0);
    EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(), drmModeFreePlaneResources(_)).Times(0);

    EXPECT_FALSE(device.initDRM(Resolution16_t()));

    free_ion_buffers();
    close_device();
}

TEST_F(DRMDeviceTest, drmdevice_init_failed_to_get_crtc_cannot_get_properties)
{
    successful_open_device();

    successful_initClientCap();

    EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(), drmModeGetResources(mFd))
        .WillOnce(Return(&mResources));
    EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(), drmModeGetConnector(mFd, _))
        .WillRepeatedly(Return(&mDrmModeConnector));
    EXPECT_CALL(
        mDRMDeviceMockHolder.getDRMDeviceMock(),
        drmModeObjectGetProperties(mFd, mDrmModeConnector.connector_id, DRM_MODE_OBJECT_CONNECTOR))
        .WillOnce(Return(&mDrmModeObjectProperties));

    EXPECT_CALL(
        mDRMDeviceMockHolder.getDRMDeviceMock(),
        drmModeObjectGetProperties(mFd, mDrmModeConnector.connector_id, DRM_MODE_OBJECT_PLANE))
        .Times(0);

    EXPECT_CALL(
        mDRMDeviceMockHolder.getDRMDeviceMock(),
        drmModeObjectGetProperties(mFd, mDrmModeConnector.connector_id, DRM_MODE_OBJECT_CRTC))
        .WillOnce(Return(nullptr));

    EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(), drmModeGetProperty(mFd, _))
        .WillRepeatedly(Return(&mDrmModePropertyRes));

    EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(), drmModeGetEncoder(mFd, _))
        .WillOnce(Return(&mDrmModeEncoder));

    EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(), drmModeGetCrtc(mFd, _))
        .WillOnce(Return(&mDrmModeCrtc));

    EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(), drmModeFreeConnector(&mDrmModeConnector))
        .Times(2);
    EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(), drmModeFreeEncoder(&mDrmModeEncoder));
    EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(), drmModeFreeCrtc(&mDrmModeCrtc));
    EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(), drmModeFreeProperty(&mDrmModePropertyRes));

    EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(), drmModeGetPlaneResources(mFd)).Times(0);
    EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(), drmModeGetPlane(mFd, _)).Times(0);
    EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(), drmModeFreePlane(_)).Times(0);
    EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(), drmModeFreePlaneResources(_)).Times(0);

    EXPECT_FALSE(device.initDRM(Resolution16_t()));

    free_ion_buffers();
    close_device();
}

TEST_F(DRMDeviceTest, drmdevice_init_failed_to_get_plane_resources)
{
    successful_open_device();

    successful_initClientCap();

    EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(), drmModeGetResources(mFd))
        .WillOnce(Return(&mResources));
    EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(), drmModeGetConnector(mFd, _))
        .WillRepeatedly(Return(&mDrmModeConnector));
    mDrmModeConnector.encoder_id = 0;
    EXPECT_CALL(
        mDRMDeviceMockHolder.getDRMDeviceMock(),
        drmModeObjectGetProperties(mFd, mDrmModeConnector.connector_id, DRM_MODE_OBJECT_CONNECTOR))
        .WillOnce(Return(&mDrmModeObjectProperties));
    EXPECT_CALL(
        mDRMDeviceMockHolder.getDRMDeviceMock(),
        drmModeObjectGetProperties(mFd, mDrmModeConnector.connector_id, DRM_MODE_OBJECT_PLANE))
        .Times(0);
    EXPECT_CALL(
        mDRMDeviceMockHolder.getDRMDeviceMock(),
        drmModeObjectGetProperties(mFd, mDrmModeConnector.connector_id, DRM_MODE_OBJECT_CRTC))
        .WillOnce(Return(&mDrmModeObjectProperties));
    EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(), drmModeGetProperty(mFd, _))
        .WillRepeatedly(Return(&mDrmModePropertyRes));
    EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(), drmModeGetEncoder(mFd, _))
        .WillOnce(Return(&mDrmModeEncoder));
    EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(), drmModeGetCrtc(mFd, _))
        .WillOnce(Return(&mDrmModeCrtc));
    EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(), drmModeFreeCrtc(_)).Times(1);
    EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(), drmModeFreeEncoder(_)).Times(1);
    EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(), drmModeGetPlaneResources(mFd))
        .WillOnce(Return(nullptr));
    EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(), drmModeGetPlane(mFd, _)).Times(0);
    EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(), drmModeFreePlane(_)).Times(0);
    EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(), drmModeFreePlaneResources(_)).Times(0);

    EXPECT_FALSE(device.initDRM(Resolution16_t()));

    free_ion_buffers();
    close_device();
}

TEST_F(DRMDeviceTest, drmdevice_freeDevice_without_init)
{
    EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(), drmModeAtomicFree(_)).Times(0);
    EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(), drmModeFreeResources(_)).Times(0);
    EXPECT_CALL(mMockLinuxOSApi.getMockLinuxOSApi(), close(-1)).WillRepeatedly(Return(-1));

    EXPECT_TRUE(device.freeDevice());
}

TEST_F(DRMDeviceTest, drmdevice_freeDevice_with_init)
{
    successful_init_expectations();
    EXPECT_TRUE(device.initDRM(Resolution16_t()));

    EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(), drmModeAtomicFree(&mDrmModeAtomicReq));
    EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(), drmModeFreeResources(_)).Times(1);

    free_ion_buffers();

    EXPECT_CALL(mMockLinuxOSApi.getMockLinuxOSApi(), close(mFd)).WillOnce(Return(0));

    EXPECT_TRUE(device.freeDevice());
}

TEST_F(DRMDeviceTest, drmdevice_init_connector_not_connected_continue)
{
    ::testing::InSequence seq;

    successful_open_device();

    EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(),
                drmSetClientCap(mFd, DRM_CLIENT_CAP_UNIVERSAL_PLANES, 1))
        .WillOnce(Return(-1));
    EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(),
                drmSetClientCap(mFd, DRM_CLIENT_CAP_ATOMIC, 1))
        .WillOnce(Return(-1));

    mResources.count_connectors = 2;

    EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(), drmModeGetResources(mFd))
        .WillOnce(Return(&mResources));

    drmModeConnector drmModeConnectorDisconnected = mDrmModeConnector;
    drmModeConnectorDisconnected.connection = DRM_MODE_DISCONNECTED;

    EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(), drmModeGetConnector(mFd, mConnectors[0]))
        .WillOnce(Return(&drmModeConnectorDisconnected));

    EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(),
                drmModeFreeConnector(&drmModeConnectorDisconnected));

    mDrmModeConnector.connection = DRM_MODE_CONNECTED;
    mDrmModeConnector.connector_id = mConnectors[1];

    EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(), drmModeGetConnector(mFd, mConnectors[1]))
        .WillOnce(Return(&mDrmModeConnector));

    EXPECT_CALL(
        mDRMDeviceMockHolder.getDRMDeviceMock(),
        drmModeObjectGetProperties(mFd, mDrmModeConnector.connector_id, DRM_MODE_OBJECT_CONNECTOR))
        .WillOnce(Return(&mDrmModeObjectProperties));

    EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(), drmModeGetProperty(mFd, _))
        .WillOnce(Return(nullptr));

    EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(), drmModeFreeConnector(&mDrmModeConnector));

    EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(),
                drmModeFreeObjectProperties(&mDrmModeObjectProperties));

    EXPECT_FALSE(device.initDRM(Resolution16_t()));

    free_ion_buffers();
    close_device();
}

TEST_F(DRMDeviceTest, drmdevice_init_connector_no_properties)
{
    ::testing::InSequence seq;

    successful_open_device();

    EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(),
                drmSetClientCap(mFd, DRM_CLIENT_CAP_UNIVERSAL_PLANES, 1))
        .WillOnce(Return(-1));
    EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(),
                drmSetClientCap(mFd, DRM_CLIENT_CAP_ATOMIC, 1))
        .WillOnce(Return(-1));

    EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(), drmModeGetResources(mFd))
        .WillOnce(Return(&mResources));

    EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(), drmModeGetConnector(mFd, _))
        .WillOnce(Return(&mDrmModeConnector));

    EXPECT_CALL(
        mDRMDeviceMockHolder.getDRMDeviceMock(),
        drmModeObjectGetProperties(mFd, mDrmModeConnector.connector_id, DRM_MODE_OBJECT_CONNECTOR))
        .WillOnce(Return(nullptr));

    EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(), drmModeGetProperty(mFd, _)).Times(0);

    EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(),
                drmModeFreeObjectProperties(&mDrmModeObjectProperties))
        .Times(0);

    EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(), drmModeFreeConnector(&mDrmModeConnector));

    EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(), drmModeFreeResources(&mResources))
        .Times(1);

    EXPECT_FALSE(device.initDRM(Resolution16_t()));

    free_ion_buffers();
    close_device();
}

TEST_F(DRMDeviceTest, drmdevice_init_connector_no_modes)
{
    ::testing::InSequence seq;

    successful_open_device();

    EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(),
                drmSetClientCap(mFd, DRM_CLIENT_CAP_UNIVERSAL_PLANES, 1))
        .WillOnce(Return(-1));
    EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(),
                drmSetClientCap(mFd, DRM_CLIENT_CAP_ATOMIC, 1))
        .WillOnce(Return(-1));

    EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(), drmModeGetResources(mFd))
        .WillOnce(Return(&mResources));

    mDrmModeConnector.modes = nullptr;

    EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(), drmModeGetConnector(mFd, _))
        .WillOnce(Return(&mDrmModeConnector));

    EXPECT_CALL(
        mDRMDeviceMockHolder.getDRMDeviceMock(),
        drmModeObjectGetProperties(mFd, mDrmModeConnector.connector_id, DRM_MODE_OBJECT_CONNECTOR))
        .Times(0);

    EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(), drmModeGetProperty(mFd, _)).Times(0);

    EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(),
                drmModeFreeObjectProperties(&mDrmModeObjectProperties))
        .Times(0);

    EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(), drmModeFreeConnector(&mDrmModeConnector));

    EXPECT_FALSE(device.initDRM(Resolution16_t()));

    free_ion_buffers();
    close_device();
}

}  // namespace earlycamera
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
