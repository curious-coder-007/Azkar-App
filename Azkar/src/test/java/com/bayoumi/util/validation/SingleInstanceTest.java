package com.bayoumi.util.validation;

import org.junit.Test;

import java.net.InetAddress;
import java.net.ServerSocket;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class SingleInstanceTest {

    @Test
    public void notifyReturnsTrueWhenInstanceIsListening() throws Exception {
        InetAddress loopback = InetAddress.getLoopbackAddress();
        try (ServerSocket server = new ServerSocket(0, 1, loopback)) {
            assertTrue(SingleInstance.notifyRunningInstance(loopback, server.getLocalPort()));
        }
    }

    @Test
    public void notifyReturnsFalseWhenNothingIsListening() throws Exception {
        InetAddress loopback = InetAddress.getLoopbackAddress();
        int port;
        try (ServerSocket server = new ServerSocket(0, 1, loopback)) {
            port = server.getLocalPort();
        }
        assertFalse(SingleInstance.notifyRunningInstance(loopback, port));
    }
}
