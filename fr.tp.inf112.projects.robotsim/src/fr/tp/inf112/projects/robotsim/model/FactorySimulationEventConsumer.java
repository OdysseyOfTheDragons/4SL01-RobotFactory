package fr.tp.inf112.projects.robotsim.model;

import java.time.Duration;
import java.util.Collections;
import java.util.Properties;
import java.util.logging.Logger;

import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.ConsumerRecords;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.common.serialization.StringDeserializer;

import fr.tp.inf112.projects.robotsim.app.RemoteSimulatorController;

public class FactorySimulationEventConsumer {
	private static final Logger LOGGER = Logger.getLogger(FactorySimulationEventConsumer.class.getName());
	
	private final KafkaConsumer<String, String> consumer;
	private final RemoteSimulatorController controller;
	
	public FactorySimulationEventConsumer(final RemoteSimulatorController controller) {
		this.controller = controller;
		
		final Properties props = SimulationServiceUtils.getDefaultConsumerProperties();
		props.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class);
		props.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class);
		
		System.out.println(">consumer");
		this.consumer = new KafkaConsumer<String, String>(props);
		System.out.println(">topicName");
		final String topicName = SimulationServiceUtils.getTopicName(controller.getCanvas());
		System.out.println(">subscribe");
		this.consumer.subscribe(Collections.singletonList(topicName));
		System.out.println("<end");
	}
	
	public void consumeMessages() {
		LOGGER.info("Consume messages");
		System.out.println("Consume messages");
		
		try {
			while (this.controller.isAnimationRunning()) {
				final ConsumerRecords<String, String> records =
						this.consumer.poll(Duration.ofMillis(100));
				
				for (final ConsumerRecord<String, String> record : records) {
					LOGGER.info("Received JSON Factory text '" + record.value() + "'.");
					
					// Read the factory.
					final Factory factory =
							SimulationServiceUtils.objectMapper.readValue(record.value(), Factory.class);
					this.controller.setCanvas(factory);
				}
			}
		} finally {
			this.consumer.close();
		}
	}
}
