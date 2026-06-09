package lk.ijse;

import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.Socket;
import java.util.Optional;

public class ClientController {

    @FXML
    private Label lblUsername, lblItem, lblHighBid;
    @FXML
    private TextArea txtArea;
    @FXML
    private TextField txtAmount;
    @FXML
    private Button btnBid;

    private DataInputStream dis;
    private DataOutputStream dos;
    private String name;

    public void initialize() {
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Auction");
        dialog.setHeaderText("Enter your name:");
        Optional<String> result = dialog.showAndWait();
        name = result.get();
        lblUsername.setText("Username: " + name);

        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    Socket socket = new Socket("localhost", 6000);
                    dis = new DataInputStream(socket.getInputStream());
                    dos = new DataOutputStream(socket.getOutputStream());

                    dos.writeUTF(name);

                    while (true) {
                        String msg = dis.readUTF();
                        String[] parts = msg.split(" ");

                        Platform.runLater(() -> {
                            if (parts[0].equals("INFO")) {
                                lblItem.setText("Item: " + parts[1]);
                                lblHighBid.setText("Current Highest Bid: LKR " + parts[2]);
                            } else if (parts[0].equals("UPDATE")) {
                                lblHighBid.setText("Current Highest Bid: LKR " + parts[1]);
                                txtArea.appendText("New bid accepted: " + parts[1] + " by " + parts[2] + "\n");
                            } else if (parts[0].equals("REJECT")) {
                                txtArea.appendText("[REJECTED] " + msg.substring(7) + "\n");
                            } else if (parts[0].equals("FINISH")) {
                                txtArea.appendText("\n--- AUCTION CLOSED ---\nWinner: " + parts[1] + " with LKR " + parts[2] + "\n");
                                btnBid.setDisable(true);
                                txtAmount.setDisable(true);
                            }
                        });
                    }
                } catch (Exception e) {
                }
            }
        }).start();
    }

    @FXML
    void btnBidOnAction(ActionEvent event) {
        try {
            dos.writeUTF("BID " + txtAmount.getText());
            dos.flush();
            txtAmount.clear();
        } catch (IOException e) {
        }
    }

    @FXML
    void btnDisconnectOnAction(ActionEvent event) {
        System.exit(0);
    }
}