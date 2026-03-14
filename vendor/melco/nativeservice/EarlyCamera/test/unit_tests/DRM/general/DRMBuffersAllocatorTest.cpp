/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <drm_fourcc.h>
#include <fcntl.h>
#include <gtest/gtest.h>
#include <sys/mman.h>

#include "DRM/DRMConstants.h"
#include "DRM/DRMDeviceMockHolder.h"
#include "DRM/general/DRMBuffersAllocator.h"
#include "DRM/general/IonBufferDRMObject.h"
#include "DRM/general/MockVideoBuffersHolder.h"
#include "LinuxOSApi/MockLinuxOSApiHolder.h"
#include "linux/ion.h"
#include "linux/msm_ion.h"

using ::testing::_;
using ::testing::DoAll;
using ::testing::Return;
using ::testing::ReturnNew;
using ::testing::SetArgPointee;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlycamera {

const uint32_t DISPLAY_WIDTH{360};
const uint32_t DISPLAY_HEIGHT{280};
const uint32_t DISPLAY_COLOR_FORMAT{DRM_FORMAT_ABGR8888};
const uint32_t DUMMY_BUFFER_ID{1};
const int DUMMY_BPP{3};
const int DUMMY_FILEDESCRIPTOR{1};
const size_t DUMMY_ALLOCATEDSIZE{405504};

class DRMBuffersAllocatorTest : public ::testing::Test {
protected:
    std::shared_ptr<MockVideoBuffersHolder<IonBufferDRMObject>> mMockVideoBuffersHolder{
        std::make_shared<MockVideoBuffersHolder<IonBufferDRMObject>>()};
    MockLinuxOSApiHolder mMockLinuxOSApi;
    DRMDeviceMockHolder mDRMDeviceMockHolder;

    const uint32_t mFrameBufferId{DUMMY_BUFFER_ID};
    const Resolution16_t mResolution{DISPLAY_WIDTH, DISPLAY_HEIGHT};
    const int mBytesPerPixel{DUMMY_BPP};
    const DRMColorFormatInfo mColorFormat{DISPLAY_COLOR_FORMAT};
    const int mFd{DUMMY_FILEDESCRIPTOR};
    const size_t mAllocSize{DUMMY_ALLOCATEDSIZE};

    struct ion_allocation_data mIonAllocData {
        .len = mAllocSize, .heap_id_mask = ION_HEAP(ION_SYSTEM_HEAP_ID), .flags = 0, .fd = 1,
    };
    int mFakeMmapPtr;

    DRMBuffersAllocator mDRMBuffersAllocator{mMockVideoBuffersHolder};
    DRMBuffersAllocator mDRMBuffersAllocatorNullBuffers{nullptr};
};

TEST_F(DRMBuffersAllocatorTest, setDeviceData_successful)
{
    EXPECT_TRUE(mDRMBuffersAllocator.setDeviceData(mFd));
}

TEST_F(DRMBuffersAllocatorTest, setDeviceData_set_twice)
{
    EXPECT_TRUE(mDRMBuffersAllocator.setDeviceData(mFd));
    EXPECT_FALSE(mDRMBuffersAllocator.setDeviceData(mFd));
}

TEST_F(DRMBuffersAllocatorTest, allocateBuffers_successful)
{
    EXPECT_CALL(mMockLinuxOSApi.getMockLinuxOSApi(), open(ION_NODE, O_RDWR | O_DSYNC))
        .WillOnce(Return(mFd));
    EXPECT_CALL(mMockLinuxOSApi.getMockLinuxOSApi(), ioctl(mFd, ION_IOC_ALLOC, _))
        .WillOnce(DoAll(SetArgPointee<2>(mIonAllocData), Return(0)));
    EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(),
                drmIoctl(mFd, DRM_IOCTL_PRIME_FD_TO_HANDLE, _))
        .WillOnce(Return(0));
    EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(),
                drmModeAddFB2(mFd, mResolution.width, mResolution.height, _, _, _, _, _, _))
        .WillOnce(Return(0));
    EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(),
                drm_mmap(0, mAllocSize, PROT_READ | PROT_WRITE, MAP_SHARED, 1, 0));
    EXPECT_CALL(*mMockVideoBuffersHolder, addBufferObject(_));
    EXPECT_CALL(mMockLinuxOSApi.getMockLinuxOSApi(), close(mFd));

    EXPECT_TRUE(mDRMBuffersAllocator.setDeviceData(mFd));
    EXPECT_TRUE(mDRMBuffersAllocator.allocateBuffers(mColorFormat, mResolution, 1));
}

