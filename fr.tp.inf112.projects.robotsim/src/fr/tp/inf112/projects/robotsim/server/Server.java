package fr.tp.inf112.projects.robotsim.server;

import java.net.Socket;
import java.net.ServerSocket;
import java.lang.Thread;
import java.io.IOException;
import java.util.logging.Logger;

import fr.tp.inf112.projects.canvas.model.CanvasChooser;
import fr.tp.inf112.projects.canvas.view.FileCanvasChooser;
import fr.tp.inf112.projects.robotsim.model.FactoryPersistenceManager;

public class Server {
	public static int PORT = 1234;
	public static String filesystem = "./server_filesystem/";
	private static Logger LOGGER = Logger.getLogger(Server.class.getName());

	public static void main(String[] args) {
		CanvasChooser canvasChooser = new FileCanvasChooser("factory", "Puck Factory");
		FactoryPersistenceManager factoryPersistenceMgr = new FactoryPersistenceManager(canvasChooser);

		try (
			ServerSocket serverSocket = new ServerSocket(PORT);
		) {
			LOGGER.info("Server ready...");
			
			// This one needs to be printed to stdout, so the Launch Group
			// from Eclipse knows that the server is ready, and can launch
			// Spring boot.
			System.out.println("Server ready...");

			do {
				try {
					Socket socket = serverSocket.accept();
					Runnable reqProcessor = new ServerProcessor(socket, factoryPersistenceMgr);

					LOGGER.info("New client connected...");
					new Thread(reqProcessor).start();
				} catch (IOException ex) {
					LOGGER.severe("The server could not accept a communication.");
				}
			} while (true);
		} catch (IOException ex) {
			LOGGER.severe("The server could not listen to port.");
		}
	}
}
