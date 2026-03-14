/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "SequenceNumber.h"

#include <gmock/gmock.h>
#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

class SequenceNumberTest : public ::testing::Test {
protected:
    SequenceNumberTest()
        : mSequenceNumberValue{3}
        , mSequenceNumber{mSequenceNumberValue}
    {
    }
    ~SequenceNumberTest() override;

    const uint8_t mSequenceNumberValue;

    SequenceNumber mSequenceNumber;
};

// Prevent "-Wweak-vtables" compiler warning by providing at least 1 (destructor in this case)
// out-of-line virtual method definition.
SequenceNumberTest::~SequenceNumberTest() {}

TEST_F(SequenceNumberTest, SequenceNumber_with_value_is_valid)
{
    EXPECT_TRUE(mSequenceNumber.isValid());
}

TEST_F(SequenceNumberTest, SequenceNumber_is_invalid_without_value)
{
    SequenceNumber sequenceNumber;
    EXPECT_FALSE(sequenceNumber.isValid());
}

TEST_F(SequenceNumberTest, SequenceNumber_must_be_able_to_return_its_value)
{
    EXPECT_EQ(mSequenceNumber.getValue(), mSequenceNumberValue);
}

TEST_F(SequenceNumberTest, SequenceNumbers_are_equal_if_values_and_validness_are_equal)
{
    EXPECT_TRUE(mSequenceNumber == mSequenceNumber);
}

TEST_F(SequenceNumberTest, SequenceNumbers_are_NOT_equal_if_validness_is_NOT_equal)
{
    SequenceNumber invalidSequenceNumber;
    SequenceNumber validSequenceNumber{0};
    EXPECT_FALSE(invalidSequenceNumber == validSequenceNumber);
}

TEST_F(SequenceNumberTest, SequenceNumbers_are_NOT_equal_if_values_are_NOT_equal)
{
    EXPECT_FALSE(mSequenceNumber == SequenceNumber{4});
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
