/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "AndroidPropertyBoolProvider.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

namespace {
const std::string True{"1"};
const std::string False{"0"};
}  // namespace

AndroidPropertyBoolProvider::AndroidPropertyBoolProvider(IAndroidInit& androidInit)
    : AndroidPropertyProvider(androidInit)
{
}

std::string AndroidPropertyBoolProvider::convertValueToString(const bool& value)
{
    return value ? True : False;
};

bool AndroidPropertyBoolProvider::convertStringToValue(const std::string& data)
{
    return data == True;
};

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
