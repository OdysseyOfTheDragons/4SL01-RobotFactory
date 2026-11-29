package fr.tp.inf112.projects.robotsim.model;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.Properties;

import org.apache.kafka.clients.consumer.ConsumerConfig;

import fr.tp.inf112.projects.canvas.model.Canvas;
import fr.tp.inf112.projects.canvas.model.impl.BasicPoint;
import fr.tp.inf112.projects.graph.impl.BasicVertex;
import fr.tp.inf112.projects.robotsim.model.shapes.PositionedShape;
import tools.jackson.databind.DefaultTyping;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.jsontype.BasicPolymorphicTypeValidator;
import tools.jackson.databind.jsontype.PolymorphicTypeValidator;

public class SimulationServiceUtils {
	public static final String BOOTSTRAP_SERVERS = "localhost:9092";
	private static final String GROUP_ID = "Factory-Simulation-Group";
	private static final String AUTO_OFFSET_RESET = "earliest";
	private static final String TOPIC = "simulation-topic-";
	
	public static String getTopicName(final Canvas canvas) {
		return TOPIC + canvas.getId();
	}
	
	public static Properties getDefaultConsumerProperties() {
		final Properties props = new Properties();
		props.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, BOOTSTRAP_SERVERS);
		props.put(ConsumerConfig.GROUP_ID_CONFIG, GROUP_ID);
		props.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, AUTO_OFFSET_RESET);
		
		return props;
	}
	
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
}
