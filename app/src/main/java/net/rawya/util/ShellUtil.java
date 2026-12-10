package net.rawya.util;

import android.util.Log;

import org.apache.commons.lang3.exception.ExceptionUtils;

import java.io.BufferedReader;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;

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
public class ShellUtil {

    private static final String LOG_TAG = ShellUtil.class.getName();

    public static String executeCommand(String command) {
        //System.out.println("[ShellUtil] command: " + command);

        int result = -1;
        Process process;
        StringBuilder stringBuilder = new StringBuilder();
        try {
            process = Runtime.getRuntime().exec("su; " + command);
            result = process.waitFor();
            //System.out.println("[ShellUtil] result: " + result);

            DataOutputStream os = null;
            InputStreamReader in = new InputStreamReader(process.getInputStream());
            BufferedReader errorResult = new BufferedReader(new InputStreamReader(process.getErrorStream()));
            String s;

            BufferedReader reader = new BufferedReader(in);
            String line;
            while ((line = reader.readLine()) != null) {
                stringBuilder.append(line + "\n");
            }

            StringBuilder successMsg = new StringBuilder();

            StringBuilder errorMsg = new StringBuilder();
            while ((s = errorResult.readLine()) != null) {
                errorMsg.append(s);
            }

            //System.out.println("[ShellUtil] errorMsg: " + errorMsg);
        } catch (Throwable t) {
            //System.err.println("[ShellUtil] Throwable: " + ExceptionUtils.getMessage(t));
            //System.err.println("[ShellUtil] Throwable : " + ExceptionUtils.getStackTrace(t));
        }
        return stringBuilder.toString();
    }
}
