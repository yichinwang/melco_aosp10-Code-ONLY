/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ApiHandler.h"

#include "MockFsMonitor.h"
#include "MockInputEventMonitor.h"

#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace touchmonitordaemon {

using testing::InSequence;

class ApiHandlerTest : public testing::Test {
public:
    testing::StrictMock<MockInputEventMonitor> mMockInputEventMonitor;
    testing::StrictMock<MockFsMonitor> mMockFsMonitor;

    ApiHandler mApiHandler{mMockInputEventMonitor, mMockFsMonitor};
};

TEST_F(ApiHandlerTest, performsStartSequence)
{
    {
        InSequence seq;

        EXPECT_CALL(mMockInputEventMonitor, start()).Times(1);
        EXPECT_CALL(mMockFsMonitor, start()).Times(1);
    }

    mApiHandler.start();
}

TEST_F(ApiHandlerTest, performsStopSequence)
{
    {
        InSequence seq;

        EXPECT_CALL(mMockFsMonitor, stop()).Times(1);
        EXPECT_CALL(mMockInputEventMonitor, stop()).Times(1);
    }

    mApiHandler.stop();
}

TEST_F(ApiHandlerTest, preventsDoubleStart)
{
    EXPECT_CALL(mMockInputEventMonitor, start()).Times(1);
    EXPECT_CALL(mMockFsMonitor, start()).Times(1);

    mApiHandler.start();
    mApiHandler.start();
}

TEST_F(ApiHandlerTest, resetsStartedFlagOnStop)
{
    EXPECT_CALL(mMockInputEventMonitor, start()).Times(1);
    EXPECT_CALL(mMockFsMonitor, start()).Times(1);

    mApiHandler.start();
    mApiHandler.start();

    EXPECT_CALL(mMockFsMonitor, stop()).Times(1);
    EXPECT_CALL(mMockInputEventMonitor, stop()).Times(1);

    mApiHandler.stop();

    EXPECT_CALL(mMockInputEventMonitor, start()).Times(1);
    EXPECT_CALL(mMockFsMonitor, start()).Times(1);

    mApiHandler.start();
}

}  // namespace touchmonitordaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
