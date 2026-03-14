/*
 * COPYRIGHT (C) 2023 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ConfigProvider/AutomaticModeChecker.h"
#include <gtest/gtest.h>

namespace com::mitsubishielectric::ahu::normalrvc {

class AutomaticModeCheckerTest : public ::testing::Test {
protected:
};

TEST_F(AutomaticModeCheckerTest, CVADAS)
{
    AutomaticModeChecker automaticModeChecker(CamType::CT_CVADAS);

    EXPECT_TRUE(automaticModeChecker.check(CarlineType::CL_DT25));
    EXPECT_FALSE(automaticModeChecker.check(CarlineType::CL_DT));
    EXPECT_FALSE(automaticModeChecker.check(CarlineType::CL_DS));
    EXPECT_FALSE(automaticModeChecker.check(CarlineType::CL_D2));
    EXPECT_FALSE(automaticModeChecker.check(CarlineType::CL_DJ));
    EXPECT_FALSE(automaticModeChecker.check(CarlineType::CL_DD));
    EXPECT_FALSE(automaticModeChecker.check(CarlineType::CL_DF));
    EXPECT_FALSE(automaticModeChecker.check(CarlineType::CL_DP));
    EXPECT_FALSE(automaticModeChecker.check(CarlineType::CL_RU));
    EXPECT_FALSE(automaticModeChecker.check(CarlineType::CL_WL));
}

TEST_F(AutomaticModeCheckerTest, DRVC)
{
    AutomaticModeChecker automaticModeChecker(CamType::CT_DRVC);

    EXPECT_TRUE(automaticModeChecker.check(CarlineType::CL_DT25));
    EXPECT_TRUE(automaticModeChecker.check(CarlineType::CL_DT));
    EXPECT_FALSE(automaticModeChecker.check(CarlineType::CL_DS));
    EXPECT_TRUE(automaticModeChecker.check(CarlineType::CL_D2));
    EXPECT_TRUE(automaticModeChecker.check(CarlineType::CL_DJ));
    EXPECT_TRUE(automaticModeChecker.check(CarlineType::CL_DD));
    EXPECT_TRUE(automaticModeChecker.check(CarlineType::CL_DF));
    EXPECT_TRUE(automaticModeChecker.check(CarlineType::CL_DP));
}

TEST_F(AutomaticModeCheckerTest, ARVC)
{
    AutomaticModeChecker automaticModeChecker(CamType::CT_ARVC);

    EXPECT_FALSE(automaticModeChecker.check(CarlineType::CL_DT25));
    EXPECT_FALSE(automaticModeChecker.check(CarlineType::CL_DT));
    EXPECT_TRUE(automaticModeChecker.check(CarlineType::CL_DS));
    EXPECT_TRUE(automaticModeChecker.check(CarlineType::CL_RU));
    EXPECT_TRUE(automaticModeChecker.check(CarlineType::CL_D2));
    EXPECT_TRUE(automaticModeChecker.check(CarlineType::CL_DJ));
    EXPECT_TRUE(automaticModeChecker.check(CarlineType::CL_DD));
    EXPECT_TRUE(automaticModeChecker.check(CarlineType::CL_DF));
    EXPECT_TRUE(automaticModeChecker.check(CarlineType::CL_DP));
}

TEST_F(AutomaticModeCheckerTest, TRSC_RVCM)
{
    AutomaticModeChecker automaticModeChecker(CamType::CT_TRSC_RVCM);

    EXPECT_TRUE(automaticModeChecker.check(CarlineType::CL_DT25));
    EXPECT_TRUE(automaticModeChecker.check(CarlineType::CL_DT));
}

TEST_F(AutomaticModeCheckerTest, SVC)
{
    AutomaticModeChecker automaticModeChecker(CamType::CT_SVC);

    EXPECT_TRUE(automaticModeChecker.check(CarlineType::CL_DT));
    EXPECT_FALSE(automaticModeChecker.check(CarlineType::CL_DT25));
}

TEST_F(AutomaticModeCheckerTest, WrongCarline)
{
    AutomaticModeChecker automaticModeChecker(CamType::CT_CVADAS);

    EXPECT_FALSE(automaticModeChecker.check(CarlineType::CL_UNDEFINED));
}

}  // namespace com::mitsubishielectric::ahu::normalrvc
