/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "DRM/devices/IonDevice.h"
#include "MockLinuxOSApiHolder.h"
#include "linux/ion.h"
#include "linux/msm_ion.h"

#include <fcntl.h>
#include <gtest/gtest.h>

using ::testing::_;
using ::testing::DoAll;
using ::testing::Return;
using ::testing::ReturnNew;
using ::testing::SetArgPointee;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlycamera {

class IonDeviceTest : public ::testing::Test {
    void TearDown() override
    {
        EXPECT_CALL(mMockLinuxOSApi.getMockLinuxOSApi(), close(_)).WillRepeatedly(Return(-1));
    }

protected:
    std::string mPath{"/early_services/dev/ion"};
    int mFd{1};
    size_t mBufSize{10};
    struct ion_allocation_data mIonAllocData {
        .len = mBufSize, .heap_id_mask = ION_HEAP(ION_SYSTEM_HEAP_ID), .flags = 0, .fd = 1,
    };

    MockLinuxOSApiHolder mMockLinuxOSApi;

    IonDevice device{mPath.c_str()};
};

TEST_F(IonDeviceTest, iondevice_initDevice_successful)
{
    EXPECT_CALL(mMockLinuxOSApi.getMockLinuxOSApi(), open(mPath.c_str(), O_RDWR | O_DSYNC))
        .WillOnce(Return(mFd));

    EXPECT_TRUE(device.openDevice());
}

TEST_F(IonDeviceTest, iondevice_initDevice_failed)
{
    EXPECT_CALL(mMockLinuxOSApi.getMockLinuxOSApi(), open(mPath.c_str(), O_RDWR | O_DSYNC))
        .WillOnce(Return(-1));

    EXPECT_FALSE(device.openDevice());
}

TEST_F(IonDeviceTest, iondevice_freeDevice_successful)
{
    EXPECT_CALL(mMockLinuxOSApi.getMockLinuxOSApi(), open(mPath.c_str(), O_RDWR | O_DSYNC))
        .WillOnce(Return(mFd));
    EXPECT_TRUE(device.openDevice());

    EXPECT_CALL(mMockLinuxOSApi.getMockLinuxOSApi(), close(mFd)).WillOnce(Return(mFd));

    EXPECT_TRUE(device.freeDevice());
}

TEST_F(IonDeviceTest, iondevice_freeDevice_uninitialized)
{
    EXPECT_CALL(mMockLinuxOSApi.getMockLinuxOSApi(), close(mFd)).Times(0);

    EXPECT_TRUE(device.openDevice());
}

TEST_F(IonDeviceTest, iondevice_freeDevice_failed)
{
    EXPECT_CALL(mMockLinuxOSApi.getMockLinuxOSApi(), open(mPath.c_str(), O_RDWR | O_DSYNC))
        .WillOnce(Return(mFd));
    EXPECT_TRUE(device.openDevice());

    EXPECT_CALL(mMockLinuxOSApi.getMockLinuxOSApi(), close(mFd)).WillOnce(Return(-1));

    EXPECT_FALSE(device.freeDevice());
}

TEST_F(IonDeviceTest, iondevice_AllocateMemoryBuffer_successful)
{
    EXPECT_CALL(mMockLinuxOSApi.getMockLinuxOSApi(), open(mPath.c_str(), O_RDWR | O_DSYNC))
        .WillOnce(Return(mFd));
    EXPECT_TRUE(device.openDevice());

    EXPECT_CALL(mMockLinuxOSApi.getMockLinuxOSApi(), ioctl(mFd, ION_IOC_ALLOC, _))
        .WillOnce(DoAll(SetArgPointee<2>(mIonAllocData), Return(0)));

    EXPECT_EQ(device.AllocateMemoryBuffer(mBufSize), 1);
}

TEST_F(IonDeviceTest, iondevice_AllocateMemoryBuffer_uninitialized)
{
    EXPECT_CALL(mMockLinuxOSApi.getMockLinuxOSApi(), ioctl(mFd, ION_IOC_ALLOC, _)).Times(0);

    EXPECT_EQ(device.AllocateMemoryBuffer(mBufSize), -1);
}

TEST_F(IonDeviceTest, iondevice_AllocateMemoryBuffer_failed)
{
    EXPECT_CALL(mMockLinuxOSApi.getMockLinuxOSApi(), open(mPath.c_str(), O_RDWR | O_DSYNC))
        .WillOnce(Return(mFd));
    EXPECT_TRUE(device.openDevice());

    EXPECT_CALL(mMockLinuxOSApi.getMockLinuxOSApi(), ioctl(mFd, ION_IOC_ALLOC, _))
        .WillOnce(Return(-1));

    EXPECT_EQ(device.AllocateMemoryBuffer(mBufSize), -1);
}

}  // namespace earlycamera
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
