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
	
	private static final Style LIVELOCK_STYLE = new ComponentStyle(RGBColor.ORANGE, RGBColor.BLACK, 3.0f, null);

	private final Battery battery;
	
	private int speed;
	
	private List<Component> targetComponents;
	
	private transient Iterator<Component> targetComponentsIterator;
	
	private Component currTargetComponent;
	
	private transient Iterator<Position> currentPathPositionsIter;
	
	private transient boolean blocked;
	private transient boolean livelocked;
	
	private Position blockedTargetPosition;
	
	private FactoryPathFinder pathFinder;

	private String name;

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
		this.livelocked = false;
		this.blockedTargetPosition = null;
		this.name = name;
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
		
		int displacement = motion == null ? 0 : motion.moveToTarget();
		
		if (displacement != 0) {
			this.livelocked = false;
			this.notifyObservers();
		} else if (this.isLivelyLocked()) {
			this.livelocked = true;
			this.notifyObservers();
			
			final Position freeNeighbouringPosition = this.findFreeNeighbouringPosition();

			if (freeNeighbouringPosition != null) {
				this.blockedTargetPosition = freeNeighbouringPosition;
				displacement = this.moveToNextPathPosition();
				this.computePathToCurrentTargetComponent();
			}
		}
		
		return displacement;
	}

	private Position findFreeNeighbouringPosition() {
		// We try to avoid the other robot by the right.
		final Position currentPosition = super.getPosition();
		final Position nextPosition = this.blockedTargetPosition;

		final int currentX = currentPosition.getxCoordinate();
		final int currentY = currentPosition.getyCoordinate();
		final int nextX = nextPosition.getxCoordinate();
		final int nextY = nextPosition.getyCoordinate();
		final int deltaX = nextX - currentX;
		final int deltaY = nextY - currentY;

		// Because we move along a grid, without diagonals, at least one is null.
		// The other value gives us (when positive / negative) whether we are
		// moving up, down, right or left.

		Position freePosition = null;

		// I use deltaX and deltaY instead of hardcoded values, because if the
		// grid has the same length horizontally and vertically, then these
		// values are the values the Robot should move along (better than
		// hardcoded values).
		if (deltaX == 0) {
			if (deltaY > 0) {
				// Down -> We must go left
				freePosition = new Position(currentX - deltaY, currentY);
			} else if (deltaY < 0) {
				// Up -> We must go right
				freePosition = new Position(currentX - deltaY, currentY);
			} else {
				// We are where we would like to be.
				// So we don't move.
			}
		} else if (deltaY == 0) {
			if (deltaX > 0) {
				// Right -> We must go down
				freePosition = new Position(currentX, currentY + deltaX);
			} else if (deltaX < 0) {
				// Left -> We must go up
				freePosition = new Position(currentX, currentY + deltaX);
			}
		}

		if (freePosition == null) {
			return null;
		}

		// The position is free if there is no obstacle there.
		// In case there is, we don't search for another position: this is the
		// role of the other Robot to try to avoid us by going right.
		// If none can do so, this means either we must wait because we are
		// surrounded by robots (that will move, hopefully), or there isn't
		// enough space to avoid each other to begin with (narrow corridor).
		final int x = freePosition.getxCoordinate() - 1;
		final int y = freePosition.getyCoordinate() - 1;
		final RectangularShape shape = new RectangularShape(x, y, 2, 2);
		if (this.getFactory().hasObstacleAt(shape)) {
			return null;
		}

		System.out.println("Name: " + this.name);
		System.out.println("Original position: " + currentPosition);
		System.out.println("Next position: " + nextPosition);
		System.out.println("New position: " + freePosition);
		return freePosition;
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
		
		this.blocked = false;
		
		final Position targetPosition = this.getTargetPosition();
		final PositionedShape shape = new RectangularShape(targetPosition.getxCoordinate(), targetPosition.getyCoordinate(), 2, 2);
		
		// If there is another robot, memorize the blocked target position for the next run
		if (this.getFactory().hasMobileComponentAt(shape, this)) {
			this.blockedTargetPosition = targetPosition;
			
			return null;
		}

		// Reset the memorized position
		this.blockedTargetPosition = null;
			
		return new Motion(super.getPosition(), targetPosition);
	}
	
	private Position getTargetPosition() {
		// If a target position was memorized, it means that the robot was blocked during the last iteration 
		// so it waited for another robot to pass. So try to move to this memorized position otherwise move to  
		// the next position from the path
		return this.blockedTargetPosition == null ? this.currentPathPositionsIter.next() : this.blockedTargetPosition;
	}
	
	public boolean isLivelyLocked() {
	    if (this.blockedTargetPosition == null) {
	        return false;
	    }
			
	    final Component otherComponent = this.getFactory().getMobileComponentAt(blockedTargetPosition, this);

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
		final Style STYLE = this.name == "Robot 1" ? new ComponentStyle(RGBColor.GREEN, RGBColor.BLACK, 3.0f, null) : new ComponentStyle(RGBColor.BLUE, RGBColor.BLACK, 3.0f, null);
		return this.livelocked ? LIVELOCK_STYLE : (this.blocked ? BLOCKED_STYLE : STYLE);
	}
}
