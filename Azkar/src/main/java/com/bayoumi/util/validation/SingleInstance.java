package com.bayoumi.util.validation;

import com.bayoumi.util.Logger;
import javafx.application.Platform;
import javafx.stage.Stage;

import java.io.IOException;
import java.io.PrintWriter;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.Scanner;

/**
 * @author Bayoumi
 */
public class SingleInstance {

    private static SingleInstance singleInstance = null;
    private final int PORT = 12347;
    private ServerSocket server;
    private Stage currentStage;

    private SingleInstance() {
        singleInstanceApplicationCheck();
    }

    public static SingleInstance getInstance() {
        if (singleInstance == null) {
            singleInstance = new SingleInstance();
        }
        return singleInstance;
    }

    public Stage getCurrentStage() {
        return currentStage;
    }

    public void setCurrentStage(Stage currentStage) {
        this.currentStage = currentStage;
    }

    private void singleInstanceApplicationCheck() {
        try {
            InetAddress localAddress = InetAddress.getLoopbackAddress();
            Logger.debug("Single instance address: " + localAddress + ":" + PORT);
            server = new ServerSocket(PORT, 1, localAddress);
            Logger.debug("Server Online ...");
            // listen to other Instances
            new Thread(() -> {
                try {
                    while (true) {
                        Socket serverClient = server.accept();  //server accept the client connection request
                        listenToInstance(serverClient);
                    }
                } catch (Exception ex) {
                    Logger.error("Error in => listen to other Instances", ex, getClass().getName() + ".singleInstanceApplicationCheck()");
                }
            }).start();
        } catch (IOException iOException) {
            // port is taken -> maybe there is a running instance, notify it to be on Top
            if (notifyRunningInstance(InetAddress.getLoopbackAddress(), PORT)) {
                System.exit(0);
            }
            // nobody answered: the lock could not be taken for another reason, so don't block the app
            Logger.error("Could not bind port " + PORT + " and no running instance answered, starting anyway",
                    iOException, getClass().getName() + ".singleInstanceApplicationCheck()");
        } catch (Exception ex) {
            Logger.error("Single instance check failed, starting anyway", ex, getClass().getName() + ".singleInstanceApplicationCheck()");
        }
    }

    private void listenToInstance(Socket serverClient) {
        try {
            String clientMessage;
            Scanner scan = new Scanner(serverClient.getInputStream());
            while (scan.hasNext()) {
                clientMessage = scan.next();
                Logger.debug("Other Instance: " + clientMessage);
                Platform.runLater(this::openCurrentStage);
            }
        } catch (IOException ex) {
            Logger.error("Error in => listen to other Instances => ", ex, getClass().getName() + ".listenToInstance()");
        }
    }

    /**
     * @return true if a running instance accepted the message
     */
    static boolean notifyRunningInstance(InetAddress address, int port) {
        try (Socket socket = new Socket(address, port)) {
            Logger.debug("Connection Success ...");
            PrintWriter pw = new PrintWriter(socket.getOutputStream(), true);
            pw.println("1");
            return !pw.checkError();
        } catch (Exception e) {
            Logger.error("Exception in Connecting to server : ", e, SingleInstance.class.getName() + ".notifyRunningInstance()");
            return false;
        }
    }

    public void openCurrentStage() {
        Platform.runLater(() -> {
            if (currentStage == null) {
                Logger.debug("null");
                System.exit(0);
            } else if (currentStage.isIconified()) {
                Logger.debug("isIconified");
                currentStage.setIconified(false);
            } else if (!currentStage.isShowing()) {
                Logger.debug("not isShowing");
                currentStage.show();
                currentStage.toFront();
            } else {
                Logger.debug("setAlwaysOnTop");
                currentStage.setAlwaysOnTop(true);
                currentStage.setAlwaysOnTop(false);
            }
        });
    }
}
