/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "VersionNotificator.h"
#include "MockResultNotifier.h"
#include <com/mitsubishielectric/ahu/appservice/epm/daemon/1.0/types.h>

#include <gmock/gmock.h>
#include <gtest/gtest.h>

#include <memory>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace appservice {
namespace epm {
namespace daemon {
namespace V1_0 {
namespace implementation {

class VersionNotificatorTest : public testing::Test {
public:
    VersionNotificatorTest()
        : mVersionNotificator{mMockResultNotifier}
    {
    }

protected:
    MockResultNotifier mMockResultNotifier;
    FwVersion mNonEmptyFwVersion = {.activeExcecutable = std::string("data")};
    FwVersion mEmptyFwVersion;
    uint16_t mSequenceId;

    VersionNotificator mVersionNotificator;
};

TEST_F(VersionNotificatorTest, trigger_all_destructors_for_different_memory_types)
{
    std::make_unique<VersionNotificator>(mMockResultNotifier);
}

TEST_F(VersionNotificatorTest, onReadMetaInfoResponse)
{
    EXPECT_CALL(mMockResultNotifier, onVersionRequestResult(mNonEmptyFwVersion)).Times(1);
    mVersionNotificator.onReadMetaInfoResponse(mSequenceId, mNonEmptyFwVersion);
}

TEST_F(VersionNotificatorTest, onReadMetaInfoTimeoutProducesLogMessage)
{
    EXPECT_CALL(mMockResultNotifier, onVersionRequestResult(mEmptyFwVersion)).Times(1);

    mVersionNotificator.onReadMetaInfoTimeout(mSequenceId);
}

TEST_F(VersionNotificatorTest, onReadMetaInfoErrorProducesLogMessage)
{
    EXPECT_CALL(mMockResultNotifier, onVersionRequestResult(mEmptyFwVersion)).Times(1);

    mVersionNotificator.onReadMetaInfoError(EErrorCode::PARSE_ERROR, mSequenceId);
}

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
