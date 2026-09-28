package fr.tp.inf112.projects.robotsim.model;

import fr.tp.inf112.projects.robotsim.model.RemoteFactoryPersistenceManager;
import fr.tp.inf112.projects.canvas.view.FileCanvasChooser;
import fr.tp.inf112.projects.robotsim.server.Server;
import java.io.IOException;
import java.util.logging.Logger;
import javax.swing.JOptionPane;
import javax.swing.JFrame;
import java.util.List;
import java.awt.Component;
import java.io.File;

public class RemoteFileCanvasChooser extends FileCanvasChooser {
	private static final Logger LOGGER = Logger.getLogger(RemoteFileCanvasChooser.class.getName());
	private RemoteFactoryPersistenceManager remoteMgr;

	public RemoteFileCanvasChooser(final String fileExtension,
			final String documentTypeLabel) {
		super(null, fileExtension, documentTypeLabel);
	}

	public RemoteFileCanvasChooser(final Component viewer,
			final String fileExtension, final String documentTypeLabel) {
		super(viewer, fileExtension, documentTypeLabel);
	}

	public void setRemotePersistenceManager(RemoteFactoryPersistenceManager remote) {
		this.remoteMgr = remote;
	}

	@Override
	protected String browseCanvases(final boolean open) throws IOException {
		if (!open) {
			JFrame frame = new JFrame();
			String filename = JOptionPane.showInputDialog(frame, "Please type in the file path");
			File file = new File(filename);
			return Server.filesystem + file.getName();
		}

		if (this.remoteMgr == null) {
			LOGGER.severe("Remote Persistence Manager not registered");
			return null;
		}

		String[] files = this.remoteMgr.browse();

		JFrame frame = new JFrame();
		Object filename = JOptionPane.showInputDialog(frame, "Please choose one file", "File open", JOptionPane.QUESTION_MESSAGE, null, files, files.length > 0 ? files[0] : null);

		if (filename == null) { return null; }

		return Server.filesystem + (String) filename;
	}
}