TEST_F(DRMBuffersAllocatorTest, allocateBuffers_failed_too_many_buffers)
{
    EXPECT_CALL(mMockLinuxOSApi.getMockLinuxOSApi(), open(ION_NODE, O_RDWR | O_DSYNC)).Times(0);
    EXPECT_CALL(mMockLinuxOSApi.getMockLinuxOSApi(), ioctl(mFd, ION_IOC_ALLOC, _)).Times(0);
    EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(),
                drmIoctl(mFd, DRM_IOCTL_PRIME_FD_TO_HANDLE, _))
        .Times(0);
    EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(),
                drmModeAddFB2(mFd, mResolution.width, mResolution.height, _, _, _, _, _, _))
        .Times(0);
    EXPECT_CALL(mMockLinuxOSApi.getMockLinuxOSApi(),
                mmap(0, mAllocSize, PROT_READ | PROT_WRITE, MAP_SHARED, 1, 0))
        .Times(0);
    EXPECT_CALL(*mMockVideoBuffersHolder, addBufferObject(_)).Times(0);
    EXPECT_CALL(*mMockVideoBuffersHolder, getBuffers());
    EXPECT_CALL(*mMockVideoBuffersHolder, clearBufferObjects());

    EXPECT_TRUE(mDRMBuffersAllocator.setDeviceData(mFd));
    EXPECT_FALSE(mDRMBuffersAllocator.allocateBuffers(mColorFormat, mResolution,
                                                      ION_MAX_ALLOWED_VIDEO_BUFFERS + 1));
}

TEST_F(DRMBuffersAllocatorTest, allocateBuffers_failed_invalid_buffersHolder)
{
    EXPECT_CALL(mMockLinuxOSApi.getMockLinuxOSApi(), open(ION_NODE, O_RDWR | O_DSYNC)).Times(0);
    EXPECT_CALL(mMockLinuxOSApi.getMockLinuxOSApi(), ioctl(mFd, ION_IOC_ALLOC, _)).Times(0);
    EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(),
                drmIoctl(mFd, DRM_IOCTL_PRIME_FD_TO_HANDLE, _))
        .Times(0);
    EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(),
                drmModeAddFB2(mFd, mResolution.width, mResolution.height, _, _, _, _, _, _))
        .Times(0);
    EXPECT_CALL(mMockLinuxOSApi.getMockLinuxOSApi(),
                mmap(0, mAllocSize, PROT_READ | PROT_WRITE, MAP_SHARED, 1, 0))
        .Times(0);

    EXPECT_TRUE(mDRMBuffersAllocatorNullBuffers.setDeviceData(mFd));
    EXPECT_FALSE(mDRMBuffersAllocatorNullBuffers.allocateBuffers(mColorFormat, mResolution, 1));
}

TEST_F(DRMBuffersAllocatorTest, allocateBuffers_failed_no_device_file_descriptor_set)
{
    EXPECT_CALL(mMockLinuxOSApi.getMockLinuxOSApi(), open(ION_NODE, O_RDWR | O_DSYNC)).Times(0);
    EXPECT_CALL(mMockLinuxOSApi.getMockLinuxOSApi(), ioctl(mFd, ION_IOC_ALLOC, _)).Times(0);
    EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(),
                drmIoctl(mFd, DRM_IOCTL_PRIME_FD_TO_HANDLE, _))
        .Times(0);
    EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(),
                drmModeAddFB2(mFd, mResolution.width, mResolution.height, _, _, _, _, _, _))
        .Times(0);
    EXPECT_CALL(mMockLinuxOSApi.getMockLinuxOSApi(),
                mmap(0, mAllocSize, PROT_READ | PROT_WRITE, MAP_SHARED, 1, 0))
        .Times(0);
    EXPECT_CALL(*mMockVideoBuffersHolder, addBufferObject(_)).Times(0);
    EXPECT_CALL(*mMockVideoBuffersHolder, getBuffers());
    EXPECT_CALL(*mMockVideoBuffersHolder, clearBufferObjects());

    EXPECT_FALSE(mDRMBuffersAllocator.allocateBuffers(mColorFormat, mResolution, 1));
}

