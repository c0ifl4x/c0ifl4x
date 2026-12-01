GRADLEW      := ./gradlew
GRADLE_FLAGS := -q --console=plain

.PHONY: generate
generate:
	$(GRADLEW) generate $(GRADLE_FLAGS)

.PHONY: run
run:
	$(GRADLEW) run $(GRADLE_FLAGS)

.PHONY: clean
clean:
	$(GRADLEW) clean $(GRADLE_FLAGS)

