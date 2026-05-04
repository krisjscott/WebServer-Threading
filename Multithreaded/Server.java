package Multithreaded;

import java.io.IOException;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.function.Consumer;

public class Server {

    public Consumer<Socket> getConsumer(){
//        return new Consumer<Socket>() {
//            @Override
//            public void accept(Socket clientSocket) {
//                try{
//                    PrintWriter toClient = new PrintWriter(clientSocket.getOutputStream());
//                    toClient.print("Hello from the server");
//                    toClient.close();
//                    clientSocket.close();
//                }
//
//                catch(IOException e){
//                    e.printStackTrace();
//                }
//            }
//        };
        return (clientSocket)->{
            try{
                PrintWriter toClient = new PrintWriter(clientSocket.getOutputStream());
                toClient.print("Hello from the server");
                toClient.close();
                clientSocket.close();
            }

            catch(IOException e){
                e.printStackTrace();
            }
        };

    }

    public static void main(String[] args) throws IOException {
        int port = 8080;
        Server server = new Server();
        ServerSocket serverSocket = new ServerSocket(port);
        try{
            serverSocket.setSoTimeout(10000);
            serverSocket.getSoTimeout();
            serverSocket.getInetAddress();
            System.out.println("Server is listening on port: "+port);
            while(true){
                Socket acceptedSocket = serverSocket.accept();
                Thread thread = new Thread(()->server.getConsumer().accept(acceptedSocket));
                thread.start();

            }
        } catch (Exception e) {
            System.out.println(e);
        }
    }
}
