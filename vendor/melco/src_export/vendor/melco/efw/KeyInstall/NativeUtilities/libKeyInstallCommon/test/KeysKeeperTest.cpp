/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gtest/gtest.h>
#include <gmock/gmock.h>
#include <memory>

#include "KeysKeeper.h"
#include "KeyInstallCommonLogDog.h"

using namespace com::mitsubishielectric::ahu::libkeyinstallcommon;
using com::mitsubishielectric::ahu::libkeyinstalllogwrapper::LoggerType;

class KeysKeeperTest: public ::testing::Test
{
public:
    void SetUp()
    {   GuardWrapperCommon::getGuard().getLogger()
                ->setType(LoggerType::NONE);
        mKeysKeeper.reset(new KeysKeeper());
    }
    std::unique_ptr<KeysKeeper> mKeysKeeper;

    void initGoodWeather()
    {
        auto callsCounter = 0;
        auto processor = [&](const std::string &) -> std::optional<std::vector<uint8_t>> {
            callsCounter++;
            return std::vector<uint8_t>();
        };
        ASSERT_TRUE(mKeysKeeper->forEachClientWithCache(processor));
        ASSERT_EQ(3, callsCounter);
    }

    void initDefaultGoodWeather()
    {
        auto callsCounter = 0;
        auto processor = [&](const KeyInfo &, std::vector<uint8_t> &) ->
                std::optional<std::vector<uint8_t>> {
            callsCounter++;
            return std::vector<uint8_t>();
        };
        ASSERT_TRUE(mKeysKeeper->forEachClientWithDefaultCache(processor));
        ASSERT_EQ(1, callsCounter);
    }
};


TEST_F(KeysKeeperTest, forEachClient_GoodWeather)
{
    auto callsCounter = 0;
    auto processor = [&](const KeyInfo&) -> bool { callsCounter++; return true; };
    ASSERT_TRUE(mKeysKeeper->forEachClient(processor));
    ASSERT_EQ(3, callsCounter);
}

TEST_F(KeysKeeperTest, forEachClient_ProcessReturnsErrorForSomeKey)
{
    for (int i = 0; i < 3; i++)
    {
        auto callsCounter = 0;
        auto processor = [&](const KeyInfo&) -> bool {
            bool retVal = true;
            if (callsCounter == i)
            {
                retVal = false;
            }
            else
            {
                callsCounter++;
            }
            return retVal;
        };
        ASSERT_FALSE(mKeysKeeper->forEachClient(processor));
        ASSERT_EQ(i, callsCounter);
    }
}

TEST_F(KeysKeeperTest, forEachClientWithCache_GoodWeather)
{
    initGoodWeather();
}

TEST_F(KeysKeeperTest, forEachClientWithCache_ProcessReturnsErrorForSomeKey)
{
    for (int i = 0; i < 3; i++)
    {
        auto callsCounter = 0;
        auto processor = [&](const std::string &) -> std::optional<std::vector<uint8_t>> {
            std::optional<std::vector<uint8_t>> retVal = std::vector<uint8_t>();
            if (callsCounter == i)
            {
                retVal = std::nullopt;
            }
            else
            {
                callsCounter++;
            }
            return retVal;
        };
        ASSERT_FALSE(mKeysKeeper->forEachClientWithCache(processor));
        ASSERT_EQ(i, callsCounter);
    }
}

TEST_F(KeysKeeperTest, forEachClientWithDefaultCache_GoodWeather)
{
    initDefaultGoodWeather();
}

TEST_F(KeysKeeperTest, forEachClientWithDefaultCache_ProcessReturnsErrorForSomeKey)
{
    for (int i = 0; i < 1; i++)
    {
        auto callsCounter = 0;
        auto processor = [&](const KeyInfo &, std::vector<uint8_t> &) ->
                std::optional<std::vector<uint8_t>> {
            std::optional<std::vector<uint8_t>> retVal = std::vector<uint8_t>();
            if (callsCounter == i)
            {
                retVal = std::nullopt;
            }
            else
            {
                callsCounter++;
            }
            return retVal;
        };
        ASSERT_FALSE(mKeysKeeper->forEachClientWithDefaultCache(processor));
        ASSERT_EQ(i, callsCounter);
    }
}

