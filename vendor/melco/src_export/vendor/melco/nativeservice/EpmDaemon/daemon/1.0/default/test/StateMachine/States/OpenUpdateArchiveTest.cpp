/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "OpenUpdateArchive.h"

#include "MockEpmdFsmContext.h"
#include "MockEpmdStateMachine.h"
#include "MockResultNotifier.h"
#include "MockUpdateFileStorage.h"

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
using ::testing::Return;
using ::testing::ReturnRef;
using ::testing::Test;

static const std::string TEST_PATH{"PATH"};

class OpenUpdateArchiveTest : public Test {
public:
    OpenUpdateArchiveTest()
        : mOpenUpdateArchive{mMockEpmdStateMachine, mMockUpdateFileStorage, mMockResultNotifier}
    {
        ON_CALL(mMockEpmdStateMachine, context()).WillByDefault(ReturnRef(mMockEpmdFsmContext));
        ON_CALL(mMockEpmdFsmContext, getUpdateFilesPath()).WillByDefault(Return(TEST_PATH));
    }

protected:
    NiceMock<MockUpdateFileStorage> mMockUpdateFileStorage;
    NiceMock<MockResultNotifier> mMockResultNotifier;
    NiceMock<MockEpmdFsmContext> mMockEpmdFsmContext;
    NiceMock<MockEpmdStateMachine> mMockEpmdStateMachine;
    OpenUpdateArchive mOpenUpdateArchive;
};

TEST_F(OpenUpdateArchiveTest, getName)
{
    EXPECT_EQ(mOpenUpdateArchive.getName(), "OpenUpdateArchive");
}

TEST_F(OpenUpdateArchiveTest, openArchive_true)
{
    EXPECT_CALL(mMockEpmdFsmContext, getUpdateFilesPath()).WillOnce(Return(TEST_PATH));
    EXPECT_CALL(mMockUpdateFileStorage, loadUpdateFiles(TEST_PATH)).WillOnce(Return(true));
    EXPECT_CALL(mMockEpmdStateMachine, transitionTo(EpmdStateId::CheckStartupResult));
    EXPECT_CALL(mMockResultNotifier, onUpdateResult(_)).Times(0);

    mOpenUpdateArchive.onEnter();
}

TEST_F(OpenUpdateArchiveTest, openArchive_false)
{
    EXPECT_CALL(mMockEpmdFsmContext, getUpdateFilesPath()).WillOnce(Return(TEST_PATH));
    EXPECT_CALL(mMockUpdateFileStorage, loadUpdateFiles(TEST_PATH)).WillOnce(Return(false));
    EXPECT_CALL(mMockResultNotifier, onUpdateResult(EUpdateResult::OTHER_ERROR)).Times(1);
    EXPECT_CALL(mMockEpmdStateMachine, transitionTo(EpmdStateId::NormalOperation));

    mOpenUpdateArchive.onEnter();
}

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
