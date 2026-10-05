import java.io.PrintWriter;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.BufferedReader;
import java.io.Reader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.Socket;

public class ServerProcessor implements Runnable {
	private Socket socket;

	public ServerProcessor(Socket socket) {
		this.socket = socket;
	}

	@Override
	public void run() {
		System.out.println("Request to be processed...");

		try {
			InputStream inStream = socket.getInputStream();
			Reader streamReader = new InputStreamReader(inStream);
			BufferedReader bufReader = new BufferedReader(streamReader);
			System.out.println("Input stream ready...");

			final String received = bufReader.readLine();
			System.out.println("Message received: " + received);

			OutputStream outStream = socket.getOutputStream();
			PrintWriter writer = new PrintWriter(outStream, true);

			writer.print("I received " + received + "!\n");
			writer.flush();
			System.out.println("Answer sent...");
		} catch (IOException ex) {
			System.out.println("Server could not process request.");
		} finally {
			try {
				socket.close();
			} catch (IOException ex) {
				System.out.println("Server could not close socket.");
			}
		}
	}
}
