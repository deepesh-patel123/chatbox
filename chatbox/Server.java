import java.io.*;
import java.net.*;

public class Server {
    public static void main(String[] args) {
        try {
            ServerSocket ss = new ServerSocket(8080);
            System.out.println("Server started...");

            Socket s1 = ss.accept();
            System.out.println("Client 1 connected");

            Socket s2 = ss.accept();
            System.out.println("Client 2 connected");

            BufferedReader br1 = new BufferedReader(new InputStreamReader(s1.getInputStream()));
            PrintWriter out1 = new PrintWriter(s1.getOutputStream(), true);

            BufferedReader br2 = new BufferedReader(new InputStreamReader(s2.getInputStream()));
            PrintWriter out2 = new PrintWriter(s2.getOutputStream(), true);

            new Thread(() -> {
                try {
                    String msg;
                    while ((msg = br1.readLine()) != null) {
                        out2.println(msg);
                    }
                } catch (Exception e) {}
            }).start();

            new Thread(() -> {
                try {
                    String msg;
                    while ((msg = br2.readLine()) != null) {
                        out1.println(msg);
                    }
                } catch (Exception e) {}
            }).start();

        } catch (Exception e) {
            System.out.println(e);
        }
    }
}