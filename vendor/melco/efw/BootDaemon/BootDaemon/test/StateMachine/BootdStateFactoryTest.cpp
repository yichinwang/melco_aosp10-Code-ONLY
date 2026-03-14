/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "BootdStateFactory.h"

#include "MockIBootdStateMachine.h"

#include <gmock/gmock.h>
#include <gtest/gtest.h>

using ::testing::_;
using ::testing::Eq;
using ::testing::NiceMock;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace bootdaemon {
namespace impl {

class BootdStateFactoryTest : public ::testing::Test {
public:
    BootdStateFactoryTest()
        : mState1Id{BootdStateId::WaitEarlyHmiReady}
        , mState2Id{BootdStateId::WaitSuspend}
        , mIsState1CreatorCalled{false}
        , mIsState2CreatorCalled{false}
        , mState1Creator{[this](IBootdStateMachine&) {
            mIsState1CreatorCalled = true;
            return nullptr;
        }}
        , mState2Creator{[this](IBootdStateMachine&) {
            mIsState2CreatorCalled = true;
            return nullptr;
        }}
    {
        mBootdStateFactory.addCreator(mState1Id, mState1Creator);
        mBootdStateFactory.addCreator(mState2Id, mState2Creator);
    }
    ~BootdStateFactoryTest() override;

    const BootdStateId mState1Id;
    const BootdStateId mState2Id;
    bool mIsState1CreatorCalled;
    bool mIsState2CreatorCalled;
    std::function<std::unique_ptr<IBootdState>(IBootdStateMachine&)> mState1Creator;
    std::function<std::unique_ptr<IBootdState>(IBootdStateMachine&)> mState2Creator;

    NiceMock<MockIBootdStateMachine> mMockIBootdStateMachine;

    BootdStateFactory mBootdStateFactory;
};

// Prevent "-Wweak-vtables" compiler warning by providing at least 1 (destructor in this case)
// out-of-line virtual method definition.
BootdStateFactoryTest::~BootdStateFactoryTest() {}

TEST_F(BootdStateFactoryTest, trigger_all_destructors)
{
    auto bootdStateFactory{std::make_unique<BootdStateFactory>()};
}

TEST_F(BootdStateFactoryTest, getState_method_must_call_a_correct_state_creator)
{
    mBootdStateFactory.getState(mState1Id, mMockIBootdStateMachine);
    EXPECT_THAT(mIsState1CreatorCalled, Eq(true));
    mBootdStateFactory.getState(mState2Id, mMockIBootdStateMachine);
    EXPECT_THAT(mIsState2CreatorCalled, Eq(true));
}

TEST_F(BootdStateFactoryTest,
       isFactoryMapCompleted_must_return_false_if_not_all_states_have_creator)
{
    ASSERT_FALSE(mBootdStateFactory.isFactoryMapCompleted());
}

TEST_F(BootdStateFactoryTest, isFactoryMapCompleted_must_return_true)
{
    for (int state = 0; state < static_cast<int>(BootdStateId::State_count); state++) {
        mBootdStateFactory.addCreator(static_cast<BootdStateId>(state), mState1Creator);
    }

    ASSERT_TRUE(mBootdStateFactory.isFactoryMapCompleted());
}

}  // namespace impl
}  // namespace bootdaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
