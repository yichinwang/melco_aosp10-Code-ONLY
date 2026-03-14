/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "NormalOperation.h"

#include "MockEpmdFsmContext.h"
#include "MockEpmdStateMachine.h"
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

class NormalOperationTest : public Test {
public:
    NormalOperationTest()
        : mNormalOperation{mMockEpmdStateMachine, mMockUpdateFileStorage}
    {
        ON_CALL(mMockEpmdStateMachine, context()).WillByDefault(ReturnRef(mMockEpmdFsmContext));
    }

protected:
    NiceMock<MockEpmdFsmContext> mMockEpmdFsmContext;
    NiceMock<MockEpmdStateMachine> mMockEpmdStateMachine;
    NiceMock<MockUpdateFileStorage> mMockUpdateFileStorage;
    NormalOperation mNormalOperation;
};

TEST_F(NormalOperationTest, getName) { EXPECT_EQ(mNormalOperation.getName(), "NormalOperation"); }

TEST_F(NormalOperationTest, onEnter)
{
    EXPECT_CALL(mMockEpmdFsmContext, clearContext()).Times(1);
    EXPECT_CALL(mMockUpdateFileStorage, deleteCachedFiles()).Times(1);

    mNormalOperation.onEnter();
}

TEST_F(NormalOperationTest, onStartUpdate)
{
    const std::string testPath{"PATH"};

    EXPECT_CALL(mMockEpmdFsmContext, setUpdateFilesPath(testPath)).Times(1);
    EXPECT_CALL(mMockEpmdStateMachine, transitionTo(EpmdStateId::OpenUpdateArchive)).Times(1);

    mNormalOperation.onStartUpdate(testPath);
}

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
