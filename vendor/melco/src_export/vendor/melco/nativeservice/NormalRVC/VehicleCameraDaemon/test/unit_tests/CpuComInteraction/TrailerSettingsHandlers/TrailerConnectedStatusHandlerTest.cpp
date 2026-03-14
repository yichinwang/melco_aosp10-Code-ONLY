/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "CpuComInteraction/TrailerSettingsHandlers/TrailerConnectedStatusHandler.h"

#include "CpuComInteraction/TrailerSettingsHandlers/MockITrailerConnectedStatusListener.h"

#include <gtest/gtest.h>
#include <vector>

namespace com::mitsubishielectric::ahu::normalrvc {

const uint8_t TRAILER_NOTCONNECTED = 0;
const uint8_t TRAILER_CONNECTED = 1;
const std::vector<uint8_t> TRAILER_STATUS_CONNECTED_PAYLOAD{TRAILER_CONNECTED};
const std::vector<uint8_t> TRAILER_STATUS_NOTCONNECTED_PAYLOAD{TRAILER_NOTCONNECTED};

class TrailerConnectedStatusHandlerTest : public ::testing::Test {
public:
    TrailerConnectedStatusHandlerTest() {}

protected:
    TrailerConnectedStatusHandler mHandler;

    MockITrailerConnectedStatusListener mMockITrailerConnectedStatusListener;
};

TEST_F(TrailerConnectedStatusHandlerTest, recieveConnectedStatus)
{
    mHandler.addListener(mMockITrailerConnectedStatusListener);

    EXPECT_CALL(mMockITrailerConnectedStatusListener,
                onTrailerConnectedStatus(ETrailerConnectedStatus::CONNECTED));

    mHandler.process(TRAILER_STATUS_CONNECTED_PAYLOAD);
}

TEST_F(TrailerConnectedStatusHandlerTest, recieveNotConnectedStatus)
{
    mHandler.addListener(mMockITrailerConnectedStatusListener);

    EXPECT_CALL(mMockITrailerConnectedStatusListener,
                onTrailerConnectedStatus(ETrailerConnectedStatus::NOT_CONNECTED));

    mHandler.process(TRAILER_STATUS_NOTCONNECTED_PAYLOAD);
}

TEST_F(TrailerConnectedStatusHandlerTest, wrongPayload)
{
    mHandler.addListener(mMockITrailerConnectedStatusListener);

    EXPECT_CALL(mMockITrailerConnectedStatusListener, onTrailerConnectedStatus(::testing::_))
        .Times(0);

    mHandler.process(std::vector<uint8_t>());
}

}  // namespace com::mitsubishielectric::ahu::normalrvc
