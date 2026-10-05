package fr.tp.inf112.projects.robotsim.model;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.OutputStream;
import java.util.logging.Logger;

import java.net.InetAddress;
import java.net.Socket;
import java.io.BufferedWriter;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.Reader;
import java.io.Writer;
import java.io.BufferedReader;
import java.util.List;

import fr.tp.inf112.projects.canvas.model.Canvas;
import fr.tp.inf112.projects.canvas.model.CanvasChooser;
import fr.tp.inf112.projects.canvas.model.impl.AbstractCanvasPersistenceManager;
import fr.tp.inf112.projects.robotsim.server.Server;

import javax.swing.filechooser.FileNameExtensionFilter;

public class RemoteFactoryPersistenceManager extends AbstractCanvasPersistenceManager {
	private Socket socket;
	private ObjectOutputStream objWriter;
	private ObjectInputStream objReader;

	private static final Logger LOGGER = Logger.getLogger(RemoteFactoryPersistenceManager.class.getName());
	
	public RemoteFactoryPersistenceManager(final CanvasChooser canvasChooser) {
		super(canvasChooser);

		try {
			InetAddress netAddr = InetAddress.getByName("127.0.0.1");
			socket = new Socket(netAddr, Server.PORT);
			LOGGER.info("Connected...");

			OutputStream outStream = socket.getOutputStream();
			OutputStream bufOutWriter = new BufferedOutputStream(outStream);
			objWriter = new ObjectOutputStream(bufOutWriter);
			objWriter.flush();

			LOGGER.info("Client's writer ready");

			InputStream inStream = socket.getInputStream();
			InputStream bufInStream = new BufferedInputStream(inStream);
			objReader = new ObjectInputStream(bufInStream);
			
			LOGGER.info("Client's reader ready");
		} catch (IOException ex) {
			LOGGER.severe("Client could not interract with server.");

			try {
				if (socket != null) { socket.close(); }
				socket = null;
			} catch (IOException _ex) {
				LOGGER.severe("Client could not close socket.");
			}
		}
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public Canvas read(final String canvasId) throws IOException {
		// We send the ID to the server, and read the response.
		try {
			objWriter.writeObject(canvasId);
			objWriter.flush();

			LOGGER.info("> Sent");

			Canvas canvas = (Canvas) objReader.readObject();

			LOGGER.info("< Received");
			return canvas;
		}
		catch (ClassNotFoundException | IOException ex) {
			throw new IOException(ex);
		}
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public void persist(Canvas canvasModel) throws IOException {
		// We send the canvas to the server.
		objWriter.writeObject(canvasModel);
		objWriter.flush();

		LOGGER.info("> Sent");
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public boolean delete(final Canvas canvasModel)
	throws IOException {
		final File canvasFile = new File(canvasModel.getId());
		
		return canvasFile.delete();
	}

	/**
	 * Queries a list of saved canvas on the server's computer.
	 */
	@SuppressWarnings("unchecked")
	public String[] browse() throws IOException {
		try {
			objWriter.writeObject("#?");
			objWriter.flush();

			LOGGER.info("> Sent");

			String[] files = (String[]) objReader.readObject();

			LOGGER.info("< Received");
			return files;
		} catch (ClassNotFoundException | IOException ex) {
			throw new IOException(ex);
		}
	}
}
