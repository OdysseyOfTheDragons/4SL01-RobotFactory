package fr.tp.inf112.projects.robotsim.model;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import com.fasterxml.jackson.annotation.JsonProperty;

import fr.tp.inf112.projects.canvas.controller.Observer;
import fr.tp.inf112.projects.canvas.model.Canvas;
import fr.tp.inf112.projects.canvas.model.Figure;
import fr.tp.inf112.projects.canvas.model.Style;
import fr.tp.inf112.projects.robotsim.model.shapes.PositionedShape;
import fr.tp.inf112.projects.robotsim.model.shapes.RectangularShape;

public class Factory extends Component implements Canvas, FactoryModelChangedNotifier {
	private static final long serialVersionUID = 5156526483612458192L;
	private static final ComponentStyle DEFAULT = new ComponentStyle(5.0f);

	@JsonManagedReference("factoryComponents")
    private final List<Component> components;

    @JsonProperty("started")
	private transient boolean simulationStarted;
	
    @JsonProperty("resolution")
	private int pathResolution;
    
    @JsonIgnore
    private transient FactoryModelChangedNotifier notifier;

    public Factory() {
    	this(0, 0, null, 0);
    }
    
	public Factory(final int width,
				   final int height,
				   final String name,
				   final int pathResolution) {
		super(null, new RectangularShape(0, 0, width, height), name);
		
		this.pathResolution = pathResolution;
		this.components = new ArrayList<>();
		this.notifier = null;
		this.simulationStarted = false;
	}
	
	private FactoryModelChangedNotifier getNotifier() {
		if (notifier == null) {
			notifier = new LocalModelChangeNotifier();
		}
		
		return notifier;
	}
	
	public void setNotifier(FactoryModelChangedNotifier notifier) {
		this.notifier = notifier;
	}

	@Override
	public boolean addObserver(Observer observer) {
		return getNotifier().addObserver(observer);
	}

	@Override
	public boolean removeObserver(Observer observer) {
		return getNotifier().removeObserver(observer);
	}
	
	public void notifyObservers() {
		getNotifier().notifyObservers();
	}
	
	public List<Observer> getObservers() {
		return getNotifier().getObservers();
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

	@JsonIgnore
	protected List<Component> getComponents() {
		return this.components;
	}

	@SuppressWarnings({ "unchecked", "rawtypes" })
	@JsonIgnore
	@Override
	public Collection<Figure> getFigures() {
		return (Collection) this.components;
	}
	
	@JsonIgnore
	public int getPathResolution() {
		return this.pathResolution;
	}

	public void setPathResolution(int pathResolution) {
		this.pathResolution = pathResolution;
	}

	@JsonIgnore
	@Override
	public String toString() {
		return super.toString() + " components=" + this.components + "]";
	}
	
	@JsonIgnore
	public boolean isSimulationStarted() {
		return this.simulationStarted;
	}

	public void startSimulation() {
		if (!this.isSimulationStarted()) {
			this.simulationStarted = true;
			this.notifyObservers();

			this.behave();
		}
	}

	public void stopSimulation() {
		if (this.isSimulationStarted()) {
			this.simulationStarted = false;
			
			this.notifyObservers();
		}
	}

	@JsonIgnore
	@Override
	public boolean behave() {
		for (final Component component : this.getComponents()) {
			final Thread threadComponent = new Thread(component);
			threadComponent.start();
		}
		
		return true;
	}
	
	@JsonIgnore
	@Override
	public Style getStyle() {
		return Factory.DEFAULT;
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
