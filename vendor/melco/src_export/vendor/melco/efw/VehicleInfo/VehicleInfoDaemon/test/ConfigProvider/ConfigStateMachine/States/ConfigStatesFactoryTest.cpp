/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ConfigStatesFactory.h"
#include "MockConfigStateMachine.h"

#include <gmock/gmock.h>
#include <gtest/gtest.h>

using ::testing::NiceMock;
using ::testing::ReturnRef;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

using ::testing::_;
using ::testing::Eq;
using ::testing::NiceMock;

class ConfigStatesFactoryTest : public ::testing::Test {
public:
    ConfigStatesFactoryTest()
        : mState1Id{ConfigStateId::InitialState}
        , mState2Id{ConfigStateId::LoadingDummy}
        , mIsState1CreatorCalled{false}
        , mIsState2CreatorCalled{false}
        , mState1Creator{[this](IConfigStateMachine&) {
            mIsState1CreatorCalled = true;
            return nullptr;
        }}
        , mState2Creator{[this](IConfigStateMachine&) {
            mIsState2CreatorCalled = true;
            return nullptr;
        }}
    {
        mConfigStatesFactory.addCreator(mState1Id, mState1Creator);
        mConfigStatesFactory.addCreator(mState2Id, mState2Creator);
    }

    ~ConfigStatesFactoryTest() override;

    const ConfigStateId mState1Id;
    const ConfigStateId mState2Id;
    bool mIsState1CreatorCalled;
    bool mIsState2CreatorCalled;
    std::function<std::unique_ptr<IConfigState>(IConfigStateMachine&)> mState1Creator;
    std::function<std::unique_ptr<IConfigState>(IConfigStateMachine&)> mState2Creator;

    NiceMock<MockConfigStateMachine> mMockIConfigStateMachine;

    ConfigStatesFactory mConfigStatesFactory;
};

// Prevent "-Wweak-vtables" compiler warning by providing at least 1 (destructor in this case)
// out-of-line virtual method definition.
ConfigStatesFactoryTest::~ConfigStatesFactoryTest() {}

TEST_F(ConfigStatesFactoryTest, trigger_all_destructors)
{
    auto configStateFactory{std::make_unique<ConfigStatesFactory>()};
}

TEST_F(ConfigStatesFactoryTest, makeConfigState_method_must_call_a_correct_state_creator)
{
    mConfigStatesFactory.makeConfigState(mMockIConfigStateMachine, mState1Id);
    EXPECT_THAT(mIsState1CreatorCalled, Eq(true));
    mConfigStatesFactory.makeConfigState(mMockIConfigStateMachine, mState2Id);
    EXPECT_THAT(mIsState2CreatorCalled, Eq(true));
}

TEST_F(ConfigStatesFactoryTest,
       makeConfigState_method_must_return_unique_ptr_to_nullptr_on_incorect_id)
{
    EXPECT_EQ(mConfigStatesFactory.makeConfigState(mMockIConfigStateMachine,
                                                   ConfigStateId::InvalidConfig),
              nullptr);
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
