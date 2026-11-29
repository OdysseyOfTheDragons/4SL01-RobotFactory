package fr.tp.slr201.projects.robotsim.service.simulation;

import java.util.List;
import java.util.concurrent.CompletableFuture;

import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.kafka.support.SendResult;
import org.springframework.messaging.Message;
import org.springframework.messaging.support.MessageBuilder;

import fr.tp.inf112.projects.canvas.controller.Observer;
import fr.tp.inf112.projects.robotsim.model.Factory;
import fr.tp.inf112.projects.robotsim.model.FactoryModelChangedNotifier;
import fr.tp.inf112.projects.robotsim.model.LocalModelChangeNotifier;
import fr.tp.inf112.projects.robotsim.model.SimulationServiceUtils;

public class KafkaFactoryModelChangeNotifier implements FactoryModelChangedNotifier {
	private Factory factory;
	private LocalModelChangeNotifier notifier = new LocalModelChangeNotifier();
	private KafkaTemplate<String, Factory> simulationEventTemplate =
			SimulationServiceConfig.kafkaTemplate;
	
	public KafkaFactoryModelChangeNotifier(Factory factory) {
		this.factory = factory;
		TopicBuilder.name(SimulationServiceUtils.getTopicName(factory)).build();
	}

	@Override
	public boolean addObserver(Observer observer) {
		return this.notifier.addObserver(observer);
	}

	@Override
	public boolean removeObserver(Observer observer) {
		return this.notifier.removeObserver(observer);
	}

	@Override
	public List<Observer> getObservers() {
		return this.notifier.getObservers();
	}
	
	@Override
	public void notifyObservers() {
		final Message<Factory> factoryMessage = MessageBuilder.withPayload(this.factory)
				.setHeader(KafkaHeaders.TOPIC, SimulationServiceUtils.getTopicName(this.factory))
				.build();
		
		final CompletableFuture<SendResult<String, Factory>> sendResult =
				simulationEventTemplate.send(factoryMessage);
		
		sendResult.whenComplete((result, ex) -> {
			if (ex != null) {
				throw new RuntimeException(ex);
			}
		});
	}
}
