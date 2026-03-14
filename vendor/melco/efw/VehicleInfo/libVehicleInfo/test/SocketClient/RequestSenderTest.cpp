/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "RequestSender.h"
#include "SocketMock.h"

#include <cstdint>
#include <vector>

#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace lib {

using namespace testing;

using data_t = std::vector<std::uint8_t>;

class RequestSenderTest : public Test {
protected:
    void SetUp() override {}
    void TearDown() override {}

    SocketMock mSocketMock;
    RequestSender mRequestSender{mSocketMock};
};

TEST_F(RequestSenderTest, trigger_all_destructors_for_different_memory_types)
{
    auto requestSender{std::make_unique<RequestSender>(mSocketMock)};
}

TEST_F(RequestSenderTest, writeValidSocket)
{
    // SetUp
    data_t data{0x00, 0x01, 0x02};

    ON_CALL(mSocketMock, valid()).WillByDefault(Return(true));

    // Call checks
    EXPECT_CALL(mSocketMock, valid()).Times(1);
    EXPECT_CALL(mSocketMock, write(data)).Times(1);

    // Actions
    mRequestSender.send(data);
}

TEST_F(RequestSenderTest, writeInvalidSocket)
{
    // SetUp
    data_t data{};
    ON_CALL(mSocketMock, valid()).WillByDefault(Return(false));

    // Call checks
    EXPECT_CALL(mSocketMock, valid()).Times(1);
    EXPECT_CALL(mSocketMock, write(data)).Times(0);

    // Actions
    mRequestSender.send(data);
}

}  // namespace lib
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
