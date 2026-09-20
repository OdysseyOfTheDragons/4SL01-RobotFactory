JGRAPHT := libs/jgrapht/lib/jgrapht-core-1.5.2.jar \
		   libs/jgrapht/lib/jheaps-0.14.jar \
		   libs/graph.jar
CANVAS_VIEWER := libs/canvas-viewer.jar
LIBS := $(JGRAPHT) $(CANVAS_VIEWER)
CLASSPATH := $(subst $(eval ) ,:,$(LIBS))

SRC_DIR := src/fr/tp/inf112/projects/robotsim
MAIN := app/SimulatorApplication.java

JAVA := java

.PHONY:
run:
	$(JAVA) -cp $(CLASSPATH) $(SRC_DIR)/$(MAIN)
