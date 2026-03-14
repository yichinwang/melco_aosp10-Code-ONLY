/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#define LOG_TAG "VIDClientTestApp"

#include "utils/Log.h"

#include "CmdLineProcessor.h"
#include "JsonParser.h"
#include "UserCmdProcessorHolder.h"
#include "VIDClient.h"

#include <memory>
#include <stdio.h>

namespace vidclient = com::mitsubishielectric::ahu::vehicleinfo::vidclienttestapp;

int main()
{
    printf("%s: VIDClientTestApp started.\n", __func__);
    printf("The list of available commands:\n");
    printf("subscriberaw, unsubscriberaw, setraw, getraw, setmultipleraw, setfreqraw, "
           "setconcurrentoneraw, setconcurrentmanyraw\n");
    printf("subscribeint, unsubscribeint, setint, getint\n");
    printf("subscribeint64, unsubscribeint64, setint64, getint64\n");
    printf("subscribefloat, unsubscribefloat, setfloat, getfloat\n");
    printf("jsoncmd\n");

    std::shared_ptr<vidclient::VIDClient> vidClient = std::make_shared<vidclient::VIDClient>();
    if (!vidClient) {
        printf("ERROR: Cannot create VID client\n");
        return 1;
    }

    vidclient::UserCmdProcessorHolder userCmdProcessorHolder(vidClient);

    vidclient::JsonParser jsonParser(userCmdProcessorHolder);

    vidclient::CmdLineProcessor cmdLineProcessor(userCmdProcessorHolder, jsonParser);

    cmdLineProcessor.StartCmdLineProcessor();

    return 0;
}
