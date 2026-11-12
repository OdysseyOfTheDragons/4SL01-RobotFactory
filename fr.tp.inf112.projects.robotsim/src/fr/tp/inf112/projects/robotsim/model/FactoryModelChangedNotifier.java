package fr.tp.inf112.projects.robotsim.model;

import java.util.List;

import fr.tp.inf112.projects.canvas.controller.Observable;
import fr.tp.inf112.projects.canvas.controller.Observer;

public interface FactoryModelChangedNotifier extends Observable {
	public void notifyObservers();
	public List<Observer> getObservers();
}
