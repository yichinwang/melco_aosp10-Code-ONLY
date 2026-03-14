/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
#include <map>
#include "MelcoCertProviderTypes.h"
#include "ConfigManager.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace mcp {
namespace {

const std::map<ConfigType, std::tuple<const char*, const char*, StrCheckType, CertRevocCheckType>>
    configParametersMap {
    {ConfigType::SAM,
        {"/odm/etc/meaa_cert_store/cfgs/sam.cfg",
         "/odm/etc/meaa_cert_store/oem_cert_tree",
         StrCheckType::STRING_COMPARE,
         CertRevocCheckType::CRL_CHECK_STORAGE}
    },
    {ConfigType::FOTA_MCPU,
        {"/odm/etc/meaa_cert_store/cfgs/fota_mcpu.cfg",
         "/odm/etc/meaa_cert_store/oem_cert_tree",
          StrCheckType::STRING_COMPARE,
          CertRevocCheckType::CRL_CHECK_STORAGE}
    },
    {ConfigType::FOTA_VCPU,
        {"/odm/etc/meaa_cert_store/cfgs/fota_vcpu.cfg",
         "/odm/etc/meaa_cert_store/oem_cert_tree",
         StrCheckType::STRING_COMPARE,
         CertRevocCheckType::CRL_CHECK_STORAGE}
    },
    {ConfigType::ECU,
        {"/odm/etc/meaa_cert_store/cfgs/ecu.cfg",
         "/odm/etc/meaa_cert_store/ecu_chain",
         StrCheckType::REGEXP,
         CertRevocCheckType::CRL_CHECK_DOWNLOAD}
    },
    {ConfigType::SECOND_PARTY,
        {"/odm/etc/meaa_cert_store/cfgs/2nd_party.cfg",
         "/odm/etc/meaa_cert_store/oem_cert_tree",
          StrCheckType::REGEXP,
          CertRevocCheckType::CRL_CHECK_STORAGE}
    },
};

template <std::size_t I, typename T = std::string> T getParam(ConfigType cfg)
{
    T retVal{};
    auto configIt = configParametersMap.find(cfg);
    if (configIt != configParametersMap.end())
    {
        retVal = std::get<I>(configIt->second);
    }
    return retVal;
}

}

ConfigManager::ConfigManager(ConfigType config)
{
    mCfg = config;
}

CertRevocCheckType ConfigManager::getCertRevocationCheckType() const
{
    return getParam<3, CertRevocCheckType>(mCfg);
}

std::string ConfigManager::getCertStorePath() const
{
    return getParam<1>(mCfg);
}

std::string ConfigManager::getConfigFilePath() const
{
    return getParam<0>(mCfg);
}

StrCheckType ConfigManager::getStrCheckType() const
{
    return getParam<2, StrCheckType>(mCfg);
}

} // namespace mcp
} // namespace ahu
} // namespace mitsubishielectric
} // namespace com

