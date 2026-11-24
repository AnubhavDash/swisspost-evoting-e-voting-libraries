# Changelog

## Release 1.6.2.1

Release 1.6.2.1 is a hotfix and incorporates the following improvements:

* Improved the display of majoritarian election results.
* Added the optional candidateReferenceOnPosition property to the candidate position.
* Added post-processing for eCH-0222 raw data delivery file in majoritarian elections with lists and shared candidates.

## Release 1.6.2

Release 1.6.2 is a minor maintenance release containing the following changes:

* Increased the maximum supported number of write-ins from 30 to 100.
* Enforced streamable GCM authentication by switching to the Bouncy Castle CipherInputStream in the GetStreamPlaintext algorithm and improved the documentation of the GenStreamCiphertext and GetStreamPlaintext algorithms (feedback from Aleksander Essex and Thomas Haines).
* Hardened the GenXMLSignature algorithm.
* Added key info to the signature field (feedback from Kommando Cyber).
* Improved the fixed-base exponentiation optimizer with reference counting and added a size method for the GqGroup cache (addresses YWH-PGM2323-1597, reported in GitLab Issue [81](https://gitlab.com/swisspost-evoting/e-voting/e-voting-documentation/-/work_items/81)).
* Added a validator for the identifiers in the evoting-config XML file.
* Hardened election event result generation.
* Increased pipe buffer size for performance reasons.
* Added missing JSON schema in TallyComponentVotesPayload.
* Removed redundant field from SetupComponentTallyDataPayload.
* Hardened RawDataDeliveryMapper and fixed edge case authorization configurations.
* Minor code and text improvements.
* Updated dependencies and third-party libraries.

## Release 1.6.1

Release 1.6.1 is a minor maintenance patch containing the following changes:

* Fixed a type mismatch in the IntegerToWriteIn algorithm and improved unit tests.
* Improved the BigIntegerExponentiationOptimizer.
* Minor code improvements.
* Updated dependencies and third-party libraries.

## Release 1.6.0

Release 1.6.0 includes some feedback from the Federal Chancellery's mandated experts and other experts of the community.

We want to thank the experts for their high-quality, constructive remarks:

* Thomas Edmund Haines (Australian National University), Olivier Pereira (Université catholique Louvain), Vanessa Teague (Thinking Cybersecurity)
* Aleksander Essex (Western University Canada)
* Rolf Haenni, Reto Koenig, Philipp Locher, Eric Dubuis (Bern University of Applied Sciences)

The following functionalities and improvements are included in release 1.6.0:

* Added the ElectoralModelContext to the data model and implemented the indices function that operates on it.
* Updated the GetHashElectionEventContext, GetHashContext and VerifyVotingClientProofs algorithms accordingly.
* Added support for abstention to the electoral model and updated the construction of the primes mapping table accordingly.
* Added the GetBlankActualVotingOptions, GetAbstentionActualVotingOptions and GetPresentationGroup algorithms.
* Updated the GetBlankCorrectnessInformation algorithm.
* Added ProcessInvalidEncoding method and adapted the ProcessPlaintexts method accordingly.
* Bound the Schnorr proofs to their index by adding it to the auxiliary string upon hashing (feedback from Olivier Pereira).
* Added support for structured popular vote questions using bracket notation.
* Aligned the definition and validation of the voting option identifier (feedback from Rolf Haenni, Reto Koenig, Philipp Locher).
* Removed the markdown third-party libraries (in line with measure A.10 of the Federal Chancellery's catalogue of measures).
* Aligned various fields to the eCH-standard.
* Minor code improvements.
* Updated dependencies and third-party libraries.

## Release 1.5.3.1

Release 1.5.3.1 is an isolated bug fix for:

* Prevent non-deterministic ordering of ballots in the eCH-0222 XML file for complex counting circles.

## Release 1.5.3

The following functionalities and improvements are included in release 1.5.3:

* Adapted the GetVoterAuthenticationData algorithm to accept a wider range of extended authentication factors, including eGovernment tokens.
* Restricted the eGovernment token to the Base16 alphabet in the extension and evoting-config schemas.
* Merged counting circle raw data across authorizations to avoid duplicate countingCircleId entries.
* Integrated unstructured addresses and aligned address handling to the eCH standard without changing evoting-config v7.0.
* Improved export resilience and consistency for USB delivery.
* Created write-in entries for elections with lists.
* Fixed the JavaDoc for the GetHashElectionEventContext algorithm by including the domains of influence.
* Refactored ContextHolder to prevent HTTP 412 Precondition Failed on the voting server.
* Isolated improvements to build reproducibility.
* Updated dependencies and third-party libraries.

## Release 1.5.2.1

Release 1.5.2.1 is a minor maintenance patch containing the following changes:

* Added a missing parameter in the Java Documentation of the GetHashElectionEventContext algorithm (feedback from Rolf Haenni, Reto Koenig, Philipp Locher).
* Isolated improvements to build reproducibility.
* Updated dependencies and third-party libraries.

## Release 1.5.2

Release 1.5.2 is a minor maintenance patch containing the following changes:

* Fixed encoding of associated data in the GenStreamCiphertext and GetPlaintextCiphertext (reported in GitLab Issue [5](https://gitlab.com/swisspost-evoting/e-voting/e-voting-libraries/-/issues/5)).
* Fixed an issue with missing logs in case of signature failures by adding an output to input stream converter.
* Various improvements in the display of the ballot box results such as adding the list indenture number.
* Minor code improvements.
* Updated dependencies and third-party libraries.

## Release 1.5.1

Release 1.5.1 is a minor maintenance patch containing the following changes:

* Fix the incorrect order in the display of Choice Return Codes in certain types of elections.
* Added normalization of the XML file in the CreateECH0222XML method.
* Remove old signature field when resigning a XML document.
* Fix the problem with calculating the isUnchangedBallot field in the eCH-0222 XML file.
* Add additional information about elections in the election event overview.
* Minor code improvements.
* Updated dependencies and third-party libraries.

## Release 1.5.0

Release 1.5.0 includes some feedback from the Federal Chancellery's mandated experts and other experts of the community (see above).

The following functionalities and improvements are included in release 1.5.0:

* Implement the algorithms GenXMLSignature and VerifyXMLSignature and use them for all XML interfaces.
* Update the eCH-0222 file from Version 1.0 to Version 3.0 (eCH terminology v1.2).
* Remove the XML files evoting-decrypt and eCH-0110.
* Improved and streamlined the digital signature of XML files by using the XML signature syntax as defined in the system specification.
* Implement new Election Event Result object structure.
* Implement the new agreement algorithm GetHashExtractedElectionEvent.
* Update the evoting-config interface to version 7.0 and the evoting-print interface to version 2.0.
* Ensure correct input format to VerifyCCSchnorrProofs in the algorithm VerifyKeyGenerationSchnorrProofs (feedback from Rolf Haenni, Reto Koenig, Philipp Locher).
* Increase the maximum supported number of selections from 120 to 150.
* Extend the electoral model with election relevant information.
* Implement new multi-tenancy helper classes.
* Various improvements related to JSON test files and json-schema, including:
  * Replace base16 by base64 in JsonData and JSON test files.
  * Ensure usage of g=4 in test vectors (feedback from Aleksander Essex).
  * Add JSON test data for various algorithms.
  * Validate all generated JSON files with a json-schema and improve validations (only uppercase UUID).
* Streamable Symmetric Encryption and Decryption for Dataset Security: implement the algorithms GenStreamCiphertext and GetStreamCiphertext use them where applicable.
* Various improvements related to Measure A.15 of the Catalogue of Measures, namely using new immutable classes from crypto-primitives.
* Minor code improvements.
* Updated dependencies and third-party libraries.

## Release 1.4.5

Release 1.4.5 includes the following improvements:

* Fixed a bug in the StreamedEncryptionDecryptionService that resulted in nonces with insufficient entropy.
* Updated dependencies and third-party libraries including a small simplification to handle null values in the hashable factories.

## Release 1.4.4

Release 1.4.4 includes the following improvement:

* Fixed an incorrect serialization of LocalDateTime in the election event context and verification card set context.
* Minor code improvements.
* Updated dependencies and third-party libraries.

## Release 1.4.3.2

Release 1.4.3.2 includes the following improvement:

* Increase the maximum supported number of write-ins from 15 to 30.

## Release 1.4.3.1

Release 1.4.3.1 includes the following improvement:

* Explicitly order the verification card set contexts by verification card set ID.
    
## Release 1.4.3

Release 1.4.3 includes some feedback from the Federal Chancellery's mandated experts (see above) and other experts of the community.

The following functionalities and improvements are included in release 1.4.3:

* Extended the tests of the ProcessPlaintextsAlgorithm.
* Implemented the GetHashElectionEventContext algorithm to ensure that the control components and the verifier agree on the election event context (feedback from Thomas Haines).
* Removed the JSON serialization of the encryption group in the election event context to avoid redundancy. 
* Implemented stricter validation of ElectionEventContext and VerificationCardSetContext objects. 
* Added generator of synthetic test data for unit tests. 
* Simplified the VerifyCCSchnorrProofs algorithm (feedback from Rolf Haenni, Reto Koenig, Philipp Locher).
* Allowed more flexible auxiliary objects in the VerifyCCSchnorrProofs and VerifyKeyGenerationSchnorrProofs algorithm. 
* Streamlined the invocation of primes mapping table algorithms in GetHashContext algorithm. 
* Removed duplication in the electionEventContextPayload algorithm. 
* Refactored the instantiation of primes mapping table algorithms and getEncryptionGroup methods.
* Added versions in the XsdConstants.
* Fixed minor bugs in the calculation of some of the eCH-0110 fields.
* Fixed a bug with the password length check for certain encodings.
* Updated dependencies and third-party libraries.

## Release 1.4.2

Release 1.4.2 is a minor maintenance patch containing the following changes:

* Fixed an issue with an incorrect conversion of the test and gracePeriod attributes in the ballot box object.
* Added additional unit tests and refactored the generation of synthetic test data.
* Removed an unused xmlSigner class.
* Updated dependencies and third-party libraries.

## Release 1.4.1

Release 1.4.1 is a minor maintenance patch containing the following changes:

* Strengthened the keystore validations.
* Created specific JSON test values for the GetHashContext Algorithm.
* Fixed a bug in the calculation of the eCH-0110 field countOfReceivedValidVotingCardsTotal.
* Removed unused code related to the admin board functionality.
* Added additional validations of the control component payloads.
* Added additional unit tests to the ProcessPlaintextsAlgorithm.
* Updated dependencies and third-party libraries.

## Release 1.4.0

Release 1.4.0 includes some feedback from the Federal Chancellery's mandated experts (see above) and other experts of the community.

The following functionalities and improvements are included in release 1.4.0:

* Integrate the crypto-primitives-domain library inside the domain module. Prior to this integration, the library existed in its separate repository
  and had an associated CHANGELOG.md file. (See below: "Change log from the previous crypto-primitives-domain repository".)
* Abort the ProcessPlaintexts algorithm in case of invalid votes (feedback from Thomas Haines, Olivier Pereira, and Vanessa Teague).
* Improved the distinction of context and input variables in all algorithms (feedback from Rolf Haenni, Reto Koenig, Philipp Locher, and Eric Dubuis).
* Extended the primes mapping table and implemented the new algorithms operating on it.
* Implemented the refactored key generation Schnorr proof algorithms.
* Implemented the GetHashContext algorithm.
* Added consistency check of the encryption groups in the ElectionEventContextPayload and ElectionEventContext
* Refactored the validations of various objects.
* Fixed an incorrect minimum grace period.
* Fixed a failing generation of the eCH-0110.xml for write-in only elections.
* Improved the consistent serialization of elements in Base64 instead of Base16.
* Added the printing component to the direct trust keystores.
* Centralized the keystore validator in the evoting-librairies.
* Centralized system specification constants.
* Improved the validation of the extended authentication factor.
* Updated to evoting-config version 6.
* Made the output tally files evoting-decrypt, eCH-0222 and eCH-0110 compatible to primary / secondary elections.
* Fixed minor errors and inconsistencies.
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

The following functionalities and improvements are included in release 1.3.2. Release 1.3.1 was an internal release and hence does not have a separate
changelog.

* Moved the KeystoreValidator to e-voting libraries and added validations.
* Fixed bugs in the eCH-0110 and eCH-0222 XML generation.
* Updated dependencies and third-party libraries.

## Release 1.3.0

Initial release of the e-voting libraries repository. For consistency with the e-voting software release, we align the version to the current version
of the e-voting software.
The most important features are the following:

* Regrouped the XML parsing operations.
* Extracted the implementation of the protocol algorithms shared by the e-voting system and the verifier.
* Implemented the GetActualVotingOptions, GetEncodedVotingOptions, and GetSemanticInformation according to the pseudo-code specification.



# Change log from the previous crypto-primitives-domain repository

## Crypto-primitives-domain Release 1.3.2

Release 1.3.2 is a minor maintenance patch containing the following changes:

* Added the electionEventId instance field to the hashable form method in SetupComponentPublicKeysPayload (resolves issue [#YWH-PGM2323-171 / #35](https://gitlab.com/swisspost-evoting/e-voting/e-voting-documentation/-/issues/48) on GitLab
* Updated dependencies and third-party libraries.

## Crypto-primitives-domain Release 1.3.1

The following functionalities and improvements are included in release 1.3.1:

* Improved the performance when converting Hexadecimals to BigIntegers.
* Reduced the size of some payloads by switching the encoding from Base16 to Base64.
* Enforced the number of small primes in the encryption parameters payload.
* Moved the partialUUID validator into crypto-primitives domain.
* Added the questionNumber, variantBallot and ballot identification field to the question object.
* Changed the date format to local date time.
* Updated dependencies and third-party libraries.

---

## Crypto-primitives-domain Release 1.3.0

The following functionalities and improvements are included in release 1.3.0:

* Added the semantic information to the primes mapping table.
* Concatenated the election identifier to the actual voting options to distinguish duplicate candidate identifiers.
* Improved the duplicate checks in the VoterInitialCodesPayload and the VerificationCardSetSecretKeyPayload.
* Augmented the information in the ElectionEventContext and VerificationCardSetContext.
* Changed the validateUUID method to accept lower case and upper case Base16.
* Updated dependencies and third-party libraries.

---

## Crypto-primitives-domain Release 1.2.1

The following functionalities and improvements are included in release 1.2.1:

* Updated dependencies and third-party libraries.

---

## Crypto-primitives-domain Release 1.2

The following functionalities and improvements are included in release 1.2:

* Added caching to the encryption group serialization / deserialization.
* Added a new participant "CANTON" to the direct trust keystores.
* Implemented the getCorrectnessInformationSelections and getCorrectnessInformationVotingOptions methods.
* Streamlined the handling of timezones in databases.
* Updated dependencies and third-party libraries.

---

## Crypto-primitives-domain Release 1.1

The following functionalities and improvements are included in release 1.1:

* Ensure that the PrimesMappingTable does not contain more than OMEGA (1200 entries).
* Integrate the QuadraticResidueToWriteIn and IntegerToWriteIn in the ProcessPlaintexts algorithm.
* Add the list of write-in options to the CombinedCorrectnessInformation object.

---

## Crypto-primitives-domain Release 1.0

The following functionalities and improvements are included in release 1.0:

* Refactored the encryptionParametersPayload object.
* Added the key generation Schnorr proofs to the ElectionEventContextPayload.
* Removed the optional keyword from the VerifiableShuffle in the TallyComponentShufflePayload.
* Added the PrimesMappingTable.
* Removed unused classes after the removal of the old orchestrator.
* Updated third-party libraries.

---

## Crypto-primitives-domain Release 0.15

The following functionalities and improvements are included in release 0.15:

* Added new mixnet objects.
* Added additional validations on domain objects.
* Upgraded library to Java 17.

---

## Crypto-primitives-domain Release 0.14

The following functionalities and improvements are included in release 0.14:

* Added classes to serialize ElGamalMultiRecipient key pairs.
* Improved the validateUUID method.

---

## Crypto-primitives-domain Release 0.13

The following functionalities and improvements are included in release 0.13:

* Refactored the CombinedCorrectnessInformation object and GetEncodedVotingOptions method.
* Included the electionEventID and ballotBoxID in the Mix net payload objects.
