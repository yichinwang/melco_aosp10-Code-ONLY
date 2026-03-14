/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "DataPacker.h"

#include <gmock/gmock.h>
#include <gtest/gtest.h>

using ::testing::Test;

using namespace com::mitsubishielectric::ahu::vehicleinfo::common;

class DataPackerTest : public Test {
public:
    DataPacker mDataPacker;
};

TEST_F(DataPackerTest, testPackUnpackInt)
{
    const int testValue{123456789};
    const auto tmpVec{mDataPacker.pack(testValue)};
    int testValue2{0};
    const bool result{mDataPacker.unpack(tmpVec, testValue2)};
    ASSERT_EQ(testValue, testValue2);
    ASSERT_TRUE(result);
}

TEST_F(DataPackerTest, testPackUnpackNegativeInt)
{
    const int testValue{-123456789};
    const auto tmpVec{mDataPacker.pack(testValue)};
    int testValue2{0};
    const bool result{mDataPacker.unpack(tmpVec, testValue2)};
    ASSERT_EQ(testValue, testValue2);
    ASSERT_TRUE(result);
}

TEST_F(DataPackerTest, testPackUnpackInt64)
{
    const int64_t testValue{123456789012};
    const auto tmpVec{mDataPacker.pack(testValue)};
    int64_t testValue2{0};
    const bool result{mDataPacker.unpack(tmpVec, testValue2)};
    ASSERT_EQ(testValue, testValue2);
    ASSERT_TRUE(result);
}

TEST_F(DataPackerTest, testPackUnpackNegativeInt64)
{
    const int64_t testValue{-123456789012};
    const auto tmpVec{mDataPacker.pack(testValue)};
    int64_t testValue2{0};
    const bool result{mDataPacker.unpack(tmpVec, testValue2)};
    ASSERT_EQ(testValue, testValue2);
    ASSERT_TRUE(result);
}

TEST_F(DataPackerTest, testPackUnpackFloat)
{
    const float testValue{123456.789f};
    const auto tmpVec{mDataPacker.pack(testValue)};
    float testValue2{0.0f};
    const bool result{mDataPacker.unpack(tmpVec, testValue2)};
    ASSERT_EQ(testValue, testValue2);
    ASSERT_TRUE(result);
}

TEST_F(DataPackerTest, testPackUnpackNegativeFloat)
{
    const float testValue{-123456.789f};
    const auto tmpVec{mDataPacker.pack(testValue)};
    float testValue2{0.0f};
    const bool result{mDataPacker.unpack(tmpVec, testValue2)};
    ASSERT_EQ(testValue, testValue2);
    ASSERT_TRUE(result);
}
