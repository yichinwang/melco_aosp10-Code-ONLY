/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "FdrStateFactory.h"

#include "FdrNormalOperation.h"
#include "MockFdrFsmContext.h"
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

using ::testing::_;
using ::testing::NiceMock;
using ::testing::ReturnRef;
using ::testing::Test;

class FdrStateFactoryTest : public Test {
public:
    FdrStateFactoryTest()
    {
        ON_CALL(mMockFdrStateMachine, getContext()).WillByDefault(ReturnRef(mMockFdrFsmContext));
    }

protected:
    NiceMock<MockFdrStateMachine> mMockFdrStateMachine;
    NiceMock<MockFdrFsmContext> mMockFdrFsmContext;
    FdrStateFactory mFdrStateFactory;
};

TEST_F(FdrStateFactoryTest, get_creator)
{
    mFdrStateFactory.addCreator(FdrStateId::NormalOperation, [](IFdrStateMachine& sm) {
        return std::make_unique<FdrNormalOperation>(sm);
    });
    auto state = mFdrStateFactory.getState(FdrStateId::NormalOperation, mMockFdrStateMachine);
    const std::string fileName{"NAME"};
    constexpr uint32_t fileSize{0xAF};

    // Check that transition is called on passed to creator FdrStateMachine's object.
    EXPECT_CALL(mMockFdrStateMachine, transitionTo(_));

    state->readData(fileName, fileSize);
}

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