TEST_F(DRMBuffersAllocatorTest, allocateBuffers_failed_cannot_open_ion_device)
{
    EXPECT_CALL(mMockLinuxOSApi.getMockLinuxOSApi(), open(ION_NODE, O_RDWR | O_DSYNC))
        .WillOnce(Return(-1));
    EXPECT_CALL(mMockLinuxOSApi.getMockLinuxOSApi(), ioctl(mFd, ION_IOC_ALLOC, _)).Times(0);
    EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(),
                drmIoctl(mFd, DRM_IOCTL_PRIME_FD_TO_HANDLE, _))
        .Times(0);
    EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(),
                drmModeAddFB2(mFd, mResolution.width, mResolution.height, _, _, _, _, _, _))
        .Times(0);
    EXPECT_CALL(mMockLinuxOSApi.getMockLinuxOSApi(),
                mmap(0, mAllocSize, PROT_READ | PROT_WRITE, MAP_SHARED, 1, 0))
        .Times(0);
    EXPECT_CALL(*mMockVideoBuffersHolder, addBufferObject(_)).Times(0);
    EXPECT_CALL(*mMockVideoBuffersHolder, getBuffers());
    EXPECT_CALL(*mMockVideoBuffersHolder, clearBufferObjects());

    EXPECT_TRUE(mDRMBuffersAllocator.setDeviceData(mFd));
    EXPECT_FALSE(mDRMBuffersAllocator.allocateBuffers(mColorFormat, mResolution, 1));
}

TEST_F(DRMBuffersAllocatorTest, allocateBuffers_failed_cannot_allocate_buffer)
{
    EXPECT_CALL(mMockLinuxOSApi.getMockLinuxOSApi(), open(ION_NODE, O_RDWR | O_DSYNC))
        .WillOnce(Return(mFd));
    EXPECT_CALL(mMockLinuxOSApi.getMockLinuxOSApi(), ioctl(mFd, ION_IOC_ALLOC, _))
        .WillOnce(Return(-1));
    EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(),
                drmIoctl(mFd, DRM_IOCTL_PRIME_FD_TO_HANDLE, _))
        .Times(0);
    EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(),
                drmModeAddFB2(mFd, mResolution.width, mResolution.height, _, _, _, _, _, _))
        .Times(0);
    EXPECT_CALL(mMockLinuxOSApi.getMockLinuxOSApi(),
                mmap(0, mAllocSize, PROT_READ | PROT_WRITE, MAP_SHARED, 1, 0))
        .Times(0);
    EXPECT_CALL(*mMockVideoBuffersHolder, addBufferObject(_)).Times(0);
    EXPECT_CALL(*mMockVideoBuffersHolder, getBuffers());
    EXPECT_CALL(*mMockVideoBuffersHolder, clearBufferObjects());
    EXPECT_CALL(mMockLinuxOSApi.getMockLinuxOSApi(), close(mFd));

    EXPECT_TRUE(mDRMBuffersAllocator.setDeviceData(mFd));
    EXPECT_FALSE(mDRMBuffersAllocator.allocateBuffers(mColorFormat, mResolution, 1));
}

TEST_F(DRMBuffersAllocatorTest, allocateBuffers_failed_to_get_prime_handle)
{
    EXPECT_CALL(mMockLinuxOSApi.getMockLinuxOSApi(), open(ION_NODE, O_RDWR | O_DSYNC))
        .WillOnce(Return(mFd));
    EXPECT_CALL(mMockLinuxOSApi.getMockLinuxOSApi(), ioctl(mFd, ION_IOC_ALLOC, _))
        .WillOnce(DoAll(SetArgPointee<2>(mIonAllocData), Return(0)));
    EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(),
                drmIoctl(mFd, DRM_IOCTL_PRIME_FD_TO_HANDLE, _))
        .WillOnce(Return(-1));
    EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(),
                drmModeAddFB2(mFd, mResolution.width, mResolution.height, _, _, _, _, _, _))
        .Times(0);
    EXPECT_CALL(mMockLinuxOSApi.getMockLinuxOSApi(),
                mmap(0, mAllocSize, PROT_READ | PROT_WRITE, MAP_SHARED, 1, 0))
        .Times(0);
    EXPECT_CALL(*mMockVideoBuffersHolder, addBufferObject(_)).Times(0);
    EXPECT_CALL(*mMockVideoBuffersHolder, getBuffers());
    EXPECT_CALL(*mMockVideoBuffersHolder, clearBufferObjects());
    EXPECT_CALL(mMockLinuxOSApi.getMockLinuxOSApi(), close(mFd));

    EXPECT_TRUE(mDRMBuffersAllocator.setDeviceData(mFd));
    EXPECT_FALSE(mDRMBuffersAllocator.allocateBuffers(mColorFormat, mResolution, 1));
}

