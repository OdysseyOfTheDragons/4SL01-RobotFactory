import java.net.InetAddress;
import java.net.Socket;
import java.io.OutputStream;
import java.io.PrintWriter;
import java.io.BufferedWriter;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.Reader;
import java.io.Writer;
import java.io.BufferedReader;
import java.io.IOException;

public class Client {
	public static void main(String[] args) {
		Socket socket = null;

		try {
			InetAddress netAddr = InetAddress.getByName("127.0.0.1");
			socket = new Socket(netAddr, 1234);
			System.out.println("Connected...");
			
			OutputStream outStream = socket.getOutputStream();
			Writer streamWriter = new OutputStreamWriter(outStream);
			BufferedWriter bufWriter = new BufferedWriter(streamWriter);

			bufWriter.write("Hello, World\n");
			bufWriter.flush();
			System.out.println("Message sent...");

			InputStream inStream = socket.getInputStream();
			Reader streamReader = new InputStreamReader(inStream);
			BufferedReader bufReader = new BufferedReader(streamReader);
			System.out.println("Input stream ready...");

			final String received = bufReader.readLine();

			System.out.println("Client received: " + received);
		} catch (IOException ex) {
			System.out.println("Client could not interract with server.");
		} finally {
			try {
				if (socket != null) {
					socket.close();
				}
			}
			catch (IOException ex) {
				System.out.println("Client could not close socket.");
			}
		}
	}
}
