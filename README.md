# FAME-Core
Core Java library of FAME. Please visit the [Wiki for FAME](https://gitlab.com/fame-framework/wiki/-/wikis/home) to get an explanation of FAME and its components.

## Installation instructions
### Prerequisites
As long as the repository is not integrated with Maven-central, you need to package and install FAME-Protobuffer locally, first. Please follow install instructions of FAME-Protobuffer.

### Usage with models based on FAME (e.g. FAME-Demo)
#### Package and install
As long as the repository is not integrated with Maven-central, the Java source files should to be packaged into a library file and installed to local Maven repository.

##### With Eclipse
Run the provided launchers

1. "PrepareToInstallFameCore.launch"
2. "InstallFameCore.launch"

in that order by selecting "Run" -> "Run Configuration" -> "Maven Build" -> <LauncherName> and clicking on "Run".

##### With Linux console
To compile, package and install FAME-Core to you local Maven repository run

1. `mvn validate`
2. `mvn install`

in that order.
  
#### Maven Dependency
Use the following Maven dependency to refer to FAME-Core in your model project
```
<dependency>
  <groupId>de.dlr.fame</groupId>
  <artifactId>core</artifactId>
  <version>0.1.5</version>
</dependency>
```
