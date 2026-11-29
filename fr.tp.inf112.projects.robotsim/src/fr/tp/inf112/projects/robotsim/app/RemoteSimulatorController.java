package fr.tp.inf112.projects.robotsim.app;

import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;
import java.util.logging.Logger;

import fr.tp.inf112.projects.canvas.controller.Observer;
import fr.tp.inf112.projects.canvas.model.Canvas;
import fr.tp.inf112.projects.canvas.model.CanvasPersistenceManager;
import fr.tp.inf112.projects.robotsim.model.Factory;
import fr.tp.inf112.projects.robotsim.model.FactorySimulationEventConsumer;
import fr.tp.inf112.projects.robotsim.model.SimulationServiceUtils;

public class RemoteSimulatorController extends SimulatorController {
	private final Logger LOGGER = Logger.getLogger(RemoteSimulatorController.class.getName());
	
	private static String START = "start";
	private static String STOP = "stop";
	private static String GET = "get";
	
	/** Update the viewer only if the current factory is the same. */
	private String currentFactory = null;
	
	public RemoteSimulatorController(final CanvasPersistenceManager persistenceManager) {
		super(null, persistenceManager);
	}
	
	private HttpResponse<String> request(String scheme, String name) {
		try {
			final URI uri = new URI("http", null, "localhost", 8080, "/" + scheme + "/" + name, null, null);
			
			final HttpClient httpClient = HttpClient.newHttpClient();
			final HttpRequest httpRequest = HttpRequest.newBuilder().uri(uri).GET().build();
			final HttpResponse<String> response = httpClient.send(httpRequest, HttpResponse.BodyHandlers.ofString());
			return response;
		} catch (URISyntaxException | InterruptedException | IOException ex) {
			return null;
		}
	}
	
	private boolean start(String name) {
		final HttpResponse<String> response = request(START, name);
		
		if (response == null) {
			return false;
		}
		
		LOGGER.info("start() => " + response);
		return true;
	}
	
	private boolean stop(String name) {
		final HttpResponse<String> response = request(STOP, name);
		
		if (response == null) {
			return false;
		}
		
		LOGGER.info("stop() => " + response);
		return true;
	}
	
	private Factory get(String name) {
		final HttpResponse<String> response = request(GET, name);
		
		if (response == null) {
			return null;
		}
		
		LOGGER.info("get() => " + response);
		Factory factory = SimulationServiceUtils.objectMapper.readValue(response.body(), Factory.class);
		return factory;
	}
	
	private void updateViewer() {
		final FactorySimulationEventConsumer consumer = new FactorySimulationEventConsumer(this);
		consumer.consumeMessages();
	}
	
	/**
	 * {@inheritDoc}
	 */
	@Override
	public void startAnimation() {
		LOGGER.info("Start animation");
		final String id = getCanvas().getId();
		this.currentFactory = id;
		
		start(id);
		setCanvas(get(id));
		updateViewer();
	}
	
	/**
	 * {@inheritDoc}
	 */
	@Override
	public void stopAnimation() {
		LOGGER.info("Start animation");
		stop(getCanvas().getId());
		//((Factory) getCanvas()).stopSimulation();
	}
	
	/**
	 * Like {@link setCanvas} but doesn't change the viewer
	 * if this isn't the factory running.
	 */
	public void setCanvasOrNot(final Canvas canvasModel) {
		if (!canvasModel.getId().equals(this.currentFactory)) {
			return;
		}
		
		this.setCanvas(canvasModel);
	}
	
	/**
	 * {@inheritDoc}
	 */
	@Override
	public void setCanvas(final Canvas canvasModel) {
		if (getCanvas() == null) {
			super.setCanvas(canvasModel);
			return;
		}
		
		final List<Observer> observers = ((Factory) getCanvas()).getObservers();
		super.setCanvas(canvasModel);
		this.currentFactory = canvasModel.getId();
		
		for (final Observer observer : observers) {
			((Factory) getCanvas()).addObserver(observer);
		}
		
		((Factory) getCanvas()).notifyObservers();
	}
}
