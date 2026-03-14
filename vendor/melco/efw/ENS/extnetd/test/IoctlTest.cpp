/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <array>
#include <gtest/gtest.h>
#include <string>

#include "commands/ioctl.h"
#include "constant.h"
#include "mockapiwrapper.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace extnetservice {
namespace test {

using std::array;
using std::stoul;
using std::string;
using std::pair;

using ::testing::Return;
using ::testing::Pointee;
using ::testing::SetArgPointee;
using ::testing::StrEq;
using ::testing::Eq;
using ::testing::DoAll;
using ::testing::_;

using namespace constant;

class Ioctl : public ::testing::Test {
private:
    std::shared_ptr<utils::MockApiWrapper> apiWrapperMock_;
public:
    void SetUp() override
    {
        apiWrapperMock_ = std::make_shared<utils::MockApiWrapper>();
        auto apiWrapper = std::static_pointer_cast<utils::ApiWrapper>(apiWrapperMock_);
        Command::setApiWrapper(apiWrapper);
    }

    void TearDown() override
    {
        apiWrapperMock_ = nullptr;
    }

    auto& getWrapperMock() {
        return *apiWrapperMock_;
    }
};

TEST_F(Ioctl, cmdGet)
{
    IoctlCommand command(" /dev/ttyACM1 21525");

    EXPECT_CALL(getWrapperMock(), openWrapImpl(StrEq("/dev/ttyACM1"))).Times(1).WillOnce(Return(5));
    EXPECT_CALL(getWrapperMock(), ioctlWrapImpl(5, 21525, _)).Times(1).WillOnce(DoAll(SetArgPointee<2>(4),Return(0)));
    EXPECT_CALL(getWrapperMock(), closeWrapImpl(5)).Times(1).WillOnce(Return(0));

    ASSERT_EQ(4, command.execute());
}

TEST_F(Ioctl, cmdGetFdError)
{
    IoctlCommand command(" /dev/ttyACM1 21525");

    EXPECT_CALL(getWrapperMock(), openWrapImpl(StrEq("/dev/ttyACM1"))).Times(1).WillOnce(Return(-1));
    EXPECT_CALL(getWrapperMock(), ioctlWrapImpl(5, 21525, _)).Times(0);
    EXPECT_CALL(getWrapperMock(), closeWrapImpl(5)).Times(0);

    ASSERT_EQ(-1, command.execute());
}

TEST_F(Ioctl, cmdGetIoctlError)
{
    IoctlCommand command(" /dev/ttyACM1 21525");

    EXPECT_CALL(getWrapperMock(), openWrapImpl(StrEq("/dev/ttyACM1"))).Times(1).WillOnce(Return(5));
    EXPECT_CALL(getWrapperMock(), ioctlWrapImpl(5, 21525, _)).Times(1).WillOnce(DoAll(SetArgPointee<2>(4),Return(-1)));
    EXPECT_CALL(getWrapperMock(), closeWrapImpl(5)).Times(1);

    ASSERT_EQ(-1, command.execute());
}

TEST_F(Ioctl, cmdSet)
{
    IoctlCommand command(" /dev/ttyACM1 21526 0001");

    EXPECT_CALL(getWrapperMock(), openWrapImpl(StrEq("/dev/ttyACM1"))).Times(1).WillOnce(Return(5));
    EXPECT_CALL(getWrapperMock(), ioctlWrapImpl(5, 21526, Pointee(1))).Times(1).WillOnce(Return(0));
    EXPECT_CALL(getWrapperMock(), closeWrapImpl(5)).Times(1).WillOnce(Return(0));

    ASSERT_EQ(0, command.execute());
}

TEST_F(Ioctl, cmdWrongArgsCount)
{
    IoctlCommand command(" /dev/ttyACM1 21526 0001 one_more");

    ASSERT_EQ(-1, command.execute());
}

TEST_F(Ioctl, cmdSetParseError)
{
    IoctlCommand command(" /dev/ttyACM1 NaN 0001");
    ASSERT_EQ(-1, command.execute());

    IoctlCommand command2(" /dev/ttyACM1 21526 NaN");
    ASSERT_EQ(-1, command2.execute());

}

TEST_F(Ioctl, cmdGetParseError)
{
    IoctlCommand command(" /dev/ttyACM1 NaN");

    ASSERT_EQ(-1, command.execute());
}

}  // namespace test
}  // namespace extnetservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
