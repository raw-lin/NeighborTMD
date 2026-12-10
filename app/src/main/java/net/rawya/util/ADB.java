package net.rawya.util;

/**
 * Copyright (c) RawYa HOME. All rights reserved.
 * <pre>
 * $Author:$
 * $Revision: $
 * $Date:  $
 *
 * Description: $RCSfile: $
 * </pre>
 */
public class ADB {

    private static final String LOG_TAG = ADB.class.getName();

    private static final String TCPIP_PORT = "5555";
    private final ShellUtil commandLine;
    private final ADBParser adbParser;
    //private Project project;

    /*
    adb shell ip -f inet addr show wlan0
    su
    setprop service.adb.tcp.port 5555
    stop adbd
    start adbd

    To tell the ADB daemon return to listening over USB
    adb usb
     */

    public ADB(ShellUtil commandLine, ADBParser adbParser) {
        this.commandLine = commandLine;
        this.adbParser = adbParser;
    }
}
