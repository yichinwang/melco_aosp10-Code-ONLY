/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ChangeMessageBuilder.h"

#include "MockSequenceNumberGenerator.h"
#include "MockSignalChangeDataProvider.h"

#include <gmock/gmock.h>
#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

using ::testing::_;
using ::testing::Eq;
using ::testing::NiceMock;
using ::testing::Return;

class ChangeMessageBuilderTest : public ::testing::Test {
protected:
    ChangeMessageBuilderTest()
        : mSignalId{1}
        , mSequenceNumber{13}
        , mChangeRequests{{0, {0x01, 0x03, 0x05}, 0, 0},
                          {1, {0x07, 0x09, 0x11}, 1, mSignalId},
                          {2, {0x13, 0x15, 0x17}, 2, 2},
                          {3, {0x19, 0x21, 0x23}, 3, 3}}
        , mChangeMessageBuilder{mMockSignalChangeDataProvider, mMockSequenceGenerator}
    {
        ON_CALL(mMockSignalChangeDataProvider, getChangeMessageData())
            .WillByDefault(Return(mChangeRequests));
        ON_CALL(mMockSequenceGenerator, allocateNumber()).WillByDefault(Return(mSequenceNumber));
    }
    ~ChangeMessageBuilderTest() override;

    const int mSignalId;
    const SequenceNumber mSequenceNumber;
    const std::vector<ChangeRequestData> mChangeRequests;

    NiceMock<MockSignalChangeDataProvider> mMockSignalChangeDataProvider;
    NiceMock<MockSequenceNumberGenerator> mMockSequenceGenerator;

    ChangeMessageBuilder mChangeMessageBuilder;
};

// Prevent "-Wweak-vtables" compiler warning by providing at least 1 (destructor in this case)
// out-of-line virtual method definition.
ChangeMessageBuilderTest::~ChangeMessageBuilderTest() {}

TEST_F(ChangeMessageBuilderTest, trigger_all_destructors_for_different_memory_types)
{
    auto changeMessageBuilder{std::make_unique<ChangeMessageBuilder>(mMockSignalChangeDataProvider,
                                                                     mMockSequenceGenerator)};
}

TEST_F(ChangeMessageBuilderTest, build_method_must_return_nullptr_if_there_is_noChangeRequests)
{
    ON_CALL(mMockSignalChangeDataProvider, getChangeMessageData())
        .WillByDefault(Return(std::vector<ChangeRequestData>{}));

    const auto msg = mChangeMessageBuilder.build();

    EXPECT_EQ(msg, nullptr);
}

TEST_F(ChangeMessageBuilderTest, ChangeRequestMsg_must_be_created_with_correct_SequenceNumber)
{
    const auto msg = mChangeMessageBuilder.build();

    EXPECT_EQ(msg->getSequenceNumber().getValue(), mSequenceNumber.getValue());
}

TEST_F(ChangeMessageBuilderTest, must_use_a_valid_SequenceNumber_only)
{
    const SequenceNumber invalidSequenceNumber;
    ON_CALL(mMockSequenceGenerator, allocateNumber()).WillByDefault(Return(invalidSequenceNumber));

    const auto msg = mChangeMessageBuilder.build();

    EXPECT_CALL(mMockSignalChangeDataProvider, getChangeMessageData()).Times(0);
}

TEST_F(ChangeMessageBuilderTest, ChangeRequestMsg_must_be_created_with_correct_ChangeRequests_data)
{
    const auto msg = mChangeMessageBuilder.build();

    ChangeRequestData changeRequest;
    bool found = false;
    for (const auto& request : mChangeRequests) {
        if (request.mSignalId == mSignalId) {
            found = true;
            changeRequest = request;
        }
    }
    ASSERT_TRUE(found);

    EXPECT_EQ(msg->getChangeRequestBySignalId(mSignalId), changeRequest);
}

TEST_F(ChangeMessageBuilderTest, must_return_no_data_if_there_are_no_ChangeRequests)
{
    const auto changeRequests = std::vector<ChangeRequestData>{};
    ON_CALL(mMockSignalChangeDataProvider, getChangeMessageData())
        .WillByDefault(Return(changeRequests));

    const auto msg = mChangeMessageBuilder.build();

    EXPECT_EQ(msg, nullptr);
}

TEST_F(ChangeMessageBuilderTest,
       must_release_allocated_sequence_number_if_there_are_no_ChangeRequests)
{
    const auto changeRequests = std::vector<ChangeRequestData>{};
    ON_CALL(mMockSignalChangeDataProvider, getChangeMessageData())
        .WillByDefault(Return(changeRequests));

    EXPECT_CALL(mMockSequenceGenerator, releaseNumber(Eq(mSequenceNumber))).Times(1);

    mChangeMessageBuilder.build();
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
