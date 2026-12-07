JAVAC ?= javac
JAVA ?= java
BUILD_DIR := build
MAIN_CLASSES := $(BUILD_DIR)/classes
TEST_CLASSES := $(BUILD_DIR)/test-classes
SRC_LIST := $(BUILD_DIR)/sources.txt
TEST_LIST := $(BUILD_DIR)/test-sources.txt

.PHONY: all build test clean

all: build

build:
	@mkdir -p $(MAIN_CLASSES)
	@find Hidato/src -name '*.java' | sort > $(SRC_LIST)
	$(JAVAC) -encoding UTF-8 -d $(MAIN_CLASSES) @$(SRC_LIST)

test: build
	@mkdir -p $(TEST_CLASSES)
	@find tests -name '*.java' | sort > $(TEST_LIST)
	$(JAVAC) -encoding UTF-8 -cp $(MAIN_CLASSES) -d $(TEST_CLASSES) @$(TEST_LIST)
	$(JAVA) -ea -cp $(MAIN_CLASSES):$(TEST_CLASSES) CapaDomini.HidatoDomainTest

clean:
	rm -rf $(BUILD_DIR)
