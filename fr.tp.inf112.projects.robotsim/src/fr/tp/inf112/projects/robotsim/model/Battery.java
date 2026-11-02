package fr.tp.inf112.projects.robotsim.model;

import java.io.Serializable;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;

public class Battery implements Serializable {
	
	private static final long serialVersionUID = 5744149485828674046L;

	@JsonProperty("capacity")
	private final float capacity;
	
	@JsonProperty("level")
	private float level;

	public Battery() {
		this(0);
	}
	
	public Battery(final float capacity) {
		this.capacity = capacity;
		this.level = capacity;
	}
	
	public float consume(float energy) {
		level-= energy;
		
		return level;
	}
	
	public float charge(float energy) {
		level+= energy;
		
		return level;
	}

	@JsonIgnore
	@Override
	public String toString() {
		return "Battery [capacity=" + capacity + "]";
	}
}
