/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "IoDeviceMock.h"
#include "i2c_handler.h"

#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace dcsd_daemon {

using namespace ::testing;

namespace {
const int VALID_RANDOM_FD = 10;
const int NOT_VALID_FD = -1;
const int SUCCESS = 0;
const int FAIL = -1;
}  // namespace

class I2cHandlerTest : public ::testing::Test {
public:
protected:
    NiceMock<IoDeviceMock> mIoDeviceMock;
};

TEST_F(I2cHandlerTest, openFdWithExceptionTest)
{
    EXPECT_CALL(mIoDeviceMock, open(_, _)).WillOnce(Return(NOT_VALID_FD));
    EXPECT_THROW(I2cHandler{mIoDeviceMock}, std::logic_error);
}

TEST_F(I2cHandlerTest, openFdWithoutExceptionTest)
{
    EXPECT_CALL(mIoDeviceMock, open(_, _)).WillOnce(Return(VALID_RANDOM_FD));
    EXPECT_NO_THROW(I2cHandler{mIoDeviceMock});
}

TEST_F(I2cHandlerTest, readMessageSuccessTest)
{
    EXPECT_CALL(mIoDeviceMock, open(_, _)).WillOnce(Return(VALID_RANDOM_FD));
    I2cHandler i2cHandler{mIoDeviceMock};
    constexpr int I2C_RDWR = 0x0707;
    EXPECT_CALL(mIoDeviceMock, ioctl(VALID_RANDOM_FD, I2C_RDWR, _)).WillOnce(Return(SUCCESS));
    uint8_t* buffer = nullptr;
    i2cHandler.readMessage(MSG_TYPE_TOUCH_LITE, buffer, 0);
}

TEST_F(I2cHandlerTest, readMessageFailTest)
{
    EXPECT_CALL(mIoDeviceMock, open(_, _)).WillOnce(Return(VALID_RANDOM_FD));
    I2cHandler i2cHandler{mIoDeviceMock};
    constexpr int I2C_RDWR = 0x0707;
    EXPECT_CALL(mIoDeviceMock, ioctl(VALID_RANDOM_FD, I2C_RDWR, _)).WillOnce(Return(FAIL));
    uint8_t* buffer = nullptr;
    i2cHandler.readMessage(MSG_TYPE_TOUCH_LITE, buffer, 0);
}

TEST_F(I2cHandlerTest, getSlavePathTest)
{
    EXPECT_CALL(mIoDeviceMock, open(_, _)).WillOnce(Return(VALID_RANDOM_FD));
    I2cHandler i2cHandler{mIoDeviceMock};
    auto path = i2cHandler.getSlavePath();
    std::cout << path << std::endl;
    const std::string expectedPath{"i2c-3-0012"};
    EXPECT_STREQ(path.data(), expectedPath.data());
}

}  // namespace dcsd_daemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com