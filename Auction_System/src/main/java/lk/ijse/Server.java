package lk.ijse;

import java.io.*;
import java.net.*;
import java.util.*;

public class Server {
    static double highestBid = 5000.0;
    static String highestBidder = "None";
    static String itemName = "Vintage Watch";
    static ArrayList<ClientHandler> clients = new ArrayList<>();
    static boolean isRunning = true;

    public static void main(String[] args) throws IOException {
        ServerSocket serverSocket = new ServerSocket(6000);
        System.out.println("[Auction Server Started - Port 6000]");
        System.out.println("[Item: " + itemName + " | Starting Price: LKR " + highestBid + "]");

        new Thread(new Runnable() {
            @Override
            public void run() {
                Scanner scanner = new Scanner(System.in);
                while (isRunning) {
                    if (scanner.nextLine().equalsIgnoreCase("END")) {
                        isRunning = false;
                        broadcast("FINISH " + highestBidder + " " + highestBid);
                        System.out.println("\n[Auction Closed] Winner: " + highestBidder + " - LKR " + highestBid);
                    }
                }
            }
        }).start();

        while (isRunning) {
            try {
                Socket socket = serverSocket.accept();
                ClientHandler handler = new ClientHandler(socket);
                clients.add(handler);
                new Thread(handler).start();
            } catch (Exception e) {
                break;
            }
        }
    }

    public static void broadcast(String msg) {
        for (ClientHandler handler : clients) {
            handler.sendMessage(msg);
        }
    }
}

