/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <climits>
#include <getopt.h>
#include <iostream>
#include <memory>
#include <unistd.h>

#include "Action.h"
#include "ActionBuilder.h"
#include "Actions.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleconfig {
namespace tools {

namespace {
const char STRING_OPTIONS[] = "k:t:r:d:s:";
const struct option ACTION_STRUCT[] = {{"action", required_argument, NULL, 0}, {0, 0, 0, 0}};

KeyType stringToKeyType(const std::string& type)
{
    KeyType ret = KeyType::Undefined;

    if (type == "Int") {
        ret = KeyType::Int;
    }
    else if (type == "Byte") {
        ret = KeyType::Byte;
    }
    else if (type == "String") {
        ret = KeyType::String;
    }
    else if (type == "ByteArray") {
        ret = KeyType::ByteArray;
    }
    else {
    }

    return ret;
}
}  // namespace

std::unique_ptr<Action> ActionBuilder::createAction(int argc, char* argv[])
{
    struct {
        std::string action;
        size_t repeat = 1;
        uint32_t delay = 1000;
        std::string key;
        std::string value;
        KeyType type = KeyType::Undefined;
    } args;

    int opt = -1;
    while ((opt = getopt_long(argc, argv, STRING_OPTIONS, ACTION_STRUCT, nullptr)) != -1) {
        switch (opt) {
        case 'k':
            args.key = optarg;
            break;
        case 't':
            args.type = stringToKeyType(optarg);
            break;
        case 'r':
            args.repeat = std::atoi(optarg);
            break;
        case 'd':
            args.delay = std::atoi(optarg);
            break;
        case 's':
            args.value = optarg;
            break;
        case 0:
            args.action = optarg;
            break;
        default:
            break;
        }
    }

    std::unique_ptr<Action> action = nullptr;
    if (args.action == "set") {
        if (args.type != KeyType::Undefined) {
            if (!args.key.empty()) {
                if (!args.value.empty()) {
                    std::shared_ptr<ISetter> setter;
                    switch (args.type) {
                    case KeyType::Int:
                        setter = std::make_shared<Setter<KeyType::Int>>();
                        break;
                    case KeyType::Byte:
                        setter = std::make_shared<Setter<KeyType::Byte>>();
                        break;
                    case KeyType::String:
                        setter = std::make_shared<Setter<KeyType::String>>();
                        break;
                    case KeyType::ByteArray:
                        setter = std::make_shared<Setter<KeyType::ByteArray>>();
                        break;
                    default:
                        break;
                    }
                    action = std::make_unique<SetAction>(args.repeat, args.delay, setter, args.key,
                                                         args.value);
                }
                else {
                    std::cout << "ERROR: -s must be specified" << std::endl;
                }
            }
            else {
                std::cout << "ERROR: -k must be specified" << std::endl;
            }
        }
        else {
            std::cout << "ERROR: -t must be specified" << std::endl;
        }
    }
    else if (args.action == "get") {
        if (args.type != KeyType::Undefined) {
            if (!args.key.empty()) {
                std::shared_ptr<IGetter> getter;
                switch (args.type) {
                case KeyType::Int:
                    getter = std::make_shared<Getter<KeyType::Int>>();
                    break;
                case KeyType::Byte:
                    getter = std::make_shared<Getter<KeyType::Byte>>();
                    break;
                case KeyType::String:
                    getter = std::make_shared<Getter<KeyType::String>>();
                    break;
                case KeyType::ByteArray:
                    getter = std::make_shared<Getter<KeyType::ByteArray>>();
                    break;
                default:
                    break;
                }
                action = std::make_unique<GetAction>(args.repeat, args.delay, getter, args.key);
            }
            else {
                std::cout << "ERROR: -k must be specified" << std::endl;
            }
        }
        else {
            std::cout << "ERROR: -t must be specified" << std::endl;
        }
    }
    else if (args.action == "getall") {
        action = std::make_unique<GetAllKeysAction>(args.repeat, args.delay);
    }
    else if (args.action == "autotest") {
        action = std::make_unique<AutoTestAction>(args.repeat, args.delay);
    }
    else if (args.action == "init") {
        action = std::make_unique<InitToDefaultAction>(args.repeat, args.delay);
    }
    else {
        std::cout << "ERROR: Unrecognized action: " << args.action << std::endl;
    }
    return action;
}

}  // namespace tools
}  // namespace vehicleconfig
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
