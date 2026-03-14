/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "LinkStatusNotifier.h"

#include "Defs.h"
#include "ELinkState.h"
#include "MockResultNotifier.h"

#include <gmock/gmock.h>
#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace appservice {
namespace epm {
namespace daemon {
namespace V1_0 {
namespace implementation {

using ::testing::_;
using ::testing::NiceMock;
using ::testing::Test;

class LinkStatusNotifierTest : public Test {
protected:
    LinkStatusNotifierTest()
        : mLinkStatusNotifier{mMockResultNotifier}
    {
    }
    ~LinkStatusNotifierTest();

    NiceMock<MockResultNotifier> mMockResultNotifier;

    LinkStatusNotifier mLinkStatusNotifier;
};

LinkStatusNotifierTest::~LinkStatusNotifierTest() {}

TEST_F(LinkStatusNotifierTest, onLinkStateChangeSameStateDown)
{
    constexpr ELinkState state{ELinkState::LINK_DOWN};

    mLinkStatusNotifier.onLinkStateChange(state);

    EXPECT_CALL(mMockResultNotifier, onLinkStatusChanged(_)).Times(0);

    mLinkStatusNotifier.onLinkStateChange(state);
}

TEST_F(LinkStatusNotifierTest, onLinkStateChangeSameStateUp)
{
    constexpr ELinkState state{ELinkState::ETHERNET_READY};

    mLinkStatusNotifier.onLinkStateChange(state);

    EXPECT_CALL(mMockResultNotifier, onLinkStatusChanged(_)).Times(0);

    mLinkStatusNotifier.onLinkStateChange(state);
}

TEST_F(LinkStatusNotifierTest, onLinkStateChangeDownToUp)
{
    constexpr ELinkState stateDown{ELinkState::LINK_DOWN};
    constexpr ELinkState stateUp{ELinkState::ETHERNET_READY};

    mLinkStatusNotifier.onLinkStateChange(stateDown);

    EXPECT_CALL(mMockResultNotifier, onLinkStatusChanged(true));

    mLinkStatusNotifier.onLinkStateChange(stateUp);
}

TEST_F(LinkStatusNotifierTest, onLinkStateChangeUpToDown)
{
    constexpr ELinkState stateDown{ELinkState::LINK_DOWN};
    constexpr ELinkState stateUp{ELinkState::ETHERNET_READY};

    mLinkStatusNotifier.onLinkStateChange(stateUp);

    EXPECT_CALL(mMockResultNotifier, onLinkStatusChanged(false));

    mLinkStatusNotifier.onLinkStateChange(stateDown);
}

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
