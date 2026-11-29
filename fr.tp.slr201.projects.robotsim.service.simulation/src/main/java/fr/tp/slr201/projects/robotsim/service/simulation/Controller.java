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
import fr.tp.inf112.projects.robotsim.model.FactoryModelChangedNotifier;
import fr.tp.inf112.projects.robotsim.model.RemoteFactoryPersistenceManager;
import fr.tp.inf112.projects.robotsim.model.RemoteFileCanvasChooser;
import fr.tp.inf112.projects.robotsim.model.SimulationServiceUtils;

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
				LOGGER.info("Factory already loaded.");
				factory.startSimulation();
				return true;
			}
		}
		
		try {
			Factory factory = (Factory) remoteManager.read(id);
			
			// Set the notifier as a Kafka notifier.
			final FactoryModelChangedNotifier notifier = new KafkaFactoryModelChangeNotifier(factory);
			factory.setNotifier(notifier);
			
			// Start the factory.
			factory.startSimulation();
			this.running.add(factory);
			LOGGER.info("Started factory " + factory.getId());
		} catch (IOException _ex) {
			LOGGER.severe("/start/" + id + " failed: " + _ex);
			return false;
		}
		
		return true;
	}
	
	@GetMapping("/stop/{id}")
	public boolean stop(@PathVariable String id) {
		LOGGER.info("/stop/" + id);
		
		Factory found = null;
		for (Factory factory : this.running) {
			if (factory.getId().equals(id)) {
				found = factory;
				
				// We need to stop the factory
				factory.stopSimulation();
				this.running.remove(factory);
				LOGGER.info("Stopped factory " + factory.getId());
				break;
			}
		}
		
		// If the factory isn't running, we cannot do anything
		if (found == null) {
			LOGGER.info("/stop/" + id + " not found");
			return false;
		}
		
		// If I close the viewer not wanting to save the factory,
		// it shouldn't be saved automatically either way.
		/*
		try {
			remoteManager.persist(found);
		} catch (IOException _ex) {
			LOGGER.info("/stop/" + id + " failed: " + _ex);
			return false;
		}
		*/
		
		return true;
	}
	
	@GetMapping("/get/{id}")
	public String get(@PathVariable String id) {
		LOGGER.info("/get/" + id);
		
		for (Factory factory : this.running) {
			if (factory.getId().equals(id)) {
				return SimulationServiceUtils.objectMapper.writeValueAsString(factory);
			}
		}
		
		LOGGER.info("/get/" + id + " not found");
		return SimulationServiceUtils.objectMapper.writeValueAsString(null);
	}
}
