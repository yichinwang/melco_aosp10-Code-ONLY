/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <iostream>
#include <string>
#include <vector>

#define LOG_NDEBUG 1
#include "Log.h"

#include "ClientApp.h"

namespace extinpkey = com::mitsubishielectric::ahu::extinpkey;
namespace common = com::mitsubishielectric::ahu::common;

void help();

int main()
{
    const std::string defaultFileName = "test.txt";

    std::unique_ptr<extinpkey::ExternalInputKeyDaemonTestApp> extInpKeyTestApp(
        new extinpkey::ExternalInputKeyDaemonTestApp(extinpkey::EKey::BROWSE_ENTER,
                                                     extinpkey::PRIORITY_FOREGROUND));

    std::cout << "type commands to test, 'help' to commands format info or 'exit' to break testing"
              << std::endl;
    while (true) {
        std::string fileName = defaultFileName;

        std::string inputStr;
        std::cout << "[ExternalInputKeyDaemonTestApp]: ";
        std::getline(std::cin, inputStr);

        std::vector<std::string> cmdLine = extInpKeyTestApp->split(inputStr, ' ');
        std::vector<extinpkey::KeyPriority> keyPriorityList;
        std::string command;

        if (!extInpKeyTestApp->parseCommandLineParameters(cmdLine, command, keyPriorityList,
                                                          fileName)) {
            continue;
        }

        if (command == "exit") {
            break;
        }
        else if (command == "help") {
            help();
            continue;
        }

        extInpKeyTestApp->executeCommand(command, keyPriorityList, fileName);
    }
    common::MLOGD("finished\n");
    return 0;
}

void help()
{
    std::cout << std::endl << "Commands:" << std::endl;
    std::cout << "-------------------------------------------------" << std::endl;
    std::cout << "subscribe <key,priority>" << std::endl;
    std::cout << "unsubscribe <key>" << std::endl;
    std::cout << "subscribeLongPress <key>" << std::endl;
    std::cout << "unsubscribeLongPress <key>" << std::endl;
    std::cout << "file <fileName> (default <test.txt>)" << std::endl;
    std::cout << "subscribeKeyList <key,priority> <key,priority>..." << std::endl;
    std::cout << "unsubscribeAll" << std::endl;
    std::cout << "suspendKeyEventsNotification <key>" << std::endl;
    std::cout << "resumeKeyEventsNotification <key>" << std::endl;
    std::cout << "suspendKeyEventsNotificationList <key> <key>..." << std::endl;
    std::cout << "resumeKeyEventsNotificationList <key> <key>..." << std::endl;
    std::cout << "autotest" << std::endl;
    std::cout << "stop" << std::endl;
    std::cout << "help" << std::endl;
    std::cout << "exit" << std::endl;
    std::cout << std::endl << "ATTENTION! <key> and <priority> must be in hex format!" << std::endl;
    std::cout << "-------------------------------------------------" << std::endl << std::endl;
}
