JAVAC=javac
JAVA=java
SRC=Main.java
CLASS=Main

# Default target: build + run in dev mode
all: dev

# Compile
build:
	@echo "Compiling..."
	$(JAVAC) -encoding UTF-8 $(SRC)

# Run (default = dev with assertions)
run: dev

# Dev (assertions ON)
dev: build
	@echo "Running in DEV mode (-ea enabled)"
	$(JAVA) -ea $(CLASS)

# Staging (assertions ON)
staging: build
	@echo "Running in STAGING mode (-ea enabled)"
	$(JAVA) -ea $(CLASS)

# Production (assertions OFF)
prod: build
	@echo "Running in PROD mode (assertions disabled)"
	$(JAVA) $(CLASS)

# Clean compiled files
clean:
	@echo "Cleaning..."
	rm -f *.class
