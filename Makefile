ROBOTSIM := fr.tp.inf112.projects.robotsim

.PHONY: persistence
persistence:
	cd $(ROBOTSIM) && make server

.PHONY: client
client:
	cd $(ROBOTSIM) && make run
