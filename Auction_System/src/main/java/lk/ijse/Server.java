package lk.ijse;

import java.io.*;
import java.net.*;
import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;

public class Server {
    private static final int PORT = 6000;
    private static double highestBid = 5000.0;
    private static String highestBidder = "None";
    private static final String ITEM_NAME = "Vintage Watch";
    private static final List<ClientHandler> clients = new CopyOnWriteArrayList<>();
    private static boolean isAuctionOpen = true;

    public static void main(String[] args) throws IOException {
        ServerSocket serverSocket = new ServerSocket(PORT);
        System.out.println("--- AUCTION SERVER STARTED ---");
        System.out.println("Item: " + ITEM_NAME + " | Min Price: LKR " + highestBid);
        System.out.println("Type 'END' and press Enter to close the auction.");

        new Thread(() -> {
            Scanner sc = new Scanner(System.in);
            while (isAuctionOpen) {
                String input = sc.nextLine();
                if (input.equalsIgnoreCase("END")) {
                    isAuctionOpen = false;
                    broadcast("FINISH|" + highestBidder + "|" + highestBid);
                    System.out.println("Auction closed. Winner: " + highestBidder);
                }
            }
        }).start();

        while (isAuctionOpen) {
            try {
                Socket socket = serverSocket.accept();
                ClientHandler ch = new ClientHandler(socket);
                clients.add(ch);
                new Thread(ch).start();
            } catch (Exception e) {
                break;
            }
        }
    }

    public static void broadcast(String msg) {
        for (ClientHandler ch : clients) {
            ch.send(msg);
        }
    }

    static class ClientHandler implements Runnable {
        private Socket socket;
        private DataInputStream dis;
        private DataOutputStream dos;
        private String name;

        public ClientHandler(Socket socket) {
            try {
                this.socket = socket;
                this.dis = new DataInputStream(socket.getInputStream());
                this.dos = new DataOutputStream(socket.getOutputStream());
            } catch (IOException e) { e.printStackTrace(); }
        }

        @Override
        public void run() {
            try {
                String joinInfo = dis.readUTF();
                this.name = joinInfo.split("\\|")[1];
                System.out.println("[JOIN] " + name + " connected.");

                send("START|" + ITEM_NAME + "|" + highestBid + "|" + highestBidder);

                while (isAuctionOpen) {
                    String msg = dis.readUTF();
                    if (msg.startsWith("BID|")) {
                        double amount = Double.parseDouble(msg.split("\\|")[1]);
                        checkBid(amount);
                    } else if (msg.equals("EXIT")) {
                        break;
                    }
                }
            } catch (Exception e) {
                System.out.println("[EXIT] " + name + " disconnected.");
            } finally {
                clients.remove(this);
            }
        }

        private synchronized void checkBid(double amount) throws IOException {
            if (amount > highestBid) {
                highestBid = amount;
                highestBidder = this.name;
                System.out.println("[NEW BID] " + amount + " by " + name);
                broadcast("UPDATE|" + highestBid + "|" + highestBidder);
            } else {
                dos.writeUTF("REJECT|Your bid must be higher than LKR " + highestBid);
                dos.flush();
            }
        }

        public void send(String msg) {
            try {
                dos.writeUTF(msg);
                dos.flush();
            } catch (Exception e) { }
        }
    }
}