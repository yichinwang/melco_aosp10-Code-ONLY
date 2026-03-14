/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "MockIVehicleConfigReaderHolder.h"

using ::testing::NaggyMock;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

class MockIVehicleConfigReaderHolder : public vehicleconfig::IVehicleConfigReader {
    std::shared_ptr<vehicleconfig::IVehicleConfigReader> mpMock_VehicleConfigReader;
    NaggyMock<vehicleconfig::mock_VehicleConfigReader> mDefaultMock_VehicleConfigReader;

public:
    MockIVehicleConfigReaderHolder(
        std::shared_ptr<vehicleconfig::IVehicleConfigReader> mockVehicleConfigReader)
        : mpMock_VehicleConfigReader{mockVehicleConfigReader}
    {
    }

    int getByte(const std::string& key, uint8_t& value) const override
    {
        if (mpMock_VehicleConfigReader)
            return mpMock_VehicleConfigReader->getByte(key, value);
        return mDefaultMock_VehicleConfigReader.getByte(key, value);
    }

    int getInt(const std::string& key, int32_t& value) const override
    {
        if (mpMock_VehicleConfigReader)
            return mpMock_VehicleConfigReader->getInt(key, value);
        return mDefaultMock_VehicleConfigReader.getInt(key, value);
    }

    int getString(const std::string& key, std::string& value) const override
    {
        if (mpMock_VehicleConfigReader)
            return mpMock_VehicleConfigReader->getString(key, value);
        return mDefaultMock_VehicleConfigReader.getString(key, value);
    }

    int getByteArray(const std::string& key, uint8_t* value) const override
    {
        if (mpMock_VehicleConfigReader)
            return mpMock_VehicleConfigReader->getByteArray(key, value);
        return mDefaultMock_VehicleConfigReader.getByteArray(key, value);
    }

    int getByteArray(const std::string& key, std::vector<uint8_t>& value) const override
    {
        if (mpMock_VehicleConfigReader)
            return mpMock_VehicleConfigReader->getByteArray(key, value);
        return mDefaultMock_VehicleConfigReader.getByteArray(key, value);
    }

    int getValueSizeInBytes(const std::string& key, size_t& value) const override
    {
        if (mpMock_VehicleConfigReader)
            return mpMock_VehicleConfigReader->getValueSizeInBytes(key, value);
        return mDefaultMock_VehicleConfigReader.getValueSizeInBytes(key, value);
    }

    int getAllKeys(std::vector<vehicleconfig::KeyInfo>& keys) const override
    {
        if (mpMock_VehicleConfigReader)
            return mpMock_VehicleConfigReader->getAllKeys(keys);
        return mDefaultMock_VehicleConfigReader.getAllKeys(keys);
    }
};

static std::weak_ptr<vehicleconfig::mock_VehicleConfigReader> spMockIVehicleConfigReader;

std::shared_ptr<vehicleconfig::mock_VehicleConfigReader> getMockVehicleConfigReaderPtr()
{
    auto mockPtr{spMockIVehicleConfigReader.lock()};
    if (mockPtr == nullptr) {
        mockPtr = std::make_shared<vehicleconfig::mock_VehicleConfigReader>();
        spMockIVehicleConfigReader = mockPtr;
    }
    return mockPtr;
}

}  // namespace normalrvc

std::unique_ptr<vehicleconfig::IVehicleConfigReader> vehicleconfig::IVehicleConfigReader::create()
{
    return std::unique_ptr<vehicleconfig::IVehicleConfigReader>{
        new normalrvc::MockIVehicleConfigReaderHolder(
            normalrvc::spMockIVehicleConfigReader.lock())};
}

}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
