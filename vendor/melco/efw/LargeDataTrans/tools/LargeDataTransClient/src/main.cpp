/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <poll.h>
#include <unistd.h>

#include "CpuCom.h"
#include "LargeDataTrans.h"
#include "libCpuCom.h"
#include "libLargeDataTrans.h"

#include "IOperation.h"
#include "IOperationBuilder.h"
#include "OperationFactory.h"

using com::mitsubishielectric::ahu::common::CpuCommand;
using com::mitsubishielectric::ahu::cpucom::InitializeLibCpuComLogMessages;
using com::mitsubishielectric::ahu::cpucom::TerminateLibCpuComLogMessages;
using com::mitsubishielectric::ahu::cpucom::v2::ICpuCom;

using com::mitsubishielectric::ahu::largedatatrans::ILargeDataTrans;
using com::mitsubishielectric::ahu::largedatatrans::InitializeLibLargeDataTransLogMessages;
using com::mitsubishielectric::ahu::largedatatrans::TerminateLibLargeDataTransLogMessages;

using com::mitsubishielectric::ahu::largedatatrans::client::IOperation;
using com::mitsubishielectric::ahu::largedatatrans::client::IOperationBuilder;
using com::mitsubishielectric::ahu::largedatatrans::client::OperationFactory;

namespace {
const std::chrono::milliseconds kOperationCheckTimeout{200};
const std::chrono::milliseconds kOperationFinishTimeout{1000};
}  // namespace

int main(int argc, char* argv[])
{
    InitializeLibCpuComLogMessages();
    InitializeLibLargeDataTransLogMessages();

    OperationFactory factory;
    if (argc > 1) {
        auto cpuCom = ICpuCom::create();
        auto ldt = ILargeDataTrans::create();

        auto onCpuComError = [](CpuCommand, int errorCode) {
            printf("[CpuCom] <- return(error: %s)\n", strerror(errorCode));
        };
        auto onCpuComDisconnected = [&cpuCom] {
            if (!cpuCom->connect()) {
                printf("[CpuCom] reconnection failed\n");
            }
        };

        if (cpuCom->initialize(onCpuComError, onCpuComDisconnected)) {
            if (cpuCom->connect()) {
                std::unique_ptr<IOperation> operation =
                    factory.createOperation(argv[1], *cpuCom, *ldt, argc - 1, argv + 1);
                if (operation) {
                    if (operation->start()) {
                        fprintf(stderr, "Press [Enter] to stop...\n");
                        while (!operation->wait(std::chrono::milliseconds(0))) {
                            pollfd fd = {STDIN_FILENO, POLLIN, 0};
                            poll(&fd, 1, kOperationCheckTimeout.count());
                            if (fd.revents & POLLIN) {
                                operation->stop();
                                if (!operation->wait(kOperationFinishTimeout)) {
                                    printf("[LDT] <- timeout\n");
                                }
                                break;
                            }
                        }
                    }
                }
                else {
                    fprintf(stderr, "Unrecognized command: %s\n", argv[1]);
                }
            }
            else {
                printf("[CpuCom] connection failed\n");
            }
        }
        else {
            printf("[CpuCom] initialization failed\n");
        }
    }
    else {
        printf("Usage: %s COMMAND [OPTIONS]\n"
               "  Commands:\n",
               basename(argv[0]));

        auto& builders = factory.getBuilders();
        for (auto&& builder : builders) {
            printf("    %-10s    %s\n", builder.second->getName().c_str(),
                   builder.second->getDescription().c_str());
        }

        for (auto&& builder : builders) {
            printf("\n%s", builder.second->getOptions().c_str());
        }
    }

    TerminateLibLargeDataTransLogMessages();
    TerminateLibCpuComLogMessages();
    return 0;
}
