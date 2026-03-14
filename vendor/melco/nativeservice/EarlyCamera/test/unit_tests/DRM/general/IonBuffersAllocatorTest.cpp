/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "DRM/general/IonBuffersAllocator.h"
#include "DRM/DRMConstants.h"
#include "DRM/DRMDeviceMockHolder.h"
#include "DRM/general/MockVideoBuffersHolder.h"
#include "LinuxOSApi/MockLinuxOSApiHolder.h"
#include "linux/ion.h"
#include "linux/msm_ion.h"
#include <fcntl.h>
#include <gtest/gtest.h>
#include <sys/mman.h>

#include "DRM/general/IonBufferMemObject.h"
#include "DRM/helpers/ColorFormats/QCarCamColorFormatInfo.h"

using ::testing::_;
using ::testing::DoAll;
using ::testing::Return;
using ::testing::ReturnNew;
using ::testing::SetArgPointee;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlycamera {

const uint32_t DISPLAY_WIDTH{200};
const uint32_t DISPLAY_HEIGHT{100};
const int DUMMY_FILEDESCRIPTOR{1};
const size_t DUMMY_ALLOCATEDSIZE{40000};

class IonBuffersAllocatorTest : public ::testing::Test {
protected:
    std::shared_ptr<MockVideoBuffersHolder<IonBufferMemObject>> mMockVideoBuffersHolder{
        new MockVideoBuffersHolder<IonBufferMemObject>};
    MockLinuxOSApiHolder mMockLinuxOSApi;

    const int mFd{DUMMY_FILEDESCRIPTOR};
    const size_t mAllocSize{DUMMY_ALLOCATEDSIZE};
    const QCarCamColorFormatInfo mColorCormat{QCARCAM_FMT_UYVY_8};
    const Resolution16_t mBufferDimentions{DISPLAY_WIDTH, DISPLAY_HEIGHT};

    int mFakeMmapPtr;
    struct ion_allocation_data mIonAllocData {
        .len = mAllocSize, .heap_id_mask = ION_HEAP(ION_SYSTEM_HEAP_ID), .flags = 0, .fd = 1,
    };

    IonBuffersAllocator mIonBuffersAllocator{mMockVideoBuffersHolder};
    IonBuffersAllocator mIonBuffersAllocatorNullBuffers{nullptr};
};

TEST_F(IonBuffersAllocatorTest, allocateBuffers_successful)
{
    EXPECT_CALL(mMockLinuxOSApi.getMockLinuxOSApi(), open(ION_NODE, O_RDWR | O_DSYNC))
        .WillOnce(Return(mFd));
    EXPECT_CALL(mMockLinuxOSApi.getMockLinuxOSApi(), ioctl(mFd, ION_IOC_ALLOC, _))
        .WillOnce(DoAll(SetArgPointee<2>(mIonAllocData), Return(0)));
    EXPECT_CALL(mMockLinuxOSApi.getMockLinuxOSApi(),
                mmap(0, mAllocSize, PROT_READ | PROT_WRITE, MAP_SHARED, 1, 0))
        .WillOnce(Return(&mFakeMmapPtr));
    EXPECT_CALL(*mMockVideoBuffersHolder, addBufferObject(_)).Times(1);
    EXPECT_CALL(mMockLinuxOSApi.getMockLinuxOSApi(), close(mFd)).Times(1);

    EXPECT_TRUE(mIonBuffersAllocator.allocateBuffers(mColorCormat, mBufferDimentions, 1));
}

TEST_F(IonBuffersAllocatorTest, allocateBuffers_failed_too_many_buffers)
{
    EXPECT_CALL(mMockLinuxOSApi.getMockLinuxOSApi(), open(ION_NODE, O_RDWR | O_DSYNC)).Times(0);
    EXPECT_CALL(mMockLinuxOSApi.getMockLinuxOSApi(), ioctl(mFd, ION_IOC_ALLOC, _)).Times(0);
    EXPECT_CALL(mMockLinuxOSApi.getMockLinuxOSApi(),
                mmap(0, mAllocSize, PROT_READ | PROT_WRITE, MAP_SHARED, 1, 0))
        .Times(0);
    EXPECT_CALL(*mMockVideoBuffersHolder, addBufferObject(_)).Times(0);

    EXPECT_FALSE(mIonBuffersAllocator.allocateBuffers(mColorCormat, mBufferDimentions,
                                                      ION_MAX_ALLOWED_VIDEO_BUFFERS + 1));
}

TEST_F(IonBuffersAllocatorTest, allocateBuffers_failed_invalid_buffersHolder)
{
    EXPECT_CALL(mMockLinuxOSApi.getMockLinuxOSApi(), open(ION_NODE, O_RDWR | O_DSYNC)).Times(0);
    EXPECT_CALL(mMockLinuxOSApi.getMockLinuxOSApi(), ioctl(mFd, ION_IOC_ALLOC, _)).Times(0);
    EXPECT_CALL(mMockLinuxOSApi.getMockLinuxOSApi(),
                mmap(0, mAllocSize, PROT_READ | PROT_WRITE, MAP_SHARED, 1, 0))
        .Times(0);

    EXPECT_FALSE(
        mIonBuffersAllocatorNullBuffers.allocateBuffers(mColorCormat, mBufferDimentions, 1));
}

TEST_F(IonBuffersAllocatorTest, allocateBuffers_failed_cannot_open_ion_device)
{
    EXPECT_CALL(mMockLinuxOSApi.getMockLinuxOSApi(), open(ION_NODE, O_RDWR | O_DSYNC))
        .WillOnce(Return(-1));
    EXPECT_CALL(mMockLinuxOSApi.getMockLinuxOSApi(), ioctl(mFd, ION_IOC_ALLOC, _)).Times(0);
    EXPECT_CALL(mMockLinuxOSApi.getMockLinuxOSApi(),
                mmap(0, mAllocSize, PROT_READ | PROT_WRITE, MAP_SHARED, 1, 0))
        .Times(0);
    EXPECT_CALL(*mMockVideoBuffersHolder, addBufferObject(_)).Times(0);

    EXPECT_FALSE(mIonBuffersAllocator.allocateBuffers(mColorCormat, mBufferDimentions, 1));
}

TEST_F(IonBuffersAllocatorTest, allocateBuffers_failed_cannot_allocate_buffer)
{
    EXPECT_CALL(mMockLinuxOSApi.getMockLinuxOSApi(), open(ION_NODE, O_RDWR | O_DSYNC))
        .WillOnce(Return(mFd));
    EXPECT_CALL(mMockLinuxOSApi.getMockLinuxOSApi(), ioctl(mFd, ION_IOC_ALLOC, _))
        .WillOnce(Return(-1));
    EXPECT_CALL(mMockLinuxOSApi.getMockLinuxOSApi(),
                mmap(0, mAllocSize, PROT_READ | PROT_WRITE, MAP_SHARED, 1, 0))
        .Times(0);
    EXPECT_CALL(*mMockVideoBuffersHolder, addBufferObject(_)).Times(0);
    EXPECT_CALL(mMockLinuxOSApi.getMockLinuxOSApi(), close(mFd)).Times(1);

    EXPECT_FALSE(mIonBuffersAllocator.allocateBuffers(mColorCormat, mBufferDimentions, 1));
}

TEST_F(IonBuffersAllocatorTest, allocateBuffers_failed_to_map)
{
    EXPECT_CALL(mMockLinuxOSApi.getMockLinuxOSApi(), open(ION_NODE, O_RDWR | O_DSYNC))
        .WillOnce(Return(mFd));
    EXPECT_CALL(mMockLinuxOSApi.getMockLinuxOSApi(), ioctl(mFd, ION_IOC_ALLOC, _))
        .WillOnce(DoAll(SetArgPointee<2>(mIonAllocData), Return(0)));
    EXPECT_CALL(mMockLinuxOSApi.getMockLinuxOSApi(),
                mmap(0, mAllocSize, PROT_READ | PROT_WRITE, MAP_SHARED, 1, 0))
        .WillOnce(Return(nullptr));
    EXPECT_CALL(*mMockVideoBuffersHolder, addBufferObject(_)).Times(0);
    EXPECT_CALL(mMockLinuxOSApi.getMockLinuxOSApi(), close(mFd)).Times(1);

    EXPECT_FALSE(mIonBuffersAllocator.allocateBuffers(mColorCormat, mBufferDimentions, 1));
}

TEST_F(IonBuffersAllocatorTest, freeBuffers_successful)
{
    EXPECT_CALL(*mMockVideoBuffersHolder, getBuffers())
        .WillOnce(Return(std::vector<IonBufferMemObject>{
            IonBufferMemObject(0, mFd, &mFakeMmapPtr, mColorCormat.copy(), mBufferDimentions)}));
    EXPECT_CALL(mMockLinuxOSApi.getMockLinuxOSApi(), munmap(&mFakeMmapPtr, mAllocSize)).Times(1);
    EXPECT_CALL(mMockLinuxOSApi.getMockLinuxOSApi(), close(mFd)).Times(1);
    EXPECT_CALL(*mMockVideoBuffersHolder, clearBufferObjects()).Times(1);

    EXPECT_TRUE(mIonBuffersAllocator.freeBuffers());
}

TEST_F(IonBuffersAllocatorTest, freeBuffers_not_mapped)
{
    EXPECT_CALL(*mMockVideoBuffersHolder, getBuffers())
        .WillOnce(Return(std::vector<IonBufferMemObject>{
            IonBufferMemObject(0, mFd, nullptr, mColorCormat.copy(), mBufferDimentions)}));
    EXPECT_CALL(mMockLinuxOSApi.getMockLinuxOSApi(), munmap(_, _)).Times(0);
    EXPECT_CALL(mMockLinuxOSApi.getMockLinuxOSApi(), close(mFd)).Times(1);
    EXPECT_CALL(*mMockVideoBuffersHolder, clearBufferObjects()).Times(1);

    EXPECT_TRUE(mIonBuffersAllocator.freeBuffers());
}

TEST_F(IonBuffersAllocatorTest, freeBuffers_invalid_ion_fd)
{
    EXPECT_CALL(*mMockVideoBuffersHolder, getBuffers())
        .WillOnce(Return(std::vector<IonBufferMemObject>{
            IonBufferMemObject(0, -1, &mFakeMmapPtr, mColorCormat.copy(), mBufferDimentions)}));
    EXPECT_CALL(mMockLinuxOSApi.getMockLinuxOSApi(), munmap(&mFakeMmapPtr, mAllocSize)).Times(1);
    EXPECT_CALL(mMockLinuxOSApi.getMockLinuxOSApi(), close(_)).Times(0);
    EXPECT_CALL(*mMockVideoBuffersHolder, clearBufferObjects()).Times(1);

    EXPECT_TRUE(mIonBuffersAllocator.freeBuffers());
}

TEST_F(IonBuffersAllocatorTest, freeBuffers_zero_buffers)
{
    EXPECT_CALL(*mMockVideoBuffersHolder, getBuffers())
        .WillOnce(Return(std::vector<IonBufferMemObject>{}));
    EXPECT_CALL(mMockLinuxOSApi.getMockLinuxOSApi(), munmap(_, _)).Times(0);
    EXPECT_CALL(mMockLinuxOSApi.getMockLinuxOSApi(), close(_)).Times(0);
    EXPECT_CALL(*mMockVideoBuffersHolder, clearBufferObjects()).Times(1);

    EXPECT_TRUE(mIonBuffersAllocator.freeBuffers());
}

}  // namespace earlycamera
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
