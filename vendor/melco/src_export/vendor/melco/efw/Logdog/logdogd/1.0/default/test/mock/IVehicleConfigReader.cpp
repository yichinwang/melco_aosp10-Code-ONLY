#include <iostream>

#include "IVehicleConfigReader.h"
#include "Error.h"
#include "VehicleConfigClient.h"
#include <stdio.h>
#include <string.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleconfig {

using ::mitsubishielectric::ahu::logdogdaemon::LDD_VC_EOL_RESET_NOT_EXECUTED;

static uint8_t ret_fail_flag = 0;

class VehicleConfigReader: public IVehicleConfigReader {
public:
    VehicleConfigReader() = default;
    virtual ~VehicleConfigReader() = default;

    virtual int getByte(const std::string& key, uint8_t& value) const
    {
        if (strcmp(key.c_str(), "RET_FAIL") == 0)
        {
            ret_fail_flag = 1;
            return 0;
        }
        else if (strcmp(key.c_str(), "EOL_NON_RESET_FLAG") == 0)
        {
            if (ret_fail_flag)
            {
                ret_fail_flag = 0;
                value = 1;
                return -1;
            }
            value = LDD_VC_EOL_RESET_NOT_EXECUTED;
            return common::ERR_SUCCESS;
        }

        return common::ERR_SUCCESS;
    }

    virtual int getInt(const std::string& key, int32_t& value) const
    {
        return common::ERR_SUCCESS;
    }

    virtual int getString(const std::string& key, std::string& value) const
    {
        return common::ERR_SUCCESS;
    }

    virtual int getByteArray(const std::string& key, uint8_t* value) const
    {
        return common::ERR_SUCCESS;
    }

    virtual int getByteArray(const std::string& key, std::vector<uint8_t>& value) const
    {
        return common::ERR_SUCCESS;
    }

    virtual int getValueSizeInBytes(const std::string& key, size_t& value) const
    {
        return common::ERR_SUCCESS;
    }

    virtual int getAllKeys(std::vector<KeyInfo>& keys) const
    {
        std::string str_first("str_first");

        KeyInfo info1;
        info1.first = str_first;
        info1.second = KeyType::Byte;
        keys.push_back(info1);

        info1.first = str_first;
        info1.second = KeyType::Int;
        keys.push_back(info1);

        info1.first = str_first;
        info1.second = KeyType::String;
        keys.push_back(info1);

        info1.first = str_first;
        info1.second = KeyType::ByteArray;
        keys.push_back(info1);

        info1.first = str_first;
        info1.second = KeyType::Undefined;
        keys.push_back(info1);

        return common::ERR_SUCCESS;
    }
};

using com::mitsubishielectric::ahu::common::Error::ERR_SUCCESS;

std::unique_ptr<IVehicleConfigReader> IVehicleConfigReader::create()
{
  std::unique_ptr<IVehicleConfigReader> item(new VehicleConfigReader);
  return item;
}


}
}
}
}