TEST_F(KeysKeeperTest, getClientBlob_GoodWeather)
{
    auto clientNames = {
        "com.mitsubishielectric.ahu.appservice.smartprojection",
        "com.mitsubishielectric.ahu.appservice.personalaccountservice",
        "u:r:logdogd:s0",
        "com.mitsubishielectric.ahu.appservice.fotaupdateservice",
        "com.mitsubishielectric.ahu.appservice.ota.google",
        "com.mitsubishielectric.ahu.appservice.ota.rb",
    };
    initGoodWeather();
    for (const auto &clientName : clientNames)
    {
        ASSERT_NE(std::nullopt, mKeysKeeper->getClientBlob(clientName));
    }
}

TEST_F(KeysKeeperTest, getClientBlob_UnknownClient)
{
    auto clientName{"com.client.unknown"};
    initGoodWeather();
    ASSERT_EQ(std::nullopt, mKeysKeeper->getClientBlob(clientName));
}

TEST_F(KeysKeeperTest, getDefaultClientBlob_GoodWeather)
{
    auto clientNames = {
        "u:r:logdogd:s0",
    };
    initDefaultGoodWeather();
    for (const auto &clientName : clientNames)
    {
        ASSERT_NE(std::nullopt, mKeysKeeper->getDefaultClientBlob(clientName));
    }
}

TEST_F(KeysKeeperTest, getDefaultClientBlob_UnknownClient)
{
    auto clientName{"com.client.unknown"};
    initDefaultGoodWeather();
    ASSERT_EQ(std::nullopt, mKeysKeeper->getDefaultClientBlob(clientName));
}

TEST_F(KeysKeeperTest, validateKeyBlob_GoodWeather)
{
    auto keyNames = {
        "AndroidAuto",
        "Logdog",
        "SWDL",
    };
    ValidationStatus validationStatus;
    for (const auto &keyName : keyNames)
    {
        validationStatus = mKeysKeeper->validateKeyBlob(
                    keyName, [](const KeyInfo &) -> ValidationStatus {
            return ValidationStatus::PROVIDED_KEY_VALID;
        });
        ASSERT_TRUE((validationStatus == ValidationStatus::PROVIDED_KEY_VALID)
                    || (validationStatus == ValidationStatus::ALL_KEYS_VALID));
    }
    ASSERT_EQ(ValidationStatus::ALL_KEYS_VALID, validationStatus);
}

TEST_F(KeysKeeperTest, validateKeyBlob_ValidationError)
{
    auto keyNames = {
        "AndroidAuto",
        "Logdog",
        "SWDL",
    };
    ValidationStatus validationStatus;
    for (const auto &keyName : keyNames)
    {
        validationStatus = mKeysKeeper->validateKeyBlob(
                    keyName, [](const KeyInfo &) -> ValidationStatus {
            return ValidationStatus::PROVIDED_KEY_INVALID;
        });
        ASSERT_EQ(ValidationStatus::PROVIDED_KEY_INVALID, validationStatus);
    }
    ASSERT_EQ(ValidationStatus::PROVIDED_KEY_INVALID, validationStatus);
}

TEST_F(KeysKeeperTest, validateKeyBlob_WrongKey)
{
    auto keyName{"WrongKey"};
    auto validationStatus = mKeysKeeper->validateKeyBlob(
                keyName, [](const KeyInfo &) -> ValidationStatus {
        return ValidationStatus::PROVIDED_KEY_VALID;
    });
    ASSERT_EQ(ValidationStatus::PROVIDED_KEY_NOT_FOUND, validationStatus);
}

