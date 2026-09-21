import java.net.Socket;
import java.net.ServerSocket;
import java.lang.Thread;
import java.io.IOException;

public class Server {
	public static void main(String[] args) {
		try (
			ServerSocket serverSocket = new ServerSocket(1234);
		) {
			do {
				try {
					Socket socket = serverSocket.accept();
					Runnable reqProcessor = new ServerProcessor(socket);
					new Thread(reqProcessor).start();
				} catch (IOException ex) {
					System.out.println("The server could not accept the connection.");
				}
			} while (true);
		} catch (IOException ex) {
			System.out.println("The server could not listen to port.");
		}
	}
}
