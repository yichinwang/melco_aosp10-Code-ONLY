/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ClientApp.h"

#include "Error.h"
#include <fstream>
#include <iostream>
#include <random>
#include <sstream>
#include <thread>

#define LOG_NDEBUG 1
#include "Log.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace extinpkey {

using common::MLOGD;
using common::MLOGW;

ExternalInputKeyDaemonTestApp::ExternalInputKeyDaemonTestApp(const EKey defaultKey,
                                                             const EKeyPriority defaultPriority)
    : m_listener(ExternalInputKeyListener::create())
    , m_subscribeThread(nullptr)
    , m_threadIsRunned(true)
    , m_defaultKey(defaultKey)
    , m_defaultPriority(defaultPriority)
{
    MLOGD("created");
}

ExternalInputKeyDaemonTestApp::~ExternalInputKeyDaemonTestApp()
{
    if (m_subscribeThread) {
        stopSubscribeThread();
    }
    unsubscribeAllKeys();
}

void ExternalInputKeyDaemonTestApp::subscribeThreadFn()
{
    std::random_device rd;
    std::uniform_int_distribution<EKey> randomKey(EKey::BROWSE_ENTER, EKey::VOICE_RECOGNITION);
    std::uniform_int_distribution<uint8_t> randomPriority(1, 3);
    std::uniform_int_distribution<int> delay(100, 2000);

    MLOGD("autotest started");
    while (m_threadIsRunned.test_and_set()) {
        EKey key = randomKey(rd);
        uint8_t rp = randomPriority(rd);

        EKeyPriority priority = PRIORITY_FOREGROUND;
        if (rp == 2) {
            priority = PRIORITY_OVERLAY;
        }
        else if (rp == 3) {
            priority = PRIORITY_INTERRUPT;
        }

        int result = subscribe(key, priority);
        if (result < 0) {
            continue;
        }
        std::this_thread::sleep_for(std::chrono::milliseconds(delay(rd)));
        unsubscribe(key);
    }
    MLOGD("autotest finished");
}

int ExternalInputKeyDaemonTestApp::onKeyPress(EKey key, EKeyPriority priority, EKeyEvent value)
{
    MLOGD("receive event %d from %d key with %d priority\n", value, key, priority);
    return 1;
}

int ExternalInputKeyDaemonTestApp::onLongKeyPress(EKey key)
{
    MLOGD("receive event LONG_PRESS from %d key\n", key);
    return 1;
}

void ExternalInputKeyDaemonTestApp::stopSubscribeThread()
{
    m_threadIsRunned.clear();
    if (m_subscribeThread && m_subscribeThread->joinable()) {
        m_subscribeThread->join();
    }
    m_subscribeThread.reset(nullptr);
}

int ExternalInputKeyDaemonTestApp::subscribe(EKey keyId, EKeyPriority keyPriority)
{
    int result = m_listener->subscribeKey(std::make_pair(keyId, keyPriority), this);
    if (result == common::Error::ERR_SUCCESS) {
        MLOGD("subscribe to %d key with %d priority", keyId, keyPriority);
    }
    else {
        MLOGW("can't subscribe to %d key with %d priority, result == %d", keyId, keyPriority,
              result);
    }
    return result;
}

void ExternalInputKeyDaemonTestApp::unsubscribe(EKey key)
{
    m_listener->unsubscribeKey(key, this);
    MLOGD("unsubscribe from %d key", key);
}

int ExternalInputKeyDaemonTestApp::subscribeLongPress(EKey key)
{
    int result = m_listener->subscribeKeyLongPress(key, this);
    if (result == common::Error::ERR_SUCCESS) {
        MLOGD("subscribe to long press of %d key", key);
    }
    else {
        MLOGW("can't subscribe to long press of %d key", key);
    }
    return result;
}

int ExternalInputKeyDaemonTestApp::subscribeList(std::vector<KeyPriority>& keyList)
{
    int result = m_listener->subscribeKeyList(keyList, this);
    if (result == common::Error::ERR_SUCCESS) {
        MLOGD("subscribe to key list");
    }
    else {
        MLOGW("can't subscribe to key list");
    }
    return result;
}

void ExternalInputKeyDaemonTestApp::unsubscribeAllKeys()
{
    m_listener->unsubscribeAllKey();
    MLOGD("unsubscribe all keys");
}

void ExternalInputKeyDaemonTestApp::unsubscribeLongPress(EKey key)
{
    m_listener->unsubscribeKeyLongPress(key, this);
    MLOGD("unsubscribe from long press of %d key", key);
}

