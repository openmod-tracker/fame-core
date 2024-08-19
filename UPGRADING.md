<!-- SPDX-FileCopyrightText: 2024 German Aerospace Center <amiris@dlr.de>

SPDX-License-Identifier: Apache-2.0 -->
# Upgrading

## [2.0.0]
### Renamed Agent.store methods
In this version, `store` methods in Agent are renamed to `dump`.
It is very likely that your code uses these methods, so you need to update your calls of `store` to `dump`.
There is no change to these methods from their behaviour - so no other action than renaming is required.

### fameSetup.yaml -> fame.properties
This version replaces the `fameSetup.yaml` with a `fame.properties` file.
The syntax of the `.properties` file is comparable to that of YAML, but with some minor differences, see e.g., [Wikipedia](https://en.wikipedia.org/wiki/.properties).
Please find an example of a `fame.properties` file included in the root of the repository.
It also provides some guidance on how to edit the file.
`fame.properties` is optional - if no file is found, hard-coded defaults for command-line parameters are used.

### New command-line interface
The command-line interface (CLI) is completely replaced in this version.
All relevant parameters can now be set via the CLI.
Each parameter has now a default, thus it is possible to run FAME-applications without any CLI arguments.
In addition, one can override the standard defaults by editing the `fame.properties` file.
Please use the `--help` argument of the CLI to get an overview of all available parameters and their defaults.

#### Changed command-line arguments
These arguments were already present previously but are now renamed or removed:

| old argument | new argument     |
|--------------|------------------|
| -m, --mode   | -m, --mpi-mode   |
| -f, --file   | -f, --input-file |
| -s, --setup  | removed          |

#### New command-line arguments
New command-line arguments are featured in this version, of which most were previously only accessible via editing `fameSetup.yaml`.

| old name in fameSetup.yaml       | new CLI argument     |
|----------------------------------|----------------------|
| outputPath                       | -p, --output-path    |
| outputFilePrefix                 | -f, --output-file    |
| outputFileTimeStamp              | -t, --add-timestamp  |
| outputActiveClassNames           | -a, --output-agents  |
| outputComplexDisabled            | -c, --output-complex |
| performanceTrackingRuntimes      | -r, --track-runtime  |
| performanceTrackingCommunication | -x, --track-exchange |

Warning: some parameters also changed their default values. Please visit the CLI's `--help` page to see the new defaults.

#### Hidden command-line arguments
Some command-line arguments are hidden to prevent users from messing with them.
These arguments should not be changed without a very good reason.
These are:
* -d, --hierarchy-depth: Defines how many layers Portable message data components can have.
* -n, --output-interval: replaces "outputInterval" in `fameSetup.yaml`

### Explicit group optionality
This version makes @Input Groups optionality explicit.
Thus, if a Group is optional is no longer derived from its inner elements.
Instead, if a group can be omitted as a whole, add `.optional()` to the group builder.
Since some groups in your code were possibly considered optional before, since all their inner elements were optional, your existing code might break and might require manual adjustment to explicitly state optional groups.
You can now also use the new method `ParameterData.GetOptionalGroupList` to safely access optional group lists without the need of catching exceptions.

### Renamed TimeSeries methods
This version renames TimeSeries methods `getValueHigherEqual` and `getValueLowerEqual ` to `getValueLaterEqual` and `getValueEarlierEqual`.
If your code refers to those, you will need to rename the calls to these methods.
There is no change to these methods from their behaviour - so no other action than renaming is required.

### Update to FAME-Protobuf v2.0
This version is based on FAME-Protobuf v2.0.
Input protobuf files created with versions of FAME-Io < v3.0 are not compatible with simulations based on this version of FAME-Core.
Thus, you will need to also upgrade to a FAME-Io release >= v3.0.
If you want to run an existing protobuf file compiled with FAME-Io v2, first extract its inputs with FAME-Io v2 and the recompile the input protobuf with FAME-Io v3.

### Old JDK support dropped
This version drops support for older Java versions 8, 9, and 10.
Minimum JDK version is now 11 which you can check with `java -version`.
If you have JDK 11 or higher already installed, no steps are required.
If your Java version is below 11, please download and install a recent JDK from e.g. [here](https://adoptium.net/).
