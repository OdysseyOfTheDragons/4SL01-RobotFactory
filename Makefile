JGRAPHT := libs/jgrapht/lib/jgrapht-core-1.5.2.jar \
		   libs/jgrapht/lib/jheaps-0.14.jar \
		   libs/graph.jar
CANVAS_VIEWER := libs/canvas-viewer2.jar
LIBS := $(JGRAPHT) $(CANVAS_VIEWER)
CLASSPATH := $(subst $(eval ) ,:,$(LIBS))

VM_ARGS := -Djava.util.logging.config.file=config/logging.properties

SRC_DIR := src/fr/tp/inf112/projects/robotsim
SRCS := $(shell find $(SRC_DIR) -name '*.java')
MAIN := app/SimulatorApplication.java
SERVER := server/Server.java

JAVA := java
JAVAC := javac

.PHONY: run
run:
	$(JAVA) $(VM_ARGS) -cp $(CLASSPATH) $(SRC_DIR)/$(MAIN)

.PHONY: server
server:
	$(JAVA) $(VM_ARGS) -cp $(CLASSPATH) $(SRC_DIR)/$(SERVER)

.PHONY: check
check:
	$(JAVAC) -d build -cp $(CLASSPATH) $(SRCS)