TEST_F(DRMBuffersAllocatorTest, allocateBuffers_failed_to_map)
{
    EXPECT_CALL(mMockLinuxOSApi.getMockLinuxOSApi(), open(ION_NODE, O_RDWR | O_DSYNC))
        .WillOnce(Return(mFd));
    EXPECT_CALL(mMockLinuxOSApi.getMockLinuxOSApi(), ioctl(mFd, ION_IOC_ALLOC, _))
        .WillOnce(DoAll(SetArgPointee<2>(mIonAllocData), Return(0)));
    EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(),
                drmIoctl(mFd, DRM_IOCTL_PRIME_FD_TO_HANDLE, _))
        .WillOnce(Return(0));
    EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(),
                drmModeAddFB2(mFd, mResolution.width, mResolution.height, _, _, _, _, _, _))
        .Times(0);
    EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(),
                drm_mmap(0, mAllocSize, PROT_READ | PROT_WRITE, MAP_SHARED, 1, 0))
        .WillOnce(Return(MAP_FAILED));
    EXPECT_CALL(*mMockVideoBuffersHolder, addBufferObject(_)).Times(0);
    EXPECT_CALL(*mMockVideoBuffersHolder, getBuffers());
    EXPECT_CALL(*mMockVideoBuffersHolder, clearBufferObjects());
    EXPECT_CALL(mMockLinuxOSApi.getMockLinuxOSApi(), close(mFd));

    EXPECT_TRUE(mDRMBuffersAllocator.setDeviceData(mFd));
    EXPECT_FALSE(mDRMBuffersAllocator.allocateBuffers(mColorFormat, mResolution, 1));
}

TEST_F(DRMBuffersAllocatorTest, allocateBuffers_failed_to_allocate_frame_buffer)
{
    EXPECT_CALL(mMockLinuxOSApi.getMockLinuxOSApi(), open(ION_NODE, O_RDWR | O_DSYNC))
        .WillOnce(Return(mFd));
    EXPECT_CALL(mMockLinuxOSApi.getMockLinuxOSApi(), ioctl(mFd, ION_IOC_ALLOC, _))
        .WillOnce(DoAll(SetArgPointee<2>(mIonAllocData), Return(0)));
    EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(),
                drmIoctl(mFd, DRM_IOCTL_PRIME_FD_TO_HANDLE, _))
        .WillOnce(Return(0));
    EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(),
                drmModeAddFB2(mFd, mResolution.width, mResolution.height, _, _, _, _, _, _))
        .WillOnce(Return(-1));
    EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(),
                drm_mmap(0, mAllocSize, PROT_READ | PROT_WRITE, MAP_SHARED, 1, 0));
    EXPECT_CALL(*mMockVideoBuffersHolder, addBufferObject(_)).Times(0);
    EXPECT_CALL(*mMockVideoBuffersHolder, getBuffers());
    EXPECT_CALL(*mMockVideoBuffersHolder, clearBufferObjects());
    EXPECT_CALL(mMockLinuxOSApi.getMockLinuxOSApi(), close(mFd));

    EXPECT_TRUE(mDRMBuffersAllocator.setDeviceData(mFd));
    EXPECT_FALSE(mDRMBuffersAllocator.allocateBuffers(mColorFormat, mResolution, 1));
}

TEST_F(DRMBuffersAllocatorTest, freeBuffers_successful)
{
    EXPECT_CALL(*mMockVideoBuffersHolder, getBuffers())
        .WillOnce(Return(std::vector<IonBufferDRMObject>{IonBufferDRMObject(
            0, mFd, &mFakeMmapPtr, mColorFormat.copy(), mResolution, 0, mFrameBufferId)}));
    EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(), drmModeRmFB(mFd, mFrameBufferId));
    EXPECT_CALL(mMockLinuxOSApi.getMockLinuxOSApi(), munmap(&mFakeMmapPtr, mAllocSize));
    EXPECT_CALL(mMockLinuxOSApi.getMockLinuxOSApi(), close(mFd));
    EXPECT_CALL(*mMockVideoBuffersHolder, clearBufferObjects());

    EXPECT_TRUE(mDRMBuffersAllocator.setDeviceData(mFd));
    EXPECT_TRUE(mDRMBuffersAllocator.freeBuffers());
}

