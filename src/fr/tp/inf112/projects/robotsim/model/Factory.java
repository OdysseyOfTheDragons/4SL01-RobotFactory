package fr.tp.inf112.projects.robotsim.model;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import fr.tp.inf112.projects.canvas.controller.Observable;
import fr.tp.inf112.projects.canvas.controller.Observer;
import fr.tp.inf112.projects.canvas.model.Canvas;
import fr.tp.inf112.projects.canvas.model.Figure;
import fr.tp.inf112.projects.canvas.model.Style;
import fr.tp.inf112.projects.robotsim.model.shapes.PositionedShape;
import fr.tp.inf112.projects.robotsim.model.shapes.RectangularShape;

public class Factory extends Component implements Canvas, Observable {

	private static final long serialVersionUID = 5156526483612458192L;
	
	private static final ComponentStyle DEFAULT = new ComponentStyle(5.0f);

    private final List<Component> components;

	private transient List<Observer> observers;

	private transient boolean simulationStarted;
	
	private int pathResolution;

	public Factory(final int width,
				   final int height,
				   final String name,
				   final int pathResolution) {
		super(null, new RectangularShape(0, 0, width, height), name);
		
		this.pathResolution = pathResolution;
		this.components = new ArrayList<>();
		this.observers = null;
		this.simulationStarted = false;
	}
	
	protected List<Observer> getObservers() {
		if (this.observers == null) {
			this.observers = new ArrayList<>();
		}
		
		return this.observers;
	}

	@Override
	public boolean addObserver(Observer observer) {
		return this.getObservers().add(observer);
	}

	@Override
	public boolean removeObserver(Observer observer) {
		return this.getObservers().remove(observer);
	}
	
	protected void notifyObservers() {
		for (final Observer observer : this.getObservers()) {
			observer.modelChanged();
		}
	}
	
	public boolean addComponent(final Component component) {
		if (this.components.add(component)) {
			this.notifyObservers();
			
			return true;
		}
		
		return false;
	}

	public boolean removeComponent(final Component component) {
		if (this.components.remove(component)) {
			this.notifyObservers();
			
			return true;
		}
		
		return false;
	}

	protected List<Component> getComponents() {
		return this.components;
	}

	@SuppressWarnings({ "unchecked", "rawtypes" })
	@Override
	public Collection<Figure> getFigures() {
		return (Collection) this.components;
	}
	
	public int getPathResolution() {
		return this.pathResolution;
	}

	public void setPathResolution(int pathResolution) {
		this.pathResolution = pathResolution;
	}

	@Override
	public String toString() {
		return super.toString() + " components=" + this.components + "]";
	}
	
	public boolean isSimulationStarted() {
		return this.simulationStarted;
	}

	public void startSimulation() {
		if (!this.isSimulationStarted()) {
			this.simulationStarted = true;
			this.notifyObservers();

			while (this.isSimulationStarted()) {
				this.behave();
				
				try {
					Thread.sleep(1000);
				}
				catch (final InterruptedException ex) {
					System.err.println("Simulation was abruptly interrupted");
				}
			}
		}
	}

	public void stopSimulation() {
		if (this.isSimulationStarted()) {
			this.simulationStarted = false;
			
			this.notifyObservers();
		}
	}

	@Override
	public boolean behave() {
		boolean behaved = true;
		
		for (final Component component : this.getComponents()) {
			behaved = component.behave() || behaved;
		}
		
		return behaved;
	}
	
	@Override
	public Style getStyle() {
		return this.DEFAULT;
	}
	
	public boolean hasObstacleAt(final PositionedShape shape) {
		for (final Component component : this.getComponents()) {
			if (component.overlays(shape) && !component.canBeOverlayed(shape)) {
				return true;
			}
		}
		
		return false;
	}
	
	public boolean hasMobileComponentAt(final PositionedShape shape,
										final Component movingComponent) {
		for (final Component component : this.getComponents()) {
			if (component != movingComponent && component.isMobile() && component.overlays(shape)) {
				return true;
			}
		}
		
		return false;
	}
	
	public Component getMobileComponentAt(	final Position position,
											final Component ignoredComponent) {
		if (position == null) {
			return null;
		}
		
		return this.getMobileComponentAt(new RectangularShape(position.getxCoordinate(), position.getyCoordinate(), 2, 2), ignoredComponent);
	}
	
	public Component getMobileComponentAt(	final PositionedShape shape,
											final Component ignoredComponent) {
		if (shape == null) {
			return null;
		}
		
		for (final Component component : this.getComponents()) {
			if (component != ignoredComponent && component.isMobile() && component.overlays(shape)) {
				return component;
			}
		}
		
		return null;
	}
}
