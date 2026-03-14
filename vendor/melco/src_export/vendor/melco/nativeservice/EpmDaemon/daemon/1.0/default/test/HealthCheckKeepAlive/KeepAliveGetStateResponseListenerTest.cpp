/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "KeepAliveGetStateResponseListener.h"

#include "Defs.h"
#include "EGetStateError.h"
#include "ELinkState.h"
#include "MockLinkStateChangeListener.h"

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

class KeepAliveGetStateResponseListenerTest : public Test {
protected:
    KeepAliveGetStateResponseListenerTest()
        : mKeepAliveGetStateResponseListener{mMockLinkStateChangeListener}
    {
    }
    ~KeepAliveGetStateResponseListenerTest();

    NiceMock<MockLinkStateChangeListener> mMockLinkStateChangeListener;

    KeepAliveGetStateResponseListener mKeepAliveGetStateResponseListener;
};

KeepAliveGetStateResponseListenerTest::~KeepAliveGetStateResponseListenerTest() {}

TEST_F(KeepAliveGetStateResponseListenerTest, onGetStateResponse)
{
    constexpr uint16_t sequenceId{123};
    const ELinkState response{};

    EXPECT_CALL(mMockLinkStateChangeListener, onLinkStateChange(_));

    mKeepAliveGetStateResponseListener.onGetStateResponse(sequenceId, response);
}

TEST_F(KeepAliveGetStateResponseListenerTest, onGetStateTimeout)
{
    constexpr uint16_t sequenceId{123};

    EXPECT_CALL(mMockLinkStateChangeListener, onLinkStateChange(ELinkState::LINK_DOWN));

    mKeepAliveGetStateResponseListener.onGetStateTimeout(sequenceId);
}

TEST_F(KeepAliveGetStateResponseListenerTest, onGetStateError)
{
    constexpr uint16_t sequenceId{123};
    constexpr EGetStateError errorCode{EGetStateError::NOT_FOUND};

    EXPECT_CALL(mMockLinkStateChangeListener, onLinkStateChange(ELinkState::LINK_DOWN));

    mKeepAliveGetStateResponseListener.onGetStateError(sequenceId, errorCode);
}

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
