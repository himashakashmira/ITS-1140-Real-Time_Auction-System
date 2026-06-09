package lk.ijse;

import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.io.*;
import java.net.Socket;
import java.util.Optional;

public class ClientController {
    @FXML
    private Label lblUser, lblItem, lblHighBid;
    @FXML
    private TextArea txtArea;
    @FXML
    private TextField txtAmount;
    @FXML
    private Button btnBid, btnQuit;

    private DataInputStream dis;
    private DataOutputStream dos;
    private String username;

    public void initialize() {
        TextInputDialog dialog = new TextInputDialog("User");
        dialog.setTitle("Auction Join");
        dialog.setHeaderText("Enter Username:");
        Optional<String> result = dialog.showAndWait();
        username = result.orElse("Guest");
        lblUser.setText("User: " + username);

        new Thread(() -> {
            try {
                Socket socket = new Socket("localhost", 6000);
                dis = new DataInputStream(socket.getInputStream());
                dos = new DataOutputStream(socket.getOutputStream());

                dos.writeUTF("JOIN|" + username);

                while (true) {
                    String msg = dis.readUTF();
                    String[] data = msg.split("\\|");

                    Platform.runLater(() -> {
                        if (data[0].equals("START")) {
                            lblItem.setText("Item: " + data[1]);
                            lblHighBid.setText("Highest Bid: LKR " + data[2] + " (" + data[3] + ")");
                        } else if (data[0].equals("UPDATE")) {
                            lblHighBid.setText("Highest Bid: LKR " + data[1] + " (" + data[2] + ")");
                            txtArea.appendText(">>> New high bid: LKR " + data[1] + " by " + data[2] + "\n");
                        } else if (data[0].equals("REJECT")) {
                            txtArea.appendText("[REJECT] " + data[1] + "\n");
                        } else if (data[0].equals("FINISH")) {
                            txtArea.appendText("\n--- AUCTION CLOSED ---\nWinner: " + data[1] + " (LKR " + data[2] + ")\n");
                            btnBid.setDisable(true);
                            txtAmount.setDisable(true);
                        }
                    });
                }
            } catch (Exception e) {
                Platform.runLater(() -> txtArea.appendText("Connection error.\n"));
            }
        }).start();
    }

    @FXML
    void btnBidOnAction(ActionEvent event) {
        try {
            String val = txtAmount.getText();
            if (!val.isEmpty()) {
                dos.writeUTF("BID|" + val);
                dos.flush();
                txtAmount.clear();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    void btnQuitOnAction(ActionEvent event) {
        try {
            dos.writeUTF("EXIT");
            System.exit(0);
        } catch (Exception e) {
            System.exit(0);
        }
    }
}