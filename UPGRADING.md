<!-- SPDX-FileCopyrightText: 2024 German Aerospace Center <amiris@dlr.de>

SPDX-License-Identifier: Apache-2.0 -->
# Upgrading

## [2.0.0]
### Renamed Agent.store methods
In this version, `store` methods in Agent are renamed to `dump`.
It is very likely that your code uses these methods, so you need to update your calls of `store` to `dump`.
There is no change to these methods from their behaviour - so no other action than renaming is required.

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
