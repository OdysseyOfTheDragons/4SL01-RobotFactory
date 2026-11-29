package fr.tp.slr201.projects.robotsim.service.simulation;

import java.util.HashMap;
import java.util.Map;

import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.common.serialization.StringSerializer;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.core.ProducerFactory;
import org.springframework.kafka.support.serializer.JacksonJsonSerializer;

import fr.tp.inf112.projects.robotsim.model.Factory;
import fr.tp.inf112.projects.robotsim.model.SimulationServiceUtils;

public class SimulationServiceConfig {
	/*
	 * I don't know why, but I failed to make dependency injection work.
	 * Every time, either there was a "two primary beans" problem (for the
	 * objectMapper), or the @Autowired template stayed null (for the
	 * kafkaTemplate).
	 * 
	 * So I chose to manually use the configuration. Though it is less
	 * practical and less scalable, at least it works.
	 * 
	 * Also, because the (same) objectMapper is used both on the server
	 * and the client side, I moved it to the client's SimulationServiceUtils.
	 * Indeed, the server already has the client in its classpath, and there is
	 * duplicated code that way.
	 */
	
	// kafkaTemplate
	private static ProducerFactory<String, Factory> producerFactory() {
		final Map<String, Object> config = new HashMap<String, Object>();
		config.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, SimulationServiceUtils.BOOTSTRAP_SERVERS);
		
		final JacksonJsonSerializer<Factory> factorySerializer =
				new JacksonJsonSerializer<Factory>(SimulationServiceUtils.objectMapper);
		
		return new DefaultKafkaProducerFactory<String, Factory>(config, new StringSerializer(), factorySerializer);
	}
	
	public static KafkaTemplate<String, Factory> kafkaTemplate =
			new KafkaTemplate<String, Factory>(SimulationServiceConfig.producerFactory());
}