TEST_F(DRMBuffersAllocatorTest, freeBuffers_not_initialized)
{
    EXPECT_CALL(*mMockVideoBuffersHolder, getBuffers())
        .WillOnce(Return(std::vector<IonBufferDRMObject>{IonBufferDRMObject(
            0, mFd, &mFakeMmapPtr, mColorFormat.copy(), mResolution, 0, mFrameBufferId)}));
    EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(), drmModeRmFB(mFd, mFrameBufferId)).Times(0);
    EXPECT_CALL(mMockLinuxOSApi.getMockLinuxOSApi(), munmap(&mFakeMmapPtr, mAllocSize));
    EXPECT_CALL(mMockLinuxOSApi.getMockLinuxOSApi(), close(mFd));
    EXPECT_CALL(*mMockVideoBuffersHolder, clearBufferObjects());

    EXPECT_TRUE(mDRMBuffersAllocator.freeBuffers());
}

TEST_F(DRMBuffersAllocatorTest, freeBuffers_not_mapped)
{
    EXPECT_CALL(*mMockVideoBuffersHolder, getBuffers())
        .WillOnce(Return(std::vector<IonBufferDRMObject>{IonBufferDRMObject(
            0, mFd, nullptr, mColorFormat.copy(), mResolution, 0, mFrameBufferId)}));
    EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(), drmModeRmFB(mFd, mFrameBufferId));
    EXPECT_CALL(mMockLinuxOSApi.getMockLinuxOSApi(), munmap(_, _)).Times(0);
    EXPECT_CALL(mMockLinuxOSApi.getMockLinuxOSApi(), close(mFd));
    EXPECT_CALL(*mMockVideoBuffersHolder, clearBufferObjects());

    EXPECT_TRUE(mDRMBuffersAllocator.setDeviceData(mFd));
    EXPECT_TRUE(mDRMBuffersAllocator.freeBuffers());
}

TEST_F(DRMBuffersAllocatorTest, freeBuffers_invalid_ion_fd)
{
    EXPECT_CALL(*mMockVideoBuffersHolder, getBuffers())
        .WillOnce(Return(std::vector<IonBufferDRMObject>{IonBufferDRMObject(
            0, -1, &mFakeMmapPtr, mColorFormat.copy(), mResolution, 0, mFrameBufferId)}));
    EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(), drmModeRmFB(mFd, mFrameBufferId));
    EXPECT_CALL(mMockLinuxOSApi.getMockLinuxOSApi(), munmap(&mFakeMmapPtr, mAllocSize));
    EXPECT_CALL(mMockLinuxOSApi.getMockLinuxOSApi(), close(_)).Times(0);
    EXPECT_CALL(*mMockVideoBuffersHolder, clearBufferObjects());

    EXPECT_TRUE(mDRMBuffersAllocator.setDeviceData(mFd));
    EXPECT_TRUE(mDRMBuffersAllocator.freeBuffers());
}

TEST_F(DRMBuffersAllocatorTest, freeBuffers_zero_buffers)
{
    EXPECT_CALL(*mMockVideoBuffersHolder, getBuffers())
        .WillOnce(Return(std::vector<IonBufferDRMObject>{}));
    EXPECT_CALL(mDRMDeviceMockHolder.getDRMDeviceMock(), drmModeRmFB(mFd, mFrameBufferId)).Times(0);
    EXPECT_CALL(mMockLinuxOSApi.getMockLinuxOSApi(), munmap(_, _)).Times(0);
    EXPECT_CALL(mMockLinuxOSApi.getMockLinuxOSApi(), close(_)).Times(0);
    EXPECT_CALL(*mMockVideoBuffersHolder, clearBufferObjects());

    EXPECT_TRUE(mDRMBuffersAllocator.setDeviceData(mFd));
    EXPECT_TRUE(mDRMBuffersAllocator.freeBuffers());
}

}  // namespace earlycamera
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
