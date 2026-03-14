/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "MockExternalNotification.h"
#include "MockSendingCriteria.h"

#include <ChangeRequestStorage.h>

#include <gtest/gtest.h>

#include <memory>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

using namespace ::testing;

class ChangeRequestStorageTest : public Test {
public:
    ChangeRequestStorageTest()
        : mPtrToCriteria{std::make_shared<NiceMock<MockSendingCriteria>>()}
        , mChangeRequestStorage{mMockExternalNotification}
    {
    }

    ~ChangeRequestStorageTest();

    NiceMock<MockExternalNotification> mMockExternalNotification;
    std::shared_ptr<NiceMock<MockSendingCriteria>> mPtrToCriteria;

    ChangeRequestStorage mChangeRequestStorage;
};

/*
 * Define empty desctructor in order to supress out-of-line
 * definition warning.
 */
ChangeRequestStorageTest::~ChangeRequestStorageTest() {}

TEST_F(ChangeRequestStorageTest, trigger_all_destructors_for_different_memory_types)
{
    auto changeRequestStorage{std::make_unique<ChangeRequestStorage>(mMockExternalNotification)};
}

TEST_F(ChangeRequestStorageTest, emptyMessageDataWhenNothingWasAdded)
{
    auto messageData = mChangeRequestStorage.getChangeMessageData();
    EXPECT_EQ(messageData.size(), static_cast<decltype(messageData.size())>(0));
}

TEST_F(ChangeRequestStorageTest, getMessageDataNoCriterias)
{
    std::vector<ChangeRequestData> changesToSend = {ChangeRequestData{1, {0x01}, 1, 1},
                                                    ChangeRequestData{2, {0x02}, 2, 2}};
    for (const auto& change : changesToSend) {
        mChangeRequestStorage.add(change);
    }

    auto messageData = mChangeRequestStorage.getChangeMessageData();
    EXPECT_EQ(messageData.size(), changesToSend.size());
    EXPECT_TRUE(messageData == changesToSend);
}

TEST_F(ChangeRequestStorageTest, updatesState)
{
    ChangeRequestData changeToSend{1, {0x01}, 1, 1};

    mChangeRequestStorage.addSendingCriteria(mPtrToCriteria);

    EXPECT_CALL(*mPtrToCriteria.get(), updateState(changeToSend)).Times(1);

    mChangeRequestStorage.add(changeToSend);
}

TEST_F(ChangeRequestStorageTest, callsNotifyWhenSendingIsEligible)
{
    ChangeRequestData changeToSend{1, {0x01}, 1, 1};

    mChangeRequestStorage.addSendingCriteria(mPtrToCriteria);

    EXPECT_CALL(*mPtrToCriteria.get(), isSendingEligible()).Times(1).WillOnce(Return(true));
    EXPECT_CALL(mMockExternalNotification, notify()).Times(1);

    mChangeRequestStorage.add(changeToSend);
}

TEST_F(ChangeRequestStorageTest, callsNotifyWhenSendingIsEligibleMultipleCriterias)
{
    ChangeRequestData changeToSend{1, {0x01}, 1, 1};

    auto mPtrToCriteria1 = std::make_shared<NiceMock<MockSendingCriteria>>();
    auto mPtrToCriteria2 = std::make_shared<NiceMock<MockSendingCriteria>>();

    mChangeRequestStorage.addSendingCriteria(mPtrToCriteria);
    mChangeRequestStorage.addSendingCriteria(mPtrToCriteria1);
    mChangeRequestStorage.addSendingCriteria(mPtrToCriteria2);

    ON_CALL(*mPtrToCriteria1.get(), isSendingEligible()).WillByDefault(Return(false));
    ON_CALL(*mPtrToCriteria2.get(), isSendingEligible()).WillByDefault(Return(false));

    EXPECT_CALL(*mPtrToCriteria.get(), isSendingEligible()).Times(1).WillOnce(Return(true));
    EXPECT_CALL(mMockExternalNotification, notify()).Times(1);

    mChangeRequestStorage.add(changeToSend);
}

TEST_F(ChangeRequestStorageTest, resetsCriteriaStateWhenSendingIsEligible)
{
    ChangeRequestData changeToSend{1, {0x01}, 1, 1};

    mChangeRequestStorage.addSendingCriteria(mPtrToCriteria);

    EXPECT_CALL(*mPtrToCriteria.get(), isSendingEligible()).Times(1).WillOnce(Return(true));
    EXPECT_CALL(*mPtrToCriteria.get(), resetState(changeToSend)).Times(1);

    mChangeRequestStorage.add(changeToSend);
}

TEST_F(ChangeRequestStorageTest, sendDataAddedBeforeSendingEligible)
{
    ChangeRequestData change0{0, {0x00}, 0, 0};
    ChangeRequestData change1{1, {0x01}, 1, 1};
    ChangeRequestData change2{2, {0x02}, 2, 2};

    mChangeRequestStorage.addSendingCriteria(mPtrToCriteria);

    EXPECT_CALL(*mPtrToCriteria.get(), isSendingEligible()).Times(2).WillRepeatedly(Return(false));

    mChangeRequestStorage.add(change0);
    mChangeRequestStorage.add(change1);

    EXPECT_CALL(*mPtrToCriteria.get(), isSendingEligible()).Times(1).WillRepeatedly(Return(true));

    mChangeRequestStorage.add(change2);

    std::vector<ChangeRequestData> expectedMessage = {change0, change1};
    auto actualMessage = mChangeRequestStorage.getChangeMessageData();

    EXPECT_EQ(actualMessage, expectedMessage);
}

TEST_F(ChangeRequestStorageTest, clearsCriteriasStateWhenGettingMessageWithEmptyQueue)
{
    ChangeRequestData change0{0, {0x00}, 0, 0};

    mChangeRequestStorage.addSendingCriteria(mPtrToCriteria);

    EXPECT_CALL(*mPtrToCriteria.get(), isSendingEligible()).Times(1).WillRepeatedly(Return(false));

    mChangeRequestStorage.add(change0);

    EXPECT_CALL(*mPtrToCriteria.get(), clearState()).Times(1);

    mChangeRequestStorage.getChangeMessageData();
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
