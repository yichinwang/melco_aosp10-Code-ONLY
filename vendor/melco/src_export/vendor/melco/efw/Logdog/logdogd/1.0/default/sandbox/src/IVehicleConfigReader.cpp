/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <Error.h>
#include <IVehicleConfigReader.h>
#include <functional>
#include <stdio.h>

namespace sandbox {

class VehicleConfigReader
    : public com::mitsubishielectric::ahu::vehicleconfig::IVehicleConfigReader {
    virtual int getByte(const std::string& key, uint8_t& value) const override;
    virtual int getInt(const std::string& key, int32_t& value) const override;
    virtual int getString(const std::string& key, std::string& value) const override;
    virtual int getByteArray(const std::string& key, uint8_t* value) const override;
    virtual int getByteArray(const std::string& key, std::vector<uint8_t>& value) const override;
    virtual int getValueSizeInBytes(const std::string& key, size_t& value) const override;
    virtual int getAllKeys(
        std::vector<com::mitsubishielectric::ahu::vehicleconfig::KeyInfo>& keys) const override;
};

int VehicleConfigReader::getByte(const std::string& key, uint8_t& value) const
{
    printf("VehicleConfigReader::getByte\n");
    if (key == "EOL_NON_RESET_FLAG") {
        value = 0;
        return com::mitsubishielectric::ahu::common::Error::ERR_SUCCESS;
    }
    return com::mitsubishielectric::ahu::common::Error::ERR_FAILED;
}

int VehicleConfigReader::getInt(const std::string& key, int32_t& value) const
{
    printf("VehicleConfigReader::getInt\n");
    return com::mitsubishielectric::ahu::common::Error::ERR_FAILED;
}

int VehicleConfigReader::getString(const std::string& key, std::string& value) const
{
    printf("VehicleConfigReader::getString\n");
    return com::mitsubishielectric::ahu::common::Error::ERR_FAILED;
}

int VehicleConfigReader::getByteArray(const std::string& key, uint8_t* value) const
{
    printf("VehicleConfigReader::getByteArray\n");
    return com::mitsubishielectric::ahu::common::Error::ERR_FAILED;
}

int VehicleConfigReader::getByteArray(const std::string& key, std::vector<uint8_t>& value) const
{
    printf("VehicleConfigReader::getByteArray\n");
    return com::mitsubishielectric::ahu::common::Error::ERR_FAILED;
}

int VehicleConfigReader::getValueSizeInBytes(const std::string& key, size_t& value) const
{
    printf("VehicleConfigReader::getValueSizeInBytes\n");
    return com::mitsubishielectric::ahu::common::Error::ERR_FAILED;
}

int VehicleConfigReader::getAllKeys(
    std::vector<com::mitsubishielectric::ahu::vehicleconfig::KeyInfo>& keys) const
{
    printf("VehicleConfigReader::getAllKeys\n");
    return com::mitsubishielectric::ahu::common::Error::ERR_FAILED;
}

using IVehicleConfigReader_f = std::function<
    std::unique_ptr<com::mitsubishielectric::ahu::vehicleconfig::IVehicleConfigReader>()>;
IVehicleConfigReader_f vehicleConfigReader_def =
    []() -> std::unique_ptr<com::mitsubishielectric::ahu::vehicleconfig::IVehicleConfigReader> {
    return std::unique_ptr<com::mitsubishielectric::ahu::vehicleconfig::IVehicleConfigReader>(
        new VehicleConfigReader());
};
IVehicleConfigReader_f vehicleConfigReader_f = vehicleConfigReader_def;

}  // namespace sandbox

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleconfig {

std::unique_ptr<IVehicleConfigReader> IVehicleConfigReader::create()
{
    if (sandbox::vehicleConfigReader_f) {
        return sandbox::vehicleConfigReader_f();
    }

    return sandbox::vehicleConfigReader_def();
}

}  // namespace vehicleconfig
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
