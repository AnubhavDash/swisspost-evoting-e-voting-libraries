# Prerequisites

## Clone the project

```sh
git clone https://gitit.post.ch/scm/evotingecosystem/e-voting-libraries.git
```

## Prepare Build Environment

In order to build the Voting Card Manager, the following tools must be installed. It is recommended to install them to a dedicated directory (e.g.
C:\work\jrepo-local\tools).

| Name      | Version                               | Source                    | Install Location                                 |
|-----------|---------------------------------------|---------------------------|--------------------------------------------------|
| **Java**  | Eclipse Adoptium Temurin-17.0.5+8 JDK | runTool.cmd install java  | C:\work\jrepo-local\tools\java\java-jdk-17.0.5+8 |
| **Maven** | 3.8.6                                 | runTool.cmd install maven | C:\work\jrepo-local\tools\maven\maven-3.8.6      |

Tools installation can be done automatically with:

```sh
./runTool.cmd install java maven
```

Adapt the IntelliJ IDE configuration to use the correct Java, Maven and [settings.xml](.mvn/settings.xml) file.

# Build

## With Maven

To build the project run the following command from the root folder:

```sh
mvn -s ./.mvn/settings.xml clean install
```

## From IDE

Launch the [e-voting-libraries](.idea/runConfigurations/e-voting-libraries__clean_install.xml) run configuration.
