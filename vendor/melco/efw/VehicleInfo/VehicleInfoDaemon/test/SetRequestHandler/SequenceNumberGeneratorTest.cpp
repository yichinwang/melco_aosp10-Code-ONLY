/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "SequenceNumberGenerator.h"
#include <gtest/gtest.h>

#include <memory>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

class SequenceNumberGeneratorTest : public ::testing::Test {
public:
    SequenceNumberGeneratorTest() {}

    ~SequenceNumberGeneratorTest() override;

    void occupyAllNumbers();

    const int mMaxNum = 255;
    const int mNumTotal = 256;

    SequenceNumberGenerator mSequenceNumberGenerator;
};

/*
 * Define empty desctructor in order to supress out-of-line
 * definition warning.
 */
SequenceNumberGeneratorTest::~SequenceNumberGeneratorTest() {}

/**
 * Occupies all Sequence Numbers
 */
void SequenceNumberGeneratorTest::occupyAllNumbers()
{
    while (true) {
        SequenceNumber num = mSequenceNumberGenerator.allocateNumber();
        if (num.isValid() && num.getValue() <= mMaxNum) {
            continue;
        }
        else {
            break;
        }
    }
}

TEST_F(SequenceNumberGeneratorTest, trigger_all_destructors_for_different_memory_types)
{
    auto sequenceNumberGenerator{std::make_unique<SequenceNumberGenerator>()};
}

/**
 * Verifies that SequenceNumberGenerator allocates correct
 * sequence number if here is available number.
 */
TEST_F(SequenceNumberGeneratorTest, does_allocate_a_valid_number_if_there_is_an_unused_number)
{
    // Action
    SequenceNumber num{mSequenceNumberGenerator.allocateNumber()};

    // Verification
    EXPECT_TRUE(num.isValid());
}

/**
 * Verifies that SequenceNumberGenerator allocates another number
 * if a number was taken.
 */
TEST_F(SequenceNumberGeneratorTest,
       must_NOT_allocate_the_same_number_second_time_if_it_wasnt_released)
{
    // Action
    SequenceNumber num1{mSequenceNumberGenerator.allocateNumber()};
    SequenceNumber num2{mSequenceNumberGenerator.allocateNumber()};

    // Verification
    EXPECT_TRUE(num1.isValid());
    EXPECT_TRUE(num2.isValid());
    EXPECT_NE(num1.getValue(), num2.getValue());
}

/**
 * Verifies that SequenceNumberGenerator allocates only 256 numbers.
 */
TEST_F(SequenceNumberGeneratorTest, must_allocate_only_256_numbers)
{
    // Arrangements
    int i = 0;

    // Action
    while (true) {
        SequenceNumber num = mSequenceNumberGenerator.allocateNumber();
        if (num.isValid() && num.getValue() <= mMaxNum) {
            i += 1;
            continue;
        }
        else {
            break;
        }
    }

    // Verification
    EXPECT_EQ(i, mNumTotal);
}

/**
 * Verifies that SequenceNumberGenerator informs when
 * there are no free numbers here.
 */
TEST_F(SequenceNumberGeneratorTest,
       must_report_that_there_is_no_free_numbers_if_all_numbers_are_in_use)
{
    // Action
    occupyAllNumbers();

    // Verification
    EXPECT_FALSE(mSequenceNumberGenerator.isThereFreeNumber());
}

/**
 * Verifies that SequenceNumberGenerator denies of allocating
 * sequence numbers and returns invalid sequence number
 * if all free numbers are over.
 */
TEST_F(SequenceNumberGeneratorTest, must_allocate_an_invalid_number_if_there_is_no_free_numbers)
{
    // Arrangements
    SequenceNumber num(0);

    // Action
    while (true) {
        num = mSequenceNumberGenerator.allocateNumber();
        if (num.isValid() && num.getValue() <= mMaxNum) {
            continue;
        }
        else {
            break;
        }
    }

    // Verification
    EXPECT_FALSE(num.isValid());
}

/**
 * Verifies that the SequenceNumberGenerator releases correct sequence number
 * and informs about free number if at least one number was released.
 */
TEST_F(SequenceNumberGeneratorTest,
       must_report_that_there_is_a_free_number_if_there_is_at_least_one_not_in_use)
{
    // Arrangements
    SequenceNumber rightNum(0);

    // Action
    occupyAllNumbers();
    mSequenceNumberGenerator.releaseNumber(rightNum);

    // Verification
    EXPECT_TRUE(mSequenceNumberGenerator.isThereFreeNumber());
}

/**
 * Verifies that the SequenceNumberGenerator denies of releasing wrong sequence number.
 */
TEST_F(SequenceNumberGeneratorTest, must_deny_allocating_invalid_sequence_number)
{
    // Arrangements
    SequenceNumber wrongNum;

    // Action
    occupyAllNumbers();
    mSequenceNumberGenerator.releaseNumber(wrongNum);

    // Verification
    EXPECT_FALSE(mSequenceNumberGenerator.isThereFreeNumber());
}

/**
 * Verifies that the SequenceNumberGenerator releases correct sequence number
 * and allocates this number at the next allocate request.
 */
TEST_F(SequenceNumberGeneratorTest, must_mark_a_number_as_unused_when_the_number_is_released)
{
    // Arrangements
    SequenceNumber allocatedNum;
    SequenceNumber releasedNum(0);

    // Action
    occupyAllNumbers();
    mSequenceNumberGenerator.releaseNumber(releasedNum);
    allocatedNum = mSequenceNumberGenerator.allocateNumber();

    // Verification
    EXPECT_TRUE(allocatedNum.isValid());
    EXPECT_EQ(allocatedNum.getValue(), releasedNum.getValue());
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
