# Changelog

## Release 1.3.5

Release 1.3.5 is a minor maintenance patch containing the following changes:

* Small improvements in the class ResultDeliveryMapper.java and XmlUtils.java to reduce Sonar code smells.
* Updated dependencies and third-party libraries.

## Release 1.3.4

Release 1.3.4 is a minor maintenance patch containing the following changes:

* Fixed a bug in the correct creation of the tally files when having multiple elections with write-ins.
* Defined the usability-optimized alphabet for the Start Voting Key.
* Updated dependencies and third-party libraries.

## Release 1.3.3

Release 1.3.3 is a minor maintenance patch containing the following changes:

* Improved the generation of the eCH-0110 tally file to account for invalid votes in case of votes for lists without candidates.
* Added the field isUnchangedBallot to the produced eCH-0222.xml representing the raw votes.
* Added a class for validating passwords to evoting-libraries.
* Fixed a bug that required all keystores to have a signing alias.
* Updated dependencies and third-party libraries.

## Release 1.3.2

The following functionalities and improvements are included in release 1.3.2. Release 1.3.1 was an internal release and hence does not have a separate changelog.

* Moved the KeystoreValidator to e-voting libraries and added validations.
* Fixed bugs in the eCH-0110 and eCH-0222 XML generation.
* Updated dependencies and third-party libraries.

## Release 1.3.0

Initial release of the e-voting librairies repository. For consistency with the e-voting software release, we align the version to the current version of the e-voting software.
The most important features are the following:

* Regrouped the XML parsing operations.
* Extracted the implementation of the protocol algorithms shared by the e-voting system and the verifier.
* Implemented the GetActualVotingOptions, GetEncodedVotingOptions, and GetSemanticInformation according to the pseudo-code specification.

