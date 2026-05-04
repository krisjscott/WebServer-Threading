package Pooling;

import java.io.IOException;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;


public class Server {
    ExecutorService threadPool = Executors.newCachedThreadPool();

   public Server(int pool){
       this.threadPool = Executors.newFixedThreadPool(pool);
   }

   public void handleClient(Socket clientSocket) throws IOException {
       try(PrintWriter toSocket = new PrintWriter(clientSocket.getOutputStream(), true)){
           toSocket.println("Hello from Server" + clientSocket.getInetAddress().getHostName());
       }
   }
    public static void main(String[] args) throws IOException {
        int port = 8080;
        int pool = 10;
        Server server = new Server(pool);

        try{
            ServerSocket serverSocket = new ServerSocket(port);
            serverSocket.setSoTimeout(70000);
            System.out.println("Server is listening on port: "+port);

            serverSocket.getSoTimeout();
            serverSocket.getInetAddress();

            while(true){
                Socket acceptedSocket = serverSocket.accept();

                server.threadPool.execute(() -> {
                    try {
                        server.handleClient(acceptedSocket);
                    } catch (IOException e) {
                        throw new RuntimeException(e);
                    }
                });
            }
        } catch (Exception e) {
            System.out.println(e);
        }
        finally {
            server.threadPool.shutdown();
        }
    }
}
