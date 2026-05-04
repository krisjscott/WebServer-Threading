package SingleThreaded;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.InetAddress;
import java.net.Socket;
import java.net.UnknownHostException;

public class Client {
    public void run()throws UnknownHostException, IOException {
        try {
            int port = 8080;
            InetAddress address = InetAddress.getByName("localhost");
            Socket socket = new Socket(address, port);
            try{
                PrintWriter toSocket = new PrintWriter(socket.getOutputStream(), true);
                BufferedReader fromSocket = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                toSocket.println("Hello from Client"+ socket.getLocalSocketAddress());
                String Line = fromSocket.readLine();
                System.out.println("Response: "+Line);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }

        catch (IOException e){
            e.printStackTrace();
        }
    }

    public static void main(String[] args){
        try{
            Client client = new Client();
            client.run();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
