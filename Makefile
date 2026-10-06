.PHONY: server
server:
	cd service && make server

.PHONY: persistence
persistence:
	cd robotsim && make server

.PHONY: client
client:
	cd robotsim && make run
