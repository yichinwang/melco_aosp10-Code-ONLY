/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "IAuthData.h"
#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace dauth {

class AuthData_test: public ::testing::Test
{
public:
    std::unique_ptr<AuthData> aData;

    AuthData_test()
    {
        aData = std::make_unique<AuthData>();
    }
    ~AuthData_test() {}
    void SetUp() {}
    void TearDown() {}
};

TEST_F(AuthData_test, LoggingL1_NF)
{
    aData->samType = SAMType::LOGGING_L1;
    EXPECT_TRUE(aData->isRelevant("u:r:tpapploggerd:s0"));

    EXPECT_FALSE(aData->isRelevant("u:r:logdogd:s0"));
    EXPECT_FALSE(aData->isRelevant("u:r:systemsettingservice_app:s0"));
    EXPECT_FALSE(aData->isRelevant("u:r:dealermodehmi_app:s0"));
    EXPECT_FALSE(aData->isRelevant("u:r:loggerservice_app:s0"));
    EXPECT_FALSE(aData->isRelevant("u:r:appmanager_app:s0"));
    EXPECT_FALSE(aData->isRelevant("u:r:samservice_app:s0"));
    EXPECT_FALSE(aData->isRelevant("u:r:alexaadapterservice_app:s0"));
}

TEST_F(AuthData_test, LoggingL2_NF)
{
    aData->samType = SAMType::LOGGING_L2;
    EXPECT_TRUE(aData->isRelevant("u:r:logdogd:s0"));
    EXPECT_TRUE(aData->isRelevant("u:r:loggerservice_app:s0"));

    EXPECT_FALSE(aData->isRelevant("u:r:tpapploggerd:s0"));
    EXPECT_FALSE(aData->isRelevant("u:r:systemsettingservice_app:s0"));
    EXPECT_FALSE(aData->isRelevant("u:r:dealermodehmi_app:s0"));
    EXPECT_FALSE(aData->isRelevant("u:r:appmanager_app:s0"));
    EXPECT_FALSE(aData->isRelevant("u:r:samservice_app:s0"));
    EXPECT_FALSE(aData->isRelevant("u:r:alexaadapterservice_app:s0"));
}

TEST_F(AuthData_test, DebuggingL1_NF)
{
    aData->samType = SAMType::DEBUGGING_L1;
    EXPECT_TRUE(aData->isRelevant("u:r:tpapploggerd:s0"));
    EXPECT_TRUE(aData->isRelevant("u:r:systemsettingservice_app:s0"));
    EXPECT_TRUE(aData->isRelevant("u:r:appmanager_app:s0"));
    EXPECT_TRUE(aData->isRelevant("u:r:samservice_app:s0"));
    EXPECT_TRUE(aData->isRelevant("u:r:alexaadapterservice_app:s0"));

    EXPECT_FALSE(aData->isRelevant("u:r:logdogd:s0"));
    EXPECT_FALSE(aData->isRelevant("u:r:dealermodehmi_app:s0"));
    EXPECT_FALSE(aData->isRelevant("u:r:loggerservice_app:s0"));
}

TEST_F(AuthData_test, DebuggingL2_NF)
{
    aData->samType = SAMType::DEBUGGING_L2;
    EXPECT_TRUE(aData->isRelevant("u:r:logdogd:s0"));
    EXPECT_TRUE(aData->isRelevant("u:r:systemsettingservice_app:s0"));
    EXPECT_TRUE(aData->isRelevant("u:r:dealermodehmi_app:s0"));
    EXPECT_TRUE(aData->isRelevant("u:r:loggerservice_app:s0"));
    EXPECT_TRUE(aData->isRelevant("u:r:appmanager_app:s0"));
    EXPECT_TRUE(aData->isRelevant("u:r:samservice_app:s0"));
    EXPECT_TRUE(aData->isRelevant("u:r:alexaadapterservice_app:s0"));

    EXPECT_FALSE(aData->isRelevant("u:r:tpapploggerd:s0"));
}

TEST_F(AuthData_test, InvalidSamType_EF)
{
    EXPECT_FALSE(aData->isRelevant("u:r:logdogd:s0"));
    EXPECT_FALSE(aData->isRelevant("u:r:systemsettingservice_app:s0"));
    EXPECT_FALSE(aData->isRelevant("u:r:dealermodehmi_app:s0"));
    EXPECT_FALSE(aData->isRelevant("u:r:loggerservice_app:s0"));
    EXPECT_FALSE(aData->isRelevant("u:r:appmanager_app:s0"));
    EXPECT_FALSE(aData->isRelevant("u:r:samservice_app:s0"));
    EXPECT_FALSE(aData->isRelevant("u:r:tpapploggerd:s0"));
    EXPECT_FALSE(aData->isRelevant("u:r:alexaadapterservice_app:s0"));
}

} /* namespace dauth */
} /* namespace ahu */
} /* namespace mitsubishielectric */
} /* namespace com */
