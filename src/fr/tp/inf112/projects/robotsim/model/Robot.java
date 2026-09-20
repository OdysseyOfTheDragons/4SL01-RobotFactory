package fr.tp.inf112.projects.robotsim.model;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import fr.tp.inf112.projects.canvas.model.Style;
import fr.tp.inf112.projects.canvas.model.impl.RGBColor;
import fr.tp.inf112.projects.robotsim.model.motion.Motion;
import fr.tp.inf112.projects.robotsim.model.path.FactoryPathFinder;
import fr.tp.inf112.projects.robotsim.model.shapes.CircularShape;
import fr.tp.inf112.projects.robotsim.model.shapes.PositionedShape;
import fr.tp.inf112.projects.robotsim.model.shapes.RectangularShape;

public class Robot extends Component {
	
	private static final long serialVersionUID = -1218857231970296747L;

	private static final Style STYLE = new ComponentStyle(RGBColor.GREEN, RGBColor.BLACK, 3.0f, null);

	private static final Style BLOCKED_STYLE = new ComponentStyle(RGBColor.RED, RGBColor.BLACK, 3.0f, new float[]{4.0f});

	private final Battery battery;
	
	private int speed;
	
	private List<Component> targetComponents;
	
	private transient Iterator<Component> targetComponentsIterator;
	
	private Component currTargetComponent;
	
	private transient Iterator<Position> currentPathPositionsIter;
	
	private transient boolean blocked;
	
	private Position blockedTargetPosition;
	
	private FactoryPathFinder pathFinder;

	public Robot(final Factory factory,
				 final FactoryPathFinder pathFinder,
				 final CircularShape shape,
				 final Battery battery,
				 final String name ) {
		super(factory, shape, name);
		
		this.pathFinder = pathFinder;
		
		this.battery = battery;
		
		this.targetComponents = new ArrayList<>();
		this.currTargetComponent = null;
		this.currentPathPositionsIter = null;
		this.speed = 5;
		this.blocked = false;
		this.blockedTargetPosition = null;
	}

	@Override
	public String toString() {
		return super.toString() + " battery=" + this.battery + "]";
	}

	protected int getSpeed() {
		return this.speed;
	}

	protected void setSpeed(final int speed) {
		this.speed = speed;
	}
	
	public Position getBlockedTargetPosition() {
		return this.blockedTargetPosition;
	}
	
	private List<Component> getTargetComponents() {
		if (this.targetComponents == null) {
			this.targetComponents = new ArrayList<>();
		}
		
		return this.targetComponents;
	}
	
	public boolean addTargetComponent(final Component targetComponent) {
		return this.getTargetComponents().add(targetComponent);
	}
	
	public boolean removeTargetComponent(final Component targetComponent) {
		return this.getTargetComponents().remove(targetComponent);
	}
	
	@Override
	public boolean isMobile() {
		return true;
	}

	@Override
	public boolean behave() {
		if (this.getTargetComponents().isEmpty()) {
			return false;
		}
		
		if (this.currTargetComponent == null || this.hasReachedCurrentTarget()) {
			this.currTargetComponent = this.nextTargetComponentToVisit();
			
			this.computePathToCurrentTargetComponent();
		}

		return this.moveToNextPathPosition() != 0;
	}
		
	private Component nextTargetComponentToVisit() {
		if (this.targetComponentsIterator == null || !this.targetComponentsIterator.hasNext()) {
			this.targetComponentsIterator = this.getTargetComponents().iterator();
		}
		
		return this.targetComponentsIterator.hasNext() ? this.targetComponentsIterator.next() : null;
	}
	
	private int moveToNextPathPosition() {
		final Motion motion = this.computeMotion();
		
		final int displacement = motion == null ? 0 : motion.moveToTarget();
			
		this.notifyObservers();
		
		return displacement;
	}
	
	private void computePathToCurrentTargetComponent() {
		final List<Position> currentPathPositions = this.pathFinder.findPath(this, currTargetComponent);
		this.currentPathPositionsIter = currentPathPositions.iterator();
	}
	
	private Motion computeMotion() {
		if (!this.currentPathPositionsIter.hasNext()) {

			// There is no free path to the target
			this.blocked = true;
			
			return null;
		}
		
		
		final Position targetPosition = this.getTargetPosition();
		final PositionedShape shape = new RectangularShape(targetPosition.getxCoordinate(), targetPosition.getyCoordinate(), 2, 2);
		
		// If there is another robot, memorize the blocked target position for the next run
		if (this.getFactory().hasMobileComponentAt(shape, this)) {
			this.blockedTargetPosition = targetPosition;
			
			return null;
		}

		// Reset the memorized position
		this.blockedTargetPosition = null;
			
		return new Motion(this.getPosition(), targetPosition);
	}
	
	private Position getTargetPosition() {
		// If a target position was memorized, it means that the robot was blocked during the last iteration 
		// so it waited for another robot to pass. So try to move to this memorized position otherwise move to  
		// the next position from the path
		return this.blockedTargetPosition == null ? this.currentPathPositionsIter.next() : this.blockedTargetPosition;
	}
	
	public boolean isLivelyLocked() {
	    if (blockedTargetPosition == null) {
	        return false;
	    }
			
	    final Component otherComponent = getFactory().getMobileComponentAt(blockedTargetPosition, this);

	    if (otherComponent instanceof Robot)  {
		    return getPosition().equals(((Robot) otherComponent).getBlockedTargetPosition());
	    }
	    
	    return false;
	}

	private boolean hasReachedCurrentTarget() {
		return super.getPositionedShape().overlays(currTargetComponent.getPositionedShape());
	}
	
	@Override
	public boolean canBeOverlayed(final PositionedShape shape) {
		return true;
	}
	
	@Override
	public Style getStyle() {
		return this.blocked ? BLOCKED_STYLE : STYLE;
	}
}