int ExternalInputKeyDaemonTestApp::suspendKeyEventsNotification(EKey keyId)
{
    int result = m_listener->suspendKeyEventsNotification(keyId);
    if (result == common::Error::ERR_SUCCESS) {
        MLOGD("suspend key: %d", keyId);
    }
    else {
        MLOGW("can't suspend key: %d", keyId);
    }
    return result;
}

int ExternalInputKeyDaemonTestApp::resumeKeyEventsNotification(EKey keyId)
{
    int result = m_listener->resumeKeyEventsNotification(keyId);
    if (result == common::Error::ERR_SUCCESS) {
        MLOGD("resume key: %d", keyId);
    }
    else {
        MLOGW("can't resume key: %d", keyId);
    }
    return result;
}

int ExternalInputKeyDaemonTestApp::suspendKeyEventsNotificationList(std::vector<EKey>& keyList)
{
    int result = m_listener->suspendKeyEventsNotification(keyList);
    if (result == common::Error::ERR_SUCCESS) {
        MLOGD("suspend list of keys");
    }
    else {
        MLOGW("can't suspend list of keys");
    }
    return result;
}

int ExternalInputKeyDaemonTestApp::resumeKeyEventsNotificationList(std::vector<EKey>& keyList)
{
    int result = m_listener->resumeKeyEventsNotification(keyList);
    if (result == common::Error::ERR_SUCCESS) {
        MLOGD("resume list of keys");
    }
    else {
        MLOGW("can't resume list of keys");
    }
    return result;
}

void ExternalInputKeyDaemonTestApp::autotest()
{
    m_subscribeThread.reset(
        new std::thread(std::bind(&ExternalInputKeyDaemonTestApp::subscribeThreadFn, this)));
}

void ExternalInputKeyDaemonTestApp::stopAutotest() { stopSubscribeThread(); }

bool ExternalInputKeyDaemonTestApp::parseCommandLineParameters(
    std::vector<std::string>& cmdLine,
    std::string& command,
    std::vector<KeyPriority>& keyPriorityList,
    std::string& fileName)
{
    keyPriorityList.clear();
    if (cmdLine.empty()) {
        return false;
    }

    size_t size = cmdLine.size();
    command = cmdLine[0];
    if (command == "file") {
        if (size > 1) {
            fileName = cmdLine[1];
        }
        std::ifstream commandFile(fileName);
        if (!commandFile.is_open()) {
            MLOGW("can't open file %s", fileName.c_str());
            return false;
        }
        commandFile.close();
    }
    else {
        for (size_t i = 1; i < size; ++i) {
            std::vector<std::string> parameters = split(cmdLine[i], ',');
            int key = static_cast<int>(m_defaultKey);
            int priority = static_cast<int>(m_defaultPriority);
            if (!strToInt(parameters[0], key)) {
                MLOGW("wrong parameter <key> type");
                return false;
            }
            if (parameters.size() > 1 && !strToInt(parameters[1], priority)) {
                return false;
            }
            keyPriorityList.push_back(
                std::make_pair(static_cast<EKey>(key), static_cast<EKeyPriority>(priority)));
        }
    }
    return true;
}

