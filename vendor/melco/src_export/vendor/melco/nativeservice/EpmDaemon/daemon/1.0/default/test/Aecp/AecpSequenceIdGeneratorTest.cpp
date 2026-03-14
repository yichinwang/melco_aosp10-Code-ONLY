/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "AecpSequenceIdGenerator.h"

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

using ::testing::Test;

/**
 * AecpSequenceIdGeneratorTest - class to test AecpSequenceIdGenerator.
 */
class AecpSequenceIdGeneratorTest : public Test {
protected:
    virtual ~AecpSequenceIdGeneratorTest() override;

    AecpSequenceIdGenerator mAecpSequenceIdGenerator;
};

AecpSequenceIdGeneratorTest::~AecpSequenceIdGeneratorTest() {}

TEST_F(AecpSequenceIdGeneratorTest, CheckInitialSequenceValue)
{
    constexpr uint16_t initialSeqVal{0};

    EXPECT_EQ(mAecpSequenceIdGenerator.nextId(), initialSeqVal);
}

TEST_F(AecpSequenceIdGeneratorTest, CheckNextSequenceValue)
{
    constexpr uint16_t expectedSeqVal{1};

    (void)mAecpSequenceIdGenerator.nextId();  // generateInitialValue
    EXPECT_EQ(mAecpSequenceIdGenerator.nextId(), expectedSeqVal);
}

TEST_F(AecpSequenceIdGeneratorTest, CheckOverflow)
{
    constexpr uint16_t expectedSeqVal{0};

    for (int i = 0; i <= std::numeric_limits<uint16_t>::max(); i++) {
        (void)mAecpSequenceIdGenerator.nextId();
    }
    EXPECT_EQ(mAecpSequenceIdGenerator.nextId(), expectedSeqVal);
}

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
