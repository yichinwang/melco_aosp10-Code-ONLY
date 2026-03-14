/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gtest/gtest.h>
#include <gmock/gmock.h>

#include "MelcoCertProviderTypes.h"
#include "ConfigManager.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace mcp {

using ::testing::SetArgReferee;
using ::testing::AtLeast;
using ::testing::Return;
using ::testing::ByMove;
using ::testing::DoAll;
using ::testing::_;

class ConfigManagerTest: public ::testing::Test
{
public:
    ConfigManagerTest()
    {
    }

    ~ConfigManagerTest()
    {
    }

    void SetUp()
    {
    }

    void TearDown()
    {
    }
};

TEST_F(ConfigManagerTest, fotaMcpuTest)
{
    ConfigManager cfgMng(ConfigType::FOTA_MCPU);
    EXPECT_EQ(StrCheckType::STRING_COMPARE, cfgMng.getStrCheckType());
    EXPECT_EQ(CertRevocCheckType::CRL_CHECK_STORAGE, cfgMng.getCertRevocationCheckType());
    EXPECT_EQ("/odm/etc/meaa_cert_store/oem_cert_tree", cfgMng.getCertStorePath());
    EXPECT_EQ("/odm/etc/meaa_cert_store/cfgs/fota_mcpu.cfg", cfgMng.getConfigFilePath());
}

TEST_F(ConfigManagerTest, fotaVcpuTest)
{
    ConfigManager cfgMng(ConfigType::FOTA_VCPU);
    EXPECT_EQ(StrCheckType::STRING_COMPARE, cfgMng.getStrCheckType());
    EXPECT_EQ(CertRevocCheckType::CRL_CHECK_STORAGE, cfgMng.getCertRevocationCheckType());
    EXPECT_EQ("/odm/etc/meaa_cert_store/oem_cert_tree", cfgMng.getCertStorePath());
    EXPECT_EQ("/odm/etc/meaa_cert_store/cfgs/fota_vcpu.cfg", cfgMng.getConfigFilePath());
}

TEST_F(ConfigManagerTest, dauthTest)
{
    ConfigManager cfgMng(ConfigType::SAM);
    EXPECT_EQ(StrCheckType::STRING_COMPARE, cfgMng.getStrCheckType());
    EXPECT_EQ(CertRevocCheckType::CRL_CHECK_STORAGE, cfgMng.getCertRevocationCheckType());
    EXPECT_EQ("/odm/etc/meaa_cert_store/oem_cert_tree", cfgMng.getCertStorePath());
    EXPECT_EQ("/odm/etc/meaa_cert_store/cfgs/sam.cfg", cfgMng.getConfigFilePath());
}

TEST_F(ConfigManagerTest, negativTest)
{
    ConfigManager cfgMng((ConfigType)10);
    cfgMng.getStrCheckType();
    cfgMng.getCertRevocationCheckType();
    EXPECT_EQ("", cfgMng.getCertStorePath());
    EXPECT_EQ("", cfgMng.getConfigFilePath());
}

}
}
}
}
