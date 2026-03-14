/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "display_type.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace dcsd_daemon {

const char DisplayType::DCSD_TYPE[] = "dcsd";
const char DisplayType::ACSD_TYPE[] = "acsd";

const std::string VALIDATION_REGEXP("(display (\\w+) (\\d+) (\\d+) (\\d+) )([0-9A-F]+) \0+?");

enum RegexpParts { payload = 1, type, width, height, angle, crc };

DisplayType::DisplayType(const char type[], uint16_t width, uint16_t height, uint16_t angle)
    : type(type)
    , width(width)
    , height(height)
    , angle(angle)
{
}

DisplayType::DisplayType()
    : DisplayType("", 0, 0, 0)
{
}

std::vector<char> DisplayType::toVector() const
{
    constexpr auto vectorSize = std::min(EMMC_DCSD_PARTITION_SIZE, UFS_DCSD_PARTITION_SIZE);
    std::vector<char> tempChar(vectorSize, 0);
    Crc16 crcCalc{0xFFFF};
    const auto result = snprintf(tempChar.data(), tempChar.size(), "display %s %d %d %d ", type.c_str(), width, height,
             angle);
    std::vector<char> resultChar{tempChar};
    if (result >= 0 || result < tempChar.size()) {
        try {
            uint16_t crc =
                crcCalc(reinterpret_cast<const uint8_t*>(tempChar.data()), strlen(tempChar.data()));
            if (sprintf(resultChar.data(), "%s%X ", tempChar.data(), crc) < 0) {
                return {};
            }
        }
        catch (std::invalid_argument const& ex) {
        }
    }
    return resultChar;
}

bool DisplayType::operator==(DisplayType rhsType) const
{
    return type == rhsType.type && width == rhsType.width && height == rhsType.height &&
           rhsType.angle == angle;
}

bool DisplayType::operator!=(DisplayType rhsType) const { return !operator==(rhsType); }

std::string DisplayType::getType() const { return type; }

uint16_t DisplayType::getWidth() const { return width; }

uint16_t DisplayType::getHeight() const { return height; }

uint16_t DisplayType::getAngle() const { return angle; }

DisplayType::operator bool() const
{
    return !(type.size() == 0 && width == 0 && height == 0 && angle == 0);
}

}  // namespace dcsd_daemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
