#include "mockapiwrapper.h"

#include <constant.h>
#include <unistd.h>
#include <algorithm>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace extnetservice {
namespace utils {

void MockApiWrapper::print(const std::string &_message) noexcept
{
    _loggedMessage = _message;
}

int MockApiWrapper::execWrap(const std::vector<std::string> &_message) noexcept
{
    std::string savedString{};
    for(const auto &strElem: _message) {
        savedString.append(strElem);
        if (strElem != _message.back())
        {
            savedString.append(" ");
        }
    }

    _loggedCmds.push_back(savedString);
    return resultExec_;
}

std::vector<std::string>& MockApiWrapper::getCommands()
{
    return _loggedCmds;
}

void MockApiWrapper::setForkResult(int result)
{
    resultFork_ = result;
}

void MockApiWrapper::setExecResult(int result)
{
    resultExec_ = result;
}

int MockApiWrapper::forkWrap() noexcept
{
    return resultFork_;
}

}  // namespace utils
}  // namespace extnetservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
