/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "OperationBuilders.h"

#include <getopt.h>
#include <sstream>

#include "Operations.h"
#include "Utils.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace largedatatrans {
namespace client {

namespace {
const size_t kDefaultSplitSize{3000};
const size_t kDefaultDataSizeFactor{100};
}  // namespace

std::unique_ptr<IOperation> SendOperationBuilder::createOperation(cpucom::v2::ICpuCom& cpuCom,
                                                                  ILargeDataTrans& ldt,
                                                                  int argc,
                                                                  char* argv[])
{
    const char* file = nullptr;
    size_t dataSize = 0;
    uint16_t splitSize = kDefaultSplitSize;

    int opt = -1;
    while ((opt = getopt(argc, argv, "f:d:s:")) != -1) {
        switch (opt) {
        case 'f':
            file = optarg;
            break;
        case 'd': {
            int value = atoi(optarg);
            if (value > 0) {
                dataSize = value;
            }
            break;
        }
        case 's': {
            int value = atoi(optarg);
            if (value > 0) {
                splitSize = value;
            }
            break;
        }
        }
    }
    std::vector<uint8_t> data =
        file ? readFile(file)
             : generateData(dataSize ? dataSize : splitSize * kDefaultDataSizeFactor);
    return std::make_unique<SendOperation>(cpuCom, ldt, std::move(data), splitSize);
}

std::string SendOperationBuilder::getName() const { return "send"; }

std::string SendOperationBuilder::getDescription() const { return "Send data to V-CPU"; }

std::string SendOperationBuilder::getOptions() const
{
    std::stringstream stream;
    stream << "  Send options:\n"
              "    -f    Input file path or \"-\" for STDIN; the data is generated if file is not "
              "specified\n"
              "    -d    Generated data size (default: "
           << kDefaultDataSizeFactor
           << " * split size); ignored if -f is specified\n"
              "    -s    Split size (default: "
           << kDefaultSplitSize << ")\n";
    return stream.str();
}

namespace {
const uint32_t kDefaultDataSize{100};
const std::chrono::milliseconds kDefaultInterval{100};
}  // namespace

std::unique_ptr<IOperation> CyclRecvOperationBuilder::createOperation(cpucom::v2::ICpuCom& cpuCom,
                                                                      ILargeDataTrans& ldt,
                                                                      int argc,
                                                                      char* argv[])
{
    uint32_t dataSize = kDefaultDataSize;
    std::chrono::milliseconds interval = kDefaultInterval;

    int opt = -1;
    while ((opt = getopt(argc, argv, "i:d:")) != -1) {
        switch (opt) {
        case 'i': {
            int value = atoi(optarg);
            if (value > 0) {
                interval = std::chrono::milliseconds(value);
            }
            break;
        }
        case 'd': {
            int value = atoi(optarg);
            if (value > 0) {
                dataSize = value;
            }
            break;
        }
        }
    }
    return std::make_unique<CyclRecvOperation>(cpuCom, ldt, dataSize, interval);
}

std::string CyclRecvOperationBuilder::getName() const { return "cycl-recv"; }

std::string CyclRecvOperationBuilder::getDescription() const
{
    return "Periodically receive data from V-CPU";
}

std::string CyclRecvOperationBuilder::getOptions() const
{
    std::stringstream stream;
    stream << "  Cyclic receive options:\n"
              "    -d    Data size (default: "
           << kDefaultDataSize
           << ")\n"
              "    -i    Interval in milliseconds (default: "
           << kDefaultInterval.count() << ")\n";
    return stream.str();
}

}  // namespace client
}  // namespace largedatatrans
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
