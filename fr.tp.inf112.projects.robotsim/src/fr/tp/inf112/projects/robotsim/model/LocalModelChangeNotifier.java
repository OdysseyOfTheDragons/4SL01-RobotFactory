package fr.tp.inf112.projects.robotsim.model;

import java.util.ArrayList;
import java.util.List;

import fr.tp.inf112.projects.canvas.controller.Observer;

public class LocalModelChangeNotifier implements FactoryModelChangedNotifier {
	private List<Observer> observers;
	
	public LocalModelChangeNotifier() {
		observers = new ArrayList<Observer>();
	}
	
	@Override
	public boolean addObserver(Observer observer) {
		return observers.add(observer);
	}
	
	@Override
	public boolean removeObserver(Observer observer) {
		return observers.remove(observer);
	}
	
	@Override
	public void notifyObservers() {
		for (final Observer observer : observers) {
			observer.modelChanged();
		}
	}
	
	@Override
	public List<Observer> getObservers() {
		return observers;
	}
}
