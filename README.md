# FAME-Core

Core Java library of FAME. Please visit the [FAME-Wiki](https://gitlab.com/fame2/fame-wiki/-/wikis/home) to get an explanation of FAME and its components.

## Installation instructions
### Prerequisites
As long as the repository is not integrated with Maven-central, you need to package and install FAME-Protobuffer locally, first. Please follow install instructions of FAME-Protobuffer.

### Usage with models based on FAME (e.g. FAME-Demo)
#### Package and install
As long as the repository is not integrated with Maven-central, the Java source files should to be packaged into a library file and installed to local Maven repository.
##### With Eclipse
*  run the provided file "exportAsJar.jardesc" - this should generate the file "FameCore.jar" in your project root
*  run the provided launcher "InstallFameLocally.launch" by selecting "Run" -> "Run Configuration" -> "Maven Build" -> "InstallFameLocally" and clicking on "Run"
  
#### Maven Dependency
Use the following Maven dependency to refer to FAME-Core in your model project
```
<dependency>
  <groupId>de.dlr.fame</groupId>
  <artifactId>core</artifactId>
  <version>0.1.3</version>
</dependency>
```
