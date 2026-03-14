package com.mitsubishielectric.ahu.efw.lib.extnetservice.extnetdclient;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.mock;

import android.os.Parcel;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.TestUtils;
import org.junit.Test;

public class PppConnectionCommandTest {

    public static final String PATH_TO_CHAT = "/vendor/odm/bin/chat";

    @Test(expected = IllegalArgumentException.class)
    public void testValidateTtyDeviceNameNullFail() {
        // null tty device name
        new PppConnectionCommand(null, "/path/to/chat", "/path/to/options", null, null, null, null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testValidateTtyDeviceNameEmptyFail() {
        // empty tty device name
        new PppConnectionCommand("", "/path/to/chat", "/path/to/options", null, null, null, null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testValidatePathToChatScriptNullFail() {
        // null path to chat script file
        new PppConnectionCommand("/dev/ttyACM0", null, "/path/to/options", null, null, null, null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testValidatePathToChatScriptEmptyFail() {
        // empty path to chat script file
        new PppConnectionCommand("/dev/ttyACM1", "", "", "/path/to/options", null, null, null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testValidateOptionsSourceNullNullFail() {
        // Ppp daemon options shall be supplied at least from one source: file or command line
        new PppConnectionCommand("/dev/ttyACM0", "/path/to/chat", "chat", null, null, null, null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testValidateOptionsSourceNullEmptyFail() {
        // Ppp daemon options shall be supplied at least from one source: file or command line
        new PppConnectionCommand("/dev/ttyACM0", "/path/to/chat", "chat", null, "", null, null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testValidateOptionsSourceEmptyNullFail() {
        // Ppp daemon options shall be supplied at least from one source: file or command line
        new PppConnectionCommand("/dev/ttyACM0", "/path/to/chat", "chat", "", null, null, null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testValidateOptionsSourceEmptyEmptyFail() {
        // Ppp daemon options shall be supplied at least from one source: file or command line
        new PppConnectionCommand("/dev/ttyACM0", "/path/to/chat", "chat", "", "", null, null);
    }

    @Test
    public void testValidateInputParamsPass() {
        // Options file is set, options are not set, custom at command is not set
        PppConnectionCommand config =
                new PppConnectionCommand(
                        "/dev/ttyACM0",
                        "/path/to/chat",
                        null,
                        "/path/to/options",
                        null,
                        null,
                        "/custom/chapsecrets");
        assertEquals(
                "/dev/ttyACM0 /path/to/chat /custom/chapsecrets /path/to/options",
                config.toString());

        // Options file is set, options are set, custom at command is not set
        config =
                new PppConnectionCommand(
                        "/dev/ttyACM0",
                        "/path/to/chat",
                        null,
                        "/path/to/options",
                        "noauth nodetach",
                        null,
                        null);
        assertEquals(
                "/dev/ttyACM0 /path/to/chat /data/vendor/ppp/chap-secrets"
                        + " /path/to/options noauth nodetach",
                config.toString());

        // Options file is set, options are not set, custom at command is set
        config =
                new PppConnectionCommand(
                        "/dev/ttyACM0",
                        "/path/to/chat",
                        null,
                        "/path/to/options",
                        "",
                        "ABORT 'BUSY'\n'OK' 'ATZ'\n'OK' 'ATDT*99***1#'\n",
                        null);
        assertEquals(
                "/dev/ttyACM0 /path/to/chat /data/vendor/ppp/chap-secrets /path/to/options ABORT 'BUSY'\n'OK' "
                        + "'ATZ'\n'OK' 'ATDT*99***1#'\n",
                config.toString());

        // Options file is set, options are not set, custom at command is set, path ti chat
        // is not set
        config =
                new PppConnectionCommand(
                        "/dev/ttyACM0",
                        null,
                        "chat",
                        "/path/to/options",
                        "",
                        "ABORT 'BUSY'\n'OK' 'ATZ'\n'OK' 'ATDT*99***1#'\n",
                        null);
        assertEquals("chat", config.getChatScriptParameter());
        assertEquals(
                "/dev/ttyACM0 chat /data/vendor/ppp/chap-secrets /path/to/options ABORT 'BUSY'\n"
                        + "'OK' 'ATZ'\n"
                        + "'OK' 'ATDT*99***1#'\n",
                config.toString());

        // Options file is not set, options are set, custom at command is set
        config =
                new PppConnectionCommand(
                        "/dev/ttyACM0",
                        "/path/to/chat",
                        null,
                        "",
                        "noauth nodetach",
                        "ABORT 'BUSY'\n'OK' 'ATZ'\n'OK' " + "'ATDT*99***1#'\n",
                        null);
        assertEquals(
                "/dev/ttyACM0 /path/to/chat /data/vendor/ppp/chap-secrets noauth nodetach ABORT 'BUSY'\n'OK' "
                        + "'ATZ'\n'OK' 'ATDT*99***1#'\n",
                config.toString());

        // Options are set, path to option file is set, custom AT commands are set
        config =
                new PppConnectionCommand(
                        "/dev/ttyACM0",
                        "/path/to/chat",
                        null,
                        "/path/to/options",
                        "noauth nodetach",
                        "ABORT 'BUSY'\n'OK' 'ATZ'\n'OK' 'ATDT*99***1#'\n",
                        null);
        assertEquals(
                "/dev/ttyACM0 /path/to/chat /data/vendor/ppp/chap-secrets /path/to/options noauth nodetach ABORT"
                        + " 'BUSY'\n'OK' 'ATZ'\n'OK' 'ATDT*99***1#'\n",
                config.toString());

        config =
                new PppConnectionCommand(
                        "/dev/ttyACM0",
                        null,
                        null,
                        "/path/to/options",
                        "noauth nodetach",
                        "ABORT 'BUSY'\n'OK' 'ATZ'\n'OK' 'ATDT*99***1#'\n",
                        null);
        assertEquals(
                "/dev/ttyACM0 null /data/vendor/ppp/chap-secrets /path/to/options noauth nodetach ABORT"
                        + " 'BUSY'\n'OK' 'ATZ'\n'OK' 'ATDT*99***1#'\n",
                config.toString());
    }

    @Test
    public void testGettersSetters() {
        String ttyDevice = "/dev/ttyACM0";
        String pathToChat = "/path/to/chat";
        String pathToOptions = "/path/to/options";
        String options = "noauth local";
        String customAtCommands = "ABORT 'BUSY'\n'OK' 'ATZ'\n'OK' 'ATDT*99***1#'\n";
        int pid = 5566;
        String pathToCustomChatFile = "/path/to/custom/chat_file.txt";

        PppConnectionCommand config =
                new PppConnectionCommand(
                        ttyDevice,
                        pathToChat,
                        null,
                        pathToOptions,
                        options,
                        customAtCommands,
                        null);

        assertEquals(0, config.getPppId());
        assertEquals(ttyDevice, config.getTtyDeviceName());
        assertEquals(pathToOptions, config.getPathToOptionsFile());
        assertEquals(options, config.getOptions());
        assertEquals(customAtCommands, config.getCustomAtCommand());

        config.setPppId(pid);
        assertEquals(pid, config.getPppId());
    }

    @Test
    public void testGetPppCommand() {

        PppConnectionCommand config =
                new PppConnectionCommand(
                        "/dev/ttyACM0",
                        "/path/to/chat",
                        null,
                        "/path/to/options",
                        "noauth nodetach",
                        null,
                        null);
        assertEquals(
                "2 /dev/ttyACM0 chapsecrets /data/vendor/ppp/chap-secrets"
                        + " file /path/to/options noauth nodetach connect \""
                        + PATH_TO_CHAT
                        + " -f "
                        + "/path/to/chat\" &",
                config.getPppCommand(true));

        config =
                new PppConnectionCommand(
                        "/dev/ttyACM0",
                        "/path/to/chat",
                        null,
                        "/path/to/options",
                        null,
                        null,
                        null);
        assertEquals(
                "2 /dev/ttyACM0 chapsecrets /data/vendor/ppp/chap-secrets"
                        + " file /path/to/options connect \""
                        + PATH_TO_CHAT
                        + " -f /path/to/chat\" &",
                config.getPppCommand(true));

        config =
                new PppConnectionCommand(
                        "/dev/ttyACM0", "/path/to/chat", null, null, "noauth nodetach", null, null);
        assertEquals(
                "2 /dev/ttyACM0 chapsecrets /data/vendor/ppp/chap-secrets"
                        + " noauth nodetach connect \""
                        + PATH_TO_CHAT
                        + " -f /path/to/chat\" &",
                config.getPppCommand(true));

        config =
                new PppConnectionCommand(
                        "/dev/ttyACM0",
                        "/path/to/chat",
                        null,
                        "/path/to/options",
                        null,
                        null,
                        null);
        assertEquals(
                "2 /dev/ttyACM0 chapsecrets /data/vendor/ppp/chap-secrets"
                        + " file /path/to/options connect \""
                        + PATH_TO_CHAT
                        + " -f /path/to/chat\" &",
                config.getPppCommand(true));

        config =
                new PppConnectionCommand(
                        "/dev/ttyACM0",
                        "/path/to/chat",
                        null,
                        "/path/to/options",
                        null,
                        "ABORT 'BUSY'",
                        null);
        assertEquals(
                "2 /dev/ttyACM0 chapsecrets /data/vendor/ppp/chap-secrets"
                        + " file /path/to/options connect \""
                        + PATH_TO_CHAT
                        + " ABORT 'BUSY'\" &",
                config.getPppCommand(true));

        config =
                new PppConnectionCommand(
                        "/dev/ttyACM0",
                        "/path/to/chat",
                        null,
                        "/path/to/options",
                        null,
                        null,
                        null);
        config.setPppId(1000);
        assertEquals("3 -INT 1000", config.getPppCommand(false));
    }

    @Test
    public void testDescribeContents() {
        PppConnectionCommand config =
                new PppConnectionCommand(
                        "/dev/ttyACM0",
                        "/path/to/chat",
                        null,
                        "/path/to/options",
                        "noauth nodetach",
                        null,
                        null);
        assertEquals(0, config.describeContents());
    }

    @Test
    public void testWriteToParcel() {
        String options = "noauth nodetach";
        String optionsActual = "";
        PppConnectionCommand config =
                new PppConnectionCommand(
                        "/dev/ttyACM0",
                        "/path/to/chat",
                        null,
                        "/path/to/options",
                        options,
                        "ABORT 'BUSY'\n'OK' 'ATZ'\n'OK' 'ATDT*99***1#'\n",
                        null);
        Parcel parcel = TestUtils.createParcel();

        config.writeToParcel(parcel, anyInt());
        parcel.setDataPosition(0);
        assertEquals("/dev/ttyACM0", parcel.readString());
        assertEquals("/path/to/chat", parcel.readString());
        assertNull(parcel.readString());
        assertEquals("/path/to/options", parcel.readString());
        optionsActual = parcel.readString();
        assertEquals(String.join("", options), String.join("", optionsActual));
        assertEquals("ABORT 'BUSY'\n'OK' 'ATZ'\n'OK' 'ATDT*99***1#'\n", parcel.readString());
        assertEquals("/data/vendor/ppp/chap-secrets", parcel.readString());
    }

    @Test
    public void testCreateFromParcel() {
        Parcel parcel = mock(Parcel.class);
        PppConnectionCommand config = PppConnectionCommand.CREATOR.createFromParcel(parcel);
        assertEquals("null null null", config.toString());
        PppConnectionCommand[] configArr = PppConnectionCommand.CREATOR.newArray(2);
        for (PppConnectionCommand ppp : configArr) {
            assertNull(ppp);
        }
    }

    @Test
    public void testChapCredentials() {
        PppConnectionCommand command =
                new PppConnectionCommand(
                        "/dev/ttyACM0",
                        "/path/to/chat",
                        null,
                        "/path/to/options",
                        null,
                        null,
                        null);
        assertFalse(command.isChapCredentialsValid());
        assertTrue(command.getAddSecretsCommand().isEmpty());

        command.setChapUsername(null);
        assertFalse(command.isChapCredentialsValid());
        command.setChapPassword(null);
        assertTrue(command.isChapCredentialsValid());
        command.setChapIpAddress(null);
        command.setChapServer(null);
        assertEquals("*", command.getChapPassword());
        assertEquals("*", command.getChapUsername());
        assertEquals("*", command.getChapServer());
        assertEquals("*", command.getChapIpAddress());
        assertEquals("5 ttyACM0\n*\n*\n*\n*", command.getAddSecretsCommand());
        assertEquals(
                "2 /dev/ttyACM0 chapsecrets /data/vendor/ppp/chap-secrets-ttyACM0"
                        + " file /path/to/options connect \"/vendor/odm/bin/chat -f /path/to/chat\" &",
                command.getPppCommand(true));
        command.setChapUsername("test@example.com");
        assertEquals(
                "2 /dev/ttyACM0 chapsecrets /data/vendor/ppp/chap-secrets-ttyACM0 name test@example.com"
                        + " file /path/to/options connect \"/vendor/odm/bin/chat -f /path/to/chat\" &",
                command.getPppCommand(true));
        assertTrue(command.toString().contains("ChapCreds exist"));
    }
}
