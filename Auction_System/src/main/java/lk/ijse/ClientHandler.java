package lk.ijse;


import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.Socket;

public class ClientHandler implements Runnable {
    Socket socket;
    DataInputStream dis;
    DataOutputStream dos;
    String clientName;

    public ClientHandler(Socket socket) throws IOException {
        this.socket = socket;
        this.dis = new DataInputStream(socket.getInputStream());
        this.dos = new DataOutputStream(socket.getOutputStream());
    }

    @Override
    public void run() {
        try {
            clientName = dis.readUTF();
            System.out.println("Client Connected: " + clientName);
            sendMessage("INFO " + Server.itemName + " " + Server.highestBid + " " + Server.highestBidder);

            while (Server.isRunning) {
                String msg = dis.readUTF();
                if (msg.startsWith("BID")) {
                    double amount = Double.parseDouble(msg.split(" ")[1]);

                    if (amount > Server.highestBid) {
                        Server.highestBid = amount;
                        Server.highestBidder = clientName;
                        System.out.println("BID ACCEPTED - " + clientName + ": LKR " + amount + " (new highest)");
                        Server.broadcast("UPDATE " + amount + " " + clientName);
                    } else {
                        System.out.println("BID REJECTED - " + clientName + ": LKR " + amount + " (too low)");
                        sendMessage("REJECT Bid must be higher than LKR " + Server.highestBid);
                    }
                }
            }
        } catch (IOException e) {
            Server.clients.remove(this);
        }
    }

    public void sendMessage(String msg) {
        try {
            dos.writeUTF(msg);
            dos.flush();
        } catch (IOException e) { }
    }
}