/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "VehicleConfigReader.h"
#include <memory>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleconfig {

static int vehicleBrandId = 1;
static int audioBrandId = 0;
static bool readerIsEnabled = true;
static int errorCode = 0;
static bool sdarsPresence = false;
static int canArchitecture = 1;
static int vehicleBrandIdPNet = 1;
static int audioBrandIdPNet = 0;
static bool sdarsPresencePNet = false;
static int vehicleLineConf = 0;

std::unique_ptr<IVehicleConfigReader> IVehicleConfigReader::create()
{
    return readerIsEnabled ? std::make_unique<impl::VehicleConfigReader>() : nullptr;
}

namespace impl {
VehicleConfigReader::VehicleConfigReader() {}

int VehicleConfigReader::getByte(const std::string& key, uint8_t& value) const
{
    if (!errorCode) {
        if (key == "PROXI_BRAND_CONFIGURATION_2") {
            value = vehicleBrandId;
        }
        else if (key == "PROXI_AUDIO_BRAND") {
            value = audioBrandId;
        }
        else if (key == "PROXI_SDARS_PRESENCE") {
            value = sdarsPresence;
        }
        else if (key == "CAN_ARCHI") {
            value = canArchitecture;
        }
        if (key == "PNET_PROXI_VEHICLE_BRAND") {
            value = vehicleBrandIdPNet;
        }
        else if (key == "PNET_PROXI_SPLASH_SCREEN_TYPE") {
            value = audioBrandIdPNet;
        }
        else if (key == "ME_SDARS_PRESENCE") {
            value = sdarsPresencePNet;
        }
        else if (key == "ME_VEHICLE_LINE_CONFIGURATION") {
            value = vehicleLineConf;
        }
    }
    return errorCode;
}

void VehicleConfigReader::setVehicleBrandId(int id) { vehicleBrandId = id; }

void VehicleConfigReader::setReaderEnabled(bool enabled) { readerIsEnabled = enabled; }

void VehicleConfigReader::setGetByteError(int error) { errorCode = error; }

void VehicleConfigReader::setSdarsPresence(int presence) { sdarsPresence = presence; }

void VehicleConfigReader::setCANArchitecture(int canArchi) { canArchitecture = canArchi; }

void VehicleConfigReader::setAudioBrandId(int audioBrand) { audioBrandId = audioBrand; };

void VehicleConfigReader::setVehicleBrandIdPNet(int id) { vehicleBrandIdPNet = id; }

void VehicleConfigReader::setAudioBrandIdPNet(int audioBrand) { audioBrandIdPNet = audioBrand; };

void VehicleConfigReader::setSdarsPresencePNet(int presence) { sdarsPresencePNet = presence; }

void VehicleConfigReader::setVehicleLineConf(int id) { vehicleLineConf = id; }

}  // namespace impl
}  // namespace vehicleconfig
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
