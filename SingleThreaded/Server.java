package SingleThreaded;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.Buffer;

import static java.net.Socket.*;

public class Server
{

    public void run() throws IOException {
        int port = 8080;
        ServerSocket Socket;
        Socket = new ServerSocket(port);
        Socket.setSoTimeout(10000);
        while(true){
            try{
                System.out.println("Server is listening on port "+port);
                Socket acceptedConnection = Socket.accept();

                System.out.println("Connection accepted on "+ acceptedConnection);
                PrintWriter toClient = new PrintWriter(acceptedConnection.toString());
                BufferedReader fromClient = new BufferedReader(new InputStreamReader(acceptedConnection.getInputStream()));
                toClient.println("Hello from the server");
                toClient.close();
                fromClient.close();
                Socket.close();
            }
            catch(IOException ex){
                ex.printStackTrace();
            }
        }
    }

    public static void main(String[] args){
        Server server = new Server();
        try{
            server.run();
        }
        catch(IOException ex){
            ex.printStackTrace();
        }
    }
}