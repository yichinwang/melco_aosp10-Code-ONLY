/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "SignalNameConverter.h"
#include <limits>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace common {

const std::string SignalNameConverter::mDelim{","};

auto SignalNameConverter::assembleFullName(const std::string& channelName,
                                           const std::string& frameName,
                                           const std::string& signalName) -> std::string
{
    return channelName + mDelim + frameName + mDelim + signalName;
}

auto SignalNameConverter::disassembleFullName(const std::string& signalFullName,
                                              SignalName& signalName) -> bool
{
    bool valid{true};

    const size_t mDelimLength = mDelim.length();

    do {
        const auto firstDelim{signalFullName.find(mDelim)};
        if (firstDelim == std::string::npos) {
            valid = false;
            break;
        }

        if (std::numeric_limits<std::size_t>::max() - firstDelim < mDelimLength){
            valid = false;
            break;
        }
        const auto secondDelim{signalFullName.find(mDelim, firstDelim + mDelimLength)};
        if (secondDelim == std::string::npos) {
            valid = false;
            break;
        }

        const auto channelNameBegin{0};
        const auto channelNameSize{firstDelim};
        signalName.channelName = signalFullName.substr(channelNameBegin, channelNameSize);

        const auto frameNameBegin{firstDelim + mDelim.length()};
        const auto frameNameSize{secondDelim - frameNameBegin};
        signalName.frameName = signalFullName.substr(frameNameBegin, frameNameSize);

        const auto signalNameBegin{secondDelim + mDelim.length()};
        signalName.signalName = signalFullName.substr(signalNameBegin);
    } while (0);

    return valid;
}

}  // namespace common
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
