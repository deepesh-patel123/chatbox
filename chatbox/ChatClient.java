import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.net.*;

class ChatClient extends JFrame implements ActionListener {

    JTextArea area;
    JTextField field;
    JButton send;

    Socket s;
    BufferedReader br;
    PrintWriter out;

    static boolean opened = false; // 🔥 control flag

    ChatClient() {
        setTitle("Chat Client");
        setSize(400, 500);
        setLayout(new BorderLayout());

        area = new JTextArea();
        area.setEditable(false);

        field = new JTextField();
        send = new JButton("Send");

        JPanel p = new JPanel(new BorderLayout());
        p.add(field, BorderLayout.CENTER);
        p.add(send, BorderLayout.EAST);

        add(new JScrollPane(area), BorderLayout.CENTER);
        add(p, BorderLayout.SOUTH);

        send.addActionListener(this);
        field.addActionListener(this);

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setVisible(true);

        field.requestFocus();

        // 🔥 MINIMIZE EVENT
        addWindowStateListener(new WindowStateListener() {
            public void windowStateChanged(WindowEvent e) {
                if ((e.getNewState() & Frame.ICONIFIED) == Frame.ICONIFIED) {

                    // 🔥 sirf ek baar new window open hogi
                    if (!opened) {
                        opened = true;

                        SwingUtilities.invokeLater(() -> {
                            new ChatClient();
                        });
                    }
                }
            }
        });

        connect();
        receive();
    }

    void connect() {
        try {
            s = new Socket("127.0.0.1", 8080);
            br = new BufferedReader(new InputStreamReader(s.getInputStream()));
            out = new PrintWriter(s.getOutputStream(), true);
            area.append("Connected to server\n");
        } catch (Exception e) {
            area.append("Connection Error\n");
        }
    }

    void receive() {
        new Thread(() -> {
            try {
                String msg;
                while ((msg = br.readLine()) != null) {
                    area.append("Friend: " + msg + "\n");
                }
            } catch (Exception e) {
                area.append("Disconnected\n");
            }
        }).start();
    }

    public void actionPerformed(ActionEvent e) {
        String msg = field.getText().trim();

        if (msg.equals("")) return;

        area.append("You: " + msg + "\n");
        out.println(msg);

        field.setText("");
        field.requestFocus();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new ChatClient();
        });
    }
}