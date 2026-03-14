/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "FdrNormalOperation.h"

#include "Defs.h"
#include "FdrFsmContext.h"
#include "MockFdrStateMachine.h"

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

using ::testing::NiceMock;
using ::testing::ReturnRef;
using ::testing::Test;

class FdrNormalOperationTest : public Test {
public:
    FdrNormalOperationTest()
        : mFdrNormalOperation{mMockFdrStateMachine}
    {
        ON_CALL(mMockFdrStateMachine, getContext()).WillByDefault(ReturnRef(mFdrFsmContext));
    }

protected:
    NiceMock<MockFdrStateMachine> mMockFdrStateMachine;
    FdrFsmContext mFdrFsmContext;

    FdrNormalOperation mFdrNormalOperation;
};

static constexpr uint32_t LOGFILE_SIZE{0xFAFA};

TEST_F(FdrNormalOperationTest, getName)
{
    EXPECT_EQ(mFdrNormalOperation.getName(), "FdrNormalOperation");
}

TEST_F(FdrNormalOperationTest, onEnter)
{
    mFdrNormalOperation.onEnter();

    EXPECT_EQ(mFdrFsmContext.getCurrentFileName(), "");
    EXPECT_EQ(mFdrFsmContext.getCurrentHandle(), INVALID_HANDLE);
}

TEST_F(FdrNormalOperationTest, readData)
{
    const std::string fileName{"NAME"};

    EXPECT_CALL(mMockFdrStateMachine, transitionTo(FdrStateId::OpenFile)).Times(1);

    mFdrNormalOperation.readData(fileName, LOGFILE_SIZE);

    EXPECT_EQ(mFdrFsmContext.getCurrentFileName(), fileName);
    EXPECT_EQ(mFdrFsmContext.getSystemLogSize(), LOGFILE_SIZE);
}

TEST_F(FdrNormalOperationTest, stopReading)
{
    EXPECT_CALL(mMockFdrStateMachine, transitionTo(FdrStateId::NotifyCloseResult)).Times(1);

    mFdrNormalOperation.stopReading();
}

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