void ExternalInputKeyDaemonTestApp::executeCommand(std::string& command,
                                                   std::vector<KeyPriority>& keyPriorityList,
                                                   std::string& fileName)
{
    EKey key = m_defaultKey;
    EKeyPriority priority = m_defaultPriority;
    std::vector<EKey> keyList;
    if (!keyPriorityList.empty()) {
        key = std::get<0>(keyPriorityList[0]);
        priority = std::get<1>(keyPriorityList[0]);
        keyList = keyPriorityListToEKeyList(keyPriorityList);
    }

    std::stringstream keyPriorityStream;
    keyPriorityStream << command;

    if (command == "autotest") {
        autotest();
    }
    else if (command == "stop") {
        stopAutotest();
    }
    else if (command == "unsubscribeAll") {
        unsubscribeAllKeys();
    }
    else if (command == "file") {
        processFile(fileName);
    }
    else if (command == "subscribe") {
        subscribe(key, priority);
        keyPriorityStream << " with key = " << keyToString(key)
                          << ", priority = " << std::to_string(priority);
    }
    else if (command == "unsubscribe") {
        unsubscribe(key);
        keyPriorityStream << " with key = " << keyToString(key);
    }
    else if (command == "subscribeLongPress") {
        subscribeLongPress(key);
        keyPriorityStream << " with key = " << keyToString(key);
    }
    else if (command == "unsubscribeLongPress") {
        unsubscribeLongPress(key);
        keyPriorityStream << " with key = " << keyToString(key);
    }
    else if (command == "subscribeList") {
        subscribeList(keyPriorityList);
        keyPriorityStream << " with ";
        for (const KeyPriority& pair : keyPriorityList) {
            keyPriorityStream << "[" << keyToString(pair.first) << ", "
                              << std::to_string(pair.second) << "]";
        }
    }
    else if (command == "suspendKeyEventsNotification") {
        suspendKeyEventsNotification(key);
        keyPriorityStream << " with key = " << keyToString(key);
    }
    else if (command == "resumeKeyEventsNotification") {
        resumeKeyEventsNotification(key);
        keyPriorityStream << " with key = " << keyToString(key);
    }
    else if (command == "suspendKeyEventsNotificationList") {
        suspendKeyEventsNotificationList(keyList);
        keyPriorityStream << " with keys: [ ";
        for (const EKey& key : keyList) {
            keyPriorityStream << keyToString(key) << " ";
        }
        keyPriorityStream << "]";
    }
    else if (command == "resumeKeyEventsNotificationList") {
        resumeKeyEventsNotificationList(keyList);
        keyPriorityStream << " with keys: [ ";
        for (const EKey& key : keyList) {
            keyPriorityStream << keyToString(key) << " ";
        }
        keyPriorityStream << "]";
    }
    else {
        MLOGW("wrong command %s", command.c_str());
        return;
    }
    MLOGD("execute command %s", keyPriorityStream.str().c_str());
}

void ExternalInputKeyDaemonTestApp::processFile(std::string& fileName)
{
    std::ifstream commandFile(fileName);
    if (!commandFile.is_open()) {
        MLOGW("can't open file %s", fileName.c_str());
        return;
    }

    MLOGD("Please, wait while file processed");
    std::string line;
    while (getline(commandFile, line)) {
        std::vector<std::string> cmdVector = split(line, ' ');
        std::vector<KeyPriority> keyPriorityList;
        std::string cmd;

        if (!parseCommandLineParameters(cmdVector, cmd, keyPriorityList, fileName)) {
            continue;
        }

        if (cmd == "file" || cmd == "help" || cmd == "autotest" || cmd == "stop" || cmd == "exit") {
            MLOGW("'%s' command is not valid in command file", cmd.c_str());
            continue;
        }

        executeCommand(cmd, keyPriorityList, fileName);
    }
    commandFile.close();
}

std::vector<std::string> ExternalInputKeyDaemonTestApp::split(const std::string& str,
                                                              char delimiter)
{
    std::vector<std::string> tokens;
    std::string token;
    std::istringstream tokenStream(str);
    while (std::getline(tokenStream, token, delimiter)) {
        tokens.push_back(token);
    }
    return tokens;
}

// I implemented this functional instead of std::stoi (throwing exeption)
// because of disabling exceptions via compile flags
bool ExternalInputKeyDaemonTestApp::strToInt(const std::string& str, int& result)
{
    std::stringstream convertor;

    convertor << std::hex << str;
    convertor >> result;

    return !convertor.fail();
}

std::string ExternalInputKeyDaemonTestApp::keyToString(EKey key)
{
    std::string result = "";
    switch (key) {
    case EKey::BROWSE_ENTER:
        result = "BROWSE_ENTER";
        break;
    case EKey::SCREEN_OFF:
        result = "SCREEN_OFF";
        break;
    case EKey::TUNE_SCROLL:
        result = "TUNE_SCROLL";
        break;
    case EKey::SEEK_UP:
        result = "SEEK_UP";
        break;
    case EKey::SEEK_DOWN:
        result = "SEEK_DOWN";
        break;
    case EKey::PHONE_ANSWER:
        result = "PHONE_ANSWER";
        break;
    case EKey::PHONE_HANGUP:
        result = "PHONE_HANGUP";
        break;
    case EKey::MODE_ADVANCE:
        result = "MODE_ADVANCE";
        break;
    case EKey::VOICE_RECOGNITION:
        result = "VOICE_RECOGNITION";
        break;
    default:
        break;
    }
    return result;
}

std::vector<EKey> ExternalInputKeyDaemonTestApp::keyPriorityListToEKeyList(
    std::vector<KeyPriority>& keyPriorityList)
{
    std::vector<EKey> keyList;

    for (auto& keyPrio : keyPriorityList) {
        keyList.push_back(std::get<0>(keyPrio));
    }

    return keyList;
}

}  // namespace extinpkey
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
