/*
 * COPYRIGHT (C) 2023 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#ifdef private
#undef private
#endif

#include <gtest/gtest.h>

#include <limits>

#include "CoverityUtil.h"

namespace
{

using mitsubishielectric::ahu::logdogdaemon::coverity::summUInt_s;
using mitsubishielectric::ahu::logdogdaemon::coverity::subUInt_s;
using mitsubishielectric::ahu::logdogdaemon::coverity::xorUChar_s;
using mitsubishielectric::ahu::logdogdaemon::coverity::summStringSizeType_s;
using mitsubishielectric::ahu::logdogdaemon::coverity::summInt_s;

#define SETUP_VARS_LRR(lval, rval, res)  \
lhs = lval;  \
rhs = rval;  \
expectedRes = res


class CoverityUtilTest : public ::testing::Test
{
protected:
    void SetUp() override
    {
    }
    void TearDown() override
    {
    }
};

TEST_F(CoverityUtilTest, test_summUInt_s)
{
    unsigned int lhs = 0U;
    unsigned int rhs = 0U;
    unsigned int expectedRes = 0U;

    SETUP_VARS_LRR(0U, 0U, 0U);
    ASSERT_EQ(expectedRes, summUInt_s(lhs, rhs));

    SETUP_VARS_LRR(0U, 1U, 1U);
    ASSERT_EQ(expectedRes, summUInt_s(lhs, rhs));

    SETUP_VARS_LRR(1U, 0U, 1U);
    ASSERT_EQ(expectedRes, summUInt_s(lhs, rhs));

    SETUP_VARS_LRR(std::numeric_limits<unsigned int>::max(), 0U,
        std::numeric_limits<unsigned int>::max());
    ASSERT_EQ(expectedRes, summUInt_s(lhs, rhs));

    SETUP_VARS_LRR(0U, std::numeric_limits<unsigned int>::max(),
        std::numeric_limits<unsigned int>::max());
    ASSERT_EQ(expectedRes, summUInt_s(lhs, rhs));

    SETUP_VARS_LRR(std::numeric_limits<unsigned int>::max(), 1U,
        std::numeric_limits<unsigned int>::max());
    ASSERT_EQ(expectedRes, summUInt_s(lhs, rhs));

    SETUP_VARS_LRR(1U, std::numeric_limits<unsigned int>::max(),
        std::numeric_limits<unsigned int>::max());
    ASSERT_EQ(expectedRes, summUInt_s(lhs, rhs));

    SETUP_VARS_LRR(std::numeric_limits<unsigned int>::max(),
        std::numeric_limits<unsigned int>::max(),
        std::numeric_limits<unsigned int>::max());
    ASSERT_EQ(expectedRes, summUInt_s(lhs, rhs));

    SETUP_VARS_LRR(std::numeric_limits<unsigned int>::max() / 2,
        (std::numeric_limits<unsigned int>::max() / 2) + 1,
        std::numeric_limits<unsigned int>::max());
    ASSERT_EQ(expectedRes, summUInt_s(lhs, rhs));

    SETUP_VARS_LRR((std::numeric_limits<unsigned int>::max() / 2) + 1,
        (std::numeric_limits<unsigned int>::max() / 2) + 1,
        std::numeric_limits<unsigned int>::max());
    ASSERT_EQ(expectedRes, summUInt_s(lhs, rhs));
}

TEST_F(CoverityUtilTest, test_subUInt_s)
{
    unsigned int lhs = 0U;
    unsigned int rhs = 0U;
    unsigned int expectedRes = 0U;

    SETUP_VARS_LRR(0U, 0U, 0U);
    ASSERT_EQ(expectedRes, subUInt_s(lhs, rhs));

    SETUP_VARS_LRR(1U, 0U, 1U);
    ASSERT_EQ(expectedRes, subUInt_s(lhs, rhs));

    SETUP_VARS_LRR(0U, 1U, 0U);
    ASSERT_EQ(expectedRes, subUInt_s(lhs, rhs));

    SETUP_VARS_LRR(1U, 1U, 0U);
    ASSERT_EQ(expectedRes, subUInt_s(lhs, rhs));

    SETUP_VARS_LRR(10U, 1U, 9U);
    ASSERT_EQ(expectedRes, subUInt_s(lhs, rhs));

    SETUP_VARS_LRR(1U, 10U, 0U);
    ASSERT_EQ(expectedRes, subUInt_s(lhs, rhs));

    SETUP_VARS_LRR(0U, std::numeric_limits<unsigned int>::max(), 0U);
    ASSERT_EQ(expectedRes, subUInt_s(lhs, rhs));

    SETUP_VARS_LRR(std::numeric_limits<unsigned int>::max(), 0U,
        std::numeric_limits<unsigned int>::max());
    ASSERT_EQ(expectedRes, subUInt_s(lhs, rhs));

    SETUP_VARS_LRR(std::numeric_limits<unsigned int>::max(),
        std::numeric_limits<unsigned int>::max(), 0U);
    ASSERT_EQ(expectedRes, subUInt_s(lhs, rhs));

    SETUP_VARS_LRR(std::numeric_limits<unsigned int>::max() - 1,
        std::numeric_limits<unsigned int>::max(), 0U);
    ASSERT_EQ(expectedRes, subUInt_s(lhs, rhs));

    SETUP_VARS_LRR(std::numeric_limits<unsigned int>::max(),
        std::numeric_limits<unsigned int>::max() - 1U, 1U);
    ASSERT_EQ(expectedRes, subUInt_s(lhs, rhs));

    SETUP_VARS_LRR(std::numeric_limits<unsigned int>::max() / 2,
        std::numeric_limits<unsigned int>::max() / 2, 0U);
    ASSERT_EQ(expectedRes, subUInt_s(lhs, rhs));
}

TEST_F(CoverityUtilTest, test_xorUChar_s)
{
    unsigned char lhs = 0U;
    unsigned int rhs = 0U;
    unsigned char expectedRes = 0U;

    SETUP_VARS_LRR(0U, 0U, 0U);
    ASSERT_EQ(expectedRes, xorUChar_s(lhs, rhs));

    SETUP_VARS_LRR(1U, 0U, 1U);
    ASSERT_EQ(expectedRes, xorUChar_s(lhs, rhs));

    SETUP_VARS_LRR(0U, 1U, 1U);
    ASSERT_EQ(expectedRes, xorUChar_s(lhs, rhs));

    SETUP_VARS_LRR(1U, 1U, 0U);
    ASSERT_EQ(expectedRes, xorUChar_s(lhs, rhs));

    SETUP_VARS_LRR(0U, std::numeric_limits<unsigned char>::max(),
        std::numeric_limits<unsigned char>::max());
    ASSERT_EQ(expectedRes, xorUChar_s(lhs, rhs));

    SETUP_VARS_LRR(0U, std::numeric_limits<unsigned int>::max(),
        std::numeric_limits<unsigned char>::max());
    ASSERT_EQ(expectedRes, xorUChar_s(lhs, rhs));

    SETUP_VARS_LRR(std::numeric_limits<unsigned char>::max(), 0U,
        std::numeric_limits<unsigned char>::max());
    ASSERT_EQ(expectedRes, xorUChar_s(lhs, rhs));

    SETUP_VARS_LRR(std::numeric_limits<unsigned char>::max(),
        std::numeric_limits<unsigned char>::max(), 0U);
    ASSERT_EQ(expectedRes, xorUChar_s(lhs, rhs));

    SETUP_VARS_LRR(std::numeric_limits<unsigned char>::max(),
        std::numeric_limits<unsigned int>::max(), 0U);
    ASSERT_EQ(expectedRes, xorUChar_s(lhs, rhs));

    SETUP_VARS_LRR(std::numeric_limits<unsigned char>::max(),
        1U, std::numeric_limits<unsigned char>::max() - 1U);
    ASSERT_EQ(expectedRes, xorUChar_s(lhs, rhs));

    SETUP_VARS_LRR(std::numeric_limits<unsigned char>::max(),
        3U, std::numeric_limits<unsigned char>::max() - 3U);
    ASSERT_EQ(expectedRes, xorUChar_s(lhs, rhs));

    SETUP_VARS_LRR(3U, 7U, 4U);
    ASSERT_EQ(expectedRes, xorUChar_s(lhs, rhs));

    SETUP_VARS_LRR(std::numeric_limits<unsigned char>::max(),
        ~std::numeric_limits<unsigned char>::max(), std::numeric_limits<unsigned char>::max());
    ASSERT_EQ(expectedRes, xorUChar_s(lhs, rhs));

}

TEST_F(CoverityUtilTest, test_summStringSizeType_s)
{
    std::string::size_type lhs = 0U;
    std::string::size_type rhs = 0U;
    std::string::size_type expectedRes = 0U;

    SETUP_VARS_LRR(0U, 0U, 0U);
    ASSERT_EQ(expectedRes, summStringSizeType_s(lhs, rhs));

    SETUP_VARS_LRR(0U, 1U, 1U);
    ASSERT_EQ(expectedRes, summStringSizeType_s(lhs, rhs));

    SETUP_VARS_LRR(1U, 0U, 1U);
    ASSERT_EQ(expectedRes, summStringSizeType_s(lhs, rhs));

    SETUP_VARS_LRR(std::numeric_limits<std::string::size_type>::max(), 0U,
        std::numeric_limits<std::string::size_type>::max());
    ASSERT_EQ(expectedRes, summStringSizeType_s(lhs, rhs));

    SETUP_VARS_LRR(0U, std::numeric_limits<std::string::size_type>::max(),
        std::numeric_limits<std::string::size_type>::max());
    ASSERT_EQ(expectedRes, summStringSizeType_s(lhs, rhs));

    SETUP_VARS_LRR(std::numeric_limits<std::string::size_type>::max(), 1U,
        std::numeric_limits<std::string::size_type>::max());
    ASSERT_EQ(expectedRes, summStringSizeType_s(lhs, rhs));

    SETUP_VARS_LRR(1U, std::numeric_limits<std::string::size_type>::max(),
        std::numeric_limits<std::string::size_type>::max());
    ASSERT_EQ(expectedRes, summStringSizeType_s(lhs, rhs));

    SETUP_VARS_LRR(std::numeric_limits<std::string::size_type>::max(),
        std::numeric_limits<std::string::size_type>::max(),
        std::numeric_limits<std::string::size_type>::max());
    ASSERT_EQ(expectedRes, summStringSizeType_s(lhs, rhs));

    SETUP_VARS_LRR(std::numeric_limits<std::string::size_type>::max() / 2,
        (std::numeric_limits<std::string::size_type>::max() / 2) + 1,
        std::numeric_limits<std::string::size_type>::max());
    ASSERT_EQ(expectedRes, summStringSizeType_s(lhs, rhs));

    SETUP_VARS_LRR((std::numeric_limits<std::string::size_type>::max() / 2) + 1,
        (std::numeric_limits<std::string::size_type>::max() / 2) + 1,
        std::numeric_limits<std::string::size_type>::max());
    ASSERT_EQ(expectedRes, summStringSizeType_s(lhs, rhs));
}

TEST_F(CoverityUtilTest, test_summInt_s)
{
    int lhs = 0;
    int rhs = 0;
    int expectedRes = 0;

    SETUP_VARS_LRR(0, 0, 0);
    ASSERT_EQ(expectedRes, summInt_s(lhs, rhs));

    SETUP_VARS_LRR(0, 1, 1);
    ASSERT_EQ(expectedRes, summInt_s(lhs, rhs));

    SETUP_VARS_LRR(1, 0, 1);
    ASSERT_EQ(expectedRes, summInt_s(lhs, rhs));

    SETUP_VARS_LRR(0, -1, -1);
    ASSERT_EQ(expectedRes, summInt_s(lhs, rhs));

    SETUP_VARS_LRR(-1, 0, -1);
    ASSERT_EQ(expectedRes, summInt_s(lhs, rhs));

    SETUP_VARS_LRR(-1, -1, -2);
    ASSERT_EQ(expectedRes, summInt_s(lhs, rhs));

    SETUP_VARS_LRR(std::numeric_limits<int>::max(), 0,
        std::numeric_limits<int>::max());
    ASSERT_EQ(expectedRes, summInt_s(lhs, rhs));

    SETUP_VARS_LRR(0, std::numeric_limits<int>::max(),
        std::numeric_limits<int>::max());
    ASSERT_EQ(expectedRes, summInt_s(lhs, rhs));

    SETUP_VARS_LRR(std::numeric_limits<int>::max(), 1,
        std::numeric_limits<int>::max());
    ASSERT_EQ(expectedRes, summInt_s(lhs, rhs));

    SETUP_VARS_LRR(std::numeric_limits<int>::max(), -1,
        std::numeric_limits<int>::max() - 1);
    ASSERT_EQ(expectedRes, summInt_s(lhs, rhs));

    SETUP_VARS_LRR(std::numeric_limits<int>::max(), std::numeric_limits<int>::max(),
        std::numeric_limits<int>::max());
    ASSERT_EQ(expectedRes, summInt_s(lhs, rhs));

    SETUP_VARS_LRR(std::numeric_limits<int>::min(), 0,
        std::numeric_limits<int>::min());
    ASSERT_EQ(expectedRes, summInt_s(lhs, rhs));

    SETUP_VARS_LRR(0, std::numeric_limits<int>::min(),
        std::numeric_limits<int>::min());
    ASSERT_EQ(expectedRes, summInt_s(lhs, rhs));

    SETUP_VARS_LRR(std::numeric_limits<int>::min(), 1,
        std::numeric_limits<int>::min() + 1);
    ASSERT_EQ(expectedRes, summInt_s(lhs, rhs));

    SETUP_VARS_LRR(std::numeric_limits<int>::min(), -1,
        std::numeric_limits<int>::min());
    ASSERT_EQ(expectedRes, summInt_s(lhs, rhs));

    SETUP_VARS_LRR(std::numeric_limits<int>::min(), std::numeric_limits<int>::min(),
        std::numeric_limits<int>::min());
    ASSERT_EQ(expectedRes, summInt_s(lhs, rhs));

    SETUP_VARS_LRR(std::numeric_limits<int>::max() / 2,
        (std::numeric_limits<int>::max() / 2) + 1,
        std::numeric_limits<int>::max());
    ASSERT_EQ(expectedRes, summInt_s(lhs, rhs));

    SETUP_VARS_LRR(std::numeric_limits<int>::max() / 2,
        (std::numeric_limits<int>::max() / 2),
        std::numeric_limits<int>::max() - 1);
    ASSERT_EQ(expectedRes, summInt_s(lhs, rhs));

    SETUP_VARS_LRR((std::numeric_limits<int>::max() / 2) + 1,
        (std::numeric_limits<int>::max() / 2) + 1,
        std::numeric_limits<int>::max());
    ASSERT_EQ(expectedRes, summInt_s(lhs, rhs));

    SETUP_VARS_LRR(std::numeric_limits<int>::min(), std::numeric_limits<int>::max(), -1);
    ASSERT_EQ(expectedRes, summInt_s(lhs, rhs));

    SETUP_VARS_LRR(std::numeric_limits<int>::max(), std::numeric_limits<int>::min(), -1);
    ASSERT_EQ(expectedRes, summInt_s(lhs, rhs));

    SETUP_VARS_LRR(std::numeric_limits<int>::min() / 2,
        (std::numeric_limits<int>::min() / 2),
        std::numeric_limits<int>::min());
    ASSERT_EQ(expectedRes, summInt_s(lhs, rhs));

    SETUP_VARS_LRR(std::numeric_limits<int>::min() / 2,
        (std::numeric_limits<int>::min() / 2) - 1,
        std::numeric_limits<int>::min());
    ASSERT_EQ(expectedRes, summInt_s(lhs, rhs));

    SETUP_VARS_LRR(std::numeric_limits<int>::min() / 2,
        (std::numeric_limits<int>::min() / 2) + 1,
        std::numeric_limits<int>::min() + 1);
    ASSERT_EQ(expectedRes, summInt_s(lhs, rhs));
}
}
