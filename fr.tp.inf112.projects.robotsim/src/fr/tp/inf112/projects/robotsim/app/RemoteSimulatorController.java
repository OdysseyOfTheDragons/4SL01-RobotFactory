package fr.tp.inf112.projects.robotsim.app;

import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.logging.Logger;

import fr.tp.inf112.projects.canvas.model.Canvas;
import fr.tp.inf112.projects.canvas.model.CanvasPersistenceManager;
import fr.tp.inf112.projects.canvas.model.impl.BasicPoint;
import fr.tp.inf112.projects.graph.impl.BasicVertex;
import fr.tp.inf112.projects.robotsim.model.Component;
import fr.tp.inf112.projects.robotsim.model.Factory;
import fr.tp.inf112.projects.robotsim.model.shapes.PositionedShape;
import fr.tp.inf112.projects.canvas.controller.Observer;
import tools.jackson.databind.DefaultTyping;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.jsontype.BasicPolymorphicTypeValidator;
import tools.jackson.databind.jsontype.PolymorphicTypeValidator;

public class RemoteSimulatorController extends SimulatorController {
	private final Logger LOGGER = Logger.getLogger(RemoteSimulatorController.class.getName());
	private static String START = "start";
	private static String STOP = "stop";
	private static String GET = "get";
	
	private final ObjectMapper objectMapper;
	
	public RemoteSimulatorController(final CanvasPersistenceManager persistenceManager) {
		super(null, persistenceManager);
		
		PolymorphicTypeValidator typeValidator = BasicPolymorphicTypeValidator.builder()
				.allowIfSubType(PositionedShape.class.getPackageName())
				.allowIfSubType(Component.class.getPackageName())
				.allowIfSubType(BasicVertex.class.getPackageName())
				.allowIfSubType(ArrayList.class.getName())
				.allowIfSubType(LinkedHashSet.class.getName())
				.allowIfSubType(BasicPoint.class.getName())
				.build();
		
		objectMapper = JsonMapper.builder().activateDefaultTyping(typeValidator, DefaultTyping.NON_FINAL).build();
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
		final HttpResponse<String> response = request(GET, name);
		
		if (response == null) {
			return null;
		}
		
		Factory factory = objectMapper.readValue(response.body(), Factory.class);
		return factory;
	}
	
	private void updateViewer() {
		try {
			while (((Factory) getCanvas()).isSimulationStarted()) {
				final Factory remote = get(getCanvas().getId());
				setCanvas(remote);
				
				Thread.sleep(100);
			}
		} catch (InterruptedException ex) {
			LOGGER.severe("updateViewer interrupted");
		}
	}
	
	/**
	 * {@inheritDoc}
	 */
	@Override
	public void startAnimation() {
		final String id = getCanvas().getId();
		
		start(id);
		setCanvas(get(id));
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
