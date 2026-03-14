/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "Utils.h"
#include "CpuCom.h"

#include <iomanip>
#include <sstream>

#include <fcntl.h>
#include <unistd.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace largedatatrans {
namespace client {

namespace {
const size_t kArrayPrintSize{32};
const std::chrono::milliseconds kCpuComResponseTimeout{1000};
}  // namespace

std::vector<uint8_t> readFile(const char* path)
{
    std::vector<uint8_t> data;

    int fd = -1;
    const auto useStdIn = strcmp(path, "-") == 0;
    if (useStdIn) {
        fd = STDIN_FILENO;
        fprintf(stderr, "Enter data to send then press Ctrl+D:\n");
    }
    else {
        fd = open(path, O_RDONLY);
    }

    if (fd >= 0) {
        char buffer[1024];
        int count = 0;
        while ((count = read(fd, buffer, sizeof(buffer))) > 0) {
            data.insert(data.end(), buffer, buffer + count);
        }
        if (!useStdIn) {
            close(fd);
        }
    }
    else {
        fprintf(stderr, "Failed to open %s: %s.\n", path, strerror(errno));
    }

    return data;
}

std::vector<uint8_t> generateData(size_t size)
{
    std::vector<uint8_t> data;
    data.reserve(size);

    std::generate_n(std::back_inserter(data), size, [i = 'a']() mutable {
        if (i > 'z')
            i = 'a';
        return i++;
    });
    return data;
}

bool sendCpuComRequest(cpucom::v2::ICpuCom& cpuCom,
                       common::CpuCommand requestCommand,
                       std::vector<uint8_t> requestData,
                       common::CpuCommand responseCommand)
{
    bool success = false;
    printf("[CpuCom] -> send(command: [%02x, %02x], data: [])\n", requestCommand.first,
           requestCommand.second);
    auto cpuComResponse = cpuCom.request(requestCommand, std::move(requestData), responseCommand);
    if (cpuComResponse->wait_for(kCpuComResponseTimeout) == std::future_status::ready) {
        auto cpuComResult = cpuComResponse->data();
        printf("[CpuCom] <- return(data: [%s])\n", byteArrayToStr(cpuComResult).c_str());
        success = true;
    }
    else {
        printf("[CpuCom] <- timeout\n");
    }
    return success;
}

std::string byteArrayToStr(const std::vector<uint8_t>& array)
{
    std::stringstream stream;
    if (!array.empty()) {
        stream << "size = " << array.size() << ", ";
        stream << std::hex << std::setfill('0');

        size_t i = 0;
        for (auto&& value : array) {
            if (i == kArrayPrintSize) {
                stream << "...";
                break;
            }

            if (isprint(value)) {
                stream << (char)value;
            }
            else {
                stream << "\\x" << std::setw(2) << (int)value;
            }
            ++i;
        }
    }
    return stream.str();
}

const char* statusToStr(CyclicReceiveCallbackStatus status)
{
    const char* str = nullptr;
    switch (status) {
    case CyclicReceiveCallbackStatus::Succeeded:
        str = "Succeeded";
        break;
    case CyclicReceiveCallbackStatus::Failed:
        str = "Failed";
        break;
    case CyclicReceiveCallbackStatus::Stopped:
        str = "Stopped";
        break;
    default:
        break;
    }
    return str;
}

const char* resultToStr(RequestResult result)
{
    const char* str = nullptr;
    switch (result) {
    case RequestResult::Succeeded:
        str = "Succeeded";
        break;
    case RequestResult::Failed:
        str = "Failed";
        break;
    case RequestResult::Canceled:
        str = "Canceled";
        break;
    case RequestResult::Busy:
        str = "Busy";
        break;
    default:
        break;
    }
    return str;
}

}  // namespace client
}  // namespace largedatatrans
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
