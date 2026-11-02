package fr.tp.slr201.projects.robotsim.service.simulation;

import java.io.IOException;
import java.util.HashSet;
import java.util.Set;
import java.util.logging.Logger;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import fr.tp.inf112.projects.robotsim.model.Factory;
import fr.tp.inf112.projects.robotsim.model.RemoteFactoryPersistenceManager;
import fr.tp.inf112.projects.robotsim.model.RemoteFileCanvasChooser;

@RestController
@RequestMapping("/")
public class Controller {
	private static final Logger LOGGER = Logger.getLogger(Controller.class.getName());
	
	private Set<Factory> running = new HashSet<Factory>();
	private final RemoteFileCanvasChooser canvasChooser = new RemoteFileCanvasChooser("factory", "Puck Factory");
	private final RemoteFactoryPersistenceManager remoteManager = new RemoteFactoryPersistenceManager(canvasChooser);
	
	@GetMapping("/start/{id}")
	public boolean start(@PathVariable String id) {
		LOGGER.info("/start/" + id);
		
		// If the factory is already running, we don't restart it
		for (Factory factory : this.running) {
			if (factory.getId().equals(id)) {
				LOGGER.info("Factory is already running.");
				return true;
			}
		}
		
		try {
			Factory factory = (Factory) remoteManager.read(id);
			factory.startSimulation();
			this.running.add(factory);
			LOGGER.info("Starting factory " + factory.getId());
		} catch (IOException _ex) {
			LOGGER.severe("/start/" + id + " failed");
			return false;
		}
		
		return true;
	}
	
	@GetMapping("/stop")
	public boolean stop(@PathVariable String id) {
		LOGGER.info("/stop/" + id);
		
		Factory found = null;
		for (Factory factory : this.running) {
			if (factory.getId().equals(id)) {
				found = factory;
				
				// We need to remove the factory and stop it
				factory.stopSimulation();
				this.running.remove(factory);
				break;
			}
		}
		
		// If the factory isn't running, we cannot do anything
		if (found == null) {
			LOGGER.info("/stop/" + id + " not found");
			return false;
		}
		
		try {
			remoteManager.persist(found);
		} catch (IOException _ex) {
			LOGGER.info("/stop/" + id + " failed");
			return false;
		}
		
		return true;
	}
	
	@GetMapping("/get/{id}")
	public Factory get(@PathVariable String id) {
		LOGGER.info("/retrieve/" + id);
		
		for (Factory factory : this.running) {
			LOGGER.info("retrieve => " + factory.getId() + " | " + factory.getId().equals(id));
			if (factory.getId().equals(id)) {
				return factory;
			}
		}
		
		LOGGER.info("/retrieve/" + id + " not found");
		return null;
	}
}
