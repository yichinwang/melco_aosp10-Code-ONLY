/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "Settings/SettingSubscription/SettingSubscription.h"
#include "AidlRelated/Mocks/MockISettingsListener.h"
#include "Base/Dispatcher/MockDelayIDispatcher.h"

#include <gtest/gtest.h>

#include <utils/StrongPointer.h>

using ::testing::_;
using ::testing::Return;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

class SettingSubscriptionTest : public ::testing::Test {
protected:
    std::shared_ptr<MockDelayIDispatcher> mDispatcher;

    android::sp<MockISettingsListener> mSettingsListener{new MockISettingsListener()};

    std::unique_ptr<SettingSubscription> mSettingSubscription;

    void SetUp() override
    {
        mDispatcher = std::make_shared<MockDelayIDispatcher>();
        mSettingSubscription = std::make_unique<SettingSubscription>(mDispatcher);

        mTrueSettingVarint.set<EVehicleSettingStatus>(EVehicleSettingStatus::ON);
        mFalseSettingVarint.set<EVehicleSettingStatus>(EVehicleSettingStatus::OFF);
    }

    SettingsVariant mTrueSettingVarint;
    SettingsVariant mFalseSettingVarint;
};

TEST_F(SettingSubscriptionTest, addListener)
{
    EXPECT_CALL(*mSettingsListener, onSettingSet(static_cast<int>(ESettingType::DELAY), true))
        .Times(1);
    EXPECT_CALL(*mSettingsListener,
                onSettingSet(static_cast<int>(ESettingType::DYNAMIC_GUIDELINE), true))
        .Times(1);
    EXPECT_CALL(*mSettingsListener,
                onSettingSet(static_cast<int>(ESettingType::VIRTUAL_WALL), true))
        .Times(1);
    EXPECT_CALL(*mSettingsListener,
                onSettingSet(static_cast<int>(ESettingType::FFC_GUIDELINE), true))
        .Times(1);
    EXPECT_CALL(*mSettingsListener, onSettingSet(static_cast<int>(ESettingType::SWING_DOORS), true))
        .Times(1);

    EXPECT_TRUE(mSettingSubscription->addSubscriber(mSettingsListener));
    mSettingSubscription->onSettingChanged(ESettingType::DELAY, mTrueSettingVarint);
    mSettingSubscription->onSettingChanged(ESettingType::DYNAMIC_GUIDELINE, mTrueSettingVarint);
    mSettingSubscription->onSettingChanged(ESettingType::VIRTUAL_WALL, mTrueSettingVarint);
    mSettingSubscription->onSettingChanged(ESettingType::FFC_GUIDELINE, mTrueSettingVarint);
    mSettingSubscription->onSettingChanged(ESettingType::SWING_DOORS, mTrueSettingVarint);
}

TEST_F(SettingSubscriptionTest, addListener_pass_nullptr)
{
    EXPECT_FALSE(mSettingSubscription->addSubscriber(nullptr));
}

TEST_F(SettingSubscriptionTest, removeListener)
{
    EXPECT_CALL(*mSettingsListener, onSettingSet(_, _)).Times(0);
    EXPECT_TRUE(mSettingSubscription->addSubscriber(mSettingsListener));
    EXPECT_TRUE(mSettingSubscription->removeSubscriber(mSettingsListener));
    mSettingSubscription->onSettingChanged(ESettingType::DELAY, mTrueSettingVarint);
    mSettingSubscription->onSettingChanged(ESettingType::DYNAMIC_GUIDELINE, mTrueSettingVarint);
    mSettingSubscription->onSettingChanged(ESettingType::VIRTUAL_WALL, mTrueSettingVarint);
    mSettingSubscription->onSettingChanged(ESettingType::FFC_GUIDELINE, mTrueSettingVarint);
    mSettingSubscription->onSettingChanged(ESettingType::SWING_DOORS, mTrueSettingVarint);

    mSettingSubscription->onSettingChanged(ESettingType::DELAY, mFalseSettingVarint);
    mSettingSubscription->onSettingChanged(ESettingType::DYNAMIC_GUIDELINE, mFalseSettingVarint);
    mSettingSubscription->onSettingChanged(ESettingType::VIRTUAL_WALL, mFalseSettingVarint);
    mSettingSubscription->onSettingChanged(ESettingType::FFC_GUIDELINE, mFalseSettingVarint);
    mSettingSubscription->onSettingChanged(ESettingType::SWING_DOORS, mFalseSettingVarint);
}

TEST_F(SettingSubscriptionTest, removeListener_pass_nullptr)
{
    EXPECT_FALSE(mSettingSubscription->removeSubscriber(nullptr));
}

TEST_F(SettingSubscriptionTest, onSettingSetDelayType)
{
    EXPECT_CALL(*mSettingsListener, onSettingSet(static_cast<int>(ESettingType::DELAY), true))
        .Times(1);
    EXPECT_CALL(*mSettingsListener, onSettingSet(static_cast<int>(ESettingType::DELAY), false))
        .Times(1);
    EXPECT_TRUE(mSettingSubscription->addSubscriber(mSettingsListener));
    mSettingSubscription->onSettingChanged(ESettingType::DELAY, mTrueSettingVarint);
    mSettingSubscription->onSettingChanged(ESettingType::DELAY, mFalseSettingVarint);
}

TEST_F(SettingSubscriptionTest, onSettingSetGuidelineType)
{
    EXPECT_CALL(*mSettingsListener,
                onSettingSet(static_cast<int>(ESettingType::DYNAMIC_GUIDELINE), true))
        .Times(1);
    EXPECT_CALL(*mSettingsListener,
                onSettingSet(static_cast<int>(ESettingType::DYNAMIC_GUIDELINE), false))
        .Times(1);
    EXPECT_TRUE(mSettingSubscription->addSubscriber(mSettingsListener));
    mSettingSubscription->onSettingChanged(ESettingType::DYNAMIC_GUIDELINE, mTrueSettingVarint);
    mSettingSubscription->onSettingChanged(ESettingType::DYNAMIC_GUIDELINE, mFalseSettingVarint);
}

TEST_F(SettingSubscriptionTest, onSettingVirtualWallType)
{
    EXPECT_CALL(*mSettingsListener,
                onSettingSet(static_cast<int>(ESettingType::VIRTUAL_WALL), true))
        .Times(1);
    EXPECT_CALL(*mSettingsListener,
                onSettingSet(static_cast<int>(ESettingType::VIRTUAL_WALL), false))
        .Times(1);
    EXPECT_TRUE(mSettingSubscription->addSubscriber(mSettingsListener));
    mSettingSubscription->onSettingChanged(ESettingType::VIRTUAL_WALL, mTrueSettingVarint);
    mSettingSubscription->onSettingChanged(ESettingType::VIRTUAL_WALL, mFalseSettingVarint);
}

TEST_F(SettingSubscriptionTest, onSettingFFCGuidelineType)
{
    EXPECT_CALL(*mSettingsListener,
                onSettingSet(static_cast<int>(ESettingType::FFC_GUIDELINE), true))
        .Times(1);
    EXPECT_CALL(*mSettingsListener,
                onSettingSet(static_cast<int>(ESettingType::FFC_GUIDELINE), false))
        .Times(1);
    EXPECT_TRUE(mSettingSubscription->addSubscriber(mSettingsListener));
    mSettingSubscription->onSettingChanged(ESettingType::FFC_GUIDELINE, mTrueSettingVarint);
    mSettingSubscription->onSettingChanged(ESettingType::FFC_GUIDELINE, mFalseSettingVarint);
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
