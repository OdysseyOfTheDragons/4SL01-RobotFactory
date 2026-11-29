package fr.tp.slr201.projects.robotsim.service.simulation;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.Map;

import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.common.serialization.StringSerializer;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.core.ProducerFactory;
import org.springframework.kafka.support.serializer.JacksonJsonSerializer;

import fr.tp.inf112.projects.canvas.model.impl.BasicPoint;
import fr.tp.inf112.projects.graph.impl.BasicVertex;
import fr.tp.inf112.projects.robotsim.model.Component;
import fr.tp.inf112.projects.robotsim.model.Factory;
import fr.tp.inf112.projects.robotsim.model.shapes.PositionedShape;
import tools.jackson.databind.DefaultTyping;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.jsontype.BasicPolymorphicTypeValidator;
import tools.jackson.databind.jsontype.PolymorphicTypeValidator;

public class SimulationServiceConfig {
	/*
	 * I don't know why, but I failed to make dependency injection work.
	 * Every time, either there was a "two primary beans" problem (for the
	 * objectMapper), or the @Autowired template stayed null (for the
	 * kafkaTemplate).
	 * 
	 * So I chose to manually use the configuration. Though it is less
	 * practical and less scalable, at least it works.
	 */
	
	// objectMapper
	private final static PolymorphicTypeValidator typeValidator = BasicPolymorphicTypeValidator.builder()
			.allowIfSubType(PositionedShape.class.getPackageName())
			.allowIfSubType(Component.class.getPackageName())
			.allowIfSubType(BasicVertex.class.getPackageName())
			.allowIfSubType(ArrayList.class.getName())
			.allowIfSubType(LinkedHashSet.class.getName())
			.allowIfSubType(BasicPoint.class.getName())
			.build();

	public final static JsonMapper objectMapper = JsonMapper.builder()
		.activateDefaultTyping(typeValidator, DefaultTyping.NON_FINAL)
		.build();
	
	// kafkaTemplate
	private static ProducerFactory<String, Factory> producerFactory() {
		final Map<String, Object> config = new HashMap<String, Object>();
		config.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, "localhost:9092");
		
		final JacksonJsonSerializer<Factory> factorySerializer =
				new JacksonJsonSerializer<Factory>(ObjectMapperConfig.objectMapper);
		
		return new DefaultKafkaProducerFactory<String, Factory>(config, new StringSerializer(), factorySerializer);
	}
	
	public static KafkaTemplate<String, Factory> kafkaTemplate =
			new KafkaTemplate<String, Factory>(SimulationServiceConfig.producerFactory());
}
