/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ConfigPathProviderFactory.h"
#include "ConfigMsgLoggerWrapper.h"
#include "FnumConfigPathProvider.h"
#include "MockConfigMsgLoggerWrapper.h"
#include "MockIConfigPathTypeChecker.h"
#include "MockIFileSystem.h"
#include "MockIVehicleLineConfStateChecker.h"
#include "MockIVehicleLineProvider.h"
#include "MockIVehicleModelProvider.h"
#include "PnetVehicleLineConfigPathProvider.h"
#include "VehicleLineConfigPathProvider.h"
#include "VehicleModelConfigPathProvider.h"

#include <gmock/gmock.h>
#include <gtest/gtest.h>

#include <memory>

using ::testing::NiceMock;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

class ConfigPathProviderFactoryTest : public ::testing::Test {
public:
    ConfigPathProviderFactoryTest()
        : mConfigPathProviderFactory{mMockIFileSystem,
                                     mMockIVehicleModelProvider,
                                     mMockIVehicleLineProvider,
                                     mMockIVehicleLineConfStateChecker,
                                     mMockIConfigPathTypeChecker,
                                     mConfigMsgLoggerWrapperMock}
    {
    }

protected:
    NiceMock<MockIFileSystem> mMockIFileSystem;
    NiceMock<MockIVehicleModelProvider> mMockIVehicleModelProvider;
    NiceMock<MockIVehicleLineProvider> mMockIVehicleLineProvider;
    NiceMock<MockIVehicleLineConfStateChecker> mMockIVehicleLineConfStateChecker;
    NiceMock<MockIConfigPathTypeChecker> mMockIConfigPathTypeChecker;
    NiceMock<MockConfigMsgLoggerWrapper> mConfigMsgLoggerWrapperMock;

    ConfigPathProviderFactory mConfigPathProviderFactory;
};

TEST_F(ConfigPathProviderFactoryTest, trigger_all_destructors_for_different_memory_types)
{
    auto configPathProviderFactory{std::make_unique<ConfigPathProviderFactory>(
        mMockIFileSystem, mMockIVehicleModelProvider, mMockIVehicleLineProvider,
        mMockIVehicleLineConfStateChecker, mMockIConfigPathTypeChecker,
        mConfigMsgLoggerWrapperMock)};
}

TEST_F(ConfigPathProviderFactoryTest, make_VehicleModelConfigPathProvider)
{
    auto configPathProvider =
        mConfigPathProviderFactory.makeConfigPathProvider(ConfigPathProviderId::ByVehicleModel);

    auto vehicleModelConfigPathProvider =
        dynamic_cast<VehicleModelConfigPathProvider*>(configPathProvider.get());

    ASSERT_TRUE(vehicleModelConfigPathProvider != nullptr);
}

TEST_F(ConfigPathProviderFactoryTest, make_VehicleLineConfigPathProvider)
{
    auto configPathProvider =
        mConfigPathProviderFactory.makeConfigPathProvider(ConfigPathProviderId::ByVehicleLine);

    auto vehicleLineConfigPathProvider =
        dynamic_cast<VehicleLineConfigPathProvider*>(configPathProvider.get());

    ASSERT_TRUE(vehicleLineConfigPathProvider != nullptr);
}

TEST_F(ConfigPathProviderFactoryTest, make_PnetVehicleLineConfigPathProvider)
{
    auto configPathProvider =
        mConfigPathProviderFactory.makeConfigPathProvider(ConfigPathProviderId::ByPnetVehicleLine);

    auto pnetVehicleLineConfigPathProvider =
        dynamic_cast<PnetVehicleLineConfigPathProvider*>(configPathProvider.get());

    ASSERT_TRUE(pnetVehicleLineConfigPathProvider != nullptr);
}

TEST_F(ConfigPathProviderFactoryTest, make_FnumConfigPathProvider)
{
    auto configPathProvider =
        mConfigPathProviderFactory.makeConfigPathProvider(ConfigPathProviderId::ByFnum);

    auto fnumConfigPathProvider = dynamic_cast<FnumConfigPathProvider*>(configPathProvider.get());

    ASSERT_TRUE(fnumConfigPathProvider != nullptr);
}

TEST_F(ConfigPathProviderFactoryTest, must_return_nullptr_if_invalid_provider_id_requested)
{
    auto configPathProvider =
        mConfigPathProviderFactory.makeConfigPathProvider((ConfigPathProviderId)42);

    ASSERT_TRUE(configPathProvider == nullptr);
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
