# E-Voting Libraries

## What is the content of this repository?

The Swiss Post Voting System comprises several interdependent components, including the e-voting system, verifier, and data integration service. As
these components perform similar standard operations such as XML parsing, they often require the same functionality.

The e-voting libraries serve as a central repository for implementing the data objects, methods, and algorithms utilized by various components of the
Swiss Post Voting System. This centralization effectively minimizes code duplication while enhancing the code's quality, auditability, and
maintainability.

## Under which license is this code available?

The e-voting libraries are released under Apache 2.0.

## Code Quality

We strive for excellent code quality to minimize the risk of bugs and vulnerabilities. We rely on the following tools for code analysis.

| Tool                                                                                    | Focus                                                                                              |
|-----------------------------------------------------------------------------------------|----------------------------------------------------------------------------------------------------|
| [SonarQube](https://www.sonarqube.org/)                                                 | Code quality and code security                                                                     |
| [Fortify](https://www.microfocus.com/de-de/products/static-code-analysis-sast/overview) | Static Application Security Testing                                                                |
| [JFrog X-Ray](https://jfrog.com/xray/)                                                  | Common vulnerabilities and exposures (CVE) analysis, Open-source software (OSS) license compliance | |

## Changelog

An overview of all major changes within the published releases is available [here](CHANGELOG.md).

## Protocol Algorithms

The implementation of some protocol algorithms is tested with JSON files.
These test files are available in the
[`e-voting-libraries-protocol-algorithms/target/test-classes`](e-voting-libraries-protocol-algorithms/target/test-classes)
directory once the project has been built.
Ensure that the tests are executed only after an initial build.
