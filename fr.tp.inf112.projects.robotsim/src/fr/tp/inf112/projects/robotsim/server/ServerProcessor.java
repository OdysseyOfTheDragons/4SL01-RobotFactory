package fr.tp.inf112.projects.robotsim.server;

import java.util.stream.Stream;
import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.OutputStream;
import java.util.logging.Logger;
import java.net.Socket;

import fr.tp.inf112.projects.canvas.model.Canvas;
import fr.tp.inf112.projects.robotsim.model.FactoryPersistenceManager;
import java.io.File;

public class ServerProcessor implements Runnable {
	private static Logger LOGGER = Logger.getLogger(ServerProcessor.class.getName());

	private Socket socket;
	private FactoryPersistenceManager factoryPersistenceMgr;

	public ServerProcessor(Socket socket, FactoryPersistenceManager factoryPersistenceMgr) {
		this.socket = socket;
		this.factoryPersistenceMgr = factoryPersistenceMgr;
	}

	/**
	 * Writes the factory to a file, whose name is specified by the factory's
	 * id.
	 *
	 * @param factory - the factory to save
	 */
	private void persist(Canvas canvas) throws IOException {
		try {
			this.factoryPersistenceMgr.persist(canvas);
		} catch (IOException ex) {
			LOGGER.severe("Persist canvas failed");
			throw ex;
		}
	}

	/**
	 * Reads the factory from a file.
	 *
	 * @param filename - the file that stored the factory
	 */
	private Canvas read(String filename) throws IOException {
		try {
			return this.factoryPersistenceMgr.read(filename);
		} catch (IOException ex) {
			LOGGER.severe("Read canvas failed");
			throw ex;
		}
	}

	/**
	 * Browses the saved canvas around the server.
	 */
	private String[] browse() {
		File[] match = new File(Server.filesystem).listFiles();
		return Stream.of(match).map(File::getName).toArray(String[]::new);
	}

	@Override
	public void run() {
		try {
			OutputStream outStream = socket.getOutputStream();
			OutputStream streamWriter = new BufferedOutputStream(outStream);
			ObjectOutputStream objWriter = new ObjectOutputStream(streamWriter);
			objWriter.flush();

			LOGGER.info("Server's writer ready");

			InputStream inStream = socket.getInputStream();
			InputStream streamReader = new BufferedInputStream(inStream);
			ObjectInputStream objReader = new ObjectInputStream(streamReader);
			
			LOGGER.info("Server's reader ready");

			do {
				// Read what the client wants.
				final Object receivedObj = objReader.readObject();
				LOGGER.info("Object received");

				if (receivedObj instanceof String) {
					// The user wants to read a factory.
					String filename = (String) receivedObj;

					if (filename.equals("#?")) {
						LOGGER.info("Client wants to browse");
						String[] files = this.browse();
						objWriter.writeObject(files);
						objWriter.flush();
					} else {
						LOGGER.info("Client wants to read " + filename);
						Canvas clientCanvas = this.read(filename);
						objWriter.writeObject(clientCanvas);
						objWriter.flush();
					}
				} else if (receivedObj instanceof Canvas) {
					Canvas canvas = (Canvas) receivedObj;
					LOGGER.info("Client wants to persist " + canvas.getId());
					this.persist(canvas);
				} else {
					LOGGER.info("Unknown command...");
				}

				LOGGER.info("Command executed with success");
			} while (true);
		} catch (ClassNotFoundException | IOException ex) {
			LOGGER.severe("Could not execute request.");
		} finally {
			try { this.socket.close(); }
			catch (IOException ex) {
				LOGGER.severe("Server could not close socket.");
			}
		}
	}
}
