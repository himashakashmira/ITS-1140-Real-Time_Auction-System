package lk.ijse;

import java.io.IOException;

public class ServerInitializer {
    public static void main(String[] args) {
        try {
            Server.main(args);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}