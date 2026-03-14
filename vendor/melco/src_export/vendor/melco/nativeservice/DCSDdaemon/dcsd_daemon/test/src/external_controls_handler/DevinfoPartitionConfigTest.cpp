/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "IoDeviceMock.h"
#include "devinfo_partition_config.h"

#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace dcsd_daemon {

using namespace ::testing;

namespace {
const int VALID_RANDOM_FD = 10;
const int FAIL = -1;
}  // namespace

class DevinfoPartitionConfigTest : public ::testing::Test {
public:
protected:
    NiceMock<IoDeviceMock> mIoDeviceMock;
};

TEST_F(DevinfoPartitionConfigTest, getDcsdPartitionOffsetFailTest)
{
    EXPECT_CALL(mIoDeviceMock, open(_, _)).WillOnce(Return(VALID_RANDOM_FD));
    EXPECT_CALL(mIoDeviceMock, ioctl(_, _, _)).WillOnce(Return(FAIL));
    DevinfoPartitionConfig devinfoPartitionConfig{mIoDeviceMock};
    auto offset = devinfoPartitionConfig.getDcsdPartitionOffset();
    EXPECT_EQ(offset, 0);
}

TEST_F(DevinfoPartitionConfigTest, getDcsdPartitionSizeFailTest)
{
    EXPECT_CALL(mIoDeviceMock, open(_, _)).WillOnce(Return(VALID_RANDOM_FD));
    EXPECT_CALL(mIoDeviceMock, ioctl(_, _, _)).WillOnce(Return(FAIL));
    DevinfoPartitionConfig devinfoPartitionConfig{mIoDeviceMock};
    auto size = devinfoPartitionConfig.getDcsdPartitionSize();
    EXPECT_EQ(size, 0);
}

TEST_F(DevinfoPartitionConfigTest, getDcsdPartitionOffsetAndSizeEmmcSuccessTest)
{
    EXPECT_CALL(mIoDeviceMock, open(_, _)).WillOnce(Return(VALID_RANDOM_FD));
    EXPECT_CALL(mIoDeviceMock, ioctl(_, _, _))
        .WillOnce(Invoke([](int, unsigned long int, void* buffer) {
            *static_cast<uint32_t*>(buffer) = 512;
            return 0;
        }));
    DevinfoPartitionConfig devinfoPartitionConfig{mIoDeviceMock};
    auto offset = devinfoPartitionConfig.getDcsdPartitionOffset();
    auto size = devinfoPartitionConfig.getDcsdPartitionSize();
    EXPECT_EQ(offset, 1024);
    EXPECT_EQ(size, 512);
}

TEST_F(DevinfoPartitionConfigTest, getDcsdPartitionOffsetAndSizeUfsSuccessTest)
{
    EXPECT_CALL(mIoDeviceMock, open(_, _)).WillOnce(Return(VALID_RANDOM_FD));
    EXPECT_CALL(mIoDeviceMock, ioctl(_, _, _))
        .WillOnce(Invoke([](int, unsigned long int, void* buffer) {
            *static_cast<uint32_t*>(buffer) = 4096;
            return 0;
        }));
    DevinfoPartitionConfig devinfoPartitionConfig{mIoDeviceMock};
    auto offset = devinfoPartitionConfig.getDcsdPartitionOffset();
    auto size = devinfoPartitionConfig.getDcsdPartitionSize();
    EXPECT_EQ(offset, 8192);
    EXPECT_EQ(size, 4096);
}

TEST_F(DevinfoPartitionConfigTest, openFdFailTest)
{
    EXPECT_CALL(mIoDeviceMock, open(_, _)).WillOnce(Return(FAIL));
    DevinfoPartitionConfig devinfoPartitionConfig{mIoDeviceMock};
    auto offset = devinfoPartitionConfig.getDcsdPartitionOffset();
    auto size = devinfoPartitionConfig.getDcsdPartitionSize();
    EXPECT_EQ(offset, 0);
    EXPECT_EQ(size, 0);
}

}  // namespace dcsd_daemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com