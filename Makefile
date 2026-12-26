.PHONY: check

# The one check command. It runs the same Gradle command as the build job in
# CI: compile, run every test and package the JAR. It needs no Docker, no Helm
# and no cloud account.
check:
	./gradlew build
