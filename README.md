# E-Voting Librairies

## What is the content of this repository?

The Swiss Post Voting System is comprised of several interdependent components, including the e-voting system, verifier, and data integration system. As these components perform similar standard operations such as XML parsing, they often require the same functionality.

The e-voting libraries serve as a central repository for implementing the data objects, methods, and algorithms utilized by various components of the Swiss Post Voting System. This centralization effectively minimizes code duplication while enhancing the code's quality, auditability, and maintainability.

## Under which license is this code available?

The e-voting librairies are released under Apache 2.0.

## Changelog

An overview of all major changes within the published releases is available [here.](CHANGELOG.md)

## Future work

We plan for the following improvements to the e-voting-libraries:

* Incorporate the crypto-primitives-domain library into the e-voting librairies.
* Centralize the implementation of the algorithms that are used both by the e-voting system and the verifier software.