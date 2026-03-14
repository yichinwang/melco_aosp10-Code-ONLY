/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "RequestIdGenerator.h"
#include <climits>
#include <gtest/gtest.h>
#include <iostream>

using namespace testing;
using namespace com::mitsubishielectric::ahu::vehicleinfo::lib;

/**
 * Test Fixtures for RequestIdGenerator class
 */
class ReqIdGeneratorTest : public Test {
public:
    ReqIdGeneratorTest() {}

private:
protected:
    void SetUp() override {}

    void TearDown() override {}

    int max_value{10};
    RequestIdGenerator mRequestIdGen;
};

TEST_F(ReqIdGeneratorTest, trigger_all_destructors_for_different_memory_types)
{
    auto reqIdGenerator{std::make_unique<RequestIdGenerator>()};
}

TEST_F(ReqIdGeneratorTest, allocateRequestId)
{
    for (int i = 0; i < max_value; ++i) {
        ASSERT_EQ(mRequestIdGen.allocateRequestId(), i);
    }
}

TEST_F(ReqIdGeneratorTest, allocateRequestIdOverflow)
{
    RequestIdGenerator requestIdGenerator{INT_MAX};
    ASSERT_EQ(requestIdGenerator.allocateRequestId(), INT_MAX);
    ASSERT_EQ(requestIdGenerator.allocateRequestId(), INT_MIN);
}
