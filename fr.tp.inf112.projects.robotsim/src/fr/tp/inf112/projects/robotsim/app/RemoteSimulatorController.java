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
	
	public RemoteSimulatorController(final CanvasPersistenceManager persistenceManager) {
		super(null, persistenceManager);
	}
	
	private HttpResponse<String> request(String scheme, String name) {
		try {
			final URI uri = new URI("http", null, "localhost", 8080, "/" + scheme + "/" + name, null, null);
			
			final HttpClient httpClient = HttpClient.newHttpClient();
			final HttpRequest httpRequest = HttpRequest.newBuilder().uri(uri).GET().build();
			System.out.println("Sent");
			final HttpResponse<String> response = httpClient.send(httpRequest, HttpResponse.BodyHandlers.ofString());
			System.out.println("Received");
			return response;
		} catch (URISyntaxException | InterruptedException | IOException ex) {
			return null;
		}
	}
	
	private boolean start(String name) {
		System.out.println("start()");
		final HttpResponse<String> response = request(START, name);
		
		if (response == null) {
			return false;
		}
		
		System.out.println(response);
		return true;
	}
	
	private boolean stop(String name) {
		final HttpResponse<String> response = request(STOP, name);
		
		if (response == null) {
			return false;
		}
		
		System.out.println(response);
		return true;
	}
	
	private Factory get(String name) {
		System.out.println("get()");
		final HttpResponse<String> response = request(GET, name);
		
		if (response == null) {
			return null;
		}
		
		Factory factory = SimulationServiceUtils.objectMapper.readValue(response.body(), Factory.class);
		System.out.println("decoded");
		return factory;
	}
	
	private void updateViewer() {
//		try {
//			while (((Factory) getCanvas()).isSimulationStarted()) {
//				final Factory remote = get(getCanvas().getId());
//				setCanvas(remote);
//				
//				Thread.sleep(100);
//			}
//		} catch (InterruptedException ex) {
//			LOGGER.severe("updateViewer interrupted");
//		}
		
		System.out.println("updateViewer()");
		final FactorySimulationEventConsumer consumer = new FactorySimulationEventConsumer(this);
		System.out.println(">consumeMessages");
		consumer.consumeMessages();
	}
	
	/**
	 * {@inheritDoc}
	 */
	@Override
	public void startAnimation() {
		System.out.println("startAnimation()");
		final String id = getCanvas().getId();
		
		start(id);
		setCanvas(get(id));
		System.out.println(">updateViewer()");
		updateViewer();
	}
	
	/**
	 * {@inheritDoc}
	 */
	@Override
	public void stopAnimation() {
		stop(getCanvas().getId());
		//((Factory) getCanvas()).stopSimulation();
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
		
		for (final Observer observer : observers) {
			((Factory) getCanvas()).addObserver(observer);
		}
		
		((Factory) getCanvas()).notifyObservers();
	}
}
